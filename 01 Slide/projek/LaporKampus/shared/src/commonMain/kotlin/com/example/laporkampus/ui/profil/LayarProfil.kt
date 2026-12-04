package com.example.laporkampus.ui.profil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.laporkampus.IdentitasPembuat
import com.example.laporkampus.sapaan
import com.example.laporkampus.ui.komponen.KolomTeks
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LayarProfil(
    viewModel: ProfilViewModel? = koinViewModel(),
    modifier: Modifier = Modifier,
) {
    if (viewModel == null) {
        LayarProfilKonten(
            uiState = ProfilUiState(),
            onUbahNama = {},
            onSimpanNama = {},
            onUbahTemaGelap = {},
            modifier = modifier,
        )
        return
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LayarProfilKonten(
        uiState = uiState,
        onUbahNama = viewModel::ubahNamaInput,
        onSimpanNama = viewModel::simpanNama,
        onUbahTemaGelap = viewModel::ubahTemaGelap,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarProfilKonten(
    uiState: ProfilUiState,
    onUbahNama: (String) -> Unit,
    onSimpanNama: () -> Unit,
    onUbahTemaGelap: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val infoPlatform = remember { sapaan() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Profil") })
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
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "LaporKampus",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Pembuat: ${IdentitasPembuat.NAMA}",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = "NIM: ${IdentitasPembuat.NIM}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Platform Aktif",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = infoPlatform,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Preferensi",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )

                    KolomTeks(
                        label = "Nama Pelapor",
                        value = uiState.namaInput,
                        onValueChange = onUbahNama,
                        placeholder = IdentitasPembuat.NAMA,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Button(onClick = onSimpanNama) {
                            Text("Simpan nama")
                        }
                        uiState.pesan?.let { teks ->
                            Text(
                                text = teks,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Tema Gelap",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Switch(
                            checked = uiState.temaGelap,
                            onCheckedChange = onUbahTemaGelap,
                        )
                    }
                }
            }
        }
    }
}
