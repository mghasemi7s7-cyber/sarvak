package ir.sarvak.app.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import ir.sarvak.app.R
import ir.sarvak.app.SarvakApp

/** صدای کوتاه «فرستاده شد». با بی‌صدا بودن گوشی شنیده نمی‌شود. */
object SendSound {
    private var pool: SoundPool? = null
    private var id = 0

    /** پیش از اولین فرستادن آماده می‌شود تا صدا دیرتر از حرکت نیاید. */
    @Synchronized
    fun prepare(context: Context) {
        if (pool != null) return
        runCatching {
            val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            pool = SoundPool.Builder().setMaxStreams(2).setAudioAttributes(attributes).build().also { id = it.load(context.applicationContext, R.raw.sent_swoosh, 1) }
        }
    }

    fun play(context: Context) {
        if (!(context.applicationContext as SarvakApp).repository.prefs.sendSound) return
        prepare(context)
        runCatching { pool?.play(id, 0.7f, 0.7f, 1, 0, 1f) }
    }
}
