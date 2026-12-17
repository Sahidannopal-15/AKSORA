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