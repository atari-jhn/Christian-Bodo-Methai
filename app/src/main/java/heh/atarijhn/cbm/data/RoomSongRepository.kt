package heh.atarijhn.cbm.data

import heh.atarijhn.cbm.data.local.SongChordEntity
import heh.atarijhn.cbm.data.local.SongFavoriteEntity
import heh.atarijhn.cbm.data.local.SongDao
import heh.atarijhn.cbm.domain.Song
import heh.atarijhn.cbm.domain.SongDetail
import heh.atarijhn.cbm.domain.SongPart
import heh.atarijhn.cbm.domain.SongRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import heh.atarijhn.cbm.data.local.SearchRow
import heh.atarijhn.cbm.domain.SearchResult
import kotlinx.coroutines.flow.flowOf

private const val SEARCH_HISTORY_LIMIT = 50
class RoomSongRepository(private val dao: SongDao) : SongRepository {

    // songs.json has no separate "number" field, so the hymn number is the id.
    override fun observeSongs(): Flow<List<Song>> =
        dao.observeSummaries().map { rows ->
            rows.map { Song(id = it.id, number = it.id.toInt(), title = it.title, isFavorite = it.isFavorite) }
        }

    override fun observeSongDetail(id: Long): Flow<SongDetail?> =
        combine(dao.observeSong(id), dao.observeParts(id), dao.observeChords(id)) { song, parts, chords ->
            if (song == null) return@combine null
            val chorded = chords.associate { it.position to it.text }
            SongDetail(
                id = song.id,
                number = song.id.toInt(),
                title = song.title,
                author = song.author,
                genre = song.genre,
                parts = parts.map {
                    SongPart(
                        position = it.position,
                        label = partLabel(it.type),
                        text = chorded[it.position] ?: it.text,
                        originalText = it.text,
                    )
                },
            )
        }

    override fun observeIsFavorite(songId: Long): Flow<Boolean> = dao.observeIsFavorite(songId)

    override suspend fun setFavorite(songId: Long, favorite: Boolean) {
        if (favorite) dao.addFavorite(SongFavoriteEntity(songId)) else dao.removeFavorite(songId)
    }

    override fun search(query: String): Flow<List<SearchResult>> {
        val q = query.trim()
        android.util.Log.d("SearchDebug", "2 repository.search('$q')")
        if (q.isEmpty()) return flowOf(emptyList())
        val rows = if (q.all { it.isDigit() }) dao.observeNumberMatches(q) else dao.observeTextMatches(q)
        return rows.map { list ->
            android.util.Log.d("SearchDebug", "3 database returned ${list.size} rows for '$q'")
            list.map { it.toSearchResult(q) }
        }
    }

    override fun observeSearchHistory(): Flow<List<Song>> =
        dao.observeHistory().map { rows ->
            rows.map { Song(id = it.id, number = it.id.toInt(), title = it.title, isFavorite = it.isFavorite) }
        }

    override suspend fun addToSearchHistory(songId: Long) {
        dao.recordSearchedSong(songId, System.currentTimeMillis(), SEARCH_HISTORY_LIMIT)
    }

    override suspend fun clearSearchHistory() = dao.clearHistory()

    override suspend fun saveChordedText(songId: Long, texts: Map<Int, String>) {
        val originals = dao.getParts(songId).associate { it.position to it.text }
        val overrides = ArrayList<SongChordEntity>()
        val revert = ArrayList<Int>()

        texts.forEach { (position, raw) ->
            val text = raw.lines().joinToString("\n") { it.trimEnd() }.trim()
            if (text.isEmpty() || text == originals[position]) {
                revert += position
            } else {
                overrides += SongChordEntity(songId, position, text)
            }
        }
        dao.applyChordChanges(songId, overrides, revert)
    }
}

private val PartType = Regex("^([A-Za-z][A-Za-z _-]*?)\\s*(\\d*)$")
private val Separators = Regex("[ _-]")

/** "verse1" -> "Verse 1", "chorus" -> "Chorus", "prechorus2" -> "Pre-Chorus 2". */
internal fun partLabel(type: String): String {
    val match = PartType.matchEntire(type.trim()) ?: return type.trim().ifEmpty { "Verse" }
    val name = match.groupValues[1].replace(Separators, "").lowercase()
    val number = match.groupValues[2]
    val base = if (name == "prechorus") "Pre-Chorus" else name.replaceFirstChar { it.uppercase() }
    return if (number.isEmpty()) base else "$base $number"
}

private fun SearchRow.toSearchResult(query: String): SearchResult {
    val song = Song(id = id, number = id.toInt(), title = title, isFavorite = isFavorite)
    // A title hit needs no extra line; a lyrics-only hit shows the line that matched.
    val snippet = if (title.contains(query, ignoreCase = true)) null else matchedText?.let { lyricLine(it, query) }
    return SearchResult(song, snippet)
}

private fun lyricLine(text: String, query: String): String {
    val lines = text.lines()
    return (lines.firstOrNull { it.contains(query, ignoreCase = true) } ?: lines.first()).trim()
}