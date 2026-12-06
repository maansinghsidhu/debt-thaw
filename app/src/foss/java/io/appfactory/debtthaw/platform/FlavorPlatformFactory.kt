package io.appfactory.debtthaw.platform

import android.content.Context

object FlavorPlatformFactory {
    fun createEntitlementRepository(context: Context): EntitlementRepository =
        LocalPreviewEntitlementRepository(context.applicationContext)

    fun createAccountAuthRepository(context: Context): AccountAuthRepository {
        context.applicationContext
        return PlatformAccountAuthRepository()
    }

    fun createCloudSyncRepository(context: Context): CloudSyncRepository {
        context.applicationContext
        return PlatformCloudSyncRepository()
    }

    fun createAiAdvisorRepository(context: Context): AiAdvisorRepository =
        PlatformAiAdvisorRepository(context.applicationContext)

    fun createInAppReviewHelper(): InAppReviewHelper = PlatformInAppReviewHelper()
}
