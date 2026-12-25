package ir.sarvak.app.util

import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OverviewEntryItem
import java.util.Calendar

/** یک ستون از سه روز پیش‌رو. */
data class MeetingDay(val label: String, val start: Long, val items: List<OverviewEntryItem>)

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

    fun weekday(at: Long): String = WEEKDAYS[Calendar.getInstance().apply { timeInMillis = at }.get(Calendar.DAY_OF_WEEK)]

    /** «شنبه ۱۲ دی» */
    fun dayLabel(at: Long): String = "${weekday(at)} ${PersianDate.formatDate(at).substringBeforeLast(' ')}"

    private val NEAR_DAYS = listOf("امروز", "فردا", "پس‌فردا")

    /** سه روز پیش‌رو؛ جلسه‌های انجام‌شده‌ی همان روز هم می‌مانند تا روز کامل دیده شود. */
    fun nearDays(items: List<OverviewEntryItem>, now: Long): List<MeetingDay> {
        val meetings = items.filter { !it.entry.isDeleted && isMeeting(it.entry) }.sortedBy { it.entry.dueAt }
        return NEAR_DAYS.mapIndexed { i, label ->
            val start = FollowUps.startOfDay(now, i)
            val end = FollowUps.startOfDay(now, i + 1)
            MeetingDay(label, start, meetings.filter { it.entry.dueAt!! in start until end })
        }
    }

    /** زیر ستون‌ها: فقط روزهای بعد از پس‌فردا، و آخرش آن‌هایی که پیش از امروز بوده‌اند و نتیجه‌شان ثبت نشده. */
    fun otherGroups(items: List<OverviewEntryItem>, now: Long): List<Pair<String, List<OverviewEntryItem>>> {
        val open = items.filter { !it.entry.isDeleted && !it.entry.isDone && isMeeting(it.entry) }.sortedBy { it.entry.dueAt }
        val later = open.filter { it.entry.dueAt!! >= FollowUps.startOfDay(now, NEAR_DAYS.size) }
        val past = open.filter { it.entry.dueAt!! < FollowUps.startOfDay(now, 0) }
        return listOf("روزهای بعد" to later, "گذشته، بدون نتیجه" to past).filter { it.second.isNotEmpty() }
    }

    /** «بعدی: امروز ساعت ۱۸:۰۰ با …» */
    fun nextLabel(items: List<OverviewEntryItem>, now: Long): String {
        val next = items.filter { !it.entry.isDeleted && !it.entry.isDone && isMeeting(it.entry) && it.entry.dueAt!! >= now }.minByOrNull { it.entry.dueAt!! }
            ?: return "جلسه‌ای پیش رو نیست"
        val at = next.entry.dueAt!!
        val day = NEAR_DAYS.indices.firstOrNull { at < FollowUps.startOfDay(now, it + 1) }?.let { NEAR_DAYS[it] } ?: dayLabel(at)
        return "بعدی: $day ساعت ${PersianDate.formatTime(at)}".let {
            val topic = if (next.entry.isLocked) "" else topic(next.entry)
            if (next.contactName.isNotBlank()) "$it با ${next.contactName}" else if (topic.isNotEmpty()) "$it · $topic" else it
        }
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

    /** ساعت پیشنهادی برای روزی که کاربر زده؛ برای امروز هرگز به فردا نمی‌رود. */
    fun timeOn(dayStart: Long, now: Long): Long {
        if (dayStart > now) return Calendar.getInstance().apply { timeInMillis = dayStart; set(Calendar.HOUR_OF_DAY, 10) }.timeInMillis
        val end = FollowUps.startOfDay(now, 1)
        return defaultTime(now).takeIf { it < end } ?: (end - 5 * 60_000L)
    }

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
