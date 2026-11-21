"""Coppersmith: a vindicator turned smith. Grey illager face under a rolled leather cap, brass-rimmed goggles pushed up on the brow, a dark
work coat, a riveted leather apron with a pocket, a belt with a copper buckle, sleeves rolled to the elbow over thick gauntlets, a leather
guard on the off shoulder, boots, and a cut-copper hammer with iron faces. Rig kept: the vindicator's (illager, body, head, nose, arms,
hammer, legs)."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from cu import *
import numpy as np

BONES = {"illager": (None, (0, 0, 0)), "body": ("illager", (0, 24, 0)), "head": ("body", (0, 24, 0)), "nose": ("head", (0, 26, 0)),
         "right_arm": ("body", (5, 22, 0)), "hammer": ("right_arm", (6, 12.5, 0)), "left_arm": ("body", (-5, 22, 0)),
         "right_leg": ("illager", (2, 12, 0)), "left_leg": ("illager", (-2, 12, 0))}
SK = MATS["skin"]; LE = MATS["leather"]


def face():
    """8 x 10, top row = crown. A heavy brow sloping down to the nose, dark set eyes, stubble on purpose (every other pixel, two rows)."""
    idx = np.full((10, 8), 4); idx += light(10, 8)
    idx[0:2, :] = 3                                                    # under the cap's shadow
    idx[4, :] = 1; idx[4, 3:5] = 2                                     # the brow, one bar, darkest at the outer ends
    idx[3, 0] = 2; idx[3, 7] = 2
    for x in (1, 2, 5, 6): idx[5, x] = 0
    idx[5, 2] = 6; idx[5, 5] = 6                                       # the eyes: a lit iris toward the nose
    idx[6, :] -= 1
    for y in (7, 8, 9):
        for x in range(8):
            if (x + y) % 2 == 0 and x not in (3, 4): idx[y, x] -= 1
    idx[8, 2:6] = 1                                                    # the set mouth
    return rgba(idx, SK)


def apron():
    """Front of the apron: leather, a stitched pocket, copper rivets at its corners."""
    img = mat(19, 8, "front", 4, "leather")
    cu_ = STAGES[0]
    for x in range(1, 7):
        img[11, x, :3] = LE[2]; img[12, x, :3] = LE[6] if x % 2 else LE[4]
    for y in range(11, 17):
        img[y, 1, :3] = LE[3]; img[y, 6, :3] = LE[3]
    for (y, x) in ((11, 1), (11, 6), (0, 0), (0, 7)): img[y, x, :3] = cu_[8]
    return img


def goggle():
    img = np.ones((2, 3, 4))
    img[..., :3] = STAGES[0][7]
    img[0, 1, :3] = (0.98, 0.86, 0.55); img[1, 1, :3] = (0.55, 0.36, 0.16)
    return img


def hand_arm(sgn):
    x0, x1 = (4, 8) if sgn > 0 else (-8, -4)
    P = [B((x0, 18, -2), (x1, 24, 2), "coat", 20 + sgn),
         B((x0, 15, -2), (x1, 18, 2), "skin", 22 + sgn),
         B((x0, 12, -2), (x1, 15, 2), "leather", 24 + sgn, d=-1),
         B((x0 - 0.5, 14, -2.5), (x1 + 0.5, 16, 2.5), "leather", 26 + sgn)]
    return P


def build_parts():
    P = []
    group("head")
    tx = make((-4, 24, -4), (4, 34, 4), "skin", 1); tx["front"] = face()
    P.append(dw._tag(part((-4, 24, -4), (4, 34, 4), tx)))
    P.append(B((-4.5, 33, -4.5), (4.5, 36, 4.5), "leather", 2, d=-1))            # rolled cap
    P.append(B((-4.5, 30, -4.5), (4.5, 31, 4.5), "leather", 3, d=-2))            # goggle strap
    for s in (1, -1):
        x0 = 0.5 if s > 0 else -3.5
        tg = make((x0, 30, 4.5), (x0 + 3, 32, 5.5), "copper", 4, rivets=False, verd=False); tg["front"] = goggle()
        P.append(dw._tag(part((x0, 30, 4.5), (x0 + 3, 32, 5.5), tg)))
    group("nose"); P.append(B((-1, 23, 4), (1, 27, 6), "skin", 5))
    group("body")
    P.append(B((-4, 12, -3), (4, 24, 3), "coat", 6))
    ta = make((-4, 4, 3), (4, 23, 4), "leather", 7); ta["front"] = apron()
    P.append(dw._tag(part((-4, 4, 3), (4, 23, 4), ta)))
    P.append(B((-4.5, 11, -3.5), (4.5, 13, 3.5), "leather", 8, d=-2))           # belt
    P.append(B((-1, 10.5, 4), (1, 13.5, 5), "copper", 9, d=1, rivets=False, verd=False))   # buckle
    P.append(B((-9, 21, -3.5), (-4, 25, 3.5), "leather", 10, tr=[((-4, 25, 0), (0, 0, 14))]))   # shoulder guard on the off arm
    group("right_arm"); P += hand_arm(1)
    group("left_arm"); P += hand_arm(-1)
    group("hammer")
    P.append(B((5.5, 5, -0.5), (6.5, 14, 0.5), "wood", 11))
    P.append(B((5, 4, -1), (7, 5, 1), "iron", 12))
    P.append(B((4.5, 1, -3), (7.5, 4, 3), "copper", 13, d=1, pitch=(3, 9), faces={"front": "iron", "back": "iron"}))
    for g, x0 in (("right_leg", 0), ("left_leg", -4)):
        group(g)
        P.append(B((x0, 3, -2), (x0 + 4, 12, 2), "coat", 14 + x0, d=-1))
        P.append(B((x0, 0, -2), (x0 + 4, 3, 3), "leather", 16 + x0, d=-1))
    return P
