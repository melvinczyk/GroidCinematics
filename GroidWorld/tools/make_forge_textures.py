"""The champion's forge textures: the block is a blackstone hearth bound in iron, coals glowing behind a grate on its front and in a bed on
its top (the hot coals again in a *_glow overlay the model draws full-bright); the board it raises (its frame, back, column and the champion's dais, drawn by BulletinRenderer) is riveted dark iron. Palettes
are polished blackstone's, netherite's and magma's own, so it sits beside vanilla blocks. Writes the block faces into textures/block/ and
the board's iron into textures/entity/. Run from GroidWorld/: python tools/make_forge_textures.py
"""
import random
from PIL import Image

BLOCK = "src/main/resources/assets/groidcinematics/textures/block/"
ENTITY = "src/main/resources/assets/groidcinematics/textures/entity/"
# polished blackstone, darkest first
STONE = [(22, 15, 16), (31, 18, 27), (39, 34, 28), (49, 44, 54), (60, 57, 71)]
# netherite, for the iron bands and plates, darkest first
IRON = [(36, 30, 31), (49, 41, 42), (60, 50, 50), (67, 64, 67), (77, 73, 77), (90, 87, 90)]
# magma's coals, coolest first
COAL = [(65, 22, 22), (101, 40, 40), (202, 78, 6), (230, 100, 16), (244, 133, 34), (248, 158, 68)]


def noise(seed, pal, mu, sd):
    r = random.Random(seed)
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), pal[min(len(pal) - 1, max(0, int(r.gauss(mu, sd))))] + (255,))
    return im


def put(im, pts, c):
    for x, y in pts:
        im.putpixel((x, y), c + (255,))


def edge(im, k=0.7):
    """A dark rim, so blocks side by side read apart."""
    for i in range(16):
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            p = im.getpixel((x, y))
            im.putpixel((x, y), tuple(int(c * k) for c in p[:3]) + (255,))


def band(im, y0, seed):
    """An iron band three pixels high across the face, lit on top, a rivet at each end and one in the middle."""
    r = random.Random(seed)
    for x in range(16):
        put(im, [(x, y0)], IRON[4 + r.randrange(2)])
        put(im, [(x, y0 + 1)], IRON[2 + r.randrange(2)])
        put(im, [(x, y0 + 2)], IRON[0 + r.randrange(2)])
    for x in (2, 7, 13):
        put(im, [(x, y0 + 1)], IRON[5])
        put(im, [(x + 1, y0 + 1)], IRON[1])


def coals(im, x0, y0, x1, y1, seed):
    """Coals, hottest where they are deepest."""
    r = random.Random(seed)
    cx, cy = (x0 + x1 - 1) / 2, (y0 + y1 - 1) / 2
    for y in range(y0, y1):
        for x in range(x0, x1):
            d = max(abs(x - cx) / max(1, (x1 - x0) / 2), abs(y - cy) / max(1, (y1 - y0) / 2))
            heat = (1 - d) * 4 + r.gauss(0.8, 0.9)
            put(im, [(x, y)], COAL[min(5, max(0, int(heat)))])


def front():
    im = noise(11, STONE, 2.2, 0.9)
    band(im, 1, 3)
    for y in range(6, 14):                                             # the mouth: coals behind a grate of three bars
        for x in range(3, 13):
            put(im, [(x, y)], STONE[0])
    coals(im, 4, 7, 12, 14, 5)
    for x in (5, 8, 11):
        for y in range(6, 14):
            put(im, [(x - 1 if x == 11 else x, y)], IRON[3] if y == 6 else IRON[1])
    for x in range(3, 13):
        put(im, [(x, 5)], IRON[4])
        put(im, [(x, 14)], IRON[1])
    edge(im)
    return im


def side():
    im = noise(23, STONE, 2.2, 0.9)
    band(im, 1, 7)
    band(im, 11, 9)
    r = random.Random(29)                                              # a hairline of heat in the stone between the bands
    x = 4
    for y in range(5, 11):
        put(im, [(x, y)], COAL[1] if y in (5, 10) else COAL[2])
        x += r.choice((0, 1, 1))
    edge(im)
    return im


def top():
    im = noise(37, STONE, 2.6, 0.8)
    for i in range(16):                                                # an iron rim
        for x, y in ((i, 0), (i, 15), (0, i), (15, i)):
            put(im, [(x, y)], IRON[2])
        for x, y in ((i, 1), (i, 14), (1, i), (14, i)):
            if 1 <= x <= 14 and 1 <= y <= 14:
                put(im, [(x, y)], IRON[4])
    for y in range(3, 13):
        for x in range(3, 13):
            put(im, [(x, y)], STONE[0])
    coals(im, 4, 4, 12, 12, 13)
    put(im, [(1, 1), (14, 1), (1, 14), (14, 14)], IRON[5])
    return im


def bottom():
    im = noise(41, STONE, 1.8, 0.8)
    edge(im)
    return im


def iron():
    """The board's iron, tiled a block at a time: a plate with a rivet in each corner, a dark seam round it."""
    im = noise(53, IRON, 2.2, 0.8)
    for i in range(16):
        for x, y in ((i, 15), (15, i)):
            put(im, [(x, y)], IRON[0])
        for x, y in ((i, 0), (0, i)):
            put(im, [(x, y)], IRON[3])
    for x, y in ((2, 2), (12, 2), (2, 12), (12, 12)):
        put(im, [(x, y)], IRON[5])
        put(im, [(x + 1, y)], IRON[4])
        put(im, [(x, y + 1)], IRON[3])
        put(im, [(x + 1, y + 1)], IRON[0])
    return im


def glow(im):
    """Only the hot coals, for the model's full-bright overlay: they glow in the dark, the stone does not."""
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            p = im.getpixel((x, y))
            if p[:3] in COAL[2:]:
                out.putpixel((x, y), p)
    return out


for name, f in (("front", front), ("side", side), ("top", top), ("bottom", bottom)):
    im = f()
    im.save(BLOCK + "champion_forge_" + name + ".png")
    print("wrote", BLOCK + "champion_forge_" + name + ".png")
    if name in ("front", "top"):
        glow(im).save(BLOCK + "champion_forge_" + name + "_glow.png")
        print("wrote", BLOCK + "champion_forge_" + name + "_glow.png")
iron().save(ENTITY + "champion_forge_iron.png")
print("wrote", ENTITY + "champion_forge_iron.png")
