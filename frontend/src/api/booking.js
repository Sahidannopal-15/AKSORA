import { api } from "./client.js";

/** Menjaga bentuk respons tetap daftar, walau backend membungkusnya dalam { data }. */
function normalisasiDaftar(data) {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.data)) return data.data;
  return [];
}

export async function buatBooking({ jadwalId, mapelId }) {
  const payload = { jadwalId: Number(jadwalId), mapelId: Number(mapelId) };
  const { data } = await api.post("/bookings", payload);
  return data ?? null;
}

export async function daftarBookingSaya() {
  const { data } = await api.get("/bookings");
  return normalisasiDaftar(data);
}

export async function detailBooking(id) {
  const { data } = await api.get(`/bookings/${id}`);
  return data ?? null;
}

export async function daftarPermintaan() {
  const { data } = await api.get("/bookings");
  return normalisasiDaftar(data);
}

export async function konfirmasi(id) {
  const { data } = await api.patch(`/bookings/${id}/konfirmasi`);
  return data ?? null;
}

export async function tolak(id) {
  const { data } = await api.patch(`/bookings/${id}/tolak`);
  return data ?? null;
}

export async function batal(id) {
  const { data } = await api.patch(`/bookings/${id}/batal`);
  return data ?? null;
}

export async function catatAbsensi(id, { status, catatan }) {
  const payload = { status, catatan: catatan ?? "" };
  const { data } = await api.post(`/bookings/${id}/absensi`, payload);
  return data ?? null;
}
