package ir.sarvak.app.data.remote

import ir.sarvak.app.data.model.ContactEntity
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.SmsStatus
import ir.sarvak.app.data.model.UserProfile
import ir.sarvak.app.util.PhoneUtils
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class AuthResponse(val user: UserProfile, val token: String)

data class SyncResponse(
    val serverTime: Long,
    val pushedContacts: Int,
    val pushedEntries: Int,
    val contacts: List<ContactEntity>,
    val entries: List<EntryEntity>
)

class ApiException(message: String) : Exception(message)

class ApiClient {

    private fun buildUrl(baseUrl: String, action: String): String {
        val clean = baseUrl.trim().trimEnd('/')
        return when {
            clean.endsWith("api.php") -> "$clean?action=$action"
            else -> "$clean/api.php?action=$action"
        }
    }

    private fun request(
        baseUrl: String,
        action: String,
        method: String = "GET",
        body: JSONObject? = null,
        token: String? = null
    ): JSONObject {
        val urlStr = buildUrl(baseUrl, action)
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 25000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            if (!token.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("X-Sarvak-Token", token)
            }
            if (body != null && method != "GET") {
                doOutput = true
            }
        }
        try {
            if (body != null && method != "GET") {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(body.toString())
                    writer.flush()
                }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
            val text = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            val json = try {
                JSONObject(text)
            } catch (_: Exception) {
                throw ApiException("پاسخ سرور معتبر نبود (کد $code). آدرس سرور را بررسی کنید.")
            }
            if (code !in 200..299 || !json.optBoolean("ok", false)) {
                throw ApiException(json.optString("error", "خطا در ارتباط با سرور (کد $code)"))
            }
            return json
        } finally {
            conn.disconnect()
        }
    }

    fun ping(baseUrl: String): Long {
        val json = request(baseUrl, "ping", "GET")
        return json.optLong("server_time", System.currentTimeMillis())
    }

    fun login(baseUrl: String, email: String, password: String): AuthResponse {
        val body = JSONObject().apply {
            put("email", email.trim())
            put("password", password)
            put("device_name", "android-${android.os.Build.MODEL}")
        }
        val json = request(baseUrl, "login", "POST", body)
        val u = json.getJSONObject("user")
        return AuthResponse(
            user = UserProfile(u.optLong("id"), u.optString("name"), u.optString("email")),
            token = json.getString("token")
        )
    }

    fun register(baseUrl: String, name: String, email: String, password: String): AuthResponse {
        val body = JSONObject().apply {
            put("name", name.trim())
            put("email", email.trim())
            put("password", password)
            put("device_name", "android-${android.os.Build.MODEL}")
        }
        val json = request(baseUrl, "register", "POST", body)
        val u = json.getJSONObject("user")
        return AuthResponse(
            user = UserProfile(u.optLong("id"), u.optString("name"), u.optString("email")),
            token = json.getString("token")
        )
    }

    fun logout(baseUrl: String, token: String) {
        try {
            request(baseUrl, "logout", "POST", JSONObject(), token)
        } catch (_: Exception) {
        }
    }

    fun sync(
        baseUrl: String,
        token: String,
        since: Long,
        contacts: List<ContactEntity>,
        entries: List<EntryEntity>
    ): SyncResponse {
        val cArr = JSONArray()
        for (c in contacts) {
            cArr.put(
                JSONObject().apply {
                    put("uuid", c.uuid)
                    put("name", c.name)
                    put("phone", c.phone)
                    put("company", c.company)
                    put("tags", c.tags)
                    put("summary_note", c.summaryNote)
                    put("is_pinned", c.isPinned)
                    put("avatar_color", c.avatarColor)
                    put("is_deleted", c.isDeleted)
                    put("created_at", c.createdAt)
                    put("updated_at", c.updatedAt)
                }
            )
        }
        val eArr = JSONArray()
        for (e in entries) {
            eArr.put(
                JSONObject().apply {
                    put("uuid", e.uuid)
                    put("contact_uuid", e.contactUuid)
                    put("type", e.type.key)
                    put("content", e.content)
                    if (e.amount != null) put("amount", e.amount) else put("amount", JSONObject.NULL)
                    if (e.dueAt != null) put("due_at", e.dueAt) else put("due_at", JSONObject.NULL)
                    put("is_done", e.isDone)
                    put("sent_via_sms", e.sentViaSms)
                    put("sms_status", e.smsStatus.key)
                    if (e.smsSentAt != null) put("sms_sent_at", e.smsSentAt) else put("sms_sent_at", JSONObject.NULL)
                    if (e.smsPhone != null) put("sms_phone", e.smsPhone) else put("sms_phone", JSONObject.NULL)
                    put("is_deleted", e.isDeleted)
                    put("created_at", e.createdAt)
                    put("updated_at", e.updatedAt)
                }
            )
        }
        val body = JSONObject().apply {
            put("since", since)
            put("contacts", cArr)
            put("entries", eArr)
        }
        val json = request(baseUrl, "sync", "POST", body, token)
        val pulledContacts = mutableListOf<ContactEntity>()
        val rcArr = json.optJSONArray("contacts") ?: JSONArray()
        for (i in 0 until rcArr.length()) {
            val o = rcArr.getJSONObject(i)
            val phone = o.optString("phone", "")
            pulledContacts.add(
                ContactEntity(
                    uuid = o.getString("uuid"),
                    name = o.optString("name", "مخاطب"),
                    phone = phone,
                    phoneNormalized = PhoneUtils.normalizePhone(phone),
                    company = o.optString("company", ""),
                    tags = o.optString("tags", ""),
                    summaryNote = o.optString("summary_note", ""),
                    isPinned = o.optBoolean("is_pinned", false),
                    avatarColor = o.optInt("avatar_color", 0),
                    isDeleted = o.optBoolean("is_deleted", false),
                    createdAt = o.optLong("created_at", 0L),
                    updatedAt = o.optLong("updated_at", 0L),
                    needsSync = false
                )
            )
        }
        val pulledEntries = mutableListOf<EntryEntity>()
        val reArr = json.optJSONArray("entries") ?: JSONArray()
        for (i in 0 until reArr.length()) {
            val o = reArr.getJSONObject(i)
            pulledEntries.add(
                EntryEntity(
                    uuid = o.getString("uuid"),
                    contactUuid = o.getString("contact_uuid"),
                    type = EntryType.fromKey(o.optString("type", "note")),
                    content = o.optString("content", ""),
                    amount = if (o.isNull("amount")) null else o.optLong("amount"),
                    dueAt = if (o.isNull("due_at")) null else o.optLong("due_at"),
                    isDone = o.optBoolean("is_done", false),
                    sentViaSms = o.optBoolean("sent_via_sms", false),
                    smsStatus = SmsStatus.fromKey(o.optString("sms_status", "none")),
                    smsSentAt = if (o.isNull("sms_sent_at")) null else o.optLong("sms_sent_at"),
                    smsPhone = if (o.isNull("sms_phone")) null else o.optString("sms_phone"),
                    isDeleted = o.optBoolean("is_deleted", false),
                    createdAt = o.optLong("created_at", 0L),
                    updatedAt = o.optLong("updated_at", 0L),
                    needsSync = false
                )
            )
        }
        return SyncResponse(
            serverTime = json.optLong("server_time", System.currentTimeMillis()),
            pushedContacts = json.optInt("pushed_contacts", 0),
            pushedEntries = json.optInt("pushed_entries", 0),
            contacts = pulledContacts,
            entries = pulledEntries
        )
    }
}
