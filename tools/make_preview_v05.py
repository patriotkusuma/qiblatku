#!/usr/bin/env python3
"""Pratinjau layar v0.5 Qiblatku pada lebar 320dp (skala 2x).

Mockup setia-metrik dari layout aplikasi (bukan tangkapan layar
perangkat): margin 16dp, palet gelap v0.5, ikon Lucide dari SVG sumber,
ilustrasi kartu dari assets/time-of-day/.
Menghasilkan di assets/branding/:
  qiblatku-preview-beranda-gelap-320dp.png
  qiblatku-preview-metode-320dp.png
  qiblatku-preview-lokasi-320dp.png
  qiblatku-preview-cadangan-320dp.png
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import (  # noqa: E402
    BOLD, GOLD, LIGHT_BLUE, REG, ROOT, TEAL, WHITE, dp, draw_icon, font,
)
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v03 import widget_art  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W = 320
PAD = 16
# Palet terang (sama dengan aplikasi)
CREAM = (251, 243, 226)
INK = (46, 42, 35)
MUTED = (138, 127, 106)
SOFT = (234, 244, 242)
GREEN_BG = (223, 243, 228)
DARK_GREEN = (31, 92, 70)
# Palet gelap v0.5 (sama dengan MainActivity.themed)
D_BG = (23, 21, 18)
D_CARD = (36, 32, 25)
D_INK = (243, 236, 220)
D_MUTED = (180, 168, 143)
D_TEAL = (47, 168, 181)
D_SOFT = (34, 48, 44)
D_GREEN_BG = (30, 58, 42)
D_SEG = (44, 38, 32)
RED = (213, 69, 69)


def wrap(d, s, size, max_w_dp, bold=False):
    fnt = font(BOLD if bold else REG, size)
    words, lines, cur = s.split(), [], ""
    for word in words:
        trial = (cur + " " + word).strip()
        if d.textlength(trial, font=fnt) <= dp(max_w_dp) or not cur:
            cur = trial
        else:
            lines.append(cur)
            cur = word
    if cur:
        lines.append(cur)
    return lines


def save(img, name):
    out = os.path.join(ROOT, "assets/branding", name)
    img.save(out)
    print(out, img.size)


def render_beranda_gelap():
    img = Image.new("RGB", (dp(W), dp(760)), D_BG)
    d = ImageDraw.Draw(img, "RGBA")
    # Kepala: logo | salam + tanggal | lonceng
    rr(d, PAD, 16, 48, 48, 14, D_SOFT)
    draw_icon(d, "mosque", dp(PAD + 24), dp(40), 28, D_TEAL)
    txt(d, PAD + 60, 18, "Assalamu'alaikum", 17, D_INK, True)
    txt(d, PAD + 60, 42, "Minggu, 27 Des 2026", 11.5, D_MUTED)
    txt(d, PAD + 60, 58, "18 Rajab 1448 H", 11.5, D_MUTED)
    rr(d, W - PAD - 44, 18, 44, 44, 14, D_SOFT)
    draw_icon(d, "bell", dp(W - PAD - 22), dp(40), 22, D_TEAL)
    # Kartu jadwal berilustrasi malam
    y = 80
    widget_art(img, PAD, y, W - 2 * PAD, 216, "malam")
    d = ImageDraw.Draw(img, "RGBA")
    # Scrim kiri
    for i in range(60):
        alpha = int(150 * (1 - i / 60))
        d.rectangle((dp(PAD + i * 3), dp(y), dp(PAD + i * 3 + 3), dp(y + 216)),
                    fill=(11, 53, 87, alpha))
    draw_icon(d, "map-pin", dp(PAD + 25), dp(y + 24), 18, WHITE)
    txt(d, PAD + 40, y + 15, "Rumah (demo)", 15, WHITE, True)
    txt(d, PAD + 40, y + 36, "-6,2300, 106,7200", 11.5, LIGHT_BLUE)
    txt(d, PAD + 18, y + 66, "Subuh berikutnya", 13, LIGHT_BLUE)
    txt(d, PAD + 18, y + 86, "04:16", 40, WHITE, True)
    txt(d, PAD + 18, y + 134, "8 j 20 mnt lagi", 13, LIGHT_BLUE)
    # Strip lima waktu
    rr(d, PAD + 10, y + 162, W - 2 * PAD - 20, 44, 16, (23, 73, 127, 217))
    times = [("04:16", "Subuh"), ("11:56", "Dzuhur"), ("15:23", "Ashar"),
             ("18:10", "Maghrib"), ("19:27", "Isya")]
    col_w = (W - 2 * PAD - 20) / 5
    for i, (t, name) in enumerate(times):
        cx = PAD + 10 + col_w * (i + 0.5)
        if i == 0:
            rr(d, PAD + 10 + col_w * i + 3, y + 166, col_w - 6, 36, 12,
               (46, 134, 201))
        txt_c(d, cx, y + 170, t, 12.5, WHITE, True)
        txt_c(d, cx, y + 188, name, 10.5, LIGHT_BLUE)
    y += 216 + 14
    # Tombol kiblat
    rr(d, PAD, y, W - 2 * PAD, 64, 20, DARK_GREEN)
    draw_icon(d, "navigation", dp(PAD + 30), dp(y + 32), 24, WHITE)
    txt(d, PAD + 54, y + 12, "Arah Kiblat 295°", 16, WHITE, True)
    txt(d, PAD + 54, y + 36, "Jarak ke Ka'bah 7.909 km", 12,
        (207, 232, 216))
    draw_icon(d, "chevron-right", dp(W - PAD - 24), dp(y + 32), 22, WHITE)
    y += 64 + 16
    # Ubin menu 4 kolom
    tiles = [("compass", "Kiblat", (14, 124, 134)),
             ("mosque", "Jadwal", (46, 134, 201)),
             ("map-pin", "Lokasi", (46, 158, 91)),
             ("hand-heart", "Do'a", (201, 138, 27)),
             ("orbit", "Dzikir", (91, 75, 138)),
             ("list-checks", "Tracker", (31, 92, 70)),
             ("notebook-pen", "Catatan", (180, 90, 60)),
             ("info", "Tentang", (110, 100, 85))]
    tile_w = (W - 2 * PAD - 3 * 10) / 4
    for i, (icon_name, label, color) in enumerate(tiles):
        x = PAD + (i % 4) * (tile_w + 10)
        ty = y + (i // 4) * 96
        rr(d, x, ty, tile_w, 86, 18, color)
        draw_icon(d, icon_name, dp(x + tile_w / 2), dp(ty + 30), 28, WHITE)
        txt_c(d, x + tile_w / 2, ty + 56, label, 12, WHITE, True)
    y += 2 * 96 + 10
    # Navigasi bawah
    rr(d, PAD, y, W - 2 * PAD, 72, 26, DARK_GREEN)
    nav = [("house", "Beranda", True), ("mosque", "Jadwal", False),
           ("compass", "Kiblat", False), ("settings", "Atur", False)]
    nav_w = (W - 2 * PAD - 12) / 4
    for i, (icon_name, label, selected) in enumerate(nav):
        x = PAD + 6 + i * nav_w
        if selected:
            rr(d, x + 3, y + 6, nav_w - 6, 60, 20, GOLD)
        color = INK if selected else WHITE
        draw_icon(d, icon_name, dp(x + nav_w / 2), dp(y + 28), 22, color)
        txt_c(d, x + nav_w / 2, y + 46, label, 12, color, selected)
    save(img, "qiblatku-preview-beranda-gelap-320dp.png")


def settings_header(d, subtitle):
    txt(d, PAD, 16, "Pengaturan", 22, INK, True)
    txt(d, PAD, 46, subtitle, 13, MUTED)
    return 76


def section_head(d, y, icon_name, label):
    draw_icon(d, icon_name, dp(PAD + 26), dp(y + 10), 20, TEAL)
    txt(d, PAD + 44, y, label, 16, INK, True)
    return y + 28


def segmented(d, y, labels, selected, x=PAD + 16, w=W - 2 * PAD - 32):
    rr(d, x, y, w, 44, 22, (241, 228, 200))
    cell_w = (w - 8) / len(labels)
    for i, label in enumerate(labels):
        cx = x + 4 + cell_w * (i + 0.5)
        if i == selected:
            rr(d, x + 4 + cell_w * i, y + 4, cell_w, 36, 18, WHITE)
        txt_c(d, cx, y + 14, label, 13,
              INK if i == selected else MUTED, i == selected)
    return y + 44


def render_metode():
    img = Image.new("RGB", (dp(W), dp(1132)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = settings_header(d, "Adzan, metode, lokasi, tampilan, dan cadangan")
    rr(d, PAD, y, W - 2 * PAD, 1028, 22, WHITE)
    y += 14
    y = section_head(d, y, "clock", "Metode perhitungan")
    for line in wrap(d, "Metode aktif: Kemenag RI (Subuh 20°, Isya 18°, "
                        "Ashar Syafi'i). Perubahan langsung menghitung "
                        "ulang jadwal, alarm, dan widget.",
                     12, W - 2 * PAD - 32):
        txt(d, PAD + 16, y, line, 12, MUTED)
        y += 16
    y += 6
    methods = [
        ("Kemenag RI", "Subuh 20°, Isya 18°, ihtiyath +2 menit", True),
        ("Muslim World League", "Subuh 18°, Isya 17°", False),
        ("ISNA Amerika Utara", "Subuh 15°, Isya 15°", False),
        ("Mesir", "Subuh 19,5°, Isya 17,5°", False),
        ("Makkah Umm al-Qura", "Subuh 18,5°, Isya Maghrib + 90 menit", False),
        ("Kustom", "Subuh 20°, Isya 18° — ketuk untuk ubah", False),
    ]
    for label, detail, selected in methods:
        rr(d, PAD + 16, y, W - 2 * PAD - 32, 56, 16,
           GREEN_BG if selected else SOFT)
        txt(d, PAD + 28, y + 8, label, 15, INK, True)
        txt(d, PAD + 28, y + 32, detail, 11.5, MUTED)
        if selected:
            draw_icon(d, "check", dp(W - PAD - 38), dp(y + 28), 20,
                      DARK_GREEN)
        y += 56 + 6
    for line in wrap(d, "Catatan: Isya Makkah adalah Maghrib + 90 menit. "
                        "Pada bulan Ramadhan sebagian kalender memakai "
                        "+120 menit; mode Ramadhan menyusul.",
                     11.5, W - 2 * PAD - 32):
        txt(d, PAD + 16, y, line, 11.5, MUTED)
        y += 15
    y += 8
    txt(d, PAD + 16, y, "Mazhab Ashar", 13, MUTED, True)
    y += 22
    y = segmented(d, y, ["Syafi'i (faktor 1)", "Hanafi (faktor 2)"], 0)
    y += 12
    for line in wrap(d, "Penyesuaian ihtiyath per sholat "
                        "(menit, menimpa bawaan metode)",
                     13, W - 2 * PAD - 32, bold=True):
        txt(d, PAD + 16, y, line, 13, MUTED, True)
        y += 17
    y += 2
    rows = [("Subuh", "Bawaan (+2)"), ("Syuruq", "Bawaan (-2)"),
            ("Dzuhur", "Bawaan (+2)"), ("Ashar", "+5 mnt"),
            ("Maghrib", "Bawaan (+2)"), ("Isya", "Bawaan (+2)")]
    for name, label in rows:
        txt(d, PAD + 16, y + 14, name, 15, INK)
        rr(d, W - PAD - 16 - 132, y, 132, 44, 14, SOFT)
        txt_c(d, W - PAD - 16 - 66, y + 14, label, 13.5, TEAL, True)
        y += 48
    save(img, "qiblatku-preview-metode-320dp.png")


def render_lokasi():
    img = Image.new("RGB", (dp(W), dp(820)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    txt(d, PAD, 16, "Lokasi tersimpan", 22, INK, True)
    txt(d, PAD, 46, "Rumah (demo)", 16, INK, True)
    txt(d, PAD, 70, "-6,2300, 106,7200", 12.5, MUTED)
    txt(d, PAD, 88, "Sumber: Demo", 12.5, MUTED)
    y = 122
    txt(d, PAD, y, "Lokasi tersimpan", 13, MUTED, True)
    y += 24
    locations = [
        ("Rumah", "Ciledug, Kota Tangerang • Demo • -6,2300, 106,7200",
         True, False),
        ("Kantor", "Kebayoran Baru, Jakarta Selatan • GPS • -6,2383, 106,8006",
         False, True),
        ("Kampung halaman", "Lokasi manual • Manual • -7,7956, 110,3695",
         False, True),
    ]
    for name, sub, active, deletable in locations:
        rr(d, PAD, y, W - 2 * PAD, 64, 16, GREEN_BG if active else SOFT)
        txt(d, PAD + 12, y + 10, name, 15, INK, True)
        # Subjudul dipotong elipsis agar tidak menabrak ikon
        fnt = font(REG, 11.5)
        max_w = dp(W - 2 * PAD - 24 - (44 * 2 + (24 if active else 0)))
        label = sub
        while d.textlength(label, font=fnt) > max_w and len(label) > 4:
            label = label[:-4].rstrip() + "..."
        txt(d, PAD + 12, y + 36, label, 11.5, MUTED)
        x = W - PAD - 44
        if deletable:
            draw_icon(d, "trash-2", dp(x + 22), dp(y + 32), 20, RED)
            x -= 44
        draw_icon(d, "pencil", dp(x + 22), dp(y + 32), 20, TEAL)
        if active:
            draw_icon(d, "check", dp(x - 14), dp(y + 32), 20, DARK_GREEN)
        y += 64 + 8
    y += 6
    options = [
        ("locate-fixed", "Perbarui lokasi aktif dengan GPS"),
        ("plus", "Tambah lokasi baru dari GPS"),
        ("pencil", "Tambah lokasi manual"),
        ("map-pin", "Ubah koordinat lokasi aktif"),
        ("rotate-ccw", "Kembali ke lokasi demo"),
    ]
    for icon_name, label in options:
        draw_icon(d, icon_name, dp(PAD + 15), dp(y + 24), 22, TEAL)
        txt(d, PAD + 40, y + 15, label, 15.5, INK)
        y += 48
    y += 12
    rr(d, PAD, y, W - 2 * PAD, 92, 18, WHITE)
    for i, line in enumerate(wrap(
            d, "Bila titik GPS jauh dari lokasi aktif (lebih dari 25 km), "
               "aplikasi menawarkan menyimpannya sebagai lokasi baru. "
               "GPS hanya dibaca saat tombol ditekan.",
            12, W - 2 * PAD - 32)):
        txt(d, PAD + 16, y + 14 + i * 16, line, 12, MUTED)
    save(img, "qiblatku-preview-lokasi-320dp.png")


def render_cadangan():
    img = Image.new("RGB", (dp(W), dp(900)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = settings_header(d, "Adzan, metode, lokasi, tampilan, dan cadangan")
    # Kartu tampilan
    rr(d, PAD, y, W - 2 * PAD, 252, 22, WHITE)
    yy = section_head(d, y + 14, "moon", "Tampilan")
    for line in wrap(d, "Tema berlaku di semua layar; ilustrasi kartu dan "
                        "widget tetap tampil. Ukuran huruf mengalikan "
                        "ukuran huruf sistem.", 12, W - 2 * PAD - 32):
        txt(d, PAD + 16, yy, line, 12, MUTED)
        yy += 16
    yy += 8
    txt(d, PAD + 16, yy, "Tema", 13, MUTED, True)
    yy += 22
    yy = segmented(d, yy, ["Terang", "Gelap", "Sistem"], 1)
    yy += 12
    txt(d, PAD + 16, yy, "Ukuran huruf aplikasi", 13, MUTED, True)
    yy += 22
    segmented(d, yy, ["90%", "100%", "115%", "130%"], 1)
    y += 252 + 16
    # Kartu cadangan
    rr(d, PAD, y, W - 2 * PAD, 268, 22, WHITE)
    yy = section_head(d, y + 14, "shield-check", "Cadangan data")
    for line in wrap(d, "Satu berkas JSON berisi pengaturan, lokasi "
                        "tersimpan, tracker, catatan, favorit, riwayat "
                        "dzikir, dan penanda Al-Qur'an. Berkas hanya "
                        "disimpan/dibagikan olehmu; aplikasi tidak "
                        "mengunggah apa pun.", 12, W - 2 * PAD - 32):
        txt(d, PAD + 16, yy, line, 12, MUTED)
        yy += 16
    yy += 10
    half = (W - 2 * PAD - 32 - 8) / 2
    for i, (icon_name, label) in enumerate(
            [("share-2", "Ekspor"), ("plus", "Impor")]):
        x = PAD + 16 + i * (half + 8)
        rr(d, x, yy, half, 52, 16, TEAL)
        draw_icon(d, icon_name, dp(x + half / 2 - 34), dp(yy + 26), 18, WHITE)
        txt(d, x + half / 2 - 18, yy + 17, label, 13.5, WHITE, True)
    yy += 52 + 10
    rr(d, PAD + 16, yy, W - 2 * PAD - 32, 52, 16, WHITE)
    d.rounded_rectangle(
        (dp(PAD + 16), dp(yy), dp(W - PAD - 16), dp(yy + 52)),
        radius=dp(16), outline=SOFT, width=2)
    draw_icon(d, "share-2", dp(W / 2 - 88), dp(yy + 26), 20, TEAL)
    txt(d, W / 2 - 72, yy + 17, "Bagikan berkas cadangan", 14.5, TEAL, True)
    y += 268 + 16
    # Dialog ringkasan impor
    rr(d, PAD, y, W - 2 * PAD, 252, 22, WHITE)
    txt(d, PAD + 20, y + 16, "Pulihkan cadangan ini?", 17, INK, True)
    lines = [
        "Cadangan dibuat 27 Des 2026 07.30",
        "Pengaturan: 42 item",
        "Tracker sholat: 128 catatan",
        "Catatan ibadah: 6 catatan",
        "Lokasi tersimpan: 3 lokasi",
        "",
        "Data saat ini akan diganti dengan isi",
        "cadangan. Tindakan ini tidak dapat",
        "dibatalkan.",
    ]
    for i, line in enumerate(lines):
        txt(d, PAD + 20, y + 52 + i * 17, line, 13, MUTED)
    txt_r = "PULIHKAN"
    fnt = font(BOLD, 14)
    d.text((dp(W - PAD - 20) - d.textlength(txt_r, font=fnt), dp(y + 216)),
           txt_r, font=fnt, fill=TEAL)
    batal = "BATAL"
    d.text((dp(W - PAD - 20) - d.textlength(txt_r, font=fnt) - dp(16)
            - d.textlength(batal, font=fnt), dp(y + 216)),
           batal, font=fnt, fill=TEAL)
    save(img, "qiblatku-preview-cadangan-320dp.png")


if __name__ == "__main__":
    render_beranda_gelap()
    render_metode()
    render_lokasi()
    render_cadangan()
