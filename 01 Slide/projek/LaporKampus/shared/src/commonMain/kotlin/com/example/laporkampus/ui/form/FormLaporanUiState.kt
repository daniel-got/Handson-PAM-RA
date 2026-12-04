package com.example.laporkampus.ui.form

data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val kategori: String = "Lainnya",
    val urgensi: String = "Sedang",
    val deskripsi: String = "",
    val sedangMengirim: Boolean = false,
    val pengirimanBerhasil: Boolean = false,
    val idLaporanBaru: Int? = null,
    val pesan: String? = null,
) {
    val pesanGalatJudul: String?
        get() = if (judul.isNotEmpty() && judul.trim().length < MINIMAL_JUDUL) {
            "Judul minimal $MINIMAL_JUDUL karakter"
        } else {
            null
        }

    val bisaKirim: Boolean
        get() = judul.trim().length >= MINIMAL_JUDUL &&
            lokasi.isNotBlank() &&
            !sedangMengirim

    companion object {
        const val MINIMAL_JUDUL = 3
    }
}
