package com.aksora.kelas;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KelasRepository extends JpaRepository<Kelas, Long> {
    List<Kelas> findByMentorIdOrderByNamaAsc(Long mentorId);

    List<Kelas> findByDaftarSiswaIdOrderByNamaAsc(Long siswaId);
}