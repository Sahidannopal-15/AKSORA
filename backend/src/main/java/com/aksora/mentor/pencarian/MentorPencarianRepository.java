package com.aksora.mentor.pencarian;

import java.util.List;
import java.util.Optional;

import com.aksora.mentor.Mentor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Query pencarian mentor terverifikasi dan aktif (F3, R5).
 * Dipisahkan dari {@code MentorRepository} milik Apta agar kepemilikan paket tetap rapi.
 */
public interface MentorPencarianRepository extends JpaRepository<Mentor, Long> {

    @Query("""
            SELECT DISTINCT m FROM Mentor m
            LEFT JOIN FETCH m.daftarMapel
            WHERE m.terverifikasi = true AND m.aktif = true
            ORDER BY m.nama ASC
            """)
    List<Mentor> findMentorTerverifikasiDanAktif();

    @Query("""
            SELECT m FROM Mentor m
            LEFT JOIN FETCH m.daftarMapel
            WHERE m.id = :id AND m.terverifikasi = true AND m.aktif = true
            """)
    Optional<Mentor> findDetailTerverifikasiDanAktifById(@Param("id") Long id);
}
