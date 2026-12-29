#!/usr/bin/env python3
"""Pratinjau v2.7.1 pada 320dp terang/gelap: dialog Lokasi
tersimpan dengan penjelasan lokasi otomatis radius 20 km, dan
dialog permintaan izin Lokasi otomatis. Mockup setia-metrik,
bukan tangkapan layar."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD, WHITE = 320, 16, (255, 255, 255)


def wrap(d, x, y, lines, size, color, bold=False, lh=19):
    for i, line in enumerate(lines):
        txt(d, x, y + i * lh, line, size, color, bold)
    return y + len(lines) * lh


def lokasi(p):
    img = Image.new("RGB", (dp(W), dp(900)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Lokasi tersimpan")
    y = 74
    txt(d, PAD, y, "Rumah", 16, p["ink"], True)
    txt(d, PAD, y + 24, "-7,7956, 110,3695 • akurasi ±12 m", 12.5, p["muted"])
    txt(d, PAD, y + 44, "Sumber: GPS", 12.5, p["muted"])
    y += 74
    y = wrap(d, PAD, y, [
        "Lokasi diperbarui otomatis saat aplikasi",
        "dibuka. Daerah yang sama dalam kira-kira",
        "20 km, sekitar satu kabupaten, memakai",
        "simpanan yang sudah ada. Simpanan baru",
        "hanya dibuat bila kamu jauh dari semua",
        "simpanan, paling banyak 12.",
    ], 12.5, p["muted"], lh=18)
    y += 14
    txt(d, PAD, y, "Lokasi tersimpan", 13, p["muted"], True)
    y += 26
    rows = [
        ("Rumah", "Depok, Sleman • GPS", True),
        ("Kantor", "Gondokusuman, Yogyakarta • GPS", False),
        ("Rumah orang tua", "Bantul, Bantul • Manual", False),
    ]
    for name, sub, active in rows:
        rr(d, PAD, y, W - 2 * PAD, 64, 16,
           p["sel"] if active else p["soft"])
        txt(d, PAD + 12, y + 10, name, 15, p["ink"], True)
        txt(d, PAD + 12, y + 34, sub, 11.5, p["muted"])
        if active:
            draw_icon(d, "check", dp(W - PAD - 78), dp(y + 32), 20,
                      p["teal"])
        draw_icon(d, "pencil", dp(W - PAD - 42), dp(y + 32), 20,
                  p["teal"])
        y += 72
    options = [
        ("locate-fixed", "Perbarui lokasi sekarang"),
        ("pencil", "Tambah lokasi manual"),
        ("map-pin", "Ubah koordinat lokasi aktif"),
        ("rotate-ccw", "Kembali ke lokasi contoh"),
    ]
    for icon_name, label in options:
        draw_icon(d, icon_name, dp(PAD + 15), dp(y + 22), 22, p["teal"])
        txt(d, PAD + 42, y + 13, label, 15, p["ink"])
        y += 46
    return img


def izin(p):
    img = Image.new("RGB", (dp(W), dp(640)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Beranda")
    rr(d, PAD, 120, W - 2 * PAD, 400, 24, p["card"])
    draw_icon(d, "locate-fixed", dp(PAD + 28), dp(156), 24, p["teal"])
    txt(d, PAD + 52, 142, "Lokasi otomatis", 17, p["ink"], True)
    y = wrap(d, PAD + 20, 184, [
        "Qiblatku bisa menyesuaikan jadwal,",
        "kiblat, dan adzan dengan tempatmu saat",
        "aplikasi dibuka, tanpa kamu pencet apa",
        "pun. Lokasi hanya dibaca saat aplikasi",
        "dibuka dan disimpan di HP ini. Daerah",
        "yang sama dalam kira-kira 20 km, sekitar",
        "satu kabupaten, memakai simpanan yang",
        "sudah ada, jadi daftar lokasi tidak",
        "menumpuk.",
    ], 13.5, p["ink"], lh=20)
    bw = (W - 2 * PAD - 40 - 10) / 2
    rr(d, PAD + 20, y + 24, bw, 48, 16, p["soft"])
    txt_c(d, PAD + 20 + bw / 2, y + 38, "Nanti saja", 14, p["teal"], True)
    rr(d, PAD + 30 + bw, y + 24, bw, 48, 16, p["teal_bg"])
    txt_c(d, PAD + 30 + bw + bw / 2, y + 38, "Izinkan lokasi", 14,
          WHITE, True)
    return img


if __name__ == "__main__":
    for name, palette, suffix in (
        ("lokasi-otomatis", LIGHT, ""),
        ("lokasi-otomatis", DARK, "-gelap"),
        ("izin-lokasi-otomatis", LIGHT, ""),
        ("izin-lokasi-otomatis", DARK, "-gelap"),
    ):
        img = lokasi(palette) if name == "lokasi-otomatis" else izin(palette)
        save(img, f"qiblatku-preview-{name}-v271-320dp{suffix}.png")
    print("pratinjau v2.7.1 selesai")
