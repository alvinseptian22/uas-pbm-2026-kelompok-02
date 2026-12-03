package com.coffeecash

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp

@Composable
fun CashierScreen(viewModel: CoffeCashViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    var kataKunci by remember { mutableStateOf("") }
    var kategoriTerpilih by remember { mutableStateOf("Semua") }

    var menuDipilih by remember { mutableStateOf<MenuItem?>(null) }
    var suhuDipilih by remember { mutableStateOf("Ice") }
    var ukuranDipilih by remember { mutableStateOf("Regular") }

    val kategoriMinuman = setOf("coffee", "non-coffee", "squash")

    val menuTersaring = uiState.daftarMenu.filter { menu ->
        val cocokKategori = kategoriTerpilih == "Semua" ||
                menu.kategori.equals(kategoriTerpilih, ignoreCase = true)
        val cocokPencarian = kataKunci.isBlank() ||
                menu.nama.contains(kataKunci, ignoreCase = true)
        cocokKategori && cocokPencarian
    }

    // Dialog pilih varian suhu & ukuran untuk minuman
    menuDipilih?.let { menu ->
        AlertDialog(
            onDismissRequest = { menuDipilih = null },
            title = {
                Column {
                    Text(
                        text = menu.nama,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pesanan untuk ${uiState.mejaAktif}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Pilih Suhu:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Ice", "Hot").forEach { suhu ->
                            FilterChip(
                                selected = suhuDipilih == suhu,
                                onClick = { suhuDipilih = suhu },
                                label = { Text(suhu) }
                            )
                        }
                    }

                    Text(
                        text = "Pilih Ukuran:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Regular", "Large").forEach { ukuran ->
                            FilterChip(
                                selected = ukuranDipilih == ukuran,
                                onClick = { ukuranDipilih = ukuran },
                                label = { Text(ukuran) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.tambahKeKeranjang(menu, suhuDipilih, ukuranDipilih)
                        menuDipilih = null
                    }
                ) {
                    Text("Masukkan ke ${uiState.mejaAktif}")
                }
            },
            dismissButton = {
                TextButton(onClick = { menuDipilih = null }) {
                    Text("Batal")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Baris Pilih Meja Tujuan Pesanan
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(DAFTAR_MEJA) { meja ->
                val jumlahDiMeja = uiState.keranjangPerMeja[meja]?.sumOf { it.jumlah } ?: 0
                val labelMeja = if (jumlahDiMeja > 0) "$meja ($jumlahDiMeja)" else meja

                FilterChip(
                    selected = uiState.mejaAktif == meja,
                    onClick = { viewModel.pilihMeja(meja) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.TableRestaurant,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = labelMeja,
                            fontWeight = if (jumlahDiMeja > 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        // Kolom Pencarian Menu
        OutlinedTextField(
            value = kataKunci,
            onValueChange = { kataKunci = it },
            placeholder = { Text("Cari menu untuk ${uiState.mejaAktif}...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Baris Filter 6 Kategori
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(FILTER_KATEGORI) { kategori ->
                FilterChip(
                    selected = kategoriTerpilih == kategori,
                    onClick = { kategoriTerpilih = kategori },
                    label = { Text(kategori) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Daftar Kartu Menu
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(menuTersaring, key = { it.id }) { menu ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
                                text = menu.kategori,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = menu.nama,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formatRupiah(menu.harga),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        FilledTonalButton(
                            onClick = {
                                if (menu.kategori.lowercase() in kategoriMinuman) {
                                    suhuDipilih = "Ice"
                                    ukuranDipilih = "Regular"
                                    menuDipilih = menu
                                } else {
                                    viewModel.tambahKeKeranjang(menu, "-", "Reguler")
                                }
                            },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah")
                        }
                    }
                }
            }
        }
    }
}