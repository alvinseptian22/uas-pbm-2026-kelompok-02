package com.coffeecash

data class CartItem(
    val menu: MenuItem,
    val suhu: String,    // "Hot" atau "Ice"
    val ukuran: String,  // "Regular" atau "Large" (+Rp 3.000)
    val jumlah: Int
) {
    val hargaSatuan: Int
        get() = menu.harga + if (ukuran == "Large") 3000 else 0

    val subtotal: Int
        get() = hargaSatuan * jumlah
}