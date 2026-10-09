"""The engine behind Helvar's host models: bones and cubes in Blockbench units (16 = a block, the model faces -Z like
every Bedrock/GeckoLib entity), each face given a *material*, packed into a per-face UV atlas and painted from the
pack's own textures (Jaden's Nether Expansion's soul slate, wither bone and soul fire; Block Factory's Helvar plate and
cloth). Writes a GeckoLib .geo.json, the texture and its _glowmask (GeckoLib's AutoGlowingGeoLayer).

Materials are plain names (see MATERIALS in paint.py); a cube can take one for every face or a dict per face
({'north': 'wskull_face', '*': 'wbone'}).
"""
import json
import math
import os

from PIL import Image

import paint

FACES = ('north', 'east', 'south', 'west', 'up', 'down')


def face_dims(size, face):
    x, y, z = size
    return {'north': (x, y), 'south': (x, y), 'east': (z, y), 'west': (z, y), 'up': (x, z), 'down': (x, z)}[face]


class Cube:
    def __init__(self, origin, size, mat, inflate=0.0, rotation=None, pivot=None, mirror=False, seed=0):
        self.origin, self.size, self.mat, self.inflate = list(origin), list(size), mat, inflate
        self.rotation, self.pivot, self.mirror, self.seed = rotation, pivot, mirror, seed
        self.uv = {}

    def mat_for(self, face):
        if isinstance(self.mat, dict):
            return self.mat.get(face, self.mat.get('*'))
        return self.mat


class Bone:
    def __init__(self, name, parent, pivot, rotation=None):
        self.name, self.parent, self.pivot, self.rotation = name, parent, list(pivot), rotation
        self.cubes = []


class Model:
    def __init__(self, ident, width=256):
        self.ident, self.width = ident, width
        self.bones, self.by = [], {}
        self._seed = 0

    def bone(self, name, parent, pivot, rotation=None):
        b = Bone(name, parent, pivot, rotation)
        self.bones.append(b)
        self.by[name] = b
        return name

    def cube(self, bone, origin, size, mat, inflate=0.0, rotation=None, pivot=None, mirror=False):
        self._seed += 1
        c = Cube(origin, size, mat, inflate, rotation, pivot, mirror, self._seed)
        self.by[bone].cubes.append(c)
        return c

    def pair(self, name, parent, pivot, rotation=None, build=None):
        """A bone on the right (+X is the model's left in Bedrock: name_l) and its mirror (name_r); build(bone, sx) adds cubes,
        sx = +1/-1, with x coordinates given for the +X side and mirrored by mx()."""
        out = []
        for side, sx in (('l', 1), ('r', -1)):
            rot = None if rotation is None else [rotation[0], rotation[1] * sx, rotation[2] * sx]
            piv = [pivot[0] * sx, pivot[1], pivot[2]]
            par = parent if not parent.endswith('_?') else parent[:-1] + side
            n = self.bone(name + '_' + side, par, piv, rot)
            if build:
                build(n, sx)
            out.append(n)
        return out

    # ---------------------------------------------------------------- packing + painting

    def _faces(self):
        for b in self.bones:
            for c in b.cubes:
                for f in FACES:
                    w, h = face_dims(c.size, f)
                    if w <= 0 or h <= 0 or c.mat_for(f) is None:
                        continue
                    yield c, f, max(1, math.ceil(w - 1e-6)), max(1, math.ceil(h - 1e-6))

    def pack(self):
        faces = sorted(self._faces(), key=lambda t: (-t[3], -t[2]))
        x = y = row = 0
        for c, f, w, h in faces:
            if x + w > self.width:
                x, y, row = 0, y + row, 0
            c.uv[f] = (x, y, w, h)
            x += w
            row = max(row, h)
        self.height = 1 << max(4, math.ceil(math.log2(max(16, y + row))))

    def paint(self, sources):
        tex = Image.new('RGBA', (self.width, self.height), (0, 0, 0, 0))
        glow = Image.new('RGBA', (self.width, self.height), (0, 0, 0, 0))
        for b in self.bones:
            for c in b.cubes:
                for f, (x, y, w, h) in c.uv.items():
                    if sources is None:                     # drawn by hand (paint2; bodies.py uses paint3)
                        import importlib
                        painter = importlib.import_module(getattr(self, 'painter', 'paint2'))
                        img, gl = painter.material(c.mat_for(f), w, h, f, c.seed * 7 + FACES.index(f))
                    else:
                        img, gl = paint.material(sources, c.mat_for(f), w, h, f, c.seed * 7 + FACES.index(f))
                    tex.alpha_composite(img, (x, y))
                    if gl is not None:
                        glow.alpha_composite(gl, (x, y))
        return tex, glow

    # ---------------------------------------------------------------- export

    def geo(self):
        bones = []
        for b in self.bones:
            o = {'name': b.name, 'pivot': b.pivot}
            if b.parent:
                o['parent'] = b.parent
            if b.rotation:
                o['rotation'] = b.rotation
            cubes = []
            for c in b.cubes:
                if not c.uv:
                    continue
                uv = {}
                for f, (x, y, w, h) in c.uv.items():
                    fw, fh = face_dims(c.size, f)
                    uv[f] = {'uv': [x, y + fh], 'uv_size': [fw, -fh]} if f == 'down' else {'uv': [x, y], 'uv_size': [fw, fh]}
                cc = {'origin': c.origin, 'size': c.size, 'uv': uv}
                if c.inflate:
                    cc['inflate'] = c.inflate
                if c.rotation:
                    cc['rotation'] = c.rotation
                    cc['pivot'] = c.pivot
                cubes.append(cc)
            if cubes:
                o['cubes'] = cubes
            bones.append(o)
        return {'format_version': '1.12.0', 'minecraft:geometry': [{
            'description': {'identifier': 'geometry.' + self.ident, 'texture_width': self.width, 'texture_height': self.height,
                            'visible_bounds_width': 6, 'visible_bounds_height': 5, 'visible_bounds_offset': [0, 2, 0]},
            'bones': bones}]}

    def write(self, sources, geo_dir, tex_dir):
        self.pack()
        tex, glow = self.paint(sources)
        os.makedirs(geo_dir, exist_ok=True)
        os.makedirs(tex_dir, exist_ok=True)
        with open(os.path.join(geo_dir, self.ident + '.geo.json'), 'w') as f:
            json.dump(self.geo(), f, separators=(',', ':'))
        tex.save(os.path.join(tex_dir, self.ident + '.png'))
        glow.save(os.path.join(tex_dir, self.ident + '_glowmask.png'))
        return tex, glow
