package com.aksora.rating;

import com.aksora.booking.Booking;
import com.aksora.booking.BookingRepository;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.DilarangException;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mentor.MentorRepository;
import com.aksora.rating.dto.BuatRatingRequest;
import com.aksora.rating.dto.RatingResponse;
import com.aksora.user.Siswa;
import com.aksora.user.User;
import com.aksora.user.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orkestrasi pemberian rating oleh siswa dan pembacaan daftar ulasan mentor (F8).
 */
@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final MentorRepository mentorRepository;

    public RatingService(
            RatingRepository ratingRepository,
            BookingRepository bookingRepository,
            UserRepository userRepository,
            MentorRepository mentorRepository) {
        this.ratingRepository = ratingRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.mentorRepository = mentorRepository;
    }

    /** Memberi rating dan ulasan pada booking milik siswa yang sudah selesai dan hadir (R20). */
    @Transactional
    public RatingResponse beriRating(Long userId, Long bookingId, BuatRatingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new TidakDitemukanException("Pengguna tidak ditemukan."));
        if (!(user instanceof Siswa siswa)) {
            throw new DilarangException("Hanya siswa yang dapat memberi ulasan.");
        }

        Booking booking = bookingRepository.findDetailById(bookingId)
                .orElseThrow(() -> new TidakDitemukanException("Booking tidak ditemukan."));

        if (ratingRepository.existsByBookingId(bookingId)) {
            throw new AturanBisnisException("Ulasan untuk sesi ini sudah pernah dikirim.");
        }

        Rating rating = siswa.beriRating(booking, request.skor(), request.ulasan());
        Rating tersimpan = ratingRepository.save(rating);
        return RatingResponse.dari(tersimpan);
    }

    /** Mengambil daftar seluruh ulasan milik seorang mentor, diurutkan dari yang terbaru. */
    @Transactional(readOnly = true)
    public List<RatingResponse> daftarUlasanMentor(Long mentorId) {
        if (!mentorRepository.existsById(mentorId)) {
            throw new TidakDitemukanException("Mentor tidak ditemukan.");
        }
        return ratingRepository.findDaftarUlasanByMentorId(mentorId).stream()
                .map(RatingResponse::dari)
                .toList();
    }
}
