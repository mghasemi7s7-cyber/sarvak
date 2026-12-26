package ir.sarvak.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import ir.sarvak.app.ui.theme.LocalSarvakColors

/** نوشته‌ی خوانا روی زرد برنامه در هر دو حالت روشن و تاریک. */
@Composable
fun onAccent(): Color = if (LocalSarvakColors.current.note.luminance() > 0.6f) Color.Black else Color.White
