import { api } from "./client.js";
import { ApiError } from "../lib/errors.js";
import {
  ambilMentorMock,
  daftarMapelMock,
  daftarMentorMock,
  filterMentor,
} from "./mock/pencarianMock.js";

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

export async function cariMentor({ mapelId, jenjang } = {}) {
  if (USE_MOCK) {
    await tunda();
    return filterMentor(daftarMentorMock, { mapelId, jenjang });
  }

  const params = {};
  if (mapelId) params.mapelId = mapelId;
  if (jenjang) params.jenjang = jenjang;

  const { data } = await api.get("/mentors", { params });
  return normalisasiDaftar(data);
}

export async function ambilMentor(id) {
  if (USE_MOCK) {
    await tunda();
    const mentor = ambilMentorMock(id);
    if (!mentor) {
      throw new ApiError(404, "Tidak ditemukan", "Mentor tidak ditemukan.");
    }
    return mentor;
  }

  const { data } = await api.get(`/mentors/${id}`);
  return data;
}

export async function ambilDaftarMapel() {
  if (USE_MOCK) {
    await tunda();
    return daftarMapelMock.map((mapel) => ({ ...mapel }));
  }

  const { data } = await api.get("/mapel");
  return normalisasiDaftar(data);
}