#!/usr/bin/env python3
"""Pratinjau v2.1.1 320dp terang/gelap.

Mockup setia-metrik: ayat panjang tampil utuh menyambung dengan
warna per kata utuh (tanpa kotak, huruf tidak pecah), mode Anak
dan Pemula dengan kartu Murottal anak-anak dan tombol dengar
besar.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon
from make_preview_v02 import rr, txt, txt_c
from make_preview_v101 import DARK, LIGHT, save
from make_preview_v210 import (
    W, PAD, WHITE, NUN, MAD, QAL, TAF, header, button,
    colored_ayah, legend, mode_selector, stars, steps, surah_grid,
)


def ayat_panjang(p, dark=False):
    img_h = 860
    from PIL import Image, ImageDraw
    img = Image.new("RGB", (dp(W), dp(img_h)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Al-Baqarah")
    txt(d, PAD + 54, 64, "Surah ke-2 • Sapi Betina • 286 ayat",
        12, p["muted"])
    w = (W - 2 * PAD - 8) / 2
    button(d, PAD, 96, w, "Warna tajwid: nyala", p["teal_bg"])
    button(d, PAD + w + 8, 96, w, "Tema baca", p["teal_bg"])
    y = legend(d, p, 160) + 12
    # Tutup keterangan lama mockup dengan wording v2.1.1.
    rr(d, PAD + 14, 188, W - 2 * PAD - 28, 24, 6, p["card"])
    txt(d, PAD + 16, 192, "Warna pada kata, ayat tetap utuh",
        11.5, p["muted"])
    # Kartu ayat panjang: tinggi menyesuaikan, kalimat utuh
    # menyambung per baris, warna pada kata utuh saja.
    card_h = 330
    rr(d, PAD, y, W - 2 * PAD, card_h, 20, p["card"])
    txt(d, PAD + 18, y + 14, "2:2 • Sedang dibaca", 12.5,
        p["teal"], True)
    rr(d, W - PAD - 62, y + 10, 44, 44, 14, p["teal_bg"])
    draw_icon(d, "pause", dp(W - PAD - 40), dp(y + 32), 20, WHITE)
    ink = p["ink"]
    lines = [
        [("ذَٰلِكَ", MAD), ("ٱلْكِتَٰبُ", MAD), ("لَا", MAD)],
        [("رَيْبَ", TAF), ("ۛ", ink), ("فِيهِ", MAD), ("ۛ", ink)],
        [("هُدًى", NUN), ("لِّلْمُتَّقِينَ", QAL)],
    ]
    ly = y + 62
    for line in lines:
        colored_ayah(d, ly, line, size=30)
        ly += 62
    txt(d, PAD + 18, ly + 6,
        "Kitab ini tidak ada keraguan padanya;",
        13.5, p["muted"])
    txt(d, PAD + 18, ly + 28,
        "petunjuk bagi yang bertakwa,",
        13.5, p["muted"])
    txt(d, PAD, y + card_h + 14,
        "Ayat tampil utuh menyambung. Warna pada kata",
        12, p["muted"])
    txt(d, PAD, y + card_h + 34,
        "hanya membantu melihat hukum bacaannya.",
        12, p["muted"])
    save(img, "qiblatku-preview-ayat-utuh-v211-320dp" +
         ("-gelap.png" if dark else ".png"))


def kids_card(d, p, y):
    rr(d, PAD, y, W - 2 * PAD, 132, 22, p["soft"])
    draw_icon(d, "headphones", dp(PAD + 28), dp(y + 28), 20, p["teal"])
    txt(d, PAD + 46, y + 18, "Murottal anak-anak", 15.5, p["ink"], True)
    lines = [
        "Bacaan pelan dan jelas untuk ditirukan anak:",
        "tempo diperlambat, surah pendek diulang",
        "tiga kali. Suaranya qari dewasa Mahmoud",
        "Khalil Al-Husary, bukan suara anak.",
    ]
    for i, line in enumerate(lines):
        txt(d, PAD + 18, y + 48 + i * 19, line, 12, p["muted"])
    return y + 132


def anak():
    from PIL import Image, ImageDraw
    p = LIGHT
    img = Image.new("RGB", (dp(W), dp(980)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Belajar")
    y = mode_selector(d, p, 70, 2) + 14
    txt(d, PAD, y, "Ayo membaca Al-Qur'an dengan gembira.",
        14, p["ink"])
    y += 30
    y = stars(d, p, y, "Bintangku", 3, 3) + 12
    y = steps(d, p, y, ["Baca 3 ayat bersama orang tua",
                        "Dengar 1 surah pendek",
                        "Kenali 4 huruf hijaiyah",
                        "Ulangi ayat favoritmu"], 2) + 14
    txt(d, PAD, y, "Surah pendekku", 16, p["ink"], True)
    y += 30
    y = kids_card(d, p, y) + 10
    surah_grid(d, p, y, True)
    save(img, "qiblatku-preview-mode-anak-v211-320dp.png")


def pemula():
    from PIL import Image, ImageDraw
    p = DARK
    img = Image.new("RGB", (dp(W), dp(980)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Belajar")
    y = mode_selector(d, p, 70, 1) + 14
    txt(d, PAD, y, "Baru mulai membaca Al-Qur'an?", 14, p["ink"])
    txt(d, PAD, y + 22, "Ikuti langkah kecil ini.", 13, p["muted"])
    y += 56
    y = stars(d, p, y, "Capaian belajarku", 7, 2) + 12
    y = steps(d, p, y, ["Baca 5 ayat pelan-pelan",
                        "Dengar murottal 1 surah pendek",
                        "Selesaikan 1 pelajaran tajwid",
                        "Baca arti 1 ayat yang disukai"], 1) + 14
    txt(d, PAD, y, "Surah pendek pilihan", 16, p["ink"], True)
    y += 30
    y = kids_card(d, p, y) + 10
    surah_grid(d, p, y, True)
    save(img, "qiblatku-preview-mode-pemula-v211-320dp-gelap.png")


if __name__ == "__main__":
    ayat_panjang(LIGHT)
    ayat_panjang(DARK, dark=True)
    anak()
    pemula()
