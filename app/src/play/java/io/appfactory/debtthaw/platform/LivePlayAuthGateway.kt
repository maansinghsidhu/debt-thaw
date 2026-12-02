package io.appfactory.debtthaw.platform

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.userProfileChangeRequest
import io.appfactory.debtthaw.platform.PlayFirebaseEnv.toUserSnapshot
import kotlinx.coroutines.tasks.await

internal class LivePlayAuthGateway(private val context: Context) : PlayAuthGateway {
    override fun isFirebaseReady(): Boolean = PlayFirebaseEnv.isFirebaseInitialized(context)

    override fun isGoogleSignInReady(): Boolean =
        isFirebaseReady() && PlayFirebaseEnv.resolveWebClientId(context).isNotBlank()

    override fun currentUser(): FirebaseUserSnapshot? =
        if (!isFirebaseReady()) null else PlayFirebaseEnv.tenantAuth().currentUser?.toUserSnapshot()

    override suspend fun reloadCurrentUser(): FirebaseUserSnapshot? {
        if (!isFirebaseReady()) return null
        val user = PlayFirebaseEnv.tenantAuth().currentUser ?: return null
        user.reload().await()
        return user.toUserSnapshot()
    }

    override suspend fun signInWithGoogle(activity: Activity): FirebaseUserSnapshot {
        val googleCred = PlayFirebaseEnv.requestGoogleCredential(context, activity)
        val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
        val authResult = PlayFirebaseEnv.tenantAuth().signInWithCredential(firebaseCred).await()
        val user = checkNotNull(authResult.user) { "Firebase Auth returned null user." }
        return user.toUserSnapshot(fallbackName = googleCred.displayName, fallbackEmail = googleCred.id)
    }

    override suspend fun authenticateWithEmail(
        displayName: String,
        email: String,
        password: String,
        isCreateAccount: Boolean,
    ): FirebaseUserSnapshot {
        val auth = PlayFirebaseEnv.tenantAuth()
        val result =
            if (isCreateAccount) {
                auth.createUserWithEmailAndPassword(email, password).await()
            } else {
                auth.signInWithEmailAndPassword(email, password).await()
            }
        val user = checkNotNull(result.user) { "Firebase Auth returned null user." }
        if (isCreateAccount && displayName.isNotBlank()) {
            val profileUpdate = userProfileChangeRequest { this.displayName = displayName.trim() }
            user.updateProfile(profileUpdate).await()
        }
        return user.toUserSnapshot(fallbackName = displayName.ifBlank { null }, fallbackEmail = email)
    }

    override suspend fun sendPasswordReset(email: String) {
        PlayFirebaseEnv.tenantAuth().sendPasswordResetEmail(email).await()
    }

    override suspend fun reauthenticate(activity: Activity?, password: String?) {
        val user = checkNotNull(PlayFirebaseEnv.tenantAuth().currentUser) { "No signed-in account." }
        val cred =
            if (activity != null && password == null) {
                val googleCred = PlayFirebaseEnv.requestGoogleCredential(context, activity)
                GoogleAuthProvider.getCredential(googleCred.idToken, null)
            } else {
                val email = checkNotNull(user.email?.takeIf { it.isNotBlank() }) { "Account email unavailable." }
                EmailAuthProvider.getCredential(email, password.orEmpty())
            }
        user.reauthenticate(cred).await()
    }

    override suspend fun signOut() {
        if (isFirebaseReady()) {
            PlayFirebaseEnv.tenantAuth().signOut()
        }
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    override suspend fun deleteCurrentUser() {
        val user = checkNotNull(PlayFirebaseEnv.tenantAuth().currentUser) { "No signed-in account." }
        user.delete().await()
    }
}
