package io.appfactory.debtthaw.platform

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import io.appfactory.debtthaw.BuildConfig

internal object PlayFirebaseEnv {
    const val DEFAULT_TENANT_ID = "debt-thaw-68ldq"
    const val DEFAULT_DATABASE_ID = "debt-thaw"

    fun isRobolectricHost(): Boolean = android.os.Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    fun configuredTenantId(): String = BuildConfig.FIREBASE_TENANT_ID.trim().ifEmpty { DEFAULT_TENANT_ID }

    fun configuredFirestoreDatabaseId(): String =
        BuildConfig.FIRESTORE_DATABASE_ID.trim().ifEmpty { DEFAULT_DATABASE_ID }

    fun isFirebaseInitialized(context: Context): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    fun resolveWebClientId(context: Context): String {
        if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()) return BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (resId != 0) context.getString(resId).trim() else ""
    }

    fun tenantAuth(): FirebaseAuth = FirebaseAuth.getInstance().apply {
        val tid = configuredTenantId()
        if (tenantId != tid) {
            setTenantId(tid)
        }
    }

    fun isolatedFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), configuredFirestoreDatabaseId())

    fun unwrapActivity(context: Context?): Activity? {
        var current = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return current as? Activity
    }

    suspend fun requestGoogleCredential(context: Context, activity: Activity): GoogleIdTokenCredential {
        val webClientId = resolveWebClientId(context)
        require(webClientId.isNotBlank()) { "Google Sign-In client ID is not configured." }
        val googleIdOption =
            GetGoogleIdOption
                .Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
        val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
        val response = CredentialManager.create(activity).getCredential(activity, request)
        return GoogleIdTokenCredential.createFrom(response.credential.data)
    }

    fun FirebaseUser.toUserSnapshot(defaultName: String? = null, defaultEmail: String? = null): FirebaseUserSnapshot {
        val usesGoogle = providerData.any { it.providerId == GoogleAuthProvider.PROVIDER_ID }
        val providerKind = if (usesGoogle) AuthProviderKind.GOOGLE else AuthProviderKind.EMAIL
        val resolvedEmail = email?.takeIf { it.isNotBlank() } ?: defaultEmail.orEmpty()
        val resolvedName =
            displayName?.takeIf { it.isNotBlank() }
                ?: defaultName?.takeIf { it.isNotBlank() }
                ?: resolvedEmail.substringBefore("@").ifBlank { "DebtThaw Member" }
        return FirebaseUserSnapshot(
            uid = uid,
            displayName = resolvedName,
            email = resolvedEmail,
            providerKind = providerKind,
            lastSignInMs = metadata?.lastSignInTimestamp ?: 0L,
        )
    }
}
