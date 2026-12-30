package com.aksora.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aksora.admin.dto.AdminMentorResponse;
import com.aksora.admin.dto.AdminUserResponse;
import com.aksora.admin.dto.SimpanMapelRequest;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.Role;
import com.aksora.common.exception.AturanBisnisException;
import com.aksora.common.exception.GlobalExceptionHandler;
import com.aksora.mapel.dto.MapelResponse;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Test HTTP kontrak endpoint AdminController (F9). */
class AdminControllerTest {

    private final AdminService adminService = mock(AdminService.class);
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new AdminController(adminService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    private final Principal admin = () -> "1";

    @Test
    void verifikasiDanCabutVerifikasiMentorMengembalikan200() throws Exception {
        AdminMentorResponse terverifikasi = new AdminMentorResponse(
                10L, "Rina Sari", "rina@contoh.id", true, "Bio", new BigDecimal("85000"),
                true, true, List.of(new MapelResponse(3L, "Matematika", Jenjang.SMA)));
        AdminMentorResponse dicabut = new AdminMentorResponse(
                10L, "Rina Sari", "rina@contoh.id", true, "Bio", new BigDecimal("85000"),
                false, true, List.of(new MapelResponse(3L, "Matematika", Jenjang.SMA)));

        when(adminService.daftarMentor(1L)).thenReturn(List.of(terverifikasi));
        when(adminService.verifikasiMentor(1L, 10L)).thenReturn(terverifikasi);
        when(adminService.cabutVerifikasiMentor(1L, 10L)).thenReturn(dicabut);

        mockMvc.perform(get("/api/admin/mentors").principal(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nama").value("Rina Sari"));

        mockMvc.perform(patch("/api/admin/mentors/10/verifikasi").principal(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.terverifikasi").value(true));

        mockMvc.perform(patch("/api/admin/mentors/10/cabut-verifikasi").principal(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.terverifikasi").value(false));
    }

    @Test
    void daftarDanUbahStatusUserMengembalikan200() throws Exception {
        AdminUserResponse siswa = new AdminUserResponse(
                2L, "Budi", "budi@contoh.id", Role.SISWA, false, Jenjang.SMA, null);
        when(adminService.daftarUser(1L)).thenReturn(List.of(siswa));
        when(adminService.ubahStatusUser(1L, 2L, false)).thenReturn(siswa);

        mockMvc.perform(get("/api/admin/users").principal(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("SISWA"));

        mockMvc.perform(patch("/api/admin/users/2/status")
                        .principal(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"aktif\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aktif").value(false));
    }

    @Test
    void crudMapelDanPenolakanHapusMapelTerpakaiMengembalikanStatusTepat() throws Exception {
        MapelResponse mapel = new MapelResponse(3L, "Matematika", Jenjang.SMA);
        when(adminService.tambahMapel(eq(1L), any(SimpanMapelRequest.class))).thenReturn(mapel);
        when(adminService.ubahMapel(eq(1L), eq(3L), any(SimpanMapelRequest.class))).thenReturn(mapel);
        doThrow(new AturanBisnisException("Mata pelajaran ini masih dipakai, jadi tidak bisa dihapus."))
                .when(adminService).hapusMapel(1L, 99L);

        mockMvc.perform(post("/api/admin/mapel")
                        .principal(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Matematika\",\"jenjang\":\"SMA\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3));

        mockMvc.perform(put("/api/admin/mapel/3")
                        .principal(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nama\":\"Matematika\",\"jenjang\":\"SMA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nama").value("Matematika"));

        mockMvc.perform(delete("/api/admin/mapel/3").principal(admin))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/admin/mapel/99").principal(admin))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    void getLaporanMengembalikanAngkaPlatform() throws Exception {
        when(adminService.lihatLaporan(1L))
                .thenReturn(new LaporanPlatform(15, 5, 1, 22, 14, new BigDecimal("1850000")));

        mockMvc.perform(get("/api/admin/laporan").principal(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSiswa").value(15))
                .andExpect(jsonPath("$.totalMentor").value(5))
                .andExpect(jsonPath("$.mentorMenungguVerifikasi").value(1))
                .andExpect(jsonPath("$.totalBooking").value(22))
                .andExpect(jsonPath("$.bookingSelesai").value(14))
                .andExpect(jsonPath("$.totalPendapatan").value(1850000));
    }
}
