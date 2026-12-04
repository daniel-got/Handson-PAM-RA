package com.itera.pam.p9.solusi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p9.hasCameraPermission

// Hands-on 2: Permission Check (Platform-Aware)

@Composable
fun Handson2ScreenSolusi() {
    var granted by remember { mutableStateOf(hasCameraPermission()) }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 2: Permission Check")
        Text(
            if (granted) {
                "Status izin kamera: DIBERIKAN (kamera dapat digunakan)"
            } else {
                "Status izin kamera: DITOLAK (izin kamera belum diberikan di Android)"
            }
        )
        Button(onClick = { granted = hasCameraPermission() }) {
            Text("Periksa Ulang Izin")
        }
    }
}
