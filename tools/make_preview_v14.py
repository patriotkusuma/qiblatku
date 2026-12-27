#!/usr/bin/env python3
"""Pratinjau v1.4 320dp terang/gelap: Masjid, Kebiasaan, Bantuan."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import WHITE, dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD = 320, 16


def chip_row(d, p, y, labels, selected):
    w = (W - 2 * PAD - 6 * (len(labels) - 1)) / len(labels)
    for i, label in enumerate(labels):
        x = PAD + i * (w + 6)
        sel = label == selected
        rr(d, x, y, w, 44, 14, p["teal_bg"] if sel else p["soft"])
        txt_c(d, x + w / 2, y + 13, label, 12.5,
              WHITE if sel else p["teal"], True)
    return y + 44


def button(d, p, y, label, filled=True):
    rr(d, PAD, y, W - 2 * PAD, 52, 16,
       p["teal_bg"] if filled else p["soft"])
    txt_c(d, W / 2, y + 16, label, 14,
          WHITE if filled else p["teal"], True)
    return y + 66


def masjid(p, dark):
    img = Image.new("RGB", (dp(W), dp(1120)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Masjid Terdekat")
    txt(d, PAD, 76, "Cari masjid dan musholla di sekitar lokasimu.",
        13.5, p["muted"])
    y = 112
    rr(d, PAD, y, W - 2 * PAD, 118, 20, p["card"])
    txt(d, PAD + 16, y + 14, "Mencari dari", 12.5, p["muted"], True)
    txt(d, PAD + 16, y + 36, "Ciledug, Kota Tangerang", 16, p["ink"], True)
    bw = (W - 2 * PAD - 32 - 8) / 2
    for i, label in enumerate(["GPS sekarang", "Lokasi tersimpan"]):
        x = PAD + 16 + i * (bw + 8)
        rr(d, x, y + 64, bw, 40, 14, p["teal_bg"])
        txt_c(d, x + bw / 2, y + 75, label, 12.5, WHITE, True)
    y += 134
    txt(d, PAD, y, "Jarak pencarian", 13, p["muted"], True)
    y = chip_row(d, p, y + 24,
                 ["1 km", "2 km", "5 km", "10 km", "20 km"], "2 km") + 14
    txt(d, PAD, y, "Tampilkan", 13, p["muted"], True)
    y = chip_row(d, p, y + 24, ["Semua", "Masjid", "Musholla"],
                 "Semua") + 16
    y = button(d, p, y, "Cari masjid terdekat")
    txt(d, PAD, y, "Lokasimu hanya dipakai saat kamu menekan",
        12, p["muted"])
    txt(d, PAD, y + 18, "tombol cari.", 12, p["muted"])
    y += 48
    txt(d, PAD, y, "30 tempat terdekat", 17, p["ink"], True)
    y += 34
    cards = [
        ("Masjid Al Muhadjirin", "Masjid - 320 m ke arah timur laut"),
        ("Musholla Darul Hikmah", "Musholla - 540 m ke arah barat"),
        ("Masjid Agung Ciledug", "Masjid - 1,2 km ke arah utara"),
    ]
    for name, sub in cards:
        rr(d, PAD, y, W - 2 * PAD, 104, 20, p["card"])
        txt(d, PAD + 16, y + 14, name, 15, p["ink"], True)
        txt(d, PAD + 16, y + 40, sub, 12.5, p["muted"])
        bw2 = (W - 2 * PAD - 32 - 8) / 2
        for i, label in enumerate(["Rute", "Arah kiblat"]):
            x = PAD + 16 + i * (bw2 + 8)
            rr(d, x, y + 62, bw2, 34, 12, p["soft"])
            txt_c(d, x + bw2 / 2, y + 70, label, 12, p["teal"], True)
        y += 118
    txt(d, PAD, y + 2, "Data masjid dari OpenStreetMap", 11.5, p["muted"])
    return img


def kebiasaan(p, dark):
    img = Image.new("RGB", (dp(W), dp(1080)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Tracker Sholat")
    y = 92
    rr(d, PAD, y, W - 2 * PAD, 430, 22, p["card"])
    txt(d, PAD + 18, y + 16, "Kebiasaan pekan ini", 17, p["ink"], True)
    txt(d, PAD + 18, y + 46, "Senin-Minggu, dicatat di HP ini saja.",
        12.5, p["muted"])
    rows = [
        ("Sholat tercatat", "28 dari 35 (80%)"),
        ("Hari lima waktu lengkap", "4 hari"),
        ("Sholat berjamaah", "7 kali"),
        ("Dzikir", "166 hitungan, 3 hari"),
        ("Bulan ini tercatat", "82%"),
    ]
    ry = y + 82
    for label, value in rows:
        txt(d, PAD + 18, ry, label, 13.5, p["muted"])
        txt(d, PAD + 18, ry + 20, value, 15, p["ink"], True)
        ry += 52
    txt(d, PAD + 18, ry + 2, "Target hari lengkap: 4 dari 5 hari.",
        13, p["teal"], True)
    txt(d, PAD + 18, ry + 24, "Sedikit lagi, tetap semangat.",
        13, p["muted"])
    y += 446
    y = button(d, p, y, "Atur target")
    y = button(d, p, y, "Bagikan ringkasan", filled=False)
    y = button(d, p, y, "Bagikan sebagai gambar", filled=False)
    rr(d, PAD, y, W - 2 * PAD, 150, 20, p["card"])
    txt(d, PAD + 18, y + 16, "Pengingat lembut", 15.5, p["ink"], True)
    txt(d, PAD + 18, y + 46, "Ingatkan menandai sholat malam hari",
        13.5, p["ink"])
    txt(d, PAD + 18, y + 76, "Jam pengingat", 13, p["muted"], True)
    chip_row(d, p, y + 98, ["20.00", "21.00", "21.30"], "21.00")
    return img


def bantuan(p, dark):
    img = Image.new("RGB", (dp(W), dp(980)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Bantuan & tentang")
    y = 92
    rr(d, PAD, y, W - 2 * PAD, 150, 20, p["card"])
    txt(d, PAD + 18, y + 16, "Qiblatku v1.4.0", 17, p["ink"], True)
    txt(d, PAD + 18, y + 46, "Jadwal Sholat & Arah Kiblat",
        13.5, p["muted"])
    txt(d, PAD + 18, y + 76, "Teman ibadah harianmu: jadwal sholat,",
        13, p["muted"])
    txt(d, PAD + 18, y + 96, "arah kiblat, Al-Qur'an, do'a, dan",
        13, p["muted"])
    txt(d, PAD + 18, y + 116, "pengingat adzan.", 13, p["muted"])
    y += 166
    rr(d, PAD, y, W - 2 * PAD, 190, 20, p["card"])
    txt(d, PAD + 18, y + 16, "Izin aplikasi", 15.5, p["ink"], True)
    for i, (label, value) in enumerate([
        ("Notifikasi", "Diizinkan"),
        ("Alarm tepat waktu", "Tepat waktu"),
        ("Hemat baterai", "Bebas pembatasan"),
    ]):
        ry = y + 52 + i * 44
        txt(d, PAD + 18, ry, label, 13.5, p["ink"])
        txt(d, PAD + 18, ry + 19, value, 12.5, p["muted"])
    y += 206
    y = button(d, p, y, "Sumber & terima kasih", filled=False)
    y = button(d, p, y, "Bagikan laporan masalah", filled=False)
    rr(d, PAD, y, W - 2 * PAD, 120, 20, p["card"])
    txt(d, PAD + 18, y + 16, "Laporan tidak memuat lokasi pribadi,",
        13, p["muted"])
    txt(d, PAD + 18, y + 38, "data ibadah, catatan, atau isi",
        13, p["muted"])
    txt(d, PAD + 18, y + 60, "cadangan.", 13, p["muted"])
    return img


if __name__ == "__main__":
    save(masjid(LIGHT, False), "qiblatku-preview-masjid-v14-320dp.png")
    save(masjid(DARK, True), "qiblatku-preview-masjid-v14-320dp-gelap.png")
    save(kebiasaan(LIGHT, False),
         "qiblatku-preview-kebiasaan-v14-320dp.png")
    save(kebiasaan(DARK, True),
         "qiblatku-preview-kebiasaan-v14-320dp-gelap.png")
    save(bantuan(LIGHT, False), "qiblatku-preview-bantuan-v14-320dp.png")
    save(bantuan(DARK, True),
         "qiblatku-preview-bantuan-v14-320dp-gelap.png")
    print("pratinjau v1.4 selesai")
