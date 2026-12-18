# Pertemuan 14 — Aplikasi Data Siswa Berbasis Firebase Firestore

Aplikasi Android **Data Firebase** untuk materi Pertemuan 14. Aplikasi ini memakai
**Kotlin + Jetpack Compose + Navigation Compose** dengan pola **MVVM** untuk melakukan
operasi **CRUD (tambah, lihat, ubah, hapus) data siswa** yang tersimpan di
**Cloud Firestore** pada koleksi `siswa`.

Setiap dokumen siswa berisi field:

| Field    | Tipe data | Keterangan                                   |
|----------|-----------|----------------------------------------------|
| `id`     | Long      | Identitas siswa (timestamp saat data dibuat) |
| `nama`   | String    | Nama siswa                                   |
| `alamat` | String    | Alamat siswa                                 |
| `telpon` | String    | Nomor telepon siswa                          |

## Teknologi yang dipakai

- Kotlin 2.0.21, Jetpack Compose (Material 3)
- Navigation Compose 2.10.2 untuk perpindahan antar layar
- Lifecycle ViewModel Compose untuk state tiap layar
- Firebase BOM 33.7.0 — Firestore + Analytics (`app/google-services.json`)
- Coroutines Play Services (`await()` pada request Firestore)

## Struktur folder penting

| File / folder | Fungsinya |
|---------------|-----------|
| `gradle/libs.versions.toml` | Katalog versi: Firebase, Navigation Compose, Lifecycle ViewModel, Compose BOM |
| `app/build.gradle.kts` | Plugin google-services + dependensi Firebase, Firestore, Navigation |
| `app/google-services.json` | Konfigurasi Firebase hasil download dari Firebase Console |
| `app/src/main/AndroidManifest.xml` | Izin INTERNET + `android:name=".repositori.AplikasiDataSiswa"` |
| `.../modeldata/Siswa.kt` | Data class `Siswa`, `DetailSiswa`, `UIStateSiswa` + fungsi konversinya |
| `.../repositori/RepositorySiswa.kt` | Interface + implementasi Firestore: ambil semua, ambil satu, tambah, edit, hapus |
| `.../repositori/ContainerApp.kt` | `AplikasiDataSiswa` (Application) + `DefaultContainerApp` perakit repository |
| `.../viewmodel/HomeViewModel.kt` | State daftar siswa (Loading / Success / Error) |
| `.../viewmodel/EntryViewModel.kt` | State form tambah + validasi semua field wajib diisi |
| `.../viewmodel/DetailViewModel.kt` | Detail satu siswa + hapus siswa |
| `.../viewmodel/EditViewModel.kt` | Muat data lama ke form edit + simpan hasil editan |
| `.../viewmodel/PenyediaViewModel.kt` | Factory yang merakit semua ViewModel dengan repository |
| `.../view/route/*` | Definisi rute: `DestinasiHome`, `DestinasiEntry`, `DestinasiDetail`, `DestinasiEdit` (detail/edit membawa argumen `itemId`) |
| `.../view/HalamanHome.kt` | Beranda: daftar siswa, layar loading, layar error + retry, tombol `+` |
| `.../view/HalamanEntry.kt` | Form tambah siswa (nama, alamat, telepon) + tombol Submit |
| `.../view/HalamanDetail.kt` | Detail siswa, tombol Hapus, dialog konfirmasi hapus, FAB edit |
| `.../view/HalamanEdit.kt` | Layar edit yang memakai ulang form entry |
| `.../view/ControllNavigasi/PetaNavigasi.kt` | `NavHost` yang merangkai Home → Entry/Detail → Edit |
| `app/src/main/res/values/strings.xml` | Semua teks layar (judul, label field, dialog, pesan kosong) |
| `app/src/main/res/values/dimens.xml` | Ukuran padding yang dipakai layar |
| `screenshots/` | Screenshot hasil running dan semua operasi aplikasi (di bawah) |

## Cara menjalankan (running)

Prasyarat: Android Studio, JDK 11+, Android SDK, emulator atau HP fisik, dan
koneksi internet (Firestore diakses secara online). Project Firebase dengan file
`app/google-services.json` sudah disertakan di repo ini.

1. Clone repo ini, lalu buka folder project di Android Studio dan tunggu Gradle sync.
2. Buat / nyalakan emulator (pengujian screenshot di README ini memakai emulator
   **Pixel_6a**, ukuran layar 1080x2400), atau hubungkan HP fisik lewat USB debugging.
3. Build aplikasi dari terminal:

   ```powershell
   .\gradlew.bat assembleDebug
   ```

   Hasil build saat pengujian (diulang pada kode final yang sama persis dengan isi repo):

   ```text
   > Task :app:assembleDebug UP-TO-DATE

   BUILD SUCCESSFUL in 4s
   37 actionable tasks: 37 up-to-date
   ```

4. Install APK debug ke emulator/HP dan jalankan:

   ```powershell
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   adb shell am start -n com.example.pertemuan14/.MainActivity
   ```

   Package aplikasi: `com.example.pertemuan14`, activity utama `MainActivity`
   yang menampilkan `DataSiswaApp` dari `PetaNavigasi.kt`.

## Cara operasi CRUD di aplikasi

1. **Lihat daftar (Read)** — buka aplikasi, beranda `Data Firebase` menampilkan
   semua siswa dari Firestore. Tap satu item untuk membuka detailnya.
2. **Tambah (Create)** — tap tombol `+` di kanan bawah, isi Nama/Alamat/Telpon
   (semua wajib diisi, tombol Submit aktif setelah form valid), lalu tap **Submit**.
   Aplikasi kembali ke beranda.
3. **Detail** — tap item siswa untuk melihat nama, alamat, dan teleponnya.
4. **Ubah (Update)** — di layar detail tap tombol pensil (FAB), ubah isian form
   (di pengujian ini alamat diubah), lalu tap **Submit**.
5. **Hapus (Delete)** — di layar detail tap **Hapus**, muncul dialog konfirmasi
   *"Apakah yakin akan menghapus ini ?"* — tap **Tidak** untuk membatalkan atau
   **Ya** untuk benar-benar menghapus dari Firestore.

## Screenshot hasil running dan operasi

Semua screenshot berikut diambil langsung dari emulator **Pixel_6a** saat aplikasi
dijalankan dan dioperasikan (tambah → detail → edit → hapus) dengan data uji
**Budi Santoso — Jl Sudirman No 10 Yogyakarta — 081234567890**.
Data lama `sheillo / nyamplung / 123456789` pada daftar adalah data yang memang
sudah ada sebelumnya di koleksi Firestore.

### A. Beranda dan tambah siswa

**01 — Beranda: daftar siswa berhasil dimuat dari Firestore**

![01 Beranda daftar siswa](screenshots/01_home_daftar_siswa.png)

**02 — Form tambah siswa kosong (setelah tap tombol +)**

![02 Form tambah siswa kosong](screenshots/02_form_tambah_siswa_kosong.png)

**03 — Form tambah siswa terisi lengkap, tombol Submit aktif**

![03 Form tambah siswa terisi](screenshots/03_form_tambah_siswa_terisi.png)

**04 — Beranda setelah Submit: Budi Santoso muncul di daftar (setelah scroll ke bawah)**

![04 Home setelah tambah Budi](screenshots/04_home_setelah_tambah_budi.png)

> Catatan: saat pengambilan screenshot, submit pertama membutuhkan waktu cukup lama
> karena jaringan Firestore, sehingga data Budi Santoso sempat tersimpan dua kali.
> Karena itu pada screenshot 04 dan 09 Budi Santoso tampil dua entri. Satu entri
> kemudian diedit dan dihapus pada langkah di bawah, dan sisa satu entri terlihat
> pada screenshot 14.

### B. Detail dan edit siswa

**05 — Detail siswa Budi Santoso**

![05 Detail siswa Budi sebelum edit](screenshots/05_detail_siswa_budi.png)

**06 — Form edit siswa (semua field terisi data lama)**

![06 Form edit siswa](screenshots/06_form_edit_siswa.png)

**07 — Form edit setelah alamat diubah menjadi Jl Godean Km 5 Sleman**

![07 Form edit diubah](screenshots/07_form_edit_siswa_diubah.png)

**08 — Setelah Submit edit, kembali ke Detail (masih menampilkan alamat lama)**

![08 Setelah edit kembali ke detail](screenshots/08_setelah_edit_kembali_ke_detail.png)

> Catatan perilaku aplikasi: `DetailViewModel` tidak memuat ulang data setelah kembali
> dari layar edit, jadi detail yang sedang terbuka masih menampilkan alamat lama.
> Bukti perubahan benar-benar tersimpan terlihat pada screenshot 10.

**09 — Beranda setelah edit (daftar masih cache lama, alamat masih Sudirman)**

![09 Home setelah edit](screenshots/09_home_setelah_edit.png)

**10 — Detail dibuka ulang: alamat sudah berubah menjadi Jl Godean Km 5 Sleman (edit tersimpan di Firestore)**

![10 Detail setelah edit, alamat Godean](screenshots/10_detail_siswa_setelah_edit.png)

### C. Hapus siswa

**11 — Dialog konfirmasi hapus: "Perhatian ! — Apakah yakin akan menghapus ini ?"**

![11 Dialog konfirmasi hapus](screenshots/11_dialog_konfirmasi_hapus.png)

**11b — Dialog dibatalkan dengan tap "Tidak", data tetap ada di layar detail**

![11b Hapus dibatalkan](screenshots/11b_hapus_dibatalkan_tidak.png)

**12 — Setelah tap "Ya", aplikasi kembali ke beranda**

![12 Home setelah hapus](screenshots/12_home_setelah_hapus.png)

> Sama seperti catatan pada screenshot 08, beranda belum memuat ulang daftar saat
> kembali dari detail, sehingga daftar pada screenshot 12 masih menampilkan cache
> lama (dua entri Budi Santoso).

**13 — Aplikasi ditutup dan dibuka lagi dari awal (reload penuh dari Firestore)**

![13 Home reload dari awal](screenshots/13_home_reload_dari_awal.png)

**14 — Bukti hapus berhasil: setelah reload dan scroll, hanya tersisa SATU Budi Santoso
(entri yang alamatnya Jl Godean sudah terhapus, entri Jl Sudirman yang lain masih ada)**

![14 Bukti hapus setelah reload](screenshots/14_bukti_hapus_reload_baru.png)

## Riwayat commit

Repo ini berisi **30 commit baru** di atas commit awal `Initial commit`, semuanya
ditulis dengan bahasa Indonesia non-konvensional (tanpa awalan `feat:`/`fix:` dsb),
dari tahap penyiapan dependensi Firebase sampai README + screenshot ini.
Commit ke-30 adalah commit file README ini sendiri. Berikut 29 commit sebelumnya
sesuai `git log --oneline` saat README ditulis (terbaru di atas):

```text
cd229ec nambahin screenshot hasil running semua operasi CRUD di emulator
6328314 settingan gradle sama misc di folder .idea ikut dirapiin
8153b56 file appInsightsSettings dari android studio ikut disimpan aja
7dec887 nyambungin MainActivity ke DataSiswaApp di PetaNavigasi
2cda8a2 ngerangkai semua layar di PetaNavigasi pakai NavHost
0c92d8c bikin HalamanEdit yang makenya ulang form entry buat ngedit data
ea309d8 bikin HalamanDetail isinya detail siswa, tombol hapus, sama dialog konfirmasi
6abd89f bikin HalamanEntry sama form nama, alamat, telepon yang wajib diisi
cc5dfda bikin HalamanHome, ada daftar siswa, loading, error, sama tombol plus buat nambah
b82dba2 bikin SiswaTopAppBar biar judul tiap layar konsisten
f586b8a bikin rute DestinasiEdit lengkap sama argumen id siswanya
bad6348 bikin rute DestinasiDetail lengkap sama argumen id siswanya
6612813 bikin rute DestinasiEntry buat layar tambah siswa
fe6a0fa bikin rute beranda di DestinasiHome
20e9c67 bikin DestinasiNavigasi sebagai induk rute-rute layarnya
028b413 ngerakit semua viewmodel di PenyediaViewModel biar gampang dipake layar
4c411ba bikin EditViewModel buat muat ulang data lama terus nyimpen hasil editan
8cae5cf bikin DetailViewModel buat nampilin satu siswa sama ngapus data
21c2e43 bikin EntryViewModel sama validasi input form tambah siswa
165f6dd bikin HomeViewModel buat ngurus state daftar siswa di beranda
f86227a bikin ContainerApp sebagai tempat ngerakit repository-nya
ef2c148 ngerjain RepositorySiswa pake Firestore buat ambil, simpan, ubah, sama hapus data
fc576e9 bikin modeldata Siswa sebagai cetakan data siswanya
8ff11b2 bikin dimens.xml biar padding di layar nggak ngarang sendiri
dffa084 ngisi strings.xml pake teks-teks bahasa indonesia buat semua layar
139e5b6 nambahin izin internet di manifest sama nyambungin class Application-nya
be7efe6 nyimpen google-services.json dari console biar project-nya kenal firebase
df4c27e sambungin plugin google services sama dependensi firebase di build.gradle
63b1e18 masukin versi firebase, navigation, sama lifecycle viewmodel ke libs.versions.toml
521f0cb Initial commit
```

Commit ke-30 (file ini):

```text
bikin README yang jelasin cara running, operasi CRUD, sama semua screenshotnya
```

Untuk melihat semua commit secara langsung:

```powershell
git log --oneline
```

## Remote

```text
origin  https://github.com/sheilloputratama/questFirebase_0249.git (fetch)
origin  https://github.com/sheilloputratama/questFirebase_0249.git (push)
```
