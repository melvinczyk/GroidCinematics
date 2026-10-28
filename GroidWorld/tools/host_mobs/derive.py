"""Helvar's kept, made from the soldiers of his own castle in Block Factory's Bosses: the Soul Skeleton and the Soul Knight Wither
Skeleton. Their models, hand-painted textures and animations are read out of BFB's bytecode (bfb_java.py) and modified here,
not redrawn:

* the base texture is kept (optionally recoloured: 'wither' darkens the bone to charcoal for elites), eye sockets are lit cyan
  into the _glowmask;
* what we add (a tower shield, the great standard, a drum, scrolls, a ledger...) is appended as new bones/cubes, painted by
  paint2 in a palette sampled from BFB's own soul textures, into rows added below the base texture (its box UVs stay valid);
* parts can be removed (the sword a bearer no longer carries) or hidden;
* BFB's idle/walk/attack come across under our names; anims2.py adds every new move.

Coordinates are Bedrock (y up, front -Z). On the Soul Skeleton the arms are horizontal boxes turned +-90 degrees on Z; hand()
returns a bone at the fist whose cubes are given world-aligned (see Hand).

Needs libs/block_factorys_bosses-*.jar.
"""
import colorsys
import glob
import io
import json
import math
import os
import zipfile

from PIL import Image

import atlas
import bfb_java
import paint2

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
BFB = 'assets/block_factorys_bosses/'
PKG = 'net.unusual.block_factorys_bosses.client.'

MC_TEX = os.path.expanduser('~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar')
SOURCES = {   # name: (model class, animation class, texture, glow texture or None)
    'skeleton_horse': ('net.minecraft.client.model.HorseModel', None, 'mc:assets/minecraft/textures/entity/horse/horse_skeleton.png', None),
    'soul_skeleton': ('Modelsoul_skeleton', 'soul_skeletonAnimation', 'textures/entities/soul_skeleton.png', 'textures/entities/soul_skeleton_glow.png'),
    'soul_knight': ('Modelsoul_knight_wither_skeleton', 'soul_knight_wither_skeletonAnimation', 'textures/entities/soul_knight_wither_skeleton_sword.png', None),
}

# ramps sampled from BFB's soul_skeleton.png / soul_knight_wither_skeleton_sword.png (deep .. high)
BFB_RAMPS = {
    'BONE': [(64, 80, 80), (88, 104, 104), (112, 128, 128), (150, 172, 166), (192, 216, 208)],
    'WBONE': [(16, 18, 22), (26, 28, 32), (38, 42, 46), (56, 64, 70), (84, 96, 100)],
    'PLATE': [(10, 12, 16), (22, 24, 30), (34, 38, 44), (52, 60, 68), (90, 104, 110)],
    'IRON': [(12, 16, 22), (26, 30, 38), (40, 48, 56), (58, 70, 80), (96, 112, 118)],
    'CLOTH': [(8, 26, 28), (16, 40, 42), (22, 56, 58), (32, 72, 66), (48, 96, 88)],
    'TEAL': [(12, 36, 38), (20, 54, 54), (30, 76, 72), (48, 110, 100), (80, 150, 138)],
    'SOUL': [(24, 120, 140), (40, 170, 184), (64, 216, 216), (152, 248, 248), (216, 252, 252)],
}


def bfb_palette():
    """paint2 draws in BFB's soul colours from here on."""
    for k, v in BFB_RAMPS.items():
        setattr(paint2, k, v)


def jar():
    return zipfile.ZipFile(glob.glob(os.path.join(ROOT, '..', 'libs', 'block_factorys_bosses-*.jar'))[0])


def ramp_at(ramp, k):
    k = max(0.0, min(1.0, k)) * (len(ramp) - 1)
    i = min(len(ramp) - 2, int(k))
    f = k - i
    return tuple(int(ramp[i][c] * (1 - f) + ramp[i + 1][c] * f) for c in range(3))


def recolour(tex, palette):
    """'wither': the pale bone goes charcoal (BFB's own wither-knight greys), everything else is kept."""
    if not palette:
        return tex
    px = tex.load()
    for y in range(tex.height):
        for x in range(tex.width):
            r, g, b, a = px[x, y]
            if not a:
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if palette == 'wither' and v > 0.36 and s < 0.3:                  # bone
                px[x, y] = ramp_at(BFB_RAMPS['WBONE'], (v - 0.36) / 0.55) + (a,)
            elif palette == 'soul':                                           # vanilla bone into the castle's soul-bleached bone
                px[x, y] = ramp_at(BFB_RAMPS['BONE'] if v > 0.3 else BFB_RAMPS['WBONE'], (v - 0.3) / 0.65 if v > 0.3 else v / 0.3) + (a,)
    return tex


def face_rect(cube, face):
    """The pixel rectangle of one face of a box-UV cube."""
    u, v = cube['uv']
    w, h, d = (math.ceil(s - 1e-6) for s in cube['size'])
    return {'north': (u + d, v + d, w, h), 'south': (u + 2 * d + w, v + d, w, h), 'east': (u, v + d, d, h),
            'west': (u + d + w, v + d, d, h), 'up': (u + d, v, w, d), 'down': (u + d + w, v, w, d)}[face]


# ---------------------------------------------------------------- rotations (Blockbench: internal = [-x, -y, z] of the file, Euler order ZYX)

def _q_axis(axis, a):
    h = a / 2
    s = math.sin(h)
    return (math.cos(h), s * (axis == 0), s * (axis == 1), s * (axis == 2))


def _qmul(a, b):
    w1, x1, y1, z1 = a
    w2, x2, y2, z2 = b
    return (w1 * w2 - x1 * x2 - y1 * y2 - z1 * z2, w1 * x2 + x1 * w2 + y1 * z2 - z1 * y2,
            w1 * y2 - x1 * z2 + y1 * w2 + z1 * x2, w1 * z2 + x1 * y2 - y1 * x2 + z1 * w2)


def _qinv(q):
    return (q[0], -q[1], -q[2], -q[3])


def quat(file_deg):
    """A Bedrock-file rotation (degrees) as the quaternion Blockbench/GeckoLib apply (Rz * Ry * Rx on internal angles)."""
    x, y, z = (math.radians(v) for v in file_deg)
    ix, iy, iz = -x, -y, z
    return _qmul(_qmul(_q_axis(2, iz), _q_axis(1, iy)), _q_axis(0, ix))


def euler(q):
    """Back to Bedrock-file degrees (ZYX decomposition)."""
    w, x, y, z = q
    # rotation matrix
    m00 = 1 - 2 * (y * y + z * z); m01 = 2 * (x * y - z * w); m02 = 2 * (x * z + y * w)
    m10 = 2 * (x * y + z * w); m11 = 1 - 2 * (x * x + z * z); m12 = 2 * (y * z - x * w)
    m20 = 2 * (x * z - y * w); m21 = 2 * (y * z + x * w); m22 = 1 - 2 * (x * x + y * y)
    iy = math.asin(max(-1.0, min(1.0, -m20)))
    if abs(m20) < 0.9999999:
        ix = math.atan2(m21, m22)
        iz = math.atan2(m10, m00)
    else:
        ix = 0.0
        iz = math.atan2(-m01, m11)
    return [round(-math.degrees(ix), 4), round(-math.degrees(iy), 4), round(math.degrees(iz), 4)]


class Hand:
    """A prop bone at the end of an arm. Cubes are given world-aligned, relative to the fist (x out to the mob's left, y up,
    z back); they are turned into the arm's own frame (the Soul Skeleton's arms are turned 90 degrees on Z)."""

    def __init__(self, d, name, arm, parent=None):
        self.d, self.name = d, name
        b = d.bones[arm]
        self.turn = 0
        mesh = d.bones.get(arm + '_mesh')
        p = b['pivot']
        if mesh:                                                                # a straightened arm: its cubes lie along X, turned down
            main = max(mesh['cubes'], key=lambda c: c['size'][0] * c['size'][1] * c['size'][2])
            o, s = main['origin'], main['size']
            far = o[0] + s[0] if abs(o[0] + s[0] - p[0]) > abs(o[0] - p[0]) else o[0]
            self.pivot = [p[0], p[1] - abs(far - p[0]) + 1.5, o[2] + s[2] / 2]
        else:                                                                   # an upright arm: the fist is at its bottom
            main = max(b['cubes'], key=lambda c: c['size'][0] * c['size'][1] * c['size'][2])
            o, s = main['origin'], main['size']
            self.pivot = [o[0] + s[0] / 2, o[1] + 1.5, o[2] + s[2] / 2]
        d.bone(name, parent or arm, [round(v, 3) for v in self.pivot])

    def local(self, x, y):
        """World offset -> the arm's unrotated frame (Bedrock Z turns +90 carry local +x to world -y)."""
        for _ in range(self.turn % 4):
            x, y = -y, x
        return x, y

    def cube(self, origin, size, mat, inflate=0.0):
        a = self.local(origin[0], origin[1])
        b = self.local(origin[0] + size[0], origin[1] + size[1])
        lo = [min(a[0], b[0]), min(a[1], b[1])]
        sz = [abs(a[0] - b[0]), abs(a[1] - b[1])]
        mat2 = mat
        if self.turn % 2 and isinstance(mat, dict):                             # the faces turn with it
            m = dict(mat)
            ud = {'up': m.get('east', m.get('*')), 'down': m.get('west', m.get('*'))} if self.turn == 1 else \
                 {'up': m.get('west', m.get('*')), 'down': m.get('east', m.get('*'))}
            ew = {'east': m.get('down', m.get('*')), 'west': m.get('up', m.get('*'))} if self.turn == 1 else \
                 {'east': m.get('up', m.get('*')), 'west': m.get('down', m.get('*'))}
            m.update(ud)
            m.update(ew)
            mat2 = m
        P = self.pivot
        return self.d.cube(self.name, [P[0] + lo[0], P[1] + lo[1], P[2] + origin[2]], [sz[0], sz[1], size[2]], mat2, inflate)


class Derived:
    def __init__(self, ident, source, palette=None):
        self.ident, self.source = ident, source
        model, anim, tex, glow = SOURCES[source]
        z = jar()
        if model.startswith('net.minecraft.'):
            self.geo = bfb_java.to_geo(model, ident, 'createBodyMesh(net.minecraft.client.model.geom.builders.CubeDeformation)',
                                       {0: 'new CubeDeformation(0.0F)'}, (64, 64))['minecraft:geometry'][0]
        else:
            self.geo = bfb_java.to_geo(PKG + 'model.' + model, ident)['minecraft:geometry'][0]
        tw, th = self.geo['description']['texture_width'], self.geo['description']['texture_height']
        t = Image.open(io.BytesIO(zipfile.ZipFile(MC_TEX).read(tex[3:]) if tex.startswith('mc:') else z.read(BFB + tex))).convert('RGBA')
        if t.size != (tw, th):
            t = t.resize((tw, th), Image.NEAREST) if t.width < tw else t.crop((0, 0, tw, th))
        self.tex = recolour(t, palette)
        self.glow = Image.new('RGBA', (tw, th), (0, 0, 0, 0))
        if glow:
            g = Image.open(io.BytesIO(z.read(BFB + glow))).convert('RGBA')
            self.glow.alpha_composite(g if g.size == (tw, th) else g.resize((tw, th), Image.NEAREST))
        self.anims = bfb_java.to_anims(PKG + 'animation.' + anim, ident) if anim else {}
        self.bones = {b['name']: b for b in self.geo['bones']}
        for arm in ('left_arm', 'right_arm'):
            if arm in self.bones:
                self.straighten(arm)
        bfb_palette()
        self.extra = atlas.Model(ident, tw)
        self.scale = 1.0

    # ---------------------------------------------------------------- the base

    def cubes(self, bone):
        return self.bones[bone].get('cubes', [])

    def drop(self, bone):
        """Removes a bone's cubes and its children's (the bones stay, so the base animations still find them)."""
        names = {bone}
        changed = True
        while changed:
            changed = False
            for b in self.geo['bones']:
                if b.get('parent') in names and b['name'] not in names:
                    names.add(b['name'])
                    changed = True
        for n in names:
            self.bones[n].pop('cubes', None)

    def paint_face(self, bone, i, face, fn):
        fn(self.tex, self.glow, face_rect(self.cubes(bone)[i], face))

    def eyes(self, bone='head', idx=0, rows=(0.35, 0.6)):
        """Lights the eye sockets: the darkest pixels in the eye band of the head's front face."""
        x0, y0, w, h = face_rect(self.cubes(bone)[idx], 'north')
        px, gp = self.tex.load(), self.glow.load()
        cand = []
        for y in range(y0 + int(h * rows[0]), y0 + int(h * rows[1])):
            for x in range(x0 + 1, x0 + w - 1):
                r, g, b, a = px[x, y]
                if a:
                    cand.append((r + g + b, x, y))
        cand.sort()
        col = paint2.SOUL[3]
        if getattr(self.extra, 'painter', None) == 'paint_soft':
            import paint_soft
            col = paint_soft.R['soul'][4]
        for _, x, y in cand[:4]:
            px[x, y] = col + (255,)
            gp[x, y] = col + (255,)

    def soft(self):
        """Gear is painted by paint_soft in ramps sampled from this body's own texture (so it looks like part of it)."""
        import paint_soft
        paint_soft.ramps_from(self.tex)
        self.extra.painter = 'paint_soft'
        return self

    def cage(self, bone='torso', inner=0, outer=1, rows=(0.08, 0.55), cols=(0.12, 0.88)):
        """Helvar's motif on a reused body: the soul he keeps, caged in its ribs. A window is opened in the armour layer (cube
        `outer`) over the chest so the base's own painted ribs (cube `inner`) show, and the dark gaps between them are filled
        with a soft soul light (into the _glowmask)."""
        import paint_soft
        px, gp = self.tex.load(), self.glow.load()
        cubes = self.cubes(bone)
        ix, iy, iw, ih = face_rect(cubes[inner], 'north')
        ox, oy, ow, oh = face_rect(cubes[outer], 'north') if outer is not None else (ix, iy, iw, ih)
        y0, y1 = int(oh * rows[0]), int(oh * rows[1])
        x0, x1 = int(ow * cols[0]), int(math.ceil(ow * cols[1]))
        for y in range(y0, y1):
            for x in range(x0, x1):
                if (y == y0 or y == y1 - 1) and (x == x0 or x == x1 - 1):
                    continue                                                   # round the window's corners
                if outer is not None:
                    px[ox + x, oy + y] = (0, 0, 0, 0)
                r, g, b, a = px[ix + x, iy + y]
                if a and 0.3 * r + 0.59 * g + 0.11 * b < 70:                    # a gap between the ribs: the soul behind it
                    k = 1 - abs((x - (x0 + x1) / 2) / max(1, (x1 - x0) / 2))
                    c = paint_soft.R['soul'][min(5, 1 + int(k * 3.5))]
                    px[ix + x, iy + y] = c + (255,)
                    gp[ix + x, iy + y] = c + (255,)

    def remove(self, *names):
        """Deletes bones (and their cubes) outright: parts of the base this mob does not have at all."""
        self.geo['bones'] = [b for b in self.geo['bones'] if b['name'] not in names]
        self.bones = {b['name']: b for b in self.geo['bones']}

    def merge(self, other, prefix, offset, parent):
        """Another base body (its recoloured texture, glow and bones) joined to this one: its texture goes below ours, its bones
        are renamed prefix+name, moved by offset and hung from our bone `parent`. Its animations are kept under the same prefix."""
        bw, bh = self.tex.size
        ow, oh = other.tex.size
        W, H = max(bw, ow), bh + oh
        for img in ('tex', 'glow'):
            t = Image.new('RGBA', (W, H), (0, 0, 0, 0))
            t.alpha_composite(getattr(self, img), (0, 0))
            t.alpha_composite(getattr(other, img), (0, bh))
            setattr(self, img, t)
        for b in other.geo['bones']:
            nb = json.loads(json.dumps(b))
            nb['name'] = prefix + b['name']
            nb['parent'] = prefix + b['parent'] if b.get('parent') else parent
            nb['pivot'] = [p + o for p, o in zip(b['pivot'], offset)]
            for c in nb.get('cubes', []):
                c['origin'] = [p + o for p, o in zip(c['origin'], offset)]
                c['uv'] = [c['uv'][0], c['uv'][1] + bh]
            self.geo['bones'].append(nb)
        self.bones = {b['name']: b for b in self.geo['bones']}
        self.geo['description']['texture_width'], self.geo['description']['texture_height'] = W, H
        self.extra.width = W
        self.merged = getattr(self, 'merged', {})
        self.merged[prefix] = other

    def straighten(self, arm):
        """An arm whose rest pose is turned (the Soul Skeleton's, 90 degrees on Z) gets an identity rest: its cubes (and children)
        move into a child bone arm+'_mesh' that keeps the turn, and every base keyframe on the arm is re-expressed so it looks
        exactly the same (q_new = q_rest+key * q_rest^-1). After this, an arm hangs straight and -X lifts it forward."""
        b = self.bones[arm]
        rest = b.get('rotation')
        if not rest or not any(rest):
            return
        mesh = {'name': arm + '_mesh', 'parent': arm, 'pivot': list(b['pivot']), 'rotation': rest}
        if b.get('cubes'):
            mesh['cubes'] = b.pop('cubes')
        del b['rotation']
        for o in self.geo['bones']:
            if o.get('parent') == arm:
                o['parent'] = arm + '_mesh'
        self.geo['bones'].insert(self.geo['bones'].index(b) + 1, mesh)
        self.bones = {x['name']: x for x in self.geo['bones']}
        qr = quat(rest)
        for a in self.anims.values():
            ch = a['bones'].get(arm, {}).get('rotation')
            if not ch:
                continue
            for k in ch.values():
                tot = [r + v for r, v in zip(rest, k['vector'])]
                k['vector'] = euler(_qmul(quat(tot), _qinv(qr)))

    # ---------------------------------------------------------------- additions

    def bone(self, name, parent, pivot, rotation=None):
        self.extra.bone(name, parent, pivot, rotation)
        return name

    def cube(self, bone, origin, size, mat, inflate=0.0, rotation=None, pivot=None):
        if bone in self.bones and bone not in self.extra.by:              # cubes added to one of the base's bones
            self.extra.bone(bone, None, self.bones[bone]['pivot'])
            self.extra.by[bone].attach = True
        return self.extra.cube(bone, origin, size, mat, inflate, rotation, pivot)

    def hand(self, name, arm, parent=None):
        return Hand(self, name, arm, parent)

    # ---------------------------------------------------------------- output

    def build(self):
        bw, bh = self.tex.size
        self.extra.pack()
        added = any(b.cubes for b in self.extra.bones)
        eh = self.extra.height if added else 0
        H = max(bw, 1 << max(4, math.ceil(math.log2(bh + eh))))
        tex = Image.new('RGBA', (bw, H), (0, 0, 0, 0))
        glow = Image.new('RGBA', (bw, H), (0, 0, 0, 0))
        tex.alpha_composite(self.tex, (0, 0))
        glow.alpha_composite(self.glow, (0, 0))
        bones = [json.loads(json.dumps(b)) for b in self.geo['bones']]
        if added:
            et, eg = self.extra.paint(None)
            tex.alpha_composite(et, (0, bh))
            glow.alpha_composite(eg, (0, bh))
            for b in self.extra.geo()['minecraft:geometry'][0]['bones']:
                for c in b.get('cubes', []):
                    for f in c['uv'].values():
                        f['uv'][1] += bh
                if getattr(self.extra.by[b['name']], 'attach', False):
                    target = next(x for x in bones if x['name'] == b['name'])
                    target['cubes'] = target.get('cubes', []) + b.get('cubes', [])
                else:
                    bones.append(b)
        desc = dict(self.geo['description'])
        desc.update({'identifier': 'geometry.' + self.ident, 'texture_width': bw, 'texture_height': H,
                     'visible_bounds_width': 6, 'visible_bounds_height': 7, 'visible_bounds_offset': [0, 3, 0]})
        return {'format_version': '1.12.0', 'minecraft:geometry': [{'description': desc, 'bones': bones}]}, tex, glow

    def base_anims(self):
        """BFB's animations, short name -> GeckoLib animation dict."""
        return {k.split('.')[-1]: json.loads(json.dumps(v)) for k, v in self.anims.items()}

    def write(self, sources, geo_dir, tex_dir):
        geo, tex, glow = self.build()
        os.makedirs(geo_dir, exist_ok=True)
        os.makedirs(tex_dir, exist_ok=True)
        with open(os.path.join(geo_dir, self.ident + '.geo.json'), 'w') as f:
            json.dump(geo, f, separators=(',', ':'))
        tex.save(os.path.join(tex_dir, self.ident + '.png'))
        glow.save(os.path.join(tex_dir, self.ident + '_glowmask.png'))
        self.width, self.height = tex.size
        return tex, glow

    # build2 prints these
    @property
    def bones_list(self):
        return self.geo['bones']


class Prop:
    """A built prop that is not a body (a War Banner): bones and cubes on the atlas engine, painted by paint_soft in ramps sampled
    from a base mob's texture so it belongs to the same host."""

    def __init__(self, ident, ramps_from='soul_knight', width=128):
        import paint_soft
        model, anim, tex, glow = SOURCES[ramps_from]
        t = Image.open(io.BytesIO(jar().read(BFB + tex))).convert('RGBA')
        paint_soft.ramps_from(t)
        self.ident = ident
        self.extra = atlas.Model(ident, width)
        self.extra.painter = 'paint_soft'

    def bone(self, name, parent, pivot, rotation=None):
        return self.extra.bone(name, parent, pivot, rotation)

    def cube(self, bone, origin, size, mat, inflate=0.0, rotation=None, pivot=None):
        return self.extra.cube(bone, origin, size, mat, inflate, rotation, pivot)

    def base_anims(self):
        return {}

    def write(self, sources, geo_dir, tex_dir):
        tex, glow = self.extra.write(None, geo_dir, tex_dir)
        self.width, self.height = tex.size
        return tex, glow

    @property
    def bones(self):
        return {b.name: b for b in self.extra.bones}

    @property
    def bones_list(self):
        return self.extra.bones
