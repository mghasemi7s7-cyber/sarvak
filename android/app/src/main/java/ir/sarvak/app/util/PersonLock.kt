package ir.sarvak.app.util

import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity

/**
 * قفل یک فرد. نشانه‌اش کنار برچسب‌های همان فرد می‌ماند تا بدون تغییر هاست، بین گوشی‌ها هم همگام شود؛
 * در صفحه‌ها هیچ‌وقت به‌شکل برچسب دیده نمی‌شود.
 */
object PersonLock {
    private const val MARK = "sarvak:lock"

    private fun parts(tags: String) = tags.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    fun isOn(tags: String): Boolean = MARK in parts(tags)

    /** برچسب‌هایی که کاربر خودش نوشته است. */
    fun visible(tags: String): String = if (isOn(tags)) (parts(tags) - MARK).joinToString(",") else tags

    fun put(tags: String, on: Boolean): String = if (on) (parts(tags) - MARK + MARK).joinToString(",") else visible(tags)
}

val ContactEntity.isLocked: Boolean get() = PersonLock.isOn(tags)

/** متنش جایی بیرون از خودش نشان داده نشود؛ چه خودش قفل باشد چه فردش. */
val EntryEntity.hidden: Boolean get() = isLocked || veiled
