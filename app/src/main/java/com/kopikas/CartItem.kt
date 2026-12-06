package com.kopikas

data class CartItem(
    val menu: MenuItem,
    val suhu: String,
    val ukuran: String,
    val jumlah: Int
) {
    companion object {
        const val SUHU_HOT = "Hot"
        const val SUHU_ICE = "Ice"
        const val UKURAN_REGULAR = "Regular"
        const val UKURAN_LARGE = "Large"
        const val TAMBAHAN_HARGA_LARGE = 3000
    }

    val hargaSatuan: Int
        get() = menu.harga +
                if (ukuran == UKURAN_LARGE) TAMBAHAN_HARGA_LARGE else 0

    val subtotal: Int
        get() = hargaSatuan * jumlah
}