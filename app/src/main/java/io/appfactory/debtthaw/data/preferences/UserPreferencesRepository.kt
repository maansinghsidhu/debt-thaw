package io.appfactory.debtthaw.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore by preferencesDataStore(name = "debt_thaw_prefs")

data class UserPreferences(
    val selectedStrategy: PayoffStrategy = PayoffStrategy.AVALANCHE,
    val extraMonthlyCents: Long = 0L,
    val biweeklyBoostEnabled: Boolean = false,
    val dynamicColorEnabled: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
)

class UserPreferencesRepository(
    private val dataStore: DataStore<Preferences>,
) {
    constructor(context: Context) : this(context.userPrefsDataStore)

    private object Keys {
        val STRATEGY = stringPreferencesKey("selected_strategy")
        val EXTRA_MONTHLY_CENTS = longPreferencesKey("extra_monthly_cents")
        val BIWEEKLY_BOOST = booleanPreferencesKey("biweekly_boost_enabled")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val preferences: Flow<UserPreferences> =
        dataStore.data.map { prefs ->
            val strategy =
                runCatching {
                    PayoffStrategy.valueOf(prefs[Keys.STRATEGY] ?: PayoffStrategy.AVALANCHE.name)
                }.getOrDefault(PayoffStrategy.AVALANCHE)
            val themeMode =
                runCatching {
                    ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
                }.getOrDefault(ThemeMode.SYSTEM)
            UserPreferences(
                selectedStrategy = strategy,
                extraMonthlyCents = (prefs[Keys.EXTRA_MONTHLY_CENTS] ?: 0L).coerceAtLeast(0L),
                biweeklyBoostEnabled = prefs[Keys.BIWEEKLY_BOOST] ?: false,
                dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
                themeMode = themeMode,
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            )
        }

    suspend fun setStrategy(strategy: PayoffStrategy) {
        dataStore.edit { it[Keys.STRATEGY] = strategy.name }
    }

    suspend fun setExtraMonthlyCents(cents: Long) {
        dataStore.edit { it[Keys.EXTRA_MONTHLY_CENTS] = cents.coerceAtLeast(0L) }
    }

    suspend fun setBiweeklyBoostEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.BIWEEKLY_BOOST] = enabled }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }
}
