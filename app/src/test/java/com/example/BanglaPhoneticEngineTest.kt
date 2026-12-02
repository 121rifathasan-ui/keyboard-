package com.example

import com.example.data.KeyboardPreferences
import com.example.data.KeyboardScriptLayout
import com.example.data.KeyboardThemeId
import com.example.data.WorldLanguages
import com.example.ime.engine.BanglaPhoneticEngine
import com.example.ime.engine.KeyboardLayouts
import com.example.ime.engine.ShiftState
import com.example.ime.engine.SuggestionEngine
import com.example.ime.engine.SymbolPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BanglaPhoneticEngineTest {

    @Test
    fun initialPreferencesStartWithEnglishOnly() {
        val prefs = KeyboardPreferences()
        assertEquals(listOf("en_US"), prefs.enabledLanguageIds)
        assertEquals("en_US", prefs.activeLanguageId)
    }

    @Test
    fun neonGlowBlackThemeEnablesAnimatedTapGlow() {
        assertTrue(KeyboardThemeId.NEON_GLOW_DARK.palette.hasTapGlowAnimation)
        assertTrue(KeyboardThemeId.NEON_GLOW_DARK.palette.glowPalette.size >= 5)
        assertFalse(KeyboardThemeId.RIDMIK_AQUA.palette.hasTapGlowAnimation)
    }

    @Test
    fun worldLanguagesCatalogExposesAllWorldLanguages() {
        assertTrue(WorldLanguages.allLanguages.size >= 30)
        assertEquals("English", WorldLanguages.findById("en_US").nativeName)
        assertEquals(KeyboardScriptLayout.BANGLA_PROBHAT, WorldLanguages.findById("bn_probhat").scriptLayout)
    }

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

        val eng = SuggestionEngine.getSuggestions("key", KeyboardScriptLayout.LATIN_QWERTY)
        assertTrue(eng.contains("keyboard"))

        assertTrue(SuggestionEngine.getSuggestions("", KeyboardScriptLayout.LATIN_QWERTY).isEmpty())
    }

    @Test
    fun layoutsExposeAllRowsAcrossCuratedWorldLanguagesAndNumericPad() {
        WorldLanguages.curatedLanguages.forEach { lang ->
            val rowsWithNumbers = KeyboardLayouts.getRowsForLanguage(
                language = lang,
                shiftState = ShiftState.OFF,
                symbolPage = SymbolPage.NONE,
                showNumberRow = true,
            )
            assertEquals(5, rowsWithNumbers.size)
            assertTrue(rowsWithNumbers.all { it.isNotEmpty() })

            val compactRows = KeyboardLayouts.getRowsForLanguage(
                language = lang,
                shiftState = ShiftState.OFF,
                symbolPage = SymbolPage.NONE,
                showNumberRow = false,
            )
            assertEquals(4, compactRows.size)
            assertEquals(7, compactRows.last().size)
        }

        val english = WorldLanguages.findById("en_US")
        val numericRows = KeyboardLayouts.getRowsForLanguage(
            language = english,
            shiftState = ShiftState.OFF,
            symbolPage = SymbolPage.NONE,
            showNumberRow = true,
            isNumericField = true,
        )
        assertEquals(4, numericRows.size)
    }
}
