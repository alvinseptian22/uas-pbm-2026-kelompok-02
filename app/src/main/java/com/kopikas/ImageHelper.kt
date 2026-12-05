package com.kopikas

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.util.Base64
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.ArrayDeque
import kotlin.math.abs

/**
 * Menghapus latar belakang putih/terang yang terhubung dari tepi luar gambar
 * menjadi transparan agar foto produk menyatu dengan kartu UI.
 * Dijalankan hanya 1 kali saat foto dipilih dari galeri.
 */
fun hapusBackgroundPutih(source: Bitmap, toleransi: Int = 35): Bitmap {
    val width = source.width
    val height = source.height
    if (width <= 0 || height <= 0) return source

    val result = source.copy(Bitmap.Config.ARGB_8888, true)
    val pixels = IntArray(width * height)
    result.getPixels(pixels, 0, width, 0, 0, width, height)

    val visited = BooleanArray(width * height)
    val queue = ArrayDeque<Int>()

    fun isLatarTerang(pixel: Int): Boolean {
        val alpha = Color.alpha(pixel)
        if (alpha < 50) return true
        val r = Color.red(pixel)
        val g = Color.green(pixel)
        val b = Color.blue(pixel)
        return r >= (255 - toleransi) &&
                g >= (255 - toleransi) &&
                b >= (255 - toleransi) &&
                abs(r - g) <= 20 &&
                abs(g - b) <= 20
    }

    fun tambahKeAntrean(x: Int, y: Int) {
        if (x !in 0 until width || y !in 0 until height) return
        val idx = y * width + x
        if (!visited[idx] && isLatarTerang(pixels[idx])) {
            visited[idx] = true
            queue.add(idx)
        }
    }

    for (x in 0 until width) {
        tambahKeAntrean(x, 0)
        tambahKeAntrean(x, height - 1)
    }
    for (y in 0 until height) {
        tambahKeAntrean(0, y)
        tambahKeAntrean(width - 1, y)
    }

    while (queue.isNotEmpty()) {
        val idx = queue.removeFirst()
        pixels[idx] = Color.TRANSPARENT
        val x = idx % width
        val y = idx / width

        tambahKeAntrean(x + 1, y)
        tambahKeAntrean(x - 1, y)
        tambahKeAntrean(x, y + 1)
        tambahKeAntrean(x, y - 1)
    }

    result.setPixels(pixels, 0, width, 0, 0, width, height)
    return result
}

fun simpanGambarKeInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val bitmapAsli = context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input)
        } ?: return null

        val maxDim = 480
        val skala = minOf(
            1f,
            maxDim.toFloat() / maxOf(bitmapAsli.width, bitmapAsli.height).coerceAtLeast(1)
        )
        val bitmapSkala = if (skala < 1f) {
            Bitmap.createScaledBitmap(
                bitmapAsli,
                (bitmapAsli.width * skala).toInt().coerceAtLeast(1),
                (bitmapAsli.height * skala).toInt().coerceAtLeast(1),
                true
            )
        } else {
            bitmapAsli
        }

        val bitmapTransparan = hapusBackgroundPutih(bitmapSkala)

        val namaFile = "menu_${System.currentTimeMillis()}.png"
        val fileTujuan = File(context.filesDir, namaFile)
        FileOutputStream(fileTujuan).use { output ->
            bitmapTransparan.compress(Bitmap.CompressFormat.PNG, 100, output)
        }
        fileTujuan.absolutePath
    } catch (_: Exception) {
        null
    }
}

fun hapusFileGambarLama(path: String?) {
    if (path.isNullOrBlank()) return
    try {
        val file = File(path)
        if (file.exists()) {
            file.delete()
        }
    } catch (_: Exception) {
        // Abaikan jika gagal menghapus file sisa
    }
}

fun muatBitmapAman(path: String?, reqSize: Int = 256): Bitmap? {
    if (path.isNullOrBlank()) return null
    return try {
        val file = File(path)
        if (!file.exists()) return null

        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, options)

        var inSampleSize = 1
        while (options.outWidth / inSampleSize > reqSize || options.outHeight / inSampleSize > reqSize) {
            inSampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
        }
        BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
    } catch (_: Exception) {
        null
    }
}

fun bitmapKeBase64(bitmap: Bitmap, maxDimension: Int = 800): String {
    val skala = minOf(
        1f,
        maxDimension.toFloat() / maxOf(bitmap.width, bitmap.height).coerceAtLeast(1)
    )
    val bitmapTerkecil = if (skala < 1f) {
        Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * skala).toInt().coerceAtLeast(1),
            (bitmap.height * skala).toInt().coerceAtLeast(1),
            true
        )
    } else {
        bitmap
    }

    val stream = ByteArrayOutputStream()
    bitmapTerkecil.compress(Bitmap.CompressFormat.JPEG, 70, stream)
    val bytes = stream.toByteArray()
    return Base64.encodeToString(bytes, Base64.NO_WRAP)
}

fun base64KeBitmap(base64Str: String?): Bitmap? {
    if (base64Str.isNullOrBlank()) return null
    return try {
        val bytes = Base64.decode(base64Str, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (_: Exception) {
        null
    }
}

@Composable
fun GambarMenuTampilan(
    menu: MenuItem,
    modifier: Modifier = Modifier
) {
    val bitmapDariFile = remember(menu.imagePath) {
        muatBitmapAman(menu.imagePath)
    }
    val roundedModifier = modifier.clip(RoundedCornerShape(12.dp))

    if (bitmapDariFile != null) {
        Image(
            bitmap = bitmapDariFile.asImageBitmap(),
            contentDescription = menu.nama,
            contentScale = ContentScale.Fit,
            modifier = roundedModifier
        )
    } else {
        val gambarResId = dapatkanGambarMenu(menu)
        val isDefaultLogo = gambarResId == R.drawable.kopikas2
        Image(
            painter = painterResource(id = gambarResId),
            contentDescription = menu.nama,
            contentScale = if (isDefaultLogo) ContentScale.Crop else ContentScale.Fit,
            modifier = roundedModifier
        )
    }
}

@DrawableRes
fun dapatkanGambarMenu(menu: MenuItem): Int {
    val nama = menu.nama.lowercase()
    return when {
        "gula aren" in nama -> R.drawable.img_kopi_gula_aren
        "americano" in nama -> R.drawable.img_americano
        "matcha latte" in nama -> R.drawable.img_matcha_latte
        "caramel macchiato" in nama -> R.drawable.img_caramel_macchiato
        "croissant" in nama -> R.drawable.img_croissant_butter
        "kentang" in nama -> R.drawable.img_kentang_goreng
        "nasi ayam teriyaki" in nama -> R.drawable.img_nasi_ayam_teriyaki
        "lemon" in nama -> R.drawable.img_lemon_mint_squash
        else -> R.drawable.kopikas2
    }
}
