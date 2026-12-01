package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LipiViewModel
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.GuideAndSnippetsScreen
import com.example.ui.screens.SetupAndTestScreen
import com.example.ui.theme.LipiKeyboardTheme

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    SETUP(
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Keyboard,
        unselectedIcon = Icons.Outlined.Keyboard,
        testTag = "nav_setup",
    ),
    CUSTOMIZE(
        labelRes = R.string.nav_customize,
        selectedIcon = Icons.Rounded.Palette,
        unselectedIcon = Icons.Outlined.Palette,
        testTag = "nav_customize",
    ),
    GUIDE(
        labelRes = R.string.nav_guide,
        selectedIcon = Icons.Rounded.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_guide",
    ),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LipiKeyboardTheme {
                LipiCompanionApp()
            }
        }
    }
}

@Composable
private fun LipiCompanionApp(
    viewModel: LipiViewModel = viewModel(),
) {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.SETUP) }
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
    val testPadText by viewModel.testPadText.collectAsStateWithLifecycle()
    val sandboxInput by viewModel.phoneticSandboxInput.collectAsStateWithLifecycle()
    val newSnippetInput by viewModel.newSnippetInput.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshImeStatus()
    }

    BackHandler(enabled = currentTab != AppTab.SETUP) {
        currentTab = AppTab.SETUP
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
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
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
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
                            testPadText = testPadText,
                            onTestPadTextChange = viewModel::updateTestPadText,
                            onRefreshStatus = viewModel::refreshImeStatus,
                            modifier = contentModifier,
                        )
                        AppTab.CUSTOMIZE -> CustomizeScreen(
                            preferences = preferences,
                            viewModel = viewModel,
                            modifier = contentModifier,
                        )
                        AppTab.GUIDE -> GuideAndSnippetsScreen(
                            preferences = preferences,
                            sandboxInput = sandboxInput,
                            newSnippetInput = newSnippetInput,
                            onSandboxInputChange = viewModel::updatePhoneticSandbox,
                            onNewSnippetInputChange = viewModel::updateNewSnippetInput,
                            onAddSnippet = viewModel::addSnippet,
                            onRemoveSnippet = viewModel::removeSnippet,
                            modifier = contentModifier,
                        )
                    }
                }
            }
        }
    }
}
