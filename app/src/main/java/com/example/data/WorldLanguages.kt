package com.example.data

import java.util.Locale

enum class KeyboardScriptLayout {
    LATIN_QWERTY,
    LATIN_ACCENTED,
    BANGLA_PHONETIC,
    BANGLA_PROBHAT,
    BANGLA_JATIYA,
    BANGLA_BORNOMALA,
    ARABIC,
    PERSIAN,
    URDU,
    DEVANAGARI,
    CYRILLIC,
    GREEK,
    HEBREW,
    KOREAN,
    THAI,
    TAMIL,
}

data class WorldLanguage(
    val id: String,
    val nativeName: String,
    val englishName: String,
    val speechLocale: String,
    val scriptLayout: KeyboardScriptLayout,
    val spaceLabel: String = nativeName,
    val periodChar: String = ".",
    val isPopular: Boolean = false,
)

object WorldLanguages {

    val curatedLanguages: List<WorldLanguage> = listOf(
        WorldLanguage(
            id = "en_US",
            nativeName = "English",
            englishName = "English (US)",
            speechLocale = "en-US",
            scriptLayout = KeyboardScriptLayout.LATIN_QWERTY,
            spaceLabel = "English",
            isPopular = true,
        ),
        WorldLanguage(
            id = "bn_probhat",
            nativeName = "বাংলা (প্রভাত)",
            englishName = "Bangla (Probhat)",
            speechLocale = "bn-BD",
            scriptLayout = KeyboardScriptLayout.BANGLA_PROBHAT,
            spaceLabel = "প্রভাত",
            periodChar = "।",
            isPopular = true,
        ),
        WorldLanguage(
            id = "bn_phonetic",
            nativeName = "বাংলা (অভ্র ফনেটিক)",
            englishName = "Bangla (Avro Phonetic)",
            speechLocale = "bn-BD",
            scriptLayout = KeyboardScriptLayout.BANGLA_PHONETIC,
            spaceLabel = "অভ্র ফনেটিক",
            periodChar = "।",
            isPopular = true,
        ),
        WorldLanguage(
            id = "bn_jatiya",
            nativeName = "বাংলা (জাতীয়)",
            englishName = "Bangla (National)",
            speechLocale = "bn-BD",
            scriptLayout = KeyboardScriptLayout.BANGLA_JATIYA,
            spaceLabel = "জাতীয়",
            periodChar = "।",
            isPopular = true,
        ),
        WorldLanguage(
            id = "bn_bornomala",
            nativeName = "বাংলা (বর্ণমালা)",
            englishName = "Bangla (Bornomala / Alphabet)",
            speechLocale = "bn-BD",
            scriptLayout = KeyboardScriptLayout.BANGLA_BORNOMALA,
            spaceLabel = "বর্ণমালা",
            periodChar = "।",
            isPopular = true,
        ),
        WorldLanguage(
            id = "ar_SA",
            nativeName = "العربية",
            englishName = "Arabic",
            speechLocale = "ar-SA",
            scriptLayout = KeyboardScriptLayout.ARABIC,
            spaceLabel = "العربية",
            isPopular = true,
        ),
        WorldLanguage(
            id = "hi_IN",
            nativeName = "हिन्दी",
            englishName = "Hindi",
            speechLocale = "hi-IN",
            scriptLayout = KeyboardScriptLayout.DEVANAGARI,
            spaceLabel = "हिन्दी",
            periodChar = "।",
            isPopular = true,
        ),
        WorldLanguage(
            id = "ur_PK",
            nativeName = "اردو",
            englishName = "Urdu",
            speechLocale = "ur-PK",
            scriptLayout = KeyboardScriptLayout.URDU,
            spaceLabel = "اردو",
            periodChar = "۔",
            isPopular = true,
        ),
        WorldLanguage(
            id = "es_ES",
            nativeName = "Español",
            englishName = "Spanish",
            speechLocale = "es-ES",
            scriptLayout = KeyboardScriptLayout.LATIN_ACCENTED,
            spaceLabel = "Español",
            isPopular = true,
        ),
        WorldLanguage(
            id = "fr_FR",
            nativeName = "Français",
            englishName = "French",
            speechLocale = "fr-FR",
            scriptLayout = KeyboardScriptLayout.LATIN_ACCENTED,
            spaceLabel = "Français",
            isPopular = true,
        ),
        WorldLanguage(
            id = "de_DE",
            nativeName = "Deutsch",
            englishName = "German",
            speechLocale = "de-DE",
            scriptLayout = KeyboardScriptLayout.LATIN_ACCENTED,
            spaceLabel = "Deutsch",
            isPopular = true,
        ),
        WorldLanguage(
            id = "pt_BR",
            nativeName = "Português",
            englishName = "Portuguese",
            speechLocale = "pt-BR",
            scriptLayout = KeyboardScriptLayout.LATIN_ACCENTED,
            spaceLabel = "Português",
        ),
        WorldLanguage(
            id = "tr_TR",
            nativeName = "Türkçe",
            englishName = "Turkish",
            speechLocale = "tr-TR",
            scriptLayout = KeyboardScriptLayout.LATIN_ACCENTED,
            spaceLabel = "Türkçe",
        ),
        WorldLanguage(
            id = "id_ID",
            nativeName = "Bahasa Indonesia",
            englishName = "Indonesian",
            speechLocale = "id-ID",
            scriptLayout = KeyboardScriptLayout.LATIN_QWERTY,
            spaceLabel = "Indonesia",
        ),
        WorldLanguage(
            id = "ms_MY",
            nativeName = "Bahasa Melayu",
            englishName = "Malay",
            speechLocale = "ms-MY",
            scriptLayout = KeyboardScriptLayout.LATIN_QWERTY,
            spaceLabel = "Melayu",
        ),
        WorldLanguage(
            id = "ru_RU",
            nativeName = "Русский",
            englishName = "Russian",
            speechLocale = "ru-RU",
            scriptLayout = KeyboardScriptLayout.CYRILLIC,
            spaceLabel = "Русский",
            isPopular = true,
        ),
        WorldLanguage(
            id = "uk_UA",
            nativeName = "Українська",
            englishName = "Ukrainian",
            speechLocale = "uk-UA",
            scriptLayout = KeyboardScriptLayout.CYRILLIC,
            spaceLabel = "Українська",
        ),
        WorldLanguage(
            id = "fa_IR",
            nativeName = "فارسی",
            englishName = "Persian (Farsi)",
            speechLocale = "fa-IR",
            scriptLayout = KeyboardScriptLayout.PERSIAN,
            spaceLabel = "فارسی",
        ),
        WorldLanguage(
            id = "ko_KR",
            nativeName = "한국어",
            englishName = "Korean",
            speechLocale = "ko-KR",
            scriptLayout = KeyboardScriptLayout.KOREAN,
            spaceLabel = "한국어",
            isPopular = true,
        ),
        WorldLanguage(
            id = "th_TH",
            nativeName = "ไทย",
            englishName = "Thai",
            speechLocale = "th-TH",
            scriptLayout = KeyboardScriptLayout.THAI,
            spaceLabel = "ไทย",
        ),
        WorldLanguage(
            id = "ta_IN",
            nativeName = "தமிழ்",
            englishName = "Tamil",
            speechLocale = "ta-IN",
            scriptLayout = KeyboardScriptLayout.TAMIL,
            spaceLabel = "தமிழ்",
        ),
        WorldLanguage(
            id = "ne_NP",
            nativeName = "नेपाली",
            englishName = "Nepali",
            speechLocale = "ne-NP",
            scriptLayout = KeyboardScriptLayout.DEVANAGARI,
            spaceLabel = "नेपाली",
            periodChar = "।",
        ),
        WorldLanguage(
            id = "mr_IN",
            nativeName = "मराठी",
            englishName = "Marathi",
            speechLocale = "mr-IN",
            scriptLayout = KeyboardScriptLayout.DEVANAGARI,
            spaceLabel = "मराठी",
            periodChar = "।",
        ),
        WorldLanguage(
            id = "el_GR",
            nativeName = "Ελληνικά",
            englishName = "Greek",
            speechLocale = "el-GR",
            scriptLayout = KeyboardScriptLayout.GREEK,
            spaceLabel = "Ελληνικά",
        ),
        WorldLanguage(
            id = "he_IL",
            nativeName = "עברית",
            englishName = "Hebrew",
            speechLocale = "he-IL",
            scriptLayout = KeyboardScriptLayout.HEBREW,
            spaceLabel = "עברית",
        ),
        WorldLanguage(
            id = "it_IT",
            nativeName = "Italiano",
            englishName = "Italian",
            speechLocale = "it-IT",
            scriptLayout = KeyboardScriptLayout.LATIN_ACCENTED,
            spaceLabel = "Italiano",
        ),
        WorldLanguage(
            id = "vi_VN",
            nativeName = "Tiếng Việt",
            englishName = "Vietnamese",
            speechLocale = "vi-VN",
            scriptLayout = KeyboardScriptLayout.LATIN_ACCENTED,
            spaceLabel = "Tiếng Việt",
        ),
        WorldLanguage(
            id = "ja_JP",
            nativeName = "日本語 (Romaji)",
            englishName = "Japanese (Romaji)",
            speechLocale = "ja-JP",
            scriptLayout = KeyboardScriptLayout.LATIN_QWERTY,
            spaceLabel = "日本語",
        ),
        WorldLanguage(
            id = "zh_CN",
            nativeName = "中文 (Pinyin)",
            englishName = "Chinese (Pinyin)",
            speechLocale = "zh-CN",
            scriptLayout = KeyboardScriptLayout.LATIN_QWERTY,
            spaceLabel = "中文",
        ),
    )

    private val dynamicWorldLanguages: List<WorldLanguage> by lazy {
        val curatedCodes = curatedLanguages.map { it.speechLocale.substringBefore('-').lowercase() }.toSet()
        val seenLangCodes = mutableSetOf<String>()
        Locale.getAvailableLocales()
            .asSequence()
            .filter { it.language.isNotBlank() && it.language.length in 2..3 }
            .filter { locale ->
                val code = locale.language.lowercase()
                code !in curatedCodes && seenLangCodes.add(code)
            }
            .map { locale ->
                val code = locale.language.lowercase()
                val country = locale.country.takeIf { it.isNotBlank() }
                val tag = if (country != null) "$code-$country" else code
                val english = locale.getDisplayLanguage(Locale.ENGLISH)
                    .replaceFirstChar { it.uppercaseChar() }
                val native = locale.getDisplayLanguage(locale)
                    .replaceFirstChar { it.uppercaseChar() }
                WorldLanguage(
                    id = "lang_$code",
                    nativeName = native.ifBlank { english },
                    englishName = english,
                    speechLocale = tag,
                    scriptLayout = inferScriptLayout(code),
                    spaceLabel = native.ifBlank { english }.take(14),
                )
            }
            .sortedBy { it.englishName }
            .toList()
    }

    val allLanguages: List<WorldLanguage> by lazy {
        curatedLanguages + dynamicWorldLanguages
    }

    fun findById(id: String): WorldLanguage {
        return allLanguages.firstOrNull { it.id == id } ?: curatedLanguages.first()
    }

    private fun inferScriptLayout(langCode: String): KeyboardScriptLayout = when (langCode) {
        "bn", "as" -> KeyboardScriptLayout.BANGLA_PROBHAT
        "ar" -> KeyboardScriptLayout.ARABIC
        "fa", "ps" -> KeyboardScriptLayout.PERSIAN
        "ur", "sd" -> KeyboardScriptLayout.URDU
        "hi", "mr", "ne", "sa" -> KeyboardScriptLayout.DEVANAGARI
        "ru", "uk", "bg", "sr", "be", "kk", "ky", "mk" -> KeyboardScriptLayout.CYRILLIC
        "el" -> KeyboardScriptLayout.GREEK
        "he", "iw", "yi" -> KeyboardScriptLayout.HEBREW
        "ko" -> KeyboardScriptLayout.KOREAN
        "th" -> KeyboardScriptLayout.THAI
        "ta" -> KeyboardScriptLayout.TAMIL
        "es", "fr", "de", "pt", "it", "tr", "pl", "vi", "ro", "hu", "cs", "sk", "sv", "no", "da", "fi", "nl" ->
            KeyboardScriptLayout.LATIN_ACCENTED
        else -> KeyboardScriptLayout.LATIN_QWERTY
    }
}
