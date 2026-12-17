import { useEffect, useRef } from "react";
import { Check, X, TriangleAlert } from "lucide-react";

export function Toast({
  message,
  variant = "info",
  onClose = () => {},
  duration = 5000,
}) {
  const onCloseRef = useRef(onClose);

  useEffect(() => {
    onCloseRef.current = onClose;
  }, [onClose]);

  useEffect(() => {
    if (!message) return undefined;

    const timer = window.setTimeout(() => onCloseRef.current(), duration);
    return () => window.clearTimeout(timer);
  }, [message, duration]);

  if (!message) return null;

  const Icon = variant === "error" ? TriangleAlert : Check;

  return (
    <div
      role="status"
      aria-live="polite"
      className="fixed bottom-20 left-1/2 z-50 w-[min(92vw,28rem)] -translate-x-1/2 rounded-kontrol border border-garis-buku bg-putih px-4 py-3 text-sm text-grafit shadow-[0_8px_24px_rgb(52_59_73_/_0.18)] md:bottom-6"
    >
      <div className="flex items-start gap-2">
        <Icon
          className={`mt-0.5 h-4 w-4 shrink-0 ${
            variant === "error" ? "text-merah-pena" : "text-status-selesai"
          }`}
          aria-hidden="true"
        />
        <p className="flex-1">{message}</p>
        <button
          type="button"
          onClick={onClose}
          aria-label="Tutup kabar"
          className="rounded-kecil p-1 text-grafit-pudar hover:bg-kertas hover:text-grafit"
        >
          <X className="h-4 w-4" aria-hidden="true" />
        </button>
      </div>
    </div>
  );
}