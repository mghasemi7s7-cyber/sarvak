package ir.sarvak.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.ActionLane
import ir.sarvak.app.util.ActionLanes
import ir.sarvak.app.util.FollowUps
import ir.sarvak.app.util.PersianDate

private const val MAX_SHOWN = 4

private fun iconOf(lane: ActionLane) = when (lane) {
    ActionLane.QUICK -> Icons.Rounded.Bolt
    ActionLane.MINE -> Icons.Rounded.Person
    ActionLane.GIVEN -> Icons.Rounded.Group
}

/** سه ستون اقدامات؛ هم‌شکل ستون‌های جلسه. */
@Composable
fun ActionColumns(
    columns: Map<ActionLane, List<OverviewEntryItem>>,
    now: Long,
    title: (EntryEntity) -> String,
    onOpen: (OverviewEntryItem) -> Unit,
    onOutcome: (OverviewEntryItem) -> Unit,
    onAdd: (ActionLane) -> Unit
) {
    val extra = LocalSarvakColors.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().animateContentSize(spring(dampingRatio = 0.85f, stiffness = 380f)).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        columns.forEach { (lane, items) ->
            Surface(color = extra.cardBg, shape = RoundedCornerShape(22.dp), modifier = Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.padding(top = 6.dp).size(36.dp).clip(CircleShape).background(extra.noteSoft), contentAlignment = Alignment.Center) {
                        Icon(iconOf(lane), contentDescription = null, tint = extra.noteText, modifier = Modifier.size(21.dp))
                    }
                    Text(lane.label, fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.padding(top = 4.dp))
                    Text(lane.hint, fontSize = 12.5.sp, lineHeight = 19.sp, maxLines = 1, color = extra.mutedText, modifier = Modifier.padding(bottom = 8.dp))
                    if (items.isNotEmpty()) Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        items.take(if (expanded) Int.MAX_VALUE else MAX_SHOWN).forEach { ActionChip(it, now, title(it.entry), onOpen, onOutcome) }
                        val more = items.size - MAX_SHOWN
                        if (more > 0) Text(
                            if (expanded) "کمتر" else "${PersianDate.toPersianDigits(more.toString())} کار دیگر", fontSize = 13.sp, lineHeight = 20.sp, maxLines = 1,
                            textAlign = TextAlign.Center, fontWeight = FontWeight.Medium, color = extra.noteText,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).iosPressClickable { expanded = !expanded }.padding(vertical = 8.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f).heightIn(min = 5.dp))
                    Box(
                        Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(16.dp)).iosPressClickable { onAdd(lane) }
                            .semantics { contentDescription = "اقدام در ${lane.label}" },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Add, contentDescription = null, tint = extra.noteText, modifier = Modifier.size(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ActionChip(item: OverviewEntryItem, now: Long, title: String, onOpen: (OverviewEntryItem) -> Unit, onOutcome: (OverviewEntryItem) -> Unit) {
    val extra = LocalSarvakColors.current
    val due = FollowUps.dueOf(item.entry)
    val late = due != null && due < now
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .iosPressClickable(baseColor = if (late) extra.red.copy(alpha = 0.12f) else extra.groupedBg, onLongClick = { onOutcome(item) }, onClick = { onOpen(item) })
            .padding(horizontal = 9.dp, vertical = 7.dp)
    ) {
        // متن فارسی در ستون باریک باید از راست شروع شود و حرف اولش بریده نشود
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(title, fontSize = 13.5.sp, lineHeight = 20.sp, maxLines = 2, overflow = TextOverflow.Clip, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
            if (due != null) Text(
                PersianDate.formatShortDate(due), fontSize = 12.sp, lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Clip, textAlign = TextAlign.Start,
                fontWeight = if (late) FontWeight.SemiBold else FontWeight.Normal, color = if (late) extra.red else extra.mutedText, modifier = Modifier.fillMaxWidth()
            )
            if (item.contactName.isNotBlank()) Text(item.contactName, fontSize = 12.sp, lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Clip, textAlign = TextAlign.Start, color = extra.mutedText, modifier = Modifier.fillMaxWidth())
        }
    }
}

data class ActionForm(val item: OverviewEntryItem?, val lane: ActionLane)
data class ActionPlan(val text: String, val lane: ActionLane, val contact: ContactEntity?, val due: Long?)

/** ثبت و تغییر اقدام: چه کاری، کدام ستون، با چه کسی، کی. فقط اولی لازم است. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActionSheet(
    form: ActionForm,
    people: List<ContactEntity>,
    onDismiss: () -> Unit,
    onOpenPerson: (() -> Unit)?,
    onDone: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    onConfirm: (ActionPlan) -> Unit
) {
    val extra = LocalSarvakColors.current
    val entry = form.item?.entry
    val now = remember { System.currentTimeMillis() }
    var text by remember { mutableStateOf(entry?.content.orEmpty()) }
    var lane by remember { mutableStateOf(form.lane) }
    var contact by remember { mutableStateOf(people.firstOrNull { it.uuid == entry?.contactUuid }) }
    var due by remember { mutableStateOf(entry?.let { FollowUps.dueOf(it) }) }
    var calendar by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (entry == null) runCatching { focus.requestFocus() } }

    SheetFrame(title = "اقدام", action = "ثبت", enabled = text.isNotBlank(), onDismiss = onDismiss, onAction = { onConfirm(ActionPlan(text.trim(), lane, contact, due)) }) {
        HubCard {
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp)) {
                if (text.isEmpty()) Text("چه کاری باید انجام شود؟", fontSize = 17.sp, lineHeight = 25.sp, color = extra.mutedText)
                BasicTextField(
                    value = text, onValueChange = { text = it }, maxLines = 5,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 25.sp, color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(extra.note), modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = "متن اقدام" }
                )
            }
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)).padding(3.dp)) {
            ActionLane.entries.forEach { l ->
                val on = l == lane
                val raised = if (extra.cardBg.luminance() > 0.5f) extra.cardBg else Color(0xFF636366)
                Box(
                    Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(11.dp)).background(if (on) raised else Color.Transparent)
                        .semantics { selected = on }.clickable { lane = l },
                    contentAlignment = Alignment.Center
                ) { Text(l.label, fontSize = 15.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1) }
            }
        }
        HubCard { PersonField(people, contact, if (lane == ActionLane.GIVEN) "به چه کسی سپرده‌اید؟" else "مخاطب (اختیاری)") { contact = it } }
        Column {
            Text("موعد", fontSize = 14.sp, color = extra.mutedText, modifier = Modifier.padding(start = 6.dp, bottom = 8.dp))
            val options = remember {
                val evening = FollowUps.startOfDay(now, 0) + 18 * HOUR
                listOf("بدون موعد" to null, "امروز" to maxOf(evening, now + HOUR).coerceAtMost(FollowUps.startOfDay(now, 1) - 60_000L), "فردا" to FollowUps.startOfDay(now, 1) + 9 * HOUR, "هفته‌ی بعد" to FollowUps.startOfDay(now, 7) + 9 * HOUR)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { (label, at) -> Pill(label, due == at && !calendar) { due = at; calendar = false } }
                val other = due?.takeIf { d -> options.none { it.second == d } }
                Pill(other?.let { PersianDate.formatDate(it).substringBeforeLast(' ') } ?: "روز دیگر", calendar || other != null) { calendar = !calendar }
            }
        }
        if (calendar) HubCard {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                JalaliMonth(selected = maxOf(due ?: now, now), today = now) { day ->
                    due = maxOf(FollowUps.startOfDay(day, 0) + 9 * HOUR, now + HOUR)
                    calendar = false
                }
            }
        }
        if (entry != null) HubCard {
            if (onDone != null) SheetRow("انجام شد", extra.feedback, onDone)
            if (onOpenPerson != null) {
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                SheetRow("صفحه‌ی ${form.item.contactName}", MaterialTheme.colorScheme.onSurface, onOpenPerson)
            }
            if (onDelete != null) {
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                SheetRow("حذف", extra.red, onDelete)
            }
        }
    }
}

private const val HOUR = 3_600_000L

@Composable
private fun SheetRow(label: String, color: Color, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(54.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(label, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = color)
    }
}

@Composable
private fun Pill(label: String, on: Boolean, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Box(
        Modifier.height(44.dp).clip(RoundedCornerShape(999.dp)).background(if (on) extra.note else extra.cardBg).semantics { selected = on }.clickable(onClick = onClick).padding(horizontal = 17.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, color = if (on) onAccent() else MaterialTheme.colorScheme.onSurface) }
}
