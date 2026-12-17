import { PlaceholderPage } from "./PlaceholderPage.jsx";

export function PublicPlaceholder({ daftar = false }) {
  return (
    <PlaceholderPage
      title={daftar ? "Daftar" : "Masuk"}
      description={
        daftar
          ? "Form pendaftaran sebagai Siswa atau Mentor akan dibangun pada F1."
          : "Form masuk akan dibangun pada F1. Kerangka aplikasi dan navigasi peran sudah siap."
      }
    />
  );
}