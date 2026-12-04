package com.example.laporkampus.di

import com.example.laporkampus.IdentitasPembuat
import com.example.laporkampus.ai.AsistenLaporan
import com.example.laporkampus.ai.AsistenPalsu
import com.example.laporkampus.ai.buatAsistenDefault
import com.example.laporkampus.data.DriverFactory
import com.example.laporkampus.data.LaporanApi
import com.example.laporkampus.data.PengaturanAplikasi
import com.example.laporkampus.data.PengaturanSqlDelight
import com.example.laporkampus.data.PengaturanSumber
import com.example.laporkampus.data.PenyimpanDraf
import com.example.laporkampus.data.PenyimpanDrafSqlDelight
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.SumberLaporanOffline
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.data.buatClient
import com.example.laporkampus.db.LaporKampusDb
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.ui.asisten.AsistenViewModel
import com.example.laporkampus.ui.daftar.DaftarViewModel
import com.example.laporkampus.ui.detail.DetailViewModel
import com.example.laporkampus.ui.form.FormLaporanViewModel
import com.example.laporkampus.ui.profil.ProfilViewModel
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

private class PengaturanMemori : PengaturanSumber {
    private val aliran = MutableStateFlow(PengaturanAplikasi())
    override fun pantau(): Flow<PengaturanAplikasi> = aliran
    override suspend fun simpanNama(nama: String) {
        aliran.update { it.copy(namaPelapor = nama.trim().ifBlank { IdentitasPembuat.NAMA }) }
    }
    override suspend fun ubahTemaGelap(gelap: Boolean) {
        aliran.update { it.copy(temaGelap = gelap) }
    }
}

val dataModule: Module = module {
    single<LaporKampusDb> { LaporKampusDb(get<DriverFactory>().createDriver()) }
    single<HttpClient> { buatClient() }
    single<LaporanApi> { LaporanApi(get()) }
    single<Sumber<Laporan>> { SumberLaporanOffline(get(), get()) }
    single<PenyimpanDraf> { PenyimpanDrafSqlDelight(get<LaporKampusDb>().drafQueries) }
    single<PengaturanSumber> { PengaturanSqlDelight(get<LaporKampusDb>().pengaturanQueries) }
    single<AsistenLaporan> { buatAsistenDefault(get()) }
}

val uiModule: Module = module {
    viewModel { DaftarViewModel(get()) }
    viewModel { FormLaporanViewModel(get(), getOrNull()) }
    viewModel { AsistenViewModel(get()) }
    viewModel { ProfilViewModel(get()) }
    viewModel { (id: Int) -> DetailViewModel(id = id, sumber = get()) }
}

internal val modulPreview: Module = module {
    single<Sumber<Laporan>> { SumberLaporanPalsu() }
    single<PengaturanSumber> { PengaturanMemori() }
    single<AsistenLaporan> { AsistenPalsu() }
}
