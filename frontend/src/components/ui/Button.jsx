import { Link } from "react-router-dom";
import { Loader2 } from "lucide-react";

const VARIANT = {
  utama: "bg-merah-pena text-putih hover:bg-merah-pena-hover",
  sekunder: "border border-garis-kontrol bg-putih text-grafit hover:bg-kertas",
  merusak: "bg-merah-pena text-putih hover:bg-merah-pena-hover",
  teks: "text-grafit underline underline-offset-2 hover:text-merah-pena",
};

const KELAS =
  "inline-flex min-h-11 items-center justify-center gap-2 rounded-kontrol px-4 text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-grafit focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50";

export function Button({
  variant = "utama",
  isLoading = false,
  children,
  className = "",
  disabled,
  type = "button",
  to,
  href,
  ...props
}) {
  const Tag = to ? Link : href ? "a" : "button";
  const asTautan = Boolean(to || href);

  return (
    <Tag
      className={`${KELAS} ${VARIANT[variant] ?? VARIANT.utama} ${className}`}
      {...(asTautan ? { to, href } : { type, disabled: disabled || isLoading })}
      aria-busy={isLoading || undefined}
      {...props}
    >
      {isLoading && <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />}
      {isLoading && <span role="status" className="sr-only">Memproses</span>}
      {children}
    </Tag>
  );
}
