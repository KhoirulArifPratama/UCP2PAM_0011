# Demo TernakKU di Postman (3 menit)

Panduan singkat untuk menampilkan backend saat presentasi. Gunakan **Postman
desktop**, bukan tab web Postman (Cloud Agent tidak bisa mengakses `localhost`).

## Sebelum tampil

- [ ] MySQL dan backend hidup: `http://localhost:3000/health` â†’ `UP` / `Connected`.
- [ ] Postman desktop terbuka dan sudah login akunmu.
- [ ] Import `TernakKU.postman_collection.json` + `TernakKU.postman_environment.json`.
- [ ] Pilih environment **TernakKU Local** (kanan atas).
- [ ] Akun demo `gibran@example.com` / `password123` ada di database.
- [ ] Kalau memakai Postman web, ganti agent kanan bawah: **Cloud Agent â†’ Desktop**.

## Alur klik manual (urutan demo)

Buka collection **TernakKU - UCP2 PAM 0011**.

1. **00 - Health Check â†’ Health â†’ Send**
   Tunjukkan `status: UP`, `database: Connected`. Ini bukti server + MySQL jalan.

2. **01 - Auth â†’ Login (akun demo) â†’ Send**
   Tunjukkan response `Login Berhasil`, `token` JWT, dan `user`.
   Jelaskan: token disimpan otomatis ke variable `token`.

3. **02 - Hewan â†’ GET semua hewan â†’ Send**
   Tunjukkan header `Authorization: Bearer {{token}}` sudah terisi otomatis.
   Ini endpoint terproteksi; tanpa token akan 401.

4. **POST tambah hewan â†’ Send**
   Tunjukkan `201 Created` dan `data.id`. Jelaskan validasi nama/jenis/harga.

5. **GET hewan by id â†’ Send**
   Tunjukkan detail hewan yang baru dibuat (id terisi otomatis dari langkah 4).

6. **PUT update hewan â†’ Send**
   Tunjukkan `harga` dan `status` berubah menjadi `terjual`.

7. **DELETE hewan â†’ Send**
   Tunjukkan pesan `Data hewan berhasil dihapus`.

8. **GET hewan terhapus (404) â†’ Send**
   Tunjukkan `404` â€” membuktikan data benar-benar terhapus.

9. **GET tanpa token (401) â†’ Send`, lalu **GET token invalid (403) â†’ Send**
   Tunjukkan penanganan keamanan; di aplikasi kondisi 401/403 memicu auto logout.

## Bukti cepat semua test lulus

Klik collection â†’ **Run** â†’ **Run TernakKU - UCP2 PAM 0011**.
Hasil yang diharapkan: **15 request, 40 assertion, 0 failed**.

Alternatif terminal (kalau Postman bermasalah saat demo):

```powershell
cd "C:\semester 5\PAM\UCP 2"
npx newman run docs/postman/TernakKU.postman_collection.json -e docs/postman/TernakKU.postman_environment.json
```

## Troubleshooting saat demo

| Gejala | Solusi |
| --- | --- |
| `Cloud Agent Error: Cannot send requests to localhost` | Ganti agent ke **Desktop**, atau pakai aplikasi Postman desktop |
| `401 Akses ditolak, token tidak ada` di GET hewan | Jalankan **Login (akun demo)** dulu; variable `token` masih kosong |
| `Email sudah digunakan` saat Register | Normal; request register memakai email unik otomatis. Kalau tetap terjadi, ganti environment atau pakai akun demo |
| `ECONNREFUSED` | Backend mati; jalankan `npm start` di folder backend lalu cek `/health` |
| Data katalog berubah setelah demo | Request DELETE hanya menghapus hewan uji buatan Postman, bukan data demo aplikasi |

## Kalimat singkat untuk penguji

> "Backend TernakKU memakai Express + Sequelize + MySQL. Autentikasi JWT: login
> mengembalikan token, lalu setiap endpoint hewan wajib Bearer token. Di Postman
> saya tunjukkan alur lengkap health check, login, CRUD hewan, sampai penanganan
> error 401/403/400. Semua request punya assertion otomatis, jadi hasilnya
> terukur: 15 request dan 40 assertion lulus."

