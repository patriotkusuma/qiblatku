#!/usr/bin/env python3
"""Pratinjau v2.1.3 320dp terang/gelap.

Mockup setia-metrik: layar baca dengan sorotan kata per kata
saat murottal — kata yang sedang dibaca tersorot lembut di
dalam kalimat ayat yang utuh menyambung dari kanan, saklar
Sorotan kata menyala di panel murottal.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon
from make_preview_v02 import rr, txt, txt_c
from make_preview_v101 import DARK, LIGHT, save, AMIRI
from make_preview_v210 import W, PAD, WHITE, header, button
from PIL import Image, ImageDraw, ImageFont


def ayah_words(d, y, words, active, dark, size=27):
    """Kata Arab kanan-ke-kiri; kata aktif berlatar lembut."""
    f = ImageFont.truetype(AMIRI, int(size * 2))
    space = dp(9)
    x = dp(W - PAD - 18)
    for index, word in enumerate(words):
        wpx = d.textlength(word, font=f, direction="rtl",
                           language="ar")
        if index == active:
            bg = (20, 83, 45) if dark else (252, 233, 168)
            d.rounded_rectangle(
                [x - wpx - dp(5), dp(y) + dp(4),
                 x + dp(5), dp(y) + dp(52)],
                radius=dp(10), fill=bg)
            color = (234, 247, 238) if dark else (74, 47, 0)
        else:
            color = None
        d.text((x, dp(y)), word, font=f,
               fill=color or (243, 236, 220) if dark
               else color or (46, 42, 35),
               anchor="ra", direction="rtl", language="ar")
        x -= wpx + space


def baca(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Al-Ikhlash")
    txt(d, PAD + 56, 48, "Surah ke-112 • 4 ayat", 11.5, p["muted"])
    # Panel murottal ringkas.
    y = 76
    rr(d, PAD, y, W - 2 * PAD, 196, 22, p["card"])
    draw_icon(d, "headphones", dp(PAD + 28), dp(y + 26), 22,
              p["teal"])
    txt(d, PAD + 46, y + 15, "Murottal", 15.5, p["ink"], True)
    txt(d, PAD + 16, y + 46, "Al-Ikhlash • Ayat 1 dari 4",
        12.5, p["teal"], True)
    # Kontrol putar.
    labels = [("skip-back", "Sebelum"), ("pause", "Jeda"),
              ("skip-forward", "Berikut"), ("square", "Berhenti")]
    bw = (W - 2 * PAD - 32 - 18) / 4
    for i, (icon_name, label) in enumerate(labels):
        x = PAD + 16 + i * (bw + 6)
        bg = p["teal"] if i == 1 else p["soft"]
        fg = WHITE if i == 1 else p["teal"]
        rr(d, x, y + 74, bw, 58, 16, bg)
        draw_icon(d, icon_name, dp(x + bw / 2), dp(y + 96), 22, fg)
        txt_c(d, x + bw / 2, y + 112, label, 10.5, fg, True)
    # Saklar sorotan kata menyala.
    txt(d, PAD + 16, y + 146, "Sorotan kata saat murottal",
        13, p["ink"], True)
    rr(d, W - PAD - 64, y + 140, 48, 28, 14, p["teal"])
    d.ellipse([dp(W - PAD - 42), dp(y + 144),
               dp(W - PAD - 20), dp(y + 166)], fill=WHITE)
    txt(d, PAD + 16, y + 172,
        "Kata yang sedang dibaca tersorot mengikuti bacaan.",
        10.5, p["muted"])
    # Kartu ayat 1 sedang dibaca, kata ketiga tersorot.
    y = 288
    rr(d, PAD, y, W - 2 * PAD, 158, 20,
       (36, 48, 38) if dark else (223, 243, 228))
    txt(d, PAD + 16, y + 14, "112:1 • Sedang dibaca", 12,
        p["teal"], True)
    ayah_words(d, y + 40,
               ["قُلْ", "هُوَ", "ٱللَّهُ", "أَحَدٌ"], 2, dark)
    txt(d, PAD + 16, y + 106,
        "Katakanlah (Muhammad), Dialah Allah,", 12, p["muted"])
    txt(d, PAD + 16, y + 124, "Yang Maha Esa.", 12, p["muted"])
    # Kartu ayat 2.
    y = 452
    rr(d, PAD, y, W - 2 * PAD, 130, 20, p["card"])
    txt(d, PAD + 16, y + 14, "112:2", 12, p["teal"], True)
    ayah_words(d, y + 40, ["ٱللَّهُ", "ٱلصَّمَدُ"], -1, dark)
    txt(d, PAD + 16, y + 100, "Allah tempat meminta segala sesuatu.",
        12, p["muted"])
    # Kartu ayat 3.
    y = 596
    rr(d, PAD, y, W - 2 * PAD, 130, 20, p["card"])
    txt(d, PAD + 16, y + 14, "112:3", 12, p["teal"], True)
    ayah_words(d, y + 40,
               ["لَمْ", "يَلِدْ", "وَلَمْ", "يُولَدْ"], -1, dark)
    txt(d, PAD + 16, y + 100,
        "(Allah) tidak beranak dan tidak pula diperanakkan.",
        12, p["muted"])
    save(img, "qiblatku-preview-murottal-kata-v213-320dp"
         + ("-gelap" if dark else "") + ".png")


if __name__ == "__main__":
    baca(LIGHT)
    baca(DARK, dark=True)
