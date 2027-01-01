import { useState } from "react";
import { useLocation } from "react-router-dom";
import { Search, TriangleAlert } from "lucide-react";

import { batal, daftarBookingSaya } from "../../api/booking.js";
import { Badge } from "../../components/ui/Badge.jsx";
import { Button } from "../../components/ui/Button.jsx";
import { Dialog } from "../../components/ui/Dialog.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { Toast } from "../../components/ui/Toast.jsx";
import { useAsync } from "../../lib/useAsync.js";
import {
  formatJamRentang,
  formatRupiah,
  formatTanggal,
} from "../../lib/format.js";

function pesanError(error) {
  return (
    error?.detail ??
    error?.message ??
    "Tidak bisa memuat riwayat booking. Periksa koneksi, lalu coba lagi."
  );
}

function BarisBooking({ booking, onMintaBatal, disabledBatal, tombolUtamaAktif }) {
  const lunas = booking.pembayaran?.status === "LUNAS";
  const bisaBatal =
    booking.status === "MENUNGGU" ||
    (booking.status === "DIKONFIRMASI" && !lunas);
  const bisaBayar = booking.status === "DIKONFIRMASI" && !lunas;
  const bisaRating =
    booking.status === "SELESAI" &&
    booking.absensi?.status === "HADIR" &&
    !booking.sudahDiulas;
  const tunjukkanPembayaran =
    (booking.status === "DIKONFIRMASI" || booking.status === "SELESAI") &&
    Boolean(booking.pembayaran);

  return (
    <li className="border-b border-garis-buku py-4 last:border-b-0">
      <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between md:gap-6">
        <div className="min-w-0">
          <h2 className="font-judul text-[20px] leading-7 text-grafit">
            {booking.mapel.nama} {booking.mapel.jenjang}
          </h2>
          <p className="mt-1 text-[13px] leading-[18px] text-grafit-pudar">
            {booking.mentor.nama}
          </p>
          <p className="text-[13px] leading-[18px] text-grafit-pudar">
            {formatTanggal(booking.jadwal.tanggal)},{" "}
            {formatJamRentang(booking.jadwal.jamMulai, booking.jadwal.jamSelesai)}
          </p>
          <p className="mt-1 text-base font-bold leading-6 text-grafit">
            {formatRupiah(booking.tarif)}
          </p>

          {booking.absensi && (
            <div className="mt-2 flex flex-wrap items-center gap-2">
              <Badge status={booking.absensi.status} />
              <span className="text-sm text-grafit-pudar">
                {booking.absensi.catatan || "Tanpa catatan."}
              </span>
            </div>
          )}
        </div>

        <div className="flex flex-col items-start gap-3 md:flex-row md:items-center md:shrink-0">
          <div className="flex flex-wrap items-center gap-2">
            <Badge status={booking.status} />
            {tunjukkanPembayaran && <Badge status={booking.pembayaran.status} />}
          </div>

          <div className="flex flex-wrap items-center gap-2">
            {bisaBayar && (
              <Button
                to={`/siswa/booking/${booking.id}/bayar`}
                variant={tombolUtamaAktif ? "utama" : "sekunder"}
              >
                Bayar {formatRupiah(booking.tarif)}
              </Button>
            )}
            {bisaRating && (
              <Button
                to={`/siswa/booking/${booking.id}/ulasan`}
                variant="sekunder"
              >
                Beri ulasan
              </Button>
            )}
            {booking.sudahDiulas && (
              <span className="text-sm text-grafit-pudar">Sudah diulas</span>
            )}
            {bisaBatal && (
              <Button
                variant="sekunder"
                onClick={() => onMintaBatal(booking)}
                disabled={disabledBatal}
              >
                Batalkan sesi
              </Button>
            )}
          </div>
        </div>
      </div>
    </li>
  );
}

export function HalamanBookingSaya() {
  const location = useLocation();
  const { data: bookings, error, loading, reload } = useAsync(
    daftarBookingSaya,
    [],
  );
  const [targetBatal, setTargetBatal] = useState(null);
  const [processingId, setProcessingId] = useState(null);
  const [toast, setToast] = useState(() => location.state?.toast ?? "");
  const [toastError, setToastError] = useState(false);

  async function konfirmasiBatal() {
    if (!targetBatal || processingId) return;

    const id = targetBatal.id;
    setTargetBatal(null);
    setProcessingId(id);

    try {
      await batal(id);
      setToast("Sesi dibatalkan.");
      setToastError(false);
      await reload();
    } catch (error) {
      setToast(pesanError(error));
      setToastError(true);
    } finally {
      setProcessingId(null);
    }
  }

  return (
    <section className="mx-auto max-w-[1120px]">
      <h1 className="font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">
        Booking saya
      </h1>

      <div className="mt-6">
        {loading ? (
          <div className="border-y border-garis-buku">
            <Skeleton
              className="h-56 w-full rounded-none"
              label="Memuat riwayat booking"
            />
          </div>
        ) : error ? (
          <div
            role="alert"
            className="border border-merah-pena bg-merah-muda p-4"
          >
            <div className="flex items-start gap-2">
              <TriangleAlert
                className="mt-0.5 h-5 w-5 shrink-0 text-merah-pena"
                aria-hidden="true"
              />
              <div className="flex-1">
                <h2 className="text-sm font-semibold text-merah-pena">
                  Riwayat booking gagal dimuat
                </h2>
                <p className="mt-1 text-sm text-grafit">{pesanError(error)}</p>
                <Button
                  variant="sekunder"
                  className="mt-3"
                  onClick={reload}
                >
                  Coba lagi
                </Button>
              </div>
            </div>
          </div>
        ) : !bookings || bookings.length === 0 ? (
          <EmptyState
            icon={Search}
            title="Kamu belum punya booking"
            description="Kamu belum punya booking. Coba cari mentor dulu."
            action={
              <Button to="/siswa/mentor" variant="utama">
                Cari mentor
              </Button>
            }
          />
        ) : (
          <ul className="border-y border-garis-buku">
            {bookings.map((booking) => {
              const idUtama = bookings.find(
                (item) =>
                  item.status === "DIKONFIRMASI" &&
                  item.pembayaran?.status !== "LUNAS",
              )?.id;
              return (
                <BarisBooking
                  key={booking.id}
                  booking={booking}
                  onMintaBatal={setTargetBatal}
                  disabledBatal={processingId === booking.id}
                  tombolUtamaAktif={booking.id === idUtama}
                />
              );
            })}
          </ul>
        )}
      </div>

      <Dialog
        open={Boolean(targetBatal)}
        title="Batalkan sesi?"
        description={
          targetBatal
            ? `Sesi ${targetBatal.mapel.nama} bersama ${targetBatal.mentor.nama} akan dibatalkan. Jadwalnya akan tersedia lagi.`
            : undefined
        }
        confirmLabel="Batalkan sesi"
        cancelLabel="Batal"
        variant="merusak"
        onConfirm={konfirmasiBatal}
        onClose={() => {
          if (!processingId) setTargetBatal(null);
        }}
      />

      <Toast
        message={toast}
        variant={toastError ? "error" : "info"}
        onClose={() => setToast("")}
      />
    </section>
  );
}