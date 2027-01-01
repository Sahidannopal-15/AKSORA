
package com.aksora.kelas;

import com.aksora.kelas.dto.KelasDto;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class KelasController {

    private final KelasService service;

    public KelasController(KelasService service) {
        this.service = service;
    }

    @Operation(summary = "Melihat daftar kelas milik mentor")
    @PreAuthorize("hasRole('MENTOR')")
    @GetMapping("/mentor/kelas")
    public List<KelasDto.UntukMentor> kelasMentor(Principal principal) {
        return service.kelasMentor(idDari(principal));
    }

    @Operation(summary = "Membuat kelas baru")
    @PreAuthorize("hasRole('MENTOR')")
    @PostMapping("/mentor/kelas")
    @ResponseStatus(HttpStatus.CREATED)
    public KelasDto.UntukMentor buat(
            Principal principal,
            @Valid @RequestBody KelasDto.Buat request) {
        return service.buat(idDari(principal), request);
    }

    @Operation(summary = "Menambahkan siswa ke dalam kelas")
    @PreAuthorize("hasRole('MENTOR')")
    @PostMapping("/mentor/kelas/{id}/siswa")
    public KelasDto.UntukMentor tambahSiswa(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody KelasDto.TambahSiswa request) {
        return service.tambahSiswa(idDari(principal), id, request.email());
    }

    @Operation(summary = "Mengeluarkan siswa dari kelas")
    @PreAuthorize("hasRole('MENTOR')")
    @DeleteMapping("/mentor/kelas/{id}/siswa/{siswaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void keluarkanSiswa(
            Principal principal,
            @PathVariable Long id,
            @PathVariable Long siswaId) {
        service.keluarkanSiswa(idDari(principal), id, siswaId);
    }

    @Operation(summary = "Melihat daftar kelas yang diikuti siswa")
    @PreAuthorize("hasRole('SISWA')")
    @GetMapping("/siswa/kelas")
    public List<KelasDto.UntukSiswa> kelasSiswa(Principal principal) {
        return service.kelasSiswa(idDari(principal));
    }

    private static Long idDari(Principal principal) {
        return Long.valueOf(principal.getName());
    }
}
