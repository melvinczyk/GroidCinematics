#!/usr/bin/env python3
"""The King's gem-fed overhaul clips (docs/beasts/GEMFED.md, the King). Run after tools/gen_antarchy_anims.py king (which rebuilds the file from
Antarchy's originals plus the first overhaul's clips); this adds the clips below, replacing its own on a rerun.

    python3 tools/gen_king_anims.py
    python3 tools/bb_antarchy.py gif <out dir> king <clip> [...]        # look at them

Sides: L_ bones are the fire head's side, R_ the frost head's. Signs on this rig (probed in Blockbench): +y turns a neck toward the R side and a
tail toward the L side; +x lowers a forward chain and lifts a backward one; wings: +z lowers an L wing tip, -z an R one; +y swings an L wing
forward (-y an R one); body +z rolls the top toward the L side. Feet are planted (beastanim.Clip.plant) wherever they touch the ground.
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from beastanim import Rig, Clip  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'groidcinematics')
ANIM = os.path.join(RES, 'animations', 'antarchy', os.environ.get('KING_OUT', 'king') + '.animation.json')
GEO = os.path.join(RES, 'geo', 'antarchy', 'king.geo.json')

NECK = {'C': ['neck', 'neck3', 'neck4', 'head'], 'L': ['L_neck', 'L_neck2', 'L_neck3', 'L_head'], 'R': ['R_neck', 'R_neck2', 'R_neck3', 'R_head']}
JAW = {'C': 'jaw', 'L': 'L_jaw', 'R': 'R_jaw'}
TAIL = ['Tail', 'Tail2', 'Tail3', 'Tail4']
UW = {'L': ['L_wing', 'L_wing2', 'L_wing3'], 'R': ['R_wing', 'R_wing2', 'R_wing3']}      # upper pair (on the Torso)
LW = {'L': ['L_wing4', 'L_wing5', 'L_wing6'], 'R': ['R_wing4', 'R_wing5', 'R_wing6']}    # lower pair (on the body)
LEG = {'L': ['L_tight', 'L_leg', 'L_foot'], 'R': ['R_tight', 'R_leg', 'R_foot']}
SG = {'L': 1, 'R': -1}          # mirror: an L value's y and z are negated for R

OWN = []


def clip(name):
    def deco(f):
        OWN.append((name, f))
        return f
    return deco


def m(v, side):
    """A value written for the L side, mirrored for R (y and z negated)."""
    return [v[0], v[1] * SG[side], v[2] * SG[side]]


def plant_both(c, **kw):
    for s in 'LR':
        c.plant(LEG[s], **kw)


def neck(c, side, seq, lag=0.04, grow=None, settle=None):
    """A neck's bend, written as the old per-joint values: shared base to tip as a total of 1.6x (heads curve, they do not curl)."""
    c.bend(NECK[side], [(k[0], [x * 1.6 for x in k[1]]) + tuple(k[2:]) for k in seq], lag=lag)


def tail(c, seq, lag=0.06, grow=None):
    """The tail's bend: a total of 2.5x the written value spread evenly, the tip a beat behind the root (it whips)."""
    c.bend(TAIL, [(k[0], [x * 2.5 for x in k[1]]) + tuple(k[2:]) for k in seq], weights=[0.25] * 4, lag=lag)


def wpose(rig, which, side, open_, lift=0.0, sweep=0.0, flex=0.0):
    """A wing's bones between folded (the idle, open 0) and spread (the bind pose, open 1; past 1 the joints bend back a little), the root
    raised by lift (degrees, + up) and swept forward by sweep (+ forward); flex bends the outer joints (+ down, an elbow on the downstroke)."""
    bones = (UW if which == 'U' else LW)[side]
    out = []
    for j, b in enumerate(bones):
        r = rig.rest(b, 'rotation')
        v = [r[i] * (1 - open_) for i in range(3)]
        if j == 0:
            v = [v[0], v[1] + sweep * SG[side], v[2] - lift * SG[side]]
        else:
            v = [v[0], v[1], v[2] + flex * SG[side] * (0.6 if j == 1 else 1.0)]
        out.append((b, v))
    return out


def wings(c, which, side, seq, lag=0.05):
    """Keys a wing over time: seq = [(t, open, lift, sweep[, ease])], each joint {lag} s behind the one before (the tip trails)."""
    for k in seq:
        t, o, l, sw = k[0], k[1], k[2], k[3]
        e = k[4] if len(k) > 4 else 'easeInOutSine'
        for j, (b, v) in enumerate(wpose(c.rig, which, side, o, l, sw)):
            c.key(t + (lag * j if t > 0 else 0), b, rot=v, ease=e, absolute=True)


# ------------------------------------------------------------------ locomotion

def stride(T, S, H, duty=0.62, offset=0.0, lift_ease=True):
    """A foot's target over a walk cycle: on the ground front (-S) to back (+S) for {duty} of the cycle, then lifted {H} and carried forward."""
    def f(t):
        p = (t / T + offset) % 1.0
        if p < duty:
            return 0.0, -S + 2 * S * (p / duty)
        u = (p - duty) / (1 - duty)
        e = 0.5 - 0.5 * math.cos(math.pi * u)
        return H * math.sin(math.pi * u) ** (0.8 if lift_ease else 1), S - 2 * S * e
    return f


def toe(T, duty=0.62, offset=0.0, amp=28):
    """The foot rolls off the toe as it leaves and reaches forward heel-first."""
    def f(t):
        p = (t / T + offset) % 1.0
        if p < duty:
            return 0.0
        u = (p - duty) / (1 - duty)
        return amp * math.sin(math.pi * u) * (1 if u < 0.5 else -0.6)
    return f


def gait(c, T, S, H, bob, roll, sway, neck_drop=0.0, lean=0.0, duty=0.62):
    """The body over a two-step cycle: it sinks as each foot takes the weight and rises over it, rolls onto the standing leg, the hips yaw with
    the stride and the necks and tail counter them a beat later."""
    n = 16
    for i in range(n + 1):
        t = T * i / n
        ph = 2 * math.pi * i / n
        c.key(t, 'body', pos=[0, -bob * (0.5 + 0.5 * math.cos(2 * ph)), 0], rot=[lean, sway * math.sin(ph), roll * math.sin(ph)], ease='linear')
        c.key(t, 'Torso', rot=[lean * -0.4 + 1.5 * math.cos(2 * ph + 0.6), -sway * 0.6 * math.sin(ph + 0.5), -roll * 0.5 * math.sin(ph + 0.4)], ease='linear')
        for k, s in enumerate('CLR'):
            c.key(t, NECK[s][0], rot=[neck_drop + 3 * math.cos(2 * ph + 1.0 + 0.3 * k), -sway * 0.8 * math.sin(ph + 0.9 + 0.25 * k), 0], ease='linear')
            c.key(t, NECK[s][3], rot=[-neck_drop * 0.6 - 2.5 * math.cos(2 * ph + 1.5 + 0.3 * k), 0, 0], ease='linear')
        for j, b in enumerate(TAIL):
            c.key(t, b, rot=[2 * math.cos(2 * ph + 0.8 + 0.4 * j), (sway * 0.9 + 3 * j) * math.sin(ph + 1.1 + 0.55 * j), 0], ease='linear')
    for s in 'LR':
        c.plant(LEG[s], feet=stride(T, S, H, duty, 0.0 if s == 'R' else 0.5), toe=toe(T, duty, 0.0 if s == 'R' else 0.5))


@clip('walk_heavy')
def walk_heavy(rig):
    """The ground walk: a heavy biped's stride, each footfall sinking the whole body, the three necks riding the bob a beat late."""
    T = 2.4
    c = Clip(rig, T, loop=True)
    gait(c, T, S=15, H=11, bob=3.2, roll=3.5, sway=4, neck_drop=4, lean=4)
    for s in 'LR':      # 0.334: the wings half open and BEATING with the stride (two slow, wide beats a cycle, the lower pair a beat behind), as a big bird mantles
        for i in range(17):
            t = T * i / 16
            ph = 4 * math.pi * i / 16
            for b, v in wpose(rig, 'U', s, 0.5 + 0.3 * math.sin(ph), 14 * math.sin(ph + 0.4), 5, 12 * math.sin(ph + 1.0)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
            for b, v in wpose(rig, 'L', s, 0.25 + 0.2 * math.sin(ph - 0.5), 8 * math.sin(ph - 0.1), -4, 8 * math.sin(ph + 0.5)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
    return c


@clip('run')
def run(rig):
    """Closing at speed: body low and pitched forward, longer and higher strides, the upper wings half-open for balance, heads thrust ahead."""
    T = 1.2
    c = Clip(rig, T, loop=True)
    gait(c, T, S=22, H=16, bob=5, roll=5, sway=5, neck_drop=18, lean=14, duty=0.5)
    for s in 'LR':
        for i in range(9):
            t = T * i / 8
            ph = 4 * math.pi * i / 8
            for b, v in wpose(rig, 'U', s, 0.6 + 0.3 * math.sin(ph + 0.8), 8 + 18 * math.sin(ph + 0.8), -6, 14 * math.sin(ph + 1.3)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
            for b, v in wpose(rig, 'L', s, 0.3 + 0.2 * math.sin(ph + 1.0), 10 * math.sin(ph + 1.4), -4, 8 * math.sin(ph + 1.9)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
    for s in 'CLR':
        c.key(0, JAW[s], rot=[10, 0, 0])
        c.key(T / 2, JAW[s], rot=[14, 0, 0])
        c.key(T, JAW[s], rot=[10, 0, 0])
    return c


def turn(rig, side):
    """Turning on the spot (the body's yaw comes from the game): the heads look first, the torso follows, and the feet re-step one after the
    other instead of the whole body sliding round."""
    T = 1.2
    c = Clip(rig, T, loop=True)
    g = 1 if side == 'R' else -1               # +y turns toward the R side
    for k, s in enumerate('CLR'):
        neck(c, s, [(0.0, [0, 14 * g, 0]), (0.6, [-3, 18 * g, 0]), (1.2, [0, 14 * g, 0])], lag=0.05)
    c.keys('Torso', [(0.0, [0, 6 * g, 0]), (0.3, [0, 9 * g, 2 * g]), (0.6, [0, 6 * g, 0]), (0.9, [0, 9 * g, -2 * g]), (1.2, [0, 6 * g, 0])])
    c.keys('body', [(0.0, [0, 0, 0]), (0.3, [0, 0, 3]), (0.6, [0, 0, 0]), (0.9, [0, 0, -3]), (1.2, [0, 0, 0])])
    c.keys('body', [(0.0, [0, 0, 0]), (0.15, [0, -2, 0]), (0.3, [0, 1, 0]), (0.45, [0, -2, 0]), (0.6, [0, 0, 0]), (0.75, [0, -2, 0]), (0.9, [0, 1, 0]),
                    (1.05, [0, -2, 0]), (1.2, [0, 0, 0])], chan='pos')
    tail(c, [(0.0, [0, -10 * g, 0]), (0.6, [0, -16 * g, 0]), (1.2, [0, -10 * g, 0])], lag=0.08, grow=1.15)

    def step(t0, t1, dz):
        def f(t):
            if t0 <= t <= t1:
                u = (t - t0) / (t1 - t0)
                return 9 * math.sin(math.pi * u), dz * math.sin(math.pi * u)
            return 0.0, 0.0
        return f
    lead, trail = (('R', 'L') if side == 'R' else ('L', 'R'))
    c.plant(LEG[lead], feet=step(0.05, 0.5, -6))
    c.plant(LEG[trail], feet=step(0.65, 1.1, 6))
    return c


@clip('turn_l')
def turn_l(rig):
    return turn(rig, 'L')


@clip('turn_r')
def turn_r(rig):
    return turn(rig, 'R')


@clip('walk_start')
def walk_start(rig):
    """Setting off: the weight rocks back, then the body tips forward over the right foot as the left steps out."""
    c = Clip(rig, 0.7)
    c.keys('body', [(0.2, [0, -2, 3], 'easeOutQuad'), (0.55, [0, -3, -4], 'easeInOutCubic'), (0.7, [0, 0, 0])], chan='pos')
    c.keys('body', [(0.2, [-4, 0, 0], 'easeOutQuad'), (0.5, [6, 0, 0], 'easeInOutCubic'), (0.7, [0, 0, 0])])
    for s in 'CLR':
        neck(c, s, [(0.22, [-6, 0, 0], 'easeOutQuad'), (0.55, [8, 0, 0], 'easeInOutSine'), (0.7, [0, 0, 0])], lag=0.04)
    tail(c, [(0.25, [4, 0, 0]), (0.6, [-6, 0, 0]), (0.7, [0, 0, 0])], lag=0.06)
    c.plant(LEG['R'])
    c.plant(LEG['L'], feet=lambda t: (12 * math.sin(math.pi * min(1, max(0, (t - 0.2) / 0.5))), -14 * (0.5 - 0.5 * math.cos(math.pi * min(1, max(0, (t - 0.2) / 0.5))))),
            toe=lambda t: 20 * math.sin(math.pi * min(1, max(0, (t - 0.2) / 0.5))))
    return c


@clip('walk_stop')
def walk_stop(rig):
    """Pulling up: a braking step, the body pitching back against its momentum, necks and tail whipping forward and settling."""
    c = Clip(rig, 0.9)
    c.keys('body', [(0.15, [0, -4, -3], 'easeOutQuad'), (0.4, [0, -2, 2], 'easeInOutSine'), (0.9, [0, 0, 0])], chan='pos')
    c.keys('body', [(0.15, [-7, 0, 0], 'easeOutQuad'), (0.45, [3, 0, 0], 'easeInOutSine'), (0.9, [0, 0, 0])])
    for s in 'CLR':
        neck(c, s, [(0.2, [12, 0, 0], 'easeOutQuad'), (0.45, [-5, 0, 0], 'easeInOutSine'), (0.7, [2, 0, 0]), (0.9, [0, 0, 0])], lag=0.05, grow=1.1)
    tail(c, [(0.2, [-10, 0, 0], 'easeOutQuad'), (0.5, [6, 0, 0]), (0.9, [0, 0, 0])], lag=0.06, grow=1.1)
    plant_both(c)
    return c


@clip('back_step')
def back_step(rig):
    """Giving ground to bring the heads to bear (a target under his chins): slow steps back, heads kept low and on the target."""
    T = 2.0
    c = Clip(rig, T, loop=True)
    gait(c, T, S=-10, H=8, bob=2.2, roll=2.5, sway=2.5, neck_drop=8, lean=-3)
    for s in 'CLR':
        c.key(0, JAW[s], rot=[6, 0, 0])
        c.key(1.0, JAW[s], rot=[12, 0, 0])
        c.key(2.0, JAW[s], rot=[6, 0, 0])
    return c


@clip('takeoff')
def takeoff(rig):
    """Lifting off: a deep crouch, the four wings raised high, then a downbeat that throws the body up; the legs tuck as it rises."""
    c = Clip(rig, 1.5)
    c.keys('body', [(0.35, [0, -16, 2], 'easeInOutCubic'), (0.6, [0, -18, 2], 'easeInOutSine'), (0.85, [0, 26, -4], 'easeOutCubic'),
                    (1.2, [0, 34, -2], 'easeInOutSine'), (1.5, [0, 30, 0], 'easeInOutSine')], chan='pos')
    c.keys('body', [(0.35, [10, 0, 0]), (0.6, [12, 0, 0]), (0.85, [-6, 0, 0], 'easeOutCubic'), (1.5, [2, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.45, .8, 35, 5, 'easeInOutCubic'), (0.65, .95, 50, 8), (0.85, 1.0, -35, -6, 'easeInQuart'), (1.2, 1.0, 25, 0, 'easeOutCubic'), (1.5, 1.0, 0, 0)])
        wings(c, 'L', s, [(0.45, .6, 25, 5, 'easeInOutCubic'), (0.65, .8, 35, 8), (0.9, 1.0, -30, -6, 'easeInQuart'), (1.25, 1.0, 15, 0, 'easeOutCubic'), (1.5, 1.0, 0, 0)])
    for s in 'CLR':
        neck(c, s, [(0.35, [10, 0, 0]), (0.6, [12, 0, 0]), (0.9, [-12, 0, 0], 'easeOutCubic'), (1.5, [0, 0, 0])], lag=0.05, grow=1.1)
    tail(c, [(0.4, [-8, 0, 0]), (0.85, [14, 0, 0], 'easeOutCubic'), (1.5, [0, 0, 0])], lag=0.07, grow=1.1)
    # planted through the crouch, then the legs leave the ground and tuck up under the body
    for s in 'LR':
        th, sh, ft = LEG[s]
        c.plant(LEG[s], feet=lambda t: (max(0, (t - 0.72) * 90) if t > 0.72 else 0.0, 0.0), step=0.05)
        for b, v in ((th, [-35, 0, 0]), (sh, [50, 0, 0]), (ft, [30, 0, 0])):
            for t in (1.05, 1.5):
                c.key(t, b, rot=v, ease='easeOutCubic')
            for t in list(c.ch[b]['rotation']):
                if t > 0.95 and t not in (1.05, 1.5):
                    del c.ch[b]['rotation'][t]
    return c


@clip('land')
def land(rig):
    """Coming down: wings flared and back-beating, legs reaching for the ground, a heavy crouch on contact that the heads ride down, then he rises."""
    c = Clip(rig, 1.4)
    c.keys('body', [(0.0, [0, 30, 0]), (0.45, [0, 10, 0], 'easeInQuad'), (0.55, [0, -16, 2], 'easeOutQuad'), (0.9, [0, -6, 0], 'easeInOutSine'),
                    (1.4, [0, 0, 0])], chan='pos')
    c.keys('body', [(0.0, [-14, 0, 0]), (0.45, [-10, 0, 0]), (0.6, [10, 0, 0], 'easeOutQuad'), (1.4, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.0, 1.0, 0, 0), (0.25, 1.0, 40, 10, 'easeOutCubic'), (0.5, 1.0, -15, -4, 'easeInQuad'), (0.8, 0.5, 10, 0), (1.4, 0, 0, 0)])
        wings(c, 'L', s, [(0.0, 1.0, 0, 0), (0.25, 1.0, 30, 10, 'easeOutCubic'), (0.55, 1.0, -15, -4, 'easeInQuad'), (0.85, 0.4, 5, 0), (1.4, 0, 0, 0)])
    for s in 'CLR':
        neck(c, s, [(0.0, [-10, 0, 0]), (0.5, [-6, 0, 0]), (0.65, [16, 0, 0], 'easeOutQuad'), (1.0, [-3, 0, 0]), (1.4, [0, 0, 0])], lag=0.05, grow=1.1)
    tail(c, [(0.0, [12, 0, 0]), (0.55, [-12, 0, 0], 'easeOutQuad'), (1.0, [4, 0, 0]), (1.4, [0, 0, 0])], lag=0.07, grow=1.1)
    for s in 'LR':
        c.plant(LEG[s], feet=lambda t: (max(0.0, (0.5 - t) * 70), -4 * max(0.0, (0.5 - t) * 2)) if t < 0.5 else (0.0, 0.0),
                toe=lambda t: 25 * max(0.0, 1 - t / 0.5))
    return c


@clip('hover')
def hover(rig):
    """Holding station in the air (his bombardment): deep, slow beats of all four wings, the lower pair half a beat behind the upper, legs hanging
    and swinging with each beat, the heads held level on the ground below."""
    T = 1.6
    c = Clip(rig, T, loop=True)
    for i in range(17):
        t = T * i / 16
        ph = 2 * math.pi * i / 16
        c.key(t, 'body', pos=[0, 24 + 4 * math.sin(ph - 0.6), 0], rot=[-6 + 3 * math.sin(ph - 0.3), 0, 0], ease='linear')
        for s in 'LR':
            for b, v in wpose(rig, 'U', s, 1.0, 45 * math.sin(ph - 0.3), 6 * math.cos(ph), 18 * math.sin(ph - 1.0)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
            for b, v in wpose(rig, 'L', s, 1.0, 35 * math.sin(ph - 1.6), 5 * math.cos(ph - 1.3), 14 * math.sin(ph - 2.3)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
            th, sh, ft = LEG[s]
            c.key(t, th, rot=[-20 + 8 * math.sin(ph - 1.2), 0, 0], ease='linear')
            c.key(t, sh, rot=[30 + 6 * math.sin(ph - 1.6), 0, 0], ease='linear')
            c.key(t, ft, rot=[35 + 10 * math.sin(ph - 2.0), 0, 0], ease='linear')
        for k, s in enumerate('CLR'):
            c.key(t, NECK[s][0], rot=[6 - 4 * math.sin(ph - 0.5 - 0.2 * k), 0, 0], ease='linear')
            c.key(t, NECK[s][3], rot=[8 + 4 * math.sin(ph - 0.5 - 0.2 * k), 0, 0], ease='linear')
        for j, b in enumerate(TAIL):
            c.key(t, b, rot=[-6 + 6 * math.sin(ph - 0.9 - 0.5 * j), 3 * math.sin(ph * 0.5 - j), 0], ease='linear')
    return c


@clip('dive')
def dive(rig):
    """Stooping on a target: all four wings swept back tight, the three heads thrust out together, the tail streaming, a shiver of air on the wings."""
    T = 0.6
    c = Clip(rig, T, loop=True)
    for i in range(7):
        t = T * i / 6
        ph = 2 * math.pi * i / 6
        c.key(t, 'body', rot=[24, 0, 1.5 * math.sin(ph)], ease='linear')
        for s in 'LR':
            for b, v in wpose(rig, 'U', s, 0.3, 10 + 3 * math.sin(ph * 2), -50, 4 * math.sin(ph * 2 + 1)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
            for b, v in wpose(rig, 'L', s, 0.2, 5 + 3 * math.sin(ph * 2 + 0.5), -45):
                c.key(t, b, rot=v, ease='linear', absolute=True)
            th, sh, ft = LEG[s]
            c.key(t, th, rot=[-50, 0, 0], ease='linear')
            c.key(t, sh, rot=[60, 0, 0], ease='linear')
            c.key(t, ft, rot=[50, 0, 0], ease='linear')
        for s in 'CLR':
            c.key(t, NECK[s][0], rot=[-24, 0, 0], ease='linear')
            c.key(t, NECK[s][1], rot=[-4, 0, 0], ease='linear')
            c.key(t, NECK[s][3], rot=[-6, 0, 0], ease='linear')
        for j, b in enumerate(TAIL):
            c.key(t, b, rot=[-30 if j == 0 else -8, 4 * math.sin(ph + 0.8 * j), 0], ease='linear')
    return c


# ------------------------------------------------------------------ idles and displays

@clip('idle_survey')
def idle_survey(rig):
    """At rest, three minds: the fire head scans its side, the frost head the other, the crown head holds the middle and turns last."""
    c = Clip(rig, 5.0)
    neck(c, 'L', [(0.8, [4, -26, -6]), (1.8, [4, -30, -6]), (2.6, [-6, -10, 0]), (3.6, [-6, -14, 4]), (5.0, [0, 0, 0])], lag=0.08)
    neck(c, 'R', [(0.5, [-4, 10, 0]), (1.4, [2, 32, 6]), (2.8, [2, 34, 6]), (3.8, [6, 12, 0]), (5.0, [0, 0, 0])], lag=0.08)
    neck(c, 'C', [(1.0, [-6, 0, 0]), (2.0, [-8, -6, 0]), (3.0, [-4, 18, 0], 'easeInOutCubic'), (4.0, [-2, 16, 0]), (5.0, [0, 0, 0])], lag=0.1)
    c.keys('Torso', [(1.0, [-2, -3, 0]), (3.0, [-2, 5, 0]), (5.0, [0, 0, 0])])
    c.osc('Torso', [1.5, 0, 0], 2.5)
    tail(c, [(1.5, [0, 8, 0]), (3.5, [0, -8, 0]), (5.0, [0, 0, 0])], lag=0.15, grow=1.2)
    for s in 'CLR':
        c.keys(JAW[s], [(2.0 + 0.3 * 'CLR'.index(s), [0, 0, 0]), (2.2 + 0.3 * 'CLR'.index(s), [10, 0, 0], 'easeOutQuad'), (2.6 + 0.3 * 'CLR'.index(s), [0, 0, 0])])
    plant_both(c)
    return c


@clip('idle_preen')
def idle_preen(rig):
    """The fire head grooms the near wing (nibbling along it), the frost head watches the field, the crown head looks down at the work."""
    c = Clip(rig, 4.5)
    wings(c, 'U', 'L', [(0.6, 0.5, -10, 15), (3.6, 0.5, -10, 15), (4.5, 0, 0, 0)])
    neck(c, 'L', [(0.8, [30, -55, -10], 'easeInOutCubic'), (3.4, [30, -55, -10]), (4.4, [0, 0, 0])], lag=0.06)
    for i in range(5):     # nibbles
        t = 1.2 + 0.45 * i
        c.keys('L_head', [(t, [32, -45, -20]), (t + 0.2, [40, -42, -26], 'easeOutQuad'), (t + 0.42, [32, -45, -20])], absolute=False)
        c.keys(JAW['L'], [(t, [0, 0, 0]), (t + 0.1, [22, 0, 0], 'easeOutQuad'), (t + 0.22, [2, 0, 0], 'easeInQuad')])
    neck(c, 'C', [(1.0, [12, -14, 0]), (3.4, [12, -12, 0]), (4.5, [0, 0, 0])], lag=0.1)
    neck(c, 'R', [(1.5, [-6, 18, 0]), (3.0, [-6, 22, 0]), (4.5, [0, 0, 0])], lag=0.1)
    c.keys('Torso', [(0.8, [0, -4, 4]), (3.6, [0, -4, 4]), (4.5, [0, 0, 0])])
    c.osc('Torso', [1.2, 0, 0], 2.2)
    plant_both(c)
    return c


@clip('idle_combat')
def idle_combat(rig):
    """Between blows: crouched and loaded, the weight rocking foot to foot, the three necks coiled and weaving out of step, jaws working, the
    upper wings half-open and twitching. Never still."""
    T = 2.4
    c = Clip(rig, T, loop=True)
    for i in range(13):
        t = T * i / 12
        ph = 2 * math.pi * i / 12
        c.key(t, 'body', pos=[0, -8 + 1.6 * math.sin(2 * ph), 0], rot=[8, 2 * math.sin(ph), 2.5 * math.sin(ph)], ease='linear')
        c.key(t, 'Torso', rot=[10 + 2 * math.sin(2 * ph + 0.7), -1.5 * math.sin(ph + 0.4), 0], ease='linear')
        for k, s in enumerate('CLR'):
            c.key(t, NECK[s][0], rot=[14 + 4 * math.sin(2 * ph + k * 2.1), 6 * math.sin(ph + k * 2.1) * (1 if s != 'R' else -1), 0], ease='linear')
            c.key(t, NECK[s][2], rot=[-10 - 3 * math.sin(2 * ph + k * 2.1 + 0.6), 0, 0], ease='linear')
            c.key(t, NECK[s][3], rot=[-8 - 3 * math.sin(2 * ph + k * 2.1 + 1.0), 0, 0], ease='linear')
            c.key(t, JAW[s], rot=[6 + 6 * max(0, math.sin(2 * ph + k * 1.7)), 0, 0], ease='linear')
        for s in 'LR':
            for b, v in wpose(rig, 'U', s, 0.45 + 0.3 * math.sin(2 * ph), 16 * math.sin(2 * ph + 0.3), 4, 10 * math.sin(2 * ph + 0.9)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
            for b, v in wpose(rig, 'L', s, 0.2 + 0.15 * math.sin(2 * ph + 0.6), 8 * math.sin(2 * ph + 1.2), -4, 6 * math.sin(2 * ph + 1.6)):
                c.key(t, b, rot=v, ease='linear', absolute=True)
        for j, b in enumerate(TAIL):
            c.key(t, b, rot=[-8 + 3 * math.sin(2 * ph + j), 9 * math.sin(ph + 0.6 * j), 0], ease='linear')
    plant_both(c)
    return c


@clip('roar_triune')
def roar_triune(rig):
    """Three roars that build into one: the frost head, then the fire head, each rearing and throwing its jaws wide, then the crown head rises
    highest, the wings spread, and all three roar together."""
    c = Clip(rig, 3.0)
    neck(c, 'R', [(0.15, [8, 0, 0]), (0.45, [-30, 10, 0], 'easeOutCubic'), (1.0, [-26, 12, 0]), (1.4, [-10, 6, 0]), (1.9, [-34, 14, 0], 'easeOutCubic'),
                  (2.6, [-30, 14, 0]), (3.0, [0, 0, 0])], lag=0.05, grow=1.1)
    neck(c, 'L', [(0.55, [8, 0, 0]), (0.85, [-30, -10, 0], 'easeOutCubic'), (1.35, [-26, -12, 0]), (1.6, [-12, -6, 0]), (1.9, [-34, -14, 0], 'easeOutCubic'),
                  (2.6, [-30, -14, 0]), (3.0, [0, 0, 0])], lag=0.05, grow=1.1)
    neck(c, 'C', [(1.0, [12, 0, 0]), (1.5, [6, 0, 0]), (1.85, [-42, 0, 0], 'easeOutBack'), (2.6, [-38, 0, 0]), (3.0, [0, 0, 0])], lag=0.05, grow=1.1)
    for s, t0 in (('R', 0.45), ('L', 0.85), ('C', 1.85)):
        c.keys(JAW[s], [(t0 - 0.2, [-4, 0, 0]), (t0, [36, 0, 0], 'easeOutBack'), (t0 + 0.5, [34, 0, 0]), (t0 + 0.65, [8, 0, 0])])
    for s in 'LR':
        c.keys(JAW[s], [(1.85, [38, 0, 0], 'easeOutBack'), (2.6, [34, 0, 0]), (2.95, [0, 0, 0])])
    c.keys(JAW['C'], [(2.6, [36, 0, 0]), (2.95, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(1.5, 0.1, 0, 0), (1.9, 1.05, 30, -10, 'easeOutBack'), (2.6, 1.0, 28, -10), (3.0, 0, 0, 0)])
        wings(c, 'L', s, [(1.6, 0.1, 0, 0), (2.0, 1.0, 15, -10, 'easeOutBack'), (2.6, 0.95, 14, -10), (3.0, 0, 0, 0)])
    c.keys('Torso', [(1.5, [6, 0, 0]), (1.9, [-14, 0, 0], 'easeOutBack'), (2.6, [-12, 0, 0]), (3.0, [0, 0, 0])])
    c.keys('body', [(1.5, [0, -4, 0]), (1.9, [0, 4, 2], 'easeOutCubic'), (2.6, [0, 3, 2]), (3.0, [0, 0, 0])], chan='pos')
    c.osc('Torso', [0, 0, 1.2], 0.12, 1.95, 2.6)
    tail(c, [(1.5, [6, 0, 0]), (1.9, [-14, 0, 0], 'easeOutCubic'), (2.6, [-12, 0, 0]), (3.0, [0, 0, 0])], lag=0.07, grow=1.1)
    plant_both(c)
    return c


@clip('threat_display')
def threat_display(rig):
    """He makes himself enormous: rears up on his legs, all four wings fanned wide, the three heads spread into a crown and lowered at the target,
    holds it, then drops back onto his feet with a stamp."""
    c = Clip(rig, 3.2)
    c.keys('body', [(0.6, [0, 10, 4], 'easeInOutCubic'), (2.2, [0, 11, 4]), (2.6, [0, -8, -2], 'easeInQuad'), (2.9, [0, -3, 0], 'easeOutQuad'), (3.2, [0, 0, 0])],
           chan='pos')
    c.keys('body', [(0.6, [-16, 0, 0], 'easeInOutCubic'), (2.2, [-16, 0, 0]), (2.6, [6, 0, 0], 'easeInQuad'), (3.2, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.7, 1.1, 35, -20, 'easeOutBack'), (2.2, 1.1, 33, -22), (2.7, 0.3, 10, 0), (3.2, 0, 0, 0)])
        wings(c, 'L', s, [(0.8, 1.05, 15, -20, 'easeOutBack'), (2.2, 1.05, 14, -22), (2.7, 0.2, 0, 0), (3.2, 0, 0, 0)])
        neck(c, s, [(0.8, [-8, -26 * SG[s], 0], 'easeOutCubic'), (1.4, [14, -30 * SG[s], 0], 'easeInOutSine'), (2.2, [14, -30 * SG[s], 0]), (2.7, [4, -6 * SG[s], 0]),
                    (3.2, [0, 0, 0])], lag=0.06)
    neck(c, 'C', [(0.8, [-24, 0, 0], 'easeOutCubic'), (1.4, [16, 0, 0], 'easeInOutSine'), (2.2, [18, 0, 0]), (2.7, [4, 0, 0]), (3.2, [0, 0, 0])], lag=0.06)
    for s in 'CLR':
        c.keys(JAW[s], [(1.3, [4, 0, 0]), (1.5, [26, 0, 0], 'easeOutQuad'), (2.2, [24, 0, 0]), (2.5, [2, 0, 0])])
    c.osc('Torso', [0, 0, 0.8], 0.15, 1.5, 2.2)
    tail(c, [(0.7, [10, 0, 0]), (1.4, [16, 12, 0]), (2.2, [16, -12, 0]), (2.6, [-10, 0, 0], 'easeOutQuad'), (3.2, [0, 0, 0])], lag=0.08, grow=1.15)
    plant_both(c)
    return c


@clip('alert')
def alert(rig):
    """A new foe: all three heads snap round onto it at once, the wings flick open and shut, the body drops into its fighting crouch."""
    c = Clip(rig, 1.2)
    for s in 'CLR':
        neck(c, s, [(0.12, [-6, 0, 0], 'easeOutQuad'), (0.3, [10, 0, 0], 'easeOutBack'), (0.8, [8, 0, 0]), (1.2, [0, 0, 0])], lag=0.03, grow=1.1)
        c.keys(JAW[s], [(0.25, [0, 0, 0]), (0.38, [18, 0, 0], 'easeOutQuad'), (0.6, [4, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.2, 0.45, 10, 0, 'easeOutQuad'), (0.45, 0.05, 0, 0, 'easeInOutSine'), (1.2, 0, 0, 0)])
    c.keys('body', [(0.3, [0, -6, 0], 'easeOutQuad'), (0.9, [0, -5, 0]), (1.2, [0, 0, 0])], chan='pos')
    c.keys('body', [(0.3, [6, 0, 0], 'easeOutQuad'), (1.2, [0, 0, 0])])
    tail(c, [(0.25, [10, 0, 0], 'easeOutQuad'), (0.6, [-4, 0, 0]), (1.2, [0, 0, 0])], lag=0.05, grow=1.1)
    plant_both(c)
    return c


# ------------------------------------------------------------------ attacks

@clip('scales_shed')
def scales_shed(rig):
    """Gilded Scales: he shudders from the tail up (a rattle that runs the whole body), then snaps all four wings open in one throw, shedding the
    burning scales that fan out over the field (released at 1.15 s)."""
    c = Clip(rig, 2.0)
    for j, b in enumerate(TAIL):
        c.osc(b, [1.5, 3, 0], 0.1, 0.1 + 0.08 * j, 0.95)
    c.osc('Torso', [1.2, 0, 1.5], 0.09, 0.35, 1.0)
    c.osc('body', [0, 0, 1.0], 0.11, 0.35, 1.0)
    c.keys('body', [(0.4, [0, -6, 0]), (0.95, [0, -9, 0], 'easeInOutSine'), (1.15, [0, 4, 0], 'easeOutQuart'), (1.6, [0, 1, 0]), (2.0, [0, 0, 0])], chan='pos')
    for s in 'LR':
        wings(c, 'U', s, [(0.4, 0, 8, 6), (0.95, -0.05, 12, 10, 'easeInOutSine'), (1.15, 1.1, 25, -18, 'easeOutQuart'), (1.6, 1.0, 20, -14), (2.0, 0, 0, 0)])
        wings(c, 'L', s, [(0.4, 0, 6, 6), (0.95, -0.05, 8, 10, 'easeInOutSine'), (1.17, 1.1, 15, -18, 'easeOutQuart'), (1.6, 1.0, 12, -14), (2.0, 0, 0, 0)])
    for s in 'CLR':
        neck(c, s, [(0.4, [10, 0, 0]), (0.95, [14, 0, 0]), (1.15, [-18, 0, 0], 'easeOutQuart'), (1.6, [-12, 0, 0]), (2.0, [0, 0, 0])], lag=0.04, grow=1.1)
        c.keys(JAW[s], [(1.05, [0, 0, 0]), (1.2, [28, 0, 0], 'easeOutBack'), (1.6, [20, 0, 0]), (1.9, [0, 0, 0])])
    plant_both(c)
    return c


@clip('regal_cross')
def regal_cross(rig):
    """Regal Cross: the crown head draws far back and down, swells (the throat pulses three times), then whips up and forward to lob the orb high
    (release at 0.95 s); the side heads pull aside, out of its way."""
    c = Clip(rig, 1.7)
    neck(c, 'C', [(0.45, [26, 0, 0], 'easeInOutCubic'), (0.8, [30, 0, 0]), (0.95, [-36, 0, 0], 'easeOutQuart'), (1.3, [-20, 0, 0]), (1.7, [0, 0, 0])],
         lag=0.035, grow=1.1, settle=0.0)
    c.osc('neck3', [3, 0, 0], 0.12, 0.45, 0.82)
    c.keys('head', [(0.45, [10, 0, 0]), (0.85, [12, 0, 0]), (0.97, [-16, 0, 0], 'easeOutQuart'), (1.7, [0, 0, 0])])
    c.keys(JAW['C'], [(0.45, [6, 0, 0]), (0.85, [4, 0, 0]), (0.95, [40, 0, 0], 'easeOutQuad'), (1.25, [30, 0, 0]), (1.6, [0, 0, 0])])
    for s in 'LR':
        neck(c, s, [(0.4, [0, -22 * SG[s], 0]), (1.2, [0, -24 * SG[s], 0]), (1.7, [0, 0, 0])], lag=0.05)
    c.keys('Torso', [(0.45, [8, 0, 0]), (0.95, [-10, 0, 0], 'easeOutCubic'), (1.7, [0, 0, 0])])
    c.keys('body', [(0.45, [0, -6, 2]), (0.95, [0, 2, -3], 'easeOutCubic'), (1.7, [0, 0, 0])], chan='pos')
    tail(c, [(0.45, [-8, 0, 0]), (0.95, [10, 0, 0], 'easeOutCubic'), (1.7, [0, 0, 0])], lag=0.06, grow=1.1)
    plant_both(c)
    return c


@clip('succession_wall')
def succession_wall(rig):
    """Wall of Succession: he rears high on his legs, the upper wings rise over him, then he slams down onto his feet as the wings beat down and
    forward, driving a wall of fire out from his feet (impact at 1.05 s); the fire head breathes down into the wave to feed it."""
    c = Clip(rig, 2.2)
    c.keys('body', [(0.7, [0, 12, 6], 'easeInOutCubic'), (0.9, [0, 13, 6]), (1.05, [0, -14, -4], 'easeInQuart'), (1.35, [0, -10, -3]), (2.2, [0, 0, 0])],
           chan='pos')
    c.keys('body', [(0.7, [-20, 0, 0], 'easeInOutCubic'), (0.9, [-21, 0, 0]), (1.05, [14, 0, 0], 'easeInQuart'), (1.4, [10, 0, 0]), (2.2, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.7, 0.9, 55, 10, 'easeInOutCubic'), (0.92, 0.95, 60, 12), (1.08, 1.0, -30, 30, 'easeInQuart'), (1.5, 0.9, -25, 26), (2.2, 0, 0, 0)])
        wings(c, 'L', s, [(0.75, 0.8, 30, 10), (0.95, 0.85, 34, 10), (1.1, 1.0, -25, 30, 'easeInQuart'), (1.5, 0.9, -20, 26), (2.2, 0, 0, 0)])
    neck(c, 'L', [(0.7, [-20, -10, 0]), (1.05, [34, 6, 0], 'easeInQuart'), (1.7, [32, 6, 0]), (2.2, [0, 0, 0])], lag=0.04)
    c.keys(JAW['L'], [(0.95, [0, 0, 0]), (1.1, [34, 0, 0], 'easeOutQuad'), (1.7, [32, 0, 0]), (2.0, [0, 0, 0])])
    for s in 'CR':
        neck(c, s, [(0.7, [-22, 0, 0]), (1.05, [16, 0, 0], 'easeInQuart'), (1.4, [8, 0, 0]), (2.2, [0, 0, 0])], lag=0.05, grow=1.1)
    tail(c, [(0.7, [14, 0, 0]), (1.05, [-16, 0, 0], 'easeInQuart'), (1.5, [-6, 0, 0]), (2.2, [0, 0, 0])], lag=0.06, grow=1.12)
    plant_both(c)
    return c


@clip('triune_sweep')
def triune_sweep(rig):
    """Triune Sweep: all three heads rear back together and draw breath, then breathe and sweep across the front from the frost side to the fire
    side, each head a step behind the one before (frost, crown, fire), so three streams cross the field one after another (1.0 s to 2.6 s)."""
    c = Clip(rig, 3.4)
    c.keys('Torso', [(0.7, [-10, 0, 0], 'easeInOutCubic'), (1.0, [4, 12, 0], 'easeOutCubic'), (2.6, [4, -14, 0], 'easeInOutSine'), (3.4, [0, 0, 0])])
    c.keys('body', [(0.7, [0, 4, 3]), (1.0, [0, -4, -2], 'easeOutCubic'), (2.6, [0, -4, -2]), (3.4, [0, 0, 0])], chan='pos')
    for k, s in enumerate(('R', 'C', 'L')):
        d = 0.18 * k
        neck(c, s, [(0.7, [-26, 0, 0], 'easeInOutCubic'), (1.0 + d, [18, 34, 0], 'easeOutCubic'), (2.4 + d, [18, -38, 0], 'easeInOutSine'),
                    (2.75 + d * 0.5, [6, -20, 0]), (3.4, [0, 0, 0])], lag=0.04)
        c.keys(JAW[s], [(0.7, [-4, 0, 0]), (1.0 + d, [32, 0, 0], 'easeOutBack'), (2.4 + d, [30, 0, 0]), (2.8, [4, 0, 0])])
    c.osc('Torso', [0, 0, 0.6], 0.14, 1.0, 2.7)
    tail(c, [(1.0, [0, -18, 0]), (2.6, [0, 22, 0], 'easeInOutSine'), (3.4, [0, 0, 0])], lag=0.1, grow=1.15)
    for s in 'LR':
        wings(c, 'U', s, [(0.7, 0.4, 15, 0), (1.0, 0.6, 22, -8, 'easeOutCubic'), (2.6, 0.6, 20, -8), (3.4, 0, 0, 0)])
    plant_both(c)
    return c


@clip('dive_impact')
def dive_impact(rig):
    """Sovereign Dive, the landing: he hits the ground at speed, the legs fold deep, the wings slam out flat to the sides (the shockwave, at 0.1 s),
    the heads whip down and recoil, then he heaves himself up out of the crater."""
    c = Clip(rig, 1.6)
    c.keys('body', [(0.0, [0, 18, -6]), (0.1, [0, -20, 0], 'easeInQuart'), (0.35, [0, -22, 0], 'easeOutQuad'), (0.9, [0, -12, 0]), (1.6, [0, 0, 0])], chan='pos')
    c.keys('body', [(0.0, [22, 0, 0]), (0.12, [16, 0, 0], 'easeInQuart'), (0.4, [10, 0, 0]), (1.6, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.0, 0.3, 10, -50), (0.1, 1.1, -10, -10, 'easeOutQuart'), (0.5, 1.0, -6, -6), (1.0, 0.4, 10, 0), (1.6, 0, 0, 0)])
        wings(c, 'L', s, [(0.0, 0.2, 5, -45), (0.1, 1.1, -10, -10, 'easeOutQuart'), (0.5, 1.0, -6, -6), (1.6, 0, 0, 0)])
    for s in 'CLR':
        neck(c, s, [(0.0, [-24, 0, 0]), (0.16, [34, 0, 0], 'easeOutQuad'), (0.45, [-10, 0, 0], 'easeInOutSine'), (0.8, [6, 0, 0]), (1.6, [0, 0, 0])], lag=0.04,
             grow=1.1)
    tail(c, [(0.0, [-24, 0, 0]), (0.18, [20, 0, 0], 'easeOutQuad'), (0.6, [-6, 0, 0]), (1.6, [0, 0, 0])], lag=0.06, grow=1.1)
    plant_both(c)
    return c


@clip('coronation_cast')
def coronation_cast(rig):
    """Coronation, in the air: he climbs into a high hover, spreads all four wings into a crown, the three heads turn outward and down like
    the points of a crown and charge (jaws open, held), then all fire together at 2.0 s."""
    c = Clip(rig, 2.6)
    c.keys('body', [(0.0, [0, 24, 0]), (0.8, [0, 34, 0], 'easeOutCubic'), (1.9, [0, 36, 0]), (2.05, [0, 31, 0], 'easeOutQuad'), (2.6, [0, 24, 0])], chan='pos')
    c.keys('body', [(0.8, [-12, 0, 0]), (1.9, [-12, 0, 0]), (2.05, [-4, 0, 0], 'easeOutQuad'), (2.6, [-6, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.8, 1.1, 40, -16, 'easeOutBack'), (1.9, 1.1, 42, -18), (2.05, 1.0, 10, -6, 'easeOutQuad'), (2.6, 1.0, 15, 0)])
        wings(c, 'L', s, [(0.8, 1.05, 25, -16, 'easeOutBack'), (1.9, 1.05, 26, -18), (2.05, 1.0, 5, -6, 'easeOutQuad'), (2.6, 1.0, 8, 0)])
        neck(c, s, [(1.0, [24, -40 * SG[s], 0], 'easeInOutCubic'), (1.9, [26, -42 * SG[s], 0]), (2.05, [14, -38 * SG[s], 0], 'easeOutQuad'), (2.6, [6, 0, 0])],
             lag=0.05)
        th, sh, ft = LEG[s]
        c.keys(th, [(0.0, [-20, 0, 0]), (2.6, [-20, 0, 0])], absolute=False)
        c.keys(sh, [(0.0, [30, 0, 0]), (2.6, [30, 0, 0])])
        c.keys(ft, [(0.0, [35, 0, 0]), (2.6, [35, 0, 0])])
    neck(c, 'C', [(1.0, [36, 0, 0], 'easeInOutCubic'), (1.9, [38, 0, 0]), (2.05, [26, 0, 0], 'easeOutQuad'), (2.6, [6, 0, 0])], lag=0.05)
    for s in 'CLR':
        c.keys(JAW[s], [(1.2, [6, 0, 0]), (1.5, [34, 0, 0], 'easeOutBack'), (1.95, [32, 0, 0]), (2.05, [40, 0, 0], 'easeOutQuad'), (2.4, [20, 0, 0]), (2.6, [8, 0, 0])])
    c.osc('Torso', [0.8, 0, 0.8], 0.13, 1.4, 1.95)
    tail(c, [(0.8, [-14, 0, 0]), (1.9, [-14, 0, 0]), (2.1, [6, 0, 0], 'easeOutQuad'), (2.6, [-6, 0, 0])], lag=0.08, grow=1.1)
    return c


@clip('bite_combo')
def bite_combo(rig):
    """Three-crown combo: fire head strikes (0.35 s), frost head from the other side (0.75 s), then the crown head drives straight in as he steps
    into it (1.2 s). Each head cocks back before it strikes and recoils after."""
    c = Clip(rig, 1.9)
    for s, t0, yaw in (('L', 0.35, 12), ('R', 0.75, -12)):
        neck(c, s, [(t0 - 0.2, [-18, -yaw, 0], 'easeOutQuad'), (t0, [26, yaw, 0], 'easeInQuart'), (t0 + 0.2, [18, yaw * 0.6, 0], 'easeOutQuad'),
                    (t0 + 0.55, [0, 0, 0])], lag=0.025, grow=1.05)
        c.keys(JAW[s], [(t0 - 0.2, [0, 0, 0]), (t0 - 0.05, [38, 0, 0], 'easeOutQuad'), (t0 + 0.02, [0, 0, 0], 'easeInQuart'), (t0 + 0.3, [4, 0, 0])])
    neck(c, 'C', [(0.95, [-24, 0, 0], 'easeOutQuad'), (1.2, [30, 0, 0], 'easeInQuart'), (1.45, [22, 0, 0], 'easeOutQuad'), (1.9, [0, 0, 0])], lag=0.025, grow=1.05)
    c.keys(JAW['C'], [(0.95, [0, 0, 0]), (1.12, [40, 0, 0], 'easeOutQuad'), (1.22, [0, 0, 0], 'easeInQuart'), (1.5, [4, 0, 0])])
    c.keys('Torso', [(0.15, [0, 6, 0]), (0.35, [4, -8, 0], 'easeInQuart'), (0.55, [0, 6, 0]), (0.75, [4, 8, 0], 'easeInQuart'), (0.95, [-6, 0, 0]),
                     (1.2, [10, 0, 0], 'easeInQuart'), (1.9, [0, 0, 0])])
    c.keys('body', [(0.95, [0, 0, 3]), (1.2, [0, -5, -8], 'easeInQuart'), (1.5, [0, -4, -6]), (1.9, [0, 0, 0])], chan='pos')
    tail(c, [(0.35, [0, 8, 0]), (0.75, [0, -8, 0]), (1.2, [-8, 0, 0], 'easeOutQuad'), (1.9, [0, 0, 0])], lag=0.06, grow=1.1)
    c.plant(LEG['L'])
    c.plant(LEG['R'], feet=lambda t: ((9 * math.sin(math.pi * (t - 0.85) / 0.35)) if 0.85 <= t <= 1.2 else 0.0,
                                      (-10 * (0.5 - 0.5 * math.cos(math.pi * min(1, (t - 0.85) / 0.35)))) if 0.85 <= t <= 1.55 else (-10 if 1.55 < t < 1.7 else
                                      (-10 * max(0, 1 - (t - 1.7) / 0.2)) if t >= 1.7 else 0.0)))
    return c


@clip('head_sweep')
def head_sweep(rig):
    """A fast backhand: the crown head swings low and wide across his front from the fire side to the frost side, knocking aside anyone at the
    flank (contact 0.35 to 0.55 s), the side heads lifting out of its way."""
    c = Clip(rig, 1.0)
    neck(c, 'C', [(0.18, [6, -36, 0], 'easeOutQuad'), (0.55, [22, 40, 0], 'easeInOutQuart'), (0.7, [18, 44, 0], 'easeOutQuad'), (1.0, [0, 0, 0])], lag=0.03,
         grow=1.1)
    for s in 'LR':
        neck(c, s, [(0.2, [-20, 0, 0]), (0.7, [-18, 0, 0]), (1.0, [0, 0, 0])], lag=0.04)
    c.keys('Torso', [(0.18, [2, -8, 0]), (0.55, [6, 12, 0], 'easeInOutQuart'), (1.0, [0, 0, 0])])
    c.keys('body', [(0.18, [0, -4, 0]), (0.55, [0, 6, 0], 'easeInOutQuart'), (1.0, [0, 0, 0])])
    tail(c, [(0.2, [0, 10, 0]), (0.6, [0, -14, 0]), (1.0, [0, 0, 0])], lag=0.06, grow=1.1)
    plant_both(c)
    return c


@clip('tail_hammer')
def tail_hammer(rig):
    """Tail Hammer, for whoever is behind him: the tail coils high over his back, hangs there, then comes down like a felled tree onto the ground
    behind him (impact 1.05 s), the body pitched forward to throw it."""
    c = Clip(rig, 1.9)
    tail(c, [(0.6, [24, 0, 0], 'easeInOutCubic'), (0.85, [28, 0, 0]), (1.05, [-36, 0, 0], 'easeInQuart'), (1.2, [-30, 0, 0], 'easeOutQuad'),
                   (1.9, [0, 0, 0])], lag=0.04, grow=1.15)
    c.keys('body', [(0.6, [-8, 0, 0], 'easeInOutCubic'), (0.85, [-9, 0, 0]), (1.05, [10, 0, 0], 'easeInQuart'), (1.9, [0, 0, 0])])
    c.keys('body', [(0.6, [0, 3, 2]), (1.05, [0, -6, -3], 'easeInQuart'), (1.9, [0, 0, 0])], chan='pos')
    for s in 'CLR':
        neck(c, s, [(0.6, [-10, 0, 0]), (1.05, [16, 0, 0], 'easeInQuart'), (1.4, [6, 0, 0]), (1.9, [0, 0, 0])], lag=0.04)
    for s in 'LR':
        wings(c, 'U', s, [(0.6, 0.3, 10, 6), (1.05, 0.5, 20, -10, 'easeInQuart'), (1.9, 0, 0, 0)])
    plant_both(c)
    return c


@clip('wing_buffet')
def wing_buffet(rig):
    """For whoever is under his chins or at his chest: the lower wings sweep forward and inward low over the ground in one hard stroke (contact 0.4
    to 0.55 s), shoving everything in front of him out; he leans back into it."""
    c = Clip(rig, 1.2)
    for s in 'LR':
        wings(c, 'L', s, [(0.25, 0.9, 10, -30, 'easeOutQuad'), (0.5, 1.0, -15, 60, 'easeInQuart'), (0.7, 1.0, -12, 54, 'easeOutQuad'), (1.2, 0, 0, 0)])
        wings(c, 'U', s, [(0.25, 0.3, 15, -10), (0.5, 0.3, 5, 16, 'easeInQuart'), (1.2, 0, 0, 0)])
    c.keys('body', [(0.25, [6, 0, 0]), (0.5, [-8, 0, 0], 'easeInQuart'), (1.2, [0, 0, 0])])
    c.keys('body', [(0.25, [0, -3, -2]), (0.5, [0, 2, 3], 'easeInQuart'), (1.2, [0, 0, 0])], chan='pos')
    for s in 'CLR':
        neck(c, s, [(0.25, [6, 0, 0]), (0.5, [-14, 0, 0], 'easeInQuart'), (1.2, [0, 0, 0])], lag=0.04)
    plant_both(c)
    return c


# ------------------------------------------------------------------ reactions

def flinch(rig, where):
    """Hit hard enough to feel it: from the front he rocks back, from a side the body twists away from the blow and that side's head jerks up."""
    c = Clip(rig, 0.8)
    if where == 'F':
        c.keys('body', [(0.08, [-8, 0, 0], 'easeOutQuad'), (0.35, [2, 0, 0], 'easeInOutSine'), (0.8, [0, 0, 0])])
        c.keys('body', [(0.08, [0, 2, 4], 'easeOutQuad'), (0.8, [0, 0, 0])], chan='pos')
        for s in 'CLR':
            neck(c, s, [(0.1, [-16, 0, 0], 'easeOutQuad'), (0.4, [6, 0, 0], 'easeInOutSine'), (0.8, [0, 0, 0])], lag=0.03, grow=1.1)
    else:
        g = 1 if where == 'L' else -1          # struck on the L side: twists toward R and rolls away (top toward R: -z)
        c.keys('body', [(0.08, [0, 8 * g, -6 * g], 'easeOutQuad'), (0.4, [0, -2 * g, 1 * g], 'easeInOutSine'), (0.8, [0, 0, 0])])
        c.keys('Torso', [(0.1, [0, 6 * g, -4 * g], 'easeOutQuad'), (0.45, [0, -2 * g, 0]), (0.8, [0, 0, 0])])
        hit, other = (('L', 'R') if where == 'L' else ('R', 'L'))
        neck(c, hit, [(0.08, [-22, 10 * g, 0], 'easeOutQuad'), (0.4, [6, 0, 0], 'easeInOutSine'), (0.8, [0, 0, 0])], lag=0.03, grow=1.1)
        neck(c, 'C', [(0.1, [-10, 6 * g, 0], 'easeOutQuad'), (0.45, [4, 0, 0]), (0.8, [0, 0, 0])], lag=0.03)
        neck(c, other, [(0.12, [-6, 0, 0], 'easeOutQuad'), (0.8, [0, 0, 0])], lag=0.03)
        wings(c, 'U', hit, [(0.08, 0.35, 15, 0, 'easeOutQuad'), (0.5, 0.05, 0, 0), (0.8, 0, 0, 0)])
    tail(c, [(0.1, [8, 0, 0], 'easeOutQuad'), (0.45, [-4, 0, 0]), (0.8, [0, 0, 0])], lag=0.05, grow=1.1)
    for s in 'CLR':
        c.keys(JAW[s], [(0.06, [24, 0, 0], 'easeOutQuad'), (0.35, [2, 0, 0])])
    plant_both(c)
    return c


@clip('flinch_front')
def flinch_front(rig):
    return flinch(rig, 'F')


@clip('flinch_left')
def flinch_left(rig):
    return flinch(rig, 'L')


@clip('flinch_right')
def flinch_right(rig):
    return flinch(rig, 'R')


@clip('flinch_rear')
def flinch_rear(rig):
    """Struck from behind: the body lurches forward onto its front, the three necks fling up and out, the wings snap open, the tail whips up
    where it was hit and he catches his stance."""
    c = Clip(rig, 0.9)
    c.keys('body', [(0.08, [9, 0, 0], 'easeOutQuad'), (0.35, [-3, 0, 0], 'easeInOutSine'), (0.9, [0, 0, 0])])
    c.keys('body', [(0.08, [0, -1, -5], 'easeOutQuad'), (0.35, [0, 0, 1.5]), (0.9, [0, 0, 0])], chan='pos')
    for k, s in enumerate('CLR'):
        neck(c, s, [(0.1 + 0.02 * k, [-20, 6 * (k - 1), 0], 'easeOutQuad'), (0.45, [8, 0, 0], 'easeInOutSine'), (0.9, [0, 0, 0])], lag=0.03, grow=1.1)
        c.keys(JAW[s], [(0.08, [28, 0, 0], 'easeOutQuad'), (0.4, [2, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.08, 0.7, 24, 0, 'easeOutQuad'), (0.5, 0.1, 2, 0), (0.9, 0, 0, 0)])
        wings(c, 'L', s, [(0.1, 0.5, 12, 0, 'easeOutQuad'), (0.55, 0.05, 0, 0), (0.9, 0, 0, 0)])
    tail(c, [(0.06, [-26, 10, 0], 'easeOutQuad'), (0.4, [8, -6, 0]), (0.9, [0, 0, 0])], lag=0.05, grow=1.1)
    plant_both(c)
    return c


@clip('flinch_heavy')
def flinch_heavy(rig):
    """One huge blow (8 percent of his health at once): he rears back on his hind legs for a beat with all three heads thrown to the sky and
    roaring, the wings flung open, the tail lashing, then crashes down onto his front and rocks onto his feet."""
    c = Clip(rig, 1.5)
    c.keys('body', [(0.15, [-20, 0, 0], 'easeOutQuad'), (0.5, [-14, 0, 0]), (0.8, [8, 0, 0], 'easeInQuad'), (1.1, [-2, 0, 0], 'easeOutQuad'), (1.5, [0, 0, 0])])
    c.keys('body', [(0.15, [0, 5, 7], 'easeOutQuad'), (0.5, [0, 4, 6]), (0.8, [0, -2, -3], 'easeInQuad'), (1.5, [0, 0, 0])], chan='pos')
    for k, s in enumerate('CLR'):
        neck(c, s, [(0.14 + 0.03 * k, [-34, 10 * (k - 1), 0], 'easeOutQuad'), (0.55, [-28, 0, 0]), (0.85, [18, 0, 0], 'easeInQuad'),
                    (1.2, [-4, 0, 0]), (1.5, [0, 0, 0])], lag=0.04, grow=1.1)
        c.keys(JAW[s], [(0.12, [44, 0, 0], 'easeOutQuad'), (0.6, [40, 0, 0]), (0.9, [6, 0, 0]), (1.5, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.15, 1.0, 34, 0, 'easeOutQuad'), (0.6, 0.9, 28, 0), (0.95, 0.2, -8, 0, 'easeInQuad'), (1.5, 0, 0, 0)])
        wings(c, 'L', s, [(0.18, 0.8, 22, 0, 'easeOutQuad'), (0.6, 0.7, 18, 0), (1.0, 0.1, -4, 0), (1.5, 0, 0, 0)])
    tail(c, [(0.15, [-20, 18, 0], 'easeOutQuad'), (0.5, [-10, -16, 0]), (0.85, [12, 0, 0], 'easeInQuad'), (1.5, [0, 0, 0])], lag=0.06, grow=1.1)
    plant_both(c)
    return c


@clip('stagger_heavy')
def stagger_heavy(rig):
    """A blow that moves him (a broken pin, a charge into a wall): rocked back onto one leg, a catching step back, the heads reeling out of step."""
    c = Clip(rig, 1.8)
    c.keys('body', [(0.12, [-12, -4, 6], 'easeOutQuad'), (0.5, [-6, 3, -3], 'easeInOutSine'), (0.9, [4, -2, 2]), (1.3, [-2, 0, 0]), (1.8, [0, 0, 0])])
    c.keys('body', [(0.12, [0, 4, 6], 'easeOutQuad'), (0.5, [0, -6, 10], 'easeInOutSine'), (0.9, [0, -3, 8]), (1.8, [0, 0, 0])], chan='pos')
    for k, s in enumerate('CLR'):
        neck(c, s, [(0.12 + 0.05 * k, [-24, 10 * (k - 1), 6 * (1 - k)], 'easeOutQuad'), (0.6 + 0.08 * k, [14, -8 * (k - 1), -4 * (1 - k)], 'easeInOutSine'),
                    (1.1 + 0.05 * k, [-4, 4 * (k - 1), 0]), (1.8, [0, 0, 0])], lag=0.05, grow=1.1)
        c.keys(JAW[s], [(0.1, [26, 0, 0], 'easeOutQuad'), (0.7, [10, 0, 0]), (1.4, [0, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.12, 0.6, 20, 0, 'easeOutQuad'), (0.6, 0.25, 5, 0), (1.0, 0.35, 10, 0), (1.8, 0, 0, 0)])
    tail(c, [(0.15, [16, 0, 0], 'easeOutQuad'), (0.6, [-10, 8, 0]), (1.1, [4, -6, 0]), (1.8, [0, 0, 0])], lag=0.07, grow=1.1)
    c.plant(LEG['L'])
    c.plant(LEG['R'], feet=lambda t: ((10 * math.sin(math.pi * (t - 0.2) / 0.35)) if 0.2 <= t <= 0.55 else 0.0,
                                      (14 * (0.5 - 0.5 * math.cos(math.pi * min(1, (t - 0.2) / 0.35)))) if 0.2 <= t <= 1.2 else
                                      (14 * max(0, 1 - (t - 1.2) / 0.45)) if t > 1.2 else 0.0))
    return c


@clip('knockdown')
def knockdown(rig):
    """Felled (the long opening after his ground charge goes into the rampart, or a broken leg zone): he keels over onto his side, the body
    crashing down, the wings crumpling, the three heads hitting the ground one after the other; he lies there."""
    c = Clip(rig, 1.8, loop='hold')
    c.keys('body', [(0.3, [0, 0, -10], 'easeInOutSine'), (0.75, [6, 0, 62], 'easeInQuad'), (0.9, [5, 0, 56], 'easeOutQuad'), (1.05, [6, 0, 60]), (1.8, [6, 0, 60])])
    c.keys('body', [(0.3, [0, 2, 0]), (0.75, [-16, -40, 0], 'easeInQuad'), (0.9, [-15, -36, 0], 'easeOutQuad'), (1.05, [-16, -40, 0]), (1.8, [-16, -40, 0])],
           chan='pos')
    for k, s in enumerate(('L', 'C', 'R')):
        t0 = 0.8 + 0.12 * k
        neck(c, s, [(0.4, [-14, 0, 0]), (t0, [30, 0, -20], 'easeInQuad'), (t0 + 0.12, [24, 0, -18], 'easeOutQuad'), (t0 + 0.25, [28, 0, -20]), (1.8, [28, 0, -20])],
             lag=0.04, grow=1.1)
        c.keys(JAW[s], [(t0, [6, 0, 0]), (t0 + 0.1, [20, 0, 0], 'easeOutQuad'), (1.8, [14, 0, 0])])
    for s in 'LR':
        wings(c, 'U', s, [(0.4, 0.45, 15, 0), (0.8, 0.6, -15, 10, 'easeInQuad'), (1.0, 0.55, -10, 8, 'easeOutQuad'), (1.8, 0.55, -12, 8)])
        wings(c, 'L', s, [(0.5, 0.3, 10, 0), (0.8, 0.5, -15, 10, 'easeInQuad'), (1.8, 0.5, -12, 8)])
        th, sh, ft = LEG[s]
        c.keys(th, [(0.75, [-30, 0, 0], 'easeInQuad'), (1.8, [-30, 0, 0])])
        c.keys(sh, [(0.75, [40, 0, 0], 'easeInQuad'), (1.8, [40, 0, 0])])
    tail(c, [(0.5, [-10, 0, 0]), (0.85, [10, 0, 14], 'easeInQuad'), (1.0, [6, 0, 10], 'easeOutQuad'), (1.8, [8, 0, 12])], lag=0.06, grow=1.1)
    # held at the end (no return to idle): get_up follows
    for b in list(c.ch):
        for ch in c.ch[b]:
            keys = c.ch[b][ch]
            last = max(keys)
            if last < 1.8:
                keys[1.8] = keys[last]
    return c


@clip('get_up')
def get_up(rig):
    """From where knockdown leaves him: the heads lift first, a wing braces against the ground, he heaves the body upright and shakes it off."""
    kd = OWN_BUILT['knockdown']
    c = Clip(rig, 2.0)
    for b, chans in kd.ch.items():
        for ch, keys in chans.items():
            if not keys:
                continue
            v = keys[max(keys)]
            c.ch.setdefault(b, {}).setdefault(ch, {})[0] = (v[0], 'linear', None)
    c.keys('body', [(0.5, [4, 0, 50], 'easeInOutSine'), (1.2, [-6, 0, 4], 'easeInOutCubic'), (1.45, [2, 0, -3], 'easeOutQuad'), (2.0, [0, 0, 0])])
    c.keys('body', [(0.5, [-14, -32, 0], 'easeInOutSine'), (1.2, [0, -4, 0], 'easeInOutCubic'), (1.45, [0, -6, 0]), (2.0, [0, 0, 0])], chan='pos')
    for k, s in enumerate('CLR'):
        neck(c, s, [(0.35, [-18, 0, -8], 'easeOutQuad'), (1.0, [-8, 0, 0]), (1.5, [6, 0, 0]), (2.0, [0, 0, 0])], lag=0.05)
    wings(c, 'U', 'L', [(0.5, 0.9, -30, 0, 'easeOutQuad'), (1.2, 0.4, 10, 0), (2.0, 0, 0, 0)])
    wings(c, 'U', 'R', [(0.5, 0.5, -5, 0), (1.2, 0.4, 10, 0), (2.0, 0, 0, 0)])
    for s in 'LR':
        th, sh, ft = LEG[s]
        c.keys(th, [(0.5, [-24, 0, 0]), (1.2, [0, 0, 0], 'easeInOutCubic')])
        c.keys(sh, [(0.5, [30, 0, 0]), (1.2, [0, 0, 0], 'easeInOutCubic')])
    c.osc('Torso', [0, 6, 4], 0.18, 1.45, 1.95)
    tail(c, [(0.6, [6, 0, 8]), (1.3, [-6, 0, 0]), (2.0, [0, 0, 0])], lag=0.07, grow=1.1)
    for s in 'LR':      # feet planted once he is up
        th, sh, ft = LEG[s]
    return c


@clip('death_crown')
def death_crown(rig):
    """His death: the frost head sags and falls first, then the fire head; the crown head fights on, rearing up toward the sky with a last roar
    while the body sinks to its knees, then it too falls and the wings fold over him."""
    c = Clip(rig, 4.5, loop='hold')
    neck(c, 'R', [(0.3, [-12, 0, 0]), (0.9, [38, 10, -16], 'easeInQuad'), (1.05, [32, 10, -14], 'easeOutQuad'), (4.5, [36, 10, -16])], lag=0.05, grow=1.1)
    neck(c, 'L', [(0.9, [-8, 0, 0]), (1.6, [38, -10, 16], 'easeInQuad'), (1.75, [32, -10, 14], 'easeOutQuad'), (4.5, [36, -10, 16])], lag=0.05, grow=1.1)
    c.keys(JAW['R'], [(0.3, [30, 0, 0], 'easeOutQuad'), (1.0, [18, 0, 0]), (4.5, [16, 0, 0])])
    c.keys(JAW['L'], [(1.0, [30, 0, 0], 'easeOutQuad'), (1.7, [18, 0, 0]), (4.5, [16, 0, 0])])
    neck(c, 'C', [(1.4, [6, 0, 0]), (2.2, [-46, 0, 0], 'easeOutCubic'), (2.9, [-44, 0, 4]), (3.5, [44, 0, 10], 'easeInQuad'), (3.65, [38, 0, 8], 'easeOutQuad'),
                  (4.5, [42, 0, 10])], lag=0.05, grow=1.1)
    c.keys(JAW['C'], [(2.0, [0, 0, 0]), (2.25, [42, 0, 0], 'easeOutBack'), (2.9, [38, 0, 0]), (3.5, [20, 0, 0]), (4.5, [18, 0, 0])])
    c.osc('neck3', [2, 0, 2], 0.12, 2.25, 2.9)
    c.keys('body', [(1.0, [0, -4, 0]), (2.3, [0, -10, 0], 'easeInOutSine'), (3.5, [0, -30, 0], 'easeInQuad'), (3.65, [0, -27, 0], 'easeOutQuad'), (4.5, [0, -29, 0])],
           chan='pos')
    c.keys('body', [(2.3, [-6, 0, 4]), (3.5, [12, 0, 10], 'easeInQuad'), (3.7, [10, 0, 8], 'easeOutQuad'), (4.5, [11, 0, 9])])
    for s in 'LR':
        wings(c, 'U', s, [(2.2, 1.0, 30, -10, 'easeOutCubic'), (3.4, 0.9, 25, -10), (4.2, 0.6, -20, 30, 'easeInOutSine'), (4.5, 0.6, -22, 30)])
        wings(c, 'L', s, [(2.2, 0.6, 10, -10), (3.5, 0.5, -10, 10, 'easeInQuad'), (4.5, 0.5, -12, 12)])
        th, sh, ft = LEG[s]
        c.keys(th, [(2.3, [-12, 0, 0]), (3.5, [-52, 0, 0], 'easeInQuad'), (4.5, [-52, 0, 0])])
        c.keys(sh, [(2.3, [16, 0, 0]), (3.5, [74, 0, 0], 'easeInQuad'), (4.5, [74, 0, 0])])
        c.keys(ft, [(3.5, [-20, 0, 0], 'easeInQuad'), (4.5, [-20, 0, 0])])
    tail(c, [(2.3, [-6, 0, 0]), (3.5, [14, 10, 0], 'easeInQuad'), (3.7, [10, 8, 0], 'easeOutQuad'), (4.5, [12, 10, 0])], lag=0.07, grow=1.1)
    for b in list(c.ch):          # held where it falls
        for ch in c.ch[b]:
            keys = c.ch[b][ch]
            last = max(keys)
            if last < 4.5:
                keys[4.5] = keys[last]
    return c


OWN_BUILT = {}


def main():
    d = json.load(open(ANIM))
    A = d['animations']
    rig = Rig(GEO, A['idle'])
    only = set(sys.argv[1:])
    for name, f in OWN:
        c = f(rig)
        OWN_BUILT[name] = c
        if only and name not in only and not (name == 'knockdown' and 'get_up' in only):
            continue
        A[name] = c.build()
    json.dump(d, open(ANIM, 'w'), separators=(',', ':'))
    print(len(OWN), 'clips:', ' '.join(n for n, _ in OWN))


if __name__ == '__main__':
    main()
