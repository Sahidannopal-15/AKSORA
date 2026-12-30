import { ApiError } from "../../lib/errors.js";
import { daftarBookingSayaMock } from "./bookingMock.js";

/**
 * Data tiruan untuk F8 (rating dan ulasan).
 */
const daftarRatingMock = [
  {
    id: 501,
    bookingId: 901,
    mentorId: 1,
    skor: 5,
    ulasan: "Penjelasannya runtut dan contoh soalnya mudah diikuti.",
    siswaNama: "Budi Santoso",
    mapelNama: "Matematika",
    mapelJenjang: "SMA",
    dibuatPada: "2026-12-03T16:00:00",
  },
  {
    id: 502,
    bookingId: 902,
    mentorId: 1,
    skor: 5,
    ulasan: "Sabar menjawab pertanyaan sampai benar-benar paham konsepnya.",
    siswaNama: "Citra Lestari",
    mapelNama: "Fisika",
    mapelJenjang: "SMA",
    dibuatPada: "2026-11-28T15:30:00",
  },
  {
    id: 503,
    bookingId: 903,
    mentorId: 2,
    skor: 4,
    ulasan: "Latihan aljabarnya sangat membantu persiapan ulangan.",
    siswaNama: "Dani Pratama",
    mapelNama: "Matematika",
    mapelJenjang: "SMP",
    dibuatPada: "2026-12-02T17:00:00",
  },
  {
    id: 504,
    bookingId: 904,
    mentorId: 4,
    skor: 5,
    ulasan: "Pembahasan soal tuntas sampai langkah terakhir.",
    siswaNama: "Eka Putri",
    mapelNama: "Sejarah",
    mapelJenjang: "SMA",
    dibuatPada: "2026-12-04T14:00:00",
  },
];

export function daftarUlasanMentorMock(mentorId) {
  return daftarRatingMock
    .filter((item) => String(item.mentorId) === String(mentorId))
    .map((item) => structuredClone(item));
}

export function ambilBookingUntukUlasanMock(bookingId) {
  const daftar = daftarBookingSayaMock();
  const booking = daftar.find((item) => String(item.id) === String(bookingId));
  if (!booking) {
    throw new ApiError(404, "Data tidak ditemukan", "Booking tidak ditemukan.");
  }
  return booking;
}

export function beriRatingMock(bookingId, { skor, ulasan }) {
  const booking = ambilBookingUntukUlasanMock(bookingId);
  const nilai = Number(skor);

  if (!Number.isInteger(nilai) || nilai < 1 || nilai > 5) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Skor rating harus antara 1 sampai 5.",
    );
  }

  if (booking.status !== "SELESAI" || booking.absensi?.status !== "HADIR") {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Ulasan hanya bisa dikirim setelah sesi selesai dan kamu hadir.",
    );
  }

  const sudahAda = daftarRatingMock.some(
    (item) => String(item.bookingId) === String(bookingId),
  );
  if (sudahAda) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Ulasan untuk sesi ini sudah pernah dikirim.",
    );
  }

  const baru = {
    id: Math.max(...daftarRatingMock.map((item) => item.id), 500) + 1,
    bookingId: Number(bookingId),
    mentorId: booking.mentor?.id ?? 1,
    skor: nilai,
    ulasan: (ulasan ?? "").trim(),
    siswaNama: booking.siswa?.nama ?? "Siswa",
    mapelNama: booking.mapel?.nama ?? "Mata pelajaran",
    mapelJenjang: booking.mapel?.jenjang ?? "UMUM",
    dibuatPada: new Date().toISOString(),
  };

  daftarRatingMock.unshift(baru);
  return structuredClone(baru);
}
