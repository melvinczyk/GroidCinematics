#!/usr/bin/env python3
"""Grugantuar's added clips (docs/beasts/KOTM_OVERHAUL.md): plain keyframes on the mod's own bones, in the style of its own attacks.

The mod's animations are NEVER replaced: this file only adds clips under new `g_` names to the shipped animation file. Grugantuar stands upright (stance: every
bone at 0). Bones used are exactly those the mod's own clips key: upper_body, head, left/right_arm (x rotation: -127 is overhead, as in its attack2 smash;
position y/z drives them down into the ground), the legs (only as its k_stomp keys them: x -55 with z +-10 lifts one), the rails and their lids (k_mortar).

    python tools/grugantuar_fk.py            # writes the clips into animations/kotm/grug/grugantuar.animation.json
    python tools/grugantuar_fk.py --check

P(t, snap, bone=[x,y,z] | x, bone_pos=[x,y,z]): what a pose does not name keeps its last value; `snap` accelerates INTO the pose (a blow lands at speed).
"""
import json
import os
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from fk_polish import polish

HERE = os.path.dirname(os.path.abspath(__file__))
ANIM = os.path.join(HERE, '..', 'src/main/resources/assets/groidcinematics/animations/kotm/grug/grugantuar.animation.json')
FPS = 40
ZERO = {b: [0, 0, 0] for b in ('upper_body', 'head', 'left_arm', 'right_arm', 'upper_body.pos', 'left_arm.pos', 'right_arm.pos')}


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


HITS = {}


def hit(name, *ts):
    HITS[name] = ts


def attacks():
    c = {}
    # Pile Driver: both fists up with the body leant back (as its attack2), then driven into the ground three times, harder each time (0.9, 1.5, 2.1 s), a last great blow at 2.9 s.
    up = dict(upper_body=-17, left_arm=-128, right_arm=-128, head=-8, left_arm_pos=[0, -1, -0.6], right_arm_pos=[0, -1, -0.6])
    dn = lambda k: dict(upper_body=30 + 5 * k, left_arm=-38, right_arm=-38, head=12, left_arm_pos=[0, -4.9, -2.9], right_arm_pos=[0, -4.9, -2.9])
    c['g_pile_driver'] = clip(3.8, P(0.5, **up), P(0.9, True, **dn(0)), P(1.15, **up), P(1.5, True, **dn(1)), P(1.75, **up), P(2.1, True, **dn(2)),
                              P(2.45, upper_body=-28, left_arm=-150, right_arm=-150, head=-14, left_arm_pos=[0, 1, 0], right_arm_pos=[0, 1, 0]),
                              P(2.9, True, upper_body=46, left_arm=-30, right_arm=-30, head=18, left_arm_pos=[0, -6, -4], right_arm_pos=[0, -6, -4]),
                              P(3.4, upper_body=10, left_arm=-10, right_arm=-10, head=4, left_arm_pos=[0, 0, 0], right_arm_pos=[0, 0, 0]))
    hit('g_pile_driver', 0.9, 1.5, 2.1, 2.9)
    # Siege Stride: three great stamps, right, left, right (0.7, 1.4, 2.1 s), the leg lifted as its k_stomp lifts it, the body riding up on the lift and down on the landing.
    def lift(side):
        s = 1 if side == 'right' else -1
        return {side + '_leg': [-55, 0, 10 * s], 'upper_body': [-6, 0, -10 * s], 'upper_body_pos': [0, 2, 0], 'head': -15,
                'left_arm': [-30, 0, -40 * s], 'right_arm': [-30, 0, 40 * s]}
    def land(side):
        return {side + '_leg': [0, 0, 0], 'upper_body': [3, 0, 0], 'upper_body_pos': [0, -1.8, 0], 'head': 4, 'left_arm': [0, 0, 0], 'right_arm': [0, 0, 0]}
    def lp(t, d, snap=False):
        return P(t, snap, **d)
    c['g_siege_stride'] = clip(3.2, lp(0.35, lift('right')), lp(0.7, land('right'), True), lp(1.05, lift('left')), lp(1.4, land('left'), True),
                               lp(1.75, lift('right')), lp(2.1, land('right'), True), lp(2.7, dict(upper_body=[0, 0, 0], upper_body_pos=[0, 0, 0], head=0)))
    hit('g_siege_stride', 0.7, 1.4, 2.1)
    # Slag Sweep: the body wound round to the right with the fist back (0.7 s), then swung across the whole front at 1.0 s; molten slag follows the fist.
    c['g_slag_sweep'] = clip(2.4, P(0.7, upper_body=[-6, 40, 0], right_arm=[-70, 0, 0], left_arm=[-20, 0, 0], head=[0, 25, 0]),
                             P(1.0, True, upper_body=[8, -48, 0], right_arm=[-95, 0, 0], left_arm=[-30, 0, 0], head=[0, -28, 0], right_arm_pos=[0, 3, -5]),
                             P(1.5, upper_body=[4, -30, 0], right_arm=[-60, 0, 0], head=[0, -15, 0]))
    hit('g_slag_sweep', 1.0)
    # Carpet Bombardment: the rails raised and the lids thrown open (as k_mortar), the body kicking back with each of the seven shells (one every 4 ticks from 0.8 s).
    p = [P(0.45, upper_body=-4, right_rail=[24.5, 0, 10], left_rail=[24.5, 0, -10], right_top_lid=[0, 0, 58], left_top_lid=[0, 0, -58], head=-8)]
    for i in range(7):
        t = 0.8 + i * 0.4
        p += [P(t, True, upper_body=-7, upper_body_pos=[0, -1.6, 0]), P(t + 0.2, upper_body=-3, upper_body_pos=[0, 0, 0])]
    p += [P(3.9, upper_body=-4, right_top_lid=[0, 0, 58], left_top_lid=[0, 0, -58])]
    c['g_carpet_bomb'] = clip(4.5, *p)
    hit('g_carpet_bomb', *[0.8 + i * 0.4 for i in range(7)])
    # Enrage (replaces the spawn clip it used as a roar): rocks back with its arms flung wide and the rails and lids thrown open, shudders through the roar (0.5-1.3 s), then drives both fists into the ground at 1.5 s.
    sh = [P(0.5 + 0.1 * i, upper_body=[-14 + (3 if i % 2 else -3), 0, 0], head=[-22 + (3 if i % 2 else -3), 0, 0], upper_body_pos=[0, 0.4 * (-1) ** i, 0]) for i in range(9)]
    c['g_enrage'] = clip(2.4, P(0.3, upper_body=-14, head=-22, left_arm=[-30, 0, -50], right_arm=[-30, 0, 50], right_rail=[24.5, 0, 10], left_rail=[24.5, 0, -10],
                                right_top_lid=[0, 0, 58], left_top_lid=[0, 0, -58]), *sh,
                         P(1.5, True, upper_body=40, head=16, left_arm=[-40, 0, -10], right_arm=[-40, 0, 10], left_arm_pos=[0, -4.9, -2.9], right_arm_pos=[0, -4.9, -2.9],
                           right_top_lid=[0, 0, 0], left_top_lid=[0, 0, 0], right_rail=[0, 0, 0], left_rail=[0, 0, 0]),
                         P(2.0, upper_body=8, head=2, left_arm=[-10, 0, 0], right_arm=[-10, 0, 0], left_arm_pos=[0, 0, 0], right_arm_pos=[0, 0, 0]))
    hit('g_enrage', 1.5)
    # Hammerfall (2.8 s): the fists brought down one after the other, left, right, left, right (0.6, 1.1, 1.6, 2.1 s), the body driving into each.
    q = []
    for i in range(4):
        L = i % 2 == 0
        a, b = ('left_arm', 'right_arm') if L else ('right_arm', 'left_arm')
        t = 0.6 + 0.5 * i
        q += [P(t - 0.25, **{a: -128, b: -20, 'upper_body': -10, 'head': -8}),
              P(t, True, **{a: -38, b: -20, 'upper_body': 28 + 4 * i, 'head': 12, a + '_pos': [0, -4.9, -2.9]}),
              P(t + 0.15, **{a + '_pos': [0, 0, 0]})]
    c['g_hammerfall'] = clip(2.9, *q)
    hit('g_hammerfall', 0.6, 1.1, 1.6, 2.1)
    # Iron March (3.0 s): five stamps, right, left, right, left, right (0.5, 0.95, 1.4, 1.85, 2.3 s), quicker and heavier than the Siege Stride.
    seq = []
    for i in range(5):
        side = 'right' if i % 2 == 0 else 'left'
        sg = 1 if side == 'right' else -1
        t = 0.5 + 0.45 * i
        seq += [P(t - 0.2, **{side + '_leg': [-55, 0, 10 * sg], 'upper_body': [-6, 0, -10 * sg], 'upper_body_pos': [0, 2, 0], 'head': -12}),
                P(t, True, **{side + '_leg': [0, 0, 0], 'upper_body': [4, 0, 0], 'upper_body_pos': [0, -2.2, 0], 'head': 5})]
    c['g_iron_march'] = clip(3.0, *seq)
    hit('g_iron_march', *[0.5 + 0.45 * i for i in range(5)])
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
