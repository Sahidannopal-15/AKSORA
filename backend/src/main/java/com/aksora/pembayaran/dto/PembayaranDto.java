
package com.aksora.pembayaran.dto;

import com.aksora.common.enums.KodeMetode;
import jakarta.validation.constraints.NotNull;

public final class PembayaranDto {

    private PembayaranDto() {}

    public record Buat(
            @NotNull(message = "Metode pembayaran wajib dipilih")
            KodeMetode metode,

            String namaPenyedia,

            String nomor
    ) {}

    public record Respons(
            Long id,
            Long bookingId,
            java.math.BigDecimal jumlah,
            String status,
            String metode,
            java.time.LocalDateTime tanggalBayar
    ) {}
}
