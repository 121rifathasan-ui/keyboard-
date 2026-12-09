package com.example.ime

import android.view.inputmethod.EditorInfo
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.ChangeHistory
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CLIPBOARD_RECENT_EXPIRY_MILLIS
import com.example.data.ClipboardEntry
import com.example.data.KeyboardPalette
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardScriptLayout
import com.example.data.SpaceSwipeAction
import com.example.data.WorldLanguage
import com.example.data.WorldLanguages
import com.example.ime.engine.EmojiCatalog
import com.example.ime.engine.EmojiCategoryId
import com.example.ime.engine.EmojiSection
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
    VOICE,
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

enum class VoiceStatus {
    IDLE,
    LISTENING,
    PERMISSION_NEEDED,
    UNAVAILABLE,
    ERROR,
}

data class KeyboardUiState(
    val activeLanguage: WorldLanguage = WorldLanguages.curatedLanguages.first(),
    val shiftState: ShiftState = ShiftState.OFF,
    val symbolPage: SymbolPage = SymbolPage.NONE,
    val activePanel: KeyboardPanel = KeyboardPanel.KEYS,
    val phoneticBuffer: String = "",
    val suggestions: List<String> = emptyList(),
    val infoHintChip: String? = null,
    val imeAction: Int = EditorInfo.IME_ACTION_UNSPECIFIED,
    val isMultiLineField: Boolean = false,
    val isNumericField: Boolean = false,
    val showToolbarOverride: Boolean = false,
    val systemClipboardText: String? = null,
    val voiceStatus: VoiceStatus = VoiceStatus.IDLE,
    val voicePartialText: String = "",
    val voiceErrorMessage: String? = null,
    val voiceRmsDb: Float = 0f,
    val isOfflineVoiceMode: Boolean = false,
    val activeConsonantForBornomala: String? = null,
)

private data class PressedPreview(
    val label: String,
    val centerX: Float,
    val topY: Float,
)

private data class TapGlowWave(
    val id: Long,
    val center: Offset,
    val c1: Color,
    val c2: Color,
    val c3: Color,
    val c4: Color,
    val startedAtNanos: Long,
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
    onEnterLongPress: () -> Unit = {},
    onSwitchLanguageTap: () -> Unit,
    onSwitchLanguageLongPress: () -> Unit,
    onToggleSymbols: () -> Unit,
    onToggleMoreSymbols: () -> Unit,
    onSuggestionTap: (String) -> Unit,
    onInfoHintTap: () -> Unit,
    onToggleToolbarMode: () -> Unit = {},
    onPanelChange: (KeyboardPanel) -> Unit,
    onToggleNumberRow: () -> Unit,
    onStartVoiceTyping: () -> Unit,
    onStopVoiceTyping: () -> Unit,
    onGrantMicPermission: () -> Unit,
    onEmojiTap: (String) -> Unit,
    onSnippetTap: (String) -> Unit,
    onToggleClipboardPin: (String) -> Unit = {},
    onDeleteClipboardEntry: (String) -> Unit = {},
    onClearRecentClipboard: () -> Unit = {},
    onPruneExpiredClipboard: () -> Unit = {},
    onEditAction: (TextEditAction) -> Unit,
    onOpenLanguagesInApp: () -> Unit,
    onOpenThemesInApp: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val palette = preferences.themeId.palette
    var rootPosition by remember { mutableStateOf(Offset.Zero) }
    var activePreview by remember { mutableStateOf<PressedPreview?>(null) }
    val activeWaves = remember { mutableStateListOf<TapGlowWave>() }
    var waveIdSeq by remember { mutableLongStateOf(0L) }
    var animationFrameNanos by remember { mutableLongStateOf(0L) }

    LaunchedEffect(
        uiState.activeLanguage.id,
        uiState.symbolPage,
        uiState.isNumericField,
        uiState.activePanel,
    ) {
        activePreview = null
    }

    LaunchedEffect(activeWaves.isNotEmpty(), palette.hasTapGlowAnimation) {
        if (!palette.hasTapGlowAnimation) {
            activeWaves.clear()
            return@LaunchedEffect
        }
        while (activeWaves.isNotEmpty()) {
            withFrameNanos {
                val now = System.nanoTime()
                animationFrameNanos = now
                activeWaves.removeAll { now - it.startedAtNanos > 980_000_000L }
            }
        }
    }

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
        if (palette.hasTapGlowAnimation && activeWaves.isNotEmpty()) {
            val frameNow = animationFrameNanos
            Canvas(modifier = Modifier.matchParentSize()) {
                val maxRadius = 210.dp.toPx()
                activeWaves.forEach { wave ->
                    val elapsedMs = ((frameNow - wave.startedAtNanos).coerceAtLeast(0L)) / 1_000_000f
                    val progress = (elapsedMs / 960f).coerceIn(0f, 1f)
                    val eased = 1f - (1f - progress) * (1f - progress)
                    val fade = (1f - progress).coerceIn(0f, 1f)
                    val drift = 44.dp.toPx() * eased
                    val radiusMain = (54.dp.toPx() + maxRadius * eased).coerceAtLeast(1f)
                    val radiusLobe = (48.dp.toPx() + maxRadius * 0.78f * eased).coerceAtLeast(1f)

                    // Primary warm-core smoky mist cloud behind translucent keys
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to wave.c1.copy(alpha = 0.62f * fade),
                            0.25f to wave.c1.copy(alpha = 0.44f * fade),
                            0.55f to wave.c2.copy(alpha = 0.22f * fade),
                            0.82f to wave.c3.copy(alpha = 0.08f * fade),
                            1.0f to Color.Transparent,
                            center = wave.center,
                            radius = radiusMain,
                        ),
                        radius = radiusMain,
                        center = wave.center,
                        blendMode = BlendMode.Screen,
                    )

                    // Secondary drifting neon smoke lobe (top-left drift)
                    val lobe1Center = Offset(
                        x = wave.center.x - drift * 0.75f,
                        y = wave.center.y - drift * 0.42f,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to wave.c2.copy(alpha = 0.48f * fade),
                            0.38f to wave.c3.copy(alpha = 0.24f * fade),
                            0.75f to wave.c4.copy(alpha = 0.09f * fade),
                            1.0f to Color.Transparent,
                            center = lobe1Center,
                            radius = radiusLobe,
                        ),
                        radius = radiusLobe,
                        center = lobe1Center,
                        blendMode = BlendMode.Screen,
                    )

                    // Tertiary drifting neon smoke lobe (bottom-right drift)
                    val lobe2Center = Offset(
                        x = wave.center.x + drift * 0.78f,
                        y = wave.center.y + drift * 0.38f,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to wave.c3.copy(alpha = 0.44f * fade),
                            0.42f to wave.c4.copy(alpha = 0.21f * fade),
                            0.80f to wave.c1.copy(alpha = 0.06f * fade),
                            1.0f to Color.Transparent,
                            center = lobe2Center,
                            radius = radiusLobe,
                        ),
                        radius = radiusLobe,
                        center = lobe2Center,
                        blendMode = BlendMode.Screen,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
        ) {
            RidmikUtilityTopBar(
                uiState = uiState,
                preferences = preferences,
                palette = palette,
                onSwitchLanguageTap = onSwitchLanguageTap,
                onToggleToolbarMode = onToggleToolbarMode,
                onPanelChange = onPanelChange,
                onToggleNumberRow = onToggleNumberRow,
                onStartVoiceTyping = onStartVoiceTyping,
                onStopVoiceTyping = onStopVoiceTyping,
                onGrantMicPermission = onGrantMicPermission,
                onOpenLanguagesInApp = onOpenLanguagesInApp,
                onOpenThemesInApp = onOpenThemesInApp,
                onOpenSettings = onOpenSettings,
                onSuggestionTap = onSuggestionTap,
                onInfoHintTap = onInfoHintTap,
            )

            AnimatedContent(
                targetState = uiState.activePanel,
                label = "keyboard_panel_transition",
            ) { panel ->
                when (panel) {
                    KeyboardPanel.KEYS -> {
                        val rows = remember(
                            uiState.activeLanguage,
                            uiState.shiftState,
                            uiState.symbolPage,
                            preferences.showNumberRow,
                            uiState.isNumericField,
                            uiState.activeConsonantForBornomala,
                        ) {
                            KeyboardLayouts.getRowsForLanguage(
                                language = uiState.activeLanguage,
                                shiftState = uiState.shiftState,
                                symbolPage = uiState.symbolPage,
                                showNumberRow = preferences.showNumberRow,
                                isNumericField = uiState.isNumericField,
                                precedingConsonant = uiState.activeConsonantForBornomala,
                            )
                        }

                        val keyHeight = preferences.heightPreset.keyHeightDp.dp
                        val actualRowHeight = when {
                            uiState.isNumericField -> (keyHeight + 2.dp)
                            rows.size >= 6 -> (keyHeight - 14.dp).coerceAtLeast(38.dp)
                            rows.size >= 5 -> (keyHeight - 8.dp)
                            else -> (keyHeight + 2.dp)
                        }
                        val isDenseGrid = rows.size >= 6

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 3.dp, vertical = if (isDenseGrid) 4.dp else 5.dp),
                            verticalArrangement = Arrangement.spacedBy(if (isDenseGrid) 4.dp else 6.dp),
                        ) {
                            rows.forEachIndexed { rowIndex, rowKeys ->
                                val horizontalPad = if (rowKeys.size == 9) 17.dp else 0.dp
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = horizontalPad),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    rowKeys.forEachIndexed { colIndex, spec ->
                                        androidx.compose.runtime.key(
                                            uiState.activeLanguage.id,
                                            uiState.symbolPage,
                                            uiState.isNumericField,
                                            rowIndex,
                                            colIndex,
                                        ) {
                                            KeyboardKeyItem(
                                                spec = spec,
                                                palette = palette,
                                                shiftState = uiState.shiftState,
                                                imeAction = uiState.imeAction,
                                                isMultiLineField = uiState.isMultiLineField,
                                                spaceSwipeAction = preferences.spaceSwipeAction,
                                                isDenseGrid = isDenseGrid,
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
                                                onPressPulse = { keyCenterInRoot, pressedAccentColor ->
                                                    if (palette.hasTapGlowAnimation && keyCenterInRoot != Offset.Zero) {
                                                        val localCenter = Offset(
                                                            x = keyCenterInRoot.x - rootPosition.x,
                                                            y = keyCenterInRoot.y - rootPosition.y,
                                                        )
                                                        val now = System.nanoTime()
                                                        animationFrameNanos = now
                                                        val seq = waveIdSeq++
                                                        val pool = palette.glowPalette
                                                        val startIdx = if (pool.isNotEmpty()) {
                                                            val idx = pool.indexOf(pressedAccentColor)
                                                            if (idx >= 0) idx else (seq % pool.size).toInt()
                                                        } else {
                                                            0
                                                        }
                                                        val c2 = if (pool.isNotEmpty()) pool[(startIdx + 1) % pool.size] else palette.glowSecondary
                                                        val c3 = if (pool.isNotEmpty()) pool[(startIdx + 3) % pool.size] else palette.glowPrimary
                                                        val c4 = if (pool.isNotEmpty()) pool[(startIdx + 5) % pool.size] else palette.glowSecondary
                                                        activeWaves.add(
                                                            TapGlowWave(
                                                                id = seq,
                                                                center = localCenter,
                                                                c1 = pressedAccentColor,
                                                                c2 = c2,
                                                                c3 = c3,
                                                                c4 = c4,
                                                                startedAtNanos = now,
                                                            ),
                                                        )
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
                                                        KeyAction.ToggleEmoji -> onPanelChange(KeyboardPanel.EMOJI)
                                                    }
                                                },
                                                onLongPress = {
                                                    when (spec.action) {
                                                        KeyAction.SwitchLanguage -> onSwitchLanguageLongPress()
                                                        KeyAction.Enter -> onEnterLongPress()
                                                        is KeyAction.Text -> {
                                                            if (!spec.secondaryOutput.isNullOrEmpty() ||
                                                                spec.output.equals("v", ignoreCase = true) ||
                                                                spec.output.equals("c", ignoreCase = true)
                                                            ) {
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
                            clipboardEntries = preferences.clipboardEntries,
                            onPasteClip = onSnippetTap,
                            onTogglePin = onToggleClipboardPin,
                            onDeleteEntry = onDeleteClipboardEntry,
                            onClearRecent = onClearRecentClipboard,
                            onPruneExpired = onPruneExpiredClipboard,
                            onBackspaceStep = onBackspaceStep,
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

                    KeyboardPanel.VOICE -> {
                        VoiceTypingPanel(
                            palette = palette,
                            language = uiState.activeLanguage,
                            status = uiState.voiceStatus,
                            partialText = uiState.voicePartialText,
                            errorMessage = uiState.voiceErrorMessage,
                            onRetry = onStartVoiceTyping,
                            onStop = onStopVoiceTyping,
                            onGrantMicPermission = onGrantMicPermission,
                            onBackToKeys = {
                                onStopVoiceTyping()
                                onPanelChange(KeyboardPanel.KEYS)
                            },
                        )
                    }
                }
            }
        }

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
                    KeyCharacterLabel(
                        text = preview.label,
                        color = palette.popupText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun RidmikUtilityTopBar(
    uiState: KeyboardUiState,
    preferences: KeyboardPreferences,
    palette: KeyboardPalette,
    onSwitchLanguageTap: () -> Unit,
    onToggleToolbarMode: () -> Unit,
    onPanelChange: (KeyboardPanel) -> Unit,
    onToggleNumberRow: () -> Unit,
    onStartVoiceTyping: () -> Unit,
    onStopVoiceTyping: () -> Unit,
    onGrantMicPermission: () -> Unit,
    onOpenLanguagesInApp: () -> Unit,
    onOpenThemesInApp: () -> Unit,
    onOpenSettings: () -> Unit,
    onSuggestionTap: (String) -> Unit,
    onInfoHintTap: () -> Unit,
) {
    if (uiState.voiceStatus != VoiceStatus.IDLE && uiState.activePanel == KeyboardPanel.KEYS) {
        InlineVoiceToolbar(
            uiState = uiState,
            palette = palette,
            onStartVoiceTyping = onStartVoiceTyping,
            onStopVoiceTyping = onStopVoiceTyping,
            onGrantMicPermission = onGrantMicPermission,
        )
        return
    }

    val hasSuggestionsOrHint = uiState.suggestions.isNotEmpty() ||
        uiState.phoneticBuffer.isNotEmpty() ||
        uiState.infoHintChip != null
    val showSuggestions = uiState.activePanel == KeyboardPanel.KEYS &&
        hasSuggestionsOrHint &&
        !uiState.showToolbarOverride

    if (showSuggestions) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(palette.toolbarBackground)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ToolbarTToggleButton(
                tint = palette.toolbarIconTint,
                contentDescription = stringResource(R.string.cd_edit_tools),
                onClick = onToggleToolbarMode,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (uiState.infoHintChip != null && uiState.suggestions.isEmpty()) {
                    Surface(
                        onClick = onInfoHintTap,
                        shape = RoundedCornerShape(8.dp),
                        color = palette.accentKeyBackground,
                        modifier = Modifier.height(30.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = palette.onAccentKey,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = uiState.infoHintChip,
                                color = palette.onAccentKey,
                                fontFamily = BanglaBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                            )
                        }
                    }
                } else {
                    val items = uiState.suggestions.take(3)
                    val arrangedSlots = when (items.size) {
                        0 -> emptyList()
                        1 -> listOf(items[0] to true)
                        2 -> listOf(items[0] to true, items[1] to false)
                        else -> listOf(items[1] to false, items[0] to true, items[2] to false)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        arrangedSlots.forEachIndexed { idx, (word, isPrimarySlot) ->
                            if (idx > 0) {
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(18.dp)
                                        .background(palette.keyHintText.copy(alpha = 0.28f)),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onSuggestionTap(word) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = word,
                                        color = if (isPrimarySlot) palette.toolbarIconTint else palette.keyText.copy(alpha = 0.85f),
                                        fontFamily = BanglaBodyFontFamily,
                                        fontWeight = if (isPrimarySlot) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = if (isPrimarySlot) 15.sp else 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (isPrimarySlot && arrangedSlots.size >= 2) {
                                        Text(
                                            text = "•••",
                                            color = palette.toolbarIconTint.copy(alpha = 0.85f),
                                            fontSize = 7.sp,
                                            lineHeight = 7.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ToolbarUtilityIcon(
                icon = Icons.Rounded.Mic,
                tint = palette.toolbarIconTint,
                contentDescription = stringResource(R.string.cd_voice_typing),
                testTag = "toolbar_mic_button",
                onClick = onStartVoiceTyping,
            )
        }
        return
    }

    // Idle / T-toggled top icon row matching reference screenshots
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .background(palette.toolbarBackground)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ToolbarTToggleButton(
            tint = palette.toolbarIconTint,
            contentDescription = stringResource(R.string.cd_globe),
            onClick = {
                if (hasSuggestionsOrHint) {
                    onToggleToolbarMode()
                } else {
                    onSwitchLanguageTap()
                }
            },
        )
        ToolbarUtilityIcon(
            icon = Icons.Rounded.SentimentSatisfiedAlt,
            tint = if (uiState.activePanel == KeyboardPanel.EMOJI) palette.accentKeyBackground else palette.toolbarIconTint,
            contentDescription = stringResource(R.string.cd_emoji),
            onClick = {
                onPanelChange(if (uiState.activePanel == KeyboardPanel.EMOJI) KeyboardPanel.KEYS else KeyboardPanel.EMOJI)
            },
        )
        ToolbarUtilityIcon(
            icon = Icons.Rounded.Public,
            tint = palette.toolbarIconTint,
            contentDescription = stringResource(R.string.cd_add_languages),
            onClick = onOpenLanguagesInApp,
        )
        ToolbarUtilityIcon(
            icon = Icons.Rounded.ContentPaste,
            tint = if (uiState.activePanel == KeyboardPanel.CLIPBOARD) palette.accentKeyBackground else palette.toolbarIconTint,
            contentDescription = stringResource(R.string.cd_clipboard),
            onClick = {
                onPanelChange(if (uiState.activePanel == KeyboardPanel.CLIPBOARD) KeyboardPanel.KEYS else KeyboardPanel.CLIPBOARD)
            },
        )
        ToolbarUtilityIcon(
            icon = Icons.Rounded.Code,
            tint = if (uiState.activePanel == KeyboardPanel.EDIT) palette.accentKeyBackground else palette.toolbarIconTint,
            contentDescription = stringResource(R.string.cd_edit_tools),
            onClick = {
                onPanelChange(if (uiState.activePanel == KeyboardPanel.EDIT) KeyboardPanel.KEYS else KeyboardPanel.EDIT)
            },
        )
        ToolbarUtilityIcon(
            icon = Icons.Rounded.Pin,
            tint = if (preferences.showNumberRow) palette.accentKeyBackground else palette.toolbarIconTint,
            contentDescription = stringResource(R.string.cd_number_row),
            onClick = onToggleNumberRow,
        )
        ToolbarUtilityIcon(
            icon = Icons.Rounded.AutoAwesome,
            tint = Color(0xFF1F7A3E),
            contentDescription = stringResource(R.string.cd_languages_shortcut),
            onClick = onOpenLanguagesInApp,
        )
        ToolbarUtilityIcon(
            icon = Icons.Rounded.Palette,
            tint = palette.toolbarIconTint,
            contentDescription = stringResource(R.string.cd_themes),
            onClick = onOpenThemesInApp,
        )
        ToolbarUtilityIcon(
            icon = Icons.Rounded.MoreHoriz,
            tint = palette.toolbarIconTint,
            contentDescription = stringResource(R.string.cd_settings),
            onClick = onOpenSettings,
        )
        ToolbarUtilityIcon(
            icon = Icons.Rounded.Mic,
            tint = if (uiState.voiceStatus == VoiceStatus.LISTENING) palette.accentKeyBackground else palette.toolbarIconTint,
            contentDescription = stringResource(R.string.cd_voice_typing),
            testTag = "toolbar_mic_button",
            onClick = {
                if (uiState.voiceStatus == VoiceStatus.LISTENING) {
                    onStopVoiceTyping()
                } else {
                    onStartVoiceTyping()
                }
            },
        )
    }
}

@Composable
private fun InlineVoiceToolbar(
    uiState: KeyboardUiState,
    palette: KeyboardPalette,
    onStartVoiceTyping: () -> Unit,
    onStopVoiceTyping: () -> Unit,
    onGrantMicPermission: () -> Unit,
) {
    val normalizedLevel = ((uiState.voiceRmsDb.coerceIn(-2f, 10f) + 2f) / 12f)
    val animatedScale by animateFloatAsState(
        targetValue = if (uiState.voiceStatus == VoiceStatus.LISTENING) {
            1f + normalizedLevel * 0.24f
        } else {
            1f
        },
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "inline_voice_mic_scale",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(palette.toolbarBackground)
            .testTag("inline_voice_toolbar"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .padding(start = 6.dp)
                .size(34.dp)
                .clip(CircleShape)
                .clickable(onClick = onStopVoiceTyping),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Stop voice typing",
                tint = palette.toolbarIconTint,
                modifier = Modifier.size(18.dp),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (uiState.voiceStatus) {
                VoiceStatus.LISTENING -> {
                    val statusLabel = if (uiState.voicePartialText.isNotBlank()) {
                        uiState.voicePartialText
                    } else if (uiState.isOfflineVoiceMode) {
                        "Listening Offline (${uiState.activeLanguage.spaceLabel})…"
                    } else {
                        "Listening (${uiState.activeLanguage.spaceLabel})…"
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size((8 + normalizedLevel * 4).dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFC107)),
                        )
                        Text(
                            text = statusLabel,
                            color = palette.toolbarIconTint,
                            fontFamily = BanglaBodyFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                VoiceStatus.PERMISSION_NEEDED -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "মাইক্রোফোন পারমিশন দিন",
                            color = palette.toolbarIconTint,
                            fontFamily = BanglaBodyFontFamily,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            onClick = onGrantMicPermission,
                            shape = RoundedCornerShape(10.dp),
                            color = palette.accentKeyBackground,
                            modifier = Modifier.height(28.dp),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "Allow",
                                    color = palette.onAccentKey,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }

                VoiceStatus.ERROR, VoiceStatus.UNAVAILABLE -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = uiState.voiceErrorMessage ?: "আবার চেষ্টা করুন",
                            color = palette.toolbarIconTint,
                            fontFamily = BanglaBodyFontFamily,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (uiState.voiceStatus == VoiceStatus.ERROR) {
                            Surface(
                                onClick = onStartVoiceTyping,
                                shape = RoundedCornerShape(10.dp),
                                color = palette.accentKeyBackground,
                                modifier = Modifier.height(28.dp),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Retry",
                                        color = palette.onAccentKey,
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        }
                    }
                }

                VoiceStatus.IDLE -> Unit
            }
        }

        // Curved golden-amber corner Mic button matching reference voice overlay screenshot
        Box(
            modifier = Modifier
                .size(width = 58.dp, height = 44.dp)
                .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                .background(
                    if (uiState.voiceStatus == VoiceStatus.LISTENING) {
                        Color(0xFFFFC107)
                    } else {
                        palette.accentKeyBackground
                    }
                )
                .clickable {
                    when (uiState.voiceStatus) {
                        VoiceStatus.LISTENING -> onStopVoiceTyping()
                        VoiceStatus.PERMISSION_NEEDED -> onGrantMicPermission()
                        else -> onStartVoiceTyping()
                    }
                }
                .testTag("inline_voice_mic_pill"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = stringResource(R.string.cd_voice_typing),
                tint = if (uiState.voiceStatus == VoiceStatus.LISTENING) {
                    Color(0xFF00695C)
                } else {
                    palette.onAccentKey
                },
                modifier = Modifier
                    .size(22.dp)
                    .scale(animatedScale),
            )
        }
    }
}

@Composable
private fun ToolbarTToggleButton(
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .testTag("toolbar_t_toggle_button")
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(21.dp)) {
            drawArc(
                color = tint,
                startAngle = -55f,
                sweepAngle = 295f,
                useCenter = false,
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text(
            text = "T",
            color = tint,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun ToolbarUtilityIcon(
    icon: ImageVector,
    tint: Color,
    contentDescription: String,
    testTag: String? = null,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun KeyboardKeyItem(
    spec: KeySpec,
    palette: KeyboardPalette,
    shiftState: ShiftState,
    imeAction: Int,
    isMultiLineField: Boolean = false,
    spaceSwipeAction: SpaceSwipeAction,
    isDenseGrid: Boolean = false,
    modifier: Modifier = Modifier,
    onPreviewChange: (String?, Offset?) -> Unit,
    onPressPulse: (Offset, Color) -> Unit,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onBackspaceRepeatStep: () -> Unit,
    onSpaceSwipeStep: (Int) -> Unit,
) {
    var isPressed by remember(spec.action) { mutableStateOf(false) }
    var keyTopCenter by remember { mutableStateOf(Offset.Zero) }
    var keyCenter by remember { mutableStateOf(Offset.Zero) }
    var tapColorCursor by remember(spec.label) { mutableIntStateOf(abs(spec.label.hashCode())) }
    var activeKeyGlowColor by remember(palette) {
        val pool = palette.glowPalette
        mutableStateOf(
            if (pool.isNotEmpty()) pool[abs(spec.label.hashCode()) % pool.size] else palette.glowPrimary
        )
    }
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val currentOnBackspaceStep by rememberUpdatedState(onBackspaceRepeatStep)
    val currentOnSpaceSwipe by rememberUpdatedState(onSpaceSwipeStep)
    val currentOnPreview by rememberUpdatedState(onPreviewChange)
    val currentOnPressPulse by rememberUpdatedState(onPressPulse)
    val currentSwipeMode by rememberUpdatedState(spaceSwipeAction)
    val currentPalette by rememberUpdatedState(palette)

    DisposableEffect(spec.action) {
        onDispose {
            isPressed = false
            currentOnPreview(null, null)
        }
    }

    LaunchedEffect(isPressed, palette.hasTapGlowAnimation) {
        if (!isPressed || !palette.hasTapGlowAnimation) return@LaunchedEffect
        val pool = palette.glowPalette
        if (pool.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(340)
            tapColorCursor = (tapColorCursor + 1) % pool.size
            val shifted = pool[tapColorCursor]
            activeKeyGlowColor = shifted
            currentOnPressPulse(keyCenter, shifted)
        }
    }

    val idleBgColor = when {
        spec.isAccent -> palette.accentKeyBackground
        spec.action == KeyAction.Shift && shiftState != ShiftState.OFF -> palette.keyBackground
        spec.isModifier -> palette.modifierKeyBackground
        else -> palette.keyBackground
    }
    val targetBgColor = when {
        palette.hasTapGlowAnimation && isPressed -> activeKeyGlowColor.copy(alpha = 0.78f)
        palette.hasTapGlowAnimation && !spec.isAccent -> idleBgColor.copy(alpha = 0.62f)
        isPressed -> palette.keyPressedBackground
        else -> idleBgColor
    }
    val bgColor by animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = tween(
            durationMillis = if (!palette.hasTapGlowAnimation) 40 else if (isPressed) 35 else 460,
        ),
        label = "key_bg_glow",
    )

    val keyScale by animateFloatAsState(
        targetValue = if (palette.hasTapGlowAnimation && isPressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 750f),
        label = "key_tap_scale",
    )

    val animatedBorderColor by animateColorAsState(
        targetValue = when {
            !palette.hasTapGlowAnimation -> Color.Transparent
            isPressed -> activeKeyGlowColor
            else -> palette.keyBorderColor
        },
        animationSpec = tween(durationMillis = if (isPressed) 35 else 420),
        label = "key_glow_border",
    )

    val needsDarkInkOnGlow = palette.hasTapGlowAnimation && isPressed &&
        (activeKeyGlowColor.red * 0.299f + activeKeyGlowColor.green * 0.587f + activeKeyGlowColor.blue * 0.114f) > 0.62f

    val textColor = when {
        needsDarkInkOnGlow -> Color(0xFF071412)
        spec.isAccent -> palette.onAccentKey
        spec.action == KeyAction.Shift && shiftState != ShiftState.OFF -> palette.accentKeyBackground
        spec.isModifier -> palette.onModifierKey
        spec.isDynamicHighlighted -> palette.dynamicKeyText
        else -> palette.keyText
    }

    val isTextKey = spec.action is KeyAction.Text && !spec.isModifier
    val shadowLayerColor = if (palette.hasTapGlowAnimation) Color.Transparent else palette.keyShadow

    Box(
        modifier = modifier
            .scale(keyScale)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                keyTopCenter = Offset(pos.x + coords.size.width / 2f, pos.y)
                keyCenter = Offset(
                    pos.x + coords.size.width / 2f,
                    pos.y + coords.size.height / 2f,
                )
            }
            .clip(RoundedCornerShape(6.dp))
            .background(shadowLayerColor)
            .padding(bottom = if (palette.hasTapGlowAnimation) 0.dp else 1.5.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .then(
                if (palette.hasTapGlowAnimation) {
                    Modifier.border(
                        width = if (isPressed) 1.6.dp else 0.8.dp,
                        color = animatedBorderColor,
                        shape = RoundedCornerShape(6.dp),
                    )
                } else {
                    Modifier
                }
            )
            .pointerInput(spec.action) {
                val cursorStepPx = with(density) { 16.dp.toPx() }
                val langSwipePx = with(density) { 42.dp.toPx() }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val pool = currentPalette.glowPalette
                    if (pool.isNotEmpty()) {
                        activeKeyGlowColor = pool[tapColorCursor % pool.size]
                        tapColorCursor = (tapColorCursor + 2) % pool.size
                    } else {
                        activeKeyGlowColor = currentPalette.glowPrimary
                    }
                    isPressed = true
                    currentOnPressPulse(keyCenter, activeKeyGlowColor)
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
                            spec.action == KeyAction.Enter ||
                            (spec.action is KeyAction.Text && (
                                !spec.secondaryOutput.isNullOrEmpty() ||
                                    spec.output.equals("v", ignoreCase = true) ||
                                    spec.output.equals("c", ignoreCase = true)
                                ))
                        ) {
                            delay(400)
                            longPressTriggered = true
                            currentOnLongPress()
                            currentOnPreview(null, null)
                        }
                    }

                    var completedNormally = false
                    try {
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
                        completedNormally = true
                    } finally {
                        longPressJob.cancel()
                        isPressed = false
                        currentOnPreview(null, null)
                    }

                    if (completedNormally && !longPressTriggered && !didSwipe && spec.action != KeyAction.Backspace) {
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
                Box(modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = stringResource(R.string.cd_globe),
                        tint = palette.toolbarIconTint,
                        modifier = Modifier
                            .size(22.dp)
                            .align(Alignment.Center),
                    )
                    Text(
                        text = "...",
                        color = textColor.copy(alpha = 0.85f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 4.dp, bottom = 1.dp),
                    )
                }
            }
            KeyAction.ToggleEmoji -> {
                Icon(
                    imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                    contentDescription = stringResource(R.string.cd_emoji),
                    tint = textColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            KeyAction.Enter -> {
                val forceReturnArrow = isMultiLineField && shiftState != ShiftState.OFF
                val isActionKey = !forceReturnArrow && (
                    imeAction == EditorInfo.IME_ACTION_SEARCH ||
                        imeAction == EditorInfo.IME_ACTION_SEND ||
                        imeAction == EditorInfo.IME_ACTION_GO ||
                        imeAction == EditorInfo.IME_ACTION_NEXT ||
                        imeAction == EditorInfo.IME_ACTION_DONE
                    )
                val enterIcon = if (!isActionKey) {
                    Icons.AutoMirrored.Rounded.KeyboardReturn
                } else {
                    when (imeAction) {
                        EditorInfo.IME_ACTION_SEARCH -> Icons.Rounded.Search
                        EditorInfo.IME_ACTION_SEND -> Icons.AutoMirrored.Rounded.Send
                        EditorInfo.IME_ACTION_GO -> Icons.AutoMirrored.Rounded.ArrowForward
                        EditorInfo.IME_ACTION_NEXT -> Icons.AutoMirrored.Rounded.ArrowForward
                        EditorInfo.IME_ACTION_DONE -> Icons.Rounded.Done
                        else -> Icons.AutoMirrored.Rounded.KeyboardReturn
                    }
                }
                Box(modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = enterIcon,
                        contentDescription = stringResource(R.string.cd_enter),
                        tint = textColor,
                        modifier = Modifier
                            .size(21.dp)
                            .align(Alignment.Center),
                    )
                    if (isActionKey) {
                        Text(
                            text = "↵",
                            color = textColor.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 1.dp, end = 4.dp),
                        )
                    }
                }
            }
            KeyAction.Space -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "◀",
                        color = palette.keyHintText.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                    )
                    Text(
                        text = spec.label,
                        color = palette.keyText.copy(alpha = 0.8f),
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "▶",
                        color = palette.keyHintText.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                    )
                }
            }
            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!spec.secondaryLabel.isNullOrEmpty()) {
                        KeyCharacterLabel(
                            text = spec.secondaryLabel,
                            color = if (spec.isModifier) textColor.copy(alpha = 0.85f) else palette.keyHintText,
                            fontSize = if (spec.isCompactText) 10.sp else 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 2.dp, end = 3.5.dp),
                        )
                    }
                    if (spec.isModifier && (spec.output == "," || spec.output == "." || spec.output == "।")) {
                        Text(
                            text = "...",
                            color = textColor.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 3.dp, bottom = 1.dp),
                        )
                    }
                    KeyCharacterLabel(
                        text = spec.label,
                        color = textColor,
                        fontWeight = if (spec.isModifier) FontWeight.Bold else FontWeight.Medium,
                        fontSize = when {
                            spec.isModifier -> 15.sp
                            isDenseGrid -> 19.sp
                            spec.isCompactText -> 20.sp
                            else -> 22.sp
                        },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .then(
                                if (!spec.secondaryLabel.isNullOrEmpty() && !spec.isModifier) {
                                    Modifier.padding(top = 5.dp)
                                } else {
                                    Modifier
                                }
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceTypingPanel(
    palette: KeyboardPalette,
    language: WorldLanguage,
    status: VoiceStatus,
    partialText: String,
    errorMessage: String?,
    onRetry: () -> Unit,
    onStop: () -> Unit,
    onGrantMicPermission: () -> Unit,
    onBackToKeys: () -> Unit,
) {
    val pulseTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(224.dp)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.keyBackground,
            ) {
                Text(
                    text = "Voice • ${language.nativeName}",
                    color = palette.keyText,
                    fontFamily = BanglaBodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            IconButton(onClick = onBackToKeys) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Back to keyboard",
                    tint = palette.toolbarIconTint,
                )
            }
        }

        when (status) {
            VoiceStatus.PERMISSION_NEEDED -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "ভয়েস টাইপিংয়ের জন্য মাইক্রোফোন পারমিশন দিন",
                        color = palette.keyText,
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    )
                    Button(
                        onClick = onGrantMicPermission,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentKeyBackground,
                            contentColor = palette.onAccentKey,
                        ),
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Allow Microphone")
                    }
                }
            }

            VoiceStatus.UNAVAILABLE, VoiceStatus.ERROR -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = errorMessage ?: "Could not recognize speech. Try again.",
                        color = palette.keyText,
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onBackToKeys) {
                            Text("Keyboard", color = palette.keyText)
                        }
                        if (status == VoiceStatus.ERROR) {
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accentKeyBackground,
                                    contentColor = palette.onAccentKey,
                                ),
                            ) {
                                Text("Try Again")
                            }
                        }
                    }
                }
            }

            VoiceStatus.IDLE, VoiceStatus.LISTENING -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .scale(if (status == VoiceStatus.LISTENING) pulseScale else 1f)
                            .clip(CircleShape)
                            .background(palette.accentKeyBackground)
                            .clickable {
                                if (status == VoiceStatus.LISTENING) onStop() else onRetry()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (status == VoiceStatus.LISTENING) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = "Voice toggle",
                            tint = palette.onAccentKey,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Text(
                        text = partialText.ifBlank {
                            if (status == VoiceStatus.LISTENING) "Speak now… (শুনছি, কথা বলুন)" else "Tap mic to speak"
                        },
                        color = palette.keyText,
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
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
    val sections = remember(recentEmojis) {
        val recentSection = if (recentEmojis.isNotEmpty()) {
            listOf(EmojiSection(EmojiCategoryId.RECENT, recentEmojis))
        } else {
            emptyList()
        }
        recentSection + EmojiCatalog.allSectionsWithoutRecent
    }

    val sectionStartIndices = remember(sections) {
        var cursor = 0
        buildMap {
            sections.forEach { section ->
                put(section.id, cursor)
                cursor += 1 + section.emojis.size
            }
        }
    }

    val categoryTabs: List<Pair<EmojiCategoryId, ImageVector>> = remember {
        listOf(
            EmojiCategoryId.RECENT to Icons.Rounded.Schedule,
            EmojiCategoryId.SMILEYS_PEOPLE to Icons.Rounded.SentimentSatisfiedAlt,
            EmojiCategoryId.ANIMALS_NATURE to Icons.Rounded.LocalFlorist,
            EmojiCategoryId.FOOD_DRINK to Icons.Rounded.Cake,
            EmojiCategoryId.ACTIVITIES to Icons.Rounded.SportsBasketball,
            EmojiCategoryId.TRAVEL_PLACES to Icons.Rounded.DirectionsCar,
            EmojiCategoryId.OBJECTS to Icons.Rounded.WorkspacePremium,
            EmojiCategoryId.SYMBOLS to Icons.Rounded.ChangeHistory,
            EmojiCategoryId.FLAGS to Icons.Rounded.Flag,
        )
    }

    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    var isSearchOpen by remember { mutableStateOf(false) }
    var selectedSearchGroupIdx by remember { mutableIntStateOf(0) }
    var isKaomojiMode by remember { mutableStateOf(false) }
    val currentBackspaceStep by rememberUpdatedState(onBackspaceStep)

    val activeCategoryId by remember(sectionStartIndices) {
        derivedStateOf {
            val firstIdx = gridState.firstVisibleItemIndex
            var current = sections.firstOrNull()?.id ?: EmojiCategoryId.SMILEYS_PEOPLE
            for ((catId, startIdx) in sectionStartIndices) {
                if (firstIdx >= startIdx) {
                    current = catId
                } else {
                    break
                }
            }
            current
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag("emoji_picker_panel"),
    ) {
        // 10-icon top category bar matching Redmi/Ridmik emoji picker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        isSearchOpen = !isSearchOpen
                        isKaomojiMode = false
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search emojis",
                    tint = if (isSearchOpen) palette.accentKeyBackground else palette.toolbarIconTint,
                    modifier = Modifier.size(20.dp),
                )
            }

            categoryTabs.forEach { (catId, iconVec) ->
                val isSelected = !isSearchOpen && !isKaomojiMode && activeCategoryId == catId
                val targetIndex = sectionStartIndices[catId] ?: 0
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            isSearchOpen = false
                            isKaomojiMode = false
                            coroutineScope.launch {
                                gridState.scrollToItem(targetIndex)
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = iconVec,
                        contentDescription = catId.titleEn,
                        tint = if (isSelected) palette.accentKeyBackground else palette.toolbarIconTint.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp),
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 6.dp)
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(palette.accentKeyBackground, RoundedCornerShape(1.dp)),
                        )
                    }
                }
            }
        }

        if (isSearchOpen) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(EmojiCatalog.searchGroups.size) { idx ->
                    val group = EmojiCatalog.searchGroups[idx]
                    val selected = selectedSearchGroupIdx == idx
                    Surface(
                        onClick = { selectedSearchGroupIdx = idx },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) palette.accentKeyBackground else palette.keyBackground,
                        modifier = Modifier.height(30.dp),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = group.label,
                                color = if (selected) palette.onAccentKey else palette.keyText,
                                fontFamily = BanglaBodyFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Scrollable emoji / kaomoji grid
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            val columnCount = if (maxWidth >= 540.dp) 12 else 9

            if (isKaomojiMode) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(EmojiCatalog.kaomojiList) { kaomoji ->
                        Surface(
                            onClick = { onEmojiTap(kaomoji) },
                            shape = RoundedCornerShape(8.dp),
                            color = palette.keyBackground.copy(alpha = 0.65f),
                            modifier = Modifier.height(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = kaomoji,
                                    color = palette.keyText,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            } else if (isSearchOpen) {
                val searchEmojis = EmojiCatalog.searchGroups.getOrNull(selectedSearchGroupIdx)?.emojis.orEmpty()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columnCount),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    items(searchEmojis) { emoji ->
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onEmojiTap(emoji) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = emoji, fontSize = 24.sp)
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(columnCount),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    sections.forEach { section ->
                        item(
                            key = "header_${section.id.name}",
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            Text(
                                text = "${section.id.titleBn} • ${section.id.titleEn} (${section.emojis.size})",
                                color = palette.keyHintText,
                                fontFamily = BanglaBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(start = 6.dp, top = 6.dp, bottom = 2.dp),
                            )
                        }
                        items(
                            items = section.emojis,
                            key = { emoji -> "${section.id.name}_$emoji" },
                        ) { emoji ->
                            Box(
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onEmojiTap(emoji) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = emoji, fontSize = 24.sp)
                            }
                        }
                    }
                }
            }
        }

        // Bottom control bar matching reference screenshots: [ABC]   [😊]  [Kaomoji]   [⌫]
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onBackToKeys)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ABC",
                    color = palette.toolbarIconTint,
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (!isKaomojiMode) palette.keyBackground.copy(alpha = 0.55f) else Color.Transparent)
                        .clickable {
                            isKaomojiMode = false
                            isSearchOpen = false
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                        contentDescription = "Emojis",
                        tint = if (!isKaomojiMode) palette.accentKeyBackground else palette.toolbarIconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (isKaomojiMode) palette.keyBackground.copy(alpha = 0.55f) else Color.Transparent)
                        .clickable {
                            isKaomojiMode = true
                            isSearchOpen = false
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mood,
                        contentDescription = "Kaomoji text faces",
                        tint = if (isKaomojiMode) palette.accentKeyBackground else palette.toolbarIconTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.modifierKeyBackground)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val repeatJob = coroutineScope.launch {
                                currentBackspaceStep()
                                delay(340)
                                while (true) {
                                    currentBackspaceStep()
                                    delay(60)
                                }
                            }
                            try {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || !change.pressed) break
                                }
                            } finally {
                                repeatJob.cancel()
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    tint = palette.onModifierKey,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
private fun ClipboardPanel(
    palette: KeyboardPalette,
    clipboardEntries: List<ClipboardEntry>,
    onPasteClip: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onClearRecent: () -> Unit,
    onPruneExpired: () -> Unit,
    onBackspaceStep: () -> Unit,
    onBackToKeys: () -> Unit,
) {
    var isManageMode by remember { mutableStateOf(false) }
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val coroutineScope = rememberCoroutineScope()
    val currentBackspaceStep by rememberUpdatedState(onBackspaceStep)

    LaunchedEffect(Unit) {
        onPruneExpired()
        while (true) {
            delay(15_000L)
            nowMillis = System.currentTimeMillis()
            onPruneExpired()
        }
    }

    val recentEntries = remember(clipboardEntries, nowMillis) {
        clipboardEntries.filter { entry ->
            !entry.isPinned && (nowMillis - entry.createdAtMillis) < CLIPBOARD_RECENT_EXPIRY_MILLIS
        }
    }
    val pinnedEntries = remember(clipboardEntries) {
        clipboardEntries.filter { it.isPinned }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(292.dp)
            .background(palette.boardBackground)
            .testTag("clipboard_panel"),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            // Top header: সাম্প্রতিক + পরিচালনা করুন
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "সাম্প্রতিক",
                    color = palette.keyText,
                    fontFamily = BanglaBodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isManageMode && recentEntries.isNotEmpty()) {
                        Surface(
                            onClick = {
                                onClearRecent()
                                selectedCardId = null
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE53935).copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = "সব মুছুন",
                                color = Color(0xFFD32F2F),
                                fontFamily = BanglaBodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Text(
                        text = if (isManageMode) "সম্পন্ন" else "পরিচালনা করুন",
                        color = if (isManageMode) palette.accentKeyBackground else palette.keyText,
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                isManageMode = !isManageMode
                                selectedCardId = null
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("clipboard_manage_button"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (recentEntries.isNotEmpty()) {
                StaggeredTwoColumnClipboardGrid(
                    entries = recentEntries,
                    isPinnedSection = false,
                    isManageMode = isManageMode,
                    selectedCardId = selectedCardId,
                    palette = palette,
                    onCardTap = { entry ->
                        if (isManageMode) {
                            selectedCardId = if (selectedCardId == entry.id) null else entry.id
                        } else {
                            selectedCardId = null
                            onPasteClip(entry.text)
                        }
                    },
                    onCardLongPress = { entry ->
                        selectedCardId = if (selectedCardId == entry.id) null else entry.id
                    },
                    onTogglePin = { entry ->
                        selectedCardId = null
                        onTogglePin(entry.id)
                    },
                    onDelete = { entry ->
                        selectedCardId = null
                        onDeleteEntry(entry.id)
                    },
                )
            } else {
                Text(
                    text = "কোনো সাম্প্রতিক কপি নেই — কপি করলে সব লেখা এখানে জমা হবে",
                    color = palette.keyHintText,
                    fontFamily = BanglaBodyFontFamily,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                )
            }

            // 30-minute expiry notice matching screenshot style
            Text(
                text = "সাম্প্রতিক কপি করা লেখাগুলো ৩০ মিনিট পর মুছে যাবে। সংরক্ষণ করে রাখতে পিন করুন!",
                color = palette.keyHintText,
                fontFamily = BanglaBodyFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
            )

            // Pinned section header: শীর্ষে
            Text(
                text = "শীর্ষে",
                color = palette.keyText,
                fontFamily = BanglaBodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 2.dp, bottom = 8.dp),
            )

            if (pinnedEntries.isNotEmpty()) {
                StaggeredTwoColumnClipboardGrid(
                    entries = pinnedEntries,
                    isPinnedSection = true,
                    isManageMode = isManageMode,
                    selectedCardId = selectedCardId,
                    palette = palette,
                    onCardTap = { entry ->
                        if (isManageMode) {
                            selectedCardId = if (selectedCardId == entry.id) null else entry.id
                        } else {
                            selectedCardId = null
                            onPasteClip(entry.text)
                        }
                    },
                    onCardLongPress = { entry ->
                        selectedCardId = if (selectedCardId == entry.id) null else entry.id
                    },
                    onTogglePin = { entry ->
                        selectedCardId = null
                        onTogglePin(entry.id)
                    },
                    onDelete = { entry ->
                        selectedCardId = null
                        onDeleteEntry(entry.id)
                    },
                )
            } else {
                Text(
                    text = "পিন করা কোনো লেখা নেই",
                    color = palette.keyHintText,
                    fontFamily = BanglaBodyFontFamily,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }

        // Bottom control bar matching Ridmik / EmojiPanel layout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(palette.toolbarBackground)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                onClick = onBackToKeys,
                shape = RoundedCornerShape(8.dp),
                color = palette.modifierKeyBackground,
                modifier = Modifier
                    .height(32.dp)
                    .testTag("clipboard_back_to_keys"),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "ABC",
                        color = palette.onModifierKey,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                }
            }

            Text(
                text = "ক্লিপবোর্ড • সাম্প্রতিক ${recentEntries.size} • শীর্ষে ${pinnedEntries.size}",
                color = palette.keyHintText,
                fontFamily = BanglaBodyFontFamily,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.modifierKeyBackground)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val repeatJob = coroutineScope.launch {
                                currentBackspaceStep()
                                delay(340)
                                while (true) {
                                    currentBackspaceStep()
                                    delay(60)
                                }
                            }
                            try {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || !change.pressed) break
                                }
                            } finally {
                                repeatJob.cancel()
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = stringResource(R.string.cd_backspace),
                    tint = palette.onModifierKey,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun StaggeredTwoColumnClipboardGrid(
    entries: List<ClipboardEntry>,
    isPinnedSection: Boolean,
    isManageMode: Boolean,
    selectedCardId: String?,
    palette: KeyboardPalette,
    onCardTap: (ClipboardEntry) -> Unit,
    onCardLongPress: (ClipboardEntry) -> Unit,
    onTogglePin: (ClipboardEntry) -> Unit,
    onDelete: (ClipboardEntry) -> Unit,
) {
    val (leftCol, rightCol) = remember(entries, isPinnedSection) {
        val left = mutableListOf<ClipboardEntry>()
        val right = mutableListOf<ClipboardEntry>()
        var leftWeight = 0
        var rightWeight = 0
        entries.forEach { item ->
            val lineBreaks = item.text.count { it == '\n' }
            val estWeight = 2 + (item.text.length / 22) + lineBreaks
            if (leftWeight <= rightWeight) {
                left.add(item)
                leftWeight += estWeight
            } else {
                right.add(item)
                rightWeight += estWeight
            }
        }
        left to right
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            leftCol.forEach { entry ->
                ClipboardItemCard(
                    entry = entry,
                    isPinnedSection = isPinnedSection,
                    showManageControls = isManageMode || selectedCardId == entry.id,
                    palette = palette,
                    onTap = { onCardTap(entry) },
                    onLongPress = { onCardLongPress(entry) },
                    onTogglePin = { onTogglePin(entry) },
                    onDelete = { onDelete(entry) },
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            rightCol.forEach { entry ->
                ClipboardItemCard(
                    entry = entry,
                    isPinnedSection = isPinnedSection,
                    showManageControls = isManageMode || selectedCardId == entry.id,
                    palette = palette,
                    onTap = { onCardTap(entry) },
                    onLongPress = { onCardLongPress(entry) },
                    onTogglePin = { onTogglePin(entry) },
                    onDelete = { onDelete(entry) },
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ClipboardItemCard(
    entry: ClipboardEntry,
    isPinnedSection: Boolean,
    showManageControls: Boolean,
    palette: KeyboardPalette,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
) {
    val borderColor = when {
        showManageControls -> palette.accentKeyBackground.copy(alpha = 0.75f)
        palette.keyBorderColor != Color.Transparent -> palette.keyBorderColor
        else -> Color.Transparent
    }
    val borderWidth = if (showManageControls) 1.2.dp else if (borderColor != Color.Transparent) 0.8.dp else 0.dp

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.keyBackground,
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (borderWidth > 0.dp) {
                    Modifier.border(borderWidth, borderColor, RoundedCornerShape(10.dp))
                } else {
                    Modifier
                }
            )
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
        ) {
            if (!isPinnedSection || showManageControls) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (entry.isPinned) {
                                    palette.accentKeyBackground.copy(alpha = 0.18f)
                                } else {
                                    palette.keyHintText.copy(alpha = 0.18f)
                                }
                            )
                            .clickable(onClick = onTogglePin)
                            .testTag("clipboard_pin_${entry.id}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = stringResource(
                                if (entry.isPinned) R.string.cd_unpin_clip else R.string.cd_pin_clip
                            ),
                            tint = if (entry.isPinned) palette.accentKeyBackground else palette.keyHintText,
                            modifier = Modifier
                                .size(15.dp)
                                .rotate(if (entry.isPinned) 0f else 35f),
                        )
                    }

                    if (showManageControls) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE53935).copy(alpha = 0.14f))
                                .clickable(onClick = onDelete)
                                .testTag("clipboard_delete_${entry.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_clip),
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = entry.text,
                color = palette.keyText,
                fontFamily = BanglaBodyFontFamily,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                maxLines = if (isPinnedSection) 7 else 6,
                overflow = TextOverflow.Ellipsis,
            )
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
            .height(224.dp)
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
                        color = palette.onModifierKey,
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                    )
                }
            }
        }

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
    val activeLang = remember(preferences.activeLanguageId) {
        WorldLanguages.findById(preferences.activeLanguageId)
    }
    val sampleRows = remember(activeLang, preferences.showNumberRow) {
        KeyboardLayouts.getRowsForLanguage(
            language = activeLang,
            shiftState = ShiftState.OFF,
            symbolPage = SymbolPage.NONE,
            showNumberRow = preferences.showNumberRow,
        )
    }

    val previewGlowTransition = rememberInfiniteTransition(label = "mini_preview_glow")
    val previewGlowPulse by previewGlowTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mini_glow_alpha",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.boardBackground,
        shadowElevation = 4.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (palette.hasTapGlowAnimation) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val pool = palette.glowPalette
                    val cGreen = pool.getOrElse(0) { Color(0xFF00E676) }
                    val cYellow = pool.getOrElse(1) { Color(0xFFFFEA00) }
                    val cRed = pool.getOrElse(3) { Color(0xFFFF1744) }
                    val cBlue = pool.getOrElse(4) { Color(0xFF2979FF) }

                    val center = Offset(size.width * 0.48f, size.height * 0.62f)
                    val radius = (size.width * 0.56f * previewGlowPulse).coerceAtLeast(1f)

                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to cGreen.copy(alpha = 0.85f * previewGlowPulse),
                            0.32f to cYellow.copy(alpha = 0.72f * previewGlowPulse),
                            0.62f to cRed.copy(alpha = 0.56f * previewGlowPulse),
                            0.85f to cBlue.copy(alpha = 0.36f * previewGlowPulse),
                            1.0f to Color.Transparent,
                            center = center,
                            radius = radius,
                        ),
                        radius = radius,
                        center = center,
                    )
                }
            }

            Column(modifier = Modifier.padding(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.toolbarBackground, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = activeLang.nativeName,
                        color = palette.keyText,
                        fontFamily = BanglaBodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                    )
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = palette.toolbarIconTint,
                        modifier = Modifier.size(15.dp),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                val miniKeyHeight = (
                    preferences.heightPreset.keyHeightDp *
                        if (sampleRows.size >= 6) 0.36f else 0.50f
                    ).dp
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    sampleRows.forEachIndexed { rowIdx, row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            row.forEachIndexed { colIdx, spec ->
                                val isMiniBlueKey = palette.hasTapGlowAnimation && rowIdx == 1 && colIdx == 2
                                val isMiniRedKey = palette.hasTapGlowAnimation && rowIdx == 2 && colIdx == 3
                                val rawBg = when {
                                    isMiniBlueKey -> Color(0xFF2979FF)
                                    isMiniRedKey -> Color(0xFFFF1744)
                                    spec.isAccent -> palette.accentKeyBackground
                                    palette.hasTapGlowAnimation && spec.action == KeyAction.Space -> palette.glowPrimary
                                    spec.isModifier -> palette.modifierKeyBackground
                                    else -> palette.keyBackground
                                }
                                val bg = if (
                                    palette.hasTapGlowAnimation &&
                                    !spec.isAccent &&
                                    spec.action != KeyAction.Space &&
                                    !isMiniBlueKey &&
                                    !isMiniRedKey
                                ) {
                                    rawBg.copy(alpha = 0.78f)
                                } else {
                                    rawBg
                                }
                                val fg = when {
                                    isMiniBlueKey || isMiniRedKey -> Color.White
                                    spec.isAccent -> palette.onAccentKey
                                    palette.hasTapGlowAnimation && spec.action == KeyAction.Space -> Color(0xFF042214)
                                    spec.isModifier -> palette.onModifierKey
                                    else -> palette.keyText
                                }
                                val miniBorder = if (palette.hasTapGlowAnimation) {
                                    when {
                                        isMiniBlueKey -> Color(0xFF2979FF)
                                        isMiniRedKey -> Color(0xFFFF1744)
                                        else -> palette.keyBorderColor
                                    }
                                } else {
                                    Color.Transparent
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(spec.weight)
                                        .height(miniKeyHeight)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(bg)
                                        .then(
                                            if (palette.hasTapGlowAnimation) {
                                                Modifier.border(0.7.dp, miniBorder, RoundedCornerShape(5.dp))
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val text = when (spec.action) {
                                        KeyAction.Backspace -> "⌫"
                                        KeyAction.Shift -> "⇧"
                                        KeyAction.Enter -> "↵"
                                        KeyAction.SwitchLanguage -> "🌐"
                                        KeyAction.ToggleEmoji -> "☺"
                                        KeyAction.Space -> activeLang.spaceLabel
                                        else -> spec.label
                                    }
                                    KeyCharacterLabel(
                                        text = text,
                                        color = fg,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 10.sp,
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
}
