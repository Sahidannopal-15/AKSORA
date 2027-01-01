
package com.aksora.pembayaran;

import com.aksora.booking.Booking;
import com.aksora.common.enums.KodeMetode;
import com.aksora.common.enums.StatusPembayaran;
import com.aksora.common.exception.AturanBisnisException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "pembayaran")
public class Pembayaran {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(name = "jumlah", nullable = false, precision = 12, scale = 2)
    private BigDecimal jumlah;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPembayaran status;

    @Enumerated(EnumType.STRING)
    @Column(name = "metode", length = 30)
    private KodeMetode metode;

    @Column(name = "tanggal_bayar")
    private LocalDateTime tanggalBayar;

    protected Pembayaran() {
        // Konstruktor untuk JPA
    }

    public Pembayaran(Booking booking, BigDecimal jumlah) {
        if (booking == null) {
            throw new AturanBisnisException("Booking wajib dipilih");
        }

        if (jumlah == null || jumlah.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AturanBisnisException(
                    "Jumlah pembayaran harus lebih dari nol"
            );
        }

        this.booking = booking;
        this.jumlah = jumlah;
        this.status = StatusPembayaran.BELUM_BAYAR;
    }

    public boolean proses(MetodePembayaran m) {
        if (m == null) {
            throw new AturanBisnisException(
                    "Metode pembayaran wajib dipilih"
            );
        }

        if (status == StatusPembayaran.LUNAS) {
            throw new AturanBisnisException(
                    "Booking ini sudah dibayar."
            );
        }

        this.metode = m.getKode();
        boolean berhasil = m.proses(jumlah);

        this.status = berhasil
                ? StatusPembayaran.LUNAS
                : StatusPembayaran.GAGAL;

        this.tanggalBayar = berhasil ? LocalDateTime.now(ZoneId.of("Asia/Jakarta")) : null;

        return berhasil;
    }

    public Long getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public BigDecimal getJumlah() {
        return jumlah;
    }

    public StatusPembayaran getStatus() {
        return status;
    }

    public KodeMetode getMetode() {
        return metode;
    }

    public LocalDateTime getTanggalBayar() {
        return tanggalBayar;
    }

    public boolean isLunas() {
        return status == StatusPembayaran.LUNAS;
    }
}
