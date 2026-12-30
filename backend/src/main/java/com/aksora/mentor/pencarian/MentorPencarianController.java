package com.aksora.mentor.pencarian;

import java.util.List;

import com.aksora.common.enums.Jenjang;
import com.aksora.mentor.pencarian.dto.MentorDetailResponse;
import com.aksora.mentor.pencarian.dto.MentorRingkasanResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint pencarian dan detail mentor untuk siswa (F3). */
@RestController
@RequestMapping("/api/mentors")
@PreAuthorize("hasRole('SISWA')")
@Tag(name = "Pencarian Mentor", description = "Pencarian mentor terverifikasi berdasarkan mata pelajaran dan jenjang")
public class MentorPencarianController {

    private final MentorPencarianService service;

    public MentorPencarianController(MentorPencarianService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Cari mentor terverifikasi berdasarkan mapel dan jenjang")
    public List<MentorRingkasanResponse> cari(
            @RequestParam(required = false) Long mapelId,
            @RequestParam(required = false) Jenjang jenjang) {
        return service.cari(mapelId, jenjang);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lihat detail mentor terverifikasi")
    public MentorDetailResponse detail(@PathVariable Long id) {
        return service.detail(id);
    }
}
