package com.aksora.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.Role;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Test domain murni class Admin (F9, R22). */
class AdminTest {

    @Test
    void roleDanMenuDashboardSesuaiKontrak() {
        Admin admin = new Admin("Admin", "admin@contoh.id", "hash");

        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.getMenuDashboard())
                .containsExactly("VERIFIKASI_MENTOR", "PENGGUNA", "MAPEL", "LAPORAN");
    }

    @Test
    void verifikasiMentorBerhasilSaatProfilLengkapDanDitolakSaatBelumLengkap() {
        Admin admin = new Admin("Admin", "admin@contoh.id", "hash");
        Mentor belumLengkap = new Mentor("Rina", "rina@contoh.id", "hash");

        assertThatThrownBy(() -> admin.verifikasiMentor(belumLengkap))
                .isInstanceOf(AturanBisnisException.class);
        assertThat(belumLengkap.isTerverifikasi()).isFalse();

        belumLengkap.ubahProfil("Guru Matematika", new BigDecimal("85000"));
        belumLengkap.tambahMapel(new Mapel("Matematika", Jenjang.SMA));

        admin.verifikasiMentor(belumLengkap);
        assertThat(belumLengkap.isTerverifikasi()).isTrue();

        admin.cabutVerifikasi(belumLengkap);
        assertThat(belumLengkap.isTerverifikasi()).isFalse();
    }

    @Test
    void ubahStatusUserMengubahStatusPenggunaLainTetapiMenolakMenonaktifkanDiriSendiri() {
        Admin admin = new Admin("Admin", "admin@contoh.id", "hash");
        ReflectionTestUtils.setField(admin, "id", 1L);
        Siswa siswa = new Siswa("Budi", "budi@contoh.id", "hash", Jenjang.SMA, "SMA 1");
        ReflectionTestUtils.setField(siswa, "id", 2L);

        admin.ubahStatusUser(siswa, false);
        assertThat(siswa.isAktif()).isFalse();

        admin.ubahStatusUser(siswa, true);
        assertThat(siswa.isAktif()).isTrue();

        assertThatThrownBy(() -> admin.ubahStatusUser(admin, false))
                .isInstanceOf(AturanBisnisException.class)
                .hasMessageContaining("sendiri");
        assertThat(admin.isAktif()).isTrue();
    }
}
