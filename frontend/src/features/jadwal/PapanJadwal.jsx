import { useState } from "react";
import { Check, ChevronLeft, ChevronRight } from "lucide-react";
import { Button } from "../../components/ui/Button.jsx";
import { formatJam, formatJamRentang } from "../../lib/format.js";
import { awalPekan, dariIso, keIso, tambahHari } from "./tanggal.js";

const namaHari = new Intl.DateTimeFormat("id-ID", { weekday: "short", day: "numeric" });
const namaPanjang = new Intl.DateTimeFormat("id-ID", { weekday: "long", day: "numeric", month: "long" });
const namaBulan = new Intl.DateTimeFormat("id-ID", { day: "numeric", month: "short", year: "numeric" });

const GARIS_MIRING = {
  backgroundImage:
    "repeating-linear-gradient(135deg, transparent 0 6px, color-mix(in srgb, var(--color-grafit-pudar) 18%, transparent) 6px 8px)",
};

function keadaan(slot, dipilih) {
  if (slot.status === "DIPESAN") return "Terisi";
  if (slot.lewat) return "Lewat";
  return dipilih ? "Dipilih" : "Tersedia";
}

/**
 * Satu slot. Tanpa `onPilih` (tampilan mentor) slot hanya dibaca, sehingga
 * tidak dirender sebagai tombol.
 */
function Slot({ slot, dipilih, onPilih }) {
  const status = keadaan(slot, dipilih);
  const jam = formatJamRentang(slot.jamMulai, slot.jamSelesai);
  const nama = `${namaPanjang.format(dariIso(slot.tanggal))}, ${formatJam(slot.jamMulai)} sampai ${formatJam(slot.jamSelesai)}, ${status.toLowerCase()}`;
  const kelas = `flex min-h-11 w-full flex-col items-start rounded-kecil px-2 py-1 text-left text-[13px] leading-[18px] tabular-nums ${
    {
      Tersedia: "border border-garis-kontrol bg-putih text-grafit",
      Dipilih: "border-2 border-merah-pena bg-merah-muda text-grafit",
      Terisi: "border border-garis-kontrol bg-putih text-grafit",
      Lewat: "border border-garis-buku bg-putih text-grafit-pudar",
    }[status]
  }`;
  const isi = (
    <>
      <span>{jam}</span>
      {status === "Dipilih" && (
        <span className="flex items-center gap-1 text-merah-pena">
          <Check className="h-4 w-4 rounded-full border border-merah-pena" aria-hidden="true" />
          Dipilih
        </span>
      )}
      {(status === "Terisi" || status === "Lewat") && <span>{status}</span>}
    </>
  );
  const gaya = status === "Terisi" ? GARIS_MIRING : undefined;

  if (!onPilih) {
    return (
      <div className={kelas} style={gaya}>
        {isi}
        {status === "Tersedia" && <span className="sr-only">Tersedia</span>}
      </div>
    );
  }

  return (
    <button
      type="button"
      className={`${kelas} enabled:cursor-pointer enabled:hover:bg-kertas disabled:cursor-not-allowed`}
      style={gaya}
      disabled={status === "Terisi" || status === "Lewat"}
      aria-pressed={dipilih}
      aria-label={nama}
      onClick={() => onPilih(slot)}
    >
      {isi}
    </button>
  );
}

/** Papan slot satu pekan; di layar sempit menjadi daftar per hari dengan tab (DESIGN.md 4.4). */
export function PapanJadwal({ slots, terpilihId, onPilih }) {
  const [pekan, setPekan] = useState(() => {
    const pertama = slots.find((slot) => !slot.lewat);
    return awalPekan(pertama ? dariIso(pertama.tanggal) : new Date());
  });
  const hari = Array.from({ length: 7 }, (_, i) => tambahHari(pekan, i));
  const [hariAktif, setHariAktif] = useState(() => {
    const i = hari.findIndex((h) => slots.some((s) => s.tanggal === keIso(h)));
    return Math.max(i, 0);
  });

  const slotHari = (date) => slots.filter((slot) => slot.tanggal === keIso(date));
  const daftarSlot = (date) => (
    <ul className="space-y-2">
      {slotHari(date).map((slot) => (
        <li key={slot.id}>
          <Slot slot={slot} dipilih={slot.id === terpilihId} onPilih={onPilih} />
        </li>
      ))}
    </ul>
  );

  return (
    <div>
      <div className="flex items-center justify-between gap-2">
        <p className="text-sm text-grafit" role="status">
          Pekan {namaBulan.format(hari[0])} sampai {namaBulan.format(hari[6])}
        </p>
        <div className="flex gap-2">
          <Button variant="sekunder" aria-label="Pekan sebelumnya" onClick={() => setPekan(tambahHari(pekan, -7))}>
            <ChevronLeft className="h-4 w-4" aria-hidden="true" />
          </Button>
          <Button variant="sekunder" aria-label="Pekan berikutnya" onClick={() => setPekan(tambahHari(pekan, 7))}>
            <ChevronRight className="h-4 w-4" aria-hidden="true" />
          </Button>
        </div>
      </div>

      <div className="mt-3 hidden grid-cols-7 border-y border-garis-buku bg-putih lg:grid">
        {hari.map((date) => (
          <div key={keIso(date)} className="min-h-32 border-r border-garis-buku p-1 last:border-r-0">
            <p className="mb-2 text-center text-sm text-grafit">{namaHari.format(date)}</p>
            {daftarSlot(date)}
          </div>
        ))}
      </div>

      <div className="mt-3 lg:hidden">
        <div className="grid grid-cols-4 gap-2 sm:grid-cols-7">
          {hari.map((date, i) => (
            <Button
              key={keIso(date)}
              variant="sekunder"
              className={`px-1 ${i === hariAktif ? "border-2 border-grafit font-bold" : ""}`}
              aria-pressed={i === hariAktif}
              onClick={() => setHariAktif(i)}
            >
              {namaHari.format(date)}
            </Button>
          ))}
        </div>
        <div className="mt-3">
          {slotHari(hari[hariAktif]).length === 0 ? (
            <p className="text-sm text-grafit-pudar">Tidak ada slot di hari ini.</p>
          ) : (
            daftarSlot(hari[hariAktif])
          )}
        </div>
      </div>
    </div>
  );
}
