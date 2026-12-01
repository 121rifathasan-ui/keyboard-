package com.example.data

import androidx.compose.ui.graphics.Color

enum class KeyboardThemeId(
    val title: String,
    val subtitle: String,
    val palette: KeyboardPalette,
) {
    RIDMIK_CLASSIC(
        title = "Classic Light",
        subtitle = "Crisp white keys & teal accent",
        palette = KeyboardPalette(
            boardBackground = Color(0xFFECEFF1),
            toolbarBackground = Color(0xFFE3E8EC),
            keyBackground = Color(0xFFFFFFFF),
            keyPressedBackground = Color(0xFFDCE3E8),
            keyShadow = Color(0xFFC5CFD6),
            modifierKeyBackground = Color(0xFFD8E0E5),
            accentKeyBackground = Color(0xFF00897B),
            onAccentKey = Color(0xFFFFFFFF),
            keyText = Color(0xFF1E2428),
            keyHintText = Color(0xFF60707A),
            suggestionChipBg = Color(0xFFF7F9FA),
            suggestionHighlightBg = Color(0xFFFFFFFF),
            popupBg = Color(0xFF00897B),
            popupText = Color(0xFFFFFFFF),
        ),
    ),
    RIDMIK_DARK(
        title = "Classic Dark",
        subtitle = "Graphite keys & emerald glow",
        palette = KeyboardPalette(
            boardBackground = Color(0xFF14171A),
            toolbarBackground = Color(0xFF0E1113),
            keyBackground = Color(0xFF282D33),
            keyPressedBackground = Color(0xFF394048),
            keyShadow = Color(0xFF090B0C),
            modifierKeyBackground = Color(0xFF1E2227),
            accentKeyBackground = Color(0xFF26A69A),
            onAccentKey = Color(0xFF06201D),
            keyText = Color(0xFFF3F6F8),
            keyHintText = Color(0xFF9AA6B2),
            suggestionChipBg = Color(0xFF1D2227),
            suggestionHighlightBg = Color(0xFF2A323A),
            popupBg = Color(0xFF26A69A),
            popupText = Color(0xFF06201D),
        ),
    ),
    EMERALD_NIGHT(
        title = "Emerald Night",
        subtitle = "Botanical slate & warm amber",
        palette = KeyboardPalette(
            boardBackground = Color(0xFF102021),
            toolbarBackground = Color(0xFF0C1819),
            keyBackground = Color(0xFF1C3335),
            keyPressedBackground = Color(0xFF2B4D50),
            keyShadow = Color(0xFF091314),
            modifierKeyBackground = Color(0xFF16282A),
            accentKeyBackground = Color(0xFFE87A3E),
            onAccentKey = Color(0xFFFFFFFF),
            keyText = Color(0xFFF6F3ED),
            keyHintText = Color(0xFF8AA8A8),
            suggestionChipBg = Color(0xFF182C2E),
            suggestionHighlightBg = Color(0xFF244346),
            popupBg = Color(0xFF2B4D50),
        ),
    ),
    DHAKA_TERRACOTTA(
        title = "Dhaka Terracotta",
        subtitle = "Warm espresso & clay keys",
        palette = KeyboardPalette(
            boardBackground = Color(0xFF231814),
            toolbarBackground = Color(0xFF1B120F),
            keyBackground = Color(0xFF382721),
            keyPressedBackground = Color(0xFF4F3830),
            keyShadow = Color(0xFF120B09),
            modifierKeyBackground = Color(0xFF2D1E19),
            accentKeyBackground = Color(0xFFE87A3E),
            onAccentKey = Color(0xFFFFFFFF),
            keyText = Color(0xFFFBF3EC),
            keyHintText = Color(0xFFBFA194),
            suggestionChipBg = Color(0xFF32221C),
            suggestionHighlightBg = Color(0xFF473027),
            popupBg = Color(0xFF4F3830),
        ),
    ),
}

data class KeyboardPalette(
    val boardBackground: Color,
    val toolbarBackground: Color,
    val keyBackground: Color,
    val keyPressedBackground: Color,
    val keyShadow: Color,
    val modifierKeyBackground: Color,
    val accentKeyBackground: Color,
    val onAccentKey: Color,
    val keyText: Color,
    val keyHintText: Color,
    val suggestionChipBg: Color,
    val suggestionHighlightBg: Color,
    val popupBg: Color,
    val popupText: Color = keyText,
)

enum class KeyboardMode(
    val title: String,
    val shortBadge: String,
    val spaceLabel: String,
) {
    BANGLA_PHONETIC(
        title = "ফনেটিক (Avro)",
        shortBadge = "ফনেটিক",
        spaceLabel = "অভ্র ফনেটিক",
    ),
    BANGLA_PROBHAT(
        title = "প্রভাত (Probhat)",
        shortBadge = "প্রভাত",
        spaceLabel = "প্রভাত বাংলা",
    ),
    BANGLA_JATIYA(
        title = "জাতীয় (National)",
        shortBadge = "জাতীয়",
        spaceLabel = "জাতীয় বাংলা",
    ),
    ENGLISH(
        title = "English (QWERTY)",
        shortBadge = "EN",
        spaceLabel = "English",
    );

    fun next(): KeyboardMode = when (this) {
        BANGLA_PHONETIC -> BANGLA_PROBHAT
        BANGLA_PROBHAT -> ENGLISH
        BANGLA_JATIYA -> ENGLISH
        ENGLISH -> BANGLA_PHONETIC
    }
}

enum class SpaceSwipeAction(val label: String) {
    SWITCH_LANGUAGE("Switch Language"),
    MOVE_CURSOR("Move Cursor"),
}

enum class KeyboardHeightPreset(
    val label: String,
    val keyHeightDp: Float,
) {
    COMPACT("Compact", 42f),
    STANDARD("Standard", 48f),
    TALL("Tall", 54f),
}

data class KeyboardPreferences(
    val themeId: KeyboardThemeId = KeyboardThemeId.RIDMIK_CLASSIC,
    val defaultMode: KeyboardMode = KeyboardMode.BANGLA_PHONETIC,
    val preferredFixedBangla: KeyboardMode = KeyboardMode.BANGLA_PROBHAT,
    val spaceSwipeAction: SpaceSwipeAction = SpaceSwipeAction.SWITCH_LANGUAGE,
    val showNumberRow: Boolean = true,
    val hapticFeedback: Boolean = true,
    val soundOnKeypress: Boolean = false,
    val keyPopupPreview: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val autoCapitalize: Boolean = true,
    val heightPreset: KeyboardHeightPreset = KeyboardHeightPreset.STANDARD,
    val recentEmojis: List<String> = DEFAULT_RECENT_EMOJIS,
    val pinnedSnippets: List<String> = DEFAULT_SNIPPETS,
)

val DEFAULT_RECENT_EMOJIS = listOf(
    "😊", "❤️", "👍", "😂", "🙏", "🔥", "🎉", "🇧🇩",
)

val DEFAULT_SNIPPETS = listOf(
    "আসসালামু আলাইকুম",
    "কেমন আছেন?",
    "ধন্যবাদ!",
    "আমি একটু পরে কল করছি।",
)
