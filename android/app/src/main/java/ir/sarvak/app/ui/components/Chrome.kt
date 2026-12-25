package ir.sarvak.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.sarvak.app.ui.theme.LocalSarvakColors

/** دکمه‌ی بازگشت: در همه‌ی صفحه‌ها بالا سمت راست و رو به راست. */
@Composable
fun NotesBackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    LiquidGlassSurface(
        shape = CircleShape,
        elevation = 5.dp,
        modifier = modifier.size(44.dp).iosPressScale(pressedScale = 0.92f, onClick = onClick)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(NotesGlyphs.Right, contentDescription = "بازگشت", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
        }
    }
}

/** فلش ورود به ردیف: همیشه رو به چپ. */
@Composable
fun RowChevron(modifier: Modifier = Modifier, tint: Color = Color(0xFFC7C7CC), size: Dp = 14.dp) {
    Icon(NotesGlyphs.Left, contentDescription = null, tint = tint, modifier = modifier.size(size))
}

/** زمینه‌ی مشترک همه‌ی منوها: کاملاً مات تا متن زیرین دیده نشود. */
@Composable
fun SarvakMenuSurface(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    LiquidGlassSurface(
        modifier = modifier,
        shape = RoundedCornerShape(MENU_RADIUS),
        elevation = 20.dp,
        alphaLight = 1f,
        alphaDark = 1f,
        content = content
    )
}

val MENU_RADIUS = 22.dp

@Composable
fun SarvakDropdownMenu(expanded: Boolean, onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    val extra = LocalSarvakColors.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(MENU_RADIUS),
        containerColor = extra.cardBg
    ) { content() }
}

/** نوار «حذف شد · واگرد». */
@Composable
fun UndoBar(message: String, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xFF2C2C2E),
        shape = RoundedCornerShape(999.dp),
        shadowElevation = 10.dp,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(message, color = Color.White, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onUndo) { Text("واگرد", color = Color(0xFFFFD60A)) }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(title: String, message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("حذف", color = LocalSarvakColors.current.red) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}
