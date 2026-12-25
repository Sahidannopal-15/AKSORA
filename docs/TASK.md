# TASK — Pembagian Kerja Aksora

Turunan dari dokumen lain: nomor aturan (R1–R23) dan fitur (F1–F10) mengacu ke `PRD.md`; signature method, enum, model data, dan API mengacu ke `ARCHITECTURE.md`; tampilan frontend mengacu ke `DESIGN.md`. Jika ada perbedaan, dokumen sumbernya yang benar; ubah dokumen lebih dulu, baru kode.

## 1. Ringkasan pembagian

| Anggota | Fitur | Class milik | Fondasi minggu 1 |
|---|---|---|---|
| 1. Raihan Ziyadh Abbywiki | F1 Registrasi/login | `User`, `Siswa` | — |
| 2. Kedung Apta Fortino T | F2 Profil mentor dan mapel | `Mentor`, `MentorRepository`, `Mapel`, `Jenjang` | — |
| 3. Izanaqi Ajwad Albar | F4 Jadwal mentor | `Jadwal`, `StatusJadwal` | — |
| 4. Muhammad Naufal Sahidan | F3 Pencarian, F5 Booking dan konfirmasi, F7 Absensi dan penyelesaian sesi | `Booking`, `StatusBooking`, `Absensi`, `StatusAbsensi`, `MentorPencarianService`, `MentorPencarianRepository`, DTO pencarian, modul `security` | Setup repo, project kosong, Docker Compose, CI; F0-A backend, F0-B frontend, F0-C keamanan |
| 5. Jonatannael Panjaitan | F6 Pembayaran, F10 Kelas | `Pembayaran`, `MetodePembayaran`, `TransferBank`, `EWallet`, `Qris`, `MetodePembayaranFactory`, `StatusPembayaran`, `KodeMetode`, `Kelas` | — |
| 6. Arsyafandi Ilyasa | F8 Rating, F9 Administrasi | `Rating`, `Admin`, `LaporanPlatform` | — |

Penugasan fondasi (kolom kanan) mengikuti keputusan kelompok: Naufal memegang F0-0, F0-A, F0-B, dan F0-C; boleh ditukar asal PIC-nya jelas.

## 2. Aturan kerja bersama

1. **Satu folder paket = satu pemilik.** Jangan mengubah paket orang lain; minta lewat issue atau pull request ke pemiliknya.
2. **Signature method di bagian 4 tidak diubah sepihak.** Kalau perlu berubah, ubah diagram di `ARCHITECTURE.md` dan kabari yang memakainya.
3. **Branch:** `feat/<fitur>-<nama>` dari `main`; pull request wajib direview satu orang; `main` tidak di-push langsung.
4. **Migrasi Flyway** bernama `V<yyyyMMddHHmm>__<deskripsi>.sql` (stempel waktu, bukan nomor urut) agar tidak bentrok antaranggota. Stempel waktu harus lebih baru daripada migrasi tabel yang direferensikan foreign key-nya (`users`, lalu `mapel`/`mentor_mapel`, `jadwal`, `booking`, lalu `pembayaran`/`absensi`/`rating`/`kelas`); ganti nama berkas bila perlu sebelum merge. CI menjalankan semua migrasi pada database kosong. Jangan mengedit migrasi yang sudah di-merge; buat migrasi baru.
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
- [ ] Entity acuan lengkap `Mapel` (konstruktor protected untuk JPA, konstruktor publik dengan validasi, getter/setter, repository, migrasi, satu unit test) sebagai contoh gaya kode. Setelah F0-A di-merge, kepemilikan paket `mapel` berpindah ke Apta.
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
- [ ] Setelah `User` milik Raihan merge: `JwtAuthFilter` memuat user pada setiap permintaan dan menolak (401) bila nonaktif (R2).

### F0-D. Kerangka class — semua
Setiap anggota membuat **kerangka** class miliknya (atribut, konstruktor, getter, signature method dengan isi `throw new UnsupportedOperationException("TODO <nama>")`) dan merge ke `main` agar kode anggota lain bisa dikompilasi sejak awal. Isi sebenarnya menyusul di minggu fiturnya.

## 4. Kontrak antar anggota

Method dan class berikut dipakai orang lain. Signature-nya tetap.

| Pemilik | Kontrak | Dipakai oleh |
|---|---|---|
| Raihan | `User` (abstract) dengan `getRole()` dan `getMenuDashboard()` (abstract; ID menu: `ARCHITECTURE.md` 9.3), `isAktif()`, `ubahStatusAktif(Admin, boolean)`; `Siswa.getJenjang()`, `Siswa.buatBooking(Jadwal, Mapel, List<Booking>)`, `batalkanBooking(Booking)`, `bayarBooking(Booking, MetodePembayaran)`, `beriRating(Booking, int, String)` | semua, Jonatannael (Kelas), Naufal, Ilyas |
| Naufal | `new Absensi(Booking, StatusAbsensi, String)`, `Absensi.getStatus()`, `Absensi.isHadir()`; enum `StatusAbsensi` | Naufal, Apta |
| Apta | `Mentor.mengajar(Mapel)`, `Mentor.getTarifPerJam()`, `isProfilLengkap()`, `isTerverifikasi()`, `verifikasi(Admin)`, `cabutVerifikasi(Admin)`; `Jenjang.cocokDengan(Jenjang)` | Naufal, Ilyas, Jonatannael |
| Apta | `MapelRepository`, `Mapel` | Ilyas (CRUD admin), Naufal |
| Izanaqi | `new Jadwal(Mentor, LocalDate, LocalTime, LocalTime)`, `isTersedia()`, `isBentrok(Jadwal)`, `tandaiDipesan()`, `bebaskan()`, `hitungDurasiMenit()`, `getMentor()` | Apta, Naufal |
| Naufal | `new Booking(Siswa, Jadwal, Mapel)`, `hitungBiaya()`, `isLunas()`, `dimilikiOleh(User)`, `getStatus()`, `getJadwal()`, `getAbsensi()`, `konfirmasi()`, `tolak()`, `batalkan()`, `bayar(MetodePembayaran)`, `tambahAbsensi(...)`, `tambahRating(...)` | Raihan, Apta, Jonatannael, Ilyas |
| Naufal | `BookingRepository.existsByJadwalId(Long)` | Izanaqi (R9) |
| Naufal | `JwtService.buatToken(User)` (membuat token akses JWT saat login) | Raihan |
| Naufal | `MentorPencarianService.cari(mapelId, jenjang)`; `MentorPencarianRepository` | Siswa (frontend F3), Naufal |
| Jonatannael | `new Pembayaran(Booking)`, `proses(MetodePembayaran)`, `getStatus()`, `getJumlah()`; `MetodePembayaranFactory.buat(KodeMetode, DetailMetode)`; `record DetailMetode(namaPenyedia, nomor)` | Naufal |
| Jonatannael | `PembayaranRepository.jumlahPendapatan()` (jumlah semua LUNAS) | Ilyas |
| Ilyas | `new Rating(Booking, int, String)`; `RatingRepository.rataRataByMentorId(Long)` | Naufal (F3 pencarian) |

Pembagian tanggung jawab di `Booking` (Naufal): method `bayar`, `tambahAbsensi`, `tambahRating` hanya menjaga **syarat status** (R15, R19, R20), lalu membuat objek anaknya lewat konstruktor milik anggota lain (`Pembayaran` Jonatannael, `Rating` Ilyas) atau milik Naufal (`Absensi`). Pemeriksaan "siapa pelakunya" selalu dilakukan di method pintu masuk pada class aktor: `Siswa.buatBooking`, `batalkanBooking`, `bayarBooking`, `beriRating` (Raihan) dan `Mentor.konfirmasiBooking`, `tolakBooking`, `catatAbsensi` (Apta). Service hanya memuat entity lalu memanggil method itu.

## 5. Tugas per anggota

### Anggota 1 — Raihan Ziyadh Abbywiki

**Fitur:** F1 Registrasi, login, ubah akun
**Aturan yang dimiliki:** R1, R2

**Output yang diharapkan:** Siswa dan Mentor bisa daftar dan login dengan role yang benar; user nonaktif ditolak.

- [ ] **T1.1 User (abstract):** atribut private `id, nama, email, passwordHash, aktif`; konstruktor protected; getter (termasuk `isAktif`); `cocokPassword(raw, encoder)`, `ubahProfil(nama)`, `ubahPassword(lama, baru, encoder)` (menolak password lama yang salah, R1); `getRole()` dan `getMenuDashboard()` abstract (tanpa atribut `role`; nilainya diturunkan dari subclass dan menjadi `@DiscriminatorValue`); `ubahStatusAktif(Admin pelaku, boolean aktif)` yang menolak admin menonaktifkan dirinya sendiri (R22): bandingkan dengan `this == pelaku` atau id yang sama bila keduanya tidak null, dan tolak `pelaku` null, supaya bisa diuji tanpa database. Pemetaan JPA `SINGLE_TABLE` dengan `@DiscriminatorColumn(name="role")`.
- [ ] **T1.2 Siswa:** atribut `jenjang`, `sekolah`; override `getMenuDashboard()` (ID menu SISWA, `ARCHITECTURE.md` 9.3); `buatBooking(jadwal, mapel, bookingAktif)` menolak bila `jadwal.isBentrok` dengan jadwal salah satu booking aktif siswa (R10; method memfilter sendiri status MENUNGGU/DIKONFIRMASI dari daftar yang diterima), lalu mengembalikan `new Booking(this, jadwal, mapel)`; `batalkanBooking(booking)`, `bayarBooking(booking, metode)`, dan `beriRating(booking, skor, ulasan)` masing-masing memeriksa `booking.dimilikiOleh(this)` lalu memanggil `booking.batalkan()`, `booking.bayar(metode)`, atau `booking.tambahRating(...)`.
- [ ] **T1.3 Migrasi** tabel `users` termasuk check constraint kolom wajib per role dan `UNIQUE INDEX` pada `lower(email)`. `tarif_per_jam` untuk MENTOR boleh `NULL` (wajib > 0 bila terisi), sedangkan `jenjang` wajib `NOT NULL` untuk SISWA.
- [ ] **T1.4 AuthService dan controller:** `POST /auth/register` (R1, R2: hanya SISWA/MENTOR, email unik tanpa membedakan huruf besar/kecil dan dinormalisasi ke huruf kecil; SISWA wajib mengisi jenjang), `POST /auth/login` (menolak user nonaktif), `GET /me` (mengembalikan data user + `menu`), `PUT /me`, `PUT /me/password`.
- [ ] **T1.5 Admin awal:** `AdminSeeder` membuat akun admin dari `ADMIN_EMAIL`/`ADMIN_PASSWORD` bila belum ada. (Class `Admin` dibuat Ilyas; koordinasikan konstruktornya.)
- [ ] **T1.7 Frontend (ikuti `DESIGN.md`):** halaman login, registrasi (pilih peran), ubah profil dan password.
- [ ] **T1.8 Test F1:** `cocokPassword` benar/salah; `ubahPassword` menolak password lama salah; registrasi menolak email ganda dan peran ADMIN; login user nonaktif ditolak; `ubahStatusAktif` menolak admin menonaktifkan diri sendiri; `buatBooking` menolak jadwal yang bertumpang tindih dengan booking aktif; `batalkanBooking`/`bayarBooking`/`beriRating` menolak booking milik siswa lain.

**Dependensi:** `Admin` (Ilyas) untuk T1.5.

**Catatan pemindahan:** T1.6 (Absensi) dan bagian absensi T1.8 pindah ke Naufal; nomor T lama dipertahankan agar rujukan ke T1.6/T1.8 tidak rusak. `Mentor.catatAbsensi` tetap milik Apta; yang berubah hanya pemanggilnya, dari Raihan ke Naufal.

---

### Anggota 2 — Kedung Apta Fortino T

**Fitur:** F2 Profil mentor dan mapel
**Aturan yang dimiliki:** R3, R4 (R8 dijalankan lewat `Jadwal.isBentrok` milik Izanaqi)

**Output yang diharapkan:** Mentor mengisi bio dan tarif, menambah mapel.

- [ ] **T2.2 Mapel dan Jenjang:** entity acuan (dari F0-A) dengan `equals`/`hashCode` berdasarkan nama dan jenjang (agar `Set<Mapel>` mendeteksi duplikat, R4), `MapelRepository`, `GET /mapel` (publik); enum `Jenjang` dengan `cocokDengan(Jenjang lain)` (sama, atau salah satunya UMUM). CRUD admin dikerjakan Ilyas memakai repository ini.
- [ ] **T2.3 Mentor:** atribut private `bio, tarifPerJam (BigDecimal, boleh kosong sampai profil diisi), terverifikasi, daftarMapel (many-to-many), daftarJadwal (one-to-many, cascade + orphanRemoval)`; konstruktor; getter/setter; `getMenuDashboard()` (ID menu MENTOR, `ARCHITECTURE.md` 9.3).
- [ ] **T2.4 Perilaku Mentor:** `ubahProfil(bio, tarif)` menolak tarif ≤ 0 (R3); `isProfilLengkap()` (tarif terisi dan minimal satu mapel); `verifikasi(Admin)` menolak bila profil belum lengkap, sedangkan `cabutVerifikasi(Admin)` tidak memeriksanya; `tambahMapel` menolak duplikat (R4); `hapusMapel` (menolak menghapus mapel terakhir bila mentor sudah terverifikasi; tidak memengaruhi booking yang sudah ada karena booking merujuk `Mapel`); `mengajar(mapel)`; `tambahJadwal(tanggal, mulai, selesai)` menolak bila profil belum lengkap (R3), membuat `new Jadwal(this, ...)` dan menolak bila `isBentrok` dengan jadwal yang ada (aturan R8 milik Izanaqi, Apta hanya memanggilnya); `konfirmasiBooking`, `tolakBooking`, `catatAbsensi` memeriksa bahwa booking milik jadwalnya sebelum mendelegasikan ke `Booking`. `catatAbsensi` adalah pintu masuk R19; pemanggilnya dan entity `Absensi` milik Naufal.
- [ ] **T2.6 Endpoint profil dan mapel:** `GET /mentor/profil` (bio, tarif, mapel, status verifikasi), `PUT /mentor/profil`, `POST/DELETE /mentor/mapel/{mapelId}`.
- [ ] **T2.7 Migrasi:** kolom khusus mentor, tabel `mentor_mapel`.
- [ ] **T2.8 Frontend (ikuti `DESIGN.md`):** halaman profil mentor (edit bio/tarif, tambah/hapus mapel).
- [ ] **T2.9 Test F2:** tarif 0/negatif ditolak; mapel ganda ditolak (dua objek `Mapel` dengan nama dan jenjang sama dianggap sama); `tambahJadwal` ditolak bila tarif belum diisi atau belum ada mapel, dan bila `isBentrok` bernilai benar; verifikasi ditolak bila tarif belum diisi atau belum ada mapel; cabut verifikasi tetap bisa; mentor terverifikasi tidak bisa menghapus mapel terakhirnya.

**Dependensi:** `Jadwal` (Izanaqi) untuk T2.4; `Booking` (Naufal) untuk delegasi.

**Catatan pemindahan:** T2.5 (`MentorPencarianService` dan pencarian) serta bagian pencarian T2.6, T2.8, dan T2.9 pindah ke Naufal; nomor T lama dipertahankan. `Mentor`, `MentorRepository`, dan profil tetap milik Apta.

---

### Anggota 3 — Izanaqi Ajwad Albar

**Fitur:** F4 Jadwal mentor
**Aturan yang dimiliki:** R7, R8, R9

**Output yang diharapkan:** Mentor menambah dan menghapus slot tanpa bentrok; siswa melihat slot tersedia.

- [ ] **T3.2 Jadwal:** atribut private `id, mentor, tanggal, jamMulai, jamSelesai, status (StatusJadwal)`; konstruktor publik memvalidasi R7 (selesai setelah mulai, durasi ≥ 30 menit, belum lewat, zona Asia/Jakarta); getter/setter.
- [ ] **T3.3 Perilaku Jadwal:** `hitungDurasiMenit()`; `isTersedia()` (diturunkan dari status dan belum lewat, bukan atribut terpisah); `isBentrok(Jadwal lain)` (tanggal sama dan rentang waktu beririsan; tidak membandingkan mentor, sehingga dipakai untuk R8 dan untuk bentrok antarbooking siswa di R10); `tandaiDipesan()` melempar exception bila tidak TERSEDIA; `bebaskan()`; `getMentor()`.
- [ ] **T3.4 JadwalService dan endpoint:** `GET /mentors/{id}/jadwal` (hanya yang tersedia), `GET /mentor/jadwal` (semua milik sendiri), `POST /mentor/jadwal` (memanggil `mentor.tambahJadwal(...)`, bukan `new Jadwal(...)` langsung, agar R3 dan R8 selalu diperiksa), `DELETE /mentor/jadwal/{id}` (ditolak bila pernah punya booking, R9, memakai `BookingRepository.existsByJadwalId`).
- [ ] **T3.5 Migrasi:** tabel `jadwal` dengan check `jam_selesai > jam_mulai`.
- [ ] **T3.8 Frontend (ikuti `DESIGN.md`):** halaman kelola jadwal mentor (form tambah, daftar, hapus); komponen `PapanJadwal` yang dipakai di detail mentor, dengan tombol Pesan yang dihubungkan Naufal.
- [ ] **T3.9 Test F4:** konstruktor menolak jam terbalik/terlalu pendek/sudah lewat; `isBentrok` untuk berimpit, bersentuhan ujung, tanggal berbeda, dan mentor berbeda pada jam yang sama; `hitungDurasiMenit`; `tandaiDipesan` dua kali ditolak.

**Dependensi:** `Mentor` (Apta) untuk konstruktor Jadwal; `BookingRepository` (Naufal) untuk R9.

**Catatan pemindahan:** T3.6 (Kelas), T3.7 (Kelas service dan endpoint), serta bagian kelas T3.8 dan T3.9 pindah ke Jonatannael; nomor T lama dipertahankan. `Jadwal`, `StatusJadwal`, dan endpoint jadwal tetap milik Izanaqi.

---

### Anggota 4 — Muhammad Naufal Sahidan

**Fitur:** F3 Pencarian mentor · F5 Booking dan konfirmasi sesi · F7 Absensi dan penyelesaian sesi
**Aturan yang dimiliki:** R5, R6, R10, R11, R12, R13, R14, R19, serta penjagaan status R15 dan R20

**Output yang diharapkan:** Siswa mencari mentor terverifikasi dan memesan slot; mentor mengonfirmasi atau menolak, siswa membatalkan; status berubah sesuai alur; biaya dihitung otomatis dari snapshot tarif; mentor mencatat absensi dan booking menjadi SELESAI; siswa dan mentor melihat riwayat.

**Catatan pemindahan:** T1.6 (Absensi) dan bagian absensi T1.8 dari Raihan; T2.5 (`MentorPencarianService` dan pencarian) serta bagian pencarian T2.6, T2.8, dan T2.9 dari Apta pindah ke Naufal. Nomor T lama dipertahankan. Naufal tidak mengubah file yang milik Apta; `Mentor` dan `MentorRepository` tetap milik Apta.

- [ ] **T1.6 Absensi:** entity `Absensi` (`status`, `catatan`, `dicatatPada`, relasi satu-satu ke `Booking`, unik per booking), konstruktor `Absensi(Booking, StatusAbsensi, String)`; migrasi; `POST /bookings/{id}/absensi` (Naufal) memanggil `mentor.catatAbsensi(...)` milik Apta.
- [ ] **T1.8 Test absensi (R19):** absensi ditolak jika belum lunas/bukan milik mentor/ganda; absensi berhasil dan booking menjadi SELESAI. (Bagian T1.8 yang dipindah dari Raihan; nomor T lama dipertahankan.)
- [ ] **T1.7 Frontend absensi (ikuti `DESIGN.md`):** komponen `AbsensiForm` (pilihan HADIR, TIDAK_HADIR, atau IZIN, plus catatan) yang dipasang di halaman permintaan booking mentor (T4.8), dan tampilan hasil absensi pada riwayat booking. (Bagian T1.7 yang dipindah dari Raihan; nomor T lama dipertahankan.)
- [ ] **T2.5 MentorPencarianService dan pencarian:** `cari(mapelId, jenjang)` hanya mengembalikan mentor terverifikasi (R5) yang mengajar mapel dengan jenjang tersebut (R6), disertai rating rata-rata dari `RatingRepository.rataRataByMentorId` (Ilyas). Di paket `com.aksora.mentor.pencarian`: `MentorPencarianService`, `MentorPencarianRepository`, dan DTO pencarian. `MentorRepository` dan halaman profil tetap milik Apta.
- [ ] **T2.6 Endpoint pencarian:** `GET /mentors?mapelId=&jenjang=` dan `GET /mentors/{id}` di controller `com.aksora.mentor.pencarian`, dengan DTO request/response. (Bagian T2.6 yang dipindah dari Apta; nomor T lama dipertahankan.)
- [ ] **T2.8 Frontend pencarian (ikuti `DESIGN.md`):** folder `features/pencarian/` milik Naufal — halaman cari mentor (filter mapel + jenjang), daftar hasil berbentuk baris berpagar garis (`DESIGN.md` 4.5), dan halaman detail mentor yang menyusun komponen jadwal (Izanaqi) dan daftar rating (Ilyas). (Bagian T2.8 yang dipindah dari Apta; nomor T lama dipertahankan.)
- [ ] **T2.9 Test pencarian (R5/R6):** mentor belum terverifikasi tidak muncul; filter mapel/jenjang benar; verifikasi dan pencabutan mentor mengubah hasil pencarian. (Bagian T2.9 yang dipindah dari Apta; nomor T lama dipertahankan.)
- [ ] **T4.1 Booking dan StatusBooking:** atribut private `id, siswa, jadwal, mapel, status, tarifSaatBooking, dibuatPada`, relasi anak satu-satu `pembayaran, absensi, rating` (cascade, bagian dari komposisi).
- [ ] **T4.2 Konstruktor `Booking(siswa, jadwal, mapel)`:** memeriksa `jadwal.isTersedia()`, `jadwal.getMentor().mengajar(mapel)`, mentor terverifikasi dan aktif, serta `mapel.getJenjang().cocokDengan(siswa.getJenjang())` (R10), menyalin tarif mentor ke `tarifSaatBooking`, status MENUNGGU, memanggil `jadwal.tandaiDipesan()`.
- [ ] **T4.3 `hitungBiaya()` (R14):** tarif snapshot × durasi menit ÷ 60, `BigDecimal` dibulatkan HALF_UP ke rupiah penuh.
- [ ] **T4.4 Transisi status:** `konfirmasi()` dan `tolak()` hanya dari MENUNGGU (R11; `konfirmasi()` ditolak bila jadwal sudah lewat; tolak membebaskan jadwal); `batalkan()` dari MENUNGGU atau DIKONFIRMASI dan belum lunas (R12; membebaskan jadwal); `isLunas()`; `dimilikiOleh(User)`.
- [ ] **T4.5 Penjaga anak:** `bayar(metode)` hanya dari DIKONFIRMASI dan jadwal belum lewat, menolak bila sudah LUNAS, memakai `Pembayaran` yang ada atau membuat `new Pembayaran(this)` lalu `proses(metode)` (R15, R16); `tambahAbsensi(status, catatan)` hanya jika DIKONFIRMASI + lunas + belum ada absensi, lalu status menjadi SELESAI (R19); `tambahRating(skor, ulasan)` hanya jika SELESAI + `absensi.isHadir()` + belum ada rating (R20).
- [ ] **T4.6 Migrasi:** tabel `booking` (termasuk kolom `version` untuk `@Version`) dengan unique index parsial `jadwal_id` untuk status MENUNGGU/DIKONFIRMASI/SELESAI (R13).
- [ ] **T4.7 BookingService (transaksional) dan endpoint:** service memuat booking aktif siswa lalu memanggil `siswa.buatBooking(...)`; pembatalan lewat `siswa.batalkanBooking(...)` dan konfirmasi/tolak lewat method `Mentor`. `POST /bookings`, `GET /bookings` (siswa: miliknya; mentor: pada jadwalnya), `GET /bookings/{id}` (hanya pihak terkait), `PATCH /bookings/{id}/konfirmasi|tolak|batal`; menerjemahkan pelanggaran unique index menjadi respons 409.
- [ ] **T4.8 Frontend (ikuti `DESIGN.md`):** tombol Pesan di komponen jadwal (memilih mapel yang diajarkan mentor); halaman riwayat booking siswa (status, aksi batal, tautan bayar ke halaman Jonatannael, tautan rating ke form Ilyas); halaman permintaan booking mentor (konfirmasi/tolak, memasang `AbsensiForm` milik Naufal).
- [ ] **T4.9 Test:** booking jadwal tidak tersedia ditolak; mapel yang tidak diajarkan ditolak; jadwal dipesan dan bebas kembali setelah tolak/batal; biaya tepat (misalnya 90 menit × tarif 100.000 = 150.000) dan tidak berubah saat tarif mentor diubah; transisi ilegal ditolak; batal setelah lunas ditolak; penjaga absensi dan rating; mentor belum terverifikasi atau nonaktif ditolak; jenjang tidak cocok ditolak; konfirmasi dan bayar ditolak bila jadwal sudah lewat; test integrasi (`@DataJpaTest` + Testcontainers) bahwa unique index parsial menolak dua booking aktif untuk satu jadwal (R13).

**Dependensi:** `Jadwal` (Izanaqi) untuk T4.2; `Mentor.mengajar` (Apta) untuk T4.2 dan T2.5; `Pembayaran`/`Rating` konstruktor (Jonatannael, Ilyas) untuk T4.5; `RatingRepository` (Ilyas) untuk T2.5. `Absensi` dan `MentorPencarianRepository` milik Naufal. Selama belum merge, pakai kerangka class dari F0-D.

---

### Anggota 5 — Jonatannael Panjaitan

**Fitur:** F6 Pembayaran sesi · F10 Kelas
**Aturan yang dimiliki:** R15, R16, R17, R18, R23

**Output yang diharapkan:** Siswa membayar booking terkonfirmasi lewat metode pilihannya; jumlah selalu dari `hitungBiaya()`; pembayaran ganda dan oleh pihak lain ditolak; riwayat pembayaran siswa tersedia; mentor mengelola kelas dan anggotanya; siswa melihat kelas yang diikuti.

**Catatan pemindahan:** T3.6 (Kelas), T3.7 (Kelas service dan endpoint), serta bagian kelas T3.8 dan T3.9 dari Izanaqi pindah ke Jonatannael; nomor T lama dipertahankan. `Kelas` dan endpoint kelas milik Jonatannael.

- [ ] **T3.6 Kelas:** entity `Kelas` (`nama, jenjang, mentor`, many-to-many ke `Siswa`); `tambahSiswa(siswa)` menolak jenjang yang tidak cocok (`Jenjang.cocokDengan`) dan duplikat (R23); `keluarkanSiswa`; `getDaftarSiswa()`; migrasi `kelas`, `kelas_siswa`.
- [ ] **T3.7 Kelas service dan endpoint:** `GET/POST /mentor/kelas`, `POST /mentor/kelas/{id}/siswa` (berdasarkan email siswa), `DELETE /mentor/kelas/{id}/siswa/{siswaId}`, `GET /siswa/kelas`; hanya mentor pemilik kelas yang boleh mengubah.
- [ ] **T3.8 Frontend kelas (ikuti `DESIGN.md`):** halaman kelola kelas (mentor) dan kelas saya (siswa). (Bagian T3.8 yang dipindah dari Izanaqi; nomor T lama dipertahankan.)
- [ ] **T3.9 Test kelas (R23):** Kelas menolak siswa berjenjang lain dan duplikat. (Bagian T3.9 yang dipindah dari Izanaqi; nomor T lama dipertahankan.)
- [ ] **T5.1 Enum:** `KodeMetode` (TRANSFER_BANK, E_WALLET, QRIS), `StatusPembayaran` (BELUM_BAYAR, LUNAS, GAGAL).
- [ ] **T5.2 Interface `MetodePembayaran`:** `getKode() : KodeMetode`, `getNamaMetode()`, `proses(BigDecimal jumlah) : boolean`.
- [ ] **T5.3 Tiga implementasi:** `TransferBank` (nama bank wajib: konstruktor menolak yang kosong dengan `AturanBisnisException` 422, sebelum diproses; nomor rekening 8–16 digit angka), `EWallet` (penyedia wajib dengan aturan yang sama; nomor HP diawali 08, 10–13 digit), `Qris` (selalu berhasil; `kodeQr` dibuat otomatis sebagai nilai simulasi) sesuai R18. Bila validasi nomor gagal, `proses` mengembalikan `false` (status GAGAL), bukan melempar exception. Ketiganya mengimplementasikan `getKode()`.
- [ ] **T5.4 `MetodePembayaranFactory.buat(KodeMetode, DetailMetode)`:** satu-satunya tempat pemilihan implementasi dari isi request; `DetailMetode` (record `namaPenyedia`, `nomor`) dipetakan ke `TransferBank(namaBank, noRekening)`, `EWallet(penyedia, noHp)`, dan `Qris`.
- [ ] **T5.5 Pembayaran:** atribut private `id, booking, jumlah, status, metode (KodeMetode), tanggalBayar`; konstruktor `Pembayaran(Booking)` mengisi `jumlah = booking.hitungBiaya()` (R17) dengan status BELUM_BAYAR; `proses(MetodePembayaran m)` memanggil `m.proses(jumlah)`, menyimpan `metode = m.getKode()`, mengatur LUNAS + `tanggalBayar` atau GAGAL, menolak jika sudah LUNAS (R16); getter/setter.
- [ ] **T5.6 Migrasi:** tabel `pembayaran` dengan `booking_id` unik; tidak menyimpan nomor rekening/HP.
- [ ] **T5.7 PembayaranService dan endpoint:** `POST /bookings/{id}/pembayaran` (memanggil `siswa.bayarBooking(...)` yang memeriksa pemilik, R15), `GET /bookings/{id}/pembayaran`, `GET /pembayaran` (riwayat siswa); `PembayaranRepository.jumlahPendapatan()` untuk Ilyas. Hasil GAGAL dikembalikan sebagai respons `200 OK` berstatus GAGAL (bukan exception; frontend cukup membaca field `status`) agar transaksi tidak di-rollback dan baris GAGAL tersimpan.
- [ ] **T5.8 Frontend (ikuti `DESIGN.md`):** halaman pembayaran (rincian biaya, pilihan metode, isian data sesuai metode, tombol bayar), riwayat pembayaran siswa, penanda status lunas yang dipakai Naufal di riwayat booking.
- [ ] **T5.9 Test:** tiga implementasi diuji lewat tipe `MetodePembayaran` (demonstrasi polimorfisme); pembayaran sukses menjadi LUNAS dengan jumlah = `hitungBiaya()`; nomor rekening/HP tidak valid menjadi GAGAL lalu bisa dicoba lagi; bayar ulang setelah LUNAS ditolak; booking belum dikonfirmasi atau ditolak tidak bisa dibayar; siswa lain tidak bisa membayar; test integrasi bahwa `pembayaran.booking_id` unik.

**Dependensi F6:** `Booking.hitungBiaya()` dan penjaga `bayar` (Naufal).
**Dependensi F10 (Kelas):** `Mentor` (Apta) sebagai pemilik kelas; `Siswa` (Raihan) sebagai anggota.

---

### Anggota 6 — Arsyafandi Ilyasa

**Fitur:** F8 Rating dan ulasan · F9 Administrasi
**Aturan yang dimiliki:** R20 (sisi Rating), R21, R22

**Output yang diharapkan:** Rating sah (1–5) tersimpan sekali per sesi selesai; admin dapat memverifikasi mentor, menonaktifkan user, mengelola mapel, dan melihat laporan platform.

- [ ] **T6.1 Rating:** atribut private `id, booking, skor, ulasan, dibuatPada`; konstruktor `Rating(Booking, int, String)` menolak skor di luar 1–5; `isSkorValid(int skor)` statis yang dipakai konstruktor; getter; relasi satu-satu ke `Booking` (unik); migrasi.
- [ ] **T6.2 RatingService dan endpoint:** `POST /bookings/{id}/rating` (memakai `siswa.beriRating`), `GET /mentors/{id}/rating` (daftar ulasan); `RatingRepository.rataRataByMentorId(Long)` untuk Naufal (F3 pencarian); R21 dihitung dari data, tidak disimpan.
- [ ] **T6.3 Admin:** konstruktor, `getMenuDashboard()` (ID menu ADMIN, `ARCHITECTURE.md` 9.3), `verifikasiMentor(m)` memanggil `m.verifikasi(this)`, `cabutVerifikasi(m)` memanggil `m.cabutVerifikasi(this)`, `ubahStatusUser(user, aktif)` memanggil `user.ubahStatusAktif(this, aktif)` (menolak menonaktifkan diri sendiri, R22).
- [ ] **T6.4 LaporanPlatform dan AdminService.lihatLaporan():** total siswa, total mentor, mentor menunggu verifikasi, total booking, booking selesai, total pendapatan (dari `PembayaranRepository.jumlahPendapatan()`).
- [ ] **T6.5 Endpoint admin:** `GET /admin/mentors`, `PATCH /admin/mentors/{id}/verifikasi|cabut-verifikasi`, `GET /admin/users`, `PATCH /admin/users/{id}/status`, `POST/PUT/DELETE /admin/mapel` (menolak hapus atau ubah jenjang mapel yang sudah dipakai booking atau diajarkan mentor), `GET /admin/laporan`; semuanya hanya ADMIN (R22).
- [ ] **T6.6 Frontend (ikuti `DESIGN.md`):** form rating untuk siswa, komponen daftar ulasan di detail mentor, halaman verifikasi mentor, kelola user, kelola mapel, dashboard laporan.
- [ ] **T6.7 Test:** rating di luar 1–5 ditolak; rating sesi belum selesai, ganda, atau oleh siswa lain ditolak; rata-rata benar; non-admin ditolak di endpoint admin; mapel yang diajarkan mentor tidak bisa dihapus; angka laporan sesuai data uji.

**Dependensi:** `Booking.tambahRating` (Naufal), `Mentor.verifikasi`/`cabutVerifikasi` dan `MapelRepository` (Apta), `User.ubahStatusAktif` (Raihan), `PembayaranRepository` (Jonatannael), `AdminSeeder` (Raihan).

## 6. Urutan kerja per minggu

| Minggu | Fokus | Yang harus sudah merge di akhir minggu |
|---|---|---|
| 1 | Fondasi F0-A sampai F0-D; kerangka semua class; PRD disetujui | Project jalan di semua laptop; kerangka class ada di `main` |
| 2 | F1 (T1.1–T1.5, T1.7 login), F2 profil (T2.2–T2.4, T2.6 profil, T2.8 halaman profil) | Daftar, login, profil mentor |
| 3 | F4 Jadwal (T3.2–T3.5, T3.8 jadwal), F3 Pencarian (T2.5, T2.6 pencarian, T2.8 pencarian, T2.9 pencarian) | Mentor membuka jadwal; siswa mencari mentor |
| 4 | F5 Booking, F6 Pembayaran | Booking, konfirmasi, bayar berjalan di API |
| 5 | F7 Absensi (T1.6, T1.8 absensi), F8 Rating, F9 Admin, F10 Kelas (T3.6, T3.7, T3.8 kelas, T3.9 kelas); integrasi UI | Alur penuh di UI |
| 6 | Perbaikan bug, uji alur ujung ke ujung, laporan, presentasi | Semua kriteria selesai di `PRD.md` bagian 5 |

Urutan ini tidak membuat fitur menunggu pemilik lain di minggu sesudahnya. F2 (Apta) dan F3 (Naufal) memakai `Mentor`/`Mapel` yang sudah ada; F3 (Naufal) memakai `RatingRepository` (Ilyas) yang ada di kerangka F0-D, datanya baru terisi saat F8 (minggu 5), bukan siklus; F5 (Naufal) memakai `Jadwal` (Izanaqi, minggu 3) dan `Mentor` (Apta, minggu 2); F10 (Jonatannael) memakai `Mentor` (Apta) dan `Siswa` (Raihan, minggu 2); F8/F9 (Ilyas) memakai `Booking` (Naufal) dan `PembayaranRepository` (Jonatannael, minggu 4). Satu-satunya siklus klas, `Mentor` (Apta) ↔ `Booking` (Naufal), diatasi dengan kerangka F0-D dan penggabungan bertahap, bukan dengan menunda minggu.

Jika sebuah dependensi telat, jangan menunggu: pakai kerangka class dari F0-D, tulis test terhadap kontrak, dan sambungkan begitu pemiliknya merge.

## 7. Definisi selesai (per anggota)

- [ ] Semua checklist tugas milikmu tercentang dan sudah merge ke `main` lewat pull request.
- [ ] Aturan R milikmu masing-masing punya test yang lulus (`mvn test` hijau).
- [ ] Endpoint milikmu muncul dan bisa dicoba di Swagger UI.
- [ ] Halaman React milikmu berfungsi untuk skenario normal dan menampilkan pesan kesalahan dari API.
- [ ] Konsep OOP milikmu terlihat di kode dan sesuai uraian di `PRD.md` bagian 6.1.
- [ ] Kamu bisa menjelaskan di depan dosen: class milikmu, konsep OOP yang dipakai di dalamnya, dan di mana aturan bisnisnya berada.
