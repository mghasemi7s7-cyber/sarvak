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
    SQLiteOpenHelper(context, "sarvak.db", null, 1) {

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
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // نسخه ۱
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
        val result = mutableListOf<ContactSummary>()
        val db = readableDatabase
        for (contact in contacts) {
            var lastEntry: EntryEntity? = null
            db.rawQuery(
                "SELECT * FROM entries WHERE contact_uuid = ? AND is_deleted = 0 ORDER BY created_at DESC LIMIT 1",
                arrayOf(contact.uuid)
            ).use { c ->
                if (c.moveToFirst()) lastEntry = readEntry(c)
            }
            val openActions = queryInt(
                "SELECT COUNT(*) FROM entries WHERE contact_uuid = ? AND is_deleted = 0 AND type = 'action' AND is_done = 0",
                arrayOf(contact.uuid)
            )
            val dealsCount = queryInt(
                "SELECT COUNT(*) FROM entries WHERE contact_uuid = ? AND is_deleted = 0 AND type = 'deal'",
                arrayOf(contact.uuid)
            )
            val smsCount = queryInt(
                "SELECT COUNT(*) FROM entries WHERE contact_uuid = ? AND is_deleted = 0 AND sent_via_sms = 1 AND sms_status IN ('sent','opened')",
                arrayOf(contact.uuid)
            )
            result.add(
                ContactSummary(
                    contact = contact,
                    lastEntry = lastEntry,
                    openActionsCount = openActions,
                    dealsCount = dealsCount,
                    smsCount = smsCount
                )
            )
        }
        return result.sortedWith(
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
        upsertEntry(remote.copy(needsSync = false), markNeedsSync = false)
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
        val totalEntries = queryInt("SELECT COUNT(*) FROM entries WHERE is_deleted = 0")
        return OverviewStats(
            contactsCount = contacts,
            openActionsCount = openActions,
            dealsCount = dealsCount,
            dealsTotalAmount = dealsTotal,
            smsCount = smsCount,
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
            isDeleted = c.getInt(c.getColumnIndexOrThrow("is_deleted")) == 1,
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
            updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
            needsSync = c.getInt(c.getColumnIndexOrThrow("needs_sync")) == 1
        )
    }
}
