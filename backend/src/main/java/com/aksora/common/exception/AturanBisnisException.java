package com.aksora.common.exception;

/** Aturan bisnis dilanggar; peta ke HTTP 422. */
public class AturanBisnisException extends RuntimeException {

    public AturanBisnisException(String message) {
        super(message);
    }
}