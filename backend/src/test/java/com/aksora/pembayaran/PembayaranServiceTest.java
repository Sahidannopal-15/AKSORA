
package com.aksora.pembayaran;

import com.aksora.booking.Booking;
import com.aksora.common.enums.KodeMetode;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.enums.StatusPembayaran;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import com.aksora.user.UserRepository;

import jakarta.persistence.EntityManager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PembayaranServiceTest {

    private final PembayaranRepository pembayaranRepository =
            mock(PembayaranRepository.class);

    private final UserRepository userRepository =
            mock(UserRepository.class);

    private final EntityManager entityManager =
            mock(EntityManager.class);

    private final PembayaranService service =
            new PembayaranService(
                    pembayaranRepository,
                    userRepository,
                    entityManager
            );

    private Siswa siswa;
    private Booking booking;

    @BeforeEach
    void siapkan() {
        siswa = new Siswa(
                "Ani",
                "ani@contoh.com",
                "hash",
                com.aksora.common.enums.Jenjang.SMA,
                "SMA 1"
        );

        ReflectionTestUtils.setField(siswa, "id", 1L);

        booking = mock(Booking.class);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(siswa));

        when(entityManager.find(Booking.class, 10L))
                .thenReturn(booking);

        when(booking.dimilikiOleh(siswa)).thenReturn(true);

        when(booking.getStatus())
                .thenReturn(StatusBooking.DIKONFIRMASI);

        when(booking.hitungBiaya())
                .thenReturn(new BigDecimal("150000"));

        when(booking.bayar(any(MetodePembayaran.class)))
                .thenAnswer(invocation -> {
                    Pembayaran p = new Pembayaran(booking, new BigDecimal("150000"));
                    p.proses(invocation.getArgument(0));
                    return p;
                });

        when(pembayaranRepository.save(any(Pembayaran.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void pembayaranQrisBerhasil() {
        Pembayaran hasil = service.bayar(
                1L,
                10L,
                KodeMetode.QRIS,
                null
        );

        assertEquals(StatusPembayaran.LUNAS, hasil.getStatus());
        assertEquals(KodeMetode.QRIS, hasil.getMetode());
        assertEquals(new BigDecimal("150000"), hasil.getJumlah());

        verify(pembayaranRepository).save(any(Pembayaran.class));
    }

    @Test
    void pembayaranEWalletDenganNomorTidakValidBerstatusGagal() {
        Pembayaran hasil = service.bayar(
                1L,
                10L,
                KodeMetode.E_WALLET,
                new DetailMetode("DANA", "12345")
        );

        assertEquals(StatusPembayaran.GAGAL, hasil.getStatus());
        assertEquals(KodeMetode.E_WALLET, hasil.getMetode());

        verify(pembayaranRepository).save(any(Pembayaran.class));
    }

    @Test
    void bookingMilikSiswaLainDitolak() {
        when(booking.dimilikiOleh(siswa)).thenReturn(false);

        assertThrows(
                DilarangException.class,
                () -> service.bayar(
                        1L,
                        10L,
                        KodeMetode.QRIS,
                        null
                )
        );

        verify(pembayaranRepository, never())
                .save(any(Pembayaran.class));
    }

    @Test
    void bookingBelumDikonfirmasiDitolak() {
        when(booking.getStatus())
                .thenReturn(StatusBooking.MENUNGGU);

        assertThrows(
                AturanBisnisException.class,
                () -> service.bayar(
                        1L,
                        10L,
                        KodeMetode.QRIS,
                        null
                )
        );

        verify(pembayaranRepository, never())
                .save(any(Pembayaran.class));
    }

    @Test
    void bookingYangSudahMemilikiPembayaranDitolak() {
        when(booking.bayar(any(MetodePembayaran.class)))
                .thenThrow(new AturanBisnisException("Booking ini sudah dibayar."));

        assertThrows(
                AturanBisnisException.class,
                () -> service.bayar(
                        1L,
                        10L,
                        KodeMetode.QRIS,
                        null
                )
        );

        verify(pembayaranRepository, never())
                .save(any(Pembayaran.class));
    }

    @Test
    void pembayaranGagalBisaDicobaLagiSampaiLunas() {
        Pembayaran p = new Pembayaran(booking, new BigDecimal("150000"));

        assertFalse(p.proses(new EWallet("DANA", "123")));
        assertNull(p.getTanggalBayar());
        assertTrue(p.proses(new Qris()));
        assertThrows(AturanBisnisException.class, () -> p.proses(new Qris()));
    }

    @Test
    void daftarPembayaranHanyaMengambilMilikSiswa() {
        when(pembayaranRepository.findAllByBookingSiswaId(1L))
                .thenReturn(List.of());

        List<Pembayaran> hasil =
                service.daftarPembayaranSiswa(1L);

        assertNotNull(hasil);
        assertTrue(hasil.isEmpty());

        verify(pembayaranRepository)
                .findAllByBookingSiswaId(1L);
    }
}
