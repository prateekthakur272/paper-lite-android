package io.github.prateekthakur272.paperlite.domain.markdown

/**
 * Internal Markdown <-> structured block conversion for Paperlite notes.
 *
 * The editor never exposes raw Markdown syntax: it edits [ParsedBlock]s
 * (plain text + per-UTF-16-code-unit format bitmask) and only serializes
 * to Markdown for storage and export.
 *
 * Ported from devspace's `note_markdown.dart`.
 */
object Fmt {
    const val NONE = 0
    const val BOLD = 1
    const val ITALIC = 2
    const val STRIKE = 4
    const val CODE = 8
    const val MARK = 16
}

enum class RichBlockType {
    PARAGRAPH,
    H1,
    H2,
    BULLET,
    NUMBER,
    TODO,
    QUOTE,
    CODE;

    val isList: Boolean
        get() = this == BULLET || this == NUMBER || this == TODO
}

data class ParsedBlock(
    val type: RichBlockType = RichBlockType.PARAGRAPH,
    val indent: Int = 0,
    val checked: Boolean = false,
    val text: String = "",
    val marks: IntArray = IntArray(text.length)
) {
    val isList: Boolean get() = type.isList

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ParsedBlock) return false
        return type == other.type &&
            indent == other.indent &&
            checked == other.checked &&
            text == other.text &&
            marks.contentEquals(other.marks)
    }

    override fun hashCode(): Int {
        var result = type.hashCode()
        result = 31 * result + indent
        result = 31 * result + checked.hashCode()
        result = 31 * result + text.hashCode()
        result = 31 * result + marks.contentHashCode()
        return result
    }
}

data class TodoItemPreview(
    val todoIndex: Int,
    val text: String,
    val checked: Boolean,
    val indent: Int
)

data class ToggleTodoResult(
    val markdown: String,
    val order: List<Int>
)

object NoteMarkdownCodec {

    private const val ESCAPABLE = "\\*_`~=#[]-+>."

    val TAG_REGEX = Regex("""(?<![\w&/#])#[A-Za-z][\w-]*""")
    val URL_REGEX = Regex("""https?://[^\s<>()\[\]]+""")
    private val TODO_LINE = Regex("""^(\s*)[-*+]\s+\[([ xX])]\s?(.*)$""")
    private val HEADING_LINE = Regex("""^(#{1,6})\s+(.*)$""")
    private val BULLET_LINE = Regex("""^(\s*)[-*+]\s+(.*)$""")
    private val NUMBER_LINE = Regex("""^(\s*)\d+[.)]\s+(.*)$""")
    private val QUOTE_LINE = Regex("""^\s*>\s?(.*)$""")
    private val INLINE_LINK = Regex("""\[([^\]\n]*)]\(([^)\n]*)\)""")
    private val LEADING_SYNTAX = Regex("""^(\s*(#{1,6}\s|[-*+]\s|>|\d+[.)]\s)|```)""")
    private val TRAILING_URL_PUNCT = Regex("""[.,;:!?]+$""")
    private val CHECKBOX_TOKEN = Regex("""\[[ xX]]""")

    private val SCOPED = listOf(
        Fmt.BOLD to "**",
        Fmt.ITALIC to "*",
        Fmt.STRIKE to "~~",
        Fmt.MARK to "=="
    )

    // ---------------------------------------------------------------------------
    // Parse
    // ---------------------------------------------------------------------------

    fun parse(markdown: String): List<ParsedBlock> {
        val normalized = markdown.replace("\r\n", "\n")
        val lines = normalized.split("\n")
        val out = mutableListOf<ParsedBlock>()
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            if (line.trimStart().startsWith("```")) {
                val buf = mutableListOf<String>()
                i++
                while (i < lines.size && !lines[i].trimStart().startsWith("```")) {
                    buf.add(lines[i])
                    i++
                }
                i++
                val codeText = buf.joinToString("\n")
                out.add(ParsedBlock(type = RichBlockType.CODE, text = codeText))
                continue
            }
            i++
            out.add(parseLine(line))
        }
        if (out.isEmpty()) out.add(ParsedBlock())
        return out
    }

    private fun indentOf(ws: String): Int {
        val spaces = ws.replace("\t", "  ").length
        return (spaces / 2).coerceIn(0, 3)
    }

    private fun inlineBlock(
        type: RichBlockType,
        raw: String,
        indent: Int = 0,
        checked: Boolean = false
    ): ParsedBlock {
        val (plainText, marks) = parseInline(raw)
        return ParsedBlock(
            type = type,
            indent = indent,
            checked = checked,
            text = plainText,
            marks = marks
        )
    }

    private fun parseLine(line: String): ParsedBlock {
        HEADING_LINE.matchEntire(line)?.let { m ->
            val level = m.groupValues[1].length
            val type = if (level == 1) RichBlockType.H1 else RichBlockType.H2
            return inlineBlock(type, m.groupValues[2])
        }
        TODO_LINE.matchEntire(line)?.let { m ->
            val indent = indentOf(m.groupValues[1])
            val checked = m.groupValues[2].equals("x", ignoreCase = true)
            return inlineBlock(RichBlockType.TODO, m.groupValues[3], indent, checked)
        }
        BULLET_LINE.matchEntire(line)?.let { m ->
            return inlineBlock(RichBlockType.BULLET, m.groupValues[2], indentOf(m.groupValues[1]))
        }
        NUMBER_LINE.matchEntire(line)?.let { m ->
            return inlineBlock(RichBlockType.NUMBER, m.groupValues[2], indentOf(m.groupValues[1]))
        }
        QUOTE_LINE.matchEntire(line)?.let { m ->
            return inlineBlock(RichBlockType.QUOTE, m.groupValues[1])
        }
        return inlineBlock(RichBlockType.PARAGRAPH, line)
    }

    private fun isWord(ch: Char): Boolean = ch.isLetterOrDigit() || ch == '_'

    fun parseInline(s: String): Pair<String, IntArray> {
        val sb = StringBuilder()
        val marks = mutableListOf<Int>()
        var active = 0

        fun add(ch: Char, extra: Int = 0) {
            sb.append(ch)
            marks.add(active or extra)
        }

        fun consumeDouble(token: String, bit: Int, idx: Int): Boolean {
            if (!s.startsWith(token, idx)) return false
            if ((active and bit) != 0) {
                active = active and bit.inv()
                return true
            }
            if (s.indexOf(token, idx + 2) > idx + 1) {
                active = active or bit
                return true
            }
            return false
        }

        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length && ESCAPABLE.contains(s[i + 1])) {
                add(s[i + 1])
                i += 2
                continue
            }
            if (c == '`') {
                val end = s.indexOf('`', i + 1)
                if (end > i + 1) {
                    for (k in (i + 1) until end) {
                        add(s[k], Fmt.CODE)
                    }
                    i = end + 1
                    continue
                }
            }
            if (consumeDouble("**", Fmt.BOLD, i)) {
                i += 2
                continue
            }
            if (consumeDouble("~~", Fmt.STRIKE, i)) {
                i += 2
                continue
            }
            if (consumeDouble("==", Fmt.MARK, i)) {
                i += 2
                continue
            }
            if (c == '*' || c == '_') {
                val prev = if (i > 0) s[i - 1] else null
                val next = if (i + 1 < s.length) s[i + 1] else null
                if ((active and Fmt.ITALIC) != 0) {
                    if (c == '*' || next == null || !isWord(next)) {
                        active = active and Fmt.ITALIC.inv()
                        i++
                        continue
                    }
                } else {
                    val canOpen = next != null &&
                        !next.isWhitespace() &&
                        (c == '*' || prev == null || !isWord(prev)) &&
                        s.indexOf(c, i + 2) > 0
                    if (canOpen) {
                        active = active or Fmt.ITALIC
                        i++
                        continue
                    }
                }
            }
            if (c == '[') {
                val lm = INLINE_LINK.matchAt(s, i)
                if (lm != null) {
                    val label = lm.groupValues[1]
                    val url = lm.groupValues[2]
                    val shown = if (label.isEmpty() || label == url) url else "$label ($url)"
                    shown.forEach { add(it) }
                    i = lm.range.last + 1
                    continue
                }
            }
            add(c)
            i++
        }
        return sb.toString() to marks.toIntArray()
    }

    // ---------------------------------------------------------------------------
    // Serialize
    // ---------------------------------------------------------------------------

    fun serialize(blocks: List<ParsedBlock>): String {
        val lines = blocks.map { b ->
            val pad = "  ".repeat(b.indent.coerceIn(0, 3))
            when (b.type) {
                RichBlockType.CODE -> "```\n${b.text}\n```"
                RichBlockType.H1 -> "# ${inlineOut(b)}"
                RichBlockType.H2 -> "## ${inlineOut(b)}"
                RichBlockType.BULLET -> "$pad- ${inlineOut(b)}"
                RichBlockType.NUMBER -> "${pad}1. ${inlineOut(b)}"
                RichBlockType.TODO -> "$pad- [${if (b.checked) "x" else " "}] ${inlineOut(b)}"
                RichBlockType.QUOTE -> "> ${inlineOut(b)}"
                RichBlockType.PARAGRAPH -> {
                    val t = inlineOut(b)
                    if (LEADING_SYNTAX.containsMatchIn(t)) "\\$t" else t
                }
            }
        }
        return lines.joinToString("\n").trimEnd()
    }

    private fun escapeAt(t: String, i: Int): String {
        val c = t[i]
        val prev = if (i > 0) t[i - 1] else null
        val next = if (i + 1 < t.length) t[i + 1] else null
        if (c == '\\' || c == '*' || c == '`') return "\\$c"
        if ((c == '~' || c == '=') && (next == c || prev == c)) return "\\$c"
        if (c == '_' && (prev == null || !isWord(prev)) && next != null && !next.isWhitespace()) {
            return "\\_"
        }
        return c.toString()
    }

    /**
     * Emits scoped open/close markers per format. Markers never touch whitespace
     * so other Markdown renderers parse them cleanly.
     */
    private fun inlineOut(block: ParsedBlock): String {
        val t = block.text
        if (t.isEmpty()) return ""
        val marks = if (block.marks.size == t.length) block.marks else IntArray(t.length)
        val out = mutableListOf<String>()
        var lastContent = -1
        var open = 0

        fun close(bit: Int, marker: String) {
            out.add(lastContent + 1, marker)
            lastContent++
            open = open and bit.inv()
        }

        var i = 0
        while (i < t.length) {
            val m = marks[i]
            val isCode = (m and Fmt.CODE) != 0
            var j = i + 1
            if (isCode) {
                while (j < t.length && marks[j] == m) j++
            }
            val isWs = !isCode && t[i].isWhitespace()

            for ((bit, marker) in SCOPED) {
                val want = (m and bit) != 0
                if (!want && (open and bit) != 0) {
                    close(bit, marker)
                } else if (want && (open and bit) == 0 && !isWs) {
                    out.add(marker)
                    open = open or bit
                }
            }

            if (isCode) {
                out.add("`${t.substring(i, j).replace('`', '\'')}`")
                lastContent = out.size - 1
            } else {
                out.add(escapeAt(t, i))
                if (!isWs) lastContent = out.size - 1
            }
            i = j
        }
        for ((bit, marker) in SCOPED.asReversed()) {
            if ((open and bit) != 0) close(bit, marker)
        }
        return out.joinToString("")
    }

    // ---------------------------------------------------------------------------
    // Derived data & checklist utilities
    // ---------------------------------------------------------------------------

    fun extractTags(blocks: List<ParsedBlock>): List<String> {
        val out = mutableListOf<String>()
        for (b in blocks) {
            if (b.type == RichBlockType.CODE) continue
            for (m in TAG_REGEX.findAll(b.text)) {
                val tag = m.value
                if (!out.contains(tag)) out.add(tag)
            }
        }
        return out
    }

    fun extractTagsFromMarkdown(markdown: String): List<String> =
        extractTags(parse(markdown))

    fun extractUrls(blocks: List<ParsedBlock>): List<String> {
        val out = mutableListOf<String>()
        for (b in blocks) {
            if (b.type == RichBlockType.CODE) continue
            for (m in URL_REGEX.findAll(b.text)) {
                val url = m.value.replace(TRAILING_URL_PUNCT, "")
                if (!out.contains(url)) out.add(url)
            }
        }
        return out
    }

    fun extractUrlsFromMarkdown(markdown: String): List<String> =
        extractUrls(parse(markdown))

    /** Human-readable plain text preview (excluding checklist items). */
    fun plain(markdown: String): String {
        val lines = mutableListOf<String>()
        for (b in parse(markdown)) {
            if (b.type == RichBlockType.TODO) continue
            val t = b.text.trim()
            if (t.isNotEmpty()) lines.add(t)
        }
        return lines.joinToString("\n")
    }

    fun extractTodos(markdown: String): List<TodoItemPreview> {
        val out = mutableListOf<TodoItemPreview>()
        var idx = 0
        for (b in parse(markdown)) {
            if (b.type == RichBlockType.TODO) {
                out.add(TodoItemPreview(idx++, b.text, b.checked, b.indent))
            }
        }
        return out
    }

    fun hasTodoLines(markdown: String): Boolean =
        markdown.split("\n").any { TODO_LINE.matches(it) }

    fun todoLineCount(markdown: String): Int =
        markdown.split("\n").count { TODO_LINE.matches(it) }

    /**
     * Toggles the [todoIndex]-th checklist line in [markdown] and moves it
     * (along with nested sub-items) to the end of its list when checked, or
     * back above the completed items when unchecked.
     */
    fun toggleTodoAndSort(markdown: String, todoIndex: Int): ToggleTodoResult? {
        val lines = markdown.replace("\r\n", "\n").split("\n")
        val todoIdxByLine = mutableMapOf<Int, Int>()
        var n = 0
        lines.forEachIndexed { i, line ->
            if (TODO_LINE.matches(line)) todoIdxByLine[i] = n++
        }
        val targetLine = todoIdxByLine.entries.firstOrNull { it.value == todoIndex }?.key
            ?: return null

        data class Entry(val text: String, val orig: Int)
        val entries = lines.mapIndexed { i, s -> Entry(s, i) }.toMutableList()

        fun isTodo(i: Int) = TODO_LINE.matches(entries[i].text)
        fun indent(i: Int) = indentOf(TODO_LINE.matchEntire(entries[i].text)!!.groupValues[1])
        fun isChecked(i: Int) =
            TODO_LINE.matchEntire(entries[i].text)!!.groupValues[2].equals("x", ignoreCase = true)

        val wasChecked = isChecked(targetLine)
        val flipped = entries[targetLine].text.replaceFirst(
            CHECKBOX_TOKEN,
            if (wasChecked) "[ ]" else "[x]"
        )
        entries[targetLine] = entries[targetLine].copy(text = flipped)
        val nowChecked = !wasChecked
        val baseIndent = indent(targetLine)

        var end = targetLine + 1
        while (end < entries.size && isTodo(end) && indent(end) > baseIndent) {
            end++
        }
        val group = entries.subList(targetLine, end).toList()
        entries.subList(targetLine, end).clear()

        var rs = targetLine
        while (rs > 0 && isTodo(rs - 1) && indent(rs - 1) >= baseIndent) rs--
        var re = targetLine
        while (re < entries.size && isTodo(re) && indent(re) >= baseIndent) re++

        var insertAt = targetLine.coerceIn(rs, re)
        if (nowChecked) {
            insertAt = re
        } else {
            for (k in rs until re) {
                if (indent(k) == baseIndent && isChecked(k)) {
                    insertAt = k
                    break
                }
            }
        }
        entries.addAll(insertAt, group)

        val newOrder = entries.mapNotNull { todoIdxByLine[it.orig] }
        return ToggleTodoResult(
            markdown = entries.joinToString("\n") { it.text },
            order = newOrder
        )
    }

    /**
     * Checks markdown-style typing shortcuts at the start of a paragraph.
     * Returns the converted (RichBlockType, remainingText) or null if no shortcut matched.
     */
    fun matchTypingShortcut(text: String): Pair<RichBlockType, String>? {
        return when {
            text.startsWith("# ") -> RichBlockType.H1 to text.removePrefix("# ")
            text.startsWith("## ") -> RichBlockType.H2 to text.removePrefix("## ")
            text.startsWith("[] ") -> RichBlockType.TODO to text.removePrefix("[] ")
            text.startsWith("[ ] ") -> RichBlockType.TODO to text.removePrefix("[ ] ")
            text.startsWith("- [ ] ") -> RichBlockType.TODO to text.removePrefix("- [ ] ")
            text.startsWith("- ") || text.startsWith("* ") ->
                RichBlockType.BULLET to text.drop(2)
            text.startsWith("1. ") -> RichBlockType.NUMBER to text.removePrefix("1. ")
            text.startsWith("> ") -> RichBlockType.QUOTE to text.removePrefix("> ")
            text.startsWith("```") -> RichBlockType.CODE to text.removePrefix("```")
            else -> null
        }
    }
}
