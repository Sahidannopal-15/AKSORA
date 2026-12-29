package com.aksora.user;

import com.aksora.common.enums.Role;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mentor.Mentor;
import com.aksora.security.JwtService;
import com.aksora.user.dto.AuthDto;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UserRepository repository, PasswordEncoder encoder, JwtService jwtService) {
        this.repository = repository;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public AuthDto.Me daftar(AuthDto.Register r) {
        if (r.role() == Role.ADMIN) {
            throw new AturanBisnisException("Pendaftaran hanya untuk siswa atau mentor.");
        }
        String email = User.normalisasiEmail(r.email());
        if (repository.existsByEmail(email)) {
            throw new AturanBisnisException("Email sudah terdaftar.");
        }
        String hash = encoder.encode(r.password());
        User user = r.role() == Role.SISWA
                ? new Siswa(r.nama(), email, hash, r.jenjang(), r.sekolah())
                : new Mentor(r.nama(), email, hash);
        return AuthDto.Me.dari(repository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthDto.Token masuk(AuthDto.Login r) {
        User user = repository.findByEmail(User.normalisasiEmail(r.email()))
                .filter(u -> u.cocokPassword(r.password(), encoder))
                .orElseThrow(() -> new DilarangException("Email atau password salah."));
        if (!user.isAktif()) {
            throw new DilarangException("Akun kamu dinonaktifkan.");
        }
        return new AuthDto.Token(jwtService.buatToken(user.getId().toString(), user.getRole()));
    }

    @Transactional(readOnly = true)
    public AuthDto.Me saya(Long id) {
        return AuthDto.Me.dari(cari(id));
    }

    public AuthDto.Me ubahProfil(Long id, AuthDto.Profil r) {
        User user = cari(id);
        user.ubahProfil(r.nama());
        return AuthDto.Me.dari(user);
    }

    public void ubahPassword(Long id, AuthDto.GantiPassword r) {
        cari(id).ubahPassword(r.passwordLama(), r.passwordBaru(), encoder);
    }

    private User cari(Long id) {
        User user = repository.findById(id)
                .orElseThrow(() -> new TidakDitemukanException("Akun tidak ditemukan."));
        if (!user.isAktif()) {
            throw new DilarangException("Akun kamu dinonaktifkan.");
        }
        return user;
    }
}
