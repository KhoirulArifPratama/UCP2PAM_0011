# TernakKU — RESTful Backend (branch `backend`)

REST API Node.js/Express + MySQL (Sequelize) untuk aplikasi mobile TernakKU.
Branch ini berisi source code backend yang dipakai oleh aplikasi Android pada
branch `main`.

> Sumber awal: <https://github.com/PascalPPshaa/ternak-be.git> (disediakan dosen).
> Branch ini mendokumentasikan backend beserta perbaikan kecil hasil audit Fase 1.

---

## Menjalankan

```bash
npm install
copy .env.example .env      # Windows
# cp .env.example .env      # Linux/macOS
npm start
```

Isi `.env`:

```env
DB_NAME=ternak
DB_USER=root
DB_PASSWORD=
DB_HOST=localhost
DB_PORT=3306
PORT=3000
JWT_SECRET=ganti_dengan_secret_acak_yang_panjang
```

Buat database kosong bernama `ternak` di MySQL. Tabel `Accounts` dan `Hewans`
dibuat otomatis oleh `sequelize.sync()` saat server pertama kali berjalan.

Cek server: `GET http://localhost:3000/health` → `{ "status": "UP" }`.

---

## Endpoint

| Method | Endpoint | Auth | Keterangan |
| --- | --- | --- | --- |
| POST | `/api/v1/auth/register` | — | `username`, `email`, `password` |
| POST | `/api/v1/auth/login` | — | `email`, `password` → JWT |
| GET | `/api/v1/hewan` | Bearer | Daftar katalog |
| GET | `/api/v1/hewan/:id` | Bearer | Detail hewan |
| POST | `/api/v1/hewan` | Bearer | Tambah hewan |
| PUT | `/api/v1/hewan/:id` | Bearer | Ubah hewan |
| DELETE | `/api/v1/hewan/:id` | Bearer | Hapus hewan |
| GET | `/health` | — | Status server & database |

Format response data:

```json
{ "success": true, "message": "Data berhasil diambil!", "data": {} }
```

Format response error:

```json
{ "success": false, "message": "Hewan tidak ditemukan" }
```

Status token:
- `401` — header `Authorization` tidak ada / bukan format Bearer.
- `403` — token tidak valid atau kedaluwarsa.

Contoh uji cepat:

```bash
curl -X POST http://localhost:3000/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"gibran@example.com\",\"password\":\"password123\"}"

curl http://localhost:3000/api/v1/hewan \
  -H "Authorization: Bearer <token>"
```

---

## Struktur

```
src/
├── index.js                     # bootstrap express + 404 & global error handler
├── config/database.js           # koneksi Sequelize
├── models/                      # Account (User) & Hewan (Katalog)
├── routes/v1/                   # auth.routes, hewan.routes
├── controllers/                 # auth.controller, hewan.controller
├── services/                    # logika bisnis + transaksi
├── middlewares/                 # auth (JWT), validate, error
└── validations/                 # aturan express-validator
```

---

## Hasil audit & perubahan (Fase 1)

| Temuan | Tindakan |
| --- | --- |
| `authMiddleware` sudah dipasang pada seluruh route `/hewan` | Dipertahankan, diverifikasi lewat Postman |
| Password sudah di-hash bcrypt saat register | Dipertahankan |
| `.env` berisi secret ikut ter-commit | Ditambahkan `.env.example`; `.env` diabaikan git |
| Belum ada handler 404 | Ditambahkan `notFoundHandler` |
| Belum ada global error handler | Ditambahkan `errorHandler` (+ body JSON invalid → 400) |
| Validasi hewan sudah ditulis tetapi belum dipasang di route | Dipasang pada `POST` dan `PUT` |
| Validasi tanggal mewajibkan `tanggal_lahir` | Dibuat opsional agar sesuai model (`allowNull: true`) |
| Validasi status belum ada | Ditambahkan enum `tersedia` / `terjual` |
| Belum ada endpoint search/pagination | Dicatat; pencarian dilakukan di sisi client aplikasi |

Catatan: `401` dan `403` tetap dipertahankan sesuai perilaku backend asli.
Aplikasi mobile menangani keduanya sebagai sesi berakhir.

---

## Keamanan

- JWT ditandatangani `JWT_SECRET`, berlaku 1 hari.
- Password tidak pernah dikembalikan pada response (`delete userJson.password`).
- Gunakan `JWT_SECRET` acak yang panjang; jangan memakai nilai contoh.
- Untuk produksi: aktifkan HTTPS, rate limiting, dan validasi input yang lebih ketat.
