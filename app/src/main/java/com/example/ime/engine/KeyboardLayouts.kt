package com.example.ime.engine

import com.example.data.KeyboardScriptLayout
import com.example.data.WorldLanguage

sealed interface KeyAction {
    data class Text(val value: String) : KeyAction
    data object Backspace : KeyAction
    data object Shift : KeyAction
    data object Enter : KeyAction
    data object Space : KeyAction
    data object ToggleSymbols : KeyAction
    data object ToggleMoreSymbols : KeyAction
    data object SwitchLanguage : KeyAction
    data object ToggleEmoji : KeyAction
}

data class KeySpec(
    val label: String,
    val output: String = label,
    val secondaryLabel: String? = null,
    val secondaryOutput: String? = secondaryLabel,
    val weight: Float = 1f,
    val isModifier: Boolean = false,
    val isAccent: Boolean = false,
    val isCompactText: Boolean = false,
    val isDynamicHighlighted: Boolean = false,
    val action: KeyAction = KeyAction.Text(output),
)

enum class SymbolPage {
    NONE,
    PRIMARY,
    SECONDARY,
}

enum class ShiftState {
    OFF,
    SINGLE,
    CAPS_LOCK,
}

object KeyboardLayouts {

    val englishNumberRow: List<KeySpec> = (1..9).map { KeySpec(it.toString()) } + KeySpec("0")

    val banglaNumberRow: List<KeySpec> = listOf(
        KeySpec("১", secondaryLabel = "1"),
        KeySpec("২", secondaryLabel = "2"),
        KeySpec("৩", secondaryLabel = "3"),
        KeySpec("৪", secondaryLabel = "4"),
        KeySpec("৫", secondaryLabel = "5"),
        KeySpec("৬", secondaryLabel = "6"),
        KeySpec("৭", secondaryLabel = "7"),
        KeySpec("৮", secondaryLabel = "8"),
        KeySpec("৯", secondaryLabel = "9"),
        KeySpec("০", secondaryLabel = "0"),
    )

    val numericPadRows: List<List<KeySpec>> = listOf(
        listOf(KeySpec("1"), KeySpec("2"), KeySpec("3"), KeySpec("-", isModifier = true)),
        listOf(KeySpec("4"), KeySpec("5"), KeySpec("6"), KeySpec("+", isModifier = true)),
        listOf(KeySpec("7"), KeySpec("8"), KeySpec("9"), KeySpec(label = "DEL", isModifier = true, action = KeyAction.Backspace)),
        listOf(KeySpec("*", isModifier = true), KeySpec("0"), KeySpec("#", isModifier = true), KeySpec(label = "ENTER", isModifier = true, isAccent = true, action = KeyAction.Enter)),
    )

    fun getRowsForLanguage(
        language: WorldLanguage,
        shiftState: ShiftState,
        symbolPage: SymbolPage,
        showNumberRow: Boolean,
        isNumericField: Boolean = false,
        precedingConsonant: String? = null,
    ): List<List<KeySpec>> {
        if (isNumericField && symbolPage == SymbolPage.NONE) {
            return numericPadRows
        }
        val isBangla = language.scriptLayout == KeyboardScriptLayout.BANGLA_PROBHAT ||
            language.scriptLayout == KeyboardScriptLayout.BANGLA_PHONETIC ||
            language.scriptLayout == KeyboardScriptLayout.BANGLA_JATIYA ||
            language.scriptLayout == KeyboardScriptLayout.BANGLA_BORNOMALA

        if (symbolPage == SymbolPage.PRIMARY) {
            return symbolPrimaryRows(language.spaceLabel, language.periodChar, isBangla)
        }
        if (symbolPage == SymbolPage.SECONDARY) {
            return symbolSecondaryRows(language.spaceLabel, isBangla)
        }

        val numRow = if (showNumberRow && language.scriptLayout != KeyboardScriptLayout.BANGLA_BORNOMALA) {
            if (isBangla) banglaNumberRow else englishNumberRow
        } else {
            null
        }

        val shifted = shiftState != ShiftState.OFF
        val letterRows = when (language.scriptLayout) {
            KeyboardScriptLayout.LATIN_QWERTY -> englishRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.LATIN_ACCENTED -> accentedLatinRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.BANGLA_PHONETIC -> phoneticRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.BANGLA_PROBHAT -> probhatRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.BANGLA_JATIYA -> jatiyaRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.BANGLA_BORNOMALA -> bornomalaRows(precedingConsonant, language.spaceLabel)
            KeyboardScriptLayout.ARABIC -> arabicRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.PERSIAN -> persianRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.URDU -> urduRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.DEVANAGARI -> devanagariRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.CYRILLIC -> cyrillicRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.GREEK -> greekRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.HEBREW -> hebrewRows(language.spaceLabel)
            KeyboardScriptLayout.KOREAN -> koreanRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.THAI -> thaiRows(shifted, language.spaceLabel)
            KeyboardScriptLayout.TAMIL -> tamilRows(shifted, language.spaceLabel)
        }

        return if (numRow != null) listOf(numRow) + letterRows else letterRows
    }

    private fun englishRows(upper: Boolean, spaceLabel: String): List<List<KeySpec>> {
        fun ch(lower: String, hint: String? = null): KeySpec {
            val text = if (upper) lower.uppercase() else lower
            return KeySpec(label = text, output = text, secondaryLabel = hint)
        }

        val r1 = listOf(
            ch("q", "1"), ch("w", "2"), ch("e", "3"), ch("r", "4"), ch("t", "5"),
            ch("y", "6"), ch("u", "7"), ch("i", "8"), ch("o", "9"), ch("p", "0"),
        )
        val r2 = listOf(
            ch("a", "@"), ch("s", "#"), ch("d", "&"), ch("f", "*"), ch("g", "-"),
            ch("h", "!"), ch("j", "?"), ch("k", "("), ch("l", ")"),
        )
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.45f, isModifier = true, action = KeyAction.Shift),
            ch("z", "\""), ch("x"), ch("c"), ch("v"),
            ch("b", "'"), ch("n", ":"), ch("m", "/"),
            KeySpec(label = "DEL", weight = 1.45f, isModifier = true, action = KeyAction.Backspace),
        )
        val r4 = bottomRow(
            symbolLabel = "?123",
            commaChar = ",",
            periodChar = ".",
            periodAlt = "?",
            spaceLabel = spaceLabel,
        )
        return listOf(r1, r2, r3, r4)
    }

    private fun accentedLatinRows(upper: Boolean, spaceLabel: String): List<List<KeySpec>> {
        fun ch(lower: String, accentHint: String? = null): KeySpec {
            val text = if (upper) lower.uppercase() else lower
            val accentOut = if (upper) accentHint?.uppercase() else accentHint
            return KeySpec(label = text, output = text, secondaryLabel = accentOut, secondaryOutput = accentOut)
        }

        val r1 = listOf(
            ch("q", "1"), ch("w", "2"), ch("e", "é"), ch("r", "4"), ch("t", "þ"),
            ch("y", "ü"), ch("u", "ú"), ch("i", "í"), ch("o", "ó"), ch("p", "0"),
        )
        val r2 = listOf(
            ch("a", "á"), ch("s", "ß"), ch("d", "ð"), ch("f", "*"), ch("g", "ğ"),
            ch("h", "!"), ch("j", "?"), ch("k", "("), ch("l", "ł"),
        )
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.45f, isModifier = true, action = KeyAction.Shift),
            ch("z", "ż"), ch("x"), ch("c", "ç"), ch("v"),
            ch("b", "'"), ch("n", "ñ"), ch("m", "/"),
            KeySpec(label = "DEL", weight = 1.45f, isModifier = true, action = KeyAction.Backspace),
        )
        val r4 = bottomRow(
            symbolLabel = "?123",
            commaChar = ",",
            periodChar = ".",
            periodAlt = "?",
            spaceLabel = spaceLabel,
        )
        return listOf(r1, r2, r3, r4)
    }

    private fun phoneticRows(upper: Boolean, spaceLabel: String): List<List<KeySpec>> {
        fun pk(lower: String, hint: String): KeySpec {
            val text = if (upper) lower.uppercase() else lower
            return KeySpec(label = text, output = text, secondaryLabel = hint, secondaryOutput = null)
        }

        val r1 = listOf(
            pk("q", "ক"), pk("w", "্ব"), pk("e", "ে"), pk("r", if (upper) "ড়" else "র"), pk("t", if (upper) "ট" else "ত"),
            pk("y", if (upper) "্য" else "য়"), pk("u", if (upper) "ঊ" else "ু"), pk("i", if (upper) "ঈ" else "ি"), pk("o", if (upper) "ও" else "অ"), pk("p", "প"),
        )
        val r2 = listOf(
            pk("a", "া"), pk("s", if (upper) "শ" else "স"), pk("d", if (upper) "ড" else "দ"), pk("f", "ফ"), pk("g", "গ"),
            pk("h", "হ"), pk("j", "জ"), pk("k", "ক"), pk("l", "ল"),
        )
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.45f, isModifier = true, action = KeyAction.Shift),
            pk("z", "য"), pk("x", "ক্ষ"), pk("c", "চ"), pk("v", "ভ"),
            pk("b", "ব"), pk("n", if (upper) "ণ" else "ন"), pk("m", "ম"),
            KeySpec(label = "DEL", weight = 1.45f, isModifier = true, action = KeyAction.Backspace),
        )
        val r4 = bottomRow(
            symbolLabel = "?১২৩",
            commaChar = ",",
            periodChar = ".",
            periodAlt = "!",
            spaceLabel = spaceLabel,
        )
        return listOf(r1, r2, r3, r4)
    }

    /**
     * Exact Ridmik Probhat 12-9-10-7 layout matching the reference screenshot.
     */
    private fun probhatRows(shifted: Boolean, spaceLabel: String): List<List<KeySpec>> {
        return if (!shifted) {
            val r1 = listOf(
                KeySpec("দ", secondaryLabel = "ধ", isCompactText = true),
                KeySpec("ূ", secondaryLabel = "ঊ", isCompactText = true),
                KeySpec("ী", secondaryLabel = "ঈ", isCompactText = true),
                KeySpec("র", secondaryLabel = "ড়", isCompactText = true),
                KeySpec("ট", secondaryLabel = "ঠ", isCompactText = true),
                KeySpec("এ", secondaryLabel = "ঐ", isCompactText = true),
                KeySpec("ু", secondaryLabel = "উ", isCompactText = true),
                KeySpec("ি", secondaryLabel = "ই", isCompactText = true),
                KeySpec("ও", secondaryLabel = "ঔ", isCompactText = true),
                KeySpec("প", secondaryLabel = "ফ", isCompactText = true),
                KeySpec("ে", secondaryLabel = "ৈ", isCompactText = true),
                KeySpec("ো", secondaryLabel = "ৌ", isCompactText = true),
            )
            val r2 = listOf(
                KeySpec("া", secondaryLabel = "অ"),
                KeySpec("স", secondaryLabel = "ষ"),
                KeySpec("ড", secondaryLabel = "ঢ"),
                KeySpec("ত", secondaryLabel = "থ"),
                KeySpec("গ", secondaryLabel = "ঘ"),
                KeySpec("হ", secondaryLabel = "ঃ"),
                KeySpec("জ", secondaryLabel = "ঝ"),
                KeySpec("ক", secondaryLabel = "খ"),
                KeySpec("ল", secondaryLabel = "ং"),
            )
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.42f, isModifier = true, action = KeyAction.Shift),
                KeySpec("য়", secondaryLabel = "্য", isCompactText = true),
                KeySpec("শ", secondaryLabel = "ঢ়", isCompactText = true),
                KeySpec("চ", secondaryLabel = "ছ", isCompactText = true),
                KeySpec("আ", secondaryLabel = "ঋ", isCompactText = true),
                KeySpec("ব", secondaryLabel = "ভ", isCompactText = true),
                KeySpec("ন", secondaryLabel = "ণ", isCompactText = true),
                KeySpec("ম", secondaryLabel = "ঙ", isCompactText = true),
                KeySpec("ৃ", secondaryLabel = "ৎ", isCompactText = true),
                KeySpec("্", secondaryLabel = "ঁ", isCompactText = true),
                KeySpec(label = "DEL", weight = 1.42f, isModifier = true, action = KeyAction.Backspace),
            )
            val r4 = bottomRow(
                symbolLabel = "?১২৩",
                commaChar = ",",
                periodChar = "।",
                periodAlt = ".",
                spaceLabel = spaceLabel,
            )
            listOf(r1, r2, r3, r4)
        } else {
            val r1 = listOf(
                KeySpec("ধ", secondaryLabel = "দ", isCompactText = true),
                KeySpec("ঊ", secondaryLabel = "ূ", isCompactText = true),
                KeySpec("ঈ", secondaryLabel = "ী", isCompactText = true),
                KeySpec("ড়", secondaryLabel = "র", isCompactText = true),
                KeySpec("ঠ", secondaryLabel = "ট", isCompactText = true),
                KeySpec("ঐ", secondaryLabel = "এ", isCompactText = true),
                KeySpec("উ", secondaryLabel = "ু", isCompactText = true),
                KeySpec("ই", secondaryLabel = "ি", isCompactText = true),
                KeySpec("ঔ", secondaryLabel = "ও", isCompactText = true),
                KeySpec("ফ", secondaryLabel = "প", isCompactText = true),
                KeySpec("ৈ", secondaryLabel = "ে", isCompactText = true),
                KeySpec("ৌ", secondaryLabel = "ো", isCompactText = true),
            )
            val r2 = listOf(
                KeySpec("অ", secondaryLabel = "া"),
                KeySpec("ষ", secondaryLabel = "স"),
                KeySpec("ঢ", secondaryLabel = "ড"),
                KeySpec("থ", secondaryLabel = "ত"),
                KeySpec("ঘ", secondaryLabel = "গ"),
                KeySpec("ঃ", secondaryLabel = "হ"),
                KeySpec("ঝ", secondaryLabel = "জ"),
                KeySpec("খ", secondaryLabel = "ক"),
                KeySpec("ং", secondaryLabel = "ল"),
            )
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.42f, isModifier = true, action = KeyAction.Shift),
                KeySpec("য", secondaryLabel = "য়", isCompactText = true),
                KeySpec("ঢ়", secondaryLabel = "শ", isCompactText = true),
                KeySpec("ছ", secondaryLabel = "চ", isCompactText = true),
                KeySpec("ঋ", secondaryLabel = "আ", isCompactText = true),
                KeySpec("ভ", secondaryLabel = "ব", isCompactText = true),
                KeySpec("ণ", secondaryLabel = "ন", isCompactText = true),
                KeySpec("ঙ", secondaryLabel = "ম", isCompactText = true),
                KeySpec("ৎ", secondaryLabel = "ৃ", isCompactText = true),
                KeySpec("ঁ", secondaryLabel = "্", isCompactText = true),
                KeySpec(label = "DEL", weight = 1.42f, isModifier = true, action = KeyAction.Backspace),
            )
            val r4 = bottomRow(
                symbolLabel = "?১২৩",
                commaChar = ",",
                periodChar = "।",
                periodAlt = ".",
                spaceLabel = spaceLabel,
            )
            listOf(r1, r2, r3, r4)
        }
    }

    private fun jatiyaRows(shifted: Boolean, spaceLabel: String): List<List<KeySpec>> {
        return if (!shifted) {
            val r1 = listOf(
                KeySpec("ঙ", secondaryLabel = "ং"), KeySpec("য", secondaryLabel = "য়"),
                KeySpec("ড", secondaryLabel = "ঢ"), KeySpec("প", secondaryLabel = "ফ"),
                KeySpec("ট", secondaryLabel = "ঠ"), KeySpec("চ", secondaryLabel = "ছ"),
                KeySpec("জ", secondaryLabel = "ঝ"), KeySpec("হ", secondaryLabel = "ঃ"),
                KeySpec("গ", secondaryLabel = "ঘ"), KeySpec("ড়", secondaryLabel = "ঢ়"),
            )
            val r2 = listOf(
                KeySpec("ৃ", secondaryLabel = "ঋ"), KeySpec("ু", secondaryLabel = "ূ"),
                KeySpec("ি", secondaryLabel = "ী"), KeySpec("া", secondaryLabel = "অ"),
                KeySpec("্", secondaryLabel = "ৎ"), KeySpec("ব", secondaryLabel = "ভ"),
                KeySpec("ক", secondaryLabel = "খ"), KeySpec("ত", secondaryLabel = "থ"),
                KeySpec("দ", secondaryLabel = "ধ"), KeySpec("ে", secondaryLabel = "ৈ"),
            )
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
                KeySpec("ো", secondaryLabel = "ৌ"), KeySpec("ং", secondaryLabel = "ঁ"),
                KeySpec("স", secondaryLabel = "ষ"), KeySpec("শ", secondaryLabel = "স"),
                KeySpec("ন", secondaryLabel = "ণ"), KeySpec("র", secondaryLabel = "ড়"),
                KeySpec("ল", secondaryLabel = "য়"), KeySpec("ম", secondaryLabel = "ঙ"),
                KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
            )
            val r4 = bottomRow("?১২৩", ",", "।", ".", spaceLabel)
            listOf(r1, r2, r3, r4)
        } else {
            val r1 = listOf(
                KeySpec("ং", secondaryLabel = "ঙ"), KeySpec("য়", secondaryLabel = "য"),
                KeySpec("ঢ", secondaryLabel = "ড"), KeySpec("ফ", secondaryLabel = "প"),
                KeySpec("ঠ", secondaryLabel = "ট"), KeySpec("ছ", secondaryLabel = "চ"),
                KeySpec("ঝ", secondaryLabel = "জ"), KeySpec("ঃ", secondaryLabel = "হ"),
                KeySpec("ঘ", secondaryLabel = "গ"), KeySpec("ঢ়", secondaryLabel = "ড়"),
            )
            val r2 = listOf(
                KeySpec("ঋ", secondaryLabel = "ৃ"), KeySpec("ূ", secondaryLabel = "ু"),
                KeySpec("ী", secondaryLabel = "ি"), KeySpec("অ", secondaryLabel = "আ"),
                KeySpec("আ", secondaryLabel = "া"), KeySpec("ভ", secondaryLabel = "ব"),
                KeySpec("খ", secondaryLabel = "ক"), KeySpec("থ", secondaryLabel = "ত"),
                KeySpec("ধ", secondaryLabel = "দ"), KeySpec("ৈ", secondaryLabel = "ে"),
            )
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
                KeySpec("ৌ", secondaryLabel = "ো"), KeySpec("ঁ", secondaryLabel = "ং"),
                KeySpec("ষ", secondaryLabel = "স"), KeySpec("ই", secondaryLabel = "ঈ"),
                KeySpec("ণ", secondaryLabel = "ন"), KeySpec("উ", secondaryLabel = "ঊ"),
                KeySpec("এ", secondaryLabel = "ঐ"), KeySpec("ও", secondaryLabel = "ঔ"),
                KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
            )
            val r4 = bottomRow("?১২৩", ",", "।", ".", spaceLabel)
            listOf(r1, r2, r3, r4)
        }
    }

    /**
     * 6-row Bangla Bornomala (বাংলা বর্ণমালা) layout matching standard alphabet keyboards:
     * Row 1 dynamically transforms into consonant + kar (e.g., দ দা দি দী দু দূ দে দৈ দো দৌ)
     * whenever a Bengali consonant is directly before the cursor.
     */
    private fun bornomalaRows(precedingConsonant: String?, spaceLabel: String): List<List<KeySpec>> {
        val c = precedingConsonant?.takeIf { it.isNotEmpty() }
        val r1 = if (c != null) {
            listOf(
                KeySpec(label = c, output = c, secondaryLabel = "অ", secondaryOutput = "অ", isDynamicHighlighted = true),
                KeySpec(label = "${c}া", output = "া", secondaryLabel = "আ", secondaryOutput = "আ", isDynamicHighlighted = true),
                KeySpec(label = "${c}ি", output = "ি", secondaryLabel = "ই", secondaryOutput = "ই", isDynamicHighlighted = true),
                KeySpec(label = "${c}ী", output = "ী", secondaryLabel = "ঈ", secondaryOutput = "ঈ", isDynamicHighlighted = true),
                KeySpec(label = "${c}ু", output = "ু", secondaryLabel = "উ", secondaryOutput = "উ", isDynamicHighlighted = true),
                KeySpec(label = "${c}ূ", output = "ূ", secondaryLabel = "ঊ", secondaryOutput = "ঊ", isDynamicHighlighted = true),
                KeySpec(label = "${c}ে", output = "ে", secondaryLabel = "এ", secondaryOutput = "এ", isDynamicHighlighted = true),
                KeySpec(label = "${c}ৈ", output = "ৈ", secondaryLabel = "ঐ", secondaryOutput = "ঐ", isDynamicHighlighted = true),
                KeySpec(label = "${c}ো", output = "ো", secondaryLabel = "ও", secondaryOutput = "ও", isDynamicHighlighted = true),
                KeySpec(label = "${c}ৌ", output = "ৌ", secondaryLabel = "ঔ", secondaryOutput = "ঔ", isDynamicHighlighted = true),
            )
        } else {
            listOf(
                KeySpec("অ", isDynamicHighlighted = true),
                KeySpec("আ", secondaryLabel = "া", secondaryOutput = "া", isDynamicHighlighted = true),
                KeySpec("ই", secondaryLabel = "ি", secondaryOutput = "ি", isDynamicHighlighted = true),
                KeySpec("ঈ", secondaryLabel = "ী", secondaryOutput = "ী", isDynamicHighlighted = true),
                KeySpec("উ", secondaryLabel = "ু", secondaryOutput = "ু", isDynamicHighlighted = true),
                KeySpec("ঊ", secondaryLabel = "ূ", secondaryOutput = "ূ", isDynamicHighlighted = true),
                KeySpec("এ", secondaryLabel = "ে", secondaryOutput = "ে", isDynamicHighlighted = true),
                KeySpec("ঐ", secondaryLabel = "ৈ", secondaryOutput = "ৈ", isDynamicHighlighted = true),
                KeySpec("ও", secondaryLabel = "ো", secondaryOutput = "ো", isDynamicHighlighted = true),
                KeySpec("ঔ", secondaryLabel = "ৌ", secondaryOutput = "ৌ", isDynamicHighlighted = true),
            )
        }

        val r2 = listOf(
            KeySpec("ক"), KeySpec("খ"), KeySpec("গ"), KeySpec("ঘ"), KeySpec("ঙ"),
            KeySpec("চ"), KeySpec("ছ"), KeySpec("জ"), KeySpec("ঝ"), KeySpec("ঞ"),
        )
        val r3 = listOf(
            KeySpec("ট"), KeySpec("ঠ"), KeySpec("ড"), KeySpec("ঢ"), KeySpec("ণ"),
            KeySpec("ত"), KeySpec("থ"), KeySpec("দ"), KeySpec("ধ"), KeySpec("ন"),
        )
        val r4 = listOf(
            KeySpec("প"), KeySpec("ফ"), KeySpec("ব"), KeySpec("ভ"), KeySpec("ম"),
            KeySpec("য"), KeySpec("র"), KeySpec("ল"), KeySpec("শ"), KeySpec("ষ"),
        )
        val riKey = if (c != null) {
            KeySpec(label = "${c}ৃ", output = "ৃ", secondaryLabel = "ঋ", secondaryOutput = "ঋ", isDynamicHighlighted = true)
        } else {
            KeySpec(label = "ঋ", output = "ঋ", secondaryLabel = "ৃ", secondaryOutput = "ৃ", isDynamicHighlighted = true)
        }
        val r5 = listOf(
            KeySpec("স"),
            KeySpec("হ"),
            KeySpec("ড়"),
            KeySpec("ঢ়"),
            KeySpec("য়"),
            KeySpec("ৎ", secondaryLabel = "ঃ", secondaryOutput = "ঃ"),
            KeySpec(label = "্য", output = "\u09CD\u09AF", secondaryLabel = "ং", secondaryOutput = "ং"),
            riKey,
            KeySpec(label = "্", output = "্", secondaryLabel = "ঁ", secondaryOutput = "ঁ"),
            KeySpec(label = "DEL", isModifier = true, action = KeyAction.Backspace),
        )
        val r6 = bottomRow(
            symbolLabel = "?১২৩",
            commaChar = ",",
            periodChar = "।",
            periodAlt = ".",
            spaceLabel = spaceLabel,
        )
        return listOf(r1, r2, r3, r4, r5, r6)
    }

    private fun arabicRows(shifted: Boolean, spaceLabel: String): List<List<KeySpec>> {
        val r1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج").map {
            KeySpec(it, isCompactText = true)
        }
        val r2 = listOf(
            KeySpec("ش"), KeySpec("س"), KeySpec("ي"), KeySpec("ب"), KeySpec("ل"),
            KeySpec("ا", secondaryLabel = if (shifted) "آ" else "أ"),
            KeySpec("ت"), KeySpec("ن"), KeySpec("م"), KeySpec("ك"), KeySpec("ط"),
        )
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.25f, isModifier = true, action = KeyAction.Shift),
            KeySpec("ئ", isCompactText = true), KeySpec("ء", isCompactText = true), KeySpec("ؤ", isCompactText = true),
            KeySpec("ر", isCompactText = true), KeySpec("لا", isCompactText = true), KeySpec("ى", isCompactText = true),
            KeySpec("ة", isCompactText = true), KeySpec("و", isCompactText = true), KeySpec("ز", isCompactText = true),
            KeySpec("ظ", isCompactText = true),
            KeySpec(label = "DEL", weight = 1.25f, isModifier = true, action = KeyAction.Backspace),
        )
        return listOf(r1, r2, r3, bottomRow("?123", "،", ".", "؟", spaceLabel))
    }

    private fun persianRows(shifted: Boolean, spaceLabel: String): List<List<KeySpec>> {
        val r1 = listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "چ").map {
            KeySpec(it, isCompactText = true)
        }
        val r2 = listOf("ش", "س", "ی", "ب", "ل", if (shifted) "آ" else "ا", "ت", "ن", "م", "ک", "گ").map {
            KeySpec(it, isCompactText = true)
        }
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.3f, isModifier = true, action = KeyAction.Shift),
            KeySpec("ظ"), KeySpec("ط"), KeySpec("ز"), KeySpec("ر"), KeySpec("ذ"),
            KeySpec("د"), KeySpec("پ"), KeySpec("و"), KeySpec("ژ"),
            KeySpec(label = "DEL", weight = 1.3f, isModifier = true, action = KeyAction.Backspace),
        )
        return listOf(r1, r2, r3, bottomRow("?123", "،", ".", "؟", spaceLabel))
    }

    private fun urduRows(shifted: Boolean, spaceLabel: String): List<List<KeySpec>> {
        val r1 = listOf("ق", "و", "ع", "ر", "ت", "ے", "ء", "ی", "ہ", "پ").map { KeySpec(it) }
        val r2 = listOf("ا", "س", "د", "ف", "گ", "ح", "ج", "ک", "ل", if (shifted) "آ" else "ٹ").map { KeySpec(it) }
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
            KeySpec("ز"), KeySpec("ش"), KeySpec("چ"), KeySpec("ط"), KeySpec("ب"),
            KeySpec("ن"), KeySpec("م"), KeySpec("ں"),
            KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
        )
        return listOf(r1, r2, r3, bottomRow("?123", "،", "۔", "؟", spaceLabel))
    }

    private fun devanagariRows(shifted: Boolean, spaceLabel: String): List<List<KeySpec>> {
        return if (!shifted) {
            val r1 = listOf("ौ", "ै", "ा", "ी", "ू", "ब", "ह", "ग", "द", "ज", "ड").map { KeySpec(it, isCompactText = true) }
            val r2 = listOf("ो", "े", "्", "ि", "ु", "प", "र", "क", "त", "च", "ट").map { KeySpec(it, isCompactText = true) }
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
                KeySpec("ं"), KeySpec("म"), KeySpec("न"), KeySpec("व"), KeySpec("ल"),
                KeySpec("स"), KeySpec("य"), KeySpec("श"),
                KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
            )
            listOf(r1, r2, r3, bottomRow("?123", ",", "।", ".", spaceLabel))
        } else {
            val r1 = listOf("औ", "ऐ", "आ", "ई", "ऊ", "भ", "ङ", "घ", "ध", "झ", "ढ").map { KeySpec(it, isCompactText = true) }
            val r2 = listOf("ओ", "ए", "अ", "इ", "उ", "फ", "ऱ", "ख", "थ", "छ", "ठ").map { KeySpec(it, isCompactText = true) }
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
                KeySpec("ँ"), KeySpec("ण"), KeySpec("ष"), KeySpec("ऋ"), KeySpec("ळ"),
                KeySpec("ः"), KeySpec("ज्ञ"), KeySpec("त्र"),
                KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
            )
            listOf(r1, r2, r3, bottomRow("?123", ",", "।", ".", spaceLabel))
        }
    }

    private fun cyrillicRows(upper: Boolean, spaceLabel: String): List<List<KeySpec>> {
        fun ck(s: String): KeySpec {
            val ch = if (upper) s.uppercase() else s
            return KeySpec(ch, isCompactText = true)
        }
        val r1 = listOf("й", "ц", "у", "к", "е", "н", "г", "ш", "щ", "з", "х").map(::ck)
        val r2 = listOf("ф", "ы", "в", "а", "п", "р", "о", "л", "д", "ж", "э").map(::ck)
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.25f, isModifier = true, action = KeyAction.Shift),
            ck("я"), ck("ч"), ck("с"), ck("м"), ck("и"), ck("т"), ck("ь"), ck("б"), ck("ю"),
            KeySpec(label = "DEL", weight = 1.25f, isModifier = true, action = KeyAction.Backspace),
        )
        return listOf(r1, r2, r3, bottomRow("?123", ",", ".", "?", spaceLabel))
    }

    private fun greekRows(upper: Boolean, spaceLabel: String): List<List<KeySpec>> {
        fun gk(s: String): KeySpec {
            val ch = if (upper) s.uppercase() else s
            return KeySpec(ch)
        }
        val r1 = listOf(";", "ς", "ε", "ρ", "τ", "υ", "θ", "ι", "ο", "π").map(::gk)
        val r2 = listOf("α", "σ", "δ", "φ", "γ", "η", "ξ", "κ", "λ").map(::gk)
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.4f, isModifier = true, action = KeyAction.Shift),
            gk("ζ"), gk("χ"), gk("ψ"), gk("ω"), gk("β"), gk("ν"), gk("μ"),
            KeySpec(label = "DEL", weight = 1.4f, isModifier = true, action = KeyAction.Backspace),
        )
        return listOf(r1, r2, r3, bottomRow("?123", ",", ".", "?", spaceLabel))
    }

    private fun hebrewRows(spaceLabel: String): List<List<KeySpec>> {
        val r1 = listOf("ק", "ר", "א", "ט", "ו", "ן", "ם", "פ").map { KeySpec(it) }
        val r2 = listOf("ש", "ד", "ג", "כ", "ע", "י", "ח", "ל", "ך", "ף").map { KeySpec(it) }
        val r3 = listOf(
            KeySpec("ז"), KeySpec("ס"), KeySpec("ב"), KeySpec("ה"), KeySpec("נ"),
            KeySpec("מ"), KeySpec("צ"), KeySpec("ת"), KeySpec("ץ"),
            KeySpec(label = "DEL", weight = 1.4f, isModifier = true, action = KeyAction.Backspace),
        )
        return listOf(r1, r2, r3, bottomRow("?123", ",", ".", "?", spaceLabel))
    }

    private fun koreanRows(shifted: Boolean, spaceLabel: String): List<List<KeySpec>> {
        val r1 = if (shifted) {
            listOf("ㅃ", "ㅉ", "ㄸ", "ㄲ", "ㅆ", "ㅛ", "ㅕ", "ㅑ", "ㅒ", "ㅖ")
        } else {
            listOf("ㅂ", "ㅈ", "ㄷ", "ㄱ", "ㅅ", "ㅛ", "ㅕ", "ㅑ", "ㅐ", "ㅔ")
        }.map { KeySpec(it) }
        val r2 = listOf("ㅁ", "ㄴ", "ㅇ", "ㄹ", "ㅎ", "ㅗ", "ㅓ", "ㅏ", "ㅣ").map { KeySpec(it) }
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.4f, isModifier = true, action = KeyAction.Shift),
            KeySpec("ㅋ"), KeySpec("ㅌ"), KeySpec("ㅊ"), KeySpec("ㅍ"),
            KeySpec("ㅠ"), KeySpec("ㅜ"), KeySpec("ㅡ"),
            KeySpec(label = "DEL", weight = 1.4f, isModifier = true, action = KeyAction.Backspace),
        )
        return listOf(r1, r2, r3, bottomRow("?123", ",", ".", "?", spaceLabel))
    }

    private fun thaiRows(shifted: Boolean, spaceLabel: String): List<List<KeySpec>> {
        val r1 = if (shifted) {
            listOf("๐", "ฎ", "ฑ", "ธ", "ํ", "๊", "ณ", "ฯ", "ญ", "ฐ")
        } else {
            listOf("ๆ", "ไ", "ำ", "พ", "ะ", "ั", "ี", "ร", "น", "ย")
        }.map { KeySpec(it) }
        val r2 = if (shifted) {
            listOf("ฤ", "ฆ", "ฏ", "โ", "ฌ", "็", "๋", "ษ", "ศ", "ซ")
        } else {
            listOf("ฟ", "ห", "ก", "ด", "เ", "้", "่", "า", "ส", "ว")
        }.map { KeySpec(it) }
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
            KeySpec("ผ"), KeySpec("ป"), KeySpec("แ"), KeySpec("อ"),
            KeySpec("ิ"), KeySpec("ื"), KeySpec("ท"), KeySpec("ม"),
            KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
        )
        return listOf(r1, r2, r3, bottomRow("?123", ",", ".", "?", spaceLabel))
    }

    private fun tamilRows(shifted: Boolean, spaceLabel: String): List<List<KeySpec>> {
        val r1 = if (shifted) {
            listOf("ஆ", "ஈ", "ஊ", "ஐ", "ஏ", "ள", "ற", "ன", "ட", "ண")
        } else {
            listOf("அ", "இ", "உ", "எ", "ஒ", "க", "ச", "த", "ந", "ப")
        }.map { KeySpec(it) }
        val r2 = listOf("ா", "ி", "ீ", "ு", "ூ", "ெ", "ே", "ை", "ொ", "ோ").map { KeySpec(it) }
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
            KeySpec("்"), KeySpec("ம"), KeySpec("ய"), KeySpec("ர"),
            KeySpec("ல"), KeySpec("வ"), KeySpec("ழ"), KeySpec("ஷ"),
            KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
        )
        return listOf(r1, r2, r3, bottomRow("?123", ",", ".", "?", spaceLabel))
    }

    private fun symbolPrimaryRows(spaceLabel: String, periodChar: String, isBangla: Boolean): List<List<KeySpec>> {
        val r1 = if (isBangla) banglaNumberRow else englishNumberRow
        val r2 = listOf(
            KeySpec("@"), KeySpec("#"), KeySpec(if (isBangla) "৳" else "$", secondaryLabel = if (isBangla) "$" else "৳"),
            KeySpec("_"), KeySpec("&"), KeySpec("-"), KeySpec("+"), KeySpec("("), KeySpec(")"), KeySpec("/"),
        )
        val r3 = listOf(
            KeySpec(label = "=\\<", weight = 1.4f, isModifier = true, action = KeyAction.ToggleMoreSymbols),
            KeySpec("*"), KeySpec("\""), KeySpec("'"), KeySpec(":"), KeySpec(";"), KeySpec("!"), KeySpec("?"),
            KeySpec(label = "DEL", weight = 1.4f, isModifier = true, action = KeyAction.Backspace),
        )
        val r4 = bottomRow(
            symbolLabel = if (isBangla) "কখগ" else "ABC",
            commaChar = ",",
            periodChar = periodChar,
            periodAlt = if (isBangla) "." else "?",
            spaceLabel = spaceLabel,
        )
        return listOf(r1, r2, r3, r4)
    }

    private fun symbolSecondaryRows(spaceLabel: String, isBangla: Boolean): List<List<KeySpec>> {
        val r1 = listOf(
            KeySpec("~"), KeySpec("`"), KeySpec("|"), KeySpec("•"), KeySpec("√"),
            KeySpec("π"), KeySpec("÷"), KeySpec("×"), KeySpec("§"), KeySpec("∆"),
        )
        val r2 = listOf(
            KeySpec("£"), KeySpec("€"), KeySpec("¥"), KeySpec("৳"), KeySpec("^"),
            KeySpec("°"), KeySpec("="), KeySpec("{"), KeySpec("}"), KeySpec("\\"),
        )
        val r3 = listOf(
            KeySpec(label = if (isBangla) "?১২৩" else "?123", weight = 1.4f, isModifier = true, action = KeyAction.ToggleSymbols),
            KeySpec("%"), KeySpec("©"), KeySpec("®"), KeySpec("™"), KeySpec("✓"), KeySpec("["), KeySpec("]"),
            KeySpec(label = "DEL", weight = 1.4f, isModifier = true, action = KeyAction.Backspace),
        )
        val r4 = bottomRow(
            symbolLabel = if (isBangla) "কখগ" else "ABC",
            commaChar = "<",
            periodChar = ">",
            periodAlt = "...",
            spaceLabel = spaceLabel,
        )
        return listOf(r1, r2, r3, r4)
    }

    /**
     * Bottom row matching Screenshot 1 & 2:
     * [?123] [Globe] [,] [ < Language > ] [.] [Emoji] [Enter]
     */
    private fun bottomRow(
        symbolLabel: String,
        commaChar: String,
        periodChar: String,
        periodAlt: String,
        spaceLabel: String,
    ): List<KeySpec> = listOf(
        KeySpec(label = symbolLabel, weight = 1.25f, isModifier = true, action = KeyAction.ToggleSymbols),
        KeySpec(label = "GLOBE", weight = 0.90f, isModifier = true, action = KeyAction.SwitchLanguage),
        KeySpec(label = commaChar, output = commaChar, weight = 0.85f, isModifier = true),
        KeySpec(label = spaceLabel, weight = 2.95f, action = KeyAction.Space),
        KeySpec(label = periodChar, output = periodChar, secondaryLabel = periodAlt, weight = 0.85f, isModifier = true),
        KeySpec(label = "EMOJI", weight = 0.90f, isModifier = true, action = KeyAction.ToggleEmoji),
        KeySpec(label = "ENTER", weight = 1.40f, isModifier = true, isAccent = true, action = KeyAction.Enter),
    )

    val emojiCategories: List<Pair<String, List<String>>> = listOf(
        "😊" to listOf(
            "😊", "😂", "🥰", "😍", "🤩", "😘", "😅", "🤣",
            "😉", "😌", "🥺", "😭", "😎", "🤔", "😴", "🥳",
            "😇", "🤗", "🤭", "😳", "😤", "😢", "🤯", "🤩",
        ),
        "👍" to listOf(
            "👍", "👎", "🙏", "👏", "🤝", "✌️", "🤞", "🫶",
            "💪", "👌", "👋", "🙌", "✍️", "👀", "🎉", "🔥",
            "✨", "💯", "⭐", "🌟", "💐", "🌹", "☕", "🍵",
        ),
        "❤️" to listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🤍", "🖤",
            "💖", "💘", "💝", "💕", "💓", "❤️‍🔥", "💔", "💞",
        ),
        "🇧🇩" to listOf(
            "🇧🇩", "🕌", "🌙", "🌸", "🌺", "🌻", "🌿", "🌴",
            "🍚", "🍛", "🫖", "🥭", "🚲", "🚤", "📚", "💻",
        ),
    )
}
