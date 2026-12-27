#!/usr/bin/env python3
"""Pratinjau v1.4.1 320dp: masjid berisi hasil + tombol ayat aktif."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import WHITE, dp  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, header, save  # noqa: E402
from make_preview_v14 import masjid  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD = 320, 16


def icon_btn(d, x, y, bg, kind, fg):
    rr(d, x, y, 44, 44, 14, bg)
    cx, cy = x + 22, y + 22
    if kind == "play":
        d.polygon([(dp(cx - 6), dp(cy - 9)), (dp(cx - 6), dp(cy + 9)),
                   (dp(cx + 9), dp(cy))], fill=fg)
    elif kind == "pause":
        d.rectangle([dp(cx - 8), dp(cy - 9), dp(cx - 2), dp(cy + 9)],
                    fill=fg)
        d.rectangle([dp(cx + 2), dp(cy - 9), dp(cx + 8), dp(cy + 9)],
                    fill=fg)
    else:  # stop
        d.rectangle([dp(cx - 8), dp(cy - 8), dp(cx + 8), dp(cy + 8)],
                    fill=fg)


def ayah(p, dark):
    img = Image.new("RGB", (dp(W), dp(760)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Ali 'Imran")
    txt(d, PAD + 56, 58, "Surah ke-3 - 200 ayat", 12.5, p["muted"])
    y = 104
    # Ayat 19: tombol putar biasa.
    rr(d, PAD, y, W - 2 * PAD, 150, 20, p["card"])
    txt(d, PAD + 16, y + 16, "3:19", 12.5, p["teal"], True)
    icon_btn(d, W - PAD - 44, y + 12, p["teal_bg"], "play", WHITE)
    txt(d, PAD + 16, y + 62, "Sesungguhnya agama di sisi Allah",
        13.5, p["ink"])
    txt(d, PAD + 16, y + 86, "adalah Islam...", 13.5, p["ink"])
    txt(d, PAD + 16, y + 116, "Ketuk putar untuk mendengar ayat ini.",
        12, p["muted"])
    y += 166
    # Ayat 20 sedang diputar: sorot, tombol jeda + berhenti.
    rr(d, PAD, y, W - 2 * PAD, 190, 20, p["bidh"])
    txt(d, PAD + 16, y + 16, "3:20 - Sedang dibaca", 12.5,
        p["teal"], True)
    icon_btn(d, W - PAD - 44, y + 12,
             (253, 232, 232) if not dark else (74, 36, 36),
             "stop", (179, 38, 30) if not dark else (255, 180, 171))
    icon_btn(d, W - PAD - 44 - 52, y + 12, (11, 107, 116),
             "pause", WHITE)
    txt(d, PAD + 16, y + 66, "Jika mereka membantahmu, katakanlah:",
        13.5, p["ink"])
    txt(d, PAD + 16, y + 90, "\"Aku berserah diri kepada Allah...\"",
        13.5, p["ink"])
    txt(d, PAD + 16, y + 126,
        "Tombol ayat berubah: jeda dan berhenti", 12.5, p["muted"])
    txt(d, PAD + 16, y + 148, "langsung dari ayat ini.", 12.5,
        p["muted"])
    y += 206
    # Ayat 21: kembali tombol putar.
    rr(d, PAD, y, W - 2 * PAD, 150, 20, p["card"])
    txt(d, PAD + 16, y + 16, "3:21", 12.5, p["teal"], True)
    icon_btn(d, W - PAD - 44, y + 12, p["teal_bg"], "play", WHITE)
    txt(d, PAD + 16, y + 62, "Sesungguhnya orang-orang yang",
        13.5, p["ink"])
    txt(d, PAD + 16, y + 86, "mengingkari ayat-ayat Allah...",
        13.5, p["ink"])
    txt(d, PAD + 16, y + 116, "Layar mengikuti ayat yang dibaca.",
        12, p["muted"])
    return img


if __name__ == "__main__":
    save(masjid(LIGHT, False), "qiblatku-preview-masjid-v141-320dp.png")
    save(masjid(DARK, True),
         "qiblatku-preview-masjid-v141-320dp-gelap.png")
    save(ayah(LIGHT, False), "qiblatku-preview-ayat-v141-320dp.png")
    save(ayah(DARK, True), "qiblatku-preview-ayat-v141-320dp-gelap.png")
    print("pratinjau v1.4.1 selesai")
