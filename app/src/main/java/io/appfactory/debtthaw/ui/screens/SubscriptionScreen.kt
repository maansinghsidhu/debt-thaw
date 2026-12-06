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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.debtthaw.BuildConfig
import io.appfactory.debtthaw.R
import io.appfactory.debtthaw.platform.AppTier
import io.appfactory.debtthaw.platform.BillingCatalogState
import io.appfactory.debtthaw.platform.BillingPlanOption
import io.appfactory.debtthaw.platform.BillingProductOffer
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
    billingCatalog: BillingCatalogState = BillingCatalogState(),
) {
    val isPro = tier == AppTier.PRO
    val context = LocalContext.current
    val selectedOffer = billingCatalog.offers[selectedPlan]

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
                offers = billingCatalog.offers,
                onSelectPlan = onSelectPlan,
            )

            if (isBillingLive || BuildConfig.DEBUG) {
                UpgradePlanButton(
                    isPro = isPro,
                    isBillingLive = isBillingLive,
                    selectedPlan = selectedPlan,
                    selectedOffer = selectedOffer,
                ) {
                    onUpgradePlan(selectedPlan)
                }
            }

            if (billingCatalog.hasPendingPurchase) {
                Text(
                    text = stringResource(R.string.sub_pending_notice),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            } else if (isBillingLive && !isPro && selectedOffer?.hasIntroOffer == true) {
                Text(
                    text =
                    stringResource(
                        R.string.sub_disclosure_renewal,
                        selectedOffer.introFormattedPrice.orEmpty(),
                        formatOfferCyclePrice(selectedPlan, selectedOffer.formattedPrice),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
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
        title = {
            Text(stringResource(R.string.subscription_topbar_title), maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        navigationIcon = {
            IconButton(onClick = onBack, modifier = Modifier.testTag("btn_subscription_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back))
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
    selectedOffer: BillingProductOffer?,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_upgrade_pro"),
    ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        val planTitle = stringResource(selectedPlan.titleRes)
        val livePrice = selectedOffer?.formattedPrice ?: selectedPlan.priceLabel
        val introPrice = selectedOffer?.introFormattedPrice
        val ctaLabel =
            when {
                isPro -> stringResource(R.string.cta_pro_active, planTitle)
                isBillingLive && !introPrice.isNullOrBlank() ->
                    stringResource(R.string.cta_start_intro_7d, introPrice)
                isBillingLive -> stringResource(R.string.cta_upgrade_live, livePrice)
                else -> stringResource(R.string.cta_unlock_pro, planTitle)
            }
        Text(ctaLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun formatOfferCyclePrice(plan: BillingPlanOption, formattedPrice: String): String = when (plan) {
    BillingPlanOption.MONTHLY -> "$formattedPrice ${stringResource(R.string.plan_monthly_cycle)}"
    BillingPlanOption.YEARLY -> "$formattedPrice / ${stringResource(R.string.plan_yearly_title).lowercase()}"
    BillingPlanOption.LIFETIME -> formattedPrice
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
            GlacierThawHeroCanvas(heightDp = 96, contentLabel = stringResource(R.string.cd_pro_horizon))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(if (isPro) R.string.brand_pro_title else R.string.brand_free_title),
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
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
                        text = stringResource(if (isPro) R.string.badge_active else R.string.badge_free_plan),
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
            val planTitle = stringResource(selectedPlan.titleRes)
            Text(
                text =
                if (isPro) {
                    stringResource(R.string.plan_hero_pro_body, planTitle)
                } else {
                    stringResource(R.string.plan_hero_free_body)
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
    offers: Map<BillingPlanOption, BillingProductOffer>,
    onSelectPlan: (BillingPlanOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.subscription_choose_plan), style = MaterialTheme.typography.titleMedium)
        BillingPlanOption.entries.forEach { option ->
            PricingPlanCard(
                option = option,
                selected = option == selectedPlan,
                offer = offers[option],
                onSelect = { onSelectPlan(option) },
            )
        }
    }
}

@Composable
private fun PricingPlanCard(
    option: BillingPlanOption,
    selected: Boolean,
    offer: BillingProductOffer?,
    onSelect: () -> Unit,
) {
    val displayPrice = offer?.formattedPrice ?: option.priceLabel
    val cycleText =
        if (offer?.hasIntroOffer == true) {
            stringResource(
                R.string.plan_intro_then_cycle,
                offer.introFormattedPrice.orEmpty(),
                formatOfferCyclePrice(option, offer.formattedPrice),
            )
        } else {
            stringResource(option.billingCycleRes)
        }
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
            .clickable(onClick = onSelect)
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
                    Text(stringResource(option.titleRes), style = MaterialTheme.typography.titleMedium)
                    option.badgeRes?.let { badgeResId ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.extraSmall,
                        ) {
                            Text(
                                text = stringResource(badgeResId),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = cycleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = displayPrice,
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private data class FeatureComparisonRow(val feature: String, val freeIncluded: Boolean)

@Composable
private fun FeatureComparisonCard() {
    val rows =
        listOf(
            FeatureComparisonRow(stringResource(R.string.sub_feat_unlimited_debts), freeIncluded = true),
            FeatureComparisonRow(stringResource(R.string.sub_feat_snowball_avalanche), freeIncluded = true),
            FeatureComparisonRow(stringResource(R.string.sub_feat_payment_logs), freeIncluded = true),
            FeatureComparisonRow(stringResource(R.string.sub_feat_extra_slider), freeIncluded = false),
            FeatureComparisonRow(stringResource(R.string.sub_feat_biweekly), freeIncluded = false),
            FeatureComparisonRow(stringResource(R.string.sub_feat_refinance), freeIncluded = false),
            FeatureComparisonRow(stringResource(R.string.sub_feat_custom_exports), freeIncluded = false),
            FeatureComparisonRow(stringResource(R.string.sub_feat_vault_ai), freeIncluded = false),
        )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag("card_feature_comparison"),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.subscription_free_vs_pro),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.label_free),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(68.dp),
                )
                Text(
                    text = stringResource(R.string.label_pro),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(52.dp),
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
                        contentDescription =
                        stringResource(
                            if (row.freeIncluded) R.string.cd_included_free else R.string.cd_not_in_free,
                        ),
                        tint =
                        if (row.freeIncluded) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        modifier = Modifier.width(68.dp).size(18.dp),
                    )
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = stringResource(R.string.cd_included_pro),
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.width(52.dp).size(18.dp),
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
                Text(stringResource(R.string.action_restore_purchases), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (!isFossBuild) {
                OutlinedButton(
                    onClick = onManageSubscription,
                    modifier = Modifier.weight(1f).testTag("btn_manage_subscription"),
                ) {
                    Text(stringResource(R.string.action_manage_in_play), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onOpenTerms, modifier = Modifier.testTag("btn_sub_terms")) {
                Text(stringResource(R.string.legal_terms_of_service))
            }
            Text("•", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onOpenPrivacy, modifier = Modifier.testTag("btn_sub_privacy")) {
                Text(stringResource(R.string.legal_privacy_policy))
            }
        }
    }
}
