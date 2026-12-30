import { api } from "./client.js";
import {
  ambilLaporanAdminMock,
  cabutVerifikasiMentorAdminMock,
  daftarMapelAdminMockFn,
  daftarMentorAdminMockFn,
  daftarPenggunaAdminMockFn,
  hapusMapelAdminMock,
  tambahMapelAdminMock,
  ubahMapelAdminMock,
  ubahStatusPenggunaAdminMock,
  verifikasiMentorAdminMock,
} from "./mock/adminMock.js";

const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";
const TUNDA_MS = 300;

function tunda() {
  return new Promise((resolve) => window.setTimeout(resolve, TUNDA_MS));
}

function normalisasiDaftar(data) {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.data)) return data.data;
  return [];
}

export async function daftarMentorAdmin() {
  if (USE_MOCK) {
    await tunda();
    return daftarMentorAdminMockFn();
  }

  const { data } = await api.get("/admin/mentors");
  return normalisasiDaftar(data);
}

export async function verifikasiMentorAdmin(id) {
  if (USE_MOCK) {
    await tunda();
    return verifikasiMentorAdminMock(id);
  }

  const { data } = await api.patch(`/admin/mentors/${id}/verifikasi`);
  return data ?? null;
}

export async function cabutVerifikasiMentorAdmin(id) {
  if (USE_MOCK) {
    await tunda();
    return cabutVerifikasiMentorAdminMock(id);
  }

  const { data } = await api.patch(`/admin/mentors/${id}/cabut-verifikasi`);
  return data ?? null;
}

export async function daftarPenggunaAdmin() {
  if (USE_MOCK) {
    await tunda();
    return daftarPenggunaAdminMockFn();
  }

  const { data } = await api.get("/admin/users");
  return normalisasiDaftar(data);
}

export async function ubahStatusPenggunaAdmin(id, aktif) {
  if (USE_MOCK) {
    await tunda();
    return ubahStatusPenggunaAdminMock(id, aktif);
  }

  const { data } = await api.patch(`/admin/users/${id}/status`, {
    aktif: Boolean(aktif),
  });
  return data ?? null;
}

export async function daftarMapelAdmin() {
  if (USE_MOCK) {
    await tunda();
    return daftarMapelAdminMockFn();
  }

  const { data } = await api.get("/mapel");
  return normalisasiDaftar(data);
}

export async function tambahMapelAdmin({ nama, jenjang }) {
  const payload = { nama: (nama ?? "").trim(), jenjang };

  if (USE_MOCK) {
    await tunda();
    return tambahMapelAdminMock(payload);
  }

  const { data } = await api.post("/admin/mapel", payload);
  return data ?? null;
}

export async function ubahMapelAdmin(id, { nama, jenjang }) {
  const payload = { nama: (nama ?? "").trim(), jenjang };

  if (USE_MOCK) {
    await tunda();
    return ubahMapelAdminMock(id, payload);
  }

  const { data } = await api.put(`/admin/mapel/${id}`, payload);
  return data ?? null;
}

export async function hapusMapelAdmin(id) {
  if (USE_MOCK) {
    await tunda();
    hapusMapelAdminMock(id);
    return;
  }

  await api.delete(`/admin/mapel/${id}`);
}

export async function ambilLaporanAdmin() {
  if (USE_MOCK) {
    await tunda();
    return ambilLaporanAdminMock();
  }

  const { data } = await api.get("/admin/laporan");
  return data ?? null;
}
