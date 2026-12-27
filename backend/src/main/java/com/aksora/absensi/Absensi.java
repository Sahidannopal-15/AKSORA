package com.aksora.absensi;

import com.aksora.booking.Booking;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.exception.AturanBisnisException;

import java.time.LocalDateTime;

/**
 * Satu catatan kehadiran untuk satu booking.
 *
 * Kelas biasa tanpa anotasi JPA; pemetaan database menyusul bila tabel
 * {@code absensi} sudah dibuat. Aturan R19 (siapa yang boleh mencatat dan
 * kapan) dijaga di {@code Mentor.catatAbsensi} dan {@code Booking.tambahAbsensi};
 * kelas ini hanya menyimpan data dan perilaku kehadiran, termasuk {@link #isHadir()}.
 */
public class Absensi {

    private Long id;
    private Booking booking;
    private StatusAbsensi status;
    private String catatan;
    private LocalDateTime dicatatPada;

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
        this.dicatatPada = LocalDateTime.now();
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