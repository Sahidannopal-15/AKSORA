package com.aksora.jadwal;

import java.util.List;

import com.aksora.booking.BookingRepository;
import com.aksora.common.enums.StatusJadwal;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.jadwal.dto.JadwalResponse;
import com.aksora.jadwal.dto.TambahJadwalRequest;
import com.aksora.mentor.Mentor;
import com.aksora.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Transaksi dan hak akses untuk jadwal (F4); aturan slot ada di {@link Jadwal}. */
@Service
public class JadwalService {

    private final JadwalRepository jadwalRepository;
    private final UserRepository users;
    private final BookingRepository bookingRepository;

    public JadwalService(JadwalRepository jadwalRepository, UserRepository users,
                         BookingRepository bookingRepository) {
        this.jadwalRepository = jadwalRepository;
        this.users = users;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<JadwalResponse> milik(Long mentorId) {
        return jadwalRepository.findByMentorIdOrderByTanggalAscJamMulaiAsc(mentorId).stream()
                .map(j -> JadwalResponse.from(j, bookingRepository.existsByJadwalId(j.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JadwalResponse> tersedia(Long mentorId) {
        Mentor m = mentor(mentorId);
        if (!m.isTerverifikasi() || !m.isAktif()) {
            throw new TidakDitemukanException("Mentor tidak ditemukan.");
        }
        return jadwalRepository.findByMentorIdOrderByTanggalAscJamMulaiAsc(mentorId).stream()
                .filter(Jadwal::isTersedia)
                .map(JadwalResponse::from)
                .toList();
    }

    /** Lewat {@code Mentor.tambahJadwal} agar R3 dan R8 selalu diperiksa. */
    @Transactional
    public JadwalResponse tambah(Long mentorId, TambahJadwalRequest request) {
        Jadwal jadwal = mentor(mentorId)
                .tambahJadwal(request.tanggal(), request.jamMulai(), request.jamSelesai());
        return JadwalResponse.from(jadwalRepository.save(jadwal));
    }

    @Transactional
    public void hapus(Long mentorId, Long jadwalId) {
        Jadwal jadwal = jadwalRepository.findById(jadwalId)
                .orElseThrow(() -> new TidakDitemukanException("Jadwal tidak ditemukan."));
        if (!mentorId.equals(jadwal.getMentor().getId())) {
            throw new DilarangException("Jadwal ini bukan milikmu.");
        }
        if (jadwal.getStatus() != StatusJadwal.TERSEDIA || bookingRepository.existsByJadwalId(jadwalId)) {
            throw new AturanBisnisException("Jadwal ini pernah dipesan, jadi tidak bisa dihapus.");
        }
        jadwalRepository.delete(jadwal);
    }

    private Mentor mentor(Long id) {
        return users.findById(id)
                .filter(Mentor.class::isInstance)
                .map(Mentor.class::cast)
                .orElseThrow(() -> new TidakDitemukanException("Mentor tidak ditemukan."));
    }
}
