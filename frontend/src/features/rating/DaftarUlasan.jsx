import { Star, TriangleAlert } from "lucide-react";

import { daftarUlasanMentor } from "../../api/rating.js";
import { Button } from "../../components/ui/Button.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { formatTanggal } from "../../lib/format.js";
import { useAsync } from "../../lib/useAsync.js";
import { BintangRating } from "./BintangRating.jsx";

function pesanErrorUlasan(error) {
  return (
    error?.detail ??
    error?.message ??
    "Tidak bisa memuat ulasan mentor. Periksa koneksi, lalu coba lagi."
  );
}

/**
 * Daftar ulasan pada halaman detail mentor (F8, DESIGN.md 5.2).
 */
export function DaftarUlasan({ mentorId }) {
  const { data: ulasan, error, loading, reload } = useAsync(
    () => daftarUlasanMentor(mentorId),
    [mentorId],
  );

  return (
    <section aria-labelledby="daftar-ulasan-mentor" className="mt-8">
      <h2
        id="daftar-ulasan-mentor"
        className="font-judul text-xl text-grafit"
      >
        Ulasan
      </h2>

      <div className="mt-3">
        {loading ? (
          <div className="space-y-2 border-y border-garis-buku py-4">
            <Skeleton className="h-16 w-full" label="Memuat daftar ulasan" />
            <Skeleton className="h-16 w-full" label="Memuat daftar ulasan" />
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
                <p className="text-sm font-semibold text-merah-pena">
                  Daftar ulasan gagal dimuat
                </p>
                <p className="mt-1 text-sm text-grafit">
                  {pesanErrorUlasan(error)}
                </p>
                <Button variant="sekunder" className="mt-3" onClick={reload}>
                  Coba lagi
                </Button>
              </div>
            </div>
          </div>
        ) : !ulasan || ulasan.length === 0 ? (
          <div className="border-y border-garis-buku">
            <EmptyState
              icon={Star}
              title="Belum ada ulasan"
              description="Mentor ini belum menerima ulasan dari sesi belajar."
            />
          </div>
        ) : (
          <ul className="divide-y divide-garis-buku border-y border-garis-buku">
            {ulasan.map((item) => (
              <li key={item.id} className="py-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="text-sm font-bold text-grafit">
                      {item.siswaNama || "Siswa"}
                    </span>
                    <BintangRating skor={item.skor} />
                  </div>
                  {item.dibuatPada && (
                    <span className="text-[13px] leading-[18px] text-grafit-pudar tabular-nums">
                      {formatTanggal(item.dibuatPada)}
                    </span>
                  )}
                </div>

                {item.mapelNama && (
                  <p className="mt-1 text-[13px] leading-[18px] text-grafit-pudar">
                    {item.mapelNama}
                    {item.mapelJenjang ? ` ${item.mapelJenjang}` : ""}
                  </p>
                )}

                {item.ulasan ? (
                  <p className="mt-2 max-w-prose text-base leading-6 text-grafit">
                    {item.ulasan}
                  </p>
                ) : (
                  <p className="mt-2 text-sm text-grafit-pudar">
                    Tanpa komentar tertulis.
                  </p>
                )}
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  );
}
