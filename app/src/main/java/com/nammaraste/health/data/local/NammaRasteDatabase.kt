package com.nammaraste.health.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nammaraste.health.data.local.dao.DamageReportDao
import com.nammaraste.health.data.local.dao.RoadDao
import com.nammaraste.health.data.local.entity.DamageReport
import com.nammaraste.health.data.local.entity.Road

@Database(
    entities = [Road::class, DamageReport::class],
    version = 5,
    exportSchema = false
)
abstract class NammaRasteDatabase : RoomDatabase() {

    abstract fun roadDao(): RoadDao
    abstract fun damageReportDao(): DamageReportDao

    companion object {

        @Volatile
        private var INSTANCE: NammaRasteDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE damage_reports ADD COLUMN isResolved INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // hash reconciliation only
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE roads ADD COLUMN hobli TEXT NOT NULL DEFAULT ''"
                )
                database.execSQL(
                    "ALTER TABLE roads ADD COLUMN pincode TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE roads ADD COLUMN isActive INTEGER NOT NULL DEFAULT 1"
                )
            }
        }

        fun getDatabase(context: Context): NammaRasteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NammaRasteDatabase::class.java,
                    "namma_raste_db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5
                    )
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}