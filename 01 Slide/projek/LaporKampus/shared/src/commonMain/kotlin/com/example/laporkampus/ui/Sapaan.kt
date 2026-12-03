package com.example.laporkampus.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp

@Composable
fun SapaanPelapor(
    nama: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "Halo, $nama",
        fontSize = 24.sp,
        modifier = modifier,
    )
}
