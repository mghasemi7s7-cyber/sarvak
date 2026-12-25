package ir.sarvak.app.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import ir.sarvak.app.MainActivity
import ir.sarvak.app.R
import ir.sarvak.app.SarvakApp
import ir.sarvak.app.data.MoneyTx

/** با رسیدن پیامک واریز یا برداشت می‌پرسد «برای چه بود؟» و جواب را همان‌جا می‌گیرد. */
object BankNotice {
    private const val CHANNEL = "sarvak_money"
    const val ACTION_NOTE = "ir.sarvak.app.MONEY_NOTE"
    const val ACTION_TRANSFER = "ir.sarvak.app.MONEY_TRANSFER"
    const val EXTRA_TX = "money_tx"
    const val KEY_NOTE = "note"

    fun hasAccess(context: Context) = ContextCompat.checkSelfPermission(context, Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
    fun isOn(app: SarvakApp) = app.repository.prefs.bankSms && hasAccess(app)

    fun onSms(app: SarvakApp, sender: String, body: String, at: Long) {
        // با ثبت سرشماره، فقط همان‌ها خوانده می‌شوند
        val senders = app.ledger.setup.senders
        val trusted = senders.any { BankSms.sameSender(it, sender) }
        if (senders.isNotEmpty() && !trusted) return
        val move = BankSms.parse(sender, body, trusted)
        if (move == null) {
            if (trusted && BankSms.worthAsking(body)) remind(app, sender, BankSms.looksIn(body))
            return
        }
        // اول ثبت می‌شود تا اگر اعلان بسته شد هم چیزی گم نشود
        val tx = app.ledger.record(move, "$sender\n$body", at) ?: return
        show(app, tx)
    }

    /** مبلغ خوانده نشد؛ فقط یادآوری می‌کند و فرم ثبت را باز می‌کند. */
    @SuppressLint("MissingPermission")
    private fun remind(app: SarvakApp, sender: String, isIn: Boolean) {
        val manager = NotificationManagerCompat.from(app)
        if (!manager.areNotificationsEnabled()) return
        channel(app)
        val id = "bank-$sender".hashCode()
        val notification = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_note).setColor(0xFFE5AF0A.toInt())
            .setContentTitle("پیامک تازه از بانک").setContentText("بزنید تا تراکنش را ثبت کنید.")
            .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true)
            .setContentIntent(open(app, id, if (isIn) MainActivity.NEW_INCOME else MainActivity.NEW_EXPENSE)).build()
        runCatching { manager.notify(id, notification) }
    }

    private fun open(app: SarvakApp, id: Int, target: String): PendingIntent = PendingIntent.getActivity(
        app, id,
        Intent(app, MainActivity::class.java).putExtra(MainActivity.EXTRA_OPEN_MONEY, target)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    private fun channel(app: SarvakApp) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) app.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
            NotificationChannel(CHANNEL, "واریز و برداشت", NotificationManager.IMPORTANCE_HIGH).apply { description = "پرسیدن دلیل هر واریز و برداشت" }
        )
    }

    fun titleOf(tx: MoneyTx) = "${PersianDate.formatMoney(tx.amount)} ${if (tx.isIn) "واریز" else "برداشت"} شد"

    @SuppressLint("MissingPermission")
    fun show(app: SarvakApp, tx: MoneyTx, saved: String? = null) {
        val manager = NotificationManagerCompat.from(app)
        if (!manager.areNotificationsEnabled()) return
        channel(app)
        val id = "money-${tx.uuid}".hashCode()
        val account = app.ledger.setup.accounts.firstOrNull { it.id == tx.accountId }?.name
        val question = if (tx.isIn) "بابت چه بود؟" else "برای چه بود؟"
        val builder = NotificationCompat.Builder(app, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_note).setColor(0xFFE5AF0A.toInt())
            .setContentTitle(titleOf(tx))
            .setContentText(saved ?: listOfNotNull(question, account).joinToString(" · "))
            .setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).setContentIntent(open(app, id, tx.uuid))
            // مبلغ روی صفحه‌ی قفل دیده نمی‌شود
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(NotificationCompat.Builder(app, CHANNEL).setSmallIcon(R.drawable.ic_stat_note).setContentTitle("تراکنش تازه").build())
        if (saved != null) builder.setSilent(true).setTimeoutAfter(2_500L)
        else {
            // پاسخ متنی باید بتواند داخل این Intent نوشته شود
            val mutable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val reply = PendingIntent.getBroadcast(app, id, act(app, ACTION_NOTE, tx.uuid), PendingIntent.FLAG_UPDATE_CURRENT or mutable)
            val input = RemoteInput.Builder(KEY_NOTE).setLabel(question).setChoices(app.ledger.setup.kinds(tx.isIn).take(4).toTypedArray<CharSequence>()).build()
            builder.addAction(NotificationCompat.Action.Builder(0, "نوشتن", reply).addRemoteInput(input).setAllowGeneratedReplies(false).build())
            builder.addAction(0, "بین حساب‌های خودم", PendingIntent.getBroadcast(app, id, act(app, ACTION_TRANSFER, tx.uuid), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        }
        runCatching { manager.notify(id, builder.build()) }
    }

    fun cancel(context: Context, uuid: String) = NotificationManagerCompat.from(context).cancel("money-$uuid".hashCode())

    private fun act(app: SarvakApp, action: String, uuid: String) = Intent(app, MoneyNoticeReceiver::class.java).setAction(action).putExtra(EXTRA_TX, uuid)
}

class BankSmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val app = context.applicationContext as? SarvakApp ?: return
        if (!BankNotice.isOn(app)) return
        val parts = Telephony.Sms.Intents.getMessagesFromIntent(intent)?.filterNotNull().orEmpty()
        if (parts.isEmpty()) return
        val body = parts.joinToString("") { it.messageBody.orEmpty() }
        async { BankNotice.onSms(app, parts.first().originatingAddress.orEmpty(), body, System.currentTimeMillis()) }
    }
}

class MoneyNoticeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? SarvakApp ?: return
        val uuid = intent.getStringExtra(BankNotice.EXTRA_TX) ?: return
        val text = RemoteInput.getResultsFromIntent(intent)?.getCharSequence(BankNotice.KEY_NOTE)?.toString().orEmpty()
        val action = intent.action
        async {
            val tx = if (action == BankNotice.ACTION_TRANSFER) app.ledger.markTransfer(uuid) else app.ledger.explain(uuid, text)
            if (tx == null) BankNotice.cancel(app, uuid)
            else BankNotice.show(app, tx, saved = if (tx.transfer) "ثبت شد؛ در هزینه‌ها حساب نمی‌شود." else "ثبت شد: ${tx.note.ifEmpty { tx.kind }}")
        }
    }
}
