package com.aksora.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aksora.admin.dto.AdminMentorResponse;
import com.aksora.admin.dto.AdminUserResponse;
import com.aksora.admin.dto.SimpanMapelRequest;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.mapel.Mapel;
import com.aksora.mapel.MapelRepository;
import com.aksora.mapel.dto.MapelResponse;
import com.aksora.mentor.Mentor;
import com.aksora.mentor.MentorRepository;
import com.aksora.pembayaran.PembayaranRepository;
import com.aksora.user.Siswa;
import com.aksora.user.UserRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Test layanan AdminService untuk seluruh aturan R22 dan laporan T6.4. */
class AdminServiceTest {

    private final AdminQueryRepository adminQueryRepository = mock(AdminQueryRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final MentorRepository mentorRepository = mock(MentorRepository.class);
    private final MapelRepository mapelRepository = mock(MapelRepository.class);
    private final PembayaranRepository pembayaranRepository = mock(PembayaranRepository.class);

    private final AdminService service = new AdminService(
            adminQueryRepository,
            userRepository,
            mentorRepository,
            mapelRepository,
            pembayaranRepository);

    private Admin admin;

    @BeforeEach
    void siapkanAdmin() {
        admin = new Admin("Admin", "admin@contoh.id", "hash");
        ReflectionTestUtils.setField(admin, "id", 1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
    }

    @Test
    void nonAdminDitolakMengaksesLayananAdmin() {
        Siswa siswa = new Siswa("Budi", "budi@contoh.id", "hash", Jenjang.SMA, "SMA 1");
        ReflectionTestUtils.setField(siswa, "id", 2L);
        when(userRepository.findById(2L)).thenReturn(Optional.of(siswa));

        assertThatThrownBy(() -> service.daftarUser(2L))
                .isInstanceOf(DilarangException.class);
        assertThatThrownBy(() -> service.lihatLaporan(2L))
                .isInstanceOf(DilarangException.class);
        assertThatThrownBy(() -> service.hapusMapel(2L, 10L))
                .isInstanceOf(DilarangException.class);
    }

    @Test
    void verifikasiDanCabutVerifikasiMentorMengubahStatusMentor() {
        Mapel mapel = new Mapel("Matematika", Jenjang.SMA);
        ReflectionTestUtils.setField(mapel, "id", 3L);
        Mentor mentor = new Mentor("Rina", "rina@contoh.id", "hash");
        ReflectionTestUtils.setField(mentor, "id", 10L);
        mentor.ubahProfil("Guru SMA", new BigDecimal("90000"));
        mentor.tambahMapel(mapel);

        when(mentorRepository.findWithDaftarMapelById(10L)).thenReturn(Optional.of(mentor));

        AdminMentorResponse terverifikasi = service.verifikasiMentor(1L, 10L);
        assertThat(terverifikasi.terverifikasi()).isTrue();
        assertThat(terverifikasi.profilLengkap()).isTrue();

        AdminMentorResponse dicabut = service.cabutVerifikasiMentor(1L, 10L);
        assertThat(dicabut.terverifikasi()).isFalse();
    }

    @Test
    void ubahStatusUserMenolakAdminMenonaktifkanDiriSendiriTetapiBolehUntukPenggunaLain() {
        Siswa siswa = new Siswa("Budi", "budi@contoh.id", "hash", Jenjang.SMA, "SMA 1");
        ReflectionTestUtils.setField(siswa, "id", 2L);
        when(userRepository.findById(2L)).thenReturn(Optional.of(siswa));

        AdminUserResponse hasil = service.ubahStatusUser(1L, 2L, false);
        assertThat(hasil.aktif()).isFalse();

        assertThatThrownBy(() -> service.ubahStatusUser(1L, 1L, false))
                .isInstanceOf(AturanBisnisException.class);
    }

    @Test
    void tambahMapelMenolakDuplikatNamaDanJenjang() {
        when(mapelRepository.existsByNamaAndJenjang("Matematika", Jenjang.SMA)).thenReturn(true);

        assertThatThrownBy(() -> service.tambahMapel(1L, new SimpanMapelRequest("Matematika", Jenjang.SMA)))
                .isInstanceOf(AturanBisnisException.class);
        verify(mapelRepository, never()).save(any());
    }

    @Test
    void mapelYangDiajarkanMentorAtauDipakaiBookingTidakBisaDihapus() {
        Mapel mapelMentor = new Mapel("Matematika", Jenjang.SMA);
        ReflectionTestUtils.setField(mapelMentor, "id", 10L);
        Mapel mapelBooking = new Mapel("Fisika", Jenjang.SMA);
        ReflectionTestUtils.setField(mapelBooking, "id", 11L);
        Mapel mapelBebas = new Mapel("Geografi", Jenjang.SMA);
        ReflectionTestUtils.setField(mapelBebas, "id", 12L);

        when(mapelRepository.findById(10L)).thenReturn(Optional.of(mapelMentor));
        when(mapelRepository.findById(11L)).thenReturn(Optional.of(mapelBooking));
        when(mapelRepository.findById(12L)).thenReturn(Optional.of(mapelBebas));

        when(adminQueryRepository.existsMentorMengajarMapel(10L)).thenReturn(true);
        when(adminQueryRepository.existsBookingMemakaiMapel(11L)).thenReturn(true);

        assertThatThrownBy(() -> service.hapusMapel(1L, 10L))
                .isInstanceOf(AturanBisnisException.class)
                .hasMessageContaining("masih dipakai");
        assertThatThrownBy(() -> service.hapusMapel(1L, 11L))
                .isInstanceOf(AturanBisnisException.class)
                .hasMessageContaining("masih dipakai");

        service.hapusMapel(1L, 12L);
        verify(mapelRepository).delete(mapelBebas);
    }

    @Test
    void mapelYangSudahDipakaiMenolakUbahJenjangTetapiMengizinkanPerbaikanNama() {
        Mapel mapel = new Mapel("Matmatika", Jenjang.SMA);
        ReflectionTestUtils.setField(mapel, "id", 10L);

        when(mapelRepository.findById(10L)).thenReturn(Optional.of(mapel));
        when(adminQueryRepository.existsMentorMengajarMapel(10L)).thenReturn(true);
        when(mapelRepository.findByNamaAndJenjang("Matematika", Jenjang.SMA)).thenReturn(Optional.empty());
        when(mapelRepository.save(any(Mapel.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> service.ubahMapel(1L, 10L, new SimpanMapelRequest("Matematika", Jenjang.SMP)))
                .isInstanceOf(AturanBisnisException.class)
                .hasMessageContaining("jenjangnya tidak bisa diubah");

        MapelResponse diperbaiki = service.ubahMapel(1L, 10L, new SimpanMapelRequest("Matematika", Jenjang.SMA));
        assertThat(diperbaiki.nama()).isEqualTo("Matematika");
        assertThat(diperbaiki.jenjang()).isEqualTo(Jenjang.SMA);
    }

    @Test
    void lihatLaporanMengembalikanAngkaSesuaiDataUji() {
        when(adminQueryRepository.hitungTotalSiswa()).thenReturn(24L);
        when(adminQueryRepository.hitungTotalMentor()).thenReturn(8L);
        when(adminQueryRepository.hitungMentorMenungguVerifikasi()).thenReturn(3L);
        when(adminQueryRepository.hitungTotalBooking()).thenReturn(40L);
        when(adminQueryRepository.hitungBookingSelesai()).thenReturn(19L);
        when(pembayaranRepository.jumlahPendapatan()).thenReturn(new BigDecimal("2450000"));

        LaporanPlatform laporan = service.lihatLaporan(1L);

        assertThat(laporan.totalSiswa()).isEqualTo(24L);
        assertThat(laporan.totalMentor()).isEqualTo(8L);
        assertThat(laporan.mentorMenungguVerifikasi()).isEqualTo(3L);
        assertThat(laporan.totalBooking()).isEqualTo(40L);
        assertThat(laporan.bookingSelesai()).isEqualTo(19L);
        assertThat(laporan.totalPendapatan()).isEqualByComparingTo(new BigDecimal("2450000"));
    }
}
