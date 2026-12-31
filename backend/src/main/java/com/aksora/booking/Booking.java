package com.aksora.booking;

import com.aksora.absensi.Absensi;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.enums.StatusBooking;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.pembayaran.MetodePembayaran;
import com.aksora.pembayaran.Pembayaran;
import com.aksora.rating.Rating;
import com.aksora.user.Siswa;
import com.aksora.user.User;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Booking sesi mentor-siswa (F5): snapshot tarif, status, dan relasi ke
 * siswa, jadwal, mapel, serta absensi.
 *
 * <p>Aturan pembuatan R10 ada di konstruktor; aturan transisi R11-R12 ada
 * di {@code konfirmasi()}, {@code tolak()}, dan {@code batalkan()}. Aturan
 * R15 dan R19 ada di {@code bayar()} dan {@code tambahAbsensi()}; R20 ada
 * di {@code tambahRating()}.</p>
 */
@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "siswa_id", nullable = false)
    private Siswa siswa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jadwal_id", nullable = false)
    private Jadwal jadwal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mapel_id", nullable = false)
    private Mapel mapel;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusBooking status;

    @Column(name = "tarif_saat_booking", nullable = false, precision = 12, scale = 2)
    private BigDecimal tarifSaatBooking;

    @Column(name = "dibuat_pada", nullable = false)
    private LocalDateTime dibuatPada;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Pembayaran pembayaran;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Absensi absensi;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    private Rating rating;

    private transient Clock jam = Clock.system(ZoneId.of("Asia/Jakarta"));

    /** Konstruktor tanpa argumen untuk JPA. */
    protected Booking() {
    }

    /**
     * Membuat booking dengan memeriksa ketersediaan slot, keahlian mentor,
     * status verifikasi/aktivasi mentor, dan kecocokan jenjang (R10).
     *
     * <p>Semua pemeriksaan dilakukan sebelum {@code jadwal.tandaiDipesan()},
     * sehingga booking yang ditolak tidak menyita slot.</p>
     *
     * @param siswa siswa yang memesan, wajib tidak null
     * @param jadwal slot yang dipesan, wajib tersedia
     * @param mapel mata pelajaran yang diajarkan mentor, wajib cocok dengan jenjang siswa
     * @throws AturanBisnisException bila salah satu syarat R10 tidak terpenuhi
     */
    public Booking(Siswa siswa, Jadwal jadwal, Mapel mapel) {
        this(siswa, jadwal, mapel, Clock.system(ZoneId.of("Asia/Jakarta")));
    }

    /**
     * Konstruktor dengan waktu yang bisa disuntikkan untuk test.
     */
    Booking(Siswa siswa, Jadwal jadwal, Mapel mapel, Clock jam) {
        this.jam = jam;
        if (siswa == null) {
            throw new AturanBisnisException("Siswa wajib diisi.");
        }
        if (jadwal == null) {
            throw new AturanBisnisException("Jadwal wajib diisi.");
        }
        if (mapel == null) {
            throw new AturanBisnisException("Mata pelajaran wajib diisi.");
        }
        if (!jadwal.isTersedia()) {
            throw new AturanBisnisException("Slot jadwal ini sudah tidak tersedia.");
        }

        Mentor mentor = jadwal.getMentor();
        if (mentor == null) {
            throw new AturanBisnisException("Jadwal harus memiliki mentor.");
        }
        if (!mentor.isTerverifikasi()) {
            throw new AturanBisnisException("Mentor belum terverifikasi.");
        }
        if (!mentor.isAktif()) {
            throw new AturanBisnisException("Mentor sedang nonaktif.");
        }
        if (!mentor.mengajar(mapel)) {
            throw new AturanBisnisException("Mentor tidak mengajar mata pelajaran tersebut.");
        }
        if (!mapel.getJenjang().cocokDengan(siswa.getJenjang())) {
            throw new AturanBisnisException(
                    "Jenjang siswa tidak cocok dengan mata pelajaran yang diajarkan.");
        }

        this.siswa = siswa;
        this.jadwal = jadwal;
        this.mapel = mapel;
        this.tarifSaatBooking = mentor.getTarifPerJam();
        this.status = StatusBooking.MENUNGGU;
        this.dibuatPada = LocalDateTime.now(jam);
        jadwal.tandaiDipesan();
    }

    public Long getId() {
        return id;
    }

    public StatusBooking getStatus() {
        return status;
    }

    public BigDecimal getTarifSaatBooking() {
        return tarifSaatBooking;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public Absensi getAbsensi() {
        return absensi;
    }

    public Rating getRating() {
        return rating;
    }

    public Siswa getSiswa() {
        return siswa;
    }

    public Jadwal getJadwal() {
        return jadwal;
    }

    public Mapel getMapel() {
        return mapel;
    }

    /**
     * Menghitung biaya sesi dari tarif per jam dan durasi dalam menit.
     *
     * <p>Hasil dibulatkan ke rupiah penuh (scale 0) dengan pembulatan
     * {@link RoundingMode#HALF_UP}.</p>
     *
     * @param tarifPerJam tarif per jam dalam rupiah, harus lebih dari 0
     * @param durasiMenit durasi sesi dalam menit, harus lebih dari 0
     * @return biaya dalam rupiah
     * @throws AturanBisnisException bila {@code tarifPerJam} null atau tidak
     *         lebih dari 0, atau {@code durasiMenit} kurang dari atau sama
     *         dengan 0
     */
    public static BigDecimal hitungBiaya(BigDecimal tarifPerJam, long durasiMenit) {
        if (tarifPerJam == null) {
            throw new AturanBisnisException("Tarif per jam wajib diisi.");
        }
        if (tarifPerJam.compareTo(BigDecimal.ZERO) <= 0) {
            throw new AturanBisnisException("Tarif per jam harus lebih dari Rp0.");
        }
        if (durasiMenit <= 0) {
            throw new AturanBisnisException("Durasi sesi harus lebih dari 0 menit.");
        }

        return tarifPerJam.multiply(BigDecimal.valueOf(durasiMenit))
                .divide(BigDecimal.valueOf(60), 0, RoundingMode.HALF_UP);
    }

    /**
     * Biaya booking ini: tarif snapshot x durasi jadwal / 60, dibulatkan
     * rupiah penuh. Tarif mentor setelah booking tidak mengubah hasil ini.
     *
     * @return biaya dalam rupiah
     * @throws AturanBisnisException bila jadwal atau tarif belum diisi
     */
    public BigDecimal hitungBiaya() {
        if (jadwal == null) {
            throw new AturanBisnisException("Jadwal booking belum diisi.");
        }
        if (tarifSaatBooking == null) {
            throw new AturanBisnisException("Tarif booking belum diisi.");
        }
        return hitungBiaya(tarifSaatBooking, jadwal.hitungDurasiMenit());
    }

    /** Mengonfirmasi booking dari MENUNGGU bila jadwal belum lewat (R11). */
    public void konfirmasi() {
        if (status != StatusBooking.MENUNGGU) {
            throw new AturanBisnisException("Booking hanya bisa dikonfirmasi saat status MENUNGGU.");
        }
        LocalDateTime mulai = LocalDateTime.of(jadwal.getTanggal(), jadwal.getJamMulai());
        if (!mulai.isAfter(LocalDateTime.now(jam))) {
            throw new AturanBisnisException("Jadwal sudah lewat, tidak bisa dikonfirmasi.");
        }
        status = StatusBooking.DIKONFIRMASI;
    }

    /** Menolak booking dari MENUNGGU dan melepas jadwalnya (R11). */
    public void tolak() {
        if (status != StatusBooking.MENUNGGU) {
            throw new AturanBisnisException("Booking hanya bisa ditolak saat status MENUNGGU.");
        }
        jadwal.bebaskan();
        status = StatusBooking.DITOLAK;
    }

    /**
     * Membatalkan booking dari MENUNGGU atau DIKONFIRMASI bila belum lunas,
     * lalu melepas jadwalnya (R12).
     */
    public void batalkan() {
        if (status != StatusBooking.MENUNGGU && status != StatusBooking.DIKONFIRMASI) {
            throw new AturanBisnisException(
                    "Booking hanya bisa dibatalkan saat status MENUNGGU atau DIKONFIRMASI.");
        }
        if (isLunas()) {
            throw new AturanBisnisException("Sesi yang sudah dibayar tidak bisa dibatalkan.");
        }
        jadwal.bebaskan();
        status = StatusBooking.DIBATALKAN;
    }

    /** Membayar booking DIKONFIRMASI yang jadwalnya belum lewat (R15). */
    public Pembayaran bayar(MetodePembayaran metode) {
        if (status != StatusBooking.DIKONFIRMASI) {
            throw new AturanBisnisException("Hanya booking yang sudah dikonfirmasi yang bisa dibayar.");
        }
        if (!LocalDateTime.of(jadwal.getTanggal(), jadwal.getJamMulai()).isAfter(LocalDateTime.now(jam))) {
            throw new AturanBisnisException("Jadwal sudah lewat, tidak bisa dibayar.");
        }
        if (isLunas()) {
            throw new AturanBisnisException("Booking ini sudah dibayar.");
        }
        Pembayaran hasil = pembayaran != null ? pembayaran : new Pembayaran(this, hitungBiaya());
        hasil.proses(metode);
        pembayaran = hasil;
        return hasil;
    }

    /**
     * Menambahkan catatan absensi untuk booking DIKONFIRMASI yang sudah lunas
     * dan belum pernah diabsen, lalu mengubah statusnya menjadi SELESAI (R19).
     *
     * <p>Pemeriksaan siapa yang memanggil (mentor pemilik jadwal) ada di
     * method pintu masuk {@code Mentor.catatAbsensi}; method ini hanya
     * menjaga syarat status dan isi catatan.</p>
     *
     * @param status kondisi kehadiran, wajib tidak null
     * @param catatan catatan bebas, boleh null
     * @return absensi yang baru dibuat
     * @throws AturanBisnisException bila booking bukan DIKONFIRMASI, belum
     *         lunas, atau sudah memiliki absensi
     */
    public Absensi tambahAbsensi(StatusAbsensi status, String catatan) {
        if (this.absensi != null) {
            throw new AturanBisnisException(
                    "Absensi untuk sesi ini sudah pernah dicatat.");
        }
        if (this.status != StatusBooking.DIKONFIRMASI) {
            throw new AturanBisnisException(
                    "Absensi hanya bisa dicatat untuk booking yang sudah dikonfirmasi.");
        }
        if (!isLunas()) {
            throw new AturanBisnisException(
                    "Booking ini belum lunas, jadi absensi belum bisa dicatat.");
        }
        Absensi baru = new Absensi(this, status, catatan);
        this.absensi = baru;
        this.status = StatusBooking.SELESAI;
        return baru;
    }

    /**
     * Menambahkan rating dan ulasan untuk booking SELESAI yang dihadiri siswa,
     * maksimal satu kali per booking (R20).
     */
    public Rating tambahRating(int skor, String ulasan) {
        if (status != StatusBooking.SELESAI || absensi == null || !absensi.isHadir()) {
            throw new AturanBisnisException(
                    "Ulasan hanya bisa dikirim setelah sesi selesai dan kamu hadir.");
        }
        if (rating != null) {
            throw new AturanBisnisException("Ulasan untuk sesi ini sudah pernah dikirim.");
        }
        Rating baru = new Rating(this, skor, ulasan);
        this.rating = baru;
        return baru;
    }

    /** True bila pembayaran sudah lunas (R15/R16). */
    public boolean isLunas() {
        return pembayaran != null && pembayaran.isLunas();
    }

    /** True bila pemilik adalah siswa pembuat booking ini. */
    public boolean dimilikiOleh(User pemilik) {
        if (pemilik == null || siswa == null) {
            return false;
        }
        return pemilik instanceof Siswa
                && pemilik.getId() != null
                && pemilik.getId().equals(siswa.getId());
    }
}