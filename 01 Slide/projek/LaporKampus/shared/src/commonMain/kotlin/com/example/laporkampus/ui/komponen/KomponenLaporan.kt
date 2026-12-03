package com.example.laporkampus.ui.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import com.example.laporkampus.model.adaFoto
import com.example.laporkampus.model.label

@Composable
fun LabelStatus(
    status: StatusLaporan,
    modifier: Modifier = Modifier,
) {
    val (warnaLatar, warnaTeks) = when (status) {
        StatusLaporan.Baru -> Color(0xFFFFF3CD) to Color(0xFF7A4F01)
        is StatusLaporan.Diproses -> Color(0xFFD6E4FF) to Color(0xFF1939B7)
        is StatusLaporan.Selesai -> Color(0xFFD8F5E3) to Color(0xFF14532D)
        is StatusLaporan.Ditolak -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = warnaLatar,
        contentColor = warnaTeks,
    ) {
        Text(
            text = status.label(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun BarisLokasi(
    lokasi: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = IkonKampus.Lokasi,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = lokasi,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun FotoLaporan(
    fotoUrl: String?,
    adaFoto: Boolean = !fotoUrl.isNullOrBlank(),
    modifier: Modifier = Modifier,
) {
    val warnaLatar = if (adaFoto) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    }
    val warnaKonten = if (adaFoto) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp),
        shape = RoundedCornerShape(12.dp),
        color = warnaLatar,
        contentColor = warnaKonten,
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = IkonKampus.Foto,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = when {
                        !fotoUrl.isNullOrBlank() -> "Foto bukti: $fotoUrl"
                        adaFoto -> "Foto bukti terlampir"
                        else -> "Belum ada foto"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun KartuLaporan(
    laporan: Laporan,
    ringkas: Boolean = false,
    catatan: String? = null,
    onKlik: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        onClick = onKlik,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LabelStatus(status = laporan.status)

            Text(
                text = laporan.judul,
                style = MaterialTheme.typography.titleMedium,
                maxLines = if (ringkas) 1 else 2,
                overflow = TextOverflow.Ellipsis,
            )

            BarisLokasi(lokasi = laporan.lokasi)

            if (!ringkas) {
                FotoLaporan(
                    fotoUrl = laporan.fotoUrl,
                    adaFoto = laporan.adaFoto(),
                )
            }

            if (!catatan.isNullOrBlank()) {
                Text(
                    text = catatan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
