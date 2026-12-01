package com.example.ime.engine

import com.example.data.KeyboardMode

/**
 * Provides fast, offline word predictions, phonetic spelling overrides,
 * and Ridmik-style English passthrough chips in phonetic mode.
 */
object SuggestionEngine {

    private val phoneticExactOverrides = mapOf(
        "ami" to "আমি",
        "amar" to "আমার",
        "amader" to "আমাদের",
        "tumi" to "তুমি",
        "tomar" to "তোমার",
        "tomader" to "তোমাদের",
        "apni" to "আপনি",
        "apnar" to "আপনার",
        "bangla" to "বাংলা",
        "bangladesh" to "বাংলাদেশ",
        "bangali" to "বাঙালি",
        "bhalo" to "ভালো",
        "valo" to "ভালো",
        "bhalobashi" to "ভালোবাসি",
        "valobashi" to "ভালোবাসি",
        "kemon" to "কেমন",
        "achen" to "আছেন",
        "acho" to "আছো",
        "achi" to "আছি",
        "accha" to "আচ্ছা",
        "dhonnobad" to "ধন্যবাদ",
        "assalamu" to "আসসালামু",
        "alaikum" to "আলাইকুম",
        "shuvo" to "শুভ",
        "sokal" to "সকাল",
        "bikal" to "বিকাল",
        "ratri" to "রাত্রি",
        "ekhon" to "এখন",
        "kotha" to "কথা",
        "kothay" to "কোথায়",
        "keno" to "কেন",
        "kobe" to "কবে",
        "koto" to "কত",
        "korchi" to "করছি",
        "korbo" to "করব",
        "korechi" to "করেছি",
        "hobe" to "হবে",
        "hoyeche" to "হয়েছে",
        "hoise" to "হইছে",
        "khub" to "খুব",
        "onek" to "অনেক",
        "sundor" to "সুন্দর",
        "shundor" to "সুন্দর",
        "bondhu" to "বন্ধু",
        "manush" to "মানুষ",
        "desh" to "দেশ",
        "bari" to "বাড়ি",
        "ghor" to "ঘর",
        "khabar" to "খাবার",
        "pani" to "পানি",
        "kaj" to "কাজ",
        "somoy" to "সময়",
        "jibon" to "জীবন",
        "brishti" to "বৃষ্টি",
        "bristi" to "বৃষ্টি",
        "chobi" to "ছবি",
        "porikkha" to "পরীক্ষা",
        "sobai" to "সবাই",
        "sob" to "সব",
        "kichu" to "কিছু",
        "na" to "না",
        "ha" to "হ্যাঁ",
        "hya" to "হ্যাঁ",
        "ji" to "জ্বী",
        "bhai" to "ভাই",
        "vai" to "ভাই",
        "apu" to "আপু",
        "ma" to "মা",
        "baba" to "বাবা",
        "ajke" to "আজকে",
        "kal" to "কাল",
        "prothom" to "প্রথম",
        "shesh" to "শেষ",
        "notun" to "নতুন",
        "puraton" to "পুরাতন",
        "bissash" to "বিশ্বাস",
        "swadhin" to "স্বাধীন",
        "shopno" to "স্বপ্ন",
        "insallah" to "ইনশাআল্লাহ",
        "inshallah" to "ইনশাআল্লাহ",
        "alhamdulillah" to "আলহামদুলিল্লাহ",
        "mashallah" to "মাশাআল্লাহ",
    )

    private val banglaDictionary = listOf(
        "আমি", "আমার", "আমাদের", "তুমি", "তোমার", "আপনি", "আপনার", "সে", "তার", "তারা",
        "বাংলা", "বাংলাদেশ", "বাঙালি", "ভালো", "ভালোবাসি", "কেমন", "আছেন", "আছো", "আছি",
        "আচ্ছা", "ধন্যবাদ", "স্বাগতম", "আসসালামু", "আলাইকুম", "শুভ", "সকাল", "বিকাল", "সন্ধ্যা",
        "রাত্রি", "এখন", "কথা", "কোথায়", "কেন", "কবে", "কত", "কি", "কী", "কাজ", "করছি",
        "করব", "করেছি", "হবে", "হয়েছে", "খুব", "অনেক", "সুন্দর", "বন্ধু", "মানুষ", "দেশ",
        "বাড়ি", "ঘর", "খাবার", "পানি", "সময়", "জীবন", "বৃষ্টি", "ছবি", "পরীক্ষা", "সবাই",
        "সব", "কিছু", "হ্যাঁ", "না", "ভাই", "আপু", "বাবা", "আজকে", "আগামীকাল", "প্রথম",
        "শেষ", "নতুন", "স্বাধীন", "স্বপ্ন", "আকাশ", "নদী", "ফুল", "গাছ", "বই", "কলম",
        "স্কুল", "কলেজ", "বিশ্ববিদ্যালয়", "অফিস", "বাজার", "রাস্তা", "গাড়ি", "মোবাইল", "ফোন",
        "কিবোর্ড", "লিখছি", "পড়ছি", "যাচ্ছি", "আসছি", "থাকব", "দেখব", "জানি", "জানিনা",
        "পারি", "পারব", "চাই", "লাগবে", "দরকার", "সঠিক", "সহজ", "দ্রুত", "আনন্দ", "শান্তি",
    ).distinct()

    private val englishDictionary = listOf(
        "the", "and", "you", "that", "have", "for", "not", "with", "this", "but",
        "from", "they", "say", "she", "will", "one", "all", "would", "there", "their",
        "what", "out", "about", "who", "get", "which", "when", "make", "can", "like",
        "time", "just", "know", "take", "people", "into", "year", "your", "good", "some",
        "could", "them", "see", "other", "than", "then", "now", "look", "only", "come",
        "over", "think", "also", "back", "after", "use", "two", "how", "our", "work",
        "first", "well", "way", "even", "new", "want", "because", "any", "these", "give",
        "most", "hello", "thanks", "thank", "please", "sorry", "great", "morning", "night",
        "today", "tomorrow", "keyboard", "bangla", "english", "android", "message", "typing",
        "awesome", "perfect", "working", "ready", "friend", "family", "home", "happy", "love",
        "okay", "bro", "sister", "brother", "call", "text", "send", "wait", "coming",
    )

    private val defaultQuickChipsBangla = listOf("আমি", "ভালো", "ধন্যবাদ", "কেমন")
    private val defaultQuickChipsEnglish = listOf("Hello", "Thanks", "Okay", "Yes")

    fun getPhoneticPrimaryAndSuggestions(romanBuffer: String): Pair<String, List<String>> {
        if (romanBuffer.isEmpty()) {
            return "" to defaultQuickChipsBangla
        }
        val lower = romanBuffer.lowercase()
        val algorithmic = BanglaPhoneticEngine.transliterate(romanBuffer)
        val exactOverride = phoneticExactOverrides[lower]

        val prefixMatches = phoneticExactOverrides.entries
            .asSequence()
            .filter { it.key.startsWith(lower) && it.value != exactOverride && it.value != algorithmic }
            .map { it.value }
            .take(2)
            .toList()

        val dictMatches = banglaDictionary
            .asSequence()
            .filter { it.startsWith(algorithmic) && it != exactOverride && it != algorithmic }
            .take(2)
            .toList()

        val primary = exactOverride ?: algorithmic
        val ordered = buildList {
            if (exactOverride != null) add(exactOverride)
            if (algorithmic.isNotBlank() && algorithmic != exactOverride) add(algorithmic)
            prefixMatches.forEach { if (!contains(it)) add(it) }
            dictMatches.forEach { if (!contains(it)) add(it) }
            // Ridmik-style English passthrough chip so mixed English words are 1 tap away!
            if (romanBuffer.length >= 2 && !contains(romanBuffer)) {
                add(romanBuffer)
            }
        }.take(4)

        return primary to ordered
    }

    fun getSuggestions(currentWord: String, mode: KeyboardMode): List<String> {
        return when (mode) {
            KeyboardMode.BANGLA_PHONETIC -> getPhoneticPrimaryAndSuggestions(currentWord).second
            KeyboardMode.BANGLA_PROBHAT, KeyboardMode.BANGLA_JATIYA -> {
                if (currentWord.isBlank()) return defaultQuickChipsBangla
                val matches = banglaDictionary
                    .filter { it.startsWith(currentWord) && it != currentWord }
                    .take(3)
                if (matches.isEmpty()) listOf(currentWord) else matches
            }
            KeyboardMode.ENGLISH -> {
                if (currentWord.isBlank()) return defaultQuickChipsEnglish
                val lower = currentWord.lowercase()
                val isCapitalized = currentWord.firstOrNull()?.isUpperCase() == true
                val matches = englishDictionary
                    .asSequence()
                    .filter { it.startsWith(lower) }
                    .take(4)
                    .map { word ->
                        if (isCapitalized) word.replaceFirstChar { it.uppercaseChar() } else word
                    }
                    .toList()
                if (matches.isEmpty()) listOf(currentWord) else matches.take(4)
            }
        }
    }
}
