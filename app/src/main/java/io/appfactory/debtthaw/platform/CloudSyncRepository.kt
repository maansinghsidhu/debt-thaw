package io.appfactory.debtthaw.platform

import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.domain.model.DebtThawBackupPayload
import kotlinx.coroutines.flow.StateFlow

data class CloudSyncStatus(
    val isCloudSyncSupported: Boolean = false,
    val isSyncing: Boolean = false,
    val lastSyncedEpochMillis: Long? = null,
    val lastSyncedItemCount: Int = 0,
    val errorMessage: String? = null,
)

data class CloudSyncResult(
    val syncedAtEpochMillis: Long,
    val itemCount: Int,
)

/**
 * Optional Cloud Sync abstraction.
 * `foss` provides a 100% offline local-only implementation.
 * `play` binds strictly to Named Firestore Database `BuildConfig.FIRESTORE_DATABASE_ID` (`debt-thaw`).
 */
interface CloudSyncRepository {
    val syncStatus: StateFlow<CloudSyncStatus>

    suspend fun syncNow(
        uid: String,
        payload: DebtThawBackupPayload,
        preferences: UserPreferences,
    ): Result<CloudSyncResult>

    suspend fun restoreLatest(uid: String): Result<DebtThawBackupPayload?>

    suspend fun deleteCloudUserData(uid: String): Result<Unit>

    suspend fun resetLocalSyncState()
}
