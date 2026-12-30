package com.aksora.security;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import com.aksora.admin.Admin;
import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.Role;
import com.aksora.mentor.Mentor;
import com.aksora.user.Siswa;
import com.aksora.user.User;
import com.aksora.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Test aturan path per peran dengan controller tiruan dan token asli yang dibuat
 * {@link JwtService}. Tidak memakai database.
 */
@SpringBootTest(classes = TestSecurityApplication.class)
@AutoConfigureMockMvc
class SecurityPathRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @BeforeEach
    void siapkanUserAktif() {
        siapkanUser(10L, Role.SISWA, true);
        siapkanUser(11L, Role.MENTOR, true);
        siapkanUser(12L, Role.ADMIN, true);
        siapkanUser(13L, Role.SISWA, true);
        siapkanUser(14L, Role.MENTOR, true);
        siapkanUser(15L, Role.SISWA, true);
        siapkanUser(16L, Role.SISWA, true);
    }

    private void siapkanUser(Long id, Role role, boolean aktif) {
        User user = switch (role) {
            case SISWA -> new Siswa("Siswa " + id, "siswa" + id + "@aksora.test", "hash", Jenjang.SMA, "SMA");
            case MENTOR -> new Mentor("Mentor " + id, "mentor" + id + "@aksora.test", "hash");
            case ADMIN -> new Admin("Admin " + id, "admin" + id + "@aksora.test", "hash");
        };
        ReflectionTestUtils.setField(user, "id", id);
        if (!aktif) {
            Admin admin = mock(Admin.class);
            user.ubahStatusAktif(admin, false);
        }
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
    }

    @Test
    void daftarMapelTanpaTokenTidakMemberikan401Atau403() throws Exception {
        mockMvc.perform(get("/api/mapel"))
                .andExpect(status().isOk())
                .andExpect(content().string("mapel"));
    }

    @Test
    void daftarMapelDenganTokenRusakTidakMemberikan401Atau403() throws Exception {
        mockMvc.perform(get("/api/mapel")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer bukan.token.aturan"))
                .andExpect(status().isOk())
                .andExpect(content().string("mapel"));
    }

    @Test
    void daftarMapelDenganTokenKedaluwarsaTidakMemberikan401Atau403() throws Exception {
        Clock masaLalu = Clock.fixed(Instant.parse("2020-01-01T00:00:00Z"), ZoneOffset.UTC);
        JwtService penerbit = new JwtService(jwtSecret, 60, masaLalu);
        String token = penerbit.buatToken("10", Role.SISWA);

        mockMvc.perform(get("/api/mapel")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(content().string("mapel"));
    }

    @Test
    void tambahMapelTanpaTokenTetap401() throws Exception {
        mockMvc.perform(post("/api/mapel"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void endpointAuthPublikTidakPerluToken() throws Exception {
        mockMvc.perform(get("/api/auth/publik"))
                .andExpect(status().isOk())
                .andExpect(content().string("publik"));
    }

    @Test
    void tanpaTokenPadaEndpointSiswaMemberikan401ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/siswa/tes"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Autentikasi diperlukan"));
    }

    @Test
    void tanpaTokenPadaEndpointUmumMemberikan401() throws Exception {
        mockMvc.perform(get("/api/tes/terlogin"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void siswaDapatAksesEndpointSiswa() throws Exception {
        mockMvc.perform(get("/api/siswa/tes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("10", Role.SISWA)))
                .andExpect(status().isOk())
                .andExpect(content().string("siswa"));
    }

    @Test
    void mentorDitolakPadaEndpointSiswa() throws Exception {
        mockMvc.perform(get("/api/siswa/tes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("11", Role.MENTOR)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Akses ditolak"));
    }

    @Test
    void adminDapatAksesEndpointAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/tes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("12", Role.ADMIN)))
                .andExpect(status().isOk())
                .andExpect(content().string("admin"));
    }

    @Test
    void siswaDitolakPadaEndpointAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/tes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("13", Role.SISWA)))
                .andExpect(status().isForbidden());
    }

    @Test
    void mentorDapatAksesEndpointMentor() throws Exception {
        mockMvc.perform(get("/api/mentor/tes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("14", Role.MENTOR)))
                .andExpect(status().isOk())
                .andExpect(content().string("mentor"));
    }

    @Test
    void siswaDitolakPadaEndpointMentor() throws Exception {
        mockMvc.perform(get("/api/mentor/tes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("15", Role.SISWA)))
                .andExpect(status().isForbidden());
    }

    @Test
    void penggunaTercatatDapatAksesEndpointUmum() throws Exception {
        mockMvc.perform(get("/api/tes/terlogin")
                        .header(HttpHeaders.AUTHORIZATION, bearer("16", Role.SISWA)))
                .andExpect(status().isOk())
                .andExpect(content().string("terlogin"));
    }

    @Test
    void tokenRusakMemberikan401() throws Exception {
        mockMvc.perform(get("/api/siswa/tes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer bukan.token.aturan"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void tandaSalahDitolak401() throws Exception {
        JwtService kunciLain = new JwtService(jwtSecret + "-kunci-lain", 60, Clock.systemUTC());
        String token = kunciLain.buatToken("10", Role.SISWA);

        mockMvc.perform(get("/api/siswa/tes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenKedaluwarsaDitolak401() throws Exception {
        Clock masaLalu = Clock.fixed(Instant.parse("2020-01-01T00:00:00Z"), ZoneOffset.UTC);
        JwtService penerbit = new JwtService(jwtSecret, 60, masaLalu);
        String token = penerbit.buatToken("10", Role.SISWA);

        mockMvc.perform(get("/api/siswa/tes")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userNonaktifDitolak401WalauTokenMasihBerlaku() throws Exception {
        siapkanUser(20L, Role.SISWA, false);

        mockMvc.perform(get("/api/siswa/tes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("20", Role.SISWA)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Autentikasi diperlukan"));
    }

    @Test
    void userTidakDitemukanDitolak401WalauTokenMasihBerlaku() throws Exception {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/siswa/tes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("99", Role.SISWA)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void subjekNonNumerikDitolak401() throws Exception {
        mockMvc.perform(get("/api/siswa/tes")
                        .header(HttpHeaders.AUTHORIZATION, bearer("bukan-angka", Role.SISWA)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void daftarMapelDenganTokenUserNonaktifTetap200() throws Exception {
        siapkanUser(21L, Role.SISWA, false);

        mockMvc.perform(get("/api/mapel")
                        .header(HttpHeaders.AUTHORIZATION, bearer("21", Role.SISWA)))
                .andExpect(status().isOk())
                .andExpect(content().string("mapel"));
    }

    private String bearer(String subjek, Role role) {
        return "Bearer " + jwtService.buatToken(subjek, role);
    }
}