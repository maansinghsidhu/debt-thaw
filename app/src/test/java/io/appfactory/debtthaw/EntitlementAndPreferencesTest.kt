package io.appfactory.debtthaw

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.appfactory.debtthaw.data.preferences.UserPreferences
import io.appfactory.debtthaw.data.preferences.UserPreferencesRepository
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.ThemeMode
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.EntitlementSource
import io.appfactory.debtthaw.platform.LocalPreviewEntitlementRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

@OptIn(ExperimentalCoroutinesApi::class)
class EntitlementAndPreferencesTest {
    @Test
    fun entitlementRepository_defaultsToFree_andPersistsProUpgradeAndDowngrade() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(scope = backgroundScope) {
                    File(Files.createTempDirectory("ds_entitlement").toFile(), "entitlements.preferences_pb")
                }

            val initialRepo = LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
            advanceUntilIdle()
            assertEquals(AppTier.FREE, initialRepo.tier.value)
            assertEquals(EntitlementSource.DEFAULT_FREE, initialRepo.source.value)

            initialRepo.setPreviewTier(AppTier.PRO)
            assertEquals(AppTier.PRO, initialRepo.tier.value)
            assertEquals(EntitlementSource.LOCAL_PREVIEW_UNLOCK, initialRepo.source.value)

            val freshRepoAfterUpgrade =
                LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
            advanceUntilIdle()
            assertEquals(AppTier.PRO, freshRepoAfterUpgrade.tier.value)
            assertEquals(EntitlementSource.LOCAL_PREVIEW_UNLOCK, freshRepoAfterUpgrade.source.value)

            freshRepoAfterUpgrade.setPreviewTier(AppTier.FREE)
            assertEquals(AppTier.FREE, freshRepoAfterUpgrade.tier.value)
            assertEquals(EntitlementSource.DEFAULT_FREE, freshRepoAfterUpgrade.source.value)

            val freshRepoAfterDowngrade =
                LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
            advanceUntilIdle()
            assertEquals(AppTier.FREE, freshRepoAfterDowngrade.tier.value)
            assertEquals(EntitlementSource.DEFAULT_FREE, freshRepoAfterDowngrade.source.value)
        }

    @Test
    fun userPreferencesRepository_defaultsAndPersistsAllSettings() =
        runTest {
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
}
