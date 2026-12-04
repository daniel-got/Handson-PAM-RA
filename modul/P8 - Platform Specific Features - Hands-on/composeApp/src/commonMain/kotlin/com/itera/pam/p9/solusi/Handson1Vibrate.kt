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
import com.itera.pam.p9.getPlatformName
import com.itera.pam.p9.vibrate

// Hands-on 1: expect/actual Lanjutan — Getar Perangkat

@Composable
fun Handson1ScreenSolusi() {
    var info by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Hands-on 1: Getar Perangkat (expect/actual)")
        Text("Android & iOS bergetar sungguhan, sedangkan Desktop hanya mencetak log ke console.")
        Button(onClick = {
            vibrate()
            info = "vibrate() dipanggil di ${getPlatformName()}"
        }) {
            Text("Getar!")
        }
        if (info.isNotEmpty()) {
            Text(info)
        }
    }
}
