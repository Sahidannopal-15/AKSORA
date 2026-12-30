package com.aksora.rating;

import com.aksora.rating.dto.BuatRatingRequest;
import com.aksora.rating.dto.RatingResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint rating dan ulasan sesi belajar (F8). */
@RestController
@Tag(name = "Rating", description = "Pemberian rating dan ulasan sesi serta daftar ulasan mentor")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping("/api/bookings/{id}/rating")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SISWA')")
    @Operation(summary = "Beri rating (1-5) dan ulasan untuk sesi selesai yang dihadiri siswa")
    public RatingResponse beriRating(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody BuatRatingRequest request) {
        return ratingService.beriRating(Long.valueOf(principal.getName()), id, request);
    }

    @GetMapping("/api/mentors/{id}/rating")
    @Operation(summary = "Ambil daftar ulasan untuk seorang mentor")
    public List<RatingResponse> daftarUlasanMentor(@PathVariable Long id) {
        return ratingService.daftarUlasanMentor(id);
    }
}
