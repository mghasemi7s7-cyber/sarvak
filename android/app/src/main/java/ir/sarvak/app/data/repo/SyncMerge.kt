package ir.sarvak.app.data.repo

import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity

/**
 * ادغام رکورد دریافتی از سرور با رکورد محلی.
 * فیلدی که سرور آن را نگه نمی‌دارد هرگز نباید نسخه‌ی محلی را پاک کند.
 */
object SyncMerge {

    /** null یعنی تغییر محلیِ جدیدتر و هنوز ارسال‌نشده است و باید دست‌نخورده بماند. */
    fun entry(local: EntryEntity?, remote: EntryEntity, remoteHasActionFields: Boolean): EntryEntity? {
        if (local != null && local.needsSync && local.updatedAt > remote.updatedAt) return null
        val sameMedia = local != null && local.mediaUuid == remote.mediaUuid
        val merged = remote.copy(
            mediaLocalPath = remote.mediaLocalPath ?: local?.mediaLocalPath,
            // آپلود ناموفق باید دفعه‌ی بعد دوباره امتحان شود
            mediaUploaded = if (sameMedia) local!!.mediaUploaded else remote.mediaUuid != null,
            needsSync = false
        )
        if (remoteHasActionFields || local == null) return merged
        return merged.copy(
            reminderAt = local.reminderAt,
            priority = local.priority,
            repeatRule = local.repeatRule,
            subtasksJson = local.subtasksJson
        )
    }

    fun contact(local: ContactEntity?, remote: ContactEntity, remoteHasCategory: Boolean): ContactEntity? {
        if (local != null && local.needsSync && local.updatedAt > remote.updatedAt) return null
        return remote.copy(
            category = if (remoteHasCategory) remote.category else local?.category.orEmpty(),
            // نشانی عکس مخصوص همین گوشی است و روی سرور نمی‌رود
            avatarUri = remote.avatarUri ?: local?.avatarUri,
            needsSync = false
        )
    }
}
