package io.appfactory.debtthaw.platform

import android.app.Activity
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.appfactory.debtthaw.BuildConfig
import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.DebtThawBackupPayload
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.nio.file.Files

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class PlayFirebaseIsolationTest {
    @Test
    fun buildConfig_enforcesIsolatedFirebaseTenantAndFirestoreDatabase() {
        assertEquals("debt-thaw-68ldq", BuildConfig.FIREBASE_TENANT_ID)
        assertEquals("debt-thaw", BuildConfig.FIRESTORE_DATABASE_ID)
    }

    @Test
    fun authRepository_googleEmailCreateResetAndSignOut_delegateToGateway() = runTest {
        val gateway = FakePlayAuthGateway()
        val repo = createAuthRepository(gateway)
        advanceUntilIdle()

        val activity = Robolectric.buildActivity(Activity::class.java).get()
        val googleResult = repo.signInWithGoogle(activity)
        assertTrue(googleResult.isSuccess)
        val googleUser = googleResult.getOrThrow()
        assertEquals(AuthProviderKind.GOOGLE, googleUser.providerKind)
        assertFalse(googleUser.isPreviewSession)
        assertEquals(googleUser, repo.accountState.value)

        repo.signOut()
        assertEquals(1, gateway.signOutCount)
        assertEquals(AccountState.SignedOut, repo.accountState.value)

        val createResult = repo.createAccountWithEmail("Alex", "alex@debtthaw.app", "secret123")
        assertTrue(createResult.isSuccess)
        assertEquals(true, gateway.lastEmailAuthCreate)
        assertEquals("Alex", gateway.lastDisplayName)
        assertEquals(AuthProviderKind.EMAIL, createResult.getOrThrow().providerKind)

        val signInResult = repo.signInWithEmail("alex@debtthaw.app", "secret123")
        assertTrue(signInResult.isSuccess)
        assertEquals(false, gateway.lastEmailAuthCreate)
        assertEquals(signInResult.getOrThrow(), repo.accountState.value)

        val resetResult = repo.sendPasswordReset("alex@debtthaw.app")
        assertTrue(resetResult.isSuccess)
        assertEquals(listOf("alex@debtthaw.app"), gateway.passwordResetEmails)

        repo.signOut()
        assertEquals(2, gateway.signOutCount)
        assertEquals(AccountState.SignedOut, repo.accountState.value)
    }

    @Test
    fun authRepository_deleteAccount_staleLogin_requiresRecentLoginWithoutWipingCloud() = runTest {
        val now = 1_000_000L
        val gateway =
            FakePlayAuthGateway().apply {
                signedInUser =
                    FirebaseUserSnapshot(
                        uid = "uid-stale-1",
                        displayName = "Alex",
                        email = "alex@debtthaw.app",
                        providerKind = AuthProviderKind.EMAIL,
                        lastSignInMs = now - (5 * 60 * 1000L),
                    )
            }
        val repo = createAuthRepository(gateway = gateway, nowMs = { now })
        advanceUntilIdle()

        var beforeAuthDeleteCalled = false
        val result =
            repo.deleteAccount {
                beforeAuthDeleteCalled = true
                Result.success(Unit)
            }

        assertTrue(result is DeleteAccountResult.RequiresRecentLogin)
        assertFalse(beforeAuthDeleteCalled)
        assertEquals(0, gateway.deleteUserCalls)
    }

    @Test
    fun authRepository_deleteAccount_recentLoginException_returnsRequiresRecentLogin() = runTest {
        val now = 1_000_000L
        val gateway =
            FakePlayAuthGateway().apply {
                throwRecentLoginOnDelete = true
                signedInUser =
                    FirebaseUserSnapshot(
                        uid = "uid-recent-err",
                        displayName = "Alex",
                        email = "alex@debtthaw.app",
                        providerKind = AuthProviderKind.GOOGLE,
                        lastSignInMs = now - 10_000L,
                    )
            }
        val repo = createAuthRepository(gateway = gateway, nowMs = { now })
        advanceUntilIdle()

        val result = repo.deleteAccount { Result.success(Unit) }

        assertTrue(result is DeleteAccountResult.RequiresRecentLogin)
        assertEquals(0, gateway.deleteUserCalls)
    }

    @Test
    fun authRepository_deleteAccount_freshLogin_deletesCloudDataThenAuthUserAndSignsOut() = runTest {
        val now = 1_000_000L
        val gateway =
            FakePlayAuthGateway().apply {
                signedInUser =
                    FirebaseUserSnapshot(
                        uid = "uid-fresh-1",
                        displayName = "Alex",
                        email = "alex@debtthaw.app",
                        providerKind = AuthProviderKind.EMAIL,
                        lastSignInMs = now - 30_000L,
                    )
            }
        val repo = createAuthRepository(gateway = gateway, nowMs = { now })
        advanceUntilIdle()

        var cleanedUid: String? = null
        val result =
            repo.deleteAccount { uid ->
                cleanedUid = uid
                Result.success(Unit)
            }

        assertEquals(DeleteAccountResult.Success, result)
        assertEquals("uid-fresh-1", cleanedUid)
        assertEquals(1, gateway.deleteUserCalls)
        assertEquals(AccountState.SignedOut, repo.accountState.value)
    }

    @Test
    fun cloudSyncRepository_syncRestoreAndDelete_delegateToIsolatedGateway() = runTest {
        val gateway = FakePlayFirestoreGateway()
        val syncTime = 5_555_000L
        val repo = createSyncRepository(gateway = gateway, nowMs = { syncTime })
        advanceUntilIdle()

        val payload =
            DebtThawBackupPayload(
                schemaVersion = 1,
                exportedAtEpochMillis = syncTime,
                debts =
                listOf(
                    DebtItem(
                        id = 1L,
                        name = "Sapphire Card",
                        category = DebtCategory.CREDIT_CARD,
                        originalBalanceCents = 300_000L,
                        currentBalanceCents = 250_000L,
                        aprBasisPoints = 1999,
                        minimumPaymentCents = 10_000L,
                    ),
                ),
                payments = emptyList(),
                windfalls = emptyList(),
            )
        val prefs =
            UserPreferences(
                selectedStrategy = PayoffStrategy.SNOWBALL,
                extraMonthlyCents = 15_000L,
                biweeklyBoostEnabled = true,
                dynamicColorEnabled = true,
                themeMode = ThemeMode.DARK,
                hapticsEnabled = false,
            )

        val syncResult = repo.syncNow(uid = "uid-play-1", payload = payload, preferences = prefs)
        assertEquals(Result.success(CloudSyncResult(syncTime, 1)), syncResult)
        assertEquals(1, gateway.storedBackups["uid-play-1"]?.itemCount)
        assertEquals(
            PayoffStrategy.SNOWBALL.name,
            gateway.storedPreferences["uid-play-1"]?.get("selectedStrategy"),
        )
        assertEquals(syncTime, repo.syncStatus.value.lastSyncedEpochMillis)
        assertEquals(1, repo.syncStatus.value.lastSyncedItemCount)

        val restoredResult = repo.restoreLatest("uid-play-1")
        assertEquals(Result.success(payload), restoredResult)

        val deleteResult = repo.deleteCloudUserData("uid-play-1")
        assertTrue(deleteResult.isSuccess)
        assertTrue("uid-play-1" in gateway.deletedUids)
        assertNull(gateway.storedBackups["uid-play-1"])
        assertEquals(CloudSyncStatus(isCloudSyncSupported = true), repo.syncStatus.value)
    }

    private fun TestScope.createAuthRepository(
        gateway: FakePlayAuthGateway,
        nowMs: () -> Long = { 1_000_000L },
    ): PlatformAccountAuthRepository {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(Files.createTempDirectory("ds_play_auth").toFile(), "preview_auth.preferences_pb")
            }
        return PlatformAccountAuthRepository(
            context = RuntimeEnvironment.getApplication(),
            gateway = gateway,
            previewStore = PlayPreviewAccountStore(dataStore),
            scope = backgroundScope,
            nowMs = nowMs,
        )
    }

    private fun TestScope.createSyncRepository(
        gateway: FakePlayFirestoreGateway,
        nowMs: () -> Long = { 2_000_000L },
    ): PlatformCloudSyncRepository {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(Files.createTempDirectory("ds_play_sync").toFile(), "preview_sync.preferences_pb")
            }
        return PlatformCloudSyncRepository(
            context = RuntimeEnvironment.getApplication(),
            gateway = gateway,
            previewDataStore = dataStore,
            scope = backgroundScope,
            nowMs = nowMs,
        )
    }
}
