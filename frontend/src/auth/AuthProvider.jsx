import { useCallback, useEffect, useMemo, useState } from "react";
import { api, TOKEN_KEY } from "../api/client.js";
import { getUserMock } from "../api/mock/akunMock.js";
import { AuthContext } from "./AuthContext.js";

const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";

// Memuat sesi awal dari /me (atau data mock) adalah sinkronisasi eksternal yang disengaja.
/* oxlint-disable react/set-state-in-effect */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [isLoading, setIsLoading] = useState(
    () => USE_MOCK || Boolean(localStorage.getItem(TOKEN_KEY)),
  );
  const [error, setError] = useState(null);

  const loadUser = useCallback(async () => {
    if (USE_MOCK) {
      const data = getUserMock(window.location.search);
      setUser(data);
      setIsLoading(false);
      return data;
    }

    try {
      const { data } = await api.get("/me");
      setUser(data);
      return data;
    } catch (err) {
      if (err.status === 401) {
        localStorage.removeItem(TOKEN_KEY);
        setUser(null);
      } else {
        setError(err);
      }
      return null;
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    if (USE_MOCK || localStorage.getItem(TOKEN_KEY)) loadUser();
  }, [loadUser]);

  const login = useCallback(
    async (token) => {
      localStorage.setItem(TOKEN_KEY, token);
      setIsLoading(true);
      await loadUser();
    },
    [loadUser],
  );

  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    setUser(null);
    setError(null);
    window.location.assign("/masuk");
  }, []);

  const value = useMemo(
    () => ({
      user,
      isAuthenticated: Boolean(user),
      isLoading,
      error,
      login,
      logout,
      refresh: loadUser,
    }),
    [user, isLoading, error, login, logout, loadUser],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}