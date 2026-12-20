package heh.atarijhn.cbm.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SongDao {

    // ── reads ──
    @Query(
        """
        SELECT s.id AS id, s.title AS title,
               EXISTS(SELECT 1 FROM song_favorites f WHERE f.songId = s.id) AS isFavorite
        FROM songs s
        ORDER BY s.id
        """,
    )
    abstract fun observeSummaries(): Flow<List<SongSummary>>

    @Query("SELECT * FROM songs WHERE id = :id")
    abstract fun observeSong(id: Long): Flow<SongEntity?>

    @Query("SELECT * FROM song_parts WHERE songId = :id ORDER BY position")
    abstract fun observeParts(id: Long): Flow<List<SongPartEntity>>

    @Query("SELECT * FROM song_chords WHERE songId = :id")
    abstract fun observeChords(id: Long): Flow<List<SongChordEntity>>

    @Query("SELECT * FROM song_parts WHERE songId = :id ORDER BY position")
    abstract suspend fun getParts(id: Long): List<SongPartEntity>

    @Query("SELECT COUNT(*) FROM songs")
    abstract suspend fun count(): Int

    // ── songs.json import ──
    @Query("DELETE FROM song_parts")
    abstract suspend fun clearParts(): Int

    @Query("DELETE FROM songs")
    abstract suspend fun clearSongs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertSongs(songs: List<SongEntity>)

    @Insert
    abstract suspend fun insertParts(parts: List<SongPartEntity>)

    /** All-or-nothing swap, so a failed import never leaves a half-filled book. */
    @Transaction
    open suspend fun replaceAll(songs: List<SongEntity>, parts: List<SongPartEntity>) {
        clearParts()
        clearSongs()
        insertSongs(songs)
        insertParts(parts)
    }

    // ── search ──
    @Query(
        """
        SELECT s.id AS id, s.title AS title,
               EXISTS(SELECT 1 FROM song_favorites f WHERE f.songId = s.id) AS isFavorite,
               (SELECT p.text FROM song_parts p
                 WHERE p.songId = s.id AND instr(lower(p.text), lower(:query)) > 0
                 ORDER BY p.position LIMIT 1) AS matchedText
        FROM songs s
        WHERE instr(lower(s.title), lower(:query)) > 0
           OR EXISTS(SELECT 1 FROM song_parts p
                      WHERE p.songId = s.id AND instr(lower(p.text), lower(:query)) > 0)
        ORDER BY CASE WHEN instr(lower(s.title), lower(:query)) > 0 THEN 0 ELSE 1 END, s.title
        """,
    )
    abstract fun observeTextMatches(query: String): Flow<List<SearchRow>>

    @Query(
        """
        SELECT s.id AS id, s.title AS title,
               EXISTS(SELECT 1 FROM song_favorites f WHERE f.songId = s.id) AS isFavorite,
               CAST(NULL AS TEXT) AS matchedText
        FROM songs s
        WHERE CAST(s.id AS TEXT) LIKE :prefix || '%'
        ORDER BY s.id
        """,
    )
    abstract fun observeNumberMatches(prefix: String): Flow<List<SearchRow>>

    // ── search history ──
    @Query(
        """
        SELECT s.id AS id, s.title AS title,
               EXISTS(SELECT 1 FROM song_favorites f WHERE f.songId = s.id) AS isFavorite
        FROM search_history h
        JOIN songs s ON s.id = h.songId
        ORDER BY h.searchedAt DESC
        """,
    )
    abstract fun observeHistory(): Flow<List<SongSummary>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertHistory(entry: SearchHistoryEntity)

    @Query(
        "DELETE FROM search_history WHERE songId NOT IN " +
                "(SELECT songId FROM search_history ORDER BY searchedAt DESC LIMIT :limit)",
    )
    abstract suspend fun trimHistory(limit: Int)

    @Query("DELETE FROM search_history")
    abstract suspend fun clearHistory()

    /** Opening a song again just moves it to the top; only the newest [limit] are kept. */
    @Transaction
    open suspend fun recordSearchedSong(songId: Long, now: Long, limit: Int) {
        upsertHistory(SearchHistoryEntity(songId, now))
        trimHistory(limit)
    }

    // ── likes ──
    @Query("SELECT EXISTS(SELECT 1 FROM song_favorites WHERE songId = :songId)")
    abstract fun observeIsFavorite(songId: Long): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun addFavorite(favorite: SongFavoriteEntity)

    @Query("DELETE FROM song_favorites WHERE songId = :songId")
    abstract suspend fun removeFavorite(songId: Long)

    // ── chords ──
    @Query("DELETE FROM song_chords WHERE songId = :songId AND position IN (:positions)")
    abstract suspend fun deleteChords(songId: Long, positions: List<Int>): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertChords(chords: List<SongChordEntity>)

    @Transaction
    open suspend fun applyChordChanges(songId: Long, overrides: List<SongChordEntity>, revert: List<Int>) {
        deleteChords(songId, revert)
        upsertChords(overrides)
    }
}