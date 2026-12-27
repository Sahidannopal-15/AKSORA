package com.aksora.mentor.pencarian.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ringkasan mentor untuk hasil pencarian (F3).
 *
 * Nama field mengikuti {@code src/api/mock/pencarianMock.js}: id, nama,
 * tarifPerJam, terverifikasi, ratingRataRata, jumlahRating, daftarMapel.
 * Bio sengaja tidak dimasukkan karena tidak ditampilkan di daftar.
 */
public record MentorRingkasanResponse(
        Long id,
        String nama,
        BigDecimal tarifPerJam,
        boolean terverifikasi,
        Double ratingRataRata,
        int jumlahRating,
        List<MapelRingkasanResponse> daftarMapel) {
}