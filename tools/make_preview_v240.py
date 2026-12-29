#!/usr/bin/env python3
"""Pratinjau v2.4.0 pada 320dp terang/gelap: Kalender penetapan
Indonesia (acuan Pemerintah, label Perkiraan) dan Imsakiyah
Ramadhan 1448 H. Mockup setia-metrik, bukan tangkapan layar."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c, txt_r  # noqa: E402
from make_preview_v101 import DARK, LIGHT, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD, WHITE = 320, 16, (255, 255, 255)
GOLD = (242, 179, 61)
ONGOLD = (46, 42, 35)


def chip(d, x_right, y, label, resmi, p):
    w = 58 if resmi else 74
    rr(d, x_right - w, y, w, 24, 12,
       p["dark_green"] if resmi else GOLD)
    txt_c(d, x_right - w / 2, y + 5, label, 11.5,
          WHITE if resmi else ONGOLD, True)


def penetapan_card(d, p, y, icon, judul, tanggal, sumber_lines):
    rr(d, PAD, y, W - 2 * PAD, 96, 20, p["card"])
    rr(d, PAD + 14, y + 12, 40, 40, 20, p["bidh"])
    draw_icon(d, icon, dp(PAD + 34), dp(y + 32), 20, p["green"])
    if len(judul) > 16:
        txt(d, PAD + 64, y + 8, judul.rsplit(" ", 2)[0], 14.5,
            p["ink"], True)
        txt(d, PAD + 64, y + 27, " ".join(judul.rsplit(" ", 2)[1:]),
            14.5, p["ink"], True)
        txt(d, PAD + 64, y + 46, tanggal, 12, p["muted"])
    else:
        txt(d, PAD + 64, y + 13, judul, 14.5, p["ink"], True)
        txt(d, PAD + 64, y + 34, tanggal, 12.5, p["muted"])
    chip(d, W - PAD - 14, y + 14, "Perkiraan", False, p)
    for i, line in enumerate(sumber_lines):
        txt(d, PAD + 14, y + 62 + i * 16, line, 11, p["muted"])
    return y + 96


def kalender(p):
    img = Image.new("RGB", (dp(W), dp(900)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Kalender")
    txt(d, PAD + 54, 66, "Hari ini Selasa, 29 Desember 2026.",
        12.5, p["muted"])
    y = 104
    draw_icon(d, "moon-star", dp(PAD + 10), dp(y + 10), 20, p["teal"])
    txt(d, PAD + 28, y, "Penetapan awal bulan", 16, p["ink"], True)
    txt(d, PAD, y + 30, "Pilih acuan tanggal Ramadhan, Idulfitri,",
        12.5, p["muted"])
    txt(d, PAD, y + 48, "dan Dzulhijjah. Pilihan ini juga dipakai",
        12.5, p["muted"])
    txt(d, PAD, y + 66, "mode Ramadhan dan imsakiyah.",
        12.5, p["muted"])
    # Pilihan acuan tiga sama lebar
    y += 96
    rr(d, PAD, y, W - 2 * PAD, 48, 22, p["seg"])
    cw = (W - 2 * PAD - 8) / 3
    rr(d, PAD + 4, y + 4, cw, 40, 18, p["card"])
    for i, label in enumerate(
            ["Pemerintah", "Muhammadiyah", "Perkiraan"]):
        txt_c(d, PAD + 4 + cw * (i + 0.5), y + 15, label, 12,
              p["ink"] if i == 0 else p["muted"], i == 0)
    y += 58
    txt(d, PAD, y, "Mengikuti hasil sidang isbat Kementerian",
        12, p["muted"])
    txt(d, PAD, y + 17, "Agama. Tanggal yang belum ditetapkan",
        12, p["muted"])
    txt(d, PAD, y + 34, "berlabel Perkiraan sampai hasil sidang",
        12, p["muted"])
    txt(d, PAD, y + 51, "diumumkan.", 12, p["muted"])
    y += 80
    sumber = ["Sumber: Perkiraan menunggu sidang isbat",
              "Kementerian Agama (SKB/prediksi BRIN)."]
    y = penetapan_card(d, p, y, "moon-star", "Awal Ramadhan 1448 H",
                       "Senin, 8 Februari 2027", sumber) + 8
    y = penetapan_card(d, p, y, "star", "1 Syawal 1448 H",
                       "Rabu, 10 Maret 2027", sumber) + 8
    y = penetapan_card(d, p, y, "mosque", "1 Dzulhijjah 1448 H",
                       "Sabtu, 8 Mei 2027", sumber) + 12
    rr(d, PAD, y, W - 2 * PAD, 52, 16, p["teal_bg"])
    draw_icon(d, "calendar-days", dp(W // 2 - 122), dp(y + 26), 20,
              WHITE)
    txt_c(d, W // 2 + 14, y + 16, "Imsakiyah Ramadhan 1448 H",
          14.5, WHITE, True)
    y += 64
    # Pengingat sidang isbat
    rr(d, PAD, y, W - 2 * PAD, 104, 20, p["card"])
    txt(d, PAD + 14, y + 14, "Pengingat sidang isbat", 15, p["ink"])
    # saklar mati
    rr(d, W - PAD - 66, y + 10, 52, 30, 15, p["seg"])
    d.ellipse((dp(W - PAD - 62), dp(y + 14), dp(W - PAD - 38),
               dp(y + 36)), fill=p["card"])
    txt(d, PAD + 14, y + 52, "Kami ingatkan pukul 19.30, sehari",
        12, p["muted"])
    txt(d, PAD + 14, y + 69, "sebelum perkiraan sidang isbat",
        12, p["muted"])
    txt(d, PAD + 14, y + 86, "pemerintah. Berikutnya 6 Februari 2027.",
        12, p["muted"])
    y += 116
    txt(d, PAD, y, "Paket data penetapan versi 1, 29 Desember",
        11.5, p["muted"])
    txt(d, PAD, y + 17, "2026. Label Resmi hanya dipakai setelah",
        11.5, p["muted"])
    txt(d, PAD, y + 34, "penetapan terbit.", 11.5, p["muted"])
    return img


ROWS = [
    (1, "Sen, 8 Feb", "04:25", "04:35", "18:19"),
    (2, "Sel, 9 Feb", "04:25", "04:35", "18:19"),
    (3, "Rab, 10 Feb", "04:25", "04:35", "18:19"),
    (4, "Kam, 11 Feb", "04:25", "04:35", "18:19"),
    (5, "Jum, 12 Feb", "04:25", "04:35", "18:18"),
    (6, "Sab, 13 Feb", "04:25", "04:35", "18:18"),
    (7, "Min, 14 Feb", "04:25", "04:35", "18:18"),
    (8, "Sen, 15 Feb", "04:24", "04:34", "18:18"),
    (9, "Sel, 16 Feb", "04:24", "04:34", "18:17"),
    (10, "Rab, 17 Feb", "04:24", "04:34", "18:17"),
]


def imsakiyah(p):
    img = Image.new("RGB", (dp(W), dp(860)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Imsakiyah")
    y = 84
    rr(d, PAD, y, W - 2 * PAD, 168, 22, p["bidh"])
    txt(d, PAD + 16, y + 14, "Ramadhan 1448 H", 18, p["ink"], True)
    chip(d, W - PAD - 16, y + 14, "Perkiraan", False, p)
    txt(d, PAD + 16, y + 44, "Ciledug, Kota Tangerang (contoh)",
        13, p["green"], True)
    txt(d, PAD + 16, y + 68, "Awal Ramadhan Senin, 8 Februari",
        13, p["ink"])
    txt(d, PAD + 16, y + 86, "2027 menurut acuan Pemerintah.",
        13, p["ink"])
    txt(d, PAD + 16, y + 110, "Sumber: Perkiraan menunggu sidang",
        11.5, p["muted"])
    txt(d, PAD + 16, y + 127, "isbat Kementerian Agama. Paket data",
        11.5, p["muted"])
    txt(d, PAD + 16, y + 144, "versi 1, 29 Desember 2026.",
        11.5, p["muted"])
    y += 182
    # Tabel sebulan (awal bulan pada pratinjau)
    rr(d, PAD, y, W - 2 * PAD, 44 + len(ROWS) * 36 + 14, 22, p["card"])
    cols = [PAD + 28, PAD + 92, PAD + 158, PAD + 206, PAD + 256]
    for cx, label in zip(cols,
                         ["Hari", "Tanggal", "Imsak", "Subuh",
                          "Berbuka"]):
        txt_c(d, cx, y + 13, label, 11.5, p["teal"], True)
    for i, row in enumerate(ROWS):
        ry = y + 44 + i * 36
        if i == 0:
            rr(d, PAD + 8, ry, W - 2 * PAD - 16, 32, 12, p["bidh"])
        vals = [str(row[0]), row[1], row[2], row[3], row[4]]
        for cx, val in zip(cols, vals):
            txt_c(d, cx, ry + 8, val, 11.5,
                  p["green"] if i == 0 else p["ink"], i == 0)
    y += 44 + len(ROWS) * 36 + 28
    rr(d, PAD, y, W - 2 * PAD, 52, 16, p["teal_bg"])
    draw_icon(d, "share-2", dp(W // 2 - 76), dp(y + 26), 20, WHITE)
    txt_c(d, W // 2 + 10, y + 16, "Bagikan Gambar", 14.5, WHITE, True)
    y += 62
    rr(d, PAD, y, W - 2 * PAD, 52, 16, p["soft"])
    draw_icon(d, "notebook-pen", dp(W // 2 - 66), dp(y + 26), 20,
              p["teal"])
    txt_c(d, W // 2 + 10, y + 16, "Bagikan Teks", 14.5, p["teal"],
          True)
    y += 64
    txt(d, PAD, y, "Imsak adalah Subuh dikurangi 10 menit.",
        12, p["muted"])
    txt(d, PAD, y + 17, "Gambar hitam-putih agar terbaca dicetak.",
        12, p["muted"])
    return img


if __name__ == "__main__":
    save(kalender(LIGHT),
         "qiblatku-preview-kalender-penetapan-v240-320dp.png")
    save(kalender(DARK),
         "qiblatku-preview-kalender-penetapan-v240-320dp-gelap.png")
    save(imsakiyah(LIGHT),
         "qiblatku-preview-imsakiyah-v240-320dp.png")
    save(imsakiyah(DARK),
         "qiblatku-preview-imsakiyah-v240-320dp-gelap.png")
    print("ok")
