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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.ui.components.AppleSmartFolderCard
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.PersianDate

private enum class ContactFilter { ALL, PINNED, OPEN_ACTION, DEAL, SMS, MEDIA }

@Composable
fun ContactsScreen(
    summaries: List<ContactSummary>,
    stats: OverviewStats,
    isSyncing: Boolean,
    isCloudConnected: Boolean,
    onOpenContact: (String) -> Unit,
    onAddContact: () -> Unit,
    onImportPhoneContacts: () -> Unit,
    onOpenAppleImport: () -> Unit,
    onSyncNow: () -> Unit
) {
    val extra = LocalSarvakColors.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ContactFilter.ALL) }
    var isGridView by remember { mutableStateOf(false) }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(extra.groupedBg)
    ) {
        // نوار بالای دقیقاً شبیه Apple Notes با عنوان بزرگ
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "سروک",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (isCloudConnected) "همگام با هاست اختصاصی" else "حالت آفلاین روی گوشی",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCloudConnected) extra.sms else extra.mutedText
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenAppleImport) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDownload,
                        contentDescription = "ایمپورت یادداشت‌های اپل",
                        tint = extra.note
                    )
                }
                IconButton(onClick = { isGridView = !isGridView }) {
                    Icon(
                        imageVector = if (isGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                        contentDescription = "تغییر نما",
                        tint = extra.note
                    )
                }
                IconButton(onClick = onImportPhoneContacts) {
                    Icon(
                        imageVector = Icons.Rounded.Contacts,
                        contentDescription = "همگام‌سازی مخاطبین گوشی",
                        tint = extra.note
                    )
                }
                IconButton(onClick = onSyncNow, enabled = !isSyncing) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = extra.note
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = "همگام‌سازی ابری",
                            tint = extra.note
                        )
                    }
                }
            }
        }

        // نوار جستجوی کپسولی iOS
        Surface(
            color = extra.searchBg,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(38.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = extra.mutedText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "جستجو",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.mutedText
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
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
                            .clickable { query = "" }
                    )
                }
            }
        }

        // لیست اصلی + کارت‌های پوشه هوشمند (Apple Smart Folders Grid)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("موردی پیدا نشد", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "با دکمه + پایین مخاطب جدید بسازید یا از آیکون بالای صفحه مخاطبین گوشی، یادداشت‌های اپل یا گوگل کیپ را وارد کنید.",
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
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                val chunked = filtered.chunked(2)
                items(
                    count = chunked.size,
                    key = { idx -> "grid_" + chunked[idx].first().contact.uuid }
                ) { idx ->
                    val pair = chunked[idx]
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }
                    items(
                        count = pinnedList.size,
                        key = { idx -> "pin_" + pinnedList[idx].contact.uuid }
                    ) { idx ->
                        val s = pinnedList[idx]
                        val isFirst = idx == 0
                        val isLast = idx == pinnedList.lastIndex
                        val shape = RoundedCornerShape(
                            topStart = if (isFirst) 14.dp else 0.dp,
                            topEnd = if (isFirst) 14.dp else 0.dp,
                            bottomStart = if (isLast) 14.dp else 0.dp,
                            bottomEnd = if (isLast) 14.dp else 0.dp
                        )
                        Surface(
                            color = extra.cardBg,
                            shape = shape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                AppleContactListRow(
                                    summary = s,
                                    onClick = { onOpenContact(s.contact.uuid) }
                                )
                                if (!isLast) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = extra.hairline,
                                        modifier = Modifier.padding(start = 64.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (regularList.isNotEmpty()) {
                    item(key = "reg_header") {
                        Text(
                            text = if (pinnedList.isNotEmpty()) "همه مخاطبان" else "یادداشت‌های مخاطبان",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = if (pinnedList.isNotEmpty()) 10.dp else 4.dp, bottom = 4.dp)
                        )
                    }
                    items(
                        count = regularList.size,
                        key = { idx -> "reg_" + regularList[idx].contact.uuid }
                    ) { idx ->
                        val s = regularList[idx]
                        val isFirst = idx == 0
                        val isLast = idx == regularList.lastIndex
                        val shape = RoundedCornerShape(
                            topStart = if (isFirst) 14.dp else 0.dp,
                            topEnd = if (isFirst) 14.dp else 0.dp,
                            bottomStart = if (isLast) 14.dp else 0.dp,
                            bottomEnd = if (isLast) 14.dp else 0.dp
                        )
                        Surface(
                            color = extra.cardBg,
                            shape = shape,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                AppleContactListRow(
                                    summary = s,
                                    onClick = { onOpenContact(s.contact.uuid) }
                                )
                                if (!isLast) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = extra.hairline,
                                        modifier = Modifier.padding(start = 64.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // نوار پایین شبیه Apple Notes (شمارنده + آیکون نوشتن جدید زردرنگ)
        HorizontalDivider(thickness = 0.5.dp, color = extra.hairline)
        Surface(
            color = extra.cardBg.copy(alpha = 0.94f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${PersianDate.toPersianDigits(summaries.size.toString())} مخاطب · ${PersianDate.toPersianDigits(stats.totalEntriesCount.toString())} یادداشت",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.mutedText
                )
                IconButton(onClick = onAddContact) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "مخاطب جدید",
                        tint = extra.note,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AppleContactListRow(
    summary: ContactSummary,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val c = summary.contact
    val last = summary.lastEntry
    val preview = when {
        last == null -> listOf(c.company, c.phone).filter { it.isNotBlank() }.joinToString(" · ")
            .ifBlank { "بدون یادداشت" }
        last.mediaType == "audio" -> "یادداشت صوتی · ${ir.sarvak.app.util.MediaUtils.formatDuration(last.mediaDurationMs)}"
        last.mediaType == "image" -> "تصویر: ${last.content}"
        else -> last.content.lineSequence().firstOrNull().orEmpty()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 38.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = c.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (last != null) {
                    Text(
                        text = PersianDate.formatShortDate(last.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.mutedText
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodySmall,
                    color = extra.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (summary.openActionsCount > 0) {
                    Text(
                        text = PersianDate.toPersianDigits(summary.openActionsCount.toString()),
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.action
                    )
                }
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = null,
            tint = extra.mutedText.copy(alpha = 0.6f),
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
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick),
            color = extra.cardBg,
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 28.dp)
                    if (c.isPinned) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = extra.note, modifier = Modifier.size(14.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = last?.content ?: (c.summaryNote.ifBlank { "بدون یادداشت" }),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = c.name,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (last != null) PersianDate.formatShortDate(last.createdAt) else c.phone,
            style = MaterialTheme.typography.labelSmall,
            color = extra.mutedText,
            maxLines = 1
        )
    }
}
