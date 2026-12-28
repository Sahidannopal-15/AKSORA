package com.aksora.pembayaran;

import com.aksora.common.enums.KodeMetode;
import com.aksora.common.exception.AturanBisnisException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MetodePembayaranTest {

    private static final BigDecimal JUMLAH = new BigDecimal("150000");

    private boolean bayar(KodeMetode kode, String nama, String nomor) {
        MetodePembayaran metode = MetodePembayaranFactory.buat(kode, new DetailMetode(nama, nomor));
        assertEquals(kode, metode.getKode());
        return metode.proses(JUMLAH);
    }

    @Test
    void transferBankMemvalidasiNomorRekening() {
        assertTrue(bayar(KodeMetode.TRANSFER_BANK, "BCA", "12345678"));
        assertTrue(bayar(KodeMetode.TRANSFER_BANK, "BCA", "1234567890123456"));
        assertFalse(bayar(KodeMetode.TRANSFER_BANK, "BCA", "1234567"));
        assertFalse(bayar(KodeMetode.TRANSFER_BANK, "BCA", "12345678901234567"));
        assertFalse(bayar(KodeMetode.TRANSFER_BANK, "BCA", "1234abcd"));
        assertFalse(bayar(KodeMetode.TRANSFER_BANK, "BCA", null));
    }

    @Test
    void eWalletMemvalidasiNomorHp() {
        assertTrue(bayar(KodeMetode.E_WALLET, "DANA", "0812345678"));
        assertTrue(bayar(KodeMetode.E_WALLET, "DANA", "0812345678901"));
        assertFalse(bayar(KodeMetode.E_WALLET, "DANA", "081234567"));
        assertFalse(bayar(KodeMetode.E_WALLET, "DANA", "08123456789012"));
        assertFalse(bayar(KodeMetode.E_WALLET, "DANA", "6281234567"));
    }

    @Test
    void qrisSelaluBerhasil() {
        assertTrue(MetodePembayaranFactory.buat(KodeMetode.QRIS, null).proses(JUMLAH));
    }

    @Test
    void namaPenyediaKosongDitolak() {
        assertThrows(AturanBisnisException.class, () -> new TransferBank(" ", "12345678"));
        assertThrows(AturanBisnisException.class, () -> new EWallet(null, "0812345678"));
        assertThrows(AturanBisnisException.class,
                () -> MetodePembayaranFactory.buat(KodeMetode.TRANSFER_BANK, null));
        assertThrows(AturanBisnisException.class, () -> MetodePembayaranFactory.buat(null, null));
    }
}