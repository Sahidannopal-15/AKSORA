package com.aksora.jadwal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;

import com.aksora.common.exception.AturanBisnisException;
import com.aksora.mentor.Mentor;
import org.junit.jupiter.api.Test;

class JadwalTest {

    private static final LocalDate BESOK = LocalDate.of(2099, 1, 10);

    private final Mentor mentor = new Mentor("Rina", "rina@contoh.id", "hash");

    private Jadwal slot(Mentor pemilik, LocalDate tanggal, String mulai, String selesai) {
        return new Jadwal(pemilik, tanggal, LocalTime.parse(mulai), LocalTime.parse(selesai));
    }

    private Jadwal slot(String mulai, String selesai) {
        return slot(mentor, BESOK, mulai, selesai);
    }

    @Test
    void konstruktorMenolakJamTerbalikTerlaluPendekDanSudahLewat() {
        assertThatThrownBy(() -> slot("15:00", "14:00")).isInstanceOf(AturanBisnisException.class);
        assertThatThrownBy(() -> slot("14:00", "14:29")).isInstanceOf(AturanBisnisException.class);
        assertThatThrownBy(() -> slot(mentor, LocalDate.of(2000, 1, 1), "14:00", "15:00"))
                .isInstanceOf(AturanBisnisException.class);
        assertThat(slot("14:00", "14:30").hitungDurasiMenit()).isEqualTo(30);
    }

    @Test
    void waktuDibacaSebagaiZonaJakarta() {
        // 07.00 UTC = 14.00 WIB
        Clock jam = Clock.fixed(Instant.parse("2099-01-10T07:00:00Z"), ZoneOffset.UTC);
        assertThatThrownBy(() -> new Jadwal(mentor, BESOK, LocalTime.of(14, 0), LocalTime.of(15, 0), jam))
                .isInstanceOf(AturanBisnisException.class);
        assertThat(new Jadwal(mentor, BESOK, LocalTime.of(14, 1), LocalTime.of(15, 0), jam).isTersedia())
                .isTrue();
    }

    @Test
    void bentrokBilaBeririsan() {
        assertThat(slot("14:00", "15:00").isBentrok(slot("14:00", "15:00"))).isTrue();
        assertThat(slot("14:00", "15:00").isBentrok(slot("14:30", "15:30"))).isTrue();
        assertThat(slot("14:00", "16:00").isBentrok(slot("14:30", "15:00"))).isTrue();
    }

    @Test
    void tidakBentrokBilaBersentuhanUjungAtauBedaTanggal() {
        assertThat(slot("14:00", "15:00").isBentrok(slot("15:00", "16:00"))).isFalse();
        assertThat(slot("15:00", "16:00").isBentrok(slot("14:00", "15:00"))).isFalse();
        assertThat(slot("14:00", "15:00").isBentrok(slot(mentor, BESOK.plusDays(1), "14:00", "15:00")))
                .isFalse();
    }

    @Test
    void mentorBerbedaPadaJamSamaTetapBentrok() {
        Mentor lain = new Mentor("Dimas", "dimas@contoh.id", "hash");
        assertThat(slot("14:00", "15:00").isBentrok(slot(lain, BESOK, "14:00", "15:00"))).isTrue();
    }

    @Test
    void tandaiDipesanDuaKaliDitolakLaluBisaDibebaskan() {
        Jadwal jadwal = slot("14:00", "15:00");
        jadwal.tandaiDipesan();
        assertThat(jadwal.isTersedia()).isFalse();
        assertThatThrownBy(jadwal::tandaiDipesan).isInstanceOf(AturanBisnisException.class);
        jadwal.bebaskan();
        assertThat(jadwal.isTersedia()).isTrue();
    }
}
