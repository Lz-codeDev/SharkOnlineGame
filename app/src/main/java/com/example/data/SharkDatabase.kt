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
    version = 4,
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

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE accounts ADD COLUMN displayName TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE accounts ADD COLUMN customTag TEXT NOT NULL DEFAULT ''")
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
                db.execSQL("ALTER TABLE accounts ADD COLUMN bannerUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE accounts ADD COLUMN bannerUnlocked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE accounts ADD COLUMN streakDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE accounts ADD COLUMN lastStreakClaimAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): SharkDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SharkDatabase::class.java,
                    "shark_online.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { INSTANCE = it }
            }
        }
    }
}
