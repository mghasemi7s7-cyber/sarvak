package ir.sarvak.app.ui.screens

import ir.sarvak.app.ui.components.rowPressColor
import ir.sarvak.app.ui.components.rememberSwipeGroup
import ir.sarvak.app.ui.components.collapseTitle
import ir.sarvak.app.ui.components.SwipeRow
import ir.sarvak.app.ui.components.SwipeGroup
import ir.sarvak.app.ui.components.SwipeAction
import ir.sarvak.app.ui.components.NotesGlyphs
import ir.sarvak.app.ui.components.NotesBackButton
import ir.sarvak.app.ui.components.HubTitle
import ir.sarvak.app.ui.components.HubSectionHeader
import ir.sarvak.app.ui.components.HubRow
import ir.sarvak.app.ui.components.HubQuietHeader
import ir.sarvak.app.ui.components.HubRecentRow
import ir.sarvak.app.ui.components.HubDivider
import ir.sarvak.app.ui.components.HubCard
import ir.sarvak.app.ui.components.MeetingDays
import ir.sarvak.app.ui.components.MoneyPanel
import ir.sarvak.app.ui.components.ActionColumns
import ir.sarvak.app.ui.components.ActionForm
import ir.sarvak.app.util.ActionLane
import ir.sarvak.app.util.ActionLanes
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import ir.sarvak.app.ui.components.iosPressScale
import ir.sarvak.app.ui.components.LiquidGlassSurface
import androidx.compose.material.icons.rounded.Add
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
import ir.sarvak.app.util.Meeting
import ir.sarvak.app.util.PersianDate

private const val DONE_PAGE = "DONE"

/**
 * «پیگیری‌ها»: پوشه‌ها مثل صفحه‌ی مخاطبان و یادداشت‌ها؛ داخل هر پوشه موعدرسیده‌ها بالا و بقیه زیرشان.
 */
@Composable
fun OverviewScreen(
    items: List<OverviewEntryItem>,
    onOpen: (EntryEntity) -> Unit,
    onOutcome: (entry: EntryEntity, done: Boolean, remindAt: Long?, result: String) -> Unit,
    onReopen: (EntryEntity) -> Unit,
    onAddMeeting: (dayStart: Long?) -> Unit = {},
    onEditAction: (ActionForm) -> Unit = {},
    navigationEnabled: Boolean = true
) {
    var page by rememberSaveable { mutableStateOf<String?>(null) }
    var target by remember { mutableStateOf<OverviewEntryItem?>(null) }
    BackHandler(enabled = navigationEnabled && page != null) { page = null }

    AnimatedContent(
        targetState = page,
        modifier = Modifier.clipToBounds(),
        transitionSpec = { notesPush(back = targetState == null) },
        label = "followNav"
    ) { current ->
        if (current == null) FollowHub(items, underPageDim(), onOpen, { if (!it.entry.isDone) target = it }) { page = it }
        else FollowList(
            items = items,
            filter = if (current == DONE_PAGE) null else FollowFilter.valueOf(current),
            onBack = { page = null },
            onOpen = onOpen,
            onCircle = { if (it.entry.isDone) onReopen(it.entry) else target = it },
            onDone = { onOutcome(it.entry, true, null, "") },
            onAddMeeting = onAddMeeting,
            onEditAction = onEditAction
        )
    }

    target?.let { item ->
        OutcomeSheet(
            item = item,
            onDismiss = { target = null },
            onOutcome = { done, at, result -> target = null; onOutcome(item.entry, done, at, result) }
        )
    }
}

private fun iconOf(filter: FollowFilter): ImageVector = when (filter) {
    FollowFilter.ALL -> NotesGlyphs.Folder
    FollowFilter.MEETING -> Icons.Outlined.CalendarMonth
    FollowFilter.ACTION -> Icons.Outlined.CheckCircle
    FollowFilter.MONEY -> Icons.Outlined.Paid
    FollowFilter.OKR -> Icons.Outlined.TrackChanges
}

@Composable
private fun FollowHub(
    items: List<OverviewEntryItem>,
    modifier: Modifier,
    onOpen: (EntryEntity) -> Unit,
    onOutcome: (OverviewEntryItem) -> Unit,
    onSelect: (String) -> Unit
) {
    val extra = LocalSarvakColors.current
    val now = System.currentTimeMillis()
    val due = remember(items) { FollowFilter.entries.associateWith { FollowUps.dueCount(items, it, now) } }
    val doneCount = remember(items) { FollowUps.done(items).size }
    val recents = remember(items) { FollowUps.recent(items) }
    var collapsed by rememberSaveable { mutableStateOf(false) }
    val state = rememberLazyListState()
    LazyColumn(
        state = state,
        modifier = modifier.fillMaxSize().background(extra.groupedBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 65.dp, bottom = 112.dp)
    ) {
        item(key = "title") {
            val n = due.getValue(FollowFilter.ALL)
            HubTitle("پیگیری‌ها", if (n == 0) "موعد رسیده‌ای نیست" else "${PersianDate.toPersianDigits(n.toString())} موعد رسیده", Modifier.collapseTitle(state))
        }
        item(key = "hdr") { HubSectionHeader("همه دسته‌ها", collapsed) { collapsed = !collapsed } }
        item(key = "folders") {
            AnimatedVisibility(
                visible = !collapsed,
                enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeIn(tween(160)),
                exit = shrinkVertically(spring(dampingRatio = 0.85f, stiffness = 360f)) + fadeOut(tween(120))
            ) {
                HubCard {
                    FollowFilter.entries.forEachIndexed { i, f ->
                        if (i > 0) HubDivider()
                        HubRow(iconOf(f), f.label, due.getValue(f)) { onSelect(f.name) }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        item(key = "done") {
            HubCard { HubRow(Icons.Outlined.DoneAll, "انجام‌شده‌ها", doneCount) { onSelect(DONE_PAGE) } }
            Spacer(Modifier.height(18.dp))
        }
        if (recents.isNotEmpty()) item(key = "recent") {
            HubQuietHeader("آخرین اقدامات و OKRها")
            HubCard {
                recents.forEachIndexed { i, item ->
                    val e = item.entry
                    if (i > 0) HubDivider()
                    HubRecentRow(followTitle(e), PersianDate.formatShortDate(e.updatedAt), onLongClick = { onOutcome(item) }, onClick = { onOpen(e) }, faded = e.isDone) {
                        Icon(
                            when {
                                e.isDone -> Icons.Rounded.Check
                                e.type == EntryType.OKR -> iconOf(FollowFilter.OKR)
                                Meeting.isMeeting(e) -> iconOf(FollowFilter.MEETING)
                                else -> iconOf(FollowFilter.ACTION)
                            },
                            contentDescription = if (e.isDone) "انجام‌شده" else null, tint = extra.mutedText, modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

/** [filter] خالی یعنی پوشه‌ی انجام‌شده‌ها. */
@Composable
private fun FollowList(
    items: List<OverviewEntryItem>,
    filter: FollowFilter?,
    onBack: () -> Unit,
    onOpen: (EntryEntity) -> Unit,
    onCircle: (OverviewEntryItem) -> Unit,
    onDone: (OverviewEntryItem) -> Unit,
    onAddMeeting: (dayStart: Long?) -> Unit,
    onEditAction: (ActionForm) -> Unit
) {
    val extra = LocalSarvakColors.current
    val now = System.currentTimeMillis()
    val groups: List<Pair<String, List<OverviewEntryItem>>> = remember(items, filter) {
        if (filter == null) FollowUps.done(items).let { if (it.isEmpty()) emptyList() else listOf("" to it) }
        else if (filter == FollowFilter.MEETING) Meeting.otherGroups(items, now)
        else FollowUps.open(items, filter, now).map { (section, rows) -> section.label to rows }
    }
    val title = filter?.label ?: "انجام‌شده‌ها"
    val subtitle = if (filter == FollowFilter.MEETING) Meeting.nextLabel(items, now) else if (filter == FollowFilter.MONEY) PersianDate.formatDate(now) else "${PersianDate.toPersianDigits(groups.sumOf { it.second.size }.toString())} مورد"
    val nearDays = remember(items, filter) { if (filter == FollowFilter.MEETING) Meeting.nearDays(items, now) else emptyList() }
    val lanes = remember(items, filter) { if (filter == FollowFilter.ACTION) ActionLanes.columns(items, now) else emptyMap() }
    // در صفحه‌ی اقدامات، لمس هر کار برگه‌ی خودش را باز می‌کند
    val open: (OverviewEntryItem) -> Unit = { if (filter == FollowFilter.ACTION && ActionLanes.isSimple(it.entry)) onEditAction(ActionForm(it, ActionLanes.of(it.entry))) else onOpen(it.entry) }
    val money = remember(items) { BalanceCalculator.compute(items.map { it.entry }) }
    val state = rememberLazyListState()
    val swipeGroup = rememberSwipeGroup(state)
    val titleHidden by remember(state) {
        derivedStateOf {
            val first = state.layoutInfo.visibleItemsInfo.firstOrNull()
            first != null && (first.index > 0 || -first.offset > first.size * 0.55f)
        }
    }

    Box(Modifier.fillMaxSize().background(extra.groupedBg)) {
        LazyColumn(state = state, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 65.dp, bottom = 112.dp)) {
            item(key = "title") { HubTitle(title, subtitle) }
            if (filter == FollowFilter.MONEY) item(key = "ledger") { Column { MoneyPanel(now) } }
            if (filter == FollowFilter.MONEY) item(key = "money") {
                HubSectionHeader("طلب و بدهی آدم‌ها")
                HubCard {
                    Row(Modifier.padding(vertical = 14.dp)) {
                        MoneyCell("طلب شما", money.paidTotal, extra.deal, Modifier.weight(1f))
                        MoneyCell("بدهی شما", money.receivedTotal, extra.red, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            if (filter == FollowFilter.MEETING) item(key = "days") {
                MeetingDays(nearDays, now, onOpen, onOutcome = onCircle, onAdd = { onAddMeeting(it) })
                Spacer(Modifier.height(16.dp))
            }
            if (filter == FollowFilter.ACTION) item(key = "lanes") {
                ActionColumns(lanes, now, ::followTitle, onOpen = open, onOutcome = onCircle, onAdd = { onEditAction(ActionForm(null, it)) })
                Spacer(Modifier.height(16.dp))
            }
            groups.forEach { (label, rows) ->
                if (label.isNotEmpty()) item(key = "h_$label") { Box(Modifier.animateItem()) { HubSectionHeader(label) } }
                items(rows.size, key = { "f_${rows[it].entry.uuid}" }, contentType = { "follow" }) { i ->
                    FollowRow(rows[i], now, i == 0, i == rows.lastIndex, swipeGroup, Modifier.animateItem(), { open(rows[i]) }, onCircle, onDone)
                }
                item(key = "sp_$label") { Spacer(Modifier.height(12.dp).animateItem()) }
            }
            if (groups.isEmpty() && nearDays.all { it.items.isEmpty() } && filter != FollowFilter.MONEY) item(key = "empty") {
                Text(
                    if (filter == null) "هنوز موردی انجام نشده است."
                    else if (filter == FollowFilter.MEETING) "برای گذاشتن جلسه، + زیر همان روز را بزنید."
                    else if (filter == FollowFilter.ACTION) "برای نوشتن کار، + زیر ستون را بزنید."
                    else "چیزی برای پیگیری نیست.",
                    color = extra.mutedText, fontSize = 16.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = if (filter == FollowFilter.MEETING || filter == FollowFilter.ACTION) 24.dp else 72.dp, start = 16.dp, end = 16.dp)
                )
            }
        }
        Box(
            Modifier.fillMaxWidth().height(84.dp).background(
                Brush.verticalGradient(0f to extra.groupedBg, 0.62f to extra.groupedBg.copy(alpha = 0.96f), 1f to extra.groupedBg.copy(alpha = 0f))
            )
        )
        AnimatedVisibility(
            visible = titleHidden,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 3 },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { it / 3 },
            modifier = Modifier.fillMaxWidth().padding(top = 11.dp, start = 76.dp, end = 76.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(title, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, fontSize = 14.sp, lineHeight = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = extra.mutedText)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            NotesBackButton(onClick = onBack)
            if (filter == FollowFilter.MEETING || filter == FollowFilter.ACTION) LiquidGlassSurface(shape = CircleShape, elevation = 5.dp, modifier = Modifier.size(45.dp).iosPressScale(pressedScale = 0.92f) { if (filter == FollowFilter.MEETING) onAddMeeting(null) else onEditAction(ActionForm(null, ActionLane.MINE)) }) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Add, contentDescription = if (filter == FollowFilter.MEETING) "جلسه‌ی تازه" else "اقدام تازه", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp)) }
            }
        }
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

/** ردیف هم‌اندازه‌ی فهرست یادداشت‌ها، با دایره‌ی ثبت نتیجه. */
@Composable
private fun FollowRow(
    item: OverviewEntryItem,
    now: Long,
    isFirst: Boolean,
    isLast: Boolean,
    swipeGroup: SwipeGroup,
    modifier: Modifier,
    onOpen: (EntryEntity) -> Unit,
    onCircle: (OverviewEntryItem) -> Unit,
    onDone: (OverviewEntryItem) -> Unit
) {
    val extra = LocalSarvakColors.current
    val e = item.entry
    val current by rememberUpdatedState(item)
    SwipeRow(
        key = e.uuid,
        group = swipeGroup,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(
            topStart = if (isFirst) 28.dp else 0.dp, topEnd = if (isFirst) 28.dp else 0.dp,
            bottomStart = if (isLast) 28.dp else 0.dp, bottomEnd = if (isLast) 28.dp else 0.dp
        ),
        cardColor = extra.cardBg,
        leading = if (e.isDone) null else SwipeAction(if (e.type == EntryType.DEAL) "تسویه" else "انجام شد", Icons.Rounded.Check, extra.feedback) { onDone(current) }
    ) {
        Row(
            Modifier.fillMaxWidth().iosPressClickable(pressColor = rowPressColor()) { onOpen(e) }.padding(start = 12.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).clickable { onCircle(current) }
                    .semantics { contentDescription = if (e.isDone) "برگرداندن" else "ثبت نتیجه" },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.size(24.dp).clip(CircleShape)
                        .background(if (e.isDone) extra.note else Color.Transparent)
                        .border(1.5.dp, if (e.isDone) extra.note else Color(0xFFC2C2C6), CircleShape),
                    contentAlignment = Alignment.Center
                ) { if (e.isDone) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(15.dp)) }
            }
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    followTitle(e), fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = if (e.isDone) extra.mutedText else MaterialTheme.colorScheme.onSurface
                )
                val due = FollowUps.dueOf(e)
                if (due != null) Text(
                    if (Meeting.isMeeting(e)) Meeting.whenLabel(due) else "${PersianDate.formatShortDate(due)} · ${PersianDate.formatTime(due)}",
                    fontSize = 15.5.sp, lineHeight = 21.sp, maxLines = 1,
                    color = if (!e.isDone && due < now) extra.red else extra.mutedText
                )
                val amount = if (e.type == EntryType.DEAL && !e.isLocked) {
                    val owed = BalanceCalculator.compute(listOf(e.copy(isDone = false))).receivedTotal == 0L
                    "${if (owed) "طلب" else "بدهی"} ${PersianDate.formatMoney(e.amount)}"
                } else null
                if (item.contactName.isNotBlank() || amount != null) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(NotesGlyphs.People, contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(17.dp))
                    Text(
                        listOfNotNull(item.contactName.ifBlank { null }, amount).joinToString(" · "),
                        fontSize = 15.sp, lineHeight = 20.sp, color = extra.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (!isLast) HorizontalDivider(thickness = 0.75.dp, color = extra.hairline, modifier = Modifier.align(Alignment.BottomCenter).padding(start = 60.dp, end = 16.dp))
    }
}

private fun followTitle(e: EntryEntity): String =
    if (e.isLocked) "یادداشت قفل‌شده"
    else if (Meeting.isMeeting(e)) e.content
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
