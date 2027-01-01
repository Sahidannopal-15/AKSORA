import { api } from "./client.js";

export const daftar = async (data) => api.post("/auth/register", data);
export const masuk = async (data) =>
  (await api.post("/auth/login", data)).data.token;
export const ubahProfil = async (nama) => api.put("/me", { nama });
export const ubahPassword = async (data) => api.put("/me/password", data);
