import { Loader2 } from "lucide-react";

const VARIANT = {
  utama: "bg-merah-pena text-putih hover:bg-merah-pena-hover",
  sekunder: "border border-garis-kontrol bg-putih text-grafit hover:bg-kertas",
  merusak: "border border-merah-pena bg-putih text-merah-pena hover:bg-merah-muda",
  teks: "text-grafit underline underline-offset-2 hover:text-merah-pena",
};

export function Button({
  variant = "utama",
  isLoading = false,
  children,
  className = "",
  disabled,
  type = "button",
  ...props
}) {
  return (
    <button
      type={type}
      className={`inline-flex min-h-11 items-center justify-center gap-2 rounded-kontrol px-4 text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-grafit focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50 ${VARIANT[variant] ?? VARIANT.utama} ${className}`}
      disabled={disabled || isLoading}
      aria-busy={isLoading || undefined}
      {...props}
    >
      {isLoading && <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />}
      {isLoading && <span role="status" className="sr-only">Memproses</span>}
      {children}
    </button>
  );
}