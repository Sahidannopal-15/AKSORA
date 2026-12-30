package com.aksora.admin;

import com.aksora.admin.dto.AdminMentorResponse;
import com.aksora.admin.dto.AdminUserResponse;
import com.aksora.admin.dto.SimpanMapelRequest;
import com.aksora.admin.dto.UbahStatusUserRequest;
import com.aksora.mapel.dto.MapelResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint administrasi platform: verifikasi mentor, pengguna, mapel, dan laporan (F9, R22). */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Verifikasi mentor, kelola pengguna, kelola mata pelajaran, dan laporan platform")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/mentors")
    @Operation(summary = "Ambil daftar seluruh mentor untuk keperluan verifikasi")
    public List<AdminMentorResponse> daftarMentor(Principal principal) {
        return adminService.daftarMentor(Long.valueOf(principal.getName()));
    }

    @PatchMapping("/mentors/{id}/verifikasi")
    @Operation(summary = "Verifikasi mentor yang profilnya sudah lengkap")
    public AdminMentorResponse verifikasiMentor(Principal principal, @PathVariable Long id) {
        return adminService.verifikasiMentor(Long.valueOf(principal.getName()), id);
    }

    @PatchMapping("/mentors/{id}/cabut-verifikasi")
    @Operation(summary = "Cabut status verifikasi mentor")
    public AdminMentorResponse cabutVerifikasiMentor(Principal principal, @PathVariable Long id) {
        return adminService.cabutVerifikasiMentor(Long.valueOf(principal.getName()), id);
    }

    @GetMapping("/users")
    @Operation(summary = "Ambil daftar seluruh pengguna terdaftar")
    public List<AdminUserResponse> daftarUser(Principal principal) {
        return adminService.daftarUser(Long.valueOf(principal.getName()));
    }

    @PatchMapping("/users/{id}/status")
    @Operation(summary = "Aktifkan atau nonaktifkan pengguna (tidak bisa menonaktifkan diri sendiri)")
    public AdminUserResponse ubahStatusUser(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody UbahStatusUserRequest request) {
        return adminService.ubahStatusUser(Long.valueOf(principal.getName()), id, request.aktif());
    }

    @PostMapping("/mapel")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Tambah mata pelajaran baru")
    public MapelResponse tambahMapel(
            Principal principal,
            @Valid @RequestBody SimpanMapelRequest request) {
        return adminService.tambahMapel(Long.valueOf(principal.getName()), request);
    }

    @PutMapping("/mapel/{id}")
    @Operation(summary = "Ubah mata pelajaran (menolak ubah jenjang bila mapel sudah dipakai)")
    public MapelResponse ubahMapel(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody SimpanMapelRequest request) {
        return adminService.ubahMapel(Long.valueOf(principal.getName()), id, request);
    }

    @DeleteMapping("/mapel/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Hapus mata pelajaran yang belum dipakai mentor maupun booking")
    public void hapusMapel(Principal principal, @PathVariable Long id) {
        adminService.hapusMapel(Long.valueOf(principal.getName()), id);
    }

    @GetMapping("/laporan")
    @Operation(summary = "Lihat ringkasan laporan angka platform")
    public LaporanPlatform lihatLaporan(Principal principal) {
        return adminService.lihatLaporan(Long.valueOf(principal.getName()));
    }
}
