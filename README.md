 <div align="center">
 <img width="300" height="300" alt="Gemini_Generated_Image_hueurbhueurbhueu" src="https://github.com/user-attachments/assets/5df49a60-b712-4b43-b01c-eea1c6ad8ffe" /> 
</div>



# TernakKU Aplikasi Mobile Manajemen Peternakan

UCP 2 Praktikum Aplikasi Mobile (PAM) 2026 â€” ekosistem manajemen peternakan
**TernakKU** yang menghubungkan aplikasi Android (Kotlin + Jetpack Compose)
dengan RESTful API Node.js/Express + MySQL (Sequelize) yang diamankan JWT.

| Data | Keterangan |
| --- | --- |
| Nama | Khoirul Arif Pratama |
| NIM | 20240140011 |
| Kelas | B |
| Repository | `UCP2PAM_0011` (branch `main` = Android, branch `backend` = API) |

---

## 1. Fitur

### Autentikasi & sesi
- **Login** dengan email + password ke `POST /api/v1/auth/login`.
- **Registrasi** akun baru (`POST /api/v1/auth/register`) lalu otomatis login.
- **Authentication**: kredensial diverifikasi backend, JWT diterbitkan saat login.
- **Authorization**: setiap request katalog menyisipkan `Authorization: Bearer <token>`.
- **Penyimpanan sesi** memakai DataStore Preferences (token + identitas user).
- **Logout** dengan dialog konfirmasi; token dihapus dan back stack dibersihkan.
- **Auto logout** ketika backend menolak token (401/403) â€” kembali ke Login dengan pesan.

### CRUDS Katalog Hewan
- **Create** â€” form tambah hewan lengkap dengan validasi.
- **Read** â€” daftar katalog + layar detail (harga, tanggal lahir, status, timestamp).
- **Update** â€” form edit terisi data lama, status bisa diubah `tersedia`/`terjual`.
- **Delete** â€” dialog konfirmasi sebelum menghapus.
- **Search** â€” pencarian real-time berdasarkan nama/jenis (sisi client, karena
  endpoint backend tidak menyediakan query search) + filter status.

### Kualitas UI/UX
- Material 3, tema hijau peternakan, mendukung dark mode.
- State `Idle / Loading / Success / Error` konsisten di semua layar.
- Empty state, error state + tombol "Coba Lagi", loading indicator, dan refresh manual.
- Format Rupiah (`Rp 1.500.000`) dan tanggal Indonesia (`01 Mei 2023`).

---

## 2. Arsitektur (MVVM)

```
app/src/main/java/com/example/ternakku/
â”œâ”€â”€ MainActivity.kt              // entry point Compose
â”œâ”€â”€ TernakKuApplication.kt       // inisialisasi ServiceLocator
â”œâ”€â”€ di/
â”‚   â”œâ”€â”€ ServiceLocator.kt        // manual dependency injection
â”‚   â””â”€â”€ ViewModelFactory.kt      // factory ViewModel
â”œâ”€â”€ data/
â”‚   â”œâ”€â”€ local/TokenManager.kt    // DataStore: token + user + event sesi berakhir
â”‚   â”œâ”€â”€ model/                   // model domain (Hewan, Session)
â”‚   â”œâ”€â”€ remote/
â”‚   â”‚   â”œâ”€â”€ ApiService.kt        // definisi endpoint Retrofit
â”‚   â”‚   â”œâ”€â”€ ApiClient.kt         // OkHttp + Retrofit + Gson
â”‚   â”‚   â”œâ”€â”€ AuthInterceptor.kt   // menyisipkan Bearer token
â”‚   â”‚   â”œâ”€â”€ SessionInterceptor.kt// deteksi 401/403 -> sesi berakhir
â”‚   â”‚   â”œâ”€â”€ ApiException.kt      // error handling & pesan ramah pengguna
â”‚   â”‚   â””â”€â”€ dto/                 // request/response JSON
â”‚   â””â”€â”€ repository/              // AuthRepository, KatalogRepository
â””â”€â”€ ui/
    â”œâ”€â”€ TernakKuApp.kt           // cek sesi -> tentukan start destination
    â”œâ”€â”€ common/UiState.kt        // sealed interface Idle/Loading/Success/Error
    â”œâ”€â”€ components/              // komponen reusable
    â”œâ”€â”€ navigation/              // Routes + AppNavHost (Navigation Compose)
    â”œâ”€â”€ screens/
    â”‚   â”œâ”€â”€ login/               // screen + ViewModel
    â”‚   â”œâ”€â”€ register/
    â”‚   â”œâ”€â”€ katalog/             // list + search + filter + logout
    â”‚   â”œâ”€â”€ detail/              // detail + hapus
    â”‚   â””â”€â”€ form/                // tambah/edit + date picker
    â”œâ”€â”€ theme/                   // warna, tipografi, tema Material 3
    â””â”€â”€ util/                    // formatter & validator
```

Alur data:

```
Composable â”€â”€eventâ”€â”€â–¶ ViewModel â”€â”€suspendâ”€â”€â–¶ Repository â”€â”€â–¶ Retrofit â”€â”€â–¶ Backend
    â–²                    â”‚
    â””â”€â”€StateFlow/UI stateâ”˜
```

- **View** tidak pernah memanggil API langsung.
- **ViewModel** menyimpan state (`StateFlow`) dan memanggil repository.
- **Repository** menjadi satu-satunya pintu ke `ApiService`.
- **TokenManager** dipakai interceptor untuk header Authorization.

---

## 3. Teknologi & dependency

Versi mengikuti template Android Studio yang dipakai (AGP 9.4.1, Kotlin 2.2.10,
Compose BOM 2026.02.01). Tidak ada upgrade AGP/Gradle.

| Kebutuhan | Library |
| --- | --- |
| UI | Jetpack Compose + Material 3 |
| Arsitektur | ViewModel + StateFlow (`lifecycle-viewmodel-compose`) |
| Navigasi | Navigation Compose 2.10.2 |
| Networking | Retrofit 2.11.0 + OkHttp 4.12.0 + Gson |
| Sesi | DataStore Preferences 1.3.0 |
| Async | Kotlin Coroutines 1.10.2 |

---

## 4. Endpoint yang dipakai

Base URL emulator: `http://10.0.2.2:3000/` (bisa diubah di `app/build.gradle.kts`
atau lewat `gradle.properties`: `ternakku.baseUrl=...`).

Dokumentasi API resmi (Postman): <https://documenter.getpostman.com/view/41303003/2sBXqKnedr>

Dokumentasi API saya (Postman): 

## Post Register

<img width="1365" height="767" alt="image" src="https://github.com/user-attachments/assets/92a7671e-fc76-49b8-a1b4-75579d21fc06" />

## Post Login

<img width="1365" height="767" alt="image" src="https://github.com/user-attachments/assets/9bffab65-a056-4088-a60e-6e6b08b0e0c1" />

## Post Hewan

<img width="1365" height="767" alt="image" src="https://github.com/user-attachments/assets/7df7db6e-16d2-4787-ae61-6d2ec3ad163c" />

## Put Hewan

<img width="1365" height="767" alt="image" src="https://github.com/user-attachments/assets/afffc6c7-aee4-4b1f-88ac-0c434d163197" />

## Get Hewan By ID

<img width="1365" height="767" alt="image" src="https://github.com/user-attachments/assets/29d46ec4-8467-4a16-9d0f-8e72c246e351" />

## Delete Hewan

<img width="1365" height="767" alt="image" src="https://github.com/user-attachments/assets/1e84d4d0-f781-4140-9f3d-8a6e662d9dcd" />

## bGet All 

<img width="1365" height="767" alt="image" src="https://github.com/user-attachments/assets/572df4a8-9508-42b1-b1fc-23ebc7e31f28" />



### Tabel Endpoint

| Method | Endpoint | Auth | Body / Keterangan |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/register` | â€” | `username`, `email`, `password` |
| POST | `/api/v1/auth/login` | â€” | `email`, `password` â†’ `token`, `user` |
| GET | `/api/v1/hewan` | Bearer | daftar katalog |
| GET | `/api/v1/hewan/{id}` | Bearer | detail hewan |
| POST | `/api/v1/hewan` | Bearer | 
ama`, `jenis`, `tanggal_lahir`, `harga`, `status` |
| PUT | `/api/v1/hewan/{id}` | Bearer | field yang sama |
| DELETE | `/api/v1/hewan/{id}` | Bearer | hapus hewan |

Format response backend:

```json
{ "success": true, "message": "Data berhasil diambil!", "data": [ ... ] }
```

Error token dari backend: `401` (token tidak ada) dan `403` (token tidak valid /
kedaluwarsa). Keduanya ditangani `SessionInterceptor` â†’ paksa logout.

---

## 5. Cara menjalankan

### 5.1 Backend

Kode backend ada di branch `backend` repository ini:

```bash
git clone -b backend https://github.com/KhoirulArifPratama/UCP2PAM_0011.git
cd UCP2PAM_0011
npm install
```

> Sumber awal: <https://github.com/PascalPPshaa/ternak-be.git>

> **Catatan npm 12:** versi npm baru memblokir install script native `bcrypt`.
> Jika muncul error `Cannot find module ... bcrypt_lib.node`, jalankan:
>
> ```bash
> npm install-scripts approve bcrypt
> npm rebuild bcrypt
> ```

Buat database MySQL bernama `ternak`, lalu sesuaikan `.env`:

```env
DB_NAME=ternak
DB_USER=root
DB_PASSWORD=
DB_HOST=localhost
DB_PORT=3306
PORT=3000
JWT_SECRET=your_secret_key
```

Jalankan:

```bash
npm start
# cek: http://localhost:3000/health
```

Tabel `Accounts` dan `Hewans` dibuat otomatis oleh `sequelize.sync()`.

### 5.2 Android

1. Buka folder ini di Android Studio.
2. Pastikan `local.properties` menunjuk SDK yang benar.
3. Jalankan emulator, lalu **Run â–¶ app**.
4. Backend harus jalan di komputer yang sama (emulator mengakses `10.0.2.2`).
5. Daftar akun lewat aplikasi, atau login dengan akun yang sudah ada.

> Untuk HP fisik, ubah base URL ke IP komputer (mis.
> `http://192.168.1.10:3000/`) lewat `gradle.properties`:
> `ternakku.baseUrl=http://192.168.1.10:3000/`, dan tambahkan IP tersebut ke
> `app/src/main/res/xml/network_security_config.xml`.

> **Android 17 (API 37+):** sistem membatasi akses aplikasi ke jaringan lokal
> (*Local Network Protection*). Karena backend development diakses lewat
> `10.0.2.2`, aplikasi meminta izin **akses jaringan lokal** saat login/daftar
> pertama kali. Jika muncul pesan *timeout*, tap **Izinkan** pada banner di layar
> login (atau **Pengaturan â†’ Aplikasi â†’ TernakKU â†’ Jaringan lokal**). Izin sudah
> dideklarasikan di `AndroidManifest.xml` dan diminta lewat
> `ui/util/LocalNetworkPermission.kt`.

### 5.3 Build APK

```bash
gradlew.bat :app:assembleDebug
# hasil: app/build/outputs/apk/debug/app-debug.apk
```

---

## 6. Skenario pengujian (untuk demo)

1. **Tanpa token** â€” buka aplikasi pertama kali â†’ langsung layar Login.
2. **Registrasi** â€” daftar akun baru â†’ otomatis masuk ke katalog.
3. **Create** â€” tombol "Tambah Hewan" â†’ isi form â†’ data muncul di katalog.
4. **Read** â€” buka detail â†’ semua field tampil (format Rupiah & tanggal).
5. **Search** â€” ketik "sapi" â†’ daftar terfilter; coba juga filter "Terjual".
6. **Update** â€” edit harga/status dari detail â†’ katalog ikut berubah.
7. **Delete** â€” hapus dari detail â†’ konfirmasi â†’ data hilang.
8. **Validasi** â€” kosongkan nama / isi harga 0 â†’ pesan error di field.
9. **Token invalid** â€” ubah `JWT_SECRET` backend lalu restart & refresh katalog
   â†’ 403 â†’ otomatis logout ke Login dengan pesan sesi berakhir.
10. **Backend mati** â€” matikan backend lalu refresh â†’ pesan koneksi + tombol coba lagi.
11. **Restart aplikasi** â€” token tersimpan â†’ langsung masuk Katalog.
12. **Logout** â€” dialog konfirmasi â†’ token dihapus â†’ back tidak kembali ke katalog.

Panduan presentasi dan daftar pertanyaan penguji: [`docs/PANDUAN_DEMO_DAN_QA.md`](docs/PANDUAN_DEMO_DAN_QA.md).

---

## 7. Catatan keamanan

- Password **tidak pernah** disimpan di aplikasi; hanya JWT yang disimpan (DataStore).
- Token dikirim sebagai `Authorization: Bearer <token>` oleh `AuthInterceptor`.
- Endpoint auth dikecualikan dari penyisipan token agar token lama tidak terkirim.
- Cleartext HTTP hanya diizinkan untuk alamat development (`10.0.2.2`, `localhost`,
  `127.0.0.1`) melalui 
etwork_security_config.xml`, bukan untuk semua domain.
- Logging HTTP hanya aktif pada `debug` build.
- 401/403 pada endpoint terproteksi menghapus sesi lokal secara otomatis.

---

## 8. Troubleshooting

| Masalah | Solusi |
| --- | --- |
| `Failed to connect to /10.0.2.2:3000` | Backend belum jalan / port beda. Cek `http://localhost:3000/health`. |
| Timeout padahal backend hidup (Android 17) | Izin **akses jaringan lokal** belum diberikan. Tap **Izinkan** di banner login, atau **Pengaturan â†’ Aplikasi â†’ TernakKU â†’ Jaringan lokal**. |
| `CLEARTEXT communication not permitted` | Base URL memakai IP yang belum didaftarkan di 
etwork_security_config.xml`. |
| Login gagal "User tidak ditemukan" | Login memakai **email**, bukan username. |
| Data tidak muncul setelah tambah | Tarik refresh (ikon âŸ³) atau buka ulang daftar; cek respons backend di Logcat. |
| `Unable to resolve host` | Emulator tanpa jaringan atau base URL salah. |
| Error 500 saat simpan tanggal | Pastikan format tanggal `YYYY-MM-DD` (date picker sudah otomatis). |

