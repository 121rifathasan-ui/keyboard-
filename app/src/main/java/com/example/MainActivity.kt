package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.UnityAdManager
import com.example.ads.UnityBannerAdBar
import com.example.ui.LipiViewModel
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.GuideAndSnippetsScreen
import com.example.ui.screens.LanguagesScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.SetupAndTestScreen
import com.example.ui.theme.KeyoraKeyboardTheme
import kotlinx.coroutines.launch

private enum class AppTab(
    val key: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    SETUP(
        key = MainActivity.TAB_SETUP,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Keyboard,
        unselectedIcon = Icons.Outlined.Keyboard,
        testTag = "nav_setup",
    ),
    LANGUAGES(
        key = MainActivity.TAB_LANGUAGES,
        labelRes = R.string.nav_languages,
        selectedIcon = Icons.Rounded.Language,
        unselectedIcon = Icons.Outlined.Language,
        testTag = "nav_languages",
    ),
    CUSTOMIZE(
        key = MainActivity.TAB_CUSTOMIZE,
        labelRes = R.string.nav_customize,
        selectedIcon = Icons.Rounded.Palette,
        unselectedIcon = Icons.Outlined.Palette,
        testTag = "nav_customize",
    ),
    GUIDE(
        key = MainActivity.TAB_GUIDE,
        labelRes = R.string.nav_guide,
        selectedIcon = Icons.Rounded.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_guide",
    ),
}

class MainActivity : ComponentActivity() {

    private var launchRouteTab by mutableStateOf<String?>(null)
    private var launchRequestMic by mutableStateOf(false)
    private var intentEventSeq by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        UnityAdManager.requestLaunchInterstitial(this)
        consumeIntentExtras(intent)
        setContent {
            KeyoraKeyboardTheme {
                KeyoraCompanionApp(
                    requestedTabKey = launchRouteTab,
                    requestedMicPrompt = launchRequestMic,
                    intentEventSeq = intentEventSeq,
                    onConsumedRoute = {
                        launchRouteTab = null
                        launchRequestMic = false
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        UnityAdManager.attachActivity(this)
    }

    override fun onDestroy() {
        UnityAdManager.detachActivity(this)
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeIntentExtras(intent)
    }

    private fun consumeIntentExtras(intent: Intent?) {
        if (intent == null) return
        val tab = intent.getStringExtra(EXTRA_OPEN_TAB)
        val requestMic = intent.getBooleanExtra(EXTRA_REQUEST_MIC, false)
        if (tab != null || requestMic) {
            launchRouteTab = tab
            launchRequestMic = requestMic
            intentEventSeq += 1
        }
    }

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        const val EXTRA_REQUEST_MIC = "extra_request_mic"
        const val TAB_SETUP = "setup"
        const val TAB_LANGUAGES = "languages"
        const val TAB_CUSTOMIZE = "customize"
        const val TAB_GUIDE = "guide"
    }
}

@Composable
private fun KeyoraCompanionApp(
    requestedTabKey: String?,
    requestedMicPrompt: Boolean,
    intentEventSeq: Int,
    onConsumedRoute: () -> Unit,
    viewModel: LipiViewModel = viewModel(),
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(AppTab.SETUP) }
    var showPrivacyPolicy by rememberSaveable { mutableStateOf(false) }
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
    val testPadText by viewModel.testPadText.collectAsStateWithLifecycle()
    val sandboxInput by viewModel.phoneticSandboxInput.collectAsStateWithLifecycle()
    val newSnippetInput by viewModel.newSnippetInput.collectAsStateWithLifecycle()
    val languageSearchQuery by viewModel.languageSearchQuery.collectAsStateWithLifecycle()

    val showRewardedSupportAd: () -> Unit = {
        UnityAdManager.showRewarded(
            activity = activity,
            onRewardEarned = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("ধন্যবাদ! রিওয়ার্ড ভিডিও দেখা সম্পন্ন হয়েছে ✓")
                }
            },
            onUnavailable = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("অ্যাড লোড হচ্ছে, একটু পর আবার চেষ্টা করুন।")
                }
            },
        )
    }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPermission = granted
    }

    LaunchedEffect(intentEventSeq) {
        if (requestedTabKey != null) {
            AppTab.entries.firstOrNull { it.key == requestedTabKey }?.let {
                currentTab = it
            }
        }
        if (requestedMicPrompt && !hasMicPermission) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
        if (requestedTabKey != null || requestedMicPrompt) {
            onConsumedRoute()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshImeStatus()
        hasMicPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
    }

    BackHandler(enabled = showPrivacyPolicy || currentTab != AppTab.SETUP) {
        if (showPrivacyPolicy) {
            showPrivacyPolicy = false
        } else {
            currentTab = AppTab.SETUP
        }
    }

    if (showPrivacyPolicy) {
        PrivacyPolicyScreen(onBack = { showPrivacyPolicy = false })
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    UnityBannerAdBar()
                    if (!useRail) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            val navColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (currentTab != tab && (tab == AppTab.CUSTOMIZE || tab == AppTab.GUIDE)) {
                                            UnityAdManager.showInterstitial(
                                                activity = activity,
                                                respectPassiveCooldown = true,
                                            )
                                        }
                                        currentTab = tab
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    colors = navColors,
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        val railColors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (currentTab != tab && (tab == AppTab.CUSTOMIZE || tab == AppTab.GUIDE)) {
                                        UnityAdManager.showInterstitial(
                                            activity = activity,
                                            respectPassiveCooldown = true,
                                        )
                                    }
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = railColors,
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val contentModifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize()

                    when (currentTab) {
                        AppTab.SETUP -> SetupAndTestScreen(
                            imeStatus = imeStatus,
                            preferences = preferences,
                            hasMicPermission = hasMicPermission,
                            testPadText = testPadText,
                            onTestPadTextChange = viewModel::updateTestPadText,
                            onRefreshStatus = viewModel::refreshImeStatus,
                            onRequestMicPermission = {
                                if (!hasMicPermission) {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            onWatchRewardedAd = showRewardedSupportAd,
                            onOpenPrivacyPolicy = { showPrivacyPolicy = true },
                            modifier = contentModifier,
                        )
                        AppTab.LANGUAGES -> LanguagesScreen(
                            preferences = preferences,
                            searchQuery = languageSearchQuery,
                            onSearchQueryChange = viewModel::updateLanguageSearchQuery,
                            onAddLanguage = { langId ->
                                viewModel.addLanguage(langId)
                                UnityAdManager.showInterstitial(
                                    activity = activity,
                                    respectPassiveCooldown = false,
                                )
                            },
                            onRemoveLanguage = { langId ->
                                viewModel.removeLanguage(langId)
                                UnityAdManager.showInterstitial(
                                    activity = activity,
                                    respectPassiveCooldown = false,
                                )
                            },
                            onSetActiveLanguage = viewModel::setActiveLanguage,
                            modifier = contentModifier,
                        )
                        AppTab.CUSTOMIZE -> CustomizeScreen(
                            preferences = preferences,
                            viewModel = viewModel,
                            onThemeChanged = {
                                UnityAdManager.showInterstitial(
                                    activity = activity,
                                    respectPassiveCooldown = false,
                                )
                            },
                            onLayoutOptionChanged = {
                                UnityAdManager.showInterstitial(
                                    activity = activity,
                                    respectPassiveCooldown = true,
                                )
                            },
                            onWatchRewardedAd = showRewardedSupportAd,
                            modifier = contentModifier,
                        )
                        AppTab.GUIDE -> GuideAndSnippetsScreen(
                            preferences = preferences,
                            sandboxInput = sandboxInput,
                            newSnippetInput = newSnippetInput,
                            onSandboxInputChange = viewModel::updatePhoneticSandbox,
                            onNewSnippetInputChange = viewModel::updateNewSnippetInput,
                            onAddSnippet = {
                                viewModel.addSnippet()
                                UnityAdManager.showInterstitial(
                                    activity = activity,
                                    respectPassiveCooldown = true,
                                )
                            },
                            onRemoveSnippet = { snippet ->
                                viewModel.removeSnippet(snippet)
                                UnityAdManager.showInterstitial(
                                    activity = activity,
                                    respectPassiveCooldown = true,
                                )
                            },
                            onOpenPrivacyPolicy = { showPrivacyPolicy = true },
                            modifier = contentModifier,
                        )
                    }
                }
            }
        }
    }
}
