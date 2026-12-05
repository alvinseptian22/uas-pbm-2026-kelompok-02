package com.kopikas

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KopiKasDao {
    // --- OPERASI TABEL MENU ---
    @Query("SELECT * FROM menus ORDER BY id ASC")
    fun getAllMenus(): Flow<List<MenuItem>>

    @Query("SELECT COUNT(*) FROM menus")
    suspend fun getMenuCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenu(menu: MenuItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMenus(menus: List<MenuItem>)

    @Update
    suspend fun updateMenu(menu: MenuItem)

    @Delete
    suspend fun deleteMenu(menu: MenuItem)

    // --- OPERASI TABEL TRANSAKSI ---
    @Query("SELECT * FROM transactions ORDER BY id DESC")
    fun getAllTransactions(): Flow<List<Transaksi>>

    @Query("SELECT * FROM transactions WHERE id = :transaksiId LIMIT 1")
    fun getTransactionById(transaksiId: Int): Flow<Transaksi?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaksi: Transaksi)
}
