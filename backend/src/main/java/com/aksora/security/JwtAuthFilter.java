package com.aksora.security;

import java.io.IOException;
import java.util.List;

import com.aksora.user.User;
import com.aksora.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Membaca {@code Authorization: Bearer <token>}, memvalidasinya, lalu mengisi
 * {@link org.springframework.security.core.context.SecurityContext} dengan subjek
 * dan peran dari klaim token.
 *
 * <p>Token rusak atau kedaluwarsa menghasilkan 401 ProblemDetail, kecuali di
  * login/registrasi dan pada {@code GET /api/mapel} yang harus tetap bisa dipakai
  * (T2.2). Tanpa token, permintaan dilanjutkan anonim dan pintu autentikasi
  * menghasilkan 401 ProblemDetail untuk path yang terlindungi.</p>
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String SCHEMA_BEARER = "Bearer";

    /** Token rusak tidak ditolak: login, registrasi, dan GET /api/mapel publik (T2.2). */
    private static final String[] PATH_LOGIN_DAN_REGISTER = {"/api/auth/login", "/api/auth/register"};

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ProblemDetailWriter writer;

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository, ProblemDetailWriter writer) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.writer = writer;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!memakaiBearer(header)) {
            chain.doFilter(request, response);
            return;
        }
        String token = header.substring(SCHEMA_BEARER.length()).trim();
        if (token.isEmpty()) {
            SecurityContextHolder.clearContext();
            chain.doFilter(request, response);
            return;
        }
        try {
            TokenKlaim klaim = jwtService.bacaKlaim(token);
            Long userId = parseUserId(klaim.subject());
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new JwtTokenInvalidException("Akun tidak ditemukan."));
            if (!user.isAktif()) {
                throw new JwtTokenInvalidException("Akun kamu dinonaktifkan.");
            }
            var authentication = new UsernamePasswordAuthenticationToken(
                    klaim.subject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            chain.doFilter(request, response);
        } catch (JwtTokenInvalidException ex) {
            SecurityContextHolder.clearContext();
            if (isPublikTanpaToken(request.getRequestURI(), request.getMethod())) {
                chain.doFilter(request, response);
                return;
            }
            writer.tulis(response, masalah401(ex.getMessage()));
        }
    }

    private static Long parseUserId(String subject) {
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException ex) {
            throw new JwtTokenInvalidException("Token tidak memuat id user yang valid.", ex);
        }
    }

    private static boolean memakaiBearer(String header) {
        if (header == null || header.length() <= SCHEMA_BEARER.length()) {
            return false;
        }
        return header.regionMatches(true, 0, SCHEMA_BEARER, 0, SCHEMA_BEARER.length())
                && Character.isWhitespace(header.charAt(SCHEMA_BEARER.length()));
    }

    /**
     * Login, registrasi, dan GET /api/mapel tetap diproses bila token tidak valid.
     * POST/PUT/DELETE di path ini tetap ditolak 401.
     */
    private static boolean isPublikTanpaToken(String uri, String method) {
        for (String path : PATH_LOGIN_DAN_REGISTER) {
            if (uri.equals(path) || uri.startsWith(path + "/")) {
                return true;
            }
        }
        return HttpMethod.GET.matches(method) && uri.equals("/api/mapel");
    }

    private static ProblemDetail masalah401(String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, detail);
        problem.setTitle("Autentikasi diperlukan");
        return problem;
    }
}