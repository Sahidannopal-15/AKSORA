package com.aksora.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.Role;
import com.aksora.user.Siswa;
import com.aksora.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Test unit JwtService tanpa Spring dan tanpa database. */
class JwtServiceTest {

    /** Secret khusus test; bukan rahasia produksi dan bukan JWT_SECRET aplikasi. */
    private static final String SECRET = "test-secret-hanya-untuk-unit-test-bukan-rahasia";
    private static final String SUBJEK = "42";

    private final Clock jam = Clock.fixed(Instant.parse("2026-12-21T00:00:00Z"), ZoneOffset.UTC);

    @Test
    void tokenValidMembacaSubjekDanRole() {
        JwtService service = new JwtService(SECRET, 60, jam);

        String token = service.buatToken(SUBJEK, Role.SISWA);

        TokenKlaim klaim = service.bacaKlaim(token);
        assertEquals(SUBJEK, klaim.subject());
        assertEquals(Role.SISWA, klaim.role());
    }

    @Test
    void tokenKedaluwarsaDitolak() {
        JwtService penerbit = new JwtService(SECRET, 60, jam);
        String token = penerbit.buatToken(SUBJEK, Role.MENTOR);

        JwtService validator = new JwtService(SECRET, 60,
                Clock.fixed(jam.instant().plus(Duration.ofMinutes(90)), jam.getZone()));

        assertThrows(JwtTokenInvalidException.class, () -> validator.validasi(token));
    }

    @Test
    void tandaSalahDitolak() {
        JwtService penerbit = new JwtService(SECRET, 60, jam);
        String token = penerbit.buatToken(SUBJEK, Role.SISWA);

        JwtService kunciLain = new JwtService(SECRET + "-kunci-lain", 60, jam);

        assertThrows(JwtTokenInvalidException.class, () -> kunciLain.validasi(token));
    }

    @Test
    void tokenRusakDitolak() {
        JwtService service = new JwtService(SECRET, 60, jam);
        String token = service.buatToken(SUBJEK, Role.SISWA);
        String rusak = token.substring(0, token.length() - 4) + "AAAA";

        assertThrows(JwtTokenInvalidException.class, () -> service.validasi(rusak));
    }

    @Test
    void secretKosongDitolak() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> new JwtService("", 60, jam));

        assertTrue(error.getMessage().contains("JWT_SECRET"));
    }

    @Test
    void secretTerlaluPendekDitolak() {
        String pendek = "a".repeat(31); // 31 byte, kurang dari 32 byte minimum

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> new JwtService(pendek, 60, jam));

        assertTrue(error.getMessage().contains("32"));
        assertTrue(error.getMessage().contains("JWT_SECRET"));
    }

    @Test
    void buatTokenDariUserMembacaIdDanRole() {
        JwtService service = new JwtService(SECRET, 60, jam);
        User siswa = new Siswa("Budi", "budi@aksora.test", "hash", Jenjang.SMA, "SMA 1");
        ReflectionTestUtils.setField(siswa, "id", 42L);

        String token = service.buatToken(siswa);

        TokenKlaim klaim = service.bacaKlaim(token);
        assertEquals("42", klaim.subject());
        assertEquals(Role.SISWA, klaim.role());
    }

    @Test
    void buatTokenDariUserTanpaIdDitolak() {
        JwtService service = new JwtService(SECRET, 60, jam);
        User siswa = new Siswa("Budi", "budi@aksora.test", "hash", Jenjang.SMA, "SMA 1");

        assertThrows(IllegalArgumentException.class, () -> service.buatToken(siswa));
    }

    @Test
    void buatTokenDariUserNullDitolak() {
        JwtService service = new JwtService(SECRET, 60, jam);

        assertThrows(IllegalArgumentException.class, () -> service.buatToken(null));
    }
}