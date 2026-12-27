#!/usr/bin/env python3
"""Pratinjau v1.1/v1.2 pada lebar 320dp.

Mockup setia-metrik (bukan tangkapan layar perangkat):
- pemutar murottal di layar baca Al-Kahf terang dan gelap: pilihan
  qari, kontrol sebelumnya/jeda/berikutnya/berhenti sama lebar,
  kecepatan, ulang hafalan, unduh offline, ayat tersorot;
- layar Bantuan & tentang terang dan gelap: keadaan izin, tombol
  perbaikan, panduan hemat baterai, pembaruan APK, laporan
  diagnostik.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import ROOT, WHITE, dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, arabic, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD = 320, 16


def button(d, p, x, y, w, label, icon=None, primary=False, danger=False):
    fill = p["teal_bg"] if primary else p["card"]
    fg = WHITE if primary else ((179, 38, 30) if danger else p["teal"])
    rr(d, x, y, w, 52, 16, fill)
    if icon:
        draw_icon(d, icon, dp(x + 20), dp(y + 26), 18, fg)
        txt_c(d, x + w / 2 + 12, y + 17, label, 13, fg, True)
    else:
        txt_c(d, x + w / 2, y + 17, label, 13.5, fg, True)


def render_murottal(p, dark):
    img = Image.new("RGB", (dp(W), dp(980)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Al-Kahf")
    txt(d, PAD + 54, 66, "Surah ke-18 • Gua • 110 ayat", 12.5, p["muted"])
    # Kepala surah + basmalah
    rr(d, PAD, 92, W - 2 * PAD, 150, 22, p["dark_green"])
    arabic(d, W / 2, 100, "الكهف", 30, WHITE)
    arabic(d, W / 2, 152, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", 22, WHITE)
    txt_c(d, W / 2, 212, "Basmalah pembuka surah, bukan ayat",
          11.5, (207, 232, 216))
    # Kartu murottal
    y = 256
    rr(d, PAD, y, W - 2 * PAD, 430, 22, p["card"])
    draw_icon(d, "headphones", dp(PAD + 26), dp(y + 30), 20, p["teal"])
    txt(d, PAD + 44, y + 19, "Murottal", 16, p["ink"], True)
    txt(d, PAD + 16, y + 48, "Dengarkan bacaan Mishary Rashid Alafasy.",
        12, p["muted"])
    txt(d, PAD + 16, y + 66, "Ayat yang dibaca tersorot. Audio dari",
        12, p["muted"])
    txt(d, PAD + 16, y + 84, "MP3Quran.net, memakai kuota internet.",
        12, p["muted"])
    # Pilihan qari
    cw = (W - 2 * PAD - 32 - 8) / 2
    rr(d, PAD + 16, y + 112, cw, 48, 14, p["teal_bg"])
    txt_c(d, PAD + 16 + cw / 2, y + 127, "Alafasy", 13.5, WHITE, True)
    rr(d, PAD + 24 + cw, y + 112, cw, 48, 14, p["soft"])
    txt_c(d, PAD + 24 + cw * 1.5, y + 127, "Al-Husary", 13.5,
          p["teal"], True)
    txt_c(d, W / 2, y + 168, "Qari: Mishary Rashid Alafasy (Hafs)",
          12, p["muted"])
    txt_c(d, W / 2, y + 192, "Al-Kahf • Ayat 1 dari 110", 13.5,
          (139, 216, 176) if dark else (31, 92, 70), True)
    # Kontrol 4 sama lebar
    labels = [("skip-back", "Sebelum"), ("pause", "Jeda"),
              ("skip-forward", "Berikut"), ("square", "Berhenti")]
    bw = (W - 2 * PAD - 32 - 18) / 4
    for i, (icon, label) in enumerate(labels):
        x = PAD + 16 + i * (bw + 6)
        primary = i == 1
        rr(d, x, y + 222, bw, 62, 16,
           p["teal_bg"] if primary else p["soft"])
        fg = WHITE if primary else p["teal"]
        draw_icon(d, icon, dp(x + bw / 2), dp(y + 244), 24, fg)
        txt_c(d, x + bw / 2, y + 262, label, 10.5, fg, True)
    button(d, p, PAD + 16, y + 296, W - 2 * PAD - 32,
           "Putar dari awal surah", "play")
    # Kecepatan + ulang
    button(d, p, PAD + 16, y + 356, cw, "Tempo 1x", "gauge",
           primary=True)
    button(d, p, PAD + 24 + cw, y + 356, cw, "Ulang ayat",
           "repeat", primary=True)
    # Unduh offline
    y2 = y + 444
    rr(d, PAD, y2, W - 2 * PAD, 150, 22, p["card"])
    txt(d, PAD + 16, y2 + 14, "Sudah diunduh untuk offline (16,2 MB).",
        12.5, (139, 216, 176) if dark else (31, 92, 70), True)
    txt(d, PAD + 16, y2 + 34, "Bisa didengar tanpa internet.",
        12.5, p["muted"])
    button(d, p, PAD + 16, y2 + 58, W - 2 * PAD - 32,
           "Hapus unduhan surah ini", "trash-2", danger=True)
    txt(d, PAD + 16, y2 + 122, "Unduh hanya lewat Wi-Fi",
        14, p["ink"])
    rr(d, W - PAD - 66, y2 + 118, 50, 30, 15, p["teal_bg"])
    d.ellipse([dp(W - PAD - 42), dp(y2 + 122), dp(W - PAD - 20),
               dp(y2 + 144)], fill=WHITE)
    # Ayat tersorot sedang dibaca
    y3 = y2 + 164
    rr(d, PAD, y3, W - 2 * PAD, 150, 20,
       (30, 58, 42) if dark else (223, 243, 228))
    txt(d, PAD + 16, y3 + 12, "18:1 • Sedang dibaca", 12.5,
        p["teal"], True)
    rr(d, W - PAD - 104, y3 + 8, 44, 44, 14, p["teal_bg"])
    draw_icon(d, "play", dp(W - PAD - 82), dp(y3 + 30), 20, WHITE)
    rr(d, W - PAD - 52, y3 + 8, 44, 44, 14, p["seg"])
    draw_icon(d, "pin", dp(W - PAD - 30), dp(y3 + 30), 20, p["muted"])
    arabic(d, 0, y3 + 58, "ٱلْحَمْدُ لِلَّهِ ٱلَّذِىٓ أَنزَلَ",
           24, p["ink"], anchor_center=False)
    txt(d, PAD + 16, y3 + 112, "Segala puji bagi Allah yang telah",
        13.5, p["muted"])
    txt(d, PAD + 16, y3 + 130, "menurunkan Kitab (Al-Qur'an)...",
        13.5, p["muted"])
    save(img, "qiblatku-preview-murottal-v12-320dp" +
         ("-gelap.png" if dark else ".png"))


def render_help(p, dark):
    img = Image.new("RGB", (dp(W), dp(980)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Bantuan & tentang")
    txt(d, PAD + 54, 66, "Qiblatku v1.2.0", 15, p["ink"], True)
    txt(d, PAD + 54, 88, "Gratis, tanpa akun, tanpa iklan.", 12.5,
        p["muted"])
    # Kartu izin
    y = 122
    rr(d, PAD, y, W - 2 * PAD, 430, 22, p["card"])
    draw_icon(d, "shield-check", dp(PAD + 26), dp(y + 30), 20, p["teal"])
    txt(d, PAD + 44, y + 19, "Keadaan izin", 16, p["ink"], True)
    txt(d, PAD + 16, y + 52, "Ada yang belum beres: Bebas hemat",
        12.5, p["muted"])
    txt(d, PAD + 16, y + 70, "baterai. Ketuk tombol untuk",
        12.5, p["muted"])
    txt(d, PAD + 16, y + 88, "memperbaikinya.", 12.5, p["muted"])
    rows = [("check", "Notifikasi", "Diizinkan", (31, 122, 68)),
            ("check", "Alarm tepat waktu", "Tepat waktu", (31, 122, 68)),
            ("info", "Hemat baterai", "Masih dibatasi", (217, 142, 4))]
    if dark:
        rows = [(i, a, b, (139, 216, 176) if c == (31, 122, 68)
                 else (232, 179, 75)) for i, a, b, c in rows]
    for i, (icon, label, status, color) in enumerate(rows):
        ry = y + 118 + i * 40
        draw_icon(d, icon, dp(PAD + 25), dp(ry + 12), 18, color)
        txt(d, PAD + 44, ry, label, 14, p["ink"])
        txt_c(d, W - PAD - 62, ry, status, 12, color, True)
    button(d, p, PAD + 16, y + 244, W - 2 * PAD - 32,
           "Izinkan notifikasi", "bell")
    button(d, p, PAD + 16, y + 304, W - 2 * PAD - 32,
           "Izinkan alarm tepat waktu", "alarm-clock")
    button(d, p, PAD + 16, y + 364, W - 2 * PAD - 32,
           "Bebaskan dari hemat baterai", "battery-medium")
    # Panduan merek
    y2 = y + 444
    rr(d, PAD, y2, W - 2 * PAD, 190, 22, p["card"])
    draw_icon(d, "circle-help", dp(PAD + 26), dp(y2 + 30), 20, p["teal"])
    txt(d, PAD + 44, y2 + 19, "Panduan hemat baterai", 16, p["ink"], True)
    txt(d, PAD + 16, y2 + 52, "Langkah per merek: Samsung, Xiaomi,",
        12.5, p["muted"])
    txt(d, PAD + 16, y2 + 70, "Oppo/Realme, Vivo, Infinix/Tecno,",
        12.5, p["muted"])
    txt(d, PAD + 16, y2 + 88, "dengan bahasa awam.", 12.5, p["muted"])
    button(d, p, PAD + 16, y2 + 118, W - 2 * PAD - 32,
           "Panduan hemat baterai Xiaomi", "circle-help")
    # Pembaruan + laporan
    y3 = y2 + 204
    rr(d, PAD, y3, W - 2 * PAD, 220, 22, p["card"])
    draw_icon(d, "download", dp(PAD + 26), dp(y3 + 30), 20, p["teal"])
    txt(d, PAD + 44, y3 + 19, "Memperbarui aplikasi", 16, p["ink"], True)
    txt(d, PAD + 16, y3 + 52, "Unduh APK resmi, ketuk Pasang atau",
        12.5, p["muted"])
    txt(d, PAD + 16, y3 + 70, "Perbarui. Data tetap tersimpan.",
        12.5, p["muted"])
    button(d, p, PAD + 16, y3 + 98, W - 2 * PAD - 32,
           "Bagikan laporan diagnostik", "share-2", primary=True)
    txt(d, PAD + 16, y3 + 164, "Laporan tidak memuat lokasi pribadi",
        12, p["muted"])
    txt(d, PAD + 16, y3 + 182, "atau data ibadah.", 12, p["muted"])
    save(img, "qiblatku-preview-bantuan-v11-320dp" +
         ("-gelap.png" if dark else ".png"))


if __name__ == "__main__":
    render_murottal(LIGHT, False)
    render_murottal(DARK, True)
    render_help(LIGHT, False)
    render_help(DARK, True)
