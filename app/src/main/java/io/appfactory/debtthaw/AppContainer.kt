package io.appfactory.debtthaw

import android.content.Context
import io.appfactory.debtthaw.data.local.DebtThawDatabase
import io.appfactory.debtthaw.data.preferences.UserPreferencesRepository
import io.appfactory.debtthaw.data.repository.DebtThawRepository
import io.appfactory.debtthaw.platform.AccountAuthRepository
import io.appfactory.debtthaw.platform.AiAdvisorRepository
import io.appfactory.debtthaw.platform.CloudSyncRepository
import io.appfactory.debtthaw.platform.EntitlementRepository
import io.appfactory.debtthaw.platform.FlavorPlatformFactory
import io.appfactory.debtthaw.platform.InAppReviewHelper
import io.appfactory.debtthaw.platform.LocalPreviewEntitlementRepository
import io.appfactory.debtthaw.platform.PdfScheduleExporter

class AppContainer(val appContext: Context) {
    val database: DebtThawDatabase by lazy { DebtThawDatabase.build(appContext) }
    val repository: DebtThawRepository by lazy { DebtThawRepository(database) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(appContext) }
    val entitlementRepository: EntitlementRepository by lazy { LocalPreviewEntitlementRepository(appContext) }
    val accountAuthRepository: AccountAuthRepository by lazy {
        FlavorPlatformFactory.createAccountAuthRepository(appContext)
    }
    val cloudSyncRepository: CloudSyncRepository by lazy {
        FlavorPlatformFactory.createCloudSyncRepository(appContext)
    }
    val aiAdvisorRepository: AiAdvisorRepository by lazy {
        FlavorPlatformFactory.createAiAdvisorRepository(appContext)
    }
    val inAppReviewHelper: InAppReviewHelper by lazy {
        FlavorPlatformFactory.createInAppReviewHelper()
    }
    val pdfScheduleExporter: PdfScheduleExporter by lazy { PdfScheduleExporter(appContext) }
}
