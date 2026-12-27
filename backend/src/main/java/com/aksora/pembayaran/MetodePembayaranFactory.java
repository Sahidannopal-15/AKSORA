package com.aksora.pembayaran;

import com.aksora.common.enums.KodeMetode;
import com.aksora.common.exception.AturanBisnisException;

public final class MetodePembayaranFactory {

    private MetodePembayaranFactory() {
    }

    public static MetodePembayaran buat(KodeMetode kode, DetailMetode detail) {
        if (kode == null) {
            throw new AturanBisnisException("Metode pembayaran wajib dipilih");
        }
        String nama = detail == null ? null : detail.namaPenyedia();
        String nomor = detail == null ? null : detail.nomor();
        return switch (kode) {
            case TRANSFER_BANK -> new TransferBank(nama, nomor);
            case E_WALLET -> new EWallet(nama, nomor);
            case QRIS -> new Qris();
        };
    }
}