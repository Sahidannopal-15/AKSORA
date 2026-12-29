import { useState } from "react";

export const H1 = "font-judul text-[25px] leading-8 text-grafit md:text-[31px] md:leading-9";

export function useKirim(aksi) {
  const [isLoading, setIsLoading] = useState(false);
  const [galat, setGalat] = useState([]);

  async function kirim(event) {
    event.preventDefault();
    const form = event.currentTarget;
    setIsLoading(true);
    setGalat([]);
    try {
      await aksi(Object.fromEntries(new FormData(form)), form);
    } catch (err) {
      setGalat([{ message: err.detail || err.message }]);
    } finally {
      setIsLoading(false);
    }
  }

  return { kirim, isLoading, galat };
}

export function Kerangka({ judul, children }) {
  return (
    <main className="min-h-dvh bg-kertas px-4 py-10">
      <div className="mx-auto max-w-sm">
        <h1 className={`${H1} mb-6`}>{judul}</h1>
        {children}
      </div>
    </main>
  );
}
