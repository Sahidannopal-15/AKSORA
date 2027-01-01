package com.aksora.user;

import static org.junit.jupiter.api.Assertions.*;

import com.aksora.admin.Admin;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.AturanBisnisException;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class UserTest {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private Siswa siswa() {
        return new Siswa("Ani", " Ani@Contoh.id ", encoder.encode("rahasia123"), Jenjang.SMA, null);
    }

    @Test
    void emailDinormalisasiDanPasswordDicocokkan() {
        Siswa s = siswa();
        assertEquals("ani@contoh.id", s.getEmail());
        assertTrue(s.cocokPassword("rahasia123", encoder));
        assertFalse(s.cocokPassword("salah", encoder));
    }

    @Test
    void ubahPasswordMenolakPasswordLamaSalah() {
        Siswa s = siswa();
        assertThrows(AturanBisnisException.class,
                () -> s.ubahPassword("salah", "barubaru123", encoder));
    }

    @Test
    void ubahPasswordMenolakPasswordBaruKurangDariDelapanKarakter() {
        Siswa s = siswa();
        assertThrows(AturanBisnisException.class,
                () -> s.ubahPassword("rahasia123", "pendek", encoder));
        assertThrows(AturanBisnisException.class,
                () -> s.ubahPassword("rahasia123", null, encoder));
    }

    @Test
    void adminTidakBisaMenonaktifkanDiriSendiri() {
        Admin admin = new Admin("Admin", "admin@contoh.id", "hash");
        assertThrows(AturanBisnisException.class, () -> admin.ubahStatusAktif(admin, false));
    }
}
