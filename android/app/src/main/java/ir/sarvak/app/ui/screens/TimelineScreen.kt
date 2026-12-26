package ir.sarvak.app.ui.screens

import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.geometry.Rect
import ir.sarvak.app.ui.components.reached
import ir.sarvak.app.ui.components.isChatCard
import ir.sarvak.app.ui.components.chatPaper
import ir.sarvak.app.ui.components.chatGrey
import ir.sarvak.app.ui.components.SendFlight
import ir.sarvak.app.ui.components.FlyingBubble
import ir.sarvak.app.ui.components.ChatRow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.key
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.util.ActionLanes
import ir.sarvak.app.util.ActionLane
import ir.sarvak.app.ui.components.CardQuestion
import ir.sarvak.app.ui.components.CardLink
import ir.sarvak.app.ui.components.GlassCard
import ir.sarvak.app.ui.components.EntryEditCard
import ir.sarvak.app.ui.components.GoalCard
import ir.sarvak.app.ui.components.NoteCard
import ir.sarvak.app.ui.components.FeedbackCard
import ir.sarvak.app.ui.components.DealCard
import ir.sarvak.app.ui.components.BalanceCard
import ir.sarvak.app.ui.components.MeetingCard
import ir.sarvak.app.ui.components.ActionPlan
import ir.sarvak.app.ui.components.ActionForm
import ir.sarvak.app.ui.components.ActionCard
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
import ir.sarvak.app.ui.components.MeetingDraft
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.ImageLightboxDialog
import ir.sarvak.app.ui.components.LiquidGlassSurface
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
import ir.sarvak.app.ui.components.InkThumb
import ir.sarvak.app.util.Ink
import ir.sarvak.app.util.Outcomes
import ir.sarvak.app.ui.components.TickCircle
import ir.sarvak.app.ui.components.landing
import ir.sarvak.app.util.isLocked
import androidx.compose.runtime.derivedStateOf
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
    data class DateHeader(val day: Long) : TimelineRow()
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
    onToggleLock: () -> Unit,
    onEditContact: () -> Unit,
    onOpenNoteEditor: (EntryEntity) -> Unit = {},
    onSaveAction: (existing: EntryEntity?, plan: ActionPlan) -> Unit,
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

    var onSending: (String, Boolean) -> Unit = { _, _ -> }
    fun submitQuickNote() {
        val txt = compText.trim()
        if (txt.isEmpty()) return
        onSending(txt, directSmsMode)
        onAddEntry(EntryType.NOTE, txt, null, null, null, 0, "", null, directSmsMode)
        compText = ""
        directSmsMode = false
        keyboard?.hide()
    }

    LaunchedEffect(Unit) { ir.sarvak.app.util.SendSound.prepare(context) }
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
        // مثل گفتگوی واتس‌اپ: قدیمی بالا، تازه پایین. فهرست از پایین چیده می‌شود، پس تازه‌ترین اول می‌آید و تاریخ بعد از نوشته‌های همان روز
        val out = mutableListOf<TimelineRow>()
        val sorted = filteredEntries.sortedByDescending { it.createdAt }
        sorted.forEachIndexed { i, e ->
            out.add(TimelineRow.EntryItem(e))
            val older = sorted.getOrNull(i + 1)
            if (older == null || PersianDate.fromMillis(older.createdAt) != PersianDate.fromMillis(e.createdAt)) out.add(TimelineRow.DateHeader(e.createdAt))
        }
        out
    }

    val needsNextStep = filter == TimelineFilter.ALL && entries.none { !it.isDone && (it.type == EntryType.ACTION || it.type == EntryType.OKR) }
    // هر فرد و هر دسته از پایین، یعنی از تازه‌ترین، باز می‌شود
    val listState = key(contact.uuid, filter) { rememberLazyListState() }
    val newest = (rows.firstOrNull() as? TimelineRow.EntryItem)?.entry?.uuid
    LaunchedEffect(newest, needsNextStep) { if (rows.isNotEmpty()) listState.animateScrollToItem(0) }

    val paper = chatPaper()
    var flight by remember { mutableStateOf<SendFlight?>(null) }
    val fieldAt = remember { arrayOf(Rect.Zero) }
    onSending = { text, sms -> if (filter == TimelineFilter.ALL || filter == TimelineFilter.NOTE) { ir.sarvak.app.ui.components.Landing.ghost = true; flight = SendFlight(text, sms, fieldAt[0]) } }
    // پشت سر هم‌ها یک دسته‌اند؛ دنباله و عکس فقط کنار آخری می‌آید
    val lastOfGroup = remember(rows) {
        rows.mapIndexedNotNull { i, row ->
            val e = (row as? TimelineRow.EntryItem)?.entry ?: return@mapIndexedNotNull null
            val next = (rows.getOrNull(i - 1) as? TimelineRow.EntryItem)?.entry
            e.uuid.takeIf { next == null || reached(next) != reached(e) || isChatCard(next) }
        }.toSet()
    }
    val lastSms = remember(filteredEntries) { filteredEntries.filter { reached(it) }.maxByOrNull { it.createdAt } }

    Box(modifier = Modifier.fillMaxSize().background(paper)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding()
                .then(if (contextEntry != null) Modifier.blur(18.dp) else Modifier)
        ) {
            // مثل آی‌مسیج: عکس وسط، نام زیرش؛ بازگشت چپ و تماس راست
            val narrow = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 385
            val face = if (narrow) 42.dp else 54.dp
            Box(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = if (narrow) 10.dp else 16.dp).padding(top = 8.dp, bottom = 2.dp)) {
                NotesBackButton(onClick = { keyboard?.hide(); voicePlayer.stop(); onBack() })
                Column(Modifier.align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                    Column(
                        Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onEditContact),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(if (contact.isPinned) Modifier.border(2.dp, extra.note, CircleShape).padding(3.dp) else Modifier) {
                            ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = if (contact.isPinned) face - 6.dp else face, photoUri = contact.avatarUri)
                        }
                        LiquidGlassSurface(shape = CircleShape, elevation = 3.dp, modifier = Modifier.padding(top = 3.dp).widthIn(max = 250.dp)) {
                            Row(Modifier.padding(start = 13.dp, end = 8.dp, top = 2.dp, bottom = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                if (contact.isLocked) Icon(NotesGlyphs.Lock, contentDescription = "قفل‌شده", tint = extra.note, modifier = Modifier.size(14.dp))
                                Text(contact.name, fontSize = 15.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                    val money = when {
                        balance.dealCount == 0 -> ""
                        balance.netBalance > 0L -> "طلب ${PersianDate.formatMoney(balance.netBalance)}"
                        balance.netBalance < 0L -> "بدهی ${PersianDate.formatMoney(-balance.netBalance)}"
                        else -> "تسویه‌شده"
                    }.removeSuffix(" تومان")
                    if (contact.company.isNotBlank() || money.isNotEmpty()) Row(Modifier.padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (contact.company.isNotBlank()) Text(contact.company, fontSize = 12.5.sp, lineHeight = 19.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                        if (contact.company.isNotBlank() && money.isNotEmpty()) Text("·", fontSize = 12.5.sp, lineHeight = 19.sp, color = extra.mutedText)
                        if (money.isNotEmpty()) Text(money, fontSize = 12.5.sp, lineHeight = 19.sp, color = extra.mutedText, maxLines = 1, modifier = Modifier.clickable { showBalanceDialog = true })
                    }
                }
                Box(Modifier.align(Alignment.TopEnd)) {
                    ContactActions(hasPhone = contact.phone.isNotBlank(), chosen = chatChoice, onReach = onReach) { changeApp, dismiss ->
                        DropdownMenuItem(text = { Text("ویرایش مشخصات") }, onClick = { dismiss(); onEditContact() })
                        DropdownMenuItem(text = { Text(if (contact.isPinned) "برداشتن سنجاق" else "سنجاق") }, onClick = { dismiss(); onTogglePin() })
                        DropdownMenuItem(text = { Text(if (contact.isLocked) "برداشتن قفل" else "قفل کردن گفتگو") }, onClick = { dismiss(); onToggleLock() })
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
                        ChatHub {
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
                Box(Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                    state = listState,
                    reverseLayout = true,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.Bottom)
                ) {
                    if (needsNextStep) item(key = "next_step") {
                        ChatHub(Modifier.padding(start = 16.dp, end = 16.dp, top = 10.dp)) { HubActionRow(Icons.Rounded.Checklist, "قدم بعدی چیست؟", "کار باز یا جلسه‌ای با ${contact.name} ندارید") { showActionDialog = true } }
                    }
                    items(
                        count = rows.size,
                        key = { idx ->
                            when (val r = rows[idx]) {
                                is TimelineRow.DateHeader -> "day_${PersianDate.formatDate(r.day)}"
                                is TimelineRow.EntryItem -> "ent_${r.entry.uuid}"
                            }
                        }
                    ) { idx ->
                        when (val row = rows[idx]) {
                            is TimelineRow.DateHeader -> {
                                Box(modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 6.dp), contentAlignment = Alignment.Center) {
                                    DayChip(row.day)
                                }
                            }
                            is TimelineRow.EntryItem -> {
                                val e = row.entry
                                val currentEntry by rememberUpdatedState(e)
                                SwipeRow(
                                    key = e.uuid,
                                    group = swipeGroup,
                                    modifier = Modifier.animateItem(fadeInSpec = null, placementSpec = spring(dampingRatio = 0.78f, stiffness = 260f, visibilityThreshold = IntOffset.VisibilityThreshold)).padding(bottom = if (e.uuid in lastOfGroup) 5.dp else 0.dp),
                                    leading = if (e.isLocked) null else SwipeAction("پیامک", Icons.Rounded.Sms, extra.sms) { onSendEntrySms(currentEntry) },
                                    trailing = SwipeAction("حذف", Icons.Rounded.Delete, extra.red) { onDeleteEntry(currentEntry) }
                                ) {
                                    ChatRow(
                                        entry = e, contact = contact, last = e.uuid in lastOfGroup,
                                        receipt = if (e.uuid != lastSms?.uuid) null else if (e.smsStatus == SmsStatus.SENT) "پیامک شد" else "در برنامه‌ی پیامک باز شد",
                                        isPlayingVoice = playingUuid == e.uuid,
                                        voiceProgress = if (playingUuid == e.uuid) playProgress else 0f,
                                        onToggleVoicePlay = {
                                            val path = e.mediaLocalPath ?: return@ChatRow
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
                                        onOpen = {
                                            if (e.isLocked) onOpenNoteEditor(e) else when (e.type) {
                                                EntryType.NOTE -> onOpenNoteEditor(e)
                                                EntryType.ACTION -> if (Meeting.isMeeting(e)) editingMeeting = e else editingActionEntry = e
                                                EntryType.OKR -> editingOkrEntry = e
                                                else -> editingEntry = e
                                            }
                                        },
                                        onOpenMenu = { haptics.performHapticFeedback(HapticFeedbackType.LongPress); contextEntry = e }
                                    )
                                }
                            }
                        }
                    }
                }
                    // هنگام ورق زدن، تاریخ همان جایی که می‌بینیم بالای صفحه می‌ماند
                    val topDay by remember(rows, needsNextStep, listState) {
                        derivedStateOf {
                            val top = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index?.minus(if (needsNextStep) 1 else 0) ?: return@derivedStateOf null
                            when (val r = rows.getOrNull(top)) {
                                is TimelineRow.EntryItem -> r.entry.createdAt
                                else -> null
                            }
                        }
                    }
                    var shownDay by remember { mutableStateOf<Long?>(null) }
                    LaunchedEffect(topDay, listState.isScrollInProgress) {
                        if (listState.isScrollInProgress) shownDay = topDay else { delay(900); shownDay = null }
                    }
                    androidx.compose.animation.AnimatedVisibility(shownDay != null, Modifier.align(Alignment.TopCenter), enter = fadeIn(tween(120)), exit = fadeOut(tween(260))) {
                        var last by remember { mutableStateOf(shownDay ?: 0L) }
                        shownDay?.let { last = it }
                        DayChip(last, Modifier.padding(top = 8.dp), floating = true)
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
                } else Row(Modifier.fillMaxWidth().padding(7.dp), verticalAlignment = Alignment.CenterVertically) {
                    val ink = MaterialTheme.colorScheme.onSurface
                    DockButton(Icons.Rounded.Add, "افزودن", ink) { keyboard?.hide(); createMenuOpen = true }
                    Box(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 7.dp), contentAlignment = Alignment.CenterStart) {
                        if (compText.isEmpty()) Text(if (directSmsMode) "متن پیامک..." else "اینجا بنویسید…", fontSize = 17.sp, lineHeight = 27.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        BasicTextField(
                            value = compText, onValueChange = { compText = it }, maxLines = 5,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 27.sp, color = ink),
                            cursorBrush = SolidColor(extra.note),
                            modifier = Modifier.fillMaxWidth().focusRequester(noteFocus).onGloballyPositioned { fieldAt[0] = it.boundsInRoot() }
                        )
                    }
                    // با شروع نوشتن، گیره و میکروفون جمع می‌شوند و دکمه‌ی فرستادن جایشان می‌آید
                    AnimatedVisibility(
                        visible = compText.isEmpty() && !directSmsMode,
                        enter = expandHorizontally(spring(dampingRatio = 0.80f, stiffness = 420f), expandFrom = Alignment.End) + scaleIn(spring(0.75f, 420f), initialScale = 0.5f) + fadeIn(tween(160)),
                        exit = shrinkHorizontally(spring(dampingRatio = 0.9f, stiffness = 480f), shrinkTowards = Alignment.End) + scaleOut(tween(150), targetScale = 0.5f) + fadeOut(tween(110))
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DockButton(NotesGlyphs.Clip, "پیوست", ink) { keyboard?.hide(); attachOpen = true }
                            DockButton(Icons.Outlined.Mic, "ضبط صدا", ink) { onStartVoiceRecord() }
                        }
                    }
                    if (directSmsMode) DockButton(Icons.Rounded.Sms, "لغو پیامک", extra.sms) { directSmsMode = false }
                    AnimatedVisibility(visible = compText.isNotBlank(), enter = scaleIn(spring(0.7f, 420f), initialScale = 0.4f) + fadeIn(tween(140)), exit = scaleOut(tween(120)) + fadeOut(tween(100))) {
                        Box(Modifier.padding(start = if (directSmsMode) 8.dp else 0.dp).size(42.dp).clip(CircleShape).background(if (directSmsMode) extra.sms else extra.note).iosPressScale { submitQuickNote() }, contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = if (directSmsMode) "ثبت و پیامک" else "ثبت نکته", tint = if (directSmsMode) Color.White else onAccent(), modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }

        flight?.let { f -> FlyingBubble(f) { if (flight === f) flight = null } }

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

    // ======== کارت‌های کوچک وسط صفحه ========
    if (createMenuOpen) GlassCard(onLeave = { createMenuOpen = false }) {
        @Composable fun option(icon: ImageVector, label: String, open: () -> Unit) = CardLink(label, icon = icon) { createMenuOpen = false; open() }
        CardQuestion("چه چیزی اضافه کنیم؟")
        Column {
            option(NotesGlyphs.Compose, "نکته") { showNoteDialog = true }
            option(Icons.Rounded.Checklist, "اقدام") { showActionDialog = true }
            option(Icons.Rounded.CalendarMonth, "جلسه") { showMeeting = true }
            option(Icons.Rounded.Paid, "معامله") { showDealDialog = true }
            option(Icons.Rounded.TrackChanges, "هدف (OKR)") { showOkrDialog = true }
            option(Icons.Rounded.RateReview, "بازخورد") { showFeedbackDialog = true }
            option(Icons.Rounded.Sms, if (directSmsMode) "لغو حالت پیامک" else "پیامک") { directSmsMode = !directSmsMode; if (directSmsMode) writeHere() }
        }
    }
    fun used() { compText = ""; directSmsMode = false }
    if (showNoteDialog) NoteCard(compText, onDismiss = { showNoteDialog = false }) { text, remind, pinned, sms ->
        showNoteDialog = false
        onAddEntry(EntryType.NOTE, text, null, null, remind, 0, "", null, sms)
        used()
    }
    if (showActionDialog || editingActionEntry != null) {
        val existing = editingActionEntry
        key(existing) {
            ActionCard(
                form = remember { ActionForm(existing?.let { OverviewEntryItem(it, contact.name, contact.phone) }, existing?.let { ActionLanes.of(it) } ?: ActionLane.GIVEN, compText.trim()) },
                people = emptyList(), owner = contact,
                onClose = { plan ->
                    showActionDialog = false; editingActionEntry = null
                    if (plan != null) { onSaveAction(existing, plan); if (existing == null) used() }
                },
                onDelete = existing?.let { { editingActionEntry = null; onDeleteEntry(it) } }
            )
        }
    }
    if (showMeeting || editingMeeting != null) {
        val existing = editingMeeting
        fun close() { showMeeting = false; editingMeeting = null }
        MeetingCard(
            isNew = existing == null,
            initialAt = existing?.dueAt,
            initialTopic = existing?.let { Meeting.topic(it) } ?: compText.replace('\n', ' ').trim(),
            initialRemind = existing == null || existing.reminderAt != null,
            canSms = contact.phone.isNotBlank(),
            onDelete = existing?.let { { close(); onDeleteEntry(it) } },
            onDismiss = { close() },
            onConfirm = { draft -> close(); if (existing == null) used(); onSaveMeeting(existing, draft) }
        )
    }
    if (showDealDialog) DealCard(balance, compText, onDismiss = { showDealDialog = false }) { kind, desc, amount, sms ->
        showDealDialog = false
        val content = if (desc.isBlank()) "$kind — ${PersianDate.formatMoney(amount)}" else "$kind\n$desc"
        onAddEntry(EntryType.DEAL, content, amount, null, null, 0, "", null, sms)
        used()
    }
    if (showFeedbackDialog) FeedbackCard(compText, onDismiss = { showFeedbackDialog = false }) { content, sms ->
        showFeedbackDialog = false
        onAddEntry(EntryType.FEEDBACK, content, null, null, null, 0, "", null, sms)
        used()
    }
    if (showOkrDialog) GoalCard("هدف ${contact.name}", isNew = true, initialObjective = compText, onDismiss = { showOkrDialog = false }) { goal, data, remind ->
        showOkrDialog = false
        onAddEntry(EntryType.OKR, goal, null, remind, remind, 0, "", OkrCodec.encode(data), false)
        used()
    }
    editingOkrEntry?.let { target ->
        GoalCard("هدف ${contact.name}", isNew = false, target.content, OkrCodec.decode(target.subtasksJson), target.reminderAt, onDismiss = { editingOkrEntry = null }) { goal, data, remind ->
            editingOkrEntry = null
            onUpdateEntry(target, goal, target.amount, remind, remind, 0, "", OkrCodec.encode(data))
        }
    }
    if (showBalanceDialog) BalanceCard(contact.name, balance, onDismiss = { showBalanceDialog = false }) { showDealDialog = true }

    lightboxPath?.let { path -> ImageLightboxDialog(imagePath = path, onDismiss = { lightboxPath = null }) }

    editingEntry?.let { target ->
        EntryEditCard(target, onDismiss = { editingEntry = null }) { text, amount ->
            editingEntry = null
            onUpdateEntry(target, text, amount, target.dueAt, target.reminderAt, target.priority, target.repeatRule, target.subtasksJson)
        }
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
    Box(Modifier.size(42.dp).clip(CircleShape).background(LocalSarvakColors.current.mutedText.copy(alpha = 0.10f)).iosPressScale(pressedScale = 1.1f, onClick = onClick), contentAlignment = Alignment.Center) {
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

/** «پنجشنبه ۴ دی ۱۴۰۵» وسط صفحه، مثل جداکننده‌ی روزها در پیام‌رسان. */
@Composable
private fun DayChip(day: Long, modifier: Modifier = Modifier, floating: Boolean = false) {
    val extra = LocalSarvakColors.current
    Surface(modifier, shape = CircleShape, color = if (floating) extra.cardBg else Color.Transparent, shadowElevation = if (floating) 4.dp else 0.dp) {
        Text(PersianDate.formatFullDay(day), fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = extra.mutedText, modifier = Modifier.padding(horizontal = 13.dp, vertical = 4.dp))
    }
}

/** کارت راهنما روی زمینه‌ی سفید گفتگو، هم‌رنگ حباب‌ها. */
@Composable
private fun ChatHub(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalSarvakColors provides LocalSarvakColors.current.copy(cardBg = chatGrey().copy(alpha = 0.6f))) { HubCard(modifier, content) }
}
