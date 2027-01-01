
package com.aksora.kelas;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KelasTest {

    private final Mentor mentor = new Mentor("Budi", "budi@contoh.com", "hash");

    private Siswa siswa(Jenjang jenjang) {
        return new Siswa("Ani", "ani@contoh.com", "hash", jenjang, "SMA 1");
    }

    @Test
    void menambahDanMengeluarkanSiswa() {
        Kelas kelas = new Kelas("Matematika A", Jenjang.SMA, mentor);
        Siswa ani = siswa(Jenjang.SMA);

        kelas.tambahSiswa(ani);

        assertEquals(1, kelas.getDaftarSiswa().size());

        kelas.keluarkanSiswa(ani);

        assertTrue(kelas.getDaftarSiswa().isEmpty());
    }

    @Test
    void menolakJenjangBerbeda() {
        Kelas kelas = new Kelas("Matematika A", Jenjang.SMA, mentor);

        assertThrows(
                AturanBisnisException.class,
                () -> kelas.tambahSiswa(siswa(Jenjang.SMP))
        );
    }

    @Test
    void menolakSiswaGanda() {
        Kelas kelas = new Kelas("Matematika A", Jenjang.UMUM, mentor);
        Siswa ani = siswa(Jenjang.SD);

        kelas.tambahSiswa(ani);

        assertThrows(
                AturanBisnisException.class,
                () -> kelas.tambahSiswa(ani)
        );
    }

    @Test
    void menolakSiswaGandaDenganIdSamaWalauObjekBerbeda() {
        Kelas kelas = new Kelas("Matematika A", Jenjang.UMUM, mentor);
        Siswa ani1 = siswa(Jenjang.SD);
        Siswa ani2 = siswa(Jenjang.SD);
        org.springframework.test.util.ReflectionTestUtils.setField(ani1, "id", 7L);
        org.springframework.test.util.ReflectionTestUtils.setField(ani2, "id", 7L);

        kelas.tambahSiswa(ani1);

        assertThrows(
                AturanBisnisException.class,
                () -> kelas.tambahSiswa(ani2)
        );
    }

    @Test
    void menolakNamaKelasKosong() {
        assertThrows(
                AturanBisnisException.class,
                () -> new Kelas(" ", Jenjang.SMA, mentor)
        );
    }

    @Test
    void menolakNamaKelasLebihDari120Karakter() {
        String nama = "A".repeat(121);

        assertThrows(
                AturanBisnisException.class,
                () -> new Kelas(nama, Jenjang.SMA, mentor)
        );
    }

    @Test
    void menolakJenjangKosong() {
        assertThrows(
                AturanBisnisException.class,
                () -> new Kelas("Matematika", null, mentor)
        );
    }

    @Test
    void menolakMentorKosong() {
        assertThrows(
                AturanBisnisException.class,
                () -> new Kelas("Matematika", Jenjang.SMA, null)
        );
    }

    @Test
    void menolakMengeluarkanSiswaYangTidakTerdaftar() {
        Kelas kelas = new Kelas("Matematika", Jenjang.SMA, mentor);

        assertThrows(
                AturanBisnisException.class,
                () -> kelas.keluarkanSiswa(siswa(Jenjang.SMA))
        );
    }
}
