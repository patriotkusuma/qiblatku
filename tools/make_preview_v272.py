#!/usr/bin/env python3
"""Pratinjau v2.7.2 pada 320dp terang/gelap: lembar Pindah surah
dari layar baca dan layar Zakat baru. Mockup setia-metrik,
bukan tangkapan layar."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD, WHITE = 320, 16, (255, 255, 255)
GREEN = (31, 92, 70)
GOLD = (242, 179, 61)
GOLD_LIGHT = (255, 217, 122)
CREAM_ON_GREEN = (207, 232, 216)


def wrap(d, x, y, lines, size, color, bold=False, lh=18):
    for i, line in enumerate(lines):
        txt(d, x, y + i * lh, line, size, color, bold)
    return y + len(lines) * lh


def pindah_surah(p):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Al-Kahf")
    txt(d, PAD + 54, 62, "Surah ke-18 • 110 ayat", 12, p["muted"])
    # Kepala surah hijau (dapat diketuk)
    rr(d, PAD, 88, W - 2 * PAD, 64, 20, GREEN)
    txt(d, PAD + 16, 104, "Al-Kahf", 18, WHITE, True)
    txt(d, PAD + 16, 128, "Ketuk untuk pindah surah", 11.5, CREAM_ON_GREEN)
    txt_c(d, W - PAD - 44, 104, "Ayat 1-20", 12, WHITE, True)
    txt_c(d, W - PAD - 44, 124, "dari 110", 12, WHITE, True)
    # Dua tombol sama lebar
    bw = (W - 2 * PAD - 8) // 2
    rr(d, PAD, 162, bw, 52, 16, p["teal_bg"])
    txt_c(d, PAD + bw // 2, 178, "Pindah surah", 13.5, WHITE, True)
    rr(d, PAD + bw + 8, 162, bw, 52, 16, p["card"])
    txt_c(d, PAD + bw + 8 + bw // 2, 178, "Atur bacaan", 13.5, p["teal"], True)
    # Lembar bawah
    y = 238
    rr(d, 0, y, W, 760 - y, 28, p["card"])
    rr(d, W // 2 - 22, y + 10, 44, 5, 3, p["seg"])
    txt(d, PAD + 56, y + 30, "Pindah surah", 17, p["ink"], True)
    txt(d, PAD + 56, y + 54, "Sekarang Al-Kahf ayat 1", 12, p["muted"])
    draw_icon(d, "book-open", dp(PAD + 22), dp(y + 48), 22, p["teal"])
    draw_icon(d, "x", dp(W - PAD - 22), dp(y + 48), 20, p["muted"])
    y += 92
    rr(d, PAD, y, bw, 52, 16, p["teal_bg"])
    txt_c(d, PAD + bw // 2, y + 16, "Al-Isra", 13.5, WHITE, True)
    rr(d, PAD + bw + 8, y, bw, 52, 16, p["teal_bg"])
    txt_c(d, PAD + bw + 8 + bw // 2, y + 16, "Maryam", 13.5, WHITE, True)
    y += 64
    rr(d, PAD, y, W - 2 * PAD - 92, 48, 14, p["seg"])
    txt(d, PAD + 14, y + 14, "Ayat 1-110", 14, p["muted"])
    rr(d, W - PAD - 84, y, 84, 48, 14, p["teal_bg"])
    txt_c(d, W - PAD - 42, y + 14, "Lompat", 14, WHITE, True)
    y += 62
    rr(d, PAD, y, W - 2 * PAD, 48, 16, p["card"])
    d.rounded_rectangle([dp(PAD), dp(y), dp(W - PAD), dp(y + 48)],
                        radius=dp(16), outline=p["seg"], width=2)
    draw_icon(d, "search", dp(PAD + 24), dp(y + 24), 20, p["muted"])
    txt(d, PAD + 44, y + 14, "Cari surah, arti, atau nomor...", 13, p["muted"])
    y += 62
    rows = [
        ("16", "An-Nahl", "Lebah • 128 ayat", False),
        ("17", "Al-Isra", "Memperjalankan • 111 ayat", False),
        ("18", "Al-Kahf", "Sedang dibaca • 110 ayat", True),
        ("19", "Maryam", "Maryam • 98 ayat", False),
    ]
    for num, name, sub, active in rows:
        rr(d, PAD, y, W - 2 * PAD, 60, 18, p["sel"] if active else p["soft"])
        rr(d, PAD + 12, y + 8, 44, 44, 22, p["card"])
        txt_c(d, PAD + 34, y + 20, num, 14, p["teal"], True)
        txt(d, PAD + 68, y + 10, name, 15, p["ink"], True)
        txt(d, PAD + 68, y + 34, sub, 11.5, p["muted"])
        y += 68
    return img


def zakat(p):
    img = Image.new("RGB", (dp(W), dp(900)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Zakat")
    y = wrap(d, PAD + 54, 64, [
        "Bantu hitung zakat mengikuti cara",
        "BAZNAS dan Kementerian Agama.",
    ], 12, p["muted"], lh=17)
    y += 12
    # Kartu nisab hijau
    rr(d, PAD, y, W - 2 * PAD, 104, 22, GREEN)
    draw_icon(d, "hand-heart", dp(PAD + 27), dp(y + 27), 22, GOLD_LIGHT)
    txt(d, PAD + 48, y + 16, "Nisab 85 gram emas", 15.5, WHITE, True)
    wrap(d, PAD + 16, y + 48, [
        "Rp85.000.000 per tahun, atau",
        "Rp7.083.333 per bulan. Kadar 2,5%.",
    ], 12.5, CREAM_ON_GREEN, lh=18)
    y += 118
    # Tab
    tw = (W - 2 * PAD - 16) // 3
    for i, label in enumerate(["Penghasilan", "Tabungan", "Fitrah"]):
        x = PAD + i * (tw + 8)
        rr(d, x, y, tw, 46, 14, p["teal_bg"] if i == 0 else p["seg"])
        txt_c(d, x + tw // 2, y + 13, label, 12.5,
              WHITE if i == 0 else p["ink"], True)
    y += 60
    # Kartu masukan
    rr(d, PAD, y, W - 2 * PAD, 132, 22, p["card"])
    txt(d, PAD + 16, y + 14, "Zakat penghasilan", 15, p["ink"], True)
    txt(d, PAD + 16, y + 40, "Penghasilan per bulan (Rp)", 12.5, p["muted"], True)
    rr(d, PAD + 16, y + 62, W - 2 * PAD - 32, 48, 14, p["seg"])
    txt(d, PAD + 30, y + 76, "10000000", 15, p["ink"])
    y += 146
    # Kartu hasil hijau beranimasi
    rr(d, PAD, y, W - 2 * PAD, 252, 24, GREEN)
    txt(d, PAD + 18, y + 16, "Zakat yang dikeluarkan", 12.5, GOLD_LIGHT, True)
    rr(d, W - PAD - 118, y + 12, 100, 28, 14, GOLD)
    txt_c(d, W - PAD - 68, y + 18, "Mencapai nisab", 11, (46, 42, 35), True)
    txt(d, PAD + 18, y + 46, "Rp250.000 per bulan", 24, WHITE, True)
    wrap(d, PAD + 18, y + 84, [
        "Penghasilan mencapai nisab, zakat",
        "wajib menurut hitungan ini.",
    ], 12.5, WHITE, lh=18)
    txt(d, PAD + 18, y + 128, "Cara menghitungnya", 13, GOLD_LIGHT, True)
    steps = [
        "Penghasilanmu Rp10.000.000",
        "Nisab Rp7.083.333 per bulan",
        "Zakat 2,5% x Rp10.000.000",
    ]
    sy = y + 154
    for i, step in enumerate(steps):
        d.ellipse([dp(PAD + 18), dp(sy), dp(PAD + 42), dp(sy + 24)], fill=GOLD)
        txt_c(d, PAD + 30, sy + 4, str(i + 1), 12, (46, 42, 35), True)
        txt(d, PAD + 52, sy + 3, step, 12.5, WHITE)
        sy += 34
    y += 266
    bw = (W - 2 * PAD - 8) // 2
    rr(d, PAD, y, bw, 52, 16, p["soft"])
    txt_c(d, PAD + bw // 2, y + 16, "Salin hasil", 13.5, p["teal"], True)
    rr(d, PAD + bw + 8, y, bw, 52, 16, p["soft"])
    txt_c(d, PAD + bw + 8 + bw // 2, y + 16, "Bagikan hasil", 13.5, p["teal"], True)
    return img


if __name__ == "__main__":
    save(pindah_surah(LIGHT), "qiblatku-preview-pindah-surah-v272-320dp.png")
    save(pindah_surah(DARK),
         "qiblatku-preview-pindah-surah-v272-320dp-gelap.png")
    save(zakat(LIGHT), "qiblatku-preview-zakat-v272-320dp.png")
    save(zakat(DARK), "qiblatku-preview-zakat-v272-320dp-gelap.png")
