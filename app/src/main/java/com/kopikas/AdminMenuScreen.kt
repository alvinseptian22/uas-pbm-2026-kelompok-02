package com.kopikas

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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kopikas.ui.theme.KopiKasTheme

@Composable
fun AdminMenuScreen(viewModel: CoffeCashViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    AdminMenuScreen(
        daftarMenu = uiState.daftarMenu,
        onTambahMenu = { nama, kategori, harga -> viewModel.tambahMenu(nama, kategori, harga) },
        onUbahMenu = { menu -> viewModel.ubahMenu(menu) },
        onHapusMenu = { menu -> viewModel.hapusMenu(menu) }
    )
}

@Composable
fun AdminMenuScreen(
    daftarMenu: List<MenuItem>,
    onTambahMenu: (String, String, Int) -> Unit = { _, _, _ -> },
    onUbahMenu: (MenuItem) -> Unit = {},
    onHapusMenu: (MenuItem) -> Unit = {}
) {
    // State untuk form tambah menu baru
    var namaInput by remember { mutableStateOf("") }
    var hargaInput by remember { mutableStateOf("") }
    var kategoriInput by remember { mutableStateOf(KATEGORI_MENU.first()) }

    // State untuk dialog edit menu
    var menuDiedit by remember { mutableStateOf<MenuItem?>(null) }
    var namaEdit by remember { mutableStateOf("") }
    var hargaEdit by remember { mutableStateOf("") }
    var kategoriEdit by remember { mutableStateOf(KATEGORI_MENU.first()) }

    // Dialog Edit Menu
    menuDiedit?.let { menu ->
        AlertDialog(
            onDismissRequest = { menuDiedit = null },
            title = {
                Text(
                    text = "Edit Menu",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = namaEdit,
                        onValueChange = { namaEdit = it },
                        label = { Text("Nama Menu") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = hargaEdit,
                        onValueChange = { hargaEdit = it },
                        label = { Text("Harga (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Pilih Kategori:",
                        style = MaterialTheme.typography.labelLarge
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(KATEGORI_MENU) { kategori ->
                            FilterChip(
                                selected = kategoriEdit.equals(kategori, ignoreCase = true),
                                onClick = { kategoriEdit = kategori },
                                label = { Text(kategori) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val hargaBaru = hargaEdit.toIntOrNull() ?: 0
                        if (namaEdit.isNotBlank() && hargaBaru > 0) {
                            onUbahMenu(
                                menu.copy(
                                    nama = namaEdit.trim(),
                                    kategori = kategoriEdit,
                                    harga = hargaBaru
                                )
                            )
                            menuDiedit = null
                        }
                    }
                ) {
                    Text("Simpan Perubahan")
                }
            },
            dismissButton = {
                TextButton(onClick = { menuDiedit = null }) {
                    Text("Batal")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bagian 1: Form Tambah Menu Baru
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Tambah Menu Baru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = namaInput,
                        onValueChange = { namaInput = it },
                        label = { Text("Nama Menu") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = hargaInput,
                        onValueChange = { hargaInput = it },
                        label = { Text("Harga (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Pilih Kategori:",
                        style = MaterialTheme.typography.labelLarge
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(KATEGORI_MENU) { kategori ->
                            FilterChip(
                                selected = kategoriInput == kategori,
                                onClick = { kategoriInput = kategori },
                                label = { Text(kategori) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val hargaAngka = hargaInput.toIntOrNull() ?: 0
                            if (namaInput.isNotBlank() && hargaAngka > 0) {
                                onTambahMenu(namaInput.trim(), kategoriInput, hargaAngka)
                                namaInput = ""
                                hargaInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Simpan Menu")
                    }
                }
            }
        }

        // Bagian 2: Judul Daftar Menu
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Daftar Menu Tersimpan (${daftarMenu.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Bagian 3: List Menu dengan Tombol Edit & Hapus
        items(daftarMenu, key = { it.id }) { menu ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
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
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = formatRupiah(menu.harga),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Tombol Edit Menu
                        IconButton(
                            onClick = {
                                menuDiedit = menu
                                namaEdit = menu.nama
                                hargaEdit = menu.harga.toString()
                                kategoriEdit = KATEGORI_MENU.find {
                                    it.equals(menu.kategori, ignoreCase = true)
                                } ?: menu.kategori
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Menu",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Tombol Hapus Menu
                        IconButton(onClick = { onHapusMenu(menu) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Hapus Menu",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminMenuScreenPreview() {
    KopiKasTheme {
        AdminMenuScreen(
            daftarMenu = listOf(
                MenuItem(id = 1, nama = "Kopi Susu Gula Aren", kategori = "Coffee", harga = 18000),
                MenuItem(id = 2, nama = "Americano", kategori = "Coffee", harga = 15000),
                MenuItem(id = 3, nama = "Matcha Latte", kategori = "Non-Coffee", harga = 20000),
                MenuItem(id = 4, nama = "Kentang Goreng", kategori = "Camilan", harga = 15000)
            )
        )
    }
}
