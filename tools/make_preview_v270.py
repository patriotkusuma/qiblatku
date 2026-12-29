#!/usr/bin/env python3
"""Pratinjau v2.7.0 pada 320dp terang/gelap: Cek Halal (tautan
resmi BPJPH, langkah memeriksa, catatan manual) dan Makanan
Terdekat (saringan, kartu tempat berlabel data peta bukan
sertifikat). Mockup setia-metrik, bukan tangkapan layar."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD, WHITE = 320, 16, (255, 255, 255)


def tabs(d, p, y, active):
    labels = ["Masjid", "Makanan", "Cek Halal"]
    cw = (W - 2 * PAD - 12) / 3
    for i, label in enumerate(labels):
        x = PAD + i * (cw + 6)
        sel = i == active
        rr(d, x, y, cw, 44, 14, p["teal_bg"] if sel else p["soft"])
        txt_c(d, x + cw / 2, y + 13, label, 13,
              WHITE if sel else p["teal"], True)
    return y + 56


def chips(d, p, y, labels, active):
    cw = (W - 2 * PAD - 6 * (len(labels) - 1)) / len(labels)
    for i, label in enumerate(labels):
        x = PAD + i * (cw + 6)
        sel = i == active
        rr(d, x, y, cw, 44, 14, p["teal_bg"] if sel else p["soft"])
        txt_c(d, x + cw / 2, y + 13, label, 12.5,
              WHITE if sel else p["teal"], True)
    return y + 56


def wrap(d, x, y, lines, size, color, bold=False, lh=19):
    for i, line in enumerate(lines):
        txt(d, x, y + i * lh, line, size, color, bold)
    return y + len(lines) * lh


def halal(p):
    img = Image.new("RGB", (dp(W), dp(1140)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Cek Halal")
    y = tabs(d, p, 74, 2)
    # Kartu penentu resmi
    rr(d, PAD, y, W - 2 * PAD, 296, 20, p["card"])
    draw_icon(d, "shield-check", dp(PAD + 26), dp(y + 26), 20, p["teal"])
    txt(d, PAD + 44, y + 15, "Yang menentukan resmi: BPJPH", 15,
        p["ink"], True)
    yy = wrap(d, PAD + 16, y + 48, [
        "Qiblatku tidak menentukan produk halal",
        "atau tidak. Hasil resmi ada di situs",
        "BPJPH, lembaga pemerintah yang",
        "menerbitkan sertifikat halal. Tombol di",
        "bawah membuka halaman pencarian",
        "resminya di peramban HP-mu, gratis dan",
        "tanpa akun.",
    ], 13, p["ink"])
    rr(d, PAD + 16, yy + 10, W - 2 * PAD - 32, 52, 16, p["teal_bg"])
    draw_icon(d, "info", dp(PAD + 52), dp(yy + 36), 20, WHITE)
    txt_c(d, W / 2 + 14, yy + 26, "Buka situs resmi BPJPH", 14,
          WHITE, True)
    txt(d, PAD + 16, yy + 72,
        "Alamat resminya: bpjph.halal.go.id/cari/sertifikat",
        11, p["muted"])
    y += 308
    # Langkah
    rr(d, PAD, y, W - 2 * PAD, 318, 20, p["card"])
    draw_icon(d, "list-checks", dp(PAD + 26), dp(y + 26), 20, p["teal"])
    txt(d, PAD + 44, y + 15, "Cara memeriksa di situs BPJPH", 15,
        p["ink"], True)
    steps = [
        ["Lihat kemasan: nomor sertifikat",
         "tercetak di dekat logo Halal Indonesia."],
        ["Di situs BPJPH, isi Nomor Sertifikat",
         "bila ada, atau Nama Produk dan",
         "Pelaku Usaha."],
        ["Tekan Cari, lalu cocokkan nama",
         "produk, produsen, dan nomornya",
         "dengan kemasan."],
        ["Kalau tidak ditemukan, jangan",
         "langsung menyimpulkan. Tanyakan",
         "ke penjualnya."],
    ]
    yy = y + 52
    for i, lines in enumerate(steps):
        rr(d, PAD + 16, yy, 28, 28, 14, p["teal_bg"])
        txt_c(d, PAD + 30, yy + 6, str(i + 1), 13, WHITE, True)
        yy = wrap(d, PAD + 54, yy + 1, lines, 12.5, p["ink"], lh=18)
        yy += 12
    y += 330
    # Catatan
    txt(d, PAD, y, "Catatanmu (1)", 16, p["ink"], True)
    y += 30
    rr(d, PAD, y, W - 2 * PAD, 196, 20, p["card"])
    txt(d, PAD + 16, y + 14, "Keripik Pisang", 15, p["ink"], True)
    rr(d, W - PAD - 60, y + 10, 44, 44, 14, p["sel"])
    draw_icon(d, "star", dp(W - PAD - 38), dp(y + 32), 20,
              (154, 107, 18))
    txt(d, PAD + 16, y + 42, "Nomor sertifikat: ID123456789", 12.5,
        p["muted"])
    wrap(d, PAD + 16, y + 64, [
        "Dicek 30 Desember 2026 • menurut",
        "catatanmu: Ditemukan dan cocok",
        "di situs BPJPH",
    ], 13, p["teal"], True, lh=18)
    bw = (W - 2 * PAD - 32 - 8) / 2
    for i, label in enumerate(["Cek lagi di BPJPH", "Hapus"]):
        x = PAD + 16 + i * (bw + 8)
        rr(d, x, y + 138, bw, 44, 16, p["teal_bg"])
        txt_c(d, x + bw / 2, y + 150, label, 12, WHITE, True)
    return img


def makanan(p):
    img = Image.new("RGB", (dp(W), dp(1040)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Makanan Terdekat")
    y = tabs(d, p, 74, 1)
    y = wrap(d, PAD, y, [
        "Tempat makan di sekitar yang di data",
        "peta bertanda halal. Tanda itu dari data",
        "peta komunitas, bukan sertifikat halal.",
    ], 13, p["muted"], lh=19) + 12
    rr(d, PAD, y, W - 2 * PAD, 118, 20, p["card"])
    txt(d, PAD + 16, y + 12, "Mencari dari", 12, p["muted"], True)
    txt(d, PAD + 16, y + 32, "Gondokusuman, Yogyakarta", 15,
        p["ink"], True)
    bw = (W - 2 * PAD - 32 - 8) / 2
    for i, label in enumerate(["GPS sekarang", "Lokasi tersimpan"]):
        x = PAD + 16 + i * (bw + 8)
        rr(d, x, y + 62, bw, 44, 16, p["teal_bg"])
        txt_c(d, x + bw / 2, y + 74, label, 12, WHITE, True)
    y += 130
    txt(d, PAD, y, "Jarak pencarian", 12.5, p["muted"], True)
    y = chips(d, p, y + 22, ["1 km", "2 km", "5 km", "10 km", "20 km"], 1)
    txt(d, PAD, y, "Tampilkan", 12.5, p["muted"], True)
    y = chips(d, p, y + 22, ["Semua", "Makan", "Kafe", "Favorit"], 0)
    rr(d, PAD, y, W - 2 * PAD, 52, 16, p["teal_bg"])
    draw_icon(d, "search", dp(PAD + 70), dp(y + 26), 18, WHITE)
    txt_c(d, W / 2 + 14, y + 16, "Cari tempat makan", 13.5, WHITE, True)
    y += 64
    txt(d, PAD, y, "2 tempat terdekat", 16, p["ink"], True)
    y += 30
    places = [
        ("Warung Berkah", "Rumah makan • 350 m ke arah timur",
         "Jl. Malioboro, Yogyakarta", True),
        ("Kafe Senja", "Kafe • 800 m ke arah utara", "", False),
    ]
    for name, sub, addr, fav in places:
        rr(d, PAD, y, W - 2 * PAD, 182, 20, p["card"])
        txt(d, PAD + 16, y + 14, name, 15, p["ink"], True)
        rr(d, W - PAD - 60, y + 10, 44, 44, 14, p["sel"])
        draw_icon(d, "star", dp(W - PAD - 38), dp(y + 32), 20,
                  (154, 107, 18) if fav else p["muted"])
        txt(d, PAD + 16, y + 42, sub, 13, p["teal"], True)
        yy = y + 64
        if addr:
            txt(d, PAD + 16, yy, addr, 12.5, p["muted"])
            yy += 20
        txt(d, PAD + 16, yy,
            "Bertanda halal di data peta — bukan", 12, p["muted"])
        txt(d, PAD + 16, yy + 17, "sertifikat halal.", 12, p["muted"])
        bw2 = (W - 2 * PAD - 32 - 8) / 2
        for i, label in enumerate(["Panduan ke sini", "Rincian"]):
            x = PAD + 16 + i * (bw2 + 8)
            rr(d, x, y + 124, bw2, 44, 16, p["teal_bg"])
            txt_c(d, x + bw2 / 2, y + 136, label, 12, WHITE, True)
        y += 194
    txt(d, PAD, y, "Data tempat dari OpenStreetMap", 11.5,
        p["muted"], True)
    txt(d, PAD, y + 18, "Hasil diambil 30 Desember 2026 01.40.",
        11.5, p["muted"])
    return img


if __name__ == "__main__":
    save(halal(LIGHT), "qiblatku-preview-cek-halal-v270-320dp.png")
    save(halal(DARK), "qiblatku-preview-cek-halal-v270-320dp-gelap.png")
    save(makanan(LIGHT), "qiblatku-preview-makanan-v270-320dp.png")
    save(makanan(DARK), "qiblatku-preview-makanan-v270-320dp-gelap.png")
    print("ok")
