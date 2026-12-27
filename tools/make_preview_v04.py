#!/usr/bin/env python3
"""Pratinjau layar v0.4 Qiblatku pada lebar 320dp (skala 2x).

Mockup setia-metrik dari layout aplikasi (bukan tangkapan layar
perangkat): margin 16dp, kartu putih membulat, ikon Lucide dari SVG
sumber, ilustrasi widget dari assets/time-of-day/.
Menghasilkan di assets/branding/:
  qiblatku-preview-belajar-320dp.png
  qiblatku-preview-quran-daftar-320dp.png
  qiblatku-preview-quran-baca-320dp.png
  qiblatku-preview-asmaul-320dp.png
  qiblatku-preview-kalender-hijriah-320dp.png
  qiblatku-preview-widget-minimum.png (kecil 110x110, sedang 250x110)
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import (  # noqa: E402
    BOLD, CREAM, DARK_GREEN, GOLD, INK, LIGHT_BLUE, MUTED, REG, ROOT, S,
    TEAL, WHITE, dp, draw_icon, font,
)
from make_preview_v02 import card, rr, txt, txt_c, txt_r  # noqa: E402
from make_preview_v03 import arabic_font, header, search_box, widget_art  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W = 320
PAD = 16
LIGHT_TEAL_BG = (234, 244, 242)
GREEN_BG = (223, 243, 228)
AMBER_BG = (255, 243, 214)
AMBER = (154, 107, 18)
PURPLE_BG = (227, 217, 247)
PURPLE = (91, 75, 138)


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


def arabic_r(d, x_right, y, s, size, color=INK):
    fnt = arabic_font(size)
    d.text((dp(x_right) - d.textlength(s, font=fnt), dp(y)), s,
           font=fnt, fill=color)


def arabic_c(d, cx, y, s, size, color=INK):
    fnt = arabic_font(size)
    d.text((dp(cx) - d.textlength(s, font=fnt) / 2, dp(y)), s,
           font=fnt, fill=color)


def menu_row(d, y, icon_name, title, sub, bg, tint, h=64):
    card(d, y, h)
    rr(d, PAD + 14, y + (h - 44) / 2, 44, 44, 22, bg)
    draw_icon(d, icon_name, dp(PAD + 36), dp(y + h / 2), 22, tint)
    txt(d, PAD + 70, y + h / 2 - 20, title, 15.5, INK, True)
    for i, line in enumerate(wrap(d, sub, 12, W - 2 * PAD - 122)[:2]):
        txt(d, PAD + 70, y + h / 2 + 2 + i * 15, line, 12, MUTED)
    draw_icon(d, "chevron-right", dp(W - PAD - 25), dp(y + h / 2), 22, MUTED)
    return y + h


def render_belajar():
    img = Image.new("RGB", (dp(W), dp(1010)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = header(d, "Belajar",
               "Al-Qur'an, Asmaul Husna, kalender Hijriah, dan "
               "pengingat puasa sunnah. Semuanya terbaca offline.")
    # Kartu ayat harian
    rr(d, PAD, y, W - 2 * PAD, 168, 22, DARK_GREEN)
    txt(d, PAD + 18, y + 14, "AYAT HARIAN", 11.5, GOLD, True)
    arabic_r(d, W - PAD - 18, y + 34,
             "إِنَّ مَعَ ٱلْعُسْرِ يُسْرًا", 22, WHITE)
    for i, line in enumerate(wrap(
            d, "Sesungguhnya sesudah kesulitan itu ada kemudahan.",
            13.5, W - 2 * PAD - 36)):
        txt(d, PAD + 18, y + 92 + i * 18, line, 13.5, WHITE)
    txt(d, PAD + 18, y + 140, "QS. Asy-Syarh ayat 6", 12,
        (207, 232, 216), True)
    y += 168 + 14
    y = menu_row(d, y, "book-open", "Al-Qur'an",
                 "Terakhir: Al-Kahf ayat 10", GREEN_BG, DARK_GREEN)
    y += 10
    y = menu_row(d, y, "star", "Asmaul Husna",
                 "99 nama Allah dan artinya", AMBER_BG, AMBER)
    y += 10
    y = menu_row(d, y, "calendar-days", "Kalender Hijriah",
                 "Hari ini 18 Rajab 1448 H • hari penting Islam",
                 PURPLE_BG, PURPLE)
    y += 14
    # Hadits harian
    card(d, y, 172)
    txt(d, PAD + 18, y + 14, "HADITS HARIAN", 11.5, TEAL, True)
    arabic_r(d, W - PAD - 18, y + 34,
             "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ", 20, INK)
    for i, line in enumerate(wrap(
            d, "Sesungguhnya setiap amal tergantung pada niatnya, "
               "dan setiap orang mendapatkan sesuai niatnya.",
            13.5, W - 2 * PAD - 36)):
        txt(d, PAD + 18, y + 88 + i * 18, line, 13.5, INK)
    txt(d, PAD + 18, y + 146, "HR. Bukhari no. 1 dan Muslim no. 1907",
        12, MUTED, True)
    y += 172 + 14
    # Puasa sunnah
    card(d, y, 150)
    draw_icon(d, "moon-star", dp(PAD + 26), dp(y + 24), 20, TEAL)
    txt(d, PAD + 44, y + 14, "Puasa sunnah", 16, INK, True)
    for i, line in enumerate(wrap(
            d, "Berikutnya: Puasa Senin, Senin, 28 Des 2026 "
               "(19 Rajab 1448 H).", 13, W - 2 * PAD - 32)):
        txt(d, PAD + 16, y + 44 + i * 17, line, 13, INK)
    for i, line in enumerate(wrap(
            d, "Senin, Kamis, dan Ayyamul Bidh (13-15 Hijriah). "
               "Pengingat berbunyi pukul 19.30 malam sebelumnya.",
            12, W - 2 * PAD - 32)):
        txt(d, PAD + 16, y + 80 + i * 15, line, 12, MUTED)
    txt(d, PAD + 16, y + 122, "Ingatkan puasa sunnah", 15, INK)
    # Saklar (posisi menyala)
    rr(d, W - PAD - 16 - 52, y + 112, 52, 32, 16, TEAL)
    d.ellipse((dp(W - PAD - 16 - 28), dp(y + 116),
               dp(W - PAD - 16 - 4), dp(y + 140)), fill=WHITE)
    out = os.path.join(ROOT, "assets/branding/qiblatku-preview-belajar-320dp.png")
    img.save(out)
    print(out, img.size)


def render_quran_list():
    img = Image.new("RGB", (dp(W), dp(920)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = header(d, "Al-Qur'an",
               "114 surah, teks Arab Utsmani dan terjemahan Bahasa "
               "Indonesia, terbaca offline.")
    y = menu_row(d, y, "history", "Lanjutkan membaca",
                 "Al-Kahf ayat 10 dari 110 ayat", GREEN_BG, DARK_GREEN)
    y += 10
    draw_icon(d, "pin", dp(PAD + 10), dp(y + 10), 20, TEAL)
    txt(d, PAD + 28, y, "Penanda ayat", 16, INK, True)
    y += 34
    y = menu_row(d, y, "pin", "Al-Kahf ayat 10",
                 "Surah ke-18 • Gua", AMBER_BG, AMBER)
    y += 14
    y = search_box(d, y, "Cari surah, arti, atau nomor...")
    y += 12
    surahs = [
        (1, "Al-Fatihah", "Pembuka • 7 ayat • Makkiyah", "الفاتحة"),
        (2, "Al-Baqarah", "Sapi Betina • 286 ayat • Madaniyah", "البقرة"),
        (3, "Ali 'Imran", "Keluarga Imran • 200 ayat • Madaniyah",
         "آل عمران"),
        (4, "An-Nisa'", "Wanita • 176 ayat • Madaniyah", "النساء"),
        (5, "Al-Ma'idah", "Hidangan • 120 ayat • Madaniyah", "المائدة"),
        (6, "Al-An'am", "Binatang Ternak • 165 ayat • Makkiyah",
         "الأنعام"),
    ]
    for num, name, sub, arabic in surahs:
        card(d, y, 60)
        rr(d, PAD + 14, y + 8, 44, 44, 22, LIGHT_TEAL_BG)
        txt_c(d, PAD + 36, y + 21, str(num), 14, TEAL, True)
        txt(d, PAD + 70, y + 11, name, 15.5, INK, True)
        txt(d, PAD + 70, y + 34, sub, 11.5, MUTED)
        arabic_r(d, W - PAD - 14, y + 13, arabic, 19, DARK_GREEN)
        y += 60 + 8
    out = os.path.join(
        ROOT, "assets/branding/qiblatku-preview-quran-daftar-320dp.png")
    img.save(out)
    print(out, img.size)


def render_quran_read():
    img = Image.new("RGB", (dp(W), dp(1080)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = header(d, "Al-Fatihah",
               "Surah ke-1 • Pembuka • 7 ayat • Makkiyah")
    rr(d, PAD, y, W - 2 * PAD, 96, 22, DARK_GREEN)
    arabic_c(d, W / 2, y + 14, "الفاتحة", 30, WHITE)
    txt_c(d, W / 2, y + 66, "Ayat 1-7 dari 7", 12, (207, 232, 216), True)
    y += 96 + 12
    # Dua tombol pengaturan sama lebar
    col_w = (W - 2 * PAD - 8) / 2
    for i, (icon_name, label) in enumerate(
            [("plus", "Huruf Arab"), ("book-open", "Arti: tampil")]):
        x = PAD + i * (col_w + 8)
        rr(d, x, y, col_w, 48, 16, TEAL)
        draw_icon(d, icon_name, dp(x + 24), dp(y + 24), 18, WHITE)
        txt(d, x + 38, y + 15, label, 13, WHITE, True)
    y += 48 + 12
    ayahs = [
        (1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
         "Dengan menyebut nama Allah Yang Maha Pemurah lagi "
         "Maha Penyayang.", True),
        (2, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
         "Segala puji bagi Allah, Tuhan semesta alam.", False),
        (3, "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
         "Maha Pemurah lagi Maha Penyayang.", False),
    ]
    for num, arabic, translation, highlighted in ayahs:
        lines = wrap(d, translation, 13.5, W - 2 * PAD - 32)
        h = 44 + 52 + 10 + len(lines) * 19 + 14
        rr(d, PAD, y, W - 2 * PAD, h, 20,
           (255, 248, 230) if highlighted else WHITE)
        txt(d, PAD + 16, y + 14, f"1:{num}", 12.5, TEAL, True)
        rr(d, W - PAD - 16 - 44, y + 6, 44, 44, 14,
           AMBER_BG if highlighted else (241, 228, 200))
        draw_icon(d, "pin", dp(W - PAD - 38), dp(y + 28), 20,
                  AMBER if highlighted else MUTED)
        arabic_r(d, W - PAD - 16, y + 48, arabic, 26, INK)
        ty = y + 104
        for line in lines:
            txt(d, PAD + 16, ty, line, 13.5, (74, 68, 54))
            ty += 19
        y += h + 10
    # Navigasi halaman
    col_w = (W - 2 * PAD - 8) / 2
    for i, (icon_name, label) in enumerate(
            [("chevron-left", "Sebelumnya"), ("chevron-right", "Berikutnya")]):
        x = PAD + i * (col_w + 8)
        rr(d, x, y, col_w, 48, 16, TEAL)
        draw_icon(d, icon_name, dp(x + 26), dp(y + 24), 18, WHITE)
        txt(d, x + 42, y + 15, label, 13.5, WHITE, True)
    out = os.path.join(
        ROOT, "assets/branding/qiblatku-preview-quran-baca-320dp.png")
    img.save(out)
    print(out, img.size)


def render_asmaul():
    img = Image.new("RGB", (dp(W), dp(900)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = header(d, "Asmaul Husna", "99 nama Allah yang indah beserta artinya.")
    y = search_box(d, y + 2, "Cari nama atau arti...")
    y += 12
    items = [
        (1, "ٱلرَّحْمَٰنُ", "Ar-Rahman", "Maha Pengasih"),
        (2, "ٱلرَّحِيمُ", "Ar-Rahim", "Maha Penyayang"),
        (3, "ٱلْمَلِكُ", "Al-Malik", "Maha Merajai"),
        (4, "ٱلْقُدُّوسُ", "Al-Quddus", "Maha Suci"),
        (5, "ٱلسَّلَامُ", "As-Salam", "Maha Sejahtera"),
        (6, "ٱلْمُؤْمِنُ", "Al-Mu'min", "Maha Pemberi Keamanan"),
        (7, "ٱلْمُهَيْمِنُ", "Al-Muhaimin", "Maha Pemelihara"),
        (8, "ٱلْعَزِيزُ", "Al-'Aziz", "Maha Perkasa"),
        (9, "ٱلْجَبَّارُ", "Al-Jabbar", "Maha Kuasa"),
        (10, "ٱلْمُتَكَبِّرُ", "Al-Mutakabbir", "Maha Megah"),
        (11, "ٱلْخَالِقُ", "Al-Khaliq", "Maha Pencipta"),
        (12, "ٱلْبَارِئُ", "Al-Bari'", "Maha Mengadakan"),
    ]
    col_w = (W - 2 * PAD - 12) / 3
    for r in range(0, len(items), 3):
        for c, (num, arabic, latin, meaning) in enumerate(items[r:r + 3]):
            x = PAD + 3 + c * (col_w + 6)
            rr(d, x, y, col_w, 132, 18, WHITE)
            txt_c(d, x + col_w / 2, y + 10, str(num), 11, MUTED, True)
            arabic_c(d, x + col_w / 2, y + 26, arabic, 20, DARK_GREEN)
            for i, line in enumerate(wrap(d, latin, 12.5, col_w - 12, True)[:2]):
                txt_c(d, x + col_w / 2, y + 66 + i * 15, line, 12.5, INK, True)
            for i, line in enumerate(wrap(d, meaning, 11, col_w - 12)[:2]):
                txt_c(d, x + col_w / 2, y + 92 + i * 14, line, 11, MUTED)
        y += 132 + 8
    out = os.path.join(ROOT, "assets/branding/qiblatku-preview-asmaul-320dp.png")
    img.save(out)
    print(out, img.size)


def render_hijri():
    # Rajab 1448: 1 Rajab = 10 Des 2026 (Kamis), 30 hari,
    # hari ini 18 Rajab = 27 Des 2026, Isra Mikraj 27 Rajab.
    img = Image.new("RGB", (dp(W), dp(900)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = header(d, "Kalender Hijriah",
               "Hari ini Minggu, 27 Des 2026 • 18 Rajab 1448 H. "
               "Hasil perhitungan dapat berbeda 1 hari dari "
               "penetapan resmi.")
    card_h = 478
    card(d, y, card_h)
    rr(d, PAD + 14, y + 14, 44, 44, 14, LIGHT_TEAL_BG)
    draw_icon(d, "chevron-left", dp(PAD + 36), dp(y + 36), 22, TEAL)
    txt_c(d, W / 2, y + 24, "Rajab 1448 H", 17, INK, True)
    rr(d, W - PAD - 14 - 44, y + 14, 44, 44, 14, LIGHT_TEAL_BG)
    draw_icon(d, "chevron-right", dp(W - PAD - 36), dp(y + 36), 22, TEAL)
    gy = y + 72
    col_w = (W - 2 * PAD - 28) / 7
    for i, name in enumerate(["Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"]):
        txt_c(d, PAD + 14 + col_w * i + col_w / 2, gy, name, 11.5, MUTED, True)
    gy += 24
    # 1 Rajab 1448 = Kamis 10 Des 2026 -> 3 sel kosong (Sen, Sel, Rab)
    cells = [None, None, None] + list(range(1, 31))
    while len(cells) % 7:
        cells.append(None)
    for r in range(0, len(cells), 7):
        for c, day in enumerate(cells[r:r + 7]):
            if day is None:
                continue
            x = PAD + 14 + c * col_w
            is_today = day == 18
            is_important = day == 27
            is_bidh = day in (13, 14, 15)
            bg = TEAL if is_today else (GREEN_BG if is_bidh else CREAM)
            rr(d, x + 2, gy + 2, col_w - 4, 52, 14, bg)
            txt_c(d, x + col_w / 2, gy + 8, str(day), 15,
                  WHITE if is_today else INK, is_today or is_important)
            txt_c(d, x + col_w / 2, gy + 30, str(9 + day if day <= 22
                  else day - 22), 10,
                  (207, 232, 216) if is_today else MUTED)
            if is_important:
                d.ellipse((dp(x + col_w / 2 - 3), dp(gy + 44),
                           dp(x + col_w / 2 + 3), dp(gy + 50)), fill=GOLD)
        gy += 56
    for i, line in enumerate(wrap(
            d, "Angka besar tanggal Hijriah, angka kecil tanggal "
               "Masehi. Titik emas: hari penting. Sel hijau "
               "muda: Ayyamul Bidh (puasa sunnah 13-15).",
            11.5, W - 2 * PAD - 28)):
        txt(d, PAD + 14, gy + 8 + i * 15, line, 11.5, MUTED)
    y += card_h + 14
    draw_icon(d, "star", dp(PAD + 10), dp(y + 10), 20, TEAL)
    txt(d, PAD + 28, y, "Hari penting bulan ini", 16, INK, True)
    y += 34
    y = menu_row(d, y, "star", "Isra Mikraj",
                 "27 Rajab 1448 H • 5 Jan 2027", AMBER_BG, AMBER)
    out = os.path.join(
        ROOT, "assets/branding/qiblatku-preview-kalender-hijriah-320dp.png")
    img.save(out)
    print(out, img.size)


def render_widget_kecil_min(img, x, y, period, next_name, countdown):
    """Widget kecil pada ukuran minimum baru 110x110dp."""
    d = widget_art(img, x, y, 110, 110, period)
    txt(d, x + 10, y + 9, "Ciledug, Ko...", 10, LIGHT_BLUE)
    rr(d, x + 110 - 10 - 48, y + 8, 48, 44, 12, DARK_GREEN)
    txt_c(d, x + 110 - 10 - 24, y + 22, "Kiblat", 11.5, WHITE, True)
    txt(d, x + 10, y + 56, next_name, 19, WHITE, True)
    txt(d, x + 10, y + 82, countdown, 11.5, LIGHT_BLUE)


def render_widget_sedang_min(img, x, y, period, next_label, next_idx):
    """Widget sedang pada ukuran minimum baru 250x110dp."""
    w_dp = 250
    d = widget_art(img, x, y, w_dp, 110, period)
    txt(d, x + 12, y + 9, "Ciledug, Kota Tangerang", 10.5, LIGHT_BLUE)
    txt(d, x + 12, y + 25, next_label, 14, WHITE, True)
    rr(d, x + w_dp - 12 - 64, y + 8, 64, 44, 12, DARK_GREEN)
    txt_c(d, x + w_dp - 12 - 32, y + 22, "Kiblat", 12.5, WHITE, True)
    strip_y = y + 56
    rr(d, x + 12, strip_y, w_dp - 24, 44, 14, (23, 73, 127, 217))
    names = ["Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya"]
    times = ["04:16", "11:57", "15:23", "18:12", "19:27"]
    cell_w = (w_dp - 24 - 8) / 5
    for i in range(5):
        cx0 = x + 16 + i * cell_w
        if i == next_idx:
            rr(d, cx0 + 1, strip_y + 4, cell_w - 2, 36, 10,
               (46, 134, 201), outline=WHITE, width=dp(2))
        txt_c(d, cx0 + cell_w / 2, strip_y + 7, times[i], 12.5, WHITE, True)
        txt_c(d, cx0 + cell_w / 2, strip_y + 24, names[i], 10, LIGHT_BLUE)


def render_widgets_min():
    periods = [
        ("pagi", "Dzuhur", "11:57 • 5j 01m", "Dzuhur 5 j 01 mnt lagi", 1),
        ("malam", "Subuh", "04:16 • 8j 20m", "Subuh 8 j 20 mnt lagi", 0),
    ]
    img = Image.new("RGB", (dp(W), dp(640)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    txt(d, PAD, 14, "Widget ukuran minimum", 20, INK, True)
    txt(d, PAD, 42, "Kecil 110x110dp, sedang 250x110dp, "
        "berilustrasi", 12, MUTED)
    y = 70
    for period, name, countdown, label, idx in periods:
        txt(d, PAD, y, period.capitalize(), 14, DARK_GREEN, True)
        y += 22
        render_widget_kecil_min(img, PAD, y, period, name, countdown)
        d = ImageDraw.Draw(img, "RGBA")
        txt(d, PAD + 124, y + 16, "Kecil 110x110dp", 12, MUTED)
        txt(d, PAD + 124, y + 34, "ilustrasi penuh,", 12, MUTED)
        txt(d, PAD + 124, y + 52, "scrim kiri", 12, MUTED)
        y += 110 + 12
        render_widget_sedang_min(img, PAD, y, period, label, idx)
        y += 110 + 22
    out = os.path.join(
        ROOT, "assets/branding/qiblatku-preview-widget-minimum.png")
    img.save(out)
    print(out, img.size)


if __name__ == "__main__":
    render_belajar()
    render_quran_list()
    render_quran_read()
    render_asmaul()
    render_hijri()
    render_widgets_min()
