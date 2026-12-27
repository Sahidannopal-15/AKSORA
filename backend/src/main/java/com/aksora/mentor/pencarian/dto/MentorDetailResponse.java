package com.aksora.mentor.pencarian.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Detail mentor untuk halaman profil (F3).
 *
 * Nama field mengikuti {@code src/api/mock/pencarianMock.js}: id, nama, bio,
 * tarifPerJam, terverifikasi, ratingRataRata, jumlahRating, daftarMapel.
 */
public record MentorDetailResponse(
        Long id,
        String nama,
        String bio,
        BigDecimal tarifPerJam,
        boolean terverifikasi,
        Double ratingRataRata,
        int jumlahRating,
        List<MapelRingkasanResponse> daftarMapel) {
}