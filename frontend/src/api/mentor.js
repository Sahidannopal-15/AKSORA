import { api } from "./client.js";

export async function ambilProfilMentor() {
  const { data } = await api.get("/mentor/profil");
  return data;
}

export async function ubahProfilMentor({ bio, tarifPerJam }) {
  const { data } = await api.put("/mentor/profil", { bio, tarifPerJam });
  return data;
}

export async function tambahMapelMentor(mapelId) {
  const { data } = await api.post(`/mentor/mapel/${mapelId}`);
  return data;
}

export async function hapusMapelMentor(mapelId) {
  const { data } = await api.delete(`/mentor/mapel/${mapelId}`);
  return data;
}
