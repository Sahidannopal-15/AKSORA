package com.aksora.mentor;

import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mapel.Mapel;
import com.aksora.mapel.MapelRepository;
import com.aksora.mentor.dto.MentorProfilResponse;
import com.aksora.mentor.dto.UbahProfilMentorRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service tipis untuk profil mentor dan pengelolaan mata pelajaran yang diajarkan (F2). */
@Service
public class MentorProfilService {

    private final MentorRepository mentorRepository;
    private final MapelRepository mapelRepository;

    public MentorProfilService(MentorRepository mentorRepository, MapelRepository mapelRepository) {
        this.mentorRepository = mentorRepository;
        this.mapelRepository = mapelRepository;
    }

    @Transactional(readOnly = true)
    public MentorProfilResponse ambilProfil(Long mentorId) {
        Mentor mentor = muatMentor(mentorId);
        return MentorProfilResponse.from(mentor);
    }

    @Transactional
    public MentorProfilResponse ubahProfil(Long mentorId, UbahProfilMentorRequest request) {
        Mentor mentor = muatMentor(mentorId);
        mentor.ubahProfil(request.bio(), request.tarifPerJam());
        return MentorProfilResponse.from(mentorRepository.save(mentor));
    }

    @Transactional
    public MentorProfilResponse tambahMapel(Long mentorId, Long mapelId) {
        Mentor mentor = muatMentor(mentorId);
        Mapel mapel = muatMapel(mapelId);
        mentor.tambahMapel(mapel);
        return MentorProfilResponse.from(mentorRepository.save(mentor));
    }

    @Transactional
    public MentorProfilResponse hapusMapel(Long mentorId, Long mapelId) {
        Mentor mentor = muatMentor(mentorId);
        Mapel mapel = muatMapel(mapelId);
        mentor.hapusMapel(mapel);
        return MentorProfilResponse.from(mentorRepository.save(mentor));
    }

    private Mentor muatMentor(Long mentorId) {
        return mentorRepository.findWithDaftarMapelById(mentorId)
                .orElseThrow(() -> new TidakDitemukanException("Mentor tidak ditemukan."));
    }

    private Mapel muatMapel(Long mapelId) {
        return mapelRepository.findById(mapelId)
                .orElseThrow(() -> new TidakDitemukanException("Mata pelajaran tidak ditemukan."));
    }
}
