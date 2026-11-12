#!/usr/bin/env python3
"""Dwemer Ruin miniboss variants, built in Blockbench (MCP plugin on :3000; tools/bb_mcp.py client).

Each variant is a Mebahel Dwarven model with parts added: the base geo plus new bones (parented to the base's), and the base texture
grown downwards with the new parts painted in the added rows. The merged model is imported into Blockbench, rendered there from several
angles, and exported from Blockbench (GeckoLib) with its texture to assets/groidcinematics/{geo,textures/entity}/delve/<id>.

  python3 tools/bb_dwemer.py base <name> <out.png>        render a base model (dwarven_sphere, dwarven_spider_guardian, ...)
  python3 tools/bb_dwemer.py sheet <variant> <out.png>    build the variant in Blockbench, render a sheet
  python3 tools/bb_dwemer.py export <variant>             build it and write geo + texture into the mod
"""
import copy
import json
import os
import random
import sys

from PIL import Image, ImageDraw

import bb_mcp

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets')
MEB = os.path.join(ASSETS, 'mebahelcreaturesdwarven')
OUT_GEO = os.path.join(ASSETS, 'groidcinematics', 'geo', 'delve')
OUT_TEX = os.path.join(ASSETS, 'groidcinematics', 'textures', 'entity', 'delve')
TMP = os.environ.get('DWEMER_TMP', '/tmp/bb_dwemer')
os.makedirs(TMP, exist_ok=True)

BASES = {
    'dwarven_sphere': ('geo/dwarven_sphere.geo.json', 'textures/entity/dwarven_sphere/dwarven_sphere_texture.png'),
    'dwarven_spider_guardian': ('geo/dwarven_spider_guardian.geo.json', 'textures/entity/dwarven_spider/dwarven_spider_guardian_texture.png'),
    'dwarven_spider': ('geo/dwarven_spider.geo.json', 'textures/entity/dwarven_spider/dwarven_spider_texture.png'),
    'dwarven_centurion': ('geo/dwarven_centurion.geo.json', 'textures/entity/dwarven_centurion/dwarven_centurion_new.png'),
}

# ---- materials: the Dwarven brass (sampled by eye from Mebahel's own textures), a dark iron, and the aetherial glow ----
MAT = {
    'brass': [(255, 214, 110), (240, 176, 52), (214, 140, 28), (168, 98, 16), (110, 60, 10)],
    'dark': [(150, 100, 40), (118, 74, 26), (92, 56, 18), (66, 38, 12), (40, 22, 8)],
    'steel': [(200, 196, 180), (160, 156, 142), (124, 120, 108), (92, 88, 80), (56, 54, 50)],
    'glow': [(220, 255, 255), (140, 240, 255), (80, 210, 245), (40, 160, 220), (20, 100, 170)],
    'ember': [(255, 240, 170), (255, 196, 80), (250, 140, 30), (200, 80, 20), (120, 40, 10)],
}


class Painter:
    """Grows a base texture downwards and hands out box-UV slots in the new rows, painting each with a material."""

    def __init__(self, base_png, extra_rows):
        b = Image.open(base_png).convert('RGBA')
        self.w = b.width
        self.top = b.height
        self.img = Image.new('RGBA', (b.width, b.height + extra_rows), (0, 0, 0, 0))
        self.img.paste(b, (0, 0))
        self.x, self.y, self.row_h = 0, self.top, 0
        self.rng = random.Random(7)

    def slot(self, size, mat):
        w, h, d = [max(1, int(round(s))) for s in size]
        bw, bh = 2 * (w + d), d + h
        if self.x + bw > self.w:
            self.x, self.y, self.row_h = 0, self.y + self.row_h, 0
        u, v = self.x, self.y
        if v + bh > self.img.height:
            raise RuntimeError('texture full: add extra rows')
        self.x += bw
        self.row_h = max(self.row_h, bh)
        self.paint(u, v, w, h, d, mat)
        return [u, v]

    def face(self, x0, y0, fw, fh, mat):
        if fw <= 0 or fh <= 0:
            return
        pal = MAT[mat]
        px = self.img.load()
        for yy in range(fh):
            for xx in range(fw):
                edge = xx == 0 or yy == 0 or xx == fw - 1 or yy == fh - 1
                if mat == 'glow':
                    c = pal[0] if (fw > 2 and fh > 2 and not edge) else pal[2]
                else:
                    r = self.rng.random()
                    c = pal[3] if edge else (pal[0] if r < 0.08 else pal[1] if r < 0.55 else pal[2])
                    if edge and (yy == 0 or xx == 0):
                        c = pal[2]
                px[x0 + xx, y0 + yy] = c + (255,)
        if mat in ('brass', 'dark', 'steel') and fw >= 4 and fh >= 4:      # rivets in the corners
            for cx, cy in ((1, 1), (fw - 2, 1), (1, fh - 2), (fw - 2, fh - 2)):
                px[x0 + cx, y0 + cy] = pal[0] + (255,)

    def paint(self, u, v, w, h, d, mat):
        self.face(u + d, v, w, d, mat)              # top
        self.face(u + d + w, v, w, d, mat)          # bottom
        self.face(u, v + d, d, h, mat)              # east
        self.face(u + d, v + d, w, h, mat)          # north
        self.face(u + d + w, v + d, d, h, mat)      # west
        self.face(u + 2 * d + w, v + d, w, h, mat)  # south


class Build:
    def __init__(self, base, extra_rows=64):
        geo, tex = BASES[base]
        self.geo = json.load(open(os.path.join(MEB, geo)))
        self.g = self.geo['minecraft:geometry'][0]
        self.p = Painter(os.path.join(MEB, tex), extra_rows)

    def bone(self, name, parent, pivot, rotation=None):
        b = {'name': name, 'parent': parent, 'pivot': list(pivot)}
        if rotation:
            b['rotation'] = list(rotation)
        self.g['bones'].append(b)
        b['cubes'] = []
        return b

    def cube(self, bone, origin, size, mat='brass', rotation=None, pivot=None, inflate=0):
        if isinstance(bone, str):
            bone = next(b for b in self.g['bones'] if b['name'] == bone)
        c = {'origin': list(origin), 'size': list(size), 'uv': self.p.slot(size, mat)}
        if inflate:
            c['inflate'] = inflate
        if rotation:
            c['rotation'] = list(rotation)
            c['pivot'] = list(pivot or [origin[i] + size[i] / 2 for i in range(3)])
        bone.setdefault('cubes', []).append(c)
        return c

    def hide(self, name):
        """Drop a base bone's cubes (the bone stays, so the base's animations still find it)."""
        for b in self.g['bones']:
            if b['name'] == name:
                b['cubes'] = []

    def scale(self, s):
        """Uniform model scale about the origin (used to shrink a base: the Arbiter is a smaller Centurion)."""
        for b in self.g['bones']:
            if 'pivot' in b:
                b['pivot'] = [v * s for v in b['pivot']]
            for c in b.get('cubes', []):
                c['origin'] = [v * s for v in c['origin']]
                c['size'] = [v * s for v in c['size']]
                if 'pivot' in c:
                    c['pivot'] = [v * s for v in c['pivot']]

    def finish(self, vid):
        self.g['description']['identifier'] = 'geometry.' + vid
        self.g['description']['texture_height'] = self.p.img.height
        gp = os.path.join(TMP, vid + '.geo.json')
        tp = os.path.join(TMP, vid + '.png')
        json.dump(self.geo, open(gp, 'w'), indent=1)
        self.p.img.save(tp)
        return gp, tp


# ---------------------------------------------------------------- the variants ----------------------------------------------------------------

def sphere_prime():
    """Dwarven Sphere Prime: both modes at once. A tower shield on the bow arm, pauldrons, a glowing aether core in the chest, twin exhaust
    stacks on the back, a crest on the head, a longer blade, and a spiked ram band round its ball."""
    b = Build('dwarven_sphere', 96)
    core = b.bone('prime_core', 'torso', [0, 30, -2.2])
    b.cube(core, [-2, 28, -7], [4, 4, 1.5], 'glow')
    b.cube(core, [-3, 27, -6.6], [6, 6, 1], 'dark')
    sh = b.bone('prime_shield', 'left_forearm', [-8, 22, -2.25])
    b.cube(sh, [-13.5, 15, -6], [2, 14, 9], 'brass')
    b.cube(sh, [-14, 20, -2.5], [1, 4, 2], 'glow')
    b.cube(sh, [-14.2, 16, -5], [1, 12, 1], 'dark')
    b.cube(sh, [-14.2, 16, 1], [1, 12, 1], 'dark')
    for side, x in (('r', 6.5), ('l', -12.5)):
        p = b.bone('prime_pauldron_' + side, 'right_arm' if side == 'r' else 'left_arm', [x + 3, 36, -2.25])
        b.cube(p, [x, 34, -5.5], [6, 4, 7], 'brass')
        b.cube(p, [x + 1, 38, -4.5], [4, 1.5, 5], 'dark')
    st = b.bone('prime_stacks', 'torso', [0, 34, 3])
    for x in (-4.5, 2):
        b.cube(st, [x, 30, 2.25], [2.5, 12, 2.5], 'dark')
        b.cube(st, [x - 0.5, 41, 1.75], [3.5, 1.5, 3.5], 'brass')
    cr = b.bone('prime_crest', 'head', [0, 46, -2])
    b.cube(cr, [-0.75, 46.5, -5.5], [1.5, 3, 7], 'brass')
    b.cube(cr, [-0.5, 48.5, -4], [1, 1.5, 3], 'glow')
    ram = b.bone('prime_ram', 'ball', [0, 9.5, 0])
    b.cube(ram, [-7.5, 8.5, -1.5], [15, 2.5, 3], 'dark')
    for x in (-5, 0, 5):
        b.cube(ram, [x - 0.75, 7.75, -3.25], [1.5, 1.5, 1.5], 'steel')
    return b


def spider_queen():
    """Brass Spider Queen: the Guardian carrying an assembly bay on its back (a brass vat with a hatch and two glowing inspection ports),
    welding arms over it, a crown of antenna rods, and an ember-lit forge mouth under its belly where workers drop out."""
    b = Build('dwarven_spider_guardian', 96)
    bay = b.bone('queen_bay', 'body', [0, 26, 2])
    b.cube(bay, [-7, 24.5, -4], [14, 9, 16], 'brass')
    b.cube(bay, [-6, 33.5, -3], [12, 2, 14], 'dark')
    b.cube(bay, [-3, 35.5, 0], [6, 2, 8], 'brass')
    b.cube(bay, [-7.6, 27, 0], [1, 4, 4], 'glow')
    b.cube(bay, [6.6, 27, 0], [1, 4, 4], 'glow')
    hatch = b.bone('queen_hatch', 'queen_bay', [0, 30, 12])
    b.cube(hatch, [-5, 25.5, 12], [10, 7, 1], 'dark')
    b.cube(hatch, [-1.5, 27.5, 12.6], [3, 3, 1], 'glow')
    for side, x in (('r', -9.5), ('l', 6.5)):
        w = b.bone('queen_welder_' + side, 'queen_bay', [x + 1.5, 33, 4])
        b.cube(w, [x, 33, 3], [3, 8, 2], 'dark', rotation=[-30, 0, 0], pivot=[x + 1.5, 33, 4])
        b.cube(w, [x + 0.5, 39, -2], [2, 2, 6], 'steel', rotation=[-30, 0, 0], pivot=[x + 1.5, 33, 4])
        b.cube(w, [x + 0.75, 39.25, -3], [1.5, 1.5, 1], 'ember', rotation=[-30, 0, 0], pivot=[x + 1.5, 33, 4])
    crown = b.bone('queen_crown', 'body', [0, 24, -12])
    for x, r in ((-3, -15), (0, 0), (3, 15)):
        b.cube(crown, [x - 0.5, 24, -14], [1, 7, 1], 'brass', rotation=[-20, 0, r], pivot=[x, 24, -13.5])
        b.cube(crown, [x - 1, 30.5, -14.5], [2, 2, 2], 'glow', rotation=[-20, 0, r], pivot=[x, 24, -13.5])
    belly = b.bone('queen_forge', 'body', [0, 14, 2])
    b.cube(belly, [-4, 12, -2], [8, 3, 10], 'dark')
    b.cube(belly, [-2.5, 11.6, 0], [5, 1, 6], 'ember')
    return b


def steam_ballista():
    """Steam Ballista: a Dwarven Spider grown into a siege engine. A ballista on a swivel over its body (stock, bow arms, string, a loaded
    bolt), a boiler behind with a stack and a pressure gauge, and anchor spikes it drives into the floor."""
    b = Build('dwarven_spider', 128)
    sw = b.bone('ballista_swivel', 'body', [0, 17, 0])
    b.cube(sw, [-2, 17, -2], [4, 2, 4], 'dark')
    st = b.bone('ballista', 'ballista_swivel', [0, 20, 0])
    b.cube(st, [-1.5, 19, -12], [3, 2, 18], 'brass')
    b.cube(st, [-11, 19.5, -10], [22, 1, 2], 'dark')
    b.cube(st, [-11.5, 19, -11], [2, 2, 3], 'brass')
    b.cube(st, [9.5, 19, -11], [2, 2, 3], 'brass')
    b.cube(st, [-10.5, 19.9, -7], [21, 0.25, 0.5], 'steel')
    b.cube(st, [-0.5, 21, -16], [1, 1, 20], 'steel')
    b.cube(st, [-1, 20.5, -18], [2, 2, 2], 'glow')
    bo = b.bone('ballista_boiler', 'body', [0, 14, 6])
    b.cube(bo, [-3.5, 9.5, 5.5], [7, 7, 6], 'brass')
    b.cube(bo, [1, 16.5, 8], [2, 6, 2], 'dark')
    b.cube(bo, [-3, 12, 11.5], [2, 2, 0.5], 'glow')
    for i, (x, z) in enumerate(((-5, -4), (5, -4), (-5, 5), (5, 5))):
        a = b.bone('ballista_anchor%d' % i, 'body', [x, 9, z])
        b.cube(a, [x - 0.5, 0, z - 0.5], [1, 9, 1], 'steel')
        b.cube(a, [x - 1, 7, z - 1], [2, 2, 2], 'dark')
    return b


def arbiter():
    """Dwarven Arbiter: a Centurion at two thirds the size, its axe arm swapped for a steam lance; a boiler on its back with two pipes
    feeding the lance and the mask, a grille in the mask, and a pressure gauge that glows before it vents."""
    b = Build('dwarven_centurion', 64)
    tank = b.bone('arbiter_tank', 'chest', [0, 45, 7])
    b.cube(tank, [-8, 36, 6], [16, 16, 7], 'brass')
    b.cube(tank, [-6, 38, 13], [12, 12, 1], 'dark')
    b.cube(tank, [-2, 52, 7], [4, 4, 4], 'dark')
    b.cube(tank, [-1.5, 42, 14], [3, 3, 1], 'glow')
    for x in (-8.5, 7):
        b.cube(tank, [x, 40, 3], [1.5, 1.5, 4], 'steel')
    lance = b.bone('arbiter_lance', 'left_forearm', [15.5, 20, 0])
    b.cube(lance, [12.5, 2, -3], [6, 15, 6], 'steel')
    b.cube(lance, [13.5, -12, -2], [4, 14, 4], 'dark')
    b.cube(lance, [14, -16, -1.5], [3, 4, 3], 'glow')
    b.cube(lance, [11.5, 14, -4], [8, 4, 8], 'brass')
    for y in (6, 10):
        b.cube(lance, [12, y, -3.5], [7, 1, 7], 'brass')
    mask = b.bone('arbiter_grille', 'head', [0, 58, -7])
    b.cube(mask, [-4, 55, -7.75], [8, 5, 0.5], 'dark')
    b.cube(mask, [-3, 60.5, -7.75], [2, 1.5, 0.5], 'glow')
    b.cube(mask, [1, 60.5, -7.75], [2, 1.5, 0.5], 'glow')
    b.hide('left_forearm')
    b.cube('left_forearm', [12, 17, -4], [7, 17, 8], 'brass')
    b.scale(0.68)
    return b


VARIANTS = {'sphere_prime': sphere_prime, 'spider_queen': spider_queen, 'steam_ballista': steam_ballista, 'arbiter': arbiter}


# ---------------------------------------------------------------- Blockbench ----------------------------------------------------------------

def ev(js):
    out = bb_mcp.tool('risky_eval', {'code': js})
    if out.startswith('[isError]') or out.startswith('ERROR'):
        raise RuntimeError(out[:800])
    return out


def load(geo_path, tex_path, name):
    ev('ModelProject.all.slice().forEach(p => { try { p.close(true); } catch (e) {} }); true')
    bb_mcp.tool('create_project', {'name': name, 'format': 'geckolib_model'})
    bb_mcp.tool('from_geo_json', {'geojson': geo_path})
    w, h = Image.open(tex_path).size
    bb_mcp.tool('create_texture', {'name': name + '.png', 'data': tex_path, 'width': w, 'height': h})
    ev('Texture.all.forEach(t => { t.use_as_default = true; }); Cube.all.forEach(c => c.applyTexture(Texture.all[0], true)); Canvas.updateAll(); true')


def shot(pos, target, size=520):
    os.environ['SHOT'] = 'dwemer_tmp'
    out = bb_mcp.tool('set_camera_angle', {'view': 'dw', 'position': pos, 'target': target, 'projection': 'perspective', 'fov': 40})
    for line in out.splitlines():
        if line.startswith('IMAGE '):
            return Image.open(line[6:]).convert('RGBA')
    raise RuntimeError('no image: ' + out[:300])


def sheet(out, title, mid, dist, front=-1):
    try:
        bb_mcp.tool('delete_offscreen_view', {'id': 'dw'})
    except Exception:
        pass
    bb_mcp.tool('create_offscreen_view', {'id': 'dw', 'width': 520, 'height': 520, 'antialias': True, 'copy_view': 'none'})
    d = dist
    f = front                                                       # the side the model faces in Blockbench (+z or -z)
    angles = [(0, mid + 0.1 * d, f * d * 1.05), (0.75 * d, mid + 0.3 * d, f * 0.75 * d), (-d * 1.05, mid + 0.15 * d, 0), (-0.6 * d, mid + 0.45 * d, -f * 0.8 * d)]
    tiles = [shot(list(p), [0, mid, 0]) for p in angles]
    W = sum(t.width for t in tiles)
    img = Image.new('RGBA', (W, tiles[0].height + 34), (34, 30, 28, 255))
    x = 0
    for t in tiles:
        img.alpha_composite(t, (x, 34))
        x += t.width
    ImageDraw.Draw(img).text((12, 10), title, fill=(255, 214, 110, 255))
    img.save(out)
    bb_mcp.tool('delete_offscreen_view', {'id': 'dw'})


FRAME = {'sphere_prime': (26, 70, 1), 'spider_queen': (16, 75, -1), 'steam_ballista': (11, 55, -1), 'arbiter': (26, 80, -1),
         'dwarven_sphere': (26, 70, 1), 'dwarven_spider_guardian': (16, 75, -1), 'dwarven_spider': (9, 45, -1), 'dwarven_centurion': (36, 110, -1)}


def main():
    cmd = sys.argv[1]
    if cmd == 'base':
        name, out = sys.argv[2], sys.argv[3]
        geo, tex = BASES[name]
        load(os.path.join(MEB, geo), os.path.join(MEB, tex), name)
        sheet(out, name, *FRAME[name])
    elif cmd in ('sheet', 'export'):
        vid = sys.argv[2]
        gp, tp = VARIANTS[vid]().finish(vid)
        load(gp, tp, vid)
        if cmd == 'sheet':
            sheet(sys.argv[3], vid, *FRAME[vid])
        else:
            os.makedirs(OUT_GEO, exist_ok=True)
            os.makedirs(OUT_TEX, exist_ok=True)
            print(bb_mcp.tool('geckolib_export_model', {'mode': 'compile', 'path': os.path.join(OUT_GEO, vid + '.geo.json'), 'overwrite': True,
                                                         'max_content_length': 0})[:300])
            Image.open(tp).save(os.path.join(OUT_TEX, vid + '.png'))


if __name__ == '__main__':
    main()
