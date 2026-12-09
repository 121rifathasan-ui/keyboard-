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
    fun initialPreferencesStartWithEnglishAndNeonGlowBlackTheme() {
        val prefs = KeyboardPreferences()
        assertEquals(listOf("en_US"), prefs.enabledLanguageIds)
        assertEquals("en_US", prefs.activeLanguageId)
        assertEquals(KeyboardThemeId.NEON_GLOW_DARK, prefs.themeId)
        assertFalse(prefs.hapticFeedback)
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

    @Test
    fun emojiCatalogProvidesFullCategorizedUnicodeSetAndSearch() {
        val sections = com.example.ime.engine.EmojiCatalog.allSectionsWithoutRecent
        assertEquals(8, sections.size)
        assertTrue(sections.all { it.emojis.isNotEmpty() })
        assertTrue(com.example.ime.engine.EmojiCatalog.totalEmojiCount >= 1000)

        val flags = com.example.ime.engine.EmojiCatalog.flags
        assertTrue(flags.size >= 250)
        assertTrue(flags.contains("🇧🇩"))
        assertTrue(flags.contains("🇵🇸"))
        assertTrue(flags.contains("🇺🇸"))

        assertTrue(com.example.ime.engine.EmojiCatalog.kaomojiList.isNotEmpty())
        assertTrue(com.example.ime.engine.EmojiCatalog.search("love").isNotEmpty())
        assertTrue(com.example.ime.engine.EmojiCatalog.search("বাংলাদেশ").contains("🇧🇩"))

        val asciiLetterRegex = Regex("[a-zA-Z]")
        sections.forEach { section ->
            section.emojis.forEach { emoji ->
                assertFalse("Unexpected ASCII token in emoji section ${section.id}: $emoji", asciiLetterRegex.containsMatchIn(emoji))
            }
        }
    }

    @Test
    fun clipboardHistoryAccumulatesExpiresAfter30MinAndPreservesPinned() {
        val t0 = 1_700_000_000_000L
        var entries = emptyList<com.example.data.ClipboardEntry>()

        // Copy multiple items consecutively -> all accumulate
        entries = com.example.data.ClipboardHistoryHelper.addCopiedText(entries, "কুয়াকাটা", t0)
        entries = com.example.data.ClipboardHistoryHelper.addCopiedText(entries, "Cloud name: glj9vuvm", t0 + 1_000L)
        entries = com.example.data.ClipboardHistoryHelper.addCopiedText(entries, "একসাথে\nদ্বিতীয় লাইন | ; \\ 😅", t0 + 2_000L)

        assertEquals(3, entries.size)
        assertFalse(entries.any { it.isPinned })

        // Pin "কুয়াকাটা"
        val kuakataId = entries.first { it.text == "কুয়াকাটা" }.id
        entries = com.example.data.ClipboardHistoryHelper.togglePin(entries, kuakataId, t0 + 3_000L)
        assertTrue(entries.first { it.id == kuakataId }.isPinned)

        // At 29 minutes: recent unpinned items are still present
        val at29Min = t0 + (29L * 60L * 1000L)
        val stillActive = com.example.data.ClipboardHistoryHelper.pruneExpired(entries, at29Min)
        assertEquals(3, stillActive.size)

        // After 30 minutes + 5 seconds: unpinned items auto-delete, pinned "কুয়াকাটা" stays
        val after30Min = t0 + com.example.data.CLIPBOARD_RECENT_EXPIRY_MILLIS + 5_000L
        val pruned = com.example.data.ClipboardHistoryHelper.pruneExpired(entries, after30Min)
        assertEquals(1, pruned.size)
        assertEquals("কুয়াকাটা", pruned.single().text)
        assertTrue(pruned.single().isPinned)

        // Codec round-trip preserves special characters & newlines
        val encoded = com.example.data.ClipboardHistoryCodec.encode(entries)
        val decoded = com.example.data.ClipboardHistoryCodec.decode(encoded)
        assertEquals(entries, decoded)

        // Pinned item is only deleted when user removes it explicitly
        val afterDelete = com.example.data.ClipboardHistoryHelper.removeEntry(pruned, kuakataId)
        assertTrue(afterDelete.isEmpty())
    }

    @Test
    fun unityAdConfigMatchesRequestedIdentifiers() {
        assertEquals("800497705", com.example.ads.UnityAdConfig.GAME_ID)
        assertEquals("BP_Banner_Android", com.example.ads.UnityAdConfig.BANNER_AD_UNIT)
        assertEquals("BP_Interstitial_Android", com.example.ads.UnityAdConfig.INTERSTITIAL_AD_UNIT)
        assertEquals("BP_Rewarded_Android", com.example.ads.UnityAdConfig.REWARDED_AD_UNIT)
    }

    @Test
    fun privacyPolicyConstantsMatchDeveloperAndPlayStoreDetails() {
        assertEquals(11, com.example.ui.screens.PrivacyPolicyConstants.sections.size)
        assertEquals("Keyora Keyboard", com.example.ui.screens.PrivacyPolicyConstants.APP_TITLE)
        assertEquals("Last Updated: December 4, 2026", com.example.ui.screens.PrivacyPolicyConstants.LAST_UPDATED)
        assertEquals("H M Eyasin Howlader", com.example.ui.screens.PrivacyPolicyConstants.DEVELOPER_NAME)
        assertEquals("mdeyasinhowlader2255@gmail.com", com.example.ui.screens.PrivacyPolicyConstants.DEVELOPER_EMAIL)
        assertEquals(
            "https://lipikeyboard.blogspot.com/p/privacy-policy_01730534744.html",
            com.example.ui.screens.PrivacyPolicyConstants.PRIVACY_POLICY_URL,
        )
        assertEquals(
            "https://unity.com/legal/privacy-policy",
            com.example.ui.screens.PrivacyPolicyConstants.UNITY_PRIVACY_POLICY_URL,
        )
        assertTrue(
            com.example.ui.screens.PrivacyPolicyConstants.sections.any { section ->
                section.title == "5. Third-Party Services & SDKs" &&
                    section.paragraphs.any { it.contains("Unity Ads") }
            }
        )
    }

    @Test
    fun enterKeyRespectsNoEnterActionFlagForMultilineNewline() {
        val sendWithNoEnterAction = android.view.inputmethod.EditorInfo.IME_ACTION_SEND or
            android.view.inputmethod.EditorInfo.IME_FLAG_NO_ENTER_ACTION
        assertEquals(
            android.view.inputmethod.EditorInfo.IME_ACTION_NONE,
            com.example.ime.LipiInputMethodService.resolveEffectiveImeAction(sendWithNoEnterAction),
        )
        assertEquals(
            android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH,
            com.example.ime.LipiInputMethodService.resolveEffectiveImeAction(
                android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
            ),
        )
    }

    @Test
    fun ridmikThreeSlotSuggestionsAndNextWordPrediction() {
        val probhatMatches = SuggestionEngine.getSuggestions("আসস", KeyboardScriptLayout.BANGLA_PROBHAT)
        assertEquals(3, probhatMatches.size)
        assertTrue(probhatMatches.contains("আসসালামু"))
        assertTrue(probhatMatches.contains("আসিস"))
        assertTrue(probhatMatches.contains("আসুস"))

        val nextWords = SuggestionEngine.getNextWordSuggestions("আসসালামু", KeyboardScriptLayout.BANGLA_PROBHAT)
        assertEquals(listOf("আলাইকুম"), nextWords)

        val rose = KeyboardThemeId.ROSE_QUARTZ.palette
        assertTrue(rose.keyBackground != rose.keyText)
    }
}

