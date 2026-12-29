#!/usr/bin/env python3
"""Pratinjau v2.5.0 pada 320dp terang/gelap: layar Hafalan &
Murajaah (murajaah hari ini, target, kemajuan, pengingat) dan
sesi murajaah (mode Petunjuk kata awal, dengar ayat, penilaian
Lancar/Masih ragu/Perlu diulang). Mockup setia-metrik, bukan
tangkapan layar."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, arabic, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD, WHITE = 320, 16, (255, 255, 255)
GOLD = (242, 179, 61)
ONGOLD = (46, 42, 35)
GOLD_ON_GREEN = (255, 217, 122)
SOFT_ON_GREEN = (207, 232, 216)


def progress(d, p, x, y, w, persen):
    rr(d, x, y, w, 8, 4, p["soft"])
    if persen > 0:
        rr(d, x, y, max(8, w * persen // 100), 8, 4,
           (37, 107, 79) if p is DARK else p["dark_green"])


def hafalan(p):
    img = Image.new("RGB", (dp(W), dp(980)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Hafalan & Murajaah")
    txt(d, PAD + 54, 66, "Hafal ayat demi ayat, lalu ulangi pada",
        12.5, p["muted"])
    txt(d, PAD + 54, 83, "jadwalnya. Kamu menilai sendiri",
        12.5, p["muted"])
    txt(d, PAD + 54, 100, "kelancarannya; aplikasi ini tidak",
        12.5, p["muted"])
    txt(d, PAD + 54, 117, "mengoreksi bacaan.", 12.5, p["muted"])

    # Kartu murajaah hari ini
    y = 146
    rr(d, PAD, y, W - 2 * PAD, 150, 22, p["dark_green"])
    txt(d, PAD + 18, y + 14, "MURAJAAH HARI INI", 11.5,
        GOLD_ON_GREEN, True)
    txt(d, PAD + 18, y + 38, "4 ayat menunggu diulang", 18, WHITE, True)
    txt(d, PAD + 18, y + 66, "Sedikit saja cukup, yang penting",
        12.5, SOFT_ON_GREEN)
    txt(d, PAD + 18, y + 83, "istiqamah. Runtunan latihanmu 3 hari.",
        12.5, SOFT_ON_GREEN)
    rr(d, PAD + 18, y + 104, W - 2 * PAD - 36, 36, 16, GOLD)
    draw_icon(d, "repeat", dp(W // 2 - 62), dp(y + 122), 18, ONGOLD)
    txt_c(d, W // 2 + 10, y + 113, "Mulai murajaah", 14, ONGOLD, True)

    y += 166
    txt(d, PAD, y, "Target hafalan", 16, p["ink"], True)
    y += 30
    # Kartu target
    rr(d, PAD, y, W - 2 * PAD, 158, 22, p["card"])
    rr(d, PAD + 16, y + 14, 44, 44, 22, p["bidh"])
    draw_icon(d, "book-open", dp(PAD + 38), dp(y + 36), 22, p["green"])
    txt(d, PAD + 72, y + 18, "Al-Ikhlas", 15, p["ink"], True)
    txt(d, PAD + 72, y + 40, "Seluruh surah, 4 ayat", 12, p["muted"])
    draw_icon(d, "trash-2", dp(W - PAD - 30), dp(y + 36), 20,
              p["muted"])
    progress(d, p, PAD + 16, y + 72, W - 2 * PAD - 32, 50)
    txt(d, PAD + 16, y + 86, "2 dari 4 ayat lancar (50%)", 12,
        p["muted"])
    rr(d, PAD + 16, y + 106, W - 2 * PAD - 32, 38, 16, p["teal_bg"])
    draw_icon(d, "play", dp(W // 2 - 92), dp(y + 125), 18, WHITE)
    txt_c(d, W // 2 + 10, y + 116, "Hafalkan ayat demi ayat", 13.5,
          WHITE, True)

    y += 168
    rr(d, PAD, y, W - 2 * PAD, 46, 16, p["teal_bg"])
    draw_icon(d, "plus", dp(W // 2 - 84), dp(y + 23), 18, WHITE)
    txt_c(d, W // 2 + 10, y + 14, "Tambah target hafalan", 14,
          WHITE, True)

    y += 62
    txt(d, PAD, y, "Kemajuan per surah", 16, p["ink"], True)
    y += 30
    rr(d, PAD, y, W - 2 * PAD, 104, 22, p["card"])
    txt(d, PAD + 16, y + 14, "Al-Ikhlas", 14, p["ink"], True)
    txt(d, PAD + 150, y + 15, "2 dari 4 ayat lancar", 12, p["muted"])
    progress(d, p, PAD + 16, y + 42, W - 2 * PAD - 32, 50)
    txt(d, PAD + 16, y + 62, "Runtunan latihan: 3 hari",
        12.5, p["ink"])
    txt(d, PAD + 16, y + 79, "berturut-turut. Teruskan pelan-pelan.",
        12.5, p["ink"])

    y += 120
    rr(d, PAD, y, W - 2 * PAD, 188, 22, p["card"])
    draw_icon(d, "bell", dp(PAD + 26), dp(y + 26), 20, p["teal"])
    txt(d, PAD + 44, y + 16, "Pengingat murajaah", 15, p["ink"], True)
    txt(d, PAD + 16, y + 46, "Pengingat lembut sekali sehari pada",
        12.5, p["ink"])
    txt(d, PAD + 16, y + 63, "jam pilihanmu. Bisa dimatikan kapan saja.",
        12.5, p["ink"])
    txt(d, PAD + 16, y + 92, "Ingatkan murajaah tiap hari", 13.5,
        p["ink"])
    # Saklar menyala
    rr(d, W - PAD - 64, y + 88, 48, 28, 14, p["teal_bg"])
    d.ellipse((dp(W - PAD - 40), dp(y + 91), dp(W - PAD - 20),
               dp(y + 111)), fill=WHITE)
    # Pilihan jam tiga sama lebar
    rr(d, PAD + 16, y + 126, W - 2 * PAD - 32, 48, 18, p["card"])
    cw = (W - 2 * PAD - 32 - 12) / 3
    for i, label in enumerate(["05.00", "19.30", "20.00"]):
        x = PAD + 22 + i * cw
        if i == 1:
            rr(d, x, y + 132, cw, 36, 14, p["teal_bg"])
        txt_c(d, x + cw / 2, y + 142, label, 12.5,
              WHITE if i == 1 else p["teal"], True)
    return img


def sesi(p):
    img = Image.new("RGB", (dp(W), dp(860)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Murajaah hari ini")
    y = 78
    txt(d, PAD, y, "Ayat 1 dari 4", 12.5, p["muted"], True)
    progress(d, p, PAD, y + 22, W - 2 * PAD, 25)

    # Kartu ayat mode Petunjuk kata awal
    y += 52
    rr(d, PAD, y, W - 2 * PAD, 190, 22, p["card"])
    txt(d, PAD + 18, y + 14, "QS. Al-Ikhlas ayat 1", 12.5,
        p["teal"], True)
    arabic(d, 0, y + 44, "قُلْ …", 34, p["ink"], anchor_center=False)
    txt(d, PAD + 18, y + 118, "Itu kata awalnya. Coba lanjutkan dari",
        13, p["muted"])
    txt(d, PAD + 18, y + 137, "ingatan, lalu ketuk Tampil untuk",
        13, p["muted"])
    txt(d, PAD + 18, y + 156, "memeriksa.", 13, p["muted"])

    # Mode sembunyi tiga sama lebar, Petunjuk terpilih
    y += 204
    rr(d, PAD, y, W - 2 * PAD, 56, 18, p["card"])
    cw = (W - 2 * PAD - 12) / 3
    for i, label in enumerate(["Tampil", "Petunjuk", "Sembunyi"]):
        x = PAD + 6 + i * (cw + 0)
        if i == 1:
            rr(d, x, y + 6, cw, 44, 14, p["teal_bg"])
        txt_c(d, x + cw / 2, y + 19, label, 13,
              WHITE if i == 1 else p["teal"], True)

    # Dengar / Berhenti sama lebar
    y += 68
    bw = (W - 2 * PAD - 10) / 2
    for i, (icon, label) in enumerate(
            [("headphones", "Dengar ayat"), ("square", "Berhenti")]):
        x = PAD + i * (bw + 10)
        rr(d, x, y, bw, 50, 16, p["teal_bg"])
        draw_icon(d, icon, dp(x + 28), dp(y + 25), 18, WHITE)
        txt_c(d, x + bw / 2 + 12, y + 16, label, 13, WHITE, True)

    y += 68
    txt(d, PAD, y, "Bagaimana hafalanmu untuk", 15.5, p["ink"], True)
    txt(d, PAD, y + 22, "ayat ini?", 15.5, p["ink"], True)
    txt(d, PAD, y + 48, "Nilai dengan jujur untuk dirimu sendiri.",
        12, p["muted"])
    txt(d, PAD, y + 65, "Jadwal murajaah berikutnya mengikuti",
        12, p["muted"])
    txt(d, PAD, y + 82, "pilihanmu.", 12, p["muted"])

    # Penilaian tiga sama lebar
    y += 104
    if p is DARK:
        chips = [((30, 58, 42), (139, 216, 176), ["Lancar"]),
                 ((58, 47, 22), (232, 179, 75), ["Masih", "ragu"]),
                 ((61, 34, 34), (241, 154, 154),
                  ["Perlu", "diulang"])]
    else:
        chips = [((223, 243, 228), (31, 92, 70), ["Lancar"]),
                 ((255, 243, 214), (138, 90, 0), ["Masih", "ragu"]),
                 ((247, 227, 227), (155, 44, 44),
                  ["Perlu", "diulang"])]
    cw = (W - 2 * PAD - 16) / 3
    for i, (bg, fg, lines) in enumerate(chips):
        x = PAD + i * (cw + 8)
        rr(d, x, y, cw, 56, 16, bg)
        if len(lines) == 1:
            txt_c(d, x + cw / 2, y + 19, lines[0], 13, fg, True)
        else:
            txt_c(d, x + cw / 2, y + 10, lines[0], 13, fg, True)
            txt_c(d, x + cw / 2, y + 29, lines[1], 13, fg, True)

    # Ayat sebelumnya / Lewati sama lebar
    y += 70
    bw = (W - 2 * PAD - 10) / 2
    for i, (icon, label) in enumerate(
            [("chevron-left", "Sebelumnya"),
             ("chevron-right", "Lewati ayat")]):
        x = PAD + i * (bw + 10)
        rr(d, x, y, bw, 50, 16, p["teal_bg"])
        draw_icon(d, icon, dp(x + 24), dp(y + 25), 18, WHITE)
        txt_c(d, x + bw / 2 + 10, y + 16, label, 12.5, WHITE, True)
    return img


if __name__ == "__main__":
    save(hafalan(LIGHT),
         "qiblatku-preview-hafalan-v250-320dp.png")
    save(hafalan(DARK),
         "qiblatku-preview-hafalan-v250-320dp-gelap.png")
    save(sesi(LIGHT),
         "qiblatku-preview-murajaah-v250-320dp.png")
    save(sesi(DARK),
         "qiblatku-preview-murajaah-v250-320dp-gelap.png")
    print("ok")
