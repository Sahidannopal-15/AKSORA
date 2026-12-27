package com.aksora.booking.dto;

import com.aksora.common.enums.StatusBooking;

import java.math.BigDecimal;

/**
 * Respons booking (F5).
 *
 * Dibuat minimal: id, status, dan tarif total, mengikuti field inti di
 * {@code src/api/mock/bookingMock.js}. ARCHITECTURE.md bagian 6 tidak
 * memetakan body respons, dan field mapel/mentor/jadwal/pembayaran/absensi
 * masih menunggu class pendukungnya.
 */
// TODO Naufal: lengkapi (mentor, mapel, jadwal, status bayar, absensi) agar sesuai frontend/src/api/mock/bookingMock.js setelah Jadwal, Mentor, dan Pembayaran ada.
public record BookingResponse(Long id, StatusBooking status, BigDecimal tarif) {
}