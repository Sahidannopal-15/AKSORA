import { Button } from "./ui/Button.jsx";
import { Skeleton } from "./ui/Skeleton.jsx";

/** Keadaan memuat, gagal, kosong, dan isi untuk daftar berbentuk baris. */
export function DaftarBaris({ loading, error, reload, data, kosong, children }) {
  if (loading) return <Skeleton className="mt-6 h-40 w-full" />;
  if (error) {
    return (
      <div role="alert" className="mt-6">
        <p>{error.detail ?? error.message}</p>
        <Button variant="sekunder" className="mt-3" onClick={reload}>Coba lagi</Button>
      </div>
    );
  }
  if (!data?.length) return <p className="py-10 text-center text-grafit-pudar">{kosong}</p>;
  return <ul className="mt-6 border-y border-garis-buku">{data.map(children)}</ul>;
}
