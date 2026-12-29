package com.aksora.pembayaran;

import com.aksora.common.enums.KodeMetode;
import com.aksora.common.exception.AturanBisnisException;

import java.math.BigDecimal;

public class EWallet implements MetodePembayaran {

    private final String penyedia;
    private final String noHp;

    public EWallet(String penyedia, String noHp) {
        if (penyedia == null || penyedia.isBlank()) {
            throw new AturanBisnisException("Penyedia e-wallet wajib diisi");
        }
        this.penyedia = penyedia.strip();
        this.noHp = noHp;
    }

    @Override
    public KodeMetode getKode() {
        return KodeMetode.E_WALLET;
    }

    @Override
    public String getNamaMetode() {
        return "E-Wallet " + penyedia;
    }

    @Override
    public boolean proses(BigDecimal jumlah) {
        // diawali 08, total 10-13 digit
        return noHp != null && noHp.matches("08[0-9]{8,11}");
    }
}