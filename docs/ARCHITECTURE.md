# ARCHITECTURE — Aksora

Arsitektur teknis, model domain, model data, dan kontrak API. Untuk apa dan mengapa produknya dibuat, lihat [`PRD.md`](PRD.md); untuk tampilan, lihat [`DESIGN.md`](DESIGN.md).

| | |
|---|---|
| Status | **Draf untuk disetujui kelompok** |
| Dasar model domain | Class diagram `TutorKu (1).drawio`, dioptimalkan (alasan di bagian 4.2) |
| Aturan bisnis yang dirujuk | `PRD.md` bagian 4 (R1–R23) |
| Dokumen terkait | `PRD.md`, `DESIGN.md`, `TASK.md`, `CLAUDE.md`, `README.md` |

---

## 1. Gambaran sistem

```mermaid
flowchart LR
    B["Browser<br/>React + Vite"] -->|"JSON lewat /api<br/>header Authorization: Bearer JWT"| C["Controller<br/>DTO + validasi"]
    C --> S["Service<br/>transaksi + hak akses"]
    S --> D["Domain<br/>entity berperilaku"]
    S --> R["Repository<br/>Spring Data JPA"]
    R --> P[("PostgreSQL")]
```

Frontend tidak pernah mengakses database. Ia memanggil REST API buatan sendiri; backend yang menjalankan aturan bisnis dan menyimpan data.

### 1.1 Tanggung jawab tiap lapisan

| Lapisan | Mengerjakan | Tidak boleh |
|---|---|---|
| Controller | Menerima request, memvalidasi DTO (Bean Validation), memanggil service, mengubah hasil menjadi DTO respons | Memuat aturan bisnis atau memanggil repository |
| Service | `@Transactional`, memuat entity lewat repository, memeriksa **siapa pelakunya** (hak akses), memanggil method domain, menyimpan; query lintas objek (pencarian, laporan) | Mengubah status entity secara langsung (harus lewat method domain) |
| Domain (entity) | Aturan bisnis, transisi status, validasi invarian (R1–R23) | Memanggil repository atau mengetahui HTTP |
| Repository | Akses data dan query kustom | Aturan bisnis |
| DTO | `record` Java untuk request dan respons, dipetakan manual lewat `from(...)` | Membocorkan entity atau `passwordHash` ke klien |

### 1.2 Contoh alur: siswa memesan sesi

```mermaid
sequenceDiagram
    participant FE as React
    participant BC as BookingController
    participant BS as BookingService
    participant SW as Siswa
    participant BK as Booking
    participant JD as Jadwal
    participant DB as PostgreSQL
    FE->>BC: POST /api/bookings {jadwalId, mapelId}
    BC->>BS: buat(siswaId, jadwalId, mapelId)
    BS->>DB: muat Siswa, Jadwal, Mapel
    BS->>SW: buatBooking(jadwal, mapel, bookingAktif)
    SW->>BK: new Booking(siswa, jadwal, mapel)
    BK->>JD: isTersedia(), tandaiDipesan()
    BS->>DB: simpan Booking (unique index menjaga balapan)
    BC-->>FE: 201 BookingResponse (status MENUNGGU)
```

Perhatikan pembagian kerjanya: service hanya mengambil dan menyimpan objek; keputusan "boleh atau tidak" ada di `Booking` dan `Jadwal`.

## 2. Keputusan arsitektur

### 2.1 Pendekatan yang dipilih: domain kaya, service tipis

| Opsi | Isi | Keputusan |
|---|---|---|
| **A. Domain kaya** | Perilaku ada di class (`Booking.konfirmasi()`, `Jadwal.isBentrok()`). Service hanya mengurus transaksi, repository, dan otorisasi. | **Dipilih** |
| B. Entity polos | Entity hanya data, logika di service. Cepat, tetapi OOP hanya nominal. | Ditolak: bertentangan dengan syarat tubes |
| C. Domain murni terpisah dari JPA | Class domain + class entity + mapper. Paling bersih, tetapi kelas dobel. | Ditolak: terlalu berat untuk 6 minggu |

Konsekuensi untuk kode:
- Entity JPA **adalah** class domain. Konstruktor publik memvalidasi aturan; konstruktor tanpa argumen hanya `protected` untuk JPA.
- Method domain menerima objek lain sebagai argumen (misalnya `mentor.konfirmasiBooking(booking)`), bukan memanggil repository. Domain tidak tahu database.
- Tidak memakai Lombok. Getter/setter ditulis eksplisit agar encapsulation terlihat dan bisa dinilai.
- Aturan yang tidak bisa diputuskan satu objek saja (misalnya "satu jadwal maksimal satu booking aktif", "email unik") dijaga di service **dan** di constraint database.

### 2.2 Stack dan alat

| Lapisan | Pilihan |
|---|---|
| Frontend | React + Vite (JavaScript), React Router, Axios, Tailwind CSS v4 (token lewat `@theme`), lucide-react (ikon), font dipasang lewat paket `@fontsource` (tanpa permintaan ke server font luar) |
| Backend | Java 21, Spring Boot 4.1, Maven, Spring Web, Spring Data JPA, Bean Validation |
| Keamanan | Spring Security + JWT (token akses, BCrypt untuk password) |
| Database | PostgreSQL 16, migrasi dengan Flyway |
| Dokumentasi API | springdoc-openapi (Swagger UI otomatis, menggantikan `docs/api.md` manual) |
| Pengujian | JUnit 5 + Mockito; test domain murni tanpa database; Testcontainers PostgreSQL untuk constraint database |
| Lingkungan dev | Docker Compose untuk PostgreSQL |

## 3. Struktur repo (monorepo)

```
aksora/
├── backend/                         # Spring Boot (Maven)
│   └── src/
│       ├── main/java/com/aksora/
│       │   ├── common/              # enum, exception, error handler (Naufal)
│       │   ├── security/            # JWT, konfigurasi Spring Security (Naufal)
│       │   ├── user/                # User (abstract), Siswa, auth (Raihan)
│       │   ├── mentor/              # Mentor, profil, MentorRepository (Apta)
│       │   │   └── pencarian/       # pencarian mentor (Naufal): MentorPencarianService, MentorPencarianRepository, DTO, controller
│       │   ├── mapel/               # Mapel (Apta)
│       │   ├── jadwal/              # Jadwal (Izanaqi)
│       │   ├── booking/             # Booking (Naufal)
│       │   ├── pembayaran/          # Pembayaran, MetodePembayaran + implementasi (Jonatannael)
│       │   ├── absensi/             # Absensi (Naufal)
│       │   ├── rating/              # Rating (Ilyas)
│       │   ├── admin/               # Admin, laporan (Ilyas)
│       │   └── kelas/               # Kelas (Jonatannael)
│       ├── main/resources/db/migration/   # migrasi Flyway
│       └── test/java/com/aksora/    # struktur paket sama dengan main
├── frontend/                        # React + Vite (lihat bagian 9)
├── docs/                            # dokumen proyek
│   ├── PRD.md
│   ├── ARCHITECTURE.md
│   ├── DESIGN.md
│   ├── TASK.md
│   ├── CLAUDE.md
│   └── plans/                       # rencana kerja
├── docker-compose.yml               # PostgreSQL untuk pengembangan
├── setup.sh                         # setup project pertama
└── README.md                        # dokumen pembuka
```

Isi satu paket fitur (contoh `booking/`):

```
booking/
├── Booking.java              # entity + perilaku domain
├── StatusBooking.java        # enum
├── BookingRepository.java
├── BookingService.java
├── BookingController.java
└── dto/                      # BuatBookingRequest, BookingResponse (record)
```

Satu folder paket = satu pemilik. Ini menjaga konflik merge tetap rendah.

Pemilik paket: `common/` dan `security/` → Naufal; `user/` → Raihan; `mentor/` → Apta; `mentor/pencarian/` → Naufal; `mapel/` → Apta; `jadwal/` → Izanaqi; `booking/` → Naufal; `pembayaran/` → Jonatannael; `absensi/` → Naufal; `rating/` → Ilyas; `admin/` → Ilyas; `kelas/` → Jonatannael.

## 4. Model domain (class diagram hasil optimasi TutorKu)

Diagram ini adalah acuan kode. Bila class atau method berubah, perbarui diagram ini lebih dulu.

```mermaid
classDiagram
    class User {
        <<abstract>>
        -Long id
        -String nama
        -String email
        -String passwordHash
        -boolean aktif
        +cocokPassword(String raw, PasswordEncoder enc) boolean
        +ubahProfil(String nama) void
        +ubahPassword(String lama, String baru, PasswordEncoder enc) void
        +ubahStatusAktif(Admin pelaku, boolean aktif) void
        +getRole() Role*
        +getMenuDashboard() List~String~*
    }
    class Siswa {
        -Jenjang jenjang
        -String sekolah
        +buatBooking(Jadwal j, Mapel m, List~Booking~ bookingAktif) Booking
        +batalkanBooking(Booking b) void
        +bayarBooking(Booking b, MetodePembayaran metode) Pembayaran
        +beriRating(Booking b, int skor, String ulasan) Rating
        +getMenuDashboard() List~String~
    }
    class Mentor {
        -String bio
        -BigDecimal tarifPerJam (boleh kosong)
        -boolean terverifikasi
        -Set~Mapel~ daftarMapel
        -List~Jadwal~ daftarJadwal
        +ubahProfil(String bio, BigDecimal tarif) void
        +tambahMapel(Mapel m) void
        +hapusMapel(Mapel m) void
        +tambahJadwal(LocalDate tgl, LocalTime mulai, LocalTime selesai) Jadwal
        +konfirmasiBooking(Booking b) void
        +tolakBooking(Booking b) void
        +catatAbsensi(Booking b, StatusAbsensi s, String catatan) Absensi
        +mengajar(Mapel m) boolean
        +isProfilLengkap() boolean
        +isTerverifikasi() boolean
        +verifikasi(Admin pelaku) void
        +cabutVerifikasi(Admin pelaku) void
        +getMenuDashboard() List~String~
    }
    class Admin {
        +verifikasiMentor(Mentor m) void
        +cabutVerifikasi(Mentor m) void
        +ubahStatusUser(User u, boolean aktif) void
        +getMenuDashboard() List~String~
    }
    class Mapel {
        -Long id
        -String nama
        -Jenjang jenjang
    }
    class Jadwal {
        -Long id
        -LocalDate tanggal
        -LocalTime jamMulai
        -LocalTime jamSelesai
        -StatusJadwal status
        +hitungDurasiMenit() long
        +isTersedia() boolean
        +isBentrok(Jadwal lain) boolean
        +tandaiDipesan() void
        +bebaskan() void
        +getMentor() Mentor
    }
    class Booking {
        -Long id
        -StatusBooking status
        -BigDecimal tarifSaatBooking
        -LocalDateTime dibuatPada
        +hitungBiaya() BigDecimal
        +konfirmasi() void
        +tolak() void
        +batalkan() void
        +bayar(MetodePembayaran metode) Pembayaran
        +tambahAbsensi(StatusAbsensi s, String catatan) Absensi
        +tambahRating(int skor, String ulasan) Rating
        +isLunas() boolean
        +dimilikiOleh(User u) boolean
    }
    class Pembayaran {
        -Long id
        -BigDecimal jumlah
        -StatusPembayaran status
        -KodeMetode metode
        -LocalDateTime tanggalBayar
        +proses(MetodePembayaran m) boolean
    }
    class MetodePembayaran {
        <<interface>>
        +getKode() KodeMetode
        +getNamaMetode() String
        +proses(BigDecimal jumlah) boolean
    }
    class TransferBank {
        -String namaBank
        -String noRekening
    }
    class EWallet {
        -String penyedia
        -String noHp
    }
    class Qris {
        -String kodeQr
    }
    class DetailMetode {
        <<record>>
        String namaPenyedia
        String nomor
    }
    class MetodePembayaranFactory {
        +buat(KodeMetode kode, DetailMetode detail) MetodePembayaran$
    }
    class Absensi {
        -Long id
        -StatusAbsensi status
        -String catatan
        -LocalDateTime dicatatPada
        +isHadir() boolean
    }
    class Rating {
        -Long id
        -int skor
        -String ulasan
        -LocalDateTime dibuatPada
        +isSkorValid(int skor) boolean$
    }
    class Kelas {
        -Long id
        -String nama
        -Jenjang jenjang
        +tambahSiswa(Siswa s) void
        +keluarkanSiswa(Siswa s) void
        +getDaftarSiswa() List~Siswa~
    }

    User <|-- Siswa
    User <|-- Mentor
    User <|-- Admin
    Mentor "1" *-- "0..*" Jadwal : memiliki
    Mentor "*" -- "*" Mapel : mengajar
    Mentor "1" -- "0..*" Kelas : mengelola
    Kelas "1" o-- "*" Siswa : beranggotakan
    Siswa "1" -- "0..*" Booking : membuat
    Booking "*" -- "1" Jadwal : memesan
    Booking "*" -- "1" Mapel : membahas
    Booking "1" *-- "0..1" Pembayaran : memiliki
    Booking "1" *-- "0..1" Absensi : mencatat
    Booking "1" *-- "0..1" Rating : dinilai
    Pembayaran ..> MetodePembayaran : memakai
    MetodePembayaran <|.. TransferBank
    MetodePembayaran <|.. EWallet
    MetodePembayaran <|.. Qris
    MetodePembayaranFactory ..> MetodePembayaran : membuat
    MetodePembayaranFactory ..> DetailMetode : membaca
    Admin ..> Mentor : memverifikasi
```

### 4.1 Enum

| Enum | Nilai |
|---|---|
| `Role` | SISWA, MENTOR, ADMIN |
| `Jenjang` | SD, SMP, SMA, UMUM |
| `StatusJadwal` | TERSEDIA, DIPESAN |
| `StatusBooking` | MENUNGGU, DIKONFIRMASI, DITOLAK, DIBATALKAN, SELESAI |
| `StatusPembayaran` | BELUM_BAYAR, LUNAS, GAGAL |
| `StatusAbsensi` | HADIR, TIDAK_HADIR, IZIN |
| `KodeMetode` | TRANSFER_BANK, E_WALLET, QRIS |

`Jenjang` memiliki method `cocokDengan(Jenjang lain)`: benar bila kedua jenjang sama atau salah satunya `UMUM`. Method ini dipakai R6 (pencarian), R10 (booking), dan R23 (kelas), sehingga aturan kecocokan jenjang hanya ada di satu tempat. `DetailMetode` adalah `record` (`namaPenyedia`, `nomor`) yang diisi dari request pembayaran dan hanya dibaca `MetodePembayaranFactory`; tidak disimpan.
### 4.2 Perubahan dari TutorKu (dan alasannya)

| # | Di TutorKu | Di desain ini | Alasan |
|---|---|---|---|
| 1 | `SessionManager` | Dihapus; diganti Spring Security + JWT | Sesi login sudah ditangani framework. Class buatan sendiri akan menduplikasi dan lebih rentan salah. |
| 2 | Singleton `DatabaseConnection` + dependensi dari `User` | Dihapus; diganti Spring Data JPA dan DataSource | Spring sudah mengelola koneksi. Singleton manual melawan framework. |
| 3 | `User.login()` dan `User.logout()` | `login` jadi `AuthService`, domain hanya `cocokPassword()`; `logout` dihapus | Objek `User` belum ada sebelum dicari lewat email, jadi `login` tidak bisa jadi method instance. JWT bersifat stateless: logout cukup menghapus token di klien. |
| 4 | `Booking.bayar()`, `tambahAbsensi()`, `tambahRating()` bertumpuk dengan `Pembayaran.bayar()`, `Mentor.catatAbsensi()`, `Siswa.beriRating()` | Satu operasi satu pemilik: `Siswa`/`Mentor` adalah pintu masuk yang memeriksa pelaku, `Booking` menjaga transisi status | Menghilangkan dua jalur untuk hal yang sama. |
| 5 | `Pembayaran.bayar()` dan `memakai MetodePembayaran` | `Booking.bayar(metode)` membuat `Pembayaran`; `Pembayaran.proses(metode)` memanggil `metode.proses(jumlah)` | Pola strategi: perilaku pembayaran bisa berganti tanpa mengubah `Pembayaran`. Polimorfisme terlihat. |
| 6 | `Jadwal.status` dan `isTersedia()` menyimpan hal yang sama | `isTersedia()` diturunkan dari `status` (TERSEDIA) dan waktu (belum lewat) | Tidak ada dua sumber kebenaran. |
| 7 | `Jadwal` tanpa durasi | Ditambah `hitungDurasiMenit()` dan `isBentrok()` | `hitungBiaya()` butuh durasi; proposal mewajibkan pencegahan slot bentrok. |
| 8 | `Mentor` tanpa status verifikasi | Ditambah `terverifikasi` | `Admin.verifikasiMentor()` butuh atribut yang diubah. |
| 9 | `Booking` tidak tahu mapel | Ditambah relasi `Booking → Mapel` | Sesi harus membahas satu mapel. |
| 10 | `/totalBiaya` bergantung pada tarif mentor saat ini | `Booking` menyimpan `tarifSaatBooking`; `hitungBiaya()` memakai snapshot itu | Jika mentor mengubah tarif setelah booking, biaya tidak ikut berubah. |
| 11 | `double` untuk uang | `BigDecimal` | Menghindari kesalahan pembulatan. |
| 12 | `jenjang : String` di tiga tempat | enum `Jenjang` | Mencegah salah ketik dan memudahkan filter. |
| 13 | `Admin.lihatLaporan(): String` | `AdminService.lihatLaporan()` mengembalikan DTO `LaporanPlatform` | Laporan butuh query agregat, bukan perilaku domain. |
| 14 | `Siswa.cariMentor()` | Pindah ke `MentorPencarianService.cari(mapelId, jenjang)` di `com.aksora.mentor.pencarian` | Pencarian adalah query ke database; objek domain tidak boleh memanggil repository. |
| 15 | `User.getMenuDashboard()` | Dipertahankan sebagai method abstract | Bersama `getRole()`, method abstract `User`; sekaligus contoh polimorfisme: tiap peran menghasilkan daftar ID menu berbeda (bagian 9.3) yang dipakai frontend. |
| 16 | `Kelas` berdiri sendiri | Dipertahankan sebagai fitur kecil terpisah | Tidak terhubung ke `Booking` (kelas = kelompok belajar yang dikelola mentor). Tidak diperluas agar tidak melebar. |
| 17 | `StatusAbsensi` dipakai tetapi tidak didefinisikan | Didefinisikan (HADIR, TIDAK_HADIR, IZIN) | Dibutuhkan agar absensi bisa diimplementasikan. |
| 18 | Atribut `User.role` (`#Role role`) dan kolom pembeda `role` | Atribut dihapus; diganti method abstract `getRole()` pada `User` yang di-override tiap subclass | Menghilangkan dua sumber kebenaran (atribut dan discriminator). Role diturunkan dari tipe objek, contoh polimorfisme yang bermakna di domain. |
| 19 | Setter publik untuk `terverifikasi` dan `aktif` | Diganti `Mentor.verifikasi(Admin)`, `Mentor.cabutVerifikasi(Admin)`, `User.ubahStatusAktif(Admin, boolean)` | Setter publik membiarkan siapa pun mengubah status dan melanggar encapsulation serta R22. Parameter bertipe `Admin` membuat hanya admin yang dapat memanggilnya; `ubahStatusAktif` menolak admin yang menonaktifkan dirinya sendiri. |
| 20 | Pemeriksaan pelaku tersebar (sebagian di service, sebagian di domain) | Semua aksi aktor lewat method pintu masuk pada class aktor: `Siswa.buatBooking/batalkanBooking/bayarBooking/beriRating`, `Mentor.konfirmasiBooking/tolakBooking/catatAbsensi`; service hanya memuat entity dan memanggilnya | Satu aturan yang konsisten; logika hak akses terlihat di class domain, bukan di service. |
| 21 | `Rating.isSkorValid()` tanpa argumen | `isSkorValid(int skor)` statis, dipakai konstruktor | Konstruktor sudah menolak skor tidak valid, sehingga versi tanpa argumen selalu benar. |
| 22 | `Booking` memeriksa status enum absensi sendiri | `Absensi.isHadir()` | Perilaku ada di class pemilik data (R20). |
| 23 | `MetodePembayaranFactory` dan `DetailMetode` hanya disebut di teks | Masuk diagram | Diagram menjadi acuan lengkap bagi Jonatannael. |
| 24 | Siswa dapat memesan dua slot yang waktunya bertumpang tindih | `Siswa.buatBooking` menerima daftar booking aktif siswa dan memakai `Jadwal.isBentrok` | Menutup celah aturan bisnis (R10); `isBentrok` dipakai ulang tanpa duplikasi. |
| 25 | `Admin.kelolaUser()` | `Admin.ubahStatusUser(User, boolean)` yang memanggil `User.ubahStatusAktif(Admin, boolean)`; daftar user lewat `AdminService` | Nama dan parameter dibuat konkret agar dapat diuji (R22). |
| 26 | `Mentor./ratingRataRata` (atribut turunan) | Tidak menjadi atribut `Mentor`; dihitung dengan query rata-rata di `RatingRepository` (R21) dan dimuat ke DTO pencarian dan profil | Domain tidak boleh memanggil repository, dan rating tersimpan di bawah `Booking`, bukan di `Mentor`. Sifat "turunan, tidak disimpan" tetap dipertahankan. |
| 27 | `MetodePembayaran` (interface) tanpa implementasi di diagram | Ditambah `TransferBank`, `EWallet`, `Qris` dan `MetodePembayaranFactory` | Interface tanpa implementor tidak memperlihatkan polimorfisme. |
### 4.3 Pemetaan konsep OOP

| Konsep | Penerapan di kode |
|---|---|
| Class dan object | Seluruh entitas pada diagram; contoh objek dibuat lewat `mentor.tambahJadwal(...)`. |
| Encapsulation | Semua atribut `private`/`protected`; perubahan hanya lewat method yang memvalidasi (misalnya `ubahProfil` menolak tarif ≤ 0); status verifikasi dan aktif hanya berubah lewat method yang menerima `Admin`. |
| Inheritance | `Siswa`, `Mentor`, `Admin` mewarisi `User`. Pemetaan JPA: `SINGLE_TABLE` dengan kolom pembeda `role`. |
| Abstract class | `User` dengan method abstract `getRole()` dan `getMenuDashboard()`. |
| Interface | `MetodePembayaran` dengan tiga implementasi. |
| Polymorphism | `user.getRole()`, `user.getMenuDashboard()`, dan `metode.proses(jumlah)` dipanggil lewat tipe induk dengan perilaku berbeda per objek. |
| Asosiasi | Siswa–Booking, Mentor–Mapel, Mentor–Kelas, Booking–Jadwal, Booking–Mapel. |
| Agregasi | Kelas–Siswa (siswa tetap ada tanpa kelas). |
| Komposisi | Mentor–Jadwal; Booking–Pembayaran/Absensi/Rating (tidak berdiri sendiri tanpa pemiliknya). |

## 5. Model data (PostgreSQL)

| Tabel | Kolom penting | Catatan |
|---|---|---|
| `users` | id, nama, email (unik tanpa membedakan huruf: `UNIQUE INDEX` pada `lower(email)`, disimpan huruf kecil), password_hash, role, aktif; khusus siswa: jenjang, sekolah; khusus mentor: bio, tarif_per_jam, terverifikasi | `SINGLE_TABLE` (kolom `role` = discriminator); `tarif_per_jam` boleh kosong sampai mentor mengisi profil, bila terisi harus > 0 (R3); check constraint menjaga kolom wajib per role |
| `mapel` | id, nama, jenjang | unik (nama, jenjang) |
| `mentor_mapel` | mentor_id, mapel_id | kunci primer gabungan |
| `jadwal` | id, mentor_id, tanggal, jam_mulai, jam_selesai, status | check jam_selesai > jam_mulai |
| `booking` | id, siswa_id, jadwal_id, mapel_id, status, tarif_saat_booking, dibuat_pada, version (untuk `@Version`) | unique index parsial pada `jadwal_id` untuk status MENUNGGU/DIKONFIRMASI/SELESAI |
| `pembayaran` | id, booking_id (unik), jumlah, status, metode, tanggal_bayar | satu baris per booking; implementasi `MetodePembayaran` bersifat transien dan tidak disimpan |
| `absensi` | id, booking_id (unik), status, catatan, dicatat_pada | |
| `rating` | id, booking_id (unik), skor, ulasan, dibuat_pada | check skor 1–5 |
| `kelas` | id, mentor_id, nama, jenjang | |
| `kelas_siswa` | kelas_id, siswa_id | kunci primer gabungan |

Skema dikelola lewat migrasi Flyway `V<yyyyMMddHHmm>__<deskripsi>.sql` dan seterusnya; tidak memakai `ddl-auto` otomatis. Stempel waktu sebuah migrasi harus lebih baru daripada migrasi tabel yang direferensikan foreign key-nya (urutan: `users`, `mapel` dan `mentor_mapel`, `jadwal`, `booking`, lalu `pembayaran`, `absensi`, `rating`, `kelas`); ganti nama berkas bila perlu sebelum merge. `AksoraApplicationTests` menjalankan semua migrasi pada database kosong, sehingga urutan yang salah terdeteksi di CI.

## 6. Kontrak API

Semua endpoint berawalan `/api`; respons JSON; kesalahan berformat seragam (`ProblemDetail`: status, judul, detail). Dokumentasi lengkap otomatis di Swagger UI (`/swagger-ui.html`). Percobaan pembayaran selalu dijawab `200 OK` dengan field `status` (LUNAS atau GAGAL); `201` hanya untuk pembuatan sumber daya baru seperti booking.

| Fitur | Endpoint | Peran |
|---|---|---|
| F1 | `POST /auth/register`, `POST /auth/login`, `GET /me`, `PUT /me`, `PUT /me/password` | publik / semua |
| F2 | `GET /mapel` (publik), `GET /mentor/profil`, `PUT /mentor/profil`, `POST /mentor/mapel/{mapelId}`, `DELETE /mentor/mapel/{mapelId}` | publik / MENTOR |
| F3 | `GET /mentors?mapelId=&jenjang=`, `GET /mentors/{id}` | SISWA |
| F4 | `GET /mentors/{id}/jadwal`, `GET /mentor/jadwal`, `POST /mentor/jadwal`, `DELETE /mentor/jadwal/{id}` | SISWA / MENTOR |
| F5 | `POST /bookings`, `GET /bookings` (isi menyesuaikan peran pemanggil), `GET /bookings/{id}`, `PATCH /bookings/{id}/konfirmasi`, `/tolak`, `/batal` | SISWA, MENTOR |
| F6 | `POST /bookings/{id}/pembayaran` (isi: `metode` + data metode), `GET /bookings/{id}/pembayaran`, `GET /pembayaran` | SISWA |
| F7 | `POST /bookings/{id}/absensi` | MENTOR |
| F8 | `POST /bookings/{id}/rating`, `GET /mentors/{id}/rating` | SISWA / semua |
| F9 | `GET /admin/mentors`, `PATCH /admin/mentors/{id}/verifikasi`, `/cabut-verifikasi`, `GET /admin/users`, `PATCH /admin/users/{id}/status`, `POST/PUT/DELETE /admin/mapel`, `GET /admin/laporan` | ADMIN |
| F10 | `GET/POST /mentor/kelas`, `POST /mentor/kelas/{id}/siswa`, `DELETE /mentor/kelas/{id}/siswa/{siswaId}`, `GET /siswa/kelas` | MENTOR / SISWA |

`GET /me` mengembalikan data user beserta `menu`, yaitu daftar ID menu dari `getMenuDashboard()` (daftar ID di bagian 9.3); frontend membangun navigasi dari sana.

`LaporanPlatform` (F9) berisi: total siswa, total mentor, mentor menunggu verifikasi, total booking, booking selesai, total pendapatan (jumlah pembayaran LUNAS).

## 7. Keamanan dan autentikasi

- **Alur login:** `POST /api/auth/login` → `AuthService` mencari user lewat email, memanggil `user.cocokPassword(...)`, lalu `JwtService` membuat token. Server tidak menyimpan sesi (stateless).
- **Token:** JWT bertanda tangan HS256; klaim `sub` (id user) dan `role`; berlaku 60 menit; tanpa refresh token (di luar cakupan). Logout hanya menghapus token di klien.
- **User nonaktif:** `JwtAuthFilter` memuat user pada setiap permintaan dan menolak (401) bila `aktif = false`, sehingga token yang masih berlaku tidak dapat dipakai setelah akun dinonaktifkan (R2).
- **Password:** BCrypt, minimal 8 karakter (R1). `passwordHash` tidak pernah masuk DTO respons maupun log.
- **Otorisasi berlapis:**
  1. Path: `/api/auth/**` publik; `/api/admin/**` hanya ADMIN; `/api/mentor/**` hanya MENTOR; `/api/siswa/**` hanya SISWA; selain itu harus login.
  2. Method: `@PreAuthorize` pada endpoint yang membatasi peran.
  3. Kepemilikan: diperiksa di method pintu masuk pada class aktor (`siswa.batalkanBooking(b)`, `mentor.konfirmasiBooking(b)`) lewat `booking.dimilikiOleh(user)` dan `jadwal.getMentor()`, bukan hanya lewat peran. Service hanya memuat entity lalu memanggil method itu.
- **Pengecualian publik:** `GET /api/mapel` dibuka untuk publik tanpa login (`permitAll` hanya untuk metode GET; katalog mapel); `POST`, `PUT`, dan `DELETE` pada mapel tetap sesuai peran — ADMIN untuk mengelola mapel.
- **CORS:** hanya origin dari `CORS_ORIGINS` (bawaan dev `http://localhost:5173`).
- **Rahasia:** `JWT_SECRET`, kredensial database, dan kredensial admin dari variabel lingkungan; berkas `.env` tidak pernah di-commit.

## 8. Penanganan kesalahan, transaksi, dan konkurensi

**Format kesalahan** seragam memakai `ProblemDetail` (RFC 7807): `status`, `title`, `detail`, serta `errors` (peta `field → pesan`) untuk validasi. Pesan ditulis dalam bahasa Indonesia yang bisa langsung ditampilkan ke pengguna (lihat `DESIGN.md` bagian 7).

| Penyebab | Exception | HTTP |
|---|---|---|
| Validasi input gagal (Bean Validation) | `MethodArgumentNotValidException` | 400 |
| Belum login / token tidak valid | Spring Security | 401 |
| Bukan pemilik atau peran tidak cocok | `DilarangException` | 403 |
| Objek tidak ditemukan | `TidakDitemukanException` | 404 |
| Bentrok keadaan (jadwal sudah dipesan, unique index terlanggar, versi usang) | `DataIntegrityViolationException`, `OptimisticLockingFailureException` | 409 |
| Aturan bisnis dilanggar (R1–R23) | `AturanBisnisException` | 422 |

**Transaksi:** satu method service publik = satu `@Transactional`. Method domain tidak membuka transaksi sendiri. Hasil pembayaran GAGAL adalah hasil normal, bukan pelanggaran aturan: `TransferBank.proses` dan `EWallet.proses` mengembalikan `false` (tidak melempar exception), `Pembayaran.proses` menyimpan status GAGAL dan `metode = m.getKode()`, dan `PembayaranService` kembali normal dengan respons berstatus GAGAL. Melempar exception akan me-rollback transaksi dan menghapus baris GAGAL yang dibutuhkan R16. Nama bank atau penyedia e-wallet yang kosong ditolak oleh konstruktor `TransferBank`/`EWallet` dengan `AturanBisnisException` (422) sebelum pembayaran diproses; hanya kegagalan validasi nomor yang menghasilkan status GAGAL.

**Konkurensi:** dua siswa yang memesan slot yang sama dalam waktu bersamaan ditahan oleh unique index parsial `booking(jadwal_id)` untuk status aktif (R13); pelanggarannya diterjemahkan menjadi 409. `Booking` memakai `@Version` agar konfirmasi dan pembatalan yang bersamaan tidak saling menimpa.

## 9. Arsitektur frontend

React + Vite (JavaScript), Tailwind CSS, React Router, Axios. Tampilan mengikuti `DESIGN.md`.

### 9.1 Struktur

```
frontend/src/
├── api/            # client.js (Axios + interceptor), satu berkas per fitur (booking.js, ...)
├── auth/           # AuthContext, ProtectedRoute, useAuth
├── components/ui/  # komponen dasar sesuai DESIGN.md: Button, Field, Badge, SlotButton, ErrorSummary, ...
├── features/       # satu folder per fitur dan per pemilik: mentor/ (Apta), jadwal/ (Izanaqi), booking/ (Naufal), pembayaran/ (Jonatannael), rating/ (Ilyas), admin/ (Ilyas), kelas/ (Jonatannael), pencarian/ (Naufal)
├── layouts/        # AppShell (sidebar + bottom nav), AuthLayout
├── lib/            # format.js (rupiah, tanggal, jam), errors.js
├── routes/         # peta rute dan menu.js (id menu → label, path, ikon)
└── styles/         # tokens.css (token desain)
```

`features/pencarian/` milik Naufal (F3); `features/kelas/` milik Jonatannael (F10). Halaman permintaan booking memakai `AbsensiForm` milik Naufal.

### 9.2 Aturan

- **Data dari server:** `Axios` + hook `useAsync` sederhana; tanpa Redux. Status global hanya `AuthContext` (token dan data user).
- **Klien API:** `client.js` membaca `VITE_API_URL`, menempelkan header `Authorization` dari `localStorage`, dan pada respons 401 menghapus token lalu mengarahkan ke login. Kesalahan dinormalkan menjadi `{ status, title, detail, errors }`.
- **Rute per peran:** `/siswa/*`, `/mentor/*`, `/admin/*`, dibungkus `ProtectedRoute(role)`.
- **Format tampilan:** semua uang dan waktu lewat `lib/format.js` (`Rp150.000`, `Jumat, 11 Des 2026`, `14.00–15.30`).
- **Satu folder fitur = satu pemilik**, sama seperti backend.

### 9.3 Kontrak menu (polimorfisme `getMenuDashboard()`)

`GET /api/me` mengembalikan `menu` berupa daftar **ID** menu. Backend hanya menentukan ID menurut peran (polimorfisme di `User`); label, ikon, dan path dimiliki frontend di `routes/menu.js`.

| Peran | ID menu (urut tampil) |
|---|---|
| SISWA | `CARI_MENTOR`, `BOOKING_SAYA`, `PEMBAYARAN`, `KELAS_SAYA` |
| MENTOR | `JADWAL`, `PERMINTAAN_BOOKING`, `KELAS`, `PROFIL_MENTOR` |
| ADMIN | `VERIFIKASI_MENTOR`, `PENGGUNA`, `MAPEL`, `LAPORAN` |

Maksimal lima item per peran agar muat sebagai navigasi bawah di layar ponsel. "Akun saya" (ubah nama dan password) ada di menu avatar untuk semua peran.

## 10. Konfigurasi

| Variabel | Dipakai oleh | Keterangan |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | backend | Koneksi PostgreSQL; bawaan dev sesuai `docker-compose.yml` |
| `JWT_SECRET` | backend | Minimal 32 karakter acak |
| `JWT_EXPIRES_MINUTES` | backend | Bawaan 60 |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | backend | Dipakai `AdminSeeder` saat startup pertama bila belum ada admin |
| `CORS_ORIGINS` | backend | Daftar origin dipisah koma |
| `VITE_API_URL` | frontend | Bawaan `http://localhost:8080/api` |

Berkas `.env.example` di `backend/` dan `frontend/` berisi seluruh nama variabel tanpa nilai rahasia.

Spring Boot tidak membaca `.env` secara bawaan. `application.properties` memuatnya lewat `spring.config.import=optional:file:.env[.properties]`, relatif terhadap folder kerja, jadi backend dijalankan dari `backend/`. Tulis nilai tanpa tanda kutip.

## 11. Strategi pengujian

| Tingkat | Cakupan | Alat | Wajib |
|---|---|---|---|
| Unit domain | Aturan R1–R23 pada class domain; tanpa database dan tanpa konteks Spring (`BCryptPasswordEncoder` boleh dibuat langsung) | JUnit 5 | Ya, tiap anggota untuk class miliknya |
| Service | Pemeriksaan hak akses dan orkestrasi, dengan repository di-mock | JUnit 5 + Mockito | Untuk service yang memeriksa kepemilikan |
| Integrasi | Constraint database: unique index parsial `booking(jadwal_id)` (R13) dan unik `pembayaran(booking_id)`; pemetaan `SINGLE_TABLE` | `@DataJpaTest` + Testcontainers PostgreSQL | Minimal untuk dua constraint tersebut |
| Alur penuh | Skenario daftar sampai rating | Manual lewat UI dan Swagger, langkahnya ada di `README.md` | Sebelum presentasi |

Frontend tidak mewajibkan test otomatis; kualitas dijaga lewat daftar periksa di `DESIGN.md` bagian 9.
