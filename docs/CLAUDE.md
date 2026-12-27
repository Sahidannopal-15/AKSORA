# CLAUDE.md — Aksora

Aplikasi booking mentor-siswa untuk tugas besar PBO (Kelompok 1, Universitas Telkom). Backend Java Spring Boot, frontend React, database PostgreSQL. Tujuan ganda: aplikasi web yang jalan, dan konsep OOP yang **terlihat di dalam kode**.

## Baca dulu

| Butuh | Baca |
|---|---|
| Fitur, aturan bisnis R1–R23, batas cakupan | `PRD.md` |
| Class diagram, enum, model data, API, keamanan, struktur frontend | `ARCHITECTURE.md` |
| Warna, huruf, komponen, layar, bahasa antarmuka | `DESIGN.md` |
| Siapa memiliki apa dan kontrak antaranggota | `TASK.md` |
| Cara menjalankan | `README.md` |

Sebelum mulai bekerja, pastikan siapa anggota yang sedang memakai Claude Code dan fitur mana yang dikerjakan (lihat `TASK.md`). Jika permintaan menyentuh paket milik anggota lain, tanyakan dulu.

## Perintah

Berlaku setelah fondasi minggu 1 (F0) selesai. Bila berkas `pom.xml` atau `package.json` belum ada, jangan menebak; tanyakan.

```bash
docker compose up -d                          # PostgreSQL
cd backend  && ./mvnw spring-boot:run         # API di :8080, Swagger di /swagger-ui.html
cd backend  && ./mvnw test                    # semua test
cd backend  && ./mvnw test -Dtest=BookingTest # satu class test
cd frontend && npm install && npm run dev     # UI di :5173
cd frontend && npm run build && npm run lint
```

## Aturan arsitektur (pendekatan "domain kaya, service tipis")

1. **Aturan bisnis ada di class domain** (`Booking.konfirmasi()`, `Jadwal.isBentrok()`), bukan di controller atau service. Entity yang hanya berisi getter/setter dianggap salah.
2. **Service** hanya: `@Transactional`, memuat entity, memanggil method domain, menyimpan. Pemeriksaan siapa pelakunya ada di method pintu masuk pada class aktor (`Siswa`/`Mentor`, misalnya `siswa.batalkanBooking(b)`), bukan di service. **Controller** hanya: validasi DTO, memanggil service, memetakan respons.
3. Method domain menerima objek lain sebagai argumen; domain tidak memanggil repository dan tidak tahu HTTP.
4. Tanpa Lombok. Atribut `private`, getter/setter eksplisit, konstruktor `protected` tanpa argumen hanya untuk JPA, konstruktor publik yang memvalidasi. Setter hanya untuk atribut tanpa aturan; atribut yang punya aturan (status booking, verifikasi, aktif) berubah lewat method perilaku, bukan setter publik.
5. Uang `BigDecimal`; tanggal dan jam `LocalDate`/`LocalTime` dengan zona Asia/Jakarta. Jangan pakai `double` untuk uang.
6. Pelanggaran aturan bisnis: lempar `AturanBisnisException` (422), `DilarangException` (403), `TidakDitemukanException` (404). Pesan dalam bahasa Indonesia yang bisa tampil ke pengguna. Hasil bisnis yang normal (misalnya pembayaran GAGAL) dikembalikan sebagai respons biasa, bukan exception, supaya transaksi tidak di-rollback.
7. Jangan membocorkan entity atau `passwordHash` ke respons; pakai `record` DTO.
8. Skema database hanya lewat migrasi Flyway bernama `V<yyyyMMddHHmm>__<deskripsi>.sql`. Migrasi yang sudah di-merge tidak diedit. Stempel waktu harus lebih baru daripada migrasi tabel yang direferensikan foreign key-nya (`ARCHITECTURE.md` bagian 5).
9. Satu paket fitur = satu pemilik. Signature method pada kontrak (`TASK.md` bagian 4) dan diagram (`ARCHITECTURE.md` bagian 4) tidak diubah sepihak; kalau perlu berubah, perbarui dokumen lebih dulu.

## Konvensi kode

- Istilah domain berbahasa Indonesia sesuai diagram (`Booking`, `Jadwal`, `hitungBiaya`); istilah teknis tetap Inggris (`Service`, `Repository`, `Controller`). Komentar dan pesan commit berbahasa Indonesia, dengan awalan `feat:`, `fix:`, `test:`, `docs:`.
- Test domain tidak membutuhkan Spring atau database. Tiap aturan R milik fitur punya minimal satu test; nama test menjelaskan perilaku (`tolakBookingMembebaskanJadwal`). Constraint database (unique index R13, `pembayaran.booking_id` unik) diuji dengan Testcontainers. Test yang bergantung waktu memakai tanggal jauh ke depan atau ke belakang, atau menyuntikkan `Clock`; jangan bergantung pada jam saat test dijalankan.
- Frontend: JavaScript (bukan TypeScript), satu folder fitur per pemilik, data server lewat `api/` + hook `useAsync`, tanpa Redux.

## Desain frontend

Untuk pekerjaan tampilan, ikuti `DESIGN.md` dan skill **frontend-design**; skill ui-ux-pro-max tidak dipakai sebagai acuan desain; aturan mutu yang sudah diadopsi tertulis di `DESIGN.md` bagian 8 dan 11.

- Hanya token dan komponen di `DESIGN.md`; tidak ada hex mentah, radius baru, atau warna di luar bagian 3.1.
- Skema **60-30-10**: 60% Kertas/Putih, 30% Grafit, 10% Merah pena. Merah hanya sebagai aksen (tombol Utama, slot dipilih, kesalahan, centang); maksimal dua tombol Utama terlihat bersamaan.
- Teks di atas Merah selalu Putih, teks di atas Grafit selalu Putih atau Grafit terang. Gaya global elemen hanya di dalam `@layer base`; tautan bertampilan tombol memakai komponen `Button`. Ukur kontras di browser, bukan hanya dari berkas token.
- Satu momen berani saja (Papan Jadwal dan centang pena merah). Tanpa animasi masuk saat gulir, tanpa kartu seragam, tanpa label HURUF BESAR.
- Teks antarmuka berbahasa Indonesia, sapaan "kamu", nama aksi sama di tombol dan toast (`DESIGN.md` bagian 7). Uang dan tanggal lewat `lib/format.js`.
- Sebelum menyatakan halaman selesai, jalankan daftar periksa `DESIGN.md` bagian 9, termasuk uji pada lebar 375, 768, 1024, dan 1440px.

## Jangan

- Mengerjakan non-tujuan: payment gateway, refund, email/WhatsApp, chat, reset password, unggah foto, mode gelap (`PRD.md` bagian 2).
- Membuat `docs/api.md`; dokumentasi API otomatis dari Swagger.
- Menambah dependensi besar atau pola arsitektur baru (microservice, event bus, cache, DDD penuh) tanpa persetujuan kelompok.
- Menyimpan rahasia atau `.env` ke git; menulis `passwordHash` atau token ke log.
- Menyatakan pekerjaan selesai sebelum `./mvnw test` hijau (untuk backend) dan daftar periksa `DESIGN.md` terpenuhi (untuk frontend).

## Saat berubah

Bila class, method, endpoint, atau tabel berubah, perbarui diagram atau tabel di `ARCHITECTURE.md` pada pull request yang sama. Bila aturan bisnis berubah, perbarui `PRD.md` bagian 4 dan test-nya.
