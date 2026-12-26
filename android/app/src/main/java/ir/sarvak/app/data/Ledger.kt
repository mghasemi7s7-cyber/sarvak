package ir.sarvak.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ir.sarvak.app.data.local.Preferences
import ir.sarvak.app.data.local.SarvakDatabase
import ir.sarvak.app.util.BankMove
import ir.sarvak.app.util.FollowUps
import ir.sarvak.app.util.PersianDate
import java.security.MessageDigest
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

/** یک هزینه یا درآمد. [transfer] یعنی پول بین حساب‌های خود کاربر جابه‌جا شده و در جمع نمی‌آید. */
data class MoneyTx(
    val uuid: String = UUID.randomUUID().toString(),
    val amount: Long,
    val isIn: Boolean,
    val transfer: Boolean = false,
    val kind: String = "",
    val note: String = "",
    val accountId: String = "",
    val at: Long = System.currentTimeMillis(),
    val fromSms: Boolean = false,
    val ref: String? = null
) {
    val isBlank: Boolean get() = !transfer && kind.isEmpty() && note.isEmpty()
}

data class MoneyAccount(val id: String, val name: String, val bank: String = "", val tail: String = "")

data class MoneySetup(val accounts: List<MoneyAccount>, val expenses: List<String>, val incomes: List<String>, val senders: List<String> = emptyList()) {
    fun kinds(isIn: Boolean) = if (isIn) incomes else expenses
}

data class MoneyTotals(val out: Long, val income: Long)

/** دفتر حساب روزانه؛ از «طلب و بدهی» آدم‌ها جداست و فقط روی همین گوشی می‌ماند. */
class Ledger(private val db: SarvakDatabase, private val prefs: Preferences) {
    /** با هر تغییر زیاد می‌شود تا صفحه‌ی باز، حتی وقتی پیامک در پس‌زمینه می‌رسد، تازه شود. */
    var version by mutableStateOf(0)
        private set
    var setup by mutableStateOf(readSetup())
        private set

    fun all(): List<MoneyTx> = db.getMoney()
    fun find(uuid: String): MoneyTx? = db.getMoney(uuid).firstOrNull()

    @Synchronized
    fun save(tx: MoneyTx) { db.saveMoney(tx); version++ }

    @Synchronized
    fun delete(uuid: String) { db.deleteMoney(uuid); version++ }

    /** پیامک تکراری null می‌دهد. */
    @Synchronized
    fun record(move: BankMove, body: String, at: Long): MoneyTx? {
        val ref = MessageDigest.getInstance("SHA-256").digest(body.toByteArray()).take(12).joinToString("") { "%02x".format(it) }
        if (db.hasMoneyRef(ref)) return null
        val tx = MoneyTx(amount = move.toman, isIn = move.isIn, accountId = accountFor(move), at = at, fromSms = true, ref = ref)
        save(tx)
        return tx
    }

    private fun accountFor(move: BankMove): String {
        if (move.bank.isEmpty() && move.tail.isEmpty()) return ""
        val known = setup.accounts.firstOrNull { it.tail == move.tail && it.tail.isNotEmpty() && (it.bank == move.bank || move.bank.isEmpty() || it.bank.isEmpty()) }
            ?: if (move.tail.isEmpty()) setup.accounts.firstOrNull { it.bank == move.bank } else null
        if (known != null) return known.id
        val name = listOf(move.bank.ifEmpty { "حساب" }, PersianDate.toPersianDigits(move.tail)).filter { it.isNotEmpty() }.joinToString(" ")
        val account = MoneyAccount(UUID.randomUUID().toString(), name, move.bank, move.tail)
        update(setup.copy(accounts = setup.accounts + account))
        return account.id
    }

    /** پاسخ داخل اعلان: اگر اسم یکی از دسته‌ها در آن باشد، دسته هم پر می‌شود. */
    fun explain(uuid: String, text: String): MoneyTx? {
        val tx = find(uuid) ?: return null
        val words = text.trim()
        if (words.isEmpty()) return tx
        val kind = setup.kinds(tx.isIn).filter { it in words }.maxByOrNull { it.length }
        return tx.copy(kind = kind ?: tx.kind, note = if (words == kind) "" else words, transfer = false).also { save(it) }
    }

    fun markTransfer(uuid: String): MoneyTx? = find(uuid)?.copy(transfer = true, kind = "")?.also { save(it) }

    @Synchronized
    fun update(next: MoneySetup) {
        setup = next
        prefs.moneySetup = setupJson(next).toString()
    }

    fun renameKind(isIn: Boolean, old: String, new: String) {
        val list = setup.kinds(isIn).map { if (it == old) new else it }.distinct()
        update(if (isIn) setup.copy(incomes = list) else setup.copy(expenses = list))
        db.renameMoneyKind(isIn, old, new)
        version++
    }

    fun exportJson(): JSONObject = JSONObject().put("setup", setupJson(setup)).put("items", JSONArray().also { arr ->
        all().forEach { t ->
            arr.put(
                JSONObject().put("uuid", t.uuid).put("amount", t.amount).put("is_in", t.isIn).put("transfer", t.transfer)
                    .put("kind", t.kind).put("note", t.note).put("account", t.accountId).put("at", t.at)
            )
        }
    })

    private fun setupJson(s: MoneySetup) = JSONObject()
        .put("accounts", JSONArray(s.accounts.map { JSONObject().put("id", it.id).put("name", it.name).put("bank", it.bank).put("tail", it.tail) }))
        .put("expenses", JSONArray(s.expenses)).put("incomes", JSONArray(s.incomes)).put("senders", JSONArray(s.senders))

    private fun readSetup(): MoneySetup = runCatching {
        val o = JSONObject(prefs.moneySetup)
        fun strings(key: String) = o.getJSONArray(key).let { a -> List(a.length()) { a.getString(it) } }
        val accounts = o.getJSONArray("accounts").let { a ->
            List(a.length()) { i -> a.getJSONObject(i).let { MoneyAccount(it.getString("id"), it.getString("name"), it.optString("bank"), it.optString("tail")) } }
        }
        MoneySetup(accounts, strings("expenses"), strings("incomes"), if (o.has("senders")) strings("senders") else emptyList())
    }.getOrDefault(MoneySetup(emptyList(), DEFAULT_EXPENSES, DEFAULT_INCOMES))

    companion object {
        val DEFAULT_EXPENSES = listOf("حقوق", "اجاره", "قبض", "خرید لوازم", "تبلیغات", "شخصی")
        val DEFAULT_INCOMES = listOf("خدمات", "یارانه", "سایر")

        fun totals(items: List<MoneyTx>, from: Long, until: Long): MoneyTotals {
            val span = items.filter { !it.transfer && it.at in from until until }
            return MoneyTotals(span.filter { !it.isIn }.sumOf { it.amount }, span.filter { it.isIn }.sumOf { it.amount })
        }

        fun monthStart(now: Long): Long = FollowUps.startOfDay(PersianDate.monthStart(now), 0)
    }
}
