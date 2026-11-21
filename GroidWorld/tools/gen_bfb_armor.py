#!/usr/bin/env python3
"""Block Factory's Bosses armor: the Sandworm's head (a helm) and the Infernal Dragon's set (its two looks), built from the bosses' own
cubes and pixels, nothing painted.

  python tools/gen_bfb_armor.py [sandworm] [dragon] [dragon_bone]     (ARMOR_STEVE=loud: a player inside, as <set>_dbg)

Both rigs pose their parts through rotated ancestors (the Sandworm's segments are laid along z by a turned chain, the dragon's wings
and jaw hang off rotated bones), so `bake` carries every cube through its whole bone chain into model space as one cube with its own
rotation, where `gen_armor.even` would have to skip it. Writes what gen_armor.py writes for a set.
"""
import math
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_armor import Boss, Face, LIBS, Model, ROOT, even, seal  # noqa: E402

SEAL = seal()


def fill(faces):
    """Each face's see-through pixels taken from the nearest solid pixel of the same face (grown out a ring at a time), so a part
    worn over the skin is closed in its own colours where the boss leaves gaps; a face with nothing solid is tiled from the cube's most
    solid face (gen_armor.seal). The glow is left as it is."""
    out = {}
    for name, (img, glow) in faces.items():
        px = img.load()
        w, h = img.size
        if not any(px[x, y][3] >= 128 for x in range(w) for y in range(h)):
            out[name] = None
            continue
        img = img.copy()
        px = img.load()
        for x in range(w):
            for y in range(h):
                c = px[x, y]
                px[x, y] = c[:3] + (255,) if c[3] >= 128 else (0, 0, 0, 0)
        todo = [(x, y) for x in range(w) for y in range(h) if px[x, y][3] < 255]
        while todo:
            done, left = [], []
            for x, y in todo:
                near = [px[a, b] for a, b in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)) if 0 <= a < w and 0 <= b < h and px[a, b][3] == 255]
                (done if near else left).append((x, y, near[0] if near else None))
            if not done:
                break
            for x, y, c in done:
                px[x, y] = c
            todo = [(x, y) for x, y, _ in left]
        out[name] = (img, glow)
    full = [v for v in out.values() if v is not None]
    if full and any(v is None for v in out.values()):
        # an empty face is tiled from the cube's most solid face, itself filled first
        src = max(full, key=lambda fg: sum(1 for p in fg[0].getdata() if p[3] == 255))[0]
        for k, v in out.items():
            if v is None:
                img, glow = faces[k]
                tiled = Image.new('RGBA', img.size)
                for x in range(img.size[0]):
                    for y in range(img.size[1]):
                        tiled.putpixel((x, y), src.getpixel((x % src.size[0], y % src.size[1])))
                out[k] = (tiled, glow)
    return out

BFB = 'assets/block_factorys_bosses/'


def _mul(a, b):
    return [[sum(a[r][k] * b[k][c] for k in range(3)) for c in range(3)] for r in range(3)]


def _app(m, v):
    return [sum(m[r][k] * v[k] for k in range(3)) for r in range(3)]


def _euler(m):
    """The Bedrock rotation (degrees) whose matrix (Boss._rot: x and y negated, Z.Y.X) is m."""
    sy = max(-1.0, min(1.0, -m[2][0]))
    y = math.asin(sy)
    if abs(m[2][0]) < 0.9999:
        x = math.atan2(m[2][1], m[2][2])
        z = math.atan2(m[1][0], m[0][0])
    else:
        x, z = math.atan2(-m[1][2], m[1][1]), 0.0
    return [round(-math.degrees(x), 3), round(-math.degrees(y), 3), round(math.degrees(z), 3)]


class Baked:
    """Every cube of a boss in model space at rest, as Blockbench poses it (the MCP plugin on :3000; cached in tools/.cache/bfb):
    (bone, index, origin, size, rotation matrix, inflate, faces), where the cube is its Bedrock box [0, size] turned by the matrix and
    set down with its origin corner at `origin`."""

    def __init__(self, boss, geo, key):
        import json
        self.boss = boss
        self.fill = set()  # the bones worn right over the skin, whose see-through pixels are closed (fill)
        cache = os.path.join(ROOT, 'tools', '.cache', 'bfb', key + '.json')
        if not os.path.exists(cache):
            import bb_armor
            import zipfile
            jar = sorted(f for f in os.listdir(LIBS) if f.startswith('block_factorys_bosses') and f.endswith('.jar'))[-1]
            bb_armor.open_model(bb_armor.resolve(f'jar:{jar}!{geo}'), bb_armor.resolve(f'jar:{jar}!{boss.tex_path}'))
            out = bb_armor.ev("""(function(){scene.updateMatrixWorld(true);var out=[];Cube.all.forEach(function(c){var p=c.parent;
                var sib=p&&p.children?p.children.filter(function(x){return x instanceof Cube}):[];
                out.push({b:p&&p.name,i:sib.indexOf(c),from:c.from,to:c.to,o:c.origin,m:Array.from(c.mesh.matrixWorld.elements)});});
                return JSON.stringify(out);})()""")
            os.makedirs(os.path.dirname(cache), exist_ok=True)
            open(cache, 'w').write(json.loads(out))
        self.rows = {}
        for r in json.load(open(cache)):
            self.rows[(r['b'], r['i'])] = r
        self.by = {b['name']: b for b in boss.bones}

    def cubes(self, names, pick=None):
        out = []
        for name in names:
            for i, c in enumerate(self.by[name].get('cubes', [])):
                if pick and name in pick and i not in pick[name]:
                    continue
                r = self.rows[(name, i)]
                e = r['m']  # column-major 4x4 in Blockbench's space (x mirrored from Bedrock's)
                mbb = [[e[0], e[4], e[8]], [e[1], e[5], e[9]], [e[2], e[6], e[10]]]
                t = [e[12], e[13], e[14]]
                m = [[mbb[0][0], -mbb[0][1], -mbb[0][2]], [-mbb[1][0], mbb[1][1], mbb[1][2]], [-mbb[2][0], mbb[2][1], mbb[2][2]]]
                # the Bedrock box's origin corner is Blockbench's (to.x, from.y, from.z), taken through the mesh's matrix
                local = [r['to'][0] - r['o'][0], r['from'][1] - r['o'][1], r['from'][2] - r['o'][2]]
                w = [_app(mbb, local)[k] + t[k] for k in range(3)]
                o = [-w[0], w[1], w[2]]
                faces = self.boss.faces(c)
                if (name in self.fill or (name, i) in self.fill) and all(abs(v) > 1e-6 for v in c['size']):
                    # a solid part worn over the skin: the pixels its skin leaves see-through (scale gaps, the burnt
                    # body's holes) filled from its own most solid face, so the wearer never shows through
                    faces = fill(faces)
                out.append((name, i, o, list(c['size']), m, c.get('inflate', 0), faces))
        return out

    def bounds(self, names, pick=None):
        lo, hi = [1e9] * 3, [-1e9] * 3
        for _, _, o, sz, m, _, _ in self.cubes(names, pick):
            for dx in (0, 1):
                for dy in (0, 1):
                    for dz in (0, 1):
                        p = _app(m, [dx * sz[0], dy * sz[1], dz * sz[2]])
                        for k in range(3):
                            lo[k], hi[k] = min(lo[k], o[k] + p[k]), max(hi[k], o[k] + p[k])
        return lo, hi

    def put(self, mdl, names, target, s, src, dst, pick=None, turn=None):
        """The named bones' cubes on the armor bone (or sub bone) `target`, scaled by `s` about the boss point `src`, which lands on
        `dst`; `turn` (a Bedrock rotation) turns them about `src` first. Every face is the boss's own pixels."""
        tm = self.boss._rot(turn) if turn else [[1, 0, 0], [0, 1, 0], [0, 0, 1]]
        for name, i, o, sz, m, infl, faces in self.cubes(names, pick):
            m2 = _mul(tm, m)
            o2 = _app(tm, [o[k] - src[k] for k in range(3)])
            origin = [dst[k] + o2[k] * s for k in range(3)]
            size = [v * s for v in sz]
            # GeckoLib turns a cube by Boss._rot of its angles in Blockbench's x-mirrored frame: the mirror of our matrix
            f = [[m2[0][0], -m2[0][1], -m2[0][2]], [-m2[1][0], m2[1][1], m2[1][2]], [-m2[2][0], m2[2][1], m2[2][2]]]
            rot = _euler(f)
            cube = {'origin': [round(v, 4) for v in origin], 'size': [round(v, 4) for v in size], 'uv': {}}
            if any(abs(v) > 1e-3 for v in rot):
                cube['rotation'] = rot
                cube['pivot'] = [round(v, 4) for v in origin]
            if infl:
                cube['inflate'] = round(infl * s, 4)
            for fname, (img, glow) in faces.items():
                if fname in ('up', 'down'):
                    # Boss.faces gives them as Bedrock's box UV does (turned half a turn); a per-face uv draws its image as it is
                    img, glow = img.rotate(180), glow.rotate(180)
                face = Face(fname, img.size[0], img.size[1], mdl.rng)
                face.img, face.glow = img, glow
                entry = {'uv': [0, 0], 'uv_size': [img.size[0], img.size[1]]}
                cube['uv'][fname] = entry
                mdl.faces.append((entry, face))
            if cube['uv']:
                mdl.cubes[target].append(cube)


def boss(name, geo, tex, glow=None):
    b = Boss(name, 'block_factorys_bosses', BFB + geo, BFB + tex, BFB + glow if glow else None)
    b.tex_path = BFB + tex
    return b, Baked(b, BFB + geo, geo.split('/')[-1].split('.')[0])


def sandworm_boss():
    return boss('sw', 'geo/entity/sandworm.geo.json', 'textures/entity/sandworm.png')


def dragon_boss(look='dragon'):
    # one rig holds both bodies (phase 2's bones end in 2), one texture both skins
    return boss('dr', 'geo/entity/dragon_phase1.geo.json', 'textures/entity/dragon_phase1.png', 'textures/entity/dragon_phase1_emissive.png')


class Flat:
    """A baked boss as gen_armor.even reads one (Boss.world): its cubes that stand square at rest (nearly all of the dragon's), in
    model space; a turned one is left to Baked.put."""

    def __init__(self, bk):
        self.bk = bk

    def world(self, names, cubes=None, flat=False, retex=None):
        out = []
        for name, i, o, sz, m, infl, faces in self.bk.cubes(names, cubes):
            if any(abs(m[r][c] - (1 if r == c else 0)) > 0.02 for r in range(3) for c in range(3)):
                continue
            if retex and (name, i) in retex:
                faces = retex[(name, i)](faces)
            out.append((o, sz, infl, faces))
        return out


# the dragon's bones in each look: phase 1 (its red scales) and phase 2 (burnt to the bone, the lava under it: the same rig's
# second body, bones ending in 2, cut from the right half of the same texture)
DRAGON = {
    'dragon': dict(head='head_rot', jaw='jaw', hair='head_hair1_{}', torso='torso', wing1='wing1_{}', wing2='wing2_{}',
                   wing3='MSH_wing3_{}', steer1='MSH_wing_steer1_{}', steer2='wing_steer2_{}', thigh='front_thigh_{}',
                   calf='front_calf_{}', foot='front_foot_{}', hthigh='back_thigh_{}', hcalf='back_calf_{}', hfoot='back_foot_{}',
                   tail=['tail1', 'tail2', 'tail3', 'tail4']),
    'dragon_bone': dict(head='cube', jaw='jaw2', hair='head_hair1_{}2', torso='torso2', wing1='wing1_{}2', wing2='wing2_{}2',
                        wing3='MSH_wing3_{}2', steer1='MSH_wing_steer1_{}2', steer2='wing_steer2_{}2', thigh='front_thigh_{}2',
                        calf='front_calf_{}2', foot=None, hthigh='back_thigh_{}2', hcalf='back_calf_{}2', hfoot=None,
                        tail=['tail5', 'tail6', 'tail7']),
}


WING_FOLD = lambda sx: (0, -55 * sx, 28 * sx)  # swept back and up off the ground
JAW_PICK = {'dragon': [0, 3], 'dragon_bone': [0, 1, 4]}  # the lower jaw and its tooth row, without the chin tusk that pokes out ahead of the snout
JAW_SHUT = -27.4  # its jaw hangs 27 degrees open at rest: shut under the chin


def dragon(look='dragon'):
    """The Infernal Dragon on the player, its own parts at even scales, every face its own skin and glow.

    Helm: its whole skull over the head, the snout ahead of the face, its horns swept back; the jaw on its own hinge (bone armorJaw)
    closed under the chin, dropping open while it breathes fire. Chest: its chest, sawn to the front, with its back's spine fin; its
    wings from the shoulder blades (bones armorWingL/R, folded back on the ground and spread to fly). Arms: its forelegs, the foot and
    claws over the fist. Legs: its hind thighs; boots: its hind feet and claws. Its tail hangs from the leggings (armorTail and its
    segments, swaying as the Tremorzilla's does)."""
    _, bk = dragon_boss(look)
    fl = Flat(bk)
    n = DRAGON[look]
    m = Model()
    # closed where the boss's skin is see-through: everything over the wearer's skin but phase 1's skull, whose solid block covers
    # the head at this scale (its crest's cut-out spikes stay as they are); the burnt skull is all holes and is closed too
    bk.fill = {n[k].format(sd) for k in ('torso', 'calf', 'foot', 'thigh', 'hthigh', 'hcalf', 'hfoot') if n[k] for sd in ('LEFT', 'RIGHT')}
    bk.fill |= set(n['tail'])
    if look == 'dragon_bone':
        bk.fill |= {n['head']}
    else:
        bk.fill |= {(n['head'], i) for i in (0, 1, 2)}  # the skull's solid block and snout (its underside is see-through)
    # ---- helm
    hs = float(os.environ.get('HS', 0.52))
    head = [n['head'], n['hair'].format('LEFT'), n['hair'].format('RIGHT')]
    lo, hi = bk.bounds([n['head']])
    block = bk.bounds([n['head']], {n['head']: [0]})[0]  # the skull's solid block: its front just before the face
    src, at = (0, lo[1], lo[2]), (0, float(os.environ.get('HY', 24.3)), -4.7 - (block[2] - lo[2]) * hs)
    bk.put(m, head, 'Head', hs, src, at)
    jlo, jhi = bk.bounds([n['jaw']])
    hinge = (0, at[1] + (jhi[1] - lo[1]) * hs, at[2] + (jhi[2] - lo[2]) * hs)
    m.sub('armorJaw', 'Head', tuple(round(v, 3) for v in hinge), rot=(JAW_SHUT, 0, 0))
    bk.put(m, [n['jaw']], 'armorJaw', hs, src, at, pick={n['jaw']: JAW_PICK[look]})
    if look == 'dragon_bone':
        # the burnt skull is shallow: the bony band under it runs on behind itself, closing the nape
        band = bk.bounds([n['head']], {n['head']: [1]})
        even(m, fl, [n['head']], 'Head', hs, (0, at[1] + (band[0][1] - lo[1]) * hs, at[2] + (band[1][2] - lo[2]) * hs - 0.05), cubes={n['head']: [1]})
    # ---- chest: its chest sawn to the front, the upper band over the breast and the lower over the belly
    cs = 0.29
    tl, th = bk.bounds([n['torso']], {n['torso']: [0, 1]})
    even(m, fl, [n['torso']], 'Body', cs, (0, 15.6, -3.2), cubes={n['torso']: [0, 1]}, depth=6.0)
    even(m, fl, [n['torso']], 'Body', cs, (0, 11.55, -3.0), cubes={n['torso']: [0, 1]}, depth=5.8, cut=(0.0, 0.48))
    # its spine fin, stood up along the back
    m.sub('armorFin', 'Body', (0, 22.5, 2.8), rot=(-80, 0, 0))
    even(m, fl, [n['torso']], 'armorFin', cs, (0, 22.5, 2.8 - 2), cubes={n['torso']: [2]})
    # ---- wings: each from its shoulder blade, at the wing's own root
    ws = 0.2
    for side, sx in (('LEFT', 1), ('RIGHT', -1)):
        bone = 'armorWing' + ('L' if sx > 0 else 'R')
        root = (2.4 * sx, 21.5, 2.6)
        m.sub(bone, 'Body', root, rot=WING_FOLD(sx))  # folded back along the body at rest; the renderer spreads them
        wl, wh = bk.bounds([n['wing1'].format(side)])
        src = (wl[0] if sx > 0 else wh[0], (wl[1] + wh[1]) / 2, (wl[2] + wh[2]) / 2)
        bk.put(m, [n[k].format(side) for k in ('wing1', 'wing2', 'wing3', 'steer1', 'steer2')], bone, ws, src, root)
    # ---- arms: its forelegs whole, the calf over the arm and the foot and claws over the fist
    for side, bone, sx in (('LEFT', 'LeftArm', 1), ('RIGHT', 'RightArm', -1)):
        a = 0.4
        leg = [n['calf'].format(side)] + ([n['foot'].format(side)] if n['foot'] else [])
        llo, lhi = bk.bounds(leg)
        even(m, fl, leg, bone, a, (6.0 * sx, 24.3 - (lhi[1] - llo[1]) * a, -2.4 - (lhi[2] - llo[2] - 12) * a))
    # ---- legs and boots: its hind thighs; its hind feet and claws
    for side, bone, boot, sx in (('LEFT', 'LeftLeg', 'LeftBoot', 1), ('RIGHT', 'RightLeg', 'RightBoot', -1)):
        ls = 0.48
        even(m, fl, [n['hthigh'].format(side)], bone, ls, (2.0 * sx, 2.9, -2.45), cubes={n['hthigh'].format(side): [0]}, cut=(0.35, 1.0), depth=4.9)
        foot = [n['hcalf'].format(side)] + ([n['hfoot'].format(side)] if n['hfoot'] else [])
        flo, fhi = bk.bounds(foot)
        solid = [c for c in bk.cubes(foot) if all(v > 0 for v in c[3])]
        deep = max(c[2][2] + c[3][2] for c in solid) - min(c[2][2] for c in solid)
        # as wide and as deep as the boot must be (phase 2's bare shin is narrower)
        wide = max(c[2][0] + c[3][0] for c in solid) - min(c[2][0] for c in solid)
        fs = max(4.8 / wide, 5.0 / deep)
        pad = min(c[2][1] for c in solid)  # the sole: the claws hang below it
        top = 5.0 + (pad - flo[1]) * fs
        front = min(c[2][2] for c in bk.cubes(foot) if all(v > 0 for v in c[3]))  # the pad's toe; the claws reach past it
        even(m, fl, foot, boot, fs, (2.0 * sx, -0.35 - (pad - flo[1]) * fs, -2.55 - (front - flo[2]) * fs), cut=(0.0, top / ((fhi[1] - flo[1]) * fs)))
    # ---- the tail, segment by segment from the small of the back (each its own bone, bending down)
    ts = 0.25
    m.sub('armorTail', 'Body', (0, 12.5, 2.2), rot=(18, 0, 0))
    parent, z = 'Tail', 2.2
    for k, seg in enumerate(n['tail']):
        sl, sh = bk.bounds([seg])
        name = 'armorTail' + str(k + 1)
        m.sub(name, parent if k else 'Tail', (0, 12.5, z), rot=(-10, 0, 0) if k else None)
        y = 12.5 - (sh[1] - sl[1]) * ts / 2 if sh[1] > sl[1] else 12.5
        even(m, fl, [seg], name, ts, (0, y, z))
        parent = 'Tail' + str(k + 1)
        z += (sh[2] - sl[2]) * ts - 0.05
    return m.write(look)


def sandworm():
    """The Sandworm's head worn as a helm: its first segment round the head (the fin and spikes along its back, its hide at the sides),
    its head plate before the face, and its four toothed mouth petals closed over the face in a cross; each petal hangs on its own
    hinge (bones armorPetalNE/NW/SE/SW, N up, E the wearer's left) so the renderer opens the mouth while it spits, bites or bursts up.
    One even scale, every face its own pixels."""
    sw, bk = sandworm_boss()
    bk.fill = {'body1', 'head'}
    m = Model()
    s = 0.155  # the head plate just clears the skin's hat layer at the sides
    src = (0, 32, -410)  # the segment's middle
    dst = (0, 28.1, 0.6)
    bk.put(m, ['body1', 'sack_left2', 'sack_right2'], 'Head', s, src, dst)
    bk.put(m, ['head'], 'Head', s, src, dst)
    face_z = dst[2] + (-455 - src[2]) * s
    for name in ('mouth_top_left', 'mouth_top_right', 'mouth_bottom_left', 'mouth_bottom_right'):
        lo, hi = bk.bounds([name])
        cx, cy = (lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2
        tag = ('N' if cy > src[1] - 4 else 'S') + ('E' if cx > 0 else 'W')
        # the hinge: the petal's outer edge where it meets the head plate
        hx = dst[0] + (cx - src[0]) * s * 1.6
        hy = dst[1] + (cy - (src[1] - 4)) * s * 1.6
        bone = 'armorPetal' + tag
        m.sub(bone, 'Head', (round(hx, 3), round(hy, 3), round(face_z, 3)))
        bk.put(m, [name], bone, s, src, dst)
    return m.write('sandworm')


if __name__ == '__main__' and sys.argv[1:2] != ['probe']:
    want = sys.argv[1:] or ['sandworm']
    for n in want:
        print(n, 'glow layer' if {'sandworm': sandworm, 'dragon': dragon, 'dragon_bone': lambda: dragon('dragon_bone')}[n]() else 'no glow')

if __name__ == '__main__' and sys.argv[1:2] == ['probe']:
    import gen_armor
    r = [10, -35, 70]
    print('euler roundtrip', r, _euler(Boss._rot(None, r)))
    for b_, bk in (sandworm_boss(), dragon_boss(), dragon_boss('dragon_bone')):
        print('##')
        for b in b_.bones:
            if b.get('cubes'):
                lo, hi = bk.bounds([b['name']])
                print(f"{b['name']:28s} lo {[round(v, 1) for v in lo]} hi {[round(v, 1) for v in hi]} n{len(b['cubes'])}")
