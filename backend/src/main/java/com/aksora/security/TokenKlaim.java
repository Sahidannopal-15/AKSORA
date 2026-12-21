package com.aksora.security;

import com.aksora.common.enums.Role;

/**
 * Klaim yang dibaca dari token akses: subjek (id user) dan peran.
 *
 * @param subject id user, tersimpan di klaim {@code sub}
 * @param role    peran user, tersimpan di klaim {@code role}
 */
public record TokenKlaim(String subject, Role role) {
}