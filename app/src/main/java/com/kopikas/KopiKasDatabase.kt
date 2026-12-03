package com.kopikas

import android.content.Context
import androidx.compose.ui.tooling.preview.Preview
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MenuItem::class, Transaksi::class], version = 2, exportSchema = false)
abstract class KopiKasDatabase : RoomDatabase() {
    abstract fun kopiKasDao(): KopiKasDao

    companion object {
        @Volatile
        private var INSTANCE: KopiKasDatabase? = null

        fun getDatabase(context: Context): KopiKasDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KopiKasDatabase::class.java,
                    "kopikas_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}