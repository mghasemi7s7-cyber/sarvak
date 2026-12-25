package ir.sarvak.app.util

import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast

enum class ChatChannel(val label: String) { CALL("تماس"), SMS("پیامک"), BALE("بله"), WHATSAPP("واتساپ"), TELEGRAM("تلگرام") }

/** باز کردن گفتگوی یک شماره در برنامه‌های نصب‌شده‌ی گوشی. */
object ChatLauncher {
    private const val BALE = "ir.nasim"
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
            ChatChannel.BALE -> openBale(context, phone)
        }
    }

    private fun telegram(number: String) = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?phone=$number"))

    /**
     * بله لینک رسمی با شماره ندارد. اگر گفتگوی این شماره را در مخاطبین گوشی ثبت کرده باشد همان باز می‌شود؛
     * وگرنه شماره کپی و خود بله باز می‌شود.
     */
    private fun openBale(context: Context, phone: String) {
        val row = runCatching { baleContactRow(context, phone) }.getOrNull()
        if (row != null && runCatching { context.startActivity(row.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess) return
        val launch = context.packageManager.getLaunchIntentForPackage(BALE)
        if (launch == null) return failed(context, ChatChannel.BALE)
        PhoneUtils.copyToClipboard(context, PhoneUtils.normalizePhone(phone), message = "شماره کپی شد؛ در جستجوی بله بچسبانید.")
        start(context, launch, ChatChannel.BALE)
    }

    private fun baleContactRow(context: Context, phone: String): Intent? {
        val resolver = context.contentResolver
        val lookup = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phone.trim()))
        val ids = buildSet {
            resolver.query(lookup, arrayOf(ContactsContract.PhoneLookup._ID), null, null, null)?.use { while (it.moveToNext()) add(it.getLong(0)) }
        }
        ids.forEach { id ->
            resolver.query(
                ContactsContract.Data.CONTENT_URI,
                arrayOf(ContactsContract.Data._ID, ContactsContract.Data.MIMETYPE),
                "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} LIKE ?",
                arrayOf(id.toString(), "%$BALE%"), null
            )?.use { rows ->
                while (rows.moveToNext()) {
                    val mime = rows.getString(1)
                    if ("call" in mime.lowercase()) continue
                    return Intent(Intent.ACTION_VIEW)
                        .setDataAndType(ContentUris.withAppendedId(ContactsContract.Data.CONTENT_URI, rows.getLong(0)), mime)
                        .setPackage(BALE)
                }
            }
        }
        return null
    }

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
