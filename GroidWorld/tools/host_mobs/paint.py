"""Materials for Helvar's host, painted from the pack's own textures.

Jaden's Nether Expansion gives the bone, the soul fire and the slate; Block Factory's Helvar (knight_boss.png) gives the
black plate and the dark teal cloth of his court. Everything else is drawn in their palette: bevelled plate edges
lighter on top, a teal trim, cyan soul-light that glows (written to the _glowmask too).
"""
import random
import zipfile

from PIL import Image, ImageEnhance

NE = 'assets/netherexp/textures/block/'
BFB = 'assets/block_factorys_bosses/textures/'

# palette taken from knight_boss.png / soul_knight_wither_skeleton_sword.png
DARK, MID, EDGE, HI = (20, 23, 28), (33, 37, 44), (60, 68, 78), (98, 110, 120)
TEAL_D, TEAL, TEAL_L = (22, 64, 62), (38, 104, 98), (78, 160, 150)
CYAN, CYAN_L = (52, 214, 222), (170, 255, 250)
VOID = (6, 8, 10)


class Sources:
    def __init__(self, ne_jar, bfb_jar):
        self.ne, self.bfb = zipfile.ZipFile(ne_jar), zipfile.ZipFile(bfb_jar)
        self.cache = {}

    def img(self, key):
        if key in self.cache:
            return self.cache[key]
        jar, path, box = SOURCES[key]
        z = self.ne if jar == 'ne' else self.bfb
        im = Image.open(z.open(path)).convert('RGBA')
        if box:
            im = im.crop(box)
        elif im.height > im.width:          # an animated strip: its first frame
            im = im.crop((0, 0, im.width, im.width))
        self.cache[key] = im
        return im


SOURCES = {
    'wbone': ('ne', NE + 'wither_bone_block_side.png', None),
    'wbone_top': ('ne', NE + 'wither_bone_block_top.png', None),
    'wbones': ('ne', NE + 'stacked_wither_bones.png', None),
    'bone': ('ne', NE + 'bone_cortical.png', None),
    'bones': ('ne', NE + 'stacked_bones.png', None),
    'wskull_face': ('ne', NE + 'soul_burning_wither_skull_block.png', None),
    'wskull_side': ('ne', NE + 'wither_skull_block_side.png', None),
    'wskull_top': ('ne', NE + 'wither_skull_block_top.png', None),
    'skull_face': ('ne', NE + 'soul_burning_skull_block.png', None),
    'soulfire': ('ne', NE + 'soul_magma.png', None),
    'ecto': ('ne', NE + 'ectoplasm_still.png', None),
    'swirl': ('ne', NE + 'soul_swirls_cooldown.png', None),
    'slate_lit': ('ne', NE + 'chiseled_soul_slate_tiles_lit.png', None),
    'etched_lit': ('ne', NE + 'etched_soul_slate_tiles_lit.png', None),
    'stygian': ('ne', NE + 'stygian_soul_slate.png', None),
    'soulglass': ('ne', NE + 'soul_glass_lit.png', None),
    'candle': ('ne', NE + 'soul_candle_lit.png', None),
    'lesion': ('ne', NE + 'wraithing_lesion_inside.png', None),
    'plate': ('bfb', BFB + 'entity/knight_boss.png', (156, 62, 203, 94)),
    'plate_orn': ('bfb', BFB + 'entity/knight_boss.png', (112, 2, 178, 40)),
    'cloth': ('bfb', BFB + 'entity/knight_boss.png', (4, 104, 70, 160)),
}


def tile(src, w, h, rnd, scale=1):
    if scale != 1:
        src = src.resize((max(1, int(src.width * scale)), max(1, int(src.height * scale))), Image.NEAREST)
    ox, oy = rnd.randrange(src.width), rnd.randrange(src.height)
    out = Image.new('RGBA', (w, h))
    for y in range(-oy, h, src.height):
        for x in range(-ox, w, src.width):
            out.alpha_composite(src, (max(0, x), max(0, y)), (max(0, -x), max(0, -y)))
    return out


def fit(src, w, h):
    return src.resize((w, h), Image.NEAREST)


def bevel(im, light=1.35, dark=0.6, top=True):
    px = im.load()
    w, h = im.size

    def mul(p, k):
        return (min(255, int(p[0] * k)), min(255, int(p[1] * k)), min(255, int(p[2] * k)), p[3])

    if w > 2 and h > 2:
        for x in range(w):
            if top:
                px[x, 0] = mul(px[x, 0], light)
            px[x, h - 1] = mul(px[x, h - 1], dark)
        for y in range(h):
            px[0, y] = mul(px[0, y], light * 0.92)
            px[w - 1, y] = mul(px[w - 1, y], dark * 1.1)
    return im


def tint(im, col, k):
    """Pull every pixel k of the way toward col (keeps the source's light and dark)."""
    px = im.load()
    for y in range(im.height):
        for x in range(im.width):
            r, g, b, a = px[x, y]
            l = (r * 0.3 + g * 0.59 + b * 0.11) / 128
            px[x, y] = tuple(min(255, int(c * (1 - k) + t * l * k)) for c, t in ((r, col[0]), (g, col[1]), (b, col[2]))) + (a,)
    return im


def solid(w, h, col, rnd, noise=6):
    im = Image.new('RGBA', (w, h))
    px = im.load()
    for y in range(h):
        for x in range(w):
            n = rnd.randint(-noise, noise)
            px[x, y] = (max(0, min(255, col[0] + n)), max(0, min(255, col[1] + n)), max(0, min(255, col[2] + n)), 255)
    return im


def glow_of(im, thresh=None, cyan_only=False):
    """The glowing pixels of an image: all of it, or only the bright cyan ones."""
    g = Image.new('RGBA', im.size, (0, 0, 0, 0))
    src, dst = im.load(), g.load()
    for y in range(im.height):
        for x in range(im.width):
            r, gg, b, a = src[x, y]
            if a == 0:
                continue
            if cyan_only and not (b > 120 and gg > 110 and r < gg - 25):
                continue
            if thresh is not None and (r + gg + b) / 3 < thresh:
                continue
            dst[x, y] = (r, gg, b, a)
    return g


def tatter(im, rnd, depth=3):
    """Ragged bottom edge: cloth that has been through nine nights of war."""
    px = im.load()
    w, h = im.size
    for x in range(w):
        cut = rnd.randint(0, min(depth, h - 1))
        if rnd.random() < 0.25:
            cut = min(h - 1, cut + rnd.randint(1, depth))
        for y in range(h - cut, h):
            px[x, y] = (0, 0, 0, 0)
    return im


def plate(S, w, h, rnd, ornate=False):
    im = tile(S.img('plate_orn' if ornate else 'plate'), w, h, rnd)
    im = ImageEnhance.Brightness(im).enhance(1.25)
    return bevel(im, 1.9, 0.55)


def material(S, name, w, h, face, seed):
    """(texture, glow or None) for one face w x h of material `name`."""
    rnd = random.Random(seed)
    up = face == 'up'
    m = name
    if m == 'plate':
        return plate(S, w, h, rnd), None
    if m == 'plate_orn':
        return plate(S, w, h, rnd, True), None
    if m == 'plate_trim':                      # black plate with a teal band along its lower edge
        im = plate(S, w, h, rnd)
        if h >= 3 and face not in ('up', 'down'):
            band = solid(w, 1, TEAL, rnd, 8)
            im.paste(band, (0, h - 2))
            im.paste(solid(w, 1, TEAL_L, rnd, 6), (0, h - 3)) if h >= 6 else None
        return im, None
    if m == 'trim':
        im = solid(w, h, TEAL, rnd, 10)
        return bevel(im, 1.5, 0.6), None
    if m == 'dark':
        return bevel(solid(w, h, DARK, rnd, 4), 1.6, 0.7), None
    if m == 'void':
        return solid(w, h, VOID, rnd, 2), None
    if m == 'cloth':
        im = tile(S.img('cloth'), w, h, rnd)
        return im, None
    if m == 'cloth_tatter':
        im = tile(S.img('cloth'), w, h, rnd)
        if face not in ('up', 'down'):
            im = tatter(im, rnd, max(2, h // 5))
        return im, None
    if m == 'cloth_dark':
        im = ImageEnhance.Brightness(tile(S.img('cloth'), w, h, rnd)).enhance(0.55)
        if face not in ('up', 'down'):
            im = tatter(im, rnd, max(2, h // 6))
        return im, None
    if m in ('wbone', 'bone', 'wbones', 'bones'):
        src = S.img('wbone_top' if (m == 'wbone' and up) else m)
        im = tile(src, w, h, rnd)
        if m == 'wbone':
            im = ImageEnhance.Brightness(im).enhance(1.35)
        if m in ('bone', 'bones'):
            im = tint(ImageEnhance.Brightness(im).enhance(0.62), (120, 128, 124), 0.5)   # old bone, ash-grey
        if m in ('wbone', 'wbones'):
            im = tint(im, (150, 168, 180), 0.45)            # Nether wither bone, cooled to the grey of Helvar's court
        return bevel(im, 1.25, 0.7), None
    if m == 'wskull':                          # a whole wither skull: the burning face on the front
        if face == 'north':
            im = fit(S.img('wskull_face'), w, h)
            return im, glow_of(im, cyan_only=True)
        im = fit(S.img('wskull_top' if face in ('up', 'down') else 'wskull_side'), w, h)
        return ImageEnhance.Brightness(im).enhance(1.3), None
    if m == 'skull':                            # in shadow: only the eyes keep their light
        if face == 'north' and w < 9:           # too small for Nether Expansion's face: drawn by hand
            B, D, E = (96, 102, 100, 255), (14, 16, 18, 255), CYAN_L + (255,)
            rows = ['bbbbb', 'bEbEb', 'bbdbb', 'dbdbd', 'bdbdb']
            im = Image.new('RGBA', (w, h), B)
            g = Image.new('RGBA', (w, h), (0, 0, 0, 0))
            for y in range(h):
                for x in range(w):
                    c = rows[min(4, y * 5 // h)][min(4, x * 5 // w)]
                    im.putpixel((x, y), {'b': B, 'd': D, 'E': E}[c])
                    if c == 'E':
                        g.putpixel((x, y), E)
            return im, g
        if face == 'north':
            im = fit(S.img('skull_face'), w, h)
            g = glow_of(im, cyan_only=True)
            im = ImageEnhance.Brightness(im).enhance(0.55)
            im.alpha_composite(g)
            return im, g
        return bevel(tint(ImageEnhance.Brightness(tile(S.img('bone'), w, h, rnd)).enhance(0.5), (120, 128, 124), 0.5), 1.2, 0.7), None
    if m in ('soulfire', 'ecto', 'soulglass'):
        im = tile(S.img(m), w, h, rnd)
        return im, glow_of(im)
    if m == 'flame':                           # a sheet of soul fire, licking upward (alpha from soul swirls, colour from soul magma)
        shape = fit(S.img('swirl'), w, h)
        col = tile(S.img('ecto'), w, h, rnd)
        im = Image.new('RGBA', (w, h))
        sp, cp, ip = shape.load(), col.load(), im.load()
        for y in range(h):
            for x in range(w):
                if sp[x, y][3] > 0:
                    c = cp[x, y]
                    k = 0.55 + 0.45 * (1 - y / max(1, h - 1))
                    ip[x, y] = (int(c[0] * k), int(c[1] * k), int(c[2] * k), 255)
        return im, glow_of(im)
    if m in ('slate_lit', 'etched_lit'):        # Nether Expansion's soul slate, its red-brown stone turned to Helvar's cold grey
        im = tile(S.img(m), w, h, rnd)
        g = glow_of(im, cyan_only=True)
        px, gp = im.load(), g.load()
        for y in range(h):
            for x in range(w):
                if gp[x, y][3] == 0:
                    r, gg, b, a = px[x, y]
                    l = (r * 0.3 + gg * 0.59 + b * 0.11)
                    px[x, y] = (int(l * 0.62), int(l * 0.72), int(l * 0.8), a)
        return bevel(im, 1.4, 0.6), g
    if m == 'stygian':
        return tile(S.img('stygian'), w, h, rnd), None
    if m == 'eye':
        im = solid(w, h, CYAN_L, rnd, 3)
        return im, im.copy()
    if m == 'eye_dim':
        im = solid(w, h, CYAN, rnd, 8)
        return im, im.copy()
    if m == 'candle':
        im = fit(S.img('candle'), w, h)
        return im, glow_of(im, thresh=150)
    if m == 'chain':                           # dark iron links
        im = Image.new('RGBA', (w, h), (0, 0, 0, 0))
        px = im.load()
        for y in range(h):
            for x in range(w):
                link = (y // 2) % 2
                if (link == 0 and (x + y) % 2 == 0) or (link == 1 and x % max(1, w) in (0, w - 1)) or w <= 1:
                    px[x, y] = (54 + rnd.randint(0, 14), 58 + rnd.randint(0, 14), 66 + rnd.randint(0, 14), 255)
        return im, None
    if m == 'key':                             # an old key, tarnished bronze-teal
        return bevel(solid(w, h, (92, 112, 96), rnd, 10), 1.4, 0.6), None
    if m == 'seal':                            # Helvar's seal on a teal field: a closed eye over a key
        im = tile(S.img('cloth'), w, h, rnd)
        px = im.load()
        cx, cy = w // 2, h // 3
        for x in range(w):
            for y in range(h):
                dx, dy = (x - cx) / max(1, w * 0.36), (y - cy) / max(1, h * 0.14)
                if abs(dx * dx + dy * dy - 0.8) < 0.35 and y >= cy:      # the lower lid of a closed eye
                    px[x, y] = CYAN_L + (255,)
                if x == cx and cy + h * 0.18 < y < h * 0.85:            # the key's shaft
                    px[x, y] = (170, 200, 190, 255)
                if (x == cx + 1 or x == cx + 2) and h * 0.72 < y < h * 0.8:  # its bit
                    px[x, y] = (170, 200, 190, 255)
        return tatter(im, rnd, max(2, h // 6)), glow_of(im, cyan_only=True)
    raise KeyError(m)
