package io.appfactory.debtthaw

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import io.appfactory.debtthaw.domain.engine.AmortizationEngine
import io.appfactory.debtthaw.domain.model.DebtCategory
import io.appfactory.debtthaw.domain.model.DebtItem
import io.appfactory.debtthaw.domain.model.PayoffStrategy
import io.appfactory.debtthaw.domain.model.SimulationConfig
import io.appfactory.debtthaw.domain.model.ThemeMode
import io.appfactory.debtthaw.platform.AccountState
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.AuthCapabilities
import io.appfactory.debtthaw.platform.AuthProviderKind
import io.appfactory.debtthaw.platform.BillingPlanOption
import io.appfactory.debtthaw.ui.AppRoot
import io.appfactory.debtthaw.ui.screens.AuthScreen
import io.appfactory.debtthaw.ui.state.DebtThawAction
import io.appfactory.debtthaw.ui.state.DebtThawUiState
import io.appfactory.debtthaw.ui.state.ReauthPromptState
import io.appfactory.debtthaw.ui.theme.DebtThawTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.YearMonth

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
        composeRule
            .onNodeWithTag("screen_settings")
            .performScrollToNode(hasTestTag("card_developer_preview"))
        composeRule.onNodeWithTag("btn_toggle_dev_section").performClick()
        composeRule.onNodeWithTag("switch_pro_preview").assertExists()
    }

    @Test
    fun appRoot_subscriptionFlow_selectsLifetimeUpgradeAndRestoresPurchases() {
        val actions = mutableListOf<DebtThawAction>()
        composeRule.setContent {
            var uiState by remember { mutableStateOf(sampleUiState()) }
            DebtThawTheme {
                AppRoot(
                    uiState = uiState,
                    onAction = { action ->
                        actions += action
                        if (action is DebtThawAction.SelectBillingPlan) {
                            uiState = uiState.copy(selectedBillingPlan = action.plan)
                        }
                    },
                )
            }
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule
            .onNodeWithTag("screen_settings")
            .performScrollToNode(hasTestTag("btn_open_subscription"))
        composeRule.onNodeWithTag("btn_open_subscription").performClick()

        composeRule.onNodeWithTag("screen_subscription").assertIsDisplayed()
        composeRule.onNodeWithTag("card_feature_comparison").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("plan_card_lifetime").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_upgrade_pro").performScrollTo().performClick()
        assertTrue(actions.any { it is DebtThawAction.UpgradePlan && it.plan == BillingPlanOption.LIFETIME })

        composeRule.onNodeWithTag("btn_restore_purchases").performScrollTo().performClick()
        assertTrue(DebtThawAction.RestorePurchases in actions)
    }

    @Test
    fun authScreen_cloudSupported_verifiesCtaTabsPasswordToggleValidationAndOffline() {
        var googleClicks = 0
        var continueOfflineClicks = 0
        val forgotEmails = mutableListOf<String>()

        composeRule.setContent {
            DebtThawTheme {
                AuthScreen(
                    isBusy = false,
                    errorMessage = null,
                    passwordResetMessage = null,
                    isCloudAuthSupported = true,
                    onGoogleSignIn = { googleClicks++ },
                    onEmailSignIn = { _, _ -> },
                    onEmailCreateAccount = { _, _, _ -> },
                    onForgotPassword = { forgotEmails += it },
                    onClearFeedback = {},
                    onContinueOffline = { continueOfflineClicks++ },
                )
            }
        }

        composeRule.onNodeWithTag("btn_auth_google").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_auth_google").performClick()
        assertEquals(1, googleClicks)

        composeRule.onNodeWithTag("input_auth_name").assertDoesNotExist()
        composeRule.onNodeWithTag("tab_auth_signup").performScrollTo().performClick()
        composeRule.onNodeWithTag("input_auth_name").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tab_auth_signin").performScrollTo().performClick()
        composeRule.onNodeWithTag("input_auth_name").assertDoesNotExist()

        composeRule.onNodeWithContentDescription("Show password").assertExists()
        composeRule.onNodeWithTag("btn_toggle_password_visibility").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Hide password").assertExists()

        composeRule.onNodeWithTag("btn_forgot_password").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_auth_error").performScrollTo().assertIsDisplayed()
        assertTrue(forgotEmails.isEmpty())

        composeRule.onNodeWithTag("input_auth_email").performScrollTo().performTextInput("invalid-email")
        composeRule.onNodeWithTag("input_auth_password").performScrollTo().performTextInput("secret123")
        composeRule.onNodeWithTag("btn_auth_email_submit").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_auth_error").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Enter a valid email address.").assertIsDisplayed()

        composeRule.onNodeWithTag("input_auth_email").performScrollTo().performTextReplacement("alex@debtthaw.app")
        composeRule.onNodeWithTag("btn_forgot_password").performScrollTo().performClick()
        assertEquals(listOf("alex@debtthaw.app"), forgotEmails)

        composeRule.onNodeWithTag("btn_auth_continue_offline").performScrollTo().performClick()
        assertEquals(1, continueOfflineClicks)
    }

    @Test
    fun settingsScreen_signedIn_logoutAndDeleteDialogsDispatchActions() {
        val actions = mutableListOf<DebtThawAction>()
        composeRule.setContent {
            DebtThawTheme {
                AppRoot(
                    uiState = signedInUiState(),
                    onAction = { actions += it },
                )
            }
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule
            .onNodeWithTag("screen_settings")
            .performScrollToNode(hasTestTag("btn_logout"))
        composeRule.onNodeWithTag("btn_logout").performClick()
        composeRule.onNodeWithTag("btn_confirm_logout").assertIsDisplayed().performClick()
        assertTrue(DebtThawAction.SignOut in actions)

        composeRule
            .onNodeWithTag("screen_settings")
            .performScrollToNode(hasTestTag("btn_delete_account"))
        composeRule.onNodeWithTag("btn_delete_account").performClick()
        composeRule.onNodeWithTag("btn_delete_account_step1").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("btn_confirm_delete_account").assertIsNotEnabled()
        composeRule.onNodeWithTag("input_delete_confirm").performTextInput("DELETE")
        composeRule.onNodeWithTag("btn_confirm_delete_account").performClick()
        assertTrue(DebtThawAction.RequestDeleteAccount in actions)
    }

    @Test
    fun settingsScreen_withReauthPrompt_displaysReauthenticateDialog() {
        val actions = mutableListOf<DebtThawAction>()
        val prompt =
            ReauthPromptState(
                providerKind = AuthProviderKind.EMAIL,
                email = "alex@debtthaw.app",
                message = "Please verify your sign-in before deleting your account.",
            )
        composeRule.setContent {
            DebtThawTheme {
                AppRoot(
                    uiState = signedInUiState(reauthPrompt = prompt),
                    onAction = { actions += it },
                )
            }
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("btn_confirm_reauth_delete").assertIsDisplayed()
        composeRule.onNodeWithTag("input_reauth_password").performTextInput("my-password")
        composeRule.onNodeWithTag("btn_confirm_reauth_delete").performClick()
        assertTrue(DebtThawAction.ReauthenticateEmailAndDelete("my-password") in actions)
    }

    @Test
    fun ledgerScreen_editDeleteAndCustomReorder_dispatchRealActions() {
        val actions = mutableListOf<DebtThawAction>()
        composeRule.setContent {
            DebtThawTheme {
                AppRoot(
                    uiState =
                    sampleUiState().copy(
                        tier = AppTier.PRO,
                        effectiveStrategy = PayoffStrategy.CUSTOM,
                    ),
                    onAction = { actions += it },
                )
            }
        }

        composeRule.onNodeWithTag("screen_ledger").performScrollToNode(hasTestTag("btn_move_up_1"))
        composeRule.onNodeWithTag("btn_move_up_1").performClick()
        assertTrue(DebtThawAction.MoveDebtOrder(1L, true) in actions)

        composeRule.onNodeWithTag("btn_move_down_1").performClick()
        assertTrue(DebtThawAction.MoveDebtOrder(1L, false) in actions)

        composeRule.onNodeWithTag("btn_edit_debt_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("input_debt_name").performScrollTo().performTextReplacement("Sapphire Preferred")
        composeRule
            .onNodeWithTag("btn_save_debt")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        assertTrue(actions.any { it is DebtThawAction.UpsertDebt && it.debt.name == "Sapphire Preferred" })

        composeRule.onNodeWithTag("screen_ledger").performScrollToNode(hasTestTag("btn_delete_debt_1"))
        composeRule.onNodeWithTag("btn_delete_debt_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_confirm_destructive").assertIsDisplayed().performClick()
        assertTrue(DebtThawAction.DeleteDebt(1L) in actions)
    }

    @Test
    fun settingsScreen_themeLanguageAndLegalSheets_operateRealControls() {
        val actions = mutableListOf<DebtThawAction>()
        composeRule.setContent {
            DebtThawTheme {
                AppRoot(
                    uiState = sampleUiState(),
                    onAction = { actions += it },
                )
            }
        }

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule
            .onNodeWithTag("screen_settings")
            .performScrollToNode(hasTestTag("chip_theme_dark"))
        composeRule.onNodeWithTag("chip_theme_dark").performClick()
        assertTrue(DebtThawAction.SetThemeMode(ThemeMode.DARK) in actions)

        composeRule
            .onNodeWithTag("screen_settings")
            .performScrollToNode(hasTestTag("card_language_picker"))
        composeRule.onNodeWithTag("card_language_picker").performClick()
        composeRule.onNodeWithTag("dialog_language_picker").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_cancel_language").performClick()
        composeRule.onNodeWithTag("dialog_language_picker").assertDoesNotExist()

        composeRule
            .onNodeWithTag("screen_settings")
            .performScrollToNode(hasTestTag("btn_privacy_policy"))
        composeRule.onNodeWithTag("btn_privacy_policy").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sheet_legal_document").assertExists()
        composeRule
            .onNodeWithTag("btn_close_legal_sheet")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sheet_legal_document").assertDoesNotExist()
    }

    private fun signedInUiState(reauthPrompt: ReauthPromptState? = null): DebtThawUiState = sampleUiState().copy(
        accountState =
        AccountState.SignedIn(
            uid = "uid-123",
            displayName = "Alex Rivera",
            email = "alex@debtthaw.app",
            provider = "Email + Firebase",
            providerKind = AuthProviderKind.EMAIL,
        ),
        authCapabilities =
        AuthCapabilities(
            isCloudAuthSupported = true,
            isEmailAuthSupported = true,
            isLiveFirebaseConfigured = true,
            providerLabel = "Google & Email Cloud Account",
        ),
        reauthPrompt = reauthPrompt,
    )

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
