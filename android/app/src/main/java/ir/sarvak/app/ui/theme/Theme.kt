package ir.sarvak.app.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import ir.sarvak.app.R
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.ThemeMode

val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

// انیمیشن‌های فنری استاندارد شبیه iOS UIKit / Apple Notes
val IosSpringFloat = spring<Float>(dampingRatio = 0.86f, stiffness = 380f)
val IosSpringOffset = spring<IntOffset>(dampingRatio = 0.88f, stiffness = 360f)
val IosPopSpring = spring<Float>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)

data class SarvakExtraColors(
    val note: Color,
    val noteSoft: Color,
    val action: Color,
    val actionSoft: Color,
    val feedback: Color,
    val feedbackSoft: Color,
    val deal: Color,
    val dealSoft: Color,
    val sms: Color,
    val smsSoft: Color,
    val mediaOrange: Color,
    val mediaSoft: Color,
    val red: Color,
    val hairline: Color,
    val groupedBg: Color,
    val cardBg: Color,
    val editorBg: Color,
    val searchBg: Color,
    val mutedText: Color,
    val privacyBg: Color
)

// پالت دقیق Apple Notes (iOS 17/18 Light Mode)
private val LightExtra = SarvakExtraColors(
    note = Color(0xFFD49B00),
    noteSoft = Color(0x1FD49B00),
    action = Color(0xFF007AFF),
    actionSoft = Color(0x1A007AFF),
    feedback = Color(0xFF34C759),
    feedbackSoft = Color(0x1F34C759),
    deal = Color(0xFFAF52DE),
    dealSoft = Color(0x1FAF52DE),
    sms = Color(0xFF28A745),
    smsSoft = Color(0x1F28A745),
    mediaOrange = Color(0xFFFF9500),
    mediaSoft = Color(0x1FFF9500),
    red = Color(0xFFFF3B30),
    hairline = Color(0x293C3C43),
    groupedBg = Color(0xFFF2F2F7),
    cardBg = Color(0xFFFFFFFF),
    editorBg = Color(0xFFFFFFFF),
    searchBg = Color(0xFFE5E5EA),
    mutedText = Color(0xFF8E8E93),
    privacyBg = Color(0x1AD49B00)
)

// پالت دقیق Apple Notes (iOS 17/18 Dark Mode)
private val DarkExtra = SarvakExtraColors(
    note = Color(0xFFFFD60A),
    noteSoft = Color(0x29FFD60A),
    action = Color(0xFF0A84FF),
    actionSoft = Color(0x260A84FF),
    feedback = Color(0xFF30D158),
    feedbackSoft = Color(0x2630D158),
    deal = Color(0xFFBF5AF2),
    dealSoft = Color(0x26BF5AF2),
    sms = Color(0xFF30D158),
    smsSoft = Color(0x2630D158),
    mediaOrange = Color(0xFFFF9F0A),
    mediaSoft = Color(0x26FF9F0A),
    red = Color(0xFFFF453A),
    hairline = Color(0x66545458),
    groupedBg = Color(0xFF000000),
    cardBg = Color(0xFF1C1C1E),
    editorBg = Color(0xFF000000),
    searchBg = Color(0xFF2C2C2E),
    mutedText = Color(0xFF8E8E93),
    privacyBg = Color(0x24FFD60A)
)

val LocalSarvakColors = staticCompositionLocalOf { LightExtra }

private val LightScheme = lightColorScheme(
    primary = Color(0xFFD49B00),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF4CC),
    onPrimaryContainer = Color(0xFF3A2800),
    secondary = Color(0xFF34C759),
    onSecondary = Color.White,
    background = Color(0xFFF2F2F7),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE5E5EA),
    onSurfaceVariant = Color(0xFF6E6E73),
    outline = Color(0xFFC6C6C8),
    error = Color(0xFFFF3B30)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFFFD60A),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF3B3008),
    onPrimaryContainer = Color(0xFFFFE680),
    secondary = Color(0xFF30D158),
    onSecondary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0xFFAEAEB2),
    outline = Color(0xFF38383A),
    error = Color(0xFFFF453A)
)

private val SarvakTypography = Typography(
    displaySmall = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 38.sp),
    headlineSmall = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 27.sp),
    titleMedium = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
)

val AvatarPalette = listOf(
    Color(0xFFD49B00),
    Color(0xFF007AFF),
    Color(0xFF34C759),
    Color(0xFFAF52DE),
    Color(0xFFFF9500),
    Color(0xFF32ADE6),
    Color(0xFFFF2D55)
)

fun SarvakExtraColors.colorFor(type: EntryType): Color = when (type) {
    EntryType.NOTE -> note
    EntryType.ACTION -> action
    EntryType.FEEDBACK -> feedback
    EntryType.DEAL -> deal
}

fun SarvakExtraColors.softFor(type: EntryType): Color = when (type) {
    EntryType.NOTE -> noteSoft
    EntryType.ACTION -> actionSoft
    EntryType.FEEDBACK -> feedbackSoft
    EntryType.DEAL -> dealSoft
}

@Composable
fun SarvakTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalSarvakColors provides if (isDark) DarkExtra else LightExtra
    ) {
        MaterialTheme(
            colorScheme = if (isDark) DarkScheme else LightScheme,
            typography = SarvakTypography,
            content = content
        )
    }
}
