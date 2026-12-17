package com.aksora.common.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Peta exception domain dan validasi input ke ProblemDetail (RFC 7807).
 * Pesan bahasa Indonesia siap ditampilkan kepada pengguna.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AturanBisnisException.class)
    public ProblemDetail handleAturanBisnis(AturanBisnisException ex) {
        return masalah(HttpStatus.UNPROCESSABLE_ENTITY, "Aturan bisnis tidak terpenuhi", ex.getMessage());
    }

    @ExceptionHandler(TidakDitemukanException.class)
    public ProblemDetail handleTidakDitemukan(TidakDitemukanException ex) {
        return masalah(HttpStatus.NOT_FOUND, "Data tidak ditemukan", ex.getMessage());
    }

    @ExceptionHandler(DilarangException.class)
    public ProblemDetail handleDilarang(DilarangException ex) {
        return masalah(HttpStatus.FORBIDDEN, "Akses ditolak", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidasi(MethodArgumentNotValidException ex) {
        ProblemDetail detail = masalah(HttpStatus.BAD_REQUEST, "Validasi gagal", "Perbaiki field yang ditandai.");
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        detail.setProperty("errors", errors);
        return detail;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegritasData(DataIntegrityViolationException ex) {
        return masalah(HttpStatus.CONFLICT, "Data bertabrakan",
                "Permintaan ini bertabrakan dengan data yang sudah ada.");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleKunciOptimistis(OptimisticLockingFailureException ex) {
        return masalah(HttpStatus.CONFLICT, "Data berubah",
                "Data berubah lain waktu. Muat ulang datanya, lalu coba lagi.");
    }

    private static ProblemDetail masalah(HttpStatus status, String judul, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(judul);
        return problem;
    }
}