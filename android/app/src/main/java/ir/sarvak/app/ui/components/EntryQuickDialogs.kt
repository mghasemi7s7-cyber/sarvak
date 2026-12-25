package ir.sarvak.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.sarvak.app.data.model.ContactBalance
import ir.sarvak.app.data.model.OkrData
import ir.sarvak.app.data.model.OkrKeyResult
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.PersianDate
import java.util.Calendar
import java.util.UUID

/**
 * پنجره جمع‌وجور ثبت/ویرایش یادداشت همراه با ریماندر (اعلان)
 */
@Composable
fun NoteQuickDialog(
    initialContent: String = "",
    initialReminderAt: Long? = null,
    initialPinned: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (content: String, reminderAt: Long?, pinned: Boolean, sendSms: Boolean) -> Unit
) {
    val extra = LocalSarvakColors.current
    val maxHeightDp = (LocalConfiguration.current.screenHeightDp * 0.72f).dp

    var text by remember { mutableStateOf(initialContent) }
    var hasReminder by remember { mutableStateOf(initialReminderAt != null) }
    var reminderMillis by remember { mutableStateOf(initialReminderAt ?: buildDueMillis(0, 18, 0)) }
    var isPinned by remember { mutableStateOf(initialPinned) }
    var sendSms by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = extra.groupedBg,
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 18.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(max = maxHeightDp)
        ) {
            Column(modifier = Modifier.padding(bottom = 14.dp)) {
                CompactDialogHeader(
                    title = "یادداشت جدید",
                    accent = extra.note,
                    enabled = text.isNotBlank(),
                    onDismiss = onDismiss,
                    onSave = { onConfirm(text.trim(), if (hasReminder) reminderMillis else null, isPinned, sendSms) }
                )
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.padding(14.dp)) {
                            if (text.isEmpty()) Text("یادداشت خصوصی خود را بنویسید...", fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.mutedText)
                            BasicTextField(
                                value = text,
                                onValueChange = { text = it },
                                minLines = 3,
                                maxLines = 6,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = Vazirmatn, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(extra.note),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // بخش ریماندر برای یادداشت
                    CompactReminderCard(
                        enabled = hasReminder,
                        millis = reminderMillis,
                        accent = extra.note,
                        onEnabledChange = { hasReminder = it },
                        onMillisChange = { reminderMillis = it; hasReminder = true }
                    )

                    // سنجاق و پیامک
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                            CompactSwitchRow("سنجاق کردن یادداشت", Icons.Rounded.PushPin, extra.note, isPinned) { isPinned = it }
                            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                            CompactSwitchRow("ارسال به پیامک پس از ثبت", Icons.Rounded.Sms, extra.sms, sendSms) { sendSms = it }
                        }
                    }
                }
            }
        }
    }
}

/**
 * پنجره جمع‌وجور ثبت معامله (بدهی / طلب) همراه با نمایش مانده فعلی حساب
 */
@Composable
fun DealQuickDialog(
    currentBalance: ContactBalance,
    initialText: String = "",
    onDismiss: () -> Unit,
    onConfirm: (kindLabel: String, description: String, amount: Long, sendSms: Boolean) -> Unit
) {
    val extra = LocalSarvakColors.current
    val maxHeightDp = (LocalConfiguration.current.screenHeightDp * 0.72f).dp
    var dealKind by remember { mutableStateOf("پرداخت کردم / طلب") }
    var amountText by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf(initialText) }
    var sendSms by remember { mutableStateOf(false) }

    val parsedAmount = remember(amountText) {
        PersianDate.toLatinDigits(amountText).filter { it.isDigit() }.toLongOrNull() ?: 0L
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = extra.groupedBg,
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 18.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(max = maxHeightDp)
        ) {
            Column(modifier = Modifier.padding(bottom = 14.dp)) {
                CompactDialogHeader(
                    title = "ثبت معامله مالی",
                    accent = extra.deal,
                    enabled = parsedAmount > 0L,
                    onDismiss = onDismiss,
                    onSave = { onConfirm(dealKind, desc.trim(), parsedAmount, sendSms) }
                )
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentBalance.dealCount > 0) {
                        BalanceMiniBanner(currentBalance)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple("پرداخت کردم / طلب", extra.sms, Icons.Rounded.ArrowUpward),
                            Triple("دریافت کردم / بدهی", extra.red, Icons.Rounded.ArrowDownward)
                        ).forEach { (lbl, col, ico) ->
                            val sel = dealKind == lbl
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (sel) col.copy(alpha = 0.16f) else extra.cardBg)
                                    .iosPressScale { dealKind = lbl },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(ico, contentDescription = null, tint = if (sel) col else extra.mutedText, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(lbl, fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = if (sel) col else extra.bodyText, maxLines = 1)
                            }
                        }
                    }

                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("مبلغ (تومان)", fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                            BasicTextField(
                                value = amountText,
                                onValueChange = { v -> amountText = PersianDate.toLatinDigits(v).filter { it.isDigit() }.take(15) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = MaterialTheme.typography.titleLarge.copy(fontFamily = Vazirmatn, color = extra.deal, textDirection = TextDirection.Ltr),
                                cursorBrush = SolidColor(extra.deal),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (parsedAmount > 0L) {
                                Text(PersianDate.formatMoney(parsedAmount), fontFamily = Vazirmatn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = extra.deal)
                            }
                        }
                    }

                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.padding(14.dp)) {
                            if (desc.isEmpty()) Text("شرح معامله / شماره فیش (اختیاری)...", fontFamily = Vazirmatn, fontSize = 14.sp, color = extra.mutedText)
                            BasicTextField(
                                value = desc,
                                onValueChange = { desc = it },
                                maxLines = 3,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(extra.deal),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                            CompactSwitchRow("ارسال رسید به پیامک", Icons.Rounded.Sms, extra.sms, sendSms) { sendSms = it }
                        }
                    }
                }
            }
        }
    }
}

/**
 * پنجره جمع‌وجور ثبت بازخورد
 */
@Composable
fun FeedbackQuickDialog(
    initialContent: String = "",
    onDismiss: () -> Unit,
    onConfirm: (content: String, sendSms: Boolean) -> Unit
) {
    val extra = LocalSarvakColors.current
    var text by remember { mutableStateOf(initialContent) }
    var selectedTag by remember { mutableStateOf("مثبت") }
    var sendSms by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = extra.groupedBg, shape = RoundedCornerShape(26.dp), shadowElevation = 18.dp, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.padding(bottom = 14.dp)) {
                CompactDialogHeader(
                    title = "ثبت بازخورد",
                    accent = extra.feedback,
                    enabled = text.isNotBlank(),
                    onDismiss = onDismiss,
                    onSave = {
                        val content = if (text.trim().startsWith("[")) text.trim() else "[$selectedTag] ${text.trim()}"
                        onConfirm(content, sendSms)
                    }
                )
                Column(modifier = Modifier.padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("مثبت", "بهبود", "هشدار", "پیگیری عملکرد")) { tag ->
                            val active = selectedTag == tag
                            Box(
                                modifier = Modifier
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) extra.feedback else extra.cardBg)
                                    .iosPressScale { selectedTag = tag }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(tag, fontFamily = Vazirmatn, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else extra.bodyText)
                            }
                        }
                    }
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.padding(14.dp)) {
                            if (text.isEmpty()) Text("بازخورد خود را بنویسید...", fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.mutedText)
                            BasicTextField(
                                value = text, onValueChange = { text = it }, minLines = 3, maxLines = 5,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(extra.feedback),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                            CompactSwitchRow("ارسال به پیامک پس از ثبت", Icons.Rounded.Sms, extra.sms, sendSms) { sendSms = it }
                        }
                    }
                }
            }
        }
    }
}

/**
 * پنجره جمع‌وجور ثبت و ویرایش OKR کارمندان (هدف کلیدی + نتایج کلیدی با اسلایدر پیشرفت)
 */
@Composable
fun OkrQuickDialog(
    title: String = "OKR جدید کارمند",
    initialObjective: String = "",
    initialData: OkrData = OkrData(),
    initialReminderAt: Long? = null,
    onDismiss: () -> Unit,
    onConfirm: (objective: String, okrData: OkrData, reminderAt: Long?) -> Unit
) {
    val extra = LocalSarvakColors.current
    val okrColor = Color(0xFF5856D6)
    val maxHeightDp = (LocalConfiguration.current.screenHeightDp * 0.78f).dp

    var objective by remember { mutableStateOf(initialObjective) }
    var period by remember { mutableStateOf(initialData.period.ifBlank { "زمستان ۱۴۰۵" }) }
    val keyResults = remember { mutableStateListOf<OkrKeyResult>().apply { addAll(initialData.keyResults) } }
    var newKrTitle by remember { mutableStateOf("") }
    var hasReminder by remember { mutableStateOf(initialReminderAt != null) }
    var reminderMillis by remember { mutableStateOf(initialReminderAt ?: buildDueMillis(7, 10, 0)) }

    val overall = if (keyResults.isEmpty()) 0 else keyResults.sumOf { it.progress } / keyResults.size

    fun addKr() {
        val cleaned = newKrTitle.trim()
        if (cleaned.isNotEmpty()) {
            keyResults.add(OkrKeyResult(id = UUID.randomUUID().toString(), title = cleaned, progress = 0))
            newKrTitle = ""
        }
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            color = extra.groupedBg,
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 18.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).heightIn(max = maxHeightDp)
        ) {
            Column(modifier = Modifier.padding(bottom = 14.dp)) {
                CompactDialogHeader(
                    title = title,
                    accent = okrColor,
                    enabled = objective.isNotBlank(),
                    onDismiss = onDismiss,
                    onSave = {
                        onConfirm(
                            objective.trim(),
                            OkrData(period = period, keyResults = keyResults.toList()),
                            if (hasReminder) reminderMillis else null
                        )
                    }
                )
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // عنوان هدف + میانگین پیشرفت
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.TrackChanges, contentDescription = null, tint = okrColor, modifier = Modifier.size(18.dp))
                                    Text("هدف کلیدی (Objective)", fontFamily = Vazirmatn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = okrColor)
                                }
                                Text(
                                    "پیشرفت: ${PersianDate.toPersianDigits(overall.toString())}٪",
                                    fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                                    color = if (overall >= 80) extra.sms else okrColor
                                )
                            }
                            BasicTextField(
                                value = objective,
                                onValueChange = { objective = it },
                                maxLines = 2,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = Vazirmatn, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(okrColor),
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(extra.searchBg).padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("پاییز ۱۴۰۵", "زمستان ۱۴۰۵", "بهار ۱۴۰۶", "تابستان ۱۴۰۶")) { p ->
                                    val active = period == p
                                    Box(
                                        modifier = Modifier
                                            .height(28.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (active) okrColor else extra.searchBg)
                                            .iosPressScale { period = p }
                                            .padding(horizontal = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(p, fontFamily = Vazirmatn, fontSize = 11.5.sp, color = if (active) Color.White else extra.bodyText)
                                    }
                                }
                            }
                        }
                    }

                    // نتایج کلیدی (Key Results) با اسلایدر درصد
                    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("نتایج کلیدی (${PersianDate.toPersianDigits(keyResults.size.toString())})", fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            keyResults.forEachIndexed { idx, kr ->
                                Column(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(extra.searchBg.copy(alpha = 0.7f)).padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(kr.title, fontFamily = Vazirmatn, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                        Text("${PersianDate.toPersianDigits(kr.progress.toString())}٪", fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = okrColor)
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(16.dp).clickable { keyResults.removeAt(idx) })
                                    }
                                    Slider(
                                        value = kr.progress.toFloat(),
                                        onValueChange = { v -> keyResults[idx] = kr.copy(progress = v.toInt()) },
                                        valueRange = 0f..100f,
                                        colors = SliderDefaults.colors(thumbColor = okrColor, activeTrackColor = okrColor),
                                        modifier = Modifier.height(26.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(extra.searchBg).padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    if (newKrTitle.isEmpty()) Text("نتیجه کلیدی جدید (مثلاً افزایش ۲۰٪ فروش)...", fontFamily = Vazirmatn, fontSize = 12.5.sp, color = extra.mutedText)
                                    BasicTextField(
                                        value = newKrTitle, onValueChange = { newKrTitle = it }, singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = { addKr() }),
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                        cursorBrush = SolidColor(okrColor),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Box(
                                    modifier = Modifier.size(26.dp).clip(CircleShape).background(if (newKrTitle.isNotBlank()) okrColor else extra.mutedText.copy(alpha = 0.25f)).clickable(enabled = newKrTitle.isNotBlank()) { addKr() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    CompactReminderCard(
                        enabled = hasReminder,
                        millis = reminderMillis,
                        accent = okrColor,
                        onEnabledChange = { hasReminder = it },
                        onMillisChange = { reminderMillis = it; hasReminder = true }
                    )
                }
            }
        }
    }
}

/**
 * پنجره جمع‌وجور جزئیات مانده مالی مخاطب (بدهی / طلب)
 */
@Composable
fun BalanceSummaryDialog(
    contactName: String,
    balance: ContactBalance,
    onDismiss: () -> Unit,
    onAddDeal: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val net = balance.netBalance
    val netColor = when {
        net > 0L -> extra.sms
        net < 0L -> extra.red
        else -> extra.mutedText
    }
    val netLabel = when {
        net > 0L -> "طلب از این فرد"
        net < 0L -> "بدهی به این فرد"
        else -> "حساب تسویه‌شده"
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = extra.groupedBg, shape = RoundedCornerShape(26.dp), shadowElevation = 18.dp, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = extra.deal, modifier = Modifier.size(22.dp))
                        Text("مانده حساب · $contactName", fontFamily = Vazirmatn, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(20.dp).iosPressScale(onClick = onDismiss))
                }

                Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(netLabel, fontFamily = Vazirmatn, fontSize = 13.sp, color = netColor, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = PersianDate.formatMoney(kotlin.math.abs(net)),
                            fontFamily = Vazirmatn, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = netColor
                        )
                    }
                }

                Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("مجموع پرداختی / طلب", fontFamily = Vazirmatn, fontSize = 13.5.sp, color = extra.mutedText)
                            Text(PersianDate.formatMoney(balance.paidTotal), fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = extra.sms)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("مجموع دریافتی / بدهی", fontFamily = Vazirmatn, fontSize = 13.5.sp, color = extra.mutedText)
                            Text(PersianDate.formatMoney(balance.receivedTotal), fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = extra.red)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("تعداد معاملات ثبت‌شده", fontFamily = Vazirmatn, fontSize = 13.5.sp, color = extra.mutedText)
                            Text("${PersianDate.toPersianDigits(balance.dealCount.toString())} معامله", fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Button(
                    onClick = { onDismiss(); onAddDeal() },
                    colors = ButtonDefaults.buttonColors(containerColor = extra.deal),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Icon(Icons.Rounded.Paid, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("ثبت معامله جدید", fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun BalanceMiniBanner(balance: ContactBalance) {
    val extra = LocalSarvakColors.current
    val net = balance.netBalance
    val col = when {
        net > 0L -> extra.sms
        net < 0L -> extra.red
        else -> extra.mutedText
    }
    val txt = when {
        net > 0L -> "مانده فعلی: ${PersianDate.formatMoney(net)} (طلب)"
        net < 0L -> "مانده فعلی: ${PersianDate.formatMoney(-net)} (بدهی)"
        else -> "مانده فعلی: تسویه‌شده"
    }
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(col.copy(alpha = 0.12f)).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = col, modifier = Modifier.size(16.dp))
        Text(txt, fontFamily = Vazirmatn, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = col)
    }
}

@Composable
private fun CompactDialogHeader(title: String, accent: Color, enabled: Boolean, onDismiss: () -> Unit, onSave: () -> Unit) {
    val extra = LocalSarvakColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onDismiss) { Text("انصراف", fontFamily = Vazirmatn, color = extra.mutedText) }
        Text(title, fontFamily = Vazirmatn, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Button(
            onClick = onSave,
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            shape = RoundedCornerShape(999.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
        ) { Text("ثبت", fontFamily = Vazirmatn, fontWeight = FontWeight.Bold, color = Color.White) }
    }
}

@Composable
private fun CompactSwitchRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(label, fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedTrackColor = tint))
    }
}

@Composable
private fun CompactReminderCard(
    enabled: Boolean,
    millis: Long,
    accent: Color,
    onEnabledChange: (Boolean) -> Unit,
    onMillisChange: (Long) -> Unit
) {
    val extra = LocalSarvakColors.current
    Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(accent), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                    Column {
                        Text("یادآوری (اعلان گوشی)", fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            if (enabled) "${PersianDate.formatShortDate(millis)} · ساعت ${PersianDate.formatTime(millis)}" else "خاموش",
                            fontFamily = Vazirmatn, fontSize = 11.5.sp, color = if (enabled) accent else extra.mutedText
                        )
                    }
                }
                Switch(checked = enabled, onCheckedChange = onEnabledChange, colors = SwitchDefaults.colors(checkedTrackColor = accent))
            }
            if (enabled) {
                val todayMs = remember { buildDueMillis(0, 18, 0) }
                val tomorrowMs = remember { buildDueMillis(1, 10, 0) }
                val weekMs = remember { buildDueMillis(7, 10, 0) }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { QuickDatePill("امروز", Icons.Rounded.WbSunny, Color(0xFF34C759), isSameJalaliDay(millis, todayMs)) { onMillisChange(todayMs) } }
                    item { QuickDatePill("فردا", Icons.Rounded.WbTwilight, Color(0xFFFF9500), isSameJalaliDay(millis, tomorrowMs)) { onMillisChange(tomorrowMs) } }
                    item { QuickDatePill("هفته بعد", Icons.Rounded.DateRange, accent, isSameJalaliDay(millis, weekMs)) { onMillisChange(weekMs) } }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(9 to "۰۹:۰۰", 12 to "۱۲:۰۰", 15 to "۱۵:۰۰", 18 to "۱۸:۰۰", 20 to "۲۰:۰۰")) { (h, lbl) ->
                            val curH = Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.HOUR_OF_DAY)
                            val active = curH == h
                            Box(
                                modifier = Modifier
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) accent else extra.searchBg)
                                    .iosPressScale {
                                        val c = Calendar.getInstance().apply { timeInMillis = millis }
                                        c.set(Calendar.HOUR_OF_DAY, h); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0)
                                        onMillisChange(c.timeInMillis)
                                    }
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
