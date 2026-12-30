package com.aksora.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import com.aksora.admin.Admin;
import com.aksora.booking.dto.BookingResponse;
import com.aksora.booking.dto.BuatBookingRequest;
import com.aksora.booking.dto.CatatAbsensiRequest;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.jadwal.Jadwal;
import com.aksora.jadwal.JadwalRepository;
import com.aksora.mapel.Mapel;
import com.aksora.mapel.MapelRepository;
import com.aksora.mentor.Mentor;
import com.aksora.pembayaran.Pembayaran;
import com.aksora.pembayaran.Qris;
import com.aksora.user.Siswa;
import com.aksora.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

/** Test service Booking (F5): orkestrasi aktor, kepemilikan, dan bentrok data. */
class BookingServiceTest {

    private static final LocalDate HARI_DEPAN = LocalDate.of(2099, 2, 10);

    private final BookingRepository bookingRepository = mock(BookingRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final JadwalRepository jadwalRepository = mock(JadwalRepository.class);
    private final MapelRepository mapelRepository = mock(MapelRepository.class);

    private final BookingService service =
            new BookingService(bookingRepository, userRepository, jadwalRepository, mapelRepository);

    private final Admin admin = new Admin("Admin", "admin@contoh.id", "hash");

    private Siswa siswa(Long id, Jenjang jenjang) {
        Siswa s = new Siswa("Budi", "budi" + id + "@contoh.id", "hash", jenjang, "SMA 1");
        ReflectionTestUtils.setField(s, "id", id);
        return s;
    }

    private Mentor mentor(Long id, Mapel mapel) {
        Mentor m = new Mentor("Rina", "rina" + id + "@contoh.id", "hash");
        ReflectionTestUtils.setField(m, "id", id);
        m.ubahProfil("Mentor berpengalaman", new BigDecimal("100000"));
        m.tambahMapel(mapel);
        m.verifikasi(admin);
        return m;
    }

    private Mapel mapel(Long id, String nama, Jenjang jenjang) {
        Mapel mp = new Mapel(nama, jenjang);
        ReflectionTestUtils.setField(mp, "id", id);
        return mp;
    }

    private Jadwal jadwal(Long id, Mentor m, LocalDate tanggal, LocalTime mulai, LocalTime selesai) {
        Jadwal j = new Jadwal(m, tanggal, mulai, selesai);
        ReflectionTestUtils.setField(j, "id", id);
        return j;
    }

    @Test
    void buatBookingBerhasilLewatSiswaDanMengembalikanDetailLengkap() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Mentor m = mentor(2L, mp);
        Jadwal j = jadwal(10L, m, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 30));

        when(userRepository.findById(1L)).thenReturn(Optional.of(s));
        when(jadwalRepository.findById(10L)).thenReturn(Optional.of(j));
        when(mapelRepository.findById(3L)).thenReturn(Optional.of(mp));
        when(bookingRepository.findBySiswaIdAndStatusIn(1L,
                List.of(StatusBooking.MENUNGGU, StatusBooking.DIKONFIRMASI)))
                .thenReturn(List.of());
        when(bookingRepository.saveAndFlush(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            ReflectionTestUtils.setField(b, "id", 101L);
            return b;
        });

        BookingResponse respons = service.buat(1L, new BuatBookingRequest(10L, 3L));

        assertThat(respons.id()).isEqualTo(101L);
        assertThat(respons.status()).isEqualTo(StatusBooking.MENUNGGU);
        assertThat(respons.tarif()).isEqualByComparingTo(new BigDecimal("150000"));
        assertThat(respons.siswa().id()).isEqualTo(1L);
        assertThat(respons.mentor().id()).isEqualTo(2L);
        assertThat(respons.mapel().id()).isEqualTo(3L);
        assertThat(respons.jadwal().id()).isEqualTo(10L);
        assertThat(respons.pembayaran()).isNull();
        assertThat(respons.absensi()).isNull();
    }

    @Test
    void buatBookingMenolakNonSiswa() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Mentor m = mentor(2L, mp);
        when(userRepository.findById(2L)).thenReturn(Optional.of(m));

        assertThatThrownBy(() -> service.buat(2L, new BuatBookingRequest(10L, 3L)))
                .isInstanceOf(DilarangException.class);
    }

    @Test
    void buatBookingMenolakJadwalBentrokDenganBookingAktifSiswa() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Mentor m = mentor(2L, mp);
        Jadwal j1 = jadwal(10L, m, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 30));
        Jadwal j2 = jadwal(11L, m, HARI_DEPAN, LocalTime.of(15, 0), LocalTime.of(16, 0));
        Booking aktif = new Booking(s, j1, mp);

        when(userRepository.findById(1L)).thenReturn(Optional.of(s));
        when(jadwalRepository.findById(11L)).thenReturn(Optional.of(j2));
        when(mapelRepository.findById(3L)).thenReturn(Optional.of(mp));
        when(bookingRepository.findBySiswaIdAndStatusIn(1L,
                List.of(StatusBooking.MENUNGGU, StatusBooking.DIKONFIRMASI)))
                .thenReturn(List.of(aktif));

        assertThatThrownBy(() -> service.buat(1L, new BuatBookingRequest(11L, 3L)))
                .isInstanceOf(AturanBisnisException.class);
    }

    @Test
    void buatBookingMeneruskanDataIntegrityViolationUntuk409() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Mentor m = mentor(2L, mp);
        Jadwal j = jadwal(10L, m, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 30));

        when(userRepository.findById(1L)).thenReturn(Optional.of(s));
        when(jadwalRepository.findById(10L)).thenReturn(Optional.of(j));
        when(mapelRepository.findById(3L)).thenReturn(Optional.of(mp));
        when(bookingRepository.findBySiswaIdAndStatusIn(1L,
                List.of(StatusBooking.MENUNGGU, StatusBooking.DIKONFIRMASI)))
                .thenReturn(List.of());
        when(bookingRepository.saveAndFlush(any(Booking.class)))
                .thenThrow(new DataIntegrityViolationException("uk_booking_aktif_jadwal"));

        assertThatThrownBy(() -> service.buat(1L, new BuatBookingRequest(10L, 3L)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void konfirmasiOlehMentorPemilikBerhasil() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Mentor m = mentor(2L, mp);
        Jadwal j = jadwal(10L, m, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 30));
        Booking b = new Booking(s, j, mp);
        ReflectionTestUtils.setField(b, "id", 101L);

        when(userRepository.findById(2L)).thenReturn(Optional.of(m));
        when(bookingRepository.findDetailById(101L)).thenReturn(Optional.of(b));
        when(bookingRepository.saveAndFlush(b)).thenReturn(b);

        BookingResponse respons = service.konfirmasi(2L, 101L);

        assertThat(respons.status()).isEqualTo(StatusBooking.DIKONFIRMASI);
    }

    @Test
    void konfirmasiOlehMentorLainDitolak() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Mentor pemilik = mentor(2L, mp);
        Mentor lain = mentor(9L, mp);
        Jadwal j = jadwal(10L, pemilik, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 30));
        Booking b = new Booking(s, j, mp);
        ReflectionTestUtils.setField(b, "id", 101L);

        when(userRepository.findById(9L)).thenReturn(Optional.of(lain));
        when(bookingRepository.findDetailById(101L)).thenReturn(Optional.of(b));

        assertThatThrownBy(() -> service.konfirmasi(9L, 101L))
                .isInstanceOf(DilarangException.class);
    }

    @Test
    void tolakDanBatalkanOlehPemilikMelepasJadwal() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Mentor m = mentor(2L, mp);
        Jadwal jTolak = jadwal(10L, m, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 0));
        Jadwal jBatal = jadwal(11L, m, HARI_DEPAN.plusDays(1), LocalTime.of(14, 0), LocalTime.of(15, 0));
        Booking bTolak = new Booking(s, jTolak, mp);
        Booking bBatal = new Booking(s, jBatal, mp);
        ReflectionTestUtils.setField(bTolak, "id", 101L);
        ReflectionTestUtils.setField(bBatal, "id", 102L);

        when(userRepository.findById(2L)).thenReturn(Optional.of(m));
        when(userRepository.findById(1L)).thenReturn(Optional.of(s));
        when(bookingRepository.findDetailById(101L)).thenReturn(Optional.of(bTolak));
        when(bookingRepository.findDetailById(102L)).thenReturn(Optional.of(bBatal));
        when(bookingRepository.saveAndFlush(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponse ditolak = service.tolak(2L, 101L);
        BookingResponse dibatalkan = service.batalkan(1L, 102L);

        assertThat(ditolak.status()).isEqualTo(StatusBooking.DITOLAK);
        assertThat(jTolak.isTersedia()).isTrue();
        assertThat(dibatalkan.status()).isEqualTo(StatusBooking.DIBATALKAN);
        assertThat(jBatal.isTersedia()).isTrue();
    }

    @Test
    void catatAbsensiOlehMentorPemilikMengubahBookingMenjadiSelesai() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Mentor m = mentor(2L, mp);
        Jadwal j = jadwal(10L, m, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 30));
        Booking b = new Booking(s, j, mp);
        ReflectionTestUtils.setField(b, "id", 101L);
        b.konfirmasi();
        Pembayaran pembayaran = new Pembayaran(b, b.hitungBiaya());
        pembayaran.proses(new Qris());
        ReflectionTestUtils.setField(b, "pembayaran", pembayaran);

        when(userRepository.findById(2L)).thenReturn(Optional.of(m));
        when(bookingRepository.findDetailById(101L)).thenReturn(Optional.of(b));
        when(bookingRepository.saveAndFlush(b)).thenReturn(b);

        BookingResponse respons = service.catatAbsensi(2L, 101L,
                new CatatAbsensiRequest(StatusAbsensi.HADIR, "Tepat waktu"));

        assertThat(respons.status()).isEqualTo(StatusBooking.SELESAI);
        assertThat(respons.absensi()).isNotNull();
        assertThat(respons.absensi().status()).isEqualTo(StatusAbsensi.HADIR);
        assertThat(respons.absensi().catatan()).isEqualTo("Tepat waktu");
    }

    @Test
    void catatAbsensiOlehMentorLainDitolak() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Mentor pemilik = mentor(2L, mp);
        Mentor lain = mentor(9L, mp);
        Jadwal j = jadwal(10L, pemilik, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 30));
        Booking b = new Booking(s, j, mp);
        ReflectionTestUtils.setField(b, "id", 101L);
        b.konfirmasi();
        Pembayaran pembayaran = new Pembayaran(b, b.hitungBiaya());
        pembayaran.proses(new Qris());
        ReflectionTestUtils.setField(b, "pembayaran", pembayaran);

        when(userRepository.findById(9L)).thenReturn(Optional.of(lain));
        when(bookingRepository.findDetailById(101L)).thenReturn(Optional.of(b));

        assertThatThrownBy(() -> service.catatAbsensi(9L, 101L,
                new CatatAbsensiRequest(StatusAbsensi.HADIR, "Hadir")))
                .isInstanceOf(DilarangException.class);
    }

    @Test
    void detailOlehPihakLainDitolak() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Siswa orangLain = siswa(7L, Jenjang.SMA);
        Mentor m = mentor(2L, mp);
        Jadwal j = jadwal(10L, m, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 0));
        Booking b = new Booking(s, j, mp);
        ReflectionTestUtils.setField(b, "id", 101L);

        when(userRepository.findById(7L)).thenReturn(Optional.of(orangLain));
        when(bookingRepository.findDetailById(101L)).thenReturn(Optional.of(b));

        assertThatThrownBy(() -> service.detail(7L, 101L))
                .isInstanceOf(DilarangException.class);
    }

    @Test
    void detailBookingTidakDitemukanMelempar404() {
        Siswa s = siswa(1L, Jenjang.SMA);
        when(userRepository.findById(1L)).thenReturn(Optional.of(s));
        when(bookingRepository.findDetailById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.detail(1L, 999L))
                .isInstanceOf(TidakDitemukanException.class);
    }

    @Test
    void daftarUntukUserMenyesuaikanPeran() {
        Mapel mp = mapel(3L, "Matematika", Jenjang.SMA);
        Siswa s = siswa(1L, Jenjang.SMA);
        Mentor m = mentor(2L, mp);
        Jadwal j = jadwal(10L, m, HARI_DEPAN, LocalTime.of(14, 0), LocalTime.of(15, 0));
        Booking b = new Booking(s, j, mp);
        ReflectionTestUtils.setField(b, "id", 101L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(s));
        when(userRepository.findById(2L)).thenReturn(Optional.of(m));
        when(bookingRepository.findBySiswaIdOrderByDibuatPadaDesc(1L)).thenReturn(List.of(b));
        when(bookingRepository.findByJadwalMentorIdOrderByDibuatPadaDesc(2L)).thenReturn(List.of(b));

        assertThat(service.daftarUntukUser(1L)).hasSize(1);
        assertThat(service.daftarUntukUser(2L)).hasSize(1);
    }
}
