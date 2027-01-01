package com.aksora.kelas;

import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.kelas.dto.KelasDto;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import com.aksora.user.User;
import com.aksora.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class KelasService {

    private final KelasRepository kelasRepository;
    private final UserRepository userRepository;

    public KelasService(KelasRepository kelasRepository, UserRepository userRepository) {
        this.kelasRepository = kelasRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<KelasDto.UntukMentor> kelasMentor(Long mentorId) {
        return kelasRepository.findByMentorIdOrderByNamaAsc(mentorId).stream()
                .map(KelasDto.UntukMentor::dari)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<KelasDto.UntukSiswa> kelasSiswa(Long siswaId) {
        return kelasRepository.findByDaftarSiswaIdOrderByNamaAsc(siswaId).stream()
                .map(KelasDto.UntukSiswa::dari)
                .toList();
    }

    public KelasDto.UntukMentor buat(Long mentorId, KelasDto.Buat request) {
        User user = userRepository.findById(mentorId)
                .orElseThrow(() -> new TidakDitemukanException("Mentor tidak ditemukan."));
        if (!(user instanceof Mentor mentor)) {
            throw new DilarangException("Hanya mentor yang dapat membuat kelas.");
        }
        Kelas kelas = new Kelas(request.nama(), request.jenjang(), mentor);
        return KelasDto.UntukMentor.dari(kelasRepository.save(kelas));
    }

    public KelasDto.UntukMentor tambahSiswa(Long mentorId, Long kelasId, String email) {
        Kelas kelas = milikMentor(mentorId, kelasId);
        User user = userRepository.findByEmail(User.normalisasiEmail(email)).orElse(null);
        if (!(user instanceof Siswa siswa)) {
            throw new TidakDitemukanException("Siswa dengan email tersebut tidak ditemukan.");
        }
        if (!siswa.isAktif()) {
            throw new AturanBisnisException("Akun siswa ini sedang dinonaktifkan.");
        }
        kelas.tambahSiswa(siswa);
        return KelasDto.UntukMentor.dari(kelas);
    }

    public void keluarkanSiswa(Long mentorId, Long kelasId, Long siswaId) {
        Kelas kelas = milikMentor(mentorId, kelasId);
        Siswa siswa = kelas.getDaftarSiswa().stream()
                .filter(s -> s.getId().equals(siswaId))
                .findFirst()
                .orElseThrow(() -> new TidakDitemukanException("Siswa tidak ada di kelas ini."));
        kelas.keluarkanSiswa(siswa);
    }

    /** R23: kelas hanya dikelola mentor pemiliknya. */
    private Kelas milikMentor(Long mentorId, Long kelasId) {
        Kelas kelas = kelasRepository.findById(kelasId)
                .orElseThrow(() -> new TidakDitemukanException("Kelas tidak ditemukan."));
        if (!kelas.getMentor().getId().equals(mentorId)) {
            throw new DilarangException("Kelas ini bukan milik Anda.");
        }
        return kelas;
    }
}