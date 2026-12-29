import { api } from "./client.js";

export const daftar = (data) => api.post("/auth/register", data);
export const masuk = async (data) => (await api.post("/auth/login", data)).data.token;
export const ubahProfil = (nama) => api.put("/me", { nama });
export const ubahPassword = (data) => api.put("/me/password", data);
