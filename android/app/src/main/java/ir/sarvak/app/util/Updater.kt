package ir.sarvak.app.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import ir.sarvak.app.BuildConfig
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class UpdateStep { IDLE, CHECKING, LATEST, CHECK_FAILED, AVAILABLE, DOWNLOADING, DOWNLOAD_FAILED, NEEDS_PERMISSION, READY }

/** بررسی، دانلود و نصب نسخه‌ی تازه از داخل خود برنامه؛ با عوض کردن صفحه دانلود قطع نمی‌شود. */
object Updater {
    var step by mutableStateOf(UpdateStep.IDLE)
        private set
    var version by mutableStateOf<String?>(null)
        private set
    var progress by mutableFloatStateOf(0f)
        private set
    private var file: File? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** یک دکمه که در هر مرحله کار درست همان مرحله را می‌کند. */
    fun next(context: Context) {
        val app = context.applicationContext
        when (step) {
            UpdateStep.CHECKING, UpdateStep.DOWNLOADING -> Unit
            UpdateStep.IDLE, UpdateStep.LATEST, UpdateStep.CHECK_FAILED -> check()
            UpdateStep.AVAILABLE, UpdateStep.DOWNLOAD_FAILED -> download(app)
            UpdateStep.NEEDS_PERMISSION, UpdateStep.READY -> install(app)
        }
    }

    /** بعد از برگشت از صفحه‌ی اجازه، خودش نصب را ادامه می‌دهد. */
    fun onResume(context: Context) {
        if (step == UpdateStep.NEEDS_PERMISSION && canInstall(context)) install(context.applicationContext)
    }

    private fun check() {
        step = UpdateStep.CHECKING
        scope.launch {
            val latest = runCatching { withContext(Dispatchers.IO) { UpdateChecker.latestVersion() } }.getOrNull()
            step = when {
                latest == null -> UpdateStep.CHECK_FAILED
                UpdateChecker.isNewer(latest, BuildConfig.VERSION_NAME) -> { version = latest; UpdateStep.AVAILABLE }
                else -> UpdateStep.LATEST
            }
        }
    }

    private fun download(app: Context) {
        val target = version ?: return
        step = UpdateStep.DOWNLOADING
        progress = 0f
        scope.launch {
            file = runCatching { withContext(Dispatchers.IO) { fetch(app, target) } }.getOrNull()
            if (file == null) step = UpdateStep.DOWNLOAD_FAILED else install(app)
        }
    }

    private fun fetch(app: Context, target: String): File {
        val dir = File(app.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val part = File(dir, "sarvak.part")
        val conn = (URL(UpdateChecker.downloadUrl(target)).openConnection() as HttpURLConnection).apply { connectTimeout = 15_000; readTimeout = 30_000 }
        try {
            check(conn.responseCode == 200)
            val total = conn.contentLength.toLong()
            conn.inputStream.use { copy(it, part, total) { p -> progress = p } }
        } finally {
            conn.disconnect()
        }
        // فایل ناقص یا فایلی که سروکِ تازه‌تر نیست به نصب نمی‌رسد؛ امضا را هم خود گوشی بررسی می‌کند
        val info = app.packageManager.getPackageArchiveInfo(part.path, 0)
        check(info != null && info.packageName == app.packageName && PackageInfoCompat.getLongVersionCode(info) > BuildConfig.VERSION_CODE)
        return File(dir, "sarvak-$target.apk").also { check(part.renameTo(it)) }
    }

    internal fun copy(input: InputStream, to: File, total: Long, onProgress: (Float) -> Unit) {
        var done = 0L
        to.outputStream().use { out ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                out.write(buffer, 0, n)
                done += n
                if (total > 0) onProgress((done.toFloat() / total).coerceIn(0f, 1f))
            }
        }
        check(total <= 0 || done == total) { "ناقص" }
    }

    private fun canInstall(context: Context) = Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    private fun install(app: Context) {
        val apk = file?.takeIf { it.exists() }
        if (apk == null) { step = UpdateStep.AVAILABLE; return }
        val intent = if (!canInstall(app)) {
            step = UpdateStep.NEEDS_PERMISSION
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${app.packageName}"))
        } else {
            step = UpdateStep.READY
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", apk), "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { app.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    /** فقط برای آزمون. */
    internal fun preview(step: UpdateStep, version: String?, progress: Float = 0f) { this.step = step; this.version = version; this.progress = progress }
}
