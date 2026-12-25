package ir.sarvak.app.ui.screens

import ir.sarvak.app.ui.components.rowPressColor
import ir.sarvak.app.ui.components.rememberSwipeGroup
import ir.sarvak.app.ui.components.SwipeGroup
import ir.sarvak.app.ui.components.SwipeAction
import ir.sarvak.app.ui.components.SwipeRow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Rect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.expandHorizontally
import ir.sarvak.app.ui.components.ConfirmDeleteDialog
import ir.sarvak.app.ui.components.RowChevron
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.draw.clipToBounds
import ir.sarvak.app.ui.components.NotesGlyphs
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.FolderEntity
import ir.sarvak.app.data.model.NoteWithMeta
import ir.sarvak.app.data.model.NotesSortOrder
import ir.sarvak.app.data.model.NotesViewMode
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.ui.components.IosGlassPopoverMenu
import ir.sarvak.app.ui.components.IosMotion
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.NotePeekContextOverlay
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.components.collapseTitle
import ir.sarvak.app.ui.components.noteTintColor
import ir.sarvak.app.ui.theme.AvatarPalette
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.RichNoteUtils
import java.io.File
import kotlin.math.abs

private enum class SmartCategory(val key: String, val label: String, val icon: ImageVector) {
    ALL("all", "همه یادداشت‌ها", NotesGlyphs.Note),
    SHARED("shared", "یادداشت‌های مخاطبان", NotesGlyphs.People),
    PINNED("pinned", "سنجاق‌شده", Icons.Rounded.PushPin),
    LOCKED("locked", "قفل‌شده", NotesGlyphs.Lock),
    ACTIONS("actions", "اقدامات", NotesGlyphs.CheckList),
    DEALS("deals", "معاملات", Icons.Rounded.Paid),
    MEDIA("media", "عکس و ویس", Icons.Rounded.Photo),
    SMS("sms", "پیامک", Icons.Rounded.Sms),
    TRASH("trash", "حذف‌شده‌های اخیر", NotesGlyphs.Trash)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NotesBrowserScreen(
    notes: List<NoteWithMeta>,
    deletedNotes: List<NoteWithMeta>,
    folders: List<FolderEntity>,
    stats: OverviewStats,
    viewMode: NotesViewMode,
    sortOrder: NotesSortOrder,
    isCloudConnected: Boolean,
    onViewModeChange: (NotesViewMode) -> Unit,
    onSortOrderChange: (NotesSortOrder) -> Unit,
    onOpenNote: (EntryEntity) -> Unit,
    onNewNote: (folderUuid: String?) -> Unit,
    onCreateFolder: (name: String, colorIndex: Int) -> Unit,
    onEditFolder: (uuid: String, newName: String, colorIndex: Int) -> Unit = { _, _, _ -> },
    navigationEnabled: Boolean = true,
    onSelectionModeChange: (Boolean) -> Unit = {},
    onDeleteFolder: (uuid: String) -> Unit = {},
    onOpenImport: () -> Unit,
    onOpenCloudSheet: () -> Unit,
    onOpenContactsTab: () -> Unit,
    onOpenOverviewTab: () -> Unit,
    onOpenSettingsTab: () -> Unit,
    onTogglePin: (EntryEntity) -> Unit,
    onRequestToggleLock: (EntryEntity, Boolean) -> Unit = { _, _ -> },
    onDuplicateNote: (EntryEntity) -> Unit = {},
    onDeleteNote: (EntryEntity) -> Unit = {},
    onMoveNotesToFolder: (Collection<String>, String?) -> Unit = { _, _ -> },
    onBatchPin: (Collection<String>, Boolean) -> Unit = { _, _ -> },
    onBatchTag: (Collection<String>, String) -> Unit = { _, _ -> },
    onBatchDelete: (Collection<String>) -> Unit = {},
    onRestoreNote: (EntryEntity) -> Unit,
    onDeleteForever: (EntryEntity) -> Unit,
    onEmptyTrash: () -> Unit,
    onUnlockThen: (() -> Unit) -> Unit = {},
    onListPageChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)
    val yellow = extra.note

    var showFoldersHub by remember { mutableStateOf(true) }
    var editingFolders by remember { mutableStateOf(false) }
    var foreverTarget by remember { mutableStateOf<EntryEntity?>(null) }
    var confirmEmptyTrash by remember { mutableStateOf(false) }
    var deletingFolder by remember { mutableStateOf<FolderEntity?>(null) }
    var renamingFolder by remember { mutableStateOf<FolderEntity?>(null) }

    var query by remember { mutableStateOf("") }
    var selectedSmart by remember { mutableStateOf(SmartCategory.ALL) }
    var selectedFolderUuid by remember { mutableStateOf<String?>(null) }
    var selectedTag by remember { mutableStateOf<String?>(null) }

    var showMoreMenu by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showBatchTagDialog by remember { mutableStateOf(false) }
    val collapsedSections = remember { mutableStateMapOf<String, Boolean>() }

    // Long-Press Haptic Touch Peek & Pop
    var peekNote by remember { mutableStateOf<NoteWithMeta?>(null) }
    var peekAnchor by remember { mutableStateOf<Rect?>(null) }
    var searching by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    fun endSearch() { query = ""; searching = false; focusManager.clearFocus() }
    var moveTargetUuids by remember { mutableStateOf<List<String>?>(null) }

    // Multi-Select Batch Mode
    var selectMode by remember { mutableStateOf(false) }
    var selectedUuids by remember { mutableStateOf<Set<String>>(emptySet()) }
    var confirmBatchDelete by remember { mutableStateOf(false) }

    fun finishSelection() {
        selectMode = false
        selectedUuids = emptySet()
    }
    LaunchedEffect(selectMode) { onSelectionModeChange(selectMode) }
    DisposableEffect(Unit) { onDispose { onSelectionModeChange(false) } }
    LaunchedEffect(showFoldersHub) { onListPageChange(!showFoldersHub) }

    BackHandler(enabled = navigationEnabled && (!showFoldersHub || editingFolders || showMoreMenu || peekNote != null)) {
        when {
            peekNote != null -> peekNote = null
            showMoreMenu -> showMoreMenu = false
            selectMode -> finishSelection()
            searching -> endSearch()
            !showFoldersHub -> { query = ""; showFoldersHub = true }
            else -> editingFolders = false
        }
    }

    val allTags = remember(notes) {
        notes.flatMap { it.entry.tagsCsv.split(",") }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(24)
            .map { it.key }
    }

    val isTrash = selectedSmart == SmartCategory.TRASH && selectedFolderUuid == null

    val filtered = remember(notes, deletedNotes, query, selectedSmart, selectedFolderUuid, selectedTag, sortOrder) {
        val base = if (isTrash) deletedNotes else notes
        val q = query.trim().lowercase()
        val matched = base.filter { n ->
            val e = n.entry
            if (!isTrash && selectedFolderUuid != null && e.folderUuid != selectedFolderUuid) return@filter false
            if (!isTrash && selectedFolderUuid == null) {
                val smartOk = when (selectedSmart) {
                    SmartCategory.ALL -> true
                    SmartCategory.SHARED -> isLinkedToContact(e.contactUuid)
                    SmartCategory.PINNED -> e.isPinned
                    SmartCategory.LOCKED -> e.isLocked
                    SmartCategory.ACTIONS -> e.type == EntryType.ACTION
                    SmartCategory.DEALS -> e.type == EntryType.DEAL
                    SmartCategory.MEDIA -> e.mediaType == "image" || e.mediaType == "audio"
                    SmartCategory.SMS -> e.sentViaSms
                    SmartCategory.TRASH -> true
                }
                if (!smartOk) return@filter false
            }
            if (selectedTag != null && !e.tagsCsv.split(",").map { it.trim() }.contains(selectedTag)) {
                return@filter false
            }
            if (q.isEmpty()) return@filter true
            if (e.isLocked) {
                return@filter n.folderName.lowercase().contains(q)
            }
            listOf(e.title, e.content, e.tagsCsv, n.contactName, n.folderName).any {
                it.lowercase().contains(q)
            }
        }

        when (sortOrder) {
            NotesSortOrder.UPDATED_DESC -> matched.sortedWith(
                compareByDescending<NoteWithMeta> { it.entry.isPinned }
                    .thenByDescending { it.entry.updatedAt }
            )
            NotesSortOrder.CREATED_DESC -> matched.sortedWith(
                compareByDescending<NoteWithMeta> { it.entry.isPinned }
                    .thenByDescending { it.entry.createdAt }
            )
            NotesSortOrder.TITLE_ASC -> matched.sortedWith(
                compareByDescending<NoteWithMeta> { it.entry.isPinned }
                    .thenBy { RichNoteUtils.extractTitleAndPreview(it.entry).first.lowercase() }
            )
            NotesSortOrder.AMOUNT_DESC -> matched.sortedWith(
                compareByDescending<NoteWithMeta> { it.entry.amount ?: -1L }
                    .thenByDescending { it.entry.updatedAt }
            )
        }
    }

    LaunchedEffect(filtered) {
        selectedUuids = selectedUuids.intersect(filtered.map { it.entry.uuid }.toSet())
    }

    val headerTitle = when {
        selectedFolderUuid != null -> folders.firstOrNull { it.uuid == selectedFolderUuid }?.name ?: "پوشه"
        selectedTag != null -> "#$selectedTag"
        selectedSmart == SmartCategory.ALL -> "یادداشت‌ها"
        else -> selectedSmart.label
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.groupedBg)
    ) {
        // محتوای اصلی (در زمان نمایش Peek & Pop کمی محو می‌شود)
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            AnimatedContent(
                modifier = Modifier.clipToBounds(),
                targetState = showFoldersHub,
                transitionSpec = { notesPush(back = targetState) },
                label = "notesHubToggle"
            ) { inHub ->
                if (inHub) {
                    FoldersHubContent(
                        modifier = underPageDim(),
                        notes = notes,
                        deletedCount = deletedNotes.size,
                        folders = folders,
                        allTags = allTags,
                        stats = stats,
                        isCloudConnected = isCloudConnected,
                        editingFolders = editingFolders,
                        collapsedFolders = collapsedSections["all_folders"] == true,
                        onToggleFoldersCollapse = {
                            collapsedSections["all_folders"] = !(collapsedSections["all_folders"] == true)
                        },
                        onToggleEditFolders = {
                            editingFolders = !editingFolders
                            if (editingFolders) collapsedSections["all_folders"] = false
                        },
                        onRenameFolderClick = { renamingFolder = it },
                        onDeleteFolderClick = { deletingFolder = it },
                        onSelectSmart = { cat ->
                            editingFolders = false
                            query = ""
                            finishSelection()
                            selectedFolderUuid = null
                            selectedTag = null
                            selectedSmart = cat
                            showFoldersHub = false
                        },
                        onSelectFolder = { fUuid ->
                            editingFolders = false
                            query = ""
                            finishSelection()
                            selectedTag = null
                            selectedFolderUuid = fUuid
                            showFoldersHub = false
                        },
                        onSelectTag = { tag ->
                            editingFolders = false
                            query = ""
                            finishSelection()
                            selectedFolderUuid = null
                            selectedTag = tag
                            showFoldersHub = false
                        },
                        onNewFolder = { showNewFolderDialog = true },
                        onOpenCloudSheet = onOpenCloudSheet,
                        onOpenImport = onOpenImport,
                        onOpenContactsTab = onOpenContactsTab,
                        onOpenOverviewTab = onOpenOverviewTab,
                        onOpenSettingsTab = onOpenSettingsTab
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(extra.groupedBg)) {
                        val noteListState = androidx.compose.foundation.lazy.rememberLazyListState()
                        val swipeGroup = rememberSwipeGroup(noteListState)
                        val titleHidden by remember(noteListState) {
                            derivedStateOf {
                                val first = noteListState.layoutInfo.visibleItemsInfo.firstOrNull()
                                first != null && (first.index > 0 || -first.offset > first.size * 0.55f)
                            }
                        }
                        LaunchedEffect(searching) { noteListState.scrollToItem(0) }
                        LazyColumn(
                            state = noteListState,
                            modifier = Modifier.fillMaxSize().imePadding(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = if (searching) 6.dp else 68.dp, bottom = if (selectMode) 108.dp else 96.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            if (!searching) item(key = "header") {
                                Column(modifier = Modifier.animateItem().padding(horizontal = 4.dp, vertical = 2.dp)) {
                                    val openCustomFolder = if (!selectMode) {
                                        selectedFolderUuid
                                            ?.let { id -> folders.firstOrNull { it.uuid == id } }
                                    } else null
                                    if (openCustomFolder != null) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .iosPressScale(pressedScale = 0.96f) { renamingFolder = openCustomFolder }
                                                .padding(vertical = 2.dp, horizontal = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = headerTitle,
                                                style = MaterialTheme.typography.displaySmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Icon(
                                                imageVector = NotesGlyphs.Compose,
                                                contentDescription = "ویرایش نام پوشه",
                                                tint = extra.mutedText.copy(alpha = 0.65f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = if (selectMode) "${PersianDate.toPersianDigits(selectedUuids.size.toString())} انتخاب‌شده" else headerTitle,
                                            style = MaterialTheme.typography.displaySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${PersianDate.toPersianDigits(filtered.size.toString())} یادداشت",
                                        fontFamily = Vazirmatn,
                                        fontSize = 16.sp, lineHeight = 21.sp,
                                        color = listSecondary()
                                    )
                                    if (isTrash && deletedNotes.isNotEmpty()) {
                                        TextButton(onClick = { confirmEmptyTrash = true }, contentPadding = PaddingValues(0.dp)) {
                                            Text("خالی کردن سطل زباله", color = extra.red, fontSize = 13.sp)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                            }

                            if (filtered.isEmpty()) {
                                item(key = "empty") {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(top = 80.dp, start = 20.dp, end = 20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = if (isTrash) "سطل زباله خالی است" else "یادداشتی پیدا نشد",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = if (isTrash) "موارد حذف‌شده اینجا نگهداری می‌شوند."
                                                else "با دکمه نوشتن در پایین، یادداشت جدید بسازید.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = extra.mutedText
                                            )
                                        }
                                    }
                                }
                            } else if (viewMode == NotesViewMode.GALLERY) {
                                val pairs = filtered.chunked(2)
                                items(
                                    count = pairs.size,
                                    key = { i -> "g_${pairs[i].first().entry.uuid}" },
                                    contentType = { "note_gallery_row" }
                                ) { i ->
                                    val row = pairs[i]
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(bottom = 10.dp)
                                    ) {
                                        row.forEach { n ->
                                            val isSel = n.entry.uuid in selectedUuids
                                            GalleryNoteTile(
                                                note = n,
                                                isTrash = isTrash,
                                                selectMode = selectMode,
                                                selected = isSel,
                                                onClick = {
                                                    if (selectMode) {
                                                        selectedUuids = if (isSel) selectedUuids - n.entry.uuid else selectedUuids + n.entry.uuid
                                                    } else if (!isTrash) onOpenNote(n.entry)
                                                },
                                                onLongClick = { if (!isTrash && !selectMode) { peekAnchor = null; peekNote = n } },
                                                onRestore = { onRestoreNote(n.entry) },
                                                onDeleteForever = { foreverTarget = n.entry },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (row.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                            } else if (viewMode == NotesViewMode.COMPACT) {
                                items(
                                    count = filtered.size,
                                    key = { i -> "c_${filtered[i].entry.uuid}" },
                                    contentType = { "note_compact_row" }
                                ) { i ->
                                    val n = filtered[i]
                                    val isFirst = i == 0
                                    val isLast = i == filtered.lastIndex
                                    val isSel = n.entry.uuid in selectedUuids
                                    Surface(
                                        color = if (n.entry.bgColor == 0) extra.cardBg else noteTintColor(n.entry.bgColor),
                                        shape = RoundedCornerShape(
                                            topStart = if (isFirst) 26.dp else 0.dp,
                                            topEnd = if (isFirst) 26.dp else 0.dp,
                                            bottomStart = if (isLast) 26.dp else 0.dp,
                                            bottomEnd = if (isLast) 26.dp else 0.dp
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            CompactNoteItemRow(
                                                note = n,
                                                isTrash = isTrash,
                                                selectMode = selectMode,
                                                selected = isSel,
                                                onClick = {
                                                    if (selectMode) {
                                                        selectedUuids = if (isSel) selectedUuids - n.entry.uuid else selectedUuids + n.entry.uuid
                                                    } else if (!isTrash) onOpenNote(n.entry)
                                                },
                                                onLongClick = { if (!isTrash && !selectMode) { peekAnchor = null; peekNote = n } },
                                                onRestore = { onRestoreNote(n.entry) },
                                                onDeleteForever = { foreverTarget = n.entry }
                                            )
                                            if (!isLast) {
                                                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(horizontal = 16.dp))
                                            }
                                        }
                                    }
                                }
                            } else {
                                val pinned = if (!isTrash && !searching) filtered.filter { it.entry.isPinned } else emptyList()
                                val unpinned = if (!isTrash && !searching) filtered.filter { !it.entry.isPinned } else filtered

                                if (pinned.isNotEmpty()) {
                                    val secKey = "pinned"
                                    val isCollapsed = collapsedSections[secKey] == true
                                    item(key = "sh_$secKey") {
                                        Column(Modifier.animateItem()) {
                                        CollapsibleSectionHeader(
                                            title = "سنجاق‌شده",
                                            collapsed = isCollapsed,
                                            onToggle = { collapsedSections[secKey] = !isCollapsed }
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        }
                                    }
                                    if (!isCollapsed) {
                                        items(
                                            count = pinned.size,
                                            key = { idx -> "n_${pinned[idx].entry.uuid}" },
                                            contentType = { "note_row" }
                                        ) { idx ->
                                            val n = pinned[idx]
                                            LazyGroupedNoteRow(
                                                note = n,
                                                isFirst = idx == 0,
                                                isLast = idx == pinned.lastIndex,
                                                isTrash = isTrash,
                                                selectMode = selectMode,
                                                selected = n.entry.uuid in selectedUuids,
                                                onToggleSelect = { u ->
                                                    selectedUuids = if (u in selectedUuids) selectedUuids - u else selectedUuids + u
                                                },
                                                onOpenNote = onOpenNote,
                                                onLongClickNote = { target, bounds -> if (!isTrash && !selectMode) { peekAnchor = bounds; peekNote = target } },
                                                swipeGroup = swipeGroup,
                                                onTogglePin = onTogglePin,
                                                onDeleteNote = onDeleteNote,
                                                modifier = Modifier.animateItem(),
                                                onRestoreNote = onRestoreNote,
                                                onDeleteForever = { foreverTarget = it }
                                            )
                                        }
                                    }
                                    item(key = "sp_$secKey") { Spacer(Modifier.height(12.dp).animateItem()) }
                                }

                                if (unpinned.isNotEmpty()) {
                                    val groups: List<Pair<String, List<NoteWithMeta>>> = if (searching) {
                                        listOf((if (query.isBlank()) "یادداشت‌های اخیر" else "نتایج") to unpinned)
                                    } else if (viewMode == NotesViewMode.GROUPED_DATE) {
                                        unpinned.groupBy { bucketLabelForDate(it.entry.updatedAt) }.toList()
                                    } else {
                                        listOf((if (pinned.isNotEmpty()) "یادداشت‌ها" else "") to unpinned)
                                    }
                                    groups.forEach { (label, groupItems) ->
                                        val gKey = "grp_$label"
                                        val isCollapsed = collapsedSections[gKey] == true
                                        if (label.isNotEmpty()) {
                                            item(key = "sh_$gKey") {
                                        Column(Modifier.animateItem()) {
                                                CollapsibleSectionHeader(
                                                    title = label,
                                                    collapsed = isCollapsed,
                                                    showChevron = false,
                                                    onToggle = { collapsedSections[gKey] = !isCollapsed }
                                                )
                                                Spacer(Modifier.height(4.dp))
                                        }
                                            }
                                        }
                                        if (!isCollapsed) {
                                            items(
                                                count = groupItems.size,
                                                key = { idx -> "n_${groupItems[idx].entry.uuid}" },
                                                contentType = { "note_row" }
                                            ) { idx ->
                                                val n = groupItems[idx]
                                                LazyGroupedNoteRow(
                                                    note = n,
                                                    isFirst = idx == 0,
                                                    isLast = idx == groupItems.lastIndex,
                                                    isTrash = isTrash,
                                                    selectMode = selectMode,
                                                    selected = n.entry.uuid in selectedUuids,
                                                    onToggleSelect = { u ->
                                                        selectedUuids = if (u in selectedUuids) selectedUuids - u else selectedUuids + u
                                                    },
                                                    onOpenNote = onOpenNote,
                                                    onLongClickNote = { target, bounds -> if (!isTrash && !selectMode) { peekAnchor = bounds; peekNote = target } },
                                                swipeGroup = swipeGroup,
                                                onTogglePin = onTogglePin,
                                                onDeleteNote = onDeleteNote,
                                                modifier = Modifier.animateItem(),
                                                    onRestoreNote = onRestoreNote,
                                                    onDeleteForever = { foreverTarget = it }
                                                )
                                            }
                                        }
                                        item(key = "sp_$gKey") { Spacer(Modifier.height(12.dp).animateItem()) }
                                    }
                                }
                            }
                        }

                        // متن‌ها زیر دکمه‌ها نرم محو می‌شوند
                        AnimatedVisibility(visible = !searching, enter = fadeIn(tween(180)), exit = fadeOut(tween(140))) {
                            Box(
                                Modifier.fillMaxWidth().height(84.dp).background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        0f to extra.groupedBg, 0.62f to extra.groupedBg.copy(alpha = 0.96f), 1f to extra.groupedBg.copy(alpha = 0f)
                                    )
                                )
                            )
                            AnimatedVisibility(
                                visible = titleHidden && !selectMode,
                                enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 3 },
                                exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 3 },
                                modifier = Modifier.fillMaxWidth().padding(top = 11.dp, start = 76.dp, end = 76.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(headerTitle, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${PersianDate.toPersianDigits(filtered.size.toString())} یادداشت", fontSize = 14.sp, lineHeight = 19.sp, color = listSecondary())
                                }
                            }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (selectMode) {
                                LiquidGlassSurface(
                                    shape = RoundedCornerShape(999.dp),
                                    elevation = 6.dp,
                                    modifier = Modifier
                                        .height(44.dp)
                                        .iosPressClickable {
                                            selectedUuids = if (selectedUuids.size == filtered.size) emptySet()
                                            else filtered.map { it.entry.uuid }.toSet()
                                        }
                                ) {
                                    Box(modifier = Modifier.height(44.dp).padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                                        Text(
                                            if (selectedUuids.size == filtered.size) "لغو همه" else "انتخاب همه",
                                            fontFamily = Vazirmatn,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(yellow)
                                        .iosPressScale(pressedScale = 0.90f) {
                                            selectMode = false
                                            selectedUuids = emptySet()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "انجام شد",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            } else {
                                GlassCircleIconBtn(
                                    icon = NotesGlyphs.Left,
                                    contentDescription = "پوشه‌ها",
                                    onClick = { endSearch(); showFoldersHub = true }
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    GlassCircleIconBtn(
                                        icon = NotesGlyphs.More,
                                        contentDescription = "گزینه‌ها",
                                        onClick = { showMoreMenu = true }
                                    )
                                }
                            }
                        }
                        }
                    }
                }
            }
        }

        // سه دکمه شیشه‌ای دایره‌ای شناور در حالت انتخاب چندتایی (مطابق دقیق تصویر qakjv7.png: پوشه | # برچسب | سطل زباله)
        AnimatedVisibility(
            visible = selectMode && !showFoldersHub,
            enter = fadeIn(tween(160)) + scaleIn(IosMotion.PopoverSpring, initialScale = 0.90f),
            exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.90f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
        ) {
            val hasAny = selectedUuids.isNotEmpty()
            val iconAlpha = if (hasAny) 1f else 0.35f
            Row(
                modifier = Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(extra.cardBg)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    elevation = 10.dp,
                    alphaLight = 0.95f,
                    modifier = Modifier
                        .size(48.dp)
                        .iosPressScale(enabled = hasAny, pressedScale = 0.90f) {
                            moveTargetUuids = selectedUuids.toList()
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = NotesGlyphs.Folder,
                            contentDescription = "انتقال به پوشه",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = iconAlpha),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                LiquidGlassSurface(
                    shape = CircleShape,
                    elevation = 10.dp,
                    alphaLight = 0.95f,
                    modifier = Modifier
                        .size(48.dp)
                        .iosPressScale(enabled = hasAny, pressedScale = 0.90f) {
                            showBatchTagDialog = true
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tag,
                            contentDescription = "افزودن برچسب",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = iconAlpha),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                LiquidGlassSurface(
                    shape = CircleShape,
                    elevation = 10.dp,
                    alphaLight = 0.95f,
                    modifier = Modifier
                        .size(48.dp)
                        .iosPressScale(enabled = hasAny, pressedScale = 0.90f) {
                            confirmBatchDelete = true
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = NotesGlyphs.Trash,
                            contentDescription = "حذف دسته‌ای",
                            tint = (if (hasAny) extra.red else MaterialTheme.colorScheme.onSurface).copy(alpha = iconAlpha),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // منوی Popover شیشه‌ای مورف‌شده از گوشه دکمه ...
        IosGlassPopoverMenu(
            expanded = showMoreMenu,
            transformOrigin = TransformOrigin(0.92f, 0f),
            onDismiss = { showMoreMenu = false },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 60.dp, end = 16.dp)
                .width(230.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                if (!isTrash && filtered.isNotEmpty()) {
                    BrowserPopoverRow("انتخاب یادداشت‌ها", Icons.Rounded.CheckCircle) {
                        showMoreMenu = false; selectMode = true; selectedUuids = emptySet()
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                }
                Text(
                    "مرتب‌سازی بر اساس",
                    fontFamily = Vazirmatn,
                    fontSize = 12.sp,
                    color = extra.mutedText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                NotesSortOrder.entries.forEach { so ->
                    BrowserPopoverTextRow(
                        label = so.label,
                        bold = sortOrder == so
                    ) { showMoreMenu = false; onSortOrderChange(so) }
                }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    "حالت نمایش",
                    fontFamily = Vazirmatn,
                    fontSize = 12.sp,
                    color = extra.mutedText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                NotesViewMode.entries.forEach { vm ->
                    BrowserPopoverTextRow(
                        label = vm.label,
                        bold = viewMode == vm
                    ) { showMoreMenu = false; onViewModeChange(vm) }
                }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                BrowserPopoverRow("پوشه جدید", NotesGlyphs.NewFolder) {
                    showMoreMenu = false; showNewFolderDialog = true
                }
                BrowserPopoverRow("همگام‌سازی ابری", Icons.Rounded.Cloud) {
                    showMoreMenu = false; onOpenCloudSheet()
                }
                BrowserPopoverRow("ایمپورت اپل / گوگل کیپ", Icons.Rounded.CloudDownload) {
                    showMoreMenu = false; onOpenImport()
                }
                BrowserPopoverRow("تنظیمات", Icons.Rounded.Settings) {
                    showMoreMenu = false; onOpenSettingsTab()
                }
            }
        }

        if (!showFoldersHub && !selectMode) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 28.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.weight(1f)) {
                    AppleGlassSearchBar(
                        query = query, onQueryChange = { query = it }, placeholder = "جستجو", cursorColor = yellow,
                        onFocusChange = { if (it) searching = true }
                    )
                }
                AnimatedContent(
                    targetState = searching,
                    transitionSpec = {
                        (fadeIn(tween(170)) + scaleIn(IosMotion.PopoverSpring, initialScale = 0.6f)) togetherWith (fadeOut(tween(110)) + scaleOut(tween(130), targetScale = 0.6f))
                    },
                    label = "composeOrClose"
                ) { inSearch ->
                    if (inSearch) {
                        GlassCircleIconBtn(icon = Icons.Rounded.Close, contentDescription = "بستن جستجو", size = 48.dp, onClick = { endSearch() })
                    } else if (selectedSmart != SmartCategory.TRASH) {
                        GlassCircleIconBtn(icon = NotesGlyphs.Compose, contentDescription = "یادداشت جدید", size = 48.dp, onClick = { onNewNote(selectedFolderUuid) })
                    }
                }
            }
        }

        foreverTarget?.let { target ->
            ConfirmDeleteDialog(
                title = "حذف دائمی",
                message = "این مورد برای همیشه حذف می‌شود و برگشت ندارد.",
                onConfirm = { foreverTarget = null; onDeleteForever(target) },
                onDismiss = { foreverTarget = null }
            )
        }
        if (confirmEmptyTrash) {
            ConfirmDeleteDialog(
                title = "خالی کردن حذف‌شده‌ها",
                message = "همه‌ی موارد حذف‌شده برای همیشه پاک می‌شوند و برگشت ندارند.",
                onConfirm = { confirmEmptyTrash = false; onEmptyTrash() },
                onDismiss = { confirmEmptyTrash = false }
            )
        }

        // منوی Haptic Touch (Peek & Pop) روی لمس طولانی
        NotePeekContextOverlay(
            note = peekNote,
            anchor = peekAnchor,
            row = { n -> AppleNoteListRow(n, isTrash = false, selectMode = false, selected = false, onClick = {}, onLongClick = {}, onRestore = {}, onDeleteForever = {}) },
            onDismiss = { peekNote = null },
            onOpen = { target ->
                peekNote = null
                onOpenNote(target.entry)
            },
            onShare = { target ->
                peekNote = null
                val txt = listOf(target.entry.title, target.entry.content).filter { it.isNotBlank() }.joinToString("\n")
                if (txt.isNotBlank()) {
                    if (target.entry.isLocked) onUnlockThen { PhoneUtils.shareText(context, txt) }
                    else PhoneUtils.shareText(context, txt)
                }
            },
            onMove = { target ->
                peekNote = null
                moveTargetUuids = listOf(target.entry.uuid)
            },
            onDelete = { target ->
                peekNote = null
                onDeleteNote(target.entry)
            },
            onTogglePin = { target ->
                peekNote = null
                onTogglePin(target.entry)
            },
            onToggleLock = { target ->
                peekNote = null
                onRequestToggleLock(target.entry, !target.entry.isLocked)
            },
            onDuplicate = { target ->
                peekNote = null
                if (target.entry.isLocked) onUnlockThen { onDuplicateNote(target.entry) }
                else onDuplicateNote(target.entry)
            }
        )
    }

    if (confirmBatchDelete) {
        AlertDialog(
            onDismissRequest = { confirmBatchDelete = false },
            title = { Text("حذف یادداشت‌ها") },
            text = { Text("${PersianDate.toPersianDigits(selectedUuids.size.toString())} یادداشت به حذف‌شده‌های اخیر منتقل می‌شود.") },
            confirmButton = {
                TextButton(enabled = selectedUuids.isNotEmpty(), onClick = {
                    onBatchDelete(selectedUuids)
                    confirmBatchDelete = false
                    finishSelection()
                }) { Text("حذف", color = extra.red) }
            },
            dismissButton = { TextButton(onClick = { confirmBatchDelete = false }) { Text("انصراف") } }
        )
    }

    deletingFolder?.let { folder ->
        AlertDialog(
            onDismissRequest = { deletingFolder = null },
            title = { Text("حذف پوشه") },
            text = { Text("پوشهٔ «${folder.name}» حذف می‌شود. یادداشت‌های آن در همه یادداشت‌ها باقی می‌مانند.") },
            confirmButton = { TextButton(onClick = { onDeleteFolder(folder.uuid); deletingFolder = null }) { Text("حذف", color = extra.red) } },
            dismissButton = { TextButton(onClick = { deletingFolder = null }) { Text("انصراف") } }
        )
    }

    // شیت انتقال به پوشه (برای Peek و Batch Select)
    moveTargetUuids?.let { uuids ->
        ModalBottomSheet(onDismissRequest = { moveTargetUuids = null }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                Text("انتقال به پوشه", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 10.dp))
                folders.forEach { f ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .iosPressClickable {
                                onMoveNotesToFolder(uuids, f.uuid)
                                moveTargetUuids = null
                                selectMode = false
                                selectedUuids = emptySet()
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(NotesGlyphs.Folder, contentDescription = null, tint = yellow)
                        Text(f.name, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        var name by remember { mutableStateOf("") }
        var colorIdx by remember { mutableStateOf(0) }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("پوشه جدید") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام پوشه") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AvatarPalette.take(6).forEachIndexed { idx, col ->
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(col.copy(alpha = if (colorIdx == idx) 1f else 0.35f))
                                    .clickable { colorIdx = idx }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { if (name.isNotBlank()) { onCreateFolder(name.trim(), colorIdx); showNewFolderDialog = false } }) { Text("ایجاد") }
            },
            dismissButton = { TextButton(onClick = { showNewFolderDialog = false }) { Text("انصراف") } }
        )
    }

    renamingFolder?.let { f ->
        var newName by remember(f.uuid) { mutableStateOf(f.name) }
        var newColor by remember(f.uuid) { mutableStateOf(f.colorIndex) }
        AlertDialog(
            onDismissRequest = { renamingFolder = null },
            title = { Text("ویرایش پوشه") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("نام پوشه") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Text("رنگ پوشه", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AvatarPalette.take(6).forEachIndexed { index, color ->
                            Box(Modifier.size(30.dp).clip(CircleShape)
                                .background(if (index == 0) yellow else color)
                                .iosPressScale { newColor = index }, contentAlignment = Alignment.Center) {
                                if (index == newColor) Icon(Icons.Rounded.Check, "رنگ انتخاب‌شده", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { if (newName.isNotBlank()) { onEditFolder(f.uuid, newName.trim(), newColor); renamingFolder = null } }) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { renamingFolder = null }) { Text("انصراف") } }
        )
    }

    if (showBatchTagDialog) {
        var newTag by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBatchTagDialog = false },
            title = { Text("افزودن برچسب (#)", fontFamily = Vazirmatn, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTag,
                        onValueChange = { newTag = it },
                        label = { Text("نام برچسب (مثلاً مهم، پروژه)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (allTags.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allTags.take(10)) { t ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(extra.searchBg)
                                        .iosPressClickable { newTag = t }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("#$t", fontFamily = Vazirmatn, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = newTag.trim().removePrefix("#").isNotBlank(),
                    onClick = {
                        val clean = newTag.trim().removePrefix("#").trim()
                        if (clean.isNotEmpty()) {
                            onBatchTag(selectedUuids, clean)
                            showBatchTagDialog = false
                            selectMode = false
                            selectedUuids = emptySet()
                        }
                    }
                ) { Text("افزودن", fontFamily = Vazirmatn) }
            },
            dismissButton = {
                TextButton(onClick = { showBatchTagDialog = false }) { Text("انصراف", fontFamily = Vazirmatn) }
            }
        )
    }
}

private fun isLinkedToContact(contactUuid: String): Boolean =
    contactUuid.isNotBlank() &&
        contactUuid != "standalone-notes" &&
        contactUuid != "apple-notes-import" &&
        contactUuid != "google-keep-import"

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoldersHubContent(
    notes: List<NoteWithMeta>,
    deletedCount: Int,
    folders: List<FolderEntity>,
    allTags: List<String>,
    stats: OverviewStats,
    isCloudConnected: Boolean,
    editingFolders: Boolean,
    collapsedFolders: Boolean,
    onToggleFoldersCollapse: () -> Unit,
    onToggleEditFolders: () -> Unit,
    onRenameFolderClick: (FolderEntity) -> Unit,
    onDeleteFolderClick: (FolderEntity) -> Unit,
    onSelectSmart: (SmartCategory) -> Unit,
    onSelectFolder: (String) -> Unit,
    onSelectTag: (String) -> Unit,
    onNewFolder: () -> Unit,
    onOpenCloudSheet: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenContactsTab: () -> Unit,
    onOpenOverviewTab: () -> Unit,
    onOpenSettingsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSarvakColors.current
    val yellow = extra.note
    var tagsCollapsed by remember { mutableStateOf(false) }
    val sharedCount = remember(notes) { notes.count { isLinkedToContact(it.entry.contactUuid) } }

    val folderListState = androidx.compose.foundation.lazy.rememberLazyListState()
    LazyColumn(
        state = folderListState,
        modifier = modifier.fillMaxSize().background(extra.groupedBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // هدر پوشه‌ها: دکمه دایره‌ای پوشه جدید + فاصله 10dp + دکمه کپسولی Edit (ارتفاع 40dp)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleIconBtn(
                    icon = Icons.Rounded.Cloud,
                    contentDescription = "ابر",
                    iconTint = if (isCloudConnected) extra.feedback else extra.action,
                    onClick = onOpenCloudSheet
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassCircleIconBtn(
                        icon = NotesGlyphs.NewFolder,
                        contentDescription = "پوشه جدید",
                        iconTint = MaterialTheme.colorScheme.onSurface,
                        onClick = onNewFolder
                    )
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(999.dp),
                        elevation = 5.dp,
                        modifier = Modifier
                            .height(44.dp)
                            .iosPressClickable(onClick = onToggleEditFolders)
                    ) {
                        Box(modifier = Modifier.height(44.dp).padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (editingFolders) "انجام شد" else "ویرایش",
                                fontFamily = Vazirmatn,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (editingFolders) extra.noteText else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                "پوشه‌ها",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.collapseTitle(folderListState, index = 1).padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        // کارت دوتایی بالای پوشه‌ها مطابق دقیق تصویر مرجع 5oloqr.png (Quick Notes + Shared)
        item {
            Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    BadgeHubRow(
                        icon = NotesGlyphs.People,
                        badgeBg = Color(0xFF007AFF),
                        label = "یادداشت‌های مخاطبان",
                        count = sharedCount,
                        onClick = { onSelectSmart(SmartCategory.SHARED) }
                    )
                }
            }
        }

        // بخش باز/بسته‌شونده همه پوشه‌ها (دقیقاً مطابق Apple Notes Folders و صفحه مخاطبان)
        item {
            CollapsibleSectionHeader(
                title = "همه پوشه‌ها",
                collapsed = collapsedFolders,
                onToggle = onToggleFoldersCollapse
            )
        }
        item {
            AnimatedVisibility(
                visible = !collapsedFolders,
                enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeIn(tween(160)),
                exit = shrinkVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeOut(tween(120))
            ) {
                Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        HubRow(
                            icon = NotesGlyphs.Folder,
                            iconTint = yellow,
                            label = "همه یادداشت‌ها",
                            count = notes.size,
                            onClick = { onSelectSmart(SmartCategory.ALL) }
                        )
                        if (folders.isNotEmpty()) HubDivider()
                        folders.forEachIndexed { idx, f ->
                            val cnt = notes.count { it.entry.folderUuid == f.uuid }
                            val isCustom = !f.uuid.startsWith("folder-")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .iosPressClickable(
                                        onLongClick = { onRenameFolderClick(f) }
                                    ) {
                                        if (editingFolders) onRenameFolderClick(f)
                                        else onSelectFolder(f.uuid)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(NotesGlyphs.Folder, contentDescription = null, tint = if (f.colorIndex == 0) yellow else AvatarPalette.getOrElse(f.colorIndex) { yellow }, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(f.name, fontFamily = Vazirmatn, fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                if (editingFolders) {
                                    Icon(NotesGlyphs.Compose, contentDescription = "تغییر نام", tint = yellow, modifier = Modifier.size(48.dp).clickable { onRenameFolderClick(f) }.padding(14.dp))
                                    if (isCustom) {
                                        Spacer(Modifier.width(12.dp))
                                        Icon(NotesGlyphs.Trash, contentDescription = "حذف پوشه", tint = extra.red, modifier = Modifier.size(48.dp).clickable { onDeleteFolderClick(f) }.padding(14.dp))
                                    }
                                } else {
                                    Text(PersianDate.toPersianDigits(cnt.toString()), fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.mutedText)
                                    Spacer(Modifier.width(6.dp))
                                    RowChevron(modifier = Modifier, tint = extra.mutedText.copy(alpha = 0.55f), size = 13.dp)
                                }
                            }
                            if (idx < folders.lastIndex) HubDivider()
                        }
                    }
                }
            }
        }

        // دسته‌های هوشمند (سنجاق‌شده، قفل‌شده، اقدامات، معاملات، عکس و ویس، پیامک، سطل زباله)
        item {
            val smartRows = SmartCategory.entries.filter { it != SmartCategory.ALL && it != SmartCategory.SHARED }
            Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    smartRows.forEachIndexed { idx, cat ->
                        val cnt = when (cat) {
                            SmartCategory.ALL -> notes.size
                            SmartCategory.SHARED -> sharedCount
                            SmartCategory.PINNED -> notes.count { it.entry.isPinned }
                            SmartCategory.LOCKED -> stats.lockedCount
                            SmartCategory.ACTIONS -> stats.openActionsCount
                            SmartCategory.DEALS -> stats.dealsCount
                            SmartCategory.MEDIA -> stats.mediaCount
                            SmartCategory.SMS -> stats.smsCount
                            SmartCategory.TRASH -> deletedCount
                        }
                        HubRow(
                            icon = cat.icon,
                            iconTint = if (cat == SmartCategory.TRASH) extra.red else yellow,
                            label = cat.label,
                            count = cnt,
                            onClick = { onSelectSmart(cat) }
                        )
                        if (idx < smartRows.lastIndex) HubDivider()
                    }
                }
            }
        }

        // بخش باز/بسته‌شونده برچسب‌ها (FlowRow داخل کارت سفید ۲۱dp مطابق دقیق تصویر 5oloqr.png)
        if (allTags.isNotEmpty()) {
            item {
                CollapsibleSectionHeader(
                    title = "برچسب‌ها",
                    collapsed = tagsCollapsed,
                    onToggle = { tagsCollapsed = !tagsCollapsed }
                )
            }
            item {
                AnimatedVisibility(
                    visible = !tagsCollapsed,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeIn(tween(160)),
                    exit = shrinkVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeOut(tween(120))
                ) {
                    Surface(
                        color = extra.cardBg,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FlowRow(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = extra.searchBg,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .iosPressClickable { onSelectSmart(SmartCategory.ALL) }
                            ) {
                                Text(
                                    text = "همه برچسب‌ها",
                                    fontFamily = Vazirmatn,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                            allTags.forEach { tag ->
                                Surface(
                                    color = extra.searchBg,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .iosPressClickable { onSelectTag(tag) }
                                ) {
                                    Text(
                                        text = "#$tag",
                                        fontFamily = Vazirmatn,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ابزار انتقال یادداشت‌ها
        item {
            Surface(color = extra.cardBg, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                HubRow(Icons.Rounded.CloudDownload, yellow, "ایمپورت اپل و گوگل کیپ", null, onOpenImport)
            }
        }
    }
}

@Composable
private fun BadgeHubRow(
    icon: ImageVector,
    badgeBg: Color,
    label: String,
    count: Int?,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            fontFamily = Vazirmatn,
            fontSize = 17.sp, lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (count != null) {
            Text(PersianDate.toPersianDigits(count.toString()), fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.mutedText)
            Spacer(Modifier.width(6.dp))
        }
        RowChevron(modifier = Modifier, tint = extra.mutedText.copy(alpha = 0.55f), size = 13.dp)
    }
}

@Composable
private fun HubRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    count: Int?,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(pressColor = rowPressColor(), onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            fontFamily = Vazirmatn,
            fontSize = 17.sp, lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (count != null) {
            Text(PersianDate.toPersianDigits(count.toString()), fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.mutedText)
            Spacer(Modifier.width(6.dp))
        }
        RowChevron(modifier = Modifier, tint = extra.mutedText.copy(alpha = 0.55f), size = 13.dp)
    }
}

@Composable
private fun HubDivider() {
    val extra = LocalSarvakColors.current
    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 50.dp))
}

@Composable
private fun CollapsibleSectionHeader(
    title: String,
    collapsed: Boolean,
    showChevron: Boolean = true,
    onToggle: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val rotation by animateFloatAsState(
        targetValue = if (collapsed) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 400f),
        label = "sectionChevron"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            )
            .padding(start = 4.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp), color = MaterialTheme.colorScheme.onSurface)
        if (showChevron || collapsed) Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = extra.mutedText,
            modifier = Modifier.size(21.dp).rotate(rotation)
        )
    }
}

@Composable
private fun LazyGroupedNoteRow(
    note: NoteWithMeta,
    isFirst: Boolean,
    isLast: Boolean,
    isTrash: Boolean,
    selectMode: Boolean,
    selected: Boolean,
    onToggleSelect: (String) -> Unit,
    onOpenNote: (EntryEntity) -> Unit,
    onLongClickNote: (NoteWithMeta, Rect?) -> Unit,
    onRestoreNote: (EntryEntity) -> Unit,
    onDeleteForever: (EntryEntity) -> Unit,
    swipeGroup: SwipeGroup,
    onTogglePin: (EntryEntity) -> Unit,
    onDeleteNote: (EntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSarvakColors.current
    val current by rememberUpdatedState(note)
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val canSwipe = !isTrash && !selectMode
    SwipeRow(
        key = note.entry.uuid,
        group = swipeGroup,
        modifier = modifier.fillMaxWidth().onGloballyPositioned { place[0] = it },
        shape = RoundedCornerShape(
            topStart = if (isFirst) 28.dp else 0.dp,
            topEnd = if (isFirst) 28.dp else 0.dp,
            bottomStart = if (isLast) 28.dp else 0.dp,
            bottomEnd = if (isLast) 28.dp else 0.dp
        ),
        cardColor = extra.cardBg,
        leading = if (canSwipe) SwipeAction(if (note.entry.isPinned) "لغو" else "سنجاق", Icons.Rounded.PushPin, extra.mediaOrange) { onTogglePin(current.entry) } else null,
        trailing = if (canSwipe) SwipeAction("حذف", Icons.Rounded.Delete, extra.red) { onDeleteNote(current.entry) } else null
    ) {
        AppleNoteListRow(
            note = note,
            isTrash = isTrash,
            selectMode = selectMode,
            selected = selected,
            onClick = {
                if (selectMode) onToggleSelect(note.entry.uuid)
                else if (!isTrash) onOpenNote(note.entry)
            },
            onLongClick = { onLongClickNote(note, place[0]?.takeIf { it.isAttached }?.boundsInRoot()) },
            onRestore = { onRestoreNote(note.entry) },
            onDeleteForever = { onDeleteForever(note.entry) }
        )
        if (!isLast) {
            HorizontalDivider(
                thickness = 0.75.dp,
                color = extra.hairline,
                modifier = Modifier.align(Alignment.BottomCenter).padding(start = if (selectMode) 62.dp else 28.dp, end = 16.dp)
            )
        }
    }
}

@Composable
private fun AppleNoteListRow(
    note: NoteWithMeta,
    isTrash: Boolean,
    selectMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val e = note.entry
    val secondary = listSecondary()
    val (title, preview) = remember(e.title, e.content, e.mediaType, e.amount, e.isLocked) {
        if (e.isLocked) "یادداشت قفل‌شده" to "محتوا محافظت شده است"
        else RichNoteUtils.extractTitleAndPreview(e)
    }
    val singleLinePreview = remember(preview) {
        val cleaned = preview.replace("\n", " ").replace(Regex("\\s+"), " ").trim()
        val hasLetterOrDigit = cleaned.any { it.isLetterOrDigit() }
        if (cleaned == "بدون متن اضافی" || !hasLetterOrDigit) "" else cleaned
    }
    val dateOrTime = remember(e.updatedAt) {
        val short = PersianDate.formatShortDate(e.updatedAt)
        if (short == "امروز") PersianDate.formatTime(e.updatedAt) else short
    }
    val localPath = e.mediaLocalPath
    val bitmap = remember(localPath, e.mediaType, e.isLocked) {
        if (!e.isLocked && e.mediaType == "image" && !localPath.isNullOrBlank() && File(localPath).exists()) {
            MediaUtils.loadBitmapThumbnail(localPath, 160)
        } else null
    }

    val isDark = extra.groupedBg == Color(0xFF000000)
    val rowBg = when {
        selectMode && selected -> if (isDark) Color(0xFF2C2C30) else Color(0xFFDCDCE2)
        e.bgColor != 0 -> noteTintColor(e.bgColor).copy(alpha = 0.42f)
        else -> Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(
                baseColor = rowBg,
                pressColor = rowPressColor(),
                onLongClick = onLongClick,
                onClick = onClick
            )
            .padding(start = 28.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        AnimatedVisibility(
            visible = selectMode,
            enter = expandHorizontally(spring(dampingRatio = 0.9f, stiffness = 420f)) + fadeIn(tween(160)),
            exit = shrinkHorizontally(spring(dampingRatio = 0.9f, stiffness = 420f)) + fadeOut(tween(120))
        ) {
            val fill by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.7f, stiffness = 600f), label = "pick")
            Box(
                Modifier.padding(end = 12.dp).size(23.dp).clip(CircleShape)
                    .background(extra.note.copy(alpha = fill.coerceIn(0f, 1f)))
                    .border(1.5.dp, if (selected) extra.note else Color(0xFFC2C2C6), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp).graphicsLayer { scaleX = fill; scaleY = fill; alpha = fill.coerceIn(0f, 1f) })
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (e.isLocked) Icon(NotesGlyphs.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(14.dp))
                Text(
                    text = title,
                    fontFamily = Vazirmatn,
                    fontSize = 17.sp, lineHeight = 23.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = secondary)) {
                        append(dateOrTime)
                        if (singleLinePreview.isNotEmpty()) {
                            append("  ")
                            append(singleLinePreview)
                        }
                    }
                },
                fontFamily = Vazirmatn,
                fontSize = 15.5.sp, lineHeight = 21.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (e.isLocked) Modifier.blur(4.dp) else Modifier
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = secondary, modifier = Modifier.size(17.dp))
                Text(
                    text = note.folderName.ifBlank { "یادداشت‌ها" },
                    fontFamily = Vazirmatn,
                    fontSize = 15.sp, lineHeight = 20.sp,
                    color = secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (e.mediaType == "audio" && !e.isLocked) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.Mic, contentDescription = null, tint = extra.mediaOrange, modifier = Modifier.size(13.dp))
                }
                if (e.type == EntryType.DEAL && e.amount != null) {
                    Spacer(Modifier.width(4.dp))
                    Text(PersianDate.formatMoney(e.amount), fontSize = 11.sp, color = extra.deal)
                }
            }
        }

        if (isTrash) {
            Row {
                Icon(Icons.Rounded.Restore, contentDescription = "بازیابی", tint = extra.feedback, modifier = Modifier.size(22.dp).clickable(onClick = onRestore))
                Spacer(Modifier.width(12.dp))
                Icon(Icons.Rounded.DeleteForever, contentDescription = "حذف دائم", tint = extra.red, modifier = Modifier.size(22.dp).clickable(onClick = onDeleteForever))
            }
        } else if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.padding(start = 12.dp).size(57.dp).clip(RoundedCornerShape(10.dp))
            )
        }
    }
}

@Composable
private fun CompactNoteItemRow(
    note: NoteWithMeta,
    isTrash: Boolean,
    selectMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val e = note.entry
    val (title, _) = remember(e.title, e.content, e.isLocked) {
        if (e.isLocked) "یادداشت قفل‌شده" to ""
        else RichNoteUtils.extractTitleAndPreview(e)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(onLongClick = onLongClick, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (selectMode) {
            Icon(
                if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) extra.note else extra.mutedText,
                modifier = Modifier.size(20.dp)
            )
        }
        if (e.isLocked) Icon(NotesGlyphs.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(14.dp))
        Text(
            text = title,
            fontFamily = Vazirmatn,
            fontSize = 17.sp, lineHeight = 24.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(PersianDate.formatShortDate(e.updatedAt), fontSize = 13.sp, color = extra.mutedText)
        if (isTrash) {
            Icon(Icons.Rounded.Restore, contentDescription = "بازیابی", tint = extra.feedback, modifier = Modifier.size(18.dp).clickable(onClick = onRestore))
            Icon(Icons.Rounded.DeleteForever, contentDescription = "حذف", tint = extra.red, modifier = Modifier.size(18.dp).clickable(onClick = onDeleteForever))
        }
    }
}

@Composable
private fun GalleryNoteTile(
    note: NoteWithMeta,
    isTrash: Boolean,
    selectMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSarvakColors.current
    val e = note.entry
    val (title, preview) = remember(e.title, e.content, e.mediaType, e.isLocked) {
        if (e.isLocked) "یادداشت قفل‌شده" to "محتوا محافظت شده است"
        else RichNoteUtils.extractTitleAndPreview(e)
    }
    val localPath = e.mediaLocalPath
    val bitmap = remember(localPath, e.mediaType, e.isLocked) {
        if (!e.isLocked && e.mediaType == "image" && !localPath.isNullOrBlank() && File(localPath).exists()) {
            MediaUtils.loadBitmapThumbnail(localPath, 300)
        } else null
    }
    Surface(
        color = if (e.bgColor == 0) extra.cardBg else noteTintColor(e.bgColor),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .height(168.dp)
            .clip(RoundedCornerShape(20.dp))
            .iosPressClickable(onLongClick = onLongClick, onClick = onClick)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(10.dp))
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (selectMode) {
                        Icon(
                            if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (selected) extra.note else extra.mutedText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(title, fontFamily = Vazirmatn, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    preview.replace("\n", " "),
                    fontFamily = Vazirmatn,
                    fontSize = 12.sp,
                    color = extra.mutedText,
                    maxLines = if (bitmap != null) 2 else 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (e.isLocked) Modifier.blur(4.dp) else Modifier
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(PersianDate.formatShortDate(e.updatedAt), fontSize = 12.sp, color = extra.mutedText)
                if (isTrash) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, tint = extra.feedback, modifier = Modifier.size(16.dp).clickable(onClick = onRestore))
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = extra.red, modifier = Modifier.size(16.dp).clickable(onClick = onDeleteForever))
                    }
                } else if (e.isLocked) {
                    Icon(NotesGlyphs.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(13.dp))
                }
            }
        }
    }
}

@Composable
private fun GlassCircleIconBtn(
    icon: ImageVector,
    contentDescription: String,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    size: androidx.compose.ui.unit.Dp = 45.dp,
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        shape = CircleShape,
        elevation = 5.dp,
        modifier = Modifier
            .size(size)
            .iosPressScale(pressedScale = 0.92f, onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = iconTint, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun BrowserPopoverRow(
    label: String,
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().iosPressClickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
    }
}

@Composable
private fun BrowserPopoverTextRow(label: String, bold: Boolean, onClick: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier.fillMaxWidth().iosPressClickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
            if (bold) Icon(Icons.Rounded.Check, contentDescription = null, tint = ink, modifier = Modifier.size(19.dp))
        }
        Text(text = label, fontSize = 16.sp, color = ink, maxLines = 1)
    }
}

@Composable
private fun BatchDockButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .iosPressClickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint.copy(alpha = if (enabled) 1f else 0.35f), modifier = Modifier.size(18.dp))
        Text(label, fontFamily = Vazirmatn, fontSize = 13.sp, color = tint.copy(alpha = if (enabled) 1f else 0.35f))
    }
}

private fun bucketLabelForDate(millis: Long): String {
    // روز تقویمی، نه ۲۴ ساعت: یادداشت دیشب «دیروز» است
    fun day(t: Long) = Math.floorDiv(t + java.util.TimeZone.getDefault().getOffset(t), 86_400_000L)
    val diffDays = (day(System.currentTimeMillis()) - day(millis)).coerceAtLeast(0L)
    return when {
        diffDays == 0L -> "امروز"
        diffDays == 1L -> "دیروز"
        diffDays <= 7L -> "۷ روز گذشته"
        diffDays <= 30L -> "۳۰ روز گذشته"
        else -> PersianDate.monthOrYearLabel(millis)
    }
}

/** رنگ خاکستری متن فرعی فهرست، مثل iOS. */
@Composable
private fun listSecondary(): Color =
    if (LocalSarvakColors.current.groupedBg == Color(0xFF000000)) Color(0xFF98989F) else Color(0xFF7C7C80)
