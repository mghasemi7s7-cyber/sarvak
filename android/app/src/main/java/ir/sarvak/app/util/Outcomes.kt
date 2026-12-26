package ir.sarvak.app.util

import ir.sarvak.app.data.model.EntryEntity

/** پیگیری همیشه با «انجام شد» تمام نمی‌شود. */
enum class OutcomeKind { DONE, AGAIN, OTHER_WAY, NO_RESULT }

/** [next] کار تازه‌ای است که در راه دیگر جای این یکی را می‌گیرد. */
data class Outcome(val kind: OutcomeKind, val at: Long? = null, val result: String = "", val next: String = "")

/** نتیجه و شمار پیگیری‌ها همراه خود اقدام همگام می‌شود، پس سرور تغییری لازم ندارد. */
object Outcomes {
    private const val NO_RESULT = "out:none"
    private const val MOVED = "out:moved"
    private const val ROUND = "try:"

    private fun tags(csv: String) = csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    fun isTag(tag: String): Boolean = tag.trim().let { it.startsWith("out:") || it.startsWith(ROUND) }

    /** بار چندم است که پیگیری می‌شود؛ بار اول ۱ است. */
    fun round(e: EntryEntity): Int = tags(e.tagsCsv).firstOrNull { it.startsWith(ROUND) }?.removePrefix(ROUND)?.toIntOrNull()?.coerceAtLeast(1) ?: 1

    fun nextRound(e: EntryEntity): String = (tags(e.tagsCsv).filterNot(::isTag) + "$ROUND${round(e) + 1}").joinToString(",")

    fun close(e: EntryEntity, kind: OutcomeKind): String =
        (tags(reopen(e.tagsCsv)) + when (kind) { OutcomeKind.NO_RESULT -> NO_RESULT; OutcomeKind.OTHER_WAY -> MOVED; else -> "" }).filter { it.isNotEmpty() }.joinToString(",")

    fun reopen(csv: String): String = tags(csv).filterNot { it == NO_RESULT || it == MOVED }.joinToString(",")

    /** بسته شده، ولی نه با انجام شدن. */
    fun isUnfinished(e: EntryEntity): Boolean = e.isDone && tags(e.tagsCsv).any { it == NO_RESULT || it == MOVED }

    /** «پیگیری ۲»، «بی‌نتیجه» یا «از راه دیگر»؛ برای کار ساده خالی است. */
    fun label(e: EntryEntity): String {
        val t = tags(e.tagsCsv)
        return listOfNotNull(
            round(e).takeIf { it > 1 }?.let { "پیگیری ${PersianDate.toPersianDigits(it.toString())}" },
            if (!e.isDone) null else if (NO_RESULT in t) "بی‌نتیجه" else if (MOVED in t) "از راه دیگر" else null
        ).joinToString(" · ")
    }
}
