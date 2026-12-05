package com.kopikas

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

@Entity(tableName = MenuItem.TABLE_NAME)
data class MenuItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nama: String,
    val kategori: String,
    val harga: Int,
    val imagePath: String? = null
) {
    companion object {
        const val TABLE_NAME = "menus"
    }
}

val KATEGORI_MENU = listOf(
    "Coffee",
    "Non-Coffee",
    "Squash",
    "Makanan Utama",
    "Camilan",
    "Dessert & Pastry"
)

val FILTER_KATEGORI = listOf("Semua") + KATEGORI_MENU

val DAFTAR_MEJA = List(10) { index -> "Meja ${index + 1}" } + "Take Away"

private val rupiahFormatter: NumberFormat by lazy {
    NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
}

fun formatRupiah(nominal: Int): String = formatRupiah(nominal.toLong())

fun formatRupiah(nominal: Long): String {
    val prefix = if (nominal < 0) "- Rp " else "Rp "
    return "$prefix${rupiahFormatter.format(abs(nominal))}"
}
