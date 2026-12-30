package com.aksora.booking;

import java.security.Principal;
import java.util.List;

import com.aksora.booking.dto.BookingResponse;
import com.aksora.booking.dto.BuatBookingRequest;
import com.aksora.booking.dto.CatatAbsensiRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoint pemesanan sesi, riwayat, konfirmasi/tolak, pembatalan, dan absensi mentor (F5/F7). */
@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Booking", description = "Pemesanan sesi, daftar booking, konfirmasi/tolak mentor, pembatalan siswa, dan absensi mentor")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SISWA')")
    @Operation(summary = "Buat booking sesi baru oleh siswa")
    public BookingResponse buat(
            Principal principal,
            @Valid @RequestBody BuatBookingRequest request) {
        return bookingService.buat(Long.valueOf(principal.getName()), request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SISWA', 'MENTOR')")
    @Operation(summary = "Daftar booking milik siswa atau permintaan pada jadwal mentor")
    public List<BookingResponse> daftar(Principal principal) {
        return bookingService.daftarUntukUser(Long.valueOf(principal.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SISWA', 'MENTOR')")
    @Operation(summary = "Ambil detail satu booking bagi pihak terkait")
    public BookingResponse detail(Principal principal, @PathVariable Long id) {
        return bookingService.detail(Long.valueOf(principal.getName()), id);
    }

    @PostMapping("/{id}/absensi")
    @PreAuthorize("hasRole('MENTOR')")
    @Operation(summary = "Catat absensi booking oleh mentor pemilik jadwal")
    public BookingResponse catatAbsensi(
            Principal principal,
            @PathVariable Long id,
            @Valid @RequestBody CatatAbsensiRequest request) {
        return bookingService.catatAbsensi(Long.valueOf(principal.getName()), id, request);
    }

    @PatchMapping("/{id}/konfirmasi")
    @PreAuthorize("hasRole('MENTOR')")
    @Operation(summary = "Konfirmasi permintaan booking oleh mentor pemilik jadwal")
    public BookingResponse konfirmasi(Principal principal, @PathVariable Long id) {
        return bookingService.konfirmasi(Long.valueOf(principal.getName()), id);
    }

    @PatchMapping("/{id}/tolak")
    @PreAuthorize("hasRole('MENTOR')")
    @Operation(summary = "Tolak permintaan booking oleh mentor pemilik jadwal")
    public BookingResponse tolak(Principal principal, @PathVariable Long id) {
        return bookingService.tolak(Long.valueOf(principal.getName()), id);
    }

    @PatchMapping("/{id}/batal")
    @PreAuthorize("hasRole('SISWA')")
    @Operation(summary = "Batalkan booking oleh siswa selama belum lunas")
    public BookingResponse batalkan(Principal principal, @PathVariable Long id) {
        return bookingService.batalkan(Long.valueOf(principal.getName()), id);
    }
}
