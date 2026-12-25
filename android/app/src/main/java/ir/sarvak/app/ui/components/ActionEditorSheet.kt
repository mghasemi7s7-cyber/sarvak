package ir.sarvak.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.sarvak.app.data.model.ActionPriority
import ir.sarvak.app.data.model.ActionRepeat
import ir.sarvak.app.data.model.ActionSubtask
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.PersianDate
import java.util.Calendar
import java.util.UUID

data class ActionDraft(
    val content: String,
    val dueAt: Long?,
    val reminderAt: Long?,
    val priority: Int,
    val repeatRule: String,
    val subtasks: List<ActionSubtask>,
    val sendSms: Boolean
)

fun priorityColor(level: Int): Color = when (level) {
    3 -> Color(0xFFFF3B30)
    2 -> Color(0xFFFF9500)
    1 -> Color(0xFF007AFF)
    else -> Color(0xFF007AFF)
}

fun buildDueMillis(daysFromToday: Int, hour: Int, minute: Int = 0): Long {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysFromToday)
    cal.set(Calendar.HOUR_OF_DAY, hour)
    cal.set(Calendar.MINUTE, minute)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

/**
 * پنجره جمع‌وجور و شناور (غیر تمام‌صفحه) برای ثبت و ویرایش «اقدام»
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionEditorSheet(
    title: String,
    initialContent: String,
    initialDueAt: Long?,
    initialReminderAt: Long? = initialDueAt,
    initialPriority: Int,
    initialRepeatRule: String,
    initialSubtasks: List<ActionSubtask>,
    showSmsToggle: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (ActionDraft) -> Unit
) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)
    val haptics = LocalHapticFeedback.current
    val maxHeightDp = (LocalConfiguration.current.screenHeightDp * 0.78f).dp

    var text by remember { mutableStateOf(initialContent) }
    var hasDue by remember { mutableStateOf(initialDueAt != null) }
    var dueMillis by remember { mutableStateOf(initialDueAt ?: initialReminderAt ?: buildDueMillis(0, 18, 0)) }
    var enableReminder by remember { mutableStateOf(initialReminderAt != null) }
    var priority by remember { mutableIntStateOf(initialPriority.coerceIn(0, 3)) }
    var repeatRule by remember { mutableStateOf(initialRepeatRule) }
    var sendSms by remember { mutableStateOf(false) }
    var newSubtaskText by remember { mutableStateOf("") }
    val subtasks = remember { mutableStateListOf<ActionSubtask>().apply { addAll(initialSubtasks) } }

    fun adjustDue(field: Int, amount: Int) {
        val cal = Calendar.getInstance().apply { timeInMillis = dueMillis }
        cal.add(field, amount)
        dueMillis = cal.timeInMillis
        hasDue = true
    }

    fun setHourMinute(hour: Int, minute: Int) {
        val cal = Calendar.getInstance().apply { timeInMillis = dueMillis }
        cal.set(Calendar.HOUR_OF_DAY, hour)
        cal.set(Calendar.MINUTE, minute)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        dueMillis = cal.timeInMillis
        hasDue = true
    }

    fun addSubtask() {
        val cleaned = newSubtaskText.trim()
        if (cleaned.isNotEmpty()) {
            subtasks.add(ActionSubtask(id = UUID.randomUUID().toString(), text = cleaned, done = false))
            newSubtaskText = ""
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    var section by remember { mutableStateOf("") }
    val pColor = extra.note
    @Composable fun disclosure(key: String, label: String, summary: String, icon: ImageVector) {
        Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).iosPressClickable {
            section = if (section == key) "" else key
        }.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, null, Modifier.size(19.dp), tint = extra.mutedText)
            Text(label, Modifier.weight(1f), fontFamily = Vazirmatn, fontSize = 15.sp)
            Text(summary, fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
            Icon(if (section == key) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, Modifier.size(17.dp), tint = extra.mutedText)
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = extra.groupedBg,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().heightIn(max = maxHeightDp).padding(bottom = 14.dp)) {
                // هدر فشرده
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("انصراف", fontFamily = Vazirmatn, color = extra.mutedText)
                    }
                    Text(title, fontFamily = Vazirmatn, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Button(
                        onClick = {
                            addSubtask()
                            val finalDue = if (hasDue) dueMillis else null
                            onConfirm(
                                ActionDraft(
                                    content = text.trim(),
                                    dueAt = finalDue,
                                    reminderAt = if (!enableReminder) null else if (finalDue == initialDueAt && initialReminderAt != null) initialReminderAt else finalDue,
                                    priority = priority,
                                    repeatRule = repeatRule,
                                    subtasks = subtasks.toList(),
                                    sendSms = sendSms
                                )
                            )
                        },
                        enabled = text.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = pColor),
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text("ثبت", fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // عنوان اقدام
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.Top) {
                            Box(modifier = Modifier.padding(top = 3.dp).size(20.dp).clip(CircleShape).border(2.dp, pColor, CircleShape))
                            Spacer(Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (text.isEmpty()) {
                                    Text("چه اقدامی باید انجام شود؟", fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.mutedText)
                                }
                                BasicTextField(
                                    value = text,
                                    onValueChange = { text = it },
                                    maxLines = 3,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = Vazirmatn, fontSize = 15.sp, fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(pColor),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp)) {
                        Column {
                            disclosure("time", "موعد و یادآوری", if (hasDue) PersianDate.formatShortDate(dueMillis) + " · " + PersianDate.formatTime(dueMillis) else "بدون موعد", Icons.Rounded.Schedule)
                            androidx.compose.animation.AnimatedVisibility(visible = section == "time") {
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF007AFF)), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                    Column {
                                        Text("موعد و یادآوری (اعلان)", fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            text = if (hasDue) "${PersianDate.formatShortDate(dueMillis)} · ساعت ${PersianDate.formatTime(dueMillis)}" else "بدون تاریخ مشخص",
                                            fontFamily = Vazirmatn, fontSize = 11.5.sp,
                                            color = if (hasDue) extra.action else extra.mutedText
                                        )
                                    }
                                }
                                Switch(
                                    checked = hasDue,
                                    onCheckedChange = { hasDue = it; if (it) enableReminder = true },
                                    colors = SwitchDefaults.colors(checkedTrackColor = extra.action)
                                )
                            }

                            val todayMs = remember { buildDueMillis(0, 18, 0) }
                            val tomorrowMs = remember { buildDueMillis(1, 10, 0) }
                            val threeDaysMs = remember { buildDueMillis(3, 10, 0) }
                            val nextWeekMs = remember { buildDueMillis(7, 10, 0) }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item { QuickDatePill("امروز", Icons.Rounded.WbSunny, Color(0xFF34C759), hasDue && isSameJalaliDay(dueMillis, todayMs)) { dueMillis = todayMs; hasDue = true; enableReminder = true } }
                                item { QuickDatePill("فردا", Icons.Rounded.WbTwilight, Color(0xFFFF9500), hasDue && isSameJalaliDay(dueMillis, tomorrowMs)) { dueMillis = tomorrowMs; hasDue = true; enableReminder = true } }
                                item { QuickDatePill("۳ روز دیگر", Icons.Rounded.Today, Color(0xFF007AFF), hasDue && isSameJalaliDay(dueMillis, threeDaysMs)) { dueMillis = threeDaysMs; hasDue = true; enableReminder = true } }
                                item { QuickDatePill("هفته بعد", Icons.Rounded.DateRange, Color(0xFFAF52DE), hasDue && isSameJalaliDay(dueMillis, nextWeekMs)) { dueMillis = nextWeekMs; hasDue = true; enableReminder = true } }
                            }

                            if (hasDue) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        MiniStepPill("-۱ روز") { adjustDue(Calendar.DAY_OF_YEAR, -1) }
                                        MiniStepPill("+۱ روز") { adjustDue(Calendar.DAY_OF_YEAR, 1) }
                                        MiniStepPill("+۱ هفته") { adjustDue(Calendar.DAY_OF_YEAR, 7) }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("اعلان", fontFamily = Vazirmatn, fontSize = 11.5.sp, color = extra.mutedText)
                                        Switch(checked = enableReminder, onCheckedChange = { enableReminder = it }, colors = SwitchDefaults.colors(checkedTrackColor = extra.sms))
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = extra.action, modifier = Modifier.size(15.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val presets = listOf(9 to "۰۹:۰۰", 12 to "۱۲:۰۰", 15 to "۱۵:۰۰", 18 to "۱۸:۰۰", 20 to "۲۰:۰۰")
                                        items(presets) { (h, lbl) ->
                                            val curH = Calendar.getInstance().apply { timeInMillis = dueMillis }.get(Calendar.HOUR_OF_DAY)
                                            val active = curH == h
                                            Box(
                                                modifier = Modifier
                                                    .height(28.dp)
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(if (active) extra.action else extra.searchBg)
                                                    .iosPressScale { setHourMinute(h, 0) }
                                                    .padding(horizontal = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(lbl, fontFamily = Vazirmatn, fontSize = 11.5.sp, color = if (active) Color.White else extra.bodyText)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                            }
                            HorizontalDivider(color = extra.hairline, thickness = 0.5.dp)
                            disclosure("options", "اولویت و تکرار", listOfNotNull(
                                if (priority > 0) ActionPriority.fromLevel(priority).label else null,
                                if (repeatRule.isNotBlank()) ActionRepeat.fromKey(repeatRule).label else null
                            ).joinToString(" · "), Icons.Rounded.Flag)
                            androidx.compose.animation.AnimatedVisibility(visible = section == "options") {
                                Column {
                    // اولویت لغزنده
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Flag, contentDescription = null, tint = pColor, modifier = Modifier.size(17.dp))
                                Text("اولویت", fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                            val priorities = ActionPriority.entries
                            val track = if (isDark) Color(0xFF2C2C2E) else Color(0x14767680)
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(track).padding(3.dp)) {
                                val segW = maxWidth / priorities.size
                                val offsetX by animateDpAsState(segW * priority, spring(dampingRatio = 0.80f, stiffness = 420f), label = "prioSlide")
                                val activeBg by animateColorAsState(
                                    if (priority == 0) (if (isDark) Color(0xFF48484A) else Color.White) else priorityColor(priority).copy(alpha = 0.16f),
                                    tween(180), label = "prioBg"
                                )
                                Box(modifier = Modifier.offset(x = offsetX).width(segW).height(34.dp).clip(RoundedCornerShape(9.dp)).background(activeBg))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    priorities.forEach { p ->
                                        val isSel = p.level == priority
                                        val fg = if (isSel) (if (p.level == 0) MaterialTheme.colorScheme.onSurface else priorityColor(p.level)) else extra.mutedText
                                        Row(
                                            modifier = Modifier
                                                .weight(1f).height(34.dp).clip(RoundedCornerShape(9.dp))
                                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    priority = p.level
                                                },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            if (p.level > 0) {
                                                Icon(Icons.Rounded.Flag, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
                                                Spacer(Modifier.width(2.dp))
                                            }
                                            Text(p.label, fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, color = fg)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // تکرار
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Repeat, contentDescription = null, tint = Color(0xFFAF52DE), modifier = Modifier.size(18.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(ActionRepeat.entries) { r ->
                                    val active = repeatRule == r.key
                                    Box(
                                        modifier = Modifier
                                            .height(30.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (active) Color(0xFFAF52DE) else extra.searchBg)
                                            .iosPressScale { repeatRule = r.key }
                                            .padding(horizontal = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(r.label, fontFamily = Vazirmatn, fontSize = 12.sp, color = if (active) Color.White else extra.bodyText)
                                    }
                                }
                            }
                        }
                    }
                                }
                            }
                            HorizontalDivider(color = extra.hairline, thickness = 0.5.dp)
                            disclosure("steps", "زیرمراحل", if (subtasks.isEmpty()) "" else PersianDate.toPersianDigits(subtasks.size.toString()), Icons.Rounded.Checklist)
                            androidx.compose.animation.AnimatedVisibility(visible = section == "steps") {
                    // زیرمراحل
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("زیرمراحل (${PersianDate.toPersianDigits(subtasks.size.toString())})", fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            subtasks.forEachIndexed { idx, s ->
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (s.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (s.done) extra.sms else extra.mutedText,
                                        modifier = Modifier.size(18.dp).clickable { subtasks[idx] = s.copy(done = !s.done) }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        s.text, fontFamily = Vazirmatn, fontSize = 13.sp,
                                        textDecoration = if (s.done) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (s.done) extra.mutedText else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(16.dp).clickable { subtasks.removeAt(idx) })
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(extra.searchBg).padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (newSubtaskText.isEmpty()) Text("افزودن مرحله جدید...", fontFamily = Vazirmatn, fontSize = 12.5.sp, color = extra.mutedText)
                                    BasicTextField(
                                        value = newSubtaskText, onValueChange = { newSubtaskText = it }, singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = { addSubtask() }),
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                        cursorBrush = SolidColor(extra.action),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Box(
                                    modifier = Modifier.size(26.dp).clip(CircleShape).background(if (newSubtaskText.isNotBlank()) extra.action else extra.mutedText.copy(alpha = 0.25f)).clickable(enabled = newSubtaskText.isNotBlank()) { addSubtask() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                            }
                        }
                    }
                    if (showSmsToggle) {
                        Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms, modifier = Modifier.size(18.dp))
                                    Text("ارسال به پیامک پس از ثبت", fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                                }
                                Switch(checked = sendSms, onCheckedChange = { sendSms = it }, colors = SwitchDefaults.colors(checkedTrackColor = extra.sms))
                            }
                        }
                    }
                }
            }

    }
}

@Composable
internal fun QuickDatePill(label: String, icon: ImageVector, tint: Color, selected: Boolean, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) tint.copy(alpha = 0.16f) else extra.searchBg)
            .then(if (selected) Modifier.border(1.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(999.dp)) else Modifier)
            .iosPressScale(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(label, fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) tint else extra.bodyText)
    }
}

@Composable
internal fun MiniStepPill(label: String, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Box(
        modifier = Modifier.height(27.dp).clip(RoundedCornerShape(999.dp)).background(extra.searchBg).iosPressScale(onClick = onClick).padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontFamily = Vazirmatn, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = extra.bodyText)
    }
}

internal fun isSameJalaliDay(a: Long, b: Long): Boolean =
    PersianDate.fromMillis(a) == PersianDate.fromMillis(b)
