package media.whitewhale.iduo

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchHistoryTest {
    private val history = listOf("počasí Brno", "Pocket Casts", "pizza", "Počasí Praha", "podcasty")

    @Test fun suggestsEarlierSearchesThatStartWithTheTypedLettersMostRecentFirst() {
        assertEquals(listOf("počasí Brno", "Pocket Casts", "Počasí Praha", "podcasty"), searchSuggestions(history, "po", 8))
        assertEquals(listOf("počasí Brno", "Počasí Praha"), searchSuggestions(history, "POCASI", 8))
    }

    @Test fun onlyTheBeginningMatches() {
        assertEquals(emptyList<String>(), searchSuggestions(history, "brno", 8))
        assertEquals(listOf("Počasí Praha"), searchSuggestions(history, "pocasi p", 8))
    }

    @Test fun leavesOutThePhraseTypedExactlyAndRespectsTheLimit() {
        assertEquals(emptyList<String>(), searchSuggestions(history, "pizza", 8))
        assertEquals(listOf("počasí Brno"), searchSuggestions(history, "p", 1))
        assertEquals(emptyList<String>(), searchSuggestions(history, "  ", 8))
    }

    @Test fun aNewSearchGoesFirstAndReplacesTheSamePhrase() {
        assertEquals(listOf("Pizza", "počasí Brno", "Pocket Casts", "Počasí Praha", "podcasty"), rememberedSearches(history, " Pizza "))
        assertEquals(history, rememberedSearches(history, "   "))
    }

    @Test fun keepsOnlyTheMostRecentSearches() {
        val full = List(SEARCH_HISTORY_SIZE) { "query $it" }
        val next = rememberedSearches(full, "new")
        assertEquals(SEARCH_HISTORY_SIZE, next.size)
        assertEquals("new", next.first())
        assertEquals("query ${SEARCH_HISTORY_SIZE - 2}", next.last())
    }
}
