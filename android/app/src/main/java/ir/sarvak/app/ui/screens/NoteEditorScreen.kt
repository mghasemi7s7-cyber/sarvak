package ir.sarvak.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.FolderEntity
import ir.sarvak.app.ui.components.ImageLightboxDialog
import ir.sarvak.app.ui.components.ImageNotePreview
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.SmallBadge
import ir.sarvak.app.ui.components.VoiceNoteBubble
import ir.sarvak.app.ui.components.noteTintColor
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.RichNoteUtils
import ir.sarvak.app.util.VoicePlayer
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    entry: EntryEntity,
    folders: List<FolderEntity>,
    contactPhone: String,
    isRecordingVoice: Boolean,
    recordingSeconds: Int,
    onBack: (updated: EntryEntity) -> Unit,
    onSave: (updated: EntryEntity) -> Unit,
    onRequestToggleLock: (entry: EntryEntity, targetLock: Boolean) -> Unit,
    onDelete: (EntryEntity) -> Unit,
    onSendSms: (EntryEntity) -> Unit,
    onPickGallery: () -> Unit,
    onCaptureCamera: () -> Unit,
    onStartVoiceRecord: () -> Unit,
    onStopVoiceAndSave: () -> Unit,
    onCancelVoiceRecord: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val extra = LocalSarvakColors.current

    var title by remember(entry.uuid) { mutableStateOf(entry.title) }
    var content by remember(entry.uuid) { mutableStateOf(entry.content) }
    var type by remember(entry.uuid) { mutableStateOf(entry.type) }
    var folderUuid by remember(entry.uuid) { mutableStateOf(entry.folderUuid) }
    var isPinned by remember(entry.uuid) { mutableStateOf(entry.isPinned) }
    var bgColor by remember(entry.uuid) { mutableStateOf(entry.bgColor) }
    var amountText by remember(entry.uuid) { mutableStateOf(entry.amount?.toString() ?: "") }

    var showFormatBar by remember { mutableStateOf(true) }
    var isPreviewMode by remember { mutableStateOf(entry.content.contains("☐ ") || entry.content.contains("☑ ")) }
    var showMenu by remember { mutableStateOf(false) }
    var showFolderSheet by remember { mutableStateOf(false) }
    var showMediaSheet by remember { mutableStateOf(false) }
    var lightboxPath by remember { mutableStateOf<String?>(null) }

    val voicePlayer = remember { VoicePlayer() }
    var isPlayingVoice by remember { mutableStateOf(false) }
    var playProgress by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) { onDispose { voicePlayer.stop() } }
    LaunchedEffect(isPlayingVoice) {
        while (isPlayingVoice && voicePlayer.isPlaying()) {
            val dur = voicePlayer.durationMs().coerceAtLeast(1)
            playProgress = (voicePlayer.currentPositionMs().toFloat() / dur).coerceIn(0f, 1f)
            delay(120)
        }
        if (isPlayingVoice && !voicePlayer.isPlaying()) {
            isPlayingVoice = false
            playProgress = 0f
        }
    }

    fun buildCurrent(): EntryEntity {
        val parsedAmount = if (type == EntryType.DEAL) {
            PersianDate.toLatinDigits(amountText).filter { it.isDigit() }.toLongOrNull()
        } else null
        return entry.copy(
            title = title.trim(),
            content = content,
            type = type,
            folderUuid = folderUuid,
            isPinned = isPinned,
            bgColor = bgColor,
            amount = parsedAmount
        )
    }

    fun appendFormat(snippet: String) {
        content = if (content.isEmpty() || content.endsWith("\n")) {
            content + snippet
        } else {
            content + "\n" + snippet
        }
    }

    val canvasColor = noteTintColor(bgColor)
    val folderName = folders.firstOrNull { it.uuid == folderUuid }?.name

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasColor)
    ) {
        // نوار بالای شیشه‌ای Liquid Glass
        LiquidGlassSurface(
            shape = RoundedCornerShape(0.dp),
            elevation = 2.dp,
            alphaLight = 0.85f,
            alphaDark = 0.78f,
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
                            val cur = buildCurrent()
                            onSave(cur)
                            onBack(cur)
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForwardIos, contentDescription = "بازگشت", tint = extra.note, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(2.dp))
                    Text("یادداشت‌ها", color = extra.note, style = MaterialTheme.typography.titleSmall)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { isPreviewMode = !isPreviewMode }) {
                        Icon(
                            imageVector = if (isPreviewMode) Icons.Rounded.Edit else Icons.Rounded.Visibility,
                            contentDescription = if (isPreviewMode) "ویرایش" else "پیش‌نمایش",
                            tint = extra.note,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        isPinned = !isPinned
                        onSave(buildCurrent())
                    }) {
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = "سنجاق",
                            tint = if (isPinned) extra.note else extra.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = {
                        val cur = buildCurrent()
                        onSave(cur)
                        onRequestToggleLock(cur, !entry.isLocked)
                    }) {
                        Icon(
                            imageVector = if (entry.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = "قفل",
                            tint = if (entry.isLocked) extra.note else extra.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Rounded.MoreHoriz, contentDescription = "بیشتر", tint = extra.note)
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text("انتقال به پوشه") },
                                leadingIcon = { Icon(Icons.Rounded.Folder, contentDescription = null, tint = extra.note) },
                                onClick = { showMenu = false; showFolderSheet = true }
                            )
                            DropdownMenuItem(
                                text = { Text("ارسال با پیامک") },
                                leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms) },
                                onClick = {
                                    showMenu = false
                                    val cur = buildCurrent()
                                    onSave(cur)
                                    onSendSms(cur)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("کپی کل متن") },
                                leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    PhoneUtils.copyToClipboard(context, listOf(title, content).filter { it.isNotBlank() }.joinToString("\n"))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("اشتراک‌گذاری") },
                                leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                                onClick = {
                                    showMenu = false
                                    PhoneUtils.shareText(context, listOf(title, content).filter { it.isNotBlank() }.joinToString("\n"))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("انتقال به سطل زباله", color = extra.red) },
                                leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = extra.red) },
                                onClick = {
                                    showMenu = false
                                    onDelete(entry)
                                }
                            )
                        }
                    }
                    TextButton(onClick = {
                        val cur = buildCurrent()
                        onSave(cur)
                        onBack(cur)
                    }) {
                        Text("ذخیره", color = extra.note, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // محتوای اصلی ویرایشگر Apple Notes
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = PersianDate.formatDateTime(entry.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.mutedText
                )
                if (folderName != null) {
                    SmallBadge(folderName, extra.noteSoft, extra.note)
                }
                if (entry.isLocked) {
                    SmallBadge("🔒 قفل‌شده", extra.noteSoft, extra.note)
                }
            }

            Spacer(Modifier.height(10.dp))

            // نوع یادداشت (یادداشت / اقدام / بازخورد / معامله)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(EntryType.entries) { t ->
                    FilterChip(
                        selected = type == t,
                        onClick = { type = t },
                        label = { Text(t.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            if (type == EntryType.DEAL) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { v -> amountText = PersianDate.toLatinDigits(v).filter { it.isDigit() }.take(15) },
                    label = { Text("مبلغ معامله (تومان)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                val amtLong = amountText.toLongOrNull()
                if (amtLong != null && amtLong > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(PersianDate.formatMoney(amtLong), style = MaterialTheme.typography.labelSmall, color = extra.deal)
                }
            }

            Spacer(Modifier.height(12.dp))

            // عنوان بولد دقیقاً شبیه Apple Notes
            Box(modifier = Modifier.fillMaxWidth()) {
                if (title.isEmpty()) {
                    Text(
                        "عنوان یادداشت...",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = extra.mutedText.copy(alpha = 0.6f)
                    )
                }
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(extra.note),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(Modifier.height(12.dp))

            // پیوست تصویر یا ویس
            if (entry.mediaType == "image" && !entry.mediaLocalPath.isNullOrBlank()) {
                ImageNotePreview(localPath = entry.mediaLocalPath, onClick = { lightboxPath = it })
                Spacer(Modifier.height(10.dp))
            }
            if (entry.mediaType == "audio" && !entry.mediaLocalPath.isNullOrBlank()) {
                VoiceNoteBubble(
                    isPlaying = isPlayingVoice,
                    progress = playProgress,
                    durationMs = entry.mediaDurationMs,
                    onTogglePlay = {
                        val path = entry.mediaLocalPath ?: return@VoiceNoteBubble
                        if (isPlayingVoice) {
                            voicePlayer.stop()
                            isPlayingVoice = false
                            playProgress = 0f
                        } else if (voicePlayer.play(entry.uuid, path) { isPlayingVoice = false; playProgress = 0f }) {
                            isPlayingVoice = true
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
            }

            // بدنه: حالت تعاملی پیش‌نمایش چک‌لیست + Rich Text یا ویرایش آزاد
            if (isPreviewMode) {
                val lines = content.split("\n")
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lines.forEachIndexed { idx, line ->
                        val trimmed = line.trimStart()
                        val isUnchecked = trimmed.startsWith("☐ ")
                        val isChecked = trimmed.startsWith("☑ ")
                        if (isUnchecked || isChecked) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        content = RichNoteUtils.toggleChecklistLine(content, idx)
                                        onSave(buildCurrent())
                                    }
                                    .padding(vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = if (isChecked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isChecked) extra.feedback else extra.note,
                                    modifier = Modifier.padding(top = 2.dp, end = 8.dp).size(22.dp)
                                )
                                Text(
                                    text = RichNoteUtils.formatRichText(
                                        trimmed.removePrefix("☐ ").removePrefix("☑ "),
                                        extra.note,
                                        extra.noteSoft
                                    ),
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = if (isChecked) extra.mutedText else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        } else {
                            Text(
                                text = RichNoteUtils.formatRichText(line, extra.note, extra.noteSoft),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth().height(340.dp)) {
                    if (content.isEmpty()) {
                        Text(
                            "شروع به نوشتن کنید...\nمی‌توانید از نوار ابزار پایین تیتر، بولد، هایلایت، چک‌لیست و #هشتگ اضافه کنید.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = extra.mutedText.copy(alpha = 0.6f)
                        )
                    }
                    BasicTextField(
                        value = content,
                        onValueChange = { content = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(extra.note),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.height(90.dp))
        }

        // نوار ابزار شناور شیشه‌ای شبیه Apple Notes Liquid Glass
        LiquidGlassSurface(
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            elevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .animateContentSize(tween(150))
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                if (isRecordingVoice) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = onCancelVoiceRecord) { Text("لغو", color = extra.red) }
                        Text("در حال ضبط... ${MediaUtils.formatDuration(recordingSeconds * 1000)}", color = extra.red, fontWeight = FontWeight.Bold)
                        Button(onClick = onStopVoiceAndSave, colors = ButtonDefaults.buttonColors(containerColor = extra.note)) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ثبت ویس")
                        }
                    }
                } else {
                    AnimatedVisibility(visible = showFormatBar) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                item { FormatChip("H1") { isPreviewMode = false; appendFormat("# عنوان") } }
                                item { FormatChip("H2") { isPreviewMode = false; appendFormat("## زیرعنوان") } }
                                item { FormatIconBtn(Icons.Rounded.FormatBold) { isPreviewMode = false; content += " **متن ضخیم**" } }
                                item { FormatIconBtn(Icons.Rounded.FormatItalic) { isPreviewMode = false; content += " *متن کج*" } }
                                item { FormatIconBtn(Icons.Rounded.FormatUnderlined) { isPreviewMode = false; content += " __زیرخط__" } }
                                item { FormatIconBtn(Icons.Rounded.FormatStrikethrough) { isPreviewMode = false; content += " ~~خط‌خورده~~" } }
                                item { FormatIconBtn(Icons.Rounded.Highlight) { isPreviewMode = false; content += " ==هایلایت==" } }
                                item { FormatIconBtn(Icons.Rounded.Tag) { isPreviewMode = false; content += " #برچسب" } }
                            }
                            // انتخاب رنگ ملایم کارت یادداشت
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("رنگ:", style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                                (0..5).forEach { idx ->
                                    val c = noteTintColor(idx)
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(c)
                                            .border(
                                                width = if (bgColor == idx) 2.dp else 1.dp,
                                                color = if (bgColor == idx) extra.note else extra.hairline,
                                                shape = CircleShape
                                            )
                                            .clickable { bgColor = idx; onSave(buildCurrent()) }
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showFormatBar = !showFormatBar }) {
                            Icon(Icons.Rounded.TextFormat, contentDescription = "قالب‌بندی Aa", tint = if (showFormatBar) extra.note else extra.mutedText)
                        }
                        IconButton(onClick = { isPreviewMode = false; appendFormat("☐ مورد جدید") }) {
                            Icon(Icons.Rounded.CheckBox, contentDescription = "چک‌لیست", tint = extra.note)
                        }
                        IconButton(onClick = { isPreviewMode = false; appendFormat("• مورد") }) {
                            Icon(Icons.Rounded.FormatListBulleted, contentDescription = "لیست نقطه‌ای", tint = extra.note)
                        }
                        IconButton(onClick = { showMediaSheet = true }) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "عکس", tint = extra.note)
                        }
                        IconButton(onClick = onStartVoiceRecord) {
                            Icon(Icons.Rounded.Mic, contentDescription = "ویس", tint = extra.note)
                        }
                        IconButton(onClick = { showFolderSheet = true }) {
                            Icon(Icons.Rounded.Folder, contentDescription = "پوشه", tint = extra.note)
                        }
                    }
                }
            }
        }
    }

    if (showFolderSheet) {
        ModalBottomSheet(onDismissRequest = { showFolderSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                Text("انتخاب پوشه / دسته‌بندی", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 10.dp))
                folders.forEach { f ->
                    val sel = folderUuid == f.uuid
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) extra.noteSoft else Color.Transparent)
                            .clickable {
                                folderUuid = f.uuid
                                showFolderSheet = false
                                onSave(buildCurrent())
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Folder, contentDescription = null, tint = extra.note)
                        Text(f.name, style = MaterialTheme.typography.bodyLarge, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }

    if (showMediaSheet) {
        ModalBottomSheet(onDismissRequest = { showMediaSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { showMediaSheet = false; onPickGallery() }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = extra.note)
                    Text("انتخاب عکس از گالری", style = MaterialTheme.typography.bodyLarge)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { showMediaSheet = false; onCaptureCamera() }.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = extra.note)
                    Text("عکاسی با دوربین", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }

    lightboxPath?.let { p -> ImageLightboxDialog(imagePath = p, onDismiss = { lightboxPath = null }) }
}

@Composable
private fun FormatChip(label: String, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    Surface(
        color = extra.noteSoft,
        shape = RoundedCornerShape(9.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = extra.note,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun FormatIconBtn(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    IconButton(onClick = onClick, modifier = Modifier.size(34.dp)) {
        Icon(icon, contentDescription = null, tint = extra.note, modifier = Modifier.size(19.dp))
    }
}
