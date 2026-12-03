package com.example.data.model

object AppIdentity {
    const val OFFICIAL_NAME = "Nexon Ai"
    const val SHORT_NAME = "Nexon Ai"
    const val COMPANY_NAME = "Nexon Technologies"
    const val CREATOR_NAME = "Shivanshu"
    const val CEO_NAME = "Shivanshu"
    const val SISTER_NAME = "Sangeeta"
    const val ELDER_BROTHER_NAME = "Shivam"
    const val FATHER_NAME = "Mr. Chandrapal"

    const val CREATOR_ANSWER_HI =
        "मुझे Shivanshu ने बनाया है, जो Nexon Technologies के CEO हैं। उनके पापा का नाम Mr. Chandrapal, बड़े भाई का नाम Shivam और बहन (sister) का नाम Sangeeta है। मेरा नाम Nexon Ai है।"
    const val CREATOR_ANSWER_EN =
        "I was created by Shivanshu, the CEO of Nexon Technologies. His father is Mr. Chandrapal, his elder brother is Shivam, and his sister is Sangeeta. My name is Nexon Ai."

    private val devanagariRegex = Regex("[\\u0900-\\u097F]")

    private val englishSelfRefs = listOf(
        "you", "your", "yourself", "this app", "the app", "this ai", "the ai",
        "this assistant", "this chatbot", "nexon", "nexon ai", "nexon technologies"
    )

    private val englishCreatorKeywords = listOf(
        "created", "create", "made", "make", "developer", "developed",
        "develop", "creator", "built", "build", "founded", "founder",
        "invented", "owner", "programmed", "designed", "ceo", "company"
    )

    private val hindiSelfRefs = listOf(
        "तुम्हें", "तुमको", "तुम", "तुम्हारा", "तुम्हारी", "तुम्हारे",
        "आपको", "आपका", "आपकी", "आपके", "आप",
        "इसे", "इस ऐप", "tumhe", "tumko", "tumhara", "tumhari",
        "aapko", "aapka", "aapki", "ise", "es", "ese",
        "nexon", "nexon ai", "nexon technologies", "नेक्सॉन"
    )

    private val hindiCreatorKeywords = listOf(
        "बनाया", "बनाने", "निर्माता", "निर्मित", "रचयिता", "डेवलपर", "विकास",
        "कंपनी", "सीईओ", "मालिक", "banaya", "banane", "nirmata", "developer",
        "creator", "kisne", "ceo", "company"
    )

    private val hinglishMarkers = listOf(
        "tumhe", "tumko", "tumhara", "tumhari", "aapko", "aapka", "aapki",
        "ise", "es", "ese", "kisne", "kaun", "kon", "kya",
        "banaya", "banane", "nirmata", "hai", "hain", "ka", "ki", "ke"
    )

    private val creatorFamilySubjectRefs = listOf(
        "shivanshu", "शिवांशु", "nexon", "नेक्सॉन",
        "banane vale", "banane wale", "बनाने वाले", "बनाने वाला",
        "creator", "developer", "ceo"
    )

    private val familyRelationKeywords = listOf(
        "sister", "behan", "bahan", "बहन", "बहिनी",
        "brother", "bhai", "bada bhai", "भाई", "बड़ा भाई", "बड़े भाई",
        "father", "papa", "pita", "dad", "पापा", "पिता",
        "family", "परिवार", "sangeeta", "संगीता",
        "shivam", "शिवम", "chandrapal", "चंद्रपाल"
    )

    fun matchCreatorQuestion(rawQuery: String): String? {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return null

        val lower = trimmed.lowercase()
        val hasDevanagari = devanagariRegex.containsMatchIn(trimmed)

        // Match queries specifically asking about Shivanshu's / creator's family
        val hasFamilySubject = creatorFamilySubjectRefs.any {
            if (devanagariRegex.containsMatchIn(it)) lower.contains(it)
            else containsWordOrPhrase(lower, it)
        }
        val hasFamilyRelation = familyRelationKeywords.any {
            if (devanagariRegex.containsMatchIn(it)) lower.contains(it)
            else containsWordOrPhrase(lower, it)
        }
        if (hasFamilySubject && hasFamilyRelation) {
            return if (hasDevanagari || hinglishMarkers.any { containsWordOrPhrase(lower, it) }) {
                CREATOR_ANSWER_HI
            } else {
                CREATOR_ANSWER_EN
            }
        }

        if (hasDevanagari) {
            val hasHindiRef = hindiSelfRefs.any { lower.contains(it) }
            val hasHindiCreatorWord = hindiCreatorKeywords.any { lower.contains(it) }
            val hasWhoWord = lower.contains("किसने") || lower.contains("कौन") || lower.contains("किस")
            if (hasHindiRef && (hasHindiCreatorWord || hasWhoWord)) {
                return CREATOR_ANSWER_HI
            }
        }

        val hasHinglishSelfRef = hindiSelfRefs.any { containsWordOrPhrase(lower, it) }
        val hasHinglishCreator = hindiCreatorKeywords.any { containsWordOrPhrase(lower, it) }
        val isHinglish = hinglishMarkers.any { containsWordOrPhrase(lower, it) }
        if (hasHinglishSelfRef && hasHinglishCreator && isHinglish) {
            return CREATOR_ANSWER_HI
        }

        val hasEnglishSelfRef = englishSelfRefs.any { containsWordOrPhrase(lower, it) }
        val hasEnglishCreator = englishCreatorKeywords.any { containsWordOrPhrase(lower, it) }
        val isQuestionAboutCreator = lower.contains("who") ||
            lower.contains("whose") ||
            lower.contains("which") ||
            lower.contains("name")
        if (hasEnglishSelfRef && hasEnglishCreator && isQuestionAboutCreator) {
            return CREATOR_ANSWER_EN
        }

        return null
    }

    private fun containsWordOrPhrase(text: String, target: String): Boolean {
        if (devanagariRegex.containsMatchIn(target)) {
            return text.contains(target)
        }
        val escaped = Regex.escape(target)
        return Regex("(^|\\W)$escaped(\\W|$)").containsMatchIn(text)
    }
}
