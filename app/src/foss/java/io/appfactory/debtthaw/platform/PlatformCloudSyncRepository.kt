package io.appfactory.debtthaw.platform

import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.domain.model.DebtThawBackupPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zero-network, 100% offline CloudSyncRepository stub for the FOSS flavor.
 */
class PlatformCloudSyncRepository : CloudSyncRepository {
    private val _syncStatus = MutableStateFlow(CloudSyncStatus(isCloudSyncSupported = false))
    override val syncStatus: StateFlow<CloudSyncStatus> = _syncStatus.asStateFlow()

    override suspend fun syncNow(
        uid: String,
        payload: DebtThawBackupPayload,
        preferences: UserPreferences,
    ): Result<CloudSyncResult> =
        Result.failure(UnsupportedOperationException("Cloud sync is not included in the FOSS build."))

    override suspend fun restoreLatest(uid: String): Result<DebtThawBackupPayload?> =
        Result.failure(UnsupportedOperationException("Cloud sync is not included in the FOSS build."))

    override suspend fun deleteCloudUserData(uid: String): Result<Unit> = Result.success(Unit)

    override suspend fun resetLocalSyncState() {
        _syncStatus.value = CloudSyncStatus(isCloudSyncSupported = false)
    }
}
