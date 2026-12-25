package ir.sarvak.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.PersianDate

/** حلقه‌ی پیشرفت همگام‌سازی با درصد و مرحله‌ی فعلی. */
@Composable
fun SyncProgressOverlay(fraction: Float, label: String) {
    val extra = LocalSarvakColors.current
    val shown by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(350), label = "sync")
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.22f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
        contentAlignment = Alignment.Center
    ) {
        Surface(color = extra.cardBg, shape = RoundedCornerShape(26.dp), shadowElevation = 16.dp) {
            Column(Modifier.width(220.dp).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { shown }, modifier = Modifier.size(84.dp), strokeWidth = 7.dp,
                        color = extra.note, trackColor = extra.hairline, strokeCap = StrokeCap.Round
                    )
                    Text("${PersianDate.toPersianDigits((shown * 100).toInt().toString())}٪", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Text(label, fontSize = 14.sp, color = extra.mutedText, textAlign = TextAlign.Center)
            }
        }
    }
}
