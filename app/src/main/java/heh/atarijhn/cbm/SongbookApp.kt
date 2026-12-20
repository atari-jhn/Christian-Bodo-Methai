package heh.atarijhn.cbm

import android.app.Application
import android.util.Log
import androidx.room.Room
import heh.atarijhn.cbm.data.RoomSongRepository
import heh.atarijhn.cbm.data.SharedPrefsLyricsSettings
import heh.atarijhn.cbm.data.SongAssetImporter
import heh.atarijhn.cbm.data.local.MIGRATION_1_2
import heh.atarijhn.cbm.data.local.MIGRATION_2_3
import heh.atarijhn.cbm.data.local.MIGRATION_3_4
import heh.atarijhn.cbm.data.local.SongbookDatabase
import heh.atarijhn.cbm.domain.LyricsSettings
import heh.atarijhn.cbm.domain.SongRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.getValue

/** Register in the manifest: <application android:name=".SongbookApp" ...> */
class SongbookApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val database by lazy {
        Room.databaseBuilder(this, SongbookDatabase::class.java, "songbook.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .fallbackToDestructiveMigration(true)
            .build()
    }

    val repository: SongRepository by lazy { RoomSongRepository(database.songDao()) }

    val lyricsSettings: LyricsSettings by lazy { SharedPrefsLyricsSettings(this) }

    override fun onCreate() {
        super.onCreate()
        // The list screen observes Room, so it fills in as soon as the import finishes.
        appScope.launch {
            runCatching { SongAssetImporter(this@SongbookApp, database.songDao()).importIfNeeded() }
                .onFailure { Log.e("SongbookApp", "songs.json import failed", it) }
        }
    }
}