package com.aksora.booking;

import com.aksora.absensi.Absensi;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.enums.StatusBooking;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

    /**
     * Menghitung biaya sesi dari tarif per jam dan durasi dalam menit.
     *
     * <p>Hasil dibulatkan ke rupiah penuh (scale 0) dengan pembulatan
     * {@link RoundingMode#HALF_UP}.</p>
     *
     * @param tarifPerJam tarif per jam dalam rupiah, harus lebih dari 0
     * @param durasiMenit durasi sesi dalam menit, harus lebih dari 0
     * @return biaya dalam rupiah
     * @throws AturanBisnisException bila {@code tarifPerJam} null atau tidak
     *         lebih dari 0, atau {@code durasiMenit} kurang dari atau sama
     *         dengan 0
     */
    public static BigDecimal hitungBiaya(BigDecimal tarifPerJam, long durasiMenit) {
        if (tarifPerJam == null) {
            throw new AturanBisnisException("Tarif per jam wajib diisi.");
        }
        if (tarifPerJam.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AturanBisnisException("Tarif per jam harus lebih dari Rp0.");
        }
        if (durasiMenit <= 0) {
            throw new AturanBisnisException("Durasi sesi harus lebih dari 0 menit.");
        }

        return tarifPerJam.multiply(BigDecimal.valueOf(durasiMenit))
                .divide(BigDecimal.valueOf(60), 0, RoundingMode.HALF_UP);
    }

    /**
     * Biaya booking ini.
     *
     * TODO Naufal: T4.3, setelah Jadwal ada di main.
     */
    public BigDecimal hitungBiaya() {
        throw new UnsupportedOperationException("TODO Naufal: T4.3, setelah Jadwal ada di main");
    }
}