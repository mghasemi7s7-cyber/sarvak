package ir.sarvak.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MathAndBiDiTest {

    @Test
    fun evaluatesInlineMathLatinAndPersian() {
        val m1 = MathEvaluator.detectTrailingMath("125 * 4 =")
        assertNotNull(m1)
        assertEquals("500", m1?.resultFormatted)
        assertFalse(m1!!.usesPersianDigits)

        val m2 = MathEvaluator.detectTrailingMath("جمع فاکتور ۱۲۵ × ۴ =")
        assertNotNull(m2)
        assertEquals("۵۰۰", m2?.resultFormatted)
        assertTrue(m2!!.usesPersianDigits)

        val m3 = MathEvaluator.detectTrailingMath("(100 + 50) / 3 =")
        assertEquals("50", m3?.resultFormatted)

        val m4 = MathEvaluator.detectTrailingMath("2 ^ 10 =")
        assertEquals("1,024", m4?.resultFormatted)

        // Simple number without operator should NOT trigger math suggestion
        assertNull(MathEvaluator.detectTrailingMath("5 ="))
        // Division by zero handled safely
        assertNull(MathEvaluator.detectTrailingMath("10 / 0 ="))
    }

    @Test
    fun detectsParagraphDirectionAccurately() {
        assertTrue(RichDocumentEngine.detectParagraphIsRtl("موضوع جلسه امروز"))
        assertTrue(RichDocumentEngine.detectParagraphIsRtl("1. سلام دنیا"))
        assertFalse(RichDocumentEngine.detectParagraphIsRtl("Welcome Aboard!"))
        assertFalse(RichDocumentEngine.detectParagraphIsRtl("123 Hello World"))
        assertTrue(RichDocumentEngine.detectParagraphIsRtl("   ", defaultRtl = true))
        assertFalse(RichDocumentEngine.detectParagraphIsRtl("   ", defaultRtl = false))
    }

    @Test
    fun sortsCheckedItemsToBottomOfContiguousChecklist() {
        val blocks = listOf(
            RichBlock(id = "t", type = RichBlockType.TITLE, text = "خرید"),
            RichBlock(id = "a", type = RichBlockType.CHECKLIST, text = "نان", checked = true),
            RichBlock(id = "b", type = RichBlockType.CHECKLIST, text = "شیر", checked = false),
            RichBlock(id = "c", type = RichBlockType.CHECKLIST, text = "تخم مرغ", checked = false),
            RichBlock(id = "end", type = RichBlockType.BODY, text = "یادداشت")
        )
        val sorted = RichDocumentEngine.sortChecklistSection(blocks, 1)
        assertEquals(listOf("t", "b", "c", "a", "end"), sorted.map { it.id })
    }
}
