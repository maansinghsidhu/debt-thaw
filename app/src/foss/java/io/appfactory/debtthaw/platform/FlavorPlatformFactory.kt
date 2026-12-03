package io.appfactory.debtthaw.platform

import android.content.Context

object FlavorPlatformFactory {
    fun createAccountAuthRepository(context: Context): AccountAuthRepository {
        context.applicationContext
        return PlatformAccountAuthRepository()
    }

    fun createCloudSyncRepository(context: Context): CloudSyncRepository {
        context.applicationContext
        return PlatformCloudSyncRepository()
    }

    fun createAiAdvisorRepository(context: Context): AiAdvisorRepository {
        context.applicationContext
        return PlatformAiAdvisorRepository()
    }

    fun createInAppReviewHelper(): InAppReviewHelper = PlatformInAppReviewHelper()
}
