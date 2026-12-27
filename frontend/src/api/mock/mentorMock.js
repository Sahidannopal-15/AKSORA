/**
 * Data tiruan untuk F2 (profil mentor dan mata pelajaran yang diajarkan).
 *
 * Menegakkan aturan R3 (tarif > 0) dan R4 (mapel ganda ditolak; mentor
 * terverifikasi tidak boleh menghapus mapel terakhirnya) sesuai PRD.md.
 */

import { ApiError } from "../../lib/errors.js";
import { daftarMapelMock } from "./pencarianMock.js";

let profilMentorState = {
  id: 1,
  nama: "Rina Sari",
  email: "rina@aksora.id",
  bio: "Guru Matematika dan Fisika selama sembilan tahun. Suaranya pelan dan contohnya selalu dimulai dari soal sehari-hari.",
  tarifPerJam: 85000,
  terverifikasi: true,
  daftarMapel: [
    { id: 3, nama: "Matematika", jenjang: "SMA" },
    { id: 6, nama: "Fisika", jenjang: "SMA" },
  ],
};

function salinProfil(profil) {
  return {
    ...profil,
    daftarMapel: profil.daftarMapel.map((mapel) => ({ ...mapel })),
  };
}

export function ambilProfilMentorMock() {
  return salinProfil(profilMentorState);
}

export function ubahProfilMentorMock({ bio, tarifPerJam }) {
  const tarif = Number(tarifPerJam);
  if (!Number.isInteger(tarif) || tarif < 1) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Tarif harus lebih dari Rp0.",
      { tarifPerJam: "Tarif harus lebih dari Rp0." },
    );
  }

  profilMentorState = {
    ...profilMentorState,
    bio: typeof bio === "string" ? bio.trim() : "",
    tarifPerJam: tarif,
  };

  return salinProfil(profilMentorState);
}

export function tambahMapelMentorMock(mapelId) {
  const mapel = daftarMapelMock.find((item) => String(item.id) === String(mapelId));
  if (!mapel) {
    throw new ApiError(404, "Data tidak ditemukan", "Mata pelajaran tidak ditemukan.");
  }

  const sudahAda = profilMentorState.daftarMapel.some(
    (item) =>
      String(item.id) === String(mapel.id) ||
      (item.nama === mapel.nama && item.jenjang === mapel.jenjang),
  );
  if (sudahAda) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Mata pelajaran ini sudah kamu ajarkan.",
    );
  }

  profilMentorState = {
    ...profilMentorState,
    daftarMapel: [...profilMentorState.daftarMapel, { ...mapel }],
  };

  return salinProfil(profilMentorState);
}

export function hapusMapelMentorMock(mapelId) {
  const ada = profilMentorState.daftarMapel.some(
    (item) => String(item.id) === String(mapelId),
  );
  if (!ada) {
    throw new ApiError(404, "Data tidak ditemukan", "Mata pelajaran tidak ditemukan di profilmu.");
  }

  if (profilMentorState.terverifikasi && profilMentorState.daftarMapel.length <= 1) {
    throw new ApiError(
      422,
      "Aturan bisnis tidak terpenuhi",
      "Kamu sudah terverifikasi, jadi minimal satu mata pelajaran harus tetap kamu ajarkan.",
    );
  }

  profilMentorState = {
    ...profilMentorState,
    daftarMapel: profilMentorState.daftarMapel.filter(
      (item) => String(item.id) !== String(mapelId),
    ),
  };

  return salinProfil(profilMentorState);
}
