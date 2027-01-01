import { useId, useState } from "react";
import { TriangleAlert } from "lucide-react";

const controlBase =
  "w-full rounded-kontrol border bg-putih px-3 py-2 text-sm text-grafit placeholder:text-grafit-pudar focus:outline-none focus:ring-2 focus:ring-grafit/20 disabled:cursor-not-allowed disabled:bg-kertas";

export function Field({
  as = "input",
  type,
  label,
  helperText,
  error,
  required = false,
  id,
  options = [],
  rows = 3,
  className = "",
  controlClassName = "",
  ...rest
}) {
  const generatedId = useId();
  const fieldId = id ?? generatedId;
  const helperId = `${fieldId}-helper`;
  const errorId = `${fieldId}-error`;
  const [lihatSandi, setLihatSandi] = useState(false);
  const isPassword = as === "input" && type === "password";
  const describedBy =
    [helperText ? helperId : null, error ? errorId : null].filter(Boolean).join(" ") ||
    undefined;

  const { placeholder, ...controlProps } = rest;
  const controlClass = `${controlBase} ${
    error ? "border-2 border-merah-pena" : "border border-garis-kontrol"
  } ${isPassword ? "pr-24" : ""} ${controlClassName}`;

  let control;

  if (as === "select") {
    control = (
      <select
        id={fieldId}
        className={controlClass}
        aria-invalid={error ? true : undefined}
        aria-describedby={describedBy}
        required={required}
        {...controlProps}
      >
        <option value="">{placeholder ?? "Pilih"}</option>
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    );
  } else if (as === "textarea") {
    control = (
      <textarea
        id={fieldId}
        rows={rows}
        className={controlClass}
        placeholder={placeholder}
        aria-invalid={error ? true : undefined}
        aria-describedby={describedBy}
        required={required}
        {...controlProps}
      />
    );
  } else if (isPassword) {
    control = (
      <div className="relative">
        <input
          id={fieldId}
          type={lihatSandi ? "text" : "password"}
          className={controlClass}
          placeholder={placeholder}
          aria-invalid={error ? true : undefined}
          aria-describedby={describedBy}
          required={required}
          {...controlProps}
        />
        <button
          type="button"
          onClick={() => setLihatSandi((nilai) => !nilai)}
          className="absolute inset-y-0 right-0 flex min-h-11 items-center px-3 text-[13px] font-medium text-grafit underline underline-offset-2 hover:text-merah-pena"
        >
          {lihatSandi ? "Sembunyikan" : "Tampilkan"}
        </button>
      </div>
    );
  } else {
    control = (
      <input
        id={fieldId}
        type={type}
        className={controlClass}
        placeholder={placeholder}
        aria-invalid={error ? true : undefined}
        aria-describedby={describedBy}
        required={required}
        {...controlProps}
      />
    );
  }

  return (
    <div className={className}>
      <label htmlFor={fieldId} className="block text-sm font-medium text-grafit">
        {label}
        {required && <span className="text-grafit-pudar"> (wajib)</span>}
      </label>
      {helperText && (
        <p id={helperId} className="mt-1 text-sm text-grafit-pudar">
          {helperText}
        </p>
      )}
      <div className="mt-1">{control}</div>
      <div className="min-h-5">
        {error && (
          <p
            id={errorId}
            role="alert"
            className="flex items-start gap-1.5 text-sm text-merah-pena"
          >
            <TriangleAlert className="mt-0.5 h-4 w-4 shrink-0" aria-hidden="true" />
            <span>{error}</span>
          </p>
        )}
      </div>
    </div>
  );
}
