package com.example.laporkampus.ui.asisten

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.laporkampus.ai.SaranLaporan
import com.example.laporkampus.ui.komponen.KolomTeks

@Composable
fun LayarAsisten(
    viewModel: AsistenViewModel = viewModel { AsistenViewModel() },
    onPakaiSaran: (saran: SaranLaporan, deskripsi: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val deskripsi by viewModel.deskripsi.collectAsStateWithLifecycle()

    LayarAsistenKonten(
        deskripsi = deskripsi,
        uiState = uiState,
        modeDemo = viewModel.modeDemo,
        onUbahDeskripsi = viewModel::ubahDeskripsi,
        onMintaSaran = { viewModel.mintaSaran() },
        onPakaiSaran = { saran -> onPakaiSaran(saran, deskripsi) },
        onAbaikan = viewModel::abaikan,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarAsistenKonten(
    deskripsi: String,
    uiState: AsistenUiState,
    modeDemo: Boolean,
    onUbahDeskripsi: (String) -> Unit,
    onMintaSaran: () -> Unit,
    onPakaiSaran: (SaranLaporan) -> Unit,
    onAbaikan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sedangMemuat = uiState is AsistenUiState.Memuat

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Asisten AI") })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BannerAsisten(
                teks = "Catatan privasi: Tuliskan hanya detail kerusakan fasilitas. Jangan sertakan NIM, nama, atau nomor telepon.",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                textStyle = MaterialTheme.typography.bodySmall,
                testTag = "catatan_privasi",
            )

            if (modeDemo) {
                BannerAsisten(
                    teks = "Mode Demo aktif (GEMINI_API_KEY belum dikonfigurasi): saran dibuat secara deterministik di perangkat.",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    textStyle = MaterialTheme.typography.bodySmall,
                    testTag = "indikator_mode_demo",
                )
            }

            KolomTeks(
                label = "Deskripsi masalah",
                value = deskripsi,
                onValueChange = onUbahDeskripsi,
                placeholder = "Contoh: Proyektor di GKU 1 R201 mati total dan berbau hangus",
                singleLine = false,
                minLines = 3,
                maxLines = 6,
                enabled = !sedangMemuat,
                modifier = Modifier.testTag("input_deskripsi_asisten"),
            )

            Button(
                onClick = onMintaSaran,
                enabled = !sedangMemuat && deskripsi.isNotBlank(),
                modifier = Modifier.fillMaxWidth().testTag("tombol_minta_saran"),
            ) {
                if (sedangMemuat) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Menganalisis...")
                } else {
                    Text("Minta saran AI")
                }
            }

            when (uiState) {
                AsistenUiState.Kosong -> Unit
                AsistenUiState.Memuat -> {
                    BannerAsisten(
                        teks = "Sedang menyusun saran kategori, gedung, dan urgensi...",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        testTag = "status_memuat_asisten",
                    )
                }

                is AsistenUiState.Gagal -> {
                    BannerAsisten(
                        teks = uiState.pesan,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        textStyle = MaterialTheme.typography.bodyMedium,
                        testTag = "pesan_gagal_asisten",
                    )
                }

                is AsistenUiState.Saran -> {
                    KartuSaranAi(
                        saran = uiState.isi,
                        onPakai = { onPakaiSaran(uiState.isi) },
                        onAbaikan = onAbaikan,
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerAsisten(
    teks: String,
    containerColor: Color,
    contentColor: Color,
    textStyle: androidx.compose.ui.text.TextStyle,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier.fillMaxWidth().testTag(testTag),
    ) {
        Text(
            text = teks,
            style = textStyle,
            modifier = Modifier.padding(12.dp),
        )
    }
}

@Composable
private fun KartuSaranAi(
    saran: SaranLaporan,
    onPakai: () -> Unit,
    onAbaikan: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().testTag("kartu_saran_ai"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Saran AI",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            BarisSaran(label = "Kategori", nilai = saran.kategori)
            BarisSaran(label = "Gedung", nilai = saran.gedung)
            BarisSaran(label = "Urgensi", nilai = saran.urgensi)

            if (saran.alasan.isNotBlank()) {
                Text(
                    text = "Alasan: ${saran.alasan}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = "Laporan tidak dikirim otomatis. Anda dapat menyunting seluruh kolom di formulir sebelum mengirim.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onAbaikan,
                    modifier = Modifier.weight(1f).testTag("tombol_abaikan_saran"),
                ) {
                    Text("Abaikan")
                }
                Button(
                    onClick = onPakai,
                    modifier = Modifier.weight(1f).testTag("tombol_pakai_saran"),
                ) {
                    Text("Pakai")
                }
            }
        }
    }
}

@Composable
private fun BarisSaran(
    label: String,
    nilai: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
