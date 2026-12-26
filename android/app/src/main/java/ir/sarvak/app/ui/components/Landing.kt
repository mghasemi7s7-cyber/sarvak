package ir.sarvak.app.ui.components

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.sarvak.app.ui.theme.LocalSarvakColors

/**
 * «کارت آمد اینجا». چیزی که تازه ثبت شده از کارتش تا جای خودش در فهرست پرواز می‌کند؛
 * پیام کوتاه مثل iMessage از جعبه‌ی نوشتن بالا می‌پرد.
 */
object Landing {
    private const val FRESH_MS = 1_500L

    var uuid by mutableStateOf<String?>(null)
        private set
    var stamp by mutableLongStateOf(0L)
        private set
    var fromCard = false
        private set
    /** حبابی در راه است و جای اصلی تا رسیدنش خالی می‌ماند. */
    var ghost by mutableStateOf(false)
        internal set
    /** جای نشستن، در مختصات کل صفحه. */
    var rect by mutableStateOf<Rect?>(null)
        internal set
    /** پیشرفت پرواز کارت؛ منفی یعنی کارتی در راه نیست. */
    internal var flight by mutableFloatStateOf(-1f)
    /** نشانه‌ی پیامی که با پرواز نشسته و دیگر حرکت خودش را لازم ندارد. */
    internal var flown = -1L

    /** تیکی که همین حالا خورده و هنوز از فهرست نرفته است. */
    var ticked by mutableStateOf<String?>(null)

    fun send(id: String, card: Boolean = true) {
        rect = null
        fromCard = card
        uuid = id
        stamp = maxOf(SystemClock.uptimeMillis(), stamp + 1)
    }

    fun isFresh() = SystemClock.uptimeMillis() - stamp < FRESH_MS
}

fun Modifier.landing(id: String): Modifier = composed {
    val mine = Landing.uuid == id
    val bornFor = remember { if (mine && Landing.isFresh()) Landing.stamp else -1L }
    val stamp = if (mine) Landing.stamp else 0L
    val move = remember(stamp) { Animatable(if (stamp > 0 && Landing.isFresh()) 0f else 1f) }
    if (move.value >= 1f && !move.isRunning && !mine) return@composed Modifier
    val isNew = bornFor == stamp
    val card = remember(stamp) { Landing.fromCard }
    LaunchedEffect(stamp) {
        if (move.value < 1f) {
            if (isNew && card) move.animateTo(1f, tween(620))
            else move.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 300f))
        }
    }
    Modifier
        .onGloballyPositioned { if (Landing.uuid == id && Landing.isFresh()) Landing.rect = it.boundsInRoot() }
        .graphicsLayer {
            val p = move.value
            when {
                isNew && !card && Landing.ghost -> alpha = 0f
                isNew && !card && Landing.flown == stamp -> Unit
                !isNew -> { val s = 1f + 0.035f * kotlin.math.sin(p.coerceIn(0f, 1f) * Math.PI.toFloat()); scaleX = s; scaleY = s }
                card -> alpha = maxOf((Landing.flight - 0.62f) / 0.3f, (p - 0.75f) / 0.25f).coerceIn(0f, 1f)
                else -> {
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    translationY = (1f - p) * 44.dp.toPx()
                    scaleX = 0.84f + 0.16f * p; scaleY = scaleX
                    alpha = (p * 3f).coerceIn(0f, 1f)
                }
            }
        }
}

/** تیک اپل: دایره پر می‌شود، تیک کشیده می‌شود و یک حلقه از آن باز می‌شود. [closed] یعنی بسته شده ولی نه با نتیجه. */
@Composable
fun TickCircle(done: Boolean, size: Dp, modifier: Modifier = Modifier, closed: Boolean = false) {
    val extra = LocalSarvakColors.current
    val color = if (closed) extra.mutedText else extra.note
    val fill by animateFloatAsState(if (done) 1f else 0f, spring(dampingRatio = 0.55f, stiffness = 420f), label = "tickFill")
    val draw by animateFloatAsState(if (done) 1f else 0f, tween(if (done) 260 else 90, delayMillis = if (done) 90 else 0), label = "tickDraw")
    val ring = remember { Animatable(1f) }
    val before = remember { booleanArrayOf(done) }
    LaunchedEffect(done) {
        if (done && !before[0]) { ring.snapTo(0f); ring.animateTo(1f, tween(480)) }
        before[0] = done
    }
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f
        if (fill < 1f) drawCircle(Color(0xFFC2C2C6), r - 0.9.dp.toPx(), style = Stroke(1.6.dp.toPx()))
        if (fill > 0f) drawCircle(color, r * fill)
        if (ring.value < 1f) drawCircle(color.copy(alpha = 0.55f * (1f - ring.value)), r * (1f + 0.9f * ring.value), style = Stroke(2.dp.toPx()))
        if (draw > 0f) {
            val w = this.size.width
            val whole = Path().apply {
                if (closed) { moveTo(w * 0.31f, w * 0.5f); lineTo(w * 0.69f, w * 0.5f) }
                else { moveTo(w * 0.29f, w * 0.52f); lineTo(w * 0.44f, w * 0.67f); lineTo(w * 0.72f, w * 0.36f) }
            }
            val measure = PathMeasure().apply { setPath(whole, false) }
            val part = Path().also { measure.getSegment(0f, measure.length * draw, it, true) }
            drawPath(part, Color.White, style = Stroke(w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

/** تیکی که با دیده شدنش کشیده می‌شود؛ برای کارت‌های ستون که دایره ندارند. */
@Composable
fun TickCircleOnce(size: Dp, modifier: Modifier = Modifier) {
    var on by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { on = true }
    TickCircle(on, size, modifier)
}
