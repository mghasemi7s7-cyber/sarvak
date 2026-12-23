package ir.sarvak.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.util.PhoneUtils

class SarvakDatabase(context: Context) :
    SQLiteOpenHelper(context, "sarvak.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE contacts (
                uuid TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                phone TEXT NOT NULL DEFAULT '',
                phone_normalized TEXT NOT NULL DEFAULT '',
                company TEXT NOT NULL DEFAULT '',
                tags TEXT NOT NULL DEFAULT '',
                summary_note TEXT NOT NULL DEFAULT '',
                is_pinned INTEGER NOT NULL DEFAULT 0,
                avatar_color INTEGER NOT NULL DEFAULT 0,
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
            CREATE TABLE entries (
                uuid TEXT PRIMARY KEY,
                contact_uuid TEXT NOT NULL,
                type TEXT NOT NULL DEFAULT 'note',
                content TEXT NOT NULL,
                amount INTEGER,
                due_at INTEGER,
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
    }

    fun upsertContact(contact: ContactEntity, markNeedsSync: Boolean = true) {
        val norm = if (contact.phoneNormalized.isNotEmpty()) {
            contact.phoneNormalized
        } else {
            PhoneUtils.normalizePhone(contact.phone)
        }
        val cv = ContentValues().apply {
            put("uuid", contact.uuid)
            put("name", contact.name.trim().ifEmpty { "مخاطب بدون نام" })
            put("phone", contact.phone.trim())
            put("phone_normalized", norm)
            put("company", contact.company.trim())
            put("tags", contact.tags.trim())
            put("summary_note", contact.summaryNote)
            put("is_pinned", if (contact.isPinned) 1 else 0)
            put("avatar_color", contact.avatarColor)
            put("is_deleted", if (contact.isDeleted) 1 else 0)
            put("created_at", contact.createdAt)
            put("updated_at", contact.updatedAt)
            put("needs_sync", if (markNeedsSync) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("contacts", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun upsertContactFromServer(remote: ContactEntity) {
        val local = getContactByUuid(remote.uuid)
        if (local != null && local.needsSync && local.updatedAt > remote.updatedAt) {
            return
        }
        upsertContact(remote.copy(needsSync = false), markNeedsSync = false)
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

        // یک کوئری تجمیعی سریع به جای ۵ کوئری برای هر مخاطب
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

        // یک کوئری برای آخرین یادداشت هر مخاطب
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

    fun upsertEntry(entry: EntryEntity, markNeedsSync: Boolean = true) {
        val cv = ContentValues().apply {
            put("uuid", entry.uuid)
            put("contact_uuid", entry.contactUuid)
            put("type", entry.type.key)
            put("content", entry.content)
            if (entry.amount != null) put("amount", entry.amount) else putNull("amount")
            if (entry.dueAt != null) put("due_at", entry.dueAt) else putNull("due_at")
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
            put("created_at", entry.createdAt)
            put("updated_at", entry.updatedAt)
            put("needs_sync", if (markNeedsSync) 1 else 0)
        }
        writableDatabase.insertWithOnConflict("entries", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun upsertEntryFromServer(remote: EntryEntity) {
        val local = getEntryByUuid(remote.uuid)
        if (local != null && local.needsSync && local.updatedAt > remote.updatedAt) {
            return
        }
        val merged = remote.copy(
            mediaLocalPath = remote.mediaLocalPath ?: local?.mediaLocalPath,
            mediaUploaded = if (remote.mediaUuid != null) true else (local?.mediaUploaded ?: false),
            needsSync = false
        )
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

    fun clearDirtyFlags(contactUuids: List<String>, entryUuids: List<String>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cv = ContentValues().apply { put("needs_sync", 0) }
            for (u in contactUuids) {
                db.update("contacts", cv, "uuid = ?", arrayOf(u))
            }
            for (u in entryUuids) {
                db.update("entries", cv, "uuid = ?", arrayOf(u))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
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
            db.update("contacts", cVals, "uuid = ?", arrayOf(uuid))
            db.update("entries", cVals, "contact_uuid = ? AND is_deleted = 0", arrayOf(uuid))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun softDeleteEntry(uuid: String, now: Long) {
        val cv = ContentValues().apply {
            put("is_deleted", 1)
            put("updated_at", now)
            put("needs_sync", 1)
        }
        writableDatabase.update("entries", cv, "uuid = ?", arrayOf(uuid))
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
            else -> "1=1" to "e.created_at DESC"
        }
        val sql = """
            SELECT e.*, c.name AS c_name, c.phone AS c_phone
            FROM entries e
            JOIN contacts c ON c.uuid = e.contact_uuid
            WHERE e.is_deleted = 0 AND c.is_deleted = 0 AND $whereClause
            ORDER BY $orderClause
            LIMIT 250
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
        val dealsTotal = queryLong("SELECT COALESCE(SUM(amount), 0) FROM entries WHERE is_deleted = 0 AND type = 'deal'")
        val smsCount = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0 AND sent_via_sms = 1 AND sms_status IN ('sent','opened')")
        val mediaCount = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0 AND media_type IN ('image','audio')")
        val totalEntries = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0")
        return OverviewStats(
            contactsCount = contacts,
            openActionsCount = openActions,
            dealsCount = dealsCount,
            dealsTotalAmount = dealsTotal,
            smsCount = smsCount,
            mediaCount = mediaCount,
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
        return ContactEntity(
            uuid = c.getString(c.getColumnIndexOrThrow("uuid")),
            name = c.getString(c.getColumnIndexOrThrow("name")),
            phone = c.getString(c.getColumnIndexOrThrow("phone")) ?: "",
            phoneNormalized = c.getString(c.getColumnIndexOrThrow("phone_normalized")) ?: "",
            company = c.getString(c.getColumnIndexOrThrow("company")) ?: "",
            tags = c.getString(c.getColumnIndexOrThrow("tags")) ?: "",
            summaryNote = c.getString(c.getColumnIndexOrThrow("summary_note")) ?: "",
            isPinned = c.getInt(c.getColumnIndexOrThrow("is_pinned")) == 1,
            avatarColor = c.getInt(c.getColumnIndexOrThrow("avatar_color")),
            isDeleted = c.getInt(c.getColumnIndexOrThrow("is_deleted")) == 1,
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
            updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
            needsSync = c.getInt(c.getColumnIndexOrThrow("needs_sync")) == 1
        )
    }

    private fun readEntry(c: Cursor): EntryEntity {
        val amountIdx = c.getColumnIndexOrThrow("amount")
        val dueIdx = c.getColumnIndexOrThrow("due_at")
        val smsAtIdx = c.getColumnIndexOrThrow("sms_sent_at")
        val smsPhoneIdx = c.getColumnIndexOrThrow("sms_phone")
        val mTypeIdx = c.getColumnIndexOrThrow("media_type")
        val mUuidIdx = c.getColumnIndexOrThrow("media_uuid")
        val mLocalIdx = c.getColumnIndexOrThrow("media_local_path")
        val mNameIdx = c.getColumnIndexOrThrow("media_name")
        val mDurIdx = c.getColumnIndexOrThrow("media_duration_ms")
        val mUpIdx = c.getColumnIndexOrThrow("media_uploaded")
        return EntryEntity(
            uuid = c.getString(c.getColumnIndexOrThrow("uuid")),
            contactUuid = c.getString(c.getColumnIndexOrThrow("contact_uuid")),
            type = EntryType.fromKey(c.getString(c.getColumnIndexOrThrow("type"))),
            content = c.getString(c.getColumnIndexOrThrow("content")) ?: "",
            amount = if (c.isNull(amountIdx)) null else c.getLong(amountIdx),
            dueAt = if (c.isNull(dueIdx)) null else c.getLong(dueIdx),
            isDone = c.getInt(c.getColumnIndexOrThrow("is_done")) == 1,
            sentViaSms = c.getInt(c.getColumnIndexOrThrow("sent_via_sms")) == 1,
            smsStatus = SmsStatus.fromKey(c.getString(c.getColumnIndexOrThrow("sms_status"))),
            smsSentAt = if (c.isNull(smsAtIdx)) null else c.getLong(smsAtIdx),
            smsPhone = if (c.isNull(smsPhoneIdx)) null else c.getString(smsPhoneIdx),
            mediaType = if (c.isNull(mTypeIdx)) null else c.getString(mTypeIdx),
            mediaUuid = if (c.isNull(mUuidIdx)) null else c.getString(mUuidIdx),
            mediaLocalPath = if (c.isNull(mLocalIdx)) null else c.getString(mLocalIdx),
            mediaName = if (c.isNull(mNameIdx)) null else c.getString(mNameIdx),
            mediaDurationMs = if (c.isNull(mDurIdx)) null else c.getInt(mDurIdx),
            mediaUploaded = c.getInt(mUpIdx) == 1,
            isDeleted = c.getInt(c.getColumnIndexOrThrow("is_deleted")) == 1,
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
            updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
            needsSync = c.getInt(c.getColumnIndexOrThrow("needs_sync")) == 1
        )
    }
}
