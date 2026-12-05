package io.appfactory.debtthaw.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.userPrefsDataStore by preferencesDataStore(
    name = "debt_thaw_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

data class UserPreferences(
    val selectedStrategy: PayoffStrategy = PayoffStrategy.AVALANCHE,
    val extraMonthlyCents: Long = 0L,
    val biweeklyBoostEnabled: Boolean = false,
    val dynamicColorEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val hapticsEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
)

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.userPrefsDataStore)

    private object Keys {
        val strategy = stringPreferencesKey("selected_strategy")
        val extraMonthlyCents = longPreferencesKey("extra_monthly_cents")
        val biweeklyBoost = booleanPreferencesKey("biweekly_boost_enabled")
        val dynamicColor = booleanPreferencesKey("dynamic_color_enabled")
        val themeMode = stringPreferencesKey("theme_mode")
        val hapticsEnabled = booleanPreferencesKey("haptics_enabled")
        val onboardingCompleted = booleanPreferencesKey("onboarding_completed")
    }

    val preferences: Flow<UserPreferences> =
        dataStore.data
            .catch { err ->
                if (err is IOException) emit(emptyPreferences()) else throw err
            }.map { prefs ->
                val strategy =
                    runCatching {
                        PayoffStrategy.valueOf(prefs[Keys.strategy] ?: PayoffStrategy.AVALANCHE.name)
                    }.getOrDefault(PayoffStrategy.AVALANCHE)
                val themeMode =
                    runCatching {
                        ThemeMode.valueOf(prefs[Keys.themeMode] ?: ThemeMode.SYSTEM.name)
                    }.getOrDefault(ThemeMode.SYSTEM)
                UserPreferences(
                    selectedStrategy = strategy,
                    extraMonthlyCents = (prefs[Keys.extraMonthlyCents] ?: 0L).coerceAtLeast(0L),
                    biweeklyBoostEnabled = prefs[Keys.biweeklyBoost] ?: false,
                    dynamicColorEnabled = prefs[Keys.dynamicColor] ?: false,
                    themeMode = themeMode,
                    hapticsEnabled = prefs[Keys.hapticsEnabled] ?: true,
                    onboardingCompleted = prefs[Keys.onboardingCompleted] ?: false,
                )
            }

    suspend fun setStrategy(strategy: PayoffStrategy) {
        dataStore.edit { it[Keys.strategy] = strategy.name }
    }

    suspend fun setExtraMonthlyCents(cents: Long) {
        dataStore.edit { it[Keys.extraMonthlyCents] = cents.coerceAtLeast(0L) }
    }

    suspend fun setBiweeklyBoostEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.biweeklyBoost] = enabled }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.dynamicColor] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.themeMode] = mode.name }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.hapticsEnabled] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.onboardingCompleted] = completed }
    }

    suspend fun applySyncedPreferences(synced: UserPreferences) {
        dataStore.edit {
            it[Keys.strategy] = synced.selectedStrategy.name
            it[Keys.extraMonthlyCents] = synced.extraMonthlyCents.coerceAtLeast(0L)
            it[Keys.biweeklyBoost] = synced.biweeklyBoostEnabled
            it[Keys.themeMode] = synced.themeMode.name
            it[Keys.dynamicColor] = synced.dynamicColorEnabled
            it[Keys.hapticsEnabled] = synced.hapticsEnabled
        }
    }
}
