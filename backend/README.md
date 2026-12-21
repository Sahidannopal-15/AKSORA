# Backend Aksora

Spring Boot 4.1, Java 21, Spring Data JPA, Spring Security, Flyway, dan PostgreSQL.

## Prasyarat

- JDK 21
- Docker Desktop yang berjalan (untuk PostgreSQL dan test integrasi)

## Menyiapkan konfigurasi

```bash
cp .env.example .env
```

Isi `JWT_SECRET` (minimal 32 karakter acak), `ADMIN_EMAIL`, dan `ADMIN_PASSWORD`. Berkas `.env`
tidak boleh di-commit. Backend membaca `.env` dari folder kerja; jalankan backend dari folder
`backend/` supaya path-nya cocok.

## Menjalankan

Dari folder root repositori:

```bash
docker compose up -d
cd backend
./mvnw spring-boot:run
```

API ada di `http://localhost:8080` dan dokumentasi otomatis di
`http://localhost:8080/swagger-ui.html`.

Skema database dibuat hanya lewat Flyway dari
`src/main/resources/db/migration`, dengan nama `V<yyyyMMddHHmm>__<deskripsi>.sql`.
Jangan mengedit migrasi yang sudah di-merge; buat migrasi baru.

## Menguji

```bash
./mvnw test
```

Test kontes `AksoraApplicationTests` memakai Testcontainers PostgreSQL dan butuh Docker berjalan.
Test domain dan peta error (`MapelTest`, `GlobalExceptionHandlerTest`) tidak butuh database.
Untuk menjalankan satu class:

```bash
./mvnw test -Dtest=MapelTest
```

## Berkas utama

- `src/main/java/com/aksora/common` — enum, exception domain, dan peta error ke `ProblemDetail`.
- `src/main/java/com/aksora/mapel` — entity contoh `Mapel` dan repositorynya.
- `src/main/resources/db/migration` — migrasi Flyway.

## Keamanan (F0-C)

- JWT akses HS256 di `src/main/java/com/aksora/security`: `JwtService` (membuat dan memvalidasi token,
  klaim `sub` dan `role`), `JwtAuthFilter` (header `Authorization: Bearer`), dan `SecurityConfig`
  (stateless, CSRF nonaktif, `@EnableMethodSecurity`, CORS hanya dari `CORS_ORIGINS`, aturan path
  `/api/auth/**` publik, `/api/admin/**` ADMIN, `/api/mentor/**` MENTOR, `/api/siswa/**` SISWA, sisanya login).
- Pustaka JWT: `spring-security-oauth2-jose` (Nimbus) yang sudah dikelola BOM Spring Boot 4.1
  dan kompatibel dengan Jackson 3 sebagai default Boot 4.1; tidak menambah Jackson kedua.
- `JWT_SECRET` diambil dari lingkungan dan wajib minimal 32 byte; bila kosong atau terlalu pendek,
  aplikasi gagal start dengan pesan jelas. `JWT_EXPIRES_MINUTES` bawaan 60. Tidak ada refresh token.
- Token rusak, salah tanda tangan, atau kedaluwarsa → 401 `ProblemDetail`; peran yang tidak cocok →
  403 `ProblemDetail`, format sama dengan `GlobalExceptionHandler`.
- User bawaan Spring (password acak yang dicetak di log) nonaktif lewat
  `spring.autoconfigure.exclude` di `application.properties`. `PasswordEncoder` BCrypt disediakan sebagai bean.
- Test memakai secret khusus di `src/test/resources/application.properties`, bukan `JWT_SECRET` produksi.
- `GET /api/mapel` publik (T2.2): `SecurityConfig` mengizinkan hanya method GET di path itu, dan
  `JwtAuthFilter` melewati token rusak/kedaluwarsa untuk GET /api/mapel. POST/PUT/DELETE di /api/mapel
  tetap butuh token dan mengikuti aturan login.

## TODO (bukan bagian F0-C)

- `JwtService.buatToken(User)` belum dibuat. Begitu class `User` milik Raihan ada di `main`, tambahkan
  method yang memanggil `buatToken(user.getId().toString(), user.getRole())`; `AuthService` Raihan
  memakainya saat login.
- Aturan path di `SecurityConfig` hanya memeriksa peran. Service fitur tetap perlu memeriksa
  kepemilikan (`booking.dimilikiOleh(user)`, `jadwal.getMentor()`), karena peran saja tidak cukup.