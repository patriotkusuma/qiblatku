#!/usr/bin/env python3
"""Pratinjau v2.1.4 320dp terang/gelap: pilihan qari murottal.

Mockup setia-metrik kartu qari di panel murottal: nama,
irama terverifikasi, tempo, cocok untuk siapa. Sa'ad
Al-Ghamidi terpilih berlabel Irama jiharkah.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon
from make_preview_v02 import rr, txt
from make_preview_v101 import DARK, LIGHT, save
from make_preview_v210 import W, PAD, WHITE, header
from PIL import Image, ImageDraw

RECITERS = [
    ("Mishary Rashid Alafasy", "Tempo sedang • Mendengar harian", False),
    ("Mahmoud Khalil Al-Husary", "Tempo pelan • Belajar tajwid dan anak", False),
    ("Sa'ad Al-Ghamidi", "Irama jiharkah • Tempo sedang", True),
    ("", "Pemula dan hafalan", None),
    ("Abdulrahman As-Sudais", "Tempo sedang • Mendengar harian", False),
    ("Muhammad Siddiq Al-Minshawi", "Tempo pelan • Hafalan dan pemula", False),
    ("Maher Al-Muaiqly", "Tempo sedang • Mendengar harian", False),
]


def qari(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Al-Ikhlash")
    txt(d, PAD + 56, 48, "Surah ke-112 • 4 ayat", 11.5, p["muted"])
    y = 76
    rr(d, PAD, y, W - 2 * PAD, 640, 22, p["card"])
    draw_icon(d, "headphones", dp(PAD + 28), dp(y + 26), 22, p["teal"])
    txt(d, PAD + 46, y + 15, "Murottal", 15.5, p["ink"], True)
    txt(d, PAD + 16, y + 48, "Pilih qari", 13, p["ink"], True)
    cy = y + 76
    for name, desc, selected in RECITERS:
        if selected is None:
            txt(d, PAD + 16 + 50, cy - 22, desc, 11.5, p["muted"])
            continue
        h = 72 if name.startswith("Sa'ad") else 56
        bg = (36, 64, 46) if (dark and selected) else \
            (223, 243, 228) if selected else \
            (44, 40, 32) if dark else (244, 248, 247)
        rr(d, PAD + 16, cy, W - 2 * PAD - 32, h, 18, bg)
        circle = p["teal"] if selected else p["soft"]
        d.ellipse([dp(PAD + 28), dp(cy + 8), dp(PAD + 68),
                   dp(cy + 48)], fill=circle)
        draw_icon(d, "headphones", dp(PAD + 48), dp(cy + 28), 20,
                  WHITE if selected else p["teal"])
        txt(d, PAD + 78, cy + 9, name, 12.5, p["ink"], True)
        txt(d, PAD + 78, cy + 31, desc, 10, p["muted"])
        if selected:
            draw_icon(d, "check", dp(W - PAD - 34), dp(cy + 28), 20,
                      p["teal"])
        cy += h + 8
    txt(d, PAD + 16, cy + 2,
        "Kata yang sedang dibaca tersorot mengikuti bacaan.",
        11, p["muted"])
    save(img, "qiblatku-preview-qari-v214-320dp"
         + ("-gelap" if dark else "") + ".png")


if __name__ == "__main__":
    qari(LIGHT)
    qari(DARK, dark=True)
