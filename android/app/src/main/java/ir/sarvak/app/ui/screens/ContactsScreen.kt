package ir.sarvak.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sms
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.ui.components.AppleSmartFolderCard
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.IosGlassPopoverMenu
import ir.sarvak.app.ui.components.IosMotion
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate

private enum class ContactSmartPage(
    val title: String,
    val subtitleSuffix: String,
    val icon: ImageVector
) {
    ALL("همه مخاطبان", "مخاطب", Icons.Rounded.People),
    PINNED("سنجاق‌شده‌ها", "مخاطب سنجاق‌شده", Icons.Rounded.PushPin),
    OPEN_ACTION("اقدامات باز", "مخاطب دارای اقدام باز", Icons.Rounded.Checklist),
    DEAL("معاملات", "مخاطب دارای معامله", Icons.Rounded.Paid),
    SMS("پیامک‌دار", "مخاطب دارای سابقه پیامک", Icons.Rounded.Sms),
    MEDIA("عکس و ویس", "مخاطب دارای تصویر یا صوت", Icons.Rounded.PermMedia)
}

@Composable
fun ContactsScreen(
    summaries: List<ContactSummary>,
    stats: OverviewStats,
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
    var activeSmartPage by remember { mutableStateOf<ContactSmartPage?>(null) }
    var selectedCategoryKey by remember { mutableStateOf<String?>(null) }
    var hubQuery by remember { mutableStateOf("") }
    var pageQuery by remember { mutableStateOf("") }
    var isGridView by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    if (activeSmartPage != null) {
        BackHandler {
            activeSmartPage = null
            pageQuery = ""
        }
    } else if (selectedCategoryKey != null) {
        BackHandler { selectedCategoryKey = null }
    }

    val pinnedCount = remember(summaries) { summaries.count { it.contact.isPinned } }
    val pinnedList = remember(summaries) { summaries.filter { it.contact.isPinned } }
    val recentList = remember(summaries) {
        summaries.filter { !it.contact.isPinned }.take(8)
    }
    val categoryCounts = remember(summaries) {
        summaries.filter { it.contact.category.isNotBlank() }
            .groupingBy { it.contact.category }
            .eachCount()
    }
    val categoryFiltered = remember(summaries, selectedCategoryKey) {
        val k = selectedCategoryKey ?: return@remember emptyList()
        summaries.filter { it.contact.category == k }
    }

    fun matchesQuery(s: ContactSummary, rawQ: String): Boolean {
        val q = rawQ.trim().lowercase()
        if (q.isEmpty()) return true
        return listOf(
            s.contact.name,
            s.contact.phone,
            s.contact.company,
            ir.sarvak.app.data.model.ContactCategory.fromKey(s.contact.category).label,
            s.contact.tags,
            s.contact.summaryNote,
            s.lastEntry?.content ?: ""
        ).any { it.lowercase().contains(q) }
    }

    val hubSearchResults = remember(summaries, hubQuery) {
        if (hubQuery.isBlank()) emptyList()
        else summaries.filter { matchesQuery(it, hubQuery) }
    }

    val pageFiltered = remember(summaries, activeSmartPage, pageQuery) {
        val page = activeSmartPage ?: return@remember emptyList()
        summaries.filter { s ->
            val matchCat = when (page) {
                ContactSmartPage.ALL -> true
                ContactSmartPage.PINNED -> s.contact.isPinned
                ContactSmartPage.OPEN_ACTION -> s.openActionsCount > 0
                ContactSmartPage.DEAL -> s.dealsCount > 0
                ContactSmartPage.SMS -> s.smsCount > 0
                ContactSmartPage.MEDIA -> s.mediaCount > 0
            }
            matchCat && matchesQuery(s, pageQuery)
        }
    }

    fun accentFor(page: ContactSmartPage): Color = when (page) {
        ContactSmartPage.ALL -> extra.note
        ContactSmartPage.PINNED -> extra.mediaOrange
        ContactSmartPage.OPEN_ACTION -> extra.action
        ContactSmartPage.DEAL -> extra.deal
        ContactSmartPage.SMS -> extra.sms
        ContactSmartPage.MEDIA -> extra.red
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        AnimatedContent(
            targetState = activeSmartPage,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally(IosMotion.PushSpringIntOffset) { -it / 2 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(IosMotion.PushSpringIntOffset) { it / 4 } + fadeOut(tween(140)))
                } else {
                    (slideInHorizontally(IosMotion.PushSpringIntOffset) { it / 4 } + fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(IosMotion.PushSpringIntOffset) { -it / 2 } + fadeOut(tween(140)))
                }
            },
            label = "contactsSmartNav"
        ) { currentPage ->
            if (currentPage == null) {
                // ============================================
                // صفحه اصلی سروک (Apple Reminders Smart Hub)
                // ============================================
                Column(modifier = Modifier.fillMaxSize()) {
                    // هدر خلوت: عنوان بزرگ + ۲ دکمه شیشه‌ای
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "سروک",
                                fontFamily = Vazirmatn,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 38.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (isCloudConnected) "همگام با فضای ابری" else "آفلاین روی گوشی",
                                fontFamily = Vazirmatn,
                                fontSize = 13.sp,
                                color = if (isCloudConnected) extra.sms else extra.mutedText
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LiquidGlassSurface(
                                shape = CircleShape,
                                elevation = 6.dp,
                                modifier = Modifier
                                    .size(40.dp)
                                    .iosPressScale(enabled = !isSyncing, onClick = onSyncNow)
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    if (isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(17.dp),
                                            strokeWidth = 2.dp,
                                            color = extra.note
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Sync,
                                            contentDescription = "همگام‌سازی",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            LiquidGlassSurface(
                                shape = CircleShape,
                                elevation = 6.dp,
                                modifier = Modifier
                                    .size(40.dp)
                                    .iosPressScale(onClick = { showMoreMenu = true })
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreHoriz,
                                        contentDescription = "گزینه‌ها",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // نوار جستجوی کپسولی
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        ContactsCapsuleSearchBar(
                            query = hubQuery,
                            onQueryChange = { hubQuery = it },
                            placeholder = "جستجو در ${PersianDate.toPersianDigits(summaries.size.toString())} مخاطب...",
                            cursorColor = extra.note
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 116.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        if (hubQuery.isNotBlank()) {
                            // نمایش فوری نتایج جستجو
                            item(key = "search_hdr") {
                                Text(
                                    text = "نتایج جستجو (${PersianDate.toPersianDigits(hubSearchResults.size.toString())})",
                                    fontFamily = Vazirmatn,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = extra.mutedText,
                                    modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 8.dp)
                                )
                            }
                            if (hubSearchResults.isEmpty()) {
                                item(key = "search_empty") {
                                    ContactsEmptyCard("مخاطبی با این عبارت پیدا نشد.")
                                }
                            } else {
                                items(
                                    count = hubSearchResults.size,
                                    key = { idx -> "sr_${hubSearchResults[idx].contact.uuid}" },
                                    contentType = { "contact_row" }
                                ) { idx ->
                                    LazyGroupedContactRow(
                                        summary = hubSearchResults[idx],
                                        isFirst = idx == 0,
                                        isLast = idx == hubSearchResults.lastIndex,
                                        onOpenContact = onOpenContact,
                                        onTogglePin = onTogglePinContact,
                                        onDeleteContact = onDeleteContact
                                    )
                                }
                            }
                        } else {
                            // شبکه ۲×۳ تمیز و خالص (بدون نقطه زرد، بدون سایه کثیف!)
                            item(key = "smart_grid") {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(bottom = 18.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AppleSmartFolderCard(
                                            title = "همه مخاطبان",
                                            count = summaries.size,
                                            icon = Icons.Rounded.People,
                                            iconTint = extra.note,
                                            onClick = { pageQuery = ""; activeSmartPage = ContactSmartPage.ALL },
                                            modifier = Modifier.weight(1f)
                                        )
                                        AppleSmartFolderCard(
                                            title = "سنجاق‌شده",
                                            count = pinnedCount,
                                            icon = Icons.Rounded.PushPin,
                                            iconTint = extra.mediaOrange,
                                            onClick = { pageQuery = ""; activeSmartPage = ContactSmartPage.PINNED },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AppleSmartFolderCard(
                                            title = "اقدامات باز",
                                            count = stats.openActionsCount,
                                            icon = Icons.Rounded.Checklist,
                                            iconTint = extra.action,
                                            onClick = { pageQuery = ""; activeSmartPage = ContactSmartPage.OPEN_ACTION },
                                            modifier = Modifier.weight(1f)
                                        )
                                        AppleSmartFolderCard(
                                            title = "معاملات",
                                            count = stats.dealsCount,
                                            icon = Icons.Rounded.Paid,
                                            iconTint = extra.deal,
                                            onClick = { pageQuery = ""; activeSmartPage = ContactSmartPage.DEAL },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AppleSmartFolderCard(
                                            title = "پیامک‌دار",
                                            count = stats.smsCount,
                                            icon = Icons.Rounded.Sms,
                                            iconTint = extra.sms,
                                            onClick = { pageQuery = ""; activeSmartPage = ContactSmartPage.SMS },
                                            modifier = Modifier.weight(1f)
                                        )
                                        AppleSmartFolderCard(
                                            title = "عکس و ویس",
                                            count = stats.mediaCount,
                                            icon = Icons.Rounded.PermMedia,
                                            iconTint = extra.red,
                                            onClick = { pageQuery = ""; activeSmartPage = ContactSmartPage.MEDIA },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            // نوار دسته‌بندی مخاطبین (مشتری، کارمند / OKR، تامین‌کننده، همکار و...)
                            item(key = "category_strip") {
                                Column(modifier = Modifier.padding(bottom = 14.dp)) {
                                    Text(
                                        text = "دسته‌بندی مخاطبان",
                                        fontFamily = Vazirmatn,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp)
                                    )
                                    androidx.compose.foundation.lazy.LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        item {
                                            val active = selectedCategoryKey == null
                                            Box(
                                                modifier = Modifier
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(if (active) MaterialTheme.colorScheme.onBackground else extra.cardBg)
                                                    .iosPressScale { selectedCategoryKey = null }
                                                    .padding(horizontal = 14.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    "همه",
                                                    fontFamily = Vazirmatn,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (active) MaterialTheme.colorScheme.background else extra.bodyText
                                                )
                                            }
                                        }
                                        val cats = ir.sarvak.app.data.model.ContactCategory.entries.filter { it.key.isNotEmpty() }
                                        items(count = cats.size) { i ->
                                            val cat = cats[i]
                                            val active = selectedCategoryKey == cat.key
                                            val cCol = ir.sarvak.app.ui.components.categoryColor(cat.key)
                                            val cnt = categoryCounts[cat.key] ?: 0
                                            Row(
                                                modifier = Modifier
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .background(if (active) cCol else extra.cardBg)
                                                    .iosPressScale { selectedCategoryKey = if (active) null else cat.key }
                                                    .padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(
                                                    text = cat.label + if (cat.key == "employee") " · OKR" else "",
                                                    fontFamily = Vazirmatn,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (active) Color.White else extra.bodyText
                                                )
                                                if (cnt > 0) {
                                                    Text(
                                                        text = PersianDate.toPersianDigits(cnt.toString()),
                                                        fontFamily = Vazirmatn,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (active) Color.White.copy(alpha = 0.9f) else cCol
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (selectedCategoryKey != null) {
                                val catObj = ir.sarvak.app.data.model.ContactCategory.fromKey(selectedCategoryKey)
                                item(key = "cat_hdr") {
                                    Text(
                                        text = "${catObj.label} (${PersianDate.toPersianDigits(categoryFiltered.size.toString())})",
                                        fontFamily = Vazirmatn,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ir.sarvak.app.ui.components.categoryColor(catObj.key),
                                        modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp)
                                    )
                                }
                                if (categoryFiltered.isEmpty()) {
                                    item(key = "cat_empty") {
                                        ContactsEmptyCard("هنوز مخاطبی در دسته «${catObj.label}» قرار ندارد. از پروفایل مخاطب می‌توانید دسته‌بندی را تعیین کنید.")
                                    }
                                } else {
                                    items(
                                        count = categoryFiltered.size,
                                        key = { idx -> "cat_${categoryFiltered[idx].contact.uuid}" },
                                        contentType = { "contact_row" }
                                    ) { idx ->
                                        LazyGroupedContactRow(
                                            summary = categoryFiltered[idx],
                                            isFirst = idx == 0,
                                            isLast = idx == categoryFiltered.lastIndex,
                                            onOpenContact = onOpenContact,
                                            onTogglePin = onTogglePinContact,
                                            onDeleteContact = onDeleteContact
                                        )
                                    }
                                }
                            } else {
                            if (pinnedList.isNotEmpty()) {
                                item(key = "pin_header") {
                                    Text(
                                        text = "سنجاق‌شده‌ها",
                                        fontFamily = Vazirmatn,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp)
                                    )
                                }
                                items(
                                    count = pinnedList.size,
                                    key = { idx -> "pin_${pinnedList[idx].contact.uuid}" },
                                    contentType = { "contact_row" }
                                ) { idx ->
                                    LazyGroupedContactRow(
                                        summary = pinnedList[idx],
                                        isFirst = idx == 0,
                                        isLast = idx == pinnedList.lastIndex,
                                        onOpenContact = onOpenContact,
                                        onTogglePin = onTogglePinContact,
                                        onDeleteContact = onDeleteContact
                                    )
                                }
                            }

                            if (recentList.isNotEmpty()) {
                                item(key = "recent_header") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                start = 6.dp,
                                                end = 6.dp,
                                                top = if (pinnedList.isNotEmpty()) 18.dp else 2.dp,
                                                bottom = 8.dp
                                            ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "گفتگوهای اخیر",
                                            fontFamily = Vazirmatn,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                            text = "مشاهده همه",
                                            fontFamily = Vazirmatn,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = extra.action,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null
                                                ) {
                                                    pageQuery = ""
                                                    activeSmartPage = ContactSmartPage.ALL
                                                }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                items(
                                    count = recentList.size,
                                    key = { idx -> "rec_${recentList[idx].contact.uuid}" },
                                    contentType = { "contact_row" }
                                ) { idx ->
                                    LazyGroupedContactRow(
                                        summary = recentList[idx],
                                        isFirst = idx == 0,
                                        isLast = idx == recentList.lastIndex,
                                        onOpenContact = onOpenContact,
                                        onTogglePin = onTogglePinContact,
                                        onDeleteContact = onDeleteContact
                                    )
                                }
                            }

                            if (summaries.size > recentList.size + pinnedList.size) {
                                item(key = "see_all_card") {
                                    Spacer(Modifier.height(14.dp))
                                    Surface(
                                        color = extra.cardBg,
                                        shape = RoundedCornerShape(18.dp),
                                        shadowElevation = 0.5.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .iosPressScale(pressedScale = 0.98f) {
                                                pageQuery = ""
                                                activeSmartPage = ContactSmartPage.ALL
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .clip(CircleShape)
                                                        .background(extra.noteSoft),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Rounded.People, contentDescription = null, tint = extra.note, modifier = Modifier.size(17.dp))
                                                }
                                                Text(
                                                    text = "مشاهده همه ${PersianDate.toPersianDigits(summaries.size.toString())} مخاطب",
                                                    fontFamily = Vazirmatn,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Icon(
                                                Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                                contentDescription = null,
                                                tint = extra.mutedText
                                            )
                                        }
                                    }
                                }
                            }

                            if (summaries.isEmpty()) {
                                item(key = "empty_all") {
                                    ContactsEmptyCard("هنوز مخاطبی اضافه نشده است. از دکمه + پایین یا منوی ··· استفاده کنید.")
                                }
                            }
                            }
                        }
                    }
                }
            } else {
                // ======================================================
                // صفحه اختصاصی هر دسته هوشمند (Push شبیه Apple Reminders)
                // ======================================================
                val pageAccent = accentFor(currentPage)
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LiquidGlassSurface(
                            shape = RoundedCornerShape(999.dp),
                            elevation = 6.dp,
                            modifier = Modifier
                                .height(40.dp)
                                .iosPressScale(pressedScale = 0.94f) {
                                    activeSmartPage = null
                                    pageQuery = ""
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                    contentDescription = "بازگشت",
                                    tint = pageAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    "سروک",
                                    fontFamily = Vazirmatn,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = pageAccent
                                )
                            }
                        }

                        LiquidGlassSurface(
                            shape = CircleShape,
                            elevation = 6.dp,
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

                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(pageAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(currentPage.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        Column {
                            Text(
                                text = currentPage.title,
                                fontFamily = Vazirmatn,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = pageAccent
                            )
                            Text(
                                text = "${PersianDate.toPersianDigits(pageFiltered.size.toString())} ${currentPage.subtitleSuffix}",
                                fontFamily = Vazirmatn,
                                fontSize = 13.sp,
                                color = extra.mutedText
                            )
                        }
                    }

                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        ContactsCapsuleSearchBar(
                            query = pageQuery,
                            onQueryChange = { pageQuery = it },
                            placeholder = "جستجو در ${currentPage.title}...",
                            cursorColor = pageAccent
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 116.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        if (pageFiltered.isEmpty()) {
                            item(key = "page_empty") {
                                ContactsEmptyCard("موردی در بخش «${currentPage.title}» پیدا نشد.")
                            }
                        } else if (isGridView) {
                            val chunked = pageFiltered.chunked(2)
                            items(
                                count = chunked.size,
                                key = { idx -> "pgrid_${currentPage.name}_${chunked[idx].first().contact.uuid}" },
                                contentType = { "gallery_row" }
                            ) { idx ->
                                val pair = chunked[idx]
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(bottom = 12.dp)
                                ) {
                                    pair.forEach { s ->
                                        AppleGalleryCard(
                                            summary = s,
                                            onClick = { onOpenContact(s.contact.uuid) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            items(
                                count = pageFiltered.size,
                                key = { idx -> "plist_${currentPage.name}_${pageFiltered[idx].contact.uuid}" },
                                contentType = { "contact_row" }
                            ) { idx ->
                                LazyGroupedContactRow(
                                    summary = pageFiltered[idx],
                                    isFirst = idx == 0,
                                    isLast = idx == pageFiltered.lastIndex,
                                    onOpenContact = onOpenContact,
                                    onTogglePin = onTogglePinContact,
                                    onDeleteContact = onDeleteContact
                                )
                            }
                        }
                    }
                }
            }
        }

        // منوی Popover شیشه‌ای گوشه بالا
        IosGlassPopoverMenu(
            expanded = showMoreMenu,
            transformOrigin = TransformOrigin(0.15f, 0f),
            onDismiss = { showMoreMenu = false },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 60.dp, end = 16.dp)
                .width(240.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                ContactsMenuRow(
                    label = if (isCloudConnected) "فضای ابری (متصل)" else "بکاپ / فضای ابری",
                    icon = Icons.Rounded.Cloud,
                    tint = if (isCloudConnected) extra.sms else extra.action
                ) { showMoreMenu = false; onOpenCloudSheet() }
                ContactsMenuRow(
                    label = "افزودن مخاطب جدید",
                    icon = Icons.Rounded.People,
                    tint = extra.note
                ) { showMoreMenu = false; onAddContact() }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                ContactsMenuRow(
                    label = "همگام‌سازی مخاطبین و عکس‌ها",
                    icon = Icons.Rounded.Contacts,
                    tint = extra.action
                ) { showMoreMenu = false; onImportPhoneContacts() }
                ContactsMenuRow(
                    label = "ایمپورت اپل و گوگل کیپ",
                    icon = Icons.Rounded.CloudDownload,
                    tint = extra.note
                ) { showMoreMenu = false; onOpenAppleImport() }
                ContactsMenuRow(
                    label = "جزئیات همگام‌سازی",
                    icon = Icons.Rounded.Sync,
                    tint = extra.mutedText
                ) { showMoreMenu = false; onSyncNow() }
            }
        }
    }
}

@Composable
private fun ContactsCapsuleSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    cursorColor: Color
) {
    val extra = LocalSarvakColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(extra.searchBg)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(placeholder, fontFamily = Vazirmatn, fontSize = 15.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        shape = RoundedCornerShape(21.dp),
        shadowElevation = 0.5.dp,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
    ) {
        Text(
            text = message,
            fontFamily = Vazirmatn,
            fontSize = 14.sp,
            color = extra.mutedText,
            modifier = Modifier.padding(24.dp)
        )
    }
}

@Composable
private fun ContactsMenuRow(
    label: String,
    icon: ImageVector,
    tint: Color,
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
        Text(label, fontFamily = Vazirmatn, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

private val MEDIA_FILENAME_REGEX =
    Regex("^[A-Za-z0-9_.\\-]{8,}\\.(jpg|jpeg|png|webp|gif|m4a|mp3|ogg|wav|pdf)$", RegexOption.IGNORE_CASE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LazyGroupedContactRow(
    summary: ContactSummary,
    isFirst: Boolean,
    isLast: Boolean,
    onOpenContact: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteContact: (String) -> Unit
) {
    val extra = LocalSarvakColors.current
    val currentUuid by rememberUpdatedState(summary.contact.uuid)
    val shape = RoundedCornerShape(
        topStart = if (isFirst) 21.dp else 0.dp,
        topEnd = if (isFirst) 21.dp else 0.dp,
        bottomStart = if (isLast) 21.dp else 0.dp,
        bottomEnd = if (isLast) 21.dp else 0.dp
    )
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onTogglePin(currentUuid)
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onDeleteContact(currentUuid)
                    true
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(extra.cardBg)
    ) {
        SwipeToDismissBox(
            state = dismissState,
            backgroundContent = {
                val dir = dismissState.dismissDirection
                if (dir == SwipeToDismissBoxValue.Settled) {
                    Box(modifier = Modifier.fillMaxSize().background(extra.cardBg))
                } else {
                    val isPinSwipe = dir == SwipeToDismissBoxValue.StartToEnd
                    val bg = if (isPinSwipe) extra.note else extra.red
                    val align = if (isPinSwipe) Alignment.CenterStart else Alignment.CenterEnd
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(bg.copy(alpha = 0.92f))
                            .padding(horizontal = 20.dp),
                        contentAlignment = align
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isPinSwipe) Icons.Rounded.PushPin else Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isPinSwipe) (if (summary.contact.isPinned) "لغو سنجاق" else "سنجاق") else "حذف",
                                fontFamily = Vazirmatn,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        ) {
            AppleContactListRow(
                summary = summary,
                onClick = { onOpenContact(currentUuid) }
            )
        }
        if (!isLast) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = extra.hairline,
                modifier = Modifier.padding(start = 72.dp, end = 16.dp)
            )
        }
    }
}

private fun friendlyPreview(last: EntryEntity?, company: String, phone: String): String {
    if (last == null) {
        return listOf(company, phone).filter { it.isNotBlank() }.joinToString(" · ")
            .ifBlank { "بدون یادداشت" }
    }
    if (last.isLocked) return "یادداشت قفل‌شده"
    if (last.mediaType == "audio") {
        return "پیام صوتی · ${MediaUtils.formatDuration(last.mediaDurationMs)}"
    }
    val rawFirst = last.content.lineSequence().firstOrNull().orEmpty().trim()
    val looksLikeFilename = !rawFirst.contains(' ') && (
        MEDIA_FILENAME_REGEX.matches(rawFirst) ||
            (rawFirst.startsWith("img_") && rawFirst.endsWith(".jpg", ignoreCase = true))
        )
    if (last.mediaType == "image" || looksLikeFilename) {
        return if (rawFirst.isBlank() || looksLikeFilename || rawFirst == "تصویر پیوست‌شده") {
            "تصویر پیوست‌شده"
        } else {
            rawFirst
        }
    }
    return rawFirst.ifBlank { last.title.ifBlank { "یادداشت" } }
}

@Composable
private fun AppleContactListRow(
    summary: ContactSummary,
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
            .iosPressClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 44.dp, photoUri = c.avatarUri)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = c.name,
                    fontFamily = Vazirmatn,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (last != null) {
                    Text(
                        text = PersianDate.formatShortDate(last.createdAt),
                        fontFamily = Vazirmatn,
                        fontSize = 12.sp,
                        color = extra.mutedText
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = preview,
                    fontFamily = Vazirmatn,
                    fontSize = 13.5.sp,
                    color = extra.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDirection = if (previewLooksLikePhone) TextDirection.Ltr else TextDirection.Rtl
                    ),
                    modifier = Modifier.weight(1f)
                )
                if (c.category.isNotBlank()) {
                    val catObj = ir.sarvak.app.data.model.ContactCategory.fromKey(c.category)
                    val cCol = ir.sarvak.app.ui.components.categoryColor(c.category)
                    if (catObj != ir.sarvak.app.data.model.ContactCategory.NONE) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(cCol.copy(alpha = 0.13f))
                                .padding(horizontal = 7.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = catObj.label,
                                fontFamily = Vazirmatn,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cCol
                            )
                        }
                    }
                }
                if (summary.openActionsCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(extra.actionSoft)
                            .padding(horizontal = 8.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${PersianDate.toPersianDigits(summary.openActionsCount.toString())} اقدام",
                            fontFamily = Vazirmatn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = extra.action
                        )
                    }
                }
            }
        }
        Spacer(Modifier.width(4.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = null,
            tint = extra.mutedText.copy(alpha = 0.55f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun AppleGalleryCard(
    summary: ContactSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalSarvakColors.current
    val c = summary.contact
    val last = summary.lastEntry
    val preview = remember(last, c.summaryNote) {
        if (last != null) friendlyPreview(last, c.company, c.phone)
        else c.summaryNote.ifBlank { "بدون یادداشت" }
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(136.dp)
                .iosPressScale(pressedScale = 0.96f, onClick = onClick),
            color = extra.cardBg,
            shadowElevation = 1.dp,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 34.dp, photoUri = c.avatarUri)
                    if (c.isPinned) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = extra.note, modifier = Modifier.size(15.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = preview,
                    fontFamily = Vazirmatn,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = extra.bodyText,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = c.name,
            fontFamily = Vazirmatn,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (last != null) PersianDate.formatShortDate(last.createdAt) else c.phone,
            fontFamily = Vazirmatn,
            fontSize = 12.sp,
            color = extra.mutedText,
            style = MaterialTheme.typography.labelSmall.copy(
                textDirection = if (last == null && c.phone.isNotBlank()) TextDirection.Ltr else TextDirection.Rtl
            ),
            maxLines = 1
        )
    }
}
