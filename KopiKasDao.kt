package com.coffeecash

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KopiKasDao {
    // --- PERINTAH TABEL MENU ---
    @Query("SELECT * FROM menus ORDER BY id ASC")
    fun getAllMenus(): Flow<List<MenuItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenu(menu: MenuItem)

    @Update
    suspend fun updateMenu(menu: MenuItem)

    @Delete
    suspend fun deleteMenu(menu: MenuItem)

    // --- PERINTAH TABEL TRANSAKSI ---
    @Query("SELECT * FROM transactions ORDER BY id DESC")
    fun getAllTransactions(): Flow<List<Transaksi>>

    @Insert
    suspend fun insertTransaction(transaksi: Transaksi)
}