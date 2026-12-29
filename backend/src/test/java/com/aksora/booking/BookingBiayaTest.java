package com.aksora.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aksora.common.exception.AturanBisnisException;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/**
 * Test biaya booking tanpa Spring dan tanpa database.
 */
class BookingBiayaTest {

    @Test
    void biaya90Menit85000() {
        assertEquals(new BigDecimal("127500"),
                Booking.hitungBiaya(new BigDecimal("85000"), 90));
    }

    @Test
    void biaya60Menit70000() {
        assertEquals(new BigDecimal("70000"),
                Booking.hitungBiaya(new BigDecimal("70000"), 60));
    }

    @Test
    void biaya45Menit90000() {
        assertEquals(new BigDecimal("67500"),
                Booking.hitungBiaya(new BigDecimal("90000"), 45));
    }

    @Test
    void biaya50Menit10000DibulatkanKeBawah() {
        assertEquals(new BigDecimal("8333"),
                Booking.hitungBiaya(new BigDecimal("10000"), 50));
    }

    @Test
    void biaya55Menit10000DibulatkanKeAtas() {
        assertEquals(new BigDecimal("9167"),
                Booking.hitungBiaya(new BigDecimal("10000"), 55));
    }

    @Test
    void tarifNolDitolak() {
        assertThrows(AturanBisnisException.class,
                () -> Booking.hitungBiaya(BigDecimal.ZERO, 60));
    }

    @Test
    void tarifNegatifDitolak() {
        assertThrows(AturanBisnisException.class,
                () -> Booking.hitungBiaya(new BigDecimal("-1000"), 60));
    }

    @Test
    void tarifNullDitolak() {
        assertThrows(AturanBisnisException.class,
                () -> Booking.hitungBiaya(null, 60));
    }

    @Test
    void durasiNolDitolak() {
        assertThrows(AturanBisnisException.class,
                () -> Booking.hitungBiaya(new BigDecimal("10000"), 0));
    }
}