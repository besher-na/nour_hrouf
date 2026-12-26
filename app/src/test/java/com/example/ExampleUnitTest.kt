package com.example

import com.example.data.curriculum.ArabicCurriculum
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun curriculum_containsAll28ArabicLetters() {
        assertEquals(28, ArabicCurriculum.letters.size)
        assertTrue(ArabicCurriculum.letters.all { it.id.isNotBlank() && it.glyph.isNotBlank() && it.signHint.isNotBlank() })
    }

    @Test
    fun curriculum_containsNumbersZeroToTen() {
        assertEquals(11, ArabicCurriculum.numbers.size)
        assertEquals((0..10).toList(), ArabicCurriculum.numbers.map { it.value })
    }

    @Test
    fun curriculum_containsWordsWithValidLetterLists() {
        assertTrue(ArabicCurriculum.words.isNotEmpty())
        assertTrue(ArabicCurriculum.words.all { it.letters.isNotEmpty() && it.signHint.isNotBlank() })
    }
}
