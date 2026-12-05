package com.kopikas

import androidx.annotation.StringRes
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PeriodeLaporan(@StringRes val labelResId: Int) {
    HARIAN(R.string.period_daily),
    BULANAN(R.string.period_monthly),
    TAHUNAN(R.string.period_yearly)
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
    viewModel: KopiKasViewModel,
    onPilihTransaksi: (Int) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var periodeAktif by remember { mutableStateOf(PeriodeLaporan.HARIAN) }
    val kunciHariIni = remember(periodeAktif) { formatKunciPeriode(Date(), periodeAktif) }
    var kunciTerpilih by remember(periodeAktif) { mutableStateOf(kunciHariIni) }
    var pengeluaranDihapus by remember { mutableStateOf<PengeluaranItem?>(null) }

    val daftarOpsiPeriode = remember(uiState.daftarTransaksi, uiState.daftarPengeluaran, periodeAktif) {
        val kunciDariTransaksi = uiState.daftarTransaksi.map {
            formatKunciPeriode(parseTanggalWaktu(it.waktu), periodeAktif)
        }
        val kunciDariPengeluaran = uiState.daftarPengeluaran.map {
            formatKunciPeriode(parseTanggalWaktu(it.waktu), periodeAktif)
        }
        (listOf(kunciHariIni) + kunciDariTransaksi + kunciDariPengeluaran).distinct()
    }

    val transaksiTersaring = remember(uiState.daftarTransaksi, periodeAktif, kunciTerpilih) {
        uiState.daftarTransaksi.filter {
            formatKunciPeriode(parseTanggalWaktu(it.waktu), periodeAktif) == kunciTerpilih
        }
    }

    val pengeluaranTersaring = remember(uiState.daftarPengeluaran, periodeAktif, kunciTerpilih) {
        uiState.daftarPengeluaran.filter {
            formatKunciPeriode(parseTanggalWaktu(it.waktu), periodeAktif) == kunciTerpilih
        }
    }

    val totalPendapatan = remember(transaksiTersaring) {
        transaksiTersaring.sumOf { it.totalHarga }
    }
    val totalPengeluaran = remember(pengeluaranTersaring) {
        pengeluaranTersaring.sumOf { it.nominal }
    }

    val metodeTunaiLabel = stringResource(R.string.pay_method_cash)

    // Dialog konfirmasi hapus pengeluaran
    pengeluaranDihapus?.let { biaya ->
        AlertDialog(
            onDismissRequest = { pengeluaranDihapus = null },
            title = {
                Text(
                    text = stringResource(R.string.title_delete_expense),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.msg_confirm_delete_expense,
                        biaya.keterangan
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.hapusPengeluaran(biaya)
                        pengeluaranDihapus = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.btn_delete))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pengeluaranDihapus = null },
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LaporanLabaRugiSection(
                periodeAktif = periodeAktif,
                onUbahPeriode = { periodeBaru ->
                    periodeAktif = periodeBaru
                    kunciTerpilih = formatKunciPeriode(Date(), periodeBaru)
                },
                kunciPeriodeTerpilih = kunciTerpilih,
                daftarOpsiPeriode = daftarOpsiPeriode,
                onPilihKunciPeriode = { kunciTerpilih = it },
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
                    text = stringResource(R.string.title_expense_details, kunciTerpilih),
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
                                text = stringResource(
                                    R.string.expense_meta_format,
                                    biaya.kategori,
                                    biaya.waktu
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = biaya.keterangan,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(
                                    R.string.expense_amount_negative,
                                    formatRupiah(biaya.nominal)
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        IconButton(
                            onClick = { pengeluaranDihapus = biaya },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.cd_delete_expense),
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
                text = stringResource(R.string.title_sales_details, kunciTerpilih),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (transaksiTersaring.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.empty_sales_period, kunciTerpilih),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        } else {
            items(transaksiTersaring, key = { "in_${it.id}" }) { transaksi ->
                val isTunai = transaksi.metodePembayaran.equals(metodeTunaiLabel, ignoreCase = true)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = 64.dp)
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
                                text = stringResource(
                                    R.string.receipt_list_header,
                                    transaksi.id,
                                    transaksi.metodePembayaran,
                                    transaksi.waktu
                                ),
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
                                text = if (isTunai) {
                                    stringResource(
                                        R.string.receipt_cash_summary,
                                        formatRupiah(transaksi.uangTunai),
                                        formatRupiah(transaksi.kembalian)
                                    )
                                } else {
                                    stringResource(
                                        R.string.receipt_non_cash_summary,
                                        transaksi.metodePembayaran
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = stringResource(R.string.cd_view_detail),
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
                    text = stringResource(R.string.title_profit_loss_report),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { showDialogTambah = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_add_expense),
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(stringResource(R.string.btn_add_expense))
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
                        label = { Text(stringResource(periode.labelResId)) },
                        modifier = Modifier.sizeIn(minHeight = 48.dp)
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
                        text = stringResource(R.string.label_active_period, kunciPeriodeTerpilih),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (daftarOpsiPeriode.size > 1) {
                        OutlinedButton(
                            onClick = { menuDropdownExpanded = true },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Text(stringResource(R.string.btn_select_date))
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

            // Ringkasan Keuangan (Pendapatan, Pengeluaran)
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
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.label_income),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = formatRupiah(totalPendapatan),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.value_transaction_count, jumlahTransaksi),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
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
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.label_expense),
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
                    containerColor = if (labaBersih >= 0) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    }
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
                        text = stringResource(R.string.label_net_profit),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatRupiah(labaBersih),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (labaBersih >= 0) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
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
    val daftarKategori = stringArrayResource(R.array.expense_categories).toList()
    var keterangan by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf(daftarKategori.firstOrNull().orEmpty()) }
    var nominalText by remember { mutableStateOf("") }

    val nominalAngka = nominalText.toLongOrNull()?.coerceAtMost(Int.MAX_VALUE.toLong())?.toInt() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.title_add_expense),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = keterangan,
                    onValueChange = { keterangan = it },
                    label = { Text(stringResource(R.string.label_expense_note)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = stringResource(R.string.label_category_colon),
                    style = MaterialTheme.typography.labelMedium
                )

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftarKategori) { kat ->
                        FilterChip(
                            selected = (kat == kategori),
                            onClick = { kategori = kat },
                            label = { Text(kat, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.sizeIn(minHeight = 48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = nominalText,
                    onValueChange = { input ->
                        nominalText = input.filter { it.isDigit() }.take(9)
                    },
                    label = { Text(stringResource(R.string.label_nominal_rp)) },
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
                enabled = keterangan.isNotBlank() && nominalAngka > 0,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(R.string.btn_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        }
    )
}
