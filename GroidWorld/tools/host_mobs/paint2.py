"""Materials for Helvar's host, second generation: drawn by hand in Jaden's Nether Expansion's palette instead of tiling block
textures onto small faces (that came out muddy and unreadable).

The rule is value contrast: pale ash bone, black plate with a cold steel edge, dark teal court cloth, and cyan soul-light
(the only thing that glows; it is written to the _glowmask too). Every face is shaded like a lit object: light from above
and the left, a dark rim below and to the right, so the shapes read at a distance in game.

material(name, w, h, face, seed) -> (texture, glow or None). Names are listed in MATERIALS at the bottom.
"""
import random

from PIL import Image

# ---------------------------------------------------------------- palette (each ramp is deep, dark, base, light, high)

BONE = [(92, 84, 72), (138, 128, 110), (186, 178, 156), (216, 210, 190), (238, 234, 220)]
WBONE = [(22, 22, 26), (36, 36, 41), (52, 53, 58), (74, 76, 83), (102, 106, 114)]
PLATE = [(16, 18, 23), (27, 31, 38), (40, 46, 55), (66, 76, 88), (120, 136, 150)]
TEAL = [(12, 40, 42), (22, 66, 66), (36, 102, 98), (62, 146, 136), (110, 196, 182)]
CLOTH = [(10, 28, 32), (18, 44, 48), (28, 64, 68), (40, 86, 88), (58, 112, 112)]
SOUL = [(10, 96, 116), (24, 160, 182), (60, 222, 234), (150, 250, 248), (226, 255, 254)]
SLATE = [(44, 32, 28), (64, 48, 40), (88, 66, 54), (114, 88, 72), (140, 112, 92)]
LEATHER = [(34, 24, 20), (52, 38, 30), (72, 52, 40), (94, 70, 54), (118, 92, 72)]
WOOD = [(28, 22, 20), (42, 33, 29), (58, 46, 40), (78, 62, 52), (98, 80, 66)]
PARCH = [(110, 92, 62), (152, 132, 94), (196, 178, 136), (220, 204, 164), (238, 226, 192)]
BRASS = [(60, 50, 30), (92, 78, 46), (128, 112, 66), (164, 148, 92), (204, 190, 130)]
IRON = [(20, 21, 24), (34, 36, 40), (50, 53, 58), (72, 76, 82), (104, 108, 116)]
INK = (24, 26, 36)
VOID = (5, 7, 9)


def rgba(c, a=255):
    return (int(c[0]), int(c[1]), int(c[2]), a)


def new(w, h, c=(0, 0, 0), a=0):
    return Image.new('RGBA', (w, h), rgba(c, a))


def shade(ramp, w, h, rnd, face, *, bevel=True, grain=0.35, streak=False, soft=False):
    """A lit surface: base colour, a dither of the dark and light tones, a light top-left rim and a dark bottom-right one."""
    im = new(w, h, ramp[2], 255)
    px = im.load()
    for y in range(h):
        for x in range(w):
            r = rnd.random()
            if streak:                                   # vertical grain (wood, cloth folds)
                r = (r + ((x * 7 + rnd.randint(0, 1)) % 5) / 5.0) / 2
            if r < grain * 0.35:
                px[x, y] = rgba(ramp[1])
            elif r > 1 - grain * 0.25:
                px[x, y] = rgba(ramp[3])
    if face == 'up':
        for y in range(h):
            for x in range(w):
                if rnd.random() < 0.5:
                    px[x, y] = rgba(ramp[3])
    if face == 'down':
        for y in range(h):
            for x in range(w):
                px[x, y] = rgba(ramp[1] if rnd.random() < 0.7 else ramp[0])
    if bevel and w >= 3 and h >= 3 and face != 'down':
        hi, lo = (ramp[3], ramp[1]) if soft else (ramp[4], ramp[0])
        for x in range(w):
            px[x, 0] = rgba(hi if face != 'up' else ramp[4])
            px[x, h - 1] = rgba(lo)
        for y in range(1, h - 1):
            px[0, y] = rgba(ramp[3])
            px[w - 1, y] = rgba(ramp[1])
    return im


def glow_of(im, test):
    g = new(*im.size)
    s, d = im.load(), g.load()
    for y in range(im.height):
        for x in range(im.width):
            if s[x, y][3] and test(s[x, y]):
                d[x, y] = s[x, y]
    return g


def is_soul(p):
    r, g, b, a = p
    return b > 140 and g > 140 and r < g - 40


def tatter(im, rnd, depth):
    px = im.load()
    w, h = im.size
    for x in range(w):
        cut = rnd.randint(0, depth) if rnd.random() < 0.6 else 0
        for y in range(max(0, h - cut), h):
            px[x, y] = (0, 0, 0, 0)
        if 0 < cut < h and h - cut - 1 >= 0:
            px[x, h - cut - 1] = rgba(CLOTH[0])
    return im


# ---------------------------------------------------------------- emblems

EYE_KEY = [                                   # Helvar's seal: a closed eye with its lashes, over a key (from helvar_flag.png)
    '...........',
    '.#.......#.',
    '..#######..',
    '.#.#.#.#.#.',
    '...........',
    '.....#.....',
    '....#.#....',
    '.....#.....',
    '.....#.....',
    '.....##....',
    '.....#.....',
    '.....##....',
]


def emblem(im, glow, cx, cy, scale=1, col=None):
    col = col or SOUL[3]
    px, gp = im.load(), glow.load()
    for j, row in enumerate(EYE_KEY):
        for i, ch in enumerate(row):
            if ch != '#':
                continue
            for a in range(scale):
                for b in range(scale):
                    x, y = cx + (i - 5) * scale + a, cy + (j - 1) * scale + b
                    if 0 <= x < im.width and 0 <= y < im.height:
                        px[x, y] = rgba(col)
                        gp[x, y] = rgba(col)


def small_eye(im, glow, cx, cy, w):
    """A closed-eye mark for small faces: a lid curve w wide."""
    px, gp = im.load(), glow.load()
    for i in range(w):
        x = cx - w // 2 + i
        y = cy + (1 if 0 < i < w - 1 else 0)
        if 0 <= x < im.width and 0 <= y < im.height:
            px[x, y] = rgba(SOUL[3])
            gp[x, y] = rgba(SOUL[3])


# ---------------------------------------------------------------- materials

def m_plate(w, h, face, rnd, trim=False, rivets=False, seal=False):
    im = shade(PLATE, w, h, rnd, face, grain=0.25)
    px = im.load()
    glow = new(w, h)
    # a cold sheen running across the upper third
    if face not in ('up', 'down') and h >= 5 and w >= 3:
        y = max(1, h // 4)
        for x in range(1, w - 1):
            if rnd.random() < 0.8:
                px[x, y] = rgba(PLATE[3])
    if trim and face not in ('up', 'down') and h >= 4:
        for x in range(w):
            px[x, h - 2] = rgba(TEAL[3])
            px[x, h - 1] = rgba(TEAL[1])
            if h >= 7:
                px[x, h - 3] = rgba(TEAL[2])
    if rivets and w >= 5 and h >= 5 and face not in ('down',):
        for (x, y) in ((1, 1), (w - 2, 1), (1, h - 3 if trim else h - 2), (w - 2, h - 3 if trim else h - 2)):
            px[x, y] = rgba(PLATE[4])
    if seal and face in ('north', 'south') and w >= 9 and h >= 10:
        emblem(im, glow, w // 2, max(1, h // 2 - 6), 1)
    elif seal and face in ('north', 'south') and w >= 4:
        small_eye(im, glow, w // 2, h // 2, min(w - 2, 5))
    return im, glow


def m_trim(w, h, face, rnd):
    return shade(TEAL, w, h, rnd, face, grain=0.2), None


def m_cloth(w, h, face, rnd, ramp=None, tat=False, hem=True, seal=False):
    ramp = ramp or CLOTH
    im = shade(ramp, w, h, rnd, face, grain=0.5, streak=True, soft=True)
    px = im.load()
    glow = new(w, h)
    if hem and face not in ('up', 'down') and h >= 6 and not tat:
        for x in range(w):
            px[x, h - 2] = rgba(TEAL[3])
    if seal and face in ('north', 'south') and w >= 9 and h >= 12:
        emblem(im, glow, w // 2, 2, 1)
    if tat and face not in ('up', 'down'):
        tatter(im, rnd, max(1, h // 4))
    return im, glow


def m_bone(w, h, face, rnd, ramp=None):
    ramp = ramp or BONE
    im = shade(ramp, w, h, rnd, face, grain=0.3, soft=False)
    px = im.load()
    # a crack or two
    if w * h > 30 and face not in ('down',):
        for _ in range(max(1, w * h // 60)):
            x, y = rnd.randrange(w), rnd.randrange(h)
            for k in range(rnd.randint(2, 4)):
                if 0 <= x < w and 0 <= y < h:
                    px[x, y] = rgba(ramp[1])
                x += rnd.choice((-1, 0, 1))
                y += 1
    return im, None


def m_ribs(w, h, face, rnd):
    """A ribcage seen from the side or front: bone bars over a dark, soul-lit hollow."""
    im = new(w, h, VOID, 255)
    px = im.load()
    glow = new(w, h)
    gp = glow.load()
    for y in range(h):
        for x in range(w):
            if rnd.random() < 0.18:
                px[x, y] = rgba(SOUL[0])
    if face in ('up', 'down'):
        return m_bone(w, h, face, rnd)
    for y in range(h):
        bar = (y % 3) != 2
        for x in range(w):
            if bar and (face in ('east', 'west') or x not in (w // 2,) or True):
                if face == 'north' and abs(x - (w - 1) / 2) < 0.6:      # the sternum
                    px[x, y] = rgba(BONE[3])
                elif bar:
                    c = BONE[3] if y % 3 == 0 else BONE[1]
                    px[x, y] = rgba(c)
    # soul light glinting between the ribs
    for y in range(h):
        if y % 3 == 2:
            for x in range(1, w - 1):
                if rnd.random() < 0.35:
                    px[x, y] = rgba(SOUL[2])
                    gp[x, y] = rgba(SOUL[2])
    return im, glow


def m_skull(w, h, face, rnd, ramp=None, eyes=None):
    ramp, eyes = ramp or BONE, eyes or SOUL[3]
    if face != 'north':
        return m_bone(w, h, face, rnd, ramp)
    im = shade(ramp, w, h, rnd, face, grain=0.2)
    px = im.load()
    glow = new(w, h)
    gp = glow.load()
    ew = max(1, w // 4)
    ey = max(1, h * 3 // 8)
    for (cx) in (w // 4, w - 1 - w // 4):
        for dx in range(ew):
            x = cx - ew // 2 + dx
            for dy in range(max(1, h // 5)):
                y = ey + dy
                if 0 <= x < w and 0 <= y < h:
                    px[x, y] = rgba(VOID)
            if 0 <= x < w and 0 <= ey < h:
                px[x, ey] = rgba(eyes)
                gp[x, ey] = rgba(eyes)
    # nose and teeth
    nx = w // 2
    if h >= 6:
        px[nx, min(h - 1, ey + max(1, h // 5) + 0)] = rgba(VOID)
        ty = h - 2
        for x in range(1, w - 1):
            px[x, ty] = rgba(VOID if x % 2 == 0 else ramp[3])
    return im, glow


def m_helm(w, h, face, rnd, crown=False):
    """A great helm: black plate, on the front a T-slit full of cold light."""
    im, glow = m_plate(w, h, face, rnd, rivets=False)
    if face != 'north':
        return im, glow
    px, gp = im.load(), glow.load()
    ey = max(1, h * 2 // 5)
    for x in range(1, w - 1):
        px[x, ey] = rgba(VOID)
        if 1 < x < w - 2:
            c = SOUL[3] if x in (w // 2 - 2, w // 2 + 1) or w < 7 else SOUL[1]
            px[x, ey] = rgba(c)
            gp[x, ey] = rgba(c)
    for y in range(ey + 1, h - 1):
        if (w // 2) < w:
            px[w // 2, y] = rgba(VOID)
            if w % 2 == 0:
                px[w // 2 - 1, y] = rgba(VOID)
    if crown:
        for x in range(w):
            px[x, 0] = rgba(TEAL[3])
    return im, glow


def m_soul(w, h, face, rnd):
    im = new(w, h, SOUL[2], 255)
    px = im.load()
    for y in range(h):
        for x in range(w):
            r = rnd.random()
            px[x, y] = rgba(SOUL[3] if r < 0.3 else SOUL[4] if r < 0.38 else SOUL[1] if r > 0.85 else SOUL[2])
    return im, im.copy()


def m_flame(w, h, face, rnd):
    """A sheet of soul fire, tongues licking up; opaque only where the fire is."""
    im = new(w, h)
    px = im.load()
    tongues = [rnd.uniform(0.35, 1.0) for _ in range(w)]
    for x in range(w):
        t = (tongues[x] + tongues[max(0, x - 1)] + tongues[min(w - 1, x + 1)]) / 3
        top = int(h * (1 - t))
        for y in range(top, h):
            k = (y - top) / max(1, h - top)
            c = SOUL[4] if k > 0.75 and rnd.random() < 0.6 else SOUL[3] if k > 0.4 else SOUL[2] if k > 0.15 else SOUL[1]
            px[x, y] = rgba(c)
    return im, im.copy()


def m_chain(w, h, face, rnd):
    im = new(w, h)
    px = im.load()
    for y in range(h):
        for x in range(w):
            link = (y // 2) % 2
            if w <= 1 or (link == 0 and (x + y) % 2 == 0) or (link == 1 and x in (0, w - 1)):
                px[x, y] = rgba(IRON[3] if (x + y) % 3 else IRON[4])
    return im, None


def m_iron(w, h, face, rnd):
    return shade(IRON, w, h, rnd, face, grain=0.3), None


def m_bars(w, h, face, rnd):
    """A cage side: iron bars every other texel with the trapped souls behind them, glowing."""
    im = new(w, h)
    px = im.load()
    glow = new(w, h)
    gp = glow.load()
    for y in range(h):
        for x in range(w):
            if x % 3 == 0 or y in (0, h - 1) or (h > 8 and y == h // 2):
                px[x, y] = rgba(IRON[3] if y == 0 else IRON[2])
            elif rnd.random() < 0.55:
                c = SOUL[rnd.choice((1, 2, 2, 3, 3, 4))]
                px[x, y] = rgba(c, 255)
                gp[x, y] = rgba(c)
    return im, glow


def m_wood(w, h, face, rnd):
    return shade(WOOD, w, h, rnd, face, grain=0.6, streak=True, soft=True), None


def m_leather(w, h, face, rnd):
    im = shade(LEATHER, w, h, rnd, face, grain=0.4, soft=True)
    px = im.load()
    if face not in ('up', 'down') and h >= 3:
        for x in range(0, w, 2):
            px[x, 0] = rgba(LEATHER[4])
    return im, None


def m_strap(w, h, face, rnd):
    im = shade(LEATHER, w, h, rnd, face, grain=0.3, bevel=False)
    px = im.load()
    for y in range(h):
        for x in range(w):
            if (x + y) % 6 == 0:
                px[x, y] = rgba(BRASS[3])
    return im, None


def m_drumskin(w, h, face, rnd):
    """The drumhead: a pale stretched hide (it was someone's) with the seal burned in, and a stitched rim."""
    im = shade(PARCH, w, h, rnd, face, grain=0.35, soft=True)
    px = im.load()
    glow = new(w, h)
    for x in range(w):
        for y in (0, h - 1):
            px[x, y] = rgba(SLATE[1] if x % 2 else BONE[4])
    for y in range(h):
        for x in (0, w - 1):
            px[x, y] = rgba(SLATE[1] if y % 2 else BONE[4])
    if w >= 11 and h >= 12:
        emblem(im, glow, w // 2, h // 2 - 6, 1, SOUL[2])
    return im, glow


def m_drumbody(w, h, face, rnd):
    """The drum's shell: soul-slate brown wood with bone hoops and cyan cords."""
    if face in ('up', 'down'):
        return m_drumskin(w, h, face, rnd)
    im = shade(SLATE, w, h, rnd, face, grain=0.5, streak=True)
    px = im.load()
    glow = new(w, h)
    gp = glow.load()
    for x in range(w):
        for y in (0, 1, h - 2, h - 1):
            if 0 <= y < h:
                px[x, y] = rgba(BONE[3] if y in (0, h - 1) else BONE[1])
    for x in range(w):                          # zig-zag cords
        y = 2 + int(abs(((x % 6) - 3)) * (h - 5) / 3)
        if 2 <= y < h - 2:
            px[x, y] = rgba(SOUL[2])
            gp[x, y] = rgba(SOUL[2])
    return im, glow


def m_parch(w, h, face, rnd, runes=True):
    """Scroll parchment: lines of ink, a few of the words still glowing."""
    im = shade(PARCH, w, h, rnd, face, grain=0.25, soft=True)
    px = im.load()
    glow = new(w, h)
    gp = glow.load()
    if runes and face in ('north', 'south', 'up') and h >= 4:
        for y in range(2, h - 1, 2):
            x = 1
            while x < w - 1:
                n = rnd.randint(1, 3)
                lit = rnd.random() < 0.18
                for k in range(n):
                    if x + k < w - 1:
                        c = SOUL[2] if lit else INK
                        px[x + k, y] = rgba(c)
                        if lit:
                            gp[x + k, y] = rgba(c)
                x += n + 1
    return im, glow


def m_book(w, h, face, rnd):
    """A ledger's cover: black leather with brass corners and the seal."""
    im = shade(WBONE, w, h, rnd, face, grain=0.3)
    px = im.load()
    glow = new(w, h)
    for (x, y) in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        px[x, y] = rgba(BRASS[3])
    if face in ('north', 'south') and w >= 4:
        small_eye(im, glow, w // 2, h // 2, min(w - 2, 5))
    return im, glow


def m_candle(w, h, face, rnd):
    im = shade(PARCH, w, h, rnd, face, grain=0.2, soft=True)
    px = im.load()
    for x in range(w):
        if h > 2 and rnd.random() < 0.5:
            px[x, 1] = rgba(PARCH[4])
    return im, None


def m_brass(w, h, face, rnd):
    return shade(BRASS, w, h, rnd, face, grain=0.25), None


def m_eye(w, h, face, rnd):
    im = new(w, h, SOUL[4], 255)
    return im, im.copy()


def m_void(w, h, face, rnd):
    return new(w, h, VOID, 255), None


def m_wbone(w, h, face, rnd):
    return m_bone(w, h, face, rnd, WBONE)


def m_horn(w, h, face, rnd):
    """A war-horn of bone banded in brass."""
    im, g = m_bone(w, h, face, rnd)
    px = im.load()
    for y in range(h):
        for x in range(w):
            if (y if face not in ('up', 'down') else x) % 5 == 0:
                px[x, y] = rgba(BRASS[3])
    return im, g


def m_wrap(w, h, face, rnd):
    """Parchment bandages wound round a skull, the ink of old pages on them; on the front one eye left uncovered, burning."""
    im = shade(PARCH, w, h, rnd, face, grain=0.3, soft=True)
    px = im.load()
    glow = new(w, h)
    gp = glow.load()
    for y in range(h):
        if y % 3 == 2:
            for x in range(w):
                px[x, y] = rgba(PARCH[1])
        for x in range(w):
            if rnd.random() < 0.06:
                px[x, y] = rgba(INK)
    if face == 'north' and w >= 6 and h >= 6:
        ex, ey = w // 4 + 1, h * 2 // 5
        for dx in range(2):
            px[ex + dx, ey] = rgba(VOID)
            px[ex + dx, ey + 1] = rgba(SOUL[3])
            gp[ex + dx, ey + 1] = rgba(SOUL[3])
    return im, glow


MATERIALS = {
    'wrap': m_wrap,
    'plate': lambda w, h, f, r: m_plate(w, h, f, r),
    'plate_trim': lambda w, h, f, r: m_plate(w, h, f, r, trim=True),
    'plate_rivet': lambda w, h, f, r: m_plate(w, h, f, r, rivets=True),
    'plate_seal': lambda w, h, f, r: m_plate(w, h, f, r, trim=True, rivets=True, seal=True),
    'trim': m_trim,
    'cloth': lambda w, h, f, r: m_cloth(w, h, f, r),
    'cloth_tatter': lambda w, h, f, r: m_cloth(w, h, f, r, tat=True),
    'cloth_seal': lambda w, h, f, r: m_cloth(w, h, f, r, tat=True, seal=True),
    'cloth_dark': lambda w, h, f, r: m_cloth(w, h, f, r, ramp=[tuple(int(c * 0.6) for c in k) for k in CLOTH], tat=True, hem=False),
    'teal_cloth': lambda w, h, f, r: m_cloth(w, h, f, r, ramp=TEAL),
    'bone': m_bone,
    'wbone': m_wbone,
    'ribs': m_ribs,
    'skull': m_skull,
    'wskull': lambda w, h, f, r: m_skull(w, h, f, r, WBONE),
    'iron_trim': lambda w, h, f, r: m_plate(w, h, f, r, trim=True),
    'helm': m_helm,
    'helm_crown': lambda w, h, f, r: m_helm(w, h, f, r, crown=True),
    'soul': m_soul,
    'flame': m_flame,
    'chain': m_chain,
    'iron': m_iron,
    'bars': m_bars,
    'wood': m_wood,
    'leather': m_leather,
    'strap': m_strap,
    'drumskin': m_drumskin,
    'drum': m_drumbody,
    'parch': m_parch,
    'parch_plain': lambda w, h, f, r: m_parch(w, h, f, r, runes=False),
    'book': m_book,
    'candle': m_candle,
    'brass': m_brass,
    'eye': m_eye,
    'void': m_void,
    'horn': m_horn,
    'slate': lambda w, h, f, r: (shade(SLATE, w, h, r, f, grain=0.4), None),
}


def material(name, w, h, face, seed):
    out = MATERIALS[name](w, h, face, random.Random(seed))
    if isinstance(out, tuple):
        return out
    return out, None
