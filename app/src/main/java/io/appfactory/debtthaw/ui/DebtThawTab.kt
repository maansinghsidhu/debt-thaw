package io.appfactory.debtthaw.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.vector.ImageVector

enum class DebtThawTab(
    val label: String,
    val icon: ImageVector,
    val testTag: String,
) {
    LEDGER("Ledger", Icons.Rounded.AccountBalanceWallet, "nav_ledger"),
    PLAN("Plan", Icons.Rounded.AutoGraph, "nav_plan"),
    SIMULATOR("Simulate", Icons.Rounded.Tune, "nav_simulator"),
    SETTINGS("Settings", Icons.Rounded.Settings, "nav_settings"),
}
