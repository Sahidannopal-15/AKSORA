package com.aksora.security;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller tiruan untuk menguji aturan path per peran; hanya ada di test
 * dan tidak pernah ikut build produksi. Memakai {@link TestComponent} agar
 * tidak ikut ter-scan oleh {@code AksoraApplicationTests}.
 */
@TestComponent
@RestController
public class TestSecurityController {

    @GetMapping("/api/auth/publik")
    public String publik() {
        return "publik";
    }

    @GetMapping("/api/admin/tes")
    public String admin() {
        return "admin";
    }

    @GetMapping("/api/mentor/tes")
    public String mentor() {
        return "mentor";
    }

    @GetMapping("/api/siswa/tes")
    public String siswa() {
        return "siswa";
    }

    @GetMapping("/api/tes/terlogin")
    public String terlogin() {
        return "terlogin";
    }

    @GetMapping("/api/mapel")
    public String daftarMapel() {
        return "mapel";
    }

    @org.springframework.web.bind.annotation.PostMapping("/api/mapel")
    public String tambahMapel() {
        return "mapel-ditambah";
    }
}