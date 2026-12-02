package io.appfactory.debtthaw.platform

import kotlinx.coroutines.flow.StateFlow

enum class AppTier {
    FREE,
    PRO,
}

enum class EntitlementSource {
    DEFAULT_FREE,
    LOCAL_PREVIEW_UNLOCK,
    PLAY_BILLING,
}

enum class BillingPlanOption(
    val id: String,
    val title: String,
    val priceLabel: String,
    val billingCycleLabel: String,
    val badge: String?,
) {
    MONTHLY(
        id = "debtthaw_pro_monthly",
        title = "Monthly",
        priceLabel = "$3.99",
        billingCycleLabel = "per month",
        badge = null,
    ),
    YEARLY(
        id = "debtthaw_pro_yearly",
        title = "Annual",
        priceLabel = "$24.99",
        billingCycleLabel = "per year ($2.08/mo)",
        badge = "SAVE 48%",
    ),
    LIFETIME(
        id = "debtthaw_pro_lifetime",
        title = "Lifetime",
        priceLabel = "$49.99",
        billingCycleLabel = "one-time unlock",
        badge = "BEST VALUE",
    ),
}

/**
 * Single source of truth for Free vs Pro entitlements across the app.
 * UI & ViewModels read [tier] only, allowing full Free/Pro testing before
 * Google Play Billing is connected in `src/play/`.
 */
interface EntitlementRepository {
    val tier: StateFlow<AppTier>
    val source: StateFlow<EntitlementSource>
    val selectedPlan: StateFlow<BillingPlanOption>
    val isBillingLive: Boolean

    suspend fun setPreviewTier(tier: AppTier)

    suspend fun selectPlan(plan: BillingPlanOption)

    suspend fun purchaseOrPreviewUpgrade(plan: BillingPlanOption): Result<AppTier>

    suspend fun restorePurchases(): Result<AppTier>

    suspend fun refreshEntitlements()
}
