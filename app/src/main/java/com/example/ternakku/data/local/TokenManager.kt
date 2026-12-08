package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ternakku.data.model.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "ternakku_session")

/**
 * Menyimpan JWT dan identitas user secara persisten memakai DataStore Preferences.
 *
 * - Token dibaca oleh AuthInterceptor untuk header Authorization.
 * - [sessionExpired] dipancarkan ketika backend menolak token (401/403)
 *   supaya UI otomatis kembali ke halaman Login.
 */
class TokenManager(private val context: Context) {

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = stringPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
    }

    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpired: SharedFlow<Unit> = _sessionExpired.asSharedFlow()

    val tokenFlow: Flow<String?> = context.sessionDataStore.data.map { it[Keys.TOKEN] }
    val usernameFlow: Flow<String> = context.sessionDataStore.data.map {
        it[Keys.USERNAME] ?: "Pengguna"
    }

    suspend fun saveSession(session: Session) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.TOKEN] = session.token
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.USERNAME] = session.username
        }
    }

    suspend fun getToken(): String? = context.sessionDataStore.data.first()[Keys.TOKEN]

    suspend fun getSession(): Session? {
        val prefs = context.sessionDataStore.data.first()
        val token = prefs[Keys.TOKEN] ?: return null
        return Session(
            token = token,
            userId = prefs[Keys.USER_ID].orEmpty(),
            username = prefs[Keys.USERNAME] ?: "Pengguna"
        )
    }

    suspend fun hasSession(): Boolean = !getToken().isNullOrBlank()

    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }

    /** Dipanggil oleh SessionInterceptor ketika token ditolak backend. */
    fun notifySessionExpired() {
        _sessionExpired.tryEmit(Unit)
    }
}
