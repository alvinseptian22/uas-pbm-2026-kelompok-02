package com.kopikas

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class StrukPembayaran(
    val namaMeja: String,
    val waktu: String,
    val metodePembayaran: String,
    val daftarItem: List<CartItem>,
    val totalTagihan: Int,
    val uangTunai: Int,
    val kembalian: Int,
    val fotoBukti: Bitmap?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(viewModel: KopiKasViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var metodePembayaran by remember { mutableStateOf("Tunai") }
    var uangTunaiInput by remember { mutableStateOf("") }
    var fotoBuktiBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var strukTerakhir by remember { mutableStateOf<StrukPembayaran?>(null) }

    val daftarMetode = listOf("Tunai", "Transfer", "QRIS")

    // Launcher Kamera untuk mengambil foto bukti Transfer / QRIS
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmapHasil ->
        if (bitmapHasil != null) {
            fotoBuktiBitmap = bitmapHasil
        }
    }

    // Launcher Izin Kamera
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        if (diizinkan) {
            cameraLauncher.launch(null)
        }
    }

    fun bukaKameraBukti() {
        val sudahIzin = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (sudahIzin) {
            cameraLauncher.launch(null)
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val mejaTerpilih = uiState.mejaAktif
    val totalBelanja = uiState.totalHargaKeranjang
    val uangTunaiAngka = uangTunaiInput.toIntOrNull() ?: 0
    val siapBayar = if (metodePembayaran == "Tunai") {
        totalBelanja > 0 && uangTunaiAngka >= totalBelanja
    } else {
        totalBelanja > 0 && fotoBuktiBitmap != null
    }

    // Bottom Sheet Struk Pembayaran
    strukTerakhir?.let { struk ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { strukTerakhir = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2E7D32).copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = uiState.namaKafe,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = uiState.alamatKafe,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "${struk.namaMeja} • ${struk.metodePembayaran} • ${struk.waktu}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    struk.daftarItem.forEach { item ->
                        val variasi = if (item.suhu == "-") item.ukuran else "${item.suhu}, ${item.ukuran}"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.jumlah}x ${item.menu.nama} ($variasi)",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = formatRupiah(item.subtotal),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Tagihan", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = formatRupiah(struk.totalTagihan),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Metode / Dibayar", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${struk.metodePembayaran} (${formatRupiah(struk.uangTunai)})",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (struk.metodePembayaran == "Tunai") {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "KEMBALIAN",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatRupiah(struk.kembalian),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Tampilkan Thumbnail Bukti Foto Transfer / QRIS pada Struk
                struk.fotoBukti?.let { bmp ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Bukti ${struk.metodePembayaran} Tersimpan:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Bukti Pembayaran",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.pesanStruk,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { strukTerakhir = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Selesai")
                }
            }
        }
    }

    // Jika belum memilih meja yang membayar -> tampilkan daftar meja aktif
    if (mejaTerpilih == null || uiState.keranjang.isEmpty()) {
        val daftarMejaAktif = uiState.mejaTerisi

        if (daftarMejaAktif.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Belum Ada Tagihan Aktif",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pilih meja dan catat pesanan di tab Kasir terlebih dahulu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Pilih Meja yang Akan Membayar",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ketuk nomor meja yang disebutkan pelanggan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(daftarMejaAktif) { meja ->
                    val pesanan = uiState.keranjangPerMeja[meja] ?: emptyList()
                    val totalItem = pesanan.sumOf { it.jumlah }
                    val totalTagihan = pesanan.sumOf { it.subtotal }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.pilihMeja(meja)
                                uangTunaiInput = ""
                                fotoBuktiBitmap = null
                                metodePembayaran = "Tunai"
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TableRestaurant,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column {
                                    Text(
                                        text = meja,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$totalItem Item • ${formatRupiah(totalTagihan)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Bayar Meja Ini",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
        return
    }

    // Halaman Rincian Tagihan & Metode Pembayaran (Tunai / Transfer / QRIS)
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.pilihMeja(null) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Pilih Meja Lain"
                    )
                }
                Text(
                    text = "Tagihan $mejaTerpilih",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(onClick = { viewModel.kosongkanKeranjang() }) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hapus")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(uiState.keranjang) { item ->
                val variasi = if (item.suhu == "-") item.ukuran else "${item.suhu} • ${item.ukuran}"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.menu.nama,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = variasi,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatRupiah(item.subtotal),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.ubahJumlah(item, -1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Kurangi")
                            }
                            Text(
                                text = "${item.jumlah}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { viewModel.ubahJumlah(item, 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Tambah")
                            }
                        }
                    }
                }
            }
        }

        Surface(
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total $mejaTerpilih",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = formatRupiah(totalBelanja),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Pilihan Metode Pembayaran: Tunai / Transfer / QRIS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    daftarMetode.forEach { metode ->
                        FilterChip(
                            selected = metodePembayaran == metode,
                            onClick = { metodePembayaran = metode },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (metode == "Tunai") Icons.Rounded.Payments else Icons.Rounded.QrCode2,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(metode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (metodePembayaran == "Tunai") {
                    if (uiState.tampilkanNominalCepat) {
                        val pilihanNominal = listOf(totalBelanja, 20000, 50000, 100000)
                            .filter { it >= totalBelanja }
                            .distinct()

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(pilihanNominal) { nominal ->
                                val labelNominal = if (nominal == totalBelanja) {
                                    "Uang Pas"
                                } else {
                                    formatRupiah(nominal)
                                }
                                FilterChip(
                                    selected = uangTunaiAngka == nominal,
                                    onClick = { uangTunaiInput = nominal.toString() },
                                    label = { Text(labelNominal) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = uangTunaiInput,
                        onValueChange = { uangTunaiInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Uang Tunai Diterima (Rp)") },
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // Mode Transfer atau QRIS -> Wajib Foto Bukti Pembayaran lewat Kamera
                    if (fotoBuktiBitmap != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                bitmap = fotoBuktiBitmap!!.asImageBitmap(),
                                contentDescription = "Pratinjau Bukti",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bukti $metodePembayaran Siap",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                                Text(
                                    text = "Foto akan disimpan ke database & laporan keuangan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            OutlinedButton(onClick = { bukaKameraBukti() }) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ulang")
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { bukaKameraBukti() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Foto Bukti $metodePembayaran")
                        }
                    }
                }

                Button(
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E7D32),
                        contentColor = Color.White
                    ),
                    onClick = {
                        val waktuSekarang = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                            .format(Date())

                        val nominalBayar = if (metodePembayaran == "Tunai") uangTunaiAngka else totalBelanja
                        val kembalianBayar = if (metodePembayaran == "Tunai") uangTunaiAngka - totalBelanja else 0
                        val fotoBase64 = if (metodePembayaran != "Tunai" && fotoBuktiBitmap != null) {
                            bitmapKeBase64(fotoBuktiBitmap!!)
                        } else {
                            null
                        }

                        strukTerakhir = StrukPembayaran(
                            namaMeja = mejaTerpilih,
                            waktu = waktuSekarang,
                            metodePembayaran = metodePembayaran,
                            daftarItem = uiState.keranjang.toList(),
                            totalTagihan = totalBelanja,
                            uangTunai = nominalBayar,
                            kembalian = kembalianBayar,
                            fotoBukti = fotoBuktiBitmap
                        )

                        viewModel.prosesPembayaran(
                            uangTunai = nominalBayar,
                            metodePembayaran = metodePembayaran,
                            buktiFotoBase64 = fotoBase64
                        )
                        uangTunaiInput = ""
                        fotoBuktiBitmap = null
                    },
                    enabled = siapBayar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = when {
                            metodePembayaran == "Tunai" && (uangTunaiInput.isEmpty() || siapBayar) ->
                                "Bayar"
                            metodePembayaran == "Tunai" ->
                                "Uang Kurang"
                            siapBayar ->
                                "Konfirmasi Pembayaran"
                            else ->
                                "Foto Bukti"
                        }
                    )
                }
                if (siapBayar) {
                    Text(
                        text = "Pembayaran siap diproses.",
                        color = Color(0xFF2E7D32),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
