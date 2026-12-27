#!/usr/bin/env python3
"""Konversi ikon SVG Lucide (assets/icons/lucide/*.svg) menjadi
Android vector drawable (app/src/main/res/drawable/ic_*.xml).

Lucide: https://lucide.dev — lisensi ISC (sebagian ikon turunan Feather: MIT).
Lihat CREDITS.md. Jalankan ulang bila menambah ikon:
    python3 tools/convert_lucide_icons.py
"""
import os
import re
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC_DIR = os.path.join(ROOT, "assets", "icons", "lucide")
OUT_DIR = os.path.join(ROOT, "app", "src", "main", "res", "drawable")

# nama berkas SVG Lucide -> nama drawable Android
ICONS = {
    "house": "ic_home",
    "mosque": "ic_mosque",
    "compass": "ic_compass",
    "settings": "ic_settings",
    "bell": "ic_bell",
    "book-open": "ic_book",
    "map-pin": "ic_map_pin",
    "sunrise": "ic_sunrise",
    "sun": "ic_sun",
    "sun-medium": "ic_sun_medium",
    "cloud-sun": "ic_cloud_sun",
    "sunset": "ic_sunset",
    "moon-star": "ic_moon_star",
    "moon": "ic_moon",
    "hand-heart": "ic_doa",
    "orbit": "ic_dzikir",
    "list-checks": "ic_tracker",
    "notebook-pen": "ic_notes",
    "info": "ic_info",
    "mic": "ic_mic",
    "play": "ic_play",
    "square": "ic_stop",
    "flask-conical": "ic_flask",
    "locate-fixed": "ic_locate",
    "pencil": "ic_edit",
    "rotate-ccw": "ic_reset",
    "wifi-off": "ic_offline",
    "navigation": "ic_navigation",
    "check": "ic_check",
    "x": "ic_close",
    "calendar-days": "ic_calendar",
    "clock": "ic_clock",
    "alarm-clock": "ic_alarm",
    "volume-2": "ic_volume",
    "file-music": "ic_file_audio",
    "chevron-right": "ic_chevron_right",
    "battery-medium": "ic_battery",
    "shield-check": "ic_shield",
    "timer": "ic_timer",
    "chevron-left": "ic_chevron_left",
    "flame": "ic_flame",
    "users": "ic_users",
    "bell-ring": "ic_bell_ring",
    "vibrate": "ic_vibrate",
    "search": "ic_search",
    "star": "ic_star",
    "plus": "ic_plus",
    "trash-2": "ic_trash",
    "pin": "ic_pin",
    "share-2": "ic_share",
    "minus": "ic_minus",
    "history": "ic_history",
    # v1.1/v1.2: bantuan dan pemutar murottal
    "pause": "ic_pause",
    "skip-forward": "ic_skip_forward",
    "skip-back": "ic_skip_back",
    "repeat": "ic_repeat",
    "download": "ic_download",
    "headphones": "ic_headphones",
    "circle-help": "ic_help",
    "wifi": "ic_wifi",
    "gauge": "ic_gauge",
    "list-music": "ic_list_music",
}

NS = "{http://www.w3.org/2000/svg}"


def fmt(v):
    v = float(v)
    return str(int(v)) if v == int(v) else f"{v:.3f}".rstrip("0")


def circle_path(cx, cy, r):
    cx, cy, r = float(cx), float(cy), float(r)
    return (
        f"M{fmt(cx - r)},{fmt(cy)} "
        f"a{fmt(r)},{fmt(r)} 0 1,0 {fmt(2 * r)},0 "
        f"a{fmt(r)},{fmt(r)} 0 1,0 {fmt(-2 * r)},0"
    )


def rect_path(x, y, w, h, rx):
    x, y, w, h = float(x), float(y), float(w), float(h)
    rx = float(rx or 0)
    if rx <= 0:
        return f"M{fmt(x)},{fmt(y)} h{fmt(w)} v{fmt(h)} h{fmt(-w)} Z"
    return (
        f"M{fmt(x + rx)},{fmt(y)} h{fmt(w - 2 * rx)} "
        f"a{fmt(rx)},{fmt(rx)} 0 0 1 {fmt(rx)},{fmt(rx)} v{fmt(h - 2 * rx)} "
        f"a{fmt(rx)},{fmt(rx)} 0 0 1 {fmt(-rx)},{fmt(rx)} h{fmt(-(w - 2 * rx))} "
        f"a{fmt(rx)},{fmt(rx)} 0 0 1 {fmt(-rx)},{fmt(-rx)} v{fmt(-(h - 2 * rx))} "
        f"a{fmt(rx)},{fmt(rx)} 0 0 1 {fmt(rx)},{fmt(-rx)} Z"
    )


def element_path(el):
    tag = el.tag.replace(NS, "")
    a = el.attrib
    if tag == "path":
        return a["d"]
    if tag == "circle":
        return circle_path(a["cx"], a["cy"], a["r"])
    if tag == "line":
        return f"M{fmt(a['x1'])},{fmt(a['y1'])} L{fmt(a['x2'])},{fmt(a['y2'])}"
    if tag in ("polyline", "polygon"):
        pts = re.findall(r"-?[\d.]+", a["points"])
        pairs = list(zip(pts[::2], pts[1::2]))
        d = "M" + " L".join(f"{fmt(x)},{fmt(y)}" for x, y in pairs)
        return d + (" Z" if tag == "polygon" else "")
    if tag == "rect":
        return rect_path(a.get("x", 0), a.get("y", 0), a["width"], a["height"], a.get("rx", 0))
    raise ValueError(f"elemen SVG tidak didukung: {tag}")


def convert(svg_name, drawable_name):
    src = os.path.join(SRC_DIR, svg_name + ".svg")
    tree = ET.parse(src)
    paths = [element_path(el) for el in tree.getroot()]
    body = "\n".join(
        f'''    <path
        android:pathData="{d}"
        android:strokeColor="#FF000000"
        android:strokeWidth="2"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:fillColor="#00000000" />'''
        for d in paths
    )
    xml = f'''<?xml version="1.0" encoding="utf-8"?>
<!-- Ikon Lucide "{svg_name}" (https://lucide.dev), lisensi ISC.
     Dikonversi dari assets/icons/lucide/{svg_name}.svg oleh
     tools/convert_lucide_icons.py. Warna diatur lewat tint saat dipakai. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
{body}
</vector>
'''
    out = os.path.join(OUT_DIR, drawable_name + ".xml")
    with open(out, "w", encoding="utf-8") as f:
        f.write(xml)
    return out


def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    for svg_name, drawable_name in sorted(ICONS.items()):
        print(convert(svg_name, drawable_name))


if __name__ == "__main__":
    main()
