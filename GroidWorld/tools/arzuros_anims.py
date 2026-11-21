#!/usr/bin/env python3
"""Arzuros's clips (M3H), on the shared rig library (tools/beastrig.py; docs/beasts/BEAST_PLAYBOOK.md; docs/beasts/ARZUROS.md).

THE BRIEF
  Body: the Snow Beast, a sabre-fanged cat of the ice. A long, low, white-furred body on four short, sprawled limbs (the fore limbs carry
  vertical ice fins on the forearm, like skates or blades), huge sabre fangs, a spined back and a heavy five-metre tail. ~19 blocks nose to
  tail tip at its drawn size (1.0), but only ~2 blocks tall: a creature that fights from a crouch.
  Character: *patient, savage, ice-cold*. It stalks low with its head level and only its tail tip alive, it sits like a cat, washes a paw,
  shakes the snow off in a spray; in a fight its shoulder blades ride up over its head as it creeps, its haunches wiggle before a spring,
  it hisses with its sabres bared and its fins flared.
  Weapons: the sabre fangs (stabbing, not biting: the head rears and drives down), the fore claws and the ice fins on its forearms (rakes,
  skate-blade slashes), the spined back (it rolls on the ground like a log), the heavy tail (sweeps), its whole low mass (slams, pounces).
  Tells: the head drawn up and back before a fang stab; a fore paw raised and held before a rake; the haunches wiggling before a spring; it
  drops flat and tucks its limbs before the roll; the fins flaring out before a blade sweep; it rears and shudders before the quake.
  Signature (its ultras): Whiteout Pounce (it vanishes in a spring, is glimpsed twice mid-air, and crashes down with a ring of ice), Glacier
  Roll (three barrel-rolls across the arena, the spines raking), Pin and Maul (it pins its prey with both paws and rakes with its hind
  claws like a cat, then stabs), Permafrost Quake (it rears, hammers both fore paws and a ring of ice walks out).
  Zones: the head (fangs) weak, the forearm fins armoured (they break), the tail weak.

  python tools/arzuros_anims.py [--check | --hits | --write | --group=attacks ...]
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B, ease_keys  # noqa: E402

P = ''   # M3H clips are bare names (the generated ones g_...)
GEO = os.path.join(br.RES, 'geo/m3h/arzurosremaster.geo.json')
ANIM = os.path.join(br.RES, 'animations/m3h/arzurosremaster.animation.json')
LEGS = [br.Leg('lh', ['leftleg', 'lowerleftleg', 'leftfoot'], 'l', 'hind', 'ik', 'rest'),
        br.Leg('rh', ['rightleg', 'lowerrightleg', 'rightfoot'], 'r', 'hind', 'ik', 'rest'),
        br.Leg('lf', ['leftarm', 'lowerleftarm', 'lefthand'], 'l', 'fore', 'ik', 'back'),
        br.Leg('rf', ['rightarm', 'lowerrightarm', 'righthand'], 'r', 'fore', 'ik', 'back')]
N = br.Beast(GEO, 1.0, LEGS, 'body', 'chest', ['neck', 'neck2'], 'head', 'jaw', [], pelvis='pelvis')
SWAP = {'lh': 'rh', 'lf': 'rf'}
FX = ['specialfx1', 'specialfx2', 'specialfx3', 'specialfx4', 'specialfx5']   # the source's ground patch, claw slashes and falling shards

WALK = 1.8   # 0.269: a bear ambles (owner: a bear runs slower)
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


SPINE_K = {'crouch': 0.5, 'arch': 0.3, 'bend': 0.3, 'curl': 0.3, 'twist': 0.4, 'rear': 0.75}   # a short, stocky body: the cat's spine ranges fold it in two and open the chest/waist seam


_ACT = br.act


def _scaled(beats):
    return {k: (B(*[(t, v * SPINE_K[k]) for t, v in beats[k]]) if k in SPINE_K and isinstance(beats[k], (list, tuple)) else beats[k]) for k in beats}


def _act_scaled(beast, length, beats, loop=False, extra=None):
    return _ACT(beast, length, _scaled(beats), loop=loop, extra=extra)


br.act = _act_scaled   # EVERY clip of this beast (reactions, hunt acts, world) goes through the spine scale, not only the attacks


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
    pass


def flare(L_beats, k=1.0):
    return {}


def flare1(L_beats, side, k=1.0):
    return {}


# ------------------------------------------------------------------------------------------------------------------------ movement

def movement():
    m = {}
    m['walk'] = br.gait(N, 1.5, WALK, 0.68, 7, WALK_SEQ, drop=3, bob=1.0, roll=3, head_low=4, tail_amp=4, tail_lift=2, spine=5)
    m['g_prowl'] = br.gait(N, 2.4, WALK * 0.55, 0.76, 5, WALK_SEQ, drop=3, bob=0.5, roll=2, head_low=10, tail_amp=2, tail_lift=-3, spine=5)   # the stalk
    m['g_trot'] = br.gait(N, 0.78, WALK * 1.8, 0.5, 9, TROT_SEQ, drop=4, lean=2, bob=1.4, roll=3, head_low=6, tail_amp=3, spine=3)
    m['g_gallop'] = br.gait(N, 0.56, WALK * 2.9, 0.36, 12, GALLOP_SEQ, drop=4, lean=4, bob=2.4, roll=2, head_low=8, tail_amp=2, tail_lift=0, flex=6, spine=2)
    m['run'] = br.gait(N, 0.55, 6.5, 0.33, 12, GALLOP_SEQ, drop=3, lean=4, bob=2.0, roll=2.5, head_low=8, tail_amp=1.5, flex=4)   # a bear's lumbering lope, not a cat's bound
    m['sprint'] = m['run']
    m['g_back'] = br.gait(N, 1.8, WALK * 0.7, 0.68, 6, WALK_SEQ, back=True, drop=6, lean=-2, head_low=6, tail_amp=4, tail_lift=3)
    for name, d in (('g_strafe_l', -1), ('g_strafe_r', 1)):   # a cat's side-step: low, the head turned in on its prey
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -16 * d)
            c.add('neck2', 'rotation', t, 1, -10 * d)
        m[name] = br.gait(N, 1.5, 0.4, 0.64, 7, TROT_SEQ, drop=2, bob=1.2, roll=4, head_low=8, tail_amp=6, tail_lift=2, extra=ex)
    for name, d in (('g_turn_l', -1), ('g_turn_r', 1)):
        def ex(c, t, p, d=d):
            c.add('chest', 'rotation', t, 1, 10 * d)
            c.add('neck', 'rotation', t, 1, 16 * d)
            c.add('neck2', 'rotation', t, 1, 10 * d)
        m[name] = br.gait(N, 1.4, 0.5, 0.62, 6, TROT_SEQ, drop=3, bob=0.8, roll=2, tail_amp=6, extra=ex)
    for name, d in (('g_circle_l', -1), ('g_circle_r', 1)):   # circling its prey: shoulders up, head low and turned in
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -22 * d)
            c.add('neck2', 'rotation', t, 1, -12 * d)
        m[name] = br.gait(N, 1.6, WALK * 0.8, 0.66, 6, WALK_SEQ, drop=3, bob=0.9, roll=3, head_low=12, tail_amp=6, tail_lift=3, extra=ex)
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
    c.add('jaw', 'rotation', t, 0, 2 + 2 * max(0, br_))


def idle_look(c, t, p):
    yaw = ease_keys([(0, 0), (0.6, 40), (2.0, 40), (2.5, 0), (4.6, 0), (5.2, -42), (6.6, -42), (7.2, 0)], t)
    br.stand(N, c, t, crouch=ease_keys([(0, 3), (2.4, 3), (2.8, 0), (4.6, 0), (5, 3)], t), bend=0.45 * yaw, arch=2)
    pitch = ease_keys([(0, 0), (0.6, 4), (2.2, 2), (2.8, 34), (4.4, 34), (5.2, 0), (6.6, -16), (7.2, 0)], t)   # the snow falling, then its own paws
    br.look(N, c, t, yaw, pitch, roll=-yaw * 0.2)
    br.tail_sway(N, c, t, 4, lift=2)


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
    for k, (b, lag) in enumerate((('head', 0), ('neck2', 0.04), ('neck', 0.08), ('chest', 0.14), ('body', 0.2), ('lowerbody', 0.26),
                                  ('tail', 0.32), ('tail_b', 0.37), ('tail2', 0.42), ('tail2_b', 0.47))):
        env = ease_keys([(0, 0), (0.7 + lag, 0), (0.9 + lag, 1), (2.0 + lag, 1), (2.4 + lag, 0)], t)
        c.add(b, 'rotation', t, 2, (18 if k < 3 else 10 if k < 6 else 16) * math.sin(2 * math.pi * 4.2 * (t - lag)) * env)
        c.add(b, 'rotation', t, 1, (6 if k < 6 else 12) * math.sin(2 * math.pi * 4.2 * (t - lag) + 1.2) * env)
    env = ease_keys([(0, 0), (0.7, 0), (0.9, 1), (2.0, 1), (2.4, 0)], t)
    br.look(N, c, t, 0, -6)
    c.add('jaw', 'rotation', t, 0, 8 * env)


def idle_breathe(c, t, p):      # fight: crouched, panting steam, head low, the jaw open on each breath, fins half out
    br_ = br.stand(N, c, t, crouch=9, breathe=2, rate=2, lean=4, arch=12)
    br.look(N, c, t, 4 * math.sin(2 * math.pi * 0.3 * t), -14 + 2 * br_)
    c.add('jaw', 'rotation', t, 0, 14 + 6 * max(0, -br_))
    br.tail_sway(N, c, t, 3, rate=0.5, lift=6)


def idle_scrape(c, t, p):       # fight: head low, it rakes the ground back with a fore paw, twice, claws dragging (the pounce's own tell)
    lift = ease_keys([(0, 0), (0.4, 0), (0.6, 1), (1.0, 1), (1.3, 0), (1.6, 0), (1.8, 1), (2.2, 1), (2.5, 0)], t)
    drag = ease_keys([(0, 0), (0.6, -14), (1.0, -14), (1.3, 10), (1.8, -14), (2.2, -14), (2.5, 10), (3.0, 0)], t)
    br.stand(N, c, t, crouch=8, shift=-0.6 * lift, lean=5, arch=10, bend=8 * lift, feet={'rf': (14 * lift, drag, 2 * lift)})
    br.look(N, c, t, 8 * lift, -18, roll=-6 * lift)
    c.add('jaw', 'rotation', t, 0, 14 + 8 * lift)
    br.tail_sway(N, c, t, 5, rate=0.5, lift=6)


def idle_lash(c, t, p):         # fight: the tail lashing in big travelling waves, the spine answering
    br.stand(N, c, t, crouch=7, breathe=1.5, rate=1.6, bend=-10 * math.sin(2 * math.pi * 0.9 * t), arch=6)
    for i, b in enumerate(N.tail):
        c.add(b, 'rotation', t, 1, 10 * (1 + 0.35 * i) * math.sin(2 * math.pi * 0.9 * t - i * 0.55))
        c.add(b, 'rotation', t, 0, 8 if i == 0 else 3)
    c.add('chest', 'rotation', t, 1, -5 * math.sin(2 * math.pi * 0.9 * t))
    br.look(N, c, t, 5 * math.sin(2 * math.pi * 0.9 * t), -8)
    c.add('jaw', 'rotation', t, 0, 6)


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

    def listen(c, t, p):    # a far sound in the snow: it freezes, head cocked one way then the other
        s = ease_keys([(0, 0), (0.3, 1), (3.0, 1), (3.6, 0)], t)
        br.stand(N, c, t, crouch=-0.5 * s, breathe=0.3, arch=-4 * s)
        br.look(N, c, t, ease_keys([(0, 0), (0.3, 26), (1.5, 26), (1.8, -24), (3.0, -24), (3.6, 0)], t), 8 * s, roll=18 * s)
        br.tail_sway(N, c, t, 2, lift=4)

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

    def hiss(c, t, p):      # fight: head thrust out low, the sabres bared, a rattling hiss
        h = ease_keys([(0, 0), (0.4, 1), (2.4, 1), (2.9, 0)], t)
        br.stand(N, c, t, crouch=8 * h, lean=6 * h, arch=18 * h, bend=10 * h)
        c.add('jaw', 'rotation', t, 0, 50 * h + 4 * math.sin(2 * math.pi * 9 * t) * h)
        br.look(N, c, t, 0, -16 * h)
        br.tail_sway(N, c, t, 3, rate=0.8, lift=12 * h)

    def wiggle(c, t, p):    # fight: the cat's pre-spring haunch wiggle, the tail tip twitching, the fore paws kneading
        br_ = br.stand(N, c, t, crouch=11, breathe=2, rate=2, lean=5, arch=8)
        wig = math.sin(2 * math.pi * 2.4 * t) * ease_keys([(0, 0), (0.8, 0), (1.1, 1), (2.6, 1), (2.9, 0)], t)
        c.add('lowerbody', 'rotation', t, 1, 12 * wig)
        c.add('lowerbody', 'rotation', t, 2, 6 * wig)
        br.look(N, c, t, 0, -12 + 2 * br_)
        br.tail_sway(N, c, t, 3, rate=0.6, lift=2)
        c.add('jaw', 'rotation', t, 0, 6 + 4 * max(0, -br_))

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
            'tail': B(*[(t, 40 * v) for t, v in up]), 'tailp': B(*[(t, -6 * v) for t, v in up]),
            'b:tail2_b:y': B(*[(i * L / 12, 12 if i % 2 else -4) for i in range(13)])}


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
            'tail': B((0, 0), (0.12, -20 * lat + (14 if side == 'rear' else 0)), (L, 0)), 'tailp': B((0, 0), (0.12, 12), (L - 0.1, 0))} | flare([(0, 0), (0.1, 30), (L - 0.1, 0)])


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
                                        'tail': B((0, 0), (0.3, 18), (0.6, -18), (0.9, 10), (1.2, 0)), 'tailp': B((0, 0), (0.2, 20), (1.9, 0)),
                                        'hroll': B((0, 0), (1.2, 0), (1.32, 16), (1.44, -16), (1.56, 0))})
    sway = [(0.15 + k * 0.32, (14 if k % 2 == 0 else -14)) for k in range(7)]
    r['g_stagger'] = br.act(N, 2.6, {'roll': B((0, 0), *sway, (2.45, 0)), 'shift': B((0, 0), *[(t, v / 14 * 0.8) for t, v in sway], (2.45, 0)),
                                     'neck': B((0, 0), (0.2, 28), (2.3, 24), (2.5, 0)), 'jaw': B((0, 0), (0.2, 24), (2.4, 0)),
                                     'yaw': B((0, 0), *[(t + 0.1, -v) for t, v in sway], (2.5, 0)), 'crouch': B((0, 0), (0.2, 6), (2.4, 0)),
                                     'bend': B((0, 0), *[(t + 0.05, v * 0.8) for t, v in sway], (2.5, 0)),
                                     'tail': B((0, 0), *[(t + 0.2, v) for t, v in sway], (2.6, 0))})
    fall = 0.55
    sr, sx, sy = SIDE['rootroll'], SIDE['rootx'], SIDE['rooty']
    r['g_knockdown'] = br.act(N, 1.4, {'crouch': B((0, 0), (0.25, 6), (fall, 3)),
                                       'rootroll': B((0, 0), (0.25, 10), (fall, sr + 6), (fall + 0.15, sr - 3), (fall + 0.3, sr)),
                                       'rootx': B((0, 0), (fall, sx)), 'rooty': B((0, 0), (fall, sy)),
                                       'neck': B((0, 0), (0.2, -20), (fall, 10), (fall + 0.12, -14), (fall + 0.3, 6)), 'jaw': B((0, 0), (0.2, 50), (fall + 0.1, 20)),
                                       'tail': B((0, 0), (fall, -20), (fall + 0.2, 10), (1.4, 4)), 'lh_j0': B((0, 0), (fall, -30)), 'rh_j0': B((0, 0), (fall, -45))})
    kick = lambda ph, L: [(i * L / 6, (-50 if (i + ph) % 2 == 0 else -15)) for i in range(7)]
    r['g_down_struggle'] = br.act(N, 2.4, {'crouch': B((0, 3)), 'rootroll': B((0, sr)), 'rootx': B((0, sx)),
                                           'rooty': B((0, sy), (0.6, sy + 1.5), (1.2, sy), (1.8, sy + 1.5), (2.4, sy)),
                                           'neck': B((0, 4), (0.7, -18), (1.2, 2), (1.9, -10), (2.4, 4)), 'jaw': B((0, 20), (0.7, 44), (1.2, 16), (2.4, 20)),
                                           'tail': B((0, 4), (0.6, 22), (1.2, -10), (1.8, 18), (2.4, 4)),
                                           'lh_j0': B(*kick(0, 2.4)), 'rh_j0': B(*kick(1, 2.4)), 'b:leftarm:x': B(*kick(1, 2.4)),
                                           'b:rightarm:x': B(*kick(0, 2.4))}, loop=True)
    up = 1.1
    r['g_get_up'] = br.act(N, 2.0, {'rootroll': B((0, sr), (0.4, sr + 4), (up, 0)), 'rootx': B((0, sx), (up, 0)),
                                     'rooty': B((0, sy), (up * 0.6, sy + 6), (up, 0)), 'crouch': B((0, 3), (up, 10), (up + 0.3, 2), (1.85, 0)),
                                     'neck': B((0, 4), (0.4, -24), (up, 20), (up + 0.25, -6), (1.85, 0)),
                                     'hroll': B((0, 0), (up + 0.2, 0), (up + 0.32, 14), (up + 0.44, -14), (up + 0.56, 0)), 'tail': B((0, 4), (up, -10), (2.0, 0))})
    df = 1.3
    r['g_death'] = br.act(N, 3.4, {'crouch': B((0, 0), (0.6, 3), (df, 8)), 'neck': B((0, 0), (0.3, -30), (0.8, -24), (df, 16), (df + 0.15, -6), (df + 0.35, 10), (3.4, 16)),
                                   'jaw': B((0, 0), (0.3, 60), (0.9, 40), (df, 20), (2.8, 26), (3.0, 12), (3.4, 18)), 'lean': B((0, 0), (0.3, -10), (df, 12)),
                                   'rootroll': B((0, 0), (df - 0.3, 14), (df, sr + 6), (df + 0.15, sr - 3), (df + 0.3, sr)),
                                   'rootx': B((0, 0), (df - 0.3, -8), (df, sx)), 'rooty': B((0, 0), (df, sy)),
                                   'tail': B((0, 0), (df, -16), (df + 0.25, 8), (3.4, 4)), 'chest': B((0, 0), (2.5, 0), (2.8, -5), (3.1, 1), (3.4, 0)),
                                   'lh_j0': B((0, 0), (df, -30)), 'rh_j0': B((0, 0), (df + 0.1, -40))})
    r['death'] = r['g_death']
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
            'tail': B((0, 0), *[(H + k * 0.4, (14 if k % 2 == 0 else -14)) for k in range(int((end - H) / 0.4))], (end + 0.2, 0)),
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
                                        'yaw': B((0, 0), (1.0, 0), (1.5, 34)), 'twist': B((0, 0), (1.0, 0), (1.5, 20)), 'tail': B((0, 0), (1.0, 0), (1.6, -22)),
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
    return {'crouch': 18, 'lean': 3, 'neck': 30, 'yaw': -34, 'bend': -22, 'curl': -6, 'tail': 62, 'tailp': -10, 'jaw': 1, 'lf_z': -8, 'rf_z': -10}


def sleep_clip():
    L = 12.0
    pose = sleep_pose()
    beats = {k: B((0, v), (L, v)) for k, v in pose.items()}
    beats['b:chest:x'] = B(*[(i * L / 6, 2.0 if i % 2 else -1.0) for i in range(7)])
    beats['b:body:x'] = B(*[(i * L / 6 + 0.3, 1.2 if i % 2 else -0.6) for i in range(7)])
    beats['b:tail2_b:y'] = B((0, 0), (3, 14), (6, 0), (9, 14), (L, 0))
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
                                'tail': B((0, 0), (0.2, 20 * side), (1.0, -10 * side), (2.0, 0))} | flare1([(0, 0), (0.1, 60), (0.9, 40), (2.0, 0)], side))
    h['g_break_tail_tip'] = br.act(N, 2.6, {   # the tail tip lost: it spins after the stump, snapping, then a furious roar
        'rootyaw': B((0, 0), (0.2, 0), (0.9, 200), (1.5, 360), (2.4, 360)),
        'yaw': B((0, 0), (0.2, 60), (1.4, 60), (1.8, 0)), 'bend': B((0, 0), (0.2, 26), (1.4, 26), (1.8, 0)),
        'neck': B((0, 0), (0.2, 20), (1.4, 20), (1.8, -26), (2.3, -22), (2.6, 0)),
        'jaw': B((0, 0), (0.4, 50), (0.6, 0), (0.9, 50), (1.1, 0), (1.8, 60), (2.3, 56), (2.6, 0)), 'tail': B((0, 0), (0.2, -40), (1.4, -40), (2.0, 0)),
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
        'tail': B((0, 0), (1.0, 14), (2.5, -14), (4.0, 10), (4.4, 0)), 'hipz': B((0, 0), *sum([[(1.35 + i * 0.9, 6), (1.6 + i * 0.9, 0)] for i in range(3)], []))})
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


# ------------------------------------------------------------------------------------------------------------------------ attacks
# Written with pp(): pose to pose (0.259). A move is a list of (time, {control: value}) poses; every control is held at 0 before its first pose and
# returns to 0 by the end; between poses it eases (smooth) unless the pose says snap=True (the move arrives in 0.05 s: the blow). This is the
# Wild Assault timing (hold, then snap) written in 6-10 lines a move instead of 40; the follow-through still comes from the rig's chain lag.

def bound_cycle(t0, t1, period=0.34, lead='f'):
    """Paws bounding in place over [t0, t1] (a run inside a move): fore pair then hind pair reach and push."""
    out = {}
    n = int((t1 - t0) / period) + 1
    for leg in ('lf', 'rf', 'lh', 'rh'):
        ph = 0.0 if leg[1] == 'f' else period * 0.5
        out[leg + '_y'] = [(t0 + ph + k * period, 0) for k in range(n)] + [(t0 + ph + k * period + period * 0.35, 12 if leg[1] == 'f' else 14) for k in range(n)]
        out[leg + '_z'] = [(t0 + ph + k * period, 10 if leg[1] == 'f' else -8) for k in range(n)] + [(t0 + ph + k * period + period * 0.5, -14 if leg[1] == 'f' else 12) for k in range(n)]
    return {k: sorted({t: x for t, x in v if t0 <= t <= t1}.items()) for k, v in out.items()}


def pp(L, *poses, tail=0.2):
    ctl = {}
    for p in poses:
        t, d = p[0], p[1]
        snap_ = len(p) > 2 and p[2]
        for k, v in d.items():
            ctl.setdefault(k, []).append((t, v, snap_))
    out = {}
    for k, pts in ctl.items():
        beats = [(0, 0)]
        for t, v, sn in pts:
            if sn:
                prev = beats[-1][1]
                beats.append((max(beats[-1][0] + 0.01, t - 0.05), prev))
            beats.append((t, v))
        if beats[-1][0] < L - tail:
            beats.append((L - tail, 0))
        beats.append((L, 0))
        out[k] = B(*sorted({t: v for t, v in beats}.items()))
    return out


def arm(side, t0, t1, up=46, z=-38, x=0, hold=0.0, back=0.45, L=None):
    """A fore paw raised by t0 and brought through by t1 (side 'r'/'l'): {leg_y, leg_z, leg_x}."""
    leg = side + 'f'
    s = 1 if side == 'r' else -1
    end = t1 + back
    return {leg + '_y': B((0, 0), (t0, up), (t0 + hold, up), (t1 - 0.04, up * 0.7), (t1, 2), (end, 0)),
            leg + '_z': B((0, 0), (t0, 10), (t0 + hold, 10), (t1, z), (end - 0.1, z * 0.5), (end + 0.25, 0)),
            leg + '_x': B((0, 0), (t0, 12 * s + x), (t0 + hold, 12 * s + x), (t1, -16 * s), (end, 0))}


def claw_swipe(H, L, side='r'):
    """Claw Swipe (front): it rears a little, the near paw drawn back and up past its ear (the tell), the weight shifting to the other side; then
    the paw hauls down across in one overhand blow, the body twisting through, the head following, the claws left in the ground a moment."""
    s = 1 if side == 'r' else -1
    a = H - 0.3
    out = pp(L, (a, {'rear': 10, 'crouch': 4, 'lean': -8, 'arch': -10, 'twist': 14 * s, 'bend': 8 * s, 'yaw': 16 * s, 'neck': -30, 'shift': -0.6 * s, 'jaw': 24, 'hipz': 5}),
             (H - 0.06, {'rear': 12, 'twist': 18 * s, 'neck': -18, 'jaw': 34, 'lean': -10}),
             (H, {'rear': 4, 'crouch': 12, 'lean': 12, 'arch': 14, 'twist': -22 * s, 'bend': -12 * s, 'yaw': -14 * s, 'neck': 44, 'head': 10, 'jaw': 56, 'shift': 0.7 * s, 'hipz': -8}, True),
             (H + 0.35, {'rear': 0, 'crouch': 14, 'lean': 10, 'twist': -16 * s, 'neck': 20, 'jaw': 20}),
             (H + 0.7, {'crouch': 4, 'lean': 0, 'twist': 4 * s, 'neck': -6, 'yaw': 6 * s, 'jaw': 30}),
             (L - 0.2, {}))
    out |= arm(side, a, H, up=48, z=-40, hold=0.3, L=L)
    out |= step('lf' if side == 'r' else 'rf', a + 0.1, up=34, dz=14, dur=0.2, back=H - 0.05) | step('lf' if side == 'r' else 'rf', H + 0.05, up=40, dz=-34, dur=0.24, back=H + 0.6)
    out |= merge(step('lh' if side == 'r' else 'rh', H, up=8, dz=-8, dur=0.2, back=H + 0.4), step('rh' if side == 'r' else 'lh', a, up=6, dz=6, dur=0.2, back=H - 0.1))
    return out


def double_claw(H, L):
    """Rend Pair (front): left then right, the paws chopping in turn like a man chopping wood; the body twists into each and the head snaps after."""
    b2 = H + 0.3
    out = pp(L, (H - 0.3, {'rear': 8, 'crouch': 6, 'lean': -6, 'twist': -14, 'yaw': -14, 'neck': -12, 'jaw': 30, 'arch': -8}),
             (H, {'rear': 2, 'crouch': 12, 'lean': 10, 'twist': 20, 'yaw': 16, 'neck': 24, 'jaw': 50, 'arch': 10, 'bend': 8}, True),
             (b2 - 0.22, {'rear': 8, 'twist': 14, 'neck': -30, 'jaw': 30, 'arch': -8}),
             (b2, {'rear': 2, 'crouch': 14, 'lean': 12, 'twist': -22, 'yaw': -16, 'neck': 28, 'jaw': 54, 'arch': 12, 'bend': -10}, True),
             (b2 + 0.4, {'crouch': 8, 'twist': -6, 'neck': 10, 'jaw': 24}), (L - 0.2, {}))
    out |= arm('l', H - 0.45, H, up=48, z=-40, back=0.2) | arm('r', b2 - 0.5, b2, up=48, z=-40, back=0.45)
    return out


def maul_bite(H, L):
    """Maul (front, low): the head drops to the ground and cocks, the jaws spread, then it drives in over its fore paws and clamps, shaking its
    head from side to side with the prey in its teeth (hroll and yaw), the shoulders rolling with it; then it lets go and rears the head."""
    a = H - 0.4
    out = pp(L, (a, {'crouch': 12, 'lean': -4, 'neck': -12, 'head': 14, 'jaw': 70, 'arch': 8, 'yaw': -10, 'hipz': 6}),
             (H, {'crouch': 16, 'lean': 16, 'neck': 54, 'head': 18, 'jaw': 4, 'arch': 14, 'rootz': -16, 'hipz': -10}, True),
             (H + 0.14, {'hroll': 24, 'yaw': 22, 'twist': 10, 'bend': 8}), (H + 0.3, {'hroll': -24, 'yaw': -22, 'twist': -10, 'bend': -8}),
             (H + 0.46, {'hroll': 20, 'yaw': 18, 'twist': 8}), (H + 0.6, {'hroll': 0, 'yaw': 0, 'twist': 0, 'bend': 0, 'jaw': 6}),
             (H + 0.8, {'neck': -12, 'head': -6, 'jaw': 56, 'crouch': 4, 'lean': 0, 'rootz': -6}), (L - 0.2, {}))
    out |= step('lf', H, up=34, dz=-30, dur=0.22, back=H + 0.7) | step('rf', H + 0.05, up=30, dz=-26, dur=0.22, back=H + 0.7)
    return out


def hip_check(H, L):
    """Hip Check (flanks, under it): it swings its rear round into whoever stands beside it, the hind legs sidestepping, the weight dropping
    onto the check; the head turns to watch, the near paw planted."""
    a = H - 0.45
    out = pp(L, (a, {'crouch': 6, 'bend': -18, 'curl': -10, 'twist': -10, 'yaw': 24, 'neck': -26, 'hipz': -6, 'arch': -6}),
             (H, {'crouch': 14, 'bend': 28, 'curl': 14, 'twist': 14, 'yaw': 30, 'neck': 34, 'hipz': 10, 'rootyaw': 18, 'rootroll': 3, 'arch': 10}, True),
             (H + 0.4, {'bend': 10, 'curl': 4, 'rootyaw': 8, 'crouch': 8}), (L - 0.2, {}))
    out |= step('lh', a, up=16, dz=-6, dur=0.2, back=H + 0.2) | step('rh', H - 0.1, up=18, dz=-10, dur=0.2, back=H + 0.5)
    out |= step('lf', a, up=36, dz=20, dur=0.22, back=H + 0.1) | step('rf', H - 0.05, up=40, dz=-34, dur=0.22, back=H + 0.25)
    return out


def back_kick(H, L):
    """Back Kick (behind): it drops its head between its fore paws and throws both hind legs back together, rump high (a mule's kick), the
    spine arching over, the paws leaving the ground; it lands on all four and shakes."""
    a = H - 0.42
    out = pp(L, (a, {'crouch': 8, 'lean': 8, 'arch': -6, 'neck': 20, 'yaw': 12, 'rootpitch': -4}),
             (H - 0.08, {'crouch': 6, 'lean': 16, 'arch': 20, 'neck': 36, 'head': 10, 'rootpitch': 10, 'rooty': 5, 'rootz': -4}),
             (H, {'lean': 24, 'arch': 26, 'neck': 40, 'rootpitch': 16, 'rooty': 9, 'jaw': 50}, True),
             (H + 0.3, {'lean': 10, 'arch': 8, 'rootpitch': 4, 'rooty': 1, 'neck': 22}), (H + 0.45, {'hroll': 10, 'jaw': 30, 'crouch': 14}), (L - 0.2, {}))
    for leg in ('lf', 'rf'):
        out[leg + '_y'] = B((0, 0), (a, 0), (H - 0.1, 30), (H + 0.1, 20), (H + 0.5, 0))
        out[leg + '_z'] = B((0, 0), (a, 0), (H - 0.1, 14), (H + 0.2, -22), (H + 0.5, 0))
    for leg, ph in (('lh', 0.0), ('rh', 0.03)):
        out |= {leg + '_y': B((0, 0), (a, 0), (H - 0.06, 26), (H + 0.1, 22), (H + 0.4, 0)), leg + '_z': B((0, 0), (a, 0), (H - 0.1, -10), (H + ph, 44), (H + 0.35, 26), (H + 0.6, 0)),
                leg + '_r': B((0, 0), (H - 0.1, -30), (H + ph, 40), (H + 0.5, 0))}
    return out


def spin_swat(H, L):
    """Spin Swat (flanks and behind): it turns on its heels in a full circle, one fore paw flung out at arm's length and the head lowered, the
    blow landing when the paw comes round to the front; the hind paws pivot, the fore paws skip round."""
    s0, s1 = H - 0.25, H + 0.3
    out = pp(L, (H - 0.5, {'crouch': 10, 'twist': -22, 'yaw': -22, 'bend': -14, 'neck': -30, 'jaw': 24, 'arch': -6}),
             (H - 0.05, {'crouch': 14, 'twist': 16, 'yaw': 20, 'bend': 18, 'neck': 36, 'jaw': 56, 'arch': 10}, True),
             (H + 0.3, {'crouch': 10, 'twist': 8, 'bend': 6}), (L - 0.2, {}))
    out['rootyaw'] = B((0, 0), (H - 0.5, 20), (s0, 40), (s1, 360), (s1 + 0.3, 360))
    out |= arm('r', H - 0.5, H - 0.05, up=48, z=-14, x=44, back=0.3)
    return out


def stomp(H, L):
    """Stomp (under it): rears onto its hind legs, both paws clasped high, and drops them together on whatever is under its chest; the ground
    shudders and the weight rocks back down onto its fore paws."""
    a = H - 0.6
    out = pp(L, (a, {'rear': 46, 'crouch': 10, 'lean': -22, 'arch': -24, 'neck': -34, 'head': -8, 'jaw': 50, 'hipz': 8, 'rootz': 4}),
             (H - 0.1, {'rear': 54, 'lean': -26, 'arch': -28, 'neck': -22, 'jaw': 60}),
             (H, {'rear': 4, 'crouch': 18, 'lean': 16, 'arch': 20, 'neck': 30, 'head': 10, 'jaw': 30, 'rootz': -10}, True),
             (H + 0.5, {'rear': 0, 'crouch': 12, 'lean': 6, 'neck': 10}), (L - 0.2, {}))
    out |= {'lf_y': B((0, 0), (a, 52), (H - 0.1, 58), (H, 0), (H + 0.4, 0)), 'rf_y': B((0, 0), (a, 52), (H - 0.1, 58), (H, 0), (H + 0.4, 0)),
            'lf_z': B((0, 0), (a, 30), (H - 0.1, 34), (H, -46), (H + 0.5, -26), (L - 0.2, 0)), 'rf_z': B((0, 0), (a, 30), (H - 0.1, 34), (H, -46), (H + 0.5, -26), (L - 0.2, 0))}
    return out


def rush_windup(H, L):
    """Bruiser Rush (far): it paws the ground twice with its head down, lowers its shoulders into the charge and bursts off (the run clip takes over)."""
    return pp(L, (0.2, {'crouch': 10, 'neck': -24, 'head': 8, 'lean': -4, 'jaw': 30, 'arch': 10, 'bend': 10}), (0.42, {'crouch': 12, 'neck': 30, 'lean': -2, 'arch': -10, 'bend': -10}),
              (H, {'crouch': 18, 'lean': 14, 'neck': 36, 'head': 12, 'rootz': -10, 'jaw': 10}, True)) | merge(step('rf', 0.18, up=24, dz=-6, dur=0.14, back=0.28), step('lf', 0.4, up=24, dz=-6, dur=0.14, back=0.5))


def rush_run():
    """The charge's run loop: the bound of the run clip with the head low, horns... a bear's brow down, the jaws shut, the shoulders high."""
    r = dict(N.__dict__) if False else None
    return br.act(N, 0.6, {'crouch': B((0, 5), (0.6, 5)), 'lean': B((0, 8), (0.6, 8)), 'neck': B((0, 40), (0.6, 40)), 'head': B((0, 12), (0.6, 12)), **bound_cycle(0, 0.6, 0.3)}, loop=True)


def leap_slam(H, L, land=1.4):
    """Leap Slam (far): it crouches, springs, the arms flung forward and up, and crashes down fore paws first on the spot it picked, the body
    following over them; the paws leave the ground in the push and tuck in the air."""
    a = H - 0.5
    out = pp(L, (a, {'crouch': 20, 'lean': -10, 'neck': 30, 'jaw': 30, 'arch': 8, 'hipz': 10}),
             (H - 0.12, {'crouch': 22, 'lean': -14, 'rear': 4}),
             (H, {'crouch': 0, 'lean': 18, 'rear': 18, 'neck': -26, 'head': -10, 'jaw': 70, 'arch': -20, 'rooty': 14, 'rootz': -44, 'rootpitch': -8}, True),
             (H + 0.3, {'rooty': 18, 'rootz': -76, 'lean': 8, 'rear': 10, 'rootpitch': -4}),
             (H + land - 0.2, {'rooty': 6, 'rootz': -92, 'lean': 20, 'rear': 4, 'neck': 20, 'jaw': 50, 'rootpitch': 8}),
             (H + land, {'crouch': 26, 'lean': 18, 'rootz': -92, 'rooty': 0, 'neck': 36, 'rootpitch': 0}, True),
             (H + land + 0.55, {'crouch': 10, 'rootz': -92, 'neck': 8}), (L - 0.2, {'rootz': -92}))
    out['rootz'] = B(*[(t, v) for t, v in out['rootz']][:-1], (L, -92))
    for leg in ('lf', 'rf'):   # the fore paws reach for the landing; the rig plants and tucks the rest
        out[leg + '_z'] = B((0, 0), (H, 0), (H + 0.3, -30), (H + land, -40), (L - 0.2, -10), (L, 0))
    return out


def rock_heave(H, L):
    """Rock Heave (far): it hooks both paws under the ground, tearing up a boulder of it, rears with it over its head and hurls it at its prey."""
    a = H - 0.9
    out = pp(L, (a, {'crouch': 16, 'lean': 6, 'neck': 36, 'arch': 8, 'jaw': 24}),
             (H - 0.5, {'rear': 18, 'crouch': 4, 'lean': -16, 'arch': -22, 'neck': -10, 'jaw': 56}),
             (H - 0.1, {'rear': 26, 'lean': -26, 'arch': -28, 'neck': -16, 'jaw': 70}),
             (H, {'rear': 10, 'crouch': 10, 'lean': 20, 'arch': 16, 'neck': 28, 'jaw': 24, 'rootz': -8}, True),
             (H + 0.5, {'rear': 0, 'crouch': 6, 'lean': 4}), (L - 0.2, {}))
    for leg in ('lf', 'rf'):
        out[leg + '_y'] = B((0, 0), (a, -4), (H - 0.5, 36), (H - 0.3, 44), (H - 0.1, 54), (H - 0.05, 40), (H, 20), (H + 0.5, 0))
        out[leg + '_x'] = B((0, 0), *[(a + 0.1 * k, (8 if k % 2 else -8) * (1 if leg == 'rf' else -1)) for k in range(1, int((H - a) / 0.1))], (H, 0), (L, 0))
        out[leg + '_z'] = B((0, 0), (a, -14), (H - 0.5, 4), (H - 0.3, -8), (H - 0.1, 14), (H, -30), (H + 0.5, 0))
    return out


def hop(L, d, back=False):
    """A hop sideways (d -1 left, 1 right) or back: crouch, spring off the hind legs, land spread; the fore paws trail."""
    H = 0.3
    out = pp(L, (H - 0.2, {'crouch': 12, 'lean': -4, 'neck': -22, 'yaw': 8 * d, 'bend': -18 * d, 'jaw': 20, 'arch': 12}),
             (H, {'crouch': 0, 'lean': 4, 'rooty': 7, 'rootz': 12 if back else -4, 'rootx': -26 * d, 'bend': 18 * d, 'neck': 26, 'arch': -10}, True),
             (H + 0.35, {'rooty': 0, 'crouch': 12, 'rootz': 12 if back else -4, 'rootx': -34 * d}), (L - 0.2, {}))
    return out


def ground_pound(H, L):
    """Ground Pound (ultra): it rears to its full height, roars with its fists locked over its head, holds trembling, and hammers both down. A
    second, harder blow follows the first; the whole arena shakes and the ground breaks outward in rings."""
    b2 = H + 0.7
    out = pp(L, (0.5, {'rear': 28, 'crouch': 8, 'lean': -14, 'arch': -18, 'neck': -14, 'jaw': 50}),
             (H - 0.7, {'rear': 58, 'lean': -28, 'arch': -30, 'neck': -24, 'head': -10, 'jaw': 76}),
             (H - 0.12, {'rear': 62, 'lean': -30, 'arch': -32, 'jaw': 80, 'hroll': 8}),
             (H, {'rear': 6, 'crouch': 20, 'lean': 20, 'arch': 22, 'neck': 36, 'head': 12, 'jaw': 30, 'rootz': -10}, True),
             (b2 - 0.38, {'rear': 40, 'crouch': 6, 'lean': -18, 'arch': -22, 'neck': -16, 'jaw': 70}),
             (b2, {'rear': 4, 'crouch': 26, 'lean': 24, 'arch': 26, 'neck': 42, 'jaw': 24, 'rootz': -16}, True),
             (b2 + 0.7, {'rear': 0, 'crouch': 10, 'lean': 4, 'neck': 10}), (L - 0.2, {}))
    for leg in ('lf', 'rf'):
        out[leg + '_y'] = B((0, 0), (0.5, 20), (H - 0.7, 52), (H - 0.12, 56), (H, 0), (b2 - 0.38, 46), (b2, 0), (L - 0.2, 0))
        out[leg + '_z'] = B((0, 0), (0.5, 6), (H - 0.12, 8), (H, -24), (b2 - 0.38, 6), (b2, -26), (L - 0.2, 0))
    return out


def rend_combo(H, L):
    """Rend Combo (ultra): three blows in a breath, never twice alike: a right chop, a left backhand, and both paws hammered down in a rearing
    double smash, the body twisting hard through the first two and rearing for the third."""
    b2, b3 = H + 0.46, H + 1.02
    out = pp(L, (H - 0.5, {'rear': 8, 'crouch': 8, 'lean': -8, 'twist': 14, 'yaw': 18, 'neck': -14, 'jaw': 30}),
             (H, {'rear': 2, 'crouch': 14, 'lean': 12, 'twist': -24, 'yaw': -16, 'neck': 26, 'jaw': 52, 'bend': -12}, True),
             (b2 - 0.2, {'twist': -16, 'yaw': -22, 'neck': -26, 'crouch': 8, 'lean': 0}),
             (b2, {'crouch': 12, 'lean': 10, 'twist': 28, 'yaw': 20, 'neck': 22, 'jaw': 52, 'bend': 14}, True),
             (b3 - 0.38, {'rear': 0, 'twist': 0, 'yaw': 0, 'lean': -22, 'arch': -24, 'neck': -16, 'jaw': 70, 'bend': 0}),
             (b3, {'rear': 0, 'crouch': 24, 'lean': 22, 'arch': 24, 'neck': 40, 'jaw': 24, 'rootz': -14}, True),
             (b3 + 0.7, {'rear': 0, 'crouch': 10, 'lean': 4, 'neck': 10}), (L - 0.2, {}))
    out |= arm('r', H - 0.5, H, up=48, z=-40, back=0.15) | arm('l', b2 - 0.4, b2, up=48, z=-40, back=0.15)
    for leg in ('lf', 'rf'):
        out[leg + '_y'] = out[leg + '_y'] if leg in ('lf', 'rf') and False else out[leg + '_y']
    out['lf_y'] = B(*sorted({t: v for t, v in (list(dict(out['lf_y']).items()) + [(b3 - 0.38, 46), (b3, 0)])}.items()))
    out['rf_y'] = B(*sorted({t: v for t, v in (list(dict(out['rf_y']).items()) + [(b3 - 0.38, 46), (b3, 0)])}.items()))
    return out


def bear_hug(H, L):
    """Bear Hug (ultra): it lunges in on its hind legs, arms spread wide, and closes them round whatever is there; it hugs, rocking its weight
    from side to side (three squeezes), then throws its prey over its shoulder."""
    out = pp(L, (H - 0.5, {'rear': 30, 'crouch': 8, 'lean': -14, 'arch': -18, 'neck': -30, 'jaw': 50}),
             (H, {'rear': 38, 'crouch': 4, 'lean': -4, 'arch': -8, 'neck': 44, 'head': 10, 'jaw': 30, 'rootz': -34}, True),
             (H + 0.35, {'rear': 38, 'lean': 8, 'neck': 22, 'bend': 14, 'twist': 10}), (H + 0.8, {'bend': -14, 'twist': -10, 'lean': 10}),
             (H + 1.25, {'bend': 14, 'twist': 10, 'lean': 12, 'neck': 26}), (H + 1.7, {'rear': 44, 'lean': -22, 'arch': -24, 'neck': -14, 'bend': 0, 'twist': 0, 'jaw': 60}),
             (H + 1.95, {'rear': 10, 'crouch': 18, 'lean': 18, 'arch': 18, 'neck': 32, 'twist': -22, 'jaw': 20}, True), (H + 2.6, {'rear': 0, 'crouch': 8, 'lean': 0, 'neck': 8}), (L - 0.2, {}))
    for leg, s in (('lf', -1), ('rf', 1)):
        out[leg + '_y'] = B((0, 0), (H - 0.5, 52), (H, 40), (H + 1.7, 54), (H + 1.95, 0), (L, 0))
        out[leg + '_z'] = B((0, 0), (H - 0.5, 4), (H, -30), (H + 1.7, -6), (H + 1.95, -24), (L - 0.2, 0))
        out[leg + '_x'] = B((0, 0), (H - 0.5, 30 * s), (H, 34 * s), (H + 0.35, -26 * s), (H + 1.7, -20 * s), (H + 1.95, 0), (L, 0))
    return out


def wild_assault(L=5.4):
    """Wild Assault (ultra, its own idiom): a deep coil, a great leap that clears the arena and out of sight (root scale 0), glimpsed mid-air
    twice, then it drops out of the sky onto its prey, a roll on the ground and up. The server moves it; this is how it carries itself."""
    out = pp(L, (0.5, {'crouch': 24, 'lean': -12, 'neck': 34, 'jaw': 40, 'arch': 10}),
             (0.62, {'crouch': 26, 'neck': 36}),
             (0.7, {'crouch': 0, 'rear': 40, 'lean': -20, 'arch': -26, 'neck': -24, 'jaw': 76, 'rooty': 16, 'rootz': -26, 'rootpitch': 14}, True),
             (1.0, {'rooty': 40, 'rootz': -70, 'rear': 20, 'rootpitch': 24}),
             (3.35, {'rooty': 60, 'rootz': -70, 'rootpitch': -170, 'rear': 10, 'neck': 20, 'jaw': 30}, True),
             (3.9, {'rooty': 3, 'rootz': -70, 'rootpitch': -330, 'rear': 4, 'neck': 36, 'crouch': 22, 'lean': 16, 'jaw': 50}),
             (4.05, {'rooty': 0, 'rootpitch': -360, 'crouch': 28, 'lean': 18, 'neck': 40, 'rootz': -70}, True),
             (4.6, {'crouch': 12, 'rootpitch': -360, 'neck': 14, 'rootz': -70}), (L - 0.2, {'rootpitch': -360, 'rootz': -70}))
    out['rootpitch'] = B(*[(t, v) for t, v in out['rootpitch']][:-1], (L, -360))
    out['rootz'] = B(*[(t, v) for t, v in out['rootz']][:-1], (L, -70))
    vis = B((0, 1), (1.04, 1), (1.05, 0), (3.28, 0), (3.3, 1), (L, 1))
    out['rootscale'] = vis
    return out



# ------------------------------------------------------------------------------------------------------------------------ the source's own rear-up
# The mod's standing slam (arzurosattack3) is the model for every rear-up (owner, 2026-11-15: "look at the originals... copy their style"): the body
# pitches -62 degrees, BOTH hind legs counter-rotate +64 so they stay vertical and flat on the ground, the root moves back 50 px and up 27 so the
# feet do not slide, the arms go up (-130 roll) and slam down. An IK `rear` (feet solved flat under a pitched body) read as a seesaw. So the new
# stand-up moves are built from the SOURCE's poses, retargeted onto the re-rig: rest, R (stood up) and S (the slam), blended with weights, plus
# a few extra beats on top. No IK, no planting to fight: it is the source's rig and the source's look.

def retime(clip, k):
    """A source clip played k times faster (owner, 2026-11-15: the claw is too slow): every key time and the length divided by k; the look is unchanged."""
    out = json.loads(json.dumps(clip))
    out['animation_length'] = round(float(out['animation_length']) / k, 4)
    for b in out.get('bones', {}).values():
        for ch, keys in list(b.items()):
            if isinstance(keys, dict) and any(br._isnum(t) for t in keys):
                b[ch] = {'%.4f' % (float(t) / k): v for t, v in keys.items() if br._isnum(t)} | {t: v for t, v in keys.items() if not br._isnum(t)}
    return out


SPEED = {'arzurosattack1': 1.3}   # the mod's claw: its windup was long enough to walk out of; the procedure's delay (ArzurosAttacksProcedure) is 60/1.3 = 46


def source_poses():
    src = json.load(open(SRC_ANIM))['animations']
    c = br.retarget(SRC_GEO, GEO, src['arzurosattack3'], RETARGET, fps=40)
    poses = {}
    for name, t in (('R', 2.25), ('S', 3.0)):
        P = {}
        for bone, chs in c['bones'].items():
            if bone.startswith('specialfx'):
                continue
            for ch in ('rotation', 'position'):
                if ch in chs:
                    P[(bone, ch)] = br._sample_channel(chs[ch], t)
        poses[name] = P
    return poses


_POSES = None


def raw_clip(L, timeline, extra=(), loop=False):
    """A clip of blends of the source's poses. timeline: [(t, {pose: weight})]; weights between keys ease (smoothstep); 'rest' is zero.
    extra: [(bone, 'rotation'|'position', axis, [(t, delta)])] beats added on top (a jaw, a head turn, an arm's squeeze)."""
    global _POSES
    if _POSES is None:
        _POSES = source_poses()
    keys = sorted(timeline)
    c = br.Clip(L, loop=loop)
    bones = sorted({k for P in _POSES.values() for k in P} | {(b, ch) for b, ch, a, v in extra})
    n = max(2, int(round(L * 40)))
    for i in range(n + 1):
        t = L * i / n
        for (bone, ch) in bones:
            v = [0.0, 0.0, 0.0]
            for (t0, w0), (t1, w1) in zip(keys, keys[1:]):
                if t0 <= t <= t1:
                    k = br.smooth((t - t0) / max(1e-6, t1 - t0))
                    for nm in set(w0) | set(w1):
                        w = w0.get(nm, 0.0) + (w1.get(nm, 0.0) - w0.get(nm, 0.0)) * k
                        P = _POSES.get(nm)
                        if P and (bone, ch) in P:
                            v = [v[a] + P[(bone, ch)][a] * w for a in range(3)]
                    break
            for b2, ch2, ax, beats in extra:
                if (b2, ch2) == (bone, ch):
                    v[ax] += br.ease_keys(beats, t)
            c.key(bone, ch, t, v)
    return c


def stomp_raw(H, L):
    """Stomp (under it): up on its hind legs as the mod's own slam does, then both paws down on whatever is under its chest."""
    return raw_clip(L, [(0, {}), (H - 0.5, {'R': 0.55}), (H - 0.12, {'R': 0.95}), (H - 0.04, {'R': 0.95}), (H + 0.1, {'S': 0.9}), (H + 0.55, {'S': 0.5}), (L - 0.15, {})],
                    extra=[('jaw', 'rotation', 0, [(0, 0), (H - 0.5, 20), (H - 0.1, 50), (H + 0.1, 8), (H + 0.5, 20), (L - 0.2, 0)]),
                           ('head', 'rotation', 0, [(0, 0), (H - 0.1, -8), (H + 0.1, 12), (L - 0.2, 0)])])


def pound_raw(H, L):
    """Double Hammer (ultra): up and roaring, holds, slams; up again, harder, slams again."""
    b2 = H + 0.95
    return raw_clip(L, [(0, {}), (0.5, {'R': 0.5}), (H - 0.6, {'R': 1.0}), (H - 0.06, {'R': 1.0}), (H + 0.06, {'S': 1.0}), (H + 0.4, {'S': 0.7}), (b2 - 0.45, {'R': 0.9}),
                        (b2 - 0.06, {'R': 1.0}), (b2 + 0.06, {'S': 1.0}), (b2 + 0.9, {'S': 0.6}), (L - 0.15, {})],
                    extra=[('jaw', 'rotation', 0, [(0, 0), (0.6, 30), (H - 0.3, 60), (H + 0.1, 20), (b2 - 0.3, 60), (b2 + 0.1, 20), (L - 0.2, 0)]),
                           ('head', 'rotation', 0, [(0, 0), (H - 0.2, -10), (H + 0.1, 14), (b2 - 0.2, -10), (b2 + 0.1, 16), (L - 0.2, 0)])])


def hug_raw(H, L):
    """Bear Hug (ultra): stands, the arms flung wide, closes them (three squeezes), throws what it holds forward as it drops."""
    sq = [(H + 0.35 + k * 0.5, 0 if k % 2 == 0 else 1) for k in range(3)]
    spread = [(0, 0), (H - 0.2, 40), (H, 48), (H + 0.3, 8)] + [(t, 8 - 10 * v) for t, v in sq] + [(H + 1.9, 8), (H + 2.1, -20), (L - 0.2, 0)]
    return raw_clip(L, [(0, {}), (H - 0.5, {'R': 0.7}), (H, {'R': 0.95}), (H + 1.7, {'R': 0.95}), (H + 1.95, {'S': 0.9}), (L - 0.2, {})],
                    extra=[('rightarm', 'rotation', 2, [(t, v) for t, v in spread]), ('leftarm', 'rotation', 2, [(t, -v) for t, v in spread]),
                           ('jaw', 'rotation', 0, [(0, 0), (H, 30), (H + 1.7, 50), (L - 0.2, 0)])])


def rock_juggler(H, L):
    """Rock Juggler (new, signature): it scoops the ground up in both paws, tosses the lump over its head (a short rear), and as it comes down
    punches it at its prey, then a second and a third, right, left, right, each punch a fling of real ground along the fist."""
    b = [H, H + 0.42, H + 0.84]
    out = pp(L, (0.2, {'crouch': 12, 'lean': 10, 'neck': 34, 'jaw': 24, 'arch': 8}), (0.55, {'crouch': 4, 'lean': -8, 'rear': 24, 'neck': -22, 'jaw': 50}),
             (b[0] - 0.12, {'rear': 6, 'crouch': 8, 'lean': 6, 'neck': -8, 'twist': 12, 'jaw': 40}),
             (b[0], {'crouch': 12, 'lean': 12, 'twist': -22, 'yaw': -14, 'neck': 20, 'jaw': 20}, True),
             (b[1], {'crouch': 12, 'lean': 12, 'twist': 22, 'yaw': 14, 'neck': 20, 'jaw': 20}, True),
             (b[2], {'crouch': 14, 'lean': 14, 'twist': -22, 'yaw': -14, 'neck': 24, 'jaw': 20}, True),
             (b[2] + 0.5, {'crouch': 6, 'lean': 0, 'twist': 0, 'yaw': 0, 'neck': 0}), (L - 0.2, {}))
    for leg in ('lf', 'rf'):   # the scoop: both paws dig down and heave up together
        out[leg + '_y'] = B((0, 0), (0.1, -4), (0.3, 34), (0.55, 40), (b[0] - 0.4, 40), (b[0] - 0.12, 8), (b[2] + 0.5, 0), (L, 0)) if False else B((0, 0), (0.3, 30), (0.55, 40), (b[0] - 0.4, 40), (b[0] - 0.1, 12), (b[2] + 0.5, 0), (L, 0))
        out[leg + '_z'] = B((0, 0), (0.3, 8), (0.55, 12), (b[0] - 0.4, 12), (b[0] - 0.1, 8), (b[2] + 0.5, 0), (L, 0))
    out |= arm('r', b[0] - 0.3, b[0], up=34, z=-36, back=0.1) | arm('l', b[1] - 0.3, b[1], up=34, z=-36, back=0.1) | arm('r', b[2] - 0.3, b[2], up=34, z=-36, back=0.3)
    return out


def rubble_cyclone(H, L):
    """Rubble Cyclone (new, signature): it plants itself, arms flung wide, and spins twice round on the spot, so fast that the ground it tears up
    goes round with it; a ring of rubble flies out each turn, wider each time, and it staggers to a stop."""
    s0, s1 = H - 0.1, H + 1.5
    out = pp(L, (H - 0.45, {'crouch': 14, 'lean': -4, 'neck': 26, 'jaw': 30, 'twist': -16, 'yaw': -20, 'arch': 6}),
             (H, {'crouch': 18, 'lean': 8, 'neck': 30, 'jaw': 60, 'twist': 18, 'yaw': 22, 'arch': 10}, True),
             (H + 0.9, {'crouch': 16, 'twist': 14, 'yaw': 16}), (s1, {'crouch': 22, 'lean': 10, 'twist': -10, 'yaw': -12, 'jaw': 40}), (s1 + 0.5, {'crouch': 6, 'twist': 0, 'yaw': 0}),
             (L - 0.2, {}))
    out['rootyaw'] = B((0, 0), (H - 0.45, -24), (s0, -30), (s1, 720), (s1 + 0.25, 740), (s1 + 0.5, 720))
    out['rootyaw'] = B(*[(t, v) for t, v in out['rootyaw']], (L, 720))
    for leg, d in (('lf', 1), ('rf', -1)):
        out[leg + '_y'] = B((0, 0), (H - 0.45, 40), (s1, 40), (s1 + 0.4, 0), (L, 0))
        out[leg + '_z'] = B((0, 0), (H - 0.45, -10), (s1, -10), (s1 + 0.4, 0), (L, 0))
        out[leg + '_x'] = B((0, 0), (H - 0.45, 50 * d), *[(H + 0.1 + k * 0.28, (50 if k % 2 == 0 else 14) * d) for k in range(5)], (s1, 50 * d), (s1 + 0.4, 0), (L, 0))
    out['neck'] = B((0, 0), (H - 0.45, 26), (H, 30), (H + 0.5, -26), (H + 1.0, 40), (s1, -20), (s1 + 0.5, 0), (L - 0.2, 0))
    return out


def attacks():
    a = {}
    mk(a, 'claw_swipe', 1.2, 0.42, claw_swipe(0.42, 1.2, 'r'))
    mk(a, 'claw_swipe_l', 1.2, 0.42, claw_swipe(0.42, 1.2, 'l'))
    mk(a, 'rend_pair', 1.7, 0.45, double_claw(0.45, 1.7))
    mk(a, 'maul', 2.0, 0.55, maul_bite(0.55, 2.0))
    mk(a, 'hip_check', 1.5, 0.55, hip_check(0.55, 1.5))
    mk(a, 'back_kick', 1.7, 0.62, back_kick(0.62, 1.7))
    mk(a, 'spin_swat', 2.0, 0.75, spin_swat(0.75, 2.0))
    a['stomp'] = stomp_raw(0.78, 1.8)
    HITS['stomp'] = 0.88 / 1.8
    mk(a, 'bruiser_rush', 1.0, 0.7, rush_windup(0.7, 1.0))
    mk(a, 'leap_slam', 3.0, 0.95, leap_slam(0.95, 3.0))
    mk(a, 'rock_heave', 2.4, 1.05, rock_heave(1.05, 2.4))
    for nm, d in (('hop_l', -1), ('hop_r', 1)):
        mk(a, nm, 1.2, 0.3, hop(1.2, d))
    mk(a, 'hop_back', 1.2, 0.3, hop(1.2, 0, back=True))
    a['ground_pound'] = pound_raw(1.3, 3.2)
    HITS['ground_pound'] = 1.36 / 3.2
    mk(a, 'rend_combo', 3.4, 0.62, rend_combo(0.62, 3.4))
    mk(a, 'rock_juggler', 2.6, 0.9, rock_juggler(0.9, 2.6))
    mk(a, 'rubble_cyclone', 3.4, 0.9, rubble_cyclone(0.9, 3.4))
    a['bear_hug'] = hug_raw(0.7, 4.6)
    HITS['bear_hug'] = 0.7 / 4.6
    return a


GROUPS = ['movement', 'idles', 'idles2', 'environment', 'reactions', 'hunt', 'hurt2', 'world2', 'attacks']


def _group(name):
    HITS.clear()
    return globals()[name](), dict(HITS)


def build(groups=GROUPS):
    from concurrent.futures import ProcessPoolExecutor
    clips = {}
    with ProcessPoolExecutor() as ex:
        for out, hits in ex.map(_group, groups):
            clips.update(out)
            HITS.update(hits)
    return clips   # the source's own sleep, death, roar, leap, attacks are KEPT (retargeted in main), never replaced


SPINE_MAX = 9.0   # degrees: the chest and pelvis pieces of a stocky body open a visible seam (the rump floats off) past this


def clamp_spine(clips):
    """Scales each clip's chest and pelvis rotation so none turns more than SPINE_MAX on any axis (idles and the gait write them directly)."""
    for c in clips.values():
        if not isinstance(c, br.Clip):
            continue
        for b in ('chest', 'pelvis'):
            rot = c.bones.get(b, {}).get('rotation')
            if not rot:
                continue
            m = max((abs(x) for v in rot.values() for x in v), default=0)
            if m > SPINE_MAX:
                k = SPINE_MAX / m
                for t in rot:
                    rot[t] = [round(x * k, 3) for x in rot[t]]


GONE = ['g_hop_slam', 'rush_run']
OLD = ['g_claw_l', 'g_claw_r', 'g_bite_low', 'g_headbutt', 'g_kick_l', 'g_kick_r', 'g_hip_l', 'g_hip_r', 'g_stomp', 'g_rear_slam', 'g_spin', 'g_pounce',
       'g_hop_l', 'g_hop_r', 'g_double_slam', 'g_claw_combo']
REPLACED = ['idle', 'walk', 'run']   # only the source's stand and gait: ours are planted IK (the originals are kept beside as <name>_src)
SRC_GEO = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'refs/rig_src/arzurosremaster.geo.json')       # the model before tools/rerig.py
SRC_ANIM = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'refs/rig_src/arzurosremaster.animation.json')  # the mod's own clips
RETARGET = ['body', 'head', 'rightarm', 'leftarm', 'rightleg', 'leftleg']   # every source bone the re-rig reparented or re-pivoted
KEEP = ['arzurosattack1', 'arzurosattack2', 'arzurosattack3', 'arzuroswildassault', 'leap', 'arzurosroar', 'sleep', 'spawn', 'death']   # the mod's own: kept, made to look the same

if __name__ == '__main__':
    groups = [a[8:] for a in sys.argv[1:] if a.startswith('--group=')]
    only = [a for a in sys.argv[1:] if not a.startswith('--')]
    clips = build(groups or GROUPS)
    if '--names' in sys.argv:
        print(' '.join(k for k in clips if k not in KEEP))   # the clips this generator owns (bb_ground_fix takes them, never the mod's own)
        sys.exit(0)
    if '--hits' in sys.argv:
        for k, v in sorted(HITS.items()):
            print('%-24s L=%.2f hit=%.3f' % (k, clips[k].length, v))
        sys.exit(0)
    clamp_spine(clips)
    br.check(N, clips, [n for n in ('walk', 'g_trot', 'g_gallop', 'run', 'g_prowl', 'g_circle_l', 'g_strafe_l', 'rush_run') if n in clips])
    if '--check' in sys.argv:
        sys.exit(0)
    import shutil
    shutil.copy(SRC_ANIM, ANIM)   # start from the mod's own file: every original clip is back, then ours are added
    data = json.load(open(ANIM))
    for k in [k for k in data['animations'] if k in GONE + OLD or k.startswith('zz_')]:
        del data['animations'][k]
    json.dump(data, open(ANIM, 'w'), separators=(',', ':'))
    if only:
        clips = {k: v for k, v in clips.items() if k in only}
    n = br.write(ANIM, clips, keep_names=REPLACED, hidden=FX)
    src = json.load(open(SRC_ANIM))['animations']
    kept = {k: retime(br.retarget(SRC_GEO, GEO, src[k], RETARGET, fps=40), SPEED.get(k, 1.0)) for k in KEEP if k in src}
    br.write(ANIM, kept, keep_names=[], hidden=())
    print('wrote %d clips (+%d of the mod\'s own, retargeted) to %s' % (n, len(kept), ANIM))
