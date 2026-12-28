package com.aksora.user;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.Role;
import com.aksora.common.exception.AturanBisnisException;
import jakarta.persistence.*;
import java.util.List;

@Entity
@DiscriminatorValue("SISWA")
public class Siswa extends User {
    @Enumerated(EnumType.STRING)
    private Jenjang jenjang;
    private String sekolah;

    protected Siswa() {
    }

    public Siswa(String nama, String email, String passwordHash, Jenjang jenjang, String sekolah) {
        super(nama, email, passwordHash);
        if (jenjang == null) {
            throw new AturanBisnisException("Jenjang wajib diisi untuk siswa.");
        }
        this.jenjang = jenjang;
        this.sekolah = sekolah;
    }

    @Override
    public Role getRole() { return Role.SISWA; }

    @Override
    public List<String> getMenuDashboard() {
        return List.of("CARI_MENTOR", "BOOKING_SAYA", "PEMBAYARAN", "KELAS_SAYA");
    }

    public Jenjang getJenjang() { return jenjang; }
    public String getSekolah() { return sekolah; }

    // TODO Raihan: buatBooking, batalkanBooking, bayarBooking, beriRating.
    // Menunggu Jadwal, Booking, Pembayaran, dan Rating ada di main.
}
