package com.aksora.admin;

import com.aksora.common.enums.Role;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.mentor.Mentor;
import com.aksora.user.User;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.List;

/**
 * Entitas domain Admin (F9, R22): pintu masuk verifikasi/pencabutan verifikasi mentor
 * serta pengubahan status aktif pengguna.
 */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    protected Admin() {
    }

    public Admin(String nama, String email, String passwordHash) {
        super(nama, email, passwordHash);
    }

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }

    @Override
    public List<String> getMenuDashboard() {
        return List.of("VERIFIKASI_MENTOR", "PENGGUNA", "MAPEL", "LAPORAN");
    }

    /** Memverifikasi mentor yang profilnya sudah lengkap (R3, R22). */
    public void verifikasiMentor(Mentor mentor) {
        if (mentor == null) {
            throw new AturanBisnisException("Mentor wajib diisi.");
        }
        mentor.verifikasi(this);
    }

    /** Mencabut status verifikasi mentor (R3, R22). */
    public void cabutVerifikasi(Mentor mentor) {
        if (mentor == null) {
            throw new AturanBisnisException("Mentor wajib diisi.");
        }
        mentor.cabutVerifikasi(this);
    }

    /** Mengaktifkan atau menonaktifkan akun pengguna, menolak penonaktifan diri sendiri (R22). */
    public void ubahStatusUser(User user, boolean aktif) {
        if (user == null) {
            throw new AturanBisnisException("Pengguna wajib diisi.");
        }
        user.ubahStatusAktif(this, aktif);
    }
}
