#!/usr/bin/env python3
"""Rathalos' clips, on its re-rigged MHEF model (tools/rerig.py rathalos) and the shared rig library (tools/beastrig.py;
docs/beasts/BEAST_PLAYBOOK.md; docs/beasts/RATHALOS.md).

THE BRIEF
  Body: a Flying Wyvern, the King of the Skies: two great hind legs (thigh, shin, a short metatarsus, three toes), wings that are its arms (shoulder,
  elbow, a long wing finger, a clawed wrist, a membrane in six panels), a deep chest, a long S-neck under a crowned head, a five-piece tail ending
  in a poison-spiked club. 13.5 blocks long, 25 wide with its wings open, at its drawn size (0.85).
  Character: *proud, territorial, fiery*. At rest it stands tall and surveys its ground, preens and stretches its wings, scents the air. In a fight
  it carries its wings low and wide (the source's own aggro stance), half-opens them to look bigger, smoke leaks from its jaws, it stamps and
  lashes its spiked tail.
  Weapons: its fire (fireballs, a sweeping breath, a volley), the jaws (a bite, a charging bite), the poisoned talons (a pounce, a dive), the
  tail (spins, the somersault backflip), the wings (a gale that throws, a wrist-claw rake, a slam), its mass (a hip check, a stomp).
  Tells: the head drawn back and the chest swelling before fire; the low crouch with wings cocked before the backflip; the wings raised high
  before a gale, a slam or a takeoff; it stamps before a charge.
  Signature (its ultras): Flame Backflip, Sky Dive, Inferno Breath, Crown Inferno (docs/beasts/RATHALOS.md).

THE WINGS (study of the source, 2026-11-15). The source never holds a wing still and never leaves it spread on the ground:
  calm (idle_normal, walk_normal): folded high along the back: shoulder x 63..75, z -26..-14, elbow 108..112, finger -130..-126, the shoulder
  breathing +-6 with the elbow and finger lagging (phases -90, -135, -180 deg), the trailing membrane fold (membrane7) breathing with it.
  aggro (idle_aggro, walk_aggro, charge_running, bite, tailspin): folded low and wide: shoulder x ~1, y -70..-58, z -50..-34, elbow 92..118;
  in a bite the wing half-opens for balance (elbow 78, finger -98), in the spin the shoulder swings 1..21 / -67..-42 / -59..-9.
  open (roar, Fire_ball, flight): the shoulder -5..85 x, -70..+49 y, -84..+53 z; elbow to -26; finger to 0 (spread) and the wing beat +-40.
  So: the wing rig here is a fold (calm or aggro) opened by 'wo', shoulder/elbow/finger adds, every joint lagging the one before it, and a
  breath under everything.

Signs (checked in Blockbench with zz_ clips): the model faces -Z; + yaw turns it to its right; the source's "left*" bones are its left (+X).
Wing controls (the left wing's frame; the right wing mirrors): wz + raises, wy + sweeps forward, wx + pitches the leading edge down.

  python tools/rathalos_anims.py [--check | --hits] [clip ...] [--group=<name>]
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B, ease_keys  # noqa: E402

P = ''
GEO = os.path.join(br.RES, 'geo/mhef/rathalos.geo.json')
ANIM = os.path.join(br.RES, 'animations/mhef/rathalos.animation.json')
LEGS = [br.Leg('l', ['legleft', 'kneeleft', 'ankleleft', 'feetleft'], 'l', 'hind', 'ik', 'fwd', toes=('lfttoeleft', 'rhttoeleft', 'midtoeleft')),
        br.Leg('r', ['legright', 'kneeright', 'ankleright', 'feetright'], 'r', 'hind', 'ik', 'fwd', toes=('lfttoeright', 'rhttoeright', 'midtoeleft2'))]
N = br.Beast(GEO, 0.85, LEGS, 'body', 'chest', ['Neck', 'neck2'], 'head', 'jaw', ['tail1horizontal', 'tail1b', 'tail2', 'tail2b', 'tail3'], pelvis='pelvis')
SWAP = {'l': 'r'}
BIPED = {'l': 0.0, 'r': 0.5}
WALK = 2.4
HITS = {}

# ------------------------------------------------------------------------------------------------------------------------ the wings

FOLD = {'arm': (69, -65, -20), 'eibow': (0, 110, 0), 'wingfinger': (0, -127, 0), 'wingtalon': (0, -60, 0), 'wingmembrane7': (-95, 0, 0),
        'wingmembrane2': (0, 22, 0), 'wingmembrane3': (0, 27, 0), 'wingmembrane4': (0, 22, 0), 'wingmembrane5': (0, 17, 0), 'wingmembrane6': (0, 28, 0)}
AGGRO = {'arm': (1, -64, -42), 'eibow': (0, 108, 0), 'wingfinger': (0, -122, 0), 'wingtalon': (0, -60, 0), 'wingmembrane7': (0, 0, 0),
         'wingmembrane2': (0, 18, 0), 'wingmembrane3': (0, 27, 0), 'wingmembrane4': (0, 22, 0), 'wingmembrane5': (0, 17, 0), 'wingmembrane6': (0, 28, 0)}
WSIDES = (('l', 'left', 1), ('r', 'right', -1))   # (its side, the source's bone prefix, mirror sign)
WCTL = ('wo', 'wa', 'wx', 'wy', 'wz', 'we', 'wh', 'wm')
LAG = {'arm': 0.0, 'eibow': 0.045, 'wingfinger': 0.09, 'wingtalon': 0.09, 'wingmembrane7': 0.06}


def wing_bones(open_, agg, x=0.0, y=0.0, z=0.0, e=0.0, h=0.0, m=0.0):
    """One wing's file rotations (the left wing's frame): folded (calm, or aggro by agg 0..1), opened by open_ (1: the drawn spread), then the
    shoulder turned (x, y, z: z + raises), the elbow (+ folds), the finger (+ folds) and the membrane fan (m + opens the panels)."""
    f = 1.0 - max(-0.3, min(1.15, open_))
    out = {}
    for b in FOLD:
        a, g = FOLD[b], AGGRO[b]
        out[b] = [(a[i] + (g[i] - a[i]) * agg) * f for i in range(3)]
    out['arm'] = [out['arm'][0] + x, out['arm'][1] + y, out['arm'][2] - z]
    out['eibow'][1] += e
    out['wingfinger'][1] -= h
    for i in range(2, 7):   # the fan closes (m < 0) but never opens past the drawn spread: past it the panels leave the finger and the arm
        out['wingmembrane%d' % i][1] += max(0.0, -m) * (0.5 + 0.1 * i)
    return out


def key_wings(c, t, get, breath=1.0, rate=1.0):
    """get(control, side, time) -> value. Keys both wings, every joint a beat behind the one before it, a breath under all."""
    for side, pre, sg in WSIDES:
        poses = {}
        for b in FOLD:
            lag = LAG.get(b, 0.11)
            tt = t - lag
            poses[b] = wing_bones(*(get(k, side, tt) for k in WCTL))[b]
        ph = 2 * math.pi * rate * t / 3.2
        poses['arm'][0] += 5 * breath * math.cos(ph)
        poses['arm'][2] -= 5 * breath * math.cos(ph)
        poses['eibow'][1] += 2 * breath * math.cos(ph - 0.8)
        poses['wingfinger'][1] -= 2 * breath * math.cos(ph - 1.6)
        poses['wingmembrane7'][0] -= 4 * breath * math.cos(ph - 0.8)
        for b, (rx, ry, rz) in poses.items():
            name = pre + b
            c.add(name, 'rotation', t, 0, rx)
            c.add(name, 'rotation', t, 1, ry * sg)
            c.add(name, 'rotation', t, 2, rz * sg)


def wings_act(c, t, v):
    """act's extra: wing controls 'wo wa wx wy wz we wh wm' with per-side adds ('wz_l', 'wz_r'); 'wb' scales the breath (default 1)."""
    br_ = 1.0 + v('wb', t)
    c.add('head', 'rotation', t, 0, -16 * v('wa', t))   # the aggro carriage: the neck forward, the head held up on it (the source's S)
    key_wings(c, t, lambda k, s, tt: v(k, tt) + v(k + '_' + s, tt), breath=br_)


BEATS = [{}]


def mk(a, name, L, H, beats, loop=False, aggro=True):
    """An action: aggro (wings carried low and wide) unless its beats say otherwise."""
    BEATS[0] = beats if not aggro or 'wa' in beats else dict(beats, wa=B((0, 1)))
    a[name] = br.act(N, L, BEATS[0], loop=loop, extra=wings_act)
    if H is not None:
        HITS[P + name] = H / L
    return a[name]


def mirror(beats):
    out = br.mirror(beats, SWAP)
    fixed = {}
    for k, b in out.items():
        for w in WCTL:
            if k == w + '_r':
                k = w + '_l'
                break
            if k == w + '_l':
                k = w + '_r'
                break
        if k in ('wy',):
            pass
        fixed[k] = b
    return fixed


def snap(*poses):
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


def step(leg, t, up=10, dz=-14, dur=0.24, back=0.0):
    """One step of a foot during a move: lifted, set down dz ahead (- forward), held, then home."""
    back = back or t + 0.5
    y = [(t - dur, 0), (t - dur * 0.5, up), (t, 0), (back + 0.05, 0), (back + 0.17, up * 0.6), (back + 0.32, 0)]
    z = [(t - dur, 0), (t, dz), (back, dz), (back + 0.32, 0)]
    return {leg + '_y': y, leg + '_z': z}


def beat(t0, period, n, a, b):
    """Alternating values a, b every period from t0 (n beats)."""
    return [(t0 + i * period, a if i % 2 == 0 else b) for i in range(n)]


def flaps(t0, t1, period=0.5, amp=38, base=10):
    """Wing beats: down fast (a third of the cycle), up slow. Beats for 'wz'."""
    out, t = [(t0, base)], t0
    while t + period <= t1 + 1e-6:
        out += [(t + period * 0.15, base + amp), (t + period * 0.5, base - amp), (t + period, base + amp * 0.9)]
        t += period
    return out


# ------------------------------------------------------------------------------------------------------------------------ movement

def gait_wings(kind):
    """Wings while it steps: calm folded high (they rock against the steps, the tips a beat late); aggro carried low and wide; at a run half
    out and pumping for balance."""
    def ex(c, t, p):
        if kind == 'calm':
            get = lambda k, s, tt: {'wx': 4 * math.sin(2 * math.pi * (tt / LEN[0]) + (0 if s == 'l' else math.pi)),
                                    'wz': 3 * math.sin(4 * math.pi * tt / LEN[0])}.get(k, 0.0)
        elif kind == 'run':
            get = lambda k, s, tt: {'wa': 1.0, 'wo': 0.22, 'wz': 10 + 16 * math.sin(4 * math.pi * tt / LEN[0] - 0.4), 'wy': -14,
                                    'wx': 6 * math.sin(2 * math.pi * tt / LEN[0] + (0 if s == 'l' else math.pi))}.get(k, 0.0)
        elif kind == 'prowl':
            get = lambda k, s, tt: {'wa': 1.0, 'wo': 0.12, 'wz': 12 + 3 * math.sin(2 * math.pi * tt / LEN[0]), 'wy': 6}.get(k, 0.0)
        else:   # aggro walk, trot, gallop
            get = lambda k, s, tt: {'wa': 1.0, 'wz': 5 * math.sin(4 * math.pi * tt / LEN[0] - 0.5),
                                    'wx': 5 * math.sin(2 * math.pi * tt / LEN[0] + (0 if s == 'l' else math.pi)),
                                    'wo': 0.08 if kind == 'gallop' else 0.0}.get(k, 0.0)
        key_wings(c, t, get, breath=0.4)
        if kind != 'calm':   # the aggro carriage: the head held up on a forward neck (the source: Neck 14..21, head -23)
            c.add('head', 'rotation', t, 0, -18)
            c.add('neck2', 'rotation', t, 0, -4)
    return ex


LEN = [1.0]


def g(name, L, bps, duty, lift, kind, extra2=None, **kw):
    LEN[0] = L
    w = gait_wings(kind)

    def ex(c, t, p):
        w(c, t, p)
        if extra2:
            extra2(c, t, p)
    return br.gait(N, L, bps, duty, lift, BIPED, extra=ex, **kw)


def movement():
    m = {}
    # calm: a proud, upright walk, the head carried high on the S-neck, wings folded over the back
    m['walk_normal'] = g('walk_normal', 1.9, WALK, 0.64, 11, 'calm', drop=5, bob=1.8, roll=4, head_low=-6, tail_amp=6, tail_lift=3, spine=3)
    # in a fight: lower, the wings carried low and wide, the head forward
    m['walk_aggro'] = g('walk_aggro', 1.7, WALK, 0.62, 12, 'aggro', drop=8, lean=4, bob=2.0, roll=5, head_low=3, tail_amp=6, tail_lift=6, spine=4)
    m['walk'] = m['walk_normal']
    m['g_prowl'] = g('g_prowl', 2.4, WALK * 0.6, 0.7, 8, 'prowl', drop=13, lean=5, bob=1.2, roll=3, head_low=10, tail_amp=3, tail_lift=8, spine=5)
    m['g_trot'] = g('g_trot', 1.05, WALK * 1.8, 0.52, 14, 'aggro', drop=7, lean=6, bob=2.6, roll=5, head_low=4, tail_amp=5, tail_lift=6, spine=3)
    m['g_gallop'] = g('g_gallop', 0.78, WALK * 2.9, 0.4, 17, 'gallop', drop=8, lean=8, bob=3.4, roll=4, head_low=6, tail_amp=3, tail_lift=8, spine=2)
    # its charge: a 12 b/s sprint, body flat, neck straight out, wings half out and pumping, the tail a rudder
    m['run'] = g('run', 0.62, 12.0, 0.32, 20, 'run', drop=9, lean=9, bob=4.0, roll=3, head_low=6, tail_amp=2, tail_lift=10, jaw=-8, spine=2)
    m['g_back'] = g('g_back', 2.0, WALK * 0.7, 0.66, 9, 'aggro', back=True, drop=8, lean=-3, head_low=6, tail_amp=5, tail_lift=6)
    for name, d in (('g_strafe_l', -1), ('g_strafe_r', 1)):
        def ex(c, t, p, d=d):   # side-on, eyes on its prey, the near wing lifted a little
            c.add('Neck', 'rotation', t, 1, 18 * d)
            c.add('neck2', 'rotation', t, 1, 12 * d)
            c.add('tail1horizontal', 'rotation', t, 1, -10 * d)
        m[name] = g(name, 1.6, 0.4, 0.62, 10, 'aggro', extra2=ex, drop=8, bob=1.6, roll=6, head_low=8, tail_amp=6, tail_lift=6)
    for name, d in (('g_turn_l', -1), ('g_turn_r', 1)):
        def ex(c, t, p, d=d):
            c.add('chest', 'rotation', t, 1, 10 * d)
            c.add('Neck', 'rotation', t, 1, 18 * d)
            c.add('neck2', 'rotation', t, 1, 12 * d)
            c.add('tail1horizontal', 'rotation', t, 1, -12 * d)
        m[name] = g(name, 1.4, 0.5, 0.6, 9, 'aggro', extra2=ex, drop=6, bob=1.0, roll=3, tail_amp=7)
    for name, d in (('g_circle_l', -1), ('g_circle_r', 1)):   # circling its prey: low, head turned in, wings cocked
        def ex(c, t, p, d=d):
            c.add('Neck', 'rotation', t, 1, -26 * d)
            c.add('neck2', 'rotation', t, 1, -14 * d)
            c.add('tail1horizontal', 'rotation', t, 1, 12 * d)
        m[name] = g(name, 1.7, WALK, 0.63, 10, 'prowl', extra2=ex, drop=10, bob=1.4, roll=4, head_low=12, tail_amp=6, tail_lift=6)
    m['g_wade'] = g('g_wade', 2.2, WALK * 0.7, 0.66, 18, 'calm', drop=-1, lean=-4, head_low=-10, tail_amp=6, tail_lift=14)
    return m


# ------------------------------------------------------------------------------------------------------------------------ idles

def stand_wings(c, t, **w):
    """Wings in an idle: keyword controls are functions of time or constants (wo, wa, wz, wy, wx, we, wh, wm, and per side wz_l...)."""
    def get(k, s, tt):
        val = 0.0
        for key in (k, k + '_' + s):
            f = w.get(key)
            if f is not None:
                val += f(tt) if callable(f) else f
        return val
    key_wings(c, t, get, breath=w.get('breath', 1.0), rate=w.get('rate', 1.0))
    if w.get('wa'):
        c.add('head', 'rotation', t, 0, -16)


def E(*beats):
    return lambda t: ease_keys(list(beats), t)


def idle_calm(c, t, p):
    """Proud: tall, head high, weight shifting, a slow look out over its ground, the jaw parting on a breath."""
    shift = ease_keys([(0, 0), (2, 0.5), (4, 0.5), (5.5, -0.4), (8, -0.4), (9, 0)], t)
    yaw = ease_keys([(0, 0), (1.5, 24), (3.5, 24), (5.2, -20), (7.6, -20), (9, 0)], t)
    b = br.stand(N, c, t, crouch=2, shift=shift, bend=0.3 * yaw, arch=-2)
    br.look(N, c, t, yaw, 10 + 2 * b)
    br.tail_sway(N, c, t, 4.0, rate=0.15, lift=4)
    c.add('jaw', 'rotation', t, 0, 1 + 2 * max(0, b))
    stand_wings(c, t, wz_l=lambda tt: 4 * shift, wz_r=lambda tt: -4 * shift)


def idle_look(c, t, p):
    """It surveys the sky and its ground: up, round, down, every turn led by the head."""
    yaw = ease_keys([(0, 0), (0.6, 38), (2.0, 38), (2.6, 0), (4.6, 0), (5.2, -40), (6.6, -40), (7.4, 0)], t)
    pitch = ease_keys([(0, 0), (0.6, 4), (2.2, 2), (2.8, 42), (4.4, 42), (5.2, 0), (6.6, -20), (7.4, 0)], t)
    br.stand(N, c, t, crouch=ease_keys([(0, 2), (2.4, 2), (2.8, -2), (4.6, -2), (5, 2)], t), bend=0.4 * yaw, arch=-4)
    br.look(N, c, t, yaw, pitch, roll=-yaw * 0.25)
    br.tail_sway(N, c, t, 4, lift=4)
    stand_wings(c, t, wz=E((0, 0), (2.8, 0), (3.2, 8), (4.4, 8), (5, 0)))


def idle_sniff(c, t, p):
    down = ease_keys([(0, 0), (1.2, 1), (4.8, 1), (6, 0)], t)
    br.stand(N, c, t, crouch=10 * down, lean=12 * down, arch=10 * down, bend=10 * math.sin(2 * math.pi * 0.3 * t) * down)
    sw = 16 * math.sin(2 * math.pi * 0.3 * t) * (1 if 1.4 < t < 4.6 else 0)
    br.look(N, c, t, sw, -50 * down + 3 * math.sin(2 * math.pi * 3 * t) * down)
    c.add('jaw', 'rotation', t, 0, 3 * max(0, math.sin(2 * math.pi * 3 * t)) * down)
    br.tail_sway(N, c, t, 5, rate=0.3, lift=12 * down)
    stand_wings(c, t, wz=lambda tt: 8 * down, wx=lambda tt: -6 * down)


def idle_shake(c, t, p):
    """It rouses its plumage: a shake from the head down the spine to the tail, the wings half-lifting and rattling."""
    env = lambda lag: ease_keys([(0, 0), (0.7 + lag, 0), (0.9 + lag, 1), (2.0 + lag, 1), (2.4 + lag, 0)], t)
    br.stand(N, c, t, crouch=3 + 3 * env(0))
    for k, (b, lag) in enumerate((('head', 0), ('neck2', 0.04), ('Neck', 0.08), ('chest', 0.14), ('body', 0.2), ('pelvis', 0.26),
                                  ('tail1horizontal', 0.32), ('tail1b', 0.37), ('tail2', 0.42), ('tail2b', 0.47), ('tail3', 0.52))):
        c.add(b, 'rotation', t, 2, (18 if k < 3 else 9 if k < 6 else 14) * math.sin(2 * math.pi * 4.2 * (t - lag)) * env(lag))
        c.add(b, 'rotation', t, 1, (6 if k < 6 else 12) * math.sin(2 * math.pi * 4.2 * (t - lag) + 1.2) * env(lag))
    br.look(N, c, t, 0, -4)
    c.add('jaw', 'rotation', t, 0, 10 * env(0))
    stand_wings(c, t, wo=lambda tt: 0.25 * env(0.1), wz=lambda tt: (14 + 10 * math.sin(2 * math.pi * 4.2 * (tt - 0.15))) * env(0.1))


def idle_preen(c, t, p):
    """It turns its head right round and preens its left wing, which it lifts and half-opens for it, nibbling along the arm."""
    s = ease_keys([(0, 0), (0.9, 1), (4.6, 1), (5.4, 0)], t)
    nib = math.sin(2 * math.pi * 3 * t) * ease_keys([(0, 0), (1.2, 0), (1.4, 1), (4.2, 1), (4.4, 0)], t)
    along = ease_keys([(0, 0), (1.2, 0), (2.6, 1), (3.4, 1), (4.4, 0)], t)
    br.stand(N, c, t, crouch=3, shift=0.6 * s, bend=-22 * s, arch=4 * s)
    br.look(N, c, t, -95 * s + 15 * along, 18 * s + 4 * nib, roll=-24 * s)
    c.add('jaw', 'rotation', t, 0, (10 + 8 * nib) * s)
    br.tail_sway(N, c, t, 4, lift=4)
    stand_wings(c, t, wo_l=lambda tt: 0.35 * ease_keys([(0, 0), (0.9, 1), (4.6, 1), (5.4, 0)], tt), wz_l=lambda tt: 24 * ease_keys([(0, 0), (0.9, 1), (4.6, 1), (5.4, 0)], tt),
                wy_l=lambda tt: 20 * ease_keys([(0, 0), (0.9, 1), (4.6, 1), (5.4, 0)], tt))


def idle_stretch(c, t, p):
    """The King stretches: both wings thrown open to their full span, raised, held, a long yawn, folded again with a shake."""
    s = ease_keys([(0, 0), (0.6, 0), (1.6, 1), (3.6, 1), (4.6, 0)], t)
    up = ease_keys([(0, 0), (1.4, 0), (2.2, 1), (3.2, 1), (3.8, 0)], t)
    br.stand(N, c, t, crouch=4 - 6 * up, arch=-12 * s, lean=-6 * up)
    br.look(N, c, t, 0, 18 * s + 22 * up)
    c.add('jaw', 'rotation', t, 0, 55 * ease_keys([(0, 0), (2.0, 0), (2.5, 1), (3.2, 1), (3.6, 0)], t))
    br.tail_sway(N, c, t, 6, rate=0.4, lift=14 * s)
    stand_wings(c, t, wo=E((0, 0), (0.6, 0), (1.6, 1.0), (3.6, 1.0), (4.6, 0)), wz=E((0, 0), (1.4, 10), (2.2, 34), (3.2, 34), (3.8, 0), (4.6, 0)),
                wm=E((0, 0), (1.6, 8), (3.6, 8), (4.6, 0)), wx=lambda tt: 6 * math.sin(2 * math.pi * 3 * tt) * ease_keys([(0, 0), (4.4, 0), (4.6, 1), (5.0, 0)], tt))


def idle_listen(c, t, p):
    s = ease_keys([(0, 0), (0.3, 1), (3.0, 1), (3.6, 0)], t)
    br.stand(N, c, t, crouch=-1 * s, breathe=0.3, arch=-6 * s)
    br.look(N, c, t, ease_keys([(0, 0), (0.3, 28), (1.5, 28), (1.8, -26), (3.0, -26), (3.6, 0)], t), 14 * s, roll=16 * s)
    br.tail_sway(N, c, t, 2, lift=4)
    stand_wings(c, t, wz=lambda tt: 6 * ease_keys([(0, 0), (0.3, 1), (3.0, 1), (3.6, 0)], tt), breath=0.3)


def idle_yawn(c, t, p):
    s = ease_keys([(0, 0), (0.8, 1), (2.2, 1), (2.8, 0)], t)
    br.stand(N, c, t, crouch=2, arch=-6 * s)
    br.look(N, c, t, 0, 30 * s)
    c.add('jaw', 'rotation', t, 0, 60 * s)
    c.add('head', 'rotation', t, 2, 10 * math.sin(2 * math.pi * 2.5 * t) * ease_keys([(0, 0), (2.6, 0), (2.8, 1), (3.2, 0)], t))
    br.tail_sway(N, c, t, 4, lift=6 * s)
    stand_wings(c, t, wo=lambda tt: 0.15 * ease_keys([(0, 0), (0.8, 1), (2.2, 1), (2.8, 0)], tt), wz=lambda tt: 10 * ease_keys([(0, 0), (0.8, 1), (2.2, 1), (2.8, 0)], tt))


def idle_breathe(c, t, p):
    """Fight: crouched and heaving, smoke-throated: the jaw opens on every exhale, the chest pumps, the head low and weaving."""
    b = br.stand(N, c, t, crouch=10, breathe=2.4, rate=2.2, lean=6, arch=8)
    br.look(N, c, t, 8 * math.sin(2 * math.pi * 0.35 * t), 2 + 4 * b)
    c.add('jaw', 'rotation', t, 0, 10 + 16 * max(0, -b))
    br.tail_sway(N, c, t, 4, rate=0.5, lift=10)
    stand_wings(c, t, wa=1.0, breath=2.0, rate=2.2, wz=lambda tt: 4 + 4 * math.sin(2 * math.pi * 2.2 * tt / 3.2))


def idle_paw(c, t, p):
    """Fight: it stamps, twice, the right foot driven down and dragged back (the tell of its charge), head low, wings cocked."""
    lift = ease_keys([(0, 0), (0.4, 0), (0.6, 1), (0.85, 1), (0.95, 0), (1.5, 0), (1.7, 1), (1.95, 1), (2.05, 0)], t)
    drag = ease_keys([(0, 0), (0.6, -10), (0.95, -10), (1.3, 10), (1.7, -10), (2.05, -10), (2.4, 10), (2.9, 0)], t)
    br.stand(N, c, t, crouch=9, shift=-0.7 * lift, lean=7, arch=10, feet={'r': (16 * lift, drag)})
    br.look(N, c, t, 6 * lift, -22, roll=-5 * lift)
    c.add('jaw', 'rotation', t, 0, 12 + 10 * lift)
    br.tail_sway(N, c, t, 5, rate=0.5, lift=12)
    stand_wings(c, t, wa=1.0, wz=lambda tt: 6 + 8 * ease_keys([(0, 0), (0.95, 0), (1.0, 1), (1.2, 0), (2.05, 0), (2.1, 1), (2.3, 0)], tt))


def idle_lash(c, t, p):
    """Fight: the spiked tail lashes in big travelling waves, the spine answering, wings flexing with each lash."""
    br.stand(N, c, t, crouch=8, breathe=1.5, rate=1.6, bend=-10 * math.sin(2 * math.pi * 0.8 * t), arch=6)
    for i, b in enumerate(N.tail):
        c.add(b, 'rotation', t, 1, 9 * (1 + 0.4 * i) * math.sin(2 * math.pi * 0.8 * t - i * 0.55))
        c.add(b, 'rotation', t, 0, 10 if i == 0 else 3)
    br.look(N, c, t, 6 * math.sin(2 * math.pi * 0.8 * t), -12)
    c.add('jaw', 'rotation', t, 0, 6)
    stand_wings(c, t, wa=1.0, wz_l=lambda tt: 6 + 6 * math.sin(2 * math.pi * 0.8 * tt), wz_r=lambda tt: 6 - 6 * math.sin(2 * math.pi * 0.8 * tt))


def idle_display(c, t, p):
    """Fight: the threat display: it rears a little, throws its wings half open and high to double its size, hisses, holds, folds them low."""
    s = ease_keys([(0, 0), (0.5, 1), (2.6, 1), (3.3, 0)], t)
    br.stand(N, c, t, crouch=6 - 6 * s, arch=-10 * s, lean=-8 * s)
    br.look(N, c, t, 10 * math.sin(2 * math.pi * 0.5 * t) * s, -10 + 16 * s)
    c.add('jaw', 'rotation', t, 0, 40 * ease_keys([(0, 0), (0.6, 0), (0.8, 1), (2.4, 1), (2.7, 0)], t) + 4 * math.sin(2 * math.pi * 9 * t) * s)
    br.tail_sway(N, c, t, 6, rate=0.6, lift=18 * s)
    stand_wings(c, t, wa=1.0, wo=E((0, 0), (0.5, 0.9), (2.6, 0.9), (3.3, 0)), wz=E((0, 0), (0.5, 26), (2.6, 26), (3.3, 0)), wy=E((0, 0), (0.5, 14), (2.6, 14), (3.3, 0)),
                wm=E((0, 0), (0.5, 6), (2.6, 6), (3.3, 0)))


def idle_hiss(c, t, p):
    """Fight: the head thrust low and forward, swaying like a snake's, jaws wide, a rattling hiss, the wings flicking."""
    br.stand(N, c, t, crouch=12, lean=10, arch=4, breathe=1.6, rate=1.8)
    br.look(N, c, t, 22 * math.sin(2 * math.pi * 0.45 * t), -24 + 6 * math.sin(2 * math.pi * 0.9 * t), roll=-10 * math.sin(2 * math.pi * 0.45 * t))
    c.add('jaw', 'rotation', t, 0, 36 + 5 * math.sin(2 * math.pi * 11 * t))
    br.tail_sway(N, c, t, 5, rate=0.45, lift=14)
    stand_wings(c, t, wa=1.0, wz=lambda tt: 8 + 6 * max(0, math.sin(2 * math.pi * 0.9 * tt)))


def idle_coil(c, t, p):
    """Fight: the tail club raised high over its back like a scorpion's, quivering, the spine coiled, the head turned back on its prey."""
    s = ease_keys([(0, 0), (0.6, 1), (3.0, 1), (3.6, 0)], t)
    br.stand(N, c, t, crouch=9, arch=10 * s, bend=8 * s)
    for i, b in enumerate(N.tail):
        c.add(b, 'rotation', t, 0, (12 + 6 * i) * s)
        c.add(b, 'rotation', t, 1, 3 * math.sin(2 * math.pi * 7 * t + i) * s)
    br.look(N, c, t, -10 * s, -12)
    c.add('jaw', 'rotation', t, 0, 14 * s)
    stand_wings(c, t, wa=1.0, wz=lambda tt: 10 * ease_keys([(0, 0), (0.6, 1), (3.0, 1), (3.6, 0)], tt))


def idles():
    return {'idle_normal': br.idle(N, 9.0, idle_calm), 'g_idle_look': br.idle(N, 7.4, idle_look), 'g_idle_sniff': br.idle(N, 6.0, idle_sniff),
            'g_idle_shake': br.idle(N, 3.2, idle_shake), 'g_idle_rain': br.idle(N, 3.2, idle_shake), 'g_idle_preen': br.idle(N, 5.6, idle_preen),
            'g_idle_stretch': br.idle(N, 5.0, idle_stretch), 'g_idle_listen': br.idle(N, 3.8, idle_listen), 'g_idle_yawn': br.idle(N, 3.4, idle_yawn),
            'idle_aggro': br.idle(N, 3.2, idle_breathe), 'g_idle_breathe': br.idle(N, 3.2, idle_breathe), 'g_idle_paw': br.idle(N, 3.0, idle_paw),
            'g_idle_lash': br.idle(N, 3.2, idle_lash), 'g_idle_sway': br.idle(N, 3.4, idle_display), 'g_idle_hiss': br.idle(N, 4.4, idle_hiss),
            'g_idle_coil': br.idle(N, 3.6, idle_coil)}


# ------------------------------------------------------------------------------------------------------------------------ the world, reactions, the Hunt

SIDE = dict(rootroll=82, rootx=-30, rooty=-14)


def environment():
    e = {}
    # falling: wings thrown open and beating to catch the air, legs reaching down, tail up
    e['g_fall'] = mk(e, 'g_fall', 1.0, None, {'crouch': B((0, -3)), 'lean': B((0, -10), (0.5, -14), (1, -10)), 'l_y': B((0, 8)), 'r_y': B((0, 8)),
                                              'tailp': B((0, 20), (0.5, 26), (1, 20)), 'neck': B((0, -14)), 'jaw': B((0, 18)),
                                              'wo': B((0, 0.9)), 'wz': B(*flaps(0, 1.0, 0.5, 30, 6)), 'wm': B((0, 6))}, loop=True)
    e['g_land'] = mk(e, 'g_land', 1.0, None, {'crouch': B((0, 0), (0.08, 20), (0.35, 8), (0.9, 0)), 'lean': B((0, 0), (0.08, 10), (0.9, 0)),
                                              'arch': B((0, 0), (0.08, 16), (0.4, 4), (0.9, 0)), 'neck': B((0, 0), (0.08, 24), (0.3, -10), (0.9, 0)),
                                              'tailp': B((0, 0), (0.08, -16), (0.3, 12), (0.9, 0)),
                                              'wo': B((0, 0.6), (0.08, 0.7), (0.5, 0.1), (0.9, 0)), 'wz': B((0, 20), (0.08, -20), (0.4, 8), (0.9, 0))})
    return e


def flinch(side, L=0.9):
    lat, fwd = {'front': (0, 1), 'left': (1, 0), 'right': (-1, 0), 'rear': (0, -1)}[side]
    out = {'bend': B((0, 0), (0.1, -24 * lat), (0.3, -16 * lat), (L - 0.1, 0)), 'curl': B((0, 0), (0.1, -12 * lat), (L - 0.1, 0)),
           'arch': B((0, 0), (0.1, 16 * max(fwd, 0) - 12 * max(-fwd, 0)), (L - 0.1, 0)),
           'hipz': B((0, 0), (0.12, 6 * fwd), (L - 0.1, 0)), 'lean': B((0, 0), (0.1, -12 * fwd), (L - 0.1, 0)),
           'roll': B((0, 0), (0.1, -14 * lat), (L - 0.1, 0)), 'twist': B((0, 0), (0.12, 12 * lat), (L - 0.1, 0)),
           'neck': B((0, 0), (0.08, -30 * max(fwd, 0) + 12 * max(-fwd, 0)), (L - 0.1, 0)), 'yaw': B((0, 0), (0.1, 30 * lat), (L - 0.1, 0)),
           'jaw': B((0, 0), (0.06, 40), (L - 0.1, 0)), 'crouch': B((0, 0), (0.12, 8), (L - 0.1, 0)),
           'tail': B((0, 0), (0.12, -22 * lat + (16 if side == 'rear' else 0)), (L, 0)), 'tailp': B((0, 0), (0.12, 14), (L - 0.1, 0)),
           'wo': B((0, 0), (0.1, 0.35), (L - 0.1, 0)), 'wz': B((0, 0), (0.1, 26), (0.35, 6), (L - 0.1, 0))}
    near = 'l' if lat > 0 else 'r' if lat < 0 else None
    if near:   # the struck side's wing jerks up and out, guarding
        out['wo_' + near] = B((0, 0), (0.08, 0.3), (L - 0.1, 0))
        out['wz_' + near] = B((0, 0), (0.08, 22), (L - 0.1, 0))
    return out


def reactions():
    r = {}
    for s in ('front', 'left', 'right', 'rear'):
        mk(r, 'g_flinch_' + s, 0.9, None, flinch(s))
    r['g_flinch'] = r['g_flinch_front']
    mk(r, 'g_head_toss', 1.1, None, {'neck': B((0, 0), (0.1, -40), (0.4, -12), (1.0, 0)), 'hroll': B((0, 0), (0.4, 0), (0.5, 18), (0.6, -18), (0.7, 12), (0.8, 0)),
                                     'jaw': B((0, 0), (0.1, 50), (1.0, 0)), 'lean': B((0, 0), (0.1, -10), (1.0, 0)), 'crouch': B((0, 0), (0.15, 6), (1.0, 0)),
                                     'wo': B((0, 0), (0.12, 0.3), (0.9, 0)), 'wz': B((0, 0), (0.12, 24), (0.9, 0))})
    mk(r, 'g_break_reel', 2.2, None, {'lean': B((0, 0), (0.15, -18), (0.7, -8), (1.1, 12), (2.0, 0)), 'neck': B((0, 0), (0.15, -40), (1.1, 34), (2.0, 0)),
                                      'jaw': B((0, 0), (0.12, 66), (0.8, 40), (1.0, 10), (2.0, 0)), 'hipz': B((0, 0), (0.4, 10), (2.0, 0)),
                                      'arch': B((0, 0), (0.15, -16), (1.1, 18), (2.0, 0)), 'rear': B((0, 0), (0.15, 16), (0.7, 6), (1.1, 0)),
                                      'tail': B((0, 0), (0.3, 20), (0.6, -20), (0.9, 12), (1.2, 0)), 'tailp': B((0, 0), (0.2, 24), (2.0, 0)),
                                      'hroll': B((0, 0), (1.2, 0), (1.32, 18), (1.44, -18), (1.56, 0)),
                                      'wo': B((0, 0), (0.15, 0.85), (0.8, 0.6), (1.4, 0.1), (2.1, 0)), 'wz': B((0, 0), *flaps(0.15, 1.1, 0.45, 30, 14), (1.6, 0))})
    sway = [(0.15 + k * 0.32, (14 if k % 2 == 0 else -14)) for k in range(7)]
    mk(r, 'g_stagger', 2.6, None, {'roll': B((0, 0), *sway, (2.45, 0)), 'shift': B((0, 0), *[(t, v / 14 * 0.8) for t, v in sway], (2.45, 0)),
                                   'neck': B((0, 0), (0.2, 32), (2.3, 26), (2.5, 0)), 'jaw': B((0, 0), (0.2, 26), (2.4, 0)),
                                   'yaw': B((0, 0), *[(t + 0.1, -v) for t, v in sway], (2.5, 0)), 'crouch': B((0, 0), (0.2, 9), (2.4, 0)),
                                   'bend': B((0, 0), *[(t + 0.05, v * 0.8) for t, v in sway], (2.5, 0)),
                                   'tail': B((0, 0), *[(t + 0.2, v) for t, v in sway], (2.6, 0)),
                                   'wo': B((0, 0), (0.2, 0.3), (2.3, 0.3), (2.6, 0)),
                                   'wz_l': B((0, 0), *[(t, 14 + v) for t, v in sway], (2.5, 0)), 'wz_r': B((0, 0), *[(t, 14 - v) for t, v in sway], (2.5, 0))})
    fall = 0.6
    sr, sx, sy = SIDE['rootroll'], SIDE['rootx'], SIDE['rooty']
    mk(r, 'g_knockdown', 1.5, None, {'crouch': B((0, 0), (0.25, 8), (fall, 4)),
                                     'rootroll': B((0, 0), (0.25, 10), (fall, sr + 6), (fall + 0.15, sr - 3), (fall + 0.3, sr)),
                                     'rootx': B((0, 0), (fall, sx)), 'rooty': B((0, 0), (fall, sy)),
                                     'neck': B((0, 0), (0.2, -24), (fall, 10), (fall + 0.12, -16), (fall + 0.3, 6)), 'jaw': B((0, 0), (0.2, 56), (fall + 0.1, 22)),
                                     'tail': B((0, 0), (fall, -22), (fall + 0.2, 10), (1.5, 4)), 'l_j0': B((0, 0), (fall, -35)), 'r_j0': B((0, 0), (fall, -50)),
                                     'wo_l': B((0, 0), (0.2, 0.5), (fall, 0.95)), 'wz_l': B((0, 0), (fall, -10)),
                                     'wo_r': B((0, 0), (0.2, 0.6), (fall, 0.45)), 'wz_r': B((0, 0), (0.2, 30), (fall, 40), (fall + 0.2, 20))})
    kick = lambda ph, L: [(i * L / 6, (-55 if (i + ph) % 2 == 0 else -15)) for i in range(7)]
    flail = lambda ph, L: [(i * L / 6, (45 if (i + ph) % 2 == 0 else 10)) for i in range(7)]
    mk(r, 'g_down_struggle', 2.4, None, {'crouch': B((0, 4)), 'rootroll': B((0, sr)), 'rootx': B((0, sx)),
                                         'rooty': B((0, sy), (0.6, sy + 2), (1.2, sy), (1.8, sy + 2), (2.4, sy)),
                                         'neck': B((0, 4), (0.7, -22), (1.2, 2), (1.9, -12), (2.4, 4)), 'jaw': B((0, 22), (0.7, 50), (1.2, 18), (2.4, 22)),
                                         'tail': B((0, 4), (0.6, 24), (1.2, -10), (1.8, 20), (2.4, 4)),
                                         'l_j0': B(*kick(0, 2.4)), 'r_j0': B(*kick(1, 2.4)),
                                         'wo_l': B((0, 0.95)), 'wz_l': B((0, -10), (0.6, -2), (1.2, -10), (1.8, -2), (2.4, -10)),
                                         'wo_r': B((0, 0.5)), 'wz_r': B(*flail(0, 2.4))}, loop=True)
    up = 1.2
    mk(r, 'g_get_up', 2.2, None, {'rootroll': B((0, sr), (0.4, sr + 4), (up, 0)), 'rootx': B((0, sx), (up, 0)),
                                  'rooty': B((0, sy), (up * 0.6, sy + 10), (up, 0)), 'crouch': B((0, 4), (up, 14), (up + 0.3, 3), (2.0, 0)),
                                  'neck': B((0, 4), (0.4, -26), (up, 22), (up + 0.25, -8), (2.0, 0)),
                                  'hroll': B((0, 0), (up + 0.2, 0), (up + 0.32, 16), (up + 0.44, -16), (up + 0.56, 0)), 'tail': B((0, 4), (up, -12), (2.2, 0)),
                                  'wo_l': B((0, 0.95), (0.5, 1.0), (up, 0.5), (2.0, 0)), 'wz_l': B((0, -10), (0.5, -24), (up, 20), (1.6, 6), (2.0, 0)),
                                  'wo_r': B((0, 0.5), (up, 0.4), (2.0, 0)), 'wz_r': B((0, 30), (up, 20), (2.0, 0))})
    df = 1.4
    mk(r, 'death', 3.6, None, {'crouch': B((0, 0), (0.6, 4), (df, 10)),
                               'rear': B((0, 0), (0.35, 22), (0.8, 14), (df - 0.3, 0)),
                               'neck': B((0, 0), (0.35, -46), (0.8, -30), (df, 18), (df + 0.15, -8), (df + 0.35, 12), (3.6, 18)),
                               'jaw': B((0, 0), (0.35, 66), (0.9, 40), (df, 20), (2.9, 28), (3.1, 12), (3.6, 18)), 'lean': B((0, 0), (0.3, -12), (df, 12)),
                               'rootroll': B((0, 0), (df - 0.3, 14), (df, sr + 6), (df + 0.15, sr - 3), (df + 0.3, sr)),
                               'rootx': B((0, 0), (df - 0.3, -8), (df, sx)), 'rooty': B((0, 0), (df, sy)),
                               'tail': B((0, 0), (df, -18), (df + 0.25, 8), (3.6, 4)), 'chest': B((0, 0), (2.6, 0), (2.9, -6), (3.2, 1), (3.6, 0)),
                               'l_j0': B((0, 0), (df, -35)), 'r_j0': B((0, 0), (df + 0.1, -45)),
                               'wo': B((0, 0), (0.35, 0.9), (0.9, 0.7)), 'wz': B((0, 0), (0.35, 40), (0.6, 10), (0.9, 30), (df, 0)),
                               'wo_l': B((0, 0), (df, 0.25), (df + 0.3, 0.3)), 'wz_l': B((0, 0), (df, -10)),
                               'wo_r': B((0, 0), (df, -0.3), (df + 0.4, -0.35)), 'wz_r': B((0, 0), (df, 30), (df + 0.4, 18), (2.4, 22), (3.6, 18))})
    r['g_death'] = r['death']
    return r


def roar(H, L, rear=1.0):
    """Its roar: it gathers low, then rears up on its legs, throws its wings open and high, flings its head back and bellows, the head shaking."""
    end = H + (L - H) * 0.62
    trem = [(H + k * 0.06, (6 if k % 2 == 0 else -6)) for k in range(int((end - H) / 0.06))]
    return {'crouch': B((0, 0), (H - 0.6, 12), (H - 0.1, -2 * rear), (end, -2 * rear), (L - 0.3, 0)),
            'rear': B((0, 0), (H - 0.6, 0), (H - 0.1, 30 * rear), (end, 26 * rear), (L - 0.3, 0)),
            'arch': B((0, 0), (H - 0.6, 16), (H - 0.1, -22), (end, -18), (L - 0.3, 0)),
            'neck': B((0, 0), (H - 0.6, 40), (H - 0.1, -60 * rear), (end, -54 * rear), (L - 0.3, 0)),
            'head': B((0, 0), (H - 0.6, 10), (H - 0.1, -16 * rear), (end, -14 * rear), (end + 0.3, 8), (L - 0.2, 0)),
            'jaw': B((0, 0), (H - 0.6, 6), (H - 0.05, 66), (end, 60), (end + 0.25, 8), (L - 0.2, 0)), 'hroll': B((0, 0), *trem, (end + 0.05, 0)),
            'tailp': B((0, 0), (H - 0.6, -6), (H, 32), (end, 28), (L - 0.3, 0)),
            'tail': B((0, 0), *[(H + k * 0.4, (16 if k % 2 == 0 else -16)) for k in range(int((end - H) / 0.4))], (end + 0.2, 0)),
            'wo': B((0, 0), (H - 0.6, 0.1), (H - 0.1, 1.0), (end, 1.0), (L - 0.35, 0)),
            'wz': B((0, 0), (H - 0.6, -6), (H - 0.1, 40), (H + 0.15, 30), (end - 0.2, 34), (end, 30), (L - 0.35, 0)),
            'wy': B((0, 0), (H - 0.1, 14), (end, 14), (L - 0.35, 0)), 'wm': B((0, 0), (H - 0.1, 8), (end, 8), (L - 0.35, 0)),
            'wx': B((0, 0), *[(H + k * 0.12, (4 if k % 2 == 0 else -4)) for k in range(int((end - H) / 0.12))], (end + 0.1, 0)),
            'l_y': B((0, 0), (H - 0.6, 0), (H - 0.4, 14), (H - 0.2, 0)), 'l_z': B((0, 0), (H - 0.4, -6), (H - 0.2, -14), (L - 0.3, 0))}


def hunt():
    h = {}
    for leg, nm in (('l', 'g_limp_hind_l'), ('r', 'g_limp_hind_r')):
        LEN[0] = 2.0
        h[nm] = br.gait(N, 2.0, WALK * 0.8, 0.64, 8, BIPED, limp=leg, drop=8, head_low=10, roll=7, bob=1.6, tail_amp=5, tail_lift=2,
                        extra=lambda c, t, p, leg=leg: key_wings(c, t, lambda k, s, tt: {'wa': 1.0, 'wo': 0.15 if s == leg else 0.0,
                                                                                    'wz': (18 if s == leg else 4) * (0.6 + 0.4 * math.sin(2 * math.pi * tt / 2.0))}.get(k, 0.0)))
    LEN[0] = 1.1
    h['g_limp_run'] = br.gait(N, 1.1, WALK * 1.6, 0.52, 12, BIPED, limp='r', drop=8, lean=8, head_low=10, roll=7, bob=2.6, tail_amp=4, tail_lift=4,
                              extra=lambda c, t, p: key_wings(c, t, lambda k, s, tt: {'wa': 1.0, 'wo': 0.25, 'wz': 14 + 18 * math.sin(4 * math.pi * tt / 1.1)}.get(k, 0.0)))
    LEN[0] = 2.6
    h['g_limp_heavy'] = br.gait(N, 2.6, WALK * 0.6, 0.66, 7, BIPED, limp='r', drop=10, head_low=18, roll=8, bob=1.8, tail_amp=2, tail_lift=-8,
                                extra=lambda c, t, p: key_wings(c, t, lambda k, s, tt: {'wa': 1.0, 'wo': 0.3, 'wz': -10}.get(k, 0.0), breath=0.5))
    # a broken wing dragged on the ground (grounded flier)
    LEN[0] = 2.2
    h['g_drag_wing'] = br.gait(N, 2.2, WALK * 0.7, 0.65, 9, BIPED, drop=8, head_low=12, roll=5, bob=1.6, tail_amp=5,
                               extra=lambda c, t, p: key_wings(c, t, lambda k, s, tt: ({'wo': 0.75, 'wz': -22 + 3 * math.sin(2 * math.pi * tt / 2.2), 'wx': 10} if s == 'l'
                                                                                       else {'wa': 1.0}).get(k, 0.0), breath=0.5))

    def bleed(c, t, p):
        b = br.stand(N, c, t, crouch=10, shift=-0.7, breathe=2.4, rate=1.8, arch=10, bend=-8)
        br.look(N, c, t, 6 * math.sin(2 * math.pi * 0.2 * t), -26 + 3 * b)
        c.add('jaw', 'rotation', t, 0, 14 + 8 * max(0, -b))
        br.tail_sway(N, c, t, 1.5, rate=0.12, lift=-6)
        stand_wings(c, t, wa=1.0, wo=0.2, wz=-12, breath=2.0, rate=1.8)
    h['g_bleed_idle'] = br.idle(N, 4.0, bleed)

    def exhausted(c, t, p):   # spent: head hanging, panting, wings sagging to the ground, the tail dragged
        b = br.stand(N, c, t, crouch=14, breathe=3.0, rate=2.6, lean=8, arch=-10)
        br.look(N, c, t, 4 * math.sin(2 * math.pi * 0.15 * t), -40 + 4 * b)
        c.add('jaw', 'rotation', t, 0, 28 + 10 * max(0, -b))
        br.tail_sway(N, c, t, 1.0, rate=0.1, lift=-14)
        stand_wings(c, t, wa=1.0, wo=0.35, wz=-26, wx=8, breath=2.5, rate=2.6)
    h['g_exhausted'] = br.idle(N, 4.4, exhausted)
    mk(h, 'g_flee_start', 1.6, None, {'neck': B((0, 0), (0.3, -28), (0.8, -20), (1.1, 18)), 'jaw': B((0, 0), (0.3, 56), (0.9, 30), (1.1, 6)),
                                      'yaw': B((0, 0), (1.0, 0), (1.5, 36)), 'twist': B((0, 0), (1.0, 0), (1.5, 22)), 'tail': B((0, 0), (1.0, 0), (1.6, -24)),
                                      'crouch': B((0, 0), (0.9, 8), (1.5, 3)), 'bend': B((0, 0), (1.0, 0), (1.5, 20)),
                                      'wo': B((0, 0), (0.3, 0.5), (0.9, 0.3), (1.6, 0.15)), 'wz': B((0, 0), (0.3, 28), (1.6, 10))})
    pose0 = sleep_pose()
    h['g_sleep'] = sleep_clip()
    mk(h, 'g_rest_down', 2.6, None, {k: B((0, 0), (0.7, v * 0.3), (2.3, v), (2.6, v)) for k, v in pose0.items()}, aggro=False)
    mk(h, 'g_wake', 1.8, None, {k: B((0, v), (0.3, v), (1.5, 0), (1.8, 0)) for k, v in pose0.items()} | {
        'hroll': B((0, 0), (1.1, 0), (1.22, 16), (1.34, -16), (1.46, 0)), 'wb': B((0, 0))}, aggro=False)
    mk(h, 'g_alert', 1.6, None, {'neck': B((0, 0), (0.2, -26), (1.2, -20), (1.5, 0)), 'yaw': B((0, 0), (0.2, 28), (1.2, 24), (1.5, 0)),
                                 'crouch': B((0, 0), (0.2, 6), (1.3, 6), (1.5, 0)), 'arch': B((0, 0), (0.2, 12), (1.3, 12), (1.5, 0)),
                                 'tailp': B((0, 0), (0.3, 14), (1.4, 0)),
                                 'wo': B((0, 0), (0.15, 0.45), (1.2, 0.35), (1.5, 0)), 'wz': B((0, 0), (0.15, 30), (1.2, 22), (1.5, 0))})
    mk(h, 'g_enrage_roar', 3.2, None, roar(1.2, 3.2))
    mk(h, 'g_last_stand', 3.2, None, roar(1.2, 3.2, rear=1.5))
    return h


def sleep_pose():
    """Lying down like a great bird on its nest: the legs folded under it, the belly on the ground, the neck curled round to lay its head on its
    flank, the wings folded over its back, the tail curled round."""
    return {'crouch': 34, 'lean': 4, 'neck': 34, 'yaw': -60, 'bend': -18, 'curl': -6, 'tail': 50, 'tailp': -10, 'jaw': 1, 'rooty': -6,
            'l_z': -6, 'r_z': -4, 'wz': -6, 'wx': 4}


def sleep_clip():
    L = 12.0
    pose = sleep_pose()
    beats = {k: B((0, v), (L, v)) for k, v in pose.items()}
    beats['b:chest:x'] = B(*[(i * L / 6, 2.0 if i % 2 else -1.0) for i in range(7)])
    beats['b:body:x'] = B(*[(i * L / 6 + 0.3, 1.2 if i % 2 else -0.6) for i in range(7)])
    beats['b:tail2b:y'] = B((0, 0), (3, 14), (6, 0), (9, 14), (L, 0))
    beats['jaw'] = B((0, 1), (7.0, 1), (7.3, 8), (7.6, 1), (L, 1))
    beats['yaw'] = B((0, -60), (5.0, -60), (5.6, -50), (6.4, -60), (L, -60))
    beats['wz_l'] = B((0, 0), (8.0, 0), (8.2, 10), (8.5, 0), (L, 0))   # a wing twitches in its dream
    beats['wb'] = B((0, -0.6))
    c = {}
    mk(c, 'g_sleep', L, None, beats, loop=True, aggro=False)
    return c['g_sleep']


def hurt2():
    h = {}
    mk(h, 'g_break_head', 2.0, None, {   # the crown cracks: the head wrenched up, then shaken hard, wings thrown open
        'neck': B((0, 0), (0.1, -46), (0.5, 24), (0.8, -12), (1.8, 0)),
        'hroll': B((0, 0), *[(0.5 + i * 0.08, 22 if i % 2 else -22) for i in range(10)], (1.4, 0)),
        'jaw': B((0, 0), (0.1, 70), (1.0, 20), (1.8, 0)), 'crouch': B((0, 0), (0.2, 10), (1.8, 0)), 'lean': B((0, 0), (0.1, -12), (0.6, 12), (1.8, 0)),
        'arch': B((0, 0), (0.1, -16), (0.6, 16), (1.8, 0)), 'wo': B((0, 0), (0.1, 0.7), (1.2, 0.3), (1.9, 0)), 'wz': B((0, 0), (0.1, 40), (0.6, 10), (1.9, 0))})
    for side, o in (('left', 'l'), ('right', 'r')):
        op = 'r' if o == 'l' else 'l'
        lat = 1 if o == 'l' else -1
        mk(h, 'g_break_%s_wing' % side, 2.6, None, {   # the wing tears: it is thrown out, crumples and hangs, the body twisting after it
            'wo_' + o: B((0, 0), (0.08, 1.0), (0.5, 0.9), (1.2, 0.7), (2.6, 0.6)), 'wz_' + o: B((0, 0), (0.08, 36), (0.4, -10), (0.7, 4), (1.2, -26), (2.6, -20)),
            'wx_' + o: B((0, 0), (0.4, 18), (2.6, 12)), 'we_' + o: B((0, 0), (0.5, -20), (1.2, -10)),
            'wo_' + op: B((0, 0), (0.1, 0.4), (1.6, 0.2), (2.6, 0)), 'wz_' + op: B((0, 0), (0.1, 30), (2.6, 0)),
            'bend': B((0, 0), (0.1, -30 * lat), (0.8, -20 * lat), (2.4, 0)), 'roll': B((0, 0), (0.1, -18 * lat), (1.0, -10 * lat), (2.4, 0)),
            'neck': B((0, 0), (0.1, -40), (0.8, 10), (2.4, 0)), 'yaw': B((0, 0), (0.1, 50 * lat), (1.4, 40 * lat), (2.4, 0)),
            'jaw': B((0, 0), (0.1, 66), (1.6, 20), (2.4, 0)), 'crouch': B((0, 0), (0.2, 12), (2.4, 0)), 'shift': B((0, 0), (0.3, 0.8 * lat), (2.4, 0)),
            o + '_y': B((0, 0), (0.25, 10), (0.45, 0)), o + '_z': B((0, 0), (0.45, 10), (2.4, 0))})
    mk(h, 'g_break_tail_tip', 2.8, None, {   # the spiked club cut off: it spins after the stump, snapping, then a furious roar with its wings up
        'rootyaw': B((0, 0), (0.2, 0), (0.9, 200), (1.5, 360), (2.6, 360)),
        'yaw': B((0, 0), (0.2, 60), (1.4, 60), (1.8, 0)), 'bend': B((0, 0), (0.2, 26), (1.4, 26), (1.8, 0)),
        'neck': B((0, 0), (0.2, 22), (1.4, 22), (1.8, -40), (2.5, -36), (2.8, 0)),
        'jaw': B((0, 0), (0.4, 56), (0.6, 0), (0.9, 56), (1.1, 0), (1.8, 66), (2.5, 60), (2.8, 0)), 'tail': B((0, 0), (0.2, -44), (1.4, -44), (2.0, 0)),
        'crouch': B((0, 0), (0.2, 9), (1.5, 9), (2.6, 0)), 'rear': B((0, 0), (1.5, 0), (1.8, 20), (2.5, 18), (2.8, 0)),
        'wo': B((0, 0), (0.2, 0.35), (1.5, 0.35), (1.8, 0.9), (2.5, 0.9), (2.8, 0)), 'wz': B((0, 0), (0.2, 18), (1.5, 18), (1.8, 38), (2.5, 34), (2.8, 0)),
        'l_y': B((0, 0), *beat(0.3, 0.3, 4, 10, 0), (1.6, 0)), 'r_y': B((0, 0), *beat(0.45, 0.3, 4, 10, 0), (1.7, 0))})
    mk(h, 'g_trip', 2.6, None, {   # its charge ends in a tumble (MH: it trips and skids on its chest), then it scrambles up, wings flailing
        'lean': B((0, 0), (0.2, 14), (0.5, 26), (1.6, 22), (2.3, 0)), 'crouch': B((0, 0), (0.25, 22), (1.6, 22), (2.2, 0)),
        'rootz': B((0, 0), (0.7, -30), (1.6, -26), (2.4, 0)), 'rootroll': B((0, 0), (0.4, 0), (0.6, 24), (1.4, 18), (2.0, 0)),
        'neck': B((0, 0), (0.3, -36), (0.6, 26), (1.6, 20), (2.2, 0)), 'jaw': B((0, 0), (0.3, 56), (1.6, 20), (2.2, 0)),
        'tailp': B((0, 0), (0.3, 44), (1.0, 22), (2.2, 0)), 'l_y': B((0, 0), (0.3, 16), (1.5, 4), (1.7, 10), (1.9, 0)), 'r_y': B((0, 0), (0.4, 10), (1.7, 0), (1.9, 10), (2.1, 0)),
        'wo': B((0, 0), (0.3, 0.8), (1.4, 0.6), (2.3, 0)), 'wz_l': B((0, 0), (0.4, 30), (0.6, -20), (1.4, -14), (1.8, 30), (2.3, 0)),
        'wz_r': B((0, 0), (0.4, 40), (0.7, 20), (1.4, 26), (1.8, 34), (2.3, 0))})
    return h


def world2():
    e = {}
    e['g_shake_water'] = br.idle(N, 3.2, idle_shake)
    mk(e, 'g_startle', 1.5, None, {   # a hop up and aside on a wingbeat, landing low with its wings flared, hissing
        'rooty': B((0, 0), (0.05, 0), (0.25, 24), (0.48, 0)), 'rootx': B((0, 0), (0.05, 0), (0.48, -24), (1.4, 0)),
        'rootyaw': B((0, 0), (0.48, 34), (1.4, 0)), 'crouch': B((0, 0), (0.05, -4), (0.48, 14), (1.2, 10), (1.5, 0)),
        'jaw': B((0, 0), (0.48, 56), (1.2, 40), (1.5, 0)), 'tailp': B((0, 0), (0.3, 30), (1.2, 26), (1.5, 0)), 'neck': B((0, 0), (0.48, -14), (1.5, 0)),
        'arch': B((0, 0), (0.1, -12), (0.48, 22), (1.2, 18), (1.5, 0)), 'bend': B((0, 0), (0.48, -20), (1.2, -16), (1.5, 0)),
        'wo': B((0, 0), (0.08, 0.9), (0.48, 0.7), (1.2, 0.6), (1.5, 0)), 'wz': B((0, 0), (0.08, 40), (0.25, -26), (0.48, 24), (1.2, 22), (1.5, 0))})
    mk(e, 'g_sonic_reel', 2.4, None, {   # a blast: it cringes, head down and shaking, wings clutched round it
        'crouch': B((0, 0), (0.12, 14), (1.9, 12), (2.3, 0)), 'neck': B((0, 0), (0.12, 26), (1.9, 22), (2.2, -18), (2.4, 0)),
        'hroll': B((0, 0), *[(0.2 + i * 0.09, 20 if i % 2 else -20) for i in range(18)], (1.9, 0)),
        'jaw': B((0, 0), (0.1, 44), (0.5, 20), (2.0, 10), (2.2, 56), (2.4, 0)), 'arch': B((0, 0), (0.12, 24), (1.9, 20), (2.3, 0)),
        'wo': B((0, 0), (0.12, 0.45), (1.9, 0.4), (2.3, 0)), 'wy': B((0, 0), (0.12, 40), (1.9, 36), (2.3, 0)), 'wz': B((0, 0), (0.12, -8), (2.3, 0))})
    up = [(0, 0), (0.6, 1), (2.8, 1), (3.4, 0)]
    mk(e, 'g_turf_threat', 3.4, None, {   # a rival: side-on, wings spread high to double its size, a long roar-hiss, the tail raised
        'crouch': B(*[(t, 4 * v) for t, v in up]), 'arch': B(*[(t, -10 * v) for t, v in up]), 'rear': B(*[(t, 12 * v) for t, v in up]),
        'yaw': B((0, 0), (0.5, 34), (2.8, 34), (3.3, 0)), 'neck': B(*[(t, -10 * v) for t, v in up]), 'bend': B(*[(t, -12 * v) for t, v in up]),
        'jaw': B((0, 0), (0.8, 0), (1.0, 50), (2.6, 50), (3.0, 0)), 'tailp': B(*[(t, 30 * v) for t, v in up]),
        'wo': B(*[(t, 0.9 * v) for t, v in up]), 'wz': B(*[(t, 34 * v) for t, v in up]), 'wy': B(*[(t, 14 * v) for t, v in up]), 'wm': B(*[(t, 8 * v) for t, v in up])})
    mk(e, 'g_victory', 4.0, None, roar(1.2, 4.0, rear=1.3) | {'yaw': B((0, 0), (0.8, 30), (1.4, 0))})
    mk(e, 'g_eat', 4.4, None, {   # it tears at a kill: a foot pinning it, head down, wrenching back, chewing, wings mantled over it
        'crouch': B((0, 0), (0.6, 12), (4.0, 12), (4.4, 0)), 'lean': B((0, 0), (0.6, 14), (4.0, 14), (4.4, 0)),
        'neck': B((0, 0), (0.6, 40), *sum([[(1.0 + i * 0.9, 44), (1.35 + i * 0.9, 12), (1.6 + i * 0.9, 40)] for i in range(3)], []), (4.4, 0)),
        'hroll': B((0, 0), *sum([[(1.35 + i * 0.9, 18 if i % 2 else -18), (1.55 + i * 0.9, 0)] for i in range(3)], [])),
        'jaw': B((0, 0), *[(0.7 + i * 0.12, 34 if i % 2 else 4) for i in range(30)], (4.4, 0)),
        'r_z': B((0, 0), (0.6, -16), (4.0, -16), (4.4, 0)), 'r_y': B((0, 0), (0.4, 10), (0.6, 0)),
        'tail': B((0, 0), (1.0, 14), (2.5, -14), (4.0, 10), (4.4, 0)), 'hipz': B((0, 0), *sum([[(1.35 + i * 0.9, 7), (1.6 + i * 0.9, 0)] for i in range(3)], [])),
        'wo': B((0, 0), (0.6, 0.45), (4.0, 0.45), (4.4, 0)), 'wy': B((0, 0), (0.6, 30), (4.0, 30), (4.4, 0)), 'wz': B((0, 0), (0.6, 4), (4.4, 0))}, aggro=False)
    mk(e, 'g_drink', 4.0, None, {
        'crouch': B((0, 0), (0.6, 14), (3.4, 14), (4.0, 0)), 'lean': B((0, 0), (0.6, 14), (3.4, 14), (4.0, 0)),
        'neck': B((0, 0), (0.6, 50), *[(0.8 + i * 0.14, 56 if i % 2 else 46) for i in range(12)], (2.6, 50), (2.9, 0), (3.2, 50), (3.4, 50), (4.0, 0)),
        'jaw': B((0, 0), *[(0.8 + i * 0.14, 14 if i % 2 else 2) for i in range(12)], (4.0, 0)), 'yaw': B((0, 0), (2.6, 0), (2.9, 30), (3.2, 0))}, aggro=False)
    mk(e, 'g_hot_hop', 1.6, None, {   # it is fire-proof, but lava is not ground: a hop up on a wingbeat, aside
        'rooty': B((0, 0), (0.1, 0), (0.3, 16), (0.55, 0)), 'rootx': B((0, 0), (0.55, 16), (1.5, 0)), 'crouch': B((0, 0), (0.1, 10), (0.6, 10), (1.4, 0)),
        'jaw': B((0, 0), (0.3, 40), (1.0, 10), (1.6, 0)), 'tailp': B((0, 0), (0.3, 30), (1.4, 0)),
        'wo': B((0, 0), (0.1, 0.7), (0.6, 0.2), (1.4, 0)), 'wz': B((0, 0), (0.1, 36), (0.3, -20), (0.6, 10), (1.4, 0))})
    return e


# ------------------------------------------------------------------------------------------------------------------------ attacks
# Every move uses the whole model (the source's floor: rear-ups to 75 degrees, the head thrown 100, the root lunging, full turns, wings beating
# through +-40 and opening to full span): a wind-up that is held, then snapped; the spine coiling away and uncoiling into the blow; the neck
# leading; the wings answering every shift of weight a beat late (they balance it); the tail countering; the feet stepping, pushing, landing.

def bite(H, L):
    """Bite: the head cocked back and up to its right, the wings lifting off its flanks, then a lunging snap across to the left, the left foot
    stepping in, the wings flung out for balance, a shake of the head after."""
    out = {'yaw': B((0, 0), (H - 0.35, 30), (H - 0.02, -18), (H + 0.2, -10), (L - 0.15, 0)),
           'bend': B((0, 0), (H - 0.35, 18), (H, -14), (L - 0.15, 0)), 'curl': B((0, 0), (H - 0.35, 8), (H, -8), (L - 0.15, 0)),
           'arch': B((0, 0), (H - 0.35, 14), (H, -12), (H + 0.3, -4), (L - 0.2, 0)),
           'neck': B((0, 0), (H - 0.35, -44), (H, 34), (H + 0.25, 22), (L - 0.15, 0)), 'head': B((0, 0), (H - 0.35, -10), (H, 8), (L - 0.15, 0)),
           'hroll': B((0, 0), (H - 0.35, -18), (H, 14), (H + 0.35, -14), (H + 0.45, 14), (H + 0.55, 0)),
           'jaw': B((0, 0), (H - 0.35, 30), (H - 0.06, 70), (H + 0.03, 2), (H + 0.25, 14), (L - 0.15, 0)),
           'hipz': B((0, 0), (H - 0.35, 10), (H, -14), (L - 0.2, 0)), 'lean': B((0, 0), (H - 0.35, -10), (H, 12), (L - 0.2, 0)),
           'crouch': B((0, 0), (H - 0.35, 12), (H, 6), (L - 0.2, 0)), 'twist': B((0, 0), (H - 0.35, 12), (H, -12), (L - 0.2, 0)),
           'tail': B((0, 0), (H - 0.3, -26), (H + 0.1, 30), (L, 0)), 'tailp': B((0, 0), (H - 0.3, 12), (H + 0.1, -6), (L - 0.15, 0)),
           'rootz': B((0, 0), (H - 0.3, 6), (H, -26), (H + 0.2, -24), (L - 0.1, 0)),
           'wo': B((0, 0), (H - 0.35, 0.15), (H, 0.4), (H + 0.3, 0.3), (L - 0.15, 0)), 'wz': B((0, 0), (H - 0.35, 16), (H, -6), (H + 0.25, 10), (L - 0.1, 0)),
           'wy_l': B((0, 0), (H, -16), (L - 0.1, 0)), 'wy_r': B((0, 0), (H, 12), (L - 0.1, 0))}
    out |= step('l', H, up=16, dz=-26, dur=0.26, back=L - 0.45)
    return out


def bite_rush(L, bites):
    """Charging Bite (MH): three running snaps, left, right, left, driving forward a step each, the wings flapping half-open, a skid to finish."""
    out = {}
    yaw, neck, jaw, twist, tail, rz, wz = [(0, 0)], [(0, 0)], [(0, 0)], [(0, 0)], [(0, 0)], [(0, 0)], [(0, 0)]
    for i, h in enumerate(bites):
        s = 1 if i % 2 == 0 else -1
        yaw += [(h - 0.22, 24 * s), (h, -14 * s)]
        neck += [(h - 0.22, -36), (h, 30)]
        jaw += [(h - 0.22, 20), (h - 0.05, 70), (h + 0.03, 0)]
        twist += [(h - 0.22, 10 * s), (h, -12 * s)]
        tail += [(h - 0.2, -24 * s), (h + 0.1, 26 * s)]
        rz += [(h - 0.22, 8), (h, -26)]
        wz += [(h - 0.22, 30), (h - 0.05, -22)]
        out = merge(out, step('l' if i % 2 == 0 else 'r', h - 0.02, up=18, dz=-24, dur=0.24, back=h + 0.24))
    last = bites[-1]
    out |= {'yaw': B(*yaw, (L - 0.2, 0)), 'neck': B(*neck, (last + 0.3, 16), (L - 0.15, 0)), 'jaw': B(*jaw, (L - 0.15, 0)), 'twist': B(*twist, (L - 0.2, 0)),
            'tail': B(*tail, (L, 0)), 'rootz': B(*rz, (last + 0.35, -10), (L - 0.1, 0)),
            'lean': B((0, 0), (bites[0] - 0.3, 6), (bites[0], 14), (last, 14), (last + 0.35, -6), (L - 0.15, 0)),
            'crouch': B((0, 0), (bites[0] - 0.3, 12), (last, 8), (last + 0.35, 14), (L - 0.15, 0)),
            'arch': B((0, 0), (bites[0] - 0.3, 12), (last, -8), (last + 0.35, 10), (L - 0.15, 0)),
            'wo': B((0, 0), (bites[0] - 0.3, 0.35), (last, 0.45), (last + 0.35, 0.7), (L - 0.1, 0)), 'wz': B(*wz, (last + 0.35, 30), (L - 0.1, 0)),
            'wy': B((0, 0), (last + 0.35, 20), (L - 0.1, 0)), 'tailp': B((0, 0), (bites[0], 12), (last + 0.35, 24), (L - 0.15, 0))}
    return out


def tail_spin(H, L, d=1, turns=1.0):
    """Tail Spin: it crouches and coils the other way (wings pulled in), then whirls a full turn on its feet, the tail flung flat and wide,
    the wings thrown out like a skater's arms to drive it, the head dragged round last; it plants and folds."""
    s0, s1 = H - 0.45, H + 0.55
    spin = 360 * turns * d
    out = {'rootyaw': B((0, 0), (s0 - 0.25, -16 * d), (s0, -20 * d), (H, spin * 0.5), (s1, spin), (L, spin)),
           'crouch': B((0, 0), (s0, 16), (H, 10), (s1, 14), (L - 0.15, 0)), 'lean': B((0, 0), (s0, 10), (H, 4), (L - 0.15, 0)),
           'bend': B((0, 0), (s0, 24 * d), (H, -18 * d), (s1, -10 * d), (L - 0.15, 0)), 'curl': B((0, 0), (s0, 10 * d), (H, -12 * d), (L - 0.15, 0)),
           'yaw': B((0, 0), (s0, 30 * d), (H, -30 * d), (s1, -16 * d), (L - 0.15, 0)), 'neck': B((0, 0), (s0, 14), (H, -10), (L - 0.15, 0)),
           'tail': B((0, 0), (s0, 40 * d), (H - 0.1, -50 * d), (H + 0.2, -56 * d), (s1, -20 * d), (L, 0)),
           'tailp': B((0, 0), (s0, 10), (H, -10), (s1, 4), (L - 0.15, 0)), 'jaw': B((0, 0), (s0, 20), (H, 36), (L - 0.15, 0)),
           'wo': B((0, 0), (s0, 0.05), (H - 0.15, 0.7), (H + 0.2, 0.75), (s1, 0.2), (L - 0.15, 0)),
           'wz': B((0, 0), (s0, 18), (H - 0.15, 6), (H + 0.2, 12), (s1, 26), (L - 0.15, 0)), 'wy': B((0, 0), (H, -20), (s1, 0)),
           'l_y': B((0, 0), *beat(s0 + 0.05, 0.16, 6, 8, 0), (s1 + 0.1, 0)), 'r_y': B((0, 0), *beat(s0 + 0.13, 0.16, 6, 8, 0), (s1 + 0.2, 0))}
    return out


def wing_rake(H, L):
    """Wing Rake: it steps across and throws its left wing open and forward, the wrist claws raking a wide arc through the space in front of it,
    the body twisting into the sweep and the right wing pulled back; it recovers with a shrug."""
    o, op = 'l', 'r'
    out = {'wo_' + o: B((0, 0), (H - 0.4, 0.3), (H - 0.12, 0.75), (H + 0.15, 0.7), (L - 0.2, 0)),
           'wz_' + o: B((0, 0), (H - 0.4, 34), (H - 0.12, 26), (H, -14), (H + 0.2, -20), (L - 0.2, 0)),
           'wy_' + o: B((0, 0), (H - 0.4, -30), (H - 0.12, -24), (H, 30), (H + 0.2, 46), (L - 0.2, 0)),
           'wx_' + o: B((0, 0), (H - 0.12, -10), (H, 18), (L - 0.2, 0)), 'we_' + o: B((0, 0), (H - 0.4, 20), (H, -20), (L - 0.2, 0)),
           'wo_' + op: B((0, 0), (H - 0.4, 0.1), (H, 0.3), (L - 0.2, 0)), 'wy_' + op: B((0, 0), (H, -24), (L - 0.2, 0)), 'wz_' + op: B((0, 0), (H, 18), (L - 0.2, 0)),
           'twist': B((0, 0), (H - 0.4, 20), (H, -26), (H + 0.25, -30), (L - 0.15, 0)), 'bend': B((0, 0), (H - 0.4, 14), (H, -20), (L - 0.15, 0)),
           'roll': B((0, 0), (H - 0.4, -10), (H, 14), (L - 0.15, 0)), 'yaw': B((0, 0), (H - 0.4, 24), (H, -26), (L - 0.15, 0)),
           'neck': B((0, 0), (H - 0.4, -14), (H, 14), (L - 0.15, 0)), 'jaw': B((0, 0), (H - 0.3, 34), (H, 50), (H + 0.3, 10), (L - 0.15, 0)),
           'crouch': B((0, 0), (H - 0.4, 12), (H, 8), (L - 0.15, 0)), 'shift': B((0, 0), (H - 0.4, 0.6), (H, -0.7), (L - 0.15, 0)),
           'tail': B((0, 0), (H - 0.35, -30), (H + 0.15, 30), (L, 0)), 'rootz': B((0, 0), (H, -14), (L - 0.1, 0))}
    out |= merge(step('l', H - 0.05, up=16, dz=-22, dur=0.24, back=L - 0.4), step('r', H + 0.2, up=12, dz=10, dur=0.2, back=L - 0.3))
    return out


def hip_check(H, L, d=1):
    """Hip Check: it leans away, then slams its whole flank and hip sideways into whoever is beside it, a hop on the far foot, the near wing
    jammed out and down, the tail following through."""
    near, far = ('r', 'l') if d > 0 else ('l', 'r')
    return {'rootx': B((0, 0), (H - 0.35, 8 * d), (H, -26 * d), (H + 0.3, -22 * d), (L - 0.1, 0)),
            'roll': B((0, 0), (H - 0.35, 12 * d), (H, -22 * d), (H + 0.3, -14 * d), (L - 0.15, 0)),
            'bend': B((0, 0), (H - 0.35, -20 * d), (H, 22 * d), (L - 0.15, 0)), 'twist': B((0, 0), (H - 0.35, -10 * d), (H, 14 * d), (L - 0.15, 0)),
            'crouch': B((0, 0), (H - 0.35, 14), (H, 4), (H + 0.25, 12), (L - 0.15, 0)), 'shift': B((0, 0), (H - 0.35, -0.8 * d), (H, 0.9 * d), (L - 0.15, 0)),
            'yaw': B((0, 0), (H - 0.35, -24 * d), (H, 30 * d), (L - 0.15, 0)), 'neck': B((0, 0), (H - 0.35, -30), (H, 22), (H + 0.3, 4), (L - 0.15, 0)),
            'jaw': B((0, 0), (H - 0.1, 40), (H + 0.3, 6), (L - 0.15, 0)),
            'tail': B((0, 0), (H - 0.3, -34 * d), (H + 0.1, 36 * d), (L, 0)), 'tailp': B((0, 0), (H, 10), (L - 0.15, 0)),
            'wo_' + near: B((0, 0), (H - 0.35, 0.1), (H, 0.45), (L - 0.2, 0)), 'wz_' + near: B((0, 0), (H - 0.35, 24), (H, -14), (L - 0.2, 0)),
            'wo_' + far: B((0, 0), (H, 0.35), (L - 0.2, 0)), 'wz_' + far: B((0, 0), (H, 34), (L - 0.2, 0)),
            far + '_y': B((0, 0), (H - 0.15, 0), (H - 0.05, 16), (H + 0.12, 0)), far + '_z': B((0, 0), (H + 0.12, 0)),
            near + '_y': B((0, 0), (H - 0.3, 12), (H - 0.1, 0))}


def tail_whip(H, L, d=1):
    """Tail Lash: it looks back over its shoulder at whoever is behind it, cocks its hips, and lashes the spiked tail across behind it in a wide,
    whipping arc (the wave runs out to the club), the wings counter-balancing."""
    return {'yaw': B((0, 0), (H - 0.45, 70 * d), (H, 60 * d), (L - 0.15, 0)), 'bend': B((0, 0), (H - 0.45, 30 * d), (H, -26 * d), (L - 0.15, 0)),
            'curl': B((0, 0), (H - 0.45, 10 * d), (H, -14 * d), (L - 0.15, 0)),
            'tail': B((0, 0), (H - 0.45, 50 * d), (H - 0.1, 0), (H + 0.12, -60 * d), (H + 0.4, -40 * d), (L, 0)),
            'tailp': B((0, 0), (H - 0.45, 20), (H, -4), (L - 0.15, 0)), 'twist': B((0, 0), (H - 0.45, 14 * d), (H, -18 * d), (L - 0.15, 0)),
            'rootyaw': B((0, 0), (H - 0.45, 12 * d), (H + 0.1, -34 * d), (L - 0.05, 0)), 'crouch': B((0, 0), (H - 0.45, 12), (H, 6), (L - 0.15, 0)),
            'neck': B((0, 0), (H - 0.45, -10), (H, 6), (L - 0.15, 0)), 'jaw': B((0, 0), (H - 0.4, 30), (L - 0.15, 0)),
            'wo': B((0, 0), (H - 0.45, 0.1), (H, 0.45), (L - 0.2, 0)), 'wz': B((0, 0), (H, 26), (L - 0.2, 0)),
            'wy_l': B((0, 0), (H - 0.45, 20 * d), (H, -20 * d), (L - 0.2, 0)), 'wy_r': B((0, 0), (H - 0.45, -20 * d), (H, 20 * d), (L - 0.2, 0)),
            'l_y': B((0, 0), (H - 0.2, 10), (H, 0)), 'r_y': B((0, 0), (H - 0.1, 10), (H + 0.1, 0))}


def stomp(H, L):
    """Stomp: it rises on its left leg, lifts the right high, talons spread, glares down between its feet and drives it down on whoever is there,
    the wings jerking up with the blow; a grinding twist of the foot."""
    return {'r_y': B((0, 0), (H - 0.5, 34), (H - 0.12, 38), (H, 0), (L - 0.2, 0)), 'r_z': B((0, 0), (H - 0.5, -14), (H, -8), (H + 0.35, -8), (L - 0.15, 0)),
            'r_r': B((0, 0), (H - 0.5, -24), (H, 0)), 'shift': B((0, 0), (H - 0.5, -0.9), (H, 0.6), (L - 0.15, 0)),
            'crouch': B((0, 0), (H - 0.5, -4), (H, 14), (H + 0.3, 10), (L - 0.15, 0)), 'lean': B((0, 0), (H - 0.5, 12), (H, 18), (L - 0.15, 0)),
            'neck': B((0, 0), (H - 0.5, 50), (H, 56), (L - 0.15, 0)), 'arch': B((0, 0), (H - 0.5, -10), (H, 16), (L - 0.15, 0)),
            'jaw': B((0, 0), (H - 0.3, 20), (H, 50), (H + 0.3, 10), (L - 0.15, 0)), 'roll': B((0, 0), (H - 0.5, -8), (H, 6), (L - 0.15, 0)),
            'tailp': B((0, 0), (H - 0.5, -6), (H, 26), (L - 0.15, 0)), 'tail': B((0, 0), (H - 0.5, 14), (H + 0.2, -14), (L, 0)),
            'wo': B((0, 0), (H - 0.5, 0.3), (H, 0.5), (H + 0.3, 0.3), (L - 0.2, 0)), 'wz': B((0, 0), (H - 0.5, 14), (H - 0.05, 0), (H + 0.08, 36), (H + 0.3, 20), (L - 0.2, 0)),
            'b:feetright:y': B((0, 0), (H + 0.05, 0), (H + 0.2, 14), (H + 0.35, -10), (H + 0.5, 0))}


def wing_slam(H, L):
    """Wing Slam (for whoever is under or around it): it rears high with both wings thrown open and up, holds at the top, then crashes its
    chest and both wings down onto the ground round it (the wrists strike), the shock running through it."""
    top = H - 0.35
    return {'rear': B((0, 0), (H - 0.85, 4), (top, 46), (H - 0.08, 40), (H, -6), (H + 0.3, -2), (L - 0.15, 0)),
            'crouch': B((0, 0), (H - 0.85, 16), (top, -6), (H, 18), (H + 0.4, 14), (L - 0.15, 0)),
            'arch': B((0, 0), (H - 0.85, 12), (top, -22), (H, 22), (L - 0.15, 0)),
            'neck': B((0, 0), (H - 0.85, 20), (top, -50), (H, 50), (H + 0.3, 30), (L - 0.15, 0)), 'head': B((0, 0), (top, -16), (H, 16), (L - 0.15, 0)),
            'jaw': B((0, 0), (top, 56), (H, 24), (H + 0.1, 60), (H + 0.6, 10), (L - 0.15, 0)),
            'wo': B((0, 0), (H - 0.85, 0.2), (top, 1.0), (H - 0.08, 1.0), (H, 0.85), (H + 0.4, 0.8), (L - 0.2, 0)),
            'wz': B((0, 0), (H - 0.85, 10), (top, 52), (H - 0.1, 48), (H, -40), (H + 0.15, -34), (H + 0.5, -26), (L - 0.2, 0)),
            'wy': B((0, 0), (top, -10), (H, 26), (L - 0.2, 0)), 'wx': B((0, 0), (H, 20), (L - 0.2, 0)), 'wm': B((0, 0), (top, 8), (H, 8), (L - 0.2, 0)),
            'tailp': B((0, 0), (top, -16), (H, 30), (L - 0.15, 0)), 'tail': B((0, 0), (H, 16), (H + 0.3, -12), (L, 0)),
            'l_y': B((0, 0), (H - 0.1, 0), (H, 6), (H + 0.12, 0)), 'r_y': B((0, 0), (H - 0.05, 0), (H + 0.05, 6), (H + 0.17, 0))}


def fireball(H, L, recoil=True):
    """Fireball: it hops its feet apart and rears, the head drawn right back, the chest swelling and the wings opening to brace, then the head
    is thrown forward and down as the fireball is spat (the source's own range: the head thrown ~100), the recoil rocking it back a step."""
    out = {'rear': B((0, 0), (H - 0.65, 6), (H - 0.18, 34), (H, 10), (H + 0.25, 14), (L - 0.15, 0)),
           'crouch': B((0, 0), (H - 0.65, 14), (H - 0.18, 0), (H, 12), (L - 0.15, 0)),
           'arch': B((0, 0), (H - 0.65, 10), (H - 0.18, -24), (H, 18), (L - 0.15, 0)),
           'neck': B((0, 0), (H - 0.65, 10), (H - 0.18, -70), (H - 0.02, 50), (H + 0.2, 40), (L - 0.15, 0)),
           'head': B((0, 0), (H - 0.18, -24), (H, 22), (L - 0.15, 0)),
           'jaw': B((0, 0), (H - 0.65, 6), (H - 0.18, 40), (H - 0.05, 70), (H + 0.2, 50), (H + 0.5, 10), (L - 0.15, 0)),
           'hipz': B((0, 0), (H - 0.18, 6), (H, -8), (H + 0.2, 12), (L - 0.15, 0)),
           'wo': B((0, 0), (H - 0.65, 0.2), (H - 0.18, 0.95), (H, 0.9), (H + 0.4, 0.6), (L - 0.2, 0)),
           'wz': B((0, 0), (H - 0.65, 14), (H - 0.18, 40), (H, -10), (H + 0.2, 6), (L - 0.2, 0)), 'wy': B((0, 0), (H - 0.18, 24), (H, -6), (L - 0.2, 0)),
           'wm': B((0, 0), (H - 0.18, 8), (L - 0.2, 0)),
           'tailp': B((0, 0), (H - 0.18, -10), (H, 24), (L - 0.15, 0)), 'tail': B((0, 0), (H, 10), (H + 0.3, -10), (L, 0))}
    out |= merge(step('l', H - 0.55, up=10, dz=6, dur=0.2, back=L - 0.45), step('r', H - 0.5, up=10, dz=-6, dur=0.2, back=L - 0.4))
    if recoil:
        out['rootz'] = B((0, 0), (H, 0), (H + 0.25, 14), (L - 0.1, 0))
    return out


def breath(H, L, sweep=1.0, long=False):
    """Fire Breath (Inferno Breath with long): it rears and fills its chest (wings wide, head back), then drops its head to the ground and
    sweeps its open, flaming jaws from its right to its left across the ground in front, the body turning with it, wings braced open."""
    dur = 1.6 if long else 0.9
    e = H + dur
    out = {'rear': B((0, 0), (H - 0.6, 30), (H - 0.1, 24), (H, 6), (e, 4), (L - 0.15, 0)),
           'arch': B((0, 0), (H - 0.6, -20), (H, 12), (e, 10), (L - 0.15, 0)),
           'neck': B((0, 0), (H - 0.6, -60), (H, 64), (e, 60), (e + 0.3, 20), (L - 0.15, 0)),
           'yaw': B((0, 0), (H - 0.6, 10), (H, 44 * sweep), (e, -44 * sweep), (e + 0.3, -30 * sweep), (L - 0.15, 0)),
           'twist': B((0, 0), (H, 16 * sweep), (e, -16 * sweep), (L - 0.15, 0)), 'bend': B((0, 0), (H, 16 * sweep), (e, -16 * sweep), (L - 0.15, 0)),
           'jaw': B((0, 0), (H - 0.6, 30), (H - 0.1, 50), (H, 66), (e, 62), (e + 0.3, 10), (L - 0.15, 0)),
           'hroll': B((0, 0), *[(H + i * 0.07, 4 if i % 2 else -4) for i in range(int(dur / 0.07))], (e + 0.05, 0)),
           'crouch': B((0, 0), (H - 0.6, -2), (H, 14), (e, 14), (L - 0.15, 0)), 'lean': B((0, 0), (H - 0.6, -10), (H, 14), (e, 14), (L - 0.15, 0)),
           'wo': B((0, 0), (H - 0.6, 1.0), (H, 0.8), (e, 0.8), (L - 0.2, 0)), 'wz': B((0, 0), (H - 0.6, 40), (H, 8), (e, 6), (L - 0.2, 0)),
           'wy': B((0, 0), (H - 0.6, 10), (H, 20), (e, 20), (L - 0.2, 0)), 'wm': B((0, 0), (H - 0.6, 8), (e, 8), (L - 0.2, 0)),
           'tail': B((0, 0), (H, -30 * sweep), (e, 30 * sweep), (L, 0)), 'tailp': B((0, 0), (H - 0.6, -10), (H, 20), (L - 0.15, 0))}
    out |= merge(step('r', H + dur * 0.3, up=10, dz=8, dur=0.25, back=e + 0.3), step('l', H + dur * 0.7, up=10, dz=-8, dur=0.25, back=e + 0.4))
    return out


def gale(H, L):
    """Wing Gale: it rears and lifts both wings high and forward, cupping the air, then beats them down and back in one huge stroke: the gust
    (the source's takeoff wingbeat); the stroke lifts it off its feet for a moment."""
    return {'wo': B((0, 0), (H - 0.6, 1.0), (H, 1.0), (H + 0.4, 0.7), (L - 0.2, 0)),
            'wz': B((0, 0), (H - 0.6, 56), (H - 0.1, 60), (H + 0.08, -36), (H + 0.3, -30), (H + 0.7, 20), (L - 0.2, 0)),
            'wy': B((0, 0), (H - 0.6, 30), (H - 0.1, 34), (H + 0.1, -24), (H + 0.5, -10), (L - 0.2, 0)),
            'wx': B((0, 0), (H - 0.6, -16), (H, 20), (H + 0.4, 0)), 'wm': B((0, 0), (H - 0.6, 10), (H + 0.4, 10), (L - 0.2, 0)),
            'rear': B((0, 0), (H - 0.6, 26), (H, 18), (H + 0.4, 10), (L - 0.15, 0)), 'rooty': B((0, 0), (H, 0), (H + 0.12, 12), (H + 0.45, 0)),
            'crouch': B((0, 0), (H - 0.6, -2), (H, 10), (H + 0.45, 12), (L - 0.15, 0)), 'arch': B((0, 0), (H - 0.6, -18), (H, 14), (L - 0.15, 0)),
            'neck': B((0, 0), (H - 0.6, -40), (H, 20), (L - 0.15, 0)), 'jaw': B((0, 0), (H - 0.6, 40), (H, 60), (H + 0.5, 10), (L - 0.15, 0)),
            'tailp': B((0, 0), (H - 0.6, -10), (H, 26), (L - 0.15, 0)), 'tail': B((0, 0), (H, 12), (H + 0.4, -12), (L, 0))}


def backstep_fireball(H, L):
    """Backstep Fireball (MH): a wingbeat carries it back and up a few blocks, it hangs there an instant and spits a fireball down at its prey."""
    up = H - 0.25
    return {'rootz': B((0, 0), (0.25, 0), (up, 12), (H + 0.5, 6), (L - 0.3, 0)), 'rooty': B((0, 0), (0.25, 0), (up, 34), (H + 0.15, 30), (H + 0.5, 0), (L - 0.3, 0)),
            'wo': B((0, 0), (0.15, 1.0), (H + 0.5, 0.9), (L - 0.2, 0)),
            'wz': B((0, 0), (0.15, 50), *flaps(0.3, H + 0.2, 0.42, 42, 8), (H + 0.5, -20), (H + 0.65, 10), (L - 0.2, 0)),
            'wy': B((0, 0), (0.15, 26), (up, 10), (L - 0.2, 0)),
            'crouch': B((0, 0), (0.18, 16), (0.3, -4), (H + 0.5, 18), (H + 0.8, 8), (L - 0.15, 0)), 'lean': B((0, 0), (0.3, -14), (H, -6), (L - 0.15, 0)),
            'neck': B((0, 0), (0.3, -20), (H - 0.18, -46), (H, 46), (H + 0.3, 30), (L - 0.15, 0)),
            'jaw': B((0, 0), (H - 0.2, 40), (H - 0.03, 70), (H + 0.3, 20), (L - 0.15, 0)), 'arch': B((0, 0), (H - 0.18, -18), (H, 16), (L - 0.15, 0)),
            'tailp': B((0, 0), (0.3, -20), (H, 20), (H + 0.5, 10), (L - 0.15, 0)),
            'l_y': B((0, 0), (0.3, 0), (up, 12), (H + 0.45, 0)), 'r_y': B((0, 0), (0.3, 0), (up, 14), (H + 0.45, 0)),
            'l_r': B((0, 0), (up, -20), (H + 0.45, 0)), 'r_r': B((0, 0), (up, -20), (H + 0.45, 0))}


def pounce(H, L, land):
    """Talon Pounce: a crouch with wings cocked, a beat of both wings that launches it forward and up, talons thrown forward and spread, it
    rakes down onto its prey (poison) and lands heavily, wings mantling."""
    out = {'crouch': B((0, 0), (H - 0.5, 20), (H - 0.3, -4), (land, 22), (land + 0.3, 10), (L - 0.15, 0)),
           'rooty': B((0, 0), (H - 0.3, 0), (H - 0.05, 30), (land - 0.15, 16), (land, 0)), 'rootz': B((0, 0), (H - 0.3, 6), (H, -14), (land, -20), (L - 0.15, 0)),
           'rootpitch': B((0, 0), (H - 0.3, 18), (H, 22), (land - 0.1, -10), (land + 0.2, 4), (L - 0.15, 0)),
           'arch': B((0, 0), (H - 0.5, 18), (H - 0.3, -20), (H, -10), (land, 22), (L - 0.15, 0)),
           'neck': B((0, 0), (H - 0.5, -10), (H - 0.3, 12), (H, -20), (land, 30), (L - 0.15, 0)), 'jaw': B((0, 0), (H - 0.3, 30), (H, 60), (land + 0.3, 10), (L - 0.15, 0)),
           'wo': B((0, 0), (H - 0.5, 0.4), (H - 0.3, 1.0), (land, 0.95), (land + 0.4, 0.5), (L - 0.2, 0)),
           'wz': B((0, 0), (H - 0.5, 40), (H - 0.3, -36), (H, 30), (land - 0.15, -10), (land + 0.1, 16), (L - 0.2, 0)),
           'wy': B((0, 0), (H - 0.5, 20), (H - 0.3, -20), (land, 10), (L - 0.2, 0)),
           'l_y': B((0, 0), (H - 0.3, 0), (H, 26), (land - 0.15, 18), (land, 0)), 'r_y': B((0, 0), (H - 0.3, 0), (H, 26), (land - 0.15, 18), (land, 0)),
           'l_z': B((0, 0), (H - 0.3, 0), (H, -24), (land, -14), (L - 0.2, 0)), 'r_z': B((0, 0), (H - 0.3, 0), (H, -24), (land, -10), (L - 0.2, 0)),
           'l_r': B((0, 0), (H, -40), (land - 0.1, 10), (land + 0.1, 0)), 'r_r': B((0, 0), (H, -40), (land - 0.1, 10), (land + 0.1, 0)),
           'tailp': B((0, 0), (H - 0.3, -16), (H, 30), (land, -10), (L - 0.15, 0))}
    return out


def charge_windup(H, L):
    """The charge's start: it stamps, lowers its head and neck straight out, cocks its wings, and bursts forward (its run takes over at the hit)."""
    return {'crouch': B((0, 0), (H * 0.4, 14), (H, 10)), 'lean': B((0, 0), (H * 0.4, 12), (H, 18)), 'neck': B((0, 0), (H * 0.4, -36), (H, 26)),
            'jaw': B((0, 0), (H * 0.3, 50), (H, 16)), 'tailp': B((0, 0), (H * 0.4, 30), (H, 14)), 'tail': B((0, 0), (H * 0.25, 36), (H * 0.6, -36), (H, 10)),
            'arch': B((0, 0), (H * 0.4, 20), (H, -10)), 'bend': B((0, 0), (H * 0.3, 14), (H * 0.6, -14), (H, 0)), 'yaw': B((0, 0), (H * 0.3, -14), (H * 0.6, 14), (H, 0)),
            'r_y': B((0, 0), (H * 0.2, 16), (H * 0.4, 0)), 'r_z': B((0, 0), (H * 0.2, -6), (H * 0.4, 8), (H, 0)),
            'wo': B((0, 0), (H * 0.4, 0.3), (H, 0.25)), 'wz': B((0, 0), (H * 0.4, 30), (H, 12)), 'wy': B((0, 0), (H, -14)), 'rootz': B((0, 0), (H, -10))}


def roar_shock(H, L):
    return roar(H, L)


def takeoff(L, launch):
    """Takeoff: a crouch with the wings cocked high, one great downstroke that throws it up off its feet (the entity climbs; the clip lifts it a
    little more), the legs tucking up, then the climbing beats (fly_idle takes over)."""
    return {'crouch': B((0, 0), (launch - 0.05, 24), (launch + 0.1, -6)), 'rooty': B((0, 0), (launch, 0), (launch + 0.3, 30), (L, 40)),
            'rootpitch': B((0, 0), (launch, 10), (launch + 0.3, -16), (L, -20)),
            'arch': B((0, 0), (launch - 0.05, 18), (launch + 0.2, -14), (L, -10)), 'neck': B((0, 0), (launch - 0.05, 10), (launch + 0.2, -30), (L, -10)),
            'jaw': B((0, 0), (launch, 30), (launch + 0.4, 6)), 'tailp': B((0, 0), (launch, -10), (launch + 0.3, 20), (L, -10)),
            'wo': B((0, 0), (0.2, 0.9), (L, 1.0)), 'wz': B((0, 0), (0.25, 56), (launch - 0.05, 60), (launch + 0.12, -40), *flaps(launch + 0.2, L, 0.45, 40, 10)),
            'wy': B((0, 0), (launch - 0.05, 24), (launch + 0.15, -20), (L, 0)), 'wm': B((0, 0), (0.25, 8), (L, 6)),
            'l_y': B((0, 0), (launch, 0), (launch + 0.25, 22), (L, 26)), 'r_y': B((0, 0), (launch, 0), (launch + 0.3, 22), (L, 26)),
            'l_r': B((0, 0), (launch + 0.2, -30), (L, -30)), 'r_r': B((0, 0), (launch + 0.25, -30), (L, -30))}


# ---- ultras

def backflip(L, coil, launch, H, land):
    """Flame Backflip (its signature, MH's somersault): a deep crouch, wings cocked high; it springs up with a beat of both wings and flips
    backward over its own tail: at the top of the flip, upside down, the poison club scythes up through the space in front of it; it lands
    where it took off, wings spread, and spits fire as it comes down."""
    def pitch(t):   # nose up and over backward: rootpitch -360 (a + rootpitch lowers the front)
        if t < launch:
            return 0.0
        if t > land:
            return -360.0
        k = (t - launch) / (land - launch)
        return -360.0 * (0.5 - 0.5 * math.cos(math.pi * k))

    def ry(t):
        if t < launch or t > land:
            return 0.0
        k = (t - launch) / (land - launch)
        return 70.0 * math.sin(math.pi * k) + 30.0 * math.sin(math.pi * k) ** 2
    return {'crouch': B((0, 0), (coil, 22), (launch, -4), (land, 20), (land + 0.3, 8), (L - 0.15, 0)),
            'rootpitch': B(*curve(pitch, launch - 0.01, land + 0.01, 30), (L, -360)), 'rooty': B((0, 0), *curve(ry, launch, land, 30)),
            'rootz': B((0, 0), (launch, 0), ((launch + land) / 2, 20), (land, 0)),
            'arch': B((0, 0), (coil, 22), (launch, -22), (H, -30), (land - 0.1, 10), (land, 24), (L - 0.15, 0)),
            'curl': B((0, 0), (L, 0)), 'neck': B((0, 0), (coil, 20), (launch, -40), (H, -50), (land, 40), (land + 0.25, -30), (L - 0.15, 0)),
            'jaw': B((0, 0), (coil, 30), (launch, 50), (land, 20), (land + 0.1, 66), (land + 0.6, 10), (L - 0.15, 0)),
            'tailp': B((0, 0), (coil, -24), (launch, -10), (H - 0.1, 40), (H + 0.1, 50), (land, -20), (land + 0.3, 20), (L - 0.15, 0)),
            'wo': B((0, 0), (coil, 0.6), (launch - 0.05, 1.0), (land, 1.0), (land + 0.4, 0.7), (L - 0.2, 0)),
            'wz': B((0, 0), (coil, 50), (launch - 0.05, 56), (launch + 0.1, -40), (H, -10), (land - 0.1, 40), (land + 0.05, -20), (land + 0.4, 10), (L - 0.2, 0)),
            'wy': B((0, 0), (coil, 20), (launch, -20), (land, 16), (L - 0.2, 0)),
            'l_y': B((0, 0), (launch, 0), (launch + 0.15, 22), (land - 0.1, 18), (land, 0)), 'r_y': B((0, 0), (launch, 0), (launch + 0.15, 22), (land - 0.1, 18), (land, 0)),
            'l_r': B((0, 0), (launch, -30), (land, 0)), 'r_r': B((0, 0), (launch, -30), (land, 0))}


def sky_dive(L, coil, launch, top, H):
    """Sky Dive: it crouches, beats its wings down and leaps high into the sky (the clip carries it ~25 blocks up), hangs, folds its wings
    and turns over, and dives talons first onto its prey, the wings snapping open at the impact."""
    return {'crouch': B((0, 0), (coil, 24), (launch, -6), (H, 24), (H + 0.4, 10), (L - 0.15, 0)),
            'rooty': B((0, 0), (launch, 0), (top, 420), (top + 0.35, 440), (H, 0)),
            'rootpitch': B((0, 0), (launch, -24), (top, -10), (top + 0.3, 40), (H - 0.15, 60), (H, 10), (H + 0.3, 0)),
            'arch': B((0, 0), (coil, 20), (launch, -20), (top + 0.35, 20), (H, 26), (L - 0.15, 0)),
            'neck': B((0, 0), (coil, 10), (launch, -30), (top + 0.35, 30), (H, 40), (H + 0.3, -20), (L - 0.15, 0)),
            'jaw': B((0, 0), (top + 0.3, 40), (H, 66), (H + 0.5, 10), (L - 0.15, 0)),
            'wo': B((0, 0), (coil, 0.7), (launch, 1.0), (top, 1.0), (top + 0.35, 0.3), (H - 0.1, 0.1), (H, 1.0), (H + 0.5, 0.6), (L - 0.2, 0)),
            'wz': B((0, 0), (coil, 50), (launch, -40), *flaps(launch + 0.05, top, 0.45, 40, 10), (top + 0.35, 30), (H - 0.1, 20), (H, -30), (H + 0.4, 10), (L - 0.2, 0)),
            'wy': B((0, 0), (top + 0.35, -40), (H - 0.1, -30), (H, 20), (L - 0.2, 0)),
            'l_y': B((0, 0), (launch, 0), (launch + 0.2, 26), (top + 0.35, 10), (H - 0.1, 30), (H, 0)), 'r_y': B((0, 0), (launch, 0), (launch + 0.2, 26), (top + 0.35, 10), (H - 0.1, 30), (H, 0)),
            'l_z': B((0, 0), (top + 0.35, 0), (H - 0.1, -26), (H, -10), (L - 0.2, 0)), 'r_z': B((0, 0), (top + 0.35, 0), (H - 0.1, -26), (H, -8), (L - 0.2, 0)),
            'l_r': B((0, 0), (H - 0.15, -40), (H, 0)), 'r_r': B((0, 0), (H - 0.15, -40), (H, 0)),
            'tailp': B((0, 0), (launch, -20), (top + 0.35, -30), (H, 30), (L - 0.15, 0))}


def crown_inferno(L, H):
    """Crown Inferno: it rears to its full height, wings spread wide and high, sucks in a breath that lifts its whole chest, holds, then
    throws its head down three times, spitting a fireball each time in a fan (left, centre, right), the recoil of each rocking it."""
    shots = [H, H + 0.55, H + 1.1]
    neck = [(0, 0), (H - 0.9, -70), (H - 0.35, -64)]
    yaw = [(0, 0)]
    jaw = [(0, 0), (H - 0.9, 40), (H - 0.35, 30)]
    for i, h in enumerate(shots):
        d = (-1, 0, 1)[i]
        neck += [(h - 0.2, -30), (h, 50), (h + 0.18, 30)]
        yaw += [(h - 0.2, 26 * d), (h, 30 * d)]
        jaw += [(h - 0.1, 40), (h, 70), (h + 0.2, 30)]
    end = shots[-1] + 0.3
    return {'rear': B((0, 0), (H - 0.9, 56), (H - 0.35, 60), (shots[0], 34), (shots[1] - 0.2, 44), (shots[1], 30), (shots[2] - 0.2, 40), (shots[2], 26), (end, 20), (L - 0.15, 0)),
            'crouch': B((0, 0), (0.4, 16), (H - 0.9, -6), (end, 4), (L - 0.15, 0)), 'arch': B((0, 0), (H - 0.9, -26), (shots[0], 10), (end, 10), (L - 0.15, 0)),
            'neck': B(*neck, (end + 0.2, 10), (L - 0.15, 0)), 'yaw': B(*yaw, (end + 0.2, 0), (L - 0.15, 0)), 'jaw': B(*jaw, (end + 0.3, 10), (L - 0.15, 0)),
            'wo': B((0, 0), (0.4, 0.4), (H - 0.9, 1.05), (end, 1.0), (L - 0.2, 0)),
            'wz': B((0, 0), (0.4, 20), (H - 0.9, 56), (H - 0.35, 50), *[(h + dt, v) for h in shots for dt, v in ((0, 20), (0.25, 44))], (end + 0.2, 30), (L - 0.2, 0)),
            'wy': B((0, 0), (H - 0.9, 18), (end, 18), (L - 0.2, 0)), 'wm': B((0, 0), (H - 0.9, 10), (end, 10), (L - 0.2, 0)),
            'b:chest:x': B((0, 0), (H - 0.9, -10), (H - 0.35, -14), (shots[0], 4), (end, 0)),
            'tailp': B((0, 0), (H - 0.9, -16), (end, 24), (L - 0.15, 0)), 'tail': B((0, 0), *[(h, 16 * (-1, 0, 1)[i]) for i, h in enumerate(shots)], (L, 0))}


# ------------------------------------------------------------------------------------------------------------------------ flight
# The source flew on one hover loop with a flap laid over it (owner: "it just stands in the same place and is very awkward"). Now: a hover with
# real wingbeats (down fast and forward, up slow with the elbow and finger folding: a figure eight), a glide for its passes (wings wide, a beat now
# and then, banking), and its air moves. The body is pitched by Fly_ctrl_chest (the legs ride it: no planting in the air), the legs tucked or
# dangling with lag, the tail a rudder.

FLY = 'b:Fly_ctrl_chest:x'


def wingbeats(t0, t1, period, amp=44, base=10, stroke=1.0):
    """Beats for a flapping wing (wz, wy, we, wh) from t0 to t1: downstroke in 35% of the cycle, swept forward, the wing straight; the
    upstroke slower, swept back, the elbow and finger folding."""
    wz, wy, we, wh = [(t0, base + amp)], [(t0, -10)], [(t0, 26)], [(t0, 22)]
    t = t0
    while t + period <= t1 + 1e-6:
        d = t + period * 0.35
        wz += [(d, base - amp * stroke), (t + period, base + amp)]
        wy += [(d, 16 * stroke), (t + period, -10)]
        we += [(d, -6), (t + period * 0.7, 30), (t + period, 26)]
        wh += [(d, -4), (t + period * 0.75, 26), (t + period, 22)]
        t += period
    return {'wz': wz, 'wy': wy, 'we': we, 'wh': wh}


def hover_body(L, period, pitch=-28, bob=4.0):
    """The body under the beats: pitched up, rising on each downstroke and sinking on the upstroke; legs dangling a beat late; the tail
    hanging and steering; the neck curled down to watch the ground."""
    n = int(round(L / period))
    rise = [(i * period + period * 0.4, bob) for i in range(n)] + [(i * period + period * 0.95, -bob * 0.5) for i in range(n)]
    rise = sorted(rise)
    legs = [(i * period + period * 0.6, 14) for i in range(n)] + [(i * period + period * 0.1, 6) for i in range(n)]
    legs = sorted(legs)
    return {FLY: B((0, pitch), (L, pitch)), 'p:Fly_ctrl_chest:y': B((0, 0), *rise, (L, 0)),
            'l_y': B((0, 8), *legs, (L, 8)), 'r_y': B((0, 8), *[(t + 0.05, v) for t, v in legs], (L, 8)),
            'l_z': B((0, 10), (L, 10)), 'r_z': B((0, 12), (L, 12)), 'l_r': B((0, -30), (L, -30)), 'r_r': B((0, -30), (L, -30)),
            'neck': B((0, 34), (L, 34)), 'head': B((0, -18), (L, -18)),
            'tailp': B((0, -22), *[(i * period + period * 0.5, -14 if i % 2 else -26) for i in range(n)], (L, -22)),
            'tail': B((0, 0), *[(i * L / 4, 8 if i % 2 else -8) for i in range(5)])}


def flight():
    a = {}
    P1 = 0.9
    hover = hover_body(1.8, P1) | wingbeats(0, 1.8, P1) | {'wo': B((0, 1.0)), 'jaw': B((0, 4), (0.9, 10), (1.8, 4))}
    mk(a, 'fly_hover', 1.8, None, hover, loop=True)
    # the glide: body near level and banking, wings wide and flexing, one beat in the cycle, legs tucked back, tail streaming
    glide = {FLY: B((0, -6), (1.2, -2), (2.4, -6)), 'b:Fly_ctrl_chest:z': B((0, -8), (1.2, 8), (2.4, -8)), 'p:Fly_ctrl_chest:y': B((0, 0), (1.0, 3), (1.4, -2), (2.4, 0)),
             'wo': B((0, 1.0)), 'wz': B((0, 6), (0.9, 8), (1.1, 34), (1.35, -24), (1.8, 6), (2.4, 6)), 'wy': B((0, -6), (1.1, -10), (1.35, 14), (1.8, -6), (2.4, -6)),
             'we': B((0, 4), (1.1, 20), (1.35, -4), (2.4, 4)), 'wz_l': B((0, -6), (1.2, 6), (2.4, -6)), 'wz_r': B((0, 6), (1.2, -6), (2.4, 6)),
             'l_y': B((0, 24), (2.4, 24)), 'r_y': B((0, 24), (2.4, 24)), 'l_z': B((0, 30), (2.4, 30)), 'r_z': B((0, 30), (2.4, 30)),
             'l_r': B((0, -50), (2.4, -50)), 'r_r': B((0, -50), (2.4, -50)), 'neck': B((0, 6), (2.4, 6)), 'yaw': B((0, -10), (1.2, 10), (2.4, -10)),
             'tailp': B((0, 4), (2.4, 4)), 'tail': B((0, 6), (1.2, -6), (2.4, 6))}
    mk(a, 'fly_glide', 2.4, None, glide, loop=True)
    # Air Fireball: it rears back in the air with a great backbeat, then throws its head down and spits a fireball at the ground
    H = 0.75
    fire = hover_body(1.8, P1) | wingbeats(0, 1.8, P1)
    fire.update({FLY: B((0, -28), (H - 0.35, -50), (H, -14), (H + 0.4, -24), (1.8, -28)), 'neck': B((0, 34), (H - 0.35, -40), (H, 60), (H + 0.4, 40), (1.8, 34)),
                 'head': B((0, -18), (H - 0.35, -30), (H, 20), (1.8, -18)), 'jaw': B((0, 4), (H - 0.35, 40), (H - 0.05, 72), (H + 0.4, 20), (1.8, 4)),
                 'wo': B((0, 1.0)), 'wz': B((0, 54), (H - 0.35, 60), (H, -40), (H + 0.45, 50), (1.35, -30), (1.8, 54)), 'wy': B((0, -10), (H - 0.35, -20), (H, 22), (1.8, -10)),
                 'arch': B((0, 0), (H - 0.35, -20), (H, 14), (1.6, 0))})
    mk(a, 'fly_fire', 1.8, H, fire)
    # Sky Scorch: the strafing run: nose down, jaws wide, it pours fire on the ground beneath as it sweeps over, then pulls up with big beats
    L = 3.0
    sc = {FLY: B((0, -6), (0.4, 22), (2.2, 18), (2.6, -24), (L, -10)), 'neck': B((0, 10), (0.4, 50), (2.2, 46), (2.6, 10), (L, 10)),
          'head': B((0, 0), (0.4, 14), (2.2, 14), (2.6, -6), (L, 0)), 'jaw': B((0, 0), (0.3, 50), (0.45, 70), (2.2, 66), (2.5, 6), (L, 0)),
          'hroll': B((0, 0), *[(0.45 + i * 0.07, 4 if i % 2 else -4) for i in range(25)], (2.3, 0)),
          'yaw': B((0, 0), (0.45, 20), (1.3, -20), (2.2, 16), (2.5, 0)),
          'wo': B((0, 1.0)), 'wz': B((0, 10), (0.4, 0), (2.2, 2), (2.35, 50), (2.55, -36), (2.8, 46), (L, 10)), 'wy': B((0, -6), (0.4, -16), (2.2, -14), (2.55, 16), (L, -6)),
          'we': B((0, 4), (2.35, 24), (2.55, -6), (L, 4)), 'wx': B((0, 0), *[(0.45 + i * 0.12, 3 if i % 2 else -3) for i in range(15)], (2.3, 0)),
          'l_y': B((0, 24), (L, 24)), 'r_y': B((0, 24), (L, 24)), 'l_z': B((0, 30), (L, 30)), 'r_z': B((0, 30), (L, 30)), 'l_r': B((0, -50), (L, -50)), 'r_r': B((0, -50), (L, -50)),
          'tailp': B((0, 4), (0.4, 16), (2.2, 14), (2.6, -6), (L, 4)), 'tail': B((0, 0), (0.45, -16), (1.3, 16), (2.2, -12), (2.5, 0))}
    mk(a, 'fly_scorch', L, 0.45, sc)
    # Tail Swoop: it swings in close in the air and whips its poison club through a full arc under it, the body twisting after it
    H = 0.8
    tl = hover_body(1.9, 0.6) | wingbeats(0, 1.9, 0.6, amp=40)
    tl.update({'b:Fly_ctrl_chest:y': B((0, 0), (H - 0.35, 50), (H + 0.15, -70), (H + 0.6, -40), (1.9, 0)), 'b:Fly_ctrl_chest:z': B((0, 0), (H - 0.35, -14), (H + 0.15, 22), (1.9, 0)),
               FLY: B((0, -28), (H - 0.35, -20), (H, -6), (H + 0.6, -24), (1.9, -28)),
               'tail': B((0, 0), (H - 0.35, 70), (H - 0.05, 0), (H + 0.15, -80), (H + 0.5, -50), (1.9, 0)), 'tailp': B((0, -22), (H - 0.35, 10), (H, -40), (H + 0.5, -20), (1.9, -22)),
               'bend': B((0, 0), (H - 0.35, 26), (H + 0.15, -30), (1.9, 0)), 'yaw': B((0, 0), (H - 0.35, -40), (H + 0.15, 40), (1.9, 0)),
               'jaw': B((0, 0), (H - 0.2, 40), (H + 0.3, 10), (1.9, 0))})
    mk(a, 'fly_tail', 1.9, H, tl)
    # Talon Dive: wings swept back, it plunges talons first, the wings snap open at the impact, it lands crouched and rises
    H = 0.7
    dv = {FLY: B((0, -20), (0.3, 30), (H - 0.1, 50), (H, 6), (H + 0.3, 0)), 'wo': B((0, 1.0), (0.3, 0.45), (H - 0.1, 0.35), (H, 1.0), (H + 0.5, 0.8), (1.6, 0)),
          'wy': B((0, 0), (0.3, -40), (H - 0.1, -46), (H, 20), (H + 0.5, 6), (1.6, 0)), 'wz': B((0, 30), (0.3, 20), (H - 0.1, 10), (H, 44), (H + 0.15, -20), (H + 0.5, 20), (1.6, 0)),
          'l_y': B((0, 20), (0.3, 14), (H - 0.1, 30), (H, 0)), 'r_y': B((0, 20), (0.3, 14), (H - 0.1, 30), (H, 0)), 'l_z': B((0, 20), (0.3, -10), (H - 0.1, -28), (H, -8), (1.6, 0)),
          'r_z': B((0, 20), (0.3, -10), (H - 0.1, -26), (H, -4), (1.6, 0)), 'l_r': B((0, -40), (H - 0.15, -50), (H, 0)), 'r_r': B((0, -40), (H - 0.15, -50), (H, 0)),
          'crouch': B((0, 0), (H - 0.05, 0), (H + 0.05, 24), (H + 0.4, 12), (1.6, 0)), 'neck': B((0, 20), (0.3, 30), (H, 50), (H + 0.3, -20), (1.6, 0)),
          'jaw': B((0, 0), (0.3, 40), (H, 70), (H + 0.5, 10), (1.6, 0)), 'tailp': B((0, -20), (0.3, 20), (H, 30), (H + 0.3, -8), (1.6, 0)),
          'arch': B((0, 0), (H, 24), (H + 0.4, 6), (1.6, 0))}
    mk(a, 'fly_dive', 1.6, H, dv)
    # Landing: back-beats to brake, the body upright, legs reaching down; it touches down, the knees take it, the wings fold low
    T = 0.9
    ld = wingbeats(0, T, 0.45, amp=40, base=14)
    ld.update({FLY: B((0, -30), (T - 0.1, -40), (T + 0.1, 0)), 'wo': B((0, 1.0), (T, 1.0), (1.5, 0)), 'wy': B((0, 10), (T - 0.3, 26), (T, 6), (1.5, 0)),
               'l_y': B((0, 12), (T - 0.3, 4), (T, 0)), 'r_y': B((0, 12), (T - 0.25, 6), (T + 0.05, 0)), 'l_z': B((0, 4), (T - 0.3, -12), (T, 0)), 'r_z': B((0, 4), (T - 0.3, -10), (T, 0)),
               'crouch': B((0, 0), (T, 0), (T + 0.1, 20), (T + 0.35, 10), (1.5, 0)), 'neck': B((0, 20), (T, 10), (T + 0.1, 30), (1.5, 0)), 'tailp': B((0, -16), (T + 0.1, 16), (1.5, 0))})
    ld['wz'] = ld['wz'] + [(T + 0.1, -20), (1.5, 0)]
    mk(a, 'fly_land', 1.5, T, ld)
    # Fireball Barrage: three fireballs in quick succession, a backbeat and a head throw for each, the body twisting to fan them
    shots = (0.7, 1.25, 1.8)
    L = 2.6
    br_ = hover_body(L, 0.55) | wingbeats(0, L, 0.55, amp=40)
    neck, jaw, fly, yaw, wz = [(0, 34)], [(0, 4)], [(0, -28)], [(0, 0)], []
    for i, h in enumerate(shots):
        d = (-1, 0, 1)[i]
        neck += [(h - 0.25, -30), (h, 56), (h + 0.15, 40)]
        jaw += [(h - 0.25, 40), (h - 0.03, 72), (h + 0.15, 30)]
        fly += [(h - 0.25, -46), (h, -16)]
        yaw += [(h - 0.25, 22 * d), (h, 28 * d)]
    br_.update({'neck': B(*neck, (L, 34)), 'jaw': B(*jaw, (L, 4)), FLY: B(*fly, (L - 0.3, -28), (L, -28)), 'yaw': B(*yaw, (L - 0.3, 0)),
                'b:Fly_ctrl_chest:y': B((0, 0), *[(h, 14 * (-1, 0, 1)[i]) for i, h in enumerate(shots)], (L, 0)), 'arch': B((0, 0), (0.45, -16), (2.0, 10), (L, 0))})
    mk(a, 'fly_barrage', L, shots[0], br_)
    # Hellfire Rain (enraged): high over its prey it rears right up and hurls fire down in every direction, five throws
    L = 3.2
    shots = (0.8, 1.2, 1.6, 2.0, 2.4)
    hr = hover_body(L, 0.4, pitch=-40) | wingbeats(0, L, 0.4, amp=46)
    hr.update({'neck': B((0, 34), *sum([[(h - 0.15, -20), (h, 64)] for h in shots], []), (L, 34)),
               'jaw': B((0, 4), *sum([[(h - 0.15, 50), (h, 72)] for h in shots], []), (L, 4)),
               'b:Fly_ctrl_chest:y': B((0, 0), *[(h, 72 * (i - 2)) for i, h in enumerate(shots)], (L, 0)), 'arch': B((0, 0), (0.6, -20), (2.6, -10), (L, 0))})
    mk(a, 'fly_hellfire', L, shots[0], hr)
    # Hover Gale: it rears back with wings raised high and forward, then beats down in one enormous stroke that flattens the ground beneath
    H = 1.0
    gl = hover_body(2.2, 0.7) | {'wo': B((0, 1.0)),
                                  'wz': B((0, 30), (H - 0.5, 64), (H - 0.05, 66), (H + 0.12, -50), (H + 0.5, -40), (H + 0.9, 40), (2.2, 30)),
                                  'wy': B((0, 0), (H - 0.5, 34), (H, 36), (H + 0.15, -30), (2.2, 0)), 'we': B((0, 10), (H - 0.5, -10), (H + 0.15, -10), (H + 0.7, 30), (2.2, 10)),
                                  'wx': B((0, 0), (H - 0.5, -18), (H + 0.1, 24), (2.2, 0))}
    gl.update({FLY: B((0, -28), (H - 0.5, -55), (H, -50), (H + 0.15, -10), (H + 0.6, -24), (2.2, -28)), 'neck': B((0, 34), (H - 0.5, -30), (H, -10), (H + 0.2, 40), (2.2, 34)),
               'jaw': B((0, 4), (H - 0.5, 50), (H + 0.3, 10), (2.2, 4)), 'p:Fly_ctrl_chest:y': B((0, 0), (H - 0.5, -6), (H + 0.2, 14), (2.2, 0))})
    mk(a, 'fly_gale', 2.2, H, gl)
    # Blaze Down: hovering, it bends its neck straight down and pours fire on the ground beneath, wheeling round so the fire draws a circle
    L = 3.0
    bz = hover_body(L, 0.7) | wingbeats(0, L, 0.7, amp=36)
    bz.update({'neck': B((0, 34), (0.4, 80), (2.5, 80), (L, 34)), 'head': B((0, -18), (0.4, 20), (2.5, 20), (L, -18)),
               'jaw': B((0, 4), (0.35, 60), (0.45, 72), (2.5, 68), (2.7, 6), (L, 4)), FLY: B((0, -28), (0.4, -6), (2.5, -6), (L, -28)),
               'b:Fly_ctrl_chest:y': B((0, 0), (0.45, -60), (2.5, 300), (L, 360)), 'hroll': B((0, 0), *[(0.45 + i * 0.08, 4 if i % 2 else -4) for i in range(25)], (2.5, 0))})
    mk(a, 'fly_blaze', L, 0.45, bz)
    # Sky Grab: a low, fast pass, talons thrown forward and spread; they clutch its prey, and it climbs with heavy beats, the legs clutched up
    # under it, and lets go high above the ground
    H = 0.65
    L = 3.2
    gb = {FLY: B((0, -4), (H - 0.2, 12), (H, -10), (H + 0.4, -36), (2.6, -30), (L, -20)), 'wo': B((0, 1.0)),
          'wz': B((0, 6), (H - 0.2, 2), *wingbeats(H, L, 0.5, amp=48)['wz'][1:]), 'wy': B((0, -10), (H - 0.2, -20), *wingbeats(H, L, 0.5)['wy'][1:]),
          'we': B((0, 4), *wingbeats(H, L, 0.5)['we']), 'wh': B((0, 0), *wingbeats(H, L, 0.5)['wh']),
          'l_y': B((0, 24), (H - 0.25, 4), (H, 10), (H + 0.3, 20), (2.6, 20), (2.75, 8), (L, 14)), 'r_y': B((0, 24), (H - 0.25, 4), (H, 10), (H + 0.3, 20), (2.6, 20), (2.75, 8), (L, 14)),
          'l_z': B((0, 30), (H - 0.25, -30), (H, -14), (H + 0.3, 4), (2.6, 4), (2.75, -10), (L, 10)), 'r_z': B((0, 30), (H - 0.25, -30), (H, -12), (H + 0.3, 6), (2.6, 6), (2.75, -10), (L, 10)),
          'l_r': B((0, -50), (H - 0.25, 30), (H, -60), (2.6, -60), (2.75, 20), (L, -30)), 'r_r': B((0, -50), (H - 0.25, 30), (H, -60), (2.6, -60), (2.75, 20), (L, -30)),
          'neck': B((0, 6), (H - 0.2, 40), (H + 0.3, 50), (2.6, 46), (L, 30)), 'jaw': B((0, 0), (H - 0.2, 40), (H + 0.3, 20), (2.6, 60), (2.9, 10), (L, 0)),
          'tailp': B((0, 4), (H, -10), (H + 0.4, -24), (L, -16))}
    mk(a, 'fly_grab', L, H, gb)
    return a


def tail_slam(H, L, d=1):
    """Tail Slam (MH: its tail brought down like a flail): it turns its hip toward its prey, raises the whole tail high over its back in a
    curve, holds, and brings the spiked club down in a vertical arc beside and behind it; the body hunches into the blow, wings out for balance."""
    return {'tailp': B((0, 0), (H - 0.5, 50), (H - 0.12, 56), (H, -30), (H + 0.3, -20), (L - 0.15, 0)),
            'tail': B((0, 0), (H - 0.5, 30 * d), (H - 0.12, 34 * d), (H, 20 * d), (L - 0.1, 0)),
            'rootyaw': B((0, 0), (H - 0.5, -40 * d), (H, -50 * d), (L - 0.05, 0)), 'arch': B((0, 0), (H - 0.5, -14), (H, 22), (L - 0.15, 0)),
            'yaw': B((0, 0), (H - 0.5, 60 * d), (H, 50 * d), (L - 0.15, 0)), 'bend': B((0, 0), (H - 0.5, 20 * d), (H, -10 * d), (L - 0.15, 0)),
            'crouch': B((0, 0), (H - 0.5, 6), (H, 18), (H + 0.3, 12), (L - 0.15, 0)), 'lean': B((0, 0), (H - 0.5, -10), (H, 14), (L - 0.15, 0)),
            'neck': B((0, 0), (H - 0.5, -20), (H, 30), (L - 0.15, 0)), 'jaw': B((0, 0), (H - 0.3, 40), (H, 60), (H + 0.3, 10), (L - 0.15, 0)),
            'wo': B((0, 0), (H - 0.5, 0.4), (H, 0.6), (L - 0.2, 0)), 'wz': B((0, 0), (H - 0.5, 36), (H, -10), (H + 0.3, 14), (L - 0.2, 0)),
            'l_y': B((0, 0), (H - 0.6, 10), (H - 0.45, 0)), 'r_y': B((0, 0), (H - 0.5, 10), (H - 0.35, 0))}


def attacks():
    a = {}
    mk(a, 'bite_left', 1.5, 0.62, bite(0.62, 1.5))                                      # Bite (the source's slot)
    mk(a, 'bite_right', 2.4, 0.55, bite_rush(2.4, [0.55, 0.95, 1.35]))                  # Charging Bite (the slot keeps its name)
    mk(a, 'tailspin_first', 2.0, 0.85, tail_spin(0.85, 2.0, 1))                         # Tail Spin
    mk(a, 'tailspin_first2', 2.0, 0.85, tail_spin(0.85, 2.0, -1))                       # its second spin, the other way (a combo)
    mk(a, 'wing_rake', 1.7, 0.7, wing_rake(0.7, 1.7))
    mk(a, 'hip_check', 1.5, 0.6, hip_check(0.6, 1.5, 1))
    mk(a, 'tail_whip', 1.8, 0.8, tail_whip(0.8, 1.8, 1))
    mk(a, 'tail_slam', 2.0, 1.0, tail_slam(1.0, 2.0, 1))
    mk(a, 'stomp', 1.6, 0.75, stomp(0.75, 1.6))
    mk(a, 'wing_slam', 2.3, 1.15, wing_slam(1.15, 2.3))
    mk(a, 'Fire_ball', 1.9, 0.9, fireball(0.9, 1.9))                                    # Fireball (the source's slot)
    mk(a, 'breath', 2.9, 1.0, breath(1.0, 2.9))                                         # Fire Breath (a sweep along the ground)
    mk(a, 'gale', 2.0, 0.85, gale(0.85, 2.0))                                           # Wing Gale
    mk(a, 'backstep_fireball', 2.3, 1.15, backstep_fireball(1.15, 2.3))
    mk(a, 'pounce', 2.2, 0.65, pounce(0.65, 2.2, 1.2))                                  # Talon Pounce (LEAP at the launch)
    mk(a, 'charge_running', 0.9, 0.4, charge_windup(0.4, 0.9))                          # Charge: the wind-up (the slot keeps its name); run: its sprint
    mk(a, 'roar', 3.0, 1.1, roar(1.1, 3.0))
    mk(a, 'takeoff', 1.6, None, takeoff(1.6, 0.45))                                     # its flight starts here (MhefRathalos.takeoff)
    # ultras
    mk(a, 'backflip', 3.0, 1.2, backflip(3.0, 0.55, 0.85, 1.2, 1.75))
    mk(a, 'sky_dive', 4.6, 3.55, sky_dive(4.6, 0.5, 0.8, 2.3, 3.55))
    mk(a, 'inferno_breath', 4.0, 1.2, breath(1.2, 4.0, sweep=1.3, long=True))
    mk(a, 'crown_inferno', 4.2, 1.9, crown_inferno(4.2, 1.9))
    return a


GROUPS = ['movement', 'idles', 'environment', 'reactions', 'hunt', 'hurt2', 'world2', 'attacks', 'flight']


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
    return {P + k: v for k, v in clips.items()}


GONE = []
OLD = ['g_alert_', 'g_hop_l', 'g_hop_r', 'g_flip_slam', 'g_tail_slam', 'g_limp_fore_l', 'g_limp_fore_r']   # the generic generated set


if __name__ == '__main__':
    only = [a for a in sys.argv[1:] if not a.startswith('--')]
    groups = [a[8:] for a in sys.argv[1:] if a.startswith('--group=')]
    clips = build(groups or GROUPS)
    if '--hits' in sys.argv:
        for k, v in sorted(HITS.items()):
            print('%-34s L=%.2f hit=%.3f' % (k, clips[k].length, v))
        sys.exit(0)
    br.check(N, clips, [P + n for n in ('walk_normal', 'walk_aggro', 'g_trot', 'g_gallop', 'run', 'g_prowl', 'g_back', 'g_limp_hind_r') if P + n in clips])
    if '--check' in sys.argv:
        sys.exit(0)
    data = json.load(open(ANIM))
    for k in [k for k in data['animations'] if k[len(P):] in GONE + OLD or (k[len(P):].startswith('zz_') and 'zz' not in groups)]:
        del data['animations'][k]
    json.dump(data, open(ANIM, 'w'), separators=(',', ':'))
    if only:
        clips = {k: v for k, v in clips.items() if k[len(P):] in only}
    n = br.write(ANIM, clips, keep_names=['idle_normal', 'idle_aggro', 'walk_normal', 'walk_aggro', 'roar', 'bite_left', 'bite_right', 'tailspin_first',
                                          'tailspin_first2', 'Fire_ball', 'charge_running', 'death'])
    print('wrote %d clips to %s' % (n, ANIM))
