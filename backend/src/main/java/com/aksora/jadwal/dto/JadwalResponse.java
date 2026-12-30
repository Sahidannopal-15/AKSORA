package com.aksora.jadwal.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.aksora.common.enums.StatusJadwal;
import com.aksora.jadwal.Jadwal;

/** {@code lewat}: slot yang tidak pernah dipesan dan waktunya sudah berlalu. */
public record JadwalResponse(Long id, LocalDate tanggal, LocalTime jamMulai, LocalTime jamSelesai,
                             long durasiMenit, StatusJadwal status, boolean lewat) {

    public static JadwalResponse from(Jadwal j) {
        return new JadwalResponse(j.getId(), j.getTanggal(), j.getJamMulai(), j.getJamSelesai(),
                j.hitungDurasiMenit(), j.getStatus(),
                j.getStatus() == StatusJadwal.TERSEDIA && !j.isTersedia());
    }
}
