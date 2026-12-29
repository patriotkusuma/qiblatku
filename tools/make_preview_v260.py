#!/usr/bin/env python3
"""Pratinjau v2.6.0 pada 320dp terang/gelap: Cari Ayat (hasil
surah:ayat + potongan), Mushaf per halaman (halaman 1, basmalah
bukan ayat), dan Tafsir Jalalayn (unduh per surah + isi tafsir).
Mockup setia-metrik, bukan tangkapan layar."""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp, draw_icon  # noqa: E402
from make_preview_v02 import rr, txt, txt_c  # noqa: E402
from make_preview_v101 import DARK, LIGHT, arabic, header, save  # noqa: E402
from PIL import Image, ImageDraw  # noqa: E402

W, PAD, WHITE = 320, 16, (255, 255, 255)
SOFT_ON_GREEN = (207, 232, 216)


def tombol_dua(d, p, y, kiri, kanan):
    bw = (W - 2 * PAD - 8) / 2
    for i, (icon, label) in enumerate([kiri, kanan]):
        x = PAD + i * (bw + 8)
        rr(d, x, y, bw, 52, 16, p["teal_bg"])
        draw_icon(d, icon, dp(x + 20), dp(y + 26), 18, WHITE)
        txt_c(d, x + bw / 2 + 12, y + 17, label, 12, WHITE, True)


def cari(p):
    img = Image.new("RGB", (dp(W), dp(900)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Cari Ayat")
    for i, line in enumerate([
            "Cari kata di arti Bahasa Indonesia atau",
            "teks Arab. Teks Arab boleh tanpa harakat.",
            "Pencarian berjalan di HP ini saja, tanpa",
            "internet."]):
        txt(d, PAD + 54, 66 + i * 17, line, 12.5, p["muted"])
    # Kotak pencarian
    y = 146
    rr(d, PAD, y, W - 2 * PAD, 50, 16, p["card"])
    draw_icon(d, "search", dp(PAD + 24), dp(y + 25), 20, p["muted"])
    txt(d, PAD + 44, y + 15, "bertakwa", 15, p["ink"])
    y += 66
    txt(d, PAD, y, "Ditemukan 12 ayat.", 12.5, p["muted"], True)
    y += 26
    hasil = [
        ("Al-Baqarah 2:2", "Arti",
         "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى",
         ["Kitab (Al Quran) ini tidak ada keraguan",
          "padanya; petunjuk bagi mereka yang",
          "bertakwa,"]),
        ("Al-Baqarah 2:177", "Arti",
         "لَّيْسَ ٱلْبِرَّ أَن تُوَلُّوا۟ وُجُوهَكُمْ",
         ["... dan orang-orang yang sabar dalam",
          "kesempitan, penderitaan dan dalam",
          "peperangan. Mereka itulah orang yang",
          "benar (imannya); dan mereka itulah",
          "orang-orang yang bertakwa."]),
        ("Ali 'Imran 3:102", "Arti",
         "يَٰٓأَيُّهَا ٱلَّذِينَ ءَامَنُوا۟ ٱتَّقُوا۟ ٱللَّهَ",
         ["Hai orang-orang yang beriman,",
          "bertakwalah kepada Allah sebenar-benar",
          "takwa kepada-Nya; dan janganlah",
          "sekali-kali kamu mati melainkan dalam",
          "keadaan beragama Islam."]),
    ]
    for judul, badge, arab, arti in hasil:
        tinggi = 96 + len(arti) * 19
        rr(d, PAD, y, W - 2 * PAD, tinggi, 18, p["card"])
        txt(d, PAD + 16, y + 12, judul, 14.5, p["teal"], True)
        txt(d, W - PAD - 44, y + 14, badge, 11.5, p["muted"], True)
        arabic(d, 0, y + 36, arab, 20, p["ink"], anchor_center=False)
        for i, line in enumerate(arti):
            txt(d, PAD + 16, y + 82 + i * 19, line, 13, p["ink"])
        y += tinggi + 10
    return img


def mushaf(p):
    img = Image.new("RGB", (dp(W), dp(1100)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Mushaf")
    for i, line in enumerate([
            "Baca per halaman seperti mushaf cetak",
            "Madinah, 604 halaman. Ketuk ayat untuk",
            "membukanya di layar baca biasa."]):
        txt(d, PAD + 54, 66 + i * 17, line, 12.5, p["muted"])
    y = 128
    rr(d, PAD, y, W - 2 * PAD, 74, 20, p["dark_green"])
    txt(d, PAD + 16, y + 12, "Halaman 1 dari 604", 17, WHITE, True)
    txt(d, PAD + 16, y + 38, "Juz 1 • Al-Fatihah ayat 1 sampai",
        12, SOFT_ON_GREEN)
    txt(d, PAD + 16, y + 55, "Al-Fatihah ayat 7", 12, SOFT_ON_GREEN)
    txt_c(d, W - PAD - 24, y + 22, "1", 22, WHITE, True)
    y += 86
    tombol_dua(d, p, y, ("search", "Lompat halaman"),
               ("list-music", "Lompat juz"))
    y += 66
    # Kartu halaman: Al-Fatihah utuh, basmalah ayat 1
    rr(d, PAD, y, W - 2 * PAD, 610, 22, p["card"])
    arabic(d, W / 2, y + 12, "الفاتحة", 22, p["teal"])
    txt_c(d, W / 2, y + 58, "Surah Al-Fatihah • 7 ayat", 11.5,
          p["muted"], True)
    ayat = [
        (1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"),
        (2, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ"),
        (3, "ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"),
        (4, "مَٰلِكِ يَوْمِ ٱلدِّينِ"),
        (5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ"),
        (6, "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ"),
    ]
    ay = y + 82
    for nomor, teks in ayat:
        arabic(d, 0, ay, teks, 24, p["ink"], anchor_center=False)
        txt_c(d, W / 2, ay + 52, f"1:{nomor}", 11.5, p["teal"], True)
        ay += 78
    arabic(d, 0, ay, "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ",
           24, p["ink"], anchor_center=False)
    txt_c(d, W / 2, ay + 52, "1:7 (ayat terakhir halaman ini)",
          11.5, p["teal"], True)
    y += 624
    tombol_dua(d, p, y, ("chevron-left", "Sebelumnya"),
               ("chevron-right", "Berikutnya"))
    y += 64
    txt(d, PAD, y, "Nomor halaman dan juz mengikuti mushaf",
        12, p["muted"])
    txt(d, PAD, y + 17, "Madinah. Terakhir dibaca ikut berpindah",
        12, p["muted"])
    txt(d, PAD, y + 34, "mengikuti halaman yang dibuka.",
        12, p["muted"])
    return img


def tafsir(p):
    img = Image.new("RGB", (dp(W), dp(980)), p["bg"])
    d = ImageDraw.Draw(img, "RGBA")
    header(d, p, "Tafsir")
    for i, line in enumerate([
            "Tafsir Jalalayn Bahasa Indonesia,",
            "penjelasan ringkas per ayat karya Imam",
            "Jalaluddin al-Mahalli dan Imam",
            "Jalaluddin as-Suyuti."]):
        txt(d, PAD + 54, 66 + i * 17, line, 12.5, p["muted"])
    y = 146
    tombol_dua(d, p, y, ("chevron-left", "Surah sebelum"),
               ("chevron-right", "Surah berikut"))
    y += 64
    rr(d, PAD, y, W - 2 * PAD, 52, 16, p["card"])
    draw_icon(d, "list-music", dp(W // 2 - 104), dp(y + 26), 20,
              p["teal"])
    txt_c(d, W / 2 + 12, y + 16, "Pilih surah: Al-Fatihah (1)",
          14, p["teal"], True)
    y += 66
    txt(d, PAD, y, "Tafsir Al-Fatihah sudah tersimpan di HP",
        12.5, p["muted"], True)
    txt(d, PAD, y + 17, "ini (3,5 KB). Bisa dibaca tanpa internet.",
        12.5, p["muted"], True)
    y += 48
    # Kartu tafsir ayat 2 terpilih
    rr(d, PAD, y, W - 2 * PAD, 330, 20, p["sel"])
    txt(d, PAD + 18, y + 14, "Al-Fatihah 1:2", 13, p["teal"], True)
    arabic(d, 0, y + 38, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
           24, p["ink"], anchor_center=False)
    txt(d, PAD + 18, y + 92, "Segala puji bagi Allah, Tuhan",
        13, p["muted"])
    txt(d, PAD + 18, y + 111, "semesta alam.", 13, p["muted"])
    txt(d, PAD + 18, y + 140, "Tafsirnya", 12.5, p["teal"], True)
    for i, line in enumerate([
            "(Segala puji bagi Allah) Lafal ayat ini",
            "merupakan kalimat berita, dimaksud",
            "sebagai ungkapan pujian kepada Allah",
            "berikut pengertian yang terkandung di",
            "dalamnya, yaitu bahwa Allah Taala adalah",
            "yang memiliki semua pujian yang",
            "diungkapkan oleh semua hamba-Nya."]):
        txt(d, PAD + 18, y + 162 + i * 21, line, 14, p["ink"])
    txt(d, PAD + 18, y + 312,
        "Ketuk untuk membuka ayat ini di layar baca",
        11.5, p["muted"])
    y += 346
    # Kartu unduh surah lain sebagai contoh keadaan belum unduh
    rr(d, PAD, y, W - 2 * PAD, 168, 22, p["card"])
    draw_icon(d, "download", dp(PAD + 26), dp(y + 28), 20, p["teal"])
    txt(d, PAD + 44, y + 18, "Tafsir Yasin belum diunduh", 15,
        p["ink"], True)
    for i, line in enumerate([
            "Unduh sekali sebesar 43 KB untuk 83 ayat",
            "surah ini. Sesudah itu tafsirnya bisa",
            "dibaca tanpa internet dan dapat dihapus",
            "kapan saja. Unduhan memakai kuota",
            "internet."]):
        txt(d, PAD + 18, y + 48 + i * 18, line, 13, p["ink"])
    y += 182
    rr(d, PAD, y, W - 2 * PAD, 52, 16, p["teal_bg"])
    draw_icon(d, "download", dp(W // 2 - 118), dp(y + 26), 20, WHITE)
    txt_c(d, W / 2 + 12, y + 16, "Unduh tafsir Yasin (43 KB)",
          14, WHITE, True)
    y += 66
    for i, line in enumerate([
            "Sumber teks: Tanzil (tanzil.net), Tafsir",
            "Jalalayn Bahasa Indonesia. Ketentuan",
            "sumbernya: hanya untuk penggunaan",
            "non-komersial; Qiblatku gratis tanpa",
            "iklan dan pembayaran."]):
        txt(d, PAD, y + i * 18, line, 12, p["muted"])
    return img


if __name__ == "__main__":
    save(cari(LIGHT), "qiblatku-preview-cari-ayat-v260-320dp.png")
    save(cari(DARK), "qiblatku-preview-cari-ayat-v260-320dp-gelap.png")
    save(mushaf(LIGHT), "qiblatku-preview-mushaf-v260-320dp.png")
    save(mushaf(DARK), "qiblatku-preview-mushaf-v260-320dp-gelap.png")
    save(tafsir(LIGHT), "qiblatku-preview-tafsir-v260-320dp.png")
    save(tafsir(DARK), "qiblatku-preview-tafsir-v260-320dp-gelap.png")
    print("ok")
