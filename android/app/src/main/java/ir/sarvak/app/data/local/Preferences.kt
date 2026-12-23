package ir.sarvak.app.data.local

import android.content.Context
import ir.sarvak.app.data.model.NotesSortOrder
import ir.sarvak.app.data.model.NotesViewMode
import ir.sarvak.app.data.model.ThemeMode
import ir.sarvak.app.data.model.UserProfile
import java.security.MessageDigest
import java.util.UUID

class Preferences(context: Context) {
    private val prefs = context.getSharedPreferences("sarvak_prefs", Context.MODE_PRIVATE)

    var serverUrl: String
        get() = prefs.getString("server_url", "")?.trim() ?: ""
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

    var lastSyncTime: Long
        get() = prefs.getLong("last_sync_time", 0L)
        set(value) = prefs.edit().putLong("last_sync_time", value).apply()

    var autoSync: Boolean
        get() = prefs.getBoolean("auto_sync", true)
        set(value) = prefs.edit().putBoolean("auto_sync", value).apply()

    var themeMode: ThemeMode
        get() = ThemeMode.fromKey(prefs.getString("theme_mode", ThemeMode.SYSTEM.key))
        set(value) = prefs.edit().putString("theme_mode", value.key).apply()

    var notesViewMode: NotesViewMode
        get() = NotesViewMode.fromKey(prefs.getString("notes_view_mode", NotesViewMode.LIST.key))
        set(value) = prefs.edit().putString("notes_view_mode", value.key).apply()

    var notesSortOrder: NotesSortOrder
        get() = NotesSortOrder.fromKey(prefs.getString("notes_sort_order", NotesSortOrder.UPDATED_DESC.key))
        set(value) = prefs.edit().putString("notes_sort_order", value.key).apply()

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

    val isLoggedIn: Boolean
        get() = serverUrl.isNotEmpty() && authToken.isNotEmpty()

    fun saveSession(user: UserProfile, token: String) {
        prefs.edit()
            .putString("auth_token", token)
            .putLong("user_id", user.id)
            .putString("user_name", user.name)
            .putString("user_email", user.email)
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

    fun userProfile(): UserProfile = UserProfile(userId, userName, userEmail)
}
