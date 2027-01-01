import { Check } from "lucide-react";

const POLA_KERTAS = {
  backgroundImage:
    "linear-gradient(to right, rgb(255 255 255 / 0.06) 1px, transparent 1px), linear-gradient(to bottom, rgb(255 255 255 / 0.06) 1px, transparent 1px)",
  backgroundSize: "24px 24px",
};

/**
 * Tata letak dua kolom untuk halaman masuk dan daftar sesuai DESIGN.md 2 & 5.2:
 * panel kiri Grafit berpola kertas berpetak dengan satu kalimat tugas dan centang merah.
 */
export function Kerangka({ judul, children }) {
  return (
    <div className="grid min-h-dvh bg-kertas md:grid-cols-2">
      <aside
        className="di-atas-grafit hidden flex-col justify-between bg-grafit p-10 text-putih md:flex lg:p-14"
        style={POLA_KERTAS}
      >
        <div className="flex items-center gap-2">
          <span className="h-2.5 w-2.5 rounded-full bg-merah-pena" aria-hidden="true" />
          <span className="font-judul text-2xl text-putih">Aksora</span>
        </div>

        <div className="max-w-md">
          <div className="mb-5 inline-flex h-12 w-12 items-center justify-center rounded-full border-2 border-merah-pena bg-merah-pena text-putih">
            <Check className="h-6 w-6" strokeWidth={2.5} aria-hidden="true" />
          </div>
          <p className="font-judul text-[31px] leading-[38px] text-putih">
            Cari mentor, pilih jadwal, mulai belajar.
          </p>
        </div>

        <p className="text-sm text-grafit-terang">
          Akademik SInergi untuk Optimalisasi Raihan.
        </p>
      </aside>

      <main className="flex items-center justify-center px-4 py-10 md:px-10">
        <div className="w-full max-w-sm">
          <div className="mb-6 flex items-center gap-2 md:hidden">
            <span className="h-2 w-2 rounded-full bg-merah-pena" aria-hidden="true" />
            <span className="font-judul text-xl text-grafit">Aksora</span>
          </div>
          <h1 className="mb-6 font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">
            {judul}
          </h1>
          {children}
        </div>
      </main>
    </div>
  );
}
