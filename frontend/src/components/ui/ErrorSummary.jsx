import { TriangleAlert } from "lucide-react";

export function ErrorSummary({ title = "Perbaiki halaman ini", items = [] }) {
  if (items.length === 0) return null;

  return (
    <div
      role="alert"
      tabIndex={-1}
      className="mb-6 rounded-kontrol border border-merah-pena bg-merah-muda p-4 focus:outline-none"
    >
      <div className="flex items-start gap-2">
        <TriangleAlert
          className="mt-0.5 h-5 w-5 shrink-0 text-merah-pena"
          aria-hidden="true"
        />
        <div>
          <h2 className="text-sm font-semibold text-merah-pena">{title}</h2>
          <ul className="mt-2 space-y-1 text-sm text-grafit">
            {items.map((item, index) => (
              <li key={`${item.field ?? "item"}-${index}`}>
                {item.field ? (
                  <a className="underline underline-offset-2" href={`#${item.field}`}>
                    {item.message}
                  </a>
                ) : (
                  item.message
                )}
              </li>
            ))}
          </ul>
        </div>
      </div>
    </div>
  );
}