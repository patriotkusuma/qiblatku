#!/usr/bin/env python3
"""Pratinjau v2.7.3 pada 320dp terang/gelap: kartu Beranda dengan
langit bergerak dan saklar Animasi halus di Tampilan.
Mockup setia-metrik, bukan tangkapan layar."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD, WHITE = 320, 16, (255, 255, 255)
SKY = (46, 134, 201)
SKY_DARK = (29, 95, 168)
GOLD = (242, 179, 61)


def cloud(d, cx, cy, scale=1.0):
    w, h = 58 * scale, 15 * scale
    fill = (255, 255, 255, 88)
    d.ellipse([dp(cx - w), dp(cy - h), dp(cx + w), dp(cy + h)], fill=fill)
    d.ellipse([dp(cx - w * 0.55), dp(cy - h * 1.7),
               dp(cx + w * 0.35), dp(cy + h * 0.6)], fill=fill)
    d.ellipse([dp(cx + w * 0.05), dp(cy - h * 1.35),
               dp(cx + w * 0.85), dp(cy + h * 0.7)], fill=fill)


def beranda(p):
    img = Image.new("RGB", (dp(W), dp(700)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    txt(d, PAD, 20, "Assalamu'alaikum", 13, p["muted"])
    txt(d, PAD, 40, "Selamat pagi", 22, p["ink"], True)
    # Kartu jadwal berilustrasi langit bergerak
    y = 82
    rr(d, PAD, y, W - 2 * PAD, 300, 26, SKY)
    # Matahari mengikuti jam + awan berjalan pelan
    d.ellipse([dp(150), dp(y + 18), dp(214), dp(y + 82)],
              fill=(255, 214, 110, 70))
    d.ellipse([dp(169), dp(y + 37), dp(195), dp(y + 63)],
              fill=(255, 205, 84, 235))
    cloud(d, 70, y + 48, 1.0)
    cloud(d, 205, y + 92, 0.72)
    cloud(d, 275, y + 36, 0.86)
    # Masjid sederhana kanan bawah (ilustrasi)
    d.rectangle([dp(228), dp(y + 218), dp(292), dp(y + 300)],
                fill=(31, 92, 70))
    d.pieslice([dp(238), dp(y + 178), dp(282), dp(y + 238)],
               180, 360, fill=(31, 92, 70))
    d.rectangle([dp(258), dp(y + 158), dp(262), dp(y + 182)],
                fill=GOLD)
    # Scrim kiri halus
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    for i in range(170):
        alpha = int(120 * (1 - i / 170))
        od.line([dp(PAD + i), dp(y), dp(PAD + i), dp(y + 300)],
                fill=(11, 53, 87, alpha), width=dp(1))
    img.paste(Image.alpha_composite(img.convert("RGBA"), overlay)
              .convert("RGB"), (0, 0))
    d = ImageDraw.Draw(img, "RGBA")
    draw_icon(d, "map-pin", dp(PAD + 25), dp(y + 25), 18, WHITE)
    txt(d, PAD + 42, y + 16, "Yogyakarta, DIY", 15, WHITE, True)
    txt(d, PAD + 42, y + 38, "-7,80 / 110,37", 11.5, (227, 241, 252))
    txt(d, PAD + 16, y + 78, "03:12:45", 42, WHITE, True)
    txt(d, PAD + 16, y + 128, "menuju Dzuhur pukul 11.45",
        14, (227, 241, 252))
    # Strip lima waktu
    sy = y + 196
    rr(d, PAD + 12, sy, W - 2 * PAD - 24, 88, 18, (23, 73, 127, 217))
    names = ["Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya"]
    times = ["04.30", "11.45", "15.05", "17.58", "19.12"]
    cw = (W - 2 * PAD - 24 - 20) / 5
    for i, (name, time) in enumerate(zip(names, times)):
        cx = PAD + 22 + cw * i + cw / 2
        if i == 1:
            rr(d, cx - cw / 2 + 2, sy + 6, cw - 4, 76, 14, SKY_DARK)
            d.rounded_rectangle(
                [dp(cx - cw / 2 + 2), dp(sy + 6),
                 dp(cx + cw / 2 - 2), dp(sy + 82)],
                radius=dp(14), outline=WHITE, width=3)
        txt_c(d, cx, sy + 22, time, 12.5, WHITE, True)
        txt_c(d, cx, sy + 44, name, 10, (227, 241, 252))
    # Kartu Al-Qur'an Beranda
    y += 316
    rr(d, PAD, y, W - 2 * PAD, 120, 22, p["card"])
    draw_icon(d, "book-open", dp(PAD + 28), dp(y + 30), 24, p["teal"])
    txt(d, PAD + 52, y + 16, "Al-Qur'an", 16, p["ink"], True)
    txt(d, PAD + 52, y + 40, "Terakhir dibaca Al-Kahf ayat 1",
        12.5, p["muted"])
    rr(d, PAD + 16, y + 68, W - 2 * PAD - 32, 40, 14, GOLD)
    txt_c(d, W // 2, y + 79, "Lanjutkan membaca",
          13, (46, 42, 35), True)
    # Navigasi bawah
    y += 150
    rr(d, PAD, y, W - 2 * PAD, 72, 26, (31, 92, 70))
    labels = ["Beranda", "Jadwal", "Kiblat", "Atur"]
    icons = ["house", "mosque", "compass", "settings"]
    for i, (label, icon) in enumerate(zip(labels, icons)):
        cx = PAD + (W - 2 * PAD) * (i + 0.5) / 4
        if i == 0:
            rr(d, cx - 32, y + 6, 64, 60, 20, GOLD)
        draw_icon(d, icon, dp(cx), dp(y + 28), 22,
                  (46, 42, 35) if i == 0 else WHITE)
        txt_c(d, cx, y + 46, label, 12,
              (46, 42, 35) if i == 0 else WHITE, i == 0)
    return img


def tampilan(p):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Tampilan dan bahasa")
    y = 82
    rr(d, PAD, y, W - 2 * PAD, 520, 22, p["card"])
    draw_icon(d, "moon", dp(PAD + 28), dp(y + 28), 22, p["teal"])
    txt(d, PAD + 52, y + 16, "Tampilan", 16, p["ink"], True)
    txt(d, PAD + 16, y + 52, "Tema berlaku di semua layar.",
        12, p["muted"])
    txt(d, PAD + 16, y + 84, "Tema", 13, p["muted"], True)
    tw = (W - 2 * PAD - 32 - 16) // 3
    for i, label in enumerate(["Terang", "Gelap", "Sistem"]):
        x = PAD + 16 + i * (tw + 8)
        rr(d, x, y + 108, tw, 46, 14,
           p["teal_bg"] if i == 2 else p["seg"])
        txt_c(d, x + tw // 2, y + 121, label, 13,
              WHITE if i == 2 else p["ink"], True)
    txt(d, PAD + 16, y + 174, "Ukuran huruf aplikasi",
        13, p["muted"], True)
    tw = (W - 2 * PAD - 32 - 24) // 4
    for i, label in enumerate(["90%", "100%", "115%", "130%"]):
        x = PAD + 16 + i * (tw + 8)
        rr(d, x, y + 198, tw, 46, 14,
           p["teal_bg"] if i == 1 else p["seg"])
        txt_c(d, x + tw // 2, y + 211, label, 13,
              WHITE if i == 1 else p["ink"], True)
    # Saklar Animasi halus
    txt(d, PAD + 16, y + 272, "Animasi halus", 15, p["ink"])
    # Saklar menyala
    rr(d, W - PAD - 68, y + 264, 52, 32, 16, p["teal_bg"])
    d.ellipse([dp(W - PAD - 44), dp(y + 268),
               dp(W - PAD - 20), dp(y + 292)], fill=WHITE)
    lines = [
        "Gerakan lembut di Beranda, kompas,",
        "Al-Qur'an, dan halaman lain. Matikan",
        "bila ingin tampilan diam. Animasi juga",
        "berhenti sendiri saat hemat baterai",
        "menyala.",
    ]
    for i, line in enumerate(lines):
        txt(d, PAD + 16, y + 310 + i * 19, line, 12, p["muted"])
    txt(d, PAD + 16, y + 428, "Bahasa aplikasi", 13, p["muted"], True)
    bw = (W - 2 * PAD - 32 - 8) // 2
    for i, label in enumerate(["Bahasa Indonesia", "English"]):
        x = PAD + 16 + i * (bw + 8)
        rr(d, x, y + 452, bw, 46, 14,
           p["teal_bg"] if i == 0 else p["seg"])
        txt_c(d, x + bw // 2, y + 465, label, 12.5,
              WHITE if i == 0 else p["ink"], True)
    return img


if __name__ == "__main__":
    save(beranda(LIGHT), "qiblatku-preview-animasi-beranda-v273-320dp.png")
    save(beranda(DARK),
         "qiblatku-preview-animasi-beranda-v273-320dp-gelap.png")
    save(tampilan(LIGHT), "qiblatku-preview-animasi-tampilan-v273-320dp.png")
    save(tampilan(DARK),
         "qiblatku-preview-animasi-tampilan-v273-320dp-gelap.png")
