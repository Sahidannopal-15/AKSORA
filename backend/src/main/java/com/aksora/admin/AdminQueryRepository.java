package com.aksora.admin;

import com.aksora.mentor.Mentor;
import com.aksora.user.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Query baca lintas entitas untuk modul administrasi (F9).
 * Dipisahkan di paket {@code com.aksora.admin} agar tidak mengubah repository milik anggota lain.
 */
public interface AdminQueryRepository extends JpaRepository<User, Long> {

    @Query("""
            SELECT DISTINCT m
            FROM Mentor m
            LEFT JOIN FETCH m.daftarMapel
            ORDER BY m.terverifikasi ASC, m.nama ASC, m.id ASC
            """)
    List<Mentor> findDaftarMentor();

    @Query("""
            SELECT u
            FROM User u
            ORDER BY u.id ASC
            """)
    List<User> findDaftarUser();

    @Query("""
            SELECT CASE WHEN COUNT(m) > 0 THEN true ELSE false END
            FROM Mentor m
            JOIN m.daftarMapel mp
            WHERE mp.id = :mapelId
            """)
    boolean existsMentorMengajarMapel(@Param("mapelId") Long mapelId);

    @Query("""
            SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
            FROM Booking b
            WHERE b.mapel.id = :mapelId
            """)
    boolean existsBookingMemakaiMapel(@Param("mapelId") Long mapelId);

    @Query("SELECT COUNT(s) FROM Siswa s")
    long hitungTotalSiswa();

    @Query("SELECT COUNT(m) FROM Mentor m")
    long hitungTotalMentor();

    @Query("SELECT COUNT(m) FROM Mentor m WHERE m.terverifikasi = false")
    long hitungMentorMenungguVerifikasi();

    @Query("SELECT COUNT(b) FROM Booking b")
    long hitungTotalBooking();

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = com.aksora.common.enums.StatusBooking.SELESAI")
    long hitungBookingSelesai();
}
