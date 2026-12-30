package com.aksora.mentor;

import com.aksora.absensi.Absensi;
import com.aksora.admin.Admin;
import com.aksora.booking.Booking;
import com.aksora.common.enums.Role;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Entitas domain Mentor (F2): menyimpan bio, tarif per jam, status verifikasi,
 * himpunan mata pelajaran yang diajarkan, komposisi daftar jadwal, serta pintu
 * masuk aksi mentor pada booking (konfirmasi, tolak, dan catat absensi).
 */
@Entity
@DiscriminatorValue("MENTOR")
public class Mentor extends User {

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "tarif_per_jam", precision = 12, scale = 2)
    private BigDecimal tarifPerJam;

    @Column(name = "terverifikasi", nullable = false)
    private boolean terverifikasi = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "mentor_mapel",
            joinColumns = @JoinColumn(name = "mentor_id"),
            inverseJoinColumns = @JoinColumn(name = "mapel_id")
    )
    private Set<Mapel> daftarMapel = new HashSet<>();

    @OneToMany(mappedBy = "mentor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Jadwal> daftarJadwal = new ArrayList<>();

    protected Mentor() {
    }

    public Mentor(String nama, String email, String passwordHash) {
        super(nama, email, passwordHash);
    }

    @Override
    public Role getRole() {
        return Role.MENTOR;
    }

    @Override
    public List<String> getMenuDashboard() {
        return List.of("JADWAL", "PERMINTAAN_BOOKING", "KELAS", "PROFIL_MENTOR");
    }

    /** Memperbarui bio dan tarif per jam mentor (R3: tarif harus lebih dari Rp0). */
    public void ubahProfil(String bio, BigDecimal tarif) {
        if (tarif == null || tarif.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AturanBisnisException("Tarif harus lebih dari Rp0.");
        }
        this.bio = bio == null ? "" : bio.trim();
        this.tarifPerJam = tarif;
    }

    /** Menambahkan mata pelajaran yang diajarkan mentor (R4: menolak duplikat). */
    public void tambahMapel(Mapel mapel) {
        if (mapel == null) {
            throw new AturanBisnisException("Mata pelajaran wajib diisi.");
        }
        if (!daftarMapel.add(mapel)) {
            throw new AturanBisnisException("Mata pelajaran ini sudah kamu ajarkan.");
        }
    }

    /**
     * Menghapus mata pelajaran dari profil mentor (R4: mentor terverifikasi
     * tidak boleh menghapus mata pelajaran terakhirnya).
     */
    public void hapusMapel(Mapel mapel) {
        if (mapel == null || !daftarMapel.contains(mapel)) {
            throw new TidakDitemukanException("Mata pelajaran tidak ditemukan di profilmu.");
        }
        if (terverifikasi && daftarMapel.size() <= 1) {
            throw new AturanBisnisException(
                    "Kamu sudah terverifikasi, jadi minimal satu mata pelajaran harus tetap kamu ajarkan.");
        }
        daftarMapel.remove(mapel);
    }

    /** Memeriksa apakah mentor mengajarkan mata pelajaran tertentu. */
    public boolean mengajar(Mapel mapel) {
        return mapel != null && daftarMapel.contains(mapel);
    }

    /** Profil lengkap bila tarif per jam terisi (> 0) dan minimal satu mapel diajarkan (R3). */
    public boolean isProfilLengkap() {
        return tarifPerJam != null
                && tarifPerJam.compareTo(BigDecimal.ZERO) > 0
                && !daftarMapel.isEmpty();
    }

    /** Memverifikasi mentor (hanya oleh {@link Admin} dan profil harus lengkap, R3/R22). */
    public void verifikasi(Admin pelaku) {
        if (pelaku == null) {
            throw new DilarangException("Hanya admin yang dapat memverifikasi mentor.");
        }
        if (!isProfilLengkap()) {
            throw new AturanBisnisException(
                    "Profil mentor belum lengkap. Tarif dan minimal satu mata pelajaran wajib diisi sebelum verifikasi.");
        }
        this.terverifikasi = true;
    }

    /** Mencabut verifikasi mentor (hanya oleh {@link Admin}; tetap boleh walau profil belum lengkap, R3/R22). */
    public void cabutVerifikasi(Admin pelaku) {
        if (pelaku == null) {
            throw new DilarangException("Hanya admin yang dapat mencabut verifikasi mentor.");
        }
        this.terverifikasi = false;
    }

    /**
     * Menambahkan slot jadwal baru (R3: profil harus lengkap; R8: tidak boleh
     * bentrok dengan jadwal lain milik mentor ini pada tanggal yang sama).
     */
    public Jadwal tambahJadwal(LocalDate tanggal, LocalTime mulai, LocalTime selesai) {
        if (!isProfilLengkap()) {
            throw new AturanBisnisException(
                    "Lengkapi tarif dan mata pelajaranmu dulu supaya kamu bisa menambah jadwal.");
        }
        Jadwal baru = new Jadwal(this, tanggal, mulai, selesai);
        for (Jadwal ada : daftarJadwal) {
            if (ada.isBentrok(baru)) {
                throw new AturanBisnisException(
                        "Jam ini bertabrakan dengan jadwal lain di tanggal yang sama.");
            }
        }
        daftarJadwal.add(baru);
        return baru;
    }

    /** Mengonfirmasi booking milik jadwal mentor ini (R11). */
    public void konfirmasiBooking(Booking booking) {
        pastikanPemilikBooking(booking);
        booking.konfirmasi();
    }

    /** Menolak booking milik jadwal mentor ini dan membebaskan jadwalnya (R11). */
    public void tolakBooking(Booking booking) {
        pastikanPemilikBooking(booking);
        booking.tolak();
    }

    /** Mencatat absensi untuk booking lunas milik jadwal mentor ini (R19). */
    public Absensi catatAbsensi(Booking booking, StatusAbsensi status, String catatan) {
        pastikanPemilikBooking(booking);
        return booking.tambahAbsensi(status, catatan);
    }

    private void pastikanPemilikBooking(Booking booking) {
        if (booking == null || booking.getJadwal() == null || booking.getJadwal().getMentor() == null) {
            throw new DilarangException("Booking ini bukan milik jadwalmu.");
        }
        Mentor pemilik = booking.getJadwal().getMentor();
        boolean sama = pemilik == this || (getId() != null && getId().equals(pemilik.getId()));
        if (!sama) {
            throw new DilarangException("Booking ini bukan milik jadwalmu.");
        }
    }

    public String getBio() {
        return bio;
    }

    public BigDecimal getTarifPerJam() {
        return tarifPerJam;
    }

    public boolean isTerverifikasi() {
        return terverifikasi;
    }

    public Set<Mapel> getDaftarMapel() {
        return Collections.unmodifiableSet(daftarMapel);
    }

    public List<Jadwal> getDaftarJadwal() {
        return Collections.unmodifiableList(daftarJadwal);
    }
}
