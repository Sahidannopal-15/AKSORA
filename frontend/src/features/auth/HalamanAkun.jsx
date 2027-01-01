import { useState } from "react";
import { ubahPassword, ubahProfil } from "../../api/auth.js";
import { useAuth } from "../../auth/useAuth.js";
import { Button } from "../../components/ui/Button.jsx";
import { ErrorSummary } from "../../components/ui/ErrorSummary.jsx";
import { Field } from "../../components/ui/Field.jsx";
import { Toast } from "../../components/ui/Toast.jsx";
import { H1, useKirim } from "./useKirim.js";

export function HalamanAkun() {
  const { user, refresh } = useAuth();
  const [kabar, setKabar] = useState("");
  const profil = useKirim(async ({ nama }) => {
    await ubahProfil(nama);
    await refresh();
    setKabar("Perubahan disimpan.");
  });
  const sandi = useKirim(async (data, form) => {
    await ubahPassword(data);
    form.reset();
    setKabar("Kata sandi diubah.");
  });

  return (
    <div className="max-w-sm">
      <h1 className={H1}>Akun saya</h1>
      <p className="mt-1 mb-6 text-sm text-grafit-pudar">{user.email}</p>

      <ErrorSummary title="Perubahan belum tersimpan" items={profil.galat} />
      <form onSubmit={profil.kirim} className="mb-8">
        <Field label="Nama" name="nama" defaultValue={user.nama} maxLength={120} required />
        <Button type="submit" isLoading={profil.isLoading}>
          Simpan perubahan
        </Button>
      </form>

      <ErrorSummary title="Kata sandi belum berubah" items={sandi.galat} />
      <form onSubmit={sandi.kirim}>
        <Field label="Kata sandi lama" name="passwordLama" type="password" autoComplete="current-password" required />
        <Field
          label="Kata sandi baru"
          name="passwordBaru"
          type="password"
          autoComplete="new-password"
          helperText="8 sampai 72 karakter."
          minLength={8}
          maxLength={72}
          required
        />
        <Button type="submit" variant="sekunder" isLoading={sandi.isLoading}>
          Ubah kata sandi
        </Button>
      </form>

      <Toast message={kabar} onClose={() => setKabar("")} />
    </div>
  );
}
