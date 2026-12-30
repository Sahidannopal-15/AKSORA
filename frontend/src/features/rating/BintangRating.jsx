import { useId } from "react";
import { Star, TriangleAlert } from "lucide-react";

const SKOR_PILIHAN = [1, 2, 3, 4, 5];

/**
 * Tampilan bintang Grafit disertai teks nilai ("5 dari 5") sesuai DESIGN.md 4.6.
 */
export function BintangRating({ skor }) {
  const nilai = Math.max(0, Math.min(5, Math.round(Number(skor) || 0)));

  return (
    <span className="inline-flex items-center gap-1.5 text-sm text-grafit">
      <span className="inline-flex items-center gap-0.5" aria-hidden="true">
        {SKOR_PILIHAN.map((item) => (
          <Star
            key={item}
            className={`h-4 w-4 ${
              item <= nilai
                ? "fill-grafit text-grafit"
                : "fill-none text-garis-kontrol"
            }`}
          />
        ))}
      </span>
      <span className="font-medium tabular-nums">{nilai} dari 5</span>
    </span>
  );
}

/**
 * Grup radio 1-5 yang bisa dioperasikan penuh dengan keyboard (DESIGN.md 4.6 & 8).
 */
export function InputRating({
  id,
  label = "Penilaian",
  value,
  onChange,
  error,
  required = true,
  disabled = false,
}) {
  const generatedId = useId();
  const groupId = id ?? generatedId;
  const errorId = `${groupId}-error`;
  const nilaiTerpilih = Number(value) || 0;

  return (
    <fieldset
      id={groupId}
      aria-describedby={error ? errorId : undefined}
      disabled={disabled}
    >
      <legend className="block text-sm font-medium text-grafit">
        {label}
        {required && <span className="text-grafit-pudar"> (wajib)</span>}
      </legend>
      <p className="mt-1 text-[13px] leading-[18px] text-grafit-pudar">
        Pilih nilai 1 sampai 5 bintang.
      </p>

      <div className="mt-2 flex flex-wrap items-center gap-2">
        {SKOR_PILIHAN.map((item) => {
          const aktif = nilaiTerpilih === item;
          const terisi = item <= nilaiTerpilih;

          return (
            <label
              key={item}
              className={`inline-flex min-h-11 min-w-11 cursor-pointer items-center justify-center gap-1.5 rounded-kontrol border px-3 py-2 text-sm font-medium transition-colors focus-within:outline-3 focus-within:outline-offset-2 focus-within:outline-grafit ${
                aktif
                  ? "border-2 border-grafit bg-kertas text-grafit"
                  : "border-garis-kontrol bg-putih text-grafit hover:bg-kertas"
              } ${disabled ? "cursor-not-allowed opacity-60" : ""}`}
            >
              <input
                type="radio"
                name={groupId}
                value={item}
                checked={aktif}
                onChange={() => onChange?.(item)}
                className="sr-only"
                aria-label={`${item} dari 5`}
              />
              <Star
                className={`h-4 w-4 shrink-0 ${
                  terisi
                    ? "fill-grafit text-grafit"
                    : "fill-none text-garis-kontrol"
                }`}
                aria-hidden="true"
              />
              <span className="tabular-nums">{item}</span>
            </label>
          );
        })}

        {nilaiTerpilih > 0 && (
          <span className="ml-1 text-sm text-grafit-pudar tabular-nums">
            {nilaiTerpilih} dari 5
          </span>
        )}
      </div>

      <div className="mt-1 min-h-5">
        {error && (
          <p
            id={errorId}
            role="alert"
            className="flex items-start gap-1.5 text-sm text-merah-pena"
          >
            <TriangleAlert
              className="mt-0.5 h-4 w-4 shrink-0"
              aria-hidden="true"
            />
            <span>{error}</span>
          </p>
        )}
      </div>
    </fieldset>
  );
}
