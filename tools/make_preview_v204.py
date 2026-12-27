#!/usr/bin/env python3
"""Pratinjau v2.0.4 Belajar Tajwid 320dp terang/gelap.

Mockup setia-metrik (bukan tangkapan layar perangkat): daftar
kartu ringkas, halaman Inti pelajaran, halaman Materi poin
pendek, halaman Contoh ayat dengan cara membaca, dan kuis.
Teks tidak lagi menumpuk sebagai dinding paragraf.
"""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon
from make_preview_v02 import rr, txt, txt_c
from make_preview_v101 import DARK, LIGHT, arabic, save
from PIL import Image, ImageDraw

W, PAD = 320, 16
WHITE = (255, 255, 255)
def gb(p):
    return p["sel"]

def gt(p):
    return (232, 179, 75) if p["bg"][0] < 100 else (138, 90, 0)

def header(d, p, title):
    rr(d, PAD, 14, 44, 44, 14, p["card"])
    draw_icon(d, "chevron-left", dp(PAD + 22), dp(36), 22, p["ink"])
    txt(d, PAD + 56, 24, title, 19, p["ink"], True)

def chip(d, x, y, label, bg, fg):
    w = 18 + len(label) * 6
    rr(d, x, y, w, 24, 12, bg)
    txt(d, x + 9, y + 5, label, 10.5, fg, True)
    return w

def lesson_row(d, p, y, icon, title, sub, done=False):
    rr(d, PAD, y, W - 2 * PAD, 96, 20, p["card"])
    bg = p["bidh"] if done else gb(p)
    d.ellipse([dp(PAD + 12), dp(y + 12), dp(PAD + 58), dp(y + 58)], fill=bg)
    draw_icon(d, "check" if done else icon, dp(PAD + 35), dp(y + 35), 20,
              p["green"] if done else gt(p))
    txt(d, PAD + 70, y + 12, title, 13.5, p["ink"], True)
    txt(d, PAD + 70, y + 34, sub, 11, p["muted"])
    chip(d, PAD + 70, y + 58, "3 contoh ayat", gb(p), gt(p))
    chip(d, PAD + 168, y + 58, "Selesai" if done else "Belum selesai",
         p["bidh"] if done else (255, 248, 230),
         p["green"] if done else gt(p))

def daftar(p):
    img = Image.new("RGB", (dp(W), dp(660)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Belajar Tajwid")
    rr(d, PAD, 72, W - 2 * PAD, 96, 22, p["dark_green"])
    txt(d, PAD + 18, 86, "PETA BELAJARMU", 10.5, (255, 217, 122), True)
    txt(d, PAD + 18, 106, "3 dari 21 pelajaran selesai (14%)", 14, WHITE, True)
    rr(d, PAD + 18, 140, W - 2 * PAD - 36, 10, 5, (44, 74, 62))
    rr(d, PAD + 18, 140, int((W - 2 * PAD - 36) * 0.14), 10, 5, p["gold"])
    rr(d, PAD, 182, W - 2 * PAD, 48, 16, p["card"])
    txt(d, PAD + 16, 198, "Cari pelajaran...", 12.5, p["muted"])
    rr(d, PAD, 246, W - 2 * PAD, 42, 16, p["soft"])
    draw_icon(d, "compass", dp(PAD + 24), dp(267), 18, p["teal"])
    txt(d, PAD + 40, 258, "Tahap 1 — Dasar huruf", 12.5, p["ink"], True)
    chip(d, W - PAD - 62, 255, "3/3", (255, 248, 230), p["teal"])
    lesson_row(d, p, 300, "book", "1. Pengantar Tajwid",
               "Apa itu tajwid, kenapa penting", True)
    lesson_row(d, p, 406, "mic", "2. Makhraj Huruf",
               "Tempat keluarnya tiap huruf", True)
    lesson_row(d, p, 512, "volume", "3. Sifat Huruf",
               "Watak bunyi tiap huruf", True)
    return img

def page_head(d, p, title, part, total=11):
    header(d, p, "Nun Sakinah dan Tanwin")
    chip(d, PAD, 72, "Pelajaran 4 dari 21", gb(p), gt(p))
    chip(d, PAD + 148, 72, "Tahap 2", gb(p), gt(p))
    txt(d, PAD, 110, title, 18, p["ink"], True)
    txt(d, PAD, 138, f"Bagian {part} dari {total}", 11.5, p["muted"], True)
    seg_w = (W - 2 * PAD - (total - 1) * 4) / total
    for i in range(total):
        x = PAD + i * (seg_w + 4)
        rr(d, x, 160, seg_w, 6, 3, gt(p) if i < part else p["soft"])

def nav(d, p, y=592):
    rr(d, PAD, y, 139, 52, 16, p["card"])
    txt_c(d, PAD + 70, y + 16, "Kembali", 13, p["teal"], True)
    rr(d, PAD + 149, y, 139, 52, 16, p["teal_bg"])
    txt_c(d, PAD + 218, y + 16, "Lanjut", 13, WHITE, True)

def inti(p):
    img = Image.new("RGB", (dp(W), dp(660)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    page_head(d, p, "Inti pelajaran", 1)
    rr(d, PAD, 182, W - 2 * PAD, 168, 24, gb(p))
    d.ellipse([dp(PAD + 18), dp(200), dp(PAD + 70), dp(252)], fill=p["card"])
    draw_icon(d, "headphones", dp(PAD + 44), dp(226), 24, gt(p))
    txt(d, PAD + 18, 266, "Nun mati dan tanwin berubah", 16, p["ink"], True)
    txt(d, PAD + 18, 292, "bunyi mengikuti huruf", 16, p["ink"], True)
    txt(d, PAD + 18, 318, "sesudahnya.", 16, p["ink"], True)
    txt(d, PAD, 366, "Huruf di pelajaran ini", 14, p["ink"], True)
    letters = ["ء", "ه", "ع", "ح", "غ", "خ", "ي"]
    cw = (W - 2 * PAD - 48) / 7
    for i, letter in enumerate(letters):
        x = PAD + i * (cw + 8)
        rr(d, x, 394, cw, 52, 16, p["card"])
        arabic(d, x + cw / 2, 388, letter, 24, gt(p))
    txt(d, PAD, 462, "Pelajaran ini dibagi jadi bagian-bagian", 12, p["muted"])
    txt(d, PAD, 482, "pendek. Ketuk Lanjut, baca satu bagian", 12, p["muted"])
    txt(d, PAD, 502, "setiap kali.", 12, p["muted"])
    for i, label in enumerate(["5 bagian materi", "3 contoh ayat", "2 soal kuis"]):
        x = PAD + i * 98
        rr(d, x, 532, 92, 40, 14, gb(p))
        txt_c(d, x + 46, 545, label, 10.5, gt(p), True)
    nav(d, p)
    return img

def point(d, p, y, n, lines):
    h = 34 + len(lines) * 22
    rr(d, PAD, y, W - 2 * PAD, h, 18, p["card"])
    d.ellipse([dp(PAD + 14), dp(y + 12), dp(PAD + 42), dp(y + 40)], fill=gb(p))
    txt_c(d, PAD + 28, y + 18, str(n), 12, gt(p), True)
    for i, line in enumerate(lines):
        txt(d, PAD + 54, y + 14 + i * 22, line, 13, p["ink"])
    return y + h + 10

def materi(p):
    img = Image.new("RGB", (dp(W), dp(660)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    page_head(d, p, "Pelajari pelan-pelan (1)", 2)
    rr(d, PAD, 182, W - 2 * PAD, 104, 22, gb(p))
    txt(d, PAD + 18, 198, "Nun sakinah adalah nun mati,", 14.5, p["ink"], True)
    txt(d, PAD + 18, 224, "tanwin adalah bunyi nun di", 14.5, p["ink"], True)
    txt(d, PAD + 18, 250, "akhir kata.", 14.5, p["ink"], True)
    y = 300
    y = point(d, p, y, 2, ["Keduanya dibaca mengikuti", "huruf yang datang sesudahnya."])
    y = point(d, p, y, 3, ["Ada empat hukum: izhar, idgham,", "iqlab, dan ikhfa."])
    y = point(d, p, y, 4, ["Kita pelajari satu per satu,", "pelan-pelan saja."])
    nav(d, p)
    return img

def contoh(p):
    img = Image.new("RGB", (dp(W), dp(660)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    page_head(d, p, "Contoh ayat 1", 7)
    rr(d, PAD, 182, W - 2 * PAD, 210, 24, p["card"])
    rr(d, W // 2 + 2, 198, 104, 52, 10, gb(p))
    arabic(d, W // 2, 196, "أَنْعَمْتَ عَلَيْهِمْ", 30, p["ink"])
    chip(d, PAD + 18, 264, "Fokus hukum", gb(p), gt(p))
    arabic(d, PAD + 150, 256, "أَنْعَمْتَ", 20, gt(p))
    txt(d, PAD + 18, 302, "an'amta 'alaihim", 13.5, p["ink"])
    txt(d, PAD + 18, 326, "QS. Al-Fatihah ayat 7", 11.5, p["muted"], True)
    rr(d, PAD + 18, 350, W - 2 * PAD - 36, 30, 14, p["teal_bg"])
    txt_c(d, W // 2, 357, "Dengar contoh ayat ini", 12, WHITE, True)
    txt(d, PAD, 412, "Cara membacanya", 14.5, p["ink"], True)
    y = 440
    y = point(d, p, y, 1, ["Lihat dulu bagian yang disorot."])
    y = point(d, p, y, 2, ["Ketuk dengar, dengarkan di sini."])
    nav(d, p)
    return img

def kuis(p):
    img = Image.new("RGB", (dp(W), dp(660)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Latihan kuis")
    txt(d, PAD, 78, "Kuis bab: Nun Sakinah dan Tanwin", 12.5, p["teal"], True)
    txt(d, PAD, 108, "Soal 1 dari 2 • Skor 0", 12, p["teal"], True)
    rr(d, PAD, 134, W - 2 * PAD, 8, 4, p["soft"])
    rr(d, PAD, 134, (W - 2 * PAD) // 2, 8, 4, p["teal_bg"])
    rr(d, PAD, 158, W - 2 * PAD, 190, 22, p["card"])
    txt(d, PAD + 16, 174, "Nun mati bertemu huruf hamzah,", 13.5, p["ink"], True)
    txt(d, PAD + 16, 196, "hukumnya adalah...", 13.5, p["ink"], True)
    arabic(d, W // 2, 224, "مَنْ آمَنَ", 28, p["ink"])
    txt(d, PAD + 16, 292, "QS. Al-Baqarah ayat 62", 11.5, p["muted"], True)
    for i, opt in enumerate(["Izhar halqi", "Idgham bighunnah",
                             "Iqlab", "Ikhfa haqiqi"]):
        y = 364 + i * 62
        rr(d, PAD, y, W - 2 * PAD, 52, 16, p["card"])
        txt(d, PAD + 16, y + 16, opt, 13.5, p["ink"], True)
    return img

for p, suffix in ((LIGHT, ""), (DARK, "-gelap")):
    save(daftar(p), f"qiblatku-preview-tajwid-daftar-v204-320dp{suffix}.png")
    save(inti(p), f"qiblatku-preview-tajwid-inti-v204-320dp{suffix}.png")
    save(materi(p), f"qiblatku-preview-tajwid-materi-v204-320dp{suffix}.png")
    save(contoh(p), f"qiblatku-preview-tajwid-contoh-v204-320dp{suffix}.png")
    save(kuis(p), f"qiblatku-preview-tajwid-kuis-v204-320dp{suffix}.png")
print("pratinjau v2.0.4 selesai")
