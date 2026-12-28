#!/usr/bin/env python3
"""Pratinjau v2.2 redesign 320dp terang/gelap.

Mockup setia-metrik: layar baca ayat langsung terlihat dengan
kepala surah ringkas, satu tombol Atur bacaan, bilah murottal
ringkas di bawah; lembar bawah Atur bacaan; halaman rincian
murottal; widget kecil dan jadwal pagi/siang/sore/malam/Ramadhan
berilustrasi masjid besar.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import ROOT, dp, draw_icon
from make_preview_v02 import rr, txt, txt_c
from make_preview_v101 import DARK, LIGHT, arabic, save
from make_preview_v210 import W, PAD, WHITE, header, colored_ayah, legend, QAL, NUN, MAD
from PIL import Image, ImageDraw

GOLD = (242, 179, 61)
ONGOLD = (23, 59, 42)
DARKGREEN = (31, 92, 70)


def ayah_card(d, p, y, label, words, arti):
    rr(d, PAD, y, W - 2 * PAD, 140, 20, p["card"])
    txt(d, PAD + 16, y + 12, label, 12.5, p["teal"], True)
    rr(d, W - PAD - 112, y + 8, 44, 44, 14, p["teal_bg"])
    draw_icon(d, "play", dp(W - PAD - 90), dp(y + 30), 20, WHITE)
    rr(d, W - PAD - 60, y + 8, 44, 44, 14, p["seg"])
    draw_icon(d, "pin", dp(W - PAD - 38), dp(y + 30), 20, p["muted"])
    colored_ayah(d, y + 52, words, 25)
    txt(d, PAD + 16, y + 106, arti, 12.5, p["muted"])
    return y + 140


def mini_bar(d, p, y):
    rr(d, 12, y, W - 24, 72, 22, DARKGREEN)
    d.ellipse([dp(22), dp(y + 8), dp(78), dp(y + 64)], fill=GOLD)
    draw_icon(d, "play", dp(50), dp(y + 36), 26, ONGOLD)
    txt(d, 90, y + 14, "An-Nisa' ayat 1", 14.5, WHITE, True)
    txt(d, 90, y + 38, "Sa'ad Al-Ghamidi", 11,
        (207, 232, 216))
    rr(d, W - 92, y + 12, 68, 48, 14, (23, 80, 58))
    txt_c(d, W - 58, y + 28, "Rincian", 12.5, WHITE, True)


def baca(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(720)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "An-Nisa'")
    txt(d, PAD + 54, 62, "Surah ke-4 • Wanita • 176 ayat • Madaniyah",
        11, p["muted"])
    # Kepala surah ringkas satu strip.
    rr(d, PAD, 86, W - 2 * PAD, 96, 20, DARKGREEN)
    arabic(d, PAD + 70, 90, "النساء", 22, WHITE)
    arabic(d, PAD + 88, 120, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
           16, WHITE)
    txt(d, PAD + 16, 156, "Basmalah pembuka, bukan ayat", 9.5,
        (207, 232, 216))
    txt_c(d, W - PAD - 34, 104, "Ayat 1-20", 12, WHITE, True)
    txt_c(d, W - PAD - 34, 124, "dari 176", 11, WHITE)
    # Satu tombol Atur bacaan.
    rr(d, PAD, 194, W - 2 * PAD, 48, 16, p["card"])
    draw_icon(d, "settings", dp(W / 2 - 62), dp(218), 19, p["teal"])
    txt_c(d, W / 2 + 8, 209, "Atur bacaan", 14, p["teal"], True)
    ink = p["ink"]
    y = ayah_card(d, p, 254, "4:1", [
        ("يَٰٓأَيُّهَا", MAD), ("ٱلنَّاسُ", ink),
        ("ٱتَّقُوا۟", ink), ("رَبَّكُمُ", ink)],
        "Wahai manusia, bertakwalah kepada Tuhanmu...")
    y = ayah_card(d, p, y + 10, "4:2", [
        ("وَءَاتُوا۟", MAD), ("ٱلْيَتَٰمَىٰٓ", ink),
        ("أَمْوَٰلَهُمْ", ink)],
        "Berikanlah kepada anak yatim harta mereka...")
    mini_bar(d, p, 720 - 88)
    # Navigasi bawah.
    rr(d, PAD, 720 - 8, W - 2 * PAD, 8, 4, DARKGREEN)
    save(img, "qiblatku-preview-baca-v220-320dp" +
         ("-gelap.png" if dark else ".png"))


def switch(d, p, x, y, on=True):
    bg = p["teal_bg"] if on else p["seg"]
    rr(d, x, y, 52, 30, 15, bg)
    cx = x + 37 if on else x + 15
    d.ellipse([dp(cx - 11), dp(y + 4), dp(cx + 11), dp(y + 26)],
              fill=WHITE)


def lembar(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(720)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "An-Nisa'")
    y = ayah_card(d, p, 86, "4:1", [
        ("يَٰٓأَيُّهَا", MAD), ("ٱلنَّاسُ", p["ink"]),
        ("ٱتَّقُوا۟", p["ink"])],
        "Wahai manusia, bertakwalah...")
    d.rectangle([0, dp(240), dp(W), dp(720)], fill=(0, 0, 0, 110))
    rr(d, 0, 268, W, 452, 28, p["card"])
    rr(d, W / 2 - 22, 278, 44, 5, 3, p["seg"])
    d.ellipse([dp(PAD + 20), dp(296), dp(PAD + 64), dp(340)],
              fill=p["soft"])
    draw_icon(d, "settings", dp(PAD + 42), dp(318), 22, p["teal"])
    txt(d, PAD + 76, 306, "Atur bacaan", 17, p["ink"], True)
    rr(d, W - PAD - 44, 296, 44, 44, 14, p["seg"])
    draw_icon(d, "x", dp(W - PAD - 22), dp(318), 20, p["muted"])
    rows = [("Arti ayat tampil", True), ("Warna tajwid", True)]
    yy = 356
    for label, on in rows:
        txt(d, PAD + 20, yy + 8, label, 14.5, p["ink"])
        switch(d, p, W - PAD - 72, yy, on)
        yy += 46
    # Legenda ringkas di dalam lembar.
    items = [(192, 57, 43, "Nun sakinah"), (125, 60, 152, "Mim sakinah"),
             (26, 111, 181, "Mad panjang"), (185, 119, 14, "Qalqalah")]
    for i, (r, g, b, label) in enumerate(items):
        col, row = i % 2, i // 2
        x = PAD + 20 + col * 132
        yyy = yy + 4 + row * 40
        rr(d, x, yyy, 124, 32, 12, p["bg"])
        d.ellipse([dp(x + 8), dp(yyy + 8), dp(x + 24), dp(yyy + 24)],
                  fill=(r, g, b))
        txt(d, x + 30, yyy + 8, label, 10.5, p["ink"], True)
    yy += 92
    txt(d, PAD + 20, yy + 8, "Sorotan kata saat murottal", 14.5,
        p["ink"])
    switch(d, p, W - PAD - 72, yy, True)
    yy += 54
    w = (W - 2 * PAD - 48) / 2
    for i, label in enumerate(["Huruf Arab", "Tema baca"]):
        x = PAD + 20 + i * (w + 8)
        rr(d, x, yy, w, 48, 16, p["teal_bg"])
        txt_c(d, x + w / 2, yy + 15, label, 13, WHITE, True)
    save(img, "qiblatku-preview-atur-bacaan-v220-320dp" +
         ("-gelap.png" if dark else ".png"))


def rincian(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(720)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Murottal")
    txt(d, PAD + 54, 62, "An-Nisa' • 176 ayat", 11.5, p["muted"])
    rr(d, PAD, 90, W - 2 * PAD, 470, 22, p["card"])
    draw_icon(d, "headphones", dp(PAD + 28), dp(116), 22, p["teal"])
    txt(d, PAD + 46, 105, "Murottal", 15.5, p["ink"], True)
    txt(d, PAD + 16, 136, "Pilih qari", 13, p["ink"], True)
    qaris = [("Mishary Rashid Alafasy", "Tempo sedang", False),
             ("Sa'ad Al-Ghamidi", "Irama jiharkah • Tempo sedang", True),
             ("Mahmoud Khalil Al-Husary", "Tempo pelan", False),
             ("Abdulrahman As-Sudais", "Tempo sedang", False)]
    yy = 162
    for name, desc, sel in qaris:
        bg = (36, 64, 46) if (dark and sel) else \
            (223, 243, 228) if sel else p["soft"]
        rr(d, PAD + 16, yy, W - 2 * PAD - 32, 52, 16, bg)
        d.ellipse([dp(PAD + 28), dp(yy + 8), dp(PAD + 64),
                   dp(yy + 44)], fill=p["teal"] if sel else p["seg"])
        draw_icon(d, "headphones", dp(PAD + 46), dp(yy + 26), 18,
                  WHITE if sel else p["teal"])
        txt(d, PAD + 74, yy + 8, name, 12, p["ink"], True)
        txt(d, PAD + 74, yy + 28, desc, 10, p["muted"])
        yy += 60
    rr(d, PAD + 16, yy + 4, W - 2 * PAD - 32, 48, 16,
       (255, 243, 214) if not dark else (58, 47, 22))
    txt_c(d, W / 2, yy + 18, "Murottal anak-anak", 13.5,
          (138, 90, 0) if not dark else GOLD, True)
    yy += 64
    w = (W - 2 * PAD - 40) / 2
    for i, label in enumerate(["Tempo 1x", "Ulang ayat"]):
        x = PAD + 16 + i * (w + 8)
        rr(d, x, yy, w, 48, 16, p["teal_bg"])
        txt_c(d, x + w / 2, yy + 15, label, 13, WHITE, True)
    rr(d, PAD, 576, W - 2 * PAD, 52, 16, p["card"])
    txt_c(d, W / 2, 592, "Kembali membaca", 14, p["teal"], True)
    save(img, "qiblatku-preview-rincian-murottal-v220-320dp" +
         ("-gelap.png" if dark else ".png"))


def widget_art(name, small):
    path = os.path.join(
        ROOT, "app/src/main/res/drawable-nodpi",
        f"widget_{name}_{'kecil' if small else 'lebar'}.webp")
    return Image.open(path).convert("RGB")


def scrim(img):
    w, h = img.size
    overlay = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    for yy in range(h):
        a = int(225 * max(0.0, (yy / h - 0.35) / 0.65))
        od.line([(0, yy), (w, yy)], fill=(11, 46, 35, a))
    return Image.alpha_composite(img.convert("RGBA"), overlay).convert("RGB")


def widget_small(name, label, time_label):
    img = widget_art(name, True).resize((dp(150), dp(150)))
    img = scrim(img)
    d = ImageDraw.Draw(img, "RGBA")
    rr(d, 96, 10, 44, 30, 10, GOLD)
    txt_c(d, 118, 17, "Kiblat", 10.5, ONGOLD, True)
    txt(d, 12, 88, "Berikutnya", 10.5, WHITE, True)
    txt(d, 12, 102, label, 24, WHITE, True)
    txt(d, 12, 130, time_label, 12.5, (227, 241, 252))
    return img


def widget_medium(name):
    art = widget_art(name, False)
    target = 300 / 132
    crop_h = int(art.width / target)
    top = max(0, (art.height - crop_h) // 3)
    img = art.crop((0, top, art.width, top + crop_h)).resize(
        (dp(300), dp(132)))
    img = scrim(img)
    d = ImageDraw.Draw(img, "RGBA")
    txt(d, 12, 10, "Sleman, Yogyakarta", 10, (227, 241, 252))
    txt(d, 12, 26, "Maghrib 1 j 20 mnt lagi", 15, WHITE, True)
    rr(d, 232, 10, 56, 36, 12, GOLD)
    txt_c(d, 260, 20, "Kiblat", 11.5, ONGOLD, True)
    rr(d, 10, 76, 280, 46, 14, (23, 73, 127, 215))
    times = [("04:16", "Subuh"), ("11:42", "Dzuhur"), ("15:09", "Ashar"),
             ("17:59", "Maghrib"), ("19:16", "Isya")]
    for i, (t, n) in enumerate(times):
        x = 16 + i * 56
        if n == "Maghrib":
            rr(d, x - 4, 80, 52, 38, 10, (46, 134, 201))
        txt_c(d, x + 22, 84, t, 11.5, WHITE, True)
        txt_c(d, x + 22, 102, n, 9, (227, 241, 252))
    return img


def widgets():
    periods = [("pagi", "Dzuhur", "11:42 • 2j 05m"),
               ("siang", "Ashar", "15:09 • 1j 12m"),
               ("sore", "Maghrib", "17:59 • 24m"),
               ("malam", "Subuh", "04:16 • 6j 40m"),
               ("ramadan", "Berbuka", "17:59 • 18m")]
    sheet = Image.new("RGB", (dp(340), dp(150 * 5 + 132 + 70)),
                      (240, 238, 232))
    d = ImageDraw.Draw(sheet, "RGBA")
    txt(d, 16, 12, "Widget kecil pagi/siang/sore/malam/Ramadhan",
        14, (46, 42, 35), True)
    y = 40
    for name, label, tl in periods:
        sheet.paste(widget_small(name, label, tl), (dp(16), dp(y)))
        txt(d, 182, y + 60, name.capitalize(), 14, (46, 42, 35), True)
        y += 158
    sheet.paste(widget_medium("sore"), (dp(16), dp(y + 4)))
    save(sheet, "qiblatku-preview-widget-v220.png")
    # Pratinjau launcher diperbarui dari tampilan baru.
    for name, img in [("widget_preview_small.webp",
                       widget_small("pagi", "Dzuhur", "11:42 • 2j 05m")),
                      ("widget_preview_medium.webp",
                       widget_medium("sore"))]:
        out = os.path.join(ROOT, "app/src/main/res/drawable-nodpi", name)
        img.resize((img.width * 2, img.height * 2)).save(out, quality=90)
        print(out)


if __name__ == "__main__":
    for p, dark in [(LIGHT, False), (DARK, True)]:
        baca(p, dark)
        lembar(p, dark)
        rincian(p, dark)
    widgets()
