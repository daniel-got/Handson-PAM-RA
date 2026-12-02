package com.example.laporkampus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview
@Composable
fun App() {
    MaterialTheme {
        var tampilPlatform by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Text(
                text = "LaporKampus",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "${IdentitasPembuat.NAMA} (${IdentitasPembuat.NIM})",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(onClick = { tampilPlatform = !tampilPlatform }) {
                Text("Cek platform")
            }
            AnimatedVisibility(tampilPlatform) {
                Text(sapaan())
            }
        }
    }
}