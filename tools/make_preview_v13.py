#!/usr/bin/env python3
"""Pratinjau v1.3 Masjid Terdekat 320dp terang dan gelap (mockup)."""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import WHITE, dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD = 320, 16


def chip_row(d, p, y, labels, selected):
    w = (W - 2 * PAD - 6 * (len(labels) - 1)) / len(labels)
    for i, label in enumerate(labels):
        x = PAD + i * (w + 6)
        sel = label == selected
        rr(d, x, y, w, 44, 14, p["teal_bg"] if sel else p["soft"])
        txt_c(d, x + w / 2, y + 13, label, 13,
              WHITE if sel else p["teal"], True)
    return y + 44


def render(p, dark):
    img = Image.new("RGB", (dp(W), dp(1180)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Masjid Terdekat")
    txt(d, PAD, 76, "Cari masjid dan musholla di sekitar", 13.5, p["muted"])
    txt(d, PAD, 96, "lokasimu. Data peta terbuka bisa", 13.5, p["muted"])
    txt(d, PAD, 116, "belum lengkap di sebagian daerah.", 13.5, p["muted"])
    y = 152
    rr(d, PAD, y, W - 2 * PAD, 118, 20, p["card"])
    txt(d, PAD + 16, y + 14, "Mencari dari", 12.5, p["muted"], True)
    txt(d, PAD + 16, y + 36, "Ciledug, Kota Tangerang", 16, p["ink"], True)
    bw = (W - 2 * PAD - 32 - 8) / 2
    for i, label in enumerate(["GPS sekarang", "Lokasi tersimpan"]):
        x = PAD + 16 + i * (bw + 8)
        rr(d, x, y + 64, bw, 40, 14, p["teal_bg"])
        txt_c(d, x + bw / 2, y + 75, label, 12.5, WHITE, True)
    y += 134
    txt(d, PAD, y, "Jarak pencarian", 13, p["muted"], True)
    y = chip_row(d, p, y + 24, ["1 km", "2 km", "5 km", "10 km"], "2 km") + 14
    txt(d, PAD, y, "Tampilkan", 13, p["muted"], True)
    y = chip_row(d, p, y + 24, ["Semua", "Masjid", "Musholla"], "Semua") + 16
    rr(d, PAD, y, W - 2 * PAD, 52, 16, p["teal_bg"])
    draw_icon(d, "search", dp(PAD + 62), dp(y + 26), 18, WHITE)
    txt_c(d, W / 2 + 14, y + 16, "Cari masjid terdekat", 14, WHITE, True)
    y += 66
    # Peta skematik
    rr(d, PAD, y, W - 2 * PAD, 230, 20, p["soft"])
    cx, cy = W / 2, y + 115
    for frac in (0.33, 0.66, 1.0):
        r = 97 * frac
        d.ellipse([dp(cx - r), dp(cy - r), dp(cx + r), dp(cy + r)],
                  outline=p["muted"] + (90,), width=2)
    txt_c(d, cx, y + 6, "U", 12, p["muted"], True)
    points = [(40, -55, False), (-70, -30, True), (75, 35, False),
              (-45, 65, False), (15, 80, True), (-90, 20, False)]
    for dx, dy, musholla in points:
        color = (217, 111, 30) if musholla else p["teal_bg"]
        d.ellipse([dp(cx + dx - 7), dp(cy + dy - 7),
                   dp(cx + dx + 7), dp(cy + dy + 7)], fill=color)
        d.ellipse([dp(cx + dx - 3), dp(cy + dy - 3),
                   dp(cx + dx + 3), dp(cy + dy + 3)], fill=WHITE)
    d.ellipse([dp(cx - 9), dp(cy - 9), dp(cx + 9), dp(cy + 9)],
              fill=(201, 79, 131))
    d.ellipse([dp(cx - 4), dp(cy - 4), dp(cx + 4), dp(cy + 4)], fill=WHITE)
    y += 246
    txt(d, PAD, y, "28 tempat terdekat", 17, p["ink"], True)
    y += 34
    cards = [
        ("Masjid Al Muhadjirin", "Masjid • 320 m ke arah timur laut", True),
        ("Musholla Darul Hikmah", "Musholla • 540 m ke arah barat", False),
    ]
    for name, sub, fav in cards:
        rr(d, PAD, y, W - 2 * PAD, 118, 20, p["card"])
        txt(d, PAD + 16, y + 14, name, 15, p["ink"], True)
        rr(d, W - PAD - 60, y + 12, 44, 44, 14, p["seg"])
        draw_icon(d, "star", dp(W - PAD - 38), dp(y + 34), 20,
                  (154, 107, 18) if fav else p["muted"])
        txt(d, PAD + 16, y + 42, sub, 13, p["teal"], True)
        bw = (W - 2 * PAD - 32 - 8) / 2
        for i, label in enumerate(["Rute", "Rincian"]):
            x = PAD + 16 + i * (bw + 8)
            rr(d, x, y + 66, bw, 40, 14, p["teal_bg"])
            txt_c(d, x + bw / 2, y + 77, label, 13, WHITE, True)
        y += 130
    txt(d, PAD, y + 4, "Data peta © OpenStreetMap contributors",
        12, p["muted"], True)
    txt(d, PAD, y + 24, "(ODbL)", 12, p["muted"], True)
    save(img, "qiblatku-preview-masjid-v13-320dp" +
         ("-gelap" if dark else "") + ".png")


if __name__ == "__main__":
    render(LIGHT, False)
    render(DARK, True)
