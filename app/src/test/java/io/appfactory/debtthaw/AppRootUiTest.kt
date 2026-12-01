package io.appfactory.debtthaw

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import io.appfactory.debtthaw.domain.engine.AmortizationEngine
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.SimulationConfig
import io.appfactory.debtthaw.ui.AppRoot
import io.appfactory.debtthaw.ui.state.DebtThawUiState
import io.appfactory.debtthaw.ui.theme.DebtThawTheme
import java.time.YearMonth
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppRootUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appRoot_displaysAppNameAndLedgerTab() {
        composeRule.setContent {
            DebtThawTheme {
                AppRoot(uiState = sampleUiState())
            }
        }

        composeRule.onNodeWithText("DebtThaw").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_ledger").assertIsDisplayed()
        composeRule.onNodeWithTag("screen_ledger").assertIsDisplayed()
    }

    @Test
    fun appRoot_navigatesToPlanTab_displaysComparisonAndHorizonChart() {
        composeRule.setContent {
            DebtThawTheme {
                AppRoot(uiState = sampleUiState())
            }
        }

        composeRule.onNodeWithTag("nav_plan").performClick()
        composeRule.onNodeWithTag("screen_plan").assertIsDisplayed()
        composeRule
            .onNodeWithTag("screen_plan")
            .performScrollToNode(hasTestTag("card_strategy_comparison"))
        composeRule.onNodeWithTag("card_strategy_comparison").assertExists()
        composeRule
            .onNodeWithTag("screen_plan")
            .performScrollToNode(hasTestTag("payoff_horizon_chart"))
        composeRule.onNodeWithTag("payoff_horizon_chart").assertExists()
    }

    @Test
    fun appRoot_navigatesToSimulatorTab_displaysSliderAndAiStrategist() {
        composeRule.setContent {
            DebtThawTheme {
                AppRoot(uiState = sampleUiState())
            }
        }

        composeRule.onNodeWithTag("nav_simulator").performClick()
        composeRule.onNodeWithTag("screen_simulator").assertIsDisplayed()
        composeRule
            .onNodeWithTag("screen_simulator")
            .performScrollToNode(hasTestTag("card_extra_payment_sim"))
        composeRule.onNodeWithTag("card_extra_payment_sim").assertExists()
        composeRule
            .onNodeWithTag("screen_simulator")
            .performScrollToNode(hasTestTag("card_ai_strategist"))
        composeRule.onNodeWithTag("card_ai_strategist").assertExists()
    }

    @Test
    fun appRoot_navigatesToSettingsTab_displaysProPreviewSwitch() {
        composeRule.setContent {
            DebtThawTheme {
                AppRoot(uiState = sampleUiState())
            }
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("screen_settings").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_pro_preview").assertExists()
    }

    private fun sampleUiState(): DebtThawUiState {
        val sampleDebt =
            DebtItem(
                id = 1L,
                name = "Sapphire Card",
                category = DebtCategory.CREDIT_CARD,
                originalBalanceCents = 400_000L,
                currentBalanceCents = 320_000L,
                aprBasisPoints = 1999,
                minimumPaymentCents = 12_000L,
            )
        val debts = listOf(sampleDebt)
        val comparison =
            AmortizationEngine.compareStrategies(
                debts = debts,
                config = SimulationConfig(startYearMonth = YearMonth.of(2026, 1)),
            )
        return DebtThawUiState(
            debts = debts,
            comparison = comparison,
            totalOriginalCents = 400_000L,
            totalCurrentCents = 320_000L,
            totalMinimumCents = 12_000L,
            thawedFraction = 0.20f,
            advisorEngineDescription = "Offline Heuristic",
        )
    }
}
