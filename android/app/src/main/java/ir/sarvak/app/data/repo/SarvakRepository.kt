package ir.sarvak.app.data.repo

import ir.sarvak.app.util.PersianDate
import android.content.Context
import android.net.Uri
import ir.sarvak.app.data.contacts.PhoneContactsReader
import ir.sarvak.app.data.local.Preferences
import ir.sarvak.app.data.local.SarvakDatabase
import ir.sarvak.app.data.model.AppleImportResult
import ir.sarvak.app.data.model.CloudProvider
import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.ContactSummary
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.FolderEntity
import ir.sarvak.app.data.model.NoteWithMeta
import ir.sarvak.app.data.model.OverviewEntryItem
import ir.sarvak.app.data.model.OverviewStats
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.data.model.SyncResult
import ir.sarvak.app.data.remote.ApiClient
import ir.sarvak.app.data.remote.AuthResponse
import ir.sarvak.app.data.remote.SupabaseClient
import ir.sarvak.app.data.remote.SupabaseSignUpResult
import ir.sarvak.app.util.AppleNotesImporter
import ir.sarvak.app.util.GoogleKeepImporter
import ir.sarvak.app.util.MediaUtils
import ir.sarvak.app.util.ParsedAppleNote
import ir.sarvak.app.util.ParsedImportedNote
import ir.sarvak.app.util.PhoneUtils
import ir.sarvak.app.util.ActionLanes
import ir.sarvak.app.util.Outcome
import ir.sarvak.app.util.OutcomeKind
import ir.sarvak.app.util.Outcomes
import ir.sarvak.app.util.RichNoteUtils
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
    private val supabase = SupabaseClient()

    // ---------- Folders ----------
    suspend fun getFolders(): List<FolderEntity> = withContext(Dispatchers.IO) {
        db.getFolders()
    }

    suspend fun saveFolder(name: String, colorIndex: Int = 0): FolderEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val existing = db.getFolders()
        val folder = FolderEntity(
            name = name.trim(),
            colorIndex = colorIndex,
            sortOrder = existing.size + 1,
            createdAt = now,
            updatedAt = now,
            needsSync = true
        )
        db.upsertFolder(folder)
        folder
    }

    suspend fun renameFolder(uuid: String, newName: String, colorIndex: Int? = null) = withContext(Dispatchers.IO) {
        val existing = db.getFolderByUuid(uuid) ?: return@withContext
        val cleaned = newName.trim()
        if (cleaned.isEmpty()) return@withContext
        db.upsertFolder(existing.copy(name = cleaned, colorIndex = colorIndex ?: existing.colorIndex, updatedAt = System.currentTimeMillis(), needsSync = true))
    }

    suspend fun deleteFolder(uuid: String) = withContext(Dispatchers.IO) {
        db.deleteFolder(uuid)
    }

    // ---------- Contacts ----------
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

    /** زمان حذف را برمی‌گرداند تا بتوان آن را واگرد کرد. */
    suspend fun deleteContact(uuid: String): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        db.softDeleteContact(uuid, now)
        now
    }

    suspend fun restoreContact(uuid: String, deletedAt: Long) = withContext(Dispatchers.IO) {
        db.restoreContact(uuid, deletedAt, System.currentTimeMillis())
    }

    // ---------- Notes / Entries ----------
    suspend fun getAllNotesWithMeta(includeDeleted: Boolean = false): List<NoteWithMeta> = withContext(Dispatchers.IO) {
        db.getAllNotesWithMeta(includeDeleted)
    }

    suspend fun getEntriesForContact(contactUuid: String): List<EntryEntity> = withContext(Dispatchers.IO) {
        db.getEntriesForContact(contactUuid)
    }

    suspend fun saveFullEntry(entry: EntryEntity): EntryEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val autoTags = RichNoteUtils.extractHashtags("${entry.title}\n${entry.content}")
        val mergedTags = (entry.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() } + autoTags)
            .distinct()
            .joinToString(",")
        val saved = entry.copy(
            tagsCsv = mergedTags,
            updatedAt = now,
            needsSync = true
        )
        db.upsertEntry(saved, markNeedsSync = true)
        if (saved.contactUuid.isNotBlank() && saved.contactUuid != "standalone-notes") {
            db.touchContactUpdated(saved.contactUuid, now)
        }
        saved
    }

    suspend fun addOrUpdateEntry(
        contactUuid: String,
        type: EntryType,
        content: String,
        title: String = "",
        folderUuid: String? = null,
        isPinned: Boolean = false,
        isLocked: Boolean = false,
        bgColor: Int = 0,
        amount: Long? = null,
        dueAt: Long? = null,
        reminderAt: Long? = null,
        priority: Int = 0,
        repeatRule: String = "",
        subtasksJson: String? = null,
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
        val tags = RichNoteUtils.extractHashtags("$title\n$content").joinToString(",")
        val entry = EntryEntity(
            uuid = existingUuid ?: UUID.randomUUID().toString(),
            contactUuid = contactUuid,
            type = type,
            title = title.trim(),
            content = content.trim(),
            folderUuid = folderUuid,
            // ویرایش از صفحه‌ی فرد نباید ستون اقدام را عوض کند
            tagsCsv = ActionLanes.keep(existingUuid?.let { db.getEntryByUuid(it)?.tagsCsv }, tags),
            isPinned = isPinned,
            isLocked = isLocked,
            bgColor = bgColor,
            amount = amount,
            dueAt = dueAt,
            reminderAt = reminderAt,
            priority = priority,
            repeatRule = repeatRule,
            subtasksJson = subtasksJson,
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
        if (contactUuid.isNotBlank() && contactUuid != "standalone-notes") {
            db.touchContactUpdated(contactUuid, now)
        }
        entry
    }

    suspend fun toggleEntryDone(entry: EntryEntity): EntryEntity = withContext(Dispatchers.IO) {
        val updated = entry.copy(isDone = !entry.isDone, tagsCsv = Outcomes.reopen(entry.tagsCsv), updatedAt = System.currentTimeMillis(), needsSync = true)
        db.upsertEntry(updated, markNeedsSync = true)
        updated
    }

    /** نتیجه‌ی یک پیگیری. خروجی دوم کار تازه‌ای است که از راه دیگر ادامه می‌دهد؛ متن نتیجه یادداشت جدا می‌شود. */
    suspend fun recordOutcome(entry: EntryEntity, out: Outcome): Pair<EntryEntity, EntryEntity?> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val again = out.kind == OutcomeKind.AGAIN
        val updated = entry.copy(
            isDone = !again,
            tagsCsv = if (again) Outcomes.nextRound(entry) else Outcomes.close(entry, out.kind),
            dueAt = if (again) out.at ?: entry.dueAt else entry.dueAt,
            reminderAt = if (again) out.at ?: entry.reminderAt else entry.reminderAt,
            updatedAt = now, needsSync = true
        )
        db.upsertEntry(updated, markNeedsSync = true)
        if (out.result.isNotBlank()) db.upsertEntry(
            EntryEntity(
                contactUuid = entry.contactUuid, type = EntryType.NOTE, folderUuid = entry.folderUuid,
                isLocked = entry.isLocked, content = "نتیجه‌ی پیگیری: ${out.result.trim()}",
                createdAt = now, updatedAt = now
            ),
            markNeedsSync = true
        )
        val next = if (out.kind != OutcomeKind.OTHER_WAY) null else EntryEntity(
            contactUuid = entry.contactUuid, type = EntryType.ACTION, content = out.next.trim(), folderUuid = entry.folderUuid, isLocked = entry.isLocked,
            tagsCsv = Outcomes.nextRound(entry), dueAt = out.at, reminderAt = out.at, priority = entry.priority,
            createdAt = now + 1, updatedAt = now
        ).also { db.upsertEntry(it, markNeedsSync = true) }
        updated to next
    }

    /** سنجاق‌کردن نباید یادداشت دیروز را «امروز» نشان دهد؛ Supabase تغییرات را با همین تاریخ پیدا می‌کند. */
    private fun pinStamp(e: EntryEntity): Long =
        if (prefs.cloudProvider == CloudProvider.SUPABASE) System.currentTimeMillis() else e.updatedAt + 1

    suspend fun toggleEntryPin(entry: EntryEntity): EntryEntity = withContext(Dispatchers.IO) {
        val updated = entry.copy(isPinned = !entry.isPinned, updatedAt = pinStamp(entry), needsSync = true)
        db.upsertEntry(updated, markNeedsSync = true)
        updated
    }

    suspend fun toggleEntryLock(entry: EntryEntity, locked: Boolean): EntryEntity = withContext(Dispatchers.IO) {
        val updated = entry.copy(isLocked = locked, updatedAt = System.currentTimeMillis(), needsSync = true)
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
            if (entry.contactUuid != "standalone-notes") {
                db.touchContactUpdated(entry.contactUuid, now)
            }
            updated
        }

    suspend fun deleteEntry(uuid: String) = withContext(Dispatchers.IO) {
        db.softDeleteEntry(uuid, System.currentTimeMillis())
    }

    suspend fun restoreEntry(uuid: String) = withContext(Dispatchers.IO) {
        db.restoreEntry(uuid, System.currentTimeMillis())
    }

    suspend fun permanentlyDeleteEntry(uuid: String) = withContext(Dispatchers.IO) {
        db.permanentlyDeleteEntry(uuid)
    }

    suspend fun emptyTrash() = withContext(Dispatchers.IO) {
        db.emptyTrash()
    }

    suspend fun duplicateEntry(entry: EntryEntity): EntryEntity = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val copy = entry.copy(
            uuid = UUID.randomUUID().toString(),
            title = if (entry.title.isNotBlank()) "${entry.title} (کپی)" else "",
            isPinned = false,
            isDeleted = false,
            deletedAt = null,
            createdAt = now,
            updatedAt = now,
            needsSync = true
        )
        db.upsertEntry(copy, markNeedsSync = true)
        copy
    }

    suspend fun moveEntriesToFolder(uuids: Collection<String>, folderUuid: String?) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        for (u in uuids) {
            val e = db.getEntryByUuid(u) ?: continue
            db.upsertEntry(e.copy(folderUuid = folderUuid, updatedAt = now, needsSync = true), markNeedsSync = true)
        }
    }

    suspend fun setEntriesPinned(uuids: Collection<String>, pinned: Boolean) = withContext(Dispatchers.IO) {
        for (u in uuids) {
            val e = db.getEntryByUuid(u) ?: continue
            db.upsertEntry(e.copy(isPinned = pinned, updatedAt = pinStamp(e), needsSync = true), markNeedsSync = true)
        }
    }

    suspend fun addTagToEntries(uuids: Collection<String>, rawTag: String) = withContext(Dispatchers.IO) {
        val cleanTag = rawTag.trim().removePrefix("#").trim()
        if (cleanTag.isEmpty()) return@withContext
        val now = System.currentTimeMillis()
        for (u in uuids) {
            val e = db.getEntryByUuid(u) ?: continue
            val tags = e.tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            if (cleanTag !in tags) {
                val merged = (tags + cleanTag).joinToString(",")
                db.upsertEntry(e.copy(tagsCsv = merged, updatedAt = now, needsSync = true), markNeedsSync = true)
            }
        }
    }

    suspend fun deleteEntries(uuids: Collection<String>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        for (u in uuids) {
            db.softDeleteEntry(u, now)
        }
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
                db.upsertContact(
                    ContactEntity(
                        name = dc.name,
                        phone = dc.phone,
                        phoneNormalized = dc.phoneNormalized,
                        avatarColor = abs(dc.name.hashCode()) % 7,
                        avatarUri = dc.photoUri,
                        createdAt = now,
                        updatedAt = now,
                        needsSync = true
                    ),
                    markNeedsSync = true
                )
                addedCount++
            } else if (existing.avatarUri.isNullOrBlank() && !dc.photoUri.isNullOrBlank()) {
                db.upsertContact(existing.copy(avatarUri = dc.photoUri), markNeedsSync = false)
            }
        }
        addedCount
    }

    suspend fun importAppleNotesFromUri(uri: Uri, targetContactUuid: String? = null): AppleImportResult =
        withContext(Dispatchers.IO) {
            persistImportedAppleNotes(AppleNotesImporter.parseFromUri(context, uri), targetContactUuid)
        }

    suspend fun importAppleNotesFromText(rawText: String, targetContactUuid: String? = null): AppleImportResult =
        withContext(Dispatchers.IO) {
            persistImportedAppleNotes(AppleNotesImporter.parsePastedText(rawText), targetContactUuid)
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
            val tags = RichNoteUtils.extractHashtags("${p.title}\n${p.body}").joinToString(",")
            db.upsertEntry(
                EntryEntity(
                    contactUuid = contactUuid,
                    type = EntryType.NOTE,
                    title = p.title,
                    content = p.body,
                    folderUuid = "folder-apple-notes",
                    tagsCsv = tags,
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
            persistImportedGoogleKeep(GoogleKeepImporter.parseFromUri(context, uri), targetContactUuid)
        }

    suspend fun importGoogleKeepFromText(rawText: String, targetContactUuid: String? = null): AppleImportResult =
        withContext(Dispatchers.IO) {
            persistImportedGoogleKeep(GoogleKeepImporter.parsePastedText(rawText), targetContactUuid)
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
            val tags = RichNoteUtils.extractHashtags("${p.title}\n${p.body}").joinToString(",")
            // اگر عنوان در خط اول متن تکرار شده، جدا می‌کنیم تا دقیقاً مثل Apple Notes تمیز دیده شود
            val cleanBody = if (p.title.isNotBlank() && p.body.startsWith(p.title + "\n")) {
                p.body.removePrefix(p.title + "\n").trim()
            } else {
                p.body
            }
            db.upsertEntry(
                EntryEntity(
                    contactUuid = contactUuid,
                    type = EntryType.NOTE,
                    title = p.title,
                    content = cleanBody.ifBlank { p.body },
                    folderUuid = "folder-google-keep",
                    tagsCsv = tags,
                    mediaType = p.mediaType,
                    mediaUuid = p.mediaUuid,
                    mediaLocalPath = p.mediaLocalPath,
                    mediaName = p.mediaName,
                    mediaUploaded = false,
                    createdAt = ts,
                    updatedAt = ts,
                    needsSync = true
                ),
                markNeedsSync = true
            )
            if (p.mediaType != null) mediaCount++ else notesCount++
        }
        db.touchContactUpdated(contactUuid, now + parsed.size + 1)
        return AppleImportResult(contactUuid, notesCount, mediaCount)
    }

    fun loadBundledSupabaseSql(): String {
        return runCatching {
            context.assets.open("supabase_schema.sql").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrDefault("")
    }

    suspend fun testServer(url: String): Result<Long> = withContext(Dispatchers.IO) {
        runCatching { api.ping(url) }
    }

    suspend fun testSupabase(url: String, anonKey: String): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching { supabase.ping(url, anonKey) }
    }

    suspend fun login(url: String, email: String, password: String): Result<AuthResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resp = api.login(url, email, password)
                prefs.cloudProvider = CloudProvider.PHP_HOST
                prefs.serverUrl = url
                prefs.saveSession(resp.user, resp.token)
                // حساب یا سرور ممکن است عوض شده باشد
                prefs.lastSyncTime = 0L
                resp
            }
        }

    suspend fun requestOtp(url: String, phone: String): Result<Unit> =
        withContext(Dispatchers.IO) { runCatching { api.requestOtp(url, phone) } }

    suspend fun verifyOtp(url: String, phone: String, code: String): Result<AuthResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resp = api.verifyOtp(url, phone, code)
                prefs.cloudProvider = CloudProvider.PHP_HOST
                prefs.serverUrl = url
                prefs.saveSession(resp.user, resp.token)
                prefs.lastSyncTime = 0L
                resp
            }
        }

    suspend fun register(url: String, name: String, email: String, password: String): Result<AuthResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resp = api.register(url, name, email, password)
                prefs.cloudProvider = CloudProvider.PHP_HOST
                prefs.serverUrl = url
                prefs.saveSession(resp.user, resp.token)
                // حساب یا سرور ممکن است عوض شده باشد
                prefs.lastSyncTime = 0L
                resp
            }
        }

    suspend fun loginSupabase(url: String, anonKey: String, email: String, password: String): Result<AuthResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val session = supabase.login(url, anonKey, email, password)
                prefs.cloudProvider = CloudProvider.SUPABASE
                prefs.supabaseUrl = url
                prefs.supabaseAnonKey = anonKey
                prefs.saveSupabaseSession(
                    uid = session.userUid,
                    name = session.name,
                    email = session.email,
                    accessToken = session.accessToken,
                    refreshToken = session.refreshToken,
                    expiresAtMs = session.expiresAtMs
                )
                AuthResponse(
                    user = ir.sarvak.app.data.model.UserProfile(0L, session.name, session.email),
                    token = session.accessToken
                )
            }
        }

    suspend fun registerSupabase(
        url: String,
        anonKey: String,
        name: String,
        email: String,
        password: String
    ): Result<SupabaseSignUpResult> = withContext(Dispatchers.IO) {
        runCatching {
            val res = supabase.register(url, anonKey, name, email, password)
            prefs.cloudProvider = CloudProvider.SUPABASE
            prefs.supabaseUrl = url
            prefs.supabaseAnonKey = anonKey
            res.session?.let { s ->
                prefs.saveSupabaseSession(
                    uid = s.userUid,
                    name = s.name,
                    email = s.email,
                    accessToken = s.accessToken,
                    refreshToken = s.refreshToken,
                    expiresAtMs = s.expiresAtMs
                )
            }
            res
        }
    }

    private fun ensureFreshSupabaseToken(): String {
        val now = System.currentTimeMillis()
        if (prefs.supabaseAccessToken.isNotBlank() && prefs.supabaseExpiresAt > now + 60_000L) {
            return prefs.supabaseAccessToken
        }
        val rt = prefs.supabaseRefreshToken
        if (rt.isBlank()) return prefs.supabaseAccessToken
        val refreshed = supabase.refreshSession(prefs.supabaseUrl, prefs.supabaseAnonKey, rt)
        prefs.saveSupabaseSession(
            uid = refreshed.userUid,
            name = refreshed.name,
            email = refreshed.email,
            accessToken = refreshed.accessToken,
            refreshToken = refreshed.refreshToken,
            expiresAtMs = refreshed.expiresAtMs
        )
        return refreshed.accessToken
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        when (prefs.cloudProvider) {
            CloudProvider.SUPABASE -> {
                if (prefs.isSupabaseLoggedIn) {
                    supabase.logout(prefs.supabaseUrl, prefs.supabaseAnonKey, prefs.supabaseAccessToken)
                }
                prefs.clearSupabaseSession()
            }
            CloudProvider.PHP_HOST -> {
                if (prefs.isPhpLoggedIn) api.logout(prefs.serverUrl, prefs.authToken)
                prefs.clearSession()
            }
        }
    }

    suspend fun syncWithServer(onProgress: (Float, String) -> Unit = { _, _ -> }): SyncResult = withContext(Dispatchers.IO) {
        onProgress(0.05f, "اتصال به سرور")
        if (prefs.cloudProvider == CloudProvider.SUPABASE) {
            onProgress(0.3f, "همگام‌سازی")
            return@withContext syncWithSupabase()
        }
        if (!prefs.isPhpLoggedIn) {
            return@withContext SyncResult(false, "ابتدا در تنظیمات به هاست خود متصل شوید و وارد حساب شوید.")
        }
        try {
            var uploadedMedia = 0
            api.requireCurrentServer(prefs.serverUrl)
            // اولین همگام‌سازی بعد از ورود: همه‌ی داده‌ی گوشی ارسال می‌شود
            if (prefs.lastSyncTime == 0L) db.markAllForFullSync()

            val pendingMedia = db.getPendingMediaUploads()
            for ((i, pm) in pendingMedia.withIndex()) {
                onProgress(0.1f + 0.45f * i / pendingMedia.size, "ارسال عکس و صدا: ${PersianDate.toPersianDigits("${i + 1}")} از ${PersianDate.toPersianDigits("${pendingMedia.size}")}")
                val mUuid = pm.mediaUuid ?: continue
                val path = pm.mediaLocalPath ?: continue
                if (api.uploadMedia(prefs.serverUrl, prefs.authToken, mUuid, pm.uuid, File(path))) {
                    db.markMediaUploaded(pm.uuid)
                    uploadedMedia++
                }
            }

            onProgress(0.6f, "ارسال و دریافت یادداشت‌ها")
            val dirtyFolders = db.getDirtyFolders()
            val dirtyContacts = db.getDirtyContacts()
            val dirtyEntries = db.getDirtyEntries()
            val resp = api.sync(prefs.serverUrl, prefs.authToken, prefs.lastSyncTime, dirtyFolders, dirtyContacts, dirtyEntries)
            db.clearDirtyFolderFlags(dirtyFolders)
            db.clearDirtyFlags(dirtyContacts, dirtyEntries)
            for (rf in resp.folders) db.upsertFolderFromServer(rf)
            for (rc in resp.contacts) db.upsertContactFromServer(rc, remoteHasCategory = true)
            for ((i, re) in resp.entries.withIndex()) {
                onProgress(0.75f + 0.25f * i / resp.entries.size, "دریافت اطلاعات")
                db.upsertEntryFromServer(re, remoteHasActionFields = true)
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
            onProgress(1f, "تمام شد")
            SyncResult(
                ok = true,
                message = "همگام‌سازی با هاست کامل شد.",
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

    private fun syncWithSupabase(): SyncResult {
        if (!prefs.isSupabaseLoggedIn) {
            return SyncResult(false, "ابتدا در تنظیمات اطلاعات Supabase را وارد و وارد حساب شوید.")
        }
        return try {
            val token = ensureFreshSupabaseToken()
            val url = prefs.supabaseUrl
            val key = prefs.supabaseAnonKey
            val uid = prefs.supabaseUserUid

            // بررسی آماده بودن جداول
            supabase.checkSchemaReady(url, key, token)

            val prevSync = prefs.supabaseLastSyncTime
            if (prevSync == 0L) {
                db.markAllForFullSync()
            }

            // ۱) آپلود فایل‌های عکس و ویس
            var uploadedMedia = 0
            val pendingMedia = db.getPendingMediaUploads()
            for (pm in pendingMedia) {
                val mUuid = pm.mediaUuid ?: continue
                val mType = pm.mediaType ?: continue
                val path = pm.mediaLocalPath ?: continue
                val file = File(path)
                if (!file.exists()) continue
                if (supabase.uploadMedia(url, key, token, uid, mUuid, mType, file)) {
                    db.markMediaUploaded(pm.uuid)
                    uploadedMedia++
                }
            }

            // ۲) ارسال پوشه‌ها، مخاطبان و یادداشت‌های تغییرکرده
            val dirtyFolders = db.getDirtyFolders()
            val dirtyContacts = db.getDirtyContacts()
            val dirtyEntries = db.getDirtyEntries()

            supabase.pushFolders(url, key, token, uid, dirtyFolders)
            supabase.pushContacts(url, key, token, uid, dirtyContacts)
            supabase.pushEntries(url, key, token, uid, dirtyEntries)

            db.clearDirtyFolderFlags(dirtyFolders)
            db.clearDirtyFlags(dirtyContacts, dirtyEntries)

            // ۳) دریافت تغییرات جدید از Supabase
            val pullSince = if (prevSync > 5_000L) prevSync - 5_000L else 0L
            val remoteFolders = supabase.pullFolders(url, key, token, pullSince)
            val remoteContacts = supabase.pullContacts(url, key, token, pullSince)
            val remoteEntries = supabase.pullEntries(url, key, token, pullSince)

            for (rf in remoteFolders) db.upsertFolderFromServer(rf)
            for (rc in remoteContacts) db.upsertContactFromServer(rc, remoteHasCategory = false)
            for (re in remoteEntries) {
                db.upsertEntryFromServer(re, remoteHasActionFields = false)
                if (!re.isDeleted && re.mediaUuid != null && re.mediaType != null) {
                    val local = db.getEntryByUuid(re.uuid)
                    val existingPath = local?.mediaLocalPath
                    if (existingPath == null || !File(existingPath).exists()) {
                        val ext = if (re.mediaType == "audio") "m4a" else "jpg"
                        val dest = File(MediaUtils.mediaDir(context), "dl_${re.mediaUuid}.$ext")
                        if (supabase.downloadMedia(url, key, token, uid, re.mediaUuid, re.mediaType, dest)) {
                            db.updateMediaLocalPath(re.uuid, dest.absolutePath)
                        }
                    }
                }
            }

            val maxRemoteTs = listOfNotNull(
                remoteFolders.maxOfOrNull { it.updatedAt },
                remoteContacts.maxOfOrNull { it.updatedAt },
                remoteEntries.maxOfOrNull { it.updatedAt }
            ).maxOrNull() ?: 0L
            prefs.supabaseLastSyncTime = maxOf(System.currentTimeMillis(), maxRemoteTs)

            SyncResult(
                ok = true,
                message = "همگام‌سازی با Supabase کامل شد.",
                pushedContacts = dirtyContacts.size,
                pushedEntries = dirtyEntries.size,
                pulledContacts = remoteContacts.size,
                pulledEntries = remoteEntries.size,
                uploadedMedia = uploadedMedia
            )
        } catch (e: Exception) {
            SyncResult(false, e.message ?: "خطا در همگام‌سازی با Supabase.")
        }
    }

    suspend fun exportJsonBackup(): String = withContext(Dispatchers.IO) {
        val contacts = db.getAllContacts(includeDeleted = false)
        val entries = db.getAllEntries(includeDeleted = false)
        val folders = db.getFolders()
        val root = JSONObject()
        root.put("app", "sarvak")
        root.put("version", "4.0.0")
        root.put("exported_at", System.currentTimeMillis())
        val fArr = JSONArray()
        folders.forEach { f ->
            fArr.put(JSONObject().apply {
                put("uuid", f.uuid)
                put("name", f.name)
                put("color_index", f.colorIndex)
            })
        }
        val cArr = JSONArray()
        contacts.forEach { c ->
            cArr.put(JSONObject().apply {
                put("uuid", c.uuid); put("name", c.name); put("phone", c.phone)
                put("company", c.company); put("tags", c.tags); put("summary_note", c.summaryNote)
                put("is_pinned", c.isPinned); put("created_at", c.createdAt); put("updated_at", c.updatedAt)
            })
        }
        val eArr = JSONArray()
        entries.forEach { e ->
            eArr.put(JSONObject().apply {
                put("uuid", e.uuid); put("contact_uuid", e.contactUuid); put("type", e.type.key)
                put("title", e.title); put("content", e.content)
                put("rich_json", e.richJson ?: JSONObject.NULL)
                put("folder_uuid", e.folderUuid ?: JSONObject.NULL)
                put("tags_csv", e.tagsCsv); put("is_pinned", e.isPinned)
                put("is_locked", e.isLocked); put("bg_color", e.bgColor)
                put("amount", e.amount ?: JSONObject.NULL); put("due_at", e.dueAt ?: JSONObject.NULL)
                put("is_done", e.isDone); put("sent_via_sms", e.sentViaSms)
                put("sms_status", e.smsStatus.key); put("sms_sent_at", e.smsSentAt ?: JSONObject.NULL)
                put("sms_phone", e.smsPhone ?: JSONObject.NULL)
                put("media_type", e.mediaType ?: JSONObject.NULL); put("media_uuid", e.mediaUuid ?: JSONObject.NULL)
                put("media_name", e.mediaName ?: JSONObject.NULL); put("media_duration_ms", e.mediaDurationMs ?: JSONObject.NULL)
                put("created_at", e.createdAt); put("updated_at", e.updatedAt)
            })
        }
        root.put("folders", fArr)
        root.put("contacts", cArr)
        root.put("entries", eArr)
        root.put("money", ir.sarvak.app.data.Ledger(db, prefs).exportJson())
        root.toString(2)
    }

    suspend fun seedWelcomeSampleIfEmpty() = withContext(Dispatchers.IO) {
        if (db.getAllContacts(includeDeleted = true).isNotEmpty()) return@withContext
        val now = System.currentTimeMillis()
        val sample = ContactEntity(
            name = "نمونه سروک",
            phone = "09120000000",
            phoneNormalized = "09120000000",
            company = "راهنمای سریع",
            tags = "نمونه",
            summaryNote = "این نمونه را می‌توانید هر زمان حذف کنید.",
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
                title = "به سروک ۳.۰ (طراحی شیشه‌ای اپل نوت) خوش آمدید!",
                content = "☐ طراحی شیشه‌ای Liquid Glass و انیمیشن‌های اپل\n☐ ۴ حالت نمایش (فهرست، فشرده، گالری ۲ ستونه، گروه تاریخ)\n☐ قفل یادداشت‌ها با اثر انگشت و رمز ۴ رقمی\n☐ ویرایشگر حرفه‌ای شبیه اپل نوت (تیتر، بولد، هایلایت، چک‌لیست)\n#راهنما #شروع",
                folderUuid = "folder-personal",
                tagsCsv = "راهنما,شروع",
                isPinned = true,
                createdAt = now - 40_000L,
                updatedAt = now - 40_000L,
                needsSync = false
            ),
            markNeedsSync = false
        )
    }
}
