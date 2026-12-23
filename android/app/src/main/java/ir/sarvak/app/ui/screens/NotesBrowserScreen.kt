package ir.sarvak.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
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
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.noteTintColor
import ir.sarvak.app.ui.theme.AvatarPalette
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.RichNoteUtils
import java.io.File
import kotlin.math.abs

private enum class SmartCategory(val key: String, val label: String, val icon: ImageVector) {
    ALL("all", "همه یادداشت‌ها", Icons.Rounded.Description),
    PINNED("pinned", "سنجاق‌شده", Icons.Rounded.PushPin),
    LOCKED("locked", "قفل‌شده", Icons.Rounded.Lock),
    ACTIONS("actions", "اقدامات", Icons.Rounded.Checklist),
    DEALS("deals", "معاملات", Icons.Rounded.Paid),
    MEDIA("media", "عکس و ویس", Icons.Rounded.Photo),
    SMS("sms", "پیامک", Icons.Rounded.Sms),
    TRASH("trash", "حذف‌شده‌های اخیر", Icons.Rounded.Delete)
}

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
    onOpenImport: () -> Unit,
    onOpenCloudSheet: () -> Unit,
    onOpenContactsTab: () -> Unit,
    onOpenOverviewTab: () -> Unit,
    onOpenSettingsTab: () -> Unit,
    onTogglePin: (EntryEntity) -> Unit,
    onRestoreNote: (EntryEntity) -> Unit,
    onDeleteForever: (EntryEntity) -> Unit,
    onEmptyTrash: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)

    var showFoldersHub by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var selectedSmart by remember { mutableStateOf(SmartCategory.ALL) }
    var selectedFolderUuid by remember { mutableStateOf<String?>(null) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    val collapsedSections = remember { mutableStateMapOf<String, Boolean>() }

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
                return@filter e.title.lowercase().contains(q) || n.folderName.lowercase().contains(q)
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

    val headerTitle = when {
        showFoldersHub -> "پوشه‌ها"
        selectedFolderUuid != null -> folders.firstOrNull { it.uuid == selectedFolderUuid }?.name ?: "پوشه"
        selectedTag != null -> "#$selectedTag"
        selectedSmart == SmartCategory.ALL -> "یادداشت‌ها"
        else -> selectedSmart.label
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color.Black else Color(0xFFF5F5F7))
    ) {
        AnimatedContent(
            targetState = showFoldersHub,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally(tween(220)) { it / 3 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(tween(190)) { -it / 4 } + fadeOut(tween(140)))
                } else {
                    (slideInHorizontally(tween(220)) { -it / 3 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(tween(190)) { it / 4 } + fadeOut(tween(140)))
                }
            },
            label = "notesHubToggle"
        ) { inHub ->
            if (inHub) {
                FoldersHubContent(
                    notes = notes,
                    deletedCount = deletedNotes.size,
                    folders = folders,
                    allTags = allTags,
                    stats = stats,
                    isCloudConnected = isCloudConnected,
                    onSelectSmart = { cat ->
                        selectedFolderUuid = null
                        selectedTag = null
                        selectedSmart = cat
                        showFoldersHub = false
                    },
                    onSelectFolder = { fUuid ->
                        selectedTag = null
                        selectedFolderUuid = fUuid
                        showFoldersHub = false
                    },
                    onSelectTag = { tag ->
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
                // نمای اصلی لیست یادداشت‌ها دقیقاً مطابق اسکرین‌شات ۴!
                Column(modifier = Modifier.fillMaxSize()) {
                    // نوار بالا: دو دایره شیشه‌ای (< و ···) دقیقاً مطابق اسکرین‌شات ۴
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GlassCircleIconBtn(
                            icon = Icons.Rounded.ArrowBackIosNew,
                            contentDescription = "پوشه‌ها",
                            onClick = { showFoldersHub = true }
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            GlassCircleIconBtn(
                                icon = Icons.Rounded.Cloud,
                                contentDescription = "همگام‌سازی ابری",
                                iconTint = if (isCloudConnected) Color(0xFF34C759) else MaterialTheme.colorScheme.onSurface,
                                onClick = onOpenCloudSheet
                            )
                            Box {
                                GlassCircleIconBtn(
                                    icon = Icons.Rounded.MoreHoriz,
                                    contentDescription = "گزینه‌ها",
                                    onClick = { showMoreMenu = true }
                                )
                                DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                                    DropdownMenuItem(
                                        text = { Text("پوشه جدید") },
                                        leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null) },
                                        onClick = { showMoreMenu = false; showNewFolderDialog = true }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("ایمپورت اپل و گوگل کیپ") },
                                        leadingIcon = { Icon(Icons.Rounded.CloudDownload, contentDescription = null) },
                                        onClick = { showMoreMenu = false; onOpenImport() }
                                    )
                                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                                    NotesViewMode.entries.forEach { vm ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    (if (viewMode == vm) "✓ " else "") + vm.label,
                                                    fontWeight = if (viewMode == vm) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            onClick = { showMoreMenu = false; onViewModeChange(vm) }
                                        )
                                    }
                                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
                                    NotesSortOrder.entries.forEach { so ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    (if (sortOrder == so) "✓ " else "") + so.label,
                                                    fontWeight = if (sortOrder == so) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            onClick = { showMoreMenu = false; onSortOrderChange(so) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // محتوای اسکرول‌شونده: عنوان بزرگ + تعداد + بخش‌های باز/بسته‌شونده (Pinned / تاریخ)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
                        verticalArrangement = Arrangement.spacedBy(if (viewMode == NotesViewMode.COMPACT) 0.dp else 10.dp)
                    ) {
                        // تیتر بزرگ مطابق اسکرین‌شات ۴
                        item(key = "header") {
                            Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                                Text(
                                    text = headerTitle,
                                    fontFamily = Vazirmatn,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${PersianDate.toPersianDigits(filtered.size.toString())} یادداشت",
                                    fontFamily = Vazirmatn,
                                    fontSize = 14.sp,
                                    color = extra.mutedText
                                )
                                if (isTrash && deletedNotes.isNotEmpty()) {
                                    TextButton(
                                        onClick = onEmptyTrash,
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("خالی کردن سطل زباله", color = extra.red, fontSize = 13.sp)
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }

                        if (filtered.isEmpty()) {
                            item(key = "empty") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 80.dp, start = 20.dp, end = 20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (isTrash) "سطل زباله خالی است" else "یادداشتی پیدا نشد",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = if (isTrash) "موارد حذف‌شده اینجا نگهداری می‌شوند."
                                            else "با دکمه نوشتن در پایین، اولین یادداشت را بسازید یا از منوی بالا ایمپورت کنید.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = extra.mutedText
                                        )
                                    }
                                }
                            }
                        } else if (viewMode == NotesViewMode.GALLERY) {
                            val pairs = filtered.chunked(2)
                            items(count = pairs.size, key = { i -> "g_${pairs[i].first().entry.uuid}" }) { i ->
                                val row = pairs[i]
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    row.forEach { n ->
                                        GalleryNoteTile(
                                            note = n,
                                            isTrash = isTrash,
                                            onClick = { if (!isTrash) onOpenNote(n.entry) },
                                            onRestore = { onRestoreNote(n.entry) },
                                            onDeleteForever = { onDeleteForever(n.entry) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (row.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else if (viewMode == NotesViewMode.COMPACT) {
                            items(count = filtered.size, key = { i -> "c_${filtered[i].entry.uuid}" }) { i ->
                                val n = filtered[i]
                                val isFirst = i == 0
                                val isLast = i == filtered.lastIndex
                                Surface(
                                    color = if (n.entry.bgColor == 0) extra.cardBg else noteTintColor(n.entry.bgColor),
                                    shape = RoundedCornerShape(
                                        topStart = if (isFirst) 20.dp else 0.dp,
                                        topEnd = if (isFirst) 20.dp else 0.dp,
                                        bottomStart = if (isLast) 20.dp else 0.dp,
                                        bottomEnd = if (isLast) 20.dp else 0.dp
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        CompactNoteItemRow(
                                            note = n,
                                            isTrash = isTrash,
                                            onClick = { if (!isTrash) onOpenNote(n.entry) },
                                            onRestore = { onRestoreNote(n.entry) },
                                            onDeleteForever = { onDeleteForever(n.entry) }
                                        )
                                        if (!isLast) {
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = extra.hairline,
                                                modifier = Modifier.padding(horizontal = 18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // حالت LIST (دقیقاً مطابق اسکرین‌شات ۴) و GROUPED_DATE با بخش‌های باز/بسته‌شونده
                            val pinned = if (!isTrash) filtered.filter { it.entry.isPinned } else emptyList()
                            val unpinned = if (!isTrash) filtered.filter { !it.entry.isPinned } else filtered

                            if (pinned.isNotEmpty()) {
                                val secKey = "pinned"
                                val isCollapsed = collapsedSections[secKey] == true
                                item(key = "sh_$secKey") {
                                    CollapsibleSectionHeader(
                                        title = "سنجاق‌شده",
                                        collapsed = isCollapsed,
                                        onToggle = { collapsedSections[secKey] = !isCollapsed }
                                    )
                                }
                                if (!isCollapsed) {
                                    item(key = "sb_$secKey") {
                                        GroupedNotesCard(
                                            items = pinned,
                                            isTrash = isTrash,
                                            onOpenNote = onOpenNote,
                                            onRestoreNote = onRestoreNote,
                                            onDeleteForever = onDeleteForever
                                        )
                                    }
                                }
                            }

                            if (unpinned.isNotEmpty()) {
                                val groups: List<Pair<String, List<NoteWithMeta>>> = if (viewMode == NotesViewMode.GROUPED_DATE) {
                                    unpinned.groupBy { bucketLabelForDate(it.entry.updatedAt) }.toList()
                                } else {
                                    val title = if (pinned.isNotEmpty()) "یادداشت‌ها" else ""
                                    listOf(title to unpinned)
                                }
                                groups.forEach { (label, groupItems) ->
                                    val gKey = "grp_$label"
                                    val isCollapsed = collapsedSections[gKey] == true
                                    if (label.isNotEmpty()) {
                                        item(key = "sh_$gKey") {
                                            CollapsibleSectionHeader(
                                                title = label,
                                                collapsed = isCollapsed,
                                                onToggle = { collapsedSections[gKey] = !isCollapsed }
                                            )
                                        }
                                    }
                                    if (!isCollapsed) {
                                        item(key = "sb_$gKey") {
                                            GroupedNotesCard(
                                                items = groupItems,
                                                isTrash = isTrash,
                                                onOpenNote = onOpenNote,
                                                onRestoreNote = onRestoreNote,
                                                onDeleteForever = onDeleteForever
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // نوار شناور پایین: جستجو + دکمه دایره‌ای ایجاد یادداشت (دقیقاً مطابق اسکرین‌شات ۴!)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(28.dp),
                elevation = 12.dp,
                alphaLight = 0.88f,
                alphaDark = 0.82f,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = extra.mutedText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "جستجو",
                                fontFamily = Vazirmatn,
                                fontSize = 15.5.sp,
                                color = extra.mutedText
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = {
                                query = it
                                if (showFoldersHub && it.isNotEmpty()) showFoldersHub = false
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(Color(0xFFE5B400)),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "پاک کردن",
                            tint = extra.mutedText,
                            modifier = Modifier.size(18.dp).clickable { query = "" }
                        )
                    }
                }
            }

            // دکمه دایره‌ای ایجاد یادداشت جدید (مطابق دقیق اسکرین‌شات ۴!)
            LiquidGlassSurface(
                shape = CircleShape,
                elevation = 12.dp,
                alphaLight = 0.90f,
                alphaDark = 0.84f,
                modifier = Modifier
                    .size(50.dp)
                    .clickable { onNewNote(selectedFolderUuid) }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "یادداشت جدید",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(25.dp)
                    )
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
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("نام پوشه") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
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
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onCreateFolder(name.trim(), colorIdx)
                            showNewFolderDialog = false
                        }
                    }
                ) { Text("ایجاد") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun FoldersHubContent(
    notes: List<NoteWithMeta>,
    deletedCount: Int,
    folders: List<FolderEntity>,
    allTags: List<String>,
    stats: OverviewStats,
    isCloudConnected: Boolean,
    onSelectSmart: (SmartCategory) -> Unit,
    onSelectFolder: (String) -> Unit,
    onSelectTag: (String) -> Unit,
    onNewFolder: () -> Unit,
    onOpenCloudSheet: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenContactsTab: () -> Unit,
    onOpenOverviewTab: () -> Unit,
    onOpenSettingsTab: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val yellow = Color(0xFFE5B400)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "پوشه‌ها",
                    fontFamily = Vazirmatn,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassCircleIconBtn(
                        icon = Icons.Rounded.CreateNewFolder,
                        contentDescription = "پوشه جدید",
                        iconTint = yellow,
                        onClick = onNewFolder
                    )
                    GlassCircleIconBtn(
                        icon = Icons.Rounded.Cloud,
                        contentDescription = "فضای ابری",
                        iconTint = if (isCloudConnected) Color(0xFF34C759) else Color(0xFF007AFF),
                        onClick = onOpenCloudSheet
                    )
                }
            }
        }

        // دسترسی سریع به بخش‌های اصلی سروک (مخاطبان / پیگیری‌ها / ایمپورت / تنظیمات)
        item {
            Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    HubRow(Icons.Rounded.People, Color(0xFF007AFF), "مخاطبان", stats.contactsCount, onOpenContactsTab)
                    HubDivider()
                    HubRow(Icons.Rounded.Checklist, Color(0xFF34C759), "پیگیری‌ها و معاملات", stats.openActionsCount, onOpenOverviewTab)
                    HubDivider()
                    HubRow(Icons.Rounded.CloudDownload, yellow, "ایمپورت اپل و گوگل کیپ", null, onOpenImport)
                    HubDivider()
                    HubRow(
                        Icons.Rounded.Cloud,
                        if (isCloudConnected) Color(0xFF34C759) else Color(0xFF7B61FF),
                        if (isCloudConnected) "فضای ابری (متصل)" else "ورود و همگام‌سازی ابری",
                        null,
                        onOpenCloudSheet
                    )
                    HubDivider()
                    HubRow(Icons.Rounded.Settings, Color(0xFF8E8E93), "تنظیمات", null, onOpenSettingsTab)
                }
            }
        }

        // دسته‌های هوشمند یادداشت‌ها
        item {
            Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    SmartCategory.entries.forEachIndexed { idx, cat ->
                        val cnt = when (cat) {
                            SmartCategory.ALL -> notes.size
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
                        if (idx < SmartCategory.entries.lastIndex) HubDivider()
                    }
                }
            }
        }

        // پوشه‌های کاربر
        if (folders.isNotEmpty()) {
            item {
                Text(
                    "پوشه‌های من",
                    fontFamily = Vazirmatn,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
            item {
                Surface(color = extra.cardBg, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        folders.forEachIndexed { idx, f ->
                            val cnt = notes.count { it.entry.folderUuid == f.uuid }
                            val col = AvatarPalette[abs(f.colorIndex) % AvatarPalette.size]
                            HubRow(Icons.Rounded.Folder, col, f.name, cnt) { onSelectFolder(f.uuid) }
                            if (idx < folders.lastIndex) HubDivider()
                        }
                    }
                }
            }
        }

        // هشتگ‌ها
        if (allTags.isNotEmpty()) {
            item {
                Text(
                    "برچسب‌ها",
                    fontFamily = Vazirmatn,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allTags) { tag ->
                        Surface(
                            color = extra.cardBg,
                            shape = RoundedCornerShape(99.dp),
                            modifier = Modifier.clickable { onSelectTag(tag) }
                        ) {
                            Text(
                                text = "#$tag",
                                fontFamily = Vazirmatn,
                                fontSize = 13.sp,
                                color = yellow,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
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
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            fontFamily = Vazirmatn,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (count != null) {
            Text(
                text = PersianDate.toPersianDigits(count.toString()),
                fontFamily = Vazirmatn,
                fontSize = 14.sp,
                color = extra.mutedText
            )
            Spacer(Modifier.width(6.dp))
        }
        Icon(
            Icons.AutoMirrored.Rounded.ArrowForwardIos,
            contentDescription = null,
            tint = extra.mutedText.copy(alpha = 0.6f),
            modifier = Modifier.size(13.dp)
        )
    }
}

@Composable
private fun HubDivider() {
    val extra = LocalSarvakColors.current
    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 48.dp))
}

@Composable
private fun CollapsibleSectionHeader(
    title: String,
    collapsed: Boolean,
    onToggle: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val rotation by animateFloatAsState(if (collapsed) 90f else 0f, tween(180), label = "chev")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontFamily = Vazirmatn,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = extra.mutedText,
            modifier = Modifier.size(22.dp).rotate(rotation)
        )
    }
}

@Composable
private fun GroupedNotesCard(
    items: List<NoteWithMeta>,
    isTrash: Boolean,
    onOpenNote: (EntryEntity) -> Unit,
    onRestoreNote: (EntryEntity) -> Unit,
    onDeleteForever: (EntryEntity) -> Unit
) {
    val extra = LocalSarvakColors.current
    Surface(
        color = extra.cardBg,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            items.forEachIndexed { idx, n ->
                AppleNoteListRow(
                    note = n,
                    isTrash = isTrash,
                    onClick = { if (!isTrash) onOpenNote(n.entry) },
                    onRestore = { onRestoreNote(n.entry) },
                    onDeleteForever = { onDeleteForever(n.entry) }
                )
                if (idx < items.lastIndex) {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = extra.hairline,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AppleNoteListRow(
    note: NoteWithMeta,
    isTrash: Boolean,
    onClick: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val e = note.entry
    val (title, preview) = remember(e.title, e.content, e.mediaType, e.amount, e.isLocked) {
        if (e.isLocked) (e.title.ifBlank { "یادداشت قفل‌شده" }) to "محتوا محافظت شده است"
        else RichNoteUtils.extractTitleAndPreview(e)
    }
    val singleLinePreview = preview.replace("\n", " ").trim()
    val hasImageThumb = !e.isLocked && e.mediaType == "image" && !e.mediaLocalPath.isNullOrBlank()
    val bitmap = remember(e.mediaLocalPath, hasImageThumb) {
        if (hasImageThumb && e.mediaLocalPath != null && File(e.mediaLocalPath).exists()) {
            MediaUtils.loadBitmapThumbnail(e.mediaLocalPath, 160)
        } else null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (e.bgColor != 0) Modifier.background(noteTintColor(e.bgColor).copy(alpha = 0.45f)) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                if (e.isLocked) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFE5B400), modifier = Modifier.size(14.dp))
                }
                Text(
                    text = title,
                    fontFamily = Vazirmatn,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = extra.mutedText, fontWeight = FontWeight.Normal)) {
                        append(PersianDate.formatTime(e.updatedAt))
                        append("  ")
                    }
                    withStyle(SpanStyle(color = extra.mutedText)) {
                        append(singleLinePreview)
                    }
                },
                fontFamily = Vazirmatn,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    tint = extra.mutedText.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = note.folderName.ifBlank { "یادداشت‌ها" },
                    fontFamily = Vazirmatn,
                    fontSize = 12.sp,
                    color = extra.mutedText.copy(alpha = 0.9f),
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
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }
    }
}

@Composable
private fun CompactNoteItemRow(
    note: NoteWithMeta,
    isTrash: Boolean,
    onClick: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val e = note.entry
    val (title, _) = remember(e.title, e.content, e.isLocked) {
        if (e.isLocked) (e.title.ifBlank { "یادداشت قفل‌شده" }) to ""
        else RichNoteUtils.extractTitleAndPreview(e)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (e.isLocked) Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFE5B400), modifier = Modifier.size(14.dp))
        Text(
            text = title,
            fontFamily = Vazirmatn,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(PersianDate.formatShortDate(e.updatedAt), fontSize = 12.sp, color = extra.mutedText)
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
    onClick: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSarvakColors.current
    val e = note.entry
    val (title, preview) = remember(e.title, e.content, e.mediaType, e.isLocked) {
        if (e.isLocked) (e.title.ifBlank { "یادداشت قفل‌شده" }) to "محتوا محافظت شده است"
        else RichNoteUtils.extractTitleAndPreview(e)
    }
    val bitmap = remember(e.mediaLocalPath, e.isLocked) {
        if (!e.isLocked && e.mediaType == "image" && !e.mediaLocalPath.isNullOrBlank() && File(e.mediaLocalPath).exists()) {
            MediaUtils.loadBitmapThumbnail(e.mediaLocalPath, 300)
        } else null
    }
    Surface(
        color = if (e.bgColor == 0) extra.cardBg else noteTintColor(e.bgColor),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.height(168.dp).clickable(onClick = onClick)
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
                Text(title, fontFamily = Vazirmatn, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    preview.replace("\n", " "),
                    fontFamily = Vazirmatn,
                    fontSize = 12.sp,
                    color = extra.mutedText,
                    maxLines = if (bitmap != null) 2 else 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(PersianDate.formatShortDate(e.updatedAt), fontSize = 11.sp, color = extra.mutedText)
                if (isTrash) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, tint = extra.feedback, modifier = Modifier.size(16.dp).clickable(onClick = onRestore))
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = extra.red, modifier = Modifier.size(16.dp).clickable(onClick = onDeleteForever))
                    }
                } else if (e.isLocked) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color(0xFFE5B400), modifier = Modifier.size(13.dp))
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
    onClick: () -> Unit
) {
    LiquidGlassSurface(
        shape = CircleShape,
        elevation = 6.dp,
        alphaLight = 0.92f,
        alphaDark = 0.85f,
        modifier = Modifier
            .size(42.dp)
            .clickable(onClick = onClick)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = iconTint, modifier = Modifier.size(19.dp))
        }
    }
}

private fun bucketLabelForDate(millis: Long): String {
    val diffDays = ((System.currentTimeMillis() - millis) / 86_400_000L).coerceAtLeast(0L)
    return when {
        diffDays == 0L -> "امروز"
        diffDays == 1L -> "دیروز"
        diffDays <= 7L -> "۷ روز گذشته"
        diffDays <= 30L -> "۳۰ روز گذشته"
        else -> PersianDate.formatShortDate(millis)
    }
}
