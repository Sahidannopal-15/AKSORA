import { useState } from "react";
import { Navigate, useNavigate } from "react-router-dom";
import { daftar } from "../../api/auth.js";
import { useAuth } from "../../auth/useAuth.js";
import { Button } from "../../components/ui/Button.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Kerangka } from "./bersama.jsx";
import { useKirim } from "./useKirim.js";

const PERAN = [
  { value: "SISWA", label: "Siswa" },
  { value: "MENTOR", label: "Mentor" },
];
const JENJANG = ["SD", "SMP", "SMA", "UMUM"].map((j) => ({
  value: j,
  label: j === "UMUM" ? "Umum" : j,
}));

export function HalamanDaftar() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [peran, setPeran] = useState("SISWA");
  const { kirim, isLoading, galat } = useKirim(async (data) => {
    await daftar(data);
    navigate("/masuk", { state: { terdaftar: true } });
  });

  if (user) return <Navigate to={`/${user.role.toLowerCase()}`} replace />;

  return (
    <Kerangka judul="Daftar ke Aksora">
      <ErrorSummary title="Belum bisa mendaftar" items={galat} />
      <form onSubmit={kirim}>
        <Field
          as="select"
          label="Daftar sebagai"
          name="role"
          options={PERAN}
          value={peran}
          onChange={(e) => setPeran(e.target.value)}
          required
        />
        <Field label="Nama" name="nama" autoComplete="name" maxLength={120} required />
        <Field label="Email" name="email" type="email" autoComplete="email" required />
        <Field
          label="Kata sandi"
          name="password"
          type="password"
          autoComplete="new-password"
          helperText="8 sampai 72 karakter."
          minLength={8}
          maxLength={72}
          required
        />
        {peran === "SISWA" && (
          <>
            <Field as="select" label="Jenjang" name="jenjang" options={JENJANG} required />
            <Field label="Sekolah (opsional)" name="sekolah" maxLength={120} />
          </>
        )}
        <Button type="submit" isLoading={isLoading} className="w-full">
          Daftar
        </Button>
      </form>
      <Button variant="teks" to="/masuk" className="mt-4">
        Sudah punya akun? Masuk
      </Button>
    </Kerangka>
  );
}
