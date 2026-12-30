package com.aksora.rating;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.GlobalExceptionHandler;
import com.aksora.rating.dto.BuatRatingRequest;
import com.aksora.rating.dto.RatingResponse;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Test HTTP kontrak endpoint RatingController (F8). */
class RatingControllerTest {

    private final RatingService ratingService = mock(RatingService.class);
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new RatingController(ratingService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    private final Principal siswa = () -> "1";

    private RatingResponse contoh() {
        return new RatingResponse(
                12L,
                101L,
                5,
                "Penjelasannya runtut.",
                "Budi",
                "Matematika",
                Jenjang.SMA,
                LocalDateTime.of(2026, 12, 3, 16, 0));
    }

    @Test
    void postRatingValidMengembalikan201() throws Exception {
        when(ratingService.beriRating(eq(1L), eq(101L), any(BuatRatingRequest.class)))
                .thenReturn(contoh());

        mockMvc.perform(post("/api/bookings/101/rating")
                        .principal(siswa)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"skor\":5,\"ulasan\":\"Penjelasannya runtut.\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.skor").value(5))
                .andExpect(jsonPath("$.siswaNama").value("Budi"));
    }

    @Test
    void postRatingSkorDiLuarRentangMengembalikan400() throws Exception {
        mockMvc.perform(post("/api/bookings/101/rating")
                        .principal(siswa)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"skor\":6,\"ulasan\":\"Terlalu tinggi\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getDaftarUlasanMentorMengembalikan200() throws Exception {
        when(ratingService.daftarUlasanMentor(10L)).thenReturn(List.of(contoh()));

        mockMvc.perform(get("/api/mentors/10/rating"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].skor").value(5))
                .andExpect(jsonPath("$[0].ulasan").value("Penjelasannya runtut."));
    }
}
