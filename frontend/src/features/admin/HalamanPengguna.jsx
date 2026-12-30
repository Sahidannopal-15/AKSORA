import { useState } from "react";
import { TriangleAlert, UserCheck, UserX, Users } from "lucide-react";

import {
  daftarPenggunaAdmin,
  ubahStatusPenggunaAdmin,
} from "../../api/admin.js";
import { useAuth } from "../../auth/useAuth.js";
import { Badge } from "../../components/ui/Badge.jsx";
import { Button } from "../../components/ui/Button.jsx";
import { Dialog } from "../../components/ui/Dialog.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { Toast } from "../../components/ui/Toast.jsx";
import { useAsync } from "../../lib/useAsync.js";

const PILIHAN_PERAN = [
  { value: "SISWA", label: "Siswa" },
  { value: "MENTOR", label: "Mentor" },
  { value: "ADMIN", label: "Admin" },
];

const LABEL_PERAN = {
  SISWA: "Siswa",
  MENTOR: "Mentor",
  ADMIN: "Admin",
};

function pesanError(error) {
  return (
    error?.detail ??
    error?.message ??
    "Tidak bisa memuat daftar pengguna. Periksa koneksi, lalu coba lagi."
  );
}

function LencanaStatusPengguna({ aktif }) {
  if (aktif) {
    return (
      <Badge
        icon={UserCheck}
        label="Aktif"
        className="bg-status-selesai-latar text-status-selesai"
      />
    );
  }
  return (
    <Badge
      icon={UserX}
      label="Nonaktif"
      className="bg-status-batal-latar text-status-batal"
    />
  );
}

/**
 * Halaman pengelolaan status aktif pengguna oleh admin (F9, /admin/pengguna).
 */
export function HalamanPengguna() {
  const { user: akunLogin } = useAuth();
  const {
    data: daftarPengguna,
    error,
    loading,
    reload,
  } = useAsync(daftarPenggunaAdmin, []);

  const [filterPeran, setFilterPeran] = useState("");
  const [targetNonaktif, setTargetNonaktif] = useState(null);
  const [processingId, setProcessingId] = useState(null);
  const [toast, setToast] = useState("");
  const [toastError, setToastError] = useState(false);

  const terfilter = (daftarPengguna ?? []).filter((item) =>
    filterPeran ? item.role === filterPeran : true,
  );

  function apakahDiriSendiri(pengguna) {
    if (!akunLogin) return false;
    if (
      akunLogin.id !== undefined &&
      akunLogin.id !== null &&
      String(akunLogin.id) === String(pengguna.id)
    ) {
      return true;
    }
    return (
      Boolean(akunLogin.email) &&
      akunLogin.email.toLowerCase() === pengguna.email?.toLowerCase()
    );
  }

  async function handleAktifkan(pengguna) {
    if (processingId) return;
    setProcessingId(pengguna.id);

    try {
      await ubahStatusPenggunaAdmin(pengguna.id, true);
      setToast("Pengguna diaktifkan.");
      setToastError(false);
      await reload();
    } catch (err) {
      setToast(pesanError(err));
      setToastError(true);
    } finally {
      setProcessingId(null);
    }
  }

  async function konfirmasiNonaktifkan() {
    if (!targetNonaktif || processingId) return;
    const id = targetNonaktif.id;
    setTargetNonaktif(null);
    setProcessingId(id);

    try {
      await ubahStatusPenggunaAdmin(id, false);
      setToast("Pengguna dinonaktifkan.");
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
      <h1 className="font-judul text-[25px] leading-8 text-grafit">Pengguna</h1>

      <div className="mt-4 max-w-xs">
        <Field
          as="select"
          label="Peran"
          placeholder="Semua peran"
          value={filterPeran}
          onChange={(event) => setFilterPeran(event.target.value)}
          options={PILIHAN_PERAN}
        />
      </div>

      <div className="mt-2">
        {loading ? (
          <div className="border-y border-garis-buku">
            <Skeleton
              className="h-56 w-full rounded-none"
              label="Memuat daftar pengguna"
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
                  Daftar pengguna gagal dimuat
                </h2>
                <p className="mt-1 text-sm text-grafit">{pesanError(error)}</p>
                <Button variant="sekunder" className="mt-3" onClick={reload}>
                  Coba lagi
                </Button>
              </div>
            </div>
          </div>
        ) : terfilter.length === 0 ? (
          <div className="border-y border-garis-buku">
            <EmptyState
              icon={Users}
              title="Tidak ada pengguna yang cocok"
              description="Coba ubah pilihan filter peran untuk melihat pengguna lain."
            />
          </div>
        ) : (
          <>
            <div className="hidden border border-garis-buku bg-putih md:block">
              <table className="w-full border-collapse text-left">
                <thead className="bg-grafit text-putih">
                  <tr>
                    <th scope="col" className="px-4 py-3 text-sm font-semibold">
                      Nama
                    </th>
                    <th scope="col" className="px-4 py-3 text-sm font-semibold">
                      Email
                    </th>
                    <th scope="col" className="px-4 py-3 text-sm font-semibold">
                      Peran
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
                  {terfilter.map((pengguna) => {
                    const diriSendiri = apakahDiriSendiri(pengguna);
                    const sedangProses = processingId === pengguna.id;

                    return (
                      <tr key={pengguna.id}>
                        <td className="px-4 py-3 align-middle text-base font-bold text-grafit">
                          {pengguna.nama}
                        </td>
                        <td className="px-4 py-3 align-middle text-sm text-grafit">
                          {pengguna.email}
                        </td>
                        <td className="px-4 py-3 align-middle text-sm text-grafit">
                          {LABEL_PERAN[pengguna.role] ?? pengguna.role}
                          {pengguna.jenjang ? ` (${pengguna.jenjang})` : ""}
                        </td>
                        <td className="px-4 py-3 align-middle">
                          <LencanaStatusPengguna aktif={pengguna.aktif} />
                        </td>
                        <td className="px-4 py-3 text-right align-middle">
                          {diriSendiri ? (
                            <span className="text-sm text-grafit-pudar">
                              Akun kamu
                            </span>
                          ) : pengguna.aktif ? (
                            <Button
                              variant="sekunder"
                              onClick={() => setTargetNonaktif(pengguna)}
                              disabled={Boolean(processingId)}
                              isLoading={sedangProses}
                            >
                              Nonaktifkan
                            </Button>
                          ) : (
                            <Button
                              variant="sekunder"
                              onClick={() => handleAktifkan(pengguna)}
                              disabled={Boolean(processingId)}
                              isLoading={sedangProses}
                            >
                              Aktifkan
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
              {terfilter.map((pengguna) => {
                const diriSendiri = apakahDiriSendiri(pengguna);
                const sedangProses = processingId === pengguna.id;

                return (
                  <li key={pengguna.id} className="py-4">
                    <div className="flex flex-wrap items-start justify-between gap-2">
                      <div>
                        <h2 className="font-judul text-[20px] leading-7 text-grafit">
                          {pengguna.nama}
                        </h2>
                        <p className="text-[13px] leading-[18px] text-grafit-pudar">
                          {pengguna.email}
                        </p>
                        <p className="mt-1 text-sm text-grafit">
                          {LABEL_PERAN[pengguna.role] ?? pengguna.role}
                          {pengguna.jenjang ? ` (${pengguna.jenjang})` : ""}
                        </p>
                      </div>
                      <LencanaStatusPengguna aktif={pengguna.aktif} />
                    </div>

                    <div className="mt-3">
                      {diriSendiri ? (
                        <span className="text-sm text-grafit-pudar">
                          Akun kamu
                        </span>
                      ) : pengguna.aktif ? (
                        <Button
                          variant="sekunder"
                          onClick={() => setTargetNonaktif(pengguna)}
                          disabled={Boolean(processingId)}
                          isLoading={sedangProses}
                        >
                          Nonaktifkan
                        </Button>
                      ) : (
                        <Button
                          variant="sekunder"
                          onClick={() => handleAktifkan(pengguna)}
                          disabled={Boolean(processingId)}
                          isLoading={sedangProses}
                        >
                          Aktifkan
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
        open={Boolean(targetNonaktif)}
        title="Nonaktifkan pengguna?"
        description={
          targetNonaktif
            ? `Akun ${targetNonaktif.nama} (${targetNonaktif.email}) tidak dapat masuk sampai diaktifkan kembali.`
            : undefined
        }
        confirmLabel="Nonaktifkan"
        cancelLabel="Batal"
        variant="merusak"
        onConfirm={konfirmasiNonaktifkan}
        onClose={() => {
          if (!processingId) setTargetNonaktif(null);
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
