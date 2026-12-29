package com.aksora.absensi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aksora.admin.Admin;
import com.aksora.booking.Booking;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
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
        Admin admin = new Admin("Admin", "admin@contoh.id", "hash");
        Mentor mentor = new Mentor("Rina", "rina@contoh.id", "hash");
        mentor.ubahProfil("Biaya les", new BigDecimal("100000"));
        Mapel mapel = new Mapel("Matematika", Jenjang.SMA);
        mentor.tambahMapel(mapel);
        mentor.verifikasi(admin);
        Siswa siswa = new Siswa("Budi", "budi@contoh.id", "hash", Jenjang.SMA, "SMA 11");
        Jadwal jadwal = new Jadwal(mentor, LocalDate.of(2099, 1, 10),
                LocalTime.of(14, 0), LocalTime.of(15, 30));
        return new Booking(siswa, jadwal, mapel);
    }
}