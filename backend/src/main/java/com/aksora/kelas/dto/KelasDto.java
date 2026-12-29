package com.aksora.kelas.dto;

import com.aksora.common.enums.Jenjang;
import com.aksora.kelas.Kelas;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class KelasDto {

    private KelasDto() {
    }

    public record Buat(@NotBlank @Size(max = 120) String nama, @NotNull Jenjang jenjang) {
    }

    public record TambahSiswa(@NotBlank @Email String email) {
    }

    public record Anggota(Long id, String nama, String email) {
    }

    /** Tampilan mentor pemilik: lengkap dengan anggota. */
    public record UntukMentor(Long id, String nama, Jenjang jenjang, List<Anggota> siswa) {
        public static UntukMentor dari(Kelas k) {
            return new UntukMentor(k.getId(), k.getNama(), k.getJenjang(),
                    k.getDaftarSiswa().stream()
                            .map(s -> new Anggota(s.getId(), s.getNama(), s.getEmail()))
                            .toList());
        }
    }

    /** Tampilan siswa: tanpa data siswa lain. */
    public record UntukSiswa(Long id, String nama, Jenjang jenjang, String namaMentor) {
        public static UntukSiswa dari(Kelas k) {
            return new UntukSiswa(k.getId(), k.getNama(), k.getJenjang(), k.getMentor().getNama());
        }
    }
}