package com.example.laporkampus.ui.daftar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.laporkampus.model.Laporan
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DaftarScreen(
    viewModel: DaftarViewModel = koinViewModel(),
    onPilihLaporan: (Laporan) -> Unit = {},
    onTambahLaporan: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DaftarKonten(
        state = state,
        onPilihLaporan = onPilihLaporan,
        onTambahLaporan = onTambahLaporan,
        onCobaLagi = viewModel::muat,
        modifier = modifier,
    )
}

@Composable
fun DaftarKonten(
    state: DaftarUiState,
    onPilihLaporan: (Laporan) -> Unit = {},
    onTambahLaporan: () -> Unit = {},
    onCobaLagi: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    when (state) {
        DaftarUiState.Memuat -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(modifier = Modifier.testTag("indikator_memuat"))
            }
        }

        is DaftarUiState.Berhasil -> {
            Column(modifier = modifier.fillMaxSize()) {
                state.pesanOffline?.let { pesan ->
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.fillMaxWidth().testTag("banner_offline"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = pesan,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onCobaLagi) {
                                Text("Coba lagi")
                            }
                        }
                    }
                }

                LayarDaftar(
                    daftarLaporan = state.laporan,
                    onPilihLaporan = onPilihLaporan,
                    onTambahLaporan = onTambahLaporan,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        is DaftarUiState.Gagal -> {
            PesanGagal(
                pesan = state.pesan,
                onCobaLagi = onCobaLagi,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun PesanGagal(
    pesan: String,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = pesan,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("pesan_gagal_daftar"),
            )
            Button(
                onClick = onCobaLagi,
                modifier = Modifier.testTag("tombol_coba_lagi"),
            ) {
                Text("Coba lagi")
            }
        }
    }
}
