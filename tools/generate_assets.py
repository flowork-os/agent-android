#!/usr/bin/env python3
import os
import math
from PIL import Image, ImageDraw, ImageFont

ASSETS_DIR = "/home/awenkaudico/Downloads/flowos-mobile/src/companion/assets"
RES_DIR = "/home/awenkaudico/Downloads/flowos-mobile/src/companion/res"
THEME_DIR = "/home/awenkaudico/Downloads/flowos-mobile/build/theme"

os.makedirs(ASSETS_DIR, exist_ok=True)
os.makedirs(THEME_DIR, exist_ok=True)
os.makedirs(f"{RES_DIR}/drawable", exist_ok=True)
os.makedirs(f"{RES_DIR}/mipmap-xxxhdpi", exist_ok=True)

# 1. GENERATE FLOWORK SOVEREIGN MOBILE WALLPAPER (1080 x 2400)
W, H = 1080, 2400
wall = Image.new("RGBA", (W, H), (7, 8, 12, 255))
draw = ImageDraw.Draw(wall)

# Subtle matrix cyber grid
for y in range(0, H, 60):
    alpha = 15 if y % 120 == 0 else 8
    draw.line([(0, y), (W, y)], fill=(0, 255, 102, alpha), width=1)
for x in range(0, W, 60):
    alpha = 15 if x % 120 == 0 else 8
    draw.line([(x, 0), (x, H)], fill=(0, 255, 102, alpha), width=1)

# Center cybernetic ring / portal
cx, cy = W // 2, H // 2 - 100
for r in [220, 200, 160, 120]:
    draw.ellipse([cx - r, cy - r, cx + r, cy + r], outline=(0, 255, 102, 40), width=2)

# Central Flowork Diamond
diamond_size = 90
d_pts = [
    (cx, cy - diamond_size),
    (cx + diamond_size, cy),
    (cx, cy + diamond_size),
    (cx - diamond_size, cy)
]
draw.polygon(d_pts, outline=(0, 255, 102, 220), fill=(0, 255, 102, 40), width=4)

inner_diamond = 50
d_inner = [
    (cx, cy - inner_diamond),
    (cx + inner_diamond, cy),
    (cx, cy + inner_diamond),
    (cx - inner_diamond, cy)
]
draw.polygon(d_inner, outline=(0, 255, 102, 255), fill=(0, 255, 102, 160), width=3)

# HUD brackets & accents
bracket_offset = 320
draw.line([(cx - bracket_offset, cy - 80), (cx - bracket_offset, cy + 80)], fill=(0, 255, 102, 180), width=3)
draw.line([(cx - bracket_offset, cy - 80), (cx - bracket_offset + 30, cy - 80)], fill=(0, 255, 102, 180), width=3)
draw.line([(cx - bracket_offset, cy + 80), (cx - bracket_offset + 30, cy + 80)], fill=(0, 255, 102, 180), width=3)

draw.line([(cx + bracket_offset, cy - 80), (cx + bracket_offset, cy + 80)], fill=(0, 255, 102, 180), width=3)
draw.line([(cx + bracket_offset, cy - 80), (cx + bracket_offset - 30, cy - 80)], fill=(0, 255, 102, 180), width=3)
draw.line([(cx + bracket_offset, cy + 80), (cx + bracket_offset - 30, cy + 80)], fill=(0, 255, 102, 180), width=3)

# Save wallpaper
wall_path = f"{THEME_DIR}/flowos_wallpaper.png"
wall.save(wall_path, "PNG")
print(f"Generated wallpaper at: {wall_path}")

# 2. GENERATE MR. FLOW LAUNCHER ICON (512x512)
IW, IH = 512, 512
icon = Image.new("RGBA", (IW, IH), (0, 0, 0, 0))
idraw = ImageDraw.Draw(icon)

# Rounded obsidian squircle background
padding = 24
idraw.rounded_rectangle([padding, padding, IW - padding, IH - padding], radius=96, fill=(11, 14, 20, 255), outline=(0, 255, 102, 180), width=6)

# Inner neon glow circle
icx, icy = IW // 2, IH // 2
idraw.ellipse([icx - 170, icy - 170, icx + 170, icy + 170], outline=(0, 255, 102, 60), width=4)
idraw.ellipse([icx - 140, icy - 140, icx + 140, icy + 140], outline=(0, 255, 102, 140), width=4)

# Flowork Sovereign Core Glyph (Stylized "F" with neural nodes)
glyph_diamond = 85
g_pts = [
    (icx, icy - glyph_diamond),
    (icx + glyph_diamond, icy),
    (icx, icy + glyph_diamond),
    (icx - glyph_diamond, icy)
]
idraw.polygon(g_pts, fill=(0, 255, 102, 200), outline=(0, 255, 102, 255), width=4)

# Inner dot
idraw.ellipse([icx - 22, icy - 22, icx + 22, icy + 22], fill=(255, 255, 255, 240))

# Save icons in multiple sizes
icon_512 = f"{THEME_DIR}/ic_launcher_512.png"
icon.save(icon_512, "PNG")

icon_192 = icon.resize((192, 192), Image.Resampling.LANCZOS)
icon_192.save(f"{RES_DIR}/mipmap-xxxhdpi/ic_launcher.png", "PNG")
icon_192.save(f"{RES_DIR}/drawable/ic_launcher.png", "PNG")

print("Generated launcher icons in 512px and 192px.")
