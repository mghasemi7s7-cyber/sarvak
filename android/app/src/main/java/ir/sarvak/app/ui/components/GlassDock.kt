package ir.sarvak.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.ui.theme.LocalSarvakColors

enum class DockMode { READ, EDIT, ATTACH }

/**
 * یک تکه شیشه که شکل عوض می‌کند: کپسول ابزار پهن می‌شود و نوار نوشتن می‌شود، یا باز می‌شود و منوی پیوست می‌شود.
 * محتوا هنگام تغییر شکل محو و شفاف می‌شود، نه این‌که بپرد.
 */
@Composable
fun GlassDock(mode: DockMode, modifier: Modifier = Modifier, content: @Composable AnimatedContentScope.(DockMode) -> Unit) {
    val corner by animateDpAsState(if (mode == DockMode.ATTACH) 30.dp else 25.dp, spring(dampingRatio = 0.85f, stiffness = 420f), label = "dockCorner")
    LiquidGlassSurface(shape = RoundedCornerShape(corner), elevation = 12.dp, alphaLight = 0.94f, alphaDark = 0.92f, modifier = modifier) {
        AnimatedContent(
            targetState = mode,
            contentAlignment = Alignment.BottomStart,
            transitionSpec = {
                val opening = targetState != DockMode.READ && initialState != DockMode.ATTACH
                (fadeIn(tween(190, delayMillis = 50)) togetherWith fadeOut(tween(110))).using(
                    SizeTransform(clip = true) { _, _ ->
                        if (opening) spring(0.76f, 340f, IntSize(1, 1)) else spring(0.82f, 620f, IntSize(1, 1))
                    }
                )
            },
            label = "glassDock"
        ) { state ->
            val haze by transition.animateDp({ tween(200) }, label = "dockHaze") { if (it == EnterExitState.Visible) 0.dp else 9.dp }
            Box(if (haze > 0.3.dp) Modifier.blur(haze) else Modifier) { content(state) }
        }
    }
}

/** فاصله‌ی آیکون‌های نوار؛ هنگام باز شدن از فشرده به جای خودشان می‌روند. */
@Composable
fun AnimatedContentScope.spreadingGap(full: Dp): Dp {
    val gap by transition.animateDp({ spring(0.80f, 300f) }, label = "dockGap") { if (it == EnterExitState.PreEnter) 2.dp else full }
    return gap.coerceAtLeast(0.dp)
}

/** عکس یا صدا؛ در یادداشت و صفحه‌ی هر فرد یکی است. */
@Composable
fun AttachMenu(onCamera: () -> Unit, onGallery: () -> Unit, onRecord: () -> Unit) {
    Column(Modifier.width(250.dp).padding(vertical = 10.dp)) {
        AttachMenuRow(Icons.Outlined.PhotoCamera, "گرفتن عکس", onCamera)
        AttachMenuRow(Icons.Outlined.PhotoLibrary, "انتخاب از گالری", onGallery)
        HorizontalDivider(thickness = 0.5.dp, color = LocalSarvakColors.current.hairline, modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp))
        AttachMenuRow(Icons.Outlined.Mic, "ضبط صدا", onRecord)
    }
}

@Composable
private fun AttachMenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().iosPressClickable(onClick = onClick).padding(horizontal = 22.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 17.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}
