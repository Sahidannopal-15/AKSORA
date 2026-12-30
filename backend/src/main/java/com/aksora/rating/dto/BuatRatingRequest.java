package com.aksora.rating.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Permintaan pemberian rating dan ulasan oleh siswa (F8, R20). */
public record BuatRatingRequest(
        @NotNull(message = "Skor penilaian wajib dipilih.")
        @Min(value = 1, message = "Skor penilaian minimal 1.")
        @Max(value = 5, message = "Skor penilaian maksimal 5.")
        Integer skor,

        @Size(max = 1000, message = "Ulasan maksimal 1000 karakter.")
        String ulasan) {
}
