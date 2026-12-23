package ir.sarvak.app.data.model

import java.util.UUID

enum class EntryType(val key: String, val label: String) {
    NOTE("note", "یادداشت"),
    ACTION("action", "اقدام"),
    FEEDBACK("feedback", "بازخورد"),
    DEAL("deal", "معامله");

    companion object {
        fun fromKey(key: String?): EntryType {
            return entries.firstOrNull { it.key == key } ?: NOTE
        }
    }
}

enum class SmsStatus(val key: String, val label: String) {
    NONE("none", ""),
    OPENED("opened", "بازشده در پیامک"),
    SENT("sent", "ارسال‌شده با پیامک"),
    CANCELLED("cancelled", "لغوشده");

    companion object {
        fun fromKey(key: String?): SmsStatus {
            return entries.firstOrNull { it.key == key } ?: NONE
        }
    }
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "مطابق گوشی"),
    LIGHT("light", "روشن"),
    DARK("dark", "تاریک");

    companion object {
        fun fromKey(key: String?): ThemeMode {
            return entries.firstOrNull { it.key == key } ?: SYSTEM
        }
    }
}

data class ContactEntity(
    val uuid: String = UUID.randomUUID().toString(),
    val name: String,
    val phone: String = "",
    val phoneNormalized: String = "",
    val company: String = "",
    val tags: String = "",
    val summaryNote: String = "",
    val isPinned: Boolean = false,
    val avatarColor: Int = 0,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val needsSync: Boolean = true
)

data class EntryEntity(
    val uuid: String = UUID.randomUUID().toString(),
    val contactUuid: String,
    val type: EntryType = EntryType.NOTE,
    val content: String,
    val amount: Long? = null,
    val dueAt: Long? = null,
    val isDone: Boolean = false,
    val sentViaSms: Boolean = false,
    val smsStatus: SmsStatus = SmsStatus.NONE,
    val smsSentAt: Long? = null,
    val smsPhone: String? = null,
    val mediaType: String? = null, // "image" or "audio"
    val mediaUuid: String? = null,
    val mediaLocalPath: String? = null,
    val mediaName: String? = null,
    val mediaDurationMs: Int? = null,
    val mediaUploaded: Boolean = false,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val needsSync: Boolean = true
)

data class ContactSummary(
    val contact: ContactEntity,
    val lastEntry: EntryEntity? = null,
    val openActionsCount: Int = 0,
    val dealsCount: Int = 0,
    val smsCount: Int = 0,
    val mediaCount: Int = 0,
    val totalEntriesCount: Int = 0
)

data class OverviewEntryItem(
    val entry: EntryEntity,
    val contactName: String,
    val contactPhone: String
)

data class OverviewStats(
    val contactsCount: Int = 0,
    val openActionsCount: Int = 0,
    val dealsCount: Int = 0,
    val dealsTotalAmount: Long = 0L,
    val smsCount: Int = 0,
    val mediaCount: Int = 0,
    val totalEntriesCount: Int = 0
)

data class UserProfile(
    val id: Long = 0,
    val name: String = "",
    val email: String = ""
)

data class SyncResult(
    val ok: Boolean,
    val message: String,
    val pushedContacts: Int = 0,
    val pushedEntries: Int = 0,
    val pulledContacts: Int = 0,
    val pulledEntries: Int = 0,
    val uploadedMedia: Int = 0
)

data class AppleImportResult(
    val contactUuid: String,
    val importedNotes: Int,
    val importedMedia: Int
)
