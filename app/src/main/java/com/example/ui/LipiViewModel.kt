package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KeyboardHeightPreset
import com.example.data.KeyboardMode
import com.example.data.KeyboardPreferences
import com.example.data.KeyboardPreferencesRepository
import com.example.data.KeyboardThemeId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LipiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KeyboardPreferencesRepository(application.applicationContext)

    val preferences: StateFlow<KeyboardPreferences> = repository.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KeyboardPreferences(),
    )

    private val _imeStatus = MutableStateFlow(ImeStatusHelper.checkStatus(application))
    val imeStatus: StateFlow<ImeActivationStatus> = _imeStatus.asStateFlow()

    private val _testPadText = MutableStateFlow("")
    val testPadText: StateFlow<String> = _testPadText.asStateFlow()

    private val _phoneticSandboxInput = MutableStateFlow("ami bangla likhchi")
    val phoneticSandboxInput: StateFlow<String> = _phoneticSandboxInput.asStateFlow()

    private val _newSnippetInput = MutableStateFlow("")
    val newSnippetInput: StateFlow<String> = _newSnippetInput.asStateFlow()

    private val _languageSearchQuery = MutableStateFlow("")
    val languageSearchQuery: StateFlow<String> = _languageSearchQuery.asStateFlow()

    fun refreshImeStatus() {
        _imeStatus.value = ImeStatusHelper.checkStatus(getApplication())
    }

    fun updateTestPadText(value: String) {
        _testPadText.value = value
    }

    fun updatePhoneticSandbox(value: String) {
        _phoneticSandboxInput.value = value
    }

    fun updateNewSnippetInput(value: String) {
        _newSnippetInput.value = value
    }

    fun updateLanguageSearchQuery(query: String) {
        _languageSearchQuery.value = query
    }

    fun addLanguage(languageId: String) {
        viewModelScope.launch { repository.addLanguage(languageId) }
    }

    fun removeLanguage(languageId: String) {
        viewModelScope.launch { repository.removeLanguage(languageId) }
    }

    fun setActiveLanguage(languageId: String) {
        viewModelScope.launch { repository.setActiveLanguage(languageId) }
    }

    fun addSnippet() {
        val text = _newSnippetInput.value.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            repository.addSnippet(text)
            _newSnippetInput.value = ""
        }
    }

    fun removeSnippet(text: String) {
        viewModelScope.launch {
            repository.removeSnippet(text)
        }
    }

    fun setTheme(themeId: KeyboardThemeId) {
        viewModelScope.launch { repository.setTheme(themeId) }
    }

    fun setSpaceSwipeAction(action: com.example.data.SpaceSwipeAction) {
        viewModelScope.launch { repository.setSpaceSwipeAction(action) }
    }

    fun setShowNumberRow(enabled: Boolean) {
        viewModelScope.launch { repository.setShowNumberRow(enabled) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticFeedback(enabled) }
    }

    fun setSoundOnKeypress(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundOnKeypress(enabled) }
    }

    fun setKeyPopupPreview(enabled: Boolean) {
        viewModelScope.launch { repository.setKeyPopupPreview(enabled) }
    }

    fun setDoubleSpacePeriod(enabled: Boolean) {
        viewModelScope.launch { repository.setDoubleSpacePeriod(enabled) }
    }

    fun setAutoCapitalize(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoCapitalize(enabled) }
    }

    fun setHeightPreset(preset: KeyboardHeightPreset) {
        viewModelScope.launch { repository.setHeightPreset(preset) }
    }
}
