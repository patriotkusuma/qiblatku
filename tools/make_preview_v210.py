#!/usr/bin/env python3
"""Pratinjau v2.1 Al-Qur'an 320dp terang/gelap.

Mockup setia-metrik (bukan tangkapan layar perangkat): layar baca
dengan warna tajwid dan legenda, dialog tema baca biru malam,
mode Anak kartu besar berbintang, dan mode Pemula.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon
from make_preview_v02 import rr, txt, txt_c
from make_preview_v101 import DARK, LIGHT, arabic, save, AMIRI
from PIL import Image, ImageDraw, ImageFont

W, PAD = 320, 16
WHITE = (255, 255, 255)
NUN = (192, 57, 43)
MAD = (26, 111, 181)
QAL = (185, 119, 14)
TAF = (30, 132, 73)
MIM = (125, 60, 152)
WAQ = (97, 106, 107)


def header(d, p, title):
    rr(d, PAD, 14, 44, 44, 14, p["card"])
    draw_icon(d, "chevron-left", dp(PAD + 22), dp(36), 22, p["ink"])
    txt(d, PAD + 56, 24, title, 19, p["ink"], True)


def button(d, x, y, w, label, bg, fg=WHITE):
    rr(d, x, y, w, 52, 16, bg)
    txt_c(d, x + w / 2, y + 16, label, 13, fg, True)


def colored_ayah(d, y, words, size=27):
    """Gambar kata Arab kanan-ke-kiri, tiap kata berwarna sendiri."""
    f = ImageFont.truetype(AMIRI, int(size * 2))
    space = dp(8)
    widths = []
    for word, _ in words:
        widths.append(d.textlength(word, font=f, direction="rtl",
                                   language="ar"))
    total = sum(widths) + space * (len(words) - 1)
    x = dp(W - PAD - 16)
    # Bila terlalu lebar, kecilkan jarak saja; kata tetap terbaca.
    for (word, color), wpx in zip(words, widths):
        d.text((x, dp(y)), word, font=f, fill=color, anchor="ra",
               direction="rtl", language="ar")
        x -= wpx + space
    return total


def legend(d, p, y):
    rr(d, PAD, y, W - 2 * PAD, 168, 20, p["card"])
    txt(d, PAD + 16, y + 12, "Arti warna tajwid", 14.5, p["ink"], True)
    txt(d, PAD + 16, y + 34, "Ketuk warna atau huruf berwarna",
        11.5, p["muted"])
    items = [(NUN, "Nun sakinah"), (MIM, "Mim sakinah"),
             (MAD, "Mad panjang"), (QAL, "Qalqalah"),
             (TAF, "Tafkhim tebal"), (WAQ, "Tanda waqaf")]
    for i, (color, label) in enumerate(items):
        col, row = i % 2, i // 2
        x = PAD + 16 + col * ((W - 2 * PAD - 32) / 2 + 4) - (4 if col else 0)
        w = (W - 2 * PAD - 32 - 8) / 2
        yy = y + 58 + row * 36
        rr(d, x, yy, w, 30, 12, p["bg"])
        d.ellipse([dp(x + 8), dp(yy + 8), dp(x + 22), dp(yy + 22)],
                  fill=color)
        txt(d, x + 28, yy + 7, label, 10.5, p["ink"], True)
    return y + 168


def baca(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(800)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Al-Falaq")
    txt(d, PAD + 54, 64, "Surah ke-113 • Waktu Subuh • 5 ayat",
        12, p["muted"])
    rr(d, PAD, 90, W - 2 * PAD, 124, 22, p["dark_green"])
    arabic(d, W / 2, 98, "الفلق", 30, WHITE)
    arabic(d, W / 2, 146, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", 21, WHITE)
    txt_c(d, W / 2, 188, "Basmalah pembuka surah, bukan ayat",
          11, (207, 232, 216))
    w = (W - 2 * PAD - 8) / 2
    button(d, PAD, 226, w, "Huruf Arab", p["teal_bg"])
    button(d, PAD + w + 8, 226, w, "Arti: tampil", p["teal_bg"])
    button(d, PAD, 286, w, "Warna tajwid: nyala", p["teal_bg"])
    button(d, PAD + w + 8, 286, w, "Tema baca", p["teal_bg"])
    y = legend(d, p, 350) + 12
    # Kartu ayat berwarna
    rr(d, PAD, y, W - 2 * PAD, 196, 20, p["card"])
    txt(d, PAD + 16, y + 12, "113:1", 12.5, p["teal"], True)
    rr(d, W - PAD - 60, y + 8, 44, 44, 14, p["teal_bg"])
    draw_icon(d, "play", dp(W - PAD - 38), dp(y + 30), 20, WHITE)
    ink = p["ink"]
    colored_ayah(d, y + 52, [
        ("قُلْ", QAL), ("أَعُوذُ", ink), ("بِرَبِّ", ink),
        ("ٱلْفَلَقِ", QAL)])
    txt(d, PAD + 16, y + 118,
        "Katakanlah, Aku berlindung kepada",
        13.5, p["muted"])
    txt(d, PAD + 16, y + 138, "Tuhan yang menguasai subuh,", 13.5, p["muted"])
    rr(d, PAD, y + 208, W - 2 * PAD, 150, 20, p["card"])
    txt(d, PAD + 16, y + 220, "113:2", 12.5, p["teal"], True)
    colored_ayah(d, y + 252, [
        ("مِن", NUN), ("شَرِّ", ink), ("مَا", MAD), ("خَلَقَ", QAL)])
    txt(d, PAD + 16, y + 318, "dari kejahatan makhluk yang Dia",
        13.5, p["muted"])
    save(img, "qiblatku-preview-quran-warna-v210-320dp" +
         ("-gelap.png" if dark else ".png"))


def tema():
    # Dialog tema baca di atas latar biru malam.
    bg = (14, 27, 46)
    card = (22, 40, 63)
    ink = (234, 242, 255)
    muted = (169, 188, 214)
    img = Image.new("RGB", (dp(W), dp(700)), bg)
    d = ImageDraw.Draw(img, "RGBA")
    rr(d, PAD, 30, W - 2 * PAD, 640, 24, card)
    txt(d, PAD + 20, 48, "Tema baca", 19, ink, True)
    txt(d, PAD + 20, 84, "Tema warna", 13, muted, True)
    themes = [("Bawaan aplikasi", (251, 243, 226), False),
              ("Kertas krem", (251, 243, 226), False),
              ("Hijau lembut", (231, 243, 234), False),
              ("Biru malam", (14, 27, 46), True),
              ("Kontras tinggi", WHITE, False),
              ("Anak ceria", (255, 243, 224), False)]
    y = 108
    for name, sw, sel in themes:
        rr(d, PAD + 20, y, W - 2 * PAD - 40, 52, 16,
           (30, 58, 42) if sel else bg)
        d.ellipse([dp(PAD + 32), dp(y + 12), dp(PAD + 60), dp(y + 40)],
                  fill=sw)
        txt(d, PAD + 72, y + 16, name, 14.5, ink, True)
        if sel:
            draw_icon(d, "check", dp(W - PAD - 42), dp(y + 26), 22,
                      (126, 214, 165))
        y += 60
    txt(d, PAD + 20, y + 6, "Ukuran huruf Arab", 13, muted, True)
    y += 34
    for i, label in enumerate(["22", "26", "30", "34", "38"]):
        w = (W - 2 * PAD - 40 - 24) / 5
        x = PAD + 20 + i * (w + 6)
        sel = i == 1
        rr(d, x, y, w, 44, 14, (11, 107, 116) if sel else bg)
        txt_c(d, x + w / 2, y + 13, label, 12.5,
              WHITE if sel else ink, True)
    txt(d, PAD + 20, y + 58, "Ukuran huruf arti (latin)", 13,
        muted, True)
    y += 86
    for i, label in enumerate(["Kecil", "Sedang", "Besar", "Terbesar"]):
        w = (W - 2 * PAD - 40 - 18) / 4
        x = PAD + 20 + i * (w + 6)
        sel = i == 1
        rr(d, x, y, w, 44, 14, (11, 107, 116) if sel else bg)
        txt_c(d, x + w / 2, y + 13, label, 10.5,
              WHITE if sel else ink, True)
    txt(d, PAD + 20, y + 58, "Jarak baris Arab", 13, muted, True)
    save(img, "qiblatku-preview-tema-baca-v210-320dp-gelap.png")


def mode_selector(d, p, y, selected):
    rr(d, PAD, y, W - 2 * PAD, 60, 18, p["card"])
    for i, label in enumerate(["Biasa", "Pemula", "Anak"]):
        w = (W - 2 * PAD - 12 - 12) / 3
        x = PAD + 6 + i * (w + 6)
        sel = i == selected
        if sel:
            rr(d, x, y + 6, w, 48, 14, p["teal_bg"])
        txt_c(d, x + w / 2, y + 20, label, 14,
              WHITE if sel else p["teal"], True)
    return y + 60


def stars(d, p, y, title, total, filled):
    rr(d, PAD, y, W - 2 * PAD, 108, 22, p["sel"])
    txt(d, PAD + 18, y + 14, title, 15.5, p["ink"], True)
    for i in range(5):
        draw_icon(d, "star", dp(PAD + 34 + i * 34), dp(y + 62), 30,
                  (201, 138, 27) if i < filled else (201, 191, 169))
    txt(d, PAD + 210, y + 50, f"{total} bintang", 14, p["ink"], True)
    txt(d, PAD + 18, y + 84, "Bagus, teruskan sedikit demi sedikit.",
        12.5, p["muted"])
    return y + 108


def steps(d, p, y, items, done_count):
    rr(d, PAD, y, W - 2 * PAD, 52 + len(items) * 52, 22, p["card"])
    txt(d, PAD + 18, y + 14, "Langkah baca hari ini", 15.5,
        p["ink"], True)
    yy = y + 46
    for i, label in enumerate(items):
        done = i < done_count
        rr(d, PAD + 18, yy + 6, 32, 32, 10,
           p["teal_bg"] if done else p["soft"])
        if done:
            draw_icon(d, "check", dp(PAD + 34), dp(yy + 22), 20, WHITE)
        txt(d, PAD + 62, yy + 12, label, 13.5, p["ink"], done)
        yy += 52
    return yy + 6


def surah_grid(d, p, y, big_play):
    data = [("الإخلاص", "Al-Ikhlash", "4 ayat", (223, 243, 228)),
            ("الفلق", "Al-Falaq", "5 ayat", (255, 243, 214)),
            ("الناس", "An-Nas", "6 ayat", (227, 217, 247)),
            ("الكوثر", "Al-Kautsar", "3 ayat", (253, 232, 232))]
    if p["bg"][0] < 100:
        data = [(a, b, c, p["card"]) for a, b, c, _ in data]
    h = 168 if big_play else 108
    for i, (ar, name, count, bg) in enumerate(data):
        col, row = i % 2, i // 2
        w = (W - 2 * PAD - 10) / 2
        x = PAD + col * (w + 10)
        yy = y + row * (h + 10)
        rr(d, x, yy, w, h, 20, bg)
        arabic(d, x + w / 2, yy + 10, ar, 24, p["green"])
        txt_c(d, x + w / 2, yy + 56, name, 14.5, p["ink"], True)
        txt_c(d, x + w / 2, yy + 78, count, 12, p["muted"])
        if big_play:
            d.ellipse([dp(x + w / 2 - 28), dp(yy + 102),
                       dp(x + w / 2 + 28), dp(yy + 158)],
                      fill=p["teal_bg"])
            draw_icon(d, "play", dp(x + w / 2), dp(yy + 130), 26, WHITE)
    return y + 2 * h + 10


def anak():
    p = LIGHT
    img = Image.new("RGB", (dp(W), dp(920)), p["bg"])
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
    y = surah_grid(d, p, y, True) + 14
    txt(d, PAD, y, "Huruf hijaiyah", 16, p["ink"], True)
    y += 30
    for i, (letter, name) in enumerate(
            [("ا", "Alif"), ("ب", "Ba"), ("ت", "Ta"), ("ث", "Tsa")]):
        w = (W - 2 * PAD - 24) / 4
        x = PAD + i * (w + 8)
        rr(d, x, y, w, 84, 18, [(223, 243, 228), (255, 243, 214),
                                (227, 217, 247), (253, 232, 232)][i])
        arabic(d, x + w / 2, y + 8, letter, 30, p["green"])
        txt_c(d, x + w / 2, y + 56, name, 12, p["ink"], True)
    save(img, "qiblatku-preview-mode-anak-v210-320dp.png")


def pemula():
    p = DARK
    img = Image.new("RGB", (dp(W), dp(860)), p["bg"])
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
    y = surah_grid(d, p, y, False) + 14
    txt(d, PAD, y, "Kenali huruf dan harakat", 16, p["ink"], True)
    y += 32
    for title in ["Fathah, kasrah, dammah", "Sukun (mati)", "Tanwin"]:
        rr(d, PAD, y, W - 2 * PAD, 64, 20, p["card"])
        d.ellipse([dp(PAD + 14), dp(y + 10), dp(PAD + 58), dp(y + 54)],
                  fill=p["soft"])
        draw_icon(d, "book-open", dp(PAD + 36), dp(y + 32), 22, p["teal"])
        txt(d, PAD + 70, y + 12, title, 14.5, p["ink"], True)
        txt(d, PAD + 70, y + 36, "Ketuk untuk belajar pelan-pelan",
            11.5, p["muted"])
        y += 74
    save(img, "qiblatku-preview-mode-pemula-v210-320dp-gelap.png")


if __name__ == "__main__":
    baca(LIGHT)
    baca(DARK, dark=True)
    tema()
    anak()
    pemula()
