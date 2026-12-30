package com.aksora.mentor.pencarian;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.aksora.admin.Admin;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mapel.Mapel;
import com.aksora.mentor.Mentor;
import com.aksora.mentor.pencarian.dto.MentorDetailResponse;
import com.aksora.mentor.pencarian.dto.MentorRingkasanResponse;
import com.aksora.rating.RatingRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** Test pencarian mentor (F3): R5 (terverifikasi dan aktif) dan R6 (filter mapel dan jenjang). */
class MentorPencarianServiceTest {

    private final MentorPencarianRepository repository = mock(MentorPencarianRepository.class);
    private final MentorPencarianService service = new MentorPencarianService(repository);
    private final Admin admin = new Admin("Admin", "admin@contoh.id", "hash");

    private Mapel mapel(Long id, String nama, Jenjang jenjang) {
        Mapel m = new Mapel(nama, jenjang);
        ReflectionTestUtils.setField(m, "id", id);
        return m;
    }

    private Mentor mentor(Long id, String nama, boolean verifikasi, boolean aktif, Mapel... daftarMapel) {
        Mentor m = new Mentor(nama, "m" + id + "@contoh.id", "hash");
        ReflectionTestUtils.setField(m, "id", id);
        m.ubahProfil("Bio " + nama, new BigDecimal("90000"));
        for (Mapel mapel : daftarMapel) {
            m.tambahMapel(mapel);
        }
        if (verifikasi) {
            m.verifikasi(admin);
        }
        if (!aktif) {
            m.ubahStatusAktif(admin, false);
        }
        return m;
    }

    @Test
    void mentorBelumTerverifikasiAtauNonaktifTidakMuncul() {
        Mapel mathSma = mapel(1L, "Matematika", Jenjang.SMA);
        Mentor sah = mentor(1L, "Rina", true, true, mathSma);
        Mentor belumVerif = mentor(2L, "Budi", false, true, mathSma);
        Mentor nonaktif = mentor(3L, "Sari", true, false, mathSma);

        when(repository.findMentorTerverifikasiDanAktif())
                .thenReturn(List.of(sah, belumVerif, nonaktif));

        List<MentorRingkasanResponse> hasil = service.cari(null, null);

        assertThat(hasil).extracting(MentorRingkasanResponse::id).containsExactly(1L);
        assertThat(hasil.get(0).ratingRataRata()).isNull();
        assertThat(hasil.get(0).jumlahRating()).isZero();
    }

    @Test
    void verifikasiDanCabutVerifikasiMengubahHasilPencarian() {
        Mapel mathSma = mapel(1L, "Matematika", Jenjang.SMA);
        Mentor m = mentor(1L, "Rina", false, true, mathSma);
        when(repository.findMentorTerverifikasiDanAktif()).thenReturn(List.of(m));

        assertThat(service.cari(null, null)).isEmpty();

        m.verifikasi(admin);
        assertThat(service.cari(null, null)).hasSize(1);

        m.cabutVerifikasi(admin);
        assertThat(service.cari(null, null)).isEmpty();
    }

    @Test
    void filterMapelMengembalikanMentorYangMengajarMapelItuDenganSemuaMapelnya() {
        Mapel mathSma = mapel(1L, "Matematika", Jenjang.SMA);
        Mapel fisikaSma = mapel(2L, "Fisika", Jenjang.SMA);
        Mentor m1 = mentor(1L, "Rina", true, true, mathSma, fisikaSma);
        Mentor m2 = mentor(2L, "Dimas", true, true, fisikaSma);

        when(repository.findMentorTerverifikasiDanAktif()).thenReturn(List.of(m1, m2));

        List<MentorRingkasanResponse> hasil = service.cari(1L, null);

        assertThat(hasil).extracting(MentorRingkasanResponse::id).containsExactly(1L);
        assertThat(hasil.get(0).daftarMapel()).hasSize(2);
    }

    @Test
    void filterJenjangMengikutsertakanMapelUmum() {
        Mapel mathSma = mapel(1L, "Matematika", Jenjang.SMA);
        Mapel inggrisUmum = mapel(2L, "Bahasa Inggris", Jenjang.UMUM);
        Mapel ipaSd = mapel(3L, "IPA", Jenjang.SD);
        Mentor mSma = mentor(1L, "Rina", true, true, mathSma);
        Mentor mUmum = mentor(2L, "Dinda", true, true, inggrisUmum);
        Mentor mSd = mentor(3L, "Andi", true, true, ipaSd);

        when(repository.findMentorTerverifikasiDanAktif()).thenReturn(List.of(mSma, mUmum, mSd));

        List<MentorRingkasanResponse> hasil = service.cari(null, Jenjang.SMA);

        assertThat(hasil).extracting(MentorRingkasanResponse::id).containsExactly(1L, 2L);
    }

    @Test
    void filterMapelDanJenjangHarusCocokPadaMapelYangSama() {
        Mapel mathSd = mapel(1L, "Matematika", Jenjang.SD);
        Mapel fisikaSma = mapel(2L, "Fisika", Jenjang.SMA);
        Mentor m = mentor(1L, "Rina", true, true, mathSd, fisikaSma);

        when(repository.findMentorTerverifikasiDanAktif()).thenReturn(List.of(m));

        assertThat(service.cari(1L, Jenjang.SMA)).isEmpty();
        assertThat(service.cari(2L, Jenjang.SMA)).hasSize(1);
    }

    @Test
    void detailMengembalikanMentorTerverifikasiAtau404() {
        Mapel mathSma = mapel(1L, "Matematika", Jenjang.SMA);
        Mentor m = mentor(1L, "Rina", true, true, mathSma);
        when(repository.findDetailTerverifikasiDanAktifById(1L)).thenReturn(Optional.of(m));
        when(repository.findDetailTerverifikasiDanAktifById(99L)).thenReturn(Optional.empty());

        MentorDetailResponse detail = service.detail(1L);
        assertThat(detail.id()).isEqualTo(1L);
        assertThat(detail.nama()).isEqualTo("Rina");
        assertThat(detail.bio()).isEqualTo("Bio Rina");
        assertThat(detail.terverifikasi()).isTrue();
        assertThat(detail.ratingRataRata()).isNull();
        assertThat(detail.jumlahRating()).isZero();

        assertThatThrownBy(() -> service.detail(99L))
                .isInstanceOf(TidakDitemukanException.class);
    }

    @Test
    void pencarianDanDetailMemuatRataRataDanJumlahRatingDariRatingRepository() {
        RatingRepository ratingRepository = mock(RatingRepository.class);
        MentorPencarianService serviceDenganRating =
                new MentorPencarianService(repository, ratingRepository);

        Mapel mathSma = mapel(1L, "Matematika", Jenjang.SMA);
        Mentor m = mentor(1L, "Rina", true, true, mathSma);
        when(repository.findMentorTerverifikasiDanAktif()).thenReturn(List.of(m));
        when(repository.findDetailTerverifikasiDanAktifById(1L)).thenReturn(Optional.of(m));
        when(ratingRepository.rataRataByMentorId(1L)).thenReturn(4.8);
        when(ratingRepository.hitungByMentorId(1L)).thenReturn(31L);

        List<MentorRingkasanResponse> hasil = serviceDenganRating.cari(null, null);
        assertThat(hasil).hasSize(1);
        assertThat(hasil.get(0).ratingRataRata()).isEqualTo(4.8);
        assertThat(hasil.get(0).jumlahRating()).isEqualTo(31);

        MentorDetailResponse detail = serviceDenganRating.detail(1L);
        assertThat(detail.ratingRataRata()).isEqualTo(4.8);
        assertThat(detail.jumlahRating()).isEqualTo(31);
    }
}
