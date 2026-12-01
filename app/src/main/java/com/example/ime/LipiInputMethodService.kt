package com.example.ime

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.text.InputType
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodSubtype
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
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
import com.example.data.KeyboardMode
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardPreferencesRepository
import com.example.data.SpaceSwipeAction
import com.example.ime.engine.KeySpec
import com.example.ime.engine.ShiftState
import com.example.ime.engine.SuggestionEngine
import com.example.ime.engine.SymbolPage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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
    private var lastShiftTapMillis = 0L
    private var lastSpaceTapMillis = 0L
    private var hasInitializedDefaultMode = false

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        repository = KeyboardPreferencesRepository(applicationContext)
        serviceScope.launch {
            repository.preferencesFlow.collect { prefs ->
                preferencesFlow.value = prefs
                if (!hasInitializedDefaultMode) {
                    hasInitializedDefaultMode = true
                    setMode(prefs.defaultMode, resetSuggestions = true)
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
                    onSwitchLanguageTap = ::handleLanguageCycle,
                    onSwitchLanguageLongPress = ::handleSystemImeSwitch,
                    onToggleSymbols = ::handleToggleSymbols,
                    onToggleMoreSymbols = ::handleToggleMoreSymbols,
                    onSelectMode = { mode -> setMode(mode, resetSuggestions = true) },
                    onSuggestionTap = ::handleSuggestionTap,
                    onPanelChange = ::handlePanelChange,
                    onEmojiTap = ::handleEmojiTap,
                    onSnippetTap = ::handleSnippetTap,
                    onEditAction = ::handleEditAction,
                    onOpenSettings = ::openAppSettings,
                    onHideKeyboard = { requestHideSelf(0) },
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
        refreshClipboardSnippet()
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        commitPendingPhoneticBuffer()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        val imeAction = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        val inputType = info?.inputType ?: InputType.TYPE_NULL
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION

        val isPassword = variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD

        val isNumberField = inputClass == InputType.TYPE_CLASS_NUMBER ||
            inputClass == InputType.TYPE_CLASS_PHONE

        val targetMode = if (isPassword) KeyboardMode.ENGLISH else preferencesFlow.value.defaultMode
        val autoShift = if (targetMode == KeyboardMode.ENGLISH &&
            !isPassword &&
            !isNumberField &&
            preferencesFlow.value.autoCapitalize &&
            currentInputConnection?.getCursorCapsMode(inputType) != 0
        ) {
            ShiftState.SINGLE
        } else {
            ShiftState.OFF
        }

        uiStateFlow.update { current ->
            current.copy(
                mode = targetMode,
                shiftState = autoShift,
                symbolPage = SymbolPage.NONE,
                activePanel = KeyboardPanel.KEYS,
                phoneticBuffer = "",
                suggestions = SuggestionEngine.getSuggestions("", targetMode),
                imeAction = imeAction,
                isNumericField = isNumberField,
                showSystemSwitchKey = shouldOfferSystemSwitch(),
            )
        }
        refreshClipboardSnippet()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        commitPendingPhoneticBuffer()
    }

    override fun onCurrentInputMethodSubtypeChanged(newSubtype: InputMethodSubtype?) {
        super.onCurrentInputMethodSubtypeChanged(newSubtype)
        val extra = newSubtype?.extraValue ?: return
        val mode = when {
            extra.contains("mode=phonetic") -> KeyboardMode.BANGLA_PHONETIC
            extra.contains("mode=probhat") -> KeyboardMode.BANGLA_PROBHAT
            extra.contains("mode=jatiya") -> KeyboardMode.BANGLA_JATIYA
            extra.contains("mode=english") -> KeyboardMode.ENGLISH
            else -> return
        }
        setMode(mode, resetSuggestions = true)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun shouldOfferSystemSwitch(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            shouldOfferSwitchingToNextInputMethod()
        } else {
            true
        }
    }

    private fun refreshClipboardSnippet() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipText = cm?.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(this)
            ?.toString()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
        uiStateFlow.update { it.copy(systemClipboardText = clipText) }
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
        val ic = currentInputConnection ?: return
        val state = uiStateFlow.value
        val ch = spec.output

        if (state.mode == KeyboardMode.BANGLA_PHONETIC &&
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
                    shiftState = if (it.shiftState == ShiftState.SINGLE) ShiftState.OFF else it.shiftState,
                )
            }
            return
        }

        if (state.phoneticBuffer.isNotEmpty()) {
            commitPendingPhoneticBuffer()
        }

        ic.commitText(ch, 1)

        if (state.shiftState == ShiftState.SINGLE &&
            (state.mode == KeyboardMode.ENGLISH || state.mode == KeyboardMode.BANGLA_PROBHAT || state.mode == KeyboardMode.BANGLA_JATIYA)
        ) {
            uiStateFlow.update { it.copy(shiftState = ShiftState.OFF) }
        }

        updateNonPhoneticSuggestions(ic)
    }

    private fun handleKeyLongPress(spec: KeySpec) {
        val secondary = spec.secondaryOutput ?: return
        performKeyFeedback()
        val ic = currentInputConnection ?: return
        if (uiStateFlow.value.phoneticBuffer.isNotEmpty()) {
            commitPendingPhoneticBuffer()
        }
        ic.commitText(secondary, 1)
        updateNonPhoneticSuggestions(ic)
    }

    private fun handleBackspace() {
        performKeyFeedback()
        val ic = currentInputConnection ?: return
        val state = uiStateFlow.value

        if (state.phoneticBuffer.isNotEmpty()) {
            val trimmed = state.phoneticBuffer.dropLast(1)
            if (trimmed.isEmpty()) {
                ic.setComposingText("", 1)
                ic.finishComposingText()
                uiStateFlow.update {
                    it.copy(
                        phoneticBuffer = "",
                        suggestions = SuggestionEngine.getSuggestions("", it.mode),
                    )
                }
            } else {
                val (primary, suggestions) = SuggestionEngine.getPhoneticPrimaryAndSuggestions(trimmed)
                ic.setComposingText(primary, 1)
                uiStateFlow.update {
                    it.copy(
                        phoneticBuffer = trimmed,
                        suggestions = suggestions,
                    )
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

        uiStateFlow.update { current ->
            val nextShift = when {
                current.mode == KeyboardMode.ENGLISH && isDoubleTap -> ShiftState.CAPS_LOCK
                current.shiftState == ShiftState.OFF -> ShiftState.SINGLE
                else -> ShiftState.OFF
            }
            current.copy(shiftState = nextShift)
        }
    }

    private fun handleSpaceTap() {
        performKeyFeedback()
        val ic = currentInputConnection ?: return
        val state = uiStateFlow.value
        val prefs = preferencesFlow.value
        val now = System.currentTimeMillis()

        if (state.phoneticBuffer.isNotEmpty()) {
            commitPendingPhoneticBuffer()
            ic.commitText(" ", 1)
            lastSpaceTapMillis = now
            return
        }

        if (prefs.doubleSpacePeriod && (now - lastSpaceTapMillis) < 350L) {
            val before = ic.getTextBeforeCursor(2, 0)?.toString()
            if (before != null && before.length == 2 && before[1] == ' ' && !before[0].isWhitespace()) {
                val periodChar = if (state.mode == KeyboardMode.ENGLISH) "." else "।"
                ic.deleteSurroundingTextInCodePoints(1, 0)
                ic.commitText("$periodChar ", 1)
                lastSpaceTapMillis = 0L
                applyAutoCapIfNeeded(ic)
                return
            }
        }

        ic.commitText(" ", 1)
        lastSpaceTapMillis = now
        applyAutoCapIfNeeded(ic)
        uiStateFlow.update {
            it.copy(suggestions = SuggestionEngine.getSuggestions("", it.mode))
        }
    }

    private fun handleSpaceSwipe(stepsOrDirection: Int) {
        val prefs = preferencesFlow.value
        if (prefs.spaceSwipeAction == SpaceSwipeAction.SWITCH_LANGUAGE) {
            performKeyFeedback()
            val fixed = prefs.preferredFixedBangla
            val cycle = listOf(KeyboardMode.BANGLA_PHONETIC, fixed, KeyboardMode.ENGLISH)
            val currentIdx = cycle.indexOf(uiStateFlow.value.mode).takeIf { it >= 0 } ?: 0
            val nextIdx = if (stepsOrDirection >= 0) {
                (currentIdx + 1) % cycle.size
            } else {
                (currentIdx - 1 + cycle.size) % cycle.size
            }
            setMode(cycle[nextIdx], resetSuggestions = true)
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
        val ic = currentInputConnection ?: return
        if (uiStateFlow.value.phoneticBuffer.isNotEmpty()) {
            commitPendingPhoneticBuffer()
        }

        val action = uiStateFlow.value.imeAction
        val handledByAction = when (action) {
            EditorInfo.IME_ACTION_SEARCH,
            EditorInfo.IME_ACTION_SEND,
            EditorInfo.IME_ACTION_GO,
            EditorInfo.IME_ACTION_NEXT,
            EditorInfo.IME_ACTION_DONE -> ic.performEditorAction(action)
            else -> false
        }

        if (!handledByAction) {
            ic.commitText("\n", 1)
            applyAutoCapIfNeeded(ic)
        }
    }

    private fun handleLanguageCycle() {
        performKeyFeedback()
        val fixed = preferencesFlow.value.preferredFixedBangla
        val cycle = listOf(KeyboardMode.BANGLA_PHONETIC, fixed, KeyboardMode.ENGLISH)
        val currentIdx = cycle.indexOf(uiStateFlow.value.mode).takeIf { it >= 0 } ?: 0
        setMode(cycle[(currentIdx + 1) % cycle.size], resetSuggestions = true)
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

        if (state.mode == KeyboardMode.BANGLA_PHONETIC && state.phoneticBuffer.isNotEmpty()) {
            ic.commitText("$word ", 1)
            uiStateFlow.update {
                it.copy(
                    phoneticBuffer = "",
                    suggestions = SuggestionEngine.getSuggestions("", it.mode),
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
            it.copy(suggestions = SuggestionEngine.getSuggestions("", it.mode))
        }
    }

    private fun handlePanelChange(panel: KeyboardPanel) {
        performKeyFeedback()
        if (panel != KeyboardPanel.KEYS) {
            commitPendingPhoneticBuffer()
            refreshClipboardSnippet()
        }
        uiStateFlow.update { it.copy(activePanel = panel) }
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
        uiStateFlow.update { it.copy(activePanel = KeyboardPanel.KEYS) }
    }

    private fun handleEditAction(action: TextEditAction) {
        performKeyFeedback()
        val ic = currentInputConnection ?: return
        when (action) {
            TextEditAction.SELECT_ALL -> ic.performContextMenuAction(android.R.id.selectAll)
            TextEditAction.COPY -> ic.performContextMenuAction(android.R.id.copy)
            TextEditAction.CUT -> ic.performContextMenuAction(android.R.id.cut)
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

    private fun openAppSettings() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    private fun setMode(mode: KeyboardMode, resetSuggestions: Boolean) {
        commitPendingPhoneticBuffer()
        uiStateFlow.update { current ->
            current.copy(
                mode = mode,
                shiftState = ShiftState.OFF,
                symbolPage = SymbolPage.NONE,
                activePanel = KeyboardPanel.KEYS,
                isNumericField = false,
                phoneticBuffer = "",
                suggestions = if (resetSuggestions) SuggestionEngine.getSuggestions("", mode) else current.suggestions,
            )
        }
    }

    private fun commitPendingPhoneticBuffer() {
        val buffer = uiStateFlow.value.phoneticBuffer
        if (buffer.isEmpty()) return
        val ic = currentInputConnection
        val (primary, _) = SuggestionEngine.getPhoneticPrimaryAndSuggestions(buffer)
        ic?.commitText(primary, 1)
        uiStateFlow.update {
            it.copy(
                phoneticBuffer = "",
                suggestions = SuggestionEngine.getSuggestions("", it.mode),
            )
        }
    }

    private fun updateNonPhoneticSuggestions(ic: InputConnection) {
        val mode = uiStateFlow.value.mode
        if (mode == KeyboardMode.BANGLA_PHONETIC) return
        val currentWord = extractCurrentWordBeforeCursor(ic)
        uiStateFlow.update {
            it.copy(suggestions = SuggestionEngine.getSuggestions(currentWord, mode))
        }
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
        if (state.mode == KeyboardMode.ENGLISH &&
            state.shiftState == ShiftState.OFF &&
            prefs.autoCapitalize
        ) {
            val info = currentInputEditorInfo ?: return
            if (ic.getCursorCapsMode(info.inputType) != 0) {
                uiStateFlow.update { it.copy(shiftState = ShiftState.SINGLE) }
            }
        }
    }
}
