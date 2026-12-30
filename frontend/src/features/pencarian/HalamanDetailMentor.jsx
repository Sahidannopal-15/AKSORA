import { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { ArrowLeft, TriangleAlert } from "lucide-react";

import { buatBooking } from "../../api/booking.js";
import { ambilMentor } from "../../api/pencarian.js";
import { Badge } from "../../components/ui/Badge.jsx";
import { Button } from "../../components/ui/Button.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { JadwalMentor } from "../jadwal/JadwalMentor.jsx";
import { DaftarUlasan } from "../rating/DaftarUlasan.jsx";
import { useAsync } from "../../lib/useAsync.js";
import {
  formatDurasi,
  formatJamRentang,
  formatRating,
  formatRupiah,
  formatTanggal,
} from "../../lib/format.js";

function hitungDurasiMenit(jamMulai, jamSelesai) {
  if (!jamMulai || !jamSelesai) return 0;
  const [h1, m1] = String(jamMulai).split(":").map(Number);
  const [h2, m2] = String(jamSelesai).split(":").map(Number);
  if ([h1, m1, h2, m2].some((nilai) => Number.isNaN(nilai))) return 0;
  return h2 * 60 + m2 - (h1 * 60 + m1);
}

function pesanError(error) {
  if (!error) {
    return "Tidak bisa memuat profil mentor. Periksa koneksi, lalu coba lagi.";
  }

  if (error.status === 404) {
    return "Mentor tidak ditemukan. Mungkin datanya sudah dihapus.";
  }

  return (
    error.detail ??
    error.message ??
    "Tidak bisa memuat profil mentor. Periksa koneksi, lalu coba lagi."
  );
}

export function HalamanDetailMentor() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { data: mentor, error, loading, reload } = useAsync(
    () => ambilMentor(id),
    [id],
  );
  const [slotTerpilih, setSlotTerpilih] = useState(null);
  const [mapelId, setMapelId] = useState("");
  const [memesan, setMemesan] = useState(false);
  const [ringkasanError, setRingkasanError] = useState([]);

  function handlePilihSlot(slot) {
    setSlotTerpilih(slot);
    setRingkasanError([]);
    if (!mapelId && mentor?.daftarMapel?.length === 1) {
      setMapelId(String(mentor.daftarMapel[0].id));
    }
  }

  async function pesanSesi(event) {
    event.preventDefault();
    if (!slotTerpilih) return;

    const mapelTerpilih = mapelId || (mentor?.daftarMapel?.length === 1 ? String(mentor.daftarMapel[0].id) : "");
    if (!mapelTerpilih) {
      setRingkasanError([{ message: "Pilih mata pelajaran terlebih dulu." }]);
      return;
    }

    setMemesan(true);
    setRingkasanError([]);

    try {
      await buatBooking({ jadwalId: slotTerpilih.id, mapelId: Number(mapelTerpilih) });
      navigate("/siswa/booking", {
        state: { toast: "Sesi dipesan. Menunggu konfirmasi mentor." },
      });
    } catch (err) {
      setRingkasanError([
        {
          message:
            err?.detail ??
            err?.message ??
            "Tidak bisa memesan sesi. Periksa koneksi, lalu coba lagi.",
        },
      ]);
    } finally {
      setMemesan(false);
    }
  }

  if (loading) {
    return (
      <section className="mx-auto max-w-[1120px]">
        <Skeleton className="h-5 w-40" label="Memuat kembali ke daftar" />
        <Skeleton className="mt-6 h-10 w-72 max-w-full" label="Memuat nama mentor" />
        <Skeleton className="mt-3 h-4 w-full max-w-prose" label="Memuat biografi" />
        <Skeleton className="mt-8 h-8 w-48" label="Memuat daftar mapel" />
        <div className="mt-3 space-y-2">
          <Skeleton className="h-12 w-full" label="Memuat mapel" />
          <Skeleton className="h-12 w-full" label="Memuat mapel" />
        </div>
      </section>
    );
  }

  if (error) {
    return (
      <section className="mx-auto max-w-[1120px]">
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
                Profil mentor gagal dimuat
              </h2>
              <p className="mt-1 text-sm text-grafit">{pesanError(error)}</p>
              {error.status === 404 ? (
                <Link
                  to="/siswa/mentor"
                  className="mt-3 inline-flex min-h-11 items-center rounded-kontrol border border-garis-kontrol bg-putih px-4 text-sm font-medium text-grafit hover:bg-kertas"
                >
                  Kembali ke daftar mentor
                </Link>
              ) : (
                <Button
                  variant="sekunder"
                  className="mt-3"
                  onClick={reload}
                >
                  Coba lagi
                </Button>
              )}
            </div>
          </div>
        </div>
      </section>
    );
  }

  if (!mentor) {
    return (
      <section className="mx-auto max-w-[1120px]">
        <EmptyState
          icon={TriangleAlert}
          title="Mentor tidak ditemukan"
          description="Mentor ini tidak ada atau datanya sudah dihapus."
          action={
            <Link
              to="/siswa/mentor"
              className="inline-flex min-h-11 items-center rounded-kontrol border border-garis-kontrol bg-putih px-4 text-sm font-medium text-grafit hover:bg-kertas"
            >
              Kembali ke daftar mentor
            </Link>
          }
        />
      </section>
    );
  }

  const adaRating =
    mentor.ratingRataRata !== null && mentor.ratingRataRata !== undefined;
  const teksRating = adaRating
    ? `${formatRating(mentor.ratingRataRata)} (${mentor.jumlahRating} ulasan)`
    : "Belum ada rating";

  return (
    <section className="mx-auto max-w-[1120px]">
      <Link
        to="/siswa/mentor"
        className="inline-flex items-center gap-1.5 text-sm text-grafit-pudar hover:text-merah-pena"
      >
        <ArrowLeft className="h-4 w-4" aria-hidden="true" />
        Kembali ke daftar mentor
      </Link>

      <header className="mt-4 border-b border-garis-buku pb-6">
        <div className="flex flex-wrap items-center gap-2">
          <h1 className="font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">
            {mentor.nama}
          </h1>
          {mentor.terverifikasi && <Badge status="TERVERIFIKASI" />}
        </div>
        <p className="mt-2 text-sm text-grafit-pudar">{teksRating}</p>
        <p className="mt-4 max-w-prose text-base text-grafit">{mentor.bio}</p>
        <p className="mt-3 text-sm text-grafit">
          {formatRupiah(mentor.tarifPerJam)} per jam
        </p>
      </header>

      <section aria-labelledby="daftar-mapel-mentor" className="mt-8">
        <h2
          id="daftar-mapel-mentor"
          className="font-judul text-xl text-grafit"
        >
          Mata pelajaran
        </h2>
        <ul className="mt-2 border-y border-garis-buku divide-y divide-garis-buku">
          {mentor.daftarMapel.map((mapel) => (
            <li
              key={mapel.id}
              className="flex flex-wrap items-center justify-between gap-1 py-3"
            >
              <span className="text-sm text-grafit">{mapel.nama}</span>
              <span className="text-sm text-grafit-pudar">{mapel.jenjang}</span>
            </li>
          ))}
        </ul>
      </section>

      <JadwalMentor mentorId={mentor.id} onPilihSlot={handlePilihSlot} />

      {slotTerpilih && (
        <form
          onSubmit={pesanSesi}
          className="mt-6 rounded-kontrol border border-garis-buku bg-putih p-4"
        >
          <h3 className="font-judul text-lg text-grafit">Pesan sesi</h3>
          <p className="mt-1 text-sm text-grafit-pudar">
            {formatTanggal(slotTerpilih.tanggal)},{" "}
            {formatJamRentang(slotTerpilih.jamMulai, slotTerpilih.jamSelesai)}
            {(() => {
              const durasi = hitungDurasiMenit(slotTerpilih.jamMulai, slotTerpilih.jamSelesai);
              if (durasi <= 0) return null;
              const estimasi = Math.round((Number(mentor.tarifPerJam) * durasi) / 60);
              return ` · ${formatDurasi(durasi)} · Perkiraan ${formatRupiah(estimasi)}`;
            })()}
          </p>

          <ErrorSummary
            title="Tidak bisa memesan sesi"
            items={ringkasanError}
          />

          <div className="mt-4 max-w-md">
            <Field
              as="select"
              label="Mata pelajaran"
              placeholder="Pilih mata pelajaran"
              value={mapelId}
              onChange={(event) => {
                setMapelId(event.target.value);
                setRingkasanError([]);
              }}
              options={mentor.daftarMapel.map((mapel) => ({
                value: String(mapel.id),
                label: `${mapel.nama} (${mapel.jenjang})`,
              }))}
              required
            />
          </div>

          <div className="mt-4">
            <Button type="submit" variant="utama" isLoading={memesan}>
              Pesan sesi
            </Button>
          </div>
        </form>
      )}

      <DaftarUlasan mentorId={mentor.id} />
    </section>
  );
}