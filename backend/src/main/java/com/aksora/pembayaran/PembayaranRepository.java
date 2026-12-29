
package com.aksora.pembayaran;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PembayaranRepository
        extends JpaRepository<Pembayaran, Long> {

    Optional<Pembayaran> findByBookingId(Long bookingId);

    boolean existsByBookingId(Long bookingId);

    List<Pembayaran> findAllByBookingSiswaId(Long siswaId);
}
