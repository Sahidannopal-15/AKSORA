import { api } from "./client.js";

function normalisasiDaftar(data) {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.data)) return data.data;
  return [];
}

export async function daftarUlasanMentor(mentorId) {
  const { data } = await api.get(`/mentors/${mentorId}/rating`);
  return normalisasiDaftar(data);
}

export async function ambilBookingUntukUlasan(bookingId) {
  const { data } = await api.get(`/bookings/${bookingId}`);
  return data ?? null;
}

export async function beriRating(bookingId, { skor, ulasan }) {
  const payload = {
    skor: Number(skor),
    ulasan: ulasan ?? "",
  };
  const { data } = await api.post(`/bookings/${bookingId}/rating`, payload);
  return data ?? null;
}
