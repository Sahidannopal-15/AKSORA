import { api } from "./client.js";
import { ApiError } from "../lib/errors.js";
import * as mock from "./mock/jadwalMock.js";

const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";

export async function jadwalTersedia(mentorId) {
  if (USE_MOCK) return mock.daftar().filter((slot) => slot.status === "TERSEDIA");
  const { data } = await api.get(`/mentors/${mentorId}/jadwal`);
  return data;
}

export async function jadwalSaya() {
  if (USE_MOCK) return mock.daftar();
  const { data } = await api.get("/mentor/jadwal");
  return data;
}

export async function tambahJadwal(slot) {
  if (USE_MOCK) return mock.tambah(slot, ApiError);
  const { data } = await api.post("/mentor/jadwal", slot);
  return data;
}

export async function hapusJadwal(id) {
  if (USE_MOCK) return mock.hapus(id);
  await api.delete(`/mentor/jadwal/${id}`);
}
