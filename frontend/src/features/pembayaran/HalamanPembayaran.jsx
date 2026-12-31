import { daftarPembayaran } from "../../api/pembayaran.js";
import { DaftarBaris } from "../../components/DaftarBaris.jsx";
import { Badge } from "../../components/ui/Badge.jsx";
import { useAsync } from "../../lib/useAsync.js";
import { formatRupiah, formatTanggal } from "../../lib/format.js";

const H1 = "font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9";

export function HalamanPembayaran() {
  const state = useAsync(daftarPembayaran, []);
  return (
    <section>
      <h1 className={H1}>Pembayaran</h1>
      <DaftarBaris {...state} kosong="Belum ada pembayaran.">
        {(p) => (
          <li key={p.id} className="border-b border-garis-buku py-4 last:border-b-0">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div>
                <p className="font-bold">{formatRupiah(p.jumlah)}</p>
                <p className="text-[13px] text-grafit-pudar">
                  Booking #{p.bookingId}, {p.metode?.replace("_", " ")}
                  {p.tanggalBayar && `, ${formatTanggal(p.tanggalBayar)}`}
                </p>
              </div>
              <Badge status={p.status} />
            </div>
          </li>
        )}
      </DaftarBaris>
    </section>
  );
}
