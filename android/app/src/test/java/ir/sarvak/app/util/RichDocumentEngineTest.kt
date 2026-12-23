package ir.sarvak.app.util

import androidx.compose.ui.text.TextRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RichDocumentEngineTest {

    @Test
    fun legacyMarkdownConvertsWithoutRawMarkers() {
        val doc = RichDocumentEngine.parseLegacyToDocument(
            title = "موضوع",
            content = "# تیتر اول\n## تیتر دوم\nمتن **ضخیم** و *کج* و __زیرخط__ و ~~خط‌خورده~~ و ==هایلایت==\n☐ خرید شیر\n☑ تماس با مشتری\n• نکته مهم\n1. مورد اول"
        )
        assertEquals(RichBlockType.TITLE, doc.blocks[0].type)
        assertEquals("موضوع", doc.blocks[0].text)

        assertEquals(RichBlockType.TITLE, doc.blocks[1].type)
        assertEquals("تیتر اول", doc.blocks[1].text)
        assertFalse(doc.blocks[1].text.contains("#"))

        assertEquals(RichBlockType.HEADING, doc.blocks[2].type)
        assertEquals("تیتر دوم", doc.blocks[2].text)

        val formatted = doc.blocks[3]
        assertFalse(formatted.text.contains("**"))
        assertFalse(formatted.text.contains("__"))
        assertFalse(formatted.text.contains("~~"))
        assertFalse(formatted.text.contains("=="))
        assertTrue(formatted.spans.any { it.kind == InlineStyleKind.BOLD && formatted.text.substring(it.start, it.end) == "ضخیم" })
        assertTrue(formatted.spans.any { it.kind == InlineStyleKind.ITALIC && formatted.text.substring(it.start, it.end) == "کج" })
        assertTrue(formatted.spans.any { it.kind == InlineStyleKind.UNDERLINE && formatted.text.substring(it.start, it.end) == "زیرخط" })
        assertTrue(formatted.spans.any { it.kind == InlineStyleKind.STRIKE && formatted.text.substring(it.start, it.end) == "خط‌خورده" })
        assertTrue(formatted.spans.any { it.kind == InlineStyleKind.HIGHLIGHT && formatted.text.substring(it.start, it.end) == "هایلایت" })

        assertEquals(RichBlockType.CHECKLIST, doc.blocks[4].type)
        assertFalse(doc.blocks[4].checked)
        assertEquals("خرید شیر", doc.blocks[4].text)

        assertEquals(RichBlockType.CHECKLIST, doc.blocks[5].type)
        assertTrue(doc.blocks[5].checked)
        assertEquals("تماس با مشتری", doc.blocks[5].text)

        assertEquals(RichBlockType.BULLET, doc.blocks[6].type)
        assertEquals("نکته مهم", doc.blocks[6].text)

        assertEquals(RichBlockType.NUMBERED, doc.blocks[7].type)
        assertEquals("مورد اول", doc.blocks[7].text)
    }

    @Test
    fun changeBlockTypeNeverAppendsStarsOrHashes() {
        val block = RichBlock(type = RichBlockType.BODY, text = "موضوع")
        val asTitle = RichDocumentEngine.changeBlockType(block, RichBlockType.TITLE)
        assertEquals(RichBlockType.TITLE, asTitle.type)
        assertEquals("موضوع", asTitle.text)

        val asHeading = RichDocumentEngine.changeBlockType(asTitle, RichBlockType.HEADING)
        assertEquals(RichBlockType.HEADING, asHeading.type)
        assertEquals("موضوع", asHeading.text)

        val asSub = RichDocumentEngine.changeBlockType(asHeading, RichBlockType.SUBHEADING)
        assertEquals(RichBlockType.SUBHEADING, asSub.type)
        assertEquals("موضوع", asSub.text)

        val asCheck = RichDocumentEngine.changeBlockType(asSub, RichBlockType.CHECKLIST)
        assertEquals(RichBlockType.CHECKLIST, asCheck.type)
        assertEquals("موضوع", asCheck.text)
        assertFalse(asCheck.checked)
    }

    @Test
    fun toggleInlineStyleOnSelectionAndOff() {
        val b = RichBlock(type = RichBlockType.BODY, text = "سلام دنیا عزیز")
        val bolded = RichDocumentEngine.toggleStyleOnRange(b, InlineStyleKind.BOLD, TextRange(5, 9))
        assertTrue(RichDocumentEngine.isStyleActiveAt(bolded, InlineStyleKind.BOLD, TextRange(5, 9)))
        assertEquals(1, bolded.spans.size)
        assertEquals("دنیا", bolded.text.substring(bolded.spans[0].start, bolded.spans[0].end))

        // Toggle off removes only selected part
        val unbolded = RichDocumentEngine.toggleStyleOnRange(bolded, InlineStyleKind.BOLD, TextRange(5, 9))
        assertFalse(RichDocumentEngine.isStyleActiveAt(unbolded, InlineStyleKind.BOLD, TextRange(5, 9)))
        assertTrue(unbolded.spans.isEmpty())
    }

    @Test
    fun textEditShiftsSpansAndAppliesActiveTypingStyle() {
        // "سلام دنیا" -> bold on "دنیا" (5..9)
        val initial = RichBlock(
            type = RichBlockType.BODY,
            text = "سلام دنیا",
            spans = listOf(InlineSpan(5, 9, InlineStyleKind.BOLD))
        )
        // Insert "ای " at start -> bold should shift to "دنیا" (8..12)
        val inserted = RichDocumentEngine.applyTextEdit(initial, "ای سلام دنیا", emptySet())
        assertEquals(1, inserted.spans.size)
        assertEquals("دنیا", inserted.text.substring(inserted.spans[0].start, inserted.spans[0].end))

        // Type " بزرگ" with ITALIC active -> italic applies to new chars only
        val typedItalic = RichDocumentEngine.applyTextEdit(inserted, "ای سلام دنیا بزرگ", setOf(InlineStyleKind.ITALIC))
        assertTrue(typedItalic.spans.any { it.kind == InlineStyleKind.ITALIC && typedItalic.text.substring(it.start, it.end) == " بزرگ" })
    }

    @Test
    fun enterKeySplitsNaturallyAndExitsEmptyList() {
        val titleBlocks = listOf(RichBlock(type = RichBlockType.TITLE, text = "موضوع"))
        val (afterTitle, cursor1) = RichDocumentEngine.splitBlockOnEnter(titleBlocks, 0, 5)
        assertEquals(2, afterTitle.size)
        assertEquals(RichBlockType.TITLE, afterTitle[0].type)
        assertEquals("موضوع", afterTitle[0].text)
        assertEquals(RichBlockType.BODY, afterTitle[1].type)
        assertEquals(1 to 0, cursor1)

        // Checklist enter -> continues checklist
        val checkBlocks = listOf(RichBlock(type = RichBlockType.CHECKLIST, text = "کار اول"))
        val (afterCheck, _) = RichDocumentEngine.splitBlockOnEnter(checkBlocks, 0, 7)
        assertEquals(2, afterCheck.size)
        assertEquals(RichBlockType.CHECKLIST, afterCheck[1].type)

        // Empty checklist enter -> exits to BODY
        val emptyCheck = listOf(RichBlock(type = RichBlockType.CHECKLIST, text = ""))
        val (exited, _) = RichDocumentEngine.splitBlockOnEnter(emptyCheck, 0, 0)
        assertEquals(1, exited.size)
        assertEquals(RichBlockType.BODY, exited[0].type)
    }

    @Test
    fun backspaceMergesBlocksAndPreservesSpans() {
        val blocks = listOf(
            RichBlock(type = RichBlockType.BODY, text = "سلام ", spans = listOf(InlineSpan(0, 4, InlineStyleKind.BOLD))),
            RichBlock(type = RichBlockType.BODY, text = "دوست", spans = listOf(InlineSpan(0, 4, InlineStyleKind.UNDERLINE)))
        )
        val (merged, cursor) = RichDocumentEngine.mergeWithPreviousOnBackspace(blocks, 1)
        assertEquals(1, merged.size)
        assertEquals("سلام دوست", merged[0].text)
        assertEquals(0 to 5, cursor)
        assertTrue(merged[0].spans.any { it.kind == InlineStyleKind.BOLD && merged[0].text.substring(it.start, it.end) == "سلام" })
        assertTrue(merged[0].spans.any { it.kind == InlineStyleKind.UNDERLINE && merged[0].text.substring(it.start, it.end) == "دوست" })
    }

    @Test
    fun jsonRoundTripPreservesTableAndRichSpans() {
        val doc = RichDocument(
            blocks = listOf(
                RichBlock(type = RichBlockType.TITLE, text = "برنامه هفته"),
                RichBlock(type = RichBlockType.BODY, text = "توضیح مهم", spans = listOf(InlineSpan(6, 9, InlineStyleKind.HIGHLIGHT))),
                RichBlock(type = RichBlockType.CHECKLIST, text = "ارسال فاکتور", checked = true),
                RichBlock(
                    type = RichBlockType.TABLE,
                    rows = listOf(listOf("روز", "کار"), listOf("شنبه", "جلسه"))
                )
            )
        )
        val json = RichDocumentEngine.toJson(doc)
        val loaded = RichDocumentEngine.loadDocument("", "", json)
        assertEquals(4, loaded.blocks.size)
        assertEquals(RichBlockType.TITLE, loaded.blocks[0].type)
        assertEquals("برنامه هفته", loaded.blocks[0].text)
        assertEquals(InlineStyleKind.HIGHLIGHT, loaded.blocks[1].spans[0].kind)
        assertTrue(loaded.blocks[2].checked)
        assertEquals(RichBlockType.TABLE, loaded.blocks[3].type)
        assertEquals("جلسه", loaded.blocks[3].rows[1][1])

        // Plain text export never contains raw JSON or markdown symbols
        val (plainTitle, plainBody) = RichDocumentEngine.extractTitleAndPlainContent(loaded)
        assertEquals("برنامه هفته", plainTitle)
        assertFalse(plainBody.contains("\"blocks\""))
        assertFalse(plainBody.contains("**"))
        assertTrue(plainBody.contains("☑ ارسال فاکتور"))
        assertTrue(plainBody.contains("شنبه | جلسه"))
    }
}
