# TASK — Pembagian Kerja Aksora

Turunan dari dokumen lain: nomor aturan (R1–R23) dan fitur (F1–F10) mengacu ke `PRD.md`; signature method, enum, model data, dan API mengacu ke `ARCHITECTURE.md`; tampilan frontend mengacu ke `DESIGN.md`. Jika ada perbedaan, dokumen sumbernya yang benar; ubah dokumen lebih dulu, baru kode.

## 1. Ringkasan pembagian

| Anggota | Fitur | Class milik | Fondasi minggu 1 |
|---|---|---|---|
| 1. Raihan Ziyadh Abbywiki | F1 Registrasi/login, F7 Absensi | `User`, `Siswa`, `Absensi`, `StatusAbsensi`, paket `security` | Keamanan JWT |
| 2. Kedung Apta Fortino T | F2 Profil mentor dan mapel, F3 Pencarian | `Mentor`, `Mapel`, `Jenjang` | Kerangka backend |
| 3. Izanaqi Ajwad Albar | F4 Jadwal, F10 Kelas | `Jadwal`, `StatusJadwal`, `Kelas` | Kerangka frontend dan komponen dasar |
| 4. Muhammad Naufal Sahidan | F5 Booking dan konfirmasi | `Booking`, `StatusBooking` | Setup repo, project kosong, Docker Compose, CI |
| 5. Jonatannael Panjaitan | F6 Pembayaran | `Pembayaran`, `MetodePembayaran`, `TransferBank`, `EWallet`, `Qris`, `MetodePembayaranFactory`, `StatusPembayaran`, `KodeMetode` | — |
| 6. Arsyafandi Ilyasa | F8 Rating, F9 Administrasi | `Rating`, `Admin`, `LaporanPlatform` | — |

Penugasan fondasi (kolom kanan) adalah usulan agar beban seimbang; boleh ditukar asal PIC-nya jelas.

## 2. Aturan kerja bersama

1. **Satu folder paket = satu pemilik.** Jangan mengubah paket orang lain; minta lewat issue atau pull request ke pemiliknya.
2. **Signature method di bagian 4 tidak diubah sepihak.** Kalau perlu berubah, ubah diagram di `ARCHITECTURE.md` dan kabari yang memakainya.
3. **Branch:** `feat/<fitur>-<nama>` dari `main`; pull request wajib direview satu orang; `main` tidak di-push langsung.
4. **Migrasi Flyway** bernama `V<yyyyMMddHHmm>__<deskripsi>.sql` (stempel waktu, bukan nomor urut) agar tidak bentrok antaranggota. Jangan mengedit migrasi yang sudah di-merge; buat migrasi baru.
5. **Tidak memakai Lombok.** Getter/setter ditulis eksplisit.
6. **Aturan bisnis di class domain**, bukan di controller. Service hanya transaksi, repository, dan pemeriksaan hak akses.
7. **Setiap aturan R milik fitur kamu punya minimal satu test** yang gagal bila aturannya dilanggar.
8. **Swagger:** tiap endpoint diberi `@Operation` ringkas supaya dokumentasi API otomatis terisi.
9. **Pesan commit:** `feat:`, `fix:`, `test:`, `docs:`.
10. **Frontend mengikuti `DESIGN.md`:** hanya token dan komponen di dokumen itu, skema warna 60-30-10 (merah hanya sebagai aksen), teks antarmuka sesuai bagian 7, dan lolos daftar periksa bagian 9 sebelum pull request dibuka.

## 3. Fondasi minggu 1 (F0)

Selesai sebelum fitur lain dimulai (target akhir minggu 1).

### F0-0. Setup repo — Naufal
Dikerjakan paling awal lewat `setup.sh`.
- [ ] Project Spring Boot 4.1 (Java 21, Maven): Web, Data JPA, Security, Validation, PostgreSQL, Flyway, springdoc-openapi, Testcontainers.
- [ ] Project Vite + React dengan Tailwind, React Router, Axios terpasang.
- [ ] `docker-compose.yml`, `application.properties`, `.env.example` backend dan frontend.
- [ ] CI GitHub Actions, push ke GitHub, proteksi `main`, undang anggota.

### F0-A. Kerangka backend — Naufal
- [ ] Migrasi baseline Flyway kosong yang berjalan.
- [ ] Paket `common`: seluruh enum di `ARCHITECTURE.md` bagian 4.1, exception domain (`AturanBisnisException`, `TidakDitemukanException`, `DilarangException`), `@RestControllerAdvice` yang menghasilkan `ProblemDetail`.
- [ ] Entity acuan lengkap `Mapel` (konstruktor protected untuk JPA, konstruktor publik dengan validasi, getter/setter, repository, migrasi, satu unit test) sebagai contoh gaya kode.
- [ ] README: cara menjalankan backend dalam satu halaman.

### F0-B. Kerangka frontend — Naufal
- [ ] Instance Axios berisi interceptor `Authorization` dan penanganan 401.
- [ ] Layout dasar, komponen navigasi yang membaca daftar `menu` dari `GET /api/me`, halaman placeholder per peran.
- [ ] README cara menjalankan frontend.
- [ ] Pasang `lucide-react`, `@fontsource-variable/bricolage-grotesque`, `@fontsource/atkinson-hyperlegible`; salin token dari `DESIGN.md` bagian 3.5 ke `src/styles/tokens.css`.
- [ ] `lib/format.js` (rupiah, tanggal, jam sesuai `DESIGN.md` 7.1) dan `routes/menu.js` (ID menu → label, ikon, rute sesuai `DESIGN.md` 5.1).
- [ ] Komponen dasar di `components/ui/` sesuai `DESIGN.md` bagian 4: `Button` (4 varian), `Field`, `ErrorSummary`, `Badge` status, `Toast`, `Dialog`, `EmptyState`, `Skeleton`.
- [ ] `AppShell`: sidebar Grafit (≥ 768px) dan navigasi bawah (< 768px), menu dari `GET /me`.

### F0-C. Keamanan — Naufal
- [ ] `SecurityConfig` (stateless, CORS untuk origin Vite dev), `JwtService` (buat dan validasi token 1 jam), `JwtAuthFilter`, `@PreAuthorize` aktif.
- [ ] Rahasia JWT dan akun admin awal dari variabel lingkungan.

### F0-D. Kerangka class — semua
Setiap anggota membuat **kerangka** class miliknya (atribut, konstruktor, getter, signature method dengan isi `throw new UnsupportedOperationException("TODO <nama>")`) dan merge ke `main` agar kode anggota lain bisa dikompilasi sejak awal. Isi sebenarnya menyusul di minggu fiturnya.

## 4. Kontrak antar anggota

Method dan class berikut dipakai orang lain. Signature-nya tetap.

| Pemilik | Kontrak | Dipakai oleh |
|---|---|---|
| Raihan | `User` (abstract) dengan `getRole()`, `getMenuDashboard()` (daftar ID menu per peran: `ARCHITECTURE.md` 9.3); `Siswa.getJenjang()` | semua, Izanaqi (Kelas) |
| Raihan | `new Absensi(Booking, StatusAbsensi, String)`, `Absensi.getStatus()`; enum `StatusAbsensi` | Naufal, Ilyas |
| Apta | `Mentor.mengajar(Mapel)`, `Mentor.getTarifPerJam()`, `Mentor.setTerverifikasi(boolean)`, `Mentor.isTerverifikasi()` | Naufal, Ilyas |
| Apta | `MapelRepository`, `Mapel` | Ilyas (CRUD admin), Naufal |
| Izanaqi | `new Jadwal(Mentor, LocalDate, LocalTime, LocalTime)`, `isTersedia()`, `isBentrok(Jadwal)`, `tandaiDipesan()`, `bebaskan()`, `hitungDurasiMenit()`, `getMentor()` | Apta, Naufal |
| Naufal | `new Booking(Siswa, Jadwal, Mapel)`, `hitungBiaya()`, `isLunas()`, `dimilikiOleh(User)`, `getStatus()`, `getJadwal()`, `getAbsensi()`, `konfirmasi()`, `tolak()`, `batalkan()`, `bayar(MetodePembayaran)`, `tambahAbsensi(...)`, `tambahRating(...)` | Raihan, Apta, Jonatannael, Ilyas |
| Naufal | `BookingRepository.existsByJadwalId(Long)` | Izanaqi (R9) |
| Jonatannael | `new Pembayaran(Booking)`, `proses(MetodePembayaran)`, `getStatus()`, `getJumlah()`; `MetodePembayaranFactory.buat(KodeMetode, DetailMetode)` | Naufal |
| Jonatannael | `PembayaranRepository.jumlahPendapatan()` (jumlah semua LUNAS) | Ilyas |
| Ilyas | `new Rating(Booking, int, String)`; `RatingRepository.rataRataByMentorId(Long)` | Naufal, Apta |

Pembagian tanggung jawab di `Booking` (Naufal): method `bayar`, `tambahAbsensi`, `tambahRating` hanya menjaga **syarat status** (R15, R19, R20), lalu membuat objek anaknya lewat konstruktor milik anggota lain. Pemeriksaan "siapa pelakunya" dilakukan oleh pintu masuk: `Siswa.beriRating`, `Mentor.catatAbsensi`, atau service untuk pembayaran.

## 5. Tugas per anggota

### Anggota 1 — Raihan Ziyadh Abbywiki

**Fitur:** F1 Registrasi, login, ubah akun · F7 Absensi dan penyelesaian sesi
**Aturan yang dimiliki:** R1, R2, R19

**Output yang diharapkan:** Siswa dan Mentor bisa daftar dan login dengan role yang benar; user nonaktif ditolak; mentor dapat mencatat absensi dan booking menjadi SELESAI.

- [ ] **T1.1 User (abstract):** atribut private `id, nama, email, passwordHash, aktif`, `#role`; konstruktor protected; getter; `cocokPassword(raw, encoder)`, `ubahProfil(nama)`, `ubahPassword(lama, baru, encoder)` (menolak password lama yang salah, R1); `getMenuDashboard()` abstract. Pemetaan JPA `SINGLE_TABLE` dengan `@DiscriminatorColumn(name="role")`.
- [ ] **T1.2 Siswa:** atribut `jenjang`, `sekolah`; override `getMenuDashboard()` (ID menu SISWA, `ARCHITECTURE.md` 9.3); `buatBooking(jadwal, mapel)` mengembalikan `new Booking(this, jadwal, mapel)`; `beriRating(booking, skor, ulasan)` memeriksa `booking.dimilikiOleh(this)` lalu memanggil `booking.tambahRating(...)`.
- [ ] **T1.3 Migrasi** tabel `users` termasuk check constraint kolom wajib per role.
- [ ] **T1.4 AuthService dan controller:** `POST /auth/register` (R1, R2: hanya SISWA/MENTOR, email unik tanpa membedakan huruf besar/kecil), `POST /auth/login` (menolak user nonaktif), `GET /me` (mengembalikan data user + `menu`), `PUT /me`, `PUT /me/password`.
- [ ] **T1.5 Admin awal:** `AdminSeeder` membuat akun admin dari `ADMIN_EMAIL`/`ADMIN_PASSWORD` bila belum ada. (Class `Admin` dibuat Ilyas; koordinasikan konstruktornya.)
- [ ] **T1.6 Absensi:** entity `Absensi` (`status`, `catatan`, `dicatatPada`, relasi satu-satu ke `Booking`, unik per booking), konstruktor `Absensi(Booking, StatusAbsensi, String)`; migrasi; `POST /bookings/{id}/absensi` memanggil `mentor.catatAbsensi(...)` milik Apta.
- [ ] **T1.7 Frontend (ikuti `DESIGN.md`):** halaman login, registrasi (pilih peran), ubah profil dan password; `AuthContext`, `ProtectedRoute` berdasarkan role; komponen `AbsensiForm` yang dipasang Naufal di halaman permintaan booking mentor.
- [ ] **T1.8 Test:** `cocokPassword` benar/salah; `ubahPassword` menolak password lama salah; registrasi menolak email ganda dan peran ADMIN; login user nonaktif ditolak; absensi ditolak jika belum lunas/bukan milik mentor/ganda (R19).

**Dependensi:** `Booking` (Naufal) untuk T1.6; `Mentor.catatAbsensi` (Apta); `Admin` (Ilyas) untuk T1.5.

---

### Anggota 2 — Kedung Apta Fortino T

**Fitur:** F2 Profil mentor dan mapel · F3 Pencarian mentor
**Aturan yang dimiliki:** R3, R4, R5, R6

**Output yang diharapkan:** Mentor mengisi bio dan tarif, menambah mapel; siswa mencari mentor terverifikasi berdasarkan mapel dan jenjang beserta rating rata-ratanya.

- [ ] **T2.1 Kerangka backend (F0-A)** — lihat bagian 3.
- [ ] **T2.2 Mapel dan Jenjang:** entity acuan (dari F0-A), `MapelRepository`, `GET /mapel` (publik). CRUD admin dikerjakan Ilyas memakai repository ini.
- [ ] **T2.3 Mentor:** atribut private `bio, tarifPerJam (BigDecimal), terverifikasi, daftarMapel (many-to-many), daftarJadwal (one-to-many, cascade + orphanRemoval)`; konstruktor; getter/setter; `getMenuDashboard()` (ID menu MENTOR, `ARCHITECTURE.md` 9.3).
- [ ] **T2.4 Perilaku Mentor:** `ubahProfil(bio, tarif)` menolak tarif ≤ 0 (R3); `tambahMapel` menolak duplikat (R4); `hapusMapel`; `mengajar(mapel)`; `tambahJadwal(tanggal, mulai, selesai)` membuat `new Jadwal(this, ...)` dan menolak bila `isBentrok` dengan jadwal yang ada (R8); `konfirmasiBooking`, `tolakBooking`, `catatAbsensi` memeriksa bahwa booking milik jadwalnya sebelum mendelegasikan ke `Booking`.
- [ ] **T2.5 MentorService dan pencarian:** `cari(mapelId, jenjang)` hanya mengembalikan mentor terverifikasi (R5) yang mengajar mapel dengan jenjang tersebut (R6), disertai rating rata-rata dari `RatingRepository.rataRataByMentorId` (Ilyas).
- [ ] **T2.6 Endpoint:** `PUT /mentor/profil`, `POST/DELETE /mentor/mapel/{mapelId}`, `GET /mentors`, `GET /mentors/{id}`.
- [ ] **T2.7 Migrasi:** kolom khusus mentor, tabel `mentor_mapel`.
- [ ] **T2.8 Frontend (ikuti `DESIGN.md`):** halaman profil mentor (edit bio/tarif, tambah/hapus mapel); halaman cari mentor (filter mapel + jenjang), kartu hasil, halaman detail mentor yang menyusun komponen jadwal (Izanaqi) dan daftar rating (Ilyas).
- [ ] **T2.9 Test:** tarif 0/negatif ditolak; mapel ganda ditolak; mentor belum terverifikasi tidak muncul; filter mapel/jenjang benar; `tambahJadwal` menolak slot bentrok.

**Dependensi:** `Jadwal` (Izanaqi) untuk T2.4; `RatingRepository` (Ilyas) untuk T2.5; `Booking` (Naufal) untuk delegasi.

---

### Anggota 3 — Izanaqi Ajwad Albar

**Fitur:** F4 Jadwal mentor · F10 Kelas
**Aturan yang dimiliki:** R7, R8, R9, R23

**Output yang diharapkan:** Mentor menambah dan menghapus slot tanpa bentrok; siswa melihat slot tersedia; mentor mengelola kelas dan anggotanya.

- [ ] **T3.1 Kerangka frontend (F0-B)** — lihat bagian 3.
- [ ] **T3.2 Jadwal:** atribut private `id, mentor, tanggal, jamMulai, jamSelesai, status (StatusJadwal)`; konstruktor publik memvalidasi R7 (selesai setelah mulai, durasi ≥ 30 menit, belum lewat, zona Asia/Jakarta); getter/setter.
- [ ] **T3.3 Perilaku Jadwal:** `hitungDurasiMenit()`; `isTersedia()` (diturunkan dari status dan belum lewat, bukan atribut terpisah); `isBentrok(Jadwal lain)` (mentor dan tanggal sama, rentang waktu beririsan); `tandaiDipesan()` melempar exception bila tidak TERSEDIA; `bebaskan()`; `getMentor()`.
- [ ] **T3.4 JadwalService dan endpoint:** `GET /mentors/{id}/jadwal` (hanya yang tersedia), `GET /mentor/jadwal` (semua milik sendiri), `POST /mentor/jadwal`, `DELETE /mentor/jadwal/{id}` (ditolak bila pernah punya booking, R9, memakai `BookingRepository.existsByJadwalId`).
- [ ] **T3.5 Migrasi:** tabel `jadwal` dengan check `jam_selesai > jam_mulai`.
- [ ] **T3.6 Kelas:** entity `Kelas` (`nama, jenjang, mentor`, many-to-many ke `Siswa`); `tambahSiswa(siswa)` menolak jenjang berbeda dan duplikat (R23); `keluarkanSiswa`; `getDaftarSiswa()`; migrasi `kelas`, `kelas_siswa`.
- [ ] **T3.7 Kelas service dan endpoint:** `GET/POST /mentor/kelas`, `POST /mentor/kelas/{id}/siswa` (berdasarkan email siswa), `DELETE /mentor/kelas/{id}/siswa/{siswaId}`, `GET /siswa/kelas`; hanya mentor pemilik kelas yang boleh mengubah.
- [ ] **T3.8 Frontend (ikuti `DESIGN.md`):** halaman kelola jadwal mentor (form tambah, daftar, hapus); komponen `DaftarJadwal` yang dipakai di detail mentor, dengan tombol Pesan yang dihubungkan Naufal; halaman kelola kelas (mentor) dan kelas saya (siswa).
- [ ] **T3.9 Test:** konstruktor menolak jam terbalik/terlalu pendek/sudah lewat; `isBentrok` untuk berimpit, bersentuhan ujung, dan tanggal berbeda; `hitungDurasiMenit`; `tandaiDipesan` dua kali ditolak; Kelas menolak siswa berjenjang lain dan duplikat.

**Dependensi:** `Mentor` (Apta) untuk konstruktor Jadwal; `Siswa` (Raihan) untuk Kelas; `BookingRepository` (Naufal) untuk R9.

---

### Anggota 4 — Muhammad Naufal Sahidan

**Fitur:** F5 Booking dan konfirmasi sesi
**Aturan yang dimiliki:** R10, R11, R12, R13, R14, serta penjagaan status R15, R19, R20

**Output yang diharapkan:** Siswa memesan slot, mentor mengonfirmasi atau menolak, siswa dapat membatalkan; status berubah sesuai alur; biaya dihitung otomatis dari snapshot tarif; siswa dan mentor melihat riwayat.

- [ ] **T4.1 Booking dan StatusBooking:** atribut private `id, siswa, jadwal, mapel, status, tarifSaatBooking, dibuatPada`, relasi anak satu-satu `pembayaran, absensi, rating` (cascade, bagian dari komposisi).
- [ ] **T4.2 Konstruktor `Booking(siswa, jadwal, mapel)`:** memeriksa `jadwal.isTersedia()` dan `jadwal.getMentor().mengajar(mapel)` (R10), menyalin tarif mentor ke `tarifSaatBooking`, status MENUNGGU, memanggil `jadwal.tandaiDipesan()`.
- [ ] **T4.3 `hitungBiaya()` (R14):** tarif snapshot × durasi menit ÷ 60, `BigDecimal` dibulatkan HALF_UP ke rupiah penuh.
- [ ] **T4.4 Transisi status:** `konfirmasi()` dan `tolak()` hanya dari MENUNGGU (R11; tolak membebaskan jadwal); `batalkan()` dari MENUNGGU atau DIKONFIRMASI dan belum lunas (R12; membebaskan jadwal); `isLunas()`; `dimilikiOleh(User)`.
- [ ] **T4.5 Penjaga anak:** `bayar(metode)` hanya dari DIKONFIRMASI, menolak bila sudah LUNAS, memakai `Pembayaran` yang ada atau membuat `new Pembayaran(this)` lalu `proses(metode)` (R15, R16); `tambahAbsensi(status, catatan)` hanya jika DIKONFIRMASI + lunas + belum ada absensi, lalu status menjadi SELESAI (R19); `tambahRating(skor, ulasan)` hanya jika SELESAI + absensi HADIR + belum ada rating (R20).
- [ ] **T4.6 Migrasi:** tabel `booking` dengan unique index parsial `jadwal_id` untuk status MENUNGGU/DIKONFIRMASI/SELESAI (R13).
- [ ] **T4.7 BookingService (transaksional) dan endpoint:** `POST /bookings`, `GET /bookings` (siswa: miliknya; mentor: pada jadwalnya), `GET /bookings/{id}` (hanya pihak terkait), `PATCH /bookings/{id}/konfirmasi|tolak|batal`; menerjemahkan pelanggaran unique index menjadi respons 409.
- [ ] **T4.8 Frontend (ikuti `DESIGN.md`):** tombol Pesan di komponen jadwal (memilih mapel yang diajarkan mentor); halaman riwayat booking siswa (status, aksi batal, tautan bayar ke halaman Jonatannael, tautan rating ke form Ilyas); halaman permintaan booking mentor (konfirmasi/tolak, memasang `AbsensiForm` milik Raihan).
- [ ] **T4.9 Test:** booking jadwal tidak tersedia ditolak; mapel yang tidak diajarkan ditolak; jadwal dipesan dan bebas kembali setelah tolak/batal; biaya tepat (misalnya 90 menit × tarif 100.000 = 150.000) dan tidak berubah saat tarif mentor diubah; transisi ilegal ditolak; batal setelah lunas ditolak; penjaga absensi dan rating; test integrasi (`@DataJpaTest` + Testcontainers) bahwa unique index parsial menolak dua booking aktif untuk satu jadwal (R13).

**Dependensi:** `Jadwal` (Izanaqi), `Mentor.mengajar` (Apta), `Pembayaran`/`Absensi`/`Rating` konstruktor (Jonatannael, Raihan, Ilyas). Selama belum merge, pakai kerangka class dari F0-D.

---

### Anggota 5 — Jonatannael Panjaitan

**Fitur:** F6 Pembayaran sesi
**Aturan yang dimiliki:** R15, R16, R17, R18

**Output yang diharapkan:** Siswa membayar booking terkonfirmasi lewat metode pilihannya; jumlah selalu dari `hitungBiaya()`; pembayaran ganda dan oleh pihak lain ditolak; riwayat pembayaran siswa tersedia.

- [ ] **T5.1 Enum:** `KodeMetode` (TRANSFER_BANK, E_WALLET, QRIS), `StatusPembayaran` (BELUM_BAYAR, LUNAS, GAGAL).
- [ ] **T5.2 Interface `MetodePembayaran`:** `getNamaMetode()`, `proses(BigDecimal jumlah) : boolean`.
- [ ] **T5.3 Tiga implementasi:** `TransferBank` (validasi nomor rekening 8–16 digit angka), `EWallet` (nomor HP diawali 08, 10–13 digit), `Qris` (selalu berhasil) sesuai R18.
- [ ] **T5.4 `MetodePembayaranFactory.buat(KodeMetode, DetailMetode)`:** satu-satunya tempat pemilihan implementasi dari isi request.
- [ ] **T5.5 Pembayaran:** atribut private `id, booking, jumlah, status, metode (KodeMetode), tanggalBayar`; konstruktor `Pembayaran(Booking)` mengisi `jumlah = booking.hitungBiaya()` (R17) dengan status BELUM_BAYAR; `proses(MetodePembayaran m)` memanggil `m.proses(jumlah)`, mengatur LUNAS + `tanggalBayar` atau GAGAL, menolak jika sudah LUNAS (R16); getter/setter.
- [ ] **T5.6 Migrasi:** tabel `pembayaran` dengan `booking_id` unik; tidak menyimpan nomor rekening/HP.
- [ ] **T5.7 PembayaranService dan endpoint:** `POST /bookings/{id}/pembayaran` (memeriksa siswa pemilik, R15), `GET /bookings/{id}/pembayaran`, `GET /pembayaran` (riwayat siswa); `PembayaranRepository.jumlahPendapatan()` untuk Ilyas.
- [ ] **T5.8 Frontend (ikuti `DESIGN.md`):** halaman pembayaran (rincian biaya, pilihan metode, isian data sesuai metode, tombol bayar), riwayat pembayaran siswa, penanda status lunas yang dipakai Naufal di riwayat booking.
- [ ] **T5.9 Test:** tiga implementasi diuji lewat tipe `MetodePembayaran` (demonstrasi polimorfisme); pembayaran sukses menjadi LUNAS dengan jumlah = `hitungBiaya()`; nomor rekening/HP tidak valid menjadi GAGAL lalu bisa dicoba lagi; bayar ulang setelah LUNAS ditolak; booking belum dikonfirmasi atau ditolak tidak bisa dibayar; siswa lain tidak bisa membayar; test integrasi bahwa `pembayaran.booking_id` unik.

**Dependensi:** `Booking.hitungBiaya()` dan penjaga `bayar` (Naufal).

---

### Anggota 6 — Arsyafandi Ilyasa

**Fitur:** F8 Rating dan ulasan · F9 Administrasi
**Aturan yang dimiliki:** R20 (sisi Rating), R21, R22

**Output yang diharapkan:** Rating sah (1–5) tersimpan sekali per sesi selesai; admin dapat memverifikasi mentor, menonaktifkan user, mengelola mapel, dan melihat laporan platform.

- [ ] **T6.1 Rating:** atribut private `id, booking, skor, ulasan, dibuatPada`; konstruktor `Rating(Booking, int, String)` menolak skor di luar 1–5; `isSkorValid()`; getter; relasi satu-satu ke `Booking` (unik); migrasi.
- [ ] **T6.2 RatingService dan endpoint:** `POST /bookings/{id}/rating` (memakai `siswa.beriRating`), `GET /mentors/{id}/rating` (daftar ulasan); `RatingRepository.rataRataByMentorId(Long)` untuk Apta (R21: dihitung dari data, tidak disimpan).
- [ ] **T6.3 Admin:** konstruktor, `getMenuDashboard()` (ID menu ADMIN, `ARCHITECTURE.md` 9.3), `verifikasiMentor(m)`, `cabutVerifikasi(m)`, `ubahStatusUser(user, aktif)` (menolak menonaktifkan diri sendiri, R22).
- [ ] **T6.4 LaporanPlatform dan AdminService.lihatLaporan():** total siswa, total mentor, mentor menunggu verifikasi, total booking, booking selesai, total pendapatan (dari `PembayaranRepository.jumlahPendapatan()`).
- [ ] **T6.5 Endpoint admin:** `GET /admin/mentors`, `PATCH /admin/mentors/{id}/verifikasi|cabut-verifikasi`, `GET /admin/users`, `PATCH /admin/users/{id}/status`, `POST/PUT/DELETE /admin/mapel` (menolak hapus mapel yang sudah dipakai booking), `GET /admin/laporan`; semuanya hanya ADMIN (R22).
- [ ] **T6.6 Frontend (ikuti `DESIGN.md`):** form rating untuk siswa, komponen daftar ulasan di detail mentor, halaman verifikasi mentor, kelola user, kelola mapel, dashboard laporan.
- [ ] **T6.7 Test:** rating di luar 1–5 ditolak; rating sesi belum selesai, ganda, atau oleh siswa lain ditolak; rata-rata benar; non-admin ditolak di endpoint admin; verifikasi dan pencabutan mengubah visibilitas di pencarian; angka laporan sesuai data uji.

**Dependensi:** `Booking.tambahRating` (Naufal), `Mentor.setTerverifikasi` dan `MapelRepository` (Apta), `PembayaranRepository` (Jonatannael), `AdminSeeder` (Raihan).

## 6. Urutan kerja per minggu

| Minggu | Fokus | Yang harus sudah merge di akhir minggu |
|---|---|---|
| 1 | Fondasi F0-A sampai F0-D; kerangka semua class; PRD disetujui | Project jalan di semua laptop; kerangka class ada di `main` |
| 2 | F1 (T1.1–T1.5, T1.7 login), F2 (T2.2–T2.4, T2.6–T2.8) | Daftar, login, profil mentor |
| 3 | F4 Jadwal (T3.2–T3.5, T3.8), F3 Pencarian (T2.5) | Mentor membuka jadwal; siswa mencari mentor |
| 4 | F5 Booking, F6 Pembayaran | Booking, konfirmasi, bayar berjalan di API |
| 5 | F7 Absensi, F8 Rating, F9 Admin, F10 Kelas; integrasi UI | Alur penuh di UI |
| 6 | Perbaikan bug, uji alur ujung ke ujung, laporan, presentasi | Semua kriteria selesai di `PRD.md` bagian 5 |

Jika sebuah dependensi telat, jangan menunggu: pakai kerangka class dari F0-D, tulis test terhadap kontrak, dan sambungkan begitu pemiliknya merge.

## 7. Definisi selesai (per anggota)

- [ ] Semua checklist tugas milikmu tercentang dan sudah merge ke `main` lewat pull request.
- [ ] Aturan R milikmu masing-masing punya test yang lulus (`mvn test` hijau).
- [ ] Endpoint milikmu muncul dan bisa dicoba di Swagger UI.
- [ ] Halaman React milikmu berfungsi untuk skenario normal dan menampilkan pesan kesalahan dari API.
- [ ] Kamu bisa menjelaskan di depan dosen: class milikmu, konsep OOP yang dipakai di dalamnya, dan di mana aturan bisnisnya berada.
