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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import ir.sarvak.app.util.PersianDate

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = { Text("مرور و پیگیری‌ها", style = MaterialTheme.typography.headlineSmall) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    label = "مخاطبان",
                    value = PersianDate.toPersianDigits(stats.contactsCount.toString()),
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "اقدامات باز",
                    value = PersianDate.toPersianDigits(stats.openActionsCount.toString()),
                    valueColor = extra.action,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    label = "جمع معاملات",
                    value = PersianDate.formatMoney(stats.dealsTotalAmount).ifBlank { "۰ تومان" },
                    valueColor = extra.deal,
                    modifier = Modifier.weight(1.4f),
                    compact = true
                )
                StatCard(
                    label = "پیامک‌ها",
                    value = PersianDate.toPersianDigits(stats.smsCount.toString()),
                    valueColor = extra.sms,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = activeTab == "actions",
                    onClick = { onTabChange("actions") },
                    label = { Text("اقدامات") }
                )
                FilterChip(
                    selected = activeTab == "deals",
                    onClick = { onTabChange("deals") },
                    label = { Text("معاملات") }
                )
                FilterChip(
                    selected = activeTab == "sms",
                    onClick = { onTabChange("sms") },
                    label = { Text("سابقه پیامک") }
                )
            }

            Spacer(Modifier.height(10.dp))

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "هنوز موردی در این بخش ثبت نشده است.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extra.mutedText
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items, key = { it.entry.uuid }) { item ->
                        val e = item.entry
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenContact(e.contactUuid) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extra.subtleBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(13.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                if (e.type == EntryType.ACTION) {
                                    Icon(
                                        imageVector = if (e.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (e.isDone) extra.feedback else extra.action,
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
                                            Text(
                                                text = item.contactName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            TypePill(e.type)
                                        }
                                        Text(
                                            text = PersianDate.formatShortDate(e.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extra.mutedText
                                        )
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        text = e.content,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (e.type == EntryType.ACTION && e.isDone) {
                                                TextDecoration.LineThrough
                                            } else TextDecoration.None
                                        ),
                                        color = if (e.type == EntryType.ACTION && e.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (e.amount != null) {
                                            SmallBadge(PersianDate.formatMoney(e.amount), extra.dealSoft, extra.deal)
                                        }
                                        if (e.sentViaSms) {
                                            SmallBadge("✓ ${e.smsStatus.label}", extra.smsSoft, extra.sms)
                                        }
                                        if (e.dueAt != null && !e.isDone) {
                                            SmallBadge("موعد: ${PersianDate.formatShortDate(e.dueAt)}", extra.actionSoft, extra.action)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val extra = LocalSarvakColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extra.subtleBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = extra.mutedText)
            Spacer(Modifier.height(6.dp))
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
