package io.appfactory.debtthaw.platform

import android.app.Activity
import com.google.android.play.core.review.ReviewManagerFactory

class PlatformInAppReviewHelper : InAppReviewHelper {
    override fun requestReviewIfEligible(activity: Activity) {
        val reviewManager = ReviewManagerFactory.create(activity)
        reviewManager.requestReviewFlow().addOnCompleteListener { request ->
            if (request.isSuccessful && !activity.isFinishing && !activity.isDestroyed) {
                reviewManager.launchReviewFlow(activity, request.result)
            }
        }
    }
}
