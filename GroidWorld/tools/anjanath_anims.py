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
DRAW = 1.0 * 1.0             # MhefBoot.ANJANATH_SCALE x BeastScale.K (1.0 since 0.255; was 1.75): model pixels to blocks is DRAW / 16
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


def ik(side, foot_pivot, meta_delta, foot_delta, bob, hipz=0.0):
    """GeckoLib angle deltas [legcore, hip, knee, ankle, foot] placing the foot pivot at `foot_pivot` (world y, z), the metatarsus turned
    `meta_delta` from its rest angle and the foot `foot_delta` from its rest angle (both absolute), the hip carried `bob` up."""
    S = SEG[side]
    (_, hip_r, _, _, _), _ = REST[side]
    hip = (hip_r[0] + bob, hip_r[1] + hipz)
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
         back=False, arms=6.0, jaw=0.0, neck_yaw=0.0, limp=None):
    """A stepping loop: both legs (the right half a cycle on), body, neck, tail, arms. `limp` ('l' or 'r'): that leg hurts: its stance is
    short and its swing low (it spares it), the hips drop onto the good leg, the head jerks up each time the bad leg takes weight."""
    c = Clip(length)
    v_px = stride / (duty * length)          # the planted foot's speed (px a second): both legs must carry the body at it

    def f(t, p):
        # the hips: lowest on the double-support beats (p 0 and 0.5), a little higher mid-stance
        hb = -body_drop - bob * (0.5 + 0.5 * math.cos(4 * math.pi * p))
        if limp:
            bad_load = max(0.0, math.sin(2 * math.pi * (p + (0.0 if limp == 'l' else 0.5)) - 0.3))   # the bad leg's stance
            hb -= 2.5 * (1 - bad_load)                                                                 # down onto the good leg
        for side, off in (('l', 0.0), ('r', 0.5)):
            ph = (p + off) % 1.0
            d_i, lift_i = duty, lift
            if limp == side:
                d_i, lift_i = duty - 0.14, lift * 0.55
            elif limp:
                d_i = duty + 0.06
            fp, md, fd, td = foot_path(side, ph, v_px * d_i * length, d_i, lift_i, back)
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
        jerk = 0.0
        if limp:
            jerk = -9 * max(0.0, math.sin(2 * math.pi * (p + (0.0 if limp == 'l' else 0.5)) - 0.2)) ** 3   # head up on the painful step
        c.key('neck', 'rotation', t, [-pitch * 0.6 + head_low + jerk, wave(p, neck_yaw, 0.3), wave(p, -roll * 0.6, 0.05)])
        c.key('neck2', 'rotation', t, [head_low * 0.6 - 0.8 * math.cos(4 * math.pi * p - 0.6), 0, wave(p, -roll * 0.3, 0.1)])
        c.key('head', 'rotation', t, [head_low * 0.3 - 1.0 * math.cos(4 * math.pi * p - 1.0), 0, 0])
        c.key('Jaw', 'rotation', t, [-jaw * (0.6 + 0.4 * math.sin(4 * math.pi * p)), 0, 0])   # jaw < 0 here means parted (+X opens)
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
    c.key('Jaw', 'rotation', t, [1.5 + 1.5 * max(0, br), 0, 0])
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
    c.key('Jaw', 'rotation', t, [ease_keys([(0, 1), (7.2, 1), (7.4, 9), (7.7, 2), (8, 1)], t), 0, 0])   # it scents the air, mouth parted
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
    c.key('Jaw', 'rotation', t, [1, 0, 0])
    tail_sway(c, t, 2.5, lift=4 * down)          # the tail rises to balance the lowered head


def idle_shake(c, t, p):
    stand(c, t, p, crouch=ease_keys([(0, 0), (0.5, 2), (2.6, 2), (3.2, 0)], t))
    env = ease_keys([(0, 0), (0.6, 0), (0.8, 1), (2.0, 1), (2.8, 0), (4, 0)], t)
    sh = math.sin(2 * math.pi * 3.0 * t)
    c.key('torso', 'rotation', t, [0, 6 * sh * env, 9 * sh * env])
    look(c, t, 22 * sh * env, ease_keys([(0, 0), (0.6, -6), (2.8, -6), (3.4, 0)], t), roll=30 * sh * env)
    c.key('Jaw', 'rotation', t, [6 * env * (0.5 + 0.5 * math.sin(2 * math.pi * 6 * t)), 0, 0])
    tail_sway(c, t, 3.0 + 10 * env, rate=0.18 + 2.6 * env)


def idle_breathe(c, t, p):     # in a fight: panting, head low, braced
    br = stand(c, t, p, crouch=4, breathe=2.2, rate=2.2)
    c.key('torso', 'rotation', t, [3 + 3 * br, 0, 0])
    look(c, t, 0, -14 + 2.5 * br)
    c.key('Jaw', 'rotation', t, [4 + 7 * max(0, -br), 0, 0])         # it opens on the exhale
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
    c.key('Jaw', 'rotation', t, [6 + 3 * math.sin(2 * math.pi * 4 * t), 0, 0])        # the growl
    tail_sway(c, t, 6, rate=0.5, lift=4)


def idle_lash(c, t, p):       # its tail lashes, the body counter-swaying, eyes on its prey
    stand(c, t, p, crouch=3, breathe=1.5, rate=1.6)
    lash = math.sin(2 * math.pi * 0.9 * t)
    for i, (b, a) in enumerate((('Tail1', 1.0), ('Tail_2', 1.3), ('Tail2', 1.6), ('Tail_3', 2.0), ('tail3', 2.6))):
        c.key(b, 'rotation', t, [3, 9 * a * math.sin(2 * math.pi * 0.9 * t - i * 0.55), 0])
    c.key('torso', 'rotation', t, [3, -3 * lash, -2 * lash])
    look(c, t, 4 * lash, -10)
    c.key('Jaw', 'rotation', t, [3 + 3 * max(0, lash), 0, 0])


# ------------------------------------------------------------------------------------------------------------------------ actions

# The action rig: a move is a set of eased beats on body controls, not on bones. The controls map onto the bones with a lag down every
# chain (neck -> neck2 -> head, tail root -> tip), so overlapping action and follow-through come from the rig itself: the head arrives a
# beat after the neck, the tail answers the body late and overshoots. Feet stay planted (IK) unless a beat moves them.
#
# Controls (file degrees unless noted; this model faces -Z):
#   crouch (px, hips down)   hipz (px, + back: weight back, - forward: a lunge)   shift (-1 left leg .. 1 right leg loaded)
#   lean (+ nose down)   twist (+ the chest turns to its right)   roll (+ rolls to its right)   chest (+ the chest pitches down)
#   neck (+ down)   yaw (+ looks right)   head (+ the head pitches down, on top of the neck)   hroll (head roll)   jaw (+ open)
#   tail (+ swings to its left)   tailp (+ up)   arms (+ forward reach is negative: - reaches)   nose (the nose sail, + flares)
#   fl_z fl_y fr_z fr_y (px: each foot's offset from rest, z + back, y up; l = its left leg)   fl_r fr_r (foot heel lift, degrees)
LAG = {'neck2': 0.035, 'head': 0.07}
TAIL_LAG = 0.055


def act_clip(length, beats, extra=None, loop=False):
    """A one-shot (or a loop) from beats {control: [(t, v), ...]} (unlisted controls rest at 0)."""
    c = Clip(length, loop=loop)

    def v(name, t):
        b = beats.get(name)
        return ease_keys(b, t) if b else 0.0

    def f(t, p):
        crouch, hipz, shift = v('crouch', t), v('hipz', t), v('shift', t)
        hb = -crouch
        for side in LEGS:
            (_, _, _, _, foot_r), _ = REST[side]
            k = 'fl' if side == 'l' else 'fr'
            dz, dy, heel = v(k + '_z', t), v(k + '_y', t), v(k + '_r', t)
            load = (1 if side == 'r' else -1) * shift
            fd = -math.radians(heel) * 0.9                  # heel up: a negative turn of the foot
            md = -0.06 * load - math.radians(heel) * 0.35 - 0.012 * dy
            d = ik(side, (foot_r[0] + dy, foot_r[1] + dz), md, fd, hb - 1.2 * load, hipz)
            hip, knee, ankle, foot, toes = LEGS[side]
            c.key(hip, 'rotation', t, [deg(d[1]), 0, 0])
            c.key(knee, 'rotation', t, [deg(d[2]), 0, 0])
            c.key(ankle, 'rotation', t, [deg(d[3]), 0, 0])
            c.key(foot, 'rotation', t, [deg(d[4]), 0, 0])
            curl = min(1.0, dy / 8.0) * 25 if dy > 0.5 else 0.0        # lifted, the toes curl; planted with the heel up, they stay flat
            for i, toe in enumerate(toes):
                c.key(toe, 'rotation', t, [-curl + heel * 0.9, 0, 0])
        c.key('legcore', 'position', t, [0, hb, hipz])
        c.key('body', 'position', t, [0, hb, hipz])
        c.key('legcore', 'rotation', t, [0, 0, 2.0 * shift])
        lean, twist, roll = v('lean', t), v('twist', t), v('roll', t)
        c.key('body', 'rotation', t, [lean, twist * 0.4, roll * 0.5 + 2.0 * shift])
        c.key('torso', 'rotation', t, [v('chest', t), twist * 0.6, roll * 0.5])
        c.key('neck', 'rotation', t, [v('neck', t) * 0.45, v('yaw', t) * 0.4, 0])
        c.key('neck2', 'rotation', t, [v('neck', t - LAG['neck2']) * 0.3, v('yaw', t - LAG['neck2']) * 0.3, 0])
        c.key('head', 'rotation', t, [v('neck', t - LAG['head']) * 0.25 + v('head', t), v('yaw', t - LAG['head']) * 0.3, v('hroll', t)])
        c.key('Jaw', 'rotation', t, [v('jaw', t), 0, 0])
        c.key('Nose_Main', 'rotation', t, [-v('nose', t) * 0.4, 0, 0])
        for i, (b, a) in enumerate((('Tail1', 1.0), ('Tail_2', 1.15), ('Tail2', 1.3), ('Tail_3', 1.5), ('tail3', 1.8))):
            tt = t - TAIL_LAG * i
            c.key(b, 'rotation', t, [v('tailp', tt) * (1.0 if i == 0 else 0.35), v('tail', tt) * a * 0.5, 0])
        for b, own, lag in (('Arm_left', 'arml', 0.0), ('Arm_right', 'armr', 0.03)):
            c.key(b, 'rotation', t, [v('arms', t - lag) + v(own, t), 0, v(own + 'z', t)])
        for b, own, lag in (('Eibow_Left', 'arml', 0.05), ('Eibow_Right', 'armr', 0.08)):
            c.key(b, 'rotation', t, [(v('arms', t - lag) + v(own, t - 0.04)) * 0.5 + v(own + 'e', t), 0, 0])
        if any(k in beats for k in ('rootroll', 'rootx', 'rooty', 'rootpitch')):   # the whole body: falling over, lying on its side
            c.key('Anjanath', 'rotation', t, [v('rootpitch', t), 0, v('rootroll', t)])
            c.key('Anjanath', 'position', t, [v('rootx', t), v('rooty', t), 0])
        if extra:
            extra(c, t, p, v)
        for side, k in (('l', 'fl'), ('r', 'fr')):   # legs folded or kicking (lying down, falling): extra joint bends on top of the IK
            hip, knee, ankle, foot, toes = LEGS[side]
            for bone, ch in ((hip, k + '_hip'), (knee, k + '_knee'), (ankle, k + '_ankle')):
                if ch in beats:
                    kk = c.bones[bone]['rotation']['%.4f' % t]
                    kk[0] = round(kk[0] + v(ch, t), 3)
    n = max(2, int(round(length * 20)))          # one-shots at 20 keys a second: they play at the move tempo (1.7)
    for i in range(n + 1):
        t = length * i / n
        f(t, t / length)
    return c


MIRROR_NEG = ('yaw', 'twist', 'roll', 'tail', 'hroll', 'shift')


def mirror(beats):
    """The same move to the other side: yaw, twist, roll, tail, head roll and weight negated, the feet swapped."""
    out = {}
    for k, b in beats.items():
        if k in MIRROR_NEG:
            out[k] = [(t, -x) for t, x in b]
        elif k.startswith('fl_'):
            out['fr_' + k[3:]] = b
        elif k.startswith('fr_'):
            out['fl_' + k[3:]] = b
        else:
            out[k] = b
    return out


def B(*pts):
    return list(pts)


def bite(H, L):
    """A lunging bite to its right, hit at H: it loads back and up looking at the prey, drives forward and down off its right foot, the jaw
    gaping wide just before the strike and snapping shut on it, a head shake on the hold, the tail counter-swinging; then it settles."""
    a, r = H - 0.42, H + 0.18
    return {
        'crouch': B((0, 0), (a + 0.25, 3), (H, 2), (r, 3), (L - 0.3, 0)),
        'hipz': B((0, 0), (a + 0.25, 4), (H - 0.05, -7), (r, -6), (L - 0.25, 0)),
        'lean': B((0, 0), (a + 0.25, -5), (H, 13), (r + 0.1, 12), (L - 0.2, 0)),
        'chest': B((0, 0), (a + 0.25, -4), (H, 8), (L - 0.2, 0)),
        'neck': B((0, 0), (a + 0.25, -20), (H, 40), (r + 0.1, 44), (L - 0.15, 0)),
        'head': B((0, 0), (a + 0.25, -8), (H, 8), (L - 0.2, 0)),
        'yaw': B((0, 0), (a + 0.25, 22), (H, 30), (r + 0.25, 18), (L - 0.15, 0)),
        'twist': B((0, 0), (a + 0.25, 6), (H, 14), (r + 0.2, 10), (L - 0.15, 0)),
        'roll': B((0, 0), (a + 0.25, 3), (H, -6), (L - 0.2, 0)),
        'hroll': B((0, 0), (H, 0), (r, 9), (r + 0.1, -7), (r + 0.2, 5), (r + 0.3, 0)),
        'jaw': B((0, 0), (a + 0.25, 12), (H - 0.08, 72), (H + 0.04, 4), (r + 0.25, 10), (L - 0.15, 0)),
        'shift': B((0, 0), (a + 0.25, -0.3), (H, 0.7), (L - 0.2, 0)),
        'fr_z': B((0, 0), (H - 0.22, 0), (H - 0.06, -10), (L - 0.45, -10), (L - 0.15, 0)),
        'fr_y': B((0, 0), (H - 0.22, 0), (H - 0.14, 8), (H - 0.05, 0), (L - 0.45, 0), (L - 0.3, 6), (L - 0.15, 0)),
        'tail': B((0, 0), (a + 0.25, -10), (H + 0.05, 16), (r + 0.25, -6), (L - 0.1, 0)),
        'tailp': B((0, 0), (a + 0.25, 4), (H, 8), (L - 0.15, 0)),
        'arms': B((0, 0), (a + 0.25, 8), (H, -22), (r + 0.2, -10), (L - 0.15, 0)),
    }


def headbutt(H, L):
    """A rising, sweeping headbutt to its left: it rears and draws its head up and back on a long wind-up, then drives it down and across
    off a step with its left foot, the whole body twisting behind it; a long recovery (the move's opening) with an angry head shake."""
    a = H - 0.55
    return {
        'crouch': B((0, 0), (a + 0.35, 5), (H, 2), (H + 0.3, 4), (L - 0.5, 0)),
        'hipz': B((0, 0), (a + 0.35, 6), (H - 0.03, -9), (H + 0.3, -7), (L - 0.4, 0)),
        'lean': B((0, 0), (a + 0.35, -11), (H, 13), (H + 0.25, 10), (L - 0.4, 0)),
        'chest': B((0, 0), (a + 0.35, -8), (H, 10), (L - 0.4, 0)),
        'neck': B((0, 0), (a + 0.35, -28), (H, 32), (H + 0.3, 26), (H + 1.6, 12), (L - 0.3, 0)),
        'head': B((0, 0), (a + 0.35, -10), (H, 14), (L - 0.4, 0)),
        'yaw': B((0, 0), (a + 0.35, 14), (H, -30), (H + 0.25, -36), (H + 1.0, -14), (L - 0.3, 0)),
        'twist': B((0, 0), (a + 0.35, 10), (H, -18), (H + 0.25, -24), (L - 0.4, 0)),
        'roll': B((0, 0), (a + 0.35, 4), (H, -8), (L - 0.4, 0)),
        'hroll': B((0, 0), (H + 1.2, 0), (H + 1.35, 12), (H + 1.5, -12), (H + 1.65, 10), (H + 1.8, -8), (H + 1.95, 0)),
        'jaw': B((0, 0), (a + 0.35, 8), (H, 2), (H + 1.25, 6), (H + 1.5, 22), (H + 1.9, 4), (L - 0.3, 0)),
        'nose': B((0, 0), (H + 1.2, 0), (H + 1.4, 10), (H + 1.8, 0)),
        'shift': B((0, 0), (a + 0.35, 0.5), (H, -0.8), (L - 0.4, 0)),
        'fl_z': B((0, 0), (H - 0.3, 0), (H - 0.08, -12), (L - 0.9, -12), (L - 0.5, 0)),
        'fl_y': B((0, 0), (H - 0.3, 0), (H - 0.2, 9), (H - 0.06, 0), (L - 0.9, 0), (L - 0.7, 6), (L - 0.5, 0)),
        'tail': B((0, 0), (a + 0.35, 12), (H + 0.05, -22), (H + 0.4, 8), (L - 0.3, 0)),
        'tailp': B((0, 0), (a + 0.35, -2), (H, 9), (L - 0.4, 0)),
        'arms': B((0, 0), (a + 0.35, 10), (H, -18), (L - 0.4, 0)),
    }


def hip_check(H, L):
    """It loads onto its right leg and slams its hips and flank out to its left: the body rolls hard into the blow, the tail whips after it
    (the hip check chains into the left tail swipe), the head stays on the target."""
    a = H - 0.38
    return {
        'shift': B((0, 0), (a + 0.25, 0.9), (H, -0.9), (H + 0.3, -0.5), (L - 0.15, 0)),
        'crouch': B((0, 0), (a + 0.25, 4), (H, 3), (L - 0.15, 0)),
        'roll': B((0, 0), (a + 0.25, 8), (H, -16), (H + 0.15, -18), (L - 0.15, 0)),
        'twist': B((0, 0), (a + 0.25, 10), (H, -16), (L - 0.15, 0)),
        'yaw': B((0, 0), (a + 0.25, -12), (H, 14), (L - 0.15, 0)),
        'neck': B((0, 0), (a + 0.25, 6), (H, 12), (L - 0.15, 0)),
        'lean': B((0, 0), (a + 0.25, 2), (H, 4), (L - 0.15, 0)),
        'fl_z': B((0, 0), (a + 0.2, 0), (H - 0.1, 3), (L - 0.3, 3), (L - 0.15, 0)),
        'fl_y': B((0, 0), (a + 0.15, 0), (a + 0.3, 6), (H - 0.1, 0), (L - 0.15, 0)),
        'tail': B((0, 0), (a + 0.25, -18), (H + 0.05, 26), (L - 0.05, 4)),
        'jaw': B((0, 0), (H - 0.1, 8), (H, 16), (L - 0.15, 0)),
        'arms': B((0, 0), (H, -8), (L - 0.15, 0)),
    }


def back_kick(H, L):
    """For whoever stands behind: weight onto its right leg, the left foot drawn up and forward, then driven back hard with the heel, the
    nose dipping to raise the rear and the tail lifting clear; it looks back over its left shoulder; the foot stamps back down."""
    a = H - 0.4
    return {
        'shift': B((0, 0), (a + 0.2, 0.9), (H + 0.35, 0.9), (L - 0.4, 0)),
        'crouch': B((0, 0), (a + 0.2, 4), (H, 2), (H + 0.6, 4), (L - 0.4, 0)),
        'lean': B((0, 0), (a + 0.25, 8), (H, 14), (H + 0.3, 10), (L - 0.4, 0)),
        'neck': B((0, 0), (a + 0.25, -6), (H, -2), (L - 0.4, 0)),
        'yaw': B((0, 0), (a + 0.25, -30), (H, -38), (H + 0.5, -30), (L - 0.3, 0)),
        'twist': B((0, 0), (a + 0.25, -8), (H, -12), (L - 0.4, 0)),
        'fl_z': B((0, 0), (a + 0.3, -8), (H, 26), (H + 0.15, 24), (H + 0.5, 4), (H + 0.62, 0)),
        'fl_y': B((0, 0), (a + 0.3, 12), (H, 7), (H + 0.15, 9), (H + 0.5, 5), (H + 0.62, 0)),
        'fl_r': B((0, 0), (a + 0.3, 10), (H, 25), (H + 0.5, 0)),
        'tail': B((0, 0), (H, 8), (L - 0.4, 0)),
        'tailp': B((0, 0), (a + 0.25, 10), (H, 16), (L - 0.4, 0)),
        'jaw': B((0, 0), (H - 0.1, 10), (H + 0.1, 24), (H + 0.5, 4), (L - 0.4, 0)),
    }


def tail_swipe(H, L):
    """Its tail swept to its left-rear: wound the other way with the chest turned right, then the body twists hard left and the tail follows
    and overshoots (the tip peaks after the hit, from the lag), a pivot step with the right foot, a look back to where it struck."""
    a = H - 0.6
    return {
        'twist': B((0, 0), (a + 0.4, 16), (H - 0.05, -24), (H + 0.25, -30), (L - 0.25, 0)),
        'roll': B((0, 0), (a + 0.4, 4), (H, -8), (L - 0.25, 0)),
        'tail': B((0, 0), (a + 0.4, -24), (H - 0.1, 30), (H + 0.15, 46), (H + 0.5, 30), (L - 0.15, 0)),
        'tailp': B((0, 0), (a + 0.4, 4), (H, 2), (L - 0.2, 0)),
        'yaw': B((0, 0), (a + 0.4, -18), (H, -40), (H + 0.4, -30), (L - 0.2, 0)),
        'neck': B((0, 0), (a + 0.4, 4), (H, 10), (L - 0.2, 0)),
        'crouch': B((0, 0), (a + 0.4, 3), (H, 4), (L - 0.2, 0)),
        'lean': B((0, 0), (H, 5), (L - 0.2, 0)),
        'shift': B((0, 0), (a + 0.4, 0.5), (H, -0.6), (L - 0.2, 0)),
        'fr_z': B((0, 0), (H - 0.3, 0), (H - 0.05, 6), (L - 0.5, 6), (L - 0.25, 0)),
        'fr_y': B((0, 0), (H - 0.3, 0), (H - 0.18, 6), (H - 0.05, 0), (L - 0.5, 0), (L - 0.38, 5), (L - 0.25, 0)),
        'jaw': B((0, 0), (H, 14), (H + 0.4, 4), (L - 0.2, 0)),
    }


def tail_sweep(H, L):
    """The spin (BeastKit turns the body 300 degrees from the hit tick over 14 ticks: 1.2 file seconds): a deep wind-up the other way, then held
    low and leaned into the turn, tail stretched flat, feet shuffling under it; it comes out of the spin a little off balance."""
    spin = 14 * 1.7 / 20
    a = H - 0.9
    return {
        'twist': B((0, 0), (a + 0.6, -22), (H, 14), (H + spin, 16), (H + spin + 0.3, -6), (L - 0.1, 0)),
        'roll': B((0, 0), (a + 0.6, -6), (H + 0.1, 12), (H + spin, 12), (H + spin + 0.25, -4), (L - 0.1, 0)),
        'tail': B((0, 0), (a + 0.6, 28), (H + 0.1, -10), (H + spin, -14), (H + spin + 0.35, 10), (L, 0)),
        'tailp': B((0, 0), (a + 0.6, 6), (H, 2), (H + spin, 2), (L - 0.1, 0)),
        'crouch': B((0, 0), (a + 0.6, 6), (H + spin, 6), (L - 0.15, 0)),
        'lean': B((0, 0), (a + 0.6, 6), (H, 8), (H + spin, 8), (L - 0.15, 0)),
        'neck': B((0, 0), (a + 0.6, 10), (H, 6), (H + spin, 6), (L - 0.15, 0)),
        'yaw': B((0, 0), (a + 0.6, 26), (H, -14), (H + spin, -10), (L - 0.15, 0)),
        'jaw': B((0, 0), (a + 0.6, 6), (H, 22), (H + spin, 18), (L - 0.15, 0)),
        'arms': B((0, 0), (H, 14), (H + spin, 14), (L - 0.15, 0)),
        # the feet patter under the turn
        'fl_y': B((0, 0), *[(H + spin * k / 6, 7 if k % 2 == 0 else 0) for k in range(7)], (L, 0)),
        'fr_y': B((0, 0), *[(H + spin * k / 6, 0 if k % 2 == 0 else 7) for k in range(7)], (L, 0)),
        'shift': B((0, 0), *[(H + spin * k / 6, 0.5 if k % 2 == 0 else -0.5) for k in range(7)], (L - 0.1, 0)),
    }


def body_slam(H, L):
    """The leap (BeastKit throws the body at the hit): a deep crouch, the tail up, the head low; the legs drive it off the ground, tuck in the
    air; it lands at the hit with the whole weight: deep give at the knees, the head and tail slammed down, the jaw open on the impact."""
    up = H - 0.45
    return {
        'crouch': B((0, 0), (up - 0.1, 9), (up + 0.08, -5), (up + 0.25, -3), (H - 0.02, -2), (H + 0.08, 11), (H + 0.4, 6), (L - 0.25, 0)),
        'lean': B((0, 0), (up - 0.1, 10), (up + 0.1, -8), (H - 0.1, 6), (H + 0.05, 18), (H + 0.45, 8), (L - 0.25, 0)),
        'neck': B((0, 0), (up - 0.1, 18), (up + 0.15, -10), (H - 0.1, 10), (H + 0.05, 28), (H + 0.45, 12), (L - 0.2, 0)),
        'tailp': B((0, 0), (up - 0.1, 16), (up + 0.2, 4), (H, -10), (H + 0.3, -4), (L - 0.2, 0)),
        'tail': B((0, 0), (H, 0), (H + 0.15, 8), (H + 0.4, -5), (L - 0.1, 0)),
        'jaw': B((0, 0), (up, 10), (H - 0.1, 30), (H + 0.05, 55), (H + 0.5, 8), (L - 0.2, 0)),
        'arms': B((0, 0), (up, 10), (up + 0.2, -30), (H, -24), (H + 0.3, 0)),
        'fl_y': B((0, 0), (up + 0.05, 0), (up + 0.25, 16), (H - 0.12, 10), (H - 0.02, 0), (L, 0)),
        'fr_y': B((0, 0), (up + 0.1, 0), (up + 0.3, 16), (H - 0.1, 10), (H - 0.0, 0), (L, 0)),
        'fl_z': B((0, 0), (up + 0.25, -10), (H - 0.05, -4), (H, 0), (L, 0)),
        'fr_z': B((0, 0), (up + 0.3, -10), (H - 0.05, -4), (H, 0), (L, 0)),
        'fl_r': B((0, 0), (up - 0.1, 0), (up + 0.05, 30), (up + 0.25, 0), (L, 0)),
        'fr_r': B((0, 0), (up - 0.05, 0), (up + 0.1, 30), (up + 0.3, 0), (L, 0)),
    }


def fire_breath(H, L):
    """It rears and draws a long breath (the chest rises, the nose sail flares, the jaw parts), swings its head down to aim and pours fire
    from the hit, sweeping left to right, braced against it (the hips back, the legs set); it shakes the smoke off at the end."""
    pour = H + 1.5
    return {
        'crouch': B((0, 0), (0.6, -2), (H - 0.6, -2), (H - 0.1, 5), (pour, 5), (L - 0.4, 0)),
        'hipz': B((0, 0), (H - 0.6, 2), (H, 6), (pour, 6), (L - 0.4, 0)),
        'lean': B((0, 0), (0.6, -6), (H - 0.6, -10), (H, 6), (pour, 6), (L - 0.4, 0)),
        'chest': B((0, 0), (0.8, -8), (H - 0.6, -10), (H, 4), (pour, 4), (L - 0.4, 0)),
        'neck': B((0, 0), (0.8, -24), (H - 0.6, -32), (H - 0.05, 22), (pour, 18), (pour + 0.4, 6), (L - 0.3, 0)),
        'head': B((0, 0), (0.8, -12), (H - 0.6, -16), (H, -6), (pour, -6), (L - 0.4, 0)),
        'jaw': B((0, 0), (0.8, 12), (H - 0.6, 18), (H - 0.1, 58), (pour, 54), (pour + 0.3, 8), (pour + 0.9, 14), (L - 0.2, 0)),
        'nose': B((0, 0), (0.8, 6), (H - 0.6, 14), (H, 10), (pour, 10), (L - 0.4, 0)),
        'yaw': B((0, 0), (H - 0.1, -24), (pour, 26), (pour + 0.4, 6), (L - 0.3, 0)),
        'twist': B((0, 0), (H - 0.1, -8), (pour, 8), (L - 0.3, 0)),
        'hroll': B((0, 0), (pour + 0.5, 0), (pour + 0.65, 10), (pour + 0.8, -10), (pour + 0.95, 6), (pour + 1.1, 0)),
        'tailp': B((0, 0), (0.8, 6), (H, -2), (pour, -2), (L - 0.3, 0)),
        'tail': B((0, 0), (H - 0.1, 8), (pour, -8), (L - 0.3, 0)),
        'arms': B((0, 0), (0.8, 10), (H, -6), (L - 0.3, 0)),
        'shift': B((0, 0), (H - 0.1, -0.3), (pour, 0.3), (L - 0.3, 0)),
    }


def sneeze(H, L):
    """Ember sneeze: the nose itches (two sharp upward twitches with quick breaths), then a violent sneeze at the hit: the head whips down, the
    jaw snaps open, the whole body jolts forward; it shakes its head after."""
    return {
        'neck': B((0, 0), (0.25, -12), (0.35, -6), (0.55, -18), (0.65, -10), (H - 0.12, -22), (H, 34), (H + 0.15, 28), (L - 0.4, 0)),
        'head': B((0, 0), (0.25, -6), (0.35, 0), (0.55, -10), (0.65, -2), (H - 0.12, -14), (H, 18), (H + 0.2, 10), (L - 0.4, 0)),
        'jaw': B((0, 0), (0.3, 8), (0.4, 2), (0.6, 10), (0.7, 2), (H - 0.12, 14), (H + 0.02, 42), (H + 0.3, 6), (L - 0.4, 0)),
        'nose': B((0, 0), (0.3, 8), (0.4, 0), (0.6, 12), (0.7, 0), (H - 0.1, 16), (H + 0.1, 0)),
        'lean': B((0, 0), (H - 0.12, -6), (H, 10), (H + 0.3, 4), (L - 0.4, 0)),
        'hipz': B((0, 0), (H - 0.12, 3), (H, -5), (H + 0.4, -2), (L - 0.4, 0)),
        'crouch': B((0, 0), (H - 0.12, -1), (H, 4), (H + 0.4, 2), (L - 0.4, 0)),
        'hroll': B((0, 0), (H + 0.5, 0), (H + 0.65, 12), (H + 0.8, -12), (H + 0.95, 8), (H + 1.1, -4), (H + 1.25, 0)),
        'tail': B((0, 0), (H, 0), (H + 0.12, 10), (H + 0.35, -6), (H + 0.6, 0)),
        'tailp': B((0, 0), (H, 6), (H + 0.5, 0)),
        'fl_y': B((0, 0), (H + 0.05, 0), (H + 0.15, 5), (H + 0.28, 0)),
        'fl_z': B((0, 0), (H + 0.05, 0), (H + 0.25, -3), (L - 0.4, -3), (L - 0.1, 0)),
    }


def nose_blast(H, L):
    """The tell is the nose: the sail flares in growing pulses while it lowers its head and braces; at the hit the blast bursts out of its
    open mouth and the recoil throws its head up and its weight back."""
    return {
        'nose': B((0, 0), *[(0.2 + k * 0.22, (8 + k * 2.5) if k % 2 == 0 else 2) for k in range(10)], (H - 0.05, 30), (H + 0.15, 4), (L - 0.3, 0)),
        'crouch': B((0, 0), (0.6, 4), (H, 5), (H + 0.2, 2), (L - 0.3, 0)),
        'neck': B((0, 0), (0.6, 16), (H - 0.1, 22), (H + 0.08, -14), (H + 0.35, -4), (L - 0.3, 0)),
        'head': B((0, 0), (0.6, 6), (H - 0.1, 8), (H + 0.08, -12), (L - 0.3, 0)),
        'jaw': B((0, 0), (H - 0.15, 4), (H, 66), (H + 0.3, 20), (L - 0.2, 0)),
        'hipz': B((0, 0), (0.6, 2), (H - 0.1, 2), (H + 0.1, 8), (L - 0.3, 0)),
        'lean': B((0, 0), (0.6, 4), (H - 0.1, 6), (H + 0.1, -8), (L - 0.3, 0)),
        'tailp': B((0, 0), (0.6, 4), (H + 0.1, -6), (L - 0.3, 0)),
        'tail': B((0, 0), *[(0.2 + k * 0.4, 4 if k % 2 == 0 else -4) for k in range(5)], (H, 0), (L, 0)),
        'hroll': B((0, 0), *[(0.3 + k * 0.18, 3 if k % 2 == 0 else -3) for k in range(10)], (H, 0)),
    }


def roar(H, L, rear=1.0, aimed=False):
    """A roar: it draws itself up (rear: how far), the chest swelling, the head thrown up (or held at its prey when aimed), the jaw wide at the
    hit with a shaking tremor through the head, the arms flung out, the tail up and lashing; it settles."""
    end = H + (L - H) * 0.6
    neck = -32 * rear if not aimed else 8
    tremor = [(H + k * 0.06, (5 if k % 2 == 0 else -5)) for k in range(int((end - H) / 0.06))]
    return {
        'crouch': B((0, 0), (H - 0.6, 4), (H - 0.1, -3 * rear), (end, -3 * rear), (L - 0.3, 0)),
        'lean': B((0, 0), (H - 0.6, 6), (H - 0.1, -14 * rear if not aimed else 6), (end, -12 * rear if not aimed else 6), (L - 0.3, 0)),
        'chest': B((0, 0), (H - 0.6, 4), (H - 0.1, -10 * rear), (end, -8 * rear), (L - 0.3, 0)),
        'neck': B((0, 0), (H - 0.6, 18), (H - 0.1, neck), (end, neck * 0.9), (L - 0.3, 0)),
        'head': B((0, 0), (H - 0.6, 8), (H - 0.1, -16 if not aimed else -22), (end, -14 if not aimed else -20), (L - 0.3, 0)),
        'jaw': B((0, 0), (H - 0.6, 6), (H - 0.05, 64), (end, 60), (end + 0.25, 10), (L - 0.2, 0)),
        'hroll': B((0, 0), *tremor, (end + 0.05, 0)),
        'yaw': B((0, 0), *[(H + k * 0.33, (10 if k % 2 == 0 else -10)) for k in range(int((end - H) / 0.33))], (end + 0.1, 0)),
        'arms': B((0, 0), (H - 0.6, 6), (H - 0.05, -34), (end, -30), (L - 0.3, 0)),
        'tailp': B((0, 0), (H - 0.6, -4), (H, 14), (end, 12), (L - 0.3, 0)),
        'tail': B((0, 0), *[(H + k * 0.4, (12 if k % 2 == 0 else -12)) for k in range(int((end - H) / 0.4))], (end + 0.2, 0)),
        'nose': B((0, 0), (H - 0.1, 12), (end, 12), (L - 0.3, 0)),
    }


def stomp(H, L):
    """New (0.253): its answer to a player under its feet. It rears back a little and looks straight down between its legs, lifts its right
    foot high, and stamps it down at the hit with its weight behind it: the knees give, the head snaps lower, a snarl; then it settles."""
    return {
        'hipz': B((0, 0), (H - 0.35, 5), (H, -2), (L - 0.25, 0)),
        'lean': B((0, 0), (H - 0.35, -6), (H, 8), (H + 0.25, 4), (L - 0.25, 0)),
        'neck': B((0, 0), (H - 0.4, 34), (H, 44), (H + 0.3, 38), (L - 0.2, 0)),
        'head': B((0, 0), (H - 0.4, 14), (H, 20), (L - 0.2, 0)),
        'shift': B((0, 0), (H - 0.35, -0.9), (H, 0.6), (L - 0.25, 0)),
        'crouch': B((0, 0), (H - 0.35, 1), (H + 0.02, 6), (H + 0.3, 3), (L - 0.25, 0)),
        'fr_y': B((0, 0), (H - 0.42, 18), (H - 0.25, 20), (H, 0), (L, 0)),
        'fr_z': B((0, 0), (H - 0.42, -6), (H, -3), (L - 0.3, -3), (L - 0.1, 0)),
        'fr_r': B((0, 0), (H - 0.42, -10), (H, 0)),
        'jaw': B((0, 0), (H - 0.1, 12), (H + 0.05, 30), (H + 0.4, 6), (L - 0.2, 0)),
        'tailp': B((0, 0), (H - 0.35, 8), (H, -4), (L - 0.2, 0)),
        'tail': B((0, 0), (H, 0), (H + 0.12, 8), (H + 0.3, -4), (L, 0)),
        'arms': B((0, 0), (H - 0.35, 8), (H, -14), (L - 0.2, 0)),
    }


def lunge_bite(H, L):
    """The Hunt's Jaw Lunge: a longer, lower lunge than the bite, both feet driving, the head straight at the prey."""
    b = bite(H, L)
    b['hipz'] = B((0, 0), (H - 0.3, 5), (H - 0.03, -12), (H + 0.3, -10), (L - 0.4, 0))
    b['lean'] = B((0, 0), (H - 0.3, -6), (H, 17), (H + 0.3, 14), (L - 0.4, 0))
    b['yaw'] = B((0, 0), (H - 0.3, 6), (H, 4), (L - 0.3, 0))
    b['twist'] = B((0, 0), (H, 2), (L - 0.3, 0))
    b['fl_z'] = B((0, 0), (H - 0.25, 0), (H - 0.05, -9), (L - 0.6, -9), (L - 0.3, 0))
    b['fl_y'] = B((0, 0), (H - 0.25, 0), (H - 0.15, 7), (H - 0.04, 0), (L - 0.6, 0), (L - 0.45, 5), (L - 0.3, 0))
    return b


def tail_crash(H, L):
    """The Hunt's Tail Crash: the tail raised high behind it and brought down on the ground at the hit, the body pitching back to swing it."""
    return {
        'tailp': B((0, 0), (H - 0.6, 28), (H - 0.1, 30), (H, -14), (H + 0.2, -10), (L - 0.3, 0)),
        'tail': B((0, 0), (H - 0.6, 6), (H, -4), (L - 0.3, 0)),
        'lean': B((0, 0), (H - 0.6, 10), (H, -6), (H + 0.3, -3), (L - 0.3, 0)),
        'hipz': B((0, 0), (H - 0.6, -4), (H, 4), (L - 0.3, 0)),
        'crouch': B((0, 0), (H - 0.6, 3), (H, 6), (H + 0.3, 3), (L - 0.3, 0)),
        'neck': B((0, 0), (H - 0.6, 14), (H, -6), (L - 0.3, 0)),
        'yaw': B((0, 0), (H - 0.6, -24), (H, -30), (L - 0.3, 0)),
        'jaw': B((0, 0), (H, 16), (L - 0.3, 0)),
    }



# ---- round 3 (0.254): physical fire, its arms, stomps for leg-huggers

def searing_sweep(H, L):
    """Fire made physical (owner, 2026-11-14: no particle-only attacks): it rears and draws its breath, then drives its open, burning jaws down to
    the ground on its left and drags them across in front of it to its right, the head and neck the blow (a STRIKE on the head's zone for the
    whole sweep), the hips set back to brace; it tosses its head up out of the sweep and snorts the smoke away."""
    sweep = 1.35
    e = H + sweep
    return {
        'crouch': B((0, 0), (0.7, -2), (H - 0.35, -2), (H - 0.05, 6), (e, 6), (e + 0.3, 2), (L - 0.3, 0)),
        'hipz': B((0, 0), (H - 0.35, 3), (H, 5), (e, 6), (L - 0.3, 0)),
        'lean': B((0, 0), (0.7, -8), (H - 0.35, -12), (H - 0.02, 14), (e, 13), (e + 0.25, -4), (L - 0.3, 0)),
        'chest': B((0, 0), (0.7, -8), (H - 0.35, -10), (H, 8), (e, 8), (L - 0.3, 0)),
        'neck': B((0, 0), (0.7, -24), (H - 0.35, -32), (H - 0.02, 46), (e, 44), (e + 0.22, -16), (e + 0.6, 0), (L - 0.2, 0)),
        'head': B((0, 0), (0.7, -12), (H - 0.35, -16), (H, 10), (e, 10), (e + 0.22, -14), (L - 0.3, 0)),
        'yaw': B((0, 0), (H - 0.35, -10), (H - 0.02, -42), (H + sweep * 0.5, 0), (e, 42), (e + 0.4, 12), (L - 0.2, 0)),
        'twist': B((0, 0), (H - 0.02, -16), (e, 16), (L - 0.3, 0)),
        'roll': B((0, 0), (H, -5), (e, 5), (L - 0.3, 0)),
        'jaw': B((0, 0), (0.7, 14), (H - 0.35, 22), (H - 0.05, 60), (e, 56), (e + 0.22, 10), (e + 0.6, 18), (L - 0.2, 0)),
        'nose': B((0, 0), (0.7, 8), (H - 0.35, 16), (H, 12), (e, 12), (L - 0.3, 0)),
        'shift': B((0, 0), (H - 0.02, -0.5), (e, 0.5), (L - 0.3, 0)),
        'tail': B((0, 0), (H, 14), (e, -14), (e + 0.3, -4), (L - 0.1, 0)),
        'tailp': B((0, 0), (0.7, 6), (H, 4), (L - 0.3, 0)),
        'arms': B((0, 0), (0.7, 10), (H, -10), (e, -10), (L - 0.3, 0)),
        'hroll': B((0, 0), (e + 0.7, 0), (e + 0.85, 10), (e + 1.0, -10), (e + 1.15, 0)),
        'fl_z': B((0, 0), (H - 0.3, 0), (H - 0.08, -7), (L - 0.6, -7), (L - 0.35, 0)),
        'fl_y': B((0, 0), (H - 0.3, 0), (H - 0.2, 6), (H - 0.06, 0), (L - 0.6, 0), (L - 0.48, 5), (L - 0.35, 0)),
    }


def nose_ram(H, L):
    """Nose Ram (was a blast from nowhere): the sail on its nose flares in growing pulses (the tell) while it lowers its head and coils; at the hit
    it rams its blazing snout forward and down off both legs, the nose striking (a STRIKE on the head), and snaps its head up out of it."""
    return {
        'nose': B((0, 0), *[(0.2 + k * 0.2, (8 + k * 2.4) if k % 2 == 0 else 2) for k in range(int((H - 0.3) / 0.2))], (H - 0.05, 30), (H + 0.2, 10), (L - 0.2, 0)),
        'crouch': B((0, 0), (0.6, 5), (H - 0.1, 7), (H + 0.05, 2), (H + 0.3, 3), (L - 0.2, 0)),
        'hipz': B((0, 0), (0.6, 4), (H - 0.1, 6), (H + 0.02, -11), (H + 0.25, -9), (L - 0.2, 0)),
        'lean': B((0, 0), (0.6, 2), (H - 0.1, 0), (H + 0.02, 16), (H + 0.25, 12), (L - 0.2, 0)),
        'neck': B((0, 0), (0.6, 10), (H - 0.1, 4), (H + 0.02, 34), (H + 0.18, 26), (H + 0.35, -8), (L - 0.15, 0)),
        'head': B((0, 0), (0.6, 4), (H - 0.1, -4), (H + 0.02, 14), (H + 0.35, -10), (L - 0.15, 0)),
        'jaw': B((0, 0), (H - 0.1, 6), (H + 0.02, 0), (H + 0.35, 28), (L - 0.15, 0)),
        'tailp': B((0, 0), (0.6, 6), (H, 12), (L - 0.2, 0)),
        'tail': B((0, 0), *[(0.2 + k * 0.4, 4 if k % 2 == 0 else -4) for k in range(int(H / 0.4))], (H, 0), (H + 0.15, 8), (H + 0.4, 0)),
        'hroll': B((0, 0), *[(0.3 + k * 0.18, 3 if k % 2 == 0 else -3) for k in range(int((H - 0.3) / 0.18))], (H, 0)),
        'fl_z': B((0, 0), (H - 0.15, 0), (H, -8), (L - 0.4, -8), (L - 0.2, 0)),
        'fl_y': B((0, 0), (H - 0.15, 0), (H - 0.07, 7), (H, 0), (L - 0.4, 0), (L - 0.3, 5), (L - 0.2, 0)),
        'arms': B((0, 0), (H - 0.1, 10), (H, -16), (L - 0.2, 0)),
    }


def claw_rake(H, L):
    """Its arms: it leans in low over its prey and rakes down hard with its left arm, then its right a beat later, the claws hooking, the head
    low and following each rake, the chest turning into each one (a STRIKE on both arms and the head)."""
    h2 = H + 0.25
    return {
        'lean': B((0, 0), (H - 0.35, 6), (H, 14), (h2 + 0.2, 12), (L - 0.25, 0)),
        'hipz': B((0, 0), (H - 0.35, 2), (H, -6), (h2, -7), (L - 0.25, 0)),
        'crouch': B((0, 0), (H - 0.35, 3), (H, 5), (L - 0.25, 0)),
        'neck': B((0, 0), (H - 0.35, 14), (H, 26), (h2, 30), (L - 0.2, 0)),
        'yaw': B((0, 0), (H - 0.35, -8), (H, -14), (h2, 14), (L - 0.2, 0)),
        'twist': B((0, 0), (H - 0.35, 8), (H, -10), (h2, 10), (L - 0.2, 0)),
        'arml': B((0, 0), (H - 0.32, 40), (H - 0.04, -55), (H + 0.12, -50), (h2 + 0.2, -10), (L - 0.2, 0)),
        'armlz': B((0, 0), (H - 0.32, -14), (H, 8), (L - 0.2, 0)),
        'armle': B((0, 0), (H - 0.32, -20), (H, 30), (H + 0.15, 40), (L - 0.2, 0)),
        'armr': B((0, 0), (H - 0.1, 0), (h2 - 0.32, 40), (h2 - 0.04, -55), (h2 + 0.12, -50), (L - 0.2, 0)),
        'armrz': B((0, 0), (h2 - 0.32, 14), (h2, -8), (L - 0.2, 0)),
        'armre': B((0, 0), (h2 - 0.32, -20), (h2, 30), (h2 + 0.15, 40), (L - 0.2, 0)),
        'jaw': B((0, 0), (H - 0.2, 20), (h2, 34), (h2 + 0.3, 8), (L - 0.2, 0)),
        'tail': B((0, 0), (H, 10), (h2, -10), (L - 0.15, 0)),
        'shift': B((0, 0), (H, -0.5), (h2, 0.5), (L - 0.2, 0)),
        'fr_z': B((0, 0), (H - 0.3, 0), (H - 0.1, -8), (L - 0.4, -8), (L - 0.2, 0)),
        'fr_y': B((0, 0), (H - 0.3, 0), (H - 0.2, 7), (H - 0.08, 0), (L - 0.4, 0), (L - 0.3, 5), (L - 0.2, 0)),
    }


def pin_bite(H, L):
    """It lunges, its arms clamping in to pin its prey to its chest as the jaws close, then thrashes its head side to side with it (a STRIKE on the
    head and arms that holds for the thrash), and flings it away with a toss of the head."""
    th = H + 1.1
    thrash = [(H + 0.1 + k * 0.12, (24 if k % 2 == 0 else -24)) for k in range(int((th - H - 0.1) / 0.12))]
    return {
        'hipz': B((0, 0), (H - 0.35, 5), (H - 0.03, -10), (th, -7), (L - 0.3, 0)),
        'lean': B((0, 0), (H - 0.35, -5), (H, 16), (th, 12), (th + 0.2, -4), (L - 0.3, 0)),
        'crouch': B((0, 0), (H - 0.35, 3), (H, 4), (L - 0.3, 0)),
        'neck': B((0, 0), (H - 0.35, -18), (H, 36), (th, 30), (th + 0.2, -16), (L - 0.2, 0)),
        'head': B((0, 0), (H, 10), (th, 6), (th + 0.2, -16), (L - 0.3, 0)),
        'yaw': B((0, 0), *thrash, (th + 0.05, 0), (th + 0.2, 20), (L - 0.2, 0)),
        'hroll': B((0, 0), *[(t, -v * 0.5) for t, v in thrash], (th + 0.05, 0)),
        'twist': B((0, 0), *[(t, v * 0.3) for t, v in thrash], (th + 0.2, 12), (L - 0.2, 0)),
        'jaw': B((0, 0), (H - 0.35, 18), (H - 0.06, 70), (H + 0.04, 8), (th, 8), (th + 0.18, 50), (th + 0.5, 6), (L - 0.2, 0)),
        'arml': B((0, 0), (H - 0.3, -60), (H, -40), (th, -40), (th + 0.15, -10), (L - 0.2, 0)),
        'armr': B((0, 0), (H - 0.3, -60), (H, -40), (th, -40), (th + 0.15, -10), (L - 0.2, 0)),
        'armlz': B((0, 0), (H - 0.3, -20), (H, 16), (th, 16), (L - 0.2, 0)),
        'armrz': B((0, 0), (H - 0.3, 20), (H, -16), (th, -16), (L - 0.2, 0)),
        'armle': B((0, 0), (H, 45), (th, 45), (L - 0.2, 0)),
        'armre': B((0, 0), (H, 45), (th, 45), (L - 0.2, 0)),
        'tail': B((0, 0), *[(t + 0.08, -v * 0.6) for t, v in thrash], (th + 0.3, 0)),
        'tailp': B((0, 0), (H, 8), (L - 0.3, 0)),
        'fr_z': B((0, 0), (H - 0.25, 0), (H - 0.05, -10), (L - 0.5, -10), (L - 0.25, 0)),
        'fr_y': B((0, 0), (H - 0.25, 0), (H - 0.15, 8), (H - 0.04, 0), (L - 0.5, 0), (L - 0.38, 6), (L - 0.25, 0)),
    }


def stamps(times, L, feet='rl', lift=18, head=40):
    """A run of stamps for whoever hugs its legs: each foot raised high and driven down at its time, alternating, the hips dropping into each
    stamp, the head down between its legs watching, the tail lifting to balance the raised leg."""
    out = {'fl_y': [(0, 0)], 'fl_z': [(0, 0)], 'fr_y': [(0, 0)], 'fr_z': [(0, 0)], 'crouch': [(0, 0)], 'shift': [(0, 0)], 'jaw': [(0, 0)]}
    for i, t in enumerate(times):
        f = 'fr' if feet[i % len(feet)] == 'r' else 'fl'
        load = -0.9 if f == 'fr' else 0.9
        out[f + '_y'] += [(t - 0.36, 0), (t - 0.2, lift), (t - 0.12, lift), (t, 0)]
        out[f + '_z'] += [(t - 0.3, -5), (t, -3)]
        out['shift'] += [(t - 0.25, load), (t, -load * 0.6)]
        out['crouch'] += [(t - 0.22, 1), (t + 0.02, 6), (t + 0.18, 3)]
        out['jaw'] += [(t - 0.05, 10), (t + 0.05, 26), (t + 0.25, 8)]
    for k in ('fl_y', 'fl_z', 'fr_y', 'fr_z', 'crouch', 'shift', 'jaw'):
        out[k] = sorted(out[k]) + [(L - 0.15, 0)]
    out.update({
        'neck': B((0, 0), (times[0] - 0.4, head), (times[-1] + 0.2, head), (L - 0.15, 0)),
        'head': B((0, 0), (times[0] - 0.4, 16), (times[-1] + 0.2, 16), (L - 0.15, 0)),
        'lean': B((0, 0), (times[0] - 0.4, 6), (times[-1] + 0.2, 6), (L - 0.15, 0)),
        'hipz': B((0, 0), (times[0] - 0.4, 3), (times[-1] + 0.2, 3), (L - 0.15, 0)),
        'tailp': B((0, 0), (times[0] - 0.4, 8), (times[-1] + 0.2, 8), (L - 0.15, 0)),
        'tail': B((0, 0), *[(t + 0.1, 8 if i % 2 == 0 else -8) for i, t in enumerate(times)], (L, 0)),
        'arms': B((0, 0), (times[0] - 0.3, -10), (times[-1] + 0.2, -10), (L - 0.15, 0)),
    })
    return out


def belly_drop(H, L):
    """It rears up and drops its whole chest and belly onto the ground at the hit (the legs folding under it), crushing whoever is under it,
    the tail and head thrown up by the impact; it pushes itself back up."""
    return {
        'crouch': B((0, 0), (H - 0.5, -4), (H - 0.1, 2), (H, 18), (H + 0.5, 16), (L - 0.4, 0)),
        'lean': B((0, 0), (H - 0.5, -12), (H, 10), (H + 0.5, 8), (L - 0.4, 0)),
        'chest': B((0, 0), (H - 0.5, -8), (H, 8), (L - 0.4, 0)),
        'neck': B((0, 0), (H - 0.5, -20), (H, -4), (H + 0.15, -10), (H + 0.6, 4), (L - 0.3, 0)),
        'head': B((0, 0), (H, 0), (H + 0.15, -12), (L - 0.3, 0)),
        'tailp': B((0, 0), (H - 0.5, 6), (H, 4), (H + 0.12, 18), (H + 0.5, 6), (L - 0.3, 0)),
        'jaw': B((0, 0), (H - 0.5, 20), (H, 40), (H + 0.4, 10), (L - 0.3, 0)),
        'arms': B((0, 0), (H - 0.5, -30), (H, -12), (L - 0.3, 0)), 'armle': B((0, 0), (H - 0.1, 0), (H, -55), (L - 0.3, 0)), 'armre': B((0, 0), (H - 0.1, 0), (H, -55), (L - 0.3, 0)),
    }


# ---- round 3: reactions (the Hunt: docs/beasts/HUNT.md section 2) and its body in the world

def flinch(L, side):
    """Struck: the body recoils away from the blow (side: 'front', 'left', 'right', 'rear'), the head snapping away and back, a foot stepping to
    catch the weight, the tail flicking; quick, then back to stance."""
    k = {'front': (0, 1), 'left': (1, 0), 'right': (-1, 0), 'rear': (0, -1)}[side]
    lat, fwd = k
    return {
        'hipz': B((0, 0), (0.12, 5 * fwd), (0.4, 2 * fwd), (L - 0.1, 0)),
        'lean': B((0, 0), (0.1, -10 * fwd), (0.4, -3 * fwd), (L - 0.1, 0)),
        'roll': B((0, 0), (0.1, -12 * lat), (0.35, -4 * lat), (L - 0.1, 0)),
        'twist': B((0, 0), (0.12, 10 * lat), (L - 0.1, 0)),
        'neck': B((0, 0), (0.08, -22 * max(fwd, 0) + 6 * max(-fwd, 0)), (0.3, 4), (L - 0.1, 0)),
        'yaw': B((0, 0), (0.1, 26 * lat - 0 * fwd), (0.35, -6 * lat), (L - 0.1, 0)),
        'hroll': B((0, 0), (0.1, 14 * lat), (0.3, -4 * lat), (L - 0.1, 0)),
        'jaw': B((0, 0), (0.06, 30), (0.3, 10), (L - 0.1, 0)),
        'crouch': B((0, 0), (0.12, 4), (0.4, 1), (L - 0.1, 0)),
        'shift': B((0, 0), (0.1, 0.7 * lat), (L - 0.1, 0)),
        'tail': B((0, 0), (0.12, -16 * lat + (10 if side == 'rear' else 0)), (0.4, 6 * lat), (L, 0)),
        'tailp': B((0, 0), (0.12, 10 * (1 if side == 'rear' else 0.4)), (L - 0.1, 0)),
        'fl_z' if lat >= 0 else 'fr_z': B((0, 0), (0.08, 0), (0.22, 6 * fwd + 2), (L - 0.25, 6 * fwd + 2), (L - 0.08, 0)),
        'fl_y' if lat >= 0 else 'fr_y': B((0, 0), (0.06, 6), (0.2, 0), (L - 0.25, 0), (L - 0.16, 4), (L - 0.08, 0)),
        'arms': B((0, 0), (0.1, 20), (L - 0.1, 0)),
    }


def head_toss(L):
    """Struck on the head: it is thrown up and back, the head shaken, a snarl."""
    return {
        'neck': B((0, 0), (0.1, -30), (0.35, -12), (0.55, 4), (L - 0.1, 0)),
        'head': B((0, 0), (0.1, -20), (0.4, -4), (L - 0.1, 0)),
        'hroll': B((0, 0), (0.4, 0), (0.5, 14), (0.6, -14), (0.7, 8), (0.8, 0)),
        'jaw': B((0, 0), (0.1, 40), (0.4, 10), (0.6, 24), (L - 0.1, 0)),
        'lean': B((0, 0), (0.1, -8), (L - 0.1, 0)),
        'hipz': B((0, 0), (0.12, 4), (L - 0.1, 0)),
        'tailp': B((0, 0), (0.15, 8), (L - 0.1, 0)),
        'arms': B((0, 0), (0.1, 25), (L - 0.1, 0)),
    }


def break_reel(L):
    """A part broken: the big one. It rears up screaming, staggers back two steps, swings its head low and shakes it."""
    return {
        'lean': B((0, 0), (0.15, -18), (0.7, -10), (1.1, 10), (1.6, 6), (L - 0.2, 0)),
        'crouch': B((0, 0), (0.15, -3), (0.7, 0), (1.1, 6), (L - 0.2, 0)),
        'hipz': B((0, 0), (0.3, 6), (0.7, 9), (L - 0.3, 0)),
        'neck': B((0, 0), (0.15, -36), (0.7, -20), (1.1, 34), (1.6, 26), (L - 0.2, 0)),
        'head': B((0, 0), (0.15, -18), (1.1, 12), (L - 0.2, 0)),
        'jaw': B((0, 0), (0.12, 66), (0.7, 54), (0.9, 10), (1.3, 24), (L - 0.2, 0)),
        'hroll': B((0, 0), (1.2, 0), (1.32, 14), (1.44, -14), (1.56, 10), (1.68, -6), (1.8, 0)),
        'yaw': B((0, 0), (0.3, 10), (0.7, -10), (1.1, 6), (L - 0.2, 0)),
        'arms': B((0, 0), (0.15, -40), (0.7, -30), (1.1, 10), (L - 0.2, 0)),
        'tailp': B((0, 0), (0.15, 16), (0.7, 10), (1.1, -4), (L - 0.2, 0)),
        'tail': B((0, 0), (0.3, 14), (0.6, -14), (0.9, 10), (1.2, -6), (L, 0)),
        'fl_z': B((0, 0), (0.25, 0), (0.45, 9), (L - 0.4, 9), (L - 0.2, 0)),
        'fl_y': B((0, 0), (0.25, 7), (0.45, 0), (L - 0.4, 0), (L - 0.3, 5), (L - 0.2, 0)),
        'fr_z': B((0, 0), (0.5, 0), (0.7, 9), (L - 0.4, 9), (L - 0.2, 0)),
        'fr_y': B((0, 0), (0.5, 7), (0.7, 0), (L - 0.35, 0), (L - 0.25, 5), (L - 0.15, 0)),
    }


def stagger(L):
    """Its stance broken: it reels drunkenly side to side for two seconds, head hanging, legs stumbling, jaw slack."""
    sway = [(0.15 + k * 0.35, (14 if k % 2 == 0 else -14)) for k in range(int((L - 0.5) / 0.35))]
    return {
        'roll': B((0, 0), *sway, (L - 0.15, 0)),
        'shift': B((0, 0), *[(t, v / 14 * 0.8) for t, v in sway], (L - 0.15, 0)),
        'yaw': B((0, 0), *[(t + 0.1, -v) for t, v in sway], (L - 0.1, 0)),
        'hroll': B((0, 0), *[(t + 0.15, v * 1.2) for t, v in sway], (L - 0.1, 0)),
        'neck': B((0, 0), (0.2, 30), (L - 0.4, 26), (L - 0.1, 0)),
        'head': B((0, 0), (0.2, 12), (L - 0.3, 10), (L - 0.1, 0)),
        'jaw': B((0, 0), (0.2, 22), (L - 0.3, 18), (L - 0.1, 0)),
        'crouch': B((0, 0), (0.2, 5), (L - 0.3, 5), (L - 0.1, 0)),
        'lean': B((0, 0), (0.2, 8), (L - 0.3, 6), (L - 0.1, 0)),
        'tail': B((0, 0), *[(t + 0.2, v * 0.8) for t, v in sway], (L, 0)),
        'tailp': B((0, 0), (0.3, -6), (L - 0.2, 0)),
        'arms': B((0, 0), (0.3, 20), (L - 0.2, 0)),
        'fl_y': B((0, 0), *[(t, 6 if i % 2 == 0 else 0) for i, (t, v) in enumerate(sway)], (L, 0)),
        'fr_y': B((0, 0), *[(t, 0 if i % 2 == 0 else 6) for i, (t, v) in enumerate(sway)], (L, 0)),
        'fl_z': B((0, 0), *[(t, 4 if i % 2 == 0 else -2) for i, (t, v) in enumerate(sway)], (L, 0)),
        'fr_z': B((0, 0), *[(t, -2 if i % 2 == 0 else 4) for i, (t, v) in enumerate(sway)], (L, 0)),
    }


SIDE = dict(rootroll=78, rootx=-58, rooty=21)    # rooty measured in Blockbench: at 6 the lowest point sat 15 px under the ground    # lying on its right side: the whole body rolled about its feet, moved back over its hitbox


def knockdown(L):
    """Its legs taken out: it buckles, topples onto its side with a crash, legs kicking out, head bouncing, and lies there."""
    fall = 0.55
    out = {
        'crouch': B((0, 0), (0.25, 8), (fall, 4), (L, 4)),
        'rootroll': B((0, 0), (0.25, 10), (fall, SIDE['rootroll'] + 6), (fall + 0.15, SIDE['rootroll'] - 3), (fall + 0.3, SIDE['rootroll'])),
        'rootx': B((0, 0), (0.25, -6), (fall, SIDE['rootx']), (L, SIDE['rootx'])),
        'rooty': B((0, 0), (fall, SIDE['rooty']), (L, SIDE['rooty'])),
        'neck': B((0, 0), (0.2, -20), (fall, 10), (fall + 0.12, -14), (fall + 0.3, 6), (L, 4)),
        'yaw': B((0, 0), (fall, -20), (L, -14)),
        'jaw': B((0, 0), (0.2, 50), (fall + 0.1, 20), (L, 24)),
        'tail': B((0, 0), (fall, -20), (fall + 0.2, 10), (L, 4)),
        'tailp': B((0, 0), (0.25, 10), (fall, -8), (L, -4)),
        'arms': B((0, 0), (0.2, -40), (fall + 0.2, 20), (L, 10)),
        'fl_hip': B((0, 0), (0.2, 0), (fall, -35), (fall + 0.3, -20), (L, -25)),
        'fl_knee': B((0, 0), (fall, 30), (L, 20)),
        'fr_hip': B((0, 0), (0.3, 0), (fall + 0.1, -50), (fall + 0.4, -30), (L, -35)),
        'fr_knee': B((0, 0), (fall + 0.1, 40), (L, 30)),
    }
    return out


def down_struggle(L):
    """On its side: it kicks its legs, thrashes its tail, lifts its head and lets it fall, breathing hard: the opening of the fight. A loop."""
    kick = lambda ph: [(i * L / 6, (-55 if (i + ph) % 2 == 0 else -15)) for i in range(7)]
    return {
        'crouch': B((0, 4), (L, 4)),
        'rootroll': B((0, SIDE['rootroll']), (L, SIDE['rootroll'])), 'rootx': B((0, SIDE['rootx']), (L, SIDE['rootx'])),
        'rooty': B((0, SIDE['rooty']), (L * 0.25, SIDE['rooty'] + 1.5), (L * 0.5, SIDE['rooty']), (L * 0.75, SIDE['rooty'] + 1.5), (L, SIDE['rooty'])),
        'neck': B((0, 4), (L * 0.3, -18), (L * 0.5, 2), (L * 0.8, -10), (L, 4)),
        'yaw': B((0, -14), (L * 0.3, -24), (L * 0.6, -10), (L, -14)),
        'jaw': B((0, 24), (L * 0.3, 44), (L * 0.5, 16), (L * 0.8, 34), (L, 24)),
        'tail': B((0, 4), (L * 0.25, 22), (L * 0.5, -10), (L * 0.75, 18), (L, 4)),
        'tailp': B((0, -4), (L * 0.5, 6), (L, -4)),
        'fl_hip': B(*kick(0)), 'fl_knee': B(*[(t, -v * 0.6) for t, v in kick(1)]),
        'fr_hip': B(*kick(1)), 'fr_knee': B(*[(t, -v * 0.6) for t, v in kick(0)]),
        'arms': B((0, 10), (L * 0.5, -20), (L, 10)),
        'chest': B((0, 0), (L * 0.25, -3), (L * 0.5, 0), (L * 0.75, -3), (L, 0)),
    }


def get_up(L):
    """It rolls back onto its feet: legs drawn in, a heave of the chest, a scramble, up, a shake."""
    up = L * 0.55
    return {
        'rootroll': B((0, SIDE['rootroll']), (L * 0.2, SIDE['rootroll'] + 4), (up, 0)),
        'rootx': B((0, SIDE['rootx']), (up, 0)),
        'rooty': B((0, SIDE['rooty']), (up * 0.6, SIDE['rooty'] + 6), (up, 0)),
        'crouch': B((0, 4), (up, 10), (up + 0.3, 2), (L - 0.15, 0)),
        'neck': B((0, 4), (L * 0.2, -24), (up, 20), (up + 0.25, -6), (L - 0.15, 0)),
        'jaw': B((0, 24), (L * 0.2, 40), (up, 10), (L - 0.15, 0)),
        'fl_hip': B((0, -25), (L * 0.25, -60), (up, 0)), 'fl_knee': B((0, 20), (L * 0.25, 60), (up, 0)),
        'fr_hip': B((0, -35), (L * 0.3, -60), (up, 0)), 'fr_knee': B((0, 30), (L * 0.3, 60), (up, 0)),
        'hroll': B((0, 0), (up + 0.2, 0), (up + 0.32, 12), (up + 0.44, -12), (up + 0.56, 0)),
        'tail': B((0, 4), (up, -10), (up + 0.3, 6), (L, 0)),
        'arms': B((0, 10), (up, -20), (L - 0.1, 0)),
    }


def death(L):
    """It staggers, a last roar that chokes off, the legs fold and it crashes onto its side; a last shuddering breath, the head falls."""
    fall = 1.2
    return {
        'crouch': B((0, 0), (0.6, 4), (fall, 10), (L, 6)),
        'neck': B((0, 0), (0.3, -28), (0.7, -24), (fall, 16), (fall + 0.15, -6), (fall + 0.35, 10), (L - 0.5, 12), (L, 16)),
        'head': B((0, 0), (0.3, -14), (fall, 8), (L, 10)),
        'jaw': B((0, 0), (0.3, 60), (0.8, 50), (fall, 20), (L - 0.6, 26), (L - 0.4, 12), (L, 18)),
        'lean': B((0, 0), (0.3, -10), (fall, 12), (L, 8)),
        'roll': B((0, 0), (0.5, 8), (0.8, -6), (fall, 6)),
        'rootroll': B((0, 0), (fall - 0.3, 14), (fall, SIDE['rootroll'] + 6), (fall + 0.15, SIDE['rootroll'] - 3), (fall + 0.3, SIDE['rootroll']), (L, SIDE['rootroll'])),
        'rootx': B((0, 0), (fall - 0.3, -8), (fall, SIDE['rootx']), (L, SIDE['rootx'])),
        'rooty': B((0, 0), (fall, SIDE['rooty']), (L, SIDE['rooty'])),
        'chest': B((0, 0), (L - 0.9, 0), (L - 0.6, -5), (L - 0.3, 1), (L, 0)),
        'tail': B((0, 0), (fall, -16), (fall + 0.25, 8), (L, 4)),
        'tailp': B((0, 0), (0.3, 10), (fall, -10), (L, -8)),
        'arms': B((0, 0), (0.3, -40), (fall + 0.2, 20), (L, 14)),
        'fl_hip': B((0, 0), (fall - 0.2, 0), (fall, -30), (L, -20)), 'fl_knee': B((0, 0), (fall, 30), (L, 25)),
        'fr_hip': B((0, 0), (fall - 0.1, 0), (fall + 0.1, -40), (L, -30)), 'fr_knee': B((0, 0), (fall + 0.1, 40), (L, 35)),
    }


def rest_down(L):
    """Back at its den: it turns, sinks onto its belly (legs folding), lowers its chest and neck, curls its tail round and settles its head."""
    down = L * 0.7
    return {
        'crouch': B((0, 0), (down, 20), (L, 20)),
        'lean': B((0, 0), (down * 0.6, 8), (down, 4), (L, 4)),
        'neck': B((0, 0), (down * 0.5, 20), (down, 20), (L, 22)),
        'head': B((0, 0), (down, 10), (L, 12)),
        'yaw': B((0, 0), (down, -20), (L, -24)),
        'tail': B((0, 0), (down * 0.5, 10), (L, 30)),
        'tailp': B((0, 0), (down, -6), (L, -8)),
        'jaw': B((0, 0), (down * 0.5, 16), (down, 4), (L, 2)),
        'arms': B((0, 0), (down, -10), (L, -10)), 'armle': B((0, 0), (0.01, -55), (99, -55)), 'armre': B((0, 0), (0.01, -55), (99, -55)),
    }


def sleep(L):
    """Asleep on its belly, head down, tail curled: slow deep breaths, a twitch of the tail, the nose sail flickering in a dream. A loop."""
    br = [(i * L / 4, (3 if i % 2 else -1)) for i in range(5)]
    return {
        'crouch': B((0, 20), (L, 20)), 'lean': B((0, 4), (L, 4)),
        'neck': B((0, 22), (L, 22)), 'head': B((0, 12), (L, 12)), 'yaw': B((0, -24), (L, -24)),
        'chest': B(*[(t, -v) for t, v in br]),
        'tail': B((0, 30), (L * 0.6, 30), (L * 0.65, 36), (L * 0.75, 30), (L, 30)), 'tailp': B((0, -8), (L, -8)),
        'jaw': B((0, 2), (L * 0.5, 4), (L, 2)), 'arms': B((0, -10), (L, -10)), 'armle': B((0, 0), (0.01, -55), (99, -55)), 'armre': B((0, 0), (0.01, -55), (99, -55)),
        'nose': B((0, 0), (L * 0.4, 0), (L * 0.45, 6), (L * 0.5, 0), (L, 0)),
    }


def wake(L):
    """Woken by a blow or a sound: its head jerks up, it scrambles to its feet, faces the threat with a snarl."""
    return {
        'crouch': B((0, 20), (0.3, 24), (L * 0.55, 0), (L * 0.7, 3), (L - 0.1, 0)),
        'lean': B((0, 4), (L * 0.55, -6), (L - 0.1, 0)),
        'neck': B((0, 22), (0.2, -10), (L * 0.55, -20), (L * 0.8, 10), (L - 0.1, 0)),
        'head': B((0, 12), (0.2, -6), (L - 0.1, 0)),
        'yaw': B((0, -24), (0.25, 10), (L - 0.1, 0)),
        'tail': B((0, 30), (L * 0.5, -6), (L - 0.1, 0)), 'tailp': B((0, -8), (L * 0.5, 10), (L - 0.1, 0)),
        'jaw': B((0, 2), (0.2, 30), (L * 0.8, 40), (L - 0.1, 0)),
        'arms': B((0, -10), (L * 0.5, -10), (L - 0.1, 0)), 'armle': B((0, -55), (L * 0.5, 0)), 'armre': B((0, -55), (L * 0.5, 0)),
    }


def flee_start(L):
    """It breaks off: a pained, ragged roar, head low, then it wheels away."""
    return {
        'neck': B((0, 0), (0.3, -24), (0.9, -18), (1.2, 20), (L - 0.1, 10)),
        'jaw': B((0, 0), (0.3, 54), (0.9, 40), (1.2, 10), (L, 6)),
        'yaw': B((0, 0), (1.1, 0), (L - 0.1, 30)),
        'twist': B((0, 0), (1.1, 0), (L - 0.1, 18)),
        'lean': B((0, 0), (0.3, -6), (1.2, 8), (L, 6)),
        'tail': B((0, 0), (1.1, 0), (L, -20)),
        'hroll': B((0, 0), (0.5, 0), (0.6, 8), (0.7, -8), (0.8, 0)),
        'arms': B((0, 0), (0.3, -20), (L, 10)),
        'fr_z': B((0, 0), (1.2, 0), (L - 0.2, -8)), 'fr_y': B((0, 0), (1.2, 0), (1.4, 7), (L - 0.2, 0)),
    }


def alert(L):
    """Something caught its attention: it stiffens, head up and turned, nose sail flaring as it scents, a low warning rumble."""
    return {
        'neck': B((0, 0), (0.25, -16), (L - 0.4, -14), (L - 0.1, 0)),
        'yaw': B((0, 0), (0.25, 22), (L - 0.4, 18), (L - 0.1, 0)),
        'crouch': B((0, 0), (0.25, -2), (L - 0.3, -2), (L - 0.1, 0)),
        'nose': B((0, 0), (0.4, 12), (0.6, 4), (0.8, 14), (L - 0.3, 6), (L - 0.1, 0)),
        'jaw': B((0, 0), (0.5, 4), (0.8, 12), (L - 0.3, 6), (L - 0.1, 0)),
        'tailp': B((0, 0), (0.3, 6), (L - 0.2, 0)),
    }


def last_stand(L):
    """Nearly dead and cornered: it plants itself, sails flared, and roars a last, ragged challenge, shaking."""
    return roar(L * 0.4, L, rear=1.3)


def fall_loop(L):
    """Falling: legs reaching down for the ground, toes spread, arms out, the tail up and back for balance, the head up looking down. A loop."""
    return {
        'crouch': B((0, -3), (L, -3)), 'lean': B((0, -6), (L * 0.5, -8), (L, -6)),
        'fl_y': B((0, -2), (L, -2)), 'fr_y': B((0, -2), (L, -2)), 'fl_z': B((0, -6), (L * 0.5, -3), (L, -6)), 'fr_z': B((0, -3), (L * 0.5, -6), (L, -3)),
        'neck': B((0, 10), (L * 0.5, 14), (L, 10)), 'head': B((0, -10), (L, -10)),
        'jaw': B((0, 20), (L * 0.5, 26), (L, 20)),
        'arms': B((0, -40), (L * 0.5, -46), (L, -40)), 'tailp': B((0, 14), (L * 0.5, 18), (L, 14)),
        'tail': B((0, 4), (L * 0.5, -4), (L, 4)),
    }


def land(L):
    """Landing heavy: the knees give deep, the chest drops, the head and tail whip down then up; it rises back to stance."""
    return {
        'crouch': B((0, 0), (0.08, 14), (0.35, 8), (L - 0.1, 0)),
        'lean': B((0, 0), (0.08, 10), (0.4, 4), (L - 0.1, 0)),
        'neck': B((0, 0), (0.08, 20), (0.25, -10), (0.5, 4), (L - 0.1, 0)),
        'tailp': B((0, 0), (0.08, -14), (0.3, 8), (L - 0.1, 0)),
        'jaw': B((0, 0), (0.08, 24), (0.4, 6), (L - 0.1, 0)),
        'arms': B((0, 0), (0.08, 20), (0.4, -6), (L - 0.1, 0)),
    }



# ---- round 4 (0.254): thirteen more, a true fire beast (owner, 2026-11-14)

def twin_fang_rush(L, hits):
    """Left, right, left: three bites in a quarter second each, a step forward into every one, the body swinging from side to side behind its jaws."""
    out = {'jaw': [(0, 0)], 'yaw': [(0, 0)], 'twist': [(0, 0)], 'roll': [(0, 0)], 'neck': [(0, 0)], 'hipz': [(0, 0)], 'tail': [(0, 0)],
           'fl_z': [(0, 0)], 'fl_y': [(0, 0)], 'fr_z': [(0, 0)], 'fr_y': [(0, 0)], 'shift': [(0, 0)]}
    for i, h in enumerate(hits):
        sd = -1 if i % 2 == 0 else 1                     # left, right, left
        f = 'fl' if sd < 0 else 'fr'
        out['jaw'] += [(h - 0.18, 66), (h + 0.02, 4)]
        out['yaw'] += [(h - 0.15, 12 * -sd), (h, 30 * sd)]
        out['twist'] += [(h - 0.15, 6 * -sd), (h, 14 * sd)]
        out['roll'] += [(h, -6 * sd)]
        out['neck'] += [(h - 0.16, -6), (h, 38)]
        out['hipz'] += [(h - 0.15, 2 - 4 * i), (h, -6 - 4 * i)]
        out['tail'] += [(h + 0.06, -18 * sd)]
        out['shift'] += [(h, 0.7 * sd)]
        out[f + '_z'] += [(h - 0.2, 0), (h - 0.05, -9)]
        out[f + '_y'] += [(h - 0.22, 0), (h - 0.14, 8), (h - 0.04, 0)]
    end = hits[-1]
    for k in out:
        out[k] = sorted(out[k]) + [(end + 0.35, out[k][-1][1] if k.endswith('_z') else 0), (L - 0.2, 0)]
    out['fl_z'] = out['fl_z'][:-2] + [(L - 0.5, out['fl_z'][-3][1]), (L - 0.2, 0)]
    out['fr_z'] = out['fr_z'][:-2] + [(L - 0.5, out['fr_z'][-3][1]), (L - 0.2, 0)]
    out.update({'lean': B((0, 0), (hits[0] - 0.2, 4), (hits[0], 14), (end + 0.2, 12), (L - 0.2, 0)),
                'crouch': B((0, 0), (hits[0], 3), (L - 0.2, 0)), 'arms': B((0, 0), (hits[0], -20), (L - 0.2, 0)),
                'tailp': B((0, 0), (hits[0], 8), (L - 0.2, 0))})
    return out


def side_swipe(H, L):
    """Its head and neck swung sideways like a club, from its right round to its left at the height of a man, the chest whipping round
    behind it, a hop of the feet; whoever stands at its flank is batted away."""
    return {
        'yaw': B((0, 0), (H - 0.4, 34), (H - 0.06, 20), (H + 0.12, -46), (H + 0.4, -36), (L - 0.2, 0)),
        'twist': B((0, 0), (H - 0.4, 18), (H, -10), (H + 0.15, -24), (L - 0.2, 0)),
        'roll': B((0, 0), (H - 0.4, 8), (H + 0.1, -12), (L - 0.2, 0)),
        'neck': B((0, 0), (H - 0.4, 14), (H, 30), (H + 0.3, 24), (L - 0.2, 0)),
        'hroll': B((0, 0), (H - 0.4, -10), (H + 0.12, 18), (L - 0.2, 0)),
        'lean': B((0, 0), (H - 0.4, 2), (H, 10), (L - 0.2, 0)),
        'crouch': B((0, 0), (H - 0.4, 4), (H, 3), (L - 0.2, 0)),
        'jaw': B((0, 0), (H - 0.2, 18), (H + 0.1, 34), (H + 0.4, 6), (L - 0.2, 0)),
        'shift': B((0, 0), (H - 0.4, 0.8), (H + 0.1, -0.8), (L - 0.2, 0)),
        'tail': B((0, 0), (H - 0.4, -20), (H + 0.15, 30), (H + 0.5, -8), (L, 0)),
        'fl_y': B((0, 0), (H - 0.1, 0), (H, 6), (H + 0.12, 0)), 'fr_y': B((0, 0), (H, 0), (H + 0.08, 6), (H + 0.2, 0)),
        'arms': B((0, 0), (H, -14), (L - 0.2, 0)),
    }


def spin_kick(L, sweep, kick):
    """A pivot on its left leg: the tail swept round low behind it, and as the body comes back round the right foot kicks out backward at
    whoever dodged behind (both blows in one window)."""
    return {
        'twist': B((0, 0), (sweep - 0.35, 18), (sweep, -30), (kick - 0.1, -10), (kick, 8), (L - 0.2, 0)),
        'tail': B((0, 0), (sweep - 0.35, -26), (sweep + 0.05, 44), (kick, 10), (L, 0)),
        'tailp': B((0, 0), (sweep - 0.3, 2), (sweep, -2), (kick, 12), (L - 0.2, 0)),
        'shift': B((0, 0), (sweep - 0.35, -0.9), (kick + 0.3, -0.9), (L - 0.3, 0)),
        'lean': B((0, 0), (sweep, 4), (kick, 14), (kick + 0.3, 8), (L - 0.3, 0)),
        'yaw': B((0, 0), (sweep - 0.35, -14), (sweep, -34), (kick, 30), (L - 0.2, 0)),
        'neck': B((0, 0), (kick - 0.2, -4), (kick, -8), (L - 0.2, 0)),
        'crouch': B((0, 0), (sweep - 0.35, 4), (kick, 2), (L - 0.3, 0)),
        'fr_z': B((0, 0), (kick - 0.35, -8), (kick, 26), (kick + 0.15, 22), (kick + 0.5, 0)),
        'fr_y': B((0, 0), (kick - 0.35, 12), (kick, 8), (kick + 0.5, 0)),
        'fr_r': B((0, 0), (kick - 0.3, 10), (kick, 25), (kick + 0.5, 0)),
        'jaw': B((0, 0), (sweep, 14), (kick, 26), (L - 0.2, 0)),
    }


def quake_stomp(H, L):
    """It rears tall on its left leg, the right foot raised as high as its knee will go, and drives it down with its whole weight: the knees
    give, the head and tail are thrown down then up by the shock (the ground bursts round it: AnjanathMoves.quake)."""
    return {
        'lean': B((0, 0), (H - 0.5, -14), (H - 0.1, -12), (H, 12), (H + 0.3, 6), (L - 0.3, 0)),
        'chest': B((0, 0), (H - 0.5, -8), (H, 8), (L - 0.3, 0)),
        'crouch': B((0, 0), (H - 0.5, -4), (H - 0.1, -3), (H + 0.03, 9), (H + 0.35, 5), (L - 0.3, 0)),
        'hipz': B((0, 0), (H - 0.5, 4), (H, -2), (L - 0.3, 0)),
        'shift': B((0, 0), (H - 0.5, -1), (H, 0.6), (L - 0.3, 0)),
        'fr_y': B((0, 0), (H - 0.55, 24), (H - 0.15, 24), (H, 0), (L, 0)),
        'fr_z': B((0, 0), (H - 0.55, -10), (H, -4), (L - 0.4, -4), (L - 0.15, 0)),
        'fr_r': B((0, 0), (H - 0.5, -12), (H, 0)),
        'neck': B((0, 0), (H - 0.5, -26), (H, 30), (H + 0.15, 10), (H + 0.4, 20), (L - 0.3, 0)),
        'head': B((0, 0), (H - 0.5, -10), (H, 10), (L - 0.3, 0)),
        'jaw': B((0, 0), (H - 0.5, 30), (H, 60), (H + 0.5, 12), (L - 0.3, 0)),
        'tailp': B((0, 0), (H - 0.5, 16), (H, -10), (H + 0.2, 8), (L - 0.3, 0)),
        'tail': B((0, 0), (H, 0), (H + 0.15, 12), (H + 0.4, -8), (L, 0)),
        'arms': B((0, 0), (H - 0.5, -40), (H, 20), (L - 0.3, 0)),
        'nose': B((0, 0), (H - 0.3, 14), (H + 0.3, 4), (L - 0.3, 0)),
    }


def ground_plow(H, L, hold):
    """It rams its lower jaw into the earth at the hit and drives forward with its legs churning, head down, the ground fanning up ahead of it
    (AnjanathMoves.plow), then heaves its head up out of the furrow."""
    e = H + hold
    churn = [(H + k * 0.14, (8 if k % 2 == 0 else 0)) for k in range(int(hold / 0.14))]
    return {
        'neck': B((0, 0), (H - 0.4, -10), (H, 48), (e, 46), (e + 0.2, -16), (L - 0.2, 0)),
        'head': B((0, 0), (H, 16), (e, 16), (e + 0.2, -16), (L - 0.2, 0)),
        'lean': B((0, 0), (H - 0.4, -6), (H, 18), (e, 18), (e + 0.25, -2), (L - 0.3, 0)),
        'crouch': B((0, 0), (H - 0.4, 3), (H, 8), (e, 8), (L - 0.3, 0)),
        'hipz': B((0, 0), (H - 0.4, 4), (H, -10), (e, -10), (L - 0.3, 0)),
        'jaw': B((0, 0), (H - 0.1, 30), (H, 20), (e, 20), (e + 0.2, 50), (L - 0.2, 0)),
        'tailp': B((0, 0), (H, 14), (e, 14), (L - 0.2, 0)),
        'tail': B((0, 0), *[(t, (8 if i % 2 == 0 else -8)) for i, (t, _) in enumerate(churn)], (L, 0)),
        'fl_y': B((0, 0), *churn, (e, 0)), 'fr_y': B((0, 0), *[(t, 8 - v) for t, v in churn], (e, 0)),
        'fl_z': B((0, 0), *[(t, (6 if v else -4)) for t, v in churn], (e + 0.3, 0)),
        'fr_z': B((0, 0), *[(t, (-4 if v else 6)) for t, v in churn], (e + 0.3, 0)),
        'arms': B((0, 0), (H, 20), (e, 20), (L - 0.2, 0)),
    }


def magma_breath(H, L):
    """It rears and draws breath, sails and nose flaring, then plunges its open jaws at the ground before it and breathes fire straight down into
    the earth (the pillars march out from there: AnjanathMoves.magmaLine), braced and shuddering, until it pulls back."""
    pour = H + 0.9
    return {
        'lean': B((0, 0), (H - 0.6, -12), (H, 16), (pour, 15), (L - 0.3, 0)),
        'chest': B((0, 0), (H - 0.6, -10), (H, 8), (pour, 8), (L - 0.3, 0)),
        'crouch': B((0, 0), (H - 0.6, -2), (H, 6), (pour, 6), (L - 0.3, 0)),
        'hipz': B((0, 0), (H, 5), (pour, 6), (L - 0.3, 0)),
        'neck': B((0, 0), (H - 0.6, -34), (H, 50), (pour, 48), (pour + 0.25, -8), (L - 0.2, 0)),
        'head': B((0, 0), (H - 0.6, -14), (H, 18), (pour, 18), (L - 0.3, 0)),
        'jaw': B((0, 0), (H - 0.6, 20), (H - 0.05, 64), (pour, 60), (pour + 0.3, 10), (L - 0.2, 0)),
        'nose': B((0, 0), (H - 0.6, 18), (pour, 16), (L - 0.3, 0)),
        'hroll': B((0, 0), *[(H + k * 0.08, (3 if k % 2 == 0 else -3)) for k in range(int(0.9 / 0.08))], (pour + 0.05, 0)),
        'tailp': B((0, 0), (H - 0.6, 8), (H, 12), (L - 0.3, 0)),
        'arms': B((0, 0), (H - 0.6, 10), (H, -10), (L - 0.3, 0)),
    }


def inferno_slam(H, L):
    """Enraged: it sinks deep, sails flared, and springs up off both legs to slam both feet down together; the shock rolls out in rings of fire
    (AnjanathMoves.infernoRing)."""
    up = H - 0.3
    return {
        'crouch': B((0, 0), (up - 0.25, 9), (up, -6), (H - 0.03, -4), (H + 0.05, 12), (H + 0.4, 6), (L - 0.3, 0)),
        'lean': B((0, 0), (up - 0.25, 10), (up, -12), (H, 14), (H + 0.4, 6), (L - 0.3, 0)),
        'neck': B((0, 0), (up - 0.25, 20), (up, -30), (H, 34), (H + 0.4, 10), (L - 0.3, 0)),
        'jaw': B((0, 0), (up, 40), (H, 66), (H + 0.6, 14), (L - 0.3, 0)),
        'nose': B((0, 0), (up - 0.5, 20), (H + 0.5, 20), (L - 0.3, 0)),
        'tailp': B((0, 0), (up, 18), (H, -12), (H + 0.3, 6), (L - 0.3, 0)),
        'arms': B((0, 0), (up, -40), (H, 20), (L - 0.3, 0)),
        'fl_y': B((0, 0), (up - 0.05, 0), (up + 0.12, 10), (H - 0.02, 4), (H, 0)), 'fr_y': B((0, 0), (up - 0.05, 0), (up + 0.12, 10), (H - 0.02, 4), (H, 0)),
        'fl_r': B((0, 0), (up - 0.1, 0), (up, 30), (up + 0.15, 0)), 'fr_r': B((0, 0), (up - 0.1, 0), (up, 30), (up + 0.15, 0)),
    }


def rampage_run(L):
    """The Rampage's run (BeastKit plays it through the dash): its sprint, head low and forward, the jaws snapping three times a second."""
    c = gait(0.75, 13.0 * 0.30 * 0.75 * 16 / DRAW, 0.30, 16, body_drop=3, lean=14, head_low=18, roll=3, bob=3.6, tail_amp=1.5, tail_lift=4, arms=12)
    out = Clip(L, loop=False)
    keys = sorted(c.bones['walk' if False else 'LegLeft']['rotation'], key=float)
    n = len(keys) - 1
    reps = int(round(L / 0.75))
    for b, chs in c.bones.items():
        for ch, kv in chs.items():
            ks = sorted(kv, key=float)
            for r_ in range(reps):
                for k in ks[:-1] if r_ < reps - 1 else ks:
                    out.key(b, ch, float(k) + r_ * 0.75, kv[k])
    for i in range(int(L / 0.33) + 1):   # snapping
        t = i * 0.33
        out.key('Jaw', 'rotation', min(L, t), [55, 0, 0])
        out.key('Jaw', 'rotation', min(L, t + 0.12), [4, 0, 0])
    return out


def pounce(H, L):
    """A leap onto its prey that lands with its right foot planted on it, its weight bearing down and its head snapping down to bite (Pin Bite follows)."""
    b = body_slam(H, L)
    b['fr_z'] = B((0, 0), (H - 0.45, -10), (H - 0.05, -14), (H, -12), (L - 0.4, -12), (L - 0.15, 0))
    b['fr_y'] = B((0, 0), (H - 0.4, 16), (H - 0.1, 12), (H, 2), (L - 0.4, 2), (L - 0.25, 6), (L - 0.15, 0))
    b['neck'] = B((0, 0), (H - 0.55, 18), (H - 0.2, -10), (H, 30), (H + 0.15, 44), (H + 0.5, 40), (L - 0.2, 0))
    b['jaw'] = B((0, 0), (H - 0.2, 40), (H + 0.1, 70), (H + 0.2, 6), (L - 0.2, 0))
    return b


def grapple_drag(H, L):
    """It lunges and its jaws close on its prey (a STRIKE), then it backs away dragging it along the ground, head low and clamped, shaking it, its
    feet stepping backward, until it heaves its head up and flings it (AnjanathMoves.grapple)."""
    drag = H + 1.4
    steps = [(H + 0.1 + k * 0.28, k % 2) for k in range(int(1.3 / 0.28))]
    return {
        'hipz': B((0, 0), (H - 0.3, 5), (H, -10), (drag, 4), (L - 0.3, 0)),
        'lean': B((0, 0), (H - 0.3, -6), (H, 16), (drag, 6), (drag + 0.2, -8), (L - 0.3, 0)),
        'neck': B((0, 0), (H - 0.3, -16), (H, 40), (drag, 36), (drag + 0.15, -20), (L - 0.2, 0)),
        'head': B((0, 0), (H, 12), (drag, 10), (drag + 0.15, -16), (L - 0.3, 0)),
        'jaw': B((0, 0), (H - 0.3, 20), (H - 0.06, 68), (H + 0.04, 10), (drag, 10), (drag + 0.12, 56), (drag + 0.5, 8), (L - 0.2, 0)),
        'hroll': B((0, 0), *[(H + 0.15 + k * 0.1, (10 if k % 2 == 0 else -10)) for k in range(12)], (drag, 0)),
        'yaw': B((0, 0), *[(H + 0.2 + k * 0.2, (8 if k % 2 == 0 else -8)) for k in range(6)], (drag + 0.1, 20), (L - 0.2, 0)),
        'crouch': B((0, 0), (H, 4), (drag, 4), (L - 0.3, 0)),
        'fl_z': B((0, 0), *[(t, (8 if s_ == 0 else 2)) for t, s_ in steps], (drag + 0.3, 0)),
        'fr_z': B((0, 0), *[(t, (2 if s_ == 0 else 8)) for t, s_ in steps], (drag + 0.3, 0)),
        'fl_y': B((0, 0), *[(t - 0.1, (6 if s_ == 0 else 0)) for t, s_ in steps], (drag, 0)),
        'fr_y': B((0, 0), *[(t - 0.1, (0 if s_ == 0 else 6)) for t, s_ in steps], (drag, 0)),
        'tail': B((0, 0), *[(t, (10 if s_ == 0 else -10)) for t, s_ in steps], (L, 0)),
        'arms': B((0, 0), (H, -40), (drag, -40), (L - 0.2, 0)),
    }


def tail_slams(L, a, b):
    """Its tail, burning, raised high and slammed to the ground at its left, raised again and slammed to its right (each slam bursts a pillar:
    AnjanathMoves.tailPillars), the body pitching back to swing it and twisting to aim it."""
    return {
        'tailp': B((0, 0), (a - 0.45, 28), (a - 0.05, 30), (a, -16), (a + 0.15, -10), (b - 0.25, 26), (b, -16), (b + 0.2, -8), (L - 0.3, 0)),
        'tail': B((0, 0), (a - 0.45, 10), (a, 26), (a + 0.15, 22), (b - 0.25, 0), (b, -26), (b + 0.3, -18), (L - 0.2, 0)),
        'twist': B((0, 0), (a - 0.45, 8), (a, -14), (b - 0.25, 0), (b, 14), (L - 0.3, 0)),
        'lean': B((0, 0), (a - 0.45, 10), (a, -6), (b - 0.25, 8), (b, -6), (L - 0.3, 0)),
        'hipz': B((0, 0), (a - 0.45, -4), (a, 4), (b - 0.25, -3), (b, 4), (L - 0.3, 0)),
        'crouch': B((0, 0), (a - 0.45, 3), (a, 6), (b, 6), (L - 0.3, 0)),
        'yaw': B((0, 0), (a - 0.45, -24), (a, -34), (b - 0.25, 10), (b, 30), (L - 0.3, 0)),
        'neck': B((0, 0), (a - 0.45, 10), (a, -4), (b, -4), (L - 0.3, 0)),
        'jaw': B((0, 0), (a, 20), (b, 24), (L - 0.3, 0)),
        'shift': B((0, 0), (a, -0.5), (b, 0.5), (L - 0.3, 0)),
    }


def ember_volley(H, L):
    """It draws its head back, the chest heaving and the nose flaring, and spits three lumps of glowing magma in quick jerks of the head
    (AnjanathMoves.volley throws them where its prey is running to)."""
    jerks = [H, H + 0.12, H + 0.24]
    return {
        'neck': B((0, 0), (H - 0.45, -26), (H - 0.05, -22), *[(j, 14 - 4 * i) for i, j in enumerate(jerks)], (H + 0.5, 0), (L - 0.2, 0)),
        'head': B((0, 0), (H - 0.45, -10), *[(j, 4) for j in jerks], (L - 0.2, 0)),
        'jaw': B((0, 0), (H - 0.45, 18), *sum([[(j - 0.04, 20), (j, 58)] for j in jerks], []), (H + 0.5, 10), (L - 0.2, 0)),
        'chest': B((0, 0), (H - 0.45, -10), (H - 0.2, -4), (H - 0.1, -10), (H, 4), (L - 0.3, 0)),
        'nose': B((0, 0), (H - 0.45, 16), (H + 0.3, 6), (L - 0.3, 0)),
        'hipz': B((0, 0), (H - 0.45, 3), (H, -2), (L - 0.3, 0)),
        'lean': B((0, 0), (H - 0.45, -8), (H, 6), (L - 0.3, 0)),
        'tailp': B((0, 0), (H - 0.45, 6), (H, 10), (L - 0.3, 0)),
    }


def sail_flare(H, L):
    """Enraged: it sinks and coils, shuddering, its nose sail glowing hotter (pulses), then throws itself up tall with a roar as the heat bursts
    out of it (the blast and the ring of pillars: AnjanathMoves.flare)."""
    shudder = [(0.3 + k * 0.07, (3 if k % 2 == 0 else -3)) for k in range(int((H - 0.35) / 0.07))]
    return {
        'crouch': B((0, 0), (H - 0.8, 8), (H - 0.05, 9), (H + 0.1, -4), (L - 0.6, -3), (L - 0.2, 0)),
        'lean': B((0, 0), (H - 0.8, 10), (H - 0.05, 10), (H + 0.1, -16), (L - 0.6, -12), (L - 0.2, 0)),
        'chest': B((0, 0), (H - 0.8, 6), (H + 0.1, -12), (L - 0.6, -10), (L - 0.2, 0)),
        'neck': B((0, 0), (H - 0.8, 24), (H - 0.05, 26), (H + 0.1, -36), (L - 0.6, -30), (L - 0.2, 0)),
        'head': B((0, 0), (H - 0.05, 8), (H + 0.1, -16), (L - 0.2, 0)),
        'jaw': B((0, 0), (H - 0.8, 10), (H, 20), (H + 0.1, 70), (L - 0.6, 64), (L - 0.3, 8)),
        'nose': B((0, 0), *[(0.2 + k * 0.15, (10 + k * 1.5) if k % 2 == 0 else 6) for k in range(int((H - 0.2) / 0.15))], (H, 30), (L - 0.4, 20), (L - 0.1, 0)),
        'roll': B((0, 0), *shudder, (H, 0)),
        'hroll': B((0, 0), *[(t, v * 2) for t, v in shudder], (H, 0), *[(H + 0.15 + k * 0.06, (6 if k % 2 == 0 else -6)) for k in range(14)], (L - 0.5, 0)),
        'arms': B((0, 0), (H - 0.8, 20), (H + 0.1, -45), (L - 0.4, -40), (L - 0.1, 0)),
        'tailp': B((0, 0), (H - 0.8, -6), (H + 0.1, 18), (L - 0.4, 14), (L - 0.1, 0)),
        'tail': B((0, 0), *[(H + 0.2 + k * 0.3, (14 if k % 2 == 0 else -14)) for k in range(int((L - H - 0.6) / 0.3))], (L, 0)),
    }


def actions(data):
    """Every move, at the source clip's own length and with its blow on the kit's hit fraction (BeastKits.mhef)."""
    A = data['animations']

    def L(name, default):
        a = A.get(name + '_mhef') or A.get(name)
        return float(a.get('animation_length', default)) if a else default
    out = {}
    hits = {'right_bite': 0.42, 'left_bite': 0.42, 'headbutt_left': 0.27, 'headbutt_right': 0.27, 'hip_check': 0.46, 'left_back_kick': 0.33,
            'right_back_kick': 0.34, 'left_tail_swipe': 0.54, 'right_tail_swipe': 0.56, 'tail_sweep': 0.62, 'jump_attack': 0.45, 'fire': 0.52,
            'sneeze': 0.30, 'slime_sneeze': 0.80, 'enraged_roar': 0.34, 'roar': 0.51, 'stomp': 0.47, 'g_lunge_bite': 0.48, 'g_tail_slam': 0.55}
    lens = {n: L(n, 1.6) for n in hits}
    lens['stomp'] = 1.6

    def H(n):
        return hits[n] * lens[n]
    out['right_bite'] = act_clip(lens['right_bite'], bite(H('right_bite'), lens['right_bite']))
    out['left_bite'] = act_clip(lens['left_bite'], mirror(bite(H('left_bite'), lens['left_bite'])))
    out['headbutt_left'] = act_clip(lens['headbutt_left'], headbutt(H('headbutt_left'), lens['headbutt_left']))
    out['headbutt_right'] = act_clip(lens['headbutt_right'], mirror(headbutt(H('headbutt_right'), lens['headbutt_right'])))
    out['hip_check'] = act_clip(lens['hip_check'], hip_check(H('hip_check'), lens['hip_check']))
    out['left_back_kick'] = act_clip(lens['left_back_kick'], back_kick(H('left_back_kick'), lens['left_back_kick']))
    out['right_back_kick'] = act_clip(lens['right_back_kick'], mirror(back_kick(H('right_back_kick'), lens['right_back_kick'])))
    out['left_tail_swipe'] = act_clip(lens['left_tail_swipe'], tail_swipe(H('left_tail_swipe'), lens['left_tail_swipe']))
    out['right_tail_swipe'] = act_clip(lens['right_tail_swipe'], mirror(tail_swipe(H('right_tail_swipe'), lens['right_tail_swipe'])))
    out['tail_sweep'] = act_clip(lens['tail_sweep'], tail_sweep(H('tail_sweep'), lens['tail_sweep']))
    out['jump_attack'] = act_clip(lens['jump_attack'], body_slam(H('jump_attack'), lens['jump_attack']))
    out['fire'] = act_clip(lens['fire'], fire_breath(H('fire'), lens['fire']))
    out['sneeze'] = act_clip(lens['sneeze'], sneeze(H('sneeze'), lens['sneeze']))
    out['slime_sneeze'] = act_clip(lens['slime_sneeze'], nose_blast(H('slime_sneeze'), lens['slime_sneeze']))
    out['enraged_roar'] = act_clip(lens['enraged_roar'], roar(H('enraged_roar'), lens['enraged_roar'], rear=1.2))
    out['roar'] = act_clip(lens['roar'], roar(H('roar'), lens['roar'], aimed=True))
    out['stomp'] = act_clip(lens['stomp'], stomp(H('stomp'), lens['stomp']))
    out['g_lunge_bite'] = act_clip(lens['g_lunge_bite'], lunge_bite(H('g_lunge_bite'), lens['g_lunge_bite']))
    out['g_tail_slam'] = act_clip(lens['g_tail_slam'], tail_crash(H('g_tail_slam'), lens['g_tail_slam']))
    # round 3: fire made physical (the same clip names: the kit re-points the moves), its arms, stomps
    out['fire'] = act_clip(4.0, searing_sweep(0.42 * 4.0, 4.0))
    out['slime_sneeze'] = act_clip(3.0, nose_ram(0.8 * 3.0, 3.0))
    out['claw_rake'] = act_clip(1.8, claw_rake(0.40 * 1.8, 1.8))
    out['pin_bite'] = act_clip(3.0, pin_bite(0.33 * 3.0, 3.0))
    out['stomp_l'] = act_clip(lens['stomp'], mirror(stomp(H('stomp'), lens['stomp'])))
    out['double_stomp'] = act_clip(2.2, stamps([0.8, 1.25], 2.2))
    out['trample'] = act_clip(2.6, stamps([0.7, 1.0, 1.3, 1.6], 2.6, lift=13, head=44))
    out['belly_drop'] = act_clip(2.4, belly_drop(0.42 * 2.4, 2.4))
    # reactions and its body in the world (the Hunt's names)
    for side in ('front', 'left', 'right', 'rear'):
        out['g_flinch_' + side] = act_clip(0.9, flinch(0.9, side))
    out['g_flinch'] = out['g_flinch_front']
    out['g_head_toss'] = act_clip(1.0, head_toss(1.0))
    out['g_break_reel'] = act_clip(2.2, break_reel(2.2))
    out['g_stagger'] = act_clip(2.6, stagger(2.6))
    out['g_knockdown'] = act_clip(1.4, knockdown(1.4))
    out['g_down_struggle'] = act_clip(2.4, down_struggle(2.4), loop=True)
    out['g_get_up'] = act_clip(2.0, get_up(2.0))
    out['g_death'] = act_clip(3.4, death(3.4))
    out['g_rest_down'] = act_clip(2.6, rest_down(2.6))
    out['g_sleep'] = act_clip(4.8, sleep(4.8), loop=True)
    out['g_wake'] = act_clip(1.6, wake(1.6))
    out['g_flee_start'] = act_clip(1.8, flee_start(1.8))
    out['g_alert'] = act_clip(1.8, alert(1.8))
    out['g_last_stand'] = act_clip(3.0, last_stand(3.0))
    out['g_enrage_roar'] = act_clip(3.0, roar(1.2, 3.0, rear=1.1))
    # round 4: thirteen more
    out['twin_fang_rush'] = act_clip(2.4, twin_fang_rush(2.4, [0.6, 0.95, 1.3]))
    out['side_swipe_l'] = act_clip(1.8, side_swipe(0.72, 1.8))
    out['side_swipe_r'] = act_clip(1.8, mirror(side_swipe(0.72, 1.8)))
    out['spin_kick'] = act_clip(2.2, spin_kick(2.2, 0.7, 1.15))
    out['quake_stomp'] = act_clip(2.4, quake_stomp(1.08, 2.4))
    out['ground_plow'] = act_clip(2.8, ground_plow(0.84, 2.8, 14 * 1.7 / 20))
    out['magma_pillars'] = act_clip(3.2, magma_breath(1.44, 3.2))
    out['inferno_ring'] = act_clip(3.0, inferno_slam(1.5, 3.0))
    out['rampage'] = act_clip(1.4, stomp(0.9, 1.4))                     # its wind-up: a stamp and a lowered head before it charges
    out['rampage_run'] = rampage_run(2.25)
    out['pounce'] = act_clip(2.5, pounce(1.12, 2.5))
    out['grapple_drag'] = act_clip(3.4, grapple_drag(1.02, 3.4))
    out['burning_tail_slam'] = act_clip(3.0, tail_slams(3.0, 1.0, 1.55))
    out['ember_volley'] = act_clip(2.2, ember_volley(0.99, 2.2))
    out['sail_flare'] = act_clip(3.2, sail_flare(1.6, 3.2))
    out['g_fall'] = act_clip(1.0, fall_loop(1.0), loop=True)
    out['g_land'] = act_clip(1.0, land(1.0))
    return out


def idle_bleed(c, t, p):     # badly hurt, standing: heavy ragged breaths, weight off its right leg, head hanging, jaw slack
    br = stand(c, t, p, crouch=5, shift=-0.8, breathe=2.4, rate=1.8)
    c.key('torso', 'rotation', t, [4 + 3 * br, 0, 3])
    look(c, t, 6 * math.sin(2 * math.pi * 0.2 * t), -22 + 3 * br)
    c.key('Jaw', 'rotation', t, [10 + 6 * max(0, -br), 0, 0])
    tail_sway(c, t, 2.0, rate=0.15, lift=-4)
    for b in ('Arm_left', 'Arm_right'):
        c.key(b, 'rotation', t, [14, 0, 0])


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
    clips['g_gallop'] = run                     # the gallop (2.9 x walk): between the trot and the sprint
    # the sprint (owner, 2026-11-14: very fast, players run at 1.5x): 13 blocks a second, a long flight phase, low and flat, the tail a stiff rudder
    sp = dict(length=0.75, stride=13.0 * 0.30 * 0.75 * 16 / DRAW, duty=0.30, lift=16)
    clips['run'] = gait(**sp, body_drop=3, lean=12, head_low=14, roll=3, bob=3.6, tail_amp=1.5, tail_lift=4, arms=12, jaw=-6)
    bk = dict(length=2.6, stride=walk_v * 0.7 * 0.65 * 2.6 * 16 / DRAW, duty=0.65, lift=7)
    clips['g_back'] = gait(**bk, back=True, body_drop=2, lean=-2, head_low=4, roll=3, bob=1.0, tail_amp=4, tail_lift=4, arms=4)
    clips['g_strafe_l'] = strafe(2.2, 1)
    clips['g_strafe_r'] = strafe(2.2, -1)
    clips['g_turn_l'] = turn(1.8, 1)
    clips['g_turn_r'] = turn(1.8, -1)
    # hurt (the Hunt: a broken leg; it has no fore legs to break, so the fore names are its hind ones)
    lp = dict(length=2.9, stride=walk_v * 0.8 * 0.62 * 2.9 * 16 / DRAW, duty=0.62, lift=8)
    clips['g_limp_hind_l'] = gait(**lp, limp='l', body_drop=2, head_low=8, roll=6, bob=1.0, tail_amp=6, arms=3, jaw=-4)
    clips['g_limp_hind_r'] = gait(**lp, limp='r', body_drop=2, head_low=8, roll=6, bob=1.0, tail_amp=6, arms=3, jaw=-4)
    clips['g_limp_fore_l'] = clips['g_limp_hind_l']
    clips['g_limp_fore_r'] = clips['g_limp_hind_r']
    lr = dict(length=1.5, stride=walk_v * 1.6 * 0.5 * 1.5 * 16 / DRAW, duty=0.5, lift=10)
    clips['g_limp_run'] = gait(**lr, limp='r', body_drop=2, lean=6, head_low=8, roll=6, bob=2.2, tail_amp=5, tail_lift=-2, arms=8, jaw=-8)
    clips['g_bleed_idle'] = idle_clip(4.0, idle_bleed)
    # wading: high, slow steps, the body up, the tail floating
    wd = dict(length=3.0, stride=walk_v * 0.7 * 0.66 * 3.0 * 16 / DRAW, duty=0.66, lift=16)
    clips['g_wade'] = gait(**wd, body_drop=-2, lean=-3, head_low=-4, roll=5, bob=1.6, tail_amp=7, tail_lift=6, arms=4)
    clips['idle'] = idle_clip(9.0, idle_calm)
    clips['g_idle_look'] = idle_clip(8.0, idle_look)
    clips['g_idle_sniff'] = idle_clip(7.0, idle_sniff)
    clips['g_idle_shake'] = idle_clip(4.0, idle_shake)
    clips['g_idle_breathe'] = idle_clip(4.0, idle_breathe)
    clips['g_idle_paw'] = idle_clip(4.0, idle_paw)
    clips['g_idle_lash'] = idle_clip(3.4, idle_lash)
    return clips, dict(walk=walk_v, run=speed(sp['length'], sp['stride'], sp['duty']), walk_len=W['length'], run_len=sp['length'])


def check(clips):
    """Each stepping clip: the planted foot's ground speed (blocks a second) and how far its pad's lowest point strays from the ground."""
    for name in ('walk', 'g_prowl', 'g_trot', 'g_gallop', 'run', 'g_back'):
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
    if '--no-actions' not in sys.argv:
        clips.update(actions(data))
    for name, c in clips.items():
        if name in data['animations'] and name + '_mhef' not in data['animations'] and (not name.startswith('g_') or name in ('g_lunge_bite', 'g_tail_slam')):
            data['animations'][name + '_mhef'] = data['animations'][name]        # MHEF's own, kept beside ours
        data['animations'][name] = c.json()
    json.dump(data, open(ANIM, 'w'), separators=(',', ':'))
    print('wrote %d clips to %s' % (len(clips), ANIM))
