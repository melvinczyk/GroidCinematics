#!/usr/bin/env python3
"""The True Azazel's cutscene animations (assets/groidcinematics/animations/azazel_human_cine.json): Bedrock clips over Cult of Azazel's own
`azazel_human` rig (a masked giant: root `azazel`, `body`, torso `up_p`, `head` > `mask`, a spear arm `as_left` > `arm_right1` > `amp_right` >
`armp_right1` > `spear`, a shield arm `as_right` > `arm_left` > `amp_left` > `armp_left` > `shield`, legs `leg_*` > `leg_p_*`). Sampled densely so
the game reads them linearly (azazel/client/AzazelAnims). Previewed in Blockbench with tools/bb_azazel.py:

  GEO=azazel_human TEX=azazel_human ANIMJAR=azazel_human.animation.json ANIMS=<this file> MID=100 VIEW="-200,110,-430" \
      python tools/bb_azazel.py sheet out.png azazel.rise:1.5 ...
  python tools/gen_azazel_human_anims.py

Poses are degrees from rest (Blockbench's sense; the game negates X and Y as for the Chariot), `<bone>_p` is a position offset in pixels, and a
bone given `<bone>_s` is scaled (0 hides the head: the headless throne pose).
"""
import json
import math
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.environ.get('OUT', os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/animations/azazel_human_cine.json'))
STEP = 0.1


def ease(kind, k):
    k = max(0.0, min(1.0, k))
    if kind == 'linear':
        return k
    if kind == 'in':
        return k * k * k
    if kind == 'out':
        return 1 - (1 - k) ** 3
    if kind == 'back':
        c = 1.9
        return 1 + (c + 1) * (k - 1) ** 3 + c * (k - 1) ** 2
    return k * k * (3 - 2 * k)


def lerp_pose(a, b, k):
    out = {}
    for n in set(a) | set(b):
        d = 1.0 if n.endswith('_s') else 0.0
        va, vb = a.get(n, (d, d, d) if n.endswith('_s') else (0, 0, 0)), b.get(n, (d, d, d) if n.endswith('_s') else (0, 0, 0))
        out[n] = tuple(va[i] + (vb[i] - va[i]) * k for i in range(3))
    return out


def timeline(keys):
    """keys: [(time, pose, easing into it)] -> f(t) pose."""
    def at(t):
        if t <= keys[0][0]:
            return keys[0][1]
        for (t0, p0, _), (t1, p1, e) in zip(keys, keys[1:]):
            if t <= t1:
                return lerp_pose(p0, p1, ease(e, (t - t0) / max(1e-6, t1 - t0)))
        return keys[-1][1]
    return at


def add(p, extra):
    out = dict(p)
    for n, v in extra.items():
        b = out.get(n, (0, 0, 0))
        out[n] = tuple(b[i] + v[i] for i in range(3))
    return out


def breathe(t, period=4.0, amp=1.0):
    s = math.sin(2 * math.pi * t / period)
    return {'up_p': (1.2 * amp * s, 0, 0), 'head': (-0.8 * amp * s, 0, 0), 'arm_left': (0, 0, 0.8 * amp * s), 'as_left': (0, 0, -0.8 * amp * s)}


# ---------------------------------------------------------------- poses (tuned against Blockbench sheets)
HEADLESS = {'head_s': (0, 0, 0)}
# the seat as the mod poses him on the Maze's throne (its throme_headless): the root a little back, thighs level, shins down
SIT = {'azazel_p': (0, 0, 5), 'leg_left': (-92.5, -25, 0), 'leg_left_p': (0, -5, 0), 'leg_p_left': (90, 0, 0), 'leg_right': (-90, 22.5, 0),
       'leg_right_p': (0, -5, 0), 'leg_p_right': (92.5, 0, 0), 'up_p': (20, 0, 0), 'thing': (-10, 0, 0), 'thing2': (17.5, 0, 0),
       'arm_left': (-25, 10, -15), 'armp_left': (47.5, 110, -3), 'armp_right1': (45, -105, 0), 'arm_right1': (-7, -7.5, 17.5)}
SLUMP = dict(SIT, up_p=(35, 0, 0), head=(45, 0, 0))
STAND = {}
EXALT = {'up_p': (-14, 0, 0), 'head': (-24, 0, 0), 'arm_right1': (-6, 0, 64), 'armp_right1': (0, 0, 14), 'arm_left': (-6, 0, -64),
         'armp_left': (0, 0, -14), 'leg_left': (0, 0, -8), 'leg_right': (0, 0, 8), 'body': (-6, 0, 0)}
# bent down over whoever is in front of him: the torso level, the head lifted to look at them, the arms braced out
LEAN = {'up_p': (58, 0, 0), 'body': (34, 0, 0), 'head': (-52, 0, 0), 'arm_right1': (-20, 0, 26), 'arm_left': (-20, 0, -26), 'leg_left': (0, 0, -9),
        'leg_right': (0, 0, 9), 'azazel_p': (0, 0, -6)}
OFFER = {'up_p': (6, 0, 0), 'head': (12, 8, 14), 'arm_right1': (-80, 0, 12), 'armp_right1': (-30, 0, 0), 'arm_left': (6, 0, -16)}
GUARD = {'up_p': (4, 0, 0), 'head': (6, 0, 0), 'arm_right1': (-20, 0, 0), 'arm_left': (-20, 0, 0)}
RAISED = {'up_p': (-18, 0, 0), 'head': (-14, 0, 0), 'arm_right1': (-150, 0, -10), 'armp_right1': (-30, 0, 0), 'body': (-8, 0, 0)}
SLAMMED = {'up_p': (34, 0, 0), 'head': (22, 0, 0), 'arm_right1': (-10, 0, 0), 'armp_right1': (-20, 0, 0), 'body': (14, 0, 0),
           'leg_left': (-22, 0, 0), 'leg_p_left': (24, 0, 0), 'azazel_p': (0, -8, 0)}
CLUTCH = {'up_p': (-10, 0, 6), 'head': (-16, 0, 20), 'arm_left': (-110, 0, 40), 'armp_left': (-60, 0, 0), 'arm_right1': (-12, 0, 10)}
KNEEL = {'azazel_p': (0, -36, 0), 'leg_left': (-86, 0, 0), 'leg_p_left': (90, 0, 0), 'leg_right': (-20, 0, 0), 'leg_p_right': (24, 0, 0),
         'up_p': (14, 0, 0), 'body': (-6, 0, 0)}
DEAD_KNEEL = dict(KNEEL, up_p=(30, 0, 0), head=(36, 0, 14), arm_right1=(24, 0, 12), arm_left=(18, 0, -10), mask=(0, 0, 22))
PRONE = {'azazel_p': (0, -90, -40), 'body': (86, 0, 0), 'up_p': (-4, 0, 0), 'head': (-24, 0, 0), 'mask': (0, 0, 22), 'arm_right1': (-30, 0, -34),
         'arm_left': (-20, 0, 40), 'leg_left': (6, 0, 0), 'leg_right': (-4, 0, 0)}

CLIPS = {}


def clip(name, length, loop=False):
    def reg(f):
        CLIPS[name] = (length, loop, f)
        return f
    return reg


@clip('sit', 4.0, True)
def _(t):
    """Seated on his throne with no head: the mask lies by his shoulder. He breathes, once in a long while."""
    return add(dict(SLUMP, **HEADLESS), breathe(t, 5.0, 0.8))


@clip('mask_on', 1.8)
def _(t):
    """The mask comes back to him: the head is there again, snapping up; the body jerks upright out of the slump."""
    p = timeline([(0, dict(SLUMP, **HEADLESS), 'smooth'), (0.3, dict(SLUMP, head_s=(1.25, 1.25, 1.25)), 'out'), (0.5, dict(SIT, head_s=(1, 1, 1), up_p=(-6, 0, 0), head=(-18, 0, 0)), 'out'),
                  (1.8, dict(SIT, up_p=(-4, 0, 0), head=(-6, 0, 0)), 'smooth')])(t)
    return add(p, {'head': (0, 4 * math.sin(t * 40) * max(0, 1 - t / 0.9), 0)})


@clip('rise', 3.2)
def _(t):
    """From the throne to his full height: legs unfold, the back arches, arms flung wide: he is enormous."""
    p = timeline([(0, dict(SIT, up_p=(-4, 0, 0), head=(-6, 0, 0)), 'smooth'), (0.9, dict(SIT, azazel_p=(0, -20, 0), leg_left=(-50, 0, 0), leg_right=(-50, 0, 0), leg_p_left=(50, 0, 0),
                  leg_p_right=(50, 0, 0), up_p=(14, 0, 0), arm_right1=(10, 0, 0)), 'smooth'), (1.9, EXALT, 'out'), (3.2, EXALT, 'smooth')])(t)
    return p


@clip('stand', 4.0, True)
def _(t):
    """Standing over you, and never still: the weight shifts, the head turns slowly to look you over, the shield arm flexes."""
    s = math.sin(2 * math.pi * t / 4.0)
    c = math.cos(2 * math.pi * t / 4.0)
    return add(STAND, {**breathe(t, 4.0, 1.6), 'head': (2 * s, 9 * c, 3 * s), 'up_p': (2.5 * s, 3 * c, 0), 'arm_left': (0, 0, -5 - 5 * s), 'arm_right1': (0, 0, 4 + 3 * c),
                       'body': (0, 4 * c, 0), 'leg_left': (0, 0, -3 * s), 'leg_right': (0, 0, 3 * s)})


@clip('exalt', 4.0, True)
def _(t):
    s = math.sin(2 * math.pi * t / 4.0)
    return add(EXALT, {**breathe(t, 4.0, 1.5), 'arm_right1': (0, 0, -3 * s), 'arm_left': (0, 0, 3 * s)})


@clip('lean_in', 1.8)
def _(t):
    """He bends down to you: the knees give a little, the torso comes forward and level, the head lifts to look you in the face."""
    return timeline([(0, STAND, 'smooth'), (0.5, dict(STAND, up_p=(-8, 0, 0), head=(-12, 0, 0), azazel_p=(0, -3, 0)), 'smooth'), (1.8, LEAN, 'out')])(t)


@clip('lean', 4.0, True)
def _(t):
    """Over you, close, the mask level with your eyes: slow breath, the head tilting a little as it studies you, the hands flexing."""
    s = math.sin(2 * math.pi * t / 4.0)
    c = math.cos(2 * math.pi * t / 4.0)
    return add(LEAN, {'up_p': (2 * s, 0, 0), 'head': (3 * c, 7 * s, 5 * c), 'arm_right1': (0, 0, 4 * s), 'arm_left': (0, 0, -4 * s), 'body': (1.5 * s, 0, 0)})


@clip('lean_out', 1.6)
def _(t):
    return timeline([(0, LEAN, 'smooth'), (1.6, STAND, 'smooth')])(t)


@clip('offer', 4.0, True)
def _(t):
    """Standing over you, the spear arm held out palm up: the offer."""
    return add(OFFER, breathe(t, 4.0, 0.8))


@clip('guard', 4.0, True)
def _(t):
    return add(GUARD, breathe(t, 4.0, 1.0))


@clip('slam', 2.4)
def _(t):
    """The spear hauled overhead, then driven into the floor at 0.9 s; he stays bent over it."""
    return timeline([(0, GUARD, 'smooth'), (0.7, RAISED, 'out'), (0.9, SLAMMED, 'in'), (1.1, dict(SLAMMED, head=(26, 0, 0)), 'out'), (2.4, dict(SLAMMED, up_p=(26, 0, 0)), 'smooth')])(t)


@clip('bless', 4.0, True)
def _(t):
    """Bent over the one who bowed, the spear arm laid out over them."""
    s = math.sin(2 * math.pi * t / 4.0)
    return add({'up_p': (22, 0, 0), 'head': (24, 0, 0), 'arm_right1': (-92, 0, 6), 'armp_right1': (-10, 0, 0), 'body': (8, 0, 0)}, {'arm_right1': (0, 0, 2 * s)})


@clip('stagger', 2.0)
def _(t):
    """Struck: a hand to the mask, the head thrown aside, then still."""
    return timeline([(0, STAND, 'smooth'), (0.18, CLUTCH, 'out'), (1.3, CLUTCH, 'linear'), (2.0, dict(CLUTCH, head=(-10, 0, 8)), 'smooth')])(t)


@clip('unbound', 4.0)
def _(t):
    """Down on a knee, the spear driven in beside him, then up again with the arms flung out and the head back: unbound."""
    return timeline([(0, GUARD, 'smooth'), (0.6, KNEEL, 'smooth'), (1.7, dict(KNEEL, up_p=(26, 0, 0), head=(30, 0, 0)), 'smooth'),
                     (2.5, EXALT, 'out'), (4.0, EXALT, 'smooth')])(t)


@clip('die', 4.5)
def _(t):
    """Struck down: a stagger, the knees give, the spear falls, the mask slides; he is left kneeling, held, and the clip holds him there."""
    p = timeline([(0, EXALT, 'smooth'), (0.6, CLUTCH, 'out'), (2.4, KNEEL, 'smooth'), (3.6, DEAD_KNEEL, 'smooth'), (4.5, DEAD_KNEEL, 'smooth')])(t)
    return add(p, {'mask': (0, 0, 3 * math.sin(t * 11) * max(0, 1 - t / 4))})


@clip('fall', 2.6)
def _(t):
    """From his knees to his face on the floor: the last of him goes, forward, slowly, then all at once."""
    return timeline([(0, DEAD_KNEEL, 'smooth'), (1.4, dict(DEAD_KNEEL, up_p=(44, 0, 0), head=(46, 0, 14)), 'smooth'), (2.4, PRONE, 'in'), (2.6, PRONE, 'smooth')])(t)


@clip('kneel', 4.0, True)
def _(t):
    return add(DEAD_KNEEL, breathe(t, 5.0, 0.5))


# ---------------------------------------------------------------- output
def r3(v):
    return [round(float(x), 3) for x in v]


def main():
    anims = {}
    for name, (length, loop, f) in CLIPS.items():
        n = int(round(length / STEP))
        bones = {}
        for i in range(n + 1):
            t = round(i * STEP, 4)
            for b, v in f(t).items():
                if b.endswith('_p'):
                    bones.setdefault(b[:-2], {}).setdefault('position', {})[str(t)] = r3(v)
                elif b.endswith('_s'):
                    bones.setdefault(b[:-2], {}).setdefault('scale', {})[str(t)] = r3(v)
                else:
                    bones.setdefault(b, {}).setdefault('rotation', {})[str(t)] = r3(v)
        anims['azazel.' + name] = {'loop': loop, 'animation_length': length, 'bones': bones}
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, 'w') as fo:
        json.dump({'format_version': '1.8.0', 'animations': anims}, fo, separators=(',', ':'))
    print('wrote', len(anims), 'clips to', OUT, os.path.getsize(OUT), 'bytes')


if __name__ == '__main__':
    main()
