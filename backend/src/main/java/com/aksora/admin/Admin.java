package com.aksora.admin;

import com.aksora.common.enums.Role;
import com.aksora.user.User;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.List;

/** Kerangka minimal agar F1 bisa dikompilasi. Pemilik class: Ilyas, silakan lengkapi. */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {
    protected Admin() {
    }

    public Admin(String nama, String email, String passwordHash) {
        super(nama, email, passwordHash);
    }

    @Override
    public Role getRole() { return Role.ADMIN; }

    @Override
    public List<String> getMenuDashboard() {
        return List.of("VERIFIKASI_MENTOR", "PENGGUNA", "MAPEL", "LAPORAN");
    }
}
