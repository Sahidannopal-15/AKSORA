package com.aksora.admin.dto;

import jakarta.validation.constraints.NotNull;

/** Permintaan pengubahan status aktif pengguna oleh admin (F9, R22). */
public record UbahStatusUserRequest(
        @NotNull(message = "Status aktif wajib diisi.")
        Boolean aktif) {
}
