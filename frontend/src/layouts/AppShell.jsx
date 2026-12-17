import { useEffect, useMemo, useRef, useState } from "react";
import { Link, NavLink, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "../auth/useAuth.js";
import { getMenuItems } from "../routes/menu.js";

function initials(nama = "") {
  return (
    nama
      .trim()
      .split(/\s+/)
      .slice(0, 2)
      .map((part) => part.charAt(0).toUpperCase())
      .join("") || "A"
  );
}

function UserMenu() {
  const { user, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const menuRef = useRef(null);
  const buttonRef = useRef(null);

  useEffect(() => {
    if (!open) return undefined;

    function onKeyDown(event) {
      if (event.key === "Escape") {
        setOpen(false);
        buttonRef.current?.focus();
      }
    }

    function onPointerDown(event) {
      if (!menuRef.current?.contains(event.target)) setOpen(false);
    }

    document.addEventListener("keydown", onKeyDown);
    document.addEventListener("pointerdown", onPointerDown);

    return () => {
      document.removeEventListener("keydown", onKeyDown);
      document.removeEventListener("pointerdown", onPointerDown);
    };
  }, [open]);

  return (
    <div className="relative" ref={menuRef}>
      <button
        ref={buttonRef}
        type="button"
        onClick={() => setOpen((value) => !value)}
        aria-haspopup="menu"
        aria-expanded={open}
        className="flex h-11 w-11 items-center justify-center rounded-full bg-grafit text-sm font-semibold text-putih"
      >
        <span aria-hidden="true">{initials(user?.nama)}</span>
        <span className="sr-only">Menu akun</span>
      </button>

      {open && (
        <div
          role="menu"
          className="absolute right-0 z-50 mt-2 w-48 rounded-kontrol border border-garis-buku bg-putih p-1 shadow-[0_8px_24px_rgb(52_59_73_/_0.18)]"
        >
          <Link
            role="menuitem"
            to="/akun"
            onClick={() => setOpen(false)}
            className="block rounded-kecil px-3 py-3 text-sm text-grafit hover:bg-kertas"
          >
            Akun saya
          </Link>
          <button
            role="menuitem"
            type="button"
            onClick={() => {
              setOpen(false);
              logout();
            }}
            className="block w-full rounded-kecil px-3 py-3 text-left text-sm text-merah-pena hover:bg-merah-muda"
          >
            Keluar
          </button>
        </div>
      )}
    </div>
  );
}

export function AppShell() {
  const { user } = useAuth();
  const location = useLocation();
  const menuItems = useMemo(() => getMenuItems(user?.menu ?? []), [user?.menu]);

  const title = useMemo(() => {
    const exact = menuItems.find((item) => item.path === location.pathname);
    if (exact) return exact.label;

    const parent = menuItems.find((item) =>
      location.pathname.startsWith(`${item.path}/`),
    );
    return parent?.label ?? "Akun saya";
  }, [menuItems, location.pathname]);

  return (
    <div className="min-h-dvh bg-kertas text-grafit font-isi">
      <a
        href="#konten"
        className="sr-only focus:not-sr-only focus:fixed focus:left-4 focus:top-4 focus:z-50 focus:rounded-kontrol focus:bg-putih focus:px-4 focus:py-2 focus:text-sm focus:text-grafit focus:shadow-lg"
      >
        Lewati ke konten utama
      </a>

      <aside className="di-atas-grafit fixed inset-y-0 left-0 z-40 hidden w-60 flex-col bg-grafit md:flex">
        <Link to="/" className="flex h-16 items-center gap-2 px-5">
          <span className="h-2 w-2 rounded-full bg-merah-pena" aria-hidden="true" />
          <span className="font-judul text-xl text-putih">Aksora</span>
        </Link>

        <nav aria-label="Menu utama" className="flex-1 overflow-y-auto px-3 py-2">
          {menuItems.length === 0 ? (
            <p className="px-3 py-4 text-sm text-grafit-terang">Menu tidak tersedia.</p>
          ) : (
            <ul className="space-y-1">
              {menuItems.map((item) => (
                <li key={item.id}>
                  <NavLink
                    to={item.path}
                    className={({ isActive }) =>
                      `relative flex items-center gap-3 rounded-kontrol border-l-4 px-3 py-2.5 text-sm transition-colors ${
                        isActive
                          ? "border-merah-pena bg-grafit-pudar font-bold text-putih"
                          : "border-transparent text-grafit-terang hover:bg-grafit-pudar/60 hover:text-putih"
                      }`
                    }
                  >
                    <item.icon className="h-5 w-5 shrink-0" aria-hidden="true" />
                    <span className="truncate">{item.label}</span>
                  </NavLink>
                </li>
              ))}
            </ul>
          )}
        </nav>
      </aside>

      <div className="md:pl-60">
        <header className="sticky top-0 z-30 border-b border-garis-buku bg-putih">
          <div className="mx-auto flex h-16 max-w-[1120px] items-center justify-between gap-4 px-4 md:px-8">
            <p className="font-judul text-xl text-grafit">{title}</p>
            <UserMenu />
          </div>
        </header>

        <main
          id="konten"
          tabIndex={-1}
          className="mx-auto w-full max-w-[1120px] px-4 pb-24 pt-6 outline-none md:px-8 md:pb-10 md:pt-8"
        >
          <Outlet />
        </main>
      </div>

      {menuItems.length > 0 && (
        <nav
          aria-label="Menu utama"
          className="di-atas-grafit fixed inset-x-0 bottom-0 z-40 bg-grafit md:hidden"
        >
          <div
            className={`grid ${
              menuItems.length === 5 ? "grid-cols-5" : "grid-cols-4"
            }`}
          >
            {menuItems.map((item) => (
              <NavLink
                key={item.id}
                to={item.path}
                className={({ isActive }) =>
                  `flex flex-col items-center gap-1 px-2 py-2 text-[13px] ${
                    isActive ? "font-bold text-putih" : "text-grafit-terang"
                  }`
                }
              >
                <item.icon className="h-5 w-5" aria-hidden="true" />
                <span className="truncate">{item.label}</span>
              </NavLink>
            ))}
          </div>
        </nav>
      )}
    </div>
  );
}