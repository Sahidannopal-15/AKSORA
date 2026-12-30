import { useRef, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { ArrowLeft, TriangleAlert } from "lucide-react";

import { ambilBookingUntukUlasan, beriRating } from "../../api/rating.js";
import { Button } from "../../components/ui/Button.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Skeleton } from "../../components/ui/Skeleton.jsx";
import { formatJamRentang, formatTanggal } from "../../lib/format.js";
import { useAsync } from "../../lib/useAsync.js";
import { InputRating } from "./BintangRating.jsx";

function pesanError(error) {
  return (
    error?.detail ??
    error?.message ??
    "Tidak bisa memproses ulasan. Periksa koneksi, lalu coba lagi."
  );
}

/**
 * Halaman formulir pemberian rating dan ulasan oleh siswa (F8, /siswa/booking/:id/ulasan).
 */
export function HalamanBeriUlasan() {
  const { id } = useParams();
  const navigate = useNavigate();
  const ringkasanRef = useRef(null);

  const {
    data: booking,
    error,
    loading,
    reload,
  } = useAsync(() => ambilBookingUntukUlasan(id), [id]);

  const [skor, setSkor] = useState(0);
  const [ulasan, setUlasan] = useState("");
  const [fieldErrors, setFieldErrors] = useState({});
  const [summaryItems, setSummaryItems] = useState([]);
  const [mengirim, setMengirim] = useState(false);

  function fokusRingkasan() {
    window.setTimeout(() => {
      const elemen = ringkasanRef.current?.querySelector('[role="alert"]');
      if (elemen instanceof HTMLElement) elemen.focus();
    }, 0);
  }

  function validasiUlasan(teks) {
    if (teks.trim().length > 1000) {
      return "Ulasan maksimal 1000 karakter.";
    }
    return "";
  }

  async function handleSubmit(event) {
    event.preventDefault();
    if (mengirim) return;

    const galat = {};
    const daftarRingkasan = [];

    if (!Number.isInteger(skor) || skor < 1 || skor > 5) {
      galat.skor = "Pilih penilaian antara 1 sampai 5.";
      daftarRingkasan.push({
        field: "penilaian-sesi",
        message: galat.skor,
      });
    }

    const galatUlasan = validasiUlasan(ulasan);
    if (galatUlasan) {
      galat.ulasan = galatUlasan;
      daftarRingkasan.push({
        field: "komentar-ulasan",
        message: galatUlasan,
      });
    }

    setFieldErrors(galat);
    if (daftarRingkasan.length > 0) {
      setSummaryItems(daftarRingkasan);
      fokusRingkasan();
      return;
    }

    setMengirim(true);
    setSummaryItems([]);

    try {
      await beriRating(id, { skor, ulasan: ulasan.trim() });
      navigate("/siswa/booking", {
        state: { toast: "Ulasan terkirim." },
      });
    } catch (err) {
      const apiErrors = err?.errors ?? {};
      setFieldErrors({
        skor: apiErrors.skor ?? "",
        ulasan: apiErrors.ulasan ?? "",
      });
      setSummaryItems([{ message: pesanError(err) }]);
      fokusRingkasan();
    } finally {
      setMengirim(false);
    }
  }

  if (loading) {
    return (
      <section className="mx-auto max-w-[640px]">
        <Skeleton className="h-5 w-44" label="Memuat tautan kembali" />
        <Skeleton className="mt-4 h-9 w-56" label="Memuat judul halaman" />
        <Skeleton className="mt-6 h-64 w-full" label="Memuat formulir ulasan" />
      </section>
    );
  }

  if (error || !booking) {
    return (
      <section className="mx-auto max-w-[640px]">
        <Link
          to="/siswa/booking"
          className="inline-flex items-center gap-1.5 text-sm text-grafit-pudar hover:text-merah-pena"
        >
          <ArrowLeft className="h-4 w-4" aria-hidden="true" />
          Kembali ke booking saya
        </Link>

        <h1 className="mt-4 font-judul text-[25px] leading-8 text-grafit">
          Beri ulasan
        </h1>

        <div
          role="alert"
          className="mt-6 rounded-kontrol border border-merah-pena bg-merah-muda p-4"
        >
          <div className="flex items-start gap-2">
            <TriangleAlert
              className="mt-0.5 h-5 w-5 shrink-0 text-merah-pena"
              aria-hidden="true"
            />
            <div className="flex-1">
              <h2 className="text-sm font-semibold text-merah-pena">
                Data sesi gagal dimuat
              </h2>
              <p className="mt-1 text-sm text-grafit">{pesanError(error)}</p>
              <div className="mt-3 flex flex-wrap gap-2">
                {error?.status !== 404 && (
                  <Button variant="sekunder" onClick={reload}>
                    Coba lagi
                  </Button>
                )}
                <Button variant="sekunder" to="/siswa/booking">
                  Kembali
                </Button>
              </div>
            </div>
          </div>
        </div>
      </section>
    );
  }

  const bolehUlas =
    booking.status === "SELESAI" && booking.absensi?.status === "HADIR";

  return (
    <section className="mx-auto max-w-[640px]">
      <Link
        to="/siswa/booking"
        className="inline-flex items-center gap-1.5 text-sm text-grafit-pudar hover:text-merah-pena"
      >
        <ArrowLeft className="h-4 w-4" aria-hidden="true" />
        Kembali ke booking saya
      </Link>

      <h1 className="mt-4 font-judul text-[25px] leading-8 text-grafit">
        Beri ulasan
      </h1>

      <div className="mt-3 border-b border-garis-buku pb-4">
        <p className="text-base font-bold text-grafit">
          {booking.mapel?.nama} {booking.mapel?.jenjang} bersama{" "}
          {booking.mentor?.nama}
        </p>
        {booking.jadwal && (
          <p className="mt-1 text-[13px] leading-[18px] text-grafit-pudar tabular-nums">
            {formatTanggal(booking.jadwal.tanggal)},{" "}
            {formatJamRentang(
              booking.jadwal.jamMulai,
              booking.jadwal.jamSelesai,
            )}
          </p>
        )}
      </div>

      {!bolehUlas ? (
        <div
          role="alert"
          className="mt-6 rounded-kontrol border border-merah-pena bg-merah-muda p-4"
        >
          <div className="flex items-start gap-2">
            <TriangleAlert
              className="mt-0.5 h-5 w-5 shrink-0 text-merah-pena"
              aria-hidden="true"
            />
            <div>
              <h2 className="text-sm font-semibold text-merah-pena">
                Sesi belum dapat diulas
              </h2>
              <p className="mt-1 text-sm text-grafit">
                Ulasan hanya bisa dikirim setelah sesi selesai dan kamu hadir.
              </p>
              <Button variant="sekunder" to="/siswa/booking" className="mt-4">
                Kembali
              </Button>
            </div>
          </div>
        </div>
      ) : (
        <form
          onSubmit={handleSubmit}
          noValidate
          className="mt-6 rounded-kontrol border border-garis-buku bg-putih p-6"
        >
          <div ref={ringkasanRef}>
            <ErrorSummary
              title="Tidak bisa mengirim ulasan"
              items={summaryItems}
            />
          </div>

          <InputRating
            id="penilaian-sesi"
            label="Penilaian"
            value={skor}
            onChange={(nilaiBaru) => {
              setSkor(nilaiBaru);
              setFieldErrors((lama) => ({ ...lama, skor: "" }));
              setSummaryItems([]);
            }}
            error={fieldErrors.skor}
            required
            disabled={mengirim}
          />

          <Field
            id="komentar-ulasan"
            as="textarea"
            rows={4}
            label="Ulasan"
            helperText="Ceritakan pengalaman belajarmu pada sesi ini (maksimal 1000 karakter)."
            value={ulasan}
            onChange={(event) => {
              setUlasan(event.target.value);
              if (fieldErrors.ulasan) {
                setFieldErrors((lama) => ({
                  ...lama,
                  ulasan: validasiUlasan(event.target.value),
                }));
              }
            }}
            onBlur={(event) => {
              const galat = validasiUlasan(event.target.value);
              setFieldErrors((lama) => ({ ...lama, ulasan: galat }));
            }}
            error={fieldErrors.ulasan}
            disabled={mengirim}
            className="mt-4"
          />

          <div className="mt-4 flex flex-wrap items-center gap-2">
            <Button type="submit" variant="utama" isLoading={mengirim}>
              Kirim ulasan
            </Button>
            <Button variant="sekunder" to="/siswa/booking">
              Kembali
            </Button>
          </div>
        </form>
      )}
    </section>
  );
}
