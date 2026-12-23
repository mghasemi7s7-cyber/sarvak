package ir.sarvak.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.ui.components.ContactAvatar
import ir.sarvak.app.ui.components.SmallBadge
import ir.sarvak.app.ui.components.TypePill
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.colorFor
import ir.sarvak.app.util.PersianDate
import ir.sarvak.app.util.PhoneUtils

private enum class TimelineFilter(val label: String) {
    ALL("همه"),
    NOTE("یادداشت"),
    ACTION("اقدام"),
    FEEDBACK("بازخورد"),
    DEAL("معامله"),
    SMS("پیامک‌ها")
}

private sealed class TimelineRow {
    data class DateHeader(val label: String) : TimelineRow()
    data class EntryItem(val entry: EntryEntity) : TimelineRow()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    contact: ContactEntity,
    entries: List<EntryEntity>,
    pendingSmsConfirmEntry: EntryEntity?,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onEditContact: () -> Unit,
    onAddEntry: (type: EntryType, content: String, amount: Long?, dueAt: Long?, sendSms: Boolean) -> Unit,
    onUpdateEntry: (entry: EntryEntity, newContent: String, newAmount: Long?) -> Unit,
    onToggleDone: (EntryEntity) -> Unit,
    onSendEntrySms: (EntryEntity) -> Unit,
    onConfirmSmsStatus: (EntryEntity, SmsStatus) -> Unit,
    onDeleteEntry: (EntryEntity) -> Unit
) {
    val context = LocalContext.current
    val extra = LocalSarvakColors.current

    var filter by remember { mutableStateOf(TimelineFilter.ALL) }
    var compType by remember { mutableStateOf(EntryType.NOTE) }
    var compText by remember { mutableStateOf("") }
    var compAmountText by remember { mutableStateOf("") }
    var compDueDays by remember { mutableStateOf<Int?>(null) }

    var editingEntry by remember { mutableStateOf<EntryEntity?>(null) }

    val filteredEntries = remember(entries, filter) {
        entries.filter { e ->
            when (filter) {
                TimelineFilter.ALL -> true
                TimelineFilter.NOTE -> e.type == EntryType.NOTE
                TimelineFilter.ACTION -> e.type == EntryType.ACTION
                TimelineFilter.FEEDBACK -> e.type == EntryType.FEEDBACK
                TimelineFilter.DEAL -> e.type == EntryType.DEAL
                TimelineFilter.SMS -> e.sentViaSms && e.smsStatus != SmsStatus.CANCELLED
            }
        }
    }

    val rows = remember(filteredEntries) {
        val out = mutableListOf<TimelineRow>()
        var lastDateLabel = ""
        for (e in filteredEntries) {
            val lbl = PersianDate.formatShortDate(e.createdAt)
            if (lbl != lastDateLabel) {
                out.add(TimelineRow.DateHeader(lbl))
                lastDateLabel = lbl
            }
            out.add(TimelineRow.EntryItem(e))
        }
        out
    }

    val listState = rememberLazyListState()
    LaunchedEffect(rows.size) {
        if (rows.isNotEmpty()) {
            listState.animateScrollToItem(rows.lastIndex)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(onClick = onEditContact)
                    ) {
                        ContactAvatar(name = contact.name, colorIndex = contact.avatarColor, size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = contact.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = listOf(contact.phone, contact.company).filter { it.isNotBlank() }.joinToString(" · ")
                            Text(
                                text = sub.ifBlank { "اطلاعات مخاطب" },
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    if (contact.phone.isNotBlank()) {
                        IconButton(onClick = { PhoneUtils.openDialer(context, contact.phone) }) {
                            Icon(Icons.Rounded.Call, contentDescription = "تماس")
                        }
                    }
                    IconButton(onClick = onTogglePin) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "سنجاق",
                            tint = if (contact.isPinned) MaterialTheme.colorScheme.primary else extra.mutedText
                        )
                    }
                    IconButton(onClick = onEditContact) {
                        Icon(Icons.Rounded.Edit, contentDescription = "ویرایش")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extra.subtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        items(EntryType.entries) { t ->
                            FilterChip(
                                selected = compType == t,
                                onClick = { compType = t },
                                label = { Text(t.label, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }

                    if (compType == EntryType.DEAL) {
                        OutlinedTextField(
                            value = compAmountText,
                            onValueChange = { v -> compAmountText = v.filter { it.isDigit() || it in '۰'..'۹' } },
                            placeholder = { Text("مبلغ معامله (تومان)") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )
                    }

                    if (compType == EntryType.ACTION) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            val opts = listOf(null to "بدون موعد", 0 to "امروز", 1 to "فردا", 3 to "۳ روز دیگر", 7 to "هفته آینده")
                            items(opts) { (days, lbl) ->
                                FilterChip(
                                    selected = compDueDays == days,
                                    onClick = { compDueDays = days },
                                    label = { Text(lbl, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = compText,
                            onValueChange = { compText = it },
                            placeholder = { Text("یادداشت خصوصی برای ${contact.name}...") },
                            maxLines = 4,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = extra.subtleBorder
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        // دکمه سبز: ثبت سابقه + باز کردن در برنامه پیامک‌ها
                        Surface(
                            color = if (compText.isNotBlank()) extra.sms else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(enabled = compText.isNotBlank()) {
                                    val amount = PersianDate.toLatinDigits(compAmountText).toLongOrNull()
                                    val dueAt = compDueDays?.let { System.currentTimeMillis() + it * 86_400_000L }
                                    onAddEntry(compType, compText.trim(), amount, dueAt, true)
                                    compText = ""
                                    compAmountText = ""
                                    compDueDays = null
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Sms,
                                    contentDescription = "ثبت و ارسال در پیامک",
                                    tint = if (compText.isNotBlank()) Color.White else extra.mutedText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // دکمه طلایی: ثبت خصوصی
                        Surface(
                            color = if (compText.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(enabled = compText.isNotBlank()) {
                                    val amount = PersianDate.toLatinDigits(compAmountText).toLongOrNull()
                                    val dueAt = compDueDays?.let { System.currentTimeMillis() + it * 86_400_000L }
                                    onAddEntry(compType, compText.trim(), amount, dueAt, false)
                                    compText = ""
                                    compAmountText = ""
                                    compDueDays = null
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "ثبت خصوصی",
                                    tint = if (compText.isNotBlank()) MaterialTheme.colorScheme.onPrimary else extra.mutedText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // نوار یادآوری حریم خصوصی
            Surface(
                color = extra.privacyBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = extra.note,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "خصوصی — مخاطب این موارد را نمی‌بیند مگر خودتان با دکمه پیامک بفرستید.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // نوار تأیید ثبت سابقه پیامک بعد از برگشت از برنامه پیامک گوشی
            if (pendingSmsConfirmEntry != null) {
                Surface(
                    color = extra.smsSoft,
                    border = BorderStroke(1.dp, extra.sms.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "پیامک ارسال شد؟",
                            style = MaterialTheme.typography.labelLarge,
                            color = extra.sms
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = { onConfirmSmsStatus(pendingSmsConfirmEntry, SmsStatus.CANCELLED) }) {
                                Text("خیر", color = extra.mutedText)
                            }
                            Button(
                                onClick = { onConfirmSmsStatus(pendingSmsConfirmEntry, SmsStatus.SENT) },
                                colors = ButtonDefaults.buttonColors(containerColor = extra.sms),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                            ) {
                                Text("بله، سابقه ثبت شود")
                            }
                        }
                    }
                }
            }

            // فیلتر نوع موارد
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(TimelineFilter.entries) { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            if (rows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "تایم‌لاین ${contact.name} خالی است",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "یادداشت، اقدام، بازخورد یا معامله اول را پایین بنویسید. با دکمه سبز می‌توانید متن را مستقیم به پیامک بفرستید و سابقه آن را نگه دارید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extra.mutedText
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(rows) { row ->
                        when (row) {
                            is TimelineRow.DateHeader -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(99.dp)
                                    ) {
                                        Text(
                                            text = row.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extra.mutedText,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            is TimelineRow.EntryItem -> {
                                TimelineBubble(
                                    entry = row.entry,
                                    onToggleDone = { onToggleDone(row.entry) },
                                    onSendSms = { onSendEntrySms(row.entry) },
                                    onCopy = { PhoneUtils.copyToClipboard(context, row.entry.content) },
                                    onShare = { PhoneUtils.shareText(context, row.entry.content) },
                                    onEdit = { editingEntry = row.entry },
                                    onDelete = { onDeleteEntry(row.entry) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingEntry?.let { target ->
        var editText by remember(target.uuid) { mutableStateOf(target.content) }
        var editAmount by remember(target.uuid) { mutableStateOf(target.amount?.toString() ?: "") }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text("ویرایش ${target.type.label}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editText,
                        onValueChange = { editText = it },
                        label = { Text("متن") },
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (target.type == EntryType.DEAL) {
                        OutlinedTextField(
                            value = editAmount,
                            onValueChange = { v -> editAmount = v.filter { it.isDigit() || it in '۰'..'۹' } },
                            label = { Text("مبلغ (تومان)") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = PersianDate.toLatinDigits(editAmount).toLongOrNull()
                        onUpdateEntry(target, editText.trim(), amt)
                        editingEntry = null
                    },
                    enabled = editText.isNotBlank()
                ) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun TimelineBubble(
    entry: EntryEntity,
    onToggleDone: () -> Unit,
    onSendSms: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val extra = LocalSarvakColors.current
    val accentColor = extra.colorFor(entry.type)
    var menuOpen by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = extra.bubbleBg,
        border = BorderStroke(1.dp, extra.subtleBorder)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // نوار رنگی سمت راست برای تفکیک سریع نوع یادداشت
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(44.dp)
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp, end = 12.dp, top = 11.dp, bottom = 9.dp)
            ) {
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
                        TypePill(entry.type)
                        if (entry.sentViaSms && entry.smsStatus != SmsStatus.CANCELLED) {
                            SmallBadge(
                                text = "✓ ${entry.smsStatus.label}",
                                bg = extra.smsSoft,
                                fg = extra.sms
                            )
                        }
                    }
                    Box {
                        IconButton(
                            onClick = { menuOpen = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "گزینه‌ها",
                                tint = extra.mutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("ارسال با پیامک و ثبت سابقه") },
                                leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null, tint = extra.sms) },
                                onClick = { menuOpen = false; onSendSms() }
                            )
                            DropdownMenuItem(
                                text = { Text("ویرایش") },
                                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                                onClick = { menuOpen = false; onEdit() }
                            )
                            DropdownMenuItem(
                                text = { Text("کپی") },
                                leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                                onClick = { menuOpen = false; onCopy() }
                            )
                            DropdownMenuItem(
                                text = { Text("اشتراک‌گذاری") },
                                leadingIcon = { Icon(Icons.Rounded.Share, contentDescription = null) },
                                onClick = { menuOpen = false; onShare() }
                            )
                            DropdownMenuItem(
                                text = { Text("حذف", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                },
                                onClick = { menuOpen = false; onDelete() }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.Top) {
                    if (entry.type == EntryType.ACTION) {
                        Icon(
                            imageVector = if (entry.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "وضعیت انجام",
                            tint = if (entry.isDone) extra.feedback else extra.action,
                            modifier = Modifier
                                .padding(top = 2.dp, end = 8.dp)
                                .size(22.dp)
                                .clickable(onClick = onToggleDone)
                        )
                    }
                    Text(
                        text = entry.content,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            textDecoration = if (entry.type == EntryType.ACTION && entry.isDone) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            }
                        ),
                        color = if (entry.type == EntryType.ACTION && entry.isDone) {
                            extra.mutedText
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                }

                if (entry.amount != null) {
                    Spacer(Modifier.height(8.dp))
                    SmallBadge(
                        text = "مبلغ: ${PersianDate.formatMoney(entry.amount)}",
                        bg = extra.dealSoft,
                        fg = extra.deal
                    )
                }

                if (entry.dueAt != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "موعد پیگیری: ${PersianDate.formatDate(entry.dueAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.action
                    )
                }

                if (entry.sentViaSms && entry.smsSentAt != null && entry.smsStatus != SmsStatus.CANCELLED) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "ثبت‌شده در پیامک‌ها: ${PersianDate.formatDateTime(entry.smsSentAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.sms
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = PersianDate.formatTime(entry.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.mutedText
                    )
                    Surface(
                        color = extra.smsSoft,
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier.clickable(onClick = onSendSms)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sms,
                                contentDescription = null,
                                tint = extra.sms,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (entry.sentViaSms && entry.smsStatus == SmsStatus.SENT) "ارسال مجدد پیامک" else "ارسال در پیامک",
                                style = MaterialTheme.typography.labelSmall,
                                color = extra.sms
                            )
                        }
                    }
                }
            }
        }
    }
}
