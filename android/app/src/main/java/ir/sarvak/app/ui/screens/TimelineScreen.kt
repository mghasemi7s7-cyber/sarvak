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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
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
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.ImageLightboxDialog
import ir.sarvak.app.ui.components.ImageNotePreview
import ir.sarvak.app.ui.components.IosMotion
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.SmallBadge
import ir.sarvak.app.ui.components.TypePill
import ir.sarvak.app.ui.components.VoiceNoteBubble
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.theme.IosPopSpring
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.ui.theme.colorFor
import ir.sarvak.app.ui.theme.softFor
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.VoicePlayer
import kotlinx.coroutines.delay

private enum class TimelineFilter(val label: String) {
    ALL("همه"),
    NOTE("یادداشت"),
    ACTION("اقدام"),
    FEEDBACK("بازخورد"),
    DEAL("معامله"),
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
    onAddEntry: (type: EntryType, content: String, amount: Long?, dueAt: Long?, sendSms: Boolean) -> Unit,
    onUpdateEntry: (entry: EntryEntity, newContent: String, newAmount: Long?) -> Unit,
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
    var compDueDays by remember { mutableStateOf<Int?>(null) }
    var directSmsMode by remember { mutableStateOf(false) }

    var contextEntry by remember { mutableStateOf<EntryEntity?>(null) }

    val parsedDealAmount = remember(compAmountText) {
        PersianDate.toLatinDigits(compAmountText).filter { it.isDigit() }.toLongOrNull()
    }
    val canSubmit = remember(compType, compText, parsedDealAmount) {
        compText.isNotBlank() || (compType == EntryType.DEAL && parsedDealAmount != null && parsedDealAmount > 0L)
    }

    fun submitCurrent(forceSms: Boolean? = null) {
        if (!canSubmit) return
        val sendSms = forceSms ?: directSmsMode
        val amount = if (compType == EntryType.DEAL) parsedDealAmount else null
        val due = if (compType == EntryType.ACTION) compDueDays?.let { System.currentTimeMillis() + it * 86_400_000L } else null
        val finalContent = when {
            compType == EntryType.DEAL && compText.isBlank() && amount != null ->
                "$compDealKind — ${PersianDate.formatMoney(amount)}"
            compType == EntryType.DEAL && !compText.trim().startsWith("پرداخت") && !compText.trim().startsWith("دریافت") ->
                "$compDealKind\n${compText.trim()}"
            else -> compText.trim()
        }
        onAddEntry(compType, finalContent, amount, due, sendSms)
        compText = ""
        compAmountText = ""
        compDueDays = null
        directSmsMode = false
        keyboard?.hide()
    }

    var showMediaSheet by remember { mutableStateOf(false) }
    var lightboxPath by remember { mutableStateOf<String?>(null) }
    var editingEntry by remember { mutableStateOf<EntryEntity?>(null) }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.groupedBg)
    ) {
        // محتوای اصلی (در زمان نمایش منوی Long-Press Peek & Pop محو می‌شود)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (contextEntry != null) Modifier.blur(18.dp) else Modifier)
        ) {
            // هدر شناور و خلوت (بنر بزرگ زرد کاملاً حذف شد و به زیرعنوان قفل ظریف زیر اسم منتقل شد!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // دکمه بازگشت دایره‌ای شیشه‌ای + برچسب ظریف مخاطبان
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.iosPressScale(pressedScale = 0.94f) {
                        keyboard?.hide()
                        voicePlayer.stop()
                        onBack()
                    }
                ) {
                    LiquidGlassSurface(
                        shape = CircleShape,
                        elevation = 8.dp,
                        modifier = Modifier.size(40.dp)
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
                }

                // مرکز: آواتار ۳۴dp + نام مخاطب + شماره LTR + قفل ظریف خصوصی
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onEditContact
                        )
                ) {
                    ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = 34.dp)
                    Spacer(Modifier.width(9.dp))
                    Column {
                        Text(
                            text = contact.name,
                            fontFamily = Vazirmatn,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val meta = if (contact.phone.isNotBlank()) contact.phone else ""
                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                fontFamily = Vazirmatn,
                                fontSize = 12.sp,
                                color = extra.mutedText,
                                style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                                maxLines = 1
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(10.dp))
                            Text(
                                text = "خصوصی · ارسال فقط با پیامک",
                                fontFamily = Vazirmatn,
                                fontSize = 11.sp,
                                color = extra.mutedText,
                                maxLines = 1
                            )
                        }
                    }
                }

                // کپسول شیشه‌ای واحد: [تماس | سنجاق]
                LiquidGlassSurface(
                    shape = RoundedCornerShape(999.dp),
                    elevation = 8.dp,
                    modifier = Modifier.height(40.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        if (contact.phone.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .iosPressScale { PhoneUtils.openDialer(context, contact.phone) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = "تماس", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .iosPressScale {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTogglePin()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "سنجاق",
                                tint = if (contact.isPinned) extra.note else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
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
                                TextButton(onClick = { onConfirmSmsStatus(pending, SmsStatus.CANCELLED) }) {
                                    Text("خیر", color = extra.mutedText)
                                }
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

            // نوار فیلتر افقی بدون کادر (Active: #1C1C1E / سفید | Inactive: #E5E5EA / #3A3A3C)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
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
                        label = "filterPillBg"
                    )
                    val pillFg by animateColorAsState(
                        targetValue = if (active) {
                            if (isDark) Color.Black else Color.White
                        } else {
                            if (isDark) Color(0xFFEBEBF5) else Color(0xFF3A3A3C)
                        },
                        animationSpec = tween(180),
                        label = "filterPillFg"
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
                        Text(
                            text = f.label,
                            fontFamily = Vazirmatn,
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            color = pillFg
                        )
                    }
                }
            }

            // محتوای تایم‌لاین: کارت‌های سفید خالص (20dp radius, 16dp padding)
            if (rows.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(contact.name, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "اولین یادداشت، اقدام، بازخورد یا معامله را در نوار پایین ثبت کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = rows,
                        key = { row ->
                            when (row) {
                                is TimelineRow.DateHeader -> "hdr_${row.label}"
                                is TimelineRow.EntryItem -> "ent_${row.entry.uuid}"
                            }
                        }
                    ) { row ->
                        when (row) {
                            is TimelineRow.DateHeader -> {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = row.label,
                                        fontFamily = Vazirmatn,
                                        fontSize = 12.5.sp,
                                        color = extra.mutedText
                                    )
                                }
                            }
                            is TimelineRow.EntryItem -> {
                                val e = row.entry
                                val dismissState = rememberSwipeToDismissBoxState(
                                    confirmValueChange = { value ->
                                        when (value) {
                                            SwipeToDismissBoxValue.StartToEnd -> {
                                                onSendEntrySms(e)
                                                false
                                            }
                                            SwipeToDismissBoxValue.EndToStart -> {
                                                onDeleteEntry(e)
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
                                        val isSms = dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(20.dp))
                                                .background((if (isSms) extra.sms else extra.red).copy(alpha = 0.90f))
                                                .padding(horizontal = 20.dp),
                                            contentAlignment = if (isSms) Alignment.CenterStart else Alignment.CenterEnd
                                        ) {
                                            Icon(
                                                imageVector = if (isSms) Icons.Rounded.Sms else Icons.Rounded.Delete,
                                                contentDescription = null,
                                                tint = Color.White
                                            )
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

            // نوار هوشمند شیشه‌ای پایین (Liquid Glass Bottom Composer Dock)
            LiquidGlassSurface(
                shape = RoundedCornerShape(26.dp),
                elevation = 12.dp,
                alphaLight = 0.88f,
                alphaDark = 0.85f,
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
                        VoiceRecordingBar(
                            seconds = recordingSeconds,
                            onCancel = onCancelVoiceRecord,
                            onStopAndSave = onStopVoiceAndSave
                        )
                    } else {
                        // ردیف ۱: انتخاب نوع با کپسول لغزنده رنگی متناسب با هر دسته
                        ComposerSlidingTypeBar(
                            selectedType = compType,
                            isDark = isDark,
                            onSelect = { compType = it }
                        )

                        // ردیف ۲: نوار هوشمند شرطی (جمع و بازشونده نرم با Spring)
                        AnimatedVisibility(
                            visible = compType == EntryType.ACTION,
                            enter = expandVertically(spring(dampingRatio = 0.84f, stiffness = 380f)) + fadeIn(tween(150)),
                            exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
                        ) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                            ) {
                                val opts = listOf(null to "بدون موعد", 0 to "امروز", 1 to "فردا", 3 to "۳ روز دیگر", 7 to "هفته بعد")
                                items(opts) { (days, lbl) ->
                                    val sel = compDueDays == days
                                    Box(
                                        modifier = Modifier
                                            .height(30.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (sel) extra.action else extra.actionSoft)
                                            .iosPressScale { compDueDays = days }
                                            .padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = lbl,
                                            fontFamily = Vazirmatn,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (sel) Color.White else extra.action
                                        )
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = compType == EntryType.DEAL,
                            enter = expandVertically(spring(dampingRatio = 0.84f, stiffness = 380f)) + fadeIn(tween(150)),
                            exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
                        ) {
                            Column(
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("پرداخت کردم / طلب" to extra.sms, "دریافت کردم / بدهی" to extra.red).forEach { (lbl, col) ->
                                        val sel = compDealKind == lbl
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(32.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (sel) col.copy(alpha = 0.16f) else extra.searchBg)
                                                .iosPressScale { compDealKind = lbl },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = lbl,
                                                fontFamily = Vazirmatn,
                                                fontSize = 12.sp,
                                                fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (sel) col else extra.bodyText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(38.dp)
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
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textDirection = TextDirection.Ltr
                                            ),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Send),
                                            keyboardActions = KeyboardActions(onSend = { submitCurrent() }),
                                            cursorBrush = SolidColor(extra.deal),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    if (parsedDealAmount != null && parsedDealAmount > 0L) {
                                        Text(
                                            PersianDate.formatMoney(parsedDealAmount),
                                            fontFamily = Vazirmatn,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = extra.deal
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        // ردیف ۳: [دوربین] [میکروفون] [فیلد کپسولی نرم] [دکمه تاگل SMS] [ارسال طلایی]
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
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
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(extra.note),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // تاگل سریع ارسال پیامک (وقتی فعال است سبز اپل #34C759 می‌شود)
                            val smsBg by animateColorAsState(
                                targetValue = if (directSmsMode) Color(0xFF34C759) else extra.searchBg,
                                animationSpec = tween(160),
                                label = "smsToggleBg"
                            )
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(smsBg)
                                    .iosPressScale { directSmsMode = !directSmsMode },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = "ارسال مستقیم در پیامک",
                                    tint = if (directSmsMode) Color.White else extra.mutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // دکمه ارسال طلایی (#E4AF0A) با انیمیشن مقیاس فنری
                            val sendScale by animateFloatAsState(
                                targetValue = if (canSubmit) 1f else 0.88f,
                                animationSpec = IosPopSpring,
                                label = "sendScale"
                            )
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .scale(sendScale)
                                    .clip(CircleShape)
                                    .background(
                                        if (!canSubmit) extra.searchBg
                                        else if (directSmsMode) Color(0xFF34C759)
                                        else extra.note
                                    )
                                    .iosPressScale(enabled = canSubmit) { submitCurrent() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "ثبت",
                                    tint = if (canSubmit) Color.White else extra.mutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // منوی Haptic Long-Press (Peek & Pop) برای کارت‌های تایم‌لاین
        contextEntry?.let { target ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.22f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { contextEntry = null },
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    elevation = 16.dp,
                    alphaLight = 0.92f,
                    alphaDark = 0.88f,
                    modifier = Modifier.fillMaxWidth(0.76f)
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        TimelineContextRow("ویرایش", Icons.Rounded.Edit) {
                            contextEntry = null; editingEntry = target
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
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
                        onUpdateEntry(target, editText.trim(), PersianDate.toLatinDigits(editAmount).toLongOrNull())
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
private fun ComposerSlidingTypeBar(
    selectedType: EntryType,
    isDark: Boolean,
    onSelect: (EntryType) -> Unit
) {
    val extra = LocalSarvakColors.current
    val types = EntryType.entries
    val selectedIdx = types.indexOf(selectedType).coerceAtLeast(0)
    val trackColor = if (isDark) Color(0xFF2C2C2E) else Color(0x14767680)
    val activeBg by animateColorAsState(extra.softFor(selectedType), animationSpec = tween(200), label = "typeSlideBg")

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .padding(3.dp)
    ) {
        val segWidth = maxWidth / types.size
        val offsetX by animateDpAsState(
            targetValue = segWidth * selectedIdx,
            animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f),
            label = "composerTypeSlide"
        )
        Box(
            modifier = Modifier
                .offset(x = offsetX)
                .width(segWidth)
                .height(32.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(activeBg)
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            types.forEach { t ->
                val isSel = t == selectedType
                val fg = if (isSel) {
                    if (!isDark && t == EntryType.NOTE) Color(0xFFB8860B) else extra.colorFor(t)
                } else extra.mutedText
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(t) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = t.label,
                        fontFamily = Vazirmatn,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ComposerCircleBtn(icon: ImageVector, desc: String, tint: Color, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(extra.searchBg)
            .iosPressScale(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun TimelineContextRow(
    label: String,
    icon: ImageVector,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = Vazirmatn, fontSize = 15.sp, color = textColor)
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun VoiceRecordingBar(
    seconds: Int,
    onCancel: () -> Unit,
    onStopAndSave: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val inf = rememberInfiniteTransition(label = "rec")
    val alpha by inf.animateFloat(1f, 0.25f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "recDot")
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(onClick = onCancel) { Icon(Icons.Rounded.Close, contentDescription = "لغو", tint = extra.red) }
        Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(extra.red.copy(alpha = alpha)))
        Text("در حال ضبط ویس... ${MediaUtils.formatDuration(seconds * 1000)}", style = MaterialTheme.typography.titleSmall, color = extra.red, modifier = Modifier.weight(1f))
        Button(
            onClick = onStopAndSave,
            colors = ButtonDefaults.buttonColors(containerColor = extra.note),
            shape = RoundedCornerShape(999.dp)
        ) {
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
    onSendSms: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val checkScale by animateFloatAsState(if (entry.isDone) 1.12f else 1f, IosPopSpring, label = "chk")
    val isPaid = entry.content.startsWith("پرداخت") || entry.content.startsWith("فروش")
    val isReceived = entry.content.startsWith("دریافت") || entry.content.startsWith("خرید")

    val lines = remember(entry.content) { entry.content.split("\n") }
    val firstLine = lines.firstOrNull().orEmpty()
    val restLines = if (lines.size > 1) lines.drop(1).joinToString("\n") else ""

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(baseColor = Color.Transparent, onLongClick = onOpenMenu, onClick = {}),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp,
        color = extra.cardBg
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    TypePill(entry.type)
                    if (entry.type == EntryType.FEEDBACK) {
                        SmallBadge(
                            if (entry.isDone) "انجام شد" else "در حال انجام",
                            extra.feedbackSoft,
                            extra.feedback
                        )
                    }
                    if (entry.sentViaSms && entry.smsStatus != SmsStatus.CANCELLED) {
                        SmallBadge("✓ ${entry.smsStatus.label}", extra.smsSoft, extra.sms)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .iosPressScale(onClick = onOpenMenu),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "گزینه‌ها", tint = extra.mutedText, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.Top) {
                if (entry.type == EntryType.ACTION) {
                    Icon(
                        imageVector = if (entry.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "تیک انجام",
                        tint = if (entry.isDone) extra.note else extra.note,
                        modifier = Modifier
                            .padding(top = 2.dp, end = 10.dp)
                            .size(22.dp)
                            .scale(checkScale)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onToggleDone
                            )
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = firstLine,
                        fontFamily = Vazirmatn,
                        fontSize = 16.sp,
                        lineHeight = 25.sp,
                        fontWeight = if (restLines.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                        textDecoration = if (entry.type == EntryType.ACTION && entry.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (entry.type == EntryType.ACTION && entry.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface
                    )
                    if (restLines.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = restLines,
                            fontFamily = Vazirmatn,
                            fontSize = 14.5.sp,
                            lineHeight = 23.sp,
                            color = if (entry.type == EntryType.ACTION && entry.isDone) extra.mutedText else extra.bodyText
                        )
                    }
                }
            }

            if (entry.mediaType == "image") {
                Spacer(Modifier.height(8.dp))
                ImageNotePreview(localPath = entry.mediaLocalPath, onClick = onOpenImage)
            }
            if (entry.mediaType == "audio") {
                Spacer(Modifier.height(8.dp))
                VoiceNoteBubble(
                    isPlaying = isPlayingVoice,
                    progress = voiceProgress,
                    durationMs = entry.mediaDurationMs,
                    onTogglePlay = onToggleVoicePlay
                )
            }

            // ردیف ساختاریافته مالی برای معامله
            if (entry.amount != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(extra.dealSoft.copy(alpha = 0.7f))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = PersianDate.formatMoney(entry.amount),
                        fontFamily = Vazirmatn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = extra.deal
                    )
                    if (isPaid || isReceived) {
                        SmallBadge(
                            text = if (isPaid) "پرداختی / طلب" else "دریافتی / بدهی",
                            bg = if (isPaid) extra.smsSoft else extra.red.copy(alpha = 0.14f),
                            fg = if (isPaid) extra.sms else extra.red
                        )
                    }
                }
            }

            if (entry.dueAt != null) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = extra.action, modifier = Modifier.size(13.dp))
                    Text(
                        text = "موعد پیگیری: ${PersianDate.formatDate(entry.dueAt)}",
                        fontFamily = Vazirmatn,
                        fontSize = 12.5.sp,
                        color = extra.action
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = PersianDate.formatTime(entry.createdAt),
                    fontFamily = Vazirmatn,
                    fontSize = 12.5.sp,
                    color = extra.mutedText
                )
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(extra.smsSoft)
                        .iosPressScale(pressedScale = 0.94f, onClick = onSendSms)
                        .padding(horizontal = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms, modifier = Modifier.size(13.dp))
                        Text(
                            text = if (entry.sentViaSms && entry.smsStatus == SmsStatus.SENT) "ارسال مجدد پیامک" else "ارسال در پیامک",
                            fontFamily = Vazirmatn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = extra.sms
                        )
                    }
                }
            }
        }
    }
}
