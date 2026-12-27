package com.aksora.mapel.dto;

import com.aksora.common.enums.Jenjang;
import com.aksora.mapel.Mapel;

/** Respons satu mata pelajaran pada katalog publik {@code GET /api/mapel}. */
public record MapelResponse(Long id, String nama, Jenjang jenjang) {

    public static MapelResponse from(Mapel mapel) {
        return new MapelResponse(mapel.getId(), mapel.getNama(), mapel.getJenjang());
    }
}
