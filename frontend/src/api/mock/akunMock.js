/**
 * Akun tiruan untuk lingkungan tanpa login (F3).
 *
 * Default adalah Siswa dengan menu sesuai ARCHITECTURE.md bagian 9.3.
 * Bila URL memakai ?peran=MENTOR, peran dan menu dipertukarkan oleh MENTOR.
 * Parameter lain tidak dipercaya; nilai selain MENTOR tetap Siswa.
 */

const MENU_SISWA = ["CARI_MENTOR", "BOOKING_SAYA", "PEMBAYARAN", "KELAS_SAYA"];

const MENU_MENTOR = ["JADWAL", "PERMINTAAN_BOOKING", "KELAS", "PROFIL_MENTOR"];

const AKUN = {
  SISWA: {
    id: 1,
    nama: "Muhammad Naufal Sahidan",
    email: "naufal@example.test",
    role: "SISWA",
    menu: MENU_SISWA,
  },
  MENTOR: {
    id: 2,
    nama: "Dinda Prameswari",
    email: "dinda@example.test",
    role: "MENTOR",
    menu: MENU_MENTOR,
  },
};

export function getUserMock(search = "") {
  const peran = new URLSearchParams(search).get("peran");
  const role = peran === "MENTOR" ? "MENTOR" : "SISWA";
  return { ...AKUN[role] };
}