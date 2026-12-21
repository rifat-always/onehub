package com.example.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ParallelSpaceEntity::class,
        ClonedAppEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class OneHubDatabase : RoomDatabase() {
    abstract fun parallelDao(): ParallelDao

    companion object {
        private const val DB_NAME = "onehub.db"

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE parallel_spaces ADD COLUMN isHidden INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE parallel_spaces ADD COLUMN isLocked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE parallel_spaces ADD COLUMN focusMuted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE parallel_spaces ADD COLUMN focusStartHour INTEGER NOT NULL DEFAULT 18")
                db.execSQL("ALTER TABLE parallel_spaces ADD COLUMN focusEndHour INTEGER NOT NULL DEFAULT 8")

                db.execSQL("ALTER TABLE cloned_apps ADD COLUMN isLocked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cloned_apps ADD COLUMN customBadge TEXT")
                db.execSQL("ALTER TABLE cloned_apps ADD COLUMN customIconPath TEXT")
                db.execSQL("ALTER TABLE cloned_apps ADD COLUMN desktopMode INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cloned_apps ADD COLUMN forceDark INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE cloned_apps ADD COLUMN textZoom INTEGER NOT NULL DEFAULT 100")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE cloned_apps ADD COLUMN isEphemeralSandbox INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var instance: OneHubDatabase? = null

        fun getInstance(context: Context): OneHubDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    OneHubDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_5_6)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
