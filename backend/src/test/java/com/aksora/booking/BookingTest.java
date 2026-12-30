package com.aksora.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import com.aksora.absensi.Absensi;
import com.aksora.admin.Admin;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.enums.StatusJadwal;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.pembayaran.Pembayaran;
import com.aksora.pembayaran.Qris;
import com.aksora.user.Siswa;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Test domain Booking tanpa Spring dan tanpa database.
 */
class BookingTest {

    private static final LocalDate HARI_DEPAN = LocalDate.of(2099, 1, 10);
    private static final BigDecimal TARIF = new BigDecimal("100000");

    private final Admin admin = new Admin("Admin", "admin@contoh.id", "hash");
    private final Siswa siswa = new Siswa("Budi", "budi@contoh.id", "hash", Jenjang.SMA, "SMA 11");
    private final Mapel matematika = new Mapel("Matematika", Jenjang.SMA);

    private Mentor mentorTerverifikasi() {
        Mentor mentor = new Mentor("Rina", "rina@contoh.id", "hash");
        mentor.ubahProfil("Biaya les", TARIF);
        mentor.tambahMapel(matematika);
        mentor.verifikasi(admin);
        return mentor;
    }

    private Jadwal slot(Mentor mentor, LocalDate tanggal) {
        return new Jadwal(mentor, tanggal, LocalTime.of(14, 0), LocalTime.of(15, 30));
    }

    @Test
    void bookingValidMenjadiMenungguDanMenandaiJadwalDipesan() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);

        Booking booking = new Booking(siswa, jadwal, matematika);

        assertThat(booking.getStatus()).isEqualTo(StatusBooking.MENUNGGU);
        assertThat(booking.getSiswa()).isSameAs(siswa);
        assertThat(booking.getJadwal()).isSameAs(jadwal);
        assertThat(booking.getMapel()).isSameAs(matematika);
        assertThat(booking.getTarifSaatBooking()).isEqualByComparingTo(TARIF);
        assertThat(jadwal.getStatus()).isEqualTo(StatusJadwal.DIPESAN);
    }

    @Test
    void bookingMenolakJadwalYangSudahDipesan() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        new Booking(siswa, jadwal, matematika);

        assertThatThrownBy(() -> new Booking(siswa, jadwal, matematika))
                .isInstanceOf(AturanBisnisException.class);
        assertThat(jadwal.getStatus()).isEqualTo(StatusJadwal.DIPESAN);
    }

    @Test
    void bookingMenolakMentorYangTidakMengajarMapelItu() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Mapel fisika = new Mapel("Fisika", Jenjang.SMA);

        assertThatThrownBy(() -> new Booking(siswa, jadwal, fisika))
                .isInstanceOf(AturanBisnisException.class);
        assertThat(jadwal.isTersedia()).isTrue();
    }

    @Test
    void bookingMenolakMentorBelumTerverifikasi() {
        Mentor mentor = new Mentor("Rina", "rina@contoh.id", "hash");
        mentor.ubahProfil("Biaya les", TARIF);
        mentor.tambahMapel(matematika);
        Jadwal jadwal = slot(mentor, HARI_DEPAN);

        assertThatThrownBy(() -> new Booking(siswa, jadwal, matematika))
                .isInstanceOf(AturanBisnisException.class);
        assertThat(jadwal.isTersedia()).isTrue();
    }

    @Test
    void bookingMenolakMentorYangNonaktif() {
        Mentor mentor = mentorTerverifikasi();
        mentor.ubahStatusAktif(admin, false);
        Jadwal jadwal = slot(mentor, HARI_DEPAN);

        assertThatThrownBy(() -> new Booking(siswa, jadwal, matematika))
                .isInstanceOf(AturanBisnisException.class);
        assertThat(jadwal.isTersedia()).isTrue();
    }

    @Test
    void bookingMenolakJenjangSiswaYangTidakCocok() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Siswa siswaSd = new Siswa("Ani", "ani@contoh.id", "hash", Jenjang.SD, "SD 3");

        assertThatThrownBy(() -> new Booking(siswaSd, jadwal, matematika))
                .isInstanceOf(AturanBisnisException.class);
        assertThat(jadwal.isTersedia()).isTrue();
    }

    @Test
    void biayaPakaiTarifSnapshotDanDurasiJadwal() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);

        assertThat(booking.hitungBiaya()).isEqualByComparingTo(new BigDecimal("150000"));

        mentor.ubahProfil("Biaya baru", new BigDecimal("120000"));
        assertThat(booking.hitungBiaya()).isEqualByComparingTo(new BigDecimal("150000"));
    }

    @Test
    void biaya45MenitDibuatkanDariDurasiJadwal() {
        Mentor mentor = mentorTerverifikasi();
        mentor.ubahProfil("Biaya 90 ribu", new BigDecimal("90000"));
        Jadwal jadwal = new Jadwal(mentor, HARI_DEPAN.plusDays(1),
                LocalTime.of(8, 0), LocalTime.of(8, 45));
        Booking booking = new Booking(siswa, jadwal, matematika);

        assertThat(booking.hitungBiaya()).isEqualByComparingTo(new BigDecimal("67500"));
    }

    private Booking denganClock(Jadwal jadwal, Clock jam) {
        return new Booking(siswa, jadwal, matematika, jam);
    }

    @Test
    void konfirmasiMenjadiDikonfirmasiBilaJadwalMasihDepan() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Clock jam = Clock.fixed(Instant.parse("2099-01-01T00:00:00Z"), ZoneId.of("Asia/Jakarta"));
        Booking booking = denganClock(jadwal, jam);

        booking.konfirmasi();

        assertThat(booking.getStatus()).isEqualTo(StatusBooking.DIKONFIRMASI);
    }

    @Test
    void konfirmasiDitolakBilaJadwalSudahLewat() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Clock jam = Clock.fixed(Instant.parse("2099-01-10T13:00:00Z"), ZoneId.of("Asia/Jakarta"));
        Booking booking = denganClock(jadwal, jam);

        assertThatThrownBy(booking::konfirmasi)
                .isInstanceOf(AturanBisnisException.class);
        assertThat(booking.getStatus()).isEqualTo(StatusBooking.MENUNGGU);
    }

    @Test
    void tolakMelepasJadwalDanMenandaiDitolak() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);

        booking.tolak();

        assertThat(booking.getStatus()).isEqualTo(StatusBooking.DITOLAK);
        assertThat(jadwal.isTersedia()).isTrue();
    }

    @Test
    void batalkanMelepasJadwalDanMenandaiDibatalkan() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);

        booking.batalkan();

        assertThat(booking.getStatus()).isEqualTo(StatusBooking.DIBATALKAN);
        assertThat(jadwal.isTersedia()).isTrue();
    }

    @Test
    void batalkanBolehSaatDikonfirmasiSelamaBelumLunas() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);
        booking.konfirmasi();

        booking.batalkan();

        assertThat(booking.getStatus()).isEqualTo(StatusBooking.DIBATALKAN);
        assertThat(jadwal.isTersedia()).isTrue();
    }

    @Test
    void transisiIlegalDitolak() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);
        booking.konfirmasi();

        assertThatThrownBy(booking::tolak)
                .isInstanceOf(AturanBisnisException.class);
        assertThatThrownBy(booking::konfirmasi)
                .isInstanceOf(AturanBisnisException.class);
    }

    @Test
    void batalkanSetelahDitolakDitolak() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);
        booking.tolak();

        assertThatThrownBy(booking::batalkan)
                .isInstanceOf(AturanBisnisException.class);
    }

    @Test
    void dimilikiOlehHanyaSiswaPembuat() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);
        Siswa lain = new Siswa("Sinta", "sinta@contoh.id", "hash", Jenjang.SMA, "SMA 11");
        ReflectionTestUtils.setField(siswa, "id", 1L);
        ReflectionTestUtils.setField(lain, "id", 2L);

        assertThat(booking.dimilikiOleh(siswa)).isTrue();
        assertThat(booking.dimilikiOleh(lain)).isFalse();
        assertThat(booking.dimilikiOleh(null)).isFalse();
    }

    @Test
    void isLunasBenarSaatPembayaranLunasDanBatalDitolak() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);
        booking.konfirmasi();
        Pembayaran pembayaran = new Pembayaran(booking, booking.hitungBiaya());
        pembayaran.proses(new Qris());
        ReflectionTestUtils.setField(booking, "pembayaran", pembayaran);

        assertThat(booking.isLunas()).isTrue();
        assertThatThrownBy(booking::batalkan)
                .isInstanceOf(AturanBisnisException.class)
                .hasMessageContaining("dibayar");
        assertThat(booking.getStatus()).isEqualTo(StatusBooking.DIKONFIRMASI);
    }

    @Test
    void isLunasFalseSaatBelumAdaPembayaran() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);

        assertThat(booking.isLunas()).isFalse();
    }

    private Booking bookingLunas() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);
        booking.konfirmasi();
        Pembayaran pembayaran = new Pembayaran(booking, booking.hitungBiaya());
        pembayaran.proses(new Qris());
        ReflectionTestUtils.setField(booking, "pembayaran", pembayaran);
        return booking;
    }

    @Test
    void tambahAbsensiMenjadiSelesaiDanMenyimpanCatatan() {
        Booking booking = bookingLunas();

        Absensi absensi = booking.tambahAbsensi(StatusAbsensi.HADIR, "Tepat waktu");

        assertThat(booking.getStatus()).isEqualTo(StatusBooking.SELESAI);
        assertThat(booking.getAbsensi()).isSameAs(absensi);
        assertThat(absensi.getStatus()).isEqualTo(StatusAbsensi.HADIR);
        assertThat(absensi.getCatatan()).isEqualTo("Tepat waktu");
        assertThat(absensi.getBooking()).isSameAs(booking);
    }

    @Test
    void tambahAbsensiMenolakSaatBelumLunas() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);
        booking.konfirmasi();

        assertThatThrownBy(() -> booking.tambahAbsensi(StatusAbsensi.HADIR, null))
                .isInstanceOf(AturanBisnisException.class)
                .hasMessageContaining("lunas");
        assertThat(booking.getStatus()).isEqualTo(StatusBooking.DIKONFIRMASI);
        assertThat(booking.getAbsensi()).isNull();
    }

    @Test
    void tambahAbsensiMenolakSaatBelumDikonfirmasi() {
        Mentor mentor = mentorTerverifikasi();
        Jadwal jadwal = slot(mentor, HARI_DEPAN);
        Booking booking = new Booking(siswa, jadwal, matematika);

        assertThatThrownBy(() -> booking.tambahAbsensi(StatusAbsensi.HADIR, null))
                .isInstanceOf(AturanBisnisException.class)
                .hasMessageContaining("dikonfirmasi");
        assertThat(booking.getStatus()).isEqualTo(StatusBooking.MENUNGGU);
        assertThat(booking.getAbsensi()).isNull();
    }

    @Test
    void tambahAbsensiMenolakDuaKali() {
        Booking booking = bookingLunas();
        booking.tambahAbsensi(StatusAbsensi.IZIN, "Izin");

        assertThatThrownBy(() -> booking.tambahAbsensi(StatusAbsensi.TIDAK_HADIR, "Ulang"))
                .isInstanceOf(AturanBisnisException.class)
                .hasMessageContaining("sudah pernah");
        assertThat(booking.getAbsensi().getStatus()).isEqualTo(StatusAbsensi.IZIN);
        assertThat(booking.getStatus()).isEqualTo(StatusBooking.SELESAI);
    }
}