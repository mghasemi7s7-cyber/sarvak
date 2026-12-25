package ir.sarvak.app.util

/** چیزی که از پیامک بانک برداشته می‌شود؛ خود متن و شماره‌ی کامل حساب هیچ‌جا نگه داشته نمی‌شوند. */
data class BankMove(val toman: Long, val isIn: Boolean, val bank: String, val tail: String)

/**
 * پیامک واریز و برداشت را می‌شناسد. هر جا مطمئن نباشد null می‌دهد؛
 * ثبت نکردن بهتر از ثبت عدد غلط است.
 */
object BankSms {
    private val SECRET = Regex("رمز|کد تایید|کد ورود|کد فعال|کد یکبار|کد احراز")
    private val LOGIN = Regex("ورود به|خوش آمدید|وارد .*شدید")
    private val BALANCE = Regex("^(مانده|موجودی)")
    private val NOISE = listOf(
        Regex("\\d{1,4}[/.]\\d{1,2}[/.]\\d{1,4}"), Regex("\\d{1,2}/\\d{1,2}"), Regex("\\d{1,2}:\\d{2}(:\\d{2})?"),
        Regex("(حساب|کارت|سپرده)(\\s*شماره)?\\s*[:.]?\\s*[\\d*xX.]{4,}"), Regex("IR[\\d*]+", RegexOption.IGNORE_CASE)
    )
    private val AMOUNT = Regex("([+\\-]?)\\s*(\\d{1,3}(?:,\\d{3})+|\\d{4,})\\s*([+\\-]?)")
    private val WORD_OUT = Regex("برداشت|خرید|پرداخت|کسر|از حساب|انتقال|کارمزد|قبض")
    private val WORD_IN = Regex("واریز|نشست|به حساب")
    private val DONE = Regex("از حساب|به حساب|واریز|برداشت")
    private val MOBILE = Regex("^(\\+98|0098|98|0)?9\\d{9}$")
    private val ACCOUNT = Regex("(?:حساب|سپرده)(?:\\s*شماره)?\\s*[:.]?\\s*([\\d*.]{4,})")
    private val BANKS = listOf(
        "رفاه" to "refah", "پارسیان" to "parsian", "بلو" to "blu", "ملت" to "mellat", "ملی" to "melli", "صادرات" to "saderat",
        "تجارت" to "tejarat", "سپه" to "sepah", "سامان" to "saman", "پاسارگاد" to "pasargad", "کشاورزی" to "keshavarzi", "مسکن" to "maskan",
        "رسالت" to "resalat", "اقتصاد نوین" to "novin", "آینده" to "ayandeh", "سینا" to "sina", "کارآفرین" to "karafarin", "گردشگری" to "gardeshgari"
    )

    fun clean(text: String): String = PersianDate.toLatinDigits(text)
        .replace(Regex("[\\u200B-\\u200F\\u202A-\\u202E\\u2066-\\u2069\\uFEFF]"), "")
        .replace('ي', 'ی').replace('ك', 'ک').replace('٬', ',').replace('،', ',').replace('−', '-').replace('–', '-')

    /** «+98…»، «0098…» و «0…» یک شماره‌اند؛ نام‌ها هم با حروف بزرگ و کوچک فرقی نمی‌کنند. */
    fun sameSender(a: String, b: String): Boolean = senderKey(a).let { it.isNotEmpty() && it == senderKey(b) }

    private fun senderKey(value: String): String {
        val s = clean(value).lowercase().filter { !it.isWhitespace() && it != '-' }
        val digits = s.trimStart('+')
        if (digits.isEmpty() || !digits.all { it.isDigit() }) return s
        val abroad = s.startsWith("+") || digits.startsWith("00") || digits.length > 10
        return digits.trimStart('0').let { if (abroad) it.removePrefix("98") else it }
    }

    /** از بانک آمده ولی مبلغش خوانده نشد: آیا باید یادآوری شود؟ رمز و ورود به برنامه تراکنش نیستند. */
    fun worthAsking(body: String): Boolean = clean(body).let { !SECRET.containsMatchIn(it) && !LOGIN.containsMatchIn(it) }

    fun looksIn(body: String): Boolean = sideOf(clean(body), "") == true

    /** [trusted] یعنی کاربر خودش این سرشماره را به‌عنوان بانک ثبت کرده است. */
    fun parse(sender: String, body: String, trusted: Boolean = false): BankMove? {
        val text = clean(body)
        // پیامک رمز پویا هم «خرید» و مبلغ دارد ولی هنوز پولی جابه‌جا نشده
        if (SECRET.containsMatchIn(text)) return null
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val bank = bankOf(sender, lines)
        // پیامکی که کسی از شماره‌ی شخصی فرستاده، مگر خودش را بانک معرفی کند
        if (!trusted && bank.isEmpty() && MOBILE.matches(sender.replace(" ", ""))) return null
        val hasBalance = lines.any { BALANCE.containsMatchIn(it) }
        if (!hasBalance && ((bank.isEmpty() && !trusted) || !DONE.containsMatchIn(text))) return null

        for (line in lines) {
            if (BALANCE.containsMatchIn(line)) continue
            val bare = NOISE.fold(line.substringBefore("مانده").substringBefore("موجودی")) { s, r -> s.replace(r, " ") }
            val m = AMOUNT.find(bare) ?: continue
            val sign = m.groupValues[1].ifEmpty { m.groupValues[3] }
            val side = sideOf(line, sign)
            val told = "مبلغ" in line || "ریال" in line || "تومان" in line
            // عدد بلند بی‌علامت و بی‌کلمه، شماره‌ی حساب یا پیگیری است
            val isIn = side ?: (if (told) sideOf(text, "") else null) ?: continue
            val value = m.groupValues[2].replace(",", "").toLongOrNull() ?: continue
            val toman = if ("تومان" in text && "ریال" !in text) value else value / 10
            if (toman <= 0L) return null
            return BankMove(toman, isIn, bank, tailOf(lines))
        }
        return null
    }

    private fun sideOf(text: String, sign: String): Boolean? = when {
        sign == "-" -> false
        sign == "+" -> true
        "واریز" in text && "برداشت" !in text -> true
        WORD_OUT.containsMatchIn(text) -> false
        WORD_IN.containsMatchIn(text) -> true
        else -> null
    }

    private fun bankOf(sender: String, lines: List<String>): String {
        val from = clean(sender).lowercase()
        BANKS.firstOrNull { (fa, en) -> en in from || fa in from }?.let { return it.first }
        val head = lines.firstOrNull().orEmpty()
        return BANKS.firstOrNull { (fa, _) -> head == fa || lines.any { "بانک $fa" in it } }?.first.orEmpty()
    }

    /** فقط چهار رقم آخر، برای جدا کردن حساب‌ها از هم. */
    private fun tailOf(lines: List<String>): String {
        val number = lines.firstNotNullOfOrNull { ACCOUNT.find(it)?.groupValues?.get(1) } ?: lines.firstOrNull { it.matches(Regex("\\d{8,}")) } ?: return ""
        return number.filter { it.isDigit() }.takeLast(4)
    }
}
