package com.example.laporkampus.platform

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream

@Composable
actual fun rememberAmbilFoto(
    onHasil: (ByteArray?) -> Unit,
    onIzinDitolak: () -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val onHasilTerkini by rememberUpdatedState(onHasil)
    val onIzinDitolakTerkini by rememberUpdatedState(onIzinDitolak)

    val peluncurKamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        val bytes = bitmap?.let { b ->
            ByteArrayOutputStream().use { keluar ->
                b.compress(Bitmap.CompressFormat.JPEG, 85, keluar)
                keluar.toByteArray()
            }
        }
        onHasilTerkini(bytes)
    }

    val bukaKameraAman = remember(peluncurKamera) {
        {
            runCatching { peluncurKamera.launch(null) }
                .onFailure { onHasilTerkini(null) }
        }
    }

    val peluncurIzin = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { diizinkan ->
        if (diizinkan) {
            bukaKameraAman()
        } else {
            onIzinDitolakTerkini()
        }
    }

    return remember(context, bukaKameraAman, peluncurIzin) {
        {
            val sudahDiizinkan = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED
            if (sudahDiizinkan) {
                bukaKameraAman()
            } else {
                peluncurIzin.launch(Manifest.permission.CAMERA)
            }
        }
    }
}

@Composable
actual fun rememberBukaPengaturan(): (() -> Unit)? {
    val context = LocalContext.current
    return remember(context) {
        {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
