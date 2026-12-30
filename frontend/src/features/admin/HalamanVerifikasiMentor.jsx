import { useState } from "react";
import { Clock, ShieldCheck, TriangleAlert } from "lucide-react";

import {
  cabutVerifikasiMentorAdmin,
  daftarMentorAdmin,
  verifikasiMentorAdmin,
} from "../../api/admin.js";
import { Badge } from "../../components/ui/Badge.jsx";
import { Button } from "../../components/ui/Button.jsx";
import { Dialog } from "../../components/ui/Dialog.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { Toast } from "../../components/ui/Toast.jsx";
import { formatRupiah } from "../../lib/format.js";
import { useAsync } from "../../lib/useAsync.js";

function pesanError(error) {
  return (
    error?.detail ??
    error?.message ??
    "Tidak bisa memuat data mentor. Periksa koneksi, lalu coba lagi."
  );
}

function ringkasMapel(daftarMapel = []) {
  if (!daftarMapel || daftarMapel.length === 0) {
    return "Belum ada mata pelajaran";
  }
  return daftarMapel.map((m) => `${m.nama} (${m.jenjang})`).join(", ");
}

function LencanaStatusMentor({ mentor }) {
  if (mentor.terverifikasi) {
    return <Badge status="TERVERIFIKASI" />;
  }
  if (!mentor.profilLengkap) {
    return (
      <Badge
        icon={TriangleAlert}
        label="Profil belum lengkap"
        className="bg-status-batal-latar text-status-batal"
      />
    );
  }
  return (
    <Badge
      icon={Clock}
      label="Menunggu verifikasi"
      className="bg-status-menunggu-latar text-status-menunggu"
    />
  );
}

/**
 * Halaman verifikasi dan pencabutan verifikasi mentor oleh admin (F9, /admin/mentor).
 */
export function HalamanVerifikasiMentor() {
  const {
    data: mentors,
    error,
    loading,
    reload,
  } = useAsync(daftarMentorAdmin, []);

  const [processingId, setProcessingId] = useState(null);
  const [targetCabut, setTargetCabut] = useState(null);
  const [toast, setToast] = useState("");
  const [toastError, setToastError] = useState(false);

  async function handleVerifikasi(mentor) {
    if (processingId) return;
    setProcessingId(mentor.id);

    try {
      await verifikasiMentorAdmin(mentor.id);
      setToast("Mentor terverifikasi.");
      setToastError(false);
      await reload();
    } catch (err) {
      setToast(pesanError(err));
      setToastError(true);
    } finally {
      setProcessingId(null);
    }
  }

  async function konfirmasiCabut() {
    if (!targetCabut || processingId) return;
    const id = targetCabut.id;
    setTargetCabut(null);
    setProcessingId(id);

    try {
      await cabutVerifikasiMentorAdmin(id);
      setToast("Verifikasi dicabut.");
      setToastError(false);
      await reload();
    } catch (err) {
      setToast(pesanError(err));
      setToastError(true);
    } finally {
      setProcessingId(null);
    }
  }

  return (
    <section className="mx-auto max-w-[1120px]">
      <h1 className="font-judul text-[25px] leading-8 text-grafit">
        Verifikasi mentor
      </h1>

      <div className="mt-6">
        {loading ? (
          <div className="border-y border-garis-buku">
            <Skeleton
              className="h-56 w-full rounded-none"
              label="Memuat daftar mentor"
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
                  Daftar mentor gagal dimuat
                </h2>
                <p className="mt-1 text-sm text-grafit">{pesanError(error)}</p>
                <Button variant="sekunder" className="mt-3" onClick={reload}>
                  Coba lagi
                </Button>
              </div>
            </div>
          </div>
        ) : !mentors || mentors.length === 0 ? (
          <div className="border-y border-garis-buku">
            <EmptyState
              icon={ShieldCheck}
              title="Belum ada mentor terdaftar"
              description="Mentor yang mendaftar di Aksora akan muncul di halaman ini."
            />
          </div>
        ) : (
          <>
            <div className="hidden border border-garis-buku bg-putih md:block">
              <table className="w-full border-collapse text-left">
                <thead className="bg-grafit text-putih">
                  <tr>
                    <th scope="col" className="px-4 py-3 text-sm font-semibold">
                      Mentor
                    </th>
                    <th scope="col" className="px-4 py-3 text-sm font-semibold">
                      Mata pelajaran
                    </th>
                    <th
                      scope="col"
                      className="px-4 py-3 text-right text-sm font-semibold"
                    >
                      Tarif per jam
                    </th>
                    <th scope="col" className="px-4 py-3 text-sm font-semibold">
                      Status
                    </th>
                    <th
                      scope="col"
                      className="px-4 py-3 text-right text-sm font-semibold"
                    >
                      Aksi
                    </th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-garis-buku">
                  {mentors.map((mentor) => {
                    const sedangProses = processingId === mentor.id;
                    return (
                      <tr key={mentor.id}>
                        <td className="px-4 py-3 align-top">
                          <p className="text-base font-bold text-grafit">
                            {mentor.nama}
                          </p>
                          <p className="text-[13px] leading-[18px] text-grafit-pudar">
                            {mentor.email}
                          </p>
                        </td>
                        <td className="px-4 py-3 align-top text-sm text-grafit">
                          {ringkasMapel(mentor.daftarMapel)}
                        </td>
                        <td className="px-4 py-3 text-right align-top text-sm font-medium text-grafit tabular-nums">
                          {mentor.tarifPerJam
                            ? formatRupiah(mentor.tarifPerJam)
                            : "Belum diisi"}
                        </td>
                        <td className="px-4 py-3 align-top">
                          <LencanaStatusMentor mentor={mentor} />
                        </td>
                        <td className="px-4 py-3 text-right align-top">
                          {mentor.terverifikasi ? (
                            <Button
                              variant="sekunder"
                              onClick={() => setTargetCabut(mentor)}
                              disabled={Boolean(processingId)}
                              isLoading={sedangProses}
                            >
                              Cabut verifikasi
                            </Button>
                          ) : (
                            <Button
                              variant="sekunder"
                              onClick={() => handleVerifikasi(mentor)}
                              disabled={
                                !mentor.profilLengkap || Boolean(processingId)
                              }
                              isLoading={sedangProses}
                            >
                              Verifikasi
                            </Button>
                          )}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>

            <ul className="divide-y divide-garis-buku border-y border-garis-buku md:hidden">
              {mentors.map((mentor) => {
                const sedangProses = processingId === mentor.id;
                return (
                  <li key={mentor.id} className="py-4">
                    <div className="flex flex-wrap items-start justify-between gap-2">
                      <div>
                        <h2 className="font-judul text-[20px] leading-7 text-grafit">
                          {mentor.nama}
                        </h2>
                        <p className="text-[13px] leading-[18px] text-grafit-pudar">
                          {mentor.email}
                        </p>
                      </div>
                      <LencanaStatusMentor mentor={mentor} />
                    </div>

                    <p className="mt-2 text-sm text-grafit">
                      {ringkasMapel(mentor.daftarMapel)}
                    </p>
                    <p className="mt-1 text-base font-bold text-grafit tabular-nums">
                      {mentor.tarifPerJam
                        ? `${formatRupiah(mentor.tarifPerJam)} per jam`
                        : "Tarif belum diisi"}
                    </p>

                    <div className="mt-3">
                      {mentor.terverifikasi ? (
                        <Button
                          variant="sekunder"
                          onClick={() => setTargetCabut(mentor)}
                          disabled={Boolean(processingId)}
                          isLoading={sedangProses}
                        >
                          Cabut verifikasi
                        </Button>
                      ) : (
                        <Button
                          variant="sekunder"
                          onClick={() => handleVerifikasi(mentor)}
                          disabled={
                            !mentor.profilLengkap || Boolean(processingId)
                          }
                          isLoading={sedangProses}
                        >
                          Verifikasi
                        </Button>
                      )}
                    </div>
                  </li>
                );
              })}
            </ul>
          </>
        )}
      </div>

      <Dialog
        open={Boolean(targetCabut)}
        title="Cabut verifikasi mentor?"
        description={
          targetCabut
            ? `Mentor ${targetCabut.nama} tidak lagi muncul pada hasil pencarian siswa sampai diverifikasi kembali.`
            : undefined
        }
        confirmLabel="Cabut verifikasi"
        cancelLabel="Batal"
        variant="merusak"
        onConfirm={konfirmasiCabut}
        onClose={() => {
          if (!processingId) setTargetCabut(null);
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
