package io.appfactory.debtthaw

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.appfactory.debtthaw.domain.model.ThemeMode
import io.appfactory.debtthaw.platform.AppLocaleManager
import io.appfactory.debtthaw.ui.AppRoot
import io.appfactory.debtthaw.ui.state.DebtThawViewModel
import io.appfactory.debtthaw.ui.theme.DebtThawTheme

class MainActivity : ComponentActivity() {
    private val shortcutActionState = mutableStateOf<String?>(null)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleManager.wrapContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        shortcutActionState.value = intent?.getStringExtra("shortcut_action")
        val container = (application as DebtThawApplication).container

        setContent {
            val viewModel: DebtThawViewModel = viewModel(factory = DebtThawViewModel.Factory(container))
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme =
                when (uiState.preferences.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle =
                    if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle =
                    if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                )
                onDispose {}
            }

            DebtThawTheme(
                darkTheme = darkTheme,
                dynamicColor = uiState.preferences.dynamicColorEnabled,
            ) {
                AppRoot(
                    uiState = uiState,
                    onAction = viewModel::onAction,
                    initialShortcutAction = shortcutActionState.value,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        shortcutActionState.value = intent.getStringExtra("shortcut_action")
    }
}
