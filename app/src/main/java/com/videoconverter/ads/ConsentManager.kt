package com.videoconverter.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages Google User Messaging Platform (UMP) consent for GDPR / EEA / UK / regulated regions.
 * Ensures MobileAds is only initialized and ads are only requested once canRequestAds is true.
 */
class ConsentManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(appContext)

    private val _canRequestAds = MutableStateFlow(runCatching { consentInformation.canRequestAds() }.getOrDefault(false))
    val canRequestAdsFlow: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isPrivacyOptionsRequired = MutableStateFlow(readPrivacyOptionsRequired())
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    val canRequestAds: Boolean
        get() = runCatching { consentInformation.canRequestAds() }
            .getOrDefault(false)
            .also { _canRequestAds.value = it }

    private fun readPrivacyOptionsRequired(): Boolean {
        return runCatching {
            consentInformation.privacyOptionsRequirementStatus == PrivacyOptionsRequirementStatus.REQUIRED
        }.getOrDefault(false)
    }

    private fun syncState() {
        _canRequestAds.value = runCatching { consentInformation.canRequestAds() }.getOrDefault(false)
        _isPrivacyOptionsRequired.value = readPrivacyOptionsRequired()
    }

    /**
     * Requests a consent info update and displays the consent form if required.
     * Call on every app launch from MainActivity.onCreate().
     */
    fun gatherConsent(
        activity: Activity,
        onConsentGatheringComplete: (FormError?) -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            syncState()
            onConsentGatheringComplete(null)
            return
        }

        // For testing EEA geography outside Europe, attach ConsentDebugSettings here
        // with your test device hashed ID (never ship forced debug geography in release).
        val params = ConsentRequestParameters.Builder()
            .setTagForUnderAgeOfConsent(false)
            .build()

        try {
            consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                {
                    if (activity.isFinishing || activity.isDestroyed) {
                        syncState()
                        onConsentGatheringComplete(null)
                        return@requestConsentInfoUpdate
                    }
                    syncState()
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        syncState()
                        if (formError != null) {
                            Log.w(TAG, "Consent form error [${formError.errorCode}]: ${formError.message}")
                        }
                        onConsentGatheringComplete(formError)
                    }
                },
                { requestConsentError ->
                    syncState()
                    Log.w(
                        TAG,
                        "Consent info update failed [${requestConsentError.errorCode}]: ${requestConsentError.message}"
                    )
                    onConsentGatheringComplete(requestConsentError)
                }
            )
        } catch (t: Throwable) {
            syncState()
            Log.e(TAG, "Error requesting UMP consent info update", t)
            onConsentGatheringComplete(null)
        }
    }

    /**
     * Presents the UMP privacy options form so users can update or revoke ad consent choices.
     */
    fun showPrivacyOptionsForm(
        activity: Activity,
        onDismissed: (FormError?) -> Unit
    ) {
        if (activity.isFinishing || activity.isDestroyed) {
            syncState()
            onDismissed(null)
            return
        }
        try {
            UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
                syncState()
                if (formError != null) {
                    Log.w(TAG, "Privacy options form error [${formError.errorCode}]: ${formError.message}")
                }
                onDismissed(formError)
            }
        } catch (t: Throwable) {
            syncState()
            Log.e(TAG, "Error showing UMP privacy options form", t)
            onDismissed(null)
        }
    }

    companion object {
        private const val TAG = "ConsentManager"

        @Volatile
        private var instance: ConsentManager? = null

        fun getInstance(context: Context): ConsentManager {
            return instance ?: synchronized(this) {
                instance ?: ConsentManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
