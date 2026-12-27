#!/usr/bin/env python3
"""Aset ilustrasi widget Qiblatku dari ilustrasi kartu waktu hari.

Widget wajib berilustrasi pagi/siang/sore/malam (permintaan pengguna,
dicatat di PRD.md). RemoteViews tidak bisa memotong sudut membulat
secara andal di semua versi Android, jadi sudut membulat dibakar ke
gambar: salinan card_*.webp diperkecil dan diberi alpha sudut
membulat, disimpan sebagai widget_*.webp di drawable-nodpi.

Jalankan ulang bila ilustrasi kartu berubah:
    python3 tools/make_widget_art.py
"""
import os

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res", "drawable-nodpi")
WIDTH = 720
RADIUS = 64  # kira-kira 20dp pada lebar widget kecil 150dp setelah crop


def make(period):
    src = Image.open(os.path.join(RES, f"card_{period}.webp")).convert("RGB")
    height = round(WIDTH * src.height / src.width)
    img = src.resize((WIDTH, height), Image.LANCZOS).convert("RGBA")
    mask = Image.new("L", (WIDTH, height), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, WIDTH - 1, height - 1), radius=RADIUS, fill=255
    )
    img.putalpha(mask)
    out = os.path.join(RES, f"widget_{period}.webp")
    img.save(out, "WEBP", quality=82, method=6)
    print(out, img.size, os.path.getsize(out))


if __name__ == "__main__":
    for period in ("pagi", "siang", "sore", "malam", "ramadan"):
        make(period)
