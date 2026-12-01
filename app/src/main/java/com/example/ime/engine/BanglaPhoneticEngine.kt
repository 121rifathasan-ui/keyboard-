package com.example.ime.engine

/**
 * Avro-inspired greedy longest-match Bangla phonetic transliteration engine.
 * Converts Romanized text (e.g., "ami", "bangla", "prothom") into Unicode Bangla.
 */
object BanglaPhoneticEngine {

    private enum class TokenState {
        NONE,
        CONSONANT,
        VOWEL,
        DIACRITIC,
    }

    private data class PhoneticRule(
        val pattern: String,
        val standalone: String,
        val postConsonant: String,
        val stateAfter: TokenState,
        val isJoinerPhala: Boolean = false,
    )

    // Ordered by descending pattern length so multi-char sequences match before single chars.
    private val rules: List<PhoneticRule> = listOf(
        // 3-char patterns
        PhoneticRule("chh", "ছ", "ছ", TokenState.CONSONANT),
        PhoneticRule("kSh", "ক্ষ", "ক্ষ", TokenState.CONSONANT),
        PhoneticRule("rri", "ঋ", "ৃ", TokenState.VOWEL),

        // 2-char consonants & conjuncts
        PhoneticRule("kh", "খ", "খ", TokenState.CONSONANT),
        PhoneticRule("gh", "ঘ", "ঘ", TokenState.CONSONANT),
        PhoneticRule("Ng", "ঙ", "ঙ", TokenState.CONSONANT),
        PhoneticRule("ng", "ং", "ং", TokenState.DIACRITIC),
        PhoneticRule("ch", "চ", "চ", TokenState.CONSONANT),
        PhoneticRule("jh", "ঝ", "ঝ", TokenState.CONSONANT),
        PhoneticRule("NG", "ঞ", "ঞ", TokenState.CONSONANT),
        PhoneticRule("Th", "ঠ", "ঠ", TokenState.CONSONANT),
        PhoneticRule("Dh", "ঢ", "ঢ", TokenState.CONSONANT),
        PhoneticRule("th", "থ", "থ", TokenState.CONSONANT),
        PhoneticRule("dh", "ধ", "ধ", TokenState.CONSONANT),
        PhoneticRule("ph", "ফ", "ফ", TokenState.CONSONANT),
        PhoneticRule("bh", "ভ", "ভ", TokenState.CONSONANT),
        PhoneticRule("sh", "শ", "শ", TokenState.CONSONANT),
        PhoneticRule("Sh", "ষ", "ষ", TokenState.CONSONANT),
        PhoneticRule("Rh", "ঢ়", "ঢ়", TokenState.CONSONANT),
        PhoneticRule("t_", "ৎ", "ৎ", TokenState.DIACRITIC),

        // 2-char vowels
        PhoneticRule("aa", "আ", "া", TokenState.VOWEL),
        PhoneticRule("ee", "ঈ", "ী", TokenState.VOWEL),
        PhoneticRule("uu", "ঊ", "ূ", TokenState.VOWEL),
        PhoneticRule("oo", "ঊ", "ূ", TokenState.VOWEL),
        PhoneticRule("OI", "ঐ", "ৈ", TokenState.VOWEL),
        PhoneticRule("oi", "ঐ", "ৈ", TokenState.VOWEL),
        PhoneticRule("OU", "ঔ", "ৌ", TokenState.VOWEL),
        PhoneticRule("ou", "ঔ", "ৌ", TokenState.VOWEL),

        // 1-char vowels
        PhoneticRule("a", "আ", "া", TokenState.VOWEL),
        PhoneticRule("A", "আ", "া", TokenState.VOWEL),
        PhoneticRule("i", "ই", "ি", TokenState.VOWEL),
        PhoneticRule("I", "ঈ", "ী", TokenState.VOWEL),
        PhoneticRule("u", "উ", "ু", TokenState.VOWEL),
        PhoneticRule("U", "ঊ", "ূ", TokenState.VOWEL),
        PhoneticRule("e", "এ", "ে", TokenState.VOWEL),
        PhoneticRule("E", "এ", "ে", TokenState.VOWEL),
        PhoneticRule("O", "ও", "ো", TokenState.VOWEL),
        PhoneticRule("o", "অ", "", TokenState.VOWEL),

        // 1-char consonants & phalas
        PhoneticRule("k", "ক", "ক", TokenState.CONSONANT),
        PhoneticRule("K", "ক", "ক", TokenState.CONSONANT),
        PhoneticRule("g", "গ", "গ", TokenState.CONSONANT),
        PhoneticRule("G", "গ", "গ", TokenState.CONSONANT),
        PhoneticRule("c", "চ", "চ", TokenState.CONSONANT),
        PhoneticRule("C", "ছ", "ছ", TokenState.CONSONANT),
        PhoneticRule("j", "জ", "জ", TokenState.CONSONANT),
        PhoneticRule("J", "জ", "জ", TokenState.CONSONANT),
        PhoneticRule("T", "ট", "ট", TokenState.CONSONANT),
        PhoneticRule("D", "ড", "ড", TokenState.CONSONANT),
        PhoneticRule("N", "ণ", "ণ", TokenState.CONSONANT),
        PhoneticRule("t", "ত", "ত", TokenState.CONSONANT),
        PhoneticRule("d", "দ", "দ", TokenState.CONSONANT),
        PhoneticRule("n", "ন", "ন", TokenState.CONSONANT),
        PhoneticRule("p", "প", "প", TokenState.CONSONANT),
        PhoneticRule("P", "প", "প", TokenState.CONSONANT),
        PhoneticRule("f", "ফ", "ফ", TokenState.CONSONANT),
        PhoneticRule("F", "ফ", "ফ", TokenState.CONSONANT),
        PhoneticRule("b", "ব", "ব", TokenState.CONSONANT),
        PhoneticRule("B", "ব", "ব", TokenState.CONSONANT),
        PhoneticRule("v", "ভ", "ভ", TokenState.CONSONANT),
        PhoneticRule("V", "ভ", "ভ", TokenState.CONSONANT),
        PhoneticRule("m", "ম", "ম", TokenState.CONSONANT),
        PhoneticRule("M", "ম", "ম", TokenState.CONSONANT),
        PhoneticRule("z", "য", "য", TokenState.CONSONANT),
        PhoneticRule("Z", "য", "য", TokenState.CONSONANT),
        PhoneticRule("r", "র", "র", TokenState.CONSONANT),
        PhoneticRule("l", "ল", "ল", TokenState.CONSONANT),
        PhoneticRule("L", "ল", "ল", TokenState.CONSONANT),
        PhoneticRule("S", "শ", "শ", TokenState.CONSONANT),
        PhoneticRule("s", "স", "স", TokenState.CONSONANT),
        PhoneticRule("h", "হ", "হ", TokenState.CONSONANT),
        PhoneticRule("H", "হ", "হ", TokenState.CONSONANT),
        PhoneticRule("R", "ড়", "ড়", TokenState.CONSONANT),
        PhoneticRule("y", "য়", "য়", TokenState.CONSONANT),
        PhoneticRule("Y", "য়", "্য", TokenState.CONSONANT, isJoinerPhala = true),
        PhoneticRule("w", "ওয়", "্ব", TokenState.CONSONANT, isJoinerPhala = true),
        PhoneticRule("W", "ওয়", "্ব", TokenState.CONSONANT, isJoinerPhala = true),
        PhoneticRule("x", "ক্ষ", "ক্ষ", TokenState.CONSONANT),
        PhoneticRule("q", "ক", "ক", TokenState.CONSONANT),
        PhoneticRule("Q", "ক", "ক", TokenState.CONSONANT),

        // Diacritics
        PhoneticRule("^", "ঁ", "ঁ", TokenState.DIACRITIC),
        PhoneticRule(":", "ঃ", "ঃ", TokenState.DIACRITIC),
    ).sortedByDescending { it.pattern.length }

    private val banglaDigits = mapOf(
        '0' to '০',
        '1' to '১',
        '2' to '২',
        '3' to '৩',
        '4' to '৪',
        '5' to '৫',
        '6' to '৬',
        '7' to '৭',
        '8' to '৮',
        '9' to '৯',
    )

    fun transliterate(input: String): String {
        if (input.isEmpty()) return ""
        val out = StringBuilder(input.length * 2)
        var index = 0
        var lastState = TokenState.NONE

        while (index < input.length) {
            val ch = input[index]

            // Backtick breaks implicit consonant conjuncts cleanly
            if (ch == '`') {
                lastState = TokenState.NONE
                index++
                continue
            }

            // Bangla digit conversion
            val digit = banglaDigits[ch]
            if (digit != null) {
                out.append(digit)
                lastState = TokenState.NONE
                index++
                continue
            }

            // Explicit Dari for period
            if (ch == '.') {
                out.append('।')
                lastState = TokenState.NONE
                index++
                continue
            }

            val matched = rules.firstOrNull { rule ->
                input.startsWith(rule.pattern, startIndex = index)
            }

            if (matched != null) {
                when (matched.stateAfter) {
                    TokenState.VOWEL -> {
                        if (lastState == TokenState.CONSONANT) {
                            out.append(matched.postConsonant)
                        } else {
                            out.append(matched.standalone)
                        }
                        lastState = TokenState.VOWEL
                    }
                    TokenState.CONSONANT -> {
                        if (lastState == TokenState.CONSONANT) {
                            if (matched.isJoinerPhala) {
                                out.append(matched.postConsonant)
                            } else {
                                out.append('্').append(matched.standalone)
                            }
                        } else {
                            out.append(matched.standalone)
                        }
                        lastState = TokenState.CONSONANT
                    }
                    TokenState.DIACRITIC -> {
                        out.append(matched.postConsonant)
                        lastState = TokenState.DIACRITIC
                    }
                    TokenState.NONE -> {
                        out.append(matched.standalone)
                        lastState = TokenState.NONE
                    }
                }
                index += matched.pattern.length
            } else {
                out.append(ch)
                lastState = TokenState.NONE
                index++
            }
        }
        return out.toString()
    }
}
