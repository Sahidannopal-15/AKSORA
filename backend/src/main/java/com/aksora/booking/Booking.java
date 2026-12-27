package com.aksora.booking;

import com.aksora.absensi.Absensi;
import com.aksora.common.enums.StatusBooking;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Kerangka parsial {@code Booking}.
 *
 * TODO: method berikut belum dibuat karena menunggu class milik anggota lain:
 * - konfirmasi(), tolak(), batalkan() (menunggu Siswa/Mentor sebagai pintu masuk
 *   dan Jadwal)
 * - hitungBiaya() (menunggu Jadwal.hitungDurasiMenit())
 * - bayar(MetodePembayaran) (menunggu Pembayaran)
 * - tambahAbsensi(...) (menunggu status lunas milik Pembayaran)
 * - tambahRating(...) (menunggu Rating)
 * - dimilikiOleh(User) (menunggu User)
 *
 * Hanya atribut yang tidak memakai tipe milik anggota lain: id, status,
 * tarifSaatBooking, dibuatPada, dan absensi. Pemetaan JPA dan konstruktor
 * domain penuh (siswa, jadwal, mapel) menyusul.
 */
public class Booking {

    private Long id;
    private StatusBooking status;
    private BigDecimal tarifSaatBooking;
    private LocalDateTime dibuatPada;
    private Absensi absensi;

    /** Konstruktor tanpa argumen untuk JPA nanti dan untuk test domain. */
    protected Booking() {
    }

    public Long getId() {
        return id;
    }

    public StatusBooking getStatus() {
        return status;
    }

    public BigDecimal getTarifSaatBooking() {
        return tarifSaatBooking;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }

    public Absensi getAbsensi() {
        return absensi;
    }
}