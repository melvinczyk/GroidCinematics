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
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, 'w', encoding='utf-8') as f:
        json.dump({'format_version': '1.8.0', 'animations': anims}, f, separators=(',', ':'))
    print(OUT, len(anims), 'poses')


if __name__ == '__main__':
    build()
