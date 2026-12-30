import { api } from "./client.js";
import {
  batalMock,
  buatBookingMock,
  catatAbsensiMock,
  daftarBookingSayaMock,
  daftarPermintaanMock,
  konfirmasiMock,
  tolakMock,
} from "./mock/bookingMock.js";

const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";
const TUNDA_MS = 300;

function tunda() {
  return new Promise((resolve) => window.setTimeout(resolve, TUNDA_MS));
}

/** Menjaga bentuk respons tetap daftar, walau backend membungkusnya dalam { data }. */
function normalisasiDaftar(data) {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.data)) return data.data;
  return [];
}

export async function buatBooking({ jadwalId, mapelId }) {
  const payload = { jadwalId: Number(jadwalId), mapelId: Number(mapelId) };

  if (USE_MOCK) {
    await tunda();
    return buatBookingMock(payload);
  }

  const { data } = await api.post("/bookings", payload);
  return data ?? null;
}

export async function daftarBookingSaya() {
  if (USE_MOCK) {
    await tunda();
    return daftarBookingSayaMock();
  }

  const { data } = await api.get("/bookings");
  return normalisasiDaftar(data);
}

export async function daftarPermintaan() {
  if (USE_MOCK) {
    await tunda();
    return daftarPermintaanMock();
  }

  const { data } = await api.get("/bookings");
  return normalisasiDaftar(data);
}

export async function konfirmasi(id) {
  if (USE_MOCK) {
    await tunda();
    return konfirmasiMock(id);
  }

  const { data } = await api.patch(`/bookings/${id}/konfirmasi`);
  return data ?? null;
}

export async function tolak(id) {
  if (USE_MOCK) {
    await tunda();
    return tolakMock(id);
  }

  const { data } = await api.patch(`/bookings/${id}/tolak`);
  return data ?? null;
}

export async function batal(id) {
  if (USE_MOCK) {
    await tunda();
    return batalMock(id);
  }

  const { data } = await api.patch(`/bookings/${id}/batal`);
  return data ?? null;
}

export async function catatAbsensi(id, { status, catatan }) {
  const payload = { status, catatan: catatan ?? "" };

  if (USE_MOCK) {
    await tunda();
    return catatAbsensiMock(id, payload);
  }

  const { data } = await api.post(`/bookings/${id}/absensi`, payload);
  return data ?? null;
}