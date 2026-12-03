package io.appfactory.debtthaw.platform

import android.content.Context

object FlavorPlatformFactory {
    fun createAccountAuthRepository(context: Context): AccountAuthRepository =
        PlatformAccountAuthRepository(context.applicationContext)

    fun createCloudSyncRepository(context: Context): CloudSyncRepository =
        PlatformCloudSyncRepository(context.applicationContext)

    fun createAiAdvisorRepository(context: Context): AiAdvisorRepository =
        PlatformAiAdvisorRepository(context.applicationContext)

    fun createInAppReviewHelper(): InAppReviewHelper = PlatformInAppReviewHelper()
}
