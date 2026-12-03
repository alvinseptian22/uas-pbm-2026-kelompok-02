package com.kopikas

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kopikas.ui.theme.KopiKasTheme
import java.io.File
import java.io.FileOutputStream

// 1. Fungsi menyalin foto dari galeri ke Internal Storage aplikasi agar tidak hilang
fun simpanGambarKeInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val namaFile = "menu_${System.currentTimeMillis()}.jpg"
        val fileTujuan = File(context.filesDir, namaFile)
        FileOutputStream(fileTujuan).use { output ->
            inputStream.copyTo(output)
        }
        inputStream.close()
        fileTujuan.absolutePath
    } catch (_: Exception) {
        null
    }
}

// 2. Komponen penampil gambar (otomatis memilih foto galeri jika ada, atau gambar drawable bawaan)
@Composable
fun GambarMenuTampilan(
    menu: MenuItem,
    modifier: Modifier = Modifier
) {
    val bitmapDariFile = remember(menu.imagePath) {
        menu.imagePath?.let { path ->
            val file = File(path)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        }
    }

    if (bitmapDariFile != null) {
        Image(
            bitmap = bitmapDariFile.asImageBitmap(),
            contentDescription = menu.nama,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = dapatkanGambarMenu(menu)),
            contentDescription = menu.nama,
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    }
}

@Composable
fun AdminMenuScreen(viewModel: KopiKasViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    AdminMenuScreen(
        daftarMenu = uiState.daftarMenu,
        onTambahMenu = { nama, kategori, harga, imagePath ->
            viewModel.tambahMenu(nama, kategori, harga, imagePath)
        },
        onUbahMenu = { menu -> viewModel.ubahMenu(menu) },
        onHapusMenu = { menu -> viewModel.hapusMenu(menu) }
    )
}

@Composable
fun AdminMenuScreen(
    daftarMenu: List<MenuItem>,
    onTambahMenu: (String, String, Int, String?) -> Unit = { _, _, _, _ -> },
    onUbahMenu: (MenuItem) -> Unit = {},
    onHapusMenu: (MenuItem) -> Unit = {}
) {
    val context = LocalContext.current

    // State untuk form tambah menu baru
    var namaInput by remember { mutableStateOf("") }
    var hargaInput by remember { mutableStateOf("") }
    var kategoriInput by remember { mutableStateOf(KATEGORI_MENU.first()) }
    var imagePathInput by remember { mutableStateOf<String?>(null) }

    // State untuk dialog edit menu
    var menuDiedit by remember { mutableStateOf<MenuItem?>(null) }
    var namaEdit by remember { mutableStateOf("") }
    var hargaEdit by remember { mutableStateOf("") }
    var kategoriEdit by remember { mutableStateOf(KATEGORI_MENU.first()) }
    var imagePathEdit by remember { mutableStateOf<String?>(null) }

    // State untuk dialog konfirmasi hapus menu
    var menuDihapus by remember { mutableStateOf<MenuItem?>(null) }

    // Photo Picker untuk form Tambah Menu
    val pickerTambahLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imagePathInput = simpanGambarKeInternalStorage(context, uri)
        }
    }

    // Photo Picker untuk dialog Edit Menu
    val pickerEditLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imagePathEdit = simpanGambarKeInternalStorage(context, uri)
        }
    }

    // Dialog Edit Menu
    menuDiedit?.let { menu ->
        val previewEditBitmap = remember(imagePathEdit) {
            imagePathEdit?.let { path ->
                val file = File(path)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            }
        }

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
                    // Pratinjau & Tombol Ganti Foto pada Dialog Edit
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (previewEditBitmap != null) {
                            Image(
                                bitmap = previewEditBitmap.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Image(
                                painter = painterResource(id = dapatkanGambarMenu(menu)),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                pickerEditLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ganti Foto")
                        }
                    }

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
                                    harga = hargaBaru,
                                    imagePath = imagePathEdit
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

    // Dialog Konfirmasi Hapus Menu
    menuDihapus?.let { menu ->
        AlertDialog(
            onDismissRequest = { menuDihapus = null },
            title = {
                Text(
                    text = "Hapus Menu",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(text = "Apakah Anda yakin ingin menghapus menu \"${menu.nama}\"?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onHapusMenu(menu)
                        menuDihapus = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { menuDihapus = null }) {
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
        // Bagian 1: Form Tambah Menu Baru + Pilih Foto Galeri
        item {
            val previewInputBitmap = remember(imagePathInput) {
                imagePathInput?.let { path ->
                    val file = File(path)
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
                }
            }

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

                    // Area Pilih Foto dari Galeri
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable {
                                    pickerTambahLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                        ) {
                            if (previewInputBitmap != null) {
                                Image(
                                    bitmap = previewInputBitmap.asImageBitmap(),
                                    contentDescription = "Foto Menu Dipilih",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = "Pilih Foto",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = {
                                    pickerTambahLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(if (imagePathInput == null) "Pilih Foto Menu" else "Ganti Foto")
                            }
                            Text(
                                text = if (imagePathInput == null) "Opsional (ambil dari galeri)" else "Foto siap disimpan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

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
                                onTambahMenu(namaInput.trim(), kategoriInput, hargaAngka, imagePathInput)
                                namaInput = ""
                                hargaInput = ""
                                imagePathInput = null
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

        // Bagian 3: List Menu dengan Gambar, Tombol Edit & Hapus
        items(daftarMenu, key = { it.id }) { menu ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Gambar Menu di sebelah kiri daftar
                    GambarMenuTampilan(
                        menu = menu,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )

                    Spacer(modifier = Modifier.width(12.dp))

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
                                imagePathEdit = menu.imagePath
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit Menu",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Tombol Hapus Menu (memunculkan dialog konfirmasi)
                        IconButton(onClick = { menuDihapus = menu }) {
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