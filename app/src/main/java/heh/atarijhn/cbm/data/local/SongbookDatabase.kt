package heh.atarijhn.cbm.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SongEntity::class,
        SongPartEntity::class,
        SongChordEntity::class,
        SongFavoriteEntity::class,
        SearchHistoryEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
abstract class SongbookDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
}

/** v2 adds the song_chords table. Existing songs and parts are untouched. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `song_chords` (" +
                    "`songId` INTEGER NOT NULL, `position` INTEGER NOT NULL, `text` TEXT NOT NULL, " +
                    "PRIMARY KEY(`songId`, `position`))",
        )
    }
}

/** v3 adds the song_favorites table (the heart button). Existing data is untouched. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `song_favorites` (`songId` INTEGER NOT NULL, PRIMARY KEY(`songId`))",
        )
    }
}

/** v4 adds the search_history table. Existing data is untouched. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `search_history` " +
                    "(`songId` INTEGER NOT NULL, `searchedAt` INTEGER NOT NULL, PRIMARY KEY(`songId`))",
        )
    }
}