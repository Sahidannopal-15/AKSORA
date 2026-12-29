package com.aksora.mentor;

import com.aksora.mentor.dto.MentorProfilResponse;
import com.aksora.mentor.dto.UbahProfilMentorRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint profil mentor dan mata pelajaran yang diajarkan (F2, T2.6). */
@RestController
@RequestMapping("/api/mentor")
@PreAuthorize("hasRole('MENTOR')")
@Tag(name = "Profil Mentor", description = "Pengelolaan bio, tarif per jam, dan mata pelajaran mentor")
public class MentorProfilController {

    private final MentorProfilService mentorProfilService;

    public MentorProfilController(MentorProfilService mentorProfilService) {
        this.mentorProfilService = mentorProfilService;
    }

    @GetMapping("/profil")
    @Operation(summary = "Ambil profil mentor yang sedang login")
    public MentorProfilResponse ambilProfil(Principal principal) {
        return mentorProfilService.ambilProfil(Long.valueOf(principal.getName()));
    }

    @PutMapping("/profil")
    @Operation(summary = "Ubah bio dan tarif per jam mentor")
    public MentorProfilResponse ubahProfil(
            Principal principal,
            @Valid @RequestBody UbahProfilMentorRequest request) {
        return mentorProfilService.ubahProfil(Long.valueOf(principal.getName()), request);
    }

    @PostMapping("/mapel/{mapelId}")
    @Operation(summary = "Tambahkan mata pelajaran yang diajarkan mentor")
    public MentorProfilResponse tambahMapel(
            Principal principal,
            @PathVariable Long mapelId) {
        return mentorProfilService.tambahMapel(Long.valueOf(principal.getName()), mapelId);
    }

    @DeleteMapping("/mapel/{mapelId}")
    @Operation(summary = "Hapus mata pelajaran dari profil mentor")
    public MentorProfilResponse hapusMapel(
            Principal principal,
            @PathVariable Long mapelId) {
        return mentorProfilService.hapusMapel(Long.valueOf(principal.getName()), mapelId);
    }
}
