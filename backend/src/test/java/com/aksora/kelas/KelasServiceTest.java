package com.aksora.kelas;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import com.aksora.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KelasServiceTest {

    private final KelasRepository kelasRepository = mock(KelasRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final KelasService service = new KelasService(kelasRepository, userRepository);

    private Kelas kelas;

    @BeforeEach
    void siapkan() {
        Mentor mentor = new Mentor("Budi", "budi@contoh.com", "hash");
        ReflectionTestUtils.setField(mentor, "id", 1L);
        kelas = new Kelas("Matematika A", Jenjang.SMA, mentor);
        when(kelasRepository.findById(10L)).thenReturn(Optional.of(kelas));
    }

    @Test
    void pemilikMenambahSiswaLewatEmail() {
        Siswa ani = new Siswa("Ani", "ani@contoh.com", "hash", Jenjang.SMA, "SMA 1");
        when(userRepository.findByEmail("ani@contoh.com")).thenReturn(Optional.of(ani));

        service.tambahSiswa(1L, 10L, " Ani@Contoh.com ");

        assertEquals(1, kelas.getDaftarSiswa().size());
    }

    @Test
    void mentorLainDitolak() {
        assertThrows(DilarangException.class,
                () -> service.tambahSiswa(2L, 10L, "ani@contoh.com"));
        assertThrows(DilarangException.class, () -> service.keluarkanSiswa(2L, 10L, 5L));
    }

    @Test
    void emailTidakDikenalDitolak() {
        when(userRepository.findByEmail("x@contoh.com")).thenReturn(Optional.empty());

        assertThrows(TidakDitemukanException.class,
                () -> service.tambahSiswa(1L, 10L, "x@contoh.com"));
    }
}