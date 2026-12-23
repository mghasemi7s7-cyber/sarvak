package ir.sarvak.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.FolderEntity
import ir.sarvak.app.data.model.NoteWithMeta
import ir.sarvak.app.data.model.NotesSortOrder
import ir.sarvak.app.data.model.NotesViewMode
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.SmallBadge
import ir.sarvak.app.ui.components.noteTintColor
import ir.sarvak.app.ui.theme.AvatarPalette
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.RichNoteUtils
import kotlin.math.abs

private enum class SmartCategory(val key: String, val label: String) {
    ALL("all", "همه"),
    PINNED("pinned", "سنجاق‌شده"),
    LOCKED("locked", "قفل‌شده"),
    ACTIONS("actions", "اقدامات"),
    DEALS("deals", "معاملات"),
    MEDIA("media", "عکس و ویس"),
    SMS("sms", "پیامک"),
    TRASH("trash", "حذف‌شده‌ها")
}

@Composable
fun NotesBrowserScreen(
    notes: List<NoteWithMeta>,
    deletedNotes: List<NoteWithMeta>,
    folders: List<FolderEntity>,
    stats: OverviewStats,
    viewMode: NotesViewMode,
    sortOrder: NotesSortOrder,
    onViewModeChange: (NotesViewMode) -> Unit,
    onSortOrderChange: (NotesSortOrder) -> Unit,
    onOpenNote: (EntryEntity) -> Unit,
    onNewNote: (folderUuid: String?) -> Unit,
    onCreateFolder: (name: String, colorIndex: Int) -> Unit,
    onOpenImport: () -> Unit,
    onTogglePin: (EntryEntity) -> Unit,
    onRestoreNote: (EntryEntity) -> Unit,
    onDeleteForever: (EntryEntity) -> Unit,
    onEmptyTrash: () -> Unit
) {
    val extra = LocalSarvakColors.current
    var query by remember { mutableStateOf("") }
    var selectedSmart by remember { mutableStateOf(SmartCategory.ALL) }
    var selectedFolderUuid by remember { mutableStateOf<String?>(null) }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var showViewMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }

    val allTags = remember(notes) {
        notes.flatMap { it.entry.tagsCsv.split(",") }
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(20)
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

        val sorted = when (sortOrder) {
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
        sorted
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // نوار بالای شیشه‌ای با عنوان بزرگ شبیه Apple Notes iOS 26
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        selectedFolderUuid != null -> folders.firstOrNull { it.uuid == selectedFolderUuid }?.name ?: "پوشه"
                        selectedTag != null -> "#$selectedTag"
                        else -> if (selectedSmart == SmartCategory.ALL) "یادداشت‌ها" else selectedSmart.label
                    },
                    style = MaterialTheme.typography.displaySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${PersianDate.toPersianDigits(filtered.size.toString())} مورد · ${viewMode.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.mutedText
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenImport) {
                    Icon(Icons.Rounded.CloudDownload, contentDescription = "ایمپورت", tint = extra.note)
                }
                IconButton(onClick = { showNewFolderDialog = true }) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = "پوشه جدید", tint = extra.note)
                }
                Box {
                    IconButton(onClick = { showViewMenu = true }) {
                        Icon(
                            imageVector = when (viewMode) {
                                NotesViewMode.LIST -> Icons.Rounded.ViewAgenda
                                NotesViewMode.COMPACT -> Icons.Rounded.ViewList
                                NotesViewMode.GALLERY -> Icons.Rounded.GridView
                                NotesViewMode.GROUPED_DATE -> Icons.Rounded.ViewModule
                            },
                            contentDescription = "حالت نمایش",
                            tint = extra.note
                        )
                    }
                    DropdownMenu(expanded = showViewMenu, onDismissRequest = { showViewMenu = false }) {
                        NotesViewMode.entries.forEach { vm ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = (if (viewMode == vm) "✓ " else "") + vm.label,
                                        fontWeight = if (viewMode == vm) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = { showViewMenu = false; onViewModeChange(vm) }
                            )
                        }
                    }
                }
                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Rounded.Sort, contentDescription = "مرتب‌سازی", tint = extra.note)
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        NotesSortOrder.entries.forEach { so ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = (if (sortOrder == so) "✓ " else "") + so.label,
                                        fontWeight = if (sortOrder == so) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = { showSortMenu = false; onSortOrderChange(so) }
                            )
                        }
                    }
                }
            }
        }

        // نوار جستجوی شیشه‌ای
        LiquidGlassSurface(
            shape = RoundedCornerShape(14.dp),
            elevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .height(40.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text("جستجو در عنوان، متن، تگ و پوشه...", style = MaterialTheme.typography.bodyMedium, color = extra.mutedText)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(extra.note),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "پاک کردن",
                        tint = extra.mutedText,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { query = "" }
                    )
                }
            }
        }

        // دسته‌های هوشمند (Smart Categories)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(SmartCategory.entries) { cat ->
                val cnt = when (cat) {
                    SmartCategory.ALL -> notes.size
                    SmartCategory.PINNED -> notes.count { it.entry.isPinned }
                    SmartCategory.LOCKED -> stats.lockedCount
                    SmartCategory.ACTIONS -> stats.openActionsCount
                    SmartCategory.DEALS -> stats.dealsCount
                    SmartCategory.MEDIA -> stats.mediaCount
                    SmartCategory.SMS -> stats.smsCount
                    SmartCategory.TRASH -> stats.trashCount
                }
                val selected = selectedFolderUuid == null && selectedTag == null && selectedSmart == cat
                FilterChip(
                    selected = selected,
                    onClick = {
                        selectedFolderUuid = null
                        selectedTag = null
                        selectedSmart = cat
                    },
                    label = {
                        Text(
                            text = if (cnt > 0) "${cat.label} (${PersianDate.toPersianDigits(cnt.toString())})" else cat.label,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
        }

        // پوشه‌های سفارشی (Folders)
        if (folders.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(folders, key = { it.uuid }) { f ->
                    val cnt = notes.count { it.entry.folderUuid == f.uuid }
                    val col = AvatarPalette[abs(f.colorIndex) % AvatarPalette.size]
                    val active = selectedFolderUuid == f.uuid
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(99.dp),
                        elevation = if (active) 5.dp else 1.dp,
                        modifier = Modifier.clickable {
                            selectedFolderUuid = if (active) null else f.uuid
                            selectedTag = null
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .background(if (active) col.copy(alpha = 0.2f) else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Folder, contentDescription = null, tint = col, modifier = Modifier.size(15.dp))
                            Text(
                                text = if (cnt > 0) "${f.name} · ${PersianDate.toPersianDigits(cnt.toString())}" else f.name,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // تگ‌های استخراج‌شده (#هشتگ — شامل برچسب‌های ایمپورت‌شده گوگل کیپ)
        if (allTags.isNotEmpty() && !isTrash) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(allTags) { tag ->
                    val active = selectedTag == tag
                    Surface(
                        color = if (active) extra.note else extra.noteSoft,
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier.clickable {
                            selectedTag = if (active) null else tag
                        }
                    ) {
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else extra.note,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        if (isTrash && deletedNotes.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("حذف‌شده‌های اخیر (قابل بازیابی)", style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                TextButton(onClick = onEmptyTrash) {
                    Text("خالی کردن سطل", color = extra.red, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // بدنه اصلی با انیمیشن تغییر بین ۴ حالت نمایش
        AnimatedContent(
            targetState = viewMode,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            modifier = Modifier.weight(1f),
            label = "notesViewSwitch"
        ) { mode ->
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isTrash) "سطل زباله خالی است" else "یادداشتی در این بخش نیست",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (isTrash) "موارد حذف‌شده اینجا نگه داشته می‌شوند تا هر زمان خواستید بازیابی کنید."
                            else "با دکمه + پایین یادداشت جدید بسازید یا از آیکون بالای صفحه یادداشت‌های اپل و گوگل کیپ را وارد کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(if (mode == NotesViewMode.COMPACT) 0.dp else 10.dp)
                ) {
                    when (mode) {
                        NotesViewMode.GALLERY -> {
                            val pairs = filtered.chunked(2)
                            items(count = pairs.size, key = { i -> "g_${pairs[i].first().entry.uuid}" }) { i ->
                                val row = pairs[i]
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    row.forEach { n ->
                                        AppleGalleryNoteTile(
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
                        }

                        NotesViewMode.COMPACT -> {
                            items(count = filtered.size, key = { i -> "c_${filtered[i].entry.uuid}" }) { i ->
                                val n = filtered[i]
                                val isFirst = i == 0
                                val isLast = i == filtered.lastIndex
                                Surface(
                                    color = noteTintColor(n.entry.bgColor),
                                    shape = RoundedCornerShape(
                                        topStart = if (isFirst) 16.dp else 0.dp,
                                        topEnd = if (isFirst) 16.dp else 0.dp,
                                        bottomStart = if (isLast) 16.dp else 0.dp,
                                        bottomEnd = if (isLast) 16.dp else 0.dp
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        CompactNoteRow(
                                            note = n,
                                            isTrash = isTrash,
                                            onClick = { if (!isTrash) onOpenNote(n.entry) },
                                            onRestore = { onRestoreNote(n.entry) },
                                            onDeleteForever = { onDeleteForever(n.entry) }
                                        )
                                        if (!isLast) HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 16.dp))
                                    }
                                }
                            }
                        }

                        NotesViewMode.GROUPED_DATE -> {
                            val grouped = filtered.groupBy { PersianDate.formatShortDate(it.entry.updatedAt) }
                            grouped.forEach { (dateLabel, groupItems) ->
                                item(key = "dh_$dateLabel") {
                                    Text(
                                        text = dateLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = extra.note,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                    )
                                }
                                items(count = groupItems.size, key = { i -> "d_${groupItems[i].entry.uuid}" }) { i ->
                                    StandardNoteCard(
                                        note = groupItems[i],
                                        isTrash = isTrash,
                                        onClick = { if (!isTrash) onOpenNote(groupItems[i].entry) },
                                        onTogglePin = { onTogglePin(groupItems[i].entry) },
                                        onRestore = { onRestoreNote(groupItems[i].entry) },
                                        onDeleteForever = { onDeleteForever(groupItems[i].entry) }
                                    )
                                }
                            }
                        }

                        NotesViewMode.LIST -> {
                            items(count = filtered.size, key = { i -> "l_${filtered[i].entry.uuid}" }) { i ->
                                StandardNoteCard(
                                    note = filtered[i],
                                    isTrash = isTrash,
                                    onClick = { if (!isTrash) onOpenNote(filtered[i].entry) },
                                    onTogglePin = { onTogglePin(filtered[i].entry) },
                                    onRestore = { onRestoreNote(filtered[i].entry) },
                                    onDeleteForever = { onDeleteForever(filtered[i].entry) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        var fName by remember { mutableStateOf("") }
        var fColor by remember { mutableStateOf(0) }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("پوشه جدید") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = fName,
                        onValueChange = { fName = it },
                        label = { Text("نام پوشه (مثلاً: مشتریان مهم)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AvatarPalette.take(6).forEachIndexed { idx, col ->
                            Box(
                                modifier = Modifier
                                    .size(if (fColor == idx) 30.dp else 24.dp)
                                    .clip(CircleShape)
                                    .background(col)
                                    .clickable { fColor = idx }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateFolder(fName.trim(), fColor)
                        showNewFolderDialog = false
                    },
                    enabled = fName.isNotBlank()
                ) { Text("ساخت پوشه") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun StandardNoteCard(
    note: NoteWithMeta,
    isTrash: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val e = note.entry
    val (title, preview) = remember(e.title, e.content, e.isLocked) {
        RichNoteUtils.extractTitleAndPreview(e)
    }
    val (chkDone, chkTotal) = remember(e.content) { RichNoteUtils.checklistStats(e.content) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = noteTintColor(e.bgColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 12.dp)) {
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
                    if (e.isPinned) Icon(Icons.Rounded.PushPin, contentDescription = null, tint = extra.note, modifier = Modifier.size(14.dp))
                    if (e.isLocked) Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(14.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = PersianDate.formatShortDate(e.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = extra.mutedText
                )
            }

            Spacer(Modifier.height(4.dp))

            if (e.isLocked) {
                Text(
                    text = "🔒 محتوای این یادداشت قفل شده است — برای مشاهده ضربه بزنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.mutedText
                )
            } else {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (note.folderName.isNotBlank()) {
                    SmallBadge(note.folderName, extra.noteSoft, extra.note)
                }
                if (note.contactName.isNotBlank() && note.contactName != "یادداشت‌های گوگل (Keep)" && note.contactName != "یادداشت‌های اپل (iCloud)") {
                    SmallBadge(note.contactName, extra.searchBg, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
                }
                if (!e.isLocked && chkTotal > 0) {
                    SmallBadge(
                        "☑ ${PersianDate.toPersianDigits("$chkDone/$chkTotal")}",
                        extra.feedbackSoft,
                        extra.feedback
                    )
                }
                if (e.amount != null && !e.isLocked) {
                    SmallBadge(PersianDate.formatMoney(e.amount), extra.dealSoft, extra.deal)
                }
                if (e.mediaType == "image") Icon(Icons.Rounded.Photo, contentDescription = null, tint = extra.mediaOrange, modifier = Modifier.size(15.dp))
                if (e.mediaType == "audio") Icon(Icons.Rounded.Mic, contentDescription = null, tint = extra.mediaOrange, modifier = Modifier.size(15.dp))
                if (e.sentViaSms) Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms, modifier = Modifier.size(14.dp))

                Spacer(Modifier.weight(1f))
                if (isTrash) {
                    IconButton(onClick = onRestore, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.Restore, contentDescription = "بازیابی", tint = extra.feedback, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDeleteForever, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = "حذف همیشگی", tint = extra.red, modifier = Modifier.size(18.dp))
                    }
                } else {
                    IconButton(onClick = onTogglePin, modifier = Modifier.size(24.dp)) {
                        Icon(
                            Icons.Rounded.PushPin,
                            contentDescription = "سنجاق",
                            tint = if (e.isPinned) extra.note else extra.mutedText.copy(alpha = 0.45f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactNoteRow(
    note: NoteWithMeta,
    isTrash: Boolean,
    onClick: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val e = note.entry
    val (title, _) = remember(e.title, e.content, e.isLocked) { RichNoteUtils.extractTitleAndPreview(e) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (e.isLocked) Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(15.dp))
        else if (e.isPinned) Icon(Icons.Rounded.PushPin, contentDescription = null, tint = extra.note, modifier = Modifier.size(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (isTrash) {
            Icon(Icons.Rounded.Restore, contentDescription = "بازیابی", tint = extra.feedback, modifier = Modifier.size(18.dp).clickable(onClick = onRestore))
            Icon(Icons.Rounded.DeleteForever, contentDescription = "حذف", tint = extra.red, modifier = Modifier.size(18.dp).clickable(onClick = onDeleteForever))
        } else {
            Text(
                text = PersianDate.formatShortDate(e.updatedAt),
                style = MaterialTheme.typography.labelSmall,
                color = extra.mutedText
            )
        }
    }
}

@Composable
private fun AppleGalleryNoteTile(
    note: NoteWithMeta,
    isTrash: Boolean,
    onClick: () -> Unit,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSarvakColors.current
    val e = note.entry
    val (title, preview) = remember(e.title, e.content, e.isLocked) { RichNoteUtils.extractTitleAndPreview(e) }

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = noteTintColor(e.bgColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .clickable(onClick = onClick)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (e.isLocked) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = extra.note, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.height(6.dp))
                            Text("قفل‌شده", style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                        }
                    }
                } else {
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isTrash) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, tint = extra.feedback, modifier = Modifier.size(18.dp).clickable(onClick = onRestore))
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = extra.red, modifier = Modifier.size(18.dp).clickable(onClick = onDeleteForever))
                        }
                    } else if (e.mediaType == "audio" || e.mediaType == "image" || e.amount != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (e.mediaType == "audio") Icon(Icons.Rounded.Mic, contentDescription = null, tint = extra.mediaOrange, modifier = Modifier.size(14.dp))
                            if (e.mediaType == "image") Icon(Icons.Rounded.Photo, contentDescription = null, tint = extra.mediaOrange, modifier = Modifier.size(14.dp))
                            if (e.amount != null) Icon(Icons.Rounded.Paid, contentDescription = null, tint = extra.deal, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(text = title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            text = note.folderName.ifBlank { PersianDate.formatShortDate(e.updatedAt) },
            style = MaterialTheme.typography.labelSmall,
            color = extra.mutedText,
            maxLines = 1
        )
    }
}
