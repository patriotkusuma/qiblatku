#!/usr/bin/env python3
"""Pratinjau layar v0.3 Qiblatku pada lebar 320dp (skala 2x).

Mockup setia-metrik dari layout aplikasi (bukan tangkapan layar
perangkat): margin 16dp, kartu putih membulat, ikon Lucide dari SVG
sumber, ilustrasi widget dari assets/time-of-day/.
Menghasilkan di assets/branding/:
  qiblatku-preview-doa-320dp.png
  qiblatku-preview-dzikir-320dp.png
  qiblatku-preview-catatan-320dp.png
  qiblatku-preview-jadwal-bulanan-320dp.png
  qiblatku-preview-widget-ilustrasi.png (kecil+sedang, 4 waktu)
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import (  # noqa: E402
    BOLD, CREAM, DARK_GREEN, GOLD, INK, LIGHT_BLUE, MUTED, REG, ROOT, S,
    TEAL, WHITE, dp, draw_icon, font,
)
from make_preview_v02 import card, rr, txt, txt_c, txt_r  # noqa: E402
from PIL import Image, ImageDraw, ImageFont  # noqa: E402

W = 320
PAD = 16
ARABIC = "/usr/share/fonts/truetype/noto/NotoNaskhArabic-Regular.ttf"
LIGHT_TEAL_BG = (234, 244, 242)
GREEN = (46, 158, 91)
AMBER = (201, 138, 27)


def arabic_font(size):
    return ImageFont.truetype(ARABIC, int(size * S))


def wrap_text(d, s, fnt, max_w_dp):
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


def header(d, title, subtitle=None):
    y = 14
    rr(d, PAD, y, 44, 44, 14, LIGHT_TEAL_BG)
    draw_icon(d, "chevron-left", dp(PAD + 22), dp(y + 22), 22, TEAL)
    txt(d, PAD + 54, y + 8, title, 22, INK, True)
    y += 52
    if subtitle:
        for line in wrap_text(d, subtitle, font(REG, 12.5), W - 2 * PAD):
            txt(d, PAD, y, line, 12.5, MUTED)
            y += 17
        y += 4
    return y


def search_box(d, y, hint):
    rr(d, PAD, y, W - 2 * PAD, 48, 16, WHITE)
    draw_icon(d, "search", dp(PAD + 24), dp(y + 24), 20, MUTED)
    txt(d, PAD + 44, y + 15, hint, 15, MUTED)
    return y + 48


def chip_row(d, y, labels, selected, cols, height=48, size=11.5):
    col_w = (W - 2 * PAD) / cols
    for i, label in enumerate(labels):
        x = PAD + col_w * i
        sel = label == selected
        rr(d, x + 3, y + 3, col_w - 6, height - 6, 14,
           TEAL if sel else LIGHT_TEAL_BG)
        fnt = font(BOLD if sel else REG, size)
        lines = wrap_text(d, label, fnt, col_w - 14)
        ly = y + height / 2 - len(lines) * 8
        for line in lines:
            txt_c(d, x + col_w / 2, ly, line, size,
                  WHITE if sel else TEAL, sel)
            ly += 15
    return y + height


def render_doa():
    img = Image.new("RGB", (dp(W), dp(860)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = header(d, "Do'a Harian",
               "35 do'a pilihan, terbaca offline dengan teks Arab, "
               "transliterasi, terjemahan, dan rujukan.")
    y = search_box(d, y + 6, "Cari do'a...")
    y += 12
    cats = ["Semua", "Favorit", "Pagi & Petang", "Setelah Sholat",
            "Makan & Minum", "Tidur & Bangun", "Masjid & Safar",
            "Kebaikan"]
    y = chip_row(d, y, cats[:4], "Semua", 4)
    y = chip_row(d, y, cats[4:], "Semua", 4)
    y += 16
    draw_icon(d, "history", dp(PAD + 10), dp(y + 10), 20, TEAL)
    txt(d, PAD + 28, y, "Terakhir dibaca", 16, INK, True)
    y += 34
    rows = [
        ("Ayat Kursi", "Pagi & Petang • QS. Al-Baqarah: 2...", True),
        ("Sayyidul Istighfar", "Pagi & Petang • HR. Bukhari no. 6...", False),
        ("Setelah Salam", "Setelah Sholat • HR. Muslim no. 591", False),
        ("Sebelum Makan", "Makan & Minum • HR. Bukhari no. 5...", False),
        ("Masuk Masjid", "Masjid & Safar • HR. Muslim no. 713", True),
        ("Kebaikan Dunia dan Akhirat",
         "Kebaikan • QS. Al-Baqarah: 201", False),
    ]
    for title, sub, fav in rows:
        card(d, y, 64)
        rr(d, PAD + 14, y + 12, 40, 40, 20, (227, 242, 230))
        draw_icon(d, "hand-heart", dp(PAD + 34), dp(y + 32), 20, DARK_GREEN)
        txt(d, PAD + 66, y + 13, title, 15, INK, True)
        txt(d, PAD + 66, y + 36, sub, 11.5, MUTED)
        draw_icon(d, "star", dp(W - PAD - 26), dp(y + 32), 22,
                  AMBER if fav else MUTED)
        y += 72
    out = os.path.join(ROOT, "assets/branding/qiblatku-preview-doa-320dp.png")
    img.save(out)
    print(out, img.size)


def render_dzikir():
    img = Image.new("RGB", (dp(W), dp(980)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = header(d, "Dzikir",
               "Total dzikir hari ini: 132. Ketuk lingkaran besar "
               "untuk menghitung.")
    y += 6
    rr(d, PAD, y, W - 2 * PAD, 54, 26, (241, 228, 200))
    seg_w = (W - 2 * PAD - 16) / 2
    rr(d, PAD + 5, y + 5, seg_w, 44, 21, WHITE)
    txt_c(d, PAD + 5 + seg_w / 2, y + 18, "Tasbih", 14, INK, True)
    txt_c(d, PAD + 11 + seg_w * 1.5, y + 18, "Setelah Sholat", 14, MUTED)
    y += 68
    presets = ["Subhanallah", "Alhamdulillah", "Allahu Akbar", "Istighfar",
               "Shalawat", "Tahlil", "Subhanallahi wa Bihamdih", "Hauqalah"]
    for i in range(0, 8, 2):
        y = chip_row(d, y, presets[i:i + 2], "Subhanallah", 2,
                     height=52, size=13)
    y += 12
    card(d, y, 118)
    arabic = "سُبْحَانَ اللَّهِ"
    fnt = arabic_font(28)
    tw = d.textlength(arabic, font=fnt)
    d.text(((dp(W) - tw) / 2, dp(y + 14)), arabic, font=fnt, fill=INK,
           direction="rtl", language="ar")
    txt_c(d, W / 2, y + 66, "Mahasuci Allah.", 13.5, MUTED)
    txt_c(d, W / 2, y + 88, "HR. Muslim no. 595", 11.5, MUTED, True)
    y += 132
    y = chip_row(d, y, ["33", "100", "Kustom"], "33", 3, height=52, size=13.5)
    y += 16
    size = 250
    cx, cy = W / 2, y + size / 2
    d.ellipse((dp(cx - size / 2), dp(y), dp(cx + size / 2), dp(y + size)),
              fill=TEAL, outline=GOLD, width=dp(6))
    txt_c(d, cx, cy - 42, "17", 56, WHITE, True)
    txt_c(d, cx, cy + 28, "dari 33", 14, LIGHT_BLUE)
    y += size + 14
    btn_w = (W - 2 * PAD - 10) / 2
    for i, (icon_name, label) in enumerate(
            [("minus", "Kurang satu"), ("rotate-ccw", "Ulang")]):
        x = PAD + i * (btn_w + 10)
        rr(d, x, y, btn_w, 48, 16, TEAL)
        draw_icon(d, icon_name, dp(x + 30), dp(y + 24), 18, WHITE)
        txt(d, x + 44, y + 16, label, 13.5, WHITE, True)
    out = os.path.join(ROOT, "assets/branding/qiblatku-preview-dzikir-320dp.png")
    img.save(out)
    print(out, img.size)


def render_catatan():
    img = Image.new("RGB", (dp(W), dp(760)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = header(d, "Catatan",
               "Catatan target, kajian, dan pengingat ibadah. "
               "Tersimpan lokal di HP, tanpa akun.")
    y = search_box(d, y + 6, "Cari catatan...")
    y += 12
    rr(d, PAD, y, W - 2 * PAD, 52, 16, TEAL)
    draw_icon(d, "plus", dp(W / 2 - 62), dp(y + 26), 20, WHITE)
    txt(d, W / 2 - 44, y + 17, "Catatan Baru", 14.5, WHITE, True)
    y += 66
    notes = [
        ("Target hafalan Juz 30", "Satu halaman setelah Subuh, murajaah "
         "setelah Maghrib.", "Minggu, 27 Des 2026 • 8 Rajab 1448 H", True),
        ("Kajian Jumat: sabar", "Sabar ada tiga: taat, menjauhi maksiat, "
         "dan menerima takdir.", "Jumat, 25 Des 2026 • 6 Rajab 1448 H",
         False),
        ("Sedekah rutin", "Sisihkan di awal bulan untuk yatim di "
         "lingkungan rumah.", "Senin, 21 Des 2026 • 2 Rajab 1448 H", False),
    ]
    for title, body, date, pinned in notes:
        card(d, y, 96)
        txt(d, PAD + 14, y + 12, title, 15, INK, True)
        ly = y + 36
        for line in wrap_text(d, body, font(REG, 12.5), W - 2 * PAD - 120)[:2]:
            txt(d, PAD + 14, ly, line, 12.5, MUTED)
            ly += 16
        txt(d, PAD + 14, y + 74, date, 11, MUTED)
        for j, icon_name in enumerate(["pin", "share-2"]):
            draw_icon(d, icon_name, dp(W - PAD - 70 + j * 44), dp(y + 32),
                      20, AMBER if (icon_name == "pin" and pinned) else
                      (TEAL if icon_name == "share-2" else MUTED))
        y += 104
    out = os.path.join(
        ROOT, "assets/branding/qiblatku-preview-catatan-320dp.png")
    img.save(out)
    print(out, img.size)


def render_jadwal_bulanan():
    img = Image.new("RGB", (dp(W), dp(1240)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = header(d, "Jadwal Bulanan")
    draw_icon(d, "map-pin", dp(PAD + 8), dp(y + 8), 16, TEAL)
    txt(d, PAD + 24, y, "Ciledug, Kota Tangerang (demo)", 14, INK, True)
    txt(d, PAD + 24, y + 20, "-6,2300, 106,7200", 12, MUTED)
    y += 48
    card(d, y, 60)
    rr(d, PAD + 8, y + 8, 44, 44, 14, LIGHT_TEAL_BG)
    draw_icon(d, "chevron-left", dp(PAD + 30), dp(y + 30), 22, TEAL)
    txt_c(d, W / 2, y + 19, "Desember 2026", 17, INK, True)
    rr(d, W - PAD - 52, y + 8, 44, 44, 14, LIGHT_TEAL_BG)
    draw_icon(d, "chevron-right", dp(W - PAD - 30), dp(y + 30), 22, TEAL)
    y += 72
    rows_h = 31 * 27 + 40
    card(d, y, rows_h)
    headers = ["Tgl", "Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya"]
    inner_x, inner_w = PAD + 8, W - 2 * PAD - 16
    date_w = inner_w * 0.9 / 6.9
    time_w = inner_w / 6.9
    centers = [inner_x + date_w / 2] + [
        inner_x + date_w + time_w * (i + 0.5) for i in range(6)]
    ly = y + 12
    for i, h in enumerate(headers):
        txt_c(d, centers[i], ly, h, 10, TEAL, True)
    ly += 27
    days = ["Sel", "Rab", "Kam", "Jum", "Sab", "Min", "Sen"]
    for day in range(1, 32):
        is_today = day == 27
        if is_today:
            rr(d, PAD + 6, ly - 4, W - 2 * PAD - 12, 25, 12, (223, 243, 228))
        subuh = 256 + (day - 27) // 3
        vals = [f"{day} {days[(day - 1) % 7]}",
                f"{subuh // 60:02d}:{subuh % 60:02d}", "05:37", "11:56",
                "15:23", "18:10", "19:27"]
        for i, v in enumerate(vals):
            txt_c(d, centers[i], ly, v, 10.5,
                  DARK_GREEN if is_today else INK, is_today)
        ly += 27
    y += rows_h + 14
    for i, (icon_name, label) in enumerate(
            [("share-2", "Bagikan Gambar"), ("notebook-pen", "Bagikan Teks")]):
        by = y + i * 62
        rr(d, PAD, by, W - 2 * PAD, 52, 16, TEAL if i == 0 else LIGHT_TEAL_BG)
        draw_icon(d, icon_name, dp(W / 2 - 72), dp(by + 26), 20,
                  WHITE if i == 0 else TEAL)
        txt(d, W / 2 - 52, by + 17, label, 14.5,
            WHITE if i == 0 else TEAL, True)
    out = os.path.join(
        ROOT, "assets/branding/qiblatku-preview-jadwal-bulanan-320dp.png")
    img.save(out)
    print(out, img.size)


def widget_art(img, x, y, w_dp, h_dp, period):
    """Ilustrasi widget: crop kanan-bawah + scrim kiri, sudut membulat."""
    w, h = dp(w_dp), dp(h_dp)
    art = Image.open(os.path.join(
        ROOT, "assets", "time-of-day", period + ".webp")).convert("RGB")
    scale = max(w / art.width, h / art.height)
    art = art.resize((int(art.width * scale) + 1, int(art.height * scale) + 1),
                     Image.LANCZOS)
    crop = art.crop((art.width - w, art.height - h, art.width, art.height))
    mask = Image.new("L", (w, h), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, w, h), radius=dp(20), fill=255)
    img.paste(crop, (dp(x), dp(y)), mask)
    scrim = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    sd = ImageDraw.Draw(scrim)
    for i in range(w):
        t = i / w
        alpha = int(204 * max(0.0, 1 - t / 0.9)) if t < 0.9 else 0
        sd.line([(i, 0), (i, h)], fill=(11, 53, 87, alpha))
    img.paste(scrim, (dp(x), dp(y)),
              Image.composite(scrim.split()[3],
                              Image.new("L", scrim.size, 0), mask))
    return ImageDraw.Draw(img, "RGBA")


def render_widget_kecil(img, x, y, period, next_name, countdown):
    d = widget_art(img, x, y, 150, 130, period)
    txt(d, x + 14, y + 14, "Ciledug, Ko...", 11, LIGHT_BLUE)
    txt(d, x + 14, y + 30, "Berikutnya", 12, LIGHT_BLUE)
    rr(d, x + 150 - 14 - 56, y + 12, 56, 44, 12, DARK_GREEN)
    txt_c(d, x + 150 - 14 - 28, y + 27, "Kiblat", 13, WHITE, True)
    txt(d, x + 14, y + 62, next_name, 24, WHITE, True)
    txt(d, x + 14, y + 96, countdown, 14, LIGHT_BLUE)


def render_widget_sedang(img, x, y, period, next_label, next_idx):
    w_dp = 288
    d = widget_art(img, x, y, w_dp, 130, period)
    txt(d, x + 14, y + 14, "Ciledug, Kota Tangerang", 11, LIGHT_BLUE)
    txt(d, x + 14, y + 31, next_label, 15, WHITE, True)
    rr(d, x + w_dp - 14 - 72, y + 12, 72, 44, 12, DARK_GREEN)
    txt_c(d, x + w_dp - 14 - 36, y + 27, "Kiblat", 13, WHITE, True)
    strip_y = y + 66
    rr(d, x + 14, strip_y, w_dp - 28, 52, 16, (23, 73, 127, 217))
    names = ["Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya"]
    times = ["04:16", "11:57", "15:23", "18:12", "19:27"]
    cell_w = (w_dp - 28 - 10) / 5
    for i in range(5):
        cx0 = x + 19 + i * cell_w
        if i == next_idx:
            rr(d, cx0 + 2, strip_y + 5, cell_w - 4, 40, 12,
               (46, 134, 201), outline=WHITE, width=dp(2))
        txt_c(d, cx0 + cell_w / 2, strip_y + 11, times[i], 14, WHITE, True)
        txt_c(d, cx0 + cell_w / 2, strip_y + 29, names[i], 11, LIGHT_BLUE)


def render_widgets():
    periods = [
        ("pagi", "Dzuhur", "11:57 • 5 j 01 mnt", "Dzuhur 5 j 01 mnt lagi", 1),
        ("siang", "Ashar", "15:23 • 2 j 10 mnt", "Ashar 2 j 10 mnt lagi", 2),
        ("sore", "Maghrib", "18:12 • 1 j 05 mnt", "Maghrib 1 j 05 mnt lagi", 3),
        ("malam", "Subuh", "04:16 • 8 j 20 mnt", "Subuh 8 j 20 mnt lagi", 0),
    ]
    block_h = 22 + 142 + 130 + 26
    img = Image.new("RGB", (dp(W), dp(48 + block_h * 4)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    txt(d, PAD, 14, "Widget berilustrasi", 20, INK, True)
    y = 48
    for period, name, countdown, label, idx in periods:
        txt(d, PAD, y, period.capitalize(), 14, DARK_GREEN, True)
        y += 22
        render_widget_kecil(img, PAD, y, period, name, countdown)
        # ruang kosong di kanan widget kecil diisi keterangan ukuran
        d = ImageDraw.Draw(img, "RGBA")
        txt(d, PAD + 162, y + 20, "Kecil 150x130dp", 12, MUTED)
        txt(d, PAD + 162, y + 40, "ilustrasi penuh,", 12, MUTED)
        txt(d, PAD + 162, y + 58, "scrim kiri", 12, MUTED)
        y += 142
        render_widget_sedang(img, PAD, y, period, label, idx)
        y += 130 + 26
    out = os.path.join(
        ROOT, "assets/branding/qiblatku-preview-widget-ilustrasi.png")
    img.save(out)
    print(out, img.size)


if __name__ == "__main__":
    render_doa()
    render_dzikir()
    render_catatan()
    render_jadwal_bulanan()
    render_widgets()
