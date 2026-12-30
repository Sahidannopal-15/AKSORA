import { Navigate, useLocation, useNavigate } from "react-router-dom";
import { masuk, USE_MOCK } from "../../api/auth.js";
import { useAuth } from "../../auth/useAuth.js";
import { Button } from "../../components/ui/Button.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Kerangka, useKirim } from "./bersama.jsx";

export function HalamanMasuk() {
  const { user, login } = useAuth();
  const { state } = useLocation();
  const navigate = useNavigate();
  const { kirim, isLoading, galat } = useKirim(async (data) => {
    await login(await masuk(data));
    if (USE_MOCK) navigate("/");
  });

  // Di mode mock selalu ada user tiruan, jadi form tetap ditampilkan.
  if (user && !USE_MOCK) return <Navigate to={`/${user.role.toLowerCase()}`} replace />;

  return (
    <Kerangka judul="Masuk">
      {state?.terdaftar && (
        <p role="status" className="mb-4 text-sm text-grafit">Akun dibuat. Silakan masuk.</p>
      )}
      <ErrorSummary title="Belum bisa masuk" items={galat} />
      <form onSubmit={kirim}>
        <Field label="Email" name="email" type="email" autoComplete="email" required />
        <Field label="Kata sandi" name="password" type="password" autoComplete="current-password" required />
        <Button type="submit" isLoading={isLoading} className="w-full">Masuk</Button>
      </form>
      <Button variant="teks" to="/daftar" className="mt-4">Belum punya akun? Daftar</Button>
    </Kerangka>
  );
}
