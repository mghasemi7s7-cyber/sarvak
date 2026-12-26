package ir.sarvak.app.util

import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OverviewEntryItem

/** ستون‌های صفحه‌ی اقدامات. [tag] همراه خود اقدام همگام می‌شود، پس سرور تغییری لازم ندارد. */
enum class ActionLane(val label: String, val hint: String, val tag: String) {
    QUICK("زیر ۵ دقیقه", "زود تمام می‌شود", "lane:quick"),
    MINE("کار خودم", "وقت می‌خواهد", ""),
    GIVEN("سپرده", "به دیگران", "lane:given")
}

object ActionLanes {
    private const val PREFIX = "lane:"

    private fun isLaneTag(tag: String): Boolean = tag.trim().startsWith(PREFIX)

    /** نشانه‌های خود برنامه که نباید میان برچسب‌های کاربر دیده شوند. */
    fun isOwnTag(tag: String): Boolean = isLaneTag(tag) || Outcomes.isTag(tag)
    private fun tags(csv: String) = csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    /** اقدام‌های قدیمی ستون ندارند و در «کار خودم» می‌نشینند. */
    fun of(e: EntryEntity): ActionLane = tags(e.tagsCsv).let { t -> ActionLane.entries.firstOrNull { it.tag.isNotEmpty() && it.tag in t } } ?: ActionLane.MINE

    fun put(csv: String, lane: ActionLane): String = (tags(csv).filterNot(::isLaneTag) + lane.tag).filter { it.isNotEmpty() }.joinToString(",")

    /** «سپرده به …» وقتی فردش معلوم است. */
    fun title(lane: ActionLane, who: String?): String = if (lane == ActionLane.GIVEN && !who.isNullOrBlank()) "سپرده به $who" else lane.label

    /** برچسب‌های تازه‌ی متن، با ستونی که پیش‌تر انتخاب شده بود. */
    fun keep(old: String?, new: String): String = (tags(new) + tags(old.orEmpty()).filter(::isOwnTag)).distinct().joinToString(",")

    /** عقب‌افتاده‌ها بالا، بعد به ترتیب موعد. */
    fun columns(items: List<OverviewEntryItem>, now: Long): Map<ActionLane, List<OverviewEntryItem>> {
        val open = FollowUps.open(items, FollowFilter.ACTION, now).values.flatten()
        return ActionLane.entries.associateWith { lane -> open.filter { of(it.entry) == lane } }
    }

    /** نوشته‌ی مفصل، قفل‌شده یا پیوست‌دار در برگه‌ی ساده باز نمی‌شود تا چیزی از آن کم نشود. */
    fun isSimple(e: EntryEntity): Boolean =
        e.type == EntryType.ACTION && !e.isLocked && e.title.isBlank() && e.richJson.isNullOrBlank() && e.mediaType == null
}
