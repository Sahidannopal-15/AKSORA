import { Users } from "lucide-react";
import { daftarKelasSaya } from "../../api/kelas.js";
import { Button } from "../../components/ui/Button.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { useAsync } from "../../lib/useAsync.js";
import { H1 } from "../auth/bersama.jsx";

export function HalamanKelasSaya() {
  const { data: daftar, error, loading, reload } = useAsync(daftarKelasSaya, []);

  return (
    <section className="mx-auto max-w-[1120px]">
      <h1 className={H1}>Kelas saya</h1>

      <div className="mt-6">
        {loading ? (
          <Skeleton className="h-40 w-full" label="Memuat kelas" />
        ) : error ? (
          <div role="alert">
            <p className="text-sm text-merah-pena">{error.detail || error.message}</p>
            <Button variant="sekunder" className="mt-3" onClick={reload}>Coba lagi</Button>
          </div>
        ) : !daftar?.length ? (
          <EmptyState icon={Users} title="Belum ada kelas" description="Kelas muncul setelah mentor menambahkanmu." />
        ) : (
          <ul className="border-y border-garis-buku">
            {daftar.map((kelas) => (
              <li key={kelas.id} className="border-b border-garis-buku py-4 last:border-b-0">
                <h2 className="font-judul text-[20px] leading-7 text-grafit">{kelas.nama}</h2>
                <p className="text-[13px] leading-[18px] text-grafit-pudar">
                  {kelas.jenjang}, mentor {kelas.namaMentor}
                </p>
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  );
}