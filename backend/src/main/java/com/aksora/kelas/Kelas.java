package com.aksora.kelas;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "kelas")
public class Kelas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nama;

    @Enumerated(EnumType.STRING)
    private Jenjang jenjang;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mentor_id")
    private Mentor mentor;

    // Agregasi: siswa tetap ada walau kelas dihapus, jadi tanpa cascade.
    @ManyToMany
    @JoinTable(name = "kelas_siswa",
            joinColumns = @JoinColumn(name = "kelas_id"),
            inverseJoinColumns = @JoinColumn(name = "siswa_id"))
    private Set<Siswa> daftarSiswa = new LinkedHashSet<>();

    protected Kelas() {
    }

    public Kelas(String nama, Jenjang jenjang, Mentor mentor) {
        if (nama == null || nama.isBlank() || nama.strip().length() > 120) {
            throw new AturanBisnisException("Nama kelas wajib diisi, maksimal 120 karakter.");
        }
        if (jenjang == null) {
            throw new AturanBisnisException("Jenjang kelas wajib diisi.");
        }
        if (mentor == null) {
            throw new AturanBisnisException("Kelas harus punya mentor.");
        }
        this.nama = nama.strip();
        this.jenjang = jenjang;
        this.mentor = mentor;
    }

    public void tambahSiswa(Siswa siswa) {
        if (siswa == null) {
            throw new AturanBisnisException("Siswa wajib diisi.");
        }
        if (!jenjang.cocokDengan(siswa.getJenjang())) {
            throw new AturanBisnisException("Jenjang siswa tidak cocok dengan kelas.");
        }
        boolean sudahAda = daftarSiswa.stream().anyMatch(ada ->
                ada == siswa || (ada.getId() != null && ada.getId().equals(siswa.getId())));
        if (sudahAda) {
            throw new AturanBisnisException("Siswa sudah terdaftar di kelas ini.");
        }
        daftarSiswa.add(siswa);
    }

    public void keluarkanSiswa(Siswa siswa) {
        if (!daftarSiswa.remove(siswa)) {
            throw new AturanBisnisException("Siswa tidak terdaftar di kelas ini.");
        }
    }

    public List<Siswa> getDaftarSiswa() {
        return List.copyOf(daftarSiswa);
    }

    public Long getId() { return id; }
    public String getNama() { return nama; }
    public Jenjang getJenjang() { return jenjang; }
    public Mentor getMentor() { return mentor; }
}