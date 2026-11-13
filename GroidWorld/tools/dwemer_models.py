"""The Dwemer constructs' models (bedrock geometry; front is -z, feet at y 0), for tools/bb_dwemer.py.

Four minibosses are Mebahel Dwarven models with parts added (their base bones kept, so the base animations still drive them); six enemies
are built from nothing. Paint specs: tools/dwemer_paint.py."""
import json
import os

from dwemer_paint import Painter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MEB = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'mebahelcreaturesdwarven')

BASES = {
    'dwarven_sphere': ('geo/dwarven_sphere.geo.json', 'textures/entity/dwarven_sphere/dwarven_sphere_texture.png',
                       'animations/dwarven_sphere.animation.json'),
    'dwarven_spider_guardian': ('geo/dwarven_spider_guardian.geo.json', 'textures/entity/dwarven_spider/dwarven_spider_guardian_texture.png',
                                'animations/dwarven_spider_guardian.animation.json'),
    'dwarven_spider': ('geo/dwarven_spider.geo.json', 'textures/entity/dwarven_spider/dwarven_spider_texture.png',
                       'animations/dwarven_spider.animation.json'),
    'dwarven_centurion': ('geo/dwarven_centurion.geo.json', 'textures/entity/dwarven_centurion/dwarven_centurion_new.png',
                          'animations/dwarven_centurion.animation.json'),
}


class Build:
    def __init__(self, base=None, rows=128, width=128):
        self.base = base
        if base:
            geo, tex, _ = BASES[base]
            self.geo = json.load(open(os.path.join(MEB, geo)))
            self.p = Painter(os.path.join(MEB, tex), rows)
        else:
            self.geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {
                'identifier': 'geometry.unknown', 'texture_width': width, 'texture_height': rows,
                'visible_bounds_width': 4, 'visible_bounds_height': 4, 'visible_bounds_offset': [0, 1.5, 0]}, 'bones': []}]}
            self.p = Painter(None, rows, width)
        self.g = self.geo['minecraft:geometry'][0]

    def bone(self, name, parent, pivot, rotation=None):
        b = {'name': name, 'pivot': list(pivot), 'cubes': []}
        if parent:
            b['parent'] = parent
        if rotation:
            b['rotation'] = list(rotation)
        self.g['bones'].append(b)
        return b

    def cube(self, bone, origin, size, spec='brass', rotation=None, pivot=None, inflate=0):
        if isinstance(bone, str):
            bone = next(b for b in self.g['bones'] if b['name'] == bone)
        c = {'origin': list(origin), 'size': list(size), 'uv': self.p.slot(size, spec)}
        if inflate:
            c['inflate'] = inflate
        if rotation:
            c['rotation'] = list(rotation)
            c['pivot'] = list(pivot or [origin[i] + size[i] / 2 for i in range(3)])
        bone.setdefault('cubes', []).append(c)
        return c

    def pair(self, bone_l, bone_r, origin, size, spec='brass', rotation=None, pivot=None):
        """A cube on bone_l and its mirror image across x = 0 on bone_r (rotations about y and z flip sign)."""
        self.cube(bone_l, origin, size, spec, rotation, pivot)
        o = [-(origin[0] + size[0]), origin[1], origin[2]]
        r = [rotation[0], -rotation[1], -rotation[2]] if rotation else None
        pv = [-pivot[0], pivot[1], pivot[2]] if pivot else None
        self.cube(bone_r, o, size, spec, r, pv)

    def shift(self, dy):
        for b in self.g['bones']:
            b['pivot'][1] += dy
            for c in b.get('cubes', []):
                c['origin'][1] += dy
                if 'pivot' in c:
                    c['pivot'][1] += dy

    def hide(self, name):
        for b in self.g['bones']:
            if b['name'] == name:
                b['cubes'] = []

    def scale(self, s):
        for b in self.g['bones']:
            b['pivot'] = [v * s for v in b.get('pivot', [0, 0, 0])]
            for c in b.get('cubes', []):
                c['origin'] = [v * s for v in c['origin']]
                c['size'] = [v * s for v in c['size']]
                if 'pivot' in c:
                    c['pivot'] = [v * s for v in c['pivot']]

    def finish(self, vid, out_dir, bounds=(3, 3.5)):
        self.g['description']['identifier'] = 'geometry.' + vid
        self.g['description']['texture_height'] = self.p.crop()
        self.g['description']['visible_bounds_width'], self.g['description']['visible_bounds_height'] = bounds
        for b in self.g['bones']:
            if not b.get('cubes'):
                b.pop('cubes', None)
        gp = os.path.join(out_dir, vid + '.geo.json')
        tp = os.path.join(out_dir, vid + '.png')
        json.dump(self.geo, open(gp, 'w'), indent=1)
        self.p.img.save(tp)
        self.p.glow.save(os.path.join(out_dir, vid + '_glowmask.png'))
        return gp, tp


# ================================================================ minibosses ================================================================

def sphere_prime():
    """Dwarven Sphere Prime: bow and blade at once; a tower shield on the bow arm, a chest core, pauldrons, exhaust stacks, a crest, a ram band."""
    b = Build('dwarven_sphere', 96)
    core = b.bone('prime_core', 'torso', [0, 30, -2.2])
    b.cube(core, [-3, 27, -6.6], [6, 6, 1], 'dark/gear')
    b.cube(core, [-2, 28, -7.1], [4, 4, 1], 'glow/lens')
    shl = b.bone('prime_shield_l', 'left_forearm', [-8, 22, -2.25])
    shr = b.bone('prime_shield_r', 'right_forearm', [8, 22, -2.25])
    b.pair(shl, shr, [-12.5, 17, -5.5], [2, 11, 7], 'brass/glyph')
    b.pair(shl, shr, [-13, 17.5, -6], [1, 10, 1], 'dark/band')
    b.pair(shl, shr, [-13, 17.5, 1], [1, 10, 1], 'dark/band')
    b.pair(shl, shr, [-13.25, 21, -3], [1, 3, 2], 'glow/lens')
    pl = b.bone('prime_pauldron_l', 'left_arm', [-9.5, 36, -2.25])
    pr = b.bone('prime_pauldron_r', 'right_arm', [9.5, 36, -2.25])
    b.pair(pl, pr, [-12.5, 34, -5.5], [6, 4, 7], 'brass/plate')
    b.pair(pl, pr, [-11.5, 38, -4.5], [4, 1.5, 5], 'dark/band')
    st = b.bone('prime_stacks', 'torso', [0, 34, 3])
    b.pair(st, st, [-4.5, 30, 2.25], [2.5, 12, 2.5], 'steel/pipe')
    b.pair(st, st, [-5, 41, 1.75], [3.5, 1.5, 3.5], 'dark/band')
    cr = b.bone('prime_crest', 'head', [0, 46, -2])
    b.cube(cr, [-0.75, 46.5, -5.5], [1.5, 3, 7], 'brass/band')
    ram = b.bone('prime_ram', 'ball', [0, 9.5, 0])
    b.cube(ram, [-7.5, 8.5, -1.5], [15, 2.5, 3], 'dark/band')
    for x in (-5, 0, 5):
        b.cube(ram, [x - 0.75, 7.75, -3.25], [1.5, 1.5, 1.5], 'steel/smooth')
    return b


def spider_queen():
    """Brass Spider Queen: the Guardian carrying an assembly bay (hatch, inspection ports), welding arms, an antenna crown, a forge mouth."""
    b = Build('dwarven_spider_guardian', 112)
    bay = b.bone('queen_bay', 'body', [0, 26, 2])
    b.cube(bay, [-7, 24.5, -4], [14, 9, 16], 'brass/glyph')
    b.cube(bay, [-6, 33.5, -3], [12, 2, 14], 'dark/band')
    b.cube(bay, [-3, 35.5, 0], [6, 2, 8], 'brass/vent')
    b.cube(bay, [-7.6, 27, 0], [1, 4, 4], 'dark/plate')
    b.cube(bay, [6.6, 27, 0], [1, 4, 4], 'dark/plate')
    hatch = b.bone('queen_hatch', 'queen_bay', [0, 32.5, 12])
    b.cube(hatch, [-5, 25.5, 12], [10, 7, 1], 'dark/grille')
    b.cube(hatch, [-1.5, 27.5, 12.6], [3, 3, 1], 'glow/lens')
    for side, x in (('r', -9.5), ('l', 6.5)):
        w = b.bone('queen_welder_' + side, 'queen_bay', [x + 1.5, 33, 4])
        b.cube(w, [x, 33, 3], [3, 8, 2], 'dark/pipe', rotation=[-30, 0, 0], pivot=[x + 1.5, 33, 4])
        b.cube(w, [x + 0.5, 39, -2], [2, 2, 6], 'steel/pipe', rotation=[-30, 0, 0], pivot=[x + 1.5, 33, 4])
        b.cube(w, [x + 0.75, 39.25, -3], [1.5, 1.5, 1], 'ember/lens', rotation=[-30, 0, 0], pivot=[x + 1.5, 33, 4])
    crown = b.bone('queen_crown', 'body', [0, 24, -12])
    for x, r in ((-3, -15), (0, 0), (3, 15)):
        b.cube(crown, [x - 0.5, 24, -14], [1, 7, 1], 'brass/pipe', rotation=[-20, 0, r], pivot=[x, 24, -13.5])
        b.cube(crown, [x - 1, 30.5, -14.5], [2, 2, 2], 'brass/plate', rotation=[-20, 0, r], pivot=[x, 24, -13.5])
    belly = b.bone('queen_forge', 'body', [0, 14, 2])
    b.cube(belly, [-4, 12, -2], [8, 3, 10], 'dark/vent')
    b.cube(belly, [-2.5, 11.6, 0], [5, 1, 6], 'ember/lens')
    return b


def steam_ballista():
    """Steam Ballista: a Dwarven Spider as a siege engine: a swivel ballista with a loaded bolt, a boiler and stack, four anchor spikes."""
    b = Build('dwarven_spider', 128)
    sw = b.bone('ballista_swivel', 'body', [0, 17, 0])
    b.cube(sw, [-2.5, 17, -2.5], [5, 2, 5], 'dark/gear')
    st = b.bone('ballista', 'ballista_swivel', [0, 20, 0])
    b.cube(st, [-1.5, 19, -12], [3, 2, 18], 'brass/band')
    for k, (x0, w, z) in enumerate(((1.5, 4, -10.5), (5.5, 3.5, -9.75), (9, 2.5, -8.75))):      # each limb in three tapering, swept-back pieces
        b.pair(st, st, [x0, 19.4 + 0.1 * k, z], [w, 1.2 - 0.2 * k, 1.5 - 0.25 * k], 'dark/plate')
    b.pair(st, st, [10.5, 19.6, -8], [1, 0.8, 1], 'brass/plate')
    b.cube(st, [-11, 19.95, -7.75], [22, 0.25, 0.25], 'steel/pipe')
    bolt = b.bone('ballista_bolt', 'ballista', [0, 21.5, 0])
    b.cube(bolt, [-0.5, 21, -15], [1, 1, 19], 'steel/pipe')
    b.cube(bolt, [-0.5, 20.75, 3], [1, 1.5, 1.5], 'brass/plate')
    b.cube(bolt, [-1, 20.75, -16], [2, 1.5, 1], 'steel/plate')
    b.cube(bolt, [-0.5, 21, -17], [1, 1, 1], 'steel/plate')
    bo = b.bone('ballista_boiler', 'body', [0, 14, 6])
    b.cube(bo, [-3.5, 9.5, 5.5], [7, 7, 6], 'copper/plate')
    b.cube(bo, [-1, 16.5, 8], [2, 6, 2], 'steel/pipe')
    b.cube(bo, [-1, 12, 11.5], [2, 2, 0.5], 'glow/lens')
    for i, (x, z) in enumerate(((-5, -4), (5, -4), (-5, 5), (5, 5))):
        a = b.bone('ballista_anchor%d' % i, 'body', [x, 9, z])
        b.cube(a, [x - 0.5, 1, z - 0.5], [1, 8, 1], 'steel/pipe')
        b.cube(a, [x - 1, 7, z - 1], [2, 2, 2], 'dark/gear')
    return b


def arbiter():
    """Dwarven Arbiter: a two-thirds Centurion with a short steam lance below each fist, a rounded banded boiler with twin stacks on its
    back, and a grilled mask with a glowing gauge. Its arms (and their pauldrons) hang off the chest, not the body, so a lean or a twist
    carries them and nothing passes through the torso (docs/MOB_ART.md, rule 12)."""
    b = Build('dwarven_centurion', 128)
    bones = {x['name']: x for x in b.g['bones']}
    for arm in ('left_arm', 'right_arm'):
        bones[arm]['parent'] = 'chest'
    bones['left_shoulder']['parent'] = 'left_arm'
    bones['right_shoulder']['parent'] = 'right_arm'

    # the boiler: a rounded drum of crossing stacks, banded, on a saddle against the back plate
    tank = b.bone('arbiter_tank', 'chest', [0, 45, 7])
    b.cube(tank, [-5, 37, 6], [10, 16, 7], 'steel/plate')
    b.cube(tank, [-6, 38, 6.5], [12, 14, 6], 'steel/plate')
    b.cube(tank, [-4, 36, 7], [8, 18, 5], 'steel/plate')
    b.cube(tank, [-6.5, 40.5, 6.25], [13, 2, 6.5], 'brass/band')
    b.cube(tank, [-6.5, 47.5, 6.25], [13, 2, 6.5], 'brass/band')
    b.cube(tank, [-3, 53.5, 7.5], [6, 1.5, 3], 'steel/plate')                   # the drum's cap
    b.cube(tank, [-1.5, 43.5, 12.6], [3, 3, 0.5], 'glow/lens')                 # the gauge
    b.pair(tank, tank, [4.5, 40, 7], [1.5, 20, 1.5], 'steel/pipe')             # twin stacks, above the shoulders
    b.pair(tank, tank, [4, 59.5, 6.5], [2.5, 1.5, 2.5], 'dark/band')           # their caps
    b.pair(tank, tank, [4.25, 51, 6.75], [2, 1, 2], 'dark/band')               # their collars

    # the lances: a grip collar at the fist, a cone guard of two stacks, a shaft and a tapered point
    ll = b.bone('arbiter_lance_l', 'left_forearm', [15.5, 17, 0])
    lr = b.bone('arbiter_lance_r', 'right_forearm', [-15.5, 17, 0])
    b.pair(ll, lr, [12.5, 14.5, -3], [6, 3, 6], 'brass/band')
    b.pair(ll, lr, [11.5, 11.5, -4], [8, 3, 8], 'brass/plate')
    b.pair(ll, lr, [12.5, 9.5, -3], [6, 2, 6], 'brass/plate')
    b.pair(ll, lr, [14.5, 3, -1], [2, 6.5, 2], 'steel/pipe')
    b.pair(ll, lr, [14.75, 1, -0.75], [1.5, 2, 1.5], 'steel/plate')
    b.pair(ll, lr, [15, -0.5, -0.5], [1, 1.5, 1], 'steel/plate')

    # the mask: a grille over the mouth, two lit eye slits
    mask = b.bone('arbiter_grille', 'head', [0, 58, -7])
    b.cube(mask, [-4, 55, -7.75], [8, 5, 0.5], 'dark/grille')
    b.cube(mask, [-3, 60.5, -7.75], [2, 1.5, 0.5], 'glow/lens')
    b.cube(mask, [1, 60.5, -7.75], [2, 1.5, 0.5], 'glow/lens')
    return b                                   # drawn at 0.68 by its renderer: scaling cubes here would stretch their box UVs


# ================================================================ enemies ================================================================






# ================================================================ kit-bash: new enemies from Mebahel's own parts ================================================================
# A new enemy is assembled from the Dwarven automatons' cubes, each keeping its original box UV (so it carries Mebahel's own painted brass:
# the curved sheen, the fretwork, the glyphs) on an atlas of their textures. Only lenses and the odd small fitting are painted.

KIT_SRC = {  # name: (geo, texture, atlas offset)
    'cent': ('geo/dwarven_centurion.geo.json', 'textures/entity/dwarven_centurion/dwarven_centurion_new.png', (0, 0)),
    'sphere': ('geo/dwarven_sphere.geo.json', 'textures/entity/dwarven_sphere/dwarven_sphere_texture.png', (0, 256)),
    'guard': ('geo/dwarven_spider_guardian.geo.json', 'textures/entity/dwarven_spider/dwarven_spider_guardian_texture.png', (128, 256)),
    'spider': ('geo/dwarven_spider.geo.json', 'textures/entity/dwarven_spider/dwarven_spider_texture.png', (0, 384)),
}
ATLAS = os.path.join(os.environ.get('DWEMER_TMP', '/tmp/bb_dwemer'), 'kit_atlas.png')


def kit_atlas():
    from PIL import Image
    os.makedirs(os.path.dirname(ATLAS), exist_ok=True)
    a = Image.new('RGBA', (256, 448), (0, 0, 0, 0))
    for geo, tex, off in KIT_SRC.values():
        im = Image.open(os.path.join(MEB, tex)).convert('RGBA')
        a.paste(im, off)
    a.save(ATLAS)
    return ATLAS


def kit_cube(src, bone, idx):
    g = json.load(open(os.path.join(MEB, KIT_SRC[src][0])))['minecraft:geometry'][0]
    b = next(b for b in g['bones'] if b['name'] == bone)
    return b['cubes'][idx]


class Kit(Build):
    """A model assembled from Mebahel parts: part() places a source cube (same size, same UVs) at a new origin, centred on x when cx is set."""

    def __init__(self, rows=64):
        self.base = None
        self.geo = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {
            'identifier': 'geometry.unknown', 'texture_width': 256, 'texture_height': 448,
            'visible_bounds_width': 4, 'visible_bounds_height': 4, 'visible_bounds_offset': [0, 1.5, 0]}, 'bones': []}]}
        self.g = self.geo['minecraft:geometry'][0]
        self.p = Painter(kit_atlas(), rows)

    def part(self, bone, src, sbone, idx, origin, rotation=None, pivot=None, centre_x=False):
        c0 = kit_cube(src, sbone, idx)
        size = list(c0['size'])
        o = list(origin)
        if centre_x:
            o[0] = -size[0] / 2
        off = KIT_SRC[src][2]
        uv = c0['uv']
        if isinstance(uv, dict):                      # per-face UVs (the Spider's): each face moved onto the atlas
            uv = {f: dict(d, uv=[d['uv'][0] + off[0], d['uv'][1] + off[1]]) for f, d in uv.items()}
        else:
            uv = [uv[0] + off[0], uv[1] + off[1]]
        c = {'origin': o, 'size': size, 'uv': uv}
        if c0.get('mirror'):
            c['mirror'] = True
        if rotation:
            c['rotation'] = list(rotation)
            c['pivot'] = list(pivot or [o[i] + size[i] / 2 for i in range(3)])
        if isinstance(bone, str):
            bone = next(b for b in self.g['bones'] if b['name'] == bone)
        bone['cubes'].append(c)
        return size

    def part_pair(self, bone_l, bone_r, src, sbone, idx, origin, rotation=None, pivot=None):
        """A part on bone_l at origin and its mirror across x = 0 on bone_r (mirrored UVs, so the paint mirrors too)."""
        size = self.part(bone_l, src, sbone, idx, origin, rotation, pivot)
        o = [-(origin[0] + size[0]), origin[1], origin[2]]
        r = [rotation[0], -rotation[1], -rotation[2]] if rotation else None
        pv = [-pivot[0], pivot[1], pivot[2]] if pivot else None
        self.part(bone_r, src, sbone, idx, o, r, pv)
        bone_r_obj = bone_r if not isinstance(bone_r, str) else next(b for b in self.g['bones'] if b['name'] == bone_r)
        c = bone_r_obj['cubes'][-1]
        if isinstance(c['uv'], dict):                 # per-face: swap the side faces and flip every face left to right
            f = {}
            for name, d in c['uv'].items():
                n = {'east': 'west', 'west': 'east'}.get(name, name)
                u, w = d['uv'][0], d['uv_size'][0]
                f[n] = dict(d, uv=[u + w, d['uv'][1]], uv_size=[-w, d['uv_size'][1]])
            c['uv'] = f
        else:
            c['mirror'] = not kit_cube(src, sbone, idx).get('mirror', False)


def kit_bone_cubes(src, sbone):
    g = json.load(open(os.path.join(MEB, KIT_SRC[src][0])))['minecraft:geometry'][0]
    return next(b for b in g['bones'] if b['name'] == sbone)['cubes']


def kit_group(b, bone, src, sbone, centre, rotation=None, flip=False):
    """Every cube of a source bone, moved so their bounding box centres on centre; turned as one about that centre when rotation is set;
    flip mirrors the group across its own x centre (mirrored UVs)."""
    cs = kit_bone_cubes(src, sbone)
    lo = [min(c['origin'][k] for c in cs) for k in range(3)]
    hi = [max(c['origin'][k] + c['size'][k] for c in cs) for k in range(3)]
    mid = [(lo[k] + hi[k]) / 2 for k in range(3)]
    for idx, c in enumerate(cs):
        o = [c['origin'][k] - mid[k] + centre[k] for k in range(3)]
        if flip:
            o[0] = 2 * centre[0] - (o[0] + c['size'][0])
        b.part(bone, src, sbone, idx, o, rotation, centre if rotation else None)
        if flip:
            bb = bone if not isinstance(bone, str) else next(x for x in b.g['bones'] if x['name'] == bone)
            bb['cubes'][-1]['mirror'] = not c.get('mirror', False)



def brass_roller():
    """Brass Roller: a brass ball between two of the Sphere's own wheels; it rolls and bounces, and to make a wall it plants four feet, swings its
    wheels forward as shields and raises its crest."""
    b = Kit(128)
    b.bone('root', None, [0, 0, 0])
    body = b.bone('body', 'root', [0, 6, 0])
    top = b.bone('shell_top', 'body', [0, 6, 0])
    b.cube(top, [-5, 6, -5], [10, 6, 10], 'brass/glyph')
    b.cube(top, [-6, 6, -4], [12, 5, 8], 'brass/plate')
    b.cube(top, [-4, 6, -6], [8, 5, 12], 'brass/plate')
    bot = b.bone('shell_bottom', 'body', [0, 6, 0])
    b.cube(bot, [-5, 0, -5], [10, 6, 10], 'brass/plate')
    b.cube(bot, [-6, 1, -4], [12, 5, 8], 'brass/plate')
    b.cube(bot, [-4, 1, -6], [8, 5, 12], 'brass/plate')
    b.cube(body, [-6.5, 5.25, -4.5], [13, 1.5, 9], 'dark/band')
    b.cube(body, [-4.5, 5.25, -6.5], [9, 1.5, 13], 'dark/band')
    core = b.bone('core', 'body', [0, 6, -6])
    b.cube(core, [-2, 4, -6.75], [4, 4, 1], 'glow/lens')
    for side, sx in (('l', 1), ('r', -1)):
        w = b.bone('wall_' + side, 'body', [sx * 6.5, 6, 0])
        kit_group(b, w, 'sphere', 'r_wheel', [sx * 8.25, 6, 0], flip=sx < 0)
    crest = b.bone('wall_top', 'body', [0, 12, 0])
    b.cube(crest, [-4.5, 11.75, -4.5], [9, 1.5, 9], 'brass/plate')
    b.cube(crest, [-3.5, 13.25, -3.5], [7, 0.5, 7], 'dark/vent')
    for name, x, z in (('leg_fl', 3, -3), ('leg_fr', -3, -3), ('leg_bl', 3, 3), ('leg_br', -3, 3)):
        lg = b.bone(name, 'body', [x, 4, z])
        b.cube(lg, [x - 1, 1, z - 1], [2, 3, 2], 'dark/pipe')
        b.cube(lg, [x - 1.5, 0, z - 1.5], [3, 1, 3], 'steel/plate')
    b.shift(3)                                  # the ball rides on its wheels: everything up by their extra radius
    return b


MODELS = {
    'sphere_prime': (sphere_prime, (3, 4)), 'spider_queen': (spider_queen, (4, 3)), 'steam_ballista': (steam_ballista, (3, 2.5)),
    'arbiter': (arbiter, (4, 5)), 'brass_roller': (brass_roller, (3, 2)),
}


def asymmetric(vid):
    """Our added cubes that are neither centred on x = 0 nor matched by a mirror twin (base-model cubes are not checked)."""
    make, _ = MODELS[vid]
    b = make()
    base = set()
    if b.base:
        g0 = json.load(open(os.path.join(MEB, BASES[b.base][0])))['minecraft:geometry'][0]
        base = {(bn['name'], json.dumps(c['origin'])) for bn in g0['bones'] for c in bn.get('cubes', [])}
    cubes = [(bn['name'], c) for bn in b.g['bones'] for c in bn.get('cubes', []) if (bn['name'], json.dumps(c['origin'])) not in base]
    key = lambda o, s: (round(o[0], 2), round(o[1], 2), round(o[2], 2), tuple(round(v, 2) for v in s))
    have = {key(c['origin'], c['size']) for _, c in cubes}
    bad = []
    for n, c in cubes:
        o, s = c['origin'], c['size']
        if abs(o[0] + s[0] / 2) < 0.01:
            continue
        if key([-(o[0] + s[0]), o[1], o[2]], s) not in have:
            bad.append((n, o, s))
    return bad


if __name__ == '__main__':
    for v in MODELS:
        print(v, asymmetric(v) or 'symmetric')
