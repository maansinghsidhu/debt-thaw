package io.appfactory.debtthaw

import android.content.Context
import android.view.View
import androidx.test.core.app.ApplicationProvider
import io.appfactory.debtthaw.domain.engine.AmortizationEngine
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.SimulationConfig
import io.appfactory.debtthaw.platform.AppLocaleManager
import io.appfactory.debtthaw.platform.OfflineDebtStrategist
import io.appfactory.debtthaw.platform.StrategistInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.YearMonth

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31])
class LocalizationTest {
    private val appContext: Context
        get() = ApplicationProvider.getApplicationContext()

    @Test
    fun supportedLocalesContainAllThirteenLanguages() {
        val tags = AppLocaleManager.supportedLocales.map { it.languageTag }
        assertEquals(
            listOf("en", "es", "pt-BR", "fr", "de", "it", "ja", "ko", "zh-CN", "hi", "id", "tr", "ar"),
            tags,
        )
    }

    @Test
    fun normalizeSupportedTagHandlesLegacyIndonesianAndRegionFallbacks() {
        assertEquals("id", AppLocaleManager.normalizeSupportedTag("in"))
        assertEquals("id", AppLocaleManager.normalizeSupportedTag("in-ID"))
        assertEquals("pt-BR", AppLocaleManager.normalizeSupportedTag("pt"))
        assertEquals("zh-CN", AppLocaleManager.normalizeSupportedTag("zh_Hans_CN"))
        assertEquals("ar", AppLocaleManager.normalizeSupportedTag("ar-SA"))
        assertEquals("", AppLocaleManager.normalizeSupportedTag("xx-UNKNOWN"))
    }

    @Test
    fun arabicLocaleEnablesRtlLayoutDirectionAndLoadsTranslatedStrings() {
        val enContext = AppLocaleManager.createLocalizedContext(appContext, "en")
        val arContext = AppLocaleManager.createLocalizedContext(appContext, "ar")

        assertEquals(View.LAYOUT_DIRECTION_RTL, arContext.resources.configuration.layoutDirection)
        val enSettings = enContext.getString(R.string.nav_settings)
        val arSettings = arContext.getString(R.string.nav_settings)
        assertTrue(arSettings.isNotBlank())
        assertNotEquals(enSettings, arSettings)
    }

    @Test
    fun allTwelveTargetLocalesResolveCoreStringsWithoutFormatErrors() {
        val enSettings = AppLocaleManager.createLocalizedContext(appContext, "en").getString(R.string.nav_settings)
        for (locale in AppLocaleManager.supportedLocales.filter { it.languageTag != "en" }) {
            val localized = AppLocaleManager.createLocalizedContext(appContext, locale.languageTag)
            val appName = localized.getString(R.string.app_name)
            val settingsTitle = localized.getString(R.string.nav_settings)
            val langTitle = localized.getString(R.string.settings_language_title)
            val widgetLine = localized.getString(R.string.widget_thawed_line, 42, "$1,200")
            val chartDesc = localized.getString(R.string.cd_payoff_horizon_chart, 24, "Avalanche", 18)
            assertFalse("Blank app_name for ${locale.languageTag}", appName.isBlank())
            assertFalse("Blank nav_settings for ${locale.languageTag}", settingsTitle.isBlank())
            assertFalse("Blank settings_language_title for ${locale.languageTag}", langTitle.isBlank())
            assertTrue(
                "Missing widget pct for ${locale.languageTag}",
                widgetLine.contains("42") || widgetLine.contains("٤٢"),
            )
            assertTrue(
                "Missing chart months for ${locale.languageTag}",
                chartDesc.contains("24") || chartDesc.contains("٢٤"),
            )
            assertNotEquals("Untranslated nav_settings for ${locale.languageTag}", enSettings, settingsTitle)
        }
    }

    @Test
    fun offlineDebtStrategist_localizesAiPlanAcrossAllSupportedLocales() {
        val debts =
            listOf(
                DebtItem(
                    id = 1L,
                    name = "Rewards Card",
                    category = DebtCategory.CREDIT_CARD,
                    originalBalanceCents = 400_000L,
                    currentBalanceCents = 350_000L,
                    aprBasisPoints = 2299,
                    minimumPaymentCents = 12_000L,
                ),
            )
        val comparison =
            AmortizationEngine.compareStrategies(
                debts = debts,
                config = SimulationConfig(startYearMonth = YearMonth.of(2026, 1)),
            )
        val enContext = AppLocaleManager.createLocalizedContext(appContext, "en")
        val enPlan =
            OfflineDebtStrategist.buildPlan(
                StrategistInput(
                    debts = debts,
                    comparison = comparison,
                    extraMonthlyCents = 0L,
                    windfalls = emptyList(),
                    engineLabel = enContext.getString(R.string.ai_engine_foss),
                    context = enContext,
                ),
            )

        for (locale in AppLocaleManager.supportedLocales.filter { it.languageTag != "en" }) {
            val localized = AppLocaleManager.createLocalizedContext(appContext, locale.languageTag)
            val plan =
                OfflineDebtStrategist.buildPlan(
                    StrategistInput(
                        debts = debts,
                        comparison = comparison,
                        extraMonthlyCents = 0L,
                        windfalls = emptyList(),
                        engineLabel = localized.getString(R.string.ai_engine_foss),
                        context = localized,
                    ),
                )
            assertTrue("Blank headline for ${locale.languageTag}", plan.headline.isNotBlank())
            assertNotEquals("Untranslated AI headline for ${locale.languageTag}", enPlan.headline, plan.headline)
            assertNotEquals("Untranslated AI nextAction for ${locale.languageTag}", enPlan.nextAction, plan.nextAction)
        }
    }
}
