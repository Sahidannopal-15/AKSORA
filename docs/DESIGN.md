# DESIGN — Aksora

Sumber kebenaran untuk tampilan dan perilaku antarmuka. Arah visual disusun dengan panduan **frontend-design** saja: tiap keputusan diambil khusus untuk dunia belajar dan jadwal, dengan rencana yang ditinjau dulu sebelum dibangun. Fitur dan aturan bisnis ada di [`PRD.md`](PRD.md); struktur kode frontend ada di [`ARCHITECTURE.md`](ARCHITECTURE.md) bagian 9.

| | |
|---|---|
| Status | **Draf untuk disetujui kelompok** |
| Skema warna | **60-30-10**: 60% terang (Kertas dan Putih), 30% Grafit, 10% **Merah** (aksen) |
| Stack tampilan | React + Vite, Tailwind CSS v4 (token lewat `@theme`), lucide-react, font lewat `@fontsource` |
| Cakupan | Hanya tema terang. Mode gelap di luar cakupan. |

---

## 1. Subjek, pengguna, dan tugas utama

Aksora dipakai untuk **mencari mentor, memesan sesi belajar, dan membayarnya**. Ada uang dan jadwal di dalamnya, jadi hal pertama yang harus dirasakan pengguna adalah *jelas* dan *bisa dipercaya*.

| Pengguna | Perangkat utama | Tugas utama |
|---|---|---|
| Siswa (SD–SMA/umum) | Ponsel | Menemukan mentor yang cocok → memilih slot yang pasti kosong → membayar tanpa ragu |
| Mentor | Ponsel dan laptop | Mengatur jadwal, menjawab permintaan dengan cepat, mencatat absensi |
| Admin | Laptop | Memverifikasi mentor, memantau angka platform |

Rasa yang dituju: tepercaya, hangat, rapi. Tidak kekanak-kanakan (siswa SMA dan mahasiswa mentor ikut memakainya), tidak seperti dasbor korporat.

## 2. Arah visual: *Pensil dan Pena Merah*

**Konsep.** Dunia sekolah Indonesia: kertas, goresan pensil grafit, dan **pena merah guru** yang memberi tanda centang dan nilai. Grafit membentuk struktur; merah hanya muncul sebagai tanda penting, persis seperti guru memeriksa pekerjaan. Merah dan abu juga selaras dengan identitas kampus (logo Telkom University memakai merah dan abu), tanpa meniru logonya.

**Satu hal yang diingat: Papan Jadwal dan centang pena merah.** Slot mentor tampil seperti jadwal pelajaran tercetak (kolom per hari, garis tegas antarhari). Slot yang dipilih diberi lingkaran dan tanda centang merah; saat sesi dikonfirmasi atau pembayaran lunas, centang itu **digambar** seperti coretan pena. Itu satu-satunya tempat keberanian visual dipakai; sisanya sengaja tenang.

**Ruang lingkup.** Seluruh tampilan memakai token dan komponen di bagian 3 dan 4. Tidak ada ilustrasi, foto, atau hero berisi angka besar. Halaman masuk memakai panel Grafit dengan pola kertas berpetak, satu kalimat tugas ("Cari mentor, pilih jadwal, mulai belajar."), dan satu centang merah.

### 2.1 Skema warna 60-30-10

| Porsi | Warna | Nama | Dipakai untuk |
|---|---|---|---|
| **60%** | `#F5F6F8` dan `#FFFFFF` | Kertas, Putih | Latar halaman, area isi, baris daftar, panel, input, dialog |
| **30%** | `#343B49` | Grafit | Sidebar dan navigasi bawah, panel halaman masuk, kepala tabel, seluruh teks utama dan judul |
| **10%** | `#C8102E` | Merah pena | Tombol Utama, penanda menu aktif, slot dipilih, centang tergambar, pesan kesalahan |

Aturan pemakaian merah (agar tetap menjadi aksen, bukan warna dominan):

- **Boleh:** tombol Utama (maksimal dua terlihat bersamaan), batang penanda menu aktif, slot Papan Jadwal yang dipilih, centang tergambar, ikon dan teks kesalahan, lencana Ditolak dan Gagal, titik merah pada logo.
- **Tidak boleh:** latar besar, judul, teks isi, tautan biasa, garis dekoratif, gradien.
- **Uji mata menyipit:** pada tiap layar, merah harus terlihat sebagai beberapa titik kecil yang langsung menunjukkan "di sini tindakannya". Bila merah terasa menutupi layar, kurangi.
- **Warna fungsional di luar 60-30-10:** hijau (Selesai, Lunas) dan amber (Menunggu) hanya muncul pada lencana kecil dan selalu berpasangan dengan ikon dan teks. Mereka bukan bagian skema.

**Merah punya dua arti** (aksi utama dan kesalahan). Agar tidak membingungkan: kesalahan **selalu** berupa ikon `TriangleAlert` + teks di dekat kolom dan tidak pernah tombol terisi; tombol Utama selalu berlabel kata kerja ("Pesan sesi"); pemicu aksi merusak berupa tombol Sekunder yang membuka dialog menyebut akibatnya; merah baru muncul pada tombol konfirmasi di dalam dialog.

### 2.2 Tinjauan rencana terhadap pola bawaan

Rencana diperiksa terhadap pola yang membuat halaman terlihat dibuat otomatis, lalu direvisi:

1. **Hitam/gelap + satu aksen cerah**: rencana pertama memakai sidebar gelap setinggi layar dan tombol merah di mana-mana, yang sangat dekat dengan pola ini. Revisi: area gelap hanya di navigasi dan panel halaman masuk; seluruh area kerja terang (60%); merah dibatasi sebagai tanda guru (bagian 2.1) dan bukan warna dekorasi.
2. **Krem + serif + terakota**: tidak dipakai; Kertas kami abu-biru dingin, hurufnya sans.
3. **Kit kartu SaaS** (kartu identik, satu radius, bayangan abu): hasil pencarian, booking, dan kelas berbentuk **baris berpagar garis**, bukan kartu. Bayangan hanya untuk menu dan dialog.
4. **Gaya surat kabar** (garis rambut dan sudut 0 di mana-mana): garis dipakai sebagai struktur isi (jadwal, daftar), bukan hiasan halaman; sudut 0 hanya untuk sel jadwal dan tabel.
5. **Hiasan template**: tidak ada label HURUF BESAR di atas judul, tidak ada rangkaian `A · B · C`, tidak ada `→` di ujung tombol, tidak ada font monospace untuk label data, tidak ada nomor 01/02/03 pada isi yang bukan urutan.

## 3. Token desain

### 3.1 Warna

| Nama | Hex | Porsi | Peran | Kontras |
|---|---|---|---|---|
| Kertas | `#F5F6F8` | 60% | Latar halaman | |
| Putih | `#FFFFFF` | 60% | Panel, input, dialog | |
| Grafit | `#343B49` | 30% | Teks utama, sidebar, kepala tabel, panel masuk | 10,4:1 di Kertas; 11,2:1 di Putih; teks Putih di atas Grafit 11,2:1 |
| Grafit pudar | `#5B6272` | 30% | Teks sekunder, keterangan | 5,7:1 di Kertas; 6,1:1 di Putih |
| Grafit terang | `#C9CEDA` | 30% | Teks menu tidak aktif di atas Grafit | 7,1:1 di Grafit |
| Grafit tinggi | `#454E60` | 30% | Latar menu aktif di atas Grafit | Teks Putih 8,4:1; Grafit terang 5,3:1 |
| Merah pena | `#C8102E` | 10% | Tombol Utama, slot dipilih, kesalahan | 5,4:1 di Kertas; teks Putih di atasnya 5,9:1 |
| Merah pena (hover) | `#A50D25` | 10% | Keadaan hover/tekan tombol Utama | Teks Putih 7,8:1 |
| Merah muda | `#FCE9EC` | 10% | Latar slot dipilih dan lencana Ditolak/Gagal | Merah di atasnya 5,0:1; Grafit 9,6:1 |
| Garis buku | `#DADDE4` | 60% | Pemisah baris dan tepi panel (dekoratif) | Tidak membawa informasi sendirian |
| Garis kontrol | `#737A8C` | 30% | Border input, kotak centang, tombol sekunder | 4,3:1 di Putih; 4,0:1 di Kertas (minimal 3:1) |

Warna status (fungsional, selalu dengan ikon + teks, lihat 4.3):

| Status | Teks | Latar | Kontras |
|---|---|---|---|
| Menunggu (amber) | `#7A4B00` | `#FFF1CC` | 6,6:1 |
| Dikonfirmasi (netral) | `#343B49` | `#E7E9EF` | 9,3:1 |
| Ditolak / Gagal (merah) | `#C8102E` | `#FCE9EC` | 5,0:1 |
| Dibatalkan (abu) | `#5B6272` | `#ECEEF2` | 5,3:1 |
| Selesai / Lunas (hijau) | `#176B3F` | `#DDF3E6` | 5,6:1 |

**Pasangan warna wajib.** Kontras diukur pada warna yang benar-benar tampil di browser, bukan hanya di berkas token:

| Permukaan | Teks dan ikon yang wajib dipakai | Dilarang |
|---|---|---|
| Merah pena (tombol Utama) | Putih (5,9:1; hover 7,8:1) | Grafit di atas Merah (hanya 1,9:1) |
| Grafit (sidebar, navigasi bawah, kepala tabel, panel masuk) | Putih untuk judul dan item aktif; Grafit terang untuk item tidak aktif | Grafit atau Grafit pudar di atas Grafit |
| Grafit tinggi (latar menu aktif) | Putih | Teks gelap |
| Merah muda (slot dipilih, lencana Ditolak/Gagal) | Merah pena atau Grafit | Teks Putih |
| Kertas, Putih | Grafit atau Grafit pudar | Grafit terang |

Aturan ini berlaku sama untuk `<button>` dan untuk tautan (`<a>`, `Link`) yang tampil sebagai tombol atau item menu. Warna teks ditentukan oleh komponennya sendiri, bukan oleh gaya global elemen.

Aturan: tidak ada hex mentah di dalam komponen; semuanya lewat token (`bg-kertas`, `text-grafit`, `border-garis-kontrol`). Batang penanda menu aktif berwarna merah di atas Grafit tidak membawa informasi sendirian: menu aktif juga bertulisan tebal Putih dan berlatar lebih terang.

### 3.2 Tipografi

| Peran | Huruf | Berat | Catatan |
|---|---|---|---|
| Judul dan angka besar | **Bricolage Grotesque** | 600 / 700 | `@fontsource-variable/bricolage-grotesque` |
| Isi, label, tabel, formulir | **Atkinson Hyperlegible** | 400 / 700 | `@fontsource/atkinson-hyperlegible`; dirancang untuk keterbacaan |

Dua huruf yang jelas berbeda: Bricolage punya karakter di judul, Atkinson dibuat untuk dibaca lama. Cadangan bila Bricolage terasa terlalu bergaya: **Instrument Sans** untuk judul, isi tetap Atkinson. Cadangan sistem: `system-ui, sans-serif`.

Skala (rasio 1,25, dasar 16px):

| Gaya | Ukuran / tinggi baris | Pemakaian |
|---|---|---|
| Keterangan | 13 / 18 | Teks bantu, stempel waktu (tidak ada teks isi di bawah 13px) |
| Isi | 16 / 24 | Semua teks bacaan dan kontrol |
| Subjudul | 20 / 28 | Judul panel, nama mentor di daftar |
| Judul halaman | 25 / 32 | Satu per halaman (`h1`) |
| Judul besar | 31 / 38 | Halaman masuk/daftar |

Aturan: panjang baris maksimal 70 karakter (`max-w-prose`); angka rupiah, tanggal, dan jam memakai `font-variant-numeric: tabular-nums`; huruf kapital biasa (sentence case) untuk semua label dan judul; tidak ada label HURUF BESAR; tidak ada satu kata yang diberi warna atau miring di tengah judul.

### 3.3 Spasi, bentuk, bayangan

- **Spasi:** skala 4px: 4, 8, 12, 16, 24, 32, 48, 64. Isi halaman memakai 16 (ponsel) dan 24–32 (desktop).
- **Sudut:** 0 untuk sel jadwal dan sel tabel; 4px untuk lencana dan slot; 8px untuk tombol, input, dan dialog. Tidak ada radius lebih besar.
- **Garis:** 1px Garis buku untuk struktur; 1px Garis kontrol untuk batas kontrol; 2px Merah pena hanya untuk slot terpilih.
- **Bayangan:** tidak ada, kecuali menu avatar dan dialog (`0 8px 24px rgb(52 59 73 / 0.18)`).
- **Lebar isi:** daftar dan tabel hingga 1120px; formulir dan halaman bayar hingga 640px.

### 3.4 Gerak

Gerak yang berjalan sendiri tidak dipakai. Gerak hanya menjawab tindakan pengguna:

| Kebutuhan | Durasi | Perilaku |
|---|---|---|
| Hover, fokus, tekan | 120–200ms | Perubahan warna latar/garis, tanpa menggeser elemen |
| Dialog dan menu buka/tutup | 160ms (tutup lebih cepat dari buka) | Fade; dialog juga naik 4px |
| **Satu momen khas:** centang pena merah digambar saat sesi dikonfirmasi atau pembayaran lunas | 240ms | Goresan centang digambar lewat `stroke-dashoffset`, lalu lencana status berganti |

`prefers-reduced-motion: reduce` mematikan semuanya; perubahan keadaan terjadi seketika. Tidak ada animasi masuk saat gulir, tidak ada kartu yang terangkat saat disorot.

### 3.5 Implementasi token

```css
/* frontend/src/styles/tokens.css */
@import "tailwindcss";
@import "@fontsource-variable/bricolage-grotesque";
@import "@fontsource/atkinson-hyperlegible/400.css";
@import "@fontsource/atkinson-hyperlegible/700.css";

@theme {
  /* 60% */
  --color-kertas: #F5F6F8;
  --color-putih: #FFFFFF;
  --color-garis-buku: #DADDE4;
  /* 30% */
  --color-grafit: #343B49;
  --color-grafit-pudar: #5B6272;
  --color-grafit-terang: #C9CEDA;
  --color-grafit-tinggi: #454E60;
  --color-garis-kontrol: #737A8C;
  /* 10% */
  --color-merah-pena: #C8102E;
  --color-merah-pena-hover: #A50D25;
  --color-merah-muda: #FCE9EC;

  /* fungsional, hanya untuk lencana status */
  --color-status-menunggu: #7A4B00;   --color-status-menunggu-latar: #FFF1CC;
  --color-status-konfirmasi: #343B49; --color-status-konfirmasi-latar: #E7E9EF;
  --color-status-batal: #5B6272;      --color-status-batal-latar: #ECEEF2;
  --color-status-selesai: #176B3F;    --color-status-selesai-latar: #DDF3E6;

  --font-judul: "Bricolage Grotesque Variable", system-ui, sans-serif;
  --font-isi: "Atkinson Hyperlegible", system-ui, sans-serif;

  --radius-kecil: 4px;
  --radius-kontrol: 8px;
}

@layer base {
  html { font-family: var(--font-isi); background: var(--color-kertas); color: var(--color-grafit); }
  h1, h2, h3 { font-family: var(--font-judul); }
  a { color: inherit; }   /* warna tautan ditentukan komponen, bukan gaya global */
  :focus-visible { outline: 3px solid var(--color-grafit); outline-offset: 2px; }
  .di-atas-grafit :focus-visible { outline-color: var(--color-putih); }   /* sidebar, navigasi bawah, panel masuk */
}
@media (prefers-reduced-motion: reduce) { * { animation: none !important; transition: none !important; } }
```

**Semua gaya global elemen (`html`, `a`, `button`, `h1`, dan seterusnya) ditulis di dalam `@layer base`.** Di Tailwind v4, aturan di luar layer mengalahkan semua kelas utilitas. Aturan seperti `a { color: ... }` tanpa layer akan menimpa `text-putih` pada tautan bertampilan tombol dan teks item sidebar, sehingga teks menjadi gelap di atas Merah atau Grafit.

## 4. Komponen

Semua komponen ada di `frontend/src/components/ui/` dan dipakai bersama oleh seluruh anggota. Jangan membuat varian sendiri; usulkan perubahan lewat pull request ke berkas ini.

### 4.1 Tombol

| Varian | Tampilan | Dipakai untuk |
|---|---|---|
| Utama | Latar Merah pena, teks Putih (juga bila dirender sebagai tautan); hover Merah pena (hover) | Aksi terpenting (Cari, Pesan sesi, Bayar). Maksimal dua terlihat bersamaan |
| Sekunder | Latar Putih, border Garis kontrol, teks Grafit | Aksi pendamping (Tolak, Kembali, aksi baris) |
| Merusak | Latar Merah pena, teks Putih, ikon `Trash2` atau sesuai aksi | Hanya tombol konfirmasi di dalam dialog (Batalkan sesi, Hapus jadwal, Nonaktifkan). Pemicunya di halaman memakai Sekunder |
| Teks | Tanpa border, teks Grafit bergaris bawah; hover Merah pena | Aksi ringan dan tautan |

Tinggi minimum 44px, jarak antartombol minimal 8px. Saat proses berjalan: tombol dinonaktifkan, spinner kecil muncul, label tetap; kabar "Memproses" disampaikan ke pembaca layar lewat `aria-live`. Tombol hanya berisi ikon wajib punya `aria-label`. Tidak ada `→` di ujung label. Tombol yang berpindah halaman dirender sebagai tautan oleh komponen `Button` yang sama, sehingga warna dan ukurannya identik dengan tombol biasa.

### 4.2 Field formulir

- Label selalu terlihat di atas kolom (bukan placeholder). Bidang wajib ditandai dengan kata "wajib" di label, bukan hanya tanda bintang.
- Teks bantu di bawah label bila ada format khusus (contoh: "8–16 digit angka").
- Kesalahan muncul **di bawah kolom**, terhubung lewat `aria-describedby`, berupa ikon `TriangleAlert` + teks Merah pena, dan ruangnya sudah disiapkan agar tata letak tidak melompat. Border kolom yang salah menjadi 2px Merah pena.
- Validasi saat kolom kehilangan fokus (`blur`) dan saat kirim. Setelah kirim gagal, **ringkasan kesalahan** muncul di atas formulir (`role="alert"`, menerima fokus), berisi tautan ke tiap kolom yang salah.
- Kolom kata sandi: tombol "Tampilkan"; paste tidak diblokir.
- Kolom uang tidak ada (jumlah selalu dari server, R17).

### 4.3 Lencana status

Warna tidak pernah menjadi satu-satunya penanda: setiap lencana berisi **ikon + teks**.

| Status | Label | Ikon (lucide) | Warna |
|---|---|---|---|
| Booking `MENUNGGU` | Menunggu konfirmasi | `Clock` | amber |
| Booking `DIKONFIRMASI` | Dikonfirmasi | `CircleCheck` | netral |
| Booking `DITOLAK` | Ditolak | `CircleX` | merah |
| Booking `DIBATALKAN` | Dibatalkan | `CircleMinus` | abu |
| Booking `SELESAI` | Selesai | `CheckCheck` | hijau |
| Pembayaran `BELUM_BAYAR` | Belum dibayar | `Wallet` | abu |
| Pembayaran `LUNAS` | Lunas | `BadgeCheck` | hijau |
| Pembayaran `GAGAL` | Gagal, coba lagi | `TriangleAlert` | merah |
| Mentor terverifikasi | Terverifikasi | `ShieldCheck` | netral |
| Absensi `HADIR` / `TIDAK_HADIR` / `IZIN` | Hadir / Tidak hadir / Izin | `UserCheck` / `UserX` / `CalendarOff` | hijau / merah / abu |

Lencana pembayaran hanya ditampilkan bila booking berstatus DIKONFIRMASI atau SELESAI. Untuk MENUNGGU, DITOLAK, dan DIBATALKAN lencana pembayaran tidak muncul, karena memang tidak ada yang dibayar; ini mengurangi bising pada daftar.

Perubahan status yang terjadi tanpa pindah halaman diumumkan lewat `role="status"` dengan kalimat utuh ("Sesi dikonfirmasi"), bukan hanya angka atau warna.

### 4.4 Papan Jadwal (komponen khas)

Menampilkan slot mentor per hari. Dipakai di detail mentor (siswa memilih) dan kelola jadwal (mentor melihat).

```
              Sen 8    Sel 9    Rab 10   Kam 11   Jum 12   Sab 13   Min 14
            ├────────┼────────┼────────┼────────┼────────┼────────┼────────┤
             14.00–             ▒▒▒▒▒▒   (✓)
             15.30              Terisi   Dipilih
             16.00–   16.00–
             17.00    17.00
```

| Keadaan slot | Tampilan | Perilaku |
|---|---|---|
| Tersedia | Putih, garis 1px Garis kontrol, teks jam Grafit | Dapat dipilih; hover: latar `#F0F1F5` |
| Dipilih | Latar Merah muda, garis 2px Merah pena, lingkaran dan centang merah, label "Dipilih" | Memilih slot lain memindahkan pilihan; satu pilihan per waktu |
| Terisi | Latar berpola garis miring Grafit pudar, label "Terisi" | Tidak dapat dipilih |
| Sudah lewat | Teks Grafit pudar, tanpa garis tebal, label "Lewat" | Tidak dapat dipilih |

Implementasi: tiap slot adalah `<button>` dengan `aria-pressed`, nama aksesibel lengkap ("Jumat 11 Desember, 14.00 sampai 15.30, tersedia"); slot Terisi adalah `<button disabled>` dengan label teks, bukan hanya pola. Navigasi dengan Tab; tidak ada aksi yang hanya bisa lewat seret. Di layar sempit, papan berubah menjadi **daftar per hari** dengan tab hari (tanpa gulir horizontal).

### 4.5 Baris daftar (pengganti kartu)

Hasil pencarian mentor, riwayat booking, permintaan masuk, dan kelas memakai **baris** yang dipisah garis Garis buku:

- Kiri, tiga tingkat: nama (subjudul 20/28, misalnya "Fisika SMP"), satu baris keterangan (mentor, tanggal, jam; 13/18 Grafit pudar), dan satu baris biaya atau tarif (16/24 tebal). Kanan: lencana status, lalu aksi.
- Satu baris memuat paling banyak satu tombol Utama (aksi yang menjadi tujuan layar, misalnya "Bayar Rp127.500"). Aksi lain memakai Sekunder, termasuk pemicu aksi merusak seperti "Batalkan sesi"; merah muncul lagi hanya pada konfirmasi di dalam dialog.
- Seluruh baris tidak bisa diklik; yang bisa diklik hanya tautan dan tombol di dalamnya.
- Di ponsel, tiga kolom ditumpuk vertikal; aksi tetap terlihat tanpa gulir di dalam baris.

### 4.6 Komponen lain

| Komponen | Aturan singkat |
|---|---|
| Tabel (admin) | Kepala tabel Grafit dengan teks Putih; garis antarbaris, tanpa zebra; angka rata kanan; di bawah 768px menjadi daftar bertumpuk, bukan gulir horizontal |
| Dialog konfirmasi | Untuk aksi tak terpulihkan (Batalkan sesi, Hapus jadwal, Nonaktifkan user); fokus terkurung dalam dialog, `Esc` menutup, tombol batal selalu ada; judul menyebut akibatnya, tombol konfirmasi memakai varian Merusak dan labelnya menyebut aksinya ("Batalkan sesi"), bukan "OK" |
| Toast | `role="status"`, hilang dalam 5 detik, bisa ditutup; kata kerjanya sama dengan tombol pemicu (bagian 7.2) |
| Rating | Bintang Grafit + teks ("4,8 dari 5"); input memakai grup radio 1–5 yang bisa dioperasikan keyboard |
| Keadaan kosong | Satu kalimat penjelas + satu aksi (bagian 7.3) |
| Pemuatan | Kerangka baris (skeleton) dengan tinggi sama dengan isi akhir agar halaman tidak melompat; teks tersembunyi "Memuat" untuk pembaca layar |
| Menu avatar | Berisi "Akun saya" dan "Keluar"; ditutup dengan `Esc` |

## 5. Tata letak dan navigasi

### 5.1 Kerangka aplikasi

| Lebar layar | Navigasi | Isi |
|---|---|---|
| ≥ 768px | Sidebar Grafit 240px berisi menu peran (aktif: latar Grafit tinggi, teks dan ikon tebal Putih, batang merah 3px di kiri; tidak aktif: teks dan ikon Grafit terang); bilah atas Putih berisi menu avatar saja, karena judul halaman cukup satu kali di `h1` | Satu kolom isi di atas Kertas, maksimal 1120px |
| < 768px | Bilah atas Putih (nama Aksora + avatar) dan **navigasi bawah** Grafit 4 item (ikon + label) | Satu kolom penuh, jarak tepi 16px |

Judul halaman tidak diikuti kalimat pengantar kecuali kalimat itu memuat informasi (jumlah item, batas, tenggat). Semua teks rata kiri. Angka dalam tabel rata kanan. Tidak ada teks isi yang rata tengah (kecuali pesan keadaan kosong yang pendek).

Peta menu (ID dari `GET /me`, lihat `ARCHITECTURE.md` 9.3):

| ID menu | Label | Ikon | Rute |
|---|---|---|---|
| `CARI_MENTOR` | Cari mentor | `Search` | `/siswa/mentor` |
| `BOOKING_SAYA` | Booking saya | `CalendarCheck` | `/siswa/booking` |
| `PEMBAYARAN` | Pembayaran | `Wallet` | `/siswa/pembayaran` |
| `KELAS_SAYA` | Kelas saya | `Users` | `/siswa/kelas` |
| `JADWAL` | Jadwal | `CalendarDays` | `/mentor/jadwal` |
| `PERMINTAAN_BOOKING` | Permintaan | `Inbox` | `/mentor/permintaan` |
| `KELAS` | Kelas | `Users` | `/mentor/kelas` |
| `PROFIL_MENTOR` | Profil | `UserRound` | `/mentor/profil` |
| `VERIFIKASI_MENTOR` | Verifikasi | `ShieldCheck` | `/admin/mentor` |
| `PENGGUNA` | Pengguna | `Users` | `/admin/pengguna` |
| `MAPEL` | Mata pelajaran | `BookOpen` | `/admin/mapel` |
| `LAPORAN` | Laporan | `ChartNoAxesColumn` | `/admin/laporan` |

### 5.2 Sketsa layar utama

Keterangan warna pada sketsa: `[Merah]` = tombol Utama; sidebar dan teks = Grafit; area isi = Kertas/Putih.

**Cari mentor (siswa, desktop)**

```
┌────────────┬──────────────────────────────────────────────────────┐
│ Aksora     │ Cari mentor                              [avatar ▾]  │
│ (sidebar   ├──────────────────────────────────────────────────────┤
│  Grafit)   │ Mata pelajaran [Matematika        ▾]                 │
│ ▌Cari mentor│ Jenjang        [SMA               ▾]  [Merah: Cari]  │
│  Booking   ├──────────────────────────────────────────────────────┤
│  Pembayaran│ 12 mentor ditemukan                                  │
│  Kelas     │ ──────────────────────────────────────────────────── │
│            │ Rina Sari   Terverifikasi         4,8 dari 5 (31)    │
│            │ Matematika SMA, Fisika SMA        Rp85.000 per jam   │
│            │                                   [Lihat jadwal]     │
│            │ ──────────────────────────────────────────────────── │
└────────────┴──────────────────────────────────────────────────────┘
```

**Detail mentor dan pemesanan**

```
 Rina Sari   Terverifikasi        4,8 dari 5 (31 ulasan)
 Bio dua kalimat dari mentor.      Rp85.000 per jam

 Pilih jadwal                             Pekan 8–14 Des 2026  [‹] [›]
 [Papan Jadwal, bagian 4.4]

 Mata pelajaran  [Matematika SMA ▾]
 Biaya sesi      90 menit × Rp85.000 per jam = Rp127.500
 [Merah: Pesan sesi]               (nonaktif sampai slot dipilih)

 Ulasan
 ───────────────────────────────────────────────
 Budi, 5 dari 5, 3 Des 2026  "Penjelasannya runtut."
```

**Booking saya (siswa)**

```
 Booking saya
 ───────────────────────────────────────────────────────────────
 Matematika SMA, Rina Sari                [Dikonfirmasi]
 Jumat, 11 Des 2026, 14.00–15.30          Rp127.500
 Belum dibayar                             [Merah: Bayar Rp127.500]
 ───────────────────────────────────────────────────────────────
 Fisika SMA, Rina Sari                    [Selesai]
 Selasa, 2 Des 2026, 16.00–17.00          Rp85.000  Lunas
 Belum diulas                             [Beri ulasan]
```

**Bayar sesi**

```
 Bayar sesi
 Matematika SMA bersama Rina Sari, Jumat 11 Des, 14.00–15.30

 Rincian     Tarif Rp85.000 per jam × 1,5 jam          Rp127.500
             Total                                      Rp127.500

 Metode      (•) Transfer bank   ( ) E-wallet   ( ) QRIS
 Nama bank        [__________________] wajib
 Nomor rekening   [__________________]   8–16 digit angka
 [Merah: Bayar Rp127.500]                [Kembali]
```

**Permintaan masuk (mentor)**

```
 Permintaan
 ───────────────────────────────────────────────────────────────
 Budi, kelas 11   Matematika SMA           [Menunggu konfirmasi]
 Jumat, 11 Des 2026, 14.00–15.30           [Tolak] [Merah: Konfirmasi]
 ───────────────────────────────────────────────────────────────
 Sesi dikonfirmasi dan lunas               [Catat absensi]
```

**Masuk / daftar**

```
┌─────────────────────────────┬────────────────────────────────┐
│ Panel Grafit, pola kertas   │  Masuk ke Aksora               │
│ berpetak                    │  Email          [____________] │
│                             │  Kata sandi     [____________] │
│  Cari mentor, pilih jadwal, │                 [Tampilkan]    │
│  mulai belajar.   (centang  │  [Merah: Masuk]                │
│                    merah)   │  Belum punya akun? Daftar      │
└─────────────────────────────┴────────────────────────────────┘
```
Di ponsel, panel kiri hilang dan formulir memenuhi layar.

### 5.3 Alokasi 60-30-10 per layar

| Layar | 60% Kertas/Putih | 30% Grafit | 10% Merah pena |
|---|---|---|---|
| Cari mentor | Area isi, baris hasil | Sidebar, judul, teks, label | Tombol Cari, batang menu aktif |
| Detail mentor | Isi, sel Papan Jadwal | Teks, garis hari, nama hari | Slot dipilih, tombol Pesan sesi |
| Booking saya | Baris daftar | Sidebar, teks | Tombol Bayar pada baris yang menunggu pembayaran |
| Bayar sesi | Panel formulir | Teks, rincian | Tombol Bayar, pesan kesalahan bila ada |
| Permintaan (mentor) | Baris daftar | Sidebar, teks | Tombol Konfirmasi |
| Admin (tabel) | Isi tabel | Kepala tabel, sidebar | Batang menu aktif, lencana Ditolak bila ada |
| Masuk / daftar | Panel formulir | Panel kiri | Tombol Masuk, centang |

## 6. Layar per peran

| Peran | Rute | Tujuan layar | Komponen kunci | Pemilik |
|---|---|---|---|---|
| Publik | `/masuk`, `/daftar` | Masuk dan mendaftar (pilih Siswa atau Mentor; Siswa memilih jenjang, sekolah opsional) | Field, ErrorSummary | Raihan |
| Semua | `/akun` | Ubah nama dan kata sandi | Field | Raihan |
| Siswa | `/siswa/mentor` | Cari mentor menurut mapel dan jenjang | Field, baris daftar, lencana Terverifikasi | Naufal |
| Siswa | `/siswa/mentor/:id` | Lihat profil, jadwal, ulasan; memesan sesi | Papan Jadwal, daftar ulasan | Naufal; Apta, Izanaqi, Ilyas (komponen) |
| Siswa | `/siswa/booking` | Riwayat booking, batalkan, menuju bayar/ulasan | Baris daftar, lencana status | Naufal |
| Siswa | `/siswa/booking/:id/bayar` | Memilih metode dan membayar | Field, RadioGroup, toast | Jonatannael |
| Siswa | `/siswa/booking/:id/ulasan` | Memberi rating dan ulasan | Rating, Field | Ilyas |
| Siswa | `/siswa/pembayaran` | Riwayat pembayaran | Tabel/daftar, lencana Lunas | Jonatannael |
| Siswa | `/siswa/kelas` | Kelas yang diikuti | Baris daftar | Jonatannael |
| Mentor | `/mentor/profil` | Mengubah bio, tarif, mapel | Field, daftar mapel | Apta |
| Mentor | `/mentor/jadwal` | Menambah dan menghapus slot | Papan Jadwal, Field tanggal/jam | Izanaqi |
| Mentor | `/mentor/permintaan` | Konfirmasi, tolak, catat absensi | Baris daftar, AbsensiForm | Naufal |
| Mentor | `/mentor/kelas` | Mengelola kelas dan anggota | Baris daftar, Field | Jonatannael |
| Admin | `/admin/mentor` | Verifikasi dan cabut verifikasi mentor | Tabel, lencana | Ilyas |
| Admin | `/admin/pengguna` | Aktif/nonaktifkan pengguna | Tabel, dialog konfirmasi | Ilyas |
| Admin | `/admin/mapel` | Menambah, mengubah, menghapus mapel | Tabel, Field | Ilyas |
| Admin | `/admin/laporan` | Ringkasan platform | Daftar angka berpagar garis | Ilyas |

Laporan admin ditampilkan sebagai **daftar baris berlabel** (total siswa, total mentor, mentor menunggu verifikasi, total booking, booking selesai, total pendapatan) dengan angka rata kanan, bukan deretan kartu angka besar.

## 7. Bahasa antarmuka

### 7.1 Gaya

- Bahasa Indonesia sehari-hari yang sopan; sapaan **"kamu"** untuk semua peran.
- Huruf kapital biasa (kalimat), kata kerja aktif, tanpa basa-basi. Tombol menyebut apa yang terjadi: "Pesan sesi", bukan "Kirim" atau "OK".
- Satu aksi memakai satu nama di seluruh alur: tombol, judul dialog, dan toast memakai kata kerja yang sama.
- Kesalahan menjelaskan apa yang terjadi dan apa yang bisa dilakukan; tidak minta maaf dan tidak samar.
- Format: uang `Rp127.500` (`Intl.NumberFormat("id-ID")`), tanggal `Jumat, 11 Des 2026`, jam `14.00–15.30`, durasi `90 menit`, rating `4,8 dari 5`.

### 7.2 Nama aksi

| Tombol | Toast setelah berhasil |
|---|---|
| Pesan sesi | Sesi dipesan. Menunggu konfirmasi mentor. |
| Konfirmasi | Sesi dikonfirmasi. |
| Tolak | Permintaan ditolak. |
| Batalkan sesi | Sesi dibatalkan. |
| Bayar Rp127.500 | Pembayaran berhasil. Sesi sudah lunas. |
| Catat absensi | Absensi tercatat. Sesi selesai. |
| Kirim ulasan | Ulasan terkirim. |
| Simpan perubahan | Perubahan disimpan. |
| Tambah jadwal | Jadwal ditambahkan. |
| Verifikasi / Cabut verifikasi | Mentor terverifikasi. / Verifikasi dicabut. |

### 7.3 Pesan kesalahan dan keadaan kosong

| Aturan | Pesan |
|---|---|
| R1 email terpakai | Email ini sudah terdaftar. Masuk atau gunakan email lain. |
| R3 tarif | Tarif harus lebih dari Rp0. |
| R3 tarif kosong | Lengkapi tarif dan mata pelajaranmu dulu supaya kamu bisa menambah jadwal. |
| R7 jam terbalik | Jam selesai harus setelah jam mulai, dan durasi minimal 30 menit. |
| R8 bentrok | Jam ini bertabrakan dengan jadwal lain di tanggal yang sama. |
| R10 slot terisi | Slot ini baru saja dipesan orang lain. Pilih slot lain. |
| R10 mentor | Mentor ini belum bisa dipesan. |
| R10 jenjang | Mata pelajaran ini tidak sesuai dengan jenjangmu. |
| R10 waktu | Kamu sudah punya booking di jam yang bertabrakan. |
| R11/R15 lewat | Jadwal ini sudah lewat. |
| R22 mapel | Mata pelajaran ini masih dipakai, jadi tidak bisa dihapus. |
| R15 belum dikonfirmasi | Booking ini belum dikonfirmasi mentor, jadi belum bisa dibayar. |
| R18 rekening | Nomor rekening harus 8–16 digit angka. |
| R18 e-wallet | Nomor HP harus diawali 08 dan terdiri dari 10–13 digit. |
| R20 ulasan | Ulasan hanya bisa dikirim setelah sesi selesai dan kamu hadir. |
| R2 akun nonaktif | Akunmu sedang dinonaktifkan. Hubungi admin. |
| R4 mapel ganda | Mata pelajaran ini sudah kamu ajarkan. |
| R4 mapel terakhir | Kamu sudah terverifikasi, jadi minimal satu mata pelajaran harus tetap kamu ajarkan. |
| R9 jadwal | Jadwal ini pernah dipesan, jadi tidak bisa dihapus. |
| R12 batal | Sesi yang sudah dibayar tidak bisa dibatalkan. |
| R16 lunas | Booking ini sudah dibayar. |
| R19 absensi | Absensi hanya bisa dicatat untuk booking yang sudah dibayar dan belum diabsen. |
| R22 diri sendiri | Kamu tidak bisa menonaktifkan akunmu sendiri. |
| R23 kelas | Siswa ini tidak cocok dengan jenjang kelas atau sudah menjadi anggota. |
| R18 nama bank | Nama bank atau penyedia wajib diisi. |
| 401 | Sesimu habis. Masuk lagi untuk melanjutkan. |
| 403 | Kamu tidak punya akses ke halaman ini. |
| Jaringan | Tidak bisa terhubung ke server. Periksa koneksi, lalu coba lagi. |

| Layar | Keadaan kosong |
|---|---|
| Hasil pencarian | Belum ada mentor yang cocok. Coba ganti mata pelajaran atau jenjang. |
| Booking saya | Kamu belum punya booking. [Cari mentor] |
| Permintaan (mentor) | Belum ada permintaan baru. |
| Jadwal (mentor) | Kamu belum punya jadwal. [Tambah jadwal] |
| Pembayaran | Belum ada pembayaran. |

Setiap pesan kesalahan dari API (`ProblemDetail`) dipetakan ke pesan di atas; bila tidak ada pemetaan, tampilkan `detail` dari server.

## 8. Aksesibilitas dan interaksi

Standar yang dipakai: WCAG 2.2 AA, ditambah batas mutu frontend-design (responsif sampai ponsel, fokus keyboard terlihat, gerak berkurang dihormati, palet selaras).

- **Kontras:** teks isi ≥ 4,5:1, teks besar dan komponen antarmuka ≥ 3:1 (semua token di 3.1 sudah memenuhinya).
- **Fokus:** cincin fokus 3px Grafit (Putih di atas Grafit) dengan jarak 2px pada semua elemen interaktif; tidak pernah dihapus. Elemen lengket (bilah atas, navigasi bawah) tidak boleh menutupi elemen yang sedang fokus (`scroll-padding`).
- **Keyboard:** urutan Tab mengikuti urutan visual; dialog mengurung fokus dan mengembalikannya ke pemicu; tersedia tautan "Lewati ke konten utama".
- **Struktur:** satu `h1` per halaman, urutan judul tidak melompat; landmark `nav`, `main`, `header`.
- **Target sentuh:** minimal 44×44px (WCAG minimal 24px), jarak antartarget 8px; tidak ada aksi yang hanya bisa lewat hover atau seret.
- **Warna bukan satu-satunya penanda:** status, kesalahan, dan slot selalu memakai ikon atau teks. Ini penting karena merah dipakai untuk dua arti (bagian 2.1).
- **Formulir:** label terlihat, kesalahan di dekat kolom, ringkasan kesalahan menerima fokus saat kirim gagal, paste dan pengelola kata sandi tidak diblokir.
- **Gerak:** `prefers-reduced-motion` dihormati (3.4).
- **Pembaruan dinamis:** perubahan status diumumkan dengan `role="status"`; tidak ada banyak wilayah `aria-live` yang saling bersaing.
- **Kestabilan tata letak:** kerangka pemuatan dan ruang pesan kesalahan disiapkan agar halaman tidak bergeser; tidak ada gambar besar.
- **Responsif:** mobile-first; titik uji 375, 768, 1024, 1440px; tanpa gulir horizontal pada isi halaman; `viewport` tidak mematikan zoom.

## 9. Daftar periksa sebelum menyatakan halaman selesai

Setiap anggota memeriksa halamannya sebelum membuka pull request.

- [ ] Hanya memakai token dan komponen dari dokumen ini (tidak ada hex mentah, tidak ada radius baru, tidak ada warna di luar bagian 3.1).
- [ ] **Uji 60-30-10:** menyipitkan mata ke layar, merah hanya terlihat sebagai titik-titik kecil (tombol Utama, slot dipilih, penanda menu, kesalahan); area terang mendominasi; Grafit terbatas pada navigasi, teks, dan kepala tabel.
- [ ] Maksimal dua tombol Utama terlihat bersamaan; pemicu aksi merusak memakai Sekunder dan membuka dialog, tombol konfirmasinya memakai varian Merusak.
- [ ] Kontras diukur pada warna yang tampil di browser (warna terhitung) untuk tombol Utama, tautan bertampilan tombol, item sidebar aktif dan tidak aktif, serta lencana; semuanya minimal 4,5:1.
- [ ] Tidak ada aturan warna global di luar `@layer base`.
- [ ] Judul halaman satu `h1`; semua kontrol punya label terlihat atau `aria-label`.
- [ ] Bisa dioperasikan penuh dengan keyboard; cincin fokus terlihat di semua elemen.
- [ ] Status dan kesalahan memakai ikon atau teks, bukan hanya warna.
- [ ] Tombol yang memicu permintaan ke server dinonaktifkan selama proses dan menampilkan hasilnya (toast atau pesan kesalahan).
- [ ] Ada keadaan pemuatan, kosong, dan gagal untuk setiap daftar.
- [ ] Teks antarmuka mengikuti bagian 7 (nama aksi sama di tombol dan toast; format uang dan tanggal lewat `lib/format.js`).
- [ ] Diuji pada lebar 375, 768, 1024, dan 1440px tanpa gulir horizontal.
- [ ] `prefers-reduced-motion` tidak merusak alur.
- [ ] Tidak ada emoji sebagai ikon; semua ikon dari lucide-react; elemen yang dapat diklik berkursor tangan.

## 10. Cara bekerja dengan skill frontend-design

- **Dokumen ini adalah sumber kebenaran.** Skill frontend-design dipakai untuk keputusan baru yang belum diatur di sini; hasilnya ditambahkan ke dokumen ini.
- **Dua langkah:** (1) susun rencana singkat (warna 4–6 nilai bernama, peran huruf, tata letak dengan sketsa teks, prinsip); (2) tinjau rencana terhadap kebutuhan Aksora dan buang bagian yang terasa seperti bawaan untuk halaman sejenis, baru bangun.
- **Satu tempat berani, sisanya tenang:** Papan Jadwal dan centang pena merah. Sebelum menambah elemen dekoratif, tanyakan apa informasi yang dibawanya.
- **Tulisan adalah bagian desain:** kata-kata antarmuka mengikuti bagian 7 (bahasa pengguna, kata kerja aktif, kesalahan menjelaskan solusi).
- **Kritik diri saat membangun:** periksa tampilan pada ukuran ponsel dan desktop, dan hilangkan satu hiasan sebelum menyerahkan.

## 11. Keputusan yang saya ambil sendiri (bisa diubah)

1. Arah *Pensil dan Pena Merah*; **60% Kertas/Putih, 30% Grafit (`#343B49`), 10% Merah pena (`#C8102E`)**. Porsi 10% merah adalah permintaan; kedua warna lain pilihan saya.
2. Merah dibatasi sebagai tanda (tombol Utama, slot dipilih, kesalahan, centang), tidak sebagai dekorasi.
3. Bricolage Grotesque + Atkinson Hyperlegible; Instrument Sans sebagai cadangan judul.
4. Sapaan "kamu" untuk semua peran.
5. Hanya tema terang; tidak ada mode gelap.
6. Hasil pencarian dan riwayat berbentuk baris berpagar garis, bukan kartu.
7. Satu gerak khas (centang digambar); tidak ada animasi saat gulir.
8. Rute berbahasa Indonesia (`/siswa/booking`, `/mentor/jadwal`, dan seterusnya).
9. Arah visual mengikuti skill frontend-design. Beberapa aturan mutu (target sentuh 44px, maksimal lima item navigasi bawah, ringkasan kesalahan, ikon SVG) berasal dari bacaan atas ui-ux-pro-max dan sengaja dipertahankan; tidak semuanya bagian dari WCAG.
