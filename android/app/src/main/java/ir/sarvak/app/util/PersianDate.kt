package ir.sarvak.app.util

import java.util.Calendar
import java.util.Locale

data class JalaliDate(val year: Int, val month: Int, val day: Int)

object PersianDate {

    private val MONTH_NAMES = arrayOf(
        "",
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    private val PERSIAN_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(PERSIAN_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toLatinDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '۰'..'۹' -> sb.append((ch - '۰').toString())
                in '٠'..'٩' -> sb.append((ch - '٠').toString())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + 33 * (days / 12053)
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    fun fromMillis(millis: Long): JalaliDate {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        return gregorianToJalali(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatDate(millis: Long): String {
        val j = fromMillis(millis)
        val month = MONTH_NAMES.getOrElse(j.month) { "" }
        return toPersianDigits("${j.day} $month ${j.year}")
    }

    /** ظهر روز اول همان ماه شمسی؛ ظهر، تا تغییر ساعت رسمی روز را جابه‌جا نکند. */
    fun monthStart(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, 1 - fromMillis(millis).day)
    }.timeInMillis

    fun monthDays(start: Long): List<Long> {
        val month = fromMillis(start).month
        return (0..30).map { n -> Calendar.getInstance().apply { timeInMillis = start; add(Calendar.DAY_OF_YEAR, n) }.timeInMillis }
            .filter { fromMillis(it).month == month }
    }

    fun monthOrYearLabel(millis: Long): String {
        val d = fromMillis(millis)
        val now = fromMillis(System.currentTimeMillis())
        return if (d.year == now.year) MONTH_NAMES[d.month] else toPersianDigits(d.year.toString())
    }

    fun formatShortDate(millis: Long): String {
        val today = fromMillis(System.currentTimeMillis())
        val j = fromMillis(millis)
        if (j == today) return "امروز"
        val yesterday = fromMillis(System.currentTimeMillis() - 86_400_000L)
        if (j == yesterday) return "دیروز"
        val month = MONTH_NAMES.getOrElse(j.month) { "" }
        return if (j.year == today.year) {
            toPersianDigits("${j.day} $month")
        } else {
            toPersianDigits("${j.day} $month ${j.year}")
        }
    }

    private val WEEK_DAYS = listOf("یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه")

    /** «امروز · پنجشنبه ۴ دی ۱۴۰۵» */
    fun formatFullDay(millis: Long): String {
        val weekDay = WEEK_DAYS[Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.DAY_OF_WEEK) - 1]
        val near = formatShortDate(millis).takeIf { it == "امروز" || it == "دیروز" }
        return listOfNotNull(near, "$weekDay ${formatDate(millis)}").joinToString(" · ")
    }

    fun formatTime(millis: Long): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        val h = cal.get(Calendar.HOUR_OF_DAY)
        val m = cal.get(Calendar.MINUTE)
        return toPersianDigits(String.format(Locale.US, "%02d:%02d", h, m))
    }

    fun formatDateTime(millis: Long): String {
        return "${formatShortDate(millis)} · ${formatTime(millis)}"
    }

    fun formatMoney(amount: Long?): String {
        if (amount == null) return ""
        val formatted = String.format(Locale.US, "%,d", amount)
        return toPersianDigits(formatted) + " تومان"
    }
}
