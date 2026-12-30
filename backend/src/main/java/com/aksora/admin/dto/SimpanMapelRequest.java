package com.aksora.admin.dto;

import com.aksora.common.enums.Jenjang;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Permintaan pembuatan atau perubahan mata pelajaran oleh admin (F9, R22). */
public record SimpanMapelRequest(
        @NotBlank(message = "Nama mata pelajaran wajib diisi.")
        @Size(max = 120, message = "Nama mata pelajaran maksimal 120 karakter.")
        String nama,

        @NotNull(message = "Jenjang mata pelajaran wajib dipilih.")
        Jenjang jenjang) {
}
