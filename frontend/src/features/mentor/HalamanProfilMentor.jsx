import { useRef, useState } from "react";
import { BookOpen, Clock, TriangleAlert } from "lucide-react";

import {
  ambilProfilMentor,
  hapusMapelMentor,
  tambahMapelMentor,
  ubahProfilMentor,
} from "../../api/mentor.js";
import { ambilDaftarMapel } from "../../api/pencarian.js";
import { Badge } from "../../components/ui/Badge.jsx";
import { Button } from "../../components/ui/Button.jsx";
import { Dialog } from "../../components/ui/Dialog.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { Toast } from "../../components/ui/Toast.jsx";
import { formatRupiah } from "../../lib/format.js";
import { useAsync } from "../../lib/useAsync.js";

function pesanError(error, bawaan) {
  if (!error) return bawaan;
  return error.detail ?? error.message ?? bawaan;
}

function validasiTarif(nilai) {
  const teks = String(nilai ?? "").trim();
  if (!teks) {
    return "Tarif harus lebih dari Rp0.";
  }
  const angka = Number(teks);
  if (!Number.isInteger(angka) || angka < 1) {
    return "Tarif harus lebih dari Rp0.";
  }
  return "";
}

function IsiProfilMentor({
  profilAwal,
  katalogMapel,
  memuatKatalog,
  errorKatalog,
  muatUlangKatalog,
  onToast,
}) {
  const [profil, setProfil] = useState(profilAwal);
  const [bio, setBio] = useState(profilAwal.bio ?? "");
  const [tarifInput, setTarifInput] = useState(
    profilAwal.tarifPerJam != null ? String(profilAwal.tarifPerJam) : "",
  );
  const [errorTarif, setErrorTarif] = useState("");
  const [ringkasanError, setRingkasanError] = useState([]);
  const [menyimpanProfil, setMenyimpanProfil] = useState(false);

  const [mapelDipilih, setMapelDipilih] = useState("");
  const [errorTambahMapel, setErrorTambahMapel] = useState("");
  const [errorHapusMapel, setErrorHapusMapel] = useState("");
  const [menambahMapel, setMenambahMapel] = useState(false);
  const [menghapusMapelId, setMenghapusMapelId] = useState(null);
  const [targetHapusMapel, setTargetHapusMapel] = useState(null);

  const summaryContainerRef = useRef(null);

  const daftarMapelDiajarkan = profil.daftarMapel ?? [];
  const tarifValid = profil.tarifPerJam != null && Number(profil.tarifPerJam) > 0;
  const profilLengkap = tarifValid && daftarMapelDiajarkan.length > 0;

  const pilihanMapelTersedia = (katalogMapel ?? [])
    .filter(
      (item) =>
        !daftarMapelDiajarkan.some(
          (sudah) =>
            String(sudah.id) === String(item.id) ||
            (sudah.nama === item.nama && sudah.jenjang === item.jenjang),
        ),
    )
    .map((item) => ({
      value: String(item.id),
      label: `${item.nama} — ${item.jenjang}`,
    }));

  const pratinjauTarif = validasiTarif(tarifInput)
    ? "Dalam rupiah bulat, misalnya 85000"
    : `Tarif tampil: ${formatRupiah(Number(tarifInput))} per jam`;

  function fokusRingkasanError() {
    window.requestAnimationFrame(() => {
      summaryContainerRef.current?.querySelector("[role='alert']")?.focus();
    });
  }

  async function simpanProfil(event) {
    event.preventDefault();
    const pesanTarif = validasiTarif(tarifInput);
    if (pesanTarif) {
      setErrorTarif(pesanTarif);
      setRingkasanError([{ field: "profil-tarif", message: pesanTarif }]);
      fokusRingkasanError();
      return;
    }

    setErrorTarif("");
    setRingkasanError([]);
    setMenyimpanProfil(true);

    try {
      const terbaru = await ubahProfilMentor({
        bio: bio.trim(),
        tarifPerJam: Number(tarifInput),
      });
      if (terbaru) {
        setProfil(terbaru);
        setBio(terbaru.bio ?? "");
        setTarifInput(
          terbaru.tarifPerJam != null ? String(terbaru.tarifPerJam) : "",
        );
      }
      onToast({ message: "Perubahan disimpan.", variant: "info" });
    } catch (error) {
      const fieldErrors = error?.errors ?? {};
      const items = [];

      if (fieldErrors.tarifPerJam) {
        setErrorTarif(fieldErrors.tarifPerJam);
        items.push({ field: "profil-tarif", message: fieldErrors.tarifPerJam });
      }
      if (fieldErrors.bio) {
        items.push({ field: "profil-bio", message: fieldErrors.bio });
      }
      if (items.length === 0) {
        items.push({
          message: pesanError(
            error,
            "Tidak bisa menyimpan profil. Periksa koneksi, lalu coba lagi.",
          ),
        });
      }

      setRingkasanError(items);
      fokusRingkasanError();
    } finally {
      setMenyimpanProfil(false);
    }
  }

  async function tambahMapel(event) {
    event.preventDefault();
    if (!mapelDipilih) {
      setErrorTambahMapel("Pilih mata pelajaran dulu.");
      return;
    }

    setErrorTambahMapel("");
    setErrorHapusMapel("");
    setMenambahMapel(true);
    try {
      const terbaru = await tambahMapelMentor(mapelDipilih);
      if (terbaru) {
        setProfil(terbaru);
      }
      setMapelDipilih("");
      onToast({ message: "Mata pelajaran ditambahkan.", variant: "info" });
    } catch (error) {
      setErrorTambahMapel(
        pesanError(error, "Tidak bisa menambahkan mata pelajaran. Coba lagi."),
      );
    } finally {
      setMenambahMapel(false);
    }
  }

  async function hapusMapel(mapelId) {
    setErrorHapusMapel("");
    setMenghapusMapelId(mapelId);
    try {
      const terbaru = await hapusMapelMentor(mapelId);
      if (terbaru) {
        setProfil(terbaru);
      }
      onToast({ message: "Mata pelajaran dihapus.", variant: "info" });
    } catch (error) {
      setErrorHapusMapel(
        pesanError(error, "Tidak bisa menghapus mata pelajaran. Coba lagi."),
      );
    } finally {
      setMenghapusMapelId(null);
    }
  }

  return (
    <>
      <div className="flex flex-wrap items-center gap-3">
        <h1 className="font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">
          Profil mentor
        </h1>
        {profil.terverifikasi ? (
          <Badge status="TERVERIFIKASI" />
        ) : (
          <Badge label="Belum terverifikasi" icon={Clock} />
        )}
      </div>

      {!profilLengkap && (
        <p className="mt-4 rounded-kontrol border border-garis-buku bg-putih px-4 py-3 text-sm text-grafit">
          Lengkapi tarif dan mata pelajaranmu dulu supaya kamu bisa menambah
          jadwal.
        </p>
      )}

      <div className="mt-6 border-t border-garis-buku pt-6">
        <h2 className="font-judul text-xl leading-7 text-grafit">
          Bio dan tarif
        </h2>

        <div ref={summaryContainerRef} className="mt-4">
          <ErrorSummary title="Perbaiki data profil" items={ringkasanError} />
        </div>

        <form onSubmit={simpanProfil} noValidate className="space-y-4">
          <Field
            id="profil-bio"
            as="textarea"
            rows={4}
            label="Bio"
            helperText="Ceritakan pengalaman atau cara mengajarmu secara singkat."
            value={bio}
            onChange={(event) => setBio(event.target.value)}
          />

          <Field
            id="profil-tarif"
            type="number"
            inputMode="numeric"
            min="1"
            step="1000"
            required
            label="Tarif per jam (Rp)"
            helperText={pratinjauTarif}
            error={errorTarif}
            value={tarifInput}
            onChange={(event) => {
              setTarifInput(event.target.value);
              if (errorTarif) {
                setErrorTarif(validasiTarif(event.target.value));
              }
            }}
            onBlur={() => setErrorTarif(validasiTarif(tarifInput))}
            controlClassName="tabular-nums"
          />

          <div className="pt-2">
            <Button type="submit" variant="utama" isLoading={menyimpanProfil}>
              Simpan perubahan
            </Button>
          </div>
        </form>
      </div>

      <div className="mt-10 border-t border-garis-buku pt-6">
        <h2 className="font-judul text-xl leading-7 text-grafit">
          Mata pelajaran yang diajarkan
        </h2>

        {errorKatalog ? (
          <div
            role="alert"
            className="mt-4 rounded-kontrol border border-merah-pena bg-merah-muda p-4"
          >
            <div className="flex items-start gap-2">
              <TriangleAlert
                className="mt-0.5 h-5 w-5 shrink-0 text-merah-pena"
                aria-hidden="true"
              />
              <div className="flex-1">
                <p className="text-sm font-medium text-merah-pena">
                  Gagal memuat katalog mata pelajaran
                </p>
                <p className="mt-1 text-sm text-grafit">
                  {pesanError(
                    errorKatalog,
                    "Tidak bisa terhubung ke server. Periksa koneksi, lalu coba lagi.",
                  )}
                </p>
                <Button
                  variant="sekunder"
                  className="mt-3"
                  onClick={muatUlangKatalog}
                >
                  Coba lagi
                </Button>
              </div>
            </div>
          </div>
        ) : (
          <form
            onSubmit={tambahMapel}
            className="mt-4 flex flex-col gap-3 sm:flex-row sm:items-end"
          >
            <Field
              id="mentor-tambah-mapel"
              as="select"
              label="Pilih mata pelajaran"
              placeholder={
                memuatKatalog
                  ? "Memuat mata pelajaran..."
                  : pilihanMapelTersedia.length > 0
                    ? "Pilih mata pelajaran"
                    : "Semua mata pelajaran sudah diajarkan"
              }
              value={mapelDipilih}
              onChange={(event) => {
                setMapelDipilih(event.target.value);
                if (errorTambahMapel) setErrorTambahMapel("");
              }}
              options={pilihanMapelTersedia}
              error={errorTambahMapel}
              disabled={
                memuatKatalog ||
                pilihanMapelTersedia.length === 0 ||
                menambahMapel ||
                menghapusMapelId !== null
              }
              className="flex-1"
            />
            <Button
              type="submit"
              variant="sekunder"
              isLoading={menambahMapel}
              disabled={
                memuatKatalog ||
                pilihanMapelTersedia.length === 0 ||
                menghapusMapelId !== null
              }
              className="sm:mb-5"
            >
              Tambah mata pelajaran
            </Button>
          </form>
        )}

        {errorHapusMapel && (
          <div
            role="alert"
            className="mt-4 flex items-start gap-2 rounded-kontrol border border-merah-pena bg-merah-muda px-4 py-3 text-sm text-merah-pena"
          >
            <TriangleAlert
              className="mt-0.5 h-4 w-4 shrink-0"
              aria-hidden="true"
            />
            <span>{errorHapusMapel}</span>
          </div>
        )}

        <div className="mt-4">
          {daftarMapelDiajarkan.length === 0 ? (
            <EmptyState
              icon={BookOpen}
              title="Belum ada mata pelajaran"
              description="Tambahkan minimal satu mata pelajaran agar profilmu lengkap dan bisa diverifikasi."
            />
          ) : (
            <ul className="divide-y divide-garis-buku border-y border-garis-buku">
              {daftarMapelDiajarkan.map((mapel) => (
                <li
                  key={mapel.id}
                  className="flex items-center justify-between gap-4 py-3"
                >
                  <div className="min-w-0">
                    <p className="text-base font-medium text-grafit">
                      {mapel.nama}
                    </p>
                    <p className="text-[13px] leading-[18px] text-grafit-pudar">
                      Jenjang {mapel.jenjang}
                    </p>
                  </div>
                  <Button
                    variant="sekunder"
                    aria-label={`Hapus ${mapel.nama} ${mapel.jenjang}`}
                    isLoading={menghapusMapelId === mapel.id}
                    disabled={menghapusMapelId !== null || menambahMapel}
                    onClick={() => setTargetHapusMapel(mapel)}
                  >
                    Hapus
                  </Button>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>

      <Dialog
        open={Boolean(targetHapusMapel)}
        title="Hapus mata pelajaran?"
        description={
          targetHapusMapel
            ? `Mata pelajaran ${targetHapusMapel.nama} (${targetHapusMapel.jenjang}) akan dihapus dari profilmu.`
            : undefined
        }
        confirmLabel="Hapus"
        cancelLabel="Batal"
        variant="merusak"
        onConfirm={() => {
          const mapelId = targetHapusMapel?.id;
          setTargetHapusMapel(null);
          if (mapelId) hapusMapel(mapelId);
        }}
        onClose={() => setTargetHapusMapel(null)}
      />
    </>
  );
}

export function HalamanProfilMentor() {
  const {
    data: profilAwal,
    error: errorMuat,
    loading: memuatProfil,
    reload,
  } = useAsync(ambilProfilMentor, []);
  const {
    data: katalogMapel,
    error: errorKatalog,
    loading: memuatKatalog,
    reload: muatUlangKatalog,
  } = useAsync(ambilDaftarMapel, []);

  const [toast, setToast] = useState({ message: "", variant: "info" });

  return (
    <section className="mx-auto max-w-2xl">
      {memuatProfil ? (
        <>
          <h1 className="font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">
            Profil mentor
          </h1>
          <div className="mt-6 space-y-4">
            <Skeleton className="h-44 w-full" label="Memuat profil mentor" />
            <Skeleton
              className="h-40 w-full"
              label="Memuat daftar mata pelajaran"
            />
          </div>
        </>
      ) : errorMuat ? (
        <>
          <h1 className="font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">
            Profil mentor
          </h1>
          <div
            role="alert"
            className="mt-6 rounded-kontrol border border-merah-pena bg-merah-muda p-4"
          >
            <div className="flex items-start gap-2">
              <TriangleAlert
                className="mt-0.5 h-5 w-5 shrink-0 text-merah-pena"
                aria-hidden="true"
              />
              <div className="flex-1">
                <h2 className="text-sm font-semibold text-merah-pena">
                  Gagal memuat profil
                </h2>
                <p className="mt-1 text-sm text-grafit">
                  {pesanError(
                    errorMuat,
                    "Tidak bisa terhubung ke server. Periksa koneksi, lalu coba lagi.",
                  )}
                </p>
                <Button variant="sekunder" className="mt-3" onClick={reload}>
                  Coba lagi
                </Button>
              </div>
            </div>
          </div>
        </>
      ) : profilAwal ? (
        <IsiProfilMentor
          key={profilAwal.id ?? "profil"}
          profilAwal={profilAwal}
          katalogMapel={katalogMapel}
          memuatKatalog={memuatKatalog}
          errorKatalog={errorKatalog}
          muatUlangKatalog={muatUlangKatalog}
          onToast={setToast}
        />
      ) : null}

      <Toast
        message={toast.message}
        variant={toast.variant}
        onClose={() => setToast({ message: "", variant: "info" })}
      />
    </section>
  );
}
