package com.example.laporkampus.ui.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.laporkampus.ui.komponen.IkonKampus
import com.example.laporkampus.ui.komponen.KolomTeks

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormLaporan(
    onKembali: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var judul by rememberSaveable { mutableStateOf("") }
    var lokasi by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Buat Laporan") },
                navigationIcon = {
                    IconButton(onClick = onKembali) {
                        Icon(
                            imageVector = IkonKampus.Kembali,
                            contentDescription = "Kembali",
                        )
                    }
                },
            )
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
            KolomTeks(
                label = "Judul",
                value = judul,
                onValueChange = { judul = it },
                placeholder = "Contoh: Proyektor mati total",
                batasKarakter = 40,
            )

            KolomTeks(
                label = "Lokasi",
                value = lokasi,
                onValueChange = { lokasi = it },
                placeholder = "Contoh: GKU 1 R201",
            )

            KolomTeks(
                label = "Deskripsi",
                value = deskripsi,
                onValueChange = { deskripsi = it },
                placeholder = "Jelaskan detail kerusakan (opsional)",
                singleLine = false,
                minLines = 3,
                maxLines = 5,
            )

            if (judul.isNotBlank() || lokasi.isNotBlank()) {
                Text(
                    text = "Pratinjau: $judul di $lokasi",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            OutlinedButton(
                onClick = {
                    judul = ""
                    lokasi = ""
                    deskripsi = ""
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Kosongkan")
            }
        }
    }
}
