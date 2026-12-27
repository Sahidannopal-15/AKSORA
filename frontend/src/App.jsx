import { Navigate, Route, Routes } from "react-router-dom";
import { ProtectedRoute } from "./auth/ProtectedRoute.jsx";
import { AppShell } from "./layouts/AppShell.jsx";
import { AccountPlaceholder } from "./pages/AccountPlaceholder.jsx";
import { Landing } from "./pages/Landing.jsx";
import { PlaceholderPage } from "./pages/PlaceholderPage.jsx";
import { PublicPlaceholder } from "./pages/PublicPlaceholder.jsx";
import { HalamanCariMentor } from "./features/pencarian/HalamanCariMentor.jsx";
import { HalamanDetailMentor } from "./features/pencarian/HalamanDetailMentor.jsx";
import { HalamanBookingSaya } from "./features/booking/HalamanBookingSaya.jsx";
import { HalamanPermintaan } from "./features/booking/HalamanPermintaan.jsx";
import { HalamanProfilMentor } from "./features/mentor/HalamanProfilMentor.jsx";

function placeholderRoute(title, description) {
  return <PlaceholderPage title={title} description={description} />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Landing />} />
      <Route path="/masuk" element={<PublicPlaceholder />} />
      <Route path="/daftar" element={<PublicPlaceholder daftar />} />

      <Route
        element={
          <ProtectedRoute>
            <AppShell />
          </ProtectedRoute>
        }
      >
        <Route path="/akun" element={<AccountPlaceholder />} />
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
        <Route
          path="/mentor/jadwal"
          element={placeholderRoute(
            "Jadwal",
            "Pengelolaan slot jadwal mentor akan dibangun pada F4.",
          )}
        />
        <Route path="/mentor/permintaan" element={<HalamanPermintaan />} />
        <Route path="/mentor/profil" element={<HalamanProfilMentor />} />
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
        <Route
          path="/admin/mentor"
          element={placeholderRoute(
            "Verifikasi mentor",
            "Verifikasi dan pencabutan verifikasi mentor akan dibangun pada F9.",
          )}
        />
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