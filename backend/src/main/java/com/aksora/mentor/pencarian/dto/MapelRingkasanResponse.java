package com.aksora.mentor.pencarian.dto;

import com.aksora.common.enums.Jenjang;

/**
 * Satu mapel beserta jenjangnya pada hasil pencarian mentor.
 *
 * Nama field mengikuti {@code src/api/mock/pencarianMock.js}: id, nama, jenjang.
 */
public record MapelRingkasanResponse(Long id, String nama, Jenjang jenjang) {
}