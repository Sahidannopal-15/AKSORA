import { Navigate, Route, Routes } from "react-router-dom";
import { ProtectedRoute } from "./auth/ProtectedRoute.jsx";
import { AppShell } from "./layouts/AppShell.jsx";
import { Landing } from "./pages/Landing.jsx";
import { HalamanMasuk } from "./features/auth/HalamanMasuk.jsx";
import { HalamanDaftar } from "./features/auth/HalamanDaftar.jsx";
import { HalamanAkun } from "./features/auth/HalamanAkun.jsx";
import { PlaceholderPage } from "./pages/PlaceholderPage.jsx";
import { HalamanJadwal } from "./features/jadwal/HalamanJadwal.jsx";
import { HalamanCariMentor } from "./features/pencarian/HalamanCariMentor.jsx";
import { HalamanDetailMentor } from "./features/pencarian/HalamanDetailMentor.jsx";
import { HalamanBookingSaya } from "./features/booking/HalamanBookingSaya.jsx";
import { HalamanPermintaan } from "./features/booking/HalamanPermintaan.jsx";
import { HalamanProfilMentor } from "./features/mentor/HalamanProfilMentor.jsx";
import { HalamanBeriUlasan } from "./features/rating/HalamanBeriUlasan.jsx";
import { HalamanVerifikasiMentor } from "./features/admin/HalamanVerifikasiMentor.jsx";
import { HalamanPengguna } from "./features/admin/HalamanPengguna.jsx";
import { HalamanMapelAdmin } from "./features/admin/HalamanMapelAdmin.jsx";
import { HalamanLaporan } from "./features/admin/HalamanLaporan.jsx";
import { HalamanBayar } from "./features/pembayaran/HalamanBayar.jsx";
import { HalamanPembayaran } from "./features/pembayaran/HalamanPembayaran.jsx";
import { HalamanKelas } from "./features/kelas/HalamanKelas.jsx";
import { HalamanKelasSaya } from "./features/kelas/HalamanKelasSaya.jsx";

function placeholderRoute(title, description) {
  return <PlaceholderPage title={title} description={description} />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Landing />} />
      <Route path="/masuk" element={<HalamanMasuk />} />
      <Route path="/daftar" element={<HalamanDaftar />} />

      <Route
        element={
          <ProtectedRoute>
            <AppShell />
          </ProtectedRoute>
        }
      >
        <Route path="/akun" element={<HalamanAkun />} />
      </Route>

      <Route
        element={
          <ProtectedRoute requiredRole="SISWA">
            <AppShell />
          </ProtectedRoute>
        }
      >
        <Route path="/siswa" element={<Navigate to="/siswa/mentor" replace />} />
        <Route path="/siswa/mentor" element={<HalamanCariMentor />} />
        <Route
          path="/siswa/mentor/:id"
          element={<HalamanDetailMentor />}
        />
        <Route path="/siswa/booking" element={<HalamanBookingSaya />} />
        <Route
          path="/siswa/booking/:id/ulasan"
          element={<HalamanBeriUlasan />}
        />
        <Route path="/siswa/booking/:id/bayar" element={<HalamanBayar />} />
        <Route path="/siswa/pembayaran" element={<HalamanPembayaran />} />
        <Route path="/siswa/kelas" element={<HalamanKelasSaya />} />
        <Route
          path="/siswa/*"
          element={placeholderRoute(
            "Halaman dalam pengembangan",
            "Halaman ini belum terhubung ke fitur.",
          )}
        />
      </Route>

      <Route
        element={
          <ProtectedRoute requiredRole="MENTOR">
            <AppShell />
          </ProtectedRoute>
        }
      >
        <Route path="/mentor" element={<Navigate to="/mentor/jadwal" replace />} />
        <Route path="/mentor/jadwal" element={<HalamanJadwal />} />
        <Route path="/mentor/permintaan" element={<HalamanPermintaan />} />
        <Route path="/mentor/profil" element={<HalamanProfilMentor />} />
        <Route path="/mentor/kelas" element={<HalamanKelas />} />
        <Route
          path="/mentor/*"
          element={placeholderRoute(
            "Halaman dalam pengembangan",
            "Halaman ini belum terhubung ke fitur.",
          )}
        />
      </Route>

      <Route
        element={
          <ProtectedRoute requiredRole="ADMIN">
            <AppShell />
          </ProtectedRoute>
        }
      >
        <Route path="/admin" element={<Navigate to="/admin/mentor" replace />} />
        <Route path="/admin/mentor" element={<HalamanVerifikasiMentor />} />
        <Route path="/admin/pengguna" element={<HalamanPengguna />} />
        <Route path="/admin/mapel" element={<HalamanMapelAdmin />} />
        <Route path="/admin/laporan" element={<HalamanLaporan />} />
        <Route
          path="/admin/*"
          element={placeholderRoute(
            "Halaman dalam pengembangan",
            "Halaman ini belum terhubung ke fitur.",
          )}
        />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}