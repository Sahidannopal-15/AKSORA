package com.aksora.kelas;

import com.aksora.kelas.dto.KelasDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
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

    @GetMapping("/mentor/kelas")
    public List<KelasDto.UntukMentor> kelasMentor(Principal principal) {
        return service.kelasMentor(idDari(principal));
    }

    @PostMapping("/mentor/kelas")
    @ResponseStatus(HttpStatus.CREATED)
    public KelasDto.UntukMentor buat(Principal principal, @Valid @RequestBody KelasDto.Buat request) {
        return service.buat(idDari(principal), request);
    }

    @PostMapping("/mentor/kelas/{id}/siswa")
    public KelasDto.UntukMentor tambahSiswa(Principal principal, @PathVariable Long id,
                                            @Valid @RequestBody KelasDto.TambahSiswa request) {
        return service.tambahSiswa(idDari(principal), id, request.email());
    }

    @DeleteMapping("/mentor/kelas/{id}/siswa/{siswaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void keluarkanSiswa(Principal principal, @PathVariable Long id, @PathVariable Long siswaId) {
        service.keluarkanSiswa(idDari(principal), id, siswaId);
    }

    @GetMapping("/siswa/kelas")
    public List<KelasDto.UntukSiswa> kelasSiswa(Principal principal) {
        return service.kelasSiswa(idDari(principal));
    }

    private static Long idDari(Principal principal) {
        return Long.valueOf(principal.getName());
    }
}