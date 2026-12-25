package ir.sarvak.app.ui.screens

import ir.sarvak.app.ui.components.rememberSwipeGroup
import ir.sarvak.app.ui.components.SwipeAction
import ir.sarvak.app.ui.components.SwipeRow
import ir.sarvak.app.ui.components.SarvakMenuSurface
import ir.sarvak.app.ui.components.SarvakDropdownMenu
import ir.sarvak.app.ui.components.NotesBackButton
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.ActionPriority
import ir.sarvak.app.data.model.ActionRepeat
import ir.sarvak.app.data.model.ContactCategory
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.ui.components.ActionEditorSheet
import ir.sarvak.app.ui.components.MeetingDraft
import ir.sarvak.app.ui.components.MeetingSheet
import ir.sarvak.app.ui.components.BalanceSummaryDialog
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.DealQuickDialog
import ir.sarvak.app.ui.components.FeedbackQuickDialog
import ir.sarvak.app.ui.components.ImageLightboxDialog
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.NoteQuickDialog
import ir.sarvak.app.ui.components.VoiceNoteBubble
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.components.priorityColor
import ir.sarvak.app.ui.theme.IosPopSpring
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.ui.theme.colorFor
import ir.sarvak.app.util.ActionSubtaskCodec
import ir.sarvak.app.util.BalanceCalculator
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.OkrCodec
import ir.sarvak.app.util.ChatChannel
import ir.sarvak.app.util.ChatLauncher
import ir.sarvak.app.ui.components.NotesGlyphs
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.rememberModalBottomSheetState
import ir.sarvak.app.ui.components.GoalSheet
import ir.sarvak.app.ui.components.HubCard
import ir.sarvak.app.ui.components.HubActionRow
import ir.sarvak.app.ui.components.HubDivider
import ir.sarvak.app.ui.components.onAccent
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material.icons.outlined.Mic
import ir.sarvak.app.ui.components.GlassDock
import ir.sarvak.app.ui.components.DockMode
import ir.sarvak.app.ui.components.AttachMenu
import ir.sarvak.app.ui.components.PhotoBubble
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material3.CircularProgressIndicator
import ir.sarvak.app.data.model.OkrData
import ir.sarvak.app.util.Meeting
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.VoicePlayer
import kotlinx.coroutines.delay

private enum class TimelineFilter(val label: String) {
    ALL("همه"),
    ACTION("اقدام"),
    MEETING("جلسه"),
    NOTE("نکته"),
    DEAL("معامله"),
    OKR("OKR"),
    FEEDBACK("بازخورد"),
    MEDIA("عکس و ویس"),
    SMS("پیامک")
}

private sealed class TimelineRow {
    data class DateHeader(val label: String) : TimelineRow()
    data class EntryItem(val entry: EntryEntity) : TimelineRow()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    contact: ContactEntity,
    entries: List<EntryEntity>,
    customCategories: List<ir.sarvak.app.data.model.CustomContactCategory> = emptyList(),
    pendingSmsConfirmEntry: EntryEntity?,
    isRecordingVoice: Boolean,
    recordingSeconds: Int,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onEditContact: () -> Unit,
    onOpenNoteEditor: (EntryEntity) -> Unit = {},
    onAddEntry: (
        type: EntryType,
        content: String,
        amount: Long?,
        dueAt: Long?,
        reminderAt: Long?,
        priority: Int,
        repeatRule: String,
        subtasksJson: String?,
        sendSms: Boolean
    ) -> Unit,
    onUpdateEntry: (
        entry: EntryEntity,
        newContent: String,
        newAmount: Long?,
        newDueAt: Long?,
        newReminderAt: Long?,
        newPriority: Int,
        newRepeatRule: String,
        newSubtasksJson: String?
    ) -> Unit,
    onConvertEntryType: (entry: EntryEntity, newType: EntryType) -> Unit = { _, _ -> },
    onToggleDone: (EntryEntity) -> Unit,
    onSaveMeeting: (existing: EntryEntity?, draft: MeetingDraft) -> Unit,
    chatChoice: ChatChannel?,
    onReach: (ChatChannel) -> Unit,
    onSendEntrySms: (EntryEntity) -> Unit,
    onConfirmSmsStatus: (EntryEntity, SmsStatus) -> Unit,
    onDeleteEntry: (EntryEntity) -> Unit,
    onPickGallery: () -> Unit,
    onCaptureCamera: () -> Unit,
    onStartVoiceRecord: () -> Unit,
    onStopVoiceAndSave: () -> Unit,
    onCancelVoiceRecord: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val keyboard = LocalSoftwareKeyboardController.current
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)

    var more by remember { mutableStateOf(false) }
    var createMenuOpen by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(TimelineFilter.ALL) }
    // متن نیمه‌کاره‌ی هر فرد برای خودش می‌ماند، حتی اگر از اعلان به صفحه‌ی کس دیگری برویم
    val drafts = remember { mutableMapOf<String, String>() }
    var compText by remember(contact.uuid) { mutableStateOf(drafts[contact.uuid].orEmpty()) }
    LaunchedEffect(contact.uuid, compText) { drafts[contact.uuid] = compText }
    var directSmsMode by remember { mutableStateOf(false) }

    // پنجره‌های جمع‌وجور و شناور برای همه بخش‌ها (غیر تمام‌صفحه)
    var showNoteDialog by remember { mutableStateOf(false) }
    var showActionDialog by remember { mutableStateOf(false) }
    var showMeeting by remember { mutableStateOf(false) }
    var editingMeeting by remember { mutableStateOf<EntryEntity?>(null) }
    var showDealDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showOkrDialog by remember { mutableStateOf(false) }
    var showBalanceDialog by remember { mutableStateOf(false) }

    var editingActionEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var editingOkrEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var editingEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var contextEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var attachOpen by remember { mutableStateOf(false) }
    var lightboxPath by remember { mutableStateOf<String?>(null) }

    val balance = remember(entries) { BalanceCalculator.compute(entries) }
    val openActionsCount = remember(entries) { entries.count { it.type == EntryType.ACTION && !it.isDone } }
    val okrCount = remember(entries) { entries.count { it.type == EntryType.OKR } }
    val smsCount = remember(entries) { entries.count { it.sentViaSms && it.smsStatus != SmsStatus.CANCELLED } }
    val isEmployee = contact.category == ContactCategory.EMPLOYEE.key

    val noteFocus = remember { FocusRequester() }
    fun writeHere() { runCatching { noteFocus.requestFocus() }; keyboard?.show() }

    fun createFor(f: TimelineFilter): (() -> Unit)? = when (f) {
        TimelineFilter.NOTE -> ({ writeHere() })
        TimelineFilter.ACTION -> ({ showActionDialog = true })
        TimelineFilter.MEETING -> ({ showMeeting = true })
        TimelineFilter.DEAL -> ({ showDealDialog = true })
        TimelineFilter.FEEDBACK -> ({ showFeedbackDialog = true })
        TimelineFilter.OKR -> ({ showOkrDialog = true })
        TimelineFilter.MEDIA -> ({ attachOpen = true })
        else -> null
    }

    fun submitQuickNote() {
        val txt = compText.trim()
        if (txt.isEmpty()) return
        onAddEntry(EntryType.NOTE, txt, null, null, null, 0, "", null, directSmsMode)
        compText = ""
        directSmsMode = false
        keyboard?.hide()
    }

    val voicePlayer = remember { VoicePlayer() }
    var playingUuid by remember { mutableStateOf<String?>(null) }
    var playProgress by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) { onDispose { voicePlayer.stop() } }

    LaunchedEffect(playingUuid) {
        while (playingUuid != null && voicePlayer.isActive()) {
            if (voicePlayer.isPlaying()) {
                val dur = voicePlayer.durationMs().coerceAtLeast(1)
                playProgress = (voicePlayer.currentPositionMs().toFloat() / dur).coerceIn(0f, 1f)
            }
            delay(120)
        }
        if (playingUuid != null && !voicePlayer.isActive()) {
            playingUuid = null
            playProgress = 0f
        }
    }

    val filteredEntries = remember(entries, filter) {
        entries.filter { e ->
            when (filter) {
                TimelineFilter.ALL -> true
                TimelineFilter.NOTE -> e.type == EntryType.NOTE
                TimelineFilter.ACTION -> e.type == EntryType.ACTION && !Meeting.isMeeting(e)
                TimelineFilter.MEETING -> Meeting.isMeeting(e)
                TimelineFilter.FEEDBACK -> e.type == EntryType.FEEDBACK
                TimelineFilter.DEAL -> e.type == EntryType.DEAL
                TimelineFilter.OKR -> e.type == EntryType.OKR
                TimelineFilter.MEDIA -> e.mediaType == "image" || e.mediaType == "audio"
                TimelineFilter.SMS -> e.sentViaSms && e.smsStatus != SmsStatus.CANCELLED
            }
        }
    }

    val rows = remember(filteredEntries) {
        val out = mutableListOf<TimelineRow>()
        var lastDateLabel = ""
        // تازه‌ترین بالای صفحه
        for (e in filteredEntries.sortedByDescending { it.createdAt }) {
            val lbl = PersianDate.formatShortDate(e.createdAt)
            if (lbl != lastDateLabel) {
                out.add(TimelineRow.DateHeader(lbl))
                lastDateLabel = lbl
            }
            out.add(TimelineRow.EntryItem(e))
        }
        out
    }

    val needsNextStep = filter == TimelineFilter.ALL && entries.none { !it.isDone && (it.type == EntryType.ACTION || it.type == EntryType.OKR) }
    val listState = rememberLazyListState()
    val newest = (rows.getOrNull(1) as? TimelineRow.EntryItem)?.entry?.uuid
    LaunchedEffect(newest, filter) { if (rows.isNotEmpty()) listState.animateScrollToItem(0) }

    Box(modifier = Modifier.fillMaxSize().background(extra.groupedBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .then(if (contextEntry != null) Modifier.blur(18.dp) else Modifier)
        ) {
            // هدر غنی با عکس واقعی مخاطب + دسته + مانده مالی بدهی/طلب
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    NotesBackButton(onClick = { keyboard?.hide(); voicePlayer.stop(); onBack() })

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 10.dp, end = 4.dp)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onEditContact)
                    ) {
                        Box(
                            modifier = Modifier.then(
                                if (contact.isPinned) Modifier.border(2.dp, extra.note, CircleShape).padding(2.dp) else Modifier
                            )
                        ) {
                            ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = 38.dp, photoUri = contact.avatarUri)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = contact.name, fontFamily = Vazirmatn, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )

                            }
                            if (contact.company.isNotBlank()) {
                                Text(
                                    text = contact.company, fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            val balanceMeta = if (balance.dealCount > 0) {
                                when {
                                    balance.netBalance > 0L -> "طلب ${PersianDate.formatMoney(balance.netBalance)}"
                                    balance.netBalance < 0L -> "بدهی ${PersianDate.formatMoney(-balance.netBalance)}"
                                    else -> "تسویه‌شده"
                                }
                            } else ""
                            if (balanceMeta.isNotBlank()) Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.then(if (balance.dealCount > 0) Modifier.clickable { showBalanceDialog = true } else Modifier)
                            ) {
                                Text(balanceMeta.removeSuffix(" تومان"), fontFamily = Vazirmatn, fontSize = 11.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    ContactActions(hasPhone = contact.phone.isNotBlank(), chosen = chatChoice, onReach = onReach) { changeApp, dismiss ->
                        DropdownMenuItem(text = { Text("ویرایش مشخصات") }, onClick = { dismiss(); onEditContact() })
                        DropdownMenuItem(text = { Text(if (contact.isPinned) "برداشتن سنجاق" else "سنجاق") }, onClick = { dismiss(); onTogglePin() })
                        DropdownMenuItem(text = { Text("حساب مالی") }, onClick = { dismiss(); showBalanceDialog = true })
                        if (changeApp != null) DropdownMenuItem(text = { Text("تغییر پیام‌رسان") }, onClick = changeApp)
                    }
                }
            }

            // نوار تأیید ارسال پیامک
            AnimatedVisibility(visible = pendingSmsConfirmEntry != null, enter = slideInVertically() + fadeIn(), exit = slideOutVertically() + fadeOut()) {
                pendingSmsConfirmEntry?.let { pending ->
                    Surface(color = extra.smsSoft, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("پیامک ارسال شد؟", style = MaterialTheme.typography.labelLarge, color = extra.sms)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { onConfirmSmsStatus(pending, SmsStatus.CANCELLED) }) { Text("خیر", color = extra.mutedText) }
                                Button(
                                    onClick = { haptics.performHapticFeedback(HapticFeedbackType.LongPress); onConfirmSmsStatus(pending, SmsStatus.SENT) },
                                    colors = ButtonDefaults.buttonColors(containerColor = extra.sms),
                                    shape = RoundedCornerShape(999.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp)
                                ) { Text("بله، ثبت شود") }
                            }
                        }
                    }
                }
            }

            val primary = listOf(TimelineFilter.ALL, TimelineFilter.ACTION, TimelineFilter.NOTE)
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                (primary + listOf(null)).forEach { f ->
                    val active = if (f == null) filter !in primary else f == filter
                    val ink by animateColorAsState(if (active) MaterialTheme.colorScheme.onSurface else extra.mutedText, tween(160), label = "filter")
                    Box(Modifier.weight(1f)) {
                        Column(Modifier.fillMaxWidth().iosPressScale { if (f == null) more = true else filter = f },
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(Modifier.height(42.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(f?.label ?: if (active) filter.label else "بیشتر", fontFamily = Vazirmatn, fontSize = 14.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, color = ink, maxLines = 1)
                                if (f == null) Icon(Icons.Rounded.ExpandMore, null, Modifier.size(16.dp), tint = ink)
                            }
                            Box(Modifier.width(28.dp).height(2.dp).background(if (active) extra.note else Color.Transparent, CircleShape))
                        }
                        if (f == null) SarvakDropdownMenu(expanded = more, onDismissRequest = { more = false }) {
                            TimelineFilter.entries.filter { it !in primary }.forEach { option ->
                                DropdownMenuItem(text = { Text(option.label) }, onClick = { filter = option; more = false })
                            }
                        }
                    }
                }
            }

            // لیست تایم‌لاین با فاصله‌گذاری سخاوتمندانه
            if (rows.isEmpty()) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (filter == TimelineFilter.ALL) {
                        Text("با ${contact.name} از کجا شروع کنیم؟", fontSize = 20.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        Text("یکی را انتخاب کنید", fontSize = 15.sp, color = extra.mutedText, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
                        HubCard {
                            HubActionRow(NotesGlyphs.Compose, "یک نکته بنویسید", "چیزی که باید درباره‌اش یادتان بماند") { writeHere() }
                            HubDivider()
                            HubActionRow(Icons.Rounded.Checklist, "یک کار مشخص کنید", "کاری که باید برایش انجام دهید") { showActionDialog = true }
                            HubDivider()
                            HubActionRow(Icons.Rounded.CalendarMonth, "یک جلسه بگذارید", "با روز، ساعت و یادآوری") { showMeeting = true }
                        }
                    } else {
                        Text("اینجا هنوز خالی است", fontSize = 17.sp, color = extra.mutedText, modifier = Modifier.padding(top = 60.dp))
                        createFor(filter)?.let { create -> TextButton(onClick = create) { Text("افزودن ${filter.label}", fontSize = 17.sp, color = extra.noteText) } }
                    }
                }
            } else {
                val swipeGroup = rememberSwipeGroup(listState)
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    if (needsNextStep) item(key = "next_step") {
                        HubCard { HubActionRow(Icons.Rounded.Checklist, "قدم بعدی چیست؟", "کار باز یا جلسه‌ای با ${contact.name} ندارید") { showActionDialog = true } }
                    }
                    items(
                        count = rows.size,
                        key = { idx ->
                            when (val r = rows[idx]) {
                                is TimelineRow.DateHeader -> "hdr_${idx}_${r.label}"
                                is TimelineRow.EntryItem -> "ent_${r.entry.uuid}"
                            }
                        }
                    ) { idx ->
                        when (val row = rows[idx]) {
                            is TimelineRow.DateHeader -> {
                                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                                    Text(row.label, fontFamily = Vazirmatn, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = extra.mutedText)
                                }
                            }
                            is TimelineRow.EntryItem -> {
                                val e = row.entry
                                val currentEntry by rememberUpdatedState(e)
                                SwipeRow(
                                    key = e.uuid,
                                    group = swipeGroup,
                                    modifier = Modifier.animateItem(),
                                    leading = if (e.isLocked) null else SwipeAction("پیامک", Icons.Rounded.Sms, extra.sms) { onSendEntrySms(currentEntry) },
                                    trailing = SwipeAction("حذف", Icons.Rounded.Delete, extra.red) { onDeleteEntry(currentEntry) }
                                ) {
                                    AppleTimelineCard(
                                        entry = e,
                                        isPlayingVoice = playingUuid == e.uuid,
                                        voiceProgress = if (playingUuid == e.uuid) playProgress else 0f,
                                        onToggleVoicePlay = {
                                            val path = e.mediaLocalPath ?: return@AppleTimelineCard
                                            if (playingUuid == e.uuid) { voicePlayer.stop(); playingUuid = null; playProgress = 0f }
                                            else if (voicePlayer.play(e.uuid, path) { playingUuid = null; playProgress = 0f }) { playingUuid = e.uuid; playProgress = 0f }
                                        },
                                        onOpenImage = { p -> lightboxPath = p },
                                        onToggleDone = { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); onToggleDone(e) },
                                        onToggleSubtask = { subtaskId ->
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val updated = ActionSubtaskCodec.decode(e.subtasksJson).map { s -> if (s.id == subtaskId) s.copy(done = !s.done) else s }
                                            onUpdateEntry(e, e.content, e.amount, e.dueAt, e.reminderAt, e.priority, e.repeatRule, ActionSubtaskCodec.encode(updated))
                                        },
                                        onEditDetails = {
                                            if (e.isLocked) onOpenNoteEditor(e) else when (e.type) {
                                                EntryType.NOTE -> onOpenNoteEditor(e)
                                                EntryType.ACTION -> if (Meeting.isMeeting(e)) editingMeeting = e else editingActionEntry = e
                                                EntryType.OKR -> editingOkrEntry = e
                                                else -> editingEntry = e
                                            }
                                        },
                                        onSendSms = { onSendEntrySms(e) },
                                        onOpenMenu = { haptics.performHapticFeedback(HapticFeedbackType.LongPress); contextEntry = e }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (attachOpen) Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, indication = null) { attachOpen = false })
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().imePadding().padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            GlassDock(if (attachOpen) DockMode.ATTACH else DockMode.EDIT, Modifier.align(Alignment.BottomStart)) { mode ->
                if (mode == DockMode.ATTACH) AttachMenu(
                    onCamera = { attachOpen = false; onCaptureCamera() },
                    onGallery = { attachOpen = false; onPickGallery() },
                    onRecord = { attachOpen = false; onStartVoiceRecord() }
                ) else if (isRecordingVoice) {
                    VoiceRecordingBar(seconds = recordingSeconds, onCancel = onCancelVoiceRecord, onStopAndSave = onStopVoiceAndSave)
                } else Row(Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    val ink = MaterialTheme.colorScheme.onSurface
                    Box(Modifier.size(42.dp).clip(CircleShape).background(extra.note).iosPressScale { keyboard?.hide(); createMenuOpen = true }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "افزودن", tint = onAccent(), modifier = Modifier.size(26.dp))
                    }
                    // با شروع نوشتن، گیره و میکروفون جمع می‌شوند تا همه‌ی جا برای متن باشد
                    AnimatedVisibility(
                        visible = compText.isEmpty(),
                        enter = expandHorizontally(spring(dampingRatio = 0.80f, stiffness = 420f), expandFrom = Alignment.Start) + scaleIn(spring(0.75f, 420f), initialScale = 0.5f) + fadeIn(tween(160)),
                        exit = shrinkHorizontally(spring(dampingRatio = 0.9f, stiffness = 480f), shrinkTowards = Alignment.Start) + scaleOut(tween(150), targetScale = 0.5f) + fadeOut(tween(110))
                    ) {
                        Row(Modifier.padding(start = 4.dp)) {
                            DockButton(NotesGlyphs.Clip, "پیوست", ink) { keyboard?.hide(); attachOpen = true }
                            DockButton(Icons.Outlined.Mic, "ضبط صدا", ink) { onStartVoiceRecord() }
                        }
                    }
                    Box(Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 8.dp), contentAlignment = Alignment.CenterStart) {
                        if (compText.isEmpty()) Text(if (directSmsMode) "متن پیامک..." else "اینجا بنویسید…", fontSize = 16.sp, lineHeight = 26.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        BasicTextField(
                            value = compText, onValueChange = { compText = it }, maxLines = 5,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 26.sp, color = ink),
                            cursorBrush = SolidColor(extra.note),
                            modifier = Modifier.fillMaxWidth().focusRequester(noteFocus)
                        )
                    }
                    if (directSmsMode) DockButton(Icons.Rounded.Sms, "لغو پیامک", extra.sms) { directSmsMode = false }
                    AnimatedVisibility(visible = compText.isNotBlank(), enter = scaleIn(spring(0.7f, 420f), initialScale = 0.4f) + fadeIn(tween(140)), exit = scaleOut(tween(120)) + fadeOut(tween(100))) {
                        Box(Modifier.size(42.dp).clip(CircleShape).background(if (directSmsMode) extra.sms else extra.note).iosPressScale { submitQuickNote() }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = if (directSmsMode) "ثبت و پیامک" else "ثبت نکته", tint = if (directSmsMode) Color.White else onAccent(), modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }

        // منوی Haptic Long-Press (تک‌رنگ و شیشه‌ای ۲۶dp مطابق روح طراحی اپل)
        contextEntry?.let { target ->
            val monoInk = MaterialTheme.colorScheme.onSurface
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.20f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { contextEntry = null },
                contentAlignment = Alignment.Center
            ) {
                SarvakMenuSurface(modifier = Modifier.fillMaxWidth(0.78f)) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        if (target.isLocked) {
                            TimelineContextRow("باز کردن", Icons.Rounded.Lock, monoInk) { contextEntry = null; onOpenNoteEditor(target) }
                        } else if (target.mediaType == "image" || target.mediaType == "audio") {
                            val isImage = target.mediaType == "image"
                            if (isImage && !target.mediaLocalPath.isNullOrBlank()) {
                                TimelineContextRow("دیدن عکس", Icons.Rounded.PhotoLibrary, monoInk) { contextEntry = null; lightboxPath = target.mediaLocalPath }
                                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                            }
                            TimelineContextRow("نوشتن توضیح", Icons.Rounded.Edit, monoInk) { contextEntry = null; onOpenNoteEditor(target) }
                            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                            TimelineContextRow("اشتراک‌گذاری", Icons.Rounded.Share, monoInk) { contextEntry = null; PhoneUtils.shareFile(context, target.mediaLocalPath, if (isImage) "image/*" else "audio/*") }
                        } else {
                        when (target.type) {
                            EntryType.NOTE -> TimelineContextRow("ویرایش نکته", Icons.Rounded.Edit, monoInk) { contextEntry = null; onOpenNoteEditor(target) }
                            EntryType.ACTION -> if (Meeting.isMeeting(target)) TimelineContextRow("تغییر جلسه", Icons.Rounded.CalendarMonth, monoInk) { contextEntry = null; editingMeeting = target } else TimelineContextRow("زمان، اولویت و زیرمراحل", Icons.Rounded.Tune, monoInk) { contextEntry = null; editingActionEntry = target }
                            EntryType.OKR -> TimelineContextRow("ویرایش OKR", Icons.Rounded.TrackChanges, monoInk) { contextEntry = null; editingOkrEntry = target }
                            else -> TimelineContextRow("ویرایش", Icons.Rounded.Edit, monoInk) { contextEntry = null; editingEntry = target }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        TimelineContextRow("ارسال در پیامک", Icons.Rounded.Sms, monoInk) { contextEntry = null; onSendEntrySms(target) }
                        if (target.type != EntryType.ACTION) {
                            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                            TimelineContextRow("تبدیل به اقدام", Icons.Rounded.Checklist, monoInk) { contextEntry = null; onConvertEntryType(target, EntryType.ACTION) }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        TimelineContextRow("کپی متن", Icons.Rounded.ContentCopy, monoInk) { contextEntry = null; PhoneUtils.copyToClipboard(context, target.content) }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        TimelineContextRow("اشتراک‌گذاری", Icons.Rounded.Share, monoInk) { contextEntry = null; PhoneUtils.shareText(context, target.content) }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                        TimelineContextRow("حذف", Icons.Rounded.Delete, extra.red, extra.red) { contextEntry = null; onDeleteEntry(target) }
                    }
                }
            }
        }
    }

    if (createMenuOpen) {
        ModalBottomSheet(
            onDismissRequest = { createMenuOpen = false }, containerColor = extra.groupedBg,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
                Text("چه چیزی اضافه کنیم؟", fontSize = 20.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp))
                @Composable fun option(icon: ImageVector, label: String, hint: String, open: () -> Unit) = HubActionRow(icon, label, hint) { createMenuOpen = false; open() }
                HubCard {
                    option(NotesGlyphs.Compose, "نکته", "چیزی که باید درباره‌اش یادتان بماند") { showNoteDialog = true }
                    HubDivider()
                    option(Icons.Rounded.Checklist, "اقدام", "کاری که باید انجام شود") { showActionDialog = true }
                    HubDivider()
                    option(Icons.Rounded.CalendarMonth, "جلسه", "روز و ساعت، با یادآوری") { showMeeting = true }
                    HubDivider()
                    option(Icons.Rounded.Paid, "معامله", "پولی که گرفتید یا دادید") { showDealDialog = true }
                }
                Spacer(Modifier.height(14.dp))
                HubCard {
                    option(Icons.Rounded.TrackChanges, "OKR", "هدف سه‌ماهه و نشانه‌های رسیدن به آن") { showOkrDialog = true }
                    HubDivider()
                    option(Icons.Rounded.RateReview, "بازخورد", "نظر شما درباره‌ی کار این فرد") { showFeedbackDialog = true }
                    HubDivider()
                    option(Icons.Rounded.Sms, if (directSmsMode) "لغو حالت پیامک" else "پیامک", "متن را بفرستید و همین‌جا نگه دارید") { directSmsMode = !directSmsMode; if (directSmsMode) writeHere() }
                }
            }
        }
    }

    // ======== پنجره‌های جمع‌وجور شناور ========
    if (showNoteDialog) {
        NoteQuickDialog(
            initialContent = compText,
            onDismiss = { showNoteDialog = false },
            onConfirm = { txt, remAt, pinned, sendSms ->
                showNoteDialog = false
                onAddEntry(EntryType.NOTE, txt, null, null, remAt, 0, "", null, sendSms)
                compText = ""
                directSmsMode = false
            }
        )
    }
    if (showActionDialog) {
        ActionEditorSheet(
            title = "اقدام جدید",
            initialContent = compText,
            initialDueAt = null,
            initialReminderAt = null,
            initialPriority = 0,
            initialRepeatRule = "",
            initialSubtasks = emptyList(),
            showSmsToggle = true,
            onDismiss = { showActionDialog = false },
            onConfirm = { draft ->
                showActionDialog = false
                onAddEntry(EntryType.ACTION, draft.content, null, draft.dueAt, draft.reminderAt, draft.priority, draft.repeatRule, ActionSubtaskCodec.encode(draft.subtasks), draft.sendSms)
                compText = ""
                directSmsMode = false
            }
        )
    }
    if (showMeeting || editingMeeting != null) {
        val existing = editingMeeting
        fun close() { showMeeting = false; editingMeeting = null }
        MeetingSheet(
            initialAt = existing?.dueAt,
            initialTopic = existing?.let { Meeting.topic(it) } ?: compText.replace('\n', ' ').trim(),
            initialRemind = existing == null || existing.reminderAt != null,
            canSms = contact.phone.isNotBlank(),
            onDismiss = { close() },
            onConfirm = { draft ->
                close()
                if (existing == null) { compText = ""; directSmsMode = false }
                onSaveMeeting(existing, draft)
            }
        )
    }
    if (showDealDialog) {
        DealQuickDialog(
            currentBalance = balance,
            initialText = compText,
            onDismiss = { showDealDialog = false },
            onConfirm = { kind, desc, amount, sendSms ->
                showDealDialog = false
                val content = if (desc.isBlank()) "$kind — ${PersianDate.formatMoney(amount)}" else "$kind\n$desc"
                onAddEntry(EntryType.DEAL, content, amount, null, null, 0, "", null, sendSms)
                compText = ""
                directSmsMode = false
            }
        )
    }
    if (showFeedbackDialog) {
        FeedbackQuickDialog(
            initialContent = compText,
            onDismiss = { showFeedbackDialog = false },
            onConfirm = { content, sendSms ->
                showFeedbackDialog = false
                onAddEntry(EntryType.FEEDBACK, content, null, null, null, 0, "", null, sendSms)
                compText = ""
                directSmsMode = false
            }
        )
    }
    if (showOkrDialog) {
        GoalSheet(
            title = "هدف ${contact.name}",
            isNew = true,
            initialObjective = compText,
            onDismiss = { showOkrDialog = false },
            onConfirm = { obj, okrData, remAt ->
                showOkrDialog = false
                onAddEntry(EntryType.OKR, obj, null, remAt, remAt, 0, "", OkrCodec.encode(okrData), false)
                compText = ""
                directSmsMode = false
            }
        )
    }
    if (showBalanceDialog) {
        BalanceSummaryDialog(contactName = contact.name, balance = balance, onDismiss = { showBalanceDialog = false }, onAddDeal = { showDealDialog = true })
    }

    editingActionEntry?.let { target ->
        ActionEditorSheet(
            title = "تنظیمات اقدام",
            initialContent = target.content,
            initialDueAt = target.dueAt,
            initialReminderAt = target.reminderAt,
            initialPriority = target.priority,
            initialRepeatRule = target.repeatRule,
            initialSubtasks = ActionSubtaskCodec.decode(target.subtasksJson),
            showSmsToggle = false,
            onDismiss = { editingActionEntry = null },
            onConfirm = { draft ->
                editingActionEntry = null
                onUpdateEntry(target, draft.content, target.amount, draft.dueAt, draft.reminderAt, draft.priority, draft.repeatRule, ActionSubtaskCodec.encode(draft.subtasks))
            }
        )
    }

    editingOkrEntry?.let { target ->
        GoalSheet(
            title = "ویرایش هدف",
            isNew = false,
            initialObjective = target.content,
            initialData = OkrCodec.decode(target.subtasksJson),
            initialReminderAt = target.reminderAt,
            onDismiss = { editingOkrEntry = null },
            onConfirm = { obj, okrData, remAt ->
                editingOkrEntry = null
                onUpdateEntry(target, obj, target.amount, remAt, remAt, 0, "", OkrCodec.encode(okrData))
            }
        )
    }

    lightboxPath?.let { path -> ImageLightboxDialog(imagePath = path, onDismiss = { lightboxPath = null }) }

    editingEntry?.let { target ->
        var editText by remember(target.uuid) { mutableStateOf(target.content) }
        var editAmount by remember(target.uuid) { mutableStateOf(target.amount?.toString() ?: "") }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text("ویرایش ${target.type.label}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = editText, onValueChange = { editText = it }, label = { Text("متن") }, maxLines = 6, modifier = Modifier.fillMaxWidth())
                    if (target.type == EntryType.DEAL) {
                        OutlinedTextField(
                            value = editAmount,
                            onValueChange = { v -> editAmount = v.filter { it.isDigit() || it in '۰'..'۹' } },
                            label = { Text("مبلغ (تومان)") }, singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateEntry(target, editText.trim(), PersianDate.toLatinDigits(editAmount).toLongOrNull(), target.dueAt, target.reminderAt, target.priority, target.repeatRule, target.subtasksJson)
                        editingEntry = null
                    },
                    enabled = editText.isNotBlank()
                ) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { editingEntry = null }) { Text("انصراف") } }
        )
    }
}

@Composable
private fun ComposerActionChip(label: String, icon: ImageVector, fg: Color, bg: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .iosPressScale(pressedScale = 0.94f, onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.5.dp))
        Spacer(Modifier.width(3.dp))
        Text(label, fontFamily = Vazirmatn, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg, maxLines = 1, overflow = TextOverflow.Clip)
    }
}

/** تماس، گفتگو و گزینه‌ها در یک کپسول. گفتگو پیام‌رسان انتخاب‌شده‌ی همین فرد را باز می‌کند؛ نگه‌داشتن، فهرست را. */
@Composable
private fun ContactActions(
    hasPhone: Boolean,
    chosen: ChatChannel?,
    onReach: (ChatChannel) -> Unit,
    options: @Composable (changeApp: (() -> Unit)?, dismiss: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val ink = MaterialTheme.colorScheme.onSurface
    val chats = remember { ChatLauncher.available(context) - ChatChannel.CALL }
    val direct = chats.singleOrNull() ?: chosen?.takeIf { it in chats }
    var picking by remember { mutableStateOf(false) }
    var more by remember { mutableStateOf(false) }
    LiquidGlassSurface(shape = RoundedCornerShape(999.dp), elevation = 5.dp, modifier = Modifier.height(45.dp)) {
        Row(Modifier.height(45.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (hasPhone) {
                CapsuleIcon(NotesGlyphs.Phone, "تماس", ink) { onReach(ChatChannel.CALL) }
                Box {
                    CapsuleIcon(NotesGlyphs.Bubble, "گفتگو", ink, onLongClick = { picking = true }) { if (direct != null) onReach(direct) else picking = true }
                    SarvakDropdownMenu(expanded = picking, onDismissRequest = { picking = false }) {
                        chats.forEach { channel ->
                            val icon = remember(channel) { ChatLauncher.icon(context, channel)?.let { runCatching { it.toBitmap(96, 96).asImageBitmap() }.getOrNull() } }
                            DropdownMenuItem(
                                text = { Text(channel.label, fontSize = 17.sp, fontWeight = FontWeight.Normal) },
                                leadingIcon = {
                                    if (icon != null) Image(icon, contentDescription = null, modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)))
                                    else Icon(NotesGlyphs.Bubble, contentDescription = null, tint = ink, modifier = Modifier.size(22.dp))
                                },
                                trailingIcon = if (channel == chosen) ({ Icon(Icons.Rounded.Check, contentDescription = "انتخاب‌شده", tint = LocalSarvakColors.current.note, modifier = Modifier.size(20.dp)) }) else null,
                                onClick = { picking = false; onReach(channel) }
                            )
                        }
                    }
                }
            }
            Box {
                CapsuleIcon(NotesGlyphs.More, "گزینه‌ها", ink) { more = true }
                SarvakDropdownMenu(expanded = more, onDismissRequest = { more = false }) {
                    options(if (hasPhone && chats.size > 1 && direct != null) ({ more = false; picking = true }) else null) { more = false }
                }
            }
        }
    }
}

@Composable
private fun CapsuleIcon(icon: ImageVector, label: String, tint: Color, onLongClick: (() -> Unit)? = null, onClick: () -> Unit) {
    Box(Modifier.width(42.dp).height(45.dp).clip(CircleShape).iosPressClickable(onLongClick = onLongClick, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
    }
}

@Composable
private fun DockButton(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Box(Modifier.size(42.dp).iosPressScale(pressedScale = 1.16f, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(23.dp))
    }
}

@Composable
private fun ContactStatChip(label: String, icon: ImageVector, bg: Color, fg: Color, active: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.height(29.dp).clip(RoundedCornerShape(999.dp)).background(if (active) fg else bg).iosPressScale(onClick = onClick).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (active) Color.White else fg, modifier = Modifier.size(13.dp))
        Text(label, fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else fg)
    }
}

@Composable
private fun ComposerCircleBtn(icon: ImageVector, desc: String, tint: Color, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(extra.searchBg).iosPressScale(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun TimelineContextRow(label: String, icon: ImageVector, iconTint: Color = MaterialTheme.colorScheme.onSurface, textColor: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().iosPressClickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontFamily = Vazirmatn, fontSize = 15.sp, color = textColor)
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun VoiceRecordingBar(seconds: Int, onCancel: () -> Unit, onStopAndSave: () -> Unit) {
    val extra = LocalSarvakColors.current
    val inf = rememberInfiniteTransition(label = "rec")
    val alpha by inf.animateFloat(1f, 0.25f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "recDot")
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        IconButton(onClick = onCancel) { Icon(Icons.Rounded.Close, contentDescription = "لغو", tint = extra.red) }
        Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(extra.red.copy(alpha = alpha)))
        Text("در حال ضبط ویس... ${MediaUtils.formatDuration(seconds * 1000)}", style = MaterialTheme.typography.titleSmall, color = extra.red, modifier = Modifier.weight(1f))
        Button(onClick = onStopAndSave, colors = ButtonDefaults.buttonColors(containerColor = extra.note, contentColor = Color(0xFF1C1C1E)), shape = RoundedCornerShape(999.dp)) {
            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("توقف و ثبت")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppleTimelineCard(
    entry: EntryEntity,
    isPlayingVoice: Boolean,
    voiceProgress: Float,
    onToggleVoicePlay: () -> Unit,
    onOpenImage: (String) -> Unit,
    onToggleDone: () -> Unit,
    onToggleSubtask: (String) -> Unit,
    onEditDetails: () -> Unit,
    onSendSms: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val isAction = entry.type == EntryType.ACTION
    val isMeeting = Meeting.isMeeting(entry)
    val isOkr = entry.type == EntryType.OKR
    val okrColor = Color(0xFF5856D6)
    val pColor = if (isAction) { if (entry.isDone) extra.mutedText.copy(alpha = 0.4f) else priorityColor(entry.priority) } else extra.colorFor(entry.type)
    val accentStripeColor = when (entry.type) {
        EntryType.ACTION -> pColor
        EntryType.DEAL -> extra.deal
        EntryType.FEEDBACK -> extra.feedback
        EntryType.OKR -> okrColor
        EntryType.NOTE -> extra.note.copy(alpha = 0.55f)
    }

    val isOverdue = isAction && !entry.isDone && entry.dueAt != null && entry.dueAt < System.currentTimeMillis()
    val subtasks = remember(entry.subtasksJson, entry.type) { if (isAction) ActionSubtaskCodec.decode(entry.subtasksJson) else emptyList() }
    val okrData = remember(entry.subtasksJson, entry.type) { if (isOkr) OkrCodec.decode(entry.subtasksJson) else null }
    val doneSubtasks = subtasks.count { it.done }

    val checkScale by animateFloatAsState(if (entry.isDone) 1.08f else 1f, IosPopSpring, label = "chk")
    val isPaid = entry.content.startsWith("پرداخت") || entry.content.startsWith("فروش")
    val isReceived = entry.content.startsWith("دریافت") || entry.content.startsWith("خرید")

    val lines = remember(entry.content) { entry.content.lines().map { it.trim() }.filter { it.isNotEmpty() && it !in listOf("☐", "□", "|") } }
    val firstLine = if (isMeeting) Meeting.topic(entry).ifBlank { "جلسه" } else lines.firstOrNull().orEmpty()
    val restLines = lines.drop(1).joinToString(" ")
    val subtlePillBg = if (extra.groupedBg == Color(0xFF000000)) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)
    val monoInk = MaterialTheme.colorScheme.onSurface

    if (!entry.isLocked && (entry.mediaType == "image" || entry.mediaType == "audio")) {
        // عکس و صدا کارت سفید نیستند تا از یادداشت و کار قبل و بعدشان جدا دیده شوند
        val isImage = entry.mediaType == "image"
        val caption = entry.content.trim().takeIf { it.isNotEmpty() && it != "تصویر پیوست‌شده" && it != "یادداشت صوتی" }
        Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            if (isImage) PhotoBubble(entry.mediaLocalPath, onClick = onOpenImage, onLongClick = onOpenMenu)
            else Box(Modifier.fillMaxWidth(0.86f).clip(RoundedCornerShape(14.dp)).iosPressClickable(onLongClick = onOpenMenu, onClick = onToggleVoicePlay)) {
                VoiceNoteBubble(isPlaying = isPlayingVoice, progress = voiceProgress, durationMs = entry.mediaDurationMs, onTogglePlay = onToggleVoicePlay)
            }
            if (caption != null) Text(caption, fontSize = 15.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 4, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.iosPressClickable(onLongClick = onOpenMenu, onClick = onEditDetails).padding(start = 6.dp, top = 6.dp))
            Text("${if (isImage) "عکس" else "صدا"} · ${PersianDate.formatTime(entry.createdAt)}", fontSize = 12.sp, color = extra.mutedText, modifier = Modifier.padding(start = 6.dp, top = 5.dp))
        }
        return
    }

    if (entry.isLocked) {
        Surface(
            modifier = Modifier.fillMaxWidth().iosPressClickable(baseColor = Color.Transparent, onLongClick = onOpenMenu, onClick = onEditDetails),
            shape = RoundedCornerShape(22.dp),
            color = extra.cardBg
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("نکته‌ی قفل‌شده", fontFamily = Vazirmatn, fontSize = 15.sp, color = monoInk, modifier = Modifier.weight(1f))
                Text(PersianDate.formatTime(entry.createdAt), fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                Box(modifier = Modifier.size(28.dp).clip(CircleShape).iosPressScale(onClick = onOpenMenu), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "گزینه‌ها", tint = extra.mutedText, modifier = Modifier.size(20.dp))
                }
            }
        }
        return
    }

    if (isOkr && okrData != null) {
        GoalCard(entry, okrData, onOpenMenu, onEditDetails)
        return
    }

    Surface(
        modifier = Modifier.fillMaxWidth().iosPressClickable(baseColor = Color.Transparent, onLongClick = onOpenMenu, onClick = {
            onEditDetails()
        }),
        shape = RoundedCornerShape(22.dp),
        color = extra.cardBg
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                // هر نوع نشان و رنگ خودش را دارد تا هنگام مرور، چشم زود پیدایش کند
                val kindColor = when {
                    isMeeting -> Color(0xFFFF3B30)
                    entry.type == EntryType.NOTE -> extra.noteText
                    entry.type == EntryType.ACTION -> Color(0xFF007AFF)
                    entry.type == EntryType.DEAL -> extra.deal
                    else -> extra.feedback
                }
                Box(Modifier.size(28.dp).clip(RoundedCornerShape(9.dp)).background(kindColor.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                    Icon(
                        when {
                            isMeeting -> Icons.Rounded.CalendarMonth
                            entry.type == EntryType.NOTE -> NotesGlyphs.Note
                            entry.type == EntryType.ACTION -> Icons.Rounded.Checklist
                            entry.type == EntryType.DEAL -> Icons.Rounded.Paid
                            else -> Icons.Rounded.RateReview
                        }, contentDescription = null, tint = kindColor, modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(Modifier.width(9.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isMeeting) Meeting.TITLE else if (entry.type == EntryType.NOTE) TimelineFilter.NOTE.label else entry.type.label,
                        fontFamily = Vazirmatn,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = kindColor
                    )
                    if (isAction && entry.priority > 0) {
                        val pr = ActionPriority.fromLevel(entry.priority)
                        Text("· ${pr.label}", fontFamily = Vazirmatn, fontSize = 12.sp, color = if (entry.priority >= 2) extra.red else extra.mutedText)
                    }
                    if (isAction && entry.repeatRule.isNotEmpty()) {
                        Text("· ${ActionRepeat.fromKey(entry.repeatRule).label}", fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                    }
                    if (entry.type == EntryType.FEEDBACK) {
                        Text(
                            text = if (entry.isDone) "· انجام شد" else "· در حال انجام",
                            fontFamily = Vazirmatn,
                            fontSize = 12.sp,
                            color = extra.mutedText,
                            modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggleDone)
                        )
                    }
                    if (entry.sentViaSms && entry.smsStatus != SmsStatus.CANCELLED) {
                        Text("· پیامک‌شده", fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                    }
                }
                Text(PersianDate.formatTime(entry.createdAt), fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                Box(modifier = Modifier.size(28.dp).clip(CircleShape).iosPressScale(onClick = onOpenMenu), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "گزینه‌ها", tint = extra.mutedText, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.Top) {
                if (isAction) {
                    Box(
                        modifier = Modifier.padding(top = 2.dp, end = 12.dp).size(24.dp).scale(checkScale).clip(CircleShape)
                            .background(if (entry.isDone) extra.note else Color.Transparent)
                            .border(1.8.dp, if (entry.isDone) extra.note else Color(0xFFC7C7CC), CircleShape)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggleDone),
                        contentAlignment = Alignment.Center
                    ) { if (entry.isDone) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp)) }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = firstLine, maxLines = 3, overflow = TextOverflow.Ellipsis, fontFamily = Vazirmatn, fontSize = if (isAction || isOkr) 16.sp else 15.5.sp, lineHeight = 24.sp,
                        fontWeight = if (isAction || isOkr || restLines.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                        textDecoration = if (isAction && entry.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (isAction && entry.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface
                    )
                    if (restLines.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
                        Text(restLines, maxLines = 3, overflow = TextOverflow.Ellipsis, fontFamily = Vazirmatn, fontSize = 14.5.sp, lineHeight = 23.sp, color = if (isAction && entry.isDone) extra.mutedText else extra.bodyText)
                    }
                }
            }

            if (isAction && subtasks.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("مراحل اقدام", fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                        Text("${PersianDate.toPersianDigits(doneSubtasks.toString())} از ${PersianDate.toPersianDigits(subtasks.size.toString())}", fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                    }
                    val progress by animateFloatAsState(doneSubtasks.toFloat() / subtasks.size.coerceAtLeast(1), spring(dampingRatio = 0.8f, stiffness = 360f), label = "subP")
                    LinearProgressIndicator(progress = { progress }, color = extra.note, trackColor = extra.hairline, modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(99.dp)))
                    subtasks.forEach { st ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onToggleSubtask(st.id) }.padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(if (st.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, contentDescription = null, tint = if (st.done) extra.note else extra.mutedText, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(st.text, fontFamily = Vazirmatn, fontSize = 13.5.sp, textDecoration = if (st.done) TextDecoration.LineThrough else TextDecoration.None, color = if (st.done) extra.mutedText else extra.bodyText)
                        }
                    }
                }
            }


            if (entry.amount != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(subtlePillBg).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(PersianDate.formatMoney(entry.amount), fontFamily = Vazirmatn, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = monoInk)
                    if (isPaid || isReceived) {
                        Text((if (isPaid) "پرداختی / طلب" else "دریافتی / بدهی") + (if (entry.isDone) " · تسویه شد" else ""), fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = if (isPaid) extra.mutedText else extra.red)
                    }
                }
            }

            val displayTime = if (isMeeting) entry.dueAt else entry.reminderAt ?: entry.dueAt
            if (displayTime != null) {
                Spacer(Modifier.height(8.dp))
                val dueFg = when { entry.isDone -> extra.mutedText; isOverdue -> extra.red; else -> extra.mutedText }
                Row(
                    modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { if (isAction || isOkr) onEditDetails() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(if (entry.reminderAt != null && !entry.isDone) Icons.Rounded.NotificationsActive else Icons.Rounded.Schedule, contentDescription = null, tint = dueFg, modifier = Modifier.size(13.5.dp))
                    Text(
                        text = if (isMeeting) Meeting.whenLabel(displayTime) else (if (isOverdue) "گذشته از موعد · " else if (entry.reminderAt != null) "یادآوری · " else "موعد · ") +
                            "${PersianDate.formatShortDate(displayTime)} · ${PersianDate.formatTime(displayTime)}",
                        fontFamily = Vazirmatn, fontSize = 12.sp, color = dueFg
                    )
                }
            }


        }
    }
}

/** هدف تنها کارت رنگی پر صفحه است تا بین ماه‌ها نوشته یک نگاه برای پیدا کردنش کافی باشد. */
@Composable
private fun GoalCard(entry: EntryEntity, data: OkrData, onOpenMenu: () -> Unit, onEdit: () -> Unit) {
    val soft = Color.White.copy(alpha = 0.80f)
    val progress by animateFloatAsState(data.overallProgress / 100f, spring(dampingRatio = 0.8f, stiffness = 360f), label = "goalRing")
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF6361DE), Color(0xFF4745B8))))
            .iosPressClickable(pressColor = Color.White.copy(alpha = 0.10f), onLongClick = onOpenMenu, onClick = onEdit)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.TrackChanges, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Text("OKR", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(start = 7.dp))
            Text(data.period, fontSize = 13.sp, color = soft, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 8.dp))
            Text(PersianDate.formatTime(entry.createdAt), fontSize = 12.sp, color = soft)
            Box(Modifier.size(28.dp).iosPressScale(onClick = onOpenMenu), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.MoreHoriz, contentDescription = "گزینه‌ها", tint = soft, modifier = Modifier.size(20.dp))
            }
        }
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(progress = { 1f }, color = Color.White.copy(alpha = 0.22f), strokeWidth = 6.dp, trackColor = Color.Transparent, modifier = Modifier.fillMaxSize())
                CircularProgressIndicator(progress = { progress }, color = Color.White, strokeWidth = 6.dp, trackColor = Color.Transparent, strokeCap = StrokeCap.Round, modifier = Modifier.fillMaxSize())
                Text("${PersianDate.toPersianDigits(data.overallProgress.toString())}٪", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Text(
                entry.content.trim(), fontSize = 17.sp, lineHeight = 27.sp, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis,
                color = Color.White, modifier = Modifier.weight(1f).padding(start = 14.dp)
            )
        }
        if (data.keyResults.isNotEmpty()) Spacer(Modifier.height(10.dp))
        data.keyResults.forEach { kr ->
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(kr.title, fontSize = 14.sp, lineHeight = 22.sp, color = Color.White.copy(alpha = 0.92f), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text("${PersianDate.toPersianDigits(kr.progress.toString())}٪", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }
        if (entry.reminderAt != null) Text("یادآوری · ${PersianDate.formatShortDate(entry.reminderAt)} · ${PersianDate.formatTime(entry.reminderAt)}", fontSize = 12.sp, color = soft, modifier = Modifier.padding(top = 8.dp))
    }
}
