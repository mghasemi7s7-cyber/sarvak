package ir.sarvak.app.util

import java.net.HttpURLConnection
import java.net.URL

/** آخرین نسخه‌ی منتشرشده را از صفحه‌ی انتشار سروک می‌پرسد؛ هیچ اطلاعاتی از کاربر فرستاده نمی‌شود. */
object UpdateChecker {
    private const val RELEASES = "https://github.com/mostafaghasemibs-gif/sarvak/releases"

    fun downloadUrl(version: String) = "$RELEASES/download/v$version/sarvak-release.apk"

    /** شماره‌ی آخرین نسخه؛ اگر اینترنت نباشد خطا می‌دهد. */
    fun latestVersion(): String {
        val conn = (URL("$RELEASES/latest").openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            requestMethod = "HEAD"
            connectTimeout = 12000
            readTimeout = 12000
        }
        try {
            return versionFromLocation(conn.getHeaderField("Location")) ?: error("no release")
        } finally {
            conn.disconnect()
        }
    }

    fun versionFromLocation(location: String?): String? =
        location?.let { Regex("/tag/v(\\d+(?:\\.\\d+)*)$").find(it)?.groupValues?.get(1) }

    fun isNewer(latest: String, current: String): Boolean {
        val a = latest.split('.').map { it.toIntOrNull() ?: 0 }
        val b = current.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(a.size, b.size)) {
            val d = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
            if (d != 0) return d > 0
        }
        return false
    }
}
