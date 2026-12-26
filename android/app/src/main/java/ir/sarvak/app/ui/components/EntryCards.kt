package ir.sarvak.app.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.height
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.AltRoute
import androidx.compose.material.icons.rounded.Refresh
import ir.sarvak.app.util.Meeting
import ir.sarvak.app.util.Outcomes
import ir.sarvak.app.util.OutcomeKind
import ir.sarvak.app.util.Outcome
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.ContactBalance
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OkrData
import ir.sarvak.app.data.model.OkrKeyResult
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.FollowUps
import ir.sarvak.app.util.OkrCodec
import ir.sarvak.app.util.PersianDate

// کارت‌های کوچک صفحه‌ی فرد. قاعده‌ی همه یکی است: لمس بیرون، نوشته را نگه می‌دارد؛
// پیامک فقط با تیک طلایی فرستاده می‌شود.

@Composable
fun NoteCard(initialContent: String, onDismiss: () -> Unit, onConfirm: (content: String, reminderAt: Long?, pinned: Boolean, sendSms: Boolean) -> Unit) {
    val keyboard = LocalSoftwareKeyboardController.current
    val now = remember { System.currentTimeMillis() }
    var text by remember { mutableStateOf(initialContent) }
    var reminder by remember { mutableStateOf<Long?>(null) }
    var pinned by remember { mutableStateOf(false) }
    var sms by remember { mutableStateOf(false) }
    var asking by remember { mutableStateOf(false) }
    fun save(send: Boolean) { if (text.isBlank()) onDismiss() else onConfirm(text.trim(), reminder, pinned, send) }
    GlassCard(onLeave = { if (asking) asking = false else if (text == initialContent) onDismiss() else save(false) }) {
        if (asking) DueStep(reminder, "کی یادآوری شود؟") { reminder = it; asking = false }
        else {
            CardHeader(NotesGlyphs.Compose, "نکته")
            CardField(text, "چه چیزی یادتان بماند؟", "متن نکته", big = true, maxLines = 7, autofocus = true) { text = it }
            CardTools(enabled = text.isNotBlank(), onDone = { save(sms) }) {
                CardTool(Icons.Outlined.NotificationsNone, "یادآوری", reminder?.let { shortDay(it, now) }) { keyboard?.hide(); asking = true }
                CardTool(Icons.Outlined.PushPin, "سنجاق", on = pinned) { pinned = !pinned }
                CardTool(Icons.Outlined.Sms, "فرستادن با پیامک", on = sms) { sms = !sms }
            }
        }
    }
}

private val DEAL_KINDS = listOf("پرداخت کردم / طلب", "دریافت کردم / بدهی")

@Composable
fun DealCard(balance: ContactBalance, initialText: String, onDismiss: () -> Unit, onConfirm: (kindLabel: String, description: String, amount: Long, sendSms: Boolean) -> Unit) {
    var kind by remember { mutableStateOf(0) }
    var amount by remember { mutableStateOf(grouped("")) }
    var note by remember { mutableStateOf(initialText) }
    var sms by remember { mutableStateOf(false) }
    val value = amountOf(amount)
    fun save(send: Boolean) { if (value > 0) onConfirm(DEAL_KINDS[kind], note.trim(), value, send) else onDismiss() }
    GlassCard(onLeave = { save(false) }) {
        CardSegments(listOf("پول دادم", "پول گرفتم"), kind) { kind = it }
        AmountField(amount, autofocus = true) { amount = it }
        CardField(note, "بابت چه بود؟", "توضیح معامله", maxLines = 3) { note = it }
        if (balance.dealCount > 0) CardQuestion("تا الان: ${balanceText(balance)}")
        CardTools(enabled = value > 0, onDone = { save(sms) }) {
            CardTool(Icons.Outlined.Sms, "فرستادن با پیامک", on = sms) { sms = !sms }
        }
    }
}

private val FEEDBACK_KINDS = listOf("مثبت", "بهبود", "هشدار", "پیگیری عملکرد")

@Composable
fun FeedbackCard(initialContent: String, onDismiss: () -> Unit, onConfirm: (content: String, sendSms: Boolean) -> Unit) {
    val keyboard = LocalSoftwareKeyboardController.current
    var text by remember { mutableStateOf(initialContent) }
    var kind by remember { mutableStateOf(FEEDBACK_KINDS.first()) }
    var sms by remember { mutableStateOf(false) }
    var choosing by remember { mutableStateOf(false) }
    fun save(send: Boolean) {
        val t = text.trim()
        if (t.isEmpty()) onDismiss() else onConfirm(if (t.startsWith("[")) t else "[$kind] $t", send)
    }
    GlassCard(onLeave = { if (choosing) choosing = false else if (text == initialContent) onDismiss() else save(false) }) {
        if (choosing) {
            CardQuestion("چه جور بازخوردی؟")
            CardPills(FEEDBACK_KINDS, FEEDBACK_KINDS.indexOf(kind)) { kind = FEEDBACK_KINDS[it]; choosing = false }
        } else {
            CardHeader(Icons.Rounded.RateReview, "بازخورد")
            CardField(text, "نظرتان چیست؟", "متن بازخورد", big = true, maxLines = 6, autofocus = true) { text = it }
            CardTools(enabled = text.isNotBlank(), onDone = { save(sms) }) {
                CardTool(Icons.Outlined.Flag, "نوع بازخورد", kind) { keyboard?.hide(); choosing = true }
                CardTool(Icons.Outlined.Sms, "فرستادن با پیامک", on = sms) { sms = !sms }
            }
        }
    }
}

/** ویرایش معامله، بازخورد و هر نوشته‌ای که کارت مخصوص ندارد. */
@Composable
fun EntryEditCard(entry: EntryEntity, onDismiss: () -> Unit, onSave: (content: String, amount: Long?) -> Unit) {
    val isDeal = entry.type == EntryType.DEAL
    var text by remember { mutableStateOf(entry.content) }
    var amount by remember { mutableStateOf(grouped(entry.amount?.toString().orEmpty())) }
    fun leave() {
        val next = if (isDeal) amountOf(amount).takeIf { it > 0 } else entry.amount
        if (text.isBlank() || (text.trim() == entry.content.trim() && next == entry.amount)) onDismiss() else onSave(text.trim(), next)
    }
    GlassCard(onLeave = { leave() }) {
        CardHeader(Icons.Rounded.Edit, "ویرایش ${entry.type.label}")
        if (isDeal) AmountField(amount) { amount = it }
        CardField(text, "متن", "متن", maxLines = 8) { text = it }
        CardTools(enabled = text.isNotBlank(), onDone = { leave() }) { }
    }
}

private fun balanceText(b: ContactBalance): String = when {
    b.netBalance > 0L -> "${PersianDate.formatMoney(b.netBalance)} طلب دارید"
    b.netBalance < 0L -> "${PersianDate.formatMoney(-b.netBalance)} بدهکارید"
    else -> "حساب صاف است"
}

@Composable
fun BalanceCard(name: String, balance: ContactBalance, onDismiss: () -> Unit, onAddDeal: () -> Unit) {
    val extra = LocalSarvakColors.current
    GlassCard(onLeave = onDismiss) {
        CardHeader(Icons.Rounded.Paid, "حساب شما با $name")
        Text(balanceText(balance), fontSize = 22.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 4.dp))
        Column {
            listOf("پول دادم" to balance.paidTotal, "پول گرفتم" to balance.receivedTotal).forEach { (label, sum) ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 5.dp)) {
                    Text(label, fontSize = 15.sp, color = extra.mutedText, modifier = Modifier.weight(1f))
                    Text(PersianDate.formatMoney(sum), fontSize = 15.sp)
                }
            }
        }
        CardTools(enabled = true, onDone = { onDismiss(); onAddDeal() }, label = "معامله‌ی تازه") { }
    }
}

private enum class OutcomeStep { MAIN, AGAIN, OTHER, OTHER_WHEN }

/** نتیجه‌ی یک پیگیری؛ «انجام شد» با یک لمس، و سه راه برای وقتی که کار تمام نشده است. */
@Composable
fun OutcomeCard(entry: EntryEntity, title: String, onDismiss: () -> Unit, onOutcome: (Outcome) -> Unit) {
    val extra = LocalSarvakColors.current
    val keyboard = LocalSoftwareKeyboardController.current
    val haptics = LocalHapticFeedback.current
    var result by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(OutcomeStep.MAIN) }
    val now = remember { System.currentTimeMillis() }
    val options = remember { FollowUps.snoozeOptions(now) }
    val isDeal = entry.type == EntryType.DEAL
    val isMeeting = Meeting.isMeeting(entry)
    fun go(to: OutcomeStep) { keyboard?.hide(); step = to }
    GlassCard(onLeave = { step = when (step) { OutcomeStep.MAIN -> { onDismiss(); step }; OutcomeStep.OTHER_WHEN -> OutcomeStep.OTHER; else -> OutcomeStep.MAIN } }) {
        val send = rememberCardSend()
        fun finish(out: Outcome) { haptics.performHapticFeedback(HapticFeedbackType.LongPress); if (out.at != null || out.kind == OutcomeKind.OTHER_WAY) send(); onOutcome(out) }
        when (step) {
            OutcomeStep.MAIN -> {
                Column(Modifier.padding(horizontal = 4.dp)) {
                    Text(title, fontSize = 20.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold, maxLines = 3)
                    val sofar = Outcomes.label(entry)
                    if (sofar.isNotEmpty()) Text(sofar, fontSize = 14.sp, lineHeight = 22.sp, color = extra.mutedText)
                }
                CardField(result, "چه شد؟ (اختیاری)", "نتیجه", maxLines = 4) { result = it }
                Box(
                    Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(999.dp)).background(extra.note)
                        .clickable { finish(Outcome(OutcomeKind.DONE, result = result)) },
                    contentAlignment = Alignment.Center
                ) { Text(if (isDeal) "تسویه شد" else "انجام شد", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = onAccent()) }
                Column {
                    CardLink(if (isMeeting) "ماند برای وقتی دیگر" else "دوباره پیگیری می‌کنم", icon = Icons.Rounded.Refresh) { go(OutcomeStep.AGAIN) }
                    if (entry.type == EntryType.ACTION) CardLink("از راه دیگری پیگیری می‌کنم", icon = Icons.Rounded.AltRoute) { go(OutcomeStep.OTHER) }
                    if (!isDeal) CardLink(if (isMeeting) "برگزار نشد" else "به نتیجه نرسید", icon = Icons.Rounded.RemoveCircleOutline) { finish(Outcome(OutcomeKind.NO_RESULT, result = result)) }
                }
            }
            OutcomeStep.AGAIN -> {
                CardQuestion("کی دوباره پیگیری شود؟")
                CardPills(options.map { it.first }, -1) { finish(Outcome(OutcomeKind.AGAIN, options[it].second, result)) }
            }
            OutcomeStep.OTHER -> {
                CardQuestion("این بار چه کار می‌کنید؟")
                CardField(next, "مثلاً حضوری سر بزنم", "راه تازه", big = true, maxLines = 4, autofocus = true, onDone = { if (next.isNotBlank()) go(OutcomeStep.OTHER_WHEN) }) { next = it }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Box(
                        Modifier.height(46.dp).clip(RoundedCornerShape(999.dp)).background(if (next.isNotBlank()) extra.note else extra.mutedText.copy(alpha = 0.18f))
                            .clickable(enabled = next.isNotBlank()) { go(OutcomeStep.OTHER_WHEN) }.padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("بعدی", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = if (next.isNotBlank()) onAccent() else extra.mutedText) }
                }
            }
            OutcomeStep.OTHER_WHEN -> {
                CardQuestion("کی یادآوری شود؟")
                CardPills(options.map { it.first } + "بدون زمان", -1) { finish(Outcome(OutcomeKind.OTHER_WAY, options.getOrNull(it)?.second, result, next)) }
            }
        }
    }
}

private enum class GoalStep { MAIN, RESULTS, PERIOD, REMIND }

/** هدف در یک جمله؛ نشانه‌های رسیدن، زمان و یادآوری پشت نمادها. در ویرایش، پیشرفت همان‌جا جلو می‌رود. */
@Composable
fun GoalCard(
    title: String, isNew: Boolean, initialObjective: String, initialData: OkrData = OkrData(), initialReminderAt: Long? = null,
    onDismiss: () -> Unit, onConfirm: (objective: String, okrData: OkrData, reminderAt: Long?) -> Unit
) {
    val extra = LocalSarvakColors.current
    val keyboard = LocalSoftwareKeyboardController.current
    val now = remember { System.currentTimeMillis() }
    val periods = remember { (OkrCodec.upcomingPeriods(now) + if (isNew) emptyList() else listOf(initialData.period)).filter { it.isNotBlank() }.distinct() }
    val start = remember { Triple(initialObjective, if (isNew) OkrData(periods.first()) else initialData, initialReminderAt) }
    var objective by remember { mutableStateOf(start.first) }
    var data by remember { mutableStateOf(start.second) }
    var reminder by remember { mutableStateOf(start.third) }
    var draft by remember { mutableStateOf("") }
    var step by remember { mutableStateOf(GoalStep.MAIN) }
    var fresh by remember { mutableStateOf(isNew) }
    fun go(next: GoalStep) { keyboard?.hide(); fresh = false; step = next }
    // نتیجه‌ای که نوشته شده ولی ثبت نشده هم گم نشود
    fun add() { val t = draft.trim(); if (t.isNotEmpty()) { data = data.copy(keyResults = data.keyResults + OkrKeyResult(title = t)); draft = "" } }
    fun save() { if (objective.isBlank() || (!isNew && Triple(objective, data, reminder) == start)) onDismiss() else onConfirm(objective.trim(), data, reminder) }

    GlassCard(onLeave = {
        when {
            step != GoalStep.MAIN -> { add(); step = GoalStep.MAIN }
            Triple(objective, data, reminder) == start -> onDismiss()
            else -> save()
        }
    }) {
        when (step) {
            GoalStep.MAIN -> {
                CardHeader(Icons.Rounded.TrackChanges, title)
                CardField(objective, "می‌خواهید به چه برسید؟", "متن هدف", big = true, maxLines = 4, autofocus = fresh) { objective = it }
                if (data.keyResults.isNotEmpty()) Column {
                    data.keyResults.forEach { kr ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(kr.title, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.weight(1f))
                            if (!isNew) Text("${PersianDate.toPersianDigits(kr.progress.toString())}٪", fontSize = 14.sp, color = extra.mutedText)
                        }
                        // تازه‌ها از صفر شروع می‌شوند؛ پیشرفت را بعداً در ویرایش جلو می‌برند
                        if (!isNew) Slider(
                            value = kr.progress.toFloat(), valueRange = 0f..100f,
                            onValueChange = { v -> data = data.copy(keyResults = data.keyResults.map { if (it.id == kr.id) it.copy(progress = v.toInt()) else it }) },
                            colors = SliderDefaults.colors(thumbColor = extra.note, activeTrackColor = extra.note, inactiveTrackColor = extra.mutedText.copy(alpha = 0.22f)),
                            modifier = Modifier.heightIn(max = 32.dp).semantics { contentDescription = "پیشرفت ${kr.title}" }
                        )
                    }
                }
                CardTools(enabled = objective.isNotBlank(), onDone = { save() }) {
                    CardTool(NotesGlyphs.CheckList, "نشانه‌های رسیدن", on = data.keyResults.isNotEmpty()) { go(GoalStep.RESULTS) }
                    CardTool(Icons.Outlined.CalendarMonth, "زمان هدف", data.period, on = false) { go(GoalStep.PERIOD) }
                    CardTool(Icons.Outlined.NotificationsNone, "یادآوری", on = reminder != null) { go(GoalStep.REMIND) }
                }
            }
            GoalStep.RESULTS -> {
                CardQuestion("از کجا بفهمیم رسیده‌ایم؟")
                if (data.keyResults.isNotEmpty()) Column {
                    data.keyResults.forEach { kr ->
                        Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(kr.title, fontSize = 16.sp, lineHeight = 24.sp, modifier = Modifier.weight(1f))
                            Box(Modifier.size(44.dp).clip(CircleShape).clickable { data = data.copy(keyResults = data.keyResults.filterNot { it.id == kr.id }) }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, contentDescription = "برداشتن ${kr.title}", tint = extra.mutedText, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
                CardField(draft, if (data.keyResults.isEmpty()) "مثلاً: ماهی یک نظرسنجی" else "یکی دیگر…", "نشانه‌ی تازه", autofocus = true, onDone = { add() }) { draft = it }
                CardTools(enabled = true, onDone = { add(); step = GoalStep.MAIN }) { }
            }
            GoalStep.PERIOD -> {
                CardQuestion("تا کی؟")
                CardPills(periods, periods.indexOf(data.period)) { data = data.copy(period = periods[it]); step = GoalStep.MAIN }
            }
            GoalStep.REMIND -> DueStep(reminder, "کی یادآوری شود؟") { reminder = it; step = GoalStep.MAIN }
        }
    }
}

/** نام و رنگ دسته یا پوشه. */
@Composable
fun NameCard(title: String, hint: String, name: String = "", colors: List<Color> = emptyList(), color: Int = 0, onDismiss: () -> Unit, onSave: (name: String, color: Int) -> Unit) {
    var text by remember { mutableStateOf(name) }
    var chosen by remember { mutableStateOf(color) }
    fun leave() { if (text.isBlank() || (text.trim() == name && chosen == color)) onDismiss() else onSave(text.trim(), chosen) }
    GlassCard(onLeave = { leave() }) {
        CardQuestion(title)
        CardField(text, hint, hint, big = true, autofocus = name.isEmpty(), onDone = { leave() }) { text = it }
        if (colors.isNotEmpty()) ColorDots(colors, chosen) { chosen = it }
        CardTools(enabled = text.isNotBlank(), onDone = { leave() }) { }
    }
}

@Composable
fun ColorDots(colors: List<Color>, chosen: Int, onPick: (Int) -> Unit) {
    val extra = LocalSarvakColors.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        colors.forEachIndexed { i, c ->
            Box(
                Modifier.size(40.dp).clip(CircleShape).semantics { contentDescription = "رنگ ${PersianDate.toPersianDigits((i + 1).toString())}"; selected = i == chosen }.clickable { onPick(i) },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(c).border(1.dp, extra.hairline, CircleShape), contentAlignment = Alignment.Center) {
                    if (i == chosen) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF1C1C1E), modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}

/** انتخاب یکی از چند گزینه؛ با همان یک لمس تمام می‌شود. */
@Composable
fun PickCard(title: String, labels: List<String>, chosen: Int, extraLabel: String? = null, onExtra: () -> Unit = {}, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    val extra = LocalSarvakColors.current
    GlassCard(onLeave = onDismiss) {
        CardQuestion(title)
        Column {
            labels.forEachIndexed { i, label ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp)).semantics { selected = i == chosen }.clickable { onPick(i) }.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, fontSize = 17.sp, fontWeight = if (i == chosen) FontWeight.SemiBold else FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                    if (i == chosen) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = extra.note, modifier = Modifier.size(21.dp))
                }
            }
            if (extraLabel != null) CardLink(extraLabel, color = extra.noteText, onClick = onExtra)
        }
    }
}
