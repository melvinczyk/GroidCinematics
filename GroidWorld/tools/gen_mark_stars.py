"""The Obliterator's Mark HUD stars (11x10): badge_star_mark.png (lit, green) and badge_star_mark_off.png (unlit), recoloured from the boss-tier star's shape.
Run from GroidWorld/: python tools/gen_mark_stars.py"""
from PIL import Image

D = "src/main/resources/assets/groidcinematics/textures/gui/badges/"
src = Image.open(D + "badge_star_3.png").convert("RGBA")
LIT = {(0x13, 0x2a, 0x2e): (0x0c, 0x2a, 0x14), (0x3a, 0x99, 0xa6): (0x2a, 0x8c, 0x3c), (0x6f, 0xe0, 0xee): (0x4c, 0xd8, 0x62), (0xea, 0xfe, 0xff): (0xcc, 0xff, 0xd2)}
OFF = {(0x13, 0x2a, 0x2e): (0x10, 0x14, 0x11), (0x3a, 0x99, 0xa6): (0x1e, 0x26, 0x20), (0x6f, 0xe0, 0xee): (0x26, 0x32, 0x29), (0xea, 0xfe, 0xff): (0x30, 0x3e, 0x34)}
for name, pal in (("badge_star_mark.png", LIT), ("badge_star_mark_off.png", OFF)):
    out = src.copy()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = out.getpixel((x, y))
            if a: out.putpixel((x, y), pal[(r, g, b)] + (a,))
    out.save(D + name)
