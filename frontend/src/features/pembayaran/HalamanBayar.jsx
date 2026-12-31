import { useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { daftarBookingSaya } from "../../api/booking.js";
import { bayar } from "../../api/pembayaran.js";
import { Button } from "../../components/ui/Button.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { useAsync } from "../../lib/useAsync.js";
import { formatJamRentang, formatRupiah, formatTanggal } from "../../lib/format.js";

const H1 = "font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9";
const METODE = [["TRANSFER_BANK", "Transfer bank"], ["E_WALLET", "E-wallet"], ["QRIS", "QRIS"]];
const ISIAN = {
  TRANSFER_BANK: { nama: "Nama bank", nomor: "Nomor rekening", bantu: "8–16 digit angka", pola: /^[0-9]{8,16}$/, salah: "Nomor rekening harus 8–16 digit angka." },
  E_WALLET: { nama: "Penyedia e-wallet", nomor: "Nomor HP", bantu: "Diawali 08, 10–13 digit", pola: /^08[0-9]{8,11}$/, salah: "Nomor HP harus diawali 08 dan terdiri dari 10–13 digit." },
};

export function HalamanBayar() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { data, loading, error } = useAsync(daftarBookingSaya, []);
  const [metode, setMetode] = useState("TRANSFER_BANK");
  const [namaPenyedia, setNama] = useState("");
  const [nomor, setNomor] = useState("");
  const [salah, setSalah] = useState([]);
  const [kirim, setKirim] = useState(false);
  const isian = ISIAN[metode];
  const booking = data?.find((b) => String(b.id) === id);
  const pesan = (field) => salah.find((s) => s.field === field)?.message;

  async function submit(event) {
    event.preventDefault();
    const daftar = [];
    if (isian && !namaPenyedia.trim()) daftar.push({ field: "nama", message: "Nama bank atau penyedia wajib diisi." });
    if (isian && !isian.pola.test(nomor)) daftar.push({ field: "nomor", message: isian.salah });
    setSalah(daftar);
    if (daftar.length) return;
    setKirim(true);
    try {
      const hasil = await bayar(id, isian ? { metode, namaPenyedia, nomor } : { metode });
      if (hasil.status === "LUNAS") {
        navigate("/siswa/booking", { state: { toast: "Pembayaran berhasil. Sesi sudah lunas." } });
      } else {
        setSalah([{ message: "Pembayaran gagal. Periksa data, lalu coba lagi." }]);
      }
    } catch (e) {
      setSalah([{ message: e.detail ?? e.message }]);
    } finally {
      setKirim(false);
    }
  }

  if (loading) return <Skeleton className="h-64 w-full" />;
  if (error || !booking || booking.status !== "DIKONFIRMASI" || booking.pembayaran?.status === "LUNAS") {
    return (
      <section>
        <p role="alert">{error ? (error.detail ?? error.message) : "Booking ini tidak bisa dibayar."}</p>
        <Button to="/siswa/booking" variant="sekunder" className="mt-4">Kembali</Button>
      </section>
    );
  }

  return (
    <section className="mx-auto max-w-xl">
      <h1 className={H1}>Bayar sesi</h1>
      <p className="mt-2 text-sm text-grafit-pudar">
        {booking.mapel.nama} {booking.mapel.jenjang} bersama {booking.mentor.nama}, {formatTanggal(booking.jadwal.tanggal)},{" "}
        {formatJamRentang(booking.jadwal.jamMulai, booking.jadwal.jamSelesai)}
      </p>
      <p className="my-4 flex justify-between border-y border-garis-buku py-3 font-bold">
        <span>Total</span><span>{formatRupiah(booking.tarif)}</span>
      </p>
      <ErrorSummary title="Pembayaran belum berhasil" items={salah} />
      <form onSubmit={submit} noValidate>
        <fieldset className="mb-4">
          <legend className="text-sm font-medium">Metode</legend>
          <div className="flex flex-wrap gap-4">
            {METODE.map(([nilai, label]) => (
              <label key={nilai} className="flex min-h-11 cursor-pointer items-center gap-2">
                <input type="radio" name="metode" checked={metode === nilai} onChange={() => { setMetode(nilai); setNomor(""); setNama(""); setSalah([]); }} />
                {label}
              </label>
            ))}
          </div>
        </fieldset>
        {isian ? (
          <>
            <Field id="nama" label={isian.nama} required value={namaPenyedia} error={pesan("nama")} onChange={(e) => setNama(e.target.value)} />
            <Field id="nomor" label={isian.nomor} helperText={isian.bantu} required inputMode="numeric" value={nomor} error={pesan("nomor")} onChange={(e) => setNomor(e.target.value)} />
          </>
        ) : (
          <p className="mb-4 text-sm text-grafit-pudar">Pembayaran QRIS disimulasikan, tanpa data tambahan.</p>
        )}
        <div className="flex gap-2">
          <Button type="submit" isLoading={kirim}>Bayar {formatRupiah(booking.tarif)}</Button>
          <Button to="/siswa/booking" variant="sekunder">Kembali</Button>
        </div>
      </form>
    </section>
  );
}
