#!/usr/bin/env python3
"""Anjanath's own locomotion and idles, on its re-rigged model (tools/rerig.py: torso, neck2, ankles, toes, a jointed tail).

Not a template: every clip is written for this body. A theropod of 28 blocks: hip-driven steps on a digitigrade leg, feet that stay planted
(an IK foot path: flat and sliding back at the body's speed in stance, heel up and rolling over the toes at push-off, toes curled in the
swing and spread before the plant), the hips bobbing on the double-support beats, the chest rolling over the stance leg, the neck
counter-pitching so the head rides steady, the tail a lagging counterbalance wave that grows to the tip. Idles give it its temper: it
breathes, shifts its weight, looks round low and high, sniffs the ground, shakes; in a fight it pants, scrapes the ground, lashes its tail.

  python tools/anjanath_anims.py            # write the clips into animations/mhef/anjanath.animation.json (original clips kept)
  python tools/anjanath_anims.py --check    # the planted-foot check only: each foot's ground speed and lowest point per clip

Rotations are written in file values (GeckoLib negates X and Y on load; docs/MOB_ART.md pitfall 1): the model faces -Z, so a leg
swinging forward is a negative file X. All the leg math below works in GeckoLib's own angles (radians, after the negation) and converts.
"""
import json
import math
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics')
GEO = os.path.join(RES, 'geo/mhef/anjanath.geo.json')
ANIM = os.path.join(RES, 'animations/mhef/anjanath.animation.json')
DRAW = 1.0 * 1.75            # MhefBoot.ANJANATH_SCALE x BeastScale.K: model pixels to blocks is DRAW / 16
FPS = 12                     # keys a second: dense keys, linear between, read smooth at any play rate

geo = json.load(open(GEO))['minecraft:geometry'][0]
BONES = {b['name']: b for b in geo['bones']}


def bind(name):
    """A bone's bind rotation about X, in GeckoLib's angle (radians, file X negated)."""
    r = BONES[name].get('rotation') or [0, 0, 0]
    return -math.radians(r[0])


def piv(name):
    p = BONES[name]['pivot']
    return (p[1], p[2])          # (y, z): the side plane


def rot(v, a):
    y, z = v
    return (y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a))


def add(a, b):
    return (a[0] + b[0], a[1] + b[1])


def sub(a, b):
    return (a[0] - b[0], a[1] - b[1])


def ang(v):
    return math.atan2(v[1], v[0])


def length(v):
    return math.hypot(v[0], v[1])


# ------------------------------------------------------------------------------------------------------------------------ the leg

LEGS = {   # side: (hip bone, knee, ankle, foot, toes)
    'l': ('LegLeft', 'kneeleft', 'ankleleft', 'feetright', ('toe_mid_l', 'toe_out_l', 'toe_in_l')),
    'r': ('LegRight', 'kneeright', 'ankleright', 'feetleft', ('toe_mid_r', 'toe_out_r', 'toe_in_r')),
}
CHAIN = ['legcore']   # then hip, knee, ankle, foot


def fk(side, deltas, bob=0.0):
    """World (y, z) of each joint and the foot's absolute angle, for GeckoLib angle deltas on [legcore, hip, knee, ankle, foot]."""
    names = ['legcore'] + list(LEGS[side][:4])
    pos = []
    origin = (bob, 0.0)
    acc = 0.0
    m_off = origin
    # each bone turns about its own pivot; its pivot is carried by everything above it
    joint = None
    for i, n in enumerate(names):
        p = piv(n)
        if joint is None:
            joint = add(p, m_off)
            base = p
        else:
            joint = add(joint, rot(sub(p, base), acc))
            base = p
        acc += bind(n) + deltas[i]
        pos.append(joint)
    return pos, acc


REST = {s: fk(s, [0] * 5) for s in LEGS}
SEG = {}
for s in LEGS:
    (_, hip, knee, ankle, foot), facc = REST[s]
    SEG[s] = dict(L1=length(sub(knee, hip)), L2=length(sub(ankle, knee)), L3=length(sub(foot, ankle)),
                  a1=ang(sub(knee, hip)), a2=ang(sub(ankle, knee)), a3=ang(sub(foot, ankle)), af=facc,
                  bend=math.copysign(1, (knee[0] - hip[0]) * (ankle[1] - hip[1]) - (knee[1] - hip[1]) * (ankle[0] - hip[0])))
PAD_FRONT = (-1.64757 - 2.91284, 12.93568 - 29.00381)    # the pad's front lower edge from the foot pivot (foot-local, unrotated): the toe joint
PAD_HEEL = (-1.64757 - 2.91284, 32.93568 - 29.00381)
TOE_TIP = (-1.64757 - 2.91284, 1.93568 - 29.00381)       # the middle toe's tip (foot-local), turned further by the toe's own curl
GROUND = 2.91284 - 4.56041 + 0.0                          # the pad's underside at rest, world y (pivot y + PAD_FRONT y)


def foot_point(side, local, foot_abs_delta):
    """A foot-local point (from the foot pivot) turned with the foot at rest angle + delta."""
    return rot(local, SEG[side]['af'] + foot_abs_delta)


def ik(side, foot_pivot, meta_delta, foot_delta, bob):
    """GeckoLib angle deltas [legcore, hip, knee, ankle, foot] placing the foot pivot at `foot_pivot` (world y, z), the metatarsus turned
    `meta_delta` from its rest angle and the foot `foot_delta` from its rest angle (both absolute), the hip carried `bob` up."""
    S = SEG[side]
    (_, hip_r, _, _, _), _ = REST[side]
    hip = (hip_r[0] + bob, hip_r[1])
    am = S['a3'] + meta_delta
    ankle = sub(foot_pivot, (S['L3'] * math.cos(am), S['L3'] * math.sin(am)))
    d = sub(ankle, hip)
    dist = min(length(d), S['L1'] + S['L2'] - 1e-3)
    # the knee: two circles; the solution bent the way the rest pose bends
    a = (S['L1'] ** 2 - S['L2'] ** 2 + dist ** 2) / (2 * dist)
    h = math.sqrt(max(0.0, S['L1'] ** 2 - a ** 2))
    u = (d[0] / length(d), d[1] / length(d))
    mid = add(hip, (u[0] * a, u[1] * a))
    perp = (-u[1], u[0])
    # the knee forward of the hip-ankle line (a theropod's: forward knee, the heel behind); the rest leg is nearly straight, so its own
    # bend could not decide, and the knee flipped between the two solutions mid-stance
    knee = min((add(mid, (perp[0] * h * sgn, perp[1] * h * sgn)) for sgn in (1, -1)), key=lambda k: k[1])
    at = ang(sub(knee, hip))
    as_ = ang(sub(ankle, knee))
    dt, ds, dm = wrap(at - S['a1']), wrap(as_ - S['a2']), wrap(am - S['a3'])
    return [0.0, dt, ds - dt, dm - ds, foot_delta - dm]


def wrap(a):
    while a > math.pi:
        a -= 2 * math.pi
    while a < -math.pi:
        a += 2 * math.pi
    return a


def deg(a):
    return -math.degrees(a)      # GeckoLib angle to file X


def smooth(t):
    return t * t * (3 - 2 * t)


def foot_path(side, p, stride, duty, lift, back=False, rest_shift=0.0):
    """Where one foot is at phase p (0-1, its own): (foot pivot (y, z), metatarsus delta, foot delta, toe delta).
    Stance: the pad flat, sliding back `stride` px at an even speed (forward when `back`), the heel lifting and rolling over the toe joint
    in its last fifth. Swing: up and forward on an eased arc, toes curled, spread and the foot a little toes-up just before the plant."""
    S = SEG[side]
    (_, _, _, _, foot_r), _ = REST[side]
    z0 = foot_r[1] + rest_shift
    sign = -1 if back else 1
    if p < duty:
        s = p / duty
        z = z0 - sign * stride / 2 + sign * stride * s
        y = foot_r[0]
        fd, td, md = 0.0, 0.0, 0.0
        roll = smooth(max(0.0, (s - 0.78) / 0.22)) if not back else 0.0
        if roll > 0:                             # heel up, the toe joint pinned
            fd = -0.55 * roll                        # heel up is a negative GeckoLib turn of the foot (see the module notes)
            pin_rest = add((y, z), foot_point(side, PAD_FRONT, 0.0))
            pin_now = foot_point(side, PAD_FRONT, fd)
            y, z = sub(pin_rest, pin_now)
            td = -fd                                 # the toes stay flat on the ground
            md = -0.25 * roll                        # the metatarsus lifts with the heel
        return (y, z), md, fd, td
    s = (p - duty) / (1 - duty)
    e = smooth(s)
    z = z0 + sign * stride / 2 - sign * stride * e
    y = foot_r[0] + lift * math.sin(math.pi * min(1.0, s * 1.15)) + 1.5 * math.sin(math.pi * s)
    fd = -0.55 * (1 - smooth(min(1.0, s * 3))) + 0.12 * math.sin(math.pi * max(0.0, (s - 0.55) / 0.45))   # from toe-off, then toes up
    td = 0.55 * math.sin(math.pi * min(1.0, s * 1.4)) - 0.15 * smooth(max(0.0, (s - 0.75) / 0.25))      # curled, then spread
    md = -0.35 * math.sin(math.pi * s)                                                                    # the shank folds up in the swing
    # clearance: no part of the foot under the ground in the swing (the tilts swing the pad's ends down)
    toe_joint = foot_point(side, PAD_FRONT, fd)
    tip = add(toe_joint, rot(sub(TOE_TIP, PAD_FRONT), SEG[side]['af'] + fd + td))
    low = min(foot_point(side, PAD_FRONT, fd)[0], foot_point(side, PAD_HEEL, fd)[0], tip[0])
    clear = 1.0 * math.sin(math.pi * s)                    # lifting off and setting down it may touch; mid-swing it clears
    y = max(y, GROUND + clear - low)
    return (y, z), md, fd, td


# ------------------------------------------------------------------------------------------------------------------------ clips

class Clip:
    def __init__(self, length, loop=True):
        self.length = length
        self.loop = loop
        self.bones = {}

    def key(self, bone, ch, t, v):
        self.bones.setdefault(bone, {}).setdefault(ch, {})['%.4f' % t] = [round(x, 3) for x in v]

    def sample(self, fn):
        n = max(2, int(round(self.length * FPS)))
        for i in range(n + 1):
            t = self.length * i / n
            fn(t, t / self.length)

    def json(self):
        out = {'loop': True if self.loop else False, 'animation_length': round(self.length, 4), 'bones': {}}
        for b, chs in self.bones.items():
            out['bones'][b] = {}
            for ch, keys in chs.items():
                out['bones'][b][ch] = keys
        return out


def wave(p, amp, lag=0.0, k=1.0):
    return amp * math.sin(2 * math.pi * (p * k - lag))


def gait(length, stride, duty, lift, *, body_drop=0.0, lean=0.0, head_low=0.0, roll=4.0, bob=1.4, tail_amp=5.0, tail_lift=0.0,
         back=False, arms=6.0, jaw=0.0, neck_yaw=0.0):
    """A stepping loop: both legs (the right half a cycle on), body, neck, tail, arms."""
    c = Clip(length)

    def f(t, p):
        # the hips: lowest on the double-support beats (p 0 and 0.5), a little higher mid-stance
        hb = -body_drop - bob * (0.5 + 0.5 * math.cos(4 * math.pi * p))
        for side, off in (('l', 0.0), ('r', 0.5)):
            ph = (p + off) % 1.0
            fp, md, fd, td = foot_path(side, ph, stride, duty, lift, back)
            d = ik(side, fp, md, fd, hb)
            hip, knee, ankle, foot, toes = LEGS[side]
            c.key(hip, 'rotation', t, [deg(d[1]), 0, 0])
            c.key(knee, 'rotation', t, [deg(d[2]), 0, 0])
            c.key(ankle, 'rotation', t, [deg(d[3]), 0, 0])
            c.key(foot, 'rotation', t, [deg(d[4]), 0, 0])
            for i, toe in enumerate(toes):
                spread = (0.0, 4.0, -4.0)[i] * (1 if side == 'l' else -1)
                c.key(toe, 'rotation', t, [deg(td * (1.0 if i == 0 else 0.8)), spread * math.sin(math.pi * td / 0.6) if td > 0 else 0, 0])
        c.key('legcore', 'position', t, [0, hb, 0])
        c.key('body', 'position', t, [0, hb, 0])
        pitch = lean + 1.2 * math.cos(4 * math.pi * p)                  # the body nods a little with the bob
        c.key('body', 'rotation', t, [pitch, wave(p, 2.0, 0.25), 0])    # file +X: the front pitches down (this model faces -Z)
        c.key('torso', 'rotation', t, [0, wave(p, -1.5, 0.25), wave(p, roll)])   # the chest rolls over the stance leg, counter-twists the hips
        # the neck rides it out: counter the body's nod, so the head stays steady; a little lag
        c.key('neck', 'rotation', t, [-pitch * 0.6 + head_low, wave(p, neck_yaw, 0.3), wave(p, -roll * 0.6, 0.05)])
        c.key('neck2', 'rotation', t, [head_low * 0.6 - 0.8 * math.cos(4 * math.pi * p - 0.6), 0, wave(p, -roll * 0.3, 0.1)])
        c.key('head', 'rotation', t, [head_low * 0.3 - 1.0 * math.cos(4 * math.pi * p - 1.0), 0, 0])
        c.key('Jaw', 'rotation', t, [jaw * (0.6 + 0.4 * math.sin(4 * math.pi * p)), 0, 0])
        # the tail: a counterweight, its wave lagging and growing to the tip; it lifts a little when the hips drop
        for i, (b, a) in enumerate((('Tail1', 1.0), ('Tail_2', 1.2), ('Tail2', 1.4), ('Tail_3', 1.7), ('tail3', 2.1))):
            c.key(b, 'rotation', t, [tail_lift * (1 if i == 0 else 0.3) + (0.8 * a) * math.cos(4 * math.pi * p - 0.5 * i), wave(p, tail_amp * a / 2, 0.08 * i + 0.1), 0])
        # the little arms swing loose, a beat behind
        for b, sgn in (('Arm_left', 1), ('Arm_right', -1)):
            c.key(b, 'rotation', t, [wave(p, arms * sgn, 0.15), 0, 0])
        for b, sgn in (('Eibow_Left', 1), ('Eibow_Right', -1)):
            c.key(b, 'rotation', t, [wave(p, arms * 0.6 * sgn, 0.3), 0, 0])
    c.sample(f)
    return c


def speed(length, stride, duty):
    """Blocks a second the planted foot carries the body."""
    return stride / 16.0 * DRAW / (duty * length)


def turn(length, direction):
    """Stepping round on the spot: short steps, the body twisting into the turn, the head leading it."""
    c = gait(length, 8, 0.6, 7, roll=2.5, bob=0.8, tail_amp=7, neck_yaw=0)

    def f(t, p):
        s = direction
        for side, off in (('l', 0.0), ('r', 0.5)):
            ph = (p + off) % 1.0
            yaw = 9 * (ph / 0.6 if ph < 0.6 else 1 - (ph - 0.6) / 0.4) - 4.5   # the stance foot turns under the body as the body comes round
            c.bones[LEGS[side][0]]['rotation']['%.4f' % t][1] = round(-yaw * s, 3)
        c.bones['torso']['rotation']['%.4f' % t][1] = round(-6 * s, 3)
        c.bones['neck']['rotation']['%.4f' % t][1] = round(-14 * s, 3)
        c.bones['neck2']['rotation']['%.4f' % t][1] = round(-8 * s, 3)
        c.bones['Tail1']['rotation']['%.4f' % t][1] = round(8 * s + c.bones['Tail1']['rotation']['%.4f' % t][1], 3)
    c.sample(f)
    return c


def strafe(length, direction):
    """A sidestep: the stance foot slides sideways under the body on a hip roll, the swing leg lifts and comes across."""
    c = gait(length, 0.01, 0.65, 8, roll=3, bob=1.0, tail_amp=4)

    def f(t, p):
        for side, off in (('l', 0.0), ('r', 0.5)):
            ph = (p + off) % 1.0
            if ph < 0.65:
                a = -9 + 18 * (ph / 0.65)
            else:
                a = 9 - 18 * smooth((ph - 0.65) / 0.35)
            c.bones[LEGS[side][0]]['rotation']['%.4f' % t][2] = round(a * direction, 3)
        c.bones['torso']['rotation']['%.4f' % t][2] = round(3 * direction + c.bones['torso']['rotation']['%.4f' % t][2], 3)
        c.bones['neck']['rotation']['%.4f' % t][1] = round(-10 * direction, 3)    # it watches what it steps round
    c.sample(f)
    return c


# ---- idles: smooth curves through authored beats

def ease_keys(beats, t):
    """Value at t of a list of (time, value) beats, eased between them (holds before the first and after the last)."""
    if t <= beats[0][0]:
        return beats[0][1]
    for (t0, v0), (t1, v1) in zip(beats, beats[1:]):
        if t <= t1:
            k = smooth((t - t0) / max(1e-6, t1 - t0))
            return v0 + (v1 - v0) * k
    return beats[-1][1]


def stand(c, t, p, *, crouch=0.0, shift=0.0, breathe=1.0, rate=1.0):
    """Both feet planted where they rest; the hips lowered by `crouch` px and shifted onto one leg (`shift`: -1 left .. 1 right); breathing."""
    br = math.sin(2 * math.pi * rate * t / 3.2)            # a breath every 3.2 s (at rate 1)
    hb = -crouch + 0.5 * br * breathe
    for side in LEGS:
        (_, _, _, _, foot_r), _ = REST[side]
        load = (1 if side == 'r' else -1) * shift
        d = ik(side, foot_r, -0.05 * crouch / 6 - 0.06 * load, 0.0, hb - 1.2 * load)
        hip, knee, ankle, foot, toes = LEGS[side]
        c.key(hip, 'rotation', t, [deg(d[1]), 0, 0])
        c.key(knee, 'rotation', t, [deg(d[2]), 0, 0])
        c.key(ankle, 'rotation', t, [deg(d[3]), 0, 0])
        c.key(foot, 'rotation', t, [deg(d[4]), 0, 0])
    c.key('legcore', 'position', t, [0, hb, 0])
    c.key('body', 'position', t, [0, hb, 0])
    c.key('legcore', 'rotation', t, [0, 0, 2.0 * shift])
    c.key('body', 'rotation', t, [0, 0, 2.0 * shift])
    return br


def idle_clip(length, fn):
    c = Clip(length)
    c.sample(lambda t, p: fn(c, t, p))
    return c


def tail_sway(c, t, amp=4.0, rate=0.18, lift=0.0, lag=0.12):
    for i, (b, a) in enumerate((('Tail1', 1.0), ('Tail_2', 1.15), ('Tail2', 1.3), ('Tail_3', 1.5), ('tail3', 1.9))):
        c.key(b, 'rotation', t, [lift * (1 if i == 0 else 0.25) + 1.2 * math.sin(2 * math.pi * 0.11 * t - i * 0.4),
                                 amp * a * math.sin(2 * math.pi * rate * t - i * lag * 2 * math.pi), 0])


def look(c, t, yaw, pitch, roll=0.0):
    """The head turned through the neck: yaw (file Y) and pitch (degrees up: file X is down on this model) shared base to tip."""
    for b, k in (('neck', 0.35), ('neck2', 0.3), ('head', 0.35)):
        c.key(b, 'rotation', t, [-pitch * k, yaw * k, roll * k])


def idle_calm(c, t, p):
    shift = ease_keys([(0, 0), (1.5, 0.6), (3.5, 0.6), (5.0, -0.5), (7.5, -0.5), (9.0, 0)], t)
    br = stand(c, t, p, shift=shift)
    c.key('torso', 'rotation', t, [1.2 * br, 0, -1.5 * shift])
    look(c, t, ease_keys([(0, 0), (2, 12), (4, 12), (5.5, -8), (8, -8), (9, 0)], t), ease_keys([(0, 0), (2, -4), (4, -2), (6, 3), (9, 0)], t) + 1.0 * br)
    c.key('Jaw', 'rotation', t, [-1.5 - 1.5 * max(0, br), 0, 0])
    tail_sway(c, t, 3.5)
    for b, s in (('Arm_left', 1), ('Arm_right', -1)):
        c.key(b, 'rotation', t, [2 * math.sin(2 * math.pi * t / 3.2 + 0.5) * s, 0, 0])
    for side in LEGS:      # now and then its toes flex
        for i, toe in enumerate(LEGS[side][4]):
            c.key(toe, 'rotation', t, [ease_keys([(0, 0), (6.0, 0), (6.3, -8 if side == 'l' else 0), (6.8, 0), (9, 0)], t - 0.1 * i), 0, 0])


def idle_look(c, t, p):
    stand(c, t, p, shift=ease_keys([(0, 0), (2, -0.4), (5, 0.4), (8, 0)], t))
    # left, held; down at its feet; right, held; up at the air; back
    yaw = ease_keys([(0, 0), (1.0, 38), (2.6, 38), (3.4, 10), (4.6, 10), (5.4, -40), (6.8, -40), (7.4, 0), (8, 0)], t)
    pitch = ease_keys([(0, 0), (1.0, 2), (2.6, 2), (3.4, -42), (4.6, -42), (5.4, 0), (6.8, 4), (7.2, 18), (7.7, 18), (8, 0)], t)
    look(c, t, yaw, pitch, roll=yaw * -0.15)
    c.key('torso', 'rotation', t, [-pitch * 0.08, yaw * 0.12, 0])
    c.key('Jaw', 'rotation', t, [ease_keys([(0, -1), (7.2, -1), (7.4, -9), (7.7, -2), (8, -1)], t), 0, 0])   # it scents the air, mouth parted
    tail_sway(c, t, 3.0, lift=yaw * 0.0)


def idle_sniff(c, t, p):
    crouch = ease_keys([(0, 0), (1.4, 5), (5.2, 5), (6.4, 0), (7, 0)], t)
    stand(c, t, p, crouch=crouch, shift=ease_keys([(0, 0), (1.4, 0.3), (5.2, 0.3), (6.4, 0)], t))
    down = ease_keys([(0, 0), (1.4, 1), (5.2, 1), (6.4, 0), (7, 0)], t)
    sniff = 2.5 * math.sin(2 * math.pi * 3.2 * t) * (1 if 1.6 < t < 5.0 else 0)         # quick nods of the nose at the ground
    sweep = 10 * math.sin(2 * math.pi * 0.35 * t) * (1 if 1.6 < t < 5.0 else 0)          # it works along the ground
    c.key('torso', 'rotation', t, [10 * down, sweep * 0.2, 0])         # file +X: down, on this model
    c.key('neck', 'rotation', t, [26 * down, sweep * 0.4, 0])
    c.key('neck2', 'rotation', t, [14 * down, sweep * 0.3, 0])
    c.key('head', 'rotation', t, [8 * down + sniff, sweep * 0.3, 0])
    c.key('Nose_Main', 'rotation', t, [1.5 * math.sin(2 * math.pi * 3.2 * t + 1) * (1 if 1.6 < t < 5.0 else 0), 0, 0])
    c.key('Jaw', 'rotation', t, [-1, 0, 0])
    tail_sway(c, t, 2.5, lift=4 * down)          # the tail rises to balance the lowered head


def idle_shake(c, t, p):
    stand(c, t, p, crouch=ease_keys([(0, 0), (0.5, 2), (2.6, 2), (3.2, 0)], t))
    env = ease_keys([(0, 0), (0.6, 0), (0.8, 1), (2.0, 1), (2.8, 0), (4, 0)], t)
    sh = math.sin(2 * math.pi * 3.0 * t)
    c.key('torso', 'rotation', t, [0, 6 * sh * env, 9 * sh * env])
    look(c, t, 22 * sh * env, ease_keys([(0, 0), (0.6, -6), (2.8, -6), (3.4, 0)], t), roll=30 * sh * env)
    c.key('Jaw', 'rotation', t, [-6 * env * (0.5 + 0.5 * math.sin(2 * math.pi * 6 * t)), 0, 0])
    tail_sway(c, t, 3.0 + 10 * env, rate=0.18 + 2.6 * env)


def idle_breathe(c, t, p):     # in a fight: panting, head low, braced
    br = stand(c, t, p, crouch=4, breathe=2.2, rate=2.2)
    c.key('torso', 'rotation', t, [3 + 3 * br, 0, 0])
    look(c, t, 0, -14 + 2.5 * br)
    c.key('Jaw', 'rotation', t, [-4 - 5 * max(0, -br), 0, 0])        # it opens on the exhale
    tail_sway(c, t, 5, rate=0.4, lift=3)


def idle_paw(c, t, p):        # it scrapes the ground twice with its right foot, head low, growling
    crouch = 4
    hb = -crouch
    for side in LEGS:
        (_, _, _, _, foot_r), _ = REST[side]
        if side == 'r':
            # two scrapes: forward and up, down, dragged back along the ground
            beats_z = [(0, 0), (0.5, -10), (0.8, -10), (1.3, 6), (1.7, -10), (2.0, -10), (2.5, 6), (3.2, 0), (4, 0)]
            beats_y = [(0, 0), (0.5, 6), (0.8, 0), (1.3, 0), (1.7, 6), (2.0, 0), (2.5, 0), (3.2, 0), (4, 0)]
            fp = (foot_r[0] + ease_keys(beats_y, t), foot_r[1] + ease_keys(beats_z, t))
            md, fd = -0.15 * ease_keys(beats_y, t) / 6, 0.15 * ease_keys(beats_y, t) / 6
        else:
            fp, md, fd = foot_r, -0.08, 0.0
        d = ik(side, fp, md, fd, hb + (1.0 if side == 'l' else 0))
        hip, knee, ankle, foot, toes = LEGS[side]
        c.key(hip, 'rotation', t, [deg(d[1]), 0, 0])
        c.key(knee, 'rotation', t, [deg(d[2]), 0, 0])
        c.key(ankle, 'rotation', t, [deg(d[3]), 0, 0])
        c.key(foot, 'rotation', t, [deg(d[4]), 0, 0])
        if side == 'r':
            for toe in toes:   # toes dig in on the drag
                c.key(toe, 'rotation', t, [ease_keys([(0, 0), (0.8, -12), (1.3, -12), (1.5, 0), (2.0, -12), (2.5, -12), (2.7, 0), (4, 0)], t), 0, 0])
    c.key('legcore', 'position', t, [0, hb, 0])
    c.key('body', 'position', t, [0, hb, 0])
    c.key('torso', 'rotation', t, [5, 0, 2])
    look(c, t, 0, -18 + 2 * math.sin(2 * math.pi * 1.5 * t))
    c.key('Jaw', 'rotation', t, [-5 - 3 * math.sin(2 * math.pi * 4 * t), 0, 0])       # the growl
    tail_sway(c, t, 6, rate=0.5, lift=4)


def idle_lash(c, t, p):       # its tail lashes, the body counter-swaying, eyes on its prey
    stand(c, t, p, crouch=3, breathe=1.5, rate=1.6)
    lash = math.sin(2 * math.pi * 0.9 * t)
    for i, (b, a) in enumerate((('Tail1', 1.0), ('Tail_2', 1.3), ('Tail2', 1.6), ('Tail_3', 2.0), ('tail3', 2.6))):
        c.key(b, 'rotation', t, [3, 9 * a * math.sin(2 * math.pi * 0.9 * t - i * 0.55), 0])
    c.key('torso', 'rotation', t, [3, -3 * lash, -2 * lash])
    look(c, t, 4 * lash, -10)
    c.key('Jaw', 'rotation', t, [-3 - 2 * max(0, lash), 0, 0])


def build():
    W = dict(length=2.4, stride=34, duty=0.62, lift=9)
    walk_v = speed(W['length'], W['stride'], W['duty'])
    clips = {}
    clips['walk'] = gait(**W, arms=5)
    # the fight's stalk: low, head forward and down, long careful steps
    pr = dict(length=2.8, stride=walk_v * 0.6 * 0.70 * 2.8 * 16 / DRAW, duty=0.70, lift=6)
    clips['g_prowl'] = gait(**pr, body_drop=5, head_low=12, roll=2.5, bob=0.8, tail_amp=3, tail_lift=0, arms=3, jaw=-2)
    tr = dict(length=1.4, stride=walk_v * 1.8 * 0.5 * 1.4 * 16 / DRAW, duty=0.5, lift=11)
    clips['g_trot'] = gait(**tr, body_drop=1, lean=3, head_low=5, roll=5, bob=2.0, tail_amp=4, tail_lift=1, arms=8, jaw=-2)
    rn = dict(length=0.95, stride=walk_v * 2.9 * 0.36 * 0.95 * 16 / DRAW, duty=0.36, lift=14)
    run = gait(**rn, body_drop=2, lean=8, head_low=10, roll=4, bob=3.0, tail_amp=2.5, tail_lift=3, arms=10, jaw=-5)
    clips['run'] = run
    clips['g_gallop'] = run
    bk = dict(length=2.6, stride=walk_v * 0.7 * 0.65 * 2.6 * 16 / DRAW, duty=0.65, lift=7)
    clips['g_back'] = gait(**bk, back=True, body_drop=2, lean=-2, head_low=4, roll=3, bob=1.0, tail_amp=4, tail_lift=4, arms=4)
    clips['g_strafe_l'] = strafe(2.2, 1)
    clips['g_strafe_r'] = strafe(2.2, -1)
    clips['g_turn_l'] = turn(1.8, 1)
    clips['g_turn_r'] = turn(1.8, -1)
    clips['idle'] = idle_clip(9.0, idle_calm)
    clips['g_idle_look'] = idle_clip(8.0, idle_look)
    clips['g_idle_sniff'] = idle_clip(7.0, idle_sniff)
    clips['g_idle_shake'] = idle_clip(4.0, idle_shake)
    clips['g_idle_breathe'] = idle_clip(4.0, idle_breathe)
    clips['g_idle_paw'] = idle_clip(4.0, idle_paw)
    clips['g_idle_lash'] = idle_clip(3.4, idle_lash)
    return clips, dict(walk=walk_v, run=walk_v * 2.9, walk_len=W['length'], run_len=rn['length'])


def check(clips):
    """Each stepping clip: the planted foot's ground speed (blocks a second) and how far its pad's lowest point strays from the ground."""
    for name in ('walk', 'g_prowl', 'g_trot', 'run', 'g_back'):
        c = clips[name]
        side = 'l'
        hip, knee, ankle, foot, _ = LEGS[side]
        keys = sorted(c.bones[hip]['rotation'], key=float)
        lows, zs = [], []
        for k in keys:
            d = [0, -math.radians(c.bones[hip]['rotation'][k][0]), -math.radians(c.bones[knee]['rotation'][k][0]),
                 -math.radians(c.bones[ankle]['rotation'][k][0]), -math.radians(c.bones[foot]['rotation'][k][0])]
            bob = c.bones['legcore']['position'][k][1]
            pos, acc = fk(side, d, bob)
            fp = pos[4]
            pts = [add(fp, rot(PAD_FRONT, acc)), add(fp, rot(PAD_HEEL, acc))]
            lows.append(min(p[0] for p in pts))
            zs.append(fp[1])
        ground = min(lows)
        planted = [i for i, l in enumerate(lows) if l - ground < 0.6]
        v = []
        for a, b in zip(planted, planted[1:]):
            if b == a + 1:
                dt = float(keys[b]) - float(keys[a])
                v.append(abs(zs[b] - zs[a]) / dt / 16 * DRAW)
        v.sort()
        print('%-10s planted %2d/%d keys, ground speed %.2f b/s (median), lowest point %.2f px' % (name, len(planted), len(keys), v[len(v) // 2] if v else 0, ground))


if __name__ == '__main__':
    clips, sp = build()
    check(clips)
    print('walk %.2f b/s (%.2f s), run %.2f b/s (%.2f s)' % (sp['walk'], sp['walk_len'], sp['run'], sp['run_len']))
    if '--check' in sys.argv:
        sys.exit(0)
    data = json.load(open(ANIM))
    for name, c in clips.items():
        if name in data['animations'] and not name.startswith('g_') and name + '_mhef' not in data['animations']:
            data['animations'][name + '_mhef'] = data['animations'][name]        # MHEF's own, kept beside ours
        data['animations'][name] = c.json()
    json.dump(data, open(ANIM, 'w'), separators=(',', ':'))
    print('wrote %d clips to %s' % (len(clips), ANIM))
