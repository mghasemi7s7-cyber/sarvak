package ir.sarvak.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.ui.theme.LocalSarvakColors

/** دایره‌ی انتخاب؛ در یادداشت‌ها و آدم‌ها یکی است. */
@Composable
fun SelectMark(selected: Boolean, modifier: Modifier = Modifier) {
    val note = LocalSarvakColors.current.note
    val fill by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.7f, stiffness = 600f), label = "pick")
    Box(
        modifier.size(23.dp).clip(CircleShape)
            .background(note.copy(alpha = fill.coerceIn(0f, 1f)))
            .border(1.5.dp, if (selected) note else Color(0xFFC2C2C6), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp).graphicsLayer { scaleX = fill; scaleY = fill; alpha = fill.coerceIn(0f, 1f) })
    }
}

/** نوار کارهای گروهی پایین صفحه؛ هر دکمه اسم خودش را دارد. */
@Composable
fun SelectBar(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    LiquidGlassSurface(shape = RoundedCornerShape(28.dp), elevation = 12.dp, alphaLight = 0.97f, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), content = content)
    }
}

@Composable
fun RowScope.SelectAction(icon: ImageVector, label: String, enabled: Boolean, tint: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    val color = if (enabled) tint else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
    Column(
        Modifier.weight(1f).heightIn(min = 56.dp).clip(RoundedCornerShape(22.dp))
            .then(if (enabled) Modifier.iosPressClickable(onClick = onClick) else Modifier).padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 13.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium, color = color, maxLines = 1)
    }
}
