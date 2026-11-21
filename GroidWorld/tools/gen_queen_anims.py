#!/usr/bin/env python3
"""The Queen's gem-fed overhaul clips (docs/beasts/GEMFED.md, the Queen). Her body is the King's rig (same bones, root `Queen`), so the chain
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
from gen_king_anims import neck, tail, wings, wpose, plant_both, NECK, JAW, TAIL, LEG, stride, toe  # noqa: E402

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
    tail(c, [(0.4, [-8, 46, 0], 'easeInOutCubic'), (0.55, [-12, 50, 0]), (0.8, [-22, -6, 0], 'easeInQuad'), (1.0, [-22, -50, 0], 'easeOutQuad'),
             (1.2, [-16, -54, 0]), (1.9, [0, 0, 0])], lag=0.05, grow=1.2)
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


# ------------------------------------------------------------------ locomotion

def beat_cycle(c, rig, T, n, up_amp, lo_amp, lo_lag=1.4, open_u=1.0, open_l=1.0, sweep=0.0, base_lift=0.0, flex=14):
    """Wing beats over a loop of length T with n samples: the lower pair {lo_lag} radians behind the upper."""
    for i in range(n + 1):
        t = T * i / n
        ph = 2 * math.pi * i / n
        for s in 'LR':
            for b, v in wpose(rig, 'U', s, open_u, base_lift + up_amp * math.sin(ph), sweep, flex * math.sin(ph - 0.9)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
            for b, v in wpose(rig, 'L', s, open_l, base_lift * 0.7 + lo_amp * math.sin(ph - lo_lag), sweep * 0.8, flex * 0.8 * math.sin(ph - lo_lag - 0.9)):
                c.key(t, b, rot=v, ease='linear', absolute=True)


@clip('glide', air=True)
def glide(rig):
    """Travelling fast: wings held wide and nearly still, the tips rippling, one shallow beat a cycle; the necks stretched out level and the
    tail straight behind, the whole body swimming in a slow S (she slides through the air, she does not row)."""
    T = 2.4
    c = Clip(rig, T, loop=True)
    beat_cycle(c, rig, T, 16, 8, 6, sweep=-6, base_lift=4, flex=10)
    for i in range(17):
        t = T * i / 16
        ph = 2 * math.pi * i / 16
        c.key(t, 'body', rot=[-4, 4 * math.sin(ph), 3 * math.sin(ph + 0.5)], pos=[0, 1.5 * math.sin(ph * 2), 0], ease='linear')
        for k, s in enumerate('CLR'):
            c.key(t, NECK[s][0], rot=[-10, -5 * math.sin(ph + 0.6 + 0.3 * k), 0], ease='linear')
            c.key(t, NECK[s][2], rot=[-4, -4 * math.sin(ph + 1.2 + 0.3 * k), 0], ease='linear')
            c.key(t, NECK[s][3], rot=[10, 0, 0], ease='linear')
        for j, b in enumerate(TAIL):
            c.key(t, b, rot=[-6 if j == 0 else -2, (4 + 3 * j) * math.sin(ph + 1.0 + 0.6 * j), 0], ease='linear')
        legs_hang(c, t, -18)
    return c


def bank(rig, side):
    """A banking turn: rolled onto the inside wing, the outside pair beating harder, the necks leading round the turn, the tail ruddering."""
    T = 1.6
    sg = 1 if side == 'L' else -1          # turning toward her L side: roll the top toward L (+z)
    c = Clip(rig, T, loop=True)
    for i in range(17):
        t = T * i / 16
        ph = 2 * math.pi * i / 16
        c.key(t, 'body', rot=[-2, 6 * sg, 24 * sg + 3 * math.sin(ph)], ease='linear')
        inner, outer = ('L', 'R') if side == 'L' else ('R', 'L')
        for b, v in wpose(rig, 'U', inner, 1.0, 6 + 10 * math.sin(ph), -4, 6 * math.sin(ph - 0.9)):
            c.key(t, b, rot=v, ease='linear', absolute=True)
        for b, v in wpose(rig, 'U', outer, 1.0, 10 + 32 * math.sin(ph), 4, 16 * math.sin(ph - 0.9)):
            c.key(t, b, rot=v, ease='linear', absolute=True)
        for b, v in wpose(rig, 'L', inner, 1.0, 4 + 8 * math.sin(ph - 1.4), -4):
            c.key(t, b, rot=v, ease='linear', absolute=True)
        for b, v in wpose(rig, 'L', outer, 1.0, 8 + 26 * math.sin(ph - 1.4), 4, 12 * math.sin(ph - 2.3)):
            c.key(t, b, rot=v, ease='linear', absolute=True)
        for k, s in enumerate('CLR'):
            c.key(t, NECK[s][0], rot=[-6, -12 * sg, 0], ease='linear')
            c.key(t, NECK[s][1], rot=[0, -8 * sg + 2 * math.sin(ph + k), 0], ease='linear')
        for j, b in enumerate(TAIL):
            c.key(t, b, rot=[-4, 8 * sg + 3 * math.sin(ph + 0.6 * j), 0], ease='linear')
        legs_hang(c, t, -14)
    return c


@clip('bank_l', air=True)
def bank_l(rig):
    return bank(rig, 'L')


@clip('bank_r', air=True)
def bank_r(rig):
    return bank(rig, 'R')


def hover_turn(rig, side):
    """Turning on the spot in the air: the outside wings sculling hard and forward, the inside ones back-paddling, the body pivoting level round
    its middle; the heads look into the turn first."""
    T = 1.2
    sg = 1 if side == 'L' else -1
    inner, outer = ('L', 'R') if side == 'L' else ('R', 'L')
    c = Clip(rig, T, loop=True)
    for i in range(13):
        t = T * i / 12
        ph = 2 * math.pi * i / 12
        c.key(t, 'body', rot=[-3, 8 * sg, 4 * sg * math.sin(ph)], pos=[0, 1.2 * math.sin(ph), 0], ease='linear')
        for b, v in wpose(rig, 'U', outer, 1.0, 26 * math.sin(ph), 18 + 14 * math.sin(ph + 1.2), 14 * math.sin(ph - 0.9)):
            c.key(t, b, rot=v, ease='linear', absolute=True)
        for b, v in wpose(rig, 'U', inner, 1.0, 16 * math.sin(ph + math.pi), -16 - 10 * math.sin(ph + 1.2), 8 * math.sin(ph)):
            c.key(t, b, rot=v, ease='linear', absolute=True)
        for b, v in wpose(rig, 'L', outer, 0.9, 20 * math.sin(ph - 1.2), 14):
            c.key(t, b, rot=v, ease='linear', absolute=True)
        for b, v in wpose(rig, 'L', inner, 0.9, 12 * math.sin(ph - 1.2 + math.pi), -12):
            c.key(t, b, rot=v, ease='linear', absolute=True)
        for k, s in enumerate('CLR'):
            c.key(t, NECK[s][0], rot=[4, -20 * sg, 0], ease='linear')
            c.key(t, NECK[s][2], rot=[0, -10 * sg, 0], ease='linear')
        for j, b in enumerate(TAIL):
            c.key(t, b, rot=[-2, 10 * sg + 4 * math.sin(ph + 0.7 * j), 0], ease='linear')
        legs_hang(c, t, -4 + 6 * math.sin(ph - 1.0))
    return c


@clip('hover_turn_l', air=True)
def hover_turn_l(rig):
    return hover_turn(rig, 'L')


@clip('hover_turn_r', air=True)
def hover_turn_r(rig):
    return hover_turn(rig, 'R')


@clip('brake', air=True)
def brake(rig):
    """Pulling up from a glide: she rears back in the air, the four wings flare forward and cup the air in two hard back-beats, the legs swing
    forward, the tail fans down as an airbrake; then she settles into her hover."""
    c = Clip(rig, 1.3)
    c.keys('body', [(0.2, [-22, 0, 0], 'easeOutCubic'), (0.6, [-18, 0, 0]), (1.0, [-6, 0, 0]), (1.3, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.15, 1.0, 30, 30, 'easeOutCubic'), (0.35, 1.0, -20, 45, 'easeInQuad'), (0.55, 1.0, 25, 30), (0.75, 1.0, -15, 40, 'easeInQuad'),
                          (1.05, 1.0, 10, 10)])
        wings(c, 'L', s, [(0.2, 1.0, 20, 24, 'easeOutCubic'), (0.42, 1.0, -15, 36, 'easeInQuad'), (0.62, 1.0, 18, 24), (0.82, 1.0, -10, 30, 'easeInQuad'),
                          (1.1, 1.0, 6, 8)])
    for s in 'CLR':
        neck(c, s, [(0.2, [-14, 0, 0], 'easeOutCubic'), (0.6, [-8, 0, 0]), (1.3, [0, 0, 0])], lag=0.05)
    tail(c, [(0.25, [24, 0, 0], 'easeOutCubic'), (0.8, [16, 0, 0]), (1.3, [0, 0, 0])], lag=0.06, grow=1.1)
    for s in 'LR':
        th, sh, ft = LEG[s]
        c.keys(th, [(0.3, [-50, 0, 0], 'easeOutCubic'), (0.9, [-40, 0, 0])])
        c.keys(sh, [(0.3, [10, 0, 0], 'easeOutCubic'), (0.9, [20, 0, 0])])
    return c


@clip('takeoff')
def takeoff(rig):
    """She does not leap: she lets go of the ground. Gravity turns off under her; she floats up with the wings still half folded and the legs
    hanging loose, tail and necks drifting up as if underwater, and only when she is clear do the wings open in one slow, enormous beat."""
    c = Clip(rig, 2.0)
    c.keys('body', [(0.2, [0, -3, 0], 'easeInOutSine'), (0.9, [0, 14, 0], 'easeInOutSine'), (1.4, [0, 22, 0]), (1.75, [0, 30, 0], 'easeOutCubic'),
                    (2.0, [0, 30, 0])], chan='pos')
    c.keys('body', [(0.2, [4, 0, 0]), (0.9, [-6, 0, 2]), (1.4, [-4, 0, -2]), (1.75, [-8, 0, 0], 'easeOutCubic'), (2.0, [-4, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.3, 0.15, 6, 0), (1.0, 0.35, 12, 0), (1.35, 1.0, 55, 6, 'easeInOutCubic'), (1.7, 1.0, -30, -4, 'easeInQuart'), (2.0, 1.0, 5, 0)])
        wings(c, 'L', s, [(0.35, 0.1, 2, 0), (1.05, 0.3, 8, 0), (1.45, 1.0, 40, 6, 'easeInOutCubic'), (1.8, 1.0, -24, -4, 'easeInQuart'), (2.0, 1.0, 4, 0)])
    for k, s in enumerate('CLR'):
        neck(c, s, [(0.3, [6, 0, 0]), (0.9, [-14, 4 - 4 * k, 0], 'easeInOutSine'), (1.4, [-6, 0, 0]), (2.0, [-4, 0, 0])], lag=0.08)
    tail(c, [(0.3, [-4, 0, 0]), (0.9, [10, 4, 0], 'easeInOutSine'), (1.4, [4, -3, 0]), (2.0, [-4, 0, 0])], lag=0.1, grow=1.1)
    for s in 'LR':
        c.plant(LEG[s], feet=lambda t: (max(0.0, (t - 0.45) * 30), 0.0) if t > 0.45 else (0.0, 0.0))
        th, sh, ft = LEG[s]
        for b, v in ((th, [-18, 0, 0]), (sh, [30, 0, 0]), (ft, [36, 0, 0])):
            for t in list(c.ch[b]['rotation']):
                if t > 0.95:
                    del c.ch[b]['rotation'][t]
            c.key(1.3, b, rot=v, ease='easeInOutSine')
            c.key(2.0, b, rot=v)
    return c


@clip('land')
def land(rig):
    """Setting down: she sinks the last stretch with the wings spread and still, as if lowered on a string, the legs reaching; the feet touch
    without a sound (no crouch, no thud: gravity is hers), then the wings fold in two slow movements and the heads come level."""
    c = Clip(rig, 1.8)
    c.keys('body', [(0.0, [0, 24, 0]), (0.7, [0, 4, 0], 'easeOutCubic'), (0.85, [0, -1.5, 0], 'easeInOutSine'), (1.1, [0, 0, 0])], chan='pos')
    c.keys('body', [(0.0, [-6, 0, 0]), (0.7, [-4, 0, 0]), (1.1, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.0, 1.0, 10, 0), (0.7, 1.0, 16, 4), (1.15, 0.6, 20, 0, 'easeInOutCubic'), (1.5, 0.2, 6, 0), (1.8, 0, 0, 0)])
        wings(c, 'L', s, [(0.0, 1.0, 6, 0), (0.75, 1.0, 10, 4), (1.25, 0.5, 12, 0, 'easeInOutCubic'), (1.6, 0.1, 2, 0), (1.8, 0, 0, 0)])
    for s in 'CLR':
        neck(c, s, [(0.0, [-6, 0, 0]), (0.8, [8, 0, 0], 'easeInOutSine'), (1.3, [-3, 0, 0]), (1.8, [0, 0, 0])], lag=0.06)
    tail(c, [(0.0, [-6, 0, 0]), (0.85, [-10, 0, 0]), (1.4, [3, 0, 0]), (1.8, [0, 0, 0])], lag=0.08, grow=1.1)
    for s in 'LR':
        c.plant(LEG[s], feet=lambda t: (max(0.0, (0.8 - t) * 26), 3 * max(0.0, (0.8 - t))) if t < 0.8 else (0.0, 0.0),
                toe=lambda t: -15 * max(0.0, 1 - t / 0.8))
    return c


@clip('prowl')
def prowl(rig):
    """Stalking on foot: low and sinuous, the body slung forward, each step slow and placed; the three necks weave low across each other like
    snakes and the tail sweeps wide; the wings half open and held as a cloak."""
    T = 2.2
    c = Clip(rig, T, loop=True)
    n = 16
    for i in range(n + 1):
        t = T * i / n
        ph = 2 * math.pi * i / n
        c.key(t, 'body', pos=[0, -4 - 1.2 * math.cos(2 * ph), 0], rot=[6, 6 * math.sin(ph), 3 * math.sin(ph)], ease='linear')
        c.key(t, 'Torso', rot=[2, -5 * math.sin(ph + 0.4), 0], ease='linear')
        for k, s in enumerate('CLR'):
            off = (0, 1, -1)[k]
            c.key(t, NECK[s][0], rot=[14, 10 * math.sin(ph + 1.0 + 2.1 * k) + 6 * off, 0], ease='linear')
            c.key(t, NECK[s][1], rot=[2, -8 * math.sin(ph + 1.5 + 2.1 * k), 0], ease='linear')
            c.key(t, NECK[s][3], rot=[-12, 6 * math.sin(ph + 2.0 + 2.1 * k), 0], ease='linear')
        for j, b in enumerate(TAIL):
            c.key(t, b, rot=[2, (10 + 4 * j) * math.sin(ph + 0.8 + 0.6 * j), 0], ease='linear')
        for s in 'LR':
            for b, v in wpose(rig, 'U', s, 0.35, 10 + 3 * math.sin(ph * 2), -10):
                c.key(t, b, rot=v, ease='linear', absolute=True)
    for s in 'LR':
        c.plant(LEG[s], feet=stride(T, 9, 5, 0.7, 0.0 if s == 'R' else 0.5), toe=toe(T, 0.7, 0.0 if s == 'R' else 0.5, 20))
    return c


# ------------------------------------------------------------------ idles and displays

@clip('idle_hover_watch', air=True)
def idle_hover_watch(rig):
    """Holding in the air and watching: slow, unhurried beats; the three heads each sweep their own third of the ground below, one after
    another, and the crown head settles back on the foe last."""
    T = 4.8
    c = Clip(rig, T, loop=True)
    beat_cycle(c, rig, T / 3, 12, 22, 16, flex=12)
    for k, s in enumerate('LCR'):
        a = (-1, 0, 1)[k]
        t0 = 0.4 + 1.3 * k
        neck(c, s, [(t0, [8, 24 * a + (0 if a else 18), 0]), (t0 + 0.9, [10, 24 * a + (0 if a else -18), 0]), (t0 + 1.6, [0, 0, 0])], lag=0.06)
    for i in range(9):
        t = T * i / 8
        c.key(t, 'body', pos=[0, 1.5 * math.sin(2 * math.pi * i / 8 * 3), 0], ease='linear')
        legs_hang(c, t, 4 * math.sin(2 * math.pi * i / 8 * 3 - 1))
    return c


@clip('idle_coil')
def idle_coil(rig):
    """At rest on the ground: the tail comes round and coils about her feet, the three heads lower and twine loosely, she breathes; then the coil
    loosens again (a long, quiet idle)."""
    c = Clip(rig, 6.0)
    tail(c, [(1.2, [6, 40, 0], 'easeInOutSine'), (2.0, [8, 52, 0]), (4.0, [8, 50, 0]), (5.2, [2, 10, 0], 'easeInOutSine'), (6.0, [0, 0, 0])], lag=0.15, grow=1.25)
    for k, s in enumerate('CLR'):
        a = (0, 1, -1)[k]
        neck(c, s, [(1.4, [16, -10 * a, 0]), (2.2, [20, -14 * a, 0]), (4.2, [20, -12 * a, 0]), (5.4, [4, 0, 0]), (6.0, [0, 0, 0])], lag=0.1)
    c.keys('body', [(1.5, [0, -2.5, 0]), (4.2, [0, -2.5, 0]), (5.4, [0, 0, 0])], chan='pos')
    c.osc('Torso', [1.5, 0, 0], 2.0)
    for s in 'LR':
        wings(c, 'U', s, [(1.6, 0.0, -4, 0), (4.4, 0.0, -4, 0), (6.0, 0, 0, 0)])
    plant_both(c)
    return c


@clip('roar_queen')
def roar_queen(rig):
    """Her roar: the three heads fan out wide, rise, and roar in turn from fire side to frost side, each jaw opening as the last one holds, until
    all three hold one chord; the four wings shudder open half way and the tail lashes once."""
    c = Clip(rig, 2.6)
    for k, s in enumerate('LCR'):
        a = (-1, 0, 1)[k]
        t0 = 0.4 + 0.3 * k
        neck(c, s, [(0.3, [6, 0, 0]), (t0, [-24, 26 * a, 0], 'easeOutCubic'), (2.0, [-22, 24 * a, 0]), (2.6, [0, 0, 0])], lag=0.04)
        c.keys(JAW[s], [(t0, [0, 0, 0]), (t0 + 0.15, [46, 0, 0], 'easeOutQuad'), (1.9, [42, 0, 0]), (2.2, [0, 0, 0])])
    c.keys('body', [(0.3, [4, 0, 0]), (0.9, [-10, 0, 0], 'easeOutCubic'), (2.0, [-8, 0, 0]), (2.6, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.6, 0.5, 20, 0, 'easeOutCubic'), (2.0, 0.5, 20, 0), (2.6, 0, 0, 0)])
    for b in ('L_wing', 'R_wing'):
        c.osc(b, [0, 0, 2.5], 0.12, t0=0.8, t1=2.0)
    tail(c, [(0.9, [10, -20, 0], 'easeOutQuad'), (1.3, [6, 18, 0]), (2.6, [0, 0, 0])], lag=0.06, grow=1.15)
    plant_both(c)
    return c


@clip('threat_hourglass')
def threat_hourglass(rig):
    """Her threat: she rears tall and sets her wings into an hourglass (the upper pair straight up, the lower pair straight down, the waist her
    body) and holds it, the heads drawn back together at the neck of the glass; then she lowers."""
    c = Clip(rig, 3.0)
    c.keys('body', [(0.6, [-14, 0, 0], 'easeInOutCubic'), (2.2, [-14, 0, 0]), (3.0, [0, 0, 0])])
    c.keys('body', [(0.6, [0, 4, 0], 'easeInOutCubic'), (2.2, [0, 4, 0]), (3.0, [0, 0, 0])], chan='pos')
    for s in 'LR':
        wings(c, 'U', s, [(0.7, 1.0, 70, 0, 'easeInOutCubic'), (2.2, 1.0, 72, 0), (3.0, 0, 0, 0)])
        wings(c, 'L', s, [(0.8, 1.0, -55, 0, 'easeInOutCubic'), (2.2, 1.0, -56, 0), (3.0, 0, 0, 0)])
    for k, s in enumerate('LCR'):
        a = (-1, 0, 1)[k]
        neck(c, s, [(0.8, [-18, -10 * a, 0], 'easeInOutCubic'), (2.2, [-20, -12 * a, 0]), (3.0, [0, 0, 0])], lag=0.05)
        c.keys(JAW[s], [(1.0, [0, 0, 0]), (1.2, [24, 0, 0]), (2.0, [20, 0, 0]), (2.3, [0, 0, 0])])
    tail(c, [(0.8, [-10, 0, 0]), (2.2, [-12, 0, 0]), (3.0, [0, 0, 0])], lag=0.06)
    plant_both(c)
    return c


# ------------------------------------------------------------------ the rest of the attacks

@clip('rewind_mark', air=True)
def rewind_mark(rig):
    """Rewind: the crown head points at the target like a hand on a clock and the side heads tick against it, left, right, left, three beats;
    the wings hold still at the top of a beat."""
    c = Clip(rig, 1.6)
    neck(c, 'C', [(0.25, [16, 0, 0], 'easeOutCubic'), (1.3, [16, 0, 0]), (1.6, [0, 0, 0])], lag=0.03)
    c.keys(JAW['C'], [(0.25, [18, 0, 0]), (1.3, [18, 0, 0]), (1.6, [0, 0, 0])])
    for i, t in enumerate((0.45, 0.75, 1.05)):
        sg = 1 if i % 2 == 0 else -1
        for s in 'LR':
            neck(c, s, [(t, [6, 14 * sg, 0], 'easeOutBack'), (t + 0.22, [6, 14 * sg, 0])], lag=0.0)
    for s in 'LR':
        neck(c, s, [(1.6, [0, 0, 0])])
        wings(c, 'U', s, [(0.3, 1.0, 34, 4, 'easeOutCubic'), (1.3, 1.0, 34, 4)])
        wings(c, 'L', s, [(0.35, 1.0, 22, 4, 'easeOutCubic'), (1.3, 1.0, 22, 4)])
    legs_hang(c, 0.8, -6)
    return c


@clip('blink_out', air=True)
def blink_out(rig):
    """Leaving time: the wings wrap in around her, the necks draw back into the body and the tail curls up under: she folds into herself
    (0.35 s), the moment the shards burst and she is gone."""
    c = Clip(rig, 0.4)
    for s in 'LR':
        wings(c, 'U', s, [(0.3, 0.0, -10, 30, 'easeInQuart')])
        wings(c, 'L', s, [(0.3, 0.0, 10, 30, 'easeInQuart')])
    for s in 'CLR':
        neck(c, s, [(0.3, [-30, 0, 0], 'easeInQuart')], lag=0.0)
    tail(c, [(0.3, [30, 0, 0], 'easeInQuart')], lag=0.0)
    c.keys('body', [(0.3, [0, 0, 0])])
    return c


@clip('blink_strike', air=True)
def blink_strike(rig):
    """Arriving out of time at the target's back: she unfolds all at once (wings flung open, necks shooting out) and the frost-side head bites
    on arrival (contact 0.3 s), the crown head a beat behind it (0.5 s)."""
    c = Clip(rig, 1.2)
    for s in 'LR':
        wings(c, 'U', s, [(0.0, 0.0, -10, 30), (0.15, 1.0, 40, -10, 'easeOutQuart'), (0.5, 1.0, 10, 0)])
        wings(c, 'L', s, [(0.0, 0.0, 10, 30), (0.18, 1.0, 30, -8, 'easeOutQuart'), (0.55, 1.0, 6, 0)])
    neck(c, 'R', [(0.0, [-30, 0, 0]), (0.12, [-16, -10, 0], 'easeOutQuart'), (0.3, [40, 6, 0], 'easeInQuart'), (0.45, [32, 4, 0]), (1.2, [0, 0, 0])], lag=0.02)
    c.keys(JAW['R'], [(0.12, [40, 0, 0], 'easeOutQuad'), (0.31, [0, 0, 0], 'easeInQuart'), (0.6, [6, 0, 0]), (1.2, [0, 0, 0])])
    neck(c, 'C', [(0.0, [-30, 0, 0]), (0.2, [-14, 0, 0], 'easeOutQuart'), (0.5, [54, 0, 0], 'easeInQuart'), (0.7, [44, 0, 0]), (1.2, [0, 0, 0])], lag=0.02)
    c.keys(JAW['C'], [(0.25, [42, 0, 0], 'easeOutQuad'), (0.51, [0, 0, 0], 'easeInQuart'), (1.2, [0, 0, 0])])
    neck(c, 'L', [(0.0, [-30, 0, 0]), (0.25, [-6, 18, 0], 'easeOutQuart'), (1.2, [0, 0, 0])], lag=0.02)
    tail(c, [(0.0, [30, 0, 0]), (0.3, [-10, 10, 0], 'easeOutQuart'), (1.2, [0, 0, 0])], lag=0.03)
    c.keys('body', [(0.3, [16, 0, 0], 'easeInQuart'), (0.6, [10, 0, 0]), (1.2, [0, 0, 0])])
    return c


@clip('hour_falls_cast', air=True)
def hour_falls_cast(rig):
    """The Hour Falls: she climbs on four long, slow beats, the heads raised to the hourglass she is making above her; at the top the wings hold
    spread and the heads swing down together onto the field (2.8 s), watching the sand fall."""
    c = Clip(rig, 3.6)
    for i in range(4):
        t = 0.3 + 0.55 * i
        for s in 'LR':
            wings(c, 'U', s, [(t, 1.0, 50, 4, 'easeInOutSine'), (t + 0.3, 1.0, -35, -4, 'easeInQuart')])
            wings(c, 'L', s, [(t + 0.08, 1.0, 36, 4, 'easeInOutSine'), (t + 0.38, 1.0, -26, -4, 'easeInQuart')])
    for s in 'LR':
        wings(c, 'U', s, [(2.6, 1.0, 26, 0, 'easeOutCubic'), (3.3, 1.0, 26, 0)])
        wings(c, 'L', s, [(2.65, 1.0, 18, 0, 'easeOutCubic'), (3.3, 1.0, 18, 0)])
    for s in 'CLR':
        neck(c, s, [(0.4, [-34, 0, 0], 'easeOutCubic'), (2.5, [-36, 0, 0]), (2.8, [26, 0, 0], 'easeInOutCubic'), (3.3, [24, 0, 0]), (3.6, [0, 0, 0])], lag=0.05)
    c.keys('body', [(0.4, [-14, 0, 0]), (2.5, [-12, 0, 0]), (2.8, [10, 0, 0], 'easeInOutCubic'), (3.3, [8, 0, 0]), (3.6, [0, 0, 0])])
    tail(c, [(0.4, [14, 0, 0]), (2.5, [12, 0, 0]), (2.8, [-8, 0, 0]), (3.6, [0, 0, 0])], lag=0.06)
    legs_hang(c, 1.5, -12)
    return c


@clip('gravity_downbeat')
def gravity_downbeat(rig):
    """For whoever is under her chest: the upper wings rise straight overhead and come down together in one stroke (contact 0.55 s) that drives
    everything under her into the ground; the body drops with it and the heads look down at what it struck."""
    c = Clip(rig, 1.4)
    for s in 'LR':
        wings(c, 'U', s, [(0.35, 1.0, 75, 0, 'easeOutCubic'), (0.55, 1.0, -40, 16, 'easeInQuart'), (0.75, 1.0, -36, 14), (1.4, 0, 0, 0)])
        wings(c, 'L', s, [(0.4, 0.6, 20, 0), (0.6, 1.0, -30, 10, 'easeInQuart'), (1.4, 0, 0, 0)])
    c.keys('body', [(0.35, [0, 3, 0], 'easeOutCubic'), (0.55, [0, -4, 0], 'easeInQuart'), (0.9, [0, -2, 0]), (1.4, [0, 0, 0])], chan='pos')
    for s in 'CLR':
        neck(c, s, [(0.35, [-12, 0, 0]), (0.6, [24, 0, 0], 'easeInQuart'), (1.4, [0, 0, 0])], lag=0.04)
    tail(c, [(0.35, [-6, 0, 0]), (0.6, [10, 0, 0], 'easeInQuart'), (1.4, [0, 0, 0])], lag=0.05)
    plant_both(c)
    return c


# ------------------------------------------------------------------ reactions

def flinch_air(rig, where):
    """Struck in the air: the body knocked away from the blow, the wings losing a beat on that side, the necks thrown the other way."""
    c = Clip(rig, 0.9)
    sg = {'front': 0, 'left': 1, 'right': -1}[where]
    c.keys('body', [(0.12, [-12 if sg == 0 else -3, -8 * sg, -18 * sg], 'easeOutQuart'), (0.45, [-4, -3 * sg, -6 * sg]), (0.9, [0, 0, 0])])
    c.keys('body', [(0.12, [0, 1.5, 0 if sg else -2], 'easeOutQuart'), (0.9, [0, 0, 0])], chan='pos')
    for s in 'LR':
        hit = (sg == 1 and s == 'L') or (sg == -1 and s == 'R') or sg == 0
        wings(c, 'U', s, [(0.12, 1.0, -20 if hit else 25, 10 if hit else 0, 'easeOutQuart'), (0.5, 1.0, 10, 0)])
    for s in 'CLR':
        neck(c, s, [(0.12, [-14, 12 * sg, 0], 'easeOutQuart'), (0.5, [-4, 4 * sg, 0]), (0.9, [0, 0, 0])], lag=0.04)
    tail(c, [(0.14, [10, -10 * sg, 0], 'easeOutQuart'), (0.9, [0, 0, 0])], lag=0.05)
    return c


@clip('flinch_front', air=True)
def flinch_front(rig):
    return flinch_air(rig, 'front')


@clip('flinch_left', air=True)
def flinch_left(rig):
    return flinch_air(rig, 'left')


@clip('flinch_right', air=True)
def flinch_right(rig):
    return flinch_air(rig, 'right')


@clip('flinch_rear', air=True)
def flinch_rear(rig):
    """Struck from behind in the air: she is thrown forward and down, the wings snap shut and catch the air again, the necks flung up, the tail whipping."""
    c = Clip(rig, 0.95)
    c.keys('body', [(0.1, [10, 0, 0], 'easeOutQuart'), (0.45, [-4, 0, 0]), (0.95, [0, 0, 0])])
    c.keys('body', [(0.1, [0, -3, -4], 'easeOutQuart'), (0.95, [0, 0, 0])], chan='pos')
    for s in 'LR':
        wings(c, 'U', s, [(0.1, 0.8, -30, 14, 'easeOutQuart'), (0.4, 1.0, 40, 0, 'easeOutQuad'), (0.95, 1.0, 8, 0)])
        wings(c, 'L', s, [(0.12, 0.7, -22, 10, 'easeOutQuart'), (0.45, 1.0, 30, 0), (0.95, 1.0, 6, 0)])
    for k, s in enumerate('CLR'):
        neck(c, s, [(0.1 + 0.02 * k, [-18, 6 * (k - 1), 0], 'easeOutQuart'), (0.5, [4, 0, 0]), (0.95, [0, 0, 0])], lag=0.04)
    tail(c, [(0.08, [-18, 14, 0], 'easeOutQuart'), (0.5, [6, -8, 0]), (0.95, [0, 0, 0])], lag=0.05)
    return c


@clip('flinch_heavy', air=True)
def flinch_heavy(rig):
    """One huge blow: she is flung back and rolls onto a wing, wings thrown wide, all three heads shrieking skyward; she drops a few blocks, then
    a hard beat catches her and she rights herself."""
    c = Clip(rig, 1.5)
    c.keys('body', [(0.15, [-22, -10, -26], 'easeOutQuart'), (0.5, [-16, 6, 14]), (0.9, [4, 0, -5], 'easeInOutSine'), (1.5, [0, 0, 0])])
    c.keys('body', [(0.15, [0, 2, 6], 'easeOutQuart'), (0.6, [0, -5, 2], 'easeInQuad'), (1.0, [0, -3, 0]), (1.5, [0, 0, 0])], chan='pos')
    for s in 'LR':
        wings(c, 'U', s, [(0.15, 1.0, -34 if s == 'L' else 34, 8, 'easeOutQuart'), (0.55, 1.0, 10, 0), (0.9, 1.0, 50, 0, 'easeOutCubic'), (1.5, 1.0, 8, 0)])
        wings(c, 'L', s, [(0.18, 1.0, 24 if s == 'L' else -24, 0), (0.6, 1.0, 14, 0), (0.95, 1.0, 36, 0), (1.5, 1.0, 6, 0)])
    for k, s in enumerate('CLR'):
        neck(c, s, [(0.14 + 0.03 * k, [-30, 12 * (k - 1), 0], 'easeOutQuart'), (0.6, [-20, 0, 0]), (0.95, [8, 0, 0]), (1.5, [0, 0, 0])], lag=0.04)
        c.keys(JAW[s], [(0.12, [44, 0, 0], 'easeOutQuad'), (0.6, [36, 0, 0]), (1.0, [4, 0, 0]), (1.5, [0, 0, 0])])
    tail(c, [(0.15, [-16, 24, 0], 'easeOutQuart'), (0.55, [8, -20, 0]), (1.5, [0, 0, 0])], lag=0.06)
    return c


@clip('stagger_air', air=True)
def stagger_air(rig):
    """Knocked off her line (a broken Tidal Lock, a heavy blow): she tumbles a full roll, wings flailing out of time, and rights herself."""
    c = Clip(rig, 1.6)
    c.keys('body', [(0.2, [-10, 0, 60], 'easeOutCubic'), (0.5, [-6, 0, 180]), (0.8, [-4, 0, 300]), (1.1, [-2, 0, 350], 'easeOutCubic'), (1.6, [0, 0, 360])])
    c.keys('body', [(0.4, [0, -3, 0]), (1.0, [0, -5, 0]), (1.6, [0, 0, 0])], chan='pos')
    for s in 'LR':
        wings(c, 'U', s, [(0.2, 0.6, 30, 20), (0.5, 1.0, -30, -10), (0.8, 0.7, 40, 20), (1.1, 1.0, 20, 0)])
        wings(c, 'L', s, [(0.25, 0.5, -20, 10), (0.55, 1.0, 30, -10), (0.85, 0.6, -20, 10), (1.15, 1.0, 10, 0)])
    for s in 'CLR':
        neck(c, s, [(0.3, [-20, 10, 0]), (0.7, [10, -10, 0]), (1.2, [-6, 0, 0]), (1.6, [0, 0, 0])], lag=0.05)
    tail(c, [(0.3, [10, 20, 0]), (0.7, [-6, -20, 0]), (1.6, [0, 0, 0])], lag=0.06, grow=1.1)
    return c


@clip('fall_recover', air=True)
def fall_recover(rig):
    """Dropped out of the air (her wings stalled): she falls belly up with the wings thrown up and flapping wildly, twists over, and catches the
    air in one huge beat a few blocks above the ground."""
    c = Clip(rig, 1.8)
    c.keys('body', [(0.3, [-20, 0, 140], 'easeOutCubic'), (0.8, [-10, 0, 160]), (1.2, [0, 0, 340], 'easeInOutCubic'), (1.8, [0, 0, 360])])
    c.keys('body', [(0.3, [0, -4, 0]), (0.9, [0, -12, 0], 'easeInQuad'), (1.3, [0, -14, 0]), (1.8, [0, -10, 0], 'easeOutCubic')], chan='pos')
    for s in 'LR':
        wings(c, 'U', s, [(0.25, 1.0, 60, 0), (0.45, 0.8, 10, 10), (0.65, 1.0, 60, 0), (0.85, 0.8, 10, 10), (1.3, 1.0, 55, 8, 'easeInOutCubic'),
                          (1.6, 1.0, -40, -6, 'easeInQuart')])
        wings(c, 'L', s, [(0.3, 1.0, 40, 0), (0.5, 0.7, 0, 10), (0.7, 1.0, 40, 0), (1.35, 1.0, 40, 8, 'easeInOutCubic'), (1.65, 1.0, -30, -6, 'easeInQuart')])
    for s in 'CLR':
        neck(c, s, [(0.3, [-24, 0, 0]), (0.9, [-10, 0, 0]), (1.4, [14, 0, 0]), (1.8, [0, 0, 0])], lag=0.05)
    tail(c, [(0.3, [16, 0, 0]), (1.3, [-10, 0, 0]), (1.8, [0, 0, 0])], lag=0.06)
    return c


@clip('death_eclipse')
def death_eclipse(rig):
    """Her death: the three necks twine together and sink as one, the crown head last to touch the ground; the four wings close over her body
    like a shell (the eclipse), the tail curls round the whole; held."""
    c = Clip(rig, 4.0, loop='hold')
    for k, s in enumerate('LCR'):
        a = (1, 0, -1)[k]
        neck(c, s, [(0.6, [-16, 12 * a, 0], 'easeOutCubic'), (1.6, [10, 16 * a, 0], 'easeInOutSine'), (2.6 + 0.2 * (k == 1), [44, 10 * a, 0], 'easeInCubic'),
                    (4.0, [46, 10 * a, 0])], lag=0.12)
    c.keys(JAW['C'], [(0.6, [40, 0, 0]), (1.6, [30, 0, 0]), (2.6, [6, 0, 0]), (4.0, [6, 0, 0])])
    c.keys('body', [(1.6, [0, -2, 0]), (2.8, [0, -9, 0], 'easeInCubic'), (4.0, [0, -9, 0])], chan='pos')
    c.keys('body', [(1.6, [-6, 0, 0]), (2.8, [8, 0, 4], 'easeInCubic'), (4.0, [8, 0, 4])])
    for s in 'LR':
        wings(c, 'U', s, [(0.6, 1.0, 40, 0, 'easeOutCubic'), (1.8, 1.0, 50, 10), (3.0, 0.6, -30, 40, 'easeInCubic'), (4.0, 0.6, -32, 42)])
        wings(c, 'L', s, [(0.7, 1.0, 20, 0, 'easeOutCubic'), (1.9, 1.0, 10, 10), (3.1, 0.7, -20, 30, 'easeInCubic'), (4.0, 0.7, -22, 32)])
    tail(c, [(1.6, [0, 10, 0]), (3.2, [4, 50, 0], 'easeInOutSine'), (4.0, [4, 52, 0])], lag=0.12, grow=1.2)
    for s in 'LR':
        th, sh, ft = LEG[s]
        c.keys(th, [(2.8, [-30, 0, 0], 'easeInCubic'), (4.0, [-30, 0, 0])])
        c.keys(sh, [(2.8, [70, 0, 0], 'easeInCubic'), (4.0, [70, 0, 0])])
        c.keys(ft, [(2.8, [-30, 0, 0], 'easeInCubic'), (4.0, [-30, 0, 0])])
    return c


KEEP_FLAPPING = ('twelve_hours_cast', 'rewind_mark', 'blink_out', 'blink_strike', 'hour_falls_cast')


def main():
    d = json.load(open(ANIM))
    A = d['animations']
    ground, air = Rig(GEO, A['idle']), Rig(GEO, A['fly'])
    only = set(sys.argv[1:])
    for name, f, is_air in OWN:
        if only and name not in only:
            continue
        A[name] = f(air if is_air else ground).build()
    # 0.334: her aerial casts keyed the wings, so the beat stopped dead in every attack and her flight "broke up". These leave the wing bones to the
    # locomotion clip underneath (fly / glide), which keeps beating; the casts stay body, neck, head and tail.
    for name in KEEP_FLAPPING:
        if name in A and (not only or name in only):
            for bone in [b for b in A[name]['bones'] if b.startswith(('L_wing', 'R_wing'))]:
                del A[name]['bones'][bone]
    json.dump(d, open(ANIM, 'w'), separators=(',', ':'))
    print(len(OWN), 'clips:', ' '.join(n for n, _, _ in OWN))


if __name__ == '__main__':
    main()
