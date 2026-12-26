package ir.sarvak.app.data.local

import android.content.Context
import ir.sarvak.app.data.model.CheckedSortMode
import ir.sarvak.app.data.model.CloudProvider
import ir.sarvak.app.data.model.MathResultsMode
import ir.sarvak.app.data.model.NoteStartStyle
import ir.sarvak.app.data.model.NoteTextSize
import ir.sarvak.app.data.model.NotesSortOrder
import ir.sarvak.app.data.model.NotesViewMode
import ir.sarvak.app.data.model.ThemeMode
import ir.sarvak.app.data.model.UserProfile
import java.security.MessageDigest
import java.util.UUID

/** آدرس سرور پیش‌فرض تا کاربر چیزی تایپ نکند. */
const val DEFAULT_SERVER_URL = "https://servak.yaldaroshd.com"

class Preferences(context: Context) {
    private val prefs = context.getSharedPreferences("sarvak_prefs", Context.MODE_PRIVATE)

    var cloudProvider: CloudProvider
        get() = CloudProvider.fromKey(
            prefs.getString("cloud_provider", null)
                // نصب تازه روی سرور سروک است؛ کاربر قدیمی Supabase همان‌جا می‌ماند
                ?: if (supabaseAccessToken.isNotEmpty()) CloudProvider.SUPABASE.key else CloudProvider.PHP_HOST.key
        )
        set(value) = prefs.edit().putString("cloud_provider", value.key).apply()

    /** صفحه‌ی اولین اجرا یک بار نمایش داده می‌شود. */
    var onboardingDone: Boolean
        get() = prefs.getBoolean("onboarding_done", false)
        set(value) = prefs.edit().putBoolean("onboarding_done", value).apply()

    /** آخرین تماس یا پیامکی که از داخل سروک شروع شده؛ فقط روی همین گوشی. */
    var contactTouches: Map<String, Long>
        get() = prefs.getString("contact_touches", "").orEmpty().split(';').mapNotNull { row ->
            row.substringAfterLast('=', "").toLongOrNull()?.let { row.substringBeforeLast('=') to it }
        }.toMap()
        set(value) = prefs.edit().putString(
            "contact_touches",
            value.entries.sortedByDescending { it.value }.take(30).joinToString(";") { "${it.key}=${it.value}" }
        ).apply()

    /** پیام‌رسانی که برای هر نفر انتخاب شده؛ فقط روی همین گوشی. */
    var chatChoices: Map<String, String>
        get() = prefs.getString("chat_choices", "").orEmpty().split(';').filter { '=' in it }
            .associate { it.substringBefore('=') to it.substringAfter('=') }
        set(value) = prefs.edit().putString("chat_choices", value.entries.joinToString(";") { "${it.key}=${it.value}" }).apply()

    // ---------- PHP Host Settings ----------
    var serverUrl: String
        get() = prefs.getString("server_url", "")?.trim().orEmpty().ifEmpty { DEFAULT_SERVER_URL }
        set(value) = prefs.edit().putString("server_url", value.trim().trimEnd('/')).apply()

    var authToken: String
        get() = prefs.getString("auth_token", "") ?: ""
        set(value) = prefs.edit().putString("auth_token", value).apply()

    var userId: Long
        get() = prefs.getLong("user_id", 0L)
        set(value) = prefs.edit().putLong("user_id", value).apply()

    var userName: String
        get() = prefs.getString("user_name", "") ?: ""
        set(value) = prefs.edit().putString("user_name", value).apply()

    var userEmail: String
        get() = prefs.getString("user_email", "") ?: ""
        set(value) = prefs.edit().putString("user_email", value).apply()

    // ---------- Supabase Free Cloud Settings ----------
    var supabaseUrl: String
        get() = prefs.getString("supabase_url", "")?.trim() ?: ""
        set(value) = prefs.edit().putString("supabase_url", value.trim().trimEnd('/')).apply()

    var supabaseAnonKey: String
        get() = prefs.getString("supabase_anon_key", "")?.trim() ?: ""
        set(value) = prefs.edit().putString("supabase_anon_key", value.trim()).apply()

    var supabaseAccessToken: String
        get() = prefs.getString("supabase_access_token", "") ?: ""
        set(value) = prefs.edit().putString("supabase_access_token", value).apply()

    var supabaseRefreshToken: String
        get() = prefs.getString("supabase_refresh_token", "") ?: ""
        set(value) = prefs.edit().putString("supabase_refresh_token", value).apply()

    var supabaseUserUid: String
        get() = prefs.getString("supabase_user_uid", "") ?: ""
        set(value) = prefs.edit().putString("supabase_user_uid", value).apply()

    var supabaseUserName: String
        get() = prefs.getString("supabase_user_name", "") ?: ""
        set(value) = prefs.edit().putString("supabase_user_name", value).apply()

    var supabaseUserEmail: String
        get() = prefs.getString("supabase_user_email", "") ?: ""
        set(value) = prefs.edit().putString("supabase_user_email", value).apply()

    var supabaseExpiresAt: Long
        get() = prefs.getLong("supabase_expires_at", 0L)
        set(value) = prefs.edit().putLong("supabase_expires_at", value).apply()

    var supabaseLastSyncTime: Long
        get() = prefs.getLong("supabase_last_sync_time", 0L)
        set(value) = prefs.edit().putLong("supabase_last_sync_time", value).apply()

    var lastSyncTime: Long
        get() = if (cloudProvider == CloudProvider.SUPABASE) supabaseLastSyncTime else prefs.getLong("last_sync_time", 0L)
        set(value) {
            if (cloudProvider == CloudProvider.SUPABASE) {
                supabaseLastSyncTime = value
            } else {
                prefs.edit().putLong("last_sync_time", value).apply()
            }
        }

    var autoSync: Boolean
        get() = prefs.getBoolean("auto_sync", true)
        set(value) = prefs.edit().putBoolean("auto_sync", value).apply()

    /** پرسیدن دلیل واریز و برداشت با رسیدن پیامک بانک. */
    var bankSms: Boolean
        get() = prefs.getBoolean("bank_sms", false)
        set(value) = prefs.edit().putBoolean("bank_sms", value).apply()

    /** صدای کوتاه هنگام فرستادن و ثبت. */
    var sendSound: Boolean
        get() = prefs.getBoolean("send_sound", true)
        set(value) = prefs.edit().putBoolean("send_sound", value).apply()

    /** متن همیشگی پیامک‌ها، فقط آن‌هایی که کاربر عوض کرده است. */
    var smsTexts: String
        get() = prefs.getString("sms_texts", null) ?: "{}"
        set(value) = prefs.edit().putString("sms_texts", value).apply()

    /** با این فرد صمیمی نوشته می‌شود یا رسمی. */
    fun isFriendly(contactUuid: String): Boolean = contactUuid in prefs.getStringSet("sms_friendly", emptySet()).orEmpty()
    fun setFriendly(contactUuid: String, on: Boolean) {
        val all = prefs.getStringSet("sms_friendly", emptySet()).orEmpty()
        prefs.edit().putStringSet("sms_friendly", if (on) all + contactUuid else all - contactUuid).apply()
    }

    /** چند ثانیه بعد از پیامک بانک پرسیده شود. */
    var bankWait: Int
        get() = prefs.getInt("bank_wait", 10)
        set(value) = prefs.edit().putInt("bank_wait", value).apply()

    /** حساب‌ها و انواع هزینه و درآمد. */
    var moneySetup: String
        get() = prefs.getString("money_setup", null).orEmpty()
        set(value) = prefs.edit().putString("money_setup", value).apply()

    /** اعلان باز کردن صفحه‌ی فرد بعد از تماس. */
    var callNotice: Boolean
        get() = prefs.getBoolean("call_notice", false)
        set(value) = prefs.edit().putBoolean("call_notice", value).apply()

    /** شناسه‌ی آخرین تماسی که برایش اعلان بررسی شد، تا یک تماس دو بار خبر ندهد. */
    var lastCallId: Long
        get() = prefs.getLong("last_call_id", -1L)
        set(value) = prefs.edit().putLong("last_call_id", value).apply()

    /** در زمان جلسه، اقدام یا هدف گوشی زنگ بزند؛ خاموش یعنی فقط اعلان. */
    var ringOnTime: Boolean
        get() = prefs.getBoolean("ring_on_time", true)
        set(value) = prefs.edit().putBoolean("ring_on_time", value).apply()

    var themeMode: ThemeMode
        get() = ThemeMode.fromKey(prefs.getString("theme_mode", ThemeMode.SYSTEM.key))
        set(value) = prefs.edit().putString("theme_mode", value.key).apply()

    var notesViewMode: NotesViewMode
        get() = NotesViewMode.fromKey(prefs.getString("notes_view_mode", NotesViewMode.GROUPED_DATE.key))
        set(value) = prefs.edit().putString("notes_view_mode", value.key).apply()

    var notesSortOrder: NotesSortOrder
        get() = NotesSortOrder.fromKey(prefs.getString("notes_sort_order", NotesSortOrder.UPDATED_DESC.key))
        set(value) = prefs.edit().putString("notes_sort_order", value.key).apply()

    var noteStartStyle: NoteStartStyle
        get() = NoteStartStyle.fromKey(prefs.getString("note_start_style", NoteStartStyle.TITLE.key))
        set(value) = prefs.edit().putString("note_start_style", value.key).apply()

    var checkedSortMode: CheckedSortMode
        get() = CheckedSortMode.fromKey(prefs.getString("checked_sort_mode", CheckedSortMode.MANUAL.key))
        set(value) = prefs.edit().putString("checked_sort_mode", value.key).apply()

    var mathResultsMode: MathResultsMode
        get() = MathResultsMode.fromKey(prefs.getString("math_results_mode", MathResultsMode.SUGGEST.key))
        set(value) = prefs.edit().putString("math_results_mode", value.key).apply()

    var noteTextSize: NoteTextSize
        get() = NoteTextSize.fromKey(prefs.getString("note_text_size", NoteTextSize.NORMAL.key))
        set(value) = prefs.edit().putString("note_text_size", value.key).apply()

    var autoSaveNotes: Boolean
        get() = prefs.getBoolean("auto_save_notes", true)
        set(value) = prefs.edit().putBoolean("auto_save_notes", value).apply()

    var customContactCategories: List<ir.sarvak.app.data.model.CustomContactCategory>
        get() {
            val raw = prefs.getString("custom_contact_categories", null) ?: return emptyList()
            return runCatching {
                val arr = org.json.JSONArray(raw)
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val k = o.optString("key", "").trim()
                        val l = o.optString("label", "").trim()
                        if (k.isNotEmpty() && l.isNotEmpty()) {
                            add(ir.sarvak.app.data.model.CustomContactCategory(k, l, o.optInt("color", 0)))
                        }
                    }
                }
            }.getOrDefault(emptyList())
        }
        set(value) {
            val arr = org.json.JSONArray()
            for (c in value) {
                arr.put(org.json.JSONObject().apply {
                    put("key", c.key)
                    put("label", c.label)
                    put("color", c.colorIndex)
                })
            }
            prefs.edit().putString("custom_contact_categories", arr.toString()).apply()
        }

    var biometricEnabled: Boolean
        get() = prefs.getBoolean("biometric_enabled", true)
        set(value) = prefs.edit().putBoolean("biometric_enabled", value).apply()

    val hasPin: Boolean
        get() = !prefs.getString("lock_pin_hash", null).isNullOrEmpty()

    fun setPin(pin: String) {
        val salt = prefs.getString("lock_pin_salt", null) ?: UUID.randomUUID().toString().also {
            prefs.edit().putString("lock_pin_salt", it).apply()
        }
        prefs.edit().putString("lock_pin_hash", hashPin(pin, salt)).apply()
    }

    fun clearPin() {
        prefs.edit().remove("lock_pin_hash").remove("lock_pin_salt").apply()
    }

    fun verifyPin(pin: String): Boolean {
        val stored = prefs.getString("lock_pin_hash", null) ?: return false
        val salt = prefs.getString("lock_pin_salt", "") ?: ""
        return stored == hashPin(pin, salt)
    }

    private fun hashPin(pin: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest("$salt:$pin".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    val isPhpLoggedIn: Boolean
        get() = serverUrl.isNotEmpty() && authToken.isNotEmpty()

    val isSupabaseLoggedIn: Boolean
        get() = supabaseUrl.isNotEmpty() && supabaseAnonKey.isNotEmpty() &&
            supabaseAccessToken.isNotEmpty() && supabaseUserUid.isNotEmpty()

    val isLoggedIn: Boolean
        get() = when (cloudProvider) {
            CloudProvider.SUPABASE -> isSupabaseLoggedIn
            CloudProvider.PHP_HOST -> isPhpLoggedIn
        }

    fun activeEndpointLabel(): String = when (cloudProvider) {
        CloudProvider.SUPABASE -> supabaseUrl
        CloudProvider.PHP_HOST -> serverUrl
    }

    fun saveSession(user: UserProfile, token: String) {
        prefs.edit()
            .putString("auth_token", token)
            .putLong("user_id", user.id)
            .putString("user_name", user.name)
            .putString("user_email", user.email)
            .apply()
    }

    fun saveSupabaseSession(
        uid: String,
        name: String,
        email: String,
        accessToken: String,
        refreshToken: String,
        expiresAtMs: Long
    ) {
        prefs.edit()
            .putString("supabase_user_uid", uid)
            .putString("supabase_user_name", name)
            .putString("supabase_user_email", email)
            .putString("supabase_access_token", accessToken)
            .putString("supabase_refresh_token", refreshToken)
            .putLong("supabase_expires_at", expiresAtMs)
            .apply()
    }

    fun clearSession() {
        prefs.edit()
            .remove("auth_token")
            .remove("user_id")
            .remove("user_name")
            .remove("user_email")
            .apply()
    }

    fun clearSupabaseSession() {
        prefs.edit()
            .remove("supabase_user_uid")
            .remove("supabase_user_name")
            .remove("supabase_user_email")
            .remove("supabase_access_token")
            .remove("supabase_refresh_token")
            .remove("supabase_expires_at")
            .apply()
    }

    fun wasPermissionRequested(permission: String): Boolean =
        prefs.getBoolean("perm_req_$permission", false)

    fun markPermissionRequested(permission: String) {
        prefs.edit().putBoolean("perm_req_$permission", true).apply()
    }

    fun userProfile(): UserProfile = when (cloudProvider) {
        CloudProvider.SUPABASE -> UserProfile(0L, supabaseUserName, supabaseUserEmail)
        CloudProvider.PHP_HOST -> UserProfile(userId, userName, userEmail)
    }
}
