package com.aksora.rating;

import com.aksora.booking.Booking;
import com.aksora.common.exception.AturanBisnisException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * Penilaian dan ulasan siswa untuk satu sesi booking yang telah selesai dan dihadiri (F8, R20).
 *
 * <p>Validasi skor (1-5) dijaga oleh konstruktor melalui {@link #isSkorValid(int)};
 * penjagaan status booking dan kehadiran dijaga oleh {@code Siswa.beriRating}
 * serta {@code Booking.tambahRating}.</p>
 */
@Entity
@Table(name = "rating")
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(name = "skor", nullable = false)
    private int skor;

    @Column(name = "ulasan", columnDefinition = "TEXT")
    private String ulasan;

    @Column(name = "dibuat_pada", nullable = false)
    private LocalDateTime dibuatPada;

    /** Konstruktor tanpa argumen hanya untuk JPA. */
    protected Rating() {
    }

    /**
     * Membuat rating untuk sebuah booking dengan skor 1 sampai 5 (R20).
     *
     * @param booking booking yang dinilai, wajib tidak null
     * @param skor nilai bintang 1-5
     * @param ulasan komentar ulasan opsional
     * @throws AturanBisnisException bila booking null atau skor di luar 1-5
     */
    public Rating(Booking booking, int skor, String ulasan) {
        if (booking == null) {
            throw new AturanBisnisException("Booking wajib diisi sebelum memberi ulasan.");
        }
        if (!isSkorValid(skor)) {
            throw new AturanBisnisException("Skor rating harus antara 1 sampai 5.");
        }
        String ulasanBersih = ulasan == null ? "" : ulasan.trim();
        if (ulasanBersih.length() > 1000) {
            throw new AturanBisnisException("Ulasan maksimal 1000 karakter.");
        }
        this.booking = booking;
        this.skor = skor;
        this.ulasan = ulasanBersih;
        this.dibuatPada = LocalDateTime.now(ZoneId.of("Asia/Jakarta"));
    }

    /** Memeriksa apakah skor berada dalam rentang sah 1-5 (R20). */
    public static boolean isSkorValid(int skor) {
        return skor >= 1 && skor <= 5;
    }

    public Long getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public int getSkor() {
        return skor;
    }

    public String getUlasan() {
        return ulasan;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }
}
