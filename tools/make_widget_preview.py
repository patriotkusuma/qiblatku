#!/usr/bin/env python3
"""Gambar pratinjau widget Qiblatku untuk pemilih widget (previewImage).

Sebelumnya previewImage menunjuk ikon aplikasi, sehingga pemilih
widget tidak menunjukkan rupa widget berilustrasi. Skrip ini
me-render tiruan layout widget_small/widget_medium dengan PIL:
ilustrasi masjid pagi (drawable-nodpi/widget_pagi.webp) sebagai latar
penuh, scrim gelap di kiri seperti drawable/widget_scrim.xml, lalu
teks contoh, tombol Kiblat, dan (widget sedang) strip lima waktu.

Kanvas digambar pada ukuran dp yang lazim ditempati launcher
(kecil 150x150dp untuk sel 2x2, sedang 300x132dp untuk sel 4x2)
agar teks contoh tidak terpotong seperti pada ukuran minimum,
lalu disimpan sebagai:
    drawable-nodpi/widget_preview_small.webp  (330x330)
    drawable-nodpi/widget_preview_medium.webp (750x330)

Jalankan ulang bila layout/ilustrasi widget berubah:
    python3 tools/make_widget_preview.py
"""
import os

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res", "drawable-nodpi")

WHITE = (255, 255, 255, 255)
LIGHT = (227, 241, 252, 255)          # #E3F1FC
SHADOW = (0, 0, 0, 115)               # #73000000
BUTTON_BG = (31, 92, 70, 255)         # widget_button_bg #1F5C46
PANEL_BG = (23, 73, 127, 217)         # widget_panel #D917497F
HIGHLIGHT_BG = (46, 134, 201, 255)    # widget_cell_highlight #2E86C9
SCRIM_RGB = (11, 53, 87)              # widget_scrim #0B3557
BG = (29, 95, 168, 255)               # widget_bg #1D5FA8

FONT_CANDIDATES = {
    False: [
        "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf",
        "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf",
    ],
    True: [
        "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf",
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf",
        "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf",
    ],
}


def font(size_px, bold=False):
    for path in FONT_CANDIDATES[bold]:
        if os.path.exists(path):
            return ImageFont.truetype(path, round(size_px))
    return ImageFont.load_default()


def center_crop(img, width, height, focus_x=0.5):
    scale = max(width / img.width, height / img.height)
    resized = img.resize(
        (round(img.width * scale), round(img.height * scale)), Image.LANCZOS
    )
    # focus_x menggeser jendela crop; widget kecil digeser ke kanan
    # agar masjid di sisi kanan ilustrasi ikut terlihat.
    x = round((resized.width - width) * focus_x)
    y = (resized.height - height) // 2
    return resized.crop((x, y, x + width, y + height))


def base(width, height, scale, focus_x=0.5):
    """Ilustrasi pagi latar penuh + scrim kiri + sudut membulat 20dp."""
    img = Image.new("RGBA", (width, height), BG)
    art = Image.open(os.path.join(RES, "widget_pagi.webp")).convert("RGBA")
    img.alpha_composite(center_crop(art, width, height, focus_x))

    # Scrim gradien kiri->kanan sama seperti widget_scrim.xml:
    # alpha 0xCC di kiri, 0x80 di tengah, 0 di kanan.
    scrim = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    px = scrim.load()
    for x in range(width):
        t = x / max(width - 1, 1)
        alpha = round(0xCC + (0x80 - 0xCC) * (t / 0.5)) if t <= 0.5 else \
            round(0x80 * (1 - (t - 0.5) / 0.5))
        for y in range(height):
            px[x, y] = SCRIM_RGB + (alpha,)
    img.alpha_composite(scrim)

    mask = Image.new("L", (width, height), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, width - 1, height - 1), radius=round(20 * scale), fill=255
    )
    img.putalpha(mask)
    return img


def truncate(draw, text, fnt, max_width):
    if draw.textlength(text, font=fnt) <= max_width:
        return text
    while text and draw.textlength(text + "…", font=fnt) > max_width:
        text = text[:-1]
    return text + "…"


def text(draw, xy, value, size_sp, scale, fill, bold=False,
         max_width_dp=None, anchor="la"):
    fnt = font(size_sp * scale, bold)
    if max_width_dp is not None:
        value = truncate(draw, value, fnt, max_width_dp * scale)
    x, y = xy[0] * scale, xy[1] * scale
    if anchor == "la":  # bayangan teks seperti shadow* di layout
        draw.text((x, y + scale), value, font=fnt, fill=SHADOW, anchor=anchor)
    draw.text((x, y), value, font=fnt, fill=fill, anchor=anchor)


def kiblat_button(draw, x, y, width, scale):
    draw.rounded_rectangle(
        (x * scale, y * scale, (x + width) * scale, (y + 44) * scale),
        radius=round(12 * scale), fill=BUTTON_BG,
    )
    text(draw, (x + width / 2, y + 22), "Kiblat", 12, scale, WHITE,
         bold=True, anchor="mm")


def make_small():
    width_dp, height_dp, scale = 150, 150, 2.2
    img = base(330, 330, scale, focus_x=0.85)
    draw = ImageDraw.Draw(img)
    # Blok isi setinggi 92dp (baris atas 44 + nama 27 + hitung mundur
    # 16 + jarak), diratakan tengah seperti gravity center_vertical.
    top = (height_dp - 92) / 2
    kiblat_button(draw, width_dp - 8 - 52, top, 52, scale)
    col_width = width_dp - 8 - 52 - 6 - 8
    text(draw, (8, top + 9), "Ciledug", 10, scale, LIGHT,
         max_width_dp=col_width)
    text(draw, (8, top + 22), "Berikutnya", 11, scale, WHITE, bold=True,
         max_width_dp=col_width)
    text(draw, (8, top + 48), "Dzuhur", 22, scale, WHITE, bold=True,
         max_width_dp=width_dp - 16)
    text(draw, (8, top + 76), "11:57 • 2j 05m", 13, scale, LIGHT,
         max_width_dp=width_dp - 16)
    out = os.path.join(RES, "widget_preview_small.webp")
    img.save(out, quality=88, method=6)
    print(out, img.size, os.path.getsize(out))


def make_medium():
    width_dp, height_dp, scale = 300, 132, 2.5
    img = base(750, 330, scale)
    draw = ImageDraw.Draw(img)
    # Blok isi setinggi 91dp (baris atas 44 + jarak 5 + strip 42).
    top = (height_dp - 91) / 2
    kiblat_button(draw, width_dp - 10 - 60, top, 60, scale)
    col_width = width_dp - 10 - 60 - 6 - 10
    text(draw, (10, top + 9), "Ciledug, Kota Tangerang", 10, scale, LIGHT,
         max_width_dp=col_width)
    text(draw, (10, top + 22), "Dzuhur 2 j 05 mnt lagi", 13, scale, WHITE,
         bold=True, max_width_dp=col_width)

    strip_y = top + 49
    draw.rounded_rectangle(
        (10 * scale, strip_y * scale,
         (width_dp - 10) * scale, (strip_y + 42) * scale),
        radius=round(16 * scale), fill=PANEL_BG,
    )
    cells = [
        ("04:16", "Subuh"), ("11:57", "Dzuhur"), ("15:23", "Ashar"),
        ("18:12", "Maghrib"), ("19:27", "Isya"),
    ]
    inner_x, inner_w = 14, width_dp - 28
    cell_w = inner_w / len(cells)
    for i, (time, name) in enumerate(cells):
        cx = inner_x + i * cell_w
        if name == "Dzuhur":  # sorotan sholat berikutnya
            draw.rounded_rectangle(
                ((cx + 1) * scale, (strip_y + 4) * scale,
                 (cx + cell_w - 1) * scale, (strip_y + 38) * scale),
                radius=round(12 * scale), fill=HIGHLIGHT_BG,
                outline=WHITE, width=round(2 * scale),
            )
        text(draw, (cx + cell_w / 2, strip_y + 7), time, 13, scale, WHITE,
             bold=True, anchor="ma")
        text(draw, (cx + cell_w / 2, strip_y + 23), name, 10, scale, LIGHT,
             anchor="ma")
    out = os.path.join(RES, "widget_preview_medium.webp")
    img.save(out, quality=88, method=6)
    print(out, img.size, os.path.getsize(out))


if __name__ == "__main__":
    make_small()
    make_medium()
