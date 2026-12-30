import { useState } from "react";
import { Inbox, TriangleAlert } from "lucide-react";

import {
  daftarPermintaan,
  konfirmasi,
  tolak,
} from "../../api/booking.js";
import { AbsensiForm } from "../absensi/AbsensiForm.jsx";
import { Badge } from "../../components/ui/Badge.jsx";
import { Button } from "../../components/ui/Button.jsx";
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
    "Tidak bisa memuat permintaan. Periksa koneksi, lalu coba lagi."
  );
}

function BarisPermintaan({
  booking,
  aksiAktif,
  onKonfirmasi,
  onTolak,
  onSelesai,
  onToast,
}) {
  const lunas = booking.pembayaran?.status === "LUNAS";
  const sedangAksi = aksiAktif !== null;
  const sedangKonfirmasi =
    aksiAktif?.id === booking.id && aksiAktif?.aksi === "konfirmasi";
  const sedangTolak =
    aksiAktif?.id === booking.id && aksiAktif?.aksi === "tolak";
  const formAbsensi = booking.status === "DIKONFIRMASI" && lunas;
  const tungguPembayaran = booking.status === "DIKONFIRMASI" && !lunas;
  const tunjukkanPembayaran =
    (booking.status === "DIKONFIRMASI" || booking.status === "SELESAI") &&
    Boolean(booking.pembayaran);

  return (
    <li className="border-b border-garis-buku py-4 last:border-b-0">
      <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between md:gap-6">
        <div className="min-w-0">
          <h2 className="font-judul text-[20px] leading-7 text-grafit">
            {booking.siswa.nama}
          </h2>
          <p className="mt-1 text-[13px] leading-[18px] text-grafit-pudar">
            {booking.mapel.nama} {booking.mapel.jenjang}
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
            {booking.status === "MENUNGGU" && (
              <>
                <Button
                  variant="sekunder"
                  onClick={() => onTolak(booking)}
                  isLoading={sedangTolak}
                  disabled={sedangAksi && !sedangTolak}
                >
                  Tolak
                </Button>
                <Button
                  variant="utama"
                  onClick={() => onKonfirmasi(booking)}
                  isLoading={sedangKonfirmasi}
                  disabled={sedangAksi && !sedangKonfirmasi}
                >
                  Konfirmasi
                </Button>
              </>
            )}

            {tungguPembayaran && (
              <p className="text-sm text-grafit-pudar">
                Menunggu pembayaran siswa. Absensi belum bisa dicatat.
              </p>
            )}
          </div>
        </div>
      </div>

      {formAbsensi && (
        <div className="mt-4">
          <AbsensiForm
            bookingId={booking.id}
            onSelesai={onSelesai}
            onToast={onToast}
          />
        </div>
      )}

      {booking.status === "SELESAI" && !booking.absensi && (
        <p className="mt-3 text-sm text-grafit-pudar">
          Belum ada catatan absensi untuk sesi ini.
        </p>
      )}
    </li>
  );
}

export function HalamanPermintaan() {
  const { data: permintaan, error, loading, reload } = useAsync(
    daftarPermintaan,
    [],
  );
  const [aksiAktif, setAksiAktif] = useState(null);
  const [toast, setToast] = useState("");
  const [toastError, setToastError] = useState(false);

  async function jalankanAksi(booking, aksi) {
    if (aksiAktif) return;

    setAksiAktif({ id: booking.id, aksi });

    try {
      if (aksi === "konfirmasi") {
        await konfirmasi(booking.id);
        setToast("Sesi dikonfirmasi.");
      } else {
        await tolak(booking.id);
        setToast("Permintaan ditolak.");
      }
      setToastError(false);
      await reload();
    } catch (error) {
      setToast(pesanError(error));
      setToastError(true);
    } finally {
      setAksiAktif(null);
    }
  }

  return (
    <section className="mx-auto max-w-[1120px]">
      <h1 className="font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">
        Permintaan
      </h1>

      <div className="mt-6">
        {loading ? (
          <div className="border-y border-garis-buku">
            <Skeleton
              className="h-56 w-full rounded-none"
              label="Memuat permintaan"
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
                  Permintaan gagal dimuat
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
        ) : !permintaan || permintaan.length === 0 ? (
          <EmptyState
            icon={Inbox}
            title="Belum ada permintaan baru"
            description="Belum ada permintaan baru."
          />
        ) : (
          <ul className="border-y border-garis-buku">
            {permintaan.map((booking) => (
              <BarisPermintaan
                key={booking.id}
                booking={booking}
                aksiAktif={aksiAktif}
                onKonfirmasi={(item) => jalankanAksi(item, "konfirmasi")}
                onTolak={(item) => jalankanAksi(item, "tolak")}
                onSelesai={reload}
                onToast={(pesan) => {
                  setToast(pesan);
                  setToastError(false);
                }}
              />
            ))}
          </ul>
        )}
      </div>

      <Toast
        message={toast}
        variant={toastError ? "error" : "info"}
        onClose={() => setToast("")}
      />
    </section>
  );
}