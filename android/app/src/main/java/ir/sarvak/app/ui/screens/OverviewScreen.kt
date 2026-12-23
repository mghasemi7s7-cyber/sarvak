package ir.sarvak.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.ui.components.SmallBadge
import ir.sarvak.app.ui.components.TypePill
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.PersianDate

@Composable
fun OverviewScreen(
    stats: OverviewStats,
    activeTab: String,
    items: List<OverviewEntryItem>,
    onTabChange: (String) -> Unit,
    onOpenContact: (String) -> Unit,
    onToggleDone: (EntryEntity) -> Unit
) {
    val extra = LocalSarvakColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "پیگیری‌ها",
            style = MaterialTheme.typography.displaySmall,
            modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppleStatTile("مخاطبان", PersianDate.toPersianDigits(stats.contactsCount.toString()), MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
            AppleStatTile("اقدامات باز", PersianDate.toPersianDigits(stats.openActionsCount.toString()), extra.action, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppleStatTile("جمع معاملات", PersianDate.formatMoney(stats.dealsTotalAmount).ifBlank { "۰ تومان" }, extra.deal, Modifier.weight(1.4f), compact = true)
            AppleStatTile("عکس و ویس", PersianDate.toPersianDigits(stats.mediaCount.toString()), extra.mediaOrange, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val tabs = listOf(
                "actions" to "اقدامات",
                "deals" to "معاملات",
                "sms" to "سابقه پیامک",
                "media" to "عکس و ویس"
            )
            items(tabs) { (key, lbl) ->
                FilterChip(
                    selected = activeTab == key,
                    onClick = { onTabChange(key) },
                    label = { Text(lbl) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("موردی در این بخش ثبت نشده است.", style = MaterialTheme.typography.bodyMedium, color = extra.mutedText)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 110.dp)
            ) {
                items(
                    count = items.size,
                    key = { idx -> items[idx].entry.uuid }
                ) { idx ->
                    val item = items[idx]
                    val e = item.entry
                    val isFirst = idx == 0
                    val isLast = idx == items.lastIndex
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
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenContact(e.contactUuid) }
                                    .padding(13.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                if (e.type == EntryType.ACTION) {
                                    Icon(
                                        imageVector = if (e.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (e.isDone) extra.feedback else extra.note,
                                        modifier = Modifier
                                            .padding(top = 2.dp, end = 8.dp)
                                            .size(22.dp)
                                            .clickable { onToggleDone(e) }
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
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
                                            Text(item.contactName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            TypePill(e.type)
                                        }
                                        Text(PersianDate.formatShortDate(e.createdAt), style = MaterialTheme.typography.labelSmall, color = extra.mutedText)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = e.content,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (e.type == EntryType.ACTION && e.isDone) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (e.type == EntryType.ACTION && e.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (e.amount != null) SmallBadge(PersianDate.formatMoney(e.amount), extra.dealSoft, extra.deal)
                                        if (e.mediaType == "audio") SmallBadge("ویس · ${MediaUtils.formatDuration(e.mediaDurationMs)}", extra.mediaSoft, extra.mediaOrange)
                                        if (e.mediaType == "image") SmallBadge("تصویر", extra.noteSoft, extra.note)
                                        if (e.sentViaSms) SmallBadge("✓ ${e.smsStatus.label}", extra.smsSoft, extra.sms)
                                    }
                                }
                            }
                            if (!isLast) {
                                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleStatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val extra = LocalSarvakColors.current
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = extra.cardBg) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = extra.mutedText)
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineSmall,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
