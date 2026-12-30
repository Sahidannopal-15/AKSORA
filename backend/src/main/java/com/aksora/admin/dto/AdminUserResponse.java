package com.aksora.admin.dto;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.Role;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import com.aksora.user.User;

/** Respons data pengguna pada halaman kelola pengguna admin (F9). Tidak pernah memuat passwordHash. */
public record AdminUserResponse(
        Long id,
        String nama,
        String email,
        Role role,
        boolean aktif,
        Jenjang jenjang,
        Boolean terverifikasi) {

    public static AdminUserResponse dari(User user) {
        Jenjang jenjang = user instanceof Siswa siswa ? siswa.getJenjang() : null;
        Boolean terverifikasi = user instanceof Mentor mentor ? mentor.isTerverifikasi() : null;
        return new AdminUserResponse(
                user.getId(),
                user.getNama(),
                user.getEmail(),
                user.getRole(),
                user.isAktif(),
                jenjang,
                terverifikasi);
    }
}
