package ir.sarvak.app.util

import ir.sarvak.app.data.model.ActionPriority
import ir.sarvak.app.data.model.ActionRepeat
import ir.sarvak.app.data.model.ActionSubtask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionSubtaskCodecTest {

    @Test
    fun roundTripsSubtasksAndFiltersBlankItems() {
        val items = listOf(
            ActionSubtask(id = "1", text = "تماس اولیه با مشتری", done = true),
            ActionSubtask(id = "2", text = "   ", done = false),
            ActionSubtask(id = "3", text = "ارسال پیش‌فاکتور", done = false)
        )
        val encoded = ActionSubtaskCodec.encode(items)
        val decoded = ActionSubtaskCodec.decode(encoded)
        assertEquals(2, decoded.size)
        assertEquals("تماس اولیه با مشتری", decoded[0].text)
        assertTrue(decoded[0].done)
        assertEquals("ارسال پیش‌فاکتور", decoded[1].text)
    }

    @Test
    fun returnsNullOrEmptyForBlankInput() {
        assertNull(ActionSubtaskCodec.encode(emptyList()))
        assertNull(ActionSubtaskCodec.encode(listOf(ActionSubtask(text = "  "))))
        assertTrue(ActionSubtaskCodec.decode(null).isEmpty())
        assertTrue(ActionSubtaskCodec.decode("invalid-json").isEmpty())
    }

    @Test
    fun mapsActionPriorityAndRepeatSafely() {
        assertEquals(ActionPriority.HIGH, ActionPriority.fromLevel(3))
        assertEquals(ActionPriority.NONE, ActionPriority.fromLevel(99))
        assertEquals(ActionRepeat.WEEKLY, ActionRepeat.fromKey("weekly"))
        assertEquals(ActionRepeat.NONE, ActionRepeat.fromKey("unknown"))
    }
}
