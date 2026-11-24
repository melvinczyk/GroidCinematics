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

HERE = os.path.dirname(os.path.abspath(__file__))
ANIM = os.path.join(HERE, '..', 'src/main/resources/assets/groidcinematics/animations/kotm/kom/titanoserpant.animation.json')
FPS = 40
BONES = ('upperbody', 'lowerbody', 'neck', 'upperneck', 'head', 'lowerjaw', 'left_arm', 'right_arm', 'llowerarm', 'rlowerarm', 'left_leg', 'right_leg',
         'tail', 'tail2', 'tail3', 'tail4', 'tail5', 'tail6', 'tail7', 'tail8', 'lowerbody.pos', 'upperbody.pos', 'llowerfoot', 'lfoot', 'rlowerleg', 'rfoot')
ZERO = {b: [0, 0, 0] for b in BONES}
HITS = {}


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
    return {'animation_length': L, 'bones': sample(L, polish(list(poses), ZERO, L))}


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
    # Undertow (2.6 s): it rears up with the jaw opening and the arms flung out (0-0.85 s), holds a beat with a tremble, DRIVES its head into the ground at 1.0 s
    # (the whirlpool opens), grinds the snout round in a circle while the body bows over it (1.0-1.5 s), then heaves the head up at 1.5 s as the geyser bursts and roars.
    # legs (a leg bone: +x kicks it back, -x swings it forward; a shin (llowerfoot/rlowerleg): +x folds the foot back; an arm: -x forward, +x back)
    legs_crouch = dict(left_leg=[-42, 0, -10], right_leg=[-42, 0, 10], llowerfoot=52, rlowerleg=52, lfoot=-22, rfoot=-22)
    legs_drive = dict(left_leg=[26, 0, -6], right_leg=[26, 0, 6], llowerfoot=-14, rlowerleg=-14, lfoot=14, rfoot=14)
    up = dict(upperbody=-36, neck=-30, upperneck=-26, head=-34, lowerjaw=30, left_arm=[-44, 0, -32], right_arm=[-44, 0, 32], llowerarm=-24, rlowerarm=-24, lowerbody_pos=[0, -6, 0], lowerbody=8,
              tail=8, tail2=9, tail3=9, tail4=8, **legs_crouch)
    down = dict(upperbody=26, neck=22, upperneck=20, head=28, lowerjaw=6, left_arm=[-24, 0, -16], right_arm=[-24, 0, 16], llowerarm=-14, rlowerarm=-14, lowerbody_pos=[0, -4, 0], lowerbody=-12,
                tail=-8, tail2=-9, tail3=-8, tail4=-6, **legs_drive)
    heave = dict(upperbody=-14, neck=-12, upperneck=-12, head=-20, lowerjaw=34, left_arm=[-34, 0, -26], right_arm=[-34, 0, 26], llowerarm=-16, rlowerarm=-16, lowerbody_pos=[0, -2, 0], lowerbody=2,
                 tail=4, tail2=5, tail3=5, left_leg=-30, right_leg=-30, llowerfoot=36, rlowerleg=36, lfoot=-14, rfoot=-14)
    c['g_undertow'] = clip(2.6,
                           P(0.3, upperbody=-8, lowerbody_pos=[0, -2, 0], head=-8, lowerjaw=8, tail=3, left_leg=-16, right_leg=-16, llowerfoot=20, rlowerleg=20, left_arm=[-14, 0, -8], right_arm=[-14, 0, 8]),
                           P(0.85, **up),
                           *hold(0.88, 0.98, up, up, dict(head=2.4, upperbody=1.4, lowerjaw=2, left_arm=[2, 0, 0], right_arm=[2, 0, 0], left_leg=3, right_leg=-3)),
                           P(1.0, True, **down),
                           # the grind: the hips twist and the tail sweeps round while the hind legs shuffle the body round the pit (left and right out of step)
                           *sweep(1.1, 1.5, 'head', 1.5, 16, x0=28),
                           *sway(1.05, 1.55, 0.5, lowerbody=[3, 10, 0], tail=8, tail2=10, tail3=12, tail4=14, tail5=14),
                           *hold(1.05, 1.5, dict(left_leg=26, right_leg=-18, llowerfoot=-10, rlowerleg=30), dict(left_leg=-18, right_leg=26, llowerfoot=30, rlowerleg=-10), dict(lfoot=6, rfoot=6), step=0.15),
                           P(1.55, True, **heave),
                           *hold(1.6, 2.0, dict(upperbody=-14, neck=-12, head=-20, lowerjaw=34, left_leg=-30, right_leg=-30), dict(upperbody=-9, neck=-8, head=-12, lowerjaw=30, left_leg=-12, right_leg=-12), dict(head=2, lowerjaw=3, upperbody=1)),
                           *sway(1.6, 2.25, 0.8, lowerbody=[0, 3, 0], tail=5, tail2=7, tail3=8, tail4=9),
                           P(2.3, upperbody=-2, neck=-2, head=-3, lowerjaw=6, lowerbody_pos=[0, 0, 0], lowerbody=0, left_arm=[-8, 0, -6], right_arm=[-8, 0, 6], llowerarm=0, rlowerarm=0,
                             left_leg=0, right_leg=0, llowerfoot=0, rlowerleg=0, lfoot=0, rfoot=0, tail=0, tail2=0, tail3=0, tail4=0, tail5=0))
    HITS['g_undertow'] = (1.0, 1.55)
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
