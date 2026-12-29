package com.aksora.mentor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mapel.Mapel;
import com.aksora.mapel.MapelRepository;
import com.aksora.mentor.dto.MentorProfilResponse;
import com.aksora.mentor.dto.UbahProfilMentorRequest;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Test orkestrasi MentorProfilService dengan repository di-mock. */
class MentorProfilServiceTest {

    private MentorRepository mentorRepository;
    private MapelRepository mapelRepository;
    private MentorProfilService service;

    @BeforeEach
    void setUp() {
        mentorRepository = mock(MentorRepository.class);
        mapelRepository = mock(MapelRepository.class);
        service = new MentorProfilService(mentorRepository, mapelRepository);
    }

    @Test
    void ambilProfilMengembalikanDataMentorDanDaftarMapelTerurut() {
        Mentor mentor = new Mentor("Rina Sari", "rina@aksora.id", "hash");
        mentor.ubahProfil("Guru Fisika", new BigDecimal("85000"));
        mentor.tambahMapel(new Mapel("Matematika", Jenjang.SMA));
        mentor.tambahMapel(new Mapel("Fisika", Jenjang.SMP));

        when(mentorRepository.findWithDaftarMapelById(1L)).thenReturn(Optional.of(mentor));

        MentorProfilResponse hasil = service.ambilProfil(1L);

        assertEquals("Rina Sari", hasil.nama());
        assertEquals("rina@aksora.id", hasil.email());
        assertEquals("Guru Fisika", hasil.bio());
        assertEquals(new BigDecimal("85000"), hasil.tarifPerJam());
        assertFalse(hasil.terverifikasi());
        assertEquals(2, hasil.daftarMapel().size());
        assertEquals("Fisika", hasil.daftarMapel().get(0).nama());
        assertEquals("Matematika", hasil.daftarMapel().get(1).nama());
    }

    @Test
    void ubahProfilMenyimpanPerubahanDanMengembalikanResponsTerbaru() {
        Mentor mentor = new Mentor("Rina Sari", "rina@aksora.id", "hash");
        when(mentorRepository.findWithDaftarMapelById(1L)).thenReturn(Optional.of(mentor));
        when(mentorRepository.save(any(Mentor.class))).thenAnswer(inv -> inv.getArgument(0));

        MentorProfilResponse hasil = service.ubahProfil(
                1L, new UbahProfilMentorRequest("Bio baru", new BigDecimal("90000")));

        assertEquals("Bio baru", hasil.bio());
        assertEquals(new BigDecimal("90000"), hasil.tarifPerJam());
        verify(mentorRepository).save(mentor);
    }

    @Test
    void tambahMapelMenambahkanMapelKeProfilMentor() {
        Mentor mentor = new Mentor("Rina Sari", "rina@aksora.id", "hash");
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);

        when(mentorRepository.findWithDaftarMapelById(1L)).thenReturn(Optional.of(mentor));
        when(mapelRepository.findById(3L)).thenReturn(Optional.of(matematika));
        when(mentorRepository.save(any(Mentor.class))).thenAnswer(inv -> inv.getArgument(0));

        MentorProfilResponse hasil = service.tambahMapel(1L, 3L);

        assertEquals(1, hasil.daftarMapel().size());
        assertEquals("Matematika", hasil.daftarMapel().get(0).nama());
        verify(mentorRepository).save(mentor);
    }

    @Test
    void tambahMapelDuplikatDitolakAturanBisnis() {
        Mentor mentor = new Mentor("Rina Sari", "rina@aksora.id", "hash");
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);
        mentor.tambahMapel(matematika);

        when(mentorRepository.findWithDaftarMapelById(1L)).thenReturn(Optional.of(mentor));
        when(mapelRepository.findById(3L)).thenReturn(Optional.of(new Mapel("Matematika", Jenjang.SMA)));

        assertThrows(AturanBisnisException.class, () -> service.tambahMapel(1L, 3L));
    }

    @Test
    void hapusMapelMenghapusMapelDariProfilMentor() {
        Mentor mentor = new Mentor("Rina Sari", "rina@aksora.id", "hash");
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);
        mentor.tambahMapel(matematika);

        when(mentorRepository.findWithDaftarMapelById(1L)).thenReturn(Optional.of(mentor));
        when(mapelRepository.findById(3L)).thenReturn(Optional.of(matematika));
        when(mentorRepository.save(any(Mentor.class))).thenAnswer(inv -> inv.getArgument(0));

        MentorProfilResponse hasil = service.hapusMapel(1L, 3L);

        assertTrue(hasil.daftarMapel().isEmpty());
        verify(mentorRepository).save(mentor);
    }

    @Test
    void mentorAtauMapelTidakDitemukanMelempar404() {
        when(mentorRepository.findWithDaftarMapelById(99L)).thenReturn(Optional.empty());
        assertThrows(TidakDitemukanException.class, () -> service.ambilProfil(99L));

        Mentor mentor = new Mentor("Rina Sari", "rina@aksora.id", "hash");
        when(mentorRepository.findWithDaftarMapelById(1L)).thenReturn(Optional.of(mentor));
        when(mapelRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(TidakDitemukanException.class, () -> service.tambahMapel(1L, 99L));
        assertThrows(TidakDitemukanException.class, () -> service.hapusMapel(1L, 99L));
    }
}
