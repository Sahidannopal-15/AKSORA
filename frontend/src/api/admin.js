import { api } from "./client.js";

function normalisasiDaftar(data) {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.data)) return data.data;
  return [];
}

export async function daftarMentorAdmin() {
  const { data } = await api.get("/admin/mentors");
  return normalisasiDaftar(data);
}

export async function verifikasiMentorAdmin(id) {
  const { data } = await api.patch(`/admin/mentors/${id}/verifikasi`);
  return data ?? null;
}

export async function cabutVerifikasiMentorAdmin(id) {
  const { data } = await api.patch(`/admin/mentors/${id}/cabut-verifikasi`);
  return data ?? null;
}

export async function daftarPenggunaAdmin() {
  const { data } = await api.get("/admin/users");
  return normalisasiDaftar(data);
}

export async function ubahStatusPenggunaAdmin(id, aktif) {
  const { data } = await api.patch(`/admin/users/${id}/status`, {
    aktif: Boolean(aktif),
  });
  return data ?? null;
}

export async function daftarMapelAdmin() {
  const { data } = await api.get("/mapel");
  return normalisasiDaftar(data);
}

export async function tambahMapelAdmin({ nama, jenjang }) {
  const payload = { nama: (nama ?? "").trim(), jenjang };
  const { data } = await api.post("/admin/mapel", payload);
  return data ?? null;
}

export async function ubahMapelAdmin(id, { nama, jenjang }) {
  const payload = { nama: (nama ?? "").trim(), jenjang };
  const { data } = await api.put(`/admin/mapel/${id}`, payload);
  return data ?? null;
}

export async function hapusMapelAdmin(id) {
  await api.delete(`/admin/mapel/${id}`);
}

export async function ambilLaporanAdmin() {
  const { data } = await api.get("/admin/laporan");
  return data ?? null;
}
