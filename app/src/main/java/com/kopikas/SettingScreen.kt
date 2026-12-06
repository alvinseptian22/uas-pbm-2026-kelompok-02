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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.kopikas.ui.theme.KopiKasTheme

@Composable
fun SettingsScreen(
    viewModel: KopiKasViewModel,
    onKembali: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    SettingsScreenContent(
        isDarkMode = uiState.isDarkMode,
        tampilkanNominalCepat = uiState.tampilkanNominalCepat,
        namaKafe = uiState.namaKafe,
        alamatKafe = uiState.alamatKafe,
        namaKasir = uiState.namaKasir,
        pesanStruk = uiState.pesanStruk,
        onUbahDarkMode = { viewModel.ubahDarkMode(it) },
        onUbahNominalCepat = { viewModel.ubahTampilkanNominalCepat(it) },
        onSimpanPreferensi = { nama, alamat, kasir, pesan ->
            viewModel.simpanPreferensiKafe(nama, alamat, kasir, pesan)
        },
        onResetPreferensi = { viewModel.resetPreferensiBawaan() },
        onKembali = onKembali
    )
}

@Composable
private fun SettingsScreenContent(
    isDarkMode: Boolean,
    tampilkanNominalCepat: Boolean,
    namaKafe: String,
    alamatKafe: String,
    namaKasir: String,
    pesanStruk: String,
    onUbahDarkMode: (Boolean) -> Unit,
    onUbahNominalCepat: (Boolean) -> Unit,
    onSimpanPreferensi: (String, String, String, String) -> Unit,
    onResetPreferensi: () -> Unit,
    onKembali: () -> Unit
) {
    var namaKafeInput by remember(namaKafe) { mutableStateOf(namaKafe) }
    var alamatKafeInput by remember(alamatKafe) { mutableStateOf(alamatKafe) }
    var namaKasirInput by remember(namaKasir) { mutableStateOf(namaKasir) }
    var pesanStrukInput by remember(pesanStruk) { mutableStateOf(pesanStruk) }
    var tersimpanNotif by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header dengan tombol kembali
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onKembali,
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.title_settings),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.subtitle_settings),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Bagian 1: Preferensi Tampilan (Mode Gelap / Terang)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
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
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.title_dark_mode),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isDarkMode) {
                                    stringResource(R.string.status_dark_mode_on)
                                } else {
                                    stringResource(R.string.status_dark_mode_off)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onUbahDarkMode
                    )
                }
            }
        }

        // Bagian 2: Preferensi Operasional Kasir
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.title_quick_cash),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.subtitle_quick_cash),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Switch(
                        checked = tampilkanNominalCepat,
                        onCheckedChange = onUbahNominalCepat
                    )
                }
            }
        }

        // Bagian 3: Identitas Kafe & Kustomisasi Struk
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Store,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.title_cafe_receipt_identity),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider()

                    OutlinedTextField(
                        value = namaKafeInput,
                        onValueChange = {
                            namaKafeInput = it
                            tersimpanNotif = false
                        },
                        label = { Text(stringResource(R.string.label_cafe_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = alamatKafeInput,
                        onValueChange = {
                            alamatKafeInput = it
                            tersimpanNotif = false
                        },
                        label = { Text(stringResource(R.string.label_cafe_address)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = namaKasirInput,
                        onValueChange = {
                            namaKasirInput = it
                            tersimpanNotif = false
                        },
                        label = { Text(stringResource(R.string.label_active_cashier)) },
                        leadingIcon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pesanStrukInput,
                        onValueChange = {
                            pesanStrukInput = it
                            tersimpanNotif = false
                        },
                        label = { Text(stringResource(R.string.label_receipt_footer)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (tersimpanNotif) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.msg_preferences_saved),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            onSimpanPreferensi(
                                namaKafeInput,
                                alamatKafeInput,
                                namaKasirInput,
                                pesanStrukInput
                            )
                            tersimpanNotif = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.btn_save_preferences))
                    }

                    OutlinedButton(
                        onClick = {
                            onResetPreferensi()
                            tersimpanNotif = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_reset_preferences))
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    KopiKasTheme {
        SettingsScreenContent(
            isDarkMode = false,
            tampilkanNominalCepat = true,
            namaKafe = "KopiKas",
            alamatKafe = "Meulaboh • Specialty Coffee",
            namaKasir = "Kasir 1",
            pesanStruk = "Terima kasih telah berkunjung!",
            onUbahDarkMode = {},
            onUbahNominalCepat = {},
            onSimpanPreferensi = { _, _, _, _ -> },
            onResetPreferensi = {},
            onKembali = {}
        )
    }
}
