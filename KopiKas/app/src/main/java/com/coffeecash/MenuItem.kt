package com.coffeecash

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale

@Entity(tableName = "menus")
data class MenuItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nama: String,
    val kategori: String,
    val harga: Int
)

val KATEGORI_MENU = listOf(
    "Coffee",
    "Non-Coffee",
    "Squash",
    "Makanan Utama",
    "Camilan",
    "Dessert & Pastry"
)

val FILTER_KATEGORI = listOf("Semua") + KATEGORI_MENU

val DAFTAR_MEJA = listOf(
    "Meja 1",
    "Meja 2",
    "Meja 3",
    "Meja 4",
    "Meja 5",
    "Meja 6",
    "Meja 7",
    "Meja 8",
    "Take Away"
)

fun formatRupiah(nominal: Int): String {
    val format = NumberFormat.getNumberInstance(Locale("in", "ID"))
    return "Rp ${format.format(nominal)}"
}