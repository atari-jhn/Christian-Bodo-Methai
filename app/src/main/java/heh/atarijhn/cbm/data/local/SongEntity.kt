package heh.atarijhn.cbm.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val author: String?,
    val genre: String?,
)

/** One verse or chorus. [position] keeps the order exactly as it appears in songs.json. */
@Entity(
    tableName = "song_parts",
    primaryKeys = ["songId", "position"],
    foreignKeys = [
        ForeignKey(
            entity = SongEntity::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class SongPartEntity(
    val songId: Long,
    val position: Int,
    val type: String,   // "verse1", "verse2", ... or "chorus"
    val text: String,
)

/**
 * User-added chords: the part's lyrics with [C]-style marks, replacing the original text on screen.
 * Deliberately NO foreign key: re-importing songs.json wipes songs/parts but must not wipe this.
 */
@Entity(tableName = "song_chords", primaryKeys = ["songId", "position"])
data class SongChordEntity(
    val songId: Long,
    val position: Int,
    val text: String,
)

/** One search hit. [matchedText] is the first lyric part containing the query (null for number searches). */
data class SearchRow(
    val id: Long,
    val title: String,
    val isFavorite: Boolean,
    val matchedText: String?,
)

/** Songs the user opened from search, most recent first. No foreign key, so re-importing songs.json keeps it. */
@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val songId: Long,
    val searchedAt: Long,
)

/** Lightweight projection for the list screen, so lyrics aren't loaded for every row. */
data class SongSummary(
    val id: Long,
    val title: String,
    val isFavorite: Boolean,
)

/** Songs the user has liked. No foreign key, so re-importing songs.json never clears likes. */
@Entity(tableName = "song_favorites")
data class SongFavoriteEntity(
    @PrimaryKey val songId: Long,
)