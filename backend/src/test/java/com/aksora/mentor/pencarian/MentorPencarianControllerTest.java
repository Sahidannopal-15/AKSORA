package com.aksora.mentor.pencarian;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.exception.GlobalExceptionHandler;
import com.aksora.common.exception.TidakDitemukanException;
import com.aksora.mentor.pencarian.dto.MapelRingkasanResponse;
import com.aksora.mentor.pencarian.dto.MentorDetailResponse;
import com.aksora.mentor.pencarian.dto.MentorRingkasanResponse;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Test HTTP kontrak endpoint pencarian mentor (F3). */
class MentorPencarianControllerTest {

    private final MentorPencarianService service = mock(MentorPencarianService.class);
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new MentorPencarianController(service))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void getMentorsMeneruskanFilterMapelDanJenjang() throws Exception {
        when(service.cari(3L, Jenjang.SMA)).thenReturn(List.of(
                new MentorRingkasanResponse(
                        1L, "Rina Sari", new BigDecimal("85000"), true, null, 0,
                        List.of(new MapelRingkasanResponse(3L, "Matematika", Jenjang.SMA)))));

        mockMvc.perform(get("/api/mentors").param("mapelId", "3").param("jenjang", "SMA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nama").value("Rina Sari"))
                .andExpect(jsonPath("$[0].terverifikasi").value(true))
                .andExpect(jsonPath("$[0].daftarMapel[0].nama").value("Matematika"));
    }

    @Test
    void getMentorDetailMengembalikan200Atau404() throws Exception {
        when(service.detail(1L)).thenReturn(new MentorDetailResponse(
                1L, "Rina Sari", "Pengajar berpengalaman", new BigDecimal("85000"),
                true, null, 0,
                List.of(new MapelRingkasanResponse(3L, "Matematika", Jenjang.SMA))));
        when(service.detail(99L)).thenThrow(new TidakDitemukanException("Mentor tidak ditemukan."));

        mockMvc.perform(get("/api/mentors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.bio").value("Pengajar berpengalaman"));

        mockMvc.perform(get("/api/mentors/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
