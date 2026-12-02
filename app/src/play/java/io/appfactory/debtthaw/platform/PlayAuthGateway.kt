package io.appfactory.debtthaw.platform

import android.app.Activity

internal data class FirebaseUserSnapshot(
    val uid: String,
    val displayName: String,
    val email: String,
    val providerKind: AuthProviderKind,
    val lastSignInMs: Long,
)

internal interface PlayAuthGateway {
    fun isFirebaseReady(): Boolean

    fun isGoogleSignInReady(): Boolean

    fun currentUser(): FirebaseUserSnapshot?

    suspend fun reloadCurrentUser(): FirebaseUserSnapshot?

    suspend fun signInWithGoogle(activity: Activity): FirebaseUserSnapshot

    suspend fun authenticateWithEmail(
        displayName: String,
        email: String,
        password: String,
        isCreateAccount: Boolean,
    ): FirebaseUserSnapshot

    suspend fun sendPasswordReset(email: String)

    suspend fun reauthenticate(activity: Activity?, password: String?)

    suspend fun signOut()

    suspend fun deleteCurrentUser()
}
