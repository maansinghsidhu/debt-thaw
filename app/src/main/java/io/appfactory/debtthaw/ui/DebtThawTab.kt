package io.appfactory.debtthaw.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.vector.ImageVector
import io.appfactory.debtthaw.R

enum class DebtThawTab(val label: String, val icon: ImageVector, val testTag: String) {
    LEDGER("Ledger", Icons.Rounded.AccountBalanceWallet, "nav_ledger"),
    PLAN("Plan", Icons.Rounded.AutoGraph, "nav_plan"),
    SIMULATOR("Simulate", Icons.Rounded.Tune, "nav_simulator"),
    SETTINGS("Settings", Icons.Rounded.Settings, "nav_settings"),
    ;

    @get:StringRes
    val labelRes: Int
        get() =
            when (this) {
                LEDGER -> R.string.nav_ledger
                PLAN -> R.string.nav_plan
                SIMULATOR -> R.string.nav_simulator
                SETTINGS -> R.string.nav_settings
            }
}
