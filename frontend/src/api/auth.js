import { api } from "./client.js";

export const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";

export const daftar = async (data) => (USE_MOCK ? {} : api.post("/auth/register", data));
export const masuk = async (data) =>
  USE_MOCK ? "token-tiruan" : (await api.post("/auth/login", data)).data.token;
export const ubahProfil = async (nama) => (USE_MOCK ? {} : api.put("/me", { nama }));
export const ubahPassword = async (data) => (USE_MOCK ? {} : api.put("/me/password", data));
