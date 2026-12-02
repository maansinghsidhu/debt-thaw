package io.appfactory.debtthaw.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.BillingPlanOption
import io.appfactory.debtthaw.ui.components.GlacierThawHeroCanvas
import io.appfactory.debtthaw.ui.theme.TabularMetricStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SubscriptionScreen(
    tier: AppTier,
    selectedPlan: BillingPlanOption,
    isBillingLive: Boolean,
    isFossBuild: Boolean,
    onSelectPlan: (BillingPlanOption) -> Unit,
    onUpgradePlan: (BillingPlanOption) -> Unit,
    onRestorePurchases: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPro = tier == AppTier.PRO
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true }.testTag("screen_subscription"),
        topBar = { SubscriptionTopBar(onBack = onBack) },
    ) { innerPadding ->
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PlanStatusHeroCard(isPro = isPro, selectedPlan = selectedPlan)

            PricingTierSelector(
                selectedPlan = selectedPlan,
                onSelectPlan = onSelectPlan,
            )

            UpgradePlanButton(isPro = isPro, isBillingLive = isBillingLive, selectedPlan = selectedPlan) {
                onUpgradePlan(selectedPlan)
            }

            FeatureComparisonCard()

            SubscriptionFooterActions(
                isFossBuild = isFossBuild,
                onRestorePurchases = onRestorePurchases,
                onManageSubscription = {
                    val uri = Uri.parse("https://play.google.com/store/account/subscriptions")
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                },
                onOpenTerms = onOpenTerms,
                onOpenPrivacy = onOpenPrivacyPolicy,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubscriptionTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = { Text("DebtThaw Plan", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.testTag("btn_subscription_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

@Composable
private fun UpgradePlanButton(
    isPro: Boolean,
    isBillingLive: Boolean,
    selectedPlan: BillingPlanOption,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_upgrade_pro"),
    ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        val ctaLabel =
            when {
                isPro -> "Pro Active — Selected ${selectedPlan.title}"
                isBillingLive -> "Upgrade to Pro (${selectedPlan.priceLabel})"
                else -> "Unlock DebtThaw Pro (${selectedPlan.title})"
            }
        Text(ctaLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PlanStatusHeroCard(isPro: Boolean, selectedPlan: BillingPlanOption) {
    Surface(
        color =
        if (isPro) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_plan_status"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GlacierThawHeroCanvas(heightDp = 96, contentLabel = "DebtThaw Pro Horizon")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isPro) "DebtThaw Pro" else "DebtThaw Free",
                    style = MaterialTheme.typography.headlineSmall,
                    color =
                    if (isPro) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                Surface(
                    color =
                    if (isPro) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = if (isPro) "ACTIVE" else "FREE PLAN",
                        style = MaterialTheme.typography.labelSmall,
                        color =
                        if (isPro) {
                            MaterialTheme.colorScheme.onSecondary
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Text(
                text =
                if (isPro) {
                    "All acceleration simulators, windfalls, refinance breakeven, encrypted backups, " +
                        "and PDF/CSV exports are unlocked (${selectedPlan.title})."
                } else {
                    "Core Snowball & Avalanche payoff tracking is free forever. Upgrade for extra-payment " +
                        "simulation, lump-sum windfalls, refinance math, and encrypted exports."
                },
                style = MaterialTheme.typography.bodySmall,
                color =
                if (isPro) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun PricingTierSelector(
    selectedPlan: BillingPlanOption,
    onSelectPlan: (BillingPlanOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Choose Your Plan", style = MaterialTheme.typography.titleMedium)
        BillingPlanOption.entries.forEach { option ->
            val selected = option == selectedPlan
            Surface(
                color =
                if (selected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLowest
                },
                shape = MaterialTheme.shapes.medium,
                border =
                BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color =
                    if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                ),
                modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable { onSelectPlan(option) }
                    .testTag("plan_card_${option.name.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(option.title, style = MaterialTheme.typography.titleMedium)
                            option.badge?.let { badgeText ->
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = MaterialTheme.shapes.extraSmall,
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = option.billingCycleLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = option.priceLabel,
                        style = TabularMetricStyle,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

private data class FeatureComparisonRow(
    val feature: String,
    val freeIncluded: Boolean,
    val proIncluded: Boolean = true,
)

@Composable
private fun FeatureComparisonCard() {
    val rows =
        listOf(
            FeatureComparisonRow("Unlimited Debt Accounts (Zero Bank Login)", freeIncluded = true),
            FeatureComparisonRow("Snowball vs. Avalanche & Payoff Horizon Chart", freeIncluded = true),
            FeatureComparisonRow("Payment Logs, Milestones & Glance Widget", freeIncluded = true),
            FeatureComparisonRow("Extra-Payment Slider & Lump-Sum Windfalls", freeIncluded = false),
            FeatureComparisonRow("Bi-Weekly Mortgage & Auto Accelerator", freeIncluded = false),
            FeatureComparisonRow("Refinance & Balance-Transfer Breakeven", freeIncluded = false),
            FeatureComparisonRow("Custom Debt Order, PDF & CSV Exports", freeIncluded = false),
            FeatureComparisonRow("AES-256-GCM Vault & AI Debt Strategist", freeIncluded = false),
        )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_feature_comparison"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Free vs. Pro", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    text = "Free",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(56.dp),
                )
                Text(
                    text = "Pro",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(48.dp),
                )
            }
            HorizontalDivider()
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = row.feature,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    Icon(
                        imageVector =
                        if (row.freeIncluded) Icons.Rounded.CheckCircle else Icons.Rounded.Remove,
                        contentDescription = if (row.freeIncluded) "Included in Free" else "Not in Free",
                        tint =
                        if (row.freeIncluded) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        modifier = Modifier.width(56.dp).size(18.dp),
                    )
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Included in Pro",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.width(48.dp).size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SubscriptionFooterActions(
    isFossBuild: Boolean,
    onRestorePurchases: () -> Unit,
    onManageSubscription: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier.weight(1f).testTag("btn_restore_purchases"),
            ) {
                Text("Restore Purchases", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!isFossBuild) {
                OutlinedButton(
                    onClick = onManageSubscription,
                    modifier = Modifier.weight(1f).testTag("btn_manage_subscription"),
                ) {
                    Text("Manage in Play", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onOpenTerms) { Text("Terms of Service") }
            Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onOpenPrivacy) { Text("Privacy Policy") }
        }
    }
}
