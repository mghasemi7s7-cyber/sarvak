package ir.sarvak.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.ui.components.iosPressClickable
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.BalanceCalculator
import ir.sarvak.app.util.FollowFilter
import ir.sarvak.app.util.FollowSection
import ir.sarvak.app.util.FollowUps
import ir.sarvak.app.util.PersianDate

/**
 * «پیگیری‌ها»: فقط چیزهایی که کاری از شما می‌خواهند.
 * دایره‌ی کنار هر ردیف برگه‌ی «نتیجه» را باز می‌کند.
 */
@Composable
fun OverviewScreen(
    items: List<OverviewEntryItem>,
    onOpen: (EntryEntity) -> Unit,
    onOutcome: (entry: EntryEntity, done: Boolean, remindAt: Long?, result: String) -> Unit,
    onReopen: (EntryEntity) -> Unit
) {
    val extra = LocalSarvakColors.current
    var filterName by rememberSaveable { mutableStateOf(FollowFilter.ALL.name) }
    val filter = FollowFilter.valueOf(filterName)
    var showDone by rememberSaveable { mutableStateOf(false) }
    var target by remember { mutableStateOf<OverviewEntryItem?>(null) }
    val now = System.currentTimeMillis()
    val groups = remember(items, filter) { FollowUps.open(items, filter, now) }
    val done = remember(items, filter) {
        items.filter { it.entry.isDone && FollowUps.isFollowable(it.entry) && FollowUps.matches(it.entry, filter) }
            .sortedByDescending { it.entry.updatedAt }.take(50)
    }
    val money = remember(items) { BalanceCalculator.compute(items.map { it.entry }) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        item(key = "title") {
            Text(
                text = "پیگیری‌ها",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 14.dp)
            )
            Segments(FollowFilter.entries.map { it.label }, filter.ordinal) { filterName = FollowFilter.entries[it].name }
        }

        if (filter == FollowFilter.MONEY) {
            item(key = "money") {
                Spacer(Modifier.height(14.dp))
                Surface(color = extra.cardBg, shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(vertical = 14.dp)) {
                        MoneyCell("طلب شما", money.paidTotal, extra.deal, Modifier.weight(1f))
                        MoneyCell("بدهی شما", money.receivedTotal, extra.red, Modifier.weight(1f))
                    }
                }
            }
        }

        FollowSection.entries.forEach { section ->
            val rows = groups[section].orEmpty()
            if (rows.isNotEmpty()) {
                item(key = "h_$section") {
                    SectionTitle(section.label, rows.size, if (section == FollowSection.DUE) extra.red else extra.mutedText)
                }
                item(key = "s_$section") {
                    FollowCard(rows, now, onOpen, onCircle = { target = it })
                }
            }
        }

        if (groups.isEmpty()) {
            item(key = "empty") {
                Text(
                    text = "چیزی برای پیگیری نیست.",
                    color = extra.mutedText,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 72.dp, bottom = 24.dp)
                )
            }
        }

        if (done.isNotEmpty()) {
            item(key = "done_toggle") {
                TextButton(onClick = { showDone = !showDone }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(
                        if (showDone) "پنهان کردن انجام‌شده‌ها" else "نمایش انجام‌شده‌ها (${PersianDate.toPersianDigits(done.size.toString())})",
                        color = extra.noteText
                    )
                }
            }
            if (showDone) item(key = "done") { FollowCard(done, now, onOpen, onCircle = { onReopen(it.entry) }) }
        }
    }

    target?.let { item ->
        OutcomeSheet(
            item = item,
            onDismiss = { target = null },
            onOutcome = { done2, at, result -> target = null; onOutcome(item.entry, done2, at, result) }
        )
    }
}

@Composable
private fun Segments(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val extra = LocalSarvakColors.current
    val isDark = extra.groupedBg == Color(0xFF000000)
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(999.dp))
            .background(if (isDark) Color(0xFF1C1C1E) else Color(0xFFE9E9EE)).padding(3.dp)
    ) {
        labels.forEachIndexed { i, label ->
            Box(
                Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(999.dp))
                    .background(if (i != selected) Color.Transparent else if (isDark) Color(0xFF3A3A3C) else Color.White)
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center
            ) {
                Text(label, fontSize = 14.sp, fontWeight = if (i == selected) FontWeight.SemiBold else FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun SectionTitle(label: String, count: Int, countColor: Color) {
    Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 8.dp, top = 20.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp), color = MaterialTheme.colorScheme.onBackground)
        Text(PersianDate.toPersianDigits(count.toString()), color = countColor, fontSize = 17.sp)
    }
}

@Composable
private fun MoneyCell(label: String, value: Long, color: Color, modifier: Modifier) {
    val extra = LocalSarvakColors.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(PersianDate.formatMoney(value).ifBlank { "۰ تومان" }, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 13.sp, color = extra.mutedText)
    }
}

@Composable
private fun FollowCard(rows: List<OverviewEntryItem>, now: Long, onOpen: (EntryEntity) -> Unit, onCircle: (OverviewEntryItem) -> Unit) {
    val extra = LocalSarvakColors.current
    Surface(color = extra.cardBg, shape = RoundedCornerShape(26.dp), modifier = Modifier.fillMaxWidth()) {
        Column {
            rows.forEachIndexed { index, item ->
                val e = item.entry
                Row(
                    Modifier.fillMaxWidth().iosPressClickable { onOpen(e) }.padding(start = 16.dp, end = 18.dp, top = 12.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        Modifier.size(32.dp).clip(CircleShape).clickable { onCircle(item) }
                            .semantics { contentDescription = if (e.isDone) "برگرداندن" else "ثبت نتیجه" },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier.size(24.dp).clip(CircleShape)
                                .background(if (e.isDone) extra.note else Color.Transparent)
                                .border(1.8.dp, if (e.isDone) extra.note else Color(0xFFC7C7CC), CircleShape),
                            contentAlignment = Alignment.Center
                        ) { if (e.isDone) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(15.dp)) }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            followTitle(e), fontSize = 17.sp, lineHeight = 24.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            color = if (e.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (e.isDone) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Text(item.contactName, fontSize = 15.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (e.type == EntryType.DEAL && !e.isLocked) {
                            val owed = BalanceCalculator.compute(listOf(e.copy(isDone = false))).receivedTotal == 0L
                            Text(
                                "${if (owed) "طلب" else "بدهی"} ${PersianDate.formatMoney(e.amount)}",
                                fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (owed) extra.deal else extra.red
                            )
                        }
                        FollowUps.dueOf(e)?.let { due ->
                            val late = !e.isDone && due < now
                            Text(
                                "${PersianDate.formatShortDate(due)} · ${PersianDate.formatTime(due)}",
                                fontSize = 14.sp, color = if (late) extra.red else extra.mutedText
                            )
                        }
                    }
                }
                if (index != rows.lastIndex) HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 58.dp, end = 18.dp))
            }
        }
    }
}

private fun followTitle(e: EntryEntity): String =
    if (e.isLocked) "یادداشت قفل‌شده"
    else e.title.ifBlank { e.content.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty() }.ifBlank { e.type.label }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun OutcomeSheet(item: OverviewEntryItem, onDismiss: () -> Unit, onOutcome: (done: Boolean, remindAt: Long?, result: String) -> Unit) {
    val extra = LocalSarvakColors.current
    var result by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = extra.cardBg, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().imePadding().padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(followTitle(item.entry), style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
            OutlinedTextField(
                value = result, onValueChange = { result = it }, label = { Text("نتیجه (اختیاری)") },
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onOutcome(true, null, result) },
                colors = ButtonDefaults.buttonColors(containerColor = extra.note, contentColor = Color(0xFF1C1C1E)),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text(if (item.entry.type == EntryType.DEAL) "تسویه شد" else "انجام شد", fontSize = 17.sp) }
            Text("دوباره یادآوری کن", color = extra.mutedText, fontSize = 14.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FollowUps.snoozeOptions(System.currentTimeMillis()).forEach { (label, at) ->
                    Surface(color = extra.groupedBg, shape = RoundedCornerShape(999.dp), modifier = Modifier.clickable { onOutcome(false, at, result) }) {
                        Text(label, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                }
            }
        }
    }
}
