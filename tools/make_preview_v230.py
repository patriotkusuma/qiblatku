#!/usr/bin/env python3
"""Pratinjau v2.3.0 320dp terang/gelap.

Mockup setia-metrik (bukan tangkapan layar perangkat):
- halaman Tentang pengembang: kartu hero gradasi teal-hijau,
  undangan silaturahmi, kartu kontak, penegasan tanpa donasi;
- layar Panduan ke masjid: kartu petunjuk belokan, peta
  ilustrasi jalan sendiri dengan rute, penanda, kompas, skala,
  atribusi, dan tombol kendali.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon, font  # noqa: E402
from make_preview_v02 import BOLD, REG, rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, save  # noqa: E402
from make_preview_v210 import W, PAD, WHITE, header  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

GOLD_LIGHT = (255, 217, 122)


def wrap(d, s, size, max_w, bold=False):
    f = font(BOLD if bold else REG, size)
    lines, line = [], ""
    for word in s.split():
        trial = (line + " " + word).strip()
        if d.textlength(trial, font=f) <= dp(max_w) or not line:
            line = trial
        else:
            lines.append(line)
            line = word
    if line:
        lines.append(line)
    return lines


def wrap_txt(d, x, y, s, size, color, max_w, bold=False, lh=1.3,
             center=False):
    for line in wrap(d, s, size, max_w, bold):
        if center:
            txt_c(d, x, y, line, size, color, bold)
        else:
            txt(d, x, y, line, size, color, bold)
        y += size * lh
    return y


def gradient(d, x, y, w, h, r, top, bottom):
    for i in range(int(h)):
        t = i / max(1, h - 1)
        color = tuple(int(top[c] + (bottom[c] - top[c]) * t)
                      for c in range(3))
        d.line([dp(x), dp(y + i), dp(x + w), dp(y + i)], fill=color)
    # Sudut membulat: tutup dengan warna latar di luar lengkung
    # digambar pemanggil lewat mask sederhana berikut.
    return


def rounded_gradient(img, x, y, w, h, r, top, bottom):
    grad = Image.new("RGB", (dp(w), dp(h)))
    gd = ImageDraw.Draw(grad)
    for i in range(dp(h)):
        t = i / max(1, dp(h) - 1)
        color = tuple(int(top[c] + (bottom[c] - top[c]) * t)
                      for c in range(3))
        gd.line([0, i, dp(w), i], fill=color)
    mask = Image.new("L", (dp(w), dp(h)), 0)
    md = ImageDraw.Draw(mask)
    md.rounded_rectangle([0, 0, dp(w), dp(h)], radius=dp(r), fill=255)
    img.paste(grad, (dp(x), dp(y)), mask)



def draw_contact_icon(d, name, cx, cy, color):
    """Ikon kontak sederhana sama seperti vector aplikasi."""
    w = dp(2)
    if name == "mail":
        d.rounded_rectangle([dp(cx - 11), dp(cy - 8), dp(cx + 11),
                             dp(cy + 8)], radius=dp(2),
                            outline=color, width=w)
        d.line([dp(cx - 11), dp(cy - 6), dp(cx), dp(cy + 2),
                dp(cx + 11), dp(cy - 6)], fill=color, width=w)
    elif name == "github":
        d.line([dp(cx - 6), dp(cy - 4), dp(cx - 7.5), dp(cy - 10),
                dp(cx - 2), dp(cy - 7)], fill=color, width=w)
        d.line([dp(cx + 6), dp(cy - 4), dp(cx + 7.5), dp(cy - 10),
                dp(cx + 2), dp(cy - 7)], fill=color, width=w)
        d.ellipse([dp(cx - 8), dp(cy - 8), dp(cx + 8),
                   dp(cy + 9)], outline=color, width=w)
        d.ellipse([dp(cx - 3.6), dp(cy - 1), dp(cx - 1.6),
                   dp(cy + 1)], fill=color)
        d.ellipse([dp(cx + 1.6), dp(cy - 1), dp(cx + 3.6),
                   dp(cy + 1)], fill=color)
    elif name == "code":
        d.line([dp(cx - 4), dp(cy - 8), dp(cx - 11), dp(cy),
                dp(cx - 4), dp(cy + 8)], fill=color, width=w)
        d.line([dp(cx + 4), dp(cy - 8), dp(cx + 11), dp(cy),
                dp(cx + 4), dp(cy + 8)], fill=color, width=w)
        d.line([dp(cx + 2), dp(cy - 10), dp(cx - 2), dp(cy + 10)],
               fill=color, width=w)
    elif name == "instagram":
        d.rounded_rectangle([dp(cx - 10), dp(cy - 10),
                             dp(cx + 10), dp(cy + 10)],
                            radius=dp(5), outline=color, width=w)
        d.ellipse([dp(cx - 4.5), dp(cy - 4.5), dp(cx + 4.5),
                   dp(cy + 4.5)], outline=color, width=w)
        d.ellipse([dp(cx + 5.5), dp(cy - 7.5), dp(cx + 7.5),
                   dp(cy - 5.5)], fill=color)
    elif name == "globe":
        d.ellipse([dp(cx - 10), dp(cy - 10), dp(cx + 10),
                   dp(cy + 10)], outline=color, width=w)
        d.ellipse([dp(cx - 4.5), dp(cy - 10), dp(cx + 4.5),
                   dp(cy + 10)], outline=color, width=w)
        d.line([dp(cx - 10), dp(cy - 3.5), dp(cx + 10),
                dp(cy - 3.5)], fill=color, width=w)
        d.line([dp(cx - 10), dp(cy + 3.5), dp(cx + 10),
                dp(cy + 3.5)], fill=color, width=w)
    elif name == "copy":
        d.rounded_rectangle([dp(cx - 3), dp(cy - 3), dp(cx + 10),
                             dp(cy + 10)], radius=dp(2),
                            outline=color, width=w)
        d.line([dp(cx - 7), dp(cy + 5), dp(cx - 7), dp(cy - 8),
                dp(cx + 5), dp(cy - 8)], fill=color, width=w)
    elif name == "heart":
        d.arc([dp(cx - 10), dp(cy - 8), dp(cx), dp(cy + 2)],
              90, 270, fill=color, width=w)
        d.arc([dp(cx), dp(cy - 8), dp(cx + 10), dp(cy + 2)],
              270, 90, fill=color, width=w)
        d.line([dp(cx - 10), dp(cy - 3), dp(cx), dp(cy + 10),
                dp(cx + 10), dp(cy - 3)], fill=color, width=w)


CONTACTS = [
    ("mail", "Email", ["patriot.kusumasejati", "@gmail.com"],
     "Kritik, saran, koreksi isi, kolaborasi", (234, 244, 242),
     (11, 107, 116)),
    ("github", "GitHub", ["@patriotkusuma"], "Profil dan proyek lain",
     (241, 228, 200), (46, 42, 35)),
    ("code", "Kode Qiblatku", ["patriotkusuma/qiblatku"],
     "Kode sumber Qiblatku, silakan berkolaborasi",
     (223, 243, 228), (31, 92, 70)),
    ("instagram", "Instagram", ["@patriotkusuma"],
     "Sapaan dan kabar terbaru", (247, 227, 227), (155, 44, 44)),
    ("globe", "Situs pribadi", ["patriotkusuma.my.id"],
     "Profil dan tulisan pribadi", (227, 217, 247), (91, 75, 138)),
]


def developer(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(1370)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Tentang pengembang")
    y = 72
    # Kartu hero
    hero_h = 362
    rounded_gradient(img, PAD, y, W - 2 * PAD, hero_h, 26,
                     (11, 107, 116), (31, 92, 70))
    d = ImageDraw.Draw(img, "RGBA")
    cx = W / 2
    d.ellipse([dp(cx - 43), dp(y + 22), dp(cx + 43), dp(y + 108)],
              fill=(251, 243, 226), outline=p["gold"], width=dp(3))
    draw_icon(d, "moon-star", dp(cx), dp(y + 65), 44, (11, 107, 116))
    txt_c(d, cx, y + 120, "Patriot Kusuma Sejati", 21, WHITE, True)
    wrap_txt(d, cx, y + 150,
             "Pengembang Qiblatku • Software engineer, Yogyakarta",
             12.5, GOLD_LIGHT, W - 2 * PAD - 40, bold=True,
             center=True)
    chips = ["Gratis", "Tanpa iklan", "Tanpa akun"]
    widths = [62, 88, 88]
    total = sum(widths) + 16
    x = cx - total / 2
    for label, w in zip(chips, widths):
        rr(d, x, y + 196, w, 26, 13, (255, 255, 255, 46),
           outline=(242, 179, 61, 120), width=1)
        txt_c(d, x + w / 2, y + 202, label, 11, WHITE, True)
        x += w + 8
    wrap_txt(d, cx, y + 236,
             "Assalamu'alaikum. Qiblatku saya bangun agar jadwal "
             "sholat, Al-Qur'an, dan belajar tajwid mudah dipakai "
             "siapa saja, termasuk di HP sederhana, tanpa iklan "
             "dan tanpa akun. Semoga bermanfaat dan menjadi amal "
             "jariyah bagi kita semua.",
             13, WHITE, W - 2 * PAD - 40, center=True)
    y += hero_h + 14
    # Undangan silaturahmi
    rr(d, PAD, y, W - 2 * PAD, 226, 22, p["card"])
    draw_icon(d, "users", dp(PAD + 26), dp(y + 24), 20, p["teal"])
    txt(d, PAD + 46, y + 15, "Mari silaturahmi", 16, p["ink"], True)
    yy = wrap_txt(d, PAD + 16, y + 48,
                  "Kritik, saran, dan koreksi isi sangat saya "
                  "sambut. Khusus untuk para ustadz dan guru: bila "
                  "ada materi yang keliru atau bisa diperbaiki, "
                  "mohon berkenan mengabari saya langsung. Itu "
                  "bantuan besar agar aplikasi ini makin benar dan "
                  "bermanfaat.",
                  13, p["muted"], W - 2 * PAD - 32)
    wrap_txt(d, PAD + 16, yy + 6,
             "Pengembang, desainer, dan penerjemah yang ingin "
             "berkolaborasi juga dipersilakan menghubungi saya.",
             13, p["muted"], W - 2 * PAD - 32)
    y += 226 + 16
    txt(d, PAD, y, "Hubungi saya", 16, p["ink"], True)
    wrap_txt(d, PAD, y + 24,
             "Ketuk kartu untuk membuka. Email terisi subjek dan "
             "contoh isi, tinggal dilengkapi.",
             12.5, p["muted"], W - 2 * PAD)
    y += 62
    for icon_name, title, values, desc, soft, tint in CONTACTS:
        card_h = 98 if len(values) > 1 else 76
        rr(d, PAD, y, W - 2 * PAD, card_h, 20, p["card"])
        bg = (52, 46, 36) if dark else soft
        d.ellipse([dp(PAD + 14), dp(y + card_h / 2 - 24),
                   dp(PAD + 62), dp(y + card_h / 2 + 24)], fill=bg)
        draw_contact_icon(d, icon_name, PAD + 38, y + card_h / 2,
                          p["teal"] if dark else tint)
        tx = PAD + 74
        txt(d, tx, y + 11, title, 15, p["ink"], True)
        vy = y + 31
        for value in values:
            txt(d, tx, vy, value, 12.5, p["teal"], True)
            vy += 16
        wrap_txt(d, tx, vy + 1, desc, 11.5, p["muted"],
                 W - tx - PAD - 52)
        if title == "Email":
            d.ellipse([dp(W - PAD - 52), dp(y + card_h / 2 - 22),
                       dp(W - PAD - 8), dp(y + card_h / 2 + 22)],
                      fill=(58, 47, 22) if dark else (255, 243, 214))
            draw_contact_icon(d, "copy", W - PAD - 30,
                              y + card_h / 2, (154, 107, 18))
        else:
            draw_icon(d, "chevron-right", dp(W - PAD - 30),
                      dp(y + card_h / 2), 22, p["muted"])
        y += card_h + 10
    y += 6
    rr(d, PAD, y, W - 2 * PAD, 106, 22,
       (58, 47, 22) if dark else (255, 243, 214))
    d.ellipse([dp(PAD + 16), dp(y + 22), dp(PAD + 64), dp(y + 70)],
              fill=(70, 58, 30) if dark else (247, 227, 184))
    draw_contact_icon(d, "heart", PAD + 40, y + 46, (154, 107, 18))
    txt(d, PAD + 76, y + 14, "Gratis, tanpa donasi", 15, p["ink"],
        True)
    wrap_txt(d, PAD + 76, y + 36,
             "Qiblatku tidak menerima donasi lewat aplikasi. "
             "Dukungan terbaik adalah kritik, saran, koreksi isi, "
             "dan doa.",
             12.5, p["muted"], W - PAD - 76 - 16)
    y += 106 + 16
    txt_c(d, W / 2, y, "Qiblatku v2.3.0 • Dibuat di Yogyakarta",
          12, p["muted"])
    save(img, "qiblatku-preview-pengembang-v230-320dp"
         + ("-gelap" if dark else "") + ".png")


def guide(p, dark=False):
    img = Image.new("RGB", (dp(W), dp(824)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Panduan ke masjid")
    txt(d, PAD, 66, "Masjid Al-Ikhlas", 17, p["ink"], True)
    txt(d, PAD, 88, "Masjid • 850 m dari titik awal", 12.5,
        p["muted"])
    # Kartu petunjuk
    y = 116
    rounded_gradient(img, PAD, y, W - 2 * PAD, 76, 20,
                     (11, 107, 116), (31, 92, 70))
    d = ImageDraw.Draw(img, "RGBA")
    d.ellipse([dp(PAD + 14), dp(y + 14), dp(PAD + 62), dp(y + 62)],
              fill=(255, 255, 255, 46))
    draw_icon(d, "navigation", dp(PAD + 38), dp(y + 38), 24, WHITE)
    wrap_txt(d, PAD + 74, y + 13,
             "Belok kiri ke Jalan Barokah dalam 80 m",
             16, WHITE, 198, bold=True, lh=1.2)
    txt(d, PAD + 74, y + 52, "Sisa 850 m • sekitar 11 menit",
        12.5, GOLD_LIGHT)
    # Peta ilustrasi
    my, mh = y + 86, 360
    map_bg = (34, 48, 44) if dark else (234, 244, 242)
    rr(d, PAD, my, W - 2 * PAD, mh, 22, map_bg)
    park = (30, 58, 42) if dark else (214, 240, 220)
    water = (30, 58, 74) if dark else (191, 224, 238)
    d.rounded_rectangle([dp(PAD + 12), dp(my + 24), dp(PAD + 96),
                         dp(my + 96)], radius=dp(16), fill=park)
    d.rounded_rectangle([dp(W - PAD - 92), dp(my + 250),
                         dp(W - PAD - 14), dp(my + 330)],
                        radius=dp(16), fill=water)
    casing = (74, 68, 54) if dark else (216, 207, 188)
    road = (58, 53, 42) if dark else WHITE
    major = (87, 73, 42) if dark else (247, 227, 184)
    roads = [
        ([(PAD, my + 300), (110, my + 292), (170, my + 210),
          (176, my + 120), (150, my + 40), (190, my)], 9, major),
        ([(PAD, my + 180), (90, my + 176), (176, my + 168),
          (250, my + 150), (W - PAD, my + 146)], 8, road),
        ([(60, my + mh), (72, my + 260), (96, my + 180),
          (110, my + 292)], 7, road),
        ([(PAD, my + 90), (96, my + 84), (176, my + 96),
          (W - PAD, my + 70)], 7, road),
        ([(230, my + mh), (224, my + 240), (250, my + 150),
          (262, my + 60)], 7, road),
        ([(PAD, my + 250), (120, my + 244), (224, my + 240),
          (W - PAD, my + 228)], 6, road),
    ]
    for pts, wdt, color in roads:
        d.line([(dp(x), dp(yy)) for x, yy in pts],
               fill=casing, width=dp(wdt + 2), joint="curve")
    for pts, wdt, color in roads:
        d.line([(dp(x), dp(yy)) for x, yy in pts],
               fill=color, width=dp(wdt), joint="curve")
    # Rute: tepi emas + garis teal, bagian lewat redup
    route = [(86, my + 318), (110, my + 292), (170, my + 210),
             (176, my + 168), (250, my + 150), (262, my + 84)]
    d.line([(dp(x), dp(yy)) for x, yy in route],
           fill=p["gold"], width=dp(9), joint="curve")
    d.line([(dp(x), dp(yy)) for x, yy in route],
           fill=(11, 107, 116), width=dp(5.5), joint="curve")
    d.line([(dp(86), dp(my + 318)), (dp(110), dp(my + 292)),
            (dp(140), dp(my + 244))],
           fill=p["muted"], width=dp(5.5), joint="curve")
    # Label jalan
    txt(d, PAD + 26, my + 158, "Jalan Barokah", 10.5, p["muted"])
    txt(d, 196, my + 226, "Jalan Ciledug Raya", 10.5, p["muted"])
    # Penanda tujuan
    dx, dy = 262, my + 84
    d.ellipse([dp(dx - 17), dp(dy - 17), dp(dx + 17), dp(dy + 17)],
              fill=p["gold"])
    d.ellipse([dp(dx - 14.5), dp(dy - 14.5), dp(dx + 14.5),
               dp(dy + 14.5)], fill=(11, 107, 116))
    draw_icon(d, "moon-star", dp(dx), dp(dy), 17, WHITE)
    txt_c(d, dx, dy - 38, "Masjid Al-Ikhlas", 11.5, p["ink"], True)
    # Titik pengguna + kerucut arah
    ux, uy = 140, my + 244
    d.polygon([(dp(ux), dp(uy)), (dp(ux - 16), dp(uy - 30)),
               (dp(ux + 20), dp(uy - 26))],
              fill=(29, 111, 209, 70))
    d.ellipse([dp(ux - 11), dp(uy - 11), dp(ux + 11), dp(uy + 11)],
              fill=WHITE)
    d.ellipse([dp(ux - 8), dp(uy - 8), dp(ux + 8), dp(uy + 8)],
              fill=(29, 111, 209))
    d.ellipse([dp(ux - 3), dp(uy - 3), dp(ux + 3), dp(uy + 3)],
              fill=WHITE)
    # Kompas utara
    cx, cy = W - PAD - 30, my + 30
    d.ellipse([dp(cx - 19), dp(cy - 19), dp(cx + 19), dp(cy + 19)],
              fill=p["card"], outline=p["muted"], width=dp(1))
    d.polygon([(dp(cx), dp(cy - 13)), (dp(cx + 4.5), dp(cy + 2)),
               (dp(cx - 4.5), dp(cy + 2))], fill=p["gold"])
    txt_c(d, cx, cy + 5, "U", 10, p["muted"], True)
    # Skala + atribusi
    sy = my + mh - 16
    d.line([dp(PAD + 14), dp(sy), dp(PAD + 78), dp(sy)],
           fill=p["ink"], width=dp(2.4))
    d.line([dp(PAD + 14), dp(sy - 4), dp(PAD + 14), dp(sy)],
           fill=p["ink"], width=dp(2.4))
    d.line([dp(PAD + 78), dp(sy - 4), dp(PAD + 78), dp(sy)],
           fill=p["ink"], width=dp(2.4))
    txt(d, PAD + 14, sy - 20, "100 m", 10, p["ink"])
    label = "© OpenStreetMap contributors"
    f = font(REG, 9.5)
    d.text((dp(W - PAD - 10) - d.textlength(label, font=f),
            dp(my + mh - 16)), label, font=f, fill=p["muted"])
    # Kartu bawah
    by = my + mh + 10
    rr(d, PAD, by, W - 2 * PAD, 178, 22, p["card"])
    txt(d, PAD + 16, by + 13, "Cara jalan", 13, p["muted"], True)
    chip_w = (W - 2 * PAD - 32 - 6) / 2
    rr(d, PAD + 16, by + 36, chip_w, 44, 14, (11, 107, 116))
    txt_c(d, PAD + 16 + chip_w / 2, by + 49, "Jalan kaki", 13,
          WHITE, True)
    rr(d, PAD + 22 + chip_w, by + 36, chip_w, 44, 14, p["soft"])
    txt_c(d, PAD + 22 + chip_w * 1.5, by + 49, "Motor atau mobil",
          13, p["teal"], True)
    btn_w = (W - 2 * PAD - 32 - 12) / 3
    for i, label in enumerate(["Ikuti saya", "Hitung ulang",
                               "Selesai"]):
        x = PAD + 16 + i * (btn_w + 6)
        rr(d, x, by + 92, btn_w, 52, 16, (11, 107, 116))
        txt_c(d, x + btn_w / 2, by + 109, label, 12.5, WHITE, True)
    wrap_txt(d, W / 2, by + 150,
             "Peta dan rute dari OpenStreetMap.",
             11.5, p["muted"], W - 2 * PAD - 32, center=True)
    save(img, "qiblatku-preview-panduan-masjid-v230-320dp"
         + ("-gelap" if dark else "") + ".png")


if __name__ == "__main__":
    developer(LIGHT)
    developer(DARK, dark=True)
    guide(LIGHT)
    guide(DARK, dark=True)
