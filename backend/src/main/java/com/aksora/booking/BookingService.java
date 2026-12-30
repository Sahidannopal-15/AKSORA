package com.aksora.booking;

import java.util.List;

import com.aksora.booking.dto.BookingResponse;
import com.aksora.booking.dto.BuatBookingRequest;
import com.aksora.booking.dto.CatatAbsensiRequest;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.jadwal.Jadwal;
import com.aksora.jadwal.JadwalRepository;
import com.aksora.mapel.Mapel;
import com.aksora.mapel.MapelRepository;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import com.aksora.user.User;
import com.aksora.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orkestrasi fitur booking (F5): memuat entity, memanggil method pintu masuk
 * pada {@link Siswa} atau {@link Mentor}, lalu menyimpan perubahan.
 */
@Service
@Transactional
public class BookingService {

    private static final List<StatusBooking> STATUS_AKTIF_SISWA =
            List.of(StatusBooking.MENUNGGU, StatusBooking.DIKONFIRMASI);

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final JadwalRepository jadwalRepository;
    private final MapelRepository mapelRepository;

    public BookingService(
            BookingRepository bookingRepository,
            UserRepository userRepository,
            JadwalRepository jadwalRepository,
            MapelRepository mapelRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.jadwalRepository = jadwalRepository;
        this.mapelRepository = mapelRepository;
    }

    /** Membuat booking baru oleh siswa (R10, R13). */
    public BookingResponse buat(Long siswaId, BuatBookingRequest request) {
        Siswa siswa = cariSiswa(siswaId);
        Jadwal jadwal = jadwalRepository.findById(request.jadwalId())
                .orElseThrow(() -> new TidakDitemukanException("Jadwal tidak ditemukan."));
        Mapel mapel = mapelRepository.findById(request.mapelId())
                .orElseThrow(() -> new TidakDitemukanException("Mata pelajaran tidak ditemukan."));
        List<Booking> bookingAktif =
                bookingRepository.findBySiswaIdAndStatusIn(siswaId, STATUS_AKTIF_SISWA);

        Booking booking = siswa.buatBooking(jadwal, mapel, bookingAktif);
        return BookingResponse.dari(bookingRepository.saveAndFlush(booking));
    }

    /** Daftar booking sesuai peran pemanggil: siswa miliknya, mentor pada jadwalnya. */
    @Transactional(readOnly = true)
    public List<BookingResponse> daftarUntukUser(Long userId) {
        User user = cariUser(userId);
        List<Booking> hasil;
        if (user instanceof Siswa) {
            hasil = bookingRepository.findBySiswaIdOrderByDibuatPadaDesc(userId);
        } else if (user instanceof Mentor) {
            hasil = bookingRepository.findByJadwalMentorIdOrderByDibuatPadaDesc(userId);
        } else {
            throw new DilarangException("Booking hanya dapat dilihat oleh siswa atau mentor.");
        }
        return hasil.stream().map(BookingResponse::dari).toList();
    }

    /** Detail satu booking, hanya dapat diakses siswa atau mentor terkait. */
    @Transactional(readOnly = true)
    public BookingResponse detail(Long userId, Long bookingId) {
        User user = cariUser(userId);
        Booking booking = cariBookingDetail(bookingId);
        if (!pihakTerkait(user, booking)) {
            throw new DilarangException("Booking ini bukan milik kamu.");
        }
        return BookingResponse.dari(booking);
    }

    /** Konfirmasi permintaan booking oleh mentor pemilik jadwal (R11). */
    public BookingResponse konfirmasi(Long mentorId, Long bookingId) {
        Mentor mentor = cariMentor(mentorId);
        Booking booking = cariBookingDetail(bookingId);
        mentor.konfirmasiBooking(booking);
        return BookingResponse.dari(bookingRepository.saveAndFlush(booking));
    }

    /** Penolakan permintaan booking oleh mentor pemilik jadwal (R11). */
    public BookingResponse tolak(Long mentorId, Long bookingId) {
        Mentor mentor = cariMentor(mentorId);
        Booking booking = cariBookingDetail(bookingId);
        mentor.tolakBooking(booking);
        return BookingResponse.dari(bookingRepository.saveAndFlush(booking));
    }

    /** Menyimpan catatan absensi oleh mentor pemilik jadwal (R19). */
    public BookingResponse catatAbsensi(Long mentorId, Long bookingId, CatatAbsensiRequest request) {
        Mentor mentor = cariMentor(mentorId);
        Booking booking = cariBookingDetail(bookingId);
        mentor.catatAbsensi(booking, request.status(), request.catatan());
        return BookingResponse.dari(bookingRepository.saveAndFlush(booking));
    }

    /** Pembatalan booking oleh siswa pemilik selama belum lunas (R12). */
    public BookingResponse batalkan(Long siswaId, Long bookingId) {
        Siswa siswa = cariSiswa(siswaId);
        Booking booking = cariBookingDetail(bookingId);
        siswa.batalkanBooking(booking);
        return BookingResponse.dari(bookingRepository.saveAndFlush(booking));
    }

    private User cariUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new TidakDitemukanException("Akun tidak ditemukan."));
    }

    private Siswa cariSiswa(Long userId) {
        User user = cariUser(userId);
        if (!(user instanceof Siswa siswa)) {
            throw new DilarangException("Aksi ini hanya dapat dilakukan oleh siswa.");
        }
        return siswa;
    }

    private Mentor cariMentor(Long userId) {
        User user = cariUser(userId);
        if (!(user instanceof Mentor mentor)) {
            throw new DilarangException("Aksi ini hanya dapat dilakukan oleh mentor.");
        }
        return mentor;
    }

    private Booking cariBookingDetail(Long bookingId) {
        return bookingRepository.findDetailById(bookingId)
                .orElseThrow(() -> new TidakDitemukanException("Booking tidak ditemukan."));
    }

    private static boolean pihakTerkait(User user, Booking booking) {
        if (booking.dimilikiOleh(user)) {
            return true;
        }
        if (user instanceof Mentor mentor
                && booking.getJadwal() != null
                && booking.getJadwal().getMentor() != null) {
            Long pemilikId = booking.getJadwal().getMentor().getId();
            return mentor.getId() != null && mentor.getId().equals(pemilikId);
        }
        return false;
    }
}
