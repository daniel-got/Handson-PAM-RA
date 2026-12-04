package com.example.laporkampus.ai

class AsistenPalsu(
    override val modeDemo: Boolean = true,
) : AsistenLaporan {

    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (isi.isBlank()) {
            return Result.failure(IllegalArgumentException("Deskripsi masalah tidak boleh kosong."))
        }

        val teks = isi.lowercase()
        val kategori = tentukanKategori(teks)
        val gedung = tentukanGedung(teks)
        val urgensi = tentukanUrgensi(teks)
        val alasan = when (urgensi) {
            "Tinggi" -> "Terdeteksi indikasi bahaya atau gangguan berat pada $kategori di $gedung sehingga perlu penanganan cepat."
            "Rendah" -> "Gangguan ringan pada $kategori di $gedung yang dapat dijadwalkan untuk perbaikan rutin."
            else -> "Masalah $kategori di $gedung mengganggu aktivitas perkuliahan dan perlu ditangani teknisi."
        }

        return Result.success(
            SaranLaporan(
                kategori = kategori,
                gedung = gedung,
                urgensi = urgensi,
                alasan = alasan,
            ),
        )
    }

    private fun tentukanKategori(teks: String): String = when {
        teks.mengandungSalahSatu("proyektor", "infocus", "lcd", "hdmi", "layar") -> "Proyektor"
        teks.mengandungSalahSatu("korslet", "listrik", "lampu", "saklar", "stopkontak", "colokan", "kabel", "padam", "mcb") -> "Listrik"
        teks.mengandungSalahSatu("ac", "pendingin", "freon", "dingin", "panas", "hawa") -> "AC"
        teks.mengandungSalahSatu("keran", "kran", "air", "toilet", "wc", "wastafel", "pipa", "mampet", "kloset", "sanitasi") -> "Air & Sanitasi"
        teks.mengandungSalahSatu("wifi", "internet", "jaringan", "lan", "router", "koneksi", "sinyal") -> "Jaringan"
        teks.mengandungSalahSatu("pintu", "jendela", "meja", "kursi", "plafon", "atap", "dinding", "lantai", "retak", "engsel", "kunci") -> "Bangunan"
        else -> "Lainnya"
    }

    private fun tentukanGedung(teks: String): String = when {
        teks.mengandungSalahSatu("gku 1", "gku1") -> "GKU 1"
        teks.mengandungSalahSatu("gku 2", "gku2") -> "GKU 2"
        teks.mengandungSalahSatu("labtek 1", "labtek1") -> "Labtek 1"
        teks.mengandungSalahSatu("labtek 2", "labtek2") -> "Labtek 2"
        teks.mengandungSalahSatu("labtek 3", "labtek3") -> "Labtek 3"
        teks.mengandungSalahSatu("perpustakaan", "perpus") -> "Perpustakaan"
        teks.contains("gedung c") -> "Gedung C"
        teks.contains("gedung d") -> "Gedung D"
        else -> "Lainnya"
    }

    private fun tentukanUrgensi(teks: String): String = when {
        teks.mengandungSalahSatu(
            "korslet",
            "asap",
            "hangus",
            "api",
            "terbakar",
            "bau gas",
            "banjir",
            "plafon jatuh",
            "roboh",
            "bahaya",
            "kesetrum",
            "pecah",
            "mati total",
            "ujian",
        ) -> "Tinggi"

        teks.mengandungSalahSatu("kotor", "cat", "renggang", "berdecit", "kurang dingin", "agak") -> "Rendah"
        else -> "Sedang"
    }

    private fun String.mengandungSalahSatu(vararg kata: String): Boolean =
        kata.any { contains(it) }
}

class AsistenGagal(
    private val pesan: String = "Gagal meminta saran AI (simulasi gagal).",
    override val modeDemo: Boolean = false,
) : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> =
        Result.failure(IllegalStateException(pesan))
}
