"""The Soul Hound: Helvar's dog of the hunt (the Rider's scent-hounds, and the Fetching).

Drawn from the reference of a stalking skeleton-beast: hunched, shoulders high and the head hung low, an oversized skull with a
dropped jaw of great blunt teeth and sockets that burn with soul-fire, a shaggy mane of rotted fur over the neck and shoulders and
nothing but bare ribs and spine behind it, spindly legs with bulbous knuckled joints, long toes, stray bones jutting through the
mane, and a thin bone tail. Front is -Z, one block = 16 px. Every face is painted at {D} texels to the pixel (per-face UVs).

Writes (into src/main/resources/assets/groidcinematics):
  geo/entity/host/soul_hound.geo.json
  animations/entity/host/soul_hound.animation.json   idle, walk, run, attack, pounce, howl, death
  textures/entity/host/soul_hound.png  and  soul_hound_glowmask.png   (the glow mask is drawn full-bright by AutoGlowingGeoLayer)

    python3.11 tools/host_mobs/hound.py
"""
import json
import math
import os

import numpy as np
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
D = 4
W, H = 1024, 1024

# ---------------------------------------------------------------------------------------------------------------- the model

BONES = {}      # name -> {'parent', 'pivot', 'cubes': [...]}


def bone(name, parent, pivot):
    BONES[name] = {'name': name, 'pivot': pivot, 'cubes': []}
    if parent:
        BONES[name]['parent'] = parent


def cube(b, o, s, mat, rot=None, pivot=None):
    c = {'origin': [round(v, 3) for v in o], 'size': [round(v, 3) for v in s], 'mat': mat}
    if rot:
        c['rotation'] = rot
        c['pivot'] = pivot
    BONES[b]['cubes'].append(c)


def mx(sx):
    """Origin x of a cube w wide given for the +X side, on side sx."""
    return lambda x, w: x if sx > 0 else -(x + w)


def long_bone(b, x, y, z, length, thick, rot, mat='bone'):
    """A loose bone: a shaft with a knuckle at each end, standing up from (x, y, z) and turned about its foot."""
    pv = [x, y, z]
    cube(b, [x - thick / 2, y + 1.0, z - thick / 2], [thick, length - 2.0, thick], mat, rot, pv)
    for yy in (y, y + length - 2.2):
        cube(b, [x - thick * 0.95, yy, z - thick * 0.95], [thick * 1.9, 2.2, thick * 1.9], mat, rot, pv)


def fur_strips(b, xs, y_top, z, lens, w=1.3, d=1.7, mat='fur'):
    for i, x in enumerate(xs):
        ln = lens[i % len(lens)]
        cube(b, [x, y_top - ln, z + (i % 2) * 0.6], [w, ln, d], mat)


def limb(bone_name, x, w, d, pivot, length, ang, mat='bone', knob=None, knob_mat='bone_dark'):
    """A bone hanging from `pivot` (y, z) and turned `ang` degrees about it (positive swings the foot forward: the file value is -ang, as
    in the animations, where +X drops a bone's front / swings a hanging foot back), a knuckle at the joint.
    Returns the far end (y, z): where the next joint is."""
    py, pz = pivot
    cube(bone_name, [x - w / 2, py - length, pz - d / 2], [w, length, d], mat, [-ang, 0, 0], [x, py, pz])
    if knob:
        cube(bone_name, [x - knob / 2, py - knob / 2, pz - knob / 2], [knob, knob, knob], knob_mat)
    a = math.radians(ang)
    return py - length * math.cos(a), pz - length * math.sin(a)


def toes(bone_name, x, z_back, z_front, w=0.95):
    """Three long jointed toes, each ending in a claw, from z_back forward to z_front."""
    ln = z_back - z_front
    for k in range(3):
        xx = x + (k - 1) * 1.25 - w / 2
        cube(bone_name, [xx, 0.0, z_front + 1.6], [w, 1.0, ln - 1.6], 'bone')
        cube(bone_name, [xx, 0.0, z_front], [w, 0.8, 1.7], 'claw')
        cube(bone_name, [xx - 0.12, 0.0, z_back - 1.3], [w + 0.24, 1.6, 1.4], 'bone_dark')


def build():
    bone('hound', None, [0, 0, 0])
    bone('body', 'hound', [0, 28, 0])
    # ---- the spine, sloping from the high withers to the hips, a spur on every vertebra
    for i in range(11):
        z = -13.0 + 2.8 * i
        y = 33.0 - 0.4 * i
        cube('body', [-1.6, y - 1.3, z], [3.2, 2.6, 2.5], 'bone')
        cube('body', [-0.5, y + 1.2, z + 0.5], [1.0, 3.4 - 0.2 * i, 1.0], 'bone')
    # ---- the cage, bare behind the mane: nine pairs of long curved ribs, the dark of the chest between them with the soul in it
    bone('cage', 'body', [0, 27.0, -2.0])                                                           # its own bone: the cage breathes
    for i in range(9):
        z = -8.6 + 2.15 * i
        top = 32.6 - 0.4 * (z + 13) / 2.8
        hw = 5.4 - 0.17 * i
        for sx in (1, -1):
            o = mx(sx)
            cube('cage', [o(1.4, hw - 1.7), top - 1.3, z], [hw - 1.7, 1.3, 1.4], 'bone')
            cube('cage', [o(hw - 1.5, 1.5), top - 6.0, z], [1.5, 4.8, 1.4], 'bone')
            if i < 8:
                cube('cage', [o(hw - 2.4, 1.7), top - 9.4, z], [1.7, 3.5, 1.4], 'bone')
            if i < 6:
                cube('cage', [o(hw - 4.2, 2.1), top - 10.4, z], [2.1, 1.2, 1.4], 'bone')
    cube('cage', [-3.7, 21.4, -9.4], [7.4, 9.6, 19.0], 'cavity')
    cube('cage', [-1.6, 21.0, -8.6], [3.2, 0.8, 15.0], 'soul')
    cube('cage', [-1.0, 20.2, -10.0], [2.0, 1.2, 18.0], 'bone')                                     # the breastbone
    for sx in (1, -1):
        o = mx(sx)
        cube('body', [o(3.6, 1.3), 26.0, -14.0], [1.3, 7.4, 6.0], 'bone', [0, 0, sx * -8], [sx * 4, 33, -11])       # shoulder blades
        cube('body', [o(2.4, 1.4), 27.0, 11.0], [1.4, 6.6, 6.4], 'bone', [0, 0, sx * -6], [sx * 3, 31, 14])          # the hips
        cube('body', [o(2.6, 1.6), 22.4, 13.4], [1.6, 4.6, 2.2], 'bone')                                             # and the sit-bones
    cube('body', [-2.6, 27.6, 12.0], [5.2, 3.6, 5.0], 'bone')                                                         # sacrum
    # ---- the mane: a mass of rotted fur over the neck and shoulders, ragged below, and a crest of spikes down the spine
    bone('mane', 'body', [0, 30, -14])
    cube('mane', [-6.4, 25.0, -24.0], [12.8, 10.6, 16.0], 'fur')
    cube('mane', [-7.2, 22.6, -21.0], [14.4, 8.8, 11.5], 'fur')
    cube('mane', [-4.4, 19.0, -25.2], [8.8, 8.0, 5.0], 'fur')                                       # the chest
    fur_strips('mane', [-6.8, -4.8, -2.8, -0.8, 1.2, 3.2, 5.2], 19.4, -25.4, (4.0, 6.5, 3.0, 7.5, 4.0, 7.0, 3.5), 1.7, 1.8)
    for k, (z, ln) in enumerate(((-22.5, 8.5), (-20.2, 11.5), (-17.9, 7.5), (-15.6, 10.5), (-13.3, 6.5), (-11.0, 8.0), (-8.9, 5.0))):
        for sx in (1, -1):
            o = mx(sx)
            cube('mane', [o(7.3 - (k % 2) * 0.5, 1.4), 23.0 - ln, z], [1.4, ln, 1.9], 'fur')
            cube('mane', [o(5.9 - (k % 2) * 0.6, 1.2), 22.0 - ln * 0.7, z + 0.9], [1.2, ln * 0.7, 1.6], 'fur_dark')
    for k, z in enumerate((-8.2, -5.4, -2.6, 0.2)):                                                 # tatters trailing from the mane over the first ribs
        for sx in (1, -1):
            o = mx(sx)
            cube('body', [o(2.2 + (k % 2) * 0.9, 1.1), 30.2 - k * 0.4, z], [1.1, 3.6 + (k % 3) * 1.4, 1.6], 'fur_dark')
    for n, z0 in (('crest1', -23.0), ('crest2', -15.0), ('crest3', -9.0)):                       # the crest ripples, front to back
        bone(n, 'mane', [0, 35.0, z0])
    for i, (z, h, tilt) in enumerate(((-23.0, 7.0, -18), (-21.0, 7.6, -22), (-19.0, 7.2, -24), (-17.0, 6.6, -26), (-15.0, 6.0, -28), (-13.0, 5.4, -30),
                                      (-11.0, 4.8, -30), (-9.0, 4.2, -32), (-7.0, 3.6, -32), (-5.0, 3.0, -34))):
        by = 35.4 - 0.2 * i
        cube('crest1' if i < 4 else 'crest2' if i < 7 else 'crest3', [-0.7, by - 0.6, z], [1.4, h, 1.5], 'fur_dark', [tilt, 0, 0], [0, by, z])
    # bones stand out of it, each on its own bone so it can rattle: a long bone, a rib, a shin
    for n, args in (('shard1', (5.6, 32.5, -22.0, 12.0, 1.5, [0, 0, -72])), ('shard2', (-3.5, 33.5, -15.0, 11.0, 1.4, [-24, 0, 38])),
                    ('shard3', (6.6, 26.4, -16.0, 9.0, 1.3, [0, 0, -118])), ('shard4', (-6.4, 28.0, -19.5, 10.0, 1.4, [-70, 0, 24]))):
        bone(n, 'mane', list(args[:3]))
        long_bone(n, *args)
    # ---- the neck, bare bone inside the mane
    bone('neck', 'body', [0, 31.0, -12.0])
    for i in range(3):
        cube('neck', [-1.7, 29.4 - i * 1.7, -14.6 - i * 2.3], [3.4, 3.0, 2.8], 'bone', [28, 0, 0], [0, 31.0, -12.0])
    # ---- the skull: huge, hung low, its jaw dropped
    Y = 1.5
    bone('head', 'neck', [0, 25.0, -22.0])
    cube('head', [-5.2, 19.0 + Y, -31.0], [10.4, 9.2, 10.4], 'bone')                                # the cranium
    cube('head', [-3.2, 19.2 + Y, -42.0], [6.4, 5.6, 11.4], 'bone')                                 # the muzzle
    cube('head', [-3.6, 22.6 + Y, -41.6], [7.2, 1.4, 1.6], 'bone_dark')                             # the bridge, a ridge of old break
    cube('head', [-1.4, 22.2 + Y, -42.4], [2.8, 2.0, 0.9], 'dark')                                  # the nose, a hole
    cube('head', [-5.8, 27.0 + Y, -31.6], [11.6, 2.0, 4.2], 'bone')                                 # the heavy brow
    cube('head', [-4.2, 28.6 + Y, -24.0], [8.4, 2.2, 3.6], 'bone')                                  # the crest
    for sx in (1, -1):
        o = mx(sx)
        cube('head', [o(1.0, 3.8), 22.4 + Y, -31.5], [3.8, 4.0, 1.0], 'dark')                       # the sockets, deep
        cube('head', [o(1.9, 2.0), 23.2 + Y, -32.1], [2.0, 2.2, 0.8], 'eye')                        # the fire in them
        cube('head', [o(5.0, 1.4), 20.0 + Y, -32.0], [1.4, 2.6, 9.4], 'bone')                       # the cheek arch
        cube('head', [o(2.0, 2.0), 18.2 + Y, -42.0], [2.0, 1.2, 1.8], 'bone_dark')                  # the gum
    for z in (-40.2, -37.4, -34.6):                                                                 # the upper teeth: great blunt blocks
        for sx in (1, -1):
            o = mx(sx)
            cube('head', [o(2.0, 1.9), 15.8 + Y, z], [1.9, 3.6, 2.0], 'teeth')
    for sx in (1, -1):
        o = mx(sx)
        cube('head', [o(1.2, 1.8), 14.2 + Y, -41.8], [1.8, 5.4, 1.8], 'teeth')                      # and the long fangs at the front
    bone('jaw', 'head', [0, 21.0 + Y, -31.0])
    J = [16, 0, 0]                                                                                  # hangs open (+X drops the chin); the animations add to it
    JP = [0, 21.0 + Y, -31.0]
    for sx in (1, -1):
        o = mx(sx)
        cube('jaw', [o(2.8, 2.0), 15.4 + Y, -31.0], [2.0, 2.6, 11.0], 'bone', J, JP)                # the lower jaw's two rami, thick
        cube('jaw', [o(2.4, 2.6), 15.8 + Y, -32.5], [2.6, 3.6, 3.4], 'bone', J, JP)                 # the hinge
    cube('jaw', [-3.0, 14.4 + Y, -42.4], [6.0, 3.0, 2.4], 'bone', J, JP)                            # the chin
    for z in (-39.8, -37.0, -34.2):                                                                 # the lower teeth
        for sx in (1, -1):
            o = mx(sx)
            cube('jaw', [o(2.4, 1.8), 17.8 + Y, z], [1.8, 3.0, 1.9], 'teeth', J, JP)
    for sx in (1, -1):
        o = mx(sx)
        cube('jaw', [o(1.4, 1.8), 17.4 + Y, -42.0], [1.8, 5.6, 1.8], 'teeth', J, JP)                # the lower tusks, rising past the lip
    cube('jaw', [-1.3, 17.8 + Y, -39.6], [2.6, 0.7, 7.0], 'soul', J, JP)                            # the fire in the throat
    # ---- legs: long, thin, knuckled
    for side, sx in (('l', 1), ('r', -1)):
        # forelegs: humerus turned back, a great elbow, the forearm forward, the wrist, a long paw
        xs = 3.6 * sx
        fu, fl, fp = 'f%s_up' % side, 'f%s_low' % side, 'f%s_paw' % side
        bone(fu, 'body', [xs, 27.0, -10.0])
        e = limb(fu, xs, 2.4, 2.6, (27.0, -10.0), 11.0, -20, knob=2.8)
        bone(fl, fu, [xs, e[0], e[1]])
        w = limb(fl, xs, 2.2, 2.4, e, 11.5, 10, knob=3.8)
        bone(fp, fl, [xs, w[0], w[1]])
        cube(fp, [xs - 1.0, w[0] - 4.8, w[1] - 1.1], [2.0, 4.8, 2.2], 'bone')
        cube(fp, [xs - 1.5, w[0] - 1.5, w[1] - 1.5], [3.0, 3.0, 3.0], 'bone_dark')
        toes(fp, xs, w[1] + 1.2, w[1] - 5.0)
        # hind legs: femur forward, the knee, tibia back, a high sharp hock, a long foot
        hu, hl, hp = 'h%s_up' % side, 'h%s_low' % side, 'h%s_paw' % side
        bone(hu, 'body', [3.4 * sx, 26.0, 13.0])
        k = limb(hu, 3.4 * sx, 2.6, 2.9, (26.0, 13.0), 11.0, 24, knob=2.8)
        bone(hl, hu, [3.4 * sx, k[0], k[1]])
        hk = limb(hl, 3.4 * sx, 2.3, 2.5, k, 11.5, -32, knob=3.8)
        bone(hp, hl, [3.4 * sx, hk[0], hk[1]])
        foot = limb(hp, 3.4 * sx, 2.0, 2.2, hk, 6.2, 26, knob=3.2)
        toes(hp, 3.4 * sx, foot[1] + 1.4, foot[1] - 4.6)
    # ---- the tail: a thin whip of bone, a rag of fur at its root
    bone('tail', 'body', [0, 29.0, 16.4])
    for i in range(3):
        cube('tail', [-1.0, 27.6 - i * 0.8, 16.6 + 2.6 * i], [2.0, 2.0, 2.2], 'bone', [-14, 0, 0], [0, 29.0, 16.4])
        cube('tail', [-0.4, 29.4 - i * 0.8, 16.8 + 2.6 * i], [0.8, 1.4, 0.8], 'bone', [-14, 0, 0], [0, 29.0, 16.4])
    fur_strips('tail', [-1.8, -0.6, 0.6], 27.8, 16.2, (4.5, 6.0, 3.5), 1.1, 1.4, 'fur_dark')
    bone('tail2', 'tail', [0, 26.6, 24.2])
    for i in range(3):
        cube('tail2', [-0.8, 25.4 - i * 0.5, 24.2 + 2.5 * i], [1.6, 1.6, 2.0], 'bone', [-6, 0, 0], [0, 26.6, 24.2])
    bone('tail3', 'tail2', [0, 24.4, 31.6])
    for i in range(3):
        cube('tail3', [-0.6, 23.6 + i * 0.5, 31.6 + 2.2 * i], [1.2, 1.2, 1.8], 'bone', [10, 0, 0], [0, 24.4, 31.6])
    cube('tail3', [-0.4, 25.2, 38.0], [0.8, 0.8, 2.0], 'claw')


# ---------------------------------------------------------------------------------------------------------------- uv + paint

FACES = ('north', 'south', 'east', 'west', 'up', 'down')


def face_px(c):
    sx, sy, sz = c['size']
    return {'north': (sx, sy), 'south': (sx, sy), 'east': (sz, sy), 'west': (sz, sy), 'up': (sx, sz), 'down': (sx, sz)}


def pack():
    """Every face of every cube is its own D-texels-to-the-pixel rectangle, shelf-packed tallest first."""
    items = []
    for b in BONES.values():
        for c in b['cubes']:
            c['uvs'] = {}
            for f, (fw, fh) in face_px(c).items():
                items.append((max(2, int(math.ceil(fh * D))), max(2, int(math.ceil(fw * D))), c, f))
    items.sort(key=lambda t: (-t[0], -t[1]))
    x = y = shelf = 0
    for h, w, c, f in items:
        if x + w + 1 > W:
            x, y, shelf = 0, y + shelf + 1, 0
        assert y + h <= H, 'atlas full (%d)' % (y + h)
        c['uvs'][f] = (x, y, w, h)
        x += w + 1
        shelf = max(shelf, h)
    return y + shelf


def noise(rng, w, h, sx, sy=None):
    sy = sy or sx
    gw, gh = max(2, int(w / sx) + 2), max(2, int(h / sy) + 2)
    img = Image.fromarray((rng.random((gh, gw)) * 255).astype('uint8')).resize((w, h), Image.BICUBIC)
    return np.asarray(img, dtype=np.float32) / 255.0


def lerp(a, b, t):
    return np.array(a, dtype=np.float32) * (1 - t[..., None]) + np.array(b, dtype=np.float32) * t[..., None]


def edge_ao(w, h, k=2.5, lo=0.78):
    yy, xx = np.mgrid[0:h, 0:w]
    d = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy)).astype(np.float32)
    return (lo + (1 - lo) * np.clip(d / k, 0, 1))[..., None]


def paint_face(mat, face, w, h, rng):
    """-> (rgb float array h x w x 3, glow float array h x w x 3 or None)"""
    shade = {'up': 1.10, 'north': 1.0, 'south': 0.93, 'east': 1.0, 'west': 1.0, 'down': 0.78}[face]
    glow = None
    if mat in ('bone', 'bone_dark', 'teeth', 'claw'):
        n1, n2 = noise(rng, w, h, 8), noise(rng, w, h, 2.2)
        if mat == 'bone':
            col = lerp((146, 136, 114), (204, 194, 168), np.clip(0.25 + n1 * 0.8, 0, 1))
        elif mat == 'bone_dark':
            col = lerp((74, 62, 46), (150, 134, 106), np.clip(0.1 + n1 * 0.8, 0, 1))
        elif mat == 'teeth':
            col = lerp((176, 160, 122), (232, 224, 198), np.clip(0.3 + n1 * 0.8, 0, 1))
            col *= (0.82 + 0.18 * np.clip(np.linspace(0, 1.4, h), 0, 1))[:, None, None]            # the root is dirty, the crown clean
        else:
            col = lerp((24, 22, 20), (74, 68, 58), n1)
        col *= (0.95 + 0.08 * n2)[..., None]
        col += (rng.random((h, w, 1)) - 0.5) * 5
        stain = (noise(rng, w, h, 11) > 0.7)[..., None]
        col = np.where(stain, col * np.array([0.88, 0.8, 0.68]), col)                              # the soil of the grave
        pores = rng.random((h, w)) < 0.008
        col[pores] *= 0.82
        # cracks: short dark walks, some of them seeping soul-light
        for _ in range(max(0, int(w * h / 2400))):
            x, y = int(rng.integers(0, w)), int(rng.integers(0, h))
            dx, dy = (1, 0) if rng.random() < 0.5 else (0, 1)
            for _s in range(int(rng.integers(5, 16))):
                if 0 <= x < w and 0 <= y < h:
                    col[y, x] *= 0.5
                x += dx if rng.random() < 0.7 else int(rng.integers(-1, 2))
                y += dy if rng.random() < 0.7 else int(rng.integers(-1, 2))
        col *= edge_ao(w, h, 2.8 if mat != 'claw' else 1.5)
    elif mat in ('fur', 'fur_dark'):
        base = ((44, 38, 26), (100, 88, 58)) if mat == 'fur' else ((20, 19, 14), (58, 52, 36))
        v = noise(rng, w, h, 1.25, 7.0)                                                              # strands, running down the face
        v2 = noise(rng, w, h, 0.9, 2.4)
        col = lerp(base[0], base[1], np.clip(0.12 + v * 0.75 + (v2 - 0.5) * 0.4, 0, 1))
        col *= np.array([1.0, 1.02, 0.92])                                                           # a green rot in it
        col *= (1.12 - 0.42 * np.linspace(0, 1, h))[:, None, None]                                   # darker, matted, toward the ends
        hair = rng.random((h, w)) < 0.05
        col[hair] = np.minimum(255, col[hair] * 1.5)
        gap = (noise(rng, w, h, 3.5, 9.0) > 0.78)[..., None]
        col = np.where(gap, col * 0.55, col)
        col *= edge_ao(w, h, 1.5, 0.8)
    elif mat == 'cavity':
        n1 = noise(rng, w, h, 6)
        col = lerp((8, 14, 17), (22, 36, 40), n1)
    elif mat == 'soul':
        n1 = noise(rng, w, h, 3)
        col = lerp((30, 150, 160), (150, 245, 245), n1)
        glow = col * 0.9
    elif mat == 'dark':
        col = lerp((2, 3, 4), (14, 17, 20), noise(rng, w, h, 3))
    elif mat == 'eye':
        yy, xx = np.mgrid[0:h, 0:w]
        r = np.hypot((xx - (w - 1) / 2) / max(1, w / 2), (yy - (h - 1) / 2) / max(1, h / 2))
        t = np.clip(1.15 - r, 0, 1)
        col = lerp((30, 170, 190), (215, 255, 250), t)
        glow = col.copy()
    else:
        col = np.full((h, w, 3), 128, dtype=np.float32)
    return np.clip(col * (shade if mat not in ('eye', 'soul') else 1.0), 0, 255), glow


def paint(rng):
    tex = np.zeros((H, W, 4), dtype=np.uint8)
    gl = np.zeros((H, W, 4), dtype=np.uint8)
    for b in BONES.values():
        for c in b['cubes']:
            for f, (x, y, w, h) in c['uvs'].items():
                rgb, glow = paint_face(c['mat'], f, w, h, rng)
                tex[y:y + h, x:x + w, :3] = rgb.astype(np.uint8)
                tex[y:y + h, x:x + w, 3] = 255
                if glow is not None:
                    gl[y:y + h, x:x + w, :3] = np.clip(glow, 0, 255).astype(np.uint8)
                    gl[y:y + h, x:x + w, 3] = 255
    return Image.fromarray(tex, 'RGBA'), Image.fromarray(gl, 'RGBA')


# ---------------------------------------------------------------------------------------------------------------- animations

def kf(frames):
    return {('%g' % t): v for t, v in frames}


def cyc(length, n, fn):
    """n+1 keyframes over one loop of fn(phase 0..1)."""
    return kf([(round(length * i / n, 4), fn(i / n)) for i in range(n + 1)])


def _life(L, n, breath=1, ripple=1, rattle=1, a=1.0, b=1.0):
    """The things that move on their own: the cage breathes (`breath` cycles over the loop), the crest ripples back along the spine
    (`ripple`), the stray bones rattle in the mane (`rattle`); `a` scales the bones and crest, `b` the breath. Every wave starts at 0."""
    t = math.tau
    out = {'cage': {'scale': cyc(L, n, lambda p: [r(1 + 0.02 * b * math.sin(p * t * breath)), r(1 + 0.04 * b * math.sin(p * t * breath)), r(1 + 0.02 * b * math.sin(p * t * breath))])}}
    for i, nm in enumerate(('crest1', 'crest2', 'crest3')):
        out[nm] = {'rotation': cyc(L, n, lambda p, i=i: [r(a * (7 + 2 * i) * math.sin(p * t * ripple - i * 0.9)), 0, r(a * 2 * math.sin(p * t * ripple - i * 0.9 + 1))])}
    for i, nm in enumerate(('shard1', 'shard2', 'shard3', 'shard4')):
        out[nm] = {'rotation': cyc(L, n, lambda p, i=i: [r(a * 6 * math.sin(p * t * rattle * (1 + i % 2) + i)), r(a * 5 * math.sin(p * t * rattle * 2 + i * 1.7)),
                                                      r(a * 9 * math.sin(p * t * rattle * (2 - i % 2) + i * 0.8))])}
    return out


def anim_idle():
    L = 2.4
    s = lambda p, a, ph=0.0: a * math.sin((p + ph) * math.tau)
    return {'loop': True, 'animation_length': L, 'bones': {
        'body': {'position': cyc(L, 8, lambda p: [0, 0.35 * math.sin(p * math.tau), 0])},
        'neck': {'rotation': cyc(L, 8, lambda p: [s(p, 3, 0.1) + 2, s(p, 4), 0])},
        'head': {'rotation': cyc(L, 8, lambda p: [s(p, 2, 0.3), s(p, 6, 0.2), 0])},
        'jaw': {'rotation': cyc(L, 8, lambda p: [4 + 3 * math.sin(p * math.tau * 2), 0, 0])},
        'tail': {'rotation': cyc(L, 8, lambda p: [0, s(p, 12), 0])},
        'tail2': {'rotation': cyc(L, 8, lambda p: [0, s(p, 16, 0.2), 0])},
        'tail3': {'rotation': cyc(L, 8, lambda p: [0, s(p, 20, 0.4), 0])},
        'mane': {'rotation': cyc(L, 8, lambda p: [s(p, 2, 0.3), s(p, 1.5, 0.1), s(p, 1)])},
        **_life(L, 8, 1, 1, 1, 0.5, 1.0),
    }}


# Conventions (file values, as in anims_rider.py): -X swings a hanging foot forward / raises a bone's front; +X swings it back / drops the
# front. The legs are solved by two-bone IK in the model's side plane so planted feet stay planted whatever the body does; `th` below is
# the physical angle (positive = foot forward) and the file value is its negative.

def _rot(v, th):
    c, s = math.cos(th), math.sin(th)
    return (c * v[0] - s * v[1], s * v[0] + c * v[1])


def _wrap(a):
    return (a + math.pi) % math.tau - math.pi


def _ang(v):
    return math.atan2(v[1], v[0])


def _leg(leg):
    hip, knee, ankle = (tuple(BONES['%s_%s' % (leg, n)]['pivot'][1:]) for n in ('up', 'low', 'paw'))
    u0 = (knee[0] - hip[0], knee[1] - hip[1])
    l0 = (ankle[0] - knee[0], ankle[1] - knee[1])
    return hip, ankle, u0, l0


BODY_PIVOT = (28.0, 0.0)
SMOOTH = lambda x: x * x * (3 - 2 * x)


def _solve(leg, target, dy, thb, paw_th=0.0):
    """File rotations [up, low, paw] (degrees) that put `leg`'s ankle at `target` (y, z) with the body lifted `dy` and pitched `thb` radians."""
    hip, ankle, u0, l0 = _leg(leg)
    h = _rot((hip[0] - BODY_PIVOT[0], hip[1] - BODY_PIVOT[1]), thb)
    H = (h[0] + BODY_PIVOT[0] + dy, h[1] + BODY_PIVOT[1])
    d = (target[0] - H[0], target[1] - H[1])
    a, b = math.hypot(*u0), math.hypot(*l0)
    D = min(max(math.hypot(*d), abs(a - b) + 0.01), a + b - 0.01)
    A = math.acos((a * a + D * D - b * b) / (2 * a * D))
    want = u0[0] * l0[1] - u0[1] * l0[0]
    for sg in (1, -1):
        u = (a * math.cos(_ang(d) + sg * A), a * math.sin(_ang(d) + sg * A))
        e = (D * d[0] / max(math.hypot(*d), 1e-6) - u[0], D * d[1] / max(math.hypot(*d), 1e-6) - u[1])
        if (u[0] * e[1] - u[1] * e[0]) * want > 0:
            break
    psi1 = _wrap(_ang(u) - _ang(u0))
    psi2 = _wrap(_ang(e) - _ang(l0))
    return [-math.degrees(_wrap(psi1 - thb)), -math.degrees(_wrap(psi2 - psi1)), -math.degrees(_wrap(paw_th - psi2))]


def _rest_target(leg):
    return _leg(leg)[1]


def _planted(leg, dy, thb, shift=0.0):
    t = _rest_target(leg)
    return _solve(leg, (t[0], t[1] + shift), dy, thb)


def _legs_planted(frames):
    """frames: [(t, dy, thb_deg)] -> the four legs, feet fixed on their rest spots."""
    out = {}
    for leg in ('fl', 'fr', 'hl', 'hr'):
        poses = [(t, _planted(leg, dy, math.radians(th))) for t, dy, th in frames]
        for i, nm in enumerate(('up', 'low', 'paw')):
            out['%s_%s' % (leg, nm)] = {'rotation': kf([(t, [r(p[i]), 0, 0]) for t, p in poses])}
    return out


def r(x):
    return round(x, 3)


def _gait(L, n, phases, duty, stride, lift, crouch, body, toe=14.0):
    """A cycle: each leg's ankle follows a flat stance (sliding back at the body's pace) and a lifted swing; `body(p)` -> (dy, pitch deg)."""
    cols = {}
    for leg, off in phases.items():
        hip, ankle, _, _ = _leg(leg)
        zc = ankle[1]
        frames = {k: [] for k in ('up', 'low', 'paw')}
        for i in range(n + 1):
            p = i / n
            q = (p - off) % 1.0
            dy, pitch = body(p)
            if q < duty:
                f = q / duty
                z = zc - stride / 2 + stride * f
                y, pth = ankle[0], 0.0
            else:
                f = (q - duty) / (1 - duty)
                z = zc + stride / 2 - stride * SMOOTH(f)
                y = ankle[0] + lift * math.sin(math.pi * f) ** 0.8
                pth = -math.radians(toe) * math.sin(math.pi * f)
            rots = _solve(leg, (y, z), dy - crouch, math.radians(pitch), pth)
            for k, v in zip(('up', 'low', 'paw'), rots):
                frames[k].append((round(L * i / n, 4), [r(v), 0, 0]))
        for k in frames:
            cols['%s_%s' % (leg, k)] = {'rotation': kf(frames[k])}
    return cols


def anim_walk():
    """A stalking trot (diagonal pairs), low and hunched; tuned for ~4 blocks/s (the server scales the playback to the hound's pace)."""
    L, n = 0.6, 24
    bodyf = lambda p: (0.8 * math.cos(4 * math.pi * (p - 0.3)), 1.6 * math.sin(4 * math.pi * (p - 0.3)))
    bones = _gait(L, n, {'fl': 0.0, 'hr': 0.0, 'fr': 0.5, 'hl': 0.5}, 0.6, 24.0, 5.0, 3.5, bodyf)
    cr = 3.5
    bones['body'] = {'position': cyc(L, n, lambda p: [0, r(bodyf(p)[0] - cr), 0]),
                     'rotation': cyc(L, n, lambda p: [r(-bodyf(p)[1]), r(2.5 * math.sin(p * math.tau)), r(1.2 * math.sin(p * math.tau))])}
    bones['neck'] = {'rotation': cyc(L, n, lambda p: [r(7 + 2.5 * math.sin(p * math.tau * 2 + 1.2)), r(3 * math.sin(p * math.tau)), 0])}
    bones['head'] = {'rotation': cyc(L, n, lambda p: [r(2 + 2 * math.sin(p * math.tau * 2 + 2)), r(-3 * math.sin(p * math.tau)), 0])}
    bones['jaw'] = {'rotation': cyc(L, n, lambda p: [r(2 + 5 * math.sin(p * math.tau * 2)), 0, 0])}
    bones['mane'] = {'rotation': cyc(L, n, lambda p: [r(3 * math.sin(p * math.tau * 2 - 0.6)), r(2 * math.sin(p * math.tau - 0.5)), 0])}
    bones['tail'] = {'rotation': cyc(L, n, lambda p: [8, r(9 * math.sin(p * math.tau - 0.3)), 0])}
    bones['tail2'] = {'rotation': cyc(L, n, lambda p: [4, r(13 * math.sin(p * math.tau - 1.1)), 0])}
    bones['tail3'] = {'rotation': cyc(L, n, lambda p: [0, r(17 * math.sin(p * math.tau - 1.9)), 0])}
    bones.update(_life(L, n, 2, 2, 2, 1.0, 1.0))
    return {'loop': True, 'animation_length': L, 'bones': bones}


def anim_run():
    """A full gallop: the hind pair drives, a gathered flight, the forefeet reach and land, an extended flight; the spine rocks with it.
    Tuned for ~13 blocks/s (the server scales the playback)."""
    L, n = 0.4, 32
    bodyf = lambda p: (3.2 * math.cos(2 * math.tau * (p - 0.43)) * 0.5 + 1.6 * math.cos(math.tau * (p - 0.9)), 7 * math.cos(math.tau * (p - 0.15)))
    bones = _gait(L, n, {'hl': 0.0, 'hr': 0.07, 'fr': 0.46, 'fl': 0.53}, 0.3, 26.0, 8.0, 5.0, bodyf, toe=20.0)
    cr = 5.0
    bones['body'] = {'position': cyc(L, n, lambda p: [0, r(bodyf(p)[0] - cr), 0]),
                     'rotation': cyc(L, n, lambda p: [r(-bodyf(p)[1]), r(1.5 * math.sin(p * math.tau * 2)), 0])}
    bones['neck'] = {'rotation': cyc(L, n, lambda p: [r(4 - 3 * math.cos(math.tau * (p - 0.15))), r(2 * math.sin(p * math.tau * 2)), 0])}
    bones['head'] = {'rotation': cyc(L, n, lambda p: [r(1 + 2 * math.cos(math.tau * (p - 0.4))), 0, 0])}
    bones['jaw'] = {'rotation': cyc(L, n, lambda p: [r(6 + 7 * math.sin(p * math.tau + 0.6)), 0, 0])}
    bones['mane'] = {'rotation': cyc(L, n, lambda p: [r(6 * math.sin(p * math.tau - 1.0)), 0, 0])}
    bones['tail'] = {'rotation': cyc(L, n, lambda p: [r(-6 + 4 * math.sin(p * math.tau - 0.5)), r(5 * math.sin(p * math.tau * 2)), 0])}
    bones['tail2'] = {'rotation': cyc(L, n, lambda p: [r(-4 + 5 * math.sin(p * math.tau - 1.2)), r(7 * math.sin(p * math.tau * 2 - 0.8)), 0])}
    bones['tail3'] = {'rotation': cyc(L, n, lambda p: [r(-2 + 6 * math.sin(p * math.tau - 1.9)), r(9 * math.sin(p * math.tau * 2 - 1.6)), 0])}
    bones.update(_life(L, n, 2, 2, 2, 1.8, 1.6))
    return {'loop': True, 'animation_length': 0.4, 'bones': bones}


def anim_attack():
    """The bite lands at 0.30s (SoulHound.BITE_WIND): rear back with the jaw wide, lunge, the jaw snaps shut on the mark."""
    L = 0.6
    return {'animation_length': L, 'bones': {
        'body': {'position': kf([(0, [0, 0, 0]), (0.14, [0, -0.5, 2.5]), (0.27, [0, 0, -4]), (0.4, [0, 0, -1]), (L, [0, 0, 0])]),
                 'rotation': kf([(0, [0, 0, 0]), (0.14, [-6, 0, 0]), (0.27, [10, 0, 0]), (L, [0, 0, 0])])},
        'neck': {'rotation': kf([(0, [0, 0, 0]), (0.14, [-18, 0, 0]), (0.27, [14, 0, 0]), (0.4, [6, 0, 0]), (L, [0, 0, 0])])},
        'head': {'rotation': kf([(0, [0, 0, 0]), (0.14, [-14, 0, 0]), (0.27, [6, 0, 0]), (L, [0, 0, 0])])},
        'jaw': {'rotation': kf([(0, [0, 0, 0]), (0.14, [30, 0, 0]), (0.27, [38, 0, 0]), (0.32, [-14, 0, 0]), (0.45, [4, 0, 0]), (L, [0, 0, 0])])},
        'fl_up': {'rotation': kf([(0, [0, 0, 0]), (0.27, [-40, 0, 0]), (L, [0, 0, 0])])},
        'fr_up': {'rotation': kf([(0, [0, 0, 0]), (0.27, [-40, 0, 0]), (L, [0, 0, 0])])},
        'fl_low': {'rotation': kf([(0, [0, 0, 0]), (L, [0, 0, 0])])},
        'fr_low': {'rotation': kf([(0, [0, 0, 0]), (L, [0, 0, 0])])},
        'fl_paw': {'rotation': kf([(0, [0, 0, 0]), (L, [0, 0, 0])])},
        'fr_paw': {'rotation': kf([(0, [0, 0, 0]), (L, [0, 0, 0])])},
        **_life(L, 8, 1, 1, 3, 2.0, 1.5),
    }}


def anim_pounce():
    """Coil on the haunches (0.4s: SoulHound.POUNCE_WIND), spring at 0.4s, stretch in the air, forefeet reach, land and absorb."""
    L = 1.3
    coil = _legs_planted([(0.0, 0, 0), (0.22, -4.5, -9), (0.38, -6.5, -12)])
    bones = {k: v for k, v in coil.items()}
    air = {'fl': (-62, -8, 4), 'fr': (-56, -10, 4), 'hl': (46, 14, -14), 'hr': (40, 18, -14)}
    land = _legs_planted([(0.88, 0, 0), (1.0, -5, 8), (1.14, -2, 3), (L, 0, 0)])
    for leg in ('fl', 'fr', 'hl', 'hr'):
        u, lo, pw = air[leg]
        for k, v in zip(('up', 'low', 'paw'), (u, lo, pw)):
            name = '%s_%s' % (leg, k)
            frames = [(t, d['rotation'][t]) for d in [coil[name]] for t in d['rotation']]
            frames = [(float(t), v2) for t, v2 in frames if float(t) <= 0.38]
            frames += [(0.5, [v, 0, 0]), (0.74, [v * (1.25 if leg[0] == 'f' else 0.8) if k == 'up' else v, 0, 0])]
            frames += [(float(t), v2) for t, v2 in [(t, land[name]['rotation'][t]) for t in land[name]['rotation']] if float(t) >= 0.88]
            bones[name] = {'rotation': kf(frames)}
    bones['body'] = {
        'position': kf([(0, [0, 0, 0]), (0.22, [0, -4.5, 1]), (0.38, [0, -6.5, 2]), (0.5, [0, 2, -4]), (0.74, [0, 1, -2]), (0.88, [0, 0, 0]),
                        (1.0, [0, -5, 0]), (1.14, [0, -2, 0]), (L, [0, 0, 0])]),
        'rotation': kf([(0, [0, 0, 0]), (0.22, [9, 0, 0]), (0.38, [12, 0, 0]), (0.5, [-14, 0, 0]), (0.74, [4, 0, 0]), (0.88, [14, 0, 0]),
                        (1.0, [8, 0, 0]), (1.14, [2, 0, 0]), (L, [0, 0, 0])])}
    bones['neck'] = {'rotation': kf([(0, [0, 0, 0]), (0.38, [5, 0, 0]), (0.5, [-14, 0, 0]), (0.74, [-4, 0, 0]), (0.9, [4, 0, 0]), (1.14, [2, 0, 0]), (L, [0, 0, 0])])}
    bones['head'] = {'rotation': kf([(0, [0, 0, 0]), (0.38, [3, 0, 0]), (0.5, [-8, 0, 0]), (0.9, [3, 0, 0]), (L, [0, 0, 0])])}
    bones['jaw'] = {'rotation': kf([(0, [0, 0, 0]), (0.3, [14, 0, 0]), (0.5, [34, 0, 0]), (0.9, [38, 0, 0]), (1.0, [-10, 0, 0]), (1.1, [2, 0, 0]), (L, [0, 0, 0])])}
    bones['tail'] = {'rotation': kf([(0, [0, 0, 0]), (0.38, [14, 0, 0]), (0.5, [-8, 0, 0]), (0.9, [-14, 0, 0]), (1.1, [8, 0, 0]), (L, [0, 0, 0])])}
    bones['tail2'] = {'rotation': kf([(0, [0, 0, 0]), (0.5, [-6, 0, 0]), (0.9, [-10, 0, 0]), (L, [0, 0, 0])])}
    bones.update(_life(L, 13, 1, 1, 3, 2.2, 1.5))
    return {'animation_length': L, 'bones': bones}


def anim_howl():
    """Rises onto the haunches' stance, the head thrown back (the forefeet stay planted), a long howl, then settles."""
    L = 2.0
    keys = [(0, 0, 0), (0.2, 0.7, -7), (0.4, 1.4, -14), (1.6, 1.4, -14), (1.8, 0.7, -7), (L, 0, 0)]
    bones = _legs_planted(keys)
    bones['body'] = {'rotation': kf([(t, [-th, 0, 0]) for t, dy, th in keys]), 'position': kf([(t, [0, dy, 0]) for t, dy, th in keys])}
    bones['neck'] = {'rotation': kf([(0, [0, 0, 0]), (0.4, [-34, 0, 0]), (1.6, [-36, 0, 0]), (L, [0, 0, 0])])}
    bones['head'] = {'rotation': kf([(0, [0, 0, 0]), (0.4, [-36, 0, 0]), (1.6, [-38, 0, 0]), (L, [0, 0, 0])])}
    bones['jaw'] = {'rotation': kf([(0, [0, 0, 0]), (0.5, [30, 0, 0]), (1.0, [22, 0, 0]), (1.4, [32, 0, 0]), (L, [0, 0, 0])])}
    bones['mane'] = {'rotation': kf([(0, [0, 0, 0]), (0.5, [-5, 0, 0]), (1.0, [4, 0, 0]), (1.5, [-4, 0, 0]), (L, [0, 0, 0])])}
    bones['tail'] = {'rotation': kf([(0, [0, 0, 0]), (0.4, [-30, 0, 0]), (1.6, [-30, 0, 0]), (L, [0, 0, 0])])}
    bones.update(_life(L, 20, 2, 2, 5, 1.2, 2.2))
    return {'animation_length': L, 'bones': bones}


def anim_death():
    """Staggers, drops, and rolls onto its flank: the body ends lying on the ground (its centre ~7px up), the legs stiffening."""
    L = 0.8
    return {'animation_length': L, 'bones': {
        'body': {'position': kf([(0, [0, 0, 0]), (0.2, [0, -2, 0]), (0.5, [0, -12, 0]), (L, [0, -20.5, 0])]),
                 'rotation': kf([(0, [0, 0, 0]), (0.2, [4, 0, 10]), (0.5, [-4, 0, 50]), (L, [0, 0, 88])])},
        'neck': {'rotation': kf([(0, [0, 0, 0]), (0.2, [-12, 0, 0]), (0.5, [12, 0, -10]), (L, [26, 0, -16])])},
        'head': {'rotation': kf([(0, [0, 0, 0]), (0.2, [-10, 0, 0]), (L, [10, 0, 0])])},
        'jaw': {'rotation': kf([(0, [0, 0, 0]), (0.2, [34, 0, 0]), (L, [22, 0, 0])])},
        'fl_up': {'rotation': kf([(0, [0, 0, 0]), (0.2, [-30, 0, 0]), (L, [-24, 0, 10])])},
        'fr_up': {'rotation': kf([(0, [0, 0, 0]), (0.2, [-20, 0, 0]), (L, [-18, 0, 14])])},
        'hl_up': {'rotation': kf([(0, [0, 0, 0]), (0.2, [20, 0, 0]), (L, [34, 0, 10])])},
        'hr_up': {'rotation': kf([(0, [0, 0, 0]), (0.2, [14, 0, 0]), (L, [28, 0, 14])])},
        'tail': {'rotation': kf([(0, [0, 0, 0]), (0.5, [-10, 10, 0]), (L, [-18, 20, 0])])},
    }}


def main():
    rng = np.random.default_rng(1309)
    build()
    global H
    used = pack()
    H = 1 << int(used).bit_length()
    tex, glow = paint(rng)
    geo_bones = []
    for b in BONES.values():
        out = {'name': b['name'], 'pivot': b['pivot']}
        if 'parent' in b:
            out['parent'] = b['parent']
        cubes = []
        for c in b['cubes']:
            cc = {'origin': c['origin'], 'size': c['size'],
                  'uv': {f: {'uv': [x, y], 'uv_size': [w, h]} for f, (x, y, w, h) in c['uvs'].items()}}
            for k in ('rotation', 'pivot'):
                if k in c:
                    cc[k] = c[k]
            cubes.append(cc)
        if cubes:
            out['cubes'] = cubes
        geo_bones.append(out)
    geo = {'format_version': '1.12.0', 'minecraft:geometry': [{
        'description': {'identifier': 'geometry.soul_hound', 'texture_width': W, 'texture_height': H,
                        'visible_bounds_width': 5, 'visible_bounds_height': 4, 'visible_bounds_offset': [0, 1.2, 0]},
        'bones': geo_bones}]}
    anims = {'format_version': '1.8.0', 'animations': {
        'animation.soul_hound.idle': anim_idle(), 'animation.soul_hound.walk': anim_walk(), 'animation.soul_hound.run': anim_run(), 'animation.soul_hound.attack': anim_attack(),
        'animation.soul_hound.pounce': anim_pounce(), 'animation.soul_hound.howl': anim_howl(), 'animation.soul_hound.death': anim_death()}}
    for rel, data in (('geo/entity/host/soul_hound.geo.json', geo), ('animations/entity/host/soul_hound.animation.json', anims)):
        p = os.path.join(ROOT, rel)
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with open(p, 'w') as f:
            json.dump(data, f, indent=1)
    d = os.path.join(ROOT, 'textures/entity/host')
    os.makedirs(d, exist_ok=True)
    tex.save(os.path.join(d, 'soul_hound.png'))
    glow.save(os.path.join(d, 'soul_hound_glowmask.png'))
    print('atlas rows used: %d/%d, bones %d, cubes %d' % (used, H, len(BONES), sum(len(b['cubes']) for b in BONES.values())))


if __name__ == '__main__':
    main()
