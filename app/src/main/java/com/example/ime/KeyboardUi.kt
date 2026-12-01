package com.example.ime

import android.view.inputmethod.EditorInfo
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.KeyboardHide
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KeyboardMode
import com.example.data.KeyboardPalette
import com.example.data.KeyboardPreferences
import com.example.data.SpaceSwipeAction
import com.example.ime.engine.KeyAction
import com.example.ime.engine.KeySpec
import com.example.ime.engine.KeyboardLayouts
import com.example.ime.engine.ShiftState
import com.example.ime.engine.SymbolPage
import com.example.ui.theme.BanglaBodyFontFamily
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class KeyboardPanel {
    KEYS,
    EMOJI,
    CLIPBOARD,
    EDIT,
}

enum class TextEditAction {
    SELECT_ALL,
    COPY,
    CUT,
    PASTE,
    LEFT,
    RIGHT,
    UP,
    DOWN,
}

data class KeyboardUiState(
    val mode: KeyboardMode = KeyboardMode.BANGLA_PHONETIC,
    val shiftState: ShiftState = ShiftState.OFF,
    val symbolPage: SymbolPage = SymbolPage.NONE,
    val activePanel: KeyboardPanel = KeyboardPanel.KEYS,
    val phoneticBuffer: String = "",
    val suggestions: List<String> = emptyList(),
    val imeAction: Int = EditorInfo.IME_ACTION_UNSPECIFIED,
    val isNumericField: Boolean = false,
    val systemClipboardText: String? = null,
    val showSystemSwitchKey: Boolean = true,
)

private data class PressedPreview(
    val label: String,
    val centerX: Float,
    val topY: Float,
)

@Composable
fun LipiKeyboardRoot(
    uiState: KeyboardUiState,
    preferences: KeyboardPreferences,
    onKeyTap: (KeySpec) -> Unit,
    onKeyLongPress: (KeySpec) -> Unit,
    onBackspaceStep: () -> Unit,
    onShiftTap: () -> Unit,
    onSpaceTap: () -> Unit,
    onSpaceSwipe: (Int) -> Unit,
    onEnterTap: () -> Unit,
    onSwitchLanguageTap: () -> Unit,
    onSwitchLanguageLongPress: () -> Unit,
    onToggleSymbols: () -> Unit,
    onToggleMoreSymbols: () -> Unit,
    onSelectMode: (KeyboardMode) -> Unit,
    onSuggestionTap: (String) -> Unit,
    onPanelChange: (KeyboardPanel) -> Unit,
    onEmojiTap: (String) -> Unit,
    onSnippetTap: (String) -> Unit,
    onEditAction: (TextEditAction) -> Unit,
    onOpenSettings: () -> Unit,
    onHideKeyboard: () -> Unit,
) {
    val palette = preferences.themeId.palette
    var rootPosition by remember { mutableStateOf(Offset.Zero) }
    var activePreview by remember { mutableStateOf<PressedPreview?>(null) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.boardBackground)
            .navigationBarsPadding()
            .onGloballyPositioned { coords ->
                rootPosition = coords.positionInRoot()
            }
            .testTag("lipi_keyboard_root"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
        ) {
            // Ridmik-style Top Bar: Language Tabs + Action Icons
            RidmikTopTabBar(
                uiState = uiState,
                preferences = preferences,
                palette = palette,
                onSelectMode = onSelectMode,
                onPanelChange = onPanelChange,
                onOpenSettings = onOpenSettings,
                onHideKeyboard = onHideKeyboard,
            )

            // Candidate / Suggestion Bar (hidden on numeric pad)
            if (!uiState.isNumericField && uiState.activePanel == KeyboardPanel.KEYS) {
                CandidateSuggestionBar(
                    uiState = uiState,
                    palette = palette,
                    onSuggestionTap = onSuggestionTap,
                )
            }

            AnimatedContent(
                targetState = uiState.activePanel,
                label = "keyboard_panel_transition",
            ) { panel ->
                when (panel) {
                    KeyboardPanel.KEYS -> {
                        val rows = remember(
                            uiState.mode,
                            uiState.shiftState,
                            uiState.symbolPage,
                            preferences.showNumberRow,
                            uiState.isNumericField,
                        ) {
                            KeyboardLayouts.getRows(
                                mode = uiState.mode,
                                shiftState = uiState.shiftState,
                                symbolPage = uiState.symbolPage,
                                showNumberRow = preferences.showNumberRow,
                                isNumericField = uiState.isNumericField,
                            )
                        }

                        val keyHeight = preferences.heightPreset.keyHeightDp.dp
                        val actualRowHeight = when {
                            uiState.isNumericField -> (keyHeight + 6.dp)
                            rows.size >= 5 -> (keyHeight - 4.dp)
                            else -> keyHeight
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            rows.forEach { rowKeys ->
                                val horizontalPad = if (rowKeys.size == 9) 14.dp else 0.dp
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = horizontalPad),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    rowKeys.forEach { spec ->
                                        KeyboardKeyItem(
                                            spec = spec,
                                            palette = palette,
                                            shiftState = uiState.shiftState,
                                            imeAction = uiState.imeAction,
                                            spaceSwipeAction = preferences.spaceSwipeAction,
                                            modifier = Modifier
                                                .weight(spec.weight)
                                                .height(actualRowHeight),
                                            onPreviewChange = { label, keyTopCenter ->
                                                if (preferences.keyPopupPreview && label != null && keyTopCenter != null) {
                                                    activePreview = PressedPreview(
                                                        label = label,
                                                        centerX = keyTopCenter.x - rootPosition.x,
                                                        topY = keyTopCenter.y - rootPosition.y,
                                                    )
                                                } else {
                                                    activePreview = null
                                                }
                                            },
                                            onTap = {
                                                when (spec.action) {
                                                    is KeyAction.Text -> onKeyTap(spec)
                                                    KeyAction.Backspace -> onBackspaceStep()
                                                    KeyAction.Shift -> onShiftTap()
                                                    KeyAction.Enter -> onEnterTap()
                                                    KeyAction.Space -> onSpaceTap()
                                                    KeyAction.ToggleSymbols -> onToggleSymbols()
                                                    KeyAction.ToggleMoreSymbols -> onToggleMoreSymbols()
                                                    KeyAction.SwitchLanguage -> onSwitchLanguageTap()
                                                }
                                            },
                                            onLongPress = {
                                                when (spec.action) {
                                                    KeyAction.SwitchLanguage -> onSwitchLanguageLongPress()
                                                    is KeyAction.Text -> {
                                                        if (!spec.secondaryOutput.isNullOrEmpty()) {
                                                            onKeyLongPress(spec)
                                                        }
                                                    }
                                                    else -> Unit
                                                }
                                            },
                                            onBackspaceRepeatStep = onBackspaceStep,
                                            onSpaceSwipeStep = onSpaceSwipe,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    KeyboardPanel.EMOJI -> {
                        EmojiPickerPanel(
                            palette = palette,
                            recentEmojis = preferences.recentEmojis,
                            onEmojiTap = onEmojiTap,
                            onBackspaceStep = onBackspaceStep,
                            onBackToKeys = { onPanelChange(KeyboardPanel.KEYS) },
                        )
                    }

                    KeyboardPanel.CLIPBOARD -> {
                        ClipboardPanel(
                            palette = palette,
                            systemClipboardText = uiState.systemClipboardText,
                            snippets = preferences.pinnedSnippets,
                            onSnippetTap = onSnippetTap,
                            onBackToKeys = { onPanelChange(KeyboardPanel.KEYS) },
                        )
                    }

                    KeyboardPanel.EDIT -> {
                        TextEditPanel(
                            palette = palette,
                            onEditAction = onEditAction,
                            onBackspaceStep = onBackspaceStep,
                            onBackToKeys = { onPanelChange(KeyboardPanel.KEYS) },
                        )
                    }
                }
            }
        }

        // In-window floating key preview bubble
        val preview = activePreview
        if (preview != null) {
            val density = LocalDensity.current
            val bubbleW = 50.dp
            val bubbleH = 54.dp
            val offsetX = with(density) { (preview.centerX - bubbleW.toPx() / 2f).roundToInt() }
            val offsetY = with(density) { (preview.topY - bubbleH.toPx() - 6.dp.toPx()).roundToInt().coerceAtLeast(0) }

            Surface(
                modifier = Modifier
                    .offset { IntOffset(offsetX, offsetY) }
                    .size(width = bubbleW, height = bubbleH),
                shape = RoundedCornerShape(12.dp),
                color = palette.popupBg,
                shadowElevation = 6.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = preview.label,
                        color = palette.popupText,
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun RidmikTopTabBar(
    uiState: KeyboardUiState,
    preferences: KeyboardPreferences,
    palette: KeyboardPalette,
    onSelectMode: (KeyboardMode) -> Unit,
    onPanelChange: (KeyboardPanel) -> Unit,
    onOpenSettings: () -> Unit,
    onHideKeyboard: () -> Unit,
) {
    val fixedMode = preferences.preferredFixedBangla
    val tabs = remember(fixedMode) {
        listOf(KeyboardMode.BANGLA_PHONETIC, fixedMode, KeyboardMode.ENGLISH)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .background(palette.toolbarBackground)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Ridmik-style direct mode tabs: ফনেটিক | প্রভাত | EN
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tabMode ->
                val isSelected = uiState.mode == tabMode && uiState.activePanel == KeyboardPanel.KEYS
                Surface(
                    onClick = { onSelectMode(tabMode) },
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) palette.accentKeyBackground else Color.Transparent,
                    modifier = Modifier
                        .height(28.dp)
                        .testTag("mode_tab_${tabMode.name}"),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tabMode.shortBadge,
                            color = if (isSelected) palette.onAccentKey else palette.keyHintText,
                            fontFamily = BanglaBodyFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }

        // Utility tools row
        Row(verticalAlignment = Alignment.CenterVertically) {
            ToolbarIconButton(
                icon = if (uiState.activePanel == KeyboardPanel.EMOJI) Icons.Rounded.Keyboard else Icons.Rounded.SentimentSatisfiedAlt,
                tint = if (uiState.activePanel == KeyboardPanel.EMOJI) palette.accentKeyBackground else palette.keyHintText,
                contentDescription = stringResource(R.string.cd_emoji),
                onClick = {
                    onPanelChange(if (uiState.activePanel == KeyboardPanel.EMOJI) KeyboardPanel.KEYS else KeyboardPanel.EMOJI)
                },
            )
            ToolbarIconButton(
                icon = if (uiState.activePanel == KeyboardPanel.CLIPBOARD) Icons.Rounded.Keyboard else Icons.Rounded.ContentPaste,
                tint = if (uiState.activePanel == KeyboardPanel.CLIPBOARD) palette.accentKeyBackground else palette.keyHintText,
                contentDescription = stringResource(R.string.cd_clipboard),
                onClick = {
                    onPanelChange(if (uiState.activePanel == KeyboardPanel.CLIPBOARD) KeyboardPanel.KEYS else KeyboardPanel.CLIPBOARD)
                },
            )
            ToolbarIconButton(
                icon = if (uiState.activePanel == KeyboardPanel.EDIT) Icons.Rounded.Keyboard else Icons.Rounded.OpenWith,
                tint = if (uiState.activePanel == KeyboardPanel.EDIT) palette.accentKeyBackground else palette.keyHintText,
                contentDescription = stringResource(R.string.cd_edit_tools),
                onClick = {
                    onPanelChange(if (uiState.activePanel == KeyboardPanel.EDIT) KeyboardPanel.KEYS else KeyboardPanel.EDIT)
                },
            )
            ToolbarIconButton(
                icon = Icons.Rounded.Settings,
                tint = palette.keyHintText,
                contentDescription = stringResource(R.string.cd_settings),
                onClick = onOpenSettings,
            )
            ToolbarIconButton(
                icon = Icons.Rounded.KeyboardHide,
                tint = palette.keyHintText,
                contentDescription = stringResource(R.string.cd_hide_keyboard),
                onClick = onHideKeyboard,
            )
        }
    }
}

@Composable
private fun CandidateSuggestionBar(
    uiState: KeyboardUiState,
    palette: KeyboardPalette,
    onSuggestionTap: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(palette.boardBackground)
            .padding(horizontal = 6.dp, vertical = 3.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (uiState.mode == KeyboardMode.BANGLA_PHONETIC && uiState.phoneticBuffer.isNotEmpty()) {
            Text(
                text = "${uiState.phoneticBuffer} →",
                color = palette.keyHintText,
                fontFamily = DisplayFontFamily,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
        }

        uiState.suggestions.forEachIndexed { idx, word ->
            val isPrimary = idx == 0 && uiState.phoneticBuffer.isNotEmpty()
            Surface(
                onClick = { onSuggestionTap(word) },
                shape = RoundedCornerShape(7.dp),
                color = if (isPrimary) palette.suggestionHighlightBg else palette.suggestionChipBg,
                modifier = Modifier.height(28.dp),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 11.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = word,
                        color = if (isPrimary) palette.accentKeyBackground else palette.keyText,
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolbarIconButton(
    icon: ImageVector,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun KeyboardKeyItem(
    spec: KeySpec,
    palette: KeyboardPalette,
    shiftState: ShiftState,
    imeAction: Int,
    spaceSwipeAction: SpaceSwipeAction,
    modifier: Modifier = Modifier,
    onPreviewChange: (String?, Offset?) -> Unit,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onBackspaceRepeatStep: () -> Unit,
    onSpaceSwipeStep: (Int) -> Unit,
) {
    var isPressed by remember { mutableStateOf(false) }
    var keyTopCenter by remember { mutableStateOf(Offset.Zero) }
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val currentOnBackspaceStep by rememberUpdatedState(onBackspaceRepeatStep)
    val currentOnSpaceSwipe by rememberUpdatedState(onSpaceSwipeStep)
    val currentOnPreview by rememberUpdatedState(onPreviewChange)
    val currentSwipeMode by rememberUpdatedState(spaceSwipeAction)

    val bgColor = when {
        spec.isAccent -> palette.accentKeyBackground
        isPressed -> palette.keyPressedBackground
        spec.action == KeyAction.Shift && shiftState != ShiftState.OFF -> palette.accentKeyBackground.copy(alpha = 0.25f)
        spec.isModifier -> palette.modifierKeyBackground
        else -> palette.keyBackground
    }

    val textColor = when {
        spec.isAccent -> palette.onAccentKey
        spec.action == KeyAction.Shift && shiftState != ShiftState.OFF -> palette.accentKeyBackground
        else -> palette.keyText
    }

    val isTextKey = spec.action is KeyAction.Text && !spec.isModifier

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                keyTopCenter = Offset(pos.x + coords.size.width / 2f, pos.y)
            }
            .clip(RoundedCornerShape(7.dp))
            .background(palette.keyShadow)
            .padding(bottom = 1.5.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bgColor)
            .pointerInput(spec.action) {
                val cursorStepPx = with(density) { 16.dp.toPx() }
                val langSwipePx = with(density) { 42.dp.toPx() }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    isPressed = true
                    if (isTextKey) {
                        currentOnPreview(spec.label, keyTopCenter)
                    }

                    var longPressTriggered = false
                    var accumulatedDragX = 0f
                    var didSwipe = false
                    var lastX = down.position.x

                    val longPressJob = coroutineScope.launch {
                        if (spec.action == KeyAction.Backspace) {
                            currentOnBackspaceStep()
                            delay(350)
                            while (true) {
                                currentOnBackspaceStep()
                                delay(56)
                            }
                        } else if (spec.action == KeyAction.SwitchLanguage ||
                            (spec.action is KeyAction.Text && !spec.secondaryOutput.isNullOrEmpty())
                        ) {
                            delay(400)
                            longPressTriggered = true
                            currentOnLongPress()
                            currentOnPreview(null, null)
                        }
                    }

                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        if (spec.action == KeyAction.Space) {
                            val dx = change.position.x - lastX
                            lastX = change.position.x
                            accumulatedDragX += dx
                            if (currentSwipeMode == SpaceSwipeAction.SWITCH_LANGUAGE) {
                                if (!didSwipe && abs(accumulatedDragX) >= langSwipePx) {
                                    didSwipe = true
                                    currentOnSpaceSwipe(if (accumulatedDragX > 0) 1 else -1)
                                }
                            } else {
                                if (abs(accumulatedDragX) >= cursorStepPx) {
                                    val steps = (accumulatedDragX / cursorStepPx).toInt()
                                    if (steps != 0) {
                                        didSwipe = true
                                        currentOnSpaceSwipe(steps)
                                        accumulatedDragX -= steps * cursorStepPx
                                    }
                                }
                            }
                        }
                    }

                    longPressJob.cancel()
                    isPressed = false
                    currentOnPreview(null, null)

                    if (!longPressTriggered && !didSwipe && spec.action != KeyAction.Backspace) {
                        currentOnTap()
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        when (spec.action) {
            KeyAction.Backspace -> {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    tint = textColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            KeyAction.Shift -> {
                val shiftIcon = if (shiftState == ShiftState.CAPS_LOCK) {
                    Icons.Rounded.KeyboardCapslock
                } else {
                    Icons.Rounded.Upload
                }
                Icon(
                    imageVector = shiftIcon,
                    contentDescription = stringResource(R.string.cd_shift),
                    tint = textColor,
                    modifier = Modifier.size(21.dp),
                )
            }
            KeyAction.SwitchLanguage -> {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = stringResource(R.string.cd_globe),
                    tint = textColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            KeyAction.Enter -> {
                val enterIcon = when (imeAction) {
                    EditorInfo.IME_ACTION_SEARCH -> Icons.Rounded.Search
                    EditorInfo.IME_ACTION_SEND -> Icons.AutoMirrored.Rounded.Send
                    EditorInfo.IME_ACTION_GO -> Icons.AutoMirrored.Rounded.ArrowForward
                    EditorInfo.IME_ACTION_NEXT -> Icons.AutoMirrored.Rounded.ArrowForward
                    EditorInfo.IME_ACTION_DONE -> Icons.Rounded.Done
                    else -> Icons.AutoMirrored.Rounded.KeyboardReturn
                }
                Icon(
                    imageVector = enterIcon,
                    contentDescription = stringResource(R.string.cd_enter),
                    tint = textColor,
                    modifier = Modifier.size(21.dp),
                )
            }
            KeyAction.Space -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "‹",
                        color = palette.keyHintText.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                    )
                    Icon(
                        imageVector = Icons.Rounded.SpaceBar,
                        contentDescription = null,
                        tint = palette.keyHintText,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = spec.label,
                        color = palette.keyHintText,
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                    Text(
                        text = "›",
                        color = palette.keyHintText.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                    )
                }
            }
            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!spec.secondaryLabel.isNullOrEmpty()) {
                        Text(
                            text = spec.secondaryLabel,
                            color = palette.keyHintText,
                            fontFamily = BanglaBodyFontFamily,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 2.dp, end = 4.dp),
                        )
                    }
                    Text(
                        text = spec.label,
                        color = textColor,
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = if (spec.isModifier) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = if (spec.isModifier) 13.sp else 19.sp,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmojiPickerPanel(
    palette: KeyboardPalette,
    recentEmojis: List<String>,
    onEmojiTap: (String) -> Unit,
    onBackspaceStep: () -> Unit,
    onBackToKeys: () -> Unit,
) {
    var selectedCategory by remember { mutableIntStateOf(0) }
    val categories = remember(recentEmojis) {
        listOf("🕒" to recentEmojis) + KeyboardLayouts.emojiCategories
    }
    val emojis = categories.getOrNull(selectedCategory)?.second ?: recentEmojis

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .padding(horizontal = 6.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onBackToKeys,
                shape = RoundedCornerShape(8.dp),
                color = palette.modifierKeyBackground,
                modifier = Modifier.height(34.dp),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "ABC",
                        color = palette.keyText,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                categories.forEachIndexed { idx, (iconChar, _) ->
                    Surface(
                        onClick = { selectedCategory = idx },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selectedCategory == idx) {
                            palette.accentKeyBackground.copy(alpha = 0.25f)
                        } else {
                            Color.Transparent
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = iconChar, fontSize = 17.sp)
                        }
                    }
                }
            }

            IconButton(
                onClick = onBackspaceStep,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    tint = palette.keyText,
                    modifier = Modifier.size(19.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 42.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(emojis) { emoji ->
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onEmojiTap(emoji) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = emoji, fontSize = 23.sp)
                }
            }
        }
    }
}

@Composable
private fun ClipboardPanel(
    palette: KeyboardPalette,
    systemClipboardText: String?,
    snippets: List<String>,
    onSnippetTap: (String) -> Unit,
    onBackToKeys: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Clipboard & Quick Phrases",
                color = palette.keyText,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
            Surface(
                onClick = onBackToKeys,
                shape = RoundedCornerShape(8.dp),
                color = palette.modifierKeyBackground,
                modifier = Modifier.height(30.dp),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Back",
                        color = palette.keyText,
                        fontFamily = DisplayFontFamily,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (!systemClipboardText.isNullOrBlank()) {
                item {
                    Surface(
                        onClick = { onSnippetTap(systemClipboardText) },
                        shape = RoundedCornerShape(10.dp),
                        color = palette.accentKeyBackground.copy(alpha = 0.2f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                palette.accentKeyBackground.copy(alpha = 0.5f),
                                RoundedCornerShape(10.dp),
                            ),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "COPIED CLIPBOARD",
                                color = palette.accentKeyBackground,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = systemClipboardText,
                                color = palette.keyText,
                                fontFamily = BanglaBodyFontFamily,
                                fontSize = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            items(snippets) { phrase ->
                Surface(
                    onClick = { onSnippetTap(phrase) },
                    shape = RoundedCornerShape(10.dp),
                    color = palette.keyBackground,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = phrase,
                        color = palette.keyText,
                        fontFamily = BanglaBodyFontFamily,
                        fontSize = 14.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TextEditPanel(
    palette: KeyboardPalette,
    onEditAction: (TextEditAction) -> Unit,
    onBackspaceStep: () -> Unit,
    onBackToKeys: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Text Edit & Cursor Tools",
                color = palette.keyText,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
            Surface(
                onClick = onBackToKeys,
                shape = RoundedCornerShape(8.dp),
                color = palette.modifierKeyBackground,
                modifier = Modifier.height(30.dp),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "ABC",
                        color = palette.keyText,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                    )
                }
            }
        }

        // Top action row: Select All, Copy, Cut, Paste
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            EditActionTile("Select All", Icons.Rounded.SelectAll, palette, Modifier.weight(1f)) {
                onEditAction(TextEditAction.SELECT_ALL)
            }
            EditActionTile("Copy", Icons.Rounded.ContentCopy, palette, Modifier.weight(1f)) {
                onEditAction(TextEditAction.COPY)
            }
            EditActionTile("Cut", Icons.Rounded.ContentCut, palette, Modifier.weight(1f)) {
                onEditAction(TextEditAction.CUT)
            }
            EditActionTile("Paste", Icons.Rounded.ContentPaste, palette, Modifier.weight(1f)) {
                onEditAction(TextEditAction.PASTE)
            }
        }

        // Cursor D-Pad + Backspace
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.3f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            EditActionTile("Left", Icons.AutoMirrored.Rounded.ArrowBack, palette, Modifier.weight(1f)) {
                onEditAction(TextEditAction.LEFT)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                EditActionTile("Up", Icons.Rounded.KeyboardArrowUp, palette, Modifier.weight(1f)) {
                    onEditAction(TextEditAction.UP)
                }
                EditActionTile("Down", Icons.Rounded.KeyboardArrowDown, palette, Modifier.weight(1f)) {
                    onEditAction(TextEditAction.DOWN)
                }
            }
            EditActionTile("Right", Icons.AutoMirrored.Rounded.ArrowForward, palette, Modifier.weight(1f)) {
                onEditAction(TextEditAction.RIGHT)
            }
            EditActionTile("Delete", Icons.AutoMirrored.Rounded.Backspace, palette, Modifier.weight(1f), isAccent = true) {
                onBackspaceStep()
            }
        }
    }
}

@Composable
private fun EditActionTile(
    label: String,
    icon: ImageVector,
    palette: KeyboardPalette,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (isAccent) palette.accentKeyBackground else palette.keyBackground,
        modifier = modifier.fillMaxSize(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isAccent) palette.onAccentKey else palette.keyText,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = if (isAccent) palette.onAccentKey else palette.keyHintText,
                fontFamily = DisplayFontFamily,
                fontSize = 11.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun MiniKeyboardPreview(
    preferences: KeyboardPreferences,
    modifier: Modifier = Modifier,
) {
    val palette = preferences.themeId.palette
    val sampleRows = remember(preferences.defaultMode, preferences.showNumberRow) {
        KeyboardLayouts.getRows(
            mode = preferences.defaultMode,
            shiftState = ShiftState.OFF,
            symbolPage = SymbolPage.NONE,
            showNumberRow = preferences.showNumberRow,
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.boardBackground,
        shadowElevation = 4.dp,
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.toolbarBackground, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        KeyboardMode.BANGLA_PHONETIC,
                        preferences.preferredFixedBangla,
                        KeyboardMode.ENGLISH,
                    ).forEach { m ->
                        val active = m == preferences.defaultMode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (active) palette.accentKeyBackground else Color.Transparent)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = m.shortBadge,
                                color = if (active) palette.onAccentKey else palette.keyHintText,
                                fontFamily = BanglaBodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
                Text(
                    text = "আমি • ভালো",
                    color = palette.keyText,
                    fontFamily = BanglaBodyFontFamily,
                    fontSize = 10.sp,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            val miniKeyHeight = (preferences.heightPreset.keyHeightDp * 0.58f).dp
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                sampleRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        row.forEach { spec ->
                            val bg = when {
                                spec.isAccent -> palette.accentKeyBackground
                                spec.isModifier -> palette.modifierKeyBackground
                                else -> palette.keyBackground
                            }
                            val fg = if (spec.isAccent) palette.onAccentKey else palette.keyText
                            Box(
                                modifier = Modifier
                                    .weight(spec.weight)
                                    .height(miniKeyHeight)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(bg),
                                contentAlignment = Alignment.Center,
                            ) {
                                val text = when (spec.action) {
                                    KeyAction.Backspace -> "⌫"
                                    KeyAction.Shift -> "⇧"
                                    KeyAction.Enter -> "↵"
                                    KeyAction.SwitchLanguage -> "🌐"
                                    KeyAction.Space -> preferences.defaultMode.shortBadge
                                    else -> spec.label
                                }
                                Text(
                                    text = text,
                                    color = fg,
                                    fontFamily = BanglaBodyFontFamily,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
