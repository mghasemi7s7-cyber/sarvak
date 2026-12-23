package ir.sarvak.app.ui.components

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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val priority: Int,
    val repeatRule: String,
    val subtasks: List<ActionSubtask>,
    val sendSms: Boolean
)

fun priorityColor(level: Int): Color = when (level) {
    3 -> Color(0xFFFF3B30) // فوری
    2 -> Color(0xFFFF9500) // متوسط
    1 -> Color(0xFF007AFF) // کم
    else -> Color(0xFF007AFF) // عادی اقدام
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionEditorSheet(
    title: String,
    initialContent: String,
    initialDueAt: Long?,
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
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var text by remember { mutableStateOf(initialContent) }
    var hasDue by remember { mutableStateOf(initialDueAt != null) }
    var dueMillis by remember {
        mutableStateOf(initialDueAt ?: buildDueMillis(daysFromToday = 0, hour = 18, minute = 0))
    }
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

    val pColor = priorityColor(priority)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = extra.groupedBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // هدر شیت
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onDismiss) {
                    Text("انصراف", fontFamily = Vazirmatn, color = extra.mutedText)
                }
                Text(
                    text = title,
                    fontFamily = Vazirmatn,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(
                    onClick = {
                        onConfirm(
                            ActionDraft(
                                content = text.trim(),
                                dueAt = if (hasDue) dueMillis else null,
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
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text("ثبت", fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // کارت عنوان اقدام
            Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .border(2.dp, pColor, CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (text.isEmpty()) {
                            Text(
                                "چه اقدامی باید انجام شود؟",
                                fontFamily = Vazirmatn,
                                fontSize = 16.sp,
                                color = extra.mutedText
                            )
                        }
                        BasicTextField(
                            value = text,
                            onValueChange = { text = it },
                            maxLines = 4,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = Vazirmatn,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(pColor),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // بخش زمان و موعد پیگیری (گرید ۲×۲ + ساعت‌های سریع)
            Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF007AFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("موعد پیگیری", fontFamily = Vazirmatn, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (hasDue) "${PersianDate.formatDate(dueMillis)} · ساعت ${PersianDate.formatTime(dueMillis)}" else "بدون تاریخ مشخص",
                                    fontFamily = Vazirmatn,
                                    fontSize = 12.sp,
                                    color = if (hasDue) extra.action else extra.mutedText
                                )
                            }
                        }
                        Switch(
                            checked = hasDue,
                            onCheckedChange = { hasDue = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = extra.action)
                        )
                    }

                    // ۴ گزینه سریع با آیکون و تاریخ واقعی شمسی
                    val todayMs = remember { buildDueMillis(0, 18, 0) }
                    val tomorrowMs = remember { buildDueMillis(1, 10, 0) }
                    val threeDaysMs = remember { buildDueMillis(3, 10, 0) }
                    val nextWeekMs = remember { buildDueMillis(7, 10, 0) }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuickDateTile("امروز", PersianDate.formatShortDate(todayMs), Icons.Rounded.WbSunny, Color(0xFF34C759), hasDue && isSameJalaliDay(dueMillis, todayMs), Modifier.weight(1f)) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dueMillis = buildDueMillis(0, 18, 0); hasDue = true
                            }
                            QuickDateTile("فردا", PersianDate.formatShortDate(tomorrowMs), Icons.Rounded.WbTwilight, Color(0xFFFF9500), hasDue && isSameJalaliDay(dueMillis, tomorrowMs), Modifier.weight(1f)) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dueMillis = buildDueMillis(1, 10, 0); hasDue = true
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuickDateTile("۳ روز دیگر", PersianDate.formatDate(threeDaysMs).substringBeforeLast(" "), Icons.Rounded.Today, Color(0xFF007AFF), hasDue && isSameJalaliDay(dueMillis, threeDaysMs), Modifier.weight(1f)) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dueMillis = buildDueMillis(3, 10, 0); hasDue = true
                            }
                            QuickDateTile("هفته بعد", PersianDate.formatDate(nextWeekMs).substringBeforeLast(" "), Icons.Rounded.DateRange, Color(0xFFAF52DE), hasDue && isSameJalaliDay(dueMillis, nextWeekMs), Modifier.weight(1f)) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                dueMillis = buildDueMillis(7, 10, 0); hasDue = true
                            }
                        }
                    }

                    if (hasDue) {
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                        // تنظیم دقیق روز
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("تغییر روز:", fontFamily = Vazirmatn, fontSize = 13.sp, color = extra.mutedText)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MiniStepPill("-۱ روز") { adjustDue(Calendar.DAY_OF_YEAR, -1) }
                                MiniStepPill("+۱ روز") { adjustDue(Calendar.DAY_OF_YEAR, 1) }
                                MiniStepPill("+۱ هفته") { adjustDue(Calendar.DAY_OF_YEAR, 7) }
                            }
                        }
                        // ساعت‌های سریع
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = extra.action, modifier = Modifier.size(16.dp))
                            Text("ساعت:", fontFamily = Vazirmatn, fontSize = 13.sp, color = extra.mutedText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val presets = listOf(9 to "۰۹:۰۰", 12 to "۱۲:۰۰", 15 to "۱۵:۰۰", 18 to "۱۸:۰۰", 20 to "۲۰:۰۰")
                                items(presets) { (h, lbl) ->
                                    val curH = Calendar.getInstance().apply { timeInMillis = dueMillis }.get(Calendar.HOUR_OF_DAY)
                                    val active = curH == h
                                    Box(
                                        modifier = Modifier
                                            .height(30.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (active) extra.action else extra.searchBg)
                                            .iosPressScale { setHourMinute(h, 0) }
                                            .padding(horizontal = 11.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(lbl, fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = if (active) Color.White else extra.bodyText)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // بخش اولویت (با پرچم رنگی و نوار لغزنده فنری)
            Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(pColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                        }
                        Text("اولویت اقدام", fontFamily = Vazirmatn, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                    val priorities = ActionPriority.entries
                    val track = if (isDark) Color(0xFF2C2C2E) else Color(0x14767680)
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(track).padding(3.dp)
                    ) {
                        val segW = maxWidth / priorities.size
                        val offsetX by animateDpAsState(
                            targetValue = segW * priority,
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f),
                            label = "prioSlide"
                        )
                        val activeBg by animateColorAsState(
                            targetValue = if (priority == 0) (if (isDark) Color(0xFF48484A) else Color.White) else priorityColor(priority).copy(alpha = 0.16f),
                            animationSpec = tween(180),
                            label = "prioBg"
                        )
                        Box(
                            modifier = Modifier
                                .offset(x = offsetX)
                                .width(segW)
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(activeBg)
                        )
                        Row(modifier = Modifier.fillMaxWidth()) {
                            priorities.forEach { p ->
                                val isSel = p.level == priority
                                val fg = if (isSel) {
                                    if (p.level == 0) MaterialTheme.colorScheme.onSurface else priorityColor(p.level)
                                } else extra.mutedText
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            priority = p.level
                                        },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (p.level > 0) {
                                        Icon(Icons.Rounded.Flag, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                    }
                                    Text(p.label, fontFamily = Vazirmatn, fontSize = 12.5.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, color = fg)
                                }
                            }
                        }
                    }
                }
            }

            // بخش تکرار (Repeat)
            Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFAF52DE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Repeat, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Text("تکرار خودکار", fontFamily = Vazirmatn, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ActionRepeat.entries) { r ->
                            val active = repeatRule == r.key
                            Box(
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) Color(0xFFAF52DE) else extra.searchBg)
                                    .iosPressScale { repeatRule = r.key }
                                    .padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(r.label, fontFamily = Vazirmatn, fontSize = 12.5.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium, color = if (active) Color.White else extra.bodyText)
                            }
                        }
                    }
                }
            }

            // بخش زیرمراحل / چک‌لیست اقدام
            Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "زیرمراحل اقدام (${PersianDate.toPersianDigits(subtasks.size.toString())})",
                        fontFamily = Vazirmatn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    subtasks.forEachIndexed { idx, s ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (s.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (s.done) extra.sms else extra.mutedText,
                                modifier = Modifier.size(20.dp).clickable {
                                    subtasks[idx] = s.copy(done = !s.done)
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = s.text,
                                fontFamily = Vazirmatn,
                                fontSize = 14.sp,
                                textDecoration = if (s.done) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (s.done) extra.mutedText else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "حذف مرحله",
                                tint = extra.mutedText,
                                modifier = Modifier.size(18.dp).clickable { subtasks.removeAt(idx) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(extra.searchBg)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (newSubtaskText.isEmpty()) {
                                Text("افزودن مرحله جدید (مثلاً ارسال پیش‌فاکتور)...", fontFamily = Vazirmatn, fontSize = 13.sp, color = extra.mutedText)
                            }
                            BasicTextField(
                                value = newSubtaskText,
                                onValueChange = { newSubtaskText = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { addSubtask() }),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(extra.action),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (newSubtaskText.isNotBlank()) extra.action else extra.mutedText.copy(alpha = 0.25f))
                                .clickable(enabled = newSubtaskText.isNotBlank()) { addSubtask() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "افزودن", tint = Color.White, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }

            if (showSmsToggle) {
                Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier.size(30.dp).clip(RoundedCornerShape(8.dp)).background(extra.sms),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Sms, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                            }
                            Text("آماده‌سازی پیامک برای مخاطب", fontFamily = Vazirmatn, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                        }
                        Switch(
                            checked = sendSms,
                            onCheckedChange = { sendSms = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = extra.sms)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickDateTile(
    label: String,
    dateHint: String,
    icon: ImageVector,
    tint: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) tint.copy(alpha = 0.14f) else extra.searchBg,
        animationSpec = tween(160),
        label = "qdBg"
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .then(if (selected) Modifier.border(1.2.dp, tint.copy(alpha = 0.6f), RoundedCornerShape(14.dp)) else Modifier)
            .iosPressScale(pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.size(28.dp).clip(CircleShape).background(tint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
        Column {
            Text(label, fontFamily = Vazirmatn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (selected) tint else MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(dateHint, fontFamily = Vazirmatn, fontSize = 11.sp, color = extra.mutedText, maxLines = 1)
        }
    }
}

@Composable
private fun MiniStepPill(label: String, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Box(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(extra.searchBg)
            .iosPressScale(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = extra.bodyText)
    }
}

private fun isSameJalaliDay(a: Long, b: Long): Boolean =
    PersianDate.fromMillis(a) == PersianDate.fromMillis(b)
