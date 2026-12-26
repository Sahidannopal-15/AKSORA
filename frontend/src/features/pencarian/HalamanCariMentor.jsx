import { useState } from "react";
import { Link } from "react-router-dom";
import { Search, TriangleAlert } from "lucide-react";

import { ambilDaftarMapel, cariMentor } from "../../api/pencarian.js";
import { Badge } from "../../components/ui/Badge.jsx";
import { Button } from "../../components/ui/Button.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { useAsync } from "../../lib/useAsync.js";
import { formatRating, formatRupiah } from "../../lib/format.js";

const JENJANG_PILIHAN = [
  { value: "SD", label: "SD" },
  { value: "SMP", label: "SMP" },
  { value: "SMA", label: "SMA" },
  { value: "UMUM", label: "UMUM" },
];

function pesanError(error) {
  if (!error) {
    return "Tidak bisa memuat hasil pencarian. Periksa koneksi, lalu coba lagi.";
  }

  return (
    error.detail ??
    error.message ??
    "Tidak bisa memuat hasil pencarian. Periksa koneksi, lalu coba lagi."
  );
}

function BarisMentor({ mentor }) {
  const daftarMapel = mentor.daftarMapel
    .map((mapel) => `${mapel.nama} ${mapel.jenjang}`)
    .join(", ");
  const rating = formatRating(mentor.ratingRataRata, mentor.jumlahRating);

  return (
    <li className="border-b border-garis-buku py-4 last:border-b-0">
      <div className="flex flex-col gap-3 md:flex-row md:items-start md:justify-between md:gap-6">
        <div className="min-w-0">
          <div className="flex flex-wrap items-center gap-2">
            <h2 className="font-judul text-xl text-grafit">{mentor.nama}</h2>
            {mentor.terverifikasi && <Badge status="TERVERIFIKASI" />}
          </div>
          <p className="mt-1 text-sm text-grafit-pudar">{daftarMapel}</p>
        </div>

        <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm">
          <span className="text-grafit">
            {rating || "Belum ada rating"}
          </span>
          <span className="text-grafit-pudar">
            {formatRupiah(mentor.tarifPerJam)} per jam
          </span>
        </div>

        <div className="flex items-center gap-2 md:shrink-0">
          <Link
            to={`/siswa/mentor/${mentor.id}`}
            className="inline-flex min-h-11 items-center rounded-kontrol border border-garis-kontrol bg-putih px-4 text-sm font-medium text-grafit hover:bg-kertas"
          >
            Lihat jadwal
          </Link>
        </div>
      </div>
    </li>
  );
}

export function HalamanCariMentor() {
  const [mapelId, setMapelId] = useState("");
  const [jenjang, setJenjang] = useState("");

  const { data: daftarMapel } = useAsync(ambilDaftarMapel, []);
  const { data: mentors, error, loading, reload } = useAsync(
    () => cariMentor({ mapelId, jenjang }),
    [mapelId, jenjang],
  );

  function hapusFilter() {
    setMapelId("");
    setJenjang("");
  }

  return (
    <section className="mx-auto max-w-[1120px]">
      <h1 className="font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">
        Cari mentor
      </h1>
      <p className="mt-2 max-w-prose text-base text-grafit-pudar">
        Temukan mentor sesuai mata pelajaran dan jenjangmu.
      </p>

      <form
        className="mt-6 grid gap-4 md:grid-cols-[1fr_1fr_auto] md:items-end"
        onSubmit={(event) => {
          event.preventDefault();
          reload();
        }}
      >
        <Field
          as="select"
          label="Mata pelajaran"
          placeholder="Semua mata pelajaran"
          value={mapelId}
          onChange={(event) => setMapelId(event.target.value)}
          options={(daftarMapel ?? []).map((mapel) => ({
            value: String(mapel.id),
            label: `${mapel.nama} — ${mapel.jenjang}`,
          }))}
        />
        <Field
          as="select"
          label="Jenjang"
          placeholder="Semua jenjang"
          value={jenjang}
          onChange={(event) => setJenjang(event.target.value)}
          options={JENJANG_PILIHAN}
        />
        <Button type="submit" variant="utama">
          Cari
        </Button>
      </form>

      <div className="mt-8">
        {loading ? (
          <div className="border-y border-garis-buku">
            <Skeleton
              className="h-56 w-full rounded-none"
              label="Memuat hasil pencarian"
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
                  Pencarian gagal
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
        ) : !mentors || mentors.length === 0 ? (
          <EmptyState
            icon={Search}
            title="Belum ada mentor"
            description="Belum ada mentor yang cocok. Coba ganti mata pelajaran atau jenjang."
            action={
              <Button variant="sekunder" onClick={hapusFilter}>
                Hapus filter
              </Button>
            }
          />
        ) : (
          <>
            <p className="text-sm text-grafit-pudar">
              {mentors.length} mentor ditemukan
            </p>
            <ul className="mt-2 border-y border-garis-buku">
              {mentors.map((mentor) => (
                <BarisMentor key={mentor.id} mentor={mentor} />
              ))}
            </ul>
          </>
        )}
      </div>
    </section>
  );
}