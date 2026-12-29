package com.aksora.common.enums;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Test perilaku pencocokan jenjang pada enum Jenjang. */
class JenjangTest {

    @Test
    void jenjangSamaCocok() {
        assertTrue(Jenjang.SMA.cocokDengan(Jenjang.SMA));
        assertTrue(Jenjang.SD.cocokDengan(Jenjang.SD));
    }

    @Test
    void jenjangBerbedaTidakCocok() {
        assertFalse(Jenjang.SD.cocokDengan(Jenjang.SMA));
        assertFalse(Jenjang.SMP.cocokDengan(Jenjang.SMA));
    }

    @Test
    void umumCocokDenganSemuaJenjang() {
        assertTrue(Jenjang.UMUM.cocokDengan(Jenjang.SD));
        assertTrue(Jenjang.UMUM.cocokDengan(Jenjang.SMP));
        assertTrue(Jenjang.UMUM.cocokDengan(Jenjang.SMA));
        assertTrue(Jenjang.UMUM.cocokDengan(Jenjang.UMUM));
        assertTrue(Jenjang.SD.cocokDengan(Jenjang.UMUM));
        assertTrue(Jenjang.SMA.cocokDengan(Jenjang.UMUM));
    }

    @Test
    void menolakNullDenganFalse() {
        assertFalse(Jenjang.SMA.cocokDengan(null));
        assertFalse(Jenjang.UMUM.cocokDengan(null));
    }
}
