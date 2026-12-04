package com.example.laporkampus.ui.komponen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun KolomTeks(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String? = null,
    teksPendukung: String? = null,
    batasKarakter: Int? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    enabled: Boolean = true,
    isError: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val infoPendukung = when {
        batasKarakter != null && !teksPendukung.isNullOrBlank() ->
            "$teksPendukung (${value.length}/$batasKarakter)"
        batasKarakter != null -> "${value.length}/$batasKarakter"
        else -> teksPendukung
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { teks -> { Text(teks) } },
        supportingText = infoPendukung?.let { teks -> { Text(teks) } },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        enabled = enabled,
        isError = isError,
        modifier = modifier.fillMaxWidth(),
    )
}

