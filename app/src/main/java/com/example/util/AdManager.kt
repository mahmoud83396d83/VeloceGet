package com.example.util

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AdManager {
    private const val TAG = "AdManager"
    
    // User Provided AdMob Credentials
    const val APP_ID = "ca-app-pub-1270885163968679~7052770724"
    const val INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-1270885163968679/6446954426"

    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false

    private val _isAdReady = MutableStateFlow(false)
    val isAdReady: StateFlow<Boolean> = _isAdReady.asStateFlow()

    fun initialize(context: Context) {
        try {
            MobileAds.initialize(context) {
                Log.d(TAG, "MobileAds initialized successfully.")
                loadInterstitialAd(context)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing MobileAds", e)
        }
    }

    fun loadInterstitialAd(context: Context) {
        if (interstitialAd != null || isLoading) {
            return
        }

        isLoading = true
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            context.applicationContext,
            INTERSTITIAL_AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded successfully.")
                    interstitialAd = ad
                    isLoading = false
                    _isAdReady.value = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.w(TAG, "Interstitial ad failed to load: ${error.message}")
                    interstitialAd = null
                    isLoading = false
                    _isAdReady.value = false
                }
            }
        )
    }

    /**
     * Shows the interstitial ad if ready.
     * If ready -> shows ad -> on dismiss or fail -> calls onComplete()
     * If not ready -> directly calls onComplete() so video plays seamlessly.
     */
    fun showInterstitialIfReady(activity: Activity, onComplete: () -> Unit) {
        val ad = interstitialAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Ad dismissed by user.")
                    interstitialAd = null
                    _isAdReady.value = false
                    loadInterstitialAd(activity)
                    onComplete()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Ad failed to show: ${adError.message}")
                    interstitialAd = null
                    _isAdReady.value = false
                    loadInterstitialAd(activity)
                    onComplete()
                }

                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Ad showed full screen.")
                    interstitialAd = null
                    _isAdReady.value = false
                }
            }
            ad.show(activity)
        } else {
            Log.d(TAG, "Ad is not ready yet. Proceeding directly with video.")
            // Retry loading for next time
            loadInterstitialAd(activity)
            onComplete()
        }
    }
}
