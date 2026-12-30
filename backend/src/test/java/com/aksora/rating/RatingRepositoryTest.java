package com.aksora.rating;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.aksora.admin.Admin;
import com.aksora.booking.Booking;
import com.aksora.common.enums.Jenjang;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

/**
 * Test integrasi RatingRepository dengan PostgreSQL Testcontainers:
 * constraint unik satu rating per booking (R20) dan perhitungan rata-rata turunan (R21).
 */
@SpringBootTest
@Import(com.aksora.TestcontainersConfiguration.class)
@Transactional
class RatingRepositoryTest {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void rataRataByMentorIdMenghitungRataRataDenganBenarDanNullBilaKosong() {
        Admin admin = new Admin("Admin", "admin-r21@contoh.id", "hash");
        entityManager.persist(admin);

        Mapel mapel = new Mapel("Fisika R21", Jenjang.SMA);
        entityManager.persist(mapel);

        Mentor mentor = new Mentor("Rina", "rina-r21@contoh.id", "hash");
        mentor.ubahProfil("Bio", new BigDecimal("100000"));
        mentor.tambahMapel(mapel);
        mentor.verifikasi(admin);
        entityManager.persist(mentor);

        Mentor mentorTanpaUlasan = new Mentor("Dimas", "dimas-r21@contoh.id", "hash");
        mentorTanpaUlasan.ubahProfil("Bio", new BigDecimal("80000"));
        mentorTanpaUlasan.tambahMapel(mapel);
        mentorTanpaUlasan.verifikasi(admin);
        entityManager.persist(mentorTanpaUlasan);

        Siswa siswa = new Siswa("Budi", "budi-r21@contoh.id", "hash", Jenjang.SMA, "SMA 1");
        entityManager.persist(siswa);

        Jadwal j1 = new Jadwal(mentor, LocalDate.of(2099, 5, 1), LocalTime.of(9, 0), LocalTime.of(10, 0));
        Jadwal j2 = new Jadwal(mentor, LocalDate.of(2099, 5, 2), LocalTime.of(9, 0), LocalTime.of(10, 0));
        entityManager.persist(j1);
        entityManager.persist(j2);

        Booking b1 = new Booking(siswa, j1, mapel);
        Booking b2 = new Booking(siswa, j2, mapel);
        entityManager.persist(b1);
        entityManager.persist(b2);
        entityManager.flush();

        assertThat(ratingRepository.rataRataByMentorId(mentorTanpaUlasan.getId())).isNull();

        ratingRepository.save(new Rating(b1, 5, "Mantap"));
        ratingRepository.save(new Rating(b2, 4, "Jelas"));
        entityManager.flush();

        assertThat(ratingRepository.rataRataByMentorId(mentor.getId())).isEqualTo(4.5);
        assertThat(ratingRepository.hitungByMentorId(mentor.getId())).isEqualTo(2L);
        assertThat(ratingRepository.findDaftarUlasanByMentorId(mentor.getId())).hasSize(2);
    }

    @Test
    void hanyaSatuRatingPerBookingDijagaUniqueConstraint() {
        Admin admin = new Admin("Admin", "admin-uk@contoh.id", "hash");
        entityManager.persist(admin);

        Mapel mapel = new Mapel("Kimia R20", Jenjang.SMA);
        entityManager.persist(mapel);

        Mentor mentor = new Mentor("Rina", "rina-uk@contoh.id", "hash");
        mentor.ubahProfil("Bio", new BigDecimal("100000"));
        mentor.tambahMapel(mapel);
        mentor.verifikasi(admin);
        entityManager.persist(mentor);

        Siswa siswa = new Siswa("Budi", "budi-uk@contoh.id", "hash", Jenjang.SMA, "SMA 1");
        entityManager.persist(siswa);

        Jadwal jadwal = new Jadwal(mentor, LocalDate.of(2099, 6, 1), LocalTime.of(14, 0), LocalTime.of(15, 0));
        entityManager.persist(jadwal);

        Booking booking = new Booking(siswa, jadwal, mapel);
        entityManager.persist(booking);
        entityManager.flush();

        ratingRepository.saveAndFlush(new Rating(booking, 5, "Pertama"));

        assertThatThrownBy(() -> ratingRepository.saveAndFlush(new Rating(booking, 3, "Kedua")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
