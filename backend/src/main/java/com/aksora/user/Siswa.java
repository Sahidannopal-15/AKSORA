package com.aksora.user;

import com.aksora.booking.Booking;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.Role;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.pembayaran.MetodePembayaran;
import com.aksora.pembayaran.Pembayaran;
import com.aksora.rating.Rating;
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

    /** Memesan slot; ditolak bila bentrok dengan booking aktif siswa ini (R10). */
    public Booking buatBooking(Jadwal jadwal, Mapel mapel, List<Booking> bookingAktif) {
        if (jadwal == null) {
            throw new AturanBisnisException("Jadwal wajib diisi.");
        }
        boolean bentrok = bookingAktif.stream()
                .filter(x -> x.getStatus() == StatusBooking.MENUNGGU
                        || x.getStatus() == StatusBooking.DIKONFIRMASI)
                .anyMatch(x -> jadwal.isBentrok(x.getJadwal()));
        if (bentrok) {
            throw new AturanBisnisException("Jadwal bentrok dengan booking kamu yang lain.");
        }
        return new Booking(this, jadwal, mapel);
    }

    /** Membatalkan booking milik sendiri (R12). */
    public void batalkanBooking(Booking booking) {
        if (!booking.dimilikiOleh(this)) {
            throw new DilarangException("Booking ini bukan milik kamu.");
        }
        booking.batalkan();
    }

    /** Membayar booking milik sendiri (R15). */
    public Pembayaran bayarBooking(Booking booking, MetodePembayaran metode) {
        if (!booking.dimilikiOleh(this)) {
            throw new DilarangException("Booking ini bukan milik kamu.");
        }
        return booking.bayar(metode);
    }

    /** Memberi rating dan ulasan untuk booking milik sendiri yang selesai dan hadir (R20). */
    public Rating beriRating(Booking booking, int skor, String ulasan) {
        if (booking == null || !booking.dimilikiOleh(this)) {
            throw new DilarangException("Booking ini bukan milik kamu.");
        }
        return booking.tambahRating(skor, ulasan);
    }
}
