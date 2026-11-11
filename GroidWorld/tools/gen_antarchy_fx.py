#!/usr/bin/env python3
"""The Antarchy bosses' attack props (docs/ANTARCHY_OVERHAUL.md): models, textures and clips that fx/AntarchyProp draws from
geo/antarchy/prop, textures/antarchy/prop and animations/antarchy/prop. Everything is written from here:

    python3 tools/gen_antarchy_fx.py            # all
    python3 tools/gen_antarchy_fx.py kraken     # the Kraken's

Models: Bedrock geometry, 16 px to the block, front +z, up +y (AntarchyProp's renderer turns them by the prop's yaw and pitch). A prop stretched
between two points (an arc) keeps its length in the "root" bone's y scale: never animate that. Look at them in Blockbench:
    python3 tools/bb_antarchy.py sheet <out.png> prop/<name> <clip>:<t> ...
"""
import json
import math
import os
import random
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from gen_kotm_props import Pack, shade, FACE_LIGHT, mottle, bone, geo  # noqa: E402

RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')


def write(name, g, tex, anims):
    for sub, ext, data in (('geo', '.geo.json', g), ('animations', '.animation.json', {'format_version': '1.8.0', 'animations': anims})):
        d = os.path.join(RES, sub, 'antarchy', 'prop')
        os.makedirs(d, exist_ok=True)
        json.dump(data, open(os.path.join(d, name + ext), 'w'), indent=1)
    d = os.path.join(RES, 'textures', 'antarchy', 'prop')
    os.makedirs(d, exist_ok=True)
    tex.save(os.path.join(d, name + '.png'))


def smooth(points):
    """[(t, [x, y, z])] -> Bedrock keys eased as GeckoLib's catmullrom."""
    return {('%g' % round(t, 4)): {'post': {'vector': [round(v, 3) for v in vec]}, 'lerp_mode': 'catmullrom'} for t, vec in points}


def linear(points):
    return {('%g' % round(t, 4)): {'vector': [round(v, 3) for v in vec]} for t, vec in points}


def sampled(fn, length, step=0.05, spline=True):
    pts = [(min(length, i * step), fn(min(length, i * step))) for i in range(int(round(length / step)) + 1)]
    return smooth(pts) if spline else linear(pts)


def clip(length, bones, loop=False, hold=False):
    a = {'animation_length': length, 'bones': bones}
    if loop:
        a['loop'] = True
    elif hold:
        a['loop'] = 'hold_on_last_frame'
    return a


# ------------------------------------------------------------------------------------------------ the Kraken

KRAKEN_TEX = os.path.join(RES, 'textures', 'antarchy', 'entity', 'kraken.png')
KRAKEN_GLOW = os.path.join(RES, 'textures', 'antarchy', 'entity', 'kraken_emissive.png')
KRAKEN_GEO = os.path.join(RES, 'geo', 'antarchy', 'kraken.geo.json')
INDIGO, INDIGO2, SUCKER = (44, 40, 112), (30, 26, 78), (196, 148, 88)


def kraken_tentacle():
    """`kraken_tentacle`: one of the Kraken's own tentacles (its right front one, cubes and texture lifted as they are), rooted in the ground and
    pointing up, 264 px long. Joints t1 (base) to t6 (tip). Clips: `erupt` bursts up from below with the coil unwinding; `hold` sways (loop);
    `grip` curls the upper half down over whatever is at its foot, `gripped` squeezes (loop); `lash` whips forward (+z) and back; `sink` coils
    and pulls it under."""
    src = Image.open(KRAKEN_TEX).convert('RGBA')
    glow = Image.open(KRAKEN_GLOW).convert('RGBA')
    g = json.load(open(KRAKEN_GEO))['minecraft:geometry'][0]
    chain = ['r_tentacule', 'r_tentacule2', 'r_tentacule3', 'r_tentacule4', 'r_tentacule5', 'r_tentacule6']
    by = {b['name']: b for b in g['bones']}
    t = Pack(512, 128)
    dx, dy, dz = 28.1875, -58.375, 42.5           # the root joint to the origin
    bones = [bone('root', []), {'name': 'base', 'parent': 'root', 'pivot': [0, 0, 0], 'rotation': [180, 0, 0], 'cubes': []}]
    parent = 'base'
    for i, name in enumerate(chain):
        b = by[name]
        cubes = []
        for c in b['cubes']:
            w, h, d = (int(math.ceil(v)) for v in c['size'])
            uv = [t.cx, t.cy]
            fw, fh = 2 * (w + d), d + h
            if t.cx + fw > t.w:
                t.cx, t.cy, t.row = 0, t.cy + t.row, 0
                uv = [t.cx, t.cy]
            t.cx += fw
            t.row = max(t.row, fh)
            nc = t.lift([c['origin'][0] + dx, c['origin'][1] + dy, c['origin'][2] + dz], c['size'], uv, src, c['uv'], glow)
            nc['pivot'] = [c['pivot'][0] + dx, c['pivot'][1] + dy, c['pivot'][2] + dz]
            nc['rotation'] = c['rotation']
            if c.get('mirror'):
                nc['mirror'] = True
            cubes.append(nc)
        p = b['pivot']
        bones.append(bone('t%d' % (i + 1), cubes, parent, (p[0] + dx, p[1] + dy, p[2] + dz)))
        parent = 't%d' % (i + 1)

    def sway(u, amp=1.0):
        w = 2 * math.pi * u / 2.4
        return {'t%d' % (i + 1): [amp * (6 + 3 * i) * math.sin(w + i * 0.75), 0, amp * (7 + 2 * i) * math.sin(w * 1 + i * 0.9 + 1.3)] for i in range(6)}

    rest = sway(0)
    anims = {}
    # erupt: from coiled under the ground to the sway's first frame, the tip a beat behind the base
    eb = {'root': {'position': smooth([(0, [0, -280, 0]), (0.18, [0, -40, 0]), (0.3, [0, 12, 0]), (0.42, [0, -3, 0]), (0.55, [0, 0, 0])])}}
    for i in range(6):
        n = 't%d' % (i + 1)
        lag = 0.04 * i
        eb[n] = {'rotation': smooth([(0, [34, 0, 18 * (-1) ** i]), (0.12 + lag, [28, 0, 14 * (-1) ** i]), (0.3 + lag, [-14 - 2 * i, 0, -6 * (-1) ** i]),
                                     (0.55, rest[n])]),
                 'scale': smooth([(0, [0.85, 1.0, 0.85]), (0.25 + lag, [0.9, 1.12, 0.9]), (0.55, [1, 1, 1])])}
    anims['erupt'] = clip(0.55, eb, hold=True)
    anims['hold'] = clip(2.4, {n: {'rotation': sampled(lambda u, n=n: sway(u)[n], 2.4, 0.2)} for n in rest}, loop=True)
    # grip: the upper four joints fold down toward its foot (+z side), the base leaning in
    curl = {'t1': [10, 0, 0], 't2': [22, 0, 0], 't3': [38, 0, 0], 't4': [46, 0, 0], 't5': [52, 0, 0], 't6': [40, 0, 0]}
    anims['grip'] = clip(0.5, {n: {'rotation': smooth([(0, rest[n]), (0.22, [curl[n][0] * 1.15, 0, 0]), (0.5, curl[n])])} for n in rest}, hold=True)
    anims['gripped'] = clip(0.6, {n: {'rotation': smooth([(0, curl[n]), (0.3, [curl[n][0] * 1.08, 0, 0]), (0.6, curl[n])]),
                                      'scale': smooth([(0, [1, 1, 1]), (0.3, [0.92, 1.03, 0.92]), (0.6, [1, 1, 1])])} for n in rest}, loop=True)
    # lash: cocked back, then a whip down the front with each joint a beat later, and back to the sway
    lb = {}
    for i in range(6):
        n = 't%d' % (i + 1)
        lag = 0.035 * i
        lb[n] = {'rotation': smooth([(0, rest[n]), (0.22, [-26 - 3 * i, 0, 0]), (0.36 + lag, [34 + 6 * i, 0, 0]), (0.5 + lag, [24 + 2 * i, 0, 0]), (0.8, rest[n])])}
    anims['lash'] = clip(0.8, lb)
    sb = {'root': {'position': smooth([(0, [0, 0, 0]), (0.15, [0, 6, 0]), (0.5, [0, -290, 0])])}}
    for i in range(6):
        n = 't%d' % (i + 1)
        sb[n] = {'rotation': smooth([(0, rest[n]), (0.25, [30, 0, 16 * (-1) ** i]), (0.5, [36, 0, 20 * (-1) ** i])])}
    anims['sink'] = clip(0.5, sb, hold=True)
    write('kraken_tentacle', geo('kraken_tentacle', 512, 128, bones), t, anims)


def kraken_rupture():
    """`kraken_rupture`: the ground torn open where a tentacle comes up: a pit of wet black earth and ten slabs of rock and turf heaved up round
    it, edges cracked. `burst` heaves them up and out with an overshoot; `settle` holds; `close` sinks them back."""
    t = Pack(256, 128)
    rnd = random.Random(7)
    ROCK = [(86, 80, 72), (104, 96, 86), (70, 64, 58), (118, 108, 96)]
    TURF = [(66, 92, 46), (80, 108, 54), (58, 78, 40)]
    pit_paint = mottle([(18, 16, 20), (28, 24, 28), (12, 10, 14)], 3, edge=0.6)
    bones = [bone('root', []), bone('pit', [t.put([-15, -2.2, -15], [30, 1, 30], pit_paint)], 'root')]
    anim = {}
    for i in range(10):
        a = 2 * math.pi * i / 10 + rnd.uniform(-0.15, 0.15)
        r = 15 + rnd.uniform(-1, 2)
        w, l, h = rnd.randint(9, 14), rnd.randint(10, 16), rnd.randint(3, 5)

        def slab(f, x, y, fw, fh, i=i):
            rock = ROCK[(x * 3 + y * 5 + i) % len(ROCK)]
            if f == 'up':
                c = TURF[(x + y * 2 + i) % len(TURF)] if (x + y + i) % 7 else ROCK[1]
                return shade(c, FACE_LIGHT[f] * (0.85 if x in (0, fw - 1) or y in (0, fh - 1) else 1))
            k = FACE_LIGHT[f] * (0.75 if y == 0 and f != 'down' else 1) * (0.9 if (x * 7 + y * 3) % 5 == 0 else 1)
            return shade(rock, k)
        cube = t.put([-w / 2, -h, 0], [w, h, l], slab)
        cx, cz = math.sin(a) * r, math.cos(a) * r
        name = 's%d' % i
        bones.append({'name': name, 'parent': 'root', 'pivot': [cx, 0, cz], 'rotation': [0, math.degrees(a), 0], 'cubes': [dict(cube, origin=[cx - w / 2, -h, cz])]})
        tilt = rnd.uniform(34, 58)            # outer edge heaved up, the turf facing out
        d = 0.03 * (i % 4)
        anim[name] = {'rotation': smooth([(0, [0, 0, 0]), (0.16 + d, [tilt * 1.25, 0, rnd.uniform(-8, 8)]), (0.3 + d, [tilt, 0, 0]), (0.45, [tilt, 0, 0])]),
                      'position': smooth([(0, [0, -6, 0]), (0.14 + d, [0, 3, 0]), (0.45, [0, 0, 0])])}
    anims = {'burst': clip(0.45, anim, hold=True)}
    close = {}
    for n, ch in anim.items():
        last = list(ch['rotation'].values())[-1]['post']['vector']
        close[n] = {'rotation': smooth([(0, last), (0.6, [0, 0, 0])]), 'position': smooth([(0, [0, 0, 0]), (0.6, [0, -9, 0])])}
    close['pit'] = {'scale': smooth([(0, [1, 1, 1]), (0.6, [0.2, 1, 0.2])])}
    anims['close'] = clip(0.6, close, hold=True)
    write('kraken_rupture', geo('kraken_rupture', 256, 128, bones), t, anims)


def kraken_arc():
    """`kraken_arc`: storm fire jumping between two risen tentacles: a jagged white-hot core in a blue sheath, eight kinked links up its 16 px
    (stretched to the span by the prop's length). Drawn only through its glow (the base texture is clear), so it adds light. `crackle` loops
    the links jumping and flaring."""
    t = Pack(128, 64)
    clear = lambda f, x, y, w, h: (0, 0, 0, 0)
    core = lambda f, x, y, w, h: (235, 250, 255, 255)
    sheath = lambda f, x, y, w, h: (70, 120, 255, 255) if (x + y) % 3 else (120, 170, 255, 255)
    rnd = random.Random(11)
    pts = [(0, 0)] + [(rnd.uniform(-5, 5), rnd.uniform(-5, 5)) for _ in range(7)] + [(0, 0)]
    bones = [bone('root', [])]
    anim = {}
    for i in range(8):
        (x0, z0), (x1, z1) = pts[i], pts[i + 1]
        y0 = i * 2
        dxz = math.hypot(x1 - x0, z1 - z0)
        # a bar from (x0,y0,z0) leaning toward the next point: turn about the axis across the lean
        lean = math.degrees(math.atan2(dxz, 2))
        yaw = math.degrees(math.atan2(x1 - x0, z1 - z0))
        c1 = t.put([x0 - 0.5, y0, z0 - 0.5], [1, 2.4, 1], clear, glow=core)
        c2 = t.put([x0 - 1.5, y0, z0 - 1.5], [3, 2.4, 3], clear, glow=sheath)
        for c in (c1, c2):
            c['pivot'] = [x0, y0, z0]
            c['rotation'] = [lean, yaw, 0]
        name = 'l%d' % i
        bones.append(bone(name, [c1, c2], 'root', (x0, y0, z0)))
        jit = random.Random(100 + i)
        anim[name] = {'position': linear([(k * 0.05, [jit.uniform(-1.6, 1.6), 0, jit.uniform(-1.6, 1.6)]) for k in range(7)] + [(0.35, [0, 0, 0])]),
                      'scale': linear([(k * 0.05, [jit.uniform(0.5, 1.5)] * 3) for k in range(7)] + [(0.35, [1, 1, 1])])}
        anim[name]['position']['0'] = {'vector': [0, 0, 0]}
    write('kraken_arc', geo('kraken_arc', 128, 64, bones), t, {'crackle': clip(0.35, anim, loop=True)})


def kraken_ink():
    """`kraken_ink`: the Kraken's ink pall, about 6 blocks across at size 1: sixteen swollen lobes of oily blue-black ink with a violet sheen on
    their tops, heaped round a low centre. `spread` blooms it out from the middle; `churn` (loop) rolls the lobes over; drawn translucent."""
    t = Pack(512, 512)
    rnd = random.Random(23)
    ink = [(18, 14, 34), (24, 18, 48), (14, 10, 26), (30, 22, 60)]

    def oil(seed):
        r = random.Random(seed)
        tint = r.uniform(-0.08, 0.08)

        def p(f, x, y, w, h):
            # ink is smooth: dark below, a violet-blue sheen toward the top, a soft highlight band on the upper face
            if f == 'up':
                d = math.hypot((x - w / 2) / max(1, w / 2), (y - h / 2) / max(1, h / 2))
                k = 1.0 + 0.5 * max(0, 1 - abs(d - 0.55) * 4)
                c = (int(34 * k), int(26 * k), int(70 * k))
                return c + (225,)
            if f == 'down':
                return (8, 6, 16, 215)
            v = y / max(1, h - 1)                    # 0 at the top of a side face
            k = (1 - v) * 0.9 + 0.25 + tint + 0.03 * ((x * 5 + y * 3 + seed) % 3)
            c = (int(30 * k), int(22 * k), int(62 * k))
            return shade(c, FACE_LIGHT[f])[:3] + (225,)
        return p
    bones = [bone('root', [])]
    spread, churn = {}, {}
    for i in range(22):
        ang = rnd.uniform(0, 2 * math.pi)
        rad = rnd.uniform(4, 38) if i else 0
        s = int(30 - rad / 2 + rnd.randint(-3, 3)) if i else 34
        hgt = int(s * rnd.uniform(0.45, 0.7))
        cx, cz = math.sin(ang) * rad, math.cos(ang) * rad
        cy = rnd.uniform(-2, 8 - rad / 8)
        c = t.put([cx - s / 2, cy, cz - s / 2], [s, hgt, s], oil(i), rot=[rnd.uniform(-22, 22), rnd.uniform(0, 90), rnd.uniform(-22, 22)],
                  pivot=[cx, cy + hgt / 2, cz])
        n = 'b%d' % i
        bones.append(bone(n, [c], 'root', (cx, cy + hgt / 2, cz)))
        d = rad / 38 * 0.25
        spread[n] = {'scale': smooth([(0, [0.08, 0.08, 0.08]), (0.15 + d, [0.5, 0.4, 0.5]), (0.45 + d, [1.08, 1.12, 1.08]), (0.75, [1, 1, 1])]),
                     'position': smooth([(0, [-cx * 0.8, 2, -cz * 0.8]), (0.45 + d, [cx * 0.06, 0, cz * 0.06]), (0.75, [0, 0, 0])])}
        ph = rnd.uniform(0, 2 * math.pi)
        churn[n] = {'position': sampled(lambda u, ph=ph: [1.6 * math.sin(2 * math.pi * u / 4 + ph), 1.2 * math.sin(2 * math.pi * u / 2 + ph), 1.6 * math.cos(2 * math.pi * u / 4 + ph)], 4, 0.5),
                    'scale': sampled(lambda u, ph=ph: [1 + 0.06 * math.sin(2 * math.pi * u / 2 + ph)] * 3, 4, 0.5)}
    write('kraken_ink', geo('kraken_ink', 512, 512, bones), t, {'spread': clip(0.75, spread, hold=True), 'churn': clip(4, churn, loop=True)})


def kraken_ink_glob():
    """`kraken_ink_glob`: the gob of ink spat at a target: a fat round slug of ink, two side lobes and a tail of drips trailing behind it (-z).
    `wobble` (loop) quivers it in flight."""
    t = Pack(128, 64)
    ink = lambda f, x, y, w, h: ((34, 26, 70, 255) if f == 'up' else (10, 8, 20, 255) if f == 'down' else shade((30, 22, 62), FACE_LIGHT[f] * (1.1 - 0.6 * y / max(1, h - 1))))
    body = [t.put([-5, -4.5, -5], [10, 9, 10], ink), t.put([-6.5, -3, -3], [13, 6, 6], ink), t.put([-3, -6, -4], [6, 12, 8], ink)]
    drips = [t.put([-1.5 + (i % 2), -1.5 - i * 0.6, -8 - i * 3.5], [3 - i * 0.5, 3 - i * 0.5, 3], ink) for i in range(4)]
    bones = [bone('root', []), bone('glob', body, 'root'), bone('tail', drips, 'glob', (0, 0, -5))]
    wob = {'glob': {'scale': sampled(lambda u: [1 + 0.1 * math.sin(u * 2 * math.pi / 0.4), 1 - 0.08 * math.sin(u * 2 * math.pi / 0.4), 1 + 0.06 * math.cos(u * 2 * math.pi / 0.4)], 0.4, 0.05)},
           'tail': {'rotation': sampled(lambda u: [8 * math.sin(u * 2 * math.pi / 0.4), 10 * math.cos(u * 2 * math.pi / 0.4), 0], 0.4, 0.05)}}
    write('kraken_ink_glob', geo('kraken_ink_glob', 128, 64, bones), t, {'wobble': clip(0.4, wob, loop=True)})


def kraken_maelstrom():
    """`kraken_maelstrom`: the whirlpool the Kraken stirs, 14 blocks across at size 1: five rings of foam-capped water planks stepping down into a
    dark funnel, each turning faster than the one outside it. `form` (0.8 s) opens it from the middle; `churn` loops; `collapse` closes it."""
    t = Pack(512, 256)
    rnd = random.Random(31)
    water = [(30, 92, 120), (38, 110, 140), (26, 80, 108), (48, 128, 156)]

    def plank(seed):
        r = random.Random(seed)

        def p(f, x, y, w, h):
            if f == 'up':
                foam = (y < 2 or r.random() < 0.18)
                c = (226, 242, 248) if foam else water[(x + y + seed) % 4]
                return shade(c, 1.0)[:3] + (230 if foam else 200,)
            c = water[(x * 3 + y + seed) % 4]
            return shade(c, FACE_LIGHT[f] * (1.15 if y == 0 else 1))[:3] + (205,)
        return p
    bones = [bone('root', [])]
    form, churn, collapse = {}, {}, {}
    radii = [104, 84, 64, 44, 26]
    for k, r in enumerate(radii):
        y = -(1 - r / 110) * 40
        n = max(10, int(2 * math.pi * r / 13))
        cubes = []
        for i in range(n):
            a = 2 * math.pi * i / n
            chord = 2 * math.pi * r / n + 1.5
            cx, cz = math.sin(a) * r, math.cos(a) * r
            c = t.put([cx - chord / 2, y - 2, cz - 3], [chord, 3, 6], plank(k * 50 + i % 7), rot=[0, math.degrees(a), (r - 20) / 6 * 1.0],
                      pivot=[cx, y, cz])
            cubes.append(c)
        name = 'ring%d' % k
        bones.append(bone(name, cubes, 'root'))
        turns = k + 1                                # inner rings turn faster; whole turns per loop keep it seamless
        churn[name] = {'rotation': linear([(0, [0, 0, 0]), (2.0, [0, -360 * turns, 0])])}
        d = (len(radii) - 1 - k) * 0.08
        form[name] = {'scale': smooth([(0, [0.05, 1, 0.05]), (0.3 + d, [0.6, 1, 0.6]), (0.6 + d / 2, [1.04, 1, 1.04]), (0.8, [1, 1, 1])]),
                      'rotation': linear([(0, [0, 90 * turns, 0]), (0.8, [0, 0, 0])])}
        collapse[name] = {'scale': smooth([(0, [1, 1, 1]), (0.5, [0.05, 1, 0.05])]), 'position': smooth([(0, [0, 0, 0]), (0.5, [0, -10, 0])])}
    eye = mottle([(6, 18, 28), (10, 26, 40), (4, 12, 20)], 9, edge=0.7)
    bones.append(bone('eye', [t.put([-14, -44, -14], [28, 3, 28], eye)], 'root'))
    write('kraken_maelstrom', geo('kraken_maelstrom', 512, 256, bones), t,
          {'form': clip(0.8, form, hold=True), 'churn': clip(2.0, churn, loop=True), 'collapse': clip(0.5, collapse, hold=True)})


# ------------------------------------------------------------------------------------------------ the King

def king_cinder_lane():
    """`king_cinder_lane`: 3 blocks of ground the King's left head has scorched (front +z, laid end to end along the lane): a charred slab split
    by glowing seams, embers heaped on it. `lay` spreads it forward from its back edge; `smoulder` (loop) breathes the embers."""
    t = Pack(256, 128)
    rnd = random.Random(41)
    seam = lambda x, y: (x * 7 + y * 13) % 23 < 2 or (x + 2 * y) % 17 == 0

    def slab(f, x, y, w, h):
        if f == 'up' and seam(x, y):
            return (255, 120 + (x * 5) % 60, 30, 255)
        c = (44 + (x * 3 + y) % 10, 34 + (x + y) % 8, 30)
        return shade(c, FACE_LIGHT[f])
    sglow = lambda f, x, y, w, h: (255, 130, 40, 255) if f == 'up' and seam(x, y) else None
    ember = lambda f, x, y, w, h: (255, 90 + (x + y * 3) % 120, 20, 255)
    bones = [bone('root', []), bone('slab', [t.put([-14, -1.5, 0], [28, 2, 48], slab, glow=sglow)], 'root', (0, 0, 0))]
    anim_s = {}
    for i in range(9):
        x, z = rnd.uniform(-11, 11), rnd.uniform(4, 44)
        sz = rnd.choice([2, 3, 3, 4])
        n = 'e%d' % i
        bones.append(bone(n, [t.put([x - sz / 2, 0, z - sz / 2], [sz, sz * 0.8, sz], ember, glow=ember)], 'root', (x, 0, z)))
        ph = rnd.uniform(0, 6.28)
        anim_s[n] = {'scale': sampled(lambda u, ph=ph: [1 + 0.35 * math.sin(u * 6.28 / 1.2 + ph)] * 3, 1.2, 0.2),
                     'position': sampled(lambda u, ph=ph: [0, 0.6 + 0.6 * math.sin(u * 6.28 / 1.2 + ph), 0], 1.2, 0.2)}
    lay = {'slab': {'scale': smooth([(0, [0.6, 1, 0.05]), (0.25, [1.05, 1, 1.05]), (0.4, [1, 1, 1])])}}
    write('king_cinder_lane', geo('king_cinder_lane', 256, 128, bones), t, {'lay': clip(0.4, lay, hold=True), 'smoulder': clip(1.2, anim_s, loop=True)})


def king_frost_lane():
    """`king_frost_lane`: 3 blocks of ground the King's right head has frozen: a rimed slab and a crop of blue ice blades leaning out of it.
    `grow` shoots the blades up (overshoot); they then stand."""
    t = Pack(256, 128)
    rnd = random.Random(43)
    rime = lambda f, x, y, w, h: shade((200 + (x * 3 + y * 5) % 30, 226 + (x + y) % 20, 248), FACE_LIGHT[f])

    def blade(f, x, y, w, h):
        k = 0.75 + 0.35 * (1 - y / max(1, h - 1)) if f not in ('up', 'down') else 1.1
        c = (120, 190, 240) if (x + y) % 5 else (210, 240, 255)
        return shade(c, FACE_LIGHT[f] * k)[:3] + (215,)
    bglow = lambda f, x, y, w, h: (40, 90, 140, 255) if y < 3 else None
    bones = [bone('root', []), bone('slab', [t.put([-14, -1.5, 0], [28, 1.6, 48], rime)], 'root')]
    grow = {}
    for i in range(8):
        x, z = rnd.uniform(-10, 10), rnd.uniform(4, 44)
        h = rnd.randint(12, 26)
        w = rnd.choice([3, 4, 5])
        n = 'b%d' % i
        c = t.put([x - w / 2, 0, z - w / 2], [w, h, w], blade, glow=bglow, rot=[rnd.uniform(-22, 22), rnd.uniform(0, 90), rnd.uniform(-22, 22)], pivot=[x, 0, z])
        bones.append(bone(n, [c], 'root', (x, 0, z)))
        d = z / 48 * 0.2
        grow[n] = {'scale': smooth([(0, [0.4, 0.02, 0.4]), (0.12 + d, [0.8, 0.5, 0.8]), (0.28 + d, [1.05, 1.18, 1.05]), (0.5, [1, 1, 1])])}
    write('king_frost_lane', geo('king_frost_lane', 256, 128, bones), t, {'grow': clip(0.5, grow, hold=True)})


def king_steam_geyser():
    """`king_steam_geyser`: where fire and frost lanes cross, the ground bursts: a column of billowing steam (rings of grey-white puffs, wider as
    they rise) with shards of ice flung out of its foot. `erupt` throws it up 10 blocks and the shards out; `vent` (loop) keeps it rolling."""
    t = Pack(512, 256)
    rnd = random.Random(47)
    puff = lambda f, x, y, w, h: shade((232, 236, 240) if (x + y) % 4 else (200, 206, 214), FACE_LIGHT[f] * 1.05)[:3] + (200,)
    shard = lambda f, x, y, w, h: shade((150, 210, 250), FACE_LIGHT[f])[:3] + (230,)
    bones = [bone('root', [])]
    erupt, vent = {}, {}
    for k in range(7):
        y = k * 24
        r = 8 + k * 3
        cubes = []
        for i in range(8):
            a = 2 * math.pi * i / 8 + k * 0.4
            s = rnd.randint(10, 14) + k
            cx, cz = math.sin(a) * r, math.cos(a) * r
            cubes.append(t.put([cx - s / 2, y, cz - s / 2], [s, s * 0.8, s], puff, rot=[0, rnd.uniform(0, 90), 0], pivot=[cx, y, cz]))
        n = 'ring%d' % k
        bones.append(bone(n, cubes, 'root', (0, y, 0)))
        d = k * 0.05
        erupt[n] = {'position': smooth([(0, [0, -y, 0]), (0.2 + d, [0, 6, 0]), (0.45 + d, [0, 0, 0])]),
                    'scale': smooth([(0, [0.2, 0.2, 0.2]), (0.25 + d, [1.15, 1.15, 1.15]), (0.5 + d, [1, 1, 1])])}
        vent[n] = {'rotation': linear([(0, [0, 0, 0]), (1.0, [0, 360 * (1 if k % 2 else -1), 0])]),
                   'scale': sampled(lambda u, k=k: [1 + 0.08 * math.sin(u * 6.28 + k)] * 3, 1.0, 0.25)}
    for i in range(8):
        a = 2 * math.pi * i / 8
        n = 's%d' % i
        bones.append(bone(n, [t.put([-1.5, 0, -1.5], [3, 9, 3], shard, rot=[30, math.degrees(a), 0], pivot=[0, 0, 0])], 'root'))
        out = [math.sin(a) * 60, 40, math.cos(a) * 60]
        erupt[n] = {'position': smooth([(0, [0, 0, 0]), (0.3, [out[0] * 0.6, out[1], out[2] * 0.6]), (0.6, [out[0], 0, out[2]])]),
                    'scale': smooth([(0, [1, 1, 1]), (0.5, [1, 1, 1]), (0.6, [0, 0, 0])])}
    write('king_steam_geyser', geo('king_steam_geyser', 512, 256, bones), t, {'erupt': clip(0.6, erupt, hold=True), 'vent': clip(1.0, vent, loop=True)})


KING = [king_cinder_lane, king_frost_lane, king_steam_geyser]

# ------------------------------------------------------------------------------------------------ the Queen

def queen_echo():
    """`queen_echo`: the Queen's afterimage: her own model and clips, her texture washed to a cold violet (drawn translucent, glowing at the seams of
    her plates). Faces -z like her (the prop is turned half round). Plays her `idle` and her `shoot_1`."""
    g = json.load(open(os.path.join(RES, 'geo', 'antarchy', 'queen.geo.json')))
    a = json.load(open(os.path.join(RES, 'animations', 'antarchy', 'queen.animation.json')))
    src = Image.open(os.path.join(RES, 'textures', 'antarchy', 'entity', 'queen', 'queen.png')).convert('RGBA')
    out = Image.new('RGBA', src.size)
    glow = Image.new('RGBA', src.size)
    px, po, pg = src.load(), out.load(), glow.load()
    for y in range(src.size[1]):
        for x in range(src.size[0]):
            r, gg, b, al = px[x, y]
            if al == 0:
                continue
            lum = (r * 0.3 + gg * 0.59 + b * 0.11) / 255
            po[x, y] = (int(90 + 110 * lum), int(60 + 70 * lum), int(170 + 85 * lum), 150)
            if lum > 0.72:
                pg[x, y] = (150, 110, 255, 255)
    d = os.path.join(RES, 'geo', 'antarchy', 'prop')
    os.makedirs(d, exist_ok=True)
    json.dump(g, open(os.path.join(d, 'queen_echo.geo.json'), 'w'))
    d = os.path.join(RES, 'animations', 'antarchy', 'prop')
    json.dump({'format_version': '1.8.0', 'animations': {k: a['animations'][k] for k in ('idle', 'shoot_1')}}, open(os.path.join(d, 'queen_echo.animation.json'), 'w'))
    d = os.path.join(RES, 'textures', 'antarchy', 'prop')
    out.save(os.path.join(d, 'queen_echo.png'))
    glow.save(os.path.join(d, 'queen_echo_glow.png'))


def queen_hourglass_shards():
    """`queen_hourglass_shards`: where she blinked out, the moment breaks: ten panes of smoked glass rimmed in gold and the two hands of a clock,
    flung out and spinning (`shatter`), shrinking to nothing."""
    t = Pack(256, 128)
    rnd = random.Random(53)
    glass = lambda f, x, y, w, h: (214, 170, 60, 255) if x in (0, w - 1) or y in (0, h - 1) else (70, 50, 110, 170)
    gglow = lambda f, x, y, w, h: (190, 140, 255, 255) if x not in (0, w - 1) and y not in (0, h - 1) and (x + y) % 4 == 0 else None
    gold = lambda f, x, y, w, h: shade((226, 182, 70), FACE_LIGHT[f])
    bones = [bone('root', [])]
    anim = {}
    for i in range(12):
        hand = i >= 10
        w, h = (2, 18 if i == 10 else 12) if hand else (rnd.randint(5, 9), rnd.randint(7, 13))
        c = t.put([-w / 2, -h / 2, -0.5], [w, h, 1], gold if hand else glass, glow=None if hand else gglow)
        n = 'p%d' % i
        bones.append(bone(n, [c], 'root', (0, 0, 0)))
        a = rnd.uniform(0, 2 * math.pi)
        el = rnd.uniform(-0.6, 0.9)
        out = [math.cos(a) * 70 * math.cos(el), 30 + math.sin(el) * 50, math.sin(a) * 70 * math.cos(el)]
        spin = [rnd.uniform(-540, 540) for _ in range(3)]
        anim[n] = {'position': smooth([(0, [0, 16, 0]), (0.5, [out[0] * 0.8, out[1] * 0.9, out[2] * 0.8]), (1.0, out)]),
                   'rotation': linear([(0, [0, 0, 0]), (1.0, spin)]),
                   'scale': smooth([(0, [0.2, 0.2, 0.2]), (0.12, [1.1, 1.1, 1.1]), (0.7, [1, 1, 1]), (1.0, [0, 0, 0])])}
    write('queen_hourglass_shards', geo('queen_hourglass_shards', 256, 128, bones), t, {'shatter': clip(1.0, anim, hold=True)})


def _halo(name, stone, rune, glow_col):
    """A gravity halo, 6 blocks across at size 1: an outer ring of sixteen carved stones and an inner ring of ten, turning against each other,
    their upper faces cut with lit runes. `rise` lifts it out of the ground; `turn` (loop)."""
    t = Pack(256, 128)

    def carved(f, x, y, w, h, seed=0):
        if f == 'up' and (x * 3 + y * 5) % 7 == 0:
            return rune + (255,)
        return shade(stone, FACE_LIGHT[f] * (0.85 if x in (0, w - 1) or y in (0, h - 1) else 1))
    gl = lambda f, x, y, w, h: glow_col + (255,) if f == 'up' and (x * 3 + y * 5) % 7 == 0 else None
    bones = [bone('root', [])]
    anims_rise, anims_turn = {}, {}
    for k, (r, n, hgt) in enumerate(((48, 16, 3), (30, 10, 2))):
        cubes = []
        for i in range(n):
            a = 2 * math.pi * i / n
            chord = 2 * math.pi * r / n - 1
            cx, cz = math.sin(a) * r, math.cos(a) * r
            cubes.append(t.put([cx - chord / 2, 0, cz - 3], [chord, hgt, 6], carved, glow=gl, rot=[0, math.degrees(a), 0], pivot=[cx, 0, cz]))
        nm = 'ring%d' % k
        bones.append(bone(nm, cubes, 'root'))
        anims_turn[nm] = {'rotation': linear([(0, [0, 0, 0]), (4.0, [0, 360 * (1 if k == 0 else -2), 0])])}
        anims_rise[nm] = {'position': smooth([(0, [0, -8, 0]), (0.35 + 0.1 * k, [0, 1.5, 0]), (0.6, [0, 0, 0])]),
                          'scale': smooth([(0, [0.6, 1, 0.6]), (0.4, [1.04, 1, 1.04]), (0.6, [1, 1, 1])])}
    write(name, geo(name, 256, 128, bones), t, {'rise': clip(0.6, anims_rise, hold=True), 'turn': clip(4.0, anims_turn, loop=True)})


def queen_rings():
    """`queen_ring_heavy` (dark basalt, violet runes: no jumping, fliers drop) and `queen_ring_light` (pale marble, white runes: lifted)."""
    _halo('queen_ring_heavy', (52, 44, 66), (200, 120, 255), (190, 110, 255))
    _halo('queen_ring_light', (214, 210, 226), (230, 250, 255), (210, 240, 255))


def queen_lens():
    """`queen_lens`: a knot of bent gravity, about 2.5 blocks: a black-violet core (stepped to read round) inside three thin glowing rings on three
    tilts, each turning on its own axis (`spin`, loop); `collapse` crushes it to a point."""
    t = Pack(256, 128)
    core = lambda f, x, y, w, h: shade((24, 12, 40), FACE_LIGHT[f] * (1.3 if (x + y) % 6 == 0 else 1))
    ring = lambda f, x, y, w, h: (210, 170, 255, 255)
    cubes = [t.put([-8, -6, -8], [16, 12, 16], core), t.put([-6, -8, -6], [12, 16, 12], core), t.put([-7, -7, -7], [14, 14, 14], core, inflate=0.2)]
    bones = [bone('root', []), bone('core', cubes, 'root')]
    spin = {}
    for k, tilt in enumerate(((0, 0, 0), (60, 0, 0), (0, 0, 60))):
        cs = []
        r, n = 18 + k * 3, 14
        for i in range(n):
            a = 2 * math.pi * i / n
            cx, cz = math.sin(a) * r, math.cos(a) * r
            cs.append(t.put([cx - 4.5, -0.5, cz - 0.5], [9, 1, 1], lambda f, x, y, w, h: (0, 0, 0, 0), glow=ring, rot=[0, math.degrees(a), 0], pivot=[cx, 0, cz]))
        nm = 'r%d' % k
        b = bone(nm, cs, 'root')
        b['rotation'] = list(tilt)
        bones.append(b)
        spin[nm] = {'rotation': linear([(0, list(tilt)), (2.0, [tilt[0], 360 * (1 if k % 2 else -1), tilt[2]])])}
    spin['core'] = {'scale': sampled(lambda u: [1 + 0.07 * math.sin(u * 6.28 * 2)] * 3, 2.0, 0.25)}
    collapse = {'core': {'scale': smooth([(0, [1, 1, 1]), (0.2, [1.3, 1.3, 1.3]), (0.45, [0.05, 0.05, 0.05])])}}
    for k in range(3):
        collapse['r%d' % k] = {'scale': smooth([(0, [1, 1, 1]), (0.45, [0.05, 0.05, 0.05])])}
    write('queen_lens', geo('queen_lens', 256, 128, bones), t, {'spin': clip(2.0, spin, loop=True), 'collapse': clip(0.45, collapse, hold=True)})


# ------------------------------------------------------------------------------------------------ the Nightmare

NIGHTMARE_TEX = os.path.join(RES, 'textures', 'antarchy', 'entity', 'nightmare', 'nightmare.png')


def nightmare_cocoon():
    """`nightmare_cocoon`: the Eclipse. Its wing membranes (cut from its own texture, the purple skin with the dark rings) as twelve panels on
    the wing's finger bones, standing in a ring round the target and curling in over it; two of its red eyes in the dark inside. `close` folds the
    panels up from the ground and in (0.7 s, held); `open` peels them back out and down."""
    src = Image.open(NIGHTMARE_TEX).convert('RGBA')
    mem = src.crop((124, 0, 176, 44))          # the membrane's top face (L_Wing2's 52 x 44 sheet)
    rib = src.crop((7, 168, 50, 172))          # the finger bone's side (L_Wing2's 43 x 4 strut)
    mp, rp = mem.load(), rib.load()

    def membrane(seed):
        def paint(f, x, y, w, h):
            c = mp[(x + seed * 13) % mem.size[0], (y + seed * 7) % mem.size[1]]
            if c[3] == 0:
                c = mp[(x * 3 + 5) % mem.size[0], 20]
            k = FACE_LIGHT[f] * (0.82 if f in ('north',) else 1.0)        # the inside face (toward the target) darker
            return shade(c, k)
        return paint

    def bonepaint(f, x, y, w, h):
        c = rp[(y * 5 + x) % rib.size[0], (x + y) % rib.size[1]]
        return shade(c if c[3] else (40, 34, 80, 255), FACE_LIGHT[f])

    t = Pack(256, 256)
    bones = [bone('root', [])]
    close, opening = {}, {}
    n, r, w, h1, h2 = 12, 36, 19, 34, 30
    for i in range(n):
        a = 2 * math.pi * i / n
        cx, cz = math.sin(a) * r, math.cos(a) * r
        lo = t.put([cx - w / 2, 0, cz - 0.5], [w, h1, 1], membrane(i))
        st = t.put([cx + w / 2 - 1, 0, cz - 1], [2, h1 + 2, 2], bonepaint)
        bones.append({'name': 'p%d' % i, 'parent': 'root', 'pivot': [cx, 0, cz], 'rotation': [0, math.degrees(a), 0], 'cubes': [lo, st]})
        hh = h2 + (i * 7) % 9 - 4                     # ragged: no two tips the same
        up = t.put([cx - (w - 3) / 2, h1, cz - 0.5], [w - 3, hh, 1], membrane(i + 5))
        st2 = t.put([cx + (w - 3) / 2 - 1, h1, cz - 1], [2, hh + 3, 2], bonepaint)
        bones.append({'name': 'u%d' % i, 'parent': 'p%d' % i, 'pivot': [cx, h1, cz], 'cubes': [up, st2]})
        d = 0.025 * ((i * 5) % n)
        close['p%d' % i] = {'rotation': smooth([(0, [-100, 0, 0]), (0.18 + d, [-100, 0, 0]), (0.5 + d * 0.5, [14, 0, 0]), (0.7, [8, 0, 0])])}
        tip = 54 + (i * 5) % 14
        close['u%d' % i] = {'rotation': smooth([(0, [0, 0, 0]), (0.35 + d, [10, 0, 0]), (0.62, [tip + 6, 0, 3]), (0.7, [tip, 0, (i % 3 - 1) * 4])])}
        opening['p%d' % i] = {'rotation': smooth([(0, [8, 0, 0]), (0.15, [14, 0, 0]), (0.5, [-96, 0, 0])])}
        opening['u%d' % i] = {'rotation': smooth([(0, [60, 0, 0]), (0.3, [20, 0, 0]), (0.5, [0, 0, 0])])}
    red = lambda f, x, y, w_, h_: (255, 40, 40, 255)
    eyes = [t.put([-5, 34, -6], [3, 2, 1], lambda f, x, y, w_, h_: (120, 10, 16, 255), glow=red),
            t.put([2, 34, -6], [3, 2, 1], lambda f, x, y, w_, h_: (120, 10, 16, 255), glow=red)]
    bones.append({'name': 'eyes', 'parent': 'root', 'pivot': [0, 35, -6], 'cubes': eyes})
    close['eyes'] = {'scale': smooth([(0, [0, 0, 0]), (0.55, [0, 0, 0]), (0.7, [1.4, 0.2, 1]), (0.8, [1, 1, 1])])}
    opening['eyes'] = {'scale': smooth([(0, [1, 1, 1]), (0.1, [0, 0, 0])])}
    write('nightmare_cocoon', geo('nightmare_cocoon', 256, 256, bones), t,
          {'close': clip(0.8, close, hold=True), 'open': clip(0.5, opening, hold=True)})


# ------------------------------------------------------------------------------------------------ the Basilisk

BASILISK_TEX = os.path.join(RES, 'textures', 'antarchy', 'entity', 'basilisk.png')


def basilisk_shed():
    """`basilisk_shed`: the skin it sheds: its own model and idle pose, its texture bleached to the dry grey-ivory of a cast skin, the scale
    pattern kept as darker seams (drawn translucent). Plays its idle frozen (`still`), then `slump`: the empty skin sags flat."""
    g = json.load(open(os.path.join(RES, 'geo', 'antarchy', 'basilisk.geo.json')))
    a = json.load(open(os.path.join(RES, 'animations', 'antarchy', 'basilisk.animation.json')))
    src = Image.open(BASILISK_TEX).convert('RGBA')
    out = Image.new('RGBA', src.size)
    px, po = src.load(), out.load()
    for y in range(src.size[1]):
        for x in range(src.size[0]):
            r, gg, b, al = px[x, y]
            if al == 0:
                continue
            lum = (r * 0.3 + gg * 0.59 + b * 0.11) / 255
            v = int(150 + 95 * lum)
            po[x, y] = (v, int(v * 0.97), int(v * 0.86), 170 if lum > 0.25 else 120)
    idle = a['animations']['idle']
    still = {'animation_length': 0.05, 'loop': 'hold_on_last_frame', 'bones': {}}
    for b, ch in idle['bones'].items():
        still['bones'][b] = {}
        for c, v in ch.items():
            k = sorted(v, key=float)[0] if isinstance(v, dict) and 'vector' not in v else None
            val = v[k] if k else v
            vec = val if isinstance(val, list) else (val.get('post', val).get('vector') if isinstance(val, dict) else val)
            still['bones'][b][c] = {'0': {'post': {'vector': vec}}}
    slump = json.loads(json.dumps(still))
    slump['animation_length'] = 1.5
    slump['bones'].setdefault('Basilisk', {})['scale'] = smooth([(0, [1, 1, 1]), (1.5, [1.08, 0.25, 1.04])])
    for b in ('neck_1', 'neck_2', 'neck_3'):
        slump['bones'].setdefault(b, {})['rotation'] = smooth([(0, [0, 0, 0]), (1.2, [28, 0, 0])])
    d = os.path.join(RES, 'geo', 'antarchy', 'prop')
    json.dump(g, open(os.path.join(d, 'basilisk_shed.geo.json'), 'w'))
    d = os.path.join(RES, 'animations', 'antarchy', 'prop')
    json.dump({'format_version': '1.8.0', 'animations': {'still': still, 'slump': slump}}, open(os.path.join(d, 'basilisk_shed.animation.json'), 'w'))
    out.save(os.path.join(RES, 'textures', 'antarchy', 'prop', 'basilisk_shed.png'))


def basilisk_glare():
    """`basilisk_glare`: the gaze made visible: from the eyes, a cone of eight thin rings of sickly yellow-green light widening and fading
    toward the target, a hot core of two slit pupils at the mouth of the cone. Drawn translucent and full bright; +z toward the target.
    `charge` grows the cone out along its length while the rings turn; `flash` swells and drops it (the gaze lands)."""
    t = Pack(256, 128)
    bones = [bone('root', [])]
    charge, flash = {}, {}
    for i in range(8):
        r = 2 + i * 2.2
        z = 4 + i * 9
        a = int(230 - i * 22)
        col = (int(200 - i * 8), 255, int(90 + i * 10), 255)
        glow_col = (210, 255, 120, max(40, a))
        cubes = []
        for k in range(8):
            ang = 2 * math.pi * k / 8
            w = 2 * r * math.tan(math.pi / 8) + 0.6
            cx, cy = math.sin(ang) * r, math.cos(ang) * r
            cubes.append(t.put([cx - w / 2, cy - 0.3, z], [w, 0.6, 0.6], lambda f, x, y, w_, h_, c=col: shade(c, 1.0), glow=lambda f, x, y, w_, h_, g=glow_col: g,
                               rot=[0, 0, math.degrees(ang)], pivot=[cx, cy, z]))
        name = 'ring%d' % i
        bones.append({'name': name, 'parent': 'root', 'pivot': [0, 0, z], 'cubes': cubes})
        d0 = 0.04 * i
        charge[name] = {'scale': smooth([(0, [0, 0, 0]), (d0, [0, 0, 0]), (d0 + 0.25, [1.1, 1.1, 1]), (d0 + 0.35, [1, 1, 1])]),
                        'rotation': linear([(0, [0, 0, 0]), (1.2, [0, 0, 180 * (1 if i % 2 else -1)])])}
        flash[name] = {'scale': smooth([(0, [1, 1, 1]), (0.08, [1.5, 1.5, 1]), (0.3, [0.05, 0.05, 1])])}
    pupil = lambda f, x, y, w_, h_: (255, 250, 150, 255)
    bones.append({'name': 'pupils', 'parent': 'root', 'pivot': [0, 0, 1],
                  'cubes': [t.put([-3.5, -1.5, 0], [1, 3, 1], pupil, glow=pupil), t.put([2.5, -1.5, 0], [1, 3, 1], pupil, glow=pupil)]})
    charge['pupils'] = {'scale': sampled(lambda u: [1, 1 + 0.4 * math.sin(u * 30), 1], 1.2, 0.05)}
    flash['pupils'] = {'scale': smooth([(0, [1, 1, 1]), (0.08, [2, 2.4, 1]), (0.3, [0, 0, 0])])}
    write('basilisk_glare', geo('basilisk_glare', 256, 128, bones), t, {'charge': clip(1.2, charge, loop=True), 'flash': clip(0.3, flash, hold=True)})


BASILISK = [basilisk_shed, basilisk_glare]


# ------------------------------------------------------------------------------------------------ the Emperor Scorpion

def scorpion_venom_pool():
    """`scorpion_venom_pool`: where its venom lands: an uneven puddle of thick yellow-green venom (overlapping flat lobes, a darker rim, a sheen),
    bubbles that swell and pop on it. `spread` splashes it out (0.35 s, held); `seethe` loops the bubbles; `dry` shrinks it away."""
    t = Pack(256, 256)
    rnd = random.Random(31)
    VEN = [(150, 190, 40), (170, 210, 50), (128, 168, 30)]
    bones = [bone('root', [])]
    lobes = []
    for i in range(7):
        a = 2 * math.pi * i / 7 + rnd.uniform(-0.3, 0.3)
        r = 0 if i == 0 else rnd.uniform(10, 16)
        w, d_ = rnd.randint(14, 22), rnd.randint(14, 22)
        cx, cz = math.sin(a) * r, math.cos(a) * r
        lobes.append(t.put([cx - w / 2, 0, cz - d_ / 2], [w, 0.5, d_], mottle(VEN, i + 3, edge=0.6),
                           glow=lambda f, x, y, w_, h_: (120, 160, 20, 90) if f == 'up' and (x + y) % 5 == 0 else None))
    bones.append({'name': 'puddle', 'parent': 'root', 'pivot': [0, 0, 0], 'cubes': lobes})
    spread = {'puddle': {'scale': smooth([(0, [0.1, 1, 0.1]), (0.2, [1.15, 1, 1.15]), (0.35, [1, 1, 1])])}}
    seethe, dry = {}, {'puddle': {'scale': smooth([(0, [1, 1, 1]), (1.0, [0.05, 1, 0.05])])}}
    for k in range(6):
        a = rnd.uniform(0, 2 * math.pi)
        r = rnd.uniform(2, 15)
        x, z = math.sin(a) * r, math.cos(a) * r
        sz = rnd.choice([2, 3, 3, 4])
        name = 'b%d' % k
        bones.append({'name': name, 'parent': 'root', 'pivot': [x, 0.5, z],
                      'cubes': [t.put([x - sz / 2, 0.5, z - sz / 2], [sz, sz * 0.8, sz], mottle([(190, 230, 70), (210, 240, 90)], k + 9, edge=0.9))]})
        ph = k * 0.23
        seethe[name] = {'scale': sampled(lambda u, ph=ph: [max(0.0, math.sin((u + ph) * math.pi / 0.7)) * 1.1] * 3, 1.4, 0.07),
                        'position': sampled(lambda u, ph=ph: [0, 0.6 * max(0.0, math.sin((u + ph) * math.pi / 0.7)), 0], 1.4, 0.07)}
        spread[name] = {'scale': smooth([(0, [0, 0, 0]), (0.35, [0, 0, 0])])}
        dry[name] = {'scale': smooth([(0, [1, 1, 1]), (0.3, [0, 0, 0])])}
    write('scorpion_venom_pool', geo('scorpion_venom_pool', 256, 256, bones), t,
          {'spread': clip(0.35, spread, hold=True), 'seethe': clip(1.4, seethe, loop=True), 'dry': clip(1.0, dry, hold=True)})


def scorpion_burrow_collar():
    """`scorpion_burrow_collar`: the ground over it as it goes under: a ridge of broken earth and sand (a central heave and twelve clods round it)
    that `trail`s (a rolling heave, looped, while it travels unseen), then `burst`s when it comes up (the clods thrown out and up) and `settle`s."""
    t = Pack(256, 128)
    rnd = random.Random(44)
    EARTH = [(122, 92, 60), (104, 78, 50), (140, 108, 72)]
    SAND = [(206, 186, 130), (190, 170, 116), (220, 200, 146)]
    bones = [bone('root', [])]
    heave = [t.put([-10, 0, -10], [20, 5, 20], mottle(EARTH, 2, edge=0.7)), t.put([-6, 4, -7], [12, 4, 14], mottle(SAND, 4, edge=0.75))]
    bones.append({'name': 'heave', 'parent': 'root', 'pivot': [0, 0, 0], 'cubes': heave})
    trail = {'heave': {'scale': sampled(lambda u: [1 + 0.12 * math.sin(u * 2 * math.pi / 0.6), 0.8 + 0.4 * abs(math.sin(u * 2 * math.pi / 0.6)), 1 + 0.12 * math.cos(u * 2 * math.pi / 0.6)], 1.2, 0.1)}}
    burst = {'heave': {'scale': smooth([(0, [1, 1, 1]), (0.12, [1.25, 1.3, 1.25]), (0.6, [1.3, 0.4, 1.3])])}}
    settle = {'heave': {'scale': smooth([(0, [1.3, 0.4, 1.3]), (0.8, [1.1, 0.05, 1.1])])}}
    for i in range(12):
        a = 2 * math.pi * i / 12 + rnd.uniform(-0.2, 0.2)
        r = rnd.uniform(9, 14)
        sz = rnd.randint(3, 6)
        x, z = math.sin(a) * r, math.cos(a) * r
        name = 'c%d' % i
        bones.append({'name': name, 'parent': 'root', 'pivot': [x, 0, z],
                      'cubes': [t.put([x - sz / 2, 0, z - sz / 2], [sz, sz, sz], mottle(SAND if i % 3 == 0 else EARTH, i + 11, edge=0.7),
                                      rot=[rnd.uniform(-20, 20), rnd.uniform(0, 90), rnd.uniform(-20, 20)], pivot=[x, sz / 2, z])]})
        out = rnd.uniform(10, 18)
        up = rnd.uniform(14, 26)
        dx, dz = math.sin(a) * out, math.cos(a) * out
        ph = i * 0.1
        trail[name] = {'position': sampled(lambda u, ph=ph: [0, 1.5 * max(0.0, math.sin((u + ph) * 2 * math.pi / 0.6)), 0], 1.2, 0.1)}
        burst[name] = {'position': sampled(lambda u, dx=dx, dz=dz, up=up: [dx * min(1, u / 0.6), up * 4 * (u / 0.6) * (1 - u / 0.6) if u < 0.6 else 0, dz * min(1, u / 0.6)], 0.6, 0.05),
                       'rotation': linear([(0, [0, 0, 0]), (0.6, [rnd.uniform(-200, 200), rnd.uniform(-90, 90), rnd.uniform(-200, 200)])])}
        settle[name] = {'position': smooth([(0, [dx, 0, dz]), (0.8, [dx, -6, dz])])}
    write('scorpion_burrow_collar', geo('scorpion_burrow_collar', 256, 128, bones), t,
          {'trail': clip(1.2, trail, loop=True), 'burst': clip(0.6, burst, hold=True), 'settle': clip(0.8, settle, hold=True)})


SCORPION = [scorpion_venom_pool, scorpion_burrow_collar]


# ------------------------------------------------------------------------------------------------ the Hercules Beetle

def hercules_fracture():
    """`hercules_fracture`: the ground where it drops: the surface split in a star of ten long slabs, each heaved up along the crack (the
    inner end sunk, the outer end lifted), raw earth showing between. `burst` throws them up outward in a wave (0.5 s, held); `sink` lets them fall
    back flat into the ground."""
    t = Pack(256, 256)
    rnd = random.Random(57)
    TURF = [(84, 112, 54), (72, 98, 46), (96, 124, 60)]
    ROCK = [(112, 104, 94), (96, 88, 80), (126, 116, 104)]
    EARTH = [(92, 66, 44), (80, 58, 38)]
    bones = [bone('root', []), bone('pit', [t.put([-9, -1.5, -9], [18, 1, 18], mottle(EARTH, 3, edge=0.6))], 'root')]
    burst, sink = {}, {}
    for i in range(10):
        a = 2 * math.pi * i / 10 + rnd.uniform(-0.12, 0.12)
        L, w, h = rnd.randint(22, 34), rnd.randint(6, 9), rnd.randint(3, 5)

        def slab(f, x, y, fw, fh, i=i):
            if f == 'up':
                c = TURF[(x * 3 + y + i) % len(TURF)]
                return shade(c, FACE_LIGHT[f] * (0.8 if x in (0, fw - 1) else 1))
            return shade(ROCK[(x + y * 2 + i) % len(ROCK)], FACE_LIGHT[f] * (0.7 if y == fh - 1 else 1))
        r0 = 6
        cx, cz = math.sin(a) * r0, math.cos(a) * r0
        cube = t.put([-w / 2, -h, 0], [w, h, L], slab)
        name = 's%d' % i
        bones.append({'name': name, 'parent': 'root', 'pivot': [cx, 0, cz], 'rotation': [0, math.degrees(a), 0],
                      'cubes': [dict(cube, origin=[cx - w / 2, -h, cz])]})
        tilt = -rnd.uniform(24, 38)          # the outer end lifted
        d = 0.025 * i
        burst[name] = {'rotation': smooth([(0, [0, 0, 0]), (0.12 + d, [tilt * 1.3, 0, rnd.uniform(-6, 6)]), (0.3 + d, [tilt, 0, 0]), (0.5, [tilt, 0, 0])]),
                       'position': smooth([(0, [0, -5, 0]), (0.1 + d, [0, 2.5, 0]), (0.5, [0, 0.5, 0])])}
        sink[name] = {'rotation': smooth([(0, [tilt, 0, 0]), (0.8, [0, 0, 0])]), 'position': smooth([(0, [0, 0.5, 0]), (0.8, [0, -6, 0])])}
    sink['pit'] = {'scale': smooth([(0, [1, 1, 1]), (0.8, [0.1, 1, 0.1])])}
    write('hercules_fracture', geo('hercules_fracture', 256, 256, bones), t, {'burst': clip(0.5, burst, hold=True), 'sink': clip(0.8, sink, hold=True)})


def hercules_gale():
    """`hercules_gale`: the wind off its wings, made solid: a widening wedge of long pale streaks (curved, overlapping) racing out along +z, with
    torn leaves and grit carried in it. `blow` loops the streaks forward (each one slides out and fades back in at the root) and tumbles the debris."""
    t = Pack(512, 256)
    rnd = random.Random(61)
    bones = [bone('root', [])]
    blow = {}
    pale = lambda f, x, y, w_, h_: (232, 240, 236, 255)
    for i in range(14):
        ang = rnd.uniform(-0.45, 0.45)
        y = rnd.uniform(2, 26)
        L = rnd.uniform(26, 44)
        name = 'w%d' % i
        x0 = math.sin(ang) * 6
        cube = t.put([x0 - 0.9, y, 4], [1.8, 0.6, L], pale, glow=lambda f, x, yy, w_, h_: (200, 220, 215, 110))
        bones.append({'name': name, 'parent': 'root', 'pivot': [x0, y, 4], 'rotation': [rnd.uniform(-6, 6), math.degrees(ang), 0], 'cubes': [cube]})
        ph = rnd.uniform(0, 0.4)
        blow[name] = {'position': sampled(lambda u, ph=ph: [0, 0, ((u + ph) % 0.4) / 0.4 * 40], 0.8, 0.05, spline=False),
                      'scale': sampled(lambda u, ph=ph: [1, 1, 0.65 + 0.5 * math.sin(math.pi * ((u + ph) % 0.4) / 0.4)], 0.8, 0.05, spline=False)}
    LEAF = [(70, 120, 40), (96, 140, 52), (140, 120, 50)]
    for i in range(10):
        name = 'd%d' % i
        sz = rnd.choice([1.5, 2, 2.5])
        x, y = rnd.uniform(-10, 10), rnd.uniform(3, 22)
        col = LEAF[i % 3] if i < 7 else (110, 98, 84)
        bones.append({'name': name, 'parent': 'root', 'pivot': [x, y, 6],
                      'cubes': [t.put([x - sz / 2, y - sz / 2, 6 - sz / 2], [sz, 0.5 if i < 7 else sz, sz], lambda f, xx, yy, w_, h_, c=col: shade(c, FACE_LIGHT[f]))]})
        ph = rnd.uniform(0, 0.6)
        spread = rnd.uniform(-0.6, 0.6)
        blow[name] = {'position': sampled(lambda u, ph=ph, sp=spread: [sp * 30 * ((u + ph) % 0.6) / 0.6, 4 * math.sin(u * 9 + ph * 5), 50 * ((u + ph) % 0.6) / 0.6], 1.2, 0.05, spline=False),
                      'rotation': linear([(0, [0, 0, 0]), (1.2, [rnd.choice([-1, 1]) * 720, rnd.uniform(-360, 360), rnd.choice([-1, 1]) * 540])])}
    write('hercules_gale', geo('hercules_gale', 512, 256, bones), t, {'blow': clip(1.2, blow, loop=True)})


HERCULES = [hercules_fracture, hercules_gale]


# ------------------------------------------------------------------------------------------------ the Stratoshark

def stratoshark_halo():
    """`stratoshark_halo`: its halo thrown: the gold ring over its head grown to a blade a block and a half across, an octagon of gilt plates
    with a cutting edge of pale light outside and eight short teeth. `spin` turns it flat and fast (it flies as a disc)."""
    t = Pack(128, 128)
    GOLD = [(236, 190, 60), (220, 170, 44), (250, 210, 90)]
    edge_glow = lambda f, x, y, w_, h_: (255, 244, 190, 200)
    cubes = []
    r = 9
    for k in range(8):
        a = 2 * math.pi * k / 8
        w = 2 * r * math.tan(math.pi / 8) + 0.8
        cx, cz = math.sin(a) * r, math.cos(a) * r
        cubes.append(t.put([cx - w / 2, -0.75, cz - 1.25], [w, 1.5, 2.5], mottle(GOLD, k + 2, edge=0.75), rot=[0, math.degrees(a), 0], pivot=[cx, 0, cz]))
        ex, ez = math.sin(a) * (r + 1.8), math.cos(a) * (r + 1.8)
        cubes.append(t.put([ex - w / 2, -0.25, ez - 0.35], [w, 0.5, 0.7], lambda f, x, y, w_, h_: (255, 240, 180, 255), glow=edge_glow,
                           rot=[0, math.degrees(a), 0], pivot=[ex, 0, ez]))
        ta = a + math.pi / 8
        tx, tz = math.sin(ta) * (r + 2.6), math.cos(ta) * (r + 2.6)
        cubes.append(t.put([tx - 0.6, -0.4, tz - 1.5], [1.2, 0.8, 3], mottle(GOLD, k + 20, edge=0.8), rot=[0, math.degrees(ta), 0], pivot=[tx, 0, tz]))
    bones = [bone('root', []), {'name': 'ring', 'parent': 'root', 'pivot': [0, 0, 0], 'cubes': cubes}]
    spin = {'ring': {'rotation': linear([(0, [0, 0, 0]), (0.4, [0, -360, 0])])}}
    write('stratoshark_halo', geo('stratoshark_halo', 128, 128, bones), t, {'spin': clip(0.4, spin, loop=True)})


def stratoshark_funnel():
    """`stratoshark_funnel`: the sharknado's body: a funnel of nine stacked rings of torn grey-blue cloud and spray, narrow at the ground and
    widening upward to six blocks, each ring turning at its own speed and leaning with the one under it, rain and grit caught in it. `whirl` loops."""
    t = Pack(512, 512)
    rnd = random.Random(73)
    CLOUD = [(176, 186, 196), (150, 162, 176), (196, 204, 212), (126, 140, 156)]

    def streaks(seed):
        rr = random.Random(seed)
        bands = [rr.random() for _ in range(64)]
        def paint(f, x, y, w_, h_):
            v = bands[y % 64] * 0.7 + 0.3 * bands[(y + x // 6) % 64]          # long horizontal streaks, a little broken along their length
            c = CLOUD[min(3, int(v * 4))]
            return shade(c, 0.9 + 0.2 * v)
        return paint
    bones = [bone('root', [])]
    whirl = {}
    parent = 'root'
    for i in range(9):
        y = i * 10
        r = 4 + i * 4.2
        segs = 10
        cubes = []
        for k in range(segs):
            if rnd.random() < 0.18:
                continue                          # torn: gaps in the wall
            a = 2 * math.pi * k / segs
            w = 2 * r * math.tan(math.pi / segs) + 1.5
            cx, cz = math.sin(a) * r, math.cos(a) * r
            h = rnd.uniform(6, 10)
            cubes.append(t.put([cx - w / 2, y, cz - 1], [w, h, 2], streaks(i * 11 + k), rot=[rnd.uniform(-8, 8), math.degrees(a), 0], pivot=[cx, y, cz]))
        name = 'r%d' % i
        bones.append({'name': name, 'parent': 'root', 'pivot': [0, y, 0], 'cubes': cubes})
        period = 0.5 + i * 0.12
        lean = 2 + i * 0.6
        whirl[name] = {'rotation': linear([(0, [0, 0, 0]), (period, [0, 360 if i % 2 == 0 else 360, 0])]),
                       'position': sampled(lambda u, i=i, lean=lean: [lean * math.sin(u * 6.28 / 1.5 + i * 0.4), 0, lean * math.cos(u * 6.28 / 1.5 + i * 0.4)], 1.5, 0.1)}
    # every ring loops at its own speed: one clip as long as all of them line up is too long, so each loops over the clip's own length
    for name, ch in whirl.items():
        k = list(ch['rotation'].keys())
        period = float(k[-1])
        n = max(1, round(3.0 / period))
        ch['rotation'] = linear([(0, [0, 0, 0]), (3.0, [0, -360 * n, 0])])
    for name in list(whirl):
        whirl[name]['position'] = sampled(lambda u, i=int(name[1:]): [(2 + i * 0.6) * math.sin(u * 6.28 / 1.5 + i * 0.4), 0, (2 + i * 0.6) * math.cos(u * 6.28 / 1.5 + i * 0.4)], 3.0, 0.1)
    write('stratoshark_funnel', geo('stratoshark_funnel', 512, 512, bones), t, {'whirl': clip(3.0, whirl, loop=True)})


STRATOSHARK = [stratoshark_halo, stratoshark_funnel]


# ------------------------------------------------------------------------------------------------ the Mantis

def mantis_bloom():
    """`mantis_bloom`: its threat display: the orchid it is, opened at once: ten broad petals in a fan round it, white flushing to orchid pink
    at the edges with the mantis's green at the base, each with a dark eyespot ringed in yellow. `open` snaps the petals up and out (0.25 s) and
    holds them trembling; `fold` drops them. +z is toward what it threatens (the petals face it)."""
    t = Pack(256, 256)
    bones = [bone('root', [])]
    opening, fold = {}, {}

    def petal(f, x, y, w, h):
        v = y / max(1, h - 1)                         # 0 at the tip, 1 at the base
        u = abs(x - (w - 1) / 2) / max(1, (w - 1) / 2)
        if f in ('north', 'south'):
            cx, cy = (w - 1) / 2, h * 0.38
            r = math.hypot(x - cx, (y - cy) * 1.1)
            if r < 2.2:
                return (30, 20, 34, 255) if r < 1.4 else (250, 220, 60, 255)
            if r < 3.0:
                return (60, 36, 70, 255)
        if v > 0.82:
            c = (110, 190, 90)
        else:
            k = max(u, 1 - v * 1.25)
            c = (int(250 - 20 * k), int(240 - 110 * k), int(245 - 60 * k))
        return shade(c, FACE_LIGHT[f])
    for i in range(10):
        a = math.radians(-95 + i * 21)              # a fan from one side over the top to the other
        name = 'p%d' % i
        w, h = 9, 18 + (i % 3) * 3
        cube = t.put([-w / 2, 0, 0], [w, h, 1], petal)
        bones.append({'name': name, 'parent': 'root', 'pivot': [0, 22, 0], 'rotation': [0, 0, math.degrees(a)],
                      'cubes': [dict(cube, origin=[-w / 2, 22 + 6, 0])]})
        d = 0.015 * abs(i - 4.5)
        opening[name] = {'scale': smooth([(0, [0.2, 0.1, 1]), (0.18 + d, [1.15, 1.15, 1]), (0.3 + d, [1, 1, 1])]),
                         'rotation': sampled(lambda u, i=i: [0, 0, (1.5 * math.sin(u * 40 + i)) if u > 0.3 else 0], 1.2, 0.05)}
        fold[name] = {'scale': smooth([(0, [1, 1, 1]), (0.3, [0.2, 0.1, 1])])}
    write('mantis_bloom', geo('mantis_bloom', 256, 256, bones), t, {'open': clip(1.2, opening, hold=True), 'fold': clip(0.3, fold, hold=True)})


MANTIS = [mantis_bloom]


# ------------------------------------------------------------------------------------------------ the Manticore

def manticore_quill():
    """`manticore_quill`: one of the spines its tail throws: a long black barb, red at the root like the tail it came from, a pale point and two
    small barbs near the tip. Points along +z. `wobble` shivers it (stuck in a block); `stuck` holds."""
    t = Pack(64, 64)
    shaft = lambda f, x, y, w, h: shade((40, 30, 40) if y < h * 0.7 else (150, 60, 60), FACE_LIGHT[f])
    tip = lambda f, x, y, w, h: shade((230, 220, 200), FACE_LIGHT[f])
    cubes = [t.put([-0.5, -0.5, -10], [1, 1, 16], shaft), t.put([-0.35, -0.35, 6], [0.7, 0.7, 3], tip),
             t.put([-1.5, -0.25, 3], [1, 0.5, 2], shaft, rot=[0, -30, 0], pivot=[0, 0, 4]), t.put([0.5, -0.25, 3], [1, 0.5, 2], shaft, rot=[0, 30, 0], pivot=[0, 0, 4])]
    bones = [bone('root', []), {'name': 'q', 'parent': 'root', 'pivot': [0, 0, -10], 'cubes': cubes}]
    write('manticore_quill', geo('manticore_quill', 64, 64, bones), t,
          {'wobble': clip(0.4, {'q': {'rotation': sampled(lambda u: [6 * math.exp(-u * 8) * math.sin(u * 60), 0, 0], 0.4, 0.02)}}, hold=True),
           'stuck': clip(0.05, {'q': {'rotation': smooth([(0, [0, 0, 0])])}}, hold=True)})


MANTICORE = [manticore_quill]


# ------------------------------------------------------------------------------------------------ the Spit Bug

GOO = [(150, 220, 70), (120, 196, 50), (176, 236, 96), (100, 170, 40)]


def spit_glob():
    """`spit_glob`: a gob of its spit in flight: a lumpy green blob (a core and five lobes, a paler sheen on top) with a tail of two drips.
    `wobble` loops it (it squashes and stretches as it flies)."""
    t = Pack(128, 64)
    cubes = [t.put([-2.5, -2.5, -2.5], [5, 5, 5], mottle(GOO, 1, edge=0.85), glow=lambda f, x, y, w, h: (120, 200, 60, 70) if f == 'up' else None)]
    for i, (x, y, z, sz) in enumerate(((-2.5, 0, 0, 3), (2.5, 0.5, 0, 3), (0, 2.5, 0.5, 3), (0, -2, -1, 3), (0.5, 0, 2.5, 3))):
        cubes.append(t.put([x - sz / 2, y - sz / 2, z - sz / 2], [sz, sz, sz], mottle(GOO, i + 5, edge=0.9)))
    drips = [t.put([-0.5, -1, -5.5], [1, 1, 2], mottle(GOO, 11)), t.put([0.5, -0.5, -7.5], [0.8, 0.8, 1.5], mottle(GOO, 12))]
    bones = [bone('root', []), {'name': 'blob', 'parent': 'root', 'pivot': [0, 0, 0], 'cubes': cubes},
             {'name': 'drips', 'parent': 'root', 'pivot': [0, 0, -4], 'cubes': drips}]
    wob = {'blob': {'scale': sampled(lambda u: [1 + 0.15 * math.sin(u * 25), 1 - 0.12 * math.sin(u * 25), 1 + 0.1 * math.cos(u * 25)], 0.5, 0.05)},
           'drips': {'rotation': sampled(lambda u: [10 * math.sin(u * 20), 0, 0], 0.5, 0.05)}}
    write('spit_glob', geo('spit_glob', 128, 64, bones), t, {'wobble': clip(0.5, wob, loop=True)})


def spit_puddle():
    """`spit_puddle`: where it lands: a sticky green splat (an uneven puddle of thick goo, raised lumps, strings of slime standing up from it
    that sag). `splat` throws it out (0.25 s, held); `ooze` sags the strings in a loop; `dry` shrinks it."""
    t = Pack(256, 128)
    rnd = random.Random(91)
    bones = [bone('root', [])]
    lobes = []
    for i in range(6):
        a = 2 * math.pi * i / 6 + rnd.uniform(-0.3, 0.3)
        r = 0 if i == 0 else rnd.uniform(6, 11)
        w, d_ = rnd.randint(9, 15), rnd.randint(9, 15)
        cx, cz = math.sin(a) * r, math.cos(a) * r
        lobes.append(t.put([cx - w / 2, 0, cz - d_ / 2], [w, 0.6, d_], mottle(GOO, i + 21, edge=0.7)))
        if i % 2 == 0:
            lobes.append(t.put([cx - 2, 0.6, cz - 2], [4, 1.5, 4], mottle(GOO, i + 31, edge=0.85)))
    bones.append({'name': 'goo', 'parent': 'root', 'pivot': [0, 0, 0], 'cubes': lobes})
    splat = {'goo': {'scale': smooth([(0, [0.2, 2.0, 0.2]), (0.12, [1.25, 0.6, 1.25]), (0.25, [1, 1, 1])])}}
    ooze, dry = {}, {'goo': {'scale': smooth([(0, [1, 1, 1]), (1.0, [0.1, 0.5, 0.1])])}}
    for k in range(5):
        a = rnd.uniform(0, 2 * math.pi)
        r = rnd.uniform(2, 9)
        x, z = math.sin(a) * r, math.cos(a) * r
        h = rnd.uniform(4, 8)
        name = 's%d' % k
        bones.append({'name': name, 'parent': 'root', 'pivot': [x, 0.6, z], 'cubes': [t.put([x - 0.4, 0.6, z - 0.4], [0.8, h, 0.8], mottle(GOO, k + 41, edge=0.9))]})
        ph = k * 0.3
        ooze[name] = {'scale': sampled(lambda u, ph=ph: [1, 0.55 + 0.45 * abs(math.cos((u + ph) * 2.2)), 1], 1.5, 0.1),
                      'rotation': sampled(lambda u, ph=ph: [8 * math.sin((u + ph) * 3), 0, 8 * math.cos((u + ph) * 2.5)], 1.5, 0.1)}
        splat[name] = {'scale': smooth([(0, [1, 0, 1]), (0.15, [1, 0, 1]), (0.25, [1, 1, 1])])}
        dry[name] = {'scale': smooth([(0, [1, 1, 1]), (0.3, [1, 0, 1])])}
    write('spit_puddle', geo('spit_puddle', 256, 128, bones), t,
          {'splat': clip(0.25, splat, hold=True), 'ooze': clip(1.5, ooze, loop=True), 'dry': clip(1.0, dry, hold=True)})


SPITBUG = [spit_glob, spit_puddle]


NIGHTMARE = [nightmare_cocoon]


QUEEN = [queen_echo, queen_hourglass_shards, queen_rings, queen_lens]

KRAKEN = [kraken_tentacle, kraken_rupture, kraken_arc, kraken_ink, kraken_ink_glob, kraken_maelstrom]

if __name__ == '__main__':
    which = sys.argv[1] if len(sys.argv) > 1 else 'all'
    for group, fs in (('kraken', KRAKEN), ('king', KING), ('queen', QUEEN), ('nightmare', NIGHTMARE), ('basilisk', BASILISK), ('scorpion', SCORPION), ('hercules', HERCULES), ('stratoshark', STRATOSHARK), ('mantis', MANTIS), ('manticore', MANTICORE), ('spitbug', SPITBUG)):
        for f in fs:
            if which in ('all', group):
                f()
                print('wrote', f.__name__)
