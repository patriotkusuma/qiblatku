#!/usr/bin/env python3
"""Pratinjau v1.0.0 pada lebar 320dp, tema terang dan gelap.

Mockup setia-metrik (bukan tangkapan layar perangkat) untuk Beranda mode
Ramadhan, layar Ramadhan/tracker puasa, dan kalkulator zakat. Warna sama
dengan token MainActivity (themed() untuk pastel, teks token tema).
Menghasilkan enam PNG di assets/branding/.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import ROOT, WHITE, dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v03 import widget_art  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD = 320, 16
LIGHT = dict(bg=(251, 243, 226), card=WHITE, ink=(46, 42, 35),
             muted=(102, 90, 70), teal=(11, 107, 116), teal_bg=(11, 107, 116),
             green=(31, 92, 70), soft=(223, 243, 228), seg=(241, 228, 200),
             chip=(234, 244, 242))
DARK = dict(bg=(23, 21, 18), card=(36, 32, 25), ink=(243, 236, 220),
            muted=(180, 168, 143), teal=(47, 168, 181), teal_bg=(11, 107, 116),
            green=(139, 216, 176), soft=(30, 58, 42), seg=(44, 38, 32),
            chip=(34, 48, 44))


def save(img, name):
    out = os.path.join(ROOT, "assets/branding", name)
    img.save(out)
    print(out, img.size)


def header(d, p, title):
    rr(d, PAD, 16, 44, 44, 14, p["seg"])
    draw_icon(d, "chevron-left", dp(PAD + 22), dp(38), 22, p["ink"])
    txt(d, PAD + 56, 25, title, 20, p["ink"], True)


def segmented(d, p, x, y, w, labels, selected):
    rr(d, x, y, w, 48, 22, p["seg"])
    cw = (w - 8) / len(labels)
    for i, label in enumerate(labels):
        if i == selected:
            rr(d, x + 4 + cw * i, y + 4, cw, 40, 18, p["card"])
        txt_c(d, x + 4 + cw * (i + 0.5), y + 15, label, 13,
              p["ink"] if i == selected else p["muted"], i == selected)


def ramadan_card(img, p, y):
    d = ImageDraw.Draw(img, "RGBA")
    rr(d, PAD, y, W - 2 * PAD, 132, 22, p["soft"])
    draw_icon(d, "moon-star", dp(PAD + 27), dp(y + 26), 22, p["green"])
    txt(d, PAD + 46, y + 16, "Ramadhan", 16, p["ink"], True)
    draw_icon(d, "chevron-right", dp(W - PAD - 20), dp(y + 26), 22, p["muted"])
    cells = [("04:06", "Imsak"), ("04:16", "Subuh"), ("18:10", "Berbuka")]
    cw = (W - 2 * PAD - 32 - 16) / 3
    for i, (time, label) in enumerate(cells):
        x = PAD + 16 + i * (cw + 8)
        rr(d, x, y + 48, cw, 52, 16, p["card"])
        txt_c(d, x + cw / 2, y + 57, time, 16, p["ink"], True)
        txt_c(d, x + cw / 2, y + 79, label, 11.5, p["muted"])
    txt_c(d, W / 2, y + 108, "Berbuka 6 j 10 mnt lagi", 13, p["green"], True)
    return y + 132


def render_home(p, dark):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    rr(d, PAD, 16, 48, 48, 14, p["chip"])
    draw_icon(d, "mosque", dp(PAD + 24), dp(40), 28, p["teal"])
    txt(d, PAD + 60, 18, "Assalamu'alaikum", 17, p["ink"], True)
    txt(d, PAD + 60, 42, "1 Ramadhan 1448 H", 11.5, p["muted"])
    y = 78
    card_h = 210
    d = widget_art(img, PAD, y, W - 2 * PAD, card_h, "ramadan")
    draw_icon(d, "map-pin", dp(PAD + 25), dp(y + 25), 18, WHITE)
    txt(d, PAD + 40, y + 15, "Ciledug, Kota Tangerang", 14, WHITE, True)
    txt(d, PAD + 16, y + 52, "06:10:24", 38, WHITE, True)
    txt(d, PAD + 16, y + 98, "menuju Dzuhur pukul 11:56", 13, (227, 241, 252))
    strip_y = y + card_h - 68
    rr(d, PAD + 10, strip_y, W - 2 * PAD - 20, 56, 16, (23, 73, 127, 230))
    times = [("04:16", "Subuh"), ("11:56", "Dzuhur"), ("15:23", "Ashar"),
             ("18:10", "Maghrib"), ("19:27", "Isya")]
    col_w = (W - 2 * PAD - 20) / 5
    for i, (t, name) in enumerate(times):
        cx = PAD + 10 + col_w * (i + 0.5)
        txt_c(d, cx, strip_y + 9, t, 12, WHITE, True)
        txt_c(d, cx, strip_y + 30, name, 10, (227, 241, 252))
    y += card_h + 12
    y = ramadan_card(img, p, y) + 16
    txt(d, PAD, y, "Menu", 17, p["ink"], True)
    y += 30
    tiles = [("compass", "Kiblat", (30, 127, 168)), ("mosque", "Jadwal", (74, 111, 196)),
             ("map-pin", "Lokasi", (217, 111, 30)), ("hand-heart", "Do'a", (62, 142, 79)),
             ("orbit", "Dzikir", (176, 125, 16)), ("list-checks", "Tracker", (126, 95, 199)),
             ("notebook-pen", "Catatan", (217, 95, 54)), ("moon-star", "Ramadhan", (37, 107, 79)),
             ("hand-heart", "Zakat", (11, 107, 116)), ("book-open", "Belajar", (90, 120, 60)),
             ("calendar-days", "Kalender", (91, 75, 138)), ("info", "Tentang", (201, 79, 131))]
    tile_w = (W - 2 * PAD) / 4
    d = ImageDraw.Draw(img, "RGBA")
    for i, (icon_name, label, color) in enumerate(tiles):
        cx = PAD + tile_w * (i % 4 + 0.5)
        ty = y + (i // 4) * 92
        rr(d, cx - 28, ty, 56, 56, 18, color)
        draw_icon(d, icon_name, dp(cx), dp(ty + 28), 26, WHITE)
        txt_c(d, cx, ty + 62, label, 11.5, p["ink"])
    save(img, f"qiblatku-preview-beranda-ramadan-v100-320dp{'-gelap' if dark else ''}.png")


def choice_row(d, p, y, label, value):
    txt(d, PAD + 16, y + 14, label, 15, p["ink"])
    rr(d, W - PAD - 16 - 92, y + 2, 92, 44, 14, p["chip"])
    txt_c(d, W - PAD - 16 - 46, y + 15, value, 13.5, p["teal"], True)


def render_ramadan(p, dark):
    img = Image.new("RGB", (dp(W), dp(900)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Ramadhan")
    txt(d, PAD + 54, 72, "Hari ini 1 Ramadhan 1448 H.", 12.5, p["muted"])
    txt(d, PAD + 54, 90, "Penetapan resmi dapat beda 1 hari.", 12.5, p["muted"])
    y = ramadan_card(img, p, 122) + 16
    d = ImageDraw.Draw(img, "RGBA")
    rr(d, PAD, y, W - 2 * PAD, 252, 22, p["card"])
    draw_icon(d, "moon-star", dp(PAD + 27), dp(y + 27), 22, p["teal"])
    txt(d, PAD + 46, y + 16, "Mode & pengingat", 16, p["ink"], True)
    segmented(d, p, PAD + 16, y + 50, W - 2 * PAD - 32,
              ["Otomatis", "Nyala", "Mati"], 0)
    choice_row(d, p, y + 112, "Imsak sebelum Subuh", "10 mnt")
    choice_row(d, p, y + 162, "Pengingat sahur", "30 mnt")
    txt(d, PAD + 16, y + 222, "Pengingat berbuka", 15, p["ink"])
    rr(d, W - PAD - 16 - 52, y + 214, 52, 30, 15, p["teal_bg"])
    d.ellipse([dp(W - PAD - 16 - 28), dp(y + 217), dp(W - PAD - 19), dp(y + 241)],
              fill=WHITE)
    y += 252 + 16
    rr(d, PAD, y, W - 2 * PAD, 330, 22, p["card"])
    draw_icon(d, "list-checks", dp(PAD + 27), dp(y + 27), 22, p["teal"])
    txt(d, PAD + 46, y + 16, "Tracker puasa", 16, p["ink"], True)
    rr(d, PAD + 16, y + 50, W - 2 * PAD - 32, 56, 18, p["seg"])
    draw_icon(d, "chevron-left", dp(PAD + 38), dp(y + 78), 22, p["ink"])
    txt_c(d, W / 2, y + 60, "Hari ini", 15, p["ink"], True)
    txt_c(d, W / 2, y + 81, "1 Ramadhan 1448 H", 11.5, p["muted"])
    draw_icon(d, "chevron-right", dp(W - PAD - 38), dp(y + 78), 22, p["ink"])
    txt(d, PAD + 16, y + 120, "Puasa hari ini", 13, p["muted"], True)
    segmented(d, p, PAD + 16, y + 142, W - 2 * PAD - 32,
              ["Puasa", "Tidak", "Qadha", "Kosong"], 0)
    txt(d, PAD + 16, y + 204, "Tarawih malam ini", 13, p["muted"], True)
    segmented(d, p, PAD + 16, y + 226, W - 2 * PAD - 32,
              ["Sudah", "Tidak", "Belum"], 0)
    choice_row(d, p, y + 284, "Rakaat tarawih", "11 rakaat")
    save(img, f"qiblatku-preview-ramadhan-v100-320dp{'-gelap' if dark else ''}.png")


def number_field(d, p, y, label, value):
    txt(d, PAD + 16, y, label, 13, p["muted"], True)
    rr(d, PAD + 16, y + 22, W - 2 * PAD - 32, 48, 14, p["seg"])
    txt(d, PAD + 30, y + 36, value, 16, p["ink"])


def render_zakat(p, dark):
    img = Image.new("RGB", (dp(W), dp(900)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Zakat")
    txt(d, PAD + 54, 72, "Perkiraan bantu hitung, bukan fatwa.", 12.5, p["muted"])
    y = 112
    rr(d, PAD, y, W - 2 * PAD, 248, 22, p["card"])
    draw_icon(d, "hand-heart", dp(PAD + 27), dp(y + 27), 22, p["teal"])
    txt(d, PAD + 46, y + 16, "Harga acuan", 16, p["ink"], True)
    txt(d, PAD + 16, y + 46, "Nilai awal contoh, periksa harga terkini.", 12, p["muted"])
    number_field(d, p, y + 74, "Harga emas per gram (Rp)", "1000000")
    number_field(d, p, y + 152, "Harga beras per kg (Rp)", "15000")
    y += 248 + 14
    segmented(d, p, PAD, y, W - 2 * PAD, ["Penghasilan", "Tabungan", "Fitrah"], 0)
    y += 62
    rr(d, PAD, y, W - 2 * PAD, 196, 22, p["card"])
    draw_icon(d, "hand-heart", dp(PAD + 27), dp(y + 27), 22, p["teal"])
    txt(d, PAD + 46, y + 16, "Zakat penghasilan", 16, p["ink"], True)
    number_field(d, p, y + 52, "Penghasilan per bulan (Rp)", "10000000")
    segmented(d, p, PAD + 16, y + 134, W - 2 * PAD - 32, ["Bulanan", "Tahunan"], 0)
    y += 196 + 12
    rr(d, PAD, y, W - 2 * PAD, 150, 20, p["soft"])
    txt(d, PAD + 16, y + 14, "Nisab 85 gram emas: Rp85.000.000", 13, p["ink"])
    txt(d, PAD + 16, y + 36, "per tahun, Rp7.083.333 per bulan.", 13, p["ink"])
    txt(d, PAD + 16, y + 62, "Mencapai nisab, zakat wajib menurut", 13, p["ink"])
    txt(d, PAD + 16, y + 84, "hitungan ini.", 13, p["ink"])
    txt(d, PAD + 16, y + 112, "Zakat per bulan: Rp250.000", 19, p["green"], True)
    y += 150 + 12
    rr(d, PAD, y, W - 2 * PAD, 52, 16, p["chip"])
    draw_icon(d, "share-2", dp(W / 2 - 62), dp(y + 26), 20, p["teal"])
    txt(d, W / 2 - 42, y + 16, "Bagikan Hasil", 14.5, p["teal"], True)
    save(img, f"qiblatku-preview-zakat-v100-320dp{'-gelap' if dark else ''}.png")


if __name__ == "__main__":
    for palette, dark in ((LIGHT, False), (DARK, True)):
        render_home(palette, dark)
        render_ramadan(palette, dark)
        render_zakat(palette, dark)
