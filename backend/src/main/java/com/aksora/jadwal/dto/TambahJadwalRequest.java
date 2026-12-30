package com.aksora.jadwal.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

public record TambahJadwalRequest(
        @NotNull(message = "Tanggal wajib diisi.") LocalDate tanggal,
        @NotNull(message = "Jam mulai wajib diisi.") LocalTime jamMulai,
        @NotNull(message = "Jam selesai wajib diisi.") LocalTime jamSelesai) {
}
