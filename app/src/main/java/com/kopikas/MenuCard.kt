package com.kopikas

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.kopikas.ui.theme.KopiKasTheme

@Composable
fun MenuCard(
    namaMenu: String,
    kategori: String,
    hargaDasar: Int,
    @DrawableRes gambarResId: Int,
    imagePath: String? = null,
    onTambahDenganVarian: (suhu: String, ukuran: String, hargaFinal: Int) -> Unit = { _, _, _ -> }
) {
    val isSquash = remember(kategori) {
        kategori.equals("Squash", ignoreCase = true)
    }
    val isMinuman = remember(kategori) {
        kategori.equals("Coffee", ignoreCase = true) ||
                kategori.equals("Non-Coffee", ignoreCase = true) ||
                kategori.equals("Squash", ignoreCase = true)
    }

    val labelIce = stringResource(R.string.temp_ice)
    val labelHot = stringResource(R.string.temp_hot)
    val labelReg = stringResource(R.string.size_regular_short)
    val labelLarge = stringResource(R.string.label_size_large_extra)

    var suhuTerpilih by remember(namaMenu, isSquash) { mutableStateOf(labelIce) }
    var isLarge by remember(namaMenu) { mutableStateOf(false) }

    val hargaTampil = if (isMinuman && isLarge) hargaDasar + 3000 else hargaDasar

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "buttonScale"
    )
    val buttonElevation by animateDpAsState(
        targetValue = if (isPressed) 8.dp else 3.dp,
        label = "buttonElevation"
    )

    val bitmapDariFile = remember(imagePath) {
        muatBitmapAman(imagePath)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmapDariFile != null) {
                        Image(
                            bitmap = bitmapDariFile.asImageBitmap(),
                            contentDescription = namaMenu,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    } else {
                        val isDefaultLogo = gambarResId == R.drawable.kopikas2
                        Image(
                            painter = painterResource(id = gambarResId),
                            contentDescription = namaMenu,
                            contentScale = if (isDefaultLogo) ContentScale.Crop else ContentScale.Fit,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = kategori.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = namaMenu,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatRupiah(hargaTampil),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            if (isMinuman) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VarianChipPill(
                        teks = labelIce,
                        terpilih = suhuTerpilih == labelIce,
                        onClick = { suhuTerpilih = labelIce }
                    )

                    if (!isSquash) {
                        VarianChipPill(
                            teks = labelHot,
                            terpilih = suhuTerpilih == labelHot,
                            onClick = { suhuTerpilih = labelHot }
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    VarianChipPill(
                        teks = labelReg,
                        terpilih = !isLarge,
                        onClick = { isLarge = false }
                    )
                    VarianChipPill(
                        teks = labelLarge,
                        terpilih = isLarge,
                        onClick = { isLarge = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Button(
                onClick = {
                    val suhuFinal = when {
                        !isMinuman -> "-"
                        isSquash -> labelIce
                        else -> suhuTerpilih
                    }
                    val ukuranFinal = if (isMinuman) {
                        if (isLarge) "Large" else "Regular"
                    } else {
                        "Regular"
                    }
                    onTambahDenganVarian(suhuFinal, ukuranFinal, hargaTampil)
                },
                interactionSource = interactionSource,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = buttonElevation,
                    pressedElevation = 8.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .sizeIn(minHeight = 44.dp)
                    .scale(buttonScale)
            ) {
                Text(
                    text = stringResource(R.string.btn_add_item),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun VarianChipPill(
    teks: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val elevation by animateDpAsState(
        targetValue = when {
            isPressed -> 5.dp
            terpilih -> 3.dp
            else -> 0.dp
        },
        label = "chipElevation"
    )

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (terpilih) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.background
        },
        shadowElevation = elevation,
        border = BorderStroke(
            width = if (terpilih) 1.5.dp else 1.dp,
            color = if (terpilih) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        modifier = modifier
            .sizeIn(minHeight = 36.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text(
                text = teks,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (terpilih) FontWeight.Bold else FontWeight.Medium,
                color = if (terpilih) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@PreviewLightDark
@Composable
fun MenuCardPreview() {
    KopiKasTheme {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MenuCard(
                namaMenu = "Kopi Susu Gula Aren",
                kategori = "Coffee",
                hargaDasar = 18000,
                gambarResId = R.drawable.img_kopi_gula_aren
            )
            MenuCard(
                namaMenu = "Espresso Sanger",
                kategori = "Coffee",
                hargaDasar = 15000,
                gambarResId = R.drawable.kopikas2
            )
        }
    }
}