
package com.aksora.pembayaran;

import com.aksora.booking.Booking;
import com.aksora.common.enums.KodeMetode;
import com.aksora.common.enums.StatusPembayaran;
import com.aksora.pembayaran.dto.PembayaranDto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PembayaranControllerTest {

    private final PembayaranService service =
            mock(PembayaranService.class);

    private final PembayaranController controller =
            new PembayaranController(service);

    private final Principal principal = () -> "1";

    private Pembayaran pembayaranContoh() {
        Pembayaran pembayaran = mock(Pembayaran.class);
        Booking booking = mock(Booking.class);

        when(pembayaran.getId()).thenReturn(100L);
        when(pembayaran.getBooking()).thenReturn(booking);
        when(booking.getId()).thenReturn(10L);
        when(pembayaran.getJumlah())
                .thenReturn(new BigDecimal("150000"));
        when(pembayaran.getStatus())
                .thenReturn(StatusPembayaran.LUNAS);
        when(pembayaran.getMetode())
                .thenReturn(KodeMetode.QRIS);

        return pembayaran;
    }

    @Test
    void bayarMengembalikanResponsPembayaran() {
        Pembayaran pembayaran = pembayaranContoh();

        when(service.bayar(
                eq(1L),
                eq(10L),
                eq(KodeMetode.QRIS),
                any(DetailMetode.class)
        )).thenReturn(pembayaran);

        PembayaranDto.Respons hasil = controller.bayar(
                principal,
                10L,
                new PembayaranDto.Buat(
                        KodeMetode.QRIS,
                        null,
                        null
                )
        );

        assertEquals(100L, hasil.id());
        assertEquals(10L, hasil.bookingId());
        assertEquals(new BigDecimal("150000"), hasil.jumlah());
        assertEquals("LUNAS", hasil.status());
        assertEquals("QRIS", hasil.metode());
    }

    @Test
    void cariMengembalikanPembayaranBooking() {
        Pembayaran pembayaran = pembayaranContoh();

        when(service.cariBerdasarkanBooking(1L, 10L))
                .thenReturn(pembayaran);

        PembayaranDto.Respons hasil =
                controller.cari(principal, 10L);

        assertEquals(100L, hasil.id());
        assertEquals(10L, hasil.bookingId());
        assertEquals("LUNAS", hasil.status());

        verify(service).cariBerdasarkanBooking(1L, 10L);
    }

    @Test
    void daftarPembayaranMengembalikanDaftarMilikSiswa() {
        Pembayaran pembayaran = pembayaranContoh();

        when(service.daftarPembayaranSiswa(1L))
                .thenReturn(List.of(pembayaran));

        List<PembayaranDto.Respons> hasil =
                controller.daftarPembayaran(principal);

        assertEquals(1, hasil.size());
        assertEquals(100L, hasil.get(0).id());
        assertEquals("LUNAS", hasil.get(0).status());

        verify(service).daftarPembayaranSiswa(1L);
    }

    @Test
    void daftarPembayaranKosongMengembalikanDaftarKosong() {
        when(service.daftarPembayaranSiswa(1L))
                .thenReturn(List.of());

        List<PembayaranDto.Respons> hasil =
                controller.daftarPembayaran(principal);

        assertTrue(hasil.isEmpty());
    }
}
