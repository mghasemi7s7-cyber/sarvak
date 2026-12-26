package ir.sarvak.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.CalendarMonth
import ir.sarvak.app.util.FollowUps
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.ui.text.style.TextOverflow
import ir.sarvak.app.data.model.ContactEntity
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.Meeting
import ir.sarvak.app.util.PersianDate
import java.util.Calendar
import kotlinx.coroutines.launch

data class MeetingDraft(val topic: String, val at: Long, val remind: Boolean, val sendSms: Boolean, val contact: ContactEntity? = null)

private enum class MeetingStep { MAIN, DAY, TIME, PERSON, MORE }

/**
 * موضوع جلسه، با روز و ساعت جلوی چشم. [initialAt] خالی یعنی جلسه‌ی تازه.
 * [people] فقط وقتی داده می‌شود که از صفحه‌ی جلسه‌ها آمده باشیم؛ آن‌جا مخاطب اختیاری است.
 */
@Composable
fun MeetingCard(
    isNew: Boolean,
    initialAt: Long?,
    initialTopic: String,
    initialRemind: Boolean,
    canSms: Boolean,
    people: List<ContactEntity>? = null,
    initialContact: ContactEntity? = null,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onConfirm: (MeetingDraft) -> Unit
) {
    val extra = LocalSarvakColors.current
    val keyboard = LocalSoftwareKeyboardController.current
    val now = remember { System.currentTimeMillis() }
    val start = remember { MeetingDraft(initialTopic, initialAt ?: Meeting.defaultTime(now), initialRemind, false, initialContact) }
    var draft by remember { mutableStateOf(start) }
    var step by remember { mutableStateOf(MeetingStep.MAIN) }
    var clock by remember { mutableLongStateOf(start.at) }
    var fresh by remember { mutableStateOf(isNew) }
    val smsReady = if (people == null) canSms else !draft.contact?.phone.isNullOrBlank()
    fun go(next: MeetingStep) { keyboard?.hide(); fresh = false; clock = draft.at; step = next }
    fun save(send: Boolean) = onConfirm(draft.copy(topic = draft.topic.trim(), sendSms = send && smsReady))

    // با لمس بیرون: ویرایش و جلسه‌ای که موضوع یا مخاطب گرفته می‌ماند؛ جلسه‌ی خالی ساخته نمی‌شود
    GlassCard(onLeave = {
        val touched = draft.copy(sendSms = false) != start && (!isNew || draft.topic != start.topic || draft.contact != start.contact)
        if (step != MeetingStep.MAIN) step = MeetingStep.MAIN else if (touched) save(false) else onDismiss()
    }) {
        when (step) {
            MeetingStep.MAIN -> {
                CardHeader(Icons.Outlined.CalendarMonth, "جلسه")
                CardField(draft.topic, "موضوع (اختیاری)", "موضوع جلسه", big = true, maxLines = 3, autofocus = fresh && people != null) { draft = draft.copy(topic = it.replace('\n', ' ')) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardTool(Icons.Outlined.CalendarMonth, "روز جلسه", if (draft.at >= FollowUps.startOfDay(now, 0) && draft.at < FollowUps.startOfDay(now, 2)) shortDay(draft.at, now) else Meeting.dayLabel(draft.at)) { go(MeetingStep.DAY) }
                    CardTool(Icons.Outlined.Schedule, "ساعت جلسه", PersianDate.formatTime(draft.at)) { go(MeetingStep.TIME) }
                }
                if (draft.sendSms && smsReady) Text(Meeting.smsText(draft.at, draft.topic), fontSize = 15.sp, lineHeight = 24.sp, color = extra.mutedText, modifier = Modifier.padding(horizontal = 4.dp))
                CardTools(enabled = true, onDone = { save(draft.sendSms) }) {
                    if (people != null) CardTool(NotesGlyphs.People, "مخاطب", draft.contact?.name) { go(MeetingStep.PERSON) }
                    CardTool(Icons.Outlined.NotificationsNone, "یادآوری", on = draft.remind) { go(MeetingStep.MORE) }
                    if (smsReady) CardTool(Icons.Outlined.Sms, "خبر دادن با پیامک", on = draft.sendSms) { draft = draft.copy(sendSms = !draft.sendSms) }
                    if (onDelete != null) CardTool(NotesGlyphs.Trash, "حذف جلسه", onClick = onDelete)
                }
            }
            // تقویم شمسی مثل تقویم کاغذی از راست خوانده می‌شود
            MeetingStep.DAY -> CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                JalaliMonth(selected = draft.at, today = now) { day ->
                    val time = Calendar.getInstance().apply { timeInMillis = draft.at }
                    val at = Calendar.getInstance().apply {
                        timeInMillis = day
                        set(Calendar.HOUR_OF_DAY, time.get(Calendar.HOUR_OF_DAY)); set(Calendar.MINUTE, time.get(Calendar.MINUTE))
                    }.timeInMillis
                    // امروز با ساعتی که گذشته، می‌شود نزدیک‌ترین ساعت ممکن
                    draft = draft.copy(at = if (at > now) at else Meeting.timeOn(FollowUps.startOfDay(now, 0), now))
                    step = MeetingStep.MAIN
                }
            }
            MeetingStep.TIME -> {
                CardQuestion(if (clock <= now) "این زمان گذشته است" else "چه ساعتی؟")
                TimeStep(clock) { clock = it }
                CardTools(enabled = clock > now, onDone = { draft = draft.copy(at = clock); step = MeetingStep.MAIN }) { }
            }
            MeetingStep.PERSON -> PersonStep(people.orEmpty(), draft.contact, "با چه کسی؟") { draft = draft.copy(contact = it); step = MeetingStep.MAIN }
            MeetingStep.MORE -> {
                CardQuestion("یک ساعت قبل خبر بدهد و سر وقت زنگ بزند؟")
                CardPills(listOf("بله", "نه"), if (draft.remind) 0 else 1) { draft = draft.copy(remind = it == 0); step = MeetingStep.MAIN }
            }
        }
    }
}

/** ماه شمسی با هفته‌ای که از شنبه شروع می‌شود. */
@Composable
internal fun JalaliMonth(selected: Long, today: Long, onPick: (Long) -> Unit) {
    val extra = LocalSarvakColors.current
    var first by remember { mutableLongStateOf(PersianDate.monthStart(selected)) }
    val days = remember(first) { PersianDate.monthDays(first) }
    val lead = remember(first) { Calendar.getInstance().apply { timeInMillis = first }.get(Calendar.DAY_OF_WEEK) % 7 }
    val todayDate = PersianDate.fromMillis(today)
    val selectedDate = PersianDate.fromMillis(selected)
    val isFirstMonth = days.first() <= PersianDate.monthStart(today)

    Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            MonthArrow(Icons.Rounded.ChevronRight, "ماه قبل", !isFirstMonth) { first = PersianDate.monthStart(first - 86_400_000L) }
            Text(
                PersianDate.formatDate(first).substringAfter(' '), fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
            )
            MonthArrow(Icons.Rounded.ChevronLeft, "ماه بعد", true) { first = PersianDate.monthStart(days.last() + 36 * 3_600_000L) }
        }
        Row(Modifier.fillMaxWidth()) {
            listOf("ش", "ی", "د", "س", "چ", "پ", "ج").forEach {
                Text(it, fontSize = 13.sp, color = extra.mutedText, textAlign = TextAlign.Center, modifier = Modifier.weight(1f).padding(vertical = 4.dp))
            }
        }
        (List<Long?>(lead) { null } + days).chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { i ->
                    val day = week.getOrNull(i)
                    Box(Modifier.weight(1f).height(42.dp), contentAlignment = Alignment.Center) {
                        if (day != null) {
                            val date = PersianDate.fromMillis(day)
                            val isSelected = date == selectedDate
                            val isToday = date == todayDate
                            val enabled = isToday || day > today
                            Box(
                                Modifier.size(40.dp).clip(CircleShape)
                                    .background(if (isSelected) extra.note else Color.Transparent)
                                    .clickable(enabled = enabled) { onPick(day) }
                                    .semantics { contentDescription = Meeting.dayLabel(day) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    PersianDate.toPersianDigits(date.day.toString()), fontSize = 17.sp,
                                    fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                                    color = when {
                                        isSelected -> onAccent()
                                        !enabled -> extra.mutedText.copy(alpha = 0.45f)
                                        isToday -> extra.noteText
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthArrow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Box(Modifier.size(44.dp).clip(CircleShape).clickable(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = if (enabled) extra.note else extra.mutedText.copy(alpha = 0.35f), modifier = Modifier.size(26.dp))
    }
}

private const val LOOPS = 200

/** چرخ عدد مثل انتخابگر ساعت iOS؛ با ضربه روی عدد کناری هم جابه‌جا می‌شود. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TimeWheel(label: String, count: Int, step: Int, value: Int, onChange: (Int) -> Unit) {
    val extra = LocalSarvakColors.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val start = remember { LOOPS / 2 * count + value / step }
    val state = rememberLazyListState(start)
    var centered by remember { mutableIntStateOf(start) }
    val change by rememberUpdatedState(onChange)
    LaunchedEffect(state) {
        snapshotFlow {
            val info = state.layoutInfo
            val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { kotlin.math.abs(it.offset + it.size / 2 - middle) }?.index
        }.collect { index ->
            if (index != null && index != centered) {
                centered = index
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                change(index % count * step)
            }
        }
    }
    Box(Modifier.width(62.dp).height(126.dp).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        Box(Modifier.width(52.dp).height(40.dp).background(extra.searchBg, RoundedCornerShape(10.dp)))
        LazyColumn(state = state, flingBehavior = rememberSnapFlingBehavior(state), contentPadding = PaddingValues(vertical = 42.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            items(LOOPS * count) { index ->
                val active = index == centered
                Box(
                    Modifier.fillMaxWidth().height(42.dp).clickable(remember { MutableInteractionSource() }, indication = null) { scope.launch { state.animateScrollToItem(index) } },
                    contentAlignment = Alignment.Center
                ) {
                    // دقیقه‌ی قدیمیِ غیرمضرب ۵ همان‌طور که هست دیده شود
                    val shown = if (active && index == start) value else index % count * step
                    Text(
                        PersianDate.toPersianDigits(shown.toString().padStart(2, '0')),
                        fontSize = if (active) 21.sp else 18.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) MaterialTheme.colorScheme.onSurface else extra.mutedText.copy(alpha = 0.55f)
                    )
                }
            }
        }
    }
}
