package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KeyboardPreferences
import com.example.data.WorldLanguages
import com.example.ui.ImeActivationStatus
import com.example.ui.ImeStatusHelper
import com.example.ui.theme.BotanicalSlate
import com.example.ui.theme.DeepBotanical
import com.example.ui.theme.DhakaTerracotta
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg

private enum class TestFieldMode(val label: String) {
    STANDARD("Text / বাংলা"),
    SEARCH("Search Action"),
    NUMERIC("Number Pad"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupAndTestScreen(
    imeStatus: ImeActivationStatus,
    preferences: KeyboardPreferences,
    hasMicPermission: Boolean,
    testPadText: String,
    onTestPadTextChange: (String) -> Unit,
    onRefreshStatus: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onWatchRewardedAd: () -> Unit = {},
    onOpenPrivacyPolicy: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var testFieldMode by remember { mutableStateOf(TestFieldMode.STANDARD) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Editorial Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DeepBotanical, BotanicalSlate, Color(0xFF214A4C))
                        )
                    )
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.lipi_keyboard_icon),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color(0xFFFAF7F2),
                            )
                            Text(
                                text = stringResource(R.string.hero_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFCADCDC),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val badgeText = when {
                            imeStatus.isFullyReady -> stringResource(R.string.status_active)
                            !imeStatus.isEnabled -> stringResource(R.string.status_enable_needed)
                            else -> stringResource(R.string.status_select_needed)
                        }
                        val badgeColor = if (imeStatus.isFullyReady) StatusSuccessBg else StatusWarningBg
                        val badgeTextColor = if (imeStatus.isFullyReady) StatusSuccess else StatusWarning

                        Surface(
                            shape = CircleShape,
                            color = badgeColor,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (imeStatus.isFullyReady) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.Keyboard
                                    },
                                    contentDescription = null,
                                    tint = badgeTextColor,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeTextColor,
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenPrivacyPolicy,
                                modifier = Modifier.testTag("hero_privacy_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PrivacyTip,
                                    contentDescription = "Privacy Policy",
                                    tint = Color(0xFFFAF7F2),
                                )
                            }
                            IconButton(
                                onClick = onRefreshStatus,
                                modifier = Modifier.testTag("refresh_ime_status_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh status",
                                    tint = Color(0xFFFAF7F2),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2-Step Activation Checklist
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Keyboard Activation (২ ধাপে চালু করুন)",
                        style = MaterialTheme.typography.titleLarge,
                    )

                    ActivationStepRow(
                        stepNumber = "1",
                        title = stringResource(R.string.step_1_title),
                        description = stringResource(R.string.step_1_desc),
                        isCompleted = imeStatus.isEnabled,
                        buttonLabel = if (imeStatus.isEnabled) {
                            stringResource(R.string.step_1_done)
                        } else {
                            stringResource(R.string.step_1_action)
                        },
                        buttonIcon = Icons.Rounded.Settings,
                        testTag = "enable_keyboard_button",
                        onClick = { ImeStatusHelper.openInputMethodSettings(context) },
                    )

                    ActivationStepRow(
                        stepNumber = "2",
                        title = stringResource(R.string.step_2_title),
                        description = stringResource(R.string.step_2_desc),
                        isCompleted = imeStatus.isSelected,
                        enabled = imeStatus.isEnabled,
                        buttonLabel = if (imeStatus.isSelected) {
                            stringResource(R.string.step_2_done)
                        } else {
                            stringResource(R.string.step_2_action)
                        },
                        buttonIcon = Icons.Rounded.SwapHoriz,
                        testTag = "select_keyboard_button",
                        onClick = { ImeStatusHelper.showInputMethodPicker(context) },
                    )

                    ActivationStepRow(
                        stepNumber = "3",
                        title = "Voice Typing (ভয়েস টু টেক্সট)",
                        description = "Allow Microphone access so the keyboard Mic button converts your voice to text.",
                        isCompleted = hasMicPermission,
                        buttonLabel = if (hasMicPermission) "Allowed" else "Allow Mic",
                        buttonIcon = Icons.Rounded.Mic,
                        testTag = "request_mic_permission_button",
                        onClick = onRequestMicPermission,
                    )
                }
            }
        }

        // Live Test Pad Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.test_pad_title),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = "Active language: ${WorldLanguages.findById(preferences.activeLanguageId).nativeName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        AnimatedVisibility(visible = testPadText.isNotEmpty()) {
                            FilledTonalButton(
                                onClick = { onTestPadTextChange("") },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("clear_test_pad_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.test_pad_clear))
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        TestFieldMode.entries.forEach { mode ->
                            val selected = testFieldMode == mode
                            AssistChip(
                                onClick = { testFieldMode = mode },
                                label = { Text(mode.label) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when (mode) {
                                            TestFieldMode.STANDARD -> Icons.Rounded.Keyboard
                                            TestFieldMode.SEARCH -> Icons.Rounded.Search
                                            TestFieldMode.NUMERIC -> Icons.Rounded.Numbers
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                border = if (selected) {
                                    androidx.compose.foundation.BorderStroke(
                                        1.5.dp,
                                        MaterialTheme.colorScheme.secondary,
                                    )
                                } else {
                                    null
                                },
                            )
                        }
                    }

                    val keyboardOptions = when (testFieldMode) {
                        TestFieldMode.STANDARD -> KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Default,
                        )
                        TestFieldMode.SEARCH -> KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Search,
                        )
                        TestFieldMode.NUMERIC -> KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        )
                    }

                    OutlinedTextField(
                        value = testPadText,
                        onValueChange = onTestPadTextChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_pad_input"),
                        minLines = 3,
                        maxLines = 6,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.test_pad_hint),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        keyboardOptions = keyboardOptions,
                        shape = RoundedCornerShape(14.dp),
                    )

                    val wordCount = remember(testPadText) {
                        testPadText.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (preferences.spaceSwipeAction == com.example.data.SpaceSwipeAction.SWITCH_LANGUAGE) {
                                "Tip: Swipe spacebar left/right to switch language"
                            } else {
                                "Tip: Swipe spacebar left/right to move cursor"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "$wordCount words • ${testPadText.length} chars",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Rewarded Ad Support Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "অ্যাপ সাপোর্ট ও রিওয়ার্ড অ্যাড",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "একটি ছোট ভিডিও অ্যাড দেখে অ্যাপটি ফ্রি ব্যবহার করতে সহযোগিতা করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Button(
                        onClick = onWatchRewardedAd,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("setup_rewarded_ad_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircleOutline,
                            contentDescription = "Watch rewarded ad",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ভিডিও দেখুন")
                    }
                }
            }
        }

        // Privacy Policy & Data Safety Disclosure Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                border = CardDefaults.outlinedCardBorder(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PrivacyTip,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "প্রাইভেসি পলিসি ও তথ্য সুরক্ষা (Privacy Policy)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(
                        text = "Lipi Keyboard আপনার টাইপ করা লেখা বা পাসওয়ার্ড সার্ভারে সংগ্রহ বা সংরক্ষণ করে না। বিজ্ঞাপন দেখানোর জন্য থার্ড-পার্টি Unity Ads ডিভাইস ও অ্যাডভার্টাইজিং আইডি ব্যবহার করতে পারে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Developer: ${PrivacyPolicyConstants.DEVELOPER_NAME} • ${PrivacyPolicyConstants.LAST_UPDATED}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalButton(
                            onClick = onOpenPrivacyPolicy,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setup_privacy_policy_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PrivacyTip,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Privacy Policy")
                        }
                        OutlinedButton(
                            onClick = {
                                PrivacyPolicyConstants.openUrl(
                                    context,
                                    PrivacyPolicyConstants.PRIVACY_POLICY_URL,
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("setup_privacy_web_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Website")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivationStepRow(
    stepNumber: String,
    title: String,
    description: String,
    isCompleted: Boolean,
    enabled: Boolean = true,
    buttonLabel: String,
    buttonIcon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) StatusSuccess else DhakaTerracotta),
                contentAlignment = Alignment.Center,
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Text(
                        text = stepNumber,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Button(
                onClick = onClick,
                enabled = enabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondary
                    },
                    contentColor = if (isCompleted) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        Color.White
                    },
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.testTag(testTag),
            ) {
                Icon(
                    imageVector = buttonIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
