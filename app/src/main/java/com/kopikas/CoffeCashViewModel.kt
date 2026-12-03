package com.kopikas

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PengeluaranItem(
    val id: Long = System.currentTimeMillis(),
    val waktu: String,
    val keterangan: String,
    val kategori: String,
    val nominal: Int
)

data class KopiKasUiState(
    val daftarMenu: List<MenuItem> = emptyList(),
    val mejaAktif: String? = null,
    val keranjangPerMeja: Map<String, List<CartItem>> = emptyMap(),
    val daftarTransaksi: List<Transaksi> = emptyList(),
    val daftarPengeluaran: List<PengeluaranItem> = emptyList(),
    val isLoadingApi: Boolean = false,
    val pesanApi: String? = null,
    // Preferensi Pengguna
    val isDarkMode: Boolean = false,
    val namaKafe: String = "KopiKas",
    val alamatKafe: String = "Meulaboh • Specialty Coffee",
    val namaKasir: String = "Kasir 1",
    val pesanStruk: String = "Terima kasih telah berkunjung!",
    val tampilkanNominalCepat: Boolean = true
) {
    val keranjang: List<CartItem>
        get() = mejaAktif?.let { keranjangPerMeja[it] } ?: emptyList()

    val totalItemKeranjang: Int
        get() = keranjangPerMeja.values.sumOf { list -> list.sumOf { it.jumlah } }

    val totalHargaKeranjang: Int
        get() = keranjang.sumOf { it.subtotal }

    val mejaTerisi: List<String>
        get() = DAFTAR_MEJA.filter { (keranjangPerMeja[it]?.isNotEmpty()) == true }
}

class CoffeCashViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = KopiKasDatabase.getDatabase(application).kopiKasDao()
    private val prefsKeuangan = application.getSharedPreferences("kopikas_keuangan", Context.MODE_PRIVATE)
    private val prefsUser = application.getSharedPreferences("kopikas_settings", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _uiState = MutableStateFlow(KopiKasUiState())
    val uiState: StateFlow<KopiKasUiState> = _uiState.asStateFlow()

    private var sudahCekDataAwal = false

    init {
        muatPreferensiPengguna()
        muatPengeluaranTersimpan()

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

    // --- KELOLA PREFERENSI PENGGUNA ---
    private fun muatPreferensiPengguna() {
        _uiState.update {
            it.copy(
                isDarkMode = prefsUser.getBoolean("is_dark_mode", false),
                namaKafe = prefsUser.getString("nama_kafe", "KopiKas") ?: "KopiKas",
                alamatKafe = prefsUser.getString("alamat_kafe", "Meulaboh • Specialty Coffee")
                    ?: "Meulaboh • Specialty Coffee",
                namaKasir = prefsUser.getString("nama_kasir", "Kasir 1") ?: "Kasir 1",
                pesanStruk = prefsUser.getString("pesan_struk", "Terima kasih telah berkunjung!")
                    ?: "Terima kasih telah berkunjung!",
                tampilkanNominalCepat = prefsUser.getBoolean("tampilkan_nominal_cepat", true)
            )
        }
    }

    fun ubahDarkMode(aktif: Boolean) {
        prefsUser.edit().putBoolean("is_dark_mode", aktif).apply()
        _uiState.update { it.copy(isDarkMode = aktif) }
    }

    fun ubahTampilkanNominalCepat(aktif: Boolean) {
        prefsUser.edit().putBoolean("tampilkan_nominal_cepat", aktif).apply()
        _uiState.update { it.copy(tampilkanNominalCepat = aktif) }
    }

    fun simpanPreferensiKafe(
        namaKafe: String,
        alamatKafe: String,
        namaKasir: String,
        pesanStruk: String
    ) {
        val namaBersih = namaKafe.trim().ifBlank { "KopiKas" }
        val alamatBersih = alamatKafe.trim().ifBlank { "Meulaboh • Specialty Coffee" }
        val kasirBersih = namaKasir.trim().ifBlank { "Kasir 1" }
        val pesanBersih = pesanStruk.trim().ifBlank { "Terima kasih telah berkunjung!" }

        prefsUser.edit()
            .putString("nama_kafe", namaBersih)
            .putString("alamat_kafe", alamatBersih)
            .putString("nama_kasir", kasirBersih)
            .putString("pesan_struk", pesanBersih)
            .apply()

        _uiState.update {
            it.copy(
                namaKafe = namaBersih,
                alamatKafe = alamatBersih,
                namaKasir = kasirBersih,
                pesanStruk = pesanBersih
            )
        }
    }

    fun resetPreferensiBawaan() {
        prefsUser.edit()
            .putBoolean("is_dark_mode", false)
            .putString("nama_kafe", "KopiKas")
            .putString("alamat_kafe", "Meulaboh • Specialty Coffee")
            .putString("nama_kasir", "Kasir 1")
            .putString("pesan_struk", "Terima kasih telah berkunjung!")
            .putBoolean("tampilkan_nominal_cepat", true)
            .apply()

        _uiState.update {
            it.copy(
                isDarkMode = false,
                namaKafe = "KopiKas",
                alamatKafe = "Meulaboh • Specialty Coffee",
                namaKasir = "Kasir 1",
                pesanStruk = "Terima kasih telah berkunjung!",
                tampilkanNominalCepat = true
            )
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

    // --- KELOLA PENGELUARAN / MODAL OPERASIONAL ---
    private fun muatPengeluaranTersimpan() {
        val json = prefsKeuangan.getString("list_pengeluaran", null) ?: return
        try {
            val tipe = object : TypeToken<List<PengeluaranItem>>() {}.type
            val hasil: List<PengeluaranItem> = gson.fromJson(json, tipe) ?: emptyList()
            _uiState.update { it.copy(daftarPengeluaran = hasil) }
        } catch (_: Exception) {
        }
    }

    private fun simpanPengeluaranKePrefs(list: List<PengeluaranItem>) {
        prefsKeuangan.edit().putString("list_pengeluaran", gson.toJson(list)).apply()
    }

    fun tambahPengeluaran(keterangan: String, kategori: String, nominal: Int) {
        if (keterangan.isBlank() || nominal <= 0) return
        val formatWaktu = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        val itemBaru = PengeluaranItem(
            id = System.currentTimeMillis(),
            waktu = formatWaktu.format(Date()),
            keterangan = keterangan.trim(),
            kategori = kategori,
            nominal = nominal
        )
        _uiState.update { state ->
            val listBaru = listOf(itemBaru) + state.daftarPengeluaran
            simpanPengeluaranKePrefs(listBaru)
            state.copy(daftarPengeluaran = listBaru)
        }
    }

    fun hapusPengeluaran(item: PengeluaranItem) {
        _uiState.update { state ->
            val listBaru = state.daftarPengeluaran.filterNot { it.id == item.id }
            simpanPengeluaranKePrefs(listBaru)
            state.copy(daftarPengeluaran = listBaru)
        }
    }

    // --- PILIH ATAU KEMBALI KE DAFTAR MEJA ---
    fun pilihMeja(meja: String?) {
        _uiState.update { it.copy(mejaAktif = meja) }
    }

    // --- FITUR KASIR & KERANJANG PER MEJA ---
    fun tambahKeKeranjang(menu: MenuItem, suhu: String, ukuran: String) {
        _uiState.update { state ->
            val meja = state.mejaAktif ?: return@update state
            val listLama = (state.keranjangPerMeja[meja] ?: emptyList()).toMutableList()
            val indexSama = listLama.indexOfFirst {
                it.menu.id == menu.id && it.suhu == suhu && it.ukuran == ukuran
            }
            if (indexSama >= 0) {
                val itemLama = listLama[indexSama]
                listLama[indexSama] = itemLama.copy(jumlah = itemLama.jumlah + 1)
            } else {
                listLama.add(CartItem(menu = menu, suhu = suhu, ukuran = ukuran, jumlah = 1))
            }
            val mapBaru = state.keranjangPerMeja.toMutableMap()
            mapBaru[meja] = listLama
            state.copy(keranjangPerMeja = mapBaru)
        }
    }

    fun ubahJumlah(item: CartItem, perubahan: Int) {
        _uiState.update { state ->
            val meja = state.mejaAktif ?: return@update state
            val listLama = state.keranjangPerMeja[meja] ?: emptyList()
            val listBaru = listLama.mapNotNull {
                if (it == item) {
                    val jumlahBaru = it.jumlah + perubahan
                    if (jumlahBaru > 0) it.copy(jumlah = jumlahBaru) else null
                } else {
                    it
                }
            }
            val mapBaru = state.keranjangPerMeja.toMutableMap()
            if (listBaru.isEmpty()) {
                mapBaru.remove(meja)
            } else {
                mapBaru[meja] = listBaru
            }
            state.copy(keranjangPerMeja = mapBaru)
        }
    }

    fun kosongkanKeranjang() {
        _uiState.update { state ->
            val meja = state.mejaAktif ?: return@update state
            val mapBaru = state.keranjangPerMeja.toMutableMap()
            mapBaru.remove(meja)
            state.copy(keranjangPerMeja = mapBaru)
        }
    }

    // --- SIMPAN TRANSAKSI MEJA AKTIF KE ROOM ---
    fun prosesPembayaran(
        uangTunai: Int,
        metodePembayaran: String = "Tunai",
        buktiFotoBase64: String? = null
    ) {
        val stateSaatIni = _uiState.value
        val mejaDibayar = stateSaatIni.mejaAktif ?: return
        val pesananMeja = stateSaatIni.keranjang
        val total = stateSaatIni.totalHargaKeranjang

        if (pesananMeja.isEmpty()) return
        if (metodePembayaran == "Tunai" && uangTunai < total) return
        if (metodePembayaran != "Tunai" && buktiFotoBase64.isNullOrBlank()) return

        val nominalBayar = if (metodePembayaran == "Tunai") uangTunai else total
        val kembalianBayar = if (metodePembayaran == "Tunai") uangTunai - total else 0

        val formatWaktu = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        val waktuSekarang = formatWaktu.format(Date())

        val detailPesanan = pesananMeja.joinToString("\n") { item ->
            val variasi = if (item.suhu == "-") item.ukuran else "${item.suhu}, ${item.ukuran}"
            "${item.jumlah}x ${item.menu.nama} ($variasi) - ${formatRupiah(item.subtotal)}"
        }

        val transaksiBaru = Transaksi(
            waktu = waktuSekarang,
            rincianItem = "[$mejaDibayar • $metodePembayaran • Kasir: ${stateSaatIni.namaKasir}]\n$detailPesanan",
            totalHarga = total,
            uangTunai = nominalBayar,
            kembalian = kembalianBayar,
            metodePembayaran = metodePembayaran,
            buktiFotoBase64 = buktiFotoBase64
        )

        viewModelScope.launch {
            dao.insertTransaction(transaksiBaru)
            _uiState.update { state ->
                val mapBaru = state.keranjangPerMeja.toMutableMap()
                mapBaru.remove(mejaDibayar)
                state.copy(
                    keranjangPerMeja = mapBaru,
                    mejaAktif = null
                )
            }
        }
    }

    // --- CRUD MENU ADMIN DI ROOM ---
    fun tambahMenu(nama: String, kategori: String, harga: Int, imagePath: String? = null) {
        viewModelScope.launch {
            dao.insertMenu(
                MenuItem(
                    nama = nama,
                    kategori = kategori,
                    harga = harga,
                    imagePath = imagePath
                )
            )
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
                val daftarDariServer = RetrofitClient.api.getMenuKafe()
                val namaMenuSudahAda = _uiState.value.daftarMenu
                    .map { it.nama.lowercase() }
                    .toMutableSet()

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

fun bitmapKeBase64(bitmap: android.graphics.Bitmap): String {
    val stream = java.io.ByteArrayOutputStream()
    bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, stream)
    val bytes = stream.toByteArray()
    return android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
}

fun base64KeBitmap(base64Str: String?): android.graphics.Bitmap? {
    if (base64Str.isNullOrBlank()) return null
    return try {
        val bytes = android.util.Base64.decode(base64Str, android.util.Base64.DEFAULT)
        android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}