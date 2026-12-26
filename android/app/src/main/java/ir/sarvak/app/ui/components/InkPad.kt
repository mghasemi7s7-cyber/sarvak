package ir.sarvak.app.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.Ink
import ir.sarvak.app.util.InkBox
import ir.sarvak.app.util.InkKey
import ir.sarvak.app.util.InkPick
import ir.sarvak.app.util.InkSelect
import ir.sarvak.app.util.InkShift
import ir.sarvak.app.util.InkStroke
import ir.sarvak.app.util.RichBlock
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Constraints
import kotlin.math.hypot
import kotlin.math.roundToInt

/** رنگ اول همان رنگ متن است تا در حالت تیره هم خوانا بماند. */
@Composable
private fun inkColors(): List<Color> = listOf(
    MaterialTheme.colorScheme.onSurface, Color(0xFFFF3B30), Color(0xFF007AFF), Color(0xFF34C759), Color(0xFFFFB300)
)
private val INK_NAMES = listOf("رنگ متن", "قرمز", "آبی", "سبز", "زرد")
private val WIDTHS = listOf(5, 9, 17)
private val WIDTH_NAMES = listOf("نازک", "متوسط", "ضخیم")

private val BOX_PAD = 12.dp
private val HANDLE_REACH = 28.dp

private fun corners(b: InkBox, pad: Float) = listOf(
    Offset(b.left - pad, b.top - pad), Offset(b.right + pad, b.top - pad), Offset(b.left - pad, b.bottom + pad), Offset(b.right + pad, b.bottom + pad)
)

private fun DrawScope.drawStroke(s: InkStroke, scale: Float, colors: List<Color>) {
    val base = colors.getOrElse(s.color) { colors[0] }
    val color = if (s.marker) base.copy(alpha = 0.34f) else base
    fun at(i: Int) = Offset(s.x(i) * scale, s.y(i) * scale)
    fun wide(p: Int) = s.width * scale * if (s.marker) 1f else 0.4f + 0.12f * p
    if (s.count == 1) {
        drawCircle(color, wide(s.p(0)) / 2f, at(0))
        return
    }
    val even = s.marker || (1 until s.count).all { s.p(it) == s.p(0) }
    if (!even) {
        for (i in 1 until s.count) drawLine(color, at(i - 1), at(i), wide((s.p(i - 1) + s.p(i)) / 2), StrokeCap.Round)
        return
    }
    val path = Path().apply {
        moveTo(at(0).x, at(0).y)
        for (i in 1 until s.count) {
            val a = at(i - 1)
            val b = at(i)
            quadraticTo(a.x, a.y, (a.x + b.x) / 2f, (a.y + b.y) / 2f)
        }
        lineTo(at(s.count - 1).x, at(s.count - 1).y)
    }
    drawPath(path, color, style = Stroke(wide(s.p(0)), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** دست‌نوشته در جای خودش؛ خط‌ها می‌توانند از بلوک بیرون بزنند و روی متن بنشینند، بی‌آن‌که متن جابه‌جا شود. */
@Composable
fun InkView(block: RichBlock, modifier: Modifier = Modifier, hidden: Set<InkKey> = emptySet()) {
    val colors = inkColors()
    val strokes = remember(block.ink) { Ink.decode(block.ink) }
    val space = remember(block.ink, block.inkHeight) { Ink.space(block) }
    val top = remember(strokes) { Ink.top(strokes) }
    val tall = remember(strokes) { (Ink.bottom(strokes) - top).coerceAtLeast(1) }
    Layout(
        content = { Canvas(Modifier.graphicsLayer { }) { val k = size.width / Ink.WIDTH; translate(top = -top * k) { strokes.forEachIndexed { i, s -> if (hidden.isEmpty() || InkKey(block.id, i) !in hidden) drawStroke(s, k, colors) } } } },
        modifier = modifier.fillMaxWidth()
    ) { parts, limits ->
        val k = limits.maxWidth / Ink.WIDTH.toFloat()
        val ink = parts.first().measure(Constraints.fixed(limits.maxWidth, (tall * k).roundToInt().coerceIn(1, 100_000)))
        layout(limits.maxWidth, (space * k).roundToInt()) { ink.place(0, (top * k).roundToInt()) }
    }
}

/** تصویر کوچک دست‌نوشته برای فهرست‌ها؛ همه‌ی آن جا می‌شود. */
@Composable
fun InkThumb(strokes: List<InkStroke>, modifier: Modifier = Modifier) {
    val extra = LocalSarvakColors.current
    val colors = inkColors()
    Canvas(modifier.clip(RoundedCornerShape(10.dp)).background(extra.groupedBg).padding(5.dp).semantics { contentDescription = "دست‌نوشته" }) {
        val left = strokes.minOf { s -> (0 until s.count).minOf { s.x(it) } }
        val right = strokes.maxOf { s -> (0 until s.count).maxOf { s.x(it) } }
        val w = (right - left).coerceAtLeast(200)
        val top = Ink.top(strokes)
        val h = (Ink.bottom(strokes) - top).coerceAtLeast(60)
        val scale = minOf(size.width / w, size.height / h)
        drawContext.transform.translate((size.width - (left + right) * scale) / 2f, (size.height - h * scale) / 2f - top * scale)
        strokes.forEach { drawStroke(it, scale, colors) }
    }
}

private enum class InkTool { PEN, MARKER, ERASER, SELECT }
private enum class InkGrip { MOVE, SIZE, PINCH, LASSO, SCROLL }

/** کاری که [InkPad] با یادداشت زیرش دارد. همه‌ی اندازه‌ها در کاغذ ۱۰۰۰تایی یادداشت‌اند. */
interface InkPage {
    /** جای یادداشت زیر قلم: گوشه‌ی بالا-چپ متن و پهنایش، به پیکسل صفحه. */
    fun frame(pad: LayoutCoordinates): Pair<Offset, Float>?
    fun isFull(): Boolean
    fun scroll(by: Float)
    fun draw(stroke: InkStroke)
    fun eraseStart()
    fun erase(x: Int, y: Int)
    /** [keep] یعنی پاک‌شده‌ها بمانند؛ وگرنه برمی‌گردند. */
    fun eraseEnd(keep: Boolean)
    fun strokes(): List<InkPick>
    /** این خط‌ها زیر انگشت‌اند و همان‌جا کشیده می‌شوند؛ در خود یادداشت فقط دیده نمی‌شوند. */
    fun hide(keys: Set<InkKey>)
    /** جای تازه، رنگ تازه، یا null برای حذف. */
    fun place(changes: Map<InkKey, InkStroke?>)
}

/**
 * لایه‌ی شفاف قلم روی خود یادداشت: متن و خط‌های قبلی هنگام کشیدن دیده می‌شوند. هر خط همان لحظه در یادداشت ثبت می‌شود.
 * از وقتی قلم دیده شد، دست روی صفحه خط نمی‌کشد و فقط یادداشت را جابه‌جا می‌کند.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun InkPad(page: InkPage, canUndo: Boolean, canRedo: Boolean, onUndo: () -> Unit, onRedo: () -> Unit, onFull: () -> Unit, onClose: () -> Unit) {
    val extra = LocalSarvakColors.current
    val colors = inkColors()
    var live by remember { mutableStateOf<InkStroke?>(null) }
    var origin by remember { mutableStateOf(Offset.Zero to 1f) }
    var tool by remember { mutableStateOf(InkTool.PEN) }
    var penColor by remember { mutableIntStateOf(0) }
    var markerColor by remember { mutableIntStateOf(4) }
    var width by remember { mutableIntStateOf(1) }
    var penSeen by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val frameColor = Color(0xFF007AFF)
    val pad = remember { arrayOfNulls<LayoutCoordinates>(1) }
    var picks by remember { mutableStateOf<List<InkPick>>(emptyList()) }
    var shift by remember { mutableStateOf<InkShift?>(null) }
    var lasso by remember { mutableStateOf<List<Float>>(emptyList()) }
    val color = if (tool == InkTool.MARKER) markerColor else penColor

    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 420f)) }
    BackHandler { if (picks.isNotEmpty()) picks = emptyList() else onClose() }
    fun use(next: InkTool) { tool = next; picks = emptyList() }
    fun change(new: (InkStroke) -> InkStroke?) {
        page.place(picks.associate { it.key to new(it.stroke) })
        val keys = picks.map { it.key }.toSet()
        picks = if (picks.any { new(it.stroke) == null }) emptyList() else page.strokes().filter { it.key in keys }
    }
    val now by rememberUpdatedState(Triple(tool, color, width))
    val full by rememberUpdatedState(onFull)
    val sheet by rememberUpdatedState(page)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(Modifier.fillMaxSize()) {
            Canvas(
                Modifier.fillMaxSize().onGloballyPositioned { pad[0] = it }
                    .semantics { contentDescription = "کاغذ دست‌نوشته" }
                    .pointerInput(tool == InkTool.SELECT) {
                        if (now.first == InkTool.SELECT) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val frame = pad[0]?.let { sheet.frame(it) }
                                down.consume()
                                if (frame == null) return@awaitEachGesture
                                origin = frame.first to frame.second / Ink.WIDTH
                                val (from, unit) = origin
                                fun paper(at: Offset) = Offset((at.x - from.x) / unit, (at.y - from.y) / unit)
                                val all = sheet.strokes()
                                val start = paper(down.position)
                                val pad = BOX_PAD.toPx() / unit
                                val reach = HANDLE_REACH.toPx() / unit

                                val old = InkSelect.boxOf(picks)
                                val corner = old?.let { b -> corners(b, pad).minByOrNull { (it - start).getDistance() } }
                                val held = corner != null && (corner - start).getDistance() < minOf(reach, (Offset(old.centerX, old.centerY) - start).getDistance())
                                var grip = when {
                                    held -> InkGrip.SIZE
                                    old != null && start.x in old.left - pad..old.right + pad && start.y in old.top - pad..old.bottom + pad -> InkGrip.MOVE
                                    else -> InkSelect.at(all, start.x, start.y)?.let { picks = listOf(it); haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); InkGrip.MOVE } ?: InkGrip.LASSO
                                }
                                val anchor = if (held) Offset(old!!.centerX * 2 - corner!!.x, old.centerY * 2 - corner.y) else Offset.Zero
                                val loop = arrayListOf(start.x, start.y)
                                var moved = false
                                var last = start
                                var apart = 0f
                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val fingers = event.changes.filter { it.pressed }
                                        event.changes.forEach { it.consume() }
                                        if (fingers.isEmpty()) break
                                        val box = InkSelect.boxOf(picks)
                                        if (fingers.size > 1 && grip != InkGrip.PINCH && grip != InkGrip.SCROLL) {
                                            // برای شکل کوچک، هر دو انگشت معمولاً بیرون کادر می‌نشینند
                                            grip = if (box != null && (grip != InkGrip.LASSO || !moved)) InkGrip.PINCH else InkGrip.SCROLL
                                            lasso = emptyList(); moved = moved || grip == InkGrip.SCROLL; apart = 0f
                                        }
                                        if (grip == InkGrip.SCROLL) { sheet.scroll(-fingers.map { it.positionChange().y }.average().toFloat()); continue }
                                        if (grip == InkGrip.PINCH) {
                                            // یک انگشت که برداشته شد، بقیه‌ی حرکت با انگشت دیگر ادامه پیدا می‌کند
                                            val mid = paper(Offset(fingers.map { it.position.x }.average().toFloat(), fingers.map { it.position.y }.average().toFloat()))
                                            val wide = if (fingers.size > 1) (fingers[0].position - fingers[1].position).getDistance() / unit else 0f
                                            val steady = apart > 0f && wide > 0f || apart < 0f && wide == 0f
                                            if (steady && box != null) {
                                                moved = true
                                                val by = if (wide > 0f) wide / apart else 1f
                                                shift = (shift ?: InkShift()).then(by, last.x, last.y, mid.x - last.x, mid.y - last.y).within(box)
                                                sheet.hide(picks.map { it.key }.toSet())
                                            }
                                            last = mid; apart = if (wide > 0f) wide else -1f
                                            continue
                                        }
                                        val at = paper((fingers.firstOrNull { it.id == down.id } ?: fingers[0]).position)
                                        if (!moved && (at - start).getDistance() * unit < viewConfiguration.touchSlop) continue
                                        if (!moved && grip != InkGrip.LASSO) sheet.hide(picks.map { it.key }.toSet())
                                        moved = true
                                        when (grip) {
                                            InkGrip.LASSO -> { loop.add(at.x); loop.add(at.y); lasso = loop.toList() }
                                            InkGrip.SIZE -> if (box != null) {
                                                val by = ((at - anchor).getDistance() / (start - anchor).getDistance().coerceAtLeast(1f)).coerceAtLeast(0.02f)
                                                shift = InkShift().then(by, anchor.x, anchor.y, 0f, 0f).within(box)
                                            }
                                            else -> if (box != null) shift = InkShift(1f, at.x - start.x, at.y - start.y).within(box)
                                        }
                                        last = at
                                    }
                                    val done = shift
                                    if (grip == InkGrip.LASSO) {
                                        picks = if (moved) InkSelect.within(all, loop) else emptyList()
                                        if (picks.isNotEmpty()) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    } else if (done != null) {
                                        val keys = picks.map { it.key }.toSet()
                                        sheet.place(picks.associate { it.key to done.apply(it.stroke) })
                                        picks = sheet.strokes().filter { it.key in keys }
                                    } else if (!moved && grip == InkGrip.MOVE) {
                                        // شکل کوچکی که داخل یک شکل بزرگ انتخاب‌شده است
                                        InkSelect.at(all, start.x, start.y)?.let { hit -> if (picks.none { it.key == hit.key }) picks = listOf(hit) }
                                    }
                                } finally {
                                    shift = null; lasso = emptyList(); sheet.hide(emptySet())
                                }
                            }
                        } else awaitEachGesture {
                            val pts = ArrayList<Int>()
                            var track: PointerId? = null
                            var erasing = false
                            var moving = false

                            fun begin(id: PointerId) {
                                val frame = pad[0]?.let { sheet.frame(it) }
                                erasing = now.first == InkTool.ERASER
                                if (frame == null || (!erasing && sheet.isFull())) { if (frame != null) full(); erasing = false; moving = true; return }
                                origin = frame.first to frame.second / Ink.WIDTH
                                track = id
                                if (erasing) sheet.eraseStart()
                            }
                            fun drop(keep: Boolean) {
                                if (erasing) sheet.eraseEnd(keep) else if (keep) live?.let { sheet.draw(it) }
                                live = null; erasing = false; track = null
                                pts.clear()
                            }
                            fun put(at: Offset, pressure: Int) {
                                val (from, unit) = origin
                                val x = ((at.x - from.x) / unit).roundToInt().coerceIn(-90, Ink.WIDTH + 90)
                                val y = ((at.y - from.y) / unit).roundToInt()
                                if (erasing) { sheet.erase(x, y); return }
                                val n = pts.size
                                if (n > 0 && hypot((x - pts[n - 3]).toFloat(), (y - pts[n - 2]).toFloat()) < 3f) return
                                pts.add(x); pts.add(y); pts.add(pressure)
                                val marker = now.first == InkTool.MARKER
                                live = InkStroke(now.second, marker, WIDTHS[now.third] * if (marker) 4 else 1, pts.toIntArray())
                            }

                            val down = awaitFirstDown(requireUnconsumed = false)
                            val byPen = down.type == PointerType.Stylus || down.type == PointerType.Eraser
                            if (byPen) penSeen = true
                            if (byPen || !penSeen) begin(down.id) else moving = true
                            if (track == down.id) put(down.position, if (byPen) (down.pressure * 9).roundToInt().coerceIn(1, 9) else Ink.EVEN)
                            down.consume()

                            while (true) {
                                val event = awaitPointerEvent()
                                val pen = event.changes.firstOrNull { it.type == PointerType.Stylus || it.type == PointerType.Eraser }
                                if (pen != null && pen.pressed && track != pen.id) {
                                    // کف دست زودتر از قلم رسیده بود
                                    penSeen = true; moving = false
                                    drop(false)
                                    begin(pen.id)
                                } else if (pen == null && track != null && event.changes.count { it.pressed } > 1) {
                                    // دو انگشت یعنی جابه‌جایی یادداشت
                                    drop(false)
                                    moving = true
                                }
                                val change = event.changes.firstOrNull { it.id == track }
                                if (change != null) {
                                    val p = if (change.type == PointerType.Touch) Ink.EVEN else (change.pressure * 9).roundToInt().coerceIn(1, 9)
                                    if (change.pressed) {
                                        change.historical.forEach { put(it.position, p) }
                                        put(change.position, p)
                                    } else drop(true)
                                } else if (moving) {
                                    val held = event.changes.filter { it.pressed }
                                    if (held.isNotEmpty()) sheet.scroll(-held.map { it.positionChange().y }.average().toFloat())
                                }
                                event.changes.forEach { it.consume() }
                                if (event.changes.none { it.pressed }) break
                            }
                            if (track != null) drop(true)
                        }
                    }
            ) {
                val unit = origin.second
                translate(origin.first.x, origin.first.y) {
                    live?.let { drawStroke(it, unit, colors) }
                    val box = InkSelect.boxOf(picks)
                    if (box != null) {
                        val move = shift ?: InkShift()
                        if (shift != null) withTransform({ translate(move.x * unit, move.y * unit); scale(move.scale, move.scale, Offset.Zero) }) { picks.forEach { drawStroke(it.stroke, unit, colors) } }
                        val gap = BOX_PAD.toPx()
                        val drawn = InkBox(box.left * move.scale + move.x, box.top * move.scale + move.y, box.right * move.scale + move.x, box.bottom * move.scale + move.y)
                        drawRoundRect(
                            frameColor, Offset(drawn.left * unit - gap, drawn.top * unit - gap), Size(drawn.width * unit + 2 * gap, drawn.height * unit + 2 * gap), CornerRadius(6.dp.toPx()),
                            style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())))
                        )
                        corners(drawn, gap / unit).forEach { c -> drawCircle(frameColor, 7.dp.toPx(), c * unit); drawCircle(Color.White, 5.dp.toPx(), c * unit) }
                    }
                    if (lasso.size > 3) drawPath(
                        Path().apply { moveTo(lasso[0] * unit, lasso[1] * unit); for (i in 2 until lasso.size step 2) lineTo(lasso[i] * unit, lasso[i + 1] * unit) }, frameColor,
                        style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 6.dp.toPx())))
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth().graphicsLayer { alpha = enter.value.coerceIn(0f, 1f) }.statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                PadCircle(NotesGlyphs.Undo, "برگرداندن خط", canUndo) { picks = emptyList(); onUndo() }
                PadCircle(NotesGlyphs.Redo, "دوباره", canRedo) { picks = emptyList(); onRedo() }
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(45.dp).clip(CircleShape).background(extra.note).iosPressScale { onClose() }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Check, contentDescription = "تمام", tint = onAccent(), modifier = Modifier.size(24.dp))
                }
            }

            if (tool == InkTool.SELECT && picks.isEmpty() && lasso.isEmpty()) Text(
                "روی شکل بزنید یا دورش خط بکشید", fontSize = 14.sp, lineHeight = 22.sp, color = extra.mutedText,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 76.dp)
            )

            // همه‌ی ابزارها در گوشی باریک هم در یک ردیف جا می‌شوند
            val fit = ((LocalConfiguration.current.screenWidthDp - 44) / 341f).coerceAtMost(1f)
            LiquidGlassSurface(
                shape = RoundedCornerShape(28.dp), elevation = 12.dp, alphaLight = 0.96f, alphaDark = 0.94f,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp).graphicsLayer { alpha = enter.value.coerceIn(0f, 1f); translationY = (1f - enter.value) * 60.dp.toPx() }
            ) {
                Row(Modifier.height(54.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    PadTool(NotesGlyphs.Pen, "قلم", tool == InkTool.PEN, fit) { use(InkTool.PEN) }
                    PadTool(NotesGlyphs.Marker, "ماژیک", tool == InkTool.MARKER, fit) { use(InkTool.MARKER) }
                    PadTool(NotesGlyphs.Eraser, "پاک‌کن", tool == InkTool.ERASER, fit) { use(InkTool.ERASER) }
                    PadTool(NotesGlyphs.Lasso, "انتخاب", tool == InkTool.SELECT, fit) { use(InkTool.SELECT) }
                    if (picks.isNotEmpty()) Box(Modifier.size(34.dp * fit).clip(CircleShape).iosPressScale { change { null } }, contentAlignment = Alignment.Center) {
                        Icon(NotesGlyphs.Trash, contentDescription = "حذف انتخاب", tint = extra.red, modifier = Modifier.size(22.dp))
                    } else Box(
                        Modifier.size(34.dp * fit).clip(CircleShape).iosPressScale { width = (width + 1) % WIDTHS.size }
                            .semantics { contentDescription = "ضخامت: ${WIDTH_NAMES[width]}" },
                        contentAlignment = Alignment.Center
                    ) { Box(Modifier.width(20.dp).height((2 + width * 3).dp).background(MaterialTheme.colorScheme.onSurface, CircleShape)) }
                    Box(Modifier.padding(horizontal = 4.dp).width(0.75.dp).height(26.dp).background(extra.hairline))
                    colors.forEachIndexed { i, c ->
                        val on = if (tool == InkTool.SELECT) picks.isNotEmpty() && picks.all { it.stroke.color == i } else i == color && tool != InkTool.ERASER
                        Box(
                            Modifier.size(31.dp * fit).iosPressScale {
                                if (picks.isNotEmpty()) { change { s -> InkStroke(i, s.marker, s.width, s.points) }; return@iosPressScale }
                                if (tool == InkTool.ERASER || tool == InkTool.SELECT) use(InkTool.PEN)
                                if (tool == InkTool.MARKER) markerColor = i else penColor = i
                            }.semantics { contentDescription = INK_NAMES[i]; selected = on },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.size(29.dp * fit).border(2.dp, if (on) extra.note else Color.Transparent, CircleShape), contentAlignment = Alignment.Center) {
                                Box(Modifier.size(20.dp * fit).background(c, CircleShape))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PadCircle(icon: ImageVector, label: String, on: Boolean, onClick: () -> Unit) {
    LiquidGlassSurface(shape = CircleShape, elevation = 5.dp, modifier = Modifier.size(45.dp).iosPressScale { if (on) onClick() }) {
        Icon(
            icon, contentDescription = label, modifier = Modifier.align(Alignment.Center).size(22.dp),
            tint = if (on) MaterialTheme.colorScheme.onSurface else LocalSarvakColors.current.mutedText.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun PadTool(icon: ImageVector, label: String, on: Boolean, fit: Float, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Box(
        Modifier.size(38.dp * fit).clip(CircleShape).background(if (on) extra.note.copy(alpha = 0.22f) else Color.Transparent)
            .iosPressScale(onClick = onClick).semantics { selected = on },
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = label, tint = if (on) MaterialTheme.colorScheme.onSurface else extra.mutedText, modifier = Modifier.size(23.dp)) }
}

/** پرده‌ی روی گفتگوی فردی که قفل است، بعد از چند دقیقه دور بودن از برنامه. */
@Composable
fun LockedCover(name: String, onUnlock: () -> Unit, onBack: () -> Unit) {
    val extra = LocalSarvakColors.current
    BackHandler { onBack() }
    Box(Modifier.fillMaxSize().background(extra.groupedBg).pointerInput(Unit) { awaitEachGesture { awaitFirstDown().consume() } }) {
        NotesBackButton(onBack, Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp))
        androidx.compose.foundation.layout.Column(
            Modifier.align(Alignment.Center).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(NotesGlyphs.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(40.dp))
            Text("گفتگو با $name قفل است", fontSize = 18.sp, lineHeight = 28.sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Box(Modifier.clip(CircleShape).background(extra.note).iosPressScale(onClick = onUnlock).padding(horizontal = 26.dp, vertical = 11.dp)) {
                Text("باز کردن", fontSize = 16.sp, color = onAccent())
            }
        }
    }
}
