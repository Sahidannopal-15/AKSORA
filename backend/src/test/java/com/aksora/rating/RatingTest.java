package com.aksora.rating;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.aksora.absensi.Absensi;
import com.aksora.admin.Admin;
import com.aksora.booking.Booking;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Test domain murni untuk Rating, Booking.tambahRating, dan Siswa.beriRating (F8, R20). */
class RatingTest {

    private static final LocalDate HARI_DEPAN = LocalDate.of(2099, 3, 15);

    private final Admin admin = new Admin("Admin", "admin@contoh.id", "hash");
    private final Mapel matematika = new Mapel("Matematika", Jenjang.SMA);

    private Siswa buatSiswa(Long id, String nama) {
        Siswa siswa = new Siswa(nama, nama.toLowerCase() + "@contoh.id", "hash", Jenjang.SMA, "SMA 1");
        ReflectionTestUtils.setField(siswa, "id", id);
        return siswa;
    }

    private Booking buatBooking(Siswa siswa, StatusBooking status, StatusAbsensi statusAbsensi) {
        Mentor mentor = new Mentor("Rina", "rina@contoh.id", "hash");
        ReflectionTestUtils.setField(mentor, "id", 10L);
        mentor.ubahProfil("Guru Matematika", new BigDecimal("100000"));
        mentor.tambahMapel(matematika);
        mentor.verifikasi(admin);

        Jadwal jadwal = new Jadwal(mentor, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 30));
        Booking booking = new Booking(siswa, jadwal, matematika);
        ReflectionTestUtils.setField(booking, "id", 100L);
        ReflectionTestUtils.setField(booking, "status", status);
        if (statusAbsensi != null) {
            Absensi absensi = new Absensi(booking, statusAbsensi, "Catatan sesi");
            ReflectionTestUtils.setField(booking, "absensi", absensi);
        }
        return booking;
    }

    @Test
    void isSkorValidHanyaBenarUntukSatuSampaiLima() {
        assertThat(Rating.isSkorValid(0)).isFalse();
        assertThat(Rating.isSkorValid(-1)).isFalse();
        assertThat(Rating.isSkorValid(6)).isFalse();
        for (int skor = 1; skor <= 5; skor++) {
            assertThat(Rating.isSkorValid(skor)).isTrue();
        }
    }

    @Test
    void konstruktorRatingMenolakSkorDiLuarRentangDanBookingNull() {
        Siswa siswa = buatSiswa(1L, "Budi");
        Booking booking = buatBooking(siswa, StatusBooking.SELESAI, StatusAbsensi.HADIR);

        assertThatThrownBy(() -> new Rating(null, 5, "Bagus"))
                .isInstanceOf(AturanBisnisException.class);
        assertThatThrownBy(() -> new Rating(booking, 0, "Terlalu rendah"))
                .isInstanceOf(AturanBisnisException.class);
        assertThatThrownBy(() -> new Rating(booking, 6, "Terlalu tinggi"))
                .isInstanceOf(AturanBisnisException.class);
    }

    @Test
    void beriRatingBerhasilPadaSesiSelesaiDenganAbsensiHadir() {
        Siswa siswa = buatSiswa(1L, "Budi");
        Booking booking = buatBooking(siswa, StatusBooking.SELESAI, StatusAbsensi.HADIR);

        Rating rating = siswa.beriRating(booking, 5, "  Penjelasannya sangat runtut.  ");

        assertThat(rating.getBooking()).isSameAs(booking);
        assertThat(rating.getSkor()).isEqualTo(5);
        assertThat(rating.getUlasan()).isEqualTo("Penjelasannya sangat runtut.");
        assertThat(rating.getDibuatPada()).isNotNull();
        assertThat(booking.getRating()).isSameAs(rating);
    }

    @Test
    void beriRatingDitolakPadaSesiBelumSelesai() {
        Siswa siswa = buatSiswa(1L, "Budi");
        Booking menunggu = buatBooking(siswa, StatusBooking.MENUNGGU, null);
        Booking dikonfirmasi = buatBooking(siswa, StatusBooking.DIKONFIRMASI, StatusAbsensi.HADIR);

        assertThatThrownBy(() -> siswa.beriRating(menunggu, 5, "Cepat"))
                .isInstanceOf(AturanBisnisException.class);
        assertThatThrownBy(() -> siswa.beriRating(dikonfirmasi, 5, "Cepat"))
                .isInstanceOf(AturanBisnisException.class);
    }

    @Test
    void beriRatingDitolakBilaAbsensiBukanHadir() {
        Siswa siswa = buatSiswa(1L, "Budi");
        Booking tidakHadir = buatBooking(siswa, StatusBooking.SELESAI, StatusAbsensi.TIDAK_HADIR);
        Booking izin = buatBooking(siswa, StatusBooking.SELESAI, StatusAbsensi.IZIN);
        Booking tanpaAbsensi = buatBooking(siswa, StatusBooking.SELESAI, null);

        assertThatThrownBy(() -> siswa.beriRating(tidakHadir, 4, "Absen"))
                .isInstanceOf(AturanBisnisException.class);
        assertThatThrownBy(() -> siswa.beriRating(izin, 4, "Izin"))
                .isInstanceOf(AturanBisnisException.class);
        assertThatThrownBy(() -> siswa.beriRating(tanpaAbsensi, 4, "Kosong"))
                .isInstanceOf(AturanBisnisException.class);
    }

    @Test
    void beriRatingGandaDitolak() {
        Siswa siswa = buatSiswa(1L, "Budi");
        Booking booking = buatBooking(siswa, StatusBooking.SELESAI, StatusAbsensi.HADIR);

        siswa.beriRating(booking, 5, "Ulasan pertama");

        assertThatThrownBy(() -> siswa.beriRating(booking, 4, "Ulasan kedua"))
                .isInstanceOf(AturanBisnisException.class);
    }

    @Test
    void beriRatingOlehSiswaLainDitolak() {
        Siswa pemilik = buatSiswa(1L, "Budi");
        Siswa orangLain = buatSiswa(2L, "Sinta");
        Booking booking = buatBooking(pemilik, StatusBooking.SELESAI, StatusAbsensi.HADIR);

        assertThatThrownBy(() -> orangLain.beriRating(booking, 5, "Bukan sesi saya"))
                .isInstanceOf(DilarangException.class);
    }
}
