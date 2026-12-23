package ir.sarvak.app.data.remote

import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.FolderEntity
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.util.PhoneUtils
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class SupabaseSession(
    val userUid: String,
    val name: String,
    val email: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAtMs: Long
)

data class SupabaseSignUpResult(
    val session: SupabaseSession?,
    val requiresEmailConfirmation: Boolean
)

/**
 * کلاینت سبک و بدون وابستگی سنگین برای اتصال مستقیم به Supabase (Auth + PostgREST + Storage)
 * تمام درخواست‌ها تحت RLS اختصاصی هر کاربر (auth.uid() = user_id) محافظت می‌شوند.
 */
class SupabaseClient {

    private fun normalizeBaseUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim().trimEnd('/')
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed else "https://$trimmed"
    }

    private fun requestRaw(
        fullUrl: String,
        anonKey: String,
        method: String = "GET",
        bodyText: String? = null,
        bearerToken: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ): Pair<Int, String> {
        val conn = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 30000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("apikey", anonKey.trim())
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
            for ((k, v) in extraHeaders) {
                setRequestProperty(k, v)
            }
            if (bodyText != null && method != "GET") {
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                doOutput = true
            }
        }
        try {
            if (bodyText != null && method != "GET") {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(bodyText)
                    writer.flush()
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val text = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else ""
            return code to text
        } finally {
            conn.disconnect()
        }
    }

    private fun parseError(code: Int, body: String): String {
        return try {
            val json = JSONObject(body)
            val msg = json.optString("msg")
                .ifBlank { json.optString("message") }
                .ifBlank { json.optString("error_description") }
                .ifBlank { json.optString("error") }
            val hint = json.optString("hint")
            val full = listOf(msg, hint).filter { it.isNotBlank() }.joinToString(" — ")
            when {
                full.contains("Invalid login credentials", ignoreCase = true) ->
                    "ایمیل یا رمز عبور اشتباه است."
                full.contains("Email not confirmed", ignoreCase = true) ->
                    "ایمیل هنوز تأیید نشده است. ایمیلتان را تأیید کنید یا در تنظیمات Auth سوپابیس گزینه Confirm email را خاموش کنید."
                full.contains("User already registered", ignoreCase = true) ->
                    "این ایمیل قبلاً ثبت‌نام شده است؛ از بخش ورود استفاده کنید."
                full.contains("relation") && full.contains("does not exist", ignoreCase = true) ->
                    "جداول سروک هنوز در Supabase ساخته نشده‌اند. ابتدا کد SQL را در SQL Editor اجرا کنید."
                full.contains("Bucket not found", ignoreCase = true) ->
                    "باکت sarvak-media پیدا نشد. ابتدا کد SQL را در SQL Editor اجرا کنید."
                full.isNotBlank() -> "$full (کد $code)"
                else -> "خطا در ارتباط با Supabase (کد $code)"
            }
        } catch (_: Exception) {
            "خطا در ارتباط با Supabase (کد $code)"
        }
    }

    private fun parseSession(json: JSONObject, fallbackName: String = ""): SupabaseSession {
        val accessToken = json.getString("access_token")
        val refreshToken = json.optString("refresh_token", "")
        val expiresInSec = json.optLong("expires_in", 3600L)
        val expiresAtMs = System.currentTimeMillis() + (expiresInSec * 1000L)
        val userObj = json.getJSONObject("user")
        val uid = userObj.getString("id")
        val email = userObj.optString("email", "")
        val meta = userObj.optJSONObject("user_metadata")
        val name = meta?.optString("name", "")?.ifBlank { fallbackName } ?: fallbackName
        return SupabaseSession(
            userUid = uid,
            name = name.ifBlank { email.substringBefore('@') },
            email = email,
            accessToken = accessToken,
            refreshToken = refreshToken,
            expiresAtMs = expiresAtMs
        )
    }

    fun ping(rawUrl: String, anonKey: String): Boolean {
        val base = normalizeBaseUrl(rawUrl)
        val (code, body) = requestRaw(
            fullUrl = "$base/auth/v1/settings",
            anonKey = anonKey,
            method = "GET"
        )
        if (code !in 200..299) {
            throw ApiException(parseError(code, body))
        }
        return true
    }

    fun checkSchemaReady(rawUrl: String, anonKey: String, accessToken: String): Boolean {
        val base = normalizeBaseUrl(rawUrl)
        val (code, body) = requestRaw(
            fullUrl = "$base/rest/v1/sarvak_entries?select=uuid&limit=1",
            anonKey = anonKey,
            method = "GET",
            bearerToken = accessToken
        )
        if (code !in 200..299) {
            throw ApiException(parseError(code, body))
        }
        return true
    }

    fun login(rawUrl: String, anonKey: String, email: String, password: String): SupabaseSession {
        val base = normalizeBaseUrl(rawUrl)
        val payload = JSONObject().apply {
            put("email", email.trim())
            put("password", password)
        }
        val (code, body) = requestRaw(
            fullUrl = "$base/auth/v1/token?grant_type=password",
            anonKey = anonKey,
            method = "POST",
            bodyText = payload.toString()
        )
        if (code !in 200..299) {
            throw ApiException(parseError(code, body))
        }
        return parseSession(JSONObject(body))
    }

    fun register(rawUrl: String, anonKey: String, name: String, email: String, password: String): SupabaseSignUpResult {
        val base = normalizeBaseUrl(rawUrl)
        val payload = JSONObject().apply {
            put("email", email.trim())
            put("password", password)
            put("data", JSONObject().apply { put("name", name.trim()) })
        }
        val (code, body) = requestRaw(
            fullUrl = "$base/auth/v1/signup",
            anonKey = anonKey,
            method = "POST",
            bodyText = payload.toString()
        )
        if (code !in 200..299) {
            throw ApiException(parseError(code, body))
        }
        val json = JSONObject(body)
        return if (json.has("access_token") && !json.isNull("access_token")) {
            SupabaseSignUpResult(session = parseSession(json, name.trim()), requiresEmailConfirmation = false)
        } else {
            SupabaseSignUpResult(session = null, requiresEmailConfirmation = true)
        }
    }

    fun refreshSession(rawUrl: String, anonKey: String, refreshToken: String): SupabaseSession {
        val base = normalizeBaseUrl(rawUrl)
        val payload = JSONObject().apply { put("refresh_token", refreshToken) }
        val (code, body) = requestRaw(
            fullUrl = "$base/auth/v1/token?grant_type=refresh_token",
            anonKey = anonKey,
            method = "POST",
            bodyText = payload.toString()
        )
        if (code !in 200..299) {
            throw ApiException("نشست کاربری منقضی شده است؛ لطفاً دوباره وارد شوید.")
        }
        return parseSession(JSONObject(body))
    }

    fun logout(rawUrl: String, anonKey: String, accessToken: String) {
        runCatching {
            val base = normalizeBaseUrl(rawUrl)
            requestRaw("$base/auth/v1/logout", anonKey, "POST", "{}", accessToken)
        }
    }

    private fun upsertRows(
        base: String,
        table: String,
        anonKey: String,
        accessToken: String,
        rows: JSONArray
    ) {
        if (rows.length() == 0) return
        val chunkSize = 100
        var i = 0
        while (i < rows.length()) {
            val end = minOf(i + chunkSize, rows.length())
            val chunk = JSONArray()
            for (j in i until end) chunk.put(rows.get(j))
            val (code, body) = requestRaw(
                fullUrl = "$base/rest/v1/$table?on_conflict=user_id,uuid",
                anonKey = anonKey,
                method = "POST",
                bodyText = chunk.toString(),
                bearerToken = accessToken,
                extraHeaders = mapOf("Prefer" to "resolution=merge-duplicates,return=minimal")
            )
            if (code !in 200..299) {
                throw ApiException(parseError(code, body))
            }
            i = end
        }
    }

    private fun pullRows(
        base: String,
        table: String,
        anonKey: String,
        accessToken: String,
        sinceMs: Long
    ): JSONArray {
        val result = JSONArray()
        val pageSize = 500
        var offset = 0
        while (true) {
            val filter = if (sinceMs > 0L) "updated_at=gt.$sinceMs&" else ""
            val url = "$base/rest/v1/$table?${filter}order=updated_at.asc&limit=$pageSize&offset=$offset"
            val (code, body) = requestRaw(
                fullUrl = url,
                anonKey = anonKey,
                method = "GET",
                bearerToken = accessToken
            )
            if (code !in 200..299) {
                throw ApiException(parseError(code, body))
            }
            val page = JSONArray(body)
            for (k in 0 until page.length()) result.put(page.get(k))
            if (page.length() < pageSize) break
            offset += pageSize
        }
        return result
    }

    fun pushFolders(rawUrl: String, anonKey: String, accessToken: String, userUid: String, folders: List<FolderEntity>) {
        if (folders.isEmpty()) return
        val base = normalizeBaseUrl(rawUrl)
        val arr = JSONArray()
        for (f in folders) {
            arr.put(JSONObject().apply {
                put("user_id", userUid)
                put("uuid", f.uuid)
                put("name", f.name)
                put("color_index", f.colorIndex)
                put("sort_order", f.sortOrder)
                put("is_deleted", f.isDeleted)
                put("created_at", f.createdAt)
                put("updated_at", f.updatedAt)
            })
        }
        upsertRows(base, "sarvak_folders", anonKey, accessToken, arr)
    }

    fun pullFolders(rawUrl: String, anonKey: String, accessToken: String, sinceMs: Long): List<FolderEntity> {
        val base = normalizeBaseUrl(rawUrl)
        val arr = pullRows(base, "sarvak_folders", anonKey, accessToken, sinceMs)
        val list = mutableListOf<FolderEntity>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                FolderEntity(
                    uuid = o.getString("uuid"),
                    name = o.optString("name", ""),
                    colorIndex = o.optInt("color_index", 0),
                    sortOrder = o.optInt("sort_order", 0),
                    isDeleted = o.optBoolean("is_deleted", false),
                    createdAt = o.optLong("created_at", System.currentTimeMillis()),
                    updatedAt = o.optLong("updated_at", System.currentTimeMillis()),
                    needsSync = false
                )
            )
        }
        return list
    }

    fun pushContacts(rawUrl: String, anonKey: String, accessToken: String, userUid: String, contacts: List<ContactEntity>) {
        if (contacts.isEmpty()) return
        val base = normalizeBaseUrl(rawUrl)
        val arr = JSONArray()
        for (c in contacts) {
            arr.put(JSONObject().apply {
                put("user_id", userUid)
                put("uuid", c.uuid)
                put("name", c.name)
                put("phone", c.phone)
                put("phone_normalized", c.phoneNormalized.ifBlank { PhoneUtils.normalizePhone(c.phone) })
                put("company", c.company)
                put("tags", c.tags)
                put("summary_note", c.summaryNote)
                put("is_pinned", c.isPinned)
                put("avatar_color", c.avatarColor)
                put("is_deleted", c.isDeleted)
                put("created_at", c.createdAt)
                put("updated_at", c.updatedAt)
            })
        }
        upsertRows(base, "sarvak_contacts", anonKey, accessToken, arr)
    }

    fun pullContacts(rawUrl: String, anonKey: String, accessToken: String, sinceMs: Long): List<ContactEntity> {
        val base = normalizeBaseUrl(rawUrl)
        val arr = pullRows(base, "sarvak_contacts", anonKey, accessToken, sinceMs)
        val list = mutableListOf<ContactEntity>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val phone = o.optString("phone", "")
            list.add(
                ContactEntity(
                    uuid = o.getString("uuid"),
                    name = o.optString("name", ""),
                    phone = phone,
                    phoneNormalized = o.optString("phone_normalized", "").ifBlank { PhoneUtils.normalizePhone(phone) },
                    company = o.optString("company", ""),
                    tags = o.optString("tags", ""),
                    summaryNote = o.optString("summary_note", ""),
                    isPinned = o.optBoolean("is_pinned", false),
                    avatarColor = o.optInt("avatar_color", 0),
                    isDeleted = o.optBoolean("is_deleted", false),
                    createdAt = o.optLong("created_at", System.currentTimeMillis()),
                    updatedAt = o.optLong("updated_at", System.currentTimeMillis()),
                    needsSync = false
                )
            )
        }
        return list
    }

    fun pushEntries(rawUrl: String, anonKey: String, accessToken: String, userUid: String, entries: List<EntryEntity>) {
        if (entries.isEmpty()) return
        val base = normalizeBaseUrl(rawUrl)
        val arr = JSONArray()
        for (e in entries) {
            arr.put(JSONObject().apply {
                put("user_id", userUid)
                put("uuid", e.uuid)
                put("contact_uuid", e.contactUuid)
                put("type", e.type.key)
                put("title", e.title)
                put("content", e.content)
                put("rich_json", e.richJson ?: JSONObject.NULL)
                put("folder_uuid", e.folderUuid ?: JSONObject.NULL)
                put("tags_csv", e.tagsCsv)
                put("is_pinned", e.isPinned)
                put("is_locked", e.isLocked)
                put("bg_color", e.bgColor)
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
                put("is_deleted", e.isDeleted)
                put("deleted_at", e.deletedAt ?: JSONObject.NULL)
                put("created_at", e.createdAt)
                put("updated_at", e.updatedAt)
            })
        }
        upsertRows(base, "sarvak_entries", anonKey, accessToken, arr)
    }

    fun pullEntries(rawUrl: String, anonKey: String, accessToken: String, sinceMs: Long): List<EntryEntity> {
        val base = normalizeBaseUrl(rawUrl)
        val arr = pullRows(base, "sarvak_entries", anonKey, accessToken, sinceMs)
        val list = mutableListOf<EntryEntity>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            fun optStr(k: String): String? = if (!o.has(k) || o.isNull(k)) null else o.optString(k, "").takeIf { it.isNotEmpty() }
            fun optLong(k: String): Long? = if (!o.has(k) || o.isNull(k)) null else o.optLong(k)
            fun optInt(k: String): Int? = if (!o.has(k) || o.isNull(k)) null else o.optInt(k)
            list.add(
                EntryEntity(
                    uuid = o.getString("uuid"),
                    contactUuid = o.optString("contact_uuid", "standalone-notes"),
                    type = EntryType.fromKey(o.optString("type", "note")),
                    title = o.optString("title", ""),
                    content = o.optString("content", ""),
                    richJson = optStr("rich_json"),
                    folderUuid = optStr("folder_uuid"),
                    tagsCsv = o.optString("tags_csv", ""),
                    isPinned = o.optBoolean("is_pinned", false),
                    isLocked = o.optBoolean("is_locked", false),
                    bgColor = o.optInt("bg_color", 0),
                    amount = optLong("amount"),
                    dueAt = optLong("due_at"),
                    isDone = o.optBoolean("is_done", false),
                    sentViaSms = o.optBoolean("sent_via_sms", false),
                    smsStatus = SmsStatus.fromKey(o.optString("sms_status", "none")),
                    smsSentAt = optLong("sms_sent_at"),
                    smsPhone = optStr("sms_phone"),
                    mediaType = optStr("media_type"),
                    mediaUuid = optStr("media_uuid"),
                    mediaName = optStr("media_name"),
                    mediaDurationMs = optInt("media_duration_ms"),
                    mediaUploaded = !o.isNull("media_uuid"),
                    isDeleted = o.optBoolean("is_deleted", false),
                    deletedAt = optLong("deleted_at"),
                    createdAt = o.optLong("created_at", System.currentTimeMillis()),
                    updatedAt = o.optLong("updated_at", System.currentTimeMillis()),
                    needsSync = false
                )
            )
        }
        return list
    }

    fun uploadMedia(
        rawUrl: String,
        anonKey: String,
        accessToken: String,
        userUid: String,
        mediaUuid: String,
        mediaType: String,
        file: File
    ): Boolean {
        if (!file.exists()) return false
        val base = normalizeBaseUrl(rawUrl)
        val ext = if (mediaType == "audio") "m4a" else "jpg"
        val mime = if (mediaType == "audio") "audio/mp4" else "image/jpeg"
        val objPath = "$userUid/$mediaUuid.$ext"
        val conn = (URL("$base/storage/v1/object/sarvak-media/$objPath").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 20000
            readTimeout = 45000
            setRequestProperty("apikey", anonKey.trim())
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Content-Type", mime)
            setRequestProperty("x-upsert", "true")
            setFixedLengthStreamingMode(file.length())
        }
        return try {
            FileInputStream(file).use { input ->
                conn.outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn.disconnect()
        }
    }

    fun downloadMedia(
        rawUrl: String,
        anonKey: String,
        accessToken: String,
        userUid: String,
        mediaUuid: String,
        mediaType: String,
        targetFile: File
    ): Boolean {
        val base = normalizeBaseUrl(rawUrl)
        val ext = if (mediaType == "audio") "m4a" else "jpg"
        val objPath = "$userUid/$mediaUuid.$ext"
        val conn = (URL("$base/storage/v1/object/authenticated/sarvak-media/$objPath").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 45000
            setRequestProperty("apikey", anonKey.trim())
            setRequestProperty("Authorization", "Bearer $accessToken")
        }
        return try {
            if (conn.responseCode !in 200..299) return false
            conn.inputStream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }
            targetFile.exists() && targetFile.length() > 0
        } catch (_: Exception) {
            false
        } finally {
            conn.disconnect()
        }
    }
}
