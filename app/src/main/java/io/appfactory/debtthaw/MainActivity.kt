package io.appfactory.debtthaw

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.appfactory.debtthaw.domain.model.ThemeMode
import io.appfactory.debtthaw.ui.AppRoot
import io.appfactory.debtthaw.ui.state.DebtThawViewModel
import io.appfactory.debtthaw.ui.theme.DebtThawTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as DebtThawApplication).container
        val shortcutAction = intent?.getStringExtra("shortcut_action")

        setContent {
            val viewModel: DebtThawViewModel =
                viewModel(
                    factory =
                        DebtThawViewModel.Factory(
                            appContext = container.appContext,
                            repository = container.repository,
                            preferencesRepository = container.preferencesRepository,
                            entitlementRepository = container.entitlementRepository,
                            accountAuthRepository = container.accountAuthRepository,
                            aiAdvisorRepository = container.aiAdvisorRepository,
                            pdfScheduleExporter = container.pdfScheduleExporter,
                        ),
                )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme =
                when (uiState.preferences.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }

            DebtThawTheme(
                darkTheme = darkTheme,
                dynamicColor = uiState.preferences.dynamicColorEnabled,
            ) {
                AppRoot(
                    uiState = uiState,
                    onAction = viewModel::onAction,
                    initialShortcutAction = shortcutAction,
                )
            }
        }
    }
}
