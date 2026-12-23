package ir.sarvak.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.SmallBadge
import ir.sarvak.app.ui.components.TypePill
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.PersianDate

private enum class ContactFilter(val label: String) {
    ALL("همه"),
    PINNED("سنجاق‌شده"),
    OPEN_ACTION("اقدام باز"),
    DEAL("معامله‌دار"),
    SMS("پیامک‌دار")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    summaries: List<ContactSummary>,
    isSyncing: Boolean,
    isCloudConnected: Boolean,
    onOpenContact: (String) -> Unit,
    onAddContact: () -> Unit,
    onImportPhoneContacts: () -> Unit,
    onSyncNow: () -> Unit
) {
    val extra = LocalSarvakColors.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ContactFilter.ALL) }

    val filtered = remember(summaries, query, filter) {
        summaries.filter { s ->
            val matchFilter = when (filter) {
                ContactFilter.ALL -> true
                ContactFilter.PINNED -> s.contact.isPinned
                ContactFilter.OPEN_ACTION -> s.openActionsCount > 0
                ContactFilter.DEAL -> s.dealsCount > 0
                ContactFilter.SMS -> s.smsCount > 0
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = "سروک",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = if (isCloudConnected) "متصل به هاست اختصاصی" else "حالت آفلاین روی گوشی",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCloudConnected) extra.sms else extra.mutedText
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onImportPhoneContacts) {
                        Icon(
                            imageVector = Icons.Rounded.Contacts,
                            contentDescription = "همگام‌سازی مخاطبین گوشی",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(onClick = onSyncNow, enabled = !isSyncing) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = "همگام‌سازی ابری",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddContact,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "مخاطب جدید")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("جستجو در مخاطبان، شماره و یادداشت‌ها...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = extra.subtleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ContactFilter.entries) { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (summaries.isEmpty()) "هنوز مخاطبی اضافه نشده" else "نتیجه‌ای پیدا نشد",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (summaries.isEmpty()) {
                                "با دکمه بالا مخاطبین گوشی را وارد کنید یا با دکمه + یک مخاطب جدید بسازید."
                            } else {
                                "عبارت جستجو یا فیلتر را تغییر دهید."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = extra.mutedText
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (pinnedList.isNotEmpty()) {
                        item {
                            Text(
                                text = "سنجاق‌شده‌ها",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.note,
                                modifier = Modifier.padding(top = 2.dp, bottom = 2.dp, start = 4.dp)
                            )
                        }
                        items(pinnedList, key = { "pin_" + it.contact.uuid }) { summary ->
                            ContactRowCard(summary = summary, onClick = { onOpenContact(summary.contact.uuid) })
                        }
                    }

                    if (regularList.isNotEmpty()) {
                        item {
                            Text(
                                text = if (pinnedList.isNotEmpty()) "همه مخاطبان" else "مخاطبان (${PersianDate.toPersianDigits(regularList.size.toString())})",
                                style = MaterialTheme.typography.labelMedium,
                                color = extra.mutedText,
                                modifier = Modifier.padding(top = if (pinnedList.isNotEmpty()) 10.dp else 2.dp, bottom = 2.dp, start = 4.dp)
                            )
                        }
                        items(regularList, key = { it.contact.uuid }) { summary ->
                            ContactRowCard(summary = summary, onClick = { onOpenContact(summary.contact.uuid) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactRowCard(
    summary: ContactSummary,
    onClick: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val c = summary.contact
    val last = summary.lastEntry

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extra.subtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(name = c.name, colorIndex = c.avatarColor, size = 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (c.isPinned) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .padding(end = 2.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = c.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (last != null) {
                        Text(
                            text = PersianDate.formatShortDate(last.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = extra.mutedText
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (last != null) {
                        TypePill(last.type)
                        Text(
                            text = last.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Text(
                            text = listOf(c.company, c.phone).filter { it.isNotBlank() }.joinToString(" · ")
                                .ifBlank { "بدون یادداشت — برای شروع ضربه بزنید" },
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (summary.openActionsCount > 0) {
                        SmallBadge(
                            text = "${PersianDate.toPersianDigits(summary.openActionsCount.toString())} اقدام",
                            bg = extra.actionSoft,
                            fg = extra.action
                        )
                    }
                }
            }
        }
    }
}
