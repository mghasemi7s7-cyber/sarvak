package ir.sarvak.app.ui.screens

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties

/** صفحه‌ی تازه از راست می‌آید و صفحه‌ی زیرین کمی به چپ می‌رود؛ برگشت برعکس. */
internal fun notesPush(back: Boolean): ContentTransform {
    val travel = spring(dampingRatio = 1f, stiffness = 500f, visibilityThreshold = IntOffset(1, 1))
    val enter = slideInHorizontally(travel) { if (back) -it * 3 / 10 else it }
    val leave = slideOutHorizontally(travel) { if (back) it else -it * 3 / 10 }
    return (enter togetherWith leave).apply { targetContentZIndex = if (back) -1f else 1f }
}

/** سایه‌ی ملایم روی صفحه‌ی زیرین هنگام حرکت. */
@Composable
internal fun AnimatedVisibilityScope.underPageDim(): Modifier {
    val dim = transition.animateFloat({ spring(dampingRatio = 1f, stiffness = 500f) }, label = "underDim") {
        if (it == EnterExitState.Visible) 0f else 0.10f
    }
    return Modifier.drawWithContent {
        drawContent()
        if (dim.value > 0f) drawRect(Color.Black, alpha = dim.value)
    }
}

@Composable
internal fun <T : Any> ContextLayer(
    target: T?,
    anchor: Rect?,
    dismiss: () -> Unit,
    content: @Composable (T) -> Unit
) {
    var retained by remember { mutableStateOf<T?>(null) }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(target) {
        if (target != null) {
            retained = target
            progress.animateTo(1f, spring(dampingRatio = 0.84f, stiffness = 520f))
        } else if (retained != null) {
            progress.animateTo(0f, tween(145, easing = FastOutLinearInEasing))
            retained = null
        }
    }
    val item = retained ?: return
    // A separate window covers the floating tab bar and owns back while open.
    Popup(alignment = Alignment.TopStart, onDismissRequest = dismiss,
        properties = PopupProperties(focusable = true)) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.matchParentSize()
                .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                .background(Color.Black.copy(alpha = 0.22f))
                .clickable(remember { MutableInteractionSource() }, indication = null) { dismiss() })
            Layout(
                modifier = Modifier.fillMaxSize().systemBarsPadding(),
                content = {
                    Box(Modifier.verticalScroll(rememberScrollState())) {
                        content(item)
                        if (target == null) Box(Modifier.matchParentSize().clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {})
                    }
                }
            ) { children, limits ->
                val w = limits.maxWidth
                val h = limits.maxHeight
                val edge = minOf(16.dp.roundToPx(), w / 4, h / 4)
                val gap = 6.dp.roundToPx()
                val menu = children.single().measure(limits.copy(minWidth = 0, minHeight = 0,
                    maxWidth = w - edge * 2, maxHeight = h - edge * 2))
                val below = (anchor?.bottom?.toInt() ?: 0) + gap
                val above = anchor != null && below + menu.height > h - edge
                val y = when {
                    anchor == null -> (h - menu.height) / 2
                    above -> anchor.top.toInt() - gap - menu.height
                    else -> below
                }.coerceIn(edge, h - edge - menu.height)
                val x = if (anchor == null) (w - menu.width) / 2 else w - edge - menu.width
                layout(w, h) {
                    menu.placeWithLayer(x, y) {
                        val t = progress.value
                        transformOrigin = if (anchor == null) TransformOrigin.Center
                            else TransformOrigin(0.9f, if (above) 1f else 0f)
                        scaleX = 0.87f + 0.13f * t
                        scaleY = scaleX
                        alpha = (t * 1.5f).coerceIn(0f, 1f)
                        translationY = (if (above) gap else -gap) * (1f - t)
                    }
                }
            }
        }
    }
}
