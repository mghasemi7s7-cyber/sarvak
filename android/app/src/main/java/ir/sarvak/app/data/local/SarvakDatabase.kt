package ir.sarvak.app.data.local

import ir.sarvak.app.util.BalanceCalculator
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.MoneyTx
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.FolderEntity
import ir.sarvak.app.data.model.NoteWithMeta
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.data.repo.SyncMerge
import ir.sarvak.app.util.PhoneUtils

class SarvakDatabase(context: Context) :
    SQLiteOpenHelper(context, "sarvak.db", null, 7) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE contacts (
                uuid TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                phone TEXT NOT NULL DEFAULT '',
                phone_normalized TEXT NOT NULL DEFAULT '',
                company TEXT NOT NULL DEFAULT '',
                category TEXT NOT NULL DEFAULT '',
                tags TEXT NOT NULL DEFAULT '',
                summary_note TEXT NOT NULL DEFAULT '',
                is_pinned INTEGER NOT NULL DEFAULT 0,
                avatar_color INTEGER NOT NULL DEFAULT 0,
                avatar_uri TEXT,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                needs_sync INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_contacts_phone ON contacts(phone_normalized)")
        db.execSQL("CREATE INDEX idx_contacts_sync ON contacts(needs_sync)")

        db.execSQL(
            """
            CREATE TABLE folders (
                uuid TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                color_index INTEGER NOT NULL DEFAULT 0,
                sort_order INTEGER NOT NULL DEFAULT 0,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                needs_sync INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE entries (
                uuid TEXT PRIMARY KEY,
                contact_uuid TEXT NOT NULL,
                type TEXT NOT NULL DEFAULT 'note',
                title TEXT NOT NULL DEFAULT '',
                content TEXT NOT NULL,
                rich_json TEXT,
                folder_uuid TEXT,
                tags_csv TEXT NOT NULL DEFAULT '',
                is_pinned INTEGER NOT NULL DEFAULT 0,
                is_locked INTEGER NOT NULL DEFAULT 0,
                bg_color INTEGER NOT NULL DEFAULT 0,
                amount INTEGER,
                due_at INTEGER,
                reminder_at INTEGER,
                priority INTEGER NOT NULL DEFAULT 0,
                repeat_rule TEXT NOT NULL DEFAULT '',
                subtasks_json TEXT,
                is_done INTEGER NOT NULL DEFAULT 0,
                sent_via_sms INTEGER NOT NULL DEFAULT 0,
                sms_status TEXT NOT NULL DEFAULT 'none',
                sms_sent_at INTEGER,
                sms_phone TEXT,
                media_type TEXT,
                media_uuid TEXT,
                media_local_path TEXT,
                media_name TEXT,
                media_duration_ms INTEGER,
                media_uploaded INTEGER NOT NULL DEFAULT 0,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                deleted_at INTEGER,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                needs_sync INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_entries_contact ON entries(contact_uuid, created_at)")
        db.execSQL("CREATE INDEX idx_entries_type ON entries(type, is_deleted)")
        db.execSQL("CREATE INDEX idx_entries_sync ON entries(needs_sync)")
        db.execSQL("CREATE INDEX idx_entries_media ON entries(media_type, is_deleted)")
        db.execSQL("CREATE INDEX idx_entries_folder ON entries(folder_uuid, is_deleted)")

        createMoney(db)
        seedDefaultFolders(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN media_type TEXT") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN media_uuid TEXT") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN media_local_path TEXT") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN media_name TEXT") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN media_duration_ms INTEGER") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN media_uploaded INTEGER NOT NULL DEFAULT 0") }
            runCatching { db.execSQL("CREATE INDEX IF NOT EXISTS idx_entries_media ON entries(media_type, is_deleted)") }
        }
        if (oldVersion < 3) {
            runCatching {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS folders (
                        uuid TEXT PRIMARY KEY,
                        name TEXT NOT NULL,
                        color_index INTEGER NOT NULL DEFAULT 0,
                        sort_order INTEGER NOT NULL DEFAULT 0,
                        is_deleted INTEGER NOT NULL DEFAULT 0,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        needs_sync INTEGER NOT NULL DEFAULT 1
                    )
                    """.trimIndent()
                )
            }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN title TEXT NOT NULL DEFAULT ''") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN folder_uuid TEXT") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN tags_csv TEXT NOT NULL DEFAULT ''") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN is_pinned INTEGER NOT NULL DEFAULT 0") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN is_locked INTEGER NOT NULL DEFAULT 0") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN bg_color INTEGER NOT NULL DEFAULT 0") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN deleted_at INTEGER") }
            runCatching { db.execSQL("CREATE INDEX IF NOT EXISTS idx_entries_folder ON entries(folder_uuid, is_deleted)") }
            seedDefaultFolders(db)
            // انتقال خودکار یادداشت‌های ایمپورت‌شده قبلی به پوشه‌های اختصاصی
            runCatching { db.execSQL("UPDATE entries SET folder_uuid = 'folder-google-keep' WHERE contact_uuid = 'google-keep-import' AND folder_uuid IS NULL") }
            runCatching { db.execSQL("UPDATE entries SET folder_uuid = 'folder-apple-notes' WHERE contact_uuid = 'apple-notes-import' AND folder_uuid IS NULL") }
        }
        if (oldVersion < 4) {
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN rich_json TEXT") }
        }
        if (oldVersion < 5) {
            runCatching { db.execSQL("ALTER TABLE contacts ADD COLUMN avatar_uri TEXT") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN priority INTEGER NOT NULL DEFAULT 0") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN repeat_rule TEXT NOT NULL DEFAULT ''") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN subtasks_json TEXT") }
        }
        if (oldVersion < 6) {
            runCatching { db.execSQL("ALTER TABLE contacts ADD COLUMN category TEXT NOT NULL DEFAULT ''") }
            runCatching { db.execSQL("ALTER TABLE entries ADD COLUMN reminder_at INTEGER") }
        }
        if (oldVersion < 7) createMoney(db)
    }

    private fun createMoney(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS money (
                uuid TEXT PRIMARY KEY,
                amount INTEGER NOT NULL,
                is_in INTEGER NOT NULL,
                transfer INTEGER NOT NULL DEFAULT 0,
                kind TEXT NOT NULL DEFAULT '',
                note TEXT NOT NULL DEFAULT '',
                account TEXT NOT NULL DEFAULT '',
                at INTEGER NOT NULL,
                from_sms INTEGER NOT NULL DEFAULT 0,
                ref TEXT,
                is_deleted INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_money_at ON money(is_deleted, at)")
    }

    // ---------- Money ----------
    fun getMoney(uuid: String? = null): List<MoneyTx> {
        val list = mutableListOf<MoneyTx>()
        val where = if (uuid == null) "" else " AND uuid = ?"
        readableDatabase.rawQuery(
            "SELECT uuid, amount, is_in, transfer, kind, note, account, at, from_sms, ref FROM money WHERE is_deleted = 0$where ORDER BY at DESC",
            uuid?.let { arrayOf(it) }
        ).use { c ->
            while (c.moveToNext()) list.add(
                MoneyTx(
                    c.getString(0), c.getLong(1), c.getInt(2) == 1, c.getInt(3) == 1, c.getString(4), c.getString(5),
                    c.getString(6), c.getLong(7), c.getInt(8) == 1, c.getString(9)
                )
            )
        }
        return list
    }

    fun saveMoney(t: MoneyTx) {
        val cv = ContentValues().apply {
            put("uuid", t.uuid); put("amount", t.amount); put("is_in", if (t.isIn) 1 else 0); put("transfer", if (t.transfer) 1 else 0)
            put("kind", t.kind); put("note", t.note); put("account", t.accountId); put("at", t.at)
            put("from_sms", if (t.fromSms) 1 else 0); put("ref", t.ref); put("is_deleted", 0)
        }
        writableDatabase.insertWithOnConflict("money", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteMoney(uuid: String) {
        writableDatabase.execSQL("UPDATE money SET is_deleted = 1 WHERE uuid = ?", arrayOf(uuid))
    }

    /** پیامک حذف‌شده هم اگر دوباره برسد ثبت نمی‌شود. */
    fun hasMoneyRef(ref: String): Boolean =
        readableDatabase.rawQuery("SELECT 1 FROM money WHERE ref = ? LIMIT 1", arrayOf(ref)).use { it.moveToFirst() }

    fun renameMoneyKind(isIn: Boolean, old: String, new: String) {
        writableDatabase.execSQL("UPDATE money SET kind = ? WHERE kind = ? AND is_in = ?", arrayOf(new, old, if (isIn) 1 else 0))
    }

    private fun seedDefaultFolders(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        val defaults = listOf(
            FolderEntity("folder-personal", "شخصی", 0, 1, false, now, 0L, false),
            FolderEntity("folder-work", "کاری و فروش", 1, 2, false, now, 0L, false),
            FolderEntity("folder-ideas", "ایده‌ها", 3, 3, false, now, 0L, false),
            FolderEntity("folder-apple-notes", "یادداشت‌های اپل", 4, 4, false, now, 0L, false),
            FolderEntity("folder-google-keep", "گوگل کیپ", 2, 5, false, now, 0L, false)
        )
        for (f in defaults) {
            val cv = ContentValues().apply {
                put("uuid", f.uuid)
                put("name", f.name)
                put("color_index", f.colorIndex)
                put("sort_order", f.sortOrder)
                put("is_deleted", 0)
                put("created_at", f.createdAt)
                put("updated_at", f.updatedAt)
                put("needs_sync", 0)
            }
            db.insertWithOnConflict("folders", null, cv, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    // ---------- Folders ----------
    fun getFolders(): List<FolderEntity> {
        val list = mutableListOf<FolderEntity>()
        readableDatabase.rawQuery(
            "SELECT * FROM folders WHERE is_deleted = 0 ORDER BY sort_order ASC, name ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    FolderEntity(
                        uuid = c.getString(c.getColumnIndexOrThrow("uuid")),
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        colorIndex = c.getInt(c.getColumnIndexOrThrow("color_index")),
                        sortOrder = c.getInt(c.getColumnIndexOrThrow("sort_order")),
                        isDeleted = c.getInt(c.getColumnIndexOrThrow("is_deleted")) == 1,
                        createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
                        updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
                        needsSync = c.getInt(c.getColumnIndexOrThrow("needs_sync")) == 1
                    )
                )
            }
        }
        return list
    }

    fun upsertFolder(folder: FolderEntity) {
        val cv = ContentValues().apply {
            put("uuid", folder.uuid)
            put("name", folder.name.trim().ifEmpty { "پوشه جدید" })
            put("color_index", folder.colorIndex)
            put("sort_order", folder.sortOrder)
            put("is_deleted", if (folder.isDeleted) 1 else 0)
            put("created_at", folder.createdAt)
            put("updated_at", folder.updatedAt)
            put("needs_sync", if (folder.needsSync) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("folders", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getFolderByUuid(uuid: String): FolderEntity? {
        readableDatabase.rawQuery("SELECT * FROM folders WHERE uuid = ? LIMIT 1", arrayOf(uuid)).use { c ->
            return if (c.moveToFirst()) {
                FolderEntity(
                    uuid = c.getString(c.getColumnIndexOrThrow("uuid")),
                    name = c.getString(c.getColumnIndexOrThrow("name")),
                    colorIndex = c.getInt(c.getColumnIndexOrThrow("color_index")),
                    sortOrder = c.getInt(c.getColumnIndexOrThrow("sort_order")),
                    isDeleted = c.getInt(c.getColumnIndexOrThrow("is_deleted")) == 1,
                    createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
                    updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
                    needsSync = c.getInt(c.getColumnIndexOrThrow("needs_sync")) == 1
                )
            } else null
        }
    }

    fun getDirtyFolders(): List<FolderEntity> {
        val list = mutableListOf<FolderEntity>()
        readableDatabase.rawQuery("SELECT * FROM folders WHERE needs_sync = 1", null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    FolderEntity(
                        uuid = c.getString(c.getColumnIndexOrThrow("uuid")),
                        name = c.getString(c.getColumnIndexOrThrow("name")),
                        colorIndex = c.getInt(c.getColumnIndexOrThrow("color_index")),
                        sortOrder = c.getInt(c.getColumnIndexOrThrow("sort_order")),
                        isDeleted = c.getInt(c.getColumnIndexOrThrow("is_deleted")) == 1,
                        createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
                        updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
                        needsSync = true
                    )
                )
            }
        }
        return list
    }

    fun upsertFolderFromServer(remote: FolderEntity) {
        val local = getFolderByUuid(remote.uuid)
        if (local != null && local.needsSync && local.updatedAt > remote.updatedAt) return
        upsertFolder(remote.copy(needsSync = false))
    }

    fun clearDirtyFolderFlags(sent: List<FolderEntity>) {
        clearDirty("folders", sent.map { it.uuid to it.updatedAt })
    }

    /** ردیفی که هنگام همگام‌سازی دوباره ویرایش شده باشد، در صف ارسال می‌ماند. */
    private fun clearDirty(table: String, rows: List<Pair<String, Long>>) {
        if (rows.isEmpty()) return
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cv = ContentValues().apply { put("needs_sync", 0) }
            for ((uuid, updatedAt) in rows) {
                db.update(table, cv, "uuid = ? AND updated_at = ?", arrayOf(uuid, updatedAt.toString()))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun markAllForFullSync() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cv = ContentValues().apply { put("needs_sync", 1) }
            db.update("folders", cv, null, null)
            db.update("contacts", cv, null, null)
            db.update("entries", cv, null, null)
            val mCv = ContentValues().apply { put("media_uploaded", 0) }
            db.update("entries", mCv, "media_uuid IS NOT NULL", null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun deleteFolder(uuid: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val now = System.currentTimeMillis()
            val cv = ContentValues().apply {
                putNull("folder_uuid")
                put("updated_at", now)
                put("needs_sync", 1)
            }
            db.update("entries", cv, "folder_uuid = ?", arrayOf(uuid))
            val del = ContentValues().apply {
                put("is_deleted", 1)
                put("updated_at", now)
                put("needs_sync", 1)
            }
            db.update("folders", del, "uuid = ?", arrayOf(uuid))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    // ---------- Contacts ----------
    fun upsertContact(contact: ContactEntity, markNeedsSync: Boolean = true) {
        val norm = if (contact.phoneNormalized.isNotEmpty()) {
            contact.phoneNormalized
        } else {
            PhoneUtils.normalizePhone(contact.phone)
        }
        val cv = ContentValues().apply {
            put("uuid", contact.uuid)
            put("name", contact.name.trim().ifEmpty { "بدون نام" })
            put("phone", contact.phone.trim())
            put("phone_normalized", norm)
            put("company", contact.company.trim())
            put("category", contact.category.trim())
            put("tags", contact.tags.trim())
            put("summary_note", contact.summaryNote)
            put("is_pinned", if (contact.isPinned) 1 else 0)
            put("avatar_color", contact.avatarColor)
            if (!contact.avatarUri.isNullOrBlank()) put("avatar_uri", contact.avatarUri) else putNull("avatar_uri")
            put("is_deleted", if (contact.isDeleted) 1 else 0)
            put("created_at", contact.createdAt)
            put("updated_at", contact.updatedAt)
            put("needs_sync", if (markNeedsSync) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("contacts", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun upsertContactFromServer(remote: ContactEntity, remoteHasCategory: Boolean) {
        val merged = SyncMerge.contact(getContactByUuid(remote.uuid), remote, remoteHasCategory) ?: return
        upsertContact(merged, markNeedsSync = false)
    }

    fun getContactByUuid(uuid: String): ContactEntity? {
        readableDatabase.rawQuery("SELECT * FROM contacts WHERE uuid = ? LIMIT 1", arrayOf(uuid)).use { c ->
            return if (c.moveToFirst()) readContact(c) else null
        }
    }

    fun getContactByNormalizedPhone(phoneNorm: String): ContactEntity? {
        if (phoneNorm.isEmpty()) return null
        readableDatabase.rawQuery(
            "SELECT * FROM contacts WHERE phone_normalized = ? AND is_deleted = 0 LIMIT 1",
            arrayOf(phoneNorm)
        ).use { c ->
            return if (c.moveToFirst()) readContact(c) else null
        }
    }

    fun getAllContacts(includeDeleted: Boolean = false): List<ContactEntity> {
        val sql = if (includeDeleted) {
            "SELECT * FROM contacts ORDER BY is_pinned DESC, updated_at DESC"
        } else {
            "SELECT * FROM contacts WHERE is_deleted = 0 ORDER BY is_pinned DESC, updated_at DESC"
        }
        val list = mutableListOf<ContactEntity>()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) list.add(readContact(c))
        }
        return list
    }

    fun getContactSummaries(): List<ContactSummary> {
        val contacts = getAllContacts(includeDeleted = false)
        if (contacts.isEmpty()) return emptyList()

        val db = readableDatabase
        val lastEntriesMap = mutableMapOf<String, EntryEntity>()
        val openActionsMap = mutableMapOf<String, Int>()
        val dealsMap = mutableMapOf<String, Int>()
        val smsMap = mutableMapOf<String, Int>()
        val mediaMap = mutableMapOf<String, Int>()
        val totalMap = mutableMapOf<String, Int>()

        db.rawQuery(
            """
            SELECT contact_uuid,
                   COUNT(*) AS total_cnt,
                   SUM(CASE WHEN type = 'action' AND is_done = 0 THEN 1 ELSE 0 END) AS open_cnt,
                   SUM(CASE WHEN type = 'deal' THEN 1 ELSE 0 END) AS deal_cnt,
                   SUM(CASE WHEN sent_via_sms = 1 AND sms_status IN ('sent','opened') THEN 1 ELSE 0 END) AS sms_cnt,
                   SUM(CASE WHEN media_type IN ('image','audio') THEN 1 ELSE 0 END) AS media_cnt
            FROM entries
            WHERE is_deleted = 0
            GROUP BY contact_uuid
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                val cu = c.getString(0) ?: continue
                totalMap[cu] = c.getInt(1)
                openActionsMap[cu] = c.getInt(2)
                dealsMap[cu] = c.getInt(3)
                smsMap[cu] = c.getInt(4)
                mediaMap[cu] = c.getInt(5)
            }
        }

        db.rawQuery(
            """
            SELECT e.*
            FROM entries e
            INNER JOIN (
                SELECT contact_uuid, MAX(created_at) AS max_ts
                FROM entries
                WHERE is_deleted = 0
                GROUP BY contact_uuid
            ) latest ON e.contact_uuid = latest.contact_uuid AND e.created_at = latest.max_ts
            WHERE e.is_deleted = 0
            """.trimIndent(),
            null
        ).use { c ->
            while (c.moveToNext()) {
                val entry = readEntry(c)
                if (!lastEntriesMap.containsKey(entry.contactUuid)) {
                    lastEntriesMap[entry.contactUuid] = entry
                }
            }
        }

        return contacts.map { contact ->
            val cu = contact.uuid
            ContactSummary(
                contact = contact,
                lastEntry = lastEntriesMap[cu],
                openActionsCount = openActionsMap[cu] ?: 0,
                dealsCount = dealsMap[cu] ?: 0,
                smsCount = smsMap[cu] ?: 0,
                mediaCount = mediaMap[cu] ?: 0,
                totalEntriesCount = totalMap[cu] ?: 0
            )
        }.sortedWith(
            compareByDescending<ContactSummary> { it.contact.isPinned }
                .thenByDescending { maxOf(it.lastEntry?.createdAt ?: 0L, it.contact.updatedAt) }
        )
    }

    // ---------- Entries / Notes ----------
    fun upsertEntry(entry: EntryEntity, markNeedsSync: Boolean = true) {
        val cv = ContentValues().apply {
            put("uuid", entry.uuid)
            put("contact_uuid", entry.contactUuid)
            put("type", entry.type.key)
            put("title", entry.title)
            put("content", entry.content)
            if (entry.richJson != null) put("rich_json", entry.richJson) else putNull("rich_json")
            if (entry.folderUuid != null) put("folder_uuid", entry.folderUuid) else putNull("folder_uuid")
            put("tags_csv", entry.tagsCsv)
            put("is_pinned", if (entry.isPinned) 1 else 0)
            put("is_locked", if (entry.isLocked) 1 else 0)
            put("bg_color", entry.bgColor)
            if (entry.amount != null) put("amount", entry.amount) else putNull("amount")
            if (entry.dueAt != null) put("due_at", entry.dueAt) else putNull("due_at")
            if (entry.reminderAt != null) put("reminder_at", entry.reminderAt) else putNull("reminder_at")
            put("priority", entry.priority)
            put("repeat_rule", entry.repeatRule)
            if (!entry.subtasksJson.isNullOrBlank()) put("subtasks_json", entry.subtasksJson) else putNull("subtasks_json")
            put("is_done", if (entry.isDone) 1 else 0)
            put("sent_via_sms", if (entry.sentViaSms) 1 else 0)
            put("sms_status", entry.smsStatus.key)
            if (entry.smsSentAt != null) put("sms_sent_at", entry.smsSentAt) else putNull("sms_sent_at")
            if (entry.smsPhone != null) put("sms_phone", entry.smsPhone) else putNull("sms_phone")
            if (entry.mediaType != null) put("media_type", entry.mediaType) else putNull("media_type")
            if (entry.mediaUuid != null) put("media_uuid", entry.mediaUuid) else putNull("media_uuid")
            if (entry.mediaLocalPath != null) put("media_local_path", entry.mediaLocalPath) else putNull("media_local_path")
            if (entry.mediaName != null) put("media_name", entry.mediaName) else putNull("media_name")
            if (entry.mediaDurationMs != null) put("media_duration_ms", entry.mediaDurationMs) else putNull("media_duration_ms")
            put("media_uploaded", if (entry.mediaUploaded) 1 else 0)
            put("is_deleted", if (entry.isDeleted) 1 else 0)
            if (entry.deletedAt != null) put("deleted_at", entry.deletedAt) else putNull("deleted_at")
            put("created_at", entry.createdAt)
            put("updated_at", entry.updatedAt)
            put("needs_sync", if (markNeedsSync) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("entries", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun upsertEntryFromServer(remote: EntryEntity, remoteHasActionFields: Boolean) {
        val merged = SyncMerge.entry(getEntryByUuid(remote.uuid), remote, remoteHasActionFields) ?: return
        upsertEntry(merged, markNeedsSync = false)
    }

    fun getEntryByUuid(uuid: String): EntryEntity? {
        readableDatabase.rawQuery("SELECT * FROM entries WHERE uuid = ? LIMIT 1", arrayOf(uuid)).use { c ->
            return if (c.moveToFirst()) readEntry(c) else null
        }
    }

    fun getEntriesForContact(contactUuid: String): List<EntryEntity> {
        val list = mutableListOf<EntryEntity>()
        readableDatabase.rawQuery(
            "SELECT * FROM entries WHERE contact_uuid = ? AND is_deleted = 0 ORDER BY created_at ASC",
            arrayOf(contactUuid)
        ).use { c ->
            while (c.moveToNext()) list.add(readEntry(c))
        }
        return list
    }

    fun getAllNotesWithMeta(includeDeleted: Boolean = false): List<NoteWithMeta> {
        val where = if (includeDeleted) "e.is_deleted = 1" else "e.is_deleted = 0"
        val sql = """
            SELECT e.*,
                   COALESCE(c.name, '') AS c_name,
                   COALESCE(f.name, '') AS f_name
            FROM entries e
            LEFT JOIN contacts c ON c.uuid = e.contact_uuid
            LEFT JOIN folders f ON f.uuid = e.folder_uuid
            WHERE $where
            ORDER BY e.is_pinned DESC, e.updated_at DESC
        """.trimIndent()
        val list = mutableListOf<NoteWithMeta>()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    NoteWithMeta(
                        entry = readEntry(c),
                        contactName = c.getString(c.getColumnIndexOrThrow("c_name")) ?: "",
                        folderName = c.getString(c.getColumnIndexOrThrow("f_name")) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun getAllEntries(includeDeleted: Boolean = false): List<EntryEntity> {
        val sql = if (includeDeleted) {
            "SELECT * FROM entries ORDER BY created_at ASC"
        } else {
            "SELECT * FROM entries WHERE is_deleted = 0 ORDER BY created_at ASC"
        }
        val list = mutableListOf<EntryEntity>()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) list.add(readEntry(c))
        }
        return list
    }

    fun getDirtyContacts(): List<ContactEntity> {
        val list = mutableListOf<ContactEntity>()
        readableDatabase.rawQuery("SELECT * FROM contacts WHERE needs_sync = 1", null).use { c ->
            while (c.moveToNext()) list.add(readContact(c))
        }
        return list
    }

    fun getDirtyEntries(): List<EntryEntity> {
        val list = mutableListOf<EntryEntity>()
        readableDatabase.rawQuery("SELECT * FROM entries WHERE needs_sync = 1", null).use { c ->
            while (c.moveToNext()) list.add(readEntry(c))
        }
        return list
    }

    fun getPendingMediaUploads(): List<EntryEntity> {
        val list = mutableListOf<EntryEntity>()
        readableDatabase.rawQuery(
            "SELECT * FROM entries WHERE is_deleted = 0 AND media_uuid IS NOT NULL AND media_local_path IS NOT NULL AND media_uploaded = 0",
            null
        ).use { c ->
            while (c.moveToNext()) list.add(readEntry(c))
        }
        return list
    }

    fun markMediaUploaded(entryUuid: String) {
        val cv = ContentValues().apply { put("media_uploaded", 1) }
        writableDatabase.update("entries", cv, "uuid = ?", arrayOf(entryUuid))
    }

    fun updateMediaLocalPath(entryUuid: String, localPath: String) {
        val cv = ContentValues().apply { put("media_local_path", localPath) }
        writableDatabase.update("entries", cv, "uuid = ?", arrayOf(entryUuid))
    }

    fun clearDirtyFlags(sentContacts: List<ContactEntity>, sentEntries: List<EntryEntity>) {
        clearDirty("contacts", sentContacts.map { it.uuid to it.updatedAt })
        clearDirty("entries", sentEntries.map { it.uuid to it.updatedAt })
    }

    fun softDeleteContact(uuid: String, now: Long) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cVals = ContentValues().apply {
                put("is_deleted", 1)
                put("updated_at", now)
                put("needs_sync", 1)
            }
            val eVals = ContentValues().apply {
                put("is_deleted", 1)
                put("deleted_at", now)
                put("updated_at", now)
                put("needs_sync", 1)
            }
            db.update("contacts", cVals, "uuid = ?", arrayOf(uuid))
            db.update("entries", eVals, "contact_uuid = ? AND is_deleted = 0", arrayOf(uuid))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun softDeleteEntry(uuid: String, now: Long) {
        val cv = ContentValues().apply {
            put("is_deleted", 1)
            put("deleted_at", now)
            put("updated_at", now)
            put("needs_sync", 1)
        }
        writableDatabase.update("entries", cv, "uuid = ?", arrayOf(uuid))
    }

    /** واگرد حذف مخاطب: خودش و همان یادداشت‌هایی که همراهش حذف شدند. */
    fun restoreContact(uuid: String, deletedAt: Long, now: Long) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            reviveContact(uuid, now)
            val cv = ContentValues().apply {
                put("is_deleted", 0)
                putNull("deleted_at")
                put("updated_at", now)
                put("needs_sync", 1)
            }
            db.update("entries", cv, "contact_uuid = ? AND deleted_at = ?", arrayOf(uuid, deletedAt.toString()))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun reviveContact(uuid: String, now: Long) {
        val cv = ContentValues().apply {
            put("is_deleted", 0)
            put("updated_at", now)
            put("needs_sync", 1)
        }
        writableDatabase.update("contacts", cv, "uuid = ? AND is_deleted = 1", arrayOf(uuid))
    }

    fun restoreEntry(uuid: String, now: Long) {
        getEntryByUuid(uuid)?.let { reviveContact(it.contactUuid, now) }
        val cv = ContentValues().apply {
            put("is_deleted", 0)
            putNull("deleted_at")
            put("updated_at", now)
            put("needs_sync", 1)
        }
        writableDatabase.update("entries", cv, "uuid = ?", arrayOf(uuid))
    }

    fun permanentlyDeleteEntry(uuid: String) {
        writableDatabase.delete("entries", "uuid = ?", arrayOf(uuid))
    }

    fun emptyTrash() {
        writableDatabase.delete("entries", "is_deleted = 1", null)
    }

    fun touchContactUpdated(contactUuid: String, now: Long) {
        val cv = ContentValues().apply {
            put("updated_at", now)
            put("needs_sync", 1)
        }
        writableDatabase.update("contacts", cv, "uuid = ?", arrayOf(contactUuid))
    }

    fun getOverviewItems(tab: String): List<OverviewEntryItem> {
        val (whereClause, orderClause) = when (tab) {
            "actions" -> "e.type = 'action'" to "e.is_done ASC, COALESCE(e.due_at, e.created_at) ASC"
            "deals" -> "e.type = 'deal'" to "e.created_at DESC"
            "sms" -> "e.sent_via_sms = 1 AND e.sms_status IN ('sent','opened')" to "COALESCE(e.sms_sent_at, e.created_at) DESC"
            "media" -> "e.media_type IN ('image','audio')" to "e.created_at DESC"
            "follow" -> "(e.type IN ('action','okr','deal') OR e.due_at IS NOT NULL OR e.reminder_at IS NOT NULL)" to "e.is_done ASC, e.updated_at DESC"
            else -> "1=1" to "e.created_at DESC"
        }
        val sql = """
            SELECT e.*, COALESCE(c.name, '') AS c_name, COALESCE(c.phone, '') AS c_phone
            FROM entries e
            LEFT JOIN contacts c ON c.uuid = e.contact_uuid
            WHERE e.is_deleted = 0 AND $whereClause
            ORDER BY $orderClause
            LIMIT ${if (tab == "follow") 2000 else 250}
        """.trimIndent()
        val list = mutableListOf<OverviewEntryItem>()
        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                val entry = readEntry(c)
                val cName = c.getString(c.getColumnIndexOrThrow("c_name")) ?: ""
                val cPhone = c.getString(c.getColumnIndexOrThrow("c_phone")) ?: ""
                list.add(OverviewEntryItem(entry, cName, cPhone))
            }
        }
        return list
    }

    fun getStats(): OverviewStats {
        val contacts = queryInt("SELECT COUNT(*) FROM contacts WHERE is_deleted = 0")
        val openActions = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0 AND type = 'action' AND is_done = 0")
        val dealsCount = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0 AND type = 'deal'")
        val deals = mutableListOf<EntryEntity>()
        readableDatabase.rawQuery("SELECT content, amount FROM entries WHERE is_deleted = 0 AND is_done = 0 AND type = 'deal' AND amount IS NOT NULL", null).use { c ->
            while (c.moveToNext()) {
                deals.add(EntryEntity(contactUuid = "", type = EntryType.DEAL, content = c.getString(0).orEmpty(), amount = c.getLong(1)))
            }
        }
        val balance = BalanceCalculator.compute(deals)
        val smsCount = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0 AND sent_via_sms = 1 AND sms_status IN ('sent','opened')")
        val mediaCount = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0 AND media_type IN ('image','audio')")
        val lockedCount = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0 AND is_locked = 1")
        val trashCount = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 1")
        val totalEntries = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0")
        return OverviewStats(
            contactsCount = contacts,
            openActionsCount = openActions,
            dealsCount = dealsCount,
            dealsPaid = balance.paidTotal,
            dealsReceived = balance.receivedTotal,
            smsCount = smsCount,
            mediaCount = mediaCount,
            lockedCount = lockedCount,
            trashCount = trashCount,
            totalEntriesCount = totalEntries
        )
    }

    private fun queryInt(sql: String, args: Array<String>? = null): Int {
        readableDatabase.rawQuery(sql, args).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    private fun queryLong(sql: String, args: Array<String>? = null): Long {
        readableDatabase.rawQuery(sql, args).use { c ->
            return if (c.moveToFirst()) c.getLong(0) else 0L
        }
    }

    private fun readContact(c: Cursor): ContactEntity {
        val avatarUriIdx = c.getColumnIndex("avatar_uri")
        val avatarUri = if (avatarUriIdx < 0 || c.isNull(avatarUriIdx)) null else c.getString(avatarUriIdx)
        val catIdx = c.getColumnIndex("category")
        val category = if (catIdx < 0 || c.isNull(catIdx)) "" else c.getString(catIdx)
        return ContactEntity(
            uuid = c.getString(c.getColumnIndexOrThrow("uuid")),
            name = c.getString(c.getColumnIndexOrThrow("name")),
            phone = c.getString(c.getColumnIndexOrThrow("phone")) ?: "",
            phoneNormalized = c.getString(c.getColumnIndexOrThrow("phone_normalized")) ?: "",
            company = c.getString(c.getColumnIndexOrThrow("company")) ?: "",
            category = category,
            tags = c.getString(c.getColumnIndexOrThrow("tags")) ?: "",
            summaryNote = c.getString(c.getColumnIndexOrThrow("summary_note")) ?: "",
            isPinned = c.getInt(c.getColumnIndexOrThrow("is_pinned")) == 1,
            avatarColor = c.getInt(c.getColumnIndexOrThrow("avatar_color")),
            avatarUri = avatarUri,
            isDeleted = c.getInt(c.getColumnIndexOrThrow("is_deleted")) == 1,
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
            updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
            needsSync = c.getInt(c.getColumnIndexOrThrow("needs_sync")) == 1
        )
    }

    private fun readEntry(c: Cursor): EntryEntity {
        fun optStr(col: String): String? {
            val idx = c.getColumnIndex(col)
            return if (idx < 0 || c.isNull(idx)) null else c.getString(idx)
        }
        fun optLong(col: String): Long? {
            val idx = c.getColumnIndex(col)
            return if (idx < 0 || c.isNull(idx)) null else c.getLong(idx)
        }
        fun optInt(col: String): Int? {
            val idx = c.getColumnIndex(col)
            return if (idx < 0 || c.isNull(idx)) null else c.getInt(idx)
        }
        fun reqInt(col: String): Int {
            val idx = c.getColumnIndex(col)
            return if (idx < 0 || c.isNull(idx)) 0 else c.getInt(idx)
        }
        return EntryEntity(
            uuid = c.getString(c.getColumnIndexOrThrow("uuid")),
            contactUuid = c.getString(c.getColumnIndexOrThrow("contact_uuid")),
            type = EntryType.fromKey(c.getString(c.getColumnIndexOrThrow("type"))),
            title = optStr("title") ?: "",
            content = c.getString(c.getColumnIndexOrThrow("content")) ?: "",
            richJson = optStr("rich_json"),
            folderUuid = optStr("folder_uuid"),
            tagsCsv = optStr("tags_csv") ?: "",
            isPinned = reqInt("is_pinned") == 1,
            isLocked = reqInt("is_locked") == 1,
            bgColor = reqInt("bg_color"),
            amount = optLong("amount"),
            dueAt = optLong("due_at"),
            reminderAt = optLong("reminder_at"),
            priority = reqInt("priority"),
            repeatRule = optStr("repeat_rule") ?: "",
            subtasksJson = optStr("subtasks_json"),
            isDone = reqInt("is_done") == 1,
            sentViaSms = reqInt("sent_via_sms") == 1,
            smsStatus = SmsStatus.fromKey(optStr("sms_status")),
            smsSentAt = optLong("sms_sent_at"),
            smsPhone = optStr("sms_phone"),
            mediaType = optStr("media_type"),
            mediaUuid = optStr("media_uuid"),
            mediaLocalPath = optStr("media_local_path"),
            mediaName = optStr("media_name"),
            mediaDurationMs = optInt("media_duration_ms"),
            mediaUploaded = reqInt("media_uploaded") == 1,
            isDeleted = reqInt("is_deleted") == 1,
            deletedAt = optLong("deleted_at"),
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
            updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
            needsSync = reqInt("needs_sync") == 1
        )
    }
}
