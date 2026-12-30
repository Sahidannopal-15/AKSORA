package com.aksora.mentor.pencarian;

import java.util.Comparator;
import java.util.List;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.mentor.pencarian.dto.MapelRingkasanResponse;
import com.aksora.mentor.pencarian.dto.MentorDetailResponse;
import com.aksora.mentor.pencarian.dto.MentorRingkasanResponse;
import com.aksora.rating.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Layanan pencarian mentor untuk siswa (F3): hanya menampilkan mentor yang
 * terverifikasi dan aktif (R5), serta memfilter berdasarkan mapel dan jenjang
 * menggunakan {@link Jenjang#cocokDengan(Jenjang)} (R6).
 *
 * <p>Rating rata-rata dan jumlah ulasan masih bernilai {@code null} / {@code 0}
 * sampai {@code RatingRepository} (F8, Ilyas) tersedia di {@code main}.</p>
 */
@Service
@Transactional(readOnly = true)
public class MentorPencarianService {

    private final MentorPencarianRepository repository;
    private final RatingRepository ratingRepository;

    public MentorPencarianService(MentorPencarianRepository repository) {
        this(repository, null);
    }

    @Autowired
    public MentorPencarianService(
            MentorPencarianRepository repository,
            RatingRepository ratingRepository) {
        this.repository = repository;
        this.ratingRepository = ratingRepository;
    }

    /** Mencari mentor terverifikasi dan aktif sesuai filter mapel dan/atau jenjang (R5, R6). */
    public List<MentorRingkasanResponse> cari(Long mapelId, Jenjang jenjang) {
        return repository.findMentorTerverifikasiDanAktif().stream()
                .filter(mentor -> mentor.isTerverifikasi() && mentor.isAktif())
                .filter(mentor -> cocokFilter(mentor, mapelId, jenjang))
                .map(this::keRingkasan)
                .toList();
    }

    /** Mengambil detail mentor terverifikasi dan aktif berdasarkan id (R5). */
    public MentorDetailResponse detail(Long id) {
        Mentor mentor = repository.findDetailTerverifikasiDanAktifById(id)
                .filter(m -> m.isTerverifikasi() && m.isAktif())
                .orElseThrow(() -> new TidakDitemukanException("Mentor tidak ditemukan."));
        return keDetail(mentor);
    }

    private static boolean cocokFilter(Mentor mentor, Long mapelId, Jenjang jenjang) {
        if (mapelId == null && jenjang == null) {
            return true;
        }
        return mentor.getDaftarMapel().stream()
                .anyMatch(mapel -> cocokMapel(mapel, mapelId, jenjang));
    }

    private static boolean cocokMapel(Mapel mapel, Long mapelId, Jenjang jenjang) {
        boolean cocokId = mapelId == null || mapelId.equals(mapel.getId());
        boolean cocokJenjang = jenjang == null || mapel.getJenjang().cocokDengan(jenjang);
        return cocokId && cocokJenjang;
    }

    private MentorRingkasanResponse keRingkasan(Mentor mentor) {
        Double rataRata = ambilRataRata(mentor.getId());
        int jumlah = ambilJumlahRating(mentor.getId());
        return new MentorRingkasanResponse(
                mentor.getId(),
                mentor.getNama(),
                mentor.getTarifPerJam(),
                mentor.isTerverifikasi(),
                rataRata,
                jumlah,
                petakanMapel(mentor));
    }

    private MentorDetailResponse keDetail(Mentor mentor) {
        Double rataRata = ambilRataRata(mentor.getId());
        int jumlah = ambilJumlahRating(mentor.getId());
        return new MentorDetailResponse(
                mentor.getId(),
                mentor.getNama(),
                mentor.getBio(),
                mentor.getTarifPerJam(),
                mentor.isTerverifikasi(),
                rataRata,
                jumlah,
                petakanMapel(mentor));
    }

    private Double ambilRataRata(Long mentorId) {
        if (ratingRepository == null || mentorId == null) {
            return null;
        }
        return ratingRepository.rataRataByMentorId(mentorId);
    }

    private int ambilJumlahRating(Long mentorId) {
        if (ratingRepository == null || mentorId == null) {
            return 0;
        }
        return Math.toIntExact(ratingRepository.hitungByMentorId(mentorId));
    }

    private static List<MapelRingkasanResponse> petakanMapel(Mentor mentor) {
        return mentor.getDaftarMapel().stream()
                .sorted(Comparator.comparing(Mapel::getNama)
                        .thenComparing(mapel -> mapel.getJenjang().name()))
                .map(mapel -> new MapelRingkasanResponse(
                        mapel.getId(),
                        mapel.getNama(),
                        mapel.getJenjang()))
                .toList();
    }
}
