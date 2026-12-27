/** Utilitas tanggal "YYYY-MM-DD" tanpa konversi zona waktu. */
export function keIso(date) {
  const dua = (n) => String(n).padStart(2, "0");
  return `${date.getFullYear()}-${dua(date.getMonth() + 1)}-${dua(date.getDate())}`;
}

export function dariIso(iso) {
  const [tahun, bulan, hari] = iso.split("-").map(Number);
  return new Date(tahun, bulan - 1, hari);
}

export function tambahHari(date, jumlah) {
  const hasil = new Date(date);
  hasil.setDate(hasil.getDate() + jumlah);
  return hasil;
}

export function awalPekan(date) {
  return tambahHari(date, -((date.getDay() + 6) % 7));
}
