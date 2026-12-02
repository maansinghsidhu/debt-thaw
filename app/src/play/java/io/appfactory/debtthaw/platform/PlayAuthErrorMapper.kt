package io.appfactory.debtthaw.platform

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

internal object PlayAuthErrorMapper {
    fun map(error: Throwable): String = when (error) {
        is GetCredentialCancellationException -> "Google sign-in was cancelled."
        is NoCredentialException -> "No Google account found on this device. Try Email & Password instead."
        is GetCredentialException -> "Could not complete Google sign-in. Check Play Services and try again."
        is GoogleIdTokenParsingException -> "Google credential could not be verified. Please try again."
        is FirebaseAuthRecentLoginRequiredException ->
            "For your security, please verify your sign-in before completing this action."
        is FirebaseAuthWeakPasswordException -> "Password must be at least 6 characters."
        is FirebaseAuthInvalidCredentialsException -> "Invalid email or password. Please check and try again."
        is FirebaseAuthInvalidUserException -> "No account found with that email address."
        is FirebaseAuthUserCollisionException -> "An account with this email already exists. Try signing in."
        is FirebaseNetworkException -> "You appear to be offline. Connect to the internet and try again."
        is FirebaseTooManyRequestsException -> "Too many attempts right now. Please wait a moment and try again."
        is FirebaseAuthException -> mapAuthErrorCode(error.errorCode)
        is FirebaseFirestoreException -> mapFirestoreCode(error.code)
        is IllegalArgumentException -> error.message ?: "Please check your input and try again."
        else -> "Unable to complete request right now. Please try again."
    }

    private fun mapAuthErrorCode(code: String): String = when (code) {
        "ERROR_REQUIRES_RECENT_LOGIN" -> "Please sign in again to verify your identity."
        "ERROR_USER_DISABLED" -> "This account has been disabled."
        "ERROR_EMAIL_ALREADY_IN_USE" -> "An account with this email already exists. Try signing in."
        "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> "Incorrect email or password."
        "ERROR_INVALID_EMAIL" -> "Please enter a valid email address."
        "ERROR_USER_NOT_FOUND" -> "No account found with that email address."
        "ERROR_NETWORK_REQUEST_FAILED" -> "Network unavailable. Check your connection and try again."
        "ERROR_OPERATION_NOT_ALLOWED" -> "This sign-in method is not currently enabled."
        else -> "Authentication could not be completed. Please try again."
    }

    private fun mapFirestoreCode(code: FirebaseFirestoreException.Code): String = when (code) {
        FirebaseFirestoreException.Code.UNAVAILABLE -> "Cloud sync is temporarily unavailable offline."
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> "Sync permission denied. Please sign in again."
        FirebaseFirestoreException.Code.UNAUTHENTICATED -> "Session expired. Please sign in again."
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> "Cloud sync timed out. Please try again."
        else -> "Cloud sync could not be completed. Your local data remains safe."
    }
}
