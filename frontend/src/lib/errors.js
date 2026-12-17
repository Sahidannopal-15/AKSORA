export class ApiError extends Error {
  constructor(status, title, detail, errors = {}) {
    super(detail || title || "Terjadi kesalahan.");
    this.name = "ApiError";
    this.status = status;
    this.title = title;
    this.detail = detail;
    this.errors = errors;
  }
}

export function toApiError(error) {
  if (error instanceof ApiError) return error;

  const response = error?.response;
  if (response) {
    const data = response.data ?? {};
    return new ApiError(
      response.status,
      data.title ?? "Terjadi kesalahan",
      data.detail ?? "Terjadi kesalahan.",
      data.errors ?? {},
    );
  }

  return new ApiError(
    0,
    "Jaringan",
    "Tidak bisa terhubung ke server. Periksa koneksi, lalu coba lagi.",
  );
}