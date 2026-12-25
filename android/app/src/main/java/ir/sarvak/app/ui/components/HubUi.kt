package ir.sarvak.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.PersianDate

/*
 * قطعه‌های مشترک صفحه‌های پوشه‌ای: مخاطبان، یادداشت‌ها و پیگیری‌ها.
 * اندازه، وزن و رنگ فقط همین‌جا تعیین می‌شود تا سه صفحه همیشه یکسان بمانند.
 */

/** تیتر بزرگ و زیرنویس خاکستری. */
@Composable
fun HubTitle(title: String, subtitle: String?, modifier: Modifier = Modifier) {
    Column(modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 10.dp)) {
        Text(title, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (subtitle != null) {
            Text(subtitle, fontSize = 16.sp, lineHeight = 21.sp, color = LocalSarvakColors.current.mutedText, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/** تیتر آرام برای بخش «اخیر» که نباید با پوشه‌ها رقابت کند. */
@Composable
fun HubQuietHeader(title: String) {
    Text(
        title, fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium, color = LocalSarvakColors.current.mutedText,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp)
    )
}

/** ردیف «اخیر»: یک‌خطی، کوچک‌تر و کم‌رنگ‌تر از پوشه؛ متن درست زیر نام پوشه‌ها می‌نشیند. */
@Composable
fun HubRecentRow(label: String, date: String, onLongClick: () -> Unit, onClick: () -> Unit, faded: Boolean = false, leading: @Composable () -> Unit) {
    val muted = LocalSarvakColors.current.mutedText
    Row(
        Modifier.fillMaxWidth().height(46.dp).iosPressClickable(pressColor = rowPressColor(), onLongClick = onLongClick, onClick = onClick).padding(end = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(52.dp).padding(end = 2.dp), contentAlignment = Alignment.Center) { leading() }
        Text(
            label, fontSize = 15.sp, lineHeight = 22.sp, color = if (faded) muted else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f),
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
        )
        Text(date, fontSize = 13.sp, color = muted, modifier = Modifier.padding(start = 10.dp))
    }
}

/** تیتر بخش؛ با [onToggle] باز و بسته می‌شود. */
@Composable
fun HubSectionHeader(title: String, collapsed: Boolean = false, showChevron: Boolean = true, onToggle: (() -> Unit)? = null) {
    val rotation by animateFloatAsState(if (collapsed) 180f else 0f, spring(dampingRatio = 0.80f, stiffness = 400f), label = "sectionChevron")
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .then(if (onToggle != null) Modifier.clickable(remember { MutableInteractionSource() }, indication = null, onClick = onToggle) else Modifier)
            .padding(start = 4.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp), color = MaterialTheme.colorScheme.onSurface)
        if (onToggle != null && (showChevron || collapsed)) {
            Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = LocalSarvakColors.current.mutedText, modifier = Modifier.size(21.dp).rotate(rotation))
        }
    }
}

@Composable
fun HubCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = LocalSarvakColors.current.cardBg, shape = RoundedCornerShape(26.dp), modifier = modifier.fillMaxWidth()) {
        Column(content = content)
    }
}

/** ردیف پوشه. [actions] در حالت ویرایش جای عدد و فلش می‌نشیند. */
@Composable
fun HubRow(
    icon: ImageVector,
    label: String,
    count: Int?,
    onLongClick: ((Rect?) -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val bounds = remember { arrayOfNulls<Rect>(1) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(54.dp)
            .onGloballyPositioned { bounds[0] = it.boundsInRoot() }
            .iosPressClickable(pressColor = rowPressColor(), onLongClick = onLongClick?.let { action -> { action(bounds[0]) } }, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = extra.note, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            label, fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
        )
        if (actions != null) actions() else {
            if (count != null) {
                Text(PersianDate.toPersianDigits(count.toString()), fontSize = 16.sp, color = extra.mutedText)
                Spacer(Modifier.width(8.dp))
            }
            RowChevron(modifier = Modifier, tint = Color(0xFFC7C7CC), size = 13.dp)
        }
    }
}

/** ردیف شروع: چه کار و برای چه. فقط جایی که کاربر باید قدم بعدی را انتخاب کند. */
@Composable
fun HubActionRow(icon: ImageVector, label: String, hint: String, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).iosPressClickable(pressColor = rowPressColor(), onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = extra.note, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 17.sp, lineHeight = 25.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(hint, fontSize = 13.5.sp, lineHeight = 20.sp, color = extra.mutedText)
        }
    }
}

@Composable
fun HubDivider() {
    HorizontalDivider(thickness = 0.5.dp, color = LocalSarvakColors.current.hairline, modifier = Modifier.padding(start = 52.dp))
}
