"""Gear painted to sit on a reused body: its colours are sampled from the base mob's own texture, and it is shaded the way that
texture is (soft value steps, low contrast, a gentle top-lit gradient, blotchy wear instead of per-pixel dither). paint2/paint3
were drawn in a high-contrast palette of their own and looked pasted on; this is what the host's gear uses now.

    soft.ramps_from(base_texture)   # call once per body: plate / cloth / steel / bone / soul ramps from its own pixels
    material(name, w, h, face, seed) -> (texture, glow or None)

Glow is restrained: only the brightest soul pixels go into the _glowmask, and the soul colour is the base's own teal pushed a
little brighter, not a new saturated cyan.
"""
import colorsys
import math
import random

from PIL import Image

import paint2

# defaults (BFB soul knight, measured); ramps_from() replaces them with the body's own
R = {
    'plate': [(18, 21, 26), (27, 31, 37), (37, 42, 48), (49, 56, 62), (64, 72, 78), (84, 94, 98)],
    'steel': [(58, 66, 70), (76, 86, 90), (96, 108, 110), (120, 132, 132), (146, 158, 156), (172, 184, 180)],
    'cloth': [(14, 38, 40), (20, 50, 52), (27, 63, 63), (35, 77, 74), (45, 92, 86), (58, 108, 98)],
    'bone': [(86, 98, 96), (106, 120, 116), (126, 140, 136), (148, 162, 156), (170, 184, 176), (194, 206, 196)],
    'leather': [(30, 26, 26), (40, 34, 33), (52, 44, 41), (64, 55, 50), (78, 67, 60), (94, 81, 72)],
    'wood': [(34, 30, 30), (44, 38, 37), (55, 48, 45), (68, 59, 54), (82, 71, 64), (98, 85, 76)],
    'gilt': [(64, 58, 44), (82, 74, 54), (102, 92, 66), (124, 112, 80), (148, 134, 96), (172, 158, 114)],
    'soul': [(36, 120, 126), (52, 152, 154), (72, 184, 182), (104, 212, 204), (150, 234, 224), (204, 248, 240)],
}


def _lum(c):
    return 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]


def _ramp(cols, n=6):
    cols = sorted(cols, key=_lum)
    if len(cols) < n:
        return None
    return [tuple(int(v) for v in cols[min(len(cols) - 1, int(len(cols) * (0.06 + 0.88 * i / (n - 1))))]) for i in range(n)]


def ramps_from(tex):
    """Re-samples the plate / cloth / steel / bone ramps from a base texture (the gear then matches the body it is on)."""
    plate, cloth, steel, bone = [], [], [], []
    for r, g, b, a in tex.getdata():
        if a < 200:
            continue
        h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
        if s > 0.28 and 0.40 < h < 0.58 and v > 0.12:
            cloth.append((r, g, b))
        elif s < 0.3 and v < 0.36:
            plate.append((r, g, b))
        elif s < 0.25 and 0.36 <= v < 0.62:
            steel.append((r, g, b))
        elif s < 0.3 and v >= 0.5:
            bone.append((r, g, b))
    for k, cols in (('plate', plate), ('cloth', cloth), ('steel', steel), ('bone', bone)):
        rr = _ramp(cols)
        if rr:
            R[k] = rr
    # the soul: the cloth's hue, lifted toward light
    c = R['cloth'][3]
    h, s, v = colorsys.rgb_to_hsv(*(x / 255 for x in c))
    R['soul'] = [tuple(int(x * 255) for x in colorsys.hsv_to_rgb(h, max(0.18, s * (0.95 - i * 0.12)), min(1.0, 0.48 + i * 0.1))) for i in range(6)]


# ---------------------------------------------------------------- the painter

def _noise(w, h, rnd, cell=3):
    """Smooth value noise (blotches a few texels across), -1..1."""
    gw, gh = w // cell + 2, h // cell + 2
    g = [[rnd.uniform(-1, 1) for _ in range(gw)] for _ in range(gh)]
    out = []
    for y in range(h):
        row = []
        for x in range(w):
            fx, fy = x / cell, y / cell
            x0, y0 = int(fx), int(fy)
            tx, ty = fx - x0, fy - y0
            tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
            a = g[y0][x0] * (1 - tx) + g[y0][x0 + 1] * tx
            b = g[y0 + 1][x0] * (1 - tx) + g[y0 + 1][x0 + 1] * tx
            row.append(a * (1 - ty) + b * ty)
        out.append(row)
    return out


def _pick(ramp, k):
    k = max(0.0, min(0.999, k))
    return ramp[int(k * len(ramp))]


def surface(ramp, w, h, face, rnd, base=0.5, grad=0.22, wear=0.16, edge=True, streak=False):
    """A lit surface: a top-to-bottom gradient (lighter above), soft blotchy wear, a one-step lighter top edge and darker
    bottom edge. Every value is one of the ramp's few tones, as hand-painted textures are."""
    im = Image.new('RGBA', (w, h))
    px = im.load()
    n = _noise(w, h, rnd, 3 if min(w, h) > 4 else 2)
    if face == 'up':
        base += 0.12
    elif face == 'down':
        base -= 0.18
    elif face in ('east', 'west'):
        base -= 0.05
    for y in range(h):
        for x in range(w):
            k = base + grad * (0.5 - (y + 0.5) / h) + wear * n[y][x]
            if streak:
                k += 0.05 * math.sin(x * 2.1 + rnd.random())
            if edge and face not in ('up', 'down'):
                if y == 0 and h > 2:
                    k += 0.16
                elif y == h - 1 and h > 2:
                    k -= 0.14
            px[x, y] = _pick(ramp, k) + (255,)
    return im


def _glowed(im, glow, x, y, c):
    im.load()[x, y] = c + (255,)
    glow.load()[x, y] = c + (255,)


def emblem(im, glow, cx, cy, col, glow_col=None):
    """Helvar's seal (closed eye over a key), in a muted colour; only the eye's lashes glow."""
    for j, row in enumerate(paint2.EYE_KEY):
        for i, ch in enumerate(row):
            if ch != '#':
                continue
            x, y = cx + i - 5, cy + j - 1
            if 0 <= x < im.width and 0 <= y < im.height:
                if j <= 3 and glow_col:
                    _glowed(im, glow, x, y, glow_col)
                else:
                    im.load()[x, y] = col + (255,)


# ---------------------------------------------------------------- materials

def m_plate(w, h, face, rnd, seal=False, trim=False, rivets=False, lames=False):
    im = surface(R['plate'], w, h, face, rnd, base=0.45)
    glow = Image.new('RGBA', (w, h))
    px = im.load()
    if face in ('up', 'down'):
        return im, glow
    if lames and h >= 5:
        for y in range(3, h - 1, 4):
            for x in range(w):
                px[x, y] = R['plate'][1] + (255,)
                if y - 1 >= 0:
                    px[x, y - 1] = R['plate'][3] + (255,)
    if trim and h >= 4:
        for x in range(w):
            px[x, h - 2] = R['cloth'][3 if x % 5 else 4] + (255,)
            px[x, h - 1] = R['cloth'][1] + (255,)
    if rivets and w >= 5 and h >= 5:
        for (x, y) in ((1, 1), (w - 2, 1), (1, h - 3), (w - 2, h - 3)):
            px[x, y] = R['steel'][3] + (255,)
    if seal and face in ('north', 'south') and w >= 9 and h >= 12:
        emblem(im, glow, w // 2, h // 2 - 6, R['cloth'][4], R['soul'][3])
    return im, glow


def m_cloth(w, h, face, rnd, seal=False, tat=False, ramp='cloth'):
    im = surface(R[ramp], w, h, face, rnd, base=0.5, grad=0.3, wear=0.12, edge=False, streak=True)
    glow = Image.new('RGBA', (w, h))
    px = im.load()
    if face not in ('up', 'down') and h >= 6:
        for x in range(w):                                   # a darker hem, a lighter stitch above it
            px[x, h - 1 if not tat else h - 2] = R[ramp][1] + (255,)
            if x % 2 == 0:
                px[x, h - 2 if not tat else h - 3] = R[ramp][4] + (255,)
    if seal and face in ('north', 'south') and w >= 9 and h >= 12:
        emblem(im, glow, w // 2, 2, R['plate'][1], R['soul'][2])
    if tat and face not in ('up', 'down'):
        for x in range(w):
            cut = rnd.randint(0, max(1, h // 5)) if rnd.random() < 0.55 else 0
            for y in range(h - cut, h):
                px[x, y] = (0, 0, 0, 0)
    return im, glow


def m_steel(w, h, face, rnd):
    im = surface(R['steel'], w, h, face, rnd, base=0.55, grad=0.3, wear=0.1)
    return im, None


def m_leather(w, h, face, rnd):
    return surface(R['leather'], w, h, face, rnd, base=0.5, wear=0.14), None


def m_wood(w, h, face, rnd):
    return surface(R['wood'], w, h, face, rnd, base=0.5, wear=0.12, streak=True, edge=False), None


def m_gilt(w, h, face, rnd):
    return surface(R['gilt'], w, h, face, rnd, base=0.5, grad=0.3, wear=0.12), None


def m_bone(w, h, face, rnd):
    return surface(R['bone'], w, h, face, rnd, base=0.55, grad=0.2, wear=0.14), None


def m_soulflame(w, h, face, rnd):
    """Soul fire: soft tongues, pale at the root and fading to the base's teal at the tips (the eyes of the base mob glow
    this colour)."""
    im = Image.new('RGBA', (w, h))
    px = im.load()
    t = [rnd.uniform(0.35, 1.0) for _ in range(w)]
    t = [(t[max(0, i - 1)] + t[i] * 2 + t[min(w - 1, i + 1)]) / 4 for i in range(w)]
    for x in range(w):
        top = int(h * (1 - t[x]))
        for y in range(top, h):
            k = (y - top) / max(1, h - top)                 # 0 at the tip, 1 at the root
            px[x, y] = _pick(R['soul'], 0.15 + 0.8 * k) + (255,)
    return im, im.copy()


def m_soul(w, h, face, rnd):
    im = surface(R['soul'], w, h, face, rnd, base=0.6, grad=0.2, wear=0.25, edge=False)
    return im, im.copy()


def m_chain(w, h, face, rnd):
    im = Image.new('RGBA', (w, h))
    px = im.load()
    for y in range(h):
        for x in range(w):
            link = (y // 2) % 2
            if w <= 1 or (link == 0 and (x + y) % 2 == 0) or (link == 1 and x in (0, w - 1)):
                px[x, y] = R['steel'][2 if (x + y) % 3 else 3] + (255,)
    return im, None


def m_parch(w, h, face, rnd, runes=True):
    ramp = [(120, 112, 92), (140, 132, 108), (160, 152, 124), (178, 170, 140), (196, 188, 156), (212, 204, 172)]
    im = surface(ramp, w, h, face, rnd, base=0.55, wear=0.14, edge=False)
    glow = Image.new('RGBA', (w, h))
    px = im.load()
    if runes and face in ('north', 'south', 'up') and h >= 4:
        for y in range(2, h - 1, 2):
            x = 1
            while x < w - 1:
                n = rnd.randint(1, 3)
                lit = rnd.random() < 0.12
                for k in range(n):
                    if x + k < w - 1:
                        if lit:
                            _glowed(im, glow, x + k, y, R['soul'][3])
                        else:
                            px[x + k, y] = ramp[1] + (255,)
                x += n + 1
    return im, glow


MATERIALS = {
    'plate': lambda w, h, f, r: m_plate(w, h, f, r),
    'plate_lames': lambda w, h, f, r: m_plate(w, h, f, r, lames=True),
    'plate_trim': lambda w, h, f, r: m_plate(w, h, f, r, trim=True),
    'plate_seal': lambda w, h, f, r: m_plate(w, h, f, r, seal=True, trim=True, rivets=True),
    'cloth': lambda w, h, f, r: m_cloth(w, h, f, r),
    'cloth_tatter': lambda w, h, f, r: m_cloth(w, h, f, r, tat=True),
    'cloth_seal': lambda w, h, f, r: m_cloth(w, h, f, r, seal=True, tat=True),
    'steel': m_steel,
    'leather': m_leather,
    'wood': m_wood,
    'gilt': m_gilt,
    'bone': m_bone,
    'soulflame': m_soulflame,
    'soul': m_soul,
    'chain': m_chain,
    'parch': m_parch,
    'parch_plain': lambda w, h, f, r: m_parch(w, h, f, r, runes=False),
}


def m_skull(w, h, face, rnd, ramp='bone'):
    """A skull: soft bone, dark sockets with a pale soul point in each, a dark nose, a row of teeth."""
    im = surface(R[ramp], w, h, face, rnd, base=0.55, grad=0.2, wear=0.14)
    glow = Image.new('RGBA', (w, h))
    if face != 'north' or w < 4 or h < 4:
        return im, glow
    px = im.load()
    ey = max(1, h * 3 // 8)
    for cx in (w // 4, w - 1 - w // 4):
        for dx in (-1, 0) if w >= 7 else (0,):
            for dy in (0, 1) if h >= 6 else (0,):
                x, y = cx + dx + (1 if cx < w // 2 and w >= 7 else 0), ey + dy
                if 0 <= x < w and 0 <= y < h:
                    px[x, y] = R['plate'][0] + (255,)
        _glowed(im, glow, cx, ey, R['soul'][4])
    for x in range(1, w - 1):
        if x % 2 == 0:
            px[x, h - 2] = R['plate'][1] + (255,)
    return im, glow


def m_banded(w, h, face, rnd, ramp='bone', band='gilt', every=5):
    im = surface(R[ramp], w, h, face, rnd, base=0.55, grad=0.2, wear=0.12)
    px = im.load()
    for y in range(h):
        for x in range(w):
            if (y if face not in ('up', 'down') else x) % every == 0:
                px[x, y] = R[band][3] + (255,)
    return im, None


def m_drumskin(w, h, face, rnd):
    """The drumhead: pale stretched hide, a stitched rim, the seal burned in."""
    ramp = [(70, 58, 50), (84, 70, 60), (98, 83, 70), (112, 96, 80), (126, 109, 90), (140, 122, 100)]     # tanned hide
    im = surface(ramp, w, h, face, rnd, base=0.55, grad=0.1, wear=0.18, edge=False)
    glow = Image.new('RGBA', (w, h))
    px = im.load()
    for x in range(w):
        for y in (0, h - 1):
            px[x, y] = (R['leather'][1] if x % 2 else ramp[4]) + (255,)
    for y in range(h):
        for x in (0, w - 1):
            px[x, y] = (R['leather'][1] if y % 2 else ramp[4]) + (255,)
    if w >= 11 and h >= 12:
        emblem(im, glow, w // 2, h // 2 - 6, R['leather'][1], R['soul'][3])
    return im, glow


def m_drumshell(w, h, face, rnd):
    if face in ('up', 'down'):
        return m_drumskin(w, h, face, rnd)
    im = surface(R['wood'], w, h, face, rnd, base=0.5, wear=0.12, streak=True, edge=False)
    px = im.load()
    for x in range(w):
        for y in (0, 1, h - 2, h - 1):
            if 0 <= y < h:
                px[x, y] = R['bone'][4 if y in (0, h - 1) else 2] + (255,)
    for x in range(w):                                       # cords
        y = 2 + int(abs(((x % 6) - 3)) * (h - 5) / 3)
        if 2 <= y < h - 2:
            px[x, y] = R['cloth'][4] + (255,)
    return im, None


def m_book(w, h, face, rnd):
    im = surface(R['leather'], w, h, face, rnd, base=0.35, wear=0.12)
    glow = Image.new('RGBA', (w, h))
    px = im.load()
    for (x, y) in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        px[x, y] = R['gilt'][4] + (255,)
    return im, glow


def m_candle(w, h, face, rnd):
    ramp = [(150, 146, 130), (168, 164, 146), (184, 180, 160), (198, 194, 174), (210, 206, 188), (222, 218, 200)]
    return surface(ramp, w, h, face, rnd, base=0.55, wear=0.1), None


def m_void(w, h, face, rnd):
    return Image.new('RGBA', (w, h), R['plate'][0] + (255,)), None


def m_eye(w, h, face, rnd):
    im = Image.new('RGBA', (w, h), R['soul'][5] + (255,))
    return im, im.copy()


R['hide'] = [(8, 10, 13), (14, 17, 21), (21, 25, 30), (30, 35, 41), (42, 48, 55), (58, 66, 74)]
R['shag'] = [(4, 5, 7), (8, 9, 12), (12, 14, 18), (18, 21, 26), (27, 31, 37), (40, 46, 53)]
R['boneold'] = [(52, 50, 46), (84, 80, 72), (118, 112, 100), (156, 148, 132), (192, 184, 166), (222, 214, 196)]


def m_ribs(w, h, face, rnd):
    """A ribcage: bone bars over a hollow lit with soul fire (the light between the bars is glow)."""
    if face in ('up', 'down'):
        return m_bone(w, h, face, rnd)
    im = Image.new('RGBA', (w, h), R['plate'][0] + (255,))
    glow = Image.new('RGBA', (w, h))
    px, gp = im.load(), glow.load()
    for y in range(h):
        for x in range(w):
            if (y % 3) != 2 and not (face == 'north' and abs(x - (w - 1) / 2) > 99):
                px[x, y] = R['bone'][3 if y % 3 == 0 else 1] + (255,)
            elif rnd.random() < 0.6:
                c = R['soul'][2 + rnd.randrange(3)]
                px[x, y] = c + (255,)
                gp[x, y] = c + (255,)
    return im, glow


MATERIALS.update({
    'hide': lambda w, h, f, r: (surface(R['hide'], w, h, f, r, base=0.5, grad=0.3, wear=0.22, streak=True), None),
    'shag': lambda w, h, f, r: m_cloth(w, h, f, r, tat=True, ramp='shag'),
    'boneold': lambda w, h, f, r: (surface(R['boneold'], w, h, f, r, base=0.55, grad=0.28, wear=0.18), None),
    'skullold': lambda w, h, f, r: m_skull(w, h, f, r, 'boneold'),
    'ribs': m_ribs,
    'helm': lambda w, h, f, r: m_plate(w, h, f, r, lames=True),
    'plate_rivet': lambda w, h, f, r: m_plate(w, h, f, r, rivets=True),
    'teal_cloth': lambda w, h, f, r: m_cloth(w, h, f, r),
    'cloth_dark': lambda w, h, f, r: m_cloth(w, h, f, r, tat=True, ramp='plate'),
    'trim': lambda w, h, f, r: m_cloth(w, h, f, r),
    'iron_trim': lambda w, h, f, r: m_plate(w, h, f, r, trim=True),
    'iron': lambda w, h, f, r: m_plate(w, h, f, r),
    'brass': m_gilt,
    'skull': m_skull,
    'wskull': lambda w, h, f, r: m_skull(w, h, f, r, 'plate'),
    'wbone': lambda w, h, f, r: (surface(R['plate'], w, h, f, r, base=0.6, wear=0.14), None),
    'horn': m_banded,
    'strap': m_leather,
    'drumskin': m_drumskin,
    'drum': m_drumshell,
    'book': m_book,
    'candle': m_candle,
    'flame': m_soulflame,
    'eye': m_eye,
    'void': m_void,
    'wrap': lambda w, h, f, r: m_parch(w, h, f, r),
    'parch_seal': lambda w, h, f, r: m_parch(w, h, f, r),
    'leather_dark': lambda w, h, f, r: (surface(R['leather'], w, h, f, r, base=0.3, wear=0.12), None),
})


def material(name, w, h, face, seed):
    out = MATERIALS[name](w, h, face, random.Random(seed))
    return out if isinstance(out, tuple) else (out, None)
