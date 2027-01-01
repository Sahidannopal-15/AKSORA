import { api } from "./client.js";

export async function jadwalTersedia(mentorId) {
  const { data } = await api.get(`/mentors/${mentorId}/jadwal`);
  return data;
}

export async function jadwalSaya() {
  const { data } = await api.get("/mentor/jadwal");
  return data;
}

export async function tambahJadwal(slot) {
  const { data } = await api.post("/mentor/jadwal", slot);
  return data;
}

export async function hapusJadwal(id) {
  await api.delete(`/mentor/jadwal/${id}`);
}
