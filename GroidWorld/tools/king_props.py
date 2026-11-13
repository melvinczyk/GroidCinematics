#!/usr/bin/env python3
"""The King's attack props (docs/GEMFED_OVERHAUL.md), written by tools/gen_antarchy_fx.py king. Built to docs/MOB_ART.md from the source mods'
own effect art (tools/fx_kit.py): Antarchy's ice spikes, Fallen King crown, lucid bolt and fire ball sheets, the Royal Guardian's gold, and
Cursed Fate's meteor magma, flame-pillar rock and white smoke. Source parts keep their own UVs; new cubes are cut from those painted faces.
Every prop is mirror-symmetric about x = 0 (`python tools/king_props.py check`). 16 px to the block, front +z, up +y. Clip names are the ones
the code plays (KingBrain, KingKit).
"""
import math
import random
import sys

from fx_kit import Kit, ring, sprites


def _anim():
    import gen_antarchy_fx
    return gen_antarchy_fx.clip, gen_antarchy_fx.smooth, gen_antarchy_fx.linear, gen_antarchy_fx.sampled


def _mrot(r):
    return [r[0], -r[1], -r[2]]


def spike_pair(k, bl, br, x, z, lean, yaw, y=-4.0):
    """The Antarchy ice spike (its own ten cubes and sparkle), at x and its mirror at -x, leaning out by lean degrees."""
    k.group(bl, 'ice_spike', 'ice_spike', (x, y, z), rot=[lean * 0.4, yaw, lean], glow=215, base=True)
    k.group(bl, 'ice_spike', 'sparkle', (x + 2, y + 34, z - 2), rot=[lean * 0.4, yaw, lean], glow='all')
    k.group(br, 'ice_spike', 'ice_spike', (-x, y, z), rot=_mrot([lean * 0.4, yaw, lean]), glow=215, base=True, mirror=True)
    k.group(br, 'ice_spike', 'sparkle', (-x - 2, y + 34, z - 2), rot=_mrot([lean * 0.4, yaw, lean]), glow='all', mirror=True)


# --------------------------------------------------------------------------------------------- lanes and geyser

def king_cinder_lane():
    """`king_cinder_lane`: 3 blocks of ground the fire head scorched: broken plates of dark rock, lava seams between them, heaps of meteor
    magma, short flames licking from them. `lay` spreads it forward; `smoulder` (loop) breathes the coals."""
    clip, smooth, linear, sampled = _anim()
    k = Kit('king_cinder_lane', [], 512, 256)
    rnd = random.Random(41)
    flames = sprites('fire2', 64, 64)
    k.bone('root')
    k.bone('slab', 'root')
    for i, z in enumerate((0, 16, 32)):
        r = [rnd.uniform(-4, 4), rnd.uniform(-6, 6), rnd.uniform(-4, 4)]
        k.pair(k.cube, 'slab', 'slab', [-13.5 + rnd.uniform(-0.5, 0.5), -2, z + rnd.uniform(-1, 1)], [13, 2, 15], 'rock', rot=r)
        k.pair(k.cube, 'slab', 'slab', [-7 + rnd.uniform(-2, 2), -0.6, z + 3 + rnd.uniform(0, 8)], [6, 1, 2], 'rock_lava', rot=[0, rnd.uniform(-40, 40), 0])
    k.cube('slab', [-1, -1, 2], [2, 1, 44], 'rock_lava')
    anim_s = {}
    for i in range(3):
        x, z = rnd.uniform(3, 9), 6 + i * 15 + rnd.uniform(-2, 2)
        bl, br = 'c%d' % (2 * i), 'c%d' % (2 * i + 1)
        k.bone(bl, 'root', (-x, 0, z))
        k.bone(br, 'root', (x, 0, z))
        for j in range(3):
            s = rnd.choice((2, 3, 3, 4))
            k.pair(k.cube, bl, br, [-x + rnd.uniform(-2, 2) - s / 2, rnd.uniform(-0.5, 1), z + rnd.uniform(-2, 2) - s / 2], [s, s, s], 'magma',
                   rot=[rnd.uniform(-25, 25), rnd.uniform(0, 80), rnd.uniform(-25, 25)])
        # a lick of flame off the heap: Cursed Fate's upright flame sprite, crossed, drawn small by its bone's scale (not a smaller cube)
        fl_l, fl_r = 'fl%d' % (2 * i), 'fl%d' % (2 * i + 1)
        k.bone(fl_l, bl, (-x, 0, z))
        k.bone(fl_r, br, (x, 0, z))
        im = flames[(3 * i + 1) % len(flames)]
        fw = im.width
        yaw = rnd.uniform(-30, 30)
        for dy in (0, 90):
            c = k.plane(fl_l, [-x - fw / 2, 0, z], None, 'flame', rot=[0, yaw + dy, 0], pivot=[-x, 0, z], image=im, glow='all')
            k._b(fl_r)['cubes'].append(dict(c, origin=[x - fw / 2, 0, z], rotation=[0, -(yaw + dy), 0], pivot=[x, 0, z], mirror=True))
        for n in (bl, br):
            ph = rnd.uniform(0, 6.28)
            anim_s[n] = {'scale': sampled(lambda u, ph=ph: [1 + 0.1 * math.sin(u * 6.28 / 1.2 + ph), 1 + 0.18 * math.sin(u * 6.28 / 0.6 + ph), 1 + 0.1 * math.sin(u * 6.28 / 1.2 + ph)], 1.2, 0.2)}
        for n in (fl_l, fl_r):
            ph = rnd.uniform(0, 6.28)
            anim_s[n] = {'scale': sampled(lambda u, ph=ph: [0.34 + 0.04 * math.sin(u * 6.28 / 0.4 + ph), 0.32 + 0.1 * abs(math.sin(u * 6.28 / 0.6 + ph)), 0.34], 1.2, 0.1)}
    lay = {'slab': {'scale': smooth([(0, [0.7, 1, 0.05]), (0.25, [1.03, 1, 1.04]), (0.4, [1, 1, 1])])}}
    for i in range(6):
        lay['c%d' % i] = {'scale': smooth([(0, [0, 0, 0]), (0.2 + 0.03 * (i // 2), [0, 0, 0]), (0.4, [1, 1, 1])])}
        lay['fl%d' % i] = {'scale': smooth([(0, [0.34, 0.34, 0.34]), (0.4, [0.34, 0.34, 0.34])])}
    k.write({'lay': clip(0.4, lay, hold=True), 'smoulder': clip(1.2, anim_s, loop=True)})
    return k


def king_frost_lane():
    """`king_frost_lane`: 3 blocks of ground the frost head froze: an ice crust in plates and Antarchy's own ice spikes bursting through it in
    pairs, leaning out. `grow` shoots the spikes up, each pair a beat after the one behind it, with an overshoot."""
    clip, smooth, linear, sampled = _anim()
    k = Kit('king_frost_lane', ['ice_spike'], 512, 128)
    rnd = random.Random(43)
    k.bone('root')
    k.bone('slab', 'root')
    for z in (0, 16, 32):
        k.pair(k.cube, 'slab', 'slab', [-13.5 + rnd.uniform(-0.5, 0.5), -2, z + rnd.uniform(-1, 1)], [13, 2, 15], 'ice',
               rot=[rnd.uniform(-3, 3), rnd.uniform(-6, 6), rnd.uniform(-3, 3)])
    grow = {}
    for i, (x, z, lean) in enumerate(((7, 6, 16), (10, 24, 22), (6, 40, 12))):
        bl, br = 'b%d' % (2 * i), 'b%d' % (2 * i + 1)
        k.bone(bl, 'root', (-x, 0, z))
        k.bone(br, 'root', (x, 0, z))
        spike_pair(k, bl, br, -x, z, lean, rnd.uniform(-30, 30))
        d = z / 48 * 0.2
        for n in (bl, br):
            grow[n] = {'scale': smooth([(0, [0.4, 0.02, 0.4]), (0.12 + d, [0.8, 0.5, 0.8]), (0.28 + d, [1.05, 1.15, 1.05]), (0.5, [1, 1, 1])])}
    k.write({'grow': clip(0.5, grow, hold=True)})
    return k


def king_steam_geyser():
    """`king_steam_geyser`: where fire and frost cross the ground bursts: a collar of rock and ice, a column of Cursed Fate's white smoke puffs
    (rings of crossed sheets, wider as they rise) and ice shards flung from its foot. `erupt` throws it up and the shards out; `vent` (loop)
    keeps it rolling."""
    clip, smooth, linear, sampled = _anim()
    k = Kit('king_steam_geyser', ['ice_spike'], 512, 256)
    rnd = random.Random(47)
    puffs = sprites('smoke', 64)[:2]
    k.bone('root')
    k.bone('collar', 'root')
    for x, z, yaw in ring(8, 14, math.pi / 8)[:4]:
        k.pair(k.cube, 'collar', 'collar', [x - 5, -3, z - 4], [10, 5, 8], 'rock', rot=[rnd.uniform(-12, 12), yaw, rnd.uniform(-8, 8)], pivot=[x, -1, z])
        k.pair(k.cube, 'collar', 'collar', [x * 0.7 - 2, 0, z * 0.7 - 2], [4, 3, 4], 'ice', rot=[rnd.uniform(-20, 20), yaw + 20, 0], pivot=[x * 0.7, 0, z * 0.7])
    erupt, vent = {}, {}
    for r in range(6):
        y = r * 22
        rad = 6 + r * 3
        n = 'ring%d' % r
        k.bone(n, 'root', (0, y, 0))
        for x, z, yaw in ring(6, rad, math.pi / 6)[:3]:
            im = puffs[(r + int(yaw)) % 2]
            w, h = im.size
            c = k.plane(n, [x - w / 2, y, z], None, 'smoke', rot=[0, yaw, 0], pivot=[x, y, z], image=im)
            k._b(n)['cubes'].append(dict(c, origin=[-x - w / 2, y, z], rotation=[0, -yaw, 0], pivot=[-x, y, z], mirror=True))
        d = r * 0.05
        erupt[n] = {'position': smooth([(0, [0, -y, 0]), (0.2 + d, [0, 6, 0]), (0.45 + d, [0, 0, 0])]),
                    'scale': smooth([(0, [0.2, 0.2, 0.2]), (0.25 + d, [1.15, 1.15, 1.15]), (0.5 + d, [1, 1, 1])])}
        vent[n] = {'rotation': linear([(0, [0, 0, 0]), (1.0, [0, 120 * (1 if r % 2 else -1), 0])]),
                   'scale': sampled(lambda u, r=r: [1 + 0.08 * math.sin(u * 6.28 + r)] * 3, 1.0, 0.25)}
    for i, (x, z, yaw) in enumerate(ring(8, 0.01, math.pi / 8)[:4]):
        bl, br = 's%d' % (2 * i), 's%d' % (2 * i + 1)
        k.bone(bl, 'root')
        k.bone(br, 'root')
        k.pair(k.cube, bl, br, [-1.5 - 3, 0, -1.5], [3, 9, 3], 'ice', rot=[30, yaw, 0], pivot=[-3, 0, 0])
        k.pair(k.cube, bl, br, [-1 - 3, 9, -1], [2, 4, 2], 'ice', rot=[30, yaw, 0], pivot=[-3, 0, 0])
        a = math.radians(yaw)
        for n, sx in ((bl, -1), (br, 1)):
            out = [sx * abs(math.sin(a)) * 60, 40, math.cos(a) * 60]
            erupt[n] = {'position': smooth([(0, [0, 0, 0]), (0.3, [out[0] * 0.6, out[1], out[2] * 0.6]), (0.6, [out[0], 0, out[2]])]),
                        'scale': smooth([(0, [1, 1, 1]), (0.5, [1, 1, 1]), (0.6, [0, 0, 0])])}
    k.write({'erupt': clip(0.6, erupt, hold=True), 'vent': clip(1.0, vent, loop=True)})
    return k


# --------------------------------------------------------------------------------------------- the gem-fed overhaul's

def king_scale():
    """`king_scale`: one of his gilded scales, shed burning: a teardrop plate of the Royal Guardian's gold (body, tapering crown, rounded
    heel), a raised spine and ribs, its rim glowing with meteor magma like a fuse. `spin` (loop) tumbles it; `stuck` drives it into the
    ground at a tilt (held); `fuse` (loop) swells and throbs before it blows."""
    clip, smooth, linear, sampled = _anim()
    k = Kit('king_scale', [], 256, 128)
    k.bone('root')
    k.bone('plate', 'root')
    for o, s in (([-4, -5, -1], [8, 10, 2]), ([-3, 5, -1], [6, 3, 2]), ([-2, 8, -1], [4, 2, 2]), ([-1, 10, -1], [2, 2, 2]),
                 ([-3, -7, -1], [6, 2, 2]), ([-2, -8, -1], [4, 1, 2]), ([-1, -7, 1], [2, 17, 1])):
        k.cube('plate', o, s, 'gold')
    k.pair(k.cube, 'plate', 'plate', [-3, -3, 0.6], [1, 7, 1], 'gold')
    k.pair(k.cube, 'plate', 'plate', [-5, -5, -0.5], [1, 10, 1], 'magma')
    k.pair(k.cube, 'plate', 'plate', [-4, 5, -0.5], [1, 3, 1], 'magma')
    k.cube('plate', [-3, -8.5, -0.5], [6, 1, 1], 'magma')
    spin = {'plate': {'rotation': linear([(0, [0, 0, 0]), (0.5, [360, 140, 0])])}}
    stuck = {'plate': {'rotation': smooth([(0, [-50, 0, 18]), (0.1, [-28, 0, 12]), (0.25, [-34, 0, 14])]),
                       'position': smooth([(0, [0, 6, 0]), (0.1, [0, -3, 0]), (0.25, [0, -2, 0])])}}
    fuse = {'plate': {'rotation': linear([(0, [-34, 0, 14]), (0.3, [-34, 0, 14])]), 'position': linear([(0, [0, -2, 0]), (0.3, [0, -2, 0])]),
                      'scale': sampled(lambda u: [1 + 0.16 * abs(math.sin(u * math.pi / 0.3))] * 3, 0.3, 0.05)}}
    k.write({'spin': clip(0.5, spin, loop=True), 'stuck': clip(0.25, stuck, hold=True), 'fuse': clip(0.3, fuse, loop=True)})
    return k


def king_cross_orb():
    """`king_cross_orb`: the crown head's lobbed orb: a gold core (three crossed cubes, so it reads round) burning with lucid light, four
    lucid bolts for its cross, Antarchy's lucid rings caging it, a crown gem at each pole. `fly` (loop) spins it; `swell` (held) opens the
    cross and brightens the core before the lanes strike."""
    clip, smooth, linear, sampled = _anim()
    k = Kit('king_cross_orb', ['lucid_bolt', 'crown'], 256, 128)
    k.bone('root')
    k.bone('core', 'root')
    for r in ([0, 0, 0], [45, 45, 0], [0, 45, 45]):
        k.cube('core', [-3, -3, -3], [6, 6, 6], 'gold', rot=r, pivot=[0, 0, 0], glow=170)
    # the cross: a lucid bolt body (3x3x9) out each way
    for i, rot in enumerate(([0, 0, 0], [0, 180, 0], [90, 0, 0], [-90, 0, 0])):
        n = 'm%d' % i
        k.bone(n, 'root')
        k.part(n, 'lucid_bolt', 'projectile', 0, [-1.5, -1.5, 3], rot=rot, pivot=[0, 0, 0], glow='all')
    k.bone('m_side', 'root')
    k.part('m_side', 'lucid_bolt', 'projectile', 0, [-1.5, -1.5, 3], rot=[0, 90, 0], pivot=[0, 0, 0], glow='all')
    k.part('m_side', 'lucid_bolt', 'projectile', 0, [-1.5, -1.5, 3], rot=[0, -90, 0], pivot=[0, 0, 0], glow='all', mirror=True)
    for rn, tilt in (('ring_a', 0), ('ring_b', 90)):
        k.bone(rn, 'root')
        for j, yaw in enumerate((0, 45, 90, 135)):
            k.part(rn, 'lucid_bolt', 'ring', 0, [-3.5, -3.5, 0], rot=[tilt, yaw, 0], pivot=[0, 0, 0], glow='all')
    k.bone('gems', 'root')
    k.part('gems', 'crown', 'bone', 4, [-1, 9, 0], glow='all')
    k.part('gems', 'crown', 'bone', 4, [-1, -12, 0], glow='all')
    fly = {'root': {'rotation': linear([(0, [0, 0, 0]), (1.0, [180, 360, 0])])},
           'ring_a': {'rotation': linear([(0, [20, 0, 0]), (1.0, [20, 720, 0])])},
           'ring_b': {'rotation': linear([(0, [100, 0, 0]), (1.0, [100, -720, 0])])}}
    swell = {'core': {'scale': smooth([(0, [1, 1, 1]), (0.4, [1.4, 1.4, 1.4]), (0.6, [1.3, 1.3, 1.3])])}}
    for n in ('m0', 'm1', 'm2', 'm3', 'm_side'):
        swell[n] = {'scale': smooth([(0, [1, 1, 1]), (0.4, [1.5, 1.5, 1.5]), (0.6, [1.4, 1.4, 1.4])])}
    k.write({'fly': clip(1.0, fly, loop=True), 'swell': clip(0.6, swell, hold=True)})
    return k


def king_fire_wall():
    """`king_fire_wall`: a 3-block length of the Wall of Succession (front +z, the way it rolls): a ridge of Cursed Fate's dark rock with lava
    seams, a rank of tall flames (the fire ball's own sheets, crossed and stood on end) and shorter licks in front. `rise` throws it up;
    `roll` (loop) licks the flames; `sink` lets it die to the ridge."""
    clip, smooth, linear, sampled = _anim()
    k = Kit('king_fire_wall', [], 512, 512)
    rnd = random.Random(67)
    k.bone('root')
    k.bone('ridge', 'root')
    for x in (-24, -12):
        k.pair(k.cube, 'ridge', 'ridge', [x + rnd.uniform(-0.5, 0.5), -3, -4.5 + rnd.uniform(-1, 1)], [12, 4, 9], 'rock',
               rot=[rnd.uniform(-4, 4), rnd.uniform(-6, 6), rnd.uniform(-4, 4)])
    for x in (-21, -12, -4):
        k.pair(k.cube, 'ridge', 'ridge', [x, 0.5, -0.5], [6, 1, 1], 'rock_lava', rot=[0, rnd.uniform(-25, 25), 0])
    roll, rise, sink = {}, {}, {}
    names, small = [], []
    flames = sprites('fire2', 64, 64)
    for i, x in enumerate((-21, -15, -9, -3)):
        bl, br = 'f%d' % (2 * i), 'f%d' % (2 * i + 1)
        z = rnd.uniform(-1.5, 1)
        k.bone(bl, 'root', (x, 0, z))
        k.bone(br, 'root', (-x, 0, z))
        size = (rnd.choice((36, 38, 40)), 36)
        yaw, lean = rnd.uniform(-20, 20), rnd.uniform(4, 10)
        for c in (k.plane(bl, [x - size[0] / 2, 0, z], size, 'flame', rot=[lean, yaw, 90], pivot=[x, size[0] / 2, z]),
                  k.plane(bl, [x - size[0] / 2, 0, z], size, 'flame', rot=[lean, yaw + 90, 90], pivot=[x, size[0] / 2, z])):
            k._b(br)['cubes'].append(dict(c, origin=[-x - size[0] / 2, 0, z], rotation=_mrot(c['rotation']), pivot=[-x, c['pivot'][1], z], mirror=True))
        names += [bl, br]
    for i, x in enumerate((-18, -10, -3)):
        bl, br = 'l%d' % (2 * i), 'l%d' % (2 * i + 1)
        z = rnd.uniform(3, 5)
        k.bone(bl, 'root', (x, 0, z))
        k.bone(br, 'root', (-x, 0, z))
        im = flames[(7 * i + 3) % len(flames)]
        fw = im.width
        yaw = rnd.uniform(-25, 25)
        for dy in (0, 90):
            c = k.plane(bl, [x - fw / 2, 0, z], None, 'flame', rot=[8, yaw + dy, 0], pivot=[x, 0, z], image=im, glow='all')
            k._b(br)['cubes'].append(dict(c, origin=[-x - fw / 2, 0, z], rotation=_mrot(c['rotation']), pivot=[-x, 0, z], mirror=True))
        names += [bl, br]
        small += [bl, br]
    for j, n in enumerate(names):
        ph = rnd.uniform(0, 6.28)
        m = 0.55 if n in small else 1.0          # the licks in front are the same flame drawn smaller
        roll[n] = {'scale': sampled(lambda u, ph=ph, m=m: [m * (1 + 0.08 * math.sin(u * 12 + ph)), m * (0.88 + 0.2 * abs(math.sin(u * 7 + ph))), m], 0.6, 0.05),
                   'rotation': sampled(lambda u, ph=ph: [5 * math.sin(u * 9 + ph), 0, 4 * math.sin(u * 11 + ph)], 0.6, 0.05)}
        rise[n] = {'scale': smooth([(0, [0.3 * m, 0.02, 0.3 * m]), (0.12 + 0.015 * j, [1.08 * m, 1.2 * m, 1.08 * m]), (0.3, [m, m, m])])}
        sink[n] = {'scale': smooth([(0, [m, m, m]), (0.5, [0.6 * m, 0.04, 0.6 * m])])}
    k.write({'rise': clip(0.3, rise, hold=True), 'roll': clip(0.6, roll, loop=True), 'sink': clip(0.5, sink, hold=True)})
    return k


def king_crown_halo():
    """`king_crown_halo`: a crown hung over him for Coronation: Antarchy's Fallen King crown walls set edge to edge in a great ring, a band of
    the Royal Guardian's gold under them, its gems lit, and lucid bolts standing on the points. `charge` (held) draws it in and lifts the
    bolts; `spin` (loop) turns it; `burst` throws the bolts out and the ring wide."""
    clip, smooth, linear, sampled = _anim()
    k = Kit('king_crown_halo', ['crown', 'lucid_bolt'], 256, 128)
    k.bone('root')
    k.bone('band', 'root')
    k.bone('gems', 'root')
    R = 22
    pts = ring(16, R)
    for i, (x, z, yaw) in enumerate(pts):
        if x < -0.01:
            continue
        o = [x - 4.5, 0, z]
        c = k.part('band', 'crown', 'bone', 3, o, rot=[0, yaw, 0], pivot=[x, 0, z])
        if x > 0.01:
            k.part('band', 'crown', 'bone', 3, [-x - 4.5, 0, z], rot=[0, -yaw, 0], pivot=[-x, 0, z], mirror=True)
    for i, (x, z, yaw) in enumerate(pts):
        if x < -0.01:
            continue
        cs = (k.cube('band', [x - 5, -3, z - 1], [10, 3, 2], 'gold', rot=[0, yaw, 0], pivot=[x, 0, z]),)
        if x > 0.01:
            c = cs[0]
            k._b('band')['cubes'].append(dict(c, origin=[-x - 5, -3, z - 1], rotation=[0, -yaw, 0], pivot=[-x, 0, z], mirror=True))
        if i % 2 == 0:
            k.part('gems', 'crown', 'bone', 4, [x - 1, 2, z + 0.4], rot=[0, yaw, 0], pivot=[x, 0, z], glow='all')
            if x > 0.01:
                k.part('gems', 'crown', 'bone', 4, [-x - 1, 2, z + 0.4], rot=[0, -yaw, 0], pivot=[-x, 0, z], glow='all', mirror=True)
    spin, charge, burst = {}, {}, {}
    for j, (x, z, yaw) in enumerate(ring(8, R, math.pi / 16)):
        if x < -0.01:
            continue
        sides = [(x, yaw, False)] + ([(-x, -yaw, True)] if x > 0.01 else [])
        for sx, syaw, mir in sides:
            n = 's%d' % len([b for b in k.bones if b['name'].startswith('s')])
            k.bone(n, 'root', (sx, 9, z))
            k.part(n, 'lucid_bolt', 'projectile', 0, [sx - 1.5, 9, z - 1.5], rot=[-90, syaw, 0], pivot=[sx, 9, z], glow='all', mirror=mir)
            charge[n] = {'scale': smooth([(0, [0.2, 0.2, 0.2]), (0.5, [1.3, 1.8, 1.3]), (0.8, [1, 1.5, 1])])}
            burst[n] = {'position': smooth([(0, [0, 0, 0]), (0.4, [sx * 0.8, 14, z * 0.8])]), 'scale': smooth([(0, [1, 1.5, 1]), (0.4, [0, 0, 0])])}
    for n in ('band', 'gems'):
        charge[n] = {'scale': smooth([(0, [0.2, 0.2, 0.2]), (0.5, [1.05, 1.05, 1.05]), (0.8, [1, 1, 1])])}
        burst[n] = {'scale': smooth([(0, [1, 1, 1]), (0.4, [1.4, 0, 1.4])])}
    spin['root'] = {'rotation': linear([(0, [0, 0, 0]), (2.0, [0, 360, 0])])}
    k.write({'charge': clip(0.8, charge, hold=True), 'spin': clip(2.0, spin, loop=True), 'burst': clip(0.4, burst, hold=True)})
    return k


def king_crater():
    """`king_crater`: the Sovereign Dive's impact: a floor of Cursed Fate's dark rock with a pool of meteor magma at its heart and lava seams
    running out, and round it twelve heaved slabs (a main slab, a broken chunk, a shard, a lava seam along the top), with debris. `heave`
    throws them up (overshoot); `settle` sinks them back over a second."""
    clip, smooth, linear, sampled = _anim()
    k = Kit('king_crater', [], 1024, 512)
    rnd = random.Random(73)
    k.bone('root')
    k.bone('floor', 'root')
    k.cube('floor', [-24, -2, -24], [48, 1, 48], 'rock')
    k.cube('floor', [-24, -2.3, -24], [48, 1, 48], 'rock', rot=[0, 45, 0], pivot=[0, -2, 0])
    k.cube('floor', [-9, -1.5, -9], [18, 1, 18], 'magma')
    for x, z, yaw in ring(8, 16, math.pi / 8)[:4]:
        k.pair(k.cube, 'floor', 'floor', [x - 8, -1.2, z - 0.5], [16, 1, 1], 'rock_lava', rot=[0, yaw + 90, 0], pivot=[x, -1, z])
    heave, settle = {}, {}
    pts = ring(12, 44)
    for i, (x, z, yaw) in enumerate(pts):
        if x < -0.01:
            continue
        r1 = [rnd.uniform(-6, 6), yaw, rnd.uniform(-6, 6)]
        r2 = [rnd.uniform(-20, 20), yaw + 20, rnd.uniform(-15, 15)]
        r3 = [0, yaw - 25, rnd.uniform(-25, 25)]
        r4 = [0, yaw + rnd.uniform(-15, 15), 0]
        spec = [([x - 8, -5, z - 6.5], [16, 9, 13], 'rock', r1), ([x - 5, 3, z - 4], [9, 4, 7], 'rock', r2),
                ([x + 4, -5, z + 3], [4, 7, 4], 'rock', r3), ([x - 6, 3.6, z - 0.5], [12, 1, 1], 'rock_lava', r4)]
        if x <= 0.01:            # a slab on the centre line: its chunk centred, its shard twinned
            spec[1] = ([x - 4.5, 3, z - 3.5], [9, 4, 7], 'rock', [r2[0], yaw, 0])
            spec[2] = ([x + 4, -5, z + 3], [4, 7, 4], 'rock', [0, yaw, 0])
            spec.append(([x - 8, -5, z + 3], [4, 7, 4], 'rock', [0, yaw, 0]))
        sides = [(1, i)] + ([(-1, len(pts) - i)] if x > 0.01 else [])
        left = []
        for sgn, idx in sides:
            n = 'k%d' % idx
            k.bone(n, 'root', (sgn * x, 0, z))
            for j, (o, s, m, r) in enumerate(spec):
                if sgn == 1:
                    left.append(k.cube(n, o, s, m, rot=r, pivot=[x, 0, z]))
                else:          # the twin: the same painted cube, mirrored
                    k._b(n)['cubes'].append(dict(left[j], origin=[-(o[0] + s[0]), o[1], o[2]], rotation=_mrot(r), pivot=[-x, 0, z], mirror=True))
            a = math.atan2(sgn * x, z)
            tilt = [math.cos(a) * 35, 0, -math.sin(a) * 35]
            heave[n] = {'rotation': smooth([(0, [0, 0, 0]), (0.15, [tilt[0] * 1.2, 0, tilt[2] * 1.2]), (0.35, tilt)]),
                        'position': smooth([(0, [0, -8, 0]), (0.15, [0, 5, 0]), (0.35, [0, 2, 0])])}
            settle[n] = {'rotation': smooth([(0, tilt), (1.0, [tilt[0] * 0.3, 0, tilt[2] * 0.3])]), 'position': smooth([(0, [0, 2, 0]), (1.0, [0, -6, 0])])}
    k.bone('debris', 'root')
    for i in range(7):
        a = rnd.uniform(0.2, math.pi - 0.2)
        r = rnd.uniform(20, 58)
        s = rnd.choice((2, 3, 4))
        k.pair(k.cube, 'debris', 'debris', [-math.sin(a) * r - s / 2, -0.5, math.cos(a) * r - s / 2], [s, s, s], 'rock',
               rot=[rnd.uniform(-30, 30), rnd.uniform(0, 90), rnd.uniform(-30, 30)])
    k.write({'heave': clip(0.35, heave, hold=True), 'settle': clip(1.0, settle, hold=True)})
    return k


ALL = [king_cinder_lane, king_frost_lane, king_steam_geyser, king_scale, king_cross_orb, king_fire_wall, king_crown_halo, king_crater]

if __name__ == '__main__':
    bad = False
    for fn in ALL:
        if len(sys.argv) > 1 and sys.argv[1] not in ('check', fn.__name__):
            continue
        k = fn()
        a = k.asymmetric()
        print(fn.__name__, len(k.bones), 'bones', sum(len(b['cubes']) for b in k.bones), 'cubes', k.img.size, 'symmetric' if not a else a[:4])
        bad |= bool(a)
    sys.exit(1 if bad else 0)
