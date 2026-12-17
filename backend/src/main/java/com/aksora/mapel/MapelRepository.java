package com.aksora.mapel;

import com.aksora.common.enums.Jenjang;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Akses data mapel; aturan bisnis tetap di service atau class domain. */
public interface MapelRepository extends JpaRepository<Mapel, Long> {

    Optional<Mapel> findByNamaAndJenjang(String nama, Jenjang jenjang);

    boolean existsByNamaAndJenjang(String nama, Jenjang jenjang);

    List<Mapel> findAllByOrderByNamaAscJenjangAsc();
}