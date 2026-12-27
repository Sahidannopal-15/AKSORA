/** Data tiruan F4; slot dibuat relatif terhadap hari ini agar selalu terlihat. */
import { keIso, tambahHari } from "../../features/jadwal/tanggal.js";

function slot(id, hari, jamMulai, jamSelesai, status = "TERSEDIA") {
  return {
    id,
    tanggal: keIso(tambahHari(new Date(), hari)),
    jamMulai,
    jamSelesai,
    durasiMenit: menit(jamSelesai) - menit(jamMulai),
    status,
    lewat: false,
  };
}

function menit(jam) {
  const [j, m] = jam.split(":").map(Number);
  return j * 60 + m;
}

let data = [
  slot(1, 1, "14:00", "15:30"),
  slot(2, 1, "16:00", "17:00"),
  slot(3, 2, "14:00", "15:00", "DIPESAN"),
];
let idBerikut = 4;

export function daftar() {
  return data.map((item) => ({ ...item }));
}

export function tambah({ tanggal, jamMulai, jamSelesai }, ApiError) {
  const bentrok = data.some(
    (s) => s.tanggal === tanggal && menit(jamMulai) < menit(s.jamSelesai) && menit(s.jamMulai) < menit(jamSelesai),
  );
  if (bentrok) {
    throw new ApiError(422, "Aturan", "Jam ini bertabrakan dengan jadwal lain di tanggal yang sama.");
  }
  const baru = {
    id: idBerikut++,
    tanggal,
    jamMulai,
    jamSelesai,
    durasiMenit: menit(jamSelesai) - menit(jamMulai),
    status: "TERSEDIA",
    lewat: false,
  };
  data = [...data, baru].sort((a, b) => (a.tanggal + a.jamMulai).localeCompare(b.tanggal + b.jamMulai));
  return baru;
}

export function hapus(id) {
  data = data.filter((item) => item.id !== id);
}
