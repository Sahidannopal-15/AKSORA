import { ApiError } from "../../lib/errors.js";

/**
 * Data tiruan untuk F5 (booking) dan F7 (absensi).
 *
 * Setiap booking membawa ringkasan mapel, mentor, siswa, jadwal, tarif total,
 * status pembayaran, dan absensi bila sudah ada. Dua daftar memfilter data
 * yang sama menurut peran: siswa melihat booking miliknya, mentor melihat
 * permintaan pada jadwalnya.
 */

const ID_SISWA = 1;
const ID_MENTOR = 2;

const daftarBookingMock = [
  {
    id: 101,
    status: "SELESAI",
    mapel: { id: 3, nama: "Matematika", jenjang: "SMA" },
    mentor: { id: 1, nama: "Rina Sari" },
    siswa: { id: 1, nama: "Muhammad Naufal Sahidan" },
    jadwal: {
      id: 9001,
      tanggal: "2026-12-01",
      jamMulai: "14:00",
      jamSelesai: "15:30",
    },
    tarif: 127500,
    pembayaran: { status: "LUNAS" },
    absensi: {
      status: "HADIR",
      catatan: "Tepat waktu, poninya rapi.",
      dicatatPada: "2026-12-01T15:30:00",
    },
  },
  {
    id: 102,
        status: "DIKONFIRMASI",
        mapel: { id: 5, nama: "Fisika", jenjang: "SMP" },
        mentor: { id: 7, nama: "Dimas Pratama" },
    siswa: { id: 1, nama: "Muhammad Naufal Sahidan" },
    jadwal: {
      id: 9002,
      tanggal: "2026-12-11",
      jamMulai: "14:00",
      jamSelesai: "15:30",
    },
    tarif: 90000,
    pembayaran: { status: "BELUM_BAYAR" },
    absensi: null,
  },
  {
    id: 103,
    status: "MENUNGGU",
    mapel: { id: 7, nama: "Bahasa Indonesia", jenjang: "SD" },
    mentor: { id: 3, nama: "Sari Wulandari" },
    siswa: { id: 1, nama: "Muhammad Naufal Sahidan" },
    jadwal: {
      id: 9003,
      tanggal: "2026-12-12",
      jamMulai: "10:00",
      jamSelesai: "11:00",
    },
    tarif: 65000,
    pembayaran: { status: "BELUM_BAYAR" },
    absensi: null,
  },
  {
    id: 104,
    status: "DITOLAK",
    mapel: { id: 10, nama: "Sejarah", jenjang: "SMA" },
    mentor: { id: 4, nama: "Andi Kurnia" },
    siswa: { id: 1, nama: "Muhammad Naufal Sahidan" },
    jadwal: {
      id: 9004,
      tanggal: "2026-12-05",
      jamMulai: "13:00",
      jamSelesai: "14:00",
    },
    tarif: 90000,
    pembayaran: { status: "BELUM_BAYAR" },
    absensi: null,
  },
  {
    id: 105,
    status: "DIBATALKAN",
    mapel: { id: 11, nama: "Ekonomi", jenjang: "SMA" },
    mentor: { id: 5, nama: "Bima Sakti" },
    siswa: { id: 1, nama: "Muhammad Naufal Sahidan" },
    jadwal: {
      id: 9005,
      tanggal: "2026-12-06",
      jamMulai: "11:00",
      jamSelesai: "12:00",
    },
    tarif: 70000,
    pembayaran: { status: "BELUM_BAYAR" },
    absensi: null,
  },
  {
    id: 106,
    status: "DIKONFIRMASI",
    mapel: { id: 12, nama: "Kimia", jenjang: "SMA" },
    mentor: { id: 5, nama: "Bima Sakti" },
    siswa: { id: 1, nama: "Muhammad Naufal Sahidan" },
    jadwal: {
      id: 9006,
      tanggal: "2026-12-15",
      jamMulai: "08:00",
      jamSelesai: "09:00",
    },
    tarif: 70000,
    pembayaran: { status: "LUNAS" },
    absensi: null,
  },
  {
    id: 201,
    status: "DIKONFIRMASI",
    mapel: { id: 3, nama: "Matematika", jenjang: "SMA" },
    mentor: { id: 2, nama: "Dinda Prameswari" },
    siswa: { id: 20, nama: "Budi Santoso" },
    jadwal: {
      id: 9101,
      tanggal: "2026-12-10",
      jamMulai: "09:00",
      jamSelesai: "10:30",
    },
    tarif: 85000,
    pembayaran: { status: "LUNAS" },
    absensi: null,
  },
  {
    id: 202,
    status: "MENUNGGU",
    mapel: { id: 5, nama: "Fisika", jenjang: "SMP" },
    mentor: { id: 2, nama: "Dinda Prameswari" },
    siswa: { id: 21, nama: "Citra Lestari" },
    jadwal: {
      id: 9102,
      tanggal: "2026-12-13",
      jamMulai: "16:00",
      jamSelesai: "17:00",
    },
    tarif: 75000,
    pembayaran: { status: "BELUM_BAYAR" },
    absensi: null,
  },
  {
    id: 203,
    status: "SELESAI",
    mapel: { id: 10, nama: "Sejarah", jenjang: "SMA" },
    mentor: { id: 2, nama: "Dinda Prameswari" },
    siswa: { id: 22, nama: "Dani Pratama" },
    jadwal: {
      id: 9103,
      tanggal: "2026-12-04",
      jamMulai: "10:00",
      jamSelesai: "11:00",
    },
    tarif: 90000,
    pembayaran: { status: "LUNAS" },
    absensi: {
      status: "HADIR",
      catatan: "Selesai tepat waktu.",
      dicatatPada: "2026-12-04T11:00:00",
    },
  },
  {
    id: 204,
    status: "DITOLAK",
    mapel: { id: 8, nama: "Bahasa Indonesia", jenjang: "SMP" },
    mentor: { id: 2, nama: "Dinda Prameswari" },
    siswa: { id: 23, nama: "Eka Putri" },
    jadwal: {
      id: 9104,
      tanggal: "2026-12-07",
      jamMulai: "09:00",
      jamSelesai: "10:00",
    },
    tarif: 65000,
    pembayaran: { status: "BELUM_BAYAR" },
    absensi: null,
  },
  {
    id: 205,
    status: "DIBATALKAN",
    mapel: { id: 12, nama: "Kimia", jenjang: "SMA" },
    mentor: { id: 2, nama: "Dinda Prameswari" },
    siswa: { id: 24, nama: "Fandi Haryanto" },
    jadwal: {
      id: 9105,
      tanggal: "2026-12-08",
      jamMulai: "13:00",
      jamSelesai: "14:00",
    },
    tarif: 70000,
    pembayaran: { status: "BELUM_BAYAR" },
    absensi: null,
  },
];

function temukanBooking(id) {
  const booking = daftarBookingMock.find(
    (item) => String(item.id) === String(id),
  );

  if (!booking) {
    throw new ApiError(404, "Tidak ditemukan", "Booking tidak ditemukan.");
  }

  return booking;
}

export function daftarBookingSayaMock() {
  return daftarBookingMock
    .filter((booking) => booking.siswa.id === ID_SISWA)
    .map((booking) => structuredClone(booking));
}

export function daftarPermintaanMock() {
  return daftarBookingMock
    .filter((booking) => booking.mentor.id === ID_MENTOR)
    .map((booking) => structuredClone(booking));
}

export function konfirmasiMock(id) {
  const booking = temukanBooking(id);

  if (booking.status !== "MENUNGGU") {
    throw new ApiError(422, "Aturan bisnis", "Permintaan ini sudah bukan status MENUNGGU.");
  }

  booking.status = "DIKONFIRMASI";
  return structuredClone(booking);
}

export function tolakMock(id) {
  const booking = temukanBooking(id);

  if (booking.status !== "MENUNGGU") {
    throw new ApiError(422, "Aturan bisnis", "Permintaan ini sudah bukan status MENUNGGU.");
  }

  booking.status = "DITOLAK";
  return structuredClone(booking);
}

export function batalMock(id) {
  const booking = temukanBooking(id);
  const lunas = booking.pembayaran?.status === "LUNAS";

  if (booking.status === "MENUNGGU") {
    booking.status = "DIBATALKAN";
    return structuredClone(booking);
  }

  if (booking.status === "DIKONFIRMASI" && !lunas) {
    booking.status = "DIBATALKAN";
    return structuredClone(booking);
  }

  throw new ApiError(
      422,
      "Aturan bisnis",
      lunas
        ? "Sesi yang sudah dibayar tidak bisa dibatalkan."
        : "Sesi ini sudah tidak bisa dibatalkan.",
    );
}

export function catatAbsensiMock(id, { status, catatan }) {
  const booking = temukanBooking(id);
  const valid = ["HADIR", "TIDAK_HADIR", "IZIN"].includes(status);

  if (!valid) {
    throw new ApiError(422, "Aturan bisnis", "Status absensi tidak valid.");
  }

  if (booking.status !== "DIKONFIRMASI") {
    throw new ApiError(
      422,
      "Aturan bisnis",
      "Absensi hanya bisa dicatat untuk booking yang sudah dikonfirmasi.",
    );
  }

  if (booking.pembayaran?.status !== "LUNAS") {
    throw new ApiError(
      422,
      "Aturan bisnis",
      "Booking ini belum lunas, jadi absensi belum bisa dicatat.",
    );
  }

  if (booking.absensi) {
    throw new ApiError(422, "Aturan bisnis", "Absensi sudah tercatat untuk sesi ini.");
  }

  booking.absensi = {
    status,
    catatan: catatan ?? "",
    dicatatPada: new Date().toISOString(),
  };
  booking.status = "SELESAI";

  return structuredClone(booking);
}

export function buatBookingMock({ jadwalId, mapelId }) {
  if (!jadwalId || !mapelId) {
    throw new ApiError(422, "Aturan bisnis", "Jadwal dan mata pelajaran wajib dipilih.");
  }

  const bookingBaru = {
    id: Math.max(...daftarBookingMock.map((item) => item.id), 300) + 1,
    status: "MENUNGGU",
    mapel: { id: Number(mapelId), nama: "Mata pelajaran", jenjang: "UMUM" },
    mentor: { id: 1, nama: "Mentor" },
    siswa: { id: ID_SISWA, nama: "Muhammad Naufal Sahidan" },
    jadwal: {
      id: Number(jadwalId),
      tanggal: "2026-12-20",
      jamMulai: "14:00",
      jamSelesai: "15:00",
    },
    tarif: 90000,
    pembayaran: null,
    absensi: null,
  };

  daftarBookingMock.unshift(bookingBaru);
  return structuredClone(bookingBaru);
}