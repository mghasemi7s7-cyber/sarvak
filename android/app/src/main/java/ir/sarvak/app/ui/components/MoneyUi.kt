package ir.sarvak.app.ui.components

import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.automirrored.outlined.Label
import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.sarvak.app.SarvakApp
import ir.sarvak.app.data.Ledger
import ir.sarvak.app.data.MoneyAccount
import ir.sarvak.app.data.MoneyTx
import ir.sarvak.app.ui.theme.LocalSarvakColors
import ir.sarvak.app.util.BankNotice
import ir.sarvak.app.util.FollowUps
import ir.sarvak.app.util.PersianDate
import java.util.UUID

/** برگه‌های مالی از هر جای برنامه (و از اعلان) باز می‌شوند. */
object MoneyUi {
    data class Form(val tx: MoneyTx, val isNew: Boolean)

    var form by mutableStateOf<Form?>(null)
    var accounting by mutableStateOf(false)

    fun add(isIn: Boolean) { form = Form(MoneyTx(amount = 0, isIn = isIn), true) }
    fun edit(tx: MoneyTx) { form = Form(tx, false) }
}

@Composable
fun rememberLedger(): Ledger {
    val context = LocalContext.current
    return remember { (context.applicationContext as SarvakApp).ledger }
}

@Composable
fun MoneyHost(onUndo: (String, suspend () -> Unit) -> Unit) {
    val ledger = rememberLedger()
    val context = LocalContext.current
    MoneyUi.form?.let { form ->
        MoneyCard(
            form, ledger,
            onDismiss = { MoneyUi.form = null },
            onSave = { ledger.save(it); Landing.send(it.uuid); BankNotice.cancel(context, it.uuid); MoneyUi.form = null },
            onDelete = {
                val gone = form.tx
                ledger.delete(gone.uuid); BankNotice.cancel(context, gone.uuid); MoneyUi.form = null
                onUndo("حذف شد") { ledger.save(gone) }
            }
        )
    }
    if (MoneyUi.accounting) AccountingCard(ledger) { MoneyUi.accounting = false }
}

private fun plain(amount: Long) = PersianDate.toPersianDigits(String.format(java.util.Locale.US, "%,d", amount))

enum class MoneySpan(val label: String) { TODAY("امروز"), MONTH("این ماه"), ALL("همه") }

/** صفحه‌ی مالی با همان ردیف‌ها و کارت‌های پوشه‌ها: بازه، جمع، و زیرش تراکنش‌های همان بازه. */
@Composable
fun MoneyPanel(now: Long) {
    val extra = LocalSarvakColors.current
    val context = LocalContext.current
    val app = remember { context.applicationContext as SarvakApp }
    val ledger = rememberLedger()
    val items = remember(ledger.version) { ledger.all() }
    val names = ledger.setup.accounts.associate { it.id to it.name }
    var span by rememberSaveable { mutableStateOf(MoneySpan.TODAY) }
    var full by rememberSaveable { mutableStateOf(false) }
    val from = when (span) {
        MoneySpan.TODAY -> FollowUps.startOfDay(now, 0)
        MoneySpan.MONTH -> Ledger.monthStart(now)
        MoneySpan.ALL -> 0L
    }
    val totals = Ledger.totals(items, from, FollowUps.startOfDay(now, 1))

    GlassSegments(MoneySpan.entries.map { it.label }, span.ordinal) { span = MoneySpan.entries[it]; full = false }
    Spacer(Modifier.height(12.dp))
    HubCard {
        SumRow(Icons.Rounded.ArrowUpward, "هزینه", totals.out)
        HubDivider()
        SumRow(Icons.Rounded.ArrowDownward, "درآمد", totals.income)
    }
    Spacer(Modifier.height(18.dp))
    if (!BankNotice.isOn(app) && items.none { it.fromSms }) {
        HubCard { HubActionRow(Icons.Outlined.Sms, "خواندن پیامک بانک", "روشن کنید تا مبلغ‌ها خودشان ثبت شوند") { MoneyUi.accounting = true } }
        Spacer(Modifier.height(18.dp))
    }
    // بی‌توضیح‌ها تا جواب نگیرند بالا می‌مانند، حتی از روزهای قبل
    val rows = items.filter { it.isBlank } + items.filter { !it.isBlank && it.at >= from }
    if (rows.isEmpty()) Text(
        "هنوز چیزی ثبت نشده است. + بالا را بزنید.", fontSize = 16.sp, lineHeight = 24.sp, color = extra.mutedText,
        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
    ) else HubCard {
        rows.take(if (full) Int.MAX_VALUE else SHOWN).forEachIndexed { i, tx ->
            if (i > 0) HubDivider()
            MoneyRow(tx, names[tx.accountId]) { MoneyUi.edit(tx) }
        }
        if (rows.size > SHOWN) {
            HubDivider()
            Box(Modifier.fillMaxWidth().height(54.dp).iosPressClickable { full = !full }, contentAlignment = Alignment.Center) {
                Text(if (full) "کمتر" else "دیدن همه", fontSize = 16.sp, color = extra.noteText)
            }
        }
    }
    Spacer(Modifier.height(18.dp))
}

private const val SHOWN = 8

/** انتخابگر شیشه‌ای، هم‌شکل نوار پایین. */
@Composable
private fun GlassSegments(labels: List<String>, chosen: Int, onPick: (Int) -> Unit) {
    val extra = LocalSarvakColors.current
    LiquidGlassSurface(shape = RoundedCornerShape(999.dp), elevation = 5.dp, modifier = Modifier.fillMaxWidth().height(46.dp)) {
        Row(Modifier.fillMaxSize().padding(4.dp)) {
            labels.forEachIndexed { i, label ->
                val on = i == chosen
                Box(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(999.dp)).background(if (on) extra.noteSoft else Color.Transparent)
                        .semantics { selected = on }.clickable { onPick(i) },
                    contentAlignment = Alignment.Center
                ) { Text(label, fontSize = 15.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1, color = if (on) extra.noteText else MaterialTheme.colorScheme.onSurface) }
            }
        }
    }
}

/** ردیف جمع، هم‌اندازه‌ی ردیف پوشه‌ها. */
@Composable
fun SumRow(icon: ImageVector, label: String, value: Long) {
    val extra = LocalSarvakColors.current
    Row(Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = extra.note, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 17.sp, lineHeight = 24.sp, maxLines = 1, modifier = Modifier.weight(1f).padding(start = 14.dp))
        Text(plain(value), fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, color = if (value == 0L) extra.mutedText else MaterialTheme.colorScheme.onSurface)
        Text("تومان", fontSize = 14.sp, color = extra.mutedText, modifier = Modifier.padding(start = 6.dp))
    }
}

/** مثل کیف پول اپل: هزینه ساده نوشته می‌شود و فقط پولی که آمده سبز است. */
@Composable
private fun MoneyRow(tx: MoneyTx, account: String?, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    val income = tx.isIn && !tx.transfer
    Row(
        Modifier.fillMaxWidth().landing(tx.uuid).iosPressClickable(pressColor = rowPressColor(), onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (tx.transfer) Icons.Rounded.SwapHoriz else if (tx.isIn) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
            contentDescription = null, tint = extra.mutedText, modifier = Modifier.size(20.dp)
        )
        Column(Modifier.weight(1f).padding(start = 16.dp, end = 10.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                when {
                    tx.note.isNotEmpty() -> tx.note
                    tx.transfer -> "بین حساب‌های خودم"
                    tx.kind.isNotEmpty() -> tx.kind
                    else -> if (tx.isIn) "بابت چه بود؟" else "برای چه بود؟"
                },
                fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = if (tx.isBlank) extra.noteText else MaterialTheme.colorScheme.onSurface
            )
            Text(
                listOfNotNull(PersianDate.formatShortDate(tx.at), tx.kind.takeIf { it.isNotEmpty() && tx.note.isNotEmpty() }, account).joinToString(" · "),
                fontSize = 15.5.sp, lineHeight = 21.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = extra.mutedText
            )
        }
        // نشانه‌ی چپ‌به‌راست تا «+» همیشه سمت چپ عدد بماند
        Text(
            (if (income) "\u200E+" else "") + plain(tx.amount), fontSize = 17.sp, lineHeight = 23.sp, maxLines = 1,
            color = if (tx.transfer) extra.mutedText else if (income) extra.feedback else MaterialTheme.colorScheme.onSurface
        )
    }
}

private enum class MoneyStep { MAIN, KIND, ACCOUNT, DAY }

/** مبلغ و یک جمله؛ نوع، حساب و روز پشت نمادهای کوچک‌اند. */
@Composable
private fun MoneyCard(form: MoneyUi.Form, ledger: Ledger, onDismiss: () -> Unit, onSave: (MoneyTx) -> Unit, onDelete: () -> Unit) {
    val extra = LocalSarvakColors.current
    val keyboard = LocalSoftwareKeyboardController.current
    var tx by remember(form) { mutableStateOf(form.tx) }
    var amount by remember(form) { mutableStateOf(grouped(form.tx.amount.takeIf { it > 0 }?.toString().orEmpty())) }
    var step by remember(form) { mutableStateOf(MoneyStep.MAIN) }
    val focus = remember { FocusRequester() }
    val noteFocus = remember { FocusRequester() }
    // برای هزینه‌ی تازه اول مبلغ، برای پیامک بی‌توضیح فقط توضیح لازم است
    LaunchedEffect(form) {
        if (form.isNew || form.tx.isBlank) { runCatching { (if (form.isNew) focus else noteFocus).requestFocus() }; keyboard?.show() }
    }
    val value = amountOf(amount)
    val now = remember { System.currentTimeMillis() }
    val days = listOf("امروز" to now, "دیروز" to FollowUps.startOfDay(now, -1) + NOON, "پریروز" to FollowUps.startOfDay(now, -2) + NOON)
    val day = days.indexOfFirst { tx.at >= FollowUps.startOfDay(it.second, 0) && tx.at < FollowUps.startOfDay(it.second, 1) }
    val accounts = ledger.setup.accounts
    val kinds = ledger.setup.kinds(tx.isIn)
    fun finish() { val next = tx.copy(amount = value, note = tx.note.trim()); if (value > 0 && next != form.tx) onSave(next) else onDismiss() }
    fun go(next: MoneyStep) { keyboard?.hide(); step = next }

    GlassCard(onLeave = { if (step == MoneyStep.MAIN) finish() else step = MoneyStep.MAIN }) {
        when (step) {
            MoneyStep.MAIN -> {
                CardSegments(listOf("هزینه", "درآمد", "بین حساب‌ها"), if (tx.transfer) 2 else if (tx.isIn) 1 else 0) { i ->
                    tx = tx.copy(isIn = if (i == 2) tx.isIn else i == 1, transfer = i == 2, kind = "")
                }
                AmountField(amount, focus = focus) { amount = it }
                Box(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                    if (tx.note.isEmpty()) Text(if (tx.isIn) "بابت چه بود؟" else "برای چه بود؟", fontSize = 17.sp, lineHeight = 25.sp, color = extra.mutedText)
                    BasicTextField(
                        value = tx.note, onValueChange = { tx = tx.copy(note = it.replace('\n', ' ')) }, maxLines = 2,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 25.sp, color = MaterialTheme.colorScheme.onSurface),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { finish() }),
                        cursorBrush = SolidColor(extra.note), modifier = Modifier.fillMaxWidth().focusRequester(noteFocus).semantics { contentDescription = "توضیح" }
                    )
                }
                CardTools(enabled = value > 0, onDone = { finish() }) {
                    if (!tx.transfer && kinds.isNotEmpty()) CardTool(Icons.AutoMirrored.Outlined.Label, "نوع", tx.kind.ifEmpty { null }) { go(MoneyStep.KIND) }
                    if (accounts.isNotEmpty()) CardTool(Icons.Outlined.AccountBalanceWallet, "حساب", accounts.firstOrNull { it.id == tx.accountId }?.name) { go(MoneyStep.ACCOUNT) }
                    if (form.isNew) CardTool(Icons.Outlined.CalendarMonth, "روز", days.getOrNull(day)?.first.takeIf { day > 0 }) { go(MoneyStep.DAY) }
                    else CardTool(NotesGlyphs.Trash, "حذف", onClick = onDelete)
                }
            }
            MoneyStep.KIND -> {
                CardQuestion(if (tx.isIn) "نوع درآمد" else "نوع هزینه")
                CardPills(kinds, kinds.indexOf(tx.kind)) { tx = tx.copy(kind = if (tx.kind == kinds[it]) "" else kinds[it]); step = MoneyStep.MAIN }
            }
            MoneyStep.ACCOUNT -> {
                CardQuestion("کدام حساب؟")
                CardPills(accounts.map { it.name }, accounts.indexOfFirst { it.id == tx.accountId }) { tx = tx.copy(accountId = if (tx.accountId == accounts[it].id) "" else accounts[it].id); step = MoneyStep.MAIN }
            }
            MoneyStep.DAY -> {
                CardQuestion("کدام روز؟")
                CardPills(days.map { it.first }, day) { tx = tx.copy(at = days[it].second); step = MoneyStep.MAIN }
            }
        }
    }
}

private const val NOON = 12 * 3_600_000L

internal fun amountOf(field: TextFieldValue): Long = PersianDate.toLatinDigits(field.text).filter { it.isDigit() }.toLongOrNull() ?: 0L

internal fun grouped(text: String): TextFieldValue {
    val digits = PersianDate.toLatinDigits(text).filter { it.isDigit() }.trimStart('0').take(13)
    val shown = if (digits.isEmpty()) "" else plain(digits.toLong())
    return TextFieldValue(shown, TextRange(shown.length))
}

/** مبلغ درشت با جداکننده‌ی سه‌رقمی. */
@Composable
internal fun AmountField(value: TextFieldValue, focus: FocusRequester = remember { FocusRequester() }, autofocus: Boolean = false, onChange: (TextFieldValue) -> Unit) {
    val extra = LocalSarvakColors.current
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { if (autofocus) { withFrameNanos { }; runCatching { focus.requestFocus() }; keyboard?.show() } }
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) {
            if (value.text.isEmpty()) Text("مبلغ", fontSize = 26.sp, lineHeight = 38.sp, color = extra.mutedText)
            BasicTextField(
                value = value, onValueChange = { onChange(grouped(it.text)) }, singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next), cursorBrush = SolidColor(extra.note),
                modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = "مبلغ" }
            )
        }
        Text("تومان", fontSize = 15.sp, color = extra.mutedText)
    }
}

/** تنظیمات حسابداری: پیامک بانک، حساب‌ها، انواع هزینه و انواع درآمد. */
private fun waitLabel(seconds: Int) = if (seconds == 60) "۱ دقیقه" else "${PersianDate.toPersianDigits(seconds.toString())} ثانیه"

@Composable
private fun AccountingCard(ledger: Ledger, onDismiss: () -> Unit) {
    val setup = ledger.setup
    var page by remember { mutableStateOf(0) }
    val context = LocalContext.current
    val prefs = remember { (context.applicationContext as SarvakApp).repository.prefs }
    fun count(n: Int) = if (n == 0) null else PersianDate.toPersianDigits(n.toString())
    GlassCard(onLeave = { if (page == 0) onDismiss() else page = 0 }) {
        // هر فهرست جداست تا نوشته‌ی نیمه‌کاره‌ی یکی به دیگری نرود
        key(page) {
            when (page) {
                0 -> {
                    BankSmsSwitch()
                    Column {
                        CardLink("زمان اعلان", waitLabel(prefs.bankWait)) { page = 5 }
                        CardLink("سرشماره‌های بانک", count(setup.senders.size)) { page = 1 }
                        CardLink("حساب‌ها", count(setup.accounts.size)) { page = 2 }
                        CardLink("انواع هزینه", count(setup.expenses.size)) { page = 3 }
                        CardLink("انواع درآمد", count(setup.incomes.size)) { page = 4 }
                    }
                }
                1 -> {
                    EditableList("سرشماره‌های بانک", "سرشماره‌ی تازه", setup.senders, { it },
                        onAdd = { v -> ledger.update(ledger.setup.let { it.copy(senders = (it.senders + v).distinct()) }) },
                        onRename = { old, new -> ledger.update(ledger.setup.let { s -> s.copy(senders = s.senders.map { if (it == old) new else it }.distinct()) }) },
                        onDelete = { v -> ledger.update(ledger.setup.let { it.copy(senders = it.senders - v) }) })
                    CardQuestion(
                        if (setup.senders.isEmpty()) "نام بالای پیامک بانک را همان‌طور که هست بنویسید، مثل Refah Bank."
                        else "فقط پیامک همین‌ها خوانده می‌شود."
                    )
                }
                2 -> EditableList("حساب‌ها", "حساب تازه", setup.accounts, { it.name },
                    onAdd = { ledger.update(ledger.setup.copy(accounts = ledger.setup.accounts + MoneyAccount(UUID.randomUUID().toString(), it))) },
                    onRename = { a, name -> ledger.update(ledger.setup.copy(accounts = ledger.setup.accounts.map { if (it.id == a.id) it.copy(name = name) else it })) },
                    onDelete = { a -> ledger.update(ledger.setup.copy(accounts = ledger.setup.accounts - a)) })
                3 -> EditableList("انواع هزینه", "هزینه‌ی تازه", setup.expenses, { it },
                    onAdd = { ledger.update(ledger.setup.copy(expenses = (ledger.setup.expenses + it).distinct())) },
                    onRename = { old, new -> ledger.renameKind(false, old, new) },
                    onDelete = { ledger.update(ledger.setup.copy(expenses = ledger.setup.expenses - it)) })
                5 -> {
                    CardQuestion("چند ثانیه بعد از پیامک بانک بپرسد؟")
                    CardPills(BankNotice.WAITS.map(::waitLabel), BankNotice.WAITS.indexOf(prefs.bankWait)) { prefs.bankWait = BankNotice.WAITS[it]; page = 0 }
                }
                else -> EditableList("انواع درآمد", "درآمد تازه", setup.incomes, { it },
                    onAdd = { ledger.update(ledger.setup.copy(incomes = (ledger.setup.incomes + it).distinct())) },
                    onRename = { old, new -> ledger.renameKind(true, old, new) },
                    onDelete = { ledger.update(ledger.setup.copy(incomes = ledger.setup.incomes - it)) })
            }
        }
    }
}

@Composable
private fun BankSmsSwitch() {
    val extra = LocalSarvakColors.current
    val context = LocalContext.current
    val app = remember { context.applicationContext as SarvakApp }
    val owner = LocalLifecycleOwner.current
    var on by remember { mutableStateOf(BankNotice.isOn(app)) }
    var refused by remember { mutableStateOf(app.repository.prefs.bankSms && !BankNotice.hasAccess(app)) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) { on = BankNotice.isOn(app); if (on) refused = false } }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { on = BankNotice.isOn(app); refused = !on }
    Column {
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("خواندن پیامک بانک", fontSize = 17.sp, modifier = Modifier.weight(1f))
            Switch(on, { want ->
                app.repository.prefs.bankSms = want
                on = BankNotice.isOn(app); refused = false
                if (want) launcher.launch((listOf(Manifest.permission.RECEIVE_SMS) + if (Build.VERSION.SDK_INT >= 33) listOf(Manifest.permission.POST_NOTIFICATIONS) else emptyList()).toTypedArray())
            }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = extra.feedback, uncheckedThumbColor = Color.White, uncheckedTrackColor = extra.mutedText.copy(alpha = 0.35f), uncheckedBorderColor = Color.Transparent), modifier = Modifier.semantics { contentDescription = "خواندن پیامک بانک" })
        }
        Text(
            if (refused) "گوشی اجازه نداد. دکمه‌ی پایین را بزنید و در «مجوزها»، پیامک را روشن کنید. اگر خاکستری بود، در همان صفحه سه‌نقطه‌ی بالا را بزنید، «اجازه‌ی تنظیمات محدودشده» را انتخاب کنید و دوباره امتحان کنید."
            else "بعد از هر واریز یا برداشت می‌پرسد برای چه بود. متن پیامک جایی ذخیره نمی‌شود.",
            fontSize = 14.sp, lineHeight = 22.sp, color = extra.mutedText, modifier = Modifier.padding(horizontal = 6.dp)
        )
        if (refused) {
            Box(Modifier.fillMaxWidth().height(52.dp).clickable {
                runCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }
                    .onFailure { Toast.makeText(context, "تنظیمات گوشی باز نشد.", Toast.LENGTH_SHORT).show() }
            }, contentAlignment = Alignment.Center) { Text("باز کردن تنظیمات گوشی", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = extra.noteText) }
        }
    }
}

/** فهرستی که همان‌جا کم و زیاد می‌شود؛ برای تغییر نام روی هر ردیف بزنید. */
@Composable
private fun <T> EditableList(title: String, hint: String, items: List<T>, label: (T) -> String, onAdd: (String) -> Unit, onRename: (T, String) -> Unit, onDelete: (T) -> Unit) {
    val extra = LocalSarvakColors.current
    var editing by remember { mutableStateOf<T?>(null) }
    Column {
        CardQuestion(title)
        Column(Modifier.padding(top = 6.dp)) {
            items.forEach { item ->
                if (editing == item) InlineField(label(item), label(item), autofocus = true, onDelete = { editing = null; onDelete(item) }) { editing = null; if (it != label(item)) onRename(item, it) }
                else Box(Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp)).clickable { editing = item }.padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                    Text(label(item), fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            InlineField("", hint, autofocus = false, onDelete = null) { onAdd(it) }
        }
    }
}

@Composable
private fun InlineField(start: String, hint: String, autofocus: Boolean, onDelete: (() -> Unit)?, onDone: (String) -> Unit) {
    val extra = LocalSarvakColors.current
    var text by remember { mutableStateOf(TextFieldValue(start, TextRange(start.length))) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (autofocus) runCatching { focus.requestFocus() } }
    var dropped by remember { mutableStateOf(false) }
    val finish by rememberUpdatedState(onDone)
    fun done() { val t = text.text.trim(); if (t.isNotEmpty() && !dropped) { text = TextFieldValue(""); finish(t) } }
    // نوشته‌ی ثبت‌نشده با بستن برگه گم نشود
    DisposableEffect(Unit) { onDispose { done() } }
    Row(Modifier.fillMaxWidth().height(52.dp).padding(start = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) {
            if (text.text.isEmpty()) Text(hint, fontSize = 17.sp, color = extra.mutedText)
            BasicTextField(
                value = text, onValueChange = { text = it }, singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { done() }),
                cursorBrush = SolidColor(extra.note), modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = hint }
            )
        }
        if (onDelete != null) Box(Modifier.size(44.dp).clip(CircleShape).clickable { dropped = true; onDelete() }, contentAlignment = Alignment.Center) {
            Icon(NotesGlyphs.Trash, contentDescription = "حذف $start", tint = extra.red, modifier = Modifier.size(19.dp))
        }
        if (text.text.isNotBlank()) Box(Modifier.size(44.dp).clip(CircleShape).clickable { done() }, contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Check, contentDescription = "ثبت $hint", tint = extra.noteText, modifier = Modifier.size(23.dp))
        } else if (onDelete == null) Box(Modifier.size(44.dp).clip(CircleShape).clickable { runCatching { focus.requestFocus() } }, contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = extra.noteText, modifier = Modifier.size(22.dp))
        }
    }
}
