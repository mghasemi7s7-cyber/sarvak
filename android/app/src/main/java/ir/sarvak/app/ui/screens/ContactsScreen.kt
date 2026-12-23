package ir.sarvak.app.ui.screens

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
import ir.sarvak.app.ui.components.LiquidGlassSurface
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate

private enum class ContactFilter { ALL, PINNED, OPEN_ACTION, DEAL, SMS, MEDIA }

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
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ContactFilter.ALL) }
    var isGridView by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    val pinnedCount = remember(summaries) { summaries.count { it.contact.isPinned } }

    val filtered = remember(summaries, query, filter) {
        summaries.filter { s ->
            val matchFilter = when (filter) {
                ContactFilter.ALL -> true
                ContactFilter.PINNED -> s.contact.isPinned
                ContactFilter.OPEN_ACTION -> s.openActionsCount > 0
                ContactFilter.DEAL -> s.dealsCount > 0
                ContactFilter.SMS -> s.smsCount > 0
                ContactFilter.MEDIA -> s.mediaCount > 0
            }
            if (!matchFilter) return@filter false
            val q = query.trim().lowercase()
            if (q.isEmpty()) return@filter true
            listOf(
                s.contact.name,
                s.contact.phone,
                s.contact.company,
                s.contact.tags,
                s.contact.summaryNote,
                s.lastEntry?.content ?: ""
            ).any { it.lowercase().contains(q) }
        }
    }

    val pinnedList = remember(filtered) { filtered.filter { it.contact.isPinned } }
    val regularList = remember(filtered) { filtered.filter { !it.contact.isPinned } }

    Box(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // هدر خلوت دقیقاً مطابق iOS 26 (عنوان بزرگ + وضعیت زیر آن / ۲ دکمه دایره‌ای شیشه‌ای)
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
                        elevation = 8.dp,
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
                        elevation = 8.dp,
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

            // نوار جستجوی کپسولی نیمه‌شفاف (height: 44dp, radius: 999dp, rgba(118,118,128,0.10))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(extra.searchBg)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = extra.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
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
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(extra.note),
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
                                ) { query = "" }
                        )
                    }
                }
            }

            // محتوای اسکرول‌شونده کاملاً Lazy: شبکه ۲×۳ هوشمند + لیست‌های یکپارچه سفید با عملکرد ۶۰/۱۲۰ فریم
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item(key = "smart_grid") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(bottom = 14.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppleSmartFolderCard(
                                title = "همه مخاطبان",
                                count = summaries.size,
                                icon = Icons.Rounded.People,
                                iconTint = extra.note,
                                isSelected = filter == ContactFilter.ALL,
                                onClick = { filter = ContactFilter.ALL },
                                modifier = Modifier.weight(1f)
                            )
                            AppleSmartFolderCard(
                                title = "سنجاق‌شده",
                                count = pinnedCount,
                                icon = Icons.Rounded.PushPin,
                                iconTint = extra.mediaOrange,
                                isSelected = filter == ContactFilter.PINNED,
                                onClick = { filter = if (filter == ContactFilter.PINNED) ContactFilter.ALL else ContactFilter.PINNED },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppleSmartFolderCard(
                                title = "اقدامات باز",
                                count = stats.openActionsCount,
                                icon = Icons.Rounded.Checklist,
                                iconTint = extra.action,
                                isSelected = filter == ContactFilter.OPEN_ACTION,
                                onClick = { filter = if (filter == ContactFilter.OPEN_ACTION) ContactFilter.ALL else ContactFilter.OPEN_ACTION },
                                modifier = Modifier.weight(1f)
                            )
                            AppleSmartFolderCard(
                                title = "معاملات",
                                count = stats.dealsCount,
                                icon = Icons.Rounded.Paid,
                                iconTint = extra.deal,
                                isSelected = filter == ContactFilter.DEAL,
                                onClick = { filter = if (filter == ContactFilter.DEAL) ContactFilter.ALL else ContactFilter.DEAL },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppleSmartFolderCard(
                                title = "پیامک‌دار",
                                count = stats.smsCount,
                                icon = Icons.Rounded.Sms,
                                iconTint = extra.sms,
                                isSelected = filter == ContactFilter.SMS,
                                onClick = { filter = if (filter == ContactFilter.SMS) ContactFilter.ALL else ContactFilter.SMS },
                                modifier = Modifier.weight(1f)
                            )
                            AppleSmartFolderCard(
                                title = "عکس و ویس",
                                count = stats.mediaCount,
                                icon = Icons.Rounded.PermMedia,
                                iconTint = extra.red,
                                isSelected = filter == ContactFilter.MEDIA,
                                onClick = { filter = if (filter == ContactFilter.MEDIA) ContactFilter.ALL else ContactFilter.MEDIA },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item(key = "empty") {
                        Surface(
                            color = extra.cardBg,
                            shape = RoundedCornerShape(21.dp),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("موردی پیدا نشد", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "با دکمه پایین مخاطب جدید بسازید یا از منوی ··· بالای صفحه مخاطبین گوشی را وارد کنید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extra.mutedText
                                )
                            }
                        }
                    }
                } else if (isGridView) {
                    item(key = "gallery_header") {
                        Text(
                            text = "نمای گالری",
                            fontFamily = Vazirmatn,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                        )
                    }
                    val chunked = filtered.chunked(2)
                    items(
                        count = chunked.size,
                        key = { idx -> "grid_" + chunked[idx].first().contact.uuid },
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
                    if (pinnedList.isNotEmpty()) {
                        item(key = "pin_header") {
                            Text(
                                text = "سنجاق‌شده‌ها",
                                fontFamily = Vazirmatn,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 2.dp, bottom = 8.dp)
                            )
                        }
                        items(
                            count = pinnedList.size,
                            key = { idx -> "pin_${pinnedList[idx].contact.uuid}" },
                            contentType = { "contact_row" }
                        ) { idx ->
                            val s = pinnedList[idx]
                            LazyGroupedContactRow(
                                summary = s,
                                isFirst = idx == 0,
                                isLast = idx == pinnedList.lastIndex,
                                onOpenContact = onOpenContact,
                                onTogglePin = onTogglePinContact,
                                onDeleteContact = onDeleteContact
                            )
                        }
                    }

                    if (regularList.isNotEmpty()) {
                        item(key = "reg_header") {
                            Text(
                                text = if (pinnedList.isNotEmpty()) "همه مخاطبان" else "مخاطبان",
                                fontFamily = Vazirmatn,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(
                                    start = 6.dp,
                                    end = 6.dp,
                                    top = if (pinnedList.isNotEmpty()) 16.dp else 2.dp,
                                    bottom = 8.dp
                                )
                            )
                        }
                        items(
                            count = regularList.size,
                            key = { idx -> "reg_${regularList[idx].contact.uuid}" },
                            contentType = { "contact_row" }
                        ) { idx ->
                            val s = regularList[idx]
                            LazyGroupedContactRow(
                                summary = s,
                                isFirst = idx == 0,
                                isLast = idx == regularList.lastIndex,
                                onOpenContact = onOpenContact,
                                onTogglePin = onTogglePinContact,
                                onDeleteContact = onDeleteContact
                            )
                        }
                    }
                }
            }
        }

        // منوی Popover شیشه‌ای مورف‌شده از دکمه ...
        IosGlassPopoverMenu(
            expanded = showMoreMenu,
            transformOrigin = TransformOrigin(0.15f, 0f),
            onDismiss = { showMoreMenu = false },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 60.dp, end = 16.dp)
                .width(236.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                ContactsMenuRow(
                    label = if (isCloudConnected) "فضای ابری (متصل)" else "بکاپ / فضای ابری",
                    icon = Icons.Rounded.Cloud,
                    tint = if (isCloudConnected) extra.sms else extra.action
                ) { showMoreMenu = false; onOpenCloudSheet() }
                ContactsMenuRow(
                    label = if (isGridView) "نمای فهرست" else "نمای گالری",
                    icon = if (isGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                    tint = extra.note
                ) { showMoreMenu = false; isGridView = !isGridView }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 4.dp))
                ContactsMenuRow(
                    label = "همگام‌سازی مخاطبین گوشی",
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
    Regex("^[0-9a-fA-F\\-]{8,}\\.(jpg|jpeg|png|webp|m4a|mp3|pdf)$")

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
                modifier = Modifier.padding(start = 70.dp, end = 16.dp)
            )
        }
    }
}

private fun friendlyPreview(last: EntryEntity?, company: String, phone: String): String {
    if (last == null) {
        return listOf(company, phone).filter { it.isNotBlank() }.joinToString(" · ")
            .ifBlank { "بدون یادداشت" }
    }
    if (last.isLocked) return "🔒 یادداشت قفل‌شده"
    if (last.mediaType == "audio") {
        return "🎙️ پیام صوتی · ${MediaUtils.formatDuration(last.mediaDurationMs)}"
    }
    val rawFirst = last.content.lineSequence().firstOrNull().orEmpty().trim()
    val looksLikeFilename = MEDIA_FILENAME_REGEX.matches(rawFirst) ||
        (rawFirst.startsWith("img_") && rawFirst.endsWith(".jpg"))
    if (last.mediaType == "image" || looksLikeFilename) {
        return if (rawFirst.isBlank() || looksLikeFilename || rawFirst == "تصویر پیوست‌شده") {
            "📷 تصویر پیوست‌شده"
        } else {
            "📷 $rawFirst"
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
        ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 42.dp)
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
                        fontSize = 12.5.sp,
                        color = extra.mutedText
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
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
                if (summary.openActionsCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(extra.actionSoft)
                            .padding(horizontal = 7.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = PersianDate.toPersianDigits(summary.openActionsCount.toString()),
                            fontFamily = Vazirmatn,
                            fontSize = 11.5.sp,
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
                .height(132.dp)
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
                    ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 30.dp)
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
