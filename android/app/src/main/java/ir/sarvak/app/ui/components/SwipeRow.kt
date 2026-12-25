package ir.sarvak.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.ui.theme.LocalSarvakColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

class SwipeAction(val label: String, val icon: ImageVector, val color: Color, val onClick: () -> Unit)

/** در هر فهرست فقط یک ردیف باز می‌ماند و با اسکرول بسته می‌شود. */
@Stable
class SwipeGroup { var openKey by mutableStateOf<Any?>(null) }

@Composable
fun rememberSwipeGroup(list: LazyListState): SwipeGroup {
    val group = remember { SwipeGroup() }
    LaunchedEffect(list.isScrollInProgress) { if (list.isScrollInProgress) group.openKey = null }
    return group
}

private val OPEN_WIDTH = 76.dp
private val OPEN_CORNER = 28.dp

/**
 * ردیف کشویی به سبک iOS: دایره‌ی رنگی با نوشته‌ی زیرش کنار ردیف بزرگ می‌شود.
 * کشیدن کوتاه، دکمه را نگه می‌دارد؛ کشیدن بلند به چپ، همان لحظه کار را انجام می‌دهد.
 *
 * [cardColor] رنگ خود ردیف است؛ اگر محتوا زمینه‌ی خودش را دارد Transparent بماند.
 */
@Composable
fun SwipeRow(
    key: Any,
    group: SwipeGroup,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(0.dp),
    cardColor: Color = Color.Transparent,
    leading: SwipeAction? = null,
    trailing: SwipeAction? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)
    val openColor = if (isDark) Color(0xFF3A3A3C) else Color(0xFFE5E4E9)
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val open = with(density) { OPEN_WIDTH.toPx() }
    val corner = with(density) { OPEN_CORNER.toPx() }
    val offset = remember { Animatable(0f) }
    var width by remember { mutableFloatStateOf(1f) }
    var armed by remember { mutableStateOf(false) }
    val lead by rememberUpdatedState(leading)
    val trail by rememberUpdatedState(trailing)
    val moved by remember { derivedStateOf { offset.value != 0f } }
    val settle = spring<Float>(dampingRatio = 0.86f, stiffness = 420f, visibilityThreshold = 0.5f)

    LaunchedEffect(group.openKey) { if (group.openKey != key && offset.value != 0f) offset.animateTo(0f, settle) }

    fun run(action: SwipeAction) {
        group.openKey = null
        scope.launch { offset.animateTo(0f, settle) }
        action.onClick()
    }

    val drag = rememberDraggableState { delta ->
        val next = (offset.value + delta).coerceIn(
            if (trail != null) -width else 0f,
            if (lead != null) open * 1.5f else 0f
        )
        val nowArmed = -next > width * 0.6f
        if (nowArmed != armed) {
            armed = nowArmed
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        scope.launch { offset.snapTo(next) }
    }

    Box(
        modifier
            .onSizeChanged { width = it.width.toFloat().coerceAtLeast(1f) }
            .clip(shape)
            .semantics {
                customActions = listOfNotNull(leading, trailing).map { a ->
                    CustomAccessibilityAction(a.label) { a.onClick(); true }
                }
            }
            .draggable(
                state = drag,
                orientation = Orientation.Horizontal,
                enabled = leading != null || trailing != null,
                onDragStarted = { group.openKey = key },
                onDragStopped = { velocity ->
                    val x = offset.value
                    val action = trail
                    when {
                        armed && action != null -> {
                            armed = false
                            offset.animateTo(-width, tween(170))
                            action.onClick()
                            // اگر حذف نیاز به تأیید داشت یا واگرد شد، ردیف سر جایش برگردد
                            delay(500)
                            group.openKey = null
                            offset.animateTo(0f, settle)
                        }
                        x > 0f && (x > open * 0.5f || velocity > 900f) && velocity > -900f -> offset.animateTo(open, settle, velocity)
                        x < 0f && (-x > open * 0.5f || velocity < -900f) && velocity < 900f -> offset.animateTo(-open, settle, velocity)
                        else -> { group.openKey = null; offset.animateTo(0f, settle, velocity) }
                    }
                }
            )
    ) {
        if (moved) {
            Box(Modifier.matchParentSize()) {
                leading?.let { ActionCircle(it, Modifier.align(Alignment.CenterStart), { offset.value / open }) { run(it) } }
                trailing?.let { ActionCircle(it, Modifier.align(Alignment.CenterEnd), { -offset.value / open }) { run(it) } }
            }
        }
        Box(
            Modifier
                .graphicsLayer {
                    translationX = offset.value
                    if (offset.value != 0f && cardColor != Color.Transparent) {
                        val r = corner * (abs(offset.value) / open).coerceIn(0f, 1f)
                        this.shape = if (offset.value > 0f) RoundedCornerShape(topStart = r, bottomStart = r)
                            else RoundedCornerShape(topEnd = r, bottomEnd = r)
                        clip = true
                    }
                }
                .drawBehind {
                    if (cardColor != Color.Transparent) {
                        drawRect(lerp(cardColor, openColor, (abs(offset.value) / open).coerceIn(0f, 1f)))
                    }
                }
        ) {
            content()
            // لمس ردیفِ باز فقط آن را می‌بندد
            if (moved) Box(
                Modifier.matchParentSize().clickable(remember { MutableInteractionSource() }, indication = null) { group.openKey = null }
            )
        }
    }
}

@Composable
private fun ActionCircle(action: SwipeAction, modifier: Modifier, progress: () -> Float, onClick: () -> Unit) {
    Column(
        modifier
            .width(OPEN_WIDTH)
            .graphicsLayer {
                val p = progress().coerceIn(0f, 1f)
                alpha = p
                scaleX = 0.3f + 0.7f * p
                scaleY = scaleX
            }
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).drawBehind { drawRect(action.color) }, contentAlignment = Alignment.Center) {
            Icon(action.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Text(action.label, fontSize = 13.sp, lineHeight = 17.sp, maxLines = 1, color = LocalSarvakColors.current.mutedText)
    }
}
