package com.example

import com.example.data.KeyboardMode
import com.example.ime.engine.BanglaPhoneticEngine
import com.example.ime.engine.KeyboardLayouts
import com.example.ime.engine.ShiftState
import com.example.ime.engine.SuggestionEngine
import com.example.ime.engine.SymbolPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BanglaPhoneticEngineTest {

    @Test
    fun transliteratesCommonBanglaWordsAccurately() {
        assertEquals("আমি", BanglaPhoneticEngine.transliterate("ami"))
        assertEquals("আমার", BanglaPhoneticEngine.transliterate("amar"))
        assertEquals("তুমি", BanglaPhoneticEngine.transliterate("tumi"))
        assertEquals("বাংলা", BanglaPhoneticEngine.transliterate("bangla"))
        assertEquals("বাংলাদেশ", BanglaPhoneticEngine.transliterate("bangladesh"))
        assertEquals("কেমন", BanglaPhoneticEngine.transliterate("kemon"))
        assertEquals("কথা", BanglaPhoneticEngine.transliterate("kotha"))
        assertEquals("দেশ", BanglaPhoneticEngine.transliterate("desh"))
    }

    @Test
    fun handlesConjunctsKarsAndBacktickBreak() {
        assertEquals("প্রথম", BanglaPhoneticEngine.transliterate("prothom"))
        assertEquals("সুন্দর", BanglaPhoneticEngine.transliterate("sundor"))
        assertEquals("স্বাধীন", BanglaPhoneticEngine.transliterate("swadheen"))
        assertEquals("স্বাধীন", SuggestionEngine.getPhoneticPrimaryAndSuggestions("swadhin").first)
        assertEquals("কর", BanglaPhoneticEngine.transliterate("k`r"))
    }

    @Test
    fun convertsDigitsAndDari() {
        assertEquals("২০২৬।", BanglaPhoneticEngine.transliterate("2026."))
    }

    @Test
    fun suggestionEngineReturnsNaturalOverrideAndEnglishPassthrough() {
        val (primary, suggestions) = SuggestionEngine.getPhoneticPrimaryAndSuggestions("dhonnobad")
        assertEquals("ধন্যবাদ", primary)
        assertTrue(suggestions.contains("ধন্যবাদ"))

        val (_, mixedSuggestions) = SuggestionEngine.getPhoneticPrimaryAndSuggestions("hello")
        assertTrue(mixedSuggestions.contains("hello"))

        val eng = SuggestionEngine.getSuggestions("key", KeyboardMode.ENGLISH)
        assertTrue(eng.contains("keyboard"))
    }

    @Test
    fun layoutsExposeAllRowsIncludingProbhatJatiyaAndNumericPad() {
        KeyboardMode.entries.forEach { mode ->
            val rows = KeyboardLayouts.getRows(
                mode = mode,
                shiftState = ShiftState.OFF,
                symbolPage = SymbolPage.NONE,
                showNumberRow = true,
            )
            assertEquals(5, rows.size)
            assertTrue(rows.all { it.isNotEmpty() })
        }

        val numericRows = KeyboardLayouts.getRows(
            mode = KeyboardMode.ENGLISH,
            shiftState = ShiftState.OFF,
            symbolPage = SymbolPage.NONE,
            showNumberRow = true,
            isNumericField = true,
        )
        assertEquals(4, numericRows.size)
    }
}
