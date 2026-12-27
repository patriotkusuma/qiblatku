#!/usr/bin/env python3
"""Pratinjau v2.0.3 Belajar Tajwid 320dp terang/gelap.

Mockup setia-metrik (bukan tangkapan layar perangkat): daftar peta
belajar bertahap, pelajaran dengan contoh Arab bersorot, kuis per
bab dengan umpan balik, dan kartu contoh sedang memutar dengan
tombol jeda/berhenti di tempat (perbaikan bug terlempar ke
Al-Qur'an).
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon
from make_preview_v02 import rr, txt, txt_c
from make_preview_v101 import DARK, LIGHT, arabic, save
from PIL import Image, ImageDraw

W, PAD = 320, 16
WHITE = (255, 255, 255)

def header(d, p, title):
    rr(d, PAD, 14, 44, 44, 14, p["card"])
    draw_icon(d, "chevron-left", dp(PAD + 22), dp(36), 22, p["ink"])
    txt(d, PAD + 56, 24, title, 19, p["ink"], True)

def row(d, p, y, icon, title, sub, done=False):
    rr(d, PAD, y, W - 2 * PAD, 66, 20, p["card"])
    bg = p["bidh"] if done else p["sel"]
    d.ellipse([dp(PAD + 12), dp(y + 11), dp(PAD + 56), dp(y + 55)], fill=bg)
    draw_icon(d, "check" if done else icon, dp(PAD + 34), dp(y + 33), 20,
              p["green"] if done else p["teal"])
    txt(d, PAD + 68, y + 11, title, 13.5, p["ink"], True)
    txt(d, PAD + 68, y + 34, sub, 10.5, p["muted"])
    txt(d, W - PAD - 20, y + 24, "›", 18, p["muted"], True)

def daftar(p):
    img = Image.new("RGB", (dp(W), dp(660)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Belajar Tajwid")
    txt(d, PAD + 56, 62, "Riwayat Hafs, bertahap", 11.5, p["muted"])
    # Kartu kemajuan
    rr(d, PAD, 88, W - 2 * PAD, 104, 22, p["dark_green"])
    txt(d, PAD + 18, 102, "PETA BELAJARMU", 10.5, (255, 217, 122), True)
    txt(d, PAD + 18, 122, "8 dari 21 pelajaran selesai (38%)", 15, WHITE, True)
    txt(d, PAD + 18, 146, "Sedang berjalan • 41 soal kuis", 11, (207, 232, 216))
    rr(d, PAD + 18, 168, W - 2 * PAD - 36, 10, 5, (44, 74, 62))
    rr(d, PAD + 18, 168, int((W - 2 * PAD - 36) * 0.38), 10, 5, p["gold"])
    rr(d, PAD, 204, W - 2 * PAD, 48, 16, p["card"])
    txt(d, PAD + 16, 220, "Cari pelajaran...", 12.5, p["muted"])
    txt(d, PAD, 266, "Tahap 1 — Dasar huruf • 3/3", 13, p["ink"], True)
    row(d, p, 292, "book", "1. Pengantar Tajwid", "Apa itu tajwid • Selesai", True)
    row(d, p, 366, "mic", "2. Makhraj Huruf", "Tempat keluarnya huruf • Selesai", True)
    row(d, p, 440, "volume", "3. Sifat Huruf", "Watak bunyi huruf • Selesai", True)
    txt(d, PAD, 520, "Tahap 2 — Hukum pertemuan huruf • 2/4", 13, p["ink"], True)
    row(d, p, 546, "headphones", "4. Nun Sakinah dan Tanwin", "Izhar, idgham, iqlab, ikhfa • Selesai", True)
    return img

def pelajaran(p, playing=False):
    img = Image.new("RGB", (dp(W), dp(660)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Nun Sakinah")
    txt(d, PAD + 56, 62, "Pelajaran 4 dari 21 • Tahap 2", 11, p["teal"], True)
    rr(d, PAD, 88, W - 2 * PAD, 92, 22, p["soft"])
    txt(d, PAD + 16, 100, "Huruf terkait", 12, p["teal"], True)
    arabic(d, W // 2, 122, "ء ه ع ح غ خ ي ن م و ل ر ب", 22, p["ink"])
    txt(d, PAD, 186, "Nun mati dan tanwin berubah bunyi", 13, p["ink"])
    txt(d, PAD, 206, "mengikuti huruf sesudahnya: jelas,", 13, p["ink"])
    txt(d, PAD, 226, "melebur, ditukar, atau samar.", 13, p["ink"])
    txt(d, PAD, 256, "Contoh ayat", 15, p["ink"], True)
    card_bg = p["bidh"] if playing else p["card"]
    rr(d, PAD, 284, W - 2 * PAD, 196, 22, card_bg)
    # Sorotan di belakang potongan hukum
    rr(d, W // 2 + 6, 300, 92, 48, 10, p["sel"])
    arabic(d, W // 2, 298, "أَنْعَمْتَ عَلَيْهِمْ", 27, p["ink"])
    txt(d, PAD + 16, 362, "Fokus:", 12, p["teal"], True)
    arabic(d, PAD + 92, 352, "أَنْعَمْتَ", 17, p["teal"])
    txt(d, PAD + 16, 382, "an'amta 'alaihim", 12, p["muted"])
    txt(d, PAD + 16, 402, "QS. Al-Fatihah ayat 7", 11.5, p["muted"], True)
    if playing:
        txt(d, PAD + 16, 424, "Sedang memutar ayat ini.", 11.5, p["teal"], True)
        rr(d, PAD + 16, 444, 168, 48, 16, p["teal_bg"])
        txt_c(d, PAD + 100, 460, "Jeda", 13.5, WHITE, True)
        rr(d, PAD + 194, 444, 78, 48, 16, p["card"])
        txt_c(d, PAD + 233, 460, "Berhenti", 12, (155, 44, 44), True)
    else:
        rr(d, PAD + 16, 432, W - 2 * PAD - 32, 48, 16, p["teal_bg"])
        txt_c(d, W // 2, 448, "Dengar contoh ayat ini", 13.5, WHITE, True)
    rr(d, PAD, 494, W - 2 * PAD, 52, 16, p["sel"])
    txt_c(d, W // 2, 512, "Kuis bab ini (5 soal)", 13, p["ink"], True)
    rr(d, PAD, 556, 138, 52, 16, p["card"])
    txt_c(d, PAD + 69, 574, "Sebelumnya", 12.5, p["teal"], True)
    rr(d, PAD + 150, 556, 138, 52, 16, p["teal_bg"])
    txt_c(d, PAD + 219, 574, "Berikutnya", 12.5, WHITE, True)
    return img

def kuis(p):
    img = Image.new("RGB", (dp(W), dp(660)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Latihan kuis")
    txt(d, PAD + 56, 62, "Kuis bab: Nun Sakinah", 11.5, p["teal"], True)
    txt(d, PAD, 88, "Soal 2 dari 5 • Skor 1", 12, p["teal"], True)
    rr(d, PAD, 112, W - 2 * PAD, 8, 4, p["soft"])
    rr(d, PAD, 112, int((W - 2 * PAD) * 0.4), 8, 4, p["teal_bg"])
    rr(d, PAD, 134, W - 2 * PAD, 128, 22, p["card"])
    arabic(d, W // 2, 146, "مَن يَقُولُ", 28, p["ink"])
    txt(d, PAD + 16, 206, "Nun mati bertemu ya.", 13.5, p["ink"], True)
    txt(d, PAD + 16, 226, "Hukum bacaannya adalah...", 13.5, p["ink"], True)
    opts = [("Izhar", p["card"], p["ink"]), ("Idgham bighunnah", p["bidh"], p["green"]),
            ("Iqlab", p["card"], p["ink"]), ("Ikhfa", p["card"], p["ink"])]
    y = 276
    for label, bg, fg in opts:
        rr(d, PAD, y, W - 2 * PAD, 50, 16, bg)
        txt_c(d, W // 2, y + 17, label, 13.5, fg, True)
        y += 58
    rr(d, PAD, y + 2, W - 2 * PAD, 62, 18, p["bidh"])
    txt(d, PAD + 16, y + 14, "Benar. Nun melebur ke ya", 12.5, p["green"])
    txt(d, PAD + 16, y + 34, "disertai dengung dua harakat.", 12.5, p["green"])
    rr(d, PAD, y + 76, W - 2 * PAD, 52, 16, p["teal_bg"])
    txt_c(d, W // 2, y + 94, "Soal berikutnya", 13.5, WHITE, True)
    return img

for p, suffix in ((LIGHT, ""), (DARK, "-gelap")):
    save(daftar(p), f"qiblatku-preview-tajwid-daftar-v203-320dp{suffix}.png")
    save(pelajaran(p), f"qiblatku-preview-tajwid-pelajaran-v203-320dp{suffix}.png")
    save(pelajaran(p, playing=True), f"qiblatku-preview-tajwid-putar-v203-320dp{suffix}.png")
    save(kuis(p), f"qiblatku-preview-tajwid-kuis-v203-320dp{suffix}.png")
print("ok")
