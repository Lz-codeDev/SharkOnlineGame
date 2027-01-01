package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        PromoCodeEntity::class,
        ChatMessageEntity::class,
        ReportEntity::class,
        SettingsEntity::class,
        ModLogEntity::class,
        GameRoomEntity::class
    ],
    version = 9,
    exportSchema = false
)
abstract class SharkDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun promoCodeDao(): PromoCodeDao
    abstract fun chatDao(): ChatDao
    abstract fun reportDao(): ReportDao
    abstract fun settingsDao(): SettingsDao
    abstract fun modLogDao(): ModLogDao
    abstract fun gameRoomDao(): GameRoomDao

    companion object {
        @Volatile
        private var INSTANCE: SharkDatabase? = null

        private fun hasColumn(
            db: androidx.sqlite.db.SupportSQLiteDatabase,
            table: String,
            column: String
        ): Boolean {
            return try {
                db.query("PRAGMA table_info(`$table`)").use { cursor ->
                    val nameIndex = cursor.getColumnIndex("name")
                    if (nameIndex < 0) return false
                    while (cursor.moveToNext()) {
                        if (cursor.getString(nameIndex).equals(column, ignoreCase = true)) {
                            return true
                        }
                    }
                    false
                }
            } catch (_: Exception) {
                false
            }
        }

        private fun addColumnIfMissing(
            db: androidx.sqlite.db.SupportSQLiteDatabase,
            table: String,
            column: String,
            definition: String
        ) {
            if (!hasColumn(db, table, column)) {
                db.execSQL("ALTER TABLE `$table` ADD COLUMN `$column` $definition")
            }
        }

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                addColumnIfMissing(db, "accounts", "displayName", "TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                addColumnIfMissing(db, "accounts", "customTag", "TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE accounts SET customTag = 'Creador' WHERE role = 'CREADOR' AND customTag = ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `game_rooms` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `region` TEXT NOT NULL,
                        `biomeId` TEXT NOT NULL,
                        `mode` TEXT NOT NULL,
                        `maxPlayers` INTEGER NOT NULL,
                        `currentPlayers` INTEGER NOT NULL,
                        `isPrivate` INTEGER NOT NULL,
                        `roomCode` TEXT NOT NULL,
                        `hostName` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                addColumnIfMissing(db, "accounts", "bannerUri", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "accounts", "bannerUnlocked", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "accounts", "streakDay", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "accounts", "lastStreakClaimAt", "INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_4_5 = object : androidx.room.migration.Migration(4, 5) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                addColumnIfMissing(db, "accounts", "bannerBase64", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "accounts", "maskedEmail", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "accounts", "friendsCsv", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "game_rooms", "matchType", "TEXT NOT NULL DEFAULT 'DEATHMATCH'")
                addColumnIfMissing(db, "game_rooms", "cloudRoomId", "TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_5_6 = object : androidx.room.migration.Migration(5, 6) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                addColumnIfMissing(db, "accounts", "country", "TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_6_7 = object : androidx.room.migration.Migration(6, 7) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                addColumnIfMissing(db, "settings", "colorSaturation", "REAL NOT NULL DEFAULT 1.28")
                addColumnIfMissing(db, "settings", "colorVibrance", "REAL NOT NULL DEFAULT 1.08")
            }
        }

        private val MIGRATION_7_8 = object : androidx.room.migration.Migration(7, 8) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                addColumnIfMissing(db, "accounts", "selectedRankTitleId", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "accounts", "ownedRankTitlesCsv", "TEXT NOT NULL DEFAULT 'recluta'")
            }
        }

        private val MIGRATION_8_9 = object : androidx.room.migration.Migration(8, 9) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                addColumnIfMissing(db, "accounts", "selectedMutationId", "TEXT NOT NULL DEFAULT 'none'")
                addColumnIfMissing(db, "accounts", "unlockedMutationsCsv", "TEXT NOT NULL DEFAULT 'none'")
                addColumnIfMissing(db, "accounts", "oceanDiscoveriesCsv", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "accounts", "barrelsBroken", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "accounts", "cavesLooted", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "accounts", "ancientMegalodonBadge", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "settings", "enableWeatherEffects", "INTEGER NOT NULL DEFAULT 1")
                addColumnIfMissing(db, "settings", "enableVolumetricRays", "INTEGER NOT NULL DEFAULT 1")
                addColumnIfMissing(db, "settings", "enableEnvParticles", "INTEGER NOT NULL DEFAULT 1")
                addColumnIfMissing(db, "settings", "enableEnvEvents", "INTEGER NOT NULL DEFAULT 1")
                addColumnIfMissing(db, "settings", "enableDayNightCycle", "INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): SharkDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SharkDatabase::class.java,
                    "shark_online.db"
                )
                    .addMigrations(
                        MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                        MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
