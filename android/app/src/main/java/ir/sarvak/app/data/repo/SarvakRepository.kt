package ir.sarvak.app.data.repo

import android.content.Context
import android.net.Uri
import ir.sarvak.app.data.contacts.PhoneContactsReader
import ir.sarvak.app.data.local.Preferences
import ir.sarvak.app.data.local.SarvakDatabase
import ir.sarvak.app.data.model.AppleImportResult
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.data.model.SyncResult
import ir.sarvak.app.data.remote.ApiClient
import ir.sarvak.app.data.remote.AuthResponse
import ir.sarvak.app.util.AppleNotesImporter
import ir.sarvak.app.util.GoogleKeepImporter
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.ParsedAppleNote
import ir.sarvak.app.util.ParsedImportedNote
import ir.sarvak.app.util.PhoneUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
import kotlin.math.abs

class SarvakRepository(private val context: Context) {
    val db = SarvakDatabase(context)
    val prefs = Preferences(context)
    private val api = ApiClient()

    suspend fun getContactSummaries(): List<ContactSummary> = withContext(Dispatchers.IO) {
        db.getContactSummaries()
    }

    suspend fun getContact(uuid: String): ContactEntity? = withContext(Dispatchers.IO) {
        db.getContactByUuid(uuid)
    }

    suspend fun saveContact(contact: ContactEntity): ContactEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val saved = contact.copy(
            phoneNormalized = PhoneUtils.normalizePhone(contact.phone),
            updatedAt = now,
            needsSync = true
        )
        db.upsertContact(saved, markNeedsSync = true)
        saved
    }

    suspend fun deleteContact(uuid: String) = withContext(Dispatchers.IO) {
        db.softDeleteContact(uuid, System.currentTimeMillis())
    }

    suspend fun getEntriesForContact(contactUuid: String): List<EntryEntity> = withContext(Dispatchers.IO) {
        db.getEntriesForContact(contactUuid)
    }

    suspend fun addOrUpdateEntry(
        contactUuid: String,
        type: EntryType,
        content: String,
        amount: Long? = null,
        dueAt: Long? = null,
        isDone: Boolean = false,
        sentViaSms: Boolean = false,
        smsStatus: SmsStatus = SmsStatus.NONE,
        smsSentAt: Long? = null,
        smsPhone: String? = null,
        mediaType: String? = null,
        mediaUuid: String? = null,
        mediaLocalPath: String? = null,
        mediaName: String? = null,
        mediaDurationMs: Int? = null,
        mediaUploaded: Boolean = false,
        existingUuid: String? = null,
        existingCreatedAt: Long? = null
    ): EntryEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val entry = EntryEntity(
            uuid = existingUuid ?: UUID.randomUUID().toString(),
            contactUuid = contactUuid,
            type = type,
            content = content.trim(),
            amount = amount,
            dueAt = dueAt,
            isDone = isDone,
            sentViaSms = sentViaSms,
            smsStatus = smsStatus,
            smsSentAt = smsSentAt,
            smsPhone = smsPhone,
            mediaType = mediaType,
            mediaUuid = mediaUuid,
            mediaLocalPath = mediaLocalPath,
            mediaName = mediaName,
            mediaDurationMs = mediaDurationMs,
            mediaUploaded = mediaUploaded,
            createdAt = existingCreatedAt ?: now,
            updatedAt = now,
            needsSync = true
        )
        db.upsertEntry(entry, markNeedsSync = true)
        db.touchContactUpdated(contactUuid, now)
        entry
    }

    suspend fun toggleEntryDone(entry: EntryEntity): EntryEntity = withContext(Dispatchers.IO) {
        val updated = entry.copy(
            isDone = !entry.isDone,
            updatedAt = System.currentTimeMillis(),
            needsSync = true
        )
        db.upsertEntry(updated, markNeedsSync = true)
        updated
    }

    suspend fun updateSmsStatus(entry: EntryEntity, status: SmsStatus, phone: String): EntryEntity =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val isSentOrOpened = status == SmsStatus.SENT || status == SmsStatus.OPENED
            val updated = entry.copy(
                sentViaSms = isSentOrOpened,
                smsStatus = status,
                smsSentAt = if (isSentOrOpened) (entry.smsSentAt ?: now) else null,
                smsPhone = phone.ifBlank { entry.smsPhone },
                updatedAt = now,
                needsSync = true
            )
            db.upsertEntry(updated, markNeedsSync = true)
            db.touchContactUpdated(entry.contactUuid, now)
            updated
        }

    suspend fun deleteEntry(uuid: String) = withContext(Dispatchers.IO) {
        db.softDeleteEntry(uuid, System.currentTimeMillis())
    }

    suspend fun getOverviewItems(tab: String): List<OverviewEntryItem> = withContext(Dispatchers.IO) {
        db.getOverviewItems(tab)
    }

    suspend fun getStats(): OverviewStats = withContext(Dispatchers.IO) {
        db.getStats()
    }

    suspend fun importPhoneContacts(): Int = withContext(Dispatchers.IO) {
        val deviceContacts = PhoneContactsReader.readPhoneContacts(context)
        var addedCount = 0
        val now = System.currentTimeMillis()
        for (dc in deviceContacts) {
            val existing = db.getContactByNormalizedPhone(dc.phoneNormalized)
            if (existing == null) {
                val entity = ContactEntity(
                    name = dc.name,
                    phone = dc.phone,
                    phoneNormalized = dc.phoneNormalized,
                    avatarColor = abs(dc.name.hashCode()) % 7,
                    createdAt = now,
                    updatedAt = now,
                    needsSync = true
                )
                db.upsertContact(entity, markNeedsSync = true)
                addedCount++
            }
        }
        addedCount
    }

    suspend fun importAppleNotesFromUri(uri: Uri, targetContactUuid: String? = null): AppleImportResult =
        withContext(Dispatchers.IO) {
            val parsed = AppleNotesImporter.parseFromUri(context, uri)
            persistImportedAppleNotes(parsed, targetContactUuid)
        }

    suspend fun importAppleNotesFromText(rawText: String, targetContactUuid: String? = null): AppleImportResult =
        withContext(Dispatchers.IO) {
            val parsed = AppleNotesImporter.parsePastedText(rawText)
            persistImportedAppleNotes(parsed, targetContactUuid)
        }

    private fun persistImportedAppleNotes(
        parsed: List<ParsedAppleNote>,
        targetContactUuid: String?
    ): AppleImportResult {
        val now = System.currentTimeMillis()
        val contactUuid = targetContactUuid ?: "apple-notes-import"
        if (targetContactUuid == null && db.getContactByUuid(contactUuid) == null) {
            db.upsertContact(
                ContactEntity(
                    uuid = contactUuid,
                    name = "یادداشت‌های اپل (iCloud)",
                    phone = "",
                    company = "ایمپورت‌شده از سایت اپل",
                    tags = "اپل، نوت",
                    summaryNote = "یادداشت‌های منتقل‌شده از Apple Notes / privacy.apple.com",
                    isPinned = true,
                    avatarColor = 0,
                    createdAt = now,
                    updatedAt = now,
                    needsSync = true
                ),
                markNeedsSync = true
            )
        }
        var notesCount = 0
        var mediaCount = 0
        parsed.forEachIndexed { idx, p ->
            db.upsertEntry(
                EntryEntity(
                    contactUuid = contactUuid,
                    type = EntryType.NOTE,
                    content = p.body,
                    mediaType = p.mediaType,
                    mediaUuid = p.mediaUuid,
                    mediaLocalPath = p.mediaLocalPath,
                    mediaName = p.mediaName,
                    mediaUploaded = false,
                    createdAt = now + idx,
                    updatedAt = now + idx,
                    needsSync = true
                ),
                markNeedsSync = true
            )
            if (p.mediaType != null) mediaCount++ else notesCount++
        }
        db.touchContactUpdated(contactUuid, now + parsed.size + 1)
        return AppleImportResult(contactUuid, notesCount, mediaCount)
    }

    suspend fun importGoogleKeepFromUri(uri: Uri, targetContactUuid: String? = null): AppleImportResult =
        withContext(Dispatchers.IO) {
            val parsed = GoogleKeepImporter.parseFromUri(context, uri)
            persistImportedGoogleKeep(parsed, targetContactUuid)
        }

    suspend fun importGoogleKeepFromText(rawText: String, targetContactUuid: String? = null): AppleImportResult =
        withContext(Dispatchers.IO) {
            val parsed = GoogleKeepImporter.parsePastedText(rawText)
            persistImportedGoogleKeep(parsed, targetContactUuid)
        }

    private fun persistImportedGoogleKeep(
        parsed: List<ParsedImportedNote>,
        targetContactUuid: String?
    ): AppleImportResult {
        val now = System.currentTimeMillis()
        val contactUuid = targetContactUuid ?: "google-keep-import"
        if (targetContactUuid == null && db.getContactByUuid(contactUuid) == null) {
            db.upsertContact(
                ContactEntity(
                    uuid = contactUuid,
                    name = "یادداشت‌های گوگل (Keep)",
                    phone = "",
                    company = "ایمپورت‌شده از Google Keep",
                    tags = "گوگل، کیپ، نوت",
                    summaryNote = "یادداشت‌های منتقل‌شده از Google Keep / takeout.google.com",
                    isPinned = true,
                    avatarColor = 2,
                    createdAt = now,
                    updatedAt = now,
                    needsSync = true
                ),
                markNeedsSync = true
            )
        }
        var notesCount = 0
        var mediaCount = 0
        parsed.forEachIndexed { idx, p ->
            val ts = p.createdAt ?: (now + idx)
            db.upsertEntry(
                EntryEntity(
                    contactUuid = contactUuid,
                    type = EntryType.NOTE,
                    content = p.body,
                    mediaType = p.mediaType,
                    mediaUuid = p.mediaUuid,
                    mediaLocalPath = p.mediaLocalPath,
                    mediaName = p.mediaName,
                    mediaUploaded = false,
                    createdAt = ts,
                    updatedAt = now + idx,
                    needsSync = true
                ),
                markNeedsSync = true
            )
            if (p.mediaType != null) mediaCount++ else notesCount++
        }
        db.touchContactUpdated(contactUuid, now + parsed.size + 1)
        return AppleImportResult(contactUuid, notesCount, mediaCount)
    }

    suspend fun testServer(url: String): Result<Long> = withContext(Dispatchers.IO) {
        runCatching { api.ping(url) }
    }

    suspend fun login(url: String, email: String, password: String): Result<AuthResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resp = api.login(url, email, password)
                prefs.serverUrl = url
                prefs.saveSession(resp.user, resp.token)
                resp
            }
        }

    suspend fun register(url: String, name: String, email: String, password: String): Result<AuthResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resp = api.register(url, name, email, password)
                prefs.serverUrl = url
                prefs.saveSession(resp.user, resp.token)
                resp
            }
        }

    suspend fun logout() = withContext(Dispatchers.IO) {
        if (prefs.isLoggedIn) {
            api.logout(prefs.serverUrl, prefs.authToken)
        }
        prefs.clearSession()
    }

    suspend fun syncWithServer(): SyncResult = withContext(Dispatchers.IO) {
        if (!prefs.isLoggedIn) {
            return@withContext SyncResult(false, "ابتدا در تنظیمات به هاست خود متصل شوید و وارد حساب شوید.")
        }
        try {
            var uploadedMedia = 0
            val pendingMedia = db.getPendingMediaUploads()
            for (pm in pendingMedia) {
                val mUuid = pm.mediaUuid ?: continue
                val path = pm.mediaLocalPath ?: continue
                val ok = api.uploadMedia(prefs.serverUrl, prefs.authToken, mUuid, pm.uuid, File(path))
                if (ok) {
                    db.markMediaUploaded(pm.uuid)
                    uploadedMedia++
                }
            }

            val dirtyContacts = db.getDirtyContacts()
            val dirtyEntries = db.getDirtyEntries()
            val resp = api.sync(
                baseUrl = prefs.serverUrl,
                token = prefs.authToken,
                since = prefs.lastSyncTime,
                contacts = dirtyContacts,
                entries = dirtyEntries
            )
            db.clearDirtyFlags(
                contactUuids = dirtyContacts.map { it.uuid },
                entryUuids = dirtyEntries.map { it.uuid }
            )
            for (rc in resp.contacts) {
                db.upsertContactFromServer(rc)
            }
            for (re in resp.entries) {
                db.upsertEntryFromServer(re)
                if (!re.isDeleted && re.mediaUuid != null && re.mediaType != null) {
                    val local = db.getEntryByUuid(re.uuid)
                    val existingPath = local?.mediaLocalPath
                    if (existingPath == null || !File(existingPath).exists()) {
                        val ext = if (re.mediaType == "audio") "m4a" else "jpg"
                        val dest = File(MediaUtils.mediaDir(context), "dl_${re.mediaUuid}.$ext")
                        if (api.downloadMedia(prefs.serverUrl, prefs.authToken, re.mediaUuid, dest)) {
                            db.updateMediaLocalPath(re.uuid, dest.absolutePath)
                        }
                    }
                }
            }
            prefs.lastSyncTime = resp.serverTime
            SyncResult(
                ok = true,
                message = "همگام‌سازی کامل شد.",
                pushedContacts = resp.pushedContacts,
                pushedEntries = resp.pushedEntries,
                pulledContacts = resp.contacts.size,
                pulledEntries = resp.entries.size,
                uploadedMedia = uploadedMedia
            )
        } catch (e: Exception) {
            SyncResult(false, e.message ?: "خطا در همگام‌سازی با سرور.")
        }
    }

    suspend fun exportJsonBackup(): String = withContext(Dispatchers.IO) {
        val contacts = db.getAllContacts(includeDeleted = false)
        val entries = db.getAllEntries(includeDeleted = false)
        val root = JSONObject()
        root.put("app", "sarvak")
        root.put("version", "2.0.0")
        root.put("exported_at", System.currentTimeMillis())
        val cArr = JSONArray()
        contacts.forEach { c ->
            cArr.put(JSONObject().apply {
                put("uuid", c.uuid)
                put("name", c.name)
                put("phone", c.phone)
                put("company", c.company)
                put("tags", c.tags)
                put("summary_note", c.summaryNote)
                put("is_pinned", c.isPinned)
                put("created_at", c.createdAt)
                put("updated_at", c.updatedAt)
            })
        }
        val eArr = JSONArray()
        entries.forEach { e ->
            eArr.put(JSONObject().apply {
                put("uuid", e.uuid)
                put("contact_uuid", e.contactUuid)
                put("type", e.type.key)
                put("content", e.content)
                put("amount", e.amount ?: JSONObject.NULL)
                put("due_at", e.dueAt ?: JSONObject.NULL)
                put("is_done", e.isDone)
                put("sent_via_sms", e.sentViaSms)
                put("sms_status", e.smsStatus.key)
                put("sms_sent_at", e.smsSentAt ?: JSONObject.NULL)
                put("sms_phone", e.smsPhone ?: JSONObject.NULL)
                put("media_type", e.mediaType ?: JSONObject.NULL)
                put("media_uuid", e.mediaUuid ?: JSONObject.NULL)
                put("media_name", e.mediaName ?: JSONObject.NULL)
                put("media_duration_ms", e.mediaDurationMs ?: JSONObject.NULL)
                put("created_at", e.createdAt)
                put("updated_at", e.updatedAt)
            })
        }
        root.put("contacts", cArr)
        root.put("entries", eArr)
        root.toString(2)
    }

    suspend fun seedWelcomeSampleIfEmpty() = withContext(Dispatchers.IO) {
        if (db.getAllContacts(includeDeleted = true).isNotEmpty()) return@withContext
        val now = System.currentTimeMillis()
        val sample = ContactEntity(
            name = "مخاطب نمونه سروک",
            phone = "09120000000",
            phoneNormalized = "09120000000",
            company = "راهنمای سریع",
            tags = "نمونه",
            summaryNote = "این مخاطب را می‌توانید هر زمان حذف کنید.",
            isPinned = true,
            avatarColor = 0,
            createdAt = now - 60_000L,
            updatedAt = now,
            needsSync = false
        )
        db.upsertContact(sample, markNeedsSync = false)
        db.upsertEntry(
            EntryEntity(
                contactUuid = sample.uuid,
                type = EntryType.NOTE,
                content = "به سروک ۲.۰ خوش آمدید!\nظاهر و انیمیشن‌های اپل نوتس، ضبط ویس، پیوست عکس، ایمپورت یادداشت‌های اپل و ثبت سابقه پیامک‌ها آماده است.",
                createdAt = now - 40_000L,
                updatedAt = now - 40_000L,
                needsSync = false
            ),
            markNeedsSync = false
        )
        db.upsertEntry(
            EntryEntity(
                contactUuid = sample.uuid,
                type = EntryType.ACTION,
                content = "با دکمه میکروفون ویس ضبط کنید، با دکمه دوربین/گالری عکس اضافه کنید، و با دکمه سبز متن را در پیامک بفرستید.",
                dueAt = now + 86_400_000L,
                createdAt = now - 20_000L,
                updatedAt = now - 20_000L,
                needsSync = false
            ),
            markNeedsSync = false
        )
    }
}
