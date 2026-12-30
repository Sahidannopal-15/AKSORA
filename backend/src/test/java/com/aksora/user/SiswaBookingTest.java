package com.aksora.user;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.aksora.booking.Booking;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.pembayaran.MetodePembayaran;
import java.util.List;
import org.junit.jupiter.api.Test;

class SiswaBookingTest {
    private final Siswa siswa = new Siswa("Ani", "ani@contoh.id", "hash", Jenjang.SMA, null);

    @Test
    void bookingBentrokDitolak() {
        Jadwal baru = mock(Jadwal.class);
        Jadwal lama = mock(Jadwal.class);
        Booking aktif = mock(Booking.class);
        when(aktif.getStatus()).thenReturn(StatusBooking.MENUNGGU);
        when(aktif.getJadwal()).thenReturn(lama);
        when(baru.isBentrok(lama)).thenReturn(true);

        assertThrows(AturanBisnisException.class,
                () -> siswa.buatBooking(baru, mock(Mapel.class), List.of(aktif)));
    }

    @Test
    void membatalkanBookingOrangLainDitolak() {
        Booking booking = mock(Booking.class);

        assertThrows(DilarangException.class, () -> siswa.batalkanBooking(booking));
        verify(booking, never()).batalkan();
    }

    @Test
    void membatalkanBookingSendiriDiteruskan() {
        Booking booking = mock(Booking.class);
        when(booking.dimilikiOleh(siswa)).thenReturn(true);

        siswa.batalkanBooking(booking);

        verify(booking).batalkan();
    }

    @Test
    void membayarBookingOrangLainDitolak() {
        Booking booking = mock(Booking.class);
        MetodePembayaran metode = mock(MetodePembayaran.class);

        assertThrows(DilarangException.class, () -> siswa.bayarBooking(booking, metode));
        verify(booking, never()).bayar(metode);
    }

    @Test
    void membayarBookingSendiriDiteruskan() {
        Booking booking = mock(Booking.class);
        MetodePembayaran metode = mock(MetodePembayaran.class);
        when(booking.dimilikiOleh(siswa)).thenReturn(true);

        siswa.bayarBooking(booking, metode);

        verify(booking).bayar(metode);
    }
}
