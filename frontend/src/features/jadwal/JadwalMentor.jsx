import { useState } from "react";
import { jadwalTersedia } from "../../api/jadwal.js";
import { Button } from "../../components/ui/Button.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { useAsync } from "../../lib/useAsync.js";
import { PapanJadwal } from "./PapanJadwal.jsx";

/** Bagian "Pilih jadwal" di detail mentor. */
export function JadwalMentor({ mentorId, onPilihSlot }) {
  const { data: slots, error, loading, reload } = useAsync(() => jadwalTersedia(mentorId), [mentorId]);
  const [terpilih, setTerpilih] = useState(null);

  function pilihSlot(slot) {
    setTerpilih(slot);
    onPilihSlot?.(slot);
  }

  return (
    <section aria-labelledby="pilih-jadwal" className="mt-8">
      <h2 id="pilih-jadwal" className="mb-2 font-judul text-xl text-grafit">
        Pilih jadwal
      </h2>
      {loading ? (
        <Skeleton className="h-40 w-full" label="Memuat jadwal" />
      ) : error ? (
        <div role="alert">
          <p className="text-sm text-merah-pena">{error.detail ?? error.message}</p>
          <Button variant="sekunder" className="mt-2" onClick={reload}>
            Coba lagi
          </Button>
        </div>
      ) : slots.length === 0 ? (
        <p className="text-sm text-grafit-pudar">Mentor ini belum punya slot yang tersedia.</p>
      ) : (
        <>
          <PapanJadwal slots={slots} terpilihId={terpilih?.id} onPilih={pilihSlot} />
        </>
      )}
    </section>
  );
}
