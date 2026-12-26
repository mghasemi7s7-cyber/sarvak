package ir.sarvak.app.util

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import ir.sarvak.app.MainActivity
import ir.sarvak.app.R
import ir.sarvak.app.SarvakApp
import ir.sarvak.app.data.model.EntryEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.abs

internal fun BroadcastReceiver.async(block: suspend () -> Unit) {
    val pending = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try { block() } catch (_: Exception) { } finally { pending?.finish() }
    }
}

/** گوشی با خاموش شدن همه‌ی زنگ‌ها را فراموش می‌کند؛ اینجا دوباره چیده می‌شوند. */
class ReminderRestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? SarvakApp ?: return
        async { ReminderScheduler.syncAll(app, app.repository) }
    }
}

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val uuid = intent.getStringExtra(ReminderScheduler.EXTRA_ENTRY_UUID) ?: return
        val app = context.applicationContext as? SarvakApp ?: return
        when (intent.action) {
            ACTION_STOP -> NotificationManagerCompat.from(app).cancel(uuid.hashCode())
            // زنگ بی‌جواب خودش قطع می‌شود و یک اعلان بی‌صدا به جایش می‌ماند؛ اگر کاربر کنارش زده باشد نه
            ACTION_CLOSED -> if (System.currentTimeMillis() - intent.getLongExtra(EXTRA_POSTED, 0L) >= RING_MS - 5_000L) {
                async { show(app, uuid, null, ring = false, silent = true) }
            }
            else -> {
                val kind = if (intent.action == ReminderKind.RING.action) ReminderKind.RING else ReminderKind.NOTICE
                val at = intent.getLongExtra(ReminderScheduler.EXTRA_AT, 0L)
                async { show(app, uuid, kind to at, ring = kind == ReminderKind.RING && app.repository.prefs.ringOnTime, silent = false) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun show(app: SarvakApp, uuid: String, expected: Pair<ReminderKind, Long>?, ring: Boolean, silent: Boolean) {
        val title: String
        val body: String
        if (uuid == ReminderScheduler.TEST_UUID) {
            title = "زنگ سروک کار می‌کند"
            body = "یادآوری‌ها هم همین‌طور خبر می‌دهند."
        } else {
            // متن همین لحظه از روی اطلاعات تازه ساخته می‌شود؛ مورد انجام‌شده، حذف‌شده یا جابه‌جاشده خبر نمی‌دهد
            val e = app.repository.db.getEntryByUuid(uuid) ?: return
            if (e.isDone || e.isDeleted) return
            if (expected != null && ReminderScheduler.moments(e).none { it.first == expected.first && abs(it.second - expected.second) < 1_000L }) return
            val person = app.repository.getContact(e.contactUuid)
            title = titleOf(e, person?.name, expected?.first == ReminderKind.NOTICE)
            body = bodyOf(e.copy(veiled = person?.isLocked == true))
        }
        ensureChannels(app)
        val manager = NotificationManagerCompat.from(app)
        if (!manager.areNotificationsEnabled()) return
        val id = uuid.hashCode()
        val open = PendingIntent.getActivity(
            app, id,
            Intent(app, MainActivity::class.java).putExtra(MainActivity.EXTRA_OPEN_ENTRY, uuid)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(app, if (ring) RING_CHANNEL else CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_bell)
            .setColor(0xFFE5AF0A.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(if (ring) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setSilent(silent)
            .setContentIntent(open)
        if (ring) {
            builder.setSound(ringSound(), AudioManager.STREAM_RING).setVibrate(VIBRATION)
                .setTimeoutAfter(RING_MS)
                .setDeleteIntent(broadcast(app, uuid, ACTION_CLOSED))
                .addAction(0, "قطع زنگ", broadcast(app, uuid, ACTION_STOP))
        } else if (!silent) builder.setSound(NoticeTone.uri(app))
        val notification = builder.build()
        if (ring) notification.flags = notification.flags or Notification.FLAG_INSISTENT
        runCatching { manager.notify(id, notification) }
    }

    private fun titleOf(e: EntryEntity, name: String?, early: Boolean): String {
        val what = if (Meeting.isMeeting(e)) (if (early) "یک ساعت تا جلسه" else "وقت جلسه است") else "یادآوری ${e.type.label}"
        return if (name == null) what else "$what · $name"
    }

    private fun bodyOf(e: EntryEntity): String = when {
        e.veiled -> "برای دیدن، قفل را باز کنید"
        e.isLocked -> "یادداشت قفل‌شده"
        Meeting.isMeeting(e) -> listOf("ساعت ${PersianDate.formatTime(e.dueAt!!)}", Meeting.topic(e)).filter { it.isNotBlank() }.joinToString(" · ")
        else -> e.content.ifBlank { "موعد ثبت‌شده در سروک" }
    }

    private fun broadcast(context: Context, uuid: String, action: String): PendingIntent = PendingIntent.getBroadcast(
        context, uuid.hashCode(),
        Intent(context, ReminderReceiver::class.java).setAction(action)
            .putExtra(ReminderScheduler.EXTRA_ENTRY_UUID, uuid).putExtra(EXTRA_POSTED, System.currentTimeMillis()),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    companion object {
        const val CHANNEL_ID = "sarvak_reminders_tone"
        private val OLD_CHANNELS = listOf("sarvak_reminders")
        const val RING_CHANNEL = "sarvak_ring"
        const val ACTION_STOP = "ir.sarvak.app.STOP_RING"
        const val ACTION_CLOSED = "ir.sarvak.app.RING_CLOSED"
        const val EXTRA_POSTED = "posted"
        const val RING_MS = 45_000L
        private val VIBRATION = longArrayOf(0, 700, 500, 700, 900)

        private fun ringSound() = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            NoticeTone.channel(context, nm, CHANNEL_ID, OLD_CHANNELS, "یادآوری‌های سروک") { description = "خبر پیش از جلسه و اعلان‌های آرام" }
            nm.createNotificationChannel(
                NotificationChannel(RING_CHANNEL, "زنگ سر وقت", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "زنگ زدن در زمان جلسه، اقدام یا هدف"
                    // بلندی و بی‌صدا بودنش با زنگ گوشی یکی است تا وسط کار ناگهان صدا نکند
                    setSound(ringSound(), AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    enableVibration(true)
                    vibrationPattern = VIBRATION
                }
            )
        }
    }
}
