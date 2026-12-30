package com.aksora.rating;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Akses data rating dan perhitungan rata-rata turunan mentor (F8, R21). */
public interface RatingRepository extends JpaRepository<Rating, Long> {

    Optional<Rating> findByBookingId(Long bookingId);

    boolean existsByBookingId(Long bookingId);

    /**
     * Menghitung rating rata-rata mentor langsung dari data rating (R21: nilai turunan, tidak disimpan).
     * Mengembalikan {@code null} bila mentor belum memiliki ulasan.
     */
    @Query("""
            SELECT AVG(r.skor)
            FROM Rating r
            WHERE r.booking.jadwal.mentor.id = :mentorId
            """)
    Double rataRataByMentorId(@Param("mentorId") Long mentorId);

    @Query("""
            SELECT COUNT(r)
            FROM Rating r
            WHERE r.booking.jadwal.mentor.id = :mentorId
            """)
    long hitungByMentorId(@Param("mentorId") Long mentorId);

    @Query("""
            SELECT r
            FROM Rating r
            JOIN FETCH r.booking b
            JOIN FETCH b.siswa
            JOIN FETCH b.mapel
            WHERE b.jadwal.mentor.id = :mentorId
            ORDER BY r.dibuatPada DESC, r.id DESC
            """)
    List<Rating> findDaftarUlasanByMentorId(@Param("mentorId") Long mentorId);
}
