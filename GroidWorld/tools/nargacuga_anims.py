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
LEGS[2].kind = LEGS[3].kind = 'fore3'   # round 2: the fore legs in 3D, tucked under the shoulders, elbows high and back
for _l in LEGS[2:]:   # home (radians, the right leg's; mirrored for the left): shoulder x spin, y swing, z tuck; elbow x, z
    _l.tuck, _l.reach, _l.wrist_y, _l.stiff, _l.home = 28.0, -2.0, 10.0, 1.5, (0.0, 0.0, -0.35, 0.0, 0.25)
N = br.Beast(GEO, 1.0, LEGS,   # its original size (owner, 2026-11-14): BeastScale.of(Nargacuga) = 1.0
              'body', 'chest', ['neck', 'neck2'], 'head', 'jaw', ['tail', 'tail_b', 'tail2', 'tail2_b', 'tail3'], pelvis='hips')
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
    m['walk'] = br.gait(N, 1.5, WALK, 0.66, 8, WALK_SEQ, bob=1.2, roll=3, tail_amp=4, tail_lift=2, spine=5)
    m['g_prowl'] = br.gait(N, 2.2, WALK * 0.6, 0.74, 5, WALK_SEQ, drop=7, bob=0.6, roll=2, head_low=10, tail_amp=2, tail_lift=-2, spine=4)
    m['g_trot'] = br.gait(N, 0.75, WALK * 1.8, 0.5, 10, TROT_SEQ, drop=1, lean=2, bob=1.6, roll=3, head_low=4, tail_amp=3, spine=3)
    m['g_gallop'] = br.gait(N, 0.52, WALK * 2.9, 0.36, 13, GALLOP_SEQ, drop=2, lean=4, bob=2.6, roll=2, head_low=8, tail_amp=2, tail_lift=3, flex=10, spine=2)
    m['run'] = br.gait(N, 0.36, 13.0, 0.27, 16, BOUND_SEQ, drop=2, lean=6, bob=2.4, roll=1.5, head_low=12, tail_amp=1.5, tail_lift=5, flex=15, fore_duty=0.72)
    m['g_back'] = br.gait(N, 1.7, WALK * 0.7, 0.66, 7, WALK_SEQ, back=True, drop=3, lean=-2, head_low=6, tail_amp=4, tail_lift=4)
    for name, d in (('g_strafe_l', -1), ('g_strafe_r', 1)):   # its side hop-step: low, sliding sideways, watching what it circles
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -18 * d)
            c.add('tail', 'rotation', t, 1, 8 * d)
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
    yaw = ease_keys([(0, 0), (1.5, 18), (3.5, 18), (5, -14), (7, -14), (8, 0)], t)
    br_ = br.stand(N, c, t, crouch=1, shift=shift, bend=0.35 * yaw, arch=2)
    br.look(N, c, t, yaw, -6 + 1.5 * br_)
    br.tail_sway(N, c, t, 3.0, rate=0.15, lift=1)
    c.add('tail3', 'rotation', t, 1, 22 * math.sin(2 * math.pi * 0.9 * t))   # the tail tip: never still
    c.add('jaw', 'rotation', t, 0, 1 + max(0, br_))


def idle_look(c, t, p):
    yaw = ease_keys([(0, 0), (0.6, 40), (2.2, 40), (2.6, 0), (4.6, 0), (5.2, -42), (6.6, -42), (7.2, 0)], t)
    br.stand(N, c, t, crouch=ease_keys([(0, 0), (2, 0), (2.4, 4), (4.6, 4), (5, 0)], t), bend=0.45 * yaw)
    pitch = ease_keys([(0, 0), (0.6, 4), (2.4, -30), (4.6, -30), (5.2, 6), (6.6, 14), (7.2, 0)], t)   # a sound up, a thing at its feet
    br.look(N, c, t, yaw, pitch, roll=-yaw * 0.2)
    br.tail_sway(N, c, t, 3.5)
    c.add('tail3', 'rotation', t, 1, 18 * math.sin(2 * math.pi * 1.1 * t))


def idle_sniff(c, t, p):
    down = ease_keys([(0, 0), (1.2, 1), (4.8, 1), (6, 0)], t)
    br.stand(N, c, t, crouch=4 * down, lean=6 * down, arch=8 * down, bend=10 * math.sin(2 * math.pi * 0.3 * t) * down)
    sw = 12 * math.sin(2 * math.pi * 0.3 * t) * (1 if 1.4 < t < 4.6 else 0)
    br.look(N, c, t, sw, -40 * down + 3 * math.sin(2 * math.pi * 3 * t) * down)
    br.tail_sway(N, c, t, 3, lift=4 * down)


def idle_groom(c, t, p):
    """A cat's: it lifts its right fore paw, licks it with quick nods, then shakes its whole body down to the tail."""
    lift = ease_keys([(0, 0), (0.8, 1), (3.4, 1), (4.0, 0)], t)
    br.stand(N, c, t, crouch=2, shift=-0.6 * lift, feet={'rf': (24 * lift, -10 * lift, -10 * lift)}, bend=22 * lift, arch=8 * lift)
    lick = 6 * math.sin(2 * math.pi * 3.0 * t) * (1 if 1.0 < t < 3.2 else 0)
    br.look(N, c, t, 22 * lift, -34 * lift + lick, roll=10 * lift)
    c.add('jaw', 'rotation', t, 0, 8 * lift * (0.5 + 0.5 * math.sin(2 * math.pi * 3.0 * t)))
    env = ease_keys([(0, 0), (4.2, 0), (4.4, 1), (5.4, 1), (5.9, 0), (6, 0)], t)
    sh = math.sin(2 * math.pi * 3.4 * t)
    c.add('chest', 'rotation', t, 2, 12 * sh * env)
    c.add('body', 'rotation', t, 2, 8 * sh * env)
    br.tail_sway(N, c, t, 3 + 10 * env, rate=0.15 + 2.5 * env)


def idle_pant(c, t, p):        # fight: crouched to spring, the pre-pounce haunch wiggle, tail tip twitching
    br_ = br.stand(N, c, t, crouch=7, breathe=2, rate=2, lean=4, arch=6)
    wig = math.sin(2 * math.pi * 2.6 * t) * ease_keys([(0, 0), (1.0, 0), (1.3, 1), (2.6, 1), (2.9, 0)], t)
    c.add('hips', 'rotation', t, 1, 12 * wig)
    c.add('hips', 'rotation', t, 2, 6 * wig)
    br.look(N, c, t, 0, -12 + 2 * br_)
    br.tail_sway(N, c, t, 3, rate=0.6, lift=-2)
    c.add('tail3', 'rotation', t, 1, 30 * math.sin(2 * math.pi * 1.8 * t))
    c.add('jaw', 'rotation', t, 0, 4 + 4 * max(0, -br_))


def idle_threat(c, t, p):      # fight: blades flared out, the tail raised over its back like a scorpion's, a hiss
    up = ease_keys([(0, 0), (0.6, 1), (3.0, 1), (3.6, 0)], t)   # side-on, back humped high like a cat's, blades out, tail over its back
    br.stand(N, c, t, crouch=-2 * up, lean=-3 * up, arch=26 * up, bend=-14 * up, feet={'lf': (0, 0, 8 * up), 'rf': (0, 0, 8 * up)})
    blades(c, t, 34 * up)
    for i, b in enumerate(N.tail):
        c.add(b, 'rotation', t, 0, (34 if i < 2 else 24) * up + 3 * math.sin(2 * math.pi * 0.8 * t - i * 0.5))
    br.look(N, c, t, 6 * math.sin(2 * math.pi * 0.4 * t), -4 * up)
    c.add('jaw', 'rotation', t, 0, 30 * ease_keys([(0, 0), (0.8, 0), (1.0, 1), (2.4, 1), (2.8, 0)], t))


def idle_lash(c, t, p):        # fight: the tail lashing in big travelling waves, spikes raised
    br.stand(N, c, t, crouch=4, breathe=1.5, rate=1.6, bend=-8 * math.sin(2 * math.pi * 0.9 * t))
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
    return {'bend': B((0, 0), (0.1, -24 * lat), (0.3, -16 * lat), (L - 0.1, 0)), 'curl': B((0, 0), (0.1, -12 * lat), (L - 0.1, 0)),
            'arch': B((0, 0), (0.1, 16 * max(fwd, 0) - 12 * max(-fwd, 0)), (L - 0.1, 0)),
            'hipz': B((0, 0), (0.12, 5 * fwd), (L - 0.1, 0)), 'lean': B((0, 0), (0.1, -10 * fwd), (L - 0.1, 0)),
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
        br_ = br.stand(N, c, t, crouch=5, shift=-0.7, breathe=2.4, rate=1.8, arch=10, bend=-8)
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
    sleep = br.retarget(SRC_GEO, GEO, src.get('sleep_src', src['sleep']), RETARGET)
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
    """A wing-blade slash (round 2, full range): the arm cocked high and out behind the shoulder (the elbow folded, the blade flared), the
    spine coiled away from the cut and the weight on the other fore leg; then the paw whipped forward, across and down through its front,
    the spine uncoiling into it (chest leading, hips following), the head chasing the blade, the tail flung the other way."""
    def arm(f, h, k=1.0):
        return {f + '_y': B((0, 0), (h - 0.42, 12 * k), (h - 0.2, 40 * k), (h - 0.06, 30 * k), (h + 0.06, 6), (h + 0.18, 0), (L - 0.3, 0)),
                f + '_x': B((0, 0), (h - 0.42, 6), (h - 0.2, 20 * k), (h - 0.04, 4), (h + 0.08, -18 * k), (h + 0.25, -12 * k), (L - 0.25, 0)),
                f + '_z': B((0, 0), (h - 0.42, 4), (h - 0.2, 10), (h - 0.04, -28 * k), (h + 0.08, -36 * k), (h + 0.3, -26 * k), (L - 0.25, 0)),
                f + '_r': B((0, 0), (h - 0.2, -35), (h, 30), (h + 0.2, 0))}
    f, o = ('rf', 'lf') if side > 0 else ('lf', 'rf')
    bl = 'rightwingblade1' if side > 0 else 'leftwingblade1'
    out = arm(f, H)
    out.update({
        'b:%s:z' % bl: B((0, 0), (H - 0.4, -40 * side), (H, -8 * side), (L - 0.2, 0)),
        'bend': B((0, 0), (H - 0.4, -18 * side), (H - 0.02, 20 * side), (H + 0.25, 14 * side), (L - 0.2, 0)),
        'curl': B((0, 0), (H - 0.4, 10 * side), (H, -12 * side), (L - 0.2, 0)),
        'arch': B((0, 0), (H - 0.4, 10), (H, -8), (H + 0.3, -4), (L - 0.2, 0)),
        'twist': B((0, 0), (H - 0.35, -10 * side), (H, 12 * side), (L - 0.2, 0)),
        'lean': B((0, 0), (H - 0.35, -6), (H, 8), (L - 0.2, 0)), 'hipz': B((0, 0), (H - 0.35, 4), (H, -8), (L - 0.3, 0)),
        'crouch': B((0, 0), (H - 0.35, 6), (H, 4), (L - 0.2, 0)), 'shift': B((0, 0), (H - 0.35, -0.8 * side), (H, 0.5 * side), (L - 0.2, 0)),
        'yaw': B((0, 0), (H - 0.4, -22 * side), (H, 26 * side), (H + 0.3, 18 * side), (L - 0.2, 0)),
        'neck': B((0, 0), (H - 0.4, -22), (H, 6), (L - 0.2, 0)), 'hroll': B((0, 0), (H - 0.4, 10 * side), (H, -14 * side), (L - 0.2, 0)),
        'jaw': B((0, 0), (H - 0.25, 30), (H, 48), (H + 0.4, 8), (L - 0.2, 0)),
        'tail': B((0, 0), (H - 0.35, 28 * side), (H + 0.05, -34 * side), (L, 0)), 'tailp': B((0, 0), (H - 0.35, 14), (H + 0.1, -4), (L - 0.2, 0))})
    if double:
        H2 = H + 0.35
        out.update(arm(o, H2))
        bo = 'leftwingblade1' if side > 0 else 'rightwingblade1'
        out['b:%s:z' % bo] = B((0, 0), (H2 - 0.4, 40 * side), (H2, 8 * side), (L - 0.2, 0))
        out['bend'] = B((0, 0), (H - 0.4, -18 * side), (H, 20 * side), (H2, -20 * side), (L - 0.2, 0))
        out['curl'] = B((0, 0), (H - 0.4, 10 * side), (H, -12 * side), (H2, 12 * side), (L - 0.2, 0))
        out['yaw'] = B((0, 0), (H - 0.4, -22 * side), (H, 26 * side), (H2, -26 * side), (L - 0.2, 0))
        out['tail'] = B((0, 0), (H - 0.35, 28 * side), (H + 0.05, -34 * side), (H2 + 0.05, 34 * side), (L, 0))
        out['shift'] = B((0, 0), (H - 0.35, -0.8 * side), (H, 0.8 * side), (H2, -0.6 * side), (L - 0.2, 0))
    return out


def spin_cut(H, L, turns=1, lunge=0):
    """Both blades flared, the paws flung out wide, it pivots on its hind legs and spins (BeastKit's SPIN turns the entity), bent hard into
    the turn (the spine a C, the head leading), the tail streaming flat behind."""
    spin = 14 * 1.7 / 20 * turns
    return {'b:rightwingblade1:z': B((0, 0), (H - 0.4, -44), (H + spin, -44), (L - 0.2, 0)), 'b:leftwingblade1:z': B((0, 0), (H - 0.4, 44), (H + spin, 44), (L - 0.2, 0)),
            'lf_y': B((0, 0), (H - 0.4, 16), (H + spin, 16), (L - 0.2, 0)), 'rf_y': B((0, 0), (H - 0.4, 16), (H + spin, 16), (L - 0.2, 0)),
            'lf_x': B((0, 0), (H - 0.4, 18), (H + spin, 18), (L - 0.2, 0)), 'rf_x': B((0, 0), (H - 0.4, 18), (H + spin, 18), (L - 0.2, 0)),
            'bend': B((0, 0), (H - 0.4, -18), (H, 26), (H + spin, 26), (H + spin + 0.3, -8), (L - 0.1, 0)),
            'curl': B((0, 0), (H, 12), (H + spin, 12), (L - 0.1, 0)),
            'twist': B((0, 0), (H - 0.4, -20), (H, 12), (H + spin, 12), (H + spin + 0.3, -6), (L - 0.1, 0)),
            'roll': B((0, 0), (H, 14), (H + spin, 14), (L - 0.1, 0)), 'crouch': B((0, 0), (H - 0.4, 6), (H + spin, 6), (L - 0.2, 0)),
            'lean': B((0, 0), (H - 0.4, -6), (H, 4), (L - 0.2, 0)), 'hipz': B((0, 0), (H, -4 * lunge), (L - 0.3, 0)),
            'yaw': B((0, 0), (H - 0.4, -20), (H, 30), (H + spin, 30), (L - 0.2, 0)),
            'tail': B((0, 0), (H - 0.4, 30), (H + 0.1, -14), (H + spin, -16), (H + spin + 0.4, 10), (L, 0)), 'tailp': B((0, 0), (H, 4), (L - 0.2, 0)),
            'jaw': B((0, 0), (H, 30), (H + spin, 24), (L - 0.2, 0)), 'neck': B((0, 0), (H, -6), (L - 0.2, 0))}


def tail_slam(H, L, n=1, step=0.0):
    """Its signature: the spine hollows and the tail coils up over its back like a scorpion's (the hips dropped, the chest up), then the
    spine snaps forward (a hump) and the tail is brought down overhead onto the ground in front, the head ducking under it; n slams."""
    keys = ('tailp', 'tail', 'lean', 'crouch', 'neck', 'hipz', 'jaw', 'b:tail3:x', 'b:tail2:x', 'yaw', 'arch', 'bend')
    out = {k: [(0, 0)] for k in keys}
    for i in range(n):
        h = H + i * 0.75
        up = h - 0.45
        out['tailp'] += [(up, 74), (h - 0.08, 78), (h, -26), (h + 0.18, -16)]
        out['b:tail2:x'] += [(up, 30), (h, -16)]
        out['b:tail3:x'] += [(up, 44), (h, -34)]
        out['arch'] += [(up, -20), (h, 22), (h + 0.2, 10)]
        out['lean'] += [(up, -8), (h, 10)]
        out['crouch'] += [(up, 6), (h, 9)]
        out['neck'] += [(up, -14), (h, 34)]
        out['hipz'] += [(up, 4 - i * step), (h, -4 - i * step)]
        out['jaw'] += [(h - 0.05, 34), (h + 0.2, 8)]
        out['yaw'] += [(up, (10 if i % 2 else -10)), (h, 0)]
        out['bend'] += [(up, (8 if i % 2 else -8)), (h, 0)]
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
    """The tail arched over its shoulder and driven forward past its head like a scorpion's sting: the spine hollowed to lift it, then
    humped to drive it, the head ducked aside out of its way."""
    return {'tailp': B((0, 0), (H - 0.4, 64), (H - 0.05, 70), (H, 40), (H + 0.3, 36), (L - 0.2, 0)),
            'b:tail2:x': B((0, 0), (H - 0.4, 30), (H, 52), (L - 0.2, 0)), 'b:tail3:x': B((0, 0), (H - 0.4, 20), (H, 40), (L - 0.2, 0)),
            'arch': B((0, 0), (H - 0.4, -18), (H, 22), (L - 0.2, 0)), 'bend': B((0, 0), (H - 0.4, 10), (H, -14), (L - 0.2, 0)),
            'tail': B((0, 0), (H - 0.4, 6), (H, -4), (L - 0.2, 0)), 'lean': B((0, 0), (H - 0.4, -4), (H, 8), (L - 0.2, 0)),
            'neck': B((0, 0), (H - 0.4, -10), (H, 26), (L - 0.2, 0)), 'yaw': B((0, 0), (H - 0.4, -18), (H, -40), (L - 0.2, 0)),
            'crouch': B((0, 0), (H, 6), (L - 0.2, 0)), 'jaw': B((0, 0), (H, 30), (L - 0.2, 0))}


def tail_lash_back(H, L):
    """For whoever stands behind: the spine bent hard one way to load the tail, then whipped the other so the tail lashes across behind it,
    the hips swinging into it, the head looking back along it."""
    return {'tail': B((0, 0), (H - 0.35, -32), (H, 42), (H + 0.25, 48), (L - 0.15, 0)), 'bend': B((0, 0), (H - 0.35, 20), (H, -24), (L - 0.2, 0)),
            'twist': B((0, 0), (H - 0.35, 12), (H, -20), (L - 0.2, 0)), 'curl': B((0, 0), (H, -12), (L - 0.2, 0)),
            'roll': B((0, 0), (H, -8), (L - 0.2, 0)), 'yaw': B((0, 0), (H - 0.35, 30), (H, 50), (L - 0.2, 0)),
            'crouch': B((0, 0), (H, 5), (L - 0.2, 0)), 'tailp': B((0, 0), (H - 0.3, 8), (H, -2), (L - 0.2, 0))}


def pounce(H, L):
    """Crouched with the haunches wiggling, it springs: the spine uncoils from a hump into a full stretch in the air (fore paws thrown far
    out ahead and spread, blades flared, hind legs trailing straight back, head reaching), then it lands on its prey compressing (the spine
    humped, the paws raking down and back), and gathers itself."""
    up = H - 0.45
    wig = [(0.1 + k * 0.08, (7 if k % 2 == 0 else -7)) for k in range(int((up - 0.2) / 0.08))]
    fore = dict(y=B((0, 0), (up - 0.05, 0), (up + 0.15, 26), (H - 0.08, 14), (H, 0)),
                z=B((0, 0), (up - 0.15, 6), (up + 0.15, -42), (H - 0.05, -36), (H + 0.15, -14), (L - 0.3, -8), (L - 0.1, 0)),
                x=B((0, 0), (up + 0.15, 12), (H, 6), (L - 0.2, 0)), r=B((0, 0), (up + 0.15, 30), (H, -20), (H + 0.25, 0)))
    hind = dict(y=B((0, 0), (up + 0.05, 0), (up + 0.22, 14), (H - 0.06, 4), (H, 0)), z=B((0, 0), (up + 0.05, 0), (up + 0.22, 30), (H - 0.1, 8), (H, 0)))
    out = {'crouch': B((0, 0), (up - 0.15, 12), (up + 0.08, -6), (H - 0.02, -2), (H + 0.06, 12), (H + 0.4, 5), (L - 0.2, 0)),
           'arch': B((0, 0), (up - 0.15, 14), (up + 0.12, -20), (H - 0.08, -14), (H + 0.08, 18), (H + 0.5, 6), (L - 0.2, 0)),
           'lean': B((0, 0), (up - 0.15, 8), (up + 0.1, -8), (H - 0.1, 4), (H + 0.05, 10), (L - 0.2, 0)),
           'b:hips:y': B((0, 0), *wig, (up, 0)), 'b:body:z': B((0, 0), *[(t, v * 0.5) for t, v in wig], (up, 0)),
           'b:rightwingblade1:z': B((0, 0), (up, -40), (H, -8), (L - 0.2, 0)), 'b:leftwingblade1:z': B((0, 0), (up, 40), (H, 8), (L - 0.2, 0)),
           'neck': B((0, 0), (up - 0.15, 18), (up + 0.15, -18), (H, 16), (H + 0.3, 8), (L - 0.2, 0)),
           'jaw': B((0, 0), (up, 24), (H, 58), (H + 0.4, 8), (L - 0.2, 0)),
           'tailp': B((0, 0), (up - 0.15, 14), (up + 0.2, 24), (H, -8), (L - 0.2, 0)), 'tail': B((0, 0), (up + 0.2, 0), (H + 0.1, 12), (H + 0.4, -8), (L, 0))}
    for leg, d in (('lf', fore), ('rf', fore), ('lh', hind), ('rh', hind)):
        for k, v in d.items():
            out['%s_%s' % (leg, k)] = v
    return out


def hop(L, d, back=False):
    """A hop (BeastKit's HOP or a push moves the body): the spine gathers, it springs off all four with the spine stretched and bent away
    from where it goes, paws drawn up, and lands soft and low, already facing it."""
    a = 0.25
    out = {'crouch': B((0, 0), (a - 0.1, 9), (a + 0.05, -4), (a + 0.35, -2), (a + 0.45, 10), (L - 0.2, 0)),
           'arch': B((0, 0), (a - 0.1, 12), (a + 0.1, -12), (a + 0.4, 4), (a + 0.5, 10), (L - 0.2, 0)),
           'bend': B((0, 0), (a, -16 * d), (a + 0.4, 10 * d), (L - 0.2, 0)), 'curl': B((0, 0), (a, 12 * d), (a + 0.4, 6 * d), (L - 0.2, 0)),
           'lean': B((0, 0), (a, -6 if back else 4), (a + 0.45, 6), (L - 0.2, 0)),
           'tail': B((0, 0), (a + 0.1, -28 * d), (a + 0.5, 12 * d), (L, 0)), 'tailp': B((0, 0), (a + 0.1, 16), (L - 0.2, 0)),
           'neck': B((0, 0), (a - 0.1, 8), (a + 0.15, -62), (a + 0.4, -10), (a + 0.5, 6), (L - 0.2, 0)),
           'yaw': B((0, 0), (a, -24 * d), (a + 0.4, 20 * d), (L - 0.2, 0)), 'hroll': B((0, 0), (a + 0.2, 14 * d), (a + 0.5, -8 * d), (L - 0.2, 0)),
           'jaw': B((0, 0), (a, 30), (a + 0.5, 44), (L - 0.2, 0))}
    for leg, (dy, dz) in (('lf', (14, 6)), ('rf', (14, 6)), ('lh', (12, -8)), ('rh', (12, -8))):
        out[leg + '_y'] = B((0, 0), (a + 0.05, 0), (a + 0.18, dy), (a + 0.4, 4), (a + 0.47, 0))
        out[leg + '_z'] = B((0, 0), (a + 0.05, 0), (a + 0.18, dz), (a + 0.45, 0))
        out[leg + '_x'] = B((0, 0), (a + 0.05, 0), (a + 0.25, 6 * d * (1 if leg[1] == 'f' else 0.5) * (1 if leg[0] == ('r' if d > 0 else 'l') else -1)), (a + 0.5, 0))
    return out


def backflip(H, L):
    """Shadow Backflip (full range): it sinks, throws its head back and springs; in the air the whole spine curls into a ball (the head
    tucked to its chest, all four paws drawn in, the tail whipping over), it turns a full circle backward and opens out to land on all fours
    facing its prey, the tail slamming down in front as it comes round."""
    up = H - 0.55
    tuck = (up + 0.12, H - 0.05)
    out = {'rootpitch': B((0, 0), (up, 0), (up + 0.25, -110), (H - 0.15, -270), (H + 0.12, -360)),
           'rooty': B((0, 0), (up, 0), (up + 0.25, 30), (H - 0.25, 44), (H - 0.05, 18), (H + 0.12, 0)),
           'rootz': B((0, 0), (up, 0), (H - 0.2, 14), (H + 0.12, 6), (L - 0.15, 0)),
           'crouch': B((0, 0), (up - 0.2, 12), (up, -6), (H + 0.12, 2), (H + 0.22, 12), (L - 0.3, 3), (L - 0.1, 0)),
           'arch': B((0, 0), (up - 0.2, 10), (up + 0.05, -22), (tuck[0], 30), (tuck[1], 32), (H + 0.12, -10), (H + 0.3, 12), (L - 0.2, 0)),
           'neck': B((0, 0), (up - 0.2, 20), (up + 0.05, -40), (tuck[0], 50), (tuck[1], 50), (H + 0.12, 10), (H + 0.3, 20), (L - 0.2, 0)),
           'jaw': B((0, 0), (up, 44), (tuck[1], 10), (H + 0.12, 50), (L - 0.2, 0)),
           'tailp': B((0, 0), (up - 0.2, -6), (up + 0.1, 40), (tuck[1] - 0.1, 70), (H + 0.12, -30), (H + 0.3, -20), (L - 0.2, 0)),
           'b:tail2:x': B((0, 0), (up + 0.1, 20), (tuck[1] - 0.1, 50), (H + 0.12, -20), (L - 0.2, 0)),
           'b:tail3:x': B((0, 0), (up + 0.1, 20), (tuck[1] - 0.1, 50), (H + 0.12, -40), (L - 0.2, 0)),
           'b:rightwingblade1:z': B((0, 0), (up, -30), (H + 0.12, -40), (L - 0.2, 0)), 'b:leftwingblade1:z': B((0, 0), (up, 30), (H + 0.12, 40), (L - 0.2, 0))}
    for leg, (dy, dz) in (('lf', (24, 18)), ('rf', (24, 18)), ('lh', (22, -20)), ('rh', (22, -20))):
        out[leg + '_y'] = B((0, 0), (up, 0), (tuck[0], dy), (tuck[1], dy), (H + 0.05, 6), (H + 0.12, 0))
        out[leg + '_z'] = B((0, 0), (up, 0), (tuck[0], dz), (tuck[1], dz), (H + 0.12, 0))
    return out


def stomp_paws(H, L):
    """For whoever hugs its legs: it rears its fore body high (the chest up, the spine hollowed), both fore paws raised and spread, and slams
    them down together beside its chest, the spine snapping into a hump and the head driving down after them."""
    return {'lf_y': B((0, 0), (H - 0.4, 44), (H - 0.06, 30), (H, 0)), 'rf_y': B((0, 0), (H - 0.4, 44), (H - 0.06, 30), (H, 0)),
            'lf_z': B((0, 0), (H - 0.4, -8), (H, -6), (L - 0.3, 0)), 'rf_z': B((0, 0), (H - 0.4, -8), (H, -6), (L - 0.3, 0)),
            'lf_x': B((0, 0), (H - 0.4, 14), (H, 4), (L - 0.3, 0)), 'rf_x': B((0, 0), (H - 0.4, 14), (H, 4), (L - 0.3, 0)),
            'arch': B((0, 0), (H - 0.4, -18), (H, 20), (H + 0.3, 8), (L - 0.3, 0)),
            'lean': B((0, 0), (H - 0.35, -10), (H, 8), (L - 0.3, 0)), 'crouch': B((0, 0), (H - 0.35, 0), (H, 9), (L - 0.3, 0)),
            'neck': B((0, 0), (H - 0.4, -28), (H, 30), (L - 0.3, 0)), 'jaw': B((0, 0), (H - 0.4, 50), (H, 30), (L - 0.3, 0)),
            'tailp': B((0, 0), (H - 0.35, 14), (H, -8), (L - 0.3, 0))}


def belly_roll(H, L):
    """It throws itself onto its side and rolls over whoever is under it: the spine curled, paws raking the air as it goes over, and back up."""
    out = {'rootroll': B((0, 0), (H - 0.35, -20), (H, 90), (H + 0.35, 180), (H + 0.7, 270), (H + 1.0, 360)),
           'rooty': B((0, 0), (H - 0.35, 2), (H, 16), (H + 0.35, 24), (H + 0.7, 16), (H + 1.0, 0)),
           'arch': B((0, 0), (H - 0.35, 6), (H, 24), (H + 1.0, 24), (H + 1.2, 0)), 'curl': B((0, 0), (H, 18), (H + 1.0, 18), (H + 1.2, 0)),
           'crouch': B((0, 0), (H - 0.35, 6), (H + 1.0, 6), (L - 0.2, 0)), 'neck': B((0, 0), (H, 30), (H + 1.0, 30), (L - 0.2, 0)),
           'tail': B((0, 0), (H, 30), (H + 1.0, -10), (L, 0)), 'jaw': B((0, 0), (H, 40), (L - 0.2, 0))}
    for i, leg in enumerate(('lf', 'rf', 'lh', 'rh')):
        out[leg + '_y'] = B((0, 0), (H - 0.1, 0), *[(H + k * 0.12 + i * 0.03, 22 if k % 2 else 6) for k in range(8)], (H + 1.05, 0))
        out[leg + '_z'] = B((0, 0), (H - 0.1, 0), *[(H + k * 0.12 + i * 0.03, -10 if k % 2 else 10) for k in range(8)], (H + 1.05, 0))
    return out


def lunge_bite(H, L):
    """A lunging bite: it rocks back onto its haunches (the spine humped, the head drawn in), then drives off the hind legs into a full
    stretch (the spine hollowed, the neck shot out, both fore paws stepping long), the jaws snapping shut at the end of the reach."""
    return {'hipz': B((0, 0), (H - 0.3, 8), (H - 0.03, -16), (H + 0.3, -12), (L - 0.4, 0)),
            'arch': B((0, 0), (H - 0.3, 16), (H, -16), (H + 0.3, -8), (L - 0.3, 0)),
            'lean': B((0, 0), (H - 0.3, -8), (H, 8), (L - 0.4, 0)),
            'neck': B((0, 0), (H - 0.3, 16), (H - 0.05, -14), (H + 0.1, 6), (L - 0.3, 0)),
            'jaw': B((0, 0), (H - 0.3, 20), (H - 0.06, 72), (H + 0.04, 4), (L - 0.2, 0)),
            'crouch': B((0, 0), (H - 0.3, 9), (H, 2), (L - 0.3, 0)),
            'lf_z': B((0, 0), (H - 0.22, 0), (H - 0.02, -24), (L - 0.5, -24), (L - 0.3, 0)), 'rf_z': B((0, 0), (H - 0.15, 0), (H + 0.05, -24), (L - 0.5, -24), (L - 0.3, 0)),
            'lf_y': B((0, 0), (H - 0.22, 0), (H - 0.12, 14), (H - 0.02, 0)), 'rf_y': B((0, 0), (H - 0.15, 0), (H - 0.05, 14), (H + 0.05, 0)),
            'lh_z': B((0, 0), (H - 0.2, 0), (H, 8), (L - 0.4, 0)), 'rh_z': B((0, 0), (H - 0.2, 0), (H, 8), (L - 0.4, 0)),
            'tail': B((0, 0), (H, 16), (L, 0)), 'tailp': B((0, 0), (H - 0.3, -6), (H, 12), (L - 0.3, 0))}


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


RETARGET = ['body', 'neck', 'head', 'rightleg', 'leftleg', 'tail', 'rightarm', 'leftarm']   # every source bone the re-rigs reparented (new bones rest at 0)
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


def snap(*poses):
    """Pose-to-pose (the Wild Assault's timing): [(t_in, t_out, value), ...] -> beats that hold each value from t_in to t_out and snap between."""
    out = [(0, 0)]
    for a, b, v in poses:
        out += [(a, v), (b, v)]
    return out


def shadow_passes(src):
    """Ultra, Shadow Spiral (after nargawildassault): it sinks and coils, springs aside and is gone; it is only glimpsed, four times, mid-dash
    at alternating sides of its prey (upside down, rolled, a blade out, a slash trail each time: NargacugaMoves dashes it across); the fifth
    time it is above, diving; it lands crushing low and rolls out of it."""
    L = 4.0
    passes = [0.85, 1.35, 1.85, 2.35]
    vis = [(0, 1), (0.5, 1), (0.56, 0)]
    for h in passes:
        vis += [(h - 0.07, 0), (h - 0.05, 1), (h + 0.07, 1), (h + 0.09, 0)]
    vis += [(2.7, 0), (2.72, 1), (L, 1)]
    beats = {'vis': vis,
             'crouch': B((0, 0), (0.3, 14), (0.45, 14), (0.52, -6), (2.95, -6), (3.0, 14), (3.3, 12), (3.9, 0)),
             'arch': B(*snap((0.3, 0.45, 18), (0.5, 0.55, -20), (2.75, 2.92, -22), (3.0, 3.3, 24)), (3.9, 0)),
             'b:hips:y': B((0, 0), *[(0.06 + k * 0.06, 9 if k % 2 else -9) for k in range(6)], (0.42, 0)),
             'jaw': B((0, 0), (0.2, 50), (0.45, 30), (2.75, 64), (3.05, 40), (3.6, 0)),
             'neck': B(*snap((0.3, 0.45, 16), (2.75, 2.92, -20), (3.0, 3.3, 40)), (3.9, 0)),
             'rooty': B((0, 0), (0.45, 0), (0.55, 24), (2.7, 160), (2.95, 4), (3.0, 0)),
             'rootpitch': B((0, 0), (2.68, 0), (2.7, -160), (2.95, -20), (3.0, 0)),
             'rootz': B((0, 0), (2.7, -60), (2.98, -20), (3.4, 20), (3.9, 0)),
             'rootroll': B((0, 0), (3.3, 0), (3.85, -360), (L, -360)),
             'b:rightwingblade1:z': B((0, 0), (0.3, -40), (3.3, -40), (3.8, 0)), 'b:leftwingblade1:z': B((0, 0), (0.3, 40), (3.3, 40), (3.8, 0)),
             'tailp': B((0, 0), (0.3, 30), (0.55, 10), (2.75, 60), (3.0, -20), (3.6, 0))}
    rx, rr, ry = [(0, 0)], [(0, 0)], [(0, 0)]
    for k, h in enumerate(passes):   # each glimpse: far out to one side, rolled into the dash, a fore paw flung out with its blade
        d = 1 if k % 2 == 0 else -1
        rx += [(h - 0.06, 70 * d), (h + 0.08, 70 * d)]
        rr += [(h - 0.06, 50 * d), (h + 0.08, 50 * d)]
        ry += [(h - 0.06, (-40 if k % 2 else 40)), (h + 0.08, (-40 if k % 2 else 40))]
        f = 'rf' if d > 0 else 'lf'
        for c, v in ((f + '_y', 30), (f + '_z', -36), (f + '_x', 18)):
            beats.setdefault(c, [(0, 0)])
            beats[c] += [(h - 0.06, v), (h + 0.08, v), (h + 0.1, 0)]
    beats['rootx'] = rx + [(2.6, 0)]
    beats['rootyaw'] = ry + [(2.6, 0)]
    beats['rootroll'] = rr + [(2.6, 0)] + beats['rootroll'][1:]
    for f in ('lf', 'rf'):   # the dive: both paws reaching down for it, blades first
        beats.setdefault(f + '_z', [(0, 0)])
        beats[f + '_z'] += [(2.75, -30), (2.95, -34), (3.05, -16), (3.6, 0)]
    beats = {k: sorted(v) for k, v in beats.items()}
    c = br.act(N, L, beats)
    for h in passes:
        with_trail(c, src, 'slash', h, L)
    HITS['shadow_spiral'] = passes[0] / L
    return c


def ambush_wild(src):
    """Ultra, Silent Ambush: it sinks flat and still, its eyes on its prey, and is gone (NargacugaMoves: smoke, invisible); behind its prey it
    is suddenly there in the air, stretched full length, and comes down on it raking with both blades; it holds the crushing pose, then rises."""
    L, strike = 3.8, 2.84
    p = pounce(strike, L)
    p['vis'] = [(0, 1), (0.78, 1), (0.82, 0), (2.3, 0), (2.33, 1), (L, 1)]
    p['crouch'] = B((0, 0), (0.5, 14), (0.8, 16), (2.3, -6), (strike - 0.02, -2), (strike + 0.06, 13), (strike + 0.5, 12), (L - 0.3, 0))
    p['neck'] = B((0, 0), (0.5, 22), (0.8, 24), (2.33, -20), (strike, 30), (strike + 0.5, 30), (L - 0.2, 0))
    p['arch'] = B((0, 0), (0.5, 8), (0.8, 10), (2.33, -24), (strike - 0.05, -18), (strike + 0.08, 24), (strike + 0.5, 22), (L - 0.2, 0))
    p['rooty'] = B((0, 0), (2.3, 30), (2.6, 34), (strike - 0.04, 6), (strike, 0))
    p['rootz'] = B((0, 0), (2.3, 30), (strike, -10), (strike + 0.5, -14), (L - 0.15, 0))
    for f in ('lf', 'rf'):
        p[f + '_z'] = B((0, 0), (2.33, -44), (strike - 0.05, -36), (strike + 0.1, -20), (strike + 0.5, -20), (L - 0.15, 0))
        p[f + '_y'] = B((0, 0), (2.33, 24), (strike - 0.06, 12), (strike, 0))
    p['b:rightwingblade1:z'] = B((0, 0), (2.33, -44), (strike + 0.5, -40), (L - 0.2, 0))
    p['b:leftwingblade1:z'] = B((0, 0), (2.33, 44), (strike + 0.5, 40), (L - 0.2, 0))
    p['tail'] = B((0, 0), (0.4, 10), (0.7, -10), (2.33, 30), (strike, -34), (strike + 0.3, 20), (L, 0))
    p['tailp'] = B((0, 0), (0.5, -12), (0.8, -14), (2.33, 30), (strike, -12), (L - 0.2, 0))
    c = br.act(N, L, p)
    with_trail(c, src, 'slam', strike, L)
    HITS['silent_ambush'] = 0.8 / L
    return c


def attacks(src):
    a = {}
    for name in KEEP:   # the source's own, made to look exactly the same on the re-rigged model
        a[name] = br.retarget(SRC_GEO, GEO, src.get(name + '_src', src[name]), RETARGET)
    a['g_death'] = a['death']
    # the kit's own (round 3: one clip per idea, no near-copies; the root moves the body and the legs carry it: rig.act plants them)
    for nm, d in (('hop_l', -1), ('hop_r', 1)):   # its blur: a real spring off all fours, tucked in the air, landing low and turned on it
        a[nm] = br.act(N, 1.3, more(hop(1.3, d), rooty=B((0, 0), (0.28, 0), (0.48, 30), (0.72, 0)), rootx=B((0, 0), (0.28, 0), (0.72, 44 * d), (1.2, 0)),
                                    rootroll=B((0, 0), (0.28, 0), (0.48, 30 * d), (0.75, 0)), rootyaw=B((0, 0), (0.5, -24 * d), (1.1, 0))))
    L, H = 2.0, 0.85
    a['tail_stab'] = br.act(N, L, more(tail_stab(H, L), rear=B((0, 0), (H - 0.4, 18), (H, -6), (L - 0.2, 0)),
                                       rootz=B((0, 0), (H - 0.4, 8), (H, -28), (L - 0.2, 0)), rootyaw=B((0, 0), (H - 0.4, -14), (H, 6), (L - 0.2, 0))))
    L, H = 1.8, 0.75
    a['tail_lash_back'] = with_trail(br.act(N, L, more(tail_lash_back(H, L), rootyaw=B((0, 0), (H - 0.35, 30), (H, -70), (H + 0.3, -80), (L - 0.15, 0)),
                                                     rooty=B((0, 0), (H - 0.3, 0), (H - 0.1, 8), (H + 0.1, 0)))), src, 'sweep', H, L)
    L, H = 2.4, 1.0
    a['pounce'] = br.act(N, L, more(pounce(H, L), rooty=B((0, 0), (H - 0.5, 0), (H - 0.3, 34), (H - 0.06, 8), (H, 0)),
                                    rootz=B((0, 0), (H - 0.55, 6), (H, -50), (H + 0.3, -46), (L - 0.15, 0))))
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
    # Spiked Tail Slam (the MH move): a snarl, it leaps and turns its rear on the hunter in the air, the tail high, and slams it down
    L, H = 2.8, 0.55 * 2.8
    a['g_tail_slam'] = with_trail(br.act(N, L, leap_turn_slam(L, H - 0.42, [H])), src, 'slam', H, L)
    a['g_flip_slam'] = with_trail(br.act(N, 2.4, backflip(0.62 * 2.4, 2.4)), src, 'slam', 0.62 * 2.4, 2.4)
    # ultras, in the Wild Assault's idiom: held poses and snaps, travel across the arena, shadow passes it is only glimpsed in
    a['shadow_spiral'] = shadow_passes(src)
    a['silent_ambush'] = ambush_wild(src)
    cy = more(cyclone(1.0, 4.0), rear=B((0, 0), (0.6, 70), (1.0, 76), (3.4, 76), (3.8, 0)),
              rootyaw=B((0, 0), (1.0, 0), (3.4, 720)), rootz=B((0, 0), (1.0, 0), (3.4, -40), (3.9, 0)))
    a['blade_cyclone'] = with_trail(br.act(N, 4.0, cy), src, 'sweep', 2.2, 4.0)
    return a


# ------------------------------------------------------------------------------------------------------------------------ round 2 (0.255)
# The MH moveset (Rise/Sunbreak, 4U, FU; docs/beasts/NARGACUGA.md): Quick Bite (head raised to one side, then a short lunge; twice in
# rage), Cutwing Barrage (low, tail raised, a short dash and a slash; up to three in rage), Leaping Cutwing (far back, then in), Leaping
# Bite, Tail Whip (pulled to one side, flung across its front), the 360 Tail Sweep (head up, mouth open; back again in rage), Spiked Tail
# Slam (it leaps, turns its rear on the hunter and slams), Furious Tail Slam (a sideways walk with its eyes locked, a leap, two slams),
# Quill Shot (the raised tail swung round, quills fired, often twice), the back-hop quills and whip of the older games, Reposition (a
# leap off to the side to flank), Lucent's fades (it vanishes and comes back somewhere else), and the walls it springs off in Rise.

HITS = {}   # clip -> its blow as a fraction of its length (BeastKits' hit), printed by --hits


def mk(a, name, L, H, beats):
    a[name] = br.act(N, L, beats)
    HITS[name] = H / L
    return a[name]


def quick_bite(H, L, side):
    """Quick Bite: the head raised and drawn to one side (the spine bent that way, the weight back), then a short snapping lunge across
    (the spine whipping straight, the near fore paw stepping in)."""
    f = 'lf' if side > 0 else 'rf'
    return {'yaw': B((0, 0), (H - 0.32, 34 * side), (H - 0.02, -10 * side), (H + 0.2, -6 * side), (L - 0.15, 0)),
            'bend': B((0, 0), (H - 0.32, 16 * side), (H, -12 * side), (L - 0.15, 0)),
            'arch': B((0, 0), (H - 0.32, 10), (H, -10), (L - 0.2, 0)),
            'neck': B((0, 0), (H - 0.32, -30), (H, 4), (H + 0.25, 2), (L - 0.15, 0)),
            'hroll': B((0, 0), (H - 0.32, -16 * side), (H, 8 * side), (L - 0.15, 0)),
            'jaw': B((0, 0), (H - 0.32, 28), (H - 0.06, 66), (H + 0.03, 2), (H + 0.25, 10), (L - 0.15, 0)),
            'hipz': B((0, 0), (H - 0.32, 6), (H, -12), (L - 0.2, 0)), 'lean': B((0, 0), (H - 0.32, -8), (H, 4), (L - 0.2, 0)),
            'crouch': B((0, 0), (H - 0.32, 5), (H, 1), (L - 0.2, 0)), 'twist': B((0, 0), (H - 0.32, 10 * side), (H, -8 * side), (L - 0.2, 0)),
            'tail': B((0, 0), (H - 0.3, -20 * side), (H + 0.1, 22 * side), (L, 0)),
            f + '_z': B((0, 0), (H - 0.15, 0), (H, -14), (L - 0.3, -14), (L - 0.1, 0)), f + '_y': B((0, 0), (H - 0.15, 0), (H - 0.08, 10), (H, 0)),
            f + '_x': B((0, 0), (H - 0.15, 0), (H, -6), (L - 0.1, 0)),
            'rootz': B((0, 0), (H - 0.3, 4), (H, -16), (H + 0.2, -14), (L - 0.1, 0))}


def tail_whip(H, L, side):
    """Tail Whip: the spine coiled hard to one side (the tail drawn round with it), then the hips whipped across so the tail is flung in a
    wide arc to its front; the chest stays turned on the hunter (the spine an S), the head never leaves it."""
    return {'tail': B((0, 0), (H - 0.45, -45 * side), (H - 0.28, -52 * side), (H, 56 * side), (H + 0.25, 62 * side), (L - 0.15, 0)),
            'tailp': B((0, 0), (H - 0.4, 10), (H, 16), (L - 0.2, 0)),
            'bend': B((0, 0), (H - 0.45, 24 * side), (H - 0.05, -30 * side), (H + 0.3, -20 * side), (L - 0.15, 0)),
            'curl': B((0, 0), (H - 0.45, -8 * side), (H, 12 * side), (L - 0.2, 0)),
            'rootyaw': B((0, 0), (H - 0.45, 26 * side), (H, -84 * side), (H + 0.3, -96 * side), (L - 0.1, 0)),
            'yaw': B((0, 0), (H - 0.45, -20 * side), (H, 40 * side), (H + 0.3, 44 * side), (L - 0.1, 0)),
            'crouch': B((0, 0), (H - 0.45, 7), (H, 4), (L - 0.2, 0)), 'rooty': B((0, 0), (H - 0.2, 0), (H - 0.08, 6), (H + 0.08, 0)),
            'lf_x': B((0, 0), (H - 0.3, 0), (H, 8 * side), (L - 0.2, 0)), 'rf_x': B((0, 0), (H - 0.3, 0), (H, -8 * side), (L - 0.2, 0)),
            'jaw': B((0, 0), (H - 0.1, 26), (H + 0.3, 6), (L - 0.2, 0)), 'neck': B((0, 0), (H - 0.4, 8), (H, -10), (L - 0.2, 0))}


def leap_turn_slam(L, leap, slams):
    """Spiked Tail Slam: a snarl, a crouch, it leaps and turns its rear on the hunter in the air, the tail coiled high over its back, and
    brings it down where the hunter stands (one slam, or more with a little hop between); then it turns back round on the ground."""
    first = slams[0]
    out = {'jaw': B((0, 0), (0.15, 40), (0.4, 10), (first, 24), (L - 0.2, 0)),
           'crouch': B((0, 0), (leap - 0.3, 10), (leap, -6), (first - 0.05, 2), (first + 0.1, 9), (slams[-1] + 0.3, 6), (L - 0.3, 0)),
           'rooty': [(0, 0), (leap - 0.25, 0), (leap + 0.12, 32), (first - 0.08, 6), (first, 0)],
           'rootyaw': B((0, 0), (leap - 0.1, 0), (first - 0.1, 180), (slams[-1] + 0.4, 180), (L - 0.15, 0)),
           'rootz': B((0, 0), (leap - 0.1, 0), (first, -10), (slams[-1] + 0.4, -10), (L - 0.15, 0)),
           'tailp': [(0, 0), (leap - 0.2, 20)], 'b:tail3:x': [(0, 0)], 'b:tail2:x': [(0, 0)], 'neck': [(0, 0), (leap - 0.3, 14)],
           'lean': [(0, 0), (leap - 0.3, 8)], 'yaw': B((0, 0), (first - 0.1, 50), (slams[-1] + 0.3, 50), (L - 0.15, 0))}
    for i, h in enumerate(slams):
        up = h - (0.35 if i else 0.3)
        out['tailp'] += [(up, 74), (h - 0.06, 78), (h, -28), (h + 0.16, -18)]
        out['b:tail3:x'] += [(up, 42), (h, -34), (h + 0.16, -20)]
        out['b:tail2:x'] += [(up, 24), (h, -14)]
        out['neck'] += [(up, -10), (h, 26)]
        out['lean'] += [(up, -14), (h, 12)]
        if i:
            out['rooty'] += [(up + 0.05, 0), (h - 0.18, 14), (h - 0.03, 0)]
    end = slams[-1] + 0.5
    for k in ('tailp', 'b:tail3:x', 'b:tail2:x', 'neck', 'lean'):
        out[k] = out[k] + [(end, 0), (L - 0.05, 0)]
    out['rooty'] = out['rooty'] + [(L - 0.05, 0)]
    return out


def side_stalk(L, until, d=1):
    """The tell of the Furious Tail Slam: a sideways walk with its eyes locked on the hunter (beats until `until`)."""
    steps = [(k * until / 6, (10 if k % 2 == 0 else 0)) for k in range(7)]
    return {'rootx': B((0, 0), (until, 22 * d)), 'lf_y': B(*steps), 'rh_y': B(*steps),
            'rf_y': B(*[(t, 10 - v) for t, v in steps]), 'lh_y': B(*[(t, 10 - v) for t, v in steps]),
            'roll': B(*[(t, (4 if i % 2 else -4) * d) for i, (t, _) in enumerate(steps)]), 'chest': B((0, 0), (0.3, -6), (until, -6))}


def hind_kick(H, L):
    """For whoever stands behind: it gathers its hind legs under a humped back, drops its chest, and bucks both hind legs out straight
    behind it (the spine snapping hollow), the tail flung high out of their way, looking back over its shoulder."""
    return {'arch': B((0, 0), (H - 0.35, 22), (H, -18), (H + 0.3, -10), (L - 0.2, 0)),
            'lean': B((0, 0), (H - 0.35, 4), (H, 12), (H + 0.3, 10), (L - 0.2, 0)),
            'lh_z': B((0, 0), (H - 0.3, -14), (H, 34), (H + 0.25, 24), (L - 0.25, 0)), 'rh_z': B((0, 0), (H - 0.28, -14), (H + 0.03, 34), (H + 0.27, 24), (L - 0.25, 0)),
            'lh_y': B((0, 0), (H - 0.3, 6), (H, 22), (H + 0.25, 14), (L - 0.25, 0)), 'rh_y': B((0, 0), (H - 0.28, 6), (H + 0.03, 22), (H + 0.27, 14), (L - 0.25, 0)),
            'crouch': B((0, 0), (H - 0.35, 10), (H, -4), (L - 0.2, 0)), 'tailp': B((0, 0), (H - 0.3, 10), (H, 50), (H + 0.3, 30), (L - 0.15, 0)),
            'neck': B((0, 0), (H - 0.35, -14), (H, -8), (L - 0.2, 0)), 'yaw': B((0, 0), (H - 0.35, 30), (H, 60), (L - 0.2, 0)), 'bend': B((0, 0), (H - 0.3, 10), (H, 18), (L - 0.2, 0)),
            'jaw': B((0, 0), (H, 30), (L - 0.2, 0)), 'rootpitch': B((0, 0), (H - 0.3, 0), (H, 6), (H + 0.3, 4), (L - 0.2, 0))}


def hip_check(H, L, side):
    """A flank body-slam: it leans away (the spine bent from the hunter), then throws its whole side into whoever stands beside it, the
    spine snapping into a C toward them, the near legs stepping out."""
    near = ('r' if side > 0 else 'l')
    return {'rootx': B((0, 0), (H - 0.35, -8 * side), (H, 30 * side), (H + 0.3, 26 * side), (L - 0.1, 0)),
            'rootroll': B((0, 0), (H - 0.35, -10 * side), (H, 22 * side), (H + 0.3, 14 * side), (L - 0.1, 0)),
            'bend': B((0, 0), (H - 0.35, 18 * side), (H, -22 * side), (L - 0.2, 0)), 'curl': B((0, 0), (H - 0.35, -10 * side), (H, 16 * side), (L - 0.2, 0)),
            'crouch': B((0, 0), (H - 0.35, 8), (H, 2), (L - 0.2, 0)),
            near + 'f_x': B((0, 0), (H - 0.3, 0), (H, 14), (L - 0.2, 0)), near + 'h_y': B((0, 0), (H - 0.3, 0), (H - 0.15, 10), (H, 0)),
            'tail': B((0, 0), (H - 0.3, 24 * side), (H + 0.1, -34 * side), (L, 0)), 'yaw': B((0, 0), (H - 0.3, 24 * side), (H, 34 * side), (L - 0.2, 0)),
            'jaw': B((0, 0), (H, 36), (L - 0.2, 0)), 'rooty': B((0, 0), (H - 0.15, 4), (H, 0))}


def paw_swipe(H, L, side):
    """A cat's swat: the paw lifted high and cocked out, then batted across and down in front, the spine and head turning with it."""
    f = 'rf' if side > 0 else 'lf'
    return {f + '_y': B((0, 0), (H - 0.28, 30), (H - 0.04, 12), (H + 0.08, 0)), f + '_z': B((0, 0), (H - 0.28, 0), (H, -22), (H + 0.2, -16), (L - 0.15, 0)),
            f + '_x': B((0, 0), (H - 0.28, 16), (H, -16), (H + 0.2, -10), (L - 0.15, 0)), f + '_r': B((0, 0), (H - 0.28, -30), (H, 30), (L - 0.15, 0)),
            'bend': B((0, 0), (H - 0.28, -12 * side), (H, 14 * side), (L - 0.15, 0)), 'curl': B((0, 0), (H - 0.28, 8 * side), (H, -8 * side), (L - 0.15, 0)),
            'shift': B((0, 0), (H - 0.28, -0.8 * side), (H, 0.2), (L - 0.15, 0)),
            'neck': B((0, 0), (H - 0.28, -10), (H, 8), (L - 0.15, 0)), 'yaw': B((0, 0), (H - 0.28, -14 * side), (H, 18 * side), (L - 0.15, 0)),
            'jaw': B((0, 0), (H, 26), (L - 0.15, 0)), 'tail': B((0, 0), (H - 0.2, -14 * side), (H + 0.1, 16 * side), (L, 0))}


def rising_cut(H, L):
    """From flat on the ground (the spine low and coiled to its left), the right paw sweeps up from the ground in front of it to high over
    its head, the blade cutting upward and throwing the hunter; the body rises after the cut onto its hind legs, uncoiling."""
    return {'crouch': B((0, 0), (H - 0.45, 13), (H - 0.1, 10), (H + 0.05, -6), (H + 0.3, -4), (L - 0.2, 0)),
            'rf_z': B((0, 0), (H - 0.45, -18), (H - 0.05, -24), (H + 0.12, -14), (H + 0.35, -8), (L - 0.2, 0)),
            'rf_y': B((0, 0), (H - 0.45, 0), (H - 0.08, 6), (H + 0.1, 46), (H + 0.35, 40), (L - 0.15, 0)),
            'rf_x': B((0, 0), (H - 0.45, -8), (H - 0.05, -12), (H + 0.12, 10), (L - 0.15, 0)),
            'rf_r': B((0, 0), (H - 0.1, 30), (H + 0.12, -40), (L - 0.15, 0)),
            'b:rightwingblade1:z': B((0, 0), (H - 0.45, -40), (H + 0.3, -20), (L - 0.15, 0)),
            'rear': B((0, 0), (H - 0.05, 0), (H + 0.15, 40), (H + 0.4, 32), (L - 0.15, 0)),
            'bend': B((0, 0), (H - 0.4, -22), (H + 0.1, 16), (L - 0.15, 0)), 'curl': B((0, 0), (H - 0.4, -10), (H + 0.1, 14), (L - 0.15, 0)),
            'arch': B((0, 0), (H - 0.4, 12), (H + 0.15, -16), (L - 0.15, 0)),
            'neck': B((0, 0), (H - 0.45, 20), (H + 0.1, -26), (L - 0.15, 0)), 'yaw': B((0, 0), (H - 0.4, -20), (H + 0.15, 22), (L - 0.15, 0)),
            'jaw': B((0, 0), (H, 44), (H + 0.4, 10), (L - 0.15, 0)),
            'tail': B((0, 0), (H - 0.3, 24), (H + 0.1, -30), (L, 0)), 'tailp': B((0, 0), (H - 0.4, -6), (H + 0.1, 22), (L - 0.2, 0))}


def pin_maul(H, L):
    """Pin and Maul: it pounces onto its prey and pins it under both fore paws (pressed down in front of its chest), hunches over it with
    the spine humped, bites down three times wrenching its head side to side, and shoves it off."""
    p = pounce(H, L)
    bites = [H + 0.42, H + 0.78, H + 1.14]
    end = bites[-1] + 0.3
    p['neck'] = B((0, 0), (H - 0.6, 14), (H - 0.3, -14), (H, 10), *sum([[(b - 0.18, -12), (b, 22)] for b in bites], []), (bites[-1] + 0.4, 4), (L - 0.2, 0))
    p['jaw'] = B((0, 0), (H - 0.45, 20), (H, 50), *sum([[(b - 0.15, 64), (b, 2)] for b in bites], []), (end, 20), (L - 0.2, 0))
    p['arch'] = B((0, 0), (H - 0.6, 14), (H - 0.35, -20), (H, 20), (bites[-1] + 0.2, 22), (end + 0.15, -10), (L - 0.2, 0))
    p['lean'] = B((0, 0), (H - 0.6, 8), (H - 0.35, -10), (H, 6), (end + 0.15, -6), (L - 0.2, 0))
    for f in ('lf', 'rf'):
        p[f + '_z'] = B((0, 0), (H - 0.25, -40), (H, -24), (end, -24), (end + 0.2, -6), (L - 0.15, 0))
        p[f + '_y'] = B((0, 0), (H - 0.45, 0), (H - 0.25, 22), (H - 0.03, 6), (H, 0), (end, 0), (end + 0.1, 14), (end + 0.25, 0))
        p[f + '_x'] = B((0, 0), (H, -6), (end, -6), (L - 0.15, 0))
    p['yaw'] = B((0, 0), *sum([[(b, 16 if i % 2 else -16), (b + 0.15, 0)] for i, b in enumerate(bites)], []))
    p['hroll'] = B((0, 0), *sum([[(b, 14 if i % 2 else -14), (b + 0.12, 0)] for i, b in enumerate(bites)], []))
    p['crouch'] = B((0, 0), (H - 0.6, 9), (H - 0.35, -6), (H, 9), (bites[-1] + 0.3, 6), (L - 0.2, 0))
    p['rooty'] = B((0, 0), (H - 0.5, 0), (H - 0.25, 30), (H - 0.02, 4), (H, 0))
    p['tail'] = B((0, 0), *[(b, 20 if i % 2 else -20) for i, b in enumerate(bites)], (L, 0))
    return p


def tail_impale(H, L, yank):
    """Tail Impale: the tail arched over its shoulder and driven into the ground before it; stuck, it hauls at it (the body leaning back,
    the hind legs bracing), and tears it out in a spray of earth and spikes, the tail whipped up overhead."""
    st = [(H + 0.1 + k * 0.12, (6 if k % 2 == 0 else -6)) for k in range(int((yank - H - 0.2) / 0.12))]
    return {'tailp': B((0, 0), (H - 0.45, 66), (H - 0.06, 72), (H, -12), (yank - 0.05, -8), (yank + 0.12, 60), (yank + 0.4, 30), (L - 0.15, 0)),
            'b:tail2:x': B((0, 0), (H - 0.45, 30), (H, 56), (yank, 54), (yank + 0.15, 10), (L - 0.15, 0)),
            'b:tail3:x': B((0, 0), (H - 0.45, 20), (H, 64), (yank, 60), (yank + 0.15, -30), (L - 0.15, 0)),
            'tail': B((0, 0), *st, (yank, 0), (yank + 0.2, 14), (L, 0)),
            'hipz': B((0, 0), (H - 0.45, 4), (H, -4), (H + 0.3, 6), (yank - 0.1, 10), (yank + 0.1, -4), (L - 0.15, 0)),
            'lean': B((0, 0), (H - 0.45, -6), (H, 14), (H + 0.3, -6), (yank - 0.1, -10), (yank + 0.1, 8), (L - 0.15, 0)),
            'crouch': B((0, 0), (H, 8), (yank - 0.1, 10), (yank + 0.15, 2), (L - 0.15, 0)),
            'neck': B((0, 0), (H - 0.45, 10), (H, 24), (H + 0.3, -10), (yank - 0.1, -24), (yank + 0.1, -30), (L - 0.15, 0)),
            'jaw': B((0, 0), (H + 0.3, 30), (yank - 0.1, 50), (yank + 0.1, 66), (yank + 0.6, 10), (L - 0.15, 0)),
            'yaw': B((0, 0), (H - 0.45, -20), (H, -26), (yank, -10), (L - 0.15, 0)),
            'lh_z': B((0, 0), (H + 0.3, 0), (H + 0.5, 6), (yank, 6), (L - 0.2, 0)), 'rh_z': B((0, 0), (H + 0.3, 0), (H + 0.5, 6), (yank, 6), (L - 0.2, 0))}


def ground_rake(H, L, until):
    """Ground Rake: low and stretched, both paws reach far forward, hook into the earth and are dragged back under its chest again and again
    as it surges (the blades ploughing), the spine pumping, then a last upward fling of both paws."""
    n = int((until - H) / 0.3)
    rake = lambda ph: B((0, 0), (H - 0.4, 0), *sum([[(H + k * 0.3 + ph, -34), (H + k * 0.3 + ph + 0.2, 0)] for k in range(n)], []), (until + 0.2, -10), (L - 0.2, 0))
    lift = lambda ph: B((0, 0), (H - 0.4, 0), *sum([[(H + k * 0.3 + ph - 0.05, 8), (H + k * 0.3 + ph, 0), (H + k * 0.3 + ph + 0.2, 0)] for k in range(n)], []), (until + 0.2, 34), (until + 0.4, 0))
    return {'crouch': B((0, 0), (H - 0.4, 12), (until, 11), (until + 0.3, 3), (L - 0.2, 0)),
            'arch': B((0, 0), (H - 0.4, -10), *[(H + k * 0.3 + 0.1, 8 if k % 2 else -8) for k in range(n)], (until + 0.25, -16), (L - 0.2, 0)),
            'lean': B((0, 0), (H - 0.4, 12), (until, 14), (until + 0.3, -6), (L - 0.2, 0)),
            'lf_z': rake(0.0), 'rf_z': rake(0.15), 'lf_y': lift(0.0), 'rf_y': lift(0.15),
            'b:rightwingblade1:z': B((0, 0), (H - 0.4, -30), (until + 0.25, -34), (L - 0.2, 0)), 'b:leftwingblade1:z': B((0, 0), (H - 0.4, 30), (until + 0.25, 34), (L - 0.2, 0)),
            'rear': B((0, 0), (until, 0), (until + 0.25, 34), (until + 0.55, 0)),
            'neck': B((0, 0), (H - 0.4, 16), (until, 14), (until + 0.25, -24), (L - 0.2, 0)), 'jaw': B((0, 0), (H, 30), (until + 0.25, 60), (L - 0.2, 0)),
            'tailp': B((0, 0), (H - 0.4, 24), (until, 20), (L - 0.2, 0)), 'tail': B((0, 0), *[(H + k * 0.2, 10 if k % 2 else -10) for k in range(int((until - H) / 0.2))], (L, 0)),
            'rootz': B((0, 0), (H - 0.4, 4), (H, -10), (until, -24), (L - 0.1, 0))}


def wall_leap(L, launch, cling, spring, H):
    """Wall Leap (Rise): it springs onto a wall or tree and clings there upright (fore paws gripping high, hind paws braced, the spine bent
    round so it can look back over its shoulder at its prey, the tail swinging), then launches off it, stretched long with both paws and
    blades reaching, and rakes as it lands (NargacugaMoves carries the body; with no wall it springs straight up instead)."""
    return {'crouch': B((0, 0), (launch - 0.25, 13), (launch, -6), (spring - 0.1, -2), (H + 0.05, 11), (L - 0.2, 0)),
            'rear': B((0, 0), (launch, 0), (cling, 84), (spring - 0.1, 86), (spring + 0.15, 20), (H, -10), (H + 0.3, 0)),
            'rooty': B((0, 0), (launch, 0), (cling, 10), (spring - 0.1, 10), (spring + 0.15, 24), (H - 0.02, 3), (H, 0)),
            'arch': B((0, 0), (launch - 0.25, 14), (launch, -16), (cling, 10), (spring - 0.1, 16), (spring + 0.1, -22), (H, 16), (L - 0.2, 0)),
            'bend': B((0, 0), (cling, 0), (cling + 0.25, 26), (spring - 0.1, 22), (spring + 0.1, 0)),
            'lf_y': B((0, 0), (launch, 0), (cling, 16), (cling + 0.3, 8), (spring - 0.1, 16), (spring + 0.15, 24), (H - 0.06, 8), (H, 0)),
            'rf_y': B((0, 0), (launch, 0), (cling, 8), (cling + 0.3, 16), (spring - 0.1, 8), (spring + 0.15, 24), (H - 0.06, 8), (H, 0)),
            'lf_z': B((0, 0), (launch, 0), (cling, -16), (spring, -16), (spring + 0.15, -40), (H - 0.1, -30), (H, -12), (L - 0.3, 0)),
            'rf_z': B((0, 0), (launch, 0), (cling, -16), (spring, -16), (spring + 0.15, -40), (H - 0.1, -30), (H, -12), (L - 0.3, 0)),
            'lh_z': B((0, 0), (spring, 0), (spring + 0.15, 26), (H - 0.1, 6), (H, 0)), 'rh_z': B((0, 0), (spring, 0), (spring + 0.15, 26), (H - 0.1, 6), (H, 0)),
            'yaw': B((0, 0), (cling, 0), (cling + 0.25, 50), (spring - 0.1, 44), (spring + 0.1, 0)),
            'neck': B((0, 0), (cling, -30), (cling + 0.25, -10), (spring, 8), (spring + 0.15, -20), (H, 20), (L - 0.2, 0)),
            'jaw': B((0, 0), (cling + 0.25, 30), (spring, 54), (H, 44), (L - 0.2, 0)),
            'tail': B((0, 0), *[(cling + k * 0.15, 16 if k % 2 else -16) for k in range(int((spring - cling) / 0.15))], (spring, 0), (L, 0)),
            'tailp': B((0, 0), (launch, 10), (cling, -30), (spring, -30), (spring + 0.2, 24), (H, -6), (L - 0.2, 0)),
            'b:rightwingblade1:z': B((0, 0), (spring - 0.1, -10), (spring + 0.1, -42), (H, -10), (L - 0.2, 0)),
            'b:leftwingblade1:z': B((0, 0), (spring - 0.1, 10), (spring + 0.1, 42), (H, 10), (L - 0.2, 0))}


def spike_field(H, L):
    """Spike Field: it rears, swings its tail in a full arc over its head and plants a fan of spikes into the ground round its prey; they
    burst a moment later (NargacugaMoves)."""
    s = spike_flick(H, L, high=True)
    s['tail'] = B((0, 0), (H - 0.45, -40), (H - 0.1, 30), (H, 46), (H + 0.3, 20), (L, 0))
    s['rear'] = B((0, 0), (H - 0.5, 50), (H - 0.1, 58), (H + 0.15, 10), (L - 0.2, 0))
    s['yaw'] = B((0, 0), (H - 0.45, 20), (H, -20), (L - 0.2, 0))
    return s


def merge(*parts):
    """Beats from several builders laid end to end (each builder's own keys, the first's wins where both are 0)."""
    out = {}
    for p in parts:
        for k, v in p.items():
            out.setdefault(k, []).extend(v)
    return {k: sorted({t: x for t, x in v}.items()) for k, v in out.items()}


def window(beats, t0, t1):
    """Only a builder's beats within [t0, t1] (so builders can be chained on one clip)."""
    return {k: [x for x in v if t0 <= x[0] <= t1] for k, v in beats.items()}


def eclipse_slam(L, launch, H):
    """Ultra, Eclipse Slam: it springs high out of sight over its prey (the spine stretched long), curls into a ball at the top and
    somersaults, the tail coiled, and opens out to drop tail first onto it: the ground bursts and its spikes fly out (NargacugaMoves)."""
    out = {'crouch': B((0, 0), (launch - 0.3, 14), (launch, -8), (H - 0.05, -2), (H + 0.1, 12), (H + 0.6, 6), (L - 0.2, 0)),
           'rooty': B((0, 0), (launch, 0), (launch + 0.3, 40), (H - 0.3, 34), (H - 0.04, 4), (H, 0)),
           'rootpitch': B((0, 0), (launch + 0.1, 0), (H - 0.6, -200), (H - 0.15, -350), (H, -360)),
           'arch': B((0, 0), (launch - 0.3, 16), (launch + 0.1, -24), (launch + 0.4, 30), (H - 0.3, 32), (H - 0.05, -12), (H + 0.15, 18), (L - 0.2, 0)),
           'tailp': B((0, 0), (launch, 30), (H - 0.6, 70), (H - 0.1, 76), (H, -30), (H + 0.2, -20), (L - 0.2, 0)),
           'b:tail2:x': B((0, 0), (H - 0.6, 40), (H, -20), (L - 0.2, 0)), 'b:tail3:x': B((0, 0), (H - 0.6, 40), (H, -36), (L - 0.2, 0)),
           'neck': B((0, 0), (launch - 0.3, 18), (launch, -26), (launch + 0.4, 50), (H - 0.3, 50), (H, 30), (H + 0.6, 10), (L - 0.2, 0)),
           'jaw': B((0, 0), (launch - 0.4, 54), (launch, 10), (H, 62), (H + 0.6, 10), (L - 0.2, 0)),
           'b:rightwingblade1:z': B((0, 0), (launch, -30), (H, -44), (L - 0.2, 0)), 'b:leftwingblade1:z': B((0, 0), (launch, 30), (H, 44), (L - 0.2, 0))}
    for leg, (dy, dz) in (('lf', (24, 16)), ('rf', (24, 16)), ('lh', (22, -18)), ('rh', (22, -18))):
        out[leg + '_y'] = B((0, 0), (launch, 0), (launch + 0.4, dy), (H - 0.3, dy), (H - 0.08, 8), (H, 0))
        out[leg + '_z'] = B((0, 0), (launch, 0), (launch + 0.12, -dz * 0.8), (launch + 0.4, dz), (H - 0.3, dz), (H, 0))
    return out


def frenzy(L, hits):
    """Ultra, Red-Eye Frenzy (enraged): six slashes, left and right, a hop forward into each, faster and faster, the last a double."""
    out = {}
    for i, h in enumerate(hits):
        side = 1 if i % 2 == 0 else -1
        s = slash(h, h + 0.7, side)
        for k, v in s.items():
            pts = [x for x in v if h - 0.35 <= x[0] <= h + 0.25]
            out.setdefault(k, [(0, 0)]).extend(pts)
        out.setdefault('rooty', [(0, 0)]).extend([(h - 0.25, 0), (h - 0.12, 8), (h, 0)])
        out.setdefault('rootz', [(0, 0)]).extend([(h - 0.25, -6 * i), (h, -6 * i - 14)])
    for k in out:
        out[k] = sorted({t: v for t, v in out[k]}.items()) + [(hits[-1] + 0.45, 0), (L - 0.1, 0)]
    out['crouch'] = B((0, 0), (hits[0] - 0.3, 8), (hits[-1], 6), (L - 0.2, 0))
    out['neck'] = B((0, 0), (hits[0] - 0.3, -8), (hits[-1], 2), (L - 0.2, 0))
    out['lean'] = B((0, 0), (hits[0] - 0.3, -2), (hits[-1], 4), (L - 0.2, 0))
    return out


def attacks2(src):
    """Round 3 (owner: "too many duplicates"): one clip per idea. L/R pairs only where the side is the move (the hops)."""
    a = {}
    mk(a, 'quick_bite', 1.3, 0.55, quick_bite(0.55, 1.3, 1))
    # Cutwing Barrage (MH): low with the tail raised (held: the tell), then up to three slashes, a lunge into each, snapping pose to pose
    L, hits = 3.0, [0.9, 1.5, 2.1]
    tri = frenzy(L, hits)
    tri['tailp'] = B(*snap((0.25, 0.85, 46), (0.95, 2.2, 30)), (L - 0.2, 0))
    tri['crouch'] = B(*snap((0.25, 0.8, 13), (0.92, 1.0, 2), (1.5, 1.6, 2), (2.1, 2.3, 2)), (L - 0.2, 0))
    tri['rootz'] = B((0, 0), (0.8, 4), *sum([[(h - 0.12, -6 - 30 * k), (h + 0.05, -30 - 30 * k)] for k, h in enumerate(hits)], []), (L - 0.1, 0))
    with_trail(mk(a, 'cutwing_barrage', L, hits[0], tri), src, 'slash', hits[-1], L)
    L, H = 2.5, 1.35   # far back, then in with the cut
    lc = more(slash(H, L, 1), rootz=B((0, 0), (0.15, 0), (0.45, 50), (0.7, 46), (H - 0.25, 10), (H, -50), (H + 0.3, -46), (L - 0.1, 0)),
              rooty=B((0, 0), (0.15, 0), (0.32, 20), (0.55, 0), (H - 0.35, 0), (H - 0.15, 26), (H, 0)),
              crouch=B(*snap((0.08, 0.14, 10), (0.6, 0.8, 12), (H - 0.42, H - 0.36, 13)), (H - 0.3, -4), (H, 4), (L - 0.2, 0)),
              arch=B(*snap((0.08, 0.14, 14), (0.25, 0.4, -14), (0.6, 0.8, 16), (H - 0.3, H - 0.15, -20)), (H + 0.05, 10), (L - 0.2, 0)),
              neck=B((0, 0), (H - 0.35, -12), (H, 4), (L - 0.2, 0)), lean=B((0, 0), (H - 0.35, -6), (H, 4), (L - 0.2, 0)))
    with_trail(mk(a, 'leaping_cutwing', L, H, lc), src, 'slash', H, L)
    mk(a, 'tail_whip', 1.9, 0.85, tail_whip(0.85, 1.9, 1))
    fs = merge(window(side_stalk(3.6, 1.0), 0, 1.0), window(leap_turn_slam(3.6, 1.35, [1.7, 2.3]), 1.0, 3.6))
    fs['rootx'] = B((0, 0), (1.0, 22), (3.4, 0))
    with_trail(mk(a, 'furious_slam', 3.6, 1.7, fs), src, 'slam', 2.3, 3.6)
    hb = merge(window(hop(1.0, 0, back=True), 0, 0.85), window(spike_flick(1.15, 2.1), 0.85, 2.1))
    hb['rootz'] = B((0, 0), (0.2, 0), (0.55, 40), (2.0, 0))
    hb['rooty'] = B((0, 0), (0.2, 0), (0.38, 22), (0.6, 0))
    mk(a, 'backhop_quills', 2.1, 1.15, hb)
    mk(a, 'hind_kick', 1.6, 0.7, hind_kick(0.7, 1.6))
    mk(a, 'hip_check', 1.5, 0.6, hip_check(0.6, 1.5, 1))
    mk(a, 'paw_swipe', 1.2, 0.5, paw_swipe(0.5, 1.2, 1))
    with_trail(mk(a, 'rising_cut', 1.9, 0.85, rising_cut(0.85, 1.9)), src, 'slash', 0.85, 1.9)
    # specials
    mk(a, 'pin_maul', 3.4, 0.95, pin_maul(0.95, 3.4))
    mk(a, 'tail_impale', 3.0, 0.95, tail_impale(0.95, 3.0, 2.0))
    mk(a, 'ground_rake', 2.6, 0.9, ground_rake(0.9, 2.6, 1.8))
    with_trail(mk(a, 'wall_leap', 3.0, 2.2, wall_leap(3.0, 0.45, 0.8, 1.7, 2.2)), src, 'slash', 2.2, 3.0)
    mk(a, 'spike_field', 2.6, 1.2, spike_field(1.2, 2.6))
    mk(a, 'eclipse_slam', 3.8, 2.5, eclipse_slam(3.8, 0.7, 2.5))
    return a


GONE = ['blade_slash_r', 'blade_slash_l', 'double_blade', 'guillotine_barrage', 'spike_rain', 'quick_bite_r', 'quick_bite_l', 'twin_bite',
        'cutwing_dash_r', 'cutwing_dash_l', 'cutwing_triple', 'leaping_bite', 'tail_whip_r', 'tail_whip_l', 'tail_sweep_double', 'leap_tail_slam',
        'quill_volley', 'backhop_whip', 'flank_leap_l', 'flank_leap_r', 'hip_check_r', 'hip_check_l', 'paw_swipe_r', 'paw_swipe_l', 'low_spin',
        'shadow_charge', 'relentless_pounces', 'tail_drag', 'fade_bite', 'fade_whip', 'red_eye_frenzy']   # round 3: near-copies, cut


def idles2():
    """More of who it is at rest and in a fight (BeastPose picks among every idle a beast has)."""
    def stretch(c, t, p):   # a cat's stretch: fore paws reach out, chest low and haunches high, a yawn, then a shake of the head
        s = ease_keys([(0, 0), (1.0, 1), (3.0, 1), (3.8, 0)], t)
        br.stand(N, c, t, crouch=0, lean=8 * s, arch=-18 * s, feet={'lf': (0, -30 * s), 'rf': (0, -30 * s)})   # the play bow
        c.add('chest', 'rotation', t, 0, 10 * s)
        br.look(N, c, t, 0, 6 * s + 20 * ease_keys([(0, 0), (1.6, 0), (2.2, 1), (2.8, 0)], t))
        c.add('jaw', 'rotation', t, 0, 60 * ease_keys([(0, 0), (1.5, 0), (2.0, 1), (2.6, 1), (3.0, 0)], t))
        c.add('head', 'rotation', t, 2, 16 * math.sin(2 * math.pi * 3 * t) * ease_keys([(0, 0), (3.9, 0), (4.1, 1), (4.6, 1), (4.8, 0)], t))
        br.tail_sway(N, c, t, 4, lift=10 * s)

    def tail_groom(c, t, p):   # it turns its head right round to lick the spikes of its tail, the tail drawn forward to meet it
        s = ease_keys([(0, 0), (1.0, 1), (4.2, 1), (5.0, 0)], t)
        br.stand(N, c, t, crouch=4, shift=0.5 * s, bend=34 * s, arch=6 * s)
        br.look(N, c, t, 80 * s, -14 * s + 5 * math.sin(2 * math.pi * 2.8 * t) * s, roll=16 * s)
        for i, b in enumerate(N.tail):
            c.add(b, 'rotation', t, 1, 22 * s)
            c.add(b, 'rotation', t, 0, 6 * s)
        c.add('jaw', 'rotation', t, 0, 10 * s * (0.5 + 0.5 * math.sin(2 * math.pi * 2.8 * t)))

    def listen(c, t, p):    # a sound: it freezes, head cocked, then low, then the tail tip flicks and it relaxes
        s = ease_keys([(0, 0), (0.3, 1), (3.0, 1), (3.6, 0)], t)
        br.stand(N, c, t, crouch=5 * s, breathe=0.3, arch=-6 * s)
        c.add('neck', 'rotation', t, 0, -18 * s)
        br.look(N, c, t, ease_keys([(0, 0), (0.3, 30), (1.5, 30), (1.8, -24), (3.0, -24), (3.6, 0)], t), -4, roll=18 * s)
        c.add('tail3', 'rotation', t, 1, 30 * math.sin(2 * math.pi * 3 * t) * ease_keys([(0, 0), (3.0, 0), (3.2, 1), (3.8, 0)], t))

    def yawn(c, t, p):
        s = ease_keys([(0, 0), (0.8, 1), (2.2, 1), (2.8, 0)], t)
        br.stand(N, c, t, crouch=2)
        br.look(N, c, t, 0, -30 * s)
        c.add('jaw', 'rotation', t, 0, 70 * s)
        c.add('head', 'rotation', t, 2, 8 * s)
        br.tail_sway(N, c, t, 3)

    def rain(c, t, p):      # in the rain: it shakes off from its nose to its tail, a wave down the body
        br.stand(N, c, t, crouch=2)
        for k, (b, lag) in enumerate((('head', 0), ('neck', 0.08), ('chest', 0.16), ('body', 0.24), ('tail', 0.32), ('tail2', 0.4))):
            env = ease_keys([(0, 0), (0.8 + lag, 0), (1.0 + lag, 1), (2.0 + lag, 1), (2.3 + lag, 0)], t)
            c.add(b, 'rotation', t, 2, (14 if k < 2 else 9) * math.sin(2 * math.pi * 3.6 * (t - lag)) * env)
        br.look(N, c, t, 0, -8)

    def sway(c, t, p):      # fight: the side-to-side sway with its eyes locked (the Furious Slam's tell, held)
        sw = math.sin(2 * math.pi * 0.5 * t)
        br.stand(N, c, t, crouch=7, shift=0.8 * sw, breathe=1.8, rate=1.8, bend=10 * sw, arch=4)
        c.add('body', 'rotation', t, 2, 6 * sw)
        br.look(N, c, t, -10 * sw, -10)
        br.tail_sway(N, c, t, 8, rate=0.5, lift=10)

    def hiss(c, t, p):      # fight: flat low, jaw wide, blades half out, a rattle of the tail spikes
        h = ease_keys([(0, 0), (0.4, 1), (2.4, 1), (2.9, 0)], t)
        br.stand(N, c, t, crouch=3 * h, lean=1 * h, arch=10 * h, bend=12 * h)   # 0.271: arch 24 drove the head 29 px into the ground: thrust out, not down (PITFALLS P3)
        blades(c, t, 26 * h)
        c.add('jaw', 'rotation', t, 0, 50 * h + 3 * math.sin(2 * math.pi * 9 * t) * h)
        br.look(N, c, t, 0, -16 * h)
        c.add('spikes1', 'rotation', t, 0, 8 * math.sin(2 * math.pi * 8 * t) * h)
        br.tail_sway(N, c, t, 3, rate=0.8, lift=20 * h)

    def coil(c, t, p):      # fight: the tail tip curled over its back like a scorpion's, ready, the body still
        br.stand(N, c, t, crouch=4, breathe=1.6, rate=1.6, arch=-8)
        for i, b in enumerate(N.tail):
            c.add(b, 'rotation', t, 0, (24, 26, 30, 26, 34)[i] + 3 * math.sin(2 * math.pi * 0.6 * t - i * 0.4))
        br.look(N, c, t, 5 * math.sin(2 * math.pi * 0.3 * t), -8)

    return {'g_idle_stretch': br.idle(N, 5.0, stretch), 'g_idle_sit': br.act(N, 7.2, sit_beats(7.2), loop=True), 'g_idle_groom_tail': br.idle(N, 5.2, tail_groom),
            'g_idle_listen': br.idle(N, 4.0, listen), 'g_idle_yawn': br.idle(N, 3.2, yawn), 'g_idle_rain': br.idle(N, 3.2, rain),
            'g_idle_sway': br.idle(N, 4.0, sway), 'g_idle_hiss': br.idle(N, 3.0, hiss), 'g_idle_coil': br.idle(N, 4.0, coil)}


def sit_beats(L):
    """A cat's sit: up on its haunches (the body pitched up about its hind feet, the hind legs folded under), the fore legs straight, the
    tail curled round its feet, looking about; it settles down again at the end of the loop."""
    up = [(0, 0), (1.2, 1), (L - 1.0, 1), (L, 0)]
    look = [(0, 0), (1.6, 0), (2.4, 28), (3.6, 28), (4.4, -24), (5.6, -24), (6.2, 0), (L, 0)]
    return {'rear': B(*[(t, 26 * v) for t, v in up]), 'crouch': B(*[(t, -5 * v) for t, v in up]), 'hipz': B(*[(t, 6 * v) for t, v in up]),
            'arch': B(*[(t, -10 * v) for t, v in up]), 'bend': B(*[(t, x * 0.4) for t, x in look]),
            'neck': B(*[(t, 18 * v) for t, v in up]), 'yaw': B(*look), 'hroll': B(*[(t, x * 0.25) for t, x in look]),
            'tail': B(*[(t, 34 * v) for t, v in up]), 'tailp': B(*[(t, -8 * v) for t, v in up]),
            'b:tail3:y': B(*[(i * L / 12, 14 if i % 2 else -6) for i in range(13)])}


def world2():
    """Reactions to the world (BeastReact plays them): water shaken off, a loud sound, a startle, a rival, a kill, a drink, hot ground."""
    e = {}
    shake = {'crouch': B((0, 0), (0.3, 3), (2.0, 3), (2.3, 0))}
    for k, (b, lag) in enumerate((('head', 0), ('neck', 0.06), ('chest', 0.12), ('body', 0.18), ('tail', 0.24), ('tail2', 0.3), ('tail3', 0.36))):
        shake['b:%s:z' % b] = B((0, 0), *[(0.3 + lag + i * 0.07, (24 if i % 2 == 0 else -24) * (1 if k < 3 else 0.7)) for i in range(20)], (2.1 + lag, 0))
    shake['jaw'] = B((0, 0), (0.3, 10), (1.8, 10), (2.2, 0))
    e['g_shake_water'] = br.act(N, 2.6, shake)
    e['g_sonic_reel'] = br.act(N, 2.6, {   # its hearing: it cringes from a blast, head down and shaking, then recovers with a snarl
        'crouch': B((0, 0), (0.12, 10), (2.0, 8), (2.4, 0)), 'neck': B((0, 0), (0.12, 18), (2.0, 16), (2.3, -16), (2.6, 0)),
        'yaw': B((0, 0), *[(0.2 + i * 0.18, 24 if i % 2 else -24) for i in range(9)], (2.0, 0)),
        'hroll': B((0, 0), *[(0.2 + i * 0.09, 18 if i % 2 else -18) for i in range(18)], (2.0, 0)),
        'jaw': B((0, 0), (0.1, 40), (0.5, 20), (2.1, 10), (2.3, 50), (2.6, 0)), 'lean': B((0, 0), (0.12, 8), (2.0, 6), (2.4, 0)),
        'tailp': B((0, 0), (0.12, -14), (2.0, -10), (2.4, 0)), 'hipz': B((0, 0), (0.2, 6), (2.0, 4), (2.4, 0)),
        'arch': B((0, 0), (0.12, 22), (2.0, 18), (2.4, -6), (2.6, 0)),   # hunched, a fore paw raised to its head as if to its ear
        'rf_y': B((0, 0), (0.25, 30), (1.8, 30), (2.1, 0)), 'rf_z': B((0, 0), (0.25, -22), (1.8, -22), (2.1, 0)), 'rf_x': B((0, 0), (0.25, -12), (1.8, -12), (2.1, 0)),
        'shift': B((0, 0), (0.25, -0.8), (1.8, -0.8), (2.1, 0))})
    e['g_startle'] = br.act(N, 1.5, {   # caught unaware: a jump sideways, landing low, blades out, a hiss
        'rooty': B((0, 0), (0.05, 0), (0.22, 20), (0.42, 0)), 'rootx': B((0, 0), (0.05, 0), (0.42, -24), (1.4, 0)),
        'rootyaw': B((0, 0), (0.42, 30), (1.4, 0)), 'crouch': B((0, 0), (0.05, -4), (0.42, 12), (1.2, 8), (1.5, 0)),
        'jaw': B((0, 0), (0.42, 56), (1.2, 40), (1.5, 0)), 'b:rightwingblade1:z': B((0, 0), (0.42, -30), (1.2, -30), (1.5, 0)),
        'b:leftwingblade1:z': B((0, 0), (0.42, 30), (1.2, 30), (1.5, 0)), 'tailp': B((0, 0), (0.3, 30), (1.2, 26), (1.5, 0)), 'neck': B((0, 0), (0.42, -10), (1.5, 0)),
        'arch': B((0, 0), (0.1, -10), (0.42, 30), (1.2, 26), (1.5, 0)), 'bend': B((0, 0), (0.42, -20), (1.2, -16), (1.5, 0))})   # the startled cat's hump
    e['g_turf_threat'] = br.act(N, 3.4, merge(idle_threat_beats(3.4), {'yaw': B((0, 0), (0.5, 30), (2.8, 30), (3.3, 0))}))
    e['g_victory'] = br.act(N, 4.0, {   # its prey down: it sits back, looks at it, licks a blade
        'crouch': B((0, 0), (0.8, -2), (3.4, -2), (4.0, 0)), 'lean': B((0, 0), (0.8, -14), (3.4, -14), (4.0, 0)),
        'neck': B((0, 0), (0.8, 20), (1.6, 20), (2.0, 10), (3.4, 10), (4.0, 0)), 'yaw': B((0, 0), (1.6, 0), (2.0, 50), (3.4, 50), (4.0, 0)),
        'jaw': B((0, 0), *[(2.1 + i * 0.16, 14 if i % 2 else 0) for i in range(8)], (4.0, 0)),
        'rf_y': B((0, 0), (1.8, 0), (2.1, 30), (3.3, 30), (3.6, 0)), 'rf_z': B((0, 0), (1.8, 0), (2.1, -24), (3.3, -24), (3.6, 0)),
        'rf_x': B((0, 0), (1.8, 0), (2.1, -14), (3.3, -14), (3.6, 0)), 'bend': B((0, 0), (1.6, 0), (2.0, 14), (3.4, 14), (4.0, 0)),
        'tail': B((0, 0), (1.0, 30), (3.4, 30), (4.0, 0))})
    e['g_eat'] = br.act(N, 4.4, {   # it tears at a kill: head down, wrenching back, chewing
        'crouch': B((0, 0), (0.6, 6), (4.0, 6), (4.4, 0)), 'lean': B((0, 0), (0.6, 8), (4.0, 8), (4.4, 0)),
        'neck': B((0, 0), (0.6, 22), *sum([[(1.0 + i * 0.9, 24), (1.35 + i * 0.9, 6), (1.6 + i * 0.9, 22)] for i in range(3)], []), (4.4, 0)),
        'hroll': B((0, 0), *sum([[(1.35 + i * 0.9, 16 if i % 2 else -16), (1.55 + i * 0.9, 0)] for i in range(3)], [])),
        'jaw': B((0, 0), *[(0.7 + i * 0.12, 30 if i % 2 else 4) for i in range(30)], (4.4, 0)), 'tail': B((0, 0), (1.0, 14), (2.5, -14), (4.0, 10), (4.4, 0)),
        'hipz': B((0, 0), *sum([[(1.35 + i * 0.9, 6), (1.6 + i * 0.9, 0)] for i in range(3)], []))})
    e['g_drink'] = br.act(N, 4.0, {   # at the water's edge: crouch, lap with quick nods, look up between
        'crouch': B((0, 0), (0.6, 8), (3.4, 8), (4.0, 0)), 'lean': B((0, 0), (0.6, 8), (3.4, 8), (4.0, 0)),
        'neck': B((0, 0), (0.6, 26), *[(0.8 + i * 0.14, 30 if i % 2 else 22) for i in range(12)], (2.6, 26), (2.9, 0), (3.2, 26), (3.4, 26), (4.0, 0)),
        'jaw': B((0, 0), *[(0.8 + i * 0.14, 12 if i % 2 else 2) for i in range(12)], (4.0, 0)), 'yaw': B((0, 0), (2.6, 0), (2.9, 30), (3.2, 0))})
    e['g_hot_hop'] = br.act(N, 1.6, {   # hot ground under it (lava, fire): it springs up, shakes a paw, lands to one side
        'rooty': B((0, 0), (0.1, 0), (0.3, 16), (0.55, 0)), 'rootx': B((0, 0), (0.55, 16), (1.5, 0)), 'crouch': B((0, 0), (0.1, 6), (0.6, 8), (1.4, 0)),
        'rf_y': B((0, 0), (0.6, 10), (1.2, 10), (1.4, 0)), 'b:righthand:z': B((0, 0), *[(0.6 + i * 0.06, 24 if i % 2 else -24) for i in range(10)], (1.3, 0)),
        'jaw': B((0, 0), (0.3, 40), (1.0, 10), (1.6, 0)), 'tailp': B((0, 0), (0.3, 30), (1.4, 0))})
    return e


def idle_threat_beats(L):
    up = [(0, 0), (0.6, 1), (L - 0.6, 1), (L, 0)]
    return {'crouch': B(*[(t, 3 * v) for t, v in up]), 'lean': B(*[(t, -3 * v) for t, v in up]),
            'b:rightwingblade1:z': B(*[(t, -28 * v) for t, v in up]), 'b:leftwingblade1:z': B(*[(t, 28 * v) for t, v in up]),
            'tailp': B(*[(t, 34 * v) for t, v in up]), 'b:tail3:x': B(*[(t, 30 * v) for t, v in up]),
            'jaw': B((0, 0), (0.8, 0), (1.0, 36), (L - 0.8, 36), (L - 0.4, 0))}


def hurt2():
    """More hurt: a part's own break, a trip, the heavy limp, exhaustion; and a sleep that lives (twitches, a dream, a resettle)."""
    h = {}
    h['g_break_right_blade'] = br.act(N, 2.2, {   # the blade snaps: the arm jerks up, it shakes it, looks at it
        'rf_y': B((0, 0), (0.12, 20), (1.6, 14), (2.0, 0)), 'b:rightarm:y': B((0, 0), *[(0.3 + i * 0.08, 14 if i % 2 else -14) for i in range(10)], (1.3, 0)),
        'yaw': B((0, 0), (0.2, -20), (1.0, 50), (1.7, 50), (2.1, 0)), 'neck': B((0, 0), (0.15, -26), (1.0, 24), (1.7, 24), (2.1, 0)),
        'jaw': B((0, 0), (0.1, 60), (0.8, 30), (2.0, 0)), 'shift': B((0, 0), (0.2, -0.8), (1.8, -0.6), (2.1, 0)), 'crouch': B((0, 0), (0.2, 6), (2.0, 0))})
    h['g_break_left_blade'] = br.act(N, 2.2, br.mirror({k: v for k, v in [
        ('rf_y', B((0, 0), (0.12, 20), (1.6, 14), (2.0, 0))), ('b:rightarm:y', B((0, 0), *[(0.3 + i * 0.08, 14 if i % 2 else -14) for i in range(10)], (1.3, 0))),
        ('yaw', B((0, 0), (0.2, -20), (1.0, 50), (1.7, 50), (2.1, 0))), ('neck', B((0, 0), (0.15, -26), (1.0, 24), (1.7, 24), (2.1, 0))),
        ('jaw', B((0, 0), (0.1, 60), (0.8, 30), (2.0, 0))), ('shift', B((0, 0), (0.2, -0.8), (1.8, -0.6), (2.1, 0))), ('crouch', B((0, 0), (0.2, 6), (2.0, 0)))]}, SWAP))
    h['g_break_tail_tip'] = br.act(N, 2.8, {   # the tail cut: it spins round after the stump, twice, snapping at it, then a furious roar
        'rootyaw': B((0, 0), (0.2, 0), (0.9, 200), (1.5, 360), (2.6, 360)),
        'yaw': B((0, 0), (0.2, 60), (1.4, 60), (1.8, 0)), 'neck': B((0, 0), (0.2, 20), (1.4, 20), (1.8, -24), (2.5, -20), (2.8, 0)),
        'jaw': B((0, 0), (0.4, 50), (0.6, 0), (0.9, 50), (1.1, 0), (1.8, 60), (2.5, 56), (2.8, 0)), 'tail': B((0, 0), (0.2, -40), (1.4, -40), (2.0, 0)),
        'crouch': B((0, 0), (0.2, 6), (1.5, 6), (2.6, 0)), 'lean': B((0, 0), (1.5, 0), (1.8, -12), (2.5, -10), (2.8, 0))})
    h['g_break_head'] = br.act(N, 2.0, {'neck': B((0, 0), (0.1, -40), (0.5, 20), (0.8, -10), (1.8, 0)),
                                        'hroll': B((0, 0), *[(0.5 + i * 0.08, 20 if i % 2 else -20) for i in range(10)], (1.4, 0)),
                                        'jaw': B((0, 0), (0.1, 66), (1.0, 20), (1.8, 0)), 'crouch': B((0, 0), (0.2, 8), (1.8, 0)), 'lean': B((0, 0), (0.1, -10), (0.6, 10), (1.8, 0))})
    h['g_trip'] = br.act(N, 2.4, {   # a leg gives at speed: it pitches forward onto its chest and skids, then scrambles up
        'lean': B((0, 0), (0.2, 8), (0.5, 10), (1.6, 9), (2.2, 0)), 'crouch': B((0, 0), (0.25, 10), (1.6, 10), (2.1, 0)),
        'rootz': B((0, 0), (0.6, -30), (2.2, 0)), 'neck': B((0, 0), (0.3, -30), (0.6, -20), (1.6, -22), (2.2, 0)), 'jaw': B((0, 0), (0.3, 50), (1.6, 20), (2.2, 0)),
        'lf_z': B((0, 0), (0.3, -14), (1.6, -14), (2.0, 0)), 'rf_z': B((0, 0), (0.3, -10), (1.6, -10), (2.0, 0)),
        'tailp': B((0, 0), (0.3, 40), (1.0, 20), (2.2, 0)), 'lh_y': B((0, 0), (1.4, 0), (1.6, 8), (1.8, 0)), 'rh_y': B((0, 0), (1.6, 0), (1.8, 8), (2.0, 0))})
    h['g_limp_heavy'] = br.gait(N, 2.2, WALK * 0.6, 0.66, 6, WALK_SEQ, limp='rh', drop=2, head_low=14, roll=6, bob=1.2, tail_amp=2, tail_lift=-8)

    def exhausted(c, t, p):   # spent: head hanging, panting, jaw slack and dripping, tail on the ground
        br_ = br.stand(N, c, t, crouch=7, breathe=3.0, rate=2.6, lean=6, arch=-10)
        br.look(N, c, t, 4 * math.sin(2 * math.pi * 0.15 * t), -34 + 4 * br_)
        c.add('jaw', 'rotation', t, 0, 22 + 10 * max(0, -br_))
        br.tail_sway(N, c, t, 1.0, rate=0.1, lift=-14)
    h['g_exhausted'] = br.idle(N, 4.4, exhausted)
    return h


def living_sleep(sleep):
    """Its own sleep (the source's pose) made to live: deep slow breaths, an ear-flick of the head, the tail tip curling and uncurling,
    a dreaming paddle of a fore paw, a resettle halfway (a 12 s loop)."""
    L = 12.0
    c = br.Clip(L, loop=True)
    # sample the source's pose (its first frame) and hold it as the base of every bone it keys
    bones = sleep.bones if isinstance(sleep, br.Clip) else sleep['bones']
    for b, chs in bones.items():
        for ch, keys in chs.items():
            if isinstance(keys, dict) and keys and all(br._isnum(k) for k in keys):
                k0 = keys[sorted(keys, key=float)[0]]
            else:
                k0 = keys.get('vector', keys) if isinstance(keys, dict) else keys
            v0 = k0 if isinstance(k0, list) else (k0.get('post') or k0.get('vector') or [0, 0, 0])
            v0 = [float(x) if not isinstance(x, str) else 0.0 for x in v0]
            for i in range(int(L * 4) + 1):
                c.key(b, ch, L * i / (L * 4), list(v0))
    for i in range(int(L * br.FPS) + 1):
        t = L * i / (L * br.FPS)
        breath = math.sin(2 * math.pi * t / 4.0)
        c.add('body', 'rotation', t, 0, 1.2 * breath)
        c.add('chest', 'rotation', t, 0, 1.8 * breath)
        flick = ease_keys([(0, 0), (3.0, 0), (3.1, 1), (3.25, -1), (3.4, 0), (L, 0)], t)
        c.add('head', 'rotation', t, 2, 8 * flick)
        c.add('tail3', 'rotation', t, 1, 16 * math.sin(2 * math.pi * t / 6.0))
        dream = ease_keys([(0, 0), (7.0, 0), (7.3, 1), (8.6, 1), (8.9, 0), (L, 0)], t)
        c.add('lowerrightarm', 'rotation', t, 0, 14 * math.sin(2 * math.pi * 2.2 * t) * dream)
        c.add('jaw', 'rotation', t, 0, 4 * dream * (0.5 + 0.5 * math.sin(2 * math.pi * 3 * t)))
        settle = ease_keys([(0, 0), (5.0, 0), (5.6, 1), (6.4, 0), (L, 0)], t)
        c.add('body', 'rotation', t, 2, 4 * settle)
        c.add('neck', 'rotation', t, 1, 8 * settle)
    return c


def circles():
    """Circling its prey (BeastGait's circle): a sidestep that also creeps forward, the body bent round toward what it circles, eyes on it."""
    m = {}
    for name, d in (('g_circle_l', -1), ('g_circle_r', 1)):
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -26 * d)
            c.add('head', 'rotation', t, 1, -8 * d)
            c.add('tail', 'rotation', t, 1, 12 * d)
        m[name] = br.gait(N, 1.5, WALK, 0.64, 7, WALK_SEQ, drop=5, bob=1.0, roll=3, head_low=8, tail_amp=6, tail_lift=4, extra=ex)
    return m



# ------------------------------------------------------------------------------------------------------------------------ round 4 (0.255)
# Owner on round 3: "you didn't even bother bending the body or the head or the arms, you don't have to keep them in a V position the entire
# time... you didn't bend the legs more". Every move below is written in the manner of Anjanath's approved moves (anjanath_anims.py: every
# control moves, 3-6 beats each, secondary action in the recovery) plus this rig's range: each limb has its own phrase (no held poses), the
# spine coils and uncoils, the neck chain leads and chases, the crouches load deep, the feet step and stamp. Lengths and hit times are the
# kit's (BeastKits): only the motion changed. Gate: tools/beast_range_audit.py.

def arm(f, *pts):
    """A fore paw's phrase: [(t, out, up, fwd), ...] (px from its tucked place: out +, up +, forward +)."""
    return {f + '_x': B(*[(t, x) for t, x, y, z in pts]), f + '_y': B(*[(t, y) for t, x, y, z in pts]),
            f + '_z': B(*[(t, -z) for t, x, y, z in pts])}


def leg(f, *pts):
    """A hind paw's phrase: [(t, up, fwd), ...]."""
    return {f + '_y': B(*[(t, y) for t, y, z in pts]), f + '_z': B(*[(t, -z) for t, y, z in pts])}


def shake(t0, n, amp, dt=0.09):
    return [(t0 + k * dt, amp * (1 if k % 2 == 0 else -1) * (1 - k / (n + 1))) for k in range(n)] + [(t0 + n * dt, 0)]


def j(*ds):
    out = {}
    for d in ds:
        out.update(d)
    return out


def r4_blade_cyclone():
    """Up on its hind legs it spins twice with its blades out, but nothing is held: it coils low first (arms folded to its chest, the spine
    wound to its left, looking back over its shoulder), springs up tall, and through the spin the leading arm cuts forward and across while
    the trailing arm sweeps back, the two swapping every half turn; the hind feet stamp the pivot, the spine bends into the turn and the head
    leads it, the tail streams out for balance; it drops onto its fore paws, compressing, and shakes its head."""
    L, H, s0, s1 = 4.0, 1.0, 0.9, 3.3
    half = (s1 - s0) / 4
    cut = []
    for k in range(5):
        t = s0 + k * half
        cut.append((t, k % 2))
    def phrase(side):   # side 0: the right arm leads on the even half turns
        pts = [(0, 0, 0, 0), (0.45, -8, 16, -10), (0.7, -6, 20, -8), (s0, 22, 34, 8)]
        for t, k in cut[1:]:
            lead = (k % 2 == side)
            pts.append((t - half * 0.5, 30 if lead else 14, 38 if lead else 22, 30 if lead else -18))
            pts.append((t, 18, 30, 6))
        pts += [(s1 + 0.2, 10, 30, 14), (s1 + 0.4, 0, 0, 12), (L - 0.3, 0, 0, 4), (L, 0, 0, 0)]
        return pts
    stamps_l = [(0, 0, 0)] + sum([[(s0 + k * 0.3, 0, 0), (s0 + k * 0.3 + 0.12, 9, 4), (s0 + k * 0.3 + 0.24, 0, 0)] for k in range(0, 8, 2)], []) + [(L, 0, 0)]
    stamps_r = [(0, 0, 0)] + sum([[(s0 + k * 0.3, 0, 0), (s0 + k * 0.3 + 0.12, 9, -4), (s0 + k * 0.3 + 0.24, 0, 0)] for k in range(1, 8, 2)], []) + [(L, 0, 0)]
    b = j(arm('rf', *phrase(0)), arm('lf', *phrase(1)), leg('lh', *stamps_l), leg('rh', *stamps_r))
    b.update({
        'crouch': B((0, 0), (0.45, 16), (0.7, 17), (s0, -4), *[(s0 + k * 0.3 + 0.12, 3 if k % 2 else 5) for k in range(8)], (s1, 2), (s1 + 0.35, 15), (s1 + 0.6, 10), (L - 0.15, 0)),
        'rear': B((0, 0), (0.7, 0), (s0, 74), (s1 - 0.1, 76), (s1 + 0.35, 0), (L, 0)),
        'rootyaw': B((0, 0), (0.45, -30), (s0, 0), (s1, 720), (L, 720)),
        'arch': B((0, 0), (0.45, 20), (0.7, 22), (s0, -18), (s1 - 0.2, -10), (s1 + 0.35, 24), (s1 + 0.7, 8), (L - 0.15, 0)),
        'bend': B((0, 0), (0.45, -26), (0.7, -28), (s0, 10), *[(s0 + half * (k + 0.5), 30 if k % 2 == 0 else 18) for k in range(4)], (s1 + 0.35, -10), (L - 0.15, 0)),
        'curl': B((0, 0), (0.45, -10), (s0, 12), *[(s0 + half * (k + 0.5), 16 if k % 2 == 0 else 6) for k in range(4)], (s1 + 0.35, 0)),
        'yaw': B((0, 0), (0.45, -50), (0.7, -55), (s0, 20), *[(s0 + half * (k + 0.5), 46 if k % 2 == 0 else 26) for k in range(4)], (s1 + 0.35, -10), (L - 0.15, 0)),
        'neck': B((0, 0), (0.45, 22), (0.7, 24), (s0, -30), *[(s0 + half * (k + 0.5), -14 if k % 2 == 0 else -26) for k in range(4)], (s1 + 0.3, 34), (s1 + 0.55, 12), (L - 0.15, 0)),
        'hroll': B((0, 0), (s0, -10), (s1, -10), (s1 + 0.4, 0), *shake(s1 + 0.45, 5, 16)),
        'jaw': B((0, 0), (0.45, 30), (0.7, 12), (s0, 66), (s1, 60), (s1 + 0.35, 20), (s1 + 0.5, 50), (L - 0.15, 0)),
        'tail': B((0, 0), (0.45, 34), (s0, -20), *[(s0 + half * (k + 0.5), -46 if k % 2 == 0 else -30) for k in range(4)], (s1 + 0.4, 20), (L, 0)),
        'tailp': B((0, 0), (0.45, -8), (s0, 26), (s1, 22), (s1 + 0.4, -10), (L - 0.2, 0)),
        'b:rightwingblade1:z': B((0, 0), (0.45, 10), (s0, -46), *[(s0 + half * (k + 0.5), -50 if k % 2 == 0 else -30) for k in range(4)], (s1 + 0.4, -10), (L - 0.2, 0)),
        'b:leftwingblade1:z': B((0, 0), (0.45, -10), (s0, 46), *[(s0 + half * (k + 0.5), 30 if k % 2 == 0 else 50) for k in range(4)], (s1 + 0.4, 10), (L - 0.2, 0))})
    return L, H, b


def r4_backflip():
    """Shadow Backflip: it sinks deep (legs folding, the spine humped), throws its head back and springs off all fours; in the air it curls
    into a ball (head to chest, paws drawn in, the tail whipping over), turns a full circle backward and opens out, the fore paws reaching
    for the ground first; it lands compressing hard, the tail slamming down in front, and snarls with a head shake."""
    L, H = 2.4, 0.62 * 2.4
    up, top = H - 0.55, H - 0.25
    b = j(arm('lf', (0, 0, 0, 0), (up - 0.25, -6, 4, -6), (up, 6, 10, 18), (top, -8, 26, -12), (H - 0.08, 10, 18, 20), (H + 0.1, 4, 0, 10), (H + 0.4, 0, 0, 4), (L, 0, 0, 0)),
          arm('rf', (0, 0, 0, 0), (up - 0.25, -6, 4, -6), (up, 6, 10, 18), (top, -8, 26, -12), (H - 0.06, 10, 18, 22), (H + 0.12, 4, 0, 10), (H + 0.4, 0, 0, 4), (L, 0, 0, 0)),
          leg('lh', (0, 0, 0), (up - 0.05, 0, 0), (up + 0.1, 6, -16), (top, 24, 18), (H, 8, 4), (H + 0.12, 0, 0), (L, 0, 0)),
          leg('rh', (0, 0, 0), (up - 0.05, 0, 0), (up + 0.1, 6, -18), (top, 24, 16), (H, 8, 4), (H + 0.14, 0, 0), (L, 0, 0)))
    b.update({'rootpitch': B((0, 0), (up, 0), (up + 0.25, -110), (H - 0.15, -270), (H + 0.12, -360), (L, -360)),
              'rooty': B((0, 0), (up, 0), (up + 0.25, 34), (top, 46), (H - 0.05, 16), (H + 0.12, 0)),
              'rootz': B((0, 0), (up, 0), (top, 16), (H + 0.12, 8), (L - 0.15, 0)),
              'crouch': B((0, 0), (up - 0.25, 17), (up, -8), (H + 0.12, 4), (H + 0.25, 16), (H + 0.6, 8), (L - 0.1, 0)),
              'arch': B((0, 0), (up - 0.25, 18), (up, -24), (up + 0.15, 30), (top + 0.1, 34), (H, -12), (H + 0.25, 22), (H + 0.6, 6), (L - 0.15, 0)),
              'bend': B((0, 0), (up - 0.25, -8), (top, 6), (H + 0.25, -14), (H + 0.7, 8), (L - 0.15, 0)),
              'neck': B((0, 0), (up - 0.25, 26), (up, -44), (up + 0.15, 50), (top + 0.1, 54), (H, 6), (H + 0.25, 30), (H + 0.5, -16), (L - 0.15, 0)),
              'yaw': B((0, 0), (H + 0.3, 0), (H + 0.45, 24), (H + 0.65, -18), (L - 0.15, 0)),
              'hroll': B((0, 0), *shake(H + 0.5, 5, 14)),
              'jaw': B((0, 0), (up - 0.1, 50), (top, 10), (H + 0.12, 56), (H + 0.5, 40), (L - 0.15, 0)),
              'tailp': B((0, 0), (up - 0.25, -8), (up + 0.1, 44), (top, 74), (H + 0.05, -32), (H + 0.3, -18), (L - 0.2, 0)),
              'tail': B((0, 0), (top, 10), (H + 0.1, -20), (H + 0.5, 16), (L, 0)),
              'b:tail2:x': B((0, 0), (up + 0.1, 24), (top, 52), (H + 0.12, -22), (L - 0.2, 0)),
              'b:tail3:x': B((0, 0), (up + 0.1, 24), (top, 50), (H + 0.12, -42), (L - 0.2, 0)),
              'b:rightwingblade1:z': B((0, 0), (up, -34), (top, -10), (H + 0.12, -44), (L - 0.2, 0)),
              'b:leftwingblade1:z': B((0, 0), (up, 34), (top, 10), (H + 0.12, 44), (L - 0.2, 0))})
    return L, H, b


def r4_spike_flick(L, H, high=False):
    """Its quill shot (Tail Spike Fan, the high throw of Spike Field): it braces wide on its fore paws (stepping out), hollows its back and
    swings the raised tail round over itself in a full arc, the head ducking under it and turning to watch, and whips it forward (or up) to
    fling the spikes, the whole spine snapping into a hump; it rocks back onto its haunches and settles, tail tip twitching."""
    w = H - 0.55
    b = j(arm('lf', (0, 0, 0, 0), (w, 0, 12, 0), (w + 0.15, 12, 0, 8), (H, 12, 0, 10), (H + 0.15, 10, 8, 14), (H + 0.3, 8, 0, 10), (L - 0.3, 0, 0, 0), (L, 0, 0, 0)),
          arm('rf', (0, 0, 0, 0), (w + 0.1, 0, 12, 0), (w + 0.25, 12, 0, 4), (H, 12, 0, 6), (H + 0.2, 8, 10, 12), (H + 0.35, 6, 0, 8), (L - 0.3, 0, 0, 0), (L, 0, 0, 0)),
          leg('lh', (0, 0, 0), (w, 0, 0), (w + 0.1, 8, -6), (w + 0.2, 0, -8), (L - 0.4, 0, -8), (L - 0.2, 6, -2), (L, 0, 0)))
    b.update({'crouch': B((0, 0), (w, 14), (H - 0.2, 10), (H, 4), (H + 0.25, 15), (H + 0.6, 8), (L - 0.15, 0)),
              'rear': B((0, 0), (w, 0), (H - 0.2, 40 if not high else 60), (H - 0.05, 46 if not high else 66), (H + 0.12, 6), (L - 0.2, 0)),
              'arch': B((0, 0), (w, 14), (H - 0.25, -24), (H - 0.05, -20), (H + 0.08, 26), (H + 0.4, 12), (L - 0.15, 0)),
              'bend': B((0, 0), (w, 12), (H - 0.25, -16), (H, 14), (H + 0.5, -6), (L - 0.15, 0)),
              'curl': B((0, 0), (H - 0.25, -8), (H, 10), (L - 0.15, 0)),
              'neck': B((0, 0), (w, 14), (H - 0.25, 32), (H - 0.05, 36), (H + 0.1, -18), (H + 0.4, -6), (L - 0.15, 0)),
              'yaw': B((0, 0), (w, -20), (H - 0.25, 34), (H, -12), (H + 0.5, 16), (L - 0.15, 0)),
              'hroll': B((0, 0), (H - 0.25, 16), (H, -8), (L - 0.3, 0)),
              'jaw': B((0, 0), (w, 20), (H - 0.1, 12), (H + 0.05, 62), (H + 0.45, 14), (L - 0.15, 0)),
              'tail': B((0, 0), (w, -40), (H - 0.3, 30), (H - 0.1, 44), (H + 0.15, -20), (H + 0.5, 10), (L, 0)),
              'tailp': B((0, 0), (w, 24), (H - 0.3, 66), (H - 0.05, 72), (H, 12 if not high else 50), (H + 0.3, 4), (L - 0.2, 0)),
              'b:tail3:x': B((0, 0), (w, 30), (H - 0.1, 44), (H, -24 if not high else -60), (H + 0.6, 0), *[(H + 0.7 + k * 0.08, 14 if k % 2 else -14) for k in range(5)], (L, 0)),
              'b:spikes1:x': B((0, 0), (H - 0.3, -24), (H, 14), (L - 0.2, 0)),
              'b:rightwingblade1:z': B((0, 0), (w, -24), (H + 0.3, -18), (L - 0.2, 0)), 'b:leftwingblade1:z': B((0, 0), (w, 24), (H + 0.3, 18), (L - 0.2, 0))})
    return b


def r4_tail_slam_leap():
    """Spiked Tail Slam (Tail Guillotine): a snarl and a deep crouch, it springs and turns its rear on the hunter in the air (legs tucked, the
    spine hollowed to swing the tail high, the head turned back to keep its eyes on it), lands planted, and the spine snaps into a hump as the
    tail comes down overhead; the fore paws brace wide on the impact; it turns back round with a hiss."""
    L, H = 2.8, 0.55 * 2.8
    lp = H - 0.42
    b = leap_turn_slam(L, lp, [H])
    b.update(j(arm('lf', (0, 0, 0, 0), (lp - 0.25, -6, 6, -6), (lp + 0.1, 0, 22, 10), (H - 0.15, 4, 14, 6), (H - 0.04, 14, 0, 4), (H + 0.3, 12, 0, 6), (L - 0.4, 0, 0, 0), (L, 0, 0, 0)),
               arm('rf', (0, 0, 0, 0), (lp - 0.25, -6, 6, -6), (lp + 0.1, 0, 22, 10), (H - 0.15, 4, 14, 6), (H - 0.02, 14, 0, 4), (H + 0.3, 12, 0, 6), (L - 0.35, 0, 0, 0), (L, 0, 0, 0)),
               leg('lh', (0, 0, 0), (lp - 0.05, 0, 0), (lp + 0.15, 18, -8), (H - 0.06, 6, 0), (H, 0, 0), (L - 0.6, 0, 0), (L - 0.45, 10, 6), (L - 0.3, 0, 4), (L, 0, 0)),
               leg('rh', (0, 0, 0), (lp - 0.05, 0, 0), (lp + 0.15, 18, -8), (H - 0.06, 6, 0), (H, 0, 0), (L - 0.5, 0, 0), (L - 0.35, 10, -6), (L - 0.2, 0, -2), (L, 0, 0))))
    b['crouch'] = B((0, 0), (lp - 0.3, 16), (lp, -6), (H - 0.02, 2), (H + 0.1, 14), (H + 0.4, 8), (L - 0.3, 3), (L - 0.1, 0))
    b['bend'] = B((0, 0), (lp - 0.3, -10), (lp + 0.2, 18), (H, 0), (L - 0.5, 0), (L - 0.3, -16), (L - 0.1, 0))
    b['curl'] = B((0, 0), (lp + 0.2, 12), (H, 0), (L - 0.3, -8), (L - 0.1, 0))
    b['hroll'] = B((0, 0), (H + 0.3, 0), *shake(H + 0.35, 4, 12), (L - 0.4, 0))
    b['arch'] = B((0, 0), (lp - 0.3, 18), (lp, -14), (H - 0.1, -24), (H + 0.05, 26), (H + 0.4, 10), (L - 0.15, 0))
    return L, H, b


def r4_quick_bite():
    """Quick Bite: weight back and the head drawn up and away to one side (the spine bending that way), the near fore paw lifting, then a
    snapping lunge across: the paw steps long, the spine whips straight and over, the head snaps down onto it; a toss of the head after."""
    L, H = 1.3, 0.55
    b = quick_bite(H, L, 1)
    b.update(j(arm('lf', (0, 0, 0, 0), (H - 0.32, -4, 18, -4), (H - 0.1, 2, 10, 14), (H, 4, 0, 18), (L - 0.3, 4, 0, 16), (L - 0.12, 0, 6, 6), (L, 0, 0, 0)),
               arm('rf', (0, 0, 0, 0), (H - 0.32, 6, 0, -6), (H, 0, 0, 4), (H + 0.15, 0, 10, 10), (H + 0.3, 0, 0, 12), (L - 0.1, 0, 0, 0)),
               leg('rh', (0, 0, 0), (H - 0.1, 0, 0), (H, 10, 10), (H + 0.12, 0, 14), (L - 0.2, 0, 6), (L, 0, 0)),
               leg('lh', (0, 0, 0), (H - 0.32, 0, -6), (H - 0.05, 0, -8), (H + 0.08, 10, 4), (H + 0.2, 0, 12), (L - 0.2, 0, 4), (L, 0, 0))))
    b['crouch'] = B((0, 0), (H - 0.32, 12), (H - 0.05, 4), (H + 0.15, 9), (L - 0.15, 0))
    b['neck'] = B((0, 0), (H - 0.32, -36), (H - 0.04, 12), (H + 0.12, 18), (H + 0.35, -10), (L - 0.15, 0))
    b['hroll'] = B((0, 0), (H - 0.32, -16), (H, 8), (H + 0.3, 0), *shake(H + 0.32, 3, 12, 0.07))
    b['shift'] = B((0, 0), (H - 0.32, -0.8), (H, 0.8), (L - 0.2, 0))
    b['tailp'] = B((0, 0), (H - 0.3, 10), (H, -6), (L - 0.2, 0))
    return L, H, b


def r4_paw_swipe():
    """A cat's swat: weight onto the other three legs (the hips rolling away), the paw raised high and cocked out, batted across and down in
    front, followed by a second, smaller bat; the head and spine turn with each; the hind feet shuffle."""
    L, H = 1.2, 0.5
    b = j(arm('rf', (0, 0, 0, 0), (H - 0.28, 18, 34, 0), (H - 0.05, 8, 14, 18), (H + 0.05, -16, 2, 22), (H + 0.2, 4, 22, 12), (H + 0.32, -10, 4, 18), (L - 0.15, 0, 0, 0), (L, 0, 0, 0)),
          arm('lf', (0, 0, 0, 0), (H - 0.28, 6, 0, -6), (H, 0, 0, 2), (L, 0, 0, 0)),
          leg('lh', (0, 0, 0), (H - 0.2, 0, 0), (H - 0.1, 8, 4), (H, 0, 6), (L - 0.2, 0, 2), (L, 0, 0)),
          leg('rh', (0, 0, 0), (H + 0.1, 0, 0), (H + 0.2, 8, 4), (H + 0.3, 0, 4), (L, 0, 0)))
    b.update({'crouch': B((0, 0), (H - 0.28, 12), (H, 6), (H + 0.25, 10), (L - 0.15, 0)), 'shift': B((0, 0), (H - 0.28, -0.9), (H, 0.3), (H + 0.3, -0.4), (L - 0.15, 0)),
              'bend': B((0, 0), (H - 0.28, -16), (H, 16), (H + 0.2, -6), (H + 0.32, 12), (L - 0.15, 0)), 'curl': B((0, 0), (H - 0.28, 10), (H, -12), (L - 0.15, 0)),
              'arch': B((0, 0), (H - 0.28, 12), (H, -6), (L - 0.15, 0)), 'lean': B((0, 0), (H - 0.28, -6), (H, 6), (L - 0.15, 0)),
              'neck': B((0, 0), (H - 0.28, -24), (H, 22), (H + 0.2, 4), (H + 0.32, 20), (L - 0.15, 0)), 'yaw': B((0, 0), (H - 0.28, -22), (H, 28), (H + 0.2, 10), (H + 0.32, 24), (L - 0.15, 0)),
              'hroll': B((0, 0), (H - 0.28, 12), (H, -12), (L - 0.15, 0)), 'jaw': B((0, 0), (H - 0.2, 34), (H, 10), (H + 0.3, 30), (L - 0.15, 0)),
              'tail': B((0, 0), (H - 0.2, -26), (H + 0.1, 28), (H + 0.35, -10), (L, 0)), 'tailp': B((0, 0), (H - 0.2, 8), (H + 0.2, -4), (L, 0))})
    return L, H, b


def r4_hip_check():
    """A flank body-slam: it steps its near legs out and loads away (the spine bent from the hunter, the head turned to watch), then throws
    its whole side into them: the spine snaps into a C toward them, the near legs drive and the far ones push off the ground, the head
    whips round and snaps; it rights itself with a stagger-step."""
    L, H = 1.5, 0.6
    b = hip_check(H, L, 1)
    b.update(j(arm('rf', (0, 0, 0, 0), (H - 0.35, -12, 14, -6), (H - 0.2, -14, 0, -4), (H, 30, 26, -6), (H + 0.15, 28, 0, 4), (L - 0.3, 10, 0, 0), (L - 0.15, 0, 10, 0), (L, 0, 0, 0)),
               arm('lf', (0, 0, 0, 0), (H - 0.3, 8, 0, 6), (H - 0.05, -14, 26, 10), (H + 0.15, -6, 0, 6), (L - 0.2, 0, 0, 0)),
               leg('rh', (0, 0, 0), (H - 0.35, 0, 0), (H - 0.2, 10, 0), (H - 0.1, 0, -6), (H + 0.25, 0, -6), (L - 0.3, 8, -2), (L - 0.15, 0, 0)),
               leg('lh', (0, 0, 0), (H - 0.1, 0, 0), (H, 10, 4), (H + 0.15, 0, 4), (L - 0.2, 0, 0))))
    b['crouch'] = B((0, 0), (H - 0.35, 14), (H - 0.05, 3), (H + 0.15, 10), (L - 0.3, 6), (L - 0.15, 0))
    b['neck'] = B((0, 0), (H - 0.35, -22), (H, 26), (H + 0.3, -16), (L - 0.15, 0))
    b['arch'] = B((0, 0), (H - 0.35, 14), (H, -10), (L - 0.2, 0))
    b['hroll'] = B((0, 0), (H, 14), (H + 0.15, -10), (H + 0.3, 6), (H + 0.45, 0))
    b['tailp'] = B((0, 0), (H - 0.3, 6), (H, 18), (L - 0.2, 0))
    return L, H, b


def r4_hind_kick():
    """For whoever stands behind: fore paws planted wide and forward, the spine humps to gather both hind legs under it, it drops its chest
    and bucks both hind legs out straight behind (the spine snapping hollow), looks back past its flank at what it hit, and comes down
    stamping."""
    L, H = 1.6, 0.7
    b = hind_kick(H, L)
    b.update(j(arm('lf', (0, 0, 0, 0), (H - 0.35, 10, 10, 8), (H - 0.25, 12, 0, 12), (H + 0.4, 12, 0, 12), (L - 0.2, 0, 6, 4), (L, 0, 0, 0)),
               arm('rf', (0, 0, 0, 0), (H - 0.3, 10, 10, 8), (H - 0.2, 12, 0, 12), (H + 0.45, 12, 0, 12), (L - 0.15, 0, 6, 4), (L, 0, 0, 0))))
    b['crouch'] = B((0, 0), (H - 0.35, 16), (H, -6), (H + 0.3, 4), (H + 0.45, 14), (L - 0.2, 0))
    b['neck'] = B((0, 0), (H - 0.35, 20), (H, -26), (H + 0.3, -18), (L - 0.2, 0))
    b['hroll'] = B((0, 0), (H, 16), (H + 0.3, 10), (L - 0.2, 0))
    b['lh_y'] = B((0, 0), (H - 0.3, 8), (H, 26), (H + 0.25, 16), (H + 0.42, 0), (H + 0.5, 8), (H + 0.6, 0))
    b['rh_y'] = B((0, 0), (H - 0.28, 8), (H + 0.03, 26), (H + 0.27, 16), (H + 0.44, 0), (H + 0.58, 8), (H + 0.68, 0))
    return L, H, b


def r4_rising_cut():
    """From flat on the ground (the spine low and coiled away, the right paw drawn back low under its chest, the left braced), it uncoils
    upward: the right paw sweeps from the ground in front up over its head (the blade cutting through), the body rising onto its hind legs
    after the cut, head thrown back; then it comes down on both fore paws, stamping, and lowers its head growling."""
    L, H = 1.9, 0.85
    b = rising_cut(H, L)
    b.update(j(arm('rf', (0, 0, 0, 0), (H - 0.45, -10, 4, -6), (H - 0.1, -12, 2, 24), (H + 0.1, 8, 46, 14), (H + 0.35, 16, 44, 4), (H + 0.6, 6, 8, 10), (H + 0.7, 4, 0, 8), (L - 0.15, 0, 0, 0)),
               arm('lf', (0, 0, 0, 0), (H - 0.45, 12, 0, 10), (H, 12, 0, 10), (H + 0.15, 4, 24, 8), (H + 0.6, 6, 10, 10), (H + 0.72, 6, 0, 8), (L - 0.15, 0, 0, 0)),
               leg('lh', (0, 0, 0), (H - 0.1, 0, 0), (H + 0.05, 8, 6), (H + 0.15, 0, 8), (L - 0.3, 0, 4), (L, 0, 0))))
    b['crouch'] = B((0, 0), (H - 0.45, 17), (H - 0.1, 14), (H + 0.05, -6), (H + 0.3, -4), (H + 0.72, 12), (L - 0.2, 0))
    b['neck'] = B((0, 0), (H - 0.45, 26), (H + 0.1, -34), (H + 0.4, -30), (H + 0.72, 20), (L - 0.2, 0))
    b['hroll'] = B((0, 0), (H + 0.75, 0), *shake(H + 0.8, 4, 8, 0.06))
    b['jaw'] = B((0, 0), (H - 0.2, 10), (H, 50), (H + 0.4, 30), (H + 0.8, 12), *[(H + 0.85 + k * 0.05, 10 if k % 2 else 4) for k in range(5)], (L - 0.15, 0))
    return L, H, b


def r4_tail_whip():
    L, H = 1.9, 0.85
    b = tail_whip(H, L, 1)
    b.update(j(arm('rf', (0, 0, 0, 0), (H - 0.45, 0, 10, -6), (H - 0.3, 6, 0, -4), (H, -6, 12, 6), (H + 0.15, 4, 0, 8), (L - 0.2, 0, 0, 0)),
               arm('lf', (0, 0, 0, 0), (H - 0.4, -6, 0, 4), (H - 0.05, 16, 14, 0), (H + 0.1, 16, 0, -4), (L - 0.2, 0, 0, 0)),
               leg('lh', (0, 0, 0), (H - 0.45, 0, 0), (H - 0.35, 10, -4), (H - 0.25, 0, -6), (H, 0, -6), (H + 0.1, 8, 0), (H + 0.2, 0, 2), (L - 0.2, 0, 0)),
               leg('rh', (0, 0, 0), (H - 0.1, 0, 0), (H, 10, 6), (H + 0.12, 0, 8), (L - 0.2, 0, 2), (L, 0, 0))))
    b['crouch'] = B((0, 0), (H - 0.45, 15), (H, 6), (H + 0.25, 11), (L - 0.15, 0))
    b['arch'] = B((0, 0), (H - 0.45, 14), (H, -12), (L - 0.15, 0))
    b['hroll'] = B((0, 0), (H - 0.4, -14), (H, 16), (H + 0.3, 0))
    b['neck'] = B((0, 0), (H - 0.45, 16), (H, -18), (H + 0.35, 8), (L - 0.15, 0))
    return L, H, b


def r4_tail_lash():
    L, H = 1.8, 0.75
    b = tail_lash_back(H, L)
    b.update(j(arm('lf', (0, 0, 0, 0), (H - 0.35, 12, 0, 6), (H, 4, 14, -6), (H + 0.15, 8, 0, -4), (L - 0.15, 0, 0, 0)),
               arm('rf', (0, 0, 0, 0), (H - 0.3, -6, 12, 0), (H - 0.1, 10, 0, 6), (L - 0.15, 0, 0, 0)),
               leg('lh', (0, 0, 0), (H - 0.35, 0, 0), (H - 0.25, 10, 4), (H - 0.15, 0, 6), (H + 0.1, 0, 6), (H + 0.2, 8, 0), (H + 0.3, 0, 0)),
               leg('rh', (0, 0, 0), (H - 0.05, 0, 0), (H + 0.05, 10, -6), (H + 0.15, 0, -8), (L - 0.2, 0, 0))))
    b.update({'crouch': B((0, 0), (H - 0.35, 15), (H, 6), (H + 0.3, 12), (L - 0.15, 0)), 'arch': B((0, 0), (H - 0.35, 16), (H, -14), (L - 0.15, 0)),
              'neck': B((0, 0), (H - 0.35, 12), (H, -20), (H + 0.3, -10), (L - 0.15, 0)), 'hroll': B((0, 0), (H, 14), (H + 0.3, -8), (L - 0.15, 0)),
              'jaw': B((0, 0), (H - 0.2, 20), (H, 54), (H + 0.4, 14), (L - 0.15, 0)), 'shift': B((0, 0), (H - 0.35, 0.7), (H, -0.7), (L - 0.2, 0))})
    return L, H, b


def r4_tail_impale():
    """Tail Impale: braced wide (fore paws stepping out, hind feet planting back), the spine hollows to arch the tail over its shoulder and
    humps to drive it into the ground before it; stuck, it hauls (the body leaning back, the hind legs digging in step by step, the fore
    paws clawing, the head thrashing), and tears it out, rocking forward with a roar."""
    L, H, yank = 3.0, 0.95, 2.0
    b = tail_impale(H, L, yank)
    pull = [H + 0.25 + k * 0.22 for k in range(4)]
    b.update(j(arm('lf', (0, 0, 0, 0), (H - 0.45, 12, 10, 6), (H - 0.3, 14, 0, 10), *[(p, 14, 10 if k % 2 == 0 else 0, 12 - 4 * (k % 2)) for k, p in enumerate(pull)], (yank, 14, 0, 6), (yank + 0.2, 6, 18, 18), (yank + 0.35, 6, 0, 16), (L - 0.2, 0, 0, 0)),
               arm('rf', (0, 0, 0, 0), (H - 0.4, 12, 10, 6), (H - 0.25, 14, 0, 10), *[(p + 0.11, 14, 10 if k % 2 == 0 else 0, 12 - 4 * (k % 2)) for k, p in enumerate(pull)], (yank, 14, 0, 6), (yank + 0.25, 6, 18, 18), (yank + 0.4, 6, 0, 16), (L - 0.2, 0, 0, 0)),
               leg('lh', (0, 0, 0), *[(p, 8 if k % 2 == 0 else 0, -4 - 3 * k) for k, p in enumerate(pull)], (yank, 0, -12), (yank + 0.3, 8, -4), (yank + 0.45, 0, 0)),
               leg('rh', (0, 0, 0), *[(p + 0.11, 8 if k % 2 == 0 else 0, -4 - 3 * k) for k, p in enumerate(pull)], (yank, 0, -12), (yank + 0.35, 8, -4), (yank + 0.5, 0, 0))))
    b['crouch'] = B((0, 0), (H - 0.45, 12), (H, 9), *[(p, 13 if k % 2 == 0 else 9) for k, p in enumerate(pull)], (yank, 14), (yank + 0.15, 0), (yank + 0.4, 10), (L - 0.15, 0))
    b['arch'] = B((0, 0), (H - 0.45, -20), (H, 22), (H + 0.25, -10), *[(p, -14 if k % 2 == 0 else -6) for k, p in enumerate(pull)], (yank, -16), (yank + 0.15, 22), (L - 0.15, 0))
    b['bend'] = B((0, 0), *[(p, 14 if k % 2 == 0 else -14) for k, p in enumerate(pull)], (yank, 0))
    b['hroll'] = B((0, 0), *[(p, 16 if k % 2 == 0 else -16) for k, p in enumerate(pull)], (yank, 0), *shake(yank + 0.5, 4, 10))
    b['yaw'] = B((0, 0), (H - 0.45, -20), (H, -26), *[(p, 20 if k % 2 == 0 else -10) for k, p in enumerate(pull)], (yank, -10), (L - 0.15, 0))
    return L, H, b


def r4_lunge_bite():
    L, H = 2.2, 0.48 * 2.2
    b = lunge_bite(H, L)
    b.update(j(arm('lf', (0, 0, 0, 0), (H - 0.3, -10, 6, -14), (H - 0.12, 8, 32, 26), (H, 8, 0, 38), (L - 0.5, 6, 0, 34), (L - 0.3, 0, 12, 12), (L - 0.15, 0, 0, 0)),
               arm('rf', (0, 0, 0, 0), (H - 0.3, -10, 6, -14), (H - 0.05, 8, 32, 26), (H + 0.07, 8, 0, 38), (L - 0.45, 6, 0, 34), (L - 0.25, 0, 12, 12), (L - 0.1, 0, 0, 0)),
               leg('lh', (0, 0, 0), (H - 0.3, 0, -6), (H, 0, -10), (H + 0.1, 10, 4), (H + 0.25, 0, 12), (L - 0.3, 0, 4), (L, 0, 0)),
               leg('rh', (0, 0, 0), (H - 0.3, 0, -6), (H, 0, -10), (H + 0.16, 10, 4), (H + 0.3, 0, 12), (L - 0.25, 0, 4), (L, 0, 0))))
    b['crouch'] = B((0, 0), (H - 0.3, 16), (H, 2), (H + 0.3, 8), (L - 0.3, 0))
    b['neck'] = B((0, 0), (H - 0.3, -38), (H - 0.05, -26), (H + 0.1, 12), (H + 0.35, -14), (L - 0.3, 0))   # drawn up and back, then shot out
    b['yaw'] = B((0, 0), (H + 0.15, 0), *[(H + 0.2 + k * 0.1, 18 if k % 2 == 0 else -18) for k in range(5)], (H + 0.75, 0))
    b['hroll'] = B((0, 0), *shake(H + 0.15, 5, 18))
    b['tail'] = B((0, 0), (H - 0.3, -24), (H, 30), (H + 0.3, -20), (H + 0.6, 14), (L, 0))
    b['tailp'] = B((0, 0), (H - 0.3, -10), (H, 22), (H + 0.4, 6), (L - 0.2, 0))
    return L, H, b


def r4_backhop_quills():
    L, H = 2.1, 1.15
    b = merge(window(hop(1.0, 0, back=True), 0, 0.8), window(r4_spike_flick(2.1, 1.15), 0.8, 2.1))
    b['rootz'] = B((0, 0), (0.2, 0), (0.55, 40), (2.0, 0))
    b['rooty'] = B((0, 0), (0.2, 0), (0.38, 22), (0.6, 0))
    b['neck'] = B((0, 0), (0.15, 18), (0.4, -20), (0.65, 10), (0.9, 30), (1.1, 34), (1.25, -16), (1.6, -4), (L - 0.15, 0))
    b['yaw'] = B((0, 0), (0.4, 0), (0.9, 30), (1.15, -10), (1.6, 14), (L - 0.15, 0))
    return L, H, b


def r4_stomp_paws():
    L, H = 1.9, 0.9
    b = stomp_paws(H, L)
    b.update(j(arm('lf', (0, 0, 0, 0), (H - 0.5, -6, 10, -6), (H - 0.35, 16, 48, 4), (H - 0.1, 14, 40, 10), (H, 6, 0, 8), (H + 0.3, 6, 0, 8), (L - 0.2, 0, 0, 0)),
               arm('rf', (0, 0, 0, 0), (H - 0.48, -6, 10, -6), (H - 0.33, 16, 48, 4), (H - 0.08, 14, 40, 10), (H + 0.02, 6, 0, 8), (H + 0.3, 6, 0, 8), (L - 0.2, 0, 0, 0)),
               leg('lh', (0, 0, 0), (H - 0.45, 0, 0), (H - 0.35, 8, 4), (H - 0.25, 0, 6), (L - 0.3, 0, 2), (L, 0, 0))))
    b['crouch'] = B((0, 0), (H - 0.5, 14), (H - 0.35, 0), (H, 14), (H + 0.3, 10), (L - 0.3, 0))
    b['bend'] = B((0, 0), (H - 0.4, 10), (H, -8), (H + 0.4, 6), (L - 0.2, 0))
    b['yaw'] = B((0, 0), (H - 0.4, -14), (H, 0), (H + 0.3, 20), (H + 0.55, -16), (L - 0.15, 0))
    b['hroll'] = B((0, 0), (H + 0.1, 0), *shake(H + 0.15, 4, 12))
    b['tail'] = B((0, 0), (H - 0.4, -26), (H, 30), (H + 0.3, -18), (H + 0.6, 10), (L, 0))
    b['tailp'] = B((0, 0), (H - 0.45, 30), (H, -12), (H + 0.4, 8), (L - 0.2, 0))
    return L, H, b


def r4_furious():
    """Furious Tail Slam: a sideways walk with its eyes locked (real steps: legs crossing, the spine swinging with each, the head held
    dead still on the hunter), then the leaping turn and two slams, the fore paws bracing and re-planting between them, a roar after."""
    L = 3.6
    b = merge(window(side_stalk(L, 1.0), 0, 1.0), window(leap_turn_slam(L, 1.35, [1.7, 2.3]), 1.0, L))
    st = [k * 1.0 / 6 for k in range(7)]
    b.update(j(arm('lf', (0, 0, 0, 0), *[(t, 6 if k % 2 else -4, 12 if k % 2 == 0 else 0, 4) for k, t in enumerate(st)], (1.1, -6, 8, -6), (1.45, 0, 24, 12), (1.66, 14, 0, 6), (2.0, 4, 14, 8), (2.26, 14, 0, 6), (2.7, 10, 0, 6), (L - 0.3, 0, 0, 0)),
               arm('rf', (0, 0, 0, 0), *[(t, -4 if k % 2 else 6, 0 if k % 2 == 0 else 12, 4) for k, t in enumerate(st)], (1.1, -6, 8, -6), (1.45, 0, 24, 12), (1.68, 14, 0, 6), (2.0, 4, 14, 8), (2.28, 14, 0, 6), (2.7, 10, 0, 6), (L - 0.3, 0, 0, 0))))
    b['bend'] = B((0, 0), *[(t, 10 if k % 2 else -10) for k, t in enumerate(st)], (1.2, -10), (1.5, 16), (1.7, 0), (2.0, -12), (2.3, 0), (L - 0.3, 0))
    b['curl'] = B((0, 0), (1.5, 12), (1.7, 0), (2.0, -10), (2.3, 0), (L - 0.3, 0))
    b['yaw'] = B((0, 0), *[(t, -8 if k % 2 else 8) for k, t in enumerate(st)], (1.6, 50), (2.6, 50), (L - 0.15, 0))
    b['crouch'] = B((0, 0), *[(t, 6 if k % 2 else 9) for k, t in enumerate(st)], (1.25, 16), (1.4, -6), (1.68, 2), (1.8, 14), (2.0, 6), (2.28, 2), (2.4, 16), (2.8, 8), (L - 0.15, 0))
    b['jaw'] = B((0, 0), (0.5, 10), (1.0, 30), (1.7, 40), (2.3, 44), (2.7, 66), (3.2, 50), (L - 0.15, 0))
    b['hroll'] = B((0, 0), (2.7, 0), *shake(2.75, 6, 10, 0.08))
    return L, 1.7, b


def r4_spike_field():
    L, H = 2.6, 1.2
    b = r4_spike_flick(L, H, high=True)
    b['tail'] = B((0, 0), (H - 0.55, -40), (H - 0.3, 20), (H - 0.1, 44), (H + 0.15, -30), (H + 0.5, 12), (L, 0))
    b['yaw'] = B((0, 0), (H - 0.55, 24), (H - 0.3, -30), (H, 26), (H + 0.4, -12), (L - 0.15, 0))
    return L, H, b


def round4(src):
    """The round-4 versions of the kit's moves (they replace the earlier clips of the same names)."""
    out = {}
    for name, fn, trail in (('blade_cyclone', r4_blade_cyclone, ('sweep', 2.2)), ('g_flip_slam', r4_backflip, ('slam', None)),
                            ('g_tail_slam', r4_tail_slam_leap, ('slam', None)), ('quick_bite', r4_quick_bite, None), ('paw_swipe', r4_paw_swipe, None),
                            ('hip_check', r4_hip_check, None), ('hind_kick', r4_hind_kick, None), ('rising_cut', r4_rising_cut, ('slash', None)),
                            ('tail_whip', r4_tail_whip, None), ('tail_lash_back', r4_tail_lash, ('sweep', None)), ('tail_impale', r4_tail_impale, None),
                            ('g_lunge_bite', r4_lunge_bite, None), ('backhop_quills', r4_backhop_quills, None), ('stomp_paws', r4_stomp_paws, ('slam', None)),
                            ('furious_slam', r4_furious, ('slam', 2.3)), ('spike_field', r4_spike_field, None)):
        L, H, beats = fn()
        c = br.act(N, L, beats)
        if trail:
            with_trail(c, src, trail[0], trail[1] or H, L)
        out[name] = c
        HITS[name] = H / L
    L, H = 2.6, 1.2
    out['tail_spike_fan'] = br.act(N, L, r4_spike_flick(L, H))
    HITS['tail_spike_fan'] = H / L
    return out


def build():
    src = json.load(open(ANIM))['animations']
    clips = {}
    clips.update(movement())
    clips.update(idles())
    clips.update(environment())
    clips.update(reactions())
    clips.update(hunt())
    clips.update(attacks(src))
    clips.update(attacks2(src))
    clips.update(round4(src))
    clips.update(idles2())
    clips.update(world2())
    clips.update(hurt2())
    clips.update(circles())
    clips['g_sleep'] = living_sleep(clips['g_sleep'])
    # the mod's own `sleep` stays (owner rule: keep the originals); `g_sleep` is ours, for the Hunt
    return clips


if __name__ == '__main__':
    clips = build()
    if '--hits' in sys.argv:
        for k, v in sorted(HITS.items()):
            print('%-22s L=%.2f hit=%.3f' % (k, clips[k].length, v))
        sys.exit(0)
    br.check(N, clips, ['walk', 'g_trot', 'g_gallop', 'run', 'g_prowl', 'g_circle_l', 'g_limp_heavy', 'g_limp_hind_r', 'g_strafe_l'])
    if '--check' in sys.argv:
        sys.exit(0)
    keep = {'nargaattack1', 'nargaattack2', 'nargaattack3', 'nargaattack4', 'nargaattack5', 'nargawildassault', 'leap', 'nargaroar', 'sleep', 'idle',
            'walk', 'run', 'death', 'spawn'}
    data = json.load(open(ANIM))
    for k in [k for k in data['animations'] if k in GONE or k.startswith('zz_')]:
        del data['animations'][k]
    json.dump(data, open(ANIM, 'w'), separators=(',', ':'))
    n = br.write(ANIM, clips, keep_names=keep, hidden=FX)
    print('wrote %d clips to %s' % (n, ANIM))
