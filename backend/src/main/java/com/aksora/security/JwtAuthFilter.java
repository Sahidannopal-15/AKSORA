package com.aksora.security;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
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
 * login/registrasi yang harus tetap bisa dipakai meski klien menyimpan token lama.
 * Tanpa token, permintaan dilanjutkan anonim dan pintu autentikasi menghasilkan
 * 401 ProblemDetail untuk path yang terlindungi.</p>
 */
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String SCHEMA_BEARER = "Bearer";
    private static final String[] PATH_LOGIN_DAN_REGISTER = {"/api/auth/login", "/api/auth/register"};

    private final JwtService jwtService;
    private final ProblemDetailWriter writer;

    public JwtAuthFilter(JwtService jwtService, ProblemDetailWriter writer) {
        this.jwtService = jwtService;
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
            var authentication = new UsernamePasswordAuthenticationToken(
                    klaim.subject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + klaim.role().name())));
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            chain.doFilter(request, response);
        } catch (JwtTokenInvalidException ex) {
            SecurityContextHolder.clearContext();
            if (isLoginAtauRegister(request.getRequestURI())) {
                chain.doFilter(request, response);
                return;
            }
            writer.tulis(response, masalah401(ex.getMessage()));
        }
    }

    private static boolean memakaiBearer(String header) {
        if (header == null || header.length() <= SCHEMA_BEARER.length()) {
            return false;
        }
        return header.regionMatches(true, 0, SCHEMA_BEARER, 0, SCHEMA_BEARER.length())
                && Character.isWhitespace(header.charAt(SCHEMA_BEARER.length()));
    }

    private static boolean isLoginAtauRegister(String uri) {
        for (String path : PATH_LOGIN_DAN_REGISTER) {
            if (uri.equals(path) || uri.startsWith(path + "/")) {
                return true;
            }
        }
        return false;
    }

    private static ProblemDetail masalah401(String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, detail);
        problem.setTitle("Autentikasi diperlukan");
        return problem;
    }
}