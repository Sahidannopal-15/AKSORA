import { ShieldX } from "lucide-react";
import { Link, Navigate, Outlet } from "react-router-dom";
import { useAuth } from "./useAuth.js";
import { EmptyState } from "../components/ui/EmptyState.jsx";
import { Skeleton } from "../components/ui/Skeleton.jsx";

export function ProtectedRoute({ requiredRole, children }) {
  const { user, isLoading } = useAuth();

  if (isLoading) {
    return (
      <div className="flex min-h-dvh items-center justify-center bg-kertas">
        <Skeleton className="h-10 w-56 rounded-kontrol" label="Memuat" />
      </div>
    );
  }

  if (!user) return <Navigate to="/masuk" replace />;

  if (requiredRole && user.role !== requiredRole) {
    return (
      <div className="flex min-h-dvh items-center justify-center bg-kertas px-4">
        <EmptyState
          title="Akses ditolak"
          description="Kamu tidak punya akses ke halaman ini."
          icon={ShieldX}
          action={
            <Link
              to="/"
              className="inline-flex min-h-11 items-center rounded-kontrol bg-merah-pena px-4 text-sm font-medium text-putih hover:bg-merah-pena-hover"
            >
              Kembali ke beranda
            </Link>
          }
        />
      </div>
    );
  }

  return children ?? <Outlet />;
}