package com.kopikas

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MenuItem::class, Transaksi::class],
    version = KopiKasDatabase.DATABASE_VERSION,
    exportSchema = false
)
abstract class KopiKasDatabase : RoomDatabase() {
    abstract fun kopiKasDao(): KopiKasDao

    companion object {
        const val DATABASE_VERSION = 3
        private const val DATABASE_NAME = "kopikas_database"

        @Volatile
        private var INSTANCE: KopiKasDatabase? = null

        fun getDatabase(context: Context): KopiKasDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KopiKasDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
