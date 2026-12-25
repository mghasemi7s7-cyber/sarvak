package ir.sarvak.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.OkrData
import ir.sarvak.app.data.model.OkrKeyResult
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.OkrCodec
import ir.sarvak.app.util.PersianDate

/** نوشته‌ی خوانا روی زرد برنامه در هر دو حالت روشن و تاریک. */
@Composable
fun onAccent(): Color = if (LocalSarvakColors.current.note.luminance() > 0.6f) Color.Black else Color.White

/**
 * قاب مشترک برگه‌ها: عنوان بالا، دکمه‌ی اصلی بزرگ و همیشه پیدا در پایین (بالای کیبورد).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetFrame(
    title: String,
    action: String,
    enabled: Boolean = true,
    scroll: ScrollState = rememberScrollState(),
    cancel: Boolean = true,
    onDismiss: () -> Unit,
    onAction: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val extra = LocalSarvakColors.current
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = extra.groupedBg, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().heightIn(max = (LocalConfiguration.current.screenHeightDp * 0.86f).dp).imePadding()) {
            Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                if (cancel) TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterStart)) { Text("انصراف", fontSize = 16.sp, color = extra.mutedText) }
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 84.dp))
            }
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(scroll).padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
            Box(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 14.dp).height(52.dp)
                    .clip(RoundedCornerShape(999.dp)).background(if (enabled) extra.note else extra.searchBg)
                    .clickable(enabled = enabled, onClick = onAction),
                contentAlignment = Alignment.Center
            ) { Text(action, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = if (enabled) onAccent() else extra.mutedText) }
        }
    }
}

/**
 * ثبت OKR در دو قدم: هدف، بعد نشانه‌های رسیدن به آن. فقط قدم اول لازم است.
 */
@Composable
fun GoalSheet(
    title: String,
    isNew: Boolean,
    initialObjective: String,
    initialData: OkrData = OkrData(),
    initialReminderAt: Long? = null,
    onDismiss: () -> Unit,
    onConfirm: (objective: String, okrData: OkrData, reminderAt: Long?) -> Unit
) {
    val extra = LocalSarvakColors.current
    val periods = remember { (OkrCodec.upcomingPeriods(System.currentTimeMillis()) + if (isNew) emptyList() else listOf(initialData.period)).filter { it.isNotBlank() }.distinct() }
    var objective by remember { mutableStateOf(initialObjective) }
    var period by remember { mutableStateOf(if (isNew) periods.first() else initialData.period.ifBlank { periods.first() }) }
    val results = remember { mutableStateListOf<OkrKeyResult>().apply { if (!isNew) addAll(initialData.keyResults) } }
    var draft by remember { mutableStateOf("") }
    var missing by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var hasReminder by remember { mutableStateOf(initialReminderAt != null) }
    var reminderAt by remember { mutableStateOf(initialReminderAt ?: buildDueMillis(7, 10, 0)) }
    val objectiveFocus = remember { FocusRequester() }

    fun addDraft() {
        val text = draft.trim()
        if (text.isNotEmpty()) { results.add(OkrKeyResult(title = text)); draft = "" }
    }
    LaunchedEffect(Unit) { if (isNew) { withFrameNanos { }; withFrameNanos { }; runCatching { objectiveFocus.requestFocus() } } }

    SheetFrame(
        title = title,
        action = "ثبت",
        onDismiss = onDismiss,
        onAction = {
            if (objective.isBlank()) { missing = true; runCatching { objectiveFocus.requestFocus() } }
            else {
                // نتیجه‌ای که نوشته شده ولی «+» آن زده نشده هم ثبت شود
                addDraft()
                onConfirm(objective.trim(), OkrData(period = period, keyResults = results.toList()), if (hasReminder) reminderAt else null)
            }
        }
    ) {
        HubCard {
            Question("می‌خواهید به چه برسید؟", if (missing && objective.isBlank()) "اول این را بنویسید" else null)
            LineField(objective, "مثلاً: رضایت خانواده‌ها بیشتر شود", Modifier.focusRequester(objectiveFocus), singleLine = false) { objective = it }
        }
        AnimatedVisibility(visible = objective.isNotBlank() || results.isNotEmpty()) {
            HubCard {
                Question("از کجا بفهمیم رسیده‌ایم؟", null, "اختیاری")
                results.forEachIndexed { i, kr ->
                    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(kr.title, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.weight(1f))
                            if (!isNew) Text("${PersianDate.toPersianDigits(kr.progress.toString())}٪", fontSize = 14.sp, color = extra.mutedText)
                            Box(Modifier.size(44.dp).clip(CircleShape).clickable { results.removeAt(i) }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, contentDescription = "برداشتن ${kr.title}", tint = extra.mutedText, modifier = Modifier.size(17.dp))
                            }
                        }
                        // تازه‌ها از صفر شروع می‌شوند؛ پیشرفت را بعداً در ویرایش جلو می‌برند
                        if (!isNew) Slider(
                            value = kr.progress.toFloat(), onValueChange = { results[i] = kr.copy(progress = it.toInt()) }, valueRange = 0f..100f,
                            colors = SliderDefaults.colors(thumbColor = extra.note, activeTrackColor = extra.note, inactiveTrackColor = extra.mutedText.copy(alpha = 0.22f)),
                            modifier = Modifier.height(30.dp).padding(end = 12.dp)
                        )
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 16.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LineField(draft, if (results.isEmpty()) "مثلاً: ماهی یک نظرسنجی" else "یکی دیگر…", Modifier, Modifier.weight(1f), onDone = { addDraft() }) { draft = it }
                    if (draft.isNotBlank()) Box(Modifier.padding(end = 10.dp).size(44.dp).clip(CircleShape).clickable { addDraft() }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "افزودن نتیجه", tint = extra.note, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
        HubCard {
            Row(Modifier.fillMaxWidth().clickable { showTime = !showTime }.height(54.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("زمان", fontSize = 17.sp, modifier = Modifier.weight(1f))
                Text(if (hasReminder) "$period · با یادآوری" else period, fontSize = 15.sp, color = extra.mutedText)
            }
            if (showTime) {
                LazyRow(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(periods) { p ->
                        val active = p == period
                        Box(
                            Modifier.height(36.dp).clip(RoundedCornerShape(999.dp)).background(if (active) extra.note else extra.searchBg).clickable { period = p }.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(p, fontSize = 14.sp, color = if (active) onAccent() else MaterialTheme.colorScheme.onSurface) }
                    }
                }
                CompactReminderCard(hasReminder, reminderAt, extra.note, { hasReminder = it }) { reminderAt = it; hasReminder = true }
            }
        }
    }
}

@Composable
private fun Question(text: String, error: String?, note: String? = null) {
    val extra = LocalSarvakColors.current
    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium, color = extra.mutedText, modifier = Modifier.weight(1f))
        if (error != null) Text(error, fontSize = 14.sp, color = extra.red) else if (note != null) Text(note, fontSize = 13.sp, color = extra.mutedText)
    }
}

@Composable
private fun LineField(
    value: String, hint: String, field: Modifier, modifier: Modifier = Modifier, singleLine: Boolean = true,
    onDone: (() -> Unit)? = null, onChange: (String) -> Unit
) {
    Box(modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 15.dp)) {
        if (value.isEmpty()) Text(hint, fontSize = 17.sp, lineHeight = 26.sp, color = LocalSarvakColors.current.mutedText.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = singleLine, maxLines = if (singleLine) 1 else 3,
            keyboardOptions = if (onDone != null) KeyboardOptions(imeAction = ImeAction.Done) else KeyboardOptions.Default,
            keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 26.sp, color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(LocalSarvakColors.current.note), modifier = field.fillMaxWidth()
        )
    }
}
