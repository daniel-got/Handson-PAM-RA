package com.example.laporkampus.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.io.FilenameFilter

private val EKSTENSI_GAMBAR = setOf("jpg", "jpeg", "png")
internal const val BATAS_UKURAN_BERKAS_BYTES = 5L * 1024 * 1024

internal fun apakahBerkasGambarDidukung(namaBerkas: String): Boolean {
    val ekstensi = namaBerkas.substringAfterLast('.', "").lowercase()
    return ekstensi in EKSTENSI_GAMBAR
}

internal fun bacaByteGambarAman(
    berkas: File?,
    batasBytes: Long = BATAS_UKURAN_BERKAS_BYTES,
): ByteArray? {
    if (berkas == null || !berkas.isFile || !berkas.canRead()) return null
    if (!apakahBerkasGambarDidukung(berkas.name)) return null
    if (berkas.length() !in 1L..batasBytes) return null
    return runCatching { berkas.readBytes() }.getOrNull()?.takeIf { it.isNotEmpty() }
}

@Composable
actual fun rememberAmbilFoto(
    onHasil: (ByteArray?) -> Unit,
    onIzinDitolak: () -> Unit,
): () -> Unit {
    val onHasilTerkini by rememberUpdatedState(onHasil)
    return remember {
        {
            val dialog = FileDialog(null as Frame?, "Pilih foto bukti", FileDialog.LOAD).apply {
                filenameFilter = FilenameFilter { _, name -> apakahBerkasGambarDidukung(name) }
            }
            dialog.isVisible = true
            val dir = dialog.directory
            val nama = dialog.file
            val berkas = if (dir != null && nama != null) File(dir, nama) else null
            onHasilTerkini(bacaByteGambarAman(berkas))
        }
    }
}

@Composable
actual fun rememberBukaPengaturan(): (() -> Unit)? = null
