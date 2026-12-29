package com.aksora.absensi;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Akses data absensi; satu booking hanya boleh punya satu catatan. */
public interface AbsensiRepository extends JpaRepository<Absensi, Long> {

    Optional<Absensi> findByBookingId(Long bookingId);

    boolean existsByBookingId(Long bookingId);
}