package ir.sarvak.app.data.model

import java.util.UUID

enum class EntryType(val key: String, val label: String) {
    NOTE("note", "یادداشت"),
    ACTION("action", "اقدام"),
    FEEDBACK("feedback", "بازخورد"),
    DEAL("deal", "معامله"),
    OKR("okr", "OKR");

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

enum class CloudProvider(val key: String, val label: String) {
    SUPABASE("supabase", "Supabase رایگان"),
    PHP_HOST("php_host", "هاست PHP ایران");

    companion object {
        fun fromKey(key: String?): CloudProvider {
            return entries.firstOrNull { it.key == key } ?: SUPABASE
        }
    }
}

enum class NotesViewMode(val key: String, val label: String) {
    LIST("list", "فهرست استاندارد"),
    COMPACT("compact", "فهرست فشرده"),
    GALLERY("gallery", "گالری ۲ ستونه"),
    GROUPED_DATE("date", "بر اساس تاریخ");

    companion object {
        fun fromKey(key: String?): NotesViewMode {
            return entries.firstOrNull { it.key == key } ?: LIST
        }
    }
}

enum class NotesSortOrder(val key: String, val label: String) {
    UPDATED_DESC("updated_desc", "آخرین ویرایش"),
    CREATED_DESC("created_desc", "جدیدترین ایجاد"),
    TITLE_ASC("title_asc", "عنوان (الفبا)"),
    AMOUNT_DESC("amount_desc", "بیشترین مبلغ");

    companion object {
        fun fromKey(key: String?): NotesSortOrder {
            return entries.firstOrNull { it.key == key } ?: UPDATED_DESC
        }
    }
}

enum class NoteStartStyle(val key: String, val label: String) {
    TITLE("title", "عنوان"),
    HEADING("heading", "تیتر"),
    SUBHEADING("subheading", "زیرتیتر"),
    BODY("body", "متن");

    companion object {
        fun fromKey(key: String?): NoteStartStyle =
            entries.firstOrNull { it.key == key } ?: TITLE
    }
}

enum class CheckedSortMode(val key: String, val label: String) {
    MANUAL("manual", "دستی"),
    AUTO("auto", "خودکار (انتقال به پایین)");

    companion object {
        fun fromKey(key: String?): CheckedSortMode =
            entries.firstOrNull { it.key == key } ?: MANUAL
    }
}

enum class MathResultsMode(val key: String, val label: String) {
    SUGGEST("suggest", "پیشنهاد نتیجه"),
    INSERT("insert", "درج خودکار"),
    OFF("off", "خاموش");

    companion object {
        fun fromKey(key: String?): MathResultsMode =
            entries.firstOrNull { it.key == key } ?: SUGGEST
    }
}

enum class NoteTextSize(val key: String, val label: String, val scale: Float) {
    SMALL("small", "کوچک", 0.90f),
    NORMAL("normal", "عادی", 1.00f),
    LARGE("large", "بزرگ", 1.14f);

    companion object {
        fun fromKey(key: String?): NoteTextSize =
            entries.firstOrNull { it.key == key } ?: NORMAL
    }
}

enum class ActionPriority(val level: Int, val label: String) {
    NONE(0, "عادی"),
    LOW(1, "کم"),
    MEDIUM(2, "متوسط"),
    HIGH(3, "فوری");

    companion object {
        fun fromLevel(level: Int): ActionPriority =
            entries.firstOrNull { it.level == level } ?: NONE
    }
}

enum class ActionRepeat(val key: String, val label: String) {
    NONE("", "بدون تکرار"),
    DAILY("daily", "روزانه"),
    WEEKLY("weekly", "هفتگی"),
    MONTHLY("monthly", "ماهانه");

    companion object {
        fun fromKey(key: String?): ActionRepeat =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

enum class ContactCategory(val key: String, val label: String) {
    NONE("", "بدون دسته"),
    CUSTOMER("customer", "مشتری"),
    EMPLOYEE("employee", "کارمند"),
    SUPPLIER("supplier", "تامین‌کننده"),
    COLLEAGUE("colleague", "همکار"),
    FRIEND("friend", "دوست و آشنا"),
    FAMILY("family", "خانواده"),
    OTHER("other", "سایر");

    companion object {
        fun fromKey(key: String?): ContactCategory =
            entries.firstOrNull { it.key == key } ?: NONE
    }
}

data class CustomContactCategory(
    val key: String,
    val label: String,
    val colorIndex: Int = 0
)

data class OkrKeyResult(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val progress: Int = 0 // 0..100
)

data class OkrData(
    val period: String = "زمستان ۱۴۰۵",
    val keyResults: List<OkrKeyResult> = emptyList()
) {
    val overallProgress: Int
        get() = if (keyResults.isEmpty()) 0
        else keyResults.sumOf { it.progress.coerceIn(0, 100) } / keyResults.size
}

data class ContactBalance(
    val paidTotal: Long = 0L,     // پرداخت کردم / طلب (+)
    val receivedTotal: Long = 0L, // دریافت کردم / بدهی (-)
    val dealCount: Int = 0
) {
    val netBalance: Long get() = paidTotal - receivedTotal
}

data class ActionSubtask(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val done: Boolean = false
)

data class FolderEntity(
    val uuid: String = UUID.randomUUID().toString(),
    val name: String,
    val colorIndex: Int = 0,
    val sortOrder: Int = 0,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val needsSync: Boolean = true
)

data class ContactEntity(
    val uuid: String = UUID.randomUUID().toString(),
    val name: String,
    val phone: String = "",
    val phoneNormalized: String = "",
    val company: String = "",
    val category: String = "",
    val tags: String = "",
    val summaryNote: String = "",
    val isPinned: Boolean = false,
    val avatarColor: Int = 0,
    val avatarUri: String? = null,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val needsSync: Boolean = true
)

data class EntryEntity(
    val uuid: String = UUID.randomUUID().toString(),
    val contactUuid: String,
    val type: EntryType = EntryType.NOTE,
    val title: String = "",
    val content: String,
    val richJson: String? = null,
    val folderUuid: String? = null,
    val tagsCsv: String = "",
    val isPinned: Boolean = false,
    val isLocked: Boolean = false,
    val bgColor: Int = 0,
    val amount: Long? = null,
    val dueAt: Long? = null,
    val reminderAt: Long? = null,
    val priority: Int = 0,
    val repeatRule: String = "",
    val subtasksJson: String? = null,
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
    val deletedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val needsSync: Boolean = true,
    /** فردِ این نوشته قفل است؛ فقط برای نمایش است و جایی ذخیره نمی‌شود. */
    val veiled: Boolean = false
)

data class NoteWithMeta(
    val entry: EntryEntity,
    val contactName: String = "",
    val folderName: String = ""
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
    val dealsPaid: Long = 0L,
    val dealsReceived: Long = 0L,
    val smsCount: Int = 0,
    val mediaCount: Int = 0,
    val lockedCount: Int = 0,
    val trashCount: Int = 0,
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
