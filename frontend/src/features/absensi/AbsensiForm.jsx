import { useState } from "react";

import { catatAbsensi } from "../../api/booking.js";
import { Button } from "../../components/ui/Button.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Toast } from "../../components/ui/Toast.jsx";

const STATUS_ABSENSI = [
  { value: "HADIR", label: "Hadir" },
  { value: "TIDAK_HADIR", label: "Tidak hadir" },
  { value: "IZIN", label: "Izin" },
];

function pesanError(error) {
  return (
    error?.detail ??
    error?.message ??
    "Tidak bisa mencatat absensi. Periksa koneksi, lalu coba lagi."
  );
}

export function AbsensiForm({ bookingId, onSelesai, onToast }) {
  const [status, setStatus] = useState("HADIR");
  const [catatan, setCatatan] = useState("");
  const [ringkasan, setRingkasan] = useState([]);
  const [loading, setLoading] = useState(false);
  const [toast, setToast] = useState("");

  async function kirim(event) {
    event.preventDefault();
    setLoading(true);
    setRingkasan([]);

    try {
      await catatAbsensi(bookingId, { status, catatan });
      const pesan = "Absensi tercatat. Sesi selesai.";
      if (onToast) {
        onToast(pesan);
      } else {
        setToast(pesan);
      }
      setStatus("HADIR");
      setCatatan("");
      onSelesai?.();
    } catch (error) {
      setRingkasan([{ message: pesanError(error) }]);
    } finally {
      setLoading(false);
    }
  }

  return (
    <form
      onSubmit={kirim}
      className="rounded-kontrol border border-garis-buku bg-putih p-4"
    >
      <h3 className="font-judul text-lg text-grafit">Catat absensi</h3>
      <p className="mt-1 text-sm text-grafit-pudar">
        Pilih kehadiran siswa dan tambah catatan bila perlu.
      </p>

      <ErrorSummary
        title="Tidak bisa mencatat absensi"
        items={ringkasan}
      />

      <div className="mt-4 grid gap-4">
        <Field
          as="select"
          label="Status kehadiran"
          value={status}
          onChange={(event) => setStatus(event.target.value)}
          options={STATUS_ABSENSI}
          required
        />
        <Field
          as="textarea"
          label="Catatan"
          helperText="Opsional"
          value={catatan}
          onChange={(event) => setCatatan(event.target.value)}
          rows={3}
        />
      </div>

      <div className="mt-4">
        <Button type="submit" variant="utama" isLoading={loading}>
          Catat absensi
        </Button>
      </div>

      <Toast message={toast} onClose={() => setToast("")} />
    </form>
  );
}