import { Navigate } from "react-router-dom";
import { useAuth } from "../auth/useAuth.js";
import { Skeleton } from "../components/ui/Skeleton.jsx";

function homeFor(role) {
  if (role === "MENTOR") return "/mentor/jadwal";
  if (role === "ADMIN") return "/admin/mentor";
  return "/siswa/mentor";
}

export function Landing() {
  const { user, isLoading } = useAuth();

  if (isLoading) {
    return (
      <div className="flex min-h-dvh items-center justify-center bg-kertas">
        <Skeleton className="h-10 w-56 rounded-kontrol" label="Memuat" />
      </div>
    );
  }

  if (!user) return <Navigate to="/masuk" replace />;

  return <Navigate to={homeFor(user.role)} replace />;
}