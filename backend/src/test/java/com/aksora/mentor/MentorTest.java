package com.aksora.mentor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aksora.absensi.Absensi;
import com.aksora.admin.Admin;
import com.aksora.booking.Booking;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.enums.StatusJadwal;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.pembayaran.Qris;
import com.aksora.user.Siswa;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

/** Test domain Mentor (R3, R4, R22) tanpa Spring dan tanpa database. */
class MentorTest {

    private Mentor buatMentorBaru() {
        return new Mentor("Rina Sari", "rina@aksora.id", "hash-rahasia");
    }

    private Admin buatAdmin() {
        return new Admin("Admin", "admin@aksora.id", "hash-admin");
    }

    @Test
    void mentorBaruBelumPunyaTarifBelumTerverifikasiDanProfilBelumLengkap() {
        Mentor mentor = buatMentorBaru();

        assertNull(mentor.getBio());
        assertNull(mentor.getTarifPerJam());
        assertFalse(mentor.isTerverifikasi());
        assertFalse(mentor.isProfilLengkap());
        assertTrue(mentor.getDaftarMapel().isEmpty());
    }

    @Test
    void ubahProfilMenyimpanBioDanTarifPositif() {
        Mentor mentor = buatMentorBaru();

        mentor.ubahProfil("  Guru Matematika berpengalaman.  ", new BigDecimal("85000"));

        assertEquals("Guru Matematika berpengalaman.", mentor.getBio());
        assertEquals(new BigDecimal("85000"), mentor.getTarifPerJam());
    }

    @Test
    void ubahProfilMenolakTarifNullNolAtauNegatif() {
        Mentor mentor = buatMentorBaru();

        AturanBisnisException errNull = assertThrows(AturanBisnisException.class,
                () -> mentor.ubahProfil("Bio", null));
        AturanBisnisException errNol = assertThrows(AturanBisnisException.class,
                () -> mentor.ubahProfil("Bio", BigDecimal.ZERO));
        AturanBisnisException errNegatif = assertThrows(AturanBisnisException.class,
                () -> mentor.ubahProfil("Bio", new BigDecimal("-5000")));

        assertEquals("Tarif harus lebih dari Rp0.", errNull.getMessage());
        assertEquals("Tarif harus lebih dari Rp0.", errNol.getMessage());
        assertEquals("Tarif harus lebih dari Rp0.", errNegatif.getMessage());
    }

    @Test
    void profilLengkapHanyaJikaTarifTerisiDanMinimalSatuMapel() {
        Mentor mentor = buatMentorBaru();
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);

        assertFalse(mentor.isProfilLengkap());

        mentor.ubahProfil("Bio", new BigDecimal("85000"));
        assertFalse(mentor.isProfilLengkap());

        mentor.tambahMapel(matematika);
        assertTrue(mentor.isProfilLengkap());
        assertTrue(mentor.mengajar(matematika));
    }

    @Test
    void tambahMapelMenolakMapelGandaBerdasarkanNamaDanJenjang() {
        Mentor mentor = buatMentorBaru();
        mentor.tambahMapel(new Mapel("Matematika", Jenjang.SMA));

        AturanBisnisException error = assertThrows(AturanBisnisException.class,
                () -> mentor.tambahMapel(new Mapel("  Matematika  ", Jenjang.SMA)));

        assertEquals("Mata pelajaran ini sudah kamu ajarkan.", error.getMessage());
    }

    @Test
    void verifikasiDitolakJikaProfilBelumLengkapAtauPelakuBukanAdmin() {
        Mentor mentor = buatMentorBaru();
        Admin admin = buatAdmin();

        assertThrows(DilarangException.class, () -> mentor.verifikasi(null));

        assertThrows(AturanBisnisException.class, () -> mentor.verifikasi(admin));

        mentor.ubahProfil("Bio", new BigDecimal("85000"));
        assertThrows(AturanBisnisException.class, () -> mentor.verifikasi(admin));

        mentor.tambahMapel(new Mapel("Matematika", Jenjang.SMA));
        mentor.verifikasi(admin);
        assertTrue(mentor.isTerverifikasi());
    }

    @Test
    void cabutVerifikasiTetapBisaMeskiProfilBelumLengkap() {
        Mentor mentor = buatMentorBaru();
        Admin admin = buatAdmin();

        assertThrows(DilarangException.class, () -> mentor.cabutVerifikasi(null));

        mentor.cabutVerifikasi(admin);
        assertFalse(mentor.isTerverifikasi());

        mentor.ubahProfil("Bio", new BigDecimal("85000"));
        mentor.tambahMapel(new Mapel("Matematika", Jenjang.SMA));
        mentor.verifikasi(admin);
        assertTrue(mentor.isTerverifikasi());

        mentor.cabutVerifikasi(admin);
        assertFalse(mentor.isTerverifikasi());
    }

    @Test
    void mentorTerverifikasiTidakBolehMenghapusMapelTerakhirnya() {
        Mentor mentor = buatMentorBaru();
        Admin admin = buatAdmin();
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);
        Mapel fisika = new Mapel("Fisika", Jenjang.SMA);

        mentor.ubahProfil("Bio", new BigDecimal("85000"));
        mentor.tambahMapel(matematika);
        mentor.tambahMapel(fisika);
        mentor.verifikasi(admin);

        mentor.hapusMapel(fisika);
        assertFalse(mentor.mengajar(fisika));
        assertTrue(mentor.mengajar(matematika));

        AturanBisnisException error = assertThrows(AturanBisnisException.class,
                () -> mentor.hapusMapel(matematika));

        assertEquals(
                "Kamu sudah terverifikasi, jadi minimal satu mata pelajaran harus tetap kamu ajarkan.",
                error.getMessage());
    }

    @Test
    void mentorBelumTerverifikasiBolehMenghapusMapelTerakhirnya() {
        Mentor mentor = buatMentorBaru();
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);
        mentor.tambahMapel(matematika);

        mentor.hapusMapel(matematika);

        assertTrue(mentor.getDaftarMapel().isEmpty());
        assertFalse(mentor.mengajar(matematika));
    }

    @Test
    void hapusMapelYangTidakDiajarkanMelemparTidakDitemukan() {
        Mentor mentor = buatMentorBaru();
        Mapel kimia = new Mapel("Kimia", Jenjang.SMA);

        assertThrows(TidakDitemukanException.class, () -> mentor.hapusMapel(kimia));
    }

    @Test
    void tambahJadwalDitolakJikaTarifBelumDiisiAtauBelumAdaMapel() {
        LocalDate tanggalDepan = LocalDate.of(2099, 1, 15);
        Mentor tanpaTarif = buatMentorBaru();
        tanpaTarif.tambahMapel(new Mapel("Matematika", Jenjang.SMA));

        AturanBisnisException errTarif = assertThrows(AturanBisnisException.class,
                () -> tanpaTarif.tambahJadwal(tanggalDepan, LocalTime.of(14, 0), LocalTime.of(15, 30)));
        assertEquals(
                "Lengkapi tarif dan mata pelajaranmu dulu supaya kamu bisa menambah jadwal.",
                errTarif.getMessage());

        Mentor tanpaMapel = buatMentorBaru();
        tanpaMapel.ubahProfil("Bio", new BigDecimal("85000"));

        AturanBisnisException errMapel = assertThrows(AturanBisnisException.class,
                () -> tanpaMapel.tambahJadwal(tanggalDepan, LocalTime.of(14, 0), LocalTime.of(15, 30)));
        assertEquals(
                "Lengkapi tarif dan mata pelajaranmu dulu supaya kamu bisa menambah jadwal.",
                errMapel.getMessage());
    }

    @Test
    void tambahJadwalBerhasilDanMenolakSlotYangBentrok() {
        LocalDate tanggalDepan = LocalDate.of(2099, 1, 15);
        Mentor mentor = buatMentorBaru();
        mentor.ubahProfil("Bio", new BigDecimal("85000"));
        mentor.tambahMapel(new Mapel("Matematika", Jenjang.SMA));

        Jadwal pertama = mentor.tambahJadwal(tanggalDepan, LocalTime.of(14, 0), LocalTime.of(15, 30));
        assertEquals(1, mentor.getDaftarJadwal().size());
        assertEquals(mentor, pertama.getMentor());

        AturanBisnisException bentrok = assertThrows(AturanBisnisException.class,
                () -> mentor.tambahJadwal(tanggalDepan, LocalTime.of(15, 0), LocalTime.of(16, 0)));
        assertEquals("Jam ini bertabrakan dengan jadwal lain di tanggal yang sama.", bentrok.getMessage());

        Jadwal bersentuhan = mentor.tambahJadwal(tanggalDepan, LocalTime.of(15, 30), LocalTime.of(16, 30));
        assertEquals(2, mentor.getDaftarJadwal().size());
        assertEquals(LocalTime.of(15, 30), bersentuhan.getJamMulai());
    }

    @Test
    void konfirmasiDanTolakBookingHanyaBisaOlehMentorPemilikJadwal() {
        LocalDate tanggalDepan = LocalDate.of(2099, 1, 15);
        Admin admin = buatAdmin();
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);

        Mentor pemilik = buatMentorBaru();
        pemilik.ubahProfil("Bio", new BigDecimal("85000"));
        pemilik.tambahMapel(matematika);
        pemilik.verifikasi(admin);

        Mentor mentorLain = new Mentor("Dimas", "dimas@aksora.id", "hash");
        Siswa siswa = new Siswa("Budi", "budi@aksora.id", "hash", Jenjang.SMA, "SMAN 1");

        Jadwal jadwalSatu = pemilik.tambahJadwal(tanggalDepan, LocalTime.of(10, 0), LocalTime.of(11, 0));
        Booking bookingSatu = new Booking(siswa, jadwalSatu, matematika);

        assertThrows(DilarangException.class, () -> mentorLain.konfirmasiBooking(bookingSatu));
        assertThrows(DilarangException.class, () -> pemilik.konfirmasiBooking(null));

        pemilik.konfirmasiBooking(bookingSatu);
        assertEquals(StatusBooking.DIKONFIRMASI, bookingSatu.getStatus());

        Jadwal jadwalDua = pemilik.tambahJadwal(tanggalDepan, LocalTime.of(13, 0), LocalTime.of(14, 0));
        Booking bookingDua = new Booking(siswa, jadwalDua, matematika);

        assertThrows(DilarangException.class, () -> mentorLain.tolakBooking(bookingDua));
        assertThrows(DilarangException.class, () -> pemilik.tolakBooking(null));

        pemilik.tolakBooking(bookingDua);
        assertEquals(StatusBooking.DITOLAK, bookingDua.getStatus());
        assertEquals(StatusJadwal.TERSEDIA, jadwalDua.getStatus());
    }

    @Test
    void catatAbsensiHanyaBisaOlehMentorPemilikJadwalDanMengubahBookingMenjadiSelesai() {
        LocalDate tanggalDepan = LocalDate.of(2099, 1, 16);
        Admin admin = buatAdmin();
        Mapel matematika = new Mapel("Matematika", Jenjang.SMA);

        Mentor pemilik = buatMentorBaru();
        pemilik.ubahProfil("Bio", new BigDecimal("85000"));
        pemilik.tambahMapel(matematika);
        pemilik.verifikasi(admin);

        Mentor mentorLain = new Mentor("Dimas", "dimas@aksora.id", "hash");
        Siswa siswa = new Siswa("Budi", "budi@aksora.id", "hash", Jenjang.SMA, "SMAN 1");

        Jadwal jadwal = pemilik.tambahJadwal(tanggalDepan, LocalTime.of(10, 0), LocalTime.of(11, 0));
        Booking booking = new Booking(siswa, jadwal, matematika);
        pemilik.konfirmasiBooking(booking);

        // Belum lunas -> ditolak AturanBisnisException oleh Booking.tambahAbsensi
        assertThrows(AturanBisnisException.class,
                () -> pemilik.catatAbsensi(booking, StatusAbsensi.HADIR, "Hadir"));

        // Bayar lunas pakai QRIS
        booking.bayar(new Qris());

        // Mentor lain dan null -> ditolak DilarangException
        assertThrows(DilarangException.class,
                () -> mentorLain.catatAbsensi(booking, StatusAbsensi.HADIR, "Hadir"));
        assertThrows(DilarangException.class,
                () -> pemilik.catatAbsensi(null, StatusAbsensi.HADIR, "Hadir"));

        // Mentor pemilik mencatat absensi -> berhasil & status menjadi SELESAI
        Absensi absensi = pemilik.catatAbsensi(booking, StatusAbsensi.HADIR, "Aktif bertanya");
        assertEquals(StatusAbsensi.HADIR, absensi.getStatus());
        assertTrue(absensi.isHadir());
        assertEquals("Aktif bertanya", absensi.getCatatan());
        assertEquals(StatusBooking.SELESAI, booking.getStatus());
    }
}
