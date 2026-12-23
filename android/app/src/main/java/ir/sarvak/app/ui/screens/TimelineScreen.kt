package ir.sarvak.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.ui.components.ImageLightboxDialog
import ir.sarvak.app.ui.components.ImageNotePreview
import ir.sarvak.app.ui.components.SmallBadge
import ir.sarvak.app.ui.components.TypePill
import ir.sarvak.app.ui.components.VoiceNoteBubble
import ir.sarvak.app.ui.theme.IosPopSpring
import ir.sarvak.app.ui.theme.IosSpringFloat
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.colorFor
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
    SMS("پیامک‌ها")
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

    var filter by remember { mutableStateOf(TimelineFilter.ALL) }
    var compType by remember { mutableStateOf(EntryType.NOTE) }
    var compText by remember { mutableStateOf("") }
    var compAmountText by remember { mutableStateOf("") }
    var compDealKind by remember { mutableStateOf("فروش / دریافت") }
    var compDueDays by remember { mutableStateOf<Int?>(null) }

    val parsedDealAmount = remember(compAmountText) {
        PersianDate.toLatinDigits(compAmountText).filter { it.isDigit() }.toLongOrNull()
    }
    val canSubmit = remember(compType, compText, parsedDealAmount) {
        compText.isNotBlank() || (compType == EntryType.DEAL && parsedDealAmount != null && parsedDealAmount > 0L)
    }

    fun submitCurrent(sendSms: Boolean) {
        if (!canSubmit) return
        val amount = if (compType == EntryType.DEAL) parsedDealAmount else null
        val due = if (compType == EntryType.ACTION) compDueDays?.let { System.currentTimeMillis() + it * 86_400_000L } else null
        val finalContent = when {
            compType == EntryType.DEAL && compText.isBlank() && amount != null ->
                "$compDealKind — ${PersianDate.formatMoney(amount)}"
            compType == EntryType.DEAL && !compText.trim().startsWith(compDealKind) ->
                "$compDealKind\n${compText.trim()}"
            else -> compText.trim()
        }
        onAddEntry(compType, finalContent, amount, due, sendSms)
        compText = ""
        compAmountText = ""
        compDueDays = null
        keyboard?.hide()
    }

    var showMediaSheet by remember { mutableStateOf(false) }
    var lightboxPath by remember { mutableStateOf<String?>(null) }
    var editingEntry by remember { mutableStateOf<EntryEntity?>(null) }

    val voicePlayer = remember { VoicePlayer() }
    var playingUuid by remember { mutableStateOf<String?>(null) }
    var playProgress by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) {
        onDispose { voicePlayer.stop() }
    }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.editorBg)
    ) {
        // نوار بالای دقیقاً شبیه Apple Notes (< مخاطبان)
        Surface(
            color = extra.editorBg,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            keyboard?.hide()
                            voicePlayer.stop()
                            onBack()
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                        contentDescription = "بازگشت",
                        tint = extra.note,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text("مخاطبان", color = extra.note, style = MaterialTheme.typography.titleSmall)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onEditContact)
                        .padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = contact.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val sub = listOf(contact.phone, contact.company).filter { it.isNotBlank() }.joinToString(" · ")
                    if (sub.isNotBlank()) {
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (contact.phone.isNotBlank()) {
                        IconButton(onClick = { PhoneUtils.openDialer(context, contact.phone) }) {
                            Icon(Icons.Rounded.Call, contentDescription = "تماس", tint = extra.note, modifier = Modifier.size(21.dp))
                        }
                    }
                    IconButton(onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTogglePin()
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "سنجاق",
                            tint = if (contact.isPinned) extra.note else extra.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)

        // نوار ظریف حریم خصوصی
        Surface(color = extra.privacyBg, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "خصوصی — فقط زمانی برای مخاطب فرستاده می‌شود که «پیامک» را بزنید.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // نوار تأیید ثبت سابقه پیامک با انیمیشن کشویی نرم
        AnimatedVisibility(
            visible = pendingSmsConfirmEntry != null,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) {
            pendingSmsConfirmEntry?.let { pending ->
                Surface(
                    color = extra.smsSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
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
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                            ) {
                                Text("بله، ثبت شود")
                            }
                        }
                    }
                }
            }
        }

        // فیلترهای سریع
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(TimelineFilter.entries) { f ->
                FilterChip(
                    selected = filter == f,
                    onClick = { filter = f },
                    label = { Text(f.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // محتوای تایم‌لاین / نوت
        if (rows.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(contact.name, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "اولین یادداشت، ویس، عکس، اقدام یا معامله را در نوار پایین ثبت کنید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extra.mutedText
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = row.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.mutedText
                                )
                            }
                        }
                        is TimelineRow.EntryItem -> {
                            val e = row.entry
                            AppleNoteEntryCard(
                                entry = e,
                                isPlayingVoice = playingUuid == e.uuid,
                                voiceProgress = if (playingUuid == e.uuid) playProgress else 0f,
                                onToggleVoicePlay = {
                                    val path = e.mediaLocalPath
                                    if (path.isNullOrBlank()) return@AppleNoteEntryCard
                                    if (playingUuid == e.uuid) {
                                        voicePlayer.stop()
                                        playingUuid = null
                                        playProgress = 0f
                                    } else {
                                        val started = voicePlayer.play(e.uuid, path) {
                                            playingUuid = null
                                            playProgress = 0f
                                        }
                                        if (started) {
                                            playingUuid = e.uuid
                                            playProgress = 0f
                                        }
                                    }
                                },
                                onOpenImage = { p -> lightboxPath = p },
                                onToggleDone = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleDone(e)
                                },
                                onSendSms = { onSendEntrySms(e) },
                                onCopy = { PhoneUtils.copyToClipboard(context, e.content) },
                                onShare = { PhoneUtils.shareText(context, e.content) },
                                onEdit = { editingEntry = e },
                                onDelete = { onDeleteEntry(e) }
                            )
                        }
                    }
                }
            }
        }

        // نوار ابزار پایین شبیه Apple Notes (چک‌لیست/تگ، عکس/دوربین، ویس، پیامک، ثبت)
        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
        Surface(
            color = extra.groupedBg,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .animateContentSize(animationSpec = tween(durationMillis = 140))
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (isRecordingVoice) {
                    VoiceRecordingBar(
                        seconds = recordingSeconds,
                        onCancel = onCancelVoiceRecord,
                        onStopAndSave = onStopVoiceAndSave
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        items(EntryType.entries) { t ->
                            FilterChip(
                                selected = compType == t,
                                onClick = { compType = t },
                                label = { Text(t.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    if (compType == EntryType.DEAL) {
                        Surface(
                            color = extra.dealSoft,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "ثبت معامله (مبلغ به تومان — توضیح پایین اختیاری است)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extra.deal,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    val kinds = listOf("فروش / دریافت", "خرید / پرداخت", "پیش‌فاکتور / مذاکره")
                                    items(kinds) { k ->
                                        FilterChip(
                                            selected = compDealKind == k,
                                            onClick = { compDealKind = k },
                                            label = { Text(k, style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = compAmountText,
                                    onValueChange = { v ->
                                        val digitsOnly = PersianDate.toLatinDigits(v).filter { it.isDigit() }.take(15)
                                        compAmountText = digitsOnly
                                    },
                                    placeholder = { Text("مثلاً 15000000") },
                                    label = { Text("مبلغ معامله (تومان)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Send
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onSend = { submitCurrent(false) }
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = extra.cardBg,
                                        unfocusedContainerColor = extra.cardBg,
                                        focusedBorderColor = extra.deal,
                                        unfocusedBorderColor = extra.hairline
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (parsedDealAmount != null && parsedDealAmount > 0L) {
                                    Text(
                                        text = "مبلغ: ${PersianDate.formatMoney(parsedDealAmount)}  ·  برای ثبت دکمه ارسال را بزنید",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extra.deal,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    if (compType == EntryType.ACTION) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            val opts = listOf(null to "بدون موعد", 0 to "امروز", 1 to "فردا", 3 to "۳ روز دیگر", 7 to "هفته بعد")
                            items(opts) { (days, lbl) ->
                                FilterChip(
                                    selected = compDueDays == days,
                                    onClick = { compDueDays = days },
                                    label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // عکس / دوربین
                        IconButton(
                            onClick = { showMediaSheet = true },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(extra.cardBg)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "عکس یا دوربین", tint = extra.note, modifier = Modifier.size(20.dp))
                        }

                        // ویس
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartVoiceRecord()
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(extra.cardBg)
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = "ضبط ویس", tint = extra.note, modifier = Modifier.size(20.dp))
                        }

                        OutlinedTextField(
                            value = compText,
                            onValueChange = { compText = it },
                            placeholder = {
                                Text(
                                    when (compType) {
                                        EntryType.DEAL -> "شرح معامله (اختیاری)..."
                                        EntryType.ACTION -> "چه اقدامی انجام شود؟"
                                        EntryType.FEEDBACK -> "بازخورد داده‌شده یا دریافت‌شده..."
                                        EntryType.NOTE -> "یادداشت..."
                                    }
                                )
                            },
                            maxLines = 4,
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = extra.cardBg,
                                unfocusedContainerColor = extra.cardBg,
                                focusedBorderColor = extra.note,
                                unfocusedBorderColor = extra.hairline
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        // ارسال در پیامک و ثبت سابقه
                        Surface(
                            color = if (canSubmit) extra.sms else extra.searchBg,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(42.dp)
                                .clickable(enabled = canSubmit) { submitCurrent(true) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = "ثبت و ارسال در پیامک",
                                    tint = if (canSubmit) Color.White else extra.mutedText,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        // ثبت خصوصی
                        Surface(
                            color = if (canSubmit) extra.note else extra.searchBg,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(42.dp)
                                .clickable(enabled = canSubmit) { submitCurrent(false) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "ثبت خصوصی",
                                    tint = if (canSubmit) Color.White else extra.mutedText,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMediaSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMediaSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("افزودن تصویر", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 4.dp))
                Surface(
                    color = extra.groupedBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showMediaSheet = false
                                    onPickGallery()
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = extra.note)
                            Text("انتخاب عکس از گالری", style = MaterialTheme.typography.bodyLarge)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 50.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showMediaSheet = false
                                    onCaptureCamera()
                                }
                                .padding(14.dp),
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

    lightboxPath?.let { path ->
        ImageLightboxDialog(imagePath = path, onDismiss = { lightboxPath = null })
    }

    editingEntry?.let { target ->
        var editText by remember(target.uuid) { mutableStateOf(target.content) }
        var editAmount by remember(target.uuid) { mutableStateOf(target.amount?.toString() ?: "") }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text("ویرایش ${target.type.label}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editText,
                        onValueChange = { editText = it },
                        label = { Text("متن") },
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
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
                        val amt = PersianDate.toLatinDigits(editAmount).toLongOrNull()
                        onUpdateEntry(target, editText.trim(), amt)
                        editingEntry = null
                    },
                    enabled = editText.isNotBlank()
                ) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) { Text("انصراف") }
            }
        )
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
    val alpha by inf.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "recDot"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        IconButton(onClick = onCancel) {
            Icon(Icons.Rounded.Close, contentDescription = "لغو", tint = extra.red)
        }
        Box(
            modifier = Modifier
                .size(11.dp)
                .clip(CircleShape)
                .background(extra.red.copy(alpha = alpha))
        )
        Text(
            text = "در حال ضبط ویس...  ${MediaUtils.formatDuration(seconds * 1000)}",
            style = MaterialTheme.typography.titleSmall,
            color = extra.red,
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = onStopAndSave,
            colors = ButtonDefaults.buttonColors(containerColor = extra.note),
            shape = RoundedCornerShape(99.dp)
        ) {
            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("توقف و ثبت")
        }
    }
}

@Composable
private fun AppleNoteEntryCard(
    entry: EntryEntity,
    isPlayingVoice: Boolean,
    voiceProgress: Float,
    onToggleVoicePlay: () -> Unit,
    onOpenImage: (String) -> Unit,
    onToggleDone: () -> Unit,
    onSendSms: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val extra = LocalSarvakColors.current
    var menuOpen by remember { mutableStateOf(false) }
    val checkScale by animateFloatAsState(
        targetValue = if (entry.isDone) 1.12f else 1f,
        animationSpec = IosPopSpring,
        label = "chk"
    )

    val lines = remember(entry.content) { entry.content.split("\n") }
    val firstLine = lines.firstOrNull().orEmpty()
    val restLines = if (lines.size > 1) lines.drop(1).joinToString("\n") else ""

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = extra.groupedBg
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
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
                    if (entry.sentViaSms && entry.smsStatus != SmsStatus.CANCELLED) {
                        SmallBadge("✓ ${entry.smsStatus.label}", extra.smsSoft, extra.sms)
                    }
                }
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.MoreHoriz, contentDescription = "گزینه‌ها", tint = extra.note, modifier = Modifier.size(20.dp))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("ارسال در پیامک و ثبت سابقه") },
                            leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms) },
                            onClick = { menuOpen = false; onSendSms() }
                        )
                        DropdownMenuItem(
                            text = { Text("ویرایش") },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                            onClick = { menuOpen = false; onEdit() }
                        )
                        DropdownMenuItem(
                            text = { Text("کپی") },
                            leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                            onClick = { menuOpen = false; onCopy() }
                        )
                        DropdownMenuItem(
                            text = { Text("اشتراک‌گذاری") },
                            leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                            onClick = { menuOpen = false; onShare() }
                        )
                        DropdownMenuItem(
                            text = { Text("حذف", color = extra.red) },
                            leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = extra.red) },
                            onClick = { menuOpen = false; onDelete() }
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.Top) {
                if (entry.type == EntryType.ACTION) {
                    Icon(
                        imageVector = if (entry.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "تیک انجام",
                        tint = if (entry.isDone) extra.feedback else extra.note,
                        modifier = Modifier
                            .padding(top = 2.dp, end = 8.dp)
                            .size(22.dp)
                            .scale(checkScale)
                            .clickable(onClick = onToggleDone)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    // دقیقاً شبیه Apple Notes: خط اول بولدتر (عنوان یادداشت)
                    Text(
                        text = firstLine,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (restLines.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                            textDecoration = if (entry.type == EntryType.ACTION && entry.isDone) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (entry.type == EntryType.ACTION && entry.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface
                    )
                    if (restLines.isNotEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = restLines,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            if (entry.mediaType == "image") {
                ImageNotePreview(localPath = entry.mediaLocalPath, onClick = onOpenImage)
            }
            if (entry.mediaType == "audio") {
                VoiceNoteBubble(
                    isPlaying = isPlayingVoice,
                    progress = voiceProgress,
                    durationMs = entry.mediaDurationMs,
                    onTogglePlay = onToggleVoicePlay
                )
            }

            if (entry.amount != null) {
                Spacer(Modifier.height(8.dp))
                SmallBadge("مبلغ: ${PersianDate.formatMoney(entry.amount)}", extra.dealSoft, extra.deal)
            }
            if (entry.dueAt != null) {
                Spacer(Modifier.height(4.dp))
                Text("موعد پیگیری: ${PersianDate.formatDate(entry.dueAt)}", style = MaterialTheme.typography.labelSmall, color = extra.action)
            }
            if (entry.sentViaSms && entry.smsSentAt != null && entry.smsStatus != SmsStatus.CANCELLED) {
                Spacer(Modifier.height(4.dp))
                Text("ثبت‌شده در پیامک‌ها: ${PersianDate.formatDateTime(entry.smsSentAt)}", style = MaterialTheme.typography.labelSmall, color = extra.sms)
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(PersianDate.formatTime(entry.createdAt), style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                Surface(
                    color = extra.smsSoft,
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier.clickable(onClick = onSendSms)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms, modifier = Modifier.size(13.dp))
                        Text(
                            text = if (entry.sentViaSms && entry.smsStatus == SmsStatus.SENT) "ارسال مجدد پیامک" else "ارسال در پیامک",
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.sms
                        )
                    }
                }
            }
        }
    }
}
