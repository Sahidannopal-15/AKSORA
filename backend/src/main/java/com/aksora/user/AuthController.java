package com.aksora.user;

import com.aksora.user.dto.AuthDto;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @Operation(summary = "Daftar sebagai siswa atau mentor")
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDto.Me daftar(@Valid @RequestBody AuthDto.Register request) {
        return service.daftar(request);
    }

    @Operation(summary = "Masuk dan dapatkan token")
    @PostMapping("/auth/login")
    public AuthDto.Token masuk(@Valid @RequestBody AuthDto.Login request) {
        return service.masuk(request);
    }

    @Operation(summary = "Data akun dan menu")
    @GetMapping("/me")
    public AuthDto.Me saya(Principal principal) {
        return service.saya(Long.valueOf(principal.getName()));
    }

    @Operation(summary = "Ubah nama")
    @PutMapping("/me")
    public AuthDto.Me ubahProfil(Principal principal, @Valid @RequestBody AuthDto.Profil request) {
        return service.ubahProfil(Long.valueOf(principal.getName()), request);
    }

    @Operation(summary = "Ubah password")
    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ubahPassword(Principal principal, @Valid @RequestBody AuthDto.GantiPassword request) {
        service.ubahPassword(Long.valueOf(principal.getName()), request);
    }
}
