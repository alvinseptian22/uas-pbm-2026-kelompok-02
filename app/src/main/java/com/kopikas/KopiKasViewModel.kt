package com.kopikas

import android.app.Application
import android.content.Context
import androidx.core.content.edit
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
    val isDarkMode: Boolean = false,
    val namaKafe: String = "",
    val alamatKafe: String = "",
    val namaKasir: String = "",
    val pesanStruk: String = "",
    val tampilkanNominalCepat: Boolean = true
) {
    val keranjang: List<CartItem>
        get() = mejaAktif?.let { keranjangPerMeja[it] }.orEmpty()

    val totalItemKeranjang: Int
        get() = keranjangPerMeja.values.sumOf { list -> list.sumOf { it.jumlah } }

    val totalHargaKeranjang: Int
        get() = keranjang.sumOf { it.subtotal }

    val mejaTerisi: List<String>
        get() = DAFTAR_MEJA.filter { keranjangPerMeja[it]?.isNotEmpty() == true }
}

class KopiKasViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val PREFS_KEUANGAN = "kopikas_keuangan"
        private const val PREFS_SETTINGS = "kopikas_settings"

        private const val KEY_LIST_PENGELUARAN = "list_pengeluaran"
        private const val KEY_DARK_MODE = "is_dark_mode"
        private const val KEY_NAMA_KAFE = "nama_kafe"
        private const val KEY_ALAMAT_KAFE = "alamat_kafe"
        private const val KEY_NAMA_KASIR = "nama_kasir"
        private const val KEY_PESAN_STRUK = "pesan_struk"
        private const val KEY_NOMINAL_CEPAT = "tampilkan_nominal_cepat"
    }

    private val appContext = application.applicationContext
    private val dao = KopiKasDatabase.getDatabase(application).kopiKasDao()
    private val prefsKeuangan = application.getSharedPreferences(PREFS_KEUANGAN, Context.MODE_PRIVATE)
    private val prefsUser = application.getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE)
    private val gson = Gson()

    private val defaultNamaKafe = appContext.getString(R.string.default_cafe_name)
    private val defaultAlamatKafe = appContext.getString(R.string.default_cafe_address)
    private val defaultNamaKasir = appContext.getString(R.string.default_cashier_name)
    private val defaultPesanStruk = appContext.getString(R.string.default_receipt_message)

    private val _uiState = MutableStateFlow(
        KopiKasUiState(
            namaKafe = defaultNamaKafe,
            alamatKafe = defaultAlamatKafe,
            namaKasir = defaultNamaKasir,
            pesanStruk = defaultPesanStruk
        )
    )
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
                isDarkMode = prefsUser.getBoolean(KEY_DARK_MODE, false),
                namaKafe = prefsUser.getString(KEY_NAMA_KAFE, defaultNamaKafe) ?: defaultNamaKafe,
                alamatKafe = prefsUser.getString(KEY_ALAMAT_KAFE, defaultAlamatKafe) ?: defaultAlamatKafe,
                namaKasir = prefsUser.getString(KEY_NAMA_KASIR, defaultNamaKasir) ?: defaultNamaKasir,
                pesanStruk = prefsUser.getString(KEY_PESAN_STRUK, defaultPesanStruk) ?: defaultPesanStruk,
                tampilkanNominalCepat = prefsUser.getBoolean(KEY_NOMINAL_CEPAT, true)
            )
        }
    }

    fun ubahDarkMode(aktif: Boolean) {
        prefsUser.edit { putBoolean(KEY_DARK_MODE, aktif) }
        _uiState.update { it.copy(isDarkMode = aktif) }
    }

    fun ubahTampilkanNominalCepat(aktif: Boolean) {
        prefsUser.edit { putBoolean(KEY_NOMINAL_CEPAT, aktif) }
        _uiState.update { it.copy(tampilkanNominalCepat = aktif) }
    }

    fun simpanPreferensiKafe(
        namaKafe: String,
        alamatKafe: String,
        namaKasir: String,
        pesanStruk: String
    ) {
        val namaBersih = namaKafe.trim().ifBlank { defaultNamaKafe }
        val alamatBersih = alamatKafe.trim().ifBlank { defaultAlamatKafe }
        val kasirBersih = namaKasir.trim().ifBlank { defaultNamaKasir }
        val pesanBersih = pesanStruk.trim().ifBlank { defaultPesanStruk }

        prefsUser.edit {
            putString(KEY_NAMA_KAFE, namaBersih)
            putString(KEY_ALAMAT_KAFE, alamatBersih)
            putString(KEY_NAMA_KASIR, kasirBersih)
            putString(KEY_PESAN_STRUK, pesanBersih)
        }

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
        prefsUser.edit {
            putBoolean(KEY_DARK_MODE, false)
            putString(KEY_NAMA_KAFE, defaultNamaKafe)
            putString(KEY_ALAMAT_KAFE, defaultAlamatKafe)
            putString(KEY_NAMA_KASIR, defaultNamaKasir)
            putString(KEY_PESAN_STRUK, defaultPesanStruk)
            putBoolean(KEY_NOMINAL_CEPAT, true)
        }

        _uiState.update {
            it.copy(
                isDarkMode = false,
                namaKafe = defaultNamaKafe,
                alamatKafe = defaultAlamatKafe,
                namaKasir = defaultNamaKasir,
                pesanStruk = defaultPesanStruk,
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
        dao.insertAllMenus(menuDefault)
    }

    // --- KELOLA PENGELUARAN / MODAL OPERASIONAL ---
    private fun muatPengeluaranTersimpan() {
        val json = prefsKeuangan.getString(KEY_LIST_PENGELUARAN, null) ?: return
        try {
            val tipe = object : TypeToken<List<PengeluaranItem>>() {}.type
            val hasil: List<PengeluaranItem> = gson.fromJson(json, tipe) ?: emptyList()
            _uiState.update { it.copy(daftarPengeluaran = hasil) }
        } catch (_: Exception) {
        }
    }

    private fun simpanPengeluaranKePrefs(list: List<PengeluaranItem>) {
        prefsKeuangan.edit { putString(KEY_LIST_PENGELUARAN, gson.toJson(list)) }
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
            val listLama = state.keranjangPerMeja[meja].orEmpty().toMutableList()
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
            val listLama = state.keranjangPerMeja[meja].orEmpty()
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
        metodePembayaran: String = appContext.getString(R.string.pay_method_cash),
        buktiFotoBase64: String? = null
    ) {
        val stateSaatIni = _uiState.value
        val mejaDibayar = stateSaatIni.mejaAktif ?: return
        val pesananMeja = stateSaatIni.keranjang
        val total = stateSaatIni.totalHargaKeranjang

        val labelTunai = appContext.getString(R.string.pay_method_cash)
        val isTunai = metodePembayaran.equals(labelTunai, ignoreCase = true)

        if (pesananMeja.isEmpty()) return
        if (isTunai && uangTunai < total) return
        if (!isTunai && buktiFotoBase64.isNullOrBlank()) return

        val nominalBayar = if (isTunai) uangTunai else total
        val kembalianBayar = if (isTunai) (uangTunai - total).coerceAtLeast(0) else 0

        val formatWaktu = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        val waktuSekarang = formatWaktu.format(Date())

        val headerStruk = appContext.getString(
            R.string.receipt_meta_header,
            mejaDibayar,
            metodePembayaran,
            stateSaatIni.namaKasir
        )

        val detailPesanan = pesananMeja.joinToString("\n") { item ->
            val variasi = if (item.suhu == "-") item.ukuran else "${item.suhu}, ${item.ukuran}"
            appContext.getString(
                R.string.receipt_item_line,
                item.jumlah,
                item.menu.nama,
                variasi,
                formatRupiah(item.subtotal)
            )
        }

        val transaksiBaru = Transaksi(
            waktu = waktuSekarang,
            rincianItem = "$headerStruk\n$detailPesanan",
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
        if (nama.isBlank() || harga <= 0) return
        viewModelScope.launch {
            dao.insertMenu(
                MenuItem(
                    nama = nama.trim(),
                    kategori = kategori,
                    harga = harga,
                    imagePath = imagePath
                )
            )
        }
    }

    fun ubahMenu(menuDiubah: MenuItem) {
        if (menuDiubah.nama.isBlank() || menuDiubah.harga <= 0) return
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
                    .map { it.nama.trim().lowercase() }
                    .toMutableSet()

                val menuBaru = daftarDariServer
                    .filter {
                        it.nama.isNotBlank() &&
                                it.harga > 0 &&
                                it.nama.trim().lowercase() !in namaMenuSudahAda
                    }
                    .map { item ->
                        val namaBersih = item.nama.trim()
                        namaMenuSudahAda.add(namaBersih.lowercase())
                        MenuItem(
                            nama = namaBersih,
                            kategori = item.kategori.trim().ifBlank { KATEGORI_MENU.first() },
                            harga = item.harga
                        )
                    }

                if (menuBaru.isNotEmpty()) {
                    dao.insertAllMenus(menuBaru)
                }

                val info = if (menuBaru.isNotEmpty()) {
                    appContext.getString(R.string.api_sync_success_new, menuBaru.size)
                } else {
                    appContext.getString(R.string.api_sync_up_to_date)
                }
                _uiState.update { it.copy(isLoadingApi = false, pesanApi = info) }
            } catch (e: Exception) {
                val detailError = e.localizedMessage
                    ?: appContext.getString(R.string.api_error_unknown)
                _uiState.update {
                    it.copy(
                        isLoadingApi = false,
                        pesanApi = appContext.getString(
                            R.string.api_sync_failed,
                            e.javaClass.simpleName,
                            detailError
                        )
                    )
                }
            }
        }
    }

    fun hapusPesanApi() {
        _uiState.update { it.copy(pesanApi = null) }
    }
}