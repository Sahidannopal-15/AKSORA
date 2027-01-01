import { api } from "./client.js";

/** Menjaga bentuk respons tetap daftar, walau backend membungkusnya dalam { data }. */
function normalisasiDaftar(data) {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.data)) return data.data;
  return [];
}

export async function cariMentor({ mapelId, jenjang } = {}) {
  const params = {};
  if (mapelId) params.mapelId = mapelId;
  if (jenjang) params.jenjang = jenjang;

  const { data } = await api.get("/mentors", { params });
  return normalisasiDaftar(data);
}

export async function ambilMentor(id) {
  const { data } = await api.get(`/mentors/${id}`);
  return data;
}

export async function ambilDaftarMapel() {
  const { data } = await api.get("/mapel");
  return normalisasiDaftar(data);
}
