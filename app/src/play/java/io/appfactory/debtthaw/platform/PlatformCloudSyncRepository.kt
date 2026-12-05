package io.appfactory.debtthaw.platform

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.domain.engine.ExportFormatter
import io.appfactory.debtthaw.domain.model.DebtThawBackupPayload
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

private val Context.previewCloudSyncStore by preferencesDataStore(
    name = "play_preview_cloud_sync",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/**
 * Play-flavor Cloud Sync repository strictly bound to Named Firestore Database
 * `BuildConfig.FIRESTORE_DATABASE_ID` (`debt-thaw`). Falls back to DataStore preview
 * storage when `google-services.json` is absent in CI.
 */
class PlatformCloudSyncRepository internal constructor(
    context: Context,
    private val gateway: PlayFirestoreGateway,
    private val previewDataStore: DataStore<Preferences> = context.applicationContext.previewCloudSyncStore,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    private val nowMs: () -> Long = System::currentTimeMillis,
) : CloudSyncRepository {
    constructor(context: Context) : this(
        context = context,
        gateway = LivePlayFirestoreGateway(context.applicationContext),
    )

    private object PreviewKeys {
        val updatedAtMs = longPreferencesKey("updated_at_ms")
        val itemCount = intPreferencesKey("item_count")
        val payloadJson = stringPreferencesKey("payload_json")
    }

    private val _syncStatus = MutableStateFlow(CloudSyncStatus(isCloudSyncSupported = true))
    override val syncStatus: StateFlow<CloudSyncStatus> = _syncStatus.asStateFlow()

    init {
        scope.launch {
            val prefs =
                try {
                    previewDataStore.data
                        .catch { err ->
                            if (err is IOException) emit(emptyPreferences()) else throw err
                        }.first()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: IOException) {
                    emptyPreferences()
                }
            val ts = prefs[PreviewKeys.updatedAtMs]
            val count = prefs[PreviewKeys.itemCount] ?: 0
            if (ts != null) {
                _syncStatus.value =
                    _syncStatus.value.copy(
                        lastSyncedEpochMillis = ts,
                        lastSyncedItemCount = count,
                    )
            }
        }
    }

    override suspend fun syncNow(
        uid: String,
        payload: DebtThawBackupPayload,
        preferences: UserPreferences,
    ): Result<CloudSyncResult> {
        val json = ExportFormatter.encodeBackupJson(payload)
        if (json.length > MAX_BACKUP_BYTES) {
            return Result.failure(IllegalArgumentException("Ledger backup exceeds 512 KB cloud limit."))
        }
        val timestamp = nowMs()
        val itemCount = payload.debts.size
        _syncStatus.value = _syncStatus.value.copy(isSyncing = true, errorMessage = null)

        return try {
            if (gateway.isReady() && !uid.startsWith("preview-")) {
                gateway.writeBackupAndPreferences(
                    uid = uid,
                    updatedAtMs = timestamp,
                    payloadJson = json,
                    itemCount = itemCount,
                    preferencesMap = buildPrefsMap(preferences),
                )
            }
            previewDataStore.edit {
                it[PreviewKeys.updatedAtMs] = timestamp
                it[PreviewKeys.itemCount] = itemCount
                it[PreviewKeys.payloadJson] = json
            }
            _syncStatus.value =
                CloudSyncStatus(
                    isCloudSyncSupported = true,
                    isSyncing = false,
                    lastSyncedEpochMillis = timestamp,
                    lastSyncedItemCount = itemCount,
                    errorMessage = null,
                )
            Result.success(CloudSyncResult(timestamp, itemCount))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendly = PlayAuthErrorMapper.map(e)
            _syncStatus.value = _syncStatus.value.copy(isSyncing = false, errorMessage = friendly)
            Result.failure(IllegalStateException(friendly, e))
        }
    }

    override suspend fun restoreLatest(uid: String): Result<DebtThawBackupPayload?> {
        _syncStatus.value = _syncStatus.value.copy(isSyncing = true, errorMessage = null)
        return try {
            val docJson =
                if (gateway.isReady() && !uid.startsWith("preview-")) {
                    gateway.readLatestBackup(uid)?.also { doc ->
                        _syncStatus.value =
                            _syncStatus.value.copy(
                                lastSyncedEpochMillis = doc.updatedAtMs,
                                lastSyncedItemCount = doc.itemCount,
                            )
                    }?.payloadJson
                } else {
                    previewDataStore.data
                        .catch { err ->
                            if (err is IOException) emit(emptyPreferences()) else throw err
                        }.first()[PreviewKeys.payloadJson]
                }
            val payload = docJson?.let { ExportFormatter.decodeBackupJson(it) }
            _syncStatus.value = _syncStatus.value.copy(isSyncing = false, errorMessage = null)
            Result.success(payload)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendly = PlayAuthErrorMapper.map(e)
            _syncStatus.value = _syncStatus.value.copy(isSyncing = false, errorMessage = friendly)
            Result.failure(IllegalStateException(friendly, e))
        }
    }

    override suspend fun deleteCloudUserData(uid: String): Result<Unit> = try {
        if (gateway.isReady() && !uid.startsWith("preview-")) {
            gateway.deleteUserDocuments(uid)
        }
        resetLocalSyncState()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(IllegalStateException(PlayAuthErrorMapper.map(e), e))
    }

    override suspend fun resetLocalSyncState() {
        try {
            previewDataStore.edit { it.clear() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            // Best-effort clear of local preview sync state
        }
        _syncStatus.value = CloudSyncStatus(isCloudSyncSupported = true)
    }

    private fun buildPrefsMap(prefs: UserPreferences): Map<String, Any> = mapOf(
        "selectedStrategy" to prefs.selectedStrategy.name,
        "extraMonthlyCents" to prefs.extraMonthlyCents,
        "biweeklyBoostEnabled" to prefs.biweeklyBoostEnabled,
        "themeMode" to prefs.themeMode.name,
        "dynamicColorEnabled" to prefs.dynamicColorEnabled,
        "hapticsEnabled" to prefs.hapticsEnabled,
    )

    private companion object {
        const val MAX_BACKUP_BYTES = 524_288
    }
}
