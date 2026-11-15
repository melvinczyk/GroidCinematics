#!/usr/bin/env python3
"""Nargacuga's clips, on the shared rig library (tools/beastrig.py; docs/beasts/BEAST_PLAYBOOK.md; docs/beasts/NARGACUGA.md).

THE BRIEF
  Body: a flying wyvern that moves like a panther: four legs (the fore legs are its wing-arms, sprawled, each ending in a paw and carrying a
  folded wing blade), a long low body, a five-piece spiked tail. 15 blocks long at its drawn size (1.0: its original; the owner had it put back).
  Character: *silent, patient, explosive*. It watches with its head low and its tail tip never still; it grooms like a cat; before it pounces
  its haunches wiggle. When it moves it is a blur: side hops, back hops, a pounce.
  Weapons: the wing blades (slashes, a spinning cut), the tail (overhead slams like a scorpion's, a stab, sweeps, spikes flicked off it).
  Tells: the blades flare out before a slash; the tail coils up over its back before a slam or a volley; it crouches before it leaps.
  Signature (its ultras): Shadow Spiral (a blur of zigzag dashes round its prey), Tail Guillotine Barrage (three overhead slams walking forward,
  each scattering spikes), Spike Rain (a fan of spikes thrown high to rain round its prey), Silent Ambush (it vanishes, comes round behind, and
  pounces), Blade Cyclone (two turns on its hind legs with both blades out).
  Zones: the head and the tail tip weak, the blades armored (they break), the body and legs normal.

  python tools/nargacuga_anims.py [--check]
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B, wave, ease_keys  # noqa: E402

GEO = os.path.join(br.RES, 'geo/m3h/nargacugaremaster.geo.json')
ANIM = os.path.join(br.RES, 'animations/m3h/nargacugaremaster.animation.json')
LEGS = [br.Leg('lh', ['leftleg', 'lowerleftleg', 'leftfoot'], 'l', 'hind', 'ik', 'rest'),
        br.Leg('rh', ['rightleg', 'lowerrightleg', 'rightfoot'], 'r', 'hind', 'ik', 'rest'),
        br.Leg('lf', ['leftarm', 'lowerleftarm', 'lefthand'], 'l', 'fore', 'lateral'),
        br.Leg('rf', ['rightarm', 'lowerrightarm', 'righthand'], 'r', 'fore', 'lateral')]
N = br.Beast(GEO, 1.0, LEGS,   # its original size (owner, 2026-11-14): BeastScale.of(Nargacuga) = 1.0
              'body', 'chest', ['neck'], 'head', 'jaw', ['tail', 'tail_b', 'tail2', 'tail2_b', 'tail3'])
SWAP = {'lh': 'rh', 'lf': 'rf'}
FX = ['specialfx', 'specialfx1', 'specialfx2', 'specialfx3', 'specialfx4', 'specialfx5']   # the source's painted slash trails

WALK = 3.0
WALK_SEQ = {'lh': 0.0, 'lf': 0.25, 'rh': 0.5, 'rf': 0.75}      # a cat's lateral walk
TROT_SEQ = {'lh': 0.0, 'rf': 0.0, 'rh': 0.5, 'lf': 0.5}
GALLOP_SEQ = {'lh': 0.0, 'rh': 0.1, 'rf': 0.45, 'lf': 0.55}    # rotary
BOUND_SEQ = {'lh': 0.0, 'rh': 0.04, 'lf': 0.5, 'rf': 0.56}     # its sprint: hinds together, fores together


def blades(c, t, out=0.0, side=0):
    """The wing blades flared out (degrees) on both (side 0) or one side (1 its right, -1 its left)."""
    for nm, sgn in (('right', 1), ('left', -1)):
        if side and side != sgn:
            continue
        c.add(nm + 'wingblade1', 'rotation', t, 2, -out * sgn)
        c.add(nm + 'wingblade2', 'rotation', t, 2, -out * 1.2 * sgn)


# ------------------------------------------------------------------------------------------------------------------------ movement

def movement():
    m = {}
    m['walk'] = br.gait(N, 1.5, WALK, 0.66, 8, WALK_SEQ, bob=1.2, roll=3, tail_amp=4, tail_lift=2)
    m['g_prowl'] = br.gait(N, 2.2, WALK * 0.6, 0.74, 5, WALK_SEQ, drop=7, bob=0.6, roll=2, head_low=10, tail_amp=2, tail_lift=-2)
    m['g_trot'] = br.gait(N, 0.75, WALK * 1.8, 0.5, 10, TROT_SEQ, drop=1, lean=2, bob=1.6, roll=3, head_low=4, tail_amp=3)
    m['g_gallop'] = br.gait(N, 0.52, WALK * 2.9, 0.36, 13, GALLOP_SEQ, drop=2, lean=4, bob=2.6, roll=2, head_low=8, tail_amp=2, tail_lift=3, flex=6)
    m['run'] = br.gait(N, 0.36, 13.0, 0.27, 16, BOUND_SEQ, drop=3, lean=6, bob=3.4, roll=1.5, head_low=12, tail_amp=1.5, tail_lift=5, flex=10, fore_duty=0.72)
    m['g_back'] = br.gait(N, 1.7, WALK * 0.7, 0.66, 7, WALK_SEQ, back=True, drop=3, lean=-2, head_low=6, tail_amp=4, tail_lift=4)
    for name, d in (('g_strafe_l', -1), ('g_strafe_r', 1)):   # its side hop-step: low, sliding sideways, watching what it circles
        def ex(c, t, p, d=d):
            c.add('body', 'rotation', t, 2, 5 * d)
            c.add('chest', 'rotation', t, 1, -8 * d)
            c.add('neck', 'rotation', t, 1, -14 * d)
        m[name] = br.gait(N, 1.6, 0.4, 0.62, 8, TROT_SEQ, drop=4, bob=1.4, roll=4, head_low=6, tail_amp=6, extra=ex)
    for name, d in (('g_turn_l', -1), ('g_turn_r', 1)):
        def ex(c, t, p, d=d):
            c.add('chest', 'rotation', t, 1, 10 * d)
            c.add('neck', 'rotation', t, 1, 18 * d)
            c.add('tail', 'rotation', t, 1, -10 * d)
        m[name] = br.gait(N, 1.4, 0.5, 0.6, 7, TROT_SEQ, drop=2, bob=0.8, roll=2, tail_amp=6, extra=ex)
    m['g_circle_l'], m['g_circle_r'] = m['g_turn_l'], m['g_turn_r']
    m['g_wade'] = br.gait(N, 2.0, WALK * 0.7, 0.66, 16, WALK_SEQ, drop=-2, lean=-3, head_low=-6, tail_amp=6, tail_lift=8)
    return m


# ------------------------------------------------------------------------------------------------------------------------ idles

def idle_calm(c, t, p):
    shift = ease_keys([(0, 0), (2, 0.5), (4, 0.5), (5.5, -0.4), (7.5, -0.4), (8, 0)], t)
    br_ = br.stand(N, c, t, crouch=1, shift=shift)
    br.look(N, c, t, ease_keys([(0, 0), (1.5, 18), (3.5, 18), (5, -14), (7, -14), (8, 0)], t), -6 + 1.5 * br_)
    br.tail_sway(N, c, t, 3.0, rate=0.15, lift=1)
    c.add('tail3', 'rotation', t, 1, 22 * math.sin(2 * math.pi * 0.9 * t))   # the tail tip: never still
    c.add('jaw', 'rotation', t, 0, 1 + max(0, br_))


def idle_look(c, t, p):
    br.stand(N, c, t, crouch=ease_keys([(0, 0), (2, 0), (2.4, 4), (4.6, 4), (5, 0)], t))
    yaw = ease_keys([(0, 0), (0.6, 40), (2.2, 40), (2.6, 0), (4.6, 0), (5.2, -42), (6.6, -42), (7.2, 0)], t)
    pitch = ease_keys([(0, 0), (0.6, 4), (2.4, -30), (4.6, -30), (5.2, 6), (6.6, 14), (7.2, 0)], t)   # a sound up, a thing at its feet
    br.look(N, c, t, yaw, pitch, roll=-yaw * 0.2)
    br.tail_sway(N, c, t, 3.5)
    c.add('tail3', 'rotation', t, 1, 18 * math.sin(2 * math.pi * 1.1 * t))


def idle_sniff(c, t, p):
    down = ease_keys([(0, 0), (1.2, 1), (4.8, 1), (6, 0)], t)
    br.stand(N, c, t, crouch=4 * down, lean=6 * down)
    sw = 12 * math.sin(2 * math.pi * 0.3 * t) * (1 if 1.4 < t < 4.6 else 0)
    br.look(N, c, t, sw, -40 * down + 3 * math.sin(2 * math.pi * 3 * t) * down)
    br.tail_sway(N, c, t, 3, lift=4 * down)


def idle_groom(c, t, p):
    """A cat's: it lifts its right fore paw, licks it with quick nods, then shakes its whole body down to the tail."""
    lift = ease_keys([(0, 0), (0.8, 1), (3.4, 1), (4.0, 0)], t)
    br.stand(N, c, t, crouch=2, shift=-0.6 * lift, feet={'rf': (14 * lift, -6 * lift)})
    lick = 6 * math.sin(2 * math.pi * 3.0 * t) * (1 if 1.0 < t < 3.2 else 0)
    br.look(N, c, t, 22 * lift, -34 * lift + lick, roll=10 * lift)
    c.add('jaw', 'rotation', t, 0, 8 * lift * (0.5 + 0.5 * math.sin(2 * math.pi * 3.0 * t)))
    env = ease_keys([(0, 0), (4.2, 0), (4.4, 1), (5.4, 1), (5.9, 0), (6, 0)], t)
    sh = math.sin(2 * math.pi * 3.4 * t)
    c.add('chest', 'rotation', t, 2, 12 * sh * env)
    c.add('body', 'rotation', t, 2, 8 * sh * env)
    br.tail_sway(N, c, t, 3 + 10 * env, rate=0.15 + 2.5 * env)


def idle_pant(c, t, p):        # fight: crouched to spring, the pre-pounce haunch wiggle, tail tip twitching
    br_ = br.stand(N, c, t, crouch=6, breathe=2, rate=2, lean=4)
    wig = math.sin(2 * math.pi * 2.6 * t) * ease_keys([(0, 0), (1.0, 0), (1.3, 1), (2.6, 1), (2.9, 0)], t)
    c.add('body', 'rotation', t, 1, 7 * wig)
    c.add('body', 'rotation', t, 2, 4 * wig)
    br.look(N, c, t, 0, -12 + 2 * br_)
    br.tail_sway(N, c, t, 3, rate=0.6, lift=-2)
    c.add('tail3', 'rotation', t, 1, 30 * math.sin(2 * math.pi * 1.8 * t))
    c.add('jaw', 'rotation', t, 0, 4 + 4 * max(0, -br_))


def idle_threat(c, t, p):      # fight: blades flared out, the tail raised over its back like a scorpion's, a hiss
    up = ease_keys([(0, 0), (0.6, 1), (3.0, 1), (3.6, 0)], t)
    br.stand(N, c, t, crouch=3, lean=-3 * up)
    blades(c, t, 28 * up)
    for i, b in enumerate(N.tail):
        c.add(b, 'rotation', t, 0, (34 if i < 2 else 24) * up + 3 * math.sin(2 * math.pi * 0.8 * t - i * 0.5))
    br.look(N, c, t, 6 * math.sin(2 * math.pi * 0.4 * t), -4 * up)
    c.add('jaw', 'rotation', t, 0, 30 * ease_keys([(0, 0), (0.8, 0), (1.0, 1), (2.4, 1), (2.8, 0)], t))


def idle_lash(c, t, p):        # fight: the tail lashing in big travelling waves, spikes raised
    br.stand(N, c, t, crouch=4, breathe=1.5, rate=1.6)
    for i, b in enumerate(N.tail):
        c.add(b, 'rotation', t, 1, 10 * (1 + 0.3 * i) * math.sin(2 * math.pi * 0.9 * t - i * 0.55))
        c.add(b, 'rotation', t, 0, 6)
    c.add('chest', 'rotation', t, 1, -4 * math.sin(2 * math.pi * 0.9 * t))
    br.look(N, c, t, 4 * math.sin(2 * math.pi * 0.9 * t), -8)


def idles():
    return {'idle': br.idle(N, 8.0, idle_calm), 'g_idle_look': br.idle(N, 7.6, idle_look), 'g_idle_sniff': br.idle(N, 6.4, idle_sniff),
            'g_idle_shake': br.idle(N, 6.0, idle_groom), 'g_idle_breathe': br.idle(N, 3.4, idle_pant), 'g_idle_paw': br.idle(N, 3.8, idle_threat),
            'g_idle_lash': br.idle(N, 3.4, idle_lash)}


# ------------------------------------------------------------------------------------------------------------------------ the world, reactions, the Hunt

SIDE = dict(rootroll=80, rootx=-30, rooty=16)


def environment():
    e = {}
    e['g_fall'] = br.act(N, 1.0, {'crouch': B((0, -3)), 'lean': B((0, -6), (0.5, -8), (1, -6)), 'lf_y': B((0, 6)), 'rf_y': B((0, 6)), 'lf_z': B((0, -8)),
                                    'rf_z': B((0, -8)), 'lh_z': B((0, 6)), 'rh_z': B((0, 6)), 'tailp': B((0, 16), (0.5, 20), (1, 16)), 'neck': B((0, 10)),
                                    'jaw': B((0, 18))}, loop=True)
    e['g_land'] = br.act(N, 0.9, {'crouch': B((0, 0), (0.08, 12), (0.35, 6), (0.8, 0)), 'lean': B((0, 0), (0.08, 8), (0.8, 0)),
                                   'neck': B((0, 0), (0.08, 18), (0.3, -8), (0.8, 0)), 'tailp': B((0, 0), (0.08, -12), (0.3, 8), (0.8, 0))})
    return e


def flinch(side, L=0.9):
    lat, fwd = {'front': (0, 1), 'left': (1, 0), 'right': (-1, 0), 'rear': (0, -1)}[side]
    return {'hipz': B((0, 0), (0.12, 5 * fwd), (L - 0.1, 0)), 'lean': B((0, 0), (0.1, -10 * fwd), (L - 0.1, 0)),
            'roll': B((0, 0), (0.1, -14 * lat), (L - 0.1, 0)), 'twist': B((0, 0), (0.12, 12 * lat), (L - 0.1, 0)),
            'neck': B((0, 0), (0.08, -20 * max(fwd, 0) + 8 * max(-fwd, 0)), (L - 0.1, 0)), 'yaw': B((0, 0), (0.1, 24 * lat), (L - 0.1, 0)),
            'jaw': B((0, 0), (0.06, 30), (L - 0.1, 0)), 'crouch': B((0, 0), (0.12, 5), (L - 0.1, 0)),
            'tail': B((0, 0), (0.12, -18 * lat + (12 if side == 'rear' else 0)), (L, 0)), 'tailp': B((0, 0), (0.12, 10), (L - 0.1, 0))}


def reactions():
    r = {}
    for s in ('front', 'left', 'right', 'rear'):
        r['g_flinch_' + s] = br.act(N, 0.9, flinch(s))
    r['g_flinch'] = r['g_flinch_front']
    r['g_head_toss'] = br.act(N, 1.0, {'neck': B((0, 0), (0.1, -32), (0.4, -10), (0.9, 0)), 'hroll': B((0, 0), (0.4, 0), (0.5, 14), (0.6, -14), (0.7, 0)),
                                       'jaw': B((0, 0), (0.1, 40), (0.9, 0)), 'lean': B((0, 0), (0.1, -8), (0.9, 0))})
    r['g_break_reel'] = br.act(N, 2.0, {'lean': B((0, 0), (0.15, -16), (0.7, -8), (1.1, 10), (1.9, 0)), 'neck': B((0, 0), (0.15, -36), (1.1, 30), (1.9, 0)),
                                        'jaw': B((0, 0), (0.12, 60), (0.8, 40), (1.0, 10), (1.9, 0)), 'hipz': B((0, 0), (0.4, 8), (1.9, 0)),
                                        'tail': B((0, 0), (0.3, 16), (0.6, -16), (0.9, 10), (1.2, 0)), 'tailp': B((0, 0), (0.2, 18), (1.9, 0)),
                                        'hroll': B((0, 0), (1.2, 0), (1.32, 14), (1.44, -14), (1.56, 0))})
    sway = [(0.15 + k * 0.32, (14 if k % 2 == 0 else -14)) for k in range(7)]
    r['g_stagger'] = br.act(N, 2.6, {'roll': B((0, 0), *sway, (2.45, 0)), 'shift': B((0, 0), *[(t, v / 14 * 0.8) for t, v in sway], (2.45, 0)),
                                     'neck': B((0, 0), (0.2, 26), (2.3, 22), (2.5, 0)), 'jaw': B((0, 0), (0.2, 20), (2.4, 0)),
                                     'yaw': B((0, 0), *[(t + 0.1, -v) for t, v in sway], (2.5, 0)), 'crouch': B((0, 0), (0.2, 5), (2.4, 0)),
                                     'tail': B((0, 0), *[(t + 0.2, v) for t, v in sway], (2.6, 0))})
    fall = 0.55
    r['g_knockdown'] = br.act(N, 1.4, {'crouch': B((0, 0), (0.25, 6), (fall, 3)),
                                       'rootroll': B((0, 0), (0.25, 10), (fall, SIDE['rootroll'] + 6), (fall + 0.15, SIDE['rootroll'] - 3), (fall + 0.3, SIDE['rootroll'])),
                                       'rootx': B((0, 0), (fall, SIDE['rootx'])), 'rooty': B((0, 0), (fall, SIDE['rooty'])),
                                       'neck': B((0, 0), (0.2, -20), (fall, 10), (fall + 0.12, -14), (fall + 0.3, 6)), 'jaw': B((0, 0), (0.2, 50), (fall + 0.1, 20)),
                                       'tail': B((0, 0), (fall, -20), (fall + 0.2, 10), (1.4, 4)), 'lh_j0': B((0, 0), (fall, -30)), 'rh_j0': B((0, 0), (fall, -45))})
    kick = lambda ph, L: [(i * L / 6, (-50 if (i + ph) % 2 == 0 else -15)) for i in range(7)]
    r['g_down_struggle'] = br.act(N, 2.4, {'crouch': B((0, 3)), 'rootroll': B((0, SIDE['rootroll'])), 'rootx': B((0, SIDE['rootx'])),
                                           'rooty': B((0, SIDE['rooty']), (0.6, SIDE['rooty'] + 1.5), (1.2, SIDE['rooty']), (1.8, SIDE['rooty'] + 1.5), (2.4, SIDE['rooty'])),
                                           'neck': B((0, 4), (0.7, -18), (1.2, 2), (1.9, -10), (2.4, 4)), 'jaw': B((0, 20), (0.7, 44), (1.2, 16), (2.4, 20)),
                                           'tail': B((0, 4), (0.6, 22), (1.2, -10), (1.8, 18), (2.4, 4)),
                                           'lh_j0': B(*kick(0, 2.4)), 'rh_j0': B(*kick(1, 2.4)), 'b:leftarm:x': B(*kick(1, 2.4)), 'b:rightarm:x': B(*kick(0, 2.4))}, loop=True)
    up = 1.1
    r['g_get_up'] = br.act(N, 2.0, {'rootroll': B((0, SIDE['rootroll']), (0.4, SIDE['rootroll'] + 4), (up, 0)), 'rootx': B((0, SIDE['rootx']), (up, 0)),
                                     'rooty': B((0, SIDE['rooty']), (up * 0.6, SIDE['rooty'] + 6), (up, 0)), 'crouch': B((0, 3), (up, 9), (up + 0.3, 2), (1.85, 0)),
                                     'neck': B((0, 4), (0.4, -24), (up, 20), (up + 0.25, -6), (1.85, 0)),
                                     'hroll': B((0, 0), (up + 0.2, 0), (up + 0.32, 12), (up + 0.44, -12), (up + 0.56, 0)), 'tail': B((0, 4), (up, -10), (2.0, 0))})
    df = 1.3
    r['g_death'] = br.act(N, 3.4, {'crouch': B((0, 0), (0.6, 3), (df, 8)), 'neck': B((0, 0), (0.3, -28), (0.8, -22), (df, 16), (df + 0.15, -6), (df + 0.35, 10), (3.4, 16)),
                                   'jaw': B((0, 0), (0.3, 60), (0.9, 40), (df, 20), (2.8, 26), (3.0, 12), (3.4, 18)), 'lean': B((0, 0), (0.3, -10), (df, 12)),
                                   'rootroll': B((0, 0), (df - 0.3, 14), (df, SIDE['rootroll'] + 6), (df + 0.15, SIDE['rootroll'] - 3), (df + 0.3, SIDE['rootroll'])),
                                   'rootx': B((0, 0), (df - 0.3, -8), (df, SIDE['rootx'])), 'rooty': B((0, 0), (df, SIDE['rooty'])),
                                   'tail': B((0, 0), (df, -16), (df + 0.25, 8), (3.4, 4)), 'chest': B((0, 0), (2.5, 0), (2.8, -5), (3.1, 1), (3.4, 0)),
                                   'lh_j0': B((0, 0), (df, -30)), 'rh_j0': B((0, 0), (df + 0.1, -40))})
    r['death'] = r['g_death']
    return r


def hunt():
    h = {}
    for leg, nm in (('lh', 'g_limp_hind_l'), ('rh', 'g_limp_hind_r'), ('lf', 'g_limp_fore_l'), ('rf', 'g_limp_fore_r')):
        h[nm] = br.gait(N, 1.8, WALK * 0.8, 0.64, 7, WALK_SEQ, limp=leg, drop=2, head_low=8, roll=5, bob=1.0, tail_amp=5)
    h['g_limp_run'] = br.gait(N, 0.9, WALK * 1.6, 0.5, 9, TROT_SEQ, limp='rh', drop=2, lean=4, head_low=8, roll=5, bob=2, tail_amp=4)

    def bleed(c, t, p):
        br_ = br.stand(N, c, t, crouch=5, shift=-0.7, breathe=2.4, rate=1.8)
        br.look(N, c, t, 6 * math.sin(2 * math.pi * 0.2 * t), -22 + 3 * br_)
        c.add('jaw', 'rotation', t, 0, 10 + 6 * max(0, -br_))
        br.tail_sway(N, c, t, 1.5, rate=0.12, lift=-6)
    h['g_bleed_idle'] = br.idle(N, 4.0, bleed)
    h['g_flee_start'] = br.act(N, 1.6, {'neck': B((0, 0), (0.3, -24), (0.8, -18), (1.1, 16)), 'jaw': B((0, 0), (0.3, 50), (0.9, 30), (1.1, 6)),
                                        'yaw': B((0, 0), (1.0, 0), (1.5, 34)), 'twist': B((0, 0), (1.0, 0), (1.5, 20)), 'tail': B((0, 0), (1.0, 0), (1.6, -22)),
                                        'crouch': B((0, 0), (0.9, 4), (1.5, 2))})
    curl = 1.9
    rest = {'crouch': B((0, 0), (curl, 16)), 'lean': B((0, 0), (curl, 4)), 'neck': B((0, 0), (curl, 26)), 'yaw': B((0, 0), (curl, -40)),
            'tail': B((0, 0), (curl, 50)), 'tailp': B((0, 0), (curl, -10)), 'jaw': B((0, 0), (curl, 1))}
    # its own sleep (the source's: curled tight, BEAST_PLAYBOOK 1b), a lie-down that eases into its first frame, a wake that eases out
    src = json.load(open(ANIM))['animations']
    sleep = br.retarget(SRC_GEO, GEO, src.get('sleep_src', src['sleep']), ['body', 'neck', 'head'])
    h['g_sleep'] = sleep
    h['g_rest_down'] = br.blend_pose(sleep, 0.0, 2.2)
    h['g_wake'] = br.blend_pose(sleep, 0.0, 1.2, ease_in=False)
    h['g_alert'] = br.act(N, 1.6, {'neck': B((0, 0), (0.2, -14), (1.2, -12), (1.5, 0)), 'yaw': B((0, 0), (0.2, 26), (1.2, 22), (1.5, 0)),
                                   'crouch': B((0, 0), (0.2, 3), (1.3, 3), (1.5, 0)), 'b:tail3:y': B((0, 0), (0.3, 24), (0.5, -24), (0.7, 24), (0.9, 0)),
                                   'tailp': B((0, 0), (0.3, 8), (1.4, 0))})
    h['g_enrage_roar'] = br.act(N, 3.0, roar(1.1, 3.0))
    h['g_last_stand'] = br.act(N, 3.0, roar(1.1, 3.0, rear=1.3))
    return h


def roar(H, L, rear=1.0):
    end = H + (L - H) * 0.6
    trem = [(H + k * 0.06, (5 if k % 2 == 0 else -5)) for k in range(int((end - H) / 0.06))]
    return {'crouch': B((0, 0), (H - 0.6, 5), (H - 0.1, -2 * rear), (end, -2 * rear), (L - 0.3, 0)),
            'lean': B((0, 0), (H - 0.6, 6), (H - 0.1, -12 * rear), (end, -10 * rear), (L - 0.3, 0)),
            'neck': B((0, 0), (H - 0.6, 18), (H - 0.1, -26 * rear), (end, -24 * rear), (L - 0.3, 0)),
            'jaw': B((0, 0), (H - 0.6, 6), (H - 0.05, 60), (end, 56), (end + 0.25, 8), (L - 0.2, 0)), 'hroll': B((0, 0), *trem, (end + 0.05, 0)),
            'tailp': B((0, 0), (H - 0.6, -4), (H, 30), (end, 26), (L - 0.3, 0)),
            'tail': B((0, 0), *[(H + k * 0.4, (12 if k % 2 == 0 else -12)) for k in range(int((end - H) / 0.4))], (end + 0.2, 0)),
            'b:rightwingblade1:z': B((0, 0), (H - 0.2, 0), (H, -30), (end, -30), (L - 0.3, 0)),
            'b:leftwingblade1:z': B((0, 0), (H - 0.2, 0), (H, 30), (end, 30), (L - 0.3, 0))}


# ------------------------------------------------------------------------------------------------------------------------ attacks

def slash(H, L, side=1, double=False):
    """A wing-blade slash: the blade flared and the arm raised high and wide, the body coiling away, then the arm driven forward and down
    across its front, the chest turning into it, a step in; double: the other arm follows a third of a second later."""
    f = 'rf' if side > 0 else 'lf'
    o = 'lf' if side > 0 else 'rf'
    bl = 'rightwingblade1' if side > 0 else 'leftwingblade1'
    out = {
        f + '_y': B((0, 0), (H - 0.35, 22), (H - 0.05, 4), (H + 0.1, 0), (L - 0.3, 0)),
        f + '_z': B((0, 0), (H - 0.35, 6), (H, -16), (L - 0.4, -16), (L - 0.15, 0)),
        'b:%s:z' % bl: B((0, 0), (H - 0.4, -34 * side), (H, -8 * side), (L - 0.2, 0)),
        'twist': B((0, 0), (H - 0.35, -14 * side), (H, 18 * side), (H + 0.25, 10 * side), (L - 0.2, 0)),
        'roll': B((0, 0), (H - 0.35, 6 * side), (H, -8 * side), (L - 0.2, 0)),
        'lean': B((0, 0), (H - 0.35, -6), (H, 10), (L - 0.2, 0)), 'hipz': B((0, 0), (H - 0.35, 3), (H, -6), (L - 0.3, 0)),
        'crouch': B((0, 0), (H - 0.35, 4), (H, 3), (L - 0.2, 0)), 'yaw': B((0, 0), (H - 0.35, -12 * side), (H, 16 * side), (L - 0.2, 0)),
        'neck': B((0, 0), (H - 0.35, -8), (H, 16), (L - 0.2, 0)), 'jaw': B((0, 0), (H - 0.2, 20), (H, 34), (H + 0.4, 6), (L - 0.2, 0)),
        'tail': B((0, 0), (H - 0.35, 14 * side), (H + 0.05, -20 * side), (L, 0)), 'shift': B((0, 0), (H - 0.35, -0.6 * side), (H, 0.6 * side), (L - 0.2, 0)),
    }
    if double:
        H2 = H + 0.35
        bo = 'leftwingblade1' if side > 0 else 'rightwingblade1'
        out[o + '_y'] = B((0, 0), (H2 - 0.35, 22), (H2 - 0.05, 4), (H2 + 0.1, 0), (L - 0.3, 0))
        out[o + '_z'] = B((0, 0), (H2 - 0.35, 6), (H2, -16), (L - 0.4, -16), (L - 0.15, 0))
        out['b:%s:z' % bo] = B((0, 0), (H2 - 0.4, 34 * side), (H2, 8 * side), (L - 0.2, 0))
        out['twist'] = B((0, 0), (H - 0.35, -14 * side), (H, 18 * side), (H2, -18 * side), (L - 0.2, 0))
        out['yaw'] = B((0, 0), (H - 0.35, -12 * side), (H, 16 * side), (H2, -16 * side), (L - 0.2, 0))
    return out


def spin_cut(H, L, turns=1, lunge=0):
    """Both blades flared out, it pivots on its hind legs and turns its body round (BeastKit's SPIN turns the entity itself from the hit), low,
    leaning into the turn, the tail streaming flat behind; a lunge forward when `lunge`."""
    spin = 14 * 1.7 / 20 * turns
    return {'b:rightwingblade1:z': B((0, 0), (H - 0.4, -40), (H + spin, -40), (L - 0.2, 0)), 'b:leftwingblade1:z': B((0, 0), (H - 0.4, 40), (H + spin, 40), (L - 0.2, 0)),
            'lf_y': B((0, 0), (H - 0.4, 10), (H + spin, 10), (L - 0.2, 0)), 'rf_y': B((0, 0), (H - 0.4, 10), (H + spin, 10), (L - 0.2, 0)),
            'twist': B((0, 0), (H - 0.4, -26), (H, 16), (H + spin, 16), (H + spin + 0.3, -6), (L - 0.1, 0)),
            'roll': B((0, 0), (H, 14), (H + spin, 14), (L - 0.1, 0)), 'crouch': B((0, 0), (H - 0.4, 6), (H + spin, 6), (L - 0.2, 0)),
            'lean': B((0, 0), (H - 0.4, -6), (H, 4), (L - 0.2, 0)), 'hipz': B((0, 0), (H, -4 * lunge), (L - 0.3, 0)),
            'tail': B((0, 0), (H - 0.4, 30), (H + 0.1, -12), (H + spin, -14), (H + spin + 0.4, 10), (L, 0)), 'tailp': B((0, 0), (H, 4), (L - 0.2, 0)),
            'jaw': B((0, 0), (H, 24), (H + spin, 20), (L - 0.2, 0)), 'neck': B((0, 0), (H, 8), (L - 0.2, 0))}


def tail_slam(H, L, n=1, step=0.0):
    """Its signature: the tail coils up over its back like a scorpion's, the body crouching and pitching back to lift it, then it is brought
    down overhead onto the ground in front (the head ducking out of its way); n slams, stepping forward `step` px between them."""
    out = {'tailp': [(0, 0)], 'tail': [(0, 0)], 'lean': [(0, 0)], 'crouch': [(0, 0)], 'neck': [(0, 0)], 'hipz': [(0, 0)], 'jaw': [(0, 0)],
           'b:tail3:x': [(0, 0)], 'yaw': [(0, 0)]}
    for i in range(n):
        h = H + i * 0.75
        up = h - 0.45
        out['tailp'] += [(up, 70), (h - 0.08, 74), (h, -24), (h + 0.18, -16)]
        out['b:tail3:x'] += [(up, 40), (h, -30)]
        out['lean'] += [(up, -10), (h, 12)]
        out['crouch'] += [(up, 4), (h, 8)]
        out['neck'] += [(up, 10), (h, 30)]
        out['hipz'] += [(up, 4 - i * step), (h, -4 - i * step)]
        out['jaw'] += [(h - 0.05, 30), (h + 0.2, 8)]
        out['yaw'] += [(up, (8 if i % 2 else -8)), (h, 0)]
    end = H + (n - 1) * 0.75
    for k in out:
        out[k] = sorted(out[k]) + [(end + 0.6, 0), (L - 0.05, 0)]
    out['lf_z'] = B((0, 0), (H - 0.3, 0), (end, -step * (n - 1)), (L - 0.3, 0)) if step else B((0, 0))
    out['rf_z'] = out['lf_z']
    return out


def spike_flick(H, L, high=False):
    """It rears, coils the tail up over its back, and whips it forward (or straight up, when high) flicking spikes off it (the spikes are
    NargacugaMoves' own bullets)."""
    return {'tailp': B((0, 0), (H - 0.45, 60), (H - 0.1, 66), (H, 10 if not high else 40), (H + 0.25, 4), (L - 0.2, 0)),
            'b:tail3:x': B((0, 0), (H - 0.45, 40), (H, -20 if not high else -60), (L - 0.2, 0)),
            'b:spikes1:x': B((0, 0), (H - 0.3, -20), (H, 10), (L - 0.2, 0)),
            'lean': B((0, 0), (H - 0.45, -10 if not high else -16), (H, 6), (L - 0.2, 0)),
            'crouch': B((0, 0), (H - 0.45, 4), (H, 2), (L - 0.2, 0)), 'neck': B((0, 0), (H - 0.45, -6), (H, 14), (L - 0.2, 0)),
            'jaw': B((0, 0), (H - 0.2, 14), (H, 30), (H + 0.4, 6), (L - 0.2, 0)),
            'b:rightwingblade1:z': B((0, 0), (H - 0.45, -20), (H + 0.3, -20), (L - 0.2, 0)), 'b:leftwingblade1:z': B((0, 0), (H - 0.45, 20), (H + 0.3, 20), (L - 0.2, 0))}


def tail_stab(H, L):
    """The tail arched over its shoulder and driven forward past its head like a scorpion's sting at what stands before it."""
    return {'tailp': B((0, 0), (H - 0.4, 64), (H - 0.05, 70), (H, 40), (H + 0.3, 36), (L - 0.2, 0)),
            'b:tail2:x': B((0, 0), (H - 0.4, 30), (H, 52), (L - 0.2, 0)), 'b:tail3:x': B((0, 0), (H - 0.4, 20), (H, 40), (L - 0.2, 0)),
            'tail': B((0, 0), (H - 0.4, 6), (H, -4), (L - 0.2, 0)), 'lean': B((0, 0), (H - 0.4, -4), (H, 8), (L - 0.2, 0)),
            'neck': B((0, 0), (H - 0.4, 12), (H, 22), (L - 0.2, 0)), 'yaw': B((0, 0), (H - 0.4, -18), (H, -24), (L - 0.2, 0)),
            'crouch': B((0, 0), (H, 6), (L - 0.2, 0)), 'jaw': B((0, 0), (H, 26), (L - 0.2, 0))}


def tail_lash_back(H, L):
    """For whoever stands behind: a hard sideways lash of the tail, the hips swinging into it."""
    return {'tail': B((0, 0), (H - 0.35, -30), (H, 40), (H + 0.25, 46), (L - 0.15, 0)), 'twist': B((0, 0), (H - 0.35, 12), (H, -20), (L - 0.2, 0)),
            'roll': B((0, 0), (H, -8), (L - 0.2, 0)), 'yaw': B((0, 0), (H - 0.35, 20), (H, 34), (L - 0.2, 0)),
            'crouch': B((0, 0), (H, 4), (L - 0.2, 0)), 'tailp': B((0, 0), (H - 0.3, 6), (H, -2), (L - 0.2, 0))}


def pounce(H, L):
    """Crouched (the haunches wiggling), it springs: the hind legs drive, the fore legs reach out, blades flared, and it lands on its prey
    raking both blades down."""
    up = H - 0.45
    wig = [(0.1 + k * 0.08, (6 if k % 2 == 0 else -6)) for k in range(int((up - 0.2) / 0.08))]
    return {'crouch': B((0, 0), (up - 0.15, 9), (up + 0.08, -6), (H - 0.02, -2), (H + 0.06, 9), (H + 0.4, 4), (L - 0.2, 0)),
            'lean': B((0, 0), (up - 0.15, 8), (up + 0.1, -10), (H - 0.1, 4), (H + 0.05, 14), (L - 0.2, 0)),
            'b:body:y': B((0, 0), *wig, (up, 0)),
            'lf_y': B((0, 0), (up + 0.05, 0), (up + 0.2, 18), (H - 0.06, 8), (H, 0)), 'rf_y': B((0, 0), (up + 0.05, 0), (up + 0.2, 18), (H - 0.06, 8), (H, 0)),
            'lf_z': B((0, 0), (up + 0.2, -14), (H, -8), (L - 0.3, -8), (L - 0.1, 0)), 'rf_z': B((0, 0), (up + 0.2, -14), (H, -8), (L - 0.3, -8), (L - 0.1, 0)),
            'lh_y': B((0, 0), (up + 0.08, 0), (up + 0.25, 10), (H - 0.05, 0)), 'rh_y': B((0, 0), (up + 0.08, 0), (up + 0.25, 10), (H - 0.05, 0)),
            'b:rightwingblade1:z': B((0, 0), (up, -36), (H, -6), (L - 0.2, 0)), 'b:leftwingblade1:z': B((0, 0), (up, 36), (H, 6), (L - 0.2, 0)),
            'neck': B((0, 0), (up - 0.15, 14), (up + 0.15, -14), (H, 26), (L - 0.2, 0)), 'jaw': B((0, 0), (up, 20), (H, 50), (H + 0.4, 8), (L - 0.2, 0)),
            'tailp': B((0, 0), (up - 0.15, 10), (up + 0.2, 20), (H, -6), (L - 0.2, 0))}


def hop(L, d, back=False):
    """A hop (BeastKit's HOP or a push moves the body): crouch, spring off all four, tucked in the air, land soft and low, already facing it."""
    a = 0.25
    return {'crouch': B((0, 0), (a - 0.1, 7), (a + 0.05, -4), (a + 0.35, -2), (a + 0.45, 8), (L - 0.2, 0)),
            'roll': B((0, 0), (a, 10 * d), (a + 0.4, 6 * d), (L - 0.2, 0)), 'twist': B((0, 0), (a, -8 * d), (L - 0.2, 0)),
            'lean': B((0, 0), (a, -6 if back else 4), (a + 0.45, 6), (L - 0.2, 0)),
            'lf_y': B((0, 0), (a + 0.05, 0), (a + 0.15, 12), (a + 0.4, 4), (a + 0.45, 0)), 'rf_y': B((0, 0), (a + 0.05, 0), (a + 0.15, 12), (a + 0.4, 4), (a + 0.45, 0)),
            'lh_y': B((0, 0), (a + 0.08, 0), (a + 0.2, 10), (a + 0.42, 3), (a + 0.47, 0)), 'rh_y': B((0, 0), (a + 0.08, 0), (a + 0.2, 10), (a + 0.42, 3), (a + 0.47, 0)),
            'tail': B((0, 0), (a + 0.1, -24 * d), (a + 0.5, 10 * d), (L, 0)), 'tailp': B((0, 0), (a + 0.1, 14), (L - 0.2, 0)),
            'neck': B((0, 0), (a, 6), (L - 0.2, 0)), 'yaw': B((0, 0), (a, -14 * d), (L - 0.2, 0))}


def backflip(H, L):
    """Shadow Backflip: it rears and throws itself over backward, the tail sweeping over and slamming down in front as it turns; it lands on
    its feet facing its prey (a flip turns about the body's middle: the root is lifted to match, ANIMATION_STYLE 7)."""
    up = H - 0.5
    return {'rootpitch': B((0, 0), (up, 0), (H - 0.1, -200), (H + 0.25, -360)), 'rooty': B((0, 0), (up, 0), (H - 0.2, 36), (H + 0.25, 0)),
            'crouch': B((0, 0), (up - 0.15, 8), (up, -4), (H + 0.25, 8), (L - 0.2, 0)),
            'tailp': B((0, 0), (up, 20), (H - 0.1, -20), (H, -24), (L - 0.2, 0)), 'neck': B((0, 0), (up, -20), (H, 20), (L - 0.2, 0)),
            'lf_y': B((0, 0), (up, 0), (up + 0.1, 10), (H + 0.2, 4), (H + 0.25, 0)), 'rf_y': B((0, 0), (up, 0), (up + 0.1, 10), (H + 0.2, 4), (H + 0.25, 0)),
            'jaw': B((0, 0), (H, 30), (L - 0.2, 0))}


def stomp_paws(H, L):
    """For whoever hugs its legs: it rears its fore body and slams both fore paws down together beside its chest."""
    return {'lf_y': B((0, 0), (H - 0.35, 20), (H, 0)), 'rf_y': B((0, 0), (H - 0.35, 20), (H, 0)), 'lf_z': B((0, 0), (H - 0.35, 6), (H, 4), (L - 0.3, 0)),
            'rf_z': B((0, 0), (H - 0.35, 6), (H, 4), (L - 0.3, 0)), 'lean': B((0, 0), (H - 0.35, -14), (H, 10), (L - 0.3, 0)),
            'crouch': B((0, 0), (H - 0.35, 2), (H, 7), (L - 0.3, 0)), 'neck': B((0, 0), (H - 0.35, 20), (H, 40), (L - 0.3, 0)),
            'jaw': B((0, 0), (H, 30), (L - 0.3, 0)), 'tailp': B((0, 0), (H - 0.35, 10), (H, -6), (L - 0.3, 0))}


def belly_roll(H, L):
    """It throws itself onto its side and rolls over whoever is under it, legs raking, and back up (the roll about its length)."""
    return {'rootroll': B((0, 0), (H - 0.35, -20), (H, 90), (H + 0.35, 180), (H + 0.7, 270), (H + 1.0, 360)),
            'rooty': B((0, 0), (H - 0.35, 2), (H, 16), (H + 0.35, 24), (H + 0.7, 16), (H + 1.0, 0)),
            'crouch': B((0, 0), (H - 0.35, 6), (H + 1.0, 6), (L - 0.2, 0)), 'neck': B((0, 0), (H, 20), (H + 1.0, 20), (L - 0.2, 0)),
            'tail': B((0, 0), (H, 20), (H + 1.0, -10), (L, 0)), 'jaw': B((0, 0), (H, 30), (L - 0.2, 0))}


def lunge_bite(H, L):
    return {'hipz': B((0, 0), (H - 0.3, 6), (H - 0.03, -14), (H + 0.3, -12), (L - 0.4, 0)), 'lean': B((0, 0), (H - 0.3, -8), (H, 16), (L - 0.4, 0)),
            'neck': B((0, 0), (H - 0.3, -16), (H, 30), (L - 0.3, 0)), 'jaw': B((0, 0), (H - 0.3, 20), (H - 0.06, 70), (H + 0.04, 6), (L - 0.2, 0)),
            'crouch': B((0, 0), (H - 0.3, 6), (H, 2), (L - 0.3, 0)), 'lf_z': B((0, 0), (H - 0.2, 0), (H, -12), (L - 0.5, -12), (L - 0.3, 0)),
            'rf_z': B((0, 0), (H - 0.15, 0), (H + 0.05, -12), (L - 0.5, -12), (L - 0.3, 0)),
            'lf_y': B((0, 0), (H - 0.2, 0), (H - 0.1, 10), (H, 0)), 'rf_y': B((0, 0), (H - 0.15, 0), (H - 0.05, 10), (H + 0.05, 0)),
            'tail': B((0, 0), (H, 14), (L, 0)), 'tailp': B((0, 0), (H, 8), (L - 0.3, 0))}


def shadow_spiral(L, hits):
    """Ultra: a blur of zigzag dashes round its prey (NargacugaMoves pushes it from side to side), a blade slash on each pass, eyes trailing."""
    out = {'crouch': [(0, 0)], 'roll': [(0, 0)], 'twist': [(0, 0)], 'yaw': [(0, 0)], 'b:rightwingblade1:z': [(0, 0)], 'b:leftwingblade1:z': [(0, 0)],
           'rf_y': [(0, 0)], 'lf_y': [(0, 0)], 'lean': [(0, 0)], 'tail': [(0, 0)], 'jaw': [(0, 0)]}
    for i, h in enumerate(hits):
        d = 1 if i % 2 == 0 else -1
        f = 'rf' if d > 0 else 'lf'
        out['crouch'] += [(h - 0.2, 7), (h, 3)]
        out['roll'] += [(h - 0.15, 14 * d), (h, -10 * d)]
        out['twist'] += [(h - 0.15, -14 * d), (h, 16 * d)]
        out['yaw'] += [(h - 0.15, -16 * d), (h, 16 * d)]
        out['b:%swingblade1:z' % ('right' if d > 0 else 'left')] += [(h - 0.2, -36 * d), (h, -6 * d)]
        out[f + '_y'] += [(h - 0.2, 16), (h, 0)]
        out['lean'] += [(h - 0.2, -4), (h, 10)]
        out['tail'] += [(h + 0.05, -26 * d)]
        out['jaw'] += [(h, 24)]
    for k in out:
        out[k] = sorted(out[k]) + [(hits[-1] + 0.4, 0), (L - 0.1, 0)]
    return out


def ambush(L, vanish, strike):
    """Ultra: it sinks low and still, vanishes (NargacugaMoves: invisible, smoke), and at `strike` explodes out of nothing in a pounce from
    behind its prey, both blades raking."""
    p = pounce(strike, L)
    p['crouch'] = B((0, 0), (vanish - 0.4, 10), (vanish, 12), (strike - 0.5, 12), (strike - 0.3, 9), (strike - 0.22, -6), (strike - 0.02, -2), (strike + 0.06, 9), (L - 0.2, 0))
    p['neck'] = B((0, 0), (vanish - 0.4, 18), (vanish, 22), (strike - 0.3, 14), (strike, 26), (L - 0.2, 0))
    return p


def cyclone(H, L):
    """Ultra: up on its hind legs, both blades out wide, it turns twice (the entity spun by the move), the tail streaming; it drops back down."""
    s = spin_cut(H, L, turns=2)
    s['lean'] = B((0, 0), (H - 0.4, -26), (H, -30), (H + 2.4, -30), (L - 0.3, 0))
    s['lf_y'] = B((0, 0), (H - 0.4, 22), (H + 2.4, 22), (L - 0.3, 0))
    s['rf_y'] = B((0, 0), (H - 0.4, 22), (H + 2.4, 22), (L - 0.3, 0))
    s['crouch'] = B((0, 0), (H - 0.4, -2), (H + 2.4, -2), (L - 0.3, 0))
    return s


def wild_assault(L):
    """Its own Wild Assault (the original's procedure moves it: hops at 0.75, 1.25, 4.25, 5.25 s and slashes): coiled, it hops side to side
    slashing on each landing, then a last overhead tail slam."""
    hits = [0.75, 1.25, 2.25, 3.75, 4.5]
    s = shadow_spiral(L, hits[:4])
    t = tail_slam(5.0, L)
    for k, v in t.items():
        if k in s:
            s[k] = sorted([x for x in s[k] if x[0] < 4.4] + [x for x in v if x[0] >= 4.4])
        else:
            s[k] = v
    return s


SRC_GEO = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'refs/rig_src/nargacugaremaster.geo.json')   # the model before tools/rerig.py
KEEP = ['nargaattack1', 'nargaattack2', 'nargaattack3', 'nargaattack4', 'nargaattack5', 'nargawildassault', 'leap', 'nargaroar', 'sleep', 'spawn',
        'death']   # the source's own: dynamic and right (BEAST_PLAYBOOK 1b): kept, retargeted onto the re-rig
TRAIL = {'slash': ('nargaattack1', ['specialfx5'], 1.4), 'sweep': ('nargaattack2', ['specialfx2', 'specialfx3', 'specialfx4', 'specialfx5'], 2.05),
         'slam': ('nargaattack3', ['specialfx1', 'specialfx4'], 2.5)}   # (source clip, trail bones, the moment it flashes)


def more(beats, **extra):
    """A move's beats with more on top (the full-range keys: rear-ups, lunges, leaps, turns, windmills)."""
    out = dict(beats)
    for k, v in extra.items():
        out[k.replace('__', ':')] = v
    return out


def with_trail(c, src, kind, hit, length):
    """The source's painted trail for this kind of blow, laid onto ours at our hit."""
    clip, bones, at = TRAIL[kind]
    s = src.get(clip + '_src', src.get(clip))
    for b, chs in br.shift_tracks(s, bones, hit - at, length).items():
        c.bones[b] = chs
    return c


def attacks(src):
    a = {}
    for name in KEEP:   # the source's own, made to look exactly the same on the re-rigged model
        a[name] = br.retarget(SRC_GEO, GEO, src.get(name + '_src', src[name]), ['body', 'neck', 'head'])
    a['g_death'] = a['death']
    # the kit's own, at the source's range: rear-ups, in-clip lunges and leaps, whole-body turns, windmilling arms, its trails
    L, H = 1.8, 0.8
    sl = more(slash(H, L, 1), rear=B((0, 0), (H - 0.4, 34), (H - 0.06, 12), (H + 0.1, 0), (L, 0)),
              rootz=B((0, 0), (H - 0.4, 6), (H, -34), (H + 0.3, -30), (L - 0.15, 0)),
              b__lowerrightarm__x=B((0, 0), (H - 0.4, -110), (H, 140), (H + 0.15, 160), (L - 0.2, 0)),
              b__rightarm__x=B((0, 0), (H - 0.4, -60), (H, 50), (L - 0.2, 0)))
    a['blade_slash_r'] = with_trail(br.act(N, L, sl), src, 'slash', H, L)
    a['blade_slash_l'] = with_trail(br.act(N, L, br.mirror(sl, SWAP)), src, 'slash', H, L)
    L, H = 2.4, 0.75
    db = more(slash(H, L, 1, double=True), rear=B((0, 0), (H - 0.4, 30), (H, 6), (H + 0.35, 24), (H + 0.5, 0), (L, 0)),
              rootz=B((0, 0), (H, -26), (H + 0.35, -52), (H + 0.7, -46), (L - 0.15, 0)),
              b__lowerrightarm__x=B((0, 0), (H - 0.4, -110), (H, 150), (L - 0.2, 0)),
              b__lowerleftarm__x=B((0, 0), (H - 0.05, -110), (H + 0.35, 150), (L - 0.2, 0)))
    a['double_blade'] = with_trail(br.act(N, L, db), src, 'slash', H + 0.35, L)
    for nm, d in (('hop_l', -1), ('hop_r', 1)):   # its blur: up off all fours, the body flung sideways in the air and rolling, tail streaming
        a[nm] = br.act(N, 1.2, more(hop(1.2, d), rooty=B((0, 0), (0.3, 0), (0.5, 22), (0.7, 0)), rootroll=B((0, 0), (0.3, 0), (0.5, 28 * d), (0.75, 0)),
                                    rootyaw=B((0, 0), (0.5, -20 * d), (1.0, 0))))
    L, H = 2.0, 0.85
    a['tail_stab'] = br.act(N, L, more(tail_stab(H, L), rear=B((0, 0), (H - 0.4, 18), (H, -6), (L - 0.2, 0)),
                                       rootz=B((0, 0), (H - 0.4, 8), (H, -28), (L - 0.2, 0)), rootyaw=B((0, 0), (H - 0.4, -14), (H, 6), (L - 0.2, 0))))
    L, H = 1.8, 0.75
    a['tail_lash_back'] = with_trail(br.act(N, L, more(tail_lash_back(H, L), rootyaw=B((0, 0), (H - 0.35, 30), (H, -70), (H + 0.3, -80), (L - 0.15, 0)),
                                                     rooty=B((0, 0), (H - 0.3, 0), (H - 0.1, 8), (H + 0.1, 0)))), src, 'sweep', H, L)
    L, H = 2.4, 1.0
    a['pounce'] = br.act(N, L, more(pounce(H, L), rooty=B((0, 0), (H - 0.5, 0), (H - 0.25, 30), (H - 0.02, 4), (H, 0)),
                                    rear=B((0, 0), (H - 0.55, 0), (H - 0.42, 26), (H - 0.2, -10), (H, -6), (L - 0.2, 0))))
    L, H = 2.6, 1.2
    a['tail_spike_fan'] = br.act(N, L, more(spike_flick(H, L), rear=B((0, 0), (H - 0.5, 40), (H - 0.1, 46), (H + 0.1, 8), (L - 0.2, 0))))
    L, H = 1.9, 0.9
    a['stomp_paws'] = with_trail(br.act(N, L, more(stomp_paws(H, L), rear=B((0, 0), (H - 0.45, 58), (H - 0.12, 62), (H, 0), (L, 0)),
                                                   rootz=B((0, 0), (H - 0.45, 4), (H, -10), (L - 0.2, 0)))), src, 'slam', H, L)
    L, H = 2.6, 0.9
    a['belly_roll'] = br.act(N, L, more(belly_roll(H, L), rootz=B((0, 0), (H, -20), (H + 1.0, -40), (L - 0.2, 0))))
    L, H = 2.2, 0.48 * 2.2
    a['g_lunge_bite'] = br.act(N, L, more(lunge_bite(H, L), rootz=B((0, 0), (H - 0.3, 8), (H, -40), (H + 0.3, -36), (L - 0.2, 0)),
                                         rear=B((0, 0), (H - 0.3, 16), (H, -4), (L - 0.2, 0))))
    L, H = 2.8, 0.55 * 2.8
    a['g_tail_slam'] = with_trail(br.act(N, L, more(tail_slam(H, L), rear=B((0, 0), (H - 0.5, 36), (H - 0.1, 40), (H, -8), (H + 0.3, 0), (L, 0)),
                                                    rooty=B((0, 0), (H - 0.5, 6), (H - 0.1, 10), (H, 0)))), src, 'slam', H, L)
    a['g_flip_slam'] = with_trail(br.act(N, 2.4, backflip(0.62 * 2.4, 2.4)), src, 'slam', 0.62 * 2.4, 2.4)
    # ultras
    hits = [0.7, 1.25, 1.8, 2.35]
    sp = more(shadow_spiral(3.4, hits), rootx=B((0, 0), *[(h, (34 if i % 2 == 0 else -34)) for i, h in enumerate(hits)], (3.2, 0)),
              rootz=B((0, 0), *[(h, -14 - 10 * i) for i, h in enumerate(hits)], (3.2, 0)),
              rootyaw=B((0, 0), *[(h, (40 if i % 2 == 0 else -40)) for i, h in enumerate(hits)], (3.2, 0)),
              rooty=B((0, 0), *sum([[(h - 0.18, 12), (h, 0)] for h in hits], []), (3.4, 0)))
    c = br.act(N, 3.4, sp)
    for h in hits:
        with_trail(c, src, 'slash', h, 3.4) if h == hits[0] else None
    a['shadow_spiral'] = c
    gb = more(tail_slam(1.0, 3.6, n=3, step=8), rear=B((0, 0), (0.55, 34), (1.0, -6), (1.3, 30), (1.75, -6), (2.05, 30), (2.5, -6), (3.3, 0)),
              rootz=B((0, 0), (1.0, -12), (1.75, -26), (2.5, -40), (3.4, 0)))
    a['guillotine_barrage'] = with_trail(br.act(N, 3.6, gb), src, 'slam', 2.5, 3.6)
    a['spike_rain'] = br.act(N, 2.8, more(spike_flick(1.3, 2.8, high=True), rear=B((0, 0), (0.6, 70), (1.2, 82), (1.4, 60), (2.2, 0))))
    am = more(ambush(3.6, 0.8, 2.4), rooty=B((0, 0), (2.0, 0), (2.18, 34), (2.38, 4), (2.4, 0)), rootz=B((0, 0), (2.0, 30), (2.4, -10), (3.4, 0)),
              rootyaw=B((0, 0), (1.9, 180), (2.0, 160), (2.4, 0)))
    a['silent_ambush'] = br.act(N, 3.6, am)
    cy = more(cyclone(1.0, 4.0), rear=B((0, 0), (0.6, 70), (1.0, 76), (3.4, 76), (3.8, 0)),
              rootyaw=B((0, 0), (1.0, 0), (3.4, 720)), rootz=B((0, 0), (1.0, 0), (3.4, -40), (3.9, 0)))
    a['blade_cyclone'] = with_trail(br.act(N, 4.0, cy), src, 'sweep', 2.2, 4.0)
    return a


def build():
    src = json.load(open(ANIM))['animations']
    clips = {}
    clips.update(movement())
    clips.update(idles())
    clips.update(environment())
    clips.update(reactions())
    clips.update(hunt())
    clips.update(attacks(src))
    clips['sleep'] = clips['g_sleep']
    return clips


if __name__ == '__main__':
    clips = build()
    br.check(N, clips, ['walk', 'g_trot', 'g_gallop', 'run', 'g_prowl'])
    if '--check' in sys.argv:
        sys.exit(0)
    keep = {'nargaattack1', 'nargaattack2', 'nargaattack3', 'nargaattack4', 'nargaattack5', 'nargawildassault', 'leap', 'nargaroar', 'sleep', 'idle',
            'walk', 'run', 'death', 'spawn'}
    n = br.write(ANIM, clips, keep_names=keep, hidden=FX)
    print('wrote %d clips to %s' % (n, ANIM))
