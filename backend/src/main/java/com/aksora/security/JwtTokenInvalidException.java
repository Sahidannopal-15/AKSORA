package com.aksora.security;

/**
 * Token tidak valid: rusak, salah tanda tangan, atau kedaluwarsa.
 * Pesannya aman ditampilkan kepada klien (401 ProblemDetail).
 */
public class JwtTokenInvalidException extends RuntimeException {

    public JwtTokenInvalidException(String message) {
        super(message);
    }

    public JwtTokenInvalidException(String message, Throwable cause) {
        super(message, cause);
    }
}