package io.appfactory.debtthaw.platform

import android.app.Activity
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException

internal class FakePlayAuthGateway : PlayAuthGateway {
    var firebaseReady = true
    var googleReady = true
    var signedInUser: FirebaseUserSnapshot? = null
    var lastEmailAuthCreate: Boolean? = null
    var lastDisplayName: String? = null
    val passwordResetEmails = mutableListOf<String>()
    var reauthCount = 0
    var signOutCount = 0
    var deleteUserCalls = 0
    var throwRecentLoginOnDelete = false
    var nextUserLastSignInMs = 1_000_000L

    override fun isFirebaseReady(): Boolean = firebaseReady

    override fun isGoogleSignInReady(): Boolean = googleReady

    override fun currentUser(): FirebaseUserSnapshot? = signedInUser

    override suspend fun reloadCurrentUser(): FirebaseUserSnapshot? = signedInUser

    override suspend fun signInWithGoogle(activity: Activity): FirebaseUserSnapshot {
        val user =
            FirebaseUserSnapshot(
                uid = "uid-google-1",
                displayName = "Google Tester",
                email = "google@debtthaw.app",
                providerKind = AuthProviderKind.GOOGLE,
                lastSignInMs = nextUserLastSignInMs,
            )
        signedInUser = user
        return user
    }

    override suspend fun authenticateWithEmail(
        displayName: String,
        email: String,
        password: String,
        isCreateAccount: Boolean,
    ): FirebaseUserSnapshot {
        lastEmailAuthCreate = isCreateAccount
        lastDisplayName = displayName
        val resolvedName = displayName.ifBlank { email.substringBefore("@") }
        val user =
            FirebaseUserSnapshot(
                uid = "uid-email-1",
                displayName = resolvedName,
                email = email,
                providerKind = AuthProviderKind.EMAIL,
                lastSignInMs = nextUserLastSignInMs,
            )
        signedInUser = user
        return user
    }

    override suspend fun sendPasswordReset(email: String) {
        passwordResetEmails += email
    }

    override suspend fun reauthenticate(activity: Activity?, password: String?) {
        reauthCount += 1
        signedInUser = signedInUser?.copy(lastSignInMs = nextUserLastSignInMs)
    }

    override suspend fun signOut() {
        signOutCount += 1
        signedInUser = null
    }

    override suspend fun deleteCurrentUser() {
        if (throwRecentLoginOnDelete) {
            throw FirebaseAuthRecentLoginRequiredException(
                "ERROR_REQUIRES_RECENT_LOGIN",
                "Recent authentication required.",
            )
        }
        deleteUserCalls += 1
        signedInUser = null
    }
}

internal class FakePlayFirestoreGateway : PlayFirestoreGateway {
    var ready = true
    val storedBackups = mutableMapOf<String, FirestoreBackupDocument>()
    val storedPreferences = mutableMapOf<String, Map<String, Any>>()
    val deletedUids = mutableListOf<String>()

    override fun isReady(): Boolean = ready

    override suspend fun writeBackupAndPreferences(
        uid: String,
        updatedAtMs: Long,
        payloadJson: String,
        itemCount: Int,
        preferencesMap: Map<String, Any>,
    ) {
        storedBackups[uid] =
            FirestoreBackupDocument(
                updatedAtMs = updatedAtMs,
                payloadJson = payloadJson,
                itemCount = itemCount,
            )
        storedPreferences[uid] = preferencesMap
    }

    override suspend fun readLatestBackup(uid: String): FirestoreBackupDocument? = storedBackups[uid]

    override suspend fun deleteUserDocuments(uid: String) {
        storedBackups.remove(uid)
        storedPreferences.remove(uid)
        deletedUids += uid
    }
}
