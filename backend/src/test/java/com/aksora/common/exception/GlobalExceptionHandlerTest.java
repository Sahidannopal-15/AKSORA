package com.aksora.common.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

/** Test peta exception ke HTTP tanpa membuka konteks Spring. */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void aturanBisnisMemberikan422() {
        ProblemDetail detail = handler.handleAturanBisnis(new AturanBisnisException("Tarif harus lebih dari Rp0."));

        assertEquals(422, detail.getStatus());
        assertEquals("Aturan bisnis tidak terpenuhi", detail.getTitle());
        assertEquals("Tarif harus lebih dari Rp0.", detail.getDetail());
    }

    @Test
    void dataTidakDitemukanMemberikan404() {
        ProblemDetail detail = handler.handleTidakDitemukan(new TidakDitemukanException("Mapel tidak ditemukan."));

        assertEquals(404, detail.getStatus());
        assertEquals("Data tidak ditemukan", detail.getTitle());
    }

    @Test
    void aksesDitolakMemberikan403() {
        ProblemDetail detail = handler.handleDilarang(new DilarangException("Kamu bukan pemilik booking."));

        assertEquals(403, detail.getStatus());
        assertEquals("Akses ditolak", detail.getTitle());
    }

    @Test
    void pelanggaranIntegritasDataMemberikan409() {
        ProblemDetail detail = handler.handleIntegritasData(new org.springframework.dao.DataIntegrityViolationException("duplicate"));

        assertEquals(409, detail.getStatus());
        assertEquals("Data bertabrakan", detail.getTitle());
    }
}