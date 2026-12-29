package com.aksora.jadwal;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JadwalRepository extends JpaRepository<Jadwal, Long> {

    List<Jadwal> findByMentorIdOrderByTanggalAscJamMulaiAsc(Long mentorId);
}
