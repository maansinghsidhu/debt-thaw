package io.appfactory.debtthaw.platform

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable

@Serializable
enum class AuthProviderKind {
    GOOGLE,
    EMAIL,
    LOCAL_PREVIEW,
    FOSS_LOCAL,
}

sealed interface AccountState {
    data object SignedOut : AccountState

    data class SignedIn(
        val uid: String,
        val displayName: String,
        val email: String,
        val provider: String,
        val providerKind: AuthProviderKind = AuthProviderKind.GOOGLE,
        val isPreviewSession: Boolean = false,
    ) : AccountState
}

data class AuthCapabilities(
    val isCloudAuthSupported: Boolean,
    val isEmailAuthSupported: Boolean,
    val isLiveFirebaseConfigured: Boolean,
    val providerLabel: String,
)

sealed interface DeleteAccountResult {
    data object Success : DeleteAccountResult

    data class RequiresRecentLogin(val providerKind: AuthProviderKind, val email: String, val message: String) :
        DeleteAccountResult

    data class Failure(val message: String) : DeleteAccountResult
}

/**
 * Optional Google OAuth + Email/Password Firebase Auth abstraction.
 * Never blocks offline-first launch; `foss` operates 100% locally without network auth,
 * and `play` uses Credential Manager + Firebase Auth (isolated tenant) with local preview fallback.
 */
interface AccountAuthRepository {
    val accountState: StateFlow<AccountState>
    val capabilities: AuthCapabilities

    suspend fun signInWithGoogle(activity: Activity? = null): Result<AccountState.SignedIn>

    suspend fun signInWithEmail(email: String, password: String): Result<AccountState.SignedIn>

    suspend fun createAccountWithEmail(
        displayName: String,
        email: String,
        password: String,
    ): Result<AccountState.SignedIn>

    suspend fun sendPasswordReset(email: String): Result<Unit>

    suspend fun reauthenticateWithGoogle(activity: Activity? = null): Result<Unit>

    suspend fun reauthenticateWithEmail(password: String): Result<Unit>

    suspend fun signOut()

    suspend fun deleteAccount(beforeAuthDelete: suspend (uid: String) -> Result<Unit>): DeleteAccountResult
}
