package ir.sarvak.app.ui.components

import androidx.compose.material.icons.rounded.Close
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.DisposableEffect
import ir.sarvak.app.util.ActionSubtaskCodec
import ir.sarvak.app.data.model.ActionSubtask
import ir.sarvak.app.data.model.ActionRepeat
import ir.sarvak.app.data.model.ActionPriority
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.border
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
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
import ir.sarvak.app.util.Outcomes
import ir.sarvak.app.util.hidden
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
    val ticked = Landing.ticked == item.entry.uuid
    Column(
        Modifier.fillMaxWidth().landing(item.entry.uuid).clip(RoundedCornerShape(14.dp))
            .iosPressClickable(baseColor = if (late) extra.red.copy(alpha = 0.12f) else extra.groupedBg, onLongClick = { onOutcome(item) }, onClick = { onOpen(item) })
            .padding(horizontal = 9.dp, vertical = 7.dp)
    ) {
        // متن فارسی در ستون باریک باید از راست شروع شود و حرف اولش بریده نشود
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            if (ticked) TickCircleOnce(20.dp, Modifier.padding(bottom = 3.dp))
            Text(title, fontSize = 13.5.sp, lineHeight = 20.sp, maxLines = 2, overflow = TextOverflow.Clip, textAlign = TextAlign.Start, modifier = Modifier.fillMaxWidth())
            if (due != null) Text(
                PersianDate.formatShortDate(due), fontSize = 12.sp, lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Clip, textAlign = TextAlign.Start,
                fontWeight = if (late) FontWeight.SemiBold else FontWeight.Normal, color = if (late) extra.red else extra.mutedText, modifier = Modifier.fillMaxWidth()
            )
            val sofar = Outcomes.label(item.entry)
            if (sofar.isNotEmpty() && !item.entry.hidden) Text(sofar, fontSize = 12.sp, lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Clip, textAlign = TextAlign.Start, color = extra.noteText, modifier = Modifier.fillMaxWidth())
            if (item.contactName.isNotBlank()) Text(item.contactName, fontSize = 12.sp, lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Clip, textAlign = TextAlign.Start, color = extra.mutedText, modifier = Modifier.fillMaxWidth())
        }
    }
}

data class ActionForm(val item: OverviewEntryItem?, val lane: ActionLane, val text: String = "")
data class ActionPlan(
    val text: String, val lane: ActionLane, val contact: ContactEntity?, val due: Long?,
    val priority: Int = 0, val repeat: String = "", val steps: List<ActionSubtask> = emptyList(), val sms: Boolean = false
)

fun priorityColor(level: Int): Color = when (level) {
    3 -> Color(0xFFFF3B30)
    2 -> Color(0xFFFF9500)
    else -> Color(0xFF007AFF)
}

private enum class ActionStep { MAIN, DUE, PERSON, LANE, MORE, PRIORITY, REPEAT, STEPS }

/**
 * یک جمله و یک تیک؛ بقیه پشت نمادهای کوچک‌اند.
 * [ActionPlan] فقط وقتی داده می‌شود که چیزی عوض شده باشد. با لمس بیرون هم نوشته ثبت می‌شود تا گم نشود.
 * [owner] یعنی از صفحه‌ی خود فرد باز شده و مخاطب عوض نمی‌شود.
 */
@Composable
fun ActionCard(
    form: ActionForm,
    people: List<ContactEntity>,
    owner: ContactEntity? = null,
    onClose: (ActionPlan?) -> Unit,
    onOpenPerson: ((ActionPlan?) -> Unit)? = null,
    onDone: ((ActionPlan?) -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val extra = LocalSarvakColors.current
    val keyboard = LocalSoftwareKeyboardController.current
    val entry = form.item?.entry
    val now = remember { System.currentTimeMillis() }
    val start = remember {
        ActionPlan(
            entry?.content ?: form.text, form.lane, owner ?: people.firstOrNull { it.uuid == entry?.contactUuid }, entry?.let { FollowUps.dueOf(it) },
            entry?.priority ?: 0, entry?.repeatRule.orEmpty(), ActionSubtaskCodec.decode(entry?.subtasksJson)
        )
    }
    var plan by remember { mutableStateOf(start) }
    var step by remember { mutableStateOf(ActionStep.MAIN) }
    var fresh by remember { mutableStateOf(entry == null) }
    fun result(): ActionPlan? = plan.copy(text = plan.text.trim()).takeIf { it.text.isNotEmpty() && (entry == null || it != start) }
    fun go(next: ActionStep) { keyboard?.hide(); fresh = false; step = next }
    fun set(next: ActionPlan) { plan = next; step = ActionStep.MAIN }

    GlassCard(onLeave = {
        when (step) {
            ActionStep.MAIN -> onClose(result()?.copy(sms = false))
            ActionStep.PRIORITY, ActionStep.REPEAT, ActionStep.STEPS -> step = ActionStep.MORE
            else -> step = ActionStep.MAIN
        }
    }) {
        when (step) {
            ActionStep.MAIN -> {
                CardHeader(iconOf(plan.lane), ActionLanes.title(plan.lane, plan.contact?.name), "ستون") { go(ActionStep.LANE) }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (onDone != null) Box(Modifier.size(40.dp).clip(CircleShape).clickable { onDone(result()) }.semantics { contentDescription = "ثبت نتیجه" }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(25.dp).border(1.5.dp, Color(0xFFB4B4BA), CircleShape))
                    }
                    CardField(plan.text, "چه کاری؟", "متن اقدام", Modifier.weight(1f), big = true, maxLines = 5, autofocus = fresh, onDone = { onClose(result()) }) { plan = plan.copy(text = it) }
                }
                CardTools(enabled = plan.text.isNotBlank(), onDone = { onClose(result()) }) {
                    CardTool(Icons.Outlined.CalendarMonth, "موعد", plan.due?.let { shortDay(it, now) }) { go(ActionStep.DUE) }
                    if (owner == null) CardTool(NotesGlyphs.People, "مخاطب", plan.contact?.name) { go(ActionStep.PERSON) }
                    CardTool(Icons.Rounded.MoreHoriz, "بیشتر", on = plan.priority > 0 || plan.repeat.isNotEmpty() || plan.steps.isNotEmpty() || plan.sms) { go(ActionStep.MORE) }
                }
            }
            ActionStep.DUE -> DueStep(plan.due, "کی یادآوری شود؟") { set(plan.copy(due = it)) }
            ActionStep.PERSON -> PersonStep(people, plan.contact, if (plan.lane == ActionLane.GIVEN) "به چه کسی سپرده‌اید؟" else "با چه کسی؟") { set(plan.copy(contact = it)) }
            ActionStep.LANE -> {
                CardQuestion("در کدام ستون؟")
                CardPills(ActionLane.entries.map { it.label }, plan.lane.ordinal) { set(plan.copy(lane = ActionLane.entries[it])) }
            }
            ActionStep.PRIORITY -> {
                CardQuestion("اولویت")
                CardPills(ActionPriority.entries.map { it.label }, ActionPriority.fromLevel(plan.priority).ordinal) { set(plan.copy(priority = ActionPriority.entries[it].level)) }
            }
            ActionStep.REPEAT -> {
                CardQuestion("تکرار")
                CardPills(ActionRepeat.entries.map { it.label }, ActionRepeat.fromKey(plan.repeat).ordinal) { set(plan.copy(repeat = ActionRepeat.entries[it].key)) }
            }
            ActionStep.STEPS -> StepsStep(plan.steps, { plan = plan.copy(steps = it) }) { step = ActionStep.MAIN }
            ActionStep.MORE -> Column {
                CardLink("مرحله‌ها", plan.steps.size.takeIf { it > 0 }?.let { PersianDate.toPersianDigits(it.toString()) }) { step = ActionStep.STEPS }
                CardLink("اولویت", ActionPriority.fromLevel(plan.priority).label.takeIf { plan.priority > 0 }) { step = ActionStep.PRIORITY }
                CardLink("تکرار", ActionRepeat.fromKey(plan.repeat).label.takeIf { plan.repeat.isNotEmpty() }) { step = ActionStep.REPEAT }
                if (entry == null && !plan.contact?.phone.isNullOrBlank()) CardLink("فرستادن با پیامک", if (plan.sms) "روشن" else null) { set(plan.copy(sms = !plan.sms)) }
                if (onOpenPerson != null) CardLink("صفحه‌ی ${form.item?.contactName}") { onOpenPerson(result()) }
                if (onDelete != null) CardLink("حذف", color = extra.red, onClick = onDelete)
            }
        }
    }
}

@Composable
private fun StepsStep(steps: List<ActionSubtask>, onChange: (List<ActionSubtask>) -> Unit, onDone: () -> Unit) {
    val extra = LocalSarvakColors.current
    var draft by remember { mutableStateOf("") }
    val latest by rememberUpdatedState(steps)
    fun add() { val t = draft.trim(); if (t.isNotEmpty()) { draft = ""; onChange(latest + ActionSubtask(text = t)) } }
    DisposableEffect(Unit) { onDispose { add() } }
    CardQuestion("مرحله‌ها")
    if (steps.isNotEmpty()) Column {
        steps.forEach { s ->
            Row(Modifier.fillMaxWidth().heightIn(min = 44.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).clickable { onChange(steps.map { if (it.id == s.id) it.copy(done = !it.done) else it }) }.semantics { contentDescription = "انجام ${s.text}" }, contentAlignment = Alignment.Center) {
                    Box(Modifier.size(21.dp).clip(CircleShape).background(if (s.done) extra.note else Color.Transparent).border(1.5.dp, if (s.done) extra.note else Color(0xFFB4B4BA), CircleShape))
                }
                Text(s.text, fontSize = 16.sp, lineHeight = 24.sp, color = if (s.done) extra.mutedText else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                Box(Modifier.size(40.dp).clip(CircleShape).clickable { onChange(steps.filterNot { it.id == s.id }) }.semantics { contentDescription = "برداشتن ${s.text}" }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
    CardField(draft, "مرحله‌ی بعدی…", "مرحله‌ی تازه", autofocus = true, onDone = { add() }) { draft = it }
    CardTools(enabled = true, onDone = { add(); onDone() }) { }
}

@Composable
fun PersonStep(people: List<ContactEntity>, chosen: ContactEntity?, question: String, onPick: (ContactEntity?) -> Unit) {
    val extra = LocalSarvakColors.current
    var query by remember { mutableStateOf("") }
    CardField(query, question, "جست‌وجوی مخاطب", autofocus = true) { query = it }
    val found = people.filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }.take(4)
    Column {
        found.forEach { p ->
            Row(Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(14.dp)).clickable { onPick(p) }.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                ContactAvatar(name = p.name, colorIndex = p.avatarColor, size = 30.dp, photoUri = p.avatarUri)
                Text(p.name, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 12.dp))
            }
        }
        if (found.isEmpty()) CardQuestion("کسی با این نام نیست.")
        if (chosen != null) CardLink("بدون مخاطب", color = extra.mutedText) { onPick(null) }
    }
}

