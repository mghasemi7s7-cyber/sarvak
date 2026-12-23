package ir.sarvak.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.sarvak.app.ui.theme.LocalSarvakColors

/**
 * سطح شیشه‌ای Liquid Glass الهام‌گرفته از آخرین طراحی اپل (iOS 26)
 * با لایه نیمه‌شفاف، لبه درخشان (Specular Rim) و سایه نرم
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    elevation: Dp = 8.dp,
    alphaLight: Float = 0.82f,
    alphaDark: Float = 0.78f,
    content: @Composable BoxScope.() -> Unit
) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)

    val fillBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF2C2C2E).copy(alpha = (alphaDark + 0.04f).coerceAtMost(0.95f)),
                Color(0xFF1C1C1E).copy(alpha = alphaDark)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (alphaLight + 0.06f).coerceAtMost(0.96f)),
                Color.White.copy(alpha = alphaLight)
            )
        )
    }

    val rimBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.08f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.85f),
                Color.White.copy(alpha = 0.65f)
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = if (isDark) Color.Black.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.06f),
                spotColor = if (isDark) Color.Black.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.06f)
            )
            .clip(shape)
            .background(fillBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape),
        content = content
    )
}

/**
 * پس‌زمینه لطیف با هاله‌های بسیار نرم تا جلوه شیشه‌ای Floating Bars و Cards دقیق‌تر دیده شود
 */
@Composable
fun LiquidGlassBackdrop(content: @Composable BoxScope.() -> Unit) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)

    val bgBrush = if (isDark) {
        Brush.radialGradient(
            colors = listOf(
                Color(0xFF282008),
                Color(0xFF0E131D),
                Color(0xFF000000)
            ),
            center = Offset(200f, 180f),
            radius = 1600f
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFF6F2E8),
                Color(0xFFF2F2F7),
                Color(0xFFECF1F7)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
        content = content
    )
}

/**
 * پالت رنگ ملایم یادداشت‌ها (مشابه Apple Notes / Google Keep)
 */
@Composable
fun noteTintColor(colorIndex: Int): Color {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)
    return if (isDark) {
        when (colorIndex) {
            1 -> Color(0xFF2B2512) // کهربایی ملایم
            2 -> Color(0xFF14281E) // سبز نعنایی
            3 -> Color(0xFF132236) // آبی آسمانی
            4 -> Color(0xFF271935) // یاسی
            5 -> Color(0xFF331B22) // رز ملایم
            else -> extra.cardBg
        }
    } else {
        when (colorIndex) {
            1 -> Color(0xFFFFF8E1) // کهربایی ملایم
            2 -> Color(0xFFEAF7EE) // سبز نعنایی
            3 -> Color(0xFFEBF3FE) // آبی آسمانی
            4 -> Color(0xFFF4ECFD) // یاسی
            5 -> Color(0xFFFCEEF2) // رز ملایم
            else -> extra.cardBg
        }
    }
}
