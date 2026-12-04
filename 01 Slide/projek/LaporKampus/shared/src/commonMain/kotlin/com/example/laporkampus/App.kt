package com.example.laporkampus

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.model.ringkas
import com.example.laporkampus.ui.daftar.LayarDaftar
import com.example.laporkampus.ui.form.FormLaporan
import kotlinx.coroutines.launch

@Preview
@Composable
fun App() {
    MaterialTheme {
        val sumber = remember { SumberLaporanPalsu() }
        val daftarLaporan by sumber.pantauSemua().collectAsState(initial = emptyList())
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        var tampilkanForm by rememberSaveable { mutableStateOf(false) }

        if (tampilkanForm) {
            FormLaporan(
                onKembali = { tampilkanForm = false },
            )
        } else {
            LayarDaftar(
                daftarLaporan = daftarLaporan,
                snackbarHostState = snackbarHostState,
                onPilihLaporan = { laporan ->
                    scope.launch {
                        snackbarHostState.showSnackbar(laporan.ringkas())
                    }
                },
                onTambahLaporan = { tampilkanForm = true },
            )
        }
    }
}
