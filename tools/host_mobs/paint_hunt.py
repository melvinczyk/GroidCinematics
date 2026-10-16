"""Materials for the Hunt's mobs (Sky Lance, Seeker Drone): sampled from Legendary Monsters' own textures (read from libs/legendarymonsters-*.jar), so
the colours and the pixel work are the mod's: enderstone bricks, chiseled bricks, the Annihilation Lantern, the Flameborn Guard's dark cloth and the
Wandering Eye's iris. Same API as paint2: material(name, w, h, face, seed) -> (image, glowmask or None).
"""
import glob
import io
import os
import zipfile
import random

from PIL import Image

HEX = lambda s: tuple(int(s[i:i + 2], 16) for i in (1, 3, 5))
SHADOW, DEEP, DARK = HEX('#111111'), HEX('#132e37'), HEX('#18353e')
STONE, PLATE, MID = HEX('#24433b'), HEX('#2f584e'), HEX('#316364')
TEAL, GREEN, LIME, LEAF = HEX('#427367'), HEX('#579143'), HEX('#71ac49'), HEX('#88c35a')
SOFT, BRIGHT, PALE, WHITE = HEX('#659b7d'), HEX('#b5e45a'), HEX('#c0f09b'), HEX('#cbfcdd')




_JAR = (sorted(glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'libs', 'legendarymonsters-*.jar'))) or [None])[-1]
_CACHE = {}


def src(name):
    """A texture of the mod (path under assets/legendary_monsters/textures/) as RGBA."""
    if name not in _CACHE:
        with zipfile.ZipFile(_JAR) as z:
            _CACHE[name] = Image.open(io.BytesIO(z.read('assets/legendary_monsters/textures/' + name))).convert('RGBA')
    return _CACHE[name]


def tiled(im, box, w, h, rng):
    """w x h texels of the region box=(x, y, w, h) of im, repeated from a random start."""
    bx, by, bw, bh = box
    ox, oy = rng.randrange(bw), rng.randrange(bh)
    out = Image.new('RGBA', (w, h))
    px, sp = out.load(), im.load()
    for y in range(h):
        for x in range(w):
            px[x, y] = sp[bx + (x + ox) % bw, by + (y + oy) % bh]
    return out


def stone(w, h, face, rng):
    return tiled(src('block/enderstone_bricks.png'), (0, 0, 16, 16), w, h, rng)


def plate(w, h, face, rng):
    return tiled(src('block/chiseled_enderstone_bricks.png'), (0, 0, 16, 16), w, h, rng)


def smooth(w, h, face, rng):
    return tiled(src('block/smooth_enderstone.png'), (0, 0, 16, 16), w, h, rng)


def dark(w, h, face, rng):
    return tiled(src('entity/flameborn/flameborn_guard/flameborn_guard.png'), (42, 4, 12, 10), w, h, rng)


def _lit(im):
    """The glow mask of a face: its bright, green-lit texels."""
    g = Image.new('RGBA', im.size, (0, 0, 0, 0))
    gp, ip = g.load(), im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, gr, b, a = ip[x, y]
            if a and gr > 150 and gr > r - 20:
                gp[x, y] = (r, gr, b, 255)
    return g


def glow(w, h, face, rng):
    """The Annihilation Lantern's light."""
    im = tiled(src('block/annihilation_lantern.png'), (4, 4, 8, 8), w, h, rng)
    return im, im.copy()


def trim(w, h, face, rng):
    """The lantern's green frame."""
    im = tiled(src('block/annihilation_lantern.png'), (0, 0, 16, 2), w, h, rng)
    return im, None


def glass(w, h, face, rng):
    im = tiled(src('block/annihilation_lantern.png'), (5, 5, 6, 6), w, h, rng)
    g = im.copy()
    g.putalpha(110)
    im.putalpha(70)                                                  # the lens shows what is behind it
    return im, g


def iris(w, h, face, rng):
    """The Wandering Eye's own face (its 10 x 10 front), stretched to this face."""
    eye = src('entity/wandering_eye.png').crop((5, 43, 15, 53)).resize((w, h), Image.NEAREST)
    return eye, _lit(eye)


MATERIALS = {'stone': stone, 'plate': plate, 'smooth': smooth, 'dark': dark, 'trim': trim, 'glow': glow, 'glass': glass, 'iris': iris}


def material(name, w, h, face, seed):
    out = MATERIALS[name](w, h, face, random.Random(seed))
    if isinstance(out, tuple):
        im, gl = out
        if gl is not None and gl.getbbox() is None:
            gl = None
        return im, gl
    return out, None
