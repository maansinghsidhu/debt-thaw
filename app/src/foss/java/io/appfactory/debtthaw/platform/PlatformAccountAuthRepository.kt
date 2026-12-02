package io.appfactory.debtthaw.platform

import android.app.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zero-GMS, zero-Firebase, 100% offline account repository for F-Droid & GitHub Releases.
 */
class PlatformAccountAuthRepository : AccountAuthRepository {
    private val _accountState = MutableStateFlow<AccountState>(AccountState.SignedOut)
    override val accountState: StateFlow<AccountState> = _accountState.asStateFlow()
    override val capabilities: AuthCapabilities =
        AuthCapabilities(
            isCloudAuthSupported = false,
            isEmailAuthSupported = false,
            isLiveFirebaseConfigured = false,
            providerLabel = "100% Offline (FOSS)",
        )

    override suspend fun signInWithGoogle(activity: Activity?): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException("Cloud accounts are disabled in the FOSS build."))

    override suspend fun signInWithEmail(email: String, password: String): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException("Cloud accounts are disabled in the FOSS build."))

    override suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn> =
        Result.failure(UnsupportedOperationException("Cloud accounts are disabled in the FOSS build."))

    override suspend fun sendPasswordReset(email: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Cloud accounts are disabled in the FOSS build."))

    override suspend fun reauthenticateWithGoogle(activity: Activity?): Result<Unit> =
        Result.failure(UnsupportedOperationException("Cloud accounts are disabled in the FOSS build."))

    override suspend fun reauthenticateWithEmail(password: String): Result<Unit> =
        Result.failure(UnsupportedOperationException("Cloud accounts are disabled in the FOSS build."))

    override suspend fun signOut() {
        _accountState.value = AccountState.SignedOut
    }

    override suspend fun deleteAccount(beforeAuthDelete: suspend (uid: String) -> Result<Unit>): DeleteAccountResult {
        _accountState.value = AccountState.SignedOut
        return DeleteAccountResult.Success
    }
}
