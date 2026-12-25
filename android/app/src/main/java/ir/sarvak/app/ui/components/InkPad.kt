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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import androidx.compose.ui.layout.onSizeChanged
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
import ir.sarvak.app.util.InkStroke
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

/** دست‌نوشته به پهنای یادداشت. */
@Composable
fun InkView(strokes: List<InkStroke>, modifier: Modifier = Modifier) {
    val colors = inkColors()
    val ratio = remember(strokes) { Ink.WIDTH.toFloat() / Ink.height(strokes).coerceIn(80, 12_000) }
    Canvas(modifier.fillMaxWidth().aspectRatio(ratio)) {
        strokes.forEach { drawStroke(it, size.width / Ink.WIDTH, colors) }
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
        val h = Ink.height(strokes)
        val scale = minOf(size.width / w, size.height / h)
        drawContext.transform.translate((size.width - (left + right) * scale) / 2f, ((size.height - h * scale) / 2f).coerceAtLeast(0f))
        strokes.forEach { drawStroke(it, scale, colors) }
    }
}

private enum class InkTool { PEN, MARKER, ERASER }

/**
 * کاغذ تمام‌صفحه برای نوشتن با قلم یا انگشت. بعد از هر خط [onChange] صدا می‌شود؛ پس چیزی با بیرون رفتن گم نمی‌شود.
 * از وقتی قلم دیده شد، دست روی صفحه خط نمی‌کشد و فقط کاغذ را جابه‌جا می‌کند.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun InkPad(initial: String, paper: Color, onChange: (String) -> Unit, onFull: () -> Unit, onClose: () -> Unit) {
    val extra = LocalSarvakColors.current
    val colors = inkColors()
    val strokes = remember { mutableStateListOf<InkStroke>().apply { addAll(Ink.decode(initial)) } }
    val undo = remember { mutableStateListOf<List<InkStroke>>() }
    val redo = remember { mutableStateListOf<List<InkStroke>>() }
    var live by remember { mutableStateOf<InkStroke?>(null) }
    var tool by remember { mutableStateOf(InkTool.PEN) }
    var penColor by remember { mutableIntStateOf(0) }
    var markerColor by remember { mutableIntStateOf(4) }
    var width by remember { mutableIntStateOf(1) }
    var penSeen by remember { mutableStateOf(false) }
    var pan by remember { mutableFloatStateOf(0f) }
    var paperWidth by remember { mutableIntStateOf(1) }
    var length by remember { mutableIntStateOf(initial.length) }
    val color = if (tool == InkTool.MARKER) markerColor else penColor

    fun commit(before: List<InkStroke>) {
        undo.add(before)
        if (undo.size > 60) undo.removeAt(0)
        redo.clear()
        Ink.encode(strokes).let { length = it.length; onChange(it) }
    }
    fun step(from: MutableList<List<InkStroke>>, to: MutableList<List<InkStroke>>) {
        val next = from.removeLastOrNull() ?: return
        to.add(strokes.toList())
        strokes.clear(); strokes.addAll(next)
        Ink.encode(strokes).let { length = it.length; onChange(it) }
    }

    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = 0.9f, stiffness = 420f)) }
    BackHandler { onClose() }
    val now by rememberUpdatedState(Triple(tool, color, width))
    val full by rememberUpdatedState(onFull)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = enter.value.coerceIn(0f, 1f) }.background(paper)) {
            Box(
                Modifier.fillMaxSize().statusBarsPadding().padding(top = 66.dp)
                    .onSizeChanged { paperWidth = it.width.coerceAtLeast(1) }
                    .semantics { contentDescription = "کاغذ دست‌نوشته" }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val unit = Ink.WIDTH / size.width.toFloat()
                            val pts = ArrayList<Int>()
                            var before: List<InkStroke>? = null
                            var track: PointerId? = null
                            var moving = false

                            fun begin(id: PointerId) {
                                if (length > Ink.MAX_CHARS && now.first != InkTool.ERASER) { full(); moving = true; return }
                                track = id
                                before = strokes.toList()
                            }
                            fun finish() {
                                live?.let { strokes.add(it) }
                                live = null
                                pts.clear()
                                before?.let { if (it.size != strokes.size) commit(it) }
                                before = null
                                track = null
                            }
                            fun put(at: Offset, pressure: Int) {
                                val x = (at.x * unit).roundToInt().coerceIn(0, Ink.WIDTH)
                                val y = ((at.y + pan) * unit).roundToInt()
                                if (now.first == InkTool.ERASER) {
                                    strokes.removeAll { it.touches(x.toFloat(), y.toFloat(), 20f) }
                                    return
                                }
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
                                    penSeen = true; moving = false; pts.clear(); live = null
                                    before?.let { strokes.clear(); strokes.addAll(it) }
                                    begin(pen.id)
                                } else if (pen == null && track != null && event.changes.count { it.pressed } > 1) {
                                    // دو انگشت یعنی جابه‌جایی کاغذ
                                    before?.let { if (strokes.size != it.size) { strokes.clear(); strokes.addAll(it) } }
                                    track = null; before = null; pts.clear(); live = null; moving = true
                                }
                                val change = event.changes.firstOrNull { it.id == track }
                                if (change != null) {
                                    val p = if (change.type == PointerType.Touch) Ink.EVEN else (change.pressure * 9).roundToInt().coerceIn(1, 9)
                                    if (change.pressed) {
                                        change.historical.forEach { put(it.position, p) }
                                        put(change.position, p)
                                    } else finish()
                                } else if (moving) {
                                    val held = event.changes.filter { it.pressed }
                                    if (held.isNotEmpty()) {
                                        val lowest = (strokes.maxOfOrNull { s -> s.y(s.count - 1) } ?: 0) / unit
                                        pan = (pan - held.map { it.positionChange().y }.average().toFloat()).coerceIn(0f, lowest + size.height)
                                    }
                                }
                                event.changes.forEach { it.consume() }
                                if (event.changes.none { it.pressed }) break
                            }
                            finish()
                        }
                    }
            ) {
                val scale = paperWidth / Ink.WIDTH.toFloat()
                Canvas(Modifier.fillMaxSize().graphicsLayer { translationY = -pan }) { strokes.forEach { drawStroke(it, scale, colors) } }
                Canvas(Modifier.fillMaxSize().graphicsLayer { translationY = -pan }) { live?.let { drawStroke(it, scale, colors) } }
                if (strokes.isEmpty() && live == null) Text(
                    "با قلم یا انگشت بنویسید و بکشید\nبرای جابه‌جایی کاغذ، دو انگشت", fontSize = 16.sp, lineHeight = 28.sp, color = extra.mutedText,
                    textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center).padding(bottom = 90.dp)
                )
            }

            Row(
                Modifier.fillMaxWidth().background(paper).statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                PadCircle(NotesGlyphs.Undo, "برگرداندن خط", undo.isNotEmpty()) { step(undo, redo) }
                PadCircle(NotesGlyphs.Redo, "دوباره", redo.isNotEmpty()) { step(redo, undo) }
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(45.dp).clip(CircleShape).background(extra.note).iosPressScale { onClose() }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Check, contentDescription = "تمام", tint = onAccent(), modifier = Modifier.size(24.dp))
                }
            }

            LiquidGlassSurface(
                shape = RoundedCornerShape(28.dp), elevation = 12.dp, alphaLight = 0.96f, alphaDark = 0.94f,
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp)
            ) {
                Row(Modifier.height(54.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    PadTool(NotesGlyphs.Pen, "قلم", tool == InkTool.PEN) { tool = InkTool.PEN }
                    PadTool(NotesGlyphs.Marker, "ماژیک", tool == InkTool.MARKER) { tool = InkTool.MARKER }
                    PadTool(NotesGlyphs.Eraser, "پاک‌کن", tool == InkTool.ERASER) { tool = InkTool.ERASER }
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).iosPressScale { width = (width + 1) % WIDTHS.size }
                            .semantics { contentDescription = "ضخامت: ${WIDTH_NAMES[width]}" },
                        contentAlignment = Alignment.Center
                    ) { Box(Modifier.width(20.dp).height((2 + width * 3).dp).background(MaterialTheme.colorScheme.onSurface, CircleShape)) }
                    Box(Modifier.padding(horizontal = 4.dp).width(0.75.dp).height(26.dp).background(extra.hairline))
                    colors.forEachIndexed { i, c ->
                        val on = i == color && tool != InkTool.ERASER
                        Box(
                            Modifier.size(31.dp).iosPressScale {
                                if (tool == InkTool.ERASER) tool = InkTool.PEN
                                if (tool == InkTool.MARKER) markerColor = i else penColor = i
                            }.semantics { contentDescription = INK_NAMES[i]; selected = on },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.size(29.dp).border(2.dp, if (on) extra.note else Color.Transparent, CircleShape), contentAlignment = Alignment.Center) {
                                Box(Modifier.size(20.dp).background(c, CircleShape))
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
private fun PadTool(icon: ImageVector, label: String, on: Boolean, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(if (on) extra.note.copy(alpha = 0.22f) else Color.Transparent)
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
