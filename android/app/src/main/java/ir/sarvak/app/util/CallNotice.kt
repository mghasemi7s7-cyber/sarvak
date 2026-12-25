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
import android.provider.CallLog
import android.telephony.TelephonyManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ir.sarvak.app.MainActivity
import ir.sarvak.app.R
import ir.sarvak.app.SarvakApp
import ir.sarvak.app.data.model.ContactEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class LastCall(val id: Long, val number: String, val endedAt: Long, val unanswered: Boolean)

/**
 * بعد از تماس با کسی که در سروک هست، یک اعلان بی‌صدا که صفحه‌ی او را باز می‌کند.
 * فقط آخرین ردیف تماس‌ها خوانده می‌شود و شماره‌ها نه ذخیره می‌شوند و نه جایی می‌روند.
 */
object CallNotice {
    private const val CHANNEL = "sarvak_calls"
    private const val FRESH_MS = 2 * 60_000L
    private const val KEEP_MS = 3 * 3_600_000L
    val PERMISSIONS = arrayOf(Manifest.permission.READ_PHONE_STATE, Manifest.permission.READ_CALL_LOG)
    private val lock = Mutex()

    fun hasAccess(context: Context): Boolean =
        PERMISSIONS.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    fun isOn(app: SarvakApp): Boolean = app.repository.prefs.callNotice && hasAccess(app)

    /** گوشی با کمی تأخیر تماس را ثبت می‌کند و خبر پایان تماس هم گاهی دو بار می‌رسد. */
    suspend fun onCallEnded(app: SarvakApp) = lock.withLock {
        val prefs = app.repository.prefs
        repeat(5) {
            delay(1_200L)
            val call = lastCall(app)
            if (call != null && call.id != prefs.lastCallId && System.currentTimeMillis() - call.endedAt < FRESH_MS) {
                prefs.lastCallId = call.id
                find(app, call.number)?.let { show(app, it, call.unanswered) }
                return@withLock
            }
        }
    }

    fun find(app: SarvakApp, number: String): ContactEntity? {
        val phone = PhoneUtils.normalizePhone(number).let { if (it.length == 12 && it.startsWith("98")) "0" + it.substring(2) else it }
        // شماره‌ی پنهان یا کوتاه خدماتی به کسی نمی‌خورد
        return if (phone.length < 7) null else app.repository.db.getContactByNormalizedPhone(phone)
    }

    private fun lastCall(context: Context): LastCall? = runCatching {
        context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            arrayOf(CallLog.Calls._ID, CallLog.Calls.NUMBER, CallLog.Calls.DATE, CallLog.Calls.DURATION, CallLog.Calls.TYPE),
            null, null, "${CallLog.Calls.DATE} DESC"
        )?.use { c ->
            if (!c.moveToFirst()) null
            else LastCall(
                c.getLong(0), c.getString(1).orEmpty(), c.getLong(2) + c.getLong(3) * 1000L,
                c.getInt(4) == CallLog.Calls.MISSED_TYPE
            )
        }
    }.getOrNull()

    @SuppressLint("MissingPermission")
    fun show(context: Context, contact: ContactEntity, unanswered: Boolean) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                NotificationChannel(CHANNEL, "بعد از تماس", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "باز کردن صفحه‌ی فرد در سروک، بعد از تماس با او"
                    setSound(null, null)
                    enableVibration(false)
                }
            )
        }
        val id = "call-${contact.uuid}".hashCode()
        val open = PendingIntent.getActivity(
            context, id,
            Intent(context, MainActivity::class.java).putExtra(MainActivity.EXTRA_OPEN_CONTACT, contact.uuid)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_note)
            .setColor(0xFFE5AF0A.toInt())
            .setContentTitle(if (unanswered) "تماس بی‌پاسخ از ${contact.name}" else "تماس با ${contact.name} تمام شد")
            .setContentText("بزنید تا صفحه‌اش در سروک باز شود.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSilent(false)
            .setAutoCancel(true)
            .setTimeoutAfter(KEEP_MS)
            .setContentIntent(open)
            .build()
        runCatching { manager.notify(id, notification) }
    }
}

class CallEndReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return
        if (intent.getStringExtra(TelephonyManager.EXTRA_STATE) != TelephonyManager.EXTRA_STATE_IDLE) return
        val app = context.applicationContext as? SarvakApp ?: return
        if (CallNotice.isOn(app)) async { CallNotice.onCallEnded(app) }
    }
}
