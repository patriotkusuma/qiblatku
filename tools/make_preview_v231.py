#!/usr/bin/env python3
"""Pratinjau v2.3.1 Beranda 320dp terang/gelap: kartu Al-Qur'an
ringkas sesudah kartu jadwal, tidak menumpuk."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon
from make_preview_v02 import rr, txt, txt_c
from make_preview_v101 import DARK, LIGHT, arabic, save
from PIL import Image, ImageDraw

W, PAD, WHITE = 320, 16, (255, 255, 255)
GOLD = (242, 179, 61)
GOLD_LIGHT = (255, 217, 122)
ONGOLD = (46, 42, 35)
GREEN = (31, 92, 70)
CHIP = (51, 117, 90)
MINT = (207, 232, 216)


def home(p, dark):
    img = Image.new("RGB", (dp(W), dp(700)), p["bg"])
    d = ImageDraw.Draw(img)
    txt(d, PAD, 18, "Assalamu'alaikum", 19, p["ink"], True)
    txt(d, PAD, 44, "Selasa, 29 Des 2026 • 9 Rajab 1448 H", 11.5, p["muted"])
    # pil Ibadah/Belajar
    rr(d, PAD, 70, W - 2 * PAD, 52, 26, p["seg"])
    rr(d, PAD + 5, 75, (W - 2 * PAD) // 2 - 8, 42, 21, p["card"])
    txt_c(d, PAD + (W - 2 * PAD) // 4, 88, "Ibadah", 14, p["ink"], True)
    txt_c(d, W - PAD - (W - 2 * PAD) // 4, 88, "Belajar", 14, p["muted"])
    # kartu jadwal biru ringkas
    rr(d, PAD, 136, W - 2 * PAD, 118, 26, (29, 95, 168))
    txt(d, PAD + 16, 152, "Maghrib", 13, (190, 220, 245), True)
    txt(d, PAD + 16, 172, "18.12", 34, WHITE, True)
    txt(d, PAD + 16, 218, "dalam 1 jam 24 menit", 12.5, WHITE)
    txt(d, W - PAD - 110, 218, "Ciledug", 12, (190, 220, 245))
    # kartu Al-Qur'an
    y = 266
    rr(d, PAD, y, W - 2 * PAD, 212, 22, GREEN)
    draw_icon(d, "book-open", dp(PAD + 27), dp(y + 25), 22, GOLD_LIGHT)
    txt(d, PAD + 44, y + 15, "Al-Qur'an", 17, WHITE, True)
    arabic(d, W - PAD - 34, y + 8, "الكهف", 20, WHITE)
    txt(d, PAD + 16, y + 48, "Terakhir dibaca: Al-Kahf ayat 10", 14.5, WHITE, True)
    txt(d, PAD + 16, y + 70, "Ketuk untuk melanjutkan dari ayat terakhir.", 12, MINT)
    rr(d, PAD + 16, y + 94, W - 2 * PAD - 32, 50, 16, GOLD)
    txt_c(d, W // 2, y + 110, "Lanjutkan membaca", 14.5, ONGOLD, True)
    chips = ["Al-Fatihah", "Al-Kahf", "Yasin", "Al-Mulk"]
    cw = (W - 2 * PAD - 32 - 18) // 4
    for i, name in enumerate(chips):
        x = PAD + 16 + i * (cw + 6)
        rr(d, x, y + 154, cw, 34, 14, CHIP)
        txt_c(d, x + cw // 2, y + 163, name, 11, WHITE, True)
    txt(d, PAD + 16, y + 196 - 4, "Ayat hari ini", 12, GOLD_LIGHT, True)
    txt(d, PAD + 92, y + 192, "QS. Al-Baqarah ayat 255", 12, WHITE)
    # tombol kiblat
    y2 = y + 224
    rr(d, PAD, y2, W - 2 * PAD, 56, 22, GREEN)
    txt(d, PAD + 48, y2 + 10, "Arah Kiblat 295°", 15, WHITE, True)
    txt(d, PAD + 48, y2 + 32, "7.909 km ke Ka'bah", 11.5, MINT)
    txt(d, PAD, y2 + 70, "Menu", 17, p["ink"], True)
    return img


if __name__ == "__main__":
    save(home(LIGHT, False), "qiblatku-preview-beranda-quran-v231-320dp.png")
    save(home(DARK, True), "qiblatku-preview-beranda-quran-v231-320dp-gelap.png")
    print("ok")
