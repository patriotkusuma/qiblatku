#!/usr/bin/env python3
"""Pratinjau v2.1.2 320dp terang/gelap.

Mockup setia-metrik: alert informasi tajwid desain Qiblatku
dengan potongan ayat utuh dari kanan, layar baca ayat panjang
jarak baris rapat 1,45, dan do'a Arab rata kanan.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon
from make_preview_v02 import rr, txt, txt_c
from make_preview_v101 import DARK, LIGHT, save
from make_preview_v210 import (
    W, PAD, WHITE, NUN, MAD, QAL, TAF, header, button, colored_ayah,
)
from PIL import Image, ImageDraw


def alert_tajwid(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(880)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    # Latar layar baca yang diredupkan.
    d.rectangle([0, 0, dp(W), dp(880)], fill=(0, 0, 0, 90))
    # Cangkang alert Qiblatku.
    x, y, w, h = PAD, 26, W - 2 * PAD, 828
    rr(d, x, y, w, h, 28, p["card"])
    # Kepala: ikon lingkaran, judul, tutup.
    d.ellipse([dp(x + 20), dp(y + 18), dp(x + 68), dp(y + 66)],
              fill=p["soft"])
    draw_icon(d, "book-open", dp(x + 44), dp(y + 42), 24, p["teal"])
    txt(d, x + 80, y + 30, "Ikhfa", 18, p["ink"], True)
    rr(d, x + w - 64, y + 20, 44, 44, 14, p["soft"])
    draw_icon(d, "x", dp(x + w - 42), dp(y + 42), 20, p["muted"])
    cy = y + 80
    # Chip kelompok hukum.
    rr(d, x + 20, cy, 190, 32, 16, p["bg"])
    d.ellipse([dp(x + 32), dp(cy + 9), dp(x + 46), dp(cy + 23)],
              fill=NUN)
    txt(d, x + 54, cy + 8, "Nun sakinah & tanwin", 11, p["ink"], True)
    cy += 44
    txt(d, x + 20, cy, "Nun mati atau tanwin bertemu huruf",
        13, p["ink"])
    txt(d, x + 20, cy + 20, "berikutnya: bisa jelas, melebur,",
        13, p["ink"])
    txt(d, x + 20, cy + 40, "berubah jadi mim, atau samar.",
        13, p["ink"])
    cy += 72
    txt(d, x + 20, cy, "Ayatnya", 12, p["teal"], True)
    cy += 24
    # Kartu potongan ayat utuh dari kanan, kata hukum berwarna.
    rr(d, x + 20, cy, w - 40, 118, 20, p["bg"])
    ink = p["ink"]
    # colored_ayah menggambar dari kanan W-PAD-16; sesuaikan
    # dengan tepi kanan kartu alert.
    words = [("مِن", NUN), ("شَرِّ", ink), ("مَا", MAD), ("خَلَقَ", QAL)]
    from PIL import ImageFont
    from make_preview_v101 import AMIRI
    f = ImageFont.truetype(AMIRI, 56)
    xx = dp(x + w - 36)
    for word, color in words:
        d.text((xx, dp(cy + 14)), word, font=f, fill=color,
               anchor="ra", direction="rtl", language="ar")
        xx -= d.textlength(word, font=f, direction="rtl",
                           language="ar") + dp(8)
    txt(d, x + 36, cy + 84, "QS. Al-Falaq ayat 2", 12, p["muted"], True)
    cy += 132
    draw_icon(d, "headphones", dp(x + 30), dp(cy + 10), 20, p["teal"])
    txt(d, x + 46, cy, "Cara membacanya", 15, p["ink"], True)
    cy += 34
    steps = [
        ["Nun mati atau tanwin dibaca samar,",
         "lidah tidak menempel penuh."],
        ["Sertai dengung ringan dari hidung,",
         "kira-kira dua ketukan."],
        ["Lalu masuk ke huruf berikutnya",
         "dengan lembut."],
    ]
    for i, lines in enumerate(steps):
        rr(d, x + 20, cy, w - 40, 58, 18, p["bg"])
        d.ellipse([dp(x + 34), dp(cy + 15), dp(x + 62), dp(cy + 43)],
                  fill=p["soft"])
        txt_c(d, x + 48, cy + 21, str(i + 1), 13, p["teal"], True)
        for j, line in enumerate(lines):
            txt(d, x + 74, cy + 12 + j * 19, line, 11.5, p["ink"])
        cy += 66
    cy += 4
    button(d, x + 20, cy, w - 40, "Dengar ayat ini", p["teal_bg"])
    cy += 64
    button(d, x + 20, cy, w - 40, "Buka pelajaran tajwid",
           p["teal_bg"])
    cy += 64
    button(d, x + 20, cy, w - 40, "Tutup", p["soft"], p["teal"])
    save(img, "qiblatku-preview-alert-tajwid-v212-320dp" +
         ("-gelap.png" if dark else ".png"))


def baca_rapat(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Al-Baqarah")
    txt(d, PAD + 54, 64, "Surah ke-2 • Sapi Betina • 286 ayat",
        12, p["muted"])
    y = 96
    rr(d, PAD, y, W - 2 * PAD, 300, 20, p["card"])
    txt(d, PAD + 18, y + 14, "2:2", 12.5, p["teal"], True)
    rr(d, W - PAD - 62, y + 10, 44, 44, 14, p["teal_bg"])
    draw_icon(d, "play", dp(W - PAD - 40), dp(y + 32), 20, WHITE)
    ink = p["ink"]
    # Jarak baris rapat 1,45: baris Arab berdekatan wajar,
    # harakat tetap utuh, mulai dari kanan.
    lines = [
        [("ذَٰلِكَ", MAD), ("ٱلْكِتَٰبُ", MAD), ("لَا", MAD)],
        [("رَيْبَ", TAF), ("ۛ", ink), ("فِيهِ", MAD), ("ۛ", ink)],
        [("هُدًى", NUN), ("لِّلْمُتَّقِينَ", QAL)],
    ]
    ly = y + 62
    for line in lines:
        colored_ayah(d, ly, line, size=28)
        ly += 52
    txt(d, PAD + 18, ly + 16,
        "Kitab ini tidak ada keraguan padanya;", 13.5, p["muted"])
    txt(d, PAD + 18, ly + 38,
        "petunjuk bagi yang bertakwa,", 13.5, p["muted"])
    y += 318
    rr(d, PAD, y, W - 2 * PAD, 170, 20, p["card"])
    txt(d, PAD + 18, y + 14, "2:3", 12.5, p["teal"], True)
    colored_ayah(d, y + 52, [
        ("ٱلَّذِينَ", ink), ("يُؤْمِنُونَ", MAD), ("بِٱلْغَيْبِ", TAF)],
        size=28)
    txt(d, PAD + 18, y + 122,
        "yaitu mereka yang beriman kepada yang gaib,",
        13, p["muted"])
    save(img, "qiblatku-preview-baca-rapat-v212-320dp" +
         ("-gelap.png" if dark else ".png"))


def doa(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(640)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Do'a sebelum makan")
    y = 84
    rr(d, PAD, y, W - 2 * PAD, 300, 22, p["card"])
    ink = p["ink"]
    # Arab do'a rata kanan, jarak baris rapat.
    colored_ayah(d, y + 24, [
        ("بِسْمِ", ink), ("ٱللَّهِ", TAF), ("وَعَلَىٰ", MAD)], size=27)
    colored_ayah(d, y + 70, [
        ("بَرَكَةِ", ink), ("ٱللَّهِ", TAF)], size=27)
    txt(d, PAD + 18, y + 140, "Transliterasi", 12, p["teal"], True)
    txt(d, PAD + 18, y + 162,
        "Bismillahi wa 'ala barakatillah.", 13.5, ink)
    txt(d, PAD + 18, y + 196, "Terjemahan", 12, p["teal"], True)
    txt(d, PAD + 18, y + 218,
        "Dengan nama Allah dan atas berkah Allah.",
        13.5, ink)
    txt(d, PAD + 18, y + 256, "Rujukan: HR. Abu Dawud",
        12.5, p["muted"], True)
    save(img, "qiblatku-preview-doa-kanan-v212-320dp" +
         ("-gelap.png" if dark else ".png"))


if __name__ == "__main__":
    alert_tajwid(LIGHT)
    alert_tajwid(DARK, dark=True)
    baca_rapat(LIGHT)
    baca_rapat(DARK, dark=True)
    doa(LIGHT)
    doa(DARK, dark=True)
    print("pratinjau v2.1.2 selesai")
