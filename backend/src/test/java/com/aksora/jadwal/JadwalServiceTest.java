package com.aksora.jadwal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import com.aksora.booking.BookingRepository;
import com.aksora.common.enums.StatusJadwal;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.jadwal.dto.TambahJadwalRequest;
import com.aksora.mentor.Mentor;
import com.aksora.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JadwalServiceTest {

    private final JadwalRepository repository = mock(JadwalRepository.class);
    private final BookingRepository bookings = mock(BookingRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final JadwalService service = new JadwalService(repository, users, bookings);
    private final Jadwal jadwal = mock(Jadwal.class);

    @BeforeEach
    void siapkan() {
        Mentor mentor = mock(Mentor.class);
        when(mentor.getId()).thenReturn(1L);
        when(jadwal.getMentor()).thenReturn(mentor);
        when(jadwal.getStatus()).thenReturn(StatusJadwal.TERSEDIA);
        when(repository.findById(5L)).thenReturn(Optional.of(jadwal));
    }

    @Test
    void jadwalYangPernahDipesanTidakBisaDihapus() {
        when(bookings.existsByJadwalId(5L)).thenReturn(true);
        assertThatThrownBy(() -> service.hapus(1L, 5L)).isInstanceOf(AturanBisnisException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void jadwalMilikMentorLainDitolak() {
        assertThatThrownBy(() -> service.hapus(2L, 5L)).isInstanceOf(DilarangException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void jadwalTanpaBookingBisaDihapus() {
        service.hapus(1L, 5L);
        verify(repository).delete(jadwal);
    }

    @Test
    void tambahMenyimpanSlotDariMentor() {
        Mentor mentor = mock(Mentor.class);
        LocalDate tanggal = LocalDate.of(2099, 1, 10);
        LocalTime mulai = LocalTime.of(14, 0);
        LocalTime selesai = LocalTime.of(15, 0);
        Jadwal baru = new Jadwal(mentor, tanggal, mulai, selesai);
        when(users.findById(1L)).thenReturn(Optional.of(mentor));
        when(mentor.tambahJadwal(tanggal, mulai, selesai)).thenReturn(baru);
        when(repository.save(baru)).thenReturn(baru);

        service.tambah(1L, new TambahJadwalRequest(tanggal, mulai, selesai));

        verify(repository).save(baru);
    }

    @Test
    void mentorTidakAdaTidakDitemukan() {
        when(users.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.tersedia(9L)).isInstanceOf(TidakDitemukanException.class);
    }

    @Test
    void jadwalTersediaMenolakMentorBelumTerverifikasiAtauNonaktif() {
        Mentor mentor = mock(Mentor.class);
        when(mentor.isTerverifikasi()).thenReturn(false);
        when(mentor.isAktif()).thenReturn(true);
        when(users.findById(8L)).thenReturn(Optional.of(mentor));

        assertThatThrownBy(() -> service.tersedia(8L)).isInstanceOf(TidakDitemukanException.class);
    }
}
