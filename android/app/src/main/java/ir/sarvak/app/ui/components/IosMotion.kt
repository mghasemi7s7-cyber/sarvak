package ir.sarvak.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import ir.sarvak.app.ui.theme.LocalSarvakColors
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * منحنی و فنرهای استاندارد iOS Cupertino
 */
object IosMotion {
    val CupertinoEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
    val PushSpringFloat = spring<Float>(dampingRatio = 0.85f, stiffness = 360f)
    val PushSpringIntOffset = spring<IntOffset>(dampingRatio = 0.85f, stiffness = 360f)
    val PopoverSpring = spring<Float>(dampingRatio = 0.82f, stiffness = 460f)
    val ContextBounceSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 380f)
    val PillSlideSpring = spring<Float>(dampingRatio = 0.80f, stiffness = 420f)
}

/**
 * هایلایت تخت iOS (بدون موج دایره‌ای Material Ripple!)
 * هنگام لمس فوراً پس‌زمینه خاکستری نرم ظاهر و هنگام رهاکردن محو می‌شود.
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.iosPressClickable(
    enabled: Boolean = true,
    baseColor: Color = Color.Transparent,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier = composed {
    val extra = LocalSarvakColors.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val bg by animateColorAsState(
        targetValue = if (pressed) extra.pressHighlight else baseColor,
        animationSpec = tween(durationMillis = if (pressed) 55 else 210),
        label = "iosPressBg"
    )
    this
        .background(bg)
        .combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onLongClick = onLongClick?.let { cb ->
                {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    cb()
                }
            },
            onClick = onClick
        )
}

/**
 * مقیاس فنری ظریف هنگام لمس (scale: 0.94) بدون هیچ موج Material Ripple
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.iosPressScale(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier = composed {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = if (pressed) tween(75) else spring(dampingRatio = 0.68f, stiffness = 660f),
        label = "iosPressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onLongClick = onLongClick?.let { cb ->
                {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    cb()
                }
            },
            onClick = onClick
        )
}

/**
 * پوسته ناوبری iOS Cupertino با Parallax Push/Pop + ژست Swipe-Back تعاملی 1:1 از لبه صفحه
 */
@Composable
fun CupertinoParallaxOverlay(
    visible: Boolean,
    onDismissed: () -> Unit,
    modifier: Modifier = Modifier,
    edgeSwipeWidthDp: Float = 28f,
    launchOrigin: TransformOrigin? = null,
    onProgressChange: (Float) -> Unit = {},
    content: @Composable BoxScope.(requestClose: () -> Unit) -> Unit
) {
    val density = LocalDensity.current
    val edgeWidthPx = with(density) { edgeSwipeWidthDp.dp.toPx() }
    val scope = rememberCoroutineScope()

    var widthPx by remember { mutableFloatStateOf(1080f) }
    var keepMounted by remember { mutableStateOf(visible) }
    // 0f = باز (کاملاً روی صفحه)، 1f = کاملاً خارج از صفحه (سمت چپ در RTL یا راست در LTR)
    val slideProgress = remember { Animatable(if (visible) 0f else 1f) }

    var entering by remember { mutableStateOf(visible) }
    LaunchedEffect(visible) {
        entering = visible
        if (visible) {
            keepMounted = true
            slideProgress.animateTo(0f, IosMotion.PushSpringFloat)
            entering = false
        } else if (keepMounted) {
            slideProgress.animateTo(1f, IosMotion.PushSpringFloat)
            keepMounted = false
        }
    }

    LaunchedEffect(slideProgress.value) {
        onProgressChange(1f - slideProgress.value)
    }

    if (!keepMounted && !visible) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { if (it.width > 0) widthPx = it.width.toFloat() }
            .pointerInput(Unit) {
                var tracking = false
                var dragSign = 1f
                detectHorizontalDragGestures(
                    onDragStart = { startOffset ->
                        when {
                            startOffset.x <= edgeWidthPx -> {
                                tracking = true
                                dragSign = 1f // چپ -> راست
                            }
                            startOffset.x >= (widthPx - edgeWidthPx) -> {
                                tracking = true
                                dragSign = -1f // راست -> چپ (طبیعی برای RTL فارسی)
                            }
                            else -> tracking = false
                        }
                    },
                    onDragEnd = {
                        if (tracking) {
                            tracking = false
                            if (slideProgress.value > 0.30f) {
                                scope.launch {
                                    slideProgress.animateTo(1f, IosMotion.PushSpringFloat)
                                    keepMounted = false
                                    onDismissed()
                                }
                            } else {
                                scope.launch {
                                    slideProgress.animateTo(0f, IosMotion.PushSpringFloat)
                                }
                            }
                        }
                    },
                    onDragCancel = {
                        if (tracking) {
                            tracking = false
                            scope.launch { slideProgress.animateTo(0f, IosMotion.PushSpringFloat) }
                        }
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        if (tracking) {
                            val delta = (dragAmount * dragSign) / widthPx
                            scope.launch {
                                slideProgress.snapTo((slideProgress.value + delta).coerceIn(0f, 1f))
                            }
                        }
                    }
                )
            }
            .graphicsLayer {
                val origin = launchOrigin
                if (entering && origin != null) {
                    val remaining = slideProgress.value.coerceIn(0f, 1f)
                    transformOrigin = origin
                    scaleX = 1f - 0.72f * remaining
                    scaleY = scaleX
                    alpha = (1f - remaining * remaining).coerceIn(0f, 1f)
                    shape = RoundedCornerShape((32f * remaining).dp)
                    clip = remaining > 0.001f
                } else {
                    translationX = slideProgress.value * widthPx
                }
            }
            .drawWithContent {
                drawContent()
                // سایه بسیار نرم لبه ورودی (مطابق دقیق iOS UINavigationController)
                if ((!entering || launchOrigin == null) && slideProgress.value > 0.005f && slideProgress.value < 0.995f) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.08f), Color.Transparent),
                            startX = 0f,
                            endX = 24.dp.toPx()
                        )
                    )
                }
            }
    ) {
        content {
            scope.launch {
                slideProgress.animateTo(1f, IosMotion.PushSpringFloat)
                keepMounted = false
                onDismissed()
            }
        }
    }
}

/**
 * منوی Popover شیشه‌ای شناور که دقیقاً از گوشه دکمه ... باز و جمع می‌شود (scale 0.25 -> 1)
 */
@Composable
fun IosGlassPopoverMenu(
    expanded: Boolean,
    transformOrigin: TransformOrigin = TransformOrigin(0.05f, 0f),
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (expanded) 1f else 0.25f,
        animationSpec = if (expanded) IosMotion.PopoverSpring else tween(140, easing = IosMotion.CupertinoEasing),
        label = "popoverScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = if (expanded) 180 else 120),
        label = "popoverAlpha"
    )
    if (!expanded && alpha <= 0.01f) return

    Box(modifier = Modifier.fillMaxSize()) {
        if (expanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, _ -> }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }
        LiquidGlassSurface(
            shape = RoundedCornerShape(26.dp),
            elevation = 20.dp,
            alphaLight = 0.94f,
            alphaDark = 0.90f,
            modifier = modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
                this.transformOrigin = transformOrigin
            }
        ) {
            content()
        }
    }
}

/** Follow the scroll position directly, including when a fling reverses. */
fun Modifier.collapseTitle(state: androidx.compose.foundation.lazy.LazyListState, index: Int = 0): Modifier = composed {
    val direction = androidx.compose.ui.platform.LocalLayoutDirection.current
    this.graphicsLayer {
        val item = state.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
        val fraction = if (item == null) 0f else
            (-item.offset.toFloat() / item.size.coerceAtLeast(1)).coerceIn(0f, 1f)
        transformOrigin = TransformOrigin(
            if (direction == androidx.compose.ui.unit.LayoutDirection.Rtl) 1f else 0f, 1f
        )
        scaleX = 1f - 0.22f * fraction
        scaleY = scaleX
        alpha = 1f - fraction * fraction
    }
}
