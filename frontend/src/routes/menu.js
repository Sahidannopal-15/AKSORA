import {
  BookOpen,
  CalendarCheck,
  CalendarDays,
  ChartNoAxesColumn,
  Inbox,
  Search,
  ShieldCheck,
  UserRound,
  Users,
  Wallet,
} from "lucide-react";

const MENU = {
  CARI_MENTOR: {
    id: "CARI_MENTOR",
    label: "Cari mentor",
    icon: Search,
    path: "/siswa/mentor",
  },
  BOOKING_SAYA: {
    id: "BOOKING_SAYA",
    label: "Booking saya",
    icon: CalendarCheck,
    path: "/siswa/booking",
  },
  PEMBAYARAN: {
    id: "PEMBAYARAN",
    label: "Pembayaran",
    icon: Wallet,
    path: "/siswa/pembayaran",
  },
  KELAS_SAYA: {
    id: "KELAS_SAYA",
    label: "Kelas saya",
    icon: Users,
    path: "/siswa/kelas",
  },
  JADWAL: {
    id: "JADWAL",
    label: "Jadwal",
    icon: CalendarDays,
    path: "/mentor/jadwal",
  },
  PERMINTAAN_BOOKING: {
    id: "PERMINTAAN_BOOKING",
    label: "Permintaan",
    icon: Inbox,
    path: "/mentor/permintaan",
  },
  KELAS: {
    id: "KELAS",
    label: "Kelas",
    icon: Users,
    path: "/mentor/kelas",
  },
  PROFIL_MENTOR: {
    id: "PROFIL_MENTOR",
    label: "Profil",
    icon: UserRound,
    path: "/mentor/profil",
  },
  VERIFIKASI_MENTOR: {
    id: "VERIFIKASI_MENTOR",
    label: "Verifikasi",
    icon: ShieldCheck,
    path: "/admin/mentor",
  },
  PENGGUNA: {
    id: "PENGGUNA",
    label: "Pengguna",
    icon: Users,
    path: "/admin/pengguna",
  },
  MAPEL: {
    id: "MAPEL",
    label: "Mata pelajaran",
    icon: BookOpen,
    path: "/admin/mapel",
  },
  LAPORAN: {
    id: "LAPORAN",
    label: "Laporan",
    icon: ChartNoAxesColumn,
    path: "/admin/laporan",
  },
};

export function getMenuItems(ids = []) {
  return ids.map((id) => MENU[id]).filter(Boolean);
}