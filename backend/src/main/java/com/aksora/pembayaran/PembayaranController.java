
package com.aksora.pembayaran;

import com.aksora.pembayaran.dto.PembayaranDto;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PembayaranController {

    private final PembayaranService service;

    public PembayaranController(PembayaranService service) {
        this.service = service;
    }

    @PreAuthorize("hasRole('SISWA')")
    @Operation(summary = "Melakukan pembayaran booking")
    @PostMapping("/bookings/{id}/pembayaran")
    public PembayaranDto.Respons bayar(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody PembayaranDto.Buat request
    ) {
        DetailMetode detail = new DetailMetode(
                request.namaPenyedia(),
                request.nomor()
        );

        Pembayaran pembayaran = service.bayar(
                idDari(principal),
                id,
                request.metode(),
                detail
        );

        return keRespons(pembayaran);
    }

    @PreAuthorize("hasRole('SISWA')")
    @Operation(summary = "Melihat pembayaran berdasarkan booking")
    @GetMapping("/bookings/{id}/pembayaran")
    public PembayaranDto.Respons cari(
            Principal principal,
            @PathVariable Long id
    ) {
        Pembayaran pembayaran = service.cariBerdasarkanBooking(
                idDari(principal),
                id
        );

        return keRespons(pembayaran);
    }

    @PreAuthorize("hasRole('SISWA')")
    @Operation(summary = "Melihat daftar pembayaran siswa")
    @GetMapping("/pembayaran")
    public List<PembayaranDto.Respons> daftarPembayaran(
            Principal principal
    ) {
        return service.daftarPembayaranSiswa(idDari(principal))
                .stream()
                .map(PembayaranController::keRespons)
                .toList();
    }

    private static PembayaranDto.Respons keRespons(
            Pembayaran pembayaran
    ) {
        return new PembayaranDto.Respons(
                pembayaran.getId(),
                pembayaran.getBooking().getId(),
                pembayaran.getJumlah(),
                pembayaran.getStatus().name(),
                pembayaran.getMetode() == null
                        ? null
                        : pembayaran.getMetode().name(),
                pembayaran.getTanggalBayar()
        );
    }

    private static Long idDari(Principal principal) {
        return Long.valueOf(principal.getName());
    }
}
