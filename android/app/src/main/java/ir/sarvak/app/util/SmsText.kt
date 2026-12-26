package ir.sarvak.app.util

import ir.sarvak.app.data.local.Preferences
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import org.json.JSONObject

/** هر نوع، دو لحن دارد. نوشته‌های داخل { } هنگام فرستادن پر می‌شوند. */
enum class SmsKind(val label: String, val tokens: List<String>, val formal: String, val friendly: String) {
    GIVEN(
        "اقدام سپرده", listOf("متن", "زمان", "مرحله‌ها", "نام"),
        "با سلام\nاقدامی با عنوان «{متن}» ثبت شده و به شما سپرده شده است.\nمراحل کار: {مرحله‌ها}\nزمان انجام: {زمان}\nاگر درباره‌ی زمان انجام یا مورد دیگری نظری دارید، لطفاً پاسخ دهید.",
        "سلام، وقتت بخیر\nکار «{متن}» را به تو سپردم.\nمراحلش: {مرحله‌ها}\nزمانش: {زمان}\nاگر زمانش برایت مناسب نیست یا نظری داری، خبرم کن."
    ),
    MINE(
        "اقدام خودم", listOf("متن", "زمان", "مرحله‌ها", "نام"),
        "با سلام\nاقدامی با عنوان «{متن}» ثبت شده و پیگیری آن با من است.\nزمان انجام: {زمان}\nاگر نکته‌ای در این باره دارید، لطفاً پاسخ دهید.",
        "سلام، وقتت بخیر\nکار «{متن}» را یادداشت کردم و خودم پیگیرش هستم.\nزمانش: {زمان}\nاگر نکته‌ای داری، خبرم کن."
    ),
    MEETING(
        "جلسه", listOf("متن", "زمان", "نام"),
        "با سلام\nجلسه‌ای با شما برای {زمان} ثبت شده است.\nموضوع: {متن}\nاگر این زمان برایتان مناسب نیست، لطفاً اطلاع دهید.",
        "سلام، وقتت بخیر\nبرای {زمان} با هم جلسه داریم.\nموضوع: {متن}\nاگر این زمان برایت مناسب نیست، خبرم کن."
    ),
    DEAL(
        "معامله", listOf("مبلغ", "نوع", "متن", "نام"),
        "با سلام\n{نوع} به مبلغ {مبلغ} ثبت شد.\nبابت: {متن}\nاگر مبلغ یا توضیح آن نیاز به اصلاح دارد، لطفاً پاسخ دهید.",
        "سلام، وقتت بخیر\n{نوع} به مبلغ {مبلغ} را ثبت کردم.\nبابت: {متن}\nاگر چیزی‌اش درست نیست، خبرم کن."
    ),
    GOAL(
        "هدف (OKR)", listOf("متن", "دوره", "نتیجه‌ها", "نام"),
        "با سلام\nهدفی با عنوان «{متن}» برای همکاری‌مان ثبت شده است.\nدوره: {دوره}\nنتیجه‌های مورد انتظار: {نتیجه‌ها}\nاگر درباره‌ی این هدف یا راه رسیدن به آن نظری دارید، لطفاً پاسخ دهید.",
        "سلام، وقتت بخیر\nیک هدف مشترک گذاشتم: «{متن}»\nدوره: {دوره}\nنتیجه‌هایی که می‌خواهیم: {نتیجه‌ها}\nنظرت چیست؟"
    ),
    FEEDBACK(
        "بازخورد", listOf("متن", "نام"),
        "با سلام\nبازخوردی برای شما ثبت کرده‌ام:\n«{متن}»\nاگر توضیح یا نظری دارید، خوشحال می‌شوم بشنوم.",
        "سلام، وقتت بخیر\nخواستم این را به خودت بگویم:\n«{متن}»\nاگر نظری داری، خوشحال می‌شوم بشنوم."
    );

    fun original(friendly: Boolean) = if (friendly) this.friendly else formal
}

/** متن پیامک هر مورد؛ به زبان گیرنده، نه به شکل یادداشت خود کاربر. */
object SmsText {
    /** نکته همان‌طور که نوشته شده می‌رود، پس نوعی ندارد. */
    fun kindOf(e: EntryEntity): SmsKind? = when {
        e.mediaType != null -> null
        Meeting.isMeeting(e) -> SmsKind.MEETING
        e.type == EntryType.ACTION -> if (ActionLanes.of(e) == ActionLane.GIVEN) SmsKind.GIVEN else SmsKind.MINE
        e.type == EntryType.DEAL -> SmsKind.DEAL
        e.type == EntryType.OKR -> SmsKind.GOAL
        e.type == EntryType.FEEDBACK -> SmsKind.FEEDBACK
        else -> null
    }

    fun template(prefs: Preferences, kind: SmsKind, friendly: Boolean): String =
        saved(prefs).optString(key(kind, friendly)).ifBlank { kind.original(friendly) }

    fun isChanged(prefs: Preferences, kind: SmsKind): Boolean = saved(prefs).let { it.has(key(kind, true)) || it.has(key(kind, false)) }

    /** متن خالی یا همان متن اول، یعنی برگشت به متن خود برنامه. */
    fun save(prefs: Preferences, kind: SmsKind, friendly: Boolean, text: String) {
        val all = saved(prefs)
        if (text.isBlank() || text.trim() == kind.original(friendly)) all.remove(key(kind, friendly)) else all.put(key(kind, friendly), text.trim())
        prefs.smsTexts = all.toString()
    }

    fun compose(template: String, entry: EntryEntity, who: ContactEntity): String = fill(template, values(entry, who))

    /** خطی که جایش چیزی نداریم (مثلاً زمان) کامل برداشته می‌شود. */
    fun fill(template: String, values: Map<String, String>): String =
        template.lines().filter { line -> values.none { (k, v) -> v.isBlank() && "{$k}" in line } }
            .joinToString("\n") { line -> TOKEN.replace(line) { values[it.groupValues[1]] ?: it.value } }.trim()

    /** پیامک فارسی تک‌بخشی ۷۰ حرف است و چندبخشی هر بخش ۶۷ حرف. */
    fun parts(text: String): Int = if (text.length <= 70) 1 else (text.length + 66) / 67

    private val TOKEN = Regex("\\{([^{}]+)\\}")
    private val KIND_MARK = Regex("^\\[[^\\]]*\\]\\s*")
    private fun key(kind: SmsKind, friendly: Boolean) = kind.name + if (friendly) ".friendly" else ".formal"
    private fun saved(prefs: Preferences) = runCatching { JSONObject(prefs.smsTexts) }.getOrDefault(JSONObject())

    private fun values(e: EntryEntity, who: ContactEntity): Map<String, String> {
        val kind = kindOf(e)
        val lines = e.content.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val okr = if (kind == SmsKind.GOAL) OkrCodec.decode(e.subtasksJson) else null
        val text = when (kind) {
            SmsKind.MEETING -> Meeting.topic(e)
            SmsKind.FEEDBACK -> e.content.trim().replace(KIND_MARK, "")
            SmsKind.DEAL -> dealText(lines)
            else -> lines.joinToString("، ")
        }
        return mapOf(
            "متن" to text.trim(),
            "نام" to who.name.trim(),
            // ساعت اقدام را برنامه خودش می‌گذارد، پس برای گیرنده فقط روزش معنا دارد
            "زمان" to e.dueAt?.let { if (kind == SmsKind.MEETING) "${Meeting.dayLabel(it)} ساعت ${PersianDate.formatTime(it)}" else Meeting.dayLabel(it) }.orEmpty(),
            "مرحله‌ها" to if (kind == SmsKind.GIVEN || kind == SmsKind.MINE) ActionSubtaskCodec.decode(e.subtasksJson).filterNot { it.done }.joinToString("، ") { it.text } else "",
            "مبلغ" to PersianDate.formatMoney(e.amount),
            "نوع" to when {
                kind != SmsKind.DEAL -> ""
                e.content.startsWith("پرداخت") -> "پرداخت من به شما"
                e.content.startsWith("دریافت") -> "دریافت من از شما"
                e.content.startsWith("فروش") -> "فروش من به شما"
                e.content.startsWith("خرید") -> "خرید من از شما"
                else -> "معامله‌ای"
            },
            "دوره" to okr?.period.orEmpty().trim(),
            "نتیجه‌ها" to okr?.keyResults.orEmpty().filter { it.title.isNotBlank() }.joinToString("، ") { it.title.trim() }
        )
    }

    /** نام نوع («پرداخت کردم / طلب») برای خود کاربر است و به گیرنده گفته نمی‌شود. */
    private fun dealText(lines: List<String>): String {
        val first = lines.firstOrNull().orEmpty()
        val rest = lines.drop(1).joinToString("، ")
        return if ("کردم" in first || "/" in first) rest else lines.joinToString("، ")
    }
}
