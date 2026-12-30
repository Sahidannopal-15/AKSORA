package com.aksora.rating;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aksora.absensi.Absensi;
import com.aksora.admin.Admin;
import com.aksora.booking.Booking;
import com.aksora.booking.BookingRepository;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.mentor.MentorRepository;
import com.aksora.rating.dto.BuatRatingRequest;
import com.aksora.rating.dto.RatingResponse;
import com.aksora.user.Siswa;
import com.aksora.user.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Test orkestrasi RatingService (F8, R20). */
class RatingServiceTest {

    private final RatingRepository ratingRepository = mock(RatingRepository.class);
    private final BookingRepository bookingRepository = mock(BookingRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final MentorRepository mentorRepository = mock(MentorRepository.class);

    private final RatingService service = new RatingService(
            ratingRepository, bookingRepository, userRepository, mentorRepository);

    private final Admin admin = new Admin("Admin", "admin@contoh.id", "hash");

    private Siswa buatSiswa(Long id, String nama) {
        Siswa siswa = new Siswa(nama, nama.toLowerCase() + "@contoh.id", "hash", Jenjang.SMA, "SMA 1");
        ReflectionTestUtils.setField(siswa, "id", id);
        return siswa;
    }

    private Booking bookingSelesaiHadir(Siswa siswa) {
        Mapel mapel = new Mapel("Matematika", Jenjang.SMA);
        ReflectionTestUtils.setField(mapel, "id", 3L);

        Mentor mentor = new Mentor("Rina", "rina@contoh.id", "hash");
        ReflectionTestUtils.setField(mentor, "id", 10L);
        mentor.ubahProfil("Bio", new BigDecimal("90000"));
        mentor.tambahMapel(mapel);
        mentor.verifikasi(admin);

        Jadwal jadwal = new Jadwal(mentor, LocalDate.of(2099, 4, 1), LocalTime.of(9, 0), LocalTime.of(10, 0));
        Booking booking = new Booking(siswa, jadwal, mapel);
        ReflectionTestUtils.setField(booking, "id", 55L);
        ReflectionTestUtils.setField(booking, "status", StatusBooking.SELESAI);
        ReflectionTestUtils.setField(booking, "absensi", new Absensi(booking, StatusAbsensi.HADIR, "Hadir"));
        return booking;
    }

    @Test
    void beriRatingMenyimpanDanMengembalikanRespons() {
        Siswa siswa = buatSiswa(1L, "Budi");
        Booking booking = bookingSelesaiHadir(siswa);

        when(userRepository.findById(1L)).thenReturn(Optional.of(siswa));
        when(bookingRepository.findDetailById(55L)).thenReturn(Optional.of(booking));
        when(ratingRepository.existsByBookingId(55L)).thenReturn(false);
        when(ratingRepository.save(any(Rating.class))).thenAnswer(inv -> {
            Rating r = inv.getArgument(0);
            ReflectionTestUtils.setField(r, "id", 77L);
            return r;
        });

        RatingResponse hasil = service.beriRating(1L, 55L, new BuatRatingRequest(5, "Sangat membantu"));

        assertThat(hasil.id()).isEqualTo(77L);
        assertThat(hasil.bookingId()).isEqualTo(55L);
        assertThat(hasil.skor()).isEqualTo(5);
        assertThat(hasil.ulasan()).isEqualTo("Sangat membantu");
        assertThat(hasil.siswaNama()).isEqualTo("Budi");
        assertThat(hasil.mapelNama()).isEqualTo("Matematika");
    }

    @Test
    void beriRatingMenolakSiswaLainDanNonSiswa() {
        Siswa pemilik = buatSiswa(1L, "Budi");
        Siswa orangLain = buatSiswa(2L, "Sinta");
        Mentor mentor = new Mentor("Rina", "rina@contoh.id", "hash");
        ReflectionTestUtils.setField(mentor, "id", 3L);
        Booking booking = bookingSelesaiHadir(pemilik);

        when(userRepository.findById(2L)).thenReturn(Optional.of(orangLain));
        when(userRepository.findById(3L)).thenReturn(Optional.of(mentor));
        when(bookingRepository.findDetailById(55L)).thenReturn(Optional.of(booking));

        assertThatThrownBy(() -> service.beriRating(2L, 55L, new BuatRatingRequest(4, "Coba")))
                .isInstanceOf(DilarangException.class);
        assertThatThrownBy(() -> service.beriRating(3L, 55L, new BuatRatingRequest(4, "Coba")))
                .isInstanceOf(DilarangException.class);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void beriRatingMenolakBilaSudahPernahDinilai() {
        Siswa siswa = buatSiswa(1L, "Budi");
        Booking booking = bookingSelesaiHadir(siswa);

        when(userRepository.findById(1L)).thenReturn(Optional.of(siswa));
        when(bookingRepository.findDetailById(55L)).thenReturn(Optional.of(booking));
        when(ratingRepository.existsByBookingId(55L)).thenReturn(true);

        assertThatThrownBy(() -> service.beriRating(1L, 55L, new BuatRatingRequest(5, "Ulang")))
                .isInstanceOf(AturanBisnisException.class);
        verify(ratingRepository, never()).save(any());
    }

    @Test
    void daftarUlasanMentorMengembalikanDaftarAtau404() {
        Siswa siswa = buatSiswa(1L, "Budi");
        Booking booking = bookingSelesaiHadir(siswa);
        Rating rating = new Rating(booking, 4, "Penjelasan jelas");
        ReflectionTestUtils.setField(rating, "id", 88L);

        when(mentorRepository.existsById(10L)).thenReturn(true);
        when(mentorRepository.existsById(99L)).thenReturn(false);
        when(ratingRepository.findDaftarUlasanByMentorId(10L)).thenReturn(List.of(rating));

        List<RatingResponse> daftar = service.daftarUlasanMentor(10L);
        assertThat(daftar).hasSize(1);
        assertThat(daftar.get(0).skor()).isEqualTo(4);
        assertThat(daftar.get(0).siswaNama()).isEqualTo("Budi");

        assertThatThrownBy(() -> service.daftarUlasanMentor(99L))
                .isInstanceOf(TidakDitemukanException.class);
    }
}
