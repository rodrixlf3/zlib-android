package com.rodrixlf3.zlibandroid.data.session

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.rodrixlf3.zlibandroid.data.remote.Session

class SessionStore(context: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    fun save(domain: String, session: Session) {
        prefs.edit()
            .putString(KEY_DOMAIN, domain)
            .putString(KEY_USER_ID, session.userId)
            .putString(KEY_USER_KEY, session.userKey)
            .apply()
    }

    fun load(): StoredSession? {
        val domain = prefs.getString(KEY_DOMAIN, null) ?: return null
        val userId = prefs.getString(KEY_USER_ID, null) ?: return null
        val userKey = prefs.getString(KEY_USER_KEY, null) ?: return null
        return StoredSession(domain, Session(userId, userKey))
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "zlib_session"
        private const val KEY_DOMAIN = "domain"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_KEY = "user_key"
    }
}

data class StoredSession(
    val domain: String,
    val session: Session,
)
