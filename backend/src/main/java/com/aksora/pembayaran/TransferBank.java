package com.aksora.pembayaran;

import com.aksora.common.enums.KodeMetode;
import com.aksora.common.exception.AturanBisnisException;

import java.math.BigDecimal;

public class TransferBank implements MetodePembayaran {

    private final String namaBank;
    private final String noRekening;

    public TransferBank(String namaBank, String noRekening) {
        if (namaBank == null || namaBank.isBlank()) {
            throw new AturanBisnisException("Nama bank wajib diisi");
        }
        this.namaBank = namaBank.strip();
        this.noRekening = noRekening;
    }

    @Override
    public KodeMetode getKode() {
        return KodeMetode.TRANSFER_BANK;
    }

    @Override
    public String getNamaMetode() {
        return "Transfer Bank " + namaBank;
    }

    @Override
    public boolean proses(BigDecimal jumlah) {
        return noRekening != null && noRekening.matches("[0-9]{8,16}");
    }
}