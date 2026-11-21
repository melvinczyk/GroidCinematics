#!/usr/bin/env python3
"""Attack props kit-bashed from the source mods' own effect art (docs/MOB_ART.md, owner 2026-11-12: an attack's effect comes from the mods'
effect textures and models, not from the beast's skin, and never from a generated painter).

Sources are read straight from the pack mods' jars (`FX_MODS`, default the test instance's mods folder): Antarchy's ice spike, Fallen King
crown, lucid bolt, fire ball; Cursed Fate's maximum meteor, lava hand and flame-pillar rock (docs/THIRD_PARTY.md).

    k = Kit('king_frost_lane', ['ice_spike'])
    k.bone('root'); k.group('b0', 'ice_spike', 'ice_spike', centre=(0, 20, 8))        # a source part as it is, its own UVs
    k.cube('root', [-8, -2, 0], [16, 2, 16], 'ice')                                     # a new cube, every face a source face cropped and sliced
    k.plane('f0', [-6, 0, 0], [12, 18], 'flame', glow='all')                            # a flat sheet (flames, smoke) from a source sprite
    k.write(anims)

Rules kept here: faces are cropped and nine-sliced, never scaled; every painted face is mirrored about its centre line; cube sizes are whole
pixels (draw a bigger prop with AntarchyProp's size, not bigger cubes); `pair` puts a mirrored twin across x = 0; `asymmetric()` lists any cube
that is neither centred nor twinned.
"""
import io
import json
import math
import os
import zipfile
import zlib

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
FX_MODS = os.environ.get('FX_MODS', os.path.expanduser('~/Documents/curseforge/minecraft/Instances/test/mods'))
JARS = {'ant': 'antarchy-forge-1.20.1-2.4.0.jar', 'cf': 'cursedfate-1.0.39.jar'}
A, C = 'assets/antarchy/', 'assets/cursedfate/'

# key: (jar, geo or None, texture, frame crop or None)
SOURCES = {
    'ice_spike': ('ant', A + 'geo/ice_spike.geo.json', A + 'textures/entity/king/ice_spike.png', None),
    'crown': ('ant', A + 'geo/fallen_king_crown.geo.json', A + 'textures/block/fallen_king_crown.png', None),
    'lucid_bolt': ('ant', A + 'geo/lucid_bolt.geo.json', A + 'textures/vfx/lucid_bolt.png', None),
    'lucid_impact': ('ant', A + 'geo/lucid_bolt_impact.geo.json', A + 'textures/vfx/lucid_bolt_impact.png', None),
    'meteor': ('cf', C + 'geo/maximummeteor.geo.json', C + 'textures/entities/maximummeteor.png', None),
    'lavahand': ('cf', C + 'geo/lavahand.geo.json', C + 'textures/entities/lavahand.png', None),
    'pillar_rock': ('cf', None, C + 'textures/entities/disasterflamespillars.png', None),
    'royal_sword': ('ant', None, A + 'textures/item/royal_guardian/royal_guardian_sword.png', None),
    'smoke': ('cf', None, C + 'textures/particle/whitesmoke.png', None),
    'fire2': ('cf', None, C + 'textures/particle/fire2.png', None),             # 60 upright flame frames, 64 x 64
    # the Queen's: Antarchy's dream sand and sandstone (her desert), its blood crystal (her glass)
    'dream_sand': ('ant', None, A + 'textures/block/dream_sand.png', None),
    'dream_sandstone': ('ant', None, A + 'textures/block/cut_dream_sandstone.png', None),
    'dream_chiseled': ('ant', None, A + 'textures/block/chiseled_dream_sandstone.png', None),
    'blood_crystal': ('ant', None, A + 'textures/block/blood_crystal_block.png', None),
}
for _i in range(7):     # the King's fire ball is a 7-frame strip; each frame is a source of its own
    SOURCES['fire_ball%d' % _i] = ('ant', A + 'geo/fire_ball.geo.json', A + 'textures/entity/king/fire_ball.png', (0, 128 * _i, 128, 128 * _i + 128))

_CACHE = {}


def _read(jar, path):
    key = (jar, path)
    if key not in _CACHE:
        with zipfile.ZipFile(os.path.join(FX_MODS, JARS[jar])) as z:
            _CACHE[key] = z.read(path)
    return _CACHE[key]


def src_tex(key):
    jar, _, tex, crop = SOURCES[key]
    im = Image.open(io.BytesIO(_read(jar, tex))).convert('RGBA')
    return im.crop(crop) if crop else im


def src_geo(key):
    jar, geo, _, _ = SOURCES[key]
    return json.loads(_read(jar, geo))['minecraft:geometry'][0]


def _face_rects(c):
    """(name, x, y, w, h, flip_x, flip_y) of each face a source cube shows, from box or per-face UVs."""
    uv = c.get('uv')
    w, h, d = [int(round(v)) for v in c['size']]
    if isinstance(uv, dict):
        out = []
        for n, f in uv.items():
            (u, v), (fw, fh) = f['uv'], f.get('uv_size', [0, 0])
            out.append((n, min(u, u + fw), min(v, v + fh), abs(int(fw)), abs(int(fh)), fw < 0, fh < 0))
        return out
    if not isinstance(uv, list):
        return []
    u, v = int(uv[0]), int(uv[1])
    return [('up', u + d, v, w, d, False, False), ('down', u + d + w, v, w, d, False, False), ('east', u, v + d, d, h, False, False),
            ('north', u + d, v + d, w, h, False, False), ('west', u + d + w, v + d, d, h, False, False), ('south', u + 2 * d + w, v + d, w, h, False, False)]


def _lum(p):
    return 0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]


def _sat(p):
    return max(p[:3]) - min(p[:3])


# Material libraries: which sources' painted faces a new cube of that material is cut from, and which faces qualify.
MATERIALS = {
    'magma': (['meteor', 'lavahand'], lambda f: True),
    'rock': (['pillar_rock'], lambda f: _mean(f, _sat) < 28),                   # the grey rock, not its lava window
    'rock_lava': (['pillar_rock'], lambda f: _mean(f, _sat) >= 28),
    'ice': (['ice_spike'], lambda f: _mean(f, _lum) < 235),                     # the painted ice, not the white impact flash
    'gold': (['royal_sword'], lambda f: _mean(f, _sat) > 70 and _frac(f, lambda p: _sat(p) < 70 or not p[0] >= p[1] >= p[2]) < 0.04),                   # the Royal Guardian's painted gold
    'flame': (['fire_ball%d' % i for i in range(7)], lambda f: f.width >= 30),  # the fire ball's flame sheets, not its white core
    'sand': (['dream_sand'], lambda f: True),
    'sandstone': (['dream_sandstone', 'dream_chiseled'], lambda f: True),
    'crystal': (['blood_crystal'], lambda f: True),
}


def _frac(f, test):
    px = [p for p in f.getdata() if p[3] > 0]
    return sum(1 for p in px if test(p)) / max(1, len(px))


def _mean(f, fn):
    px = [p for p in f.getdata() if p[3] > 0]
    return sum(fn(p) for p in px) / max(1, len(px))


_LIB = {}


def library(mat):
    """Every fully painted face (>= 3 px each way, no holes) of the material's sources; flames keep their alpha (they are sprites)."""
    if mat in _LIB:
        return _LIB[mat]
    keys, ok = MATERIALS[mat]
    out = []
    for key in keys:
        im = src_tex(key)
        if SOURCES[key][1] is None:     # a texture with no model of ours: its painted islands, cut in tiles
            out += _islands(im, 4 if key == 'royal_sword' else 16)
        else:
            for b in src_geo(key)['bones']:
                for c in b.get('cubes', []):
                    for n, x, y, w, h, fx, fy in _face_rects(c):
                        if w < 3 or h < 3:
                            continue
                        f = im.crop((x, y, x + w, y + h))
                        if fx:
                            f = f.transpose(Image.FLIP_LEFT_RIGHT)
                        if fy:
                            f = f.transpose(Image.FLIP_TOP_BOTTOM)
                        if mat != 'flame' and min(p[3] for p in f.getdata()) < 255:
                            continue
                        if mat == 'flame' and f.getbbox() is None:
                            continue
                        out.append(f)
    out = [f for f in out if ok(f)]
    if mat == 'flame':
        out = [g for g in (_flame_tail(f) for f in out) if g is not None]
    seen, uniq = set(), []
    for f in out:
        h = f.tobytes()
        if h not in seen:
            seen.add(h)
            uniq.append(f)
    if not uniq:
        raise RuntimeError('no faces for ' + mat)
    _LIB[mat] = uniq
    return uniq


def _flame_tail(f):
    """A fire ball sheet without its white-hot ball: the flame tail alone, its root (the end the ball was at) turned to the right."""
    white = [sum(1 for y in range(f.height) if f.getpixel((x, y))[3] > 0 and _lum(f.getpixel((x, y))) > 240) for x in range(f.width)]
    cols = [x for x, n in enumerate(white) if n > f.height // 6]
    if not cols:
        return f
    if sum(cols) / len(cols) < f.width / 2:          # the ball is on the left: keep what is right of it, root to the right
        g = f.crop((max(cols) + 1, 0, f.width, f.height)).transpose(Image.FLIP_LEFT_RIGHT)
    else:
        g = f.crop((0, 0, min(cols), f.height))
    return g if g.width >= 20 and g.getbbox() else None


def _islands(im, tile=16):
    """Opaque tiles of a texture whose faces are not described by a model we have."""
    out = []
    for y in range(0, im.height - tile + 1, tile):
        for x in range(0, im.width - tile + 1, tile):
            f = im.crop((x, y, x + tile * 2, y + tile * 2)) if x + tile * 2 <= im.width and y + tile * 2 <= im.height else im.crop((x, y, x + tile, y + tile))
            if min(p[3] for p in f.getdata()) == 255:
                out.append(f)
    return out


def _detail(f):
    px = [_lum(p) for p in f.getdata()]
    m = sum(px) / len(px)
    return sum((v - m) ** 2 for v in px) / len(px)


def _slice(f, w, h):
    """Fit a painted face to w x h keeping its painted rims (the four corners of the source, cropped, never scaled)."""
    hw, hh = (w + 1) // 2, (h + 1) // 2
    out = Image.new('RGBA', (w, h))
    out.paste(f.crop((0, 0, hw, hh)), (0, 0))
    out.paste(f.crop((f.width - (w - hw), 0, f.width, hh)), (hw, 0))
    out.paste(f.crop((0, f.height - (h - hh), hw, f.height)), (0, hh))
    out.paste(f.crop((f.width - (w - hw), f.height - (h - hh), f.width, f.height)), (hw, hh))
    return out


def _tile(f, w, h):
    out = Image.new('RGBA', (w, h))
    for ty in range(0, h, f.height):
        for tx in range(0, w, f.width):
            t = f
            if (tx // f.width) % 2:
                t = t.transpose(Image.FLIP_LEFT_RIGHT)
            if (ty // f.height) % 2:
                t = t.transpose(Image.FLIP_TOP_BOTTOM)
            out.paste(t, (tx, ty))
    return out


def pick(mat, w, h, salt, mirror=True):
    """A source face of the material at least w x h (among the most detailed near that size), sliced to fit; larger than any: tiled mirrored.
    Mirrored about its centre line unless mirror is False."""
    lib = library(mat)
    fits = [f for f in lib if f.width >= w and f.height >= h]
    if fits:
        fits.sort(key=lambda f: f.width * f.height)
        near = fits[:8]
        near.sort(key=_detail, reverse=True)
        f = near[salt % min(3, len(near))]
        if mat in INTERIOR and f.width >= 2 * w and f.height >= 2 * h:     # a small face from the middle of a big one (its rim is a frame)
            x0 = (f.width - w) // 4 + (salt >> 3) % max(1, (f.width - w) // 2)
            y0 = (f.height - h) // 4 + (salt >> 7) % max(1, (f.height - h) // 2)
            face = f.crop((x0, y0, x0 + w, y0 + h))
        else:
            face = _slice(f, w, h)
    else:
        big = sorted(lib, key=lambda f: f.width * f.height, reverse=True)[salt % min(3, len(lib))]
        face = _tile(big, w, h)
    if mat == 'flame':          # a flame is cropped, never sliced: its root end and the middle of its height, so it keeps its shape
        f = sorted(lib, key=lambda f: f.width * f.height)[salt % len(lib)]
        y0 = max(0, (f.height - h) // 2)
        face = Image.new('RGBA', (w, h))
        face.paste(f.crop((max(0, f.width - w), y0, f.width, y0 + min(h, f.height))), (max(0, w - f.width), 0))
        return face
    if mirror and w > 1:
        half = face.crop((0, 0, (w + 1) // 2, h))
        face.paste(half.transpose(Image.FLIP_LEFT_RIGHT), (w - half.width, 0))
    return face


INTERIOR = {'magma', 'gold'}
GLOW = {'sand': None, 'sandstone': None, 'crystal': 120, 'magma': 0, 'rock_lava': 150, 'flame': 0, 'ice': 215, 'gold': None, 'silver': None, 'rock': None, 'smoke': None}


def sprites(key, frame_w, frame_h=None):
    """The frames of a sprite strip or grid, each cropped to its painted box (smoke puffs, flames)."""
    im = src_tex(key)
    frame_h = frame_h or im.height
    out = []
    for y in range(0, im.height, frame_h):
        for x in range(0, im.width, frame_w):
            f = im.crop((x, y, x + frame_w, y + frame_h))
            if f.getbbox():
                out.append(f.crop(f.getbbox()))
    return out


class Kit:
    """One prop: an atlas holding the source textures its parts use, then rows of new cubes painted from the material libraries."""

    def __init__(self, name, sources=(), width=512, rows=256):
        self.name = name
        self.offs = {}
        place = []
        x = y = row = 0
        for key in sources:
            im = src_tex(key)
            if x + im.width > width:
                x, y, row = 0, y + row, 0
            place.append((key, im, (x, y)))
            self.offs[key] = (x, y)
            x += im.width
            row = max(row, im.height)
        self.top = y + row
        self.img = Image.new('RGBA', (width, self.top + rows), (0, 0, 0, 0))
        self.glow = Image.new('RGBA', self.img.size, (0, 0, 0, 0))
        for key, im, o in place:
            self.img.paste(im, o)
        self.w = width
        self.cx, self.cy, self.row = 0, self.top, 0
        self.bones = []
        self._salt = 0

    # ---- bones
    def bone(self, name, parent=None, pivot=(0, 0, 0), rotation=None):
        b = {'name': name, 'pivot': list(pivot), 'cubes': []}
        if parent:
            b['parent'] = parent
        if rotation:
            b['rotation'] = list(rotation)
        self.bones.append(b)
        return b

    def _b(self, bone):
        if isinstance(bone, dict):
            return bone
        for b in self.bones:
            if b['name'] == bone:
                return b
        return self.bone(bone, 'root' if bone != 'root' and any(x['name'] == 'root' for x in self.bones) else None)

    # ---- source parts, as they are
    def part(self, bone, key, sbone, idx, origin, rot=None, pivot=None, glow=None, mirror=False):
        """Source cube idx of bone sbone of key, its own size and UVs (moved onto our atlas), placed at origin. glow: copy its faces into the
        glow texture ('all' or a luminance threshold). mirror flips its paint left to right (box UV only)."""
        c0 = next(b for b in src_geo(key)['bones'] if b['name'] == sbone)['cubes'][idx]
        ox, oy = self.offs[key]
        uv = c0['uv']
        if isinstance(uv, dict):
            uv = {f: dict(d, uv=[d['uv'][0] + ox, d['uv'][1] + oy]) for f, d in uv.items()}
            if mirror:
                f2 = {}
                for n, d in uv.items():
                    n2 = {'east': 'west', 'west': 'east'}.get(n, n)
                    u, w = d['uv'][0], d['uv_size'][0]
                    f2[n2] = dict(d, uv=[u + w, d['uv'][1]], uv_size=[-w, d['uv_size'][1]])
                uv = f2
        else:
            uv = [uv[0] + ox, uv[1] + oy]
        c = {'origin': [round(v, 4) for v in origin], 'size': list(c0['size']), 'uv': uv}
        if c0.get('inflate'):
            c['inflate'] = c0['inflate']
        if isinstance(uv, list) and (bool(c0.get('mirror')) != bool(mirror)):
            c['mirror'] = True
        if rot:
            c['rotation'] = [round(v, 3) for v in rot]
            c['pivot'] = [round(v, 4) for v in (pivot or [origin[k] + c0['size'][k] / 2 for k in range(3)])]
        if glow is not None:
            for _, x, y, w, h, _, _ in _face_rects({'size': c0['size'], 'uv': uv}):
                self._glow_rect(x, y, w, h, glow)
        self._b(bone)['cubes'].append(c)
        return c

    def source_cubes(self, key, sbone):
        return next(b for b in src_geo(key)['bones'] if b['name'] == sbone)['cubes']

    def group(self, bone, key, sbone, centre, rot=None, glow=None, mirror=False, base=False):
        """Every cube of a source bone, moved so their box centres on centre (base: its bottom sits on centre's y); turned as one about centre;
        mirror flips the group across its own x centre."""
        cs = self.source_cubes(key, sbone)
        lo = [min(c['origin'][k] for c in cs) for k in range(3)]
        hi = [max(c['origin'][k] + c['size'][k] for c in cs) for k in range(3)]
        mid = [(lo[k] + hi[k]) / 2 for k in range(3)]
        if base:
            mid[1] = lo[1]
        out = []
        for i, c in enumerate(cs):
            o = [c['origin'][k] - mid[k] + centre[k] for k in range(3)]
            if mirror:
                o[0] = 2 * centre[0] - (o[0] + c['size'][0])
            out.append(self.part(bone, key, sbone, i, o, rot, centre if rot else None, glow, mirror))
        return out

    # ---- new cubes, painted from source faces
    def _slot(self, w, h, d):
        bw, bh = 2 * (w + d), d + h
        if self.cx + bw > self.w:
            self.cx, self.cy, self.row = 0, self.cy + self.row, 0
        if self.cy + bh > self.img.height:
            raise RuntimeError('%s: texture full at %s' % (self.name, (w, h, d)))
        u, v = self.cx, self.cy
        self.cx += bw
        self.row = max(self.row, bh)
        return u, v

    def cube(self, bone, origin, size, mat, rot=None, pivot=None, glow='default', inflate=0.0):
        """A new cube (whole-pixel size) whose six faces are cut from the material's source faces."""
        w, h, d = size
        assert all(float(v).is_integer() for v in size), '%s: cube sizes are whole pixels (%s)' % (self.name, size)
        w, h, d = int(w), int(h), int(d)
        u, v = self._slot(w, h, d)
        self._salt += 1
        salt = zlib.crc32(('%s %s %d' % (self.name, size, self._salt)).encode())
        g = GLOW[mat] if glow == 'default' else glow
        for n, x, y, fw, fh, _, _ in _face_rects({'size': size, 'uv': [u, v]}):
            if fw <= 0 or fh <= 0:
                continue
            face = pick(mat, fw, fh, salt + len(n))
            self.img.paste(face, (x, y))
            if g is not None:
                self._glow_rect(x, y, fw, fh, g)
        c = {'origin': [round(o, 4) for o in origin], 'size': [w, h, d], 'uv': [u, v]}
        if inflate:
            c['inflate'] = inflate
        if rot:
            c['rotation'] = [round(r, 3) for r in rot]
            c['pivot'] = [round(p, 4) for p in (pivot or [origin[0] + w / 2, origin[1], origin[2] + d / 2])]
        self._b(bone)['cubes'].append(c)
        return c

    def plane(self, bone, origin, size, mat, rot=None, pivot=None, glow='default', axis='z', image=None):
        """A flat sheet w x h facing z (axis 'x': facing x), both sides painted with one source sprite (cropped and sliced to fit, not mirrored:
        a flame keeps its shape). image: a given sprite instead of a library pick."""
        if size is None:
            size = image.size
        w, h = int(size[0]), int(size[1])
        if axis == 'z':
            sz = [w, h, 0]
            u, v = self._slot(w, h, 0)
            front, back = (u, v), (u + w, v)
        else:
            sz = [0, h, w]
            u, v = self._slot(0, h, w)
            front, back = (u, v + w), (u + w, v + w)
        self._salt += 1
        salt = zlib.crc32(('%s plane %s %d' % (self.name, size, self._salt)).encode())
        face = _slice(image, w, h) if image is not None else pick(mat, w, h, salt, mirror=False)
        self.img.paste(face, front)
        self.img.paste(face.transpose(Image.FLIP_LEFT_RIGHT), back)
        g = GLOW.get(mat) if glow == 'default' else glow
        if g is not None:
            self._glow_rect(front[0], front[1], w, h, g)
            self._glow_rect(back[0], back[1], w, h, g)
        c = {'origin': [round(o, 4) for o in origin], 'size': sz, 'uv': [u, v]}
        if rot:
            c['rotation'] = [round(r, 3) for r in rot]
            c['pivot'] = [round(p, 4) for p in (pivot or origin)]
        self._b(bone)['cubes'].append(c)
        return c

    def _glow_rect(self, x, y, w, h, g):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                if not (0 <= xx < self.img.width and 0 <= yy < self.img.height):
                    continue
                p = self.img.getpixel((xx, yy))
                if p[3] > 0 and (g == 'all' or g == 0 or _lum(p) >= g):
                    self.glow.putpixel((xx, yy), p)

    # ---- symmetry
    def pair(self, fn, bone_l, bone_r, origin, size, *a, rot=None, pivot=None, **kw):
        """fn (self.cube or self.plane) at origin on bone_l and its mirror across x = 0 on bone_r (rotation y and z negated)."""
        c1 = fn(bone_l, origin, size, *a, rot=rot, pivot=pivot, **kw)
        w = size[0]
        o2 = [-(origin[0] + w), origin[1], origin[2]]
        r2 = [rot[0], -rot[1], -rot[2]] if rot else None
        p2 = [-pivot[0], pivot[1], pivot[2]] if pivot else ([-c1['pivot'][0], c1['pivot'][1], c1['pivot'][2]] if rot else None)
        c2 = dict(c1, origin=[round(v, 4) for v in o2])
        if r2:
            c2['rotation'], c2['pivot'] = r2, [round(v, 4) for v in p2]
        c2['mirror'] = not c1.get('mirror', False)
        self._b(bone_r)['cubes'].append(c2)
        return c1, c2

    def asymmetric(self):
        cubes = [(b['name'], c) for b in self.bones for c in b['cubes']]
        key = lambda o, s: (round(o[0], 2), round(o[1], 2), round(o[2], 2), tuple(round(v, 2) for v in s))
        have = {key(c['origin'], c['size']) for _, c in cubes}
        return [(n, c['origin'], c['size']) for n, c in cubes
                if abs(c['origin'][0] + c['size'][0] / 2) > 0.01 and key([-(c['origin'][0] + c['size'][0]), c['origin'][1], c['origin'][2]], c['size']) not in have]

    # ---- output
    def crop(self):
        used = max(self.cy + self.row, self.top)
        h = max(16, -(-used // 16) * 16)
        self.img, self.glow = self.img.crop((0, 0, self.w, h)), self.glow.crop((0, 0, self.w, h))

    def geo(self):
        return {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {
            'identifier': 'geometry.' + self.name, 'texture_width': self.img.width, 'texture_height': self.img.height,
            'visible_bounds_width': 8, 'visible_bounds_height': 8, 'visible_bounds_offset': [0, 2, 0]}, 'bones': self.bones}]}

    def write(self, anims, family='antarchy'):
        self.crop()
        for sub, ext, data in (('geo', '.geo.json', self.geo()), ('animations', '.animation.json', {'format_version': '1.8.0', 'animations': anims})):
            d = os.path.join(RES, sub, family, 'prop')
            os.makedirs(d, exist_ok=True)
            json.dump(data, open(os.path.join(d, self.name + ext), 'w'), separators=(',', ':'))
        d = os.path.join(RES, 'textures', family, 'prop')
        self.img.save(os.path.join(d, self.name + '.png'))
        gp = os.path.join(d, self.name + '_glow.png')
        if self.glow.getbbox():
            self.glow.save(gp)
        elif os.path.exists(gp):
            os.remove(gp)


def ring(n, r, a0=0.0):
    """n points round a circle of radius r: (x, z, yaw degrees facing out)."""
    return [(math.sin(a0 + 2 * math.pi * i / n) * r, math.cos(a0 + 2 * math.pi * i / n) * r, math.degrees(a0 + 2 * math.pi * i / n)) for i in range(n)]
