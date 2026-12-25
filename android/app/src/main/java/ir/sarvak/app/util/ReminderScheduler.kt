package ir.sarvak.app.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.repo.SarvakRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** NOTICE اعلان آرامِ پیش از موعد است و RING زنگِ خودِ موعد. */
enum class ReminderKind(val action: String?) { NOTICE(null), RING("ir.sarvak.app.RING") }

object ReminderScheduler {
    const val EXTRA_ENTRY_UUID = "entry_uuid"
    const val EXTRA_AT = "at"
    const val TEST_UUID = "ring-test"

    /** جلسه: یک ساعت قبل خبر و سر وقت زنگ. بقیه: زنگ در همان زمانی که کاربر گذاشته. */
    fun moments(e: EntryEntity): List<Pair<ReminderKind, Long>> {
        val remind = e.reminderAt
        if (remind == null || e.isDone || e.isDeleted) return emptyList()
        val due = e.dueAt
        return if (due != null && remind < due) listOf(ReminderKind.NOTICE to remind, ReminderKind.RING to due)
        else listOf(ReminderKind.RING to remind)
    }

    fun sync(context: Context, e: EntryEntity) {
        if (e.isDone || e.isDeleted) {
            cancel(context, e.uuid)
            return
        }
        val moments = moments(e).toMap()
        ReminderKind.entries.forEach { kind ->
            val at = moments[kind]
            if (at != null && at > System.currentTimeMillis()) setAlarm(context, e.uuid, kind, at)
            else clearAlarm(context, e.uuid, kind)
        }
    }

    /** بعد از روشن شدن گوشی، به‌روزرسانی برنامه یا همگام‌سازی، همه‌ی یادآوری‌های آینده دوباره چیده می‌شوند. */
    suspend fun syncAll(context: Context, repository: SarvakRepository) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        repository.db.getAllEntries(includeDeleted = true)
            .filter { maxOf(it.dueAt ?: 0L, it.reminderAt ?: 0L) > now }
            .forEach { sync(context, it) }
    }

    fun cancel(context: Context, entryUuid: String) {
        ReminderKind.entries.forEach { clearAlarm(context, entryUuid, it) }
        runCatching { NotificationManagerCompat.from(context).cancel(entryUuid.hashCode()) }
    }

    /** ده ثانیه بعد، از همان مسیر واقعی زنگ می‌زند. */
    fun scheduleTest(context: Context) = setAlarm(context, TEST_UUID, ReminderKind.RING, System.currentTimeMillis() + 10_000L)

    private fun intent(context: Context, kind: ReminderKind) = Intent(context, ReminderReceiver::class.java).setAction(kind.action)

    private fun setAlarm(context: Context, uuid: String, kind: ReminderKind, at: Long) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = PendingIntent.getBroadcast(
            context, uuid.hashCode(),
            intent(context, kind).putExtra(EXTRA_ENTRY_UUID, uuid).putExtra(EXTRA_AT, at),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()) {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            } else {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
            }
        }
    }

    private fun clearAlarm(context: Context, uuid: String, kind: ReminderKind) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = PendingIntent.getBroadcast(
            context, uuid.hashCode(), intent(context, kind), PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        runCatching { manager.cancel(pi) }
        runCatching { pi.cancel() }
    }
}
