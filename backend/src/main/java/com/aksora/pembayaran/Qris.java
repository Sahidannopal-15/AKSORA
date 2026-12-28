package com.aksora.pembayaran;

import com.aksora.common.enums.KodeMetode;

import java.math.BigDecimal;
import java.util.UUID;

public class Qris implements MetodePembayaran {

    private final String kodeQr = "QRIS-" + UUID.randomUUID();

    public String getKodeQr() {
        return kodeQr;
    }

    @Override
    public KodeMetode getKode() {
        return KodeMetode.QRIS;
    }

    @Override
    public String getNamaMetode() {
        return "QRIS";
    }

    @Override
    public boolean proses(BigDecimal jumlah) {
        return true;
    }
}