package io.appfactory.debtthaw

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.data.preferences.UserPreferencesRepository
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.ThemeMode
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.BillingPlanOption
import io.appfactory.debtthaw.platform.EntitlementSource
import io.appfactory.debtthaw.platform.LocalPreviewEntitlementRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class EntitlementAndPreferencesTest {
    @Test
    fun entitlementRepository_defaultsToFree_andPersistsProUpgradeAndDowngrade() = runTest {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(Files.createTempDirectory("ds_entitlement").toFile(), "entitlements.preferences_pb")
            }

        val initialRepo = LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
        initialRepo.refreshEntitlements()
        assertEquals(AppTier.FREE, initialRepo.tier.value)
        assertEquals(EntitlementSource.DEFAULT_FREE, initialRepo.source.value)

        initialRepo.setPreviewTier(AppTier.PRO)
        assertEquals(AppTier.PRO, initialRepo.tier.value)
        assertEquals(EntitlementSource.LOCAL_PREVIEW_UNLOCK, initialRepo.source.value)

        val freshRepoAfterUpgrade =
            LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
        freshRepoAfterUpgrade.refreshEntitlements()
        assertEquals(AppTier.PRO, freshRepoAfterUpgrade.tier.value)
        assertEquals(EntitlementSource.LOCAL_PREVIEW_UNLOCK, freshRepoAfterUpgrade.source.value)

        freshRepoAfterUpgrade.setPreviewTier(AppTier.FREE)
        assertEquals(AppTier.FREE, freshRepoAfterUpgrade.tier.value)
        assertEquals(EntitlementSource.DEFAULT_FREE, freshRepoAfterUpgrade.source.value)

        val freshRepoAfterDowngrade =
            LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
        freshRepoAfterDowngrade.refreshEntitlements()
        assertEquals(AppTier.FREE, freshRepoAfterDowngrade.tier.value)
        assertEquals(EntitlementSource.DEFAULT_FREE, freshRepoAfterDowngrade.source.value)
    }

    @Test
    fun entitlementRepository_selectPlanUpgradeAndRestore_persistsAcrossInstances() = runTest {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(Files.createTempDirectory("ds_entitlement_plans").toFile(), "plans.preferences_pb")
            }

        val repo = LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
        repo.refreshEntitlements()
        assertEquals(BillingPlanOption.YEARLY, repo.selectedPlan.value)
        assertEquals(Result.success(AppTier.FREE), repo.restorePurchases())

        repo.selectPlan(BillingPlanOption.LIFETIME)
        assertEquals(BillingPlanOption.LIFETIME, repo.selectedPlan.value)

        val upgradeResult = repo.purchaseOrPreviewUpgrade(BillingPlanOption.MONTHLY)
        assertEquals(Result.success(AppTier.PRO), upgradeResult)
        assertEquals(BillingPlanOption.MONTHLY, repo.selectedPlan.value)
        assertEquals(AppTier.PRO, repo.tier.value)
        assertEquals(EntitlementSource.LOCAL_PREVIEW_UNLOCK, repo.source.value)

        val restoredRepo = LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
        val restored = restoredRepo.restorePurchases()
        assertEquals(Result.success(AppTier.PRO), restored)
        assertEquals(AppTier.PRO, restoredRepo.tier.value)
        assertEquals(BillingPlanOption.MONTHLY, restoredRepo.selectedPlan.value)
    }

    @Test
    fun userPreferencesRepository_defaultsAndPersistsAllSettings() = runTest {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(Files.createTempDirectory("ds_prefs").toFile(), "prefs.preferences_pb")
            }
        val repo = UserPreferencesRepository(dataStore)

        assertEquals(UserPreferences(), repo.preferences.first())

        repo.setStrategy(PayoffStrategy.SNOWBALL)
        repo.setExtraMonthlyCents(25_000L)
        repo.setBiweeklyBoostEnabled(true)
        repo.setThemeMode(ThemeMode.DARK)
        repo.setDynamicColorEnabled(true)
        repo.setOnboardingCompleted(true)

        val updated = repo.preferences.first()
        assertEquals(PayoffStrategy.SNOWBALL, updated.selectedStrategy)
        assertEquals(25_000L, updated.extraMonthlyCents)
        assertTrue(updated.biweeklyBoostEnabled)
        assertEquals(ThemeMode.DARK, updated.themeMode)
        assertTrue(updated.dynamicColorEnabled)
        assertTrue(updated.onboardingCompleted)

        repo.setExtraMonthlyCents(-1_000L)
        repo.setBiweeklyBoostEnabled(false)
        val clamped = repo.preferences.first()
        assertEquals(0L, clamped.extraMonthlyCents)
        assertFalse(clamped.biweeklyBoostEnabled)
    }

    @Test
    fun userPreferencesRepository_setHapticsAndApplySyncedPreferences_persistsAndClamps() = runTest {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(Files.createTempDirectory("ds_prefs_sync").toFile(), "prefs_sync.preferences_pb")
            }
        val repo = UserPreferencesRepository(dataStore)

        assertTrue(repo.preferences.first().hapticsEnabled)
        repo.setHapticsEnabled(false)
        assertFalse(repo.preferences.first().hapticsEnabled)

        repo.setOnboardingCompleted(true)
        repo.applySyncedPreferences(
            UserPreferences(
                selectedStrategy = PayoffStrategy.CUSTOM,
                extraMonthlyCents = 42_000L,
                biweeklyBoostEnabled = true,
                themeMode = ThemeMode.LIGHT,
                dynamicColorEnabled = true,
                hapticsEnabled = true,
            ),
        )

        val synced = repo.preferences.first()
        assertEquals(PayoffStrategy.CUSTOM, synced.selectedStrategy)
        assertEquals(42_000L, synced.extraMonthlyCents)
        assertTrue(synced.biweeklyBoostEnabled)
        assertEquals(ThemeMode.LIGHT, synced.themeMode)
        assertTrue(synced.dynamicColorEnabled)
        assertTrue(synced.hapticsEnabled)
        assertTrue(synced.onboardingCompleted)

        repo.applySyncedPreferences(
            UserPreferences(
                selectedStrategy = PayoffStrategy.SNOWBALL,
                extraMonthlyCents = -500L,
                biweeklyBoostEnabled = false,
                themeMode = ThemeMode.DARK,
                dynamicColorEnabled = false,
                hapticsEnabled = false,
            ),
        )

        val clamped = repo.preferences.first()
        assertEquals(PayoffStrategy.SNOWBALL, clamped.selectedStrategy)
        assertEquals(0L, clamped.extraMonthlyCents)
        assertFalse(clamped.biweeklyBoostEnabled)
        assertEquals(ThemeMode.DARK, clamped.themeMode)
        assertFalse(clamped.dynamicColorEnabled)
        assertFalse(clamped.hapticsEnabled)
        assertTrue(clamped.onboardingCompleted)
    }
}
