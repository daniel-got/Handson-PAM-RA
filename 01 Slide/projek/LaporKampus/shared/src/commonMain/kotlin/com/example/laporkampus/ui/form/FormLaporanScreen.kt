package com.example.laporkampus.ui.form

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.laporkampus.model.GEDUNG
import com.example.laporkampus.model.KATEGORI
import com.example.laporkampus.model.URGENSI
import com.example.laporkampus.platform.rememberAmbilFoto
import com.example.laporkampus.platform.rememberBukaPengaturan
import com.example.laporkampus.ui.komponen.IkonKampus
import com.example.laporkampus.ui.komponen.KolomTeks

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormLaporanScreen(
    viewModel: FormLaporanViewModel = viewModel { FormLaporanViewModel() },
    onKembali: () -> Unit = {},
    onBerhasilKirim: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ambilFoto = rememberAmbilFoto(
        onHasil = viewModel::lampirkanFoto,
        onIzinDitolak = viewModel::tandaiIzinKameraDitolak,
    )
    val bukaPengaturan = rememberBukaPengaturan()

    LaunchedEffect(uiState.idLaporanBaru) {
        val idBaru = uiState.idLaporanBaru
        if (idBaru != null) {
            onBerhasilKirim(idBaru)
        }
    }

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
                value = uiState.judul,
                onValueChange = viewModel::ubahJudul,
                placeholder = "Contoh: Proyektor mati total",
                teksPendukung = uiState.pesanGalatJudul
                    ?: "Wajib diisi, minimal ${FormLaporanUiState.MINIMAL_JUDUL} karakter",
                batasKarakter = FormLaporanViewModel.BATAS_JUDUL,
                enabled = !uiState.sedangMengirim,
                isError = uiState.pesanGalatJudul != null,
                modifier = Modifier.testTag("input_judul"),
            )

            KolomTeks(
                label = "Lokasi",
                value = uiState.lokasi,
                onValueChange = viewModel::ubahLokasi,
                placeholder = "Contoh: GKU 1 R201",
                teksPendukung = "Wajib diisi",
                enabled = !uiState.sedangMengirim,
                modifier = Modifier.testTag("input_lokasi"),
            )

            PilihanChip(
                judul = "Gedung ITERA",
                pilihan = GEDUNG,
                terpilih = GEDUNG.firstOrNull {
                    uiState.lokasi.equals(it, ignoreCase = true) ||
                        uiState.lokasi.startsWith("$it ", ignoreCase = true)
                }.orEmpty(),
                enabled = !uiState.sedangMengirim,
                onPilih = viewModel::ubahLokasi,
            )

            PilihanChip(
                judul = "Kategori",
                pilihan = KATEGORI,
                terpilih = uiState.kategori,
                enabled = !uiState.sedangMengirim,
                onPilih = viewModel::ubahKategori,
            )

            PilihanChip(
                judul = "Urgensi",
                pilihan = URGENSI,
                terpilih = uiState.urgensi,
                enabled = !uiState.sedangMengirim,
                onPilih = viewModel::ubahUrgensi,
            )

            KolomTeks(
                label = "Deskripsi",
                value = uiState.deskripsi,
                onValueChange = viewModel::ubahDeskripsi,
                placeholder = "Jelaskan detail kerusakan (opsional)",
                singleLine = false,
                minLines = 3,
                maxLines = 5,
                enabled = !uiState.sedangMengirim,
                modifier = Modifier.testTag("input_deskripsi"),
            )

            BagianFoto(
                fotoBytes = uiState.fotoBytes,
                izinKameraDitolak = uiState.izinKameraDitolak,
                enabled = !uiState.sedangMengirim,
                onAmbilFoto = ambilFoto,
                onHapusFoto = viewModel::hapusFoto,
                onBukaPengaturan = bukaPengaturan,
            )

            uiState.pesan?.let { pesan ->
                val sukses = uiState.pengirimanBerhasil
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (sukses) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = if (sukses) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
                    modifier = Modifier.fillMaxWidth().testTag("pesan_form"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = pesan,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        if (sukses) {
                            TextButton(onClick = onKembali) {
                                Text("Lihat daftar")
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = viewModel::kosongkan,
                    enabled = !uiState.sedangMengirim,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Kosongkan")
                }

                Button(
                    onClick = viewModel::kirim,
                    enabled = uiState.bisaKirim,
                    modifier = Modifier.weight(1f).testTag("tombol_kirim"),
                ) {
                    if (uiState.sedangMengirim) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mengirim...")
                    } else {
                        Text("Kirim")
                    }
                }
            }
        }
    }
}

@Composable
private fun BagianFoto(
    fotoBytes: ByteArray?,
    izinKameraDitolak: Boolean,
    enabled: Boolean,
    onAmbilFoto: () -> Unit,
    onHapusFoto: () -> Unit,
    onBukaPengaturan: (() -> Unit)?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Foto bukti (opsional)",
            style = MaterialTheme.typography.labelLarge,
        )

        if (fotoBytes != null) {
            val pratinjauBitmap = remember(fotoBytes) {
                runCatching { fotoBytes.decodeToImageBitmap() }.getOrNull()
            }
            val ukuranTeks = if (fotoBytes.size >= 1024) {
                "${fotoBytes.size / 1024} KB"
            } else {
                "${fotoBytes.size} B"
            }
            KartuSekunderFoto(testTag = "pratinjau_foto") {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (pratinjauBitmap != null) {
                        Image(
                            bitmap = pratinjauBitmap,
                            contentDescription = "Pratinjau foto bukti",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = IkonKampus.Foto,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Foto terlampir ($ukuranTeks)",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onAmbilFoto,
                    enabled = enabled,
                    modifier = Modifier.weight(1f).testTag("tombol_ganti_foto"),
                ) {
                    Text("Ganti foto")
                }
                TextButton(
                    onClick = onHapusFoto,
                    enabled = enabled,
                    modifier = Modifier.testTag("tombol_hapus_foto"),
                ) {
                    Text("Hapus foto")
                }
            }
        } else {
            OutlinedButton(
                onClick = onAmbilFoto,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth().testTag("tombol_ambil_foto"),
            ) {
                Icon(
                    imageVector = IkonKampus.Foto,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ambil foto bukti")
            }
        }

        if (izinKameraDitolak) {
            KartuSekunderFoto(testTag = "pesan_izin_kamera") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Tanpa foto, laporan tetap terkirim.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    if (onBukaPengaturan != null) {
                        TextButton(
                            onClick = onBukaPengaturan,
                            modifier = Modifier.testTag("tombol_buka_pengaturan"),
                        ) {
                            Text("Buka Pengaturan")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuSekunderFoto(
    testTag: String,
    konten: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.fillMaxWidth().testTag(testTag),
        content = konten,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PilihanChip(
    judul: String,
    pilihan: List<String>,
    terpilih: String,
    enabled: Boolean,
    onPilih: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = judul,
            style = MaterialTheme.typography.labelLarge,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            pilihan.forEach { item ->
                FilterChip(
                    selected = item == terpilih,
                    onClick = { onPilih(item) },
                    enabled = enabled,
                    label = { Text(item) },
                )
            }
        }
    }
}
