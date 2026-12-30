package com.aksora.rating.dto;

import com.aksora.booking.Booking;
import com.aksora.common.enums.Jenjang;
import com.aksora.mapel.Mapel;
import com.aksora.rating.Rating;
import com.aksora.user.Siswa;
import java.time.LocalDateTime;

/** Respons ulasan dan rating untuk sesi booking maupun halaman detail mentor (F8). */
public record RatingResponse(
        Long id,
        Long bookingId,
        int skor,
        String ulasan,
        String siswaNama,
        String mapelNama,
        Jenjang mapelJenjang,
        LocalDateTime dibuatPada) {

    public static RatingResponse dari(Rating rating) {
        Booking booking = rating.getBooking();
        Siswa siswa = booking.getSiswa();
        Mapel mapel = booking.getMapel();
        return new RatingResponse(
                rating.getId(),
                booking.getId(),
                rating.getSkor(),
                rating.getUlasan(),
                siswa != null ? siswa.getNama() : null,
                mapel != null ? mapel.getNama() : null,
                mapel != null ? mapel.getJenjang() : null,
                rating.getDibuatPada());
    }
}
