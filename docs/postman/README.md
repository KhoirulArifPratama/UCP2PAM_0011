# Koleksi Postman TernakKU

Koleksi ini berisi seluruh request + test otomatis (assertion) untuk membuktikan
koneksi aplikasi ke backend, sesuai alur di `docs/PANDUAN_DEMO_DAN_QA.md`.

| File | Isi |
| --- | --- |
| `TernakKU.postman_collection.json` | 15 request, 40 assertion |
| `TernakKU.postman_environment.json` | `baseUrl`, akun demo (`email`, `password`) |

Tautan workspace Postman:
<https://khoirularifpratamas-team.postman.co/workspace/Khoirul-Arif-Pratama's-Workspac~d6ed7ae2-1f26-4a9e-87d9-4dead0fc20a6/collection/58203085-0ccf9a26-c28e-4441-805a-68292e868340?action=share&source=copy-link&creator=58203085>

## 1. Prasyarat

1. MySQL jalan dan database `ternak` tersedia.
2. Backend jalan: `npm start` di branch `backend`, lalu cek
   <http://localhost:3000/health> → `status: UP`.
3. Akun demo `gibran@example.com` / `password123` ada. Kalau database baru,
   jalankan request **Register (akun baru)** lebih dulu, atau daftar lewat aplikasi.

## 2. Import ke Postman

1. Buka Postman **desktop** (bukan web — versi web tidak bisa akses `localhost`).
2. **Import** → drag kedua file JSON di folder ini (atau **Files** → pilih file).
3. Pilih environment **TernakKU Local** di kanan atas.
4. Buka collection **TernakKU - UCP2 PAM 0011**.

> Kalau memakai Postman web, ganti agent di kanan bawah dari **Cloud Agent**
> ke **Desktop** dan pastikan aplikasi Postman desktop terbuka.

## 3. Jalankan semua test

**Lewat Postman:** klik collection → **Run** → **Run TernakKU - UCP2 PAM 0011**.
Semua request berjalan berurutan; token dan `hewanId` diisi otomatis.

**Lewat terminal (Newman):**

```bash
npx newman run docs/postman/TernakKU.postman_collection.json \
  -e docs/postman/TernakKU.postman_environment.json
```

Hasil yang diharapkan: **15 request, 40 assertion, 0 failed**.

## 4. Daftar request dan ekspektasi

| # | Request | Method | Endpoint | Ekspektasi |
| --- | --- | --- | --- | --- |
| 1 | Health | GET | `/health` | 200, `status=UP`, `database=Connected` |
| 2 | Register akun baru | POST | `/api/v1/auth/register` | 201, `Registrasi Berhasil` |
| 3 | Login akun demo | POST | `/api/v1/auth/login` | 200, token JWT disimpan |
| 4 | Login akun hasil register | POST | `/api/v1/auth/login` | 200, token akun baru |
| 5 | Login password salah | POST | `/api/v1/auth/login` | 401, `Password salah` |
| 6 | Register validasi | POST | `/api/v1/auth/register` | 400, daftar error |
| 7 | GET semua hewan | GET | `/api/v1/hewan` | 200, `data` array |
| 8 | POST tambah hewan | POST | `/api/v1/hewan` | 201, `id` disimpan |
| 9 | GET hewan by id | GET | `/api/v1/hewan/{id}` | 200, field lengkap |
| 10 | PUT update hewan | PUT | `/api/v1/hewan/{id}` | 200, status `terjual` |
| 11 | DELETE hewan | DELETE | `/api/v1/hewan/{id}` | 200, pesan hapus |
| 12 | GET hewan terhapus | GET | `/api/v1/hewan/{id}` | 404, `Hewan tidak ditemukan` |
| 13 | GET tanpa token | GET | `/api/v1/hewan` | 401, token tidak ada |
| 14 | GET token invalid | GET | `/api/v1/hewan` | 403, token tidak valid |
| 15 | POST validasi payload | POST | `/api/v1/hewan` | 400, harga harus > 0 |

## 5. Catatan

- **Postman di PC:** pakai `http://localhost:3000`.
- **Emulator Android:** pakai `http://10.0.2.2:3000` (berbeda konteks; bukan untuk Postman).
- Request register memakai email unik (`demo.<timestamp>@example.com`) supaya
  aman dijalankan berulang tanpa bentrok `Email sudah digunakan`.
- Data uji hewan selalu dihapus di akhir alur, jadi katalog demo tidak kotor.
