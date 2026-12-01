package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.KeyboardHeightPreset
import com.example.data.KeyboardMode
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardThemeId
import com.example.data.SpaceSwipeAction
import com.example.ime.MiniKeyboardPreview
import com.example.ui.LipiViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomizeScreen(
    preferences: KeyboardPreferences,
    viewModel: LipiViewModel,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Live Keyboard Preview",
                    style = MaterialTheme.typography.titleLarge,
                )
                MiniKeyboardPreview(preferences = preferences)
            }
        }

        // Theme Picker
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Keyboard Theme",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        KeyboardThemeId.entries.chunked(2).forEach { rowThemes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowThemes.forEach { theme ->
                                    val selected = preferences.themeId == theme
                                    ThemeOptionCard(
                                        theme = theme,
                                        selected = selected,
                                        onClick = { viewModel.setTheme(theme) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Default Language Mode, Fixed Bangla Layout & Height
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Layout & Sizing",
                        style = MaterialTheme.typography.titleLarge,
                    )

                    Text(
                        text = "Default Typing Mode",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        KeyboardMode.entries.forEach { mode ->
                            FilterChip(
                                selected = preferences.defaultMode == mode,
                                onClick = { viewModel.setDefaultMode(mode) },
                                label = { Text(mode.title) },
                            )
                        }
                    }

                    Text(
                        text = "Bangla Fixed Tab (Top Bar)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val fixedOptions = listOf(KeyboardMode.BANGLA_PROBHAT, KeyboardMode.BANGLA_JATIYA)
                        fixedOptions.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = preferences.preferredFixedBangla == mode,
                                onClick = { viewModel.setPreferredFixedBangla(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = fixedOptions.size),
                                label = { Text(mode.title) },
                            )
                        }
                    }

                    Text(
                        text = "Spacebar Swipe Action",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SpaceSwipeAction.entries.forEachIndexed { index, action ->
                            SegmentedButton(
                                selected = preferences.spaceSwipeAction == action,
                                onClick = { viewModel.setSpaceSwipeAction(action) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = SpaceSwipeAction.entries.size,
                                ),
                                label = { Text(action.label) },
                            )
                        }
                    }

                    Text(
                        text = "Key Height",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        KeyboardHeightPreset.entries.forEachIndexed { index, preset ->
                            SegmentedButton(
                                selected = preferences.heightPreset == preset,
                                onClick = { viewModel.setHeightPreset(preset) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = KeyboardHeightPreset.entries.size,
                                ),
                                label = { Text(preset.label) },
                            )
                        }
                    }
                }
            }
        }

        // Behavior Toggles
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Typing Behavior",
                        style = MaterialTheme.typography.titleLarge,
                    )

                    PreferenceSwitchRow(
                        title = "Number Row",
                        subtitle = "Show 1–0 / ১–০ keys above letters",
                        checked = preferences.showNumberRow,
                        testTag = "toggle_number_row",
                        onCheckedChange = viewModel::setShowNumberRow,
                    )
                    PreferenceSwitchRow(
                        title = "Haptic Vibration",
                        subtitle = "Subtle tactile feedback on every tap",
                        checked = preferences.hapticFeedback,
                        testTag = "toggle_haptic",
                        onCheckedChange = viewModel::setHapticFeedback,
                    )
                    PreferenceSwitchRow(
                        title = "Keypress Sound",
                        subtitle = "Play soft click audio when typing",
                        checked = preferences.soundOnKeypress,
                        testTag = "toggle_sound",
                        onCheckedChange = viewModel::setSoundOnKeypress,
                    )
                    PreferenceSwitchRow(
                        title = "Key Popup Preview",
                        subtitle = "Show magnified character above pressed key",
                        checked = preferences.keyPopupPreview,
                        testTag = "toggle_popup",
                        onCheckedChange = viewModel::setKeyPopupPreview,
                    )
                    PreferenceSwitchRow(
                        title = "Double-Space Period",
                        subtitle = "Double tap space for '.' or '।'",
                        checked = preferences.doubleSpacePeriod,
                        testTag = "toggle_double_space",
                        onCheckedChange = viewModel::setDoubleSpacePeriod,
                    )
                    PreferenceSwitchRow(
                        title = "Auto-Capitalize",
                        subtitle = "Capitalize first letter of English sentences",
                        checked = preferences.autoCapitalize,
                        testTag = "toggle_auto_cap",
                        onCheckedChange = viewModel::setAutoCapitalize,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    theme: KeyboardThemeId,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = theme.palette
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.secondary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("theme_card_${theme.name}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(palette.boardBackground)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(palette.keyBackground)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(palette.accentKeyBackground),
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected theme",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Column {
                Text(
                    text = theme.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                )
                Text(
                    text = theme.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
