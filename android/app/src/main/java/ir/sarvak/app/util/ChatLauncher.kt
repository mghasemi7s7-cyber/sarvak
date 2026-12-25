package ir.sarvak.app.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.graphics.drawable.Drawable
import android.provider.Telephony
import android.widget.Toast

enum class ChatChannel(val label: String) { CALL("تماس"), SMS("پیامک"), BALE("بله"), WHATSAPP("واتساپ"), TELEGRAM("تلگرام") }

/** باز کردن گفتگوی یک شماره در برنامه‌های نصب‌شده‌ی گوشی. */
object ChatLauncher {
    private const val BALE = "ir.nasim"
    private const val TELEGRAM = "org.telegram.messenger"
    private val WHATSAPPS = listOf("com.whatsapp", "com.whatsapp.w4b")

    /** «۰۹۱۲…» را به «98912…» تبدیل می‌کند. */
    fun international(phone: String): String {
        val p = PhoneUtils.normalizePhone(phone)
        return when {
            p.startsWith("+") -> p.drop(1)
            p.startsWith("00") -> p.drop(2)
            p.startsWith("0") -> "98" + p.drop(1)
            else -> p
        }
    }

    /** فقط برنامه‌هایی که روی گوشی هستند. */
    fun available(context: Context): List<ChatChannel> = ChatChannel.entries.filter {
        when (it) {
            ChatChannel.CALL, ChatChannel.SMS -> true
            ChatChannel.BALE -> installed(context, BALE)
            ChatChannel.WHATSAPP -> WHATSAPPS.any { p -> installed(context, p) }
            ChatChannel.TELEGRAM -> telegram("").resolveActivity(context.packageManager) != null
        }
    }

    /** نشان واقعی همان برنامه روی گوشی. */
    fun icon(context: Context, channel: ChatChannel): Drawable? = runCatching {
        val pm = context.packageManager
        val pkg = when (channel) {
            ChatChannel.CALL -> return null
            ChatChannel.SMS -> Telephony.Sms.getDefaultSmsPackage(context)
            ChatChannel.BALE -> BALE
            ChatChannel.WHATSAPP -> WHATSAPPS.first { installed(context, it) }
            ChatChannel.TELEGRAM -> telegram("").resolveActivity(pm)?.packageName?.takeIf { it != "android" } ?: TELEGRAM
        }
        pm.getApplicationIcon(pkg)
    }.getOrNull()

    fun open(context: Context, channel: ChatChannel, phone: String) {
        val number = international(phone)
        when (channel) {
            ChatChannel.CALL -> PhoneUtils.openDialer(context, phone)
            ChatChannel.SMS -> start(context, Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(phone.trim())}")), channel)
            ChatChannel.WHATSAPP -> {
                val apps = WHATSAPPS.filter { installed(context, it) }
                // اگر هر دو نسخه نصب باشد، خود گوشی می‌پرسد کدام
                val intent = if (apps.size == 1) Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$number")).setPackage(apps[0])
                else Intent(Intent.ACTION_VIEW, Uri.parse("whatsapp://send?phone=$number"))
                start(context, intent, channel)
            }
            ChatChannel.TELEGRAM -> start(context, telegram(number), channel)
            // بله لینک خودش را می‌گیرد و شماره‌ی داخلش را جستجو می‌کند؛ شماره باید بدون «+» باشد
            ChatChannel.BALE -> start(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://ble.ir/$number")).setPackage(BALE), channel)
        }
    }

    private fun telegram(number: String) = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?phone=$number"))

    private fun installed(context: Context, pkg: String): Boolean =
        runCatching { context.packageManager.getApplicationInfo(pkg, 0).enabled }.getOrDefault(false)

    private fun start(context: Context, intent: Intent, channel: ChatChannel) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            failed(context, channel)
        }
    }

    private fun failed(context: Context, channel: ChatChannel) =
        Toast.makeText(context, "${channel.label} باز نشد.", Toast.LENGTH_SHORT).show()
}
