package com.example.laporkampus.platform

import androidx.compose.runtime.Composable

@Composable
expect fun rememberAmbilFoto(
    onHasil: (ByteArray?) -> Unit,
    onIzinDitolak: () -> Unit,
): () -> Unit

@Composable
expect fun rememberBukaPengaturan(): (() -> Unit)?
