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
        assertThrows(AturanBisnisException.class, () -> kelas.tambahSiswa(siswa(Jenjang.SMP)));
    }

    @Test
    void menolakSiswaGanda() {
        Kelas kelas = new Kelas("Matematika A", Jenjang.UMUM, mentor);
        Siswa ani = siswa(Jenjang.SD);
        kelas.tambahSiswa(ani);
        assertThrows(AturanBisnisException.class, () -> kelas.tambahSiswa(ani));
    }
}