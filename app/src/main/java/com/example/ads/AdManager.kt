package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback

object AdConfig {
    // Production AdMob IDs configured for Hexa-Ball Escape (com.minutetoplay.hexaballescape)
    const val PROD_APP_ID = "ca-app-pub-6160291948538914~6011564792"
    private const val PROD_APP_OPEN = "ca-app-pub-6160291948538914/4966076436"
    private const val PROD_BANNER = "ca-app-pub-6160291948538914/3653508111"
    private const val PROD_INTERSTITIAL = "ca-app-pub-6160291948538914/8362909313"
    private const val PROD_NATIVE = "ca-app-pub-6160291948538914/1949544206"
    private const val PROD_REWARDED = "ca-app-pub-6160291948538914/8905321445"
    private const val PROD_REWARDED_INTERSTITIAL = "ca-app-pub-6160291948538914/6223317788"

    // Google official test ad unit IDs used automatically in DEBUG builds
    private const val TEST_APP_OPEN = "ca-app-pub-3940256099942544/9257395921"
    private const val TEST_BANNER = "ca-app-pub-3940256099942544/6300978111"
    private const val TEST_INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
    private const val TEST_NATIVE = "ca-app-pub-3940256099942544/2247696110"
    private const val TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917"
    private const val TEST_REWARDED_INTERSTITIAL = "ca-app-pub-3940256099942544/5354046379"

    val useTestAds: Boolean = BuildConfig.DEBUG

    val appOpenId: String get() = if (useTestAds) TEST_APP_OPEN else PROD_APP_OPEN
    val bannerId: String get() = if (useTestAds) TEST_BANNER else PROD_BANNER
    val interstitialId: String get() = if (useTestAds) TEST_INTERSTITIAL else PROD_INTERSTITIAL
    val nativeId: String get() = if (useTestAds) TEST_NATIVE else PROD_NATIVE
    val rewardedId: String get() = if (useTestAds) TEST_REWARDED else PROD_REWARDED
    val rewardedInterstitialId: String
        get() = if (useTestAds) TEST_REWARDED_INTERSTITIAL else PROD_REWARDED_INTERSTITIAL
}

class AdManager(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private var initialized = false
    private var isShowingFullScreenAd = false

    private var appOpenAd: AppOpenAd? = null
    private var appOpenLoadTimeMs = 0L
    private var isLoadingAppOpen = false
    private var appOpenRetryCount = 0
    private var lastAppOpenShownMs = 0L

    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false
    private var interstitialRetryCount = 0
    private var completedRunsSinceAd = 0
    private var lastInterstitialShownMs = 0L

    private var rewardedAd: RewardedAd? = null
    private var isLoadingRewarded = false
    private var rewardedRetryCount = 0

    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var isLoadingRewardedInterstitial = false
    private var rewardedInterstitialRetryCount = 0

    fun initialize() {
        if (initialized) return
        initialized = true
        runOnMain {
            runCatching {
                MobileAds.initialize(appContext) { status ->
                    Log.d(TAG, "AdMob initialized (testMode=${AdConfig.useTestAds}, adapters=${status.adapterStatusMap.size})")
                    loadAppOpen()
                    loadInterstitial()
                    loadRewarded()
                    loadRewardedInterstitial()
                }
            }.onFailure {
                Log.w(TAG, "AdMob initialization skipped: ${it.message}")
            }
        }
    }

    // ---------------- App Open Ad ----------------

    private fun isAppOpenAdValid(): Boolean {
        return appOpenAd != null && (System.currentTimeMillis() - appOpenLoadTimeMs) < APP_OPEN_MAX_AGE_MS
    }

    fun loadAppOpen() {
        if (isLoadingAppOpen || isAppOpenAdValid()) return
        isLoadingAppOpen = true
        runOnMain {
            runCatching {
                AppOpenAd.load(
                    appContext,
                    AdConfig.appOpenId,
                    AdRequest.Builder().build(),
                    object : AppOpenAd.AppOpenAdLoadCallback() {
                        override fun onAdLoaded(ad: AppOpenAd) {
                            appOpenAd = ad
                            appOpenLoadTimeMs = System.currentTimeMillis()
                            isLoadingAppOpen = false
                            appOpenRetryCount = 0
                            Log.d(TAG, "AppOpen loaded")
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            appOpenAd = null
                            isLoadingAppOpen = false
                            Log.w(TAG, "AppOpen failed (${error.code}): ${error.message}")
                            scheduleRetry(appOpenRetryCount++) { loadAppOpen() }
                        }
                    }
                )
            }.onFailure {
                isLoadingAppOpen = false
            }
        }
    }

    fun showAppOpenIfReady(activity: Activity, forceIgnoreCooldown: Boolean = false) {
        if (isShowingFullScreenAd || activity.isFinishing || activity.isDestroyed) return
        val cooldownPassed = forceIgnoreCooldown ||
            (System.currentTimeMillis() - lastAppOpenShownMs) >= APP_OPEN_COOLDOWN_MS
        if (!cooldownPassed) return

        val ad = if (isAppOpenAdValid()) appOpenAd else {
            appOpenAd = null
            loadAppOpen()
            null
        } ?: return

        runOnMain {
            isShowingFullScreenAd = true
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdShowedFullScreenContent() {
                    lastAppOpenShownMs = System.currentTimeMillis()
                }

                override fun onAdDismissedFullScreenContent() {
                    appOpenAd = null
                    isShowingFullScreenAd = false
                    loadAppOpen()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    appOpenAd = null
                    isShowingFullScreenAd = false
                    Log.w(TAG, "AppOpen show failed: ${error.message}")
                    loadAppOpen()
                }
            }
            ad.show(activity)
        }
    }

    // ---------------- Interstitial Ad ----------------

    fun loadInterstitial() {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        runOnMain {
            runCatching {
                InterstitialAd.load(
                    appContext,
                    AdConfig.interstitialId,
                    AdRequest.Builder().build(),
                    object : InterstitialAdLoadCallback() {
                        override fun onAdLoaded(ad: InterstitialAd) {
                            interstitialAd = ad
                            isLoadingInterstitial = false
                            interstitialRetryCount = 0
                            Log.d(TAG, "Interstitial loaded")
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            interstitialAd = null
                            isLoadingInterstitial = false
                            Log.w(TAG, "Interstitial failed (${error.code}): ${error.message}")
                            scheduleRetry(interstitialRetryCount++) { loadInterstitial() }
                        }
                    }
                )
            }.onFailure {
                isLoadingInterstitial = false
            }
        }
    }

    /** Frequency-capped interstitial ONLY between completed sessions — never mid-gameplay. */
    fun onSessionFinishedShowInterstitial(activity: Activity?, onDone: () -> Unit) {
        completedRunsSinceAd++
        val now = System.currentTimeMillis()
        val cooldownPassed = (now - lastInterstitialShownMs) >= INTERSTITIAL_COOLDOWN_MS
        val ad = interstitialAd
        if (
            activity != null &&
            !activity.isFinishing &&
            !activity.isDestroyed &&
            !isShowingFullScreenAd &&
            ad != null &&
            completedRunsSinceAd >= 2 &&
            cooldownPassed
        ) {
            runOnMain {
                isShowingFullScreenAd = true
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdShowedFullScreenContent() {
                        lastInterstitialShownMs = System.currentTimeMillis()
                        completedRunsSinceAd = 0
                    }

                    override fun onAdDismissedFullScreenContent() {
                        interstitialAd = null
                        isShowingFullScreenAd = false
                        loadInterstitial()
                        onDone()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        interstitialAd = null
                        isShowingFullScreenAd = false
                        Log.w(TAG, "Interstitial show failed: ${error.message}")
                        loadInterstitial()
                        onDone()
                    }
                }
                ad.show(activity)
            }
        } else {
            if (ad == null) loadInterstitial()
            onDone()
        }
    }

    // ---------------- Rewarded & Rewarded Interstitial ----------------

    fun loadRewarded() {
        if (isLoadingRewarded || rewardedAd != null) return
        isLoadingRewarded = true
        runOnMain {
            runCatching {
                RewardedAd.load(
                    appContext,
                    AdConfig.rewardedId,
                    AdRequest.Builder().build(),
                    object : RewardedAdLoadCallback() {
                        override fun onAdLoaded(ad: RewardedAd) {
                            rewardedAd = ad
                            isLoadingRewarded = false
                            rewardedRetryCount = 0
                            Log.d(TAG, "Rewarded loaded")
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            rewardedAd = null
                            isLoadingRewarded = false
                            Log.w(TAG, "Rewarded failed (${error.code}): ${error.message}")
                            scheduleRetry(rewardedRetryCount++) { loadRewarded() }
                        }
                    }
                )
            }.onFailure {
                isLoadingRewarded = false
            }
        }
    }

    fun loadRewardedInterstitial() {
        if (isLoadingRewardedInterstitial || rewardedInterstitialAd != null) return
        isLoadingRewardedInterstitial = true
        runOnMain {
            runCatching {
                RewardedInterstitialAd.load(
                    appContext,
                    AdConfig.rewardedInterstitialId,
                    AdRequest.Builder().build(),
                    object : RewardedInterstitialAdLoadCallback() {
                        override fun onAdLoaded(ad: RewardedInterstitialAd) {
                            rewardedInterstitialAd = ad
                            isLoadingRewardedInterstitial = false
                            rewardedInterstitialRetryCount = 0
                            Log.d(TAG, "RewardedInterstitial loaded")
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            rewardedInterstitialAd = null
                            isLoadingRewardedInterstitial = false
                            Log.w(TAG, "RewardedInterstitial failed (${error.code}): ${error.message}")
                            scheduleRetry(rewardedInterstitialRetryCount++) { loadRewardedInterstitial() }
                        }
                    }
                )
            }.onFailure {
                isLoadingRewardedInterstitial = false
            }
        }
    }

    fun isAnyRewardedReady(): Boolean = rewardedAd != null || rewardedInterstitialAd != null

    fun showRewarded(
        activity: Activity?,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit
    ) {
        if (isShowingFullScreenAd || activity == null || activity.isFinishing || activity.isDestroyed) {
            onUnavailable()
            return
        }

        val ad = rewardedAd
        if (ad != null) {
            runOnMain {
                var earned = false
                isShowingFullScreenAd = true
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        rewardedAd = null
                        isShowingFullScreenAd = false
                        loadRewarded()
                        if (earned) onRewardEarned()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        rewardedAd = null
                        isShowingFullScreenAd = false
                        Log.w(TAG, "Rewarded show failed: ${error.message}")
                        loadRewarded()
                        onUnavailable()
                    }
                }
                ad.show(activity) { earned = true }
            }
            return
        }

        // Fall back to Rewarded Interstitial if available
        val ri = rewardedInterstitialAd
        if (ri != null) {
            runOnMain {
                var earned = false
                isShowingFullScreenAd = true
                ri.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() {
                        rewardedInterstitialAd = null
                        isShowingFullScreenAd = false
                        loadRewardedInterstitial()
                        if (earned) onRewardEarned()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        rewardedInterstitialAd = null
                        isShowingFullScreenAd = false
                        Log.w(TAG, "RewardedInterstitial show failed: ${error.message}")
                        loadRewardedInterstitial()
                        onUnavailable()
                    }
                }
                ri.show(activity) { earned = true }
            }
            return
        }

        loadRewarded()
        loadRewardedInterstitial()
        onUnavailable()
    }

    // ---------------- Native Advanced Ad ----------------

    fun loadNativeAd(
        onLoaded: (NativeAd) -> Unit,
        onFailed: () -> Unit = {}
    ) {
        runOnMain {
            runCatching {
                val options = NativeAdOptions.Builder()
                    .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                    .build()
                val loader = AdLoader.Builder(appContext, AdConfig.nativeId)
                    .forNativeAd { ad -> onLoaded(ad) }
                    .withAdListener(object : AdListener() {
                        override fun onAdFailedToLoad(error: LoadAdError) {
                            Log.w(TAG, "NativeAd failed (${error.code}): ${error.message}")
                            onFailed()
                        }
                    })
                    .withNativeAdOptions(options)
                    .build()
                loader.loadAd(AdRequest.Builder().build())
            }.onFailure {
                onFailed()
            }
        }
    }

    fun release() {
        mainHandler.removeCallbacksAndMessages(null)
    }

    private fun scheduleRetry(attempt: Int, action: () -> Unit) {
        if (attempt >= MAX_RETRY_ATTEMPTS) return
        val delayMs = (15_000L * (attempt + 1)).coerceAtMost(60_000L)
        mainHandler.postDelayed({ action() }, delayMs)
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    companion object {
        private const val TAG = "HexaBallAdManager"
        private const val APP_OPEN_MAX_AGE_MS = 4L * 60L * 60L * 1000L // 4 hours per AdMob policy
        private const val APP_OPEN_COOLDOWN_MS = 30_000L
        private const val INTERSTITIAL_COOLDOWN_MS = 45_000L
        private const val MAX_RETRY_ATTEMPTS = 3
    }
}
