package com.aksora.jadwal;

import java.util.List;

import com.aksora.jadwal.dto.JadwalResponse;
import com.aksora.jadwal.dto.TambahJadwalRequest;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class JadwalController {

    private final JadwalService service;

    public JadwalController(JadwalService service) {
        this.service = service;
    }

    @Operation(summary = "Slot yang tersedia milik seorang mentor")
    @PreAuthorize("hasRole('SISWA')")
    @GetMapping("/mentors/{id}/jadwal")
    public List<JadwalResponse> tersedia(@PathVariable Long id) {
        return service.tersedia(id);
    }

    @Operation(summary = "Semua jadwal milik mentor yang masuk")
    @PreAuthorize("hasRole('MENTOR')")
    @GetMapping("/mentor/jadwal")
    public List<JadwalResponse> milikSaya(Authentication auth) {
        return service.milik(Long.valueOf(auth.getName()));
    }

    @Operation(summary = "Tambah slot jadwal")
    @PreAuthorize("hasRole('MENTOR')")
    @PostMapping("/mentor/jadwal")
    @ResponseStatus(HttpStatus.CREATED)
    public JadwalResponse tambah(Authentication auth, @Valid @RequestBody TambahJadwalRequest request) {
        return service.tambah(Long.valueOf(auth.getName()), request);
    }

    @Operation(summary = "Hapus slot yang belum pernah dipesan")
    @PreAuthorize("hasRole('MENTOR')")
    @DeleteMapping("/mentor/jadwal/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void hapus(Authentication auth, @PathVariable Long id) {
        service.hapus(Long.valueOf(auth.getName()), id);
    }
}
