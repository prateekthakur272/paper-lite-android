package io.github.prateekthakur272.paperlite.presentation.screen.editor.state

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import io.github.prateekthakur272.paperlite.domain.markdown.Fmt
import io.github.prateekthakur272.paperlite.domain.markdown.NoteMarkdownCodec
import io.github.prateekthakur272.paperlite.presentation.theme.FindMatchActiveOrange
import io.github.prateekthakur272.paperlite.presentation.theme.FindMatchAmber
import io.github.prateekthakur272.paperlite.presentation.theme.HighlightYellow

/**
 * Pure Kotlin rich-text helper ported from devspace's `attr_controller.dart`.
 *
 * Keeps plain text and per-UTF-16-code-unit format bitmasks ([Fmt]) in sync
 * on every edit using prefix/suffix diffing, so Markdown syntax is never shown
 * inside the editor.
 */
object AttrTextOps {

    fun remark(old: String, oldMarks: IntArray, newText: String): IntArray {
        val safeOldMarks = if (oldMarks.size == old.length) oldMarks else IntArray(old.length)
        var prefix = 0
        val maxPrefix = minOf(old.length, newText.length)
        while (prefix < maxPrefix && old[prefix] == newText[prefix]) {
            prefix++
        }
        var suffix = 0
        while (
            suffix < old.length - prefix &&
            suffix < newText.length - prefix &&
            old[old.length - 1 - suffix] == newText[newText.length - 1 - suffix]
        ) {
            suffix++
        }
        val removedEnd = old.length - suffix
        val insertCount = (newText.length - prefix - suffix).coerceAtLeast(0)
        val inherit = maskBefore(safeOldMarks, prefix)

        val result = IntArray(newText.length)
        safeOldMarks.copyInto(result, destinationOffset = 0, startIndex = 0, endIndex = prefix)
        for (i in prefix until (prefix + insertCount)) {
            result[i] = inherit
        }
        if (removedEnd < safeOldMarks.size) {
            safeOldMarks.copyInto(
                result,
                destinationOffset = prefix + insertCount,
                startIndex = removedEnd,
                endIndex = safeOldMarks.size
            )
        }
        return result
    }

    private fun maskBefore(marks: IntArray, offset: Int): Int {
        if (marks.isEmpty()) return 0
        return if (offset > 0) marks[(offset - 1).coerceIn(0, marks.lastIndex)] else marks[0]
    }

    fun activeMask(value: TextFieldValue, marks: IntArray, pending: Int?): Int {
        val sel = value.selection
        if (sel.collapsed) return pending ?: maskBefore(marks, sel.min)
        var m = -1
        val end = sel.max.coerceAtMost(marks.size)
        for (i in sel.min until end) {
            m = m and marks[i]
        }
        return if (m == -1) 0 else m
    }

    fun toggleMark(
        value: TextFieldValue,
        marks: IntArray,
        pending: Int?,
        bit: Int
    ): Pair<IntArray, Int?> {
        val sel = value.selection
        val safeMarks = if (marks.size == value.text.length) marks.copyOf() else IntArray(value.text.length)
        if (sel.collapsed) {
            val base = pending ?: maskBefore(safeMarks, sel.min)
            return safeMarks to (base xor bit)
        }
        val active = activeMask(value, safeMarks, pending)
        val clear = (active and bit) != 0
        val end = sel.max.coerceAtMost(safeMarks.size)
        for (i in sel.min until end) {
            safeMarks[i] = if (clear) (safeMarks[i] and bit.inv()) else (safeMarks[i] or bit)
        }
        return safeMarks to null
    }

    fun findMatches(text: String, query: String): List<TextRange> {
        if (query.isEmpty()) return emptyList()
        val hay = text.lowercase()
        val needle = query.lowercase()
        val out = mutableListOf<TextRange>()
        var idx = 0
        while (true) {
            val at = hay.indexOf(needle, idx)
            if (at < 0) break
            out.add(TextRange(at, at + needle.length))
            idx = at + needle.length
        }
        return out
    }

    fun buildAnnotated(
        text: String,
        marks: IntArray,
        accent: Color,
        codeBg: Color,
        plainCode: Boolean = false,
        findQuery: String = "",
        activeMatchIndex: Int = -1
    ): AnnotatedString {
        if (text.isEmpty()) return AnnotatedString("")
        val n = text.length
        val safeMarks = if (marks.size == n) marks else IntArray(n)

        // kind: 0 = none, 1 = url, 2 = tag
        val kind = IntArray(n)
        if (!plainCode) {
            NoteMarkdownCodec.URL_REGEX.findAll(text).forEach { m ->
                for (i in m.range) kind[i] = 1
            }
            NoteMarkdownCodec.TAG_REGEX.findAll(text).forEach { m ->
                for (i in m.range) if (kind[i] == 0) kind[i] = 2
            }
        }

        val hl = IntArray(n)
        if (findQuery.isNotEmpty()) {
            val matches = findMatches(text, findQuery)
            matches.forEachIndexed { mi, range ->
                val flag = if (mi == activeMatchIndex) 2 else 1
                for (i in range.start until range.end.coerceAtMost(n)) hl[i] = flag
            }
        }

        fun keyOf(i: Int): Int {
            val m = if (plainCode) 0 else safeMarks[i]
            return m or (kind[i] shl 5) or (hl[i] shl 8)
        }

        val builder = AnnotatedString.Builder(text)
        var start = 0
        var key = keyOf(0)
        for (i in 1..n) {
            val k = if (i < n) keyOf(i) else -1
            if (k != key) {
                val style = spanStyleFor(key, accent, codeBg)
                if (style != null) {
                    builder.addStyle(style, start, i)
                }
                start = i
                key = k
            }
        }
        return builder.toAnnotatedString()
    }

    private fun spanStyleFor(key: Int, accent: Color, codeBg: Color): SpanStyle? {
        if (key == 0) return null
        val m = key and 31
        val kind = (key shr 5) and 7
        val hl = (key shr 8) and 3

        val decorations = mutableListOf<TextDecoration>()
        if ((m and Fmt.STRIKE) != 0) decorations.add(TextDecoration.LineThrough)
        if (kind == 1) decorations.add(TextDecoration.Underline)

        var bg: Color = Color.Unspecified
        if ((m and Fmt.CODE) != 0) bg = codeBg
        if ((m and Fmt.MARK) != 0) bg = HighlightYellow
        if (hl == 1) bg = FindMatchAmber
        if (hl == 2) bg = FindMatchActiveOrange

        return SpanStyle(
            fontWeight = when {
                (m and Fmt.BOLD) != 0 -> FontWeight.Bold
                kind == 2 -> FontWeight.SemiBold
                else -> null
            },
            fontStyle = if ((m and Fmt.ITALIC) != 0) FontStyle.Italic else null,
            textDecoration = when (decorations.size) {
                0 -> null
                1 -> decorations[0]
                else -> TextDecoration.combine(decorations)
            },
            color = if (kind != 0) accent else Color.Unspecified,
            background = bg,
            fontFamily = if ((m and Fmt.CODE) != 0) FontFamily.Monospace else null
        )
    }
}
