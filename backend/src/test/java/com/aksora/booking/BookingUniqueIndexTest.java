package com.aksora.booking;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.aksora.common.enums.StatusBooking;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * Test integrasi indeks unik parsial: satu jadwal hanya boleh punya satu
 * booking aktif (MENUNGGU/DIKONFIRMASI/SELESAI) untuk R13.
 */
@SpringBootTest
@Import(com.aksora.TestcontainersConfiguration.class)
@Transactional
class BookingUniqueIndexTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void uniqueIndexMenolakDuaBookingAktifUntukSatuJadwal() {
        Long siswaId = jdbc.queryForObject(
                "INSERT INTO users (nama, email, password_hash, role, aktif, jenjang, sekolah) "
                        + "VALUES (?, ?, ?, 'SISWA', TRUE, 'SMA', 'SMA 11') RETURNING id",
                Long.class, "Budi", "budi@contoh.id", "hash");

        Long mentorId = jdbc.queryForObject(
                "INSERT INTO users (nama, email, password_hash, role, aktif, tarif_per_jam, terverifikasi) "
                        + "VALUES (?, ?, ?, 'MENTOR', TRUE, 100000, TRUE) RETURNING id",
                Long.class, "Rina", "rina@contoh.id", "hash");

        Long mapelId = jdbc.queryForObject(
                "INSERT INTO mapel (nama, jenjang) VALUES (?, 'SMA') RETURNING id",
                Long.class, "Matematika");

        Long jadwalId = jdbc.queryForObject(
                "INSERT INTO jadwal (mentor_id, tanggal, jam_mulai, jam_selesai, status) "
                        + "VALUES (?, DATE '2099-01-10', TIME '14:00', TIME '15:30', 'DIPESAN') RETURNING id",
                Long.class, mentorId);

        insertBooking(siswaId, jadwalId, mapelId, StatusBooking.MENUNGGU);

        assertThatThrownBy(() -> insertBooking(siswaId, jadwalId, mapelId, StatusBooking.MENUNGGU))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void insertBooking(Long siswaId, Long jadwalId, Long mapelId, StatusBooking status) {
        jdbc.update(
                "INSERT INTO booking (siswa_id, jadwal_id, mapel_id, status, tarif_saat_booking, dibuat_pada, version) "
                        + "VALUES (?, ?, ?, ?, 100000, TIMESTAMP '2099-01-01 00:00:00', 0)",
                siswaId, jadwalId, mapelId, status.name());
    }
}