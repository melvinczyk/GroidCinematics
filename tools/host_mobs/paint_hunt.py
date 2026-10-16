"""Materials for the Hunt's mobs (Sky Lance, Seeker Drone), drawn only in the Annihilation palette sampled from Legendary Monsters 2.2.3
(the Pursuer, the Wandering Eye, the Flameborn Guard, enderstone bricks, the Annihilation Lantern). Low contrast, like the base textures.
Same API as paint2: material(name, w, h, face, seed) -> (image, glowmask or None).
"""
import random

from PIL import Image

HEX = lambda s: tuple(int(s[i:i + 2], 16) for i in (1, 3, 5))
SHADOW, DEEP, DARK = HEX('#111111'), HEX('#132e37'), HEX('#18353e')
STONE, PLATE, MID = HEX('#24433b'), HEX('#2f584e'), HEX('#316364')
TEAL, GREEN, LIME, LEAF = HEX('#427367'), HEX('#579143'), HEX('#71ac49'), HEX('#88c35a')
SOFT, BRIGHT, PALE, WHITE = HEX('#659b7d'), HEX('#b5e45a'), HEX('#c0f09b'), HEX('#cbfcdd')


def _img(w, h, fn):
    im = Image.new('RGBA', (w, h))
    px = im.load()
    for y in range(h):
        for x in range(w):
            px[x, y] = fn(x, y) + (255,)
    return im


def _jit(c, rng, k=4):
    d = rng.randint(-k, k)
    return tuple(max(0, min(255, v + d)) for v in c)


def stone(w, h, face, rng):
    """Enderstone brick: courses of two-tone teal blocks, dark mortar."""
    row = 4

    def f(x, y):
        if y % row == 0:
            return DEEP
        if (x + (y // row) * 3) % 8 == 0:
            return DARK
        return _jit(STONE if (x // 4 + y // row) % 3 else PLATE, rng, 3)
    return _img(w, h, f)


def plate(w, h, face, rng):
    """Smooth teal armour plate with a bevelled edge."""
    def f(x, y):
        if x in (0, w - 1) or y in (0, h - 1):
            return DARK
        if x in (1, w - 2) or y in (1, h - 2):
            return _jit(TEAL, rng, 2)
        return _jit(PLATE if (x + y) % 5 else MID, rng, 3)
    return _img(w, h, f)


def dark(w, h, face, rng):
    return _img(w, h, lambda x, y: _jit(SHADOW if (x * 7 + y * 3) % 11 else DEEP, rng, 2))


def trim(w, h, face, rng):
    """Green inlay lines like the Guard's trim; lightly lit."""
    def f(x, y):
        edge = x in (0, w - 1) or y in (0, h - 1)
        return _jit(GREEN if edge else LIME, rng, 3)
    im = _img(w, h, f)
    return im, _img(w, h, lambda x, y: (0, 0, 0)).convert('RGBA').point(lambda v: 0)


def glow(w, h, face, rng):
    """Lantern light: lime to pale, brightest in the middle. Full-bright through the glow mask."""
    cx, cy = (w - 1) / 2, (h - 1) / 2

    def f(x, y):
        d = max(abs(x - cx) / max(cx, .5), abs(y - cy) / max(cy, .5))
        return WHITE if d < .34 else PALE if d < .62 else BRIGHT if d < .9 else LEAF
    im = _img(w, h, f)
    return im, im.copy()


def glass(w, h, face, rng):
    """A lens: soft green with a darker rim; a faint glow."""
    cx, cy = (w - 1) / 2, (h - 1) / 2

    def f(x, y):
        d = max(abs(x - cx) / max(cx, .5), abs(y - cy) / max(cy, .5))
        return DARK if d > .9 else SOFT if d > .5 else _jit(LEAF, rng, 3)
    im = _img(w, h, f)
    g = im.copy()
    g.putalpha(110)
    return im, g


def iris(w, h, face, rng):
    """The Eye's face: sclera ring, green iris, a dark slit, a lit centre (as the Wandering Eye's)."""
    cx, cy = (w - 1) / 2, (h - 1) / 2

    def f(x, y):
        dx, dy = abs(x - cx) / max(cx, .5), abs(y - cy) / max(cy, .5)
        d = max(dx, dy)
        if d > .92:
            return DARK
        if d > .62:
            return SOFT
        if dx < .18:
            return SHADOW
        return LEAF if d > .35 else BRIGHT
    im = _img(w, h, f)
    g = _img(w, h, lambda x, y: (0, 0, 0))
    g.putalpha(0)
    gp, ip = g.load(), im.load()
    for y in range(h):
        for x in range(w):
            if ip[x, y][:3] in (LEAF, BRIGHT):
                gp[x, y] = ip[x, y]
    return im, g


MATERIALS = {'stone': stone, 'plate': plate, 'dark': dark, 'trim': trim, 'glow': glow, 'glass': glass, 'iris': iris}


def material(name, w, h, face, seed):
    out = MATERIALS[name](w, h, face, random.Random(seed))
    if isinstance(out, tuple):
        im, gl = out
        if gl is not None and gl.getbbox() is None:
            gl = None
        return im, gl
    return out, None
