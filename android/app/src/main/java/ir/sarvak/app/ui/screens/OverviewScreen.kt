package ir.sarvak.app.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.ui.theme.Vazirmatn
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
    val isDark = extra.groupedBg == Color(0xFF000000)

    val tabs = remember {
        listOf(
            "actions" to "اقدامات",
            "deals" to "معاملات",
            "sms" to "پیامک‌ها",
            "media" to "رسانه"
        )
    }
    val selectedIndex = tabs.indexOfFirst { it.first == activeTab }.coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "پیگیری‌ها",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 14.dp)
        )

        // خلاصه آرام و یکدست (بدون تکرار تعداد کل مخاطبان و بدون رنگ‌بندی شلوغ)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = extra.cardBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MinimalStatCell(
                    label = "اقدامات باز",
                    value = PersianDate.toPersianDigits(stats.openActionsCount.toString()),
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.width(0.5.dp).height(34.dp).background(extra.hairline))
                MinimalStatCell(
                    label = "جمع معاملات",
                    value = PersianDate.formatMoney(stats.dealsTotalAmount).ifBlank { "۰ تومان" },
                    compact = true,
                    modifier = Modifier.weight(1.35f)
                )
                Box(modifier = Modifier.width(0.5.dp).height(34.dp).background(extra.hairline))
                MinimalStatCell(
                    label = "عکس و ویس",
                    value = PersianDate.toPersianDigits(stats.mediaCount.toString()),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // کنترل سگمنت دقیق iOS با کپسول سفید لغزنده
        val trackBg = if (isDark) Color(0xFF1C1C1E) else Color(0xFFE9E9EE)
        val thumbBg = if (isDark) Color(0xFF3A3A3C) else Color.White
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(999.dp))
                .background(trackBg)
                .padding(3.dp)
        ) {
            val segW = maxWidth / tabs.size
            val offsetX by animateDpAsState(
                targetValue = segW * selectedIndex,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
                label = "ovSegSlide"
            )
            Box(
                modifier = Modifier
                    .offset(x = offsetX)
                    .width(segW)
                    .height(34.dp)
                    .shadow(2.dp, RoundedCornerShape(999.dp), spotColor = Color.Black.copy(alpha = 0.08f))
                    .clip(RoundedCornerShape(999.dp))
                    .background(thumbBg)
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                tabs.forEach { (key, lbl) ->
                    val selected = activeTab == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onTabChange(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = lbl,
                            fontFamily = Vazirmatn,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(bottom = 110.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = "موردی در این بخش ثبت نشده است.",
                    fontFamily = Vazirmatn,
                    fontSize = 14.5.sp,
                    color = extra.mutedText
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 112.dp)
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
                        topStart = if (isFirst) 22.dp else 0.dp,
                        topEnd = if (isFirst) 22.dp else 0.dp,
                        bottomStart = if (isLast) 22.dp else 0.dp,
                        bottomEnd = if (isLast) 22.dp else 0.dp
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
                                    .iosPressClickable { onOpenContact(e.contactUuid) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                if (e.type == EntryType.ACTION) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp, end = 12.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(if (e.isDone) extra.note else Color.Transparent)
                                            .border(1.8.dp, if (e.isDone) extra.note else Color(0xFFC7C7CC), CircleShape)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { onToggleDone(e) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (e.isDone) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = item.contactName,
                                            fontFamily = Vazirmatn,
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = PersianDate.formatShortDate(e.createdAt),
                                            fontFamily = Vazirmatn,
                                            fontSize = 12.sp,
                                            color = extra.mutedText
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = e.content,
                                        fontFamily = Vazirmatn,
                                        fontSize = 14.sp,
                                        lineHeight = 21.sp,
                                        textDecoration = if (e.type == EntryType.ACTION && e.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (e.type == EntryType.ACTION && e.isDone) extra.mutedText else extra.bodyText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val metaParts = buildList {
                                        e.amount?.let { add(PersianDate.formatMoney(it)) }
                                        if (e.mediaType == "audio") add("ویس · ${MediaUtils.formatDuration(e.mediaDurationMs)}")
                                        if (e.mediaType == "image") add("تصویر")
                                        if (e.sentViaSms) add(e.smsStatus.label)
                                    }
                                    if (metaParts.isNotEmpty()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = metaParts.joinToString(" · "),
                                            fontFamily = Vazirmatn,
                                            fontSize = 12.sp,
                                            color = extra.mutedText
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                                    contentDescription = null,
                                    tint = Color(0xFFC7C7CC),
                                    modifier = Modifier.padding(top = 4.dp).size(13.dp)
                                )
                            }
                            if (!isLast) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = extra.hairline,
                                    modifier = Modifier.padding(start = if (e.type == EntryType.ACTION) 50.dp else 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val extra = LocalSarvakColors.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = Vazirmatn,
            fontSize = if (compact) 15.sp else 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontFamily = Vazirmatn,
            fontSize = 12.sp,
            color = extra.mutedText,
            maxLines = 1
        )
    }
}
