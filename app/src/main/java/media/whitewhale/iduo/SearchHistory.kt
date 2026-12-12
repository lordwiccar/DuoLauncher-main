package media.whitewhale.iduo

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray

/** How many phrases Home search remembers, the most recent first. */
internal const val SEARCH_HISTORY_SIZE = 50

/** [query] put first in [history], replacing an earlier search for the same phrase. */
internal fun rememberedSearches(history: List<String>, query: String): List<String> {
    val phrase = query.trim()
    if (phrase.isEmpty()) return history
    val key = searchKey(phrase)
    return (listOf(phrase) + history.filterNot { searchKey(it) == key }).take(SEARCH_HISTORY_SIZE)
}

/**
 * Earlier searches that start with what has been typed, ignoring case and diacritics, the most
 * recent first. The phrase typed exactly is left out: the search key already searches for it.
 */
internal fun searchSuggestions(history: List<String>, typed: String, limit: Int): List<String> {
    val key = searchKey(typed.trimStart())
    if (key.isBlank() || limit <= 0) return emptyList()
    return history.filter { searchKey(it).let { phrase -> phrase.startsWith(key) && phrase != key.trimEnd() } }.take(limit)
}

/**
 * Phrases searched on Google from Home search, kept only on this device. The app's data is not
 * backed up, so they also never leave it with a backup.
 */
internal object SearchHistory {
    private const val PREFS = "search_history"
    private const val KEY = "queries"
    private var loaded = false
    var entries by mutableStateOf(emptyList<String>())
        private set

    fun load(context: Context) {
        if (loaded) return
        loaded = true
        val stored = prefs(context).getString(KEY, null) ?: return
        entries = runCatching {
            val array = JSONArray(stored)
            List(array.length()) { array.getString(it) }.filter { it.isNotBlank() }.take(SEARCH_HISTORY_SIZE)
        }.getOrDefault(emptyList())
    }

    fun record(context: Context, query: String) {
        load(context)
        save(context, rememberedSearches(entries, query))
    }

    fun remove(context: Context, query: String) {
        load(context)
        save(context, entries.filterNot { it == query })
    }

    fun clear(context: Context) {
        loaded = true
        save(context, emptyList())
    }

    private fun save(context: Context, next: List<String>) {
        entries = next
        prefs(context).edit().apply { if (next.isEmpty()) remove(KEY) else putString(KEY, JSONArray(next).toString()) }.apply()
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
