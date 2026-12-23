package ir.sarvak.app.ui.theme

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
    val subtleBorder: Color,
    val mutedText: Color,
    val bubbleBg: Color,
    val privacyBg: Color
)

private val LightExtra = SarvakExtraColors(
    note = Color(0xFF9C7200),
    noteSoft = Color(0xFFFFF3CC),
    action = Color(0xFF1F5FAD),
    actionSoft = Color(0xFFE7F1FC),
    feedback = Color(0xFF1A7A59),
    feedbackSoft = Color(0xFFE3F5EE),
    deal = Color(0xFF723AA8),
    dealSoft = Color(0xFFF1E7FA),
    sms = Color(0xFF197A4E),
    smsSoft = Color(0xFFE2F5EC),
    subtleBorder = Color(0xFFE4DDD0),
    mutedText = Color(0xFF72695E),
    bubbleBg = Color(0xFFFFFDF8),
    privacyBg = Color(0xFFFFF6DC)
)

private val DarkExtra = SarvakExtraColors(
    note = Color(0xFFE8BF58),
    noteSoft = Color(0xFF392E13),
    action = Color(0xFF74AEF7),
    actionSoft = Color(0xFF182A42),
    feedback = Color(0xFF60D1A7),
    feedbackSoft = Color(0xFF143227),
    deal = Color(0xFFC596F2),
    dealSoft = Color(0xFF2D1E3D),
    sms = Color(0xFF62D6A0),
    smsSoft = Color(0xFF143024),
    subtleBorder = Color(0xFF332F29),
    mutedText = Color(0xFFA39A8D),
    bubbleBg = Color(0xFF1E1C19),
    privacyBg = Color(0xFF2A2312)
)

val LocalSarvakColors = staticCompositionLocalOf { LightExtra }

private val LightScheme = lightColorScheme(
    primary = Color(0xFFD99B00),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFF1C2),
    onPrimaryContainer = Color(0xFF3A2800),
    secondary = Color(0xFF197A4E),
    onSecondary = Color.White,
    background = Color(0xFFF6F3EC),
    onBackground = Color(0xFF1F1B16),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF1F1B16),
    surfaceVariant = Color(0xFFEDE8DC),
    onSurfaceVariant = Color(0xFF6C6358),
    outline = Color(0xFFDDD5C6),
    error = Color(0xFFB9382C)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFF0B429),
    onPrimary = Color(0xFF231800),
    primaryContainer = Color(0xFF3B2E10),
    onPrimaryContainer = Color(0xFFFFE599),
    secondary = Color(0xFF62D6A0),
    onSecondary = Color(0xFF0A2A1C),
    background = Color(0xFF12110F),
    onBackground = Color(0xFFF2ECE1),
    surface = Color(0xFF1B1916),
    onSurface = Color(0xFFF2ECE1),
    surfaceVariant = Color(0xFF26231F),
    onSurfaceVariant = Color(0xFFA59C90),
    outline = Color(0xFF38332C),
    error = Color(0xFFEE7A70)
)

private val SarvakTypography = Typography(
    headlineSmall = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = Vazirmatn, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp)
)

val AvatarPalette = listOf(
    Color(0xFFD99B00),
    Color(0xFF2163B8),
    Color(0xFF1E7E5F),
    Color(0xFF7A3EB1),
    Color(0xFFC85A32),
    Color(0xFF2B7A78),
    Color(0xFFB04269)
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
