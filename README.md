# Aksora

**Akademik SInergi untuk Optimalisasi Raihan.** Aplikasi web yang mempertemukan siswa dengan mentor: siswa mencari mentor menurut mata pelajaran dan jenjang, memesan slot jadwal, membayar, mengikuti sesi, lalu memberi rating. Mentor mengelola profil, jadwal, dan permintaan masuk. Admin memverifikasi mentor dan memantau platform.

Tugas Besar Pemrograman Berorientasi Objek, Kelompok 1, S1 Teknologi Informasi, Fakultas Informatika, Universitas Telkom.

## Fitur

| | Fitur |
|---|---|
| F1 | Registrasi, login, ubah akun (Siswa, Mentor, Admin) |
| F2 | Profil mentor, tarif per jam, mata pelajaran yang diajarkan |
| F3 | Pencarian mentor terverifikasi menurut mapel dan jenjang |
| F4 | Jadwal mentor, durasi otomatis, pencegahan slot bentrok |
| F5 | Booking, konfirmasi atau penolakan mentor, pembatalan |
| F6 | Pembayaran simulasi (transfer bank, e-wallet, QRIS) |
| F7 | Absensi dan penyelesaian sesi |
| F8 | Rating dan ulasan |
| F9 | Administrasi: verifikasi mentor, kelola pengguna dan mapel, laporan platform |
| F10 | Kelas yang dikelola mentor |

Rincian dan aturan bisnisnya ada di [`docs/PRD.md`](docs/PRD.md).

## Teknologi

| Lapisan | Pilihan |
|---|---|
| Frontend | React + Vite (JavaScript), Tailwind CSS v4, React Router, Axios |
| Backend | Java 21, Spring Boot 4.1, Spring Data JPA, Spring Security (JWT), Flyway |
| Database | PostgreSQL 16 |
| Dokumentasi API | Swagger UI (springdoc-openapi) |

## Prasyarat

- JDK 21
- Node.js 24 LTS
- Docker (untuk PostgreSQL dan test integrasi)

## Menjalankan

> Pertama kali membuat project: jalankan `bash setup.sh` (sekali, oleh satu orang). Anggota lain cukup mengikuti langkah di bawah.
>
> Backend membaca `backend/.env` hanya bila dijalankan dari folder `backend/`.

```bash
# 1. Ambil kode dan siapkan konfigurasi
git clone <url-repo> aksora && cd aksora
cp backend/.env.example backend/.env       # isi JWT_SECRET, ADMIN_EMAIL, ADMIN_PASSWORD
cp frontend/.env.example frontend/.env

# 2. Database
docker compose up -d

# 3. Backend (http://localhost:8080)
cd backend && ./mvnw spring-boot:run

# 4. Frontend (http://localhost:5173), di terminal lain
cd frontend && npm install && npm run dev
```

Dokumentasi API otomatis ada di `http://localhost:8080/swagger-ui.html`.

Akun admin dibuat otomatis saat backend pertama kali berjalan dari `ADMIN_EMAIL` dan `ADMIN_PASSWORD` di `backend/.env`. Akun siswa dan mentor dibuat lewat halaman daftar.

### Variabel lingkungan

Daftar lengkap ada di [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) bagian 10. Berkas `.env` tidak boleh di-commit.

## Mencoba alur penuh

1. Daftar sebagai **Mentor**, lalu isi bio, tarif, dan tambah mata pelajaran.
2. Masuk sebagai **Admin**, lalu verifikasi mentor tersebut.
3. Masuk sebagai Mentor, lalu tambah jadwal.
4. Daftar sebagai **Siswa**, cari mentor, pilih slot, lalu pesan sesi.
5. Sebagai Mentor, konfirmasi permintaan.
6. Sebagai Siswa, bayar sesi (pilih metode, isi data).
7. Sebagai Mentor, catat absensi **Hadir**; sesi menjadi Selesai.
8. Sebagai Siswa, beri rating dan ulasan; cek hasilnya di profil mentor.

## Menjalankan test

```bash
cd backend && ./mvnw test            # unit domain, service, integrasi (Testcontainers membutuhkan Docker)
cd frontend && npm run lint
```

## Struktur repo

```
aksora/
├── backend/       # Spring Boot; satu paket per fitur di com.aksora
├── frontend/      # React + Vite; satu folder per fitur di src/features
├── docs/          # dokumen proyek
│   ├── PRD.md
│   ├── ARCHITECTURE.md
│   ├── DESIGN.md
│   ├── TASK.md
│   ├── CLAUDE.md
│   └── plans/
├── docker-compose.yml
├── setup.sh
└── README.md
```

## Dokumen

| Dokumen | Isi |
|---|---|
| [`docs/PRD.md`](docs/PRD.md) | Tujuan, fitur, aturan bisnis, kriteria selesai |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Arsitektur, class diagram, model data, API, keamanan, pengujian |
| [`docs/DESIGN.md`](docs/DESIGN.md) | Identitas visual, token warna 60-30-10, komponen, layar, bahasa antarmuka |
| [`docs/TASK.md`](docs/TASK.md) | Pembagian kerja per anggota dan kontrak antaranggota |
| [`docs/CLAUDE.md`](docs/CLAUDE.md) | Aturan kerja untuk Claude Code |

## Berkontribusi

- `main` selalu bisa dijalankan dan tidak di-push langsung.
- Kerja di branch `feat/<fitur>-<nama>`, buka pull request, minta satu reviewer.
- Pesan commit berawalan `feat:`, `fix:`, `test:`, atau `docs:`.
- Hanya ubah paket atau folder fitur milik sendiri; perubahan kontrak antaranggota diawali dengan memperbarui dokumen.
- Migrasi database bernama `V<yyyyMMddHHmm>__<deskripsi>.sql` dan tidak diedit setelah di-merge.
- Sebelum membuka pull request: test hijau, dan untuk frontend, daftar periksa di `DESIGN.md` bagian 9 terpenuhi.

## Tim

| Anggota | Fitur | Fondasi proyek |
|---|---|---|
| Raihan Ziyadh Abbywiki | F1 Registrasi/login | — |
| Kedung Apta Fortino T | F2 Profil mentor dan mapel | — |
| Izanaqi Ajwad Albar | F4 Jadwal mentor | — |
| Muhammad Naufal Sahidan | F3 Pencarian, F5 Booking dan konfirmasi, F7 Absensi dan penyelesaian sesi | Setup repo dan CI; fondasi backend (enum, exception, contoh entity, migrasi); fondasi frontend (token desain, komponen UI, layout); keamanan JWT |
| Jonatannael Panjaitan | F6 Pembayaran, F10 Kelas | — |
| Arsyafandi Ilyasa | F8 Rating, F9 Administrasi | — |
# AKSORA
