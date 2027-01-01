import { useState } from "react";
import { CalendarDays } from "lucide-react";
import { hapusJadwal, jadwalSaya, tambahJadwal } from "../../api/jadwal.js";
import { Button } from "../../components/ui/Button.jsx";
import { Dialog } from "../../components/ui/Dialog.jsx";
import { EmptyState } from "../../components/ui/EmptyState.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { Toast } from "../../components/ui/Toast.jsx";
import { formatDurasi, formatJamRentang, formatTanggal } from "../../lib/format.js";
import { useAsync } from "../../lib/useAsync.js";
import { PapanJadwal } from "./PapanJadwal.jsx";
import { dariIso, keIso } from "./tanggal.js";

const KOSONG = { tanggal: "", jamMulai: "", jamSelesai: "" };

function validasi({ tanggal, jamMulai, jamSelesai }) {
  const errors = {};
  if (!tanggal) errors.tanggal = "Tanggal wajib diisi.";
  if (!jamMulai) errors.jamMulai = "Jam mulai wajib diisi.";
  if (!jamSelesai) errors.jamSelesai = "Jam selesai wajib diisi.";
  if (jamMulai && jamSelesai) {
    const menit = (jam) => Number(jam.slice(0, 2)) * 60 + Number(jam.slice(3, 5));
    if (menit(jamSelesai) - menit(jamMulai) < 30) {
      errors.jamSelesai = "Jam selesai harus setelah jam mulai, dan durasi minimal 30 menit.";
    }
  }
  return errors;
}

export function HalamanJadwal() {
  const { data, error, loading, reload } = useAsync(jadwalSaya, []);
  const [form, setForm] = useState(KOSONG);
  const [errors, setErrors] = useState({});
  // Ringkasan hanya berubah saat kirim, agar tombol tidak bergeser ketika kolom kehilangan fokus.
  const [ringkasan, setRingkasan] = useState([]);
  const [hariIni] = useState(() => keIso(new Date()));
  const [sibuk, setSibuk] = useState(false);
  const [target, setTarget] = useState(null);
  const [toast, setToast] = useState({ pesan: "", jenis: "info" });
  // Data lama tetap ditampilkan saat memuat ulang agar Papan Jadwal tidak melompat.
  const slots = data ?? [];

  const field = (name, label, type) => ({
    id: name,
    label,
    type,
    required: true,
    value: form[name],
    error: errors[name],
    onChange: (e) => {
      const { value } = e.target;
      setForm((lama) => ({ ...lama, [name]: value }));
    },
    onBlur: () => setErrors((lama) => ({ ...lama, [name]: validasi(form)[name] })),
  });

  async function kirim(event) {
    event.preventDefault();
    if (sibuk) return;
    const hasil = validasi(form);
    setErrors(hasil);
    const daftar = Object.entries(hasil).map(([field, message]) => ({ field, message }));
    setRingkasan(daftar);
    if (daftar.length > 0) return;

    setSibuk(true);
    try {
      await tambahJadwal(form);
      setForm(KOSONG);
      setToast({ pesan: "Jadwal ditambahkan.", jenis: "info" });
      reload();
    } catch (err) {
      setErrors(err.errors ?? {});
      setRingkasan([{ message: err.detail ?? err.message }]);
    } finally {
      setSibuk(false);
    }
  }

  async function hapus() {
    const { id } = target;
    setTarget(null);
    setSibuk(true);
    try {
      await hapusJadwal(id);
      setToast({ pesan: "Jadwal dihapus.", jenis: "info" });
      reload();
    } catch (err) {
      setToast({ pesan: err.detail ?? err.message, jenis: "error" });
    } finally {
      setSibuk(false);
    }
  }

  return (
    <section className="mx-auto max-w-[1120px]">
      <h1 className="font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9">Jadwal</h1>

      <form onSubmit={kirim} noValidate className="mt-6 max-w-[640px]">
        <ErrorSummary title="Jadwal belum bisa ditambahkan" items={ringkasan} />
        <div className="grid gap-x-3 sm:grid-cols-3">
          <Field {...field("tanggal", "Tanggal", "date")} min={hariIni} />
          <Field {...field("jamMulai", "Jam mulai", "time")} />
          <Field {...field("jamSelesai", "Jam selesai", "time")} />
        </div>
        <p className="mb-3 text-sm text-grafit-pudar">Waktu Indonesia Barat, durasi minimal 30 menit.</p>
        {/* Tanpa blur saat diklik, pesan di bawah kolom tidak menggeser tombol di tengah klik. */}
        <Button type="submit" isLoading={sibuk} onMouseDown={(e) => e.preventDefault()}>
          Tambah jadwal
        </Button>
      </form>

      <div className="mt-8">
        {loading && !data ? (
          <Skeleton className="h-48 w-full" label="Memuat jadwal" />
        ) : error ? (
          <div role="alert" className="border border-merah-pena bg-merah-muda p-4">
            <p className="text-sm text-grafit">{error.detail ?? error.message}</p>
            <Button variant="sekunder" className="mt-3" onClick={reload}>
              Coba lagi
            </Button>
          </div>
        ) : slots.length === 0 ? (
          <EmptyState
            icon={CalendarDays}
            title="Kamu belum punya jadwal"
            description="Isi formulir di atas untuk menambah slot pertamamu."
          />
        ) : (
          <>
            <PapanJadwal slots={slots} />
            <h2 className="mt-8 font-judul text-xl text-grafit">Daftar slot</h2>
            <ul className="mt-2 divide-y divide-garis-buku border-y border-garis-buku">
              {slots.map((slot) => (
                <li key={slot.id} className="flex flex-wrap items-center justify-between gap-3 py-3">
                  <div className="text-sm text-grafit tabular-nums">
                    <p>
                      {formatTanggal(dariIso(slot.tanggal))}, {formatJamRentang(slot.jamMulai, slot.jamSelesai)}
                    </p>
                    <p className="text-grafit-pudar">
                      {formatDurasi(slot.durasiMenit)}
                      {slot.status === "DIPESAN"
                        ? ", terisi"
                        : slot.lewat
                          ? ", lewat"
                          : slot.pernahDipesan
                            ? ", tersedia (ada riwayat booking)"
                            : ", tersedia"}
                    </p>
                  </div>
                  {slot.status === "TERSEDIA" && !slot.pernahDipesan && (
                    <Button variant="sekunder" disabled={sibuk} onClick={() => setTarget(slot)}>
                      Hapus jadwal
                    </Button>
                  )}
                </li>
              ))}
            </ul>
          </>
        )}
      </div>

      <Dialog
        open={Boolean(target)}
        title="Hapus jadwal?"
        description={
          target
            ? `Slot ${formatTanggal(dariIso(target.tanggal))}, ${formatJamRentang(target.jamMulai, target.jamSelesai)} akan dihapus.`
            : undefined
        }
        confirmLabel="Hapus jadwal"
        variant="merusak"
        onConfirm={hapus}
        onClose={() => setTarget(null)}
      />
      <Toast message={toast.pesan} variant={toast.jenis} onClose={() => setToast({ pesan: "", jenis: "info" })} />
    </section>
  );
}
