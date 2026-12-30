package com.aksora.security;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.aksora.common.enums.Role;
import com.aksora.user.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

/**
 * Membuat dan memvalidasi token akses JWT HS256.
 *
 * <p>Klaim {@code sub} berisi id user (String) dan klaim {@code role} berisi
 * {@link Role}. Token berlaku {@code JWT_EXPIRES_MINUTES} menit (bawaan 60);
 * tidak ada refresh token. Secret wajib minimal 32 byte (256 bit); bila kosong
 * atau terlalu pendek, konstruktor melempar {@link IllegalStateException}
 * sehingga aplikasi gagal start dengan pesan jelas.</p>
 */
@Component
public class JwtService {

    /** Panjang kunci HS256 minimum dalam byte: 256 bit. */
    public static final int KUNCI_MINIMAL_BYTE = 32;

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final long expirationMinutes;
    private final Clock clock;

    /**
     * @param secret             secret HS256 dari {@code JWT_SECRET}; minimal 32 byte
     * @param expirationMinutes  umur token dalam menit dari {@code JWT_EXPIRES_MINUTES}
     * @param clock              jam untuk kode dan validasi masa berlaku
     * @throws IllegalStateException bila secret kosong atau lebih pendek dari 32 byte
     */
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-minutes:60}") long expirationMinutes,
                      Clock clock) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < KUNCI_MINIMAL_BYTE) {
            throw new IllegalStateException(
                    "JWT_SECRET kosong atau terlalu pendek. HS256 menuntut kunci minimal "
                            + KUNCI_MINIMAL_BYTE + " byte (256 bit). Isi JWT_SECRET di .env "
                            + "dengan nilai acak minimal " + KUNCI_MINIMAL_BYTE + " karakter.");
        }
        SecretKey kunci = kunci(secret);
        this.encoder = NimbusJwtEncoder.withSecretKey(kunci).build();
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(kunci).build();
        JwtTimestampValidator timestamp = new JwtTimestampValidator();
        timestamp.setClock(clock);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                timestamp,
                new JwtClaimValidator<String>("sub", nilai -> nilai != null && !nilai.isBlank()),
                new JwtClaimValidator<String>("role", nilai -> nilai != null && !nilai.isBlank())));
        this.decoder = decoder;
        this.expirationMinutes = expirationMinutes;
        this.clock = clock;
    }

    private static SecretKey kunci(String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    /**
     * Membuat token akses untuk subjek (id user) dan peran tertentu.
     *
     * @param user user terautentikasi, wajib memiliki id dan peran
     * @return string token siap dipakai di header {@code Authorization: Bearer <token>}
     */
    public String buatToken(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User tidak boleh kosong.");
        }
        if (user.getId() == null) {
            throw new IllegalArgumentException("Id user tidak boleh kosong.");
        }
        return buatToken(user.getId().toString(), user.getRole());
    }

    /**
     * Membuat token akses untuk subjek (id user) dan peran tertentu.
     *
     * @param subject id user, disimpan di klaim {@code sub}
     * @param role    peran user, disimpan di klaim {@code role}
     * @return string token siap dipakai di header {@code Authorization: Bearer <token>}
     */
    public String buatToken(String subject, Role role) {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Subjek token (id user) tidak boleh kosong.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Peran tidak boleh kosong.");
        }
        Instant sekarang = clock.instant();
        JwtClaimsSet klaim = JwtClaimsSet.builder()
                .subject(subject)
                .claim("role", role.name())
                .issuedAt(sekarang)
                .expiresAt(sekarang.plus(Duration.ofMinutes(expirationMinutes)))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, klaim)).getTokenValue();
    }

    /**
     * Memvalidasi token dan membaca klaimnya.
     *
     * @return subjek dan peran dari token
     * @throws JwtTokenInvalidException bila token rusak, salah tanda tangan, atau kedaluwarsa
     */
    public TokenKlaim bacaKlaim(String token) {
        if (token == null || token.isBlank()) {
            throw new JwtTokenInvalidException("Token tidak boleh kosong.");
        }
        Jwt jwt;
        try {
            jwt = decoder.decode(token);
        } catch (JwtException ex) {
            throw new JwtTokenInvalidException("Token tidak valid atau telah kedaluwarsa.", ex);
        }
        String subjek = jwt.getSubject();
        String peran = jwt.getClaimAsString("role");
        if (subjek == null || subjek.isBlank() || peran == null || peran.isBlank()) {
            throw new JwtTokenInvalidException("Token tidak memuat klaim sub dan role.");
        }
        try {
            return new TokenKlaim(subjek, Role.valueOf(peran));
        } catch (IllegalArgumentException ex) {
            throw new JwtTokenInvalidException("Token memuat peran yang tidak dikenali.", ex);
        }
    }

    /** Memvalidasi token tanpa mengembalikan klaim. */
    public void validasi(String token) {
        bacaKlaim(token);
    }
}