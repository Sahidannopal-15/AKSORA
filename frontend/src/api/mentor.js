import { api } from "./client.js";
import {
  ambilProfilMentorMock,
  hapusMapelMentorMock,
  tambahMapelMentorMock,
  ubahProfilMentorMock,
} from "./mock/mentorMock.js";

const USE_MOCK = import.meta.env.VITE_USE_MOCK === "true";
const TUNDA_MS = 300;

function tunda() {
  return new Promise((resolve) => window.setTimeout(resolve, TUNDA_MS));
}

export async function ambilProfilMentor() {
  if (USE_MOCK) {
    await tunda();
    return ambilProfilMentorMock();
  }

  const { data } = await api.get("/mentor/profil");
  return data;
}

export async function ubahProfilMentor({ bio, tarifPerJam }) {
  if (USE_MOCK) {
    await tunda();
    return ubahProfilMentorMock({ bio, tarifPerJam });
  }

  const { data } = await api.put("/mentor/profil", { bio, tarifPerJam });
  return data;
}

export async function tambahMapelMentor(mapelId) {
  if (USE_MOCK) {
    await tunda();
    return tambahMapelMentorMock(mapelId);
  }

  const { data } = await api.post(`/mentor/mapel/${mapelId}`);
  return data;
}

export async function hapusMapelMentor(mapelId) {
  if (USE_MOCK) {
    await tunda();
    return hapusMapelMentorMock(mapelId);
  }

  const { data } = await api.delete(`/mentor/mapel/${mapelId}`);
  return data;
}
