package com.aksora.common.exception;

/** Pelaku request bukan pemilik atau bukan peran yang berhak; peta ke HTTP 403. */
public class DilarangException extends RuntimeException {

    public DilarangException(String message) {
        super(message);
    }
}