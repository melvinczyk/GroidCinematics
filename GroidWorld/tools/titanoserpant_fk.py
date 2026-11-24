#!/usr/bin/env python3
"""Titanoserpant's added move clips (docs/beasts/CALAMITY_REDO.md): plain keyframes on its own bones, same method as vissiyah_fk.py; the mod's clips and the
other generated g_ clips are untouched (build() replaces only the keys defined here).

    python tools/titanoserpant_fk.py            # writes the clips into animations/kotm/kom/titanoserpant.animation.json
    python tools/titanoserpant_fk.py --check

Stance: every bone at 0. Rear back = upperbody/neck/upperneck/head x negative; the jaw (lowerjaw) opens with x positive; tail bones swing with x.
"""
import json
import os
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fk_polish import polish
import numpy as np
import fk_joints

HERE = os.path.dirname(os.path.abspath(__file__))
ANIM = os.path.join(HERE, '..', 'src/main/resources/assets/groidcinematics/animations/kotm/kom/titanoserpant.animation.json')
FPS = 40
BONES = ('upperbody', 'lowerbody', 'neck', 'upperneck', 'head', 'lowerjaw', 'left_arm', 'right_arm', 'llowerarm', 'rlowerarm', 'left_leg', 'right_leg',
         'tail', 'tail2', 'tail3', 'tail4', 'tail5', 'tail6', 'tail7', 'tail8', 'lowerbody.pos', 'upperbody.pos', 'llowerfoot', 'lfoot', 'rlowerleg', 'rfoot', 'body', 'body.pos', 'neck.pos')
ZERO = {b: [0, 0, 0] for b in BONES}
HITS = {}


BODY_PIVOT = np.array([-8.0, 56.0, 56.0])     # the body bone's pivot (geo)
NECK_BASE = np.array([-8.0, 54.0, -6.0])      # where the neck bone sits: the front of the body, but the neck is a child of the ROOT, so it must be carried by hand
FOOT = np.array([0.0, 0.0, 104.0])            # the hind feet's ground point: the body pitches about it so the hind legs stay planted


def bodyp(a, dy=0.0):
    """Pitch the WHOLE body (upper and lower half, arms, legs, tail turn together about the hind feet: nothing can tear apart) by a degrees (-a raises the chest)
    and carry the neck's base with the chest. Returns the keys: body, body.pos and neck.pos. Never turn upperbody and lowerbody against each other: they are siblings
    with pivots 100 units apart, and unequal turns tear the body in half (the first Undertow did exactly that)."""
    R = fk_joints.rot(a, 0, 0)
    t = FOOT - (BODY_PIVOT + R @ (FOOT - BODY_PIVOT)) + np.array([0, dy, 0])
    neck = (BODY_PIVOT + R @ (NECK_BASE - BODY_PIVOT) + t) - NECK_BASE
    sg = fk_joints.POS_SIGN
    return {'body': [a, 0, 0], 'body.pos': list(np.round(t / sg, 3)), 'neck.pos': list(np.round(neck / sg, 3))}


def legs_for(a):
    """The hind thighs counter-turn against the body's pitch so the feet stay under the hips."""
    return -0.8 * a


def P(t, snap=False, **b):
    d = {}
    for k, v in b.items():
        k = k.replace('_pos', '.pos')
        d[k] = [v, 0, 0] if isinstance(v, (int, float)) else list(v)
    return t, d, snap


def sample(L, poses):
    used = {b for _, d, _ in poses for b in d}
    zero = {b: [0, 0, 0] for b in used}
    state = {k: list(v) for k, v in zero.items()}
    keys = [(0.0, {k: list(v) for k, v in state.items()}, False)]
    for t, d, snap in poses:
        for k, v in d.items():
            state[k] = list(v)
        keys.append((t, {k: list(v) for k, v in state.items()}, snap))
    keys.append((L, {k: list(v) for k, v in zero.items()}, False))
    out = {}
    n = int(round(L * FPS))
    for i in range(n + 1):
        t = L * i / n
        j = min(max(k for k in range(len(keys)) if keys[k][0] <= t + 1e-9), len(keys) - 2)
        (t0, a, _), (t1, b, snap) = keys[j], keys[j + 1]
        u = 0.0 if t1 <= t0 else min(1.0, max(0.0, (t - t0) / (t1 - t0)))
        e = u ** 3 if snap else u * u * (3 - 2 * u)
        for bone in a:
            v = [a[bone][c] + (b[bone][c] - a[bone][c]) * e for c in range(3)]
            name, ch = (bone[:-4], 'position') if bone.endswith('.pos') else (bone, 'rotation')
            out.setdefault(name, {}).setdefault(ch, {})['%.4f' % t] = {'vector': [round(x, 3) for x in v]}
    return out


def clip(L, *poses):
    # no fk_polish here: its overshoot turns `body` and `body.pos` by themselves while the neck's carried position is not, which tears the neck off the chest
    return {'animation_length': L, 'bones': sample(L, sorted(poses, key=lambda p: p[0]))}


def hold(t0, t1, a, b, amp, step=0.1):
    """A living hold: the pose drifts from a to b while the named bones tremble by +-amp about it."""
    def v3(x):
        return [x, 0, 0] if isinstance(x, (int, float)) else list(x)
    out, i, t = [], 0, t0
    while t < t1 + 1e-9:
        u = (t - t0) / max(1e-9, t1 - t0)
        sgn = 1 if i % 2 else -1
        d = {}
        for k in set(a) | set(b):
            va, vb = v3(a.get(k, b.get(k))), v3(b.get(k, a.get(k)))
            base = [va[c] + (vb[c] - va[c]) * u for c in range(3)]
            m = v3(amp.get(k, 0))
            d[k] = [base[c] + sgn * m[c] for c in range(3)]
        out.append(P(t, **d))
        i, t = i + 1, t + step
    return out


def sweep(t0, t1, bone, turns, y_amp, x0=0, step=0.1):
    """The bone's head circles: its yaw (y) goes round `turns` times between t0 and t1 (a whirlpool being stirred) about a fixed pitch x0."""
    import math
    out, t = [], t0
    while t < t1 + 1e-9:
        u = (t - t0) / max(1e-9, t1 - t0)
        out.append(P(t, **{bone: [x0, y_amp * math.sin(u * turns * 2 * math.pi), y_amp * .35 * math.cos(u * turns * 2 * math.pi)]}))
        t += step
    return out


def sway(t0, t1, period, **amp):
    """Smooth side-to-side: each named bone turns about y (or its own [x, y, z] amplitude) as a sine of `period` s, each bone `lag` later than the last (a wave down the tail)."""
    import math
    out, t = [], t0
    names = list(amp)
    while t < t1 + 1e-9:
        d = {}
        for n, k in enumerate(names):
            a = amp[k]
            a = a if isinstance(a, (list, tuple)) else [0, a, 0]
            env = math.sin(math.pi * min(1.0, (t - t0) / max(1e-9, t1 - t0))) ** 0.6      # eased in and out: no pop where the sway starts and ends
            ph = env * math.sin(2 * math.pi * (t - t0) / period - n * 0.55)
            d[k] = [a[0] * ph, a[1] * ph, a[2] * ph]
        out.append(P(t, **d))
        t += 0.05
    return out


def attacks():
    c = {}
    # Undertow (2.6 s): it rears up (the whole body pitches about the hind feet, chest rising, jaw opening, arms flung out; 0-0.85 s), holds a beat with a tremble, DRIVES its
    # head into the ground at 1.0 s (the whirlpool opens), grinds the snout round while the hind legs shuffle the body round the pit and the tail sweeps (1.0-1.5 s), then heaves up
    # at 1.5 s as the geyser bursts and roars. Body parts never turn against each other (bodyp): the neck chain is absolute (it hangs off the root), everything else rides the body.
    def P2(t, snap, a, dy=0, **k):
        d = dict(bodyp(a, dy))
        for kk, v in k.items():
            d[kk] = v
        # the hind legs counter-turn against the pitch; the caller's left_leg / right_leg are extra on top of that
        for leg in ('left_leg', 'right_leg'):
            ex = d.get(leg, 0)
            ex = ex if isinstance(ex, (list, tuple)) else [ex, 0, 0]
            d[leg] = [legs_for(a) + ex[0], ex[1], ex[2]]
        return P(t, snap, **d)

    crouch = dict(left_leg=[-24, 0, -8], right_leg=[-24, 0, 8], llowerfoot=40, rlowerleg=40, lfoot=-18, rfoot=-18)
    drive = dict(left_leg=[16, 0, -5], right_leg=[16, 0, 5], llowerfoot=-10, rlowerleg=-10, lfoot=10, rfoot=10)
    up = dict(neck=-34, upperneck=-24, head=-27, lowerjaw=30, left_arm=[-40, 0, -30], right_arm=[-40, 0, 30], llowerarm=-24, rlowerarm=-24, tail=8, tail2=9, tail3=9, tail4=8, **crouch)
    down = dict(neck=24, upperneck=20, head=22, lowerjaw=6, left_arm=[-26, 0, -16], right_arm=[-26, 0, 16], llowerarm=-14, rlowerarm=-14, tail=-8, tail2=-9, tail3=-8, tail4=-6, **drive)
    heave = dict(neck=-16, upperneck=-12, head=-15, lowerjaw=30, left_arm=[-34, 0, -26], right_arm=[-34, 0, 26], llowerarm=-16, rlowerarm=-16, tail=4, tail2=5, tail3=5,
                 left_leg=[-18, 0, 0], right_leg=[-18, 0, 0], llowerfoot=26, rlowerleg=26, lfoot=-10, rfoot=-10)
    c['g_undertow'] = clip(2.6,
                           P2(0.3, False, -6, -1, neck=-8, head=-8, lowerjaw=8, tail=3, left_leg=[-10, 0, 0], right_leg=[-10, 0, 0], llowerfoot=14, rlowerleg=14, left_arm=[-12, 0, -8], right_arm=[-12, 0, 8]),
                           P2(0.85, False, -24, -3, **up),
                           *[P2(t, False, -24 + (1.2 if i % 2 else -1.2), -3, **dict(up, head=-27 + (2.0 if i % 2 else -2.0))) for i, t in enumerate((0.88, 0.93, 0.98))],
                           P2(1.0, True, 18, -2, **down),
                           # the grind: the head circles, the hind legs shuffle in turn, the hips twist and the tail sweeps round the pit (eased in and out)
                           *sweep(1.1, 1.5, 'head', 1.5, 8, x0=22),
                           *sway(1.05, 1.55, 0.5, tail=8, tail2=10, tail3=12, tail4=14, tail5=14),
                           *hold(1.05, 1.5, dict(left_leg=[22, 0, 0], right_leg=[-16, 0, 0], llowerfoot=-8, rlowerleg=26), dict(left_leg=[-16, 0, 0], right_leg=[22, 0, 0], llowerfoot=26, rlowerleg=-8), dict(lfoot=5, rfoot=5), step=0.15),
                           P2(1.55, True, -12, -2, **heave),
                           *hold(1.6, 2.0, dict(neck=-16, upperneck=-12, head=-15, lowerjaw=30), dict(neck=-9, upperneck=-8, head=-10, lowerjaw=28), dict(head=2, lowerjaw=3)),
                           *sway(1.6, 2.25, 0.8, tail=5, tail2=7, tail3=8, tail4=9),
                           P(2.3, neck=-2, upperneck=-2, head=-3, lowerjaw=6, **{'body': [0, 0, 0], 'body.pos': [0, 0, 0], 'neck.pos': [0, 0, 0]}, left_arm=[-8, 0, -6], right_arm=[-8, 0, 6], llowerarm=0, rlowerarm=0,
                             left_leg=0, right_leg=0, llowerfoot=0, rlowerleg=0, lfoot=0, rfoot=0, tail=0, tail2=0, tail3=0, tail4=0, tail5=0))
    HITS['g_undertow'] = (1.0, 1.55)

    # Tide Cage (4.0 s): the game drives it round the quarry in a circle (the quarry on its LEFT, so it turns left all the way) while this clip slithers: a low crouch
    # (0-0.3 s), then the body swings in a wave from the neck to the tail tip, the four legs stride in a walking order, the body leans into the turn and the head stays
    # turned in on the quarry (0.3-2.9 s; a water wall rises behind it every few steps). At 2.9 s it stops and rears (the walls close in), and at 3.45 s it drives its head
    # down with the jaws open (the cage bursts), then settles.
    import math

    def stride(t0, t1, period, amp_leg=22, amp_arm=18):
        out, t = [], t0
        while t < t1 + 1e-9:
            env = math.sin(math.pi * min(1.0, (t - t0) / max(1e-9, t1 - t0))) ** 0.5
            ph = 2 * math.pi * (t - t0) / period
            l, r = math.sin(ph), math.sin(ph + math.pi)
            a_l, a_r = math.sin(ph + math.pi * 0.5), math.sin(ph + math.pi * 1.5)     # front legs a quarter step behind the hind legs (a walking order)
            out.append(P(t, left_leg=[env * amp_leg * l, 0, -4], right_leg=[env * amp_leg * r, 0, 4],
                         llowerfoot=env * 18 * max(0, -l), rlowerleg=env * 18 * max(0, -r), lfoot=-env * 10 * l, rfoot=-env * 10 * r,
                         left_arm=[env * amp_arm * a_l, 0, -10], right_arm=[env * amp_arm * a_r, 0, 10], llowerarm=-env * 14 * max(0, a_l), rlowerarm=-env * 14 * max(0, a_r)))
            t += 0.05
        return out

    def lean_in(t0, t1, roll, look):
        """Leans the body into the left turn (body z) and keeps the head turned in on the quarry (neck, upperneck, head y), eased in and out."""
        out, t = [], t0
        while t < t1 + 1e-9:
            e = math.sin(math.pi * min(1.0, (t - t0) / max(1e-9, t1 - t0))) ** 0.4
            out.append(P(t, body=[0, 0, roll * e], body_pos=[0, 0, 0], neck_pos=[0, 0, 0], neck=[4 * e, look * 0.4 * e, 0], upperneck=[2 * e, look * 0.35 * e, 0], head=[6 * e, look * 0.25 * e, 0], lowerjaw=6 * e))
            t += 0.1
        return out

    rear = dict(neck=-30, upperneck=-22, head=-24, lowerjaw=34, left_arm=[-36, 0, -26], right_arm=[-36, 0, 26], llowerarm=-20, rlowerarm=-20, tail=6, tail2=7, tail3=7, tail4=6,
                left_leg=[-22, 0, -8], right_leg=[-22, 0, 8], llowerfoot=34, rlowerleg=34, lfoot=-14, rfoot=-14)
    slam = dict(neck=20, upperneck=17, head=20, lowerjaw=34, left_arm=[-22, 0, -16], right_arm=[-22, 0, 16], llowerarm=-12, rlowerarm=-12, tail=-7, tail2=-8, tail3=-7, tail4=-5,
                left_leg=[14, 0, -5], right_leg=[14, 0, 5], llowerfoot=-8, rlowerleg=-8, lfoot=8, rfoot=8)
    c['g_tide_cage'] = clip(4.0,
                            P2(0.3, False, 4, -2, neck=10, upperneck=6, head=4, lowerjaw=4, left_leg=[12, 0, -6], right_leg=[12, 0, 6], llowerfoot=-6, rlowerleg=-6),
                            *lean_in(0.35, 2.85, -7, 26),
                            *stride(0.35, 2.85, 0.62),
                            *sway(0.35, 2.85, 1.24, tail=4, tail2=5, tail3=6, tail4=6, tail5=6, tail6=5, tail7=4),     # one slow wave per two strides; the bones add (36 degrees at the tip)
                            P2(3.2, False, -20, -3, **rear),
                            *[P2(t, False, -20 + (1.2 if i % 2 else -1.2), -3, **dict(rear, head=-24 + (2.0 if i % 2 else -2.0))) for i, t in enumerate((3.26, 3.32, 3.38))],
                            P2(3.45, True, 16, -2, **slam),
                            *hold(3.5, 3.7, dict(neck=20, upperneck=17, head=20, lowerjaw=30), dict(neck=16, upperneck=14, head=15, lowerjaw=20), dict(head=2, lowerjaw=3)),
                            P(3.85, neck=2, upperneck=2, head=2, lowerjaw=4, **{'body': [0, 0, 0], 'body.pos': [0, 0, 0], 'neck.pos': [0, 0, 0]}, left_arm=[-6, 0, -4], right_arm=[-6, 0, 4],
                              llowerarm=0, rlowerarm=0, left_leg=0, right_leg=0, llowerfoot=0, rlowerleg=0, lfoot=0, rfoot=0, tail=0, tail2=0, tail3=0, tail4=0, tail5=0, tail6=0, tail7=0))
    HITS['g_tide_cage'] = (3.45,)
    return c


def build():
    data = json.load(open(ANIM))
    new = attacks()
    for k in [k for k in data['animations'] if k in new]:
        del data['animations'][k]
    data['animations'].update(new)
    json.dump(data, open(ANIM, 'w'), separators=(',', ':'))
    return new


if __name__ == '__main__':
    if '--check' in sys.argv:
        for k, v in attacks().items():
            print(k, v['animation_length'], 'hits', HITS.get(k))
    else:
        n = build()
        print('wrote %d clips: %s' % (len(n), ' '.join(n)))
