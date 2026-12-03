package com.example.laporkampus.ui.daftar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.ui.komponen.IkonKampus
import com.example.laporkampus.ui.komponen.KartuLaporan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarDaftar(
    daftarLaporan: List<Laporan>,
    onPilihLaporan: (Laporan) -> Unit = {},
    onTambahLaporan: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier,
) {
    var filterAktif by rememberSaveable { mutableStateOf(FilterStatus.SEMUA) }
    val jumlahAktif = remember(daftarLaporan) { hitungLaporanAktif(daftarLaporan) }
    val daftarTersaring = remember(daftarLaporan, filterAktif) {
        saringDanUrutkan(daftarLaporan, filterAktif)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "LaporKampus",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "$jumlahAktif laporan aktif",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onTambahLaporan,
                icon = {
                    Icon(
                        imageVector = IkonKampus.Tambah,
                        contentDescription = null,
                    )
                },
                text = { Text("Lapor") },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = FilterStatus.entries,
                    key = { it.name },
                ) { filter ->
                    FilterChip(
                        selected = filter == filterAktif,
                        onClick = { filterAktif = filter },
                        label = { Text(filter.label) },
                    )
                }
            }

            DaftarLaporan(
                daftar = daftarTersaring,
                onPilihLaporan = onPilihLaporan,
                pesanKosong = if (filterAktif == FilterStatus.SEMUA) {
                    "Belum ada laporan."
                } else {
                    "Belum ada laporan untuk filter ini."
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun DaftarLaporan(
    daftar: List<Laporan>,
    onPilihLaporan: (Laporan) -> Unit,
    pesanKosong: String = "Belum ada laporan.",
    modifier: Modifier = Modifier,
) {
    if (daftar.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = pesanKosong,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = 88.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = daftar,
            key = { it.id },
        ) { laporan ->
            KartuLaporan(
                laporan = laporan,
                catatan = laporan.deskripsi.ifBlank { null },
                onKlik = { onPilihLaporan(laporan) },
            )
        }
    }
}
