package com.aksora.mentor.dto;

import com.aksora.mapel.Mapel;
import com.aksora.mapel.dto.MapelResponse;
import com.aksora.mentor.Mentor;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Respons profil mentor lengkap beserta daftar mata pelajaran yang diajarkan.
 * Nama field cocok dengan kontrak frontend {@code src/api/mentor.js}.
 */
public record MentorProfilResponse(
        Long id,
        String nama,
        String email,
        String bio,
        BigDecimal tarifPerJam,
        boolean terverifikasi,
        List<MapelResponse> daftarMapel
) {

    public static MentorProfilResponse from(Mentor mentor) {
        List<MapelResponse> mapelTerurut = mentor.getDaftarMapel().stream()
                .sorted(Comparator.comparing(Mapel::getNama)
                        .thenComparing(m -> m.getJenjang().name()))
                .map(MapelResponse::from)
                .toList();

        return new MentorProfilResponse(
                mentor.getId(),
                mentor.getNama(),
                mentor.getEmail(),
                mentor.getBio(),
                mentor.getTarifPerJam(),
                mentor.isTerverifikasi(),
                mapelTerurut
        );
    }
}
