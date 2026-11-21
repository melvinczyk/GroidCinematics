"""Materials for the Hunt's mobs (Sky Lance, Seeker Drone), cut from Legendary Monsters' own textures (read from libs/legendarymonsters-*.jar).

Nothing here is a flat colour: every face is a crop of a real face of a real mob, so the cream plates with their nested squares and meanders, the
fluted green columns, the dark-cored square tiles, the Eye's iris and the black under-cloth keep the mod's own pixel work. A material is a name for
a cube of the source model: texture, its UV origin, and its size (w, h, d); a face of ours is the matching face of that cube, scaled (nearest) to fit.

    drifter_head    Flame Drifter's head 26x19x19: cream plates, nested squares, meander, a vent
    drifter_cannon  its cannon 10x23x10: fluted teal-green column, lime inlay
    drifter_core    its cannon's muzzle 6x8x8: dark-cored squares on cream
    drifter_ring    its ring 16x2x16: the thin lime wire frame
    eye_eye         Wandering Eye's face 10x10x5 (the slit iris)    eye_shell 10x4x10    eye_ring 20x4x20 (the wire ring)
    guard_cloth     Flameborn Guard's black body cloth 8x12x4
    lantern         Annihilation Lantern block (glows)
Same API as paint2: material(name, w, h, face, seed) -> (image, glowmask or None).
"""
import glob
import io
import os
import zipfile

from PIL import Image

_JAR = (sorted(glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'libs', 'legendarymonsters-*.jar'))) or [None])[-1]
_CACHE = {}
T = 'entity/flame_drifter/flame_drifter.png'
EYE = 'entity/wandering_eye.png'
GUARD = 'entity/flameborn/flameborn_guard/flameborn_guard.png'

MATERIALS = {
    'drifter_head': (T, 0, 0, 26, 19, 19),
    'drifter_cannon': (T, 64, 38, 10, 23, 10),
    'drifter_core': (T, 64, 71, 6, 8, 8),
    'drifter_ring': (T, 0, 38, 16, 2, 16),
    'eye_eye': (EYE, 0, 38, 10, 10, 5),
    'eye_shell': (EYE, 0, 24, 10, 4, 10),
    'eye_ring': (EYE, 0, 0, 20, 4, 20),
    'guard_cloth': (GUARD, 40, 0, 8, 12, 4),
}
GLOWING = {'lantern', 'eye_eye', 'drifter_core', 'drifter_ring'}


def src(name):
    """A texture of the mod (path under assets/legendary_monsters/textures/) as RGBA."""
    if name not in _CACHE:
        with zipfile.ZipFile(_JAR) as z:
            _CACHE[name] = Image.open(io.BytesIO(z.read('assets/legendary_monsters/textures/' + name))).convert('RGBA')
    return _CACHE[name]


def face_box(u, v, w, h, d, face):
    """The (x, y, w, h) of a box-mapped cube's face in its texture (Java box layout: north = front)."""
    return {'up': (u + d, v, w, d), 'down': (u + d + w, v, w, d), 'east': (u, v + d, d, h), 'north': (u + d, v + d, w, h),
            'west': (u + d + w, v + d, d, h), 'south': (u + 2 * d + w, v + d, w, h)}[face]


def lit(im):
    """The glow mask of a face: its bright, green-lit texels."""
    g = Image.new('RGBA', im.size, (0, 0, 0, 0))
    gp, ip = g.load(), im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, gr, b, a = ip[x, y]
            if a and gr > 150 and gr > r - 20:
                gp[x, y] = (r, gr, b, 255)
    return g


TONE, EASE = (0x2f, 0x58, 0x4e), 0.22        # the mod's teal; the share of it mixed into every non-glowing texel (the cream is the loudest)


def ease(im):
    """Lower the contrast a little: each opaque texel moves a fifth of the way to the teal. The glow mask is cut before this, from the original."""
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            if a:
                px[x, y] = (round(r + (TONE[0] - r) * EASE), round(g + (TONE[1] - g) * EASE), round(b + (TONE[2] - b) * EASE), a)
    return im


def material(name, w, h, face, seed):
    if name == 'lantern':
        im = src('block/annihilation_lantern.png').crop((3, 3, 13, 13)).resize((w, h), Image.NEAREST)
        return im, im.copy()
    tex, u, v, sw, sh, sd = MATERIALS[name]
    x, y, fw, fh = face_box(u, v, sw, sh, sd, face)
    im = src(tex).crop((x, y, x + fw, y + fh)).resize((w, h), Image.NEAREST)
    if face == 'down':
        im = im.transpose(Image.FLIP_TOP_BOTTOM)
    gl = lit(im) if name in GLOWING else None
    if gl is not None and gl.getbbox() is None:
        gl = None
    if name not in GLOWING:
        ease(im)
    return im, gl
