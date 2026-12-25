package ir.sarvak.app.util

import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OverviewEntryItem
import java.util.Calendar

enum class FollowSection(val label: String) { DUE("موعد رسیده"), UPCOMING("پیش‌رو"), NO_DATE("بدون موعد") }

enum class FollowFilter(val label: String) { ALL("همه پیگیری‌ها"), MEETING("جلسه‌ها"), ACTION("اقدامات"), MONEY("مالی"), OKR("OKR") }

/** منطق صفحه‌ی پیگیری‌ها: چه چیزی باید دنبال شود و در کدام دسته. */
object FollowUps {
    fun dueOf(e: EntryEntity): Long? = e.dueAt ?: e.reminderAt

    fun isFollowable(e: EntryEntity): Boolean = !e.isDeleted && when (e.type) {
        EntryType.ACTION, EntryType.OKR -> true
        EntryType.DEAL -> (e.amount ?: 0L) > 0L
        else -> dueOf(e) != null
    }

    fun matches(e: EntryEntity, filter: FollowFilter): Boolean = when (filter) {
        FollowFilter.ALL -> true
        FollowFilter.MEETING -> Meeting.isMeeting(e)
        FollowFilter.ACTION -> e.type != EntryType.DEAL && e.type != EntryType.OKR && !Meeting.isMeeting(e)
        FollowFilter.MONEY -> e.type == EntryType.DEAL
        FollowFilter.OKR -> e.type == EntryType.OKR
    }

    fun sectionOf(e: EntryEntity, now: Long): FollowSection {
        val due = dueOf(e) ?: return FollowSection.NO_DATE
        return if (due < startOfDay(now, 1)) FollowSection.DUE else FollowSection.UPCOMING
    }

    fun open(items: List<OverviewEntryItem>, filter: FollowFilter, now: Long): Map<FollowSection, List<OverviewEntryItem>> =
        items.filter { !it.entry.isDone && isFollowable(it.entry) && matches(it.entry, filter) }
            .sortedWith(compareBy({ dueOf(it.entry) ?: Long.MAX_VALUE }, { -it.entry.priority }, { -it.entry.createdAt }))
            .groupBy { sectionOf(it.entry, now) }
            .toSortedMap()

    /** عدد کنار هر پوشه: بازهایی که موعدشان امروز یا قبل از آن است. */
    fun dueCount(items: List<OverviewEntryItem>, filter: FollowFilter, now: Long): Int =
        items.count { !it.entry.isDone && isFollowable(it.entry) && matches(it.entry, filter) && sectionOf(it.entry, now) == FollowSection.DUE }

    fun done(items: List<OverviewEntryItem>): List<OverviewEntryItem> =
        items.filter { it.entry.isDone && isFollowable(it.entry) }.sortedByDescending { it.entry.updatedAt }

    /** تازه‌ترین اقدام‌ها، جلسه‌ها و OKRها، انجام‌شده یا نشده. */
    fun recent(items: List<OverviewEntryItem>): List<OverviewEntryItem> =
        items.filter { !it.entry.isDeleted && (it.entry.type == EntryType.ACTION || it.entry.type == EntryType.OKR) }
            .sortedByDescending { it.entry.updatedAt }.take(8)

    /** گزینه‌های «دوباره یادآوری کن». */
    fun snoozeOptions(now: Long): List<Pair<String, Long>> = buildList {
        val evening = at(now, 0, 18)
        if (evening > now + 30 * 60_000L) add("امروز عصر" to evening)
        add("فردا" to at(now, 1, 9))
        add("۳ روز دیگر" to at(now, 3, 9))
        add("هفته‌ی بعد" to at(now, 7, 9))
        add("ماه بعد" to at(now, 30, 9))
    }

    private fun startOfDay(now: Long, plusDays: Int): Long = at(now, plusDays, 0)

    private fun at(now: Long, plusDays: Int, hour: Int): Long = Calendar.getInstance().apply {
        timeInMillis = now
        add(Calendar.DAY_OF_YEAR, plusDays)
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
