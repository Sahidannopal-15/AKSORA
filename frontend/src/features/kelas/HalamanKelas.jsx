import { useState } from "react";
import { Users } from "lucide-react";
import { buatKelas, daftarKelasMentor, keluarkanSiswaKelas, tambahSiswaKelas } from "../../api/kelas.js";
import { Button } from "../../components/ui/Button.jsx";
import { Dialog } from "../../components/ui/Dialog.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { Toast } from "../../components/ui/Toast.jsx";
import { useAsync } from "../../lib/useAsync.js";
import { H1, useKirim } from "../auth/useKirim.js";

const JENJANG = ["SD", "SMP", "SMA", "UMUM"].map((j) => ({ value: j, label: j }));

function BarisKelas({ kelas, onBerubah }) {
  const [sedangKeluarkan, setSedangKeluarkan] = useState(null);
  const [targetKeluarkan, setTargetKeluarkan] = useState(null);
  const [galatKeluarkan, setGalatKeluarkan] = useState([]);
  const tambah = useKirim(async ({ email }, form) => {
    await tambahSiswaKelas(kelas.id, email);
    form.reset();
    onBerubah("Siswa ditambahkan.");
  });

  async function keluarkan(siswa) {
    setTargetKeluarkan(null);
    setSedangKeluarkan(siswa.id);
    setGalatKeluarkan([]);
    try {
      await keluarkanSiswaKelas(kelas.id, siswa.id);
      onBerubah("Siswa dikeluarkan.");
    } catch (err) {
      setGalatKeluarkan([{ message: err.detail || err.message }]);
    } finally {
      setSedangKeluarkan(null);
    }
  }

  return (
    <li className="border-b border-garis-buku py-4 last:border-b-0">
      <h2 className="font-judul text-[20px] leading-7 text-grafit">{kelas.nama}</h2>
      <p className="text-[13px] leading-[18px] text-grafit-pudar">
        {kelas.jenjang}, {kelas.siswa.length} siswa
      </p>

      <ul className="mt-2">
        {kelas.siswa.map((siswa) => (
          <li key={siswa.id} className="flex items-center justify-between gap-3 py-1">
            <span className="min-w-0 text-sm text-grafit">
              {siswa.nama} <span className="text-grafit-pudar">({siswa.email})</span>
            </span>
            <Button variant="sekunder" onClick={() => setTargetKeluarkan(siswa)}
              isLoading={sedangKeluarkan === siswa.id} disabled={sedangKeluarkan !== null}>
              Keluarkan
            </Button>
          </li>
        ))}
      </ul>

      <div className="mt-3 max-w-sm">
        <ErrorSummary title="Daftar siswa belum berubah" items={[...tambah.galat, ...galatKeluarkan]} />
        <form onSubmit={tambah.kirim}>
          <Field label="Email siswa" name="email" type="email" required />
          <Button type="submit" variant="sekunder" isLoading={tambah.isLoading}>Tambah siswa</Button>
        </form>
      </div>

      <Dialog
        open={Boolean(targetKeluarkan)}
        title="Keluarkan siswa dari kelas?"
        description={
          targetKeluarkan
            ? `${targetKeluarkan.nama} (${targetKeluarkan.email}) akan dikeluarkan dari kelas ${kelas.nama}.`
            : undefined
        }
        confirmLabel="Keluarkan"
        cancelLabel="Batal"
        variant="merusak"
        onConfirm={() => targetKeluarkan && keluarkan(targetKeluarkan)}
        onClose={() => setTargetKeluarkan(null)}
      />
    </li>
  );
}

export function HalamanKelas() {
  const { data: daftar, error, loading, reload } = useAsync(daftarKelasMentor, []);
  const [kabar, setKabar] = useState("");
  const baru = useKirim(async (data, form) => {
    await buatKelas(data);
    form.reset();
    setKabar("Kelas dibuat.");
    await reload();
  });

  async function berubah(pesan) {
    setKabar(pesan);
    await reload();
  }

  return (
    <section className="mx-auto max-w-[1120px]">
      <h1 className={H1}>Kelas</h1>

      <div className="mt-6 max-w-sm">
        <ErrorSummary title="Kelas belum dibuat" items={baru.galat} />
        <form onSubmit={baru.kirim}>
          <Field label="Nama kelas" name="nama" maxLength={120} required />
          <Field as="select" label="Jenjang" name="jenjang" options={JENJANG} required />
          <Button type="submit" isLoading={baru.isLoading}>Buat kelas</Button>
        </form>
      </div>

      <div className="mt-8">
        {loading && !daftar ? (
          <Skeleton className="h-40 w-full" label="Memuat kelas" />
        ) : error ? (
          <div role="alert">
            <p className="text-sm text-merah-pena">{error.detail || error.message}</p>
            <Button variant="sekunder" className="mt-3" onClick={reload}>Coba lagi</Button>
          </div>
        ) : !daftar?.length ? (
          <EmptyState icon={Users} title="Belum ada kelas" description="Buat kelas pertama lewat isian di atas." />
        ) : (
          <ul className="border-y border-garis-buku">
            {daftar.map((kelas) => (
              <BarisKelas key={kelas.id} kelas={kelas} onBerubah={berubah} />
            ))}
          </ul>
        )}
      </div>

      <Toast message={kabar} onClose={() => setKabar("")} />
    </section>
  );
}