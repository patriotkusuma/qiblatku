#!/usr/bin/env python3
"""Pratinjau v2.0: Inggris/Indonesia 320dp, tablet, splash, panduan, tajwid."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import WHITE, dp  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, header, save, arabic  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD = 320, 16


def home(p, lang):
    en = lang == "en"
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    rr(d, PAD, 16, 48, 48, 16, p["seg"])
    txt_c(d, PAD + 24, 30, "Q", 20, p["teal"], True)
    txt(d, PAD + 60, 18, "Assalamu'alaikum", 17, p["ink"], True)
    txt(d, PAD + 60, 44,
        "Sunday, 27 Dec 2026" if en else "Minggu, 27 Des 2026",
        12, p["muted"])
    rr(d, W - PAD - 44, 18, 44, 44, 14, p["seg"])
    txt_c(d, W - PAD - 22, 32, "!", 16, p["ink"], True)
    # Kartu jadwal
    rr(d, PAD, 84, W - 2 * PAD, 190, 26, (29, 95, 168))
    txt(d, PAD + 18, 104, "NEXT" if en else "BERIKUTNYA", 11.5,
        (255, 217, 122), True)
    txt(d, PAD + 18, 128, "Maghrib" if en else "Maghrib", 26, WHITE, True)
    txt(d, PAD + 18, 164, "18:10", 20, WHITE, True)
    txt(d, PAD + 18, 196,
        "2 h 05 min left" if en else "2 j 05 mnt lagi", 13, WHITE)
    names = (["Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"] if en else
             ["Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya"])
    times = ["04:16", "11:56", "15:23", "18:10", "19:27"]
    x = PAD + 18
    for name, time in zip(names, times):
        txt_c(d, x + 24, 232, name, 10.5, WHITE)
        txt_c(d, x + 24, 248, time, 11, WHITE, True)
        x += 52
    # Kiblat
    rr(d, PAD, 290, W - 2 * PAD, 64, 22, p["dark_green"])
    txt(d, PAD + 18, 306,
        "Qibla Direction 295°" if en else "Arah Kiblat 295°",
        15.5, WHITE, True)
    txt(d, PAD + 18, 330,
        "7,909 km to the Kaaba" if en else "7.909 km ke Ka'bah",
        12, (207, 232, 216))
    txt(d, PAD, 374, "Menu", 17, p["ink"], True)
    tiles = (["Qibla", "Schedule", "Location", "Du'a", "Dhikr",
              "Tracker", "Notes", "Ramadan"] if en else
             ["Kiblat", "Jadwal", "Lokasi", "Do'a", "Dzikir",
              "Tracker", "Catatan", "Ramadhan"])
    colors = [(30, 127, 168), (74, 111, 196), (217, 111, 30),
              (62, 142, 79), (176, 125, 16), (126, 95, 199),
              (217, 95, 54), (37, 107, 79)]
    for i, (label, color) in enumerate(zip(tiles, colors)):
        cx = PAD + (i % 4) * 72 + 32
        cy = 404 + (i // 4) * 96
        rr(d, cx - 28, cy, 56, 56, 18, color)
        txt_c(d, cx, cy + 62, label, 11.5, p["ink"])
    # Navigasi bawah
    rr(d, PAD, 676, W - 2 * PAD, 64, 26, p["dark_green"])
    nav = (["Home", "Schedule", "Qibla", "Settings"] if en else
           ["Beranda", "Jadwal", "Kiblat", "Atur"])
    for i, label in enumerate(nav):
        cx = PAD + 36 + i * 72
        if i == 0:
            rr(d, cx - 32, 682, 64, 52, 20, p["gold"])
            txt_c(d, cx, 700, label, 11.5, (46, 42, 35), True)
        else:
            txt_c(d, cx, 700, label, 11.5, WHITE)
    return img


def tablet(p):
    w = 800
    img = Image.new("RGB", (dp(w), dp(560)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    txt(d, 24, 20, "Assalamu'alaikum", 20, p["ink"], True)
    txt(d, 24, 50, "Sunday, 27 Dec 2026", 13, p["muted"])
    # Kolom kiri: kartu jadwal + kiblat
    rr(d, 24, 88, 368, 220, 26, (29, 95, 168))
    txt(d, 44, 110, "NEXT", 12, (255, 217, 122), True)
    txt(d, 44, 136, "Maghrib 18:10", 26, WHITE, True)
    txt(d, 44, 176, "2 h 05 min left", 14, WHITE)
    names = ["Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"]
    times = ["04:16", "11:56", "15:23", "18:10", "19:27"]
    for i, (name, time) in enumerate(zip(names, times)):
        cx = 64 + i * 68
        txt_c(d, cx, 240, name, 11.5, WHITE)
        txt_c(d, cx, 260, time, 12, WHITE, True)
    rr(d, 24, 328, 368, 70, 22, p["dark_green"])
    txt(d, 44, 346, "Qibla Direction 295°", 16, WHITE, True)
    txt(d, 44, 372, "7,909 km to the Kaaba", 12.5, (207, 232, 216))
    # Kolom kanan: menu
    txt(d, 408, 88, "Menu", 18, p["ink"], True)
    tiles = ["Qibla", "Schedule", "Location", "Du'a", "Dhikr",
             "Tracker", "Notes", "Ramadan", "Zakat", "Learn",
             "Calendar", "Mosque"]
    colors = [(30, 127, 168), (74, 111, 196), (217, 111, 30),
              (62, 142, 79), (176, 125, 16), (126, 95, 199),
              (217, 95, 54), (37, 107, 79), (11, 107, 116),
              (74, 111, 196), (126, 95, 199), (11, 107, 116)]
    for i, (label, color) in enumerate(zip(tiles, colors)):
        cx = 408 + (i % 4) * 92 + 40
        cy = 126 + (i // 4) * 104
        rr(d, cx - 30, cy, 60, 60, 18, color)
        txt_c(d, cx, cy + 66, label, 12, p["ink"])
    rr(d, 24, 472, w - 48, 64, 26, p["dark_green"])
    for i, label in enumerate(["Home", "Schedule", "Qibla", "Settings"]):
        cx = 120 + i * 190
        if i == 0:
            rr(d, cx - 70, 478, 140, 52, 20, p["gold"])
            txt_c(d, cx, 496, label, 13, (46, 42, 35), True)
        else:
            txt_c(d, cx, 496, label, 13, WHITE)
    return img


def splash(p):
    img = Image.new("RGB", (dp(W), dp(640)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    cx, cy = W // 2, 250
    d.ellipse([dp(cx - 85), dp(cy - 85), dp(cx + 85), dp(cy + 85)],
              outline=p["gold"], width=dp(4))
    d.polygon([(dp(cx), dp(cy - 70)), (dp(cx - 14), dp(cy + 10)),
               (dp(cx + 14), dp(cy + 10))], fill=p["gold"])
    rr(d, cx - 52, cy - 30, 104, 78, 30, p["teal_bg"])
    d.pieslice([dp(cx - 52), dp(cy - 78), dp(cx + 52), dp(cy + 10)],
               180, 360, fill=p["teal_bg"])
    txt_c(d, cx, cy + 120, "Qiblatku", 30, p["ink"], True)
    txt_c(d, cx, cy + 162, "Prayer Times & Qibla Direction",
          13.5, p["teal"], True)
    return img


def guide(p):
    img = home(p, "en")
    d = ImageDraw.Draw(img, "RGBA")
    d.rectangle([0, 0, dp(W), dp(84)], fill=(20, 18, 12, 165))
    d.rectangle([0, dp(274), dp(W), dp(760)], fill=(20, 18, 12, 165))
    d.rounded_rectangle(
        [dp(PAD - 4), dp(80), dp(W - PAD + 4), dp(278)],
        radius=dp(20), outline=p["gold"], width=dp(3))
    rr(d, PAD, 500, W - 2 * PAD, 190, 22, p["card"])
    txt(d, PAD + 18, 518, "Step 1 of 7", 12, p["teal"], True)
    txt(d, PAD + 18, 542, "Schedule and countdown", 17, p["ink"], True)
    txt(d, PAD + 18, 572, "This card shows the next prayer,",
        13.5, p["muted"])
    txt(d, PAD + 18, 594, "its time, and a countdown.",
        13.5, p["muted"])
    rr(d, PAD + 18, 628, 76, 44, 14, p["teal_bg"])
    txt_c(d, PAD + 56, 642, "Skip", 13.5, WHITE, True)
    rr(d, W - PAD - 104, 628, 86, 44, 14, p["teal_bg"])
    txt_c(d, W - PAD - 61, 642, "Next", 13.5, WHITE, True)
    return img


def tajwid_list(p):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Belajar Tajwid")
    txt(d, PAD + 56, 58, "Hukum bacaan bertahap + kuis", 12, p["muted"])
    rr(d, PAD, 92, W - 2 * PAD, 50, 16, p["card"])
    txt(d, PAD + 16, 108, "Cari pelajaran...", 13.5, p["muted"])
    lessons = [
        ("1. Pengantar Tajwid", "Apa itu tajwid, riwayat Hafs", True),
        ("2. Makhraj Huruf", "Tempat keluar huruf", False),
        ("3. Nun Sakinah & Tanwin", "Izhar, idgham, iqlab, ikhfa", False),
        ("4. Mim Sakinah", "Ikhfa, idgham, izhar syafawi", False),
        ("5. Hukum Mad", "Panjang bacaan 2-6 harakat", False),
        ("6. Qalqalah & Lainnya", "Lam jalalah, ra, tafkhim", False),
    ]
    y = 158
    for title, sub, done in lessons:
        rr(d, PAD, y, W - 2 * PAD, 70, 20, p["card"])
        rr(d, PAD + 12, y + 13, 44, 44, 22,
           p["bidh"] if done else p["sel"])
        txt_c(d, PAD + 34, y + 26, "✓" if done else "≡", 16,
              p["green"] if done else p["teal"], True)
        txt(d, PAD + 68, y + 14, title, 14.5, p["ink"], True)
        txt(d, PAD + 68, y + 38, sub, 12, p["muted"])
        y += 82
    return img


def tajwid_lesson(p):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Nun Sakinah")
    rr(d, PAD, 84, W - 2 * PAD, 104, 22, p["soft"])
    txt(d, PAD + 16, 100, "Huruf terkait", 13, p["teal"], True)
    arabic(d, W - PAD - 16, 118, "ء ه ع ح غ خ", 24, p["ink"],
           anchor_center=False)
    txt(d, PAD, 206, "Izhar: nun dibaca jelas sebelum huruf",
        14, p["ink"])
    txt(d, PAD, 230, "tenggorokan, tanpa dengung tambahan.",
        14, p["ink"])
    txt(d, PAD, 262, "Ikhfa: nun disamarkan dengan dengung",
        14, p["ink"])
    txt(d, PAD, 286, "2 harakat sebelum 15 huruf lainnya.",
        14, p["ink"])
    txt(d, PAD, 330, "Contoh ayat", 16, p["ink"], True)
    rr(d, PAD, 362, W - 2 * PAD, 190, 22, p["card"])
    arabic(d, W - PAD - 16, 378, "أَنْعَمْتَ عَلَيْهِمْ", 26,
           p["ink"], anchor_center=False)
    txt(d, PAD + 16, 440, "Fokus: an'amta (izhar)", 13, p["teal"], True)
    txt(d, PAD + 16, 464, "an'amta 'alaihim", 13.5, p["muted"])
    txt(d, PAD + 16, 488, "QS. Al-Fatihah ayat 7", 12.5,
        p["muted"], True)
    rr(d, PAD + 16, 512, W - 2 * PAD - 32, 44, 16, p["teal_bg"])
    txt_c(d, W // 2, 526, "Dengar contoh ayat ini", 13.5, WHITE, True)
    rr(d, PAD, 576, W - 2 * PAD, 52, 16, p["dark_green"])
    txt_c(d, W // 2, 592, "Tandai selesai", 14.5, WHITE, True)
    return img


def tajwid_quiz(p):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Latihan kuis")
    txt(d, PAD, 84, "Soal 3 dari 12 • Skor 2", 12.5, p["teal"], True)
    rr(d, PAD, 112, W - 2 * PAD, 150, 22, p["card"])
    arabic(d, W - PAD - 16, 128, "إِنَّا أَنْزَلْنَاهُ", 28,
           p["ink"], anchor_center=False)
    txt(d, PAD + 16, 196, "Hukum nun sakinah pada potongan",
        14.5, p["ink"], True)
    txt(d, PAD + 16, 220, "ayat di atas adalah...", 14.5,
        p["ink"], True)
    options = [("Izhar", False, False), ("Ikhfa", True, True),
               ("Iqlab", False, False),
               ("Idgham bilaghunnah", False, False)]
    y = 282
    for label, correct, chosen in options:
        bg = p["bidh"] if correct else p["card"]
        rr(d, PAD, y, W - 2 * PAD, 52, 16, bg)
        txt(d, PAD + 18, y + 16, label, 14.5,
            p["green"] if correct else p["ink"], correct)
        if correct:
            txt(d, W - PAD - 36, y + 14, "✓", 17, p["green"], True)
        y += 64
    txt(d, PAD, y + 6, "Benar. Nun bertemu za, termasuk",
        13.5, p["green"])
    txt(d, PAD, y + 28, "15 huruf ikhfa, dibaca dengung.",
        13.5, p["green"])
    rr(d, PAD, y + 62, W - 2 * PAD, 52, 16, p["teal_bg"])
    txt_c(d, W // 2, y + 78, "Soal berikutnya", 14.5, WHITE, True)
    return img


if __name__ == "__main__":
    save(home(LIGHT, "en"), "qiblatku-preview-beranda-inggris-v20-320dp.png")
    save(home(DARK, "en"),
         "qiblatku-preview-beranda-inggris-v20-320dp-gelap.png")
    save(home(LIGHT, "id"),
         "qiblatku-preview-beranda-indonesia-v20-320dp.png")
    save(tablet(LIGHT), "qiblatku-preview-tablet-v20.png")
    save(tablet(DARK), "qiblatku-preview-tablet-v20-gelap.png")
    save(splash(LIGHT), "qiblatku-preview-splash-v20-320dp.png")
    save(splash(DARK), "qiblatku-preview-splash-v20-320dp-gelap.png")
    save(guide(LIGHT), "qiblatku-preview-panduan-v20-320dp.png")
    save(guide(DARK), "qiblatku-preview-panduan-v20-320dp-gelap.png")
    save(tajwid_list(LIGHT), "qiblatku-preview-tajwid-v20-320dp.png")
    save(tajwid_list(DARK),
         "qiblatku-preview-tajwid-v20-320dp-gelap.png")
    save(tajwid_lesson(LIGHT),
         "qiblatku-preview-tajwid-pelajaran-v20-320dp.png")
    save(tajwid_lesson(DARK),
         "qiblatku-preview-tajwid-pelajaran-v20-320dp-gelap.png")
    save(tajwid_quiz(LIGHT), "qiblatku-preview-tajwid-kuis-v20-320dp.png")
    save(tajwid_quiz(DARK),
         "qiblatku-preview-tajwid-kuis-v20-320dp-gelap.png")
