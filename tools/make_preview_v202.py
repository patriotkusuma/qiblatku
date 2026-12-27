#!/usr/bin/env python3
"""Pratinjau v2.0.2: Pengaturan berkelompok 320dp terang/gelap."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_preview import dp
from make_preview_v02 import rr, txt, txt_c
from make_preview_v101 import DARK, LIGHT, save
from PIL import Image, ImageDraw
W, PAD = 320, 16
ROWS=[("Adzan dan pengingat","Muadzin, pengingat, iqamah","Aktif"),
("Lokasi dan jadwal","Tempat dan cara hitung jadwal","Ciledug"),
("Tampilan dan bahasa","Tema, huruf, bahasa, widget","Sistem"),
("Data dan cadangan","Simpan dan pulihkan data","Di HP ini"),
("Bantuan dan tentang","Panduan dan tentang aplikasi","v2.0.2")]
def hub(p):
    img=Image.new("RGB",(dp(W),dp(640)),p["bg"]); d=ImageDraw.Draw(img,"RGBA")
    txt(d,PAD,18,"Pengaturan",22,p["ink"],True)
    txt(d,PAD,48,"Pilih yang mau diatur",13,p["muted"])
    rr(d,PAD,78,W-2*PAD,52,16,p["card"])
    txt(d,PAD+16,94,"Cari pengaturan, misalnya adzan",13,p["muted"])
    y=146
    for t,desc,val in ROWS:
        rr(d,PAD,y,W-2*PAD,72,20,p["card"])
        d.ellipse([dp(PAD+14),dp(y+12),dp(PAD+62),dp(y+60)],fill=p["seg"])
        txt_c(d,PAD+38,y+28,"•",20,p["teal"],True)
        txt(d,PAD+76,y+14,t,14.5,p["ink"],True)
        txt(d,PAD+76,y+38,desc,11.5,p["muted"])
        txt(d,W-PAD-72,y+28,val,10.5,p["teal"],True)
        txt(d,W-PAD-22,y+24,"›",18,p["muted"],True)
        y+=82
    txt(d,PAD,y+2,"Muadzin sekarang: Aaqib Azeez",12,p["muted"])
    return img
def adhan(p):
    img=Image.new("RGB",(dp(W),dp(640)),p["bg"]); d=ImageDraw.Draw(img,"RGBA")
    rr(d,PAD,16,128,48,16,p["card"]); txt(d,PAD+14,30,"‹  Pengaturan",14,p["teal"],True)
    txt(d,PAD,80,"Adzan dan pengingat",21,p["ink"],True)
    txt(d,PAD,108,"Atur bunyi adzan, pengingat, dan iqamah",12,p["muted"])
    rr(d,PAD,140,W-2*PAD,220,22,p["card"])
    txt(d,PAD+16,156,"Adzan otomatis",16,p["ink"],True)
    txt(d,PAD+16,182,"Berbunyi sendiri saat waktu sholat,",12,p["muted"])
    txt(d,PAD+16,200,"meskipun aplikasi ditutup.",12,p["muted"])
    y=232
    for name in ["Aktifkan adzan otomatis","Adzan Subuh","Adzan Dzuhur"]:
        txt(d,PAD+16,y,name,14,p["ink"])
        rr(d,W-PAD-58,y-4,42,24,12,p["teal"])
        d.ellipse([dp(W-PAD-36),dp(y-1),dp(W-PAD-19),dp(y+16)],fill=(255,255,255))
        y+=42
    rr(d,PAD,376,W-2*PAD,120,22,p["card"])
    txt(d,PAD+16,392,"Uji dan izin",16,p["ink"],True)
    rr(d,PAD+16,424,W-2*PAD-32,52,16,p["teal"])
    txt_c(d,W//2,440,"Uji adzan 1 menit lagi",14,(255,255,255),True)
    return img
save(hub(LIGHT),"qiblatku-preview-pengaturan-v202-320dp.png")
save(hub(DARK),"qiblatku-preview-pengaturan-v202-320dp-gelap.png")
save(adhan(LIGHT),"qiblatku-preview-pengaturan-adzan-v202-320dp.png")
save(adhan(DARK),"qiblatku-preview-pengaturan-adzan-v202-320dp-gelap.png")
print("ok")
