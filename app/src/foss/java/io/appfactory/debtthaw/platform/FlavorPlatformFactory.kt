package io.appfactory.debtthaw.platform

import android.content.Context

object FlavorPlatformFactory {
    fun createAccountAuthRepository(context: Context): AccountAuthRepository {
        context.applicationContext
        return PlatformAccountAuthRepository()
    }

    fun createAiAdvisorRepository(context: Context): AiAdvisorRepository {
        context.applicationContext
        return PlatformAiAdvisorRepository()
    }
}
