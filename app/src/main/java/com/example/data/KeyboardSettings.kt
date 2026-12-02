package com.example.data

import androidx.compose.ui.graphics.Color

enum class KeyboardThemeId(
    val title: String,
    val subtitle: String,
    val palette: KeyboardPalette,
) {
    RIDMIK_AQUA(
        title = "Aqua Cyan",
        subtitle = "Bright teal keys & white keycaps",
        palette = KeyboardPalette(
            boardBackground = Color(0xFF8BE5ED),
            toolbarBackground = Color(0xFF8BE5ED),
            keyBackground = Color(0xFFFFFFFF),
            keyPressedBackground = Color(0xFFE0F7FA),
            keyShadow = Color(0xFF67C5D0),
            modifierKeyBackground = Color(0xFF00BCD4),
            accentKeyBackground = Color(0xFF00BCD4),
            onAccentKey = Color(0xFFFFFFFF),
            onModifierKey = Color(0xFFFFFFFF),
            keyText = Color(0xFF004D54),
            keyHintText = Color(0xFF00838F),
            toolbarIconTint = Color(0xFF005B63),
            suggestionChipBg = Color(0xFFB8EFF5),
            suggestionHighlightBg = Color(0xFFFFFFFF),
            popupBg = Color(0xFF00838F),
            popupText = Color(0xFFFFFFFF),
            dynamicKeyText = Color(0xFF0277BD),
        ),
    ),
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
            onModifierKey = Color(0xFF1E2428),
            keyText = Color(0xFF1E2428),
            keyHintText = Color(0xFF60707A),
            toolbarIconTint = Color(0xFF37474F),
            suggestionChipBg = Color(0xFFF7F9FA),
            suggestionHighlightBg = Color(0xFFFFFFFF),
            popupBg = Color(0xFF00897B),
            popupText = Color(0xFFFFFFFF),
            dynamicKeyText = Color(0xFF1565C0),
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
            onModifierKey = Color(0xFFF3F6F8),
            keyText = Color(0xFFF3F6F8),
            keyHintText = Color(0xFF9AA6B2),
            toolbarIconTint = Color(0xFFB0BEC5),
            suggestionChipBg = Color(0xFF1D2227),
            suggestionHighlightBg = Color(0xFF2A323A),
            popupBg = Color(0xFF26A69A),
            popupText = Color(0xFF06201D),
            dynamicKeyText = Color(0xFF4FC3F7),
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
            onModifierKey = Color(0xFFFBF3EC),
            keyText = Color(0xFFFBF3EC),
            keyHintText = Color(0xFFBFA194),
            toolbarIconTint = Color(0xFFD7B9AC),
            suggestionChipBg = Color(0xFF32221C),
            suggestionHighlightBg = Color(0xFF473027),
            popupBg = Color(0xFF4F3830),
            dynamicKeyText = Color(0xFFFFB74D),
        ),
    ),
    NEON_GLOW_DARK(
        title = "Neon Glow Black",
        subtitle = "Black keys & rainbow RGB wave",
        palette = KeyboardPalette(
            boardBackground = Color(0xFF05070B),
            toolbarBackground = Color(0xFF0A0D14),
            keyBackground = Color(0xFF1A202D),
            keyPressedBackground = Color(0xFF23293A),
            keyShadow = Color(0xFF020306),
            modifierKeyBackground = Color(0xFF121722),
            accentKeyBackground = Color(0xFF2979FF),
            onAccentKey = Color(0xFFFFFFFF),
            onModifierKey = Color(0xFFEAF0FA),
            keyText = Color(0xFFFFFFFF),
            keyHintText = Color(0xFF8C97AD),
            toolbarIconTint = Color(0xFFE0E6F2),
            suggestionChipBg = Color(0xFF141924),
            suggestionHighlightBg = Color(0xFF1F2738),
            popupBg = Color(0xFF1D2330),
            popupText = Color(0xFFFFFFFF),
            keyBorderColor = Color(0xFF2A3244),
            hasTapGlowAnimation = true,
            glowPrimary = Color(0xFF00E676),
            glowSecondary = Color(0xFFFF1744),
            dynamicKeyText = Color(0xFF40C4FF),
            glowPalette = listOf(
                Color(0xFF00E676), // Parrot Green / Tiya
                Color(0xFFFFEA00), // Yellow
                Color(0xFFFF3D00), // Orange-Red
                Color(0xFFFF1744), // Red
                Color(0xFF2979FF), // Blue
                Color(0xFF00E5FF), // Cyan
                Color(0xFFD500F9), // Purple
            ),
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
    val onModifierKey: Color,
    val keyText: Color,
    val keyHintText: Color,
    val toolbarIconTint: Color,
    val suggestionChipBg: Color,
    val suggestionHighlightBg: Color,
    val popupBg: Color,
    val popupText: Color = keyText,
    val keyBorderColor: Color = Color.Transparent,
    val hasTapGlowAnimation: Boolean = false,
    val glowPrimary: Color = accentKeyBackground,
    val glowSecondary: Color = accentKeyBackground,
    val dynamicKeyText: Color = accentKeyBackground,
    val glowPalette: List<Color> = emptyList(),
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
        spaceLabel = "প্রভাত",
    ),
    BANGLA_JATIYA(
        title = "জাতীয় (National)",
        shortBadge = "জাতীয়",
        spaceLabel = "জাতীয়",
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
    COMPACT("Compact", 50f),
    STANDARD("Standard", 57f),
    TALL("Tall", 64f),
}

data class KeyboardPreferences(
    val themeId: KeyboardThemeId = KeyboardThemeId.RIDMIK_AQUA,
    val enabledLanguageIds: List<String> = listOf("en_US"),
    val activeLanguageId: String = "en_US",
    val defaultMode: KeyboardMode = KeyboardMode.ENGLISH,
    val preferredFixedBangla: KeyboardMode = KeyboardMode.BANGLA_PROBHAT,
    val spaceSwipeAction: SpaceSwipeAction = SpaceSwipeAction.SWITCH_LANGUAGE,
    val showNumberRow: Boolean = false,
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
