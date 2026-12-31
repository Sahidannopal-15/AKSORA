import { api } from "./client.js";

export async function daftarKelasMentor() {
  const { data } = await api.get("/mentor/kelas");
  return data;
}

export async function buatKelas({ nama, jenjang }) {
  const { data } = await api.post("/mentor/kelas", { nama, jenjang });
  return data;
}

export async function tambahSiswaKelas(kelasId, email) {
  const { data } = await api.post(`/mentor/kelas/${kelasId}/siswa`, { email });
  return data;
}

export async function keluarkanSiswaKelas(kelasId, siswaId) {
  await api.delete(`/mentor/kelas/${kelasId}/siswa/${siswaId}`);
}

export async function daftarKelasSaya() {
  const { data } = await api.get("/siswa/kelas");
  return data;
}