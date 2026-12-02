package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lipiDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lipi_keyboard_prefs"
)

class KeyboardPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_ID = stringPreferencesKey("theme_id")
        val ENABLED_LANGUAGES = stringPreferencesKey("enabled_languages")
        val ACTIVE_LANGUAGE_ID = stringPreferencesKey("active_language_id")
        val DEFAULT_MODE = stringPreferencesKey("default_mode")
        val PREFERRED_FIXED_BANGLA = stringPreferencesKey("preferred_fixed_bangla")
        val SPACE_SWIPE_ACTION = stringPreferencesKey("space_swipe_action")
        val SHOW_NUMBER_ROW = booleanPreferencesKey("show_number_row")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val SOUND_ON_KEYPRESS = booleanPreferencesKey("sound_on_keypress")
        val KEY_POPUP_PREVIEW = booleanPreferencesKey("key_popup_preview")
        val DOUBLE_SPACE_PERIOD = booleanPreferencesKey("double_space_period")
        val AUTO_CAPITALIZE = booleanPreferencesKey("auto_capitalize")
        val HEIGHT_PRESET = stringPreferencesKey("height_preset")
        val RECENT_EMOJIS = stringPreferencesKey("recent_emojis")
        val PINNED_SNIPPETS = stringPreferencesKey("pinned_snippets")
    }

    val preferencesFlow: Flow<KeyboardPreferences> = context.lipiDataStore.data.map { prefs ->
        val themeId = prefs[Keys.THEME_ID]?.let { name ->
            KeyboardThemeId.entries.firstOrNull { it.name == name }
        } ?: KeyboardThemeId.RIDMIK_AQUA

        val enabledLangs = prefs[Keys.ENABLED_LANGUAGES]
            ?.split(DELIMITER)
            ?.filter { it.isNotBlank() }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf("en_US")

        val rawActiveLang = prefs[Keys.ACTIVE_LANGUAGE_ID]
        val activeLang = if (rawActiveLang != null && rawActiveLang in enabledLangs) {
            rawActiveLang
        } else {
            enabledLangs.first()
        }

        val defaultMode = prefs[Keys.DEFAULT_MODE]?.let { name ->
            KeyboardMode.entries.firstOrNull { it.name == name }
        } ?: KeyboardMode.ENGLISH

        val preferredFixed = prefs[Keys.PREFERRED_FIXED_BANGLA]?.let { name ->
            KeyboardMode.entries.firstOrNull {
                it.name == name && (it == KeyboardMode.BANGLA_PROBHAT || it == KeyboardMode.BANGLA_JATIYA)
            }
        } ?: KeyboardMode.BANGLA_PROBHAT

        val spaceSwipe = prefs[Keys.SPACE_SWIPE_ACTION]?.let { name ->
            SpaceSwipeAction.entries.firstOrNull { it.name == name }
        } ?: SpaceSwipeAction.SWITCH_LANGUAGE

        val heightPreset = prefs[Keys.HEIGHT_PRESET]?.let { name ->
            KeyboardHeightPreset.entries.firstOrNull { it.name == name }
        } ?: KeyboardHeightPreset.STANDARD

        val recentEmojis = prefs[Keys.RECENT_EMOJIS]
            ?.split(DELIMITER)
            ?.filter { it.isNotBlank() }
            ?.takeIf { it.isNotEmpty() }
            ?: DEFAULT_RECENT_EMOJIS

        val snippets = prefs[Keys.PINNED_SNIPPETS]
            ?.let { raw ->
                if (raw == EMPTY_MARKER) emptyList()
                else raw.split(SNIPPET_DELIMITER).filter { it.isNotBlank() }
            }
            ?: DEFAULT_SNIPPETS

        KeyboardPreferences(
            themeId = themeId,
            enabledLanguageIds = enabledLangs,
            activeLanguageId = activeLang,
            defaultMode = defaultMode,
            preferredFixedBangla = preferredFixed,
            spaceSwipeAction = spaceSwipe,
            showNumberRow = prefs[Keys.SHOW_NUMBER_ROW] ?: false,
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            soundOnKeypress = prefs[Keys.SOUND_ON_KEYPRESS] ?: false,
            keyPopupPreview = prefs[Keys.KEY_POPUP_PREVIEW] ?: true,
            doubleSpacePeriod = prefs[Keys.DOUBLE_SPACE_PERIOD] ?: true,
            autoCapitalize = prefs[Keys.AUTO_CAPITALIZE] ?: true,
            heightPreset = heightPreset,
            recentEmojis = recentEmojis,
            pinnedSnippets = snippets,
        )
    }

    suspend fun setTheme(themeId: KeyboardThemeId) {
        context.lipiDataStore.edit { it[Keys.THEME_ID] = themeId.name }
    }

    suspend fun addLanguage(languageId: String) {
        context.lipiDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_LANGUAGES]
                ?.split(DELIMITER)
                ?.filter { it.isNotBlank() }
                ?.takeIf { it.isNotEmpty() }
                ?: listOf("en_US")
            if (languageId !in current) {
                prefs[Keys.ENABLED_LANGUAGES] = (current + languageId).joinToString(DELIMITER)
            }
        }
    }

    suspend fun removeLanguage(languageId: String) {
        context.lipiDataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_LANGUAGES]
                ?.split(DELIMITER)
                ?.filter { it.isNotBlank() }
                ?.takeIf { it.isNotEmpty() }
                ?: listOf("en_US")
            if (current.size <= 1) return@edit
            val updated = current.filterNot { it == languageId }
            prefs[Keys.ENABLED_LANGUAGES] = updated.joinToString(DELIMITER)
            if (prefs[Keys.ACTIVE_LANGUAGE_ID] == languageId) {
                prefs[Keys.ACTIVE_LANGUAGE_ID] = updated.first()
            }
        }
    }

    suspend fun setActiveLanguage(languageId: String) {
        context.lipiDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_LANGUAGE_ID] = languageId
        }
    }

    suspend fun setDefaultMode(mode: KeyboardMode) {
        context.lipiDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_MODE] = mode.name
        }
    }

    suspend fun setPreferredFixedBangla(mode: KeyboardMode) {
        if (mode != KeyboardMode.BANGLA_PROBHAT && mode != KeyboardMode.BANGLA_JATIYA) return
        context.lipiDataStore.edit { it[Keys.PREFERRED_FIXED_BANGLA] = mode.name }
    }

    suspend fun setSpaceSwipeAction(action: SpaceSwipeAction) {
        context.lipiDataStore.edit { it[Keys.SPACE_SWIPE_ACTION] = action.name }
    }

    suspend fun setShowNumberRow(enabled: Boolean) {
        context.lipiDataStore.edit { it[Keys.SHOW_NUMBER_ROW] = enabled }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.lipiDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setSoundOnKeypress(enabled: Boolean) {
        context.lipiDataStore.edit { it[Keys.SOUND_ON_KEYPRESS] = enabled }
    }

    suspend fun setKeyPopupPreview(enabled: Boolean) {
        context.lipiDataStore.edit { it[Keys.KEY_POPUP_PREVIEW] = enabled }
    }

    suspend fun setDoubleSpacePeriod(enabled: Boolean) {
        context.lipiDataStore.edit { it[Keys.DOUBLE_SPACE_PERIOD] = enabled }
    }

    suspend fun setAutoCapitalize(enabled: Boolean) {
        context.lipiDataStore.edit { it[Keys.AUTO_CAPITALIZE] = enabled }
    }

    suspend fun setHeightPreset(preset: KeyboardHeightPreset) {
        context.lipiDataStore.edit { it[Keys.HEIGHT_PRESET] = preset.name }
    }

    suspend fun recordRecentEmoji(emoji: String) {
        context.lipiDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_EMOJIS]
                ?.split(DELIMITER)
                ?.filter { it.isNotBlank() }
                ?: DEFAULT_RECENT_EMOJIS
            val updated = (listOf(emoji) + current.filterNot { it == emoji }).take(16)
            prefs[Keys.RECENT_EMOJIS] = updated.joinToString(DELIMITER)
        }
    }

    suspend fun addSnippet(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        context.lipiDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_SNIPPETS]
                ?.let { raw ->
                    if (raw == EMPTY_MARKER) emptyList()
                    else raw.split(SNIPPET_DELIMITER).filter { it.isNotBlank() }
                }
                ?: DEFAULT_SNIPPETS
            val updated = (listOf(cleaned) + current.filterNot { it == cleaned }).take(20)
            prefs[Keys.PINNED_SNIPPETS] = updated.joinToString(SNIPPET_DELIMITER)
        }
    }

    suspend fun removeSnippet(text: String) {
        context.lipiDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_SNIPPETS]
                ?.let { raw ->
                    if (raw == EMPTY_MARKER) emptyList()
                    else raw.split(SNIPPET_DELIMITER).filter { it.isNotBlank() }
                }
                ?: DEFAULT_SNIPPETS
            val updated = current.filterNot { it == text }
            prefs[Keys.PINNED_SNIPPETS] = if (updated.isEmpty()) {
                EMPTY_MARKER
            } else {
                updated.joinToString(SNIPPET_DELIMITER)
            }
        }
    }

    private companion object {
        const val DELIMITER = "|"
        const val SNIPPET_DELIMITER = "\u001F"
        const val EMPTY_MARKER = "__EMPTY__"
    }
}
