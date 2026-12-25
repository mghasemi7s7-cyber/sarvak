package ir.sarvak.app.ui.screens

import ir.sarvak.app.ui.components.NotesGlyphs
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Highlight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Mic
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import ir.sarvak.app.ui.components.onAccent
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
    var showHighlightColors by remember { mutableStateOf(false) }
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
        // فضای نوشتن کامل راست‌به‌چپ است
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(top = 62.dp, bottom = if (showStyleBar) 260.dp else 152.dp, start = 20.dp, end = 20.dp)
                .imePadding()
        ) {
            // با کشیدن صفحه به پایین، تاریخ ویرایش دیده می‌شود
            if (pullDownPx.value > 1f) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(with(density) { (pullDownPx.value * 0.7f).toDp() })
                        .graphicsLayer { alpha = (pullDownPx.value / maxPullPx).coerceIn(0f, 1f) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(PersianDate.formatDateTime(entry.updatedAt), fontSize = 13.sp, color = extra.mutedText)
                }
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
                            fontSize = (26f * scale).sp,
                            lineHeight = (38f * scale).sp,
                            letterSpacing = 0.sp,
                            color = extra.bodyText,
                            textDirection = paragraphDir,
                            textAlign = paragraphAlign,
                            platformStyle = editorPlatformStyle,
                            lineHeightStyle = editorLineHeightStyle
                        )
                        RichBlockType.HEADING -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Bold,
                            fontSize = (22f * scale).sp,
                            lineHeight = (33f * scale).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDirection = paragraphDir,
                            textAlign = paragraphAlign,
                            platformStyle = editorPlatformStyle,
                            lineHeightStyle = editorLineHeightStyle
                        )
                        RichBlockType.SUBHEADING -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (19f * scale).sp,
                            lineHeight = (30f * scale).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textDirection = paragraphDir,
                            textAlign = paragraphAlign,
                            platformStyle = editorPlatformStyle,
                            lineHeightStyle = editorLineHeightStyle
                        )
                        RichBlockType.QUOTE -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontStyle = FontStyle.Italic,
                            fontSize = (18f * scale).sp,
                            lineHeight = (29f * scale).sp,
                            color = extra.bodyText,
                            textDirection = paragraphDir,
                            textAlign = paragraphAlign,
                            platformStyle = editorPlatformStyle,
                            lineHeightStyle = editorLineHeightStyle
                        )
                        else -> TextStyle(
                            fontFamily = Vazirmatn,
                            fontWeight = FontWeight.Normal,
                            fontSize = (18f * scale).sp,
                            lineHeight = (29f * scale).sp,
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

                    // مثل اپل: خط بعد از Enter همان فاصله‌ی خط معمولی را دارد و پاراگراف با یک خط خالی جدا می‌شود
                    val topPad = when (block.type) {
                        RichBlockType.TITLE -> if (idx == 0) 0.dp else 12.dp
                        RichBlockType.HEADING -> if (idx == 0) 0.dp else 10.dp
                        RichBlockType.SUBHEADING -> if (idx == 0) 0.dp else 6.dp
                        RichBlockType.CHECKLIST -> 4.dp
                        else -> 0.dp
                    }
                    val bottomPad = when (block.type) {
                        RichBlockType.TITLE -> 6.dp
                        RichBlockType.HEADING, RichBlockType.SUBHEADING -> 2.dp
                        RichBlockType.CHECKLIST -> 4.dp
                        else -> 0.dp
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.indent.coerceIn(0, 4) * 20).dp, top = topPad, bottom = bottomPad)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().then(
                                if (block.type == RichBlockType.QUOTE) Modifier.drawBehind {
                                    val w = 3.dp.toPx()
                                    drawRect(Color(0xFFC2C2C6), Offset(if (isRtl) size.width - w else 0f, 0f), androidx.compose.ui.geometry.Size(w, size.height))
                                }.padding(start = 13.dp) else Modifier
                            ),
                            verticalAlignment = Alignment.Top
                        ) {
                            when (block.type) {
                                RichBlockType.CHECKLIST -> {
                                    Icon(
                                        imageVector = if (block.checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "تیک",
                                        tint = if (block.checked) accentYellow else Color(0xFFC2C2C6),
                                        modifier = Modifier
                                            .padding(top = 2.dp, end = 12.dp)
                                            .size(25.dp)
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
                                        color = extra.bodyText,
                                        modifier = Modifier.padding(start = 4.dp, end = 10.dp)
                                    )
                                }
                                RichBlockType.NUMBERED -> {
                                    Text(
                                        text = "${PersianDate.toPersianDigits(displayNumber.toString())}.",
                                        fontFamily = Vazirmatn,
                                        fontSize = (18f * scale).sp, lineHeight = (29f * scale).sp,
                                        fontWeight = FontWeight.Normal,
                                        color = extra.bodyText,
                                        modifier = Modifier.padding(end = 8.dp).widthIn(min = 20.dp)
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

        }

        // نوار بالا مثل Notes: زرد، تخت و بدون قاب
        val monoInk = MaterialTheme.colorScheme.onSurface
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(canvasBg)
                    .statusBarsPadding()
                    .height(54.dp)
                    .padding(start = 6.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    Modifier.weight(1f).height(44.dp).iosPressScale(pressedScale = 0.96f) {
                        val cur = buildCurrentEntry()
                        onSave(cur)
                        onBack(cur)
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(NotesGlyphs.Left, contentDescription = "بازگشت", tint = accentYellow, modifier = Modifier.padding(start = 6.dp).size(25.dp))
                    Text(
                        folderName ?: if (entry.contactUuid == "standalone-notes") "یادداشت‌ها" else "بازگشت",
                        fontSize = 17.sp, color = accentYellow, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                if (isEditingMode) {
                    NavIcon(NotesGlyphs.Undo, "واگرد", accentYellow, undoStack.isNotEmpty()) { performUndo() }
                    NavIcon(NotesGlyphs.Redo, "ازنو", accentYellow, redoStack.isNotEmpty()) { performRedo() }
                }
                NavIcon(NotesGlyphs.Share, "اشتراک‌گذاری", accentYellow) {
                    val txt = RichDocumentEngine.toShareableText(RichDocument(blocks))
                    if (txt.isNotBlank()) PhoneUtils.shareText(context, txt)
                }
                NavIcon(NotesGlyphs.MoreCircle, "بیشتر", accentYellow) { showMenu = true }
                if (isEditingMode) {
                    Box(
                        Modifier.height(44.dp).iosPressScale {
                            onSave(buildCurrentEntry())
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            showStyleBar = false
                            explicitEditing = false
                        }.padding(horizontal = 8.dp).semantics { contentDescription = "تأیید و ذخیره" },
                        contentAlignment = Alignment.Center
                    ) { Text("تمام", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = accentYellow) }
                }
            }
        }

        // منوی Popover شیشه‌ای مورف‌شده از گوشه دکمه ... (تک‌رنگ آرام مطابق روح اپل)
        IosGlassPopoverMenu(
            expanded = showMenu,
            transformOrigin = TransformOrigin(0.85f, 0f),
            onDismiss = { showMenu = false },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 60.dp, end = 16.dp)
                .width(236.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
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

        // نوار پایین: هنگام خواندن سه ابزار زرد؛ هنگام نوشتن نوار خاکستری چسبیده به کیبورد؛ «Aa» پنل قالب را جای کیبورد باز می‌کند
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(if (isEditingMode) extra.groupedBg else canvasBg)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                if (!isEditingMode) {
                    Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        NavIcon(NotesGlyphs.CheckList, "چک‌لیست", accentYellow) { insertOrToggleListBlock(RichBlockType.CHECKLIST) }
                        NavIcon(NotesGlyphs.Clip, "پیوست", accentYellow) { showAttachSheet = true }
                        NavIcon(NotesGlyphs.Compose, "یادداشت جدید", accentYellow) { onSave(buildCurrentEntry()); onNewNote() }
                    }
                } else if (isRecordingVoice) {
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
                    fun inlineActive(kind: InlineStyleKind) =
                        (focusedBlock != null && RichDocumentEngine.isStyleActiveAt(focusedBlock, kind, activeSel)) || kind in activeTypingStyles
                    val current = focusedBlock?.type ?: RichBlockType.BODY
                    Column(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            NavIcon(NotesGlyphs.Close, "بستن قالب", extra.mutedText, size = 16) { showStyleBar = false; keyboardController?.show() }
                            Spacer(Modifier.weight(1f))
                            Text("قالب", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(end = 4.dp))
                        }
                        // از راست به چپ: عنوان، تیتر، زیرتیتر، متن
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                StyleChoice("عنوان", 22, FontWeight.Bold, current == RichBlockType.TITLE) { setBlockTypeForCurrent(RichBlockType.TITLE) }
                                StyleChoice("تیتر", 19, FontWeight.Bold, current == RichBlockType.HEADING) { setBlockTypeForCurrent(RichBlockType.HEADING) }
                                StyleChoice("زیرتیتر", 16, FontWeight.SemiBold, current == RichBlockType.SUBHEADING) { setBlockTypeForCurrent(RichBlockType.SUBHEADING) }
                                StyleChoice("متن", 16, FontWeight.Normal, current == RichBlockType.BODY) { setBlockTypeForCurrent(RichBlockType.BODY) }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FormatGroup(Modifier.weight(4f)) {
                                FormatLetter("B", "پررنگ", inlineActive(InlineStyleKind.BOLD), FontWeight.Bold) { toggleInlineStyle(InlineStyleKind.BOLD) }
                                FormatLetter("I", "کج", inlineActive(InlineStyleKind.ITALIC), style = FontStyle.Italic) { toggleInlineStyle(InlineStyleKind.ITALIC) }
                                FormatLetter("U", "زیرخط", inlineActive(InlineStyleKind.UNDERLINE), decoration = TextDecoration.Underline) { toggleInlineStyle(InlineStyleKind.UNDERLINE) }
                                FormatLetter("S", "خط‌خورده", inlineActive(InlineStyleKind.STRIKE), decoration = TextDecoration.LineThrough) { toggleInlineStyle(InlineStyleKind.STRIKE) }
                            }
                            FormatGroup(Modifier.weight(2f)) {
                                FormatIcon(Icons.Outlined.Highlight, "هایلایت", inlineActive(InlineStyleKind.HIGHLIGHT)) { toggleInlineStyle(InlineStyleKind.HIGHLIGHT) }
                                FormatCell("رنگ هایلایت", showHighlightColors, { showHighlightColors = !showHighlightColors }) {
                                    Box(Modifier.size(17.dp).clip(CircleShape).background(HighlightPalette.getOrElse(focusedBlock?.highlightColorIndex ?: 0) { accentYellow }))
                                }
                            }
                        }
                        AnimatedVisibility(showHighlightColors) {
                            HighlightColorRow(focusedBlock?.highlightColorIndex ?: 0) { setBlockHighlightColor(it); showHighlightColors = false }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FormatGroup(Modifier.weight(2f)) {
                                FormatIcon(Icons.AutoMirrored.Rounded.FormatListBulleted, "فهرست نقطه‌ای", current == RichBlockType.BULLET) { insertOrToggleListBlock(RichBlockType.BULLET) }
                                FormatIcon(Icons.Rounded.FormatListNumbered, "فهرست شماره‌دار", current == RichBlockType.NUMBERED) { insertOrToggleListBlock(RichBlockType.NUMBERED) }
                            }
                            FormatGroup(Modifier.weight(2f)) {
                                FormatIcon(Icons.AutoMirrored.Rounded.FormatIndentDecrease, "کم کردن تورفتگی", false) { changeBlockIndent(-1) }
                                FormatIcon(Icons.AutoMirrored.Rounded.FormatIndentIncrease, "بیشتر کردن تورفتگی", false) { changeBlockIndent(1) }
                            }
                            FormatGroup(Modifier.weight(1f)) {
                                FormatIcon(Icons.Rounded.FormatQuote, "نقل‌قول", current == RichBlockType.QUOTE) { insertOrToggleListBlock(RichBlockType.QUOTE) }
                            }
                        }
                    }
                } else {
                    val ink = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).iosPressScale { showStyleBar = true; keyboardController?.hide() }, contentAlignment = Alignment.Center) {
                            Text("Aa", fontSize = 19.sp, color = ink)
                        }
                        NavIcon(NotesGlyphs.CheckList, "چک‌لیست", if (focusedBlock?.type == RichBlockType.CHECKLIST) accentYellow else ink) { insertOrToggleListBlock(RichBlockType.CHECKLIST) }
                        NavIcon(NotesGlyphs.Table, "جدول", ink) { insertTableBlock() }
                        NavIcon(NotesGlyphs.Clip, "پیوست", ink) { showAttachSheet = true }
                        NavIcon(Icons.Outlined.Tag, "برچسب", ink) { insertTagAtCursor() }
                        NavIcon(NotesGlyphs.Close, "بستن کیبورد", extra.mutedText, size = 18) { keyboardController?.hide() }
                    }
                }
            }
        }

        // منوی پیوست شیشه‌ای شناور دقیقاً بالای نوار ابزار (مطابق دقیق تصویر دوم lfwq8o — تک‌رنگ، سایه نرم، گوشه ۲۶dp)
        IosGlassPopoverMenu(
            expanded = showAttachSheet,
            transformOrigin = TransformOrigin(if (isEditingMode) 0.4f else 0.35f, 1f),
            onDismiss = { showAttachSheet = false },
            modifier = Modifier
                .align(if (isEditingMode) Alignment.BottomEnd else Alignment.BottomStart)
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 60.dp)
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

/** شش رنگ هایلایت. */
@Composable
private fun HighlightColorRow(selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().height(38.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
        HighlightPalette.forEachIndexed { idx, col ->
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(col)
                    .then(if (idx == selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                    .iosPressScale(pressedScale = 0.88f) { onSelect(idx) }
            )
        }
    }
}

@Composable
private fun NavIcon(icon: ImageVector, label: String, tint: Color, enabled: Boolean = true, size: Int = 23, onClick: () -> Unit) {
    Box(Modifier.size(42.dp, 44.dp).iosPressScale(enabled = enabled, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = label, tint = if (enabled) tint else LocalSarvakColors.current.mutedText.copy(alpha = 0.4f), modifier = Modifier.size(size.dp))
    }
}

@Composable
private fun StyleChoice(label: String, size: Int, weight: FontWeight, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.height(42.dp).clip(RoundedCornerShape(12.dp)).background(if (active) LocalSarvakColors.current.note else Color.Transparent)
            .clickable(onClick = onClick).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) { Text(label, fontSize = size.sp, fontWeight = weight, color = if (active) onAccent() else MaterialTheme.colorScheme.onSurface, maxLines = 1) }
}

@Composable
private fun FormatGroup(modifier: Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(modifier.height(46.dp).clip(RoundedCornerShape(12.dp)).background(LocalSarvakColors.current.searchBg), content = content)
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.FormatCell(label: String, active: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.weight(1f).fillMaxHeight().background(if (active) LocalSarvakColors.current.note else Color.Transparent)
            .clickable(onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.FormatLetter(
    letter: String, label: String, active: Boolean, weight: FontWeight = FontWeight.Medium,
    style: FontStyle = FontStyle.Normal, decoration: TextDecoration = TextDecoration.None, onClick: () -> Unit
) = FormatCell(label, active, onClick) {
    Text(letter, fontSize = 19.sp, fontWeight = weight, fontStyle = style, textDecoration = decoration, color = if (active) onAccent() else MaterialTheme.colorScheme.onSurface)
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.FormatIcon(icon: ImageVector, label: String, active: Boolean, onClick: () -> Unit) =
    FormatCell(label, active, onClick) { Icon(icon, contentDescription = null, tint = if (active) onAccent() else MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp)) }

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
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 16.sp, color = textColor, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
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
