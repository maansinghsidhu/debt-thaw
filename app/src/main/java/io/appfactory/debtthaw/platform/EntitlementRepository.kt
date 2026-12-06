package io.appfactory.debtthaw.platform

import android.app.Activity
import androidx.annotation.StringRes
import io.appfactory.debtthaw.R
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
    ;

    @get:StringRes
    val titleRes: Int
        get() =
            when (this) {
                MONTHLY -> R.string.plan_monthly_title
                YEARLY -> R.string.plan_yearly_title
                LIFETIME -> R.string.plan_lifetime_title
            }

    @get:StringRes
    val billingCycleRes: Int
        get() =
            when (this) {
                MONTHLY -> R.string.plan_monthly_cycle
                YEARLY -> R.string.plan_yearly_cycle
                LIFETIME -> R.string.plan_lifetime_cycle
            }

    @get:StringRes
    val badgeRes: Int?
        get() =
            when (this) {
                MONTHLY -> null
                YEARLY -> R.string.plan_yearly_badge
                LIFETIME -> R.string.plan_lifetime_badge
            }

    val isSubscription: Boolean
        get() = this != LIFETIME

    companion object {
        val subscriptionProductIds: Set<String> = setOf(MONTHLY.id, YEARLY.id)
        val inAppProductIds: Set<String> = setOf(LIFETIME.id)
        val allProductIds: Set<String> = entries.mapTo(mutableSetOf()) { it.id }

        fun fromProductId(productId: String): BillingPlanOption? = entries.firstOrNull { it.id == productId }
    }
}

data class BillingProductOffer(
    val plan: BillingPlanOption,
    val formattedPrice: String,
    val introFormattedPrice: String? = null,
    val introPeriodIso: String? = null,
) {
    val hasIntroOffer: Boolean
        get() = !introFormattedPrice.isNullOrBlank()
}

data class BillingCatalogState(
    val isConnected: Boolean = false,
    val offers: Map<BillingPlanOption, BillingProductOffer> = emptyMap(),
    val hasPendingPurchase: Boolean = false,
)

/**
 * Single source of truth for Free vs Pro entitlements across the app.
 * UI & ViewModels read [tier] only, allowing full Free/Pro testing before
 * Google Play Billing is connected in `src/play/`.
 */
interface EntitlementRepository {
    val tier: StateFlow<AppTier>
    val source: StateFlow<EntitlementSource>
    val selectedPlan: StateFlow<BillingPlanOption>
    val billingCatalog: StateFlow<BillingCatalogState>
    val isBillingLive: Boolean

    suspend fun setPreviewTier(tier: AppTier)

    suspend fun selectPlan(plan: BillingPlanOption)

    suspend fun purchaseOrPreviewUpgrade(plan: BillingPlanOption, activity: Activity? = null): Result<AppTier>

    suspend fun restorePurchases(): Result<AppTier>

    suspend fun refreshEntitlements()
}
