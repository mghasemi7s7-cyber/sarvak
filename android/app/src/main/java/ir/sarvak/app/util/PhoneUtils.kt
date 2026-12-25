package ir.sarvak.app.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object PhoneUtils {

    fun normalizePhone(raw: String): String {
        var p = PersianDate.toLatinDigits(raw.trim())
            .replace(Regex("[^0-9+]"), "")
        p = when {
            p.startsWith("+98") -> "0" + p.substring(3)
            p.startsWith("0098") -> "0" + p.substring(4)
            p.length == 10 && p.startsWith("9") -> "0$p"
            else -> p
        }
        return p
    }

    fun openSmsComposer(context: Context, phone: String, body: String): Boolean {
        val cleanPhone = phone.trim()
        val uri = if (cleanPhone.isNotEmpty()) {
            Uri.parse("smsto:${Uri.encode(cleanPhone)}")
        } else {
            Uri.parse("smsto:")
        }
        return try {
            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                putExtra("sms_body", body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            try {
                val fallback = Intent(Intent.ACTION_VIEW, Uri.parse("sms:${Uri.encode(cleanPhone)}")).apply {
                    putExtra("sms_body", body)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            } catch (_: Exception) {
                Toast.makeText(context, "برنامه پیامک روی گوشی پیدا نشد.", Toast.LENGTH_SHORT).show()
                false
            }
        }
    }

    fun openDialer(context: Context, phone: String) {
        val clean = phone.trim()
        if (clean.isEmpty()) {
            Toast.makeText(context, "شماره تلفنی برای این فرد ثبت نشده است.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(clean)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "امکان باز کردن شماره‌گیر نیست.", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareText(context: Context, text: String) {
        try {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(intent, "اشتراک‌گذاری یادداشت")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "امکان اشتراک‌گذاری وجود ندارد.", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareFile(context: Context, path: String?, mime: String) {
        try {
            val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", java.io.File(path.orEmpty()))
            val send = Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            send.clipData = android.content.ClipData.newRawUri("", uri)
            context.startActivity(Intent.createChooser(send, "اشتراک‌گذاری").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            Toast.makeText(context, "این فایل روی گوشی پیدا نشد.", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, text: String, label: String = "سروک") {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "متن کپی شد.", Toast.LENGTH_SHORT).show()
    }
}
