# Rencana — Fondasi frontend (F0-B)

Tanggal: 2026-12-11
Pemilik: Muhammad Naufal Sahidan

## Lingkup

- Instal `lucide-react`, `@fontsource-variable/bricolage-grotesque`, dan `@fontsource/atkinson-hyperlegible`.
- Salin token dan aturan global dari `DESIGN.md` 3.5 ke `src/styles/tokens.css`.
- Buat `lib/format.js`, `routes/menu.js`, `api/client.js`, `lib/errors.js`.
- Buat `auth/AuthContext`, `auth/useAuth`, `auth/ProtectedRoute`.
- Buat komponen dasar di `components/ui/`: `Button`, `Field`, `ErrorSummary`, `Badge`, `Toast`, `Dialog`, `EmptyState`, `Skeleton`.
- Buat `layouts/AppShell` dengan sidebar Grafit (≥ 768px) dan navigasi bawah (< 768px), menu dari `GET /api/me`, serta menu avatar.
- Buat halaman placeholder per peran dan rute `/siswa`, `/mentor`, `/admin`, `/akun`, `/masuk`, `/daftar`.
- Tambah `frontend/README.md`.

## Batas

- Form login, registrasi, dan halaman fitur bukan bagian F0-B; milik F1 dan tugas masing-masing anggota.
- Tanpa data dummy dan tanpa login palsu. `AuthContext` memakai token di `localStorage` dan memanggil `GET /api/me`; tanpa token, pengguna diarahkan ke placeholder masuk.
- Tailwind hanya memakai token `DESIGN.md`; tidak ada hex mentah di komponen, tidak ada mode gelap, tidak ada animasi masuk saat gulir.

## Peta berkas

```
frontend/
  src/
    api/client.js          Axios + interceptor Authorization/401 + normalisasi error
    lib/errors.js          ApiError dan helper
    lib/format.js          rupiah, tanggal, jam, durasi, rating
    routes/menu.js         ID menu -> label, ikon, rute
    auth/AuthContext.jsx   token, user dari /me, login/logout, loading/error
    auth/useAuth.js        hook context
    auth/ProtectedRoute.jsx role guard dan pengalihan
    components/ui/         komponen dasar sesuai DESIGN.md 4
    layouts/AppShell.jsx   sidebar + top bar + navigasi bawah + menu avatar
    pages/                 placeholder per peran dan laman publik
    styles/tokens.css      token desain dan aturan global
  App.jsx                  peta rute
  main.jsx                provider dan BrowserRouter
```

## Verifikasi

- `npm run build` harus lulus.
- `npm run lint` harus lulus.
- Cek `format.js` dengan `node --test` untuk contoh `Rp127.500`, `Kamis, 11 Des 2026`, `14.00–15.30`, dan `4,8 dari 5`.
- Periksa render statis/build dan daftar periksa `DESIGN.md` 9 untuk komponen yang dipakai.

## Keputusan kecil

- Kunci token di `localStorage`: `aksora.token`.
- `GET /api/me` dipakai saat ada token; 401 menghapus token dan membuka `/masuk`.
- Placeholder memakai `Skeleton` dan teks eksplisit bahwa halaman belum terhubung ke fitur.