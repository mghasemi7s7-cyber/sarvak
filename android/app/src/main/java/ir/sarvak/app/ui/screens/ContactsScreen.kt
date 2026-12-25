package ir.sarvak.app.ui.screens

import androidx.compose.material.icons.outlined.LockOpen
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.ui.components.HubSectionHeader
import ir.sarvak.app.ui.components.HubTitle
import ir.sarvak.app.ui.components.HubDivider
import ir.sarvak.app.ui.components.HubCard
import ir.sarvak.app.ui.components.HubQuietHeader
import ir.sarvak.app.ui.components.HubRecentRow
import ir.sarvak.app.ui.components.HubActionRow
import ir.sarvak.app.ui.components.HubRow
import ir.sarvak.app.ui.components.rowPressColor
import ir.sarvak.app.ui.components.rememberSwipeGroup
import ir.sarvak.app.ui.components.SwipeGroup
import ir.sarvak.app.ui.components.SwipeAction
import ir.sarvak.app.ui.components.SwipeRow
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.ui.focus.onFocusChanged
import ir.sarvak.app.ui.components.ConfirmDeleteDialog
import ir.sarvak.app.ui.components.SarvakMenuSurface
import ir.sarvak.app.ui.components.RowChevron
import ir.sarvak.app.ui.components.NotesBackButton
import ir.sarvak.app.ui.components.NotesGlyphs
import androidx.activity.compose.BackHandler
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import ir.sarvak.app.ui.components.SelectMark
import ir.sarvak.app.ui.components.SelectBar
import ir.sarvak.app.ui.components.SelectAction
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.ContactCategory
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.model.CustomContactCategory
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.EditCategoryDialog
import ir.sarvak.app.ui.components.IosGlassPopoverMenu
import ir.sarvak.app.ui.components.IosMotion
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.NewCategoryDialog
import ir.sarvak.app.ui.components.QuickCategoryPickerDialog
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.components.collapseTitle
import ir.sarvak.app.ui.components.resolveCategoryColor
import ir.sarvak.app.ui.components.resolveCategoryLabel
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersonLock
import ir.sarvak.app.util.isLocked
import ir.sarvak.app.util.PersianDate

private sealed class ContactSubPage {
    abstract val id: String
    abstract val title: String
    abstract val subtitleSuffix: String

    data object All : ContactSubPage() {
        override val id = "sys_all"
        override val title = "همه آدم‌ها"
        override val subtitleSuffix = "نفر"
    }

    data object Pinned : ContactSubPage() {
        override val id = "sys_pinned"
        override val title = "سنجاق‌شده‌ها"
        override val subtitleSuffix = "نفر"
    }

    data object Sms : ContactSubPage() {
        override val id = "sys_sms"
        override val title = "پیامک‌دار"
        override val subtitleSuffix = "نفر"
    }

    data object Media : ContactSubPage() {
        override val id = "sys_media"
        override val title = "عکس و ویس"
        override val subtitleSuffix = "نفر"
    }

    data class Category(
        val key: String,
        override val title: String,
        val isCustom: Boolean
    ) : ContactSubPage() {
        override val id = "cat_$key"
        override val subtitleSuffix = "نفر"
    }
}

/** پوشه‌هایی که حتی خالی هم دیده می‌شوند. */
private val DEFAULT_FOLDERS = setOf("customer", "employee", "friend", "family")

private data class FolderRowItem(
    val page: ContactSubPage.Category?,
    val title: String,
    val count: Int,
    val isCustom: Boolean,
    val customKey: String? = null
)

@Composable
fun ContactsScreen(
    summaries: List<ContactSummary>,
    personTexts: Map<String, String> = emptyMap(),
    contactTouches: Map<String, Long> = emptyMap(),
    customCategories: List<CustomContactCategory>,
    onCreateCustomCategory: (String, Int) -> String,
    onRenameCustomCategory: (key: String, newLabel: String, newColorIdx: Int) -> Unit = { _, _, _ -> },
    onDeleteCustomCategory: (String) -> Unit,
    onMoveContacts: (uuids: List<String>, categoryKey: String, label: String) -> Unit = { _, _, _ -> },
    onPinContacts: (uuids: List<String>, pinned: Boolean) -> Unit = { _, _ -> },
    onDeleteContacts: (uuids: List<String>) -> Unit = {},
    onSelectionModeChange: (Boolean) -> Unit = {},
    savedScrollStates: MutableMap<String, LazyListState> = remember { mutableMapOf() },
    isSyncing: Boolean,
    isCloudConnected: Boolean,
    onOpenContact: (String) -> Unit,
    onTogglePinContact: (String) -> Unit = {},
    onToggleLockContact: (String) -> Unit,
    onDeleteContact: (String) -> Unit = {},
    onAddContact: () -> Unit,
    onImportPhoneContacts: () -> Unit,
    onOpenCloudSheet: () -> Unit = {},
    navigationEnabled: Boolean = true,
    onSyncNow: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val yellow = extra.note

    var categoryToDelete by remember { mutableStateOf<String?>(null) }
    var activePage by remember { mutableStateOf<ContactSubPage?>(null) }
    var hubQuery by remember { mutableStateOf("") }
    var pageQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(false) }
    var editingCategories by remember { mutableStateOf(false) }
    var foldersCollapsed by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var editingCustomCategory by remember { mutableStateOf<CustomContactCategory?>(null) }
    var moveTargets by remember { mutableStateOf<List<ContactSummary>>(emptyList()) }
    // وقتی وسط انتقال دسته‌ی تازه می‌سازند، همان آدم‌ها در دسته‌ی تازه می‌نشینند
    var moveAfterCreate by remember { mutableStateOf<List<String>>(emptyList()) }
    var selecting by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf<Set<String>>(emptySet()) }
    var confirmPickedDelete by remember { mutableStateOf(false) }
    var peekContact by remember { mutableStateOf<ContactSummary?>(null) }
    var categoryAnchor by remember { mutableStateOf<Rect?>(null) }
    var peekCategory by remember { mutableStateOf<FolderRowItem?>(null) }
    val density = LocalDensity.current
    val imeOpen = WindowInsets.ime.getBottom(density) > 0
    val hubListState = remember(savedScrollStates) { savedScrollStates.getOrPut("__hub__") { LazyListState() } }

    if (activePage != null) {
        BackHandler(enabled = navigationEnabled && !selecting) {
            activePage = null
            pageQuery = ""
        }
    }

    fun endSelecting() { selecting = false; picked = emptySet() }
    fun startSelecting(first: String? = null) {
        if (activePage == null) { pageQuery = ""; activePage = ContactSubPage.All }
        picked = setOfNotNull(first)
        selecting = true
    }
    fun togglePick(uuid: String) { picked = if (uuid in picked) picked - uuid else picked + uuid }
    val showPicking = selecting && activePage != null
    BackHandler(enabled = navigationEnabled && showPicking) { endSelecting() }
    LaunchedEffect(showPicking) { onSelectionModeChange(showPicking) }
    LaunchedEffect(activePage == null) { if (activePage == null) endSelecting() }

    val recents = remember(summaries, contactTouches) {
        summaries.map { it to maxOf(it.lastEntry?.createdAt ?: 0L, contactTouches[it.contact.uuid] ?: 0L) }
            .filter { it.second > 0L }.sortedByDescending { it.second }.take(8)
    }
    val categoryCounts = remember(summaries) {
        summaries.filter { it.contact.category.isNotBlank() }
            .groupingBy { it.contact.category }
            .eachCount()
    }

    // پوشه‌های دستهین (مطابق دقیق الگوی مینیمال iOS 26 Folders)
    val folderItems = remember(summaries.size, categoryCounts, customCategories) {
        val list = mutableListOf<FolderRowItem>()
        list.add(FolderRowItem(page = null, title = "همه آدم‌ها", count = summaries.size, isCustom = false))

        val customKeys = customCategories.map { it.key }.toSet()
        customCategories.forEach { cc ->
            val isBuiltInOverride = ContactCategory.entries.any { it.key == cc.key && it.key.isNotEmpty() }
            list.add(
                FolderRowItem(
                    page = ContactSubPage.Category(cc.key, cc.label, isCustom = !isBuiltInOverride),
                    title = cc.label,
                    count = categoryCounts[cc.key] ?: 0,
                    isCustom = !isBuiltInOverride,
                    customKey = cc.key
                )
            )
        }

        val builtInKeysToShow = ContactCategory.entries
            .filter { it.key.isNotEmpty() && it.key !in customKeys }
            .filter { it.key in DEFAULT_FOLDERS || (categoryCounts[it.key] ?: 0) > 0 }
        builtInKeysToShow.forEach { cat ->
            val displayTitle = cat.label
            list.add(
                FolderRowItem(
                    page = ContactSubPage.Category(cat.key, displayTitle, isCustom = false),
                    title = displayTitle,
                    count = categoryCounts[cat.key] ?: 0,
                    isCustom = false,
                    customKey = cat.key
                )
            )
        }
        list
    }

    fun openEditCategory(key: String, fallbackTitle: String) {
        val existing = customCategories.firstOrNull { it.key == key }
        editingCustomCategory = existing ?: CustomContactCategory(
            key = key,
            label = fallbackTitle,
            colorIndex = 0
        )
    }

    fun matchesQuery(s: ContactSummary, rawQ: String): Boolean {
        val q = rawQ.trim().lowercase()
        if (q.isEmpty()) return true
        return listOf(
            s.contact.name,
            s.contact.phone,
            s.contact.company,
            resolveCategoryLabel(s.contact.category, customCategories),
            PersonLock.visible(s.contact.tags),
            if (s.contact.isLocked) "" else s.contact.summaryNote,
            personTexts[s.contact.uuid].orEmpty()
        ).any { it.lowercase().contains(q) }
    }

    val hubSearchResults = remember(summaries, personTexts, hubQuery, customCategories) {
        if (hubQuery.isBlank()) emptyList()
        else summaries.filter { matchesQuery(it, hubQuery) }
    }

    val pageFiltered = remember(summaries, personTexts, activePage, pageQuery, customCategories) {
        val page = activePage ?: return@remember emptyList()
        summaries.filter { s ->
            val match = when (page) {
                ContactSubPage.All -> true
                ContactSubPage.Pinned -> s.contact.isPinned
                ContactSubPage.Sms -> s.smsCount > 0
                ContactSubPage.Media -> s.mediaCount > 0
                is ContactSubPage.Category -> s.contact.category == page.key
            }
            match && matchesQuery(s, pageQuery)
        }
    }


    categoryToDelete?.let { key ->
        ConfirmDeleteDialog(
            title = "حذف دسته",
            message = "دسته حذف می‌شود. آدم‌های داخل آن حذف نمی‌شوند.",
            onConfirm = {
                categoryToDelete = null
                if ((activePage as? ContactSubPage.Category)?.key == key) activePage = null
                onDeleteCustomCategory(key)
            },
            onDismiss = { categoryToDelete = null }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        AnimatedContent(
            modifier = Modifier.clipToBounds(),
            targetState = activePage,
            transitionSpec = { notesPush(back = targetState == null) },
            label = "contactsSubNav"
        ) { currentPage ->
            if (currentPage == null) {
                // ===============================================================
                // صفحه اصلی فوق‌مینیمال مشابه Apple Notes iOS 26 (Folders View)
                // تمرکز ۱۰۰٪ روی پوشه‌های دستهین
                // ===============================================================
                Column(modifier = Modifier.fillMaxSize().then(underPageDim()).background(extra.groupedBg)) {
                    // نوار شناور بالا: فقط دکمه‌های تمیز و شیشه‌ای مشابه مرجع
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // سمت راست (Start در RTL): دکمه ظریف گزینه‌ها / همگام‌سازی
                        LiquidGlassSurface(
                            shape = CircleShape,
                            elevation = 5.dp,
                            modifier = Modifier
                                .size(45.dp)
                                .iosPressScale(pressedScale = 0.92f) { showMoreMenu = true }
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (isSyncing) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 1.8.dp, color = yellow)
                                } else {
                                    Icon(
                                        imageVector = NotesGlyphs.More,
                                        contentDescription = "گزینه‌ها",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // سمت چپ (End در RTL): دکمه دایره‌ای پوشه جدید + فاصله 10dp + دکمه کپسولی ویرایش
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LiquidGlassSurface(
                                shape = CircleShape,
                                elevation = 5.dp,
                                modifier = Modifier
                                    .size(45.dp)
                                    .iosPressScale(pressedScale = 0.92f) { showNewCategoryDialog = true }
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = NotesGlyphs.NewFolder,
                                        contentDescription = "دسته جدید",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            LiquidGlassSurface(
                                shape = RoundedCornerShape(999.dp),
                                elevation = 5.dp,
                                modifier = Modifier
                                    .height(45.dp)
                                    .iosPressScale(pressedScale = 0.94f) { editingCategories = !editingCategories }
                            ) {
                                Box(
                                    modifier = Modifier.height(45.dp).padding(horizontal = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (editingCategories) "انجام شد" else "ویرایش",
                                        fontFamily = Vazirmatn,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (editingCategories) extra.noteText else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // باکس زیر هدر ثابت تا نوار جستجو هرگز روی دکمه‌های ویرایش / پوشه جدید نیفتد
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .imePadding()
                    ) {
                        val hubSwipe = rememberSwipeGroup(hubListState)
                        LazyColumn(
                            state = hubListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 0.dp,
                                bottom = if (imeOpen) 74.dp else 152.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            // تیتر بزرگ و تمیز سروک
                            item(key = "large_title") {
                                HubTitle("سروک", if (isCloudConnected) "متصل به فضای ابری" else "${PersianDate.toPersianDigits(summaries.size.toString())} نفر", Modifier.collapseTitle(hubListState))
                            }

                            if (hubQuery.isNotBlank()) {
                                item(key = "search_hdr") {
                                    Text(
                                        text = "نتایج جستجو (${PersianDate.toPersianDigits(hubSearchResults.size.toString())})",
                                        fontFamily = Vazirmatn,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = extra.mutedText,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                                    )
                                }
                                if (hubSearchResults.isEmpty()) {
                                    item(key = "search_empty") { ContactsEmptyCard("کسی با این عبارت پیدا نشد.") }
                                } else {
                                    items(
                                        count = hubSearchResults.size,
                                        key = { idx -> "sr_${hubSearchResults[idx].contact.uuid}" },
                                        contentType = { "contact_row" }
                                    ) { idx ->
                                        LazyGroupedContactRow(
                                            hubSearchResults[idx],
                                            customCategories,
                                            idx == 0,
                                            idx == hubSearchResults.lastIndex,
                                            onOpenContact,
                                            onTogglePinContact,
                                            onDeleteContact,
                                            onLongClickContact = { peekContact = it },
                                            swipeGroup = hubSwipe,
                                            modifier = Modifier.animateItem()
                                        )
                                    }
                                }
                            } else {
                                // هدر بخش باز/بسته‌شونده «همه دسته‌ها» دقیقاً مشابه All Folders
                                if (summaries.none { it.contact.tags != "نمونه" }) item(key = "first_person") {
                                    HubCard {
                                        HubActionRow(NotesGlyphs.People, "اولین نفر را اضافه کنید", "فقط اسمش کافی است", onAddContact)
                                        HubDivider()
                                        HubActionRow(Icons.Outlined.Contacts, "آوردن از مخاطبین گوشی", "همه را یک‌جا اضافه می‌کند", onImportPhoneContacts)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                }
                                item(key = "folders_hdr") {
                                    HubSectionHeader("همه دسته‌ها", foldersCollapsed) { foldersCollapsed = !foldersCollapsed }
                                }

                                // کارت گروه اول: پوشه‌های دستهین (یکدست سفید، بدون شلوغی!)
                                item(key = "folders_card") {
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = !foldersCollapsed,
                                        enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeIn(tween(150)),
                                        exit = shrinkVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeOut(tween(110))
                                    ) {
                                        HubCard {
                                            folderItems.forEachIndexed { idx, item ->
                                                HubRow(
                                                    icon = NotesGlyphs.Folder,
                                                    label = item.title,
                                                    count = item.count,
                                                    actions = item.customKey?.takeIf { editingCategories }?.let { key ->
                                                        {
                                                            Icon(NotesGlyphs.Compose, contentDescription = "ویرایش", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(48.dp).clickable { openEditCategory(key, item.title) }.padding(14.dp))
                                                            if (item.isCustom) Icon(NotesGlyphs.Trash, contentDescription = "حذف", tint = extra.red, modifier = Modifier.size(48.dp).clickable { categoryToDelete = key }.padding(14.dp))
                                                        }
                                                    },
                                                    onLongClick = { bounds -> categoryAnchor = bounds; peekCategory = item },
                                                    onClick = {
                                                        if (editingCategories && item.customKey != null) {
                                                            openEditCategory(item.customKey, item.title)
                                                        } else if (!editingCategories) {
                                                            pageQuery = ""
                                                            activePage = item.page ?: ContactSubPage.All
                                                        }
                                                    }
                                                )
                                                if (idx < folderItems.lastIndex) {
                                                    HubDivider()
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(18.dp))
                                }

                                // دسترسی سریع به آخرین کسانی که با آن‌ها کاری ثبت، تماس یا پیامکی بوده
                                if (recents.isNotEmpty()) {
                                    item(key = "recent_hdr") { HubQuietHeader("آخرین ارتباط‌ها") }
                                    items(recents.size, key = { "rc_${recents[it].first.contact.uuid}" }, contentType = { "contact_row" }) { idx ->
                                        LazyGroupedContactRow(
                                            recents[idx].first, customCategories, idx == 0, idx == recents.lastIndex,
                                            onOpenContact, onTogglePinContact, onDeleteContact,
                                            onLongClickContact = { peekContact = it },
                                            swipeGroup = hubSwipe,
                                            modifier = Modifier.animateItem(),
                                            recentAt = recents[idx].second
                                        )
                                    }
                                    item(key = "recent_gap") { Spacer(Modifier.height(18.dp)) }
                                }
                            }
                        }

                        // کپسول جستجوی شیشه‌ای سفید: وقتی کیبورد بسته است بالای نوار تب (84dp) و وقتی کیبورد باز است دقیقاً 10dp بالای کیبورد می‌نشیند
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .then(if (imeOpen) Modifier else Modifier.navigationBarsPadding())
                                .padding(horizontal = 16.dp)
                                .padding(bottom = if (imeOpen) 10.dp else 84.dp)
                        ) {
                            AppleGlassSearchBar(
                                query = hubQuery,
                                onQueryChange = { hubQuery = it },
                                placeholder = "جستجو",
                                cursorColor = yellow
                            )
                        }
                    }
                }
            } else {
                // ======================================================
                // صفحه اختصاصی هر دسته / فیلتر (Cupertino Push)
                // ======================================================
                val pageAccent = when (currentPage) {
                    is ContactSubPage.Category -> resolveCategoryColor(currentPage.key, customCategories)
                    else -> yellow
                }
                Column(modifier = Modifier.fillMaxSize().background(extra.groupedBg)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (selecting) {
                            val shown = pageFiltered.map { it.contact.uuid }
                            val allPicked = shown.isNotEmpty() && picked.containsAll(shown)
                            HeaderPill(if (allPicked) "لغو همه" else "انتخاب همه") { picked = if (allPicked) picked - shown.toSet() else picked + shown }
                            HeaderPill("انجام شد", extra.noteText) { endSelecting() }
                        } else {
                        NotesBackButton(onClick = { activePage = null; pageQuery = "" })

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (currentPage is ContactSubPage.Category) {
                                if (currentPage.isCustom) {
                                    LiquidGlassSurface(
                                        shape = CircleShape,
                                        elevation = 5.dp,
                                        modifier = Modifier
                                            .size(45.dp)
                                            .iosPressScale {
                                                categoryToDelete = currentPage.key
                                                activePage = null
                                            }
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(NotesGlyphs.Trash, contentDescription = "حذف دسته", tint = extra.red, modifier = Modifier.size(19.dp))
                                        }
                                    }
                                }
                            }
                            LiquidGlassSurface(
                                shape = CircleShape,
                                elevation = 5.dp,
                                modifier = Modifier
                                    .size(45.dp)
                                    .iosPressScale { isGridView = !isGridView }
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                                        contentDescription = "تغییر نما",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            if (pageFiltered.isNotEmpty()) HeaderPill("انتخاب") { startSelecting() }
                        }
                        }
                    }

                    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp)) {
                        if (selecting) {
                            Text(
                                if (picked.isEmpty()) "چه کسانی؟" else "${PersianDate.toPersianDigits(picked.size.toString())} نفر انتخاب شد",
                                style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        } else if (currentPage is ContactSubPage.Category) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .iosPressScale(pressedScale = 0.96f) {
                                        openEditCategory(currentPage.key, currentPage.title)
                                    }
                                    .padding(vertical = 2.dp, horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = currentPage.title,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = NotesGlyphs.Compose,
                                    contentDescription = "ویرایش نام دسته",
                                    tint = extra.mutedText.copy(alpha = 0.65f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            Text(
                                text = currentPage.title,
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (selecting) "روی هر نفر بزنید تا انتخاب شود" else "${PersianDate.toPersianDigits(pageFiltered.size.toString())} ${currentPage.subtitleSuffix}",
                            fontFamily = Vazirmatn,
                            fontSize = 16.sp, lineHeight = 21.sp,
                            color = extra.mutedText,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        AppleGlassSearchBar(
                            query = pageQuery,
                            onQueryChange = { pageQuery = it },
                            placeholder = "جستجو",
                            cursorColor = pageAccent
                        )
                    }

                    val pageListState = remember(currentPage.id, savedScrollStates) {
                        savedScrollStates.getOrPut(currentPage.id) { LazyListState() }
                    }
                    val pageSwipe = rememberSwipeGroup(pageListState)
                    LazyColumn(
                        state = pageListState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .imePadding(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 116.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        if (pageFiltered.isEmpty()) {
                            item(key = "page_empty") {
                                ContactsEmptyCard("کسی در «${currentPage.title}» نیست.")
                            }
                        } else if (isGridView) {
                            val chunked = pageFiltered.chunked(2)
                            items(
                                count = chunked.size,
                                key = { idx -> "pgrid_${currentPage.id}_${chunked[idx].first().contact.uuid}" },
                                contentType = { "gallery_row" }
                            ) { idx ->
                                val pair = chunked[idx]
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                                    pair.forEach { s -> AppleGalleryCard(s, { if (selecting) togglePick(s.contact.uuid) else onOpenContact(s.contact.uuid) }, Modifier.weight(1f), if (selecting) s.contact.uuid in picked else null) }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            items(
                                count = pageFiltered.size,
                                key = { idx -> "plist_${currentPage.id}_${pageFiltered[idx].contact.uuid}" },
                                contentType = { "contact_row" }
                            ) { idx ->
                                LazyGroupedContactRow(
                                    pageFiltered[idx],
                                    customCategories,
                                    idx == 0,
                                    idx == pageFiltered.lastIndex,
                                    onOpenContact,
                                    onTogglePinContact,
                                    onDeleteContact,
                                    onLongClickContact = { peekContact = it },
                                    swipeGroup = pageSwipe,
                                    picked = if (selecting) pageFiltered[idx].contact.uuid in picked else null,
                                    onPick = { togglePick(it) },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                }
            }
        }

        androidx.compose.animation.AnimatedVisibility(
            visible = showPicking,
            enter = fadeIn(tween(160)) + androidx.compose.animation.slideInVertically(spring(dampingRatio = 0.85f, stiffness = 420f)) { it / 2 },
            exit = fadeOut(tween(120)) + androidx.compose.animation.slideOutVertically(tween(160)) { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val chosen = summaries.filter { it.contact.uuid in picked }
            val unpin = chosen.isNotEmpty() && chosen.all { it.contact.isPinned }
            SelectBar {
                SelectAction(NotesGlyphs.Folder, "بردن به دسته", chosen.isNotEmpty()) { moveTargets = chosen }
                SelectAction(Icons.Outlined.PushPin, if (unpin) "برداشتن سنجاق" else "سنجاق", chosen.isNotEmpty()) {
                    onPinContacts(chosen.map { it.contact.uuid }, !unpin); endSelecting()
                }
                SelectAction(NotesGlyphs.Trash, "حذف", chosen.isNotEmpty(), extra.red) { confirmPickedDelete = true }
            }
        }
        if (confirmPickedDelete) ConfirmDeleteDialog(
            title = "حذف ${PersianDate.toPersianDigits(picked.size.toString())} نفر",
            message = "این آدم‌ها و هر چه برایشان ثبت کرده‌اید حذف می‌شوند.",
            onConfirm = { confirmPickedDelete = false; onDeleteContacts(picked.toList()); endSelecting() },
            onDismiss = { confirmPickedDelete = false }
        )

        // منوی Popover شیشه‌ای متصل به دکمه ... (تک‌رنگ آرام مشابه روح طراحی اپل)
        val monoInk = MaterialTheme.colorScheme.onSurface
        IosGlassPopoverMenu(
            expanded = showMoreMenu,
            transformOrigin = TransformOrigin(0.1f, 0f),
            onDismiss = { showMoreMenu = false },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 60.dp, start = 16.dp)
                .width(236.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                ContactsMenuRow("فرد جدید", NotesGlyphs.People, monoInk) { showMoreMenu = false; onAddContact() }
                if (summaries.isNotEmpty()) ContactsMenuRow("انتخاب چند نفر", Icons.Outlined.CheckCircle, monoInk) { showMoreMenu = false; startSelecting() }
                ContactsMenuRow("دسته جدید", Icons.Outlined.Add, monoInk) { showMoreMenu = false; showNewCategoryDialog = true }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                listOf(
                    ContactSubPage.Pinned to Icons.Outlined.PushPin,
                    ContactSubPage.Sms to Icons.Outlined.Sms,
                    ContactSubPage.Media to Icons.Outlined.PermMedia
                ).forEach { (page, icon) ->
                    ContactsMenuRow(page.title, icon, monoInk) { showMoreMenu = false; pageQuery = ""; activePage = page }
                }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                ContactsMenuRow(
                    if (isCloudConnected) "فضای ابری (متصل)" else "بکاپ / فضای ابری",
                    Icons.Outlined.Cloud,
                    monoInk
                ) { showMoreMenu = false; onOpenCloudSheet() }
                ContactsMenuRow("همگام‌سازی فوری", Icons.Outlined.Sync, monoInk) { showMoreMenu = false; onSyncNow() }
            }
        }

        // منوی لمس طولانی شیشه‌ای برای مخاطبان (دقیقاً مشابه شیشه و سایه مرجع iOS 26)
        ContextLayer(peekContact, null, dismiss = { peekContact = null }) { target ->
            SarvakMenuSurface(
                modifier = Modifier.width(256.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ContactAvatar(name = target.contact.name, colorIndex = target.contact.avatarColor, size = 34.dp, photoUri = target.contact.avatarUri)
                        Text(
                            text = target.contact.name,
                            fontFamily = Vazirmatn,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = monoInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(bottom = 4.dp))
                    ContactsMenuRow("باز کردن", NotesGlyphs.People, monoInk) {
                        peekContact = null
                        onOpenContact(target.contact.uuid)
                    }
                    ContactsMenuRow("انتقال به دسته...", NotesGlyphs.Folder, monoInk) {
                        peekContact = null
                        moveTargets = listOf(target)
                    }
                    ContactsMenuRow("انتخاب چند نفر", Icons.Outlined.CheckCircle, monoInk) {
                        peekContact = null
                        startSelecting(target.contact.uuid)
                    }
                    ContactsMenuRow(
                        if (target.contact.isPinned) "برداشتن سنجاق" else "سنجاق",
                        Icons.Outlined.PushPin,
                        monoInk
                    ) {
                        peekContact = null
                        onTogglePinContact(target.contact.uuid)
                    }
                    ContactsMenuRow(
                        if (target.contact.isLocked) "برداشتن قفل" else "قفل کردن گفتگو",
                        if (target.contact.isLocked) Icons.Outlined.LockOpen else NotesGlyphs.Lock,
                        monoInk
                    ) {
                        peekContact = null
                        onToggleLockContact(target.contact.uuid)
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .iosPressClickable {
                                peekContact = null
                                onDeleteContact(target.contact.uuid)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(NotesGlyphs.Trash, contentDescription = null, tint = extra.red, modifier = Modifier.size(19.dp))
                        Text("حذف", fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.red)
                    }
                }
            }
        }

        // منوی لمس طولانی شیشه‌ای برای پوشه‌های دسته‌بندی
        ContextLayer(peekCategory, categoryAnchor, dismiss = { peekCategory = null }) { cat ->
            SarvakMenuSurface(
                modifier = Modifier.width(244.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Text(
                        text = cat.title,
                        fontFamily = Vazirmatn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = monoInk,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(bottom = 4.dp))
                    ContactsMenuRow("باز کردن دسته", NotesGlyphs.Folder, monoInk) {
                        peekCategory = null
                        pageQuery = ""
                        activePage = cat.page ?: ContactSubPage.All
                    }
                    if (cat.customKey != null) {
                        ContactsMenuRow("ویرایش نام دسته", NotesGlyphs.Compose, monoInk) {
                            peekCategory = null
                            openEditCategory(cat.customKey, cat.title)
                        }
                        if (cat.isCustom) {
                            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .iosPressClickable {
                                        peekCategory = null
                                        categoryToDelete = cat.customKey
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("حذف دسته", fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.red)
                                Icon(NotesGlyphs.Trash, contentDescription = null, tint = extra.red, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewCategoryDialog) {
        NewCategoryDialog(
            onDismiss = { showNewCategoryDialog = false; moveAfterCreate = emptyList() },
            onCreate = { label, colorIdx ->
                val key = onCreateCustomCategory(label, colorIdx)
                if (moveAfterCreate.isNotEmpty()) {
                    onMoveContacts(moveAfterCreate, key, label)
                    moveAfterCreate = emptyList()
                    endSelecting()
                }
                showNewCategoryDialog = false
            }
        )
    }

    editingCustomCategory?.let { cc ->
        EditCategoryDialog(
            initialLabel = cc.label,
            initialColorIndex = cc.colorIndex,
            onDismiss = { editingCustomCategory = null },
            onSave = { newLabel, newColor ->
                onRenameCustomCategory(cc.key, newLabel, newColor)
                val curr = activePage
                if (curr is ContactSubPage.Category && curr.key == cc.key) {
                    activePage = ContactSubPage.Category(cc.key, newLabel, isCustom = curr.isCustom)
                }
                editingCustomCategory = null
            }
        )
    }

    if (moveTargets.isNotEmpty()) {
        val targets = moveTargets
        val uuids = targets.map { it.contact.uuid }
        QuickCategoryPickerDialog(
            contactName = targets.singleOrNull()?.contact?.name ?: "${PersianDate.toPersianDigits(targets.size.toString())} نفر",
            currentCategory = targets.map { it.contact.category }.distinct().singleOrNull(),
            customCategories = customCategories,
            onDismiss = { moveTargets = emptyList() },
            onSelect = { catKey ->
                onMoveContacts(uuids, catKey, resolveCategoryLabel(catKey, customCategories))
                moveTargets = emptyList()
                endSelecting()
            },
            onCreateNew = {
                moveTargets = emptyList()
                moveAfterCreate = uuids
                showNewCategoryDialog = true
            }
        )
    }
}

@Composable
fun AppleGlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    cursorColor: Color,
    modifier: Modifier = Modifier,
    onFocusChange: (Boolean) -> Unit = {}
) {
    val extra = LocalSarvakColors.current
    LiquidGlassSurface(
        shape = RoundedCornerShape(999.dp),
        elevation = 6.dp,
        alphaLight = 0.985f,
        alphaDark = 0.97f,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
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
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontFamily = Vazirmatn,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal,
                        color = extra.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(cursorColor),
                    modifier = Modifier.fillMaxWidth().onFocusChanged { onFocusChange(it.isFocused) }
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "پاک کردن",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onQueryChange("") }
                )
            }
        }
    }
}

@Composable
private fun HeaderPill(label: String, color: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    LiquidGlassSurface(shape = RoundedCornerShape(999.dp), elevation = 5.dp, modifier = Modifier.height(45.dp).iosPressScale(pressedScale = 0.94f, onClick = onClick)) {
        Box(Modifier.height(45.dp).padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
            Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = color)
        }
    }
}

@Composable
private fun ContactsEmptyCard(message: String) {
    val extra = LocalSarvakColors.current
    Surface(
        color = extra.cardBg,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
    ) {
        Text(message, fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.mutedText, modifier = Modifier.padding(24.dp))
    }
}

@Composable
private fun ContactsMenuRow(label: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .iosPressClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        Text(label, fontFamily = Vazirmatn, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

private val MEDIA_FILENAME_REGEX =
    Regex("^[A-Za-z0-9_.\\-]{8,}\\.(jpg|jpeg|png|webp|gif|m4a|mp3|ogg|wav|pdf)$", RegexOption.IGNORE_CASE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LazyGroupedContactRow(
    summary: ContactSummary,
    customCategories: List<CustomContactCategory>,
    isFirst: Boolean,
    isLast: Boolean,
    onOpenContact: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteContact: (String) -> Unit,
    onLongClickContact: ((ContactSummary) -> Unit)? = null,
    swipeGroup: SwipeGroup,
    modifier: Modifier = Modifier,
    recentAt: Long? = null,
    picked: Boolean? = null,
    onPick: (String) -> Unit = {}
) {
    val extra = LocalSarvakColors.current
    val currentUuid by rememberUpdatedState(summary.contact.uuid)
    val shape = RoundedCornerShape(
        topStart = if (isFirst) 26.dp else 0.dp, topEnd = if (isFirst) 26.dp else 0.dp,
        bottomStart = if (isLast) 26.dp else 0.dp, bottomEnd = if (isLast) 26.dp else 0.dp
    )
    SwipeRow(
        key = currentUuid,
        group = swipeGroup,
        shape = shape,
        cardColor = extra.cardBg,
        modifier = modifier.fillMaxWidth(),
        leading = SwipeAction(if (summary.contact.isPinned) "لغو سنجاق" else "سنجاق", Icons.Rounded.PushPin, extra.mediaOrange) { onTogglePin(currentUuid) }.takeIf { picked == null },
        trailing = SwipeAction("حذف", Icons.Rounded.Delete, extra.red) { onDeleteContact(currentUuid) }.takeIf { picked == null }
    ) {
        if (recentAt != null) {
            HubRecentRow(summary.contact.name, PersianDate.formatShortDate(recentAt), { onLongClickContact?.invoke(summary) }, { onOpenContact(currentUuid) }) {
                ContactAvatar(name = summary.contact.name, colorIndex = summary.contact.avatarColor, size = 26.dp, photoUri = summary.contact.avatarUri)
            }
            if (!isLast) HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.align(Alignment.BottomCenter).padding(start = 52.dp))
            return@SwipeRow
        }
        AppleContactListRow(
            summary = summary,
            customCategories = customCategories,
            picked = picked,
            onLongClick = onLongClickContact?.takeIf { picked == null }?.let { cb -> { cb(summary) } },
            onClick = { if (picked != null) onPick(currentUuid) else onOpenContact(currentUuid) }
        )
        if (!isLast) HorizontalDivider(thickness = 0.75.dp, color = extra.hairline, modifier = Modifier.align(Alignment.BottomCenter).padding(start = 70.dp, end = 16.dp))
    }
}

private fun friendlyPreview(last: EntryEntity?, company: String): String {
    if (last?.veiled == true) return "گفتگو قفل است"
    if (last == null) return company.ifBlank { "هنوز نکته‌ای نیست" }
    if (last.isLocked) return "نکته‌ی قفل‌شده"
    if (last.mediaType == "audio") return "پیام صوتی · ${MediaUtils.formatDuration(last.mediaDurationMs)}"
    val rawFirst = last.content.lineSequence().firstOrNull().orEmpty().trim()
    val looksLikeFilename = !rawFirst.contains(' ') && (MEDIA_FILENAME_REGEX.matches(rawFirst) || (rawFirst.startsWith("img_") && rawFirst.endsWith(".jpg", ignoreCase = true)))
    if (last.mediaType == "image" || looksLikeFilename) return if (rawFirst.isBlank() || looksLikeFilename || rawFirst == "تصویر پیوست‌شده") "تصویر پیوست‌شده" else rawFirst
    return rawFirst.ifBlank { last.title.ifBlank { "نکته" } }
}

/** سنجاق و قفل کنار نام، تا معلوم باشد چرا این فرد بالاست یا متنش دیده نمی‌شود. */
@Composable
private fun PersonMarks(c: ContactEntity, modifier: Modifier = Modifier) {
    val tint = LocalSarvakColors.current.note
    Row(modifier.padding(start = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (c.isPinned) Icon(Icons.Rounded.PushPin, contentDescription = "سنجاق‌شده", tint = tint, modifier = Modifier.size(15.dp))
        if (c.isLocked) Icon(NotesGlyphs.Lock, contentDescription = "قفل‌شده", tint = tint, modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun AppleContactListRow(
    summary: ContactSummary,
    customCategories: List<CustomContactCategory>,
    picked: Boolean? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val c = summary.contact
    val last = summary.lastEntry
    val preview = remember(last, c.company) { friendlyPreview(last, c.company) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { if (picked != null) selected = picked }
            .iosPressClickable(pressColor = rowPressColor(), onLongClick = onLongClick, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.animation.AnimatedVisibility(
            visible = picked != null,
            enter = androidx.compose.animation.expandHorizontally(spring(dampingRatio = 0.9f, stiffness = 420f)) + fadeIn(tween(160)),
            exit = androidx.compose.animation.shrinkHorizontally(spring(dampingRatio = 0.9f, stiffness = 420f)) + fadeOut(tween(120))
        ) { SelectMark(picked == true, Modifier.padding(end = 12.dp)) }
        ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 42.dp, photoUri = c.avatarUri)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(c.name, fontFamily = Vazirmatn, fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    PersonMarks(c)
                }
                if (last != null) Text(PersianDate.formatShortDate(last.createdAt), fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    preview, fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Content),
                    modifier = Modifier.weight(1f)
                )
                if (c.category.isNotBlank()) {
                    val lbl = resolveCategoryLabel(c.category, customCategories)
                    if (lbl.isNotBlank()) {
                        Text(lbl, fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
                    }
                }
            }
        }
        Spacer(Modifier.width(6.dp))
        if (picked == null) RowChevron(modifier = Modifier, tint = Color(0xFFC7C7CC), size = 14.dp)
    }
}

@Composable
private fun AppleGalleryCard(summary: ContactSummary, onClick: () -> Unit, modifier: Modifier = Modifier, picked: Boolean? = null) {
    val extra = LocalSarvakColors.current
    val c = summary.contact
    val last = summary.lastEntry
    val preview = remember(last, c.summaryNote) { if (last != null) friendlyPreview(last, c.company) else c.summaryNote.takeIf { !c.isLocked }.orEmpty().ifBlank { "هنوز نکته‌ای نیست" } }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(136.dp).iosPressScale(pressedScale = 0.96f, onClick = onClick),
            color = extra.cardBg,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 34.dp, photoUri = c.avatarUri)
                    if (picked != null) SelectMark(picked)
                    else PersonMarks(c)
                }
                Spacer(Modifier.height(10.dp))
                Text(preview, fontFamily = Vazirmatn, fontSize = 15.sp, lineHeight = 22.sp, color = extra.bodyText, maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(c.name, fontFamily = Vazirmatn, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(if (last != null) PersianDate.formatShortDate(last.createdAt) else "", fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText, style = MaterialTheme.typography.labelSmall.copy(textDirection = if (last == null && c.phone.isNotBlank()) TextDirection.Ltr else TextDirection.Rtl), maxLines = 1)
    }
}
