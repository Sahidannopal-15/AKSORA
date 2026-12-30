import { useRef, useState } from "react";
import { BookOpen, TriangleAlert } from "lucide-react";

import {
  daftarMapelAdmin,
  hapusMapelAdmin,
  tambahMapelAdmin,
  ubahMapelAdmin,
} from "../../api/admin.js";
import { Button } from "../../components/ui/Button.jsx";
import { Dialog } from "../../components/ui/Dialog.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { Toast } from "../../components/ui/Toast.jsx";
import { useAsync } from "../../lib/useAsync.js";

const PILIHAN_JENJANG = [
  { value: "SD", label: "SD" },
  { value: "SMP", label: "SMP" },
  { value: "SMA", label: "SMA" },
  { value: "UMUM", label: "Umum" },
];

function pesanError(error) {
  return (
    error?.detail ??
    error?.message ??
    "Tidak bisa memproses data mata pelajaran. Periksa koneksi, lalu coba lagi."
  );
}

/**
 * Halaman pengelolaan katalog mata pelajaran oleh admin (F9, /admin/mapel).
 */
export function HalamanMapelAdmin() {
  const {
    data: daftarMapel,
    error,
    loading,
    reload,
  } = useAsync(daftarMapelAdmin, []);

  const ringkasanRef = useRef(null);
  const [editTarget, setEditTarget] = useState(null);
  const [nama, setNama] = useState("");
  const [jenjang, setJenjang] = useState("");
  const [fieldErrors, setFieldErrors] = useState({});
  const [summaryItems, setSummaryItems] = useState([]);
  const [menyimpan, setMenyimpan] = useState(false);

  const [targetHapus, setTargetHapus] = useState(null);
  const [hapusId, setHapusId] = useState(null);

  const [toast, setToast] = useState("");
  const [toastError, setToastError] = useState(false);

  function fokusRingkasan() {
    window.setTimeout(() => {
      const elemen = ringkasanRef.current?.querySelector('[role="alert"]');
      if (elemen instanceof HTMLElement) elemen.focus();
    }, 0);
  }

  function resetForm() {
    setEditTarget(null);
    setNama("");
    setJenjang("");
    setFieldErrors({});
    setSummaryItems([]);
  }

  function mulaiUbah(mapel) {
    setEditTarget(mapel);
    setNama(mapel.nama);
    setJenjang(mapel.jenjang);
    setFieldErrors({});
    setSummaryItems([]);
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function validasiNama(nilai) {
    const bersih = nilai.trim();
    if (!bersih) return "Nama mata pelajaran wajib diisi.";
    if (bersih.length > 120) return "Nama mata pelajaran maksimal 120 karakter.";
    return "";
  }

  function validasiJenjang(nilai) {
    if (!nilai) return "Jenjang mata pelajaran wajib dipilih.";
    return "";
  }

  async function handleSimpan(event) {
    event.preventDefault();
    if (menyimpan) return;

    const galatNama = validasiNama(nama);
    const galatJenjang = validasiJenjang(jenjang);
    const ringkasan = [];

    if (galatNama) {
      ringkasan.push({ field: "nama-mapel", message: galatNama });
    }
    if (galatJenjang) {
      ringkasan.push({ field: "jenjang-mapel", message: galatJenjang });
    }

    setFieldErrors({ nama: galatNama, jenjang: galatJenjang });
    if (ringkasan.length > 0) {
      setSummaryItems(ringkasan);
      fokusRingkasan();
      return;
    }

    setMenyimpan(true);
    setSummaryItems([]);

    try {
      if (editTarget) {
        await ubahMapelAdmin(editTarget.id, { nama, jenjang });
        setToast("Perubahan disimpan.");
      } else {
        await tambahMapelAdmin({ nama, jenjang });
        setToast("Mata pelajaran ditambahkan.");
      }
      setToastError(false);
      resetForm();
      await reload();
    } catch (err) {
      const apiErrors = err?.errors ?? {};
      setFieldErrors({
        nama: apiErrors.nama ?? "",
        jenjang: apiErrors.jenjang ?? "",
      });
      setSummaryItems([{ message: pesanError(err) }]);
      fokusRingkasan();
    } finally {
      setMenyimpan(false);
    }
  }

  async function konfirmasiHapus() {
    if (!targetHapus || hapusId) return;
    const id = targetHapus.id;
    setTargetHapus(null);
    setHapusId(id);

    try {
      await hapusMapelAdmin(id);
      if (editTarget?.id === id) {
        resetForm();
      }
      setToast("Mata pelajaran dihapus.");
      setToastError(false);
      await reload();
    } catch (err) {
      setToast(pesanError(err));
      setToastError(true);
    } finally {
      setHapusId(null);
    }
  }

  return (
    <section className="mx-auto max-w-[1120px]">
      <h1 className="font-judul text-[25px] leading-8 text-grafit">
        Mata pelajaran
      </h1>

      <form
        onSubmit={handleSimpan}
        noValidate
        className="mt-6 max-w-[640px] rounded-kontrol border border-garis-buku bg-putih p-6"
      >
        <h2 className="font-judul text-xl text-grafit">
          {editTarget ? "Ubah mata pelajaran" : "Tambah mata pelajaran"}
        </h2>

        <div ref={ringkasanRef} className="mt-4">
          <ErrorSummary
            title="Tidak bisa menyimpan mata pelajaran"
            items={summaryItems}
          />
        </div>

        <div className="grid gap-4 sm:grid-cols-2">
          <Field
            id="nama-mapel"
            label="Nama mata pelajaran"
            value={nama}
            onChange={(event) => {
              setNama(event.target.value);
              if (fieldErrors.nama) {
                setFieldErrors((lama) => ({
                  ...lama,
                  nama: validasiNama(event.target.value),
                }));
              }
            }}
            onBlur={(event) => {
              setFieldErrors((lama) => ({
                ...lama,
                nama: validasiNama(event.target.value),
              }));
            }}
            error={fieldErrors.nama}
            required
            disabled={menyimpan}
          />

          <Field
            id="jenjang-mapel"
            as="select"
            label="Jenjang"
            placeholder="Pilih jenjang"
            value={jenjang}
            onChange={(event) => {
              setJenjang(event.target.value);
              setFieldErrors((lama) => ({
                ...lama,
                jenjang: validasiJenjang(event.target.value),
              }));
            }}
            onBlur={(event) => {
              setFieldErrors((lama) => ({
                ...lama,
                jenjang: validasiJenjang(event.target.value),
              }));
            }}
            options={PILIHAN_JENJANG}
            error={fieldErrors.jenjang}
            required
            disabled={menyimpan}
          />
        </div>

        <div className="mt-2 flex flex-wrap items-center gap-2">
          <Button type="submit" variant="utama" isLoading={menyimpan}>
            {editTarget ? "Simpan perubahan" : "Tambah mata pelajaran"}
          </Button>
          {editTarget && (
            <Button
              variant="sekunder"
              onClick={resetForm}
              disabled={menyimpan}
            >
              Batal
            </Button>
          )}
        </div>
      </form>

      <div className="mt-8">
        {loading ? (
          <div className="border-y border-garis-buku">
            <Skeleton
              className="h-56 w-full rounded-none"
              label="Memuat daftar mata pelajaran"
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
                  Daftar mata pelajaran gagal dimuat
                </h2>
                <p className="mt-1 text-sm text-grafit">{pesanError(error)}</p>
                <Button variant="sekunder" className="mt-3" onClick={reload}>
                  Coba lagi
                </Button>
              </div>
            </div>
          </div>
        ) : !daftarMapel || daftarMapel.length === 0 ? (
          <div className="border-y border-garis-buku">
            <EmptyState
              icon={BookOpen}
              title="Belum ada mata pelajaran"
              description="Tambahkan mata pelajaran menggunakan formulir di atas."
            />
          </div>
        ) : (
          <>
            <div className="hidden border border-garis-buku bg-putih md:block">
              <table className="w-full border-collapse text-left">
                <thead className="bg-grafit text-putih">
                  <tr>
                    <th scope="col" className="px-4 py-3 text-sm font-semibold">
                      Mata pelajaran
                    </th>
                    <th scope="col" className="px-4 py-3 text-sm font-semibold">
                      Jenjang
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
                  {daftarMapel.map((mapel) => (
                    <tr key={mapel.id}>
                      <td className="px-4 py-3 align-middle text-base font-bold text-grafit">
                        {mapel.nama}
                      </td>
                      <td className="px-4 py-3 align-middle text-sm text-grafit">
                        {mapel.jenjang}
                      </td>
                      <td className="px-4 py-3 text-right align-middle">
                        <div className="inline-flex flex-wrap justify-end gap-2">
                          <Button
                            variant="sekunder"
                            onClick={() => mulaiUbah(mapel)}
                            disabled={Boolean(hapusId)}
                          >
                            Ubah
                          </Button>
                          <Button
                            variant="sekunder"
                            onClick={() => setTargetHapus(mapel)}
                            disabled={Boolean(hapusId)}
                            isLoading={hapusId === mapel.id}
                          >
                            Hapus
                          </Button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <ul className="divide-y divide-garis-buku border-y border-garis-buku md:hidden">
              {daftarMapel.map((mapel) => (
                <li key={mapel.id} className="py-4">
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <h2 className="font-judul text-[20px] leading-7 text-grafit">
                        {mapel.nama}
                      </h2>
                      <p className="text-sm text-grafit-pudar">
                        Jenjang {mapel.jenjang}
                      </p>
                    </div>
                  </div>
                  <div className="mt-3 flex flex-wrap gap-2">
                    <Button
                      variant="sekunder"
                      onClick={() => mulaiUbah(mapel)}
                      disabled={Boolean(hapusId)}
                    >
                      Ubah
                    </Button>
                    <Button
                      variant="sekunder"
                      onClick={() => setTargetHapus(mapel)}
                      disabled={Boolean(hapusId)}
                      isLoading={hapusId === mapel.id}
                    >
                      Hapus
                    </Button>
                  </div>
                </li>
              ))}
            </ul>
          </>
        )}
      </div>

      <Dialog
        open={Boolean(targetHapus)}
        title="Hapus mata pelajaran?"
        description={
          targetHapus
            ? `Mata pelajaran ${targetHapus.nama} (${targetHapus.jenjang}) akan dihapus permanen bila belum dipakai mentor maupun booking.`
            : undefined
        }
        confirmLabel="Hapus mata pelajaran"
        cancelLabel="Batal"
        variant="merusak"
        onConfirm={konfirmasiHapus}
        onClose={() => {
          if (!hapusId) setTargetHapus(null);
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
