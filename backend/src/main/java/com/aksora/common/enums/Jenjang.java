package com.aksora.common.enums;

/** Jenjang pendidikan yang dipakai siswa, mapel, dan kelas. */
public enum Jenjang {
    SD,
    SMP,
    SMA,
    UMUM;

    /**
     * Memeriksa kecocokan jenjang: benar bila sama atau salah satunya {@link #UMUM}.
     * Dipakai pada pencarian (R6), booking (R10), dan kelas (R23).
     */
    public boolean cocokDengan(Jenjang lain) {
        if (lain == null) {
            return false;
        }
        return this == lain || this == UMUM || lain == UMUM;
    }
}