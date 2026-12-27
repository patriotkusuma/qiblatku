#!/usr/bin/env python3
"""Pratinjau perbaikan kontras tema gelap v0.5.1 pada lebar 320dp.

Mockup setia-metrik (bukan tangkapan layar perangkat) yang meniru
kondisi tangkapan layar pengguna v0.5.0: Beranda tema gelap, kartu
ilustrasi siang, menu, dan tiga kartu info di bawah menu. Warna sama
dengan token MainActivity v0.5.1 (kartu info pastel menjadi varian
gelapnya, teks terang di atasnya).
Menghasilkan di assets/branding/:
  qiblatku-preview-beranda-gelap-v051-320dp.png
  qiblatku-preview-kontras-gelap-v051-320dp.png
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import (  # noqa: E402
    GOLD, LIGHT_BLUE, ROOT, WHITE, dp, draw_icon,
)
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v03 import widget_art  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W = 320
PAD = 16
# Palet gelap v0.5.1 (sama dengan MainActivity)
D_BG = (23, 21, 18)          # #171512
D_CARD = (36, 32, 25)        # #242019
D_INK = (243, 236, 220)      # #F3ECDC
D_MUTED = (180, 168, 143)    # #B4A88F
D_TEAL = (47, 168, 181)      # #2FA8B5 teks/ikon
TEAL_BG = (11, 107, 116)     # #0B6B74 latar tombol
D_GREEN = (37, 107, 79)      # #256B4F latar hijau
GREEN_TEXT = (139, 216, 176)  # #8BD8B0
ON_GOLD = (46, 42, 35)       # #2E2A23
D_SOFT = (34, 48, 44)        # #22302C
D_SEG = (44, 38, 32)         # #2C2620
# Kartu info: varian gelap pastel (themed)
INFO_AMBER = (58, 47, 22)    # #F7E3B8 -> #3A2F16
INFO_PURPLE = (50, 42, 74)   # #E3D9F7 -> #322A4A
INFO_GREEN = (34, 58, 42)    # #D6F0DC -> #223A2A


def save(img, name):
    out = os.path.join(ROOT, "assets/branding", name)
    img.save(out)
    print(out, img.size)


def render_beranda_gelap():
    img = Image.new("RGB", (dp(W), dp(928)), D_BG)
    d = ImageDraw.Draw(img, "RGBA")
    # Kepala: logo | salam + tanggal | lonceng
    rr(d, PAD, 16, 48, 48, 14, D_SOFT)
    draw_icon(d, "mosque", dp(PAD + 24), dp(40), 28, D_TEAL)
    txt(d, PAD + 60, 18, "Assalamu'alaikum", 17, D_INK, True)
    txt(d, PAD + 60, 42, "Minggu, 27 Des 2026", 11.5, D_MUTED)
    txt(d, PAD + 60, 58, "18 Rajab 1448 H", 11.5, D_MUTED)
    rr(d, W - PAD - 44, 18, 44, 44, 14, (58, 47, 22))
    draw_icon(d, "bell", dp(W - PAD - 22), dp(40), 22, D_INK)
    # Pil Ibadah / Belajar
    y = 78
    rr(d, PAD, y, W - 2 * PAD, 52, 26, D_SEG)
    seg_w = (W - 2 * PAD - 16) / 2
    rr(d, PAD + 5, y + 5, seg_w, 42, 21, D_CARD)
    draw_icon(d, "mosque", dp(PAD + 5 + seg_w / 2 - 34), dp(y + 26), 20, D_INK)
    txt_c(d, PAD + 5 + seg_w / 2 + 12, y + 18, "Ibadah", 15, D_INK, True)
    draw_icon(d, "book-open", dp(PAD + 11 + seg_w + seg_w / 2 - 36),
              dp(y + 26), 20, D_MUTED)
    txt_c(d, PAD + 11 + seg_w + seg_w / 2 + 12, y + 18, "Belajar", 15, D_MUTED)
    # Kartu jadwal berilustrasi siang (seperti tangkapan layar pengguna)
    y += 66
    card_h = 238
    d = widget_art(img, PAD, y, W - 2 * PAD, card_h, "siang")
    draw_icon(d, "map-pin", dp(PAD + 25), dp(y + 25), 18, WHITE)
    txt(d, PAD + 40, y + 14, "Condongcatur, Kecamatan Depok,", 14, WHITE, True)
    txt(d, PAD + 40, y + 33, "Kabupaten Sleman, DI Yogyakarta", 14, WHITE, True)
    txt(d, PAD + 40, y + 54, "-7,7503, 110,4116 • akurasi ±12 m", 11,
        LIGHT_BLUE)
    txt(d, PAD + 16, y + 82, "04:05:58", 40, WHITE, True)
    txt(d, PAD + 16, y + 130, "menuju Dzuhur pukul 11:42", 13, LIGHT_BLUE)
    # Strip lima waktu, Dzuhur berikutnya (biru gelap #1D5FA8)
    strip_y = y + card_h - 72
    rr(d, PAD + 10, strip_y, W - 2 * PAD - 20, 60, 16, (23, 73, 127, 230))
    times = [("03:59", "Subuh", "sunrise"), ("11:42", "Dzuhur", "sun-medium"),
             ("15:09", "Ashar", "cloud-sun"), ("17:59", "Maghrib", "sunset"),
             ("19:16", "Isya", "moon-star")]
    col_w = (W - 2 * PAD - 20) / 5
    for i, (t, name, icon_name) in enumerate(times):
        cx = PAD + 10 + col_w * (i + 0.5)
        if i == 1:
            rr(d, PAD + 10 + col_w * i + 2, strip_y + 4, col_w - 4, 52, 13,
               (29, 95, 168), outline=WHITE, width=dp(2))
        draw_icon(d, icon_name, dp(cx), dp(strip_y + 18), 18, WHITE)
        txt_c(d, cx, strip_y + 28, t, 12, WHITE, True)
        txt_c(d, cx, strip_y + 43, name, 10, LIGHT_BLUE)
    y += card_h + 12
    # Tombol kiblat besar
    rr(d, PAD, y, W - 2 * PAD, 64, 20, D_GREEN)
    draw_icon(d, "navigation", dp(PAD + 30), dp(y + 32), 24, WHITE)
    txt(d, PAD + 54, y + 12, "Arah Kiblat 295°", 16, WHITE, True)
    txt(d, PAD + 54, y + 36, "8.349 km ke Ka'bah", 12, WHITE)
    draw_icon(d, "chevron-right", dp(W - PAD - 24), dp(y + 32), 22, WHITE)
    y += 64 + 18
    # Menu: ubin ikon di atas label (seperti aplikasi)
    txt(d, PAD, y, "Menu", 17, D_INK, True)
    y += 30
    tiles = [("compass", "Kiblat", (30, 127, 168)),
             ("mosque", "Jadwal", (74, 111, 196)),
             ("map-pin", "Lokasi", (217, 111, 30)),
             ("hand-heart", "Do'a", (62, 142, 79)),
             ("orbit", "Dzikir", (176, 125, 16)),
             ("list-checks", "Tracker", (126, 95, 199)),
             ("notebook-pen", "Catatan", (217, 95, 54)),
             ("info", "Tentang", (201, 79, 131))]
    tile_w = (W - 2 * PAD) / 4
    for i, (icon_name, label, color) in enumerate(tiles):
        cx = PAD + tile_w * (i % 4 + 0.5)
        ty = y + (i // 4) * 96
        rr(d, cx - 28, ty, 56, 56, 18, color)
        draw_icon(d, icon_name, dp(cx), dp(ty + 28), 28, WHITE)
        txt_c(d, cx, ty + 62, label, 12.5, D_INK)
    y += 2 * 96 + 8
    # Tiga kartu info (yang diperbaiki): varian gelap pastel + teks terang
    infos = [("mosque", "Kemenag", ["Subuh 20° •", "Isya 18°"], INFO_AMBER),
             ("wifi-off", "Offline", ["Dihitung di", "Rust"], INFO_PURPLE),
             ("map-pin", "GPS",
              ["Condongcatur,", "Kec. Depok..."], INFO_GREEN)]
    info_w = (W - 2 * PAD - 16) / 3
    for i, (icon_name, title, subs, color) in enumerate(infos):
        x = PAD + i * (info_w + 8)
        rr(d, x, y, info_w, 92, 18, color)
        draw_icon(d, icon_name, dp(x + 21), dp(y + 21), 20, D_INK)
        txt(d, x + 11, y + 38, title, 13, D_INK, True)
        for j, sub in enumerate(subs):
            txt(d, x + 11, y + 56 + j * 15, sub, 10.5, D_MUTED)
    y += 92 + 16
    # Navigasi bawah
    rr(d, PAD, y, W - 2 * PAD, 72, 26, D_GREEN)
    nav = [("house", "Beranda", True), ("mosque", "Jadwal", False),
           ("compass", "Kiblat", False), ("settings", "Atur", False)]
    nav_w = (W - 2 * PAD - 12) / 4
    for i, (icon_name, label, selected) in enumerate(nav):
        x = PAD + 6 + i * nav_w
        if selected:
            rr(d, x + 3, y + 6, nav_w - 6, 60, 20, GOLD)
        color = ON_GOLD if selected else WHITE
        draw_icon(d, icon_name, dp(x + nav_w / 2), dp(y + 28), 22, color)
        txt_c(d, x + nav_w / 2, y + 46, label, 12, color, selected)
    save(img, "qiblatku-preview-beranda-gelap-v051-320dp.png")


def render_komponen():
    """Komponen yang diaudit/diperbaiki: chip, status tracker, rangkaian
    dzikir, tombol, dan teks status di atas kartu gelap."""
    img = Image.new("RGB", (dp(W), dp(640)), D_BG)
    d = ImageDraw.Draw(img, "RGBA")
    txt(d, PAD, 16, "Kontras tema gelap", 20, D_INK, True)
    txt(d, PAD, 44, "Chip, status, dan tombol v0.5.1", 12.5, D_MUTED)
    y = 78
    rr(d, PAD, y, W - 2 * PAD, 520, 22, D_CARD)
    x = PAD + 16
    w = W - 2 * PAD - 32
    y += 16
    txt(d, x, y, "Chip kategori (terpilih / tidak)", 13, D_MUTED, True)
    y += 24
    chips = [("Semua", True), ("Pagi", False), ("Safar", False)]
    chip_w = (w - 16) / 3
    for i, (label, selected) in enumerate(chips):
        cx = x + i * (chip_w + 8)
        rr(d, cx, y, chip_w, 44, 14, TEAL_BG if selected else D_SOFT)
        txt_c(d, cx + chip_w / 2, y + 14, label, 13.5,
              WHITE if selected else D_TEAL, True)
    y += 44 + 18
    txt(d, x, y, "Status tracker terpilih", 13, D_MUTED, True)
    y += 24
    statuses = [("Sudah", (31, 122, 68)), ("Jamaah", TEAL_BG),
                ("Qadha", (138, 90, 0)), ("Kosong", (107, 97, 82))]
    st_w = (w - 24) / 4
    for i, (label, color) in enumerate(statuses):
        cx = x + i * (st_w + 8)
        rr(d, cx, y, st_w, 44, 13, color)
        txt_c(d, cx + st_w / 2, y + 14, label, 12, WHITE, True)
    y += 44 + 18
    txt(d, x, y, "Rangkaian dzikir setelah sholat", 13, D_MUTED, True)
    y += 24
    steps = [("Subhanallah", "Selesai", (30, 58, 42)),
             ("Alhamdulillah", "12/33", (58, 47, 22)),
             ("Allahu Akbar", "Menunggu", D_CARD)]
    step_w = (w - 16) / 3
    for i, (label, status, color) in enumerate(steps):
        cx = x + i * (step_w + 8)
        rr(d, cx, y, step_w, 58, 14, color,
           outline=D_SEG if color == D_CARD else None, width=dp(1))
        txt_c(d, cx + step_w / 2, y + 10, label, 10.5, D_INK, True)
        txt_c(d, cx + step_w / 2, y + 30, status, 10.5, D_MUTED)
    y += 58 + 18
    txt(d, x, y, "Tombol utama dan sekunder", 13, D_MUTED, True)
    y += 24
    rr(d, x, y, w, 52, 16, TEAL_BG)
    draw_icon(d, "calendar-days", dp(x + w / 2 - 62), dp(y + 26), 20, WHITE)
    txt_c(d, x + w / 2 + 12, y + 17, "Jadwal Bulanan", 14.5, WHITE, True)
    y += 52 + 10
    rr(d, x, y, w, 52, 16, D_SOFT)
    txt_c(d, x + w / 2, y + 17, "Bagikan Teks", 14.5, D_TEAL, True)
    y += 52 + 18
    txt(d, x, y, "Teks status dan berikutnya", 13, D_MUTED, True)
    y += 24
    txt(d, x, y, "Berikutnya: Dzuhur 11:42", 14, GREEN_TEXT, True)
    y += 24
    txt(d, x, y, "Diizinkan", 13.5, (63, 185, 111), True)
    txt(d, x + 88, y, "Belum diizinkan", 13.5, (232, 163, 61), True)
    txt(d, x + 212, y, "Gagal", 13.5, (229, 96, 96), True)
    save(img, "qiblatku-preview-kontras-gelap-v051-320dp.png")


if __name__ == "__main__":
    render_beranda_gelap()
    render_komponen()
