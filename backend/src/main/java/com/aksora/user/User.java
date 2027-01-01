package com.aksora.user;

import com.aksora.admin.Admin;
import com.aksora.common.enums.Role;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import jakarta.persistence.*;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role")
public abstract class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nama;
    private String email;
    @Column(name = "password_hash")
    private String passwordHash;
    private boolean aktif = true;

    protected User() {
    }

    protected User(String nama, String email, String passwordHash) {
        ubahProfil(nama);
        this.email = normalisasiEmail(email);
        this.passwordHash = passwordHash;
    }

    public static String normalisasiEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new AturanBisnisException("Email wajib diisi.");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public boolean cocokPassword(String raw, PasswordEncoder encoder) {
        return raw != null && encoder.matches(raw, passwordHash);
    }

    public void ubahProfil(String nama) {
        if (nama == null || nama.isBlank() || nama.trim().length() > 120) {
            throw new AturanBisnisException("Nama wajib diisi, maksimal 120 karakter.");
        }
        this.nama = nama.trim();
    }

    public void ubahPassword(String lama, String baru, PasswordEncoder encoder) {
        if (!cocokPassword(lama, encoder)) {
            throw new AturanBisnisException("Password lama salah.");
        }
        if (baru == null || baru.length() < 8) {
            throw new AturanBisnisException("Password baru minimal 8 karakter.");
        }
        this.passwordHash = encoder.encode(baru);
    }

    public void ubahStatusAktif(Admin pelaku, boolean aktif) {
        if (pelaku == null) {
            throw new DilarangException("Hanya admin yang dapat mengubah status akun.");
        }
        boolean diriSendiri = this == pelaku || (id != null && id.equals(pelaku.getId()));
        if (diriSendiri && !aktif) {
            throw new AturanBisnisException("Admin tidak dapat menonaktifkan akunnya sendiri.");
        }
        this.aktif = aktif;
    }

    public abstract Role getRole();

    public abstract List<String> getMenuDashboard();

    public Long getId() { return id; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
    public boolean isAktif() { return aktif; }
}
