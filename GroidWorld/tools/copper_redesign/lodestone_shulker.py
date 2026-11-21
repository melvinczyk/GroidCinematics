"""Lodestone Shulker: a galena shell. A plinth foot under a banded base; a heavy lid with a lip, a scarlet pole stud and an azure one on its
crown; inside, a polarity core (scarlet over azure) with a lens eye between two pole prongs. Rig kept: shulker, base, lid, head."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from mg import *
import numpy as np

BONES = {"shulker": (None, (0, 0, 0)), "base": ("shulker", (0, 0, 0)), "lid": ("shulker", (0, 8, 0)), "head": ("shulker", (0, 6, 0))}


def core_front():
    """6 x 6: scarlet above, azure below, a dark seam, the lens in the middle."""
    img = np.ones((6, 6, 4))
    for y in range(6):
        r = SCARLET if y < 3 else AZURE
        for x in range(6): img[y, x, :3] = r[4 - (y % 3 == 2) + (x == 0) - (x == 5)]
    img[2:4, 1:5] = lensimg(2, 4, AZURE)
    img[2, 2] = (*AZURE[-1], 2.0)
    return img


def build_parts():
    P = []
    group("base")
    P.append(B((-8, 0, -8), (8, 2, 8), "galena", 1, d=-2, pitch=(8, 9)))
    P.append(B((-7, 2, -7), (7, 8, 7), "galena", 2, d=-1, pitch=(7, 3), band=3))
    group("lid")
    P.append(B((-8, 7, -8), (8, 16, 8), "galena", 3, pitch=(8, 5), band=0))
    P.append(B((-8.5, 6, -8.5), (8.5, 7, 8.5), "galena", 4, d=-2, pitch=(17, 9)))
    P.append(B((2, 16, -2), (5, 18, 2), "scarlet", 5, tip=0))
    P.append(B((-5, 16, -2), (-2, 18, 2), "azure", 6, tip=0))
    group("head")
    t = make((-3, 6.5, -3), (3, 12.5, 3), "galena", 7, d=-1); t["front"] = core_front()
    P.append(dw._tag(part((-3, 6.5, -3), (3, 12.5, 3), t)))
    P.append(B((-4, 10, -1), (-3, 13, 1), "scarlet", 8))
    P.append(B((3, 10, -1), (4, 13, 1), "azure", 9))
    return P
