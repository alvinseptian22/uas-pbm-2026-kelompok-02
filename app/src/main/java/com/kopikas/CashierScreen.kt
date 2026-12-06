package com.kopikas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun CashierScreen(viewModel: KopiKasViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    val kategoriSemua = FILTER_KATEGORI.first()
    var kataKunci by remember { mutableStateOf("") }
    var kategoriTerpilih by remember { mutableStateOf(kategoriSemua) }

    val mejaTujuan = uiState.mejaAktif ?: DAFTAR_MEJA.first()

    val menuTersaring = remember(uiState.daftarMenu, kategoriTerpilih, kataKunci) {
        uiState.daftarMenu.filter { menu ->
            val cocokKategori = kategoriTerpilih.equals(kategoriSemua, ignoreCase = true) ||
                    menu.kategori.equals(kategoriTerpilih, ignoreCase = true)
            val cocokPencarian = kataKunci.isBlank() ||
                    menu.nama.contains(kataKunci.trim(), ignoreCase = true)
            cocokKategori && cocokPencarian
        }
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
                    selected = mejaTujuan == meja,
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
                    },
                    modifier = Modifier.sizeIn(minHeight = 48.dp)
                )
            }
        }

        // Kolom Pencarian Menu
        OutlinedTextField(
            value = kataKunci,
            onValueChange = { kataKunci = it },
            placeholder = { Text(stringResource(R.string.hint_search_menu_table, mejaTujuan)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (kataKunci.isNotEmpty()) {
                    IconButton(
                        onClick = { kataKunci = "" },
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = stringResource(R.string.cd_clear_search)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Baris Filter Kategori
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(FILTER_KATEGORI) { kategori ->
                FilterChip(
                    selected = kategoriTerpilih == kategori,
                    onClick = { kategoriTerpilih = kategori },
                    label = { Text(kategori) },
                    modifier = Modifier.sizeIn(minHeight = 48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (menuTersaring.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.empty_search_menu),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(menuTersaring, key = { it.id }) { menu ->
                    MenuCard(
                        namaMenu = menu.nama,
                        kategori = menu.kategori,
                        hargaDasar = menu.harga,
                        gambarResId = dapatkanGambarMenu(menu),
                        imagePath = menu.imagePath,
                        onTambahDenganVarian = { suhu, ukuran, _ ->
                            if (uiState.mejaAktif == null) {
                                viewModel.pilihMeja(mejaTujuan)
                            }
                            viewModel.tambahKeKeranjang(menu, suhu, ukuran)
                        }
                    )
                }
            }
        }
    }
}