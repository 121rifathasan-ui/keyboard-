package com.example.ads

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import com.example.BuildConfig
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsLoadOptions
import com.unity3d.ads.UnityAdsShowOptions
import com.unity3d.services.banners.BannerErrorCode
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

object UnityAdConfig {
    const val GAME_ID = "800497705"
    const val BANNER_AD_UNIT = "BP_Banner_Android"
    const val INTERSTITIAL_AD_UNIT = "BP_Interstitial_Android"
    const val REWARDED_AD_UNIT = "BP_Rewarded_Android"
    val TEST_MODE: Boolean get() = BuildConfig.DEBUG
    const val PASSIVE_INTERSTITIAL_COOLDOWN_MS = 18_000L
}

object UnityAdManager {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var currentActivityRef: WeakReference<Activity>? = null

    private var isInitializing = false
    private var isInterstitialLoaded = false
    private var isInterstitialLoading = false
    private var isRewardedLoaded = false
    private var isRewardedLoading = false
    private var isShowingAd = false

    private var hasShownLaunchInterstitial = false
    private var pendingShowInterstitial = false
    private var pendingRewardCallback: (() -> Unit)? = null
    private var pendingRewardUnavailableCallback: (() -> Unit)? = null
    private var lastPassiveInterstitialShownAt = 0L

    private val _isSdkInitialized = MutableStateFlow(false)
    val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

    private val _isRewardedReady = MutableStateFlow(false)
    val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

    fun attachActivity(activity: Activity) {
        currentActivityRef = WeakReference(activity)
        initialize(activity.applicationContext)
    }

    fun detachActivity(activity: Activity) {
        if (currentActivityRef?.get() === activity) {
            currentActivityRef = null
        }
    }

    private val isRobolectricEnvironment: Boolean
        get() = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    fun initialize(context: Context) {
        if (isRobolectricEnvironment) return
        try {
            if (!UnityAds.isSupported) return
            if (UnityAds.isInitialized) {
                _isSdkInitialized.value = true
                preloadAds()
                return
            }
            if (isInitializing) return
            isInitializing = true

            UnityAds.initialize(
                context.applicationContext,
                UnityAdConfig.GAME_ID,
                UnityAdConfig.TEST_MODE,
                object : IUnityAdsInitializationListener {
                    override fun onInitializationComplete() {
                        mainHandler.post {
                            isInitializing = false
                            _isSdkInitialized.value = true
                            preloadAds()
                        }
                    }

                    override fun onInitializationFailed(
                        error: UnityAds.UnityAdsInitializationError?,
                        message: String?,
                    ) {
                        mainHandler.post {
                            isInitializing = false
                            pendingShowInterstitial = false
                            pendingRewardCallback = null
                            pendingRewardUnavailableCallback?.invoke()
                            pendingRewardUnavailableCallback = null
                        }
                    }
                },
            )
        } catch (_: Throwable) {
            isInitializing = false
        }
    }

    fun requestLaunchInterstitial(activity: Activity) {
        attachActivity(activity)
        if (hasShownLaunchInterstitial) return
        hasShownLaunchInterstitial = true
        showInterstitial(activity = activity, respectPassiveCooldown = false)
    }

    fun showInterstitial(
        activity: Activity? = currentActivityRef?.get(),
        respectPassiveCooldown: Boolean = false,
    ) {
        val targetActivity = activity ?: currentActivityRef?.get() ?: return
        if (targetActivity.isFinishing || targetActivity.isDestroyed) return
        if (isShowingAd) return

        val now = System.currentTimeMillis()
        if (respectPassiveCooldown &&
            (now - lastPassiveInterstitialShownAt) < UnityAdConfig.PASSIVE_INTERSTITIAL_COOLDOWN_MS
        ) {
            return
        }

        if (isRobolectricEnvironment) return
        try {
            if (!UnityAds.isSupported) return
            if (!UnityAds.isInitialized) {
                pendingShowInterstitial = true
                initialize(targetActivity.applicationContext)
                return
            }

            if (isInterstitialLoaded) {
                displayInterstitialNow(targetActivity)
            } else {
                pendingShowInterstitial = true
                loadInterstitial()
            }
        } catch (_: Throwable) {
            pendingShowInterstitial = false
        }
    }

    fun showRewarded(
        activity: Activity? = currentActivityRef?.get(),
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit = {},
    ) {
        val targetActivity = activity ?: currentActivityRef?.get()
        if (targetActivity == null || targetActivity.isFinishing || targetActivity.isDestroyed || isShowingAd) {
            onUnavailable()
            return
        }

        if (isRobolectricEnvironment) {
            onUnavailable()
            return
        }
        try {
            if (!UnityAds.isSupported) {
                onUnavailable()
                return
            }
            if (!UnityAds.isInitialized) {
                pendingRewardCallback = onRewardEarned
                pendingRewardUnavailableCallback = onUnavailable
                initialize(targetActivity.applicationContext)
                return
            }

            if (isRewardedLoaded) {
                displayRewardedNow(targetActivity, onRewardEarned, onUnavailable)
            } else {
                pendingRewardCallback = onRewardEarned
                pendingRewardUnavailableCallback = onUnavailable
                loadRewarded()
            }
        } catch (_: Throwable) {
            onUnavailable()
        }
    }

    fun preloadAds() {
        loadInterstitial()
        loadRewarded()
    }

    private fun loadInterstitial() {
        try {
            if (!UnityAds.isInitialized || isInterstitialLoaded || isInterstitialLoading) return
            isInterstitialLoading = true
            UnityAds.load(
                UnityAdConfig.INTERSTITIAL_AD_UNIT,
                UnityAdsLoadOptions(),
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String?) {
                        mainHandler.post {
                            isInterstitialLoading = false
                            isInterstitialLoaded = true
                            if (pendingShowInterstitial) {
                                pendingShowInterstitial = false
                                val act = currentActivityRef?.get()
                                if (act != null && !act.isFinishing && !act.isDestroyed && !isShowingAd) {
                                    displayInterstitialNow(act)
                                }
                            }
                        }
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String?,
                        error: UnityAds.UnityAdsLoadError?,
                        message: String?,
                    ) {
                        mainHandler.post {
                            isInterstitialLoading = false
                            isInterstitialLoaded = false
                            pendingShowInterstitial = false
                        }
                    }
                },
            )
        } catch (_: Throwable) {
            isInterstitialLoading = false
        }
    }

    private fun displayInterstitialNow(activity: Activity) {
        if (activity.isFinishing || activity.isDestroyed || isShowingAd) return
        try {
            isShowingAd = true
            isInterstitialLoaded = false
            pendingShowInterstitial = false
            lastPassiveInterstitialShownAt = System.currentTimeMillis()
            UnityAds.show(
                activity,
                UnityAdConfig.INTERSTITIAL_AD_UNIT,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowStart(placementId: String?) = Unit
                    override fun onUnityAdsShowClick(placementId: String?) = Unit

                    override fun onUnityAdsShowComplete(
                        placementId: String?,
                        state: UnityAds.UnityAdsShowCompletionState?,
                    ) {
                        mainHandler.post {
                            isShowingAd = false
                            loadInterstitial()
                        }
                    }

                    override fun onUnityAdsShowFailure(
                        placementId: String?,
                        error: UnityAds.UnityAdsShowError?,
                        message: String?,
                    ) {
                        mainHandler.post {
                            isShowingAd = false
                            loadInterstitial()
                        }
                    }
                },
            )
        } catch (_: Throwable) {
            isShowingAd = false
        }
    }

    private fun loadRewarded() {
        try {
            if (!UnityAds.isInitialized || isRewardedLoaded || isRewardedLoading) return
            isRewardedLoading = true
            UnityAds.load(
                UnityAdConfig.REWARDED_AD_UNIT,
                UnityAdsLoadOptions(),
                object : IUnityAdsLoadListener {
                    override fun onUnityAdsAdLoaded(placementId: String?) {
                        mainHandler.post {
                            isRewardedLoading = false
                            isRewardedLoaded = true
                            _isRewardedReady.value = true
                            val rewardCb = pendingRewardCallback
                            val failCb = pendingRewardUnavailableCallback
                            if (rewardCb != null) {
                                pendingRewardCallback = null
                                pendingRewardUnavailableCallback = null
                                val act = currentActivityRef?.get()
                                if (act != null && !act.isFinishing && !act.isDestroyed && !isShowingAd) {
                                    displayRewardedNow(act, rewardCb, failCb ?: {})
                                } else {
                                    failCb?.invoke()
                                }
                            }
                        }
                    }

                    override fun onUnityAdsFailedToLoad(
                        placementId: String?,
                        error: UnityAds.UnityAdsLoadError?,
                        message: String?,
                    ) {
                        mainHandler.post {
                            isRewardedLoading = false
                            isRewardedLoaded = false
                            _isRewardedReady.value = false
                            pendingRewardCallback = null
                            pendingRewardUnavailableCallback?.invoke()
                            pendingRewardUnavailableCallback = null
                        }
                    }
                },
            )
        } catch (_: Throwable) {
            isRewardedLoading = false
        }
    }

    private fun displayRewardedNow(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit,
    ) {
        if (activity.isFinishing || activity.isDestroyed || isShowingAd) {
            onUnavailable()
            return
        }
        try {
            isShowingAd = true
            isRewardedLoaded = false
            _isRewardedReady.value = false
            UnityAds.show(
                activity,
                UnityAdConfig.REWARDED_AD_UNIT,
                UnityAdsShowOptions(),
                object : IUnityAdsShowListener {
                    override fun onUnityAdsShowStart(placementId: String?) = Unit
                    override fun onUnityAdsShowClick(placementId: String?) = Unit

                    override fun onUnityAdsShowComplete(
                        placementId: String?,
                        state: UnityAds.UnityAdsShowCompletionState?,
                    ) {
                        mainHandler.post {
                            isShowingAd = false
                            if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                                onRewardEarned()
                            } else {
                                onUnavailable()
                            }
                            loadRewarded()
                        }
                    }

                    override fun onUnityAdsShowFailure(
                        placementId: String?,
                        error: UnityAds.UnityAdsShowError?,
                        message: String?,
                    ) {
                        mainHandler.post {
                            isShowingAd = false
                            onUnavailable()
                            loadRewarded()
                        }
                    }
                },
            )
        } catch (_: Throwable) {
            isShowingAd = false
            onUnavailable()
        }
    }
}

@Composable
fun UnityBannerAdBar(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return
    val isSdkInitialized by UnityAdManager.isSdkInitialized.collectAsState()
    var isBannerLoaded by remember { mutableStateOf(false) }
    var isBannerExhausted by remember { mutableStateOf(false) }
    var retryAttempt by remember { mutableIntStateOf(0) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val bannerView = remember(activity) {
        try {
            if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true) || !UnityAds.isSupported) {
                null
            } else {
                BannerView(
                    activity,
                    UnityAdConfig.BANNER_AD_UNIT,
                    UnityBannerSize(320, 50),
                ).apply {
                    listener = object : BannerView.IListener {
                        override fun onBannerLoaded(banner: BannerView?) {
                            mainHandler.post {
                                isBannerLoaded = true
                                isBannerExhausted = false
                            }
                        }

                        override fun onBannerShown(banner: BannerView?) {
                            mainHandler.post {
                                isBannerLoaded = true
                                isBannerExhausted = false
                            }
                        }

                        override fun onBannerFailedToLoad(
                            banner: BannerView?,
                            errorInfo: BannerErrorInfo?,
                        ) {
                            mainHandler.post {
                                isBannerLoaded = false
                                val maxRetries = if (errorInfo?.errorCode == BannerErrorCode.NO_FILL) 1 else 3
                                if (retryAttempt < maxRetries) {
                                    retryAttempt += 1
                                } else {
                                    isBannerExhausted = true
                                }
                            }
                        }

                        override fun onBannerClick(banner: BannerView?) = Unit
                        override fun onBannerLeftApplication(banner: BannerView?) = Unit
                    }
                }
            }
        } catch (_: Throwable) {
            null
        }
    } ?: return

    LaunchedEffect(bannerView) {
        UnityAdManager.initialize(activity.applicationContext)
    }

    LaunchedEffect(bannerView, isSdkInitialized, retryAttempt) {
        if (!isSdkInitialized || isBannerExhausted) return@LaunchedEffect
        if (retryAttempt > 0) {
            delay(15_000L * retryAttempt.coerceAtMost(2))
        }
        if (!isBannerLoaded && !isBannerExhausted) {
            try {
                bannerView.load()
            } catch (_: Throwable) {
                isBannerLoaded = false
            }
        }
    }

    DisposableEffect(bannerView) {
        onDispose {
            try {
                (bannerView.parent as? ViewGroup)?.removeView(bannerView)
                bannerView.destroy()
            } catch (_: Throwable) {
                // Safe cleanup
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .animateContentSize()
            .height(if (!isBannerLoaded && isBannerExhausted) 0.dp else 52.dp)
            .testTag("unity_banner_bar"),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { ctx ->
                val bannerHeightPx = (50 * ctx.resources.displayMetrics.density).toInt().coerceAtLeast(1)
                FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        bannerHeightPx,
                    )
                    (bannerView.parent as? ViewGroup)?.removeView(bannerView)
                    addView(
                        bannerView,
                        FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            bannerHeightPx,
                            Gravity.CENTER,
                        ),
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
        )
    }
}
