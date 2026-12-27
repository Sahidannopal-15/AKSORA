package com.aksora.absensi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aksora.booking.Booking;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.exception.AturanBisnisException;

import org.junit.jupiter.api.Test;

/**
 * Test Absensi tanpa Spring dan tanpa database.
 */
class AbsensiTest {

    @Test
    void konstruktorMenolakBookingNull() {
        AturanBisnisException error = assertThrows(AturanBisnisException.class,
                () -> new Absensi(null, StatusAbsensi.HADIR, null));

        assertEquals("Booking wajib diisi sebelum absensi dicatat.", error.getMessage());
    }

    @Test
    void konstruktorMenolakStatusNull() {
        AturanBisnisException error = assertThrows(AturanBisnisException.class,
                () -> new Absensi(bookingDummy(), null, null));

        assertEquals("Status absensi wajib diisi.", error.getMessage());
    }

    @Test
    void konstruktorMenerimaCatatanNull() {
        Absensi absensi = new Absensi(bookingDummy(), StatusAbsensi.IZIN, null);

        assertNull(absensi.getCatatan());
        assertEquals(StatusAbsensi.IZIN, absensi.getStatus());
    }

    @Test
    void isHadirHanyaBenarUntukHadir() {
        assertFalse(new Absensi(bookingDummy(), StatusAbsensi.TIDAK_HADIR, null).isHadir());
        assertFalse(new Absensi(bookingDummy(), StatusAbsensi.IZIN, null).isHadir());
        assertTrue(new Absensi(bookingDummy(), StatusAbsensi.HADIR, null).isHadir());
    }

    private static Booking bookingDummy() {
        return new BookingBangunan();
    }

    /**
     * Booking belum punya konstruktor domain penuh; subclass internal ini
     * hanya sebagai data uji untuk Absensi.
     */
    // TODO Naufal: ganti dengan konstruktor domain Booking (T4.2) lalu hapus BookingBangunan.
    private static final class BookingBangunan extends Booking {
    }
}