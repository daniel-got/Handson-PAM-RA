# LaporKampus

Aplikasi pelaporan kerusakan fasilitas kampus **ITERA** lintas platform (Android, Desktop JVM, dan iOS) berbasis Kotlin Multiplatform & Compose Multiplatform untuk cakupan modul **P1–P10**.

- **Pembuat:** Daniel Calvin Simanjuntak
- **NIM:** 123140004
- **Package Root:** `com.example.laporkampus` (`:shared`, `:androidApp`, `:desktopApp`, `:iosApp`)

---

## Cara Menjalankan Aplikasi & Test

### Menjalankan Aplikasi
- **Android (debug APK):** `./gradlew :androidApp:assembleDebug`
- **Desktop JVM:** `./gradlew :desktopApp:run` (atau `./gradlew :desktopApp:hotRun --auto`)
- **iOS:** Buka direktori [iosApp](./iosApp) di Xcode dan jalankan pada Simulator/Perangkat iOS.

### Menjalankan Suite Test Otomatis
Seluruh unit test dan Compose UI test berjalan **100% offline** tanpa emulator maupun `GEMINI_API_KEY`:
- **Unit Test + Compose UI Test (Desktop JVM):** `./gradlew :shared:jvmTest`
- **Unit Test Android Host:** `./gradlew :shared:testAndroidHostTest`
- **Test iOS Simulator:** `./gradlew :shared:iosSimulatorArm64Test`

---

## Arsitektur & Peta Navigasi (5 Layar)

Aplikasi menggunakan pola **MVVM + Unidirectional Data Flow** dengan rute `@Serializable` *type-safe* di `shared/src/commonMain/kotlin/com/example/laporkampus/nav/Rute.kt`:

| Rute | Layar | Peran |
| --- | --- | --- |
| `RuteBeranda` | `DaftarScreen` / `LayarDaftar` | Daftar laporan terbaru, filter status, ringkasan aktif, dan FAB `"Lapor"` |
| `RuteDetail(id: Int)` | `LayarDetail` | Memantau detail laporan berdasarkan `id` dari sumber reaktif |
| `RuteForm(kategori, lokasi, urgensi, deskripsi)` | `FormLaporanScreen` | Formulir buat laporan baru, lampiran foto, auto-save draf, dan praisian dari Saran AI |
| `RuteAsisten` | `LayarAsisten` | Asisten AI untuk klasifikasi masalah fasilitas ke kartu `"Saran AI"` |
| `RuteProfil` | `LayarProfil` | Identitas pembuat, info platform (`expect`/`actual`), nama pelapor, dan tema gelap |

Tab utama (`Beranda`, `Asisten`, `Profil`) dihubungkan oleh `NavigationBar` menggunakan `pindahTab(nav, rute)` (`popUpTo` dengan `saveState = true`, `launchSingleTop = true`, `restoreState = true`) agar back stack tidak menumpuk.

---

## Jaringan REST API & Offline-First SQLDelight

### Integrasi Ktor REST API
- **Base URL:** `https://jsonplaceholder.typicode.com`
- **Endpoint yang digunakan (`LaporanApi`):**
  - `GET /posts?_limit=12` → dipetakan deterministik via `LaporanDto.keLaporan()` ke daftar kerusakan fasilitas ITERA.
  - `GET /posts/{id}` → mengambil satu item laporan berdasarkan ID.
  - `POST /posts` → mengirim `LaporanBaruDto` saat pelapor menekan `"Kirim"`.
- **Konfigurasi `HttpClient` (`buatClient`):** `ContentNegotiation` (`Json { ignoreUnknownKeys = true }`), `HttpTimeout` (`requestTimeoutMillis = 10_000`), dan `expectSuccess = true`.
- **State UI Daftar (`DaftarUiState`):** `Memuat`, `Berhasil(laporan, pesanOffline)`, dan `Gagal(pesan)` beserta tombol `"Coba lagi"`.

### Penyimpanan Lokal SQLDelight (`LaporKampusDb`)
- **Tabel `LaporanEntity` (`Laporan.sq`):** Menyimpan daftar laporan secara lokal dengan flag `isLokal`. UI selalu mengamati database melalui `Flow` (`pantauSemua()` / `pantau(id)`). Saat `segarkan()` berhasil, data non-lokal diperbarui secara transaksional sambil menjaga laporan buatan pengguna (`isLokal = 1`). Jika jaringan gagal saat cache tersedia, layar menampilkan banner `"Offline. Menampilkan data terakhir."`.
- **Tabel `Draf` (`Draf.sq`):** Menyimpan otomatis ketikan formulir (`FormLaporanViewModel`) setelah jeda *debounce* 500 ms, memulihkannya saat form dibuka kembali, dan menghapusnya setelah laporan terkirim.
- **Tabel `Pengaturan` (`Pengaturan.sq`):** Menyimpan `namaPelapor` dan preferensi `temaGelap`.

---

## Fitur Khusus Platform: Kamera & Izin (`rememberAmbilFoto`)

Kontrak `@Composable expect fun rememberAmbilFoto(onHasil, onIzinDitolak): () -> Unit` diimplementasikan per platform:
- **Android (`androidMain`):** Meminta izin `android.permission.CAMERA` hanya saat tombol `"Ambil foto bukti"` ditekan (`RequestPermission` + `TakePicturePreview`). Jika ditolak, form menampilkan `"Tanpa foto, laporan tetap terkirim."` dan tombol opsional `"Buka Pengaturan"` tanpa menghalangi tombol `"Kirim"`.
- **Desktop JVM (`jvmMain`):** Membuka dialog pemilih berkas native (`java.awt.FileDialog`) terfilter `.jpg`, `.jpeg`, `.png` dan membaca byte gambar dengan aman.
- **iOS (`iosMain` & `Info.plist`):** Mendeklarasikan `NSCameraUsageDescription` di `iosApp/iosApp/Info.plist` serta implementasi `actual` yang mendukung pengambilan gambar dan pembukaan pengaturan aplikasi.

---

## Integrasi AI Gemini (P9)

### Konfigurasi Kunci API (Tanpa Hardcode)
1. Tambahkan baris berikut pada berkas `local.properties` di root repo (sudah ada di `.gitignore`) atau set sebagai environment variable `GEMINI_API_KEY`:
   ```properties
   GEMINI_API_KEY=kunci_api_gemini_anda
   ```
2. Task Gradle `generateKonfigAi` di `shared/build.gradle.kts` menghasilkan `KonfigAi.kt` di direktori `shared/build/generated/konfig/`.
3. Jika `GEMINI_API_KEY` kosong, DI Koin (`buatAsistenDefault`) otomatis beralih ke `AsistenPalsu` (*Mode Demo* deterministik) sehingga aplikasi dan seluruh test tetap berjalan normal.

### Desain Prompt 4 Bagian (`susunPrompt`)
Terletak di `shared/src/commonMain/kotlin/com/example/laporkampus/ai/Prompt.kt`:
1. **Peran:** Asisten petugas fasilitas kampus ITERA untuk mengelompokkan laporan kerusakan.
2. **Konteks & Aturan:** Daftar resmi `GEDUNG`, `KATEGORI`, `URGENSI`, aturan penetapan `"Tinggi"` untuk bahaya keselamatan (korsleting, bau asap/gas, plafon rawan jatuh, kebocoran dekat instalasi listrik), serta instruksi privasi agar tidak memproses data pribadi (NIM, nama, nomor HP).
3. **Format JSON Ketat:** Instruksi mengeluarkan satu objek JSON valid dengan kunci `kategori`, `gedung`, `urgensi`, dan `alasan`.
4. **Contoh Few-Shot + Input:** Contoh input-output lalu `deskripsi` pelapor diletakkan di bagian paling akhir.

### Skema JSON Keluaran (`SKEMA_SARAN`)
Didefinisikan di `shared/src/commonMain/kotlin/com/example/laporkampus/ai/Skema.kt` dan dikirim ke `generationConfig` (`responseMimeType = "application/json"`, `responseSchema = SKEMA_SARAN`):
```json
{
  "type": "OBJECT",
  "properties": {
    "kategori": { "type": "STRING", "enum": ["AC", "Listrik", "Proyektor", "Air & Sanitasi", "Bangunan", "Jaringan", "Lainnya"] },
    "gedung": { "type": "STRING", "enum": ["GKU 1", "GKU 2", "Labtek 1", "Labtek 2", "Labtek 3", "Perpustakaan", "Gedung C", "Gedung D", "Lainnya"] },
    "urgensi": { "type": "STRING", "enum": ["Rendah", "Sedang", "Tinggi"] },
    "alasan": { "type": "STRING" }
  },
  "required": ["kategori", "gedung", "urgensi"]
}
```
Hasil ditampilkan pada kartu `"Saran AI"` yang tidak pernah mengirim laporan secara otomatis: tombol `"Pakai"` meneruskan saran ke `RuteForm` agar dapat diedit sebelum `"Kirim"`, sedangkan `"Abaikan"` menutup kartu kembali ke `Kosong`.

### Tabel Evaluasi 10 Kasus Uji Asisten AI
Evaluasi 10 skenario kerusakan fasilitas kampus ITERA terhadap label rujukan (klasifikasi lokal deterministik via `AsistenPalsu` dalam mode offline/demo):

| No | Deskripsi Masukan | Target Kategori | Target Gedung | Target Urgensi |
| --- | --- | --- | --- | --- |
| 1 | Proyektor di GKU 1 R201 mati total saat ujian | `Proyektor` | `GKU 1` | `Tinggi` |
| 2 | Kabel listrik di Labtek 2 korsleting dan bau asap | `Listrik` | `Labtek 2` | `Tinggi` |
| 3 | AC di GKU 2 R305 kurang dingin | `AC` | `GKU 2` | `Rendah` |
| 4 | Keran wastafel Perpustakaan bocor terus | `Air & Sanitasi` | `Perpustakaan` | `Sedang` |
| 5 | Wi-Fi di Gedung C lantai 2 sering putus koneksi | `Jaringan` | `Gedung C` | `Sedang` |
| 6 | Plafon ruang Labtek 1 hampir roboh dan retak | `Bangunan` | `Labtek 1` | `Tinggi` |
| 7 | Lampu kelas di Labtek 3 padam sebagian | `Listrik` | `Labtek 3` | `Sedang` |
| 8 | Engsel pintu kelas di Gedung D agak berdecit | `Bangunan` | `Gedung D` | `Rendah` |
| 9 | Kabel HDMI podium GKU 1 putus tidak tampil | `Proyektor` | `GKU 1` | `Sedang` |
| 10 | Banjir pipa pecah dekat stopkontak di GKU 2 | `Listrik` / `Air & Sanitasi` | `GKU 2` | `Tinggi` |

---

## Dependency Injection (Koin), Logging, dan Pengujian (P10)

### Struktur Modul Koin (`di/ModulAplikasi.kt`)
- `modulPlatform`: Disediakan oleh masing-masing entry point (`MainActivity.kt`, `desktopApp/main.kt`, `MainViewController.kt`) untuk menyediakan `DriverFactory`.
- `dataModule`: Merakit `LaporKampusDb`, `HttpClient`, `LaporanApi`, `Sumber<Laporan>` (`SumberLaporanOffline`), `PenyimpanDraf`, `PengaturanSumber`, dan `AsistenLaporan`.
- `uiModule`: Merakit `DaftarViewModel`, `FormLaporanViewModel`, `AsistenViewModel`, `ProfilViewModel`, dan `DetailViewModel(id: Int)`.
- `App(modulPlatform)` membungkus `NavHost` dengan `KoinApplication`, dan layar mengambil ViewModel melalui `koinViewModel()`.

### Standar Debugging & Ketahanan
- **Logging terstruktur (`LogKampus.kt`):** Log diagnostik pada jaringan, penyimpanan, AI, dan ViewModel memakai prefiks konsisten `"LaporKampus: [<Komponen>] ..."`.
- **Konversi aman (`LaporanDto.kt`):** Parsing angka ID maupun kode urgensi eksternal memakai `toIntOrNull()` (`parseIdAman`, `konversiKodeUrgensi`) dengan nilai bawaan aman.

### Cakupan Test Otomatis
- **Unit Test (`commonTest` & `jvmTest`):**
  - `FormLaporanUiStateTest`, `FormLaporanViewModelTest`, `DaftarViewModelTest`, `DaftarLaporanFilterTest`, `DetailViewModelTest`, `ProfilViewModelTest`
  - `ModelDomainTest`, `MuatAmanTest`, `SumberLaporanPalsuTest`, `JaringanDanApiTest`, `LoggingDanParsingTest`
  - `AsistenPromptDanSkemaTest`, `AsistenLaporanTest`, `AsistenViewModelTest`
  - `ModulAplikasiTest` (memverifikasi Koin `uiModule + buatModulUji` dengan `SumberUji`, `DrafUji`, `AsistenPalsu`, `AsistenGagal`, serta `stopKoin()` di `@AfterTest`)
  - `OfflineStorageTest` (SQLDelight in-memory untuk `LaporanEntity`, `Draf`, `Pengaturan`)
- **Compose UI Test (`jvmTest` menggunakan `androidx.compose.ui.test.v2.runComposeUiTest` & `Modifier.testTag`):**
  - `FormLaporanUiTest`: verifikasi tombol `"Kirim"` nonaktif saat kosong, aktif saat diisi, dan muncul `"Laporan terkirim"` setelah submit.
  - `DaftarLaporanUiTest`: verifikasi rendering judul `"LaporKampus"`, kartu laporan + badge status, serta state `Gagal` + tombol `"Coba lagi"`.
  - `AsistenUiTest`: verifikasi kartu `"Saran AI"` muncul setelah meminta saran dan hilang (`assertDoesNotExist`) saat menekan `"Abaikan"`.
