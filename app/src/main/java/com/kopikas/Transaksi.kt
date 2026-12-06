package com.kopikas

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = Transaksi.TABLE_NAME)
data class Transaksi(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val waktu: String,
    val rincianItem: String,
    val totalHarga: Int,
    val uangTunai: Int,
    val kembalian: Int,
    val metodePembayaran: String = DEFAULT_METODE_PEMBAYARAN,
    val buktiFotoBase64: String? = null
) {
    companion object {
        const val TABLE_NAME = "transactions"
        const val DEFAULT_METODE_PEMBAYARAN = "Tunai"
    }
}
