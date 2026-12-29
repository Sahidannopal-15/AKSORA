package com.aksora.mentor;

import com.aksora.common.enums.Role;
import com.aksora.user.User;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.List;

/** Kerangka minimal agar F1 bisa dikompilasi. Pemilik class: Apta, silakan lengkapi. */
@Entity
@DiscriminatorValue("MENTOR")
public class Mentor extends User {
    protected Mentor() {
    }

    public Mentor(String nama, String email, String passwordHash) {
        super(nama, email, passwordHash);
    }

    @Override
    public Role getRole() { return Role.MENTOR; }

    @Override
    public List<String> getMenuDashboard() {
        return List.of("JADWAL", "PERMINTAAN_BOOKING", "KELAS", "PROFIL_MENTOR");
    }
}
