package com.aksora.jadwal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.aksora.booking.BookingRepository;
import com.aksora.common.enums.StatusJadwal;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.mentor.Mentor;
import com.aksora.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

class JadwalServiceTest {

    private final JadwalRepository repository = mock(JadwalRepository.class);
    private final BookingRepository bookings = mock(BookingRepository.class);
    @SuppressWarnings("unchecked")
    private final ObjectProvider<BookingRepository> provider = mock(ObjectProvider.class);
    private final JadwalService service =
            new JadwalService(repository, mock(UserRepository.class), provider);
    private final Jadwal jadwal = mock(Jadwal.class);

    @BeforeEach
    void siapkan() {
        Mentor mentor = mock(Mentor.class);
        when(mentor.getId()).thenReturn(1L);
        when(jadwal.getMentor()).thenReturn(mentor);
        when(jadwal.getStatus()).thenReturn(StatusJadwal.TERSEDIA);
        when(repository.findById(5L)).thenReturn(Optional.of(jadwal));
        when(provider.getIfAvailable()).thenReturn(bookings);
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
}
