package ir.sarvak.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID

object MediaUtils {

    fun mediaDir(context: Context): File {
        val dir = File(context.filesDir, "media")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun cameraCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "camera")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun createCameraOutputUri(context: Context): Pair<Uri, File> {
        val file = File(cameraCacheDir(context), "cam_${UUID.randomUUID()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return uri to file
    }

    /**
     * کپی و فشرده‌سازی هوشمند عکس برای حجم مناسب روی اینترنت موبایل ایران
     */
    fun saveCompressedImage(context: Context, sourceUri: Uri, maxDim: Int = 1600): Pair<String, File>? {
        return try {
            val mediaUuid = UUID.randomUUID().toString()
            val outFile = File(mediaDir(context), "img_$mediaUuid.jpg")

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            val longest = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            while (longest / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val original = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scale = minOf(
                1f,
                maxDim.toFloat() / maxOf(original.width, original.height).coerceAtLeast(1)
            )
            val finalBitmap = if (scale < 0.99f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * scale).toInt().coerceAtLeast(1),
                    (original.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                original
            }

            FileOutputStream(outFile).use { fos ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 82, fos)
            }
            if (finalBitmap !== original) original.recycle()
            finalBitmap.recycle()

            mediaUuid to outFile
        } catch (_: Exception) {
            null
        }
    }

    fun formatDuration(durationMs: Int?): String {
        val totalSec = ((durationMs ?: 0) / 1000).coerceAtLeast(0)
        val m = totalSec / 60
        val s = totalSec % 60
        return PersianDate.toPersianDigits(String.format(Locale.US, "%02d:%02d", m, s))
    }

    fun loadBitmapThumbnail(path: String, maxDim: Int = 900): Bitmap? {
        return try {
            val file = File(path)
            if (!file.exists()) return null
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            var sample = 1
            val maxSide = maxOf(opts.outWidth, opts.outHeight)
            while (maxSide / sample > maxDim * 2) {
                sample *= 2
            }
            BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
        } catch (_: Exception) {
            null
        }
    }
}

class VoiceRecorder(private val context: Context) {
    private val lock = Any()
    @Volatile private var recorder: MediaRecorder? = null
    @Volatile private var currentFile: File? = null
    @Volatile private var currentUuid: String? = null
    @Volatile private var startedAtMs: Long = 0L

    val isRecording: Boolean
        get() = recorder != null

    /**
     * همیشه باید روی Dispatchers.IO صدا زده شود تا ترد اصلی UI هرگز هنگ نکند.
     */
    fun start(): Boolean = synchronized(lock) {
        stopAndDiscardLocked()
        val uuid = UUID.randomUUID().toString()
        val outFile = File(MediaUtils.mediaDir(context), "voice_$uuid.m4a")
        val attempts = listOf(44100 to 96000, 16000 to 64000, 0 to 0)
        for ((rate, bitrate) in attempts) {
            var r: MediaRecorder? = null
            try {
                r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    MediaRecorder(context)
                } else {
                    @Suppress("DEPRECATION")
                    MediaRecorder()
                }
                r.setAudioSource(MediaRecorder.AudioSource.MIC)
                r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                if (bitrate > 0) r.setAudioEncodingBitRate(bitrate)
                if (rate > 0) r.setAudioSamplingRate(rate)
                r.setOutputFile(outFile.absolutePath)
                r.prepare()
                r.start()
                recorder = r
                currentFile = outFile
                currentUuid = uuid
                startedAtMs = System.currentTimeMillis()
                return@synchronized true
            } catch (_: Throwable) {
                try { r?.reset() } catch (_: Throwable) {}
                try { r?.release() } catch (_: Throwable) {}
                try { if (outFile.exists()) outFile.delete() } catch (_: Throwable) {}
            }
        }
        false
    }

    /**
     * همیشه باید روی Dispatchers.IO صدا زده شود.
     * برمی‌گرداند: (mediaUuid, file, durationMs)
     */
    fun stopAndSave(): Triple<String, File, Int>? = synchronized(lock) {
        val r = recorder ?: return@synchronized null
        val file = currentFile ?: return@synchronized null
        val uuid = currentUuid ?: return@synchronized null
        val elapsed = System.currentTimeMillis() - startedAtMs
        val duration = elapsed.toInt().coerceAtLeast(500)
        return@synchronized try {
            // برخی چیپست‌های اندروید اگر stop زیر ۴۰۰ میلی‌ثانیه صدا زده شود هنگ یا کرش می‌کنند
            if (elapsed < 400L) {
                try { Thread.sleep(400L - elapsed) } catch (_: InterruptedException) {}
            }
            r.stop()
            r.release()
            recorder = null
            currentFile = null
            currentUuid = null
            if (file.exists() && file.length() > 0) Triple(uuid, file, duration) else null
        } catch (_: Throwable) {
            try { r.reset() } catch (_: Throwable) {}
            try { r.release() } catch (_: Throwable) {}
            recorder = null
            try { if (file.exists()) file.delete() } catch (_: Throwable) {}
            currentFile = null
            currentUuid = null
            null
        }
    }

    fun stopAndDiscard() = synchronized(lock) {
        stopAndDiscardLocked()
    }

    private fun stopAndDiscardLocked() {
        val r = recorder
        val f = currentFile
        recorder = null
        currentFile = null
        currentUuid = null
        if (r != null) {
            try { r.stop() } catch (_: Throwable) {}
            try { r.reset() } catch (_: Throwable) {}
            try { r.release() } catch (_: Throwable) {}
        }
        if (f != null) {
            try { if (f.exists()) f.delete() } catch (_: Throwable) {}
        }
    }
}

class VoicePlayer {
    @Volatile private var player: MediaPlayer? = null
    @Volatile var activeUuid: String? = null
        private set
    @Volatile private var isPrepared: Boolean = false

    fun play(
        uuid: String,
        path: String,
        onComplete: () -> Unit
    ): Boolean {
        return try {
            stop()
            val file = File(path)
            if (!file.exists()) return false
            val mp = MediaPlayer()
            isPrepared = false
            mp.setDataSource(file.absolutePath)
            mp.setOnPreparedListener { ready ->
                if (player === ready) {
                    isPrepared = true
                    try { ready.start() } catch (_: Throwable) { stop(); onComplete() }
                }
            }
            mp.setOnCompletionListener {
                stop()
                onComplete()
            }
            mp.setOnErrorListener { _, _, _ ->
                stop()
                onComplete()
                true
            }
            player = mp
            activeUuid = uuid
            mp.prepareAsync()
            true
        } catch (_: Throwable) {
            stop()
            false
        }
    }

    fun currentPositionMs(): Int = try { if (isPrepared) player?.currentPosition ?: 0 else 0 } catch (_: Throwable) { 0 }
    fun durationMs(): Int = try { if (isPrepared) player?.duration ?: 0 else 0 } catch (_: Throwable) { 0 }
    fun isPlaying(): Boolean = try { isPrepared && player?.isPlaying == true } catch (_: Throwable) { false }
    fun isActive(): Boolean = player != null

    fun stop() {
        val mp = player
        player = null
        activeUuid = null
        isPrepared = false
        if (mp != null) {
            try { if (mp.isPlaying) mp.stop() } catch (_: Throwable) {}
            try { mp.release() } catch (_: Throwable) {}
        }
    }
}
