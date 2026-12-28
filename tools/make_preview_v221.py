#!/usr/bin/env python3
"""Pratinjau v2.2.1 320dp terang/gelap: dropdown 20 qari.

Mockup setia-metrik: dropdown tertutup menampilkan qari
sekarang, lembar terbuka berisi cari nama dan daftar gulir.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon
from make_preview_v02 import rr, txt
from make_preview_v101 import DARK, LIGHT, save
from make_preview_v210 import W, PAD, WHITE, header
from PIL import Image, ImageDraw

OPEN_ROWS = [
    ("Mishary Rashid Alafasy", "Tempo sedang • Mendengar harian", False),
    ("Mahmoud Khalil Al-Husary", "Tempo pelan • Belajar tajwid dan anak", False),
    ("Sa'ad Al-Ghamidi", "Irama jiharkah • Tempo sedang", True),
    ("Abdulrahman As-Sudais", "Tempo sedang • Mendengar harian", False),
    ("Muhammad Siddiq Al-Minshawi", "Tempo pelan • Hafalan", False),
    ("Maher Al-Muaiqly", "Tempo sedang • Mendengar harian", False),
    ("Abu Bakr Asy-Syatiri", "Tempo sedang • Hafalan dan pemula", False),
]


def closed(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(420)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Rincian murottal")
    y = 76
    rr(d, PAD, y, W - 2 * PAD, 300, 22, p["card"])
    draw_icon(d, "headphones", dp(PAD + 28), dp(y + 26), 22, p["teal"])
    txt(d, PAD + 46, y + 15, "Murottal", 15.5, p["ink"], True)
    txt(d, PAD + 16, y + 52, "Pilih qari", 13, p["ink"], True)
    bg = (36, 64, 46) if dark else (223, 243, 228)
    rr(d, PAD + 16, y + 80, W - 2 * PAD - 32, 60, 18, bg)
    d.ellipse([dp(PAD + 28), dp(y + 90), dp(PAD + 68), dp(y + 130)],
              fill=p["teal"])
    draw_icon(d, "headphones", dp(PAD + 48), dp(y + 110), 20, WHITE)
    txt(d, PAD + 78, y + 91, "Sa'ad Al-Ghamidi", 13.5, p["ink"], True)
    txt(d, PAD + 78, y + 113, "Irama jiharkah • Tempo sedang", 10.5,
        p["muted"])
    # chevron down
    cx, cy = W - PAD - 36, y + 110
    d.line([dp(cx - 7), dp(cy - 3), dp(cx), dp(cy + 4), dp(cx + 7),
            dp(cy - 3)], fill=p["teal"], width=dp(2))
    txt(d, PAD + 16, y + 158,
        "20 qari, ketuk untuk memilih.", 11.5, p["muted"])
    txt(d, PAD + 16, y + 196, "Murottal anak-anak", 13, p["ink"], True)
    txt(d, PAD + 16, y + 220,
        "Bacaan pelan untuk ditirukan anak.", 11.5, p["muted"])
    save(img, "qiblatku-preview-qari-dropdown-v221-320dp"
         + ("-gelap" if dark else "") + ".png")


def opened(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(700)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    # lembar pilihan di tengah
    x, y, w, h = PAD, 40, W - 2 * PAD, 620
    rr(d, x, y, w, h, 28, p["card"])
    d.ellipse([dp(x + 20), dp(y + 18), dp(x + 68), dp(y + 66)],
              fill=p["soft"])
    draw_icon(d, "headphones", dp(x + 44), dp(y + 42), 24, p["teal"])
    txt(d, x + 80, y + 30, "Pilih qari", 18, p["ink"], True)
    rr(d, x + w - 64, y + 18, 44, 44, 14,
       (70, 60, 40) if dark else (241, 228, 200))
    draw_icon(d, "x", dp(x + w - 42), dp(y + 40), 20, p["muted"])
    rr(d, x + 20, y + 84, w - 40, 46, 14,
       (70, 60, 40) if dark else (241, 228, 200))
    txt(d, x + 34, y + 98, "Cari nama qari atau jiharkah", 12.5,
        p["muted"])
    cy = y + 144
    for name, desc, selected in OPEN_ROWS:
        bg = (36, 64, 46) if (dark and selected) else \
            (223, 243, 228) if selected else \
            (44, 40, 32) if dark else (244, 248, 247)
        rr(d, x + 20, cy, w - 40, 54, 16, bg)
        txt(d, x + 32, cy + 9, name, 12.5, p["ink"], selected)
        txt(d, x + 32, cy + 30, desc, 10, p["muted"])
        if selected:
            draw_icon(d, "check", dp(x + w - 40), dp(cy + 27), 20,
                      p["teal"])
        cy += 60
    txt(d, x + 20, cy + 6, "Gulir untuk 13 qari lainnya.", 11,
        p["muted"])
    save(img, "qiblatku-preview-qari-terbuka-v221-320dp"
         + ("-gelap" if dark else "") + ".png")


if __name__ == "__main__":
    closed(LIGHT)
    closed(DARK, dark=True)
    opened(LIGHT)
    opened(DARK, dark=True)
