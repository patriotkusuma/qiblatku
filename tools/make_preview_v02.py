#!/usr/bin/env python3
"""Pratinjau layar v0.2 Qiblatku pada lebar 320dp (skala 2x).

Mockup setia-metrik dari layout aplikasi (bukan tangkapan layar perangkat):
margin 16dp, kartu putih membulat, ikon Lucide dari SVG sumber.
Menghasilkan di assets/branding/:
  qiblatku-preview-tracker-320dp.png
  qiblatku-preview-pengingat-320dp.png
  qiblatku-preview-widget-320dp.png
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import (  # noqa: E402
    BOLD, CREAM, DARK_GREEN, GOLD, INK, LIGHT_BLUE, MUTED, REG, ROOT, S,
    TEAL, WHITE, dp, draw_icon, font, text_center,
)
from PIL import Image, ImageDraw  # noqa: E402

W = 320
PAD = 16
GREEN = (46, 158, 91)
AMBER = (201, 138, 27)
GRAY = (154, 143, 122)
LIGHT_TEAL_BG = (234, 244, 242)
CHIP_BG = (244, 235, 216)
BLUE = (29, 95, 168)
BLUE2 = (46, 134, 201)


def rr(d, x, y, w, h, r, fill, outline=None, width=1):
    d.rounded_rectangle(
        (dp(x), dp(y), dp(x + w), dp(y + h)), radius=dp(r),
        fill=fill, outline=outline, width=width,
    )


def txt(d, x, y, s, size, color=INK, bold=False):
    d.text((dp(x), dp(y)), s, font=font(BOLD if bold else REG, size), fill=color)


def txt_r(d, x_right, y, s, size, color=INK, bold=False):
    f = font(BOLD if bold else REG, size)
    d.text((dp(x_right) - d.textlength(s, font=f), dp(y)), s, font=f, fill=color)


def txt_c(d, cx, y, s, size, color=INK, bold=False):
    text_center(d, dp(cx), dp(y), s, font(BOLD if bold else REG, size), color)


def card(d, y, h):
    rr(d, PAD, y, W - 2 * PAD, h, 22, WHITE)
    return y


def render_tracker():
    # Tinggi konten gulir penuh (ringkasan s.d. kalender).
    img = Image.new("RGB", (dp(W), dp(1210)), CREAM)
    d = ImageDraw.Draw(img)
    y = 14
    txt(d, PAD, y, "Tracker Sholat", 22, INK, True)
    y += 30
    txt(d, PAD, y, "Sudah 3 dari 5 hari ini. Sedikit lagi, semangat.", 13, MUTED)
    y += 26

    # Ringkasan 3 kolom
    card(d, y, 92)
    cells = [("flame", "2 hari", "Rentetan"),
             ("calendar-days", "34%", "7 hari"),
             ("list-checks", "41%", "Bulan ini")]
    col_w = (W - 2 * PAD - 20) / 3
    for i, (icon_name, value, label) in enumerate(cells):
        cx = PAD + 10 + col_w * i + col_w / 2
        draw_icon(d, icon_name, dp(cx), dp(y + 24), 22, TEAL)
        txt_c(d, cx, y + 40, value, 18, INK, True)
        txt_c(d, cx, y + 64, label, 11, MUTED)
    y += 92 + 8
    txt(d, PAD, y, "Yang paling sering belum ditandai minggu ini: Subuh", 12, MUTED)
    y += 18
    txt(d, PAD, y, "(5 kali). Tidak apa-apa, kita jaga pelan-pelan.", 12, MUTED)
    y += 18 + 16

    # Pemilih tanggal
    card(d, y, 60)
    rr(d, PAD + 8, y + 8, 44, 44, 14, LIGHT_TEAL_BG)
    draw_icon(d, "chevron-left", dp(PAD + 30), dp(y + 30), 22, TEAL)
    rr(d, W - PAD - 52, y + 8, 44, 44, 14, LIGHT_TEAL_BG)
    draw_icon(d, "chevron-right", dp(W - PAD - 30), dp(y + 30), 22, TEAL)
    txt_c(d, W / 2, y + 10, "Minggu, 27 Des 2026", 15.5, INK, True)
    txt_c(d, W / 2, y + 34, "Hari ini", 12, MUTED)
    y += 60 + 12

    # Tandai lima sholat
    prayers = [
        ("sunrise", "Subuh", "04:16", 1),
        ("sun-medium", "Dzuhur", "11:57", 2),
        ("cloud-sun", "Ashar", "15:23", 1),
        ("sunset", "Maghrib", "18:12", 0),
        ("moon-star", "Isya", "19:27", 0),
    ]
    labels = ["Sudah", "Jamaah", "Qadha", "Kosong"]
    status_colors = [GREEN, TEAL, AMBER, GRAY]
    block_h = 36 + 8 + 44
    card_h = 14 + 5 * block_h + 4 * 14 + 14
    card(d, y, card_h)
    inner_x = PAD + 16
    inner_w = W - 2 * PAD - 32
    cy = y + 14
    for icon_name, name, time, status in prayers:
        d.ellipse((dp(inner_x), dp(cy), dp(inner_x + 36), dp(cy + 36)),
                  fill=LIGHT_TEAL_BG)
        draw_icon(d, icon_name, dp(inner_x + 18), dp(cy + 18), 19, TEAL)
        txt(d, inner_x + 46, cy + 1, name, 15.5, INK, True)
        txt(d, inner_x + 46, cy + 21, time, 12, MUTED)
        txt_r(d, inner_x + inner_w, cy + 8, labels[status - 1] if status else "Kosong",
              12.5, status_colors[status - 1] if status else GRAY, True)
        cy += 36 + 8
        chip_w = (inner_w - 18) / 4
        for i, label in enumerate(labels):
            cx = inner_x + i * (chip_w + 6)
            selected = (status == i + 1) or (status == 0 and i == 3)
            rr(d, cx, cy, chip_w, 44, 13,
               status_colors[i] if selected else CHIP_BG)
            txt_c(d, cx + chip_w / 2, cy + 14, label, 12.5,
                  WHITE if selected else MUTED, selected)
        cy += 44 + 14
    y += card_h + 16

    # Kalender Desember 2026 (1 Des = Selasa), hari ini 27.
    cal_h = 14 + 44 + 8 + 16 + 4 + 5 * 52 + 6 + 16 + 14
    card(d, y, cal_h)
    rr(d, PAD + 12, y + 14, 44, 44, 14, LIGHT_TEAL_BG)
    draw_icon(d, "chevron-left", dp(PAD + 34), dp(y + 36), 22, TEAL)
    rr(d, W - PAD - 56, y + 14, 44, 44, 14, LIGHT_TEAL_BG)
    draw_icon(d, "chevron-right", dp(W - PAD - 34), dp(y + 36), 22, TEAL)
    txt_c(d, W / 2, y + 24, "Desember 2026", 16, INK, True)
    wy = y + 14 + 44 + 8
    cell_w = (W - 2 * PAD - 24) / 7
    for i, label in enumerate(["Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"]):
        txt_c(d, PAD + 12 + cell_w * i + cell_w / 2, wy, label, 11, MUTED, True)
    gy = wy + 20
    done_map = {21: 4, 22: 5, 23: 5, 24: 3, 25: 5, 26: 5, 27: 3}
    for week in range(5):
        for dow in range(7):
            day = week * 7 + dow  # 1 Des Selasa -> sel pertama kosong (Senin)
            if day < 1 or day > 31:
                continue
            cx = PAD + 12 + cell_w * dow + 2
            cw = cell_w - 4
            done = done_map.get(day, 0)
            if day == 27:
                rr(d, cx, gy + 2, cw, 48, 12, TEAL)
                day_color, sub_color = WHITE, WHITE
            elif done == 5:
                rr(d, cx, gy + 2, cw, 48, 12, (223, 243, 228))
                day_color, sub_color = INK, MUTED
            else:
                day_color = INK if day < 27 else (201, 191, 169)
                sub_color = MUTED
            txt_c(d, cx + cw / 2, gy + 8, str(day), 13.5, day_color,
                  day == 27 or done == 5)
            if day <= 27:
                txt_c(d, cx + cw / 2, gy + 28, f"{done}/5", 10, sub_color)
        gy += 52
    txt_c(d, W / 2, gy + 6,
          "Ketuk tanggal untuk melihat/mengubah tanda", 11.5, MUTED)
    out = os.path.join(ROOT, "assets", "branding",
                       "qiblatku-preview-tracker-320dp.png")
    img.save(out)
    print(out, img.size)


def render_reminder_settings():
    img = Image.new("RGB", (dp(W), dp(580)), CREAM)
    d = ImageDraw.Draw(img)
    y = 14
    txt(d, PAD, y, "Pengaturan", 22, INK, True)
    y += 30
    txt(d, PAD, y, "Adzan otomatis & suara muadzin", 13, MUTED)
    y += 30

    card_h = 14 + 24 + 4 + 51 + 8 + 18 + 4 + 5 * 52 + 4 + 48 + 8 + 52 + 14
    card(d, y, card_h)
    inner_x = PAD + 16
    inner_w = W - 2 * PAD - 32
    cy = y + 14
    draw_icon(d, "bell-ring", dp(inner_x + 10), dp(cy + 10), 20, TEAL)
    txt(d, inner_x + 28, cy, "Pengingat & iqamah", 16, INK, True)
    cy += 28
    txt(d, inner_x, cy, "Pengingat ringan sebelum adzan dan jeda iqamah", 12, MUTED)
    cy += 17
    txt(d, inner_x, cy, "setelah adzan, diatur per sholat. Terpisah dari", 12, MUTED)
    cy += 17
    txt(d, inner_x, cy, "saklar adzan. Ketuk angka untuk mengubah.", 12, MUTED)
    cy += 17 + 8
    # Kepala kolom
    txt(d, inner_x, cy, "Sholat", 12, MUTED, True)
    chip_x1 = inner_x + inner_w - 72 - 8 - 72
    chip_x2 = inner_x + inner_w - 72
    txt_c(d, chip_x1 + 36, cy, "Sebelum", 12, MUTED, True)
    txt_c(d, chip_x2 + 36, cy, "Iqamah", 12, MUTED, True)
    cy += 22
    rows = [("Subuh", "10 mnt", "20 mnt"), ("Dzuhur", "10 mnt", "10 mnt"),
            ("Ashar", "15 mnt", "10 mnt"), ("Maghrib", "5 mnt", "5 mnt"),
            ("Isya", "Mati", "10 mnt")]
    for name, before, iqamah in rows:
        txt(d, inner_x, cy + 13, name, 15, INK)
        for cx, label in ((chip_x1, before), (chip_x2, iqamah)):
            rr(d, cx, cy + 4, 72, 44, 14, LIGHT_TEAL_BG)
            txt_c(d, cx + 36, cy + 17, label, 13.5, TEAL, True)
        cy += 52
    cy += 4
    txt(d, inner_x, cy + 13, "Getar pengingat & iqamah", 15, INK)
    # Saklar (gaya Android sederhana)
    sx = inner_x + inner_w - 52
    rr(d, sx, cy + 10, 52, 32, 16, TEAL)
    d.ellipse((dp(sx + 24), dp(cy + 13), dp(sx + 49), dp(cy + 38)), fill=WHITE)
    cy += 48 + 8
    btn_w = (inner_w - 8) / 2
    for i, (icon_name, label) in enumerate(
            [("bell-ring", "Uji pengingat"), ("timer", "Uji iqamah")]):
        bx = inner_x + i * (btn_w + 8)
        rr(d, bx, cy, btn_w, 52, 16, TEAL)
        f = font(BOLD, 13.5)
        label_w = d.textlength(label, font=f) / S
        start = bx + (btn_w - (18 + 6 + label_w)) / 2
        draw_icon(d, icon_name, dp(start + 9), dp(cy + 26), 18, WHITE)
        txt(d, start + 24, cy + 17, label, 13.5, WHITE, True)
    out = os.path.join(ROOT, "assets", "branding",
                       "qiblatku-preview-pengingat-320dp.png")
    img.save(out)
    print(out, img.size)


def gradient_card(img, x, y, w, h, r=20):
    grad = Image.new("RGB", (dp(w), dp(h)))
    gd = ImageDraw.Draw(grad)
    for i in range(dp(h)):
        t = i / max(1, dp(h) - 1)
        color = tuple(int(BLUE[c] + (BLUE2[c] - BLUE[c]) * t) for c in range(3))
        gd.line([(0, i), (dp(w), i)], fill=color)
    mask = Image.new("L", (dp(w), dp(h)), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, dp(w), dp(h)), radius=dp(r), fill=255)
    img.paste(grad, (dp(x), dp(y)), mask)


def render_widgets():
    img = Image.new("RGB", (dp(W), dp(490)), CREAM)
    d = ImageDraw.Draw(img)
    y = 14
    txt(d, PAD, y, "Widget layar utama", 22, INK, True)
    y += 36

    # Widget sedang selebar kartu (288dp)
    gradient_card(img, PAD, y, W - 2 * PAD, 118)
    d = ImageDraw.Draw(img)
    txt(d, PAD + 14, y + 12, "Ciledug, Kota Tangerang (demo)", 11, LIGHT_BLUE)
    txt(d, PAD + 14, y + 28, "Dzuhur 1 j 57 mnt lagi", 15, WHITE, True)
    rr(d, W - PAD - 14 - 72, y + 12, 72, 44, 12, DARK_GREEN)
    txt_c(d, W - PAD - 14 - 36, y + 25, "Kiblat", 13, WHITE, True)
    cells = [("04:16", "Subuh"), ("11:57", "Dzuhur"), ("15:23", "Ashar"),
             ("18:12", "Maghrib"), ("19:27", "Isya")]
    cell_w = (W - 2 * PAD - 28) / 5
    for i, (time, name) in enumerate(cells):
        cx = PAD + 14 + cell_w * i + 2
        cw = cell_w - 4
        if i == 1:
            rr(d, cx, y + 66, cw, 42, 12, BLUE2, outline=WHITE, width=dp(2))
        txt_c(d, cx + cw / 2, y + 72, time, 14, WHITE, True)
        txt_c(d, cx + cw / 2, y + 92, name, 11, LIGHT_BLUE)
    y += 118 + 16

    # Widget kecil pada lebar minimum 150dp, di tengah
    small_w, small_x = 150, (W - 150) / 2
    gradient_card(img, small_x, y, small_w, 132)
    d = ImageDraw.Draw(img)
    txt(d, small_x + 14, y + 16, "Ciledug\u2026", 11, LIGHT_BLUE)
    txt(d, small_x + 14, y + 32, "Berikutnya", 12, LIGHT_BLUE)
    rr(d, small_x + small_w - 14 - 64, y + 14, 64, 44, 12, DARK_GREEN)
    txt_c(d, small_x + small_w - 14 - 32, y + 27, "Kiblat", 13, WHITE, True)
    txt(d, small_x + 14, y + 68, "Maghrib", 24, WHITE, True)
    txt(d, small_x + 14, y + 100, "18:12 \u2022 1 j 57 mnt", 14, LIGHT_BLUE)
    y += 132 + 16

    # Banner iqamah di Beranda
    txt(d, PAD, y, "Banner iqamah di Beranda", 15, INK, True)
    y += 26
    rr(d, PAD, y, W - 2 * PAD, 62, 18, (255, 243, 214))
    draw_icon(d, "timer", dp(PAD + 25), dp(y + 31), 22, (154, 107, 18))
    txt(d, PAD + 46, y + 10, "Iqamah Maghrib dalam 03:24 —",
        14.5, (107, 78, 14), True)
    txt(d, PAD + 46, y + 32, "pukul 18:17", 14.5, (107, 78, 14), True)
    out = os.path.join(ROOT, "assets", "branding",
                       "qiblatku-preview-widget-320dp.png")
    img.save(out)
    print(out, img.size)


if __name__ == "__main__":
    render_tracker()
    render_reminder_settings()
    render_widgets()
