package heh.atarijhn.cbm.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

data class Song(
    val id: Long,
    val number: Int,
    val title: String,
    val isFavorite: Boolean = false,
)

/** One search hit. [snippet] is the matching lyric line when the song matched on its lyrics, not its title. */
data class SearchResult(
    val song: Song,
    val snippet: String? = null,
)

data class SongDetail(
    val id: Long,
    val number: Int,
    val title: String,
    val author: String?,
    val genre: String?,
    val parts: List<SongPart>,
) {
    val hasChords: Boolean get() = parts.any { it.hasChords }
}

/**
 * One verse / chorus / etc, in the order the book prints it.
 * [text] is what's shown (it may contain [C]-style chord marks); [originalText] is the plain lyric from songs.json.
 */
data class SongPart(
    val position: Int,
    val label: String,
    val text: String,
    val originalText: String,
) {
    val hasChords: Boolean get() = ChordPro.hasChords(text)
}

/** Plain text for WhatsApp / SMS: title, then each section. Chords are left out. */
fun SongDetail.toShareText(): String = buildString {
    appendLine("$number. $title")
    parts.forEach { part ->
        appendLine()
        appendLine(part.label)
        appendLine(ChordPro.strip(part.text))
    }
}.trim()

interface SongRepository {
    fun observeIsFavorite(songId: Long): Flow<Boolean>
    suspend fun setFavorite(songId: Long, favorite: Boolean)
    fun observeSongs(): Flow<List<Song>>
    fun observeSongDetail(id: Long): Flow<SongDetail?>

    /** Digits search song numbers; anything else searches titles and lyrics. */
    fun search(query: String): Flow<List<SearchResult>>

    /** Saves edited (chorded) text per part position. Text identical to the original removes the override. */
    suspend fun saveChordedText(songId: Long, texts: Map<Int, String>)

    /** Songs opened from search, newest first (at most 50). */
    fun observeSearchHistory(): Flow<List<Song>>
    suspend fun addToSearchHistory(songId: Long)
    suspend fun clearSearchHistory()
}

/** Stand-in so previews and early builds run without Room. */
class FakeSongRepository : SongRepository {
    override fun observeSongs(): Flow<List<Song>> = flowOf(sample)

    override fun observeSongDetail(id: Long): Flow<SongDetail?> = flowOf(
        sample.firstOrNull { it.id == id }?.let {
            SongDetail(
                id = it.id, number = it.number, title = it.title, author = null, genre = null,
                parts = listOf(SongPart(0, "Verse 1", "Sample lyrics", "Sample lyrics")),
            )
        },
    )

    override suspend fun saveChordedText(songId: Long, texts: Map<Int, String>) = Unit

    override fun observeIsFavorite(songId: Long): Flow<Boolean> = flowOf(false)

    override suspend fun setFavorite(songId: Long, favorite: Boolean) = Unit

    override fun search(query: String): Flow<List<SearchResult>> = flowOf(emptyList())

    override fun observeSearchHistory(): Flow<List<Song>> = flowOf(emptyList())

    override suspend fun addToSearchHistory(songId: Long) = Unit

    override suspend fun clearSearchHistory() = Unit

    companion object {
        val sample = listOf(
            Song(1, 32, "Abide With Me"),
            Song(2, 14, "All Hail the Power"),
            Song(3, 7, "Amazing Grace"),
            Song(4, 88, "As the Deer"),
            Song(5, 21, "Be Thou My Vision"),
            Song(6, 45, "Beautiful Savior"),
            Song(7, 63, "Blessed Assurance"),
            Song(8, 102, "Blest Be the Tie"),
            Song(9, 9, "Come Thou Fount"),
            Song(10, 57, "Count Your Blessings"),
            Song(11, 76, "Crown Him with Many Crowns"),
            Song(12, 118, "Christ the Lord Is Risen"),
            Song(13, 40, "Great Is Thy Faithfulness"),
            Song(14, 3, "Holy, Holy, Holy"),
            Song(15, 95, "How Great Thou Art"),
            Song(16, 27, "Jesus Loves Me"),
            Song(17, 51, "O Come All Ye Faithful"),
            Song(18, 69, "Rock of Ages"),
            Song(19, 12, "Silent Night"),
            Song(20, 134, "Take My Life and Let It Be"),
        )
    }
}