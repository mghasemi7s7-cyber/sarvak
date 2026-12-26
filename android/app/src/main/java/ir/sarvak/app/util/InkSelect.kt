package ir.sarvak.app.util

import kotlin.math.hypot
import kotlin.math.roundToInt

/** نشانی یک خط در یادداشت. */
data class InkKey(val block: String, val index: Int)

/** یک خط با جای واقعی‌اش در صفحه‌ی یادداشت. */
class InkPick(val key: InkKey, val stroke: InkStroke)

data class InkBox(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top
    val centerX get() = (left + right) / 2f
    val centerY get() = (top + bottom) / 2f
}

/** جابه‌جایی و تغییر اندازه: هر نقطه می‌شود scale × نقطه + جابه‌جایی. */
data class InkShift(val scale: Float = 1f, val x: Float = 0f, val y: Float = 0f) {
    /** یک گام دیگر روی همین: [by] برابر، دور نقطه‌ی داده‌شده، و بعد حرکت. */
    fun then(by: Float, aroundX: Float, aroundY: Float, dx: Float, dy: Float) =
        InkShift(scale * by, by * x + (1 - by) * aroundX + dx, by * y + (1 - by) * aroundY + dy)

    /** نه گم می‌شود، نه از کاغذ بیرون می‌رود. */
    fun within(box: InkBox): InkShift {
        val most = minOf((Ink.WIDTH + 2 * EDGE) / box.width.coerceAtLeast(1f), MAX)
        val least = minOf(SMALLEST / maxOf(box.width, box.height, 1f), 1f)
        val s = scale.coerceIn(least, maxOf(most, least))
        val halfW = box.width * s / 2f
        val cx = (scale * box.centerX + x).coerceIn(halfW - EDGE, maxOf(Ink.WIDTH + EDGE - halfW, halfW - EDGE))
        val cy = (scale * box.centerY + y).coerceAtLeast(box.height * s / 2f)
        return InkShift(s, cx - s * box.centerX, cy - s * box.centerY)
    }

    fun apply(s: InkStroke) = InkStroke(s.color, s.marker, (s.width * scale).roundToInt().coerceIn(1, 80), IntArray(s.points.size) {
        when (it % 3) { 0 -> (s.points[it] * scale + x).roundToInt(); 1 -> (s.points[it] * scale + y).roundToInt(); else -> s.points[it] }
    })

    private companion object { const val EDGE = 40f; const val SMALLEST = 30f; const val MAX = 12f }
}

object InkSelect {
    fun all(blocks: List<RichBlock>, span: (RichBlock) -> IntRange?): List<InkPick> = blocks.flatMap { b ->
        val top = if (b.type == RichBlockType.DRAWING) span(b)?.first else null
        if (top == null) emptyList() else Ink.decode(b.ink).mapIndexed { i, s -> InkPick(InkKey(b.id, i), Ink.moved(s, top)) }
    }

    fun boxOf(picks: List<InkPick>): InkBox? {
        if (picks.isEmpty()) return null
        var l = Float.MAX_VALUE; var t = Float.MAX_VALUE; var r = -Float.MAX_VALUE; var b = -Float.MAX_VALUE
        picks.forEach { p ->
            val half = p.stroke.width / 2f
            for (i in 0 until p.stroke.count) {
                l = minOf(l, p.stroke.x(i) - half); r = maxOf(r, p.stroke.x(i) + half)
                t = minOf(t, p.stroke.y(i) - half); b = maxOf(b, p.stroke.y(i) + half)
            }
        }
        return InkBox(l, t, r, b)
    }

    /** خطی که زیر انگشت است؛ اگر نبود، کوچک‌ترین شکل بسته‌ای که انگشت داخلش خورده. */
    fun at(all: List<InkPick>, x: Float, y: Float): InkPick? =
        all.lastOrNull { it.stroke.touches(x, y, 12f) } ?: all.lastOrNull { it.stroke.touches(x, y, 34f) }
            ?: all.filter { isClosed(it.stroke) && inside(outline(it.stroke), x, y) }.minByOrNull { p -> boxOf(listOf(p))!!.let { it.width * it.height } }

    /** خط‌هایی که بیشترشان داخل حلقه‌ی [loop] (x و y پشت سر هم) است. */
    fun within(all: List<InkPick>, loop: List<Float>): List<InkPick> = all.filter { p ->
        val s = p.stroke
        (0 until s.count).count { inside(loop, s.x(it).toFloat(), s.y(it).toFloat()) } >= s.count * 0.6f
    }

    /** خط‌ها در همان بلوک و همان ردیف خود عوض می‌شوند؛ null یعنی حذف. متن و بقیه‌ی خط‌ها دست نمی‌خورند. */
    fun place(blocks: List<RichBlock>, changes: Map<InkKey, InkStroke?>, span: (RichBlock) -> IntRange?): List<RichBlock> {
        val touched = changes.keys.map { it.block }.toSet()
        val lastFilled = blocks.indexOfLast { it.id in touched || (if (it.type.isObject) !it.isOverlay else it.text.isNotBlank()) }
        val list = blocks.mapIndexedNotNull { at, b ->
            val top = if (b.id in touched && b.type == RichBlockType.DRAWING) span(b)?.first else null
            if (top == null) return@mapIndexedNotNull b
            val strokes = Ink.decode(b.ink).mapIndexedNotNull { i, s -> InkKey(b.id, i).let { k -> if (k in changes) changes[k]?.let { Ink.moved(it, -top) } else s } }
            if (strokes.isEmpty()) return@mapIndexedNotNull null
            // اگر زیرش چیزی نیست، صفحه تا پایین خط باز می‌شود؛ وگرنه متن‌های بعدی سر جایشان می‌مانند
            val space = Ink.space(b)
            b.copy(ink = Ink.encode(strokes), inkHeight = if (at >= lastFilled) maxOf(space, Ink.bottom(strokes) + Ink.MARGIN) else space)
        }
        return list.ifEmpty { listOf(RichBlock()) }
    }

    private fun outline(s: InkStroke): List<Float> = (0 until s.count).flatMap { listOf(s.x(it).toFloat(), s.y(it).toFloat()) }

    /** دایره‌ی دستی معمولاً کامل بسته نمی‌شود. */
    private fun isClosed(s: InkStroke): Boolean {
        if (s.count < 6) return false
        val box = boxOf(listOf(InkPick(InkKey("", 0), s)))!!
        return hypot((s.x(0) - s.x(s.count - 1)).toFloat(), (s.y(0) - s.y(s.count - 1)).toFloat()) < 0.45f * hypot(box.width, box.height)
    }

    private fun inside(loop: List<Float>, x: Float, y: Float): Boolean {
        val n = loop.size / 2
        var inIt = false
        var j = n - 1
        for (i in 0 until n) {
            val xi = loop[i * 2]; val yi = loop[i * 2 + 1]; val xj = loop[j * 2]; val yj = loop[j * 2 + 1]
            if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) inIt = !inIt
            j = i
        }
        return inIt
    }
}
