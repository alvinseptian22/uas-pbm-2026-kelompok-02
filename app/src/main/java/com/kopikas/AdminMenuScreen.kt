package com.kopikas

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
import androidx.compose.foundation.layout.sizeIn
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
import androidx.compose.material.icons.rounded.HideImage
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kopikas.ui.theme.KopiKasTheme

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

    // State form tambah menu
    var namaInput by remember { mutableStateOf("") }
    var hargaInput by remember { mutableStateOf("") }
    var kategoriInput by remember { mutableStateOf(KATEGORI_MENU.first()) }
    var imagePathInput by remember { mutableStateOf<String?>(null) }

    // State dialog edit menu
    var menuDiedit by remember { mutableStateOf<MenuItem?>(null) }
    var namaEdit by remember { mutableStateOf("") }
    var hargaEdit by remember { mutableStateOf("") }
    var kategoriEdit by remember { mutableStateOf(KATEGORI_MENU.first()) }
    var imagePathEdit by remember { mutableStateOf<String?>(null) }

    // State dialog konfirmasi hapus menu
    var menuDihapus by remember { mutableStateOf<MenuItem?>(null) }

    // Photo Picker Tambah Menu
    val pickerTambahLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val pathBaru = simpanGambarKeInternalStorage(context, uri)
            if (pathBaru != null) {
                hapusFileGambarLama(imagePathInput)
                imagePathInput = pathBaru
            }
        }
    }

    // Photo Picker Edit Menu
    val pickerEditLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val pathBaru = simpanGambarKeInternalStorage(context, uri)
            if (pathBaru != null) {
                if (imagePathEdit != menuDiedit?.imagePath) {
                    hapusFileGambarLama(imagePathEdit)
                }
                imagePathEdit = pathBaru
            }
        }
    }

    // Dialog Edit Menu
    menuDiedit?.let { menu ->
        val previewEditBitmap = remember(imagePathEdit) {
            muatBitmapAman(imagePathEdit)
        }

        AlertDialog(
            onDismissRequest = {
                if (imagePathEdit != menu.imagePath) {
                    hapusFileGambarLama(imagePathEdit)
                }
                menuDiedit = null
            },
            title = {
                Text(
                    text = stringResource(R.string.title_edit_menu),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (previewEditBitmap != null) {
                            Image(
                                bitmap = previewEditBitmap.asImageBitmap(),
                                contentDescription = stringResource(R.string.cd_selected_menu_photo),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Image(
                                painter = painterResource(id = dapatkanGambarMenu(menu)),
                                contentDescription = menu.nama,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(
                                onClick = {
                                    pickerEditLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (imagePathEdit == null) {
                                        stringResource(R.string.btn_select_photo)
                                    } else {
                                        stringResource(R.string.btn_change_photo)
                                    }
                                )
                            }

                            if (imagePathEdit != null) {
                                TextButton(
                                    onClick = {
                                        if (imagePathEdit != menu.imagePath) {
                                            hapusFileGambarLama(imagePathEdit)
                                        }
                                        imagePathEdit = null
                                    },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.HideImage,
                                        contentDescription = stringResource(R.string.cd_remove_photo),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.btn_remove_photo))
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = namaEdit,
                        onValueChange = { namaEdit = it },
                        label = { Text(stringResource(R.string.label_menu_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = hargaEdit,
                        onValueChange = { hargaEdit = it.filter { char -> char.isDigit() } },
                        label = { Text(stringResource(R.string.label_menu_price)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = stringResource(R.string.label_select_category),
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
                                label = { Text(kategori) },
                                modifier = Modifier.sizeIn(minHeight = 48.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                val hargaBaru = hargaEdit.toIntOrNull() ?: 0
                val isFormEditValid = namaEdit.isNotBlank() && hargaBaru > 0

                Button(
                    enabled = isFormEditValid,
                    onClick = {
                        if (imagePathEdit != menu.imagePath) {
                            hapusFileGambarLama(menu.imagePath)
                        }
                        onUbahMenu(
                            menu.copy(
                                nama = namaEdit.trim(),
                                kategori = kategoriEdit,
                                harga = hargaBaru,
                                imagePath = imagePathEdit
                            )
                        )
                        menuDiedit = null
                    },
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.btn_save_changes))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        if (imagePathEdit != menu.imagePath) {
                            hapusFileGambarLama(imagePathEdit)
                        }
                        menuDiedit = null
                    },
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.btn_cancel))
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
                    text = stringResource(R.string.title_delete_menu),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(text = stringResource(R.string.msg_confirm_delete_menu, menu.nama))
            },
            confirmButton = {
                Button(
                    onClick = {
                        hapusFileGambarLama(menu.imagePath)
                        onHapusMenu(menu)
                        menuDihapus = null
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
                    onClick = { menuDihapus = null },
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bagian 1: Form Tambah Menu Baru
        item {
            val previewInputBitmap = remember(imagePathInput) {
                muatBitmapAman(imagePathInput)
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
                        text = stringResource(R.string.title_add_menu),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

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
                                    contentDescription = stringResource(R.string.cd_selected_menu_photo),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = stringResource(R.string.cd_select_photo),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        pickerTambahLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Text(
                                        text = if (imagePathInput == null) {
                                            stringResource(R.string.btn_select_photo)
                                        } else {
                                            stringResource(R.string.btn_change_photo)
                                        }
                                    )
                                }

                                if (imagePathInput != null) {
                                    IconButton(
                                        onClick = {
                                            hapusFileGambarLama(imagePathInput)
                                            imagePathInput = null
                                        },
                                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.HideImage,
                                            contentDescription = stringResource(R.string.cd_remove_photo),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            Text(
                                text = if (imagePathInput == null) {
                                    stringResource(R.string.hint_photo_optional)
                                } else {
                                    stringResource(R.string.hint_photo_ready)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = namaInput,
                        onValueChange = { namaInput = it },
                        label = { Text(stringResource(R.string.label_menu_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = hargaInput,
                        onValueChange = { hargaInput = it.filter { char -> char.isDigit() } },
                        label = { Text(stringResource(R.string.label_menu_price)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = stringResource(R.string.label_select_category),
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
                                label = { Text(kategori) },
                                modifier = Modifier.sizeIn(minHeight = 48.dp)
                            )
                        }
                    }

                    val hargaAngka = hargaInput.toIntOrNull() ?: 0
                    val isFormTambahValid = namaInput.isNotBlank() && hargaAngka > 0

                    Button(
                        enabled = isFormTambahValid,
                        onClick = {
                            onTambahMenu(namaInput.trim(), kategoriInput, hargaAngka, imagePathInput)
                            namaInput = ""
                            hargaInput = ""
                            imagePathInput = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.btn_save_menu))
                    }
                }
            }
        }

        // Bagian 2: Judul Daftar Menu
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.title_saved_menu_list, daftarMenu.size),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Bagian 3: List Menu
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
                        IconButton(
                            onClick = {
                                menuDiedit = menu
                                namaEdit = menu.nama
                                hargaEdit = menu.harga.toString()
                                kategoriEdit = KATEGORI_MENU.find {
                                    it.equals(menu.kategori, ignoreCase = true)
                                } ?: menu.kategori
                                imagePathEdit = menu.imagePath
                            },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.cd_edit_menu),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        IconButton(
                            onClick = { menuDihapus = menu },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.cd_delete_menu),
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
