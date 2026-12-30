import { TriangleAlert } from "lucide-react";

import { ambilLaporanAdmin } from "../../api/admin.js";
import { Button } from "../../components/ui/Button.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { formatRupiah } from "../../lib/format.js";
import { useAsync } from "../../lib/useAsync.js";

const angkaFormatter = new Intl.NumberFormat("id-ID");

function formatAngka(nilai) {
  const angka = Number(nilai);
  if (!Number.isFinite(angka)) return "0";
  return angkaFormatter.format(angka);
}

function pesanError(error) {
  return (
    error?.detail ??
    error?.message ??
    "Tidak bisa memuat laporan platform. Periksa koneksi, lalu coba lagi."
  );
}

/**
 * Halaman ringkasan laporan platform admin (F9, /admin/laporan).
 * Sesuai DESIGN.md bagian 6: ditampilkan sebagai daftar baris berlabel
 * dengan angka rata kanan (bukan deretan kartu angka besar).
 */
export function HalamanLaporan() {
  const {
    data: laporan,
    error,
    loading,
    reload,
  } = useAsync(ambilLaporanAdmin, []);

  const barisLaporan = laporan
    ? [
        {
          id: "total-siswa",
          label: "Total siswa",
          keterangan: "Seluruh akun siswa terdaftar di platform",
          nilai: formatAngka(laporan.totalSiswa),
        },
        {
          id: "total-mentor",
          label: "Total mentor",
          keterangan: "Seluruh akun mentor terdaftar di platform",
          nilai: formatAngka(laporan.totalMentor),
        },
        {
          id: "mentor-menunggu",
          label: "Mentor menunggu verifikasi",
          keterangan: "Mentor yang belum diverifikasi admin",
          nilai: formatAngka(laporan.mentorMenungguVerifikasi),
        },
        {
          id: "total-booking",
          label: "Total booking",
          keterangan: "Seluruh pemesanan sesi yang pernah dibuat",
          nilai: formatAngka(laporan.totalBooking),
        },
        {
          id: "booking-selesai",
          label: "Booking selesai",
          keterangan: "Sesi belajar yang telah selesai dan diabsen",
          nilai: formatAngka(laporan.bookingSelesai),
        },
        {
          id: "total-pendapatan",
          label: "Total pendapatan",
          keterangan: "Jumlah seluruh pembayaran sesi berstatus lunas",
          nilai: formatRupiah(laporan.totalPendapatan),
        },
      ]
    : [];

  return (
    <section className="mx-auto max-w-[1120px]">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="font-judul text-[25px] leading-8 text-grafit">
          Laporan platform
        </h1>
        <Button variant="sekunder" onClick={reload} disabled={loading}>
          Muat ulang
        </Button>
      </div>

      <div className="mt-6">
        {loading ? (
          <div className="border-y border-garis-buku">
            <Skeleton
              className="h-64 w-full rounded-none"
              label="Memuat laporan platform"
            />
          </div>
        ) : error ? (
          <div
            role="alert"
            className="rounded-kontrol border border-merah-pena bg-merah-muda p-4"
          >
            <div className="flex items-start gap-2">
              <TriangleAlert
                className="mt-0.5 h-5 w-5 shrink-0 text-merah-pena"
                aria-hidden="true"
              />
              <div className="flex-1">
                <h2 className="text-sm font-semibold text-merah-pena">
                  Laporan platform gagal dimuat
                </h2>
                <p className="mt-1 text-sm text-grafit">{pesanError(error)}</p>
                <Button variant="sekunder" className="mt-3" onClick={reload}>
                  Coba lagi
                </Button>
              </div>
            </div>
          </div>
        ) : (
          <dl className="divide-y divide-garis-buku border-y border-garis-buku bg-putih">
            {barisLaporan.map((baris) => (
              <div
                key={baris.id}
                className="flex items-center justify-between gap-4 px-4 py-4"
              >
                <div className="min-w-0">
                  <dt className="text-base font-bold leading-6 text-grafit">
                    {baris.label}
                  </dt>
                  <dd className="mt-0.5 text-[13px] leading-[18px] text-grafit-pudar">
                    {baris.keterangan}
                  </dd>
                </div>
                <dd className="shrink-0 text-right font-judul text-[20px] font-semibold leading-7 text-grafit tabular-nums">
                  {baris.nilai}
                </dd>
              </div>
            ))}
          </dl>
        )}
      </div>
    </section>
  );
}
