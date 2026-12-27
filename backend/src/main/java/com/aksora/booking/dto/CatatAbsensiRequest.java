package com.aksora.booking.dto;

import com.aksora.common.enums.StatusAbsensi;
import jakarta.validation.constraints.NotNull;

/**
 * Request pencatatan absensi (F7).
 *
 * Status wajib valid; catatan boleh kosong atau null.
 */
public record CatatAbsensiRequest(
        @NotNull(message = "Status absensi wajib diisi.")
        StatusAbsensi status,

        String catatan) {
}