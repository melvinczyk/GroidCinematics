"""The champions projector's block textures (the "star core"): obsidian with a violet starfield inside, a glass eye on the front and a
glowing lens on top. Writes the four 16x16 faces into the mod's block textures. Run from GroidWorld/: python tools/make_projector_textures.py
"""
import random
from PIL import Image

OUT = "src/main/resources/assets/groidcinematics/textures/block/"
# obsidian's own palette, darkest first, so the block sits beside vanilla obsidian
OBS = [(15, 10, 24), (20, 14, 33), (27, 19, 43), (36, 26, 56), (48, 34, 74)]
STAR = [(201, 184, 255), (255, 255, 255), (150, 120, 240)]


def base(seed, stars=10):
    r = random.Random(seed)
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            k = min(len(OBS) - 1, max(0, int(r.gauss(1.4, 0.9))))
            im.putpixel((x, y), OBS[k] + (255,))
    for _ in range(4):                                                 # a faint violet haze, the nebula inside
        cx, cy = r.randrange(16), r.randrange(16)
        for y in range(16):
            for x in range(16):
                d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
                if d < 4:
                    p = im.getpixel((x, y))
                    a = (4 - d) / 4 * 0.35
                    im.putpixel((x, y), tuple(int(p[i] * (1 - a) + (70, 40, 140)[i] * a) for i in range(3)) + (255,))
    for _ in range(stars):
        x, y = r.randrange(1, 15), r.randrange(1, 15)
        im.putpixel((x, y), r.choice(STAR) + (255,))
    for i in range(16):                                                # a dark edge, so blocks side by side read apart
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            p = im.getpixel((x, y))
            im.putpixel((x, y), tuple(int(c * 0.6) for c in p[:3]) + (255,))
    return im


def put(im, pts, c):
    for x, y in pts:
        im.putpixel((x, y), c + (255,))


def front():
    im = base(11, 6)
    for y in range(4, 12):                                             # the eye's dark socket
        for x in range(4, 12):
            if (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 16:
                im.putpixel((x, y), (8, 6, 15, 255))
    for y in range(5, 11):                                             # the glass: cyan, brighter to its centre
        for x in range(5, 11):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 3:
                c = (111, 224, 238) if d > 2 else (150, 236, 245) if d > 1 else (233, 253, 255)
                im.putpixel((x, y), c + (255,))
    put(im, [(6, 6), (7, 6)], (255, 255, 255))                         # the glint
    put(im, [(4, 4), (11, 4), (4, 11), (11, 11)], (90, 70, 160))       # the rim's rivets
    return im


def side():
    return base(23, 12)


def top():
    im = base(37, 6)
    for y in range(3, 13):
        for x in range(3, 13):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 5:
                c = (42, 29, 102) if d > 4 else (90, 60, 190) if d > 2.6 else (138, 107, 255) if d > 1.2 else (255, 255, 255)
                im.putpixel((x, y), c + (255,))
    return im


def bottom():
    return base(41, 0)


for name, f in (("front", front), ("side", side), ("top", top), ("bottom", bottom)):
    f().save(OUT + "projector_" + name + ".png")
    print("wrote", OUT + "projector_" + name + ".png")
