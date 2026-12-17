const rupiahFormatter = new Intl.NumberFormat("id-ID", {
  style: "currency",
  currency: "IDR",
  minimumFractionDigits: 0,
  maximumFractionDigits: 0,
});

const dateFormatter = new Intl.DateTimeFormat("id-ID", {
  weekday: "long",
  day: "2-digit",
  month: "short",
  year: "numeric",
});

const timeFormatter = new Intl.DateTimeFormat("id-ID", {
  hour: "2-digit",
  minute: "2-digit",
  hour12: false,
});

const ratingFormatter = new Intl.NumberFormat("id-ID", {
  minimumFractionDigits: 1,
  maximumFractionDigits: 1,
});

function parseDateTime(nilai) {
  if (nilai instanceof Date) return nilai;

  if (typeof nilai === "string" && /^\d{1,2}:\d{2}(:\d{2})?$/.test(nilai)) {
    const [jam, menit] = nilai.split(":").map(Number);
    const date = new Date();
    date.setHours(jam, menit, 0, 0);
    return date;
  }

  const date = new Date(nilai);
  return Number.isNaN(date.getTime()) ? null : date;
}

export function formatRupiah(nilai) {
  if (nilai === null || nilai === undefined || Number.isNaN(Number(nilai))) return "Rp0";
  return rupiahFormatter
    .format(Number(nilai))
    .replace(/\u00A0/g, " ")
    .replace(/^Rp\s+/, "Rp");
}

export function formatTanggal(nilai) {
  const date = parseDateTime(nilai);
  return date ? dateFormatter.format(date) : "";
}

export function formatJam(nilai) {
  const date = parseDateTime(nilai);
  return date ? timeFormatter.format(date) : "";
}

export function formatJamRentang(mulai, selesai) {
  const mulaiTeS = formatJam(mulai);
  const selesaiTeS = formatJam(selesai);
  return mulaiTeS && selesaiTeS ? `${mulaiTeS}–${selesaiTeS}` : "";
}

export function formatDurasi(menit) {
  const total = Number(menit);
  if (!Number.isFinite(total)) return "";
  return `${total} menit`;
}

export function formatRating(nilai, jumlah) {
  if (nilai === null || nilai === undefined || Number.isNaN(Number(nilai))) return "";
  const teks = `${ratingFormatter.format(Number(nilai))} dari 5`;
  return jumlah ? `${teks} (${jumlah})` : teks;
}