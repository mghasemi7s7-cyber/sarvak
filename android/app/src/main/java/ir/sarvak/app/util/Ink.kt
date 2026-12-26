package ir.sarvak.app.util

import kotlin.math.hypot

/** یک خط قلم؛ نقطه‌ها سه‌تایی‌اند: x و y در کاغذی به پهنای ۱۰۰۰، و فشار ۰ تا ۹. */
class InkStroke(val color: Int, val marker: Boolean, val width: Int, val points: IntArray) {
    val count get() = points.size / 3
    fun x(i: Int) = points[i * 3]
    fun y(i: Int) = points[i * 3 + 1]
    fun p(i: Int) = points[i * 3 + 2]

    fun touches(px: Float, py: Float, reach: Float): Boolean {
        val r = reach + width / 2f
        if (count == 1) return hypot(px - x(0), py - y(0)) <= r
        for (i in 1 until count) {
            val ax = x(i - 1).toFloat(); val ay = y(i - 1).toFloat()
            val dx = x(i) - ax; val dy = y(i) - ay
            val len = dx * dx + dy * dy
            val t = if (len == 0f) 0f else (((px - ax) * dx + (py - ay) * dy) / len).coerceIn(0f, 1f)
            if (hypot(px - ax - t * dx, py - ay - t * dy) <= r) return true
        }
        return false
    }
}

/** خط‌ها به‌شکل متن کوتاه در خود یادداشت می‌مانند؛ پس همگام می‌شوند، در حالت تیره خوانا هستند و دوباره می‌شود ادامه‌شان داد. */
object Ink {
    const val WIDTH = 1000
    const val EVEN = 5
    const val MARGIN = 30

    /** یک ردیف دیتابیس اندروید بیش از ۲ مگابایت خوانده نمی‌شود؛ خیلی پایین‌تر از آن می‌ایستیم. */
    const val MAX_CHARS = 450_000

    /** کشیدن هر خط تازه نباید خط‌های قبلی را دوباره بخواند. */
    private val cache = object : LinkedHashMap<String, List<InkStroke>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<InkStroke>>) = size > 24
    }

    /** جای خط‌ها همان‌طور که هست می‌ماند، حتی بالاتر از صفر. */
    fun encode(strokes: List<InkStroke>): String {
        val text = strokes.joinToString(";") { s ->
            buildString {
                append(s.color).append(' ').append(if (s.marker) 1 else 0).append(' ').append(s.width)
                var x = 0
                var y = 0
                for (i in 0 until s.count) {
                    append(' ').append(s.x(i) - x).append(' ').append(s.y(i) - y).append(' ').append(s.p(i))
                    x = s.x(i); y = s.y(i)
                }
            }
        }
        synchronized(cache) { cache[text] = strokes }
        return text
    }

    fun decode(text: String): List<InkStroke> = synchronized(cache) { cache[text] } ?: read(text).also { synchronized(cache) { cache[text] = it } }

    private fun read(text: String): List<InkStroke> = text.split(';').mapNotNull { part ->
        val n = part.trim().split(' ').mapNotNull { it.toIntOrNull() }
        val size = (n.size - 3) / 3
        if (size < 1) return@mapNotNull null
        var x = 0
        var y = 0
        val pts = IntArray(size * 3)
        for (i in 0 until size) {
            x += n[3 + i * 3]; y += n[4 + i * 3]
            pts[i * 3] = x; pts[i * 3 + 1] = y; pts[i * 3 + 2] = n[5 + i * 3].coerceIn(0, 9)
        }
        InkStroke(n[0], n[1] == 1, n[2].coerceIn(1, 80), pts)
    }

    fun top(strokes: List<InkStroke>): Int = strokes.minOfOrNull { s -> (0 until s.count).minOf { s.y(it) } - s.width / 2 } ?: 0
    fun bottom(strokes: List<InkStroke>): Int = strokes.maxOfOrNull { s -> (0 until s.count).maxOf { s.y(it) } + s.width / 2 } ?: 0
    fun height(strokes: List<InkStroke>): Int = bottom(strokes) + MARGIN

    fun moved(s: InkStroke, dy: Int): InkStroke = if (dy == 0) s else InkStroke(s.color, s.marker, s.width, IntArray(s.points.size) { if (it % 3 == 1) s.points[it] + dy else s.points[it] })

    /** جایی که این بلوک در صفحه می‌گیرد. */
    fun space(b: RichBlock): Int = if (b.inkHeight >= 0) b.inkHeight else height(decode(b.ink)).coerceIn(80, 12_000)

    /** اولین دست‌نوشته‌ی یک یادداشت، برای تصویر کوچک فهرست‌ها. */
    fun firstOf(richJson: String?): List<InkStroke> {
        if (richJson == null || !richJson.contains("\"ink\"")) return emptyList()
        return RichDocumentEngine.loadDocument("", "", richJson).blocks.filter { it.type == RichBlockType.DRAWING }
            .let { all -> all.firstOrNull { !it.isOverlay } ?: all.firstOrNull() }?.let { decode(it.ink) }.orEmpty()
    }
}
