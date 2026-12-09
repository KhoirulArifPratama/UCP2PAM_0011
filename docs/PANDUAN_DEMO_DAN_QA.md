# Panduan Demo & Tanya Jawab — TernakKU

Dokumen ini dipakai saat presentasi UCP 2 PAM 2026 (5 menit demo + 15 menit tanya jawab).

---

## 1. Persiapan sebelum masuk ruang ujian

Checklist (lakukan 10 menit sebelum jadwal):

- [ ] MySQL berjalan (`Get-Service MySQL80` / XAMPP).
- [ ] Database `ternak` sudah ada.
- [ ] Backend dijalankan dari folder `ternak-be`: `npm start` → cek
      `http://localhost:3000/health` menghasilkan `status: UP`.
- [ ] Emulator Android sudah menyala dan aplikasi sudah ter-install.
- [ ] Sudah punya minimal 1 akun (register ulang kalau database baru).
- [ ] Katalog berisi 3–5 data dengan status berbeda (tersedia & terjual).
- [ ] Aplikasi dibuka di layar Login **sebelum** penguji masuk.
- [ ] Terminal backend terlihat di layar kedua (untuk menunjukkan request masuk).

---

## 2. Skrip demo 5 menit

| Waktu | Aksi | Kalimat yang diucapkan |
| --- | --- | --- |
| 0:00–0:30 | Tunjukkan layar Login | "Ini aplikasi TernakKU. Awalnya user belum punya token, jadi start destination-nya Login." |
| 0:30–1:15 | Login pakai akun yang ada (atau register) | "Login mengirim email & password ke `/auth/login`. Backend memverifikasi dengan bcrypt, lalu menerbitkan JWT." |
| 1:15–1:45 | Tunjukkan katalog | "Token disimpan di DataStore dan otomatis disisipkan interceptor pada setiap request. Kalau aplikasi ditutup lalu dibuka, user langsung masuk katalog." |
| 1:45–2:30 | Tambah hewan baru | "Form tambah hewan. Validasi nama, jenis, harga > 0, dan tanggal YYYY-MM-DD. Setelah simpan, daftar otomatis dimuat ulang." |
| 2:30–3:00 | Search "sapi" + filter "Terjual" | "Search berjalan real-time di sisi client karena endpoint backend hanya menyediakan GET list tanpa parameter search." |
| 3:00–3:40 | Buka detail → edit harga/status | "Detail menampilkan seluruh field. Setelah edit, data di detail dan daftar ikut ter-update karena setiap kembali ke layar, ViewModel memuat ulang data." |
| 3:40–4:20 | Hapus data + konfirmasi | "Hapus memakai dialog konfirmasi, lalu memanggil DELETE `/hewan/{id}`, kemudian kembali ke daftar." |
| 4:20–5:00 | Tunjukkan error handling | "Matikan backend lalu refresh: muncul pesan ramah pengguna dan tombol coba lagi. Kalau token ditolak backend (401/403), aplikasi otomatis logout ke Login." |

**Bukti endpoint terproteksi (opsional, 30 detik):** buka Postman, panggil
`GET http://localhost:3000/api/v1/hewan` **tanpa** header Authorization →
respons `401 Akses ditolak, token tidak ada`. Ulangi dengan token asal-asalan →
`403 Token tidak valid atau kadaluarsa`.

---

## 3. Pertanyaan penguji & jawaban

### 1) Apa itu JWT dan bagaimana alurnya di proyek ini?
JWT (JSON Web Token) adalah token bertanda tangan digital berisi klaim
(`id`, `username`) dan waktu kedaluwarsa. Saat login, backend menandatangani
token dengan `JWT_SECRET` berlaku 1 hari. Aplikasi menyimpan token dan
mengirimnya di header `Authorization: Bearer <token>`. Backend memverifikasi
tanda tangan dan masa berlaku sebelum mengizinkan akses katalog.

### 2) Apa perbedaan authentication dan authorization?
**Authentication** = memastikan siapa penggunanya (verifikasi email + password,
lalu menerbitkan token). **Authorization** = memastikan pengguna berhak
mengakses sumber daya (middleware JWT memeriksa token pada setiap route
`/hewan`). Di backend, authentication ada di `auth.service.js`, authorization
di `auth.middleware.js`.

### 3) Bagaimana middleware JWT bekerja di backend?
`hewan.routes.js` memanggil `router.use(authMiddleware)` sebelum semua route.
Middleware membaca header `Authorization`, memastikan formatnya `Bearer ...`,
lalu `jwt.verify(token, JWT_SECRET)`. Jika valid, `req.user` diisi hasil decode
dan `next()` dipanggil; jika tidak, request ditolak 401/403 tanpa menyentuh
controller.

### 4) Kenapa aplikasi menangani 401 dan 403 dengan cara yang sama?
Backend memakai 401 ketika header token tidak ada dan 403 ketika token tidak
valid/kedaluwarsa. Dari sudut pandang aplikasi, keduanya berarti sesi tidak
boleh dipakai lagi. `SessionInterceptor` mendeteksi keduanya pada endpoint
terproteksi, menghapus token, lalu memancarkan event `sessionExpired` agar UI
kembali ke Login. Endpoint `/auth/*` dikecualikan supaya kegagalan login tidak
dianggap sesi berakhir.

### 5) Bagaimana token disisipkan ke setiap request?
`AuthInterceptor` (OkHttp `Interceptor`) membaca token dari `TokenManager`
kemudian menambahkan header `Authorization: Bearer <token>` jika token ada dan
belum ada header Authorization. Untuk `/auth/login` dan `/auth/register`
token sengaja tidak disisipkan.

### 6) Di mana token disimpan? Kenapa DataStore, bukan SharedPreferences?
Token disimpan di **DataStore Preferences** (`TokenManager`), beserta user id
dan username. DataStore berbasis coroutine/Flow sehingga aman dari akses
concurrent, tidak memblokir main thread, dan bisa diobservasi sebagai Flow.
SharedPreferences bersifat synchronous dan API-nya lebih lama.

### 7) Jelaskan arsitektur MVVM yang dipakai.
- **Model/Data**: `model`, `remote` (Retrofit, DTO, interceptor),
  `repository`, `local` (DataStore). Tidak tahu apa-apa soal UI.
- **View**: composable di `ui/screens/*` hanya merender state dan mengirim event.
- **ViewModel**: menyimpan `StateFlow`, menjalankan coroutine, memanggil
  repository, dan menerjemahkan error menjadi state UI.
Pemisahan ini membuat layar tidak bergantung langsung pada Retrofit dan
memudahkan pengujian/penjelasan.

### 8) Apa itu StateFlow dan kenapa memakai sealed class `UiState`?
`StateFlow` adalah aliran state yang selalu punya nilai terbaru dan bisa
diobservasi Compose lewat `collectAsStateWithLifecycle`. Sealed class
`UiState` (`Idle`, `Loading`, `Success`, `Error`) membuat kemungkinan state
terbatas dan eksplisit, sehingga `when` di UI harus menangani semuanya dan
tidak ada kombinasi state yang tidak valid.

### 9) Bagaimana start destination ditentukan?
`TernakKuApp` membaca token dari DataStore lewat `hasSession()`. Jika ada token,
start destination `katalog`; jika tidak, `login`. Selama pengecekan, layar
splash ditampilkan agar tidak ada kedipan navigasi.

### 10) Bagaimana back stack dibersihkan setelah login/logout?
Setelah login/register sukses dan setelah logout/sesi berakhir, navigasi memakai
`popUpTo(navController.graph.id) { inclusive = true }` + `launchSingleTop`.
Artinya seluruh stack lama dihapus, sehingga tombol Back tidak bisa kembali ke
layar katalog setelah logout atau ke layar login setelah masuk.

### 11) Bagaimana search dan filter bekerja?
Endpoint backend hanya `GET /hewan` (tanpa query). Karena itu aplikasi menyimpan
seluruh hasil di `KatalogUiState.content`, lalu `visibleItems` memfilter
berdasarkan kata kunci (nama/jenis, case-insensitive) dan status
(`Semua/Tersedia/Terjual`). Filter dihitung di ViewModel sehingga UI tetap
deklaratif.

### 12) Bagaimana penanganan error di aplikasi?
Semua panggilan API dibungkus `apiCall`:
- `HttpException` → pesan dari body backend (`message` / `errors[0].msg`) atau
  pesan default per status (400 validasi, 401/403 sesi, 404 tidak ditemukan,
  500 server).
- `SocketTimeoutException` → pesan timeout.
- `UnknownHostException`/`ConnectException`/`IOException` → pesan koneksi.
- `CancellationException` selalu dilempar ulang.
Pesan ditampilkan sebagai `ErrorBanner`/`FullScreenError` dengan tombol retry,
bukan crash atau teks exception mentah.

### 13) Kenapa memakai Repository dan ServiceLocator, bukan Hilt?
Repository memisahkan sumber data dari ViewModel sehingga ViewModel tidak tahu
Retrofit. Untuk skala tugas ini, `ServiceLocator` (manual DI) cukup: satu
instance `TokenManager`, `ApiService`, dan repository, tanpa menambah
plugin/annotation processor (sesuai batasan hindari kapt). Hilt akan berguna
kalau jumlah dependency dan modul sudah besar.

### 14) Bagaimana validasi form dilakukan?
Validasi client-side di `Validators` mencerminkan aturan backend: username
minimal 3 karakter tanpa spasi, email valid, password minimal 8 karakter,
nama/jenis wajib, harga angka > 0, tanggal `YYYY-MM-DD` dan valid. Error
ditampilkan per field. Backend tetap menjadi validator terakhir; kalau backend
menolak (400), pesannya ditampilkan di banner.

### 15) Kenapa data di daftar ikut berubah setelah tambah/edit/hapus?
Setiap kali layar Katalog/Detail masuk komposisi (misalnya kembali dari form),
`LaunchedEffect` memanggil `load()` sehingga data diambil ulang dari backend.
Ini menghindari state duplikat yang tidak sinkron dan memastikan sumber
kebenaran tetap server.

### 16) Bagaimana membuktikan endpoint katalog tidak bisa diakses tanpa token?
Lewat Postman: request tanpa header → 401; token acak → 403; token valid dari
login → 200. Bisa juga ditunjukkan dari Logcat bahwa aplikasi selalu mengirim
header Authorization pada request `/hewan`.

### 17) Apa keterbatasan implementasi ini?
- Search masih client-side; untuk data besar sebaiknya backend menyediakan
  query `?search=` dengan pagination.
- Belum ada refresh token; token berlaku 1 hari lalu user harus login lagi.
- Belum ada role/permission (semua user terautentikasi boleh CRUD).
- Belum ada unit test otomatis; pengujian dilakukan manual + Postman.
- DataStore menyimpan token sebagai plaintext di sandbox aplikasi; untuk
  produksi bisa ditambah enkripsi (mis. Android Keystore).

### 18) Kalau aplikasi dibuka saat token masih ada tetapi backend mati?
Start destination tetap Katalog karena pengecekan token hanya lokal. Request
pertama gagal koneksi, lalu muncul `FullScreenError` dengan pesan "Gagal
terhubung ke server..." dan tombol "Coba Lagi" — aplikasi tidak crash.

### 19) Kenapa HTTP cleartext diizinkan? Apakah aman?
Hanya untuk development karena backend lokal belum memakai HTTPS. Izin dibatasi
pada domain `10.0.2.2`, `localhost`, dan `127.0.0.1` lewat
`network_security_config.xml`, bukan `usesCleartextTraffic=true` global. Untuk
produksi harus HTTPS.

### 20) Di mana bukti JWT benar-benar diverifikasi, bukan hanya diperiksa di app?
Token diverifikasi di backend oleh `jwt.verify` pada middleware. Aplikasi tidak
pernah memutuskan sendiri bahwa token valid; aplikasi hanya menyimpan dan
mengirim token. Kalau token dimodifikasi, backend merespons 403 dan aplikasi
otomatis logout.

### 21) Kenapa di Android 17 muncul permintaan izin saat login?
Android 17 (API 37) menerapkan *Local Network Protection*: aplikasi yang
mengakses alamat jaringan lokal (termasuk `10.0.2.2` saat backend berjalan di
komputer host) wajib memegang izin `ACCESS_LOCAL_NETWORK`. Izin dideklarasikan
di `AndroidManifest.xml`, diminta saat runtime lewat `LocalNetworkPermission.kt`,
dan ada banner "Izinkan"/"Pengaturan" di layar Login & Register. Tanpa izin ini,
koneksi TCP ke backend akan timeout meskipun backend sehat. Pada emulator/HP
Android lama (API < 37) izin ini tidak ada dan otomatis dianggap diberikan.

---

## 4. Ringkasan audit backend (Fase 1)

| Temuan | Status |
| --- | --- |
| `authMiddleware` sudah dipasang pada seluruh route `/hewan` | ✅ aman |
| Password di-hash bcrypt saat register, dibandingkan saat login | ✅ |
| JWT memakai `JWT_SECRET` dari `.env`, berlaku 1 hari | ✅ |
| Validasi `hewan` belum dipasang di route | ⚠️ ditambahkan di branch `backend` |
| Belum ada handler 404 & global error handler | ⚠️ ditambahkan di branch `backend` |
| `.env` berisi secret ikut ter-commit | ⚠️ gunakan `.env.example`, jangan commit `.env` |
| Token invalid dibalas 403 (bukan 401) | dicatat; aplikasi menangani 401 & 403 |
| Belum ada endpoint search/pagination | dicatat; search dilakukan di client |
