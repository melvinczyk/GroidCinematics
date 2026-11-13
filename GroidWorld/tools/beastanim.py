#!/usr/bin/env python3
"""Clip authoring for the gem-fed beasts (docs/GEMFED_OVERHAUL.md): poses keyed with GeckoLib easings, follow-through down bone chains, additive
loops, and planted feet (two-bone leg IK in the side plane, so a body that dips, rears or lunges keeps its feet where they stand).

    from beastanim import Rig, Clip
    rig = Rig(geo_path, idle_clip)                 # bind pivots + the idle's first frame (the pose every clip leaves from and returns to)
    c = Clip(rig, 1.6)
    c.key(0.4, 'Torso', rot=[-12, 0, 0], ease='easeInOutSine')          # offsets from the idle pose
    c.chain(['Tail', 'Tail2', 'Tail3', 'Tail4'], [(0.4, [0, 30, 0]), (0.7, [0, -45, 0], 'easeInQuart')], lag=0.05, grow=1.15)
    c.plant(['R_tight', 'R_leg', 'R_foot'])                           # after the body is keyed
    A['name'] = c.build()

Conventions (Bedrock/GeckoLib files): +x rotation swings a hanging limb back (toward +z) and tips a body's top forward; the front is -z;
position z+ is back. An easing on a key shapes the segment arriving at it (GeckoLib); keys are linear (GeckoLib drops easings on catmullrom keys).
"""
import json
import math

EASE_ARG = {'easeInBack': 1, 'easeOutBack': 1, 'easeInOutBack': 1, 'easeInElastic': 1, 'easeOutElastic': 1, 'easeInOutElastic': 1}


def _base(name, arg):
    n = name.lower()
    if 'sine' in n:
        return lambda t: 1 - math.cos(t * math.pi / 2)
    if 'quad' in n:
        return lambda t: t ** 2
    if 'cubic' in n:
        return lambda t: t ** 3
    if 'quart' in n:
        return lambda t: t ** 4
    if 'quint' in n:
        return lambda t: t ** 5
    if 'expo' in n:
        return lambda t: 0 if t == 0 else 2 ** (10 * t - 10)
    if 'circ' in n:
        return lambda t: 1 - math.sqrt(max(0.0, 1 - t * t))
    if 'back' in n:
        k = (arg if arg is not None else 1) * 1.70158
        return lambda t: t * t * ((k + 1) * t - k)
    if 'elastic' in n:
        b = arg if arg is not None else 1
        return lambda t: 1 - math.cos(t * math.pi / 2) ** 3 * math.cos(t * b * math.pi)
    if 'bounce' in n:
        return lambda t: t ** 2
    return lambda t: t


def ease(name, arg, t):
    """GeckoLib's EasingType: easeIn = f, easeOut = 1 - f(1 - t), easeInOut = halves."""
    if not name or name == 'linear':
        return t
    f = _base(name, arg)
    if name.startswith('easeInOut'):
        return f(2 * t) / 2 if t < 0.5 else 1 - f((1 - t) * 2) / 2
    if name.startswith('easeOut'):
        return 1 - f(1 - t)
    return f(t)


def first(channel):
    """A Bedrock channel's value at t = 0."""
    if isinstance(channel, list):
        return list(channel)
    if 'vector' in channel and not any(k[0].isdigit() for k in channel):
        return list(channel['vector'])
    k = sorted((k for k in channel if k[0].isdigit()), key=float)[0]
    v = channel[k]
    if isinstance(v, list):
        return list(v)
    for f in ('post', 'pre', 'vector'):
        if f in v:
            return list(v[f]['vector'] if isinstance(v[f], dict) else v[f])
    return [0, 0, 0]


def prune(keys, tol):
    """Drops linear keys that the straight line between their kept neighbours reproduces within tol (sampled IK and sines are dense)."""
    ts = sorted(keys)
    if len(ts) < 3:
        return keys
    kept = [ts[0]]
    for i in range(1, len(ts) - 1):
        a, b = kept[-1], ts[i + 1]
        ok = keys[ts[i]][1] in (None, 'linear') and keys[b][1] in (None, 'linear')
        if ok:
            va, vb = keys[a][0], keys[b][0]
            for t in ts:
                if a < t < b:
                    u = (t - a) / (b - a)
                    if any(abs(va[j] + (vb[j] - va[j]) * u - keys[t][0][j]) > tol for j in range(3)):
                        ok = False
                        break
        if not ok:
            kept.append(ts[i])
    kept.append(ts[-1])
    return {t: keys[t] for t in kept}


class Rig:
    """The bind pivots of a geo file and the idle's first frame."""

    def __init__(self, geo_path, idle):
        g = json.load(open(geo_path))['minecraft:geometry'][0]
        self.pivot = {b['name']: b.get('pivot', [0, 0, 0]) for b in g['bones']}
        self.parent = {b['name']: b.get('parent') for b in g['bones']}
        self.idle = idle

    def rest(self, bone, chan):
        b = self.idle['bones'].get(bone, {})
        return first(b[chan]) if chan in b else ([1, 1, 1] if chan == 'scale' else [0, 0, 0])


class Clip:
    def __init__(self, rig, length, loop=False, full=True):
        """loop: True (a cycle), 'hold' (hold_on_last_frame) or False (play once). full: every bone the idle animates and this clip does not is held at the idle's first frame (a clip played alone, in place of the
        idle, would otherwise drop those bones to the bind pose)."""
        self.rig, self.length, self.loop, self.full = rig, length, loop, full
        self.ch = {}            # bone -> chan -> {t: (vec, ease, arg)}

    # ---- keys

    def key(self, t, bone, rot=None, pos=None, scale=None, ease='easeInOutSine', arg=None, absolute=False):
        """rot/pos are offsets from the idle pose (scale multiplies) unless absolute."""
        t = round(min(max(t, 0), self.length), 4)
        for chan, v in (('rotation', rot), ('position', pos), ('scale', scale)):
            if v is None:
                continue
            r = self.rig.rest(bone, chan)
            if not absolute:
                v = [r[i] * v[i] for i in range(3)] if chan == 'scale' else [r[i] + v[i] for i in range(3)]
            self.ch.setdefault(bone, {}).setdefault(chan, {})[t] = (list(v), ease, arg if arg is not None else EASE_ARG.get(ease))

    def keys(self, bone, seq, chan='rot', **kw):
        """seq: [(t, vec) or (t, vec, ease) or (t, vec, ease, arg)]."""
        for k in seq:
            e = k[2] if len(k) > 2 else kw.get('ease', 'easeInOutSine')
            a = k[3] if len(k) > 3 else None
            self.key(k[0], bone, **{chan: k[1]}, ease=e, arg=a, absolute=kw.get('absolute', False))

    def chain(self, bones, seq, lag=0.05, grow=1.0, settle=0.0, chan='rot'):
        """The same motion down a chain (neck, tail, wing), each bone {lag} s after the one before and {grow}x as large (whips build toward the
        tip); settle > 0 adds an overshoot past each bone's last key that comes back over {settle} s."""
        for i, b in enumerate(bones):
            g = grow ** i
            sh = lag * i
            out = []
            for k in seq:
                out.append((k[0] + sh if k[0] > 0 else k[0], [x * g for x in k[1]]) + tuple(k[2:]))
            self.keys(b, out, chan)
            if settle and seq:
                t, v = out[-1][0], out[-1][1]
                prev = out[-2][1] if len(out) > 1 else [0, 0, 0]
                over = [v[j] + (v[j] - prev[j]) * 0.18 for j in range(3)]
                self.keys(b, [(t + settle * 0.4, over, 'easeOutQuad'), (t + settle, v, 'easeInOutSine')], chan)

    def bend(self, bones, seq, weights=None, lag=0.04, chan='rot'):
        """A total bend shared down a chain (base to tip by {weights}, default tapering), each bone {lag} s after the one before: a neck or
        tail curves instead of every joint turning the full amount."""
        n = len(bones)
        w = weights or [2 * (n - i) / (n * (n + 1)) for i in range(n)]
        for i, b in enumerate(bones):
            out = [((k[0] + lag * i) if k[0] > 0 else k[0], [x * w[i] for x in k[1]]) + tuple(k[2:]) for k in seq]
            self.keys(b, out, chan)

    def osc(self, bone, amp, period, t0=0.0, t1=None, phase=0.0, chan='rotation', step=None):
        """Adds a sine on top of whatever the channel does from t0 to t1 (breathing, trembling, a looping sway); sampled into keys."""
        t1 = self.length if t1 is None else t1
        self._layers = getattr(self, '_layers', [])
        self._layers.append((bone, chan, amp, period, t0, t1, phase, step or min(period / 8, 0.1)))

    # ---- evaluation (as GeckoLib plays it)

    def value(self, bone, chan, t):
        keys = self._full(bone, chan)
        ts = sorted(keys)
        if t <= ts[0]:
            return list(keys[ts[0]][0])
        for a, b in zip(ts, ts[1:]):
            if a <= t <= b:
                va, (vb, e, arg) = keys[a][0], keys[b]
                u = 0 if b == a else ease(e, arg, (t - a) / (b - a))
                return [va[i] + (vb[i] - va[i]) * u for i in range(3)]
        return list(keys[ts[-1]][0])

    def _full(self, bone, chan):
        keys = dict(self.ch.get(bone, {}).get(chan, {}))
        r = self.rig.rest(bone, chan)
        if 0 not in keys:
            keys[0] = (r, 'linear', None)
        if self.length not in keys:
            keys[self.length] = (keys[0][0] if self.loop is True else r, 'easeInOutSine', None)
        return keys

    # ---- planted feet

    def plant(self, leg, body='body', step=0.05, feet=None, sole=True, toe=None):
        """Two-bone IK in the side plane for leg = [thigh, shin, foot]: whatever the body (and every bone between it and the thigh) does, the
        ankle stays where the idle puts it, the knee bending the way it does at rest. feet(t) -> (dy, dz) moves the ankle target (a step).
        sole: the foot keeps its idle angle to the ground; toe(t) adds to the foot's pitch (a toe-off or a reach)."""
        thigh, shin, foot = leg
        P = self.rig.pivot
        chainup = []
        b = self.rig.parent[thigh]
        while b is not None:
            chainup.append(b)
            if b == body:
                break
            b = self.rig.parent[b]
        l1 = (P[shin][1] - P[thigh][1], P[shin][2] - P[thigh][2])
        l2 = (P[foot][1] - P[shin][1], P[foot][2] - P[shin][2])
        L1, L2 = math.hypot(*l1), math.hypot(*l2)
        a1 = math.degrees(math.atan2(l1[1], -l1[0]))          # angle from straight down toward the back
        a2 = math.degrees(math.atan2(l2[1], -l2[0]))

        def fk(t, ev):
            """hip and ankle (y, z) and the parents' summed pitch."""
            pitch = 0.0
            pt = list(P[thigh][1:])
            for bb in chainup:          # thigh up to body: rotate the hip about each parent's pivot, then its position
                rx = ev(bb, 'rotation', t)[0]
                px = ev(bb, 'position', t)
                pv = P[bb]
                dy, dz = pt[0] - pv[1], pt[1] - pv[2]
                r = math.radians(rx)                           # +x: a downward vector turns toward +z
                ny = dy * math.cos(r) - dz * math.sin(r)
                nz = dy * math.sin(r) + dz * math.cos(r)
                pt = [pv[1] + ny + px[1], pv[2] + nz + px[2]]
                pitch += rx
            return pt, pitch

        def ev_idle(bb, chan, t):
            return self.rig.rest(bb, chan)

        def ev_clip(bb, chan, t):
            return self.value(bb, chan, t)

        # the idle's ankle: its hip, its thigh/shin angles
        hip0, pitch0 = fk(0, ev_idle)
        th0, sh0, ft0 = (self.rig.rest(x, 'rotation')[0] for x in leg)
        A1 = math.radians(a1 + pitch0 + th0)
        A2 = math.radians(a2 + pitch0 + th0 + sh0)
        ank0 = (hip0[0] - L1 * math.cos(A1) - L2 * math.cos(A2), hip0[1] + L1 * math.sin(A1) + L2 * math.sin(A2))
        knee_back = (a2 + sh0) < (a1 + th0) or True                    # which way the knee bends: as at rest
        bend = 1 if (sh0 + a2) - (th0 + a1) < 0 else -1

        n = max(2, int(round(self.length / step)))
        for i in range(n + 1):
            t = round(self.length * i / n, 4)
            hip, pitch = fk(t, ev_clip)
            fy, fz = feet(t) if feet else (0, 0)
            ty, tz = ank0[0] + fy, ank0[1] + fz
            dy, dz = hip[0] - ty, tz - hip[1]                       # down and back from the hip to the ankle
            d = max(1e-6, min(math.hypot(dy, dz), L1 + L2 - 1e-4))
            base = math.degrees(math.atan2(dz, dy))
            c1 = max(-1, min(1, (L1 * L1 + d * d - L2 * L2) / (2 * L1 * d)))
            k1 = math.degrees(math.acos(c1))
            c2 = max(-1, min(1, (L1 * L1 + L2 * L2 - d * d) / (2 * L1 * L2)))
            k2 = 180 - math.degrees(math.acos(c2))
            th_abs = base - bend * k1                                   # the thigh leans opposite the knee's bend
            sh_abs = th_abs + bend * k2
            th = th_abs - a1 - pitch
            sh = sh_abs - th_abs - (a2 - a1)
            ft = ft0 - (pitch + th + sh - (pitch0 + th0 + sh0)) if sole else self.value(foot, 'rotation', t)[0]
            if toe:
                ft += toe(t)
            for bone, x in ((thigh, th), (shin, sh), (foot, ft)):
                r = self.value(bone, 'rotation', t) if (bone in self.ch and 'rotation' in self.ch[bone]) else self.rig.rest(bone, 'rotation')
                self.ch.setdefault(bone, {}).setdefault('_ik', {})[t] = ([x, r[1], r[2]], 'linear', None)
        for bone in leg:
            self.ch[bone]['rotation'] = self.ch[bone].pop('_ik')

    # ---- output

    def build(self):
        bones = {}
        layers = getattr(self, '_layers', [])
        if self.full:
            for b, chans in self.rig.idle['bones'].items():
                for chan in chans:
                    if chan in ('rotation', 'position', 'scale') and chan not in self.ch.get(b, {}) and not any(l[0] == b and l[1] == chan for l in layers):
                        self.ch.setdefault(b, {})[chan] = {}
        for b in set(self.ch) | {l[0] for l in layers}:
            for chan in set(self.ch.get(b, {})) | {l[1] for l in layers if l[0] == b}:
                keys = self._full(b, chan)
                mine = [l for l in layers if l[0] == b and l[1] == chan]
                if mine:
                    ts = set(keys)
                    for (_, _, amp, per, t0, t1, ph, st) in mine:
                        x = t0
                        while x <= t1 + 1e-6:
                            ts.add(round(x, 4))
                            x += st
                    base = {t: self.value(b, chan, t) for t in ts}
                    for (_, _, amp, per, t0, t1, ph, st) in mine:
                        for t in ts:
                            if t0 - 1e-6 <= t <= t1 + 1e-6:
                                # faded in and out over a quarter period so the layer never jumps
                                w = min(1, (t - t0) / (per / 4), (t1 - t) / (per / 4)) if not (self.loop is True and t0 == 0 and t1 == self.length) else 1
                                s = math.sin(2 * math.pi * ((t - t0) / per + ph)) * max(0, w)
                                base[t] = [base[t][i] + amp[i] * s for i in range(3)]
                    keys = {t: (base[t], 'linear', None) for t in ts}
                keys = prune(keys, 0.25 if chan == 'rotation' else 0.08)
                out = {}
                for t in sorted(keys):
                    v, e, arg = keys[t]
                    k = {'vector': [round(x, 3) for x in v]}
                    if e and e != 'linear':
                        k['easing'] = e
                        if arg is not None:
                            k['easingArgs'] = [arg]
                    out['%g' % round(t, 4)] = k
                bones.setdefault(b, {})[chan] = out
        bones = {b: v for b, v in bones.items() if b in self.rig.pivot}     # only bones the geo has (a missing name fails silently in game)
        a = {'animation_length': self.length, 'bones': bones}
        if self.loop is True:
            a['loop'] = True
        elif self.loop == 'hold':          # a pose the code holds (knocked down, dead)
            a['loop'] = 'hold_on_last_frame'
        return a
