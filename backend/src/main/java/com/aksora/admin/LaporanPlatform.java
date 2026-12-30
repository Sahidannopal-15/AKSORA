package com.aksora.admin;

import java.math.BigDecimal;

/**
 * Ringkasan angka laporan platform untuk admin (F9, T6.4).
 */
public record LaporanPlatform(
        long totalSiswa,
        long totalMentor,
        long mentorMenungguVerifikasi,
        long totalBooking,
        long bookingSelesai,
        BigDecimal totalPendapatan) {
}
