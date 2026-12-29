package com.aksora.absensi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import com.aksora.admin.Admin;
import com.aksora.booking.Booking;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

/**
 * Test integrasi mapping JPA dan pembatasan unik absensi per booking.
 */
@SpringBootTest
@Import(com.aksora.TestcontainersConfiguration.class)
@Transactional
class AbsensiRepositoryTest {

    @Autowired
    private AbsensiRepository absensiRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void absensiTersimpanDanDitemukanBerdasarkanBooking() {
        Booking booking = bookingPertama();
        entityManager.persist(booking);
        entityManager.flush();

        absensiRepository.save(new Absensi(booking, StatusAbsensi.HADIR, "Tepat waktu"));

        assertThat(absensiRepository.findByBookingId(booking.getId()))
                .hasValueSatisfying(absensi -> {
                    assertThat(absensi.getStatus()).isEqualTo(StatusAbsensi.HADIR);
                    assertThat(absensi.getCatatan()).isEqualTo("Tepat waktu");
                });
    }

    @Test
    void hanyaSatuAbsensiPerBooking() {
        Booking booking = bookingPertama();
        entityManager.persist(booking);
        entityManager.flush();

        absensiRepository.saveAndFlush(new Absensi(booking, StatusAbsensi.HADIR, null));

        assertThatThrownBy(() -> absensiRepository.saveAndFlush(
                new Absensi(booking, StatusAbsensi.IZIN, null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Booking bookingPertama() {
        Admin admin = new Admin("Admin", "admin@contoh.id", "hash");
        entityManager.persist(admin);

        Mentor mentor = new Mentor("Rina", "rina@contoh.id", "hash");
        mentor.ubahProfil("Biaya les", new BigDecimal("100000"));
        Mapel mapel = new Mapel("Matematika", Jenjang.SMA);
        entityManager.persist(mapel);
        mentor.tambahMapel(mapel);
        mentor.verifikasi(admin);
        entityManager.persist(mentor);

        Siswa siswa = new Siswa("Budi", "budi@contoh.id", "hash", Jenjang.SMA, "SMA 11");
        entityManager.persist(siswa);

        Jadwal jadwal = new Jadwal(mentor, LocalDate.of(2099, 1, 10),
                LocalTime.of(14, 0), LocalTime.of(15, 30));
        entityManager.persist(jadwal);

        Booking booking = new Booking(siswa, jadwal, mapel);
        entityManager.persist(booking);
        entityManager.flush();
        return booking;
    }
}