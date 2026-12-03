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
    fun allGalleryThemesExposeValidPalettesAndTitles() {
        assertTrue(KeyboardThemeId.entries.size >= 24)
        val titles = KeyboardThemeId.entries.map { it.title }
        assertTrue(titles.containsAll(listOf(
            "Dark Night", "Greenery", "Aqua Sky", "Light Ocean", "Pastel Leaves",
            "Rose Quartz", "Minty Fresh", "Deep Teal", "Purple Haze", "Lavender Dream",
            "Blue Lagoon", "Orchid Bloom", "Midnight Plum", "Oceanic Elegance",
            "Elegant Midnight Aqua", "Twilight Blossom", "Mystic Magenta", "Black Pearl", "Admiral Black",
        )))
        assertTrue(KeyboardThemeId.entries.all { it.title.isNotBlank() && it.subtitle.isNotBlank() })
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
            val expectedWithNumbers = if (lang.scriptLayout == KeyboardScriptLayout.BANGLA_BORNOMALA) 6 else 5
            val expectedCompact = if (lang.scriptLayout == KeyboardScriptLayout.BANGLA_BORNOMALA) 6 else 4

            val rowsWithNumbers = KeyboardLayouts.getRowsForLanguage(
                language = lang,
                shiftState = ShiftState.OFF,
                symbolPage = SymbolPage.NONE,
                showNumberRow = true,
            )
            assertEquals(expectedWithNumbers, rowsWithNumbers.size)
            assertTrue(rowsWithNumbers.all { it.isNotEmpty() })

            val compactRows = KeyboardLayouts.getRowsForLanguage(
                language = lang,
                shiftState = ShiftState.OFF,
                symbolPage = SymbolPage.NONE,
                showNumberRow = false,
            )
            assertEquals(expectedCompact, compactRows.size)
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

    @Test
    fun ridmikProbhatLayoutMatchesExactKeyOrder() {
        val probhat = WorldLanguages.findById("bn_probhat")
        val rows = KeyboardLayouts.getRowsForLanguage(
            language = probhat,
            shiftState = ShiftState.OFF,
            symbolPage = SymbolPage.NONE,
            showNumberRow = false,
        )
        assertEquals(
            listOf("দ", "ূ", "ী", "র", "ট", "এ", "ু", "ি", "ও", "প", "ে", "ো"),
            rows[0].map { it.label },
        )
        assertEquals(
            listOf("ধ", "ঊ", "ঈ", "ড়", "ঠ", "ঐ", "উ", "ই", "ঔ", "ফ", "ৈ", "ৌ"),
            rows[0].map { it.secondaryLabel },
        )
        assertEquals(
            listOf("া", "স", "ড", "ত", "গ", "হ", "জ", "ক", "ল"),
            rows[1].map { it.label },
        )
        assertEquals(
            listOf("অ", "ষ", "ঢ", "থ", "ঘ", "ঃ", "ঝ", "খ", "ং"),
            rows[1].map { it.secondaryLabel },
        )
    }

    @Test
    fun bornomalaLayoutTransformsTopRowAndRiKeyForPrecedingConsonant() {
        val bornomala = WorldLanguages.findById("bn_bornomala")

        val standaloneRows = KeyboardLayouts.getRowsForLanguage(
            language = bornomala,
            shiftState = ShiftState.OFF,
            symbolPage = SymbolPage.NONE,
            showNumberRow = true,
            precedingConsonant = null,
        )
        assertEquals(6, standaloneRows.size)
        assertEquals(
            listOf("অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ"),
            standaloneRows[0].map { it.label },
        )
        assertEquals("ঋ", standaloneRows[4][7].label)

        val consonantRows = KeyboardLayouts.getRowsForLanguage(
            language = bornomala,
            shiftState = ShiftState.OFF,
            symbolPage = SymbolPage.NONE,
            showNumberRow = false,
            precedingConsonant = "দ",
        )
        assertEquals(6, consonantRows.size)
        assertEquals(
            listOf("দ", "দা", "দি", "দী", "দু", "দূ", "দে", "দৈ", "দো", "দৌ"),
            consonantRows[0].map { it.label },
        )
        assertEquals(
            listOf("দ", "া", "ি", "ী", "ু", "ূ", "ে", "ৈ", "ো", "ৌ"),
            consonantRows[0].map { it.output },
        )
        assertTrue(consonantRows[0].all { it.isDynamicHighlighted })
        assertEquals("দৃ", consonantRows[4][7].label)
        assertEquals("ৃ", consonantRows[4][7].output)

        val suggestions = SuggestionEngine.getSuggestions("একদ", KeyboardScriptLayout.BANGLA_BORNOMALA)
        assertTrue(suggestions.contains("একদম"))
        assertTrue(suggestions.contains("একদিন"))
    }
}

