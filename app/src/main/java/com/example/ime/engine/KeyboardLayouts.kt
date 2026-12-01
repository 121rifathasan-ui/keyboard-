package com.example.ime.engine

import com.example.data.KeyboardMode

sealed interface KeyAction {
    data class Text(val value: String) : KeyAction
    data object Backspace : KeyAction
    data object Shift : KeyAction
    data object Enter : KeyAction
    data object Space : KeyAction
    data object ToggleSymbols : KeyAction
    data object ToggleMoreSymbols : KeyAction
    data object SwitchLanguage : KeyAction
}

data class KeySpec(
    val label: String,
    val output: String = label,
    val secondaryLabel: String? = null,
    val secondaryOutput: String? = secondaryLabel,
    val weight: Float = 1f,
    val isModifier: Boolean = false,
    val isAccent: Boolean = false,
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

    fun getRows(
        mode: KeyboardMode,
        shiftState: ShiftState,
        symbolPage: SymbolPage,
        showNumberRow: Boolean,
        isNumericField: Boolean = false,
    ): List<List<KeySpec>> {
        if (isNumericField && symbolPage == SymbolPage.NONE) {
            return numericPadRows
        }
        if (symbolPage == SymbolPage.PRIMARY) {
            return symbolPrimaryRows(mode)
        }
        if (symbolPage == SymbolPage.SECONDARY) {
            return symbolSecondaryRows(mode)
        }

        val numRow = if (showNumberRow) {
            if (mode == KeyboardMode.ENGLISH) englishNumberRow else banglaNumberRow
        } else {
            null
        }

        val letterRows = when (mode) {
            KeyboardMode.ENGLISH -> englishRows(shiftState != ShiftState.OFF)
            KeyboardMode.BANGLA_PHONETIC -> phoneticRows(shiftState != ShiftState.OFF)
            KeyboardMode.BANGLA_PROBHAT -> probhatRows(shiftState != ShiftState.OFF)
            KeyboardMode.BANGLA_JATIYA -> jatiyaRows(shiftState != ShiftState.OFF)
        }

        return if (numRow != null) listOf(numRow) + letterRows else letterRows
    }

    private fun englishRows(upper: Boolean): List<List<KeySpec>> {
        fun ch(lower: String, hint: String? = null): KeySpec {
            val text = if (upper) lower.uppercase() else lower
            return KeySpec(label = text, output = text, secondaryLabel = hint)
        }

        val r1 = listOf(
            ch("q", "1"), ch("w", "2"), ch("e", "3"), ch("r", "4"), ch("t", "5"),
            ch("y", "6"), ch("u", "7"), ch("i", "8"), ch("o", "9"), ch("p", "0"),
        )
        val r2 = listOf(
            ch("a", "@"), ch("s", "#"), ch("d", "$"), ch("f", "_"), ch("g", "&"),
            ch("h", "-"), ch("j", "+"), ch("k", "("), ch("l", ")"),
        )
        val r3 = listOf(
            KeySpec(label = "SHIFT", weight = 1.45f, isModifier = true, action = KeyAction.Shift),
            ch("z", "*"), ch("x", "\""), ch("c", "'"), ch("v", ":"),
            ch("b", ";"), ch("n", "!"), ch("m", "?"),
            KeySpec(label = "DEL", weight = 1.45f, isModifier = true, action = KeyAction.Backspace),
        )
        val r4 = bottomRow(
            symbolLabel = "?123",
            commaChar = ",",
            periodChar = ".",
            periodAlt = "?",
            spaceLabel = KeyboardMode.ENGLISH.spaceLabel,
        )
        return listOf(r1, r2, r3, r4)
    }

    private fun phoneticRows(upper: Boolean): List<List<KeySpec>> {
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
            spaceLabel = KeyboardMode.BANGLA_PHONETIC.spaceLabel,
        )
        return listOf(r1, r2, r3, r4)
    }

    /**
     * Ridmik-style Probhat mobile layout (QWERTY phonetic positioning with direct Bangla characters).
     * Long-pressing keys inserts their paired secondary/aspirated character; Shift flips the layer.
     */
    private fun probhatRows(shifted: Boolean): List<List<KeySpec>> {
        return if (!shifted) {
            val r1 = listOf(
                KeySpec("দ", secondaryLabel = "ধ"),
                KeySpec("ূ", secondaryLabel = "ঊ"),
                KeySpec("ী", secondaryLabel = "ঈ"),
                KeySpec("র", secondaryLabel = "ড়"),
                KeySpec("ট", secondaryLabel = "ঠ"),
                KeySpec("এ", secondaryLabel = "ঐ"),
                KeySpec("উ", secondaryLabel = "ু"),
                KeySpec("ই", secondaryLabel = "ি"),
                KeySpec("ও", secondaryLabel = "ঔ"),
                KeySpec("প", secondaryLabel = "ফ"),
            )
            val r2 = listOf(
                KeySpec("া", secondaryLabel = "আ"),
                KeySpec("স", secondaryLabel = "শ"),
                KeySpec("ড", secondaryLabel = "ঢ"),
                KeySpec("ত", secondaryLabel = "থ"),
                KeySpec("গ", secondaryLabel = "ঘ"),
                KeySpec("হ", secondaryLabel = "ঃ"),
                KeySpec("জ", secondaryLabel = "ঝ"),
                KeySpec("ক", secondaryLabel = "খ"),
                KeySpec("ল", secondaryLabel = "ং"),
                KeySpec("ে", secondaryLabel = "ৈ"),
            )
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
                KeySpec("্", secondaryLabel = "ৎ"),
                KeySpec("য", secondaryLabel = "য়"),
                KeySpec("ষ", secondaryLabel = "ৃ"),
                KeySpec("চ", secondaryLabel = "ছ"),
                KeySpec("ভ", secondaryLabel = "ঁ"),
                KeySpec("ব", secondaryLabel = "ো"),
                KeySpec("ন", secondaryLabel = "ণ"),
                KeySpec("ম", secondaryLabel = "ঙ"),
                KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
            )
            val r4 = bottomRow(
                symbolLabel = "?১২৩",
                commaChar = ",",
                periodChar = "।",
                periodAlt = ".",
                spaceLabel = KeyboardMode.BANGLA_PROBHAT.spaceLabel,
            )
            listOf(r1, r2, r3, r4)
        } else {
            val r1 = listOf(
                KeySpec("ধ", secondaryLabel = "দ"),
                KeySpec("ঋ", secondaryLabel = "ৃ"),
                KeySpec("ৈ", secondaryLabel = "ঐ"),
                KeySpec("ড়", secondaryLabel = "ঢ়"),
                KeySpec("ঠ", secondaryLabel = "ট"),
                KeySpec("ঞ", secondaryLabel = "ঙ"),
                KeySpec("ঊ", secondaryLabel = "ূ"),
                KeySpec("ঈ", secondaryLabel = "ী"),
                KeySpec("ঔ", secondaryLabel = "ৌ"),
                KeySpec("ফ", secondaryLabel = "প"),
            )
            val r2 = listOf(
                KeySpec("অ", secondaryLabel = "আ"),
                KeySpec("শ", secondaryLabel = "স"),
                KeySpec("ঢ", secondaryLabel = "ড"),
                KeySpec("থ", secondaryLabel = "ত"),
                KeySpec("ঘ", secondaryLabel = "গ"),
                KeySpec("ঃ", secondaryLabel = "হ"),
                KeySpec("ঝ", secondaryLabel = "জ"),
                KeySpec("খ", secondaryLabel = "ক"),
                KeySpec("ং", secondaryLabel = "ল"),
                KeySpec("ো", secondaryLabel = "ৌ"),
            )
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
                KeySpec("ৎ", secondaryLabel = "্"),
                KeySpec("য়", secondaryLabel = "য"),
                KeySpec("ৃ", secondaryLabel = "ঋ"),
                KeySpec("ছ", secondaryLabel = "চ"),
                KeySpec("ঁ", secondaryLabel = "ং"),
                KeySpec("আ", secondaryLabel = "া"),
                KeySpec("ণ", secondaryLabel = "ন"),
                KeySpec("ঙ", secondaryLabel = "ম"),
                KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
            )
            val r4 = bottomRow(
                symbolLabel = "?১২৩",
                commaChar = ",",
                periodChar = "।",
                periodAlt = ".",
                spaceLabel = KeyboardMode.BANGLA_PROBHAT.spaceLabel,
            )
            listOf(r1, r2, r3, r4)
        }
    }

    /**
     * Bangladesh National (Jatiya / Unijoy-inspired) mobile keyboard layout.
     */
    private fun jatiyaRows(shifted: Boolean): List<List<KeySpec>> {
        return if (!shifted) {
            val r1 = listOf(
                KeySpec("ঙ", secondaryLabel = "ং"),
                KeySpec("য", secondaryLabel = "য়"),
                KeySpec("ড", secondaryLabel = "ঢ"),
                KeySpec("প", secondaryLabel = "ফ"),
                KeySpec("ট", secondaryLabel = "ঠ"),
                KeySpec("চ", secondaryLabel = "ছ"),
                KeySpec("জ", secondaryLabel = "ঝ"),
                KeySpec("হ", secondaryLabel = "ঃ"),
                KeySpec("গ", secondaryLabel = "ঘ"),
                KeySpec("ড়", secondaryLabel = "ঢ়"),
            )
            val r2 = listOf(
                KeySpec("ৃ", secondaryLabel = "ঋ"),
                KeySpec("ু", secondaryLabel = "ূ"),
                KeySpec("ি", secondaryLabel = "ী"),
                KeySpec("া", secondaryLabel = "অ"),
                KeySpec("্", secondaryLabel = "ৎ"),
                KeySpec("ব", secondaryLabel = "ভ"),
                KeySpec("ক", secondaryLabel = "খ"),
                KeySpec("ত", secondaryLabel = "থ"),
                KeySpec("দ", secondaryLabel = "ধ"),
                KeySpec("ে", secondaryLabel = "ৈ"),
            )
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
                KeySpec("ো", secondaryLabel = "ৌ"),
                KeySpec("ং", secondaryLabel = "ঁ"),
                KeySpec("স", secondaryLabel = "ষ"),
                KeySpec("শ", secondaryLabel = "স"),
                KeySpec("ন", secondaryLabel = "ণ"),
                KeySpec("র", secondaryLabel = "ড়"),
                KeySpec("ল", secondaryLabel = "য়"),
                KeySpec("ম", secondaryLabel = "ঙ"),
                KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
            )
            val r4 = bottomRow(
                symbolLabel = "?১২৩",
                commaChar = ",",
                periodChar = "।",
                periodAlt = ".",
                spaceLabel = KeyboardMode.BANGLA_JATIYA.spaceLabel,
            )
            listOf(r1, r2, r3, r4)
        } else {
            val r1 = listOf(
                KeySpec("ং", secondaryLabel = "ঙ"),
                KeySpec("য়", secondaryLabel = "য"),
                KeySpec("ঢ", secondaryLabel = "ড"),
                KeySpec("ফ", secondaryLabel = "প"),
                KeySpec("ঠ", secondaryLabel = "ট"),
                KeySpec("ছ", secondaryLabel = "চ"),
                KeySpec("ঝ", secondaryLabel = "জ"),
                KeySpec("ঃ", secondaryLabel = "হ"),
                KeySpec("ঘ", secondaryLabel = "গ"),
                KeySpec("ঢ়", secondaryLabel = "ড়"),
            )
            val r2 = listOf(
                KeySpec("ঋ", secondaryLabel = "ৃ"),
                KeySpec("ূ", secondaryLabel = "ু"),
                KeySpec("ী", secondaryLabel = "ি"),
                KeySpec("অ", secondaryLabel = "আ"),
                KeySpec("আ", secondaryLabel = "া"),
                KeySpec("ভ", secondaryLabel = "ব"),
                KeySpec("খ", secondaryLabel = "ক"),
                KeySpec("থ", secondaryLabel = "ত"),
                KeySpec("ধ", secondaryLabel = "দ"),
                KeySpec("ৈ", secondaryLabel = "ে"),
            )
            val r3 = listOf(
                KeySpec(label = "SHIFT", weight = 1.35f, isModifier = true, action = KeyAction.Shift),
                KeySpec("ৌ", secondaryLabel = "ো"),
                KeySpec("ঁ", secondaryLabel = "ং"),
                KeySpec("ষ", secondaryLabel = "স"),
                KeySpec("ই", secondaryLabel = "ঈ"),
                KeySpec("ণ", secondaryLabel = "ন"),
                KeySpec("উ", secondaryLabel = "ঊ"),
                KeySpec("এ", secondaryLabel = "ঐ"),
                KeySpec("ও", secondaryLabel = "ঔ"),
                KeySpec(label = "DEL", weight = 1.35f, isModifier = true, action = KeyAction.Backspace),
            )
            val r4 = bottomRow(
                symbolLabel = "?১২৩",
                commaChar = ",",
                periodChar = "।",
                periodAlt = ".",
                spaceLabel = KeyboardMode.BANGLA_JATIYA.spaceLabel,
            )
            listOf(r1, r2, r3, r4)
        }
    }

    private fun symbolPrimaryRows(mode: KeyboardMode): List<List<KeySpec>> {
        val isBangla = mode != KeyboardMode.ENGLISH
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
            periodChar = if (isBangla) "।" else ".",
            periodAlt = if (isBangla) "." else "?",
            spaceLabel = mode.spaceLabel,
        )
        return listOf(r1, r2, r3, r4)
    }

    private fun symbolSecondaryRows(mode: KeyboardMode): List<List<KeySpec>> {
        val isBangla = mode != KeyboardMode.ENGLISH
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
            spaceLabel = mode.spaceLabel,
        )
        return listOf(r1, r2, r3, r4)
    }

    private fun bottomRow(
        symbolLabel: String,
        commaChar: String,
        periodChar: String,
        periodAlt: String,
        spaceLabel: String,
    ): List<KeySpec> = listOf(
        KeySpec(label = symbolLabel, weight = 1.4f, isModifier = true, action = KeyAction.ToggleSymbols),
        KeySpec(label = "GLOBE", weight = 1.05f, isModifier = true, action = KeyAction.SwitchLanguage),
        KeySpec(label = commaChar, output = commaChar, weight = 0.85f, isModifier = true),
        KeySpec(label = spaceLabel, weight = 3.9f, action = KeyAction.Space),
        KeySpec(label = periodChar, output = periodChar, secondaryLabel = periodAlt, weight = 0.85f, isModifier = true),
        KeySpec(label = "ENTER", weight = 1.55f, isModifier = true, isAccent = true, action = KeyAction.Enter),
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
