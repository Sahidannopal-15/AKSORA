
package com.aksora.kelas;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import com.aksora.user.User;
import com.aksora.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KelasServiceTest {

    private final KelasRepository kelasRepository = mock(KelasRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final KelasService service = new KelasService(kelasRepository, userRepository);

    private Mentor mentor;
    private Kelas kelas;

    @BeforeEach
    void siapkan() {
        mentor = new Mentor("Budi", "budi@contoh.com", "hash");
        ReflectionTestUtils.setField(mentor, "id", 1L);

        kelas = new Kelas("Matematika A", Jenjang.SMA, mentor);
        ReflectionTestUtils.setField(kelas, "id", 10L);

        when(kelasRepository.findById(10L)).thenReturn(Optional.of(kelas));
    }

    @Test
    void mentorDapatMembuatKelas() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mentor));
        when(kelasRepository.save(any(Kelas.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var hasil = service.buat(
                1L,
                new com.aksora.kelas.dto.KelasDto.Buat("Fisika A", Jenjang.SMA)
        );

        assertEquals("Fisika A", hasil.nama());
        verify(kelasRepository).save(any(Kelas.class));
    }

    @Test
    void penggunaBukanMentorDitolakSaatMembuatKelas() {
        User siswa = new Siswa(
                "Ani", "ani@contoh.com", "hash", Jenjang.SMA, "SMA 1"
        );

        when(userRepository.findById(2L)).thenReturn(Optional.of(siswa));

        assertThrows(
                DilarangException.class,
                () -> service.buat(
                        2L,
                        new com.aksora.kelas.dto.KelasDto.Buat("Fisika A", Jenjang.SMA)
                )
        );
    }

    @Test
    void mentorPemilikDapatMenambahSiswaLewatEmail() {
        Siswa ani = new Siswa(
                "Ani", "ani@contoh.com", "hash", Jenjang.SMA, "SMA 1"
        );

        when(userRepository.findByEmail("ani@contoh.com"))
                .thenReturn(Optional.of(ani));

        service.tambahSiswa(1L, 10L, " Ani@Contoh.com ");

        assertEquals(1, kelas.getDaftarSiswa().size());
    }

    @Test
    void mentorLainDitolak() {
        assertThrows(
                DilarangException.class,
                () -> service.tambahSiswa(2L, 10L, "ani@contoh.com")
        );

        assertThrows(
                DilarangException.class,
                () -> service.keluarkanSiswa(2L, 10L, 5L)
        );
    }

    @Test
    void emailTidakDikenalDitolak() {
        when(userRepository.findByEmail("x@contoh.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                TidakDitemukanException.class,
                () -> service.tambahSiswa(1L, 10L, "x@contoh.com")
        );
    }

    @Test
    void siswaNonaktifTidakBisaDitambahkanKeKelas() {
        Siswa ani = new Siswa("Ani", "ani@contoh.com", "hash", Jenjang.SMA, "SMA 1");
        ani.ubahStatusAktif(mock(com.aksora.admin.Admin.class), false);
        when(userRepository.findByEmail("ani@contoh.com")).thenReturn(Optional.of(ani));

        assertThrows(
                com.aksora.common.exception.AturanBisnisException.class,
                () -> service.tambahSiswa(1L, 10L, "ani@contoh.com")
        );
    }

    @Test
    void mentorDapatMengeluarkanSiswa() {
        Siswa ani = new Siswa(
                "Ani", "ani@contoh.com", "hash", Jenjang.SMA, "SMA 1"
        );
        ReflectionTestUtils.setField(ani, "id", 5L);

        kelas.tambahSiswa(ani);

        service.keluarkanSiswa(1L, 10L, 5L);

        assertTrue(kelas.getDaftarSiswa().isEmpty());
    }

    @Test
    void siswaTidakTerdaftarTidakDapatDikeluarkan() {
        assertThrows(
                TidakDitemukanException.class,
                () -> service.keluarkanSiswa(1L, 10L, 5L)
        );
    }

    @Test
    void kelasYangTidakDitemukanDitolak() {
        when(kelasRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                TidakDitemukanException.class,
                () -> service.tambahSiswa(1L, 99L, "ani@contoh.com")
        );
    }

    @Test
    void daftarKelasMentorDiambilDariRepository() {
        when(kelasRepository.findByMentorIdOrderByNamaAsc(1L))
                .thenReturn(List.of(kelas));

        var hasil = service.kelasMentor(1L);

        assertEquals(1, hasil.size());
        verify(kelasRepository).findByMentorIdOrderByNamaAsc(1L);
    }

    @Test
    void daftarKelasSiswaDiambilDariRepository() {
        Siswa ani = new Siswa(
                "Ani", "ani@contoh.com", "hash", Jenjang.SMA, "SMA 1"
        );

        kelas.tambahSiswa(ani);

        when(kelasRepository.findByDaftarSiswaIdOrderByNamaAsc(5L))
                .thenReturn(List.of(kelas));

        var hasil = service.kelasSiswa(5L);

        assertEquals(1, hasil.size());
        verify(kelasRepository).findByDaftarSiswaIdOrderByNamaAsc(5L);
    }
}
