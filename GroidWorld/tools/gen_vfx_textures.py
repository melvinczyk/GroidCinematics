#!/usr/bin/env python3
"""The effect library's sprites (docs/VFX.md): assets/groidcinematics/textures/vfx/<name>.png, each a horizontal strip of square frames, and
assets/groidcinematics/vfx/_sprites.json (name -> frames), which the game and tools/vfx_editor read.

Three sources:
  - ported: sprite strips of Cursed Fate and its Kashimo addon (made with Photon; the pack has no Photon, the art is plain PNG), cut, re-laid as
    horizontal strips and made white (luminance kept) so an effect tints them. Credits: docs/THIRD_PARTY.md.
  - our own: textures/fx/ (glow, flare, the fire column, the crack) and the beasts' cfx frames (textures/particle/cfx/) as strips.
  - generated here: smooth smoke, sparks, bands for rings and beams, the blade crescent, drops, petals, shards, runes, hex cells, ripples...

    python3 tools/gen_vfx_textures.py [<mods dir>]      # from GroidWorld/; default: the test instance's mods/

Never runs anything from a jar: it only reads PNGs out of them (zip).
"""
import glob
import io
import json
import math
import os
import sys
import zipfile

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
OUT = os.path.join(RES, 'textures', 'vfx')
MODS = sys.argv[1] if len(sys.argv) > 1 else os.path.expanduser('~/Documents/curseforge/minecraft/Instances/test/mods')
CF, KA = 'cursedfate-1.0.39.jar', 'cursedfate_kashimo-2.5.4-forge-1.20.1.jar'
FRAMES = {}


def save(name, frames):
    """Frames (RGBA images, any size) laid side by side at the first one's size."""
    if isinstance(frames, Image.Image):
        frames = [frames]
    w, h = frames[0].size
    strip = Image.new('RGBA', (w * len(frames), h), (0, 0, 0, 0))
    for i, f in enumerate(frames):
        strip.paste(f.resize((w, h), Image.LANCZOS) if f.size != (w, h) else f, (i * w, 0))
    strip.save(os.path.join(OUT, name + '.png'), optimize=True)
    FRAMES[name] = len(frames)


def white(im, keep_colour=False):
    """Colour dropped (luminance into white with that alpha), so the effect's tint colours it."""
    a = np.asarray(im.convert('RGBA')).astype(np.float32) / 255
    if keep_colour:
        return im.convert('RGBA')
    lum = (0.3 * a[..., 0] + 0.59 * a[..., 1] + 0.11 * a[..., 2])
    lum = np.clip(lum / max(1e-3, np.percentile(lum[a[..., 3] > 0.05], 98) if (a[..., 3] > 0.05).any() else 1), 0, 1)
    out = np.zeros_like(a)
    out[..., 0:3] = 1
    out[..., 3] = a[..., 3] * (0.35 + 0.65 * lum)
    return Image.fromarray((out * 255).astype(np.uint8), 'RGBA')


def cells(im, layout, n=None, first=0, size=None):
    """Square frames out of a strip ('v' stacked, 'h' side by side) or a grid ('g', size the cell)."""
    w, h = im.size
    if layout == 'g':
        out = [im.crop((x, y, x + size, y + size)) for y in range(0, h - size + 1, size) for x in range(0, w - size + 1, size)]
    elif layout == 'v':
        out = [im.crop((0, i * w, w, (i + 1) * w)) for i in range(h // w)]
    else:
        fw = w // n if n and first == 0 else h                         # frames as wide as the strip allows (some are not square)
        out = [im.crop((i * fw, 0, (i + 1) * fw, h)) for i in range(w // fw)]
    out = out[first:]
    out = [f for f in out if f.getchannel('A').getbbox()]           # empty cells dropped
    return out[:n] if n else out


def jar(name, path):
    with zipfile.ZipFile(os.path.join(MODS, name)) as z:
        return Image.open(io.BytesIO(z.read(path))).convert('RGBA')


# ---- ported --------------------------------------------------------------------------------------------------------------------------

PORTED = {
    # name: (jar, path, layout, frames, first, keep colour)
    'cf_smoke': (CF, 'assets/craftkaisen/textures/particle/whitesmoke.png', 'h', 4, 0, False),       # a puff swelling and breaking up
    'cf_burst': (CF, 'assets/craftkaisen/textures/particle/whitespark.png', 'h', 5, 0, False),       # a star burst flying apart
    'cf_crescent': (CF, 'assets/craftkaisen/textures/particle/sliceanim.png', 'v', 9, 2, False),     # a cut drawn through and fading
    'cf_ringbreak': (CF, 'assets/cursedfate/textures/particle/slide1.png', 'h', 4, 0, False),        # a ring cracking apart
    'cf_streak': (KA, 'assets/kashimo/textures/particle/kashimo_fx1.png', 'h', 11, 0, False),       # a speed line drawn out and broken
    'cf_lightning': (KA, 'assets/kashimo/textures/particle/lightning1.png', 'v', 6, 0, False),     # a forked bolt, flickering
    'cf_groundspark': (KA, 'assets/kashimo/textures/particle/groundspark.png', 'v', 6, 0, False),  # crackle along the ground
    'cf_brush': (CF, 'assets/craftkaisen/textures/particle/brush.png', 'h', 1, 0, False),           # a dry-brush smear
    'cf_wind': (CF, 'assets/craftkaisen/textures/particle/windtexture1.png', 'h', 1, 0, False),     # a ring of wind
    'cf_cloud': (KA, 'assets/kashimo/textures/particle/kashimocloud.png', 'h', 1, 0, False),        # a flat-bottomed cloud
    'cf_puff': (CF, 'assets/craftkaisen/textures/particle/hufspot.png', 'h', 1, 0, False),          # a ragged puff
    'cf_star4': (CF, 'assets/craftkaisen/textures/particle/hucross.png', 'h', 1, 0, False),         # a four-point glint
    'cf_starburst': (CF, 'assets/craftkaisen/textures/particle/huspark.png', 'h', 1, 0, False),     # a jagged burst
    'cf_flame': (CF, 'assets/craftkaisen/textures/particle/fire2.png', 'g', 16, 0, True),           # a lick of flame (its own colours)
}


def ported():
    for name, (j, path, layout, n, first, keep) in PORTED.items():
        try:
            im = jar(j, path)
        except (FileNotFoundError, KeyError) as e:
            print('skip', name, e)
            continue
        fr = cells(im, layout, n, first, size=64)
        save(name, [white(f, keep) for f in fr])


def ours():
    fx = os.path.join(RES, 'textures', 'fx')
    for src, name in (('glow', 'glow'), ('flare', 'flare'), ('fire_column', 'fire_scroll'), ('crack', 'crack')):
        save(name, Image.open(os.path.join(fx, src + '.png')).convert('RGBA'))
    cfx = os.path.join(RES, 'textures', 'particle', 'cfx')
    for kind in ('impact', 'slash', 'cross', 'clash', 'spark', 'bolt', 'puff'):
        fr = sorted(glob.glob(os.path.join(cfx, kind + '_*.png')), key=lambda p: int(p.rsplit('_', 1)[1].split('.')[0]))
        save('cfx_' + kind, [Image.open(f).convert('RGBA') for f in fr])


# ---- generated ------------------------------------------------------------------------------------------------------------------------

def grid(n):
    y, x = np.mgrid[0:n, 0:n].astype(np.float32)
    return (x + 0.5) / n * 2 - 1, (y + 0.5) / n * 2 - 1


def rgba(alpha, rgb=(1, 1, 1)):
    a = np.clip(alpha, 0, 1)
    out = np.zeros(a.shape + (4,), np.float32)
    for i in range(3):
        out[..., i] = rgb[i] if np.isscalar(rgb[i]) else rgb[i]
    out[..., 3] = a
    return Image.fromarray((out * 255).astype(np.uint8), 'RGBA')


def noise(n, octaves, seed, period=None):
    """Fractal value noise, tileable at the image size."""
    rng = np.random.default_rng(seed)
    out = np.zeros((n, n), np.float32)
    amp, tot = 1.0, 0.0
    for o in range(octaves):
        f = 4 * 2 ** o
        g = rng.random((f, f)).astype(np.float32)
        im = Image.fromarray((g * 255).astype(np.uint8)).resize((n, n), Image.BICUBIC)
        # wrap-around: blend with a shifted copy so edges meet
        a = np.asarray(im).astype(np.float32) / 255
        out += amp * a
        tot += amp
        amp *= 0.5
    return out / tot


def tile_noise(w, h, octaves, seed):
    """Noise that wraps both ways (sums of sines on the torus)."""
    rng = np.random.default_rng(seed)
    y, x = np.mgrid[0:h, 0:w].astype(np.float32)
    u, v = x / w * 2 * np.pi, y / h * 2 * np.pi
    out = np.zeros((h, w), np.float32)
    amp = 1.0
    for o in range(octaves):
        f = 2 ** o
        for _ in range(5):
            kx, ky = rng.integers(-f, f + 1), rng.integers(0, f + 1)
            out += amp * np.sin(kx * u + ky * v + rng.uniform(0, 2 * np.pi))
        amp *= 0.55
    out -= out.min()
    return out / out.max()


def soft(n=64):
    x, y = grid(n)
    r = np.sqrt(x * x + y * y)
    return rgba(np.exp(-r * r * 4.5) * (r < 1))


def ember(n=32):
    x, y = grid(n)
    r = np.sqrt(x * x + y * y)
    core = np.exp(-r * r * 30)
    halo = np.exp(-r * r * 6) * 0.45
    return rgba((core + halo) * (r < 1))


def streak(w=128, h=32):
    """A spark's streak: a hot head at the right (u = 1), a tail thinning to the left."""
    y, x = np.mgrid[0:h, 0:w].astype(np.float32)
    u = (x + 0.5) / w
    v = (y + 0.5) / h * 2 - 1
    width = 0.15 + 0.85 * u ** 1.5
    a = np.exp(-(v / np.maximum(0.05, width * 0.55)) ** 2) * (u ** 0.8)
    a *= np.clip((1 - u) * 14, 0, 1)                           # rounded head
    return rgba(a)


def smoke(frames=8, n=96, seed=3):
    """A billow: lumpy, swelling, thinning from the middle out as it fades. Shaded light from above (blended, not added)."""
    out = []
    base = noise(n, 4, seed)
    base2 = noise(n, 3, seed + 7)
    x, y = grid(n)
    r = np.sqrt(x * x + y * y)
    for f in range(frames):
        k = f / (frames - 1)
        rad = 0.55 + 0.35 * k
        edge = rad + (base - 0.5) * 0.45
        body = np.clip((edge - r) / 0.18, 0, 1)
        holes = np.clip((base2 - (0.75 - 0.55 * k)) * 3, 0, 1)    # it opens up as it goes
        a = body * (1 - holes * 0.85) * (1 - 0.35 * k)
        shade = np.clip(0.75 + 0.35 * (-y) + (base - 0.5) * 0.5, 0.45, 1)
        out.append(rgba(a, (shade, shade, shade)))
    return out


def dust(frames=4, n=64, seed=11):
    out = []
    for f in range(frames):
        nz = noise(n, 4, seed + f)
        x, y = grid(n)
        r = np.sqrt(x * x + y * y * 1.4)
        a = np.clip((0.75 + (nz - 0.5) * 0.7 - r) / 0.25, 0, 1) * np.clip(nz * 1.6 - 0.2, 0, 1)
        shade = np.clip(0.85 - 0.25 * y, 0.5, 1)
        out.append(rgba(a, (shade, shade * 0.97, shade * 0.92)))
    return out


def band(w=128, h=32, seed=5, sharp=False):
    """A ring's band: v runs inside (0) to outside (1). Soft both ways, or (sharp) a hard leading edge outside with a tail behind it."""
    nz = tile_noise(w, h, 4, seed)
    v = (np.mgrid[0:h, 0:w][0].astype(np.float32) + 0.5) / h
    if sharp:
        a = np.where(v < 0.85, (v / 0.85) ** 2.2, np.clip((1 - v) / 0.15, 0, 1))
    else:
        a = np.exp(-((v - 0.5) / 0.22) ** 2)
    a = a * (0.65 + 0.35 * nz)
    return rgba(a)


def energy(w=128, h=32, seed=8):
    """A beam's body, tileable along u: a bright core, ropes of light wound round it."""
    nz = tile_noise(w, h, 5, seed)
    v = (np.mgrid[0:h, 0:w][0].astype(np.float32) + 0.5) / h * 2 - 1
    core = np.exp(-(v / 0.18) ** 2)
    rope = np.exp(-(v / 0.75) ** 2) * np.clip((nz - 0.35) * 2.2, 0, 1)
    return rgba(np.clip(core + rope * 0.8, 0, 1))


def beamcore(w=32, h=32):
    v = (np.mgrid[0:h, 0:w][0].astype(np.float32) + 0.5) / h * 2 - 1
    return rgba(np.exp(-(v / 0.32) ** 2))


def arcblade(w=128, h=32):
    """A swung blade's band: u tail (0) to head (1), v inside (0) to the edge (1): a hard bright edge, a smear falling off inward."""
    y, x = np.mgrid[0:h, 0:w].astype(np.float32)
    u, v = (x + 0.5) / w, (y + 0.5) / h
    nz = tile_noise(w, h, 4, 21)
    edge = np.exp(-((v - 0.86) / 0.07) ** 2)
    smear = np.clip(v / 0.86, 0, 1) ** 1.6 * (0.55 + 0.45 * nz) * (v < 0.9)
    a = (edge + smear * 0.6) * (0.2 + 0.8 * u)
    return rgba(np.clip(a, 0, 1))


def droplet(n=32):
    x, y = grid(n)
    # a teardrop pointing up: round below, a point above
    yy = y + 0.25
    r = np.sqrt(x * x / np.maximum(0.05, (0.55 - 0.35 * np.clip(-yy, 0, 1)) ** 2) + (yy / 0.7) ** 2)
    a = np.clip((1 - r) * 6, 0, 1)
    hl = np.exp(-((x + 0.18) ** 2 + (y - 0.05) ** 2) * 60)
    shade = np.clip(0.75 + hl, 0, 1)
    return rgba(a * (0.65 + 0.35 * hl), (shade, shade, 1))


def bubble(n=32):
    x, y = grid(n)
    r = np.sqrt(x * x + y * y)
    rim = np.exp(-((r - 0.82) / 0.08) ** 2)
    hl = np.exp(-((x + 0.35) ** 2 + (y + 0.35) ** 2) * 40)
    return rgba(np.clip(rim * 0.9 + hl + 0.08 * (r < 0.8), 0, 1))


def petal(n=32):
    x, y = grid(n)
    # a heart-notched oval petal
    r = np.sqrt((x / 0.5) ** 2 + ((y + 0.05) / 0.85) ** 2)
    notch = np.exp(-((x) ** 2 / 0.006 + (y + 0.9) ** 2 / 0.05))
    a = np.clip((1 - r) * 8, 0, 1) * (1 - notch)
    shade = 0.8 + 0.2 * (1 - np.abs(x) * 2)
    return rgba(a, (shade, shade, shade))


def leaf(n=32):
    x, y = grid(n)
    w = 0.42 * np.cos(y * np.pi / 2) ** 0.8
    a = np.clip((w - np.abs(x)) * 18, 0, 1) * (np.abs(y) < 0.95)
    vein = np.exp(-(x / 0.04) ** 2) * 0.35
    shade = np.clip(0.9 - vein, 0, 1)
    return rgba(a, (shade, shade, shade))


def shard(n=48, seed=4):
    """A splinter of crystal: a long kite with a lit face and a dark face."""
    im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    c = n / 2
    pts = [(c, 2), (c + n * 0.16, c * 0.9), (c, n - 3), (c - n * 0.14, c * 1.05)]
    d.polygon(pts, fill=(255, 255, 255, 255))
    d.polygon([pts[0], pts[1], pts[2], (c, c)], fill=(200, 200, 205, 255))
    d.line([pts[0], (c, c), pts[2]], fill=(255, 255, 255, 255), width=1)
    return im


def rock(frames=4, n=32, seed=9):
    """Chips of the ground: lumpy, faceted, grey (blended and lit, tinted to the block)."""
    out = []
    rng = np.random.default_rng(seed)
    for f in range(frames):
        im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
        d = ImageDraw.Draw(im)
        k = rng.integers(5, 8)
        ang = np.sort(rng.uniform(0, 2 * np.pi, k))
        rad = rng.uniform(0.55, 0.95, k) * n * 0.45
        pts = [(n / 2 + math.cos(a) * r, n / 2 + math.sin(a) * r) for a, r in zip(ang, rad)]
        d.polygon(pts, fill=(170, 170, 170, 255))
        lit = [p for p, a in zip(pts, ang) if math.sin(a) < 0.2]
        if len(lit) >= 2:
            d.polygon([(n / 2, n / 2)] + lit, fill=(225, 225, 225, 255))
        d.line(pts + [pts[0]], fill=(110, 110, 110, 255), width=1)
        out.append(im)
    return out


def rune(n=128):
    """A sigil: two rings, ticks between them, a star of lines inside, small marks round the edge."""
    s = 4
    N = n * s
    im = Image.new('L', (N, N), 0)
    d = ImageDraw.Draw(im)
    c = N / 2
    for r, wdt in ((0.96, 3), (0.80, 2), (0.42, 2)):
        d.ellipse([c - r * c, c - r * c, c + r * c, c + r * c], outline=255, width=wdt * s)
    for i in range(36):
        a = i / 36 * 2 * math.pi
        r0, r1 = 0.82 * c, (0.94 if i % 3 == 0 else 0.88) * c
        d.line([(c + math.cos(a) * r0, c + math.sin(a) * r0), (c + math.cos(a) * r1, c + math.sin(a) * r1)], fill=255, width=2 * s)
    pts = [(c + math.cos(i / 6 * 2 * math.pi - math.pi / 2) * 0.78 * c, c + math.sin(i / 6 * 2 * math.pi - math.pi / 2) * 0.78 * c) for i in range(6)]
    for i in range(6):
        d.line([pts[i], pts[(i + 2) % 6]], fill=255, width=2 * s)
    im = im.resize((n, n), Image.LANCZOS).filter(ImageFilter.GaussianBlur(0.4))
    a = np.asarray(im).astype(np.float32) / 255
    glow = np.asarray(im.filter(ImageFilter.GaussianBlur(3))).astype(np.float32) / 255
    return rgba(np.clip(a + glow * 0.6, 0, 1))


def hexcell(n=64):
    im = Image.new('L', (n * 4, n * 4), 0)
    d = ImageDraw.Draw(im)
    c = n * 2
    pts = [(c + math.cos(i / 6 * 2 * math.pi) * c * 0.9, c + math.sin(i / 6 * 2 * math.pi) * c * 0.9) for i in range(6)]
    d.polygon(pts, fill=60)
    d.line(pts + [pts[0]], fill=255, width=14)
    im = im.resize((n, n), Image.LANCZOS)
    return rgba(np.asarray(im).astype(np.float32) / 255)


def star4(n=64):
    x, y = grid(n)
    r = np.sqrt(x * x + y * y)
    rays = np.exp(-np.abs(x) * 28) * np.exp(-np.abs(y) * 2.2) + np.exp(-np.abs(y) * 28) * np.exp(-np.abs(x) * 2.2)
    core = np.exp(-r * r * 40)
    return rgba(np.clip(rays + core, 0, 1) * (r < 1))


def ripple(n=128):
    x, y = grid(n)
    r = np.sqrt(x * x + y * y)
    a = np.exp(-((r - 0.9) / 0.035) ** 2) + 0.35 * np.exp(-((r - 0.8) / 0.05) ** 2)
    return rgba(a)


def scorch(n=128, seed=13):
    """A burnt mark (blended, dark): ragged, darkest in the middle."""
    nz = noise(n, 5, seed)
    x, y = grid(n)
    r = np.sqrt(x * x + y * y)
    a = np.clip((0.8 + (nz - 0.5) * 0.6 - r) / 0.35, 0, 1) * 0.9
    shade = 0.05 + 0.12 * nz
    return rgba(a, (shade, shade * 0.9, shade * 0.8))


def sonic(n=128):
    """Three nested arcs opening forward: a sound made visible."""
    x, y = grid(n)
    r = np.sqrt(x * x + y * y)
    ang = np.abs(np.arctan2(x, -y))
    mask = np.clip((1.1 - ang) * 4, 0, 1)
    a = sum(np.exp(-((r - k) / 0.045) ** 2) * (0.5 + 0.5 * k) for k in (0.45, 0.68, 0.9)) * mask
    return rgba(np.clip(a, 0, 1))


def feather(n=48):
    x, y = grid(n)
    w = 0.28 * np.sin(np.clip((y + 1) / 2, 0, 1) * np.pi) ** 0.7
    barbs = 0.75 + 0.25 * np.sin((y * 22 + np.abs(x) * 30))
    a = np.clip((w - np.abs(x)) * 20, 0, 1) * barbs
    a = np.maximum(a, np.exp(-(x / 0.03) ** 2) * (np.abs(y) < 0.98))
    return rgba(a)


def spore(n=32):
    x, y = grid(n)
    r = np.sqrt(x * x + y * y)
    fuzz = noise(n, 3, 17)
    return rgba(np.clip((0.7 + (fuzz - 0.5) * 0.6 - r) * 4, 0, 1) * 0.9)


def honey(n=32):
    x, y = grid(n)
    r = np.sqrt(x * x + ((y + 0.15) * 1.1) ** 2)
    a = np.clip((0.75 - r) * 8, 0, 1)
    hl = np.exp(-((x + 0.25) ** 2 + (y + 0.3) ** 2) * 30)
    s = np.clip(0.8 + hl, 0, 1)
    return rgba(a, (s, s, s))


def streaks_wind(w=128, h=32, seed=31):
    """Wind lines for a twister's wall: thin bright streaks along u, tileable."""
    rng = np.random.default_rng(seed)
    y, x = np.mgrid[0:h, 0:w].astype(np.float32)
    a = np.zeros((h, w), np.float32)
    for _ in range(14):
        cy, ph, ln = rng.uniform(0, h), rng.uniform(0, 1), rng.uniform(0.2, 0.6)
        u = ((x / w - ph) % 1.0)
        a += np.exp(-((y - cy) / 0.9) ** 2) * np.clip(1 - u / ln, 0, 1) * (u < ln)
    return rgba(np.clip(a, 0, 1))


def generated():
    save('soft', soft())
    save('ember', ember())
    save('streak', streak())
    save('smoke', smoke())
    save('dust', dust())
    save('band', band())
    save('shock', band(sharp=True, seed=6))
    save('energy', energy())
    save('beamcore', beamcore())
    save('arc', arcblade())
    save('droplet', droplet())
    save('bubble', bubble())
    save('petal', petal())
    save('leaf', leaf())
    save('shard', shard())
    save('rock', rock())
    save('rune', rune())
    save('hex', hexcell())
    save('star4', star4())
    save('ripple', ripple())
    save('scorch', scorch())
    save('sonic', sonic())
    save('feather', feather())
    save('spore', spore())
    save('honey', honey())
    save('windlines', streaks_wind())


if __name__ == '__main__':
    os.makedirs(OUT, exist_ok=True)
    ours()
    generated()
    if os.path.isdir(MODS):
        ported()
    else:
        print('no mods dir', MODS, '- ported sprites kept as they are')
        for f in glob.glob(os.path.join(OUT, 'cf_*.png')):
            im = Image.open(f)
            FRAMES[os.path.basename(f)[:-4]] = im.width // im.height
    os.makedirs(os.path.join(RES, 'vfx'), exist_ok=True)
    with open(os.path.join(RES, 'vfx', '_sprites.json'), 'w') as fh:
        json.dump(dict(sorted(FRAMES.items())), fh, indent=1)
    print(len(FRAMES), 'sprites')
