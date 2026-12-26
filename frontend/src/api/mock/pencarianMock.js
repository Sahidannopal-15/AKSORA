/**
 * Data tiruan untuk F3 (pencarian mentor).
 *
 * Bentuk mengikuti DTO pencarian pada ARCHITECTURE.md bagian 6: setiap mentor
 * membawa daftar mapel beserta jenjangnya, tarif per jam, dan rating yang
 * dihitung dari ulasan (bukan disimpan di Mentor).
 */

export const daftarMapelMock = [
  { id: 1, nama: "Matematika", jenjang: "SD" },
  { id: 2, nama: "Matematika", jenjang: "SMP" },
  { id: 3, nama: "Matematika", jenjang: "SMA" },
  { id: 4, nama: "Matematika", jenjang: "UMUM" },
  { id: 5, nama: "Fisika", jenjang: "SMP" },
  { id: 6, nama: "Fisika", jenjang: "SMA" },
  { id: 7, nama: "Bahasa Indonesia", jenjang: "SD" },
  { id: 8, nama: "Bahasa Indonesia", jenjang: "SMP" },
  { id: 9, nama: "Bahasa Indonesia", jenjang: "SMA" },
  { id: 10, nama: "Sejarah", jenjang: "SMA" },
  { id: 11, nama: "Ekonomi", jenjang: "SMA" },
  { id: 12, nama: "Kimia", jenjang: "SMA" },
];

export const daftarMentorMock = [
  {
    id: 1,
    nama: "Rina Sari",
    bio: "Guru Matematika dan Fisika selama sembilan tahun. Suaranya pelan dan contohnya selalu dimulai dari soal sehari-hari.",
    tarifPerJam: 85000,
    terverifikasi: true,
    ratingRataRata: 4.8,
    jumlahRating: 31,
    daftarMapel: [
      { id: 3, nama: "Matematika", jenjang: "SMA" },
      { id: 6, nama: "Fisika", jenjang: "SMA" },
    ],
  },
  {
    id: 2,
    nama: "Dimas Pratama",
    bio: "Lulusan Teknik Mesin dan aktif mengajar di bimbingan belajar. Cocok untuk siswa yang baru pertama kali memahami aljabar.",
    tarifPerJam: 75000,
    terverifikasi: true,
    ratingRataRata: 4.5,
    jumlahRating: 12,
    daftarMapel: [
      { id: 2, nama: "Matematika", jenjang: "SMP" },
      { id: 5, nama: "Fisika", jenjang: "SMP" },
    ],
  },
  {
    id: 3,
    nama: "Sari Wulandari",
    bio: "Guru Bahasa Indonesia dengan fokus pada menulis struktural dan membaca soal dengan teliti.",
    tarifPerJam: 65000,
    terverifikasi: true,
    ratingRataRata: null,
    jumlahRating: 0,
    daftarMapel: [
      { id: 7, nama: "Bahasa Indonesia", jenjang: "SD" },
      { id: 8, nama: "Bahasa Indonesia", jenjang: "SMP" },
    ],
  },
  {
    id: 4,
    nama: "Andi Kurnia",
    bio: "Mahasiswa pendidikan kimia dan pernah menjadi tutor selama dua tahun. Metodenya santai, tapi soal selalu diselesaikan sampai selesai.",
    tarifPerJam: 90000,
    terverifikasi: true,
    ratingRataRata: 4.9,
    jumlahRating: 48,
    daftarMapel: [
      { id: 3, nama: "Matematika", jenjang: "SMA" },
      { id: 4, nama: "Matematika", jenjang: "UMUM" },
      { id: 10, nama: "Sejarah", jenjang: "SMA" },
    ],
  },
  {
    id: 5,
    nama: "Bima Sakti",
    bio: "Akuntan profesional yang mengajar Ekonomi dan Kimia untuk persiapan ujian sekolah.",
    tarifPerJam: 70000,
    terverifikasi: true,
    ratingRataRata: 4.2,
    jumlahRating: 7,
    daftarMapel: [
      { id: 11, nama: "Ekonomi", jenjang: "SMA" },
      { id: 12, nama: "Kimia", jenjang: "SMA" },
    ],
  },
];

/** Jenjang UMUM cocok dengan semua jenjang lain, sesuai Jenjang.cocokDengan. */
function jenjangCocok(dengan, jenjang) {
  return dengan === jenjang || dengan === "UMUM" || jenjang === "UMUM";
}

export function filterMentor(mentors, { mapelId, jenjang } = {}) {
  return mentors.filter((mentor) =>
    mentor.daftarMapel.some((mapel) => {
      if (mapelId && String(mapel.id) !== String(mapelId)) return false;
      if (!jenjang) return true;
      return jenjangCocok(mapel.jenjang, jenjang);
    }),
  );
}

export function ambilMentorMock(id) {
  return daftarMentorMock.find((mentor) => String(mentor.id) === String(id)) ?? null;
}