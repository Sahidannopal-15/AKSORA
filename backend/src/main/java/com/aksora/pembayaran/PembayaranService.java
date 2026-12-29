
package com.aksora.pembayaran;

import com.aksora.booking.Booking;
import com.aksora.common.enums.KodeMetode;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.user.User;
import com.aksora.user.UserRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PembayaranService {

    private final PembayaranRepository pembayaranRepository;
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    public PembayaranService(
            PembayaranRepository pembayaranRepository,
            UserRepository userRepository,
            EntityManager entityManager
    ) {
        this.pembayaranRepository = pembayaranRepository;
        this.userRepository = userRepository;
        this.entityManager = entityManager;
    }

    /**
     * Memproses pembayaran milik siswa.
     */
    public Pembayaran bayar(
            Long siswaId,
            Long bookingId,
            KodeMetode metode,
            DetailMetode detail
    ) {
        User siswa = userRepository.findById(siswaId)
                .orElseThrow(() ->
                        new TidakDitemukanException("Siswa tidak ditemukan.")
                );

        Booking booking = entityManager.find(Booking.class, bookingId);

        if (booking == null) {
            throw new TidakDitemukanException("Booking tidak ditemukan.");
        }

        if (!booking.dimilikiOleh(siswa)) {
            throw new DilarangException(
                    "Anda tidak memiliki booking ini."
            );
        }

        if (booking.getStatus() != StatusBooking.DIKONFIRMASI) {
            throw new AturanBisnisException(
                    "Pembayaran hanya dapat dilakukan untuk booking yang sudah dikonfirmasi."
            );
        }

        if (pembayaranRepository.existsByBookingId(bookingId)) {
            throw new AturanBisnisException(
                    "Booking ini sudah memiliki pembayaran."
            );
        }

        Pembayaran pembayaran = new Pembayaran(
                booking,
                booking.hitungBiaya()
        );

        MetodePembayaran strategi =
                MetodePembayaranFactory.buat(metode, detail);

        pembayaran.proses(strategi);

        return pembayaranRepository.save(pembayaran);
    }

    /**
     * Mengambil pembayaran berdasarkan booking.
     */
    @Transactional(readOnly = true)
    public Pembayaran cariBerdasarkanBooking(
            Long siswaId,
            Long bookingId
    ) {
        User siswa = userRepository.findById(siswaId)
                .orElseThrow(() ->
                        new TidakDitemukanException("Siswa tidak ditemukan.")
                );

        Booking booking = entityManager.find(Booking.class, bookingId);

        if (booking == null) {
            throw new TidakDitemukanException("Booking tidak ditemukan.");
        }

        if (!booking.dimilikiOleh(siswa)) {
            throw new DilarangException(
                    "Anda tidak memiliki booking ini."
            );
        }

        return pembayaranRepository.findByBookingId(bookingId)
                .orElseThrow(() ->
                        new TidakDitemukanException(
                                "Pembayaran belum tersedia."
                        )
                );
    }

    /**
 * Mengambil seluruh pembayaran milik siswa tertentu.
 */
@Transactional(readOnly = true)
public List<Pembayaran> daftarPembayaranSiswa(Long siswaId) {
    User siswa = userRepository.findById(siswaId)
            .orElseThrow(() ->
                    new TidakDitemukanException("Siswa tidak ditemukan.")
            );

    if (!(siswa instanceof com.aksora.user.Siswa)) {
        throw new DilarangException("Hanya siswa yang dapat melihat pembayaran.");
    }

    return pembayaranRepository.findAllByBookingSiswaId(siswaId);
}
}
