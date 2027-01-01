package com.aksora.booking;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.aksora.common.enums.StatusBooking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Akses data booking (F5). */
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /** Kontrak untuk F4 (Izanaqi, R9): slot yang pernah punya booking tidak boleh dihapus. */
    boolean existsByJadwalId(Long jadwalId);

    @EntityGraph(attributePaths = {"jadwal"})
    List<Booking> findBySiswaIdAndStatusIn(Long siswaId, Collection<StatusBooking> statuses);

    @EntityGraph(attributePaths = {"siswa", "jadwal", "jadwal.mentor", "mapel", "pembayaran", "absensi", "rating"})
    List<Booking> findBySiswaIdOrderByDibuatPadaDesc(Long siswaId);

    @EntityGraph(attributePaths = {"siswa", "jadwal", "jadwal.mentor", "mapel", "pembayaran", "absensi", "rating"})
    List<Booking> findByJadwalMentorIdOrderByDibuatPadaDesc(Long mentorId);

    @EntityGraph(attributePaths = {"siswa", "jadwal", "jadwal.mentor", "mapel", "pembayaran", "absensi", "rating"})
    Optional<Booking> findDetailById(Long id);
}
