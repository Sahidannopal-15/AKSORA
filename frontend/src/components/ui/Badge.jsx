import {
  BadgeCheck,
  CalendarOff,
  CheckCheck,
  Clock,
  CircleCheck,
  CircleMinus,
  CircleX,
  ShieldCheck,
  TriangleAlert,
  UserCheck,
  UserX,
  Wallet,
} from "lucide-react";

const STATUS = {
  MENUNGGU: {
    label: "Menunggu konfirmasi",
    icon: Clock,
    className: "bg-status-menunggu-latar text-status-menunggu",
  },
  DIKONFIRMASI: {
    label: "Dikonfirmasi",
    icon: CircleCheck,
    className: "bg-status-konfirmasi-latar text-status-konfirmasi",
  },
  DITOLAK: {
    label: "Ditolak",
    icon: CircleX,
    className: "bg-merah-muda text-merah-pena",
  },
  DIBATALKAN: {
    label: "Dibatalkan",
    icon: CircleMinus,
    className: "bg-status-batal-latar text-status-batal",
  },
  SELESAI: {
    label: "Selesai",
    icon: CheckCheck,
    className: "bg-status-selesai-latar text-status-selesai",
  },
  BELUM_BAYAR: {
    label: "Belum dibayar",
    icon: Wallet,
    className: "bg-status-batal-latar text-status-batal",
  },
  LUNAS: {
    label: "Lunas",
    icon: BadgeCheck,
    className: "bg-status-selesai-latar text-status-selesai",
  },
  GAGAL: {
    label: "Gagal, coba lagi",
    icon: TriangleAlert,
    className: "bg-merah-muda text-merah-pena",
  },
  TERVERIFIKASI: {
    label: "Terverifikasi",
    icon: ShieldCheck,
    className: "bg-status-konfirmasi-latar text-status-konfirmasi",
  },
  HADIR: {
    label: "Hadir",
    icon: UserCheck,
    className: "bg-status-selesai-latar text-status-selesai",
  },
  TIDAK_HADIR: {
    label: "Tidak hadir",
    icon: UserX,
    className: "bg-merah-muda text-merah-pena",
  },
  IZIN: {
    label: "Izin",
    icon: CalendarOff,
    className: "bg-status-batal-latar text-status-batal",
  },
};

export function Badge({ status, label, icon: Icon, className = "", children }) {
  const meta = STATUS[String(status).toUpperCase()];
  const IconComponent = meta?.icon ?? Icon;
  const text = label ?? meta?.label ?? children;

  if (!text) return null;

  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-kecil px-2 py-1 text-[13px] font-medium ${
        meta?.className ?? "bg-status-konfirmasi-latar text-status-konfirmasi"
      } ${className}`}
    >
      {IconComponent && (
        <IconComponent className="h-4 w-4 shrink-0" aria-hidden="true" />
      )}
      <span>{text}</span>
    </span>
  );
}