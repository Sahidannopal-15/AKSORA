
package com.aksora.pembayaran;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface PembayaranRepository
        extends JpaRepository<Pembayaran, Long> {

    Optional<Pembayaran> findByBookingId(Long bookingId);

    boolean existsByBookingId(Long bookingId);

    List<Pembayaran> findAllByBookingSiswaId(Long siswaId);

    @Query("""
            SELECT SUM(p.jumlah)
            FROM Pembayaran p
            WHERE p.status = com.aksora.common.enums.StatusPembayaran.LUNAS
            """)
    BigDecimal sumJumlahLunas();

    /** Kontrak untuk F9 (Ilyas, T6.4): total seluruh pembayaran berstatus LUNAS. */
    default BigDecimal jumlahPendapatan() {
        BigDecimal total = sumJumlahLunas();
        return total != null ? total : BigDecimal.ZERO;
    }
}
