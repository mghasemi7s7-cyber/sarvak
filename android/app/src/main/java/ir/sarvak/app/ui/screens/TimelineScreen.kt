package ir.sarvak.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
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
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.ActionPriority
import ir.sarvak.app.data.model.ActionRepeat
import ir.sarvak.app.data.model.ActionSubtask
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.ui.components.ActionEditorSheet
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.ImageLightboxDialog
import ir.sarvak.app.ui.components.ImageNotePreview
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.SmallBadge
import ir.sarvak.app.ui.components.TypePill
import ir.sarvak.app.ui.components.VoiceNoteBubble
import ir.sarvak.app.ui.components.buildDueMillis
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.components.priorityColor
import ir.sarvak.app.ui.theme.IosPopSpring
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.ui.theme.colorFor
import ir.sarvak.app.ui.theme.softFor
import ir.sarvak.app.util.ActionSubtaskCodec
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.VoicePlayer
import kotlinx.coroutines.delay

private enum class TimelineFilter(val label: String) {
    ALL("همه"),
    ACTION("اقدام"),
    NOTE("یادداشت"),
    DEAL("معامله"),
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
    pendingSmsConfirmEntry: EntryEntity?,
    isRecordingVoice: Boolean,
    recordingSeconds: Int,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onEditContact: () -> Unit,
    onAddEntry: (
        type: EntryType,
        content: String,
        amount: Long?,
        dueAt: Long?,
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
    var compType by remember { mutableStateOf(EntryType.NOTE) }
    var compText by remember { mutableStateOf("") }
    var compAmountText by remember { mutableStateOf("") }
    var compDealKind by remember { mutableStateOf("پرداخت کردم / طلب") }
    var directSmsMode by remember { mutableStateOf(false) }

    // وضعیت پیشرفته کامپوزر اقدام
    var compDueAt by remember { mutableStateOf<Long?>(null) }
    var compPriority by remember { mutableIntStateOf(0) }
    var compRepeatRule by remember { mutableStateOf("") }
    var compSubtasks by remember { mutableStateOf<List<ActionSubtask>>(emptyList()) }

    var showNewActionSheet by remember { mutableStateOf(false) }
    var editingActionEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var contextEntry by remember { mutableStateOf<EntryEntity?>(null) }
    var showMediaSheet by remember { mutableStateOf(false) }
    var lightboxPath by remember { mutableStateOf<String?>(null) }
    var editingEntry by remember { mutableStateOf<EntryEntity?>(null) }

    val openActionsCount = remember(entries) { entries.count { it.type == EntryType.ACTION && !it.isDone } }
    val dealsCount = remember(entries) { entries.count { it.type == EntryType.DEAL } }
    val smsCount = remember(entries) { entries.count { it.sentViaSms && it.smsStatus != SmsStatus.CANCELLED } }

    val parsedDealAmount = remember(compAmountText) {
        PersianDate.toLatinDigits(compAmountText).filter { it.isDigit() }.toLongOrNull()
    }
    val canSubmit = remember(compType, compText, parsedDealAmount) {
        compText.isNotBlank() || (compType == EntryType.DEAL && parsedDealAmount != null && parsedDealAmount > 0L)
    }

    fun resetComposer() {
        compText = ""
        compAmountText = ""
        compDueAt = null
        compPriority = 0
        compRepeatRule = ""
        compSubtasks = emptyList()
        directSmsMode = false
        keyboard?.hide()
    }

    fun submitCurrent(forceSms: Boolean? = null) {
        if (!canSubmit) return
        val sendSms = forceSms ?: directSmsMode
        val amount = if (compType == EntryType.DEAL) parsedDealAmount else null
        val finalContent = when {
            compType == EntryType.DEAL && compText.isBlank() && amount != null ->
                "$compDealKind — ${PersianDate.formatMoney(amount)}"
            compType == EntryType.DEAL && !compText.trim().startsWith("پرداخت") && !compText.trim().startsWith("دریافت") ->
                "$compDealKind\n${compText.trim()}"
            else -> compText.trim()
        }
        onAddEntry(
            compType,
            finalContent,
            amount,
            if (compType == EntryType.ACTION) compDueAt else null,
            if (compType == EntryType.ACTION) compPriority else 0,
            if (compType == EntryType.ACTION) compRepeatRule else "",
            if (compType == EntryType.ACTION) ActionSubtaskCodec.encode(compSubtasks) else null,
            sendSms
        )
        resetComposer()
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
        if (rows.isNotEmpty()) {
            listState.animateScrollToItem(rows.lastIndex)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(extra.groupedBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (contextEntry != null) Modifier.blur(18.dp) else Modifier)
        ) {
            // هدر غنی و هواخور با عکس واقعی مخاطب (48dp)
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
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                contentDescription = "بازگشت",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // پروفایل مخاطب با عکس واقعی (در صورت وجود)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onEditContact
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .then(
                                    if (contact.isPinned) {
                                        Modifier.border(2.dp, extra.note, CircleShape).padding(2.dp)
                                    } else Modifier
                                )
                        ) {
                            ContactAvatar(
                                name = contact.name,
                                colorIndex = contact.avatarColor,
                                size = 46.dp,
                                photoUri = contact.avatarUri
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = contact.name,
                                fontFamily = Vazirmatn,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = listOf(contact.company, contact.phone).filter { it.isNotBlank() }.joinToString(" · ")
                            if (sub.isNotBlank()) {
                                Text(
                                    text = sub,
                                    fontFamily = Vazirmatn,
                                    fontSize = 12.sp,
                                    color = extra.mutedText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        textDirection = if (contact.company.isBlank()) TextDirection.Ltr else TextDirection.Rtl
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(10.dp))
                                Text("خصوصی · ارسال فقط با پیامک", fontFamily = Vazirmatn, fontSize = 11.sp, color = extra.mutedText, maxLines = 1)
                            }
                        }
                    }

                    // کپسول شیشه‌ای: [تماس | پروفایل | سنجاق]
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(999.dp),
                        elevation = 6.dp,
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 3.dp)) {
                            if (contact.phone.isNotBlank()) {
                                HeaderPillIcon(Icons.Rounded.Call, "تماس", MaterialTheme.colorScheme.onSurface) {
                                    PhoneUtils.openDialer(context, contact.phone)
                                }
                            }
                            HeaderPillIcon(Icons.Rounded.Info, "پروفایل", MaterialTheme.colorScheme.onSurface, onEditContact)
                            HeaderPillIcon(
                                Icons.Rounded.PushPin,
                                "سنجاق",
                                if (contact.isPinned) extra.note else MaterialTheme.colorScheme.onSurface
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePin()
                            }
                        }
                    }
                }

                // خلاصه سریع آماری مخاطب (قابل لمس برای فیلتر فوری)
                if (openActionsCount > 0 || dealsCount > 0 || smsCount > 0) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (openActionsCount > 0) {
                            item {
                                ContactStatChip(
                                    label = "${PersianDate.toPersianDigits(openActionsCount.toString())} اقدام باز",
                                    icon = Icons.Rounded.Checklist,
                                    bg = extra.actionSoft,
                                    fg = extra.action,
                                    active = filter == TimelineFilter.ACTION
                                ) { filter = if (filter == TimelineFilter.ACTION) TimelineFilter.ALL else TimelineFilter.ACTION }
                            }
                        }
                        if (dealsCount > 0) {
                            item {
                                ContactStatChip(
                                    label = "${PersianDate.toPersianDigits(dealsCount.toString())} معامله",
                                    icon = Icons.Rounded.Paid,
                                    bg = extra.dealSoft,
                                    fg = extra.deal,
                                    active = filter == TimelineFilter.DEAL
                                ) { filter = if (filter == TimelineFilter.DEAL) TimelineFilter.ALL else TimelineFilter.DEAL }
                            }
                        }
                        if (smsCount > 0) {
                            item {
                                ContactStatChip(
                                    label = "${PersianDate.toPersianDigits(smsCount.toString())} پیامک",
                                    icon = Icons.Rounded.Sms,
                                    bg = extra.smsSoft,
                                    fg = extra.sms,
                                    active = filter == TimelineFilter.SMS
                                ) { filter = if (filter == TimelineFilter.SMS) TimelineFilter.ALL else TimelineFilter.SMS }
                            }
                        }
                    }
                }
            }

            // نوار تأیید ارسال پیامک
            AnimatedVisibility(
                visible = pendingSmsConfirmEntry != null,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                pendingSmsConfirmEntry?.let { pending ->
                    Surface(
                        color = extra.smsSoft,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("پیامک ارسال شد؟", style = MaterialTheme.typography.labelLarge, color = extra.sms)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { onConfirmSmsStatus(pending, SmsStatus.CANCELLED) }) { Text("خیر", color = extra.mutedText) }
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onConfirmSmsStatus(pending, SmsStatus.SENT)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = extra.sms),
                                    shape = RoundedCornerShape(999.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp)
                                ) { Text("بله، ثبت شود") }
                            }
                        }
                    }
                }
            }

            // نوار فیلتر افقی بدون کادر
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TimelineFilter.entries) { f ->
                    val active = filter == f
                    val pillBg by animateColorAsState(
                        targetValue = if (active) {
                            if (isDark) Color.White else Color(0xFF1C1C1E)
                        } else {
                            if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
                        },
                        animationSpec = tween(180),
                        label = "fBg"
                    )
                    val pillFg by animateColorAsState(
                        targetValue = if (active) {
                            if (isDark) Color.Black else Color.White
                        } else {
                            if (isDark) Color(0xFFEBEBF5) else Color(0xFF3A3A3C)
                        },
                        animationSpec = tween(180),
                        label = "fFg"
                    )
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(pillBg)
                            .iosPressScale(pressedScale = 0.94f) { filter = f }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(f.label, fontFamily = Vazirmatn, fontSize = 13.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium, color = pillFg)
                    }
                }
            }

            // محتوای تایم‌لاین با فاصله‌گذاری سخاوتمندانه (16dp) و کارت‌های کاملاً متمایز
            if (rows.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = 72.dp, photoUri = contact.avatarUri)
                        Spacer(Modifier.height(14.dp))
                        Text(contact.name, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "اولین یادداشت، اقدام پیگیری، بازخورد یا معامله را در نوار پایین ثبت کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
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
                                        Text(
                                            text = row.label,
                                            fontFamily = Vazirmatn,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = extra.mutedText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            is TimelineRow.EntryItem -> {
                                val e = row.entry
                                val currentEntry by rememberUpdatedState(e)
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        when (value) {
                                            SwipeToDismissBoxValue.StartToEnd -> {
                                                onSendEntrySms(currentEntry)
                                                false
                                            }
                                            SwipeToDismissBoxValue.EndToStart -> {
                                                onDeleteEntry(currentEntry)
                                                true
                                            }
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
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(22.dp))
                                                    .background((if (isSms) extra.sms else extra.red).copy(alpha = 0.90f))
                                                    .padding(horizontal = 22.dp),
                                                contentAlignment = if (isSms) Alignment.CenterStart else Alignment.CenterEnd
                                            ) {
                                                Icon(if (isSms) Icons.Rounded.Sms else Icons.Rounded.Delete, contentDescription = null, tint = Color.White)
                                            }
                                        }
                                    }
                                ) {
                                    AppleTimelineCard(
                                        entry = e,
                                        isPlayingVoice = playingUuid == e.uuid,
                                        voiceProgress = if (playingUuid == e.uuid) playProgress else 0f,
                                        onToggleVoicePlay = {
                                            val path = e.mediaLocalPath ?: return@AppleTimelineCard
                                            if (playingUuid == e.uuid) {
                                                voicePlayer.stop(); playingUuid = null; playProgress = 0f
                                            } else if (voicePlayer.play(e.uuid, path) { playingUuid = null; playProgress = 0f }) {
                                                playingUuid = e.uuid; playProgress = 0f
                                            }
                                        },
                                        onOpenImage = { p -> lightboxPath = p },
                                        onToggleDone = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleDone(e)
                                        },
                                        onToggleSubtask = { subtaskId ->
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val updated = ActionSubtaskCodec.decode(e.subtasksJson).map { s ->
                                                if (s.id == subtaskId) s.copy(done = !s.done) else s
                                            }
                                            onUpdateEntry(
                                                e,
                                                e.content,
                                                e.amount,
                                                e.dueAt,
                                                e.priority,
                                                e.repeatRule,
                                                ActionSubtaskCodec.encode(updated)
                                            )
                                        },
                                        onEditActionDetails = { editingActionEntry = e },
                                        onSendSms = { onSendEntrySms(e) },
                                        onOpenMenu = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            contextEntry = e
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // کامپوزر هوشمند شیشه‌ای (Liquid Glass Bottom Composer Dock)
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
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    if (isRecordingVoice) {
                        VoiceRecordingBar(seconds = recordingSeconds, onCancel = onCancelVoiceRecord, onStopAndSave = onStopVoiceAndSave)
                    } else {
                        ComposerSlidingTypeBar(selectedType = compType, isDark = isDark, onSelect = { compType = it })

                        // نوار غنی و آیکون‌دار «اقدام» (با دکمه‌های تاریخ، اولویت، تکرار و شیت جزئیات کامل!)
                        AnimatedVisibility(
                            visible = compType == EntryType.ACTION,
                            enter = expandVertically(spring(dampingRatio = 0.82f, stiffness = 380f)) + fadeIn(tween(150)),
                            exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
                        ) {
                            Column(
                                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        val todayMs = buildDueMillis(0, 18, 0)
                                        val isSel = compDueAt != null && PersianDate.fromMillis(compDueAt!!) == PersianDate.fromMillis(todayMs)
                                        ActionQuickPill("امروز", Icons.Rounded.WbSunny, Color(0xFF34C759), isSel) {
                                            compDueAt = if (isSel) null else todayMs
                                        }
                                    }
                                    item {
                                        val tomorrowMs = buildDueMillis(1, 10, 0)
                                        val isSel = compDueAt != null && PersianDate.fromMillis(compDueAt!!) == PersianDate.fromMillis(tomorrowMs)
                                        ActionQuickPill("فردا", Icons.Rounded.WbTwilight, Color(0xFFFF9500), isSel) {
                                            compDueAt = if (isSel) null else tomorrowMs
                                        }
                                    }
                                    item {
                                        val weekMs = buildDueMillis(7, 10, 0)
                                        val isSel = compDueAt != null && PersianDate.fromMillis(compDueAt!!) == PersianDate.fromMillis(weekMs)
                                        ActionQuickPill("هفته بعد", Icons.Rounded.DateRange, extra.action, isSel) {
                                            compDueAt = if (isSel) null else weekMs
                                        }
                                    }
                                    item {
                                        val p = ActionPriority.fromLevel(compPriority)
                                        ActionQuickPill(
                                            label = if (compPriority == 0) "اولویت" else p.label,
                                            icon = Icons.Rounded.Flag,
                                            tint = if (compPriority == 0) extra.mutedText else priorityColor(compPriority),
                                            selected = compPriority > 0
                                        ) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            compPriority = (compPriority + 1) % 4
                                        }
                                    }
                                    item {
                                        val r = ActionRepeat.fromKey(compRepeatRule)
                                        ActionQuickPill(
                                            label = if (r == ActionRepeat.NONE) "تکرار" else r.label,
                                            icon = Icons.Rounded.Repeat,
                                            tint = if (r == ActionRepeat.NONE) extra.mutedText else Color(0xFFAF52DE),
                                            selected = r != ActionRepeat.NONE
                                        ) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val all = ActionRepeat.entries
                                            val nextIdx = (all.indexOf(r) + 1) % all.size
                                            compRepeatRule = all[nextIdx].key
                                        }
                                    }
                                    item {
                                        ActionQuickPill(
                                            label = "جزئیات و ساعت",
                                            icon = Icons.Rounded.Tune,
                                            tint = extra.action,
                                            selected = compSubtasks.isNotEmpty()
                                        ) { showNewActionSheet = true }
                                    }
                                }

                                // خلاصه ویژگی‌های انتخاب‌شده (قابل حذف با لمس)
                                if (compDueAt != null || compPriority > 0 || compRepeatRule.isNotEmpty() || compSubtasks.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        compDueAt?.let { d ->
                                            item {
                                                RemovableMetaChip("${PersianDate.formatShortDate(d)} · ${PersianDate.formatTime(d)}", Icons.Rounded.Schedule, extra.action) { compDueAt = null }
                                            }
                                        }
                                        if (compPriority > 0) {
                                            item {
                                                RemovableMetaChip(ActionPriority.fromLevel(compPriority).label, Icons.Rounded.Flag, priorityColor(compPriority)) { compPriority = 0 }
                                            }
                                        }
                                        if (compRepeatRule.isNotEmpty()) {
                                            item {
                                                RemovableMetaChip(ActionRepeat.fromKey(compRepeatRule).label, Icons.Rounded.Repeat, Color(0xFFAF52DE)) { compRepeatRule = "" }
                                            }
                                        }
                                        if (compSubtasks.isNotEmpty()) {
                                            item {
                                                RemovableMetaChip("${PersianDate.toPersianDigits(compSubtasks.size.toString())} زیرمرحله", Icons.Rounded.Checklist, extra.sms) { compSubtasks = emptyList() }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // نوار شرطی معامله
                        AnimatedVisibility(
                            visible = compType == EntryType.DEAL,
                            enter = expandVertically(spring(dampingRatio = 0.84f, stiffness = 380f)) + fadeIn(tween(150)),
                            exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
                        ) {
                            Column(modifier = Modifier.padding(top = 10.dp, bottom = 2.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        Triple("پرداخت کردم / طلب", extra.sms, Icons.Rounded.ArrowUpward),
                                        Triple("دریافت کردم / بدهی", extra.red, Icons.Rounded.ArrowDownward)
                                    ).forEach { (lbl, col, ico) ->
                                        val sel = compDealKind == lbl
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(34.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (sel) col.copy(alpha = 0.16f) else extra.searchBg)
                                                .iosPressScale { compDealKind = lbl },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(ico, contentDescription = null, tint = if (sel) col else extra.mutedText, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(lbl, fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal, color = if (sel) col else extra.bodyText, maxLines = 1)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(extra.searchBg)
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (compAmountText.isEmpty()) {
                                            Text("مبلغ به تومان (مثلاً 15000000)", fontFamily = Vazirmatn, fontSize = 13.sp, color = extra.mutedText)
                                        }
                                        BasicTextField(
                                            value = compAmountText,
                                            onValueChange = { v -> compAmountText = PersianDate.toLatinDigits(v).filter { it.isDigit() }.take(15) },
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface, textDirection = TextDirection.Ltr),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Send),
                                            keyboardActions = KeyboardActions(onSend = { submitCurrent() }),
                                            cursorBrush = SolidColor(extra.deal),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (parsedDealAmount != null && parsedDealAmount > 0L) {
                                        Text(PersianDate.formatMoney(parsedDealAmount), fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = extra.deal)
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            ComposerCircleBtn(Icons.Rounded.CameraAlt, "عکس", extra.bodyText) { showMediaSheet = true }
                            ComposerCircleBtn(Icons.Rounded.Mic, "ویس", extra.bodyText) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartVoiceRecord()
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(extra.searchBg)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (compText.isEmpty()) {
                                    Text(
                                        text = when (compType) {
                                            EntryType.DEAL -> "شرح معامله (اختیاری)..."
                                            EntryType.ACTION -> "چه اقدامی انجام شود؟"
                                            EntryType.FEEDBACK -> "بازخورد یا هدف..."
                                            EntryType.NOTE -> "یادداشت خصوصی بنویسید..."
                                        },
                                        fontFamily = Vazirmatn,
                                        fontSize = 14.sp,
                                        color = extra.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = compText,
                                    onValueChange = { compText = it },
                                    maxLines = 4,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                                    cursorBrush = SolidColor(extra.note),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            val smsBg by animateColorAsState(if (directSmsMode) Color(0xFF34C759) else extra.searchBg, tween(160), label = "smsBg")
                            Box(
                                modifier = Modifier.size(38.dp).clip(CircleShape).background(smsBg).iosPressScale { directSmsMode = !directSmsMode },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Sms, contentDescription = "ارسال پیامک", tint = if (directSmsMode) Color.White else extra.mutedText, modifier = Modifier.size(18.dp))
                            }

                            val sendScale by animateFloatAsState(if (canSubmit) 1f else 0.88f, IosPopSpring, label = "sendS")
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .scale(sendScale)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            !canSubmit -> extra.searchBg
                                            directSmsMode -> Color(0xFF34C759)
                                            compType == EntryType.ACTION -> priorityColor(compPriority)
                                            else -> extra.note
                                        }
                                    )
                                    .iosPressScale(enabled = canSubmit) { submitCurrent() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "ثبت", tint = if (canSubmit) Color.White else extra.mutedText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // منوی Haptic Long-Press (Peek & Pop)
        contextEntry?.let { target ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.22f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { contextEntry = null },
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassSurface(shape = RoundedCornerShape(22.dp), elevation = 16.dp, modifier = Modifier.fillMaxWidth(0.78f)) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        if (target.type == EntryType.ACTION) {
                            TimelineContextRow("زمان، اولویت و زیرمراحل", Icons.Rounded.Tune, extra.action) {
                                contextEntry = null; editingActionEntry = target
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        } else {
                            TimelineContextRow("ویرایش", Icons.Rounded.Edit) {
                                contextEntry = null; editingEntry = target
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        }
                        TimelineContextRow("ارسال در پیامک", Icons.Rounded.Sms, extra.sms) {
                            contextEntry = null; onSendEntrySms(target)
                        }
                        if (target.type != EntryType.ACTION) {
                            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                            TimelineContextRow("تبدیل به اقدام", Icons.Rounded.Checklist, extra.action) {
                                contextEntry = null; onConvertEntryType(target, EntryType.ACTION)
                            }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        TimelineContextRow("کپی متن", Icons.Rounded.ContentCopy) {
                            contextEntry = null; PhoneUtils.copyToClipboard(context, target.content)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                        TimelineContextRow("اشتراک‌گذاری", Icons.Rounded.Share) {
                            contextEntry = null; PhoneUtils.shareText(context, target.content)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                        TimelineContextRow("حذف", Icons.Rounded.Delete, extra.red, extra.red) {
                            contextEntry = null; onDeleteEntry(target)
                        }
                    }
                }
            }
        }
    }

    // شیت ایجاد اقدام جدید پیشرفته (Apple Reminders style)
    if (showNewActionSheet) {
        ActionEditorSheet(
            title = "اقدام جدید",
            initialContent = compText,
            initialDueAt = compDueAt,
            initialPriority = compPriority,
            initialRepeatRule = compRepeatRule,
            initialSubtasks = compSubtasks,
            showSmsToggle = true,
            onDismiss = { showNewActionSheet = false },
            onConfirm = { draft ->
                showNewActionSheet = false
                onAddEntry(
                    EntryType.ACTION,
                    draft.content,
                    null,
                    draft.dueAt,
                    draft.priority,
                    draft.repeatRule,
                    ActionSubtaskCodec.encode(draft.subtasks),
                    draft.sendSms
                )
                resetComposer()
            }
        )
    }

    // شیت ویرایش کامل اقدام موجود
    editingActionEntry?.let { target ->
        ActionEditorSheet(
            title = "تنظیمات اقدام",
            initialContent = target.content,
            initialDueAt = target.dueAt,
            initialPriority = target.priority,
            initialRepeatRule = target.repeatRule,
            initialSubtasks = ActionSubtaskCodec.decode(target.subtasksJson),
            showSmsToggle = false,
            onDismiss = { editingActionEntry = null },
            onConfirm = { draft ->
                editingActionEntry = null
                onUpdateEntry(
                    target,
                    draft.content,
                    target.amount,
                    draft.dueAt,
                    draft.priority,
                    draft.repeatRule,
                    ActionSubtaskCodec.encode(draft.subtasks)
                )
            }
        )
    }

    if (showMediaSheet) {
        ModalBottomSheet(onDismissRequest = { showMediaSheet = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("افزودن تصویر", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 4.dp))
                Surface(color = extra.groupedBg, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().iosPressClickable { showMediaSheet = false; onPickGallery() }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = extra.note)
                            Text("انتخاب عکس از گالری", style = MaterialTheme.typography.bodyLarge)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 50.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().iosPressClickable { showMediaSheet = false; onCaptureCamera() }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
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
                            label = { Text("مبلغ (تومان)") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateEntry(target, editText.trim(), PersianDate.toLatinDigits(editAmount).toLongOrNull(), target.dueAt, target.priority, target.repeatRule, target.subtasksJson)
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
private fun HeaderPillIcon(icon: ImageVector, desc: String, tint: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier.size(34.dp).clip(CircleShape).iosPressScale(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ContactStatChip(label: String, icon: ImageVector, bg: Color, fg: Color, active: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) fg else bg)
            .iosPressScale(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (active) Color.White else fg, modifier = Modifier.size(13.dp))
        Text(label, fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else fg)
    }
}

@Composable
private fun ActionQuickPill(label: String, icon: ImageVector, tint: Color, selected: Boolean, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    val bg by animateColorAsState(if (selected) tint.copy(alpha = 0.16f) else extra.searchBg, tween(150), label = "aqBg")
    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .then(if (selected) Modifier.border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(999.dp)) else Modifier)
            .iosPressScale(onClick = onClick)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) tint else tint.copy(alpha = 0.85f), modifier = Modifier.size(15.dp))
        Text(label, fontFamily = Vazirmatn, fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, color = if (selected) tint else extra.bodyText)
    }
}

@Composable
private fun RemovableMetaChip(label: String, icon: ImageVector, tint: Color, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .height(26.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(tint.copy(alpha = 0.12f))
            .clickable(onClick = onRemove)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(12.dp))
        Text(label, fontFamily = Vazirmatn, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = tint)
        Icon(Icons.Rounded.Close, contentDescription = "حذف", tint = tint.copy(alpha = 0.7f), modifier = Modifier.size(12.dp))
    }
}

@Composable
private fun ComposerSlidingTypeBar(selectedType: EntryType, isDark: Boolean, onSelect: (EntryType) -> Unit) {
    val extra = LocalSarvakColors.current
    val types = EntryType.entries
    val selectedIdx = types.indexOf(selectedType).coerceAtLeast(0)
    val trackColor = if (isDark) Color(0xFF2C2C2E) else Color(0x14767680)
    val activeBg by animateColorAsState(extra.softFor(selectedType), tween(200), label = "typeSlideBg")

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp)).background(trackColor).padding(3.dp)
    ) {
        val segWidth = maxWidth / types.size
        val offsetX by animateDpAsState(segWidth * selectedIdx, spring(dampingRatio = 0.80f, stiffness = 420f), label = "typeSlide")
        Box(modifier = Modifier.offset(x = offsetX).width(segWidth).height(34.dp).clip(RoundedCornerShape(999.dp)).background(activeBg))
        Row(modifier = Modifier.fillMaxWidth()) {
            types.forEach { t ->
                val isSel = t == selectedType
                val fg = if (isSel) {
                    if (!isDark && t == EntryType.NOTE) Color(0xFFB8860B) else extra.colorFor(t)
                } else extra.mutedText
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSelect(t) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(t.label, fontFamily = Vazirmatn, fontSize = 12.5.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, color = fg, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ComposerCircleBtn(icon: ImageVector, desc: String, tint: Color, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Box(
        modifier = Modifier.size(38.dp).clip(CircleShape).background(extra.searchBg).iosPressScale(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun TimelineContextRow(label: String, icon: ImageVector, iconTint: Color = MaterialTheme.colorScheme.onSurface, textColor: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().iosPressClickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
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

@Composable
private fun AppleTimelineCard(
    entry: EntryEntity,
    isPlayingVoice: Boolean,
    voiceProgress: Float,
    onToggleVoicePlay: () -> Unit,
    onOpenImage: (String) -> Unit,
    onToggleDone: () -> Unit,
    onToggleSubtask: (String) -> Unit,
    onEditActionDetails: () -> Unit,
    onSendSms: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val isAction = entry.type == EntryType.ACTION
    val pColor = if (isAction) {
        if (entry.isDone) extra.mutedText.copy(alpha = 0.4f) else priorityColor(entry.priority)
    } else extra.colorFor(entry.type)
    val accentStripeColor = when (entry.type) {
        EntryType.ACTION -> pColor
        EntryType.DEAL -> extra.deal
        EntryType.FEEDBACK -> extra.feedback
        EntryType.NOTE -> extra.note.copy(alpha = 0.50f)
    }

    val isOverdue = isAction && !entry.isDone && entry.dueAt != null && entry.dueAt < System.currentTimeMillis()
    val subtasks = remember(entry.subtasksJson) { ActionSubtaskCodec.decode(entry.subtasksJson) }
    val doneSubtasks = subtasks.count { it.done }

    val checkScale by animateFloatAsState(if (entry.isDone) 1.08f else 1f, IosPopSpring, label = "chk")
    val isPaid = entry.content.startsWith("پرداخت") || entry.content.startsWith("فروش")
    val isReceived = entry.content.startsWith("دریافت") || entry.content.startsWith("خرید")

    val lines = remember(entry.content) { entry.content.split("\n") }
    val firstLine = lines.firstOrNull().orEmpty()
    val restLines = if (lines.size > 1) lines.drop(1).joinToString("\n") else ""

    val stripeWidthDp = if (isAction) 5.dp else 3.5.dp
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(baseColor = Color.Transparent, onLongClick = onOpenMenu, onClick = {
                if (isAction) onEditActionDetails()
            }),
        shape = RoundedCornerShape(22.dp),
        shadowElevation = if (isAction && !entry.isDone) 2.5.dp else 1.dp,
        color = extra.cardBg
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // نوار رنگی برجسته عمودی در ابتدای کارت (سمت راست RTL) بدون هیچ‌گونه IntrinsicSize
            Box(
                modifier = Modifier
                    .matchParentSize()
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(stripeWidthDp)
                        .fillMaxSize()
                        .background(accentStripeColor)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = stripeWidthDp + 14.dp, end = 16.dp, top = 14.dp, bottom = 14.dp)
            ) {
                // هدر کارت با FlowRow (امن در برابر تمام اندازه‌ها و بدون خطای SubcomposeLayout)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        TypePill(entry.type)
                        if (isAction && entry.priority > 0) {
                            val pr = ActionPriority.fromLevel(entry.priority)
                            val pc = priorityColor(entry.priority)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(pc.copy(alpha = 0.13f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Flag, contentDescription = null, tint = pc, modifier = Modifier.size(12.dp))
                                Text(pr.label, fontFamily = Vazirmatn, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = pc)
                            }
                        }
                        if (isAction && entry.repeatRule.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(extra.dealSoft)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = extra.deal, modifier = Modifier.size(12.dp))
                                Text(ActionRepeat.fromKey(entry.repeatRule).label, fontFamily = Vazirmatn, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = extra.deal)
                            }
                        }
                        if (entry.type == EntryType.FEEDBACK) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (entry.isDone) extra.smsSoft else extra.feedbackSoft)
                                    .iosPressScale(onClick = onToggleDone)
                                    .padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(if (entry.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.TrackChanges, contentDescription = null, tint = if (entry.isDone) extra.sms else extra.feedback, modifier = Modifier.size(12.dp))
                                Text(if (entry.isDone) "انجام شد" else "در حال انجام", fontFamily = Vazirmatn, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (entry.isDone) extra.sms else extra.feedback)
                            }
                        }
                        if (entry.sentViaSms && entry.smsStatus != SmsStatus.CANCELLED) {
                            SmallBadge("✓ ${entry.smsStatus.label}", extra.smsSoft, extra.sms)
                        }
                    }

                    Box(
                        modifier = Modifier.size(28.dp).clip(CircleShape).iosPressScale(onClick = onOpenMenu),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "گزینه‌ها", tint = extra.mutedText, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(Modifier.height(10.dp))

                // بدنه اصلی کارت
                Row(verticalAlignment = Alignment.Top) {
                    if (isAction) {
                        // چک‌باکس دایره‌ای برجسته و انیمیشنی مطابق Apple Reminders
                        Box(
                            modifier = Modifier
                                .padding(top = 1.dp, end = 12.dp)
                                .size(26.dp)
                                .scale(checkScale)
                                .clip(CircleShape)
                                .background(if (entry.isDone) extra.sms else Color.Transparent)
                                .border(2.dp, if (entry.isDone) extra.sms else priorityColor(entry.priority), CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onToggleDone
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (entry.isDone) {
                                Icon(Icons.Rounded.Check, contentDescription = "انجام‌شده", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = firstLine,
                            fontFamily = Vazirmatn,
                            fontSize = if (isAction) 16.sp else 15.5.sp,
                            lineHeight = 25.sp,
                            fontWeight = if (isAction || restLines.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                            textDecoration = if (isAction && entry.isDone) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (isAction && entry.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface
                        )
                        if (restLines.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = restLines,
                                fontFamily = Vazirmatn,
                                fontSize = 14.5.sp,
                                lineHeight = 23.sp,
                                color = if (isAction && entry.isDone) extra.mutedText else extra.bodyText
                            )
                        }
                    }
                }

                // نمایش زیرمراحل اقدام + نوار پیشرفت انیمیشنی
                if (isAction && subtasks.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(extra.searchBg.copy(alpha = 0.7f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "مراحل اقدام",
                                fontFamily = Vazirmatn,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = extra.mutedText
                            )
                            Text(
                                "${PersianDate.toPersianDigits(doneSubtasks.toString())} از ${PersianDate.toPersianDigits(subtasks.size.toString())} انجام شد",
                                fontFamily = Vazirmatn,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (doneSubtasks == subtasks.size) extra.sms else extra.action
                            )
                        }
                        val progress by animateFloatAsState(
                            targetValue = doneSubtasks.toFloat() / subtasks.size.coerceAtLeast(1),
                            animationSpec = spring(dampingRatio = 0.8f, stiffness = 360f),
                            label = "subProg"
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            color = if (doneSubtasks == subtasks.size) extra.sms else priorityColor(entry.priority),
                            trackColor = extra.hairline,
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(99.dp))
                        )
                        subtasks.forEach { st ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onToggleSubtask(st.id) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (st.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (st.done) extra.sms else extra.mutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = st.text,
                                    fontFamily = Vazirmatn,
                                    fontSize = 13.5.sp,
                                    textDecoration = if (st.done) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (st.done) extra.mutedText else extra.bodyText
                                )
                            }
                        }
                    }
                }

                if (entry.mediaType == "image") {
                    Spacer(Modifier.height(10.dp))
                    ImageNotePreview(localPath = entry.mediaLocalPath, onClick = onOpenImage)
                }
                if (entry.mediaType == "audio") {
                    Spacer(Modifier.height(10.dp))
                    VoiceNoteBubble(isPlaying = isPlayingVoice, progress = voiceProgress, durationMs = entry.mediaDurationMs, onTogglePlay = onToggleVoicePlay)
                }

                // بخش مالی معامله
                if (entry.amount != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(extra.dealSoft.copy(alpha = 0.75f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(PersianDate.formatMoney(entry.amount), fontFamily = Vazirmatn, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = extra.deal)
                        if (isPaid || isReceived) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (isPaid) extra.smsSoft else extra.red.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(if (isPaid) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward, contentDescription = null, tint = if (isPaid) extra.sms else extra.red, modifier = Modifier.size(13.dp))
                                Text(if (isPaid) "پرداختی / طلب" else "دریافتی / بدهی", fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = if (isPaid) extra.sms else extra.red)
                            }
                        }
                    }
                }

                // بج موعد پیگیری اقدام (با تشخیص خودکار گذشته از موعد!)
                if (entry.dueAt != null) {
                    Spacer(Modifier.height(10.dp))
                    val dueBg = when {
                        entry.isDone -> extra.searchBg
                        isOverdue -> extra.red.copy(alpha = 0.12f)
                        else -> extra.actionSoft
                    }
                    val dueFg = when {
                        entry.isDone -> extra.mutedText
                        isOverdue -> extra.red
                        else -> extra.action
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(dueBg)
                            .iosPressScale { if (isAction) onEditActionDetails() }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isOverdue) Icons.Rounded.Warning else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = dueFg,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = (if (isOverdue) "گذشته از موعد · " else "موعد: ") +
                                "${PersianDate.formatShortDate(entry.dueAt)} · ساعت ${PersianDate.formatTime(entry.dueAt)}",
                            fontFamily = Vazirmatn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = dueFg
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(PersianDate.formatTime(entry.createdAt), fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (isAction) {
                            Row(
                                modifier = Modifier
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(extra.actionSoft)
                                    .iosPressScale(pressedScale = 0.94f, onClick = onEditActionDetails)
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = null, tint = extra.action, modifier = Modifier.size(13.dp))
                                Text("تنظیمات", fontFamily = Vazirmatn, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = extra.action)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(extra.smsSoft)
                                .iosPressScale(pressedScale = 0.94f, onClick = onSendSms)
                                .padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms, modifier = Modifier.size(13.dp))
                            Text(
                                text = if (entry.sentViaSms && entry.smsStatus == SmsStatus.SENT) "ارسال مجدد" else "پیامک",
                                fontFamily = Vazirmatn,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = extra.sms
                            )
                        }
                    }
                }
            }
        }
    }
}
