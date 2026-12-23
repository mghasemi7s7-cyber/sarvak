package ir.sarvak.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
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
import ir.sarvak.app.ui.components.VoiceNoteBubble
import ir.sarvak.app.ui.components.noteTintColor
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.InlineStyleKind
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.RichBlock
import ir.sarvak.app.util.RichBlockType
import ir.sarvak.app.util.RichDocument
import ir.sarvak.app.util.RichDocumentEngine
import ir.sarvak.app.util.VoicePlayer
import kotlinx.coroutines.delay

private val AppleYellow = Color(0xFFE5B400)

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
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)

    val initialDoc = remember(entry.uuid) {
        RichDocumentEngine.loadDocument(entry.title, entry.content, entry.richJson)
    }

    var blocks by remember(entry.uuid) { mutableStateOf(initialDoc.blocks) }
    var focusedBlockId by remember(entry.uuid) { mutableStateOf(initialDoc.blocks.firstOrNull()?.id) }
    var selectionMap by remember(entry.uuid) { mutableStateOf<Map<String, TextRange>>(emptyMap()) }
    var activeTypingStyles by remember(entry.uuid) { mutableStateOf<Set<InlineStyleKind>>(emptySet()) }
    var pendingFocusId by remember { mutableStateOf<String?>(null) }
    var pendingFocusCursor by remember { mutableIntStateOf(0) }
    val focusRequesters = remember(entry.uuid) { mutableMapOf<String, FocusRequester>() }

    // تاریخچه Undo / Redo واقعی
    val undoStack = remember(entry.uuid) { mutableStateListOf<List<RichBlock>>() }
    val redoStack = remember(entry.uuid) { mutableStateListOf<List<RichBlock>>() }
    var lastTypingPushTime by remember { mutableLongStateOf(0L) }

    var type by remember(entry.uuid) { mutableStateOf(entry.type) }
    var folderUuid by remember(entry.uuid) { mutableStateOf(entry.folderUuid) }
    var isPinned by remember(entry.uuid) { mutableStateOf(entry.isPinned) }
    var bgColor by remember(entry.uuid) { mutableStateOf(entry.bgColor) }
    var amountText by remember(entry.uuid) { mutableStateOf(entry.amount?.toString() ?: "") }

    // نوار قالب‌بندی Aa — به‌صورت پیش‌فرض جمع است (دقیقاً شبیه اسکرین‌شات ۲) و با زدن Aa باز می‌شود (اسکرین‌شات ۱)
    var showStyleBar by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showFolderSheet by remember { mutableStateOf(false) }
    var showAttachSheet by remember { mutableStateOf(false) }
    var showColorSheet by remember { mutableStateOf(false) }
    var showTypeSheet by remember { mutableStateOf(false) }
    var lightboxPath by remember { mutableStateOf<String?>(null) }
    var saveTick by remember { mutableIntStateOf(0) }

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

    fun pushUndoSnapshot(snapshot: List<RichBlock>, coalesce: Boolean = false) {
        val now = System.currentTimeMillis()
        if (coalesce && undoStack.isNotEmpty() && (now - lastTypingPushTime) < 1200L) {
            return
        }
        undoStack.add(snapshot)
        if (undoStack.size > 40) undoStack.removeAt(0)
        redoStack.clear()
        lastTypingPushTime = now
    }

    fun performUndo() {
        if (undoStack.isEmpty()) return
        redoStack.add(blocks)
        blocks = undoStack.removeAt(undoStack.lastIndex)
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        saveTick++
    }

    fun performRedo() {
        if (redoStack.isEmpty()) return
        undoStack.add(blocks)
        blocks = redoStack.removeAt(redoStack.lastIndex)
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        saveTick++
    }

    fun buildCurrentEntry(): EntryEntity {
        val doc = RichDocument(blocks)
        val (plainTitle, plainContent) = RichDocumentEngine.extractTitleAndPlainContent(doc)
        val richJson = RichDocumentEngine.toJson(doc)
        val parsedAmount = if (type == EntryType.DEAL) {
            PersianDate.toLatinDigits(amountText).filter { it.isDigit() }.toLongOrNull()
        } else null
        return entry.copy(
            title = plainTitle,
            content = plainContent,
            richJson = richJson,
            type = type,
            folderUuid = folderUuid,
            isPinned = isPinned,
            bgColor = bgColor,
            amount = parsedAmount
        )
    }

    // ذخیره خودکار با تأخیر کوتاه تا هیچ تایپی از دست نرود
    LaunchedEffect(saveTick) {
        if (saveTick == 0) return@LaunchedEffect
        delay(550)
        onSave(buildCurrentEntry())
    }

    // انتقال نرم فوکوس هنگام Enter یا Backspace
    LaunchedEffect(pendingFocusId) {
        val target = pendingFocusId ?: return@LaunchedEffect
        delay(35)
        runCatching { focusRequesters[target]?.requestFocus() }
        focusedBlockId = target
        pendingFocusId = null
    }

    fun focusedBlockIndex(): Int {
        val idx = blocks.indexOfFirst { it.id == focusedBlockId }
        return if (idx >= 0) idx else (blocks.lastIndex.coerceAtLeast(0))
    }

    fun setBlockTypeForCurrent(newType: RichBlockType) {
        val idx = focusedBlockIndex()
        val cur = blocks.getOrNull(idx) ?: return
        if (cur.type == newType) return
        pushUndoSnapshot(blocks)
        val updated = blocks.toMutableList()
        val converted = RichDocumentEngine.changeBlockType(cur, newType)
        updated[idx] = converted
        blocks = updated
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        saveTick++
    }

    fun insertOrToggleListBlock(listType: RichBlockType) {
        val idx = focusedBlockIndex()
        val cur = blocks.getOrNull(idx) ?: return
        pushUndoSnapshot(blocks)
        val updated = blocks.toMutableList()
        if (cur.type == listType) {
            updated[idx] = cur.copy(type = RichBlockType.BODY, checked = false)
        } else if (cur.type == RichBlockType.TABLE) {
            val newB = RichBlock(type = listType, text = "")
            updated.add(idx + 1, newB)
            pendingFocusId = newB.id
            pendingFocusCursor = 0
        } else {
            updated[idx] = cur.copy(type = listType, checked = false)
        }
        blocks = updated
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        saveTick++
    }

    fun insertTableBlock() {
        val idx = focusedBlockIndex()
        pushUndoSnapshot(blocks)
        val tableBlock = RichBlock(
            type = RichBlockType.TABLE,
            rows = listOf(listOf("", ""), listOf("", ""))
        )
        val trailing = RichBlock(type = RichBlockType.BODY, text = "")
        val updated = blocks.toMutableList()
        updated.add(idx + 1, tableBlock)
        if (idx + 2 > updated.lastIndex) updated.add(trailing)
        blocks = updated
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        saveTick++
    }

    fun toggleInlineStyle(kind: InlineStyleKind) {
        val idx = focusedBlockIndex()
        val cur = blocks.getOrNull(idx) ?: return
        if (cur.type == RichBlockType.TABLE) return
        val sel = selectionMap[cur.id] ?: TextRange(cur.text.length)
        val hasSelection = sel.start != sel.end
        if (hasSelection) {
            pushUndoSnapshot(blocks)
            val updated = blocks.toMutableList()
            updated[idx] = RichDocumentEngine.toggleStyleOnRange(cur, kind, sel)
            blocks = updated
            saveTick++
        } else {
            activeTypingStyles = if (kind in activeTypingStyles) {
                activeTypingStyles - kind
            } else {
                activeTypingStyles + kind
            }
        }
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun insertTagAtCursor() {
        val idx = focusedBlockIndex()
        val cur = blocks.getOrNull(idx) ?: return
        if (cur.type == RichBlockType.TABLE) return
        pushUndoSnapshot(blocks)
        val sel = selectionMap[cur.id] ?: TextRange(cur.text.length)
        val pos = sel.end.coerceIn(0, cur.text.length)
        val prefix = if (pos > 0 && cur.text[pos - 1] != ' ') " #" else "#"
        val newText = cur.text.substring(0, pos) + prefix + cur.text.substring(pos)
        val updated = blocks.toMutableList()
        updated[idx] = RichDocumentEngine.applyTextEdit(cur, newText, emptySet())
        blocks = updated
        val newCursor = pos + prefix.length
        selectionMap = selectionMap + (cur.id to TextRange(newCursor))
        saveTick++
    }

    val canvasBg = if (bgColor == 0) extra.editorBg else noteTintColor(bgColor)
    val accentYellow = if (isDark) Color(0xFFFFD60A) else AppleYellow
    val highlightBg = accentYellow.copy(alpha = if (isDark) 0.36f else 0.30f)
    val focusedBlock = blocks.getOrNull(focusedBlockIndex())
    val activeSel = focusedBlock?.let { selectionMap[it.id] ?: TextRange(it.text.length) } ?: TextRange.Zero
    val folderName = folders.firstOrNull { it.uuid == folderUuid }?.name

    BackHandler {
        val cur = buildCurrentEntry()
        onSave(cur)
        onBack(cur)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
    ) {
        // فضای نوشتاری خالص دقیقاً شبیه اسکرین‌شات‌های ۱ تا ۳
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(top = 64.dp, bottom = 156.dp, start = 20.dp, end = 20.dp)
                .imePadding()
        ) {
            // نمایش مبلغ معامله فقط اگر نوع یادداشت «معامله» باشد (تا نوت‌های معمولی ۱۰۰٪ تمیز بمانند)
            if (type == EntryType.DEAL) {
                Surface(
                    color = extra.dealSoft,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("معامله", style = MaterialTheme.typography.labelMedium, color = extra.deal, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { v ->
                                amountText = PersianDate.toLatinDigits(v).filter { it.isDigit() }.take(15)
                                saveTick++
                            },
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
                }
            } else if (type != EntryType.NOTE || entry.isLocked) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    if (type != EntryType.NOTE) {
                        Text(type.label, style = MaterialTheme.typography.labelSmall, color = extra.action)
                    }
                    if (entry.isLocked) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = accentYellow, modifier = Modifier.size(13.dp))
                            Text("قفل‌شده", style = MaterialTheme.typography.labelSmall, color = accentYellow)
                        }
                    }
                }
            }

            // پیوست‌های تصویر و ویس
            if (entry.mediaType == "image" && !entry.mediaLocalPath.isNullOrBlank()) {
                ImageNotePreview(localPath = entry.mediaLocalPath, onClick = { lightboxPath = it })
                Spacer(Modifier.height(12.dp))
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
                Spacer(Modifier.height(12.dp))
            }

            // رندر بلاک‌های واقعی WYSIWYG (صفر ستاره، صفر شارپ!)
            var numberedCounter = 0
            blocks.forEachIndexed { idx, block ->
                if (block.type == RichBlockType.NUMBERED) numberedCounter++ else numberedCounter = 0
                val displayNumber = numberedCounter

                if (block.type == RichBlockType.TABLE) {
                    RichTableEditorBlock(
                        block = block,
                        isDark = isDark,
                        accent = accentYellow,
                        onUpdate = { updatedTable ->
                            pushUndoSnapshot(blocks, coalesce = true)
                            val list = blocks.toMutableList()
                            list[idx] = updatedTable
                            blocks = list
                            saveTick++
                        },
                        onDeleteTable = {
                            pushUndoSnapshot(blocks)
                            val list = blocks.toMutableList().apply { removeAt(idx) }
                            if (list.isEmpty()) list.add(RichBlock(type = RichBlockType.BODY, text = ""))
                            blocks = list
                            saveTick++
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                } else {
                    val requester = focusRequesters.getOrPut(block.id) { FocusRequester() }
                    val curSel = selectionMap[block.id] ?: TextRange(block.text.length)
                    val safeSel = TextRange(
                        curSel.start.coerceIn(0, block.text.length),
                        curSel.end.coerceIn(0, block.text.length)
                    )
                    val tfv = TextFieldValue(
                        text = block.text,
                        selection = if (pendingFocusId == block.id) TextRange(pendingFocusCursor.coerceIn(0, block.text.length)) else safeSel
                    )

                    val baseStyle = when (block.type) {
                        RichBlockType.TITLE -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 36.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDirection = TextDirection.Content
                        )
                        RichBlockType.HEADING -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            lineHeight = 30.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDirection = TextDirection.Content
                        )
                        RichBlockType.SUBHEADING -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Medium,
                            fontSize = 17.sp,
                            lineHeight = 25.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDirection = TextDirection.Content
                        )
                        RichBlockType.QUOTE -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.5.sp,
                            lineHeight = 25.sp,
                            color = extra.mutedText,
                            textDirection = TextDirection.Content
                        )
                        else -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.5.sp,
                            lineHeight = 25.sp,
                            color = if (block.type == RichBlockType.CHECKLIST && block.checked) extra.mutedText else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (block.type == RichBlockType.CHECKLIST && block.checked) TextDecoration.LineThrough else TextDecoration.None,
                            textDirection = TextDirection.Content
                        )
                    }

                    val visualTransformation = remember(block.id, block.text, block.spans, accentYellow, highlightBg) {
                        VisualTransformation {
                            TransformedText(
                                text = RichDocumentEngine.buildStyledAnnotatedString(block, accentYellow, highlightBg),
                                offsetMapping = OffsetMapping.Identity
                            )
                        }
                    }

                    val placeholderText = when {
                        idx == 0 && blocks.size == 1 && block.type == RichBlockType.TITLE -> "عنوان"
                        idx == 0 && block.type == RichBlockType.TITLE -> "عنوان"
                        block.type == RichBlockType.HEADING -> "تیتر"
                        block.type == RichBlockType.SUBHEADING -> "زیرتیتر"
                        block.type == RichBlockType.CHECKLIST -> "مورد چک‌لیست..."
                        block.type == RichBlockType.BULLET -> "مورد..."
                        block.type == RichBlockType.NUMBERED -> "مورد..."
                        block.type == RichBlockType.QUOTE -> "نقل‌قول..."
                        else -> if (blocks.size == 1 || (blocks.size == 2 && idx == 1 && block.text.isEmpty())) "شروع به نوشتن کنید..." else ""
                    }

                    val topPad = when (block.type) {
                        RichBlockType.TITLE -> if (idx == 0) 4.dp else 14.dp
                        RichBlockType.HEADING -> 12.dp
                        RichBlockType.SUBHEADING -> 8.dp
                        else -> 3.dp
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = topPad, bottom = 3.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        when (block.type) {
                            RichBlockType.CHECKLIST -> {
                                Icon(
                                    imageVector = if (block.checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = "تیک",
                                    tint = if (block.checked) accentYellow else extra.mutedText.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .padding(top = 2.dp, end = 10.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            pushUndoSnapshot(blocks)
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val list = blocks.toMutableList()
                                            list[idx] = block.copy(checked = !block.checked)
                                            blocks = list
                                            saveTick++
                                        }
                                )
                            }
                            RichBlockType.BULLET -> {
                                Text(
                                    text = "•",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accentYellow,
                                    modifier = Modifier.padding(top = 1.dp, start = 4.dp, end = 10.dp)
                                )
                            }
                            RichBlockType.NUMBERED -> {
                                Text(
                                    text = "${PersianDate.toPersianDigits(displayNumber.toString())}.",
                                    fontFamily = Vazirmatn,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = accentYellow,
                                    modifier = Modifier.padding(top = 2.dp, end = 8.dp).widthIn(min = 20.dp)
                                )
                            }
                            RichBlockType.QUOTE -> {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 3.dp, end = 10.dp)
                                        .width(3.dp)
                                        .height(22.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(accentYellow)
                                )
                            }
                            else -> Unit
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            if (block.text.isEmpty() && placeholderText.isNotEmpty()) {
                                Text(
                                    text = placeholderText,
                                    style = baseStyle.copy(color = extra.mutedText.copy(alpha = 0.45f))
                                )
                            }
                            BasicTextField(
                                value = tfv,
                                onValueChange = { newVal ->
                                    val newText = newVal.text
                                    if (newText.contains('\n')) {
                                        // کلید Enter: شکستن بلاک به صورت طبیعی (مثل Apple Notes)
                                        val nlIdx = newText.indexOf('\n')
                                        val beforeNew = newText.replace("\n", "")
                                        // اگر فقط یک Enter زده شده باشد:
                                        val singleNewline = newText.count { it == '\n' } == 1
                                        pushUndoSnapshot(blocks)
                                        if (singleNewline) {
                                            val updatedCur = RichDocumentEngine.applyTextEdit(block, beforeNew, activeTypingStyles)
                                            val tmp = blocks.toMutableList().apply { set(idx, updatedCur) }
                                            val (splitList, target) = RichDocumentEngine.splitBlockOnEnter(tmp, idx, nlIdx)
                                            blocks = splitList
                                            val targetBlock = splitList.getOrNull(target.first)
                                            if (targetBlock != null) {
                                                pendingFocusId = targetBlock.id
                                                pendingFocusCursor = target.second
                                                selectionMap = selectionMap + (targetBlock.id to TextRange(target.second))
                                            }
                                        } else {
                                            // Paste چندخطی
                                            val pastedLines = newText.split("\n")
                                            val updated = blocks.toMutableList()
                                            updated[idx] = RichDocumentEngine.applyTextEdit(block, pastedLines.first(), emptySet())
                                            val extraBlocks = pastedLines.drop(1).map { line ->
                                                RichBlock(type = RichBlockType.BODY, text = line)
                                            }
                                            updated.addAll(idx + 1, extraBlocks)
                                            blocks = updated
                                            val last = extraBlocks.last()
                                            pendingFocusId = last.id
                                            pendingFocusCursor = last.text.length
                                        }
                                        saveTick++
                                    } else {
                                        if (newText != block.text) {
                                            pushUndoSnapshot(blocks, coalesce = true)
                                            val updatedCur = RichDocumentEngine.applyTextEdit(block, newText, activeTypingStyles)
                                            val list = blocks.toMutableList()
                                            list[idx] = updatedCur
                                            blocks = list
                                            saveTick++
                                        }
                                        selectionMap = selectionMap + (block.id to newVal.selection)
                                    }
                                },
                                textStyle = baseStyle,
                                cursorBrush = SolidColor(accentYellow),
                                visualTransformation = visualTransformation,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(requester)
                                    .onFocusChanged { fs ->
                                        if (fs.isFocused) {
                                            focusedBlockId = block.id
                                        }
                                    }
                                    .onPreviewKeyEvent { keyEvent ->
                                        if (keyEvent.type == KeyEventType.KeyDown &&
                                            keyEvent.key == Key.Backspace &&
                                            safeSel.start == 0 && safeSel.end == 0 &&
                                            (idx > 0 || block.type in setOf(
                                                RichBlockType.CHECKLIST,
                                                RichBlockType.BULLET,
                                                RichBlockType.NUMBERED,
                                                RichBlockType.QUOTE
                                            ))
                                        ) {
                                            pushUndoSnapshot(blocks)
                                            val (mergedList, target) = RichDocumentEngine.mergeWithPreviousOnBackspace(blocks, idx)
                                            blocks = mergedList
                                            val targetBlock = mergedList.getOrNull(target.first)
                                            if (targetBlock != null) {
                                                pendingFocusId = targetBlock.id
                                                pendingFocusCursor = target.second
                                                selectionMap = selectionMap + (targetBlock.id to TextRange(target.second))
                                            }
                                            saveTick++
                                            true
                                        } else {
                                            false
                                        }
                                    }
                            )
                        }
                    }
                }
            }

            // فضای لمسی خالی پایین صفحه برای ادامه نوشتن (مثل Apple Notes)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        val last = blocks.lastOrNull()
                        if (last != null && last.type != RichBlockType.TABLE) {
                            pendingFocusId = last.id
                            pendingFocusCursor = last.text.length
                        } else {
                            val newB = RichBlock(type = RichBlockType.BODY, text = "")
                            blocks = blocks + newB
                            pendingFocusId = newB.id
                            pendingFocusCursor = 0
                        }
                    }
            )
        }

        // نوار بالای شناور دقیقاً مطابق اسکرین‌شات‌های ۱ تا ۳ (دایره‌های شیشه‌ای + دکمه تیک طلایی)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // دکمه دایره‌ای بازگشت (<)
            FloatingCircleButton(onClick = {
                val cur = buildCurrentEntry()
                onSave(cur)
                onBack(cur)
            }) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBackIosNew,
                    contentDescription = "بازگشت",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // دکمه Undo فقط وقتی تاریخچه ویرایش وجود دارد نمایش داده می‌شود (مطابق اسکرین‌شات ۱ و ۲!)
                AnimatedVisibility(visible = undoStack.isNotEmpty()) {
                    FloatingCircleButton(onClick = { performUndo() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "واگرد",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // کپسول اشتراک‌گذاری + بیشتر (↑ ···)
                LiquidGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    elevation = 8.dp,
                    alphaLight = 0.92f,
                    alphaDark = 0.85f,
                    modifier = Modifier.height(44.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val txt = RichDocumentEngine.toShareableText(RichDocument(blocks))
                                    if (txt.isNotBlank()) PhoneUtils.shareText(context, txt)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.IosShare,
                                contentDescription = "اشتراک‌گذاری",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Box {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { showMenu = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreHoriz,
                                    contentDescription = "بیشتر",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                if (redoStack.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("ازنو (Redo)") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = null) },
                                        onClick = { showMenu = false; performRedo() }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text(if (isPinned) "برداشتن سنجاق" else "سنجاق کردن یادداشت") },
                                    leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null, tint = accentYellow) },
                                    onClick = {
                                        showMenu = false
                                        isPinned = !isPinned
                                        onSave(buildCurrentEntry())
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (entry.isLocked) "باز کردن قفل" else "قفل کردن یادداشت") },
                                    leadingIcon = {
                                        Icon(
                                            if (entry.isLocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = accentYellow
                                        )
                                    },
                                    onClick = {
                                        showMenu = false
                                        val cur = buildCurrentEntry()
                                        onSave(cur)
                                        onRequestToggleLock(cur, !entry.isLocked)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(if (folderName != null) "پوشه: $folderName" else "انتقال به پوشه") },
                                    leadingIcon = { Icon(Icons.Rounded.Folder, contentDescription = null, tint = accentYellow) },
                                    onClick = { showMenu = false; showFolderSheet = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("رنگ پس‌زمینه") },
                                    leadingIcon = {
                                        Box(
                                            Modifier.size(18.dp).clip(CircleShape)
                                                .background(noteTintColor(bgColor))
                                                .border(1.dp, extra.mutedText, CircleShape)
                                        )
                                    },
                                    onClick = { showMenu = false; showColorSheet = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("نوع ورودی: ${type.label}") },
                                    leadingIcon = { Icon(Icons.Rounded.Tag, contentDescription = null, tint = extra.action) },
                                    onClick = { showMenu = false; showTypeSheet = true }
                                )
                                DropdownMenuItem(
                                    text = { Text("ارسال با پیامک") },
                                    leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms) },
                                    onClick = {
                                        showMenu = false
                                        val cur = buildCurrentEntry()
                                        onSave(cur)
                                        onSendSms(cur)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("کپی متن") },
                                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                                    onClick = {
                                        showMenu = false
                                        PhoneUtils.copyToClipboard(context, RichDocumentEngine.toShareableText(RichDocument(blocks)))
                                    }
                                )
                                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                                DropdownMenuItem(
                                    text = { Text("حذف یادداشت", color = extra.red) },
                                    leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = extra.red) },
                                    onClick = { showMenu = false; onDelete(entry) }
                                )
                            }
                        }
                    }
                }

                // دکمه دایره‌ای طلایی تأیید (✓) دقیقاً مطابق اسکرین‌شات‌های ۱ تا ۳
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(elevation = 8.dp, shape = CircleShape, spotColor = accentYellow.copy(alpha = 0.45f))
                        .clip(CircleShape)
                        .background(accentYellow)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val cur = buildCurrentEntry()
                            onSave(cur)
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            showStyleBar = false
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "تأیید و ذخیره",
                        tint = if (isDark) Color.Black else Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // نوار ابزار شناور شیشه‌ای Liquid Glass بالای کیبورد (مطابق دقیق اسکرین‌شات‌های ۱، ۲ و ۳!)
        LiquidGlassSurface(
            shape = RoundedCornerShape(28.dp),
            elevation = 14.dp,
            alphaLight = 0.90f,
            alphaDark = 0.84f,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .animateContentSize(tween(170))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                if (isRecordingVoice) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = onCancelVoiceRecord) { Text("لغو", color = extra.red) }
                        Text(
                            "در حال ضبط... ${MediaUtils.formatDuration(recordingSeconds * 1000)}",
                            color = extra.red,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = onStopVoiceAndSave,
                            colors = ButtonDefaults.buttonColors(containerColor = accentYellow, contentColor = if (isDark) Color.Black else Color.White),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ثبت ویس")
                        }
                    }
                } else {
                    // ردیف بالای نوار سبک متن (عنوان / تیتر / زیرتیتر / متن) — مطابق دقیق اسکرین‌شات ۱!
                    AnimatedVisibility(
                        visible = showStyleBar,
                        enter = expandVertically(tween(160)) + fadeIn(tween(140)),
                        exit = shrinkVertically(tween(130)) + fadeOut(tween(100))
                    ) {
                        val activeStyleType = focusedBlock?.type ?: RichBlockType.BODY
                        val trackColor = if (isDark) Color(0xFF2C2C2E) else Color(0xFFEEEEF0)
                        val pillActiveBg = if (isDark) Color(0xFF48484A) else Color.White

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(trackColor)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val styles = listOf(
                                Triple(RichBlockType.TITLE, "عنوان", 14.5.sp to FontWeight.Bold),
                                Triple(RichBlockType.HEADING, "تیتر", 13.5.sp to FontWeight.Bold),
                                Triple(RichBlockType.SUBHEADING, "زیرتیتر", 12.5.sp to FontWeight.Medium),
                                Triple(RichBlockType.BODY, "متن", 12.5.sp to FontWeight.Normal)
                            )
                            styles.forEach { (bType, label, fontSpec) ->
                                val selected = activeStyleType == bType
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (selected) Modifier.shadow(2.dp, RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.08f))
                                            else Modifier
                                        )
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (selected) pillActiveBg else Color.Transparent)
                                        .clickable { setBlockTypeForCurrent(bType) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = Vazirmatn,
                                        fontSize = fontSpec.first,
                                        fontWeight = fontSpec.second,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // ردیف اصلی آیکون‌ها با اسکرول افقی (Aa, Checklist, Table, Paperclip, Bullet, Bold, Italic, Underline, Strike, Highlight, Numbered, Quote, Tag)
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        // دکمه Aa (دایره طلایی هنگام باز بودن — دقیقاً اسکرین‌شات ۱ و ۲!)
                        item {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (showStyleBar) accentYellow else Color.Transparent)
                                    .clickable {
                                        showStyleBar = !showStyleBar
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Aa",
                                    fontFamily = Vazirmatn,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (showStyleBar) (if (isDark) Color.Black else Color.White) else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        item {
                            ToolbarIconBtn(
                                icon = Icons.Rounded.Checklist,
                                active = focusedBlock?.type == RichBlockType.CHECKLIST,
                                accent = accentYellow,
                                isDark = isDark,
                                onClick = { insertOrToggleListBlock(RichBlockType.CHECKLIST) }
                            )
                        }
                        item {
                            ToolbarIconBtn(
                                icon = Icons.Rounded.GridOn,
                                active = false,
                                accent = accentYellow,
                                isDark = isDark,
                                onClick = { insertTableBlock() }
                            )
                        }
                        item {
                            ToolbarIconBtn(
                                icon = Icons.Rounded.AttachFile,
                                active = false,
                                accent = accentYellow,
                                isDark = isDark,
                                onClick = { showAttachSheet = true }
                            )
                        }
                        item {
                            ToolbarIconBtn(
                                icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                                active = focusedBlock?.type == RichBlockType.BULLET,
                                accent = accentYellow,
                                isDark = isDark,
                                onClick = { insertOrToggleListBlock(RichBlockType.BULLET) }
                            )
                        }
                        item {
                            val bActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.BOLD, activeSel)) ||
                                (InlineStyleKind.BOLD in activeTypingStyles)
                            ToolbarIconBtn(Icons.Rounded.FormatBold, bActive, accentYellow, isDark) { toggleInlineStyle(InlineStyleKind.BOLD) }
                        }
                        item {
                            val iActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.ITALIC, activeSel)) ||
                                (InlineStyleKind.ITALIC in activeTypingStyles)
                            ToolbarIconBtn(Icons.Rounded.FormatItalic, iActive, accentYellow, isDark) { toggleInlineStyle(InlineStyleKind.ITALIC) }
                        }
                        item {
                            val uActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.UNDERLINE, activeSel)) ||
                                (InlineStyleKind.UNDERLINE in activeTypingStyles)
                            ToolbarIconBtn(Icons.Rounded.FormatUnderlined, uActive, accentYellow, isDark) { toggleInlineStyle(InlineStyleKind.UNDERLINE) }
                        }
                        item {
                            val sActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.STRIKE, activeSel)) ||
                                (InlineStyleKind.STRIKE in activeTypingStyles)
                            ToolbarIconBtn(Icons.Rounded.FormatStrikethrough, sActive, accentYellow, isDark) { toggleInlineStyle(InlineStyleKind.STRIKE) }
                        }
                        item {
                            val hActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.HIGHLIGHT, activeSel)) ||
                                (InlineStyleKind.HIGHLIGHT in activeTypingStyles)
                            ToolbarIconBtn(Icons.Rounded.Highlight, hActive, accentYellow, isDark) { toggleInlineStyle(InlineStyleKind.HIGHLIGHT) }
                        }
                        item {
                            ToolbarIconBtn(
                                icon = Icons.Rounded.FormatListNumbered,
                                active = focusedBlock?.type == RichBlockType.NUMBERED,
                                accent = accentYellow,
                                isDark = isDark,
                                onClick = { insertOrToggleListBlock(RichBlockType.NUMBERED) }
                            )
                        }
                        item {
                            ToolbarIconBtn(
                                icon = Icons.Rounded.FormatQuote,
                                active = focusedBlock?.type == RichBlockType.QUOTE,
                                accent = accentYellow,
                                isDark = isDark,
                                onClick = { insertOrToggleListBlock(RichBlockType.QUOTE) }
                            )
                        }
                        item {
                            ToolbarIconBtn(
                                icon = Icons.Rounded.Tag,
                                active = false,
                                accent = accentYellow,
                                isDark = isDark,
                                onClick = { insertTagAtCursor() }
                            )
                        }
                    }
                }
            }
        }
    }

    // شیت پیوست (عکس گالری / دوربین / ضبط ویس)
    if (showAttachSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachSheet = false }) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("افزودن پیوست", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 4.dp))
                AttachRow(Icons.Rounded.PhotoLibrary, "انتخاب عکس از گالری", accentYellow) {
                    showAttachSheet = false; onPickGallery()
                }
                AttachRow(Icons.Rounded.CameraAlt, "عکاسی با دوربین", extra.action) {
                    showAttachSheet = false; onCaptureCamera()
                }
                AttachRow(Icons.Rounded.Mic, "ضبط یادداشت صوتی", extra.red) {
                    showAttachSheet = false; onStartVoiceRecord()
                }
            }
        }
    }

    // شیت پوشه‌ها
    if (showFolderSheet) {
        ModalBottomSheet(onDismissRequest = { showFolderSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                Text("انتخاب پوشه", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 10.dp))
                folders.forEach { f ->
                    val sel = folderUuid == f.uuid
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) accentYellow.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable {
                                folderUuid = f.uuid
                                showFolderSheet = false
                                onSave(buildCurrentEntry())
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Folder, contentDescription = null, tint = accentYellow)
                        Text(f.name, style = MaterialTheme.typography.bodyLarge, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }

    // شیت رنگ پس‌زمینه
    if (showColorSheet) {
        ModalBottomSheet(onDismissRequest = { showColorSheet = false }) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("رنگ پس‌زمینه یادداشت", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    (0..5).forEach { idx ->
                        val c = if (idx == 0) extra.editorBg else noteTintColor(idx)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (bgColor == idx) 2.5.dp else 1.dp,
                                    color = if (bgColor == idx) accentYellow else extra.hairline,
                                    shape = CircleShape
                                )
                                .clickable {
                                    bgColor = idx
                                    showColorSheet = false
                                    onSave(buildCurrentEntry())
                                }
                        )
                    }
                }
            }
        }
    }

    // شیت نوع یادداشت (یادداشت / اقدام / بازخورد / معامله)
    if (showTypeSheet) {
        ModalBottomSheet(onDismissRequest = { showTypeSheet = false }) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("نوع ورودی", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EntryType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = {
                                type = t
                                showTypeSheet = false
                                onSave(buildCurrentEntry())
                            },
                            label = { Text(t.label) }
                        )
                    }
                }
            }
        }
    }

    lightboxPath?.let { p -> ImageLightboxDialog(imagePath = p, onDismiss = { lightboxPath = null }) }
}

@Composable
private fun FloatingCircleButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    LiquidGlassSurface(
        shape = CircleShape,
        elevation = 8.dp,
        alphaLight = 0.92f,
        alphaDark = 0.85f,
        modifier = Modifier
            .size(44.dp)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun ToolbarIconBtn(
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (active) accent.copy(alpha = if (isDark) 0.28f else 0.18f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) accent else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun AttachRow(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun RichTableEditorBlock(
    block: RichBlock,
    isDark: Boolean,
    accent: Color,
    onUpdate: (RichBlock) -> Unit,
    onDeleteTable: () -> Unit
) {
    val borderColor = if (isDark) Color(0xFF3A3A3C) else Color(0xFFD1D1D6)
    val headerBg = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF7F7FA)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        block.rows.forEachIndexed { rIdx, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (rIdx == 0) headerBg else Color.Transparent)
            ) {
                row.forEachIndexed { cIdx, cellText ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .border(0.5.dp, borderColor)
                            .padding(horizontal = 8.dp, vertical = 9.dp)
                    ) {
                        BasicTextField(
                            value = cellText,
                            onValueChange = { nv ->
                                val newRows = block.rows.mapIndexed { ri, r ->
                                    if (ri != rIdx) r else r.mapIndexed { ci, c -> if (ci == cIdx) nv else c }
                                }
                                onUpdate(block.copy(rows = newRows))
                            },
                            textStyle = TextStyle(
                                fontFamily = Vazirmatn,
                                fontSize = 14.sp,
                                fontWeight = if (rIdx == 0) FontWeight.Bold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface,
                                textDirection = TextDirection.Content
                            ),
                            cursorBrush = SolidColor(accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        // کنترل‌های ظریف جدول
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBg.copy(alpha = 0.6f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "+ سطر",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.clickable {
                        val cols = block.rows.firstOrNull()?.size ?: 2
                        onUpdate(block.copy(rows = block.rows + listOf(List(cols) { "" })))
                    }.padding(4.dp)
                )
                Text(
                    "+ ستون",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.clickable {
                        onUpdate(block.copy(rows = block.rows.map { it + "" }))
                    }.padding(4.dp)
                )
                if (block.rows.size > 1) {
                    Text(
                        "− سطر",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable {
                            onUpdate(block.copy(rows = block.rows.dropLast(1)))
                        }.padding(4.dp)
                    )
                }
            }
            Icon(
                Icons.Rounded.Close,
                contentDescription = "حذف جدول",
                tint = Color(0xFFFF3B30),
                modifier = Modifier.size(16.dp).clickable(onClick = onDeleteTable)
            )
        }
    }
}
