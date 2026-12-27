package com.aksora.mapel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.AturanBisnisException;
import java.util.HashSet;
import java.util.Set;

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

    @Test
    void mapelDenganNamaDanJenjangSamaDianggapSama() {
        Mapel satu = new Mapel("Matematika", Jenjang.SMA);
        Mapel dua = new Mapel("  Matematika  ", Jenjang.SMA);

        assertEquals(satu, dua);
        assertEquals(satu.hashCode(), dua.hashCode());

        Set<Mapel> himpunan = new HashSet<>();
        assertTrue(himpunan.add(satu));
        assertFalse(himpunan.add(dua));
    }

    @Test
    void mapelDenganJenjangAtauNamaBerbedaTidakSama() {
        Mapel matematikaSma = new Mapel("Matematika", Jenjang.SMA);
        Mapel matematikaSmp = new Mapel("Matematika", Jenjang.SMP);
        Mapel fisikaSma = new Mapel("Fisika", Jenjang.SMA);

        assertNotEquals(matematikaSma, matematikaSmp);
        assertNotEquals(matematikaSma, fisikaSma);
        assertNotEquals(matematikaSma, null);
        assertNotEquals(matematikaSma, "Matematika");
    }

    @Test
    void equalsBekerjaDenganSubclassProxyYangMengaksesLewatGetter() {
        Mapel asli = new Mapel("Matematika", Jenjang.SMA);
        Mapel proxy = new Mapel() {
            @Override
            public String getNama() {
                return "Matematika";
            }

            @Override
            public Jenjang getJenjang() {
                return Jenjang.SMA;
            }
        };

        assertEquals(asli, proxy);
        assertEquals(proxy, asli);
        assertEquals(asli.hashCode(), proxy.hashCode());
    }
}