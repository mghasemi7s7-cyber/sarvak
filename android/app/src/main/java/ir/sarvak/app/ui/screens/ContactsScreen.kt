package ir.sarvak.app.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudDownload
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
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.EditCategoryDialog
import ir.sarvak.app.ui.components.IosGlassPopoverMenu
import ir.sarvak.app.ui.components.IosMotion
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.NewCategoryDialog
import ir.sarvak.app.ui.components.QuickCategoryPickerDialog
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.components.resolveCategoryColor
import ir.sarvak.app.ui.components.resolveCategoryLabel
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate

private sealed class ContactSubPage {
    abstract val id: String
    abstract val title: String
    abstract val subtitleSuffix: String

    data object All : ContactSubPage() {
        override val id = "sys_all"
        override val title = "همه مخاطبان"
        override val subtitleSuffix = "مخاطب"
    }

    data object Pinned : ContactSubPage() {
        override val id = "sys_pinned"
        override val title = "سنجاق‌شده‌ها"
        override val subtitleSuffix = "مخاطب سنجاق‌شده"
    }

    data object OpenAction : ContactSubPage() {
        override val id = "sys_action"
        override val title = "اقدامات باز"
        override val subtitleSuffix = "مخاطب دارای اقدام باز"
    }

    data object Deal : ContactSubPage() {
        override val id = "sys_deal"
        override val title = "معاملات"
        override val subtitleSuffix = "مخاطب دارای معامله"
    }

    data object Sms : ContactSubPage() {
        override val id = "sys_sms"
        override val title = "پیامک‌دار"
        override val subtitleSuffix = "مخاطب دارای سابقه پیامک"
    }

    data object Media : ContactSubPage() {
        override val id = "sys_media"
        override val title = "عکس و ویس"
        override val subtitleSuffix = "مخاطب دارای تصویر یا صوت"
    }

    data class Category(
        val key: String,
        override val title: String,
        val isCustom: Boolean
    ) : ContactSubPage() {
        override val id = "cat_$key"
        override val subtitleSuffix = "مخاطب"
    }
}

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
    stats: OverviewStats,
    customCategories: List<CustomContactCategory>,
    onCreateCustomCategory: (String, Int) -> String,
    onRenameCustomCategory: (key: String, newLabel: String, newColorIdx: Int) -> Unit = { _, _, _ -> },
    onDeleteCustomCategory: (String) -> Unit,
    onAssignContactCategory: (contactUuid: String, categoryKey: String) -> Unit = { _, _ -> },
    savedScrollStates: MutableMap<String, LazyListState> = remember { mutableMapOf() },
    isSyncing: Boolean,
    isCloudConnected: Boolean,
    onOpenContact: (String) -> Unit,
    onTogglePinContact: (String) -> Unit = {},
    onDeleteContact: (String) -> Unit = {},
    onAddContact: () -> Unit,
    onImportPhoneContacts: () -> Unit,
    onOpenAppleImport: () -> Unit,
    onOpenCloudSheet: () -> Unit = {},
    onSyncNow: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val yellow = extra.note

    var activePage by remember { mutableStateOf<ContactSubPage?>(null) }
    var hubQuery by remember { mutableStateOf("") }
    var pageQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(false) }
    var editingCategories by remember { mutableStateOf(false) }
    var foldersCollapsed by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showNewCategoryDialog by remember { mutableStateOf(false) }
    var editingCustomCategory by remember { mutableStateOf<CustomContactCategory?>(null) }
    var moveContactTarget by remember { mutableStateOf<ContactSummary?>(null) }
    var peekContact by remember { mutableStateOf<ContactSummary?>(null) }
    var peekCategory by remember { mutableStateOf<FolderRowItem?>(null) }
    val density = LocalDensity.current
    val imeOpen = WindowInsets.ime.getBottom(density) > 0
    val hubListState = remember(savedScrollStates) { savedScrollStates.getOrPut("__hub__") { LazyListState() } }

    if (activePage != null) {
        BackHandler {
            activePage = null
            pageQuery = ""
        }
    }

    val pinnedCount = remember(summaries) { summaries.count { it.contact.isPinned } }
    val categoryCounts = remember(summaries) {
        summaries.filter { it.contact.category.isNotBlank() }
            .groupingBy { it.contact.category }
            .eachCount()
    }

    // پوشه‌های دسته‌بندی مخاطبین (مطابق دقیق الگوی مینیمال iOS 26 Folders)
    val folderItems = remember(summaries.size, categoryCounts, customCategories) {
        val list = mutableListOf<FolderRowItem>()
        list.add(FolderRowItem(page = null, title = "همه مخاطبان", count = summaries.size, isCustom = false))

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
            .filter { it.key == "employee" || it.key == "customer" || (categoryCounts[it.key] ?: 0) > 0 }
        builtInKeysToShow.forEach { cat ->
            val displayTitle = if (cat.key == "employee") "کارکنان" else cat.label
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
            s.contact.tags,
            s.contact.summaryNote,
            s.lastEntry?.content ?: ""
        ).any { it.lowercase().contains(q) }
    }

    val hubSearchResults = remember(summaries, hubQuery, customCategories) {
        if (hubQuery.isBlank()) emptyList()
        else summaries.filter { matchesQuery(it, hubQuery) }
    }

    val pageFiltered = remember(summaries, activePage, pageQuery, customCategories) {
        val page = activePage ?: return@remember emptyList()
        summaries.filter { s ->
            val match = when (page) {
                ContactSubPage.All -> true
                ContactSubPage.Pinned -> s.contact.isPinned
                ContactSubPage.OpenAction -> s.openActionsCount > 0
                ContactSubPage.Deal -> s.dealsCount > 0
                ContactSubPage.Sms -> s.smsCount > 0
                ContactSubPage.Media -> s.mediaCount > 0
                is ContactSubPage.Category -> s.contact.category == page.key
            }
            match && matchesQuery(s, pageQuery)
        }
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (foldersCollapsed) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 400f),
        label = "homeFoldersChevron"
    )

    Box(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        AnimatedContent(
            targetState = activePage,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally(IosMotion.PushSpringIntOffset) { -it / 2 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(IosMotion.PushSpringIntOffset) { it / 4 } + fadeOut(tween(140)))
                } else {
                    (slideInHorizontally(IosMotion.PushSpringIntOffset) { it / 4 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(IosMotion.PushSpringIntOffset) { -it / 2 } + fadeOut(tween(140)))
                }
            },
            label = "contactsSubNav"
        ) { currentPage ->
            if (currentPage == null) {
                // ===============================================================
                // صفحه اصلی فوق‌مینیمال مشابه Apple Notes iOS 26 (Folders View)
                // تمرکز ۱۰۰٪ روی پوشه‌های دسته‌بندی مخاطبین
                // ===============================================================
                Column(modifier = Modifier.fillMaxSize()) {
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
                                .size(40.dp)
                                .iosPressScale(pressedScale = 0.92f) { showMoreMenu = true }
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                if (isSyncing) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 1.8.dp, color = yellow)
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.MoreHoriz,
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
                                    .size(42.dp)
                                    .iosPressScale(pressedScale = 0.92f) { showNewCategoryDialog = true }
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.CreateNewFolder,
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
                                    .height(40.dp)
                                    .iosPressScale(pressedScale = 0.94f) { editingCategories = !editingCategories }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (editingCategories) "انجام شد" else "ویرایش",
                                        fontFamily = Vazirmatn,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (editingCategories) yellow else MaterialTheme.colorScheme.onSurface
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
                        LazyColumn(
                            state = hubListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 2.dp,
                                bottom = if (imeOpen) 74.dp else 152.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            // تیتر بزرگ و تمیز سروک
                            item(key = "large_title") {
                                Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                                    Text(
                                        text = "سروک",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    if (isCloudConnected) {
                                        Text(
                                            text = "متصل به فضای ابری",
                                            fontFamily = Vazirmatn,
                                            fontSize = 12.5.sp,
                                            color = extra.mutedText,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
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
                                    item(key = "search_empty") { ContactsEmptyCard("مخاطبی با این عبارت پیدا نشد.") }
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
                                            onLongClickContact = { peekContact = it }
                                        )
                                    }
                                }
                            } else {
                                // هدر بخش باز/بسته‌شونده «همه دسته‌ها» دقیقاً مشابه All Folders
                                item(key = "folders_hdr") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { foldersCollapsed = !foldersCollapsed }
                                            .padding(horizontal = 4.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "همه دسته‌ها",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = extra.mutedText,
                                            modifier = Modifier.size(21.dp).rotate(chevronRotation)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                }

                                // کارت گروه اول: پوشه‌های دسته‌بندی مخاطبین (یکدست سفید، بدون شلوغی!)
                                item(key = "folders_card") {
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = !foldersCollapsed,
                                        enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeIn(tween(150)),
                                        exit = shrinkVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeOut(tween(110))
                                    ) {
                                        Surface(
                                            color = extra.cardBg,
                                            shape = RoundedCornerShape(22.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column {
                                                folderItems.forEachIndexed { idx, item ->
                                                    MinimalAppleFolderRow(
                                                        icon = Icons.Outlined.Folder,
                                                        iconTint = yellow,
                                                        title = item.title,
                                                        count = item.count,
                                                        showEdit = editingCategories && item.customKey != null,
                                                        showDelete = editingCategories && item.isCustom && item.customKey != null,
                                                        onEdit = {
                                                            item.customKey?.let { key ->
                                                                openEditCategory(key, item.title)
                                                            }
                                                        },
                                                        onDelete = {
                                                            item.customKey?.let { onDeleteCustomCategory(it) }
                                                        },
                                                        onLongClick = { peekCategory = item },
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
                                                        HorizontalDivider(
                                                            thickness = 0.5.dp,
                                                            color = extra.hairline,
                                                            modifier = Modifier.padding(start = 52.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(18.dp))
                                }

                                // کارت گروه دوم: فیلترهای هوشمند + ابزارهای اصلی (دقیقاً مشابه Pinned / Recently Deleted / Settings)
                                item(key = "smart_card") {
                                    Surface(
                                        color = extra.cardBg,
                                        shape = RoundedCornerShape(22.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            MinimalAppleFolderRow(
                                                icon = Icons.Outlined.PushPin,
                                                iconTint = yellow,
                                                title = "سنجاق‌شده‌ها",
                                                count = pinnedCount,
                                                onClick = { pageQuery = ""; activePage = ContactSubPage.Pinned }
                                            )
                                            MinimalFolderDivider()
                                            MinimalAppleFolderRow(
                                                icon = Icons.Outlined.CheckCircle,
                                                iconTint = yellow,
                                                title = "اقدامات باز",
                                                count = stats.openActionsCount,
                                                onClick = { pageQuery = ""; activePage = ContactSubPage.OpenAction }
                                            )
                                            MinimalFolderDivider()
                                            MinimalAppleFolderRow(
                                                icon = Icons.Outlined.Paid,
                                                iconTint = yellow,
                                                title = "معاملات",
                                                count = stats.dealsCount,
                                                onClick = { pageQuery = ""; activePage = ContactSubPage.Deal }
                                            )
                                            MinimalFolderDivider()
                                            MinimalAppleFolderRow(
                                                icon = Icons.Outlined.Sms,
                                                iconTint = yellow,
                                                title = "پیامک‌دار",
                                                count = stats.smsCount,
                                                onClick = { pageQuery = ""; activePage = ContactSubPage.Sms }
                                            )
                                            MinimalFolderDivider()
                                            MinimalAppleFolderRow(
                                                icon = Icons.Outlined.PermMedia,
                                                iconTint = yellow,
                                                title = "عکس و ویس",
                                                count = stats.mediaCount,
                                                onClick = { pageQuery = ""; activePage = ContactSubPage.Media }
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(18.dp))
                                }

                                // کارت گروه سوم: اقدامات سریع همگام‌سازی و ایمپورت
                                item(key = "tools_card") {
                                    Surface(
                                        color = extra.cardBg,
                                        shape = RoundedCornerShape(22.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            MinimalAppleFolderRow(
                                                icon = Icons.Outlined.Contacts,
                                                iconTint = yellow,
                                                title = "همگام‌سازی مخاطبین گوشی",
                                                count = null,
                                                onClick = onImportPhoneContacts
                                            )
                                            MinimalFolderDivider()
                                            MinimalAppleFolderRow(
                                                icon = Icons.Outlined.CloudDownload,
                                                iconTint = yellow,
                                                title = "ایمپورت اپل و گوگل کیپ",
                                                count = null,
                                                onClick = onOpenAppleImport
                                            )
                                        }
                                    }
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
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LiquidGlassSurface(
                            shape = CircleShape,
                            elevation = 5.dp,
                            modifier = Modifier
                                .size(42.dp)
                                .iosPressScale(pressedScale = 0.92f) {
                                    activePage = null
                                    pageQuery = ""
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "بازگشت",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (currentPage is ContactSubPage.Category) {
                                LiquidGlassSurface(
                                    shape = CircleShape,
                                    elevation = 5.dp,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .iosPressScale {
                                            openEditCategory(currentPage.key, currentPage.title)
                                        }
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Outlined.Edit, contentDescription = "ویرایش دسته", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(19.dp))
                                    }
                                }
                                if (currentPage.isCustom) {
                                    LiquidGlassSurface(
                                        shape = CircleShape,
                                        elevation = 5.dp,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .iosPressScale {
                                                onDeleteCustomCategory(currentPage.key)
                                                activePage = null
                                            }
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Outlined.Delete, contentDescription = "حذف دسته", tint = extra.red, modifier = Modifier.size(19.dp))
                                        }
                                    }
                                }
                            }
                            LiquidGlassSurface(
                                shape = CircleShape,
                                elevation = 5.dp,
                                modifier = Modifier
                                    .size(40.dp)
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
                        }
                    }

                    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)) {
                        if (currentPage is ContactSubPage.Category) {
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
                                    imageVector = Icons.Outlined.Edit,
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
                            text = "${PersianDate.toPersianDigits(pageFiltered.size.toString())} ${currentPage.subtitleSuffix}",
                            fontFamily = Vazirmatn,
                            fontSize = 13.sp,
                            color = extra.mutedText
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
                                ContactsEmptyCard("مخاطبی در «${currentPage.title}» وجود ندارد.")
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
                                    pair.forEach { s -> AppleGalleryCard(s, { onOpenContact(s.contact.uuid) }, Modifier.weight(1f)) }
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
                                    onLongClickContact = { peekContact = it }
                                )
                            }
                        }
                    }
                }
            }
        }

        // منوی Popover شیشه‌ای متصل به دکمه ... (تک‌رنگ آرام مشابه روح طراحی اپل)
        val monoInk = MaterialTheme.colorScheme.onSurface
        IosGlassPopoverMenu(
            expanded = showMoreMenu,
            transformOrigin = TransformOrigin(0.85f, 0f),
            onDismiss = { showMoreMenu = false },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 60.dp, start = 16.dp)
                .width(236.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                ContactsMenuRow("مخاطب جدید", Icons.Outlined.People, monoInk) { showMoreMenu = false; onAddContact() }
                ContactsMenuRow("دسته جدید", Icons.Outlined.Add, monoInk) { showMoreMenu = false; showNewCategoryDialog = true }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                ContactsMenuRow(
                    if (isCloudConnected) "فضای ابری (متصل)" else "بکاپ / فضای ابری",
                    Icons.Outlined.Cloud,
                    monoInk
                ) { showMoreMenu = false; onOpenCloudSheet() }
                ContactsMenuRow("همگام‌سازی فوری", Icons.Outlined.Sync, monoInk) { showMoreMenu = false; onSyncNow() }
                ContactsMenuRow("مخاطبین گوشی", Icons.Outlined.Contacts, monoInk) { showMoreMenu = false; onImportPhoneContacts() }
                ContactsMenuRow("ایمپورت اپل / گوگل کیپ", Icons.Outlined.CloudDownload, monoInk) { showMoreMenu = false; onOpenAppleImport() }
            }
        }

        // منوی لمس طولانی شیشه‌ای برای مخاطبان (دقیقاً مشابه شیشه و سایه مرجع iOS 26)
        peekContact?.let { target ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.18f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { peekContact = null },
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(26.dp),
                    elevation = 20.dp,
                    alphaLight = 0.95f,
                    alphaDark = 0.90f,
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
                        ContactsMenuRow("باز کردن صفحه مخاطب", Icons.Outlined.People, monoInk) {
                            peekContact = null
                            onOpenContact(target.contact.uuid)
                        }
                        ContactsMenuRow("انتقال به دسته...", Icons.Outlined.Folder, monoInk) {
                            peekContact = null
                            moveContactTarget = target
                        }
                        ContactsMenuRow(
                            if (target.contact.isPinned) "برداشتن سنجاق" else "سنجاق مخاطب",
                            Icons.Outlined.PushPin,
                            monoInk
                        ) {
                            peekContact = null
                            onTogglePinContact(target.contact.uuid)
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
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("حذف مخاطب", fontFamily = Vazirmatn, fontSize = 14.5.sp, color = extra.red)
                            Icon(Icons.Outlined.Delete, contentDescription = null, tint = extra.red, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
        }

        // منوی لمس طولانی شیشه‌ای برای پوشه‌های دسته‌بندی
        peekCategory?.let { cat ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.18f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { peekCategory = null },
                contentAlignment = Alignment.Center
            ) {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(26.dp),
                    elevation = 20.dp,
                    alphaLight = 0.95f,
                    alphaDark = 0.90f,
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
                        ContactsMenuRow("باز کردن دسته", Icons.Outlined.Folder, monoInk) {
                            peekCategory = null
                            pageQuery = ""
                            activePage = cat.page ?: ContactSubPage.All
                        }
                        if (cat.customKey != null) {
                            ContactsMenuRow("ویرایش نام دسته", Icons.Outlined.Edit, monoInk) {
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
                                            onDeleteCustomCategory(cat.customKey)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("حذف دسته", fontFamily = Vazirmatn, fontSize = 14.5.sp, color = extra.red)
                                    Icon(Icons.Outlined.Delete, contentDescription = null, tint = extra.red, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewCategoryDialog) {
        NewCategoryDialog(
            onDismiss = { showNewCategoryDialog = false },
            onCreate = { label, colorIdx ->
                onCreateCustomCategory(label, colorIdx)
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

    moveContactTarget?.let { target ->
        QuickCategoryPickerDialog(
            contactName = target.contact.name,
            currentCategory = target.contact.category,
            customCategories = customCategories,
            onDismiss = { moveContactTarget = null },
            onSelect = { catKey ->
                onAssignContactCategory(target.contact.uuid, catKey)
                moveContactTarget = null
            },
            onCreateNew = {
                moveContactTarget = null
                showNewCategoryDialog = true
            }
        )
    }
}

@Composable
private fun MinimalAppleFolderRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    count: Int?,
    showEdit: Boolean = false,
    showDelete: Boolean = false,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .iosPressClickable(onLongClick = onLongClick, onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            fontFamily = Vazirmatn,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (showEdit || showDelete) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (showEdit) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onEdit),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = "ویرایش", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(19.dp))
                    }
                }
                if (showDelete) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Delete, contentDescription = "حذف", tint = extra.red, modifier = Modifier.size(19.dp))
                    }
                }
            }
        } else {
            if (count != null) {
                Text(
                    text = PersianDate.toPersianDigits(count.toString()),
                    fontFamily = Vazirmatn,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    color = extra.mutedText
                )
                Spacer(Modifier.width(8.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = Color(0xFFC7C7CC),
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
private fun MinimalFolderDivider() {
    val extra = LocalSarvakColors.current
    HorizontalDivider(
        thickness = 0.5.dp,
        color = extra.hairline,
        modifier = Modifier.padding(start = 52.dp)
    )
}

@Composable
fun AppleGlassSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    cursorColor: Color,
    modifier: Modifier = Modifier
) {
    val extra = LocalSarvakColors.current
    LiquidGlassSurface(
        shape = RoundedCornerShape(999.dp),
        elevation = 6.dp,
        alphaLight = 0.90f,
        alphaDark = 0.86f,
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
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
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontFamily = Vazirmatn,
                        fontSize = 16.sp,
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
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "پاک کردن",
                    tint = extra.mutedText,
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
private fun ContactsEmptyCard(message: String) {
    val extra = LocalSarvakColors.current
    Surface(
        color = extra.cardBg,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
    ) {
        Text(message, fontFamily = Vazirmatn, fontSize = 14.5.sp, color = extra.mutedText, modifier = Modifier.padding(24.dp))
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
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = Vazirmatn, fontSize = 14.5.sp, color = MaterialTheme.colorScheme.onSurface)
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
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
    onLongClickContact: ((ContactSummary) -> Unit)? = null
) {
    val extra = LocalSarvakColors.current
    val currentUuid by rememberUpdatedState(summary.contact.uuid)
    val shape = RoundedCornerShape(
        topStart = if (isFirst) 22.dp else 0.dp, topEnd = if (isFirst) 22.dp else 0.dp,
        bottomStart = if (isLast) 22.dp else 0.dp, bottomEnd = if (isLast) 22.dp else 0.dp
    )
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> { onTogglePin(currentUuid); false }
                SwipeToDismissBoxValue.EndToStart -> { onDeleteContact(currentUuid); true }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    Column(modifier = Modifier.fillMaxWidth().clip(shape).background(extra.cardBg)) {
        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {
                val dir = dismissState.dismissDirection
                if (dir == SwipeToDismissBoxValue.Settled) {
                    Box(modifier = Modifier.fillMaxSize().background(extra.cardBg))
                } else {
                    val isPinSwipe = dir == SwipeToDismissBoxValue.StartToEnd
                    val bg = if (isPinSwipe) extra.note else extra.red
                    Box(
                        modifier = Modifier.fillMaxSize().background(bg.copy(alpha = 0.92f)).padding(horizontal = 20.dp),
                        contentAlignment = if (isPinSwipe) Alignment.CenterStart else Alignment.CenterEnd
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(if (isPinSwipe) Icons.Rounded.PushPin else Icons.Rounded.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text(if (isPinSwipe) (if (summary.contact.isPinned) "لغو سنجاق" else "سنجاق") else "حذف", fontFamily = Vazirmatn, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                    }
                }
            }
        ) {
            AppleContactListRow(
                summary = summary,
                customCategories = customCategories,
                onLongClick = onLongClickContact?.let { cb -> { cb(summary) } },
                onClick = { onOpenContact(currentUuid) }
            )
        }
        if (!isLast) HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 72.dp, end = 16.dp))
    }
}

private fun friendlyPreview(last: EntryEntity?, company: String, phone: String): String {
    if (last == null) return listOf(company, phone).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "بدون یادداشت" }
    if (last.isLocked) return "یادداشت قفل‌شده"
    if (last.mediaType == "audio") return "پیام صوتی · ${MediaUtils.formatDuration(last.mediaDurationMs)}"
    val rawFirst = last.content.lineSequence().firstOrNull().orEmpty().trim()
    val looksLikeFilename = !rawFirst.contains(' ') && (MEDIA_FILENAME_REGEX.matches(rawFirst) || (rawFirst.startsWith("img_") && rawFirst.endsWith(".jpg", ignoreCase = true)))
    if (last.mediaType == "image" || looksLikeFilename) return if (rawFirst.isBlank() || looksLikeFilename || rawFirst == "تصویر پیوست‌شده") "تصویر پیوست‌شده" else rawFirst
    return rawFirst.ifBlank { last.title.ifBlank { "یادداشت" } }
}

@Composable
private fun AppleContactListRow(
    summary: ContactSummary,
    customCategories: List<CustomContactCategory>,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val c = summary.contact
    val last = summary.lastEntry
    val preview = remember(last, c.company, c.phone) { friendlyPreview(last, c.company, c.phone) }
    val previewLooksLikePhone = last == null && c.company.isBlank() && c.phone.isNotBlank()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(extra.cardBg)
            .iosPressClickable(onLongClick = onLongClick, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 42.dp, photoUri = c.avatarUri)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(c.name, fontFamily = Vazirmatn, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (last != null) Text(PersianDate.formatShortDate(last.createdAt), fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText)
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    preview, fontFamily = Vazirmatn, fontSize = 13.5.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(textDirection = if (previewLooksLikePhone) TextDirection.Ltr else TextDirection.Rtl),
                    modifier = Modifier.weight(1f)
                )
                if (c.category.isNotBlank()) {
                    val lbl = resolveCategoryLabel(c.category, customCategories)
                    if (lbl.isNotBlank()) {
                        Text(lbl, fontFamily = Vazirmatn, fontSize = 11.5.sp, color = extra.mutedText)
                    }
                }
            }
        }
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null, tint = Color(0xFFC7C7CC), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun AppleGalleryCard(summary: ContactSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val extra = LocalSarvakColors.current
    val c = summary.contact
    val last = summary.lastEntry
    val preview = remember(last, c.summaryNote) { if (last != null) friendlyPreview(last, c.company, c.phone) else c.summaryNote.ifBlank { "بدون یادداشت" } }
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(136.dp).iosPressScale(pressedScale = 0.96f, onClick = onClick),
            color = extra.cardBg,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 34.dp, photoUri = c.avatarUri)
                    if (c.isPinned) Icon(Icons.Rounded.PushPin, contentDescription = null, tint = extra.note, modifier = Modifier.size(15.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text(preview, fontFamily = Vazirmatn, fontSize = 13.5.sp, lineHeight = 20.sp, color = extra.bodyText, maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(c.name, fontFamily = Vazirmatn, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(if (last != null) PersianDate.formatShortDate(last.createdAt) else c.phone, fontFamily = Vazirmatn, fontSize = 12.sp, color = extra.mutedText, style = MaterialTheme.typography.labelSmall.copy(textDirection = if (last == null && c.phone.isNotBlank()) TextDirection.Ltr else TextDirection.Rtl), maxLines = 1)
    }
}
