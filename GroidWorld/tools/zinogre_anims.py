#!/usr/bin/env python3
"""Zinogre's clips (and Stygian Zinogre's: the same model and file), on the shared rig library (tools/beastrig.py;
docs/beasts/BEAST_PLAYBOOK.md; docs/beasts/ZINOGRE.md).

THE BRIEF
  Body: a Fanged Wyvern built like a great wolf: four legs (thick, upright fore legs with heavy paws; hind legs with a long hock), a deep
  chest, a short neck under a horned head, a heavy four-piece tail ending in a hooked, bladed club. 12 blocks long at its drawn size (1.4).
  Character: *proud, agile, electric*. At rest it stands tall and watches the sky; it shakes like a dog, sits, howls. In a fight it circles
  low with its hackles up, hops back and to the side like a boxer, and gathers itself before every blow.
  Weapons: the fore paws (overhead slams, the signature), the head (bite, horn ram), the tail club (a somersault slam, a hammer, a spin),
  its whole body (hip checks, a shoulder charge, a back press), and its thunder (it charges up from its back: orbs, bolts).
  Tells: a paw held high before a slam (the longer it is held, the harder); the body coiled low before the somersault; the head swung
  aside before the shoulder charge; its back arched and fur on end before thunder; it rears and howls before its storm.
  Signature (its ultras): Thunderfall Somersault (it springs high and crashes tail first in a burst of lightning), Triple Thunder Slam (three
  slams marching forward, a bolt on each), Thunder Storm (it rears and howls; lightning walks in on its prey), Lightning Zigzag (three
  thunder-fast dashes, bolts in its wake, a pouncing slam).
  Zones: the head weak (the horns break), the back armored until charged (then open), the fore legs weak, the tail club breaks.

  python tools/zinogre_anims.py [--check | --hits]
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B, ease_keys  # noqa: E402

P = 'animation.zinogre.'
GEO = os.path.join(br.RES, 'geo/um/zinogre.geo.json')
ANIM = os.path.join(br.RES, 'animations/um/zinogre.animation.json')
LEGS = [br.Leg('lh', ['back_left_leg', 'back_left_leg2', 'back_left_foot'], 'l', 'hind', 'ik', 'rest'),
        br.Leg('rh', ['back_right_leg', 'back_right_leg2', 'back_right_foot'], 'r', 'hind', 'ik', 'rest'),
        br.Leg('lf', ['front_left_leg', 'front_left_leg2', 'front_left_foot'], 'l', 'fore', 'fore3'),
        br.Leg('rf', ['front_right_leg', 'front_right_leg2', 'front_right_foot'], 'r', 'fore', 'fore3')]
for _l in LEGS[2:]:   # upright wolf's fore legs, solved in 3D; home: the shoulder a little back and the elbow bent so it folds backward (a dog's)
    _l.tuck, _l.reach, _l.wrist_y, _l.stiff, _l.home = 10.25, 0.0, 3.0, 0.6, (-0.3, 0.0, 0.0, 0.6, 0.0)
N = br.Beast(GEO, 1.4, LEGS, 'body', 'chest', ['neck', 'neck2'], 'head', 'lowerjaw', ['tail', 'tail_b', 'tail2', 'tail2_b'], pelvis='body2')
N.plant_auto = True   # fore paws stay on the ground unless it leaves it (beastrig.act 'plant')
SWAP = {'lh': 'rh', 'lf': 'rf'}

WALK = 2.2
WALK_SEQ = {'lh': 0.0, 'lf': 0.25, 'rh': 0.5, 'rf': 0.75}       # a wolf's lateral walk
TROT_SEQ = {'lh': 0.0, 'rf': 0.0, 'rh': 0.5, 'lf': 0.5}
GALLOP_SEQ = {'lh': 0.0, 'rh': 0.12, 'rf': 0.48, 'lf': 0.6}      # rotary
RUN_SEQ = {'lh': 0.0, 'rh': 0.07, 'rf': 0.42, 'lf': 0.5}         # the rotary gallop at full stretch (two suspensions)

HITS = {}   # full clip name -> its blow as a fraction of its length (BeastKits' hit), printed by --hits


def ears(t_back, t_up=None, v=-40):
    """Ears laid back (a snarl, a blow) from t_back[0] to t_back[1]: beats for both ears."""
    a, b = t_back
    k = [(0, 0), (a, v), (b, v), (b + 0.3, 0)]
    return {'b:ear:x': B(*k), 'b:ear2:x': B(*k)}


def snap(*poses):
    """Pose-to-pose: [(t_in, t_out, value), ...] -> beats that hold each value from t_in to t_out and snap between."""
    out = [(0, 0)]
    for a, b, v in poses:
        out += [(a, v), (b, v)]
    return out


def curve(f, t0, t1, n=24):
    """Beats sampled from a function of time (for a root path that must follow a flip: rooty from the pitch)."""
    return [(t0 + (t1 - t0) * i / n, f(t0 + (t1 - t0) * i / n)) for i in range(n + 1)]


def more(beats, **extra):
    out = dict(beats)
    for k, v in extra.items():
        out[k.replace('__', ':')] = v
    return out


def merge(*parts):
    out = {}
    for p in parts:
        for k, v in p.items():
            out.setdefault(k, []).extend(v)
    return {k: sorted({t: x for t, x in v}.items()) for k, v in out.items()}


def mk(a, name, L, H, beats):
    a[name] = br.act(N, L, beats)
    HITS[P + name] = H / L
    return a[name]


def step(leg, t, up=10, dz=-12, dur=0.22, back=0.0):
    """One quick step of a paw during a blow: lifted `up`, set down `dz` forward (- is forward) and held there until `back` (0: 0.45 s on),
    when it steps back home."""
    back = back or t + 0.45
    y = [(t - dur, 0), (t - dur * 0.5, up), (t, 0)]
    z = [(t - dur, 0), (t, dz), (back, dz), (back + 0.3, 0)]
    y += [(back + 0.05, 0), (back + 0.15, up * 0.6), (back + 0.3, 0)]
    return {leg + '_y': y, leg + '_z': z}


# ------------------------------------------------------------------------------------------------------------------------ movement

def movement():
    m = {}
    m['walk'] = br.gait(N, 1.4, WALK, 0.66, 8, WALK_SEQ, drop=3, bob=1.0, roll=3, head_low=-4, tail_amp=4, tail_lift=5, spine=4)
    m['g_prowl'] = br.gait(N, 2.0, WALK * 0.6, 0.74, 5, WALK_SEQ, drop=9, bob=0.6, roll=2, head_low=14, tail_amp=2, tail_lift=-3, spine=5)
    m['g_trot'] = br.gait(N, 0.72, WALK * 2.0, 0.5, 9, TROT_SEQ, drop=3, lean=2, bob=1.6, roll=3, head_low=4, tail_amp=3, tail_lift=5, spine=3)
    m['g_gallop'] = br.gait(N, 0.52, 8.0, 0.38, 12, GALLOP_SEQ, drop=4, lean=4, bob=2.4, roll=2, head_low=8, tail_amp=2, tail_lift=7, flex=12, spine=2)
    m['run'] = br.gait(N, 0.42, 13.0, 0.28, 14, RUN_SEQ, drop=4, lean=6, bob=3.0, roll=1.5, head_low=12, tail_amp=1.5, tail_lift=9, flex=18,
                       fore_duty=0.78)
    m['sprint'] = m['run']
    m['g_back'] = br.gait(N, 1.6, WALK * 0.7, 0.66, 7, WALK_SEQ, back=True, drop=5, lean=-2, head_low=8, tail_amp=4, tail_lift=3)
    for name, d in (('g_strafe_l', -1), ('g_strafe_r', 1)):   # its boxer's side-step: low, eyes on what it circles
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -16 * d)
            c.add('neck2', 'rotation', t, 1, -10 * d)
            c.add('tail', 'rotation', t, 1, 8 * d)
        m[name] = br.gait(N, 1.4, 0.4, 0.62, 8, TROT_SEQ, drop=5, bob=1.4, roll=4, head_low=8, tail_amp=6, tail_lift=3, extra=ex)
    for name, d in (('g_turn_l', -1), ('g_turn_r', 1)):
        def ex(c, t, p, d=d):
            c.add('chest', 'rotation', t, 1, 10 * d)
            c.add('neck', 'rotation', t, 1, 16 * d)
            c.add('neck2', 'rotation', t, 1, 10 * d)
            c.add('tail', 'rotation', t, 1, -10 * d)
        m[name] = br.gait(N, 1.3, 0.5, 0.6, 7, TROT_SEQ, drop=3, bob=0.8, roll=2, tail_amp=6, extra=ex)
    for name, d in (('g_circle_l', -1), ('g_circle_r', 1)):   # circling its prey: hackles up, head low and turned in on it
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -24 * d)
            c.add('neck2', 'rotation', t, 1, -12 * d)
            c.add('tail', 'rotation', t, 1, 12 * d)
        m[name] = br.gait(N, 1.5, WALK, 0.64, 7, WALK_SEQ, drop=6, bob=1.0, roll=3, head_low=10, tail_amp=6, tail_lift=6, extra=ex)
    m['g_wade'] = br.gait(N, 2.0, WALK * 0.7, 0.66, 16, WALK_SEQ, drop=-1, lean=-3, head_low=-8, tail_amp=6, tail_lift=12)

    def charge_lean(c, t, p):   # the shoulder charge's run: the head swung low and aside, the near shoulder leading
        c.add('chest', 'rotation', t, 2, -10)
        c.add('neck', 'rotation', t, 1, -14)
        c.add('neck', 'rotation', t, 0, 10)
        c.add('lowerjaw', 'rotation', t, 0, 14)
    m['charge_run'] = br.gait(N, 0.42, 13.0, 0.28, 12, RUN_SEQ, drop=6, lean=8, bob=2.6, roll=4, head_low=14, tail_amp=2, tail_lift=10, flex=16,
                              fore_duty=0.78, extra=charge_lean)
    return m


# ------------------------------------------------------------------------------------------------------------------------ idles

def ear_flicks(c, t, times, amp=24):
    """Quick ear flicks (z) at the given times: one ear, then the other."""
    for i, t0 in enumerate(times):
        e = ease_keys([(0, 0), (t0, 0), (t0 + 0.06, 1), (t0 + 0.14, -0.4), (t0 + 0.24, 0), (99, 0)], t)
        c.add('ear' if i % 2 == 0 else 'ear2', 'rotation', t, 2, amp * e * (1 if i % 2 == 0 else -1))


def idle_calm(c, t, p):
    """Proud: tall, head up, a slow look round, the weight shifting, the tail lazy, an ear flicking at a fly."""
    shift = ease_keys([(0, 0), (2, 0.5), (4, 0.5), (5.5, -0.4), (7.5, -0.4), (8, 0)], t)
    yaw = ease_keys([(0, 0), (1.5, 20), (3.5, 20), (5, -16), (7, -16), (8, 0)], t)
    br_ = br.stand(N, c, t, crouch=1.5, shift=shift, bend=0.35 * yaw, arch=-3)
    br.look(N, c, t, yaw, 8 + 1.5 * br_)
    br.tail_sway(N, c, t, 4.0, rate=0.15, lift=5)
    c.add('tail2_b', 'rotation', t, 1, 8 * math.sin(2 * math.pi * 0.4 * t))
    c.add('lowerjaw', 'rotation', t, 0, 1 + max(0, br_))
    ear_flicks(c, t, [1.1, 3.0, 6.2, 6.5])


def idle_look(c, t, p):
    """A sound, then the sky: it turns to one side, looks up at the clouds a long moment (a thunder wolf), then to the other side and down."""
    yaw = ease_keys([(0, 0), (0.6, 40), (2.0, 40), (2.5, 0), (4.6, 0), (5.2, -42), (6.6, -42), (7.2, 0)], t)
    br.stand(N, c, t, crouch=ease_keys([(0, 1), (2.4, 1), (2.8, -1), (4.6, -1), (5, 1)], t), bend=0.45 * yaw, arch=-4)
    pitch = ease_keys([(0, 0), (0.6, 6), (2.2, 4), (2.8, 40), (4.4, 40), (5.2, 0), (6.6, -16), (7.2, 0)], t)
    br.look(N, c, t, yaw, pitch, roll=-yaw * 0.2)
    br.tail_sway(N, c, t, 4, lift=5)
    ear_flicks(c, t, [0.5, 0.55, 5.1, 5.15], 30)


def idle_sniff(c, t, p):
    down = ease_keys([(0, 0), (1.2, 1), (4.8, 1), (6, 0)], t)
    br.stand(N, c, t, crouch=5 * down, lean=7 * down, arch=10 * down, bend=12 * math.sin(2 * math.pi * 0.3 * t) * down,
             feet={'rf': (0, -6 * down)})
    sw = 14 * math.sin(2 * math.pi * 0.3 * t) * (1 if 1.4 < t < 4.6 else 0)
    br.look(N, c, t, sw, -42 * down + 3 * math.sin(2 * math.pi * 3 * t) * down)
    c.add('lowerjaw', 'rotation', t, 0, 3 * max(0, math.sin(2 * math.pi * 3 * t)) * down)
    br.tail_sway(N, c, t, 5, rate=0.3, lift=8 * down)


def idle_shake(c, t, p):
    """A dog's shake: it plants its legs wide, and a wave runs from its nose to its tail tip, ears flapping."""
    br.stand(N, c, t, crouch=2 + 2 * ease_keys([(0, 0), (0.6, 1), (2.6, 1), (3.0, 0)], t), feet={'lf': (0, 0, 3), 'rf': (0, 0, 3)})
    for k, (b, lag) in enumerate((('head', 0), ('neck2', 0.04), ('neck', 0.08), ('chest', 0.14), ('body', 0.2), ('body2', 0.26),
                                  ('tail', 0.32), ('tail_b', 0.37), ('tail2', 0.42), ('tail2_b', 0.47))):
        env = ease_keys([(0, 0), (0.7 + lag, 0), (0.9 + lag, 1), (2.0 + lag, 1), (2.4 + lag, 0)], t)
        c.add(b, 'rotation', t, 2, (18 if k < 3 else 10 if k < 6 else 16) * math.sin(2 * math.pi * 4.2 * (t - lag)) * env)
        c.add(b, 'rotation', t, 1, (6 if k < 6 else 12) * math.sin(2 * math.pi * 4.2 * (t - lag) + 1.2) * env)
    env = ease_keys([(0, 0), (0.7, 0), (0.9, 1), (2.0, 1), (2.4, 0)], t)
    for e, s in (('ear', 1), ('ear2', -1)):
        c.add(e, 'rotation', t, 2, 30 * s * math.sin(2 * math.pi * 4.2 * t + 0.6) * env)
    br.look(N, c, t, 0, -6)
    c.add('lowerjaw', 'rotation', t, 0, 8 * env)


def idle_growl(c, t, p):        # fight: crouched, hackles up (the back humped), head low, a rumbling snarl, ears flat, tail stiff and high
    br_ = br.stand(N, c, t, crouch=8, breathe=2, rate=2, lean=4, arch=14)
    br.look(N, c, t, 4 * math.sin(2 * math.pi * 0.3 * t), -16 + 2 * br_)
    c.add('lowerjaw', 'rotation', t, 0, 12 + 4 * math.sin(2 * math.pi * 7 * t) * ease_keys([(0, 0), (0.6, 1), (2.6, 1), (3.0, 0), (3.4, 0)], t))
    c.add('ear', 'rotation', t, 0, -40)
    c.add('ear2', 'rotation', t, 0, -40)
    br.tail_sway(N, c, t, 3, rate=0.5, lift=12)


def idle_scrape(c, t, p):       # fight: head low, it rakes the ground back with a fore paw, twice, like a bull (the slam's own tell)
    lift = ease_keys([(0, 0), (0.4, 0), (0.6, 1), (1.0, 1), (1.3, 0), (1.6, 0), (1.8, 1), (2.2, 1), (2.5, 0)], t)
    drag = ease_keys([(0, 0), (0.6, -14), (1.0, -14), (1.3, 10), (1.8, -14), (2.2, -14), (2.5, 10), (3.0, 0)], t)
    br.stand(N, c, t, crouch=6, shift=-0.6 * lift, lean=5, arch=10, bend=8 * lift, feet={'rf': (14 * lift, drag, 2 * lift)})
    br.look(N, c, t, 8 * lift, -20, roll=-6 * lift)
    c.add('lowerjaw', 'rotation', t, 0, 14 + 8 * lift)
    c.add('ear', 'rotation', t, 0, -34)
    c.add('ear2', 'rotation', t, 0, -34)
    br.tail_sway(N, c, t, 5, rate=0.5, lift=10)


def idle_lash(c, t, p):         # fight: the tail club lashing in big travelling waves, the spine answering
    br.stand(N, c, t, crouch=5, breathe=1.5, rate=1.6, bend=-10 * math.sin(2 * math.pi * 0.9 * t), arch=6)
    for i, b in enumerate(N.tail):
        c.add(b, 'rotation', t, 1, 10 * (1 + 0.35 * i) * math.sin(2 * math.pi * 0.9 * t - i * 0.55))
        c.add(b, 'rotation', t, 0, 8 if i == 0 else 3)
    c.add('chest', 'rotation', t, 1, -5 * math.sin(2 * math.pi * 0.9 * t))
    br.look(N, c, t, 5 * math.sin(2 * math.pi * 0.9 * t), -10)
    c.add('lowerjaw', 'rotation', t, 0, 6)


def idles():
    return {'idle': br.idle(N, 8.0, idle_calm), 'g_idle_look': br.idle(N, 7.6, idle_look), 'g_idle_sniff': br.idle(N, 6.4, idle_sniff),
            'g_idle_shake': br.idle(N, 3.4, idle_shake), 'g_idle_breathe': br.idle(N, 3.4, idle_growl), 'g_idle_paw': br.idle(N, 3.2, idle_scrape),
            'g_idle_lash': br.idle(N, 3.4, idle_lash)}


def idles2():
    def stretch(c, t, p):   # the play bow: fore paws reach far out, chest low, haunches high, a yawn, a shake of the head
        s = ease_keys([(0, 0), (1.0, 1), (3.0, 1), (3.8, 0)], t)
        br.stand(N, c, t, crouch=0, lean=10 * s, arch=-16 * s, feet={'lf': (0, -16 * s), 'rf': (0, -16 * s)})
        c.add('chest', 'rotation', t, 0, 12 * s)
        br.look(N, c, t, 0, 10 * s + 24 * ease_keys([(0, 0), (1.6, 0), (2.2, 1), (2.8, 0)], t))
        c.add('lowerjaw', 'rotation', t, 0, 60 * ease_keys([(0, 0), (1.5, 0), (2.0, 1), (2.6, 1), (3.0, 0)], t))
        c.add('head', 'rotation', t, 2, 16 * math.sin(2 * math.pi * 3 * t) * ease_keys([(0, 0), (3.9, 0), (4.1, 1), (4.6, 1), (4.8, 0)], t))
        br.tail_sway(N, c, t, 6, rate=0.5, lift=16 * s)

    def listen(c, t, p):    # a sound far off: it freezes, ears up and turning, head cocked one way then the other
        s = ease_keys([(0, 0), (0.3, 1), (3.0, 1), (3.6, 0)], t)
        br.stand(N, c, t, crouch=-1 * s, breathe=0.3, arch=-6 * s)
        br.look(N, c, t, ease_keys([(0, 0), (0.3, 26), (1.5, 26), (1.8, -24), (3.0, -24), (3.6, 0)], t), 10 * s, roll=18 * s)
        c.add('ear', 'rotation', t, 0, 20 * s)
        c.add('ear2', 'rotation', t, 0, 20 * s)
        c.add('ear', 'rotation', t, 2, 14 * ease_keys([(0, 0), (0.3, 1), (1.5, 1), (1.8, -1), (3.0, -1), (3.6, 0)], t))
        br.tail_sway(N, c, t, 2, lift=6)

    def yawn(c, t, p):
        s = ease_keys([(0, 0), (0.8, 1), (2.2, 1), (2.8, 0)], t)
        br.stand(N, c, t, crouch=2, arch=-6 * s)
        br.look(N, c, t, 0, 28 * s)
        c.add('lowerjaw', 'rotation', t, 0, 70 * s)
        c.add('head', 'rotation', t, 2, 8 * s)
        c.add('ear', 'rotation', t, 0, -30 * s)
        c.add('ear2', 'rotation', t, 0, -30 * s)
        br.tail_sway(N, c, t, 4, lift=4)

    def sway(c, t, p):      # fight: side to side, eyes locked, paws shifting (a boxer's)
        sw = math.sin(2 * math.pi * 0.5 * t)
        br.stand(N, c, t, crouch=7, shift=0.8 * sw, breathe=1.8, rate=1.8, bend=12 * sw, arch=8,
                 feet={'lf': (3 * max(0, -sw), 0), 'rf': (3 * max(0, sw), 0)})
        br.look(N, c, t, -12 * sw, -10)
        c.add('lowerjaw', 'rotation', t, 0, 10)
        br.tail_sway(N, c, t, 8, rate=0.5, lift=12)

    def snarl(c, t, p):     # fight: head thrust out low, jaws wide, a rattling snarl, ears flat
        h = ease_keys([(0, 0), (0.4, 1), (2.4, 1), (2.9, 0)], t)
        br.stand(N, c, t, crouch=6 * h, lean=6 * h, arch=18 * h, bend=10 * h)
        c.add('lowerjaw', 'rotation', t, 0, 46 * h + 4 * math.sin(2 * math.pi * 9 * t) * h)
        br.look(N, c, t, 0, -20 * h)
        c.add('ear', 'rotation', t, 0, -44 * h)
        c.add('ear2', 'rotation', t, 0, -44 * h)
        br.tail_sway(N, c, t, 3, rate=0.8, lift=18 * h)

    def crackle(c, t, p):   # fight: static runs through it: a shiver from the chest to the tail tip, fur on end, the tail club raised
        br.stand(N, c, t, crouch=5, breathe=1.6, rate=1.6, arch=10)
        shiver = ease_keys([(0, 0), (0.8, 0), (1.0, 1), (2.2, 1), (2.6, 0), (4.0, 0)], t)
        for k, b in enumerate(('chest', 'body', 'body2', 'tail', 'tail_b', 'tail2', 'tail2_b')):
            c.add(b, 'rotation', t, 2, 4 * math.sin(2 * math.pi * 11 * t - k * 0.8) * shiver)
        for i, b in enumerate(N.tail):
            c.add(b, 'rotation', t, 0, (18, 12, 10, 8)[i] + 2 * math.sin(2 * math.pi * 0.6 * t - i * 0.4))
        br.look(N, c, t, 5 * math.sin(2 * math.pi * 0.3 * t), -8 + 6 * shiver)
        c.add('lowerjaw', 'rotation', t, 0, 6 + 18 * shiver)

    sit_c = br.act(N, 7.2, sit_beats(7.2), loop=True)
    howl_c = br.act(N, 6.4, howl_beats(6.4), loop=True)
    return {'g_idle_stretch': br.idle(N, 5.0, stretch), 'g_idle_sit': sit_c, 'g_idle_listen': br.idle(N, 4.0, listen),
            'g_idle_yawn': br.idle(N, 3.2, yawn), 'g_idle_rain': br.idle(N, 3.4, idle_shake), 'g_idle_howl': howl_c,
            'g_idle_sway': br.idle(N, 4.0, sway), 'g_idle_hiss': br.idle(N, 3.0, snarl), 'g_idle_coil': br.idle(N, 4.0, crackle)}


def sit_beats(L):
    """A dog's sit: the haunches down (the body pitched up about its hind feet, the hind legs folded), fore legs straight, looking about."""
    up = [(0, 0), (1.2, 1), (L - 1.0, 1), (L, 0)]
    look = [(0, 0), (1.6, 0), (2.4, 28), (3.6, 28), (4.4, -24), (5.6, -24), (6.2, 0), (L, 0)]
    return {'rear': B(*[(t, 24 * v) for t, v in up]), 'rooty': B(*[(t, -2 * v) for t, v in up]), 'crouch': B(*[(t, -4 * v) for t, v in up]), 'hipz': B(*[(t, 5 * v) for t, v in up]),
            'arch': B(*[(t, -8 * v) for t, v in up]), 'bend': B(*[(t, x * 0.3) for t, x in look]),
            'neck': B(*[(t, 14 * v) for t, v in up]), 'yaw': B(*look), 'hroll': B(*[(t, x * 0.25) for t, x in look]),
            'tail': B(*[(t, 30 * v) for t, v in up]), 'tailp': B(*[(t, -14 * v) for t, v in up]),
            'b:tail2_b:y': B(*[(i * L / 12, 12 if i % 2 else -4) for i in range(13)]),
            'b:ear:z': B((0, 0), (3.0, 0), (3.06, 22), (3.2, 0)), 'b:ear2:z': B((0, 0), (5.0, 0), (5.06, -22), (5.2, 0))}


def howl_beats(L):
    """It sits back, lifts its muzzle to the sky and howls (a long rising cry, the jaw trembling), the tail sweeping the ground."""
    s = sit_beats(L)
    cry = [(0, 0), (1.6, 0), (2.2, 1), (4.4, 1), (4.9, 0), (L, 0)]
    trem = [(2.2 + k * 0.08, 3 if k % 2 else -3) for k in range(int(2.2 / 0.08))]
    s['neck'] = B((0, 0), (1.2, 14), (1.6, 18), (2.2, -50), (4.4, -56), (4.9, 10), (L - 1.0, 14), (L, 0))
    s['jaw'] = B(*[(t, 50 * v) for t, v in cry])
    s['hroll'] = B((0, 0), *trem, (4.6, 0))
    s['yaw'] = B((0, 0), (L, 0))
    s['arch'] = B((0, 0), (1.2, -8), (2.2, -16), (4.4, -16), (L - 1.0, -8), (L, 0))
    s['b:ear:x'] = B((0, 0), (2.0, 0), (2.3, -36), (4.4, -36), (4.9, 0))
    s['b:ear2:x'] = s['b:ear:x']
    return s


# ------------------------------------------------------------------------------------------------------------------------ the world, reactions, the Hunt

SIDE = dict(rootroll=80, rootx=-24, rooty=8)


def environment():
    e = {}
    e['g_fall'] = br.act(N, 1.0, {'crouch': B((0, -3)), 'lean': B((0, -6), (0.5, -9), (1, -6)), 'lf_y': B((0, 8)), 'rf_y': B((0, 8)), 'lf_z': B((0, -10)),
                                    'rf_z': B((0, -10)), 'lh_z': B((0, 6)), 'rh_z': B((0, 6)), 'tailp': B((0, 18), (0.5, 24), (1, 18)), 'neck': B((0, -10)),
                                    'jaw': B((0, 20)), 'arch': B((0, -10), (0.5, -14), (1, -10)), 'b:ear:x': B((0, -40)), 'b:ear2:x': B((0, -40))}, loop=True)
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
            'tail': B((0, 0), (0.12, -20 * lat + (14 if side == 'rear' else 0)), (L, 0)), 'tailp': B((0, 0), (0.12, 12), (L - 0.1, 0)),
            'b:ear:x': B((0, 0), (0.08, -40), (L - 0.1, 0)), 'b:ear2:x': B((0, 0), (0.08, -40), (L - 0.1, 0))}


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
                                           'lh_j0': B(*kick(0, 2.4)), 'rh_j0': B(*kick(1, 2.4)), 'b:front_left_leg:x': B(*kick(1, 2.4)),
                                           'b:front_right_leg:x': B(*kick(0, 2.4))}, loop=True)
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
                                   'lh_j0': B((0, 0), (df, -30)), 'rh_j0': B((0, 0), (df + 0.1, -40)),
                                   'b:ear:x': B((0, 0), (0.3, -40), (df, -40), (3.4, -10)), 'b:ear2:x': B((0, 0), (0.3, -40), (df, -40), (3.4, -10))})
    r['death'] = r['g_death']
    return r


def roar(H, L, rear=1.0):
    """Its roar: it gathers low, then rears its forequarters and throws its head back, jaws wide, ears flat, the head trembling."""
    end = H + (L - H) * 0.6
    trem = [(H + k * 0.06, (5 if k % 2 == 0 else -5)) for k in range(int((end - H) / 0.06))]
    return {'crouch': B((0, 0), (H - 0.6, 7), (H - 0.1, -2 * rear), (end, -2 * rear), (L - 0.3, 0)),
            'rear': B((0, 0), (H - 0.6, 0), (H - 0.1, 14 * rear), (end, 12 * rear), (L - 0.3, 0)),
            'arch': B((0, 0), (H - 0.6, 14), (H - 0.1, -18), (end, -14), (L - 0.3, 0)),
            'neck': B((0, 0), (H - 0.6, 34), (H - 0.1, -44 * rear), (end, -40 * rear), (L - 0.3, 0)),
            'head': B((0, 0), (H - 0.6, 10), (H - 0.1, -14 * rear), (end, -12 * rear), (end + 0.3, 6), (L - 0.2, 0)),
            'jaw': B((0, 0), (H - 0.6, 6), (H - 0.05, 60), (end, 56), (end + 0.25, 8), (L - 0.2, 0)), 'hroll': B((0, 0), *trem, (end + 0.05, 0)),
            'tailp': B((0, 0), (H - 0.6, -4), (H, 30), (end, 26), (L - 0.3, 0)),
            'tail': B((0, 0), *[(H + k * 0.4, (14 if k % 2 == 0 else -14)) for k in range(int((end - H) / 0.4))], (end + 0.2, 0)),
            'lf_y': B((0, 0), (H - 0.6, 0), (H - 0.45, 20), (H - 0.3, 0), (H - 0.2, 34), (H, 0), (end, 0), (end + 0.12, 18), (end + 0.25, 0)),
            'lf_z': B((0, 0), (H - 0.6, 0), (H - 0.3, 20), (H, -30), (H + 0.3, -16), (H + 0.6, -32), (end, -18), (end + 0.25, 0)),
            'rf_y': B((0, 0), (H - 0.55, 0), (H - 0.4, 20), (H - 0.25, 0), (H - 0.15, 34), (H + 0.05, 0), (end + 0.1, 0), (end + 0.22, 18), (end + 0.35, 0)),
            'rf_z': B((0, 0), (H - 0.55, 0), (H - 0.25, 20), (H + 0.05, -30), (H + 0.4, -15), (H + 0.7, -32), (end + 0.1, -18), (end + 0.35, 0)),
            'b:ear:x': B((0, 0), (H - 0.6, -40), (end, -40), (L - 0.2, 0)), 'b:ear2:x': B((0, 0), (H - 0.6, -40), (end, -40), (L - 0.2, 0))}


def hunt():
    h = {}
    for leg, nm in (('lh', 'g_limp_hind_l'), ('rh', 'g_limp_hind_r'), ('lf', 'g_limp_fore_l'), ('rf', 'g_limp_fore_r')):
        h[nm] = br.gait(N, 1.8, WALK * 0.8, 0.64, 7, WALK_SEQ, limp=leg, drop=3, head_low=8, roll=5, bob=1.0, tail_amp=5)
    h['g_limp_run'] = br.gait(N, 0.9, WALK * 1.8, 0.5, 9, TROT_SEQ, limp='rh', drop=3, lean=4, head_low=8, roll=5, bob=2, tail_amp=4)
    h['g_limp_heavy'] = br.gait(N, 2.2, WALK * 0.6, 0.66, 6, WALK_SEQ, limp='rh', drop=3, head_low=14, roll=6, bob=1.2, tail_amp=2, tail_lift=-8)

    def bleed(c, t, p):
        br_ = br.stand(N, c, t, crouch=6, shift=-0.7, breathe=2.4, rate=1.8, arch=10, bend=-8)
        br.look(N, c, t, 6 * math.sin(2 * math.pi * 0.2 * t), -22 + 3 * br_)
        c.add('lowerjaw', 'rotation', t, 0, 12 + 6 * max(0, -br_))
        c.add('ear', 'rotation', t, 0, -24)
        c.add('ear2', 'rotation', t, 0, -24)
        br.tail_sway(N, c, t, 1.5, rate=0.12, lift=-6)
    h['g_bleed_idle'] = br.idle(N, 4.0, bleed)

    def exhausted(c, t, p):   # spent: head hanging, panting, the tail on the ground
        br_ = br.stand(N, c, t, crouch=8, breathe=3.0, rate=2.6, lean=6, arch=-10)
        br.look(N, c, t, 4 * math.sin(2 * math.pi * 0.15 * t), -34 + 4 * br_)
        c.add('lowerjaw', 'rotation', t, 0, 24 + 10 * max(0, -br_))
        br.tail_sway(N, c, t, 1.0, rate=0.1, lift=-14)
    h['g_exhausted'] = br.idle(N, 4.4, exhausted)
    h['g_flee_start'] = br.act(N, 1.6, {'neck': B((0, 0), (0.3, -24), (0.8, -18), (1.1, 16)), 'jaw': B((0, 0), (0.3, 50), (0.9, 30), (1.1, 6)),
                                        'yaw': B((0, 0), (1.0, 0), (1.5, 34)), 'twist': B((0, 0), (1.0, 0), (1.5, 20)), 'tail': B((0, 0), (1.0, 0), (1.6, -22)),
                                        'crouch': B((0, 0), (0.9, 5), (1.5, 2)), 'bend': B((0, 0), (1.0, 0), (1.5, 18)),
                                        'b:ear:x': B((0, 0), (0.3, -40), (1.6, -30)), 'b:ear2:x': B((0, 0), (0.3, -40), (1.6, -30))})
    h['g_sleep'] = sleep_clip()
    pose0 = sleep_pose()
    h['g_rest_down'] = br.act(N, 2.4, {k: B((0, 0), (0.6, v * 0.3), (2.2, v), (2.4, v)) for k, v in pose0.items()})
    h['g_wake'] = br.act(N, 1.6, {k: B((0, v), (0.3, v), (1.4, 0), (1.6, 0)) for k, v in pose0.items()} | {
        'hroll': B((0, 0), (1.0, 0), (1.12, 14), (1.24, -14), (1.36, 0)), 'b:ear:z': B((0, 0), (0.4, 0), (0.46, 24), (0.6, 0))})
    h['g_alert'] = br.act(N, 1.6, {'neck': B((0, 0), (0.2, -18), (1.2, -14), (1.5, 0)), 'yaw': B((0, 0), (0.2, 26), (1.2, 22), (1.5, 0)),
                                   'crouch': B((0, 0), (0.2, 4), (1.3, 4), (1.5, 0)), 'arch': B((0, 0), (0.2, 12), (1.3, 12), (1.5, 0)),
                                   'b:ear:x': B((0, 0), (0.15, 20), (1.2, 20), (1.5, 0)), 'b:ear2:x': B((0, 0), (0.15, 20), (1.2, 20), (1.5, 0)),
                                   'tailp': B((0, 0), (0.3, 12), (1.4, 0))})
    h['g_enrage_roar'] = br.act(N, 3.0, roar(1.1, 3.0))
    h['g_last_stand'] = br.act(N, 3.0, roar(1.1, 3.0, rear=1.6))
    return h


def sleep_pose():
    """Curled on the ground like a sleeping dog: the legs folded under it (the body down on them), the head laid on the fore paws,
    the tail curled round to its nose."""
    return {'crouch': 18, 'lean': 3, 'neck': 30, 'yaw': -34, 'bend': -18, 'curl': -6, 'tail': 56, 'tailp': -10, 'jaw': 1,
            'lf_z': -8, 'rf_z': -10, 'b:ear:x': -26, 'b:ear2:x': -26}


def sleep_clip():
    """Its sleep: the curled pose breathing slowly, an ear twitch, a dreaming paddle of a fore paw, the tail tip curling, a resettle."""
    L = 12.0
    pose = sleep_pose()
    beats = {k: B((0, v), (L, v)) for k, v in pose.items()}
    beats['b:chest:x'] = B(*[(i * L / 6, 2.0 if i % 2 else -1.0) for i in range(7)])
    beats['b:body:x'] = B(*[(i * L / 6 + 0.3, 1.2 if i % 2 else -0.6) for i in range(7)])
    beats['b:ear:z'] = B((0, 0), (3.0, 0), (3.06, 22), (3.2, -6), (3.32, 0), (L, 0))
    beats['b:tail2_b:y'] = B((0, 0), (3, 14), (6, 0), (9, 14), (L, 0))
    beats['rf_z'] = B((0, -10), (7.0, -10), (7.2, -16), (7.4, -6), (7.6, -16), (7.8, -6), (8.0, -10), (L, -10))
    beats['jaw'] = B((0, 1), (7.0, 1), (7.3, 6), (7.6, 1), (L, 1))
    beats['yaw'] = B((0, -34), (5.0, -34), (5.6, -26), (6.4, -34), (L, -34))
    return br.act(N, L, beats, loop=True)


def hurt2():
    """A part's own break, a trip at speed."""
    h = {}
    h['g_break_head'] = br.act(N, 2.0, {   # a horn snaps: the head wrenched up, then shaken hard, ears flat
        'neck': B((0, 0), (0.1, -40), (0.5, 20), (0.8, -10), (1.8, 0)),
        'hroll': B((0, 0), *[(0.5 + i * 0.08, 20 if i % 2 else -20) for i in range(10)], (1.4, 0)),
        'jaw': B((0, 0), (0.1, 66), (1.0, 20), (1.8, 0)), 'crouch': B((0, 0), (0.2, 8), (1.8, 0)), 'lean': B((0, 0), (0.1, -10), (0.6, 10), (1.8, 0)),
        'arch': B((0, 0), (0.1, -14), (0.6, 14), (1.8, 0)), 'b:ear:x': B((0, 0), (0.1, -44), (1.6, -30), (1.9, 0)), 'b:ear2:x': B((0, 0), (0.1, -44), (1.6, -30), (1.9, 0))})
    h['g_break_back'] = br.act(N, 2.4, {   # its back struck through: the charge bursts out of it, it arches, buckles, shakes its fur flat
        'arch': B((0, 0), (0.1, -26), (0.5, 20), (1.2, 18), (1.6, -6), (2.2, 0)), 'crouch': B((0, 0), (0.12, -2), (0.5, 14), (1.4, 10), (2.2, 0)),
        'neck': B((0, 0), (0.1, -40), (0.5, 26), (1.4, 20), (2.2, 0)), 'jaw': B((0, 0), (0.1, 60), (0.6, 30), (2.0, 0)),
        'tailp': B((0, 0), (0.1, 40), (0.5, -16), (1.6, -10), (2.2, 0)),
        'b:chest:z': B((0, 0), *[(1.4 + i * 0.07, 10 if i % 2 else -10) for i in range(8)], (2.0, 0)),
        'b:body2:z': B((0, 0), *[(1.47 + i * 0.07, 8 if i % 2 else -8) for i in range(8)], (2.1, 0))})
    h['g_break_tail_tip'] = br.act(N, 2.8, {   # the club cut off: it spins after the stump, snapping, then a furious roar
        'rootyaw': B((0, 0), (0.2, 0), (0.9, 200), (1.5, 360), (2.6, 360)),
        'yaw': B((0, 0), (0.2, 60), (1.4, 60), (1.8, 0)), 'bend': B((0, 0), (0.2, 26), (1.4, 26), (1.8, 0)),
        'neck': B((0, 0), (0.2, 20), (1.4, 20), (1.8, -26), (2.5, -22), (2.8, 0)),
        'jaw': B((0, 0), (0.4, 50), (0.6, 0), (0.9, 50), (1.1, 0), (1.8, 60), (2.5, 56), (2.8, 0)), 'tail': B((0, 0), (0.2, -40), (1.4, -40), (2.0, 0)),
        'crouch': B((0, 0), (0.2, 7), (1.5, 7), (2.6, 0)), 'lean': B((0, 0), (1.5, 0), (1.8, -12), (2.5, -10), (2.8, 0))})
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
    e['g_startle'] = br.act(N, 1.5, {   # caught unaware: a jump sideways, landing low, hackles up, a snarl
        'rooty': B((0, 0), (0.05, 0), (0.22, 18), (0.42, 0)), 'rootx': B((0, 0), (0.05, 0), (0.42, -20), (1.4, 0)),
        'rootyaw': B((0, 0), (0.42, 30), (1.4, 0)), 'crouch': B((0, 0), (0.05, -4), (0.42, 12), (1.2, 8), (1.5, 0)),
        'jaw': B((0, 0), (0.42, 50), (1.2, 36), (1.5, 0)), 'tailp': B((0, 0), (0.3, 30), (1.2, 26), (1.5, 0)), 'neck': B((0, 0), (0.42, -10), (1.5, 0)),
        'arch': B((0, 0), (0.1, -10), (0.42, 26), (1.2, 22), (1.5, 0)), 'bend': B((0, 0), (0.42, -20), (1.2, -16), (1.5, 0)),
        'b:ear:x': B((0, 0), (0.1, 30), (0.42, -40), (1.3, -40), (1.5, 0)), 'b:ear2:x': B((0, 0), (0.1, 30), (0.42, -40), (1.3, -40), (1.5, 0))})
    e['g_sonic_reel'] = br.act(N, 2.4, {   # a blast: it cringes, head down and shaking, a paw raised
        'crouch': B((0, 0), (0.12, 10), (1.9, 8), (2.3, 0)), 'neck': B((0, 0), (0.12, 18), (1.9, 16), (2.2, -16), (2.4, 0)),
        'hroll': B((0, 0), *[(0.2 + i * 0.09, 18 if i % 2 else -18) for i in range(18)], (1.9, 0)),
        'jaw': B((0, 0), (0.1, 40), (0.5, 20), (2.0, 10), (2.2, 50), (2.4, 0)), 'arch': B((0, 0), (0.12, 22), (1.9, 18), (2.3, 0)),
        'rf_y': B((0, 0), (0.25, 22), (1.7, 22), (2.0, 0)), 'rf_z': B((0, 0), (0.25, -12), (1.7, -12), (2.0, 0)),
        'b:ear:x': B((0, 0), (0.1, -44), (2.0, -44), (2.3, 0)), 'b:ear2:x': B((0, 0), (0.1, -44), (2.0, -44), (2.3, 0))})
    up = [(0, 0), (0.6, 1), (2.8, 1), (3.4, 0)]
    e['g_turf_threat'] = br.act(N, 3.4, {   # a rival: side-on, hackles high, head low, a long snarl, the tail club raised
        'crouch': B(*[(t, 4 * v) for t, v in up]), 'arch': B(*[(t, 22 * v) for t, v in up]), 'bend': B(*[(t, -14 * v) for t, v in up]),
        'yaw': B((0, 0), (0.5, 30), (2.8, 30), (3.3, 0)), 'neck': B(*[(t, 18 * v) for t, v in up]),
        'jaw': B((0, 0), (0.8, 0), (1.0, 40), (2.6, 40), (3.0, 0)), 'tailp': B(*[(t, 36 * v) for t, v in up]),
        'b:ear:x': B(*[(t, -40 * v) for t, v in up]), 'b:ear2:x': B(*[(t, -40 * v) for t, v in up])})
    e['g_victory'] = br.act(N, 4.4, howl_beats(4.4) | {'yaw': B((0, 0), (0.8, 30), (1.4, 0))})   # its prey down: it howls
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
        'rf_y': B((0, 0), (0.6, 12), (1.2, 12), (1.4, 0)), 'b:front_right_foot:z': B((0, 0), *[(0.6 + i * 0.06, 24 if i % 2 else -24) for i in range(10)], (1.3, 0)),
        'jaw': B((0, 0), (0.3, 40), (1.0, 10), (1.6, 0)), 'tailp': B((0, 0), (0.3, 30), (1.4, 0))})
    return e


# ------------------------------------------------------------------------------------------------------------------------ attacks
# Every move: a wind-up the player can read (held, then snapped), every control moving (the spine coils away and uncoils into the blow, the
# neck chain leads and chases, the tail counters late, the paws step and push), a crouch that really loads the legs, a settle that is alive.

def bite(H, L):
    """Bite: the head drawn back and up to one side (ears flat, the weight back on the haunches), then a lunging snap, the near fore paw
    stepping in, the spine whipping straight, a shake of the head after."""
    out = {'yaw': B((0, 0), (H - 0.32, 26), (H - 0.02, -8), (H + 0.2, -4), (L - 0.15, 0)),
           'bend': B((0, 0), (H - 0.32, 16), (H, -12), (L - 0.15, 0)), 'curl': B((0, 0), (H - 0.32, 8), (H, -8), (L - 0.15, 0)),
           'arch': B((0, 0), (H - 0.32, 14), (H, -14), (H + 0.3, -4), (L - 0.2, 0)),
           'neck': B((0, 0), (H - 0.32, -34), (H, 18), (H + 0.25, 10), (L - 0.15, 0)),
           'hroll': B((0, 0), (H - 0.32, -16), (H, 8), (H + 0.35, -12), (H + 0.45, 12), (H + 0.55, 0)),
           'jaw': B((0, 0), (H - 0.32, 30), (H - 0.06, 68), (H + 0.03, 2), (H + 0.25, 12), (L - 0.15, 0)),
           'hipz': B((0, 0), (H - 0.32, 8), (H, -12), (L - 0.2, 0)), 'lean': B((0, 0), (H - 0.32, -8), (H, 6), (L - 0.2, 0)),
           'crouch': B((0, 0), (H - 0.32, 8), (H, 3), (L - 0.2, 0)), 'twist': B((0, 0), (H - 0.32, 10), (H, -8), (L - 0.2, 0)),
           'tail': B((0, 0), (H - 0.3, -24), (H + 0.1, 26), (L, 0)), 'tailp': B((0, 0), (H - 0.3, 10), (H + 0.1, -6), (L - 0.15, 0)),
           'rootz': B((0, 0), (H - 0.3, 4), (H, -18), (H + 0.2, -16), (L - 0.1, 0))}
    out |= ears((H - 0.35, H + 0.2))
    out |= step('lf', H, up=24, dz=-28, dur=0.24, back=L - 0.45)
    out |= merge(step('rf', H - 0.32, up=16, dz=16, dur=0.18, back=H - 0.1), step('rf', H + 0.12, up=22, dz=-26, dur=0.2, back=L - 0.35))
    out |= merge(step('lh', H + 0.1, up=12, dz=-14, dur=0.2, back=L - 0.4), step('rh', H + 0.18, up=12, dz=-12, dur=0.2, back=L - 0.3))
    return out


def paw_slam(H, L, side=1, hold=0.0):
    """Paw Slam (its staple): the fore paw lifted high (the chest rising with it, the weight shifted onto the other three, the spine bent
    toward the raised side, the head turned after the paw), held (the tell), then brought down hard ahead: the chest drops after it, the spine
    humps, the head drives down, the tail flies up."""
    f, o = ('rf', 'lf') if side > 0 else ('lf', 'rf')
    up = H - 0.45 - hold
    out = {f + '_y': B((0, 0), (up, 36), (H - 0.1, 40), (H - 0.03, 18), (H, 0), (L - 0.3, 0)),
           f + '_z': B((0, 0), (up, -6), (H - 0.1, -10), (H, -20), (L - 0.3, -20), (L - 0.05, 0)),
           f + '_x': B((0, 0), (up, 8), (H - 0.1, 10), (H, 2), (L - 0.3, 0)),
           f + '_r': B((0, 0), (up, -30), (H, 0)),
           'rear': B((0, 0), (up, 14), (H - 0.1, 16), (H, 0), (L - 0.3, 0)),
           'shift': B((0, 0), (up, -0.9 * side), (H - 0.1, -0.9 * side), (H, 0.4 * side), (L - 0.2, 0)),
           'crouch': B((0, 0), (up, 2), (H - 0.1, 0), (H + 0.04, 12), (H + 0.3, 8), (L - 0.2, 0)),
           'lean': B((0, 0), (up, -4), (H, 10), (H + 0.3, 6), (L - 0.2, 0)),
           'arch': B((0, 0), (up, -14), (H - 0.1, -16), (H, 18), (H + 0.35, 10), (L - 0.2, 0)),
           'bend': B((0, 0), (up, 14 * side), (H - 0.1, 16 * side), (H, -10 * side), (L - 0.2, 0)),
           'curl': B((0, 0), (up, 8 * side), (H, -10 * side), (L - 0.2, 0)),
           'yaw': B((0, 0), (up, 22 * side), (H - 0.1, 24 * side), (H, 4 * side), (L - 0.2, 0)),
           'neck': B((0, 0), (up, -26), (H - 0.1, -28), (H, 30), (H + 0.3, 18), (L - 0.2, 0)),
           'hroll': B((0, 0), (up, 12 * side), (H, -10 * side), (L - 0.2, 0)),
           'jaw': B((0, 0), (up, 36), (H - 0.1, 40), (H, 54), (H + 0.4, 10), (L - 0.2, 0)),
           'tail': B((0, 0), (up, -26 * side), (H + 0.1, 30 * side), (L, 0)), 'tailp': B((0, 0), (up, -10), (H + 0.05, 36), (H + 0.4, 14), (L - 0.15, 0))}
    out |= ears((up, H + 0.3))
    out |= merge(step(o, up, up=14, dz=12, dur=0.2, back=H - 0.15), step(o, H + 0.2, up=18, dz=-14, dur=0.22, back=L - 0.3))
    out |= step('lh' if side > 0 else 'rh', H + 0.12, up=8, dz=-10, dur=0.22, back=L - 0.35)
    out |= step('rh' if side > 0 else 'lh', up + 0.05, up=5, dz=6, dur=0.2, back=H + 0.15)
    return out


def headbutt(H, L):
    """Horn Ram: head swung low and the horns presented (the spine humped, the haunches gathered), then a short drive off the hind legs, the
    head tossed up through the blow to throw what it hits, fore paws stamping in."""
    out = {'neck': B((0, 0), (H - 0.35, 34), (H - 0.05, 40), (H + 0.08, -26), (H + 0.35, -14), (L - 0.15, 0)),
           'head': B((0, 0), (H - 0.35, 10), (H, 0), (H + 0.1, -14), (L - 0.15, 0)),
           'arch': B((0, 0), (H - 0.35, 18), (H, -6), (H + 0.12, -16), (L - 0.2, 0)),
           'crouch': B((0, 0), (H - 0.35, 12), (H - 0.05, 9), (H + 0.12, -4), (H + 0.4, 2), (L - 0.2, 0)),
           'hipz': B((0, 0), (H - 0.35, 8), (H, -14), (L - 0.25, 0)), 'lean': B((0, 0), (H - 0.35, 8), (H, 4), (H + 0.12, -8), (L - 0.2, 0)),
           'rootz': B((0, 0), (H - 0.35, 6), (H, -22), (H + 0.3, -20), (L - 0.1, 0)),
           'rooty': B((0, 0), (H - 0.05, 0), (H + 0.1, 5), (H + 0.25, 0)),
           'yaw': B((0, 0), (H - 0.35, -10), (H, 6), (L - 0.2, 0)), 'hroll': B((0, 0), (H - 0.35, -10), (H + 0.1, 14), (L - 0.2, 0)),
           'bend': B((0, 0), (H - 0.35, -10), (H + 0.1, 10), (L - 0.2, 0)),
           'jaw': B((0, 0), (H - 0.1, 10), (H + 0.1, 40), (L - 0.2, 0)),
           'tail': B((0, 0), (H - 0.3, 18), (H + 0.15, -20), (L, 0)), 'tailp': B((0, 0), (H - 0.35, 18), (H + 0.1, -8), (L - 0.15, 0))}
    out |= ears((H - 0.4, H + 0.25))
    out |= merge(step('lf', H - 0.02, up=16, dz=-16, dur=0.22, back=L - 0.4), step('rf', H + 0.1, up=16, dz=-16, dur=0.22, back=L - 0.35))
    out |= merge(step('lh', H + 0.05, up=8, dz=-10, dur=0.2, back=L - 0.3), step('rh', H + 0.15, up=8, dz=-10, dur=0.2, back=L - 0.25))
    return out


def hip_check(H, L, side):
    """A flank body-slam: it leans away, then throws its whole side into whoever stands beside it, the spine snapping into a C toward them,
    the near legs stepping out, the head and tail swinging round to meet."""
    near = ('r' if side > 0 else 'l')
    far = ('l' if side > 0 else 'r')
    out = {'rootx': B((0, 0), (H - 0.35, -8 * side), (H, 26 * side), (H + 0.3, 22 * side), (L - 0.1, 0)),
           'rootroll': B((0, 0), (H - 0.35, -10 * side), (H, 22 * side), (H + 0.3, 14 * side), (L - 0.1, 0)),
           'bend': B((0, 0), (H - 0.35, 20 * side), (H, -24 * side), (L - 0.2, 0)), 'curl': B((0, 0), (H - 0.35, -10 * side), (H, 18 * side), (L - 0.2, 0)),
           'arch': B((0, 0), (H - 0.35, 10), (H, -10), (L - 0.2, 0)),
           'crouch': B((0, 0), (H - 0.35, 10), (H, 3), (L - 0.2, 0)),
           'tail': B((0, 0), (H - 0.3, 30 * side), (H + 0.1, -40 * side), (L, 0)), 'tailp': B((0, 0), (H - 0.3, 10), (H + 0.1, 20), (L - 0.15, 0)),
           'yaw': B((0, 0), (H - 0.3, 26 * side), (H, 40 * side), (L - 0.2, 0)), 'neck': B((0, 0), (H - 0.3, -30), (H, 32), (H + 0.3, 20), (L - 0.2, 0)),
           'jaw': B((0, 0), (H, 40), (L - 0.2, 0)), 'rooty': B((0, 0), (H - 0.15, 4), (H, 0))}
    out |= ears((H - 0.35, H + 0.25))
    out[near + 'f_x'] = B((0, 0), (H - 0.3, -6), (H, 24), (L - 0.2, 0))
    out[near + 'f_y'] = B((0, 0), (H - 0.25, 0), (H - 0.12, 34), (H, 0), (L - 0.4, 0), (L - 0.3, 10), (L - 0.2, 0))
    out[near + 'f_z'] = B((0, 0), (H - 0.35, 14), (H, -28), (L - 0.3, -24), (L - 0.2, 0))
    out[near + 'h_y'] = B((0, 0), (H - 0.3, 0), (H - 0.15, 16), (H, 0))
    out[near + 'h_x'] = B((0, 0), (H - 0.3, 0), (H, 10), (L - 0.2, 0))
    out[near + 'h_z'] = B((0, 0), (H - 0.3, 0), (H, -12), (L - 0.2, 0))
    out[far + 'f_y'] = B((0, 0), (H - 0.35, 0), (H - 0.25, 30), (H - 0.12, 0), (H + 0.2, 0), (H + 0.3, 20), (H + 0.42, 0))
    out[far + 'f_z'] = B((0, 0), (H - 0.35, 0), (H - 0.12, 22), (H + 0.42, -14), (L - 0.2, 0))
    out[far + 'h_y'] = B((0, 0), (H, 0), (H + 0.12, 16), (H + 0.25, 0))
    out[far + 'h_z'] = B((0, 0), (H, 0), (H + 0.25, 10), (L - 0.2, 0))
    return out


def flip_slam(L, coil, launch, H):
    """Thunder Flip (its iconic move): it sinks into a coil (held, the tell), springs up and somersaults forward over its own head, the
    tail club whipping over the top and down onto the ground in front of it; it lands on all fours one length on, crouched over the blow."""
    top = (launch + H) / 2

    def ry(t):   # the body kept above the ground through the flip (the root is at its feet: 32 px under its middle)
        if t <= launch or t >= H + 0.12:
            return 0.0
        p = ease_keys([(launch, 0), (H, 360), (H + 0.12, 360)], t)
        arc = ease_keys([(launch, 0), (top, 46), (H - 0.25, 54), (H - 0.1, 42), (H - 0.03, 14), (H, 4), (H + 0.12, 0)], t)
        return arc + 30 * (1 - math.cos(math.radians(p)))
    out = {'crouch': B(*snap((coil, launch - 0.08, 15)), (launch, -6), (H - 0.05, -2), (H + 0.12, 14), (H + 0.5, 8), (L - 0.2, 0)),
           'arch': B(*snap((coil, launch - 0.08, 18)), (launch + 0.05, -20), (top, 30), (H - 0.1, 28), (H + 0.12, 16), (H + 0.5, 6), (L - 0.2, 0)),
           'rootpitch': B((0, 0), (launch, 0), (top, 190), (H, 360)),
           'rooty': curve(ry, launch - 0.01, H + 0.15),
           'neck': B(*snap((coil, launch - 0.08, 26)), (launch + 0.05, -20), (top, 44), (H, 30), (H + 0.5, 12), (L - 0.2, 0)),
           'jaw': B((0, 0), (coil, 30), (launch - 0.08, 34), (launch, 10), (H, 56), (H + 0.5, 12), (L - 0.2, 0)),
           'tailp': B(*snap((coil, launch - 0.08, 34)), (launch + 0.1, 10), (top, -40), (H - 0.06, -10), (H, -44), (H + 0.25, -24), (L - 0.15, 0)),
           'b:tail2:x': B((0, 0), (coil, 20), (top, -30), (H, -40), (H + 0.3, -10), (L - 0.15, 0)),
           'b:tail2_b:x': B((0, 0), (coil, 20), (top, -30), (H, -50), (H + 0.3, -10), (L - 0.15, 0)),
           'tail': B((0, 0), *[(0.1 + k * 0.1, 10 if k % 2 else -10) for k in range(int((launch - 0.2) / 0.1))], (launch, 0), (L, 0)),
           'yaw': B((0, 0), (coil, 0), (launch, 0), (H + 0.5, 0), (H + 0.7, 14), (L - 0.15, 0)),
           'bend': B((0, 0), (coil, -6), (launch, 0), (H + 0.5, 0), (H + 0.7, 10), (L - 0.15, 0)),
           'b:body2:y': B((0, 0), *[(coil + k * 0.08, 7 if k % 2 else -7) for k in range(int((launch - coil - 0.1) / 0.08))], (launch, 0))}
    out |= ears((coil, H + 0.4))
    for leg, (dy, dz) in (('lf', (22, 14)), ('rf', (22, 14)), ('lh', (20, -16)), ('rh', (20, -16))):
        out[leg + '_y'] = B((0, 0), (launch, 0), (launch + 0.18, dy), (H - 0.12, dy), (H - 0.02, 4), (H + 0.05, 0))
        out[leg + '_z'] = B((0, 0), (launch, 0), (launch + 0.1, -dz * 0.6), (launch + 0.25, dz), (H - 0.12, dz), (H, 0))
    return out


def tail_spin(H, L):
    """Tail Spin: it ducks low and bends its whole body round into a C (the tell), then whips about a full turn on its fore paws, the tail
    club flung out flat round it, the hind legs skipping round; it stops facing its prey, bent the other way."""
    s0, s1 = H - 0.2, H + 0.45
    out = {'rootyaw': B((0, 0), (H - 0.5, -30), (s0, -36), (s1, 340), (s1 + 0.15, 360)),
           'bend': B((0, 0), (H - 0.5, -26), (s0, -28), (H, 22), (s1, 24), (s1 + 0.25, -12), (L - 0.15, 0)),
           'curl': B((0, 0), (H - 0.5, -10), (H, 14), (s1, 10), (L - 0.15, 0)),
           'twist': B((0, 0), (H - 0.5, -18), (H, 18), (s1, 14), (L - 0.15, 0)),
           'crouch': B((0, 0), (H - 0.5, 12), (s1, 9), (s1 + 0.2, 13), (L - 0.2, 0)),
           'arch': B((0, 0), (H - 0.5, 14), (H, -8), (s1, -6), (s1 + 0.2, 12), (L - 0.2, 0)),
           'roll': B((0, 0), (H, 12), (s1, 12), (L - 0.15, 0)),
           'tail': B((0, 0), (H - 0.5, 40), (s0, 46), (H + 0.05, -30), (s1, -38), (s1 + 0.3, 24), (L, 0)),
           'tailp': B((0, 0), (H - 0.5, 16), (H, -4), (s1, -2), (s1 + 0.3, 14), (L - 0.15, 0)),
           'yaw': B((0, 0), (H - 0.5, 26), (H, 40), (s1, 30), (s1 + 0.25, -14), (L - 0.15, 0)),
           'neck': B((0, 0), (H - 0.5, 22), (H, 6), (s1, 10), (s1 + 0.25, -10), (L - 0.2, 0)),
           'jaw': B((0, 0), (H - 0.5, 30), (s1, 24), (L - 0.2, 0)), 'hroll': B((0, 0), (H, 12), (s1, 8), (L - 0.15, 0))}
    out |= ears((H - 0.5, s1 + 0.2))
    for leg, ph, dy in (('lh', 0.0, 14), ('rh', 0.06, 14), ('lf', 0.12, 16), ('rf', 0.18, 16)):   # skipping round under it
        out[leg + '_y'] = B((0, 0), (s0, 0), *[(s0 + ph + k * 0.16, dy if k % 2 == 0 else 0) for k in range(5)], (s1 + 0.1, 0))
        out[leg + '_x'] = B((0, 0), (s0, 0), (H, 6 if leg[1] == 'h' else -4), (s1, 0))
        out[leg + '_z'] = B((0, 0), (s0, 0), (H, 8 if leg[1] == 'h' else -14), (s1 + 0.1, 0))
    return out


def hop(L, d, back=False):
    """A hop (BeastKit's HOP moves the body): the spine gathers, it springs off all four bent away from where it goes, paws drawn up, and
    lands soft and low, already facing its prey."""
    a = 0.28
    out = {'crouch': B((0, 0), (a - 0.1, 12), (a + 0.05, -4), (a + 0.35, -2), (a + 0.45, 12), (L - 0.2, 0)),
           'arch': B((0, 0), (a - 0.1, 14), (a + 0.1, -14), (a + 0.4, 4), (a + 0.5, 12), (L - 0.2, 0)),
           'bend': B((0, 0), (a, -18 * d), (a + 0.4, 12 * d), (L - 0.2, 0)), 'curl': B((0, 0), (a, 12 * d), (a + 0.4, 6 * d), (L - 0.2, 0)),
           'lean': B((0, 0), (a, -8 if back else 4), (a + 0.45, 6), (L - 0.2, 0)),
           'tail': B((0, 0), (a + 0.1, -30 * d), (a + 0.5, 14 * d), (L, 0)),
           'tailp': B((0, 0), (a + 0.1, 20 if not back else -30), (a + 0.5, 4 if not back else 34), (L - 0.2, 0)),
           'neck': B((0, 0), (a, 24), (a + 0.3, -24), (a + 0.5, 26), (L - 0.2, 0)), 'yaw': B((0, 0), (a, -20 * d), (L - 0.2, 0)),
           'jaw': B((0, 0), (a + 0.45, 24), (L - 0.2, 0)), 'rooty': B((0, 0), (a, 0), (a + 0.2, 14), (a + 0.45, 0)),
           'rootroll': B((0, 0), (a, 0), (a + 0.2, 16 * d), (a + 0.45, 0))}
    out |= ears((a - 0.1, L - 0.3))
    for leg, (dy, dz) in (('lf', (32, 18 if not back else 22)), ('rf', (32, 18 if not back else 22)), ('lh', (14, -10)), ('rh', (14, -10))):
        out[leg + '_y'] = B((0, 0), (a + 0.05, 0), (a + 0.18, dy), (a + 0.4, 4), (a + 0.47, 0))
        out[leg + '_z'] = B((0, 0), (a + 0.05, 0), (a + 0.18, dz), (a + 0.45, 0))
        out[leg + '_x'] = B((0, 0), (a + 0.05, 0), (a + 0.25, 8 * d * (1 if leg[1] == 'f' else 0.5) * (1 if leg[0] == ('r' if d > 0 else 'l') else -1)), (a + 0.5, 0))
    return out


def charge_windup(H, L):
    """Shoulder Charge: it swings its head aside and low and drops its near shoulder (the tell), digs in with all four, and explodes into
    the charge (its run takes over at the hit)."""
    out = {'crouch': B((0, 0), (H - 0.25, 13), (H, 6), (L, 6)), 'lean': B((0, 0), (H - 0.25, 6), (H, 10), (L, 10)),
           'rootroll': B((0, 0), (H - 0.25, -16), (H, -12), (L, -12)), 'twist': B((0, 0), (H - 0.25, -16), (H, -10), (L, -10)),
           'yaw': B((0, 0), (H - 0.28, -34), (H, -20), (L, -20)), 'neck': B((0, 0), (0.1, -18), (0.26, 38), (H, 24), (L, 24)),
           'arch': B((0, 0), (H - 0.25, 18), (H, -12), (L, -10)), 'bend': B((0, 0), (H - 0.25, -16), (H, -8), (L, -8)),
           'jaw': B((0, 0), (H - 0.2, 30), (L, 20)), 'tail': B((0, 0), (H - 0.2, 24), (H, -10), (L, 0)),
           'tailp': B((0, 0), (H - 0.25, 14), (H, 20), (L, 16)), 'hipz': B((0, 0), (H - 0.25, 8), (H, -6), (L, -4))}
    out |= ears((0.05, L))
    out['lf_y'] = B((0, 0), (H - 0.32, 0), (H - 0.24, 20), (H - 0.16, 0), (H + 0.05, 0), (H + 0.15, 28), (H + 0.28, 0))
    out['lf_z'] = B((0, 0), (H - 0.32, 0), (H - 0.16, 12), (H + 0.05, 14), (H + 0.28, -24), (L, -24))
    out['rf_y'] = B((0, 0), (H - 0.25, 0), (H - 0.15, 16), (H - 0.05, 0), (H + 0.12, 0), (H + 0.22, 24), (H + 0.34, 0))
    out['rf_z'] = B((0, 0), (H - 0.25, 0), (H - 0.05, 8), (H + 0.12, 10), (H + 0.34, -26), (L, -26))
    out['lh_y'] = B((0, 0), (H - 0.2, 0), (H - 0.1, 18), (H, 0))
    out['lh_z'] = B((0, 0), (H - 0.2, -4), (H, 20), (L, 14))
    out['rh_y'] = B((0, 0), (H - 0.1, 0), (H, 18), (H + 0.1, 0))
    out['rh_z'] = B((0, 0), (H - 0.1, -4), (H + 0.1, 20), (L, 14))
    return out


def pounce(H, L, land):
    """Static Leap: crouched with its haunches wiggling, it springs (BeastKit's LEAP throws the body at the hit): the spine uncoils from a
    hump to a full stretch (fore paws thrown far out ahead, hind legs trailing, head reaching), then it lands on its prey with both fore
    paws, compressing (the spine humped, the paws pinning), and gathers itself."""
    up = H - 0.5
    wig = [(0.1 + k * 0.08, (8 if k % 2 == 0 else -8)) for k in range(int((up - 0.2) / 0.08))]
    out = {'crouch': B((0, 0), (up, 15), (H - 0.06, 15), (H + 0.08, -6), (land - 0.04, -2), (land + 0.08, 14), (land + 0.45, 6), (L - 0.2, 0)),
           'arch': B((0, 0), (up, 16), (H - 0.06, 18), (H + 0.12, -22), (land - 0.08, -16), (land + 0.08, 20), (land + 0.5, 6), (L - 0.2, 0)),
           'lean': B((0, 0), (up, 8), (H + 0.1, -10), (land - 0.1, 6), (land + 0.05, 12), (L - 0.2, 0)),
           'rooty': B((0, 0), (H, 0), (H + 0.2, 24), (land - 0.1, 14), (land, 0)),
           'b:body2:y': B((0, 0), *wig, (up, 0)), 'b:body:z': B((0, 0), *[(t, v * 0.5) for t, v in wig], (up, 0)),
           'neck': B((0, 0), (up, 30), (H, 28), (H + 0.15, -28), (land - 0.1, -10), (land, 30), (land + 0.3, 14), (L - 0.2, 0)),
           'jaw': B((0, 0), (up, 24), (H + 0.1, 50), (land, 60), (land + 0.4, 10), (L - 0.2, 0)),
           'tailp': B((0, 0), (up, 16), (H + 0.2, 26), (land, -12), (L - 0.2, 0)), 'tail': B((0, 0), (H + 0.2, 0), (land + 0.1, 16), (land + 0.4, -10), (L, 0)),
           'yaw': B((0, 0), (up, 8), (H, 0), (land + 0.3, -10), (L - 0.15, 0))}
    out |= ears((up, land + 0.4))
    for leg in ('lf', 'rf'):
        out[leg + '_y'] = B((0, 0), (H, 0), (H + 0.15, 28), (land - 0.1, 18), (land, 0))
        out[leg + '_z'] = B((0, 0), (up, 6), (H, 8), (H + 0.15, -40), (land - 0.05, -34), (land + 0.1, -18), (L - 0.3, -8), (L - 0.1, 0))
        out[leg + '_r'] = B((0, 0), (H + 0.15, 30), (land, -20), (land + 0.25, 0))
    for leg in ('lh', 'rh'):
        out[leg + '_y'] = B((0, 0), (H + 0.05, 0), (H + 0.22, 14), (land - 0.06, 4), (land, 0))
        out[leg + '_z'] = B((0, 0), (up, -6), (H + 0.05, 0), (H + 0.22, 30), (land - 0.1, 8), (land, 0))
    return out


def rear_slam(H, L):
    """Ground Smash: it rears high on its hind legs (fore paws raised and spread, the spine hollowed, the head thrown back), holds there,
    then crashes both fore paws down together, the spine snapping into a hump and the head driving down after them."""
    up = H - 0.5
    out = {'rear': B((0, 0), (up, 50), (H - 0.12, 56), (H, 0), (L, 0)),
           'lf_y': B((0, 0), (up, 44), (H - 0.12, 46), (H - 0.04, 22), (H, 0)), 'rf_y': B((0, 0), (up, 46), (H - 0.12, 48), (H - 0.04, 24), (H, 0)),
           'lf_z': B((0, 0), (up - 0.3, 14), (up, -30), (H - 0.12, -34), (H, -18), (L - 0.3, -18), (L - 0.05, 0)), 'rf_z': B((0, 0), (up - 0.25, 14), (up, -26), (H - 0.12, -32), (H, -18), (L - 0.3, -18), (L - 0.05, 0)),
           'lf_x': B((0, 0), (up, 18), (H, 4), (L - 0.3, 0)), 'rf_x': B((0, 0), (up, 18), (H, 4), (L - 0.3, 0)),
           'arch': B((0, 0), (up - 0.2, 10), (up, -20), (H - 0.1, -22), (H, 22), (H + 0.3, 10), (L - 0.3, 0)),
           'lean': B((0, 0), (up, -6), (H, 10), (L - 0.3, 0)), 'crouch': B((0, 0), (up - 0.2, 10), (up, -2), (H, 13), (H + 0.4, 6), (L - 0.3, 0)),
           'neck': B((0, 0), (up - 0.2, 20), (up, -34), (H - 0.1, -30), (H, 34), (H + 0.4, 16), (L - 0.3, 0)),
           'jaw': B((0, 0), (up, 56), (H, 30), (H + 0.4, 6), (L - 0.3, 0)),
           'hroll': B((0, 0), (up, -10), (H - 0.1, 10), (H, 0)),
           'tailp': B((0, 0), (up - 0.2, 10), (up, -18), (H, 30), (H + 0.4, 10), (L - 0.3, 0)),
           'tail': B((0, 0), (up, 16), (H - 0.1, -16), (H + 0.2, 20), (L, 0)),
           'bend': B((0, 0), (up, 10), (H - 0.1, -10), (H + 0.3, 6), (L - 0.2, 0))}
    out |= ears((up - 0.2, H + 0.4))
    out |= merge(step('lh', up - 0.05, up=6, dz=-6, dur=0.2), step('rh', up + 0.1, up=6, dz=-4, dur=0.2))
    return out


def tail_hammer(H, L, side=1):
    """Tail Hammer (for whoever stands behind): it looks back over its shoulder (the spine bent round), plants its fore paws, heaves its
    hips up and swings the club high over its back, then hammers it down behind it, the hind legs kicking up with the blow."""
    out = {'yaw': B((0, 0), (H - 0.5, 50 * side), (H, 64 * side), (L - 0.2, 0)), 'bend': B((0, 0), (H - 0.5, 22 * side), (H, 28 * side), (L - 0.2, 0)),
           'neck': B((0, 0), (H - 0.5, -14), (H, 8), (L - 0.2, 0)), 'hroll': B((0, 0), (H - 0.5, -14 * side), (L - 0.2, 0)),
           'tailp': B((0, 0), (H - 0.5, 70), (H - 0.08, 76), (H, -36), (H + 0.2, -20), (L - 0.15, 0)),
           'b:tail2:x': B((0, 0), (H - 0.5, 26), (H, -20), (L - 0.15, 0)), 'b:tail2_b:x': B((0, 0), (H - 0.5, 34), (H, -40), (L - 0.15, 0)),
           'tail': B((0, 0), (H - 0.5, -16 * side), (H, 10 * side), (L, 0)),
           'arch': B((0, 0), (H - 0.5, -18), (H, 20), (H + 0.3, 8), (L - 0.2, 0)),
           'lean': B((0, 0), (H - 0.5, 10), (H - 0.1, 14), (H, 4), (L - 0.2, 0)),
           'crouch': B((0, 0), (H - 0.5, 4), (H, 10), (L - 0.2, 0)),
           'rootpitch': B((0, 0), (H - 0.5, 8), (H - 0.1, 12), (H, 0), (L - 0.2, 0)),
           'jaw': B((0, 0), (H - 0.5, 34), (H, 50), (H + 0.4, 8), (L - 0.2, 0))}
    out |= ears((H - 0.5, H + 0.3))
    for leg, k in (('lh', 0.0), ('rh', 0.04)):
        out[leg + '_y'] = B((0, 0), (H - 0.45 + k, 0), (H - 0.2 + k, 10), (H + k, 18), (H + 0.2 + k, 4), (H + 0.3 + k, 0))
        out[leg + '_z'] = B((0, 0), (H - 0.45 + k, 0), (H + k, 24), (H + 0.3 + k, 6), (L - 0.25, 0))
    for leg, k in (('lf', 0.0), ('rf', 0.06)):
        out[leg + '_z'] = B((0, 0), (H - 0.55 + k, 0), (H - 0.4 + k, -24), (H + 0.1 + k, -24), (H + 0.3 + k, -8), (L - 0.3, -6), (L - 0.05, 0))
        out[leg + '_y'] = B((0, 0), (H - 0.55 + k, 0), (H - 0.47 + k, 24), (H - 0.4 + k, 0), (H + 0.1 + k, 0), (H + 0.2 + k, 14), (H + 0.3 + k, 0))
    return out


def back_press(H, L):
    """Back Press (for whoever is under it, the MH charged body press): it springs up and throws itself over onto its back, all four legs
    flailing in the air, the full weight of its armored back crushing the ground under it; it rolls on over and back onto its feet."""
    over = H + 0.75
    out = {'crouch': B((0, 0), (H - 0.5, 14), (H - 0.32, 14), (H - 0.25, -6), (over + 0.1, 10), (over + 0.4, 4), (L - 0.2, 0)),
           'rootroll': B((0, 0), (H - 0.3, 0), (H - 0.1, 90), (H, 180), (H + 0.35, 190), (over, 360)),
           'rooty': B((0, 0), (H - 0.32, 0), (H - 0.15, 38), (H, 52), (H + 0.35, 52), (over - 0.2, 34), (over, 0)),
           'arch': B((0, 0), (H - 0.5, 18), (H - 0.25, -16), (H, -24), (H + 0.35, -20), (over, 14), (L - 0.2, 0)),
           'curl': B((0, 0), (H - 0.3, 14), (H + 0.35, 10), (over, -10), (L - 0.2, 0)),
           'neck': B((0, 0), (H - 0.5, 24), (H - 0.25, -30), (H, 34), (H + 0.35, 28), (over, 20), (L - 0.2, 0)),   # on its back the head tucks to the chest (up, off the ground)
           'head': B((0, 0), (H - 0.5, 8), (H, 16), (H + 0.35, 12), (over, -6), (L - 0.2, 0)),
           'yaw': B((0, 0), (H, 20), (H + 0.35, -20), (over, 10), (L - 0.15, 0)),
           'jaw': B((0, 0), (H - 0.3, 50), (H + 0.35, 40), (over, 20), (L - 0.2, 0)),
           'tail': B((0, 0), (H - 0.3, 20), (H, -30), (H + 0.35, 30), (over, -14), (L, 0)), 'tailp': B((0, 0), (H - 0.3, 20), (H, -20), (over, 10), (L - 0.2, 0))}
    out |= ears((H - 0.5, over + 0.2))
    for i, leg in enumerate(('lf', 'rf', 'lh', 'rh')):
        out[leg + '_y'] = B((0, 0), (H - 0.2, 0), *[(H - 0.1 + k * 0.12 + i * 0.03, 26 if k % 2 else 8) for k in range(8)], (over + 0.05, 0))
        out[leg + '_z'] = B((0, 0), (H - 0.2, 0), *[(H - 0.1 + k * 0.12 + i * 0.03, -12 if k % 2 else 10) for k in range(8)], (over + 0.05, 0))
    return out


def charge_up(L):
    """The charge-up (ZinogreTheme plays it: thunderbugs stream into its back): it sinks low and rubs itself side to side against the air
    (a shiver of the whole body), then rears onto its haunches and howls at the sky, trembling, the fur of its back on end; it drops back
    down in a crackling shake."""
    rub = [(0.6 + k * 0.22, 1 if k % 2 else -1) for k in range(6)]
    return {'crouch': B((0, 0), (0.5, 14), (1.8, 13), (2.2, -2), (3.4, -2), (3.7, 10), (L - 0.2, 0)),
            'arch': B((0, 0), (0.5, 20), (1.8, 22), (2.2, -18), (3.4, -16), (3.7, 18), (L - 0.2, 0)),
            'rear': B((0, 0), (1.8, 0), (2.2, 34), (3.4, 30), (3.7, 0)),
            'bend': B((0, 0), *[(t, 18 * v) for t, v in rub], (1.9, 0)), 'curl': B((0, 0), *[(t + 0.05, 12 * v) for t, v in rub], (1.9, 0)),
            'roll': B((0, 0), *[(t, 10 * v) for t, v in rub], (1.9, 0)), 'shift': B((0, 0), *[(t, 0.8 * v) for t, v in rub], (1.9, 0)),
            'neck': B((0, 0), (0.5, 30), (1.8, 26), (2.2, -50), (3.4, -54), (3.7, 20), (L - 0.2, 0)),
            'jaw': B((0, 0), (0.5, 14), (2.0, 10), (2.3, 64), (3.3, 60), (3.6, 10), (L - 0.2, 0)),
            'hroll': B((0, 0), *[(2.3 + k * 0.07, 4 if k % 2 else -4) for k in range(15)], (3.4, 0), *[(3.7 + k * 0.06, 14 if k % 2 else -14) for k in range(5)], (4.1, 0)),
            'tailp': B((0, 0), (0.5, 30), (1.8, 34), (2.2, 10), (3.4, 14), (3.7, 40), (L - 0.2, 0)),
            'tail': B((0, 0), *[(t + 0.1, -26 * v) for t, v in rub], (2.0, 0), (L, 0)),
            'b:ear:x': B((0, 0), (0.4, -40), (3.6, -40), (L - 0.1, 0)), 'b:ear2:x': B((0, 0), (0.4, -40), (3.6, -40), (L - 0.1, 0)),
            'b:chest:z': B((0, 0), (3.6, 0), *[(3.7 + k * 0.06, 10 if k % 2 else -10) for k in range(6)], (4.1, 0)),
            'b:body2:z': B((0, 0), (3.65, 0), *[(3.75 + k * 0.06, 8 if k % 2 else -8) for k in range(6)], (4.15, 0))} | merge(
        step('lf', 2.0, up=32, dz=-16, dur=0.2, back=3.55), step('rf', 2.05, up=32, dz=-16, dur=0.2, back=3.6))


# ---- ultras

def thunderfall(L, coil, launch, H):
    """Ultra, Thunderfall Somersault: it coils, trembling with charge (held long), springs high over its prey (stretched long, nose to the
    sky), curls into a ball at the top and somersaults, and crashes down tail-club first: lightning bursts out of the ground round it
    (ZinogreMoves). It lands crouched over the crater, and shakes the static off."""
    top = launch + 0.42

    def ry(t):
        if t <= launch or t >= H + 0.1:
            return 0.0
        p = ease_keys([(launch + 0.12, 0), (top + 0.1, 170), (H, 360)], t)
        arc = ease_keys([(launch, 0), (launch + 0.2, 40), (top, 74), (H - 0.18, 30), (H, 2), (H + 0.1, 0)], t)
        return arc + 30 * (1 - math.cos(math.radians(p)))
    trem = [(coil + k * 0.05, 4 if k % 2 else -4) for k in range(int((launch - coil - 0.1) / 0.05))]
    out = {'crouch': B(*snap((coil, launch - 0.1, 16)), (launch, -8), (H - 0.05, -2), (H + 0.1, 15), (H + 0.6, 10), (L - 0.2, 0)),
           'arch': B(*snap((coil, launch - 0.1, 20)), (launch + 0.05, -26), (top, 34), (H - 0.15, 30), (H + 0.1, 20), (H + 0.6, 8), (L - 0.2, 0)),
           'rootpitch': B((0, 0), (launch + 0.12, 0), (top + 0.1, 170), (H, 360)),
           'rooty': curve(ry, launch - 0.01, H + 0.12, 30),
           'b:chest:z': B((0, 0), *trem, (launch, 0)),
           'neck': B(*snap((coil, launch - 0.1, 30)), (launch + 0.05, -40), (top, 48), (H - 0.1, 30), (H + 0.6, 14), (L - 0.2, 0)),
           'jaw': B((0, 0), (coil, 40), (launch - 0.1, 44), (launch + 0.05, 64), (top, 10), (H, 62), (H + 0.6, 14), (L - 0.2, 0)),
           'tailp': B(*snap((coil, launch - 0.1, 40)), (launch + 0.1, -10), (top, 50), (H - 0.1, 40), (H, -46), (H + 0.3, -24), (L - 0.15, 0)),
           'b:tail2:x': B((0, 0), (coil, 20), (top, 40), (H - 0.1, 30), (H, -40), (H + 0.3, -10), (L - 0.15, 0)),
           'b:tail2_b:x': B((0, 0), (coil, 24), (top, 50), (H - 0.1, 40), (H, -50), (H + 0.3, -10), (L - 0.15, 0)),
           'tail': B((0, 0), *[(coil + k * 0.12, 12 if k % 2 else -12) for k in range(int((launch - coil) / 0.12))], (launch, 0), (H + 0.6, 0),
                     *[(H + 0.65 + k * 0.08, 16 if k % 2 else -16) for k in range(6)], (L, 0)),
           'b:chest:y': B((0, 0), (H + 0.6, 0), *[(H + 0.65 + k * 0.08, 8 if k % 2 else -8) for k in range(6)], (L - 0.2, 0)),
           'hroll': B((0, 0), (H + 0.6, 0), *[(H + 0.62 + k * 0.08, 14 if k % 2 else -14) for k in range(6)], (L - 0.2, 0))}
    out |= ears((coil, H + 0.6))
    for leg, (dy, dz) in (('lf', (24, 16)), ('rf', (24, 16)), ('lh', (22, -18)), ('rh', (22, -18))):
        out[leg + '_y'] = B((0, 0), (launch, 0), (launch + 0.3, dy), (H - 0.15, dy), (H - 0.05, 6), (H, 0))
        out[leg + '_z'] = B((0, 0), (launch, 0), (launch + 0.12, -dz * 0.8), (launch + 0.35, dz), (H - 0.15, dz), (H, 0))
    return out


def triple_slam(L, hits):
    """Ultra, Triple Thunder Slam: three paw slams marching forward, each paw held high and snapped down (pose to pose), a bolt on each
    (ZinogreMoves); the third a rear-up onto its hind legs and both paws together."""
    out = {}
    for i, h in enumerate(hits[:2]):
        side = 1 if i % 2 == 0 else -1
        s = paw_slam(h, h + 0.7, side, hold=0.15)
        end = hits[i + 1] - 0.66 if i == 0 else hits[2] - 0.6
        for k, v in s.items():
            pts = [x for x in v if h - 0.65 <= x[0] <= end]
            out.setdefault(k, [(0, 0)]).extend(pts)
    r = rear_slam(hits[2], L)
    for k, v in r.items():
        pts = [x for x in v if x[0] >= hits[2] - 0.6]
        out.setdefault(k, [(0, 0)]).extend(pts)
    for k in out:
        out[k] = sorted({t: v for t, v in out[k]}.items())
        if out[k][-1][0] < L - 0.1:
            out[k] = out[k] + [(L - 0.05, 0)]
    return out


def storm(L, rise, howl_end, slam):
    """Ultra, Thunder Storm: it rears up high onto its hind legs and howls at the sky, held long and trembling, fore paws clawing the air,
    while lightning walks in on its prey (ZinogreMoves); then it crashes both paws down to call the last great bolt."""
    trem = [(rise + 0.3 + k * 0.07, 5 if k % 2 else -5) for k in range(int((howl_end - rise - 0.3) / 0.07))]
    claw = lambda ph, a: [(rise + 0.3 + ph + k * 0.3, a if k % 2 else a * 0.4) for k in range(int((howl_end - rise - 0.4) / 0.3))]
    out = {'rear': B((0, 0), (rise - 0.4, 0), (rise, 62), (howl_end, 66), (slam - 0.1, 70), (slam, 0), (L, 0)),
           'crouch': B((0, 0), (rise - 0.4, 14), (rise, -2), (howl_end, -2), (slam, 15), (slam + 0.5, 8), (L - 0.2, 0)),
           'arch': B((0, 0), (rise - 0.4, 18), (rise, -22), (howl_end, -24), (slam - 0.1, -26), (slam, 24), (slam + 0.5, 10), (L - 0.2, 0)),
           'neck': B((0, 0), (rise - 0.4, 26), (rise, -52), (howl_end, -58), (slam - 0.1, -30), (slam, 36), (slam + 0.5, 16), (L - 0.2, 0)),
           'jaw': B((0, 0), (rise - 0.2, 20), (rise + 0.2, 66), (howl_end, 62), (slam - 0.1, 40), (slam, 50), (slam + 0.5, 10), (L - 0.2, 0)),
           'hroll': B((0, 0), *trem, (howl_end + 0.05, 0)),
           'tailp': B((0, 0), (rise - 0.4, 30), (rise, -10), (howl_end, -14), (slam, 40), (slam + 0.4, 12), (L - 0.2, 0)),
           'tail': B((0, 0), *[(rise + k * 0.35, 18 if k % 2 else -18) for k in range(int((howl_end - rise) / 0.35))], (slam, 0), (L, 0)),
           'yaw': B((0, 0), (rise, 0), (rise + 0.8, 16), (howl_end - 0.6, -16), (howl_end, 0)),
           'bend': B((0, 0), (rise, 0), (rise + 0.8, 10), (howl_end - 0.6, -10), (howl_end, 0)),
           'lf_y': B((0, 0), (rise, 22), *claw(0.0, 30), (slam - 0.08, 24), (slam, 0)),
           'rf_y': B((0, 0), (rise, 22), *claw(0.15, 30), (slam - 0.08, 24), (slam, 0)),
           'lf_z': B((0, 0), (rise, -14), *claw(0.0, -24), (slam, -18), (L - 0.3, -18), (L - 0.05, 0)),
           'rf_z': B((0, 0), (rise, -14), *claw(0.15, -24), (slam, -18), (L - 0.3, -18), (L - 0.05, 0)),
           'lf_x': B((0, 0), (rise, 12), (slam, 4), (L - 0.3, 0)), 'rf_x': B((0, 0), (rise, 12), (slam, 4), (L - 0.3, 0))}
    out |= ears((rise - 0.4, slam + 0.4))
    out |= merge(step('lh', rise - 0.2, up=6, dz=-6, dur=0.2), step('rh', rise - 0.1, up=6, dz=-4, dur=0.2),
                 step('lh', slam + 0.15, up=8, dz=-10, dur=0.2, back=L - 0.3))
    return out


def bound_cycle(t0, t1, per=0.2):
    """A flat-out bound from t0 to t1 (a lightning dash: the body is thrown by ZinogreMoves): each stride the spine coils and stretches, the
    fore paws reach and the hind paws drive in pairs, the head low and steady."""
    out = {}
    n = max(1, int((t1 - t0) / per))
    for k in range(n):
        t = t0 + k * per
        for c, a, b in (('arch', 16, -18), ('crouch', 9, -1), ('neck', 16, 4), ('tailp', 4, 14), ('lean', 4, -2)):
            out.setdefault(c, []).extend([(t, a), (t + per * 0.5, b)])
        for leg, ph, z in (('lf', 0.0, -24), ('rf', 0.08, -24), ('lh', 0.5, 20), ('rh', 0.58, 20)):
            a = t + ph * per
            back = 12 if leg[1] == 'f' else -12
            out.setdefault(leg + '_y', []).extend([(a, 0), (a + per * 0.22, 18), (a + per * 0.45, 0)])
            out.setdefault(leg + '_z', []).extend([(a, back), (a + per * 0.3, z), (a + per * 0.48, z * 0.3)])
    return out


def zigzag(L, hop, dashes, leap, H):
    """Ultra, Lightning Zigzag (the Wild Assault's idiom, docs/beasts/BEAST_PLAYBOOK.md 'Read this first'): a snap back-hop, then four
    ricochets at thunder speed round its prey (ZinogreMoves throws it ~30 b/s and turns it into each line; a bolt where each ends), each
    a coil snapped into a full stretch, banked hard into the line, a bound off the ground and a skid that twists it round into the next;
    the head stays locked on its prey the whole time. Then it leaps high and plunges onto its prey both paws first."""
    out = {k: [(0, 0)] for k in ('crouch', 'arch', 'lean', 'rootroll', 'rooty', 'rootpitch', 'bend', 'curl', 'neck', 'yaw', 'tail', 'jaw',
                                 'tailp', 'twist', 'head')}
    legs = {k: [(0, 0)] for k in ('lf_y', 'rf_y', 'lh_y', 'rh_y', 'lf_z', 'rf_z', 'lh_z', 'rh_z')}
    # the back-hop: crouch, spring back, land coiled
    out['crouch'] += [(hop - 0.12, 12), (hop, -4), (hop + 0.22, 14)]
    out['rooty'] += [(hop, 0), (hop + 0.1, 14), (hop + 0.2, 0)]
    out['arch'] += [(hop - 0.12, 14), (hop + 0.1, -10), (hop + 0.22, 18)]
    out['neck'] += [(hop - 0.12, 20), (hop + 0.1, -16), (hop + 0.22, 22)]
    for leg in ('lf', 'rf', 'lh', 'rh'):
        legs[leg + '_y'] += [(hop, 0), (hop + 0.08, 14), (hop + 0.2, 0)]
        legs[leg + '_z'] += [(hop, 0), (hop + 0.1, 10 if leg[1] == 'f' else -8), (hop + 0.2, 0)]
    for i, h in enumerate(dashes):
        d = 1 if i % 2 == 0 else -1      # +1: this line goes to its prey's left (the body banks left, the head looks right at its prey)
        e = h + 0.3                       # the skid at the end of the line
        out['crouch'] += [(h - 0.08, 14), (h, -4), (h + 0.18, 2), (e, 14)]
        out['arch'] += [(h - 0.08, 18), (h + 0.04, -24), (h + 0.2, -12), (e, 20)]
        out['lean'] += [(h - 0.08, 8), (h + 0.04, 12), (e, -10)]
        out['rooty'] += [(h, 0), (h + 0.1, 16), (h + 0.22, 4), (e, 0)]
        out['rootroll'] += [(h - 0.08, 6 * d), (h + 0.08, -28 * d), (h + 0.24, -20 * d), (e, 14 * d), (e + 0.08, 0)]
        out['bend'] += [(h - 0.08, 22 * d), (h + 0.08, -18 * d), (e, 26 * d)]
        out['curl'] += [(h - 0.08, 10 * d), (h + 0.08, -12 * d), (e, 14 * d)]
        out['twist'] += [(h - 0.08, 10 * d), (h + 0.08, -10 * d), (e, 16 * d)]
        out['yaw'] += [(h - 0.08, 46 * d), (h + 0.08, 52 * d), (e, 30 * d)]
        out['head'] += [(h - 0.08, 0), (h + 0.08, -8), (e, 6)]
        out['neck'] += [(h - 0.08, 24), (h + 0.04, -8), (h + 0.2, 2), (e, 22)]
        out['tail'] += [(h - 0.04, 34 * d), (h + 0.2, -44 * d), (e, -20 * d)]
        out['tailp'] += [(h - 0.08, 4), (h + 0.08, 10), (e, 0)]   # streaming out behind, not up
        out['jaw'] += [(h - 0.08, 20), (h + 0.04, 50), (e, 24)]
        for leg, ph, z in (('lf', 0.02, -30), ('rf', 0.04, -30), ('lh', 0.06, 26), ('rh', 0.08, 26)):
            legs[leg + '_y'] += [(h - 0.02 + ph * 0.5, 0), (h + ph + 0.06, 18), (h + 0.22, 8), (e - 0.02, 0)]
            legs[leg + '_z'] += [(h - 0.02 + ph * 0.5, 0), (h + ph + 0.06, z), (h + 0.22, z * 0.4), (e, (-8 if leg[1] == 'f' else 6))]
    # the leap and the plunge: a deep coil, a high arc, nose-down dive onto both fore paws
    top = (leap + H) / 2
    out['crouch'] += [(leap - 0.12, 16), (leap, -6), (H - 0.04, 0), (H + 0.06, 16), (H + 0.5, 8)]
    out['arch'] += [(leap - 0.12, 22), (leap + 0.06, -26), (top, -10), (H - 0.06, 18), (H + 0.06, 24), (H + 0.5, 10)]
    out['rooty'] += [(leap, 0), (leap + 0.12, 40), (top, 64), (H - 0.1, 26), (H, 0)]
    out['rootpitch'] += [(leap, 0), (leap + 0.12, -22), (top, 0), (H - 0.06, 26), (H + 0.08, 10), (H + 0.3, 0)]
    out['neck'] += [(leap - 0.12, 26), (leap + 0.06, -30), (top, 10), (H - 0.06, 28), (H + 0.08, 38), (H + 0.5, 14)]
    out['jaw'] += [(leap - 0.12, 30), (top, 20), (H - 0.06, 66), (H + 0.3, 30)]
    out['tailp'] += [(leap - 0.12, 6), (top, 14), (H, -10), (H + 0.3, 8)]
    out['tail'] += [(leap, 0), (H + 0.3, 0), (H + 0.4, 22), (H + 0.55, -22), (H + 0.7, 0)]
    out['yaw'] += [(leap - 0.12, 0), (H, 0)]
    for c in ('bend', 'curl', 'twist', 'rootroll', 'lean', 'head'):
        out[c] += [(leap - 0.12, 0), (H + 0.3, 0)]
    for leg, (dy, dz) in (('lf', (16, -26)), ('rf', (16, -26)), ('lh', (22, 18)), ('rh', (22, 18))):
        legs[leg + '_y'] += [(leap, 0), (leap + 0.12, dy), (H - 0.1, dy * 0.6), (H, 0)]
        legs[leg + '_z'] += [(leap, 0), (leap + 0.12, -dz * 0.5), (top, dz), (H - 0.06, dz * 0.8), (H, (-20 if leg[1] == 'f' else 0)),
                             (L - 0.35, (-20 if leg[1] == 'f' else 0)), (L - 0.1, 0)]
    out.update(legs)
    out = {k: sorted({t: v for t, v in pts}.items()) for k, pts in out.items()}
    for k in out:
        if out[k][-1][0] < L - 0.1:
            out[k].append((L - 0.05, 0))
    out |= ears((hop - 0.15, H + 0.6))
    out['hroll'] = B((0, 0), (H + 0.5, 0), *[(H + 0.55 + k * 0.07, 14 if k % 2 else -14) for k in range(5)], (H + 0.95, 0))
    return out


def orbs(H1, H2, L):
    """Lightning Orbs (MH): it springs up and spins a half turn to the left in the air, slamming its tail club down as it lands to fling
    two thunderbug orbs out to one side (ZinogreMoves); then springs and spins back the other way, slamming again, two more to the other
    side. Each spin: a coil, the head leading the turn, the legs tucked, the spine bent round, the tail whipped flat, a hard landing."""
    def spin(h, a0, a1, d):
        j = h - 0.45                      # the spring
        return {'rootyaw': [(j - 0.05, a0), (j + 0.05, a0 + (a1 - a0) * 0.1), (h - 0.06, a1 - (a1 - a0) * 0.04), (h, a1)],
                'rooty': [(j, 0), (j + 0.1, 22), (j + 0.25, 30), (h - 0.06, 6), (h, 0)],
                'crouch': [(j - 0.15, 14), (j, 13), (j + 0.08, -6), (h - 0.06, 2), (h + 0.06, 16), (h + 0.35, 8)],
                'arch': [(j - 0.15, 18), (j + 0.08, -16), (j + 0.25, 10), (h, 24), (h + 0.35, 8)],
                'bend': [(j - 0.15, -14 * d), (j + 0.1, 26 * d), (h - 0.05, 30 * d), (h + 0.1, -10 * d), (h + 0.4, 0)],
                'curl': [(j - 0.15, -8 * d), (j + 0.1, 14 * d), (h + 0.1, -6 * d)],
                'yaw': [(j - 0.15, -16 * d), (j + 0.05, 40 * d), (h - 0.05, 34 * d), (h + 0.1, -20 * d), (h + 0.4, 0)],
                'neck': [(j - 0.15, 24), (j + 0.08, -14), (h - 0.05, 10), (h + 0.08, 30), (h + 0.4, 12)],
                'jaw': [(j - 0.15, 20), (j + 0.08, 50), (h, 30), (h + 0.1, 60), (h + 0.4, 20)],
                'tail': [(j - 0.1, -30 * d), (j + 0.2, -56 * d), (h - 0.04, 50 * d), (h + 0.12, 30 * d), (h + 0.45, 0)],
                'tailp': [(j - 0.1, 10), (j + 0.2, -34), (h - 0.04, -20), (h + 0.02, 44), (h + 0.3, 20), (h + 0.5, 0)],
                'b:tail2:x': [(j, 0), (j + 0.2, -20), (h - 0.04, -10), (h + 0.02, 30), (h + 0.4, 0)],
                'rootroll': [(j, 0), (j + 0.15, -18 * d), (h - 0.05, -10 * d), (h + 0.1, 8 * d), (h + 0.3, 0)],
                **{leg + '_y': [(j, 0), (j + 0.12, 20), (h - 0.1, 14), (h, 0)] for leg in ('lf', 'rf', 'lh', 'rh')},
                **{leg + '_z': [(j, 0), (j + 0.12, (-10 if leg[1] == 'f' else 10)), (h - 0.1, (-6 if leg[1] == 'f' else 6)), (h, 0)]
                   for leg in ('lf', 'rf', 'lh', 'rh')}}
    out = merge(spin(H1, 0, -180, 1), spin(H2, -180, 0, -1))
    for k in out:
        out[k] = [(0, 0)] + out[k] + ([] if out[k][-1][0] >= L - 0.1 else [(L - 0.05, out[k][-1][1] if k == 'rootyaw' else 0)])
    out['b:chest:z'] = [(0, 0)] + [(0.05 + k * 0.05, 5 if k % 2 else -5) for k in range(5)] + [(0.35, 0)]
    out |= ears((0.1, H2 + 0.4))
    return out


def rising_claw(H, L):
    """Rising Claw (MH, its enraged signature): it rises onto its hind legs and feints with the left claw (a half stomp), draws the right
    claw back low by its chest where it crackles with charge (trembling, held: the tell), then rakes it up and out in a rising uppercut that
    tears three lines of lightning out of the ground ahead (ZinogreMoves); it falls forward onto both paws and shakes its head."""
    f0, f1, c0, up = 0.42, 0.58, 0.72, H - 0.16
    trem = [(c0 + k * 0.05, 4 if k % 2 else -4) for k in range(int((up - c0) / 0.05))]
    out = {'rear': B((0, 0), (0.32, 34), (f0, 36), (f1, 22), (c0, 30), (up, 26), (H, 50), (H + 0.22, 56), (H + 0.6, 0), (L, 0)),
           'crouch': B((0, 0), (0.32, -2), (f1, 4), (up, 9), (H, -6), (H + 0.6, 16), (H + 0.95, 6), (L - 0.2, 0)),
           'arch': B((0, 0), (0.32, -18), (f1, 10), (up, 16), (H, -26), (H + 0.22, -30), (H + 0.6, 12), (H + 1.0, 4), (L - 0.2, 0)),
           'bend': B((0, 0), (0.32, -8), (f1, -14), (up, -22), (H, 18), (H + 0.3, 14), (L - 0.2, 0)),
           'curl': B((0, 0), (f1, -8), (up, -16), (H, 14), (L - 0.2, 0)),
           'twist': B((0, 0), (f1, -10), (up, -22), (H, 24), (H + 0.3, 16), (L - 0.2, 0)),
           'yaw': B((0, 0), (0.32, -10), (f0, -22), (f1, -6), (up, -26), (H, 12), (H + 0.3, 6), (L - 0.2, 0)),
           'neck': B((0, 0), (0.32, -20), (f0, -6), (f1, 28), (c0, 18), (up, 26), (H, -46), (H + 0.22, -50), (H + 0.6, 16), (H + 1.0, 6), (L - 0.2, 0)),
           'head': B((0, 0), (f1, 10), (up, 12), (H, -16), (H + 0.6, 0), (L - 0.2, 0)),
           'hroll': B((0, 0), *trem, (up, 0), (H + 0.9, 0), (H + 0.98, 14), (H + 1.06, -14), (H + 1.14, 0)),
           'jaw': B((0, 0), (0.32, 30), (f1, 58), (c0, 20), (up, 40), (H, 66), (H + 0.3, 60), (H + 0.6, 30), (L - 0.2, 0)),
           'tailp': B((0, 0), (0.32, 16), (f1, 22), (up, 28), (H, 34), (H + 0.6, 30), (L - 0.2, 0)),   # + up: reared, the tail clear of the ground
           'tail': B((0, 0), (f1, -20), *[(c0 + k * 0.12, 22 if k % 2 else -22) for k in range(int((up - c0) / 0.12))], (H, -38), (H + 0.4, 30), (L, 0)),
           'b:chest:z': B((0, 0), *trem, (up, 0)),
           'lf_y': B((0, 0), (0.32, 30), (f0, 34), (f1, 4), (c0, 14), (up, 16), (H, 26), (H + 0.45, 24), (H + 0.6, 0)),
           'lf_z': B((0, 0), (0.32, -10), (f1, -20), (up, -12), (H, -16), (H + 0.6, -22), (L - 0.3, -22), (L - 0.05, 0)),
           'rf_y': B((0, 0), (0.32, 22), (f1, 24), (c0, 12), (up, 10), (H - 0.05, 34), (H, 58), (H + 0.22, 60), (H + 0.6, 0)),
           'rf_z': B((0, 0), (0.32, -6), (f1, 4), (c0, 14), (up, 16), (H - 0.05, -12), (H, -30), (H + 0.22, -26), (H + 0.6, -20), (L - 0.3, -20), (L - 0.05, 0)),
           'rf_x': B((0, 0), (c0, -6), (up, -8), (H, 10), (H + 0.6, 0)),
           'rf_r': B((0, 0), (c0, 30), (up, 34), (H, -30), (H + 0.6, 0)),
           'rootz': B((0, 0), (up, 6), (H, -14), (H + 0.6, -22), (L - 0.1, 0))}
    out |= ears((0.3, H + 0.8))
    out |= merge(step('lh', f1, up=6, dz=-4, dur=0.14), step('rh', up - 0.05, up=8, dz=6, dur=0.18),
                 step('lh', H + 0.55, up=10, dz=-12, dur=0.2, back=L - 0.3), step('rh', H + 0.62, up=10, dz=-12, dur=0.2, back=L - 0.25))
    return out


def thunderbomb(L, dash, turn, leap, H):
    """Ultra, Thunderbomb (MH, its supercharged finisher): a roar, then a lightning dash straight through its prey (ZinogreMoves throws it
    and lays bolts in its wake), a skid that slews it round (the game turns the body; the clip braces and bends), a deep coil, a somersault
    high into the air that turns it onto its back, and a dive-bomb back first: the ground explodes in lightning. It lies a beat with its legs
    kicking, rolls over onto its feet and shakes the sparks off."""
    trem = [(0.3 + k * 0.06, 5 if k % 2 else -5) for k in range(int((dash - 0.45) / 0.06))]
    top = (leap + H) / 2 - 0.05
    out = merge(
        {'rear': [(0, 0), (0.3, 22), (dash - 0.2, 20), (dash - 0.05, 0)],
         'crouch': [(0, 0), (0.15, 8), (0.3, -2), (dash - 0.2, -2), (dash - 0.05, 14)],
         'arch': [(0, 0), (0.15, 14), (0.3, -18), (dash - 0.2, -16), (dash - 0.05, 18)],
         'neck': [(0, 0), (0.15, 24), (0.3, -46), (dash - 0.2, -42), (dash - 0.05, 22)],
         'jaw': [(0, 0), (0.25, 66), (dash - 0.2, 60), (dash, 30)],
         'hroll': [(0, 0), *trem, (dash - 0.1, 0)],
         'tailp': [(0, 0), (0.3, 30), (dash - 0.2, 26), (dash, 0)],
         'lf_y': [(0, 0), (0.1, 0), (0.22, 18), (0.32, 0)], 'rf_y': [(0, 0), (0.16, 0), (0.28, 18), (0.38, 0)],
         'lf_z': [(0, 0), (0.32, -10), (dash - 0.1, -10), (dash, 0)], 'rf_z': [(0, 0), (0.38, -10), (dash - 0.1, -10), (dash, 0)]},
        bound_cycle(dash, turn),
        {'bend': [(turn - 0.02, 0), (turn + 0.1, 30), (turn + 0.32, 24), (leap - 0.2, 0)],
         'curl': [(turn - 0.02, 0), (turn + 0.1, 14), (leap - 0.2, 0)],
         'lean': [(turn - 0.02, 0), (turn + 0.08, -14), (turn + 0.32, -10), (leap - 0.2, 4)],
         'rootroll': [(turn - 0.02, 0), (turn + 0.1, 18), (turn + 0.3, 8), (leap - 0.2, 0)],
         'crouch': [(turn + 0.05, 10), (turn + 0.32, 6), (leap - 0.2, 18), (leap - 0.04, 17), (leap + 0.06, -6)],
         'arch': [(turn + 0.05, 10), (leap - 0.2, 24), (leap + 0.06, -26)],
         'neck': [(turn + 0.05, 10), (turn + 0.3, 20), (leap - 0.2, 30), (leap + 0.06, -36)],
         'yaw': [(turn - 0.02, 0), (turn + 0.1, 40), (turn + 0.32, 30), (leap - 0.2, 0)],
         'tail': [(turn - 0.02, 0), (turn + 0.12, -50), (turn + 0.4, -20), (leap - 0.2, 0)],
         'tailp': [(turn, 10), (leap - 0.2, 30), (leap + 0.1, -10)],
         'jaw': [(turn, 30), (leap - 0.2, 20), (leap, 50)],
         'b:chest:z': [(leap - 0.4, 0)] + [(leap - 0.38 + k * 0.05, 6 if k % 2 else -6) for k in range(6)] + [(leap - 0.06, 0)],
         **{leg + '_z': [(turn - 0.02, 0), (turn + 0.1, (-22 if leg[1] == 'f' else -6)), (turn + 0.32, (-18 if leg[1] == 'f' else -4)),
                         (leap - 0.2, 0)] for leg in ('lf', 'rf', 'lh', 'rh')}},
        {'rooty': [(leap, 0), (leap + 0.12, 50), (top, 112), (H - 0.16, 70), (H, 50), (H + 0.12, 52), (H + 0.4, 50), (H + 0.9, 26), (H + 1.1, 0)],
         'rootroll': [(leap, 0), (leap + 0.15, 40), (top, 180), (H + 0.5, 180), (H + 1.1, 360)],
         'rootpitch': [(leap, 0), (leap + 0.1, -30), (top, 20), (H, 0)],
         'crouch': [(top, -4), (H, -4), (H + 0.12, 4), (H + 1.0, 8), (H + 1.3, 12), (L - 0.2, 0)],
         'arch': [(top, -20), (H - 0.05, -28), (H + 0.1, -16), (H + 0.6, -14), (H + 1.0, 14), (L - 0.2, 0)],
         'neck': [(top, 30), (H, 36), (H + 0.5, 28), (H + 1.0, 20), (L - 0.2, 0)],
         'head': [(top, 12), (H, 18), (H + 0.5, 10), (H + 1.0, -6), (L - 0.2, 0)],
         'jaw': [(top, 40), (H, 66), (H + 0.5, 40), (H + 1.1, 20), (L - 0.2, 0)],
         'tail': [(top, 20), (H, -30), (H + 0.3, 30), (H + 1.0, -14), (H + 1.3, 0)],
         'tailp': [(top, -20), (H, -24), (H + 0.85, -26), (H + 1.15, 4), (L - 0.2, 0)],   # on its back - is off the ground
         'yaw': [(H, 20), (H + 0.4, -20), (H + 1.0, 10), (L - 0.15, 0)],
         'hroll': [(H + 1.25, 0)] + [(H + 1.3 + k * 0.07, 14 if k % 2 else -14) for k in range(6)] + [(H + 1.75, 0)],
         'b:chest:y': [(H + 1.25, 0)] + [(H + 1.3 + k * 0.07, 8 if k % 2 else -8) for k in range(6)] + [(H + 1.75, 0)]})
    for i, leg in enumerate(('lf', 'rf', 'lh', 'rh')):   # in the air and on its back: the legs kicking
        out[leg + '_y'] = out.get(leg + '_y', []) + [(leap, 0), (leap + 0.12, 22)] + [
            (H - 0.05 + k * 0.12 + i * 0.03, 26 if k % 2 else 8) for k in range(6)] + [(H + 1.1, 0)]
        out[leg + '_z'] = out.get(leg + '_z', []) + [(leap, 0), (leap + 0.12, 16 if leg[1] == 'f' else -16)] + [
            (H - 0.05 + k * 0.12 + i * 0.03, -12 if k % 2 else 10) for k in range(6)] + [(H + 1.1, 0)]
    out = {k: sorted({t: v for t, v in pts}.items()) for k, pts in out.items()}
    for k in out:
        if out[k][-1][0] < L - 0.1:
            out[k].append((L - 0.05, 0))
    out |= ears((0.1, H + 1.2))
    return out


def attacks():
    a = {}
    # ordinary (one per idea: in front, at the flanks, behind, under it, far)
    mk(a, 'hit2', 1.3, 0.55, bite(0.55, 1.3))                                   # Bite (the source's slot)
    mk(a, 'hit5', 1.8, 0.85, paw_slam(0.85, 1.8, 1, hold=0.12))                 # Paw Slam (was Claw Slash)
    mk(a, 'headbutt', 1.5, 0.6, headbutt(0.6, 1.5))
    mk(a, 'hip_check', 1.5, 0.6, hip_check(0.6, 1.5, 1))
    mk(a, 'flip_slam', 2.9, 1.65, flip_slam(2.9, 0.35, 0.95, 1.65))           # Thunder Flip
    mk(a, 'hit4', 2.0, 0.75, tail_spin(0.75, 2.0))                             # Tail Spin (was Tail Thrash)
    mk(a, 'tail_hammer', 1.9, 0.85, tail_hammer(0.85, 1.9))
    mk(a, 'back_press', 2.8, 1.0, back_press(1.0, 2.8))
    mk(a, 'hit1', 2.2, 0.95, rear_slam(0.95, 2.2))                             # Ground Smash
    mk(a, 'pounce', 2.6, 0.75, pounce(0.75, 2.6, 1.45))                        # Static Leap (LEAP at take-off)
    mk(a, 'hit3', 0.9, 0.36, charge_windup(0.36, 0.9))                         # Shoulder Charge (DASH: its run takes over at the hit)
    mk(a, 'orbs', 2.7, 0.85, orbs(0.85, 1.8, 2.7))                             # Lightning Orbs (two spins, two orbs each side)
    mk(a, 'rising_claw', 2.8, 1.5, rising_claw(1.5, 2.8))                       # Rising Claw (lightning claw lines)
    for nm, d in (('hop_l', -1), ('hop_r', 1)):
        mk(a, nm, 1.2, 0.3, hop(1.2, d))
    mk(a, 'hop_back', 1.2, 0.3, hop(1.2, 0, back=True))
    # its charge-up (ZinogreTheme's act) and its roar
    a['charge'] = br.act(N, 4.4, charge_up(4.4))
    a['roar'] = br.act(N, 2.6, roar(0.9, 2.6))
    # ultras
    mk(a, 'thunderfall', 4.0, 2.45, thunderfall(4.0, 0.3, 1.25, 2.45))
    mk(a, 'triple_slam', 3.6, 0.85, triple_slam(3.6, [0.85, 1.6, 2.5]))
    mk(a, 'thunder_storm', 4.6, 1.0, storm(4.6, 1.0, 3.2, 3.7))
    mk(a, 'zigzag', 3.9, 0.5, zigzag(3.9, 0.25, [0.5, 0.88, 1.26, 1.64], 2.2, 2.75))
    mk(a, 'thunderbomb', 5.6, 3.6, thunderbomb(5.6, 1.0, 1.9, 2.75, 3.6))
    return a


GROUPS = ['movement', 'idles', 'idles2', 'environment', 'reactions', 'hunt', 'hurt2', 'world2', 'attacks']


def _group(name):
    HITS.clear()
    return globals()[name](), dict(HITS)


def build(groups=GROUPS):
    """Every clip, the groups built in parallel (the 3D fore-leg solve is pure Python: one process took ~13 minutes)."""
    from concurrent.futures import ProcessPoolExecutor
    clips = {}
    with ProcessPoolExecutor() as ex:
        for out, hits in ex.map(_group, groups):
            clips.update(out)
            HITS.update(hits)
    if 'g_sleep' in clips:
        clips['sleep'] = clips['g_sleep']
    return {P + k: v for k, v in clips.items()}


GONE = ['run', 'walk_src', 'idle_src', 'sprint_src']   # 0.269: its gaits are g_walk/g_run/g_idle/g_sprint (beastrig.BASE_NAMES), the originals back under theirs; names this generator once wrote and no longer does (cut from the file on a run)
OLD = ['g_claw_l', 'g_claw_r', 'g_bite_low', 'g_headbutt', 'g_kick_l', 'g_kick_r', 'g_tail_l', 'g_tail_r', 'g_hip_l', 'g_hip_r', 'g_stomp',
       'g_rear_slam', 'g_spin', 'g_pounce', 'g_hop_l', 'g_hop_r', 'g_flip_slam', 'g_double_slam', 'g_tail_slam', 'g_lunge_bite',
       'g_claw_combo']   # the generic generated set (tools/gen_beast_anims.py, hunt_anims.py), replaced by its own


if __name__ == '__main__':
    only = [a for a in sys.argv[1:] if not a.startswith('--')]
    groups = [a[8:] for a in sys.argv[1:] if a.startswith('--group=')]
    clips = build(groups or GROUPS)
    if '--hits' in sys.argv:
        for k, v in sorted(HITS.items()):
            print('%-34s L=%.2f hit=%.3f' % (k, clips[k].length, v))
        sys.exit(0)
    br.check(N, clips, [P + n for n in ('walk', 'g_trot', 'g_gallop', 'run', 'g_prowl', 'g_circle_l', 'g_limp_heavy', 'g_limp_hind_r', 'g_strafe_l')
                        if P + n in clips])
    if '--check' in sys.argv:
        sys.exit(0)
    data = json.load(open(ANIM))
    for k in [k for k in data['animations'] if k[len(P):] in GONE + OLD or k[len(P):].startswith('zz_')]:
        del data['animations'][k]
    json.dump(data, open(ANIM, 'w'), separators=(',', ':'))
    if only:
        clips = {k: v for k, v in clips.items() if k[len(P):] in only}
    n = br.write(ANIM, clips, keep_names=[P + x for x in ('idle', 'walk', 'roar', 'hit1', 'hit2', 'hit3', 'hit4', 'hit5', 'sleep', 'sprint')])
    print('wrote %d clips to %s' % (n, ANIM))
