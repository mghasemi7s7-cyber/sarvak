package ir.sarvak.app.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import ir.sarvak.app.R

/** صدای یکسان اعلان‌های سروک. زنگ سر وقت جداست، چون باید بلند و طولانی بماند. */
object NoticeTone {
    /** با نام و نه با شماره؛ شماره‌ی فایل‌ها در نسخه‌های بعد جابه‌جا می‌شود و کانال نشانی قدیمی را نگه می‌دارد. */
    fun uri(context: Context): Uri = Uri.parse("android.resource://${context.packageName}/raw/${context.resources.getResourceEntryName(R.raw.note_tone)}")

    /**
     * صدای کانال بعد از ساخته شدن عوض نمی‌شود، پس کانال تازه جای [old] را می‌گیرد؛
     * اگر کاربر اعلان قبلی را خاموش یا آرام کرده باشد، همان می‌ماند.
     */
    @RequiresApi(Build.VERSION_CODES.O)
    fun channel(context: Context, manager: NotificationManager, id: String, old: List<String>, name: String, more: NotificationChannel.() -> Unit) {
        val level = old.firstNotNullOfOrNull { manager.getNotificationChannel(it) }?.importance ?: NotificationManager.IMPORTANCE_HIGH
        manager.createNotificationChannel(NotificationChannel(id, name, level).apply {
            setSound(uri(context), AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            more()
        })
        old.forEach { manager.deleteNotificationChannel(it) }
    }
}
