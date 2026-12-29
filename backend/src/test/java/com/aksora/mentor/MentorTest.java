package com.aksora.mentor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aksora.admin.Admin;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mapel.Mapel;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Test domain Mentor (R3, R4, R22) tanpa Spring dan tanpa database. */
class MentorTest {

    private Mentor buatMentorBaru() {
        return new Mentor("Rina Sari", "rina@aksora.id", "hash-rahasia");
    }

    private Admin buatAdmin() {
        return new Admin("Admin", "admin@aksora.id", "hash-admin");
    }

    @Test
    void mentorBaruBelumPunyaTarifBelumTerverifikasiDanProfilBelumLengkap() {
        Mentor mentor = buatMentorBaru();

        assertNull(mentor.getBio());
        assertNull(mentor.getTarifPerJam());
        assertFalse(mentor.isTerverifikasi());
        assertFalse(mentor.isProfilLengkap());
        assertTrue(mentor.getDaftarMapel().isEmpty());
    }

    @Test
    void ubahProfilMenyimpanBioDanTarifPositif() {
        Mentor mentor = buatMentorBaru();

        mentor.ubahProfil("  Guru Matematika berpengalaman.  ", new BigDecimal("85000"));

        assertEquals("Guru Matematika berpengalaman.", mentor.getBio());
        assertEquals(new BigDecimal("85000"), mentor.getTarifPerJam());
    }

    @Test
    void ubahProfilMenolakTarifNullNolAtauNegatif() {
        Mentor mentor = buatMentorBaru();

        AturanBisnisException errNull = assertThrows(AturanBisnisException.class,
                () -> mentor.ubahProfil("Bio", null));
        AturanBisnisException errNol = assertThrows(AturanBisnisException.class,
                () -> mentor.ubahProfil("Bio", BigDecimal.ZERO));
        AturanBisnisException errNegatif = assertThrows(AturanBisnisException.class,
                () -> mentor.ubahProfil("Bio", new BigDecimal("-5000")));

        assertEquals("Tarif harus lebih dari Rp0.", errNull.getMessage());
        assertEquals("Tarif harus lebih dari Rp0.", errNol.getMessage());
        assertEquals("Tarif harus lebih dari Rp0.", errNegatif.getMessage());
    }

    @Test
    void profilLengkapHanyaJikaTarifTerisiDanMinimalSatuMapel() {
        Mentor mentor = buatMentorBaru();
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);

        assertFalse(mentor.isProfilLengkap());

        mentor.ubahProfil("Bio", new BigDecimal("85000"));
        assertFalse(mentor.isProfilLengkap());

        mentor.tambahMapel(matematika);
        assertTrue(mentor.isProfilLengkap());
        assertTrue(mentor.mengajar(matematika));
    }

    @Test
    void tambahMapelMenolakMapelGandaBerdasarkanNamaDanJenjang() {
        Mentor mentor = buatMentorBaru();
        mentor.tambahMapel(new Mapel("Matematika", Jenjang.SMA));

        AturanBisnisException error = assertThrows(AturanBisnisException.class,
                () -> mentor.tambahMapel(new Mapel("  Matematika  ", Jenjang.SMA)));

        assertEquals("Mata pelajaran ini sudah kamu ajarkan.", error.getMessage());
    }

    @Test
    void verifikasiDitolakJikaProfilBelumLengkapAtauPelakuBukanAdmin() {
        Mentor mentor = buatMentorBaru();
        Admin admin = buatAdmin();

        assertThrows(DilarangException.class, () -> mentor.verifikasi(null));

        assertThrows(AturanBisnisException.class, () -> mentor.verifikasi(admin));

        mentor.ubahProfil("Bio", new BigDecimal("85000"));
        assertThrows(AturanBisnisException.class, () -> mentor.verifikasi(admin));

        mentor.tambahMapel(new Mapel("Matematika", Jenjang.SMA));
        mentor.verifikasi(admin);
        assertTrue(mentor.isTerverifikasi());
    }

    @Test
    void cabutVerifikasiTetapBisaMeskiProfilBelumLengkap() {
        Mentor mentor = buatMentorBaru();
        Admin admin = buatAdmin();

        assertThrows(DilarangException.class, () -> mentor.cabutVerifikasi(null));

        mentor.cabutVerifikasi(admin);
        assertFalse(mentor.isTerverifikasi());

        mentor.ubahProfil("Bio", new BigDecimal("85000"));
        mentor.tambahMapel(new Mapel("Matematika", Jenjang.SMA));
        mentor.verifikasi(admin);
        assertTrue(mentor.isTerverifikasi());

        mentor.cabutVerifikasi(admin);
        assertFalse(mentor.isTerverifikasi());
    }

    @Test
    void mentorTerverifikasiTidakBolehMenghapusMapelTerakhirnya() {
        Mentor mentor = buatMentorBaru();
        Admin admin = buatAdmin();
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);
        Mapel fisika = new Mapel("Fisika", Jenjang.SMA);

        mentor.ubahProfil("Bio", new BigDecimal("85000"));
        mentor.tambahMapel(matematika);
        mentor.tambahMapel(fisika);
        mentor.verifikasi(admin);

        mentor.hapusMapel(fisika);
        assertFalse(mentor.mengajar(fisika));
        assertTrue(mentor.mengajar(matematika));

        AturanBisnisException error = assertThrows(AturanBisnisException.class,
                () -> mentor.hapusMapel(matematika));

        assertEquals(
                "Kamu sudah terverifikasi, jadi minimal satu mata pelajaran harus tetap kamu ajarkan.",
                error.getMessage());
    }

    @Test
    void mentorBelumTerverifikasiBolehMenghapusMapelTerakhirnya() {
        Mentor mentor = buatMentorBaru();
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);
        mentor.tambahMapel(matematika);

        mentor.hapusMapel(matematika);

        assertTrue(mentor.getDaftarMapel().isEmpty());
        assertFalse(mentor.mengajar(matematika));
    }

    @Test
    void hapusMapelYangTidakDiajarkanMelemparTidakDitemukan() {
        Mentor mentor = buatMentorBaru();
        Mapel kimia = new Mapel("Kimia", Jenjang.SMA);

        assertThrows(TidakDitemukanException.class, () -> mentor.hapusMapel(kimia));
    }
}
