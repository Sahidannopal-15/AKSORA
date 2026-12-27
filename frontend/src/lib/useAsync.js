import { useCallback, useEffect, useRef, useState } from "react";

/**
 * Memuat data dari sebuah fungsi async dan mengungkapkan status pemuatan.
 * Hasil sebuah permintaan yang sudah kedaluwarsa (komponen unmount atau
 * dependency berubah) diabaikan, sehingga tidak ada state update setelah
 * komponen hilang.
 */
export function useAsync(load, deps = []) {
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);
  const [reloadToken, setReloadToken] = useState(0);

  const loadRef = useRef(load);

  useEffect(() => {
    loadRef.current = load;
  }, [load]);

  // Memuat data di effect adalah sinkronisasi eksternal yang disengaja:
  // setState di sini hanya menandai permintaan yang sedang berjalan.
  useEffect(() => {
    let masihTerpakai = true;

    // oxlint-disable-next-line react/set-state-in-effect
    setLoading(true);
    // oxlint-disable-next-line react/set-state-in-effect
    setError(null);

    Promise.resolve()
      .then(() => loadRef.current())
      .then((hasil) => {
        if (!masihTerpakai) return;
        setData(hasil);
        setError(null);
        setLoading(false);
      })
      .catch((gagal) => {
        if (!masihTerpakai) return;
        setError(gagal);
        setLoading(false);
      });

    return () => {
      masihTerpakai = false;
    };
    // oxlint-disable-next-line react-hooks/exhaustive-deps
  }, [reloadToken, ...deps]);

  const reload = useCallback(() => setReloadToken((nilai) => nilai + 1), []);

  return { data, error, loading, reload };
}