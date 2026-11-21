#!/usr/bin/env python3
"""Builds the Mech Monstrosity's animation files (GeckoLib, Bedrock 1.8 format) from the original mod's animations plus the new ones written here.

    python3 tools/gen_mech_anims.py            # reads tools/data/mech_original.animation.json.gz (the mod's own, unchanged; mb02's is identical), writes src/main/resources/.../animations/mechmonstrosity/

Why it exists: the original animations were baked in Blockbench (about 8,000 keyframes per channel, most of them holds) and eased with bounce and elastic
curves, so the boss shuddered. Every original animation is read as a curve (each segment eased as its keyframe asks, with bounce, elastic, step and
overshoot swapped for a smooth sine ease), sampled at 20 Hz, simplified and written back as plain linear keyframes, which look the same in Blockbench
(tools/bb_mech.py) and in the game. Then the animations written here (idle, walk and the attacks laser, laserR, gatling, tesla, salvo, emp) replace or join them.
Edit the poses below and run it again; check them with: python3 tools/bb_mech.py sheet out.png laser:2.0 gatling:3.0 ...
Times are seconds; an attack's length is its tick length / 20 (see combat/*Attack.duration).
"""
import gzip
import json
import math
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'animations', 'mechmonstrosity')
ORIGINAL = os.path.join(HERE, 'data', 'mech_original.animation.json.gz')
STEP = 0.05
TOL = {'rotation': 0.12, 'position': 0.02, 'scale': 0.004}
REST = {'rotation': 0.0, 'position': 0.0, 'scale': 1.0}


# --- easing -------------------------------------------------------------------------------------
def _ease(name, u):
    n = name or ''
    smooth = lambda x: 0.5 - 0.5 * math.cos(math.pi * x)
    if n.startswith('easeInOut'):
        k = n[9:]
        f = {'Sine': smooth, 'Quad': lambda x: 2 * x * x if x < .5 else 1 - 2 * (1 - x) ** 2,
             'Cubic': lambda x: 4 * x ** 3 if x < .5 else 1 - 4 * (1 - x) ** 3,
             'Quart': lambda x: 8 * x ** 4 if x < .5 else 1 - 8 * (1 - x) ** 4}.get(k, smooth)
        return f(u)
    if n.startswith('easeIn'):
        k = n[6:]
        return {'Sine': 1 - math.cos(u * math.pi / 2), 'Quad': u * u, 'Cubic': u ** 3, 'Quart': u ** 4,
                'Expo': 0 if u == 0 else 2 ** (10 * u - 10), 'Circ': 1 - math.sqrt(1 - u * u)}.get(k, smooth(u))
    if n.startswith('easeOut'):
        k = n[7:]
        return {'Sine': math.sin(u * math.pi / 2), 'Quad': 1 - (1 - u) ** 2, 'Cubic': 1 - (1 - u) ** 3, 'Quart': 1 - (1 - u) ** 4,
                'Expo': 1 if u == 1 else 1 - 2 ** (-10 * u), 'Circ': math.sqrt(1 - (u - 1) ** 2)}.get(k, smooth(u))
    if n == 'linear':
        return u
    return smooth(u)


def _clean(name):
    """Bounce, elastic, back and step eases are what made the original shudder: they become a plain sine ease."""
    n = name or ''
    if any(w in n for w in ('Bounce', 'Elastic', 'Back', 'step', 'Step')):
        return 'easeInOutSine'
    return n


class Curve:
    """A channel: keys [(time, [x, y, z], easing)], easing of a key = how the segment INTO it is eased."""

    def __init__(self, keys):
        self.k = sorted(keys, key=lambda a: a[0])

    def at(self, t):
        k = self.k
        if t <= k[0][0]:
            return list(k[0][1])
        if t >= k[-1][0]:
            return list(k[-1][1])
        for i in range(1, len(k)):
            if t <= k[i][0]:
                t0, v0, _ = k[i - 1]
                t1, v1, e = k[i]
                u = (t - t0) / (t1 - t0)
                e = _clean(e)
                if not e:
                    e = 'easeInOutSine' if t1 - t0 >= 0.18 else 'linear'
                f = _ease(e, u)
                return [a + (b - a) * f for a, b in zip(v0, v1)]


def rdp(pts, tol):
    """Ramer-Douglas-Peucker on [(t, [x, y, z])] with the vector's largest component error."""
    if len(pts) < 3:
        return pts
    t0, a = pts[0]
    t1, b = pts[-1]
    worst, wi = 0.0, 0
    for i in range(1, len(pts) - 1):
        t, v = pts[i]
        u = (t - t0) / (t1 - t0)
        err = max(abs(v[j] - (a[j] + (b[j] - a[j]) * u)) for j in range(3))
        if err > worst:
            worst, wi = err, i
    if worst <= tol:
        return [pts[0], pts[-1]]
    return rdp(pts[:wi + 1], tol)[:-1] + rdp(pts[wi:], tol)


def bake(curve, length, chan, loop=False):
    """Samples a curve at 20 Hz and simplifies it; None if it never leaves the rest value."""
    n = int(round(length / STEP))
    pts = []
    for i in range(n + 1):
        t = round(min(length, i * STEP), 4)
        pts.append((t, [round(x, 4) for x in curve.at(t)]))
    if all(abs(x - REST[chan]) < 1e-6 for _, v in pts for x in v):
        return None
    if loop:
        pts[-1] = (pts[-1][0], list(pts[0][1]))
    out = rdp(pts, TOL[chan])
    return {('%g' % t): {'vector': [round(x, 3) for x in v]} for t, v in out}


# --- the original animations, smoothed -------------------------------------------------------------
def convert_original(a):
    length = a.get('animation_length', 1)
    loop = a.get('loop') is True
    bones = {}
    for bone, chans in a.get('bones', {}).items():
        for ch in ('rotation', 'position', 'scale'):
            d = chans.get(ch)
            if d is None:
                continue
            if isinstance(d, list):
                d = {'0.0': {'vector': d}}
            elif 'vector' in d:
                d = {'0.0': d}
            keys = []
            for t, k in d.items():
                if t in ('lerp_mode',):
                    continue
                vec = k.get('vector') if isinstance(k, dict) else k
                if not isinstance(vec, list):
                    continue
                keys.append((float(t), [0 if isinstance(x, str) else x for x in vec], k.get('easing') if isinstance(k, dict) else None))
            if not keys:
                continue
            baked = bake(Curve(keys), length, ch, loop)
            if baked:
                bones.setdefault(bone, {})[ch] = baked
    for g in ('gun1', 'gun2'):
        bones.setdefault(g, {})['scale'] = {'0': {'vector': [0, 0, 0]}}
    out = {'animation_length': length, 'bones': bones}
    if loop:
        out['loop'] = True
    return out


# --- writing new animations ---------------------------------------------------------------------------
class Anim:
    """Poses written as keys: A.rot('arml', [(0, (0,0,0)), (0.5, (-60,0,0), 'easeOutCubic')]); sine motion with A.wave."""

    def __init__(self, name, length, loop=False):
        self.name, self.length, self.loop = name, length, loop
        self.ch = {}

    def _add(self, bone, chan, keys):
        keys = [(k[0], list(k[1]), k[2] if len(k) > 2 else 'easeInOutSine') for k in keys]
        self.ch.setdefault(bone, {})[chan] = Curve(keys)

    def rot(self, bone, keys):
        self._add(bone, 'rotation', keys)

    def pos(self, bone, keys):
        self._add(bone, 'position', keys)

    def scl(self, bone, keys):
        self._add(bone, 'scale', keys)

    def fn(self, bone, chan, f):
        """A channel from a function of time returning [x, y, z] (sampled at 20 Hz; no easing between samples)."""
        n = int(round(self.length / STEP))
        self._add(bone, chan, [(round(i * STEP, 4), f(i * STEP), 'linear') for i in range(n + 1)])

    def build(self):
        bones = {}
        for bone, chans in self.ch.items():
            for chan, curve in chans.items():
                b = bake(curve, self.length, chan, self.loop)
                if b and chan == 'rotation':                 # the poses above are written as Blockbench's preview shows them; GeckoLib turns x and y the other way in game
                    for k in b.values():
                        k['vector'][0] = round(-k['vector'][0], 3) + 0.0
                        k['vector'][1] = round(-k['vector'][1], 3) + 0.0
                if b:
                    bones.setdefault(bone, {})[chan] = b
        if self.name != 'gatling':
            for g in ('gun1', 'gun2'):
                bones.setdefault(g, {})['scale'] = {'0': {'vector': [0, 0, 0]}}
        out = {'animation_length': self.length, 'bones': bones}
        if self.loop:
            out['loop'] = True
        return out


def S(t, period, phase=0.0):
    return math.sin(2 * math.pi * (t / period + phase))


def ramp(t, a, b):
    """0 before a, 1 after b, smooth between."""
    if t <= a:
        return 0.0
    if t >= b:
        return 1.0
    return 0.5 - 0.5 * math.cos(math.pi * (t - a) / (b - a))


def hump(t, a, b, c, d):
    """0 -> 1 over a..b, 1 until c, back to 0 over c..d."""
    return ramp(t, a, b) * (1 - ramp(t, c, d))


Z3 = (0, 0, 0)
# Measured in Blockbench's preview (tools/bb_mech.py negates x and y of every rotation it loads, so it shows what the game shows; the new animations below are
# negated the same way when written): +x raises a hanging arm forward and tips the body and head back; -x leans forward and looks down. +y turns the front to
# -x (Minecraft's +yaw). Arms flare outward with arml z-, arml2 z+. Antennas flare outward with these z signs, and the hanging back rods (B..) swing forward with +x
# (B01, B2) or -x (B03, B3); the long back masts (P..) stand more upright with -x.
OUT = {'P01': -1, 'P2': 1, 'B01': 1, 'B2': -1, 'B03': 1, 'B3': -1}


def idle():
    A = Anim('idle', 3.0, loop=True)
    P = 3.0
    A.fn('body', 'position', lambda t: [0, -0.35 * (0.5 - 0.5 * math.cos(2 * math.pi * t / P)) * 2 + 0.17, 0])
    A.fn('body', 'rotation', lambda t: [0.8 * S(t, P, -0.25) , 0.6 * S(t, P * 2), 0.4 * S(t, P)])
    A.fn('head', 'rotation', lambda t: [1.2 * S(t, P, -0.1), 4.5 * S(t, P), 0])
    for side, bone, sign in (('L', 'arml', -1), ('R', 'arml2', 1)):
        A.fn(bone, 'rotation', lambda t, s=sign: [-1.4 * S(t, P, -0.15), 0, s * (1.2 + 1.2 * S(t, P, -0.25))])
    for bone, sign, ph in (('P01', 1, 0.0), ('P2', -1, 0.12), ('B01', 1, 0.2), ('B2', -1, 0.32), ('B03', 1, 0.45), ('B3', -1, 0.57)):
        A.fn(bone, 'rotation', lambda t, s=sign, p=ph: [1.2 * S(t, P, p), 0, s * 1.8 * S(t, P, p + 0.25)])
    return A


def walk():
    A = Anim('walk', 1.2, loop=True)
    P = 1.2
    A.fn('legL', 'rotation', lambda t: [22 * S(t, P), 0, 0])
    A.fn('legR', 'rotation', lambda t: [-22 * S(t, P), 0, 0])
    A.fn('legL', 'position', lambda t: [0, 1.6 * max(0.0, S(t, P)), 0])
    A.fn('legR', 'position', lambda t: [0, 1.6 * max(0.0, -S(t, P)), 0])
    A.fn('body', 'position', lambda t: [0.5 * S(t, P), 0.9 * math.cos(4 * math.pi * t / P) - 0.9, 0])
    A.fn('body', 'rotation', lambda t: [-3.5 + 1.2 * math.cos(4 * math.pi * t / P), 3.0 * S(t, P), 3.2 * S(t, P)])
    A.fn('head', 'rotation', lambda t: [1.5 * math.cos(4 * math.pi * t / P), -3.0 * S(t, P), -2.0 * S(t, P)])
    A.fn('arml', 'rotation', lambda t: [-12 * S(t, P), 0, -4 - 2 * math.cos(4 * math.pi * t / P)])
    A.fn('arml2', 'rotation', lambda t: [12 * S(t, P), 0, 4 + 2 * math.cos(4 * math.pi * t / P)])
    for bone, ph in (('P01', 0.0), ('P2', 0.0), ('B01', 0.1), ('B2', 0.1), ('B03', 0.2), ('B3', 0.2)):
        A.fn(bone, 'rotation', lambda t, s=OUT[bone], p=ph: [3.0 * S(t, P, p + 0.2), 0, s * 2.5 * S(t, P, p)])
    return A


def laser(mirror=False):
    L = 6.2
    A = Anim('laserR' if mirror else 'laser', L)
    d = -1 if mirror else 1
    sweep = lambda t: d * (-38 + 76 * ramp(t, 1.7, 4.8))
    # arms flare out and back as the cannon charges, then hang wide while it fires
    for bone, s in (('arml', -1), ('arml2', 1)):
        A.rot(bone, [(0, Z3), (0.5, (-10, 0, s * -8)), (1.6, (8, 0, s * 34), 'easeOutCubic'), (4.8, (8, 0, s * 34)), (5.7, Z3)])
    for bone in ('arml03', 'arml4'):
        A.rot(bone, [(0, Z3), (1.6, (18, 0, 0)), (4.8, (18, 0, 0)), (5.7, Z3)])
    # the body rocks back to charge, snaps forward as it fires, and carries the sweep with the head
    A.fn('body', 'rotation', lambda t: [8 * hump(t, 0.2, 1.5, 1.7, 1.8) - 7 * hump(t, 1.7, 1.9, 4.8, 5.8) + 1.5 * S(t, 0.14) * hump(t, 1.7, 1.9, 4.7, 4.9),
                                         0.35 * sweep(t) * hump(t, 1.6, 1.8, 4.8, 5.4), 0])
    A.fn('body', 'position', lambda t: [0.4 * S(t, 0.09) * hump(t, 0.4, 1.7, 1.75, 1.8) + 0.12 * S(t, 0.07) * hump(t, 1.8, 1.9, 4.7, 4.9),
                                        -1.2 * hump(t, 0.2, 1.2, 4.9, 5.8), 0.9 * hump(t, 1.7, 1.85, 1.9, 2.6)])
    A.fn('head', 'rotation', lambda t: [12 * hump(t, 0.3, 1.6, 1.7, 1.8) - 4 * hump(t, 1.7, 1.9, 4.8, 5.8) + 2 * S(t, 0.11) * hump(t, 1.7, 1.9, 4.8, 4.9),
                                         0.65 * sweep(t) * hump(t, 1.6, 1.8, 4.8, 5.4), 0])
    for bone in ('P01', 'P2', 'B01', 'B2', 'B03', 'B3'):
        raise_ = -10 if bone[0] == 'P' else 0
        A.fn(bone, 'rotation', lambda t, b=bone, r=raise_: [r * hump(t, 0.3, 1.5, 4.9, 5.9), 0, OUT[b] * (16 * hump(t, 0.3, 1.6, 4.9, 5.9) + 1.5 * S(t, 0.12) * hump(t, 1.6, 1.9, 4.8, 5.0))])
    return A


def gatling():
    L = 5.6
    A = Anim('gatling', L)
    up = lambda t: ramp(t, 0.1, 1.2)
    down = lambda t: 1 - ramp(t, 4.7, 5.5)
    hold = lambda t: up(t) * down(t)
    fire = lambda t: ramp(t, 1.2, 1.3) * (1 - ramp(t, 4.65, 4.75))
    rpm = 0.2    # a shot from each gun every 0.2 s, alternating
    for bone, s, ph in (('arml', -1, 0.0), ('arml2', 1, 0.5)):
        A.fn(bone, 'rotation', lambda t, s=s, p=ph: [72 * hold(t) - 3 * fire(t) * max(0.0, S(t, rpm, p)), 0, s * (10 * hold(t))])
        A.fn(bone, 'position', lambda t, s=s, p=ph: [0, 0, 0.9 * fire(t) * max(0.0, S(t, rpm, p + 0.25))])
    for bone in ('arml03', 'arml4'):
        A.rot(bone, [(0, Z3), (1.2, (4, 0, 0)), (4.7, (4, 0, 0)), (5.5, Z3)])
    # the guns unfold from the forearms, then their barrels spin up (integrated so the speed ramps up and winds down)
    spin = {}
    a = 0.0
    n = int(round(L / STEP))
    for i in range(n + 1):
        t = i * STEP
        speed = 1080 * ramp(t, 0.5, 1.4) * (1 - ramp(t, 4.7, 5.5))
        spin[i] = a
        a += speed * STEP
    deploy = lambda t: ramp(t, 0.15, 0.95) * (1 - ramp(t, 5.0, 5.5))
    for n_, s_ in (('1', 1), ('2', -1)):
        A.fn('gun' + n_ + '_rot', 'rotation', lambda t, s=s_: [0, s * spin[int(round(t / STEP))], 0])
        A.fn('gun' + n_, 'scale', lambda t: [deploy(t), deploy(t), deploy(t)])
        A.fn('gun' + n_, 'position', lambda t, s=s_: [0, 0.5 * max(0.0, S(t, rpm, 0.0 if s > 0 else 0.5)) * fire(t), 0])
    A.fn('body', 'rotation', lambda t: [-4 * hold(t) + 0.8 * S(t, rpm) * fire(t), 2.5 * S(t, rpm * 2) * fire(t), 1.0 * S(t, rpm * 2, 0.25) * fire(t)])
    A.fn('body', 'position', lambda t: [0.15 * S(t, rpm) * fire(t), -0.8 * hold(t), 0.3 * max(0.0, S(t, rpm / 2)) * fire(t)])
    A.fn('head', 'rotation', lambda t: [-7 * hold(t), 0, 0])
    for bone in ('P01', 'P2', 'B01', 'B2', 'B03', 'B3'):
        A.fn(bone, 'rotation', lambda t, s=OUT[bone]: [2 * S(t, rpm / 2) * fire(t), 0, s * (6 * hold(t) + 1.4 * S(t, rpm / 2, 0.3) * fire(t))])
    return A


def tesla():
    L = 6.2
    A = Anim('tesla', L)
    charge = lambda t: ramp(t, 0.1, 2.0)
    live = lambda t: charge(t) * (1 - ramp(t, 5.0, 5.9))
    zap = lambda t: ramp(t, 2.0, 2.2) * (1 - ramp(t, 4.9, 5.1))
    # crouch low, antennas open like a crown, arms spread, head up
    for bone, a in (('P01', 30), ('P2', 30), ('B01', 26), ('B2', 26), ('B03', 40), ('B3', 40)):
        lift = -12 if bone[0] == 'P' else 0
        A.fn(bone, 'rotation', lambda t, s=OUT[bone], a=a, l=lift, b=bone: [l * live(t) + 2 * S(t, 0.1) * zap(t), 0, s * (a * live(t) + 2.5 * S(t, 0.11, 0.1) * zap(t))])
    for bone, s in (('arml', -1), ('arml2', 1)):
        A.fn(bone, 'rotation', lambda t, s=s: [14 * live(t), 0, s * (58 * live(t) + 3 * S(t, 0.13) * zap(t))])
    for bone in ('arml03', 'arml4'):
        A.fn(bone, 'rotation', lambda t: [16 * live(t), 0, 0])
    A.fn('body', 'position', lambda t: [0.35 * S(t, 0.08) * zap(t) + 0.18 * S(t, 0.07) * live(t), -2.4 * ramp(t, 0.1, 1.0) * (1 - ramp(t, 5.0, 5.9)) - 0.5 * zap(t), 0])
    A.fn('body', 'rotation', lambda t: [3 * live(t) + 1.6 * S(t, 0.17) * zap(t), 2.0 * S(t, 0.4) * zap(t), 1.2 * S(t, 0.09) * zap(t)])
    A.fn('head', 'rotation', lambda t: [14 * live(t), 3 * S(t, 0.12) * zap(t), 0])
    for bone, s in (('legL', 1), ('legR', -1)):
        A.fn(bone, 'rotation', lambda t, s=s: [0, 0, s * 4 * ramp(t, 0.1, 1.0) * (1 - ramp(t, 5.0, 5.9))])
    return A


def salvo():
    L = 5.2
    A = Anim('salvo', L)
    ready = lambda t: ramp(t, 0.1, 1.2) * (1 - ramp(t, 3.7, 4.6))
    fire = lambda t: ramp(t, 1.35, 1.45) * (1 - ramp(t, 3.6, 3.7))
    kick = lambda t, ph: max(0.0, S(t, 0.4, ph)) * fire(t)       # a missile leaves each rod pair every 0.4 s, offset
    fwd = {'B01': 1, 'B2': 1, 'B03': -1, 'B3': -1}               # the sign of x that swings each back rod forward
    for bone, ph in (('B01', 0.0), ('B2', 0.0), ('B03', 0.5), ('B3', 0.5)):
        A.fn(bone, 'rotation', lambda t, b=bone, p=ph: [fwd[b] * (44 * ready(t) - 7 * kick(t, p)), 0, OUT[b] * 8 * ready(t)])
    for bone in ('P01', 'P2'):
        A.fn(bone, 'rotation', lambda t, b=bone: [-16 * ready(t), 0, OUT[b] * 12 * ready(t)])
    for bone, s in (('arml', -1), ('arml2', 1)):
        A.fn(bone, 'rotation', lambda t, s=s: [28 * ready(t), 0, s * 24 * ready(t)])
    for bone in ('arml03', 'arml4'):
        A.fn(bone, 'rotation', lambda t: [22 * ready(t), 0, 0])
    A.fn('body', 'rotation', lambda t: [9 * ready(t) - 2.0 * fire(t) * (1 + S(t, 0.4)) / 2, 0, 0])
    A.fn('body', 'position', lambda t: [0, -0.6 * ready(t), 0.5 * ready(t) + 0.35 * fire(t) * max(0.0, S(t, 0.2))])
    A.fn('head', 'rotation', lambda t: [6 * ready(t), 0, 0])
    return A


def emp():
    L = 4.2
    A = Anim('emp', L)
    # 0..1.5 s: crouch and pull the arms in; 1.5 s: slam out; then settle
    for bone, s in (('arml', -1), ('arml2', 1)):
        A.rot(bone, [(0, Z3), (1.3, (42, 0, s * -26), 'easeInOutSine'), (1.5, (-14, 0, s * 52), 'easeOutExpo'), (2.1, (-8, 0, s * 38)), (3.4, Z3)])
    for bone in ('arml03', 'arml4'):
        A.rot(bone, [(0, Z3), (1.3, (30, 0, 0)), (1.5, (-6, 0, 0), 'easeOutExpo'), (3.4, Z3)])
    A.rot('body', [(0, Z3), (1.3, (9, 0, 0)), (1.5, (-12, 0, 0), 'easeOutExpo'), (1.75, (-5, 0, 0)), (2.5, (-5, 0, 0)), (3.5, Z3)])
    A.pos('body', [(0, Z3), (1.3, (0, -2.6, 0.4)), (1.5, (0, -3.6, -0.6), 'easeOutExpo'), (1.8, (0, -2.4, -0.2)), (3.5, Z3)])
    A.rot('head', [(0, Z3), (1.3, (-16, 0, 0)), (1.5, (8, 0, 0), 'easeOutExpo'), (3.3, Z3)])
    for bone in ('P01', 'P2', 'B01', 'B2', 'B03', 'B3'):
        o = OUT[bone]
        A.rot(bone, [(0, Z3), (1.3, (0, 0, o * -4)), (1.5, (-8 if bone[0] == 'P' else 0, 0, o * 34), 'easeOutExpo'), (2.0, (-4 if bone[0] == 'P' else 0, 0, o * 22)), (3.5, Z3)])
    A.fn('body', 'rotation', lambda t: [0, 0, 1.4 * S(t, 0.1) * hump(t, 0.3, 1.3, 1.45, 1.5)])
    return A


NEW = [idle, walk, lambda: laser(False), lambda: laser(True), gatling, tesla, salvo, emp]


def main():
    src = json.load(gzip.open(ORIGINAL))
    data = src['animations']
    for fname in ('mechbehemoth.animation.json', 'mb02.animation.json'):
        out = {k: convert_original(v) for k, v in data.items()}
        if not fname.startswith('mechbehemoth'):
            for v in out.values():                       # the second form (mb02.geo) has no guns
                for g in ('gun1', 'gun2'):
                    v['bones'].pop(g, None)
        if fname.startswith('mechbehemoth'):
            for make in NEW:
                a = make()
                out[a.name] = a.build()
        doc = {'format_version': src.get('format_version', '1.8.0'), 'animations': out}
        path = os.path.join(RES, fname)
        with open(path, 'w') as f:
            json.dump(doc, f, separators=(',', ':'))
        print(fname, os.path.getsize(path) // 1024, 'KB', len(out), 'animations')


if __name__ == '__main__':
    main()
