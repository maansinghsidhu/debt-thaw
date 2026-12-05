package io.appfactory.debtthaw.platform

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException

private val Context.previewAccountDataStore by preferencesDataStore(
    name = "play_preview_account",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

internal class PlayPreviewAccountStore(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.previewAccountDataStore)

    private object Keys {
        val uid = stringPreferencesKey("uid")
        val displayName = stringPreferencesKey("display_name")
        val email = stringPreferencesKey("email")
        val provider = stringPreferencesKey("provider")
        val providerKind = stringPreferencesKey("provider_kind")
        val lastSignInMs = longPreferencesKey("last_sign_in_ms")
    }

    suspend fun saveSession(
        displayName: String,
        email: String,
        providerKind: AuthProviderKind,
        timestampMs: Long,
    ): AccountState.SignedIn {
        val uid = "preview-${email.lowercase().hashCode().toUInt()}"
        val providerLabel =
            when (providerKind) {
                AuthProviderKind.GOOGLE -> "Google (Local Preview)"
                AuthProviderKind.EMAIL -> "Email (Local Preview)"
                AuthProviderKind.LOCAL_PREVIEW -> "Cloud Preview"
                AuthProviderKind.FOSS_LOCAL -> "Local"
            }
        dataStore.edit { prefs ->
            prefs[Keys.uid] = uid
            prefs[Keys.displayName] = displayName
            prefs[Keys.email] = email
            prefs[Keys.provider] = providerLabel
            prefs[Keys.providerKind] = providerKind.name
            prefs[Keys.lastSignInMs] = timestampMs
        }
        return AccountState.SignedIn(
            uid = uid,
            displayName = displayName,
            email = email,
            provider = providerLabel,
            providerKind = providerKind,
            isPreviewSession = true,
        )
    }

    suspend fun touchLastSignIn(timestampMs: Long) {
        dataStore.edit { prefs ->
            prefs[Keys.lastSignInMs] = timestampMs
        }
    }

    suspend fun readSavedAccount(): AccountState.SignedIn? {
        val prefs =
            try {
                dataStore.data
                    .catch { err ->
                        if (err is IOException) emit(emptyPreferences()) else throw err
                    }.first()
            } catch (e: CancellationException) {
                throw e
            } catch (_: IOException) {
                return null
            }
        val uid = prefs[Keys.uid] ?: return null
        val displayName = prefs[Keys.displayName] ?: return null
        val email = prefs[Keys.email].orEmpty()
        val provider = prefs[Keys.provider] ?: "Cloud Preview"
        val kind =
            runCatching { AuthProviderKind.valueOf(prefs[Keys.providerKind] ?: AuthProviderKind.LOCAL_PREVIEW.name) }
                .getOrDefault(AuthProviderKind.LOCAL_PREVIEW)
        return AccountState.SignedIn(
            uid = uid,
            displayName = displayName,
            email = email,
            provider = provider,
            providerKind = kind,
            isPreviewSession = true,
        )
    }

    suspend fun clear() {
        try {
            dataStore.edit { it.clear() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            // Best-effort clear of preview session
        }
    }
}
