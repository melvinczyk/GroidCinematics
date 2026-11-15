#!/usr/bin/env python3
"""Basarios's clips, on the shared rig library (tools/beastrig.py; docs/beasts/BEAST_PLAYBOOK.md; docs/beasts/BASARIOS.md).

THE BRIEF
  Body: the Pale Wyvern. A hunched, eyeless, bone-white biped: two short thick legs, a long pale body, wing-arms with claw hooks at the elbows
  that fold against its flanks (the home pose) and spread nine blocks wide, a long snaking neck under a blind, wide-jawed head, a five-piece tail
  ending in a fan. Drawn at its own size (1.0).
  Character: *blind, hungry, static*. It hunts by sound and by the air on its skin: its head sways and cocks, it freezes to listen, its wings
  twitch with every noise. Angry, it spreads its wings, and the static crackles off its hide.
  Weapons: the neck (it coils like a snake and lunges, the neck stretching), the wing claws (rakes, a clap, a spread flurry), the tail fan,
  its whole body (a belly flop, a shoulder rush), and its electricity (a spat ball of lightning, a Thunder Nova discharge, a shield of
  current it curls inside).
  Tells: the neck drawn back in an S before every bite; the wings flaring before a discharge; the long freeze (head high, listening) before a
  pounce; it rears and its back arches before the Nova.
  Signature (ultras): Thunder Nova (it rears, wings flung wide, the static gathers, then a ring of lightning), Ceiling Drop (the Wild Assault:
  it springs out of sight and drops from above in a shadow), Shock Shield (it curls into its own wings, wrapped in current), Static Storm.
  Zones: the head weak (blind eyes: the whole face), the wing tips armored, the tail fan weak.

  python tools/basarios_anims.py [--check | --hits]
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beastrig as br  # noqa: E402
from beastrig import B, ease_keys, _rx, _ry, _rz, _mul, _euler_zyx  # noqa: E402

P = ''
GEO = os.path.join(br.RES, 'geo/m3h/basariosremaster.geo.json')
ANIM = os.path.join(br.RES, 'animations/m3h/basariosremaster.animation.json')
# The legs: a short thigh and a long shin, nearly straight at rest: the walk is a hunched, bent-knee crouch (drop). Left is the file's -x.
LEGS = [br.Leg('lh', ['leftleg', 'lowerleftleg', 'leftfoot'], 'l', 'hind', 'ik', 'rest'),
        br.Leg('rh', ['rightleg', 'lowerrightleg', 'rightfoot'], 'r', 'hind', 'ik', 'rest')]
N = br.Beast(GEO, 1.0, LEGS, 'body', 'chest', ['neck', 'neck2'], 'head', 'mouth', ['tail', 'tail_b', 'tail2', 'tail2_b'], pelvis='pelvis')
SWAP = {'lh': 'rh', 'wl': 'wr'}

WALK = 1.6   # a heavy rock wyvern: slow (owner: only agile beasts and T-rex types run fast)
WALK_SEQ = {'lh': 0.0, 'rh': 0.5}
RUN_SEQ = {'lh': 0.0, 'rh': 0.5}

HITS = {}   # full clip name -> its blow as a fraction of its length (BeastKits' hit), printed by --hits
FX = ('specialfx1', 'specialfx2', 'specialfx3', 'specialfx4', 'specialfx5', 'specialfx6')   # the source's painted trail planes: hidden unless a move lays its own tracks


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


def _counterweight(beats):
    """A heavy wyvern's tail answers every twist and turn of the body (a beat late: the rig lags each tail piece): added to a move that does not drive it."""
    out = dict(beats)
    def comb(*terms):
        keys = sorted({t for k, f in terms if k in beats for t, _ in beats[k]})
        return B(*[(t, sum(f * br.ease_keys(beats[k], t) for k, f in terms if k in beats)) for t in keys]) if keys else None
    if 'tail' not in out:
        tl = comb(('yaw', -2.6), ('twist', -2.0), ('bend', 1.4), ('rootyaw', -0.5))
        if tl:
            out['tail'] = tl
    if 'tailp' not in out:
        tp = comb(('neck', -0.9), ('arch', 1.4), ('crouch', 1.0), ('lean', -0.9))
        if tp:
            out['tailp'] = tp
    return out


def mk(a, name, L, H, beats):
    a[name] = act(L, _counterweight(beats))
    HITS[P + name] = H / L
    return a[name]


# ------------------------------------------------------------------------------------------------------------------------ the wings
# The arms ARE the wings: arm -> lowerarm (the elbow, a claw hook on it) -> wing. At rest in the model they hang straight out to the sides (a T);
# the source's clips key a folded home pose against its flanks (the idle). A wing here is a blend between the two by `open` (0 folded, 1 spread),
# done in quaternions (blending the Euler triples twists through nonsense), plus raise / sweep / roll about the shoulder and bends at the elbow and
# wrist. Sides: 'r' is the file's +x.

HOME = {'r': {'rightarm': ((-7.0, -61.6, 20.3), (3.9, -0.1, -0.3)), 'rightarm2': ((-141.9, 75.9, -141.5), (-2.1, -3.0, 1.9)), 'rightwing': ((-232.9, -88.3, 226.0), (0, 0, 0))},
        'l': {'leftarm': ((-7.0, 61.6, -20.3), (-3.9, -0.1, -0.3)), 'leftarm2': ((-141.9, -75.9, 141.5), (2.1, -3.0, 1.9)), 'leftwing': ((-232.9, 88.3, -226.0), (0, 0, 0))}}
WING_BONES = {'r': ('rightarm', 'rightarm2', 'rightwing'), 'l': ('leftarm', 'leftarm2', 'leftwing')}


def _R(fx, fy, fz):
    """File Euler degrees -> a 4x4 rotation, as GeckoLib applies it (Z Y X, x and y negated)."""
    return _mul(_mul(_rz(math.radians(fz)), _ry(-math.radians(fy))), _rx(-math.radians(fx)))


def _quat(R):
    m = R
    tr = m[0][0] + m[1][1] + m[2][2]
    if tr > 0:
        s = math.sqrt(tr + 1) * 2
        return (0.25 * s, (m[2][1] - m[1][2]) / s, (m[0][2] - m[2][0]) / s, (m[1][0] - m[0][1]) / s)
    if m[0][0] > m[1][1] and m[0][0] > m[2][2]:
        s = math.sqrt(1 + m[0][0] - m[1][1] - m[2][2]) * 2
        return ((m[2][1] - m[1][2]) / s, 0.25 * s, (m[0][1] + m[1][0]) / s, (m[0][2] + m[2][0]) / s)
    if m[1][1] > m[2][2]:
        s = math.sqrt(1 + m[1][1] - m[0][0] - m[2][2]) * 2
        return ((m[0][2] - m[2][0]) / s, (m[0][1] + m[1][0]) / s, 0.25 * s, (m[1][2] + m[2][1]) / s)
    s = math.sqrt(1 + m[2][2] - m[0][0] - m[1][1]) * 2
    return ((m[1][0] - m[0][1]) / s, (m[0][2] + m[2][0]) / s, (m[1][2] + m[2][1]) / s, 0.25 * s)


def _mat(q):
    w, x, y, z = q
    n = math.sqrt(w * w + x * x + y * y + z * z)
    w, x, y, z = w / n, x / n, y / n, z / n
    return [[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w), 0], [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w), 0],
            [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y), 0], [0, 0, 0, 1]]


def _slerp(q0, q1, t):
    d = sum(a * b for a, b in zip(q0, q1))
    if d < 0:
        q1, d = tuple(-x for x in q1), -d
    if d > 0.9995:
        return tuple(a + (b - a) * t for a, b in zip(q0, q1))
    th = math.acos(d)
    s0, s1 = math.sin((1 - t) * th) / math.sin(th), math.sin(t * th) / math.sin(th)
    return tuple(a * s0 + b * s1 for a, b in zip(q0, q1))


_Q = {}
for _s, _bones in HOME.items():
    for _b, (_e, _p) in _bones.items():
        _Q[_b] = _quat(_R(*_e))
_QI = (1.0, 0.0, 0.0, 0.0)


def wing(c, t, side, open=0.0, raise_=0.0, sweep=0.0, roll=0.0, elbow=0.0, tip=0.0, sweep2=0.0):
    """Keys one wing-arm at t. raise_: the wing tip up (+) in degrees; sweep: the tip forward (+); roll: about the arm's own axis; elbow, tip:
    the elbow and the wrist folded further (+ closes them toward the body; - hyperextends); sweep2: the forearm swung forward on its own."""
    sg = 1 if side == 'r' else -1
    prev = c.__dict__.setdefault('_wp', {})
    for k, b in enumerate(WING_BONES[side]):
        R = _mat(_slerp(_Q[b], _QI, max(0.0, min(1.0, open))))
        rz = raise_ * (1 if k == 0 else 0) + (elbow if k == 1 else 0) + (tip if k == 2 else 0)
        ry = sweep * (1 if k == 0 else 0) + (sweep2 if k == 1 else 0)
        if rz or ry or roll and k == 0:
            R = _mul(_mul(_mul(_rz(-math.radians(rz * sg)), _ry(-math.radians(ry * sg))), _rx(math.radians(roll if k == 0 else 0))), R)   # measured in Blockbench: z and y turn the other way (the mirrored x)
        x, y, z = _euler_zyx([row[:3] for row in R[:3]], prev.get(b, (0.0, 0.0, 0.0)))
        prev[b] = (x, y, z)
        home_p = HOME[side][b][1]
        c.key(b, 'rotation', t, [-math.degrees(x), -math.degrees(y), math.degrees(z)])
        o = max(0.0, min(1.0, open))
        c.key(b, 'position', t, [home_p[0] * (1 - o), home_p[1] * (1 - o), home_p[2] * (1 - o)])


def wings_idle(c, t, p=0.0, amp=1.0, rate=0.2, open=0.0, flutter=0.0):
    """The folded wings at rest, breathing: a slow lift on the breath, the tips twitching now and then (flutter)."""
    br_ = math.sin(2 * math.pi * rate * t)
    for side, ph in (('r', 0.0), ('l', 0.7)):
        tw = flutter * max(0.0, math.sin(2 * math.pi * (0.9 * t + ph))) ** 3
        wing(c, t, side, open=open, raise_=amp * (1.5 * br_ + 1.0 * math.sin(2 * math.pi * 0.07 * t + ph)) + 5 * tw, tip=-4 * tw, elbow=2 * br_ * amp)


def wings_gait(c, t, p, amp=3.0, open=0.0, spread=0.0):
    """Wings through a gait: each swings with the opposite leg, a beat late (the tips counter-rolling), the elbows loose."""
    for side, ph in (('r', 0.0), ('l', 0.5)):
        s = math.sin(2 * math.pi * (p - ph - 0.12))
        wing(c, t, side, open=open, raise_=amp * s + spread, sweep=amp * 0.9 * math.cos(2 * math.pi * (p - ph - 0.12)), elbow=amp * 0.8 * s)


def act(L, beats, loop=False, extra=None):
    """br.act with the wings and the neck stretch: controls w_open (both) wr_/wl_ open raise sweep roll elbow tip sweep2; stretch (0..1)."""
    def hook(c, t, v):
        for side in ('r', 'l'):
            k = {}
            for nm in ('open', 'raise', 'sweep', 'roll', 'elbow', 'tip', 'sweep2'):
                val = v('w%s_%s' % (side, nm), t)
                if nm == 'open':
                    val += v('w_open', t)
                if nm == 'raise':
                    val += v('w_raise', t)
                if nm == 'sweep':
                    val += v('w_sweep', t)
                k['raise_' if nm == 'raise' else nm] = val
            wing(c, t, side, **k)
        s = v('stretch', t)
        if abs(s) > 1e-3:
            sn = 1 + 0.9 * s
            for b in ('neck', 'neck2'):
                c.key(b, 'scale', t, [1, 1, sn])
            c.key('head', 'scale', t, [1, 1, 1 / (sn * sn)])
        if extra:
            extra(c, t, v)
    c = br.act(N, L, beats, loop=loop, extra=hook)
    return c


# ------------------------------------------------------------------------------------------------------------------------ movement

def gait(length, bps, duty, lift, seq, **kw):
    wopen = kw.pop('wopen', 0.0)
    wamp = kw.pop('wamp', 3.0)
    wspread = kw.pop('wspread', 0.0)
    ex = kw.pop('extra', None)

    def extra(c, t, p):
        wings_gait(c, t, p, amp=wamp, open=wopen, spread=wspread)
        if ex:
            ex(c, t, p)
    return br.gait(N, length, bps, duty, lift, seq, extra=extra, **kw)


def movement():
    m = {}
    m['walk'] = gait(1.4, WALK, 0.62, 7, WALK_SEQ, drop=4, bob=1.0, roll=3, head_low=-6, tail_amp=5, tail_lift=3, spine=5)
    m['g_prowl'] = gait(1.4, WALK * 0.85, 0.62, 7, WALK_SEQ, drop=4, bob=0.8, roll=2, head_low=2, tail_amp=3, tail_lift=-1, spine=3)   # the walk's own build, slower
    m['g_trot'] = gait(1.0, WALK * 1.8, 0.5, 9, WALK_SEQ, drop=2, lean=3, bob=1.6, roll=3, head_low=0, tail_amp=3, tail_lift=5, spine=3, wamp=5)
    m['g_gallop'] = gait(0.9, 5.0, 0.45, 10, RUN_SEQ, drop=2, lean=7, bob=2.4, roll=2, head_low=8, tail_amp=2, tail_lift=8, flex=8, wopen=0.35, wamp=7)
    m['run'] = gait(0.75, 6.5, 0.4, 10, RUN_SEQ, drop=2, lean=10, bob=3.0, roll=1.5, head_low=12, tail_amp=1.5, tail_lift=10, flex=12, wopen=0.7, wamp=9)
    m['sprint'] = m['run']
    m['g_back'] = gait(1.4, WALK * 0.85, 0.62, 7, WALK_SEQ, back=True, drop=3, bob=0.8, roll=2, head_low=4, tail_amp=4, tail_lift=3, wopen=0.15)
    for name, d in (('g_strafe_l', -1), ('g_strafe_r', 1)):   # a blind thing side-stepping: low, the neck wavering after the sound it circles
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -18 * d + 6 * math.sin(2 * math.pi * p))
            c.add('neck2', 'rotation', t, 1, -10 * d)
            c.add('tail', 'rotation', t, 1, 8 * d)
        m[name] = gait(1.4, 0.4, 0.62, 8, WALK_SEQ, drop=3, bob=1.4, roll=4, head_low=6, tail_amp=6, tail_lift=3, extra=ex)
    for name, d in (('g_turn_l', -1), ('g_turn_r', 1)):
        def ex(c, t, p, d=d):
            c.add('chest', 'rotation', t, 1, 10 * d)
            c.add('neck', 'rotation', t, 1, 16 * d)
            c.add('neck2', 'rotation', t, 1, 10 * d)
            c.add('tail', 'rotation', t, 1, -10 * d)
        m[name] = gait(1.3, 0.5, 0.6, 7, WALK_SEQ, drop=2, bob=0.8, roll=2, tail_amp=6, extra=ex)
    for name, d in (('g_circle_l', -1), ('g_circle_r', 1)):   # circling: the head weaving low toward its prey, wings half-flared
        def ex(c, t, p, d=d):
            c.add('neck', 'rotation', t, 1, -22 * d + 10 * math.sin(4 * math.pi * p))
            c.add('neck2', 'rotation', t, 1, -12 * d)
            c.add('tail', 'rotation', t, 1, 12 * d)
        m[name] = gait(1.5, WALK, 0.64, 7, WALK_SEQ, drop=3, bob=1.0, roll=3, head_low=8, tail_amp=6, tail_lift=6, extra=ex, wopen=0.2)
    m['g_wade'] = gait(2.0, WALK * 0.7, 0.66, 14, WALK_SEQ, drop=-1, lean=-3, head_low=-8, tail_amp=6, tail_lift=12, wopen=0.4)
    return m


# ------------------------------------------------------------------------------------------------------------------------ idles
# A blind animal. Its idles are listening: the head weaving on the long neck, freezing toward a sound, the wings twitching at noises, the
# skin crawling with static. Never a statue.

def stretch(c, t, s):
    pass   # Khezu's stretching neck: a rock wyvern's neck does not


def idle_calm(c, t, p):
    """Listening: the head weaving slowly on the neck (an S), a long pause pointed at a sound, the weight shifting, the wings breathing and twitching."""
    shift = ease_keys([(0, 0), (2, 0.6), (4.5, 0.6), (6, -0.5), (8, -0.5), (9, 0)], t)
    yaw = ease_keys([(0, 0), (1.2, 26), (3.0, 26), (3.6, 4), (4.8, -22), (6.2, -22), (7.4, 8), (9, 0)], t)
    pit = ease_keys([(0, 0), (1.2, 8), (3.0, 12), (4.8, -4), (6.2, 4), (9, 0)], t)
    br_ = br.stand(N, c, t, crouch=3, shift=shift, bend=0.3 * yaw, arch=-2)
    br.look(N, c, t, yaw, pit + 1.5 * br_, roll=-yaw * 0.25)
    stretch(c, t, 0.22 * ease_keys([(0, 0), (2.8, 0), (3.2, 1), (3.8, 0), (9, 0)], t))
    br.tail_sway(N, c, t, 3.0, rate=0.12, lift=2)
    c.add('mouth', 'rotation', t, 0, 1.5 + 2 * max(0, br_))
    wings_idle(c, t, flutter=ease_keys([(0, 0), (2.6, 0), (3.0, 1), (3.6, 1), (4.0, 0), (9, 0)], t))


def idle_look(c, t, p):
    """A sound: the head whips round to it and freezes (the neck stretching toward it), then the other side, then down to the ground."""
    yaw = ease_keys([(0, 0), (0.4, 52), (2.2, 52), (2.7, 0), (4.4, 0), (4.8, -56), (6.4, -56), (7.0, 0), (8, 0)], t)
    pit = ease_keys([(0, 0), (0.4, 6), (2.2, 10), (2.7, 0), (4.8, 0), (5.2, -14), (6.4, -22), (7.0, 0)], t)
    br.stand(N, c, t, crouch=ease_keys([(0, 3), (0.4, 5), (2.2, 5), (2.7, 3), (4.4, 3), (4.8, 6), (6.4, 6), (7, 3)], t), bend=0.4 * yaw, arch=-3)
    br.look(N, c, t, yaw, pit, roll=-yaw * 0.2)
    stretch(c, t, 0.45 * ease_keys([(0, 0), (0.5, 1), (2.2, 1), (2.7, 0), (4.8, 0), (5.2, 1), (6.4, 1), (7, 0)], t))
    c.add('mouth', 'rotation', t, 0, 10 * ease_keys([(0, 0), (0.5, 1), (2.0, 1), (2.6, 0), (5.2, 1), (6.2, 1), (6.8, 0)], t))
    br.tail_sway(N, c, t, 3, lift=3)
    wings_idle(c, t, flutter=ease_keys([(0, 0), (0.3, 1), (2.2, 1), (2.7, 0), (4.8, 1), (6.4, 1), (7, 0)], t))


def idle_sniff(c, t, p):
    down = ease_keys([(0, 0), (1.2, 1), (4.8, 1), (6, 0)], t)
    br.stand(N, c, t, crouch=5 * down, lean=6 * down, arch=10 * down, bend=14 * math.sin(2 * math.pi * 0.3 * t) * down)
    sw = 20 * math.sin(2 * math.pi * 0.3 * t) * (1 if 1.4 < t < 4.6 else 0)
    br.look(N, c, t, sw, -38 * down + 3 * math.sin(2 * math.pi * 3 * t) * down)
    stretch(c, t, 0.4 * down)
    c.add('mouth', 'rotation', t, 0, 4 * max(0, math.sin(2 * math.pi * 3 * t)) * down)
    br.tail_sway(N, c, t, 5, rate=0.3, lift=8 * down)
    wings_idle(c, t, amp=1.5)


def idle_shake(c, t, p):
    """Shaking the static off: the wings fly half open and the whole body shudders in a wave from the nose to the tail fan."""
    env = ease_keys([(0, 0), (0.5, 0), (0.7, 1), (1.6, 1), (2.0, 0)], t)
    br.stand(N, c, t, crouch=3 + 2 * env)
    for k, (b, lag) in enumerate((('head', 0), ('neck2', 0.04), ('neck', 0.08), ('chest', 0.14), ('body', 0.2), ('pelvis', 0.26),
                                  ('tail', 0.32), ('tail_b', 0.37), ('tail2', 0.42), ('tail2_b', 0.47))):
        e = ease_keys([(0, 0), (0.5 + lag, 0), (0.7 + lag, 1), (1.6 + lag, 1), (2.0 + lag, 0)], t)
        c.add(b, 'rotation', t, 2, (14 if k < 3 else 8 if k < 6 else 14) * math.sin(2 * math.pi * 4.2 * (t - lag)) * e)
        c.add(b, 'rotation', t, 1, (5 if k < 6 else 12) * math.sin(2 * math.pi * 4.2 * (t - lag) + 1.2) * e)
    for side in ('r', 'l'):
        sg = 1 if side == 'r' else -1
        wing(c, t, side, open=0.55 * env, raise_=10 * env + 14 * env * math.sin(2 * math.pi * 4.2 * t + (0 if side == 'r' else 0.4)),
             tip=8 * env * math.sin(2 * math.pi * 4.2 * t + 1.0))
    br.look(N, c, t, 0, -4)
    c.add('mouth', 'rotation', t, 0, 6 * env)


def idle_breathe(c, t, p):      # fight: crouched, wings half-flared, panting, the neck coiled in an S, static shivering along its back
    br_ = br.stand(N, c, t, crouch=9, breathe=2, rate=2, lean=3, arch=12)
    br.look(N, c, t, 6 * math.sin(2 * math.pi * 0.35 * t), -4 + 2 * br_)
    c.add('neck', 'rotation', t, 0, 14)
    c.add('neck2', 'rotation', t, 0, -22)
    c.add('mouth', 'rotation', t, 0, 8 + 5 * max(0, -br_))
    br.tail_sway(N, c, t, 3, rate=0.5, lift=10)
    for k, b in enumerate(('chest', 'body', 'pelvis')):
        c.add(b, 'rotation', t, 2, 1.6 * math.sin(2 * math.pi * 9 * t - k))
    for side, ph in (('r', 0), ('l', 0.5)):
        wing(c, t, side, open=0.35 + 0.05 * br_, raise_=6 + 3 * math.sin(2 * math.pi * 0.9 * t + ph), elbow=-4)


def idle_coil(c, t, p):         # fight: the cobra's sway: the neck drawn back in a tight S and weaving, the head cocked, the wings out and trembling
    sw = math.sin(2 * math.pi * 0.45 * t)
    br.stand(N, c, t, crouch=8, shift=0.6 * sw, breathe=1.6, rate=1.8, arch=14, bend=10 * sw)
    br.look(N, c, t, 22 * sw, -2 + 4 * math.cos(2 * math.pi * 0.9 * t), roll=-10 * sw)
    c.add('neck', 'rotation', t, 0, 18)
    c.add('neck2', 'rotation', t, 0, -34)
    c.add('head', 'rotation', t, 0, 14)
    c.add('mouth', 'rotation', t, 0, 10 + 4 * math.sin(2 * math.pi * 3 * t))
    br.tail_sway(N, c, t, 6, rate=0.45, lift=8)
    for side, ph in (('r', 0), ('l', 0.6)):
        wing(c, t, side, open=0.55, raise_=14 + 4 * math.sin(2 * math.pi * 6 * t + ph), elbow=-6, tip=-8)


def idle_lash(c, t, p):         # fight: the tail fan lashing in big travelling waves, the spine answering, wings flicking
    br.stand(N, c, t, crouch=6, breathe=1.5, rate=1.6, bend=-10 * math.sin(2 * math.pi * 0.9 * t), arch=6)
    for i, b in enumerate(N.tail):
        c.add(b, 'rotation', t, 1, 9 * (1 + 0.35 * i) * math.sin(2 * math.pi * 0.9 * t - i * 0.55))
        c.add(b, 'rotation', t, 0, 7 if i == 0 else 3)
    c.add('chest', 'rotation', t, 1, -5 * math.sin(2 * math.pi * 0.9 * t))
    br.look(N, c, t, 5 * math.sin(2 * math.pi * 0.9 * t), -6)
    c.add('mouth', 'rotation', t, 0, 6)
    for side, ph in (('r', 0), ('l', 0.5)):
        wing(c, t, side, open=0.25, raise_=8 * max(0, math.sin(2 * math.pi * 0.9 * t + 3 * ph)))


def idles():
    return {'idle': br.idle(N, 9.0, idle_calm), 'g_idle_look': br.idle(N, 7.4, idle_look), 'g_idle_sniff': br.idle(N, 6.4, idle_sniff),
            'g_idle_shake': br.idle(N, 2.6, idle_shake), 'g_idle_breathe': br.idle(N, 3.4, idle_breathe), 'g_idle_paw': br.idle(N, 4.4, idle_coil),
            'g_idle_lash': br.idle(N, 3.4, idle_lash)}


def idles2():
    def stretch_wings(c, t, p):   # the long stretch: both wings spread wide and shaken out, the neck reaching up, a wide yawn
        s = ease_keys([(0, 0), (1.0, 1), (3.0, 1), (3.8, 0)], t)
        br.stand(N, c, t, crouch=-1 * s, lean=-3 * s, arch=-8 * s)
        br.look(N, c, t, 0, 20 * s + 14 * ease_keys([(0, 0), (1.6, 0), (2.2, 1), (2.8, 0)], t))
        stretch(c, t, 0.5 * s)
        c.add('mouth', 'rotation', t, 0, 60 * ease_keys([(0, 0), (1.5, 0), (2.0, 1), (2.6, 1), (3.0, 0)], t))
        for side, ph in (('r', 0), ('l', 0.3)):
            wing(c, t, side, open=s, raise_=18 * s + 6 * s * math.sin(2 * math.pi * 1.4 * t + ph), sweep=-10 * s)
        br.tail_sway(N, c, t, 4, rate=0.4, lift=6 * s)

    def listen(c, t, p):    # a sound far off: it freezes, the head rising and cocked, the neck stretching toward it, wings quivering
        s = ease_keys([(0, 0), (0.3, 1), (3.0, 1), (3.6, 0)], t)
        br.stand(N, c, t, crouch=-1 * s, breathe=0.3, arch=-6 * s)
        br.look(N, c, t, ease_keys([(0, 0), (0.3, 24), (1.5, 24), (1.8, -22), (3.0, -22), (3.6, 0)], t), 14 * s, roll=16 * s)
        stretch(c, t, 0.35 * s)
        for side, ph in (('r', 0), ('l', 0.5)):
            wing(c, t, side, open=0.12 * s, raise_=3 * math.sin(2 * math.pi * 7 * t + ph) * s)
        br.tail_sway(N, c, t, 2, lift=6)

    def yawn(c, t, p):
        s = ease_keys([(0, 0), (0.8, 1), (2.2, 1), (2.8, 0)], t)
        br.stand(N, c, t, crouch=2, arch=-6 * s)
        br.look(N, c, t, 0, 24 * s)
        c.add('mouth', 'rotation', t, 0, 74 * s)
        stretch(c, t, 0.3 * s)
        br.tail_sway(N, c, t, 4, lift=4)
        wings_idle(c, t, open=0.3 * s)

    def sway(c, t, p):      # fight: side to side on its short legs, head weaving, eyes (such as they are) locked
        sw = math.sin(2 * math.pi * 0.5 * t)
        br.stand(N, c, t, crouch=8, shift=0.8 * sw, breathe=1.8, rate=1.8, bend=12 * sw, arch=8)
        br.look(N, c, t, -14 * sw, -6)
        c.add('mouth', 'rotation', t, 0, 8)
        br.tail_sway(N, c, t, 8, rate=0.5, lift=10)
        for side, ph in (('r', 0), ('l', 0.5)):
            wing(c, t, side, open=0.3, raise_=6 * math.sin(2 * math.pi * 0.5 * t + 3 * ph))

    def hiss(c, t, p):      # fight: the head thrust out low on a stretched neck, jaws wide, a rattling hiss, the wings half-open
        h = ease_keys([(0, 0), (0.4, 1), (2.4, 1), (2.9, 0)], t)
        br.stand(N, c, t, crouch=7 * h, lean=5 * h, arch=16 * h, bend=8 * h)
        c.add('mouth', 'rotation', t, 0, 56 * h + 4 * math.sin(2 * math.pi * 9 * t) * h)
        br.look(N, c, t, 0, -14 * h)
        stretch(c, t, 0.55 * h)
        br.tail_sway(N, c, t, 3, rate=0.8, lift=16 * h)
        for side, ph in (('r', 0), ('l', 0.4)):
            wing(c, t, side, open=0.5 * h, raise_=12 * h, tip=-6 * h)

    def crackle(c, t, p):   # fight: static runs through it: a shiver from the chest to the tail fan, wings lifted and trembling
        br.stand(N, c, t, crouch=6, breathe=1.6, rate=1.6, arch=10)
        shiver = ease_keys([(0, 0), (0.8, 0), (1.0, 1), (2.2, 1), (2.6, 0), (4.0, 0)], t)
        for k, b in enumerate(('chest', 'body', 'pelvis', 'tail', 'tail_b', 'tail2', 'tail2_b')):
            c.add(b, 'rotation', t, 2, 4 * math.sin(2 * math.pi * 11 * t - k * 0.8) * shiver)
        br.look(N, c, t, 5 * math.sin(2 * math.pi * 0.3 * t), -2 + 6 * shiver)
        c.add('mouth', 'rotation', t, 0, 6 + 18 * shiver)
        for side, ph in (('r', 0), ('l', 0.3)):
            wing(c, t, side, open=0.4 + 0.3 * shiver, raise_=10 + 12 * shiver + 3 * shiver * math.sin(2 * math.pi * 12 * t + ph))
        for i, b in enumerate(N.tail):
            c.add(b, 'rotation', t, 0, (14, 10, 8, 6, 4)[i])

    return {'g_idle_stretch': br.idle(N, 3.8, stretch_wings), 'g_idle_listen': br.idle(N, 3.6, listen), 'g_idle_yawn': br.idle(N, 2.8, yawn),
            'g_idle_rain': br.idle(N, 2.6, idle_shake), 'g_idle_sway': br.idle(N, 4.0, sway), 'g_idle_hiss': br.idle(N, 3.0, hiss),
            'g_idle_coil': br.idle(N, 4.0, crackle)}


# ------------------------------------------------------------------------------------------------------------------------ the world, reactions, the Hunt

SIDE = dict(rootroll=80, rootx=-16, rooty=6)


def environment():
    e = {}
    e['g_fall'] = act(1.0, {'crouch': B((0, -3)), 'lean': B((0, -4), (0.5, -7), (1, -4)), 'lh_y': B((0, 8)), 'rh_y': B((0, 8)), 'lh_z': B((0, -6)),
                            'rh_z': B((0, -6)), 'tailp': B((0, 18), (0.5, 24), (1, 18)), 'neck': B((0, -10)), 'jaw': B((0, 20)),
                            'arch': B((0, -10), (0.5, -14), (1, -10)), 'w_open': B((0, 0.9)), 'w_raise': B((0, 26), (0.5, 34), (1, 26))}, loop=True)
    e['g_land'] = act(0.9, {'crouch': B((0, 0), (0.08, 14), (0.35, 6), (0.8, 0)), 'lean': B((0, 0), (0.08, 8), (0.8, 0)),
                            'arch': B((0, 0), (0.08, 14), (0.4, 4), (0.8, 0)), 'neck': B((0, 0), (0.08, 20), (0.3, -8), (0.8, 0)),
                            'tailp': B((0, 0), (0.08, -14), (0.3, 10), (0.8, 0)),
                            'w_open': B((0, 0.9), (0.08, 0.9), (0.6, 0)), 'w_raise': B((0, 26), (0.08, 8), (0.6, 0))})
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
            'w_open': B((0, 0), (0.08, 0.7), (L - 0.15, 0)), 'w_raise': B((0, 0), (0.08, 20), (L - 0.15, 0))}


def reactions():
    r = {}
    for s in ('front', 'left', 'right', 'rear'):
        r['g_flinch_' + s] = act(0.9, flinch(s))
    r['g_flinch'] = r['g_flinch_front']
    r['g_head_toss'] = act(1.0, {'neck': B((0, 0), (0.1, -34), (0.4, -10), (0.9, 0)), 'hroll': B((0, 0), (0.4, 0), (0.5, 16), (0.6, -16), (0.7, 0)),
                                 'jaw': B((0, 0), (0.1, 44), (0.9, 0)), 'lean': B((0, 0), (0.1, -8), (0.9, 0)), 'crouch': B((0, 0), (0.15, 4), (0.9, 0)),
                                 'stretch': B((0, 0), (0.1, 0.5), (0.4, 0.1), (0.9, 0))})
    r['g_break_reel'] = act(2.0, {'lean': B((0, 0), (0.15, -16), (0.7, -8), (1.1, 10), (1.9, 0)), 'neck': B((0, 0), (0.15, -36), (1.1, 30), (1.9, 0)),
                                  'jaw': B((0, 0), (0.12, 60), (0.8, 40), (1.0, 10), (1.9, 0)), 'hipz': B((0, 0), (0.4, 8), (1.9, 0)),
                                  'arch': B((0, 0), (0.15, -14), (1.1, 16), (1.9, 0)),
                                  'tail': B((0, 0), (0.3, 18), (0.6, -18), (0.9, 10), (1.2, 0)), 'tailp': B((0, 0), (0.2, 20), (1.9, 0)),
                                  'hroll': B((0, 0), (1.2, 0), (1.32, 16), (1.44, -16), (1.56, 0)),
                                  'w_open': B((0, 0), (0.15, 0.9), (1.1, 0.6), (1.9, 0)), 'w_raise': B((0, 0), (0.15, 30), (1.0, 10), (1.9, 0))})
    sway = [(0.15 + k * 0.32, (14 if k % 2 == 0 else -14)) for k in range(7)]
    r['g_stagger'] = act(2.6, {'roll': B((0, 0), *sway, (2.45, 0)), 'shift': B((0, 0), *[(t, v / 14 * 0.8) for t, v in sway], (2.45, 0)),
                               'neck': B((0, 0), (0.2, 28), (2.3, 24), (2.5, 0)), 'jaw': B((0, 0), (0.2, 24), (2.4, 0)),
                               'yaw': B((0, 0), *[(t + 0.1, -v) for t, v in sway], (2.5, 0)), 'crouch': B((0, 0), (0.2, 6), (2.4, 0)),
                               'bend': B((0, 0), *[(t + 0.05, v * 0.8) for t, v in sway], (2.5, 0)),
                               'tail': B((0, 0), *[(t + 0.2, v) for t, v in sway], (2.6, 0)),
                               'w_open': B((0, 0), (0.3, 0.5), (2.2, 0.5), (2.5, 0)), 'wr_raise': B((0, 0), *[(t, 14 + v) for t, v in sway], (2.5, 0)),
                               'wl_raise': B((0, 0), *[(t, 14 - v) for t, v in sway], (2.5, 0))})
    fall = 0.55
    sr, sx, sy = SIDE['rootroll'], SIDE['rootx'], SIDE['rooty']
    r['g_knockdown'] = act(1.4, {'crouch': B((0, 0), (0.25, 6), (fall, 3)),
                                 'rootroll': B((0, 0), (0.25, 10), (fall, sr + 6), (fall + 0.15, sr - 3), (fall + 0.3, sr)),
                                 'rootx': B((0, 0), (fall, sx)), 'rooty': B((0, 0), (fall, sy)),
                                 'neck': B((0, 0), (0.2, -20), (fall, 10), (fall + 0.12, -14), (fall + 0.3, 6)), 'jaw': B((0, 0), (0.2, 50), (fall + 0.1, 20)),
                                 'tail': B((0, 0), (fall, -20), (fall + 0.2, 10), (1.4, 4)), 'lh_j0': B((0, 0), (fall, -30)), 'rh_j0': B((0, 0), (fall, -45)),
                                 'w_open': B((0, 0), (0.25, 1), (1.4, 0.7)), 'w_raise': B((0, 0), (0.25, 30), (fall, 10))})
    kick = lambda ph, L: [(i * L / 6, (-50 if (i + ph) % 2 == 0 else -15)) for i in range(7)]
    flail = lambda ph, L, a: [(i * L / 6, (a if (i + ph) % 2 == 0 else -a * 0.3)) for i in range(7)]
    r['g_down_struggle'] = act(2.4, {'crouch': B((0, 3)), 'rootroll': B((0, sr)), 'rootx': B((0, sx)),
                                     'rooty': B((0, sy), (0.6, sy + 1.5), (1.2, sy), (1.8, sy + 1.5), (2.4, sy)),
                                     'neck': B((0, 4), (0.7, -18), (1.2, 2), (1.9, -10), (2.4, 4)), 'jaw': B((0, 20), (0.7, 44), (1.2, 16), (2.4, 20)),
                                     'tail': B((0, 4), (0.6, 22), (1.2, -10), (1.8, 18), (2.4, 4)),
                                     'lh_j0': B(*kick(0, 2.4)), 'rh_j0': B(*kick(1, 2.4)), 'w_open': B((0, 0.8)),
                                     'wr_raise': B(*flail(0, 2.4, 40)), 'wl_raise': B(*flail(1, 2.4, 40))}, loop=True)
    up = 1.1
    r['g_get_up'] = act(2.0, {'rootroll': B((0, sr), (0.4, sr + 4), (up, 0)), 'rootx': B((0, sx), (up, 0)),
                              'rooty': B((0, sy), (up * 0.6, sy + 6), (up, 0)), 'crouch': B((0, 3), (up, 10), (up + 0.3, 2), (1.85, 0)),
                              'neck': B((0, 4), (0.4, -24), (up, 20), (up + 0.25, -6), (1.85, 0)),
                              'hroll': B((0, 0), (up + 0.2, 0), (up + 0.32, 14), (up + 0.44, -14), (up + 0.56, 0)), 'tail': B((0, 4), (up, -10), (2.0, 0)),
                              'w_open': B((0, 0.8), (up, 0.9), (1.8, 0)), 'w_raise': B((0, 0), (0.5, 24), (up, 30), (1.8, 0))})
    df = 1.3
    r['g_death'] = act(3.4, {'crouch': B((0, 0), (0.6, 3), (df, 8)), 'neck': B((0, 0), (0.3, -30), (0.8, -24), (df, 16), (df + 0.15, -6), (df + 0.35, 10), (3.4, 16)),
                             'jaw': B((0, 0), (0.3, 60), (0.9, 40), (df, 20), (2.8, 26), (3.0, 12), (3.4, 18)), 'lean': B((0, 0), (0.3, -10), (df, 12)),
                             'rootroll': B((0, 0), (df - 0.3, 14), (df, sr + 6), (df + 0.15, sr - 3), (df + 0.3, sr)),
                             'rootx': B((0, 0), (df - 0.3, -8), (df, sx)), 'rooty': B((0, 0), (df, sy)),
                             'tail': B((0, 0), (df, -16), (df + 0.25, 8), (3.4, 4)), 'chest': B((0, 0), (2.5, 0), (2.8, -5), (3.1, 1), (3.4, 0)),
                             'lh_j0': B((0, 0), (df, -30)), 'rh_j0': B((0, 0), (df + 0.1, -40)),
                             'w_open': B((0, 0), (0.4, 1), (3.4, 1)), 'w_raise': B((0, 0), (0.4, 40), (df, 14), (3.4, -6))})
    return r


def roar(H, L, rear=1.0):
    """Its roar: it gathers low, then rears, the wings thrown wide and shaken, the neck stretching to the sky, jaws wide, the static crackling."""
    end = H + (L - H) * 0.6
    trem = [(H + k * 0.06, (5 if k % 2 == 0 else -5)) for k in range(int((end - H) / 0.06))]
    wob = [(H + k * 0.1, (10 if k % 2 == 0 else -4)) for k in range(int((end - H) / 0.1))]
    return {'crouch': B((0, 0), (H - 0.6, 8), (H - 0.1, -2 * rear), (end, -2 * rear), (L - 0.3, 0)),
            'rear': B((0, 0), (H - 0.6, 0), (H - 0.1, 22 * rear), (end, 20 * rear), (L - 0.3, 0)),
            'arch': B((0, 0), (H - 0.6, 14), (H - 0.1, -20), (end, -16), (L - 0.3, 0)),
            'neck': B((0, 0), (H - 0.6, 34), (H - 0.1, -40 * rear), (end, -36 * rear), (L - 0.3, 0)),
            'head': B((0, 0), (H - 0.6, 10), (H - 0.1, -14 * rear), (end, -12 * rear), (end + 0.3, 6), (L - 0.2, 0)),
            'stretch': B((0, 0), (H - 0.6, 0), (H - 0.05, 0.9), (end, 0.8), (end + 0.3, 0), (L, 0)),
            'jaw': B((0, 0), (H - 0.6, 6), (H - 0.05, 66), (end, 62), (end + 0.25, 8), (L - 0.2, 0)), 'hroll': B((0, 0), *trem, (end + 0.05, 0)),
            'tailp': B((0, 0), (H - 0.6, -4), (H, 30), (end, 26), (L - 0.3, 0)),
            'tail': B((0, 0), *[(H + k * 0.4, (14 if k % 2 == 0 else -14)) for k in range(int((end - H) / 0.4))], (end + 0.2, 0)),
            'w_open': B((0, 0), (H - 0.6, 0), (H - 0.15, 1), (end, 1), (end + 0.4, 0), (L, 0)),
            'w_raise': B((0, 0), (H - 0.6, 0), (H - 0.1, 36 * rear), *wob, (end + 0.3, 12), (L, 0))}


def hunt():
    h = {}
    for leg, nm in (('lh', 'g_limp_hind_l'), ('rh', 'g_limp_hind_r')):
        h[nm] = gait(1.8, WALK * 0.8, 0.64, 7, WALK_SEQ, limp=leg, drop=7, head_low=8, roll=5, bob=1.0, tail_amp=5)

    def droop(sideb):      # a wing hurt: it hangs open and dragging on that side, the other folded
        def ex(c, t, p):
            wing(c, t, sideb, open=0.6, raise_=-8, elbow=-8, tip=-6)
            c.add('chest', 'rotation', t, 2, -4 if sideb == 'r' else 4)
        return ex
    for side, nm in (('l', 'g_limp_fore_l'), ('r', 'g_limp_fore_r')):
        h[nm] = br.gait(N, 1.8, WALK * 0.8, 0.64, 7, WALK_SEQ, drop=7, head_low=8, roll=4, bob=1.0, tail_amp=5, extra=droop(side))
    h['g_limp_run'] = gait(0.9, WALK * 1.8, 0.5, 9, WALK_SEQ, limp='rh', drop=7, lean=4, head_low=8, roll=5, bob=2, tail_amp=4, wopen=0.2)
    h['g_limp_heavy'] = gait(2.2, WALK * 0.6, 0.66, 6, WALK_SEQ, limp='rh', drop=8, head_low=14, roll=6, bob=1.2, tail_amp=2, tail_lift=-8)

    def bleed(c, t, p):
        br_ = br.stand(N, c, t, crouch=8, shift=-0.7, breathe=2.4, rate=1.8, arch=10, bend=-8)
        br.look(N, c, t, 8 * math.sin(2 * math.pi * 0.2 * t), -14 + 3 * br_)
        c.add('mouth', 'rotation', t, 0, 10 + 6 * max(0, -br_))
        br.tail_sway(N, c, t, 1.5, rate=0.12, lift=-6)
        wings_idle(c, t, amp=2, open=0.18)
    h['g_bleed_idle'] = br.idle(N, 4.0, bleed)

    def exhausted(c, t, p):   # spent: head hanging, panting, the wings drooping open on the ground
        br_ = br.stand(N, c, t, crouch=10, breathe=3.0, rate=2.6, lean=6, arch=-10)
        br.look(N, c, t, 4 * math.sin(2 * math.pi * 0.15 * t), -30 + 4 * br_)
        c.add('mouth', 'rotation', t, 0, 22 + 10 * max(0, -br_))
        br.tail_sway(N, c, t, 1.0, rate=0.1, lift=-14)
        for side in ('r', 'l'):
            wing(c, t, side, open=0.4, raise_=-6, elbow=-4)
    h['g_exhausted'] = br.idle(N, 4.4, exhausted)
    h['g_flee_start'] = act(1.6, {'neck': B((0, 0), (0.3, -24), (0.8, -18), (1.1, 16)), 'jaw': B((0, 0), (0.3, 50), (0.9, 30), (1.1, 6)),
                                  'yaw': B((0, 0), (1.0, 0), (1.5, 34)), 'twist': B((0, 0), (1.0, 0), (1.5, 20)), 'tail': B((0, 0), (1.0, 0), (1.6, -22)),
                                  'crouch': B((0, 0), (0.9, 5), (1.5, 2)), 'bend': B((0, 0), (1.0, 0), (1.5, 18)),
                                  'w_open': B((0, 0), (0.3, 0.9), (1.0, 0.4), (1.6, 0.2)), 'w_raise': B((0, 0), (0.3, 30), (1.6, 8))})
    h['g_sleep'] = sleep_clip()
    pose0 = sleep_pose()
    h['g_rest_down'] = act(2.4, {k: B((0, 0), (0.6, v * 0.3), (2.2, v), (2.4, v)) for k, v in pose0.items()})
    h['g_wake'] = act(1.6, {k: B((0, v), (0.3, v), (1.4, 0), (1.6, 0)) for k, v in pose0.items()} | {
        'hroll': B((0, 0), (1.0, 0), (1.12, 14), (1.24, -14), (1.36, 0)), 'w_open': B((0, 0), (0.3, 0), (0.8, 0.5), (1.5, 0))})
    h['g_alert'] = act(1.6, {'neck': B((0, 0), (0.2, -18), (1.2, -14), (1.5, 0)), 'yaw': B((0, 0), (0.2, 26), (1.2, 22), (1.5, 0)),
                             'crouch': B((0, 0), (0.2, 4), (1.3, 4), (1.5, 0)), 'arch': B((0, 0), (0.2, 12), (1.3, 12), (1.5, 0)),
                             'stretch': B((0, 0), (0.2, 0.4), (1.2, 0.4), (1.5, 0)), 'w_open': B((0, 0), (0.2, 0.3), (1.2, 0.3), (1.5, 0)),
                             'tailp': B((0, 0), (0.3, 12), (1.4, 0))})
    h['g_enrage_roar'] = act(3.0, roar(1.1, 3.0))
    h['g_last_stand'] = act(3.0, roar(1.1, 3.0, rear=1.5))
    return h


def sleep_pose():
    """Curled on the ground like a roosting bird: the legs folded under it, the body down on them, the wings drawn over its back, the neck
    laid back along its flank with the head tucked under a wing, the tail curled round."""
    return {'crouch': 17, 'lean': 2, 'neck': 26, 'yaw': -48, 'bend': -20, 'curl': -6, 'tail': 56, 'tailp': -10, 'jaw': 1}


def sleep_clip():
    L = 12.0
    pose = sleep_pose()
    beats = {k: B((0, v), (L, v)) for k, v in pose.items()}
    beats['b:chest:x'] = B(*[(i * L / 6, 2.0 if i % 2 else -1.0) for i in range(7)])
    beats['b:body:x'] = B(*[(i * L / 6 + 0.3, 1.2 if i % 2 else -0.6) for i in range(7)])
    beats['b:tail2_b:y'] = B((0, 0), (3, 14), (6, 0), (9, 14), (L, 0))
    beats['wr_raise'] = B((0, 0), (3.0, 0), (3.1, 6), (3.3, 0), (L, 0))
    beats['wl_raise'] = B((0, 0), (7.4, 0), (7.5, 6), (7.7, 0), (L, 0))
    beats['jaw'] = B((0, 1), (7.0, 1), (7.3, 6), (7.6, 1), (L, 1))
    beats['yaw'] = B((0, -48), (5.0, -48), (5.6, -40), (6.4, -48), (L, -48))
    return act(L, beats, loop=True)


def hurt2():
    """A part's own break, a trip at speed."""
    h = {}
    h['g_break_head'] = act(2.0, {   # the head struck through: wrenched up, then shaken hard, wings flung wide
        'neck': B((0, 0), (0.1, -40), (0.5, 20), (0.8, -10), (1.8, 0)),
        'hroll': B((0, 0), *[(0.5 + i * 0.08, 20 if i % 2 else -20) for i in range(10)], (1.4, 0)),
        'jaw': B((0, 0), (0.1, 66), (1.0, 20), (1.8, 0)), 'crouch': B((0, 0), (0.2, 8), (1.8, 0)), 'lean': B((0, 0), (0.1, -10), (0.6, 10), (1.8, 0)),
        'arch': B((0, 0), (0.1, -14), (0.6, 14), (1.8, 0)), 'w_open': B((0, 0), (0.1, 1), (1.4, 0.6), (1.9, 0)), 'w_raise': B((0, 0), (0.1, 36), (1.4, 10), (1.9, 0)),
        'stretch': B((0, 0), (0.1, 0.5), (0.6, 0), (1.8, 0))})
    h['g_break_tail_tip'] = act(2.8, {   # the tail fan cut off: it spins after the stump, snapping, then a furious roar
        'rootyaw': B((0, 0), (0.2, 0), (0.9, 200), (1.5, 360), (2.6, 360)),
        'yaw': B((0, 0), (0.2, 60), (1.4, 60), (1.8, 0)), 'bend': B((0, 0), (0.2, 26), (1.4, 26), (1.8, 0)),
        'neck': B((0, 0), (0.2, 20), (1.4, 20), (1.8, -26), (2.5, -22), (2.8, 0)),
        'jaw': B((0, 0), (0.4, 50), (0.6, 0), (0.9, 50), (1.1, 0), (1.8, 60), (2.5, 56), (2.8, 0)), 'tail': B((0, 0), (0.2, -40), (1.4, -40), (2.0, 0)),
        'crouch': B((0, 0), (0.2, 7), (1.5, 7), (2.6, 0)), 'lean': B((0, 0), (1.5, 0), (1.8, -12), (2.5, -10), (2.8, 0)),
        'w_open': B((0, 0), (0.3, 0.7), (1.5, 0.5), (1.8, 1), (2.5, 1), (2.8, 0)), 'w_raise': B((0, 0), (1.8, 30), (2.5, 24), (2.8, 0))})
    h['g_trip'] = act(2.4, {   # a leg gives at speed: it pitches onto its chest and skids, wings flung out to catch it, then scrambles up
        'lean': B((0, 0), (0.2, 8), (0.5, 12), (1.6, 10), (2.2, 0)), 'crouch': B((0, 0), (0.25, 12), (1.6, 12), (2.1, 0)),
        'rootz': B((0, 0), (0.6, -30), (2.2, 0)), 'neck': B((0, 0), (0.3, -30), (0.6, -20), (1.6, -22), (2.2, 0)), 'jaw': B((0, 0), (0.3, 50), (1.6, 20), (2.2, 0)),
        'tailp': B((0, 0), (0.3, 40), (1.0, 20), (2.2, 0)), 'lh_y': B((0, 0), (1.4, 0), (1.6, 8), (1.8, 0)), 'rh_y': B((0, 0), (1.6, 0), (1.8, 8), (2.0, 0)),
        'w_open': B((0, 0), (0.2, 1), (1.7, 0.8), (2.2, 0)), 'w_raise': B((0, 0), (0.2, 12), (1.6, -6), (2.2, 0))})
    return h


def world2():
    """Reactions to the world (BeastReact): water shaken off, a startle, a rival, a kill, a drink, hot ground, a loud blast."""
    e = {}
    e['g_shake_water'] = br.idle(N, 2.6, idle_shake)
    e['g_startle'] = act(1.5, {   # caught unaware: a jump sideways, landing low, wings flung open, a hiss
        'rooty': B((0, 0), (0.05, 0), (0.22, 18), (0.42, 0)), 'rootx': B((0, 0), (0.05, 0), (0.42, -20), (1.4, 0)),
        'rootyaw': B((0, 0), (0.42, 30), (1.4, 0)), 'crouch': B((0, 0), (0.05, -4), (0.42, 12), (1.2, 8), (1.5, 0)),
        'jaw': B((0, 0), (0.42, 50), (1.2, 36), (1.5, 0)), 'tailp': B((0, 0), (0.3, 30), (1.2, 26), (1.5, 0)), 'neck': B((0, 0), (0.42, -10), (1.5, 0)),
        'arch': B((0, 0), (0.1, -10), (0.42, 26), (1.2, 22), (1.5, 0)), 'bend': B((0, 0), (0.42, -20), (1.2, -16), (1.5, 0)),
        'w_open': B((0, 0), (0.1, 1), (1.2, 0.8), (1.5, 0)), 'w_raise': B((0, 0), (0.1, 30), (0.42, 40), (1.2, 20), (1.5, 0))})
    e['g_sonic_reel'] = act(2.4, {   # a blast: it cringes, head down and shaking, the wings clamped over its head
        'crouch': B((0, 0), (0.12, 10), (1.9, 8), (2.3, 0)), 'neck': B((0, 0), (0.12, 18), (1.9, 16), (2.2, -16), (2.4, 0)),
        'hroll': B((0, 0), *[(0.2 + i * 0.09, 18 if i % 2 else -18) for i in range(18)], (1.9, 0)),
        'jaw': B((0, 0), (0.1, 40), (0.5, 20), (2.0, 10), (2.2, 50), (2.4, 0)), 'arch': B((0, 0), (0.12, 22), (1.9, 18), (2.3, 0)),
        'w_open': B((0, 0), (0.15, 0.6), (1.9, 0.6), (2.3, 0)), 'w_raise': B((0, 0), (0.15, 70), (1.9, 70), (2.3, 0)), 'w_sweep': B((0, 0), (0.15, -40), (1.9, -40), (2.3, 0))})
    up = [(0, 0), (0.6, 1), (2.8, 1), (3.4, 0)]
    e['g_turf_threat'] = act(3.4, {   # a rival: side-on, wings wide, neck drawn back, a long hiss
        'crouch': B(*[(t, 5 * v) for t, v in up]), 'arch': B(*[(t, 20 * v) for t, v in up]), 'bend': B(*[(t, -14 * v) for t, v in up]),
        'yaw': B((0, 0), (0.5, 30), (2.8, 30), (3.3, 0)), 'neck': B(*[(t, 16 * v) for t, v in up]),
        'jaw': B((0, 0), (0.8, 0), (1.0, 40), (2.6, 40), (3.0, 0)), 'tailp': B(*[(t, 30 * v) for t, v in up]),
        'w_open': B(*[(t, 0.95 * v) for t, v in up]), 'w_raise': B(*[(t, 24 * v) for t, v in up])})
    e['g_victory'] = act(4.4, roar(1.2, 4.4) | {'yaw': B((0, 0), (0.8, 30), (1.4, 0))})   # its prey down: a shrieking roar
    e['g_eat'] = act(4.4, {   # it tears at a kill: head down on a stretched neck, wings mantled over it, wrenching back, chewing
        'crouch': B((0, 0), (0.6, 7), (4.0, 7), (4.4, 0)), 'lean': B((0, 0), (0.6, 9), (4.0, 9), (4.4, 0)),
        'neck': B((0, 0), (0.6, 24), *sum([[(1.0 + i * 0.9, 26), (1.35 + i * 0.9, 6), (1.6 + i * 0.9, 24)] for i in range(3)], []), (4.4, 0)),
        'hroll': B((0, 0), *sum([[(1.35 + i * 0.9, 16 if i % 2 else -16), (1.55 + i * 0.9, 0)] for i in range(3)], [])),
        'jaw': B((0, 0), *[(0.7 + i * 0.12, 30 if i % 2 else 4) for i in range(30)], (4.4, 0)),
        'stretch': B((0, 0), (0.6, 0.4), (4.0, 0.4), (4.4, 0)), 'w_open': B((0, 0), (0.6, 0.5), (4.0, 0.5), (4.4, 0)), 'w_raise': B((0, 0), (0.6, 50), (4.0, 50), (4.4, 0)),
        'tail': B((0, 0), (1.0, 14), (2.5, -14), (4.0, 10), (4.4, 0)), 'hipz': B((0, 0), *sum([[(1.35 + i * 0.9, 6), (1.6 + i * 0.9, 0)] for i in range(3)], []))})
    e['g_drink'] = act(4.0, {   # at the water's edge: lapping with quick nods, the neck stretched low, listening between
        'crouch': B((0, 0), (0.6, 9), (3.4, 9), (4.0, 0)), 'lean': B((0, 0), (0.6, 9), (3.4, 9), (4.0, 0)),
        'neck': B((0, 0), (0.6, 28), *[(0.8 + i * 0.14, 32 if i % 2 else 24) for i in range(12)], (2.6, 28), (2.9, 0), (3.2, 28), (3.4, 28), (4.0, 0)),
        'jaw': B((0, 0), *[(0.8 + i * 0.14, 12 if i % 2 else 2) for i in range(12)], (4.0, 0)), 'yaw': B((0, 0), (2.6, 0), (2.9, 30), (3.2, 0)),
        'stretch': B((0, 0), (0.6, 0.45), (3.4, 0.45), (4.0, 0))})
    e['g_hot_hop'] = act(1.6, {   # hot ground: it springs up, wings snapping open, lands to one side
        'rooty': B((0, 0), (0.1, 0), (0.3, 14), (0.55, 0)), 'rootx': B((0, 0), (0.55, 14), (1.5, 0)), 'crouch': B((0, 0), (0.1, 7), (0.6, 8), (1.4, 0)),
        'lh_y': B((0, 0), (0.6, 12), (1.2, 12), (1.4, 0)), 'jaw': B((0, 0), (0.3, 40), (1.0, 10), (1.6, 0)), 'tailp': B((0, 0), (0.3, 30), (1.4, 0)),
        'w_open': B((0, 0), (0.1, 0.9), (0.8, 0.5), (1.5, 0)), 'w_raise': B((0, 0), (0.1, 30), (0.5, 40), (1.5, 0))})
    return e


# ------------------------------------------------------------------------------------------------------------------------ attacks
# Every move is the whole animal: the neck coils and uncoils (an S that straightens, stretching), the wings are tells and weapons, the spine
# whips, the short legs load and step. Wind-ups are held (the tell), blows snap.

def step(leg, t, up=8, dz=-10, dur=0.2, back=0.0):
    """One quick step of a foot during a blow: lifted `up`, set down `dz` forward (- is forward), held until `back`, then home."""
    back = back or t + 0.45
    y = [(t - dur, 0), (t - dur * 0.5, up), (t, 0), (back + 0.05, 0), (back + 0.15, up * 0.6), (back + 0.3, 0)]
    z = [(t - dur, 0), (t, dz), (back, dz), (back + 0.3, 0)]
    return {leg + '_y': y, leg + '_z': z}


def snapto(*pts):
    return B(*pts)


def pp(L, *poses, tail=0.2):
    """Pose to pose: (time, {control: value}[, snap]) poses; every control is 0 before its first pose and back to 0 by the end."""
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
                beats.append((max(beats[-1][0] + 0.01, t - 0.05), beats[-1][1]))
            beats.append((t, v))
        if beats[-1][0] < L - tail:
            beats.append((L - tail, 0))
        beats.append((L, 0))
        out[k] = B(*sorted({t: v for t, v in beats}.items()))
    return out


def hop(L, d, back=False):
    H = 0.3
    out = pp(L, (H - 0.2, {'crouch': 8, 'neck': -10, 'yaw': 6 * d}), (H, {'crouch': 0, 'rooty': 5, 'rootz': 8 if back else -2, 'rootx': -22 * d, 'neck': 6}, True),
             (H + 0.4, {'rooty': 0, 'crouch': 8, 'rootz': 8 if back else -2, 'rootx': -28 * d}), (L - 0.2, {}))
    return out


# ------------------------------------------------------------------------------------------------------------------------ additions
# The mod's own attacks stay (retargeted); these are added beside them, in a heavy rock wyvern's manner: slow wind-ups, blows that arrive all at once.

def stone_bite(H, L):
    """Stone Bite (front): the head swung back and up on the neck, the jaws wide (the tell), then driven down through the blow, the weight
    stepping in behind it; the head grinds side to side with the prey in its teeth and heaves up."""
    a = H - 0.5
    out = pp(L, (a, {'neck': -34, 'head': -14, 'jaw': 60, 'lean': -8, 'crouch': 4, 'arch': -8, 'wr_open': 0.18, 'wl_open': 0.18}),
             (H, {'neck': 46, 'head': 16, 'jaw': 4, 'lean': 14, 'crouch': 12, 'arch': 12, 'rootz': -12}, True),
             (H + 0.18, {'hroll': 18, 'yaw': 16}), (H + 0.34, {'hroll': -18, 'yaw': -16}), (H + 0.5, {'hroll': 0, 'yaw': 0}),
             (H + 0.8, {'neck': -20, 'jaw': 50, 'lean': 0, 'crouch': 4}), (L - 0.2, {}))
    return merge(out, step('lh', a, up=14, dz=-12, dur=0.3, back=H + 0.4), step('rh', H - 0.1, up=16, dz=-14, dur=0.3, back=H + 0.7))


def wing_swat(H, L):
    """Wing Swat (flanks): the near wing opened and drawn back across its body (the tell), then swung out and round in one great flat arc,
    the shoulder and the hips turning after it; the claws on the wing's edge rake."""
    a = H - 0.55
    out = pp(L, (a, {'wr_open': 0.7, 'wr_raise': 20, 'wr_sweep': -50, 'twist': -16, 'yaw': -22, 'bend': -8, 'crouch': 8, 'neck': 10, 'jaw': 30}),
             (H, {'wr_open': 1.0, 'wr_raise': 6, 'wr_sweep': 70, 'twist': 26, 'yaw': 26, 'bend': 14, 'crouch': 12, 'rootyaw': 24, 'neck': 14}, True),
             (H + 0.5, {'wr_open': 0.4, 'wr_sweep': 20, 'twist': 8, 'yaw': 8}), (L - 0.2, {}))
    return merge(out, step('lh', H - 0.3, up=8, dz=-6, back=H + 0.5), step('rh', H - 0.1, up=8, dz=6, back=H + 0.5))


def tail_hammer(H, L):
    """Tail Hammer (behind): it turns its rump to its prey and swings the stone-plated tail up and over in a vertical arc, hammering it down
    behind it; the body hunches into the blow, the wings flared for balance."""
    out = pp(L, (H - 0.6, {'tailp': 50, 'tail': 24, 'rootyaw': -30, 'yaw': 50, 'arch': -12, 'crouch': 6, 'neck': -10, 'jaw': 30, 'w_open': 0.4, 'w_raise': 14}),
             (H - 0.1, {'tailp': 56, 'tail': 30, 'rootyaw': -48, 'yaw': 56, 'arch': -14, 'w_open': 0.5}),
             (H, {'tailp': -26, 'tail': 10, 'rootyaw': -60, 'yaw': 40, 'arch': 20, 'crouch': 16, 'lean': 12, 'neck': 24, 'w_open': 0.3}, True),
             (H + 0.5, {'tailp': -10, 'crouch': 8, 'arch': 6}), (L - 0.2, {}))
    return out


def boulder_stomp(H, L):
    """Boulder Stomp (under it): one leg hauled high and held, the whole body rocking onto the other, then brought down on whatever is under it;
    the ground breaks outward."""
    a = H - 0.6
    out = pp(L, (a, {'crouch': 6, 'shift': -0.8, 'lean': -6, 'neck': -26, 'jaw': 30, 'bend': -12, 'arch': -14}),
             (H - 0.08, {'shift': -0.9, 'lean': -10, 'neck': -34, 'jaw': 40, 'bend': -14, 'arch': -16}),
             (H, {'shift': 0.2, 'crouch': 20, 'lean': 16, 'neck': 36, 'jaw': 10, 'rootz': -6, 'bend': 10, 'arch': 16}, True), (H + 0.5, {'crouch': 8, 'shift': 0, 'lean': 4}), (L - 0.2, {}))
    out['rh_y'] = B((0, 0), (a, 0), (a + 0.35, 38), (H - 0.08, 44), (H, 0), (H + 0.4, 0), (L, 0))
    out['rh_z'] = B((0, 0), (a, 0), (a + 0.35, -6), (H - 0.08, -10), (H, -18), (H + 0.5, -10), (L - 0.2, 0))
    return out


def _feet(L, t0, t1):
    """Both feet shift in turn (a heavy beast resettling its weight) between t0 and t1."""
    return merge(step('lh', t0, up=20, dz=-12, dur=0.3, back=t0 + 0.6), step('rh', t1, up=20, dz=-12, dur=0.3, back=t1 + 0.6))


def rock_spit(H, L):
    """Rock Spit (far): the neck drawn back in an S and the chest swelling, then the head thrown forward and a lump of rock spat; the jaws left open."""
    return merge(pp(L, (H - 0.65, {'neck': -40, 'head': -12, 'jaw': 24, 'arch': -14, 'lean': -10, 'crouch': 6, 'w_open': 0.25}),
              (H - 0.12, {'neck': -48, 'head': -16, 'jaw': 70, 'arch': -18, 'lean': -14}),
              (H, {'neck': 40, 'head': 14, 'jaw': 78, 'arch': 14, 'lean': 16, 'crouch': 10, 'rootz': -8}, True), (H + 0.6, {'neck': 10, 'jaw': 30}), (L - 0.2, {})), _feet(L, H - 0.6, H - 0.1))


def stalagmite_burst(H, L):
    """Stalagmite Burst (signature): it rears, head high, and drives its whole chest into the ground; a line of rock spears erupts from the
    impact toward its prey, one after another."""
    return pp(L, (0.6, {'neck': -30, 'jaw': 40, 'arch': -12, 'lean': -8, 'crouch': 6, 'w_open': 0.3, 'w_raise': 18}),
              (H - 0.7, {'neck': -44, 'head': -16, 'jaw': 70, 'arch': -22, 'lean': -20, 'rear': 14, 'w_open': 0.6, 'w_raise': 30}),
              (H - 0.1, {'neck': -48, 'jaw': 76, 'arch': -24, 'lean': -22, 'rear': 16, 'w_open': 0.7}),
              (H, {'neck': 52, 'head': 14, 'jaw': 10, 'arch': 22, 'lean': 24, 'crouch': 22, 'rear': 0, 'rootz': -14, 'w_open': 0.3}, True),
              (H + 0.7, {'crouch': 12, 'neck': 20, 'lean': 8}), (L - 0.2, {}))


def cliff_collapse(H, L):
    """Cliff Collapse (signature): rears with both wings thrown wide, roars the cliffs down; boulders rain out of the air all round its prey,
    then it settles with a shudder."""
    return merge(pp(L, (0.5, {'neck': -22, 'jaw': 40, 'arch': -10, 'lean': -8, 'w_open': 0.4, 'w_raise': 20}),
              (H - 0.55, {'neck': -42, 'head': -14, 'jaw': 80, 'arch': -22, 'lean': -18, 'rear': 16, 'w_open': 1.0, 'w_raise': 40}),
              (H, {'neck': -40, 'head': -10, 'jaw': 86, 'hroll': 6, 'w_open': 1.0, 'w_raise': 52, 'crouch': 4}, True),
              (H + 0.9, {'jaw': 80, 'hroll': -6, 'w_open': 1.0, 'w_raise': 46}), (H + 1.4, {'neck': 10, 'jaw': 30, 'w_open': 0.5, 'w_raise': 10, 'rear': 0, 'crouch': 14, 'lean': 8}),
              (L - 0.2, {})), _feet(L, 0.6, H + 0.5))


def attacks():
    a = {}
    mk(a, 'stone_bite', 2.0, 0.7, stone_bite(0.7, 2.0))
    mk(a, 'wing_swat', 2.0, 0.7, wing_swat(0.7, 2.0))
    mk(a, 'tail_hammer', 2.1, 0.75, tail_hammer(0.75, 2.1))
    mk(a, 'boulder_stomp', 2.0, 0.85, boulder_stomp(0.85, 2.0))
    mk(a, 'rock_spit', 2.2, 0.9, rock_spit(0.9, 2.2))
    for nm, d in (('hop_l', -1), ('hop_r', 1)):
        mk(a, nm, 1.3, 0.3, hop(1.3, d))
    mk(a, 'hop_back', 1.3, 0.3, hop(1.3, 0, back=True))
    mk(a, 'stalagmite_burst', 3.2, 1.2, stalagmite_burst(1.2, 3.2))
    mk(a, 'cliff_collapse', 4.0, 1.4, cliff_collapse(1.4, 4.0))
    return a


# ------------------------------------------------------------------------------------------------------------------------ build

GROUPS = ['movement', 'idles', 'idles2', 'environment', 'reactions', 'hunt', 'hurt2', 'world2', 'attacks']


def build(groups=GROUPS):
    out = {}
    for g in groups:
        out.update(globals()[g]())
    return out


REPLACED = ['idle', 'walk', 'run']   # only the stand and the gait (planted IK): the originals are kept beside as <name>_src
SRC_GEO = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'refs/rig_src/basariosremaster.geo.json')        # the model before tools/rerig.py
SRC_ANIM = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'refs/rig_src/basariosremaster.animation.json')   # the mod's own clips
RETARGET = ['body', 'neck', 'head', 'leftarm', 'rightarm', 'leftleg', 'rightleg', 'tail', 'tail2']   # reparented or re-pivoted by the re-rig
KEEP = ['basariosattack1', 'basariosattack2', 'basariosattack3', 'basariosattack4', 'basariosattack5', 'basariosattack6', 'basariosprojectile', 'basarioswildassault',
        'leap', 'death', 'basariosroar', 'sleep', 'spawn']   # the mod's own, kept
OLD = ['g_claw_l', 'g_claw_r', 'g_bite_low', 'g_headbutt', 'g_kick_l', 'g_kick_r', 'g_tail_l', 'g_tail_r', 'g_hip_l', 'g_hip_r', 'g_stomp', 'g_rear_slam', 'g_spin', 'g_pounce',
       'g_hop_slam', 'g_double_slam', 'g_tail_slam', 'g_hop_l', 'g_hop_r']   # our older generic generated set (not the mod's), replaced by its own

if __name__ == '__main__':
    clips = build()
    if '--names' in sys.argv:
        print(' '.join(k for k in clips if k not in KEEP))
    elif '--check' in sys.argv:
        br.check(N, clips, [k for k in ('walk', 'g_prowl', 'g_trot', 'g_gallop', 'run', 'g_back') if k in clips])
    elif '--hits' in sys.argv:
        for k, v in sorted(HITS.items()):
            print('%-40s %.3f' % (k, v))
    else:
        br.start_from_source(SRC_ANIM, ANIM, OLD)
        n = br.write(ANIM, clips, keep_names=REPLACED, hidden=FX)
        k = br.write_originals(ANIM, SRC_ANIM, SRC_GEO, GEO, RETARGET, KEEP)
        print('wrote', n, "clips (+%d of the mod's own, retargeted)" % k)
