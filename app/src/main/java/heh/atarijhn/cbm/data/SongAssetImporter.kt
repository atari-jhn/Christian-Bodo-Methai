package heh.atarijhn.cbm.data

import android.content.Context
import heh.atarijhn.cbm.data.local.SongDao
import heh.atarijhn.cbm.data.local.SongEntity
import heh.atarijhn.cbm.data.local.SongPartEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/**
 * Loads assets/songs.json into Room.
 *
 * Re-imports whenever the file's contents change (compared by hash), so adding more songs
 * to songs.json is all it takes. Placeholder entries (blank title, or no lyrics) are skipped.
 */
class SongAssetImporter(
    private val context: Context,
    private val dao: SongDao,
) {
    suspend fun importIfNeeded() = withContext(Dispatchers.IO) {
        val bytes = context.assets.open(ASSET_NAME).use { it.readBytes() }
        val hash = sha256(bytes)
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        if (prefs.getString(KEY_HASH, null) == hash && dao.count() > 0) return@withContext

        val json = String(bytes, Charsets.UTF_8).removePrefix("\uFEFF")
        val (songs, parts) = parse(json)
        dao.replaceAll(songs, parts)
        prefs.edit().putString(KEY_HASH, hash).apply()
    }

    private fun parse(json: String): Pair<List<SongEntity>, List<SongPartEntity>> {
        val array = JSONArray(json)
        val songs = ArrayList<SongEntity>()
        val parts = ArrayList<SongPartEntity>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val id = obj.getLong("id")
            val title = obj.optString("title").trim()

            val lyrics = obj.optJSONArray("parts").toObjects()
                .map { it.optString("type") to it.optString("text").cleanLyrics() }
                .filter { (_, text) -> text.isNotEmpty() }

            if (title.isEmpty() || lyrics.isEmpty()) continue // placeholder entry

            songs += SongEntity(
                id = id,
                title = title,
                author = obj.optStringOrNull("author"),
                genre = obj.optStringOrNull("genre"),
            )
            lyrics.forEachIndexed { position, (type, text) ->
                parts += SongPartEntity(songId = id, position = position, type = type, text = text)
            }
        }
        return songs to parts
    }

    private fun JSONArray?.toObjects(): List<JSONObject> =
        if (this == null) emptyList() else (0 until length()).map { getJSONObject(it) }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else getString(key).trim().ifEmpty { null }

    private fun String.cleanLyrics(): String =
        lines().joinToString("\n") { it.trimEnd() }.trim()

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private companion object {
        const val ASSET_NAME = "songs.json"
        const val PREFS = "song_import"
        const val KEY_HASH = "songs_json_sha256"
    }
}