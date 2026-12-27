package com.aksora.mapel;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.AturanBisnisException;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Mata pelajaran yang dapat dipilih mentor dan difilter siswa.
 * Contoh entity acuan: konstruktor tanpa argumen protektif untuk JPA,
 * konstruktor publik yang memvalidasi, dan getter/setter eksplisit (tanpa Lombok).
 */
@Entity
@Table(name = "mapel", uniqueConstraints = @UniqueConstraint(
        name = "uk_mapel_nama_jenjang", columnNames = {"nama", "jenjang"}))
public class Mapel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama", nullable = false, length = 120)
    private String nama;

    @Enumerated(EnumType.STRING)
    @Column(name = "jenjang", nullable = false, length = 20)
    private Jenjang jenjang;

    /** Konstruktor tanpa argumen hanya untuk JPA; aplikasi memakai konstruktor publik. */
    protected Mapel() {
    }

    public Mapel(String nama, Jenjang jenjang) {
        this.nama = normalisasiNama(nama);
        this.jenjang = validasiJenjang(jenjang);
    }

    private static String normalisasiNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new AturanBisnisException("Nama mapel tidak boleh kosong.");
        }
        String namaTrim = nama.trim();
        if (namaTrim.length() > 120) {
            throw new AturanBisnisException("Nama mapel maksimal 120 karakter.");
        }
        return namaTrim;
    }

    private static Jenjang validasiJenjang(Jenjang jenjang) {
        if (jenjang == null) {
            throw new AturanBisnisException("Jenjang mapel wajib diisi.");
        }
        return jenjang;
    }

    public Long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public Jenjang getJenjang() {
        return jenjang;
    }

    public void ubahNama(String nama) {
        this.nama = normalisasiNama(nama);
    }

    public void ubahJenjang(Jenjang jenjang) {
        this.jenjang = validasiJenjang(jenjang);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Mapel other)) {
            return false;
        }
        return Objects.equals(getNama(), other.getNama()) && getJenjang() == other.getJenjang();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getNama(), getJenjang());
    }
}