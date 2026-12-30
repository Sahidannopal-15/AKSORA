import { ApiError } from "../../lib/errors.js";
import { daftarMapelMock } from "./pencarianMock.js";

/**
 * Data tiruan untuk F9 (administrasi platform).
 */
const daftarMentorAdminMock = [
  {
    id: 11,
    nama: "Nadia Kusuma",
    email: "nadia@aksora.id",
    aktif: true,
    bio: "Pengajar Biologi dan Kimia SMA dengan fokus konsep dasar.",
    tarifPerJam: 80000,
    terverifikasi: false,
    profilLengkap: true,
    daftarMapel: [{ id: 12, nama: "Kimia", jenjang: "SMA" }],
  },
  {
    id: 12,
    nama: "Fajar Hidayat",
    email: "fajar@aksora.id",
    aktif: true,
    bio: "",
    tarifPerJam: null,
    terverifikasi: false,
    profilLengkap: false,
    daftarMapel: [],
  },
  {
    id: 1,
    nama: "Rina Sari",
    email: "rina@aksora.id",
    aktif: true,
    bio: "Guru Matematika dan Fisika selama sembilan tahun.",
    tarifPerJam: 85000,
    terverifikasi: true,
    profilLengkap: true,
    daftarMapel: [
      { id: 3, nama: "Matematika", jenjang: "SMA" },
      { id: 6, nama: "Fisika", jenjang: "SMA" },
    ],
  },
  {
    id: 2,
    nama: "Dimas Pratama",
    email: "dimas@aksora.id",
    aktif: true,
    bio: "Lulusan Teknik Mesin dan aktif mengajar aljabar SMP.",
    tarifPerJam: 75000,
    terverifikasi: true,
    profilLengkap: true,
    daftarMapel: [
      { id: 2, nama: "Matematika", jenjang: "SMP" },
      { id: 5, nama: "Fisika", jenjang: "SMP" },
    ],
  },
];

const daftarPenggunaAdminMock = [
  {
    id: 3,
    nama: "Admin Aksora",
    email: "admin@aksora.id",
    role: "ADMIN",
    aktif: true,
    jenjang: null,
    terverifikasi: null,
  },
  {
    id: 1,
    nama: "Muhammad Naufal Sahidan",
    email: "naufal@aksora.id",
    role: "SISWA",
    aktif: true,
    jenjang: "SMA",
    terverifikasi: null,
  },
  {
    id: 20,
    nama: "Budi Santoso",
    email: "budi@aksora.id",
    role: "SISWA",
    aktif: true,
    jenjang: "SMA",
    terverifikasi: null,
  },
  {
    id: 21,
    nama: "Citra Lestari",
    email: "citra@aksora.id",
    role: "SISWA",
    aktif: false,
    jenjang: "SMP",
    terverifikasi: null,
  },
  {
    id: 101,
    nama: "Rina Sari",
    email: "rina@aksora.id",
    role: "MENTOR",
    aktif: true,
    jenjang: null,
    terverifikasi: true,
  },
  {
    id: 102,
    nama: "Nadia Kusuma",
    email: "nadia@aksora.id",
    role: "MENTOR",
    aktif: true,
    jenjang: null,
    terverifikasi: false,
  },
];

const mapelTerpakaiMock = new Set([2, 3, 5, 6, 7, 10, 11, 12]);
const mapelStoreMock = daftarMapelMock.map((item) => ({ ...item }));

export function daftarMentorAdminMockFn() {
  return daftarMentorAdminMock.map((item) => structuredClone(item));
}

export function verifikasiMentorAdminMock(id) {
  const mentor = daftarMentorAdminMock.find(
    (item) => String(item.id) === String(id),
  );
  if (!mentor) {
    throw new ApiError(404, "Data tidak ditemukan", "Mentor tidak ditemukan.");
  }
  if (!mentor.profilLengkap) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Profil mentor belum lengkap. Tarif dan minimal satu mata pelajaran wajib diisi sebelum verifikasi.",
    );
  }
  mentor.terverifikasi = true;
  return structuredClone(mentor);
}

export function cabutVerifikasiMentorAdminMock(id) {
  const mentor = daftarMentorAdminMock.find(
    (item) => String(item.id) === String(id),
  );
  if (!mentor) {
    throw new ApiError(404, "Data tidak ditemukan", "Mentor tidak ditemukan.");
  }
  mentor.terverifikasi = false;
  return structuredClone(mentor);
}

export function daftarPenggunaAdminMockFn() {
  return daftarPenggunaAdminMock.map((item) => structuredClone(item));
}

export function ubahStatusPenggunaAdminMock(id, aktif) {
  const pengguna = daftarPenggunaAdminMock.find(
    (item) => String(item.id) === String(id),
  );
  if (!pengguna) {
    throw new ApiError(
      404,
      "Data tidak ditemukan",
      "Pengguna tidak ditemukan.",
    );
  }
  if (pengguna.role === "ADMIN" && !aktif) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Kamu tidak bisa menonaktifkan akunmu sendiri.",
    );
  }
  pengguna.aktif = Boolean(aktif);
  return structuredClone(pengguna);
}

export function daftarMapelAdminMockFn() {
  return [...mapelStoreMock]
    .sort(
      (a, b) =>
        a.nama.localeCompare(b.nama, "id-ID") ||
        a.jenjang.localeCompare(b.jenjang),
    )
    .map((item) => structuredClone(item));
}

export function tambahMapelAdminMock({ nama, jenjang }) {
  const namaBersih = (nama ?? "").trim();
  if (!namaBersih || !jenjang) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Nama dan jenjang mata pelajaran wajib diisi.",
    );
  }
  const duplikat = mapelStoreMock.some(
    (item) =>
      item.nama.toLowerCase() === namaBersih.toLowerCase() &&
      item.jenjang === jenjang,
  );
  if (duplikat) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Mata pelajaran dengan nama dan jenjang tersebut sudah ada.",
    );
  }
  const baru = {
    id: Math.max(...mapelStoreMock.map((item) => item.id), 20) + 1,
    nama: namaBersih,
    jenjang,
  };
  mapelStoreMock.push(baru);
  return structuredClone(baru);
}

export function ubahMapelAdminMock(id, { nama, jenjang }) {
  const mapel = mapelStoreMock.find((item) => String(item.id) === String(id));
  if (!mapel) {
    throw new ApiError(
      404,
      "Data tidak ditemukan",
      "Mata pelajaran tidak ditemukan.",
    );
  }
  const namaBersih = (nama ?? "").trim();
  if (!namaBersih || !jenjang) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Nama dan jenjang mata pelajaran wajib diisi.",
    );
  }
  if (mapel.jenjang !== jenjang && mapelTerpakaiMock.has(mapel.id)) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Mata pelajaran ini masih dipakai, jadi jenjangnya tidak bisa diubah.",
    );
  }
  const duplikat = mapelStoreMock.some(
    (item) =>
      item.id !== mapel.id &&
      item.nama.toLowerCase() === namaBersih.toLowerCase() &&
      item.jenjang === jenjang,
  );
  if (duplikat) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Mata pelajaran dengan nama dan jenjang tersebut sudah ada.",
    );
  }
  mapel.nama = namaBersih;
  mapel.jenjang = jenjang;
  return structuredClone(mapel);
}

export function hapusMapelAdminMock(id) {
  const index = mapelStoreMock.findIndex(
    (item) => String(item.id) === String(id),
  );
  if (index === -1) {
    throw new ApiError(
      404,
      "Data tidak ditemukan",
      "Mata pelajaran tidak ditemukan.",
    );
  }
  if (mapelTerpakaiMock.has(mapelStoreMock[index].id)) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Mata pelajaran ini masih dipakai, jadi tidak bisa dihapus.",
    );
  }
  mapelStoreMock.splice(index, 1);
}

export function ambilLaporanAdminMock() {
  const totalMentor = daftarMentorAdminMock.length;
  const mentorMenungguVerifikasi = daftarMentorAdminMock.filter(
    (item) => !item.terverifikasi,
  ).length;
  const totalSiswa = daftarPenggunaAdminMock.filter(
    (item) => item.role === "SISWA",
  ).length;

  return {
    totalSiswa,
    totalMentor,
    mentorMenungguVerifikasi,
    totalBooking: 11,
    bookingSelesai: 2,
    totalPendapatan: 442500,
  };
}
