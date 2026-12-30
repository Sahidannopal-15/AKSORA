import { api } from "./client.js";
import {
  ambilBookingUntukUlasanMock,
  beriRatingMock,
  daftarUlasanMentorMock,
} from "./mock/ratingMock.js";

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

export async function daftarUlasanMentor(mentorId) {
  if (USE_MOCK) {
    await tunda();
    return daftarUlasanMentorMock(mentorId);
  }

  const { data } = await api.get(`/mentors/${mentorId}/rating`);
  return normalisasiDaftar(data);
}

export async function ambilBookingUntukUlasan(bookingId) {
  if (USE_MOCK) {
    await tunda();
    return ambilBookingUntukUlasanMock(bookingId);
  }

  const { data } = await api.get(`/bookings/${bookingId}`);
  return data ?? null;
}

export async function beriRating(bookingId, { skor, ulasan }) {
  const payload = {
    skor: Number(skor),
    ulasan: ulasan ?? "",
  };

  if (USE_MOCK) {
    await tunda();
    return beriRatingMock(bookingId, payload);
  }

  const { data } = await api.post(`/bookings/${bookingId}/rating`, payload);
  return data ?? null;
}
