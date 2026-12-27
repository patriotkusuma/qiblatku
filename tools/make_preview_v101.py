#!/usr/bin/env python3
"""Pratinjau v1.0.1 pada lebar 320dp.

Mockup setia-metrik (bukan tangkapan layar perangkat):
- awal surah Al-Baqarah: basmalah kepala surah tanpa nomor, ayat 1
  bersih (Alif Lam Mim), ayat 2 bertanda waqaf, huruf Amiri Quran;
- kalender Masehi Desember 2026 terang dan gelap: angka besar
  Masehi, angka kecil Hijriah, hari ini (27) ditandai, Ayyamul Bidh
  22-24 hijau muda, rincian tanggal terpilih.
Tanggal Hijriah pasangan dihitung dari HijrahDate (Umm al-Qura):
1 Des 2026 = 21 Jumadilakhir 1448, 10 Des = 1 Rajab 1448,
27 Des = 18 Rajab 1448.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import ROOT, WHITE, dp, draw_icon, font  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from PIL import Image, ImageDraw, ImageFont  # noqa: E402

W, PAD = 320, 16
AMIRI = os.path.join(
    ROOT, "app/src/main/assets/fonts/amiri_quran.ttf")
LIGHT = dict(bg=(251, 243, 226), card=WHITE, ink=(46, 42, 35),
             muted=(102, 90, 70), teal=(11, 107, 116),
             teal_bg=(11, 107, 116), green=(31, 92, 70),
             dark_green=(31, 92, 70), soft=(234, 244, 242),
             seg=(241, 228, 200), cell=(251, 243, 226),
             bidh=(223, 243, 228), sel=(255, 243, 214),
             gold=(242, 179, 61))
DARK = dict(bg=(23, 21, 18), card=(36, 32, 25), ink=(243, 236, 220),
            muted=(180, 168, 143), teal=(47, 168, 181),
            teal_bg=(11, 107, 116), green=(139, 216, 176),
            dark_green=(31, 92, 70), soft=(34, 48, 44),
            seg=(44, 38, 32), cell=(23, 21, 18),
            bidh=(30, 58, 42), sel=(58, 47, 22),
            gold=(242, 179, 61))


def save(img, name):
    out = os.path.join(ROOT, "assets/branding", name)
    img.save(out)
    print(out, img.size)


def header(d, p, title):
    rr(d, PAD, 16, 44, 44, 14, p["seg"])
    draw_icon(d, "chevron-left", dp(PAD + 22), dp(38), 22, p["ink"])
    txt(d, PAD + 56, 25, title, 20, p["ink"], True)


def arabic(d, cx, y, s, size, color, anchor_center=True):
    f = ImageFont.truetype(AMIRI, int(size * 2))
    if anchor_center:
        d.text((dp(cx), dp(y)), s, font=f, fill=color,
               anchor="ma", direction="rtl", language="ar")
    else:
        d.text((dp(W - PAD - 16), dp(y)), s, font=f, fill=color,
               anchor="ra", direction="rtl", language="ar")


def render_quran():
    p = LIGHT
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Al-Baqarah")
    txt(d, PAD + 54, 66, "Surah ke-2 • Sapi Betina • 286 ayat",
        12.5, p["muted"])
    # Kepala surah hijau + basmalah tanpa nomor
    rr(d, PAD, 92, W - 2 * PAD, 168, 22, p["dark_green"])
    arabic(d, W / 2, 100, "البقرة", 30, WHITE)
    arabic(d, W / 2, 148, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", 24, WHITE)
    txt_c(d, W / 2, 208, "Basmalah pembuka surah, bukan ayat",
          11.5, (207, 232, 216))
    txt_c(d, W / 2, 228, "Ayat 1-20 dari 286", 12, (207, 232, 216), True)
    # Kontrol
    for i, label in enumerate(["Huruf Arab", "Arti: tampil"]):
        x = PAD + i * ((W - 2 * PAD) / 2 + 4) - (4 if i else 0)
        w = (W - 2 * PAD - 8) / 2
        rr(d, x, 272, w, 44, 16, p["card"])
        txt_c(d, x + w / 2, 284, label, 13, p["ink"], True)
    # Kartu ayat 1 bersih
    y = 328
    rr(d, PAD, y, W - 2 * PAD, 118, 20, (255, 248, 230))
    txt(d, PAD + 16, y + 12, "2:1", 12.5, p["teal"], True)
    arabic(d, 0, y + 34, "الٓمٓ", 26, p["ink"], anchor_center=False)
    txt(d, PAD + 16, y + 88, "Alif laam miim.", 13.5, (74, 68, 54))
    # Kartu ayat 2 bertanda waqaf
    y = 456
    rr(d, PAD, y, W - 2 * PAD, 184, 20, p["card"])
    txt(d, PAD + 16, y + 12, "2:2", 12.5, p["teal"], True)
    arabic(d, 0, y + 32,
           "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ ۛ فِيهِ ۛ",
           26, p["ink"], anchor_center=False)
    arabic(d, 0, y + 82, "هُدًى لِّلْمُتَّقِينَ",
           26, p["ink"], anchor_center=False)
    txt(d, PAD + 16, y + 132,
        "Kitab (Al Quran) ini tidak ada keraguan", 13.5, (74, 68, 54))
    txt(d, PAD + 16, y + 150,
        "padanya; petunjuk bagi yang bertakwa,",
        13.5, (74, 68, 54))
    txt(d, PAD, 656,
        "Tanda kecil di atas kata adalah tanda waqaf.", 12, p["muted"])
    save(img, "qiblatku-preview-quran-basmalah-v101-320dp.png")


def render_calendar(p, dark):
    img = Image.new("RGB", (dp(W), dp(830)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Kalender")
    txt(d, PAD + 54, 66, "Hari ini Minggu, 27 Desember 2026,", 12.5,
        p["muted"])
    txt(d, PAD + 54, 84, "bertepatan dengan 18 Rajab 1448 H.",
        12.5, p["muted"])
    # Segmented Masehi | Hijriah
    rr(d, PAD, 112, W - 2 * PAD, 48, 22, p["seg"])
    cw = (W - 2 * PAD - 8) / 2
    rr(d, PAD + 4, 116, cw, 40, 18, p["card"])
    txt_c(d, PAD + 4 + cw / 2, 127, "Masehi", 13, p["ink"], True)
    txt_c(d, PAD + 4 + cw * 1.5, 127, "Hijriah", 13, p["muted"])
    # Kartu kalender
    card_y, card_h = 172, 432
    rr(d, PAD, card_y, W - 2 * PAD, card_h, 22, p["card"])
    rr(d, PAD + 14, card_y + 14, 44, 44, 14, p["soft"])
    draw_icon(d, "chevron-left", dp(PAD + 36), dp(card_y + 36), 22,
              p["teal"])
    rr(d, W - PAD - 58, card_y + 14, 44, 44, 14, p["soft"])
    draw_icon(d, "chevron-right", dp(W - PAD - 36), dp(card_y + 36),
              22, p["teal"])
    txt_c(d, W / 2, card_y + 16, "Desember 2026", 17, p["ink"], True)
    txt_c(d, W / 2, card_y + 40,
          "Jumadilakhir-Rajab 1448 H",
          11.5, p["muted"])
    days = ["Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"]
    inner_x, inner_w = PAD + 14, W - 2 * PAD - 28
    col_w = inner_w / 7
    for i, name in enumerate(days):
        txt_c(d, inner_x + col_w * (i + 0.5), card_y + 72, name,
              11.5, p["muted"], True)
    # 1 Des 2026 Selasa -> 1 sel kosong; Hijriah mulai 21 Jumadilakhir
    hijri = [21 + i if i < 9 else i - 8 for i in range(31)]
    cells = [None] + list(range(1, 32))
    while len(cells) % 7:
        cells.append(None)
    gy = card_y + 94
    for r in range(len(cells) // 7):
        for c in range(7):
            day = cells[r * 7 + c]
            if day is None:
                continue
            x = inner_x + c * col_w + 2
            y = gy + r * 56
            is_today = day == 27
            is_bidh = day in (22, 23, 24)
            fill = (p["teal_bg"] if is_today else
                    p["bidh"] if is_bidh else p["cell"])
            rr(d, x, y, col_w - 4, 52, 14, fill)
            txt_c(d, x + (col_w - 4) / 2, y + 6, str(day), 15,
                  WHITE if is_today else p["ink"], is_today)
            txt_c(d, x + (col_w - 4) / 2, y + 28,
                  str(hijri[day - 1]), 10,
                  (207, 232, 216) if is_today else p["muted"])
    ly = card_y + card_h - 58
    txt(d, PAD + 14, ly,
        "Angka besar tanggal Masehi, angka kecil", 11.5, p["muted"])
    txt(d, PAD + 14, ly + 16,
        "tanggal Hijriah. Sel hijau tua: hari ini.", 11.5, p["muted"])
    txt(d, PAD + 14, ly + 32,
        "Sel hijau muda: Ayyamul Bidh (22-24 Des).", 11.5, p["muted"])
    # Rincian
    y = card_y + card_h + 14
    rr(d, PAD, y, W - 2 * PAD, 104, 22, p["soft"])
    txt(d, PAD + 16, y + 14, "HARI INI", 11.5, p["teal"], True)
    txt(d, PAD + 16, y + 34, "Minggu, 27 Desember 2026", 17,
        p["ink"], True)
    txt(d, PAD + 16, y + 60,
        "Bertepatan dengan 18 Rajab 1448 H", 13, p["muted"])
    txt(d, PAD + 16, y + 78, "(kalender Islam).", 13, p["muted"])
    # Tombol Hari Ini
    y += 118
    rr(d, PAD, y, W - 2 * PAD, 52, 16, p["teal_bg"])
    draw_icon(d, "calendar-days", dp(W / 2 - 52), dp(y + 26), 20, WHITE)
    txt_c(d, W / 2 + 10, y + 16, "Hari Ini", 14.5, WHITE, True)
    save(img, "qiblatku-preview-kalender-masehi-v101-320dp" +
         ("-gelap.png" if dark else ".png"))


if __name__ == "__main__":
    render_quran()
    render_calendar(LIGHT, False)
    render_calendar(DARK, True)
