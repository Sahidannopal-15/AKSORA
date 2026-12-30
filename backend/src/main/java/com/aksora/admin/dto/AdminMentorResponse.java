package com.aksora.admin.dto;

import com.aksora.mapel.Mapel;
import com.aksora.mapel.dto.MapelResponse;
import com.aksora.mentor.Mentor;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/** Respons data mentor pada halaman verifikasi admin (F9). */
public record AdminMentorResponse(
        Long id,
        String nama,
        String email,
        boolean aktif,
        String bio,
        BigDecimal tarifPerJam,
        boolean terverifikasi,
        boolean profilLengkap,
        List<MapelResponse> daftarMapel) {

    public static AdminMentorResponse dari(Mentor mentor) {
        List<MapelResponse> mapel = mentor.getDaftarMapel().stream()
                .sorted(Comparator.comparing(Mapel::getNama)
                        .thenComparing(m -> m.getJenjang().name()))
                .map(MapelResponse::from)
                .toList();
        return new AdminMentorResponse(
                mentor.getId(),
                mentor.getNama(),
                mentor.getEmail(),
                mentor.isAktif(),
                mentor.getBio(),
                mentor.getTarifPerJam(),
                mentor.isTerverifikasi(),
                mentor.isProfilLengkap(),
                mapel);
    }
}
