#!/usr/bin/env python3
"""Turunkan ikon launcher Android + logo lockup Qiblatku dari ikon sumber.

Sumber: assets/branding/media-generation-qiblatku-icon-*.webp
(kubah masjid teal + kompas emas + bulan sabit di latar krem, tanpa teks).

Keluaran:
- app/src/main/res/mipmap-*/ic_launcher.png + ic_launcher_round.png (legacy)
- app/src/main/res/drawable-nodpi/ic_launcher_foreground.png (adaptive, transparan)
- app/src/main/res/drawable-nodpi/qiblatku_logo.png (dipakai di dalam aplikasi)
- assets/branding/qiblatku-icon-512.png (Play Store / pratinjau)
- assets/branding/qiblatku-logo.png + qiblatku-logo.svg (lockup ikon + wordmark)
"""
import base64
import io
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BRANDING = os.path.join(ROOT, "assets", "branding")
RES = os.path.join(ROOT, "app", "src", "main", "res")
CREAM = (251, 238, 211, 255)  # #FBEED3, sama dengan ic_launcher_background
TEAL_DARK = (11, 94, 102)
GOLD = (242, 179, 61)
MUTED = (122, 110, 88)

src_path = os.path.join(
    BRANDING,
    "media-generation-qiblatku-icon-0-8d7f4e86-886f-4424-b64d-b054cafd804c.webp",
)
src = Image.open(src_path).convert("RGB")
print("sumber:", src.size)


def square_on_cream(img: Image.Image) -> Image.Image:
    """Potong jadi persegi; sudut putih di luar rounded-corner diganti krem."""
    w, h = img.size
    side = min(w, h)
    img = img.crop(((w - side) // 2, (h - side) // 2,
                    (w - side) // 2 + side, (h - side) // 2 + side))
    px = img.load()
    for y in range(side):
        for x in range(side):
            r, g, b = px[x, y]
            # Putih/nyaris putih (di luar lengkungan sudut) -> krem.
            if r > 246 and g > 242 and b > 235:
                px[x, y] = CREAM[:3]
    return img


icon = square_on_cream(src)

# --- Ikon legacy berbagai densitas ---
densities = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
for name, size in densities.items():
    folder = os.path.join(RES, f"mipmap-{name}")
    os.makedirs(folder, exist_ok=True)
    resized = icon.resize((size, size), Image.LANCZOS)
    resized.save(os.path.join(folder, "ic_launcher.png"))
    # Versi bulat: masker lingkaran.
    mask = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size * 4, size * 4), fill=255)
    mask = mask.resize((size, size), Image.LANCZOS)
    round_icon = resized.convert("RGBA")
    round_icon.putalpha(mask)
    round_icon.save(os.path.join(folder, "ic_launcher_round.png"))
print("ikon legacy selesai")

# --- Foreground adaptive: latar krem dibuat transparan (color-key),
#     kubah diskalakan masuk zona aman (safe zone) di tengah kanvas 432px. ---
def key_out_cream(img: Image.Image) -> Image.Image:
    rgba = img.convert("RGBA")
    px = rgba.load()
    w, h = rgba.size
    cr, cg, cb = CREAM[:3]
    for y in range(h):
        for x in range(w):
            r, g, b, _ = px[x, y]
            dist = ((r - cr) ** 2 + (g - cg) ** 2 + (b - cb) ** 2) ** 0.5
            if dist < 26:
                alpha = 0
            elif dist < 70:
                alpha = int(255 * (dist - 26) / 44)
            else:
                alpha = 255
            px[x, y] = (r, g, b, alpha)
    return rgba


keyed = key_out_cream(icon)
# Potong ke kubah masjid saja (abaikan bintang/awan kecil di tepi) agar
# subjek cukup besar di dalam zona aman ikon adaptif.
w, h = keyed.size
bbox = (int(w * 0.145), int(h * 0.075), int(w * 0.855), int(h * 0.925))
subject = keyed.crop(bbox)
# Kanvas foreground adaptive 432x432 (108dp @ xxxhdpi); zona aman terlihat
# 72dp di tengah, jadi subjek dibuat ~250px agar tidak terpotong masker.
canvas = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
target = 252
scale = target / max(subject.size)
subject_resized = subject.resize(
    (round(subject.size[0] * scale), round(subject.size[1] * scale)),
    Image.LANCZOS,
)
canvas.alpha_composite(
    subject_resized,
    ((432 - subject_resized.size[0]) // 2, (432 - subject_resized.size[1]) // 2),
)
os.makedirs(os.path.join(RES, "drawable-nodpi"), exist_ok=True)
canvas.save(os.path.join(RES, "drawable-nodpi", "ic_launcher_foreground.png"))
print("foreground adaptive selesai, bbox subjek:", bbox)

# --- Logo di dalam aplikasi + ikon 512 ---
icon.resize((512, 512), Image.LANCZOS).save(
    os.path.join(BRANDING, "qiblatku-icon-512.png"))
# Versi sudut membulat transparan untuk header/dialog aplikasi.
logo_in_app = icon.resize((384, 384), Image.LANCZOS).convert("RGBA")
mask = Image.new("L", (384 * 4, 384 * 4), 0)
ImageDraw.Draw(mask).rounded_rectangle(
    (0, 0, 384 * 4, 384 * 4), radius=88 * 4, fill=255)
logo_in_app.putalpha(mask.resize((384, 384), Image.LANCZOS))
logo_in_app.save(os.path.join(RES, "drawable-nodpi", "qiblatku_logo.png"))
print("logo in-app + ikon 512 selesai")

# --- Logo lockup: ikon + wordmark + tagline ---
W, H = 1680, 560
lockup = Image.new("RGBA", (W, H), (251, 243, 226, 255))
draw = ImageDraw.Draw(lockup)
icon_size = 440
icon_img = icon.resize((icon_size, icon_size), Image.LANCZOS).convert("RGBA")
mask = Image.new("L", (icon_size * 4, icon_size * 4), 0)
ImageDraw.Draw(mask).rounded_rectangle(
    (0, 0, icon_size * 4, icon_size * 4), radius=100 * 4, fill=255)
icon_img.putalpha(mask.resize((icon_size, icon_size), Image.LANCZOS))
lockup.alpha_composite(icon_img, (60, (H - icon_size) // 2))

font_bold = "/usr/share/fonts/truetype/noto/NotoSans-ExtraBold.ttf"
font_semi = "/usr/share/fonts/truetype/noto/NotoSans-SemiBold.ttf"
wordmark_font = ImageFont.truetype(font_bold, 190)
tagline_font = ImageFont.truetype(font_semi, 64)

x = 60 + icon_size + 70
# "Qiblat" teal gelap + "ku" emas.
draw.text((x, 120), "Qiblat", font=wordmark_font, fill=TEAL_DARK)
qiblat_w = draw.textlength("Qiblat", font=wordmark_font)
draw.text((x + qiblat_w, 120), "ku", font=wordmark_font, fill=GOLD)
draw.text((x + 6, 345), "Jadwal Sholat & Arah Kiblat",
          font=tagline_font, fill=MUTED)
lockup_path = os.path.join(BRANDING, "qiblatku-logo.png")
lockup.save(lockup_path)
print("logo lockup PNG selesai")

# --- SVG lockup (ikon tertanam sebagai PNG base64 + teks) ---
buf = io.BytesIO()
icon.resize((512, 512), Image.LANCZOS).save(buf, format="PNG")
b64 = base64.b64encode(buf.getvalue()).decode()
svg = f'''<svg xmlns="http://www.w3.org/2000/svg" width="1680" height="560" viewBox="0 0 1680 560">
  <rect width="1680" height="560" fill="#FBF3E2"/>
  <defs><clipPath id="r"><rect x="60" y="60" width="440" height="440" rx="100"/></clipPath></defs>
  <image x="60" y="60" width="440" height="440" clip-path="url(#r)"
         href="data:image/png;base64,{b64}"/>
  <text x="570" y="300" font-family="Noto Sans, DejaVu Sans, sans-serif"
        font-size="190" font-weight="800" fill="#0B5E66">Qiblat<tspan fill="#F2B33D">ku</tspan></text>
  <text x="576" y="405" font-family="Noto Sans, DejaVu Sans, sans-serif"
        font-size="64" font-weight="600" fill="#7A6E58">Jadwal Sholat &amp; Arah Kiblat</text>
</svg>
'''
with open(os.path.join(BRANDING, "qiblatku-logo.svg"), "w") as f:
    f.write(svg)
print("logo lockup SVG selesai")
