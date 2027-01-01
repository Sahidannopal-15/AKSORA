package com.aksora.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.aksora.absensi.Absensi;
import com.aksora.booking.Booking;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusAbsensi;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.enums.StatusPembayaran;
import com.aksora.jadwal.Jadwal;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.pembayaran.Pembayaran;
import com.aksora.user.Siswa;

/**
 * Respons booking (F5) sesuai struktur {@code frontend/src/api/mock/bookingMock.js}.
 */
public record BookingResponse(
        Long id,
        StatusBooking status,
        BigDecimal tarif,
        MapelRingkasan mapel,
        UserRingkasan mentor,
        UserRingkasan siswa,
        JadwalRingkasan jadwal,
        PembayaranRingkasan pembayaran,
        AbsensiRingkasan absensi,
        boolean sudahDiulas) {

    public record MapelRingkasan(Long id, String nama, Jenjang jenjang) {
    }

    public record UserRingkasan(Long id, String nama) {
    }

    public record JadwalRingkasan(Long id, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai) {
    }

    public record PembayaranRingkasan(StatusPembayaran status) {
    }

    public record AbsensiRingkasan(StatusAbsensi status, String catatan, LocalDateTime dicatatPada) {
    }

    public static BookingResponse dari(Booking booking) {
        Mapel mapel = booking.getMapel();
        Jadwal jadwal = booking.getJadwal();
        Mentor mentor = jadwal.getMentor();
        Siswa siswa = booking.getSiswa();
        Pembayaran pembayaran = booking.getPembayaran();
        Absensi absensi = booking.getAbsensi();

        return new BookingResponse(
                booking.getId(),
                booking.getStatus(),
                booking.hitungBiaya(),
                new MapelRingkasan(mapel.getId(), mapel.getNama(), mapel.getJenjang()),
                new UserRingkasan(mentor.getId(), mentor.getNama()),
                new UserRingkasan(siswa.getId(), siswa.getNama()),
                new JadwalRingkasan(
                        jadwal.getId(),
                        jadwal.getTanggal(),
                        jadwal.getJamMulai(),
                        jadwal.getJamSelesai()),
                pembayaran == null ? null : new PembayaranRingkasan(pembayaran.getStatus()),
                absensi == null
                        ? null
                        : new AbsensiRingkasan(absensi.getStatus(), absensi.getCatatan(), absensi.getDicatatPada()),
                booking.getRating() != null);
    }
}
