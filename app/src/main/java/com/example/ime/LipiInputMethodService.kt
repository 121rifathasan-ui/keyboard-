package com.example.ime

import android.Manifest
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.InputType
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import java.util.Locale
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.data.CLIPBOARD_RECENT_EXPIRY_MILLIS
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardPreferencesRepository
import com.example.data.KeyboardScriptLayout
import com.example.data.SpaceSwipeAction
import com.example.data.WorldLanguages
import com.example.ime.engine.KeySpec
import com.example.ime.engine.ShiftState
import com.example.ime.engine.SuggestionEngine
import com.example.ime.engine.SymbolPage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LipiInputMethodService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var repository: KeyboardPreferencesRepository
    private val preferencesFlow = MutableStateFlow(KeyboardPreferences())
    private val uiStateFlow = MutableStateFlow(KeyboardUiState())

    private var rootComposeView: View? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var hasVoiceComposingText = false
    private var voiceTriedOffline = false
    private var voiceTriedFallbackLocale = false
    private var lastShiftTapMillis = 0L
    private var lastSpaceTapMillis = 0L
    private var isPasswordInputActive = false
    private var clipboardManager: ClipboardManager? = null
    private val primaryClipChangedListener = ClipboardManager.OnPrimaryClipChangedListener {
        captureSystemClipboard(forceCapture = true)
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        clipboardManager = (getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.also { cm ->
            try {
                cm.addPrimaryClipChangedListener(primaryClipChangedListener)
            } catch (_: Exception) {
                // Safe ignore if OS restricts listener registration
            }
        }

        repository = KeyboardPreferencesRepository(applicationContext)
        serviceScope.launch {
            repository.preferencesFlow.collect { prefs ->
                preferencesFlow.value = prefs
                val resolvedLang = WorldLanguages.findById(prefs.activeLanguageId)
                if (uiStateFlow.value.activeLanguage.id != resolvedLang.id) {
                    applyActiveLanguage(resolvedLang.id, persist = false)
                }
            }
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onCreateInputView(): View {
        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@LipiInputMethodService)
            setViewTreeViewModelStoreOwner(this@LipiInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@LipiInputMethodService)

            setContent {
                val uiState by uiStateFlow.collectAsState()
                val prefs by preferencesFlow.collectAsState()

                LipiKeyboardRoot(
                    uiState = uiState,
                    preferences = prefs,
                    onKeyTap = ::handleKeyTap,
                    onKeyLongPress = ::handleKeyLongPress,
                    onBackspaceStep = ::handleBackspace,
                    onShiftTap = ::handleShiftTap,
                    onSpaceTap = ::handleSpaceTap,
                    onSpaceSwipe = ::handleSpaceSwipe,
                    onEnterTap = ::handleEnterTap,
                    onEnterLongPress = ::handleEnterLongPress,
                    onSwitchLanguageTap = ::handleLanguageCycle,
                    onSwitchLanguageLongPress = ::handleSystemImeSwitch,
                    onToggleSymbols = ::handleToggleSymbols,
                    onToggleMoreSymbols = ::handleToggleMoreSymbols,
                    onSuggestionTap = ::handleSuggestionTap,
                    onInfoHintTap = { openAppTab(MainActivity.TAB_LANGUAGES) },
                    onToggleToolbarMode = {
                        performKeyFeedback()
                        uiStateFlow.update { it.copy(showToolbarOverride = !it.showToolbarOverride) }
                    },
                    onPanelChange = ::handlePanelChange,
                    onToggleNumberRow = {
                        performKeyFeedback()
                        serviceScope.launch {
                            repository.setShowNumberRow(!preferencesFlow.value.showNumberRow)
                        }
                    },
                    onStartVoiceTyping = ::startVoiceTyping,
                    onStopVoiceTyping = { stopVoiceTyping(commitPartial = true) },
                    onGrantMicPermission = { openAppForMicPermission() },
                    onEmojiTap = ::handleEmojiTap,
                    onSnippetTap = ::handleSnippetTap,
                    onToggleClipboardPin = ::handleToggleClipboardPin,
                    onDeleteClipboardEntry = ::handleDeleteClipboardEntry,
                    onClearRecentClipboard = ::handleClearRecentClipboard,
                    onPruneExpiredClipboard = ::handlePruneExpiredClipboard,
                    onEditAction = ::handleEditAction,
                    onOpenLanguagesInApp = { openAppTab(MainActivity.TAB_LANGUAGES) },
                    onOpenThemesInApp = { openAppTab(MainActivity.TAB_CUSTOMIZE) },
                    onOpenSettings = { openAppTab(MainActivity.TAB_SETUP) },
                )
            }
        }

        window?.window?.decorView?.let { decorView ->
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        rootComposeView = composeView
        return composeView
    }

    override fun onWindowShown() {
        super.onWindowShown()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        captureSystemClipboard(forceCapture = false)
        handlePruneExpiredClipboard()
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        stopVoiceTyping()
        commitPendingPhoneticBuffer()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        val inputType = info?.inputType ?: InputType.TYPE_NULL
        val imeAction = resolveEffectiveImeAction(info?.imeOptions ?: 0)
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        val isMultiLine = (inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0 ||
            (inputType and InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE) != 0

        val isPassword = variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
        isPasswordInputActive = isPassword

        val isNumberField = inputClass == InputType.TYPE_CLASS_NUMBER ||
            inputClass == InputType.TYPE_CLASS_PHONE

        val prefs = preferencesFlow.value
        val lang = if (isPassword) {
            WorldLanguages.findById("en_US")
        } else {
            WorldLanguages.findById(prefs.activeLanguageId)
        }

        val isLatin = lang.scriptLayout == KeyboardScriptLayout.LATIN_QWERTY ||
            lang.scriptLayout == KeyboardScriptLayout.LATIN_ACCENTED
        val autoShift = if (isLatin &&
            !isPassword &&
            !isNumberField &&
            prefs.autoCapitalize &&
            currentInputConnection?.getCursorCapsMode(inputType) != 0
        ) {
            ShiftState.SINGLE
        } else {
            ShiftState.OFF
        }

        uiStateFlow.update { current ->
            current.copy(
                activeLanguage = lang,
                shiftState = autoShift,
                symbolPage = SymbolPage.NONE,
                activePanel = KeyboardPanel.KEYS,
                phoneticBuffer = "",
                suggestions = emptyList(),
                infoHintChip = null,
                showToolbarOverride = false,
                imeAction = imeAction,
                isMultiLineField = isMultiLine,
                isNumericField = isNumberField,
                activeConsonantForBornomala = detectPrecedingBanglaConsonant(
                    ic = currentInputConnection,
                    layout = lang.scriptLayout,
                ),
            )
        }
        captureSystemClipboard(forceCapture = false)
        handlePruneExpiredClipboard()
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        val layout = uiStateFlow.value.activeLanguage.scriptLayout
        if (layout == KeyboardScriptLayout.BANGLA_BORNOMALA) {
            val consonant = detectPrecedingBanglaConsonant(currentInputConnection, layout)
            if (uiStateFlow.value.activeConsonantForBornomala != consonant) {
                uiStateFlow.update { it.copy(activeConsonantForBornomala = consonant) }
            }
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        stopVoiceTyping()
        commitPendingPhoneticBuffer()
    }

    override fun onDestroy() {
        try {
            clipboardManager?.removePrimaryClipChangedListener(primaryClipChangedListener)
        } catch (_: Exception) {
            // Safe cleanup
        }
        clipboardManager = null
        stopVoiceTyping()
        speechRecognizer?.destroy()
        speechRecognizer = null
        serviceScope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun captureSystemClipboard(forceCapture: Boolean) {
        if (isPasswordInputActive) return
        val cm = clipboardManager ?: (getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager) ?: return
        val clip = try {
            cm.primaryClip
        } catch (_: Exception) {
            null
        }
        val desc = try {
            cm.primaryClipDescription
        } catch (_: Exception) {
            clip?.description
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isSensitive = desc?.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false) == true
            if (isSensitive) return
        }

        val clipText = clip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(this)
            ?.toString()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        uiStateFlow.update { it.copy(systemClipboardText = clipText) }
        if (clipText == null) return

        val now = System.currentTimeMillis()
        val clipTimestamp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            desc?.timestamp ?: 0L
        } else {
            0L
        }
        if (!forceCapture && clipTimestamp > 0L && (now - clipTimestamp) >= CLIPBOARD_RECENT_EXPIRY_MILLIS) {
            return
        }

        val signature = "${clipTimestamp}_${clipText.hashCode()}_${clipText.length}"
        val captureTime = if (clipTimestamp > 0L && !forceCapture) clipTimestamp else now
        serviceScope.launch {
            repository.captureClipboardText(
                text = clipText,
                clipSignature = signature,
                nowMillis = captureTime,
                forceCapture = forceCapture,
            )
        }
    }

    private fun performKeyFeedback() {
        val prefs = preferencesFlow.value
        if (prefs.hapticFeedback) {
            rootComposeView?.performHapticFeedback(
                HapticFeedbackConstants.KEYBOARD_TAP,
                HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING,
            )
        }
        if (prefs.soundOnKeypress) {
            val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
        }
    }

    private fun handleKeyTap(spec: KeySpec) {
        performKeyFeedback()
        if (uiStateFlow.value.voiceStatus != VoiceStatus.IDLE) {
            stopVoiceTyping(commitPartial = true)
        }
        val ic = currentInputConnection ?: return
        val state = uiStateFlow.value
        val ch = spec.output

        if (state.activeLanguage.scriptLayout == KeyboardScriptLayout.BANGLA_PHONETIC &&
            state.symbolPage == SymbolPage.NONE &&
            !state.isNumericField &&
            ch.length == 1 &&
            (ch[0].isLetter() || ch[0] == '^' || ch[0] == ':')
        ) {
            val newBuffer = state.phoneticBuffer + ch
            val (primary, suggestions) = SuggestionEngine.getPhoneticPrimaryAndSuggestions(newBuffer)
            ic.setComposingText(primary, 1)
            uiStateFlow.update {
                it.copy(
                    phoneticBuffer = newBuffer,
                    suggestions = suggestions,
                    infoHintChip = null,
                    showToolbarOverride = false,
                    shiftState = if (it.shiftState == ShiftState.SINGLE) ShiftState.OFF else it.shiftState,
                )
            }
            return
        }

        if (state.phoneticBuffer.isNotEmpty()) {
            commitPendingPhoneticBuffer()
        }

        ic.commitText(ch, 1)

        if (state.shiftState == ShiftState.SINGLE || state.showToolbarOverride) {
            uiStateFlow.update {
                it.copy(
                    shiftState = if (it.shiftState == ShiftState.SINGLE) ShiftState.OFF else it.shiftState,
                    showToolbarOverride = false,
                )
            }
        }

        updateNonPhoneticSuggestions(ic)
    }

    private fun handleKeyLongPress(spec: KeySpec) {
        val secondary = spec.secondaryOutput
        val isCopyAllShortcut = secondary.isNullOrEmpty() && spec.output.equals("v", ignoreCase = true)
        val isPasteShortcut = secondary.isNullOrEmpty() && spec.output.equals("c", ignoreCase = true)
        if (secondary.isNullOrEmpty() && !isCopyAllShortcut && !isPasteShortcut) return

        performKeyFeedback()
        if (uiStateFlow.value.voiceStatus != VoiceStatus.IDLE) {
            stopVoiceTyping(commitPartial = true)
        }
        val ic = currentInputConnection ?: return
        if (uiStateFlow.value.phoneticBuffer.isNotEmpty()) {
            commitPendingPhoneticBuffer()
        }

        if (isCopyAllShortcut) {
            ic.performContextMenuAction(android.R.id.selectAll)
            ic.performContextMenuAction(android.R.id.copy)
            serviceScope.launch {
                delay(120)
                captureSystemClipboard(forceCapture = true)
            }
            uiStateFlow.update {
                it.copy(
                    infoHintChip = "সব কপি হয়েছে ✓",
                    showToolbarOverride = false,
                )
            }
            return
        }

        if (isPasteShortcut) {
            ic.performContextMenuAction(android.R.id.paste)
            return
        }

        if (!secondary.isNullOrEmpty()) {
            ic.commitText(secondary, 1)
            updateNonPhoneticSuggestions(ic)
        }
    }

    private fun handleBackspace() {
        performKeyFeedback()
        if (uiStateFlow.value.voiceStatus != VoiceStatus.IDLE) {
            stopVoiceTyping(commitPartial = true)
        }
        val ic = currentInputConnection ?: return
        val state = uiStateFlow.value

        if (state.phoneticBuffer.isNotEmpty()) {
            val trimmed = state.phoneticBuffer.dropLast(1)
            if (trimmed.isEmpty()) {
                ic.setComposingText("", 1)
                ic.finishComposingText()
                uiStateFlow.update {
                    it.copy(phoneticBuffer = "", suggestions = emptyList())
                }
            } else {
                val (primary, suggestions) = SuggestionEngine.getPhoneticPrimaryAndSuggestions(trimmed)
                ic.setComposingText(primary, 1)
                uiStateFlow.update {
                    it.copy(phoneticBuffer = trimmed, suggestions = suggestions)
                }
            }
            return
        }

        val selectedText = ic.getSelectedText(0)
        if (!selectedText.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            ic.deleteSurroundingTextInCodePoints(1, 0)
        }
        updateNonPhoneticSuggestions(ic)
    }

    private fun handleShiftTap() {
        performKeyFeedback()
        val now = System.currentTimeMillis()
        val isDoubleTap = (now - lastShiftTapMillis) < 350L
        lastShiftTapMillis = now

        val layout = uiStateFlow.value.activeLanguage.scriptLayout
        val supportsCapsLock = layout == KeyboardScriptLayout.LATIN_QWERTY ||
            layout == KeyboardScriptLayout.LATIN_ACCENTED ||
            layout == KeyboardScriptLayout.CYRILLIC ||
            layout == KeyboardScriptLayout.GREEK

        uiStateFlow.update { current ->
            val nextShift = when {
                supportsCapsLock && isDoubleTap -> ShiftState.CAPS_LOCK
                current.shiftState == ShiftState.OFF -> ShiftState.SINGLE
                else -> ShiftState.OFF
            }
            current.copy(shiftState = nextShift)
        }
    }

    private fun handleSpaceTap() {
        performKeyFeedback()
        if (uiStateFlow.value.voiceStatus != VoiceStatus.IDLE) {
            stopVoiceTyping(commitPartial = true)
        }
        val ic = currentInputConnection ?: return
        val state = uiStateFlow.value
        val prefs = preferencesFlow.value
        val now = System.currentTimeMillis()

        if (state.phoneticBuffer.isNotEmpty()) {
            val committed = SuggestionEngine.getPhoneticPrimaryAndSuggestions(state.phoneticBuffer).first
            commitPendingPhoneticBuffer()
            ic.commitText(" ", 1)
            lastSpaceTapMillis = now
            val nextWords = SuggestionEngine.getNextWordSuggestions(committed, state.activeLanguage.scriptLayout)
            uiStateFlow.update { it.copy(suggestions = nextWords, showToolbarOverride = false) }
            return
        }

        if (prefs.doubleSpacePeriod && (now - lastSpaceTapMillis) < 350L) {
            val before = ic.getTextBeforeCursor(2, 0)?.toString()
            if (before != null && before.length == 2 && before[1] == ' ' && !before[0].isWhitespace()) {
                ic.deleteSurroundingTextInCodePoints(1, 0)
                ic.commitText("${state.activeLanguage.periodChar} ", 1)
                lastSpaceTapMillis = 0L
                applyAutoCapIfNeeded(ic)
                return
            }
        }

        val lastWordBeforeSpace = extractCurrentWordBeforeCursor(ic)
        ic.commitText(" ", 1)
        lastSpaceTapMillis = now
        applyAutoCapIfNeeded(ic)
        val nextWords = SuggestionEngine.getNextWordSuggestions(lastWordBeforeSpace, state.activeLanguage.scriptLayout)
        uiStateFlow.update {
            it.copy(
                suggestions = nextWords,
                infoHintChip = null,
                showToolbarOverride = false,
                activeConsonantForBornomala = null,
            )
        }
    }

    private fun handleSpaceSwipe(stepsOrDirection: Int) {
        val prefs = preferencesFlow.value
        if (prefs.spaceSwipeAction == SpaceSwipeAction.SWITCH_LANGUAGE) {
            cycleEnabledLanguages(direction = if (stepsOrDirection >= 0) 1 else -1)
            return
        }

        val ic = currentInputConnection ?: return
        if (uiStateFlow.value.phoneticBuffer.isNotEmpty()) {
            commitPendingPhoneticBuffer()
        }
        val keyCode = if (stepsOrDirection < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        val count = kotlin.math.abs(stepsOrDirection).coerceAtMost(6)
        repeat(count) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
    }

    private fun handleEnterTap() {
        performKeyFeedback()
        if (uiStateFlow.value.voiceStatus != VoiceStatus.IDLE) {
            stopVoiceTyping(commitPartial = true)
        }
        val ic = currentInputConnection ?: return
        if (uiStateFlow.value.phoneticBuffer.isNotEmpty()) {
            commitPendingPhoneticBuffer()
        }

        val state = uiStateFlow.value
        if (state.isMultiLineField && state.shiftState != ShiftState.OFF) {
            insertNewline(ic)
            return
        }

        val action = state.imeAction
        val handledByAction = when (action) {
            EditorInfo.IME_ACTION_SEARCH,
            EditorInfo.IME_ACTION_SEND,
            EditorInfo.IME_ACTION_GO,
            EditorInfo.IME_ACTION_NEXT,
            EditorInfo.IME_ACTION_DONE -> ic.performEditorAction(action)
            else -> false
        }

        if (!handledByAction) {
            insertNewline(ic)
        }
    }

    private fun handleEnterLongPress() {
        performKeyFeedback()
        if (uiStateFlow.value.voiceStatus != VoiceStatus.IDLE) {
            stopVoiceTyping(commitPartial = true)
        }
        val ic = currentInputConnection ?: return
        if (uiStateFlow.value.phoneticBuffer.isNotEmpty()) {
            commitPendingPhoneticBuffer()
        }
        insertNewline(ic)
    }

    private fun insertNewline(ic: InputConnection) {
        ic.commitText("\n", 1)
        applyAutoCapIfNeeded(ic)
        uiStateFlow.update {
            it.copy(
                activeConsonantForBornomala = null,
                suggestions = emptyList(),
                infoHintChip = null,
                shiftState = if (it.shiftState == ShiftState.SINGLE) ShiftState.OFF else it.shiftState,
            )
        }
    }

    private fun handleLanguageCycle() {
        cycleEnabledLanguages(direction = 1)
    }

    private fun cycleEnabledLanguages(direction: Int) {
        performKeyFeedback()
        val enabled = preferencesFlow.value.enabledLanguageIds
        if (enabled.size <= 1) {
            uiStateFlow.update {
                it.copy(infoHintChip = "Add more languages in App")
            }
            return
        }
        val currentIdx = enabled.indexOf(uiStateFlow.value.activeLanguage.id).takeIf { it >= 0 } ?: 0
        val nextIdx = (currentIdx + direction + enabled.size) % enabled.size
        applyActiveLanguage(enabled[nextIdx], persist = true)
    }

    private fun applyActiveLanguage(languageId: String, persist: Boolean) {
        if (uiStateFlow.value.voiceStatus != VoiceStatus.IDLE) {
            stopVoiceTyping(commitPartial = true)
        }
        commitPendingPhoneticBuffer()
        val lang = WorldLanguages.findById(languageId)
        uiStateFlow.update { current ->
            current.copy(
                activeLanguage = lang,
                shiftState = ShiftState.OFF,
                symbolPage = SymbolPage.NONE,
                activePanel = KeyboardPanel.KEYS,
                isNumericField = false,
                phoneticBuffer = "",
                suggestions = emptyList(),
                infoHintChip = null,
                voiceStatus = VoiceStatus.IDLE,
                voicePartialText = "",
                voiceErrorMessage = null,
                voiceRmsDb = 0f,
                activeConsonantForBornomala = detectPrecedingBanglaConsonant(
                    ic = currentInputConnection,
                    layout = lang.scriptLayout,
                ),
            )
        }
        if (persist) {
            serviceScope.launch {
                repository.setActiveLanguage(lang.id)
            }
        }
    }

    private fun handleSystemImeSwitch() {
        performKeyFeedback()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            switchToNextInputMethod(false)
        } else {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
            imm?.showInputMethodPicker()
        }
    }

    private fun handleToggleSymbols() {
        performKeyFeedback()
        commitPendingPhoneticBuffer()
        uiStateFlow.update { current ->
            val nextPage = if (current.symbolPage == SymbolPage.NONE) SymbolPage.PRIMARY else SymbolPage.NONE
            current.copy(
                symbolPage = nextPage,
                activePanel = KeyboardPanel.KEYS,
                isNumericField = false,
            )
        }
    }

    private fun handleToggleMoreSymbols() {
        performKeyFeedback()
        uiStateFlow.update { current ->
            val nextPage = if (current.symbolPage == SymbolPage.PRIMARY) SymbolPage.SECONDARY else SymbolPage.PRIMARY
            current.copy(symbolPage = nextPage, activePanel = KeyboardPanel.KEYS)
        }
    }

    private fun handleSuggestionTap(word: String) {
        performKeyFeedback()
        val ic = currentInputConnection ?: return
        val state = uiStateFlow.value
        val nextWords = SuggestionEngine.getNextWordSuggestions(word, state.activeLanguage.scriptLayout)

        if (state.activeLanguage.scriptLayout == KeyboardScriptLayout.BANGLA_PHONETIC &&
            state.phoneticBuffer.isNotEmpty()
        ) {
            ic.commitText("$word ", 1)
            uiStateFlow.update {
                it.copy(
                    phoneticBuffer = "",
                    suggestions = nextWords,
                    showToolbarOverride = false,
                )
            }
            return
        }

        val currentToken = extractCurrentWordBeforeCursor(ic)
        if (currentToken.isNotEmpty()) {
            ic.deleteSurroundingTextInCodePoints(currentToken.codePointCount(0, currentToken.length), 0)
        }
        ic.commitText("$word ", 1)
        applyAutoCapIfNeeded(ic)
        uiStateFlow.update {
            it.copy(
                suggestions = nextWords,
                showToolbarOverride = false,
            )
        }
    }

    private fun handlePanelChange(panel: KeyboardPanel) {
        performKeyFeedback()
        if (panel != KeyboardPanel.VOICE && uiStateFlow.value.voiceStatus != VoiceStatus.IDLE) {
            stopVoiceTyping(commitPartial = true)
        }
        if (panel != KeyboardPanel.KEYS) {
            commitPendingPhoneticBuffer()
            captureSystemClipboard(forceCapture = false)
            handlePruneExpiredClipboard()
        }
        uiStateFlow.update {
            it.copy(
                activePanel = panel,
                infoHintChip = null,
                showToolbarOverride = false,
            )
        }
    }

    private fun startVoiceTyping() {
        performKeyFeedback()
        commitPendingPhoneticBuffer()

        val hasAudioPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasAudioPermission) {
            uiStateFlow.update {
                it.copy(
                    activePanel = KeyboardPanel.KEYS,
                    voiceStatus = VoiceStatus.PERMISSION_NEEDED,
                    voicePartialText = "",
                    voiceErrorMessage = null,
                    voiceRmsDb = 0f,
                )
            }
            return
        }

        val onlineAvailable = isNetworkConnected()
        val standardAvailable = SpeechRecognizer.isRecognitionAvailable(this)
        val onDeviceAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(this)

        if (!standardAvailable && !onDeviceAvailable) {
            uiStateFlow.update {
                it.copy(
                    activePanel = KeyboardPanel.KEYS,
                    voiceStatus = VoiceStatus.UNAVAILABLE,
                    voicePartialText = "",
                    voiceErrorMessage = "এই ডিভাইসে স্পিচ সার্ভিস পাওয়া যায়নি।",
                    voiceRmsDb = 0f,
                )
            }
            return
        }

        voiceTriedOffline = !onlineAvailable
        voiceTriedFallbackLocale = false
        val primaryLocale = resolveVoiceLocale(uiStateFlow.value.activeLanguage.speechLocale)
        launchSpeechSession(localeTag = primaryLocale, preferOffline = !onlineAvailable)
    }

    private fun launchSpeechSession(localeTag: String, preferOffline: Boolean) {
        destroySpeechRecognizer()
        hasVoiceComposingText = false

        val canUseOnDevice = preferOffline &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(this)

        val recognizer = try {
            if (canUseOnDevice) {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
            } else {
                SpeechRecognizer.createSpeechRecognizer(this)
            }
        } catch (_: Exception) {
            SpeechRecognizer.createSpeechRecognizer(this)
        }
        speechRecognizer = recognizer

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_ENABLE_FORMATTING, RecognizerIntent.FORMATTING_OPTIMIZE_QUALITY)
            putExtra(RecognizerIntent.EXTRA_HIDE_PARTIAL_TRAILING_PUNCTUATION, true)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1800L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 3000L)
            if (preferOffline) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            }
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                uiStateFlow.update {
                    it.copy(
                        activePanel = KeyboardPanel.KEYS,
                        voiceStatus = VoiceStatus.LISTENING,
                        voicePartialText = "",
                        voiceErrorMessage = null,
                        voiceRmsDb = 0f,
                        isOfflineVoiceMode = preferOffline,
                    )
                }
            }

            override fun onBeginningOfSpeech() = Unit

            override fun onRmsChanged(rmsdB: Float) {
                if (uiStateFlow.value.voiceStatus == VoiceStatus.LISTENING) {
                    uiStateFlow.update { it.copy(voiceRmsDb = rmsdB) }
                }
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit

            override fun onError(error: Int) {
                if ((error == SpeechRecognizer.ERROR_NETWORK ||
                        error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT ||
                        error == SpeechRecognizer.ERROR_SERVER) && !voiceTriedOffline
                ) {
                    voiceTriedOffline = true
                    launchSpeechSession(localeTag = localeTag, preferOffline = true)
                    return
                }

                if ((error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ||
                        error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED) && !voiceTriedFallbackLocale
                ) {
                    val fallback = fallbackLocaleFor(localeTag)
                    if (fallback != null) {
                        voiceTriedFallbackLocale = true
                        launchSpeechSession(localeTag = fallback, preferOffline = preferOffline)
                        return
                    }
                }

                if (error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE &&
                    preferOffline &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ) {
                    try {
                        recognizer.triggerModelDownload(intent)
                    } catch (_: Exception) {
                        // Safe ignore if OEM recognizer does not support direct download trigger
                    }
                    if (isNetworkConnected()) {
                        launchSpeechSession(localeTag = localeTag, preferOffline = false)
                        return
                    }
                }

                val capturedPartial = uiStateFlow.value.voicePartialText.trim()
                if (error == SpeechRecognizer.ERROR_NO_MATCH && capturedPartial.isNotEmpty()) {
                    currentInputConnection?.commitText("$capturedPartial ", 1)
                    hasVoiceComposingText = false
                    uiStateFlow.update {
                        it.copy(
                            activePanel = KeyboardPanel.KEYS,
                            voiceStatus = VoiceStatus.IDLE,
                            voicePartialText = "",
                            voiceErrorMessage = null,
                            voiceRmsDb = 0f,
                        )
                    }
                    return
                }

                clearVoiceComposingTextIfNeeded()
                val message = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "কিছু শোনা যায়নি, আবার বলুন"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "কোনো কথা পাওয়া যায়নি"
                    SpeechRecognizer.ERROR_AUDIO -> "মাইক্রোফোন অডিও পাওয়া যায়নি"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "নেটওয়ার্ক নেই—অফলাইন ভয়েস প্যাক ডাউনলোড করুন"
                    SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE, SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ->
                        "${uiStateFlow.value.activeLanguage.spaceLabel} অফলাইন প্যাক পাওয়া যায়নি"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "মাইক্রোফোন পারমিশন প্রয়োজন"
                    else -> "ভয়েস চালু করা যায়নি ($error)"
                }
                uiStateFlow.update {
                    it.copy(
                        activePanel = KeyboardPanel.KEYS,
                        voiceStatus = if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                            VoiceStatus.PERMISSION_NEEDED
                        } else {
                            VoiceStatus.ERROR
                        },
                        voicePartialText = "",
                        voiceErrorMessage = message,
                        voiceRmsDb = 0f,
                    )
                }
            }

            override fun onResults(results: Bundle?) {
                val candidates = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val confidences = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
                val bestText = pickBestSpeechCandidate(candidates, confidences)
                val finalText = bestText ?: uiStateFlow.value.voicePartialText.trim()

                if (finalText.isNotEmpty()) {
                    val ic = currentInputConnection
                    ic?.commitText("$finalText ", 1)
                    hasVoiceComposingText = false
                    if (ic != null) {
                        updateNonPhoneticSuggestions(ic)
                    }
                } else {
                    clearVoiceComposingTextIfNeeded()
                }
                uiStateFlow.update {
                    it.copy(
                        activePanel = KeyboardPanel.KEYS,
                        voiceStatus = VoiceStatus.IDLE,
                        voicePartialText = "",
                        voiceErrorMessage = null,
                        voiceRmsDb = 0f,
                    )
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                if (!partial.isNullOrEmpty()) {
                    currentInputConnection?.setComposingText(partial, 1)
                    hasVoiceComposingText = true
                    uiStateFlow.update { it.copy(voicePartialText = partial) }
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        uiStateFlow.update {
            it.copy(
                activePanel = KeyboardPanel.KEYS,
                voiceStatus = VoiceStatus.LISTENING,
                voicePartialText = "",
                voiceErrorMessage = null,
                voiceRmsDb = 0f,
                isOfflineVoiceMode = preferOffline,
            )
        }
        try {
            recognizer.startListening(intent)
        } catch (_: Exception) {
            uiStateFlow.update {
                it.copy(
                    activePanel = KeyboardPanel.KEYS,
                    voiceStatus = VoiceStatus.ERROR,
                    voiceErrorMessage = "ভয়েস রেকগনিশন শুরু করা যায়নি",
                    voiceRmsDb = 0f,
                )
            }
        }
    }

    private fun stopVoiceTyping(commitPartial: Boolean = false) {
        val partial = uiStateFlow.value.voicePartialText.trim()
        if (commitPartial && hasVoiceComposingText && partial.isNotEmpty()) {
            currentInputConnection?.commitText("$partial ", 1)
            hasVoiceComposingText = false
        } else {
            clearVoiceComposingTextIfNeeded()
        }
        destroySpeechRecognizer()
        uiStateFlow.update {
            it.copy(
                voiceStatus = VoiceStatus.IDLE,
                voicePartialText = "",
                voiceErrorMessage = null,
                voiceRmsDb = 0f,
                isOfflineVoiceMode = false,
            )
        }
    }

    private fun destroySpeechRecognizer() {
        try {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
            // Safe cleanup across vendor SpeechRecognizer implementations
        }
        speechRecognizer = null
    }

    private fun clearVoiceComposingTextIfNeeded() {
        if (hasVoiceComposingText) {
            currentInputConnection?.setComposingText("", 1)
            currentInputConnection?.finishComposingText()
            hasVoiceComposingText = false
        }
    }

    private fun isNetworkConnected(): Boolean {
        return try {
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    private fun resolveVoiceLocale(rawLocale: String): String {
        val tag = rawLocale.replace('_', '-').trim()
        if (tag.isEmpty()) return "en-US"
        val parsed = Locale.forLanguageTag(tag).toLanguageTag()
        return if (parsed.isBlank() || parsed == "und") tag else parsed
    }

    private fun fallbackLocaleFor(localeTag: String): String? {
        return when {
            localeTag.equals("bn-BD", ignoreCase = true) -> "bn-IN"
            localeTag.equals("bn-IN", ignoreCase = true) -> "bn"
            localeTag.contains('-') -> localeTag.substringBefore('-')
            else -> null
        }
    }

    private fun pickBestSpeechCandidate(
        candidates: List<String>?,
        confidences: FloatArray?,
    ): String? {
        if (candidates.isNullOrEmpty()) return null
        if (confidences != null && confidences.size == candidates.size) {
            var bestIdx = -1
            var bestScore = -1f
            for (i in candidates.indices) {
                val text = candidates[i]?.trim().orEmpty()
                if (text.isNotEmpty() && confidences[i] > bestScore) {
                    bestScore = confidences[i]
                    bestIdx = i
                }
            }
            if (bestIdx >= 0) {
                return candidates[bestIdx].trim()
            }
        }
        return candidates.firstOrNull { !it.isNullOrBlank() }?.trim()
    }

    private fun handleEmojiTap(emoji: String) {
        performKeyFeedback()
        currentInputConnection?.commitText(emoji, 1)
        serviceScope.launch {
            repository.recordRecentEmoji(emoji)
        }
    }

    private fun handleSnippetTap(text: String) {
        performKeyFeedback()
        currentInputConnection?.commitText(text, 1)
    }

    private fun handleToggleClipboardPin(entryId: String) {
        performKeyFeedback()
        serviceScope.launch {
            repository.toggleClipboardPin(entryId, System.currentTimeMillis())
        }
    }

    private fun handleDeleteClipboardEntry(entryId: String) {
        performKeyFeedback()
        serviceScope.launch {
            repository.removeClipboardEntry(entryId, System.currentTimeMillis())
        }
    }

    private fun handleClearRecentClipboard() {
        performKeyFeedback()
        serviceScope.launch {
            repository.clearRecentClipboardEntries(System.currentTimeMillis())
        }
    }

    private fun handlePruneExpiredClipboard() {
        serviceScope.launch {
            repository.pruneExpiredClipboardEntries(System.currentTimeMillis())
        }
    }

    private fun handleEditAction(action: TextEditAction) {
        performKeyFeedback()
        val ic = currentInputConnection ?: return
        when (action) {
            TextEditAction.SELECT_ALL -> ic.performContextMenuAction(android.R.id.selectAll)
            TextEditAction.COPY -> {
                ic.performContextMenuAction(android.R.id.copy)
                serviceScope.launch {
                    delay(120)
                    captureSystemClipboard(forceCapture = true)
                }
            }
            TextEditAction.CUT -> {
                ic.performContextMenuAction(android.R.id.cut)
                serviceScope.launch {
                    delay(120)
                    captureSystemClipboard(forceCapture = true)
                }
            }
            TextEditAction.PASTE -> ic.performContextMenuAction(android.R.id.paste)
            TextEditAction.LEFT -> {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_LEFT))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_LEFT))
            }
            TextEditAction.RIGHT -> {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_RIGHT))
            }
            TextEditAction.UP -> {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_UP))
            }
            TextEditAction.DOWN -> {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_DOWN))
            }
        }
    }

    private fun openAppTab(tabKey: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(MainActivity.EXTRA_OPEN_TAB, tabKey)
        }
        startActivity(intent)
    }

    private fun openAppForMicPermission() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(MainActivity.EXTRA_REQUEST_MIC, true)
        }
        startActivity(intent)
    }

    private fun commitPendingPhoneticBuffer() {
        val buffer = uiStateFlow.value.phoneticBuffer
        if (buffer.isEmpty()) return
        val ic = currentInputConnection
        val (primary, _) = SuggestionEngine.getPhoneticPrimaryAndSuggestions(buffer)
        ic?.commitText(primary, 1)
        uiStateFlow.update {
            it.copy(phoneticBuffer = "", suggestions = emptyList())
        }
    }

    private fun updateNonPhoneticSuggestions(ic: InputConnection) {
        val layout = uiStateFlow.value.activeLanguage.scriptLayout
        if (layout == KeyboardScriptLayout.BANGLA_PHONETIC) return
        val currentWord = extractCurrentWordBeforeCursor(ic)
        val consonant = detectPrecedingBanglaConsonant(ic, layout)
        uiStateFlow.update {
            it.copy(
                suggestions = SuggestionEngine.getSuggestions(currentWord, layout),
                infoHintChip = null,
                activeConsonantForBornomala = consonant,
            )
        }
    }

    private fun detectPrecedingBanglaConsonant(
        ic: InputConnection?,
        layout: KeyboardScriptLayout,
    ): String? {
        if (layout != KeyboardScriptLayout.BANGLA_BORNOMALA || ic == null) return null
        val before = ic.getTextBeforeCursor(2, 0)?.toString() ?: return null
        val last = before.lastOrNull() ?: return null
        val isBanglaConsonant = (last in '\u0995'..'\u09B9') ||
            last == 'ড়' ||
            last == 'ঢ়' ||
            last == 'য়'
        return if (isBanglaConsonant) last.toString() else null
    }

    private fun extractCurrentWordBeforeCursor(ic: InputConnection): String {
        val text = ic.getTextBeforeCursor(32, 0)?.toString() ?: return ""
        val sb = StringBuilder()
        for (i in text.length - 1 downTo 0) {
            val ch = text[i]
            if (ch.isWhitespace() || ch in ".,!?।;:\"'()[]{}") break
            sb.append(ch)
        }
        return sb.reverse().toString()
    }

    private fun applyAutoCapIfNeeded(ic: InputConnection) {
        val state = uiStateFlow.value
        val prefs = preferencesFlow.value
        val layout = state.activeLanguage.scriptLayout
        val isLatin = layout == KeyboardScriptLayout.LATIN_QWERTY ||
            layout == KeyboardScriptLayout.LATIN_ACCENTED
        if (isLatin && state.shiftState == ShiftState.OFF && prefs.autoCapitalize) {
            val info = currentInputEditorInfo ?: return
            if (ic.getCursorCapsMode(info.inputType) != 0) {
                uiStateFlow.update { it.copy(shiftState = ShiftState.SINGLE) }
            }
        }
    }

    companion object {
        fun resolveEffectiveImeAction(imeOptions: Int): Int {
            if ((imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
                return EditorInfo.IME_ACTION_NONE
            }
            return imeOptions and EditorInfo.IME_MASK_ACTION
        }
    }
}
