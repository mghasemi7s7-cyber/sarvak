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
                                    if (lbl.isNotBlank()) {
                                        Text(
                                            text = "· $lbl",
                                            fontFamily = Vazirmatn,
                                            fontSize = 12.sp,
                                            color = extra.mutedText,
                                            maxLines = 1
                                        )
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
                            val balanceMeta = if (balance.dealCount > 0) {
                                when {
                                    balance.netBalance > 0L -> "طلب ${PersianDate.formatMoney(balance.netBalance)}"
                                    balance.netBalance < 0L -> "بدهی ${PersianDate.formatMoney(-balance.netBalance)}"
                                    else -> "تسویه‌شده"
                                }
                            } else "خصوصی · پیامکی"
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.then(if (balance.dealCount > 0) Modifier.clickable { showBalanceDialog = true } else Modifier)
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(10.dp))
                                Text(balanceMeta, fontFamily = Vazirmatn, fontSize = 10.5.sp, color = extra.mutedText, maxLines = 1)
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
                Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = 76.dp, photoUri = contact.avatarUri)
                        Text(contact.name, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.height(4.dp))
                        // دکمه اصلی ثبت یادداشت دقیقاً در مرکز صفحه مخاطب (مطابق درخواست کاربر)
                        Button(
                            onClick = { showNoteDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extra.note,
                                contentColor = if (isDark) Color.Black else Color.White
                            ),
                            shape = RoundedCornerShape(999.dp),
                            contentPadding = PaddingValues(horizontal = 26.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("نوشتن یادداشت جدید", fontFamily = Vazirmatn, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                        // دسترسی سریع آرام و تک‌رنگ به سایر بخش‌ها
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val monoFg = MaterialTheme.colorScheme.onSurface
                            val softBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE9E9EE)
                            ComposerActionChip("اقدام", Icons.Rounded.Checklist, monoFg, softBg) { showActionDialog = true }
                            ComposerActionChip("معامله", Icons.Rounded.Paid, monoFg, softBg) { showDealDialog = true }
                            ComposerActionChip("بازخورد", Icons.Rounded.RateReview, monoFg, softBg) { showFeedbackDialog = true }
                            ComposerActionChip("OKR", Icons.Rounded.TrackChanges, monoFg, softBg) { showOkrDialog = true }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                    Text(row.label, fontFamily = Vazirmatn, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = extra.mutedText)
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

            // داک شیشه‌ای آرام و تک‌رنگ پایین (بدون شلوغی رنگی)
            LiquidGlassSurface(
                shape = RoundedCornerShape(26.dp),
                elevation = 12.dp,
                alphaLight = 0.94f,
                alphaDark = 0.90f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 10.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .animateContentSize(spring(dampingRatio = 0.84f, stiffness = 380f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                    if (isRecordingVoice) {
                        VoiceRecordingBar(seconds = recordingSeconds, onCancel = onCancelVoiceRecord, onStopAndSave = onStopVoiceAndSave)
                    } else {
                        val monoFg = MaterialTheme.colorScheme.onSurface
                        val subtleBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ComposerActionChip("یادداشت", Icons.Rounded.Description, monoFg, subtleBg, Modifier.weight(1f)) { showNoteDialog = true }
                            ComposerActionChip("اقدام", Icons.Rounded.Checklist, monoFg, subtleBg, Modifier.weight(0.95f)) { showActionDialog = true }
                            ComposerActionChip("معامله", Icons.Rounded.Paid, monoFg, subtleBg, Modifier.weight(1f)) { showDealDialog = true }
                            ComposerActionChip("بازخورد", Icons.Rounded.RateReview, monoFg, subtleBg, Modifier.weight(1f)) { showFeedbackDialog = true }
                            ComposerActionChip("OKR", Icons.Rounded.TrackChanges, monoFg, subtleBg, Modifier.weight(0.82f)) { showOkrDialog = true }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            ComposerCircleBtn(Icons.Rounded.CameraAlt, "عکس", monoFg) { showMediaSheet = true }
                            ComposerCircleBtn(Icons.Rounded.Mic, "ویس", monoFg) { haptics.performHapticFeedback(HapticFeedbackType.LongPress); onStartVoiceRecord() }
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp)).background(subtleBg).padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (compText.isEmpty()) Text("یادداشت سریع...", fontFamily = Vazirmatn, fontSize = 14.5.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                BasicTextField(
                                    value = compText, onValueChange = { compText = it }, maxLines = 3,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                    cursorBrush = SolidColor(extra.note),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            val smsBg by animateColorAsState(if (directSmsMode) Color(0xFF34C759) else subtleBg, tween(160), label = "smsBg")
                            Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(smsBg).iosPressScale { directSmsMode = !directSmsMode }, contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Sms, contentDescription = "ارسال پیامک", tint = if (directSmsMode) Color.White else extra.mutedText, modifier = Modifier.size(18.dp))
                            }
                            val canQuickSend = compText.isNotBlank()
                            val sendScale by animateFloatAsState(if (canQuickSend) 1f else 0.88f, IosPopSpring, label = "sendS")
                            Box(
                                modifier = Modifier.size(40.dp).scale(sendScale).clip(CircleShape)
                                    .background(if (!canQuickSend) subtleBg else if (directSmsMode) Color(0xFF34C759) else extra.note)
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

        // منوی Haptic Long-Press (تک‌رنگ و شیشه‌ای ۲۶dp مطابق روح طراحی اپل)
        contextEntry?.let { target ->
            val monoInk = MaterialTheme.colorScheme.onSurface
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.20f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { contextEntry = null },
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassSurface(shape = RoundedCornerShape(26.dp), elevation = 20.dp, alphaLight = 0.95f, alphaDark = 0.90f, modifier = Modifier.fillMaxWidth(0.78f)) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        when (target.type) {
                            EntryType.NOTE -> TimelineContextRow("ویرایش کامل یادداشت", Icons.Rounded.Edit, monoInk) { contextEntry = null; onOpenNoteEditor(target) }
                            EntryType.ACTION -> TimelineContextRow("زمان، اولویت و زیرمراحل", Icons.Rounded.Tune, monoInk) { contextEntry = null; editingActionEntry = target }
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
    val subtlePillBg = if (extra.groupedBg == Color(0xFF000000)) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)
    val monoInk = MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = Modifier.fillMaxWidth().iosPressClickable(baseColor = Color.Transparent, onLongClick = onOpenMenu, onClick = {
            if (isAction || isOkr || entry.type == EntryType.NOTE) onEditDetails()
        }),
        shape = RoundedCornerShape(22.dp),
        color = extra.cardBg
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.type.label,
                        fontFamily = Vazirmatn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = extra.mutedText
                    )
                    if (isOkr && okrData != null) {
                        Text("· ${okrData.period} · ${PersianDate.toPersianDigits(okrData.overallProgress.toString())}٪", fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                    }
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
                        text = firstLine, fontFamily = Vazirmatn, fontSize = if (isAction || isOkr) 16.sp else 15.5.sp, lineHeight = 24.sp,
                        fontWeight = if (isAction || isOkr || restLines.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                        textDecoration = if (isAction && entry.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (isAction && entry.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface
                    )
                    if (restLines.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
                        Text(restLines, fontFamily = Vazirmatn, fontSize = 14.5.sp, lineHeight = 23.sp, color = if (isAction && entry.isDone) extra.mutedText else extra.bodyText)
                    }
                }
            }

            if (isOkr && okrData != null) {
                Spacer(Modifier.height(10.dp))
                val overall = okrData.overallProgress
                val animOv by animateFloatAsState(overall / 100f, spring(dampingRatio = 0.8f, stiffness = 360f), label = "okrProg")
                LinearProgressIndicator(progress = { animOv }, color = extra.note, trackColor = extra.hairline, modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp)))
                if (okrData.keyResults.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    okrData.keyResults.forEach { kr ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("• ${kr.title}", fontFamily = Vazirmatn, fontSize = 13.sp, color = extra.bodyText, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${PersianDate.toPersianDigits(kr.progress.toString())}٪", fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = extra.mutedText)
                        }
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

            if (entry.mediaType == "image") { Spacer(Modifier.height(10.dp)); ImageNotePreview(localPath = entry.mediaLocalPath, onClick = onOpenImage) }
            if (entry.mediaType == "audio") { Spacer(Modifier.height(10.dp)); VoiceNoteBubble(isPlaying = isPlayingVoice, progress = voiceProgress, durationMs = entry.mediaDurationMs, onTogglePlay = onToggleVoicePlay) }

            if (entry.amount != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(subtlePillBg).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(PersianDate.formatMoney(entry.amount), fontFamily = Vazirmatn, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = monoInk)
                    if (isPaid || isReceived) {
                        Text(if (isPaid) "پرداختی / طلب" else "دریافتی / بدهی", fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = if (isPaid) extra.mutedText else extra.red)
                    }
                }
            }

            val displayTime = entry.reminderAt ?: entry.dueAt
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
                        text = (if (isOverdue) "گذشته از موعد · " else if (entry.reminderAt != null) "یادآوری · " else "موعد · ") +
                            "${PersianDate.formatShortDate(displayTime)} · ${PersianDate.formatTime(displayTime)}",
                        fontFamily = Vazirmatn, fontSize = 12.sp, color = dueFg
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(PersianDate.formatTime(entry.createdAt), fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (isAction || isOkr || entry.type == EntryType.NOTE) {
                        val pillIcon = if (entry.type == EntryType.NOTE) Icons.Rounded.Edit else Icons.Rounded.Tune
                        val pillLabel = when {
                            isOkr -> "بروزرسانی"
                            isAction -> "تنظیمات"
                            else -> "ویرایش"
                        }
                        Row(
                            modifier = Modifier.height(30.dp).clip(RoundedCornerShape(999.dp)).background(subtlePillBg).iosPressScale(pressedScale = 0.94f, onClick = onEditDetails).padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(pillIcon, contentDescription = null, tint = monoInk, modifier = Modifier.size(13.dp))
                            Text(pillLabel, fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = monoInk)
                        }
                    }
                    Row(
                        modifier = Modifier.height(30.dp).clip(RoundedCornerShape(999.dp)).background(subtlePillBg).iosPressScale(pressedScale = 0.94f, onClick = onSendSms).padding(horizontal = 11.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, tint = monoInk, modifier = Modifier.size(13.dp))
                        Text(if (entry.sentViaSms && entry.smsStatus == SmsStatus.SENT) "ارسال مجدد" else "پیامک", fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = monoInk)
                    }
                }
            }
        }
    }
}
