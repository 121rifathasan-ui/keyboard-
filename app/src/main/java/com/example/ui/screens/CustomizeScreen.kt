package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KeyboardHeightPreset
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardThemeId
import com.example.data.SpaceSwipeAction
import com.example.ime.MiniKeyboardPreview
import com.example.ui.LipiViewModel
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.KeyoraCyan
import com.example.ui.theme.KeyoraCyanGlow

@Composable
fun CustomizeScreen(
    preferences: KeyboardPreferences,
    viewModel: LipiViewModel,
    onThemeChanged: () -> Unit = {},
    onLayoutOptionChanged: () -> Unit = {},
    onWatchRewardedAd: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val themeRows = KeyboardThemeId.entries.chunked(2)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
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
                        Text(
                            text = "Keyora Live Preview",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = preferences.themeId.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    MiniKeyboardPreview(preferences = preferences)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "কালার ও প্রিমিয়াম থিম (${KeyboardThemeId.entries.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    onClick = onWatchRewardedAd,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.testTag("customize_rewarded_ad_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircleOutline,
                            contentDescription = "Watch rewarded video ad",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "ভিডিও অ্যাড",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        items(themeRows) { rowThemes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowThemes.forEach { theme ->
                    ThemeOptionCard(
                        theme = theme,
                        selected = preferences.themeId == theme,
                        onClick = {
                            viewModel.setTheme(theme)
                            onThemeChanged()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowThemes.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "রিওয়ার্ডেড ভিডিও অ্যাড",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "সব প্রিমিয়াম থিম সাপোর্ট করতে একটি ছোট ভিডিও অ্যাড দেখুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    Button(
                        onClick = onWatchRewardedAd,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircleOutline,
                            contentDescription = "Watch rewarded video ad",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("দেখুন")
                    }
                }
            }
        }

        // Layout & Sizing
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.padding(top = 4.dp),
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
                        text = "Spacebar Swipe Action",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SpaceSwipeAction.entries.forEachIndexed { index, action ->
                            SegmentedButton(
                                selected = preferences.spaceSwipeAction == action,
                                onClick = {
                                    viewModel.setSpaceSwipeAction(action)
                                    onLayoutOptionChanged()
                                },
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
                                onClick = {
                                    viewModel.setHeightPreset(preset)
                                    onLayoutOptionChanged()
                                },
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
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
        KeyoraCyan
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("theme_card_${theme.name}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(16.dp),
                ),
            shape = RoundedCornerShape(16.dp),
            color = palette.boardBackground,
            shadowElevation = if (selected) 5.dp else 1.dp,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (palette.hasTapGlowAnimation && palette.glowPalette.isNotEmpty()) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val c0 = palette.glowPalette.getOrElse(0) { Color(0xFF00E676) }
                        val c1 = palette.glowPalette.getOrElse(1) { Color(0xFFFFEA00) }
                        val c3 = palette.glowPalette.getOrElse(3) { Color(0xFFFF1744) }
                        val c4 = palette.glowPalette.getOrElse(4) { Color(0xFF2979FF) }
                        drawCircle(
                            brush = Brush.radialGradient(
                                0.0f to c0.copy(alpha = 0.72f),
                                0.35f to c1.copy(alpha = 0.55f),
                                0.65f to c3.copy(alpha = 0.44f),
                                0.90f to c4.copy(alpha = 0.28f),
                                1.0f to Color.Transparent,
                                center = Offset(size.width * 0.45f, size.height * 0.52f),
                                radius = size.width * 0.65f,
                            ),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = -21f
                            scaleX = 1.24f
                            scaleY = 1.24f
                            translationX = -10f
                            translationY = 4f
                        },
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                ) {
                    val keyShape = RoundedCornerShape(4.dp)
                    val borderMod = if (palette.keyBorderColor != Color.Transparent) {
                        Modifier.border(0.6.dp, palette.keyBorderColor, keyShape)
                    } else {
                        Modifier
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        listOf("y", "u", "i", "o").forEach { ch ->
                            ThemePreviewKey(
                                text = ch,
                                bg = palette.keyBackground,
                                fg = palette.keyText,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(23.dp)
                                    .then(borderMod),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1.45f)
                                .height(23.dp)
                                .clip(keyShape)
                                .background(palette.accentKeyBackground),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = null,
                                tint = palette.onAccentKey,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        listOf("g", "h", "j", "k").forEach { ch ->
                            ThemePreviewKey(
                                text = ch,
                                bg = palette.keyBackground,
                                fg = palette.keyText,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(23.dp)
                                    .then(borderMod),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1.45f)
                                .height(23.dp)
                                .clip(keyShape)
                                .background(palette.accentKeyBackground),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardReturn,
                                contentDescription = null,
                                tint = palette.onAccentKey,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        listOf("c", "v", "b", "n", "m").forEach { ch ->
                            ThemePreviewKey(
                                text = ch,
                                bg = palette.keyBackground,
                                fg = palette.keyText,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(23.dp)
                                    .then(borderMod),
                            )
                        }
                        ThemePreviewKey(
                            text = ".",
                            bg = palette.modifierKeyBackground,
                            fg = palette.onModifierKey,
                            modifier = Modifier
                                .weight(1f)
                                .height(23.dp),
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp)
                                .clip(keyShape)
                                .background(palette.keyBackground)
                                .then(borderMod),
                        )
                    }
                }

                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected theme",
                            tint = KeyoraCyan,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Text(
            text = theme.title,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = DisplayFontFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ThemePreviewKey(
    text: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = fg,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            maxLines = 1,
        )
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
