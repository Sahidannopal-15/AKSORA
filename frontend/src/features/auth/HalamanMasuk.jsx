import { Navigate, useLocation } from "react-router-dom";
import { masuk } from "../../api/auth.js";
import { useAuth } from "../../auth/useAuth.js";
import { Button } from "../../components/ui/Button.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Kerangka } from "./bersama.jsx";
import { useKirim } from "./useKirim.js";

export function HalamanMasuk() {
  const { user, login } = useAuth();
  const { state } = useLocation();
  const { kirim, isLoading, galat } = useKirim(async (data) => {
    await login(await masuk(data));
  });

  if (user) return <Navigate to={`/${user.role.toLowerCase()}`} replace />;

  return (
    <Kerangka judul="Masuk ke Aksora">
      {state?.terdaftar && (
        <p role="status" className="mb-4 text-sm text-grafit">
          Akun dibuat. Silakan masuk.
        </p>
      )}
      <ErrorSummary title="Belum bisa masuk" items={galat} />
      <form onSubmit={kirim}>
        <Field label="Email" name="email" type="email" autoComplete="email" required />
        <Field label="Kata sandi" name="password" type="password" autoComplete="current-password" required />
        <Button type="submit" isLoading={isLoading} className="w-full">
          Masuk
        </Button>
      </form>
      <Button variant="teks" to="/daftar" className="mt-4">
        Belum punya akun? Daftar
      </Button>
    </Kerangka>
  );
}
