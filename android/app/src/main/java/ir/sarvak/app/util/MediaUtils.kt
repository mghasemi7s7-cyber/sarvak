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
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var currentUuid: String? = null
    private var startedAtMs: Long = 0L

    val isRecording: Boolean
        get() = recorder != null

    fun start(): Boolean {
        return try {
            stopAndDiscard()
            val uuid = UUID.randomUUID().toString()
            val outFile = File(MediaUtils.mediaDir(context), "voice_$uuid.m4a")
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(64000)
            r.setAudioSamplingRate(32000)
            r.setOutputFile(outFile.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            currentFile = outFile
            currentUuid = uuid
            startedAtMs = System.currentTimeMillis()
            true
        } catch (_: Exception) {
            stopAndDiscard()
            false
        }
    }

    /**
     * برمی‌گرداند: (mediaUuid, file, durationMs)
     */
    fun stopAndSave(): Triple<String, File, Int>? {
        val r = recorder ?: return null
        val file = currentFile ?: return null
        val uuid = currentUuid ?: return null
        val duration = (System.currentTimeMillis() - startedAtMs).toInt().coerceAtLeast(500)
        return try {
            r.stop()
            r.release()
            recorder = null
            currentFile = null
            currentUuid = null
            if (file.exists() && file.length() > 0) Triple(uuid, file, duration) else null
        } catch (_: Exception) {
            try { r.release() } catch (_: Exception) {}
            recorder = null
            try { file.delete() } catch (_: Exception) {}
            currentFile = null
            currentUuid = null
            null
        }
    }

    fun stopAndDiscard() {
        recorder?.let { r ->
            try { r.stop() } catch (_: Exception) {}
            try { r.release() } catch (_: Exception) {}
        }
        recorder = null
        currentFile?.let { f ->
            try { if (f.exists()) f.delete() } catch (_: Exception) {}
        }
        currentFile = null
        currentUuid = null
    }
}

class VoicePlayer {
    private var player: MediaPlayer? = null
    var activeUuid: String? = null
        private set

    fun play(
        uuid: String,
        path: String,
        onComplete: () -> Unit
    ): Boolean {
        return try {
            stop()
            val file = File(path)
            if (!file.exists()) return false
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stop()
                    onComplete()
                }
                prepare()
                start()
            }
            player = mp
            activeUuid = uuid
            true
        } catch (_: Exception) {
            stop()
            false
        }
    }

    fun currentPositionMs(): Int = try { player?.currentPosition ?: 0 } catch (_: Exception) { 0 }
    fun durationMs(): Int = try { player?.duration ?: 0 } catch (_: Exception) { 0 }
    fun isPlaying(): Boolean = try { player?.isPlaying == true } catch (_: Exception) { false }

    fun stop() {
        player?.let { mp ->
            try { if (mp.isPlaying) mp.stop() } catch (_: Exception) {}
            try { mp.release() } catch (_: Exception) {}
        }
        player = null
        activeUuid = null
    }
}
