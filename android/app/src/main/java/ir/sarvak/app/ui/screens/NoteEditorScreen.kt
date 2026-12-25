package ir.sarvak.app.ui.screens

import ir.sarvak.app.ui.components.NotesGlyphs
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.rounded.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatQuote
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
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.CheckedSortMode
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.FolderEntity
import ir.sarvak.app.data.model.MathResultsMode
import ir.sarvak.app.data.model.NoteStartStyle
import ir.sarvak.app.data.model.NoteTextSize
import ir.sarvak.app.ui.components.ImageLightboxDialog
import ir.sarvak.app.ui.components.ImageNotePreview
import ir.sarvak.app.ui.components.IosGlassPopoverMenu
import ir.sarvak.app.ui.components.IosMotion
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.VoiceNoteBubble
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.components.noteTintColor
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.InlineStyleKind
import ir.sarvak.app.util.MathEvaluator
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.RichBlock
import ir.sarvak.app.util.RichBlockType
import ir.sarvak.app.util.RichDocument
import ir.sarvak.app.util.RichDocumentEngine
import ir.sarvak.app.util.VoicePlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    entry: EntryEntity,
    folders: List<FolderEntity>,
    contactPhone: String,
    noteStartStyle: NoteStartStyle = NoteStartStyle.TITLE,
    checkedSortMode: CheckedSortMode = CheckedSortMode.MANUAL,
    mathResultsMode: MathResultsMode = MathResultsMode.SUGGEST,
    textSize: NoteTextSize = NoteTextSize.NORMAL,
    autoSaveEnabled: Boolean = true,
    isRecordingVoice: Boolean,
    recordingSeconds: Int,
    onBack: (updated: EntryEntity) -> Unit,
    onSave: (updated: EntryEntity) -> Unit,
    onNewNote: () -> Unit = {},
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
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)

    val startBlockType = remember(noteStartStyle) {
        when (noteStartStyle) {
            NoteStartStyle.TITLE -> RichBlockType.TITLE
            NoteStartStyle.HEADING -> RichBlockType.HEADING
            NoteStartStyle.SUBHEADING -> RichBlockType.SUBHEADING
            NoteStartStyle.BODY -> RichBlockType.BODY
        }
    }

    val initialDoc = remember(entry.uuid) {
        val isBrandNew = entry.title.isBlank() && entry.content.isBlank() && entry.richJson.isNullOrBlank()
        if (isBrandNew) RichDocument(listOf(RichBlock(type = startBlockType, text = "")))
        else RichDocumentEngine.loadDocument(entry.title, entry.content, entry.richJson)
    }

    var blocks by remember(entry.uuid) { mutableStateOf(initialDoc.blocks) }
    var focusedBlockId by remember(entry.uuid) { mutableStateOf(initialDoc.blocks.firstOrNull()?.id) }
    var selectionMap by remember(entry.uuid) { mutableStateOf<Map<String, TextRange>>(emptyMap()) }
    var activeTypingStyles by remember(entry.uuid) { mutableStateOf<Set<InlineStyleKind>>(emptySet()) }
    var pendingFocusId by remember { mutableStateOf<String?>(null) }
    var pendingFocusCursor by remember { mutableIntStateOf(0) }
    val focusRequesters = remember(entry.uuid) { mutableMapOf<String, FocusRequester>() }

    // Reading Mode <-> Active Editing Mode Morph
    val keyboardInsets = WindowInsets.ime
    val systemBarsBottom = WindowInsets.navigationBars
    val imeVisible = androidx.compose.runtime.remember(keyboardInsets, density) {
        androidx.compose.runtime.derivedStateOf { keyboardInsets.getBottom(density) > 0 }
    }.value
    val isBrandNewEntry = remember(entry.uuid) {
        entry.title.isBlank() && entry.content.isBlank() && entry.mediaUuid == null && entry.richJson.isNullOrBlank()
    }
    var explicitEditing by remember(entry.uuid) { mutableStateOf(isBrandNewEntry) }
    val isEditingMode = explicitEditing || imeVisible || isRecordingVoice

    // تاریخچه Undo / Redo
    val undoStack = remember(entry.uuid) { mutableStateListOf<List<RichBlock>>() }
    val redoStack = remember(entry.uuid) { mutableStateListOf<List<RichBlock>>() }
    var lastTypingPushTime by remember { mutableLongStateOf(0L) }

    var type by remember(entry.uuid) { mutableStateOf(entry.type) }
    var folderUuid by remember(entry.uuid) { mutableStateOf(entry.folderUuid) }
    var isPinned by remember(entry.uuid) { mutableStateOf(entry.isPinned) }
    var bgColor by remember(entry.uuid) { mutableStateOf(entry.bgColor) }
    var amountText by remember(entry.uuid) { mutableStateOf(entry.amount?.toString() ?: "") }

    var showStyleBar by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showFolderSheet by remember { mutableStateOf(false) }
    var showAttachSheet by remember { mutableStateOf(false) }
    var showColorSheet by remember { mutableStateOf(false) }
    var showTypeSheet by remember { mutableStateOf(false) }
    var lightboxPath by remember { mutableStateOf<String?>(null) }
    var saveTick by remember { mutableIntStateOf(0) }

    // Pull-down Timestamp Reveal (با کشیدن ملایم بالای صفحه، تاریخ و ساعت ویرایش آشکار می‌شود)
    val scrollState = rememberScrollState()
    val pullDownPx = remember { Animatable(0f) }
    val maxPullPx = with(density) { 56.dp.toPx() }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && pullDownPx.value > 0f) {
                    val consumed = maxOf(available.y, -pullDownPx.value)
                    scope.launch { pullDownPx.snapTo((pullDownPx.value + consumed).coerceAtLeast(0f)) }
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && scrollState.value == 0) {
                    val next = (pullDownPx.value + available.y * 0.45f).coerceIn(0f, maxPullPx)
                    scope.launch { pullDownPx.snapTo(next) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pullDownPx.value > 0f) {
                    pullDownPx.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 360f))
                }
                return Velocity.Zero
            }
        }
    }

    val voicePlayer = remember { VoicePlayer() }
    var isPlayingVoice by remember { mutableStateOf(false) }
    var playProgress by remember { mutableFloatStateOf(0f) }

    DisposableEffect(Unit) { onDispose { voicePlayer.stop() } }
    LaunchedEffect(isPlayingVoice) {
        while (isPlayingVoice && voicePlayer.isActive()) {
            if (voicePlayer.isPlaying()) {
                val dur = voicePlayer.durationMs().coerceAtLeast(1)
                playProgress = (voicePlayer.currentPositionMs().toFloat() / dur).coerceIn(0f, 1f)
            }
            delay(120)
        }
        if (isPlayingVoice && !voicePlayer.isActive()) {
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

    LaunchedEffect(saveTick, autoSaveEnabled) {
        if (!autoSaveEnabled || saveTick == 0) return@LaunchedEffect
        delay(550)
        onSave(buildCurrentEntry())
    }

    LaunchedEffect(pendingFocusId) {
        val target = pendingFocusId ?: return@LaunchedEffect
        delay(35)
        runCatching { focusRequesters[target]?.requestFocus() }
        focusedBlockId = target
        pendingFocusId = null
    }

    // اگر نوت جدید خالی باز شده، کیبورد و فوکوس به‌آرامی آماده شوند
    LaunchedEffect(entry.uuid) {
        if (isBrandNewEntry) {
            val firstId = initialDoc.blocks.firstOrNull()?.id
            if (firstId != null) {
                delay(240)
                runCatching { focusRequesters[firstId]?.requestFocus() }
            }
        }
    }

    fun focusedBlockIndex(): Int {
        val idx = blocks.indexOfFirst { it.id == focusedBlockId }
        return if (idx >= 0) idx else blocks.lastIndex.coerceAtLeast(0)
    }

    fun setBlockTypeForCurrent(newType: RichBlockType) {
        val idx = focusedBlockIndex()
        val cur = blocks.getOrNull(idx) ?: return
        if (cur.type == newType) return
        pushUndoSnapshot(blocks)
        val updated = blocks.toMutableList()
        updated[idx] = RichDocumentEngine.changeBlockType(cur, newType)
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
        explicitEditing = true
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
        explicitEditing = true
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
            activeTypingStyles = if (kind in activeTypingStyles) activeTypingStyles - kind else activeTypingStyles + kind
        }
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun changeBlockIndent(delta: Int) {
        val idx = focusedBlockIndex()
        val cur = blocks.getOrNull(idx) ?: return
        if (cur.type == RichBlockType.TABLE) return
        val nextIndent = (cur.indent + delta).coerceIn(0, 4)
        if (nextIndent == cur.indent) return
        pushUndoSnapshot(blocks)
        val updated = blocks.toMutableList()
        updated[idx] = cur.copy(indent = nextIndent)
        blocks = updated
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        saveTick++
    }

    fun setBlockHighlightColor(colorIdx: Int) {
        val idx = focusedBlockIndex()
        val cur = blocks.getOrNull(idx) ?: return
        if (cur.type == RichBlockType.TABLE) return
        pushUndoSnapshot(blocks)
        val updated = blocks.toMutableList()
        val sel = selectionMap[cur.id] ?: TextRange(cur.text.length)
        val withColor = cur.copy(highlightColorIndex = colorIdx.coerceIn(0, 5))
        updated[idx] = if (sel.start != sel.end && !RichDocumentEngine.isStyleActiveAt(cur, InlineStyleKind.HIGHLIGHT, sel)) {
            RichDocumentEngine.toggleStyleOnRange(withColor, InlineStyleKind.HIGHLIGHT, sel)
        } else withColor
        blocks = updated
        if (sel.start == sel.end && InlineStyleKind.HIGHLIGHT !in activeTypingStyles) {
            activeTypingStyles = activeTypingStyles + InlineStyleKind.HIGHLIGHT
        }
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        saveTick++
    }

    fun acceptMathResult(idx: Int, resultFormatted: String) {
        val block = blocks.getOrNull(idx) ?: return
        pushUndoSnapshot(blocks)
        val base = block.text.trimEnd()
        val nextText = "$base $resultFormatted"
        val list = blocks.toMutableList()
        list[idx] = RichDocumentEngine.applyTextEdit(block, nextText, emptySet())
        blocks = list
        selectionMap = selectionMap + (block.id to TextRange(nextText.length))
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        saveTick++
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
        selectionMap = selectionMap + (cur.id to TextRange(pos + prefix.length))
        saveTick++
    }

    val canvasBg = if (bgColor == 0) extra.editorBg else noteTintColor(bgColor)
    val accentYellow = extra.note
    val highlightBg = accentYellow.copy(alpha = if (isDark) 0.34f else 0.28f)
    val focusedBlock = blocks.getOrNull(focusedBlockIndex())
    val activeSel = focusedBlock?.let { selectionMap[it.id] ?: TextRange(it.text.length) } ?: TextRange.Zero
    val folderName = folders.firstOrNull { it.uuid == folderUuid }?.name
    val scale = textSize.scale

    BackHandler {
        if (showMenu) {
            showMenu = false
        } else {
            val cur = buildCurrentEntry()
            onSave(cur)
            onBack(cur)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
    ) {
        // فضای نوشتاری خالص + تاریخ/ساعت مرکزی مشابه دقیق مرجع Apple Notes / NoteKit
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(top = 64.dp, bottom = 152.dp, start = 22.dp, end = 22.dp)
                .imePadding()
        ) {
            // Pull-down extra breathing room
            val revealHeightDp = with(density) { (pullDownPx.value * 0.6f).toDp() }
            if (revealHeightDp > 1.dp) {
                Spacer(Modifier.height(revealHeightDp))
            }

            // تاریخ و ساعت ویرایش همواره به‌شکل ظریف، وسط‌چین و کم‌رنگ بالای عنوان (دقیقاً مشابه NoteKit / Apple Notes)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = PersianDate.formatDateTime(entry.updatedAt),
                    fontFamily = Vazirmatn,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = extra.mutedText,
                    style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
                )
            }

            // نمایش مبلغ معامله فقط اگر نوع یادداشت «معامله» باشد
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
                            Icon(NotesGlyphs.Lock, contentDescription = null, tint = accentYellow, modifier = Modifier.size(13.dp))
                            Text("قفل‌شده", style = MaterialTheme.typography.labelSmall, color = accentYellow)
                        }
                    }
                }
            }

            // پیوست تصویر / ویس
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

            // رندر بلاک‌های واقعی WYSIWYG با تشخیص مستقل جهت (BiDi RTL/LTR) برای هر پاراگراف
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

                    // تشخیص دقیق جهت هر پاراگراف (فارسی -> RTL راست‌چین، انگلیسی -> LTR چپ‌چین)
                    val isRtl = RichDocumentEngine.detectParagraphIsRtl(block.text, defaultRtl = true)
                    val paragraphDir = if (isRtl) TextDirection.Rtl else TextDirection.Ltr
                    val paragraphAlign = if (isRtl) TextAlign.Right else TextAlign.Left

                    val editorPlatformStyle = PlatformTextStyle(includeFontPadding = false)
                    val editorLineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.None
                    )

                    val baseStyle = when (block.type) {
                        RichBlockType.TITLE -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Bold,
                            fontSize = (28f * scale).sp,
                            lineHeight = (36f * scale).sp,
                            letterSpacing = 0.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDirection = paragraphDir,
                            textAlign = paragraphAlign,
                            platformStyle = editorPlatformStyle,
                            lineHeightStyle = editorLineHeightStyle
                        )
                        RichBlockType.HEADING -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Bold,
                            fontSize = (22f * scale).sp,
                            lineHeight = (30f * scale).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDirection = paragraphDir,
                            textAlign = paragraphAlign,
                            platformStyle = editorPlatformStyle,
                            lineHeightStyle = editorLineHeightStyle
                        )
                        RichBlockType.SUBHEADING -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (18f * scale).sp,
                            lineHeight = (28f * scale).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDirection = paragraphDir,
                            textAlign = paragraphAlign,
                            platformStyle = editorPlatformStyle,
                            lineHeightStyle = editorLineHeightStyle
                        )
                        RichBlockType.QUOTE -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontStyle = FontStyle.Italic,
                            fontSize = (17f * scale).sp,
                            lineHeight = (26f * scale).sp,
                            color = extra.mutedText,
                            textDirection = paragraphDir,
                            textAlign = paragraphAlign,
                            platformStyle = editorPlatformStyle,
                            lineHeightStyle = editorLineHeightStyle
                        )
                        else -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Normal,
                            fontSize = (17f * scale).sp,
                            lineHeight = (26f * scale).sp,
                            color = if (block.type == RichBlockType.CHECKLIST && block.checked) extra.mutedText else extra.bodyText,
                            textDecoration = if (block.type == RichBlockType.CHECKLIST && block.checked) TextDecoration.LineThrough else TextDecoration.None,
                            textDirection = paragraphDir,
                            textAlign = paragraphAlign,
                            platformStyle = editorPlatformStyle,
                            lineHeightStyle = editorLineHeightStyle
                        )
                    }

                    val blockHlColor = HighlightPalette.getOrElse(block.highlightColorIndex) { accentYellow }
                    val blockHighlightBg = blockHlColor.copy(alpha = if (isDark) 0.34f else 0.28f)
                    val visualTransformation = remember(block.id, block.text, block.spans, block.highlightColorIndex, accentYellow, blockHighlightBg) {
                        VisualTransformation {
                            TransformedText(
                                text = RichDocumentEngine.buildStyledAnnotatedString(block, accentYellow, blockHighlightBg),
                                offsetMapping = OffsetMapping.Identity
                            )
                        }
                    }

                    val mathSuggestion = remember(block.text, mathResultsMode, focusedBlockId, block.id) {
                        if (mathResultsMode == MathResultsMode.SUGGEST && focusedBlockId == block.id) {
                            MathEvaluator.detectTrailingMath(block.text)
                        } else null
                    }

                    val placeholderText = when {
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
                        RichBlockType.TITLE -> if (idx == 0) 2.dp else 16.dp
                        RichBlockType.HEADING -> 14.dp
                        RichBlockType.SUBHEADING -> 10.dp
                        else -> 4.dp
                    }
                    val bottomPad = when (block.type) {
                        RichBlockType.TITLE -> 8.dp
                        RichBlockType.HEADING -> 6.dp
                        RichBlockType.SUBHEADING -> 4.dp
                        else -> 4.dp
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.indent.coerceIn(0, 4) * 20).dp, top = topPad, bottom = bottomPad)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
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
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                pushUndoSnapshot(blocks)
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                val list = blocks.toMutableList()
                                                list[idx] = block.copy(checked = !block.checked)
                                                blocks = if (checkedSortMode == CheckedSortMode.AUTO) {
                                                    RichDocumentEngine.sortChecklistSection(list, idx)
                                                } else list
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
                                        style = baseStyle.copy(color = extra.mutedText.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                BasicTextField(
                                    value = tfv,
                                    onValueChange = { newVal ->
                                        val newText = newVal.text
                                        if (newText.contains('\n')) {
                                            val nlIdx = newText.indexOf('\n')
                                            val beforeNew = newText.replace("\n", "")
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
                                                val pastedLines = newText.split("\n")
                                                val updated = blocks.toMutableList()
                                                updated[idx] = RichDocumentEngine.applyTextEdit(block, pastedLines.first(), emptySet())
                                                val extraBlocks = pastedLines.drop(1).map { RichBlock(type = RichBlockType.BODY, text = it) }
                                                updated.addAll(idx + 1, extraBlocks)
                                                blocks = updated
                                                val last = extraBlocks.last()
                                                pendingFocusId = last.id
                                                pendingFocusCursor = last.text.length
                                            }
                                            saveTick++
                                        } else {
                                            var processedText = newText
                                            var finalCursor = newVal.selection
                                            // حالت INSERT برای Math Notes: به‌محض تایپ "=" نتیجه را درج کن
                                            if (mathResultsMode == MathResultsMode.INSERT &&
                                                newText.length == block.text.length + 1 &&
                                                newText.endsWith("=")
                                            ) {
                                                val m = MathEvaluator.detectTrailingMath(newText)
                                                if (m != null) {
                                                    processedText = "$newText ${m.resultFormatted}"
                                                    finalCursor = TextRange(processedText.length)
                                                }
                                            }
                                            if (processedText != block.text) {
                                                pushUndoSnapshot(blocks, coalesce = true)
                                                val updatedCur = RichDocumentEngine.applyTextEdit(block, processedText, activeTypingStyles)
                                                val list = blocks.toMutableList()
                                                list[idx] = updatedCur
                                                blocks = list
                                                saveTick++
                                            }
                                            selectionMap = selectionMap + (block.id to finalCursor)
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
                                                explicitEditing = true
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
                                            } else false
                                        }
                                )
                            }
                        }

                        // پیشنهاد زنده نتیجه ریاضی (Apple Math Notes Suggest Mode)
                        if (mathSuggestion != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = if (isRtl) Arrangement.Start else Arrangement.End
                            ) {
                                Surface(
                                    color = accentYellow.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(99.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { acceptMathResult(idx, mathSuggestion.resultFormatted) }
                                ) {
                                    Text(
                                        text = "درج نتیجه: ${mathSuggestion.resultFormatted}",
                                        fontFamily = Vazirmatn,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentYellow,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                    }
                }
            }

            // فضای لمسی خالی پایین یادداشت برای ورود فوری به حالت ویرایش
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        explicitEditing = true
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

        // نوار بالای شناور — قفل‌شده روی چیدمان دقیق LTR مطابق مرجع 8t5jxl (بدون جابه‌جایی راست‌به‌چپ)
        val monoInk = MaterialTheme.colorScheme.onSurface
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Undo فقط وقتی تاریخچه ویرایش وجود دارد با انیمیشن فنری ظاهر می‌شود
                    AnimatedVisibility(
                        visible = isEditingMode && undoStack.isNotEmpty(),
                        enter = scaleIn(IosMotion.ContextBounceSpring, initialScale = 0.84f) + fadeIn(tween(150)),
                        exit = scaleOut(tween(120), targetScale = 0.88f) + fadeOut(tween(110))
                    ) {
                        EditorGlassCircle(onClick = { performUndo() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "واگرد",
                                tint = monoInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // کپسول [اشتراک‌گذاری | ...]
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(999.dp),
                        elevation = 8.dp,
                        alphaLight = 0.94f,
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
                                    .iosPressClickable {
                                        val txt = RichDocumentEngine.toShareableText(RichDocument(blocks))
                                        if (txt.isNotBlank()) PhoneUtils.shareText(context, txt)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = NotesGlyphs.Share,
                                    contentDescription = "اشتراک‌گذاری",
                                    tint = monoInk,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .iosPressClickable { showMenu = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = NotesGlyphs.More,
                                    contentDescription = "بیشتر",
                                    tint = monoInk,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    // دکمه طلایی دایره‌ای ✓ (44dp دقیقاً مشابه مرجع)
                    AnimatedVisibility(
                        visible = isEditingMode,
                        enter = scaleIn(IosMotion.ContextBounceSpring, initialScale = 0.84f) + fadeIn(tween(150)),
                        exit = scaleOut(tween(130), targetScale = 0.88f) + fadeOut(tween(110))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(8.dp, CircleShape, spotColor = accentYellow.copy(alpha = 0.42f), ambientColor = accentYellow.copy(alpha = 0.20f))
                                .clip(CircleShape)
                                .background(accentYellow)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSave(buildCurrentEntry())
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                    showStyleBar = false
                                    explicitEditing = false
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
                EditorGlassCircle(onClick = {
                    val cur = buildCurrentEntry()
                    onSave(cur)
                    onBack(cur)
                }) {
                    Icon(
                        imageVector = NotesGlyphs.Right,
                        contentDescription = "بازگشت",
                        tint = monoInk,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
        }

        // منوی Popover شیشه‌ای مورف‌شده از گوشه دکمه ... (تک‌رنگ آرام مطابق روح اپل)
        IosGlassPopoverMenu(
            expanded = showMenu,
            transformOrigin = TransformOrigin(0.15f, 0f),
            onDismiss = { showMenu = false },
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = 60.dp, start = 16.dp)
                .width(236.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                if (redoStack.isNotEmpty()) {
                    PopoverMenuRow("ازنو (Redo)", Icons.AutoMirrored.Rounded.Redo, tint = monoInk) { showMenu = false; performRedo() }
                }
                PopoverMenuRow(
                    if (isPinned) "برداشتن سنجاق" else "سنجاق یادداشت",
                    Icons.Outlined.PushPin,
                    tint = monoInk
                ) {
                    showMenu = false; isPinned = !isPinned; onSave(buildCurrentEntry())
                }
                PopoverMenuRow(
                    if (entry.isLocked) "باز کردن قفل" else "قفل یادداشت",
                    if (entry.isLocked) Icons.Outlined.LockOpen else NotesGlyphs.Lock,
                    tint = monoInk
                ) {
                    showMenu = false
                    val cur = buildCurrentEntry()
                    onSave(cur)
                    onRequestToggleLock(cur, !entry.isLocked)
                }
                PopoverMenuRow(
                    if (folderName != null) "پوشه: $folderName" else "انتقال به پوشه",
                    NotesGlyphs.Folder,
                    tint = monoInk
                ) { showMenu = false; showFolderSheet = true }
                PopoverMenuRow("رنگ پس‌زمینه", Icons.Outlined.Highlight, tint = monoInk) { showMenu = false; showColorSheet = true }
                PopoverMenuRow("نوع ورودی: ${type.label}", Icons.Outlined.Tag, tint = monoInk) { showMenu = false; showTypeSheet = true }
                PopoverMenuRow("ارسال با پیامک", Icons.Outlined.Sms, tint = monoInk) {
                    showMenu = false
                    val cur = buildCurrentEntry()
                    onSave(cur)
                    onSendSms(cur)
                }
                PopoverMenuRow("کپی متن", Icons.Outlined.ContentCopy, tint = monoInk) {
                    showMenu = false
                    PhoneUtils.copyToClipboard(context, RichDocumentEngine.toShareableText(RichDocument(blocks)))
                }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                PopoverMenuRow("حذف یادداشت", NotesGlyphs.Trash, tint = extra.red, textColor = extra.red) {
                    showMenu = false; onDelete(entry)
                }
            }
        }

        // نوار پایین: Morph بین Reading Mode ([Checklist | Attach] + [Compose]) و Edit Mode (نوار ابزار کامل + Aa Sliding Pill)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .offset {
                    // Tighten the gap using the same frame as the IME inset.
                    val rise = keyboardInsets.getBottom(this) - systemBarsBottom.getBottom(this)
                    val progress = (rise / 160.dp.toPx()).coerceIn(0f, 1f)
                    androidx.compose.ui.unit.IntOffset(0, (6.dp.toPx() * progress).toInt())
                }
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            AnimatedContent(
                targetState = isEditingMode,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.92f, stiffness = 520f), initialScale = 0.97f, transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f))) togetherWith
                        (fadeOut(tween(130)) + scaleOut(tween(120), targetScale = 0.98f, transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f)))
                },
                label = "editorBottomDockMorph"
            ) { editing ->
                if (!editing) {
                    // Reading Mode Dock (دقیقاً وسط‌چین و برجسته مطابق iOS 26)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LiquidGlassSurface(
                            shape = RoundedCornerShape(999.dp),
                            elevation = 10.dp,
                            alphaLight = 0.94f,
                            modifier = Modifier.height(50.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .iosPressClickable { insertOrToggleListBlock(RichBlockType.CHECKLIST) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(NotesGlyphs.CheckList, contentDescription = "چک‌لیست", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .iosPressClickable { showAttachSheet = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(NotesGlyphs.Clip, contentDescription = "پیوست", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(21.dp))
                                }
                            }
                        }

                        LiquidGlassSurface(
                            shape = CircleShape,
                            elevation = 10.dp,
                            alphaLight = 0.94f,
                            modifier = Modifier
                                .size(50.dp)
                                .iosPressScale(pressedScale = 0.92f) {
                                    onSave(buildCurrentEntry())
                                    onNewNote()
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(NotesGlyphs.Compose, contentDescription = "یادداشت جدید", tint = accentYellow, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                } else {
                    // Active Editing Mode: کارت شیشه‌ای یکپارچه قفل‌شده روی LTR (مطابق دقیق مرجع 8t5jxl)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        LiquidGlassSurface(
                            shape = RoundedCornerShape(if (showStyleBar && !isRecordingVoice) 28.dp else 999.dp),
                            elevation = 12.dp,
                            alphaLight = 0.94f,
                            alphaDark = 0.88f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(spring(dampingRatio = 0.82f, stiffness = 400f))
                        ) {
                            if (isRecordingVoice) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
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
                                }
                            } else if (showStyleBar) {
                                val bActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.BOLD, activeSel)) || (InlineStyleKind.BOLD in activeTypingStyles)
                                val iActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.ITALIC, activeSel)) || (InlineStyleKind.ITALIC in activeTypingStyles)
                                val uActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.UNDERLINE, activeSel)) || (InlineStyleKind.UNDERLINE in activeTypingStyles)
                                val sActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.STRIKE, activeSel)) || (InlineStyleKind.STRIKE in activeTypingStyles)
                                val hActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.HIGHLIGHT, activeSel)) || (InlineStyleKind.HIGHLIGHT in activeTypingStyles)
                                IosFormatSheetPanel(
                                    activeType = focusedBlock?.type ?: RichBlockType.BODY,
                                    boldActive = bActive,
                                    italicActive = iActive,
                                    underlineActive = uActive,
                                    strikeActive = sActive,
                                    highlightActive = hActive,
                                    highlightColorIndex = focusedBlock?.highlightColorIndex ?: 0,
                                    accent = accentYellow,
                                    isDark = isDark,
                                    onSelectBlockType = { setBlockTypeForCurrent(it) },
                                    onToggleInline = { toggleInlineStyle(it) },
                                    onSelectHighlightColor = { setBlockHighlightColor(it) },
                                    onToggleList = { insertOrToggleListBlock(it) },
                                    onIndentChange = { changeBlockIndent(it) },
                                    onClose = { showStyleBar = false }
                                )
                            } else {
                                // نوار ابزار تک‌ردیفه جمع‌وجور (دقیقاً ترتیب و اندازه آیکون‌های مرجع 8t5jxl)
                                LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                ) {
                                    item {
                                        ToolbarTextGlyphBtn(
                                            text = "Aa",
                                            active = false,
                                            accent = accentYellow,
                                            isDark = isDark,
                                            fontSizeSp = 16.5f,
                                            fontWeight = FontWeight.Medium,
                                            onClick = {
                                                showStyleBar = true
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        )
                                    }
                                    item { ToolbarIconBtn(NotesGlyphs.CheckList, focusedBlock?.type == RichBlockType.CHECKLIST, accentYellow, isDark) { insertOrToggleListBlock(RichBlockType.CHECKLIST) } }
                                    item { ToolbarIconBtn(Icons.Outlined.TableChart, false, accentYellow, isDark) { insertTableBlock() } }
                                    item { ToolbarIconBtn(NotesGlyphs.Clip, showAttachSheet, accentYellow, isDark) { showAttachSheet = true } }
                                    item { ToolbarIconBtn(Icons.AutoMirrored.Rounded.FormatListBulleted, focusedBlock?.type == RichBlockType.BULLET, accentYellow, isDark) { insertOrToggleListBlock(RichBlockType.BULLET) } }
                                    item {
                                        val bActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.BOLD, activeSel)) || (InlineStyleKind.BOLD in activeTypingStyles)
                                        ToolbarTextGlyphBtn("B", bActive, accentYellow, isDark, fontSizeSp = 19f, fontWeight = FontWeight.Bold) {
                                            toggleInlineStyle(InlineStyleKind.BOLD)
                                        }
                                    }
                                    item {
                                        val iActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.ITALIC, activeSel)) || (InlineStyleKind.ITALIC in activeTypingStyles)
                                        ToolbarTextGlyphBtn("I", iActive, accentYellow, isDark, fontSizeSp = 19f, fontWeight = FontWeight.Medium, italic = true) {
                                            toggleInlineStyle(InlineStyleKind.ITALIC)
                                        }
                                    }
                                    item {
                                        val uActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.UNDERLINE, activeSel)) || (InlineStyleKind.UNDERLINE in activeTypingStyles)
                                        ToolbarTextGlyphBtn("U", uActive, accentYellow, isDark, fontSizeSp = 18.5f, fontWeight = FontWeight.Medium, underline = true) {
                                            toggleInlineStyle(InlineStyleKind.UNDERLINE)
                                        }
                                    }
                                    item {
                                        val sActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.STRIKE, activeSel)) || (InlineStyleKind.STRIKE in activeTypingStyles)
                                        ToolbarTextGlyphBtn("S", sActive, accentYellow, isDark, fontSizeSp = 18.5f, fontWeight = FontWeight.Medium, strikethrough = true) {
                                            toggleInlineStyle(InlineStyleKind.STRIKE)
                                        }
                                    }
                                    item {
                                        val hActive = (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, InlineStyleKind.HIGHLIGHT, activeSel)) || (InlineStyleKind.HIGHLIGHT in activeTypingStyles)
                                        ToolbarIconBtn(Icons.Outlined.Highlight, hActive, accentYellow, isDark) { toggleInlineStyle(InlineStyleKind.HIGHLIGHT) }
                                    }
                                    item { ToolbarIconBtn(Icons.Rounded.FormatListNumbered, focusedBlock?.type == RichBlockType.NUMBERED, accentYellow, isDark) { insertOrToggleListBlock(RichBlockType.NUMBERED) } }
                                    item { ToolbarIconBtn(Icons.Rounded.FormatQuote, focusedBlock?.type == RichBlockType.QUOTE, accentYellow, isDark) { insertOrToggleListBlock(RichBlockType.QUOTE) } }
                                    item { ToolbarIconBtn(Icons.Outlined.Tag, false, accentYellow, isDark) { insertTagAtCursor() } }
                                }
                            }
                        }
                    }
                }
            }
        }

        // منوی پیوست شیشه‌ای شناور دقیقاً بالای نوار ابزار (مطابق دقیق تصویر دوم lfwq8o — تک‌رنگ، سایه نرم، گوشه ۲۶dp)
        IosGlassPopoverMenu(
            expanded = showAttachSheet,
            transformOrigin = TransformOrigin(0.42f, 1f),
            onDismiss = { showAttachSheet = false },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = if (isEditingMode) (if (showStyleBar) 236.dp else 76.dp) else 72.dp)
                .width(250.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                GlassAttachMenuRow(Icons.Outlined.PhotoCamera, "گرفتن عکس با دوربین") {
                    showAttachSheet = false; onCaptureCamera()
                }
                GlassAttachMenuRow(Icons.Outlined.PhotoLibrary, "انتخاب عکس از گالری") {
                    showAttachSheet = false; onPickGallery()
                }
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = extra.hairline,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
                GlassAttachMenuRow(Icons.Outlined.Mic, "ضبط یادداشت صوتی") {
                    showAttachSheet = false; onStartVoiceRecord()
                }
            }
        }
    }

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
                            .iosPressClickable(baseColor = if (sel) accentYellow.copy(alpha = 0.14f) else Color.Transparent) {
                                folderUuid = f.uuid
                                showFolderSheet = false
                                onSave(buildCurrentEntry())
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(NotesGlyphs.Folder, contentDescription = null, tint = accentYellow)
                        Text(f.name, style = MaterialTheme.typography.bodyLarge, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }

    if (showColorSheet) {
        ModalBottomSheet(onDismissRequest = { showColorSheet = false }) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("رنگ پس‌زمینه یادداشت", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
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
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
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
                            onClick = { type = t; showTypeSheet = false; onSave(buildCurrentEntry()) },
                            label = { Text(t.label) }
                        )
                    }
                }
            }
        }
    }

    lightboxPath?.let { p -> ImageLightboxDialog(imagePath = p, onDismiss = { lightboxPath = null }) }
}

/**
 * کپسول انتخاب سبک متن (عنوان / تیتر / زیرتیتر / متن) با اندیکاتور لغزنده واقعی (Spring Layout Slide)
 */
private val HighlightPalette = listOf(
    Color(0xFFE4AF0A), // Apple Gold Yellow
    Color(0xFFC742EC), // Apple Notes Purple/Magenta
    Color(0xFFFF375F), // Pink
    Color(0xFF0A84FF), // Blue
    Color(0xFF30D158), // Green
    Color(0xFFFF9F0A)  // Orange
)

/**
 * پنل Format شبیه دقیق iOS 26 Apple Notes (مطابق مرجع vengj2.png):
 * - هدر قالب‌بندی + دکمه ضربدر دایره‌ای
 * - ردیف سبک متن: عنوان | تیتر | زیرتیتر | متن (فعال: کپسول زرد اپل با متن سفید)
 * - ردیف استایل‌ها: [ B | I | U | S ] + [ هایلایتر | نقطه رنگ ● ] + انتخابگر ۶ رنگ
 * - ردیف فهرست و تورفتگی: [ نقطه‌ای | چک‌لیست | شماره‌دار ] + [ کاهش/افزایش تورفتگی ] + [ نقل‌قول ]
 */
@Composable
private fun IosFormatSheetPanel(
    activeType: RichBlockType,
    boldActive: Boolean,
    italicActive: Boolean,
    underlineActive: Boolean,
    strikeActive: Boolean,
    highlightActive: Boolean,
    highlightColorIndex: Int,
    accent: Color,
    isDark: Boolean,
    onSelectBlockType: (RichBlockType) -> Unit,
    onToggleInline: (InlineStyleKind) -> Unit,
    onSelectHighlightColor: (Int) -> Unit,
    onToggleList: (RichBlockType) -> Unit,
    onIndentChange: (Int) -> Unit,
    onClose: () -> Unit
) {
    val capsuleBg = if (isDark) Color(0xFF3A3A3C) else Color(0xFFEFEFF4)
    val ink = if (isDark) Color.White else Color(0xFF1C1C1E)
    var showColorRow by remember { mutableStateOf(false) }
    val activeDotColor = HighlightPalette.getOrElse(highlightColorIndex) { accent }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // هدر: عنوان Format و دکمه × دایره‌ای
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "قالب‌بندی",
                fontFamily = Vazirmatn,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = ink,
                modifier = Modifier.padding(start = 4.dp)
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(capsuleBg)
                    .iosPressScale(pressedScale = 0.90f, onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = ink, modifier = Modifier.size(18.dp))
            }
        }

        // ردیف ۱: Title | Heading | Subheading | Body (قابل اسکرول، فعال = کپسول زرد با متن سفید)
        val styles = remember {
            listOf(
                RichBlockType.TITLE to "عنوان",
                RichBlockType.HEADING to "تیتر",
                RichBlockType.SUBHEADING to "زیرتیتر",
                RichBlockType.BODY to "متن"
            )
        }
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(styles.size) { idx ->
                val (type, label) = styles[idx]
                val selected = activeType == type
                val fontSp = when (type) {
                    RichBlockType.TITLE -> 17.5f
                    RichBlockType.HEADING -> 16f
                    RichBlockType.SUBHEADING -> 14.5f
                    else -> 14f
                }
                val fw = when (type) {
                    RichBlockType.TITLE, RichBlockType.HEADING -> FontWeight.Bold
                    RichBlockType.SUBHEADING -> FontWeight.SemiBold
                    else -> FontWeight.Medium
                }
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) accent else Color.Transparent)
                        .iosPressScale(pressedScale = 0.94f) { onSelectBlockType(type) }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontFamily = Vazirmatn,
                        fontSize = fontSp.sp,
                        fontWeight = fw,
                        color = if (selected) Color.White else ink
                    )
                }
            }
        }

        // ردیف ۲: [ B | I | U | S ] + [ Highlighter | Color Dot ● ]
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // گروه اول: B | I | U | S
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(capsuleBg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FormatGlyphCell("B", boldActive, accent, ink, FontWeight.Bold, Modifier.weight(1f)) {
                    onToggleInline(InlineStyleKind.BOLD)
                }
                FormatGlyphCell("I", italicActive, accent, ink, FontWeight.Medium, Modifier.weight(1f), italic = true) {
                    onToggleInline(InlineStyleKind.ITALIC)
                }
                FormatGlyphCell("U", underlineActive, accent, ink, FontWeight.Medium, Modifier.weight(1f), underline = true) {
                    onToggleInline(InlineStyleKind.UNDERLINE)
                }
                FormatGlyphCell("S", strikeActive, accent, ink, FontWeight.Medium, Modifier.weight(1f), strike = true) {
                    onToggleInline(InlineStyleKind.STRIKE)
                }
            }

            // گروه دوم: هایلایتر + دایره رنگ ●
            Row(
                modifier = Modifier
                    .width(104.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(capsuleBg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (highlightActive) accent else Color.Transparent)
                        .iosPressScale(pressedScale = 0.92f) { onToggleInline(InlineStyleKind.HIGHLIGHT) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Highlight,
                        contentDescription = "هایلایت",
                        tint = if (highlightActive) Color.White else ink,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .iosPressScale(pressedScale = 0.90f) { showColorRow = !showColorRow },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(activeDotColor)
                    )
                }
            }
        }

        // پالت ۶ رنگ هایلایتر (بازشونده با لمس دایره رنگ)
        androidx.compose.animation.AnimatedVisibility(
            visible = showColorRow,
            enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 400f)) + fadeIn(tween(130)),
            exit = shrinkVertically(tween(110)) + fadeOut(tween(90))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(capsuleBg)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                HighlightPalette.forEachIndexed { idx, col ->
                    val chosen = idx == highlightColorIndex
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(col)
                            .then(
                                if (chosen) Modifier.border(2.dp, ink, CircleShape) else Modifier
                            )
                            .iosPressScale(pressedScale = 0.88f) {
                                onSelectHighlightColor(idx)
                                showColorRow = false
                            }
                    )
                }
            }
        }

        // ردیف ۳: [ Bulleted | Checklist | Numbered ] + [ Outdent | Indent ] + [ Quote ]
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1.45f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(capsuleBg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FormatIconCell(Icons.AutoMirrored.Rounded.FormatListBulleted, activeType == RichBlockType.BULLET, accent, ink, "لیست نقطه‌ای", Modifier.weight(1f)) {
                    onToggleList(RichBlockType.BULLET)
                }
                FormatIconCell(NotesGlyphs.CheckList, activeType == RichBlockType.CHECKLIST, accent, ink, "چک‌لیست", Modifier.weight(1f)) {
                    onToggleList(RichBlockType.CHECKLIST)
                }
                FormatIconCell(Icons.Rounded.FormatListNumbered, activeType == RichBlockType.NUMBERED, accent, ink, "لیست شماره‌دار", Modifier.weight(1f)) {
                    onToggleList(RichBlockType.NUMBERED)
                }
            }

            Row(
                modifier = Modifier
                    .weight(0.95f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(capsuleBg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FormatIconCell(Icons.AutoMirrored.Rounded.FormatIndentDecrease, false, accent, ink, "کاهش تورفتگی", Modifier.weight(1f)) {
                    onIndentChange(-1)
                }
                FormatIconCell(Icons.AutoMirrored.Rounded.FormatIndentIncrease, false, accent, ink, "افزایش تورفتگی", Modifier.weight(1f)) {
                    onIndentChange(1)
                }
            }

            Box(
                modifier = Modifier
                    .size(width = 50.dp, height = 44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (activeType == RichBlockType.QUOTE) accent else capsuleBg)
                    .iosPressScale(pressedScale = 0.92f) { onToggleList(RichBlockType.QUOTE) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FormatQuote,
                    contentDescription = "نقل‌قول",
                    tint = if (activeType == RichBlockType.QUOTE) Color.White else ink,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FormatGlyphCell(
    text: String,
    active: Boolean,
    accent: Color,
    ink: Color,
    weight: FontWeight,
    modifier: Modifier = Modifier,
    italic: Boolean = false,
    underline: Boolean = false,
    strike: Boolean = false,
    onClick: () -> Unit
) {
    val dec = when {
        underline -> TextDecoration.Underline
        strike -> TextDecoration.LineThrough
        else -> TextDecoration.None
    }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) accent else Color.Transparent)
            .iosPressScale(pressedScale = 0.92f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = weight,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            textDecoration = dec,
            color = if (active) Color.White else ink
        )
    }
}

@Composable
private fun FormatIconCell(
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    ink: Color,
    contentDescription: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(999.dp))
            .background(if (active) accent else Color.Transparent)
            .iosPressScale(pressedScale = 0.92f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) Color.White else ink,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SlidingStyleSegmentedBar(
    activeType: RichBlockType,
    isDark: Boolean,
    onSelect: (RichBlockType) -> Unit
) {
    val styles = remember {
        listOf(
            Triple(RichBlockType.TITLE, "عنوان", 14.5.sp to FontWeight.Bold),
            Triple(RichBlockType.HEADING, "تیتر", 13.5.sp to FontWeight.Bold),
            Triple(RichBlockType.SUBHEADING, "زیرتیتر", 12.5.sp to FontWeight.SemiBold),
            Triple(RichBlockType.BODY, "متن", 12.5.sp to FontWeight.Normal)
        )
    }
    val selectedIndex = styles.indexOfFirst { it.first == activeType }.takeIf { it >= 0 } ?: 3
    val trackColor = if (isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)
    val pillColor = if (isDark) Color(0xFF48484A) else Color.White

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .padding(3.dp)
    ) {
        val segmentWidth = maxWidth / styles.size
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f),
            label = "aaPillSlide"
        )

        // کپسول لغزنده متحرک
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .height(36.dp)
                .shadow(2.dp, RoundedCornerShape(999.dp), spotColor = Color.Black.copy(alpha = 0.08f))
                .clip(RoundedCornerShape(999.dp))
                .background(pillColor)
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            styles.forEach { (bType, label, fontSpec) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(bType) },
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
}

@Composable
private fun EditorGlassCircle(onClick: () -> Unit, content: @Composable () -> Unit) {
    LiquidGlassSurface(
        shape = CircleShape,
        elevation = 6.dp,
        modifier = Modifier
            .size(44.dp)
            .iosPressClickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun PopoverMenuRow(
    label: String,
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = Vazirmatn, fontSize = 15.sp, color = textColor)
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

/**
 * دکمه متنی تایپوگرافی دقیق (Aa / B / I / U / S) با دایره طلایی توپر (#E5AF0A) در حالت فعال
 * دقیقاً مشابه مرجع NoteKit / Apple Notes iOS 26
 */
@Composable
private fun ToolbarTextGlyphBtn(
    text: String,
    active: Boolean,
    accent: Color,
    isDark: Boolean,
    fontSizeSp: Float = 18f,
    fontWeight: FontWeight = FontWeight.Medium,
    italic: Boolean = false,
    underline: Boolean = false,
    strikethrough: Boolean = false,
    onClick: () -> Unit
) {
    val bgAlpha by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(150),
        label = "tbGlyphActive"
    )
    val decoration = when {
        underline && strikethrough -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
        underline -> TextDecoration.Underline
        strikethrough -> TextDecoration.LineThrough
        else -> TextDecoration.None
    }
    Box(
        modifier = Modifier
            .size(40.dp)
            .iosPressScale(pressedScale = 0.90f, onClick = onClick)
            .clip(CircleShape)
            .background(accent.copy(alpha = bgAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = Vazirmatn,
            fontSize = fontSizeSp.sp,
            fontWeight = fontWeight,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            textDecoration = decoration,
            color = if (active) (if (isDark) Color.Black else Color.White) else MaterialTheme.colorScheme.onSurface,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))
        )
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
    val bgAlpha by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(150),
        label = "tbActive"
    )
    Box(
        modifier = Modifier
            .size(40.dp)
            .iosPressScale(pressedScale = 0.90f, onClick = onClick)
            .clip(CircleShape)
            .background(accent.copy(alpha = bgAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) (if (isDark) Color.Black else Color.White) else MaterialTheme.colorScheme.onSurface,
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
            .iosPressClickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

/**
 * ردیف منوی پیوست شیشه‌ای تک‌رنگ مطابق دقیق تصویر مرجع lfwq8o
 */
@Composable
private fun GlassAttachMenuRow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            fontFamily = Vazirmatn,
            fontSize = 17.sp, lineHeight = 24.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface
        )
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
            Row(modifier = Modifier.fillMaxWidth().background(if (rIdx == 0) headerBg else Color.Transparent)) {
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
                    modifier = Modifier.iosPressClickable {
                        val cols = block.rows.firstOrNull()?.size ?: 2
                        onUpdate(block.copy(rows = block.rows + listOf(List(cols) { "" })))
                    }.padding(4.dp)
                )
                Text(
                    "+ ستون",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    modifier = Modifier.iosPressClickable {
                        onUpdate(block.copy(rows = block.rows.map { it + "" }))
                    }.padding(4.dp)
                )
                if (block.rows.size > 1) {
                    Text(
                        "− سطر",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.iosPressClickable {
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
