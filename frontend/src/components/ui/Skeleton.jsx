export function Skeleton({ className = "", label = "Memuat" }) {
  return (
    <div
      role="status"
      className={`animate-pulse rounded-kontrol bg-grafit-terang/40 ${className}`}
    >
      <span className="sr-only">{label}</span>
    </div>
  );
}