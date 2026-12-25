# PRD — Aksora (Akademik SInergi untuk Optimalisasi Raihan)

Tugas Besar Pemrograman Berorientasi Objek · Kelompok 1 · S1 Teknologi Informasi, Universitas Telkom

| | |
|---|---|
| Status | **Draf untuk disetujui kelompok** |
| Dasar desain | Class diagram `TutorKu (1).drawio` (dasar yang berlaku), pembagian tugas per orang mengikuti proposal Aksora |
| Stack | Frontend React · Backend Java Spring Boot · Database PostgreSQL (rincian di `ARCHITECTURE.md`) |

**Peta dokumen.** Dokumen ini menjawab *apa* yang dibuat dan *mengapa*. Cara membuatnya ada di dokumen lain:

| Dokumen | Isi |
|---|---|
| `PRD.md` (ini) | Tujuan, fitur, aturan bisnis, kriteria selesai, risiko, linimasa |
| `ARCHITECTURE.md` | Stack, struktur repo, class diagram, model data, kontrak API, keamanan, pengujian, arsitektur frontend |
| `DESIGN.md` | Identitas visual, token desain, komponen, layar per peran, gaya bahasa antarmuka, daftar periksa kualitas UI |
| `TASK.md` | Pembagian kerja per anggota |
| `CLAUDE.md` | Aturan kerja untuk Claude Code di repo ini |
| `README.md` | Cara menjalankan dan berkontribusi |

---

## 1. Ringkasan dan alasan

Siswa kesulitan menemukan mentor yang cocok dengan mata pelajaran, jenjang, jadwal, dan anggarannya. Mentor butuh wadah untuk menampilkan profil, membuka jadwal, dan menerima pemesanan secara tertata. Proses lewat chat membuat jadwal bentrok dan pembayaran sulit dilacak.

Aksora mempertemukan siswa dan mentor: siswa mencari mentor, memesan slot jadwal, membayar, mengikuti sesi, lalu memberi rating. Mentor mengelola profil, mapel, jadwal, konfirmasi, dan absensi. Admin memverifikasi mentor dan memantau platform.

Ini tugas kuliah PBO, jadi ada dua tujuan yang sama penting:

1. Aplikasi web yang jalan dari ujung ke ujung (daftar sampai rating).
2. Konsep OOP terlihat jelas **di dalam kode**, bukan hanya di diagram, dan setiap anggota membuat class dan memprogram minimal satu fitur.

## 2. Tujuan, non-tujuan, anti-tujuan

**Tujuan**
- Alur utama berjalan penuh: admin verifikasi mentor → mentor buka jadwal → siswa cari dan booking → mentor konfirmasi → siswa bayar → mentor catat absensi → siswa beri rating.
- OOP yang diwajibkan tampak di kode: class/object, encapsulation, inheritance, abstract class, interface, polymorphism, serta relasi asosiasi/agregasi/komposisi.
- Tiap anggota memiliki class, logika, dan unit test sendiri.
- Seluruh sistem bisa dijalankan teman satu kelompok dengan `docker compose up` dan dua perintah dev.

**Non-tujuan** (sengaja tidak dikerjakan)
- Payment gateway sungguhan (pembayaran disimulasikan), refund, dan pembatalan setelah lunas.
- Notifikasi email/WhatsApp, chat, video call, reschedule, reset password, unggah foto.
- Satu jadwal untuk banyak siswa (satu jadwal = satu booking aktif).
- Aplikasi mobile, multi-bahasa.
- Booking kedaluwarsa otomatis, pembatalan oleh mentor setelah konfirmasi, dan pemeriksaan jam pada absensi. Batasan ini diterima: siswa dapat membatalkan booking yang belum lunas, dan absensi sengaja tidak memeriksa jam supaya bisa didemokan.

**Anti-tujuan** (dianggap gagal walau fitur jalan)
- Entity hanya berisi getter/setter sementara semua aturan ada di service atau controller.
- Anggota yang hanya mengerjakan UI atau hanya CRUD tanpa class dan aturan sendiri.
- Menambah kompleksitas yang tidak diminta (microservice, event bus, cache).

## 3. Fitur

| ID | Fitur | Aktor | Ringkasan |
|---|---|---|---|
| F1 | Registrasi, login, ubah akun | Siswa, Mentor, Admin | Daftar sebagai Siswa atau Mentor, login email+password, ubah nama dan password. Akun Admin dibuat otomatis saat aplikasi pertama dijalankan dari variabel lingkungan. |
| F2 | Profil mentor dan mata pelajaran | Mentor | Isi bio dan tarif per jam, tambah/hapus mapel yang diajarkan. |
| F3 | Pencarian mentor | Siswa | Cari berdasarkan mapel dan jenjang; hanya mentor terverifikasi yang muncul; menampilkan rating rata-rata. |
| F4 | Jadwal mentor | Mentor, Siswa | Mentor menambah/menghapus slot; sistem menghitung durasi dan menolak slot bentrok; siswa melihat slot tersedia. |
| F5 | Booking dan konfirmasi | Siswa, Mentor | Siswa memesan slot, mentor konfirmasi atau tolak, siswa dapat membatalkan. |
| F6 | Pembayaran | Siswa | Biaya = durasi × tarif; pilih metode (transfer bank, e-wallet, QRIS); status lunas tersimpan. |
| F7 | Absensi dan penyelesaian sesi | Mentor | Mentor mencatat kehadiran; booking menjadi SELESAI. |
| F8 | Rating dan ulasan | Siswa | Rating 1–5 plus komentar, sekali per booking, hanya untuk sesi selesai dan hadir. |
| F9 | Administrasi | Admin | Verifikasi/cabut verifikasi mentor, aktif/nonaktifkan user, kelola mapel, lihat laporan platform. |
| F10 | Kelas | Mentor, Siswa | Mentor membuat kelas dan menambah/mengeluarkan siswa; siswa melihat kelas yang diikuti. |

## 4. Aturan bisnis (dapat diuji)

**Akun**
- R1. Email unik (tanpa membedakan huruf besar/kecil) dan disimpan dalam huruf kecil. Password minimal 8 karakter, disimpan sebagai hash BCrypt.
- R2. Registrasi publik hanya untuk SISWA dan MENTOR. User nonaktif tidak bisa login, dan token yang sudah terbit untuk user nonaktif ditolak pada permintaan berikutnya. Siswa wajib memilih jenjang saat mendaftar (sekolah opsional).

**Mentor, mapel, pencarian**
- R3. `tarifPerJam` harus lebih dari 0 bila diisi. Profil mentor lengkap bila tarif terisi dan minimal satu mapel diajarkan; selama belum lengkap, mentor tidak dapat menambah jadwal dan tidak dapat diverifikasi (mencabut verifikasi tetap boleh).
- R4. Mentor tidak boleh menambahkan mapel yang sama dua kali. Mentor yang sudah terverifikasi tidak boleh menghapus mapel terakhirnya (profilnya harus tetap lengkap). Menghapus mapel tidak memengaruhi booking yang sudah ada.
- R5. Hanya mentor yang terverifikasi dan aktif yang muncul di pencarian.
- R6. Pencarian memfilter mentor berdasarkan mapel yang diajarkan dan jenjang mapel tersebut (cocok bila sama, atau salah satunya `UMUM`: `Jenjang.cocokDengan`).

**Jadwal**
- R7. `jamSelesai` harus setelah `jamMulai`; durasi minimal 30 menit; slot tidak boleh sudah lewat (tanggal + `jamMulai` harus setelah waktu sekarang, zona waktu Asia/Jakarta).
- R8. Slot tidak boleh bertumpang tindih dengan slot lain milik mentor yang sama pada tanggal yang sama.
- R9. Slot yang pernah memiliki booking (apa pun statusnya) tidak bisa dihapus, karena riwayat booking harus tetap utuh.

**Booking**
- R10. Booking hanya untuk jadwal TERSEDIA yang belum lewat, dengan mapel yang diajarkan mentor pemilik jadwal. Mentornya harus terverifikasi dan aktif, jenjang mapel harus cocok dengan jenjang siswa, dan siswa tidak boleh punya booking aktif (MENUNGGU atau DIKONFIRMASI) yang waktunya bertumpang tindih. Membuat booking menandai jadwal DIPESAN (status booking awal MENUNGGU).
- R11. Hanya mentor pemilik jadwal yang dapat mengonfirmasi atau menolak, dan hanya dari status MENUNGGU. Konfirmasi ditolak bila jadwal sudah lewat. Penolakan membebaskan jadwal.
- R12. Siswa pemilik booking dapat membatalkan selama status MENUNGGU atau DIKONFIRMASI **dan belum lunas**. Pembatalan membebaskan jadwal.
- R13. Satu jadwal maksimal satu booking aktif (MENUNGGU, DIKONFIRMASI, SELESAI), dijaga juga oleh unique index parsial di database.
- R14. `hitungBiaya()` = `tarifSaatBooking` × durasi (menit) ÷ 60, dibulatkan ke rupiah penuh dengan `HALF_UP`.

**Pembayaran**
- R15. Hanya booking DIKONFIRMASI yang bisa dibayar, hanya oleh siswa pemiliknya, dan selama jadwal belum lewat.
- R16. Satu booking memiliki maksimal satu `Pembayaran` (sesuai relasi 1 ke 0..1). Percobaan ulang setelah GAGAL memproses baris yang sama; pembayaran yang sudah LUNAS ditolak jika dibayar lagi dan tidak bisa diubah.
- R17. `jumlah` diisi otomatis dari `hitungBiaya()`, tidak pernah diinput klien.
- R18. Simulasi metode: transfer bank dan e-wallet mewajibkan nama bank atau penyedia (kosong ditolak 422 sebagai kesalahan input, bukan status GAGAL); transfer bank memvalidasi nomor rekening (angka, 8–16 digit), e-wallet memvalidasi nomor HP (diawali 08, 10–13 digit), QRIS selalu berhasil. Gagal → status GAGAL tersimpan sebagai hasil normal (bukan error) dan boleh dicoba lagi (lihat R16). Hanya `KodeMetode` yang disimpan; nomor rekening/HP tidak pernah disimpan.

**Absensi, rating**
- R19. Absensi hanya untuk booking DIKONFIRMASI dan LUNAS, hanya oleh mentor pemilik, sekali per booking. Setelah dicatat, booking menjadi SELESAI.
- R20. Rating hanya untuk booking SELESAI dengan absensi HADIR, hanya oleh siswa pemilik, sekali per booking, skor 1–5.
- R21. Rating rata-rata mentor dihitung dari seluruh rating booking miliknya (nilai turunan, tidak disimpan).

**Admin, kelas**
- R22. Hanya ADMIN yang dapat memverifikasi/mencabut verifikasi mentor, mengubah status user, dan mengelola mapel. Mapel unik per (nama, jenjang); mapel yang sudah dipakai booking atau diajarkan mentor tidak bisa dihapus atau diubah jenjangnya. Admin tidak dapat menonaktifkan akunnya sendiri.
- R23. Kelas hanya dikelola mentor pemiliknya; siswa harus berjenjang cocok dengan kelas (`Jenjang.cocokDengan`) dan tidak boleh ditambahkan dua kali.

### Alur status booking

```
MENUNGGU ──konfirmasi──▶ DIKONFIRMASI ──(bayar LUNAS)──▶ ──absensi──▶ SELESAI ──▶ (boleh dirating)
   │                          │
   ├──tolak──▶ DITOLAK        └──batal (belum lunas)──▶ DIBATALKAN
   └──batal──▶ DIBATALKAN
```

## 5. Kriteria selesai

1. Skenario penuh berjalan di UI: admin verifikasi → mentor jadwal → siswa cari, booking → mentor konfirmasi → siswa bayar → mentor absensi → siswa rating.
2. Semua aturan R1–R23 punya test yang lulus.
3. Tiap anggota bisa menunjukkan class, logika, dan test miliknya dan menjelaskan konsep OOP yang dipakai.
4. `docker compose up` + perintah dev backend + perintah dev frontend cukup untuk menjalankan semuanya.
5. Diagram di `ARCHITECTURE.md` sama dengan kode (diperbarui bila ada perubahan).
6. Antarmuka mengikuti `DESIGN.md` dan lolos daftar periksa kualitas di bagian 9 dokumen itu.

## 6. Pembagian kepemilikan (ringkas)

Detail tugas, urutan kerja, dan dependensi ada di `TASK.md`.

| Anggota | Fitur | Class milik |
|---|---|---|
| Raihan Ziyadh Abbywiki | F1 Registrasi/login | `User`, `Siswa` |
| Kedung Apta Fortino T | F2 Profil mentor dan mapel | `Mentor`, `MentorRepository`, `Mapel`, `Jenjang` |
| Izanaqi Ajwad Albar | F4 Jadwal mentor | `Jadwal`, `StatusJadwal` |
| Muhammad Naufal Sahidan | F3 Pencarian, F5 Booking dan konfirmasi, F7 Absensi dan penyelesaian sesi | `Booking`, `StatusBooking`, `Absensi`, `StatusAbsensi`, `MentorPencarianService`, `MentorPencarianRepository`, DTO pencarian, modul `security` |
| Jonatannael Panjaitan | F6 Pembayaran, F10 Kelas | `Pembayaran`, `MetodePembayaran`, `TransferBank`, `EWallet`, `Qris`, `MetodePembayaranFactory`, `StatusPembayaran`, `KodeMetode`, `Kelas` |
| Arsyafandi Ilyasa | F8 Rating, F9 Administrasi | `Rating`, `Admin`, `LaporanPlatform` |

F3 dibagi: `Mentor`, `MentorRepository`, dan profil tetap milik Apta; `MentorPencarianService`, `MentorPencarianRepository`, controller `GET /mentors`/`GET /mentors/{id}`, DTO, dan frontend `features/pencarian/` milik Naufal. `Mentor.catatAbsensi` tetap di class Mentor (Apta); pemanggilnya Naufal. Naufal tidak mengubah file yang milik Apta.

### 6.1 Rancangan fitur dan penanggung jawab

Jumlah class tidak dibatasi; tiap fitur di bawah dicakup minimal satu class domain atau service. Setiap penanggung jawab membuat class, memprogram aturannya, dan menulis test-nya sendiri.

- **F1 Registrasi, login, ubah akun (Raihan).** Class: `User` (abstract) dengan subclass `Siswa`, `Mentor`, `Admin`; `AuthService`; `AdminSeeder`. Alur: daftar (pilih peran; siswa memilih jenjang) → login → token JWT → `GET /me` mengembalikan data dan menu sesuai peran; pengguna dapat mengubah nama dan password. Aturan: R1, R2. OOP: inheritance, abstract class, polimorfisme (`getRole()`, `getMenuDashboard()`), encapsulation (`cocokPassword`, `ubahPassword`), dan method pintu masuk aksi siswa (`buatBooking`, `batalkanBooking`, `bayarBooking`, `beriRating`).
- **F2 Profil mentor dan mapel (Apta).** Class: `Mentor`, `Mapel`, `Jenjang`. Alur: mentor mengisi bio dan tarif, lalu menambah atau menghapus mapel yang diajarkan. Profil lengkap (tarif terisi dan minimal satu mapel; `isProfilLengkap`) diperlukan sebelum mentor menambah jadwal atau diverifikasi, dan admin dapat mencabut verifikasi (`cabutVerifikasi`). Aturan: R3, R4. OOP: encapsulation, asosiasi many-to-many `Mentor`–`Mapel`, `equals`/`hashCode` pada `Mapel` agar duplikat terdeteksi, perilaku pada enum (`Jenjang.cocokDengan`), dan method pintu masuk aksi mentor (`konfirmasiBooking`, `tolakBooking`, `catatAbsensi`, `tambahJadwal`, `verifikasi`).
- **F3 Pencarian mentor (Naufal).** Class: `MentorPencarianService`, `MentorPencarianRepository`, DTO pencarian. Alur: siswa memilih mapel dan jenjang, menerima daftar mentor terverifikasi dan aktif beserta rating rata-rata, lalu membuka detail mentor. Aturan: R5, R6. OOP: pemisahan tanggung jawab (query di repository, bukan di class domain) dan DTO berupa `record`.
- **F4 Jadwal mentor (Izanaqi).** Class: `Jadwal`, `StatusJadwal`. Alur: mentor menambah slot; sistem menghitung durasi dan menolak slot yang melanggar aturan; siswa melihat slot tersedia; slot yang belum pernah dibooking boleh dihapus. Aturan: R7, R8, R9. OOP: encapsulation (validasi di konstruktor, `tandaiDipesan`, `bebaskan`), komposisi `Mentor`–`Jadwal`, dan `isBentrok` yang dipakai ulang.
- **F5 Booking dan konfirmasi (Naufal).** Class: `Booking`, `StatusBooking`. Alur: siswa memesan slot (status MENUNGGU), mentor mengonfirmasi atau menolak, siswa dapat membatalkan. Aturan: R10–R14. OOP: transisi status di dalam class domain, komposisi `Booking`–`Pembayaran`/`Absensi`/`Rating`, dan snapshot tarif.
- **F6 Pembayaran (Jonatannael).** Class: `Pembayaran`, interface `MetodePembayaran` dengan `TransferBank`, `EWallet`, `Qris`, `MetodePembayaranFactory`, `DetailMetode`, `StatusPembayaran`, `KodeMetode`. Alur: siswa memilih metode dan mengisi datanya; jumlah diambil dari `hitungBiaya()`; hasilnya LUNAS atau GAGAL dan dapat dicoba lagi. Aturan: R15–R18. OOP: interface, polimorfisme, pola strategi, dan factory.
- **F7 Absensi dan penyelesaian sesi (Naufal).** Class: `Absensi`, `StatusAbsensi`. Alur: mentor mencatat hadir, tidak hadir, atau izin; booking menjadi SELESAI. Aturan: R19. OOP: komposisi dengan `Booking`, penjaga status di `Booking.tambahAbsensi`, dan `Absensi.isHadir()`.
- **F8 Rating dan ulasan (Ilyas).** Class: `Rating`. Alur: siswa memberi skor 1–5 dan ulasan untuk sesi selesai yang dihadiri; rata-rata mentor dihitung dari data. Aturan: R20, R21. OOP: encapsulation (validasi skor di konstruktor lewat `isSkorValid(int)` statis) dan nilai turunan yang tidak disimpan.
- **F9 Administrasi (Ilyas).** Class: `Admin` (subclass `User`), `LaporanPlatform`, `AdminService`. Alur: admin memverifikasi atau mencabut verifikasi mentor, mengaktifkan atau menonaktifkan user, mengelola mapel, dan melihat laporan. Aturan: R22. OOP: inheritance, method yang hanya dapat dipanggil dengan objek `Admin` sebagai pelaku (`Mentor.verifikasi(Admin)`, `User.ubahStatusAktif(Admin, boolean)`).
- **F10 Kelas (Jonatannael).** Class: `Kelas`. Alur: mentor membuat kelas dan menambah siswa berdasarkan email atau mengeluarkannya; siswa melihat kelas yang diikuti. Aturan: R23. OOP: agregasi `Kelas`–`Siswa` dan `Jenjang.cocokDengan`.

Kepemilikan class tetap seperti tabel di atas; detail tugas per langkah ada di `TASK.md`.

## 7. Risiko

| Risiko | Dampak | Mitigasi |
|---|---|---|
| Anggota saling menunggu class milik anggota lain | Pekerjaan terhenti | Minggu 1 membuat kerangka (skeleton) semua class dan enum lebih dulu; kontrak method dari diagram di `ARCHITECTURE.md` tidak diubah sepihak. |
| Aturan JPA (konstruktor kosong, lazy loading) membingungkan | Bug sulit dilacak | Satu contoh entity lengkap (`Mapel`) dibuat di fondasi sebagai acuan. |
| Dua siswa memesan slot yang sama bersamaan | Data ganda | Unique index parsial di database sebagai pagar terakhir. |
| Fitur melebar | Tidak selesai tepat waktu | Non-tujuan di bagian 2 menjadi batas; tambahan baru lewat kesepakatan kelompok. |

## 8. Linimasa (6 minggu, mengikuti proposal)

| Minggu | Kegiatan |
|---|---|
| 1 | Setup repo, kerangka semua class dan enum, migrasi awal, contoh entity acuan, CI sederhana |
| 2 | F1 Registrasi/login, F2 Profil mentor dan mapel |
| 3 | F4 Jadwal, F3 Pencarian |
| 4 | F5 Booking, F6 Pembayaran |
| 5 | F7 Absensi, F8 Rating, F9 Administrasi, F10 Kelas; integrasi frontend dan backend |
| 6 | Perbaikan bug, uji alur ujung ke ujung, laporan, persiapan presentasi |

## 9. Keputusan desain (perlu disetujui kelompok)

Keputusan berikut diusulkan dalam penyusunan dokumen ini dan dapat diubah lewat kesepakatan kelompok:

1. Nama produk **Aksora**, package `com.aksora`. (TutorKu hanya nama berkas diagram.)
2. Frontend memakai JavaScript, bukan TypeScript.
3. Pembayaran sepenuhnya simulasi; tidak ada refund.
4. Pembayaran baru boleh setelah booking DIKONFIRMASI; absensi baru boleh setelah LUNAS; rating hanya jika absensi HADIR.
5. Absensi tidak memeriksa jam sesi (supaya bisa didemokan kapan saja).
6. Admin dibuat dari variabel lingkungan saat startup pertama, bukan lewat registrasi.
7. `Kelas`: mentor menambahkan siswa (berdasarkan email); siswa harus berjenjang cocok (`Jenjang.cocokDengan`).
8. Tanpa Lombok; getter/setter ditulis manual.
9. Tanpa Hexagonal/DDD penuh: paket dikelompokkan per fitur, bukan per lapisan.
10. `MetodePembayaranFactory` membuat implementasi `MetodePembayaran` dari isi request pembayaran (satu-satunya tempat `switch` per metode).
11. Dokumen dipisah: PRD memuat apa dan mengapa; arsitektur, desain visual, dan aturan kerja Claude Code masing-masing punya berkas sendiri. Isi yang semula di PRD (stack, class diagram, model data, kontrak API, daftar halaman) dipindahkan ke `ARCHITECTURE.md` dan `DESIGN.md`.
12. Tailwind CSS v4 dengan token desain lewat `@theme`; hanya tema terang (mode gelap di luar cakupan).
13. Desain visual memakai skema warna **60-30-10**: 60% terang (Kertas/Putih), 30% Grafit, 10% **merah** (permintaan kelompok). Pilihan Grafit dan nama arah *Pensil dan Pena Merah* adalah usulan saya, ditulis di `DESIGN.md` bagian 2; arah visualnya dari skill frontend-design (lihat catatan di `DESIGN.md` bagian 11).
14. Semantik `Jenjang.UMUM`: cocok dengan semua jenjang (`Jenjang.cocokDengan`), dipakai di pencarian, booking, dan kelas.
15. Mentor baru belum punya tarif dan mapel; profil lengkap (tarif > 0 dan minimal satu mapel) diperlukan sebelum menambah jadwal atau diverifikasi.
16. Semua aksi aktor lewat method pintu masuk pada class aktor (`Siswa`, `Mentor`); verifikasi mentor dan perubahan status aktif hanya lewat method yang menerima `Admin`, tanpa setter publik.
17. `User.role` bukan atribut; role diturunkan dari subclass lewat method abstract `getRole()`.
18. `Qris` memakai kode QR simulasi yang dibuat otomatis; tidak ada pemindaian sungguhan.
