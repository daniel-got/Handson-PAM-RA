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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.laporkampus.data.PenyimpananLaporan
import com.example.laporkampus.model.ringkas
import com.example.laporkampus.ui.daftar.LayarDaftar
import com.example.laporkampus.ui.form.FormLaporanScreen
import com.example.laporkampus.ui.form.FormLaporanViewModel
import kotlinx.coroutines.launch

@Preview
@Composable
fun App() {
    MaterialTheme {
        val formViewModel: FormLaporanViewModel = viewModel {
            FormLaporanViewModel(PenyimpananLaporan)
        }
        val daftarLaporan by PenyimpananLaporan.pantauSemua().collectAsState(initial = emptyList())
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        var tampilkanForm by rememberSaveable { mutableStateOf(false) }

        if (tampilkanForm) {
            FormLaporanScreen(
                viewModel = formViewModel,
                onKembali = {
                    formViewModel.bersihkanPesan()
                    tampilkanForm = false
                },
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
                onTambahLaporan = {
                    formViewModel.bersihkanPesan()
                    tampilkanForm = true
                },
            )
        }
    }
}
