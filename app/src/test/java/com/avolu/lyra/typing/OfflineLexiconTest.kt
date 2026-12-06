package com.avolu.lyra.typing

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineLexiconTest {
    @Test fun indonesianDictionaryRecognizesCommonWords() {
        assertTrue(OfflineLexicon.contains("keyboard", "en"))
        assertTrue(OfflineLexicon.contains("kamu", "id"))
        assertFalse(OfflineLexicon.contains("kamu", "en"))
    }

    @Test fun suggestionsKeepTypedWordAndOfferPrefixMatches() {
        val result = OfflineLexicon.suggest("ka", "id")
        assertEquals("ka", result.first())
        assertTrue(result.size <= 3)
        assertTrue(result.any { it.startsWith("ka") })
    }

    @Test fun editDistanceStopsAfterThreshold() {
        assertEquals(1, OfflineLexicon.distance("kamu", "kam", 2))
        assertEquals(3, OfflineLexicon.distance("abc", "xyz", 2))
    }

    @Test fun correctionDoesNotRewriteKnownWords() {
        assertEquals(null, OfflineLexicon.bestCorrection("keyboard", "en"))
        assertEquals(null, OfflineLexicon.bestCorrection("kamu", "id"))
    }

    @Test fun correctionCanFindSimpleTypo() {
        assertEquals("keyboard", OfflineLexicon.bestCorrection("keyboar", "en"))
    }

    @Test fun emptyAndLongQueriesReturnNoSuggestions() {
        assertTrue(OfflineLexicon.suggest("", "id").isEmpty())
        assertTrue(OfflineLexicon.suggest("a".repeat(25), "en").isEmpty())
    }
}
