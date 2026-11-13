#!/usr/bin/env python3
"""The King's attack props (docs/ANTARCHY_OVERHAUL.md, docs/GEMFED_OVERHAUL.md), written by tools/gen_antarchy_fx.py king. Every face is hand
painted (tools/handpaint.py: light, strokes, wear, smooth many-tone ramps) and every piece is built of many cubes; no flat fills.
Models: 16 px to the block, front +z, up +y. Clip names are the ones the code plays (KingBrain, KingKit).
"""
import math
import random

from gen_kotm_props import Pack, bone, geo
from handpaint import Brush, ramp, GOLD, FIRE, ROCK, EMBER, ICE, STEAM, LIGHTNING

GEM = [(0, '#1a0a2e'), (0.35, '#4b1f7a'), (0.65, '#8f4fd0'), (0.88, '#d6a8ff'), (1, '#fbf0ff')]
SCORCH = [(0, '#120d0b'), (0.4, '#2c211c'), (0.75, '#4d3a2e'), (1, '#6e5644')]


def _write():
    import gen_antarchy_fx
    return gen_antarchy_fx.write, gen_antarchy_fx.clip, gen_antarchy_fx.smooth, gen_antarchy_fx.linear, gen_antarchy_fx.sampled


def tongue(t, name, parent, x, z, levels, w0, h0, lean, sway, seed, hot=0.0, fade_top=True):
    """A flame tongue: {levels} cubes stacked and tapering, each leaning a little further forward and sideways, painted hot at the root and
    cooling up the stack (one continuous ramp across the cubes), the top one fading out raggedly. Returns its bone."""
    tones = ramp(FIRE, 18)
    cubes = []
    y = 0.0
    for k in range(levels):
        f = 1 - k / levels
        w = max(1.5, w0 * f ** 0.8)
        h = max(2.5, h0 * (0.85 + 0.15 * f))
        lo = 1 - (k + 1) / levels * (0.8 - hot * 0.3)
        hi = 1 - k / levels * (0.8 - hot * 0.3)
        top = k == levels - 1
        b = Brush(tones, seed * 31 + k, flow='down', heat=(min(1, lo + hot * 0.3), min(1, hi + hot * 0.3)), strokes=0.8, edge=0.25, grain=0.3,
                  fade=(0.35, 1.0) if (top and fade_top) else None, wear=0)
        ox = x + math.sin(k * 0.9 + seed) * sway * k
        oz = z + lean * k
        cubes.append(t.put([ox - w / 2, y, oz - w / 2], [w, h, w], b, glow=b.glow_all(), rot=[-6 * k, 12 * math.sin(seed + k), 4 * math.sin(seed * 2 + k)],
                           pivot=[ox, y, oz]))
        y += h * 0.82
    return bone(name, cubes, parent, (x, 0, z))


# --------------------------------------------------------------------------------------------- lanes and geyser (the first overhaul's)

def king_cinder_lane():
    """`king_cinder_lane`: 3 blocks of ground the fire head scorched: the earth broken into tilted charred plates, ember seams glowing between
    them, heaps of coals smouldering. `lay` spreads it forward from its back edge; `smoulder` (loop) breathes the coals."""
    write, clip, smooth, linear, sampled = _write()
    t = Pack(512, 256)
    rnd = random.Random(41)
    plate = Brush(ramp(SCORCH, 10), 41, flow='any', cracks=2, wear=0.02)
    seam = Brush(ramp(EMBER, 12), 42, flow='across', heat=(0.6, 1.0), strokes=0.6)
    coal = Brush(ramp(EMBER, 12), 43, flow='any', heat=(0.35, 0.95), strokes=0.7)
    bones = [bone('root', [])]
    slabs = []
    for i in range(6):
        x0 = -13 + (i % 2) * 13 + rnd.uniform(-1, 1)
        z0 = (i // 2) * 16 + rnd.uniform(-1, 1)
        w, d = rnd.uniform(11, 13), rnd.uniform(13, 15)
        slabs.append(t.put([x0, -1.8, z0], [w, 1.8, d], plate, rot=[rnd.uniform(-5, 5), rnd.uniform(-8, 8), rnd.uniform(-5, 5)], pivot=[x0 + w / 2, -1, z0 + d / 2]))
    for i in range(5):
        slabs.append(t.put([-14 + i * 6 + rnd.uniform(-1, 1), -1.2, rnd.uniform(2, 40)], [rnd.uniform(4, 7), 0.8, 1.2], seam, glow=seam.glow_all(),
                           rot=[0, rnd.uniform(-50, 50), 0]))
    bones.append(bone('slab', slabs, 'root'))
    anim_s = {}
    for i in range(7):
        x, z = rnd.uniform(-10, 10), rnd.uniform(4, 44)
        n = 'c%d' % i
        cubes = []
        for k in range(rnd.randint(3, 5)):
            s = rnd.uniform(1.5, 3.2)
            cubes.append(t.put([x + rnd.uniform(-2, 2) - s / 2, rnd.uniform(0, 1.5), z + rnd.uniform(-2, 2) - s / 2], [s, s * 0.8, s], coal, glow=coal.glow_above(0.55),
                               rot=[rnd.uniform(-30, 30), rnd.uniform(0, 90), rnd.uniform(-30, 30)]))
        bones.append(bone(n, cubes, 'root', (x, 0, z)))
        ph = rnd.uniform(0, 6.28)
        anim_s[n] = {'scale': sampled(lambda u, ph=ph: [1 + 0.12 * math.sin(u * 6.28 / 1.2 + ph)] * 3, 1.2, 0.2)}
    lay = {'slab': {'scale': smooth([(0, [0.7, 1, 0.05]), (0.25, [1.03, 1, 1.04]), (0.4, [1, 1, 1])])}}
    for i in range(7):
        lay['c%d' % i] = {'scale': smooth([(0, [0, 0, 0]), (0.2 + 0.02 * i, [0, 0, 0]), (0.4, [1, 1, 1])])}
    write('king_cinder_lane', geo('king_cinder_lane', 512, 256, bones), t, {'lay': clip(0.4, lay, hold=True), 'smoulder': clip(1.2, anim_s, loop=True)})


def king_frost_lane():
    """`king_frost_lane`: 3 blocks of ground the frost head froze: a rimed crust in plates and clusters of ice blades (three tapering shards
    each, leaning out). `grow` shoots the clusters up, each a beat after the one behind it, with an overshoot."""
    write, clip, smooth, linear, sampled = _write()
    t = Pack(512, 256)
    rnd = random.Random(43)
    rime = Brush(ramp([(0, '#7e9cbc'), (0.5, '#bcd6ee'), (1, '#f4fbff')], 10), 44, flow='any', wear=0.05, contrast=0.6)
    bones = [bone('root', [])]
    crust = []
    for i in range(6):
        x0 = -13 + (i % 2) * 13
        z0 = (i // 2) * 16
        crust.append(t.put([x0 + rnd.uniform(-1, 1), -1.4, z0 + rnd.uniform(-1, 1)], [rnd.uniform(11, 13), 1.4, rnd.uniform(13, 15)], rime,
                           rot=[rnd.uniform(-3, 3), rnd.uniform(-6, 6), rnd.uniform(-3, 3)]))
    bones.append(bone('slab', crust, 'root'))
    grow = {}
    for i in range(7):
        x, z = rnd.uniform(-9, 9), rnd.uniform(5, 43)
        n = 'b%d' % i
        cubes = []
        for k in range(3):
            blade = Brush(ramp(ICE, 14), 45 + i * 3 + k, flow='down', spec=(0.25, 0.2, 0.25), strokes=0.5, wear=0.03)
            h = rnd.randint(14, 26) * (1 - 0.25 * k)
            w = rnd.uniform(2.5, 4.5) * (1 - 0.2 * k)
            ox, oz = x + rnd.uniform(-2.5, 2.5), z + rnd.uniform(-2.5, 2.5)
            cubes.append(t.put([ox - w / 2, 0, oz - w / 2], [w, h, w], blade, glow=blade.glow_above(0.9, 0.6),
                               rot=[rnd.uniform(-24, 24), rnd.uniform(0, 90), rnd.uniform(-24, 24)], pivot=[ox, 0, oz]))
            tip = Brush(ramp(ICE, 14), 90 + i * 3 + k, base=0.75, flow='down')
            cubes.append(t.put([ox - w * 0.3, h, oz - w * 0.3], [w * 0.6, h * 0.25, w * 0.6], tip, rot=cubes[-1].get('rotation'), pivot=[ox, 0, oz]))
        bones.append(bone(n, cubes, 'root', (x, 0, z)))
        d = z / 48 * 0.2
        grow[n] = {'scale': smooth([(0, [0.4, 0.02, 0.4]), (0.12 + d, [0.8, 0.5, 0.8]), (0.28 + d, [1.05, 1.15, 1.05]), (0.5, [1, 1, 1])])}
    write('king_frost_lane', geo('king_frost_lane', 512, 256, bones), t, {'grow': clip(0.5, grow, hold=True)})


def king_steam_geyser():
    """`king_steam_geyser`: where fire and frost cross the ground bursts: a column of billowing steam (rings of soft puffs, each a cluster of
    cubes, wider as they rise) with ice shards flung from its foot. `erupt` throws it up and the shards out; `vent` (loop) keeps it rolling."""
    write, clip, smooth, linear, sampled = _write()
    t = Pack(1024, 512)
    rnd = random.Random(47)
    bones = [bone('root', [])]
    erupt, vent = {}, {}
    for k in range(7):
        y = k * 24
        r = 8 + k * 3
        cubes = []
        for i in range(7):
            a = 2 * math.pi * i / 7 + k * 0.4
            cx, cz = math.sin(a) * r, math.cos(a) * r
            puff = Brush(ramp(STEAM, 10), 300 + k * 10 + i, flow='any', contrast=0.5, strokes=0.6, edge=0.4)
            for j in range(2):
                s = rnd.uniform(8, 12) + k * (1.0 - 0.4 * j)
                ox, oy, oz = cx + rnd.uniform(-2, 2), y + j * s * 0.45, cz + rnd.uniform(-2, 2)
                cubes.append(t.put([ox - s / 2, oy, oz - s / 2], [s, s * 0.75, s], puff, rot=[rnd.uniform(-15, 15), rnd.uniform(0, 90), rnd.uniform(-15, 15)],
                                   pivot=[ox, oy, oz]))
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
        sh = Brush(ramp(ICE, 12), 400 + i, spec=(0.3, 0.2, 0.3))
        bones.append(bone(n, [t.put([-1.5, 0, -1.5], [3, 9, 3], sh, rot=[30, math.degrees(a), 0], pivot=[0, 0, 0]),
                              t.put([-0.8, 9, -0.8], [1.6, 4, 1.6], sh, rot=[30, math.degrees(a), 0], pivot=[0, 0, 0])], 'root'))
        out = [math.sin(a) * 60, 40, math.cos(a) * 60]
        erupt[n] = {'position': smooth([(0, [0, 0, 0]), (0.3, [out[0] * 0.6, out[1], out[2] * 0.6]), (0.6, [out[0], 0, out[2]])]),
                    'scale': smooth([(0, [1, 1, 1]), (0.5, [1, 1, 1]), (0.6, [0, 0, 0])])}
    write('king_steam_geyser', geo('king_steam_geyser', 1024, 512, bones), t, {'erupt': clip(0.6, erupt, hold=True), 'vent': clip(1.0, vent, loop=True)})


# --------------------------------------------------------------------------------------------- the gem-fed overhaul's

def king_scale():
    """`king_scale`: one of his gilded scales, shed burning: a teardrop plate (body, tapering crown, rounded heel) with a raised spine down its
    face and its rim glowing like a fuse. `spin` (loop) tumbles it in flight; `stuck` drives it into the ground at a tilt (held); `fuse` (loop)
    swells and throbs before it blows."""
    write, clip, smooth, linear, sampled = _write()
    t = Pack(256, 128)
    gold = Brush(ramp(GOLD, 16), 11, flow='down', spec=(0.3, 0.22, 0.3), wear=0.03)
    gold2 = Brush(ramp(GOLD, 16), 12, flow='down', base=0.62, spec=(0.4, 0.3, 0.25), wear=0.02)
    fuse = Brush(ramp(EMBER, 12), 13, flow='down', heat=(0.55, 1.0), strokes=0.6, edge=0.2)
    parts = [t.put([-4, -5, -0.75], [8, 10, 1.5], gold), t.put([-3, 5, -0.75], [6, 3, 1.5], gold), t.put([-2, 8, -0.75], [4, 2, 1.5], gold),
             t.put([-1, 10, -0.75], [2, 2, 1.5], gold), t.put([-3, -7, -0.75], [6, 2, 1.5], gold), t.put([-2, -8, -0.75], [4, 1, 1.5], gold),
             t.put([-0.75, -7, 0.6], [1.5, 17, 1], gold2), t.put([-2.2, -3, 0.5], [1, 7, 0.6], gold2), t.put([1.2, -3, 0.5], [1, 7, 0.6], gold2)]
    rim = [t.put([-4.6, -5, -0.5], [0.6, 10, 1], fuse, glow=fuse.glow_all()), t.put([4, -5, -0.5], [0.6, 10, 1], fuse, glow=fuse.glow_all()),
           t.put([-3.6, 5, -0.5], [0.6, 3, 1], fuse, glow=fuse.glow_all()), t.put([3, 5, -0.5], [0.6, 3, 1], fuse, glow=fuse.glow_all()),
           t.put([-3, -7.6, -0.5], [6, 0.6, 1], fuse, glow=fuse.glow_all())]
    bones = [bone('root', []), bone('plate', parts + rim, 'root', (0, 0, 0))]
    spin = {'plate': {'rotation': linear([(0, [0, 0, 0]), (0.5, [360, 140, 0])])}}
    stuck = {'plate': {'rotation': smooth([(0, [-50, 0, 18]), (0.1, [-28, 0, 12]), (0.25, [-34, 0, 14])]),
                       'position': smooth([(0, [0, 6, 0]), (0.1, [0, -3, 0]), (0.25, [0, -2, 0])])}}
    fuse_a = {'plate': {'rotation': linear([(0, [-34, 0, 14]), (0.3, [-34, 0, 14])]), 'position': linear([(0, [0, -2, 0]), (0.3, [0, -2, 0])]),
                        'scale': sampled(lambda u: [1 + 0.16 * abs(math.sin(u * math.pi / 0.3))] * 3, 0.3, 0.05)}}
    write('king_scale', geo('king_scale', 256, 128, bones), t, {'spin': clip(0.5, spin, loop=True), 'stuck': clip(0.25, stuck, hold=True),
                                                               'fuse': clip(0.3, fuse_a, loop=True)})


def king_cross_orb():
    """`king_cross_orb`: the crown head's lobbed orb: a white-hot core (three crossed cubes, so it reads round) caged by four gold meridian
    arcs, two rings of gold links turning on it, purple gems at the poles. `fly` (loop) spins it; `swell` (held) opens the cage and brightens
    the core before the lanes strike."""
    write, clip, smooth, linear, sampled = _write()
    t = Pack(512, 256)
    core = Brush(ramp(LIGHTNING, 14), 21, flow='radial', heat=(0.75, 1.0), strokes=0.5, edge=0.2)
    gold = Brush(ramp(GOLD, 16), 22, flow='across', spec=(0.35, 0.25, 0.3), wear=0.03)
    link = Brush(ramp(GOLD, 16), 23, flow='across', base=0.66, spec=(0.3, 0.3, 0.3))
    gem = Brush(ramp(GEM, 12), 24, flow='radial', spec=(0.3, 0.25, 0.4))
    cc = [t.put([-4, -4, -4], [8, 8, 8], core, glow=core.glow_all(), rot=r, pivot=[0, 0, 0]) for r in ([0, 0, 0], [45, 45, 0], [0, 45, 45])]
    bones = [bone('root', []), bone('core', cc, 'root')]
    for k in range(4):
        th = k * 45
        cubes = []
        for ph in (-60, -30, 0, 30, 60):
            r = 7.5
            x = r * math.cos(math.radians(ph)) * math.sin(math.radians(th))
            y = r * math.sin(math.radians(ph))
            z = r * math.cos(math.radians(ph)) * math.cos(math.radians(th))
            cubes.append(t.put([x - 1.2, y - 1.6, z - 1.2], [2.4, 3.2, 2.4], gold, rot=[-ph, th, 0], pivot=[x, y, z]))
        bones.append(bone('m%d' % k, cubes, 'root'))
    for rn in ('ring_a', 'ring_b'):
        cubes = []
        for i in range(12):
            a = 2 * math.pi * i / 12
            x, z = math.sin(a) * 10.5, math.cos(a) * 10.5
            cubes.append(t.put([x - 1.8, -0.6, z - 0.7], [3.6, 1.2, 1.4], link, glow=link.glow_above(0.9, 0.7), rot=[0, math.degrees(a), 0], pivot=[x, 0, z]))
        bones.append(bone(rn, cubes, 'root'))
    bones.append(bone('gems', [t.put([-1.5, 8.5, -1.5], [3, 3, 3], gem, glow=gem.glow_above(0.8)), t.put([-1.5, -11.5, -1.5], [3, 3, 3], gem, glow=gem.glow_above(0.8))], 'root'))
    fly = {'root': {'rotation': linear([(0, [0, 0, 0]), (1.0, [180, 360, 0])])},
           'ring_a': {'rotation': linear([(0, [20, 0, 0]), (1.0, [20, 720, 0])])},
           'ring_b': {'rotation': linear([(0, [100, 0, 0]), (1.0, [100, -720, 0])])}}
    swell = {'core': {'scale': smooth([(0, [1, 1, 1]), (0.4, [1.35, 1.35, 1.35]), (0.6, [1.25, 1.25, 1.25])])}}
    for k in range(4):
        swell['m%d' % k] = {'scale': smooth([(0, [1, 1, 1]), (0.4, [1.35, 1.35, 1.35]), (0.6, [1.3, 1.3, 1.3])])}
    write('king_cross_orb', geo('king_cross_orb', 512, 256, bones), t, {'fly': clip(1.0, fly, loop=True), 'swell': clip(0.6, swell, hold=True)})


def king_fire_wall():
    """`king_fire_wall`: a 3-block length of the Wall of Succession (front +z, the way it rolls): a cracked ridge of ground with ember seams, a
    rank of tall flame tongues (five tapering cubes each, leaning forward, cooling from a white root to red tips) and smaller hot licks in
    front. `rise` throws it up from nothing; `roll` (loop) licks the tongues; `sink` lets it die to the ridge."""
    write, clip, smooth, linear, sampled = _write()
    t = Pack(1024, 512)
    rnd = random.Random(67)
    rock = Brush(ramp(SCORCH, 10), 68, flow='any', cracks=3, wear=0.02)
    seam = Brush(ramp(EMBER, 12), 69, flow='across', heat=(0.6, 1.0))
    ridge = [t.put([-24 + i * 12 + rnd.uniform(-1, 1), -3, -4.5 + rnd.uniform(-1, 1)], [12.5, 3.5, 9], rock, rot=[rnd.uniform(-4, 4), rnd.uniform(-6, 6), rnd.uniform(-4, 4)])
             for i in range(4)]
    ridge += [t.put([-22 + i * 9, 0.4, -0.5], [7, 0.6, 1.2], seam, glow=seam.glow_all(), rot=[0, rnd.uniform(-30, 30), 0]) for i in range(5)]
    bones = [bone('root', []), bone('ridge', ridge, 'root')]
    roll, rise, sink = {}, {}, {}
    names = []
    for i in range(8):
        x = -21 + i * 6 + rnd.uniform(-1, 1)
        n = 'f%d' % i
        bones.append(tongue(t, n, 'root', x, rnd.uniform(-1.5, 1), 5, rnd.uniform(6, 8), rnd.uniform(8, 10), 0.9, 0.5, 70 + i))
        names.append(n)
    for i in range(6):
        x = -18 + i * 7 + rnd.uniform(-1, 1)
        n = 'l%d' % i
        bones.append(tongue(t, n, 'root', x, rnd.uniform(2, 3.5), 3, rnd.uniform(4, 5), rnd.uniform(5, 6), 0.7, 0.4, 90 + i, hot=0.6))
        names.append(n)
    for j, n in enumerate(names):
        ph = rnd.uniform(0, 6.28)
        roll[n] = {'scale': sampled(lambda u, ph=ph: [1 + 0.08 * math.sin(u * 12 + ph), 0.88 + 0.2 * abs(math.sin(u * 7 + ph)), 1], 0.6, 0.05),
                   'rotation': sampled(lambda u, ph=ph: [5 * math.sin(u * 9 + ph), 0, 4 * math.sin(u * 11 + ph)], 0.6, 0.05)}
        rise[n] = {'scale': smooth([(0, [0.3, 0.02, 0.3]), (0.12 + 0.015 * j, [1.08, 1.2, 1.08]), (0.3, [1, 1, 1])])}
        sink[n] = {'scale': smooth([(0, [1, 1, 1]), (0.5, [0.6, 0.04, 0.6])])}
    write('king_fire_wall', geo('king_fire_wall', 1024, 512, bones), t, {'rise': clip(0.3, rise, hold=True), 'roll': clip(0.6, roll, loop=True),
                                                                         'sink': clip(0.5, sink, hold=True)})


def king_crown_halo():
    """`king_crown_halo`: a crown hung over him for Coronation: a band of eighteen gold links in a ring, nine tapering points rising from it
    (three cubes each, flaring outward), a purple gem at the foot of each point. `charge` (held) draws it in and lifts the points; `spin`
    (loop) turns it; `burst` throws the points out and shrinks it away."""
    write, clip, smooth, linear, sampled = _write()
    t = Pack(1024, 256)
    band = Brush(ramp(GOLD, 16), 81, flow='across', spec=(0.35, 0.25, 0.3), wear=0.03)
    point = Brush(ramp(GOLD, 16), 82, flow='down', base=0.6, spec=(0.25, 0.25, 0.3), wear=0.02)
    gem = Brush(ramp(GEM, 12), 83, flow='radial', spec=(0.3, 0.25, 0.4))
    R = 40
    seg = []
    for i in range(18):
        a = 2 * math.pi * i / 18
        x, z = math.sin(a) * R, math.cos(a) * R
        seg.append(t.put([x - 7.5, -3, z - 2], [15, 5, 4], band, rot=[0, math.degrees(a), 0], pivot=[x, 0, z]))
        seg.append(t.put([x - 7, 2, z - 1.5], [14, 1.2, 3], band, rot=[0, math.degrees(a), 0], pivot=[x, 0, z]))
    bones = [bone('root', []), bone('band', seg, 'root')]
    spin, charge, burst = {}, {}, {}
    for k in range(9):
        a = 2 * math.pi * k / 9
        x, z = math.sin(a) * R, math.cos(a) * R
        n = 's%d' % k
        out = [math.sin(a), math.cos(a)]
        cubes = [t.put([x - 3, 2, z - 1.5], [6, 8, 3], point, rot=[0, math.degrees(a), 0], pivot=[x, 2, z]),
                 t.put([x - 2 + out[0], 10, z - 1.2 + out[1]], [4, 7, 2.4], point, rot=[-8, math.degrees(a), 0], pivot=[x, 10, z]),
                 t.put([x - 1 + out[0] * 2, 17, z - 0.8 + out[1] * 2], [2, 6, 1.6], point, rot=[-14, math.degrees(a), 0], pivot=[x, 17, z]),
                 t.put([x - 1.6 + out[0] * 2.2, 0.5, z - 1.6 + out[1] * 2.2], [3.2, 3.2, 3.2], gem, glow=gem.glow_above(0.75), rot=[45, math.degrees(a), 45],
                       pivot=[x + out[0] * 2.2, 2, z + out[1] * 2.2])]
        bones.append(bone(n, cubes, 'root', (x, 0, z)))
        charge[n] = {'scale': smooth([(0, [0.2, 0.2, 0.2]), (0.5, [1.15, 1.6, 1.15]), (0.8, [1, 1.4, 1])])}
        burst[n] = {'position': smooth([(0, [0, 0, 0]), (0.4, [x * 0.8, 12, z * 0.8])]), 'scale': smooth([(0, [1, 1.4, 1]), (0.4, [0, 0, 0])])}
    charge['band'] = {'scale': smooth([(0, [0.2, 0.2, 0.2]), (0.5, [1.05, 1.05, 1.05]), (0.8, [1, 1, 1])])}
    burst['band'] = {'scale': smooth([(0, [1, 1, 1]), (0.4, [1.4, 0, 1.4])])}
    spin['root'] = {'rotation': linear([(0, [0, 0, 0]), (2.0, [0, 360, 0])])}
    write('king_crown_halo', geo('king_crown_halo', 1024, 256, bones), t, {'charge': clip(0.8, charge, hold=True), 'spin': clip(2.0, spin, loop=True),
                                                                           'burst': clip(0.4, burst, hold=True)})


def king_crater():
    """`king_crater`: the Sovereign Dive's impact: a scorched floor, and round it twelve heaved slabs of ground (each a main slab, a broken
    chunk and a shard), cracked, with magma seams glowing along their tops, and scattered debris. `heave` throws them up (overshoot); `settle`
    sinks them back over a second."""
    write, clip, smooth, linear, sampled = _write()
    t = Pack(1024, 1024)
    rnd = random.Random(73)
    rock = Brush(ramp(ROCK, 12), 74, flow='any', cracks=4, wear=0.03)
    scorch = Brush(ramp(SCORCH, 10), 75, flow='radial', cracks=6, wear=0.01, contrast=0.5)
    magma = Brush(ramp(EMBER, 14), 76, flow='across', heat=(0.55, 1.0), strokes=0.7)
    floor = [t.put([-30, -1.5, -30], [60, 1, 60], scorch, rot=[0, a, 0], pivot=[0, 0, 0]) for a in (0, 30, 60)]
    bones = [bone('root', []), bone('floor', floor, 'root')]
    heave, settle = {}, {}
    for k in range(12):
        a = 2 * math.pi * k / 12 + rnd.uniform(-0.1, 0.1)
        r = rnd.uniform(40, 48)
        x, z = math.sin(a) * r, math.cos(a) * r
        w, h, d = rnd.uniform(14, 19), rnd.uniform(7, 11), rnd.uniform(11, 15)
        n = 'k%d' % k
        yaw = math.degrees(a)
        cubes = [t.put([x - w / 2, -h / 2, z - d / 2], [w, h, d], rock, rot=[rnd.uniform(-6, 6), yaw, rnd.uniform(-6, 6)], pivot=[x, 0, z]),
                 t.put([x - w * 0.3, h / 2 - 1, z - d * 0.3], [w * 0.55, h * 0.45, d * 0.5], rock, rot=[rnd.uniform(-20, 20), yaw + 20, rnd.uniform(-15, 15)], pivot=[x, 0, z]),
                 t.put([x + w * 0.3, -h / 2, z + d * 0.25], [w * 0.25, h * 0.7, d * 0.3], rock, rot=[0, yaw - 25, rnd.uniform(-25, 25)], pivot=[x, 0, z]),
                 t.put([x - w * 0.4, h / 2 - 0.2, z - 0.6], [w * 0.8, 0.7, 1.2], magma, glow=magma.glow_all(), rot=[0, yaw + rnd.uniform(-15, 15), 0], pivot=[x, 0, z])]
        bones.append(bone(n, cubes, 'root', (x, 0, z)))
        tilt = [math.cos(a) * 35, 0, -math.sin(a) * 35]
        heave[n] = {'rotation': smooth([(0, [0, 0, 0]), (0.15, [tilt[0] * 1.2, 0, tilt[2] * 1.2]), (0.35, tilt)]),
                    'position': smooth([(0, [0, -8, 0]), (0.15, [0, 5, 0]), (0.35, [0, 2, 0])])}
        settle[n] = {'rotation': smooth([(0, tilt), (1.0, [tilt[0] * 0.3, 0, tilt[2] * 0.3])]), 'position': smooth([(0, [0, 2, 0]), (1.0, [0, -6, 0])])}
    deb = []
    for i in range(14):
        a = rnd.uniform(0, 2 * math.pi)
        r = rnd.uniform(18, 60)
        s = rnd.uniform(2, 4.5)
        deb.append(t.put([math.sin(a) * r - s / 2, -0.5, math.cos(a) * r - s / 2], [s, s * 0.7, s], rock, rot=[rnd.uniform(-30, 30), rnd.uniform(0, 90), rnd.uniform(-30, 30)]))
    bones.append(bone('debris', deb, 'root'))
    write('king_crater', geo('king_crater', 1024, 1024, bones), t, {'heave': clip(0.35, heave, hold=True), 'settle': clip(1.0, settle, hold=True)})


ALL = [king_cinder_lane, king_frost_lane, king_steam_geyser, king_scale, king_cross_orb, king_fire_wall, king_crown_halo, king_crater]
