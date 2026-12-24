package ir.sarvak.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import ir.sarvak.app.ui.components.BalanceSummaryDialog
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.DealQuickDialog
import ir.sarvak.app.ui.components.FeedbackQuickDialog
import ir.sarvak.app.ui.components.ImageLightboxDialog
import ir.sarvak.app.ui.components.ImageNotePreview
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.NoteQuickDialog
import ir.sarvak.app.ui.components.OkrQuickDialog
import ir.sarvak.app.ui.components.SmallBadge
import ir.sarvak.app.ui.components.TypePill
import ir.sarvak.app.ui.components.VoiceNoteBubble
import ir.sarvak.app.ui.components.categoryColor
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.components.priorityColor
import ir.sarvak.app.ui.theme.IosPopSpring
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.ui.theme.colorFor
import ir.sarvak.app.ui.theme.softFor
import ir.sarvak.app.util.ActionSubtaskCodec
import ir.sarvak.app.util.BalanceCalculator
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.OkrCodec
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.VoicePlayer
import kotlinx.coroutines.delay

private enum class TimelineFilter(val label: String) {
    ALL("همه"),
    ACTION("اقدام"),
    NOTE("یادداشت"),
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

    var filter by remember { mutableStateOf(TimelineFilter.ALL) }
    var compText by remember { mutableStateOf("") }
    var directSmsMode by remember { mutableStateOf(false) }

    // پنجره‌های جمع‌وجور و شناور برای همه بخش‌ها (غیر تمام‌صفحه)
    var showNoteDialog by remember { mutableStateOf(false) }
    var showActionDialog by remember { mutableStateOf(false) }
    var showDealDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var showOkrDialog by remember { mutableStateOf(false) }
    var showBalanceDialog by remember { mutableStateOf(false) }

    var editingActionEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var editingOkrEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var editingEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var contextEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var showMediaSheet by remember { mutableStateOf(false) }
    var lightboxPath by remember { mutableStateOf<String?>(null) }

    val balance = remember(entries) { BalanceCalculator.compute(entries) }
    val openActionsCount = remember(entries) { entries.count { it.type == EntryType.ACTION && !it.isDone } }
    val okrCount = remember(entries) { entries.count { it.type == EntryType.OKR } }
    val smsCount = remember(entries) { entries.count { it.sentViaSms && it.smsStatus != SmsStatus.CANCELLED } }
    val isEmployee = contact.category == ContactCategory.EMPLOYEE.key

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
        while (playingUuid != null && voicePlayer.isPlaying()) {
            val dur = voicePlayer.durationMs().coerceAtLeast(1)
            playProgress = (voicePlayer.currentPositionMs().toFloat() / dur).coerceIn(0f, 1f)
            delay(120)
        }
        if (playingUuid != null && !voicePlayer.isPlaying()) {
            playingUuid = null
            playProgress = 0f
        }
    }

    val filteredEntries = remember(entries, filter) {
        entries.filter { e ->
            when (filter) {
                TimelineFilter.ALL -> true
                TimelineFilter.NOTE -> e.type == EntryType.NOTE
                TimelineFilter.ACTION -> e.type == EntryType.ACTION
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
        for (e in filteredEntries) {
            val lbl = PersianDate.formatShortDate(e.createdAt)
            if (lbl != lastDateLabel) {
                out.add(TimelineRow.DateHeader(lbl))
                lastDateLabel = lbl
            }
            out.add(TimelineRow.EntryItem(e))
        }
        out
    }

    val listState = rememberLazyListState()
    LaunchedEffect(rows.size) {
        if (rows.isNotEmpty()) listState.animateScrollToItem(rows.lastIndex)
    }

    Box(modifier = Modifier.fillMaxSize().background(extra.groupedBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                    LiquidGlassSurface(
                        shape = CircleShape,
                        elevation = 6.dp,
                        modifier = Modifier.size(40.dp).iosPressScale(pressedScale = 0.94f) {
                            keyboard?.hide()
                            voicePlayer.stop()
                            onBack()
                        }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = "بازگشت", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp)
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onEditContact)
                    ) {
                        Box(
                            modifier = Modifier.then(
                                if (contact.isPinned) Modifier.border(2.dp, extra.note, CircleShape).padding(2.dp) else Modifier
                            )
                        ) {
                            ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = 46.dp, photoUri = contact.avatarUri)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = contact.name, fontFamily = Vazirmatn, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (contact.category.isNotBlank()) {
                                    val lbl = ir.sarvak.app.ui.components.resolveCategoryLabel(contact.category, customCategories)
                                    val cCol = ir.sarvak.app.ui.components.resolveCategoryColor(contact.category, customCategories)
                                    if (lbl.isNotBlank()) {
                                        Box(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(cCol.copy(alpha = 0.14f)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                            Text(lbl, fontFamily = Vazirmatn, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = cCol)
                                        }
                                    }
                                }
                            }
                            val sub = listOf(contact.company, contact.phone).filter { it.isNotBlank() }.joinToString(" · ")
                            if (sub.isNotBlank()) {
                                Text(
                                    text = sub, fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText,
                                    style = MaterialTheme.typography.labelSmall.copy(textDirection = if (contact.company.isBlank()) TextDirection.Ltr else TextDirection.Rtl),
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(10.dp))
                                Text("خصوصی · پیامکی", fontFamily = Vazirmatn, fontSize = 10.5.sp, color = extra.mutedText, maxLines = 1)
                            }
                        }
                    }

                    LiquidGlassSurface(shape = RoundedCornerShape(999.dp), elevation = 6.dp, modifier = Modifier.height(40.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 3.dp)) {
                            if (contact.phone.isNotBlank()) {
                                HeaderPillIcon(Icons.Rounded.Call, "تماس", MaterialTheme.colorScheme.onSurface) { PhoneUtils.openDialer(context, contact.phone) }
                            }
                            HeaderPillIcon(Icons.Rounded.Info, "پروفایل", MaterialTheme.colorScheme.onSurface, onEditContact)
                            HeaderPillIcon(Icons.Rounded.PushPin, "سنجاق", if (contact.isPinned) extra.note else MaterialTheme.colorScheme.onSurface) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePin()
                            }
                        }
                    }
                }

                // نوار مانده بدهی/طلب و آمار کلیدی پروفایل مخاطب
                if (balance.dealCount > 0 || openActionsCount > 0 || okrCount > 0 || isEmployee || smsCount > 0) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (balance.dealCount > 0) {
                            item {
                                val net = balance.netBalance
                                val bCol = when {
                                    net > 0L -> extra.sms
                                    net < 0L -> extra.red
                                    else -> extra.mutedText
                                }
                                val bTxt = when {
                                    net > 0L -> "طلب: ${PersianDate.formatMoney(net)}"
                                    net < 0L -> "بدهی: ${PersianDate.formatMoney(-net)}"
                                    else -> "تسویه‌شده"
                                }
                                ContactStatChip(bTxt, Icons.Rounded.AccountBalanceWallet, bCol.copy(alpha = 0.13f), bCol, false) {
                                    showBalanceDialog = true
                                }
                            }
                        }
                        if (openActionsCount > 0) {
                            item {
                                ContactStatChip("${PersianDate.toPersianDigits(openActionsCount.toString())} اقدام باز", Icons.Rounded.Checklist, extra.actionSoft, extra.action, filter == TimelineFilter.ACTION) {
                                    filter = if (filter == TimelineFilter.ACTION) TimelineFilter.ALL else TimelineFilter.ACTION
                                }
                            }
                        }
                        if (okrCount > 0 || isEmployee) {
                            item {
                                val okrCol = Color(0xFF5856D6)
                                ContactStatChip(
                                    label = if (okrCount > 0) "${PersianDate.toPersianDigits(okrCount.toString())} OKR" else "ثبت OKR کارمند",
                                    icon = Icons.Rounded.TrackChanges,
                                    bg = okrCol.copy(alpha = 0.13f),
                                    fg = okrCol,
                                    active = filter == TimelineFilter.OKR
                                ) {
                                    if (okrCount > 0) filter = if (filter == TimelineFilter.OKR) TimelineFilter.ALL else TimelineFilter.OKR
                                    else showOkrDialog = true
                                }
                            }
                        }
                        if (smsCount > 0) {
                            item {
                                ContactStatChip("${PersianDate.toPersianDigits(smsCount.toString())} پیامک", Icons.Rounded.Sms, extra.smsSoft, extra.sms, filter == TimelineFilter.SMS) {
                                    filter = if (filter == TimelineFilter.SMS) TimelineFilter.ALL else TimelineFilter.SMS
                                }
                            }
                        }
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

            // نوار فیلتر افقی
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TimelineFilter.entries) { f ->
                    val active = filter == f
                    val pillBg by animateColorAsState(
                        if (active) (if (isDark) Color.White else Color(0xFF1C1C1E))
                        else (if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)),
                        tween(180), label = "fBg"
                    )
                    val pillFg by animateColorAsState(
                        if (active) (if (isDark) Color.Black else Color.White)
                        else (if (isDark) Color(0xFFEBEBF5) else Color(0xFF3A3A3C)),
                        tween(180), label = "fFg"
                    )
                    Box(
                        modifier = Modifier.height(34.dp).clip(RoundedCornerShape(999.dp)).background(pillBg).iosPressScale(pressedScale = 0.94f) { filter = f }.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(f.label, fontFamily = Vazirmatn, fontSize = 13.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium, color = pillFg)
                    }
                }
            }

            // لیست تایم‌لاین با فاصله‌گذاری سخاوتمندانه
            if (rows.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = 72.dp, photoUri = contact.avatarUri)
                        Spacer(Modifier.height(14.dp))
                        Text(contact.name, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text("از دکمه‌های رنگی پایین پنجره ثبت یادداشت، اقدام، معامله، بازخورد یا OKR را باز کنید.", style = MaterialTheme.typography.bodySmall, color = extra.mutedText)
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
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
                                    Surface(color = extra.searchBg, shape = RoundedCornerShape(999.dp)) {
                                        Text(row.label, fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = extra.mutedText, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                                    }
                                }
                            }
                            is TimelineRow.EntryItem -> {
                                val e = row.entry
                                val currentEntry by rememberUpdatedState(e)
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        when (value) {
                                            SwipeToDismissBoxValue.StartToEnd -> { onSendEntrySms(currentEntry); false }
                                            SwipeToDismissBoxValue.EndToStart -> { onDeleteEntry(currentEntry); true }
                                            SwipeToDismissBoxValue.Settled -> false
                                        }
                                    }
                                )
                                SwipeToDismissBox(
                                    state = dismissState,
                                    modifier = Modifier.animateItem(),
                                    backgroundContent = {
                                        val dir = dismissState.dismissDirection
                                        if (dir != SwipeToDismissBoxValue.Settled) {
                                            val isSms = dir == SwipeToDismissBoxValue.StartToEnd
                                            Box(
                                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp)).background((if (isSms) extra.sms else extra.red).copy(alpha = 0.90f)).padding(horizontal = 22.dp),
                                                contentAlignment = if (isSms) Alignment.CenterStart else Alignment.CenterEnd
                                            ) { Icon(if (isSms) Icons.Rounded.Sms else Icons.Rounded.Delete, contentDescription = null, tint = Color.White) }
                                        }
                                    }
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
                                            when (e.type) {
                                                EntryType.NOTE -> onOpenNoteEditor(e)
                                                EntryType.ACTION -> editingActionEntry = e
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

            // داک شیشه‌ای پایین: دکمه‌های بازکننده پنجره جمع‌وجور هر بخش + فیلد سریع یادداشت
            LiquidGlassSurface(
                shape = RoundedCornerShape(26.dp),
                elevation = 12.dp,
                alphaLight = 0.92f,
                alphaDark = 0.88f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .padding(bottom = 10.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .animateContentSize(spring(dampingRatio = 0.84f, stiffness = 380f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                    if (isRecordingVoice) {
                        VoiceRecordingBar(seconds = recordingSeconds, onCancel = onCancelVoiceRecord, onStopAndSave = onStopVoiceAndSave)
                    } else {
                        // ردیف ۱: همه ۵ دکمه رنگی آیکون‌دار بدون برش روی یک ردیف
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ComposerActionChip("یادداشت", Icons.Rounded.Description, Color(0xFFB8860B), extra.noteSoft, Modifier.weight(1f)) { showNoteDialog = true }
                            ComposerActionChip("اقدام", Icons.Rounded.Checklist, extra.action, extra.actionSoft, Modifier.weight(0.95f)) { showActionDialog = true }
                            ComposerActionChip("معامله", Icons.Rounded.Paid, extra.deal, extra.dealSoft, Modifier.weight(1f)) { showDealDialog = true }
                            ComposerActionChip("بازخورد", Icons.Rounded.RateReview, extra.feedback, extra.feedbackSoft, Modifier.weight(1f)) { showFeedbackDialog = true }
                            val okrCol = Color(0xFF5856D6)
                            ComposerActionChip(
                                label = "OKR",
                                icon = Icons.Rounded.TrackChanges,
                                fg = if (isEmployee) Color.White else okrCol,
                                bg = if (isEmployee) okrCol else extra.softFor(EntryType.OKR),
                                modifier = Modifier.weight(0.82f)
                            ) { showOkrDialog = true }
                        }

                        Spacer(Modifier.height(10.dp))

                        // ردیف ۲: ثبت سریع یادداشت ۱خطی + دوربین + ویس + پیامک
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            ComposerCircleBtn(Icons.Rounded.CameraAlt, "عکس", extra.bodyText) { showMediaSheet = true }
                            ComposerCircleBtn(Icons.Rounded.Mic, "ویس", extra.bodyText) { haptics.performHapticFeedback(HapticFeedbackType.LongPress); onStartVoiceRecord() }
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)).background(extra.searchBg).padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (compText.isEmpty()) Text("یادداشت سریع بنویسید...", fontFamily = Vazirmatn, fontSize = 14.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                BasicTextField(
                                    value = compText, onValueChange = { compText = it }, maxLines = 3,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                    cursorBrush = SolidColor(extra.note),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            val smsBg by animateColorAsState(if (directSmsMode) Color(0xFF34C759) else extra.searchBg, tween(160), label = "smsBg")
                            Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(smsBg).iosPressScale { directSmsMode = !directSmsMode }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Sms, contentDescription = "ارسال پیامک", tint = if (directSmsMode) Color.White else extra.mutedText, modifier = Modifier.size(18.dp))
                            }
                            val canQuickSend = compText.isNotBlank()
                            val sendScale by animateFloatAsState(if (canQuickSend) 1f else 0.88f, IosPopSpring, label = "sendS")
                            Box(
                                modifier = Modifier.size(40.dp).scale(sendScale).clip(CircleShape)
                                    .background(if (!canQuickSend) extra.searchBg else if (directSmsMode) Color(0xFF34C759) else extra.note)
                                    .iosPressScale(enabled = canQuickSend) { submitQuickNote() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "ثبت", tint = if (canQuickSend) Color.White else extra.mutedText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // منوی Haptic Long-Press
        contextEntry?.let { target ->
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.22f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { contextEntry = null },
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassSurface(shape = RoundedCornerShape(22.dp), elevation = 16.dp, modifier = Modifier.fillMaxWidth(0.78f)) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        when (target.type) {
                            EntryType.NOTE -> TimelineContextRow("ویرایش کامل یادداشت (Apple Notes)", Icons.Rounded.Edit, Color(0xFFB8860B)) { contextEntry = null; onOpenNoteEditor(target) }
                            EntryType.ACTION -> TimelineContextRow("زمان، اولویت و زیرمراحل", Icons.Rounded.Tune, extra.action) { contextEntry = null; editingActionEntry = target }
                            EntryType.OKR -> TimelineContextRow("ویرایش OKR و درصد پیشرفت", Icons.Rounded.TrackChanges, Color(0xFF5856D6)) { contextEntry = null; editingOkrEntry = target }
                            else -> TimelineContextRow("ویرایش", Icons.Rounded.Edit) { contextEntry = null; editingEntry = target }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        TimelineContextRow("ارسال در پیامک", Icons.Rounded.Sms, extra.sms) { contextEntry = null; onSendEntrySms(target) }
                        if (target.type != EntryType.ACTION) {
                            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                            TimelineContextRow("تبدیل به اقدام", Icons.Rounded.Checklist, extra.action) { contextEntry = null; onConvertEntryType(target, EntryType.ACTION) }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        TimelineContextRow("کپی متن", Icons.Rounded.ContentCopy) { contextEntry = null; PhoneUtils.copyToClipboard(context, target.content) }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        TimelineContextRow("اشتراک‌گذاری", Icons.Rounded.Share) { contextEntry = null; PhoneUtils.shareText(context, target.content) }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                        TimelineContextRow("حذف", Icons.Rounded.Delete, extra.red, extra.red) { contextEntry = null; onDeleteEntry(target) }
                    }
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
            }
        )
    }
    if (showOkrDialog) {
        OkrQuickDialog(
            title = "OKR جدید · ${contact.name}",
            initialObjective = compText,
            onDismiss = { showOkrDialog = false },
            onConfirm = { obj, okrData, remAt ->
                showOkrDialog = false
                onAddEntry(EntryType.OKR, obj, null, remAt, remAt, 0, "", OkrCodec.encode(okrData), false)
                compText = ""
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
        OkrQuickDialog(
            title = "ویرایش OKR",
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

    if (showMediaSheet) {
        ModalBottomSheet(onDismissRequest = { showMediaSheet = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("افزودن تصویر", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 4.dp))
                Surface(color = extra.groupedBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(modifier = Modifier.fillMaxWidth().iosPressClickable { showMediaSheet = false; onPickGallery() }.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = extra.note)
                            Text("انتخاب عکس از گالری", style = MaterialTheme.typography.bodyLarge)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 50.dp))
                        Row(modifier = Modifier.fillMaxWidth().iosPressClickable { showMediaSheet = false; onCaptureCamera() }.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = extra.note)
                            Text("عکاسی با دوربین", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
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

@Composable
private fun HeaderPillIcon(icon: ImageVector, desc: String, tint: Color, onClick: () -> Unit) {
    Box(modifier = Modifier.size(34.dp).clip(CircleShape).iosPressScale(onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(18.dp))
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
        Button(onClick = onStopAndSave, colors = ButtonDefaults.buttonColors(containerColor = extra.note), shape = RoundedCornerShape(999.dp)) {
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

    val lines = remember(entry.content) { entry.content.split("\n") }
    val firstLine = lines.firstOrNull().orEmpty()
    val restLines = if (lines.size > 1) lines.drop(1).joinToString("\n") else ""
    val stripeWidthDp = if (isAction || isOkr) 5.dp else 3.5.dp

    Surface(
        modifier = Modifier.fillMaxWidth().iosPressClickable(baseColor = Color.Transparent, onLongClick = onOpenMenu, onClick = {
            if (isAction || isOkr || entry.type == EntryType.NOTE) onEditDetails()
        }),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = if ((isAction && !entry.isDone) || isOkr) 2.5.dp else 1.dp,
        color = extra.cardBg
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.matchParentSize()) {
                Box(modifier = Modifier.align(Alignment.CenterStart).width(stripeWidthDp).fillMaxSize().background(accentStripeColor))
            }

            Column(modifier = Modifier.fillMaxWidth().padding(start = stripeWidthDp + 14.dp, end = 16.dp, top = 14.dp, bottom = 14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                        TypePill(entry.type)
                        if (isOkr && okrData != null) {
                            SmallBadge(okrData.period, extra.softFor(EntryType.OKR), okrColor)
                            val ov = okrData.overallProgress
                            val stCol = if (ov >= 80) extra.sms else if (ov >= 40) okrColor else Color(0xFFFF9500)
                            val stLbl = if (ov >= 80) "عالی / تکمیل" else if (ov >= 40) "روی مسیر" else "نیاز به توجه"
                            SmallBadge(stLbl, stCol.copy(alpha = 0.13f), stCol)
                        }
                        if (isAction && entry.priority > 0) {
                            val pr = ActionPriority.fromLevel(entry.priority)
                            val pc = priorityColor(entry.priority)
                            Row(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(pc.copy(alpha = 0.13f)).padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.Flag, contentDescription = null, tint = pc, modifier = Modifier.size(12.dp))
                                Text(pr.label, fontFamily = Vazirmatn, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = pc)
                            }
                        }
                        if (isAction && entry.repeatRule.isNotEmpty()) {
                            Row(modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(extra.dealSoft).padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = extra.deal, modifier = Modifier.size(12.dp))
                                Text(ActionRepeat.fromKey(entry.repeatRule).label, fontFamily = Vazirmatn, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = extra.deal)
                            }
                        }
                        if (entry.type == EntryType.FEEDBACK) {
                            Row(
                                modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(if (entry.isDone) extra.smsSoft else extra.feedbackSoft).iosPressScale(onClick = onToggleDone).padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(if (entry.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.TrackChanges, contentDescription = null, tint = if (entry.isDone) extra.sms else extra.feedback, modifier = Modifier.size(12.dp))
                                Text(if (entry.isDone) "انجام شد" else "در حال انجام", fontFamily = Vazirmatn, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (entry.isDone) extra.sms else extra.feedback)
                            }
                        }
                        if (entry.sentViaSms && entry.smsStatus != SmsStatus.CANCELLED) {
                            SmallBadge("✓ ${entry.smsStatus.label}", extra.smsSoft, extra.sms)
                        }
                    }

                    Box(modifier = Modifier.size(28.dp).clip(CircleShape).iosPressScale(onClick = onOpenMenu), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "گزینه‌ها", tint = extra.mutedText, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.Top) {
                    if (isAction) {
                        Box(
                            modifier = Modifier.padding(top = 1.dp, end = 12.dp).size(26.dp).scale(checkScale).clip(CircleShape)
                                .background(if (entry.isDone) extra.sms else Color.Transparent)
                                .border(2.dp, if (entry.isDone) extra.sms else priorityColor(entry.priority), CircleShape)
                                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggleDone),
                            contentAlignment = Alignment.Center
                        ) { if (entry.isDone) Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = firstLine, fontFamily = Vazirmatn, fontSize = if (isAction || isOkr) 16.sp else 15.5.sp, lineHeight = 25.sp,
                            fontWeight = if (isAction || isOkr || restLines.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                            textDecoration = if (isAction && entry.isDone) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (isAction && entry.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface
                        )
                        if (restLines.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(restLines, fontFamily = Vazirmatn, fontSize = 14.5.sp, lineHeight = 23.sp, color = if (isAction && entry.isDone) extra.mutedText else extra.bodyText)
                        }
                    }
                }

                // نمایش گرافیکی OKR کارمند
                if (isOkr && okrData != null) {
                    Spacer(Modifier.height(10.dp))
                    val overall = okrData.overallProgress
                    val animOv by animateFloatAsState(overall / 100f, spring(dampingRatio = 0.8f, stiffness = 360f), label = "okrProg")
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(extra.softFor(EntryType.OKR).copy(alpha = 0.7f)).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("پیشرفت کل OKR", fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = okrColor)
                            Text("${PersianDate.toPersianDigits(overall.toString())}٪", fontFamily = Vazirmatn, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = okrColor)
                        }
                        LinearProgressIndicator(progress = { animOv }, color = if (overall >= 80) extra.sms else okrColor, trackColor = Color.White.copy(alpha = 0.6f), modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)))
                        okrData.keyResults.forEach { kr ->
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(kr.title, fontFamily = Vazirmatn, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                                    Text("${PersianDate.toPersianDigits(kr.progress.toString())}٪", fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = okrColor)
                                }
                                LinearProgressIndicator(progress = { kr.progress / 100f }, color = okrColor.copy(alpha = 0.85f), trackColor = Color.White.copy(alpha = 0.5f), modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(999.dp)))
                            }
                        }
                    }
                }

                // زیرمراحل اقدام
                if (isAction && subtasks.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(extra.searchBg.copy(alpha = 0.7f)).padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("مراحل اقدام", fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = extra.mutedText)
                            Text("${PersianDate.toPersianDigits(doneSubtasks.toString())} از ${PersianDate.toPersianDigits(subtasks.size.toString())} انجام شد", fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = if (doneSubtasks == subtasks.size) extra.sms else extra.action)
                        }
                        val progress by animateFloatAsState(doneSubtasks.toFloat() / subtasks.size.coerceAtLeast(1), spring(dampingRatio = 0.8f, stiffness = 360f), label = "subP")
                        LinearProgressIndicator(progress = { progress }, color = if (doneSubtasks == subtasks.size) extra.sms else priorityColor(entry.priority), trackColor = extra.hairline, modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(99.dp)))
                        subtasks.forEach { st ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onToggleSubtask(st.id) }.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(if (st.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, contentDescription = null, tint = if (st.done) extra.sms else extra.mutedText, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(st.text, fontFamily = Vazirmatn, fontSize = 13.5.sp, textDecoration = if (st.done) TextDecoration.LineThrough else TextDecoration.None, color = if (st.done) extra.mutedText else extra.bodyText)
                            }
                        }
                    }
                }

                if (entry.mediaType == "image") { Spacer(Modifier.height(10.dp)); ImageNotePreview(localPath = entry.mediaLocalPath, onClick = onOpenImage) }
                if (entry.mediaType == "audio") { Spacer(Modifier.height(10.dp)); VoiceNoteBubble(isPlaying = isPlayingVoice, progress = voiceProgress, durationMs = entry.mediaDurationMs, onTogglePlay = onToggleVoicePlay) }

                if (entry.amount != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(extra.dealSoft.copy(alpha = 0.75f)).padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(PersianDate.formatMoney(entry.amount), fontFamily = Vazirmatn, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = extra.deal)
                        if (isPaid || isReceived) {
                            Row(
                                modifier = Modifier.clip(RoundedCornerShape(999.dp)).background(if (isPaid) extra.smsSoft else extra.red.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(if (isPaid) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward, contentDescription = null, tint = if (isPaid) extra.sms else extra.red, modifier = Modifier.size(13.dp))
                                Text(if (isPaid) "پرداختی / طلب" else "دریافتی / بدهی", fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = if (isPaid) extra.sms else extra.red)
                            }
                        }
                    }
                }

                // بج موعد / ریماندر اعلان
                val displayTime = entry.reminderAt ?: entry.dueAt
                if (displayTime != null) {
                    Spacer(Modifier.height(10.dp))
                    val hasAlarm = entry.reminderAt != null && !entry.isDone
                    val dueBg = when { entry.isDone -> extra.searchBg; isOverdue -> extra.red.copy(alpha = 0.12f); else -> extra.actionSoft }
                    val dueFg = when { entry.isDone -> extra.mutedText; isOverdue -> extra.red; else -> extra.action }
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(dueBg).iosPressScale { if (isAction || isOkr) onEditDetails() }.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(if (isOverdue) Icons.Rounded.Warning else if (hasAlarm) Icons.Rounded.NotificationsActive else Icons.Rounded.Schedule, contentDescription = null, tint = dueFg, modifier = Modifier.size(14.dp))
                        Text(
                            text = (if (isOverdue) "گذشته از موعد · " else if (hasAlarm) "یادآوری: " else "موعد: ") +
                                "${PersianDate.formatShortDate(displayTime)} · ساعت ${PersianDate.formatTime(displayTime)}",
                            fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = dueFg
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(PersianDate.formatTime(entry.createdAt), fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (isAction || isOkr || entry.type == EntryType.NOTE) {
                            val pillBg = when {
                                isOkr -> extra.softFor(EntryType.OKR)
                                isAction -> extra.actionSoft
                                else -> extra.noteSoft
                            }
                            val pillFg = when {
                                isOkr -> okrColor
                                isAction -> extra.action
                                else -> Color(0xFFB8860B)
                            }
                            val pillIcon = if (entry.type == EntryType.NOTE) Icons.Rounded.Edit else Icons.Rounded.Tune
                            val pillLabel = when {
                                isOkr -> "بروزرسانی"
                                isAction -> "تنظیمات"
                                else -> "ویرایش"
                            }
                            Row(
                                modifier = Modifier.height(30.dp).clip(RoundedCornerShape(999.dp)).background(pillBg).iosPressScale(pressedScale = 0.94f, onClick = onEditDetails).padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(pillIcon, contentDescription = null, tint = pillFg, modifier = Modifier.size(13.dp))
                                Text(pillLabel, fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = pillFg)
                            }
                        }
                        Row(
                            modifier = Modifier.height(30.dp).clip(RoundedCornerShape(999.dp)).background(extra.smsSoft).iosPressScale(pressedScale = 0.94f, onClick = onSendSms).padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms, modifier = Modifier.size(13.dp))
                            Text(if (entry.sentViaSms && entry.smsStatus == SmsStatus.SENT) "ارسال مجدد" else "پیامک", fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = extra.sms)
                        }
                    }
                }
            }
        }
    }
}
