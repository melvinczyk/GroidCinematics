#!/usr/bin/env python3
"""The Divine Chariot's cutscene animations (assets/groidcinematics/animations/azazel_cine.json): Bedrock clips over Cult of Azazel's
own rig (a red wheel round a cube, a gold mask with a mouth, a flame halo, three wings a side of three segments each), sampled densely
so the game can read them linearly (azazel/client/AzazelAnims). Previewed in Blockbench with tools/bb_azazel.py.

Every pose is degrees from the model's rest, Blockbench's sense (GeckoLib reads X and Y negated; AzazelModel does the same). Wings are
given for the left side and mirrored (Y and Z negated) onto the right. Axes, as seen in Blockbench: left wing Y+ swings it forward
(towards the face), Y- back; Z+ lowers it, Z- raises it. main X+ leans him towards whoever he faces.

  python tools/gen_azazel_anims.py
  python tools/bb_azazel.py sheet out.png azazel.unfurl:0 azazel.unfurl:0.6 ...
"""
import json
import math
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/animations/azazel_cine.json')
STEP = 0.1

# the three wings a side: root, middle, tip; the left side, then the right that mirrors it
LEFT = [('wing_left', 'wingp_p', 'wingppp'), ('wing_left2', 'wingp_p3', 'wingppp3'), ('wing_left3', 'wingp_p4', 'wingppp4')]
RIGHT = [('wing_right', 'wingp_p2', 'wingppp2'), ('wing_right2', 'wingp_p5', 'wingppp5'), ('wing_right3', 'wingp_p6', 'wingppp6')]
# what every clip of the mod's keeps: the big upper wings 1.3, the small lower 0.7, the spawn flare hidden
SCALE = {'wing_left2': 1.3, 'wing_right2': 1.3, 'wing_left3': 0.7, 'wing_right3': 0.7, 'flare': 0.0}


def wings(root, mid, tip, upper=(0, 0), lower=(0, 0)):
    """A wing pose for all three wings a side: root (Y, Z), middle Y, tip Y; upper / lower add (Y, Z) to the big and small wing."""
    out = {}
    for i, (r, m, t) in enumerate(LEFT):
        dy, dz = (0, 0) if i == 0 else upper if i == 1 else lower
        out[r] = (0, root[0] + dy, root[1] + dz)
        out[m] = (0, mid, 0)
        out[t] = (0, tip, 0)
    return out


def pose(w, **bones):
    """A whole pose: wing angles plus any bone as name=(x, y, z) rotation, name_p=(x, y, z) position."""
    p = dict(w)
    for k, v in bones.items():
        p[k] = v
    return p


# ---------------------------------------------------------------- poses
SPREAD = pose(wings((-10, 0), -6, -6, upper=(0, -10), lower=(0, 10)))
HIGH = pose(wings((-14, -30), 12, 18, upper=(-4, -18), lower=(0, -6)), main=(-6, 0, 0))
COCOON = pose(wings((78, 14), 70, 62, upper=(4, -10), lower=(-6, 24)), main=(0, 0, 0))
COCOON_TIGHT = pose(wings((88, 18), 78, 70, upper=(4, -10), lower=(-6, 24)), main_p=(0, -1.5, 0))
FLARE = pose(wings((-26, -30), -18, -14, upper=(-6, -14), lower=(0, 14)), main=(-10, 0, 0), mask=(-8, 0, 0))
MANTLE = pose(wings((32, -18), 34, 40, upper=(6, -14), lower=(-4, 10)), main=(12, 0, 0), mask=(-4, 0, 0))
RECOIL = pose(wings((-52, 10), -32, -22, upper=(-6, 0), lower=(0, 6)), main=(-18, 0, 0), mask=(0, 0, 24))
DROOP = pose(wings((12, 58), 24, 34, upper=(4, 6), lower=(-6, 10)), main=(26, 0, 6), main_p=(0, -10, 0), mask=(18, 0, -30),
             ring=(10, 0, 14), nimb=(0, 0, 38))


def ease(kind, k):
    k = max(0.0, min(1.0, k))
    if kind == 'linear':
        return k
    if kind == 'in':
        return k * k * k
    if kind == 'out':
        return 1 - (1 - k) ** 3
    if kind == 'back':  # out, past the mark and back
        c = 1.9
        return 1 + (c + 1) * (k - 1) ** 3 + c * (k - 1) ** 2
    return k * k * (3 - 2 * k)  # smooth


def mirror(p):
    """Left wing values copied onto the right, mirrored."""
    out = dict(p)
    for side_l, side_r in zip(LEFT, RIGHT):
        for a, b in zip(side_l, side_r):
            if a in p:
                x, y, z = p[a]
                out[b] = (x, -y, -z)
    return out


def lerp_pose(a, b, k):
    keys = set(a) | set(b)
    out = {}
    for n in keys:
        va, vb = a.get(n, (0, 0, 0)), b.get(n, (0, 0, 0))
        out[n] = tuple(va[i] + (vb[i] - va[i]) * k for i in range(3))
    return out


def timeline(keys):
    """keys: [(time, pose, easing into it)] -> f(t) pose."""
    def at(t):
        if t <= keys[0][0]:
            return keys[0][1]
        for (t0, p0, _), (t1, p1, e) in zip(keys, keys[1:]):
            if t <= t1:
                return lerp_pose(p0, p1, ease(e, (t - t0) / max(1e-6, t1 - t0)))
        return keys[-1][1]
    return at


def add(p, extra):
    out = dict(p)
    for n, v in extra.items():
        b = out.get(n, (0, 0, 0))
        out[n] = tuple(b[i] + v[i] for i in range(3))
    return out


def beat(t, period, amp_root, amp_mid, amp_tip, lag=0.12, lift=0.0):
    """A slow wingbeat over a base pose: roots lead, middles and tips follow a little later (left side; mirrored later)."""
    out = {}
    for i, (r, m, tp) in enumerate(LEFT):
        ph = 2 * math.pi * t / period + i * 0.35
        out[r] = (0, amp_root * math.sin(ph), lift * math.sin(ph + 1.2))
        out[m] = (0, amp_mid * math.sin(ph - 2 * math.pi * lag), 0)
        out[tp] = (0, amp_tip * math.sin(ph - 4 * math.pi * lag), 0)
    return out


# ---------------------------------------------------------------- clips: name -> (length, loop, f(t) pose)
CLIPS = {}


def clip(name, length, loop=False):
    def reg(f):
        CLIPS[name] = (length, loop, f)
        return f
    return reg


@clip('cocoon', 4.0, True)
def _(t):
    """Wrapped in his wings, coming down: they breathe, the wheel turns slowly inside them."""
    s = math.sin(2 * math.pi * t / 4.0)
    return add(COCOON, {**beat(t, 4.0, 3, 2, 2), 'main_p': (0, 1.2 * s, 0), 'ring': (0, 0, 22.5 * t), 'nimb': (0, 0, -6 * s)})


@clip('unfurl', 2.4)
def _(t):
    """The wings tighten once, then burst open, flung past wide, and settle spread; the wheel spins up with them."""
    p = timeline([(0, COCOON, 'smooth'), (0.4, COCOON_TIGHT, 'in'), (0.72, FLARE, 'out'), (1.35, HIGH, 'smooth'), (2.4, SPREAD, 'smooth')])(t)
    spin = 360 * ease('out', (t - 0.4) / 1.8)
    shudder = 4 * math.sin(t * 40) * max(0, 1 - abs(t - 0.75) / 0.3)
    return add(p, {'ring': (0, 0, spin), 'nimb': (0, 0, -spin * 0.5), 'mask': (0, 0, shudder), 'main_p': (0, 2.5 * math.sin(math.pi * min(1, t / 1.2)), 0)})


@clip('loom', 4.0, True)
def _(t):
    """His standing pose: wings wide and slow, deep beats, rising a little on each; the wheel turning a quarter, the halo swaying."""
    s = math.sin(2 * math.pi * t / 4.0)
    return add(SPREAD, {**beat(t, 4.0, 16, 12, 10, lift=6), 'main_p': (0, -1.6 * s, 0), 'ring': (0, 0, 22.5 * t), 'nimb': (0, 0, 5 * s),
                        'mask': (0, 0, 2.5 * math.sin(2 * math.pi * t / 4.0 + 1))})


@clip('tower', 4.0, True)
def _(t):
    """Wings raised into an arch over him, tips curling forward: the look he gives from above."""
    s = math.sin(2 * math.pi * t / 4.0)
    return add(HIGH, {**beat(t, 4.0, 6, 6, 8, lift=3), 'main_p': (0, -1.2 * s, 0), 'ring': (0, 0, 22.5 * t), 'nimb': (0, 0, 3 * s)})


@clip('mantle', 4.0, True)
def _(t):
    """Leaning in, the wings coming round to close on whoever is in front of him; the tips tremble."""
    s = math.sin(2 * math.pi * t / 4.0)
    tremble = {tp: (0, 2.2 * math.sin(t * 9 + i), 0) for i, (_, _, tp) in enumerate(LEFT)}
    return add(MANTLE, {**beat(t, 4.0, 5, 4, 4), **tremble, 'main_p': (0, -1.0 * s, 0), 'ring': (0, 0, 22.5 * t)})


@clip('recoil', 1.3)
def _(t):
    """Struck: thrown back, the wings flung behind him, the mask knocked askew; he comes back to his height."""
    p = timeline([(0, SPREAD, 'smooth'), (0.14, RECOIL, 'out'), (0.55, RECOIL, 'linear'), (1.3, SPREAD, 'smooth')])(t)
    jolt = 6 * math.sin(t * 50) * max(0, 1 - t / 0.5)
    return add(p, {'mask': (0, 0, jolt), 'ring': (0, 0, 40 * ease('out', t / 1.3))})


@clip('rage', 1.8)
def _(t):
    """The roar he has no throat for: wings hauled up and back, then brought down and forward all at once (the blow lands at 0.62)."""
    p = timeline([(0, SPREAD, 'smooth'), (0.45, FLARE, 'out'), (0.62, MANTLE, 'in'), (0.9, MANTLE, 'linear'), (1.8, SPREAD, 'smooth')])(t)
    spin = 180 * ease('out', (t - 0.4) / 1.2)
    shake = 3 * math.sin(t * 60) * max(0, 1 - abs(t - 0.7) / 0.35)
    return add(p, {'ring': (0, 0, spin), 'nimb': (0, 0, -spin), 'mask': (0, 0, shake)})



@clip('break', 6.0)
def _(t):
    """His death: struck, then the wings fail one pair at a time (upper, middle, lower), the body sinking and tipping, the mask sliding
    askew, the wheel slowing off its axis."""
    p = timeline([(0, SPREAD, 'smooth'), (0.18, RECOIL, 'out'), (0.9, RECOIL, 'linear'), (2.2, HIGH, 'smooth')])(t)
    p = dict(p)
    # each wing gives out on its own beat, falling with a little bounce
    for i, at in ((1, 1.6), (0, 2.6), (2, 3.6)):
        k = ease('back', (t - at) / 0.9)
        for n in LEFT[i]:
            p[n] = tuple(p[n][c] + (DROOP[n][c] - p[n][c]) * k for c in range(3))
    sink = ease('smooth', (t - 2.0) / 4.0)
    for n in ('main', 'main_p', 'mask', 'ring', 'nimb'):
        base = p.get(n, (0, 0, 0))
        p[n] = tuple(base[c] + (DROOP[n][c] - base[c]) * sink for c in range(3))
    p = add(p, {'ring': (0, 0, 220 * ease('out', t / 6.0)), 'mask': (0, 0, 5 * math.sin(t * 13) * max(0, 1 - t / 3))})
    return p


@clip('hang', 4.0, True)
def _(t):
    """Broken, hanging in the air: the wings down, a shiver now and then, the wheel barely turning."""
    s = math.sin(2 * math.pi * t / 4.0)
    shiver = {r: (0, 0, 2.5 * math.sin(t * 7 + i) * (0.5 + 0.5 * s)) for i, (r, _, _) in enumerate(LEFT)}
    return add(DROOP, {**shiver, 'main_p': (0, -0.8 * s, 0), 'ring': (0, 0, 5.625 * t)})



# ---------------------------------------------------------------- fight clips (played over the real entity; the blow lands ~0.66 of the way in)
STRIKE_BACK = pose(wings((-40, -20), -20, -14, upper=(-6, -12), lower=(0, 8)), main=(-14, 0, 0), mask=(-6, 0, 0))
CHARGE = pose(wings((-60, 14), -36, -26, upper=(-8, 0), lower=(0, 8)), main=(28, 0, 0), mask=(12, 0, 0))


@clip('f_strike', 1.6)
def _(t):
    """Wings drawn back, held a breath, then cut forward all at once (cleave, wake, gale; the blow at 1.05)."""
    p = timeline([(0, SPREAD, 'smooth'), (0.7, STRIKE_BACK, 'out'), (0.98, STRIKE_BACK, 'linear'), (1.05, MANTLE, 'in'),
                  (1.25, MANTLE, 'linear'), (1.6, SPREAD, 'smooth')])(t)
    return add(p, {'ring': (0, 0, 360 * ease('out', t / 1.6)), 'mask': (0, 0, 3 * math.sin(t * 50) * max(0, 1 - abs(t - 1.0) / 0.3))})


@clip('f_charge', 2.0)
def _(t):
    """Leaning into the charge, the wings swept back, the wheel racing."""
    p = timeline([(0, SPREAD, 'smooth'), (0.5, CHARGE, 'out'), (1.6, CHARGE, 'linear'), (2.0, SPREAD, 'smooth')])(t)
    return add(p, {'ring': (0, 0, 1080 * t), 'nimb': (0, 0, -540 * t), 'main_p': (0, 0, 1.5 * math.sin(t * 40))})


@clip('f_cast', 2.4)
def _(t):
    """Wings raised into the arch, the mask lifted; the wheel turning up (judgment, smite, rain, blades)."""
    p = timeline([(0, SPREAD, 'smooth'), (0.5, HIGH, 'out'), (1.9, HIGH, 'linear'), (2.4, SPREAD, 'smooth')])(t)
    s = math.sin(2 * math.pi * t / 1.2)
    return add(p, {**beat(t, 1.2, 5, 5, 6, lift=3), 'mask': (-8 * ease('out', t / 0.6), 0, 0), 'main_p': (0, 1.4 * s, 0),
                   'ring': (0, 0, 540 * t), 'nimb': (0, 0, 4 * s)})


@clip('f_gather', 5.5)
def _(t):
    """The power drawn in: the wings close round him tighter and tighter, the wheel accelerating, then flung wide (the release at 4.85)."""
    p = timeline([(0, SPREAD, 'smooth'), (1.2, MANTLE, 'smooth'), (4.2, COCOON_TIGHT, 'smooth'), (4.7, COCOON_TIGHT, 'linear'),
                  (4.85, FLARE, 'out'), (5.5, SPREAD, 'smooth')])(t)
    tremble = 1.4 * min(1, t / 4.0) * math.sin(t * 38)
    return add(p, {'ring': (0, 0, 60 * t * t), 'nimb': (0, 0, -30 * t * t), 'main_p': (0, 0.5 * tremble, 0), 'mask': (0, 0, tremble * 2)})


@clip('f_summon', 3.0)
def _(t):
    """Both arms of the wings brought down over the floor, pulsing, as he calls the statues up."""
    p = timeline([(0, SPREAD, 'smooth'), (0.6, HIGH, 'out'), (2.4, HIGH, 'linear'), (3.0, SPREAD, 'smooth')])(t)
    return add(p, {**beat(t, 1.5, 12, 10, 8, lift=5), 'main': (10 * ease('out', t / 0.8), 0, 0), 'ring': (0, 0, 200 * t)})


# ---------------------------------------------------------------- output
def r3(v):
    return [round(float(x), 3) for x in v]


def main():
    anims = {}
    for name, (length, loop, f) in CLIPS.items():
        n = int(round(length / STEP))
        bones = {}
        for i in range(n + 1):
            t = round(i * STEP, 4)
            p = mirror(f(t))
            for b, v in p.items():
                if b.endswith('_p'):
                    bones.setdefault(b[:-2], {}).setdefault('position', {})[str(t)] = r3(v)
                else:
                    bones.setdefault(b, {}).setdefault('rotation', {})[str(t)] = r3(v)
        for b, s in SCALE.items():
            bones.setdefault(b, {})['scale'] = r3((s, s, s))
        anims['azazel.' + name] = {'loop': loop, 'animation_length': length, 'bones': bones}
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, 'w') as fo:
        json.dump({'format_version': '1.8.0', 'animations': anims}, fo, separators=(',', ':'))
    print('wrote', len(anims), 'clips to', os.path.relpath(OUT, ROOT), os.path.getsize(OUT), 'bytes')


if __name__ == '__main__':
    main()
