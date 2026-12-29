package com.aksora.mentor.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Request untuk mengubah bio dan tarif per jam mentor ({@code PUT /api/mentor/profil}). */
public record UbahProfilMentorRequest(
        String bio,
        @NotNull(message = "Tarif harus lebih dari Rp0.")
        @DecimalMin(value = "0.01", message = "Tarif harus lebih dari Rp0.")
        BigDecimal tarifPerJam
) {
}
