package com.aksora.admin;

import com.aksora.admin.dto.AdminMentorResponse;
import com.aksora.admin.dto.AdminUserResponse;
import com.aksora.admin.dto.SimpanMapelRequest;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mapel.Mapel;
import com.aksora.mapel.MapelRepository;
import com.aksora.mapel.dto.MapelResponse;
import com.aksora.mentor.Mentor;
import com.aksora.mentor.MentorRepository;
import com.aksora.pembayaran.PembayaranRepository;
import com.aksora.user.User;
import com.aksora.user.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Layanan administrasi platform: verifikasi mentor, kelola pengguna, kelola mapel,
 * dan laporan ringkasan platform (F9, R22).
 */
@Service
public class AdminService {

    private final AdminQueryRepository adminQueryRepository;
    private final UserRepository userRepository;
    private final MentorRepository mentorRepository;
    private final MapelRepository mapelRepository;
    private final PembayaranRepository pembayaranRepository;

    public AdminService(
            AdminQueryRepository adminQueryRepository,
            UserRepository userRepository,
            MentorRepository mentorRepository,
            MapelRepository mapelRepository,
            PembayaranRepository pembayaranRepository) {
        this.adminQueryRepository = adminQueryRepository;
        this.userRepository = userRepository;
        this.mentorRepository = mentorRepository;
        this.mapelRepository = mapelRepository;
        this.pembayaranRepository = pembayaranRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminMentorResponse> daftarMentor(Long adminId) {
        muatAdmin(adminId);
        return adminQueryRepository.findDaftarMentor().stream()
                .map(AdminMentorResponse::dari)
                .toList();
    }

    @Transactional
    public AdminMentorResponse verifikasiMentor(Long adminId, Long mentorId) {
        Admin admin = muatAdmin(adminId);
        Mentor mentor = mentorRepository.findWithDaftarMapelById(mentorId)
                .orElseThrow(() -> new TidakDitemukanException("Mentor tidak ditemukan."));
        admin.verifikasiMentor(mentor);
        mentorRepository.save(mentor);
        return AdminMentorResponse.dari(mentor);
    }

    @Transactional
    public AdminMentorResponse cabutVerifikasiMentor(Long adminId, Long mentorId) {
        Admin admin = muatAdmin(adminId);
        Mentor mentor = mentorRepository.findWithDaftarMapelById(mentorId)
                .orElseThrow(() -> new TidakDitemukanException("Mentor tidak ditemukan."));
        admin.cabutVerifikasi(mentor);
        mentorRepository.save(mentor);
        return AdminMentorResponse.dari(mentor);
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> daftarUser(Long adminId) {
        muatAdmin(adminId);
        return adminQueryRepository.findDaftarUser().stream()
                .map(AdminUserResponse::dari)
                .toList();
    }

    @Transactional
    public AdminUserResponse ubahStatusUser(Long adminId, Long targetUserId, boolean aktif) {
        Admin admin = muatAdmin(adminId);
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new TidakDitemukanException("Pengguna tidak ditemukan."));
        admin.ubahStatusUser(target, aktif);
        userRepository.save(target);
        return AdminUserResponse.dari(target);
    }

    @Transactional
    public MapelResponse tambahMapel(Long adminId, SimpanMapelRequest request) {
        muatAdmin(adminId);
        Mapel baru = new Mapel(request.nama(), request.jenjang());
        if (mapelRepository.existsByNamaAndJenjang(baru.getNama(), baru.getJenjang())) {
            throw new AturanBisnisException("Mata pelajaran dengan nama dan jenjang tersebut sudah ada.");
        }
        Mapel tersimpan = mapelRepository.save(baru);
        return MapelResponse.from(tersimpan);
    }

    @Transactional
    public MapelResponse ubahMapel(Long adminId, Long mapelId, SimpanMapelRequest request) {
        muatAdmin(adminId);
        Mapel mapel = mapelRepository.findById(mapelId)
                .orElseThrow(() -> new TidakDitemukanException("Mata pelajaran tidak ditemukan."));

        Mapel kandidat = new Mapel(request.nama(), request.jenjang());
        if (mapel.getJenjang() != kandidat.getJenjang() && sedangDipakai(mapelId)) {
            throw new AturanBisnisException(
                    "Mata pelajaran ini masih dipakai, jadi jenjangnya tidak bisa diubah.");
        }

        mapelRepository.findByNamaAndJenjang(kandidat.getNama(), kandidat.getJenjang())
                .filter(ada -> !ada.getId().equals(mapelId))
                .ifPresent(ada -> {
                    throw new AturanBisnisException(
                            "Mata pelajaran dengan nama dan jenjang tersebut sudah ada.");
                });

        mapel.ubahNama(kandidat.getNama());
        mapel.ubahJenjang(kandidat.getJenjang());
        return MapelResponse.from(mapelRepository.save(mapel));
    }

    @Transactional
    public void hapusMapel(Long adminId, Long mapelId) {
        muatAdmin(adminId);
        Mapel mapel = mapelRepository.findById(mapelId)
                .orElseThrow(() -> new TidakDitemukanException("Mata pelajaran tidak ditemukan."));

        if (sedangDipakai(mapelId)) {
            throw new AturanBisnisException(
                    "Mata pelajaran ini masih dipakai, jadi tidak bisa dihapus.");
        }
        mapelRepository.delete(mapel);
    }

    @Transactional(readOnly = true)
    public LaporanPlatform lihatLaporan(Long adminId) {
        muatAdmin(adminId);
        BigDecimal pendapatan = pembayaranRepository.jumlahPendapatan();
        return new LaporanPlatform(
                adminQueryRepository.hitungTotalSiswa(),
                adminQueryRepository.hitungTotalMentor(),
                adminQueryRepository.hitungMentorMenungguVerifikasi(),
                adminQueryRepository.hitungTotalBooking(),
                adminQueryRepository.hitungBookingSelesai(),
                pendapatan != null ? pendapatan : BigDecimal.ZERO);
    }

    private boolean sedangDipakai(Long mapelId) {
        return adminQueryRepository.existsMentorMengajarMapel(mapelId)
                || adminQueryRepository.existsBookingMemakaiMapel(mapelId);
    }

    private Admin muatAdmin(Long adminId) {
        User user = userRepository.findById(adminId)
                .orElseThrow(() -> new TidakDitemukanException("Admin tidak ditemukan."));
        if (!(user instanceof Admin admin)) {
            throw new DilarangException("Hanya admin yang dapat mengakses fitur ini.");
        }
        return admin;
    }
}
