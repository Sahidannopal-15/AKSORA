package com.aksora.common.exception;

/** Data yang diminta tidak ditemukan; peta ke HTTP 404. */
public class TidakDitemukanException extends RuntimeException {

    public TidakDitemukanException(String message) {
        super(message);
    }
}