package ir.sarvak.app.ui.components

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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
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
        MoneySheet(
            form, ledger,
            onDismiss = { MoneyUi.form = null },
            onSave = { ledger.save(it); BankNotice.cancel(context, it.uuid); MoneyUi.form = null },
            onDelete = {
                val gone = form.tx
                ledger.delete(gone.uuid); BankNotice.cancel(context, gone.uuid); MoneyUi.form = null
                onUndo("حذف شد") { ledger.save(gone) }
            }
        )
    }
    if (MoneyUi.accounting) AccountingSheet(ledger) { MoneyUi.accounting = false }
}

private fun plain(amount: Long) = PersianDate.toPersianDigits(String.format(java.util.Locale.US, "%,d", amount))

/** بالای صفحه‌ی مالی: امروز، این ماه، و آخرین تراکنش‌ها. */
@Composable
fun MoneyPanel(now: Long) {
    val extra = LocalSarvakColors.current
    val context = LocalContext.current
    val ledger = rememberLedger()
    val items = remember(ledger.version) { ledger.all() }
    val names = ledger.setup.accounts.associate { it.id to it.name }
    val tomorrow = FollowUps.startOfDay(now, 1)
    val today = Ledger.totals(items, FollowUps.startOfDay(now, 0), tomorrow)
    val month = Ledger.totals(items, Ledger.monthStart(now), tomorrow)
    var showAll by remember { mutableStateOf(false) }

    HubCard {
        Column(Modifier.padding(16.dp)) {
            Text("امروز", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = extra.mutedText)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                BigAmount("رفت", today.out, extra.red, Modifier.weight(1f))
                BigAmount("آمد", today.income, extra.feedback, Modifier.weight(1f))
            }
            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(vertical = 12.dp))
            Text(
                "این ماه ${plain(month.out)} رفت، ${plain(month.income)} آمد", fontSize = 15.sp, lineHeight = 22.sp,
                color = extra.mutedText, maxLines = 2
            )
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AddButton(Icons.Rounded.Remove, "هزینه", extra.red, Modifier.weight(1f)) { MoneyUi.add(false) }
                AddButton(Icons.Rounded.Add, "درآمد", extra.feedback, Modifier.weight(1f)) { MoneyUi.add(true) }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    val app = remember { context.applicationContext as SarvakApp }
    if (!BankNotice.isOn(app) && items.none { it.fromSms }) {
        HubCard { HubActionRow(Icons.Rounded.Tune, "خواندن پیامک بانک", "روشن کنید تا مبلغ‌ها خودشان ثبت شوند") { MoneyUi.accounting = true } }
        Spacer(Modifier.height(12.dp))
    }
    if (items.isNotEmpty()) {
        val blank = items.count { it.isBlank }
        HubSectionHeader("هزینه و درآمد")
        if (blank > 0) Text(
            "${PersianDate.toPersianDigits(blank.toString())} مورد هنوز توضیح ندارد", fontSize = 14.sp, color = extra.noteText,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        HubCard {
            // بی‌توضیح‌ها از قلم نیفتند، حتی اگر قدیمی‌تر باشند
            val shown = if (showAll) items else (items.filter { it.isBlank }.take(3) + items).distinctBy { it.uuid }.take(SHOWN).sortedByDescending { it.at }
            shown.forEachIndexed { i, tx ->
                if (i > 0) HubDivider()
                MoneyRow(tx, names[tx.accountId]) { MoneyUi.edit(tx) }
            }
            if (items.size > SHOWN) {
                HubDivider()
                Box(Modifier.fillMaxWidth().height(50.dp).iosPressClickable { showAll = !showAll }, contentAlignment = Alignment.Center) {
                    Text(if (showAll) "کمتر" else "دیدن همه", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = extra.noteText)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

private const val SHOWN = 6

@Composable
private fun BigAmount(label: String, value: Long, color: Color, modifier: Modifier) {
    val text = plain(value)
    Column(modifier) {
        // مبلغ بلند هم باید کامل دیده شود
        Text(text, fontSize = if (text.length > 11) 19.sp else 25.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = if (value == 0L) LocalSarvakColors.current.mutedText else color)
        Text("تومان $label", fontSize = 14.sp, color = LocalSarvakColors.current.mutedText)
    }
}

@Composable
private fun AddButton(icon: ImageVector, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(48.dp).clip(RoundedCornerShape(16.dp)).background(color.copy(alpha = 0.12f)).clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(21.dp))
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun MoneyRow(tx: MoneyTx, account: String?, onClick: () -> Unit) {
    val extra = LocalSarvakColors.current
    val color = if (tx.transfer) extra.mutedText else if (tx.isIn) extra.feedback else extra.red
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).iosPressClickable(pressColor = rowPressColor(), onClick = onClick).padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(color.copy(alpha = 0.13f)), contentAlignment = Alignment.Center) {
            Icon(if (tx.transfer) Icons.Rounded.SwapHoriz else if (tx.isIn) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward, contentDescription = null, tint = color, modifier = Modifier.size(17.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(
                when {
                    tx.note.isNotEmpty() -> tx.note
                    tx.transfer -> "بین حساب‌های خودم"
                    tx.kind.isNotEmpty() -> tx.kind
                    else -> if (tx.isIn) "بابت چه بود؟" else "برای چه بود؟"
                },
                fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                color = if (tx.isBlank) extra.noteText else MaterialTheme.colorScheme.onSurface
            )
            Text(
                listOfNotNull("${PersianDate.formatShortDate(tx.at)} ${PersianDate.formatTime(tx.at)}", tx.kind.takeIf { it.isNotEmpty() && tx.note.isNotEmpty() }, account).joinToString(" · "),
                fontSize = 13.sp, lineHeight = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = extra.mutedText
            )
        }
        Text(plain(tx.amount), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, color = color)
    }
}

/** نوع هر تراکنش: هزینه، درآمد، یا جابه‌جایی بین حساب‌های خود. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MoneySheet(form: MoneyUi.Form, ledger: Ledger, onDismiss: () -> Unit, onSave: (MoneyTx) -> Unit, onDelete: () -> Unit) {
    val extra = LocalSarvakColors.current
    var tx by remember(form) { mutableStateOf(form.tx) }
    var amount by remember(form) { mutableStateOf(grouped(form.tx.amount.takeIf { it > 0 }?.toString().orEmpty())) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(form) { if (form.isNew) runCatching { focus.requestFocus() } }
    val value = PersianDate.toLatinDigits(amount.text).filter { it.isDigit() }.toLongOrNull() ?: 0L
    val now = remember { System.currentTimeMillis() }

    SheetFrame(
        title = if (tx.transfer) "جابه‌جایی" else if (tx.isIn) "درآمد" else "هزینه", action = "ثبت", enabled = value > 0, onDismiss = onDismiss,
        onAction = { onSave(tx.copy(amount = value, note = tx.note.trim())) }
    ) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)).padding(3.dp)) {
            Segment("هزینه", !tx.transfer && !tx.isIn) { if (tx.isIn || tx.transfer) tx = tx.copy(isIn = false, transfer = false, kind = "") }
            Segment("درآمد", !tx.transfer && tx.isIn) { if (!tx.isIn || tx.transfer) tx = tx.copy(isIn = true, transfer = false, kind = "") }
            Segment("بین حساب‌ها", tx.transfer) { tx = tx.copy(transfer = true, kind = "") }
        }
        HubCard {
            Column(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                BasicTextField(
                    value = amount, onValueChange = { amount = grouped(it.text) }, singleLine = true,
                    textStyle = MaterialTheme.typography.headlineMedium.copy(fontSize = 34.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), cursorBrush = SolidColor(extra.note),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus).semantics { contentDescription = "مبلغ" },
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.Center) {
                            if (amount.text.isEmpty()) Text("۰", fontSize = 34.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold, color = extra.mutedText.copy(alpha = 0.5f))
                            inner()
                        }
                    }
                )
                Text("تومان", fontSize = 15.sp, color = extra.mutedText)
            }
        }
        HubCard {
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp)) {
                if (tx.note.isEmpty()) Text(if (tx.isIn) "بابت چه بود؟" else "برای چه بود؟", fontSize = 17.sp, lineHeight = 24.sp, color = extra.mutedText)
                BasicTextField(
                    value = tx.note, onValueChange = { tx = tx.copy(note = it.replace('\n', ' ')) }, maxLines = 2,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(extra.note), modifier = Modifier.fillMaxWidth().semantics { contentDescription = "توضیح" }
                )
            }
        }
        if (!tx.transfer) Choices(if (tx.isIn) "نوع درآمد" else "نوع هزینه", ledger.setup.kinds(tx.isIn), { it }, tx.kind) { tx = tx.copy(kind = if (tx.kind == it) "" else it) }
        if (ledger.setup.accounts.isNotEmpty()) Choices("حساب", ledger.setup.accounts, { it.name }, ledger.setup.accounts.firstOrNull { it.id == tx.accountId }) { tx = tx.copy(accountId = if (tx.accountId == it.id) "" else it.id) }
        if (form.isNew) {
            val days = listOf("امروز" to now, "دیروز" to FollowUps.startOfDay(now, -1) + NOON, "پریروز" to FollowUps.startOfDay(now, -2) + NOON)
            Choices("روز", days, { it.first }, days.lastOrNull { tx.at >= FollowUps.startOfDay(it.second, 0) && tx.at < FollowUps.startOfDay(it.second, 1) }) { tx = tx.copy(at = it.second) }
        } else HubCard {
            Box(Modifier.fillMaxWidth().height(54.dp).clickable(onClick = onDelete), contentAlignment = Alignment.Center) { Text("حذف", fontSize = 17.sp, color = extra.red) }
        }
    }
}

private const val NOON = 12 * 3_600_000L

private fun grouped(text: String): TextFieldValue {
    val digits = PersianDate.toLatinDigits(text).filter { it.isDigit() }.trimStart('0').take(13)
    val shown = if (digits.isEmpty()) "" else plain(digits.toLong())
    return TextFieldValue(shown, TextRange(shown.length))
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.Segment(label: String, on: Boolean, onClick: () -> Unit) {
    val card = LocalSarvakColors.current.cardBg
    // در تیره، کارت از زمینه‌ی خودش تیره‌تر دیده می‌شود
    val raised = if (card.luminance() > 0.5f) card else Color(0xFF636366)
    Box(
        Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(11.dp)).background(if (on) raised else Color.Transparent)
            .semantics { selected = on }.clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(label, fontSize = 15.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Choices(title: String, items: List<T>, label: (T) -> String, chosen: T?, onPick: (T) -> Unit) {
    val extra = LocalSarvakColors.current
    if (items.isEmpty()) return
    Column {
        Text(title, fontSize = 14.sp, color = extra.mutedText, modifier = Modifier.padding(start = 6.dp, bottom = 8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEach { item ->
                val on = item == chosen
                Box(
                    Modifier.height(44.dp).clip(RoundedCornerShape(999.dp)).background(if (on) extra.note else extra.cardBg)
                        .semantics { selected = on }.clickable { onPick(item) }.padding(horizontal = 17.dp),
                    contentAlignment = Alignment.Center
                ) { Text(label(item), fontSize = 15.sp, fontWeight = FontWeight.Medium, maxLines = 1, color = if (on) onAccent() else MaterialTheme.colorScheme.onSurface) }
            }
        }
    }
}

/** تنظیمات حسابداری: پیامک بانک، حساب‌ها، انواع هزینه و انواع درآمد. */
@Composable
private fun AccountingSheet(ledger: Ledger, onDismiss: () -> Unit) {
    val setup = ledger.setup
    SheetFrame(title = "حسابداری", action = "تمام", cancel = false, onDismiss = onDismiss, onAction = onDismiss) {
        BankSmsSwitch()
        Column {
            EditableList("سرشماره‌های بانک", "سرشماره‌ی تازه", setup.senders, { it },
                onAdd = { v -> ledger.update(ledger.setup.let { it.copy(senders = (it.senders + v).distinct()) }) },
                onRename = { old, new -> ledger.update(ledger.setup.let { s -> s.copy(senders = s.senders.map { if (it == old) new else it }.distinct()) }) },
                onDelete = { v -> ledger.update(ledger.setup.let { it.copy(senders = it.senders - v) }) })
            Text(
                if (setup.senders.isEmpty()) "اختیاری. نام یا شماره‌ی بالای پیامک بانک را همان‌طور که هست بنویسید، مثل Refah Bank."
                else "فقط پیامک همین‌ها خوانده می‌شود. اگر مبلغ خوانده نشد، یادآوری می‌آید تا خودتان ثبتش کنید.",
                fontSize = 14.sp, lineHeight = 22.sp, color = LocalSarvakColors.current.mutedText, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )
        }
        EditableList("حساب‌ها", "حساب تازه", setup.accounts, { it.name },
            onAdd = { ledger.update(ledger.setup.copy(accounts = ledger.setup.accounts + MoneyAccount(UUID.randomUUID().toString(), it))) },
            onRename = { a, name -> ledger.update(ledger.setup.copy(accounts = ledger.setup.accounts.map { if (it.id == a.id) it.copy(name = name) else it })) },
            onDelete = { a -> ledger.update(ledger.setup.copy(accounts = ledger.setup.accounts - a)) })
        EditableList("انواع هزینه", "هزینه‌ی تازه", setup.expenses, { it },
            onAdd = { ledger.update(ledger.setup.copy(expenses = (ledger.setup.expenses + it).distinct())) },
            onRename = { old, new -> ledger.renameKind(false, old, new) },
            onDelete = { ledger.update(ledger.setup.copy(expenses = ledger.setup.expenses - it)) })
        EditableList("انواع درآمد", "درآمد تازه", setup.incomes, { it },
            onAdd = { ledger.update(ledger.setup.copy(incomes = (ledger.setup.incomes + it).distinct())) },
            onRename = { old, new -> ledger.renameKind(true, old, new) },
            onDelete = { ledger.update(ledger.setup.copy(incomes = ledger.setup.incomes - it)) })
        Text(
            "با حذف یک نوع، هزینه‌های ثبت‌شده سر جایشان می‌مانند. اطلاعات مالی فقط روی همین گوشی است.",
            fontSize = 14.sp, lineHeight = 22.sp, color = LocalSarvakColors.current.mutedText, modifier = Modifier.padding(horizontal = 8.dp)
        )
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
    HubCard {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("خواندن پیامک بانک", fontSize = 17.sp, modifier = Modifier.weight(1f))
            Switch(on, { want ->
                app.repository.prefs.bankSms = want
                on = BankNotice.isOn(app); refused = false
                if (want) launcher.launch((listOf(Manifest.permission.RECEIVE_SMS) + if (Build.VERSION.SDK_INT >= 33) listOf(Manifest.permission.POST_NOTIFICATIONS) else emptyList()).toTypedArray())
            }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = extra.feedback), modifier = Modifier.semantics { contentDescription = "خواندن پیامک بانک" })
        }
        Text(
            if (refused) "گوشی اجازه نداد. دکمه‌ی پایین را بزنید و در «مجوزها»، پیامک را روشن کنید. اگر خاکستری بود، در همان صفحه سه‌نقطه‌ی بالا را بزنید، «اجازه‌ی تنظیمات محدودشده» را انتخاب کنید و دوباره امتحان کنید."
            else "با هر واریز یا برداشت می‌پرسد «برای چه بود؟». پیامک فقط داخل گوشی خوانده می‌شود؛ مبلغ و چهار رقم آخر حساب می‌ماند و متن پیامک ذخیره نمی‌شود.",
            fontSize = 14.sp, lineHeight = 22.sp, color = extra.mutedText, modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
        )
        if (refused) {
            HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 16.dp))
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
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = extra.mutedText, modifier = Modifier.padding(start = 16.dp, bottom = 8.dp, top = 4.dp))
        HubCard {
            items.forEach { item ->
                if (editing == item) InlineField(label(item), label(item), autofocus = true, onDelete = { editing = null; onDelete(item) }) { editing = null; if (it != label(item)) onRename(item, it) }
                else Box(Modifier.fillMaxWidth().height(52.dp).clickable { editing = item }.padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) {
                    Text(label(item), fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                HorizontalDivider(thickness = 0.5.dp, color = extra.hairline, modifier = Modifier.padding(start = 16.dp))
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
    Row(Modifier.fillMaxWidth().height(52.dp).padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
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
