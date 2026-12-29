package com.aksora.user.dto;

import com.aksora.common.enums.Jenjang;
import com.aksora.common.enums.Role;
import com.aksora.user.User;
import jakarta.validation.constraints.*;
import java.util.List;

public final class AuthDto {
    private AuthDto() {
    }

    public record Register(@NotBlank @Size(max = 120) String nama,
                           @NotBlank @Email @Size(max = 190) String email,
                           @NotBlank @Size(min = 8, max = 72) String password,
                           @NotNull Role role, Jenjang jenjang, @Size(max = 120) String sekolah) {
    }

    public record Login(@NotBlank String email, @NotBlank String password) {
    }

    public record Profil(@NotBlank @Size(max = 120) String nama) {
    }

    public record GantiPassword(@NotBlank String passwordLama,
                                @NotBlank @Size(min = 8, max = 72) String passwordBaru) {
    }

    public record Token(String token) {
    }

    public record Me(Long id, String nama, String email, Role role, List<String> menu) {
        public static Me dari(User u) {
            return new Me(u.getId(), u.getNama(), u.getEmail(), u.getRole(), u.getMenuDashboard());
        }
    }
}
