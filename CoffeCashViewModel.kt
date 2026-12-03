package com.coffeecash

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class KopiKasUiState(
    val daftarMenu: List<MenuItem> = emptyList(),
    val keranjang: List<CartItem> = emptyList(),
    val daftarTransaksi: List<Transaksi> = emptyList(),
    val isLoadingApi: Boolean = false,
    val pesanApi: String? = null
) {
    val totalItemKeranjang: Int
        get() = keranjang.sumOf { it.jumlah }

    val totalHargaKeranjang: Int
        get() = keranjang.sumOf { it.subtotal }
}

class CoffeCashViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = KopiKasDatabase.getDatabase(application).kopiKasDao()

    private val _uiState = MutableStateFlow(KopiKasUiState())
    val uiState: StateFlow<KopiKasUiState> = _uiState.asStateFlow()

    private var sudahCekDataAwal = false

    init {
        viewModelScope.launch {
            dao.getAllMenus().collect { menus ->
                if (menus.isEmpty() && !sudahCekDataAwal) {
                    sudahCekDataAwal = true
                    isiMenuAwal()
                } else {
                    sudahCekDataAwal = true
                    _uiState.update { it.copy(daftarMenu = menus) }
                }
            }
        }

        viewModelScope.launch {
            dao.getAllTransactions().collect { transaksi ->
                _uiState.update { it.copy(daftarTransaksi = transaksi) }
            }
        }
    }

    private suspend fun isiMenuAwal() {
        val menuDefault = listOf(
            MenuItem(nama = "Kopi Susu Gula Aren", kategori = "Coffee", harga = 18000),
            MenuItem(nama = "Americano", kategori = "Coffee", harga = 15000),
            MenuItem(nama = "Caramel Macchiato", kategori = "Coffee", harga = 23000),
            MenuItem(nama = "Matcha Latte", kategori = "Non-Coffee", harga = 20000),
            MenuItem(nama = "Red Velvet", kategori = "Non-Coffee", harga = 19000),
            MenuItem(nama = "Lemon Mint Squash", kategori = "Squash", harga = 17000),
            MenuItem(nama = "Lychee Berry Squash", kategori = "Squash", harga = 18000),
            MenuItem(nama = "Nasi Ayam Teriyaki", kategori = "Makanan Utama", harga = 28000),
            MenuItem(nama = "Kentang Goreng", kategori = "Camilan", harga = 15000),
            MenuItem(nama = "Croissant Butter", kategori = "Dessert & Pastry", harga = 16000)
        )
        menuDefault.forEach { dao.insertMenu(it) }
    }

    // --- FITUR KASIR & KERANJANG ---
    fun tambahKeKeranjang(menu: MenuItem, suhu: String, ukuran: String) {
        _uiState.update { state ->
            val listLama = state.keranjang.toMutableList()
            val indexSama = listLama.indexOfFirst {
                it.menu.id == menu.id && it.suhu == suhu && it.ukuran == ukuran
            }
            if (indexSama >= 0) {
                val itemLama = listLama[indexSama]
                listLama[indexSama] = itemLama.copy(jumlah = itemLama.jumlah + 1)
            } else {
                listLama.add(CartItem(menu = menu, suhu = suhu, ukuran = ukuran, jumlah = 1))
            }
            state.copy(keranjang = listLama)
        }
    }

    fun ubahJumlah(item: CartItem, perubahan: Int) {
        _uiState.update { state ->
            val listBaru = state.keranjang.mapNotNull {
                if (it == item) {
                    val jumlahBaru = it.jumlah + perubahan
                    if (jumlahBaru > 0) it.copy(jumlah = jumlahBaru) else null
                } else {
                    it
                }
            }
            state.copy(keranjang = listBaru)
        }
    }

    fun kosongkanKeranjang() {
        _uiState.update { it.copy(keranjang = emptyList()) }
    }

    // --- SIMPAN TRANSAKSI KE ROOM ---
    fun prosesPembayaran(uangTunai: Int) {
        val stateSaatIni = _uiState.value
        val total = stateSaatIni.totalHargaKeranjang
        if (stateSaatIni.keranjang.isEmpty() || uangTunai < total) return

        val formatWaktu = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        val waktuSekarang = formatWaktu.format(Date())

        val ringkasan = stateSaatIni.keranjang.joinToString("\n") { item ->
            val variasi = if (item.suhu == "-") item.ukuran else "${item.suhu}, ${item.ukuran}"
            "${item.jumlah}x ${item.menu.nama} ($variasi) - ${formatRupiah(item.subtotal)}"
        }

        val transaksiBaru = Transaksi(
            waktu = waktuSekarang,
            rincianItem = ringkasan,
            totalHarga = total,
            uangTunai = uangTunai,
            kembalian = uangTunai - total
        )

        viewModelScope.launch {
            dao.insertTransaction(transaksiBaru)
            _uiState.update { it.copy(keranjang = emptyList()) }
        }
    }

    // --- CRUD MENU ADMIN DI ROOM ---
    fun tambahMenu(nama: String, kategori: String, harga: Int) {
        viewModelScope.launch {
            dao.insertMenu(MenuItem(nama = nama, kategori = kategori, harga = harga))
        }
    }

    fun ubahMenu(menuDiubah: MenuItem) {
        viewModelScope.launch {
            dao.updateMenu(menuDiubah)
        }
    }

    fun hapusMenu(menuDihapus: MenuItem) {
        viewModelScope.launch {
            dao.deleteMenu(menuDihapus)
        }
    }

    // --- TARIK DATA MENU DARI REST API GITHUB GIST KE ROOM ---
    fun sinkronkanMenuOnline() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApi = true, pesanApi = null) }
            try {
                // 1. Ambil daftar menu dari GitHub Gist lewat Retrofit
                val daftarDariServer = RetrofitClient.api.getMenuKafe()

                // 2. Catat nama menu yang sudah ada di HP agar tidak ganda
                val namaMenuSudahAda = _uiState.value.daftarMenu
                    .map { it.nama.lowercase() }
                    .toMutableSet()

                // 3. Saring hanya menu yang benar-benar baru
                val menuBaru = daftarDariServer
                    .filter { it.nama.isNotBlank() && it.nama.lowercase() !in namaMenuSudahAda }
                    .map { item ->
                        namaMenuSudahAda.add(item.nama.lowercase())
                        MenuItem(
                            nama = item.nama,
                            kategori = item.kategori,
                            harga = item.harga
                        )
                    }

                // 4. Simpan ke Room Database lokal
                menuBaru.forEach { dao.insertMenu(it) }

                val info = if (menuBaru.isNotEmpty()) {
                    "Berhasil mengimpor ${menuBaru.size} menu kafe baru dari server ke Room Database!"
                } else {
                    "Semua menu dari server kafe sudah tersimpan di database."
                }
                _uiState.update { it.copy(isLoadingApi = false, pesanApi = info) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingApi = false,
                        pesanApi = "Gagal terhubung (${e.javaClass.simpleName}): ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun hapusPesanApi() {
        _uiState.update { it.copy(pesanApi = null) }
    }
}