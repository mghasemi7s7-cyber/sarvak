package ir.sarvak.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.Meeting
import ir.sarvak.app.util.hidden
import ir.sarvak.app.util.MeetingDay
import ir.sarvak.app.util.PersianDate

private const val MAX_SHOWN = 3

/** امروز، فردا و پس‌فردا کنار هم؛ یک نگاه کافی است تا بدانی کی، با چه کسی. */
@Composable
fun MeetingDays(days: List<MeetingDay>, now: Long, onOpen: (EntryEntity) -> Unit, onOutcome: (OverviewEntryItem) -> Unit, onAdd: (dayStart: Long) -> Unit) {
    val extra = LocalSarvakColors.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().animateContentSize(spring(dampingRatio = 0.85f, stiffness = 380f)).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        days.forEachIndexed { i, day ->
            val today = i == 0
            Surface(color = extra.cardBg, shape = RoundedCornerShape(22.dp), modifier = Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val date = PersianDate.formatDate(day.start).split(' ')
                    Text(
                        day.label, fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
                        color = if (today) extra.noteText else MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 6.dp, bottom = 4.dp)
                    )
                    Box(Modifier.size(40.dp).clip(CircleShape).background(if (today) extra.note else Color.Transparent), contentAlignment = Alignment.Center) {
                        Text(date.first(), fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, color = if (today) onAccent() else MaterialTheme.colorScheme.onSurface)
                    }
                    Text(
                        "${Meeting.weekday(day.start)} · ${date.getOrElse(1) { "" }}", fontSize = 12.5.sp, lineHeight = 19.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, color = extra.mutedText, modifier = Modifier.padding(top = 3.dp, bottom = 8.dp)
                    )
                    if (day.items.isNotEmpty()) Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        day.items.take(if (expanded) Int.MAX_VALUE else MAX_SHOWN).forEach { MeetingChip(it, now, onOpen, onOutcome) }
                        val more = day.items.size - MAX_SHOWN
                        if (more > 0) Text(
                            if (expanded) "کمتر" else "${PersianDate.toPersianDigits(more.toString())} جلسه‌ی دیگر", fontSize = 13.sp, lineHeight = 20.sp, maxLines = 1,
                            textAlign = TextAlign.Center, fontWeight = FontWeight.Medium, color = extra.noteText,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).iosPressClickable { expanded = !expanded }.padding(vertical = 8.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f).heightIn(min = 5.dp))
                    Box(
                        Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(16.dp)).iosPressClickable { onAdd(day.start) }
                            .semantics { contentDescription = "جلسه برای ${day.label}" },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Add, contentDescription = null, tint = extra.noteText, modifier = Modifier.size(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun MeetingChip(item: OverviewEntryItem, now: Long, onOpen: (EntryEntity) -> Unit, onOutcome: (OverviewEntryItem) -> Unit) {
    val extra = LocalSarvakColors.current
    val e = item.entry
    val at = e.dueAt ?: return
    // جلسه‌ی گذشته یا انجام‌شده کم‌رنگ می‌شود تا چشم سراغ بعدی برود
    val past = e.isDone || at < now
    val ink = MaterialTheme.colorScheme.onSurface
    Column(
        Modifier.fillMaxWidth().landing(e.uuid).clip(RoundedCornerShape(14.dp))
            .iosPressClickable(baseColor = if (past) extra.groupedBg else extra.noteSoft, onLongClick = { onOutcome(item) }, onClick = { onOpen(e) })
            .padding(horizontal = 9.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(PersianDate.formatTime(at), fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold, color = if (past) extra.mutedText else ink)
            if (Landing.ticked == e.uuid) TickCircleOnce(16.dp)
            else if (e.isDone) Icon(Icons.Rounded.Check, contentDescription = "انجام‌شده", tint = extra.mutedText, modifier = Modifier.size(15.dp))
        }
        val topic = if (e.hidden) "" else Meeting.topic(e)
        // جلسه‌ی بدون مخاطب با موضوعش شناخته می‌شود
        ChipLine(item.contactName.ifBlank { topic.ifEmpty { "جلسه" } }, size = 13.5.sp, color = if (past) extra.mutedText else ink)
        if (topic.isNotEmpty() && item.contactName.isNotBlank()) ChipLine(topic, size = 12.sp, color = extra.mutedText)
    }
}

/** فقط کلمه‌های کاملی که جا می‌شوند؛ سه‌نقطه در ستون باریک حرف اول فارسی را می‌بُرید. */
@Composable
private fun ChipLine(text: String, size: TextUnit, color: Color) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text, fontSize = size, lineHeight = size * 1.5f, maxLines = 1, overflow = TextOverflow.Clip, color = color,
            textAlign = TextAlign.Left, modifier = Modifier.fillMaxWidth()
        )
    }
}
