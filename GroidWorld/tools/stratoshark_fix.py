#!/usr/bin/env python3
"""Stratoshark: fix the originals' idle / swim / attack (docs/beasts/ANTARCHY.md, "Stratoshark wings").

What was wrong (read from the file, seen in Blockbench): the right-hand wings played the LEFT wings' angles (swim: both sides -67.5 to +82.5, so the right
wings beat the other way and hung under the body while the left ones stood up; attack: all eight wings the left's values; idle: right_wing_back with the
left's sign), the swim was a 4-second drift with the body pitching to 40 degrees and lunging 23 px, and the wings beat once every 4 seconds.

What it is now (front -z; wing z: 0 level, negative raises a LEFT wing, mirrored on the right; +x on `shark` dips the nose):
  idle    a hover: a slow, deep beat (1.6 s), body bobbing against it, tail trailing.
  swim    a flight beat (0.8 s): downstroke fast and swept forward, upstroke slower and folded, the outer segment trailing the inner by a beat, the back pair a
          beat behind the front, the torso rolling and the tail travelling a wave, the head riding steady against the body's nod.
  attack  the same bites and lunge as before; its wings mirrored and shaped: cocked up, a hard downstroke on the lunge, swept back for the bite.
Run from GroidWorld/:  python tools/stratoshark_fix.py
"""
import json
import math
import os


F = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'groidcinematics', 'animations', 'antarchy', 'stratoshark.animation.json')
WINGS = ['wing', 'wing2', 'wing_back', 'wing_back2']


def ck(t0, T, n=None):
    n = n or max(8, int(T * 20))
    return [T * i / n for i in range(n + 1)]


def track(T, fn, n=None):
    ts = ck(0, T, n)
    return {('%g' % round(t, 4)): {'post': {'vector': [round(x, 3) for x in fn(t)]}, 'lerp_mode': 'catmullrom'} for t in ts}


def beat(T, mid, amp, outer_mid, outer_amp, lag, back_lag, sweep):
    """Per-bone rotation functions of a left wing set; right = mirrored (z and y negated)."""
    def inner(t, back):
        p = 2 * math.pi * t / T - back
        # downstroke (cos from +1 down to -1 reads as 'up' -> 'down') faster than the up: warp the phase
        w = p + 0.35 * math.sin(p)
        c = math.cos(w)
        z = mid - amp * c                       # c = 1: raised (negative z), c = -1: lowered
        y = sweep * math.sin(p - 0.6)           # swept forward on the downstroke, back on the up
        x = 4 * math.sin(p - 0.3)
        return [x, y, z]

    def outer(t, back):
        p = 2 * math.pi * t / T - back - lag
        w = p + 0.35 * math.sin(p)
        return [0, 0, outer_mid - outer_amp * math.cos(w)]
    return inner, outer


def wings(T, mid, amp, omid, oamp, lag, back_lag, sweep, A):
    inner, outer = beat(T, mid, amp, omid, oamp, lag, back_lag, sweep)
    out = {}
    for side, s in (('left', 1), ('right', -1)):
        for name, back in (('wing', 0.0), ('wing_back', back_lag)):
            out['%s_%s' % (side, name)] = {'rotation': track(T, lambda t, b=back, s=s: (lambda v: [v[0], v[1] * s, v[2] * s])(inner(t, b)))}
            out['%s_%s2' % (side, name)] = {'rotation': track(T, lambda t, b=back, s=s: (lambda v: [v[0], v[1] * s, v[2] * s])(outer(t, b)))}
    return out


def body(T, A, nod, bob, tail_amp, yaw, name):
    def ph(t, lag=0.0):
        return 2 * math.pi * t / T - lag
    out = {}
    out['shark'] = {'rotation': track(T, lambda t: [nod * math.cos(ph(t, 0.5)), 0, 2.0 * math.sin(ph(t, 1.2))]),
                    'position': track(T, lambda t: [0, -bob * math.cos(ph(t, 0.6)), 0])}
    out['torso'] = {'rotation': track(T, lambda t: [0.6 * nod * math.cos(ph(t, 0.9)), yaw * 0.4 * math.sin(ph(t, 1.0)), 1.5 * math.sin(ph(t, 1.6))])}
    out['tail'] = {'rotation': track(T, lambda t: [tail_amp * 0.6 * math.cos(ph(t, 1.0)), yaw * math.sin(ph(t, 1.5)), 0])}
    out['tail2'] = {'rotation': track(T, lambda t: [tail_amp * math.cos(ph(t, 1.9)), yaw * 1.5 * math.sin(ph(t, 2.4)), 0])}
    out['head'] = {'rotation': track(T, lambda t: [-0.7 * nod * math.cos(ph(t, 0.5)) + (4 if name == 'swim' else 0), -yaw * 0.3 * math.sin(ph(t, 1.0)), 0])}
    out['right_fin'] = {'rotation': track(T, lambda t: [0, 0, -(10 + 6 * math.sin(ph(t, 0.4)))])}
    out['left_fin'] = {'rotation': track(T, lambda t: [0, 0, 10 + 6 * math.sin(ph(t, 0.4))])}
    return out


def attack(A):
    a = A['attack']
    B = a['bones']

    def v(x):
        return x['post']['vector'] if isinstance(x, dict) and 'post' in x else (x['vector'] if isinstance(x, dict) else x)

    # wing poses, left side, at the attack's own keys (0.1667 cock, 0.375 lunge, 0.5 bite, 0.5833 follow-through, 1.0 settle)
    inner = {0.0: [0, 0, -47.5], 0.1667: [-8, -10, -62], 0.2917: [-8, -10, -62], 0.375: [10, 24, 38], 0.4583: [10, 24, 38], 0.5: [14, 30, 10], 0.5833: [8, 18, -20], 1.0: [0, 0, -47.5]}
    outer = {0.0: [0, 0, -40], 0.1667: [0, 0, -25], 0.2917: [0, 0, -25], 0.375: [0, 0, 22], 0.4583: [0, 0, 22], 0.5: [0, 0, 40], 0.5833: [0, 0, 5], 1.0: [0, 0, -40]}
    for side, s in (('left', 1), ('right', -1)):
        for name, lag in (('wing', 0.0), ('wing_back', 0.04)):
            B['%s_%s' % (side, name)] = {'rotation': {('%g' % (t + lag)): {'post': {'vector': [p[0], p[1] * s, p[2] * s]}, 'lerp_mode': 'catmullrom'} for t, p in inner.items()}}
            B['%s_%s2' % (side, name)] = {'rotation': {('%g' % (t + lag + 0.05)): {'post': {'vector': [p[0], p[1] * s, p[2] * s]}, 'lerp_mode': 'catmullrom'} for t, p in outer.items()}}
            # keep the end on the clip's length
            for k in ('', '2'):
                ch = B['%s_%s%s' % (side, name, k)]['rotation']
                ch.pop('1.04', None); ch.pop('1.09', None); ch.pop('1.05', None)
                ch['1'] = {'post': {'vector': ([0, 0, -47.5 * s] if not k else [0, 0, -40 * s])}, 'lerp_mode': 'catmullrom'}
                ch.setdefault('0', {'post': {'vector': ([0, 0, -47.5 * s] if not k else [0, 0, -40 * s])}, 'lerp_mode': 'catmullrom'})
                B['%s_%s%s' % (side, name, k)]['rotation'] = dict(sorted(ch.items(), key=lambda kv: float(kv[0])))


def main():
    d = json.load(open(F))
    A = d['animations']
    for n in ('idle', 'swim'):
        T = 1.6 if n == 'idle' else 0.8
        mid, amp = (-11.25, 36.25) if n == 'idle' else (-8, 46)
        A[n]['animation_length'] = T
        A[n]['loop'] = True
        B = A[n]['bones']
        B.update(wings(T, mid, amp, -22 if n == 'idle' else -14, 18 if n == 'idle' else 26, 0.9, 0.35, 5 if n == 'idle' else 14, A))
        B.update(body(T, A, 2.0 if n == 'idle' else 3.0, 1.2 if n == 'idle' else 2.0, 8 if n == 'idle' else 11, 7 if n == 'idle' else 9, n))
    for n, mx in (('idle', 18), ('swim', 30)):   # the originals' idle held the jaw 45 degrees open: a gape. Breathing now, wider on the swim.
        T = A[n]['animation_length']
        A[n]['bones']['jaw'] = {'rotation': track(T, lambda t, mx=mx, T=T: [4 + mx * 0.5 * (1 - math.cos(2 * math.pi * t / T * (1 if n == 'idle' else 2))) * (0.5 if n == 'idle' else 0.4), 0, 0])}
    attack(A)
    json.dump(d, open(F, 'w'), indent=1)
    print('ok')


if __name__ == '__main__':
    main()
