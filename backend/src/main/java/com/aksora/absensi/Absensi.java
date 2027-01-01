package com.aksora.absensi;

import com.aksora.booking.Booking;
import com.aksora.common.enums.StatusAbsensi;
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

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Satu catatan kehadiran untuk satu booking.
 *
 * <p>Aturan R19 (siapa yang boleh mencatat dan kapan) dijaga di
 * {@code Mentor.catatAbsensi} dan {@code Booking.tambahAbsensi}; kelas ini
 * hanya menyimpan data dan perilaku kehadiran, termasuk {@link #isHadir()}.
 * Relasi satu-satu ke {@code Booking} diberi pembatasan unik di database.</p>
 */
@Entity
@Table(name = "absensi")
public class Absensi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusAbsensi status;

    @Column(name = "catatan", columnDefinition = "TEXT")
    private String catatan;

    @Column(name = "dicatat_pada", nullable = false)
    private LocalDateTime dicatatPada;

    /** Konstruktor tanpa argumen hanya untuk JPA. */
    protected Absensi() {
    }

    /**
     * Membuat catatan absensi untuk booking.
     *
     * @param booking booking yang diabsenkan, wajib tidak null
     * @param status kondisi kehadiran, wajib tidak null
     * @param catatan catatan bebas, boleh null
     * @throws AturanBisnisException bila booking atau status null
     */
    public Absensi(Booking booking, StatusAbsensi status, String catatan) {
        if (booking == null) {
            throw new AturanBisnisException("Booking wajib diisi sebelum absensi dicatat.");
        }
        if (status == null) {
            throw new AturanBisnisException("Status absensi wajib diisi.");
        }
        this.booking = booking;
        this.status = status;
        this.catatan = catatan;
        this.dicatatPada = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));
    }

    public Long getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public StatusAbsensi getStatus() {
        return status;
    }

    public String getCatatan() {
        return catatan;
    }

    public LocalDateTime getDicatatPada() {
        return dicatatPada;
    }

    /** True hanya bila kehadiran bernilai HADIR (R20). */
    public boolean isHadir() {
        return status == StatusAbsensi.HADIR;
    }
}