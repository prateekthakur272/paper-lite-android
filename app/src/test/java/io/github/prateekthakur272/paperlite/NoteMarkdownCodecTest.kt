package io.github.prateekthakur272.paperlite

import io.github.prateekthakur272.paperlite.domain.markdown.Fmt
import io.github.prateekthakur272.paperlite.domain.markdown.NoteMarkdownCodec
import io.github.prateekthakur272.paperlite.domain.markdown.RichBlockType
import io.github.prateekthakur272.paperlite.presentation.screen.editor.state.AttrTextOps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteMarkdownCodecTest {

    @Test
    fun parseAndSerializeRoundTrip() {
        val md = """
            # Heading One
            ## Heading Two
            Hello **bold** and *italic* and ~~strike~~ and ==mark== and `code`
            - [ ] Task A
            - [x] Task B
            - Bullet item
              - Nested bullet
            1. Step one
            > A quote
            ```
            val x = 1
            ```
        """.trimIndent()

        val blocks = NoteMarkdownCodec.parse(md)
        assertEquals(RichBlockType.H1, blocks[0].type)
        assertEquals("Heading One", blocks[0].text)
        assertEquals(RichBlockType.H2, blocks[1].type)
        assertEquals(RichBlockType.PARAGRAPH, blocks[2].type)
        assertTrue(blocks[2].text.contains("bold"))
        assertTrue(blocks[2].marks[blocks[2].text.indexOf("bold")] and Fmt.BOLD != 0)
        assertTrue(blocks[2].marks[blocks[2].text.indexOf("italic")] and Fmt.ITALIC != 0)
        assertTrue(blocks[2].marks[blocks[2].text.indexOf("strike")] and Fmt.STRIKE != 0)
        assertTrue(blocks[2].marks[blocks[2].text.indexOf("mark")] and Fmt.MARK != 0)
        assertTrue(blocks[2].marks[blocks[2].text.indexOf("code")] and Fmt.CODE != 0)

        assertEquals(RichBlockType.TODO, blocks[3].type)
        assertEquals(false, blocks[3].checked)
        assertEquals(RichBlockType.TODO, blocks[4].type)
        assertEquals(true, blocks[4].checked)
        assertEquals(1, blocks[6].indent)
        assertEquals(RichBlockType.NUMBER, blocks[7].type)
        assertEquals(RichBlockType.QUOTE, blocks[8].type)
        assertEquals(RichBlockType.CODE, blocks[9].type)
        assertEquals("val x = 1", blocks[9].text)

        val serialized = NoteMarkdownCodec.serialize(blocks)
        assertEquals(md, serialized)
    }

    @Test
    fun extractTagsAndUrlsIgnoresCodeBlocks() {
        val md = """
            Check #android and https://example.com/docs today #kotlin
            ```
            #notATag https://ignored.example
            ```
        """.trimIndent()
        assertEquals(listOf("#android", "#kotlin"), NoteMarkdownCodec.extractTagsFromMarkdown(md))
        assertEquals(listOf("https://example.com/docs"), NoteMarkdownCodec.extractUrlsFromMarkdown(md))
    }

    @Test
    fun toggleTodoAndSortSinksCheckedItem() {
        val md = """
            - [ ] First
            - [ ] Second
            - [x] Done
        """.trimIndent()
        val res = NoteMarkdownCodec.toggleTodoAndSort(md, 0)
        assertNotNull(res)
        val expected = """
            - [ ] Second
            - [x] Done
            - [x] First
        """.trimIndent()
        assertEquals(expected, res!!.markdown)
    }

    @Test
    fun typingShortcutsMatchExpectedTypes() {
        assertEquals(RichBlockType.H1 to "Title", NoteMarkdownCodec.matchTypingShortcut("# Title"))
        assertEquals(RichBlockType.H2 to "Sub", NoteMarkdownCodec.matchTypingShortcut("## Sub"))
        assertEquals(RichBlockType.TODO to "Buy milk", NoteMarkdownCodec.matchTypingShortcut("[] Buy milk"))
        assertEquals(RichBlockType.BULLET to "Item", NoteMarkdownCodec.matchTypingShortcut("- Item"))
        assertEquals(RichBlockType.QUOTE to "Words", NoteMarkdownCodec.matchTypingShortcut("> Words"))
    }

    @Test
    fun attrRemarkPreservesFormatOnInsert() {
        val old = "ab"
        val oldMarks = intArrayOf(Fmt.BOLD, Fmt.BOLD)
        val updated = AttrTextOps.remark(old, oldMarks, "axb")
        assertEquals(3, updated.size)
        assertEquals(Fmt.BOLD, updated[0])
        assertEquals(Fmt.BOLD, updated[1])
        assertEquals(Fmt.BOLD, updated[2])
    }
}
