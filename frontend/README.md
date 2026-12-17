# Frontend Aksora

React 19 + Vite 8, JavaScript, Tailwind CSS v4, React Router 7, dan Axios. Tampilan mengikuti `DESIGN.md`: tema terang, skema 60-30-10 (Kertas/Putih, Grafit, Merah pena), Bricolage Grotesque untuk judul, dan Atkinson Hyperlegible untuk isi.

## Prasyarat

- Node.js 22 LTS atau lebih baru
- Backend Aksora berjalan di `http://localhost:8080` untuk mengambil data dan login (F1)

## Menjalankan

```bash
npm install
npm run dev
```

Buka `http://localhost:5173`. Default API ada di `http://localhost:8080/api`; sesuaikan dengan `VITE_API_URL` di `.env` atau `.env.example`.

## Build dan lint

```bash
npm run build
npm run lint
```

## Struktur fondasi

```
src/
  api/            client.js (Axios + interceptor token/401)
  auth/           AuthContext, useAuth, ProtectedRoute
  components/ui/  Button, Field, ErrorSummary, Badge, Toast, Dialog, EmptyState, Skeleton
  layouts/        AppShell (sidebar + navigasi bawah + menu avatar)
  lib/            format.js (rupiah, tanggal, jam, durasi, rating), errors.js
  pages/          halaman placeholder per peran
  routes/         menu.js (ID menu -> label, ikon, rute)
  styles/         tokens.css (token desain dari DESIGN.md 3.5)
```

`AuthContext` menyimpan token di `localStorage` kunci `aksora.token`, lalu memanggil `GET /api/me`. Saat ada token tetapi sesi berakhir (401), token dihapus dan pengguna dibuka di `/masuk`. Form login, registrasi, dan halaman fitur belum termasuk fondasi ini; itu pekerjaan F1 dan masing-masing anggota.

## Catatan

- Halaman placeholder memakai `Skeleton` dan teks bahwa fitur belum terhubung.
- Semua komponen memakai token `DESIGN.md`; jangan menambah hex mentah, radius baru, atau mode gelap.
- Ubah komponen bersama lewat pull request, bukan varian pribadi.
