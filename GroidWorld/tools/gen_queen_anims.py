#!/usr/bin/env python3
"""The Queen's gem-fed overhaul clips (docs/GEMFED_OVERHAUL.md, the Queen). Her body is the King's rig (same bones, root `Queen`), so the chain
helpers come from tools/gen_king_anims.py; the clips are her own. Adds the clips below to queen.animation.json, replacing its own on a rerun.

    python3 tools/gen_queen_anims.py [clip ...]
    python3 tools/bb_antarchy.py gif <out dir> queen <clip> [...]

Air clips are written over `fly` (its first frame is their rest), ground clips over `idle`. Signs as in gen_king_anims: +x lowers a forward chain
(necks) and lifts a backward one (tail); +y turns a neck toward the R side and the tail toward the L side; body +x pitches the nose down, +z rolls
the top toward the L side; wings: lift + up, sweep + forward.
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from beastanim import Rig, Clip  # noqa: E402
from gen_king_anims import neck, tail, wings, wpose, plant_both, NECK, JAW, TAIL, LEG  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
ANIM = os.path.join(RES, 'animations', 'antarchy', 'queen.animation.json')
GEO = os.path.join(RES, 'geo', 'antarchy', 'queen.geo.json')

OWN = []


def clip(name, air=False):
    def deco(f):
        OWN.append((name, f, air))
        return f
    return deco


def legs_hang(c, t, swing=0.0):
    """Legs hanging in flight, a little swing with the beat."""
    for s in 'LR':
        th, sh, ft = LEG[s]
        c.key(t, th, rot=[-22 + swing, 0, 0], ease='linear')
        c.key(t, sh, rot=[34 + swing * 0.7, 0, 0], ease='linear')
        c.key(t, ft, rot=[38 + swing, 0, 0], ease='linear')


# ------------------------------------------------------------------ signature attacks

@clip('horizon_dive', air=True)
def horizon_dive(rig):
    """Event Horizon: she does not stoop like a hawk, she falls like a stone her own gravity is pulling down. Belly first, the four wings held up
    in a high V that shivers in the rush of air, the three necks curled down onto the target below, the tail raised behind; a slow roll."""
    T = 0.8
    c = Clip(rig, T, loop=True)
    for i in range(9):
        t = T * i / 8
        ph = 2 * math.pi * i / 8
        c.key(t, 'body', rot=[8 + 2 * math.sin(ph), 0, 4 * math.sin(ph / 2 * 2)], ease='linear')
        for s in 'LR':
            for b, v in wpose(rig, 'U', s, 0.9, 62 + 4 * math.sin(ph * 2), -8, -10 + 6 * math.sin(ph * 2 + 1)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
            for b, v in wpose(rig, 'L', s, 0.7, 48 + 4 * math.sin(ph * 2 + 0.7), -14, -6 + 5 * math.sin(ph * 2 + 1.6)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
        for k, s in enumerate('CLR'):
            c.key(t, NECK[s][0], rot=[26, 0, 0], ease='linear')
            c.key(t, NECK[s][1], rot=[14 + 2 * math.sin(ph + k), 0, 0], ease='linear')
            c.key(t, NECK[s][2], rot=[10, 0, 0], ease='linear')
            c.key(t, NECK[s][3], rot=[-18, 0, 0], ease='linear')
            c.key(t, JAW[s], rot=[10 + 4 * math.sin(ph * 2 + k), 0, 0], ease='linear')
        for j, b in enumerate(TAIL):
            c.key(t, b, rot=[16 if j == 0 else 6, 5 * math.sin(ph + 0.9 * j), 0], ease='linear')
        legs_hang(c, t, -10)
    return c


@clip('horizon_impact')
def horizon_impact(rig):
    """The landing of Event Horizon (impact 0.12 s): the body hits belly first and drives low, the wings slap down flat onto the ground on both
    sides, the necks whip down past the strike and recoil, the tail cracks; then she heaves herself up, wings dragging, and shakes it off."""
    c = Clip(rig, 2.0)
    c.keys('body', [(0.0, [0, 10, 0]), (0.12, [0, -14, 0], 'easeInQuart'), (0.35, [0, -11, 0], 'easeOutQuad'), (0.9, [0, -12, 0]),
                    (1.4, [0, -2, 0], 'easeInOutCubic'), (2.0, [0, 0, 0])], chan='pos')
    c.keys('body', [(0.0, [8, 0, 0]), (0.12, [-4, 0, 0], 'easeInQuart'), (0.3, [3, 0, 0]), (0.9, [2, 0, 0]), (1.4, [-3, 0, 0]), (1.6, [0, 0, 3]),
                    (1.75, [0, 0, -3]), (2.0, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.0, 0.9, 60, -8), (0.12, 1.0, -40, 10, 'easeInQuart'), (0.35, 1.0, -34, 8, 'easeOutQuad'), (0.9, 0.9, -30, 6),
                          (1.4, 0.5, 10, 0, 'easeInOutCubic'), (2.0, 0, 0, 0)])
        wings(c, 'L', s, [(0.0, 0.7, 45, -14), (0.14, 1.0, -36, 12, 'easeInQuart'), (0.4, 1.0, -30, 10, 'easeOutQuad'), (0.95, 0.8, -26, 6),
                          (1.5, 0.4, 6, 0, 'easeInOutCubic'), (2.0, 0, 0, 0)])
    for s in 'CLR':
        neck(c, s, [(0.0, [26, 0, 0]), (0.15, [34, 0, 0], 'easeInQuart'), (0.4, [-10, 0, 0], 'easeOutCubic'), (0.9, [4, 0, 0]),
                    (1.4, [-8, 0, 0]), (2.0, [0, 0, 0])], lag=0.03, grow=1.1)
    tail(c, [(0.0, [14, 0, 0]), (0.16, [-22, 0, 0], 'easeInQuart'), (0.45, [-14, 0, 0], 'easeOutQuad'), (1.4, [4, 0, 0]), (2.0, [0, 0, 0])],
         lag=0.05, grow=1.15)
    for s in 'LR':
        c.plant(LEG[s], feet=lambda t: (max(0.0, (0.12 - t) * 120), 0.0) if t < 0.12 else (0.0, 0.0))
    return c


@clip('void_maw')
def void_maw(rig):
    """Void Maw, the black (centre) head: it rears back high and its jaw unhinges, far past a bite, while the side heads turn out of its way;
    it lunges down and forward (contact 0.85 s) and the jaw snaps shut on the spot it leaves a hole in; then it pulls back, chewing."""
    c = Clip(rig, 1.7)
    neck(c, 'C', [(0.25, [-20, 0, 0], 'easeOutQuad'), (0.6, [-26, 0, 0]), (0.85, [36, 0, 0], 'easeInQuart'), (1.05, [30, 0, 0], 'easeOutQuad'),
                  (1.4, [6, 0, 0]), (1.7, [0, 0, 0])], lag=0.02, grow=1.05)
    c.keys(JAW['C'], [(0.25, [20, 0, 0]), (0.6, [58, 0, 0], 'easeOutCubic'), (0.8, [60, 0, 0]), (0.86, [0, 0, 0], 'easeInQuart'),
                      (1.15, [12, 0, 0]), (1.3, [2, 0, 0]), (1.45, [10, 0, 0]), (1.7, [0, 0, 0])])
    for s, yaw in (('L', -22), ('R', 22)):
        neck(c, s, [(0.3, [-12, yaw, 0]), (0.85, [-8, yaw * 1.2, 0]), (1.4, [0, yaw * 0.3, 0]), (1.7, [0, 0, 0])], lag=0.04)
    c.keys('Torso', [(0.3, [-6, 0, 0]), (0.6, [-8, 0, 0]), (0.85, [12, 0, 0], 'easeInQuart'), (1.7, [0, 0, 0])])
    c.keys('body', [(0.6, [0, 2, 3]), (0.85, [0, -4, -6], 'easeInQuart'), (1.7, [0, 0, 0])], chan='pos')
    for s in 'LR':
        wings(c, 'U', s, [(0.3, 0.4, 20, 0), (0.85, 0.5, 10, 12, 'easeInQuart'), (1.7, 0, 0, 0)])
    tail(c, [(0.6, [10, 0, 0]), (0.9, [-10, 0, 0], 'easeOutQuad'), (1.7, [0, 0, 0])], lag=0.06, grow=1.1)
    plant_both(c)
    return c


@clip('tidal_lock')
def tidal_lock(rig):
    """Tidal Lock, for whoever is at her flank or behind: the tail winds round to her fire (L) side and sweeps the whole way across behind her to
    the frost (R) side (contact 0.65 to 1.0 s), whatever it touches dragged round with it; the hips throw it and the heads counter the twist."""
    c = Clip(rig, 1.9)
    tail(c, [(0.4, [6, 46, 0], 'easeInOutCubic'), (0.55, [8, 50, 0]), (0.8, [2, -6, 0], 'easeInQuad'), (1.0, [0, -50, 0], 'easeOutQuad'),
             (1.2, [4, -54, 0]), (1.9, [0, 0, 0])], lag=0.05, grow=1.2)
    c.keys('body', [(0.4, [0, -20, 0], 'easeInOutCubic'), (0.55, [0, -22, 0]), (1.0, [0, 24, 0], 'easeOutQuad'), (1.2, [0, 22, 0]), (1.9, [0, 0, 0])])
    c.keys('Torso', [(0.4, [0, 10, 0]), (1.0, [0, -12, 0], 'easeOutQuad'), (1.9, [0, 0, 0])])
    for s in 'CLR':
        neck(c, s, [(0.4, [-6, 12, 0]), (1.0, [-4, -14, 0], 'easeOutQuad'), (1.9, [0, 0, 0])], lag=0.04)
    for s in 'LR':
        wings(c, 'U', s, [(0.4, 0.35, 15, 0), (1.0, 0.5, 20, 0), (1.9, 0, 0, 0)])
    plant_both(c)
    return c


@clip('twelve_hours_cast', air=True)
def twelve_hours_cast(rig):
    """Twelve Hours, cast from a hover: the wings spread wide and freeze mid-beat, the three heads rise and point up at the sky, then turn
    together in one slow circle (the hand of the clock that sweeps the shards round the target); the tail ticks round with it in four steps."""
    c = Clip(rig, 2.4)
    for s in 'LR':
        wings(c, 'U', s, [(0.3, 1.0, 30, 6, 'easeOutCubic'), (0.5, 1.0, 34, 6), (2.0, 1.0, 34, 6)])
        wings(c, 'L', s, [(0.35, 1.0, 20, 4, 'easeOutCubic'), (0.55, 1.0, 22, 4), (2.0, 1.0, 22, 4)])
    circle = [(0.5, [-30, 0, 0], 'easeOutCubic')]
    for i in range(1, 7):
        a = 2 * math.pi * i / 6
        circle.append((0.5 + 0.25 * i, [-30 + 10 * math.cos(a) - 10, 18 * math.sin(a), 0], 'linear'))
    circle += [(2.4, [0, 0, 0], 'easeInOutSine')]
    for s in 'CLR':
        neck(c, s, circle, lag=0.04)
        c.keys(JAW[s], [(0.5, [16, 0, 0]), (2.0, [16, 0, 0]), (2.4, [0, 0, 0])])
    for i in range(4):
        t = 0.6 + 0.35 * i
        tail(c, [(t, [4, 20 - 13 * i, 0], 'easeOutBack'), (t + 0.3, [4, 20 - 13 * i, 0])], lag=0.02)
    tail(c, [(2.4, [0, 0, 0])])
    c.keys('body', [(0.3, [-6, 0, 0]), (2.0, [-6, 0, 0]), (2.4, [0, 0, 0])])
    c.keys('body', [(0.3, [0, 2, 0]), (2.0, [0, 3, 0]), (2.4, [0, 0, 0])], chan='pos')
    for t in (0.5, 2.0):
        legs_hang(c, t, -6)
    return c


@clip('wing_shear', air=True)
def wing_shear(rig):
    """Wing Shear, a low pass: she banks hard onto her fire (L) side and the L upper wing comes down and forward like a blade across the ground
    in front of her (contact 0.45 to 0.65 s), the R wings thrown high for balance; she rolls back level as she passes."""
    c = Clip(rig, 1.3)
    c.keys('body', [(0.25, [0, 0, -8], 'easeOutQuad'), (0.5, [4, 0, 34], 'easeInQuart'), (0.75, [2, 0, 30]), (1.3, [0, 0, 0])])
    wings(c, 'U', 'L', [(0.25, 1.0, 45, -30, 'easeOutQuad'), (0.5, 1.0, -45, 55, 'easeInQuart'), (0.7, 1.0, -40, 62, 'easeOutQuad'), (1.0, 1.0, -10, 20)])
    wings(c, 'L', 'L', [(0.3, 1.0, 25, -10), (0.55, 1.0, -30, 30, 'easeInQuart'), (1.0, 1.0, -5, 10)])
    wings(c, 'U', 'R', [(0.25, 1.0, -10, 0), (0.5, 1.0, 70, -20, 'easeOutQuad'), (1.0, 1.0, 20, -5)])
    wings(c, 'L', 'R', [(0.3, 1.0, -5, 0), (0.55, 1.0, 55, -10, 'easeOutQuad'), (1.0, 1.0, 15, -3)])
    for s in 'CLR':
        neck(c, s, [(0.25, [0, 6, 0]), (0.5, [14, -10, 0], 'easeInQuart'), (1.3, [0, 0, 0])], lag=0.04)
    tail(c, [(0.3, [0, -10, 0]), (0.6, [-6, 16, 0], 'easeOutQuad'), (1.3, [0, 0, 0])], lag=0.06, grow=1.1)
    legs_hang(c, 0.5, 8)
    return c


def main():
    d = json.load(open(ANIM))
    A = d['animations']
    ground, air = Rig(GEO, A['idle']), Rig(GEO, A['fly'])
    only = set(sys.argv[1:])
    for name, f, is_air in OWN:
        if only and name not in only:
            continue
        A[name] = f(air if is_air else ground).build()
    json.dump(d, open(ANIM, 'w'), separators=(',', ':'))
    print(len(OWN), 'clips:', ' '.join(n for n, _, _ in OWN))


if __name__ == '__main__':
    main()
