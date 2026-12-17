package com.aksora.mapel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.AturanBisnisException;

import org.junit.jupiter.api.Test;

/** Test domain Mapel tanpa Spring dan tanpa database. */
class MapelTest {

    @Test
    void membuatMapelDenganNamaDanJenjang() {
        Mapel mapel = new Mapel("Matematika", Jenjang.SMA);

        assertNull(mapel.getId());
        assertEquals("Matematika", mapel.getNama());
        assertEquals(Jenjang.SMA, mapel.getJenjang());
    }

    @Test
    void menormalkanSpasiDiKiriDanKanan() {
        Mapel mapel = new Mapel("  Matematika  ", Jenjang.SD);

        assertEquals("Matematika", mapel.getNama());
    }

    @Test
    void menolakNamaKosong() {
        AturanBisnisException error = assertThrows(AturanBisnisException.class,
                () -> new Mapel("   ", Jenjang.SMA));

        assertEquals("Nama mapel tidak boleh kosong.", error.getMessage());
    }

    @Test
    void menolakJenjangKosong() {
        AturanBisnisException error = assertThrows(AturanBisnisException.class,
                () -> new Mapel("Matematika", null));

        assertEquals("Jenjang mapel wajib diisi.", error.getMessage());
    }

    @Test
    void menolakNamaLebihDariSeratusDuaPuluhKarakter() {
        String namaPanjang = "a".repeat(121);

        AturanBisnisException error = assertThrows(AturanBisnisException.class,
                () -> new Mapel(namaPanjang, Jenjang.SMA));

        assertEquals("Nama mapel maksimal 120 karakter.", error.getMessage());
    }
}