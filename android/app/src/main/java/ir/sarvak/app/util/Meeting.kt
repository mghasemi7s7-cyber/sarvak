package ir.sarvak.app.util

import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import java.util.Calendar

/**
 * جلسه یک «اقدام» با عنوان ثابت است؛ نوع تازه نساختیم چون سرور نوع ناشناخته را به یادداشت تبدیل می‌کند.
 */
object Meeting {
    const val TITLE = "جلسه"
    const val REMIND_BEFORE = 60 * 60_000L
    private val WEEKDAYS = arrayOf("", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")

    fun isMeeting(e: EntryEntity): Boolean =
        e.type == EntryType.ACTION && e.title == TITLE && e.dueAt != null && e.content.startsWith(TITLE)

    fun content(topic: String): String = topic.trim().let { if (it.isEmpty()) TITLE else "$TITLE: $it" }

    fun topic(e: EntryEntity): String = e.content.removePrefix(TITLE).removePrefix(":").trim()

    /** «شنبه ۱۲ دی» */
    fun dayLabel(at: Long): String {
        val weekday = WEEKDAYS[Calendar.getInstance().apply { timeInMillis = at }.get(Calendar.DAY_OF_WEEK)]
        return "$weekday ${PersianDate.formatDate(at).substringBeforeLast(' ')}"
    }

    fun whenLabel(at: Long): String = "${dayLabel(at)} · ${PersianDate.formatTime(at)}"

    fun smsText(at: Long, topic: String): String = buildString {
        append("سلام، وقت‌تان بخیر.\n")
        append("برای ${dayLabel(at)} ساعت ${PersianDate.formatTime(at)} با هم جلسه گذاشتیم")
        if (topic.isNotBlank()) append(" (موضوع: ${topic.trim()})")
        append(".\nلطفاً یادتان بماند.")
    }

    /** یک ساعت قبل؛ اگر کمتر از یک ساعت مانده، سر وقت جلسه. */
    fun reminderFor(at: Long, now: Long): Long = (at - REMIND_BEFORE).let { if (it > now) it else at }

    /** نزدیک‌ترین ساعت کامل که دست‌کم یک ساعت فاصله دارد. */
    fun defaultTime(now: Long): Long = Calendar.getInstance().apply {
        timeInMillis = now
        add(Calendar.HOUR_OF_DAY, 2)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        val hour = get(Calendar.HOUR_OF_DAY)
        if (hour < 8) set(Calendar.HOUR_OF_DAY, 10)
        else if (hour > 21) { add(Calendar.DAY_OF_YEAR, 1); set(Calendar.HOUR_OF_DAY, 10) }
    }.timeInMillis
}
