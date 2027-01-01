package com.aksora.booking;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.aksora.booking.dto.BookingResponse;
import com.aksora.booking.dto.BuatBookingRequest;
import com.aksora.booking.dto.CatatAbsensiRequest;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.StatusBooking;
import com.aksora.common.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Test HTTP kontrak endpoint BookingController (F5) termasuk 409 Conflict (R13). */
class BookingControllerTest {

    private final BookingService service = mock(BookingService.class);
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new BookingController(service))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    private final Principal siswa = () -> "1";
    private final Principal mentor = () -> "2";

    private BookingResponse contoh(StatusBooking status) {
        return new BookingResponse(
                101L,
                status,
                new BigDecimal("150000"),
                new BookingResponse.MapelRingkasan(3L, "Matematika", Jenjang.SMA),
                new BookingResponse.UserRingkasan(2L, "Rina Sari"),
                new BookingResponse.UserRingkasan(1L, "Budi"),
                new BookingResponse.JadwalRingkasan(10L, LocalDate.of(2099, 2, 10),
                        LocalTime.of(14, 0), LocalTime.of(15, 30)),
                null,
                null,
                false);
    }

    @Test
    void postBookingMengembalikan201() throws Exception {
        when(service.buat(eq(1L), any(BuatBookingRequest.class)))
                .thenReturn(contoh(StatusBooking.MENUNGGU));

        mockMvc.perform(post("/api/bookings")
                        .principal(siswa)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jadwalId\":10,\"mapelId\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.status").value("MENUNGGU"))
                .andExpect(jsonPath("$.tarif").value(150000))
                .andExpect(jsonPath("$.mapel.nama").value("Matematika"))
                .andExpect(jsonPath("$.mentor.nama").value("Rina Sari"));
    }

    @Test
    void postBookingBentrokUniqueIndexMengembalikan409() throws Exception {
        when(service.buat(eq(1L), any(BuatBookingRequest.class)))
                .thenThrow(new DataIntegrityViolationException("uk_booking_aktif_jadwal"));

        mockMvc.perform(post("/api/bookings")
                        .principal(siswa)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jadwalId\":10,\"mapelId\":3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getDaftarDanDetailMengembalikan200() throws Exception {
        when(service.daftarUntukUser(1L)).thenReturn(List.of(contoh(StatusBooking.MENUNGGU)));
        when(service.detail(1L, 101L)).thenReturn(contoh(StatusBooking.MENUNGGU));

        mockMvc.perform(get("/api/bookings").principal(siswa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(101));

        mockMvc.perform(get("/api/bookings/101").principal(siswa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(101));
    }

    @Test
    void postAbsensiMengembalikanBookingSelesai() throws Exception {
        when(service.catatAbsensi(eq(2L), eq(101L), any(CatatAbsensiRequest.class)))
                .thenReturn(contoh(StatusBooking.SELESAI));

        mockMvc.perform(post("/api/bookings/101/absensi")
                        .principal(mentor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"HADIR\",\"catatan\":\"Tepat waktu\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SELESAI"));
    }

    @Test
    void patchKonfirmasiTolakDanBatalMengembalikanStatusBaru() throws Exception {
        when(service.konfirmasi(2L, 101L)).thenReturn(contoh(StatusBooking.DIKONFIRMASI));
        when(service.tolak(2L, 101L)).thenReturn(contoh(StatusBooking.DITOLAK));
        when(service.batalkan(1L, 101L)).thenReturn(contoh(StatusBooking.DIBATALKAN));

        mockMvc.perform(patch("/api/bookings/101/konfirmasi").principal(mentor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIKONFIRMASI"));

        mockMvc.perform(patch("/api/bookings/101/tolak").principal(mentor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DITOLAK"));

        mockMvc.perform(patch("/api/bookings/101/batal").principal(siswa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DIBATALKAN"));
    }
}
