package com.kopikas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PeriodeLaporan(val label: String) {
    HARIAN("Harian"),
    BULANAN("Bulanan"),
    TAHUNAN("Tahunan")
}

fun parseTanggalWaktu(waktuStr: String): Date {
    val localeId = Locale.forLanguageTag("id-ID")
    val formats = listOf(
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()),
        SimpleDateFormat("dd MMM yyyy, HH:mm", localeId),
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()),
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    )
    for (format in formats) {
        try {
            return format.parse(waktuStr) ?: continue
        } catch (_: Exception) {
        }
    }
    return Date()
}

fun formatKunciPeriode(date: Date, periode: PeriodeLaporan): String {
    val localeId = Locale.forLanguageTag("id-ID")
    return when (periode) {
        PeriodeLaporan.HARIAN -> SimpleDateFormat("dd MMM yyyy", localeId).format(date)
        PeriodeLaporan.BULANAN -> SimpleDateFormat("MMM yyyy", localeId).format(date)
        PeriodeLaporan.TAHUNAN -> SimpleDateFormat("yyyy", localeId).format(date)
    }
}

@Composable
fun HistoryScreen(
    viewModel: CoffeCashViewModel,
    onPilihTransaksi: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    val periodeState = remember { mutableStateOf(PeriodeLaporan.HARIAN) }
    val periodeAktif = periodeState.value
    val kunciHariIni = remember(periodeAktif) { formatKunciPeriode(Date(), periodeAktif) }
    val kunciState = remember(periodeAktif) { mutableStateOf(kunciHariIni) }
    val kunciTerpilih = kunciState.value

    val daftarOpsiPeriode = remember(uiState.daftarTransaksi, uiState.daftarPengeluaran, periodeAktif) {
        val kunciDariTransaksi = uiState.daftarTransaksi.map {
            formatKunciPeriode(parseTanggalWaktu(it.waktu), periodeAktif)
        }
        val kunciDariPengeluaran = uiState.daftarPengeluaran.map {
            formatKunciPeriode(parseTanggalWaktu(it.waktu), periodeAktif)
        }
        (listOf(kunciHariIni) + kunciDariTransaksi + kunciDariPengeluaran).distinct()
    }

    val transaksiTersaring = uiState.daftarTransaksi.filter {
        formatKunciPeriode(parseTanggalWaktu(it.waktu), periodeAktif) == kunciTerpilih
    }

    val pengeluaranTersaring = uiState.daftarPengeluaran.filter {
        formatKunciPeriode(parseTanggalWaktu(it.waktu), periodeAktif) == kunciTerpilih
    }

    val totalPendapatan = transaksiTersaring.sumOf { it.totalHarga }
    val totalPengeluaran = pengeluaranTersaring.sumOf { it.nominal }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LaporanLabaRugiSection(
                periodeAktif = periodeAktif,
                onUbahPeriode = { periodeBaru ->
                    periodeState.value = periodeBaru
                    kunciState.value = formatKunciPeriode(Date(), periodeBaru)
                },
                kunciPeriodeTerpilih = kunciTerpilih,
                daftarOpsiPeriode = daftarOpsiPeriode,
                onPilihKunciPeriode = { kunciState.value = it },
                totalPendapatan = totalPendapatan,
                jumlahTransaksi = transaksiTersaring.size,
                totalPengeluaran = totalPengeluaran,
                onSimpanPengeluaran = { ket, kat, nom ->
                    viewModel.tambahPengeluaran(ket, kat, nom)
                }
            )
        }

        if (pengeluaranTersaring.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rincian Pengeluaran ($kunciTerpilih)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(pengeluaranTersaring, key = { "out_${it.id}" }) { biaya ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${biaya.kategori} • ${biaya.waktu}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = biaya.keterangan,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "- ${formatRupiah(biaya.nominal)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        IconButton(onClick = { viewModel.hapusPengeluaran(biaya) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Hapus Pengeluaran",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Rincian Penjualan ($kunciTerpilih)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (transaksiTersaring.isEmpty()) {
            item {
                Text(
                    text = "Belum ada transaksi penjualan pada periode $kunciTerpilih.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            items(transaksiTersaring, key = { "in_${it.id}" }) { transaksi ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPilihTransaksi(transaksi.id) },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Struk #${transaksi.id} • ${transaksi.metodePembayaran} • ${transaksi.waktu}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatRupiah(transaksi.totalHarga),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (transaksi.metodePembayaran == "Tunai") {
                                    "Tunai: ${formatRupiah(transaksi.uangTunai)} • Kembali: ${formatRupiah(transaksi.kembalian)}"
                                } else {
                                    "Non-Tunai (${transaksi.metodePembayaran}) • Bukti foto tersimpan"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Lihat Detail",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LaporanLabaRugiSection(
    periodeAktif: PeriodeLaporan,
    onUbahPeriode: (PeriodeLaporan) -> Unit,
    kunciPeriodeTerpilih: String,
    daftarOpsiPeriode: List<String>,
    onPilihKunciPeriode: (String) -> Unit,
    totalPendapatan: Int,
    jumlahTransaksi: Int,
    totalPengeluaran: Int,
    onSimpanPengeluaran: (keterangan: String, kategori: String, nominal: Int) -> Unit
) {
    var showDialogTambah by remember { mutableStateOf(false) }
    var menuDropdownExpanded by remember { mutableStateOf(false) }

    val labaBersih = totalPendapatan - totalPengeluaran

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Laporan Laba Rugi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showDialogTambah = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah Pengeluaran",
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text("Pengeluaran")
                }
            }

            // Opsi Periode (Harian / Bulanan / Tahunan)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PeriodeLaporan.entries.forEach { periode ->
                    FilterChip(
                        selected = (periode == periodeAktif),
                        onClick = { onUbahPeriode(periode) },
                        label = { Text(periode.label) }
                    )
                }
            }

            // Dropdown / Selector Kunci Periode
            if (daftarOpsiPeriode.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Periode: $kunciPeriodeTerpilih",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (daftarOpsiPeriode.size > 1) {
                        OutlinedButton(onClick = { menuDropdownExpanded = true }) {
                            Text("Pilih Tanggal")
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = menuDropdownExpanded,
                            onDismissRequest = { menuDropdownExpanded = false }
                        ) {
                            daftarOpsiPeriode.forEach { opsi ->
                                DropdownMenuItem(
                                    text = { Text(opsi) },
                                    onClick = {
                                        onPilihKunciPeriode(opsi)
                                        menuDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Ringkasan Keuangan (Pendapatan, Pengeluaran, Laba Bersih)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = " Pendapatan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = formatRupiah(totalPendapatan),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$jumlahTransaksi Transaksi",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.TrendingDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = " Pengeluaran",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Text(
                            text = formatRupiah(totalPengeluaran),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Laba Bersih
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (labaBersih >= 0)
                        MaterialTheme.colorScheme.surface
                    else
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Laba Bersih",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatRupiah(labaBersih),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (labaBersih >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDialogTambah) {
        DialogTambahPengeluaran(
            onDismiss = { showDialogTambah = false },
            onSimpan = { ket, kat, nom ->
                onSimpanPengeluaran(ket, kat, nom)
                showDialogTambah = false
            }
        )
    }
}

@Composable
private fun DialogTambahPengeluaran(
    onDismiss: () -> Unit,
    onSimpan: (keterangan: String, kategori: String, nominal: Int) -> Unit
) {
    var keterangan by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf("Operasional") }
    var nominalText by remember { mutableStateOf("") }

    val daftarKategori = listOf("Operasional", "Bahan Baku", "Kemasan & Cup", "Listrik & Air", "Gaji", "Lainnya")
    val nominalAngka = nominalText.toLongOrNull()?.coerceAtMost(Int.MAX_VALUE.toLong())?.toInt() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Tambah Pengeluaran",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { keterangan = it },
                    label = { Text("Keterangan (misal: Biji Kopi 1kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Kategori:", style = MaterialTheme.typography.labelMedium)

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftarKategori) { kat ->
                        FilterChip(
                            selected = (kat == kategori),
                            onClick = { kategori = kat },
                            label = { Text(kat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedTextField(
                    value = nominalText,
                    onValueChange = { input ->
                        // Batasi maksimal 9 digit agar tidak overflow Int
                        nominalText = input.filter { it.isDigit() }.take(9)
                    },
                    label = { Text("Nominal (Rp)") },
                    supportingText = {
                        if (nominalAngka > 0) {
                            Text(
                                text = formatRupiah(nominalAngka),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (keterangan.isNotBlank() && nominalAngka > 0) {
                        onSimpan(keterangan.trim(), kategori, nominalAngka)
                    }
                },
                enabled = keterangan.isNotBlank() && nominalAngka > 0
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}