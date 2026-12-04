package com.example.laporkampus.ui.form

data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val kategori: String = "Lainnya",
    val urgensi: String = "Sedang",
    val deskripsi: String = "",
    val fotoBytes: ByteArray? = null,
    val izinKameraDitolak: Boolean = false,
    val sedangMengirim: Boolean = false,
    val pengirimanBerhasil: Boolean = false,
    val idLaporanBaru: Int? = null,
    val pesan: String? = null,
) {
    val adaFoto: Boolean
        get() = fotoBytes != null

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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FormLaporanUiState) return false
        return judul == other.judul &&
            lokasi == other.lokasi &&
            kategori == other.kategori &&
            urgensi == other.urgensi &&
            deskripsi == other.deskripsi &&
            fotoBytes.contentEquals(other.fotoBytes) &&
            izinKameraDitolak == other.izinKameraDitolak &&
            sedangMengirim == other.sedangMengirim &&
            pengirimanBerhasil == other.pengirimanBerhasil &&
            idLaporanBaru == other.idLaporanBaru &&
            pesan == other.pesan
    }

    override fun hashCode(): Int {
        var result = judul.hashCode()
        result = 31 * result + lokasi.hashCode()
        result = 31 * result + kategori.hashCode()
        result = 31 * result + urgensi.hashCode()
        result = 31 * result + deskripsi.hashCode()
        result = 31 * result + (fotoBytes?.contentHashCode() ?: 0)
        result = 31 * result + izinKameraDitolak.hashCode()
        result = 31 * result + sedangMengirim.hashCode()
        result = 31 * result + pengirimanBerhasil.hashCode()
        result = 31 * result + (idLaporanBaru ?: 0)
        result = 31 * result + (pesan?.hashCode() ?: 0)
        return result
    }

    companion object {
        const val MINIMAL_JUDUL = 3
    }
}
