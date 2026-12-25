package ir.sarvak.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalConfiguration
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

data class MeetingDraft(val topic: String, val at: Long, val remind: Boolean, val sendSms: Boolean)

/** انتخاب روز و ساعت جلسه. [initialAt] خالی یعنی جلسه‌ی تازه. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingSheet(
    initialAt: Long?,
    initialTopic: String,
    initialRemind: Boolean,
    canSms: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (MeetingDraft) -> Unit
) {
    val extra = LocalSarvakColors.current
    val now = remember { System.currentTimeMillis() }
    var at by remember { mutableLongStateOf(initialAt ?: Meeting.defaultTime(now)) }
    var topic by remember { mutableStateOf(initialTopic) }
    var remind by remember { mutableStateOf(initialRemind) }
    var sendSms by remember { mutableStateOf(false) }
    val isPast = at <= now
    val scroll = rememberScrollState()
    // متن پیامک پایین برگه باز می‌شود؛ آن را به دید بیاور
    LaunchedEffect(sendSms) { if (sendSms) { withFrameNanos { }; withFrameNanos { }; scroll.animateScrollTo(scroll.maxValue) } }

    fun setTime(field: Int, value: Int) {
        at = Calendar.getInstance().apply { timeInMillis = at; set(field, value) }.timeInMillis
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = extra.groupedBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(Modifier.fillMaxWidth().heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.86f).dp).imePadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text("انصراف", fontSize = 16.sp, color = extra.mutedText) }
                Text("جلسه", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                TextButton(enabled = !isPast, onClick = { onConfirm(MeetingDraft(topic.trim(), at, remind, sendSms)) }) {
                    Text("ثبت", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = if (isPast) extra.mutedText.copy(alpha = 0.5f) else extra.noteText)
                }
            }
            Column(
                Modifier.verticalScroll(scroll).padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HubCard {
                    // تقویم شمسی مثل تقویم کاغذی از راست خوانده می‌شود
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        JalaliMonth(selected = at, today = now) { day ->
                            val time = Calendar.getInstance().apply { timeInMillis = at }
                            at = Calendar.getInstance().apply {
                                timeInMillis = day
                                set(Calendar.HOUR_OF_DAY, time.get(Calendar.HOUR_OF_DAY))
                                set(Calendar.MINUTE, time.get(Calendar.MINUTE))
                            }.timeInMillis
                        }
                    }
                }
                HubCard {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ساعت", fontSize = 17.sp, lineHeight = 24.sp)
                            Text(
                                if (isPast) "این زمان گذشته است" else Meeting.dayLabel(at),
                                fontSize = 14.sp, color = if (isPast) extra.red else extra.mutedText
                            )
                        }
                        val cal = Calendar.getInstance().apply { timeInMillis = at }
                        // دقیقه فقط مضرب ۵ است، پس دقیقه‌ی ذخیره‌شده‌ی دیگر تا وقتی چرخ نچرخد دست نمی‌خورد
                        TimeWheel("ساعت جلسه", 24, 1, cal.get(Calendar.HOUR_OF_DAY)) { setTime(Calendar.HOUR_OF_DAY, it) }
                        Text(":", fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                        TimeWheel("دقیقه‌ی جلسه", 12, 5, cal.get(Calendar.MINUTE)) { setTime(Calendar.MINUTE, it) }
                    }
                }
                HubCard {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp)) {
                        if (topic.isEmpty()) Text("موضوع (اختیاری)", fontSize = 17.sp, lineHeight = 24.sp, color = extra.mutedText)
                        BasicTextField(
                            value = topic, onValueChange = { topic = it.replace('\n', ' ') }, maxLines = 2,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(extra.note), modifier = Modifier.fillMaxWidth()
                        )
                    }
                    InsetLine()
                    SwitchLine("یادآوری یک ساعت قبل", remind) { remind = it }
                    if (canSms) {
                        InsetLine()
                        SwitchLine("خبر دادن با پیامک", sendSms) { sendSms = it }
                        if (sendSms) Text(
                            Meeting.smsText(at, topic), fontSize = 15.sp, lineHeight = 24.sp, color = extra.mutedText,
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsetLine() {
    androidx.compose.material3.HorizontalDivider(thickness = 0.5.dp, color = LocalSarvakColors.current.hairline, modifier = Modifier.padding(start = 16.dp))
}

@Composable
private fun SwitchLine(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 17.sp, modifier = Modifier.weight(1f))
        Switch(checked, onChange, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LocalSarvakColors.current.feedback), modifier = Modifier.semantics { contentDescription = label })
    }
}

/** ماه شمسی با هفته‌ای که از شنبه شروع می‌شود. */
@Composable
private fun JalaliMonth(selected: Long, today: Long, onPick: (Long) -> Unit) {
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
                                        isSelected -> Color.White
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
private fun TimeWheel(label: String, count: Int, step: Int, value: Int, onChange: (Int) -> Unit) {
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
