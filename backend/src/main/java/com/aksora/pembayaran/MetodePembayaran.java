package com.aksora.pembayaran;

import com.aksora.common.enums.KodeMetode;

import java.math.BigDecimal;

/** Strategi simulasi pembayaran. */
public interface MetodePembayaran {

    KodeMetode getKode();

    String getNamaMetode();

    /** @return true bila berhasil, false bila nomor tidak valid. */
    boolean proses(BigDecimal jumlah);
}