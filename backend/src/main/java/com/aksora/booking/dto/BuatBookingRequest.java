package com.aksora.booking.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Request pembuatan booking (F5).
 *
 * Hanya id referensi yang dikirim server; siswa, jadwal, dan mapel diambil
 * dari context dan id. Nama field mengikuti kebutuhan endpoint
 * {@code POST /bookings} di ARCHITECTURE.md bagian 6.
 */
public record BuatBookingRequest(
        @NotNull(message = "Id jadwal wajib diisi.")
        Long jadwalId,

        @NotNull(message = "Id mapel wajib diisi.")
        Long mapelId) {
}