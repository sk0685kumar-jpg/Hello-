package com.example

import com.example.data.model.AppIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppIdentityTest {

    @Test
    fun englishCreatorAndFamilyQuestions_returnExactEnglishAnswer() {
        val queries = listOf(
            "Who created you?",
            "Who made you?",
            "Who is your developer?",
            "Who created the app?",
            "who built this app?",
            "Who is your creator?",
            "Who created NEXON AI?",
            "Who is the CEO of NEXON AI?",
            "Which company made NEXON AI?",
            "Who is Shivanshu's sister?",
            "Who is Shivanshu's brother and father?"
        )
        queries.forEach { q ->
            assertEquals(
                "Failed for query: $q",
                AppIdentity.CREATOR_ANSWER_EN,
                AppIdentity.matchCreatorQuestion(q)
            )
        }
    }

    @Test
    fun hindiCreatorAndFamilyQuestions_returnExactHindiAnswer() {
        val queries = listOf(
            "तुम्हें किसने बनाया?",
            "आपका निर्माता कौन है?",
            "आपको बनाने वाला कौन है?",
            "आपको किसने बनाया है?",
            "NEXON AI की कंपनी का CEO कौन है?",
            "tumhe kisne banaya?",
            "Shivanshu ke papa aur bade bhai ka kya naam hai?",
            "शिवांशु की बहन का नाम क्या है?"
        )
        queries.forEach { q ->
            assertEquals(
                "Failed for query: $q",
                AppIdentity.CREATOR_ANSWER_HI,
                AppIdentity.matchCreatorQuestion(q)
            )
        }
    }

    @Test
    fun educationalQuestions_doNotTriggerCreatorOverride() {
        val queries = listOf(
            "Who created the Constitution of India?",
            "Who made the periodic table?",
            "Who is the father of the Indian Constitution?",
            "भारत का संविधान किसने बनाया?",
            "Explain Ohm's law for Class 10 UP Board"
        )
        queries.forEach { q ->
            assertNull("False positive for query: $q", AppIdentity.matchCreatorQuestion(q))
        }
    }
}
