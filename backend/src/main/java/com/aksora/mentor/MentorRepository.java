package com.aksora.mentor;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Akses data mentor; aturan bisnis berada di class domain {@link Mentor}. */
public interface MentorRepository extends JpaRepository<Mentor, Long> {

    @EntityGraph(attributePaths = "daftarMapel")
    Optional<Mentor> findWithDaftarMapelById(Long id);
}
