#!/usr/bin/env python3
"""Zamtrios's clips (M3H, 0.269), on tools/beastrig.py (docs/beasts/ZAMTRIOS.md, PITFALLS.md).

THE BRIEF
  Body: a shark-headed amphibian wyvern on four sprawled limbs, its hide sheathed in ice plates (icearmor on the head, bodyicearmor on the back),
  a long tail. In the games it slides on its belly over ice and puffs itself up into a spiked ice ball.
  Character: heavy and slippery: a slow waddle on land (walk 1.6 b/s), a belly SLIDE where it is fast; it puffs up when angered.
  Signatures (0.269, props in M3hFx/ZamtriosMoves): Ice Spike Line (it slams down, a line of ice spikes erupts toward its prey), Puff-Up
  Shard Burst (it swells to twice its girth, spikes rising, and bursts a ring of ice shards outward), Belly Slide (a fast slide that leaves
  frost behind and bowls through its prey).
"""

import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B, ease_keys  # noqa: E402

P = ''   # M3H clips are bare names (the generated ones g_...)
GEO = os.path.join(br.RES, 'geo/m3h/zamtriosremaster.geo.json')
ANIM = os.path.join(br.RES, 'animations/m3h/zamtriosremaster.animation.json')
LEGS = [br.Leg('lh', ['leftleg', 'lowerleftleg', 'leftfoot'], 'l', 'hind', 'ik', 'rest'),
        br.Leg('rh', ['rightleg', 'lowerrightleg', 'rightfoot'], 'r', 'hind', 'ik', 'rest'),
        br.Leg('lf', ['leftarm', 'lowerleftarm', 'lefthand'], 'l', 'fore', 'fore3'),
        br.Leg('rf', ['rightarm', 'lowerrightarm', 'righthand'], 'r', 'fore', 'fore3')]
for _l in LEGS[2:]:   # the sprawled fore limbs (hands 39 px out), solved in 3D: paws under the elbows, wide like a frog's
    _l.tuck, _l.reach, _l.wrist_y, _l.stiff, _l.home = 36.0, -2.0, 11.0, 1.5, (0.0, 0.0, -0.3, 0.0, 0.2)
N = br.Beast(GEO, 1.0, LEGS, 'body', 'chest', ['neck', 'neck2'], 'head', 'jaw', ['tail1', 'tail2'], pelvis='pelvis')
N.plant_auto = True
SWAP = {'lh': 'rh', 'lf': 'rf'}
FX = ['specialfx1', 'specialfx2', 'specialfx3', 'specialfx4']   # the source's ground patch, claw slashes and falling shards

WALK = 1.6   # 0.269: a waddle on land (its speed is the belly slide)
WALK_SEQ = {'lh': 0.0, 'lf': 0.25, 'rh': 0.5, 'rf': 0.75}      # a cat's lateral walk
TROT_SEQ = {'lh': 0.0, 'rf': 0.0, 'rh': 0.5, 'lf': 0.5}
GALLOP_SEQ = {'lh': 0.0, 'rh': 0.1, 'rf': 0.45, 'lf': 0.55}    # rotary
BOUND_SEQ = {'lh': 0.0, 'rh': 0.04, 'lf': 0.5, 'rf': 0.56}     # its sprint: hinds together, fores together

HITS = {}   # clip name -> its blow as a fraction of its length (BeastKits' hit), printed by --hits


def snap(*poses):
    """Pose-to-pose: [(t_in, t_out, value), ...] -> beats that hold each value from t_in to t_out and snap between."""
    out = [(0, 0)]
    for a, b, v in poses:
        out += [(a, v), (b, v)]
    return out


def curve(f, t0, t1, n=24):
    return [(t0 + (t1 - t0) * i / n, f(t0 + (t1 - t0) * i / n)) for i in range(n + 1)]


def merge(*parts):
    out = {}
    for p in parts:
        for k, v in p.items():
            out.setdefault(k, []).extend(v)
    return {k: sorted({t: x for t, x in v}.items()) for k, v in out.items()}


def mk(a, name, L, H, beats):
    a[name] = br.act(N, L, beats)
    HITS[name] = H / L
    return a[name]


def step(leg, t, up=10, dz=-12, dur=0.22, back=0.0):
    """One quick step of a paw during a blow: lifted `up`, set down `dz` forward (- is forward), held until `back` (0: 0.45 s on), then home."""
    back = back or t + 0.45
    y = [(t - dur, 0), (t - dur * 0.5, up), (t, 0)]
    z = [(t - dur, 0), (t, dz), (back, dz), (back + 0.3, 0)]
    y += [(back + 0.05, 0), (back + 0.15, up * 0.6), (back + 0.3, 0)]
    return {leg + '_y': y, leg + '_z': z}


def finc(c, t, out=0.0, side=0):
    pass   # no fins


def flare(L_beats, k=1.0):
    return {}


def flare1(L_beats, side, k=1.0):
    return {}


# ------------------------------------------------------------------------------------------------------------------------ movement

def movement():
    m = {}
    m['walk'] = br.gait(N, 1.5, WALK, 0.68, 7, WALK_SEQ, drop=3, bob=1.0, roll=3, head_low=4, tail_amp=4, tail_lift=2, spine=5)
    m['g_prowl'] = br.gait(N, 2.4, WALK * 0.55, 0.76, 5, WALK_SEQ, drop=9, bob=0.5, roll=2, head_low=10, tail_amp=2, tail_lift=-3, spine=5)   # the stalk
    m['g_trot'] = br.gait(N, 0.78, WALK * 1.8, 0.5, 9, TROT_SEQ, drop=4, lean=2, bob=1.4, roll=3, head_low=6, tail_amp=3, spine=3)
    m['g_gallop'] = br.gait(N, 0.66, WALK * 3.0, 0.5, 10, TROT_SEQ, drop=3, lean=3, bob=2.0, roll=3, head_low=6, tail_amp=3, spine=3)
    m['run'] = br.gait(N, 0.6, 6.0, 0.5, 10, TROT_SEQ, drop=3, lean=4, bob=2.4, roll=3, head_low=8, tail_amp=3, tail_lift=2, spine=3)   # a lumbering lope
    m['sprint'] = m['run']
    m['g_back'] = br.gait(N, 1.8, WALK * 0.7, 0.68, 6, WALK_SEQ, back=True, drop=6, lean=-2, head_low=6, tail_amp=4, tail_lift=3)
    for name, d in (('g_strafe_l', -1), ('g_strafe_r', 1)):   # a cat's side-step: low, the head turned in on its prey
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -16 * d)
            c.add('neck2', 'rotation', t, 1, -10 * d)
            c.add('tail1', 'rotation', t, 1, 8 * d)
        m[name] = br.gait(N, 1.5, 0.4, 0.64, 7, TROT_SEQ, drop=6, bob=1.2, roll=4, head_low=8, tail_amp=6, tail_lift=2, extra=ex)
    for name, d in (('g_turn_l', -1), ('g_turn_r', 1)):
        def ex(c, t, p, d=d):
            c.add('chest', 'rotation', t, 1, 10 * d)
            c.add('neck', 'rotation', t, 1, 16 * d)
            c.add('neck2', 'rotation', t, 1, 10 * d)
            c.add('tail1', 'rotation', t, 1, -10 * d)
        m[name] = br.gait(N, 1.4, 0.5, 0.62, 6, TROT_SEQ, drop=3, bob=0.8, roll=2, tail_amp=6, extra=ex)
    for name, d in (('g_circle_l', -1), ('g_circle_r', 1)):   # circling its prey: shoulders up, head low and turned in
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -22 * d)
            c.add('neck2', 'rotation', t, 1, -12 * d)
            c.add('tail1', 'rotation', t, 1, 12 * d)
        m[name] = br.gait(N, 1.6, WALK * 0.8, 0.66, 6, WALK_SEQ, drop=8, bob=0.9, roll=3, head_low=12, tail_amp=6, tail_lift=3, extra=ex)
    m['g_wade'] = br.gait(N, 2.0, WALK * 0.7, 0.66, 14, WALK_SEQ, drop=-2, lean=-3, head_low=-6, tail_amp=6, tail_lift=10)
    return m


# ------------------------------------------------------------------------------------------------------------------------ idles

def idle_calm(c, t, p):
    """Patient: low and still, the weight shifting slowly, a long look round, the jaw parting on the breath, the tail tip never quite still."""
    shift = ease_keys([(0, 0), (2, 0.5), (4, 0.5), (5.5, -0.4), (7.5, -0.4), (8, 0)], t)
    yaw = ease_keys([(0, 0), (1.5, 18), (3.5, 18), (5, -14), (7, -14), (8, 0)], t)
    br_ = br.stand(N, c, t, crouch=3, shift=shift, bend=0.35 * yaw, arch=3)
    br.look(N, c, t, yaw, -2 + 1.5 * br_)
    br.tail_sway(N, c, t, 3.0, rate=0.15, lift=1)
    c.add('tail2', 'rotation', t, 1, 16 * math.sin(2 * math.pi * 0.8 * t))
    c.add('jaw', 'rotation', t, 0, 2 + 2 * max(0, br_))
    finc(c, t, 4 + 3 * br_)


def idle_look(c, t, p):
    yaw = ease_keys([(0, 0), (0.6, 40), (2.0, 40), (2.5, 0), (4.6, 0), (5.2, -42), (6.6, -42), (7.2, 0)], t)
    br.stand(N, c, t, crouch=ease_keys([(0, 3), (2.4, 3), (2.8, 0), (4.6, 0), (5, 3)], t), bend=0.45 * yaw, arch=2)
    pitch = ease_keys([(0, 0), (0.6, 4), (2.2, 2), (2.8, 34), (4.4, 34), (5.2, 0), (6.6, -16), (7.2, 0)], t)   # the snow falling, then its own paws
    br.look(N, c, t, yaw, pitch, roll=-yaw * 0.2)
    br.tail_sway(N, c, t, 4, lift=2)
    finc(c, t, 5)


def idle_sniff(c, t, p):
    down = ease_keys([(0, 0), (1.2, 1), (4.8, 1), (6, 0)], t)
    br.stand(N, c, t, crouch=6 * down, lean=7 * down, arch=10 * down, bend=12 * math.sin(2 * math.pi * 0.3 * t) * down,
             feet={'rf': (0, -6 * down)})
    sw = 14 * math.sin(2 * math.pi * 0.3 * t) * (1 if 1.4 < t < 4.6 else 0)
    br.look(N, c, t, sw, -42 * down + 3 * math.sin(2 * math.pi * 3 * t) * down)
    c.add('jaw', 'rotation', t, 0, 3 * max(0, math.sin(2 * math.pi * 3 * t)) * down)
    br.tail_sway(N, c, t, 5, rate=0.3, lift=8 * down)


def idle_shake(c, t, p):
    """Snow shaken off: the legs planted wide, a wave from its nose to its tail tip, the fins flapping out."""
    br.stand(N, c, t, crouch=3 + 2 * ease_keys([(0, 0), (0.6, 1), (2.6, 1), (3.0, 0)], t))
    for k, (b, lag) in enumerate((('head', 0), ('neck2', 0.04), ('neck', 0.08), ('chest', 0.14), ('body', 0.2), ('pelvis', 0.26), ('tail1', 0.32), ('tail2', 0.42))):
        env = ease_keys([(0, 0), (0.7 + lag, 0), (0.9 + lag, 1), (2.0 + lag, 1), (2.4 + lag, 0)], t)
        c.add(b, 'rotation', t, 2, (18 if k < 3 else 10 if k < 6 else 16) * math.sin(2 * math.pi * 4.2 * (t - lag)) * env)
        c.add(b, 'rotation', t, 1, (6 if k < 6 else 12) * math.sin(2 * math.pi * 4.2 * (t - lag) + 1.2) * env)
    env = ease_keys([(0, 0), (0.7, 0), (0.9, 1), (2.0, 1), (2.4, 0)], t)
    finc(c, t, 6 + 20 * env * (0.5 + 0.5 * math.sin(2 * math.pi * 4.2 * t)))
    br.look(N, c, t, 0, -6)
    c.add('jaw', 'rotation', t, 0, 8 * env)


def idle_breathe(c, t, p):      # fight: crouched, panting steam, head low, the jaw open on each breath, fins half out
    br_ = br.stand(N, c, t, crouch=9, breathe=2, rate=2, lean=4, arch=12)
    br.look(N, c, t, 4 * math.sin(2 * math.pi * 0.3 * t), -14 + 2 * br_)
    c.add('jaw', 'rotation', t, 0, 14 + 6 * max(0, -br_))
    br.tail_sway(N, c, t, 3, rate=0.5, lift=6)
    finc(c, t, 14 + 4 * br_)


def idle_scrape(c, t, p):       # fight: head low, it rakes the ground back with a fore paw, twice, claws dragging (the pounce's own tell)
    lift = ease_keys([(0, 0), (0.4, 0), (0.6, 1), (1.0, 1), (1.3, 0), (1.6, 0), (1.8, 1), (2.2, 1), (2.5, 0)], t)
    drag = ease_keys([(0, 0), (0.6, -14), (1.0, -14), (1.3, 10), (1.8, -14), (2.2, -14), (2.5, 10), (3.0, 0)], t)
    br.stand(N, c, t, crouch=8, shift=-0.6 * lift, lean=5, arch=10, bend=8 * lift, feet={'rf': (14 * lift, drag, 2 * lift)})
    br.look(N, c, t, 8 * lift, -18, roll=-6 * lift)
    c.add('jaw', 'rotation', t, 0, 14 + 8 * lift)
    br.tail_sway(N, c, t, 5, rate=0.5, lift=6)
    finc(c, t, 12)


def idle_lash(c, t, p):         # fight: the tail lashing in big travelling waves, the spine answering
    br.stand(N, c, t, crouch=7, breathe=1.5, rate=1.6, bend=-10 * math.sin(2 * math.pi * 0.9 * t), arch=6)
    for i, b in enumerate(N.tail):
        c.add(b, 'rotation', t, 1, 10 * (1 + 0.35 * i) * math.sin(2 * math.pi * 0.9 * t - i * 0.55))
        c.add(b, 'rotation', t, 0, 8 if i == 0 else 3)
    c.add('chest', 'rotation', t, 1, -5 * math.sin(2 * math.pi * 0.9 * t))
    br.look(N, c, t, 5 * math.sin(2 * math.pi * 0.9 * t), -8)
    c.add('jaw', 'rotation', t, 0, 6)
    finc(c, t, 8)


def idles():
    return {'idle': br.idle(N, 8.0, idle_calm), 'g_idle_look': br.idle(N, 7.6, idle_look), 'g_idle_sniff': br.idle(N, 6.4, idle_sniff),
            'g_idle_shake': br.idle(N, 3.4, idle_shake), 'g_idle_breathe': br.idle(N, 3.4, idle_breathe), 'g_idle_paw': br.idle(N, 3.2, idle_scrape),
            'g_idle_lash': br.idle(N, 3.4, idle_lash)}


def idles2():
    def stretch(c, t, p):   # a cat's stretch: fore paws far out, chest low, haunches high, then the back arched and the hind legs reached back
        s = ease_keys([(0, 0), (1.0, 1), (2.4, 1), (3.0, 0)], t)
        u = ease_keys([(0, 0), (3.0, 0), (3.8, 1), (5.0, 1), (5.6, 0)], t)
        br.stand(N, c, t, crouch=2 * s - 1, lean=10 * s, arch=-16 * s + 22 * u, feet={'lf': (0, -16 * s), 'rf': (0, -16 * s), 'lh': (0, 8 * u), 'rh': (0, 8 * u)})
        c.add('chest', 'rotation', t, 0, 12 * s)
        br.look(N, c, t, 0, 10 * s + 24 * ease_keys([(0, 0), (1.6, 0), (2.0, 1), (2.4, 0)], t))
        c.add('jaw', 'rotation', t, 0, 60 * ease_keys([(0, 0), (1.5, 0), (1.9, 1), (2.5, 1), (2.8, 0)], t))
        br.tail_sway(N, c, t, 6, rate=0.5, lift=14 * s)
        finc(c, t, 22 * s + 10 * u)

    def listen(c, t, p):    # a far sound in the snow: it freezes, head cocked one way then the other
        s = ease_keys([(0, 0), (0.3, 1), (3.0, 1), (3.6, 0)], t)
        br.stand(N, c, t, crouch=-0.5 * s, breathe=0.3, arch=-4 * s)
        br.look(N, c, t, ease_keys([(0, 0), (0.3, 26), (1.5, 26), (1.8, -24), (3.0, -24), (3.6, 0)], t), 8 * s, roll=18 * s)
        br.tail_sway(N, c, t, 2, lift=4)
        finc(c, t, 3 + 5 * s)

    def yawn(c, t, p):      # the sabres bared wide
        s = ease_keys([(0, 0), (0.8, 1), (2.2, 1), (2.8, 0)], t)
        br.stand(N, c, t, crouch=3, arch=-6 * s)
        br.look(N, c, t, 0, 26 * s)
        c.add('jaw', 'rotation', t, 0, 72 * s)
        c.add('head', 'rotation', t, 2, 8 * s)
        br.tail_sway(N, c, t, 4, lift=3)

    def sway(c, t, p):      # fight: the stalk's side to side, eyes locked, shoulders working, the haunches ready
        sw = math.sin(2 * math.pi * 0.5 * t)
        br.stand(N, c, t, crouch=9, shift=0.8 * sw, breathe=1.8, rate=1.8, bend=12 * sw, arch=8,
                 feet={'lf': (3 * max(0, -sw), 0), 'rf': (3 * max(0, sw), 0)})
        br.look(N, c, t, -12 * sw, -10)
        c.add('jaw', 'rotation', t, 0, 8)
        br.tail_sway(N, c, t, 8, rate=0.5, lift=6)
        finc(c, t, 10)

    def hiss(c, t, p):      # fight: head thrust out low, the sabres bared, a rattling hiss
        h = ease_keys([(0, 0), (0.4, 1), (2.4, 1), (2.9, 0)], t)
        br.stand(N, c, t, crouch=8 * h, lean=6 * h, arch=18 * h, bend=10 * h)
        c.add('jaw', 'rotation', t, 0, 50 * h + 4 * math.sin(2 * math.pi * 9 * t) * h)
        br.look(N, c, t, 0, -16 * h)
        br.tail_sway(N, c, t, 3, rate=0.8, lift=12 * h)
        finc(c, t, 26 * h)

    def wiggle(c, t, p):    # fight: the cat's pre-spring haunch wiggle, the tail tip twitching, the fore paws kneading
        br_ = br.stand(N, c, t, crouch=11, breathe=2, rate=2, lean=5, arch=8)
        wig = math.sin(2 * math.pi * 2.4 * t) * ease_keys([(0, 0), (0.8, 0), (1.1, 1), (2.6, 1), (2.9, 0)], t)
        c.add('pelvis', 'rotation', t, 1, 12 * wig)
        c.add('pelvis', 'rotation', t, 2, 6 * wig)
        br.look(N, c, t, 0, -12 + 2 * br_)
        c.add('tail2', 'rotation', t, 1, 30 * math.sin(2 * math.pi * 1.8 * t))
        br.tail_sway(N, c, t, 3, rate=0.6, lift=2)
        c.add('jaw', 'rotation', t, 0, 6 + 4 * max(0, -br_))
        finc(c, t, 8)

    def groom(c, t, p):     # a cat's wash: it sits tail-round, bends its whole body round and licks the tail
        s = ease_keys([(0, 0), (1.0, 1), (4.2, 1), (5.2, 0)], t)
        br.stand(N, c, t, crouch=4 * s, bend=30 * s, arch=6 * s)
        lick = 5 * math.sin(2 * math.pi * 2.6 * t) * (1 if 1.4 < t < 4.0 else 0)
        br.look(N, c, t, 38 * s, -34 * s + lick, roll=10 * s)
        for i, b in enumerate(N.tail):
            c.add(b, 'rotation', t, 1, 26 * s * (1 + 0.3 * i))
        c.add('jaw', 'rotation', t, 0, 6 * s * (0.5 + 0.5 * math.sin(2 * math.pi * 2.6 * t)))

    sit_c = br.act(N, 7.2, sit_beats(7.2), loop=True)
    return {'g_idle_stretch': br.idle(N, 6.0, stretch), 'g_idle_sit': sit_c, 'g_idle_listen': br.idle(N, 4.0, listen), 'g_idle_yawn': br.idle(N, 3.2, yawn),
            'g_idle_rain': br.idle(N, 3.4, idle_shake), 'g_idle_groom_tail': br.idle(N, 5.4, groom), 'g_idle_sway': br.idle(N, 4.0, sway),
            'g_idle_hiss': br.idle(N, 3.0, hiss), 'g_idle_coil': br.idle(N, 3.2, wiggle)}


def sit_beats(L):
    """A cat's sit: the haunches down (the body pitched up about its hind feet), fore legs straight, the tail curled round, looking about."""
    up = [(0, 0), (1.2, 1), (L - 1.0, 1), (L, 0)]
    look = [(0, 0), (1.6, 0), (2.4, 28), (3.6, 28), (4.4, -24), (5.6, -24), (6.2, 0), (L, 0)]
    return {'rear': B(*[(t, 22 * v) for t, v in up]), 'rooty': B(*[(t, -2 * v) for t, v in up]), 'crouch': B(*[(t, -2 * v) for t, v in up]),
            'hipz': B(*[(t, 5 * v) for t, v in up]), 'arch': B(*[(t, -8 * v) for t, v in up]), 'bend': B(*[(t, x * 0.3) for t, x in look]),
            'neck': B(*[(t, 14 * v) for t, v in up]), 'yaw': B(*look), 'hroll': B(*[(t, x * 0.25) for t, x in look]),
            'tail1': B(*[(t, 40 * v) for t, v in up]), 'tailp': B(*[(t, -6 * v) for t, v in up]),
            'b:tail2:y': B(*[(i * L / 12, 12 if i % 2 else -4) for i in range(13)])}


# ------------------------------------------------------------------------------------------------------------------------ the world, reactions, the Hunt

SIDE = dict(rootroll=80, rootx=-24, rooty=8)


def environment():
    e = {}
    e['g_fall'] = br.act(N, 1.0, {'crouch': B((0, -3)), 'lean': B((0, -6), (0.5, -9), (1, -6)), 'lf_y': B((0, 8)), 'rf_y': B((0, 8)), 'lf_z': B((0, -10)),
                                    'rf_z': B((0, -10)), 'lh_z': B((0, 6)), 'rh_z': B((0, 6)), 'tailp': B((0, 18), (0.5, 24), (1, 18)), 'neck': B((0, -10)),
                                    'jaw': B((0, 20)), 'arch': B((0, -10), (0.5, -14), (1, -10))} | flare([(0, 40)]), loop=True)
    e['g_land'] = br.act(N, 0.9, {'crouch': B((0, 0), (0.08, 13), (0.35, 6), (0.8, 0)), 'lean': B((0, 0), (0.08, 8), (0.8, 0)),
                                   'arch': B((0, 0), (0.08, 14), (0.4, 4), (0.8, 0)),
                                   'neck': B((0, 0), (0.08, 20), (0.3, -8), (0.8, 0)), 'tailp': B((0, 0), (0.08, -14), (0.3, 10), (0.8, 0))})
    return e


def flinch(side, L=0.9):
    lat, fwd = {'front': (0, 1), 'left': (1, 0), 'right': (-1, 0), 'rear': (0, -1)}[side]
    return {'bend': B((0, 0), (0.1, -24 * lat), (0.3, -16 * lat), (L - 0.1, 0)), 'curl': B((0, 0), (0.1, -12 * lat), (L - 0.1, 0)),
            'arch': B((0, 0), (0.1, 16 * max(fwd, 0) - 12 * max(-fwd, 0)), (L - 0.1, 0)),
            'hipz': B((0, 0), (0.12, 5 * fwd), (L - 0.1, 0)), 'lean': B((0, 0), (0.1, -10 * fwd), (L - 0.1, 0)),
            'roll': B((0, 0), (0.1, -14 * lat), (L - 0.1, 0)), 'twist': B((0, 0), (0.12, 12 * lat), (L - 0.1, 0)),
            'neck': B((0, 0), (0.08, -24 * max(fwd, 0) + 10 * max(-fwd, 0)), (L - 0.1, 0)), 'yaw': B((0, 0), (0.1, 26 * lat), (L - 0.1, 0)),
            'jaw': B((0, 0), (0.06, 34), (L - 0.1, 0)), 'crouch': B((0, 0), (0.12, 6), (L - 0.1, 0)),
            'tail1': B((0, 0), (0.12, -20 * lat + (14 if side == 'rear' else 0)), (L, 0)), 'tailp': B((0, 0), (0.12, 12), (L - 0.1, 0))} | flare([(0, 0), (0.1, 30), (L - 0.1, 0)])


def reactions():
    r = {}
    for s in ('front', 'left', 'right', 'rear'):
        r['g_flinch_' + s] = br.act(N, 0.9, flinch(s))
    r['g_flinch'] = r['g_flinch_front']
    r['g_head_toss'] = br.act(N, 1.0, {'neck': B((0, 0), (0.1, -34), (0.4, -10), (0.9, 0)), 'hroll': B((0, 0), (0.4, 0), (0.5, 16), (0.6, -16), (0.7, 0)),
                                       'jaw': B((0, 0), (0.1, 44), (0.9, 0)), 'lean': B((0, 0), (0.1, -8), (0.9, 0)), 'crouch': B((0, 0), (0.15, 4), (0.9, 0))})
    r['g_break_reel'] = br.act(N, 2.0, {'lean': B((0, 0), (0.15, -16), (0.7, -8), (1.1, 10), (1.9, 0)), 'neck': B((0, 0), (0.15, -36), (1.1, 30), (1.9, 0)),
                                        'jaw': B((0, 0), (0.12, 60), (0.8, 40), (1.0, 10), (1.9, 0)), 'hipz': B((0, 0), (0.4, 8), (1.9, 0)),
                                        'arch': B((0, 0), (0.15, -14), (1.1, 16), (1.9, 0)),
                                        'tail1': B((0, 0), (0.3, 18), (0.6, -18), (0.9, 10), (1.2, 0)), 'tailp': B((0, 0), (0.2, 20), (1.9, 0)),
                                        'hroll': B((0, 0), (1.2, 0), (1.32, 16), (1.44, -16), (1.56, 0))})
    sway = [(0.15 + k * 0.32, (14 if k % 2 == 0 else -14)) for k in range(7)]
    r['g_stagger'] = br.act(N, 2.6, {'roll': B((0, 0), *sway, (2.45, 0)), 'shift': B((0, 0), *[(t, v / 14 * 0.8) for t, v in sway], (2.45, 0)),
                                     'neck': B((0, 0), (0.2, 28), (2.3, 24), (2.5, 0)), 'jaw': B((0, 0), (0.2, 24), (2.4, 0)),
                                     'yaw': B((0, 0), *[(t + 0.1, -v) for t, v in sway], (2.5, 0)), 'crouch': B((0, 0), (0.2, 6), (2.4, 0)),
                                     'bend': B((0, 0), *[(t + 0.05, v * 0.8) for t, v in sway], (2.5, 0)),
                                     'tail1': B((0, 0), *[(t + 0.2, v) for t, v in sway], (2.6, 0))})
    fall = 0.55
    sr, sx, sy = SIDE['rootroll'], SIDE['rootx'], SIDE['rooty']
    r['g_knockdown'] = br.act(N, 1.4, {'crouch': B((0, 0), (0.25, 6), (fall, 3)),
                                       'rootroll': B((0, 0), (0.25, 10), (fall, sr + 6), (fall + 0.15, sr - 3), (fall + 0.3, sr)),
                                       'rootx': B((0, 0), (fall, sx)), 'rooty': B((0, 0), (fall, sy)),
                                       'neck': B((0, 0), (0.2, -20), (fall, 10), (fall + 0.12, -14), (fall + 0.3, 6)), 'jaw': B((0, 0), (0.2, 50), (fall + 0.1, 20)),
                                       'tail1': B((0, 0), (fall, -20), (fall + 0.2, 10), (1.4, 4)), 'lh_j0': B((0, 0), (fall, -30)), 'rh_j0': B((0, 0), (fall, -45))})
    kick = lambda ph, L: [(i * L / 6, (-50 if (i + ph) % 2 == 0 else -15)) for i in range(7)]
    r['g_down_struggle'] = br.act(N, 2.4, {'crouch': B((0, 3)), 'rootroll': B((0, sr)), 'rootx': B((0, sx)),
                                           'rooty': B((0, sy), (0.6, sy + 1.5), (1.2, sy), (1.8, sy + 1.5), (2.4, sy)),
                                           'neck': B((0, 4), (0.7, -18), (1.2, 2), (1.9, -10), (2.4, 4)), 'jaw': B((0, 20), (0.7, 44), (1.2, 16), (2.4, 20)),
                                           'tail1': B((0, 4), (0.6, 22), (1.2, -10), (1.8, 18), (2.4, 4)),
                                           'lh_j0': B(*kick(0, 2.4)), 'rh_j0': B(*kick(1, 2.4)), 'b:leftarm:x': B(*kick(1, 2.4)),
                                           'b:rightarm:x': B(*kick(0, 2.4))}, loop=True)
    up = 1.1
    r['g_get_up'] = br.act(N, 2.0, {'rootroll': B((0, sr), (0.4, sr + 4), (up, 0)), 'rootx': B((0, sx), (up, 0)),
                                     'rooty': B((0, sy), (up * 0.6, sy + 6), (up, 0)), 'crouch': B((0, 3), (up, 10), (up + 0.3, 2), (1.85, 0)),
                                     'neck': B((0, 4), (0.4, -24), (up, 20), (up + 0.25, -6), (1.85, 0)),
                                     'hroll': B((0, 0), (up + 0.2, 0), (up + 0.32, 14), (up + 0.44, -14), (up + 0.56, 0)), 'tail1': B((0, 4), (up, -10), (2.0, 0))})
    df = 1.3
    r['g_death'] = br.act(N, 3.4, {'crouch': B((0, 0), (0.6, 3), (df, 8)), 'neck': B((0, 0), (0.3, -30), (0.8, -24), (df, 16), (df + 0.15, -6), (df + 0.35, 10), (3.4, 16)),
                                   'jaw': B((0, 0), (0.3, 60), (0.9, 40), (df, 20), (2.8, 26), (3.0, 12), (3.4, 18)), 'lean': B((0, 0), (0.3, -10), (df, 12)),
                                   'rootroll': B((0, 0), (df - 0.3, 14), (df, sr + 6), (df + 0.15, sr - 3), (df + 0.3, sr)),
                                   'rootx': B((0, 0), (df - 0.3, -8), (df, sx)), 'rooty': B((0, 0), (df, sy)),
                                   'tail1': B((0, 0), (df, -16), (df + 0.25, 8), (3.4, 4)), 'chest': B((0, 0), (2.5, 0), (2.8, -5), (3.1, 1), (3.4, 0)),
                                   'lh_j0': B((0, 0), (df, -30)), 'rh_j0': B((0, 0), (df + 0.1, -40))})
    return r


def roar(H, L, rear=1.0):
    """Its roar: it gathers low, then rears its forequarters and throws its head back, the sabres bared, the fins flared, the head trembling."""
    end = H + (L - H) * 0.6
    trem = [(H + k * 0.06, (5 if k % 2 == 0 else -5)) for k in range(int((end - H) / 0.06))]
    return {'crouch': B((0, 0), (H - 0.6, 7), (H - 0.1, -2 * rear), (end, -2 * rear), (L - 0.3, 0)),
            'rear': B((0, 0), (H - 0.6, 0), (H - 0.1, 14 * rear), (end, 12 * rear), (L - 0.3, 0)),
            'arch': B((0, 0), (H - 0.6, 14), (H - 0.1, -18), (end, -14), (L - 0.3, 0)),
            'neck': B((0, 0), (H - 0.6, 34), (H - 0.1, -44 * rear), (end, -40 * rear), (L - 0.3, 0)),
            'head': B((0, 0), (H - 0.6, 10), (H - 0.1, -14 * rear), (end, -12 * rear), (end + 0.3, 6), (L - 0.2, 0)),
            'jaw': B((0, 0), (H - 0.6, 6), (H - 0.05, 66), (end, 60), (end + 0.25, 8), (L - 0.2, 0)), 'hroll': B((0, 0), *trem, (end + 0.05, 0)),
            'tailp': B((0, 0), (H - 0.6, -4), (H, 30), (end, 26), (L - 0.3, 0)),
            'tail1': B((0, 0), *[(H + k * 0.4, (14 if k % 2 == 0 else -14)) for k in range(int((end - H) / 0.4))], (end + 0.2, 0)),
            'lf_y': B((0, 0), (H - 0.6, 0), (H - 0.45, 20), (H - 0.3, 0), (H - 0.2, 30), (H, 0), (end, 0), (end + 0.12, 16), (end + 0.25, 0)),
            'lf_z': B((0, 0), (H - 0.6, 0), (H - 0.3, 20), (H, -26), (H + 0.3, -14), (H + 0.6, -28), (end, -16), (end + 0.25, 0)),
            'rf_y': B((0, 0), (H - 0.55, 0), (H - 0.4, 20), (H - 0.25, 0), (H - 0.15, 30), (H + 0.05, 0), (end + 0.1, 0), (end + 0.22, 16), (end + 0.35, 0)),
            'rf_z': B((0, 0), (H - 0.55, 0), (H - 0.25, 20), (H + 0.05, -26), (H + 0.4, -14), (H + 0.7, -28), (end + 0.1, -16), (end + 0.35, 0))} | \
        flare([(0, 0), (H - 0.5, 8), (H, 52), (end, 48), (end + 0.4, 6), (L - 0.2, 0)])


def hunt():
    h = {}
    for leg, nm in (('lh', 'g_limp_hind_l'), ('rh', 'g_limp_hind_r'), ('lf', 'g_limp_fore_l'), ('rf', 'g_limp_fore_r')):
        h[nm] = br.gait(N, 1.8, WALK * 0.8, 0.66, 6, WALK_SEQ, limp=leg, drop=4, head_low=8, roll=5, bob=1.0, tail_amp=5)
    h['g_limp_run'] = br.gait(N, 0.9, WALK * 1.8, 0.5, 8, TROT_SEQ, limp='rh', drop=4, lean=4, head_low=8, roll=5, bob=2, tail_amp=4)
    h['g_limp_heavy'] = br.gait(N, 2.2, WALK * 0.6, 0.68, 5, WALK_SEQ, limp='rh', drop=5, head_low=14, roll=6, bob=1.2, tail_amp=2, tail_lift=-8)

    def bleed(c, t, p):
        br_ = br.stand(N, c, t, crouch=8, shift=-0.7, breathe=2.4, rate=1.8, arch=10, bend=-8)
        br.look(N, c, t, 6 * math.sin(2 * math.pi * 0.2 * t), -22 + 3 * br_)
        c.add('jaw', 'rotation', t, 0, 12 + 6 * max(0, -br_))
        br.tail_sway(N, c, t, 1.5, rate=0.12, lift=-6)
    h['g_bleed_idle'] = br.idle(N, 4.0, bleed)

    def exhausted(c, t, p):   # spent: head hanging, panting, the tail on the ground, fins drooping
        br_ = br.stand(N, c, t, crouch=10, breathe=3.0, rate=2.6, lean=6, arch=-10)
        br.look(N, c, t, 4 * math.sin(2 * math.pi * 0.15 * t), -34 + 4 * br_)
        c.add('jaw', 'rotation', t, 0, 24 + 10 * max(0, -br_))
        br.tail_sway(N, c, t, 1.0, rate=0.1, lift=-14)
    h['g_exhausted'] = br.idle(N, 4.4, exhausted)
    h['g_flee_start'] = br.act(N, 1.6, {'neck': B((0, 0), (0.3, -24), (0.8, -18), (1.1, 16)), 'jaw': B((0, 0), (0.3, 50), (0.9, 30), (1.1, 6)),
                                        'yaw': B((0, 0), (1.0, 0), (1.5, 34)), 'twist': B((0, 0), (1.0, 0), (1.5, 20)), 'tail1': B((0, 0), (1.0, 0), (1.6, -22)),
                                        'crouch': B((0, 0), (0.9, 5), (1.5, 2)), 'bend': B((0, 0), (1.0, 0), (1.5, 18))})
    h['g_sleep'] = sleep_clip()
    pose0 = sleep_pose()
    h['g_rest_down'] = br.act(N, 2.4, {k: B((0, 0), (0.6, v * 0.3), (2.2, v), (2.4, v)) for k, v in pose0.items()})
    h['g_wake'] = br.act(N, 1.6, {k: B((0, v), (0.3, v), (1.4, 0), (1.6, 0)) for k, v in pose0.items()} | {
        'hroll': B((0, 0), (1.0, 0), (1.12, 14), (1.24, -14), (1.36, 0))})
    h['g_alert'] = br.act(N, 1.6, {'neck': B((0, 0), (0.2, -18), (1.2, -14), (1.5, 0)), 'yaw': B((0, 0), (0.2, 26), (1.2, 22), (1.5, 0)),
                                   'crouch': B((0, 0), (0.2, 4), (1.3, 4), (1.5, 0)), 'arch': B((0, 0), (0.2, 12), (1.3, 12), (1.5, 0)),
                                   'tailp': B((0, 0), (0.3, 12), (1.4, 0))})
    h['g_enrage_roar'] = br.act(N, 3.0, roar(1.1, 3.0))
    h['g_last_stand'] = br.act(N, 3.0, roar(1.1, 3.0, rear=1.6))
    return h


def sleep_pose():
    """Curled on the snow like a sleeping cat: the legs folded under it, the body down on them, the head laid on the fore paws, the tail round."""
    return {'crouch': 18, 'lean': 3, 'neck': 30, 'yaw': -34, 'bend': -22, 'curl': -6, 'tail1': 62, 'tailp': -10, 'jaw': 1, 'lf_z': -8, 'rf_z': -10}


def sleep_clip():
    L = 12.0
    pose = sleep_pose()
    beats = {k: B((0, v), (L, v)) for k, v in pose.items()}
    beats['b:chest:x'] = B(*[(i * L / 6, 2.0 if i % 2 else -1.0) for i in range(7)])
    beats['b:body:x'] = B(*[(i * L / 6 + 0.3, 1.2 if i % 2 else -0.6) for i in range(7)])
    beats['b:tail2:y'] = B((0, 0), (3, 14), (6, 0), (9, 14), (L, 0))
    beats['rf_z'] = B((0, -10), (7.0, -10), (7.2, -16), (7.4, -6), (7.6, -16), (7.8, -6), (8.0, -10), (L, -10))
    beats['jaw'] = B((0, 1), (7.0, 1), (7.3, 6), (7.6, 1), (L, 1))
    beats['yaw'] = B((0, -34), (5.0, -34), (5.6, -26), (6.4, -34), (L, -34))
    return br.act(N, L, beats, loop=True)


def hurt2():
    """A part's own break, a trip at speed."""
    h = {}
    h['g_break_head'] = br.act(N, 2.0, {   # a sabre snaps: the head wrenched up, then shaken hard
        'neck': B((0, 0), (0.1, -40), (0.5, 20), (0.8, -10), (1.8, 0)),
        'hroll': B((0, 0), *[(0.5 + i * 0.08, 20 if i % 2 else -20) for i in range(10)], (1.4, 0)),
        'jaw': B((0, 0), (0.1, 66), (1.0, 20), (1.8, 0)), 'crouch': B((0, 0), (0.2, 8), (1.8, 0)), 'lean': B((0, 0), (0.1, -10), (0.6, 10), (1.8, 0)),
        'arch': B((0, 0), (0.1, -14), (0.6, 14), (1.8, 0))})
    for nm, side in (('g_break_right_wing', 1), ('g_break_left_wing', -1)):   # an ice fin shatters: the limb snatched up, the body twisting away
        leg = 'rf' if side > 0 else 'lf'
        h[nm] = br.act(N, 2.2, {leg + '_y': B((0, 0), (0.12, 26), (0.9, 20), (1.5, 6), (2.0, 0)), leg + '_z': B((0, 0), (0.12, -10), (1.5, -6), (2.0, 0)),
                                'bend': B((0, 0), (0.12, -20 * side), (0.9, -12 * side), (2.0, 0)), 'roll': B((0, 0), (0.12, -14 * side), (1.2, -6 * side), (2.0, 0)),
                                'neck': B((0, 0), (0.12, -22), (0.8, 12), (2.0, 0)), 'yaw': B((0, 0), (0.12, 30 * side), (1.2, 24 * side), (2.0, 0)),
                                'jaw': B((0, 0), (0.12, 56), (1.0, 24), (2.0, 0)), 'crouch': B((0, 0), (0.15, 6), (1.8, 0)),
                                'tail1': B((0, 0), (0.2, 20 * side), (1.0, -10 * side), (2.0, 0))} | flare1([(0, 0), (0.1, 60), (0.9, 40), (2.0, 0)], side))
    h['g_break_tail_tip'] = br.act(N, 2.6, {   # the tail tip lost: it spins after the stump, snapping, then a furious roar
        'rootyaw': B((0, 0), (0.2, 0), (0.9, 200), (1.5, 360), (2.4, 360)),
        'yaw': B((0, 0), (0.2, 60), (1.4, 60), (1.8, 0)), 'bend': B((0, 0), (0.2, 26), (1.4, 26), (1.8, 0)),
        'neck': B((0, 0), (0.2, 20), (1.4, 20), (1.8, -26), (2.3, -22), (2.6, 0)),
        'jaw': B((0, 0), (0.4, 50), (0.6, 0), (0.9, 50), (1.1, 0), (1.8, 60), (2.3, 56), (2.6, 0)), 'tail1': B((0, 0), (0.2, -40), (1.4, -40), (2.0, 0)),
        'crouch': B((0, 0), (0.2, 7), (1.5, 7), (2.4, 0)), 'lean': B((0, 0), (1.5, 0), (1.8, -12), (2.3, -10), (2.6, 0))})
    h['g_trip'] = br.act(N, 2.4, {   # a leg gives at speed: it pitches onto its chest and skids, then scrambles up
        'lean': B((0, 0), (0.2, 8), (0.5, 12), (1.6, 10), (2.2, 0)), 'crouch': B((0, 0), (0.25, 12), (1.6, 12), (2.1, 0)),
        'rootz': B((0, 0), (0.6, -30), (2.2, 0)), 'neck': B((0, 0), (0.3, -30), (0.6, -20), (1.6, -22), (2.2, 0)), 'jaw': B((0, 0), (0.3, 50), (1.6, 20), (2.2, 0)),
        'lf_z': B((0, 0), (0.3, -14), (1.6, -14), (2.0, 0)), 'rf_z': B((0, 0), (0.3, -10), (1.6, -10), (2.0, 0)),
        'tailp': B((0, 0), (0.3, 40), (1.0, 20), (2.2, 0)), 'lh_y': B((0, 0), (1.4, 0), (1.6, 8), (1.8, 0)), 'rh_y': B((0, 0), (1.6, 0), (1.8, 8), (2.0, 0))})
    return h


def world2():
    """Reactions to the world (BeastReact): water shaken off, a startle, a rival, a kill, a drink, hot ground, a loud blast."""
    e = {}
    e['g_shake_water'] = br.idle(N, 3.4, idle_shake)
    e['g_startle'] = br.act(N, 1.5, {   # caught unaware: a jump sideways, landing low, hackles up, a hiss
        'rooty': B((0, 0), (0.05, 0), (0.22, 18), (0.42, 0)), 'rootx': B((0, 0), (0.05, 0), (0.42, -20), (1.4, 0)),
        'rootyaw': B((0, 0), (0.42, 30), (1.4, 0)), 'crouch': B((0, 0), (0.05, -4), (0.42, 12), (1.2, 8), (1.5, 0)),
        'jaw': B((0, 0), (0.42, 50), (1.2, 36), (1.5, 0)), 'tailp': B((0, 0), (0.3, 30), (1.2, 26), (1.5, 0)), 'neck': B((0, 0), (0.42, -10), (1.5, 0)),
        'arch': B((0, 0), (0.1, -10), (0.42, 26), (1.2, 22), (1.5, 0)), 'bend': B((0, 0), (0.42, -20), (1.2, -16), (1.5, 0))} | flare([(0, 0), (0.42, 40), (1.2, 30), (1.5, 0)]))
    e['g_sonic_reel'] = br.act(N, 2.4, {   # a blast: it cringes, head down and shaking, a paw raised
        'crouch': B((0, 0), (0.12, 10), (1.9, 8), (2.3, 0)), 'neck': B((0, 0), (0.12, 18), (1.9, 16), (2.2, -16), (2.4, 0)),
        'hroll': B((0, 0), *[(0.2 + i * 0.09, 18 if i % 2 else -18) for i in range(18)], (1.9, 0)),
        'jaw': B((0, 0), (0.1, 40), (0.5, 20), (2.0, 10), (2.2, 50), (2.4, 0)), 'arch': B((0, 0), (0.12, 22), (1.9, 18), (2.3, 0)),
        'rf_y': B((0, 0), (0.25, 22), (1.7, 22), (2.0, 0)), 'rf_z': B((0, 0), (0.25, -12), (1.7, -12), (2.0, 0))})
    up = [(0, 0), (0.6, 1), (2.8, 1), (3.4, 0)]
    e['g_turf_threat'] = br.act(N, 3.4, {   # a rival: side-on, back humped, head low, a long hiss, the fins flared
        'crouch': B(*[(t, 4 * v) for t, v in up]), 'arch': B(*[(t, 24 * v) for t, v in up]), 'bend': B(*[(t, -14 * v) for t, v in up]),
        'yaw': B((0, 0), (0.5, 30), (2.8, 30), (3.3, 0)), 'neck': B(*[(t, 18 * v) for t, v in up]),
        'jaw': B((0, 0), (0.8, 0), (1.0, 46), (2.6, 46), (3.0, 0)), 'tailp': B(*[(t, 30 * v) for t, v in up])} | flare([(t, 34 * v) for t, v in up]))
    e['g_victory'] = br.act(N, 4.4, roar(0.9, 4.4) | {'yaw': B((0, 0), (0.8, 30), (1.4, 0))})   # its prey down: it roars its triumph
    e['g_eat'] = br.act(N, 4.4, {   # it tears at a kill: head down, a paw pinning it, wrenching back, chewing
        'crouch': B((0, 0), (0.6, 7), (4.0, 7), (4.4, 0)), 'lean': B((0, 0), (0.6, 9), (4.0, 9), (4.4, 0)),
        'neck': B((0, 0), (0.6, 24), *sum([[(1.0 + i * 0.9, 26), (1.35 + i * 0.9, 6), (1.6 + i * 0.9, 24)] for i in range(3)], []), (4.4, 0)),
        'hroll': B((0, 0), *sum([[(1.35 + i * 0.9, 16 if i % 2 else -16), (1.55 + i * 0.9, 0)] for i in range(3)], [])),
        'jaw': B((0, 0), *[(0.7 + i * 0.12, 30 if i % 2 else 4) for i in range(30)], (4.4, 0)),
        'rf_z': B((0, 0), (0.6, -10), (4.0, -10), (4.4, 0)), 'rf_y': B((0, 0), (0.4, 6), (0.6, 0)),
        'tail1': B((0, 0), (1.0, 14), (2.5, -14), (4.0, 10), (4.4, 0)), 'hipz': B((0, 0), *sum([[(1.35 + i * 0.9, 6), (1.6 + i * 0.9, 0)] for i in range(3)], []))})
    e['g_drink'] = br.act(N, 4.0, {   # at the water's edge: lapping with quick nods, looking up between
        'crouch': B((0, 0), (0.6, 9), (3.4, 9), (4.0, 0)), 'lean': B((0, 0), (0.6, 9), (3.4, 9), (4.0, 0)),
        'neck': B((0, 0), (0.6, 28), *[(0.8 + i * 0.14, 32 if i % 2 else 24) for i in range(12)], (2.6, 28), (2.9, 0), (3.2, 28), (3.4, 28), (4.0, 0)),
        'jaw': B((0, 0), *[(0.8 + i * 0.14, 12 if i % 2 else 2) for i in range(12)], (4.0, 0)), 'yaw': B((0, 0), (2.6, 0), (2.9, 30), (3.2, 0))})
    e['g_hot_hop'] = br.act(N, 1.6, {   # hot ground: it springs up, shakes a paw, lands to one side
        'rooty': B((0, 0), (0.1, 0), (0.3, 14), (0.55, 0)), 'rootx': B((0, 0), (0.55, 14), (1.5, 0)), 'crouch': B((0, 0), (0.1, 7), (0.6, 8), (1.4, 0)),
        'rf_y': B((0, 0), (0.6, 12), (1.2, 12), (1.4, 0)), 'b:righthand:z': B((0, 0), *[(0.6 + i * 0.06, 24 if i % 2 else -24) for i in range(10)], (1.3, 0)),
        'jaw': B((0, 0), (0.3, 40), (1.0, 10), (1.6, 0)), 'tailp': B((0, 0), (0.3, 30), (1.4, 0))})
    return e


# ------------------------------------------------------------------------------------------------------------------------ attacks
# Every move: a wind-up the player can read (held, then snapped), every control moving (the spine coils away and uncoils into the blow, the
# neck chain leads and chases, the tail counters late, the paws step and push, the fins flare and fold), a crouch that really loads the legs,
# a settle that is alive. A cat's idiom: low, coiled, then sudden.

def bound_cycle(t0, t1, period=0.34, lead='f'):
    """Paws bounding in place over [t0, t1] (a run inside a move): fore pair then hind pair reach and push."""
    out = {}
    n = int((t1 - t0) / period) + 1
    for leg in ('lf', 'rf', 'lh', 'rh'):
        ph = 0.0 if leg[1] == 'f' else period * 0.5
        out[leg + '_y'] = [(t0 + ph + k * period, 0) for k in range(n)] + [(t0 + ph + k * period + period * 0.35, 12 if leg[1] == 'f' else 14) for k in range(n)]
        out[leg + '_z'] = [(t0 + ph + k * period, 10 if leg[1] == 'f' else -8) for k in range(n)] + [(t0 + ph + k * period + period * 0.5, -14 if leg[1] == 'f' else 12) for k in range(n)]
    return {k: sorted({t: x for t, x in v if t0 <= t <= t1}.items()) for k, v in out.items()}


def sabre_stab(H, L):
    """Sabre Stab (front): it settles back on its haunches, the forequarters lifting, the head drawn high and back with the sabres bared (the
    tell, held and trembling), then the head drives down through the blow like a pick, the near fore paw stepping in, the spine humping; the
    fangs held in, then heaved out with a shake."""
    a, hold = H - 0.58, H - 0.12
    trem = [(a + 0.2 + k * 0.07, (3 if k % 2 else -3)) for k in range(int((hold - a - 0.2) / 0.07))]
    out = {'rear': B((0, 0), (a, 12), (hold, 14), (H, 4), (H + 0.3, 2), (L - 0.2, 0)),
           'crouch': B((0, 0), (a, 9), (hold, 10), (H, 14), (H + 0.5, 12), (L - 0.2, 0)),
           'hipz': B((0, 0), (a, 8), (hold, 8), (H, -12), (H + 0.5, -8), (L - 0.2, 0)),
           'lean': B((0, 0), (a, -10), (hold, -12), (H, 14), (H + 0.5, 10), (L - 0.2, 0)),
           'arch': B((0, 0), (a, -18), (hold, -20), (H, 20), (H + 0.5, 14), (L - 0.2, 0)),
           'bend': B((0, 0), (a, 10), (hold, 12), (H, -8), (H + 0.5, 6), (H + 0.8, -6), (L - 0.2, 0)),
           'curl': B((0, 0), (a, -6), (H, 8), (L - 0.2, 0)), 'twist': B((0, 0), (a, 8), (H, -10), (L - 0.2, 0)),
           'neck': B((0, 0), (a, -52), (hold, -56), (H, 42), (H + 0.45, 38), (H + 0.75, -12), (L - 0.2, 0)),
           'head': B((0, 0), (a, -16), (hold, -18), (H, 14), (H + 0.45, 12), (H + 0.75, -4), (L - 0.2, 0)),
           'yaw': B((0, 0), (a, 8), (H, -4), (L - 0.2, 0)),
           'hroll': B((0, 0), *trem, (hold, 0), (H + 0.55, 0), (H + 0.65, 18), (H + 0.8, -18), (H + 0.95, 12), (H + 1.1, 0)),
           'jaw': B((0, 0), (a, 36), (hold, 74), (H - 0.02, 78), (H + 0.04, 8), (H + 0.5, 10), (H + 0.75, 40), (L - 0.2, 0)),
           'tail1': B((0, 0), (a, -16), (H, 18), (L, 0)), 'tailp': B((0, 0), (a, 12), (H, -6), (L - 0.15, 0)),
           'rootz': B((0, 0), (hold, 4), (H, -18), (H + 0.5, -16), (L - 0.1, 0))}
    out |= flare([(0, 0), (a, 34), (hold, 40), (H, 8), (L - 0.3, 0)])
    out |= merge(step('lf', a, up=26, dz=14, dur=0.2, back=hold), step('lf', H, up=36, dz=-34, dur=0.24, back=L - 0.4))
    out |= merge(step('rf', a + 0.1, up=22, dz=12, dur=0.2, back=hold), step('rf', H + 0.06, up=32, dz=-30, dur=0.22, back=L - 0.35))
    out |= merge(step('lh', H + 0.1, up=10, dz=-12, dur=0.2, back=L - 0.4), step('rh', a, up=6, dz=6, dur=0.2, back=hold))
    return out


def frost_claws(H, L):
    """Frost Claws (front): the right fore paw raised high and held, the body shifted onto the other three (the tell), then three rakes in a
    breath: the right paw tearing down across, the left backhanding the other way, both together in a rearing double smash; the fins slashing
    with each, the spine twisting into every swing."""
    up = H - 0.5
    b2, b3 = H + 0.46, H + 0.95
    out = {'rf_y': B((0, 0), (up, 36), (H - 0.08, 38), (H, 4), (H + 0.12, 0), (b2 - 0.2, 6), (b3 - 0.2, 14), (b3 - 0.02, 36), (b3 + 0.06, 0), (L - 0.3, 0)),
           'rf_z': B((0, 0), (up, 6), (H - 0.08, 8), (H, -24), (H + 0.3, -18), (b2, -6), (b3 - 0.02, 4), (b3 + 0.06, -26), (L - 0.3, -10), (L - 0.05, 0)),
           'rf_x': B((0, 0), (up, 12), (H - 0.08, 14), (H, -16), (H + 0.3, -10), (b2, 6), (b3, -12), (L - 0.3, 0)),
           'lf_y': B((0, 0), (H + 0.2, 0), (b2 - 0.28, 30), (b2 - 0.04, 34), (b2 + 0.04, 4), (b2 + 0.3, 0), (b3 - 0.2, 14), (b3 - 0.02, 36), (b3 + 0.06, 0), (L - 0.3, 0)),
           'lf_z': B((0, 0), (H + 0.2, 0), (b2 - 0.28, 6), (b2, -22), (b2 + 0.3, -14), (b3 - 0.02, 4), (b3 + 0.06, -26), (L - 0.3, -10), (L - 0.05, 0)),
           'lf_x': B((0, 0), (H + 0.2, 0), (b2 - 0.28, -10), (b2, 14), (b3, 12), (L - 0.3, 0)),
           'shift': B((0, 0), (up, -0.9), (H - 0.08, -0.9), (H, 0.6), (b2, -0.6), (b3 - 0.2, 0), (L - 0.2, 0)),
           'rear': B((0, 0), (b3 - 0.3, 0), (b3 - 0.04, 22), (b3 + 0.08, 4), (L - 0.3, 0)),
           'crouch': B((0, 0), (up, 2), (H, 9), (b2, 8), (b3 - 0.3, 6), (b3 + 0.08, 14), (L - 0.2, 0)),
           'lean': B((0, 0), (up, -6), (H, 10), (b2, 8), (b3 - 0.04, -8), (b3 + 0.08, 12), (L - 0.2, 0)),
           'twist': B((0, 0), (up, 14), (H, -18), (b2 - 0.1, 14), (b2, 20), (b3 - 0.04, 0), (b3 + 0.08, -4), (L - 0.2, 0)),
           'bend': B((0, 0), (up, 16), (H, -14), (b2 - 0.1, 12), (b2, 18), (b3, -6), (L - 0.2, 0)),
           'curl': B((0, 0), (up, 10), (H, -12), (b2, 12), (L - 0.2, 0)), 'arch': B((0, 0), (up, -10), (H, 12), (b2, 12), (b3 - 0.04, -16), (b3 + 0.08, 18), (L - 0.2, 0)),
           'yaw': B((0, 0), (up, 24), (H, -14), (b2 - 0.08, 22), (b2, 28), (b3, -4), (L - 0.2, 0)),
           'neck': B((0, 0), (up, -22), (H, 22), (b2 - 0.08, -10), (b2, 20), (b3 - 0.04, -30), (b3 + 0.08, 30), (L - 0.2, 0)),
           'hroll': B((0, 0), (up, 12), (H, -10), (b2, 10), (L - 0.2, 0)),
           'jaw': B((0, 0), (up, 36), (H, 28), (b2, 34), (b3 - 0.04, 50), (b3 + 0.1, 16), (L - 0.2, 0)),
           'tail1': B((0, 0), (up, -22), (H, 26), (b2, -24), (b3, 20), (L, 0)), 'tailp': B((0, 0), (up, 10), (H, 20), (b3 + 0.05, 36), (L - 0.15, 0))}
    out |= flare1([(0, 0), (up, 40), (H, 66), (H + 0.3, 30), (L - 0.3, 0)], 1) | flare1([(0, 0), (b2 - 0.3, 30), (b2, 66), (b2 + 0.3, 24), (L - 0.3, 0)], -1)
    out |= merge(step('lh', H, up=8, dz=-8, dur=0.2, back=b2), step('rh', b2, up=8, dz=-8, dur=0.2, back=L - 0.3))
    return out


def blade_spin(H, L):
    """Blade Spin (flanks): it ducks and bends into a C, both fins thrown out wide like skate blades (the tell), then whips a full turn on its
    fore paws, the fins slicing a ring round it, the head leading and the tail flying after; it skids to a stop facing its prey, bent the other way."""
    s0, s1 = H - 0.15, H + 0.75
    out = {'rootyaw': B((0, 0), (H - 0.55, -26), (s0, -32), (s1, 330), (s1 + 0.2, 360)),
           'rootroll': B((0, 0), (H - 0.5, -6), (s0, 0), (H + 0.2, 14), (s1, 12), (s1 + 0.3, 0)),
           'bend': B((0, 0), (H - 0.55, -26), (s0, -28), (H + 0.1, 24), (s1, 26), (s1 + 0.3, -14), (L - 0.15, 0)),
           'curl': B((0, 0), (H - 0.55, -12), (H + 0.1, 16), (s1, 12), (L - 0.15, 0)), 'twist': B((0, 0), (H - 0.55, -18), (H + 0.1, 20), (s1, 14), (L - 0.15, 0)),
           'crouch': B((0, 0), (H - 0.55, 12), (s1, 10), (s1 + 0.2, 14), (L - 0.2, 0)), 'arch': B((0, 0), (H - 0.55, 14), (H, -8), (s1, -6), (s1 + 0.2, 12), (L - 0.2, 0)),
           'tail1': B((0, 0), (H - 0.55, 40), (s0, 46), (H + 0.1, -32), (s1, -40), (s1 + 0.3, 24), (L, 0)), 'tailp': B((0, 0), (H - 0.55, 16), (H, 4), (s1 + 0.3, 14), (L - 0.15, 0)),
           'yaw': B((0, 0), (H - 0.55, 26), (H, 42), (s1, 30), (s1 + 0.25, -14), (L - 0.15, 0)), 'neck': B((0, 0), (H - 0.55, 22), (H, 6), (s1 + 0.25, -10), (L - 0.2, 0)),
           'jaw': B((0, 0), (H - 0.55, 30), (s1, 24), (L - 0.2, 0)), 'hroll': B((0, 0), (H, 12), (s1, 8), (L - 0.15, 0))}
    out |= flare([(0, 0), (H - 0.45, 40), (s0, 84), (s1, 88), (s1 + 0.3, 40), (L - 0.2, 0)])
    for leg, ph, dy in (('lh', 0.0, 14), ('rh', 0.06, 14), ('lf', 0.12, 16), ('rf', 0.18, 16)):   # skipping round under it
        out[leg + '_y'] = B((0, 0), (s0, 0), *[(s0 + ph + k * 0.16, dy if k % 2 == 0 else 0) for k in range(5)], (s1 + 0.1, 0))
        out[leg + '_x'] = B((0, 0), (s0, 0), (H, 6 if leg[1] == 'h' else -4), (s1, 0))
        out[leg + '_z'] = B((0, 0), (s0, 0), (H, 8 if leg[1] == 'h' else -14), (s1 + 0.1, 0))
    return out


def tail_whip(H, L, side=1):
    """Tail Whip (the side and behind): it looks back over its shoulder, the spine bent round and the tail cocked the far way (the tell), then
    the whole tail cracks across in a wide low arc, the tip snapping last, the hind legs pivoting, the spine counter-bending."""
    a = H - 0.5
    out = {'yaw': B((0, 0), (a, 46 * side), (H, 30 * side), (L - 0.2, 0)), 'bend': B((0, 0), (a, 22 * side), (H, -14 * side), (H + 0.4, -6 * side), (L - 0.2, 0)),
           'neck': B((0, 0), (a, -32), (H - 0.04, -36), (H + 0.14, 30), (H + 0.5, 12), (L - 0.2, 0)), 'hroll': B((0, 0), (a, -14 * side), (H, 12 * side), (L - 0.2, 0)),
           'tail1': B((0, 0), (a, -62 * side), (H - 0.04, -66 * side), (H + 0.16, 78 * side), (H + 0.45, 40 * side), (L, 0)),
           'tailp': B((0, 0), (a, 12), (H, 6), (H + 0.2, 14), (L - 0.15, 0)),
           'b:tail2:y': B((0, 0), (a, -26 * side), (H - 0.02, -26 * side), (H + 0.14, 44 * side), (H + 0.3, -16 * side), (H + 0.5, 0)),
           'crouch': B((0, 0), (a, 8), (H, 10), (L - 0.2, 0)), 'arch': B((0, 0), (a, 12), (H, -8), (L - 0.2, 0)),
           'twist': B((0, 0), (a, 16 * side), (H, -16 * side), (L - 0.2, 0)), 'roll': B((0, 0), (a, 6 * side), (H, -8 * side), (L - 0.2, 0)),
           'jaw': B((0, 0), (a, 34), (H, 22), (L - 0.2, 0)), 'rootyaw': B((0, 0), (a, 0), (H, -14 * side), (H + 0.4, -10 * side), (L - 0.2, 0))}
    out |= flare([(0, 0), (a, 22), (H, 40), (L - 0.3, 0)])
    near, far = ('rh', 'lh') if side > 0 else ('lh', 'rh')
    out |= merge(step(near, H - 0.05, up=14, dz=-14, dur=0.24, back=L - 0.3), step(far, H + 0.12, up=10, dz=8, dur=0.2, back=L - 0.25))
    out |= merge(step('lf' if side > 0 else 'rf', H, up=30, dz=-32, dur=0.22, back=L - 0.3), step('rf' if side > 0 else 'lf', a, up=30, dz=18, dur=0.2, back=H))
    out['lf_x' if side > 0 else 'rf_x'] = B((0, 0), (H - 0.1, 0), (H + 0.1, 14), (L - 0.3, 0))
    return out


def tail_hammer(H, L):
    """Tail Hammer (behind): it does not turn: the tail whips up and over its back, the hips heaving, and comes down behind it like a flail,
    the hind legs kicking up with the blow, the fore paws bracing, the head dropping."""
    a = H - 0.5
    out = {'tailp': B((0, 0), (a, 76), (H - 0.06, 82), (H + 0.04, -40), (H + 0.25, -20), (L - 0.15, 0)),
           'b:tail1:x': B((0, 0), (a, 20), (H - 0.06, 24), (H + 0.04, -20), (L - 0.15, 0)), 'b:tail2:x': B((0, 0), (a, 24), (H - 0.06, 28), (H + 0.04, -26), (L - 0.15, 0)),
           'b:tail2:x': B((0, 0), (a, 30), (H - 0.06, 34), (H + 0.04, -44), (H + 0.3, -10), (L - 0.15, 0)),
           'tail1': B((0, 0), (a, -14), (H, 8), (L, 0)),
           'arch': B((0, 0), (a, -20), (H - 0.06, -24), (H + 0.04, 22), (H + 0.4, 8), (L - 0.2, 0)), 'lean': B((0, 0), (a, 12), (H - 0.06, 16), (H, 4), (L - 0.2, 0)),
           'crouch': B((0, 0), (a, 4), (H, 11), (H + 0.3, 6), (L - 0.2, 0)), 'rootpitch': B((0, 0), (a, 8), (H - 0.06, 12), (H + 0.04, 0), (L - 0.2, 0)),
           'neck': B((0, 0), (a, -28), (H - 0.06, -36), (H + 0.04, 38), (H + 0.4, 14), (L - 0.2, 0)), 'yaw': B((0, 0), (a, 10), (H, 0)),
           'jaw': B((0, 0), (a, 30), (H, 52), (H + 0.4, 8), (L - 0.2, 0))}
    out |= flare([(0, 0), (a, 20), (H, 50), (L - 0.3, 0)])
    for leg, k in (('lh', 0.0), ('rh', 0.04)):
        out[leg + '_y'] = B((0, 0), (H - 0.45 + k, 0), (H - 0.2 + k, 10), (H + k, 20), (H + 0.2 + k, 4), (H + 0.3 + k, 0))
        out[leg + '_z'] = B((0, 0), (H - 0.45 + k, 0), (H + k, 24), (H + 0.3 + k, 6), (L - 0.25, 0))
    for leg, k in (('lf', 0.0), ('rf', 0.06)):
        out[leg + '_z'] = B((0, 0), (H - 0.55 + k, 0), (H - 0.4 + k, -32), (H + 0.1 + k, -32), (H + 0.3 + k, -8), (L - 0.3, -6), (L - 0.05, 0))
        out[leg + '_y'] = B((0, 0), (H - 0.55 + k, 0), (H - 0.47 + k, 30), (H - 0.4 + k, 0), (H + 0.1 + k, 0), (H + 0.2 + k, 20), (H + 0.3 + k, 0))
    return out


def hip_check(H, L, side=1):
    """Hip Check (flank, and for anything under its hips): it leans away, then throws its whole hindquarters sideways like a swung door, the
    spine snapping into a C, the near hind leg stepping out, the head and tail swinging round to meet."""
    near, far = ('r' if side > 0 else 'l'), ('l' if side > 0 else 'r')
    out = {'rootx': B((0, 0), (H - 0.35, -8 * side), (H, 22 * side), (H + 0.3, 18 * side), (L - 0.1, 0)),
           'rootroll': B((0, 0), (H - 0.35, -10 * side), (H, 18 * side), (H + 0.3, 12 * side), (L - 0.1, 0)),
           'bend': B((0, 0), (H - 0.35, 20 * side), (H, -26 * side), (L - 0.2, 0)), 'curl': B((0, 0), (H - 0.35, -10 * side), (H, 18 * side), (L - 0.2, 0)),
           'arch': B((0, 0), (H - 0.35, 10), (H, -10), (L - 0.2, 0)), 'crouch': B((0, 0), (H - 0.35, 12), (H, 5), (L - 0.2, 0)),
           'tail1': B((0, 0), (H - 0.3, 30 * side), (H + 0.1, -44 * side), (L, 0)), 'tailp': B((0, 0), (H - 0.3, 10), (H + 0.1, 20), (L - 0.15, 0)),
           'yaw': B((0, 0), (H - 0.3, 26 * side), (H, 40 * side), (L - 0.2, 0)), 'neck': B((0, 0), (H - 0.3, -34), (H, 36), (H + 0.3, 22), (L - 0.2, 0)),
           'jaw': B((0, 0), (H, 36), (L - 0.2, 0)), 'rooty': B((0, 0), (H - 0.15, 3), (H, 0))}
    out |= flare([(0, 0), (H - 0.3, 20), (H, 36), (L - 0.3, 0)])
    out[near + 'f_x'] = B((0, 0), (H - 0.3, -6), (H, 20), (L - 0.2, 0))
    out[near + 'f_y'] = B((0, 0), (H - 0.25, 0), (H - 0.12, 30), (H, 0), (L - 0.4, 0), (L - 0.3, 10), (L - 0.2, 0))
    out[near + 'f_z'] = B((0, 0), (H - 0.35, 12), (H, -24), (L - 0.3, -20), (L - 0.2, 0))
    out[near + 'h_y'] = B((0, 0), (H - 0.3, 0), (H - 0.15, 18), (H, 0))
    out[near + 'h_x'] = B((0, 0), (H - 0.3, 0), (H, 12), (L - 0.2, 0))
    out[near + 'h_z'] = B((0, 0), (H - 0.3, 0), (H, -14), (L - 0.2, 0))
    out[far + 'f_y'] = B((0, 0), (H - 0.35, 0), (H - 0.25, 26), (H - 0.12, 0), (H + 0.2, 0), (H + 0.3, 18), (H + 0.42, 0))
    out[far + 'f_z'] = B((0, 0), (H - 0.35, 0), (H - 0.12, 20), (H + 0.42, -12), (L - 0.2, 0))
    out[far + 'h_y'] = B((0, 0), (H, 0), (H + 0.12, 16), (H + 0.25, 0))
    out[far + 'h_z'] = B((0, 0), (H, 0), (H + 0.25, 10), (L - 0.2, 0))
    return out


def rear_crash(H, L):
    """Rear Crash (for whoever is under it): it rears high on its hind legs, fore limbs raised and the fins spread (the tell), shudders there,
    then falls forward flat, all four limbs splaying out and the whole belly crushing the ground under it; it levers itself back up."""
    up = H - 0.62
    out = {'rear': B((0, 0), (up, 44), (H - 0.12, 50), (H, 0), (H + 0.5, 0), (L, 0)),
           'rootz': B((0, 0), (H - 0.14, 0), (H, -14), (H + 0.4, -12), (L - 0.3, 0)),
           'lf_y': B((0, 0), (up, 40), (H - 0.12, 44), (H - 0.03, 16), (H, 0)), 'rf_y': B((0, 0), (up, 42), (H - 0.12, 46), (H - 0.03, 18), (H, 0)),
           'lf_z': B((0, 0), (up - 0.25, 10), (up, -26), (H - 0.12, -30), (H, -20), (H + 0.5, -16), (L - 0.3, 0)),
           'rf_z': B((0, 0), (up - 0.25, 10), (up, -26), (H - 0.12, -30), (H, -20), (H + 0.5, -16), (L - 0.3, 0)),
           'lf_x': B((0, 0), (up, 4), (H - 0.12, 8), (H + 0.04, 22), (H + 0.6, 22), (L - 0.3, 0)), 'rf_x': B((0, 0), (up, 4), (H - 0.12, 8), (H + 0.04, 22), (H + 0.6, 22), (L - 0.3, 0)),
           'lh_x': B((0, 0), (H, 0), (H + 0.1, 10), (H + 0.6, 10), (L - 0.3, 0)), 'rh_x': B((0, 0), (H, 0), (H + 0.1, 10), (H + 0.6, 10), (L - 0.3, 0)),
           'arch': B((0, 0), (up - 0.2, 10), (up, -22), (H - 0.1, -24), (H, 20), (H + 0.5, 8), (L - 0.3, 0)),
           'lean': B((0, 0), (up, -6), (H, 12), (L - 0.3, 0)), 'crouch': B((0, 0), (up - 0.2, 10), (up, -2), (H, 16), (H + 0.6, 14), (L - 0.3, 0)),
           'neck': B((0, 0), (up - 0.2, 20), (up, -34), (H - 0.1, -30), (H, 34), (H + 0.5, 20), (H + 0.9, -8), (L - 0.3, 0)),
           'jaw': B((0, 0), (up, 60), (H, 30), (H + 0.5, 8), (L - 0.3, 0)), 'hroll': B((0, 0), (up, -10), (H - 0.1, 10), (H, 0)),
           'tailp': B((0, 0), (up - 0.2, 10), (up, -18), (H, 30), (H + 0.4, 10), (L - 0.3, 0)), 'tail1': B((0, 0), (up, 16), (H - 0.1, -16), (H + 0.2, 20), (L, 0)),
           'bend': B((0, 0), (up, 10), (H - 0.1, -10), (H + 0.3, 6), (L - 0.2, 0))}
    out |= flare([(0, 0), (up - 0.2, 10), (up, 72), (H - 0.1, 78), (H + 0.04, 30), (H + 0.6, 24), (L - 0.3, 0)])
    out |= merge(step('lh', up - 0.05, up=6, dz=-6, dur=0.2), step('rh', up + 0.1, up=6, dz=-4, dur=0.2))
    return out


def roll_windup(H, L):
    """Ice Roll's wind-up: it drops flat, the head thrown over one shoulder and the limbs gathering in (the tell), then topples onto its side
    into the roll, the rolled spines already dragging (its run clip, `roll_loop`, carries it on)."""
    out = {'crouch': B((0, 0), (H - 0.5, 14), (H - 0.15, 18), (L, 16)), 'lean': B((0, 0), (H - 0.5, 6), (H, 10), (L, 8)),
           'arch': B((0, 0), (H - 0.5, 20), (H - 0.1, 26), (L, 24)), 'curl': B((0, 0), (H - 0.5, 10), (H, 26), (L, 26)), 'bend': B((0, 0), (H - 0.5, -14), (H, -30), (L, -30)),
           'neck': B((0, 0), (0.1, -22), (H - 0.5, 34), (H - 0.2, 12), (H, 52), (L, 50)), 'yaw': B((0, 0), (H - 0.5, -28), (H, -34), (L, -34)), 'jaw': B((0, 0), (H - 0.4, 20), (H, 6), (L, 6)),
           'tail1': B((0, 0), (H - 0.5, 30), (H, 44), (L, 44)), 'tailp': B((0, 0), (H - 0.5, 14), (H, 24), (L, 24)),
           'rootroll': B((0, 0), (H - 0.5, 0), (H - 0.25, 10), (H, 70), (L, 90)), 'rooty': B((0, 0), (H - 0.5, 0), (H, 10), (L, 14)),
           'lf_y': B((0, 0), (0.12, 26), (0.28, 0), (H - 0.4, 6), (H, 30), (L, 18)), 'rf_y': B((0, 0), (0.3, 0), (0.42, 28), (0.55, 0), (H - 0.3, 6), (H, 30), (L, 18)),
           'lh_y': B((0, 0), (H - 0.35, 0), (H - 0.15, 8), (H, 24), (L, 16)), 'rh_y': B((0, 0), (H - 0.25, 0), (H, 24), (L, 16)),
           'lf_z': B((0, 0), (0.12, -14), (0.28, 8), (H, 4), (L, 14)), 'rf_z': B((0, 0), (0.42, -14), (0.55, 8), (H, 4), (L, 14))}
    out |= flare([(0, 0), (H - 0.5, 30), (H - 0.15, 60), (H, 0), (L, 0)])
    return out


def roll_loop(L=0.8):
    """Ice Roll's roll (a loop, played while it travels): the whole body barrel-rolling along the ground, curled, the limbs drawn in and
    the spined back sweeping the ground; the tail flung round after it."""
    q = lambda a, b, c_=0.0: B((0, a), (L * 0.25, b), (L * 0.5, a + c_), (L * 0.75, b), (L, a))
    return br.act(N, L, {'rootroll': B((0, 90), (L, 450)), 'rooty': B((0, 14), (L * 0.25, 20), (L * 0.5, 14), (L * 0.75, 20), (L, 14)),
                         'crouch': B((0, 14)), 'curl': q(28, 10), 'arch': q(26, 6), 'bend': B((0, -30), (L * 0.5, 10), (L, -30)), 'neck': q(38, 64),
                         'yaw': B((0, -30), (L * 0.5, 20), (L, -30)), 'jaw': B((0, 6), (L * 0.5, 40), (L, 6)), 'tail1': B((0, 46), (L * 0.5, -40), (L, 46)), 'tailp': q(24, 6),
                         'lf_y': q(10, 34), 'rf_y': q(34, 10), 'lh_y': q(12, 34), 'rh_y': q(34, 12), 'lf_z': q(14, -22), 'rf_z': q(-22, 14),
                         'lh_z': q(18, -30), 'rh_z': q(-30, 18), 'lh_x': q(0, 14), 'rh_x': q(14, 0)} | flare([(0, 0), (L * 0.5, 50), (L, 0)]), loop=True)


def charge_windup(H, L):
    """Fang Charge's wind-up: it drops its shoulders and puts its head down between its fore paws, the sabres levelled like lances (the tell),
    scrapes the ground twice with a fore paw and digs all four in; its run (`charge_run`) takes over at the hit."""
    out = {'crouch': B((0, 0), (H - 0.35, 14), (H, 10), (L, 10)), 'lean': B((0, 0), (H - 0.35, 12), (H, 14), (L, 14)),
           'arch': B((0, 0), (H - 0.35, 16), (H, 8), (L, 8)), 'hipz': B((0, 0), (H - 0.35, 8), (H, -6), (L, -4)),
           'neck': B((0, 0), (0.1, -10), (0.28, 44), (H, 40), (L, 40)), 'head': B((0, 0), (H - 0.3, 12), (L, 12)), 'jaw': B((0, 0), (H - 0.3, 6), (L, 4)),
           'yaw': B((0, 0), (H - 0.3, -10), (H, 0), (L, 0)), 'bend': B((0, 0), (H - 0.35, -10), (H, 0), (L, 0)),
           'tail1': B((0, 0), (H - 0.2, 20), (H, -8), (L, 0)), 'tailp': B((0, 0), (H - 0.3, 22), (H, 26), (L, 24))}
    out |= flare([(0, 0), (H - 0.3, 6), (L, 0)])
    out['rf_y'] = B((0, 0), (0.16, 22), (0.3, 0), (0.42, 22), (0.55, 0), (H, 0))
    out['rf_z'] = B((0, 0), (0.16, -6), (0.3, 10), (0.42, -6), (0.55, 10), (H + 0.1, 14), (L, 14))
    out['lf_y'] = B((0, 0), (H - 0.3, 0), (H - 0.2, 14), (H - 0.1, 0), (H + 0.1, 0), (H + 0.2, 20), (H + 0.3, 0))
    out['lf_z'] = B((0, 0), (H - 0.3, 0), (H, 10), (H + 0.3, -20), (L, -20))
    out['lh_z'] = B((0, 0), (H - 0.2, -4), (H, 18), (L, 14))
    out['rh_z'] = B((0, 0), (H - 0.1, -4), (H + 0.1, 18), (L, 14))
    return out


def charge_run():
    """Fang Charge's run: a low bound with the head down and the sabres thrust forward, the shoulders working, the fins swept back."""
    m = br.gait(N, 0.40, 13.0, 0.27, 12, BOUND_SEQ, drop=8, lean=10, bob=2.6, roll=3, head_low=26, tail_amp=1.5, tail_lift=-2, flex=8, fore_duty=0.72,
                extra=lambda c, t, p: [c.add('jaw', 'rotation', t, 0, -4),
                                       c.add('neck', 'rotation', t, 0, 12 * math.sin(4 * math.pi * p)), c.add('neck2', 'rotation', t, 1, 10 * math.sin(2 * math.pi * p)),
                                       c.add('tail1', 'rotation', t, 1, 14 * math.sin(2 * math.pi * p - 0.8))])
    return m


def pounce(H, L, land):
    """Ice Pounce (far): crouched, the haunches wiggling (the tell), it springs (BeastKit's LEAP throws the body at the hit): the spine uncoils
    from a hump to a full stretch, fore claws thrown ahead, hind legs trailing, the sabres leading; it lands on its prey with both fore paws,
    compressing, and stabs once as it lands."""
    up = H - 0.5
    wig = [(0.1 + k * 0.08, (8 if k % 2 == 0 else -8)) for k in range(int((up - 0.2) / 0.08))]
    out = {'crouch': B((0, 0), (up, 16), (H - 0.06, 16), (H + 0.08, -6), (land - 0.04, -2), (land + 0.08, 16), (land + 0.45, 8), (L - 0.2, 0)),
           'arch': B((0, 0), (up, 16), (H - 0.06, 20), (H + 0.12, -24), (land - 0.08, -18), (land + 0.08, 22), (land + 0.5, 8), (L - 0.2, 0)),
           'lean': B((0, 0), (up, 8), (H + 0.1, -10), (land - 0.1, 6), (land + 0.05, 14), (L - 0.2, 0)),
           'rooty': B((0, 0), (H, 0), (H + 0.2, 26), (land - 0.1, 14), (land, 0)),
           'b:pelvis:y': B((0, 0), *wig, (up, 0)), 'b:body:z': B((0, 0), *[(t, v * 0.5) for t, v in wig], (up, 0)),
           'neck': B((0, 0), (up, 30), (H, 28), (H + 0.15, -28), (land - 0.1, -10), (land, 34), (land + 0.3, 16), (L - 0.2, 0)),
           'jaw': B((0, 0), (up, 24), (H + 0.1, 56), (land - 0.04, 70), (land + 0.05, 6), (land + 0.4, 10), (L - 0.2, 0)),
           'tailp': B((0, 0), (up, 16), (H + 0.2, 26), (land, -12), (L - 0.2, 0)), 'tail1': B((0, 0), (H + 0.2, 0), (land + 0.1, 16), (land + 0.4, -10), (L, 0)),
           'yaw': B((0, 0), (up, 8), (H, 0), (land + 0.3, -10), (L - 0.15, 0))}
    out |= flare([(0, 0), (up, 12), (H + 0.15, 56), (land - 0.1, 50), (land + 0.05, 10), (L - 0.3, 0)])
    for leg in ('lf', 'rf'):
        out[leg + '_y'] = B((0, 0), (H, 0), (H + 0.15, 28), (land - 0.1, 18), (land, 0))
        out[leg + '_z'] = B((0, 0), (up, 6), (H, 8), (H + 0.15, -40), (land - 0.05, -34), (land + 0.1, -18), (L - 0.3, -8), (L - 0.1, 0))
        out[leg + '_r'] = B((0, 0), (H + 0.15, 30), (land, -20), (land + 0.25, 0))
    for leg in ('lh', 'rh'):
        out[leg + '_y'] = B((0, 0), (H + 0.05, 0), (H + 0.22, 14), (land - 0.06, 4), (land, 0))
        out[leg + '_z'] = B((0, 0), (up, -6), (H + 0.05, 0), (H + 0.22, 30), (land - 0.1, 8), (land, 0))
    return out


def snow_fling(H, L):
    """Snow Fling (far): head low, it digs both fore paws into the ground in turn, scooping (the tell), then heaves the whole forequarters up
    and forward, hurling what it dug at its prey, the head butting through the spray."""
    d1, d2 = 0.36, 0.7
    out = {'lf_y': B((0, 0), (d1 - 0.2, 20), (d1, -2), (d1 + 0.2, 6), (H - 0.3, 20), (H - 0.06, 0), (H + 0.12, 36), (H + 0.4, 6), (L - 0.3, 0)),
           'lf_z': B((0, 0), (d1 - 0.2, -14), (d1, -22), (d1 + 0.22, 12), (H - 0.3, 12), (H - 0.06, 16), (H + 0.12, -36), (H + 0.4, -14), (L - 0.3, 0)),
           'rf_y': B((0, 0), (d2 - 0.2, 20), (d2, -2), (d2 + 0.2, 6), (H - 0.3, 20), (H - 0.06, 0), (H + 0.12, 36), (H + 0.4, 6), (L - 0.3, 0)),
           'rf_z': B((0, 0), (d2 - 0.2, -14), (d2, -22), (d2 + 0.22, 12), (H - 0.3, 12), (H - 0.06, 16), (H + 0.12, -36), (H + 0.4, -14), (L - 0.3, 0)),
           'rear': B((0, 0), (H - 0.3, 0), (H - 0.08, 6), (H + 0.12, 20), (H + 0.5, 6), (L - 0.2, 0)),
           'crouch': B((0, 0), (d1, 11), (d2, 13), (H - 0.06, 14), (H + 0.15, 3), (L - 0.2, 0)), 'lean': B((0, 0), (d1, 10), (H - 0.06, 14), (H + 0.12, -6), (L - 0.2, 0)),
           'arch': B((0, 0), (d1, 14), (H - 0.06, 18), (H + 0.12, -14), (L - 0.2, 0)), 'bend': B((0, 0), (d1, 12), (d2, -12), (H - 0.06, 0), (L - 0.2, 0)),
           'twist': B((0, 0), (d1, 10), (d2, -10), (H, 0), (L - 0.2, 0)),
           'neck': B((0, 0), (d1, 40), (d2, 38), (H - 0.06, 44), (H + 0.12, -24), (H + 0.5, 6), (L - 0.2, 0)), 'jaw': B((0, 0), (d1, 8), (H + 0.1, 48), (H + 0.45, 6), (L - 0.2, 0)),
           'yaw': B((0, 0), (d1, 14), (d2, -14), (H, 0), (L - 0.2, 0)), 'hroll': B((0, 0), (d1, 10), (d2, -10), (H + 0.1, 0), (L - 0.2, 0)),
           'tail1': B((0, 0), (d1, 22), (d2, -22), (H, 10), (L, 0)), 'tailp': B((0, 0), (d1, 14), (H, 26), (H + 0.3, 8), (L - 0.15, 0)),
           'rootz': B((0, 0), (H - 0.06, 0), (H + 0.12, -12), (L - 0.3, 0))}
    out |= flare([(0, 0), (d1, 12), (H, 36), (H + 0.4, 12), (L - 0.3, 0)])
    out |= merge(step('lh', d1, up=6, dz=-6, dur=0.2), step('rh', d2, up=6, dz=-6, dur=0.2))
    return out


def ice_shards(H, L):
    """Ice Shards (far): the chest swells and the head draws down and back with the jaws clamped while the shards gather at its throat (the
    tell), then the head whips forward and the jaws burst open, hurling them; the recoil rocks it back on its haunches, the fins flung wide."""
    a = H - 0.8
    out = {'arch': B((0, 0), (a, 14), (H - 0.1, 22), (H, -18), (H + 0.3, -6), (L - 0.3, 0)),
           'crouch': B((0, 0), (a, 7), (H - 0.1, 10), (H, 2), (H + 0.5, 6), (L - 0.2, 0)), 'rear': B((0, 0), (H - 0.1, 0), (H + 0.05, 8), (H + 0.5, 2), (L - 0.2, 0)),
           'lean': B((0, 0), (a, 4), (H - 0.1, 8), (H, -8), (L - 0.2, 0)), 'hipz': B((0, 0), (H - 0.1, 4), (H, 8), (L - 0.2, 0)),
           'neck': B((0, 0), (a, 30), (H - 0.1, 44), (H - 0.02, -22), (H + 0.3, -14), (L - 0.2, 0)), 'head': B((0, 0), (a, 10), (H - 0.1, 16), (H, -12), (L - 0.2, 0)),
           'jaw': B((0, 0), (a, 0), (H - 0.1, 0), (H - 0.02, 68), (H + 0.5, 50), (L - 0.3, 0)),
           'hroll': B((0, 0), (H - 0.1, 0), *[(H - 0.1 + k * 0.06, 4 if k % 2 else -4) for k in range(1, 10)], (H - 0.02, 0)),
           'tailp': B((0, 0), (a, 10), (H, 28), (H + 0.4, 10), (L - 0.15, 0)), 'tail1': B((0, 0), (a, 14), (H, -14), (L, 0)),
           'yaw': B((0, 0), (a, -12), (H - 0.1, -14), (H, 4), (L - 0.2, 0))}
    out |= flare([(0, 0), (a, 14), (H - 0.1, 24), (H, 72), (H + 0.5, 50), (L - 0.3, 0)])
    out |= merge(step('lf', H - 0.04, up=14, dz=10, dur=0.2, back=L - 0.4), step('rf', H, up=14, dz=10, dur=0.2, back=L - 0.4))
    return out


def glacier_line(H, L):
    """Glacier Line (far): it rears on its hind legs, both fore limbs raised high with the fins spread like a pair of axes (the tell), then
    brings them down together onto the ground; the whole weight comes forward after them and the ice splits away from its paws in a line."""
    up = H - 0.62
    out = {'rear': B((0, 0), (up, 32), (H - 0.1, 36), (H, 0), (L, 0)),
           'lf_y': B((0, 0), (up, 40), (H - 0.1, 44), (H - 0.02, 14), (H, 0)), 'rf_y': B((0, 0), (up, 40), (H - 0.1, 44), (H - 0.02, 14), (H, 0)),
           'lf_z': B((0, 0), (up - 0.2, 8), (up, -20), (H - 0.1, -22), (H, -24), (H + 0.5, -20), (L - 0.3, 0)), 'rf_z': B((0, 0), (up - 0.2, 8), (up, -20), (H - 0.1, -22), (H, -24), (H + 0.5, -20), (L - 0.3, 0)),
           'lf_x': B((0, 0), (up, 10), (H - 0.1, 14), (H, -6), (L - 0.3, 0)), 'rf_x': B((0, 0), (up, 10), (H - 0.1, 14), (H, -6), (L - 0.3, 0)),
           'arch': B((0, 0), (up - 0.2, 10), (up, -18), (H - 0.1, -20), (H, 22), (H + 0.4, 10), (L - 0.3, 0)),
           'lean': B((0, 0), (up, -4), (H, 12), (L - 0.3, 0)), 'crouch': B((0, 0), (up - 0.2, 8), (up, -2), (H, 14), (H + 0.5, 8), (L - 0.3, 0)),
           'neck': B((0, 0), (up - 0.2, 20), (up, -30), (H - 0.1, -28), (H, 34), (H + 0.5, 18), (L - 0.3, 0)), 'jaw': B((0, 0), (up, 56), (H, 30), (H + 0.4, 6), (L - 0.3, 0)),
           'tailp': B((0, 0), (up, -14), (H, 30), (H + 0.4, 10), (L - 0.3, 0)), 'tail1': B((0, 0), (up, 12), (H - 0.1, -12), (H + 0.2, 16), (L, 0)),
           'bend': B((0, 0), (up, 8), (H - 0.1, -8), (H + 0.3, 4), (L - 0.2, 0)), 'rootz': B((0, 0), (H - 0.1, 0), (H + 0.1, -16), (L - 0.3, 0))}
    out |= flare([(0, 0), (up - 0.2, 20), (up, 84), (H - 0.1, 88), (H + 0.04, 30), (L - 0.3, 0)])
    out |= merge(step('lh', up - 0.05, up=6, dz=-6, dur=0.2), step('rh', up + 0.08, up=6, dz=-4, dur=0.2))
    return out


def hop(L, d, back=False):
    """A hop (BeastKit's HOP moves the body): it gathers its spine, springs off all four bent away from where it goes, paws drawn up, and
    lands soft and low, already facing its prey."""
    a = 0.28
    out = {'crouch': B((0, 0), (a - 0.1, 12), (a + 0.05, -4), (a + 0.35, -2), (a + 0.45, 12), (L - 0.2, 0)),
           'arch': B((0, 0), (a - 0.1, 14), (a + 0.1, -14), (a + 0.4, 4), (a + 0.5, 12), (L - 0.2, 0)),
           'bend': B((0, 0), (a, -18 * d), (a + 0.4, 12 * d), (L - 0.2, 0)), 'curl': B((0, 0), (a, 12 * d), (a + 0.4, 6 * d), (L - 0.2, 0)),
           'lean': B((0, 0), (a, -8 if back else 4), (a + 0.45, 6), (L - 0.2, 0)),
           'tail1': B((0, 0), (a + 0.1, -30 * d), (a + 0.5, 14 * d), (L, 0)),
           'tailp': B((0, 0), (a + 0.1, 20 if not back else -30), (a + 0.5, 4 if not back else 34), (L - 0.2, 0)),
           'neck': B((0, 0), (a, 24), (a + 0.3, -24), (a + 0.5, 26), (L - 0.2, 0)), 'yaw': B((0, 0), (a, -20 * d), (L - 0.2, 0)),
           'jaw': B((0, 0), (a + 0.45, 24), (L - 0.2, 0)), 'rooty': B((0, 0), (a, 0), (a + 0.2, 14), (a + 0.45, 0)),
           'rootroll': B((0, 0), (a, 0), (a + 0.2, 16 * d), (a + 0.45, 0))}
    out |= flare([(0, 0), (a, 10), (a + 0.2, 40), (a + 0.45, 6), (L - 0.2, 0)])
    for leg, (dy, dz) in (('lf', (30, 18 if not back else 22)), ('rf', (30, 18 if not back else 22)), ('lh', (14, -10)), ('rh', (14, -10))):
        out[leg + '_y'] = B((0, 0), (a + 0.05, 0), (a + 0.18, dy), (a + 0.4, 4), (a + 0.47, 0))
        out[leg + '_z'] = B((0, 0), (a + 0.05, 0), (a + 0.18, dz), (a + 0.45, 0))
        out[leg + '_x'] = B((0, 0), (a + 0.05, 0), (a + 0.25, 8 * d * (1 if leg[1] == 'f' else 0.5) * (1 if leg[0] == ('r' if d > 0 else 'l') else -1)), (a + 0.5, 0))
    return out


# ------------------------------------------------------------------------------------------------------------------------ ultras

def whiteout(L=5.4):
    """Whiteout Pounce (an ultra): the haunches wiggle and the fins spread (the tell), then it springs straight up into the snow-laden air and
    is gone (a squall takes it); it is glimpsed twice, upside down, a long way off to each side, then it is back above its prey and plunges,
    crashing down with every limb splayed; a ring of ice bursts out round it, and it rolls out of the crater and stands."""
    s, gone, back, H = 0.95, 1.32, 2.5, 3.0
    wig = [(0.15 + k * 0.08, (9 if k % 2 == 0 else -9)) for k in range(int((s - 0.3) / 0.08))]
    out = {'crouch': B((0, 0), (s - 0.4, 16), (s - 0.05, 18), (s + 0.1, -4), (back, -4), (back + 0.14, 6), (H - 0.06, 6), (H, 20), (H + 0.4, 12), (L - 0.4, 0)),
           'arch': B((0, 0), (s - 0.4, 18), (s - 0.05, 22), (s + 0.12, -26), (back, -22), (H - 0.1, 26), (H, 24), (H + 0.5, 6), (L - 0.4, 0)),
           'lean': B((0, 0), (s - 0.4, 8), (s + 0.1, -12), (back, -10), (H - 0.1, 16), (H, 16), (L - 0.4, 0)),
           'b:pelvis:y': B((0, 0), *wig, (s - 0.2, 0)), 'b:body:z': B((0, 0), *[(t, v * 0.5) for t, v in wig], (s - 0.2, 0)),
           'rooty': B((0, 0), (s, 0), (s + 0.18, 70), (gone, 150), (back - 0.02, 150), (back + 0.16, 136), (H - 0.08, 46), (H, 0), (H + 0.5, 0)),
           'rootpitch': B((0, 0), (s, 0), (s + 0.2, -28), (gone, 0), (back, 180), (back + 0.2, 150), (H - 0.1, 60), (H, 0), (H + 0.3, 0)),
           'vis': B((0, 1), (gone - 0.03, 1), (gone, 0), (1.55, 0), (1.56, 1), (1.62, 1), (1.63, 0), (1.95, 0), (1.96, 1), (2.02, 1), (2.03, 0), (back - 0.03, 0), (back, 1)),
           'rootx': B((0, 0), (1.5, 0), (1.55, -90), (1.62, -90), (1.9, 0), (1.95, 100), (2.03, 100), (back - 0.1, 0), (back, 0)),
           'rootz': B((0, 0), (1.5, 0), (1.55, -40), (1.95, 60), (back - 0.1, 0), (back, 0)),
           'neck': B((0, 0), (s - 0.3, 30), (s + 0.1, -30), (back, 34), (H - 0.1, 28), (H, 36), (H + 0.5, 20), (H + 1.1, 4), (L - 0.4, 0)),
           'jaw': B((0, 0), (s - 0.3, 40), (s + 0.1, 60), (back + 0.1, 50), (H - 0.06, 66), (H + 0.05, 20), (H + 0.5, 30), (L - 0.4, 0)),
           'tailp': B((0, 0), (s - 0.4, 18), (s + 0.12, 30), (back, -20), (H, -26), (H + 0.5, 6), (L - 0.4, 0)),
           'tail1': B((0, 0), *[(0.1 + k * 0.12, 14 if k % 2 else -14) for k in range(int((s - 0.3) / 0.12))], (s, 0), (back, 24), (H + 0.1, -30), (H + 0.5, 12), (L - 0.4, 0)),
           'yaw': B((0, 0), (H, 0), (H + 0.5, 12), (H + 1.0, -8), (L - 0.4, 0)),
           'rootroll': B((0, 0), (H + 0.7, 0), (H + 1.4, 360)), 'rootx2': B((0, 0), (L, 0))}
    del out['rootx2']
    out['rootroll'] = [(0, 0), (H + 0.6, 0), (H + 1.35, 360), (L - 0.4, 360)]
    out |= flare([(0, 0), (s - 0.5, 30), (s - 0.05, 60), (s + 0.2, 88), (back + 0.1, 84), (H - 0.1, 90), (H, 60), (H + 0.6, 26), (L - 0.4, 0)])
    for leg in ('lf', 'rf', 'lh', 'rh'):
        fore = leg[1] == 'f'
        out[leg + '_y'] = B((0, 0), (s, 0), (s + 0.2, 26), (back + 0.2, 22), (H - 0.1, 30), (H, 0), (H + 0.5, 0))
        out[leg + '_z'] = B((0, 0), (s, 0), (s + 0.2, 12 if fore else -10), (back + 0.2, -34 if fore else 18), (H - 0.1, -40 if fore else 24), (H, -14 if fore else 4), (H + 0.5, 0))
        out[leg + '_x'] = B((0, 0), (H - 0.1, 0), (H, 26 if fore else 12), (H + 0.7, 20 if fore else 10), (L - 0.5, 0))
    return out


def glacier_roll(L=4.6):
    """Glacier Roll (an ultra): it flattens itself and rolls: three barrel-rolls in a row across the arena, each carrying it round a corner
    (the spines raking the ground, the limbs tucked, a hop between), the last throwing it up onto its fore paws to hammer the ground flat."""
    seg = [(0.7, 1.5, 0.0), (1.62, 2.42, 1.0), (2.54, 3.34, -1.0)]
    out = {'crouch': B((0, 0), (0.5, 16), (0.7, 14), (3.34, 14), (3.5, 0), (3.9, 16), (4.1, 8), (L - 0.3, 0)),
           'arch': B((0, 0), (0.5, 22), (0.7, 26), (3.34, 26), (3.5, -20), (3.9, 24), (L - 0.3, 0)),
           'curl': B((0, 0), (0.5, 14), (0.7, 28), (3.34, 28), (3.5, 0), (L - 0.3, 0)),
           'bend': B((0, 0), (0.5, -18), (0.7, -30), (3.34, -30), (3.5, 0), (L - 0.3, 0)),
           'neck': B((0, 0), (0.5, 26), (0.7, 40), *[(0.9 + k * 0.4, 70 if k % 2 else 20) for k in range(7)], (3.34, 40), (3.5, -26), (3.9, 36), (4.1, 14), (L - 0.3, 0)),
           'jaw': B((0, 0), (0.4, 40), (0.7, 6), (3.34, 6), (3.5, 60), (3.9, 40), (L - 0.3, 0)),
           'tail1': B((0, 0), (0.5, 30), (0.7, 46), (1.1, 24), (1.5, 46), (2.0, 20), (2.42, 46), (3.34, 40), (3.6, -20), (4.0, 14), (L, 0)),
           'tailp': B((0, 0), (0.5, 12), (0.7, 24), (3.34, 24), (3.9, 30), (L - 0.3, 0))}
    roll, yaw, up, wy = [(0, 0)], [(0, 0)], [(0, 0)], 0.0
    for t0, t1, turn in seg:
        roll += [(t0, 90), (t1, 450)]
        yaw += [(t0 - 0.02, wy), (t0 + 0.1, wy + 40 * turn)]
        wy += 40 * turn
        up += [(t0, 14), ((t0 + t1) / 2, 22), (t1, 14)]
    out['rootroll'] = [(0, 0), (0.5, 0), (0.7, 70)] + roll[1:] + [(3.5, 450), (3.75, 360)]
    out['rootyaw'] = yaw + [(3.34, wy), (3.5, wy)]
    out['rooty'] = up + [(3.34, 14), (3.5, 24), (3.75, 0)]
    for i, leg in enumerate(('lf', 'rf', 'lh', 'rh')):   # drawn in while it rolls, paddling at the ground as it comes round, then thrown out for the finisher
        fore = leg[1] == 'f'
        paddle = [(0.7 + k * 0.2 + i * 0.05, 30 if k % 2 == (i % 2) else 8) for k in range(13)]
        out[leg + '_y'] = B((0, 0), (0.5, 0), (0.7, 18), *paddle, (3.34, 18), (3.5, 36 if fore else 12), (3.75, 40 if fore else 8), (3.9, 0))
        out[leg + '_z'] = B((0, 0), (0.7, 12), (3.34, 12), (3.6, -30 if fore else 10), (3.9, -22 if fore else 0), (L - 0.3, 0))
    out['rear'] = B((0, 0), (3.34, 0), (3.6, 34), (3.78, 0), (L, 0))
    out |= flare([(0, 0), (0.4, 40), (0.65, 0), (3.3, 0), (3.5, 80), (3.8, 40), (L - 0.3, 0)])
    return out


def pin_maul(L=4.8):
    """Pin and Maul (an ultra): it creeps in low, springs, and lands with both paws on its prey, flat on it; held down, it rakes with both hind
    claws in turn like a cat (the body rocking with each kick), bites and shakes, drives its sabres down once more, and flings it off."""
    s, land = 0.8, 1.35
    kick = lambda ph: [(land + 0.2 + ph + k * 0.17, (1 if k % 2 == 0 else 0)) for k in range(9)]
    out = {'crouch': B((0, 0), (s - 0.3, 14), (s, 14), (s + 0.1, -4), (land - 0.04, -2), (land + 0.1, 18), (3.6, 18), (3.9, 8), (L - 0.3, 0)),
           'lean': B((0, 0), (s - 0.3, 8), (s + 0.1, -10), (land, 14), (3.0, 14), (3.5, 6), (L - 0.3, 0)),
           'arch': B((0, 0), (s - 0.3, 16), (s + 0.12, -24), (land - 0.08, -16), (land + 0.1, 22), (3.0, 20), (3.5, -16), (3.65, 24), (L - 0.3, 0)),
           'rooty': B((0, 0), (s, 0), (s + 0.2, 30), (land - 0.1, 16), (land, 0), (L, 0)),
           'rootz': B((0, 0), (land + 0.1, 0), (land + 0.2, -8), (3.0, -8), (L - 0.3, 0)),
           'neck': B((0, 0), (s - 0.3, 24), (s + 0.1, -30), (land - 0.1, -14), (land, 34), (1.7, 30), (1.9, -10), (2.1, 34), (2.4, -10), (2.6, 34), (3.1, -30), (3.5, -40), (3.62, 42), (3.9, 30), (4.2, -10), (L - 0.3, 0)),
           'jaw': B((0, 0), (s, 30), (land - 0.04, 70), (land + 0.05, 4), (1.7, 4), (1.9, 60), (2.1, 4), (2.4, 60), (2.6, 4), (3.1, 70), (3.5, 78), (3.62, 4), (4.2, 30), (L - 0.3, 0)),
           'hroll': B((0, 0), (2.6, 0), *[(2.65 + k * 0.07, 22 if k % 2 else -22) for k in range(8)], (3.2, 0)),
           'rock': B((0, 0), (L, 0)),
           'bend': B((0, 0), *[(land + 0.2 + k * 0.17, (12 if k % 2 else -12)) for k in range(9)], (3.0, 0), (L - 0.3, 0)),
           'twist': B((0, 0), *[(land + 0.2 + k * 0.17, (8 if k % 2 else -8)) for k in range(9)], (3.0, 0), (L - 0.3, 0)),
           'tail1': B((0, 0), (s, 14), (land, -20), (2.4, 20), (3.5, -24), (L, 0)), 'tailp': B((0, 0), (s - 0.3, 10), (land, -10), (3.62, 30), (L - 0.3, 0)),
           'yaw': B((0, 0), (s, -8), (land + 0.3, 0), (L - 0.3, 0))}
    del out['rock']
    out['lf_y'] = B((0, 0), (s + 0.1, 0), (s + 0.25, 28), (land - 0.1, 18), (land, 0))
    out['rf_y'] = B((0, 0), (s + 0.1, 0), (s + 0.25, 28), (land - 0.1, 18), (land, 0))
    out['lf_z'] = B((0, 0), (s, 0), (s + 0.25, -38), (land - 0.05, -32), (land + 0.1, -16), (3.6, -16), (L - 0.3, 0))
    out['rf_z'] = B((0, 0), (s, 0), (s + 0.25, -38), (land - 0.05, -32), (land + 0.1, -16), (3.6, -16), (L - 0.3, 0))
    out['lh_y'] = B((0, 0), (land + 0.1, 0), *[(t, 22 * v) for t, v in kick(0.0)], (3.3, 0))
    out['rh_y'] = B((0, 0), (land + 0.1, 0), *[(t, 22 * v) for t, v in kick(0.085)], (3.3, 0))
    out['lh_z'] = B((0, 0), (land + 0.1, 0), *[(t, (-26 if v else 10)) for t, v in kick(0.0)], (3.3, 0))
    out['rh_z'] = B((0, 0), (land + 0.1, 0), *[(t, (-26 if v else 10)) for t, v in kick(0.085)], (3.3, 0))
    out |= flare([(0, 0), (s - 0.3, 20), (land, 50), (3.0, 40), (3.62, 70), (L - 0.3, 0)])
    return out


def permafrost_quake(L=5.0):
    """Permafrost Quake (an ultra): it rears onto its hind legs, the fins flared like a pair of frozen sails, and roars, the whole body
    shuddering; then it brings its fore paws down three times, each blow bigger than the last, a ring of ice walking out from each."""
    r1, r2, r3 = 1.9, 2.75, 3.85
    shud = [(1.3 + k * 0.05, (4 if k % 2 else -4)) for k in range(int((1.8 - 1.3) / 0.05))]

    def slam(h, hi):   # the rise before blow h and the fall at it
        return [(h - 0.62, 0), (h - 0.3, hi), (h - 0.06, hi), (h, 0)]
    out = {'rear': B((0, 0), (0.7, 0), (1.15, 52), (1.8, 56), *slam(r1, 40)[1:], (r2 - 0.56, 0), (r2 - 0.3, 46), (r2 - 0.06, 48), (r2, 0),
                     (r3 - 1.0, 0), (r3 - 0.5, 64), (r3 - 0.06, 68), (r3, 0), (L - 0.3, 0)),
           'rootx': B((0, 0), *shud, (1.8, 0)),
           'crouch': B((0, 0), (0.5, 10), (0.9, 12), (1.15, -2), (r1 - 0.1, -2), (r1, 16), (r1 + 0.4, 6), (r2, 18), (r2 + 0.4, 6), (r3, 22), (r3 + 0.6, 10), (L - 0.3, 0)),
           'arch': B((0, 0), (0.7, 14), (1.15, -22), (1.8, -24), (r1, 22), (r2, 24), (r3 - 0.3, -26), (r3, 28), (r3 + 0.6, 10), (L - 0.3, 0)),
           'lean': B((0, 0), (1.15, -8), (r1 - 0.1, -6), (r1, 12), (r2, 12), (r3, 16), (L - 0.3, 0)),
           'neck': B((0, 0), (0.7, 30), (1.15, -46), (1.8, -48), (r1, 36), (r1 + 0.5, 6), (r2 - 0.3, -34), (r2, 38), (r3 - 0.3, -44), (r3, 44), (r3 + 0.7, 14), (L - 0.3, 0)),
           'head': B((0, 0), (1.15, -12), (1.8, -12), (r1, 12), (r3, 14), (L - 0.3, 0)),
           'jaw': B((0, 0), (0.9, 6), (1.2, 70), (1.8, 66), (r1 - 0.06, 40), (r1, 24), (r2, 28), (r3 - 0.3, 60), (r3, 34), (r3 + 0.6, 8), (L - 0.3, 0)),
           'hroll': B((0, 0), *[(1.25 + k * 0.06, (5 if k % 2 else -5)) for k in range(10)], (1.9, 0)),
           'tailp': B((0, 0), (0.7, 6), (1.15, 30), (1.8, 28), (r1, 34), (r3, 38), (L - 0.3, 0)),
           'tail1': B((0, 0), *[(1.2 + k * 0.4, (16 if k % 2 == 0 else -16)) for k in range(4)], (r1, 0), (r3, 0), (L, 0))}
    for leg in ('lf', 'rf'):
        out[leg + '_y'] = B((0, 0), (0.7, 0), (1.15, 40), (1.8, 44), (r1 - 0.06, 20), (r1, 0), (r2 - 0.56, 0), (r2 - 0.3, 38), (r2 - 0.06, 42), (r2, 0), (r3 - 0.56, 0), (r3 - 0.3, 48), (r3 - 0.06, 52), (r3, 0), (L - 0.3, 0))
        out[leg + '_z'] = B((0, 0), (0.7, 6), (1.15, -22), (1.8, -24), (r1, -22), (r2, -26), (r3 - 0.3, -22), (r3, -30), (r3 + 0.7, -16), (L - 0.3, 0))
        out[leg + '_x'] = B((0, 0), (1.15, 10), (1.8, 14), (r1, -4), (r3, -6), (L - 0.3, 0))
    out |= flare([(0, 0), (0.6, 30), (1.15, 90), (1.8, 92), (r1, 40), (r2 - 0.3, 86), (r2, 40), (r3 - 0.3, 94), (r3, 50), (L - 0.4, 0)])
    out |= merge(step('lh', 1.1, up=6, dz=-6, dur=0.2), step('rh', 1.25, up=6, dz=-4, dur=0.2))
    return out


# ------------------------------------------------------------------------------------------------------------------------ theme moves (the Hunt's)

def theme_moves():
    """The Hunt's three theme moves (HuntBeasts.moves: g_lunge_bite = Sabre Lunge, g_flip_slam = Ice Roll, g_claw_combo = Frost Claws)."""
    t = {}
    a = {}
    mk(a, 'g_claw_combo', 2.4, 0.62, frost_claws(0.62, 2.4))
    mk(a, 'g_lunge_bite', 1.9, 0.9, merge(sabre_stab(0.9, 1.9), {'rootz': B((0, 0), (0.52, 0), (0.9, -34), (1.4, -30), (1.8, 0)), 'rooty': B((0, 0), (0.7, 0), (0.82, 5), (0.95, 0))}))
    # a single barrel roll with a slam at the end of it (the Hunt's Ice Roll)
    out = roll_windup(0.7, 1.0)
    a['g_flip_slam'] = None
    HITS['g_flip_slam'] = 0.62 / 1.7
    r = {'crouch': B((0, 0), (0.3, 14), (0.7, 14), (1.1, 6), (1.3, 16), (1.5, 8), (1.7, 0)), 'curl': B((0, 0), (0.3, 14), (0.5, 28), (1.1, 28), (1.2, 0), (1.7, 0)),
         'arch': B((0, 0), (0.3, 20), (0.5, 26), (1.1, 26), (1.25, -20), (1.35, 24), (1.7, 0)), 'bend': B((0, 0), (0.3, -14), (0.5, -30), (1.1, -30), (1.2, 0), (1.7, 0)),
         'neck': B((0, 0), (0.3, 26), (0.5, 40), (1.1, 40), (1.25, -26), (1.4, 36), (1.7, 0)), 'yaw': B((0, 0), (0.3, -28), (0.5, -34), (1.1, -34), (1.2, 0), (1.7, 0)),
         'jaw': B((0, 0), (0.3, 20), (0.5, 6), (1.1, 6), (1.25, 60), (1.45, 10), (1.7, 0)),
         'rootroll': B((0, 0), (0.3, 0), (0.45, 70), (0.6, 90), (1.1, 450), (1.22, 360)), 'rooty': B((0, 0), (0.45, 12), (0.85, 24), (1.1, 14), (1.22, 0), (1.7, 0)),
         'rootz': B((0, 0), (0.45, 0), (1.1, -40), (1.7, -36)), 'tail1': B((0, 0), (0.5, 44), (0.85, 20), (1.1, 44), (1.3, -20), (1.7, 0)), 'tailp': B((0, 0), (0.5, 24), (1.2, 24), (1.4, 6), (1.7, 0)),
         'rear': B((0, 0), (1.15, 0), (1.3, 22), (1.4, 0), (1.7, 0))}
    for leg in ('lf', 'rf', 'lh', 'rh'):
        fore = leg[1] == 'f'
        r[leg + '_y'] = B((0, 0), (0.45, 16), (1.1, 18), (1.25, 34 if fore else 10), (1.4, 0), (1.7, 0))
        r[leg + '_z'] = B((0, 0), (0.5, 12), (1.1, 12), (1.3, -30 if fore else 8), (1.5, -12 if fore else 0), (1.7, 0))
    r |= flare([(0, 0), (0.3, 50), (0.45, 0), (1.15, 0), (1.25, 80), (1.5, 30), (1.7, 0)])
    a['g_flip_slam'] = br.act(N, 1.7, r)
    return a


# ------------------------------------------------------------------------------------------------------------------------ the kit

def puff_up(L=3.6, H=2.4):
    """Puff-Up Shard Burst (signature): it plants all four, the chest heaves, and it SWELLS: the body and chest blow up to twice their girth
    (scale), the head drawn in, the ice plates standing up (the tell, 1.6 s of swelling), then it bursts: the scale snaps back, a ring of ice
    shards flies out (ZamtriosMoves.shardBurst at the hit), the recoil throws it up off its paws."""
    out = {'crouch': B((0, 0), (0.4, 6), (H - 0.1, 4), (H, -6), (H + 0.4, 6), (L - 0.3, 0)),
           'arch': B((0, 0), (0.4, 8), (H - 0.1, 20), (H, -16), (H + 0.5, 4), (L - 0.3, 0)),
           'neck': B((0, 0), (0.4, 10), (H - 0.1, 24), (H, -30), (H + 0.5, 6), (L - 0.3, 0)), 'jaw': B((0, 0), (H - 0.1, 0), (H, 60), (H + 0.6, 30), (L - 0.3, 0)),
           'rooty': B((0, 0), (H - 0.1, 0), (H + 0.12, 8), (H + 0.35, 0)),
           'tail': B((0, 0), *[(0.4 + k * 0.25, 10 if k % 2 else -10) for k in range(int((H - 0.6) / 0.25))], (H, 0), (L, 0)),
           'tailp': B((0, 0), (H - 0.2, 16), (H, -10), (L - 0.3, 0))}
    for leg in ('lf', 'rf', 'lh', 'rh'):
        out[leg + '_z'] = B((0, 0), (0.4, 4 if leg[1] == 'f' else -4), (H, 4 if leg[1] == 'f' else -4), (H + 0.2, 0))
    c = br.act(N, L, out)
    g = lambda t: 1 + 0.9 * ease_keys([(0, 0), (0.4, 0), (H - 0.1, 1), (H, 0.15), (H + 0.15, 0)], t)
    for i in range(int(L * 20) + 1):
        t = round(L * i / int(L * 20), 4)
        for b, k in (('belly', 1.0), ('chest_puff', 0.85), ('bodyicearmor', 1.1)):
            v = 1 + (g(t) - 1) * k
            c.key(b, 'scale', t, [round(v, 3), round(1 + (v - 1) * 0.8, 3), round(1 + (v - 1) * 0.5, 3)])
    return c


def belly_slide_windup(H, L):
    """Belly Slide's wind-up: it throws itself forward onto its belly, limbs swept back like a seal's, head low and level (its run clip,
    `belly_slide`, carries it)."""
    out = {'crouch': B((0, 0), (H - 0.3, 10), (H, 18), (L, 18)), 'lean': B((0, 0), (H - 0.3, -4), (H, 12), (L, 12)),
           'neck': B((0, 0), (H - 0.3, -16), (H, 20), (L, 20)), 'jaw': B((0, 0), (H, 10), (L, 10)), 'tailp': B((0, 0), (H, -8), (L, -8))}
    for leg in ('lf', 'rf'):
        out[leg + '_z'] = B((0, 0), (H - 0.3, -6), (H, 22), (L, 22))
        out[leg + '_y'] = B((0, 0), (H - 0.2, 8), (H, 4), (L, 4))
    for leg in ('lh', 'rh'):
        out[leg + '_z'] = B((0, 0), (H - 0.3, 4), (H, 20), (L, 20))
        out[leg + '_y'] = B((0, 0), (H - 0.1, 6), (H, 6), (L, 6))
    return out


def belly_slide(L=0.8):
    """The slide itself (a loop): flat on its belly, limbs swept back, the body wagging side to side as it skates, the tail steering."""
    w = lambda a: B((0, 0), (L * 0.25, a), (L * 0.5, 0), (L * 0.75, -a), (L, 0))
    beats = {'crouch': B((0, 18)), 'lean': B((0, 12)), 'neck': B((0, 20)), 'jaw': B((0, 10)), 'tailp': B((0, -8)),
             'bend': w(10), 'yaw': w(-8), 'tail': w(-24), 'twist': w(5)}
    for leg in ('lf', 'rf', 'lh', 'rh'):
        beats[leg + '_z'] = B((0, 22 if leg[1] == 'f' else 20))
        beats[leg + '_y'] = B((0, 4 if leg[1] == 'f' else 6))
    return br.act(N, L, beats, loop=True)


def attacks():
    a = {}
    # close: the mod's own bite and tail (zamtriosattack1-5) stay; these join them, built from the shared moves (a frog's idiom: heavy, slapping)
    mk(a, 'tail_whip', 1.8, 0.75, tail_whip(0.75, 1.8, 1))
    mk(a, 'hip_check', 1.6, 0.62, hip_check(0.62, 1.6, 1))
    mk(a, 'rear_crash', 2.2, 1.1, rear_crash(1.1, 2.2))
    a['g_hop_slam'] = a['rear_crash']   # the Hunt's Belly Drop (HuntBeasts.moves)
    HITS['g_hop_slam'] = HITS['rear_crash']
    a['hop_l'] = br.act(N, 1.0, hop(1.0, -1))
    a['hop_r'] = br.act(N, 1.0, hop(1.0, 1))
    a['hop_back'] = br.act(N, 1.1, hop(1.1, 0, back=True))
    HITS.update({'hop_l': 0.25, 'hop_r': 0.25, 'hop_back': 0.25})
    # signatures
    mk(a, 'ice_spike_line', 2.6, 1.3, glacier_line(1.3, 2.6))
    a['puff_burst'] = puff_up(3.6, 2.4)
    HITS['puff_burst'] = 2.4 / 3.6
    mk(a, 'slide_windup', 1.0, 0.6, belly_slide_windup(0.6, 1.0))
    a['belly_slide'] = belly_slide(0.8)
    return a


GROUPS = ['movement', 'idles', 'idles2', 'environment', 'reactions', 'hunt', 'hurt2', 'world2', 'theme_moves', 'attacks']   # theme_moves: the Hunt's (HuntBeasts.moves)


def _group(name):
    HITS.clear()
    return globals()[name](), dict(HITS)


def build(groups=GROUPS):
    """Every clip, the groups built in parallel (the 3D fore-leg solve is pure Python: one process takes minutes)."""
    from concurrent.futures import ProcessPoolExecutor
    clips = {}
    with ProcessPoolExecutor() as ex:
        for out, hits in ex.map(_group, groups):
            clips.update(out)
            HITS.update(hits)
    return clips   # the mod's own sleep, death, roar, leap and attacks are kept (write_originals), never replaced


GONE = ['g_hop_slam']
OLD = ['g_claw_l', 'g_claw_r', 'g_bite_low', 'g_headbutt', 'g_kick_l', 'g_kick_r', 'g_tail_l', 'g_tail_r', 'g_hip_l', 'g_hip_r', 'g_stomp',
       'g_rear_slam', 'g_spin', 'g_pounce', 'g_hop_l', 'g_hop_r', 'g_double_slam', 'g_tail_slam']   # the generic generated set, replaced by its own
REPLACED = ['idle', 'walk', 'run']   # only the stand and the gait (planted IK): the originals are kept beside as <name>_src
SRC_GEO = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'refs/rig_src/zamtriosremaster.geo.json')        # the model before tools/rerig.py
SRC_ANIM = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'refs/rig_src/zamtriosremaster.animation.json')   # the mod's own clips
RETARGET = ['head', 'body', 'leftarm', 'lefthand', 'rightarm', 'righthand', 'leftleg', 'leftfoot', 'rightleg', 'rightfoot', 'tail1', 'tail2']   # TODO: trim to the bones tools/rerig.py reparents or re-pivots   # reparented or re-pivoted
KEEP = ['leap', 'death', 'zamtriosroar', 'sleep', 'spawn', 'zamtriosattack1', 'zamtriosattack2', 'zamtriosattack3', 'zamtriosattack4', 'zamtriosattack5', 'zamtrioswildassault']   # the mod's own, kept

if __name__ == '__main__':
    groups = [a[8:] for a in sys.argv[1:] if a.startswith('--group=')]
    only = [a for a in sys.argv[1:] if not a.startswith('--')]
    clips = build(groups or GROUPS)
    if '--names' in sys.argv:
        print(' '.join(k for k in clips if k not in KEEP))   # the clips this generator owns
        sys.exit(0)
    if '--hits' in sys.argv:
        for k, v in sorted(HITS.items()):
            print('%-24s L=%.2f hit=%.3f' % (k, clips[k].length, v))
        sys.exit(0)
    br.check(N, clips, [n for n in ('walk', 'g_trot', 'g_gallop', 'run', 'g_prowl', 'g_circle_l', 'g_limp_heavy', 'g_limp_hind_r', 'g_strafe_l', 'charge_run') if n in clips])
    if '--check' in sys.argv:
        sys.exit(0)
    br.start_from_source(SRC_ANIM, ANIM, GONE + OLD)
    if only:
        clips = {k: v for k, v in clips.items() if k in only}
    n = br.write(ANIM, clips, keep_names=REPLACED, hidden=FX)
    k = br.write_originals(ANIM, SRC_ANIM, SRC_GEO, GEO, RETARGET, KEEP)
    print('wrote %d clips (+%d of the mod\'s own, retargeted) to %s' % (n, k, ANIM))
