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
    alphaLight: Float = 0.90f,
    alphaDark: Float = 0.86f,
    content: @Composable BoxScope.() -> Unit
) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)

    val fillBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF323236).copy(alpha = if (alphaDark >= 1f) 1f else (alphaDark + 0.04f).coerceAtMost(0.95f)),
                Color(0xFF29292E).copy(alpha = alphaDark),
                Color(0xFF1E1E22).copy(alpha = if (alphaDark >= 1f) 1f else alphaDark * 0.97f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = (alphaLight + 0.06f).coerceAtMost(1f)),
                Color.White.copy(alpha = alphaLight),
                Color(0xFFFAFAFC).copy(alpha = if (alphaLight >= 1f) 1f else alphaLight * 0.96f)
            )
        )
    }

    val outerStroke = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f),
                Color.White.copy(alpha = 0.09f)
            )
        )
    } else {
        // لبه ظریف و برجسته شبیه شیشه واقعی iOS 26 (کاملاً واضح روی پس‌زمینه سفید خالص)
        Brush.verticalGradient(
            colors = listOf(
                Color(0x08000000),
                Color(0x0C000000),
                Color(0x12000000)
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = if (isDark) Color.Black.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.16f),
                spotColor = if (isDark) Color.Black.copy(alpha = 0.62f) else Color.Black.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(fillBrush)
            .border(width = 0.75.dp, brush = outerStroke, shape = shape),
        content = content
    )
}

/**
 * پس‌زمینه یکدست، آرام و مینیمال مشابه iOS 26 Grouped (#F2F2F7)
 */
@Composable
fun LiquidGlassBackdrop(content: @Composable BoxScope.() -> Unit) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)

    val bgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF000000),
                Color(0xFF000000)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF4F4F7),
                Color(0xFFF2F2F7)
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
