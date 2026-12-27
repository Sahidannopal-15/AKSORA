package com.aksora.jadwal;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

import com.aksora.common.enums.StatusJadwal;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.mentor.Mentor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Satu slot mengajar milik mentor. Waktu selalu dibaca sebagai waktu Asia/Jakarta. */
@Entity
@Table(name = "jadwal")
public class Jadwal {

    private static final ZoneId ZONA = ZoneId.of("Asia/Jakarta");
    private static final long DURASI_MINIMAL_MENIT = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mentor_id", nullable = false)
    private Mentor mentor;

    @Column(nullable = false)
    private LocalDate tanggal;

    @Column(name = "jam_mulai", nullable = false)
    private LocalTime jamMulai;

    @Column(name = "jam_selesai", nullable = false)
    private LocalTime jamSelesai;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusJadwal status;

    /** Tidak disimpan; diganti hanya oleh test. */
    private transient Clock jam = Clock.system(ZONA);

    protected Jadwal() {
    }

    public Jadwal(Mentor mentor, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai) {
        this(mentor, tanggal, jamMulai, jamSelesai, Clock.system(ZONA));
    }

    Jadwal(Mentor mentor, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai, Clock jam) {
        if (mentor == null) {
            throw new AturanBisnisException("Mentor wajib diisi.");
        }
        if (tanggal == null || jamMulai == null || jamSelesai == null) {
            throw new AturanBisnisException("Tanggal dan jam wajib diisi.");
        }
        if (!jamSelesai.isAfter(jamMulai)
                || Duration.between(jamMulai, jamSelesai).toMinutes() < DURASI_MINIMAL_MENIT) {
            throw new AturanBisnisException(
                    "Jam selesai harus setelah jam mulai, dan durasi minimal 30 menit.");
        }
        this.jam = jam;
        this.mentor = mentor;
        this.tanggal = tanggal;
        this.jamMulai = jamMulai;
        this.jamSelesai = jamSelesai;
        this.status = StatusJadwal.TERSEDIA;
        if (!belumMulai()) {
            throw new AturanBisnisException("Jadwal ini sudah lewat.");
        }
    }

    private boolean belumMulai() {
        LocalDateTime sekarang = LocalDateTime.ofInstant(jam.instant(), ZONA);
        return LocalDateTime.of(tanggal, jamMulai).isAfter(sekarang);
    }

    public long hitungDurasiMenit() {
        return Duration.between(jamMulai, jamSelesai).toMinutes();
    }

    /** Diturunkan dari status dan waktu, bukan atribut tersendiri. */
    public boolean isTersedia() {
        return status == StatusJadwal.TERSEDIA && belumMulai();
    }

    /**
     * Tanggal sama dan rentang waktunya beririsan; ujung yang bersentuhan tidak dihitung.
     * Mentor tidak dibandingkan, sehingga bisa dipakai untuk R8 dan R10.
     */
    public boolean isBentrok(Jadwal lain) {
        return tanggal.equals(lain.tanggal)
                && jamMulai.isBefore(lain.jamSelesai)
                && lain.jamMulai.isBefore(jamSelesai);
    }

    public void tandaiDipesan() {
        if (status != StatusJadwal.TERSEDIA) {
            throw new AturanBisnisException("Slot ini baru saja dipesan orang lain. Pilih slot lain.");
        }
        status = StatusJadwal.DIPESAN;
    }

    public void bebaskan() {
        status = StatusJadwal.TERSEDIA;
    }

    public Long getId() {
        return id;
    }

    public Mentor getMentor() {
        return mentor;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public LocalTime getJamMulai() {
        return jamMulai;
    }

    public LocalTime getJamSelesai() {
        return jamSelesai;
    }

    public StatusJadwal getStatus() {
        return status;
    }
}
