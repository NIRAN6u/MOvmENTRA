package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    ProjectEntity::class,
    TimelineTrackEntity::class,
    TimelineClipEntity::class,
    TimelineMarkerEntity::class,
    AssetRecordEntity::class,
    ProjectAssetRefEntity::class,
    DownloadHistoryEntity::class,
    ExportHistoryEntity::class,
    AiJobEntity::class,
    StudioSettingsEntity::class,
  ],
  version = 2,
  exportSchema = false,
)
abstract class MovmentraDatabase : RoomDatabase() {
  abstract fun projectDao(): ProjectDao
  abstract fun timelineDao(): TimelineDao
  abstract fun assetDao(): AssetDao
  abstract fun historyDao(): HistoryDao

  companion object {
    val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE timeline_tracks ADD COLUMN isVisible INTEGER NOT NULL DEFAULT 1")
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS timeline_clips (
            clipId TEXT NOT NULL PRIMARY KEY,
            projectId TEXT NOT NULL,
            trackId TEXT NOT NULL,
            label TEXT NOT NULL,
            mediaUri TEXT,
            mimeType TEXT,
            sourceDurationMs INTEGER NOT NULL,
            sourceInMs INTEGER NOT NULL,
            sourceOutMs INTEGER NOT NULL,
            timelineStartMs INTEGER NOT NULL,
            speed REAL NOT NULL,
            hasAudio INTEGER NOT NULL,
            isMuted INTEGER NOT NULL,
            colorHex INTEGER NOT NULL,
            waveformCsv TEXT NOT NULL
          )
          """.trimIndent(),
        )
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS timeline_markers (
            markerId TEXT NOT NULL PRIMARY KEY,
            projectId TEXT NOT NULL,
            timeMs INTEGER NOT NULL,
            label TEXT NOT NULL,
            colorHex INTEGER NOT NULL
          )
          """.trimIndent(),
        )
      }
    }

    @Volatile
    private var INSTANCE: MovmentraDatabase? = null

    fun getInstance(context: Context): MovmentraDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          MovmentraDatabase::class.java,
          "movmentra_studio.db",
        )
          .addMigrations(MIGRATION_1_2)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
