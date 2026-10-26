#!/usr/bin/env python3
"""Helvar's cutscene poses (assets/groidcinematics/animations/helvar_cine.json, one Bedrock animation a pose so Blockbench
can show them), blended over his own rig on the scenes' beats by bfb/helvar/client/HelvarPoses (his own animation is
blended out under them).

His rest pose is the upright knight (his fight idle is a low crouch, which is why he never looked like a king): every pose
here is rotations in degrees from rest, Blockbench's convention (GeckoLib negates X and Y when it loads them; HelvarAnims
does the same). Only the bones a pose names are keyed; the rest stay as his own animation has them.

  python tools/gen_helvar_anims.py            writes the file
  python tools/bb_helvar.py sheet out.png helvar.<anim>:<t> ...   (preview in Blockbench)
"""
import json
import math
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics/animations/helvar_cine.json')

# poses: bone -> rotation (deg), bone + '@' -> position offset (px)
P = {
    'rest': {},
    # the vigil: tall, the sword planted point-down before him, both hands on the pommel, head bowed over the ledger
    'vigil': {'chest': (-4, 0, 0), 'head': (28, 0, 0), 'arm_R': (18, 0, 28), 'sword': (88, 0, 0), 'arm_L': (22, 34, 0)},
    # regal: the same, chin up, chest out: he has seen you
    'regal': {'chest': (-9, 0, 0), 'head': (-6, 0, 0), 'arm_R': (18, 0, 28), 'sword': (88, 0, 0), 'arm_L': (22, 34, 0)},
    # the open hand: the left arm out to his hall, the right still on the planted sword, looking along his arm
    'present': {'chest': (-6, 0, -12), 'head': (-4, 0, -14), 'arm_R': (18, 0, 28), 'sword': (88, 0, 0), 'arm_L': (70, -35, 0)},
    # the fist closed before him (holding, keeping)
    'clench': {'chest': (-7, 0, 6), 'head': (4, 0, 4), 'arm_R': (18, 0, 28), 'sword': (88, 0, 0), 'arm_L': (88, 10, 20)},
    # the sword pulled from the floor and held to the sky
    'raise': {'chest': (-14, 0, 0), 'head': (-20, 0, 0), 'arm_R': (165, 0, 0), 'sword': (90, 0, 0), 'arm_L': (10, -24, 0)},
    # levelled at you
    'point': {'chest': (4, 0, 14), 'head': (6, 0, 8), 'arm_R': (85, 0, -6), 'sword': (-80, 0, 0), 'arm_L': (-12, -20, 0)},
    # souls: arms flung wide, head thrown back, the blade up in his fist
    'souls': {'chest': (-18, 0, 0), 'head': (-30, 0, 0), 'arm_R': (40, 65, 0), 'sword': (60, 0, 0), 'arm_L': (40, -65, 0)},
    # risen: upright and still, the blade low at his side, the head level: the second life
    'risen': {'chest': (-10, 0, 0), 'head': (-2, 0, 0), 'arm_R': (6, 22, 0), 'sword': (60, 0, 0), 'arm_L': (6, -22, 0)},
    # gestures: added over whatever he is doing (seated on the throne, walking): degrees from where his animation has him
    'g_harvest': {'arm_L': (70, -15, 0), 'head': (14, 0, -10), 'chest': (6, 0, -4)},
    'g_read': {'head': (20, 0, 12), 'chest': (5, 0, 4)},
    'g_present': {'arm_L': (55, -45, 0), 'chest': (-2, 0, -10), 'head': (-4, 0, -12)},
    'g_fist': {'arm_L': (80, 10, 22), 'head': (8, 0, 6), 'chest': (5, 0, 5)},
    'g_lookup': {'head': (-16, 0, 0), 'chest': (-6, 0, 0)},
    'g_toward': {'head': (6, 0, 0), 'chest': (8, 0, 0)},
}
# bones every pose keys (rest where it does not name them): his own animation is wholly replaced under a pose
BODY = ['root', 'hips', 'body', 'chest', 'head', 'arm_L', 'left_hand', 'arm_R', 'right_hand', 'sword', 'leg_L', 'leg_R',
        'cape', 'cape_001', 'cape_002', 'IK_leg_L', 'IK_leg_R', 'IK_Sword', 'IK_arm_L']
POSITIONED = ['root', 'hips', 'leg_L', 'leg_R', 'arm_L', 'arm_R', 'sword', 'head', 'IK_leg_L', 'IK_leg_R', 'IK_Sword', 'IK_arm_L']
BONES_HIDDEN = ['sword2', 'dagger2', 'root_skeleton', 'root_skeleton2', 'sword7', 'head_pieces']


# ---------------------------------------------------------------------------------------------------- his own clips, sampled
JAR = os.path.join(ROOT, 'libs', 'block_factorys_bosses-2.1.2.jar')
BFB_ANIM = 'assets/block_factorys_bosses/anim_bosses_rise/entity/knight_boss.animation.json'
# props and helpers no pose of ours moves (hidden or not his body)
NOT_BODY = {'camera', 'eyes', 'particle3', 'sword2', 'sword3', 'dagger', 'dagger2', 'dagger3', 'sword7', 'head_pieces', 'root_skeleton', 'root_skeleton2'}
_BFB = None


def bfb(name):
    global _BFB
    if _BFB is None:
        import zipfile
        with zipfile.ZipFile(JAR) as z:
            _BFB = json.loads(z.read(BFB_ANIM))['animations']
    return _BFB[name]


def _key(v):
    if isinstance(v, dict):
        v = v.get('vector', v.get('post', v.get('pre')))
        if isinstance(v, dict):
            v = v.get('vector')
    return [float(x) for x in v]


def sample(clip, bone, chan, t):
    """Bone {@code bone}'s {@code chan} (rotation/position) in Block Factory's {@code clip} at {@code t} s, linear between keys (rest: 0)."""
    tr = bfb(clip)['bones'].get(bone, {}).get(chan)
    if tr is None:
        return [0.0, 0.0, 0.0]
    if not isinstance(tr, dict) or 'vector' in tr:
        return _key(tr)
    keys = sorted((float(k), _key(v)) for k, v in tr.items())
    if t <= keys[0][0]:
        return keys[0][1]
    for (t0, v0), (t1, v1) in zip(keys, keys[1:]):
        if t <= t1:
            k = (t - t0) / max(1e-6, t1 - t0)
            return [a + (b - a) * k for a, b in zip(v0, v1)]
    return keys[-1][1]


def smooth(k):
    k = max(0.0, min(1.0, k))
    return k * k * (3 - 2 * k)


# His getting up (the user, 2026-10-26: Not Yet "awkwardly morphs into him standing up"; and he never stands on two legs, he cannot: his
# own stance is the low crouch with a hand to the floor). From where fake_death_cinematic leaves him, face down, to the first frame of
# his idle1: his chest lifts first, the left arm plants and pushes, the hips come up under him, and he settles into his crouch. Keyed from
# his own two poses, so it starts and ends exactly on them.
GETUP_FROM, GETUP_FROM_T, GETUP_TO, GETUP_TO_T, GETUP_LEN = 'fake_death_cinematic', 8.4, 'animation.idle1', 0.0, 3.2
# keyed every 0.1 s (GeckoLib is linear between keys: the old six keys showed as kinks, the user 2026-10-26: "needs smoother")
GETUP_KEYS = [round(i * 0.1, 2) for i in range(int(GETUP_LEN * 10) + 1)]
# by part, the stretch of the get-up (0..1) each moves in: the head and chest lift and the left arm plants first, the hips come up under him
# after, the legs and the sword arm last
WINDOW = {'head': (0.0, 0.55), 'chest': (0.02, 0.6), 'arm_L': (0.0, 0.5), 'IK_arm_L': (0.0, 0.5),
          'hips': (0.3, 0.85), 'body': (0.3, 0.85), 'leg_L': (0.38, 0.92), 'leg_R': (0.42, 0.95), 'IK_leg_L': (0.38, 0.92), 'IK_leg_R': (0.42, 0.95),
          'leg_L2': (0.38, 0.92), 'leg_R2': (0.42, 0.95), 'arm_R': (0.45, 1.0), 'sword': (0.45, 1.0), 'IK_Sword': (0.45, 1.0)}
# the effort on top, peaking as he pushes: head down, chest bowed over the planted hand, the left arm braced
EFFORT = {'head': (14, 0, 0), 'chest': (10, 0, -6), 'arm_L': (-12, 0, 8)}
# the weight landing as he settles into his crouch: a small dip past the pose and back (degrees)
SETTLE = {'chest': (5, 0, 0), 'head': (-4, 0, 0)}


def smoother(k):
    k = max(0.0, min(1.0, k))
    return k * k * k * (k * (k * 6 - 15) + 10)


def getup():
    a, b = bfb(GETUP_FROM)['bones'], bfb(GETUP_TO)['bones']
    bones = {}
    for bone in sorted((set(a) | set(b)) - NOT_BODY):
        rot, pos = {}, {}
        w0, w1 = WINDOW.get(bone, (0.1, 0.9))
        for t in GETUP_KEYS:
            u = t / GETUP_LEN
            k = smoother((u - w0) / (w1 - w0))
            effort = math.sin(math.pi * min(1.0, u * 1.3)) ** 2
            settle = math.sin(math.pi * max(0.0, min(1.0, (u - 0.72) / 0.28)))
            r0, r1 = sample(GETUP_FROM, bone, 'rotation', GETUP_FROM_T), sample(GETUP_TO, bone, 'rotation', GETUP_TO_T)
            p0, p1 = sample(GETUP_FROM, bone, 'position', GETUP_FROM_T), sample(GETUP_TO, bone, 'position', GETUP_TO_T)
            e, d = EFFORT.get(bone, (0, 0, 0)), SETTLE.get(bone, (0, 0, 0))
            key = ('%.2f' % t).rstrip('0').rstrip('.') if t else '0.0'
            # Block Factory's own form ({"vector": ...}): Blockbench reads it the same way
            rot[key] = {'vector': vec([x + (y - x) * k + effort * z + settle * q for x, y, z, q in zip(r0, r1, e, d)])}
            pos[key] = {'vector': vec([x + (y - x) * k for x, y in zip(p0, p1)])}
        bones[bone] = {'rotation': rot, 'position': pos}
    for bone in BONES_HIDDEN:
        bones[bone] = {'scale': [0, 0, 0]}
    return {'loop': False, 'animation_length': GETUP_LEN, 'bones': bones}


def vec(v):
    return [round(float(x), 3) for x in v]


def build():
    anims = {}
    for name, pose in P.items():
        bones = {}
        for bone in BODY:
            b = {'rotation': vec(pose.get(bone, (0, 0, 0)))}
            if bone in POSITIONED:
                b['position'] = vec(pose.get(bone + '@', (0, 0, 0)))
            bones[bone] = b
        for bone in BONES_HIDDEN:
            bones[bone] = {'scale': [0, 0, 0]}
        anims['helvar.' + name] = {'loop': True, 'animation_length': 0.05, 'bones': bones}
    anims['helvar.getup'] = getup()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, 'w', encoding='utf-8') as f:
        json.dump({'format_version': '1.8.0', 'animations': anims}, f, separators=(',', ':'))
    print(OUT, len(anims), 'poses')


if __name__ == '__main__':
    build()
