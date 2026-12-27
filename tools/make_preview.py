#!/usr/bin/env python3
"""Render pratinjau Beranda Qiblatku pada lebar 320dp (skala 2x = 640px).

Mockup setia-metrik dari layout aplikasi (bukan tangkapan layar perangkat):
margin 16dp, ikon Lucide digambar dari SVG sumber, ilustrasi kartu dari
assets/time-of-day/. Menghasilkan:
  assets/branding/qiblatku-preview-beranda-320dp.png  (varian pagi)
  assets/branding/qiblatku-preview-kartu-waktu.png    (pagi/siang/sore/malam)
"""
import math
import os
import re
import xml.etree.ElementTree as ET

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
if not os.path.isdir(os.path.join(ROOT, "assets")):
    ROOT = "/home/hatch/workspace/android-rust-qiblat"
S = 2
W = 320 * S
CREAM = (251, 243, 226); INK = (46, 42, 35); MUTED = (138, 127, 106)
TEAL = (14, 124, 134); DARK_GREEN = (31, 92, 70); GOLD = (242, 179, 61)
WHITE = (255, 255, 255); LIGHT_BLUE = (227, 241, 252)
BOLD = "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf"
REG = "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf"
MONO = "/usr/share/fonts/truetype/noto/NotoSansMono-Bold.ttf"

def font(path, dp_size):
    return ImageFont.truetype(path, int(dp_size * S))
def dp(v):
    return int(v * S)

def _arc_points(x1, y1, rx, ry, rot, large, sweep, x2, y2):
    if rx == 0 or ry == 0:
        return [(x2, y2)]
    phi = math.radians(rot % 360)
    cos_p, sin_p = math.cos(phi), math.sin(phi)
    dx, dy = (x1 - x2) / 2, (y1 - y2) / 2
    x1p = cos_p * dx + sin_p * dy
    y1p = -sin_p * dx + cos_p * dy
    lam = (x1p ** 2) / rx ** 2 + (y1p ** 2) / ry ** 2
    if lam > 1:
        rx *= math.sqrt(lam); ry *= math.sqrt(lam)
    num = rx ** 2 * ry ** 2 - rx ** 2 * y1p ** 2 - ry ** 2 * x1p ** 2
    den = rx ** 2 * y1p ** 2 + ry ** 2 * x1p ** 2
    co = math.sqrt(max(0.0, num / den)) if den else 0
    if large == sweep:
        co = -co
    cxp = co * rx * y1p / ry
    cyp = -co * ry * x1p / rx
    cx = cos_p * cxp - sin_p * cyp + (x1 + x2) / 2
    cy = sin_p * cxp + cos_p * cyp + (y1 + y2) / 2
    def angle(ux, uy, vx, vy):
        d = math.sqrt((ux ** 2 + uy ** 2) * (vx ** 2 + vy ** 2))
        a = math.acos(max(-1, min(1, (ux * vx + uy * vy) / d))) if d else 0
        return -a if ux * vy - uy * vx < 0 else a
    ux, uy = (x1p - cxp) / rx, (y1p - cyp) / ry
    vx, vy = (-x1p - cxp) / rx, (-y1p - cyp) / ry
    theta = angle(1, 0, ux, uy)
    delta = angle(ux, uy, vx, vy)
    if not sweep and delta > 0:
        delta -= 2 * math.pi
    if sweep and delta < 0:
        delta += 2 * math.pi
    steps = max(8, int(abs(delta) / (math.pi / 24)))
    pts = []
    for i in range(1, steps + 1):
        t = theta + delta * i / steps
        ex, ey = rx * math.cos(t), ry * math.sin(t)
        pts.append((cx + cos_p * ex - sin_p * ey, cy + sin_p * ex + cos_p * ey))
    return pts

def _flatten_path(d):
    tokens = re.findall(r"[MLHVCSQTAZmlhvcsqtaz]|-?\d*\.?\d+(?:e-?\d+)?", d)
    polylines, cur, start, cmd, i = [], None, None, None, 0
    prev_quad_control = None
    def nums(n):
        return [float(tokens[i + k]) for k in range(n)]
    while i < len(tokens):
        if re.match(r"[A-Za-z]", tokens[i]):
            cmd = tokens[i]; i += 1
            if cmd in "Zz":
                if cur and start:
                    cur.append(start)
                cur = None
                continue
        rel = cmd.islower(); c = cmd.upper()
        if c not in ("Q", "T"):
            prev_quad_control = None
        if c == "M":
            x, y = nums(2); i += 2
            if rel and cur:
                x += cur[-1][0]; y += cur[-1][1]
            cur = [(x, y)]; start = (x, y); polylines.append(cur)
            cmd = "l" if rel else "L"
        elif c == "L":
            x, y = nums(2); i += 2
            if rel:
                x += cur[-1][0]; y += cur[-1][1]
            cur.append((x, y))
        elif c == "H":
            (x,) = nums(1); i += 1
            if rel:
                x += cur[-1][0]
            cur.append((x, cur[-1][1]))
        elif c == "V":
            (y,) = nums(1); i += 1
            if rel:
                y += cur[-1][1]
            cur.append((cur[-1][0], y))
        elif c == "C":
            x1, y1, x2, y2, x, y = nums(6); i += 6
            px, py = cur[-1]
            if rel:
                x1 += px; y1 += py; x2 += px; y2 += py; x += px; y += py
            for k in range(1, 25):
                t = k / 24; mt = 1 - t
                cur.append((mt**3*px + 3*mt**2*t*x1 + 3*mt*t**2*x2 + t**3*x,
                            mt**3*py + 3*mt**2*t*y1 + 3*mt*t**2*y2 + t**3*y))
        elif c == "S":
            x2, y2, x, y = nums(4); i += 4
            px, py = cur[-1]
            if rel:
                x2 += px; y2 += py; x += px; y += py
            x1, y1 = px, py  # aproksimasi pratinjau: kontrol pertama = titik kini
            for k in range(1, 25):
                t = k / 24; mt = 1 - t
                cur.append((mt**3*px + 3*mt**2*t*x1 + 3*mt*t**2*x2 + t**3*x,
                            mt**3*py + 3*mt**2*t*y1 + 3*mt*t**2*y2 + t**3*y))
        elif c in ("Q", "T"):
            px, py = cur[-1]
            if c == "Q":
                x1, y1, x, y = nums(4); i += 4
                if rel:
                    x1 += px; y1 += py; x += px; y += py
            else:
                # T: titik kontrol adalah cermin kontrol kuadratik sebelumnya.
                x, y = nums(2); i += 2
                if rel:
                    x += px; y += py
                if prev_quad_control is None:
                    x1, y1 = px, py
                else:
                    x1 = 2 * px - prev_quad_control[0]
                    y1 = 2 * py - prev_quad_control[1]
            prev_quad_control = (x1, y1)
            for k in range(1, 25):
                t = k / 24; mt = 1 - t
                cur.append((mt**2*px + 2*mt*t*x1 + t**2*x,
                            mt**2*py + 2*mt*t*y1 + t**2*y))
        elif c == "A":
            rx, ry, rot, large, sweep, x, y = nums(7); i += 7
            px, py = cur[-1]
            if rel:
                x += px; y += py
            cur.extend(_arc_points(px, py, rx, ry, rot, large, sweep, x, y))
        else:
            raise ValueError(f"perintah path tidak didukung: {cmd}")
    return [p for p in polylines if len(p) > 1]

def draw_icon(draw, name, cx, cy, size_dp, color):
    path = os.path.join(ROOT, "assets", "icons", "lucide", name + ".svg")
    root = ET.parse(path).getroot()
    ns = "{http://www.w3.org/2000/svg}"
    scale = dp(size_dp) / 24.0
    ox, oy = cx - dp(size_dp) / 2, cy - dp(size_dp) / 2
    width = max(2, round(2 * scale))
    for el in root:
        tag = el.tag.replace(ns, ""); a = el.attrib; lines = []
        if tag == "path":
            lines = _flatten_path(a["d"])
        elif tag == "circle":
            cxv, cyv, r = float(a["cx"]), float(a["cy"]), float(a["r"])
            lines = [[(cxv + r * math.cos(t), cyv + r * math.sin(t))
                      for t in [k * math.pi / 24 for k in range(49)]]]
        elif tag == "line":
            lines = [[(float(a["x1"]), float(a["y1"])),
                      (float(a["x2"]), float(a["y2"]))]]
        elif tag == "rect":
            x, y = float(a.get("x", 0)), float(a.get("y", 0))
            w, h, rx = float(a["width"]), float(a["height"]), float(a.get("rx", 0))
            lines = [[(x+rx, y), (x+w-rx, y), (x+w, y+rx), (x+w, y+h-rx),
                      (x+w-rx, y+h), (x+rx, y+h), (x, y+h-rx), (x, y+rx), (x+rx, y)]]
        for line in lines:
            pts = [(ox + x * scale, oy + y * scale) for x, y in line]
            draw.line(pts, fill=color, width=width, joint="curve")
            for px, py in (pts[0], pts[-1]):
                r = width / 2
                draw.ellipse((px-r, py-r, px+r, py+r), fill=color)

def text_center(draw, cx, y, s, fnt, fill):
    w = draw.textlength(s, font=fnt)
    draw.text((cx - w / 2, y), s, font=fnt, fill=fill)

def draw_prayer_card(img, x, y, w_dp, period, countdown, label, times, next_idx):
    w = dp(w_dp); pad = dp(16); h = dp(238); radius = dp(26)
    art = Image.open(os.path.join(
        ROOT, "assets", "time-of-day", period + ".webp")).convert("RGB")
    scale = max(w / art.width, h / art.height)
    art = art.resize((int(art.width * scale) + 1, int(art.height * scale) + 1),
                     Image.LANCZOS)
    crop = art.crop((art.width - int(w), art.height - int(h), art.width, art.height))
    mask = Image.new("L", (int(w), int(h)), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, w, h), radius=radius, fill=255)
    img.paste(crop, (int(x), int(y)), mask)
    scrim = Image.new("RGBA", (int(w), int(h)), (0, 0, 0, 0))
    sd = ImageDraw.Draw(scrim)
    for i in range(int(w)):
        t = i / w
        alpha = int(191 * max(0.0, 1 - t / 0.85)) if t < 0.85 else 0
        sd.line([(i, 0), (i, h)], fill=(11, 53, 87, alpha))
    img.paste(scrim, (int(x), int(y)),
              Image.composite(scrim.split()[3], Image.new("L", scrim.size, 0), mask))
    d = ImageDraw.Draw(img, "RGBA")
    tx = x + pad; cy = y + pad
    draw_icon(d, "map-pin", tx + dp(9), cy + dp(10), 18, WHITE)
    d.text((tx + dp(26), cy), "Ciledug, Kota Tangerang (demo)",
           font=font(BOLD, 15), fill=WHITE)
    cy += dp(22)
    d.text((tx + dp(26), cy), "-6,2300, 106,7200",
           font=font(REG, 11.5), fill=LIGHT_BLUE)
    cy += dp(26)
    d.text((tx+2, cy+3), countdown, font=font(MONO, 36), fill=(0,0,0,110))
    d.text((tx, cy), countdown, font=font(MONO, 36), fill=WHITE)
    cy += dp(46)
    d.text((tx+1, cy+2), label, font=font(REG, 14), fill=(0,0,0,110))
    d.text((tx, cy), label, font=font(REG, 14), fill=LIGHT_BLUE)
    cy += dp(34)
    strip_x, strip_w, strip_h = x + pad, w - 2 * pad, dp(80)
    d.rounded_rectangle((strip_x, cy, strip_x + strip_w, cy + strip_h),
                        radius=dp(18), fill=(23, 73, 127, 217))
    icons = ["sunrise", "sun-medium", "cloud-sun", "sunset", "moon-star"]
    names = ["Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya"]
    inner_x, inner_w = strip_x + dp(5), strip_w - dp(10)
    cell_w = inner_w / 5
    for i in range(5):
        cx0 = inner_x + i * cell_w
        if i == next_idx:
            d.rounded_rectangle(
                (cx0 + dp(2), cy + dp(5), cx0 + cell_w - dp(2), cy + strip_h - dp(5)),
                radius=dp(14), fill=(46, 134, 201, 255), outline=WHITE, width=dp(2))
        ccx = cx0 + cell_w / 2
        draw_icon(d, icons[i], ccx, cy + dp(24), 20, WHITE)
        text_center(d, ccx, cy + dp(39), times[i], font(BOLD, 12.5), WHITE)
        text_center(d, ccx, cy + dp(55), names[i], font(REG, 10), LIGHT_BLUE)
    return h

def render_home(period="pagi"):
    img = Image.new("RGB", (W, dp(920)), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    pad = dp(16); y = dp(14)
    logo = Image.open(os.path.join(
        ROOT, "app/src/main/res/drawable-nodpi/qiblatku_logo.png")).convert("RGBA")
    logo = logo.resize((dp(48), dp(48)), Image.LANCZOS)
    img.paste(logo, (int(pad), int(y)), logo)
    d = ImageDraw.Draw(img, "RGBA")
    tx = pad + dp(58)
    d.text((tx, y + dp(1)), "Assalamu'alaikum", font=font(BOLD, 19), fill=INK)
    d.text((tx, y + dp(25)), "Minggu, 27 Des 2026 •",
           font=font(REG, 12), fill=MUTED)
    d.text((tx, y + dp(41)), "17 Rajab 1448 H",
           font=font(REG, 12), fill=MUTED)
    bell_x = W - pad - dp(44)
    d.rounded_rectangle((bell_x, y + dp(2), bell_x + dp(44), y + dp(46)),
                        radius=dp(16), fill=(247, 227, 184))
    draw_icon(d, "bell", bell_x + dp(22), y + dp(24), 22, INK)
    y += dp(62)
    d.rounded_rectangle((pad, y, W - pad, y + dp(52)), radius=dp(26),
                        fill=(241, 228, 200))
    seg_w = (W - 2 * pad - dp(16)) / 2
    d.rounded_rectangle((pad + dp(5), y + dp(5), pad + dp(5) + seg_w, y + dp(47)),
                        radius=dp(21), fill=WHITE)
    for i, (icon_name, label, color, bold) in enumerate([
            ("mosque", "Ibadah", INK, True), ("book-open", "Belajar", MUTED, False)]):
        cx = pad + dp(5) + i * (seg_w + dp(6)) + seg_w / 2
        fnt = font(BOLD if bold else REG, 15)
        tw = d.textlength(label, font=fnt)
        draw_icon(d, icon_name, cx - (dp(28) + tw) / 2 + dp(10), y + dp(26), 20, color)
        d.text((cx - (dp(28) + tw) / 2 + dp(28), y + dp(16)), label,
               font=fnt, fill=color)
    y += dp(66)
    card_h = draw_prayer_card(
        img, pad, y, 320 - 32, period, "05:34:12",
        "menuju Dzuhur pukul 11:57",
        ["04:16", "11:57", "15:23", "18:10", "19:27"], next_idx=1)
    d = ImageDraw.Draw(img, "RGBA")
    y += card_h + dp(12)
    d.rounded_rectangle((pad, y, W - pad, y + dp(64)), radius=dp(22),
                        fill=DARK_GREEN)
    draw_icon(d, "navigation", pad + dp(16 + 12), y + dp(32), 24, WHITE)
    d.text((pad + dp(52), y + dp(12)), "Arah Kiblat 295°",
           font=font(BOLD, 16), fill=WHITE)
    d.text((pad + dp(52), y + dp(36)), "7.909 km ke Ka'bah",
           font=font(REG, 12.5), fill=(207, 232, 216))
    draw_icon(d, "chevron-right", W - pad - dp(16 + 11), y + dp(32), 22, WHITE)
    y += dp(84)
    d.text((pad, y), "Menu", font=font(BOLD, 17), fill=INK)
    y += dp(34)
    tiles = [("compass", "Kiblat", (53, 167, 201)),
             ("mosque", "Jadwal", (91, 127, 212)),
             ("map-pin", "Lokasi", (240, 138, 60)),
             ("hand-heart", "Do'a", (88, 179, 104)),
             ("orbit", "Dzikir", (233, 185, 73)),
             ("list-checks", "Tracker", (155, 126, 222)),
             ("notebook-pen", "Catatan", (239, 125, 84)),
             ("info", "Tentang", (229, 107, 159))]
    col_w = (W - 2 * pad) / 4
    for i, (icon_name, label, color) in enumerate(tiles):
        cx = pad + (i % 4) * col_w + col_w / 2
        ty = y + (i // 4) * dp(94)
        d.rounded_rectangle((cx - dp(28), ty, cx + dp(28), ty + dp(56)),
                            radius=dp(18), fill=color)
        draw_icon(d, icon_name, cx, ty + dp(28), 28, WHITE)
        text_center(d, cx, ty + dp(62), label, font(REG, 12.5), INK)
    y += dp(188 + 16)
    infos = [("mosque", "Kemenag", "Subuh 20° • Isya 18°", (247, 227, 184)),
             ("wifi-off", "Offline", "Dihitung di Rust", (227, 217, 247)),
             ("map-pin", "Demo", "Ciledug, Kota Tangerang", (214, 240, 220))]
    card_w = (W - 2 * pad - dp(16)) / 3
    for i, (icon_name, title, sub, color) in enumerate(infos):
        x = pad + i * (card_w + dp(8))
        d.rounded_rectangle((x, y, x + card_w, y + dp(86)), radius=dp(18), fill=color)
        draw_icon(d, icon_name, x + dp(21), y + dp(21), 20, INK)
        d.text((x + dp(11), y + dp(37)), title, font=font(BOLD, 13), fill=INK)
        words, lines, line = sub.split(), [], ""
        for word in words:
            trial = (line + " " + word).strip()
            if d.textlength(trial, font=font(REG, 11)) <= card_w - dp(22):
                line = trial
            else:
                lines.append(line); line = word
        lines.append(line)
        for j, ln in enumerate(lines[:2]):
            d.text((x + dp(11), y + dp(55 + j * 14)), ln,
                   font=font(REG, 11), fill=MUTED)
    y += dp(86 + 28)
    nav_y = y
    d.rounded_rectangle((pad, nav_y, W - pad, nav_y + dp(72)), radius=dp(26),
                        fill=DARK_GREEN)
    nav = [("house", "Beranda"), ("mosque", "Jadwal"),
           ("compass", "Kiblat"), ("settings", "Atur")]
    item_w = (W - 2 * pad - dp(12)) / 4
    for i, (icon_name, label) in enumerate(nav):
        x = pad + dp(6) + i * item_w
        cx = x + item_w / 2
        selected = i == 0
        if selected:
            d.rounded_rectangle((x + dp(3), nav_y + dp(6), x + item_w - dp(3),
                                 nav_y + dp(66)), radius=dp(20), fill=GOLD)
        color = INK if selected else WHITE
        draw_icon(d, icon_name, cx, nav_y + dp(24), 22, color)
        text_center(d, cx, nav_y + dp(38), label,
                    font(BOLD if selected else REG, 12), color)
    img = img.crop((0, 0, W, int(nav_y + dp(88))))
    out = os.path.join(ROOT, "assets", "branding",
                       "qiblatku-preview-beranda-320dp.png")
    img.save(out)
    print("pratinjau beranda 320dp:", out, img.size)
    return out

def render_cards():
    variants = [
        ("pagi", "Pagi — Subuh s.d. Dzuhur", "03:13:07",
         "menuju Dzuhur pukul 11:57", 1),
        ("siang", "Siang — Dzuhur s.d. Ashar", "02:41:55",
         "menuju Ashar pukul 15:23", 2),
        ("sore", "Sore — Ashar s.d. Maghrib", "01:18:20",
         "menuju Maghrib pukul 18:10", 3),
        ("malam", "Malam — Maghrib s.d. Subuh", "07:52:41",
         "menuju Subuh pukul 04:16 (besok)", 0),
    ]
    times = ["04:16", "11:57", "15:23", "18:10", "19:27"]
    pad = dp(16); label_h = dp(30); card_h = dp(238)
    img = Image.new("RGB", (W, int(pad + 4 * (label_h + card_h + dp(14)))), CREAM)
    d = ImageDraw.Draw(img, "RGBA")
    y = pad
    for period, title, countdown, label, next_idx in variants:
        d.text((pad, y), title, font=font(BOLD, 15), fill=INK)
        y += label_h
        draw_prayer_card(img, pad, y, 320 - 32, period, countdown, label,
                         times, next_idx)
        d = ImageDraw.Draw(img, "RGBA")
        y += card_h + dp(14)
    out = os.path.join(ROOT, "assets", "branding",
                       "qiblatku-preview-kartu-waktu.png")
    img.save(out)
    print("pratinjau kartu waktu:", out, img.size)
    return out

if __name__ == "__main__":
    render_home("pagi")
    render_cards()
