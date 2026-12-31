import { api } from "./client.js";

export const bayar = async (bookingId, payload) =>
  (await api.post(`/bookings/${bookingId}/pembayaran`, payload)).data;
export const daftarPembayaran = async () => (await api.get("/pembayaran")).data;
